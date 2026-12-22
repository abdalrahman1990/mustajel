<?php

namespace App\Http\Controllers;

use App\Models\AdminRole;
use App\Models\PlatformSetting;
use App\Models\User;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;
use Illuminate\View\View;

class AdminAuthController extends Controller
{
    public function showLogin(Request $request): View|RedirectResponse
    {
        if ($request->session()->has('admin_user_id')) {
            return redirect()->route('admin.dashboard');
        }

        $hasAdmin = AdminRole::query()->exists();
        $envPasscode = (string) config('mostajel.admin_bootstrap_passcode', '');
        $needsFirstRunClaim = !$hasAdmin && $envPasscode === '';

        return view('admin.login', [
            'needsFirstRunClaim' => $needsFirstRunClaim,
            'locale' => $request->session()->get('locale', 'ar'),
        ]);
    }

    public function claimBootstrap(Request $request): RedirectResponse
    {
        $envPasscode = (string) config('mostajel.admin_bootstrap_passcode', '');
        if ($envPasscode !== '') {
            return back()->withErrors(['passcode' => 'Bootstrap claim is disabled while ADMIN_BOOTSTRAP_PASSCODE is configured.']);
        }

        $validated = $request->validate([
            'full_name' => ['required', 'string', 'min:3', 'max:120'],
            'phone_e164' => ['required', 'string', 'regex:/^\+9665[0-9]{8}$/'],
            'passcode' => ['required', 'string', 'min:10', 'max:128'],
        ]);

        $adminUser = DB::transaction(function () use ($validated) {
            if (AdminRole::query()->lockForUpdate()->exists()) {
                return null;
            }

            $user = User::query()->where('phone_e164', $validated['phone_e164'])->first();
            if (!$user) {
                $user = User::create([
                    'phone_e164' => $validated['phone_e164'],
                    'full_name' => $validated['full_name'],
                    'role' => 'ADMIN',
                    'preferred_lang' => 'ar',
                    'city' => 'Riyadh',
                    'is_active' => true,
                ]);
            } else {
                $user->role = 'ADMIN';
                $user->full_name = $validated['full_name'];
                $user->is_active = true;
                $user->save();
            }

            AdminRole::create([
                'user_id' => $user->id,
                'admin_role' => 'SUPER_ADMIN',
                'permissions_json' => ['*'],
                'assigned_by' => $user->id,
            ]);

            PlatformSetting::updateOrCreate(
                ['setting_key' => 'admin_console_passcode_hash'],
                [
                    'setting_value_json' => ['hash' => Hash::make($validated['passcode'])],
                    'updated_by_admin_id' => $user->id,
                ]
            );

            return $user;
        });

        if (!$adminUser) {
            return back()->withErrors(['passcode' => 'Admin console has already been claimed. Please sign in.']);
        }

        $request->session()->regenerate();
        $request->session()->put('admin_user_id', $adminUser->id);

        return redirect()->route('admin.dashboard');
    }

    public function login(Request $request): RedirectResponse
    {
        $validated = $request->validate([
            'phone_e164' => ['required', 'string', 'regex:/^\+9665[0-9]{8}$/'],
            'passcode' => ['required', 'string', 'min:6', 'max:128'],
        ]);

        $user = User::query()
            ->where('phone_e164', $validated['phone_e164'])
            ->where('is_active', true)
            ->first();

        $adminRole = $user ? AdminRole::query()->where('user_id', $user->id)->first() : null;

        if (!$user || !$adminRole) {
            return back()->withErrors(['phone_e164' => 'Invalid admin credentials or inactive account.'])->withInput();
        }

        $envPasscode = (string) config('mostajel.admin_bootstrap_passcode', '');
        $storedHash = PlatformSetting::find('admin_console_passcode_hash')?->setting_value_json['hash'] ?? null;

        $verified = false;
        if ($envPasscode !== '' && hash_equals($envPasscode, $validated['passcode'])) {
            $verified = true;
        } elseif (is_string($storedHash) && $storedHash !== '' && Hash::check($validated['passcode'], $storedHash)) {
            $verified = true;
        }

        if (!$verified) {
            return back()->withErrors(['passcode' => 'Invalid admin passcode.'])->withInput();
        }

        $request->session()->regenerate();
        $request->session()->put('admin_user_id', $user->id);

        return redirect()->route('admin.dashboard');
    }

    public function logout(Request $request): RedirectResponse
    {
        $request->session()->invalidate();
        $request->session()->regenerateToken();

        return redirect()->route('admin.login');
    }

    public function switchLocale(Request $request, string $locale): RedirectResponse
    {
        if (in_array($locale, ['ar', 'en'], true)) {
            $request->session()->put('locale', $locale);
        }

        return back();
    }
}
