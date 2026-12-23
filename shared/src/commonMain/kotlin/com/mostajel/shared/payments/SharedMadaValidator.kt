package com.mostajel.shared.payments

/**
 * Shared Saudi Mada BIN & Luhn card validation helper (zero raw PAN persistence).
 * Used identically on Android and iOS before forwarding tokenized payments to the backend.
 */
object SharedMadaValidator {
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
}
