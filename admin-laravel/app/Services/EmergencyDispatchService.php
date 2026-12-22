<?php

namespace App\Services;

use App\Models\AccountAuthorization;
use App\Models\Order;
use App\Models\PlatformSetting;
use App\Models\Provider;
use App\Models\ServiceCatalog;
use App\Models\User;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;
use Illuminate\Validation\ValidationException;

class EmergencyDispatchService
{
    private const ALLOWED_TRANSITIONS = [
        'NEW' => ['ACCEPTED', 'CANCELLED', 'DISPUTED'],
        'ACCEPTED' => ['ON_THE_WAY', 'CANCELLED', 'DISPUTED'],
        'ON_THE_WAY' => ['INSPECTING', 'IN_PROGRESS', 'CANCELLED', 'DISPUTED'],
        'INSPECTING' => ['AWAITING_PRICE_APPROVAL', 'IN_PROGRESS', 'CANCELLED', 'DISPUTED'],
        'AWAITING_PRICE_APPROVAL' => ['IN_PROGRESS', 'CANCELLED', 'DISPUTED'],
        'IN_PROGRESS' => ['COMPLETED', 'DISPUTED'],
        'DISPUTED' => ['COMPLETED', 'CANCELLED'],
        'COMPLETED' => [],
        'CANCELLED' => [],
    ];

    public function __construct(
        private readonly RustDispatchClient $rustClient,
        private readonly AuditTrailService $audit,
    ) {}

    public static function canTransition(string $from, string $to): bool
    {
        return in_array($to, self::ALLOWED_TRANSITIONS[$from] ?? [], true);
    }

    public static function waveRadiusKm(int $waveNo): int
    {
        return match (true) {
            $waveNo <= 1 => 5,
            $waveNo === 2 => 12,
            $waveNo === 3 => 25,
            default => 45,
        };
    }

    public function createEmergencyRequest(
        User $customer,
        string $actorRole,
        array $payload,
        ?string $ipAddress = null,
    ): array {
        $service = ServiceCatalog::query()
            ->where('slug', $payload['service_slug'])
            ->where('is_active', true)
            ->first();

        if (!$service) {
            throw ValidationException::withMessages([
                'service_slug' => 'Requested service is unavailable or inactive.',
            ]);
        }

        if ($actorRole !== 'ADMIN') {
            $authz = AccountAuthorization::query()->where('user_id', $customer->id)->first();
            if ($authz && !$authz->can_book_orders) {
                throw ValidationException::withMessages([
                    'account' => 'This account is currently restricted from booking emergency requests.',
                ]);
            }
        }

        $lat = (float) $payload['pickup_lat'];
        $lng = (float) $payload['pickup_lng'];
        $promisedEtaMins = (int) ($payload['promised_eta_mins'] ?? $service->default_eta_mins ?: 15);
        $commissionPct = (float) ($service->commission_pct ?: PlatformSetting::getInt('default_commission_pct', 15));

        $order = DB::transaction(function () use ($customer, $actorRole, $service, $payload, $lat, $lng, $promisedEtaMins, $commissionPct, $ipAddress) {
            $regionId = DB::scalar(
                "SELECT id FROM regions WHERE is_active = 1 AND ST_Contains(boundary, ST_GeomFromText(?, 4326, 'axis-order=long-lat')) ORDER BY dispatch_priority ASC LIMIT 1",
                [$this->wktPoint($lng, $lat)]
            );

            $orderCode = 'MST-'.strtoupper(Str::random(6));
            $baseFee = (float) $service->base_inspection_fee;
            $estMin = (float) ($payload['estimated_min'] ?? $baseFee);
            $estMax = (float) ($payload['estimated_max'] ?? max($baseFee * 2.2, $estMin + 50));

            $wktPickup = $this->formatSafePointWkt($lng, $lat);
            $promisedAt = now()->addMinutes($promisedEtaMins);
            $createdAt = now();
            $paymentMethod = $payload['payment_method'] ?? 'MADA';

            DB::statement(
                "INSERT INTO orders (
                    order_code, customer_id, provider_id, service_id, region_id, status,
                    pickup_coords, pickup_address_ar, pickup_address_en,
                    promised_eta_mins, promised_eta_at, estimated_min, estimated_max,
                    commission_pct_snapshot, payment_method, payment_status, created_at
                ) VALUES (
                    ?, ?, NULL, ?, ?, 'NEW',
                    ST_GeomFromText(?, 4326, 'axis-order=long-lat'), ?, ?,
                    ?, ?, ?, ?,
                    ?, ?, 'UNPAID', ?
                )",
                [
                    $orderCode,
                    $customer->id,
                    $service->id,
                    $regionId ?: null,
                    $wktPickup,
                    $payload['pickup_address_ar'],
                    $payload['pickup_address_en'],
                    $promisedEtaMins,
                    $promisedAt,
                    $estMin,
                    $estMax,
                    $commissionPct,
                    $paymentMethod,
                    $createdAt,
                ]
            );
            $orderId = (int) DB::getPdo()->lastInsertId();

            $this->audit->record(
                $customer->id,
                $actorRole,
                'EMERGENCY_REQUEST_CREATED',
                'ORDER',
                (string) $orderId,
                null,
                [
                    'order_code' => $orderCode,
                    'service_slug' => $service->slug,
                    'region_id' => $regionId,
                ],
                $ipAddress
            );

            return Order::query()->with(['service', 'customer'])->findOrFail($orderId);
        });

        $waveResult = $this->dispatchWaveInternal($order, 1, $customer->id, $actorRole, $ipAddress);

        return [
            'order' => $order->fresh(['service', 'provider', 'customer']),
            'dispatch_wave' => $waveResult,
        ];
    }

    public function dispatchWave(
        int $orderId,
        int $waveNo,
        User $actor,
        string $actorRole,
        ?string $ipAddress = null,
    ): array {
        $order = Order::query()->findOrFail($orderId);
        if ($order->status !== 'NEW') {
            throw ValidationException::withMessages([
                'status' => 'Dispatch waves can only be triggered for orders in NEW status.',
            ]);
        }

        return $this->dispatchWaveInternal($order, max(1, min(5, $waveNo)), $actor->id, $actorRole, $ipAddress);
    }

    public function assignProvider(
        int $orderId,
        int $providerId,
        string $reason,
        User $actor,
        string $actorRole,
        ?string $ipAddress = null,
    ): Order {
        return DB::transaction(function () use ($orderId, $providerId, $reason, $actor, $actorRole, $ipAddress) {
            $order = Order::query()->lockForUpdate()->findOrFail($orderId);
            if (!in_array($order->status, ['NEW', 'ACCEPTED'], true)) {
                throw ValidationException::withMessages([
                    'status' => 'Cannot reassign order in status '.$order->status,
                ]);
            }

            $provider = Provider::query()->lockForUpdate()->findOrFail($providerId);
            if ($provider->status !== 'APPROVED') {
                throw ValidationException::withMessages([
                    'provider_id' => 'Target provider must be APPROVED before assignment.',
                ]);
            }

            $before = [
                'provider_id' => $order->provider_id,
                'status' => $order->status,
            ];

            $order->provider_id = $provider->id;
            $order->status = 'ACCEPTED';
            $order->save();

            DB::table('order_dispatch_waves')
                ->where('order_id', $order->id)
                ->where('offer_status', 'SENT')
                ->update(['offer_status' => 'EXPIRED']);

            $this->audit->record(
                $actor->id,
                $actorRole,
                'EMERGENCY_PROVIDER_ASSIGNED',
                'ORDER',
                (string) $order->id,
                $before,
                [
                    'provider_id' => $provider->id,
                    'status' => 'ACCEPTED',
                    'reason' => $reason,
                ],
                $ipAddress
            );

            return $order->fresh(['service', 'provider', 'customer']);
        });
    }

    public function acceptWaveOffer(
        int $orderId,
        User $providerUser,
        ?string $ipAddress = null,
    ): Order {
        return DB::transaction(function () use ($orderId, $providerUser, $ipAddress) {
            $provider = Provider::query()
                ->where('user_id', $providerUser->id)
                ->lockForUpdate()
                ->first();

            if (!$provider || $provider->status !== 'APPROVED') {
                throw ValidationException::withMessages([
                    'provider' => 'Only APPROVED providers can accept dispatch offers.',
                ]);
            }

            $authz = AccountAuthorization::query()->where('user_id', $providerUser->id)->first();
            if ($authz && !$authz->can_accept_jobs) {
                throw ValidationException::withMessages([
                    'provider' => 'Provider is not authorized to accept jobs.',
                ]);
            }

            $order = Order::query()->lockForUpdate()->findOrFail($orderId);
            if ($order->status !== 'NEW' || $order->provider_id !== null) {
                throw ValidationException::withMessages([
                    'order' => 'This emergency request has already been claimed or closed.',
                ]);
            }

            $order->provider_id = $provider->id;
            $order->status = 'ACCEPTED';
            $order->save();

            DB::table('order_dispatch_waves')
                ->where('order_id', $order->id)
                ->where('provider_id', $provider->id)
                ->where('offer_status', 'SENT')
                ->update(['offer_status' => 'ACCEPTED']);

            DB::table('order_dispatch_waves')
                ->where('order_id', $order->id)
                ->where('provider_id', '!=', $provider->id)
                ->where('offer_status', 'SENT')
                ->update(['offer_status' => 'EXPIRED']);

            $this->audit->record(
                $providerUser->id,
                'PROVIDER',
                'EMERGENCY_OFFER_ACCEPTED',
                'ORDER',
                (string) $order->id,
                ['status' => 'NEW', 'provider_id' => null],
                ['status' => 'ACCEPTED', 'provider_id' => $provider->id],
                $ipAddress
            );

            return $order->fresh(['service', 'provider', 'customer']);
        });
    }

    public function transitionOrderStatus(
        int $orderId,
        string $newStatus,
        User $actor,
        string $actorRole,
        ?float $finalTotalSar = null,
        ?string $ipAddress = null,
    ): Order {
        return DB::transaction(function () use ($orderId, $newStatus, $actor, $actorRole, $finalTotalSar, $ipAddress) {
            $order = Order::query()->lockForUpdate()->findOrFail($orderId);

            if (!self::canTransition($order->status, $newStatus)) {
                throw ValidationException::withMessages([
                    'status' => "Invalid transition from {$order->status} to {$newStatus}.",
                ]);
            }

            $before = ['status' => $order->status];
            $order->status = $newStatus;

            if (in_array($newStatus, ['INSPECTING', 'IN_PROGRESS'], true) && $order->arrived_at === null) {
                $order->arrived_at = now();

                if ($order->promised_eta_at && $order->arrived_at->gt($order->promised_eta_at) && !$order->sla_late_credit_applied) {
                    $slaPct = PlatformSetting::getInt('sla_late_credit_pct', 10);
                    $creditAmount = round(((float) $order->estimated_min) * ($slaPct / 100), 2);
                    if ($creditAmount > 0) {
                        DB::table('wallets')->updateOrInsert(
                            ['user_id' => $order->customer_id],
                            ['updated_at' => now()]
                        );
                        DB::table('wallets')
                            ->where('user_id', $order->customer_id)
                            ->increment('balance_sar', $creditAmount);
                        DB::table('wallet_transactions')->insert([
                            'wallet_user_id' => $order->customer_id,
                            'order_id' => $order->id,
                            'tx_type' => 'SLA_LATE_CREDIT',
                            'amount_sar' => $creditAmount,
                            'note_ar' => 'تعويض تأخر الوصول التلقائي للطلب '.$order->order_code,
                            'note_en' => 'Automatic SLA late arrival credit for '.$order->order_code,
                            'created_at' => now(),
                        ]);
                        $order->sla_late_credit_applied = true;
                    }
                }
            }

            if ($newStatus === 'COMPLETED') {
                $finalAmount = $finalTotalSar ?? (float) ($order->approved_final_total ?: $order->estimated_min);
                $pct = (float) ($order->commission_pct_snapshot ?: 15.0);
                $platformFee = round($finalAmount * ($pct / 100), 2);
                $order->approved_final_total = $finalAmount;
                $order->platform_fee = $platformFee;
                $order->provider_net = max(0.0, round($finalAmount - $platformFee, 2));
            }

            $order->save();

            $this->audit->record(
                $actor->id,
                $actorRole,
                'ORDER_STATUS_UPDATED',
                'ORDER',
                (string) $order->id,
                $before,
                ['status' => $newStatus, 'sla_late_credit_applied' => (bool) $order->sla_late_credit_applied],
                $ipAddress
            );

            return $order->fresh(['service', 'provider', 'customer']);
        });
    }

    public function updateProviderStatus(
        Provider $provider,
        array $payload,
        User $actor,
        string $actorRole,
        ?string $ipAddress = null,
    ): Provider {
        return DB::transaction(function () use ($provider, $payload, $actor, $actorRole, $ipAddress) {
            $locked = Provider::query()->lockForUpdate()->findOrFail($provider->id);
            $before = [
                'is_online' => (bool) $locked->is_online,
                'estimated_arrival_mins' => (int) $locked->estimated_arrival_mins,
            ];

            if (array_key_exists('is_online', $payload)) {
                $targetOnline = (bool) $payload['is_online'];
                if ($targetOnline && $locked->status !== 'APPROVED') {
                    throw ValidationException::withMessages([
                        'is_online' => 'Only APPROVED providers can go online for dispatch.',
                    ]);
                }
                $locked->is_online = $targetOnline;
            }

            if (array_key_exists('estimated_arrival_mins', $payload)) {
                $locked->estimated_arrival_mins = (int) $payload['estimated_arrival_mins'];
            }

            $locked->save();

            if (array_key_exists('lat', $payload) && array_key_exists('lng', $payload)) {
                $lat = (float) $payload['lat'];
                $lng = (float) $payload['lng'];
                $heading = ((int) ($payload['heading_deg'] ?? 0)) % 360;
                if ($heading < 0) {
                    $heading += 360;
                }
                $wkt = $this->formatSafePointWkt($lng, $lat);

                DB::statement(
                    "INSERT INTO provider_locations (provider_id, coords, heading_deg, updated_at)
                     VALUES (?, ST_GeomFromText(?, 4326, 'axis-order=long-lat'), ?, NOW(3))
                     ON DUPLICATE KEY UPDATE
                       coords = ST_GeomFromText(?, 4326, 'axis-order=long-lat'),
                       heading_deg = ?,
                       updated_at = NOW(3)",
                    [$locked->id, $wkt, $heading, $wkt, $heading]
                );

                $regionId = DB::scalar(
                    "SELECT id FROM regions WHERE is_active = 1 AND ST_Contains(boundary, ST_GeomFromText(?, 4326, 'axis-order=long-lat')) ORDER BY dispatch_priority ASC LIMIT 1",
                    [$wkt]
                );
                if ($regionId) {
                    DB::table('provider_regions')->updateOrInsert(
                        ['provider_id' => $locked->id, 'region_id' => $regionId],
                        ['is_primary' => 1, 'created_at' => now()]
                    );
                }
            }

            $this->audit->record(
                $actor->id,
                $actorRole,
                'PROVIDER_STATUS_UPDATED',
                'PROVIDER',
                (string) $locked->id,
                $before,
                [
                    'is_online' => (bool) $locked->is_online,
                    'estimated_arrival_mins' => (int) $locked->estimated_arrival_mins,
                    'gps_updated' => array_key_exists('lat', $payload) && array_key_exists('lng', $payload),
                ],
                $ipAddress
            );

            return $locked->fresh('user');
        });
    }

    private function dispatchWaveInternal(
        Order $order,
        int $waveNo,
        int $actorUserId,
        string $actorRole,
        ?string $ipAddress,
    ): array {
        $rustResult = $this->rustClient->triggerDispatchWave((int) $order->id, $waveNo);
        if ($rustResult['online'] && ($rustResult['ok'] ?? false)) {
            $this->audit->record(
                $actorUserId,
                $actorRole,
                'RUST_WAVE_DISPATCHED',
                'ORDER',
                (string) $order->id,
                null,
                $rustResult['data'] ?? ['wave_no' => $waveNo],
                $ipAddress
            );
            return [
                'engine' => 'rust',
                'result' => $rustResult['data'],
            ];
        }

        // Spatial MySQL 8.0 SRID 4326 fallback using ST_Distance_Sphere when Rust container is offline
        $radiusKm = self::waveRadiusKm($waveNo);
        $waveSeconds = max(20, min(300, PlatformSetting::getInt('dispatch_wave_seconds', 60)));

        $candidates = DB::select(
            "SELECT p.id AS provider_id
             FROM providers p
             INNER JOIN provider_locations pl ON pl.provider_id = p.id
             INNER JOIN provider_services ps ON ps.provider_id = p.id AND ps.service_id = ? AND ps.is_enabled = 1
             INNER JOIN orders o ON o.id = ?
             WHERE p.status = 'APPROVED'
               AND p.is_online = 1
               AND ST_Distance_Sphere(pl.coords, o.pickup_coords) <= (? * 1000)
               AND NOT EXISTS (
                   SELECT 1 FROM order_dispatch_waves odw
                   WHERE odw.order_id = o.id AND odw.provider_id = p.id
               )",
            [$order->service_id, $order->id, $radiusKm]
        );

        $expiresAt = now()->addSeconds($waveSeconds);
        $offersSent = 0;

        foreach ($candidates as $candidate) {
            DB::table('order_dispatch_waves')->insert([
                'order_id' => $order->id,
                'wave_no' => $waveNo,
                'radius_km' => $radiusKm,
                'provider_id' => $candidate->provider_id,
                'offer_status' => 'SENT',
                'sent_at' => now(),
                'expires_at' => $expiresAt,
            ]);
            $offersSent++;
        }

        $fallbackPayload = [
            'order_id' => (int) $order->id,
            'wave_no' => $waveNo,
            'radius_km' => $radiusKm,
            'offers_sent' => $offersSent,
            'ttl_seconds' => $waveSeconds,
        ];

        $this->audit->record(
            $actorUserId,
            $actorRole,
            'MYSQL_SPATIAL_WAVE_DISPATCHED',
            'ORDER',
            (string) $order->id,
            null,
            $fallbackPayload,
            $ipAddress
        );

        return [
            'engine' => 'mysql_spatial_fallback',
            'result' => $fallbackPayload,
        ];
    }

    private function wktPoint(float $lng, float $lat): string
    {
        return $this->formatSafePointWkt($lng, $lat);
    }

    private function formatSafePointWkt(float $lng, float $lat): string
    {
        return sprintf('POINT(%.7F %.7F)', $lng, $lat);
    }
}
