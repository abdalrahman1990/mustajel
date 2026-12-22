"use client";

import { useEffect, useState } from "react";
import {
  ClipboardList,
  Database,
  Globe,
  LayoutDashboard,
  Lock,
  LogOut,
  Moon,
  RefreshCw,
  Scale,
  Settings,
  ShieldCheck,
  Star,
  Sun,
  UserCheck,
  Users,
  Wallet,
  Wrench,
  Zap,
} from "lucide-react";
import { RBAC_PERMISSIONS, UI_COPY, type Lang } from "@/lib/i18n";
import type {
  AdminRbacRole,
  AdminSessionUser,
  AdminSnapshot,
  DocumentVerificationStatus,
  OrderStatus,
  PlatformSettings,
} from "@/lib/types";
import {
  AccountsSection,
  OverviewSection,
  ProvidersSection,
} from "./OverviewAndProviders";
import {
  DisputesSection,
  OrdersSection,
  ServicesSection,
  SettingsAndAuditSection,
} from "./OperationsAndSettings";
import { VerificationWorkflowSection } from "./VerificationWorkflowSection";
import { ProviderReviewsSection } from "./ProviderReviewsSection";
import { EscrowSettlementsSection } from "./EscrowSettlementsSection";

type AdminTab =
  | "overview"
  | "verification"
  | "providers"
  | "reviews"
  | "escrow"
  | "accounts"
  | "services"
  | "orders"
  | "disputes"
  | "settings";

export default function AdminDashboardClient({
  initialUser,
  initialSnapshot,
}: {
  initialUser: AdminSessionUser | null;
  initialSnapshot: AdminSnapshot | null;
}) {
  const [lang, setLang] = useState<Lang>("ar");
  const [dark, setDark] = useState(false);
  const [user, setUser] = useState<AdminSessionUser | null>(initialUser);
  const [snapshot, setSnapshot] = useState<AdminSnapshot | null>(initialSnapshot);
  const [activeTab, setActiveTab] = useState<AdminTab>("overview");
  const [busyKey, setBusyKey] = useState<string | null>(null);
  const [toast, setToast] = useState<string | null>(null);

  // Login Form State
  const [selectedRole, setSelectedRole] = useState<AdminRbacRole>("SUPER_ADMIN");
  const [passcode, setPasscode] = useState("mostajel2026");
  const [loginError, setLoginError] = useState("");
  const [loggingIn, setLoggingIn] = useState(false);

  const copy = UI_COPY[lang];
  const isAr = lang === "ar";

  useEffect(() => {
    document.documentElement.lang = lang;
    document.documentElement.dir = lang === "ar" ? "rtl" : "ltr";
  }, [lang]);

  useEffect(() => {
    document.documentElement.classList.toggle("dark", dark);
  }, [dark]);

  function showToast(msg: string) {
    setToast(msg);
    setTimeout(() => setToast(null), 3200);
  }

  async function refreshSnapshot() {
    setBusyKey("refresh");
    try {
      const res = await fetch("/api/admin/snapshot", { cache: "no-store" });
      if (res.status === 401) {
        setUser(null);
        setSnapshot(null);
        return;
      }
      const data = await res.json();
      if (data.snapshot) setSnapshot(data.snapshot);
      if (data.user) setUser(data.user);
    } finally {
      setBusyKey(null);
    }
  }

  async function handleLogin(e: React.FormEvent) {
    e.preventDefault();
    setLoggingIn(true);
    setLoginError("");
    try {
      const res = await fetch("/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ role: selectedRole, passcode }),
      });
      const data = await res.json();
      if (!res.ok) {
        setLoginError(data.error || "Authentication failed");
        return;
      }
      setUser(data.user);
      await refreshSnapshot();
    } finally {
      setLoggingIn(false);
    }
  }

  async function handleLogout() {
    await fetch("/api/auth/logout", { method: "POST" });
    setUser(null);
    setSnapshot(null);
  }

  async function handleProviderDecision(
    providerId: string,
    decision: "APPROVE" | "REJECT" | "NEEDS_INFO" | "SUSPEND",
    notes: string,
  ) {
    setBusyKey(providerId);
    try {
      const res = await fetch(`/api/admin/providers/${providerId}/decision`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ decision, notes }),
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || "Failed");
        return;
      }
      await refreshSnapshot();
      showToast(isAr ? "تم تحديث حالة المزود بنجاح" : "Provider status updated");
    } finally {
      setBusyKey(null);
    }
  }

  async function handleReviewDocument(
    providerId: string,
    documentId: string,
    verificationStatus: DocumentVerificationStatus,
    rejectionNote: string,
  ) {
    setBusyKey(`doc_${documentId}`);
    try {
      const res = await fetch(
        `/api/admin/providers/${providerId}/documents/${documentId}/review`,
        {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ verificationStatus, rejectionNote }),
        },
      );
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || "Document review failed");
        return;
      }
      await refreshSnapshot();
      showToast(
        isAr
          ? "تم تحديث حالة التحقق من المستند"
          : "Document verification status updated",
      );
    } finally {
      setBusyKey(null);
    }
  }

  async function handleVerifyAllDocs(providerId: string) {
    setBusyKey(`bulk_${providerId}`);
    try {
      const res = await fetch(
        `/api/admin/providers/${providerId}/documents/verify-all`,
        { method: "POST" },
      );
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || "Bulk verification failed");
        return;
      }
      await refreshSnapshot();
      showToast(
        isAr
          ? `تم اعتماد ${data.verifiedCount ?? 0} مستندات بنجاح`
          : `Verified ${data.verifiedCount ?? 0} document(s)`,
      );
    } finally {
      setBusyKey(null);
    }
  }

  async function handleSettleEscrow(
    orderCode: string,
    action: "RELEASE" | "REFUND",
  ) {
    setBusyKey(`escrow_${orderCode}`);
    try {
      const res = await fetch(`/api/admin/escrow/${encodeURIComponent(orderCode)}`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ action }),
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || "Escrow action failed");
        return;
      }
      await refreshSnapshot();
      showToast(
        action === "RELEASE"
          ? isAr
            ? `تم الإفراج عن ضمان الطلب #${orderCode}`
            : `Released escrow hold #${orderCode}`
          : isAr
            ? `تم استرداد ضمان الطلب #${orderCode}`
            : `Refunded escrow hold #${orderCode}`,
      );
    } finally {
      setBusyKey(null);
    }
  }

  async function handleToggleAccountAuth(
    userId: string,
    patch: { canBookOrders?: boolean; canAcceptJobs?: boolean; isActive?: boolean },
  ) {
    setBusyKey(userId);
    try {
      const res = await fetch(`/api/admin/accounts/${userId}/authorization`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(patch),
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || "Action forbidden");
        return;
      }
      await refreshSnapshot();
      showToast(isAr ? "تم تحديث صلاحيات الحساب" : "Account authorization updated");
    } finally {
      setBusyKey(null);
    }
  }

  async function handleToggleService(
    slug: string,
    isActive: boolean,
    baseInspectionFee: number,
    commissionPct: number,
  ) {
    setBusyKey(slug);
    try {
      const res = await fetch(`/api/admin/services/${slug}`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ isActive, baseInspectionFee, commissionPct }),
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || "Forbidden");
        return;
      }
      await refreshSnapshot();
      showToast(isAr ? "تم تحديث الخدمة" : "Service updated");
    } finally {
      setBusyKey(null);
    }
  }

  async function handleCreateService(payload: {
    slug: string;
    nameAr: string;
    nameEn: string;
    baseInspectionFee: number;
    perKmRate: number;
    commissionPct: number;
    defaultEtaMins: number;
    isActive: boolean;
  }) {
    setBusyKey("create_svc");
    try {
      const res = await fetch("/api/admin/services", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || "Forbidden");
        return;
      }
      await refreshSnapshot();
      showToast(isAr ? "تمت إضافة الخدمة الجديدة" : "Service added to catalog");
    } finally {
      setBusyKey(null);
    }
  }

  async function handleUpdateOrderStatus(code: string, status: OrderStatus) {
    setBusyKey(code);
    try {
      const res = await fetch(`/api/admin/orders/${code}`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ status }),
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || "Forbidden");
        return;
      }
      await refreshSnapshot();
      showToast(isAr ? "تم تحديث حالة الطلب" : "Order status updated");
    } finally {
      setBusyKey(null);
    }
  }

  async function handleResolveDispute(id: string, refundAmountSar: number, resolutionNote: string) {
    setBusyKey(id);
    try {
      const res = await fetch(`/api/admin/disputes/${id}/resolve`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ refundAmountSar, resolutionNote }),
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || "Forbidden");
        return;
      }
      await refreshSnapshot();
      showToast(isAr ? "تم إغلاق النزاع بنجاح" : "Dispute resolved");
    } finally {
      setBusyKey(null);
    }
  }

  async function handleSaveSettings(next: PlatformSettings) {
    setBusyKey("settings");
    try {
      const res = await fetch("/api/admin/settings", {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(next),
      });
      const data = await res.json();
      if (!res.ok) {
        showToast(data.error || "Forbidden");
        return;
      }
      await refreshSnapshot();
      showToast(isAr ? "تم حفظ إعدادات المنصة" : "Platform settings saved");
    } finally {
      setBusyKey(null);
    }
  }

  if (!user || !snapshot) {
    return (
      <div className="flex min-h-screen flex-col items-center justify-center p-4">
        <div className="clay-card w-full max-w-md rounded-3xl p-7">
          <div className="mb-6 flex items-center justify-between">
            <div className="flex items-center gap-3">
              <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-gradient-to-br from-[#0B6E4F] to-[#0D9488] text-white shadow-lg">
                <Zap className="h-6 w-6" />
              </div>
              <div>
                <h1 className="text-xl font-extrabold">{copy.loginTitle}</h1>
                <p className="text-xs text-slate-500">{copy.brandSub}</p>
              </div>
            </div>
            <button
              type="button"
              onClick={() => setLang(lang === "ar" ? "en" : "ar")}
              className="rounded-xl bg-[#E0F7F4] px-3 py-1.5 text-xs font-bold text-[#0D9488]"
            >
              {lang === "ar" ? "EN" : "عربي"}
            </button>
          </div>

          <p className="mb-5 text-sm text-slate-500 dark:text-slate-400">{copy.loginSubtitle}</p>

          <form onSubmit={handleLogin} className="space-y-4">
            <div className="space-y-2">
              {(Object.keys(RBAC_PERMISSIONS) as AdminRbacRole[]).map((role) => {
                const active = selectedRole === role;
                return (
                  <button
                    key={role}
                    type="button"
                    onClick={() => setSelectedRole(role)}
                    className={`flex w-full items-center justify-between rounded-2xl border px-4 py-3 text-start text-xs font-bold transition ${
                      active
                        ? "border-[#0D9488] bg-[#E0F7F4] text-[#0F766E] dark:bg-[#103538] dark:text-[#2DD4BF]"
                        : "border-slate-200 bg-white/70 text-slate-700 dark:border-slate-700 dark:bg-slate-900/50 dark:text-slate-300"
                    }`}
                  >
                    <span>{isAr ? RBAC_PERMISSIONS[role].labelAr : RBAC_PERMISSIONS[role].labelEn}</span>
                    <ShieldCheck className="h-4 w-4 shrink-0" />
                  </button>
                );
              })}
            </div>

            <div>
              <label className="mb-1.5 flex items-center gap-1.5 text-xs font-bold">
                <Lock className="h-3.5 w-3.5 text-[#0D9488]" />
                {copy.passcodeLabel}
              </label>
              <input
                type="password"
                value={passcode}
                onChange={(e) => setPasscode(e.target.value)}
                className="w-full rounded-2xl border border-slate-200 bg-white px-4 py-2.5 text-sm outline-none focus:border-[#0D9488] dark:border-slate-700 dark:bg-slate-900"
              />
              <p className="mt-1 text-[11px] text-slate-400">{copy.passcodeHint}</p>
            </div>

            {loginError && (
              <div className="rounded-xl bg-[#FEE2E2] px-3 py-2 text-xs font-bold text-[#DC2626]">
                {loginError}
              </div>
            )}

            <button
              type="submit"
              disabled={loggingIn}
              className="w-full rounded-2xl bg-gradient-to-r from-[#0B6E4F] to-[#0D9488] py-3 text-sm font-extrabold text-white shadow-lg transition hover:opacity-95 disabled:opacity-50"
            >
              {copy.signInBtn}
            </button>
          </form>

          <p className="mt-6 text-center text-[11px] text-slate-400">{copy.copyright}</p>
        </div>
      </div>
    );
  }

  const pendingDocsCount = snapshot.providers.reduce(
    (sum, p) =>
      sum +
      (p.documents ?? []).filter((d) => d.verificationStatus === "PENDING").length,
    0,
  );

  const reviewsList = snapshot.reviews ?? [];
  const escrowHoldsList = snapshot.escrowHolds ?? [];
  const activeEscrowCount = escrowHoldsList.filter((h) => h.status === "HELD").length;
  const avgReviewBadge =
    reviewsList.length > 0
      ? (
          reviewsList.reduce((sum, r) => sum + r.stars, 0) / reviewsList.length
        ).toFixed(1)
      : undefined;

  const navItems: Array<{
    id: AdminTab;
    label: string;
    icon: typeof LayoutDashboard;
    badge?: number | string;
  }> = [
    { id: "overview", label: copy.navOverview, icon: LayoutDashboard },
    {
      id: "verification",
      label: copy.navVerification,
      icon: ShieldCheck,
      badge: pendingDocsCount > 0 ? pendingDocsCount : undefined,
    },
    { id: "providers", label: copy.navProviders, icon: UserCheck },
    {
      id: "reviews",
      label: copy.navReviews,
      icon: Star,
      badge: avgReviewBadge ? `★ ${avgReviewBadge}` : undefined,
    },
    {
      id: "escrow",
      label: copy.navEscrow,
      icon: Wallet,
      badge: activeEscrowCount > 0 ? activeEscrowCount : undefined,
    },
    { id: "accounts", label: copy.navAccounts, icon: Users },
    { id: "services", label: copy.navServices, icon: Wrench },
    { id: "orders", label: copy.navOrders, icon: ClipboardList },
    { id: "disputes", label: copy.navDisputes, icon: Scale },
    { id: "settings", label: copy.navSettings, icon: Settings },
  ];

  return (
    <div className="flex min-h-screen flex-col lg:flex-row">
      {/* Sidebar */}
      <aside className="clay-card m-3 flex shrink-0 flex-col justify-between rounded-3xl p-4 lg:w-64">
        <div>
          <div className="mb-6 flex items-center gap-3 px-2 pt-1">
            <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-gradient-to-br from-[#0B6E4F] to-[#0D9488] text-white shadow-lg">
              <Zap className="h-5 w-5" />
            </div>
            <div>
              <p className="text-lg font-extrabold leading-tight">{copy.brandName}</p>
              <p className="text-[11px] font-semibold text-[#0D9488]">{user.rbacRole}</p>
            </div>
          </div>

          <nav className="flex flex-row gap-1.5 overflow-x-auto lg:flex-col">
            {navItems.map((item) => {
              const Icon = item.icon;
              const active = activeTab === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => setActiveTab(item.id)}
                  className={`flex shrink-0 items-center gap-2.5 rounded-2xl px-3.5 py-2.5 text-xs font-bold transition ${
                    active
                      ? "bg-gradient-to-r from-[#0B6E4F] to-[#0D9488] text-white shadow-md"
                      : "text-slate-600 hover:bg-slate-100 dark:text-slate-300 dark:hover:bg-slate-800/70"
                  }`}
                >
                  <Icon className="h-4 w-4 shrink-0" />
                  <span className="flex-1 text-start">{item.label}</span>
                  {item.badge !== undefined && (
                    <span className="rounded-full bg-[#EAB308] px-2 py-0.5 text-[10px] font-extrabold text-slate-950">
                      {item.badge}
                    </span>
                  )}
                </button>
              );
            })}
          </nav>
        </div>

        <div className="mt-6 hidden space-y-2 border-t border-slate-200/70 pt-4 text-[11px] text-slate-500 dark:border-slate-700/60 lg:block">
          <div className="flex items-center gap-1.5 font-semibold">
            <Database className="h-3.5 w-3.5 text-[#0D9488]" />
            <span>
              {snapshot.storageMode === "MYSQL_LIVE" ? copy.mysqlLive : copy.localEngine}
            </span>
          </div>
          <p className="text-[10px] leading-relaxed text-slate-400">{copy.copyright}</p>
        </div>
      </aside>

      {/* Main Content */}
      <main className="flex flex-1 flex-col p-3 lg:p-5">
        <header className="clay-card mb-5 flex flex-wrap items-center justify-between gap-3 rounded-3xl px-5 py-3.5">
          <div>
            <h1 className="text-base font-extrabold sm:text-lg">
              {navItems.find((n) => n.id === activeTab)?.label}
            </h1>
            <p className="text-xs text-slate-500 dark:text-slate-400">{copy.brandSub}</p>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            <span
              className={`inline-flex items-center gap-1.5 rounded-xl px-3 py-1.5 text-xs font-bold ${
                snapshot.storageMode === "MYSQL_LIVE"
                  ? "bg-[#E6F7F1] text-[#0B6E4F]"
                  : "bg-[#E6F3FC] text-[#0284C7] dark:bg-[#0E2C3E] dark:text-[#38BDF8]"
              }`}
            >
              <Database className="h-3.5 w-3.5" />
              {snapshot.storageMode === "MYSQL_LIVE" ? "MySQL 8.0 Live" : `Schema: ${snapshot.mysqlDatabase}`}
            </span>

            <button
              type="button"
              onClick={refreshSnapshot}
              className="rounded-xl bg-slate-100 p-2 text-slate-600 hover:bg-slate-200 dark:bg-slate-800 dark:text-slate-300"
              title="Refresh"
            >
              <RefreshCw className={`h-4 w-4 ${busyKey === "refresh" ? "animate-spin" : ""}`} />
            </button>

            <button
              type="button"
              onClick={() => setDark((d) => !d)}
              className="rounded-xl bg-slate-100 p-2 text-slate-600 hover:bg-slate-200 dark:bg-slate-800 dark:text-slate-300"
              title="Toggle Theme"
            >
              {dark ? <Sun className="h-4 w-4" /> : <Moon className="h-4 w-4" />}
            </button>

            <button
              type="button"
              onClick={() => setLang(lang === "ar" ? "en" : "ar")}
              className="inline-flex items-center gap-1 rounded-xl bg-[#E0F7F4] px-3 py-1.5 text-xs font-bold text-[#0D9488] dark:bg-[#103538] dark:text-[#2DD4BF]"
            >
              <Globe className="h-3.5 w-3.5" />
              {lang === "ar" ? "EN" : "AR"}
            </button>

            <button
              type="button"
              onClick={handleLogout}
              className="inline-flex items-center gap-1 rounded-xl bg-[#FEE2E2] px-3 py-1.5 text-xs font-bold text-[#DC2626] dark:bg-[#3B151B] dark:text-[#F87171]"
            >
              <LogOut className="h-3.5 w-3.5" />
              {copy.signOutBtn}
            </button>
          </div>
        </header>

        {toast && (
          <div className="mb-4 rounded-2xl border border-[#0D9488]/30 bg-[#E0F7F4] px-4 py-2.5 text-xs font-bold text-[#0F766E] dark:bg-[#103538] dark:text-[#2DD4BF]">
            {toast}
          </div>
        )}

        <div className="flex-1">
          {activeTab === "overview" && (
            <OverviewSection
              snapshot={snapshot}
              lang={lang}
              onNavigate={(tab) => setActiveTab(tab)}
            />
          )}
          {activeTab === "verification" && (
            <VerificationWorkflowSection
              providers={snapshot.providers}
              lang={lang}
              busyKey={busyKey}
              onReviewDocument={handleReviewDocument}
              onVerifyAllDocs={handleVerifyAllDocs}
              onDecideProvider={handleProviderDecision}
            />
          )}
          {activeTab === "providers" && (
            <ProvidersSection
              providers={snapshot.providers}
              lang={lang}
              busyId={busyKey}
              onDecide={handleProviderDecision}
            />
          )}
          {activeTab === "reviews" && (
            <ProviderReviewsSection
              providers={snapshot.providers}
              reviews={reviewsList}
              lang={lang}
            />
          )}
          {activeTab === "escrow" && (
            <EscrowSettlementsSection
              escrowHolds={escrowHoldsList}
              lang={lang}
              busyKey={busyKey}
              onSettleEscrow={handleSettleEscrow}
            />
          )}
          {activeTab === "accounts" && (
            <AccountsSection
              accounts={snapshot.accounts}
              lang={lang}
              busyId={busyKey}
              onToggleAuth={handleToggleAccountAuth}
            />
          )}
          {activeTab === "services" && (
            <ServicesSection
              services={snapshot.services}
              lang={lang}
              busyKey={busyKey}
              onToggleService={handleToggleService}
              onCreateService={handleCreateService}
            />
          )}
          {activeTab === "orders" && (
            <OrdersSection
              orders={snapshot.orders}
              lang={lang}
              busyCode={busyKey}
              onUpdateStatus={handleUpdateOrderStatus}
            />
          )}
          {activeTab === "disputes" && (
            <DisputesSection
              disputes={snapshot.disputes}
              lang={lang}
              busyId={busyKey}
              onResolve={handleResolveDispute}
            />
          )}
          {activeTab === "settings" && (
            <SettingsAndAuditSection
              settings={snapshot.settings}
              auditLogs={snapshot.auditLogs}
              lang={lang}
              saving={busyKey === "settings"}
              onSaveSettings={handleSaveSettings}
            />
          )}
        </div>
      </main>
    </div>
  );
}
