export type Lang = 'ar' | 'en';

export interface LocalizedText {
  ar: string;
  en: string;
}

export const t = (lang: Lang, ar: string, en: string): string => (lang === 'ar' ? ar : en);

export const strings = {
  appName: { ar: 'مستعجل', en: "Mosta'jel" },
  tagline: {
    ar: 'خدمات الطوارئ والصيانة والسطحات الفورية في السعودية',
    en: 'On-Demand Towing & Home Maintenance Across Saudi Arabia',
  },
  tabs: {
    home: { ar: 'الرئيسية', en: 'Home' },
    liveMap: { ar: 'التتبع الحي', en: 'Live Map' },
    orders: { ar: 'الطلبات', en: 'Orders' },
    wallet: { ar: 'المحفظة', en: 'Wallet' },
  },
  auth: {
    signInTitle: { ar: 'دخول آمن برقم الجوال السعودي', en: 'Secure Saudi Mobile Sign-In' },
    phonePlaceholder: { ar: '05X XXX XXXX', en: '05X XXX XXXX' },
    sendOtp: { ar: 'إرسال رمز التحقق', en: 'Send OTP Code' },
    verifyOtp: { ar: 'تحقق ودخول', en: 'Verify & Continue' },
    otpPlaceholder: { ar: 'أدخل الرمز (6 أرقام)', en: 'Enter 6-digit OTP' },
    sandboxHint: {
      ar: 'وضع التجربة: رمز التحقق التجريبي يظهر مباشرة بعد الإرسال.',
      en: 'Sandbox mode: the preview OTP code is displayed right after sending.',
    },
    skipAsGuest: { ar: 'تصفح كزائر', en: 'Browse as Guest' },
  },
  wallet: {
    title: { ar: 'محفظة الضمان (SAR)', en: 'SAR Escrow Wallet' },
    available: { ar: 'الرصيد المتاح', en: 'Available Balance' },
    heldInEscrow: { ar: 'محجوز في الضمان', en: 'Held in Escrow' },
    topUpApplePay: { ar: 'شحن عبر Apple Pay', en: 'Top Up via Apple Pay' },
    topUpMada: { ar: 'شحن ببطاقة مدى', en: 'Top Up via Mada Card' },
    cardPlaceholder: { ar: 'أدخل رقم بطاقة مدى (16 رقم)', en: 'Enter 16-digit Mada card' },
    validMada: { ar: 'تم التعرف على بطاقة مدى صالحة', en: 'Valid Saudi Mada card detected' },
    invalidCard: { ar: 'رقم البطاقة غير صالح أو ليس ضمن مدى', en: 'Invalid card number or non-Mada BIN' },
    sandboxPaymentNote: {
      ar: 'دفع تجريبي — يتم ربط Apple Pay (PassKit) وبوابة Moyasar الحية عند تفعيل المفاتيح.',
      en: 'Sandbox payment — live Apple Pay (PassKit) & Moyasar activate when keys are configured.',
    },
  },
  fleet: {
    title: { ar: 'التتبع الحي للأسطول في السعودية', en: 'Live Saudi Fleet Tracker' },
    liveBackend: { ar: 'بث مباشر من الخادم', en: 'Live Backend Telemetry' },
    simulationMode: { ar: 'وضع محاكاة الطرق السعودية', en: 'Saudi Corridor Simulation' },
    all: { ar: 'الكل', en: 'All' },
    towTrucks: { ar: 'سطحات', en: 'Tow Trucks' },
    maintenance: { ar: 'صيانة', en: 'Maintenance' },
    requestNow: { ar: 'اطلب الآن', en: 'Dispatch Now' },
    etaMin: { ar: 'دقيقة', en: 'min' },
    km: { ar: 'كم', en: 'km' },
    kmh: { ar: 'كم/س', en: 'km/h' },
  },
};
