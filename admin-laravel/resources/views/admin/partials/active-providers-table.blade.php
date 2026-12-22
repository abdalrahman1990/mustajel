<div id="mostajel-active-providers-root" class="min-h-[220px]"></div>

<script type="application/json" id="mostajel-active-providers-config">
@json([
    'isRtl' => $isRtl,
    'telemetryUrl' => route('admin.telemetry.active_providers'),
    'initialTelemetry' => $rustActiveProviders,
])
</script>

<script src="{{ asset('js/active-providers-table.js') }}"></script>
