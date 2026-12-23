/**
 * Pure TypeScript parity port of shared/src/commonMain/kotlin/com/mostajel/shared/auth/SharedOtpRateLimiter.kt
 */
export const MAX_REQUESTS_PER_WINDOW = 3;
export const WINDOW_MS = 10 * 60 * 1000;
export const CHALLENGE_TTL_MS = 300 * 1000;
export const MAX_WRONG_ATTEMPTS = 5;

export type OtpSendResult =
  | { type: 'sent'; phoneE164: string; remainingInWindow: number; ttlSeconds: number; devPreviewCode: string }
  | { type: 'rate_limited'; retryAfterSeconds: number }
  | { type: 'invalid_phone'; reasonAr: string; reasonEn: string };

export type OtpVerifyResult =
  | { type: 'verified'; phoneE164: string }
  | { type: 'failed'; attemptsLeft: number; expired: boolean }
  | { type: 'locked'; retryAfterSeconds: number }
  | { type: 'no_active_challenge' };

interface ChallengeState {
  phoneE164: string;
  code: string;
  expiresAtMillis: number;
  wrongAttempts: number;
  lockedUntilMillis: number;
}

export function normalizeSaudiPhone(raw: string): string | null {
  const digits = raw.replace(/\D/g, '');
  let localNine: string | null = null;
  if (digits.startsWith('9665') && digits.length === 12) {
    localNine = digits.slice(3);
  } else if (digits.startsWith('05') && digits.length === 10) {
    localNine = digits.slice(1);
  } else if (digits.startsWith('5') && digits.length === 9) {
    localNine = digits;
  }
  return localNine ? `+966${localNine}` : null;
}

export class OtpRateLimiter {
  private readonly clockMillis: () => number;
  private readonly requestHistory = new Map<string, number[]>();
  private readonly challenges = new Map<string, ChallengeState>();

  constructor(clockMillis: () => number = () => Date.now()) {
    this.clockMillis = clockMillis;
  }

  requestOtp(rawPhone: string, codeGenerator: () => string = () => '482910'): OtpSendResult {
    const phoneE164 = normalizeSaudiPhone(rawPhone);
    if (!phoneE164) {
      return {
        type: 'invalid_phone',
        reasonAr: 'أدخل رقم جوال سعودي صحيح يبدأ بـ 05 أو 5 (9 أرقام)',
        reasonEn: 'Enter a valid Saudi mobile number starting with 5 (9 digits)',
      };
    }

    const now = this.clockMillis();
    const existing = this.challenges.get(phoneE164);
    if (existing && existing.lockedUntilMillis > now) {
      return {
        type: 'rate_limited',
        retryAfterSeconds: Math.max(1, Math.floor((existing.lockedUntilMillis - now) / 1000)),
      };
    }

    const timestamps = (this.requestHistory.get(phoneE164) ?? []).filter(
      (ts) => now - ts < WINDOW_MS,
    );
    this.requestHistory.set(phoneE164, timestamps);

    if (timestamps.length >= MAX_REQUESTS_PER_WINDOW) {
      const oldest = timestamps[0];
      return {
        type: 'rate_limited',
        retryAfterSeconds: Math.max(1, Math.floor((oldest + WINDOW_MS - now) / 1000)),
      };
    }

    timestamps.push(now);
    const code = codeGenerator();
    this.challenges.set(phoneE164, {
      phoneE164,
      code,
      expiresAtMillis: now + CHALLENGE_TTL_MS,
      wrongAttempts: 0,
      lockedUntilMillis: 0,
    });

    return {
      type: 'sent',
      phoneE164,
      remainingInWindow: Math.max(0, MAX_REQUESTS_PER_WINDOW - timestamps.length),
      ttlSeconds: Math.floor(CHALLENGE_TTL_MS / 1000),
      devPreviewCode: code,
    };
  }

  verifyOtp(rawPhone: string, submittedCode: string): OtpVerifyResult {
    const phoneE164 = normalizeSaudiPhone(rawPhone);
    if (!phoneE164) return { type: 'no_active_challenge' };
    const challenge = this.challenges.get(phoneE164);
    if (!challenge) return { type: 'no_active_challenge' };

    const now = this.clockMillis();
    if (challenge.lockedUntilMillis > now) {
      return {
        type: 'locked',
        retryAfterSeconds: Math.max(1, Math.floor((challenge.lockedUntilMillis - now) / 1000)),
      };
    }
    if (now > challenge.expiresAtMillis) {
      return { type: 'failed', attemptsLeft: 0, expired: true };
    }

    const cleanCode = submittedCode.replace(/\D/g, '');
    if (cleanCode === challenge.code) {
      this.challenges.delete(phoneE164);
      return { type: 'verified', phoneE164 };
    }

    const nextWrong = challenge.wrongAttempts + 1;
    if (nextWrong >= MAX_WRONG_ATTEMPTS) {
      this.challenges.set(phoneE164, {
        ...challenge,
        wrongAttempts: nextWrong,
        lockedUntilMillis: now + WINDOW_MS,
      });
      return { type: 'locked', retryAfterSeconds: Math.floor(WINDOW_MS / 1000) };
    }

    this.challenges.set(phoneE164, { ...challenge, wrongAttempts: nextWrong });
    return { type: 'failed', attemptsLeft: MAX_WRONG_ATTEMPTS - nextWrong, expired: false };
  }
}
