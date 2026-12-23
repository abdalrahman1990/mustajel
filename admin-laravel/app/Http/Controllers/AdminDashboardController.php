<?php

namespace App\Http\Controllers;

use App\Models\AdminRole;
use App\Models\AuditLog;
use App\Models\Dispute;
use App\Models\Order;
use App\Models\PlatformSetting;
use App\Models\Provider;
use App\Models\ProviderDocument;
use App\Models\Rating;
use App\Models\ServiceCatalog;
use App\Models\User;
use App\Services\AdminActionService;
use App\Services\RevenueAnalyticsService;
use App\Services\RustDispatchClient;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;
use Illuminate\View\View;

class AdminDashboardController extends Controller
{
    public function __construct(
        private readonly AdminActionService $actions,
        private readonly RustDispatchClient $rustClient,
        private readonly RevenueAnalyticsService $revenueAnalytics,
    ) {}

    public function index(Request $request): View
    {
        $locale = $request->session()->get('locale', 'ar');
        $activeTab = $request->query('tab', 'overview');

        $kpis = [
            'active_orders' => Order::query()->whereIn('status', ['NEW', 'ACCEPTED', 'ON_THE_WAY', 'INSPECTING', 'AWAITING_PRICE_APPROVAL', 'IN_PROGRESS'])->count(),
            'completed_orders' => Order::query()->where('status', 'COMPLETED')->count(),
            'gmv_sar' => (float) Order::query()->where('status', 'COMPLETED')->sum('approved_final_total'),
            'platform_fee_sar' => (float) Order::query()->where('status', 'COMPLETED')->sum('platform_fee'),
            'online_providers' => Provider::query()->where('status', 'APPROVED')->where('is_online', true)->count(),
            'pending_providers' => Provider::query()->whereIn('status', ['UNDER_REVIEW', 'NEEDS_INFO', 'DRAFT'])->count(),
            'open_disputes' => Dispute::query()->whereIn('status', ['OPEN', 'UNDER_INVESTIGATION'])->count(),
            'active_services' => ServiceCatalog::query()->where('is_active', true)->count(),
            'pending_docs' => ProviderDocument::query()->where('verification_status', 'PENDING')->count(),
            'verified_docs' => ProviderDocument::query()->where('verification_status', 'VERIFIED')->count(),
            'rejected_docs' => ProviderDocument::query()->where('verification_status', 'REJECTED')->count(),
        ];

        $rustHealth = $this->rustClient->health();
        $rustHeatmap = $this->rustClient->heatmap();
        $rustHourlyVolume = $this->rustClient->hourlyVolume(24);
        $rustActiveProviders = $this->rustClient->activeProviders();
        $revenueAnalytics = $this->revenueAnalytics->build(30);

        $providers = Provider::query()
            ->with(['user', 'documents', 'ratings'])
            ->orderByRaw("FIELD(status, 'UNDER_REVIEW', 'NEEDS_INFO', 'DRAFT', 'APPROVED', 'SUSPENDED', 'REJECTED')")
            ->orderByDesc('created_at')
            ->limit(50)
            ->get();

        $reviews = Rating::query()
            ->with(['customer', 'provider', 'order.service'])
            ->orderByDesc('created_at')
            ->limit(100)
            ->get();

        $totalReviews = $reviews->count();
        $starDistribution = [];
        for ($s = 5; $s >= 1; $s--) {
            $count = $reviews->where('stars', $s)->count();
            $starDistribution[$s] = [
                'count' => $count,
                'pct' => $totalReviews > 0 ? (int) round(($count / $totalReviews) * 100) : 0,
            ];
        }
        $reviewSummary = [
            'total' => $totalReviews,
            'average' => $totalReviews > 0 ? round((float) $reviews->avg('stars'), 1) : 0.0,
            'distribution' => $starDistribution,
            'five_star_pct' => $starDistribution[5]['pct'] ?? 0,
        ];
        $kpis['reviews_total'] = $totalReviews;
        $kpis['reviews_avg'] = $reviewSummary['average'];

        $services = ServiceCatalog::query()
            ->orderBy('sort_order')
            ->orderBy('id')
            ->get();

        $disputes = Dispute::query()
            ->with(['order', 'opener'])
            ->orderByRaw("FIELD(status, 'OPEN', 'UNDER_INVESTIGATION', 'RESOLVED_REFUND', 'RESOLVED_NO_REFUND')")
            ->orderByDesc('created_at')
            ->limit(50)
            ->get();

        $recentOrders = Order::query()
            ->with(['customer', 'provider', 'service'])
            ->orderByDesc('created_at')
            ->limit(25)
            ->get();

        $settings = [
            'default_commission_pct' => PlatformSetting::getInt('default_commission_pct', 15),
            'sla_late_credit_pct' => PlatformSetting::getInt('sla_late_credit_pct', 10),
            'dispatch_wave_seconds' => PlatformSetting::getInt('dispatch_wave_seconds', 60),
        ];

        $auditLogs = AuditLog::query()
            ->with('actor')
            ->orderByDesc('created_at')
            ->limit(40)
            ->get();

        return view('admin.dashboard', [
            'locale' => $locale,
            'isRtl' => $locale === 'ar',
            'activeTab' => $activeTab,
            'adminUser' => $request->attributes->get('admin_user'),
            'adminRole' => $request->attributes->get('admin_role'),
            'kpis' => $kpis,
            'rustHealth' => $rustHealth,
            'rustHeatmap' => $rustHeatmap,
            'rustHourlyVolume' => $rustHourlyVolume,
            'rustActiveProviders' => $rustActiveProviders,
            'revenueAnalytics' => $revenueAnalytics,
            'providers' => $providers,
            'reviews' => $reviews,
            'reviewSummary' => $reviewSummary,
            'services' => $services,
            'disputes' => $disputes,
            'recentOrders' => $recentOrders,
            'settings' => $settings,
            'auditLogs' => $auditLogs,
        ]);
    }

    public function hourlyVolumeTelemetry(Request $request): JsonResponse
    {
        $hours = (int) $request->query('hours', 24);
        $hours = in_array($hours, [6, 12, 24, 48], true) ? $hours : 24;

        $telemetry = $this->rustClient->hourlyVolume($hours);

        return response()->json([
            'online' => (bool) ($telemetry['online'] ?? false),
            'data' => $telemetry['data'] ?? null,
            'error' => $telemetry['error'] ?? null,
        ]);
    }

    public function activeProvidersTelemetry(Request $request): JsonResponse
    {
        $region = (string) $request->query('region', 'all');
        $status = (string) $request->query('status', 'all');

        $allowedRegions = ['all', 'riyadh', 'jeddah', 'dammam', 'khobar', 'makkah', 'madinah', 'other'];
        $allowedStatuses = ['all', 'ALL', 'AVAILABLE', 'EN_ROUTE', 'INSPECTING', 'ON_JOB'];

        $safeRegion = in_array($region, $allowedRegions, true) ? $region : 'all';
        $safeStatus = in_array($status, $allowedStatuses, true) ? $status : 'all';

        $telemetry = $this->rustClient->activeProviders($safeRegion, $safeStatus);

        return response()->json([
            'online' => (bool) ($telemetry['online'] ?? false),
            'data' => $telemetry['data'] ?? null,
            'error' => $telemetry['error'] ?? null,
        ]);
    }

    public function revenueAnalyticsTelemetry(Request $request): JsonResponse
    {
        $days = (int) $request->query('days', 30);
        $days = in_array($days, [7, 14, 30, 90], true) ? $days : 30;

        return response()->json([
            'online' => true,
            'data' => $this->revenueAnalytics->build($days),
            'error' => null,
        ]);
    }

    public function decideProvider(Request $request, int $id): RedirectResponse
    {
        $validated = $request->validate([
            'decision' => ['required', 'string', 'in:APPROVE,REJECT,NEEDS_INFO,SUSPEND'],
            'notes' => ['required', 'string', 'max:500'],
            'return_tab' => ['sometimes', 'string', 'in:providers,verification'],
        ]);

        [$actor, $role] = $this->actor($request);
        abort_unless($role->hasPermission('providers.review'), 403, 'Insufficient RBAC permission: providers.review');
        $this->actions->decideProvider($id, $validated['decision'], $validated['notes'], $actor->id, $role->admin_role, $request->ip());

        $targetTab = $validated['return_tab'] ?? 'providers';
        return redirect()->route('admin.dashboard', ['tab' => $targetTab])->with('status', 'Provider KYC decision saved.');
    }

    public function reviewDocument(Request $request, int $providerId, int $documentId): RedirectResponse
    {
        $validated = $request->validate([
            'verification_status' => ['required', 'string', 'in:PENDING,VERIFIED,REJECTED'],
            'rejection_note' => ['nullable', 'string', 'max:255'],
        ]);

        [$actor, $role] = $this->actor($request);
        abort_unless($role->hasPermission('providers.review'), 403, 'Insufficient RBAC permission: providers.review');
        $this->actions->reviewProviderDocument(
            $providerId,
            $documentId,
            $validated['verification_status'],
            $validated['rejection_note'] ?? null,
            $actor->id,
            $role->admin_role,
            $request->ip()
        );

        return redirect()
            ->route('admin.dashboard', ['tab' => 'verification'])
            ->with('status', 'Document verification status updated.');
    }

    public function verifyAllDocuments(Request $request, int $providerId): RedirectResponse
    {
        [$actor, $role] = $this->actor($request);
        abort_unless($role->hasPermission('providers.review'), 403, 'Insufficient RBAC permission: providers.review');
        $updatedCount = $this->actions->verifyAllProviderDocuments(
            $providerId,
            $actor->id,
            $role->admin_role,
            $request->ip()
        );

        return redirect()
            ->route('admin.dashboard', ['tab' => 'verification'])
            ->with('status', "Verified {$updatedCount} document(s).");
    }

    public function createService(Request $request): RedirectResponse
    {
        $validated = $request->validate([
            'slug' => ['required', 'string', 'max:40', 'regex:/^[a-z0-9_]+$/', 'unique:services,slug'],
            'name_ar' => ['required', 'string', 'max:80'],
            'name_en' => ['required', 'string', 'max:80'],
            'base_inspection_fee' => ['required', 'numeric', 'min:0', 'max:10000'],
            'per_km_rate' => ['required', 'numeric', 'min:0', 'max:500'],
            'commission_pct' => ['required', 'numeric', 'min:0', 'max:50'],
            'default_eta_mins' => ['required', 'integer', 'min:5', 'max:240'],
            'requires_dropoff' => ['sometimes', 'boolean'],
            'requires_before_after_photos' => ['sometimes', 'boolean'],
        ]);

        [$actor, $role] = $this->actor($request);
        abort_unless($role->hasPermission('services.manage'), 403, 'Insufficient RBAC permission: services.manage');
        $this->actions->createService($validated, $actor->id, $role->admin_role, $request->ip());

        return redirect()->route('admin.dashboard', ['tab' => 'services'])->with('status', 'Service added to catalog.');
    }

    public function toggleService(Request $request, string $slug): RedirectResponse
    {
        $validated = $request->validate([
            'is_active' => ['required', 'boolean'],
        ]);

        [$actor, $role] = $this->actor($request);
        abort_unless($role->hasPermission('services.manage'), 403, 'Insufficient RBAC permission: services.manage');
        $this->actions->toggleService($slug, (bool) $validated['is_active'], $actor->id, $role->admin_role, $request->ip());

        return redirect()->route('admin.dashboard', ['tab' => 'services'])->with('status', 'Service availability updated.');
    }

    public function resolveDispute(Request $request, int $id): RedirectResponse
    {
        $validated = $request->validate([
            'refund_amount_sar' => ['required', 'numeric', 'min:0', 'max:50000'],
            'resolution_note' => ['required', 'string', 'max:1000'],
        ]);

        [$actor, $role] = $this->actor($request);
        abort_unless($role->hasPermission('disputes.resolve'), 403, 'Insufficient RBAC permission: disputes.resolve');
        $this->actions->resolveDispute($id, (float) $validated['refund_amount_sar'], $validated['resolution_note'], $actor->id, $role->admin_role, $request->ip());

        return redirect()->route('admin.dashboard', ['tab' => 'disputes'])->with('status', 'Dispute resolved and logged.');
    }

    public function updateSettings(Request $request): RedirectResponse
    {
        $validated = $request->validate([
            'default_commission_pct' => ['required', 'integer', 'min:1', 'max:45'],
            'sla_late_credit_pct' => ['required', 'integer', 'min:0', 'max:50'],
            'dispatch_wave_seconds' => ['required', 'integer', 'min:20', 'max:300'],
        ]);

        [$actor, $role] = $this->actor($request);
        abort_unless($role->hasPermission('settings.manage'), 403, 'Insufficient RBAC permission: settings.manage');
        $this->actions->updateSettings(
            (int) $validated['default_commission_pct'],
            (int) $validated['sla_late_credit_pct'],
            (int) $validated['dispatch_wave_seconds'],
            $actor->id,
            $role->admin_role,
            $request->ip()
        );

        return redirect()->route('admin.dashboard', ['tab' => 'settings'])->with('status', 'Platform settings updated.');
    }

    public function triggerWave(Request $request, int $orderId): RedirectResponse
    {
        [, $role] = $this->actor($request);
        abort_unless($role->hasPermission('dispatch.manage'), 403, 'Insufficient RBAC permission: dispatch.manage');
        $waveNo = (int) $request->input('wave_no', 1);
        $res = $this->rustClient->triggerDispatchWave($orderId, $waveNo);

        if (!$res['ok']) {
            return redirect()->route('admin.dashboard', ['tab' => 'overview'])->withErrors(['rust' => $res['error'] ?? 'Rust dispatch failed']);
        }

        return redirect()->route('admin.dashboard', ['tab' => 'overview'])->with('status', 'Rust dispatch wave triggered.');
    }

    /**
     * @return array{0: User, 1: AdminRole}
     */
    private function actor(Request $request): array
    {
        return [
            $request->attributes->get('admin_user'),
            $request->attributes->get('admin_role'),
        ];
    }
}
