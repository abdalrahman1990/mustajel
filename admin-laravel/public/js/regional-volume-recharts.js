(function () {
  'use strict';

  var configEl = document.getElementById('mostajel-recharts-config');
  var mountEl = document.getElementById('mostajel-recharts-root');
  if (!configEl || !mountEl) return;

  var config;
  try {
    config = JSON.parse(configEl.textContent || '{}');
  } catch (e) {
    return;
  }

  if (!window.React || !window.ReactDOM || !window.Recharts) {
    mountEl.textContent = config.isRtl
      ? 'تعذر تحميل مكتبة Recharts للرسوم البيانية. تحقق من اتصال المتصفح.'
      : 'Unable to load Recharts library. Check browser connectivity.';
    return;
  }

  var React = window.React;
  var ReactDOM = window.ReactDOM;
  var Recharts = window.Recharts;
  var e = React.createElement;

  var REGIONS = [
    { key: 'riyadh',  labelAr: 'الرياض',         labelEn: 'Riyadh',  color: '#047857' },
    { key: 'jeddah',  labelAr: 'جدة',            labelEn: 'Jeddah',  color: '#0D9488' },
    { key: 'dammam',  labelAr: 'الدمام',         labelEn: 'Dammam',  color: '#D97706' },
    { key: 'khobar',  labelAr: 'الخبر',          labelEn: 'Khobar',  color: '#2563EB' },
    { key: 'makkah',  labelAr: 'مكة المكرمة',    labelEn: 'Makkah',  color: '#7C3AED' },
    { key: 'madinah', labelAr: 'المدينة المنورة', labelEn: 'Madinah', color: '#DB2777' }
  ];

  function HourlyRegionalVolumeApp() {
    var isRtl = Boolean(config.isRtl);
    var t = function (ar, en) { return isRtl ? ar : en; };

    var initial = config.initialTelemetry || { online: false, data: null, error: null };
    var stateTuple = React.useState(initial);
    var telemetry = stateTuple[0];
    var setTelemetry = stateTuple[1];

    var windowTuple = React.useState(24);
    var hoursWindow = windowTuple[0];
    var setHoursWindow = windowTuple[1];

    var chartTypeTuple = React.useState('area');
    var chartType = chartTypeTuple[0];
    var setChartType = chartTypeTuple[1];

    var autoTuple = React.useState(true);
    var autoRefresh = autoTuple[0];
    var setAutoRefresh = autoTuple[1];

    var loadingTuple = React.useState(false);
    var isFetching = loadingTuple[0];
    var setIsFetching = loadingTuple[1];

    var updatedTuple = React.useState(new Date().toLocaleTimeString());
    var lastUpdated = updatedTuple[0];
    var setLastUpdated = updatedTuple[1];

    var visibleTuple = React.useState({
      riyadh: true,
      jeddah: true,
      dammam: true,
      khobar: true,
      makkah: true,
      madinah: true
    });
    var visibleRegions = visibleTuple[0];
    var setVisibleRegions = visibleTuple[1];

    var fetchTelemetry = React.useCallback(function (targetHours) {
      setIsFetching(true);
      var sep = config.telemetryUrl.indexOf('?') === -1 ? '?' : '&';
      var url = config.telemetryUrl + sep + 'hours=' + encodeURIComponent(String(targetHours));

      fetch(url, {
        headers: { 'Accept': 'application/json', 'X-Requested-With': 'XMLHttpRequest' },
        credentials: 'same-origin'
      })
        .then(function (res) {
          if (!res.ok) throw new Error('HTTP ' + res.status);
          return res.json();
        })
        .then(function (payload) {
          setTelemetry(payload);
          setLastUpdated(new Date().toLocaleTimeString());
        })
        .catch(function () {
          setTelemetry(function (prev) {
            return {
              online: false,
              data: prev ? prev.data : null,
              error: t('تعذر تحديث بيانات Rust في الوقت الفعلي.', 'Failed to poll live Rust telemetry.')
            };
          });
        })
        .finally(function () {
          setIsFetching(false);
        });
    }, [config.telemetryUrl, isRtl]);

    React.useEffect(function () {
      if (!autoRefresh) return undefined;
      var timer = setInterval(function () {
        fetchTelemetry(hoursWindow);
      }, 10000);
      return function () { clearInterval(timer); };
    }, [autoRefresh, hoursWindow, fetchTelemetry]);

    var handleWindowChange = function (h) {
      setHoursWindow(h);
      fetchTelemetry(h);
    };

    var toggleRegion = function (key) {
      setVisibleRegions(function (prev) {
        var next = Object.assign({}, prev);
        next[key] = !prev[key];
        return next;
      });
    };

    var data = telemetry && telemetry.data ? telemetry.data : null;
    var series = data && Array.isArray(data.series) ? data.series : [];
    var activeRegions = REGIONS.filter(function (r) { return visibleRegions[r.key]; });

    var header = e('div', { className: 'flex flex-wrap items-center justify-between gap-3 mb-4' },
      e('div', null,
        e('div', { className: 'flex items-center gap-2.5' },
          e('h2', { className: 'text-lg font-extrabold text-slate-900' },
            t('حجم الطلبات الساعي حسب مناطق المملكة (Recharts)', 'Hourly Service Requests Across Saudi Regions (Recharts)')
          ),
          e('span', {
            className: 'inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[11px] font-bold ' +
              (telemetry && telemetry.online ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800')
          },
            e('span', {
              className: 'w-2 h-2 rounded-full ' +
                (telemetry && telemetry.online ? 'bg-emerald-500 animate-pulse' : 'bg-amber-500')
            }),
            telemetry && telemetry.online ? t('بث Rust مباشر', 'Live Rust Stream') : t('غير متصل', 'Rust Offline')
          )
        ),
        e('p', { className: 'text-xs text-slate-500 mt-0.5' },
          t('تحديث تلقائي كل 10 ثوانٍ من MySQL SRID 4326 عبر خدمة Rust Axum', 'Auto-polls every 10s from MySQL SRID 4326 via Rust Axum') +
          ' • ' + t('آخر تحديث:', 'Updated:') + ' ' + lastUpdated
        )
      ),
      e('div', { className: 'flex flex-wrap items-center gap-2' },
        e('div', { className: 'inline-flex rounded-xl bg-slate-100 p-1' },
          [6, 12, 24, 48].map(function (h) {
            return e('button', {
              key: 'win-' + h,
              type: 'button',
              onClick: function () { handleWindowChange(h); },
              className: 'px-2.5 py-1 rounded-lg text-xs font-bold transition ' +
                (hoursWindow === h ? 'bg-white text-emerald-800 shadow-sm' : 'text-slate-600 hover:text-slate-900')
            }, h + 'h');
          })
        ),
        e('div', { className: 'inline-flex rounded-xl bg-slate-100 p-1' },
          e('button', {
            type: 'button',
            onClick: function () { setChartType('area'); },
            className: 'px-2.5 py-1 rounded-lg text-xs font-bold transition ' +
              (chartType === 'area' ? 'bg-white text-emerald-800 shadow-sm' : 'text-slate-600')
          }, t('مساحي', 'Area')),
          e('button', {
            type: 'button',
            onClick: function () { setChartType('bar'); },
            className: 'px-2.5 py-1 rounded-lg text-xs font-bold transition ' +
              (chartType === 'bar' ? 'bg-white text-emerald-800 shadow-sm' : 'text-slate-600')
          }, t('أعمدة', 'Bars'))
        ),
        e('button', {
          type: 'button',
          onClick: function () { setAutoRefresh(function (v) { return !v; }); },
          className: 'px-3 py-1.5 rounded-xl text-xs font-bold border transition ' +
            (autoRefresh ? 'bg-emerald-50 border-emerald-200 text-emerald-800' : 'bg-white border-slate-200 text-slate-600')
        }, autoRefresh ? t('تحديث تلقائي: مفعل', 'Auto: ON') : t('تحديث تلقائي: متوقف', 'Auto: OFF')),
        e('button', {
          type: 'button',
          disabled: isFetching,
          onClick: function () { fetchTelemetry(hoursWindow); },
          className: 'px-3 py-1.5 rounded-xl bg-emerald-700 hover:bg-emerald-800 disabled:opacity-60 text-white text-xs font-bold transition'
        }, isFetching ? t('جاري التحديث...', 'Syncing...') : t('تحديث الآن', 'Refresh'))
      )
    );

    var summaryRow = data ? e('div', { className: 'grid grid-cols-1 sm:grid-cols-3 gap-3 mb-4' },
      e('div', { className: 'rounded-2xl bg-slate-50 border border-slate-200/80 px-4 py-3' },
        e('div', { className: 'text-[11px] font-bold text-slate-500' }, t('إجمالي الطلبات في النافذة', 'Total Requests in Window')),
        e('div', { className: 'text-xl font-extrabold text-slate-900 mt-0.5' }, String(data.total_requests || 0))
      ),
      e('div', { className: 'rounded-2xl bg-slate-50 border border-slate-200/80 px-4 py-3' },
        e('div', { className: 'text-[11px] font-bold text-slate-500' }, t('ساعة الذروة (UTC)', 'Peak Hour (UTC)')),
        e('div', { className: 'text-xl font-extrabold text-emerald-700 mt-0.5', dir: 'ltr' }, data.peak_hour_label || '—')
      ),
      e('div', { className: 'rounded-2xl bg-slate-50 border border-slate-200/80 px-4 py-3' },
        e('div', { className: 'text-[11px] font-bold text-slate-500' }, t('أعلى منطقة طلباً', 'Top Demand Region')),
        e('div', { className: 'text-xl font-extrabold text-amber-700 mt-0.5' }, data.peak_region || '—')
      )
    ) : null;

    var regionChips = e('div', { className: 'flex flex-wrap items-center gap-2 mb-4' },
      REGIONS.map(function (reg) {
        var enabled = Boolean(visibleRegions[reg.key]);
        return e('button', {
          key: reg.key,
          type: 'button',
          onClick: function () { toggleRegion(reg.key); },
          className: 'inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-bold border transition ' +
            (enabled ? 'bg-white border-slate-300 text-slate-800 shadow-xs' : 'bg-slate-100 border-transparent text-slate-400')
        },
          e('span', {
            className: 'w-2.5 h-2.5 rounded-full',
            style: { backgroundColor: enabled ? reg.color : '#CBD5E1' }
          }),
          isRtl ? reg.labelAr : reg.labelEn
        );
      })
    );

    var chartNode;
    if (!telemetry || !telemetry.online || !data) {
      chartNode = e('div', { className: 'rounded-2xl border border-dashed border-amber-300 bg-amber-50 p-6 text-sm text-amber-900' },
        (telemetry && telemetry.error ? telemetry.error + ' — ' : '') +
        t('شغّل خدمة rust-dispatch-service لعرض تدفق الطلبات الساعي عبر المناطق.', 'Start rust-dispatch-service to stream live hourly order volume across Saudi regions.')
      );
    } else {
      var gradientDefs = e('defs', null,
        activeRegions.map(function (reg) {
          return e('linearGradient', { key: 'grad-' + reg.key, id: 'grad-' + reg.key, x1: '0', y1: '0', x2: '0', y2: '1' },
            e('stop', { offset: '5%', stopColor: reg.color, stopOpacity: 0.45 }),
            e('stop', { offset: '95%', stopColor: reg.color, stopOpacity: 0.04 })
          );
        })
      );

      var commonAxes = [
        e(Recharts.CartesianGrid, { key: 'grid', strokeDasharray: '3 3', stroke: '#E2E8F0' }),
        e(Recharts.XAxis, { key: 'xaxis', dataKey: 'hour_label', tick: { fontSize: 11, fill: '#475569' } }),
        e(Recharts.YAxis, { key: 'yaxis', allowDecimals: false, tick: { fontSize: 11, fill: '#475569' }, width: 36 }),
        e(Recharts.Tooltip, {
          key: 'tooltip',
          contentStyle: { borderRadius: '12px', borderColor: '#E2E8F0', fontSize: '12px' }
        }),
        e(Recharts.Legend, { key: 'legend', wrapperStyle: { fontSize: '12px', paddingTop: '8px' } })
      ];

      var chartElement = chartType === 'area'
        ? e(Recharts.AreaChart, { data: series, margin: { top: 10, right: 12, left: 0, bottom: 0 } },
            gradientDefs,
            commonAxes,
            activeRegions.map(function (reg) {
              return e(Recharts.Area, {
                key: reg.key,
                type: 'monotone',
                dataKey: reg.key,
                name: isRtl ? reg.labelAr : reg.labelEn,
                stackId: 'ksa',
                stroke: reg.color,
                strokeWidth: 2,
                fill: 'url(#grad-' + reg.key + ')',
                isAnimationActive: false
              });
            })
          )
        : e(Recharts.BarChart, { data: series, margin: { top: 10, right: 12, left: 0, bottom: 0 } },
            commonAxes,
            activeRegions.map(function (reg) {
              return e(Recharts.Bar, {
                key: reg.key,
                dataKey: reg.key,
                name: isRtl ? reg.labelAr : reg.labelEn,
                stackId: 'ksa',
                fill: reg.color,
                radius: [3, 3, 0, 0],
                isAnimationActive: false
              });
            })
          );

      chartNode = e('div', { className: 'w-full h-80', dir: 'ltr' },
        e(Recharts.ResponsiveContainer, { width: '100%', height: '100%' }, chartElement)
      );
    }

    return e('section', { className: 'bg-white rounded-3xl p-6 border border-slate-200 shadow-sm' },
      header,
      summaryRow,
      regionChips,
      chartNode
    );
  }

  if (typeof ReactDOM.createRoot === 'function') {
    ReactDOM.createRoot(mountEl).render(e(HourlyRegionalVolumeApp));
  } else {
    ReactDOM.render(e(HourlyRegionalVolumeApp), mountEl);
  }
})();
