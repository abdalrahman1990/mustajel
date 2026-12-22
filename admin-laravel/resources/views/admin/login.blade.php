@php
    $isRtl = ($locale ?? 'ar') === 'ar';
@endphp
<x-layouts.app :locale="$locale" :title="$isRtl ? 'تسجيل دخول الإدارة — مستعجل' : 'Admin Sign In — Mosta\'jel'">
    <div class="min-h-screen flex flex-col items-center justify-center px-4 py-10 bg-gradient-to-br from-emerald-950 via-slate-900 to-emerald-900">
        <div class="w-full max-w-md bg-white rounded-3xl shadow-2xl p-8 border border-emerald-900/10">
            <div class="flex items-center justify-between mb-6">
                <div class="flex items-center gap-3">
                    <x-ninja-logo size="48" />
                    <div>
                        <h1 class="text-xl font-extrabold text-slate-900">{{ $isRtl ? 'مستعجل — غرفة العمليات' : "Mosta'jel Ops" }}</h1>
                        <p class="text-xs text-emerald-700 font-semibold">Laravel 11 + Rust Axum Dispatch</p>
                    </div>
                </div>
                <a href="{{ route('locale.switch', $isRtl ? 'en' : 'ar') }}"
                   class="text-xs font-bold px-3 py-1.5 rounded-full bg-slate-100 hover:bg-slate-200 text-slate-700">
                    {{ $isRtl ? 'EN' : 'عربي' }}
                </a>
            </div>

            @if($errors->any())
                <div class="mb-5 rounded-2xl bg-rose-50 border border-rose-200 px-4 py-3 text-sm text-rose-700">
                    {{ $errors->first() }}
                </div>
            @endif

            @if($needsFirstRunClaim)
                <div class="mb-5 rounded-2xl bg-amber-50 border border-amber-200 px-4 py-3 text-xs text-amber-900 leading-relaxed">
                    {{ $isRtl
                        ? 'الإعداد الأولي للنظام: لم يتم تعيين مسؤول أعلى بعد. أنشئ حساب المدير العام الأول الآن (يُغلق تلقائياً بعد الإنشاء).'
                        : 'First-Run Setup: No SUPER_ADMIN is claimed yet. Claim the initial admin account below (locks automatically once claimed).' }}
                </div>
                <form method="POST" action="{{ route('admin.claim') }}" class="space-y-4">
                    @csrf
                    <div>
                        <label class="block text-xs font-bold text-slate-700 mb-1">{{ $isRtl ? 'الاسم الكامل' : 'Full Name' }}</label>
                        <input type="text" name="full_name" required minlength="3"
                               value="{{ old('full_name') }}"
                               placeholder="{{ $isRtl ? 'مدير العمليات' : 'Operations Director' }}"
                               class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-emerald-600 focus:outline-none">
                    </div>
                    <div>
                        <label class="block text-xs font-bold text-slate-700 mb-1">{{ $isRtl ? 'رقم الجوال السعودي (+966)' : 'Saudi Phone (+966)' }}</label>
                        <input type="text" name="phone_e164" required pattern="^\+9665[0-9]{8}$"
                               value="{{ old('phone_e164') }}" placeholder="+966501234567" dir="ltr"
                               class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-emerald-600 focus:outline-none">
                    </div>
                    <div>
                        <label class="block text-xs font-bold text-slate-700 mb-1">{{ $isRtl ? 'كلمة مرور لوحة التحكم (10+ أحرف)' : 'Admin Console Passcode (10+ chars)' }}</label>
                        <input type="password" name="passcode" required minlength="10"
                               class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-emerald-600 focus:outline-none">
                    </div>
                    <button type="submit"
                            class="w-full rounded-xl bg-emerald-700 hover:bg-emerald-800 text-white font-bold py-3 text-sm transition">
                        {{ $isRtl ? 'تفعيل حساب المدير العام' : 'Claim SUPER_ADMIN Console' }}
                    </button>
                </form>
            @else
                <form method="POST" action="{{ route('admin.login.submit') }}" class="space-y-4">
                    @csrf
                    <div>
                        <label class="block text-xs font-bold text-slate-700 mb-1">{{ $isRtl ? 'رقم الجوال السعودي (+966)' : 'Saudi Phone (+966)' }}</label>
                        <input type="text" name="phone_e164" required pattern="^\+9665[0-9]{8}$"
                               value="{{ old('phone_e164') }}" placeholder="+966501234567" dir="ltr"
                               class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-emerald-600 focus:outline-none">
                    </div>
                    <div>
                        <label class="block text-xs font-bold text-slate-700 mb-1">{{ $isRtl ? 'رمز دخول الإدارة' : 'Admin Passcode' }}</label>
                        <input type="password" name="passcode" required
                               class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm focus:border-emerald-600 focus:outline-none">
                    </div>
                    <button type="submit"
                            class="w-full rounded-xl bg-emerald-700 hover:bg-emerald-800 text-white font-bold py-3 text-sm transition">
                        {{ $isRtl ? 'دخول غرفة العمليات' : 'Sign In to Operations Console' }}
                    </button>
                </form>
            @endif

            <p class="mt-6 text-center text-[11px] text-slate-400">
                &copy; 2026 Blue Byte Company (شركة بلو بايت) &bull; UNLICENSED
            </p>
        </div>
    </div>
</x-layouts.app>
