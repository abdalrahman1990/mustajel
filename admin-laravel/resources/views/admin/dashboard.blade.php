@php
    $t = fn(string $ar, string $en) => $isRtl ? $ar : $en;
    $tabs = [
        'overview' => $t('نظرة عامة والخريطة', 'Overview & Live Dispatch'),
        'verification' => $t('التحقق من الهوية والرخص', 'ID & License Verification'),
        'providers' => $t('مقدمو الخدمة (KYC)', 'Providers KYC'),
        'reviews' => $t('التقييمات والمراجعات', 'Ratings & Reviews'),
        'services' => $t('كتالوج الخدمات', 'Services Catalog'),
        'disputes' => $t('النزاعات والاسترداد', 'Disputes & Refunds'),
        'settings' => $t('الإعدادات العامة', 'Platform Settings'),
        'audit' => $t('سجل التدقيق', 'Audit Trail'),
    ];
@endphp

<x-layouts.app :locale="$locale" :title="$t('لوحة تحكم مستعجل — الإدارة', 'Mosta\'jel Admin Dashboard')">
    <div class="min-h-screen flex flex-col lg:flex-row">
        <!-- Sidebar -->
        <aside class="w-full lg:w-72 bg-emerald-950 text-white flex flex-col justify-between p-5 shrink-0">
            <div>
                <div class="flex items-center justify-between mb-8">
                    <div class="flex items-center gap-3">
                        <x-ninja-logo size="46" />
                        <div>
                            <div class="text-lg font-extrabold tracking-tight">{{ $t('مستعجل', "Mosta'jel") }}</div>
                            <div class="text-[11px] text-emerald-300 font-semibold">Laravel 11 &bull; Rust Axum</div>
                        </div>
                    </div>
                    <a href="{{ route('locale.switch', $isRtl ? 'en' : 'ar') }}"
                       class="px-2.5 py-1 rounded-full bg-white/10 hover:bg-white/20 text-xs font-bold">
                        {{ $isRtl ? 'EN' : 'عربي' }}
                    </a>
                </div>

                <!-- Rust Engine Health Badge -->
                <div class="mb-6 rounded-2xl p-3.5 bg-white/5 border border-white/10">
                    <div class="flex items-center justify-between text-xs font-bold mb-1">
                        <span>{{ $t('محرك التوزيع (Rust)', 'Rust Dispatch Engine') }}</span>
                        @if($rustHealth['online'])
                            <span class="inline-flex items-center gap-1.5 text-emerald-300">
                                <span class="w-2 h-2 rounded-full bg-emerald-400 animate-pulse"></span>
                                {{ $t('متصل', 'ONLINE') }}
                            </span>
                        @else
                            <span class="inline-flex items-center gap-1.5 text-amber-300">
                                <span class="w-2 h-2 rounded-full bg-amber-400"></span>
                                {{ $t('غير متصل', 'OFFLINE') }}
                            </span>
                        @endif
                    </div>
                    <p class="text-[11px] text-slate-300">
                        {{ $rustHealth['online']
                            ? $t('استجابة مكانية فورية عبر MySQL SRID 4326', 'Live spatial telemetry via MySQL SRID 4326')
                            : ($rustHealth['error'] ?? $t('شغّل حاوية Rust لتفعيل الخريطة الحرارية', 'Start Rust container for live telemetry')) }}
                    </p>
                </div>

                <nav class="space-y-1.5">
                    @foreach($tabs as $key => $label)
                        <a href="{{ route('admin.dashboard', ['tab' => $key]) }}"
                           class="flex items-center justify-between px-3.5 py-2.5 rounded-xl text-sm font-semibold transition {{ $activeTab === $key ? 'bg-emerald-600 text-white shadow-sm' : 'text-emerald-100/80 hover:bg-white/10 hover:text-white' }}">
                            <span>{{ $label }}</span>
                            @if($key === 'verification' && ($kpis['pending_docs'] ?? 0) > 0)
                                <span class="px-2 py-0.5 text-[11px] font-bold rounded-full bg-[#EAB308] text-slate-950">{{ $kpis['pending_docs'] }}</span>
                            @elseif($key === 'providers' && $kpis['pending_providers'] > 0)
                                <span class="px-2 py-0.5 text-[11px] font-bold rounded-full bg-amber-400 text-slate-950">{{ $kpis['pending_providers'] }}</span>
                            @elseif($key === 'reviews' && ($kpis['reviews_total'] ?? 0) > 0)
                                <span class="px-2 py-0.5 text-[11px] font-bold rounded-full bg-emerald-300 text-slate-950" dir="ltr">★ {{ number_format($kpis['reviews_avg'] ?? 0, 1) }}</span>
                            @elseif($key === 'disputes' && $kpis['open_disputes'] > 0)
                                <span class="px-2 py-0.5 text-[11px] font-bold rounded-full bg-rose-400 text-slate-950">{{ $kpis['open_disputes'] }}</span>
                            @endif
                        </a>
                    @endforeach
                </nav>
            </div>

            <div class="pt-6 mt-6 border-t border-white/10">
                <div class="text-xs text-emerald-200 font-semibold">{{ $adminUser->full_name }}</div>
                <div class="text-[11px] text-slate-400 mb-3">{{ $adminRole->admin_role }} &bull; {{ $adminUser->phone_e164 }}</div>
                <form method="POST" action="{{ route('admin.logout') }}">
                    @csrf
                    <button type="submit" class="w-full text-center px-3 py-2 rounded-xl bg-white/10 hover:bg-rose-500/20 text-xs font-bold text-white transition">
                        {{ $t('تسجيل الخروج', 'Sign Out') }}
                    </button>
                </form>
            </div>
        </aside>

        <!-- Main Workspace -->
        <main class="flex-1 p-5 lg:p-8 max-w-7xl w-full mx-auto space-y-6">
            @if(session('status'))
                <div class="rounded-2xl bg-emerald-50 border border-emerald-200 px-4 py-3 text-sm font-semibold text-emerald-900">
                    {{ session('status') }}
                </div>
            @endif
            @if($errors->any())
                <div class="rounded-2xl bg-rose-50 border border-rose-200 px-4 py-3 text-sm font-semibold text-rose-800">
                    {{ $errors->first() }}
                </div>
            @endif

            @if($activeTab === 'overview')
                <!-- KPI Grid -->
                <div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
                    <div class="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm">
                        <div class="text-xs font-bold text-slate-500">{{ $t('الطلبات النشطة', 'Active Orders') }}</div>
                        <div class="text-3xl font-extrabold text-slate-900 mt-1">{{ $kpis['active_orders'] }}</div>
                        <div class="text-xs text-emerald-700 font-semibold mt-1">{{ $t('مكتمل:', 'Completed:') }} {{ $kpis['completed_orders'] }}</div>
                    </div>
                    <div class="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm">
                        <div class="text-xs font-bold text-slate-500">{{ $t('إجمالي المبيعات (ر.س)', 'Gross GMV (SAR)') }}</div>
                        <div class="text-3xl font-extrabold text-slate-900 mt-1">{{ number_format($kpis['gmv_sar'], 0) }}</div>
                        <div class="text-xs text-emerald-700 font-semibold mt-1">{{ $t('عمولة المنصة:', 'Platform Fee:') }} {{ number_format($kpis['platform_fee_sar'], 0) }} SAR</div>
                    </div>
                    <div class="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm">
                        <div class="text-xs font-bold text-slate-500">{{ $t('فنيون متصلون الآن', 'Online Pros') }}</div>
                        <div class="text-3xl font-extrabold text-emerald-700 mt-1">{{ $kpis['online_providers'] }}</div>
                        <div class="text-xs text-amber-700 font-semibold mt-1">{{ $t('بانتظار التوثيق:', 'Pending KYC:') }} {{ $kpis['pending_providers'] }}</div>
                    </div>
                    <div class="bg-white rounded-2xl p-5 border border-slate-200 shadow-sm">
                        <div class="text-xs font-bold text-slate-500">{{ $t('النزاعات المفتوحة', 'Open Disputes') }}</div>
                        <div class="text-3xl font-extrabold text-rose-600 mt-1">{{ $kpis['open_disputes'] }}</div>
                        <div class="text-xs text-slate-500 font-semibold mt-1">{{ $t('الخدمات المفعّلة:', 'Active Services:') }} {{ $kpis['active_services'] }}</div>
                    </div>
                </div>

                <!-- Real-Time Recharts Hourly Service Request Volume Across Saudi Regions -->
                @include('admin.partials.regional-volume-chart')

                <!-- Revenue & Service Request Analytics (Recharts) -->
                @include('admin.partials.revenue-requests-chart')

                <!-- Rust Live KSA Demand & Supply Heatmap -->
                <section class="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm">
                    <div class="flex flex-wrap items-center justify-between gap-3 mb-5">
                        <div>
                            <h2 class="text-lg font-extrabold text-slate-900">{{ $t('خريطة الطلب الحرارية المباشرة (Rust)', 'Live KSA Demand Heatmap (Rust Engine)') }}</h2>
                            <p class="text-xs text-slate-500">{{ $t('تجميع جغرافي فوري لطلبات العملاء ومواقع المزودين عبر MySQL SRID 4326', 'Real-time spatial clustering of orders vs. online providers via MySQL SRID 4326') }}</p>
                        </div>
                        @if($rustHeatmap['online'])
                            <span class="px-3 py-1 rounded-full text-xs font-bold bg-emerald-100 text-emerald-800">
                                {{ $t('تحديث Rust مباشر', 'Live Rust Telemetry') }}
                            </span>
                        @endif
                    </div>

                    @if($rustHeatmap['online'] && !empty($rustHeatmap['data']['zones']))
                        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
                            @foreach($rustHeatmap['data']['zones'] as $zone)
                                @php
                                    $intensityPct = (int) round(($zone['demand_intensity'] ?? 0) * 100);
                                @endphp
                                <div class="rounded-2xl border border-slate-200 p-4 bg-slate-50/70">
                                    <div class="flex items-center justify-between mb-2">
                                        <span class="font-extrabold text-slate-900">{{ $isRtl ? $zone['city_ar'] : $zone['city_en'] }} ({{ $zone['hub_code'] }})</span>
                                        <span class="text-xs font-bold px-2 py-0.5 rounded-full {{ $zone['sla_risk_pct'] > 20 ? 'bg-rose-100 text-rose-700' : 'bg-emerald-100 text-emerald-800' }}">
                                            SLA Risk: {{ $zone['sla_risk_pct'] }}%
                                        </span>
                                    </div>
                                    <div class="flex justify-between text-xs text-slate-600 mb-2">
                                        <span>{{ $t('طلبات نشطة:', 'Orders:') }} <strong>{{ $zone['active_orders'] }}</strong></span>
                                        <span>{{ $t('فنيون متصلون:', 'Pros:') }} <strong>{{ $zone['online_providers'] }}</strong></span>
                                    </div>
                                    <div class="w-full h-2.5 bg-slate-200 rounded-full overflow-hidden">
                                        <div class="h-full rounded-full {{ $intensityPct >= 70 ? 'bg-rose-500' : ($intensityPct >= 40 ? 'bg-amber-500' : 'bg-emerald-600') }}"
                                             style="width: {{ max(4, $intensityPct) }}%"></div>
                                    </div>
                                </div>
                            @endforeach
                        </div>
                    @else
                        <div class="rounded-2xl border border-dashed border-amber-300 bg-amber-50 p-5 text-sm text-amber-900">
                            {{ $t('محرك Rust للخرائط الحرارية غير متصل حالياً. تأكد من تشغيل خدمة rust-dispatch-service وتطابق INTERNAL_SERVICE_SECRET.', 'Rust geospatial microservice is currently offline. Start rust-dispatch-service and verify INTERNAL_SERVICE_SECRET.') }}
                        </div>
                    @endif
                </section>

                <!-- Real-Time Active Providers Table (GPS, Assigned Jobs & Status) -->
                @include('admin.partials.active-providers-table')

                <!-- Recent Orders + Wave Dispatch Trigger -->
                <section class="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm overflow-x-auto">
                    <h2 class="text-lg font-extrabold text-slate-900 mb-4">{{ $t('أحدث الطلبات وإرسال موجات التوزيع', 'Recent Orders & Rust Wave Dispatch') }}</h2>
                    <table class="w-full text-sm">
                        <thead class="text-xs uppercase text-slate-500 border-b border-slate-200">
                            <tr>
                                <th class="py-2.5 text-start">{{ $t('الرمز', 'Code') }}</th>
                                <th class="py-2.5 text-start">{{ $t('الخدمة', 'Service') }}</th>
                                <th class="py-2.5 text-start">{{ $t('العميل', 'Customer') }}</th>
                                <th class="py-2.5 text-start">{{ $t('الحالة', 'Status') }}</th>
                                <th class="py-2.5 text-start">{{ $t('الإجراء', 'Dispatch') }}</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-slate-100">
                            @forelse($recentOrders as $order)
                                <tr>
                                    <td class="py-3 font-bold text-slate-900" dir="ltr">{{ $order->order_code }}</td>
                                    <td class="py-3">{{ $isRtl ? ($order->service?->name_ar ?? '-') : ($order->service?->name_en ?? '-') }}</td>
                                    <td class="py-3">{{ $order->customer?->full_name ?? '-' }}</td>
                                    <td class="py-3"><span class="px-2.5 py-1 rounded-full text-xs font-bold bg-slate-100 text-slate-800">{{ $order->status }}</span></td>
                                    <td class="py-3">
                                        @if($order->status === 'NEW')
                                            <form method="POST" action="{{ route('admin.dispatch.wave', $order->id) }}" class="inline-flex items-center gap-2">
                                                @csrf
                                                <input type="hidden" name="wave_no" value="1">
                                                <button type="submit" class="px-3 py-1.5 rounded-xl bg-emerald-700 hover:bg-emerald-800 text-white text-xs font-bold">
                                                    {{ $t('إرسال موجة Rust', 'Trigger Rust Wave') }}
                                                </button>
                                            </form>
                                        @else
                                            <span class="text-xs text-slate-400">&mdash;</span>
                                        @endif
                                    </td>
                                </tr>
                            @empty
                                <tr><td colspan="5" class="py-6 text-center text-slate-400">{{ $t('لا توجد طلبات مسجلة بعد', 'No orders recorded yet') }}</td></tr>
                            @endforelse
                        </tbody>
                    </table>
                </section>

            @elseif($activeTab === 'verification')
                @include('admin.partials.verification-workflow')

            @elseif($activeTab === 'reviews')
                @include('admin.partials.reviews-breakdown')

            @elseif($activeTab === 'providers')
                <section class="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
                    <h2 class="text-lg font-extrabold text-slate-900">{{ $t('طابور توثيق واعتماد مزودي الخدمة (KYC)', 'Provider KYC Review & Approval Queue') }}</h2>
                    @forelse($providers as $provider)
                        <div class="rounded-2xl border border-slate-200 p-4 flex flex-col lg:flex-row lg:items-center justify-between gap-4">
                            <div class="space-y-1">
                                <div class="flex items-center gap-2">
                                    <span class="font-extrabold text-slate-900">{{ $isRtl ? $provider->display_name_ar : $provider->display_name_en }}</span>
                                    <span class="px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-emerald-100 text-emerald-900">{{ $provider->status }}</span>
                                    <span class="text-xs text-slate-500">{{ $provider->provider_type }}</span>
                                </div>
                                <div class="text-xs text-slate-600">
                                    {{ $provider->user?->full_name }} &bull; <span dir="ltr">{{ $provider->user?->phone_e164 }}</span> &bull; {{ $provider->documents->count() }} {{ $t('مستندات KYC', 'KYC docs') }}
                                </div>
                            </div>
                            <form method="POST" action="{{ route('admin.providers.decision', $provider->id) }}" class="flex flex-wrap items-center gap-2">
                                @csrf
                                <input type="text" name="notes" required placeholder="{{ $t('ملاحظة القرار...', 'Review note...') }}"
                                       class="rounded-xl border border-slate-300 px-3 py-1.5 text-xs w-52">
                                <button name="decision" value="APPROVE" class="px-3 py-1.5 rounded-xl bg-emerald-700 text-white text-xs font-bold">{{ $t('اعتماد', 'Approve') }}</button>
                                <button name="decision" value="NEEDS_INFO" class="px-3 py-1.5 rounded-xl bg-amber-500 text-slate-950 text-xs font-bold">{{ $t('استكمال', 'Needs Info') }}</button>
                                <button name="decision" value="REJECT" class="px-3 py-1.5 rounded-xl bg-rose-600 text-white text-xs font-bold">{{ $t('رفض', 'Reject') }}</button>
                            </form>
                        </div>
                    @empty
                        <p class="text-sm text-slate-500">{{ $t('لا يوجد مزودو خدمة في الانتظار.', 'No providers queued.') }}</p>
                    @endforelse
                </section>

            @elseif($activeTab === 'services')
                <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
                    <section class="lg:col-span-2 bg-white rounded-3xl p-6 border border-slate-200 shadow-sm overflow-x-auto">
                        <h2 class="text-lg font-extrabold text-slate-900 mb-4">{{ $t('كتالوج الخدمات المزامن مع التطبيق', 'Mobile-Synced Service Catalog') }}</h2>
                        <table class="w-full text-sm">
                            <thead class="text-xs uppercase text-slate-500 border-b border-slate-200">
                                <tr>
                                    <th class="py-2 text-start">Slug</th>
                                    <th class="py-2 text-start">{{ $t('الخدمة', 'Service') }}</th>
                                    <th class="py-2 text-start">{{ $t('الكشف (ر.س)', 'Base Fee') }}</th>
                                    <th class="py-2 text-start">{{ $t('العمولة', 'Comm %') }}</th>
                                    <th class="py-2 text-start">{{ $t('الحالة', 'Toggle') }}</th>
                                </tr>
                            </thead>
                            <tbody class="divide-y divide-slate-100">
                                @foreach($services as $svc)
                                    <tr>
                                        <td class="py-2.5 font-mono text-xs text-slate-600">{{ $svc->slug }}</td>
                                        <td class="py-2.5 font-bold">{{ $isRtl ? $svc->name_ar : $svc->name_en }}</td>
                                        <td class="py-2.5">{{ number_format($svc->base_inspection_fee, 0) }} SAR</td>
                                        <td class="py-2.5">{{ number_format($svc->commission_pct, 0) }}%</td>
                                        <td class="py-2.5">
                                            <form method="POST" action="{{ route('admin.services.toggle', $svc->slug) }}">
                                                @csrf
                                                @method('PATCH')
                                                <input type="hidden" name="is_active" value="{{ $svc->is_active ? '0' : '1' }}">
                                                <button type="submit" class="px-3 py-1 rounded-full text-xs font-bold {{ $svc->is_active ? 'bg-emerald-100 text-emerald-800' : 'bg-slate-200 text-slate-700' }}">
                                                    {{ $svc->is_active ? $t('مفعّلة', 'Active') : $t('معطّلة', 'Paused') }}
                                                </button>
                                            </form>
                                        </td>
                                    </tr>
                                @endforeach
                            </tbody>
                        </table>
                    </section>

                    <section class="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm h-fit">
                        <h3 class="text-base font-extrabold text-slate-900 mb-4">{{ $t('إضافة خدمة جديدة', 'Add New Service') }}</h3>
                        <form method="POST" action="{{ route('admin.services.create') }}" class="space-y-3">
                            @csrf
                            <input type="text" name="slug" required pattern="^[a-z0-9_]+$" placeholder="slug (e.g. pool_care)" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-xs">
                            <input type="text" name="name_ar" required placeholder="{{ $t('الاسم بالعربية', 'Arabic Name') }}" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-xs">
                            <input type="text" name="name_en" required placeholder="English Name" class="w-full rounded-xl border border-slate-300 px-3 py-2 text-xs">
                            <div class="grid grid-cols-2 gap-2">
                                <input type="number" name="base_inspection_fee" required value="90" placeholder="Fee SAR" class="rounded-xl border border-slate-300 px-3 py-2 text-xs">
                                <input type="number" name="per_km_rate" required value="0" placeholder="SAR/km" class="rounded-xl border border-slate-300 px-3 py-2 text-xs">
                                <input type="number" name="commission_pct" required value="15" placeholder="Comm %" class="rounded-xl border border-slate-300 px-3 py-2 text-xs">
                                <input type="number" name="default_eta_mins" required value="20" placeholder="ETA mins" class="rounded-xl border border-slate-300 px-3 py-2 text-xs">
                            </div>
                            <button type="submit" class="w-full rounded-xl bg-emerald-700 hover:bg-emerald-800 text-white font-bold py-2.5 text-xs">
                                {{ $t('حفظ ونشر للتطبيق', 'Publish Service to App') }}
                            </button>
                        </form>
                    </section>
                </div>

            @elseif($activeTab === 'disputes')
                <section class="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm space-y-4">
                    <h2 class="text-lg font-extrabold text-slate-900">{{ $t('إدارة النزاعات والتعويض التلقائي للمحفظة', 'Disputes & Wallet Refund Resolution') }}</h2>
                    @forelse($disputes as $dispute)
                        <div class="rounded-2xl border border-slate-200 p-4 flex flex-col lg:flex-row lg:items-center justify-between gap-4">
                            <div>
                                <div class="font-extrabold text-slate-900">{{ $dispute->order?->order_code ?? '#'.$dispute->order_id }} &bull; {{ $dispute->reason_code }}</div>
                                <p class="text-xs text-slate-600 mt-1">{{ $dispute->description }}</p>
                                <span class="inline-block mt-2 px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-slate-100">{{ $dispute->status }}</span>
                            </div>
                            @if(in_array($dispute->status, ['OPEN', 'UNDER_INVESTIGATION'], true))
                                <form method="POST" action="{{ route('admin.disputes.resolve', $dispute->id) }}" class="flex flex-wrap items-center gap-2">
                                    @csrf
                                    <input type="number" name="refund_amount_sar" min="0" step="1" value="0" class="rounded-xl border border-slate-300 px-3 py-1.5 text-xs w-24" placeholder="SAR">
                                    <input type="text" name="resolution_note" required class="rounded-xl border border-slate-300 px-3 py-1.5 text-xs w-52" placeholder="{{ $t('قرار التحكيم...', 'Resolution note...') }}">
                                    <button type="submit" class="px-3.5 py-1.5 rounded-xl bg-emerald-700 text-white text-xs font-bold">{{ $t('إغلاق النزاع', 'Resolve') }}</button>
                                </form>
                            @endif
                        </div>
                    @empty
                        <p class="text-sm text-slate-500">{{ $t('لا توجد نزاعات حالياً.', 'No disputes found.') }}</p>
                    @endforelse
                </section>

            @elseif($activeTab === 'settings')
                <section class="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm max-w-xl">
                    <h2 class="text-lg font-extrabold text-slate-900 mb-4">{{ $t('إعدادات العمولة وموجات التوزيع والـ SLA', 'Commission, SLA Credit & Dispatch Wave Settings') }}</h2>
                    <form method="POST" action="{{ route('admin.settings.update') }}" class="space-y-4">
                        @csrf
                        @method('PATCH')
                        <div>
                            <label class="block text-xs font-bold text-slate-700 mb-1">{{ $t('نسبة عمولة المنصة الافتراضية (%)', 'Default Commission (%)') }}</label>
                            <input type="number" name="default_commission_pct" value="{{ $settings['default_commission_pct'] }}" min="1" max="45" required class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm">
                        </div>
                        <div>
                            <label class="block text-xs font-bold text-slate-700 mb-1">{{ $t('نسبة تعويض تأخر الوصول التلقائي (%)', 'SLA Late Arrival Credit (%)') }}</label>
                            <input type="number" name="sla_late_credit_pct" value="{{ $settings['sla_late_credit_pct'] }}" min="0" max="50" required class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm">
                        </div>
                        <div>
                            <label class="block text-xs font-bold text-slate-700 mb-1">{{ $t('مدة كل موجة توزيع بالثواني (Rust Engine)', 'Dispatch Wave Interval (Seconds)') }}</label>
                            <input type="number" name="dispatch_wave_seconds" value="{{ $settings['dispatch_wave_seconds'] }}" min="20" max="300" required class="w-full rounded-xl border border-slate-300 px-3.5 py-2.5 text-sm">
                        </div>
                        <button type="submit" class="px-5 py-2.5 rounded-xl bg-emerald-700 hover:bg-emerald-800 text-white text-sm font-bold">
                            {{ $t('حفظ الإعدادات', 'Save Global Settings') }}
                        </button>
                    </form>
                </section>

            @elseif($activeTab === 'audit')
                <section class="bg-white rounded-3xl p-6 border border-slate-200 shadow-sm overflow-x-auto">
                    <h2 class="text-lg font-extrabold text-slate-900 mb-4">{{ $t('سجل التدقيق غير القابل للتعديل', 'Immutable RBAC Audit Trail') }}</h2>
                    <table class="w-full text-xs">
                        <thead class="uppercase text-slate-500 border-b border-slate-200">
                            <tr>
                                <th class="py-2 text-start">{{ $t('المسؤول', 'Actor') }}</th>
                                <th class="py-2 text-start">{{ $t('الدور', 'Role') }}</th>
                                <th class="py-2 text-start">{{ $t('الإجراء', 'Action') }}</th>
                                <th class="py-2 text-start">{{ $t('الكيان', 'Entity') }}</th>
                                <th class="py-2 text-start">{{ $t('الوقت', 'Timestamp') }}</th>
                            </tr>
                        </thead>
                        <tbody class="divide-y divide-slate-100">
                            @forelse($auditLogs as $log)
                                <tr>
                                    <td class="py-2.5 font-bold">{{ $log->actor?->full_name ?? ('#'.$log->actor_user_id) }}</td>
                                    <td class="py-2.5">{{ $log->actor_role }}</td>
                                    <td class="py-2.5 font-mono text-emerald-800">{{ $log->action }}</td>
                                    <td class="py-2.5">{{ $log->entity_type }} #{{ $log->entity_id }}</td>
                                    <td class="py-2.5 text-slate-500" dir="ltr">{{ $log->created_at }}</td>
                                </tr>
                            @empty
                                <tr><td colspan="5" class="py-6 text-center text-slate-400">{{ $t('لا توجد سجلات بعد', 'No audit logs yet') }}</td></tr>
                            @endforelse
                        </tbody>
                    </table>
                </section>
            @endif
        </main>
    </div>
</x-layouts.app>
