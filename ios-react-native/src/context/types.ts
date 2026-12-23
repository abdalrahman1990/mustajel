import { OrderStatus } from '../domain/orderRules';
import { SaudiCityCode } from '../domain/liveSaudiFleet';

export type AppRole = 'CUSTOMER' | 'PROVIDER';
export type ThemeMode = 'SYSTEM' | 'LIGHT' | 'DARK';
export type EscrowStatus = 'HELD' | 'RELEASED' | 'FROZEN' | 'REFUNDED';
export type ProviderApprovalStatus = 'PENDING' | 'APPROVED' | 'NEEDS_INFO';

export interface QuoteLineItem {
  id: string;
  titleAr: string;
  titleEn: string;
  amountSar: number;
}

export interface OrderRecord {
  orderCode: string;
  serviceSlug: string;
  titleAr: string;
  titleEn: string;
  providerNameAr: string;
  providerNameEn: string;
  district: string;
  dropoffDistrict?: string;
  notes?: string;
  isScheduled: boolean;
  scheduledSlot?: string;
  status: OrderStatus;
  subtotalSar: number;
  vatSar: number;
  totalSar: number;
  escrowHeldSar: number;
  escrowStatus: EscrowStatus;
  quoteItems: QuoteLineItem[];
  priceApproved: boolean;
  beforePhotosCount: number;
  afterPhotosCount: number;
  rating?: number;
  reviewText?: string;
  disputeReason?: string;
  slaCreditSar?: number;
  createdAtIso: string;
}

export interface IncomingJobOffer {
  id: string;
  serviceSlug: string;
  titleAr: string;
  titleEn: string;
  customerName: string;
  district: string;
  distanceKm: number;
  estimatedSar: number;
  slaMinutesLeft: number;
}

export interface WalletLedgerItem {
  id: string;
  titleAr: string;
  titleEn: string;
  amountSar: number;
  kind: 'TOP_UP' | 'ESCROW_HOLD' | 'ESCROW_RELEASE' | 'REFUND' | 'SLA_CREDIT';
  method: 'APPLE_PAY' | 'MADA' | 'ESCROW';
  createdAtIso: string;
}

export interface ChatMessage {
  id: string;
  orderCode: string;
  fromRole: AppRole;
  senderName: string;
  text: string;
  timeLabel: string;
}

export interface NotificationItem {
  id: string;
  category: 'ORDER' | 'ESCROW' | 'SLA' | 'PROVIDER';
  titleAr: string;
  titleEn: string;
  bodyAr: string;
  bodyEn: string;
  timeLabel: string;
  read: boolean;
  orderCode?: string;
}

export interface ProviderProfile {
  fullName: string;
  phone: string;
  cityHub: Exclude<SaudiCityCode, 'ALL'>;
  serviceSlug: string;
  plateOrLicense: string;
  isOnline: boolean;
  approvalStatus: ProviderApprovalStatus;
  todayEarningsSar: number;
  weekEarningsSar: number;
  completedJobsCount: number;
  ratingAvg: number;
}

export interface ClientProfile {
  fullName: string;
  phone: string;
  city: string;
  district: string;
}
