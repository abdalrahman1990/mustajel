import Constants from 'expo-constants';
import { LiveTrackedUnit } from '../domain/liveSaudiFleet';

export interface ActiveProviderTelemetryDto {
  provider_id: string;
  display_name_ar: string;
  display_name_en: string;
  city: string;
  region_hub?: string;
  operational_status: string;
  rating_avg: number;
  lat: number;
  lng: number;
  heading_deg: number;
}

export interface GatewayAuthorizeResponse {
  transactionRef: string;
  status: 'AUTHORIZED' | 'CAPTURED' | 'FAILED';
  mode: 'LIVE' | 'SANDBOX';
}

const extra = (Constants.expoConfig?.extra ?? {}) as {
  apiBaseUrl?: string;
  applePayMerchantId?: string;
  moyasarPublishableKey?: string;
};

export function getApiBaseUrl(): string {
  return (extra.apiBaseUrl ?? 'OFFLINE_SANDBOX').trim();
}

export function isRemoteApiConfigured(): boolean {
  const url = getApiBaseUrl();
  if (url.startsWith('https://')) return true;
  return __DEV__ && (url.startsWith('http://localhost') || url.startsWith('http://127.0.0.1'));
}

export function getApplePayMerchantId(): string {
  return extra.applePayMerchantId ?? 'merchant.sa.mostajel.pay';
}

async function apiRequest<T>(
  path: string,
  options: RequestInit = {},
  authToken?: string | null,
): Promise<T | null> {
  if (!isRemoteApiConfigured()) return null;
  const base = getApiBaseUrl().replace(/\/+$/, '');
  const cleanPath = path.replace(/^\/+/, '');
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    'X-Client-Platform': 'ios',
    ...(options.headers as Record<string, string> | undefined),
  };
  if (authToken) {
    headers.Authorization = `Bearer ${authToken}`;
  }

  try {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 10_000);
    const response = await fetch(`${base}/${cleanPath}`, {
      ...options,
      headers,
      signal: controller.signal,
    });
    clearTimeout(timer);
    if (!response.ok) return null;
    return (await response.json()) as T;
  } catch {
    return null;
  }
}

export const mostajelApi = {
  requestOtp(phoneE164: string) {
    return apiRequest<{ challengeId: string; ttlSeconds: number }>('auth/otp/request', {
      method: 'POST',
      body: JSON.stringify({ phone: phoneE164 }),
    });
  },

  verifyOtp(phoneE164: string, code: string) {
    return apiRequest<{ token: string; userId: string }>('auth/otp/verify', {
      method: 'POST',
      body: JSON.stringify({ phone: phoneE164, code }),
    });
  },

  registerClient(payload: { fullName: string; phone: string; city: string; district: string }) {
    return apiRequest<{ token: string; userId: string }>('auth/register/client', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  registerProvider(payload: {
    fullName: string;
    phone: string;
    city: string;
    serviceSlug: string;
    licenseOrPlate: string;
  }) {
    return apiRequest<{ token: string; userId: string; status: string }>('auth/register/provider', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  getServices() {
    return apiRequest<Array<{ slug: string; active: boolean }>>('services?active=true');
  },

  submitOrderRating(orderCode: string, stars: number, comment: string, authToken?: string | null) {
    return apiRequest(
      `orders/${encodeURIComponent(orderCode)}/rating`,
      { method: 'POST', body: JSON.stringify({ stars, comment }) },
      authToken,
    );
  },

  async fetchActiveFleet(region?: string): Promise<LiveTrackedUnit[] | null> {
    const query = region && region !== 'ALL' ? `?region=${encodeURIComponent(region)}` : '';
    const data = await apiRequest<{ providers: ActiveProviderTelemetryDto[] }>(
      `dispatch/active-providers${query}`,
    );
    if (!data?.providers?.length) return null;

    return data.providers.map((dto) => {
      const isTow =
        dto.display_name_en.toLowerCase().includes('tow') ||
        dto.display_name_ar.includes('سطحة');
      const status =
        dto.operational_status.toUpperCase() === 'EN_ROUTE'
          ? 'EN_ROUTE'
          : dto.operational_status.toUpperCase() === 'ON_JOB'
            ? 'ON_JOB'
            : 'AVAILABLE';
      const rawHub = (dto.region_hub ?? 'RIYADH').toUpperCase();
      const cityHub = (['RIYADH', 'JEDDAH', 'EASTERN', 'MAKKAH', 'MADINAH'].includes(rawHub)
        ? rawHub
        : 'RIYADH') as LiveTrackedUnit['cityHub'];

      return {
        id: `live_${dto.provider_id}`,
        nameAr: dto.display_name_ar,
        nameEn: dto.display_name_en,
        category: isTow ? 'TOW_TRUCK' : 'MAINTENANCE',
        serviceSlug: isTow ? 'towing' : 'maintenance',
        cityHub,
        districtAr: dto.city,
        districtEn: dto.city,
        rating: dto.rating_avg,
        status,
        vehicleAr: isTow ? 'سطحة هيدروليك معتمدة' : 'مركبة صيانة متنقلة',
        vehicleEn: isTow ? 'Verified Hydraulic Tow' : 'Mobile Tech Van',
        lat: dto.lat,
        lng: dto.lng,
        headingDeg: dto.heading_deg,
        speedKmh: status === 'ON_JOB' ? 0 : 44,
        etaMins: 11,
        distanceKm: 2.5,
        lastPingSecondsAgo: 1,
        routeWaypoints: [],
        trail: [{ lat: dto.lat, lng: dto.lng }],
        routeProgress: 0,
        routeForward: true,
      };
    });
  },

  authorizeGatewayPayment(
    amountSar: number,
    method: 'APPLE_PAY' | 'MADA',
    token: string,
    authToken?: string | null,
  ) {
    return apiRequest<GatewayAuthorizeResponse>(
      'payments/authorize',
      { method: 'POST', body: JSON.stringify({ amountSar, method, token }) },
      authToken,
    );
  },

  createEscrowHold(orderCode: string, amountSar: number, authToken?: string | null) {
    return apiRequest(
      'escrow/holds',
      { method: 'POST', body: JSON.stringify({ orderCode, amountSar }) },
      authToken,
    );
  },

  releaseEscrow(orderCode: string, authToken?: string | null) {
    return apiRequest(`escrow/${encodeURIComponent(orderCode)}/release`, { method: 'POST' }, authToken);
  },

  refundEscrow(orderCode: string, authToken?: string | null) {
    return apiRequest(`escrow/${encodeURIComponent(orderCode)}/refund`, { method: 'POST' }, authToken);
  },
};
