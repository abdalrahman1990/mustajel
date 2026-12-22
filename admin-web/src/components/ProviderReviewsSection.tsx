"use client";

import { useMemo, useState } from "react";
import {
  BadgeCheck,
  Search,
  Star,
  UserCheck,
} from "lucide-react";
import type { Lang } from "@/lib/i18n";
import type { ProviderRecord, ProviderReviewRecord } from "@/lib/types";

function StarsRow({
  rating,
  size = "sm",
}: {
  rating: number;
  size?: "sm" | "lg";
}) {
  const rounded = Math.round(rating);
  const cls = size === "lg" ? "h-5 w-5" : "h-3.5 w-3.5";
  return (
    <span className="inline-flex items-center gap-0.5" dir="ltr">
      {[1, 2, 3, 4, 5].map((i) => (
        <Star
          key={i}
          className={`${cls} ${
            i <= rounded
              ? "fill-[#D9A436] text-[#D9A436]"
              : "text-slate-300 dark:text-slate-600"
          }`}
        />
      ))}
    </span>
  );
}

export function ProviderReviewsSection({
  providers,
  reviews,
  lang,
}: {
  providers: ProviderRecord[];
  reviews: ProviderReviewRecord[];
  lang: Lang;
}) {
  const isAr = lang === "ar";
  const [selectedProviderId, setSelectedProviderId] = useState<string>("ALL");
  const [selectedStar, setSelectedStar] = useState<number | null>(null);
  const [query, setQuery] = useState("");

  const scopedReviews = useMemo(
    () =>
      selectedProviderId === "ALL"
        ? reviews
        : reviews.filter((r) => r.providerId === selectedProviderId),
    [reviews, selectedProviderId],
  );

  const summary = useMemo(() => {
    const total = scopedReviews.length;
    const avg =
      total > 0
        ? scopedReviews.reduce((s, r) => s + r.stars, 0) / total
        : 0;
    const distribution = [5, 4, 3, 2, 1].map((star) => {
      const count = scopedReviews.filter((r) => r.stars === star).length;
      const pct = total > 0 ? Math.round((count / total) * 100) : 0;
      return { star, count, pct };
    });
    const verifiedCount = scopedReviews.filter((r) => r.isVerifiedBooking).length;
    const verifiedPct = total > 0 ? Math.round((verifiedCount / total) * 100) : 0;
    const fiveStarPct = distribution[0]?.pct ?? 0;

    return { total, avg, distribution, verifiedPct, fiveStarPct };
  }, [scopedReviews]);

  const filteredReviews = useMemo(() => {
    const q = query.trim().toLowerCase();
    return scopedReviews.filter((r) => {
      if (selectedStar !== null && r.stars !== selectedStar) return false;
      if (!q) return true;
      return (
        r.customerName.toLowerCase().includes(q) ||
        r.providerNameAr.toLowerCase().includes(q) ||
        r.providerNameEn.toLowerCase().includes(q) ||
        r.orderCode.toLowerCase().includes(q) ||
        r.comment.toLowerCase().includes(q)
      );
    });
  }, [scopedReviews, selectedStar, query]);

  return (
    <div className="space-y-6">
      {/* Hero Rating Breakdown Card */}
      <section className="clay-card rounded-3xl p-5 sm:p-6">
        <div className="mb-5 flex flex-wrap items-start justify-between gap-3">
          <div>
            <div className="flex flex-wrap items-center gap-2.5">
              <h2 className="text-base font-extrabold sm:text-lg">
                {isAr
                  ? "توزيع التقييمات والمراجعات الموثقة"
                  : "Star Rating & Verified Customer Review Breakdown"}
              </h2>
              <span className="inline-flex items-center gap-1 rounded-full border border-emerald-200 bg-emerald-50 px-2.5 py-0.5 text-[11px] font-bold text-emerald-800 dark:border-emerald-900 dark:bg-emerald-950/60 dark:text-emerald-300">
                <BadgeCheck className="h-3.5 w-3.5" />
                {summary.verifiedPct}% {isAr ? "حجوزات موثقة" : "Verified Bookings"}
              </span>
            </div>
            <p className="mt-0.5 text-xs text-slate-500 dark:text-slate-400">
              {isAr
                ? "اضغط على أي شريط نجوم لتصفية مراجعات العملاء الموثقة مباشرة"
                : "Click any star bar to filter verified customer reviews below"}
            </p>
          </div>

          <select
            value={selectedProviderId}
            onChange={(e) => {
              setSelectedProviderId(e.target.value);
              setSelectedStar(null);
            }}
            className="rounded-xl border border-slate-200 bg-white px-3.5 py-2 text-xs font-bold outline-none focus:border-[#0A5C43] dark:border-slate-700 dark:bg-slate-900"
          >
            <option value="ALL">
              {isAr ? "جميع مزودي الخدمة" : "All Service Providers"}
            </option>
            {providers.map((p) => (
              <option key={p.id} value={p.id}>
                {isAr ? p.nameAr : p.nameEn}
              </option>
            ))}
          </select>
        </div>

        <div className="grid grid-cols-1 items-center gap-6 lg:grid-cols-12">
          <div className="rounded-2xl border border-slate-200/80 bg-white/75 p-5 text-center dark:border-slate-700/60 dark:bg-slate-900/50 lg:col-span-3">
            <div
              dir="ltr"
              className="text-5xl font-extrabold text-[#0A5C43] dark:text-[#10B981]"
            >
              {summary.total > 0 ? summary.avg.toFixed(1) : "—"}
            </div>
            <div className="mt-2 flex justify-center">
              <StarsRow rating={summary.avg} size="lg" />
            </div>
            <p className="mt-1.5 text-xs font-bold text-slate-600 dark:text-slate-300">
              {summary.total}{" "}
              {isAr ? "مراجعة موثقة" : "verified reviews"}
            </p>
            <span className="mt-3 inline-block rounded-full border border-[#E6D19F] bg-[#FCF5E5] px-2.5 py-0.5 text-[11px] font-bold text-[#8C6314] dark:border-[#B58320]/40 dark:bg-[#2E2610] dark:text-[#EAB308]">
              {summary.fiveStarPct}% {isAr ? "5 نجوم" : "5-Star Share"}
            </span>
          </div>

          <div className="space-y-2 lg:col-span-9">
            {summary.distribution.map((row) => {
              const active = selectedStar === row.star;
              const barColor =
                row.star >= 4
                  ? "bg-[#D9A436]"
                  : row.star === 3
                    ? "bg-[#0B8274]"
                    : "bg-rose-500";
              return (
                <button
                  key={row.star}
                  type="button"
                  onClick={() => setSelectedStar(active ? null : row.star)}
                  className={`flex w-full items-center gap-3 rounded-xl px-3 py-2 text-xs font-bold transition ${
                    active
                      ? "bg-[#FCF5E5] ring-1 ring-[#D9A436] dark:bg-[#2E2610]"
                      : "hover:bg-slate-100/80 dark:hover:bg-slate-800/60"
                  }`}
                >
                  <span className="w-12 shrink-0 text-start" dir="ltr">
                    {row.star} ★
                  </span>
                  <div className="h-3 flex-1 overflow-hidden rounded-full bg-slate-200/80 dark:bg-slate-800">
                    <div
                      className={`h-full rounded-full transition-all ${barColor}`}
                      style={{ width: `${row.pct}%` }}
                    />
                  </div>
                  <span className="w-20 shrink-0 text-end text-slate-600 dark:text-slate-300" dir="ltr">
                    {row.pct}% ({row.count})
                  </span>
                </button>
              );
            })}
          </div>
        </div>
      </section>

      {/* Per-Provider Rating Breakdown Cards */}
      <section className="clay-card rounded-3xl p-5 sm:p-6">
        <div className="mb-4 flex items-center justify-between">
          <h3 className="text-base font-extrabold">
            {isAr ? "توزيع التقييم لكل مزود خدمة" : "Per-Provider Rating Breakdown"}
          </h3>
          {selectedProviderId !== "ALL" && (
            <button
              type="button"
              onClick={() => setSelectedProviderId("ALL")}
              className="text-xs font-bold text-[#0B8274] hover:underline"
            >
              {isAr ? "عرض جميع المزودين" : "Show all providers"}
            </button>
          )}
        </div>

        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-4">
          {providers.map((p) => {
            const pReviews = reviews.filter((r) => r.providerId === p.id);
            const count = pReviews.length;
            const avg =
              count > 0
                ? pReviews.reduce((s, r) => s + r.stars, 0) / count
                : p.ratingAvg;
            const isSelected = selectedProviderId === p.id;
            return (
              <button
                key={p.id}
                type="button"
                onClick={() => {
                  setSelectedProviderId(isSelected ? "ALL" : p.id);
                  setSelectedStar(null);
                }}
                className={`rounded-2xl border p-4 text-start transition ${
                  isSelected
                    ? "border-[#0A5C43] bg-emerald-50/60 shadow-sm dark:border-[#10B981] dark:bg-emerald-950/30"
                    : "border-slate-200/80 bg-white/75 hover:border-slate-300 dark:border-slate-700/60 dark:bg-slate-900/40"
                }`}
              >
                <div className="mb-3 flex items-start justify-between gap-2">
                  <div className="min-w-0">
                    <p className="truncate text-sm font-extrabold">
                      {isAr ? p.nameAr : p.nameEn}
                    </p>
                    <p className="mt-0.5 inline-flex items-center gap-1 text-[11px] text-slate-500">
                      <UserCheck className="h-3 w-3" />
                      {count} {isAr ? "مراجعة" : "reviews"}
                    </p>
                  </div>
                  <span
                    dir="ltr"
                    className="shrink-0 rounded-xl border border-[#E6D19F] bg-[#FCF5E5] px-2 py-0.5 text-xs font-extrabold text-[#8C6314] dark:border-[#B58320]/40 dark:bg-[#2E2610] dark:text-[#EAB308]"
                  >
                    ★ {avg.toFixed(1)}
                  </span>
                </div>
                <div className="space-y-1">
                  {[5, 4, 3, 2, 1].map((s) => {
                    const sc = pReviews.filter((r) => r.stars === s).length;
                    const sp = count > 0 ? Math.round((sc / count) * 100) : 0;
                    return (
                      <div
                        key={s}
                        className="flex items-center gap-2 text-[10px] font-bold text-slate-500"
                      >
                        <span className="w-5 shrink-0" dir="ltr">
                          {s}★
                        </span>
                        <div className="h-1.5 flex-1 overflow-hidden rounded-full bg-slate-200/80 dark:bg-slate-800">
                          <div
                            className={`h-full rounded-full ${
                              s >= 4
                                ? "bg-[#0A5C43] dark:bg-[#10B981]"
                                : s === 3
                                  ? "bg-[#D9A436]"
                                  : "bg-rose-500"
                            }`}
                            style={{ width: `${sp}%` }}
                          />
                        </div>
                        <span className="w-4 shrink-0 text-end">{sc}</span>
                      </div>
                    );
                  })}
                </div>
              </button>
            );
          })}
        </div>
      </section>

      {/* Verified Customer Reviews Feed */}
      <section className="clay-card rounded-3xl p-5 sm:p-6">
        <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2">
            <h3 className="text-base font-extrabold">
              {isAr ? "مراجعات العملاء الموثقة" : "Verified Customer Reviews"}
            </h3>
            <span className="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-bold text-slate-600 dark:bg-slate-800 dark:text-slate-300">
              {filteredReviews.length}
            </span>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            {selectedStar !== null && (
              <button
                type="button"
                onClick={() => setSelectedStar(null)}
                className="rounded-xl bg-[#FCF5E5] px-3 py-1.5 text-xs font-bold text-[#8C6314]"
              >
                {isAr ? `إزالة فلتر ${selectedStar} نجوم ×` : `Clear ${selectedStar}★ filter ×`}
              </button>
            )}
            <div className="relative min-w-[220px]">
              <Search className="pointer-events-none absolute start-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
              <input
                type="text"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder={
                  isAr ? "ابحث في التعليقات أو رقم الطلب..." : "Search comment or #order..."
                }
                className="w-full rounded-xl border border-slate-200 bg-white/80 py-1.5 pe-3 ps-9 text-xs outline-none focus:border-[#0A5C43] dark:border-slate-700 dark:bg-slate-900"
              />
            </div>
          </div>
        </div>

        <div className="space-y-3">
          {filteredReviews.map((rev) => (
            <article
              key={rev.id}
              className="rounded-2xl border border-slate-200/80 bg-white/75 p-4 dark:border-slate-700/60 dark:bg-slate-900/50"
            >
              <div className="flex flex-wrap items-start justify-between gap-2">
                <div className="space-y-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="text-sm font-extrabold">{rev.customerName}</span>
                    {rev.isVerifiedBooking && (
                      <span className="inline-flex items-center gap-1 rounded-full border border-emerald-200 bg-emerald-50 px-2 py-0.5 text-[10px] font-bold text-emerald-800 dark:border-emerald-900 dark:bg-emerald-950/60 dark:text-emerald-300">
                        <BadgeCheck className="h-3 w-3" />
                        {isAr ? "حجز موثق" : "Verified Booking"}
                      </span>
                    )}
                    <span className="text-xs font-semibold text-slate-500">
                      • {isAr ? rev.providerNameAr : rev.providerNameEn}
                    </span>
                  </div>
                  <p className="text-[11px] text-slate-400" dir="ltr">
                    #{rev.orderCode} • {isAr ? rev.serviceNameAr : rev.serviceNameEn} •{" "}
                    {new Date(rev.createdAt).toLocaleDateString()}
                  </p>
                </div>
                <div className="flex items-center gap-2">
                  <StarsRow rating={rev.stars} />
                  <span dir="ltr" className="text-xs font-extrabold">
                    {rev.stars}/5
                  </span>
                </div>
              </div>

              {rev.comment && (
                <p className="mt-2.5 text-sm leading-relaxed text-slate-700 dark:text-slate-200">
                  {rev.comment}
                </p>
              )}

              {rev.tags.length > 0 && (
                <div className="mt-2.5 flex flex-wrap gap-1.5">
                  {rev.tags.map((tag) => (
                    <span
                      key={tag}
                      className="rounded-full border border-slate-200 bg-slate-50 px-2.5 py-0.5 text-[11px] font-semibold text-slate-600 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-300"
                    >
                      {tag}
                    </span>
                  ))}
                </div>
              )}
            </article>
          ))}

          {filteredReviews.length === 0 && (
            <div className="rounded-2xl border border-dashed border-slate-300 bg-slate-50/70 p-10 text-center text-sm text-slate-500 dark:border-slate-700 dark:bg-slate-900/40">
              {isAr
                ? "لا توجد مراجعات مطابقة لمعايير التصفية الحالية."
                : "No verified reviews match the current filters."}
            </div>
          )}
        </div>
      </section>
    </div>
  );
}
