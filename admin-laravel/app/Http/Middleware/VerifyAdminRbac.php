<?php

namespace App\Http\Middleware;

use App\Models\AdminRole;
use App\Models\AuthSession;
use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

class VerifyAdminRbac
{
    public function handle(Request $request, Closure $next, ?string $requiredPermission = null): Response
    {
        $header = (string) $request->header('Authorization', '');
        if (!str_starts_with($header, 'Bearer ')) {
            return response()->json(['error' => 'Missing Bearer token'], 401);
        }

        $plainToken = trim(substr($header, 7));
        if ($plainToken === '') {
            return response()->json(['error' => 'Empty Bearer token'], 401);
        }

        $tokenHash = hash('sha256', $plainToken);

        $session = AuthSession::query()
            ->with('user')
            ->where('token_hash', $tokenHash)
            ->where('account_type', 'ADMIN')
            ->whereNull('revoked_at')
            ->where('expires_at', '>', now())
            ->first();

        if (!$session || !$session->user || !$session->user->is_active) {
            return response()->json(['error' => 'Invalid or expired admin session'], 401);
        }

        $adminRole = AdminRole::query()->where('user_id', $session->user_id)->first();
        if (!$adminRole) {
            return response()->json(['error' => 'Admin role assignment not found'], 403);
        }

        if ($requiredPermission !== null && !$adminRole->hasPermission($requiredPermission)) {
            return response()->json(['error' => 'Insufficient RBAC permission: '.$requiredPermission], 403);
        }

        $request->attributes->set('admin_user', $session->user);
        $request->attributes->set('admin_role', $adminRole);

        return $next($request);
    }
}
