<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\AdminRole;
use App\Models\Provider;
use App\Models\User;
use App\Services\EmergencyDispatchService;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class ProviderStatusController extends Controller
{
    public function __construct(private readonly EmergencyDispatchService $dispatchService) {}

    public function updateMyStatus(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'is_online' => ['sometimes', 'boolean'],
            'estimated_arrival_mins' => ['sometimes', 'integer', 'min:5', 'max:120'],
            'lat' => ['required_with:lng', 'numeric', 'between:-90,90'],
            'lng' => ['required_with:lat', 'numeric', 'between:-180,180'],
            'heading_deg' => ['sometimes', 'integer', 'min:0', 'max:359'],
        ]);

        /** @var User $actor */
        $actor = $request->attributes->get('auth_user');
        $provider = Provider::query()->where('user_id', $actor->id)->first();
        if (!$provider) {
            return response()->json(['error' => 'Provider profile not found for current user'], 404);
        }

        $updated = $this->dispatchService->updateProviderStatus(
            $provider,
            $validated,
            $actor,
            'PROVIDER',
            $request->ip()
        );

        return response()->json([
            'provider_id' => (string) $updated->id,
            'status' => $updated->status,
            'is_online' => (bool) $updated->is_online,
            'estimated_arrival_mins' => (int) $updated->estimated_arrival_mins,
        ]);
    }

    public function acceptOffer(Request $request, int $orderId): JsonResponse
    {
        /** @var User $actor */
        $actor = $request->attributes->get('auth_user');
        $order = $this->dispatchService->acceptWaveOffer($orderId, $actor, $request->ip());

        return response()->json($order);
    }

    public function adminUpdateStatus(Request $request, int $providerId): JsonResponse
    {
        $validated = $request->validate([
            'is_online' => ['sometimes', 'boolean'],
            'estimated_arrival_mins' => ['sometimes', 'integer', 'min:5', 'max:120'],
            'lat' => ['required_with:lng', 'numeric', 'between:-90,90'],
            'lng' => ['required_with:lat', 'numeric', 'between:-180,180'],
            'heading_deg' => ['sometimes', 'integer', 'min:0', 'max:359'],
        ]);

        $provider = Provider::query()->findOrFail($providerId);
        /** @var User $actor */
        $actor = $request->attributes->get('admin_user');
        /** @var AdminRole $adminRole */
        $adminRole = $request->attributes->get('admin_role');

        $updated = $this->dispatchService->updateProviderStatus(
            $provider,
            $validated,
            $actor,
            $adminRole->admin_role,
            $request->ip()
        );

        return response()->json([
            'provider_id' => (string) $updated->id,
            'status' => $updated->status,
            'is_online' => (bool) $updated->is_online,
            'estimated_arrival_mins' => (int) $updated->estimated_arrival_mins,
        ]);
    }
}
