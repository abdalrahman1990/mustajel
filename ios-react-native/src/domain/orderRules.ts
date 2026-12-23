/**
 * Pure TypeScript parity port of shared/src/commonMain/kotlin/com/mostajel/shared/domain/SharedOrderRules.kt
 */
export type OrderStatus =
  | 'NEW'
  | 'ACCEPTED'
  | 'ON_THE_WAY'
  | 'INSPECTING'
  | 'AWAITING_PRICE_APPROVAL'
  | 'IN_PROGRESS'
  | 'COMPLETED'
  | 'CANCELLED'
  | 'DISPUTED';

export const ORDER_STATUS_LABELS: Record<OrderStatus, { ar: string; en: string }> = {
  NEW: { ar: 'جديد', en: 'New' },
  ACCEPTED: { ar: 'مقبول', en: 'Accepted' },
  ON_THE_WAY: { ar: 'في الطريق', en: 'On the Way' },
  INSPECTING: { ar: 'جاري الفحص', en: 'Inspecting' },
  AWAITING_PRICE_APPROVAL: { ar: 'بانتظار اعتماد السعر', en: 'Awaiting Price Approval' },
  IN_PROGRESS: { ar: 'قيد التنفيذ', en: 'In Progress' },
  COMPLETED: { ar: 'مكتمل', en: 'Completed' },
  CANCELLED: { ar: 'ملغي', en: 'Cancelled' },
  DISPUTED: { ar: 'نزاع', en: 'Disputed' },
};

export interface TransitionValidation {
  allowed: boolean;
  reasonAr: string;
  reasonEn: string;
}

export interface CheckoutBreakdown {
  subtotalBeforeVatSar: number;
  vatSar: number;
  grossTotalSar: number;
  walletAppliedSar: number;
  remainingGatewayDueSar: number;
}

export function validateTransition(params: {
  currentStatus: OrderStatus;
  targetStatus: OrderStatus;
  serviceSlug: string;
  priceApproved: boolean;
  beforePhotosCount: number;
  afterPhotosCount: number;
}): TransitionValidation {
  const {
    currentStatus,
    targetStatus,
    serviceSlug,
    priceApproved,
    beforePhotosCount,
    afterPhotosCount,
  } = params;

  if (targetStatus === 'IN_PROGRESS') {
    if (!priceApproved && currentStatus === 'AWAITING_PRICE_APPROVAL') {
      return {
        allowed: false,
        reasonAr: 'لا يمكن بدء العمل قبل اعتماد العميل للتسعيرة النهائية.',
        reasonEn: 'Cannot start work before customer approves the final quote.',
      };
    }
    if (serviceSlug === 'towing' && beforePhotosCount < 1) {
      return {
        allowed: false,
        reasonAr: 'خدمة السطحة تتطلب إرفاق صورة واحدة على الأقل للمركبة قبل التحميل.',
        reasonEn: 'Car Towing requires at least 1 Before-Loading photo before starting work.',
      };
    }
  }

  if (targetStatus === 'COMPLETED') {
    if (!priceApproved) {
      return {
        allowed: false,
        reasonAr: 'يرجى اعتماد التسعيرة النهائية قبل إتمام الطلب.',
        reasonEn: 'Final quote must be approved before completing the order.',
      };
    }
    if (serviceSlug === 'towing' && afterPhotosCount < 1) {
      return {
        allowed: false,
        reasonAr: 'خدمة السطحة تتطلب إرفاق صورة واحدة على الأقل للمركبة بعد التنزيل قبل الإتمام.',
        reasonEn: 'Car Towing requires at least 1 After-Unloading photo before completion.',
      };
    }
  }

  return { allowed: true, reasonAr: '', reasonEn: '' };
}

export function computeSlaLateCreditSar(finalTotalSar: number, slaCreditPct: number): number {
  const validTotal = Math.max(0, finalTotalSar);
  const validPct = Math.max(0, Math.min(50, slaCreditPct));
  return Math.round(((validTotal * validPct) / 100) * 100) / 100;
}

export function computeCheckoutBreakdown(
  grossTotalSar: number,
  vatPct: number,
  walletBalanceSar: number,
  useWallet: boolean,
): CheckoutBreakdown {
  const safeTotal = Math.max(0, grossTotalSar);
  const subtotal = Math.round(safeTotal / (1 + vatPct / 100));
  const vat = Math.max(0, safeTotal - subtotal);
  const walletApplied = useWallet
    ? Math.min(Math.max(0, walletBalanceSar), safeTotal)
    : 0;
  const remaining = Math.max(0, safeTotal - walletApplied);
  return {
    subtotalBeforeVatSar: subtotal,
    vatSar: vat,
    grossTotalSar: safeTotal,
    walletAppliedSar: Math.round(walletApplied * 100) / 100,
    remainingGatewayDueSar: Math.round(remaining * 100) / 100,
  };
}
