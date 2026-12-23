package com.example.data.repository

/**
 * Enforces Saudi +966 E.164 normalization and strict OTP security rate limits:
 * - Max 3 OTP sends per 10-minute sliding window per phone number
 * - 300s (5-minute) challenge TTL
 * - Lockout after 5 failed verification attempts
 */
class OtpRateLimiter(
  private val clockMillis: () -> Long = System::currentTimeMillis,
) {
  companion object {
    const val MAX_REQUESTS_PER_WINDOW = 3
    const val WINDOW_MS = 10 * 60 * 1000L // 10 minutes
    const val CHALLENGE_TTL_MS = 300 * 1000L // 5 minutes
    const val MAX_WRONG_ATTEMPTS = 5
  }

  data class ChallengeState(
    val phoneE164: String,
    val code: String,
    val expiresAtMillis: Long,
    val wrongAttempts: Int = 0,
    val lockedUntilMillis: Long = 0L,
  )

  sealed class SendResult {
    data class Sent(
      val phoneE164: String,
      val remainingInWindow: Int,
      val ttlSeconds: Int,
      val devPreviewCode: String,
    ) : SendResult()

    data class RateLimited(val retryAfterSeconds: Int) : SendResult()
    data class InvalidPhone(val reasonAr: String, val reasonEn: String) : SendResult()
  }

  sealed class VerifyResult {
    data class Verified(val phoneE164: String) : VerifyResult()
    data class Failed(val attemptsLeft: Int, val expired: Boolean = false) : VerifyResult()
    data class Locked(val retryAfterSeconds: Int) : VerifyResult()
    data object NoActiveChallenge : VerifyResult()
  }

  private val delegate = com.mostajel.shared.auth.SharedOtpRateLimiter(clockMillis = clockMillis)

  fun normalizeSaudiPhone(raw: String): String? = delegate.normalizeSaudiPhone(raw)

  fun requestOtp(rawPhone: String, codeGenerator: () -> String = { "482910" }): SendResult =
    when (val res = delegate.requestOtp(rawPhone, codeGenerator)) {
      is com.mostajel.shared.auth.SharedOtpRateLimiter.SendResult.Sent ->
        SendResult.Sent(res.phoneE164, res.remainingInWindow, res.ttlSeconds, res.devPreviewCode)
      is com.mostajel.shared.auth.SharedOtpRateLimiter.SendResult.RateLimited ->
        SendResult.RateLimited(res.retryAfterSeconds)
      is com.mostajel.shared.auth.SharedOtpRateLimiter.SendResult.InvalidPhone ->
        SendResult.InvalidPhone(res.reasonAr, res.reasonEn)
    }

  fun verifyOtp(rawPhone: String, submittedCode: String): VerifyResult =
    when (val res = delegate.verifyOtp(rawPhone, submittedCode)) {
      is com.mostajel.shared.auth.SharedOtpRateLimiter.VerifyResult.Verified ->
        VerifyResult.Verified(res.phoneE164)
      is com.mostajel.shared.auth.SharedOtpRateLimiter.VerifyResult.Failed ->
        VerifyResult.Failed(res.attemptsLeft, res.expired)
      is com.mostajel.shared.auth.SharedOtpRateLimiter.VerifyResult.Locked ->
        VerifyResult.Locked(res.retryAfterSeconds)
      com.mostajel.shared.auth.SharedOtpRateLimiter.VerifyResult.NoActiveChallenge ->
        VerifyResult.NoActiveChallenge
    }
}
