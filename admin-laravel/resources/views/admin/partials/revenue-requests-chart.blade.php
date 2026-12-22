<div id="mostajel-revenue-recharts-root" class="min-h-[320px]"></div>

<script type="application/json" id="mostajel-revenue-recharts-config">
@json([
    'isRtl' => $isRtl,
    'analyticsUrl' => route('admin.telemetry.revenue_analytics'),
    'initialData' => $revenueAnalytics,
])
</script>

<script src="{{ asset('js/revenue-requests-recharts.js') }}"></script>
