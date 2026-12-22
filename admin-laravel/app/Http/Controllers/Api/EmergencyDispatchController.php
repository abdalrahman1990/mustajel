<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\AdminRole;
use App\Models\Order;
use App\Models\Provider;
use App\Models\User;
use App\Services\EmergencyDispatchService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class EmergencyDispatchController extends Controller
{
    public function __construct(private readonly EmergencyDispatchService $dispatchService) {}

    public function index(Request $request): JsonResponse
    {
        [$actor, $accountType, $adminRole] = $this->actorContext($request);

        $query = Order::query()
            ->with(['service', 'provider', 'customer'])
            ->orderByDesc('created_at')
            ->limit(50);

        $status = $request->query('status');
        if (is_string($status) && in_array($status, ['NEW', 'ACCEPTED', 'ON_THE_WAY', 'INSPECTING', 'AWAITING_PRICE_APPROVAL', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED', 'DISPUTED'], true)) {
            $query->where('status', $status);
        }

        if ($accountType === 'ADMIN') {
            if (!$adminRole || !$adminRole->hasPermission('dispatch.manage')) {
                return response()->json(['error' => 'Insufficient RBAC permission: dispatch.manage'], 403);
            }
        } elseif ($accountType === 'PROVIDER') {
            $providerId = Provider::query()->where('user_id', $actor->id)->value('id');
            if (!$providerId) {
                return response()->json([]);
            }
            $query->where('provider_id', $providerId);
        } else {
            $query->where('customer_id', $actor->id);
        }

        return response()->json($query->get());
    }

    public function show(Request $request, int $orderId): JsonResponse
    {
        $order = Order::query()->with(['service', 'provider', 'customer'])->findOrFail($orderId);
        if (!$this->canAccessOrder($request, $order)) {
            return response()->json(['error' => 'Forbidden'], 403);
        }

        return response()->json($order);
    }

    public function store(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'service_slug' => ['required', 'string', 'max:40'],
            'pickup_lat' => ['required', 'numeric', 'between:-90,90'],
            'pickup_lng' => ['required', 'numeric', 'between:-180,180'],
            'pickup_address_ar' => ['required', 'string', 'max:255'],
            'pickup_address_en' => ['required', 'string', 'max:255'],
            'promised_eta_mins' => ['sometimes', 'integer', 'min:5', 'max:180'],
            'estimated_min' => ['sometimes', 'numeric', 'min:0', 'max:50000'],
            'estimated_max' => ['sometimes', 'numeric', 'min:0', 'max:50000'],
            'payment_method' => ['sometimes', 'string', 'in:MADA,CARD,APPLE_PAY,CASH,WALLET'],
        ]);

        [$actor, $accountType] = $this->actorContext($request);
        $result = $this->dispatchService->createEmergencyRequest(
            $actor,
            $accountType,
            $validated,
            $request->ip()
        );

        return response()->json($result, 201);
    }

    public function dispatchWave(Request $request, int $orderId): JsonResponse
    {
        $order = Order::query()->findOrFail($orderId);
        [$actor, $accountType, $adminRole] = $this->actorContext($request);

        $isAdminAllowed = $accountType === 'ADMIN' && $adminRole && $adminRole->hasPermission('dispatch.manage');
        $isOwner = $order->customer_id === $actor->id;

        if (!$isAdminAllowed && !$isOwner) {
            return response()->json(['error' => 'Forbidden'], 403);
        }

        $validated = $request->validate([
            'wave_no' => ['sometimes', 'integer', 'min:1', 'max:5'],
        ]);

        $result = $this->dispatchService->dispatchWave(
            $orderId,
            (int) ($validated['wave_no'] ?? 1),
            $actor,
            $accountType === 'ADMIN' && $adminRole ? $adminRole->admin_role : $accountType,
            $request->ip()
        );

        return response()->json($result);
    }

    public function assignProvider(Request $request, int $orderId): JsonResponse
    {
        $validated = $request->validate([
            'provider_id' => ['required', 'integer', 'min:1'],
            'reason' => ['required', 'string', 'max:255'],
        ]);

        /** @var User $actor */
        $actor = $request->attributes->get('admin_user');
        /** @var AdminRole $adminRole */
        $adminRole = $request->attributes->get('admin_role');

        $order = $this->dispatchService->assignProvider(
            $orderId,
            (int) $validated['provider_id'],
            $validated['reason'],
            $actor,
            $adminRole->admin_role,
            $request->ip()
        );

        return response()->json($order);
    }

    public function updateStatus(Request $request, int $orderId): JsonResponse
    {
        $order = Order::query()->findOrFail($orderId);
        if (!$this->canAccessOrder($request, $order)) {
            return response()->json(['error' => 'Forbidden'], 403);
        }

        $validated = $request->validate([
            'status' => ['required', 'string', 'in:ACCEPTED,ON_THE_WAY,INSPECTING,AWAITING_PRICE_APPROVAL,IN_PROGRESS,COMPLETED,CANCELLED,DISPUTED'],
            'final_total_sar' => ['sometimes', 'numeric', 'min:0', 'max:100000'],
        ]);

        [$actor, $accountType, $adminRole] = $this->actorContext($request);

        if ($accountType === 'CLIENT' && !in_array($validated['status'], ['CANCELLED', 'DISPUTED'], true)) {
            return response()->json(['error' => 'Clients can only cancel or dispute an active request'], 403);
        }

        $updated = $this->dispatchService->transitionOrderStatus(
            $orderId,
            $validated['status'],
            $actor,
            $accountType === 'ADMIN' && $adminRole ? $adminRole->admin_role : $accountType,
            isset($validated['final_total_sar']) ? (float) $validated['final_total_sar'] : null,
            $request->ip()
        );

        return response()->json($updated);
    }

    /**
     * @return array{0: User, 1: string, 2: ?AdminRole}
     */
    private function actorContext(Request $request): array
    {
        /** @var User $actor */
        $actor = $request->attributes->get('auth_user') ?? $request->attributes->get('admin_user');
        $accountType = (string) ($request->attributes->get('auth_account_type') ?? 'ADMIN');
        /** @var ?AdminRole $adminRole */
        $adminRole = $request->attributes->get('admin_role');
        return [$actor, $accountType, $adminRole];
    }

    private function canAccessOrder(Request $request, Order $order): bool
    {
        [$actor, $accountType, $adminRole] = $this->actorContext($request);
        if ($accountType === 'ADMIN' && $adminRole && $adminRole->hasPermission('dispatch.manage')) {
            return true;
        }
        if ($order->customer_id === $actor->id) {
            return true;
        }
        if ($accountType === 'PROVIDER') {
            $providerId = Provider::query()->where('user_id', $actor->id)->value('id');
            return $providerId !== null && (int) $order->provider_id === (int) $providerId;
        }
        return false;
    }
}
