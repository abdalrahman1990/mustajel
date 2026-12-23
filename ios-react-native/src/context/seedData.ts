import {
  ChatMessage,
  IncomingJobOffer,
  NotificationItem,
  OrderRecord,
  ProviderProfile,
  WalletLedgerItem,
} from './types';

export const VAT_PCT = 15;
export const DEFAULT_SLA_CREDIT_PCT = 15;

export const INITIAL_PROVIDER_PROFILE: ProviderProfile = {
  fullName: 'فهد السبيعي',
  phone: '+966550112233',
  cityHub: 'RIYADH',
  serviceSlug: 'towing',
  plateOrLicense: 'أ ب ج 4821',
  isOnline: true,
  approvalStatus: 'APPROVED',
  todayEarningsSar: 640,
  weekEarningsSar: 3280,
  completedJobsCount: 47,
  ratingAvg: 4.9,
};

export const INITIAL_ORDERS: OrderRecord[] = [
  {
    orderCode: 'MST-9042',
    serviceSlug: 'towing',
    titleAr: 'سطحة السيارات',
    titleEn: 'Car Towing',
    providerNameAr: 'سطحة طريق الملك فهد',
    providerNameEn: 'King Fahd Express Towing',
    district: 'حي العليا، الرياض',
    dropoffDistrict: 'صناعية أم الحمام، الرياض',
    notes: 'سيارة سيدان متوقفة بجانب المدخل الشمالي',
    isScheduled: false,
    status: 'AWAITING_PRICE_APPROVAL',
    subtotalSar: 152,
    vatSar: 23,
    totalSar: 175,
    escrowHeldSar: 175,
    escrowStatus: 'HELD',
    quoteItems: [
      { id: 'q1', titleAr: 'رسوم تحميل سطحة هيدروليك', titleEn: 'Hydraulic Flatbed Dispatch', amountSar: 120 },
      { id: 'q2', titleAr: 'مسافة النقل (5.3 كم)', titleEn: 'Towing Distance (5.3 km)', amountSar: 32 },
    ],
    priceApproved: false,
    beforePhotosCount: 0,
    afterPhotosCount: 0,
    createdAtIso: new Date().toISOString(),
  },
];

export const INITIAL_INCOMING_JOBS: IncomingJobOffer[] = [
  {
    id: 'job-1',
    serviceSlug: 'towing',
    titleAr: 'سطحة فل داون — طريق الملك فهد',
    titleEn: 'Full-Down Tow — King Fahd Rd',
    customerName: 'سالم الدوسري',
    district: 'حي الصحافة، الرياض',
    distanceKm: 2.8,
    estimatedSar: 185,
    slaMinutesLeft: 9,
  },
  {
    id: 'job-2',
    serviceSlug: 'plumbing',
    titleAr: 'إصلاح تسرب مياه عاجل',
    titleEn: 'Urgent Water Leak Repair',
    customerName: 'نورة القحطاني',
    district: 'حي الياسمين، الرياض',
    distanceKm: 4.1,
    estimatedSar: 145,
    slaMinutesLeft: 14,
  },
];

export const INITIAL_LEDGER: WalletLedgerItem[] = [
  {
    id: 'ld-1',
    titleAr: 'شحن رصيد عبر Apple Pay',
    titleEn: 'Wallet Top-Up via Apple Pay',
    amountSar: 500,
    kind: 'TOP_UP',
    method: 'APPLE_PAY',
    createdAtIso: new Date(Date.now() - 86_400_000).toISOString(),
  },
  {
    id: 'ld-2',
    titleAr: 'حجز ضمان للطلب MST-9042',
    titleEn: 'Escrow Hold for MST-9042',
    amountSar: -175,
    kind: 'ESCROW_HOLD',
    method: 'ESCROW',
    createdAtIso: new Date(Date.now() - 3_600_000).toISOString(),
  },
];

export const INITIAL_CHAT: ChatMessage[] = [
  {
    id: 'c1',
    orderCode: 'MST-9042',
    fromRole: 'PROVIDER',
    senderName: 'فهد السبيعي',
    text: 'السلام عليكم، أنا في طريقي إليك وسأصل خلال 7 دقائق.',
    timeLabel: '10:02',
  },
  {
    id: 'c2',
    orderCode: 'MST-9042',
    fromRole: 'CUSTOMER',
    senderName: 'خالد',
    text: 'وعليكم السلام، بانتظارك عند المدخل الشمالي للمبنى.',
    timeLabel: '10:03',
  },
];

export const INITIAL_NOTIFICATIONS: NotificationItem[] = [
  {
    id: 'n1',
    category: 'ORDER',
    titleAr: 'تسعيرة بانتظار الاعتماد',
    titleEn: 'Quote Awaiting Approval',
    bodyAr: 'أرسل مزود الخدمة تسعيرة للطلب MST-9042 بقيمة 175 ر.س شاملة الضريبة.',
    bodyEn: 'Provider submitted a 175 SAR VAT-inclusive quote for MST-9042.',
    timeLabel: '2m',
    read: false,
    orderCode: 'MST-9042',
  },
  {
    id: 'n2',
    category: 'ESCROW',
    titleAr: 'تم حجز مبلغ الضمان بأمان',
    titleEn: 'Escrow Amount Secured',
    bodyAr: 'تم حجز 175 ر.س ولن يُحوّل إلا بعد إتمام الخدمة.',
    bodyEn: '175 SAR is held in escrow and releases only upon completion.',
    timeLabel: '12m',
    read: false,
    orderCode: 'MST-9042',
  },
  {
    id: 'n3',
    category: 'SLA',
    titleAr: 'ضمان الالتزام بالوقت مفعّل',
    titleEn: 'SLA Protection Active',
    bodyAr: 'في حال التأخير تحصل تلقائياً على تعويض رصيد 15٪ في محفظتك.',
    bodyEn: 'Late arrivals qualify for an automatic 15% wallet credit.',
    timeLabel: '1h',
    read: true,
  },
];
