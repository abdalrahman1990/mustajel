<?php

namespace App\Http\Middleware;

use App\Models\AdminRole;
use App\Models\AuthSession;
use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

class VerifyBearerSession
{
    public function handle(Request $request, Closure $next, ?string $allowedTypes = null): Response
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
            ->whereNull('revoked_at')
            ->where('expires_at', '>', now())
            ->first();

        if (!$session || !$session->user || !$session->user->is_active) {
            return response()->json(['error' => 'Invalid or expired session'], 401);
        }

        if ($allowedTypes !== null && $allowedTypes !== '') {
            $allowed = array_map('trim', explode('|', $allowedTypes));
            if (!in_array($session->account_type, $allowed, true)) {
                return response()->json(['error' => 'Forbidden for account type '.$session->account_type], 403);
            }
        }

        if ($session->account_type === 'ADMIN') {
            $adminRole = AdminRole::query()->where('user_id', $session->user_id)->first();
            if ($adminRole) {
                $request->attributes->set('admin_role', $adminRole);
            }
        }

        $request->attributes->set('auth_user', $session->user);
        $request->attributes->set('auth_account_type', $session->account_type);

        return $next($request);
    }
}
