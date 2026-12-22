@php
    $avgScore = $reviewSummary['average'] ?? 0.0;
    $totalRev = $reviewSummary['total'] ?? 0;
    $dist = $reviewSummary['distribution'] ?? [];
    $fiveStarPct = $reviewSummary['five_star_pct'] ?? 0;
    $renderStars = static function (float $rating): string {
        $full = (int) round($rating);
        return str_repeat('★', max(0, min(5, $full))) . str_repeat('☆', max(0, 5 - max(0, min(5, $full))));
    };
@endphp

<div class="space-y-6">
    <!-- Hero Rating Summary & 5-to-1 Star Breakdown -->
    <section class="bg-white rounded-3xl p-6 border border-[#E2E8E4] shadow-sm">
        <div class="flex flex-wrap items-center justify-between gap-3 mb-5">
            <div>
                <h2 class="text-lg font-extrabold text-slate-900">
                    {{ $t('توزيع التقييمات والمراجعات الموثقة', 'Star Rating & Verified Customer Review Breakdown') }}
                </h2>
                <p class="text-xs text-slate-500 mt-0.5">
                    {{ $t('جميع المراجعات مرتبطة مباشرة بطلبات مكتملة وموثقة في قاعدة البيانات (ratings)', 'All reviews are 100% tied to completed bookings recorded in MySQL ratings') }}
                </p>
            </div>
            <span class="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-bold bg-emerald-50 text-emerald-800 border border-emerald-200">
                ✓ {{ $t('100% حجوزات موثقة', '100% Verified Bookings') }}
            </span>
        </div>

        <div class="grid grid-cols-1 lg:grid-cols-12 gap-6 items-center">
            <div class="lg:col-span-3 rounded-2xl bg-[#F7F8F6] border border-[#E2E8E4] p-5 text-center">
                <div class="text-5xl font-extrabold text-[#0A5C43]" dir="ltr">
                    {{ $totalRev > 0 ? number_format($avgScore, 1) : '—' }}
                </div>
                <div class="text-xl text-[#D9A436] tracking-wider mt-2" dir="ltr">
                    {{ $renderStars($avgScore) }}
                </div>
                <div class="text-xs font-bold text-slate-600 mt-1">
                    {{ $totalRev }} {{ $t('مراجعة موثقة', 'verified reviews') }}
                </div>
                <div class="mt-3 inline-block px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-[#FCF5E5] text-[#8C6314] border border-[#E6D19F]">
                    {{ $fiveStarPct }}% {{ $t('تقييم 5 نجوم', '5-Star Share') }}
                </div>
            </div>

            <div class="lg:col-span-9 space-y-2.5">
                @for($star = 5; $star >= 1; $star--)
                    @php
                        $row = $dist[$star] ?? ['count' => 0, 'pct' => 0];
                        $barColor = $star >= 4 ? 'bg-[#D9A436]' : ($star === 3 ? 'bg-[#0B8274]' : 'bg-rose-500');
                    @endphp
                    <div class="flex items-center gap-3 text-xs font-bold">
                        <span class="w-12 text-slate-700 shrink-0" dir="ltr">{{ $star }} ★</span>
                        <div class="flex-1 h-3 rounded-full bg-slate-100 overflow-hidden">
                            <div class="h-full rounded-full {{ $barColor }}" style="width: {{ $row['pct'] }}%"></div>
                        </div>
                        <span class="w-16 text-end text-slate-600 shrink-0" dir="ltr">{{ $row['pct'] }}% ({{ $row['count'] }})</span>
                    </div>
                @endfor
            </div>
        </div>
    </section>

    <!-- Per-Provider Rating Breakdown Grid -->
    <section class="bg-white rounded-3xl p-6 border border-[#E2E8E4] shadow-sm">
        <h3 class="text-base font-extrabold text-slate-900 mb-4">
            {{ $t('أداء التقييمات لكل مزود خدمة', 'Per-Provider Rating Breakdown') }}
        </h3>
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            @forelse($providers as $provider)
                @php
                    $pRatings = $provider->ratings;
                    $pCount = $pRatings->count();
                    $pAvg = $pCount > 0 ? round((float) $pRatings->avg('stars'), 1) : (float) $provider->rating_avg;
                @endphp
                <div class="rounded-2xl border border-slate-200 bg-[#F7F8F6]/70 p-4 space-y-3">
                    <div class="flex items-start justify-between gap-2">
                        <div class="min-w-0">
                            <div class="font-extrabold text-sm text-slate-900 truncate">
                                {{ $isRtl ? $provider->display_name_ar : $provider->display_name_en }}
                            </div>
                            <div class="text-[11px] text-slate-500">
                                {{ $provider->provider_type }} &bull; {{ $pCount }} {{ $t('مراجعة', 'reviews') }}
                            </div>
                        </div>
                        <div class="px-2.5 py-1 rounded-xl bg-[#FCF5E5] border border-[#E6D19F] text-[#8C6314] text-xs font-extrabold shrink-0" dir="ltr">
                            ★ {{ number_format($pAvg, 1) }}
                        </div>
                    </div>
                    <div class="space-y-1">
                        @for($s = 5; $s >= 1; $s--)
                            @php
                                $sc = $pRatings->where('stars', $s)->count();
                                $sp = $pCount > 0 ? (int) round(($sc / $pCount) * 100) : 0;
                            @endphp
                            <div class="flex items-center gap-2 text-[11px] font-semibold text-slate-600">
                                <span class="w-6 shrink-0" dir="ltr">{{ $s }}★</span>
                                <div class="flex-1 h-1.5 rounded-full bg-slate-200/80 overflow-hidden">
                                    <div class="h-full rounded-full {{ $s >= 4 ? 'bg-[#0A5C43]' : ($s === 3 ? 'bg-[#D9A436]' : 'bg-rose-500') }}" style="width: {{ $sp }}%"></div>
                                </div>
                                <span class="w-6 text-end shrink-0">{{ $sc }}</span>
                            </div>
                        @endfor
                    </div>
                </div>
            @empty
                <p class="text-sm text-slate-500 col-span-full">{{ $t('لا يوجد مزودو خدمة مسجلون بعد.', 'No providers found yet.') }}</p>
            @endforelse
        </div>
    </section>

    <!-- Verified Customer Reviews List -->
    <section class="bg-white rounded-3xl p-6 border border-[#E2E8E4] shadow-sm space-y-4">
        <h3 class="text-base font-extrabold text-slate-900">
            {{ $t('أحدث مراجعات العملاء الموثقة', 'Recent Verified Customer Reviews') }}
        </h3>
        @forelse($reviews as $rev)
            <article class="rounded-2xl border border-slate-200 bg-slate-50/60 p-4 space-y-2">
                <div class="flex flex-wrap items-center justify-between gap-2">
                    <div class="flex flex-wrap items-center gap-2">
                        <span class="font-extrabold text-sm text-slate-900">{{ $rev->customer?->full_name ?? $t('عميل موثق', 'Verified Customer') }}</span>
                        <span class="px-2 py-0.5 rounded-full text-[10px] font-bold bg-emerald-100 text-emerald-800 border border-emerald-200">
                            ✓ {{ $t('حجز موثق', 'Verified Booking') }}
                        </span>
                        <span class="text-xs text-slate-500">
                            &bull; {{ $isRtl ? ($rev->provider?->display_name_ar ?? '-') : ($rev->provider?->display_name_en ?? '-') }}
                            @if($rev->order?->order_code)
                                &bull; <span dir="ltr">#{{ $rev->order->order_code }}</span>
                            @endif
                        </span>
                    </div>
                    <div class="flex items-center gap-2">
                        <span class="text-sm text-[#D9A436]" dir="ltr">{{ $renderStars((float) $rev->stars) }}</span>
                        <span class="text-xs font-extrabold text-slate-700" dir="ltr">{{ $rev->stars }}/5</span>
                    </div>
                </div>
                @if($rev->comment)
                    <p class="text-sm text-slate-700 leading-relaxed">{{ $rev->comment }}</p>
                @endif
                <div class="text-[11px] text-slate-400" dir="ltr">
                    {{ $rev->order?->service ? ($isRtl ? $rev->order->service->name_ar : $rev->order->service->name_en) . ' • ' : '' }}
                    {{ optional($rev->created_at)->format('Y-m-d H:i') }}
                </div>
            </article>
        @empty
            <div class="rounded-2xl border border-dashed border-slate-300 bg-slate-50 p-8 text-center text-sm text-slate-500">
                {{ $t('لا توجد مراجعات عملاء مسجلة بعد. ستظهر هنا فور تقييم الطلبات المكتملة.', 'No verified customer reviews recorded yet. Reviews appear automatically when orders are rated.') }}
            </div>
        @endforelse
    </section>
</div>
