<?php

namespace App\Http\Middleware;

use App\Models\AdminRole;
use App\Models\User;
use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

class VerifyAdminWebSession
{
    public function handle(Request $request, Closure $next): Response
    {
        $userId = $request->session()->get('admin_user_id');
        if (!$userId) {
            return redirect()->route('admin.login');
        }

        $user = User::query()->where('id', $userId)->where('is_active', true)->first();
        $role = $user ? AdminRole::query()->where('user_id', $user->id)->first() : null;

        if (!$user || !$role) {
            $request->session()->invalidate();
            return redirect()->route('admin.login');
        }

        $request->attributes->set('admin_user', $user);
        $request->attributes->set('admin_role', $role);

        return $next($request);
    }
}
