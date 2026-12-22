export type AdminRbacRole = "SUPER_ADMIN" | "OPS_REVIEWER" | "FINANCE" | "SUPPORT";

export type ProviderStatus =
  | "DRAFT"
  | "UNDER_REVIEW"
  | "NEEDS_INFO"
  | "APPROVED"
  | "REJECTED"
  | "SUSPENDED";

export type OrderStatus =
  | "NEW"
  | "ACCEPTED"
  | "ON_THE_WAY"
  | "INSPECTING"
  | "AWAITING_PRICE_APPROVAL"
  | "IN_PROGRESS"
  | "COMPLETED"
  | "CANCELLED"
  | "DISPUTED";

export type DisputeStatus =
  | "OPEN"
  | "UNDER_INVESTIGATION"
  | "RESOLVED_REFUND"
  | "RESOLVED_NO_REFUND";

export interface AdminSessionUser {
  userId: string;
  fullName: string;
  email: string;
  rbacRole: AdminRbacRole;
  permissions: string[];
}

export type DocumentType =
  | "NATIONAL_ID"
  | "IQAMA"
  | "CR_LICENSE"
  | "VEHICLE_REG"
  | "INSURANCE"
  | "CERT";

export type DocumentVerificationStatus = "PENDING" | "VERIFIED" | "REJECTED";

export interface ProviderDocumentRecord {
  id: string;
  providerId: string;
  docType: DocumentType;
  fileUrl: string;
  verificationStatus: DocumentVerificationStatus;
  rejectionNote: string;
  uploadedAt: string;
}

export interface ProviderRecord {
  id: string;
  userId: string;
  nameAr: string;
  nameEn: string;
  phoneE164: string;
  providerType: "INDIVIDUAL" | "COMPANY";
  city: string;
  serviceSlugs: string[];
  basePriceSar: number;
  estimatedArrivalMins: number;
  status: ProviderStatus;
  isOnline: boolean;
  docsCount: number;
  documents?: ProviderDocumentRecord[];
  ratingAvg: number;
  reviewNotes: string;
  createdAt: string;
}

export interface ServiceRecord {
  id: string;
  slug: string;
  nameAr: string;
  nameEn: string;
  iconKey: string;
  isActive: boolean;
  baseInspectionFee: number;
  perKmRate: number;
  commissionPct: number;
  defaultEtaMins: number;
  requiresDropoff: boolean;
  requiresBeforeAfterPhotos: boolean;
  requiresSlotsAndBag: boolean;
  sortOrder: number;
}

export interface AccountRecord {
  userId: string;
  accountType: "CLIENT" | "PROVIDER";
  fullName: string;
  phoneE164: string;
  email: string;
  city: string;
  isActive: boolean;
  canBookOrders: boolean;
  canAcceptJobs: boolean;
  providerApprovalStatus: string;
  authorizationNotes: string;
  createdAt: string;
}

export interface OrderRecord {
  id: string;
  orderCode: string;
  serviceSlug: string;
  serviceNameAr: string;
  serviceNameEn: string;
  customerName: string;
  providerName: string;
  addressAr: string;
  addressEn: string;
  status: OrderStatus;
  promisedEtaMins: number;
  slaLateCreditApplied: boolean;
  estimatedRangeSar: string;
  finalTotalSar: number;
  platformFeeSar: number;
  providerNetSar: number;
  paymentMethod: "MADA" | "CARD" | "APPLE_PAY" | "CASH" | "WALLET";
  paymentStatus: "UNPAID" | "AUTHORIZED" | "PAID" | "REFUNDED";
  createdAt: string;
}

export interface DisputeRecord {
  id: string;
  orderCode: string;
  openedByName: string;
  reasonCode: string;
  description: string;
  status: DisputeStatus;
  refundAmountSar: number;
  resolutionNote: string;
  createdAt: string;
  resolvedAt: string | null;
}

export interface PlatformSettings {
  defaultCommissionPct: number;
  slaLateCreditPct: number;
  dispatchWaveSeconds: number;
  vatPct: number;
}

export interface AuditLogRecord {
  id: string;
  actorName: string;
  actorRole: AdminRbacRole | string;
  actionAr: string;
  actionEn: string;
  entityType: string;
  entityId: string;
  createdAt: string;
}

export interface ProviderReviewRecord {
  id: string;
  orderCode: string;
  providerId: string;
  providerNameAr: string;
  providerNameEn: string;
  customerName: string;
  serviceNameAr: string;
  serviceNameEn: string;
  stars: number;
  tags: string[];
  comment: string;
  isVerifiedBooking: boolean;
  createdAt: string;
}

export interface EscrowHoldRecord {
  id: string;
  orderCode: string;
  serviceNameAr: string;
  serviceNameEn: string;
  providerName: string;
  amountSar: number;
  platformFeeSar: number;
  providerNetSar: number;
  paymentMethod: "MADA" | "APPLE_PAY" | "CARD" | "WALLET";
  gatewayRef: string;
  status: "HELD" | "RELEASED" | "REFUNDED" | "DISPUTED";
  createdAt: string;
  settledAt: string | null;
}

export interface AdminSnapshot {
  storageMode: "MYSQL_LIVE" | "LOCAL_SCHEMA_ENGINE";
  mysqlDatabase: string;
  providers: ProviderRecord[];
  services: ServiceRecord[];
  accounts: AccountRecord[];
  orders: OrderRecord[];
  disputes: DisputeRecord[];
  reviews: ProviderReviewRecord[];
  escrowHolds: EscrowHoldRecord[];
  settings: PlatformSettings;
  auditLogs: AuditLogRecord[];
}
