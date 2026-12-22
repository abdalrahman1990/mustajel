"use client";

import { useState } from "react";
import {
  CheckCircle2,
  Coins,
  Plus,
  Scale,
  Settings,
  ShieldCheck,
  SlidersHorizontal,
  Truck,
  Wrench,
} from "lucide-react";
import type { Lang } from "@/lib/i18n";
import { UI_COPY } from "@/lib/i18n";
import type {
  AuditLogRecord,
  DisputeRecord,
  OrderRecord,
  OrderStatus,
  PlatformSettings,
  ServiceRecord,
} from "@/lib/types";
import { StatusPill } from "./OverviewAndProviders";

export function ServicesSection({
  services,
  lang,
  busyKey,
  onToggleService,
  onCreateService,
}: {
  services: ServiceRecord[];
  lang: Lang;
  busyKey: string | null;
  onToggleService: (slug: string, isActive: boolean, fee: number, commissionPct: number) => Promise<void>;
  onCreateService: (payload: {
    slug: string;
    nameAr: string;
    nameEn: string;
    baseInspectionFee: number;
    perKmRate: number;
    commissionPct: number;
    defaultEtaMins: number;
    isActive: boolean;
  }) => Promise<void>;
}) {
  const isAr = lang === "ar";
  const sar = UI_COPY[lang].sar;
  const [showAdd, setShowAdd] = useState(false);
  const [slug, setSlug] = useState("");
  const [nameAr, setNameAr] = useState("");
  const [nameEn, setNameEn] = useState("");
  const [fee, setFee] = useState("95");
  const [comm, setComm] = useState("15");
  const [eta, setEta] = useState("18");

  async function submitNew(e: React.FormEvent) {
    e.preventDefault();
    if (!slug.trim() || !nameAr.trim() || !nameEn.trim()) return;
    await onCreateService({
      slug: slug.trim().toLowerCase(),
      nameAr: nameAr.trim(),
      nameEn: nameEn.trim(),
      baseInspectionFee: Number(fee) || 85,
      perKmRate: 0,
      commissionPct: Number(comm) || 15,
      defaultEtaMins: Number(eta) || 18,
      isActive: true,
    });
    setSlug("");
    setNameAr("");
    setNameEn("");
    setShowAdd(false);
  }

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h2 className="text-lg font-extrabold">
            {isAr ? "كتالوج الخدمات الديناميكي" : "Dynamic Services Catalog"}
          </h2>
          <p className="text-xs text-slate-500 dark:text-slate-400">
            {isAr
              ? "تفعيل أو إيقاف الخدمات وتحديث رسوم الفحص والعمولة فوراً لتطبيق العملاء"
              : "Toggle active vs coming-soon services and adjust SAR inspection fees & commissions"}
          </p>
        </div>
        <button
          type="button"
          onClick={() => setShowAdd((v) => !v)}
          className="inline-flex items-center gap-1.5 rounded-2xl bg-gradient-to-r from-[#0D9488] to-[#14B8A6] px-4 py-2.5 text-xs font-bold text-white shadow-lg"
        >
          <Plus className="h-4 w-4" />
          {isAr ? "إضافة خدمة جديدة" : "Add New Service"}
        </button>
      </div>

      {showAdd && (
        <form onSubmit={submitNew} className="clay-card grid grid-cols-1 gap-3 rounded-3xl p-5 sm:grid-cols-3">
          <input
            required
            value={slug}
            onChange={(e) => setSlug(e.target.value)}
            placeholder="slug (e.g. locksmith)"
            className="rounded-xl border border-slate-200 bg-white/80 px-3 py-2 text-xs outline-none dark:border-slate-700 dark:bg-slate-900/60"
          />
          <input
            required
            value={nameAr}
            onChange={(e) => setNameAr(e.target.value)}
            placeholder="الاسم بالعربي (مثال: فتح أقفال)"
            className="rounded-xl border border-slate-200 bg-white/80 px-3 py-2 text-xs outline-none dark:border-slate-700 dark:bg-slate-900/60"
          />
          <input
            required
            value={nameEn}
            onChange={(e) => setNameEn(e.target.value)}
            placeholder="English Name (e.g. Locksmith)"
            className="rounded-xl border border-slate-200 bg-white/80 px-3 py-2 text-xs outline-none dark:border-slate-700 dark:bg-slate-900/60"
          />
          <input
            type="number"
            value={fee}
            onChange={(e) => setFee(e.target.value)}
            placeholder="Fee (SAR)"
            className="rounded-xl border border-slate-200 bg-white/80 px-3 py-2 text-xs outline-none dark:border-slate-700 dark:bg-slate-900/60"
          />
          <input
            type="number"
            value={comm}
            onChange={(e) => setComm(e.target.value)}
            placeholder="Commission %"
            className="rounded-xl border border-slate-200 bg-white/80 px-3 py-2 text-xs outline-none dark:border-slate-700 dark:bg-slate-900/60"
          />
          <div className="flex gap-2">
            <input
              type="number"
              value={eta}
              onChange={(e) => setEta(e.target.value)}
              placeholder="ETA mins"
              className="w-full rounded-xl border border-slate-200 bg-white/80 px-3 py-2 text-xs outline-none dark:border-slate-700 dark:bg-slate-900/60"
            />
            <button
              type="submit"
              className="shrink-0 rounded-xl bg-[#0B6E4F] px-4 py-2 text-xs font-bold text-white"
            >
              {isAr ? "حفظ" : "Save"}
            </button>
          </div>
        </form>
      )}

      <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
        {services.map((svc) => (
          <div key={svc.slug} className="clay-card flex flex-col justify-between gap-4 rounded-3xl p-5">
            <div className="flex items-start justify-between gap-3">
              <div className="flex items-center gap-3">
                <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-[#E6F7F1] text-[#0B6E4F] dark:bg-[#0D3327] dark:text-[#10B981]">
                  {svc.requiresDropoff ? <Truck className="h-5 w-5" /> : <Wrench className="h-5 w-5" />}
                </div>
                <div>
                  <h3 className="text-base font-extrabold">{isAr ? svc.nameAr : svc.nameEn}</h3>
                  <p className="text-xs text-slate-500">/{svc.slug} • ETA ~{svc.defaultEtaMins}m</p>
                </div>
              </div>
              <StatusPill
                label={svc.isActive ? (isAr ? "مفعلة" : "Active") : isAr ? "قريباً" : "Draft"}
                tone={svc.isActive ? "emerald" : "slate"}
              />
            </div>

            <div className="grid grid-cols-3 gap-2 rounded-2xl bg-white/70 p-3 text-center text-xs dark:bg-slate-900/50">
              <div>
                <p className="text-slate-400">{isAr ? "الفحص" : "Base Fee"}</p>
                <p className="font-extrabold">{svc.baseInspectionFee} {sar}</p>
              </div>
              <div>
                <p className="text-slate-400">{isAr ? "لكل كم" : "Per KM"}</p>
                <p className="font-extrabold">{svc.perKmRate} {sar}</p>
              </div>
              <div>
                <p className="text-slate-400">{isAr ? "العمولة" : "Comm."}</p>
                <p className="font-extrabold text-[#0D9488]">{svc.commissionPct}%</p>
              </div>
            </div>

            <div className="flex items-center justify-between gap-2">
              <button
                type="button"
                disabled={busyKey === svc.slug}
                onClick={() =>
                  onToggleService(svc.slug, !svc.isActive, svc.baseInspectionFee, svc.commissionPct)
                }
                className={`w-full rounded-xl py-2 text-xs font-bold transition ${
                  svc.isActive
                    ? "bg-slate-200/80 text-slate-700 hover:bg-slate-300 dark:bg-slate-800 dark:text-slate-200"
                    : "bg-gradient-to-r from-[#0B6E4F] to-[#10B981] text-white shadow"
                }`}
              >
                {svc.isActive
                  ? isAr ? "تعطيل مؤقت" : "Set Coming Soon"
                  : isAr ? "تفعيل بالمتجر" : "Activate in App"}
              </button>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

export function OrdersSection({
  orders,
  lang,
  busyCode,
  onUpdateStatus,
}: {
  orders: OrderRecord[];
  lang: Lang;
  busyCode: string | null;
  onUpdateStatus: (code: string, status: OrderStatus) => Promise<void>;
}) {
  const isAr = lang === "ar";
  const sar = UI_COPY[lang].sar;
  const statuses: OrderStatus[] = [
    "NEW",
    "ACCEPTED",
    "ON_THE_WAY",
    "INSPECTING",
    "IN_PROGRESS",
    "COMPLETED",
    "CANCELLED",
    "DISPUTED",
  ];

  return (
    <div className="clay-card overflow-hidden rounded-3xl">
      <div className="border-b border-slate-200/70 px-5 py-4 dark:border-slate-700/60">
        <h2 className="text-lg font-extrabold">
          {isAr ? "سجل الطلبات المباشرة والتوجيه" : "Live Orders & Dispatch Control"}
        </h2>
      </div>
      <div className="overflow-x-auto">
        <table className="w-full text-start text-sm">
          <thead className="bg-slate-50/80 text-xs uppercase text-slate-500 dark:bg-slate-900/50 dark:text-slate-400">
            <tr>
              <th className="px-4 py-3 text-start">{isAr ? "الطلب" : "Order"}</th>
              <th className="px-4 py-3 text-start">{isAr ? "العميل والمزود" : "Customer / Pro"}</th>
              <th className="px-4 py-3 text-start">{isAr ? "المبلغ والعمولة" : "Total & Fee"}</th>
              <th className="px-4 py-3 text-start">{isAr ? "الحالة" : "Status"}</th>
              <th className="px-4 py-3 text-start">{isAr ? "تحديث الحالة" : "Update"}</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-200/60 dark:divide-slate-800">
            {orders.map((o) => (
              <tr key={o.orderCode}>
                <td className="px-4 py-3.5">
                  <p className="font-extrabold">#{o.orderCode}</p>
                  <p className="text-xs text-slate-500">{isAr ? o.serviceNameAr : o.serviceNameEn}</p>
                </td>
                <td className="px-4 py-3.5">
                  <p className="font-semibold">{o.customerName}</p>
                  <p className="text-xs text-slate-500">{o.providerName}</p>
                </td>
                <td className="px-4 py-3.5">
                  <p className="font-extrabold text-[#0B6E4F] dark:text-[#10B981]">
                    {o.finalTotalSar} {sar}
                  </p>
                  <p className="text-xs text-slate-500">
                    {o.paymentMethod} • Fee {o.platformFeeSar} {sar}
                  </p>
                </td>
                <td className="px-4 py-3.5">
                  <div className="flex flex-col gap-1">
                    <StatusPill
                      label={o.status}
                      tone={
                        o.status === "COMPLETED"
                          ? "emerald"
                          : o.status === "DISPUTED" || o.status === "CANCELLED"
                            ? "crimson"
                            : "teal"
                      }
                    />
                    {o.slaLateCreditApplied && (
                      <span className="text-[11px] font-bold text-[#CA8A04]">10% SLA Credit Applied</span>
                    )}
                  </div>
                </td>
                <td className="px-4 py-3.5">
                  <select
                    disabled={busyCode === o.orderCode}
                    value={o.status}
                    onChange={(e) => onUpdateStatus(o.orderCode, e.target.value as OrderStatus)}
                    className="rounded-xl border border-slate-200 bg-white px-2.5 py-1.5 text-xs font-semibold outline-none dark:border-slate-700 dark:bg-slate-900"
                  >
                    {statuses.map((s) => (
                      <option key={s} value={s}>
                        {s}
                      </option>
                    ))}
                  </select>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export function DisputesSection({
  disputes,
  lang,
  busyId,
  onResolve,
}: {
  disputes: DisputeRecord[];
  lang: Lang;
  busyId: string | null;
  onResolve: (id: string, refundSar: number, note: string) => Promise<void>;
}) {
  const isAr = lang === "ar";
  const sar = UI_COPY[lang].sar;
  const [refunds, setRefunds] = useState<Record<string, string>>({});
  const [notes, setNotes] = useState<Record<string, string>>({});

  return (
    <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
      {disputes.map((d) => {
        const isClosed = d.status === "RESOLVED_REFUND" || d.status === "RESOLVED_NO_REFUND";
        const refVal = refunds[d.id] ?? String(d.refundAmountSar || 25);
        const noteVal = notes[d.id] ?? d.resolutionNote;
        return (
          <div key={d.id} className="clay-card flex flex-col justify-between gap-4 rounded-3xl p-5">
            <div className="space-y-2.5">
              <div className="flex items-center justify-between gap-2">
                <div className="flex items-center gap-2">
                  <Scale className="h-5 w-5 text-[#4F46E5]" />
                  <h3 className="text-base font-extrabold">
                    #{d.orderCode} • {d.reasonCode}
                  </h3>
                </div>
                <StatusPill
                  label={d.status}
                  tone={isClosed ? "emerald" : "crimson"}
                />
              </div>
              <p className="text-xs text-slate-500">
                {isAr ? "مقدم النزاع:" : "Opened by:"} {d.openedByName}
              </p>
              <p className="rounded-2xl bg-white/75 p-3 text-sm dark:bg-slate-900/50">
                {d.description}
              </p>
            </div>

            {isClosed ? (
              <div className="rounded-2xl bg-[#E6F7F1] p-3 text-xs font-semibold text-[#0B6E4F] dark:bg-[#0D3327] dark:text-[#10B981]">
                {d.resolutionNote} ({d.refundAmountSar} {sar})
              </div>
            ) : (
              <div className="space-y-2">
                <div className="flex gap-2">
                  <input
                    type="number"
                    min={0}
                    value={refVal}
                    onChange={(e) => setRefunds((m) => ({ ...m, [d.id]: e.target.value }))}
                    className="w-28 rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs outline-none dark:border-slate-700 dark:bg-slate-900"
                    placeholder="SAR"
                  />
                  <input
                    type="text"
                    value={noteVal}
                    onChange={(e) => setNotes((m) => ({ ...m, [d.id]: e.target.value }))}
                    className="flex-1 rounded-xl border border-slate-200 bg-white px-3 py-2 text-xs outline-none dark:border-slate-700 dark:bg-slate-900"
                    placeholder={isAr ? "قرار التسوية والملاحظة..." : "Resolution note..."}
                  />
                </div>
                <button
                  type="button"
                  disabled={busyId === d.id}
                  onClick={() =>
                    onResolve(
                      d.id,
                      Number(refVal) || 0,
                      noteVal || "Resolved by Admin Disputes Team",
                    )
                  }
                  className="inline-flex w-full items-center justify-center gap-1.5 rounded-xl bg-gradient-to-r from-[#0D9488] to-[#0284C7] py-2.5 text-xs font-bold text-white shadow"
                >
                  <CheckCircle2 className="h-4 w-4" />
                  {isAr ? "اعتماد التسوية وإغلاق النزاع" : "Approve Settlement & Resolve"}
                </button>
              </div>
            )}
          </div>
        );
      })}
    </div>
  );
}

export function SettingsAndAuditSection({
  settings,
  auditLogs,
  lang,
  saving,
  onSaveSettings,
}: {
  settings: PlatformSettings;
  auditLogs: AuditLogRecord[];
  lang: Lang;
  saving: boolean;
  onSaveSettings: (next: PlatformSettings) => Promise<void>;
}) {
  const isAr = lang === "ar";
  const [form, setForm] = useState<PlatformSettings>(settings);

  return (
    <div className="grid grid-cols-1 gap-6 xl:grid-cols-5">
      <div className="clay-card rounded-3xl p-5 xl:col-span-2">
        <div className="mb-4 flex items-center gap-2">
          <SlidersHorizontal className="h-5 w-5 text-[#0D9488]" />
          <h2 className="text-base font-extrabold">
            {isAr ? "إعدادات المنصة والضمان (MySQL)" : "Platform Settings & SLA Rules"}
          </h2>
        </div>

        <div className="space-y-3 text-xs">
          <label className="block">
            <span className="mb-1 flex items-center gap-1.5 font-bold">
              <Coins className="h-3.5 w-3.5 text-[#0B6E4F]" />
              {isAr ? "نسبة العمولة الافتراضية (%)" : "Default Commission (%)"}
            </span>
            <input
              type="number"
              value={form.defaultCommissionPct}
              onChange={(e) => setForm({ ...form, defaultCommissionPct: Number(e.target.value) })}
              className="w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm font-bold outline-none dark:border-slate-700 dark:bg-slate-900"
            />
          </label>
          <label className="block">
            <span className="mb-1 flex items-center gap-1.5 font-bold">
              <ShieldCheck className="h-3.5 w-3.5 text-[#0284C7]" />
              {isAr ? "نسبة تعويض التأخير بالمحفظة (%)" : "Late Arrival SLA Credit (%)"}
            </span>
            <input
              type="number"
              value={form.slaLateCreditPct}
              onChange={(e) => setForm({ ...form, slaLateCreditPct: Number(e.target.value) })}
              className="w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm font-bold outline-none dark:border-slate-700 dark:bg-slate-900"
            />
          </label>
          <label className="block">
            <span className="mb-1 flex items-center gap-1.5 font-bold">
              <Settings className="h-3.5 w-3.5 text-[#4F46E5]" />
              {isAr ? "مدة موجة التوجيه (ثانية)" : "Dispatch Wave Duration (Seconds)"}
            </span>
            <input
              type="number"
              value={form.dispatchWaveSeconds}
              onChange={(e) => setForm({ ...form, dispatchWaveSeconds: Number(e.target.value) })}
              className="w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm font-bold outline-none dark:border-slate-700 dark:bg-slate-900"
            />
          </label>
          <label className="block">
            <span className="mb-1 block font-bold">
              {isAr ? "ضريبة القيمة المضافة (%)" : "Saudi VAT (%)"}
            </span>
            <input
              type="number"
              value={form.vatPct}
              onChange={(e) => setForm({ ...form, vatPct: Number(e.target.value) })}
              className="w-full rounded-xl border border-slate-200 bg-white px-3 py-2 text-sm font-bold outline-none dark:border-slate-700 dark:bg-slate-900"
            />
          </label>
          <button
            type="button"
            disabled={saving}
            onClick={() => onSaveSettings(form)}
            className="mt-2 w-full rounded-2xl bg-gradient-to-r from-[#0B6E4F] to-[#0D9488] py-2.5 text-xs font-bold text-white shadow-lg disabled:opacity-50"
          >
            {saving
              ? isAr ? "جاري الحفظ..." : "Saving..."
              : isAr ? "حفظ الإعدادات في MySQL" : "Save Settings to MySQL"}
          </button>
        </div>
      </div>

      <div className="clay-card rounded-3xl p-5 xl:col-span-3">
        <h2 className="mb-4 text-base font-extrabold">
          {isAr ? "سجل التدقيق والعمليات (Immutable Audit Logs)" : "Immutable Compliance Audit Logs"}
        </h2>
        <div className="max-h-[420px] space-y-2.5 overflow-y-auto pe-1">
          {auditLogs.map((log) => (
            <div
              key={log.id}
              className="rounded-2xl border border-slate-200/70 bg-white/75 p-3.5 text-xs dark:border-slate-700/60 dark:bg-slate-900/50"
            >
              <div className="flex items-center justify-between gap-2">
                <span className="font-extrabold text-[#0B6E4F] dark:text-[#10B981]">
                  {log.actorName} ({log.actorRole})
                </span>
                <span className="text-[11px] text-slate-400">
                  {new Date(log.createdAt).toLocaleString(isAr ? "ar-SA" : "en-US")}
                </span>
              </div>
              <p className="mt-1 font-medium">{isAr ? log.actionAr : log.actionEn}</p>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
