@php
    $docTypeLabels = [
        'NATIONAL_ID' => $t('الهوية الوطنية', 'National ID'),
        'IQAMA' => $t('الإقامة', 'Iqama'),
        'CR_LICENSE' => $t('السجل التجاري / الرخصة', 'CR / Commercial License'),
        'VEHICLE_REG' => $t('استمارة المركبة', 'Vehicle Registration'),
        'INSURANCE' => $t('وثيقة التأمين', 'Insurance Policy'),
        'CERT' => $t('الشهادة الفنية', 'Technical Certificate'),
    ];
    $docStatusClasses = [
        'VERIFIED' => 'bg-emerald-100 text-emerald-800 border-emerald-200',
        'PENDING' => 'bg-amber-100 text-amber-900 border-amber-200',
        'REJECTED' => 'bg-rose-100 text-rose-800 border-rose-200',
    ];
    $isSafeDocUrl = static function (?string $url): bool {
        if (!$url) {
            return false;
        }
        $trimmed = trim($url);
        return str_starts_with($trimmed, 'https://')
            || str_starts_with($trimmed, 'http://')
            || (str_starts_with($trimmed, '/') && !str_starts_with($trimmed, '//'));
    };
@endphp

<div class="space-y-6">
    <!-- Verification KPI Strip -->
    <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <div class="bg-white rounded-2xl p-5 border border-[#E2E8E4] shadow-sm">
            <div class="text-xs font-bold text-slate-500">{{ $t('مقدمو الخدمة في الطابور', 'Providers in Queue') }}</div>
            <div class="text-3xl font-extrabold text-slate-900 mt-1">{{ $kpis['pending_providers'] }}</div>
            <div class="text-xs text-slate-500 font-semibold mt-1">{{ $t('إجمالي المزودين:', 'Total:') }} {{ $providers->count() }}</div>
        </div>
        <div class="bg-amber-50/70 rounded-2xl p-5 border border-amber-200/80 shadow-sm">
            <div class="text-xs font-bold text-amber-800">{{ $t('مستندات بانتظار التحقق', 'Pending Documents') }}</div>
            <div class="text-3xl font-extrabold text-amber-900 mt-1">{{ $kpis['pending_docs'] }}</div>
            <div class="text-xs text-amber-700 font-semibold mt-1">{{ $t('هوية / رخص / شهادات', 'ID / Licenses / Certs') }}</div>
        </div>
        <div class="bg-emerald-50/70 rounded-2xl p-5 border border-emerald-200/80 shadow-sm">
            <div class="text-xs font-bold text-emerald-800">{{ $t('مستندات موثقة', 'Verified Documents') }}</div>
            <div class="text-3xl font-extrabold text-emerald-900 mt-1">{{ $kpis['verified_docs'] }}</div>
            <div class="text-xs text-emerald-700 font-semibold mt-1">{{ $t('معتمدة للتفعيل', 'Cleared for activation') }}</div>
        </div>
        <div class="bg-rose-50/70 rounded-2xl p-5 border border-rose-200/80 shadow-sm">
            <div class="text-xs font-bold text-rose-800">{{ $t('مستندات مرفوضة', 'Rejected Documents') }}</div>
            <div class="text-3xl font-extrabold text-rose-900 mt-1">{{ $kpis['rejected_docs'] }}</div>
            <div class="text-xs text-rose-700 font-semibold mt-1">{{ $t('يتطلب إعادة رفع', 'Requires re-upload') }}</div>
        </div>
    </div>

    <!-- Verification Queue -->
    <section class="space-y-5">
        @forelse($providers as $provider)
            @php
                $docs = $provider->documents;
                $totalDocs = $docs->count();
                $verifiedCount = $docs->where('verification_status', 'VERIFIED')->count();
                $pendingCount = $docs->where('verification_status', 'PENDING')->count();
                $rejectedCount = $docs->where('verification_status', 'REJECTED')->count();
                $progressPct = $totalDocs > 0 ? (int) round(($verifiedCount / $totalDocs) * 100) : 0;
                $hasIdDoc = $docs->whereIn('doc_type', ['NATIONAL_ID', 'IQAMA'])->where('verification_status', 'VERIFIED')->isNotEmpty();
                $hasLicenseDoc = $docs->whereIn('doc_type', ['CR_LICENSE', 'CERT', 'VEHICLE_REG'])->where('verification_status', 'VERIFIED')->isNotEmpty();
                $allCleared = $totalDocs > 0 && $pendingCount === 0 && $rejectedCount === 0;
            @endphp

            <article class="bg-white rounded-3xl p-6 border border-[#E2E8E4] shadow-sm space-y-5">
                <!-- Provider Header + Progress -->
                <div class="flex flex-col lg:flex-row lg:items-center justify-between gap-4 border-b border-slate-100 pb-4">
                    <div class="space-y-1.5">
                        <div class="flex flex-wrap items-center gap-2.5">
                            <h3 class="text-base font-extrabold text-slate-900">
                                {{ $isRtl ? $provider->display_name_ar : $provider->display_name_en }}
                            </h3>
                            <span class="px-2.5 py-0.5 rounded-full text-[11px] font-bold {{ $provider->status === 'APPROVED' ? 'bg-emerald-100 text-emerald-800' : ($provider->status === 'NEEDS_INFO' ? 'bg-amber-100 text-amber-900' : ($provider->status === 'REJECTED' || $provider->status === 'SUSPENDED' ? 'bg-rose-100 text-rose-800' : 'bg-sky-100 text-sky-800')) }}">
                                {{ $provider->status }}
                            </span>
                            <span class="px-2 py-0.5 rounded-md bg-slate-100 text-slate-600 text-[11px] font-bold">
                                {{ $provider->provider_type }}
                            </span>
                        </div>
                        <div class="text-xs text-slate-500">
                            {{ $provider->user?->full_name }} &bull;
                            <span dir="ltr">{{ $provider->user?->phone_e164 }}</span> &bull;
                            {{ $provider->user?->city ?? 'Riyadh' }}
                        </div>
                        <div class="flex flex-wrap items-center gap-2 pt-1 text-[11px] font-bold">
                            <span class="px-2.5 py-0.5 rounded-full {{ $hasIdDoc ? 'bg-emerald-50 text-emerald-800 border border-emerald-200' : 'bg-slate-100 text-slate-500 border border-slate-200' }}">
                                {{ $hasIdDoc ? '✓' : '○' }} {{ $t('الهوية / الإقامة موثقة', 'ID / Iqama Verified') }}
                            </span>
                            <span class="px-2.5 py-0.5 rounded-full {{ $hasLicenseDoc ? 'bg-emerald-50 text-emerald-800 border border-emerald-200' : 'bg-slate-100 text-slate-500 border border-slate-200' }}">
                                {{ $hasLicenseDoc ? '✓' : '○' }} {{ $t('الرخصة / الشهادة موثقة', 'License / Cert Verified') }}
                            </span>
                        </div>
                    </div>

                    <div class="flex flex-col sm:flex-row sm:items-center gap-3 min-w-[240px]">
                        <div class="flex-1">
                            <div class="flex justify-between text-[11px] font-bold text-slate-600 mb-1">
                                <span>{{ $t('تقدم التوثيق', 'Verification Progress') }}</span>
                                <span dir="ltr">{{ $verifiedCount }} / {{ $totalDocs }} ({{ $progressPct }}%)</span>
                            </div>
                            <div class="w-full h-2.5 rounded-full bg-slate-100 overflow-hidden">
                                <div class="h-full rounded-full {{ $allCleared ? 'bg-[#0A5C43]' : ($rejectedCount > 0 ? 'bg-rose-500' : 'bg-[#B58320]') }}" style="width: {{ $progressPct }}%"></div>
                            </div>
                        </div>

                        @if($totalDocs > 0 && ($pendingCount > 0 || $rejectedCount > 0))
                            <form method="POST" action="{{ route('admin.providers.documents.verify_all', $provider->id) }}">
                                @csrf
                                <button type="submit" class="px-3.5 py-2 rounded-xl bg-[#0A5C43] hover:bg-[#084B36] text-white text-xs font-bold whitespace-nowrap transition">
                                    {{ $t('اعتماد جميع المستندات', 'Verify All Docs') }}
                                </button>
                            </form>
                        @endif
                    </div>
                </div>

                <!-- Documents Grid -->
                @if($docs->isEmpty())
                    <div class="rounded-2xl border border-dashed border-slate-300 bg-slate-50 p-5 text-center text-xs text-slate-500">
                        {{ $t('لم يرفع مقدم الخدمة أي مستندات هوية أو تراخيص بعد.', 'No ID or license documents uploaded yet by this provider.') }}
                    </div>
                @else
                    <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                        @foreach($docs as $doc)
                            <div class="rounded-2xl border border-slate-200 bg-[#F7F8F6]/70 p-4 flex flex-col justify-between gap-3">
                                <div class="space-y-2">
                                    <div class="flex items-start justify-between gap-2">
                                        <div>
                                            <div class="text-sm font-extrabold text-slate-900">
                                                {{ $docTypeLabels[$doc->doc_type] ?? $doc->doc_type }}
                                            </div>
                                            <div class="text-[11px] text-slate-500 font-mono">
                                                {{ $doc->doc_type }} &bull; #{{ $doc->id }}
                                            </div>
                                        </div>
                                        <span class="px-2.5 py-0.5 rounded-full text-[11px] font-bold border {{ $docStatusClasses[$doc->verification_status] ?? 'bg-slate-100 text-slate-700 border-slate-200' }}">
                                            {{ $doc->verification_status }}
                                        </span>
                                    </div>

                                    @if($isSafeDocUrl($doc->file_url))
                                        <a href="{{ $doc->file_url }}" target="_blank" rel="noopener noreferrer"
                                           class="inline-flex items-center gap-1.5 text-xs font-bold text-[#0B8274] hover:underline">
                                            {{ $t('فتح ومراجعة المستند ↗', 'Open & Inspect Document ↗') }}
                                        </a>
                                    @else
                                        <span class="text-xs text-slate-400">
                                            {{ $t('رابط المستند غير صالح أو غير متاح', 'Document URL unavailable or unsafe') }}
                                        </span>
                                    @endif

                                    @if($doc->rejection_note)
                                        <div class="rounded-xl bg-rose-50 border border-rose-200 px-3 py-2 text-xs font-semibold text-rose-800">
                                            {{ $t('سبب الرفض:', 'Rejection Note:') }} {{ $doc->rejection_note }}
                                        </div>
                                    @endif
                                </div>

                                <!-- Per-document approval controls -->
                                <div class="space-y-2 pt-2 border-t border-slate-200/70">
                                    <div class="flex flex-wrap items-center gap-2">
                                        <form method="POST" action="{{ route('admin.providers.documents.review', [$provider->id, $doc->id]) }}">
                                            @csrf
                                            <input type="hidden" name="verification_status" value="VERIFIED">
                                            <button type="submit" class="px-3 py-1.5 rounded-xl bg-emerald-700 hover:bg-emerald-800 text-white text-xs font-bold transition">
                                                {{ $t('اعتماد المستند', 'Approve') }}
                                            </button>
                                        </form>

                                        @if($doc->verification_status !== 'PENDING')
                                            <form method="POST" action="{{ route('admin.providers.documents.review', [$provider->id, $doc->id]) }}">
                                                @csrf
                                                <input type="hidden" name="verification_status" value="PENDING">
                                                <button type="submit" class="px-3 py-1.5 rounded-xl bg-slate-200 hover:bg-slate-300 text-slate-800 text-xs font-bold transition">
                                                    {{ $t('إعادة للمراجعة', 'Reset') }}
                                                </button>
                                            </form>
                                        @endif
                                    </div>

                                    <form method="POST" action="{{ route('admin.providers.documents.review', [$provider->id, $doc->id]) }}" class="flex items-center gap-2">
                                        @csrf
                                        <input type="hidden" name="verification_status" value="REJECTED">
                                        <input type="text" name="rejection_note" required maxlength="255"
                                               value="{{ $doc->rejection_note }}"
                                               placeholder="{{ $t('سبب الرفض (مطلوب)...', 'Rejection reason (required)...') }}"
                                               class="flex-1 min-w-0 rounded-xl border border-slate-300 bg-white px-3 py-1.5 text-xs">
                                        <button type="submit" class="px-3 py-1.5 rounded-xl bg-rose-600 hover:bg-rose-700 text-white text-xs font-bold whitespace-nowrap transition">
                                            {{ $t('رفض', 'Reject') }}
                                        </button>
                                    </form>
                                </div>
                            </div>
                        @endforeach
                    </div>
                @endif

                <!-- Final Provider Activation Decision -->
                <div class="rounded-2xl bg-slate-50 border border-slate-200/80 p-4 flex flex-col lg:flex-row lg:items-center justify-between gap-3">
                    <div class="text-xs">
                        @if($allCleared)
                            <span class="font-extrabold text-emerald-800">
                                {{ $t('جميع المستندات معتمدة — جاهز لتفعيل الحساب للعمل.', 'All uploaded documents verified — ready to approve provider.') }}
                            </span>
                        @else
                            <span class="font-bold text-amber-800">
                                {{ $t("تنبيه: لا يزال هناك {$pendingCount} معلق و {$rejectedCount} مرفوض.", "Note: {$pendingCount} pending and {$rejectedCount} rejected document(s) remain.") }}
                            </span>
                        @endif
                    </div>

                    <form method="POST" action="{{ route('admin.providers.decision', $provider->id) }}" class="flex flex-wrap items-center gap-2">
                        @csrf
                        <input type="hidden" name="return_tab" value="verification">
                        <input type="text" name="notes" required maxlength="500"
                               value="{{ $provider->review_notes }}"
                               placeholder="{{ $t('ملاحظة القرار النهائي...', 'Final KYC decision note...') }}"
                               class="rounded-xl border border-slate-300 bg-white px-3 py-1.5 text-xs w-56">
                        <button name="decision" value="APPROVE" class="px-3 py-1.5 rounded-xl bg-[#0A5C43] hover:bg-[#084B36] text-white text-xs font-bold">
                            {{ $t('اعتماد المزود', 'Approve Provider') }}
                        </button>
                        <button name="decision" value="NEEDS_INFO" class="px-3 py-1.5 rounded-xl bg-amber-500 hover:bg-amber-600 text-slate-950 text-xs font-bold">
                            {{ $t('طلب استكمال', 'Request Info') }}
                        </button>
                        <button name="decision" value="REJECT" class="px-3 py-1.5 rounded-xl bg-rose-600 hover:bg-rose-700 text-white text-xs font-bold">
                            {{ $t('رفض', 'Reject') }}
                        </button>
                    </form>
                </div>
            </article>
        @empty
            <div class="bg-white rounded-3xl p-8 border border-slate-200 text-center text-sm text-slate-500">
                {{ $t('لا يوجد مزودو خدمة في طابور التحقق حالياً.', 'No providers currently in the verification queue.') }}
            </div>
        @endforelse
    </section>
</div>
