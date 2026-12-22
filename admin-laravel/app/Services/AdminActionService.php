<?php

namespace App\Services;

use App\Models\AccountAuthorization;
use App\Models\Dispute;
use App\Models\PlatformSetting;
use App\Models\Provider;
use App\Models\ProviderDocument;
use App\Models\ServiceCatalog;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\ValidationException;

class AdminActionService
{
    public function __construct(private readonly AuditTrailService $audit) {}

    public function decideProvider(
        int $providerId,
        string $decision,
        string $notes,
        int $actorUserId,
        string $actorRole,
        ?string $ipAddress = null,
    ): Provider {
        $statusMap = [
            'APPROVE' => 'APPROVED',
            'REJECT' => 'REJECTED',
            'NEEDS_INFO' => 'NEEDS_INFO',
            'SUSPEND' => 'SUSPENDED',
        ];

        if (!isset($statusMap[$decision])) {
            throw ValidationException::withMessages(['decision' => 'Unsupported provider decision']);
        }

        $targetStatus = $statusMap[$decision];

        return DB::transaction(function () use ($providerId, $decision, $targetStatus, $notes, $actorUserId, $actorRole, $ipAddress) {
            $provider = Provider::query()->lockForUpdate()->findOrFail($providerId);
            $before = [
                'status' => $provider->status,
                'review_notes' => $provider->review_notes,
            ];

            $provider->status = $targetStatus;
            $provider->review_notes = $notes;
            if ($targetStatus === 'APPROVED') {
                $provider->approved_at = now();
                $provider->approved_by = $actorUserId;
            } else {
                $provider->is_online = false;
            }
            $provider->save();

            AccountAuthorization::updateOrCreate(
                ['user_id' => $provider->user_id],
                [
                    'account_type' => 'PROVIDER',
                    'can_book_orders' => true,
                    'can_accept_jobs' => $targetStatus === 'APPROVED',
                    'provider_approval_status' => $targetStatus,
                    'authorized_by_admin_id' => $actorUserId,
                    'authorization_notes' => $notes,
                    'authorized_at' => now(),
                ]
            );

            $this->audit->record(
                $actorUserId,
                $actorRole,
                "PROVIDER_{$decision}",
                'PROVIDER',
                (string) $provider->id,
                $before,
                ['status' => $targetStatus, 'notes' => $notes],
                $ipAddress
            );

            return $provider->fresh();
        });
    }

    public function reviewProviderDocument(
        int $providerId,
        int $documentId,
        string $verificationStatus,
        ?string $rejectionNote,
        int $actorUserId,
        string $actorRole,
        ?string $ipAddress = null,
    ): ProviderDocument {
        $allowed = ['PENDING', 'VERIFIED', 'REJECTED'];
        if (!in_array($verificationStatus, $allowed, true)) {
            throw ValidationException::withMessages(['verification_status' => 'Unsupported verification status']);
        }

        $cleanNote = $verificationStatus === 'REJECTED' ? trim((string) $rejectionNote) : null;
        if ($verificationStatus === 'REJECTED' && ($cleanNote === null || $cleanNote === '')) {
            throw ValidationException::withMessages(['rejection_note' => 'A rejection reason is required when rejecting a document.']);
        }

        return DB::transaction(function () use ($providerId, $documentId, $verificationStatus, $cleanNote, $actorUserId, $actorRole, $ipAddress) {
            $provider = Provider::query()->lockForUpdate()->findOrFail($providerId);
            $document = ProviderDocument::query()
                ->where('provider_id', $provider->id)
                ->lockForUpdate()
                ->findOrFail($documentId);

            $before = [
                'verification_status' => $document->verification_status,
                'rejection_note' => $document->rejection_note,
            ];

            $document->verification_status = $verificationStatus;
            $document->rejection_note = $cleanNote;
            $document->save();

            // If a document is rejected on an active provider, move status to NEEDS_INFO so dispatch pauses safely.
            if ($verificationStatus === 'REJECTED' && in_array($provider->status, ['UNDER_REVIEW', 'DRAFT'], true)) {
                $provider->status = 'NEEDS_INFO';
                $provider->review_notes = "Document {$document->doc_type} rejected: {$cleanNote}";
                $provider->save();
            }

            $this->audit->record(
                $actorUserId,
                $actorRole,
                "DOCUMENT_{$verificationStatus}",
                'PROVIDER_DOCUMENT',
                (string) $document->id,
                $before,
                [
                    'provider_id' => $provider->id,
                    'doc_type' => $document->doc_type,
                    'verification_status' => $verificationStatus,
                    'rejection_note' => $cleanNote,
                ],
                $ipAddress
            );

            return $document->fresh();
        });
    }

    public function verifyAllProviderDocuments(
        int $providerId,
        int $actorUserId,
        string $actorRole,
        ?string $ipAddress = null,
    ): int {
        return DB::transaction(function () use ($providerId, $actorUserId, $actorRole, $ipAddress) {
            $provider = Provider::query()->lockForUpdate()->findOrFail($providerId);
            $docs = ProviderDocument::query()
                ->where('provider_id', $provider->id)
                ->where('verification_status', '!=', 'VERIFIED')
                ->lockForUpdate()
                ->get();

            $count = $docs->count();
            foreach ($docs as $doc) {
                $doc->verification_status = 'VERIFIED';
                $doc->rejection_note = null;
                $doc->save();
            }

            if ($count > 0) {
                $this->audit->record(
                    $actorUserId,
                    $actorRole,
                    'DOCUMENTS_BULK_VERIFIED',
                    'PROVIDER',
                    (string) $provider->id,
                    ['pending_or_rejected_count' => $count],
                    ['verified_count' => $count],
                    $ipAddress
                );
            }

            return $count;
        });
    }

    public function createService(
        array $data,
        int $actorUserId,
        string $actorRole,
        ?string $ipAddress = null,
    ): ServiceCatalog {
        return DB::transaction(function () use ($data, $actorUserId, $actorRole, $ipAddress) {
            $service = ServiceCatalog::create([
                'slug' => $data['slug'],
                'name_ar' => $data['name_ar'],
                'name_en' => $data['name_en'],
                'icon_key' => $data['icon_key'] ?? $data['slug'],
                'is_active' => (bool) ($data['is_active'] ?? true),
                'base_inspection_fee' => (float) $data['base_inspection_fee'],
                'per_km_rate' => (float) ($data['per_km_rate'] ?? 0),
                'commission_pct' => (float) $data['commission_pct'],
                'default_eta_mins' => (int) $data['default_eta_mins'],
                'requires_dropoff' => (bool) ($data['requires_dropoff'] ?? false),
                'requires_before_after_photos' => (bool) ($data['requires_before_after_photos'] ?? false),
                'requires_slots_and_bag' => (bool) ($data['requires_slots_and_bag'] ?? false),
                'sort_order' => (int) ($data['sort_order'] ?? 100),
            ]);

            $this->audit->record(
                $actorUserId,
                $actorRole,
                'SERVICE_CREATED',
                'SERVICE',
                $service->slug,
                null,
                $service->toApiDto(),
                $ipAddress
            );

            return $service;
        });
    }

    public function toggleService(
        string $slug,
        bool $isActive,
        int $actorUserId,
        string $actorRole,
        ?string $ipAddress = null,
    ): ServiceCatalog {
        return DB::transaction(function () use ($slug, $isActive, $actorUserId, $actorRole, $ipAddress) {
            $service = ServiceCatalog::query()->where('slug', $slug)->lockForUpdate()->firstOrFail();
            $before = ['is_active' => (bool) $service->is_active];
            $service->is_active = $isActive;
            $service->save();

            $this->audit->record(
                $actorUserId,
                $actorRole,
                $isActive ? 'SERVICE_ENABLED' : 'SERVICE_DISABLED',
                'SERVICE',
                $service->slug,
                $before,
                ['is_active' => $isActive],
                $ipAddress
            );

            return $service;
        });
    }

    public function resolveDispute(
        int $disputeId,
        float $refundAmountSar,
        string $resolutionNote,
        int $actorUserId,
        string $actorRole,
        ?string $ipAddress = null,
    ): Dispute {
        return DB::transaction(function () use ($disputeId, $refundAmountSar, $resolutionNote, $actorUserId, $actorRole, $ipAddress) {
            $dispute = Dispute::query()->with('order')->lockForUpdate()->findOrFail($disputeId);
            $before = [
                'status' => $dispute->status,
                'refund_amount_sar' => (float) $dispute->refund_amount_sar,
            ];

            $newStatus = $refundAmountSar > 0 ? 'RESOLVED_REFUND' : 'RESOLVED_NO_REFUND';
            $dispute->status = $newStatus;
            $dispute->refund_amount_sar = $refundAmountSar;
            $dispute->resolved_by_admin_id = $actorUserId;
            $dispute->resolution_note = $resolutionNote;
            $dispute->resolved_at = now();
            $dispute->save();

            if ($refundAmountSar > 0 && $dispute->order !== null) {
                $customerId = $dispute->order->customer_id;
                DB::table('wallets')->updateOrInsert(
                    ['user_id' => $customerId],
                    ['updated_at' => now()]
                );
                DB::table('wallets')
                    ->where('user_id', $customerId)
                    ->increment('balance_sar', $refundAmountSar);

                DB::table('wallet_transactions')->insert([
                    'wallet_user_id' => $customerId,
                    'order_id' => $dispute->order_id,
                    'tx_type' => 'REFUND',
                    'amount_sar' => $refundAmountSar,
                    'note_ar' => 'تعويض نزاع الطلب '.$dispute->order->order_code,
                    'note_en' => 'Dispute refund for order '.$dispute->order->order_code,
                    'created_at' => now(),
                ]);

                DB::table('orders')
                    ->where('id', $dispute->order_id)
                    ->update(['payment_status' => 'REFUNDED']);
            }

            $this->audit->record(
                $actorUserId,
                $actorRole,
                'DISPUTE_RESOLVED',
                'DISPUTE',
                (string) $dispute->id,
                $before,
                ['status' => $newStatus, 'refund_amount_sar' => $refundAmountSar, 'note' => $resolutionNote],
                $ipAddress
            );

            return $dispute->fresh();
        });
    }

    public function updateSettings(
        int $defaultCommissionPct,
        int $slaLateCreditPct,
        int $dispatchWaveSeconds,
        int $actorUserId,
        string $actorRole,
        ?string $ipAddress = null,
    ): void {
        DB::transaction(function () use ($defaultCommissionPct, $slaLateCreditPct, $dispatchWaveSeconds, $actorUserId, $actorRole, $ipAddress) {
            $before = [
                'default_commission_pct' => PlatformSetting::getInt('default_commission_pct', 15),
                'sla_late_credit_pct' => PlatformSetting::getInt('sla_late_credit_pct', 10),
                'dispatch_wave_seconds' => PlatformSetting::getInt('dispatch_wave_seconds', 60),
            ];

            $updates = [
                'default_commission_pct' => $defaultCommissionPct,
                'sla_late_credit_pct' => $slaLateCreditPct,
                'dispatch_wave_seconds' => $dispatchWaveSeconds,
            ];

            foreach ($updates as $key => $value) {
                PlatformSetting::updateOrCreate(
                    ['setting_key' => $key],
                    [
                        'setting_value_json' => ['value' => $value],
                        'updated_by_admin_id' => $actorUserId,
                    ]
                );
            }

            $this->audit->record(
                $actorUserId,
                $actorRole,
                'PLATFORM_SETTINGS_UPDATED',
                'SETTINGS',
                'global',
                $before,
                $updates,
                $ipAddress
            );
        });
    }
}
