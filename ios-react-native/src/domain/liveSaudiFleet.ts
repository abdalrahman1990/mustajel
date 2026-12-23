import { computeBearingDeg, estimateArrivalMinutes, haversineKm } from './geoMath.ts';

export type FleetCategory = 'ALL' | 'TOW_TRUCK' | 'MAINTENANCE';
export type UnitStatus = 'EN_ROUTE' | 'AVAILABLE' | 'ON_JOB';
export type TelemetrySource = 'LIVE_BACKEND' | 'SIMULATION_MODE';

export type SaudiCityCode = 'ALL' | 'RIYADH' | 'JEDDAH' | 'EASTERN' | 'MAKKAH' | 'MADINAH';

export interface SaudiCityHub {
  code: SaudiCityCode;
  labelAr: string;
  labelEn: string;
  centerLat: number;
  centerLng: number;
  latDelta: number;
  lngDelta: number;
}

export const SAUDI_CITY_HUBS: SaudiCityHub[] = [
  { code: 'ALL', labelAr: 'كل السعودية', labelEn: 'All KSA', centerLat: 24.15, centerLng: 44.85, latDelta: 12.5, lngDelta: 14.5 },
  { code: 'RIYADH', labelAr: 'الرياض', labelEn: 'Riyadh', centerLat: 24.732, centerLng: 46.678, latDelta: 0.14, lngDelta: 0.14 },
  { code: 'JEDDAH', labelAr: 'جدة', labelEn: 'Jeddah', centerLat: 21.561, centerLng: 39.172, latDelta: 0.16, lngDelta: 0.16 },
  { code: 'EASTERN', labelAr: 'الدمام والخبر', labelEn: 'Dammam & Khobar', centerLat: 26.34, centerLng: 50.145, latDelta: 0.22, lngDelta: 0.22 },
  { code: 'MAKKAH', labelAr: 'مكة المكرمة', labelEn: 'Makkah', centerLat: 21.418, centerLng: 39.866, latDelta: 0.12, lngDelta: 0.12 },
  { code: 'MADINAH', labelAr: 'المدينة المنورة', labelEn: 'Madinah', centerLat: 24.478, centerLng: 39.612, latDelta: 0.12, lngDelta: 0.12 },
];

export interface GeoPoint {
  lat: number;
  lng: number;
}

export interface LiveTrackedUnit {
  id: string;
  nameAr: string;
  nameEn: string;
  category: Exclude<FleetCategory, 'ALL'>;
  serviceSlug: string;
  cityHub: Exclude<SaudiCityCode, 'ALL'>;
  districtAr: string;
  districtEn: string;
  rating: number;
  status: UnitStatus;
  vehicleAr: string;
  vehicleEn: string;
  lat: number;
  lng: number;
  headingDeg: number;
  speedKmh: number;
  etaMins: number;
  distanceKm: number;
  assignedOrderCode?: string;
  lastPingSecondsAgo: number;
  routeWaypoints: GeoPoint[];
  trail: GeoPoint[];
  routeProgress: number;
  routeForward: boolean;
}

export function filterAndEnrichFleet(
  units: LiveTrackedUnit[],
  category: FleetCategory,
  cityCode: SaudiCityCode,
  customerLat: number,
  customerLng: number,
): LiveTrackedUnit[] {
  return units
    .filter((u) => {
      const catOk = category === 'ALL' || u.category === category;
      const cityOk = cityCode === 'ALL' || u.cityHub === cityCode;
      return catOk && cityOk;
    })
    .map((u) => {
      const dist = haversineKm(customerLat, customerLng, u.lat, u.lng);
      const eta = u.cityHub === 'RIYADH' || dist < 45 ? estimateArrivalMinutes(dist) : u.etaMins;
      return { ...u, distanceKm: dist, etaMins: eta };
    })
    .sort((a, b) => {
      if (Boolean(a.assignedOrderCode) !== Boolean(b.assignedOrderCode)) {
        return a.assignedOrderCode ? -1 : 1;
      }
      if ((a.status === 'EN_ROUTE') !== (b.status === 'EN_ROUTE')) {
        return a.status === 'EN_ROUTE' ? -1 : 1;
      }
      return a.distanceKm - b.distanceKm;
    });
}

export function advanceUnitTick(
  unit: LiveTrackedUnit,
  stepDelta = 0.08,
  customerLat = 24.7136,
  customerLng = 46.6753,
): LiveTrackedUnit {
  if (unit.routeWaypoints.length < 2 || unit.status === 'ON_JOB') {
    return {
      ...unit,
      lastPingSecondsAgo: 1,
      speedKmh: unit.status === 'ON_JOB' ? 0 : unit.speedKmh,
    };
  }

  let nextProgress = unit.routeForward ? unit.routeProgress + stepDelta : unit.routeProgress - stepDelta;
  let nextForward = unit.routeForward;
  if (nextProgress >= 1) {
    nextProgress = 1;
    nextForward = false;
  } else if (nextProgress <= 0) {
    nextProgress = 0;
    nextForward = true;
  }

  const segments = unit.routeWaypoints.length - 1;
  const scaled = Math.max(0, Math.min(segments, nextProgress * segments));
  const segIdx = Math.max(0, Math.min(segments - 1, Math.floor(scaled)));
  const localT = Math.max(0, Math.min(1, scaled - segIdx));
  const pA = unit.routeWaypoints[segIdx];
  const pB = unit.routeWaypoints[segIdx + 1];

  const newLat = pA.lat + (pB.lat - pA.lat) * localT;
  const newLng = pA.lng + (pB.lng - pA.lng) * localT;
  const headingDeg = computeBearingDeg(unit.lat, unit.lng, newLat, newLng);
  const distanceKm = haversineKm(customerLat, customerLng, newLat, newLng);
  const etaMins = distanceKm < 45 ? estimateArrivalMinutes(distanceKm) : unit.etaMins;
  const speedKmh =
    unit.category === 'TOW_TRUCK'
      ? unit.status === 'EN_ROUTE'
        ? 54 + Math.round(nextProgress * 18)
        : 38 + Math.round(nextProgress * 14)
      : unit.status === 'EN_ROUTE'
        ? 42 + Math.round(nextProgress * 12)
        : 28 + Math.round(nextProgress * 10);

  return {
    ...unit,
    lat: newLat,
    lng: newLng,
    headingDeg,
    speedKmh,
    distanceKm,
    etaMins,
    lastPingSecondsAgo: 1,
    trail: [...unit.trail, { lat: newLat, lng: newLng }].slice(-10),
    routeProgress: nextProgress,
    routeForward: nextForward,
  };
}

export function seedSaudiFleet(activeOrderCode?: string): LiveTrackedUnit[] {
  return [
    {
      id: 'p13',
      nameAr: 'سطحة طريق الملك فهد',
      nameEn: 'King Fahd Express Towing',
      category: 'TOW_TRUCK',
      serviceSlug: 'towing',
      cityHub: 'RIYADH',
      districtAr: 'طريق الملك فهد، الرياض',
      districtEn: 'King Fahd Rd, Riyadh',
      rating: 4.9,
      status: 'EN_ROUTE',
      vehicleAr: 'سطحة هيدروليك • أ ب ج 4821',
      vehicleEn: 'Flatbed Tow • ABJ 4821',
      lat: 24.706,
      lng: 46.679,
      headingDeg: 345,
      speedKmh: 62,
      etaMins: 7,
      distanceKm: 1.1,
      assignedOrderCode: activeOrderCode,
      lastPingSecondsAgo: 2,
      routeWaypoints: [
        { lat: 24.688, lng: 46.688 },
        { lat: 24.706, lng: 46.679 },
        { lat: 24.7136, lng: 46.6753 },
        { lat: 24.742, lng: 46.662 },
        { lat: 24.7648, lng: 46.6408 },
      ],
      trail: [{ lat: 24.696, lng: 46.6835 }, { lat: 24.706, lng: 46.679 }],
      routeProgress: 0.25,
      routeForward: true,
    },
    {
      id: 'p9',
      nameAr: 'شركة البرق للسطحات',
      nameEn: 'Al-Barq Towing Fleet',
      category: 'TOW_TRUCK',
      serviceSlug: 'towing',
      cityHub: 'RIYADH',
      districtAr: 'حي الورود — الدائري الشمالي',
      districtEn: 'Al Wurud — Northern Ring',
      rating: 4.9,
      status: 'AVAILABLE',
      vehicleAr: 'ونش سحب ثقيل • هـ و ز 7190',
      vehicleEn: 'Heavy Tow • HWZ 7190',
      lat: 24.732,
      lng: 46.695,
      headingDeg: 270,
      speedKmh: 48,
      etaMins: 10,
      distanceKm: 2.6,
      lastPingSecondsAgo: 2,
      routeWaypoints: [
        { lat: 24.725, lng: 46.722 },
        { lat: 24.732, lng: 46.695 },
        { lat: 24.739, lng: 46.668 },
        { lat: 24.756, lng: 46.645 },
      ],
      trail: [{ lat: 24.7285, lng: 46.708 }, { lat: 24.732, lng: 46.695 }],
      routeProgress: 0.35,
      routeForward: true,
    },
    {
      id: 'p3',
      nameAr: 'فهد السبيعي — سباك معتمد',
      nameEn: 'Fahad Al-Subaie — Plumbing',
      category: 'MAINTENANCE',
      serviceSlug: 'plumbing',
      cityHub: 'RIYADH',
      districtAr: 'حي السليمانية، الرياض',
      districtEn: 'Al Sulaimaniyah, Riyadh',
      rating: 4.9,
      status: 'EN_ROUTE',
      vehicleAr: 'فان صيانة • ر س ط 2044',
      vehicleEn: 'Service Van • RST 2044',
      lat: 24.7215,
      lng: 46.6835,
      headingDeg: 225,
      speedKmh: 44,
      etaMins: 8,
      distanceKm: 1.2,
      lastPingSecondsAgo: 2,
      routeWaypoints: [
        { lat: 24.729, lng: 46.701 },
        { lat: 24.7215, lng: 46.6835 },
        { lat: 24.7136, lng: 46.6753 },
        { lat: 24.702, lng: 46.661 },
      ],
      trail: [{ lat: 24.725, lng: 46.692 }, { lat: 24.7215, lng: 46.6835 }],
      routeProgress: 0.3,
      routeForward: true,
    },
    {
      id: 'p7',
      nameAr: 'أحمد القحطاني — كهرباء',
      nameEn: 'Ahmed Al-Qahtani — Electric',
      category: 'MAINTENANCE',
      serviceSlug: 'electricity',
      cityHub: 'RIYADH',
      districtAr: 'حي العليا، الرياض',
      districtEn: 'Al Olaya, Riyadh',
      rating: 4.9,
      status: 'AVAILABLE',
      vehicleAr: 'فني طوارئ كهرباء • م ن ق 3318',
      vehicleEn: 'Electrical Tech • MNQ 3318',
      lat: 24.7495,
      lng: 46.652,
      headingDeg: 140,
      speedKmh: 36,
      etaMins: 11,
      distanceKm: 4.6,
      lastPingSecondsAgo: 2,
      routeWaypoints: [
        { lat: 24.77, lng: 46.638 },
        { lat: 24.7495, lng: 46.652 },
        { lat: 24.728, lng: 46.668 },
        { lat: 24.705, lng: 46.684 },
      ],
      trail: [{ lat: 24.759, lng: 46.6445 }, { lat: 24.7495, lng: 46.652 }],
      routeProgress: 0.32,
      routeForward: true,
    },
    {
      id: 'jed_tow_1',
      nameAr: 'سطحة الكورنيش السريعة',
      nameEn: 'Jeddah Corniche Tow',
      category: 'TOW_TRUCK',
      serviceSlug: 'towing',
      cityHub: 'JEDDAH',
      districtAr: 'طريق المدينة المنورة، جدة',
      districtEn: 'Madinah Rd, Jeddah',
      rating: 4.9,
      status: 'EN_ROUTE',
      vehicleAr: 'سطحة فل داون • ج د ه 6012',
      vehicleEn: 'Full-Down Tow • JDH 6012',
      lat: 21.561,
      lng: 39.182,
      headingDeg: 185,
      speedKmh: 58,
      etaMins: 9,
      distanceKm: 2.4,
      lastPingSecondsAgo: 2,
      routeWaypoints: [
        { lat: 21.618, lng: 39.17 },
        { lat: 21.561, lng: 39.182 },
        { lat: 21.5292, lng: 39.1611 },
        { lat: 21.488, lng: 39.188 },
      ],
      trail: [{ lat: 21.586, lng: 39.1765 }, { lat: 21.561, lng: 39.182 }],
      routeProgress: 0.42,
      routeForward: true,
    },
    {
      id: 'eas_tow_1',
      nameAr: 'سطحة الشرقية — الجسر',
      nameEn: 'Eastern Causeway Tow',
      category: 'TOW_TRUCK',
      serviceSlug: 'towing',
      cityHub: 'EASTERN',
      districtAr: 'كورنيش الخبر، الشرقية',
      districtEn: 'Khobar Corniche, Eastern',
      rating: 4.9,
      status: 'EN_ROUTE',
      vehicleAr: 'سطحة مزدوجة • ش ر ق 8814',
      vehicleEn: 'Twin Flatbed • SHQ 8814',
      lat: 26.2886,
      lng: 50.2083,
      headingDeg: 315,
      speedKmh: 66,
      etaMins: 8,
      distanceKm: 3.8,
      lastPingSecondsAgo: 2,
      routeWaypoints: [
        { lat: 26.256, lng: 50.219 },
        { lat: 26.2886, lng: 50.2083 },
        { lat: 26.342, lng: 50.155 },
        { lat: 26.3927, lng: 50.097 },
      ],
      trail: [{ lat: 26.272, lng: 50.213 }, { lat: 26.2886, lng: 50.2083 }],
      routeProgress: 0.26,
      routeForward: true,
    },
    {
      id: 'mkh_tow_1',
      nameAr: 'سطحة الحرم والعزيزية',
      nameEn: 'Makkah Aziziyah Tow',
      category: 'TOW_TRUCK',
      serviceSlug: 'towing',
      cityHub: 'MAKKAH',
      districtAr: 'العزيزية — الدائري الثالث',
      districtEn: 'Al Aziziyah — 3rd Ring Rd',
      rating: 4.9,
      status: 'AVAILABLE',
      vehicleAr: 'سطحة هيدروليك • م ك ه 9021',
      vehicleEn: 'Hydraulic Tow • MKH 9021',
      lat: 21.4048,
      lng: 39.8579,
      headingDeg: 55,
      speedKmh: 46,
      etaMins: 9,
      distanceKm: 2.1,
      lastPingSecondsAgo: 2,
      routeWaypoints: [
        { lat: 21.389, lng: 39.845 },
        { lat: 21.4048, lng: 39.8579 },
        { lat: 21.441, lng: 39.899 },
      ],
      trail: [{ lat: 21.396, lng: 39.851 }, { lat: 21.4048, lng: 39.8579 }],
      routeProgress: 0.3,
      routeForward: true,
    },
    {
      id: 'mdn_tech_1',
      nameAr: 'نور طيبة للصيانة الشاملة',
      nameEn: 'Madinah Rapid Tech Crew',
      category: 'MAINTENANCE',
      serviceSlug: 'plumbing',
      cityHub: 'MADINAH',
      districtAr: 'طريق الملك عبدالله، المدينة',
      districtEn: 'King Abdullah Rd, Madinah',
      rating: 4.8,
      status: 'EN_ROUTE',
      vehicleAr: 'فني سباكة وكهرباء • م د ن 4401',
      vehicleEn: 'Plumbing & Power • MDN 4401',
      lat: 24.478,
      lng: 39.612,
      headingDeg: 90,
      speedKmh: 41,
      etaMins: 10,
      distanceKm: 1.9,
      lastPingSecondsAgo: 2,
      routeWaypoints: [
        { lat: 24.469, lng: 39.589 },
        { lat: 24.478, lng: 39.612 },
        { lat: 24.487, lng: 39.644 },
      ],
      trail: [{ lat: 24.473, lng: 39.599 }, { lat: 24.478, lng: 39.612 }],
      routeProgress: 0.38,
      routeForward: true,
    },
  ];
}
