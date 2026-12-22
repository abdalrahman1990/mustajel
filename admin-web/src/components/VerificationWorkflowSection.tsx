"use client";

import { useMemo, useState } from "react";
import {
  AlertCircle,
  BadgeCheck,
  CheckCircle2,
  Clock,
  ExternalLink,
  Eye,
  FileCheck2,
  FileWarning,
  RotateCcw,
  Search,
  ShieldAlert,
  ShieldCheck,
  X,
  XCircle,
} from "lucide-react";
import type { Lang } from "@/lib/i18n";
import type {
  DocumentType,
  DocumentVerificationStatus,
  ProviderDocumentRecord,
  ProviderRecord,
} from "@/lib/types";
import { StatusPill } from "./OverviewAndProviders";

type QueueFilter =
  | "ALL"
  | "PENDING_DOCS"
  | "REJECTED_DOCS"
  | "READY_TO_APPROVE"
  | "VERIFIED_ALL";

const DOC_TYPE_LABELS: Record<DocumentType, { ar: string; en: string }> = {
  NATIONAL_ID: { ar: "الهوية الوطنية", en: "National ID" },
  IQAMA: { ar: "الإقامة", en: "Iqama" },
  CR_LICENSE: { ar: "السجل التجاري / الرخصة", en: "CR / Commercial License" },
  VEHICLE_REG: { ar: "استمارة المركبة", en: "Vehicle Registration" },
  INSURANCE: { ar: "وثيقة التأمين", en: "Insurance Policy" },
  CERT: { ar: "الشهادة الفنية", en: "Technical Certificate" },
};

const QUICK_REJECTION_REASONS: Array<{ ar: string; en: string }> = [
  { ar: "تاريخ الصلاحية منتهي", en: "Expired document / license date" },
  { ar: "صورة غير واضحة أو مقصوصة", en: "Blurry, cropped, or unreadable scan" },
  { ar: "عدم تطابق الاسم مع الهوية", en: "Name mismatch with registered ID" },
  { ar: "نوع المستند غير مطابق للمطلوب", en: "Wrong document type uploaded" },
];

function isSafeDocUrl(url: string): boolean {
  const trimmed = (url || "").trim();
  if (!trimmed) return false;
  return (
    trimmed.startsWith("https://") ||
    trimmed.startsWith("http://") ||
    (trimmed.startsWith("/") && !trimmed.startsWith("//"))
  );
}

function docStatusTone(
  status: DocumentVerificationStatus,
): "emerald" | "gold" | "crimson" {
  if (status === "VERIFIED") return "emerald";
  if (status === "REJECTED") return "crimson";
  return "gold";
}

export function VerificationWorkflowSection({
  providers,
  lang,
  busyKey,
  onReviewDocument,
  onVerifyAllDocs,
  onDecideProvider,
}: {
  providers: ProviderRecord[];
  lang: Lang;
  busyKey: string | null;
  onReviewDocument: (
    providerId: string,
    documentId: string,
    status: DocumentVerificationStatus,
    rejectionNote: string,
  ) => Promise<void>;
  onVerifyAllDocs: (providerId: string) => Promise<void>;
  onDecideProvider: (
    providerId: string,
    decision: "APPROVE" | "REJECT" | "NEEDS_INFO" | "SUSPEND",
    notes: string,
  ) => Promise<void>;
}) {
  const isAr = lang === "ar";
  const [queueFilter, setQueueFilter] = useState<QueueFilter>("ALL");
  const [typeFilter, setTypeFilter] = useState<"ALL" | "INDIVIDUAL" | "COMPANY">("ALL");
  const [query, setQuery] = useState("");
  const [docNoteMap, setDocNoteMap] = useState<Record<string, string>>({});
  const [providerNoteMap, setProviderNoteMap] = useState<Record<string, string>>({});
  const [inspected, setInspected] = useState<{
    provider: ProviderRecord;
    doc: ProviderDocumentRecord;
  } | null>(null);
  const [modalNote, setModalNote] = useState("");
  const [validationError, setValidationError] = useState<string | null>(null);

  const stats = useMemo(() => {
    let pendingDocs = 0;
    let verifiedDocs = 0;
    let rejectedDocs = 0;
    let queueProviders = 0;

    for (const p of providers) {
      if (
        p.status === "UNDER_REVIEW" ||
        p.status === "NEEDS_INFO" ||
        p.status === "DRAFT"
      ) {
        queueProviders += 1;
      }
      for (const d of p.documents ?? []) {
        if (d.verificationStatus === "PENDING") pendingDocs += 1;
        else if (d.verificationStatus === "VERIFIED") verifiedDocs += 1;
        else if (d.verificationStatus === "REJECTED") rejectedDocs += 1;
      }
    }
    return { pendingDocs, verifiedDocs, rejectedDocs, queueProviders };
  }, [providers]);

  const filteredProviders = useMemo(() => {
    const q = query.trim().toLowerCase();
    return providers.filter((p) => {
      const docs = p.documents ?? [];
      const hasPending = docs.some((d) => d.verificationStatus === "PENDING");
      const hasRejected = docs.some((d) => d.verificationStatus === "REJECTED");
      const allVerified =
        docs.length > 0 && docs.every((d) => d.verificationStatus === "VERIFIED");

      if (queueFilter === "PENDING_DOCS" && !hasPending) return false;
      if (queueFilter === "REJECTED_DOCS" && !hasRejected) return false;
      if (
        queueFilter === "READY_TO_APPROVE" &&
        !(allVerified && p.status !== "APPROVED")
      ) {
        return false;
      }
      if (queueFilter === "VERIFIED_ALL" && !allVerified) return false;
      if (typeFilter !== "ALL" && p.providerType !== typeFilter) return false;

      if (!q) return true;
      return (
        p.nameAr.toLowerCase().includes(q) ||
        p.nameEn.toLowerCase().includes(q) ||
        p.phoneE164.includes(q) ||
        p.city.toLowerCase().includes(q)
      );
    });
  }, [providers, queueFilter, typeFilter, query]);

  async function handleRejectInline(
    providerId: string,
    doc: ProviderDocumentRecord,
  ) {
    const note = (docNoteMap[doc.id] ?? doc.rejectionNote ?? "").trim();
    if (!note) {
      setValidationError(
        isAr
          ? "يرجى إدخال سبب الرفض قبل رفض المستند."
          : "Please enter a rejection reason before rejecting this document.",
      );
      return;
    }
    setValidationError(null);
    await onReviewDocument(providerId, doc.id, "REJECTED", note);
  }

  function openInspector(provider: ProviderRecord, doc: ProviderDocumentRecord) {
    setInspected({ provider, doc });
    setModalNote(docNoteMap[doc.id] ?? doc.rejectionNote ?? "");
    setValidationError(null);
  }

  const filterChips: Array<{ id: QueueFilter; ar: string; en: string }> = [
    { id: "ALL", ar: "الكل", en: "All" },
    { id: "PENDING_DOCS", ar: "مستندات معلقة", en: "Pending Docs" },
    { id: "REJECTED_DOCS", ar: "بها مرفوض", en: "Rejected Docs" },
    { id: "READY_TO_APPROVE", ar: "جاهز للاعتماد", en: "Ready to Approve" },
    { id: "VERIFIED_ALL", ar: "مكتمل التوثيق", en: "All Verified" },
  ];

  return (
    <div className="space-y-6">
      {/* KPI Strip */}
      <div className="grid grid-cols-2 gap-4 xl:grid-cols-4">
        <div className="clay-card rounded-3xl p-5">
          <div className="flex items-start justify-between gap-2">
            <div>
              <p className="text-xs font-bold text-slate-500 dark:text-slate-400">
                {isAr ? "في طابور التحقق" : "Providers in Queue"}
              </p>
              <p className="mt-1 text-3xl font-extrabold">{stats.queueProviders}</p>
              <p className="mt-1 text-xs font-semibold text-slate-500">
                {isAr ? `من إجمالي ${providers.length}` : `of ${providers.length} total`}
              </p>
            </div>
            <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-gradient-to-br from-[#0B212A] to-[#0D3C4E] text-white shadow">
              <ShieldCheck className="h-5 w-5" />
            </div>
          </div>
        </div>

        <div className="clay-card rounded-3xl p-5">
          <div className="flex items-start justify-between gap-2">
            <div>
              <p className="text-xs font-bold text-[#8C6314] dark:text-[#EAB308]">
                {isAr ? "مستندات بانتظار المراجعة" : "Pending Documents"}
              </p>
              <p className="mt-1 text-3xl font-extrabold text-[#8C6314] dark:text-[#FACC15]">
                {stats.pendingDocs}
              </p>
              <p className="mt-1 text-xs font-semibold text-slate-500">
                {isAr ? "هوية / رخص / شهادات" : "ID / Licenses / Certs"}
              </p>
            </div>
            <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-gradient-to-br from-[#B58320] to-[#D9A436] text-white shadow">
              <Clock className="h-5 w-5" />
            </div>
          </div>
        </div>

        <div className="clay-card rounded-3xl p-5">
          <div className="flex items-start justify-between gap-2">
            <div>
              <p className="text-xs font-bold text-[#0A5C43] dark:text-[#10B981]">
                {isAr ? "مستندات موثقة" : "Verified Documents"}
              </p>
              <p className="mt-1 text-3xl font-extrabold text-[#0A5C43] dark:text-[#10B981]">
                {stats.verifiedDocs}
              </p>
              <p className="mt-1 text-xs font-semibold text-slate-500">
                {isAr ? "معتمدة للتفعيل" : "Cleared for dispatch"}
              </p>
            </div>
            <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-gradient-to-br from-[#0A5C43] to-[#10B981] text-white shadow">
              <FileCheck2 className="h-5 w-5" />
            </div>
          </div>
        </div>

        <div className="clay-card rounded-3xl p-5">
          <div className="flex items-start justify-between gap-2">
            <div>
              <p className="text-xs font-bold text-[#DC2626] dark:text-[#F87171]">
                {isAr ? "مستندات مرفوضة" : "Rejected Documents"}
              </p>
              <p className="mt-1 text-3xl font-extrabold text-[#DC2626] dark:text-[#F87171]">
                {stats.rejectedDocs}
              </p>
              <p className="mt-1 text-xs font-semibold text-slate-500">
                {isAr ? "تتطلب إعادة رفع" : "Requires re-upload"}
              </p>
            </div>
            <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-gradient-to-br from-[#B91C1C] to-[#EF4444] text-white shadow">
              <FileWarning className="h-5 w-5" />
            </div>
          </div>
        </div>
      </div>

      {/* Filters Toolbar */}
      <div className="clay-card flex flex-wrap items-center justify-between gap-3 rounded-3xl p-4">
        <div className="relative min-w-[230px] flex-1">
          <Search className="pointer-events-none absolute start-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder={
              isAr
                ? "ابحث بالاسم أو الجوال أو المدينة..."
                : "Search provider name, +966 phone, or city..."
            }
            className="w-full rounded-2xl border border-slate-200 bg-white/80 py-2 pe-4 ps-9 text-sm outline-none focus:border-[#0A5C43] dark:border-slate-700 dark:bg-slate-900/60"
          />
        </div>

        <div className="flex flex-wrap gap-1.5">
          {filterChips.map((chip) => (
            <button
              key={chip.id}
              type="button"
              onClick={() => setQueueFilter(chip.id)}
              className={`rounded-xl px-3 py-1.5 text-xs font-bold transition ${
                queueFilter === chip.id
                  ? "bg-[#0A5C43] text-white shadow-sm"
                  : "bg-slate-100 text-slate-600 hover:bg-slate-200 dark:bg-slate-800 dark:text-slate-300"
              }`}
            >
              {isAr ? chip.ar : chip.en}
            </button>
          ))}
        </div>

        <div className="inline-flex rounded-xl bg-slate-100 p-1 dark:bg-slate-800">
          {(["ALL", "INDIVIDUAL", "COMPANY"] as const).map((tp) => (
            <button
              key={tp}
              type="button"
              onClick={() => setTypeFilter(tp)}
              className={`rounded-lg px-2.5 py-1 text-[11px] font-bold transition ${
                typeFilter === tp
                  ? "bg-white text-[#0A5C43] shadow-sm dark:bg-slate-900 dark:text-[#10B981]"
                  : "text-slate-500 dark:text-slate-300"
              }`}
            >
              {tp === "ALL"
                ? isAr
                  ? "الكل"
                  : "All"
                : tp === "INDIVIDUAL"
                  ? isAr
                    ? "أفراد"
                    : "Individual"
                  : isAr
                    ? "شركات"
                    : "Company"}
            </button>
          ))}
        </div>
      </div>

      {validationError && (
        <div className="flex items-center gap-2 rounded-2xl border border-rose-200 bg-rose-50 px-4 py-2.5 text-xs font-bold text-rose-800 dark:border-rose-900/50 dark:bg-rose-950/40 dark:text-rose-300">
          <AlertCircle className="h-4 w-4 shrink-0" />
          <span>{validationError}</span>
        </div>
      )}

      {/* Provider Verification Cards */}
      <div className="space-y-5">
        {filteredProviders.map((provider) => {
          const docs = provider.documents ?? [];
          const totalDocs = docs.length;
          const verifiedCount = docs.filter(
            (d) => d.verificationStatus === "VERIFIED",
          ).length;
          const pendingCount = docs.filter(
            (d) => d.verificationStatus === "PENDING",
          ).length;
          const rejectedCount = docs.filter(
            (d) => d.verificationStatus === "REJECTED",
          ).length;
          const progressPct =
            totalDocs > 0 ? Math.round((verifiedCount / totalDocs) * 100) : 0;
          const hasIdVerified = docs.some(
            (d) =>
              (d.docType === "NATIONAL_ID" || d.docType === "IQAMA") &&
              d.verificationStatus === "VERIFIED",
          );
          const hasLicenseVerified = docs.some(
            (d) =>
              (d.docType === "CR_LICENSE" ||
                d.docType === "CERT" ||
                d.docType === "VEHICLE_REG") &&
              d.verificationStatus === "VERIFIED",
          );
          const allCleared =
            totalDocs > 0 && pendingCount === 0 && rejectedCount === 0;
          const provBusy = busyKey === provider.id || busyKey === `bulk_${provider.id}`;
          const finalNote = providerNoteMap[provider.id] ?? provider.reviewNotes;

          return (
            <article
              key={provider.id}
              className="clay-card space-y-5 rounded-3xl p-5 sm:p-6"
            >
              {/* Header + Checklist + Progress */}
              <div className="flex flex-col justify-between gap-4 border-b border-slate-200/70 pb-4 dark:border-slate-700/60 lg:flex-row lg:items-center">
                <div className="space-y-1.5">
                  <div className="flex flex-wrap items-center gap-2">
                    <h3 className="text-base font-extrabold">
                      {isAr ? provider.nameAr : provider.nameEn}
                    </h3>
                    <StatusPill
                      label={provider.status}
                      tone={
                        provider.status === "APPROVED"
                          ? "emerald"
                          : provider.status === "UNDER_REVIEW"
                            ? "sapphire"
                            : provider.status === "NEEDS_INFO"
                              ? "gold"
                              : "crimson"
                      }
                    />
                    <span className="rounded-lg bg-slate-100 px-2 py-0.5 text-[11px] font-bold text-slate-600 dark:bg-slate-800 dark:text-slate-300">
                      {provider.providerType}
                    </span>
                  </div>
                  <p className="text-xs text-slate-500 dark:text-slate-400">
                    <span dir="ltr">{provider.phoneE164}</span> • {provider.city} •{" "}
                    {provider.serviceSlugs.join(", ")}
                  </p>
                  <div className="flex flex-wrap items-center gap-2 pt-1 text-[11px] font-bold">
                    <span
                      className={`inline-flex items-center gap-1 rounded-full border px-2.5 py-0.5 ${
                        hasIdVerified
                          ? "border-emerald-200 bg-emerald-50 text-emerald-800 dark:border-emerald-900 dark:bg-emerald-950/50 dark:text-emerald-300"
                          : "border-slate-200 bg-slate-100 text-slate-500 dark:border-slate-700 dark:bg-slate-800"
                      }`}
                    >
                      <CheckCircle2 className="h-3.5 w-3.5" />
                      {isAr ? "الهوية / الإقامة" : "ID / Iqama"}
                    </span>
                    <span
                      className={`inline-flex items-center gap-1 rounded-full border px-2.5 py-0.5 ${
                        hasLicenseVerified
                          ? "border-emerald-200 bg-emerald-50 text-emerald-800 dark:border-emerald-900 dark:bg-emerald-950/50 dark:text-emerald-300"
                          : "border-slate-200 bg-slate-100 text-slate-500 dark:border-slate-700 dark:bg-slate-800"
                      }`}
                    >
                      <CheckCircle2 className="h-3.5 w-3.5" />
                      {isAr ? "الرخصة / الشهادة الفنية" : "License / Cert"}
                    </span>
                  </div>
                </div>

                <div className="flex min-w-[260px] flex-col gap-3 sm:flex-row sm:items-center">
                  <div className="flex-1">
                    <div className="mb-1 flex justify-between text-[11px] font-bold text-slate-600 dark:text-slate-300">
                      <span>{isAr ? "تقدم التحقق" : "Verification Progress"}</span>
                      <span dir="ltr">
                        {verifiedCount}/{totalDocs} ({progressPct}%)
                      </span>
                    </div>
                    <div className="h-2.5 w-full overflow-hidden rounded-full bg-slate-200/80 dark:bg-slate-800">
                      <div
                        className={`h-full rounded-full transition-all ${
                          allCleared
                            ? "bg-[#0A5C43] dark:bg-[#10B981]"
                            : rejectedCount > 0
                              ? "bg-rose-500"
                              : "bg-[#B58320]"
                        }`}
                        style={{ width: `${progressPct}%` }}
                      />
                    </div>
                  </div>

                  {totalDocs > 0 && (pendingCount > 0 || rejectedCount > 0) && (
                    <button
                      type="button"
                      disabled={provBusy}
                      onClick={() => onVerifyAllDocs(provider.id)}
                      className="whitespace-nowrap rounded-xl bg-[#0A5C43] px-3.5 py-2 text-xs font-bold text-white shadow transition hover:bg-[#084B36] disabled:opacity-50"
                    >
                      {isAr ? "اعتماد الكل" : "Verify All Docs"}
                    </button>
                  )}
                </div>
              </div>

              {/* Document Grid */}
              {docs.length === 0 ? (
                <div className="rounded-2xl border border-dashed border-slate-300 bg-slate-50/70 p-6 text-center text-xs text-slate-500 dark:border-slate-700 dark:bg-slate-900/40">
                  {isAr
                    ? "لم يتم رفع مستندات هوية أو تراخيص لهذا المزود بعد."
                    : "No ID or license documents uploaded yet for this provider."}
                </div>
              ) : (
                <div className="grid grid-cols-1 gap-4 md:grid-cols-2">
                  {docs.map((doc) => {
                    const label = DOC_TYPE_LABELS[doc.docType] ?? {
                      ar: doc.docType,
                      en: doc.docType,
                    };
                    const isDocBusy = busyKey === `doc_${doc.id}` || provBusy;
                    const safeUrl = isSafeDocUrl(doc.fileUrl);
                    const draftNote = docNoteMap[doc.id] ?? doc.rejectionNote ?? "";

                    return (
                      <div
                        key={doc.id}
                        className="flex flex-col justify-between gap-3 rounded-2xl border border-slate-200/80 bg-white/75 p-4 dark:border-slate-700/70 dark:bg-slate-900/50"
                      >
                        <div className="space-y-2">
                          <div className="flex items-start justify-between gap-2">
                            <div>
                              <p className="text-sm font-extrabold">
                                {isAr ? label.ar : label.en}
                              </p>
                              <p className="font-mono text-[11px] text-slate-500">
                                {doc.docType} • #{doc.id}
                              </p>
                            </div>
                            <StatusPill
                              label={doc.verificationStatus}
                              tone={docStatusTone(doc.verificationStatus)}
                            />
                          </div>

                          <div className="flex flex-wrap items-center gap-2 pt-0.5">
                            <button
                              type="button"
                              onClick={() => openInspector(provider, doc)}
                              className="inline-flex items-center gap-1 rounded-xl bg-slate-100 px-2.5 py-1 text-xs font-bold text-slate-700 transition hover:bg-slate-200 dark:bg-slate-800 dark:text-slate-200"
                            >
                              <Eye className="h-3.5 w-3.5" />
                              {isAr ? "معاينة وفحص" : "Inspect"}
                            </button>
                            {safeUrl ? (
                              <a
                                href={doc.fileUrl}
                                target="_blank"
                                rel="noopener noreferrer"
                                className="inline-flex items-center gap-1 text-xs font-bold text-[#0B8274] hover:underline dark:text-[#2DD4BF]"
                              >
                                <ExternalLink className="h-3.5 w-3.5" />
                                {isAr ? "فتح الملف" : "Open File"}
                              </a>
                            ) : (
                              <span className="text-[11px] text-slate-400">
                                {isAr ? "رابط غير متاح" : "URL unavailable"}
                              </span>
                            )}
                          </div>

                          {doc.rejectionNote && (
                            <div className="rounded-xl border border-rose-200 bg-rose-50 px-3 py-2 text-xs font-semibold text-rose-800 dark:border-rose-900/50 dark:bg-rose-950/40 dark:text-rose-300">
                              {isAr ? "سبب الرفض:" : "Rejection Note:"}{" "}
                              {doc.rejectionNote}
                            </div>
                          )}
                        </div>

                        <div className="space-y-2 border-t border-slate-200/70 pt-3 dark:border-slate-700/60">
                          <div className="flex flex-wrap items-center gap-2">
                            <button
                              type="button"
                              disabled={isDocBusy}
                              onClick={() =>
                                onReviewDocument(provider.id, doc.id, "VERIFIED", "")
                              }
                              className="inline-flex items-center gap-1 rounded-xl bg-[#0A5C43] px-3 py-1.5 text-xs font-bold text-white transition hover:bg-[#084B36] disabled:opacity-50"
                            >
                              <BadgeCheck className="h-3.5 w-3.5" />
                              {isAr ? "اعتماد" : "Approve"}
                            </button>
                            {doc.verificationStatus !== "PENDING" && (
                              <button
                                type="button"
                                disabled={isDocBusy}
                                onClick={() =>
                                  onReviewDocument(provider.id, doc.id, "PENDING", "")
                                }
                                className="inline-flex items-center gap-1 rounded-xl bg-slate-200 px-3 py-1.5 text-xs font-bold text-slate-700 transition hover:bg-slate-300 disabled:opacity-50 dark:bg-slate-800 dark:text-slate-200"
                              >
                                <RotateCcw className="h-3.5 w-3.5" />
                                {isAr ? "إعادة" : "Reset"}
                              </button>
                            )}
                          </div>

                          <div className="flex items-center gap-2">
                            <input
                              type="text"
                              value={draftNote}
                              onChange={(e) =>
                                setDocNoteMap((prev) => ({
                                  ...prev,
                                  [doc.id]: e.target.value,
                                }))
                              }
                              placeholder={
                                isAr
                                  ? "سبب الرفض (مطلوب)..."
                                  : "Rejection reason (required)..."
                              }
                              className="min-w-0 flex-1 rounded-xl border border-slate-300 bg-white px-3 py-1.5 text-xs outline-none focus:border-rose-500 dark:border-slate-700 dark:bg-slate-900"
                            />
                            <button
                              type="button"
                              disabled={isDocBusy}
                              onClick={() => handleRejectInline(provider.id, doc)}
                              className="inline-flex shrink-0 items-center gap-1 rounded-xl bg-rose-600 px-3 py-1.5 text-xs font-bold text-white transition hover:bg-rose-700 disabled:opacity-50"
                            >
                              <XCircle className="h-3.5 w-3.5" />
                              {isAr ? "رفض" : "Reject"}
                            </button>
                          </div>
                        </div>
                      </div>
                    );
                  })}
                </div>
              )}

              {/* Provider Activation Decision Bar */}
              <div className="flex flex-col justify-between gap-3 rounded-2xl border border-slate-200/80 bg-slate-50/90 p-4 dark:border-slate-700/60 dark:bg-slate-900/60 lg:flex-row lg:items-center">
                <p className="text-xs font-bold">
                  {allCleared ? (
                    <span className="text-[#0A5C43] dark:text-[#10B981]">
                      {isAr
                        ? "جميع المستندات موثقة — جاهز لتفعيل الحساب لاستقبال الطلبات."
                        : "All documents verified — ready to activate provider for dispatch."}
                    </span>
                  ) : (
                    <span className="text-[#8C6314] dark:text-[#EAB308]">
                      {isAr
                        ? `متبقي ${pendingCount} مستند معلق و ${rejectedCount} مرفوض.`
                        : `${pendingCount} pending and ${rejectedCount} rejected document(s) remain.`}
                    </span>
                  )}
                </p>

                <div className="flex flex-wrap items-center gap-2">
                  <input
                    type="text"
                    value={finalNote}
                    onChange={(e) =>
                      setProviderNoteMap((prev) => ({
                        ...prev,
                        [provider.id]: e.target.value,
                      }))
                    }
                    placeholder={
                      isAr ? "ملاحظة القرار النهائي..." : "Final KYC note..."
                    }
                    className="w-52 rounded-xl border border-slate-300 bg-white px-3 py-1.5 text-xs outline-none focus:border-[#0A5C43] dark:border-slate-700 dark:bg-slate-900"
                  />
                  <button
                    type="button"
                    disabled={provBusy}
                    onClick={() =>
                      onDecideProvider(
                        provider.id,
                        "APPROVE",
                        finalNote || "All ID & license documents verified",
                      )
                    }
                    className="inline-flex items-center gap-1 rounded-xl bg-[#0A5C43] px-3 py-1.5 text-xs font-bold text-white shadow hover:bg-[#084B36] disabled:opacity-50"
                  >
                    <ShieldCheck className="h-3.5 w-3.5" />
                    {isAr ? "اعتماد المزود" : "Approve Provider"}
                  </button>
                  <button
                    type="button"
                    disabled={provBusy}
                    onClick={() =>
                      onDecideProvider(
                        provider.id,
                        "NEEDS_INFO",
                        finalNote || "Updated ID/license documents requested",
                      )
                    }
                    className="inline-flex items-center gap-1 rounded-xl bg-[#FEF9C3] px-3 py-1.5 text-xs font-bold text-[#8C6314] hover:bg-[#FEF08A] disabled:opacity-50 dark:bg-[#2E2A0F] dark:text-[#EAB308]"
                  >
                    <ShieldAlert className="h-3.5 w-3.5" />
                    {isAr ? "استكمال" : "Request Info"}
                  </button>
                  <button
                    type="button"
                    disabled={provBusy}
                    onClick={() =>
                      onDecideProvider(
                        provider.id,
                        "REJECT",
                        finalNote || "Failed ID & license verification",
                      )
                    }
                    className="inline-flex items-center gap-1 rounded-xl bg-[#FEE2E2] px-3 py-1.5 text-xs font-bold text-[#DC2626] hover:bg-[#FECACA] disabled:opacity-50 dark:bg-[#3B151B] dark:text-[#F87171]"
                  >
                    <XCircle className="h-3.5 w-3.5" />
                    {isAr ? "رفض" : "Reject"}
                  </button>
                </div>
              </div>
            </article>
          );
        })}

        {filteredProviders.length === 0 && (
          <div className="clay-card rounded-3xl p-10 text-center text-sm text-slate-500">
            {isAr
              ? "لا توجد حسابات مطابقة لمعايير البحث أو التصفية."
              : "No providers match your verification filters."}
          </div>
        )}
      </div>

      {/* Document Inspection Modal */}
      {inspected && (
        <div
          className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/60 p-4 backdrop-blur-sm"
          role="dialog"
          aria-modal="true"
        >
          <div className="clay-card w-full max-w-lg space-y-4 rounded-3xl p-6">
            <div className="flex items-start justify-between gap-3 border-b border-slate-200 pb-3 dark:border-slate-700">
              <div>
                <h3 className="text-base font-extrabold">
                  {isAr
                    ? DOC_TYPE_LABELS[inspected.doc.docType]?.ar || inspected.doc.docType
                    : DOC_TYPE_LABELS[inspected.doc.docType]?.en || inspected.doc.docType}
                </h3>
                <p className="text-xs text-slate-500">
                  {isAr ? inspected.provider.nameAr : inspected.provider.nameEn} •{" "}
                  {inspected.doc.docType} #{inspected.doc.id}
                </p>
              </div>
              <button
                type="button"
                onClick={() => setInspected(null)}
                className="rounded-xl bg-slate-100 p-2 text-slate-600 hover:bg-slate-200 dark:bg-slate-800 dark:text-slate-300"
                aria-label="Close"
              >
                <X className="h-4 w-4" />
              </button>
            </div>

            <div className="space-y-2 rounded-2xl border border-slate-200 bg-slate-50/80 p-4 text-xs dark:border-slate-700 dark:bg-slate-900/60">
              <div className="flex items-center justify-between">
                <span className="font-bold text-slate-500">
                  {isAr ? "الحالة الحالية" : "Current Status"}
                </span>
                <StatusPill
                  label={inspected.doc.verificationStatus}
                  tone={docStatusTone(inspected.doc.verificationStatus)}
                />
              </div>
              <div className="flex items-center justify-between gap-3">
                <span className="font-bold text-slate-500">
                  {isAr ? "تاريخ الرفع" : "Uploaded At"}
                </span>
                <span dir="ltr" className="font-mono text-slate-700 dark:text-slate-300">
                  {new Date(inspected.doc.uploadedAt).toLocaleString()}
                </span>
              </div>
              <div className="pt-2">
                {isSafeDocUrl(inspected.doc.fileUrl) ? (
                  <a
                    href={inspected.doc.fileUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="inline-flex w-full items-center justify-center gap-2 rounded-xl border border-[#0B8274]/30 bg-[#E0F7F4] px-4 py-2.5 text-xs font-extrabold text-[#0B8274] hover:opacity-90 dark:bg-[#103538] dark:text-[#2DD4BF]"
                  >
                    <ExternalLink className="h-4 w-4" />
                    {isAr ? "فتح المستند في نافذة جديدة" : "Open Document in New Tab"}
                  </a>
                ) : (
                  <p className="text-center text-xs text-slate-400">
                    {isAr ? "رابط المستند غير صالح" : "Document URL is missing or unsafe"}
                  </p>
                )}
              </div>
            </div>

            <div className="space-y-2">
              <p className="text-xs font-bold text-slate-600 dark:text-slate-300">
                {isAr ? "أسباب رفض سريعة" : "Quick Rejection Reasons"}
              </p>
              <div className="flex flex-wrap gap-1.5">
                {QUICK_REJECTION_REASONS.map((r) => {
                  const text = isAr ? r.ar : r.en;
                  return (
                    <button
                      key={r.en}
                      type="button"
                      onClick={() => setModalNote(text)}
                      className="rounded-full border border-slate-200 bg-white px-2.5 py-1 text-[11px] font-semibold text-slate-700 hover:border-rose-300 hover:text-rose-700 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-200"
                    >
                      {text}
                    </button>
                  );
                })}
              </div>
              <textarea
                rows={2}
                value={modalNote}
                onChange={(e) => setModalNote(e.target.value)}
                placeholder={
                  isAr
                    ? "اكتب ملاحظة التحقق أو سبب الرفض..."
                    : "Enter verification note or rejection reason..."
                }
                className="w-full rounded-xl border border-slate-300 bg-white px-3 py-2 text-xs outline-none focus:border-[#0A5C43] dark:border-slate-700 dark:bg-slate-900"
              />
            </div>

            <div className="flex flex-wrap justify-end gap-2 pt-1">
              <button
                type="button"
                onClick={async () => {
                  await onReviewDocument(
                    inspected.provider.id,
                    inspected.doc.id,
                    "VERIFIED",
                    "",
                  );
                  setInspected(null);
                }}
                className="inline-flex items-center gap-1.5 rounded-xl bg-[#0A5C43] px-4 py-2 text-xs font-bold text-white hover:bg-[#084B36]"
              >
                <BadgeCheck className="h-4 w-4" />
                {isAr ? "اعتماد المستند" : "Approve Document"}
              </button>
              <button
                type="button"
                onClick={async () => {
                  const clean = modalNote.trim();
                  if (!clean) {
                    setValidationError(
                      isAr
                        ? "سبب الرفض مطلوب لرفض المستند."
                        : "A rejection note is required to reject this document.",
                    );
                    return;
                  }
                  await onReviewDocument(
                    inspected.provider.id,
                    inspected.doc.id,
                    "REJECTED",
                    clean,
                  );
                  setInspected(null);
                }}
                className="inline-flex items-center gap-1.5 rounded-xl bg-rose-600 px-4 py-2 text-xs font-bold text-white hover:bg-rose-700"
              >
                <XCircle className="h-4 w-4" />
                {isAr ? "رفض المستند" : "Reject Document"}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
