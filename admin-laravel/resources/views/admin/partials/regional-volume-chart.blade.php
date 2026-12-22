<div id="mostajel-recharts-root" class="min-h-[260px]"></div>

<script type="application/json" id="mostajel-recharts-config">
@json([
    'isRtl' => $isRtl,
    'telemetryUrl' => route('admin.telemetry.hourly_volume'),
    'initialTelemetry' => $rustHourlyVolume,
])
</script>

<script src="https://unpkg.com/react@18.3.1/umd/react.production.min.js" crossorigin></script>
<script src="https://unpkg.com/react-dom@18.3.1/umd/react-dom.production.min.js" crossorigin></script>
<script src="https://unpkg.com/prop-types@15.8.1/prop-types.min.js" crossorigin></script>
<script src="https://unpkg.com/recharts@2.12.7/umd/Recharts.js" crossorigin></script>
<script src="{{ asset('js/regional-volume-recharts.js') }}"></script>
