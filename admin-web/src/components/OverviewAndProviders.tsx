"use client";

import { useState } from "react";
import {
  AlertTriangle,
  BadgeCheck,
  Briefcase,
  CheckCircle2,
  ClipboardCheck,
  Clock,
  FileCheck2,
  Search,
  ShieldAlert,
  Star,
  TrendingUp,
  UserCheck,
  XCircle,
} from "lucide-react";
import type { Lang } from "@/lib/i18n";
import { UI_COPY } from "@/lib/i18n";
import type {
  AccountRecord,
  AdminSnapshot,
  ProviderRecord,
  ProviderStatus,
} from "@/lib/types";
import { RevenueAnalyticsChart } from "./RevenueAnalyticsChart";

export function StatusPill({
  label,
  tone,
}: {
  label: string;
  tone: "emerald" | "teal" | "sapphire" | "indigo" | "gold" | "crimson" | "slate";
}) {
  const styles: Record<typeof tone, string> = {
    emerald: "bg-[#E6F7F1] text-[#0B6E4F] border-[#0B6E4F]/25 dark:bg-[#0D3327] dark:text-[#10B981]",
    teal: "bg-[#E0F7F4] text-[#0D9488] border-[#0D9488]/25 dark:bg-[#103538] dark:text-[#2DD4BF]",
    sapphire: "bg-[#E6F3FC] text-[#0284C7] border-[#0284C7]/25 dark:bg-[#0E2C3E] dark:text-[#38BDF8]",
    indigo: "bg-[#EEF2FF] text-[#4F46E5] border-[#4F46E5]/25 dark:bg-[#1F2448] dark:text-[#818CF8]",
    gold: "bg-[#FEF9C3] text-[#CA8A04] border-[#CA8A04]/25 dark:bg-[#2E2A0F] dark:text-[#EAB308]",
    crimson: "bg-[#FEE2E2] text-[#DC2626] border-[#DC2626]/25 dark:bg-[#3B151B] dark:text-[#F87171]",
    slate: "bg-slate-100 text-slate-600 border-slate-300 dark:bg-slate-800 dark:text-slate-300",
  };
  return (
    <span className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold ${styles[tone]}`}>
      {label}
    </span>
  );
}

export function OverviewSection({
  snapshot,
  lang,
  onNavigate,
}: {
  snapshot: AdminSnapshot;
  lang: Lang;
  onNavigate: (tab: "providers" | "accounts" | "services" | "orders" | "disputes" | "settings") => void;
}) {
  const isAr = lang === "ar";
  const sar = UI_COPY[lang].sar;
  const approvedPros = snapshot.providers.filter((p) => p.status === "APPROVED").length;
  const pendingPros = snapshot.providers.filter(
    (p) => p.status === "UNDER_REVIEW" || p.status === "NEEDS_INFO",
  ).length;
  const activeServices = snapshot.services.filter((s) => s.isActive).length;
  const gmvSar = snapshot.orders.reduce((sum, o) => sum + o.finalTotalSar, 0);
  const feeSar = snapshot.orders.reduce((sum, o) => sum + o.platformFeeSar, 0);
  const openDisputes = snapshot.disputes.filter(
    (d) => d.status === "OPEN" || d.status === "UNDER_INVESTIGATION",
  ).length;

  const kpis = [
    {
      title: isAr ? "إجمالي الطلبات" : "Total Orders",
      value: `${snapshot.orders.length}`,
      sub: isAr ? `${activeServices} خدمات مفعلة` : `${activeServices} active services`,
      icon: ClipboardCheck,
      grad: "from-[#0D9488] to-[#14B8A6]",
      action: () => onNavigate("orders"),
    },
    {
      title: isAr ? "إجمالي المبيعات والعمولة" : "GMV & Platform Revenue",
      value: `${gmvSar.toLocaleString()} ${sar}`,
      sub: isAr ? `صافي العمولة: ${feeSar.toFixed(1)} ${sar}` : `Platform fee: ${feeSar.toFixed(1)} ${sar}`,
      icon: TrendingUp,
      grad: "from-[#0B6E4F] to-[#10B981]",
      action: () => onNavigate("settings"),
    },
    {
      title: isAr ? "مزودو الخدمة" : "Verified Providers",
      value: `${approvedPros} / ${snapshot.providers.length}`,
      sub: isAr ? `${pendingPros} بانتظار الاعتماد` : `${pendingPros} awaiting KYC review`,
      icon: UserCheck,
      grad: "from-[#0284C7] to-[#38BDF8]",
      action: () => onNavigate("providers"),
    },
    {
      title: isAr ? "النزاعات المفتوحة" : "Open Disputes",
      value: `${openDisputes}`,
      sub: isAr ? `تعويض التأخير: ${snapshot.settings.slaLateCreditPct}%` : `SLA credit: ${snapshot.settings.slaLateCreditPct}%`,
      icon: AlertTriangle,
      grad: openDisputes > 0 ? "from-[#4F46E5] to-[#6366F1]" : "from-[#0B6E4F] to-[#10B981]",
      action: () => onNavigate("disputes"),
    },
  ];

  return (
    <div className="space-y-6">
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {kpis.map((kpi) => {
          const Icon = kpi.icon;
          return (
            <button
              key={kpi.title}
              type="button"
              onClick={kpi.action}
              className="clay-card group rounded-3xl p-5 text-start transition hover:-translate-y-0.5"
            >
              <div className="flex items-start justify-between gap-3">
                <div className="space-y-1.5">
                  <p className="text-xs font-semibold text-slate-500 dark:text-slate-400">
                    {kpi.title}
                  </p>
                  <p className="text-2xl font-extrabold tracking-tight">{kpi.value}</p>
                  <p className="text-xs font-medium text-[#0D9488] dark:text-[#2DD4BF]">
                    {kpi.sub}
                  </p>
                </div>
                <div
                  className={`flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-gradient-to-br ${kpi.grad} text-white shadow-lg`}
                >
                  <Icon className="h-6 w-6" />
                </div>
              </div>
            </button>
          );
        })}
      </div>

      <RevenueAnalyticsChart
        orders={snapshot.orders}
        services={snapshot.services}
        lang={lang}
      />

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <div className="clay-card rounded-3xl p-5">
          <div className="mb-4 flex items-center justify-between">
            <h2 className="text-base font-bold">
              {isAr ? "طلبات مراجعة الوثائق (KYC)" : "Provider KYC Review Queue"}
            </h2>
            <button
              type="button"
              onClick={() => onNavigate("providers")}
              className="text-xs font-bold text-[#0D9488] hover:underline"
            >
              {isAr ? "عرض الكل" : "View all"}
            </button>
          </div>
          <div className="space-y-3">
            {snapshot.providers.slice(0, 4).map((p) => (
              <div
                key={p.id}
                className="flex items-center justify-between gap-3 rounded-2xl border border-slate-200/70 bg-white/70 px-4 py-3 dark:border-slate-700/60 dark:bg-slate-900/40"
              >
                <div className="min-w-0">
                  <p className="truncate text-sm font-bold">{isAr ? p.nameAr : p.nameEn}</p>
                  <p className="text-xs text-slate-500 dark:text-slate-400">
                    {p.city} • {p.docsCount} {isAr ? "وثائق" : "docs"} • {p.basePriceSar} {sar}
                  </p>
                </div>
                <StatusPill
                  label={p.status}
                  tone={
                    p.status === "APPROVED"
                      ? "emerald"
                      : p.status === "UNDER_REVIEW"
                        ? "sapphire"
                        : p.status === "NEEDS_INFO"
                          ? "gold"
                          : "crimson"
                  }
                />
              </div>
            ))}
          </div>
        </div>

        <div className="clay-card rounded-3xl p-5">
          <div className="mb-4 flex items-center justify-between">
            <h2 className="text-base font-bold">
              {isAr ? "أحدث الطلبات المباشرة" : "Latest Dispatch Orders"}
            </h2>
            <button
              type="button"
              onClick={() => onNavigate("orders")}
              className="text-xs font-bold text-[#0D9488] hover:underline"
            >
              {isAr ? "إدارة الطلبات" : "Manage orders"}
            </button>
          </div>
          <div className="space-y-3">
            {snapshot.orders.slice(0, 4).map((o) => (
              <div
                key={o.orderCode}
                className="flex items-center justify-between gap-3 rounded-2xl border border-slate-200/70 bg-white/70 px-4 py-3 dark:border-slate-700/60 dark:bg-slate-900/40"
              >
                <div className="min-w-0">
                  <p className="truncate text-sm font-bold">
                    #{o.orderCode} • {isAr ? o.serviceNameAr : o.serviceNameEn}
                  </p>
                  <p className="truncate text-xs text-slate-500 dark:text-slate-400">
                    {o.customerName} → {o.providerName}
                  </p>
                </div>
                <div className="text-end">
                  <StatusPill
                    label={o.status}
                    tone={
                      o.status === "COMPLETED"
                        ? "emerald"
                        : o.status === "DISPUTED"
                          ? "crimson"
                          : "teal"
                    }
                  />
                  <p className="mt-1 text-xs font-bold text-[#0B6E4F] dark:text-[#10B981]">
                    {o.finalTotalSar} {sar}
                  </p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}

export function ProvidersSection({
  providers,
  lang,
  onDecide,
  busyId,
}: {
  providers: ProviderRecord[];
  lang: Lang;
  busyId: string | null;
  onDecide: (
    providerId: string,
    decision: "APPROVE" | "REJECT" | "NEEDS_INFO" | "SUSPEND",
    notes: string,
  ) => Promise<void>;
}) {
  const isAr = lang === "ar";
  const sar = UI_COPY[lang].sar;
  const [filter, setFilter] = useState<"ALL" | ProviderStatus>("ALL");
  const [query, setQuery] = useState("");
  const [reviewNoteMap, setReviewNoteMap] = useState<Record<string, string>>({});

  const filtered = providers.filter((p) => {
    const matchStatus = filter === "ALL" || p.status === filter;
    const q = query.trim().toLowerCase();
    const matchQ =
      !q ||
      p.nameAr.toLowerCase().includes(q) ||
      p.nameEn.toLowerCase().includes(q) ||
      p.phoneE164.includes(q);
    return matchStatus && matchQ;
  });

  return (
    <div className="space-y-5">
      <div className="clay-card flex flex-wrap items-center justify-between gap-3 rounded-3xl p-4">
        <div className="relative min-w-[240px] flex-1">
          <Search className="pointer-events-none absolute start-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder={isAr ? "ابحث باسم المزود أو رقم الجوال..." : "Search provider name or +966 phone..."}
            className="w-full rounded-2xl border border-slate-200 bg-white/80 py-2 pe-4 ps-9 text-sm outline-none focus:border-[#0D9488] dark:border-slate-700 dark:bg-slate-900/60"
          />
        </div>
        <div className="flex flex-wrap gap-1.5">
          {(["ALL", "UNDER_REVIEW", "NEEDS_INFO", "APPROVED", "SUSPENDED", "REJECTED"] as const).map(
            (st) => (
              <button
                key={st}
                type="button"
                onClick={() => setFilter(st)}
                className={`rounded-xl px-3 py-1.5 text-xs font-bold transition ${
                  filter === st
                    ? "bg-[#0D9488] text-white shadow"
                    : "bg-slate-100 text-slate-600 hover:bg-slate-200 dark:bg-slate-800 dark:text-slate-300"
                }`}
              >
                {st}
              </button>
            ),
          )}
        </div>
      </div>

      <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
        {filtered.map((p) => {
          const noteVal = reviewNoteMap[p.id] ?? p.reviewNotes;
          const isBusy = busyId === p.id;
          return (
            <div key={p.id} className="clay-card flex flex-col justify-between gap-4 rounded-3xl p-5">
              <div className="space-y-3">
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <div className="flex items-center gap-2">
                      <h3 className="text-base font-extrabold">{isAr ? p.nameAr : p.nameEn}</h3>
                      {p.isOnline && (
                        <span className="h-2.5 w-2.5 rounded-full bg-emerald-500" title="Online" />
                      )}
                    </div>
                    <p className="text-xs text-slate-500 dark:text-slate-400">
                      {p.phoneE164} • {p.city} • {p.providerType}
                    </p>
                  </div>
                  <StatusPill
                    label={p.status}
                    tone={
                      p.status === "APPROVED"
                        ? "emerald"
                        : p.status === "UNDER_REVIEW"
                          ? "sapphire"
                          : p.status === "NEEDS_INFO"
                            ? "gold"
                            : "crimson"
                    }
                  />
                </div>

                <div className="flex flex-wrap gap-2 text-xs">
                  <span className="inline-flex items-center gap-1 rounded-xl bg-[#E6F3FC] px-2.5 py-1 font-semibold text-[#0284C7] dark:bg-[#0E2C3E] dark:text-[#38BDF8]">
                    <FileCheck2 className="h-3.5 w-3.5" />
                    {p.docsCount} {isAr ? "وثائق مرفقة" : "KYC Docs"}
                  </span>
                  <span className="inline-flex items-center gap-1 rounded-xl bg-[#E6F7F1] px-2.5 py-1 font-semibold text-[#0B6E4F] dark:bg-[#0D3327] dark:text-[#10B981]">
                    <Briefcase className="h-3.5 w-3.5" />
                    {p.basePriceSar} {sar}
                  </span>
                  <span className="inline-flex items-center gap-1 rounded-xl bg-[#FEF9C3] px-2.5 py-1 font-semibold text-[#CA8A04] dark:bg-[#2E2A0F] dark:text-[#EAB308]">
                    <Star className="h-3.5 w-3.5" />
                    {p.ratingAvg.toFixed(1)}
                  </span>
                  <span className="inline-flex items-center gap-1 rounded-xl bg-[#EEF2FF] px-2.5 py-1 font-semibold text-[#4F46E5] dark:bg-[#1F2448] dark:text-[#818CF8]">
                    <Clock className="h-3.5 w-3.5" />
                    ~{p.estimatedArrivalMins}m
                  </span>
                </div>

                <input
                  type="text"
                  value={noteVal}
                  onChange={(e) => setReviewNoteMap((m) => ({ ...m, [p.id]: e.target.value }))}
                  placeholder={isAr ? "ملاحظات المراجعة / سبب القرار..." : "KYC review notes..."}
                  className="w-full rounded-xl border border-slate-200 bg-white/75 px-3 py-2 text-xs outline-none focus:border-[#0D9488] dark:border-slate-700 dark:bg-slate-900/50"
                />
              </div>

              <div className="flex flex-wrap gap-2">
                <button
                  type="button"
                  disabled={isBusy}
                  onClick={() => onDecide(p.id, "APPROVE", noteVal || "Approved via Admin Portal")}
                  className="inline-flex items-center gap-1.5 rounded-xl bg-gradient-to-r from-[#0B6E4F] to-[#10B981] px-3.5 py-2 text-xs font-bold text-white shadow hover:opacity-95 disabled:opacity-50"
                >
                  <BadgeCheck className="h-4 w-4" />
                  {isAr ? "اعتماد" : "Approve"}
                </button>
                <button
                  type="button"
                  disabled={isBusy}
                  onClick={() => onDecide(p.id, "NEEDS_INFO", noteVal || "Additional KYC document requested")}
                  className="inline-flex items-center gap-1.5 rounded-xl bg-[#FEF9C3] px-3.5 py-2 text-xs font-bold text-[#CA8A04] hover:bg-[#FEF08A] disabled:opacity-50 dark:bg-[#2E2A0F] dark:text-[#EAB308]"
                >
                  <ShieldAlert className="h-4 w-4" />
                  {isAr ? "طلب استكمال" : "Needs Info"}
                </button>
                <button
                  type="button"
                  disabled={isBusy}
                  onClick={() => onDecide(p.id, "SUSPEND", noteVal || "Suspended pending compliance review")}
                  className="inline-flex items-center gap-1.5 rounded-xl bg-[#FEE2E2] px-3.5 py-2 text-xs font-bold text-[#DC2626] hover:bg-[#FECACA] disabled:opacity-50 dark:bg-[#3B151B] dark:text-[#F87171]"
                >
                  <XCircle className="h-4 w-4" />
                  {isAr ? "إيقاف" : "Suspend"}
                </button>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}

export function AccountsSection({
  accounts,
  lang,
  busyId,
  onToggleAuth,
}: {
  accounts: AccountRecord[];
  lang: Lang;
  busyId: string | null;
  onToggleAuth: (
    userId: string,
    patch: { canBookOrders?: boolean; canAcceptJobs?: boolean; isActive?: boolean },
  ) => Promise<void>;
}) {
  const isAr = lang === "ar";
  const [tab, setTab] = useState<"ALL" | "CLIENT" | "PROVIDER">("ALL");

  const visible = accounts.filter((a) => tab === "ALL" || a.accountType === tab);

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-lg font-extrabold">
            {isAr ? "حسابات العملاء والمزودين (MySQL V2)" : "Client & Provider Accounts (MySQL V2)"}
          </h2>
          <p className="text-xs text-slate-500 dark:text-slate-400">
            {isAr
              ? "التحكم في مصفوفة الصلاحيات account_authorizations المرتبطة بتطبيق الجوال"
              : "Manage live account_authorizations matrix synced with Android Client & Provider apps"}
          </p>
        </div>
        <div className="flex gap-2">
          {(["ALL", "CLIENT", "PROVIDER"] as const).map((t) => (
            <button
              key={t}
              type="button"
              onClick={() => setTab(t)}
              className={`rounded-xl px-3.5 py-1.5 text-xs font-bold transition ${
                tab === t
                  ? "bg-[#0D9488] text-white shadow"
                  : "bg-slate-200/70 text-slate-700 dark:bg-slate-800 dark:text-slate-300"
              }`}
            >
              {t}
            </button>
          ))}
        </div>
      </div>

      <div className="clay-card overflow-hidden rounded-3xl">
        <div className="overflow-x-auto">
          <table className="w-full text-start text-sm">
            <thead className="border-b border-slate-200/80 bg-slate-50/80 text-xs uppercase text-slate-500 dark:border-slate-700/70 dark:bg-slate-900/50 dark:text-slate-400">
              <tr>
                <th className="px-4 py-3 text-start">{isAr ? "الحساب" : "Account"}</th>
                <th className="px-4 py-3 text-start">{isAr ? "النوع" : "Type"}</th>
                <th className="px-4 py-3 text-start">{isAr ? "حجز الطلبات" : "Can Book"}</th>
                <th className="px-4 py-3 text-start">{isAr ? "استقبال المهام" : "Can Dispatch"}</th>
                <th className="px-4 py-3 text-start">{isAr ? "حالة الحساب" : "Status"}</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-200/60 dark:divide-slate-800">
              {visible.map((acc) => {
                const disabled = busyId === acc.userId;
                return (
                  <tr key={acc.userId} className="hover:bg-slate-50/60 dark:hover:bg-slate-800/30">
                    <td className="px-4 py-3.5">
                      <p className="font-bold">{acc.fullName}</p>
                      <p className="text-xs text-slate-500">
                        {acc.phoneE164} • {acc.city}
                      </p>
                    </td>
                    <td className="px-4 py-3.5">
                      <StatusPill
                        label={acc.accountType}
                        tone={acc.accountType === "CLIENT" ? "emerald" : "sapphire"}
                      />
                    </td>
                    <td className="px-4 py-3.5">
                      <button
                        type="button"
                        disabled={disabled}
                        onClick={() => onToggleAuth(acc.userId, { canBookOrders: !acc.canBookOrders })}
                        className={`rounded-xl px-3 py-1 text-xs font-bold transition ${
                          acc.canBookOrders
                            ? "bg-[#E6F7F1] text-[#0B6E4F] dark:bg-[#0D3327] dark:text-[#10B981]"
                            : "bg-slate-100 text-slate-500 dark:bg-slate-800"
                        }`}
                      >
                        {acc.canBookOrders ? (isAr ? "مسموح" : "Allowed") : isAr ? "مقيد" : "Blocked"}
                      </button>
                    </td>
                    <td className="px-4 py-3.5">
                      <button
                        type="button"
                        disabled={disabled}
                        onClick={() => onToggleAuth(acc.userId, { canAcceptJobs: !acc.canAcceptJobs })}
                        className={`rounded-xl px-3 py-1 text-xs font-bold transition ${
                          acc.canAcceptJobs
                            ? "bg-[#E0F7F4] text-[#0D9488] dark:bg-[#103538] dark:text-[#2DD4BF]"
                            : "bg-slate-100 text-slate-500 dark:bg-slate-800"
                        }`}
                      >
                        {acc.canAcceptJobs ? (isAr ? "مفعل" : "Enabled") : isAr ? "معطل" : "Disabled"}
                      </button>
                    </td>
                    <td className="px-4 py-3.5">
                      <button
                        type="button"
                        disabled={disabled}
                        onClick={() => onToggleAuth(acc.userId, { isActive: !acc.isActive })}
                        className="inline-flex items-center gap-1.5 text-xs font-bold"
                      >
                        <CheckCircle2
                          className={`h-4 w-4 ${acc.isActive ? "text-[#10B981]" : "text-rose-500"}`}
                        />
                        {acc.isActive ? (isAr ? "نشط" : "Active") : isAr ? "موقوف" : "Inactive"}
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
