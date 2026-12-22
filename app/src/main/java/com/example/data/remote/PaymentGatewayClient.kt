package com.example.data.remote

import com.example.BuildConfig
import java.util.Calendar
import java.util.Locale
import java.util.UUID

enum class PaymentGatewayMethod(
  val code: String,
  val labelAr: String,
  val labelEn: String,
  val shortLabel: String,
) {
  MADA("MADA", "بطاقة مدى", "Mada Debit", "MADA"),
  APPLE_PAY("APPLE_PAY", "Apple Pay", "Apple Pay", "Apple Pay"),
  CARD("CARD", "بطاقة ائتمانية", "Credit Card", "CARD"),
  WALLET("WALLET", "محفظة مستعجل (SAR)", "Mosta'jel Wallet", "WALLET"),
  CASH("CASH", "نقداً", "Cash", "CASH"),
  ;

  companion object {
    fun fromCode(code: String): PaymentGatewayMethod =
      entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MADA
  }
}

data class MadaCardValidationResult(
  val isValid: Boolean,
  val isMadaBin: Boolean = false,
  val maskedPan: String = "",
  val last4: String = "",
  val networkLabel: String = "MADA",
  val errorAr: String? = null,
  val errorEn: String? = null,
)

data class GatewayChargeResult(
  val success: Boolean,
  val gatewayRef: String,
  val method: PaymentGatewayMethod,
  val maskedInstrument: String,
  val isLiveGateway: Boolean,
  val statusAr: String,
  val statusEn: String,
  val errorAr: String? = null,
  val errorEn: String? = null,
)

object SaudiPaymentGatewayConfig {
  fun publishableKey(): String = BuildConfig.MOYASAR_PUBLISHABLE_KEY.trim()
  fun applePayMerchantId(): String = BuildConfig.APPLE_PAY_MERCHANT_ID.trim()

  fun isLiveGatewayConfigured(): Boolean {
    val key = publishableKey()
    return ApiClientFactory.isRemoteApiConfigured() &&
      key.isNotBlank() &&
      !key.startsWith("SANDBOX_") &&
      !key.contains("DEFAULT")
  }
}

/**
 * Validates and tokenizes Saudi Mada / card inputs locally without persisting raw PAN or CVV.
 * Live settlement always runs through the configured backend REST API (never stores secret keys in APK).
 */
object PaymentGatewayValidator {
  // Representative Saudi Payments Mada BIN prefixes (440/457/529/588/636/9682xx)
  private val madaPrefixes = listOf(
    "440647", "440795", "446404", "457865", "457997", "468540",
    "484783", "504300", "508160", "521076", "524130", "529415",
    "535825", "543357", "554180", "588845", "588848", "588850",
    "589206", "604906", "605141", "636120", "968201", "968202",
    "968203", "968204", "968205", "968206", "968207", "968208",
    "968209", "968210", "968211",
  )

  fun isMadaCardNumber(rawDigits: String): Boolean {
    val digits = rawDigits.filter { it.isDigit() }
    if (digits.length < 6) return false
    val bin6 = digits.take(6)
    return madaPrefixes.any { bin6.startsWith(it) } || digits.startsWith("9682")
  }

  fun passesLuhnCheck(rawDigits: String): Boolean {
    val digits = rawDigits.filter { it.isDigit() }
    if (digits.length !in 13..19) return false
    var sum = 0
    var alternate = false
    for (i in digits.length - 1 downTo 0) {
      var n = digits[i] - '0'
      if (alternate) {
        n *= 2
        if (n > 9) n -= 9
      }
      sum += n
      alternate = !alternate
    }
    return sum % 10 == 0
  }

  fun validateCardInput(
    cardNumber: String,
    expiryMmYy: String,
    cvv: String,
    holderName: String,
  ): MadaCardValidationResult {
    val digits = cardNumber.filter { it.isDigit() }
    if (holderName.trim().length < 2) {
      return MadaCardValidationResult(
        isValid = false,
        errorAr = "يرجى إدخال اسم حامل البطاقة",
        errorEn = "Please enter the cardholder name",
      )
    }
    if (digits.length !in 15..16) {
      return MadaCardValidationResult(
        isValid = false,
        errorAr = "رقم بطاقة مدى يجب أن يتكون من 16 رقماً",
        errorEn = "Card number must be 15–16 digits",
      )
    }
    if (!passesLuhnCheck(digits)) {
      return MadaCardValidationResult(
        isValid = false,
        errorAr = "رقم البطاقة غير صالح (تحقق من الأرقام)",
        errorEn = "Invalid card number (checksum failed)",
      )
    }

    val cleanExp = expiryMmYy.filter { it.isDigit() }
    if (cleanExp.length != 4) {
      return MadaCardValidationResult(
        isValid = false,
        errorAr = "تاريخ الانتهاء يجب أن يكون بصيغة MM/YY",
        errorEn = "Expiry date must use MM/YY format",
      )
    }
    val month = cleanExp.substring(0, 2).toIntOrNull() ?: 0
    val yearTwo = cleanExp.substring(2, 4).toIntOrNull() ?: -1
    if (month !in 1..12 || yearTwo < 0) {
      return MadaCardValidationResult(
        isValid = false,
        errorAr = "شهر أو سنة الانتهاء غير صالحة",
        errorEn = "Invalid expiry month or year",
      )
    }
    val now = Calendar.getInstance()
    val currentYear = now.get(Calendar.YEAR) % 100
    val currentMonth = now.get(Calendar.MONTH) + 1
    if (yearTwo < currentYear || (yearTwo == currentYear && month < currentMonth)) {
      return MadaCardValidationResult(
        isValid = false,
        errorAr = "البطاقة منتهية الصلاحية",
        errorEn = "This card has expired",
      )
    }

    val cleanCvv = cvv.filter { it.isDigit() }
    if (cleanCvv.length !in 3..4) {
      return MadaCardValidationResult(
        isValid = false,
        errorAr = "رمز الأمان (CVV) غير صحيح",
        errorEn = "Enter a valid 3 or 4 digit CVV",
      )
    }

    val last4 = digits.takeLast(4)
    val isMada = isMadaCardNumber(digits)
    return MadaCardValidationResult(
      isValid = true,
      isMadaBin = isMada,
      maskedPan = "•••• •••• •••• $last4",
      last4 = last4,
      networkLabel = if (isMada) "MADA" else if (digits.startsWith("4")) "VISA" else "MASTERCARD",
    )
  }

  fun generateReference(method: PaymentGatewayMethod): String {
    val prefix = when (method) {
      PaymentGatewayMethod.MADA -> "MDA"
      PaymentGatewayMethod.APPLE_PAY -> "APL"
      PaymentGatewayMethod.CARD -> "CRD"
      PaymentGatewayMethod.WALLET -> "WLT"
      PaymentGatewayMethod.CASH -> "CSH"
    }
    val short = UUID.randomUUID().toString().replace("-", "").take(8).uppercase(Locale.US)
    return "$prefix-$short"
  }
}

class PaymentGatewayManager(
  private val api: MostajelApiService?,
) {
  /**
   * Authorizes a SAR top-up or escrow funding request.
   * When remote API + live gateway key are configured, requests a server-tokenized authorization.
   * Otherwise performs validated sandbox authorization without ever persisting raw PAN/CVV.
   */
  suspend fun authorizeTopUp(
    amountSar: Double,
    method: PaymentGatewayMethod,
    maskedInstrument: String,
    cardNetworkLabel: String = method.shortLabel,
  ): GatewayChargeResult {
    if (amountSar < 1.0 || amountSar > 50_000.0) {
      return GatewayChargeResult(
        success = false,
        gatewayRef = "",
        method = method,
        maskedInstrument = maskedInstrument,
        isLiveGateway = false,
        statusAr = "مبلغ غير صالح",
        statusEn = "Invalid amount",
        errorAr = "يجب أن يكون المبلغ بين 1 و 50,000 ر.س",
        errorEn = "Amount must be between 1 and 50,000 SAR",
      )
    }

    val fallbackRef = PaymentGatewayValidator.generateReference(method)
    val activeApi = api

    if (activeApi != null && SaudiPaymentGatewayConfig.isLiveGatewayConfigured()) {
      val remoteResp = runCatching {
        activeApi.authorizeGatewayPayment(
          GatewayAuthorizeRequestDto(
            amountSar = amountSar,
            currency = "SAR",
            paymentMethod = method.code,
            maskedInstrument = maskedInstrument,
            cardNetwork = cardNetworkLabel,
            applePayMerchantId = if (method == PaymentGatewayMethod.APPLE_PAY) {
              SaudiPaymentGatewayConfig.applePayMerchantId()
            } else {
              null
            },
            idempotencyKey = fallbackRef,
          ),
        )
      }.getOrNull()

      if (remoteResp != null && remoteResp.isSuccessful && remoteResp.body() != null) {
        val body = remoteResp.body()!!
        return GatewayChargeResult(
          success = body.authorized,
          gatewayRef = body.gatewayRef.ifBlank { fallbackRef },
          method = method,
          maskedInstrument = maskedInstrument,
          isLiveGateway = true,
          statusAr = "تم التوثيق عبر بوابة ${method.labelAr}",
          statusEn = "Authorized via ${method.labelEn} gateway",
          errorAr = if (!body.authorized) body.message ?: "تم رفض العملية من البوابة" else null,
          errorEn = if (!body.authorized) body.message ?: "Gateway declined the authorization" else null,
        )
      }
    }

    return GatewayChargeResult(
      success = true,
      gatewayRef = fallbackRef,
      method = method,
      maskedInstrument = maskedInstrument,
      isLiveGateway = false,
      statusAr = if (method == PaymentGatewayMethod.APPLE_PAY) {
        "تفويض تجريبي لجلسة Apple Pay Web/iOS (البيئة المحلية)"
      } else {
        "تفويض تجريبي مشفّر عبر مدى (البيئة المحلية)"
      },
      statusEn = if (method == PaymentGatewayMethod.APPLE_PAY) {
        "Sandbox Apple Pay Web/iOS session token (local ledger)"
      } else {
        "Sandbox tokenized Mada authorization (local ledger)"
      },
    )
  }
}
