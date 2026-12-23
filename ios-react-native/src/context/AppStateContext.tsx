import React, { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { useColorScheme } from 'react-native';
import AsyncStorage from '@react-native-async-storage/async-storage';
import * as SecureStore from 'expo-secure-store';
import { mostajelApi } from '../api/mostajelApi';
import { advanceUnitTick, LiveTrackedUnit, SaudiCityCode, seedSaudiFleet, TelemetrySource } from '../domain/liveSaudiFleet';
import { computeSlaLateCreditSar, OrderStatus, validateTransition } from '../domain/orderRules';
import { OtpRateLimiter } from '../domain/otpRateLimiter';
import { Lang } from '../i18n/translations';
import { DarkPalette, LightPalette, MostajelPalette } from '../theme/colors';
import {
  DEFAULT_SLA_CREDIT_PCT,
  INITIAL_CHAT,
  INITIAL_INCOMING_JOBS,
  INITIAL_LEDGER,
  INITIAL_NOTIFICATIONS,
  INITIAL_ORDERS,
  INITIAL_PROVIDER_PROFILE,
  VAT_PCT,
} from './seedData';
import {
  AppRole,
  ChatMessage,
  ClientProfile,
  IncomingJobOffer,
  NotificationItem,
  OrderRecord,
  ProviderProfile,
  QuoteLineItem,
  ThemeMode,
  WalletLedgerItem,
} from './types';

interface CreateOrderInput {
  serviceSlug: string;
  titleAr: string;
  titleEn: string;
  providerNameAr: string;
  providerNameEn: string;
  district: string;
  dropoffDistrict?: string;
  notes?: string;
  isScheduled?: boolean;
  scheduledSlot?: string;
  totalSar: number;
}

interface AppContextValue {
  lang: Lang;
  isRtl: boolean;
  toggleLang: () => void;
  themeMode: ThemeMode;
  setThemeMode: (mode: ThemeMode) => void;
  palette: MostajelPalette;
  hasSeenOnboarding: boolean;
  completeOnboarding: () => Promise<void>;
  role: AppRole;
  setRole: (role: AppRole) => void;
  isSignedIn: boolean;
  userPhone: string | null;
  clientProfile: ClientProfile;
  providerProfile: ProviderProfile;
  otpLimiter: OtpRateLimiter;
  completeSignIn: (phoneE164: string, token?: string) => Promise<void>;
  registerClientAccount: (profile: ClientProfile) => Promise<void>;
  registerProviderAccount: (params: {
    fullName: string;
    phone: string;
    cityHub: Exclude<SaudiCityCode, 'ALL'>;
    serviceSlug: string;
    plateOrLicense: string;
  }) => Promise<void>;
  toggleProviderOnline: () => void;
  signOut: () => Promise<void>;
  walletAvailableSar: number;
  walletEscrowSar: number;
  ledger: WalletLedgerItem[];
  topUpWallet: (amountSar: number, method: 'APPLE_PAY' | 'MADA', refSuffix?: string) => void;
  orders: OrderRecord[];
  incomingJobs: IncomingJobOffer[];
  acceptIncomingJob: (jobId: string) => OrderRecord | null;
  declineIncomingJob: (jobId: string) => void;
  createOrder: (params: CreateOrderInput) => OrderRecord;
  advanceOrderStatus: (orderCode: string, target: OrderStatus) => { ok: boolean; error?: string };
  submitOrderQuote: (orderCode: string, items: QuoteLineItem[]) => void;
  approveOrderPrice: (orderCode: string) => void;
  rejectOrderPrice: (orderCode: string) => void;
  attachTowingPhoto: (orderCode: string, kind: 'BEFORE' | 'AFTER') => void;
  rateOrder: (orderCode: string, stars: number, reviewText: string) => void;
  openDispute: (orderCode: string, reason: string) => void;
  chatMessages: ChatMessage[];
  sendChatMessage: (orderCode: string, text: string) => void;
  notifications: NotificationItem[];
  unreadNotificationsCount: number;
  markAllNotificationsRead: () => void;
  fleet: LiveTrackedUnit[];
  telemetrySource: TelemetrySource;
  customerCoords: { lat: number; lng: number };
}

const KEY_LANG = '@mostajel_lang';
const KEY_THEME = '@mostajel_theme';
const KEY_ONBOARDING = '@mostajel_onboarding_done';
const SECURE_PHONE = 'mostajel_user_phone';
const SECURE_TOKEN = 'mostajel_auth_token';

const AppStateContext = createContext<AppContextValue | null>(null);

const nowTime = () => {
  const d = new Date();
  return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
};

export const AppStateProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const systemScheme = useColorScheme();
  const [lang, setLang] = useState<Lang>('ar');
  const [themeMode, setThemeModeState] = useState<ThemeMode>('SYSTEM');
  const [hasSeenOnboarding, setHasSeenOnboarding] = useState(true);
  const [role, setRole] = useState<AppRole>('CUSTOMER');
  const [userPhone, setUserPhone] = useState<string | null>(null);
  const [authToken, setAuthToken] = useState<string | null>(null);
  const [clientProfile, setClientProfile] = useState<ClientProfile>({
    fullName: 'خالد العتيبي',
    phone: '+966551234567',
    city: 'الرياض',
    district: 'حي العليا',
  });
  const [providerProfile, setProviderProfile] = useState<ProviderProfile>(INITIAL_PROVIDER_PROFILE);
  const [walletAvailableSar, setWalletAvailableSar] = useState(480);
  const [walletEscrowSar, setWalletEscrowSar] = useState(175);
  const [orders, setOrders] = useState<OrderRecord[]>(INITIAL_ORDERS);
  const [incomingJobs, setIncomingJobs] = useState<IncomingJobOffer[]>(INITIAL_INCOMING_JOBS);
  const [ledger, setLedger] = useState<WalletLedgerItem[]>(INITIAL_LEDGER);
  const [chatMessages, setChatMessages] = useState<ChatMessage[]>(INITIAL_CHAT);
  const [notifications, setNotifications] = useState<NotificationItem[]>(INITIAL_NOTIFICATIONS);
  const [fleet, setFleet] = useState<LiveTrackedUnit[]>(() => seedSaudiFleet('MST-9042'));
  const [telemetrySource, setTelemetrySource] = useState<TelemetrySource>('SIMULATION_MODE');
  const [customerCoords] = useState({ lat: 24.7136, lng: 46.6753 });
  const otpLimiterRef = useRef(new OtpRateLimiter());

  useEffect(() => {
    void (async () => {
      const [savedLang, savedTheme, savedOb, savedPhone, savedToken] = await Promise.all([
        AsyncStorage.getItem(KEY_LANG),
        AsyncStorage.getItem(KEY_THEME),
        AsyncStorage.getItem(KEY_ONBOARDING),
        SecureStore.getItemAsync(SECURE_PHONE),
        SecureStore.getItemAsync(SECURE_TOKEN),
      ]);
      if (savedLang === 'ar' || savedLang === 'en') setLang(savedLang);
      if (savedTheme === 'SYSTEM' || savedTheme === 'LIGHT' || savedTheme === 'DARK') setThemeModeState(savedTheme);
      setHasSeenOnboarding(savedOb === 'true');
      if (savedPhone) setUserPhone(savedPhone);
      if (savedToken) setAuthToken(savedToken);
    })();
  }, []);

  useEffect(() => {
    let active = true;
    const tick = async () => {
      const liveUnits = await mostajelApi.fetchActiveFleet('ALL');
      if (!active) return;
      if (liveUnits && liveUnits.length > 0) {
        setTelemetrySource('LIVE_BACKEND');
        setFleet(liveUnits);
      } else {
        setTelemetrySource('SIMULATION_MODE');
        setFleet((prev) => prev.map((u) => advanceUnitTick(u, 0.055, customerCoords.lat, customerCoords.lng)));
      }
    };
    const timer = setInterval(() => void tick(), 3000);
    return () => {
      active = false;
      clearInterval(timer);
    };
  }, [customerCoords.lat, customerCoords.lng]);

  const pushNotif = useCallback((item: Omit<NotificationItem, 'id' | 'timeLabel' | 'read'>) => {
    setNotifications((prev) => [
      { ...item, id: `n-${Date.now()}-${Math.random()}`, timeLabel: nowTime(), read: false },
      ...prev,
    ]);
  }, []);

  const toggleLang = useCallback(() => {
    setLang((prev) => {
      const next: Lang = prev === 'ar' ? 'en' : 'ar';
      void AsyncStorage.setItem(KEY_LANG, next);
      return next;
    });
  }, []);

  const setThemeMode = useCallback((mode: ThemeMode) => {
    setThemeModeState(mode);
    void AsyncStorage.setItem(KEY_THEME, mode);
  }, []);

  const completeOnboarding = useCallback(async () => {
    setHasSeenOnboarding(true);
    await AsyncStorage.setItem(KEY_ONBOARDING, 'true');
  }, []);

  const completeSignIn = useCallback(async (phoneE164: string, token?: string) => {
    setUserPhone(phoneE164);
    await SecureStore.setItemAsync(SECURE_PHONE, phoneE164);
    if (token) {
      setAuthToken(token);
      await SecureStore.setItemAsync(SECURE_TOKEN, token);
    }
  }, []);

  const registerClientAccount = useCallback(async (profile: ClientProfile) => {
    setClientProfile(profile);
    setRole('CUSTOMER');
    const res = await mostajelApi.registerClient(profile);
    await completeSignIn(profile.phone, res?.token);
  }, [completeSignIn]);

  const registerProviderAccount = useCallback(
    async (params: {
      fullName: string;
      phone: string;
      cityHub: Exclude<SaudiCityCode, 'ALL'>;
      serviceSlug: string;
      plateOrLicense: string;
    }) => {
      setProviderProfile((prev) => ({
        ...prev,
        ...params,
        approvalStatus: 'PENDING',
        isOnline: false,
      }));
      setRole('PROVIDER');
      const res = await mostajelApi.registerProvider({
        fullName: params.fullName,
        phone: params.phone,
        city: params.cityHub,
        serviceSlug: params.serviceSlug,
        licenseOrPlate: params.plateOrLicense,
      });
      await completeSignIn(params.phone, res?.token);
      pushNotif({
        category: 'PROVIDER',
        titleAr: 'تم إرسال طلب توثيق المزود',
        titleEn: 'Provider Verification Submitted',
        bodyAr: 'حسابك الآن قيد المراجعة وسيتم إشعارك فور الاعتماد.',
        bodyEn: 'Your provider profile is pending admin review.',
      });
    },
    [completeSignIn, pushNotif],
  );

  const toggleProviderOnline = useCallback(() => {
    setProviderProfile((prev) => ({ ...prev, isOnline: !prev.isOnline }));
  }, []);

  const signOut = useCallback(async () => {
    setUserPhone(null);
    setAuthToken(null);
    await SecureStore.deleteItemAsync(SECURE_PHONE);
    await SecureStore.deleteItemAsync(SECURE_TOKEN);
  }, []);

  const topUpWallet = useCallback((amountSar: number, method: 'APPLE_PAY' | 'MADA', refSuffix?: string) => {
    if (amountSar <= 0) return;
    setWalletAvailableSar((prev) => Math.round((prev + amountSar) * 100) / 100);
    setLedger((prev) => [
      {
        id: `ld-${Date.now()}`,
        titleAr: method === 'APPLE_PAY' ? 'شحن رصيد عبر Apple Pay' : `شحن ببطاقة مدى ${refSuffix ?? ''}`.trim(),
        titleEn: method === 'APPLE_PAY' ? 'Top-Up via Apple Pay' : `Top-Up via Mada ${refSuffix ?? ''}`.trim(),
        amountSar,
        kind: 'TOP_UP',
        method,
        createdAtIso: new Date().toISOString(),
      },
      ...prev,
    ]);
    void mostajelApi.authorizeGatewayPayment(amountSar, method, refSuffix ?? 'sandbox_tok', authToken);
  }, [authToken]);

  const createOrder = useCallback((params: CreateOrderInput): OrderRecord => {
    const code = `MST-${Math.floor(1000 + Math.random() * 8999)}`;
    const subtotal = Math.round(params.totalSar / (1 + VAT_PCT / 100));
    const vat = Math.max(0, params.totalSar - subtotal);
    const hold = Math.min(walletAvailableSar, params.totalSar);
    const record: OrderRecord = {
      orderCode: code,
      serviceSlug: params.serviceSlug,
      titleAr: params.titleAr,
      titleEn: params.titleEn,
      providerNameAr: params.providerNameAr,
      providerNameEn: params.providerNameEn,
      district: params.district,
      dropoffDistrict: params.dropoffDistrict,
      notes: params.notes,
      isScheduled: Boolean(params.isScheduled),
      scheduledSlot: params.scheduledSlot,
      status: 'AWAITING_PRICE_APPROVAL',
      subtotalSar: subtotal,
      vatSar: vat,
      totalSar: params.totalSar,
      escrowHeldSar: hold,
      escrowStatus: hold > 0 ? 'HELD' : 'RELEASED',
      quoteItems: [{ id: 'base', titleAr: params.titleAr, titleEn: params.titleEn, amountSar: subtotal }],
      priceApproved: false,
      beforePhotosCount: 0,
      afterPhotosCount: 0,
      createdAtIso: new Date().toISOString(),
    };
    setOrders((prev) => [record, ...prev]);
    if (hold > 0) {
      setWalletAvailableSar((prev) => Math.round((prev - hold) * 100) / 100);
      setWalletEscrowSar((prev) => Math.round((prev + hold) * 100) / 100);
      setLedger((prev) => [
        {
          id: `ld-${Date.now()}`,
          titleAr: `حجز ضمان للطلب ${code}`,
          titleEn: `Escrow Hold for ${code}`,
          amountSar: -hold,
          kind: 'ESCROW_HOLD',
          method: 'ESCROW',
          createdAtIso: new Date().toISOString(),
        },
        ...prev,
      ]);
      void mostajelApi.createEscrowHold(code, hold, authToken);
    }
    pushNotif({
      category: 'ORDER',
      titleAr: `تم إنشاء الطلب ${code}`,
      titleEn: `Order ${code} Created`,
      bodyAr: `تم حجز ${hold} ر.س في محفظة الضمان لحين اعتماد التسعيرة.`,
      bodyEn: `${hold} SAR held in escrow pending quote approval.`,
      orderCode: code,
    });
    return record;
  }, [authToken, pushNotif, walletAvailableSar]);

  const acceptIncomingJob = useCallback((jobId: string): OrderRecord | null => {
    const job = incomingJobs.find((j) => j.id === jobId);
    if (!job) return null;
    setIncomingJobs((prev) => prev.filter((j) => j.id !== jobId));
    const code = `MST-${Math.floor(1000 + Math.random() * 8999)}`;
    const subtotal = Math.round(job.estimatedSar / (1 + VAT_PCT / 100));
    const record: OrderRecord = {
      orderCode: code,
      serviceSlug: job.serviceSlug,
      titleAr: job.titleAr,
      titleEn: job.titleEn,
      providerNameAr: providerProfile.fullName,
      providerNameEn: providerProfile.fullName,
      district: job.district,
      isScheduled: false,
      status: 'ACCEPTED',
      subtotalSar: subtotal,
      vatSar: job.estimatedSar - subtotal,
      totalSar: job.estimatedSar,
      escrowHeldSar: job.estimatedSar,
      escrowStatus: 'HELD',
      quoteItems: [{ id: 'base', titleAr: 'رسوم الخدمة المقدّرة', titleEn: 'Estimated Service Fee', amountSar: subtotal }],
      priceApproved: false,
      beforePhotosCount: 0,
      afterPhotosCount: 0,
      createdAtIso: new Date().toISOString(),
    };
    setOrders((prev) => [record, ...prev]);
    return record;
  }, [incomingJobs, providerProfile.fullName]);

  const declineIncomingJob = useCallback((jobId: string) => {
    setIncomingJobs((prev) => prev.filter((j) => j.id !== jobId));
  }, []);

  const submitOrderQuote = useCallback((orderCode: string, items: QuoteLineItem[]) => {
    const subtotal = items.reduce((acc, i) => acc + Math.max(0, i.amountSar), 0);
    const vat = Math.round((subtotal * VAT_PCT) / 100);
    const total = subtotal + vat;
    setOrders((prev) =>
      prev.map((o) =>
        o.orderCode === orderCode
          ? { ...o, quoteItems: items, subtotalSar: subtotal, vatSar: vat, totalSar: total, status: 'AWAITING_PRICE_APPROVAL', priceApproved: false }
          : o,
      ),
    );
    pushNotif({
      category: 'ORDER',
      titleAr: `تسعيرة محدثة للطلب ${orderCode}`,
      titleEn: `Updated Quote for ${orderCode}`,
      bodyAr: `الإجمالي الجديد ${total} ر.س شامل ضريبة 15٪.`,
      bodyEn: `New total ${total} SAR incl. 15% VAT.`,
      orderCode,
    });
  }, [pushNotif]);

  const approveOrderPrice = useCallback((orderCode: string) => {
    setOrders((prev) => prev.map((o) => (o.orderCode === orderCode ? { ...o, priceApproved: true } : o)));
  }, []);

  const rejectOrderPrice = useCallback((orderCode: string) => {
    setOrders((prev) => prev.map((o) => (o.orderCode === orderCode ? { ...o, status: 'INSPECTING', priceApproved: false } : o)));
  }, []);

  const attachTowingPhoto = useCallback((orderCode: string, kind: 'BEFORE' | 'AFTER') => {
    setOrders((prev) =>
      prev.map((o) =>
        o.orderCode === orderCode
          ? {
              ...o,
              beforePhotosCount: kind === 'BEFORE' ? o.beforePhotosCount + 1 : o.beforePhotosCount,
              afterPhotosCount: kind === 'AFTER' ? o.afterPhotosCount + 1 : o.afterPhotosCount,
            }
          : o,
      ),
    );
  }, []);

  const advanceOrderStatus = useCallback((orderCode: string, target: OrderStatus) => {
    const order = orders.find((o) => o.orderCode === orderCode);
    if (!order) return { ok: false, error: 'Order not found' };
    const check = validateTransition({
      currentStatus: order.status,
      targetStatus: target,
      serviceSlug: order.serviceSlug,
      priceApproved: order.priceApproved,
      beforePhotosCount: order.beforePhotosCount,
      afterPhotosCount: order.afterPhotosCount,
    });
    if (!check.allowed) {
      return { ok: false, error: lang === 'ar' ? check.reasonAr : check.reasonEn };
    }
    setOrders((prev) =>
      prev.map((o) =>
        o.orderCode === orderCode
          ? { ...o, status: target, escrowStatus: target === 'COMPLETED' ? 'RELEASED' : o.escrowStatus }
          : o,
      ),
    );
    if (target === 'COMPLETED' && order.escrowHeldSar > 0) {
      setWalletEscrowSar((prev) => Math.max(0, Math.round((prev - order.escrowHeldSar) * 100) / 100));
      setProviderProfile((prev) => ({
        ...prev,
        todayEarningsSar: prev.todayEarningsSar + order.escrowHeldSar,
        weekEarningsSar: prev.weekEarningsSar + order.escrowHeldSar,
        completedJobsCount: prev.completedJobsCount + 1,
      }));
      setLedger((prev) => [
        {
          id: `ld-${Date.now()}`,
          titleAr: `تحرير ضمان الطلب ${orderCode}`,
          titleEn: `Escrow Released for ${orderCode}`,
          amountSar: -order.escrowHeldSar,
          kind: 'ESCROW_RELEASE',
          method: 'ESCROW',
          createdAtIso: new Date().toISOString(),
        },
        ...prev,
      ]);
      void mostajelApi.releaseEscrow(orderCode, authToken);
    }
    return { ok: true };
  }, [authToken, lang, orders]);

  const rateOrder = useCallback((orderCode: string, stars: number, reviewText: string) => {
    setOrders((prev) => prev.map((o) => (o.orderCode === orderCode ? { ...o, rating: stars, reviewText } : o)));
    void mostajelApi.submitOrderRating(orderCode, stars, reviewText, authToken);
  }, [authToken]);

  const openDispute = useCallback((orderCode: string, reason: string) => {
    const order = orders.find((o) => o.orderCode === orderCode);
    if (!order) return;
    const credit = computeSlaLateCreditSar(order.totalSar, DEFAULT_SLA_CREDIT_PCT);
    setOrders((prev) =>
      prev.map((o) =>
        o.orderCode === orderCode
          ? { ...o, status: 'DISPUTED', escrowStatus: 'FROZEN', disputeReason: reason, slaCreditSar: credit }
          : o,
      ),
    );
    setWalletAvailableSar((prev) => Math.round((prev + credit) * 100) / 100);
    setLedger((prev) => [
      {
        id: `ld-${Date.now()}`,
        titleAr: `تعويض SLA فوري للطلب ${orderCode}`,
        titleEn: `Instant SLA Credit for ${orderCode}`,
        amountSar: credit,
        kind: 'SLA_CREDIT',
        method: 'ESCROW',
        createdAtIso: new Date().toISOString(),
      },
      ...prev,
    ]);
    pushNotif({
      category: 'SLA',
      titleAr: `تم تجميد الضمان وتفعيل تعويض ${credit} ر.س`,
      titleEn: `Escrow Frozen & ${credit} SAR Credit Issued`,
      bodyAr: `سبب البلاغ: ${reason}`,
      bodyEn: `Reason: ${reason}`,
      orderCode,
    });
  }, [orders, pushNotif]);

  const sendChatMessage = useCallback((orderCode: string, text: string) => {
    const trimmed = text.trim();
    if (!trimmed) return;
    setChatMessages((prev) => [
      ...prev,
      {
        id: `c-${Date.now()}`,
        orderCode,
        fromRole: role,
        senderName: role === 'CUSTOMER' ? clientProfile.fullName : providerProfile.fullName,
        text: trimmed,
        timeLabel: nowTime(),
      },
    ]);
  }, [clientProfile.fullName, providerProfile.fullName, role]);

  const markAllNotificationsRead = useCallback(() => {
    setNotifications((prev) => prev.map((n) => ({ ...n, read: true })));
  }, []);

  const resolvedDark = themeMode === 'DARK' || (themeMode === 'SYSTEM' && systemScheme === 'dark');
  const palette = resolvedDark ? DarkPalette : LightPalette;
  const unreadNotificationsCount = useMemo(() => notifications.filter((n) => !n.read).length, [notifications]);

  const value = useMemo<AppContextValue>(
    () => ({
      lang,
      isRtl: lang === 'ar',
      toggleLang,
      themeMode,
      setThemeMode,
      palette,
      hasSeenOnboarding,
      completeOnboarding,
      role,
      setRole,
      isSignedIn: Boolean(userPhone),
      userPhone,
      clientProfile,
      providerProfile,
      otpLimiter: otpLimiterRef.current,
      completeSignIn,
      registerClientAccount,
      registerProviderAccount,
      toggleProviderOnline,
      signOut,
      walletAvailableSar,
      walletEscrowSar,
      ledger,
      topUpWallet,
      orders,
      incomingJobs,
      acceptIncomingJob,
      declineIncomingJob,
      createOrder,
      advanceOrderStatus,
      submitOrderQuote,
      approveOrderPrice,
      rejectOrderPrice,
      attachTowingPhoto,
      rateOrder,
      openDispute,
      chatMessages,
      sendChatMessage,
      notifications,
      unreadNotificationsCount,
      markAllNotificationsRead,
      fleet,
      telemetrySource,
      customerCoords,
    }),
    [
      lang, toggleLang, themeMode, setThemeMode, palette, hasSeenOnboarding, completeOnboarding,
      role, userPhone, clientProfile, providerProfile, completeSignIn, registerClientAccount,
      registerProviderAccount, toggleProviderOnline, signOut, walletAvailableSar, walletEscrowSar,
      ledger, topUpWallet, orders, incomingJobs, acceptIncomingJob, declineIncomingJob, createOrder,
      advanceOrderStatus, submitOrderQuote, approveOrderPrice, rejectOrderPrice, attachTowingPhoto,
      rateOrder, openDispute, chatMessages, sendChatMessage, notifications, unreadNotificationsCount,
      markAllNotificationsRead, fleet, telemetrySource, customerCoords,
    ],
  );

  return <AppStateContext.Provider value={value}>{children}</AppStateContext.Provider>;
};

export function useAppState(): AppContextValue {
  const ctx = useContext(AppStateContext);
  if (!ctx) throw new Error('useAppState must be used within AppStateProvider');
  return ctx;
}
