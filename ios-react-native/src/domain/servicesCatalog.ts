export type ServiceGroup = 'ALL' | 'EMERGENCY' | 'ROADSIDE' | 'HOME_CARE';

export interface ServiceItem {
  slug: string;
  group: Exclude<ServiceGroup, 'ALL'>;
  nameAr: string;
  nameEn: string;
  descAr: string;
  descEn: string;
  icon: 'car-sport' | 'water' | 'flash' | 'snow' | 'construct' | 'key';
  basePriceSar: number;
  perKmSar: number;
  etaMins: number;
  accentHex: string;
  requiresDropoff?: boolean;
}

export const SERVICE_GROUPS: Array<{ code: ServiceGroup; labelAr: string; labelEn: string }> = [
  { code: 'ALL', labelAr: 'الكل', labelEn: 'All' },
  { code: 'ROADSIDE', labelAr: 'الطرق والسطحات', labelEn: 'Roadside' },
  { code: 'EMERGENCY', labelAr: 'طوارئ المنزل', labelEn: 'Emergency' },
  { code: 'HOME_CARE', labelAr: 'العناية والصيانة', labelEn: 'Home Care' },
];

export const MOSTAJEL_SERVICES: ServiceItem[] = [
  {
    slug: 'towing',
    group: 'ROADSIDE',
    nameAr: 'سطحة السيارات',
    nameEn: 'Car Towing',
    descAr: 'سطحة هيدروليك وفل داون 24/7 مع تتبع مباشر',
    descEn: '24/7 hydraulic & flatbed towing with live tracking',
    icon: 'car-sport',
    basePriceSar: 140,
    perKmSar: 6,
    etaMins: 12,
    accentHex: '#0A5C43',
    requiresDropoff: true,
  },
  {
    slug: 'plumbing',
    group: 'EMERGENCY',
    nameAr: 'السباكة',
    nameEn: 'Plumbing',
    descAr: 'كشف تسربات وإصلاح فوري بضمان مكتوب',
    descEn: 'Leak detection & rapid repairs with warranty',
    icon: 'water',
    basePriceSar: 115,
    perKmSar: 0,
    etaMins: 20,
    accentHex: '#0369A1',
  },
  {
    slug: 'electricity',
    group: 'EMERGENCY',
    nameAr: 'الكهرباء',
    nameEn: 'Electricity',
    descAr: 'معالجة القواطع والأعطال الطارئة بأمان',
    descEn: 'Safe breaker & emergency electrical diagnostics',
    icon: 'flash',
    basePriceSar: 120,
    perKmSar: 0,
    etaMins: 18,
    accentHex: '#4338CA',
  },
  {
    slug: 'ac',
    group: 'HOME_CARE',
    nameAr: 'التكييف',
    nameEn: 'AC & Cooling',
    descAr: 'تنظيف، تعبئة فريون، وصيانة التكييف المركزي',
    descEn: 'Cleaning, Freon refill & central AC service',
    icon: 'snow',
    basePriceSar: 135,
    perKmSar: 0,
    etaMins: 25,
    accentHex: '#0B8274',
  },
  {
    slug: 'locksmith',
    group: 'ROADSIDE',
    nameAr: 'الأقفال والمفاتيح',
    nameEn: 'Locksmith',
    descAr: 'فتح أبواب وبرمجة مفاتيح بدون تلف',
    descEn: 'Damage-free door opening & key programming',
    icon: 'key',
    basePriceSar: 110,
    perKmSar: 0,
    etaMins: 15,
    accentHex: '#B58320',
  },
  {
    slug: 'handyman',
    group: 'HOME_CARE',
    nameAr: 'صيانة عامة',
    nameEn: 'General Repair',
    descAr: 'نجارة وتركيبات وأعمال منزلية سريعة',
    descEn: 'Carpentry, mounting & quick home fixes',
    icon: 'construct',
    basePriceSar: 100,
    perKmSar: 0,
    etaMins: 30,
    accentHex: '#059669',
  },
];
