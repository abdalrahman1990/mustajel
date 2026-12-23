package com.mostajel.shared.domain

import kotlin.math.roundToInt

enum class SharedOrderStatus(val labelAr: String, val labelEn: String) {
  NEW("جديد", "New"),
  ACCEPTED("مقبول", "Accepted"),
  ON_THE_WAY("في الطريق", "On the Way"),
  INSPECTING("جاري الفحص", "Inspecting"),
  AWAITING_PRICE_APPROVAL("بانتظار اعتماد السعر", "Awaiting Price Approval"),
  IN_PROGRESS("قيد التنفيذ", "In Progress"),
  COMPLETED("مكتمل", "Completed"),
  CANCELLED("ملغي", "Cancelled"),
  DISPUTED("نزاع", "Disputed"),
}

data class SharedTransitionValidation(
  val allowed: Boolean,
  val reasonAr: String = "",
  val reasonEn: String = "",
)

data class SharedCheckoutBreakdown(
  val subtotalBeforeVatSar: Int,
  val vatSar: Int,
  val grossTotalSar: Int,
  val walletAppliedSar: Double,
  val remainingGatewayDueSar: Double,
)

/**
 * Server-parity business rules shared identically across Android and iOS.
 */
object SharedOrderRulesEngine {
  fun validateTransition(
    currentStatus: SharedOrderStatus,
    targetStatus: SharedOrderStatus,
    serviceSlug: String,
    priceApproved: Boolean,
    beforePhotosCount: Int,
    afterPhotosCount: Int,
  ): SharedTransitionValidation {
    if (targetStatus == SharedOrderStatus.IN_PROGRESS) {
      if (!priceApproved && currentStatus == SharedOrderStatus.AWAITING_PRICE_APPROVAL) {
        return SharedTransitionValidation(
          allowed = false,
          reasonAr = "لا يمكن بدء العمل قبل اعتماد العميل للتسعيرة النهائية.",
          reasonEn = "Cannot start work before customer approves the final quote.",
        )
      }
      if (serviceSlug == "towing" && beforePhotosCount < 1) {
        return SharedTransitionValidation(
          allowed = false,
          reasonAr = "خدمة السطحة تتطلب إرفاق صورة واحدة على الأقل للمركبة قبل التحميل.",
          reasonEn = "Car Towing requires at least 1 Before-Loading photo before starting work.",
        )
      }
    }

    if (targetStatus == SharedOrderStatus.COMPLETED) {
      if (!priceApproved) {
        return SharedTransitionValidation(
          allowed = false,
          reasonAr = "يرجى اعتماد التسعيرة النهائية قبل إتمام الطلب.",
          reasonEn = "Final quote must be approved before completing the order.",
        )
      }
      if (serviceSlug == "towing" && afterPhotosCount < 1) {
        return SharedTransitionValidation(
          allowed = false,
          reasonAr = "خدمة السطحة تتطلب إرفاق صورة واحدة على الأقل للمركبة بعد التنزيل قبل الإتمام.",
          reasonEn = "Car Towing requires at least 1 After-Unloading photo before completion.",
        )
      }
    }

    return SharedTransitionValidation(allowed = true)
  }

  fun computeSlaLateCreditSar(finalTotalSar: Int, slaCreditPct: Int): Double {
    val validTotal = finalTotalSar.coerceAtLeast(0)
    val validPct = slaCreditPct.coerceIn(0, 50)
    return ((validTotal * validPct) / 100.0 * 100.0).roundToInt() / 100.0
  }

  fun computeCheckoutBreakdown(
    grossTotalSar: Int,
    vatPct: Int,
    walletBalanceSar: Double,
    useWallet: Boolean,
  ): SharedCheckoutBreakdown {
    val safeTotal = grossTotalSar.coerceAtLeast(0)
    val subtotal = (safeTotal / (1.0 + (vatPct / 100.0))).roundToInt()
    val vat = (safeTotal - subtotal).coerceAtLeast(0)
    val walletApplied = if (useWallet) {
      minOf(walletBalanceSar.coerceAtLeast(0.0), safeTotal.toDouble())
    } else {
      0.0
    }
    val remaining = (safeTotal - walletApplied).coerceAtLeast(0.0)
    return SharedCheckoutBreakdown(
      subtotalBeforeVatSar = subtotal,
      vatSar = vat,
      grossTotalSar = safeTotal,
      walletAppliedSar = (walletApplied * 100.0).roundToInt() / 100.0,
      remainingGatewayDueSar = (remaining * 100.0).roundToInt() / 100.0,
    )
  }
}
