"use client";

import { useMemo, useState } from "react";
import {
  Area,
  Bar,
  BarChart,
  CartesianGrid,
  ComposedChart,
  Legend,
  Line,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import { BarChart3, TrendingUp } from "lucide-react";
import type { Lang } from "@/lib/i18n";
import { UI_COPY } from "@/lib/i18n";
import type { OrderRecord, ServiceRecord } from "@/lib/types";

type WindowKey = "7d" | "14d" | "30d" | "all";
type ViewMode = "trend" | "service";

interface DailyPoint {
  dateKey: string;
  label: string;
  gmvSar: number;
  platformFeeSar: number;
  totalRequests: number;
  completedRequests: number;
}

interface ServicePoint {
  slug: string;
  name: string;
  gmvSar: number;
  platformFeeSar: number;
  requestsCount: number;
}

interface TooltipPayloadItem {
  dataKey?: string | number;
  name?: string;
  value?: number | string;
  color?: string;
}

function toUtcDateKey(isoOrDate: string | Date): string {
  const d = typeof isoOrDate === "string" ? new Date(isoOrDate) : isoOrDate;
  if (Number.isNaN(d.getTime())) return "";
  return d.toISOString().slice(0, 10);
}

function formatDayLabel(dateKey: string, isAr: boolean): string {
  const d = new Date(`${dateKey}T00:00:00Z`);
  if (Number.isNaN(d.getTime())) return dateKey;
  return d.toLocaleDateString(isAr ? "ar-SA" : "en-US", {
    month: "short",
    day: "numeric",
    timeZone: "UTC",
  });
}

function CustomTooltip({
  active,
  payload,
  label,
  isAr,
  sar,
}: {
  active?: boolean;
  payload?: TooltipPayloadItem[];
  label?: string | number;
  isAr: boolean;
  sar: string;
}) {
  if (!active || !payload || payload.length === 0) return null;

  return (
    <div
      dir={isAr ? "rtl" : "ltr"}
      className="rounded-2xl border border-slate-200 bg-white/95 px-3.5 py-2.5 text-xs shadow-lg backdrop-blur dark:border-slate-700 dark:bg-slate-900/95"
    >
      <div className="mb-1.5 border-b border-slate-100 pb-1 font-extrabold text-slate-900 dark:border-slate-800 dark:text-slate-100">
        {String(label ?? "")}
      </div>
      <div className="space-y-1">
        {payload.map((entry) => {
          const key = String(entry.dataKey ?? "");
          const isMoney = key === "gmvSar" || key === "platformFeeSar";
          const numericVal = Number(entry.value ?? 0);
          return (
            <div key={key} className="flex items-center justify-between gap-4">
              <span className="inline-flex items-center gap-1.5 font-semibold text-slate-600 dark:text-slate-300">
                <span
                  className="h-2 w-2 rounded-full"
                  style={{ backgroundColor: entry.color ?? "#0A5C43" }}
                />
                {entry.name}
              </span>
              <span
                dir="ltr"
                className="font-extrabold text-slate-900 dark:text-white"
              >
                {isMoney
                  ? `${numericVal.toLocaleString(undefined, { maximumFractionDigits: 1 })} ${sar}`
                  : numericVal.toLocaleString()}
              </span>
            </div>
          );
        })}
      </div>
    </div>
  );
}

export function RevenueAnalyticsChart({
  orders,
  services,
  lang,
}: {
  orders: OrderRecord[];
  services: ServiceRecord[];
  lang: Lang;
}) {
  const isAr = lang === "ar";
  const sar = UI_COPY[lang].sar;

  const [windowKey, setWindowKey] = useState<WindowKey>("30d");
  const [viewMode, setViewMode] = useState<ViewMode>("trend");
  const [visible, setVisible] = useState({
    gmvSar: true,
    platformFeeSar: true,
    totalRequests: true,
    completedRequests: true,
  });

  const { dailySeries, serviceSeries, summary } = useMemo(() => {
    const datedOrders = orders
      .map((o) => ({ order: o, dateKey: toUtcDateKey(o.createdAt) }))
      .filter((x) => x.dateKey.length === 10)
      .sort((a, b) => a.dateKey.localeCompare(b.dateKey));

    const todayKey = toUtcDateKey(new Date());
    const earliestKey = datedOrders[0]?.dateKey ?? todayKey;
    const latestKey = datedOrders[datedOrders.length - 1]?.dateKey ?? todayKey;
    const anchorEndKey = latestKey > todayKey ? latestKey : todayKey;

    let startKey = earliestKey;
    if (windowKey !== "all") {
      const days = windowKey === "7d" ? 7 : windowKey === "14d" ? 14 : 30;
      const startDate = new Date(`${anchorEndKey}T00:00:00Z`);
      startDate.setUTCDate(startDate.getUTCDate() - (days - 1));
      startKey = toUtcDateKey(startDate);
    }

    const filteredOrders = datedOrders.filter(
      (x) => x.dateKey >= startKey && x.dateKey <= anchorEndKey,
    );

    const bucketMap = new Map<string, DailyPoint>();
    const cursor = new Date(`${startKey}T00:00:00Z`);
    const end = new Date(`${anchorEndKey}T00:00:00Z`);
    while (cursor <= end) {
      const dk = toUtcDateKey(cursor);
      bucketMap.set(dk, {
        dateKey: dk,
        label: formatDayLabel(dk, isAr),
        gmvSar: 0,
        platformFeeSar: 0,
        totalRequests: 0,
        completedRequests: 0,
      });
      cursor.setUTCDate(cursor.getUTCDate() + 1);
    }

    let totalGmv = 0;
    let totalFee = 0;
    let totalRequests = 0;
    let completedRequests = 0;

    const svcLookup = new Map(services.map((s) => [s.slug, s]));
    const svcMap = new Map<string, ServicePoint>();

    for (const { order, dateKey } of filteredOrders) {
      const point = bucketMap.get(dateKey);
      const isActiveRev = order.status !== "CANCELLED";
      const isCompleted = order.status === "COMPLETED";

      if (point) {
        point.totalRequests += 1;
        if (isCompleted) point.completedRequests += 1;
        if (isActiveRev) {
          point.gmvSar = Number((point.gmvSar + order.finalTotalSar).toFixed(2));
          point.platformFeeSar = Number(
            (point.platformFeeSar + order.platformFeeSar).toFixed(2),
          );
        }
      }

      totalRequests += 1;
      if (isCompleted) completedRequests += 1;
      if (isActiveRev) {
        totalGmv += order.finalTotalSar;
        totalFee += order.platformFeeSar;
      }

      const svcMeta = svcLookup.get(order.serviceSlug);
      const existingSvc = svcMap.get(order.serviceSlug) ?? {
        slug: order.serviceSlug,
        name: isAr
          ? svcMeta?.nameAr || order.serviceNameAr
          : svcMeta?.nameEn || order.serviceNameEn,
        gmvSar: 0,
        platformFeeSar: 0,
        requestsCount: 0,
      };
      existingSvc.requestsCount += 1;
      if (isActiveRev) {
        existingSvc.gmvSar = Number((existingSvc.gmvSar + order.finalTotalSar).toFixed(2));
        existingSvc.platformFeeSar = Number(
          (existingSvc.platformFeeSar + order.platformFeeSar).toFixed(2),
        );
      }
      svcMap.set(order.serviceSlug, existingSvc);
    }

    const daily = Array.from(bucketMap.values());
    const bySvc = Array.from(svcMap.values()).sort(
      (a, b) => b.gmvSar - a.gmvSar || b.requestsCount - a.requestsCount,
    );

    return {
      dailySeries: daily,
      serviceSeries: bySvc,
      summary: {
        totalGmv: Number(totalGmv.toFixed(2)),
        totalFee: Number(totalFee.toFixed(2)),
        totalRequests,
        completedRequests,
        completionRate:
          totalRequests > 0
            ? Number(((completedRequests / totalRequests) * 100).toFixed(1))
            : 0,
        avgOrderValue:
          totalRequests > 0 ? Number((totalGmv / totalRequests).toFixed(1)) : 0,
      },
    };
  }, [orders, services, windowKey, isAr]);

  const seriesMeta: Array<{
    key: keyof typeof visible;
    label: string;
    color: string;
  }> = [
    {
      key: "gmvSar",
      label: isAr ? `إجمالي المبيعات (${sar})` : `GMV (${sar})`,
      color: "#0A5C43",
    },
    {
      key: "platformFeeSar",
      label: isAr ? `عمولة المنصة (${sar})` : `Platform Fee (${sar})`,
      color: "#B58320",
    },
    {
      key: "totalRequests",
      label: isAr ? "إجمالي الطلبات" : "Total Requests",
      color: "#0B8274",
    },
    {
      key: "completedRequests",
      label: isAr ? "الطلبات المكتملة" : "Completed",
      color: "#334155",
    },
  ];

  const hasData = summary.totalRequests > 0;

  return (
    <section className="clay-card rounded-3xl p-5 sm:p-6">
      <div className="mb-5 flex flex-wrap items-start justify-between gap-3">
        <div>
          <div className="flex flex-wrap items-center gap-2.5">
            <h2 className="text-base font-extrabold sm:text-lg">
              {isAr
                ? "تحليلات الإيرادات وطلبات الخدمة"
                : "Revenue & Service Request Analytics"}
            </h2>
            <span className="rounded-full border border-[#E6D19F] bg-[#FCF5E5] px-2.5 py-0.5 text-[11px] font-bold text-[#8C6314] dark:border-[#B58320]/40 dark:bg-[#2E2610] dark:text-[#EAB308]">
              Recharts • {sar}
            </span>
          </div>
          <p className="mt-0.5 text-xs text-slate-500 dark:text-slate-400">
            {isAr
              ? "مقارنة المبيعات (GMV) وعمولة المنصة مقابل حجم الطلبات ومعدل الإنجاز"
              : "Gross Merchandise Value (GMV) & platform commission vs. service request volume"}
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <div className="inline-flex rounded-xl bg-slate-100 p-1 dark:bg-slate-800/80">
            {(["7d", "14d", "30d", "all"] as WindowKey[]).map((wk) => (
              <button
                key={wk}
                type="button"
                onClick={() => setWindowKey(wk)}
                className={`rounded-lg px-2.5 py-1 text-xs font-bold transition ${
                  windowKey === wk
                    ? "bg-white text-[#0A5C43] shadow-sm dark:bg-slate-900 dark:text-[#10B981]"
                    : "text-slate-600 hover:text-slate-900 dark:text-slate-300"
                }`}
              >
                {wk === "all" ? (isAr ? "الكل" : "All") : wk.toUpperCase()}
              </button>
            ))}
          </div>

          <div className="inline-flex rounded-xl bg-slate-100 p-1 dark:bg-slate-800/80">
            <button
              type="button"
              onClick={() => setViewMode("trend")}
              className={`inline-flex items-center gap-1 rounded-lg px-2.5 py-1 text-xs font-bold transition ${
                viewMode === "trend"
                  ? "bg-white text-[#0A5C43] shadow-sm dark:bg-slate-900 dark:text-[#10B981]"
                  : "text-slate-600 dark:text-slate-300"
              }`}
            >
              <TrendingUp className="h-3.5 w-3.5" />
              {isAr ? "الاتجاه" : "Trend"}
            </button>
            <button
              type="button"
              onClick={() => setViewMode("service")}
              className={`inline-flex items-center gap-1 rounded-lg px-2.5 py-1 text-xs font-bold transition ${
                viewMode === "service"
                  ? "bg-white text-[#0A5C43] shadow-sm dark:bg-slate-900 dark:text-[#10B981]"
                  : "text-slate-600 dark:text-slate-300"
              }`}
            >
              <BarChart3 className="h-3.5 w-3.5" />
              {isAr ? "الخدمات" : "By Service"}
            </button>
          </div>
        </div>
      </div>

      <div className="mb-4 grid grid-cols-2 gap-3 lg:grid-cols-4">
        <div className="rounded-2xl border border-slate-200/80 bg-white/70 px-4 py-3 dark:border-slate-700/60 dark:bg-slate-900/40">
          <div className="text-[11px] font-bold text-slate-500 dark:text-slate-400">
            {isAr ? "إجمالي المبيعات (GMV)" : "Gross GMV"}
          </div>
          <div
            dir="ltr"
            className="mt-0.5 text-xl font-extrabold text-[#0A5C43] dark:text-[#10B981]"
          >
            {summary.totalGmv.toLocaleString()} {sar}
          </div>
        </div>

        <div className="rounded-2xl border border-[#E6D19F]/70 bg-[#FCF5E5]/60 px-4 py-3 dark:border-[#B58320]/30 dark:bg-[#2E2610]/40">
          <div className="text-[11px] font-bold text-[#8C6314] dark:text-[#EAB308]">
            {isAr ? "عمولة المنصة" : "Platform Revenue"}
          </div>
          <div
            dir="ltr"
            className="mt-0.5 text-xl font-extrabold text-[#8C6314] dark:text-[#FACC15]"
          >
            {summary.totalFee.toLocaleString(undefined, { maximumFractionDigits: 1 })} {sar}
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200/80 bg-white/70 px-4 py-3 dark:border-slate-700/60 dark:bg-slate-900/40">
          <div className="text-[11px] font-bold text-slate-500 dark:text-slate-400">
            {isAr ? "الطلبات / الإنجاز" : "Requests / Completion"}
          </div>
          <div className="mt-0.5 text-xl font-extrabold text-slate-900 dark:text-white">
            {summary.totalRequests} • {summary.completionRate}%
          </div>
        </div>

        <div className="rounded-2xl border border-slate-200/80 bg-white/70 px-4 py-3 dark:border-slate-700/60 dark:bg-slate-900/40">
          <div className="text-[11px] font-bold text-slate-500 dark:text-slate-400">
            {isAr ? "متوسط قيمة الطلب" : "Avg. Order Value"}
          </div>
          <div
            dir="ltr"
            className="mt-0.5 text-xl font-extrabold text-[#0B8274] dark:text-[#2DD4BF]"
          >
            {summary.avgOrderValue.toLocaleString()} {sar}
          </div>
        </div>
      </div>

      {viewMode === "trend" && (
        <div className="mb-4 flex flex-wrap items-center gap-2">
          {seriesMeta.map((item) => {
            const active = visible[item.key];
            return (
              <button
                key={item.key}
                type="button"
                onClick={() =>
                  setVisible((prev) => ({ ...prev, [item.key]: !prev[item.key] }))
                }
                className={`inline-flex items-center gap-1.5 rounded-full border px-3 py-1 text-xs font-bold transition ${
                  active
                    ? "border-slate-300 bg-white text-slate-800 shadow-sm dark:border-slate-600 dark:bg-slate-900 dark:text-slate-100"
                    : "border-transparent bg-slate-100 text-slate-400 dark:bg-slate-800/60 dark:text-slate-500"
                }`}
              >
                <span
                  className="h-2.5 w-2.5 rounded-full"
                  style={{ backgroundColor: active ? item.color : "#94A3B8" }}
                />
                {item.label}
              </button>
            );
          })}
        </div>
      )}

      {!hasData ? (
        <div className="rounded-2xl border border-dashed border-slate-300 bg-slate-50/70 px-6 py-12 text-center dark:border-slate-700 dark:bg-slate-900/40">
          <p className="text-sm font-extrabold text-slate-800 dark:text-slate-100">
            {isAr
              ? "لا توجد طلبات مسجلة خلال هذه الفترة"
              : "No service requests recorded in this window"}
          </p>
          <p className="mt-1 text-xs text-slate-500 dark:text-slate-400">
            {isAr
              ? "ستظهر منحنيات الإيرادات والطلبات تلقائياً فور توفر بيانات الطلبات."
              : "Revenue and request charts will populate automatically as orders arrive."}
          </p>
        </div>
      ) : viewMode === "trend" ? (
        <div className="h-80 w-full" dir="ltr">
          <ResponsiveContainer width="100%" height="100%">
            <ComposedChart
              data={dailySeries}
              margin={{ top: 12, right: 16, left: 4, bottom: 0 }}
            >
              <defs>
                <linearGradient id="adminGmvGrad" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#0A5C43" stopOpacity={0.32} />
                  <stop offset="95%" stopColor="#0A5C43" stopOpacity={0.02} />
                </linearGradient>
                <linearGradient id="adminFeeGrad" x1="0" y1="0" x2="0" y2="1">
                  <stop offset="5%" stopColor="#B58320" stopOpacity={0.32} />
                  <stop offset="95%" stopColor="#B58320" stopOpacity={0.02} />
                </linearGradient>
              </defs>
              <CartesianGrid
                strokeDasharray="3 3"
                stroke="#CBD5E1"
                strokeOpacity={0.45}
                vertical={false}
              />
              <XAxis
                dataKey="label"
                tick={{ fontSize: 11, fill: "#64748B" }}
                minTickGap={16}
              />
              <YAxis
                yAxisId="revenue"
                tick={{ fontSize: 11, fill: "#64748B" }}
                width={56}
                tickFormatter={(v) => Number(v).toLocaleString()}
              />
              <YAxis
                yAxisId="requests"
                orientation="right"
                allowDecimals={false}
                tick={{ fontSize: 11, fill: "#64748B" }}
                width={34}
              />
              <Tooltip content={<CustomTooltip isAr={isAr} sar={sar} />} />
              <Legend wrapperStyle={{ fontSize: "12px", paddingTop: "8px" }} />
              {visible.totalRequests && (
                <Bar
                  yAxisId="requests"
                  dataKey="totalRequests"
                  name={isAr ? "إجمالي الطلبات" : "Total Requests"}
                  fill="#0B8274"
                  fillOpacity={0.3}
                  stroke="#0B8274"
                  strokeOpacity={0.5}
                  radius={[6, 6, 0, 0]}
                  maxBarSize={28}
                />
              )}
              {visible.gmvSar && (
                <Area
                  yAxisId="revenue"
                  type="monotone"
                  dataKey="gmvSar"
                  name={isAr ? `إجمالي المبيعات (${sar})` : `GMV (${sar})`}
                  stroke="#0A5C43"
                  strokeWidth={2.5}
                  fill="url(#adminGmvGrad)"
                />
              )}
              {visible.platformFeeSar && (
                <Area
                  yAxisId="revenue"
                  type="monotone"
                  dataKey="platformFeeSar"
                  name={isAr ? `عمولة المنصة (${sar})` : `Platform Fee (${sar})`}
                  stroke="#B58320"
                  strokeWidth={2}
                  fill="url(#adminFeeGrad)"
                />
              )}
              {visible.completedRequests && (
                <Line
                  yAxisId="requests"
                  type="monotone"
                  dataKey="completedRequests"
                  name={isAr ? "الطلبات المكتملة" : "Completed"}
                  stroke="#334155"
                  strokeWidth={2}
                  dot={{ r: 2.5, fill: "#334155" }}
                  activeDot={{ r: 5 }}
                />
              )}
            </ComposedChart>
          </ResponsiveContainer>
        </div>
      ) : (
        <div className="h-80 w-full" dir="ltr">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart
              data={serviceSeries}
              margin={{ top: 12, right: 16, left: 4, bottom: 8 }}
            >
              <CartesianGrid
                strokeDasharray="3 3"
                stroke="#CBD5E1"
                strokeOpacity={0.45}
                vertical={false}
              />
              <XAxis dataKey="name" tick={{ fontSize: 11, fill: "#64748B" }} />
              <YAxis
                yAxisId="revenue"
                tick={{ fontSize: 11, fill: "#64748B" }}
                width={56}
                tickFormatter={(v) => Number(v).toLocaleString()}
              />
              <YAxis
                yAxisId="requests"
                orientation="right"
                allowDecimals={false}
                tick={{ fontSize: 11, fill: "#64748B" }}
                width={34}
              />
              <Tooltip content={<CustomTooltip isAr={isAr} sar={sar} />} />
              <Legend wrapperStyle={{ fontSize: "12px", paddingTop: "8px" }} />
              <Bar
                yAxisId="revenue"
                dataKey="gmvSar"
                name={isAr ? `إجمالي المبيعات (${sar})` : `GMV (${sar})`}
                fill="#0A5C43"
                radius={[6, 6, 0, 0]}
                maxBarSize={36}
              />
              <Bar
                yAxisId="revenue"
                dataKey="platformFeeSar"
                name={isAr ? `عمولة المنصة (${sar})` : `Platform Fee (${sar})`}
                fill="#B58320"
                radius={[6, 6, 0, 0]}
                maxBarSize={36}
              />
              <Bar
                yAxisId="requests"
                dataKey="requestsCount"
                name={isAr ? "عدد الطلبات" : "Requests"}
                fill="#0B8274"
                radius={[6, 6, 0, 0]}
                maxBarSize={28}
              />
            </BarChart>
          </ResponsiveContainer>
        </div>
      )}
    </section>
  );
}
