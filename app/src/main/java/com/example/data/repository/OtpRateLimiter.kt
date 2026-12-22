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

  private val requestHistory = mutableMapOf<String, MutableList<Long>>()
  private val challenges = mutableMapOf<String, ChallengeState>()

  fun normalizeSaudiPhone(raw: String): String? {
    val digits = raw.filter { it.isDigit() }
    val localNine = when {
      digits.startsWith("9665") && digits.length == 12 -> digits.substring(3)
      digits.startsWith("05") && digits.length == 10 -> digits.substring(1)
      digits.startsWith("5") && digits.length == 9 -> digits
      else -> return null
    }
    return "+966$localNine"
  }

  fun requestOtp(rawPhone: String, codeGenerator: () -> String = { "482910" }): SendResult {
    val phoneE164 = normalizeSaudiPhone(rawPhone)
      ?: return SendResult.InvalidPhone(
        reasonAr = "أدخل رقم جوال سعودي صحيح يبدأ بـ 05 أو 5 (9 أرقام)",
        reasonEn = "Enter a valid Saudi mobile number starting with 5 (9 digits)",
      )

    val now = clockMillis()
    val existing = challenges[phoneE164]
    if (existing != null && existing.lockedUntilMillis > now) {
      val waitSec = ((existing.lockedUntilMillis - now) / 1000L).toInt().coerceAtLeast(1)
      return SendResult.RateLimited(waitSec)
    }

    val timestamps = requestHistory.getOrPut(phoneE164) { mutableListOf() }
    timestamps.removeAll { now - it >= WINDOW_MS }

    if (timestamps.size >= MAX_REQUESTS_PER_WINDOW) {
      val oldest = timestamps.first()
      val waitSec = (((oldest + WINDOW_MS) - now) / 1000L).toInt().coerceAtLeast(1)
      return SendResult.RateLimited(waitSec)
    }

    timestamps.add(now)
    val code = codeGenerator()
    challenges[phoneE164] = ChallengeState(
      phoneE164 = phoneE164,
      code = code,
      expiresAtMillis = now + CHALLENGE_TTL_MS,
      wrongAttempts = 0,
      lockedUntilMillis = 0L,
    )
    return SendResult.Sent(
      phoneE164 = phoneE164,
      remainingInWindow = (MAX_REQUESTS_PER_WINDOW - timestamps.size).coerceAtLeast(0),
      ttlSeconds = (CHALLENGE_TTL_MS / 1000L).toInt(),
      devPreviewCode = code,
    )
  }

  fun verifyOtp(rawPhone: String, submittedCode: String): VerifyResult {
    val phoneE164 = normalizeSaudiPhone(rawPhone) ?: return VerifyResult.NoActiveChallenge
    val challenge = challenges[phoneE164] ?: return VerifyResult.NoActiveChallenge
    val now = clockMillis()

    if (challenge.lockedUntilMillis > now) {
      val waitSec = ((challenge.lockedUntilMillis - now) / 1000L).toInt().coerceAtLeast(1)
      return VerifyResult.Locked(waitSec)
    }

    if (now > challenge.expiresAtMillis) {
      return VerifyResult.Failed(attemptsLeft = 0, expired = true)
    }

    if (submittedCode.trim() == challenge.code) {
      challenges.remove(phoneE164)
      return VerifyResult.Verified(phoneE164)
    }

    val nextWrong = challenge.wrongAttempts + 1
    return if (nextWrong >= MAX_WRONG_ATTEMPTS) {
      val lockedUntil = now + WINDOW_MS
      challenges[phoneE164] = challenge.copy(
        wrongAttempts = nextWrong,
        lockedUntilMillis = lockedUntil,
      )
      VerifyResult.Locked((WINDOW_MS / 1000L).toInt())
    } else {
      challenges[phoneE164] = challenge.copy(wrongAttempts = nextWrong)
      VerifyResult.Failed(attemptsLeft = MAX_WRONG_ATTEMPTS - nextWrong)
    }
  }
}
