<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\AdminRole;
use App\Models\AuditLog;
use App\Models\ServiceCatalog;
use App\Models\User;
use App\Services\AdminActionService;
use App\Services\RevenueAnalyticsService;
use App\Services\RustDispatchClient;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class AdminApiController extends Controller
{
    public function __construct(
        private readonly AdminActionService $actions,
        private readonly RustDispatchClient $rustClient,
        private readonly RevenueAnalyticsService $revenueAnalytics,
    ) {}

    public function services(Request $request): JsonResponse
    {
        $activeOnly = $request->boolean('active', false);

        $query = ServiceCatalog::query()->orderBy('sort_order')->orderBy('id');
        if ($activeOnly) {
            $query->where('is_active', true);
        }

        $items = $query->get()->map(fn (ServiceCatalog $s) => $s->toApiDto())->values();
        return response()->json($items);
    }

    public function decideProvider(Request $request, string $id): JsonResponse
    {
        $validated = $request->validate([
            'decision' => ['required', 'string', 'in:APPROVE,REJECT,NEEDS_INFO,SUSPEND'],
            'notes' => ['required', 'string', 'max:500'],
        ]);

        [$actor, $role] = $this->actorFromRequest($request);

        $this->actions->decideProvider(
            (int) $id,
            $validated['decision'],
            $validated['notes'],
            $actor->id,
            $role->admin_role,
            $request->ip()
        );

        return response()->json(['ok' => true]);
    }

    public function reviewProviderDocument(Request $request, int $providerId, int $documentId): JsonResponse
    {
        $validated = $request->validate([
            'verification_status' => ['required', 'string', 'in:PENDING,VERIFIED,REJECTED'],
            'rejection_note' => ['nullable', 'string', 'max:255'],
        ]);

        [$actor, $role] = $this->actorFromRequest($request);

        $doc = $this->actions->reviewProviderDocument(
            $providerId,
            $documentId,
            $validated['verification_status'],
            $validated['rejection_note'] ?? null,
            $actor->id,
            $role->admin_role,
            $request->ip()
        );

        return response()->json([
            'ok' => true,
            'document' => $doc,
        ]);
    }

    public function verifyAllProviderDocuments(Request $request, int $providerId): JsonResponse
    {
        [$actor, $role] = $this->actorFromRequest($request);

        $verifiedCount = $this->actions->verifyAllProviderDocuments(
            $providerId,
            $actor->id,
            $role->admin_role,
            $request->ip()
        );

        return response()->json([
            'ok' => true,
            'verified_count' => $verifiedCount,
        ]);
    }

    public function createService(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'slug' => ['required', 'string', 'max:40', 'regex:/^[a-z0-9_]+$/', 'unique:services,slug'],
            'name_ar' => ['required', 'string', 'max:80'],
            'name_en' => ['required', 'string', 'max:80'],
            'base_inspection_fee' => ['required', 'numeric', 'min:0', 'max:10000'],
            'per_km_rate' => ['required', 'numeric', 'min:0', 'max:500'],
            'commission_pct' => ['required', 'numeric', 'min:0', 'max:50'],
            'default_eta_mins' => ['required', 'integer', 'min:5', 'max:240'],
            'is_active' => ['sometimes', 'boolean'],
            'requires_dropoff' => ['sometimes', 'boolean'],
            'requires_before_after_photos' => ['sometimes', 'boolean'],
            'requires_slots_and_bag' => ['sometimes', 'boolean'],
        ]);

        [$actor, $role] = $this->actorFromRequest($request);

        $service = $this->actions->createService(
            $validated,
            $actor->id,
            $role->admin_role,
            $request->ip()
        );

        return response()->json($service->toApiDto(), 201);
    }

    public function toggleService(Request $request, string $slug): JsonResponse
    {
        $validated = $request->validate([
            'is_active' => ['required', 'boolean'],
        ]);

        [$actor, $role] = $this->actorFromRequest($request);

        $service = $this->actions->toggleService(
            $slug,
            (bool) $validated['is_active'],
            $actor->id,
            $role->admin_role,
            $request->ip()
        );

        return response()->json($service->toApiDto());
    }

    public function resolveDispute(Request $request, string $id): JsonResponse
    {
        $validated = $request->validate([
            'refund_amount_sar' => ['required', 'numeric', 'min:0', 'max:50000'],
            'resolution_note' => ['required', 'string', 'max:1000'],
        ]);

        [$actor, $role] = $this->actorFromRequest($request);

        $this->actions->resolveDispute(
            (int) $id,
            (float) $validated['refund_amount_sar'],
            $validated['resolution_note'],
            $actor->id,
            $role->admin_role,
            $request->ip()
        );

        return response()->json(['ok' => true]);
    }

    public function updateSettings(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'default_commission_pct' => ['required', 'integer', 'min:1', 'max:45'],
            'sla_late_credit_pct' => ['required', 'integer', 'min:0', 'max:50'],
            'dispatch_wave_seconds' => ['required', 'integer', 'min:20', 'max:300'],
        ]);

        [$actor, $role] = $this->actorFromRequest($request);

        $this->actions->updateSettings(
            (int) $validated['default_commission_pct'],
            (int) $validated['sla_late_credit_pct'],
            (int) $validated['dispatch_wave_seconds'],
            $actor->id,
            $role->admin_role,
            $request->ip()
        );

        return response()->json(['ok' => true]);
    }

    public function auditLogs(): JsonResponse
    {
        $logs = AuditLog::query()
            ->with('actor')
            ->orderByDesc('created_at')
            ->limit(100)
            ->get()
            ->map(function (AuditLog $log) {
                $actorName = $log->actor?->full_name ?? ('User #'.$log->actor_user_id);
                return [
                    'id' => (string) $log->id,
                    'actor' => $actorName,
                    'role' => $log->actor_role,
                    'action_ar' => $log->action.' ('.$log->entity_type.' #'.$log->entity_id.')',
                    'action_en' => $log->action.' ('.$log->entity_type.' #'.$log->entity_id.')',
                    'created_at' => optional($log->created_at)->toIso8601String() ?? '',
                ];
            })
            ->values();

        return response()->json($logs);
    }

    public function dispatchHeatmap(): JsonResponse
    {
        $result = $this->rustClient->heatmap();
        if (!$result['online']) {
            return response()->json(['error' => $result['error']], 503);
        }

        return response()->json($result['data']);
    }

    public function dispatchHourlyVolume(Request $request): JsonResponse
    {
        $hours = (int) $request->query('hours', 24);
        $hours = in_array($hours, [6, 12, 24, 48], true) ? $hours : 24;

        $result = $this->rustClient->hourlyVolume($hours);
        if (!$result['online']) {
            return response()->json(['error' => $result['error']], 503);
        }

        return response()->json($result['data']);
    }

    public function dispatchActiveProviders(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'region' => ['sometimes', 'string', 'in:all,riyadh,jeddah,dammam,khobar,makkah,madinah,other'],
            'status' => ['sometimes', 'string', 'in:all,ALL,AVAILABLE,EN_ROUTE,INSPECTING,ON_JOB'],
        ]);

        $result = $this->rustClient->activeProviders(
            $validated['region'] ?? null,
            $validated['status'] ?? null
        );
        if (!$result['online']) {
            return response()->json(['error' => $result['error']], 503);
        }

        return response()->json($result['data']);
    }

    public function revenueAnalytics(Request $request): JsonResponse
    {
        $days = (int) $request->query('days', 30);
        $days = in_array($days, [7, 14, 30, 90], true) ? $days : 30;

        return response()->json($this->revenueAnalytics->build($days));
    }

    public function triggerWave(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'order_id' => ['required', 'integer', 'min:1'],
            'wave_no' => ['sometimes', 'integer', 'min:1', 'max:5'],
        ]);

        $result = $this->rustClient->triggerDispatchWave(
            (int) $validated['order_id'],
            (int) ($validated['wave_no'] ?? 1)
        );

        return response()->json(
            $result['data'] ?? ['error' => $result['error']],
            $result['status_code'] ?: 503
        );
    }

    /**
     * @return array{0: User, 1: AdminRole}
     */
    private function actorFromRequest(Request $request): array
    {
        /** @var User $actor */
        $actor = $request->attributes->get('admin_user');
        /** @var AdminRole $role */
        $role = $request->attributes->get('admin_role');
        return [$actor, $role];
    }
}
