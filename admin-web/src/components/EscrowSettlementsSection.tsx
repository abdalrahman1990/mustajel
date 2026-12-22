"use client";

import { useMemo } from "react";
import {
  CheckCircle2,
  CreditCard,
  Lock,
  RefreshCw,
  ShieldCheck,
  Wallet,
} from "lucide-react";
import type { Lang } from "@/lib/i18n";
import type { EscrowHoldRecord } from "@/lib/types";

export function EscrowSettlementsSection({
  escrowHolds,
  lang,
  busyKey,
  onSettleEscrow,
}: {
  escrowHolds: EscrowHoldRecord[];
  lang: Lang;
  busyKey: string | null;
  onSettleEscrow: (orderCode: string, action: "RELEASE" | "REFUND") => void;
}) {
  const isAr = lang === "ar";
  const sar = isAr ? "ر.س" : "SAR";

  const totals = useMemo(() => {
    let held = 0;
    let released = 0;
    let refunded = 0;
    let fees = 0;
    for (const h of escrowHolds) {
      if (h.status === "HELD") held += h.amountSar;
      if (h.status === "RELEASED") {
        released += h.providerNetSar;
        fees += h.platformFeeSar;
      }
      if (h.status === "REFUNDED") refunded += h.amountSar;
    }
    return { held, released, refunded, fees };
  }, [escrowHolds]);

  return (
    <div className="space-y-6">
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div className="clay-card rounded-3xl p-5">
          <div className="flex items-center gap-2 text-xs font-bold text-amber-700 dark:text-amber-400">
            <Lock className="h-4 w-4" />
            <span>{isAr ? "محجوز بالضمان الآن" : "Locked in Escrow"}</span>
          </div>
          <p className="mt-2 text-2xl font-extrabold" dir="ltr">
            {totals.held.toFixed(0)} {sar}
          </p>
        </div>
        <div className="clay-card rounded-3xl p-5">
          <div className="flex items-center gap-2 text-xs font-bold text-emerald-700 dark:text-emerald-400">
            <CheckCircle2 className="h-4 w-4" />
            <span>{isAr ? "صافي محوّل للمزودين" : "Released Net Payouts"}</span>
          </div>
          <p className="mt-2 text-2xl font-extrabold" dir="ltr">
            {totals.released.toFixed(0)} {sar}
          </p>
        </div>
        <div className="clay-card rounded-3xl p-5">
          <div className="flex items-center gap-2 text-xs font-bold text-sky-700 dark:text-sky-400">
            <RefreshCw className="h-4 w-4" />
            <span>{isAr ? "مسترد لمحافظ العملاء" : "Refunded to Wallets"}</span>
          </div>
          <p className="mt-2 text-2xl font-extrabold" dir="ltr">
            {totals.refunded.toFixed(0)} {sar}
          </p>
        </div>
        <div className="clay-card rounded-3xl p-5">
          <div className="flex items-center gap-2 text-xs font-bold text-[#0A5C43] dark:text-[#10B981]">
            <Wallet className="h-4 w-4" />
            <span>{isAr ? "عمولة المنصة المحصّلة" : "Settled Platform Fees"}</span>
          </div>
          <p className="mt-2 text-2xl font-extrabold" dir="ltr">
            {totals.fees.toFixed(1)} {sar}
          </p>
        </div>
      </div>

      <section className="clay-card rounded-3xl p-5 sm:p-6">
        <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="flex items-center gap-2 text-base font-extrabold sm:text-lg">
              <ShieldCheck className="h-5 w-5 text-[#0A5C43] dark:text-[#10B981]" />
              {isAr
                ? "تسويات محفظة الضمان الرقمية (مدى / Apple Pay)"
                : "SAR Escrow Wallet Settlements (Mada / Apple Pay)"}
            </h2>
            <p className="mt-0.5 text-xs text-slate-500 dark:text-slate-400">
              {isAr
                ? "راجع المبالغ المحجوزة وقم بالإفراج لمزود الخدمة أو الاسترداد الفوري للعميل"
                : "Audit held funds and release net payouts to providers or refund back to customer wallets"}
            </p>
          </div>
        </div>

        <div className="space-y-3">
          {escrowHolds.map((hold) => {
            const isBusy = busyKey === `escrow_${hold.orderCode}`;
            const statusClass =
              hold.status === "HELD"
                ? "bg-amber-100 text-amber-800 dark:bg-amber-950/60 dark:text-amber-300"
                : hold.status === "RELEASED"
                  ? "bg-emerald-100 text-emerald-800 dark:bg-emerald-950/60 dark:text-emerald-300"
                  : hold.status === "REFUNDED"
                    ? "bg-sky-100 text-sky-800 dark:bg-sky-950/60 dark:text-sky-300"
                    : "bg-rose-100 text-rose-800 dark:bg-rose-950/60 dark:text-rose-300";

            return (
              <div
                key={hold.id}
                className="flex flex-col gap-4 rounded-2xl border border-slate-200/80 bg-white/75 p-4 dark:border-slate-700/60 dark:bg-slate-900/50 md:flex-row md:items-center md:justify-between"
              >
                <div className="space-y-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="text-sm font-extrabold">
                      #{hold.orderCode} • {isAr ? hold.serviceNameAr : hold.serviceNameEn}
                    </span>
                    <span className={`rounded-full px-2.5 py-0.5 text-[10px] font-extrabold ${statusClass}`}>
                      {hold.status}
                    </span>
                    <span className="inline-flex items-center gap-1 rounded-full border border-slate-200 bg-slate-50 px-2 py-0.5 text-[10px] font-bold text-slate-700 dark:border-slate-700 dark:bg-slate-800 dark:text-slate-300">
                      <CreditCard className="h-3 w-3" />
                      {hold.paymentMethod}
                    </span>
                  </div>
                  <p className="text-xs text-slate-500">{hold.providerName}</p>
                  <p className="text-[11px] text-slate-400" dir="ltr">
                    Ref: {hold.gatewayRef} • Total: {hold.amountSar} {sar} • Fee: {hold.platformFeeSar} {sar} • Net: {hold.providerNetSar} {sar}
                  </p>
                </div>

                {hold.status === "HELD" && (
                  <div className="flex shrink-0 flex-wrap gap-2">
                    <button
                      type="button"
                      disabled={isBusy}
                      onClick={() => onSettleEscrow(hold.orderCode, "RELEASE")}
                      className="rounded-xl bg-[#0A5C43] px-3.5 py-2 text-xs font-extrabold text-white transition hover:opacity-95 disabled:opacity-50"
                    >
                      {isAr ? "إفراج للمزود" : "Release to Provider"}
                    </button>
                    <button
                      type="button"
                      disabled={isBusy}
                      onClick={() => onSettleEscrow(hold.orderCode, "REFUND")}
                      className="rounded-xl border border-sky-300 bg-sky-50 px-3.5 py-2 text-xs font-extrabold text-sky-800 transition hover:bg-sky-100 disabled:opacity-50 dark:border-sky-800 dark:bg-sky-950/50 dark:text-sky-300"
                    >
                      {isAr ? "استرداد للعميل" : "Refund Customer"}
                    </button>
                  </div>
                )}
              </div>
            );
          })}

          {escrowHolds.length === 0 && (
            <div className="rounded-2xl border border-dashed border-slate-300 bg-slate-50 p-10 text-center text-sm text-slate-500 dark:border-slate-700 dark:bg-slate-900/40">
              {isAr
                ? "لا توجد حجوزات ضمان مالي مسجلة حالياً."
                : "No SAR escrow holds recorded yet."}
            </div>
          )}
        </div>
      </section>
    </div>
  );
}
