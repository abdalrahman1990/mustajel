(function () {
  'use strict';

  var configEl = document.getElementById('mostajel-revenue-recharts-config');
  var mountEl = document.getElementById('mostajel-revenue-recharts-root');
  if (!configEl || !mountEl) return;

  var config;
  try {
    config = JSON.parse(configEl.textContent || '{}');
  } catch (err) {
    return;
  }

  if (!window.React || !window.ReactDOM || !window.Recharts) {
    mountEl.textContent = config.isRtl
      ? 'تعذر تحميل مكتبة Recharts لتحليلات الإيرادات والطلبات.'
      : 'Unable to load Recharts library for revenue and request analytics.';
    return;
  }

  var React = window.React;
  var ReactDOM = window.ReactDOM;
  var Recharts = window.Recharts;
  var e = React.createElement;

  var PALETTE = {
    gmv: '#0A5C43',
    fee: '#B58320',
    requests: '#0B8274',
    completed: '#0B212A',
    grid: '#E2E8E4',
    axis: '#475569'
  };

  function formatSar(value) {
    var num = Number(value || 0);
    return num.toLocaleString(undefined, { maximumFractionDigits: 0 }) + ' SAR';
  }

  function RevenueTooltip(props) {
    if (!props.active || !props.payload || !props.payload.length) return null;
    var row = props.payload[0].payload || {};
    var isRtl = Boolean(props.isRtl);

    return e('div', {
      className: 'rounded-2xl border border-slate-200 bg-white/95 backdrop-blur px-3.5 py-2.5 shadow-lg text-xs text-slate-800',
      dir: isRtl ? 'rtl' : 'ltr'
    },
      e('div', { className: 'font-extrabold text-slate-900 mb-1.5 pb-1 border-b border-slate-100' },
        props.label || row.name || ''
      ),
      e('div', { className: 'space-y-1' },
        props.payload.map(function (entry) {
          var isMoney = entry.dataKey === 'gmv_sar' || entry.dataKey === 'platform_fee_sar' || entry.dataKey === 'provider_net_sar';
          var displayVal = isMoney ? formatSar(entry.value) : String(entry.value || 0);
          return e('div', { key: entry.dataKey, className: 'flex items-center justify-between gap-4' },
            e('span', { className: 'inline-flex items-center gap-1.5 text-slate-600 font-semibold' },
              e('span', { className: 'w-2 h-2 rounded-full', style: { backgroundColor: entry.color } }),
              entry.name
            ),
            e('span', { className: 'font-extrabold text-slate-900', dir: 'ltr' }, displayVal)
          );
        })
      )
    );
  }

  function RevenueRequestsAnalyticsApp() {
    var isRtl = Boolean(config.isRtl);
    var t = function (ar, en) { return isRtl ? ar : en; };

    var initial = config.initialData || {
      days: 30,
      summary: {
        total_gmv_sar: 0,
        total_platform_fee_sar: 0,
        total_provider_net_sar: 0,
        total_requests: 0,
        completed_requests: 0,
        active_requests: 0,
        completion_rate_pct: 0,
        avg_order_value_sar: 0
      },
      series: [],
      by_service: []
    };

    var dataState = React.useState(initial);
    var analytics = dataState[0];
    var setAnalytics = dataState[1];

    var daysState = React.useState(initial.days || 30);
    var windowDays = daysState[0];
    var setWindowDays = daysState[1];

    var viewState = React.useState('trend');
    var viewMode = viewState[0];
    var setViewMode = viewState[1];

    var loadingState = React.useState(false);
    var isLoading = loadingState[0];
    var setIsLoading = loadingState[1];

    var errorState = React.useState(null);
    var errorMsg = errorState[0];
    var setErrorMsg = errorState[1];

    var visibleState = React.useState({
      gmv_sar: true,
      platform_fee_sar: true,
      total_requests: true,
      completed_requests: true
    });
    var visibleSeries = visibleState[0];
    var setVisibleSeries = visibleState[1];

    var fetchAnalytics = React.useCallback(function (targetDays) {
      setIsLoading(true);
      setErrorMsg(null);
      var sep = config.analyticsUrl.indexOf('?') === -1 ? '?' : '&';
      var url = config.analyticsUrl + sep + 'days=' + encodeURIComponent(String(targetDays));

      fetch(url, {
        headers: { 'Accept': 'application/json', 'X-Requested-With': 'XMLHttpRequest' },
        credentials: 'same-origin'
      })
        .then(function (res) {
          if (!res.ok) throw new Error('HTTP ' + res.status);
          return res.json();
        })
        .then(function (payload) {
          if (payload && payload.data) {
            setAnalytics(payload.data);
          }
        })
        .catch(function () {
          setErrorMsg(t('تعذر تحديث بيانات الإيرادات والطلبات.', 'Failed to refresh revenue and request analytics.'));
        })
        .finally(function () {
          setIsLoading(false);
        });
    }, [config.analyticsUrl, isRtl]);

    var handleDaysChange = function (days) {
      setWindowDays(days);
      fetchAnalytics(days);
    };

    var toggleMetric = function (key) {
      setVisibleSeries(function (prev) {
        var next = Object.assign({}, prev);
        next[key] = !prev[key];
        return next;
      });
    };

    var summary = (analytics && analytics.summary) || {};
    var series = (analytics && Array.isArray(analytics.series)) ? analytics.series : [];
    var byService = (analytics && Array.isArray(analytics.by_service))
      ? analytics.by_service.map(function (item) {
          return Object.assign({}, item, {
            name: isRtl ? item.name_ar : item.name_en
          });
        })
      : [];

    var hasAnyActivity = (Number(summary.total_requests || 0) > 0) || (Number(summary.total_gmv_sar || 0) > 0);

    var header = e('div', { className: 'flex flex-wrap items-start justify-between gap-3 mb-5' },
      e('div', null,
        e('div', { className: 'flex items-center gap-2.5' },
          e('h2', { className: 'text-lg font-extrabold text-slate-900' },
            t('تحليلات الإيرادات وطلبات الخدمة (Recharts)', 'Revenue & Service Request Analytics (Recharts)')
          ),
          e('span', {
            className: 'inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-[#FCF5E5] text-[#8C6314] border border-[#E6D19F]'
          },
            t('ر.س • طلبات', 'SAR • Requests')
          )
        ),
        e('p', { className: 'text-xs text-slate-500 mt-0.5' },
          t(
            'مقارنة يومية لإجمالي المبيعات (GMV) وعمولة المنصة مقابل حجم الطلبات ومعدل الإنجاز من MySQL',
            'Daily Gross Merchandise Value (GMV) & platform commission vs. request volume and completion trend from MySQL'
          )
        )
      ),
      e('div', { className: 'flex flex-wrap items-center gap-2' },
        e('div', { className: 'inline-flex rounded-xl bg-slate-100 p-1' },
          [7, 14, 30, 90].map(function (d) {
            return e('button', {
              key: 'win-' + d,
              type: 'button',
              onClick: function () { handleDaysChange(d); },
              className: 'px-2.5 py-1 rounded-lg text-xs font-bold transition ' +
                (windowDays === d ? 'bg-white text-emerald-900 shadow-sm' : 'text-slate-600 hover:text-slate-900')
            }, d + t('ي', 'd'));
          })
        ),
        e('div', { className: 'inline-flex rounded-xl bg-slate-100 p-1' },
          e('button', {
            type: 'button',
            onClick: function () { setViewMode('trend'); },
            className: 'px-2.5 py-1 rounded-lg text-xs font-bold transition ' +
              (viewMode === 'trend' ? 'bg-white text-emerald-900 shadow-sm' : 'text-slate-600')
          }, t('الاتجاه اليومي', 'Trend')),
          e('button', {
            type: 'button',
            onClick: function () { setViewMode('service'); },
            className: 'px-2.5 py-1 rounded-lg text-xs font-bold transition ' +
              (viewMode === 'service' ? 'bg-white text-emerald-900 shadow-sm' : 'text-slate-600')
          }, t('حسب الخدمة', 'By Service'))
        ),
        e('button', {
          type: 'button',
          disabled: isLoading,
          onClick: function () { fetchAnalytics(windowDays); },
          className: 'px-3 py-1.5 rounded-xl bg-[#0A5C43] hover:bg-[#084B36] disabled:opacity-60 text-white text-xs font-bold transition'
        }, isLoading ? t('جاري التحديث...', 'Syncing...') : t('تحديث', 'Refresh'))
      )
    );

    var summaryStrip = e('div', { className: 'grid grid-cols-2 lg:grid-cols-4 gap-3 mb-4' },
      e('div', { className: 'rounded-2xl bg-[#F7F8F6] border border-[#E2E8E4] px-4 py-3' },
        e('div', { className: 'text-[11px] font-bold text-slate-500' }, t('إجمالي المبيعات (GMV)', 'Gross GMV')),
        e('div', { className: 'text-xl font-extrabold text-[#0A5C43] mt-0.5', dir: 'ltr' }, formatSar(summary.total_gmv_sar))
      ),
      e('div', { className: 'rounded-2xl bg-[#FCF5E5]/70 border border-[#E6D19F]/70 px-4 py-3' },
        e('div', { className: 'text-[11px] font-bold text-[#8C6314]' }, t('عمولة المنصة', 'Platform Revenue')),
        e('div', { className: 'text-xl font-extrabold text-[#8C6314] mt-0.5', dir: 'ltr' }, formatSar(summary.total_platform_fee_sar))
      ),
      e('div', { className: 'rounded-2xl bg-[#F7F8F6] border border-[#E2E8E4] px-4 py-3' },
        e('div', { className: 'text-[11px] font-bold text-slate-500' }, t('طلبات الخدمة / معدل الإنجاز', 'Requests / Completion')),
        e('div', { className: 'text-xl font-extrabold text-slate-900 mt-0.5' },
          String(summary.total_requests || 0) + ' • ' + String(summary.completion_rate_pct || 0) + '%'
        )
      ),
      e('div', { className: 'rounded-2xl bg-[#F7F8F6] border border-[#E2E8E4] px-4 py-3' },
        e('div', { className: 'text-[11px] font-bold text-slate-500' }, t('متوسط قيمة الطلب', 'Avg. Order Value')),
        e('div', { className: 'text-xl font-extrabold text-[#0B8274] mt-0.5', dir: 'ltr' }, formatSar(summary.avg_order_value_sar))
      )
    );

    var metricDefs = [
      { key: 'gmv_sar', label: t('إجمالي المبيعات (ر.س)', 'GMV (SAR)'), color: PALETTE.gmv },
      { key: 'platform_fee_sar', label: t('عمولة المنصة (ر.س)', 'Platform Fee (SAR)'), color: PALETTE.fee },
      { key: 'total_requests', label: t('إجمالي الطلبات', 'Total Requests'), color: PALETTE.requests },
      { key: 'completed_requests', label: t('الطلبات المكتملة', 'Completed'), color: PALETTE.completed }
    ];

    var toggles = viewMode === 'trend'
      ? e('div', { className: 'flex flex-wrap items-center gap-2 mb-4' },
          metricDefs.map(function (m) {
            var active = Boolean(visibleSeries[m.key]);
            return e('button', {
              key: m.key,
              type: 'button',
              onClick: function () { toggleMetric(m.key); },
              className: 'inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-bold border transition ' +
                (active ? 'bg-white border-slate-300 text-slate-800 shadow-xs' : 'bg-slate-100 border-transparent text-slate-400')
            },
              e('span', { className: 'w-2.5 h-2.5 rounded-full', style: { backgroundColor: active ? m.color : '#CBD5E1' } }),
              m.label
            );
          })
        )
      : null;

    var errorBanner = errorMsg
      ? e('div', { className: 'mb-4 rounded-xl border border-rose-200 bg-rose-50 px-4 py-2.5 text-xs font-bold text-rose-700' }, errorMsg)
      : null;

    var chartContent;
    if (!hasAnyActivity) {
      chartContent = e('div', {
        className: 'rounded-2xl border border-dashed border-[#CBD5D0] bg-[#F7F8F6] px-6 py-12 text-center text-sm text-slate-600'
      },
        e('div', { className: 'font-extrabold text-slate-800 mb-1' },
          t('لا توجد طلبات مسجلة خلال هذه الفترة', 'No orders recorded in this window')
        ),
        e('div', { className: 'text-xs text-slate-500' },
          t('ستظهر منحنيات الإيرادات والطلبات تلقائياً فور إنشاء وإتمام طلبات الخدمة.', 'Revenue and service request curves will populate automatically as orders are created and completed.')
        )
      );
    } else if (viewMode === 'trend') {
      chartContent = e('div', { className: 'w-full h-80', dir: 'ltr' },
        e(Recharts.ResponsiveContainer, { width: '100%', height: '100%' },
          e(Recharts.ComposedChart, { data: series, margin: { top: 12, right: 16, left: 4, bottom: 0 } },
            e('defs', null,
              e('linearGradient', { id: 'mostajelGmvGrad', x1: '0', y1: '0', x2: '0', y2: '1' },
                e('stop', { offset: '5%', stopColor: PALETTE.gmv, stopOpacity: 0.30 }),
                e('stop', { offset: '95%', stopColor: PALETTE.gmv, stopOpacity: 0.02 })
              ),
              e('linearGradient', { id: 'mostajelFeeGrad', x1: '0', y1: '0', x2: '0', y2: '1' },
                e('stop', { offset: '5%', stopColor: PALETTE.fee, stopOpacity: 0.32 }),
                e('stop', { offset: '95%', stopColor: PALETTE.fee, stopOpacity: 0.02 })
              )
            ),
            e(Recharts.CartesianGrid, { strokeDasharray: '3 3', stroke: PALETTE.grid, vertical: false }),
            e(Recharts.XAxis, { dataKey: 'label', tick: { fontSize: 11, fill: PALETTE.axis }, minTickGap: 18 }),
            e(Recharts.YAxis, {
              yAxisId: 'revenue',
              tick: { fontSize: 11, fill: PALETTE.axis },
              width: 58,
              tickFormatter: function (v) { return Number(v).toLocaleString(); }
            }),
            e(Recharts.YAxis, {
              yAxisId: 'requests',
              orientation: 'right',
              allowDecimals: false,
              tick: { fontSize: 11, fill: PALETTE.axis },
              width: 36
            }),
            e(Recharts.Tooltip, { content: function (tp) { return e(RevenueTooltip, Object.assign({}, tp, { isRtl: isRtl })); } }),
            e(Recharts.Legend, { wrapperStyle: { fontSize: '12px', paddingTop: '8px' } }),
            visibleSeries.total_requests ? e(Recharts.Bar, {
              yAxisId: 'requests',
              dataKey: 'total_requests',
              name: t('إجمالي الطلبات', 'Total Requests'),
              fill: PALETTE.requests,
              fillOpacity: 0.28,
              stroke: PALETTE.requests,
              strokeOpacity: 0.45,
              radius: [6, 6, 0, 0],
              maxBarSize: 28,
              isAnimationActive: false
            }) : null,
            visibleSeries.gmv_sar ? e(Recharts.Area, {
              yAxisId: 'revenue',
              type: 'monotone',
              dataKey: 'gmv_sar',
              name: t('إجمالي المبيعات (ر.س)', 'GMV (SAR)'),
              stroke: PALETTE.gmv,
              strokeWidth: 2.5,
              fill: 'url(#mostajelGmvGrad)',
              isAnimationActive: false
            }) : null,
            visibleSeries.platform_fee_sar ? e(Recharts.Area, {
              yAxisId: 'revenue',
              type: 'monotone',
              dataKey: 'platform_fee_sar',
              name: t('عمولة المنصة (ر.س)', 'Platform Fee (SAR)'),
              stroke: PALETTE.fee,
              strokeWidth: 2,
              fill: 'url(#mostajelFeeGrad)',
              isAnimationActive: false
            }) : null,
            visibleSeries.completed_requests ? e(Recharts.Line, {
              yAxisId: 'requests',
              type: 'monotone',
              dataKey: 'completed_requests',
              name: t('الطلبات المكتملة', 'Completed'),
              stroke: PALETTE.completed,
              strokeWidth: 2,
              dot: { r: 2.5, fill: PALETTE.completed },
              activeDot: { r: 5 },
              isAnimationActive: false
            }) : null
          )
        )
      );
    } else {
      chartContent = e('div', { className: 'w-full h-80', dir: 'ltr' },
        e(Recharts.ResponsiveContainer, { width: '100%', height: '100%' },
          e(Recharts.BarChart, { data: byService, margin: { top: 12, right: 16, left: 4, bottom: 8 } },
            e(Recharts.CartesianGrid, { strokeDasharray: '3 3', stroke: PALETTE.grid, vertical: false }),
            e(Recharts.XAxis, { dataKey: 'name', tick: { fontSize: 11, fill: PALETTE.axis } }),
            e(Recharts.YAxis, {
              yAxisId: 'revenue',
              tick: { fontSize: 11, fill: PALETTE.axis },
              width: 58,
              tickFormatter: function (v) { return Number(v).toLocaleString(); }
            }),
            e(Recharts.YAxis, {
              yAxisId: 'requests',
              orientation: 'right',
              allowDecimals: false,
              tick: { fontSize: 11, fill: PALETTE.axis },
              width: 36
            }),
            e(Recharts.Tooltip, { content: function (tp) { return e(RevenueTooltip, Object.assign({}, tp, { isRtl: isRtl })); } }),
            e(Recharts.Legend, { wrapperStyle: { fontSize: '12px', paddingTop: '8px' } }),
            e(Recharts.Bar, {
              yAxisId: 'revenue',
              dataKey: 'gmv_sar',
              name: t('إجمالي المبيعات (ر.س)', 'GMV (SAR)'),
              fill: PALETTE.gmv,
              radius: [6, 6, 0, 0],
              maxBarSize: 36,
              isAnimationActive: false
            }),
            e(Recharts.Bar, {
              yAxisId: 'revenue',
              dataKey: 'platform_fee_sar',
              name: t('عمولة المنصة (ر.س)', 'Platform Fee (SAR)'),
              fill: PALETTE.fee,
              radius: [6, 6, 0, 0],
              maxBarSize: 36,
              isAnimationActive: false
            }),
            e(Recharts.Bar, {
              yAxisId: 'requests',
              dataKey: 'requests_count',
              name: t('عدد الطلبات', 'Requests'),
              fill: PALETTE.requests,
              radius: [6, 6, 0, 0],
              maxBarSize: 28,
              isAnimationActive: false
            })
          )
        )
      );
    }

    return e('section', { className: 'bg-white rounded-3xl p-6 border border-[#E2E8E4] shadow-sm' },
      header,
      errorBanner,
      summaryStrip,
      toggles,
      chartContent
    );
  }

  if (typeof ReactDOM.createRoot === 'function') {
    ReactDOM.createRoot(mountEl).render(e(RevenueRequestsAnalyticsApp));
  } else {
    ReactDOM.render(e(RevenueRequestsAnalyticsApp), mountEl);
  }
})();
