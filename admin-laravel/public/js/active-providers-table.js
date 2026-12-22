(function () {
  'use strict';

  var configEl = document.getElementById('mostajel-active-providers-config');
  var mountEl = document.getElementById('mostajel-active-providers-root');
  if (!configEl || !mountEl) return;

  var config;
  try {
    config = JSON.parse(configEl.textContent || '{}');
  } catch (e) {
    return;
  }

  if (!window.React || !window.ReactDOM) {
    mountEl.textContent = config.isRtl
      ? 'تعذر تحميل مكتبة React لجدول المزودين المباشر.'
      : 'Unable to load React runtime for active providers table.';
    return;
  }

  var React = window.React;
  var ReactDOM = window.ReactDOM;
  var e = React.createElement;

  var REGION_OPTIONS = [
    { value: 'all', ar: 'كل المناطق', en: 'All Regions' },
    { value: 'riyadh', ar: 'الرياض', en: 'Riyadh' },
    { value: 'jeddah', ar: 'جدة', en: 'Jeddah' },
    { value: 'dammam', ar: 'الدمام', en: 'Dammam' },
    { value: 'khobar', ar: 'الخبر', en: 'Khobar' },
    { value: 'makkah', ar: 'مكة المكرمة', en: 'Makkah' },
    { value: 'madinah', ar: 'المدينة المنورة', en: 'Madinah' },
    { value: 'other', ar: 'مناطق أخرى', en: 'Other' }
  ];

  var STATUS_FILTERS = [
    { value: 'all', ar: 'الكل', en: 'All' },
    { value: 'AVAILABLE', ar: 'متاح', en: 'Available' },
    { value: 'EN_ROUTE', ar: 'في الطريق', en: 'En Route' },
    { value: 'INSPECTING', ar: 'قيد الفحص', en: 'Inspecting' },
    { value: 'ON_JOB', ar: 'في مهمة', en: 'On Job' }
  ];

  function statusBadgeClasses(status) {
    switch (status) {
      case 'AVAILABLE':
        return 'bg-emerald-100 text-emerald-800 border-emerald-200';
      case 'EN_ROUTE':
        return 'bg-sky-100 text-sky-800 border-sky-200';
      case 'INSPECTING':
        return 'bg-amber-100 text-amber-900 border-amber-200';
      case 'ON_JOB':
        return 'bg-indigo-100 text-indigo-800 border-indigo-200';
      default:
        return 'bg-slate-100 text-slate-700 border-slate-200';
    }
  }

  function statusLabel(status, isRtl) {
    var map = {
      AVAILABLE: isRtl ? 'متاح للتوزيع' : 'AVAILABLE',
      EN_ROUTE: isRtl ? 'في الطريق للعميل' : 'EN ROUTE',
      INSPECTING: isRtl ? 'جاري الفحص' : 'INSPECTING',
      ON_JOB: isRtl ? 'ينفذ الطلب' : 'ON JOB',
      OFFLINE: isRtl ? 'غير متصل' : 'OFFLINE'
    };
    return map[status] || status;
  }

  function regionLabel(hub, isRtl) {
    for (var i = 0; i < REGION_OPTIONS.length; i++) {
      if (REGION_OPTIONS[i].value === hub) {
        return isRtl ? REGION_OPTIONS[i].ar : REGION_OPTIONS[i].en;
      }
    }
    return hub || '—';
  }

  function formatUtcTime(isoStr) {
    if (!isoStr) return '—';
    var parsed = new Date(isoStr);
    if (isNaN(parsed.getTime())) return isoStr;
    return parsed.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit', second: '2-digit' });
  }

  function ActiveProvidersTableApp() {
    var isRtl = Boolean(config.isRtl);
    var t = function (ar, en) { return isRtl ? ar : en; };

    var initial = config.initialTelemetry || { online: false, data: null, error: null };
    var telemetryTuple = React.useState(initial);
    var telemetry = telemetryTuple[0];
    var setTelemetry = telemetryTuple[1];

    var regionTuple = React.useState('all');
    var regionFilter = regionTuple[0];
    var setRegionFilter = regionTuple[1];

    var statusTuple = React.useState('all');
    var statusFilter = statusTuple[0];
    var setStatusFilter = statusTuple[1];

    var searchTuple = React.useState('');
    var searchTerm = searchTuple[0];
    var setSearchTerm = searchTuple[1];

    var autoTuple = React.useState(true);
    var autoRefresh = autoTuple[0];
    var setAutoRefresh = autoTuple[1];

    var syncingTuple = React.useState(false);
    var isFetching = syncingTuple[0];
    var setIsFetching = syncingTuple[1];

    var syncedAtTuple = React.useState(new Date().toLocaleTimeString());
    var lastSynced = syncedAtTuple[0];
    var setLastSynced = syncedAtTuple[1];

    var fetchActiveProviders = React.useCallback(function (nextRegion, nextStatus) {
      setIsFetching(true);
      var sep = config.telemetryUrl.indexOf('?') === -1 ? '?' : '&';
      var url = config.telemetryUrl + sep +
        'region=' + encodeURIComponent(nextRegion) +
        '&status=' + encodeURIComponent(nextStatus);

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
          setLastSynced(new Date().toLocaleTimeString());
        })
        .catch(function () {
          setTelemetry(function (prev) {
            return {
              online: false,
              data: prev ? prev.data : null,
              error: t('تعذر جلب مواقع المزودين من خدمة Rust.', 'Failed to poll active providers from Rust.')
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
        fetchActiveProviders(regionFilter, statusFilter);
      }, 5000);
      return function () { clearInterval(timer); };
    }, [autoRefresh, regionFilter, statusFilter, fetchActiveProviders]);

    var data = telemetry && telemetry.data ? telemetry.data : null;
    var providersList = data && Array.isArray(data.providers) ? data.providers : [];

    var normalizedSearch = searchTerm.trim().toLowerCase();
    var filteredProviders = providersList.filter(function (p) {
      if (!normalizedSearch) return true;
      var haystack = [
        p.display_name_ar,
        p.display_name_en,
        p.phone_e164,
        p.city,
        p.region_hub
      ].concat((p.assigned_jobs || []).map(function (j) { return j.order_code + ' ' + j.service_name_en + ' ' + j.service_name_ar; }))
        .join(' ')
        .toLowerCase();
      return haystack.indexOf(normalizedSearch) !== -1;
    });

    var header = e('div', { className: 'flex flex-wrap items-center justify-between gap-3 mb-4' },
      e('div', null,
        e('div', { className: 'flex items-center gap-2.5' },
          e('h2', { className: 'text-lg font-extrabold text-slate-900' },
            t('مقدمو الخدمة النشطون الآن (تتبع GPS والمهام)', 'Active Providers Live Telemetry (GPS, Jobs & Status)')
          ),
          e('span', {
            className: 'inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full text-[11px] font-bold ' +
              (telemetry && telemetry.online ? 'bg-emerald-100 text-emerald-800' : 'bg-amber-100 text-amber-800')
          },
            e('span', {
              className: 'w-2 h-2 rounded-full ' +
                (telemetry && telemetry.online ? 'bg-emerald-500 animate-pulse' : 'bg-amber-500')
            }),
            telemetry && telemetry.online ? t('بث GPS مباشر (Rust)', 'Live Rust GPS') : t('غير متصل', 'Rust Offline')
          )
        ),
        e('p', { className: 'text-xs text-slate-500 mt-0.5' },
          t('تحديث تلقائي كل 5 ثوانٍ للإحداثيات الجغرافية SRID 4326 والطلبات المسندة', 'Auto-polls every 5s for MySQL SRID 4326 coordinates & active assigned jobs') +
          ' • ' + t('آخر مزامنة:', 'Synced:') + ' ' + lastSynced
        )
      ),
      e('div', { className: 'flex flex-wrap items-center gap-2' },
        e('button', {
          type: 'button',
          onClick: function () { setAutoRefresh(function (v) { return !v; }); },
          className: 'px-3 py-1.5 rounded-xl text-xs font-bold border transition ' +
            (autoRefresh ? 'bg-emerald-50 border-emerald-200 text-emerald-800' : 'bg-white border-slate-200 text-slate-600')
        }, autoRefresh ? t('تحديث 5ث: مفعل', 'Auto 5s: ON') : t('تحديث 5ث: متوقف', 'Auto 5s: OFF')),
        e('button', {
          type: 'button',
          disabled: isFetching,
          onClick: function () { fetchActiveProviders(regionFilter, statusFilter); },
          className: 'px-3 py-1.5 rounded-xl bg-emerald-700 hover:bg-emerald-800 disabled:opacity-60 text-white text-xs font-bold transition'
        }, isFetching ? t('جاري التحديث...', 'Syncing...') : t('تحديث الآن', 'Refresh'))
      )
    );

    var summaryRow = data ? e('div', { className: 'grid grid-cols-1 sm:grid-cols-3 gap-3 mb-4' },
      e('div', { className: 'rounded-2xl bg-slate-50 border border-slate-200/80 px-4 py-3' },
        e('div', { className: 'text-[11px] font-bold text-slate-500' }, t('إجمالي النشطين الآن', 'Total Active Now')),
        e('div', { className: 'text-xl font-extrabold text-slate-900 mt-0.5' }, String(data.total_active_providers || 0))
      ),
      e('div', { className: 'rounded-2xl bg-emerald-50/70 border border-emerald-200/80 px-4 py-3' },
        e('div', { className: 'text-[11px] font-bold text-emerald-800' }, t('متاحون لاستلام الطلبات', 'Available for Dispatch')),
        e('div', { className: 'text-xl font-extrabold text-emerald-700 mt-0.5' }, String(data.available_count || 0))
      ),
      e('div', { className: 'rounded-2xl bg-indigo-50/70 border border-indigo-200/80 px-4 py-3' },
        e('div', { className: 'text-[11px] font-bold text-indigo-800' }, t('في مهام نشطة حالياً', 'Currently On Job')),
        e('div', { className: 'text-xl font-extrabold text-indigo-700 mt-0.5' }, String(data.on_job_count || 0))
      )
    ) : null;

    var controlsBar = e('div', { className: 'flex flex-wrap items-center justify-between gap-3 mb-4' },
      e('div', { className: 'flex flex-wrap items-center gap-1.5' },
        STATUS_FILTERS.map(function (item) {
          var active = statusFilter === item.value;
          return e('button', {
            key: 'status-' + item.value,
            type: 'button',
            onClick: function () {
              setStatusFilter(item.value);
              fetchActiveProviders(regionFilter, item.value);
            },
            className: 'px-3 py-1.5 rounded-full text-xs font-bold transition ' +
              (active ? 'bg-emerald-700 text-white shadow-xs' : 'bg-slate-100 text-slate-700 hover:bg-slate-200')
          }, isRtl ? item.ar : item.en);
        })
      ),
      e('div', { className: 'flex flex-wrap items-center gap-2' },
        e('select', {
          value: regionFilter,
          onChange: function (ev) {
            var nextReg = ev.target.value;
            setRegionFilter(nextReg);
            fetchActiveProviders(nextReg, statusFilter);
          },
          className: 'rounded-xl border border-slate-300 bg-white px-3 py-1.5 text-xs font-semibold text-slate-700 focus:border-emerald-600 focus:outline-none'
        }, REGION_OPTIONS.map(function (opt) {
          return e('option', { key: opt.value, value: opt.value }, isRtl ? opt.ar : opt.en);
        })),
        e('input', {
          type: 'search',
          value: searchTerm,
          onChange: function (ev) { setSearchTerm(ev.target.value); },
          placeholder: t('بحث بالاسم، الجوال، أو رمز الطلب...', 'Search name, phone, or order code...'),
          className: 'rounded-xl border border-slate-300 px-3 py-1.5 text-xs w-56 focus:border-emerald-600 focus:outline-none'
        })
      )
    );

    var tableBody;
    if (!telemetry || !telemetry.online || !data) {
      tableBody = e('div', { className: 'rounded-2xl border border-dashed border-amber-300 bg-amber-50 p-5 text-sm text-amber-900' },
        (telemetry && telemetry.error ? telemetry.error + ' — ' : '') +
        t('شغّل خدمة rust-dispatch-service لعرض الإحداثيات الحية والمهام المسندة.', 'Start rust-dispatch-service to stream live provider GPS coordinates and assigned jobs.')
      );
    } else if (filteredProviders.length === 0) {
      tableBody = e('div', { className: 'rounded-2xl border border-slate-200 bg-slate-50 p-6 text-center text-sm text-slate-500' },
        t('لا يوجد مزودو خدمة نشطون يطابقون التصفية الحالية.', 'No active providers match the current filter.')
      );
    } else {
      tableBody = e('div', { className: 'overflow-x-auto' },
        e('table', { className: 'w-full text-sm' },
          e('thead', { className: 'text-xs uppercase text-slate-500 border-b border-slate-200' },
            e('tr', null,
              e('th', { className: 'py-2.5 text-start' }, t('مقدم الخدمة', 'Provider')),
              e('th', { className: 'py-2.5 text-start' }, t('إحداثيات GPS والمنطقة', 'GPS Coordinates & Hub')),
              e('th', { className: 'py-2.5 text-start' }, t('المهام المسندة حالياً', 'Assigned Jobs')),
              e('th', { className: 'py-2.5 text-start' }, t('الحالة التشغيلية', 'Status'))
            )
          ),
          e('tbody', { className: 'divide-y divide-slate-100' },
            filteredProviders.map(function (prov) {
              var hasValidCoords = Number.isFinite(prov.lat) && Number.isFinite(prov.lng);
              var mapsUrl = hasValidCoords
                ? 'https://www.google.com/maps?q=' + encodeURIComponent(prov.lat.toFixed(5) + ',' + prov.lng.toFixed(5))
                : null;

              return e('tr', { key: 'prov-' + prov.provider_id, className: 'hover:bg-slate-50/80 transition' },
                e('td', { className: 'py-3 align-top' },
                  e('div', { className: 'font-extrabold text-slate-900' }, isRtl ? prov.display_name_ar : prov.display_name_en),
                  e('div', { className: 'text-xs text-slate-500 mt-0.5 flex flex-wrap items-center gap-2' },
                    e('span', { dir: 'ltr' }, prov.phone_e164),
                    e('span', null, '• ' + prov.provider_type),
                    e('span', { className: 'text-amber-600 font-bold' }, '★ ' + Number(prov.rating_avg || 5).toFixed(2))
                  )
                ),
                e('td', { className: 'py-3 align-top' },
                  e('div', { className: 'font-mono text-xs font-semibold text-slate-800', dir: 'ltr' },
                    hasValidCoords ? (prov.lat.toFixed(5) + ', ' + prov.lng.toFixed(5)) : '—'
                  ),
                  e('div', { className: 'mt-1 flex flex-wrap items-center gap-2 text-[11px] text-slate-500' },
                    e('span', { className: 'px-2 py-0.5 rounded-full bg-slate-100 text-slate-700 font-bold' },
                      regionLabel(prov.region_hub, isRtl)
                    ),
                    e('span', { dir: 'ltr' }, prov.heading_deg + '°'),
                    mapsUrl ? e('a', {
                      href: mapsUrl,
                      target: '_blank',
                      rel: 'noopener noreferrer',
                      className: 'text-emerald-700 hover:underline font-bold'
                    }, t('فتح الخريطة', 'Map')) : null
                  )
                ),
                e('td', { className: 'py-3 align-top' },
                  prov.assigned_jobs && prov.assigned_jobs.length > 0
                    ? e('div', { className: 'space-y-1.5' },
                        prov.assigned_jobs.map(function (job) {
                          return e('div', {
                            key: 'job-' + job.order_id,
                            className: 'rounded-xl bg-slate-50 border border-slate-200 px-2.5 py-1.5 text-xs'
                          },
                            e('div', { className: 'flex items-center gap-2' },
                              e('span', { className: 'font-mono font-bold text-slate-900', dir: 'ltr' }, job.order_code),
                              e('span', { className: 'px-2 py-0.5 rounded-full bg-emerald-100 text-emerald-800 text-[10px] font-bold' }, job.order_status),
                              e('span', { className: 'font-semibold text-slate-700' }, isRtl ? job.service_name_ar : job.service_name_en)
                            ),
                            e('div', { className: 'text-[11px] text-slate-500 mt-0.5 truncate max-w-xs' },
                              isRtl ? job.pickup_address_ar : job.pickup_address_en
                            )
                          );
                        })
                      )
                    : e('span', { className: 'text-xs text-slate-400' }, t('متاح بدون مهام جارية', 'Idle — ready for dispatch'))
                ),
                e('td', { className: 'py-3 align-top' },
                  e('span', {
                    className: 'inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-[11px] font-bold border ' +
                      statusBadgeClasses(prov.operational_status)
                  },
                    e('span', {
                      className: 'w-1.5 h-1.5 rounded-full ' +
                        (prov.is_online ? 'bg-emerald-600' : 'bg-slate-400')
                    }),
                    statusLabel(prov.operational_status, isRtl)
                  ),
                  e('div', { className: 'text-[11px] text-slate-400 mt-1', dir: 'ltr' },
                    formatUtcTime(prov.location_updated_at_utc)
                  )
                )
              );
            })
          )
        )
      );
    }

    return e('section', { className: 'bg-white rounded-3xl p-6 border border-slate-200 shadow-sm' },
      header,
      summaryRow,
      controlsBar,
      tableBody
    );
  }

  if (typeof ReactDOM.createRoot === 'function') {
    ReactDOM.createRoot(mountEl).render(e(ActiveProvidersTableApp));
  } else {
    ReactDOM.render(e(ActiveProvidersTableApp), mountEl);
  }
})();
