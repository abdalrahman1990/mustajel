package com.mostajel.shared

import com.mostajel.shared.auth.SharedOtpRateLimiter
import com.mostajel.shared.domain.SharedGeoCalculator
import com.mostajel.shared.domain.SharedOrderRulesEngine
import com.mostajel.shared.domain.SharedOrderStatus
import com.mostajel.shared.payments.SharedMadaValidator
import com.mostajel.shared.platform.platformFormatDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SharedDomainTest {

  @Test
  fun geoCalculatorComputesDistanceBearingAndTowingRange() {
    val km = SharedGeoCalculator.haversineKm(24.7136, 46.6753, 24.7648, 46.6408)
    assertTrue(km in 5.5..7.5, "Expected Riyadh Olaya-KAFD ~6.6 km, got $km")

    val east = SharedGeoCalculator.computeBearingDeg(24.7, 46.6, 24.7, 46.7)
    assertTrue(east in 88f..92f, "Expected ~90° East, got $east")

    val (minSar, maxSar) = SharedGeoCalculator.calculateTowingRangeSar(140, 6, 10.0)
    assertEquals(200, minSar)
    assertEquals(255, maxSar)
  }

  @Test
  fun orderRulesEnforcePriceAndTowingPhotoGates() {
    val blockedPrice = SharedOrderRulesEngine.validateTransition(
      currentStatus = SharedOrderStatus.AWAITING_PRICE_APPROVAL,
      targetStatus = SharedOrderStatus.IN_PROGRESS,
      serviceSlug = "plumbing",
      priceApproved = false,
      beforePhotosCount = 0,
      afterPhotosCount = 0,
    )
    assertFalse(blockedPrice.allowed)

    val blockedTowPhoto = SharedOrderRulesEngine.validateTransition(
      currentStatus = SharedOrderStatus.IN_PROGRESS,
      targetStatus = SharedOrderStatus.COMPLETED,
      serviceSlug = "towing",
      priceApproved = true,
      beforePhotosCount = 1,
      afterPhotosCount = 0,
    )
    assertFalse(blockedTowPhoto.allowed)

    val breakdown = SharedOrderRulesEngine.computeCheckoutBreakdown(230, 15, 65.0, true)
    assertEquals(200, breakdown.subtotalBeforeVatSar)
    assertEquals(30, breakdown.vatSar)
    assertEquals(165.0, breakdown.remainingGatewayDueSar)
  }

  @Test
  fun otpRateLimiterNormalizesAndRateLimitsSaudiPhones() {
    var clock = 1_000_000L
    val limiter = SharedOtpRateLimiter(clockMillis = { clock })
    assertEquals("+966551234567", limiter.normalizeSaudiPhone("055 123 4567"))

    repeat(3) {
      assertTrue(limiter.requestOtp("551234567") is SharedOtpRateLimiter.SendResult.Sent)
      clock += 1_000L
    }
    assertTrue(limiter.requestOtp("551234567") is SharedOtpRateLimiter.SendResult.RateLimited)
  }

  @Test
  fun madaValidatorDetectsSaudiBinsAndLuhn() {
    assertTrue(SharedMadaValidator.isMadaCardNumber("4406470000000000"))
    assertFalse(SharedMadaValidator.isMadaCardNumber("4111111111111111"))
    assertTrue(SharedMadaValidator.passesLuhnCheck("4406470000000007"))
    assertFalse(SharedMadaValidator.passesLuhnCheck("4406470000000005"))
    assertEquals("24.7136", platformFormatDecimal(24.713612, 4))
  }
}
