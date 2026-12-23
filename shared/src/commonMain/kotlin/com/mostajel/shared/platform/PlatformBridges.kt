package com.mostajel.shared.platform

/**
 * Returns the platform runtime name (e.g. "Android/JVM", "iOS").
 */
expect fun platformName(): String

/**
 * Cross-platform epoch clock in milliseconds (used by OTP rate limiting and telemetry).
 */
expect fun platformCurrentTimeMillis(): Long

/**
 * Formats a floating-point value to a fixed number of decimal places with Western digits
 * for consistent telemetry, GPS coordinates, and SAR currency displays.
 */
expect fun platformFormatDecimal(value: Double, decimals: Int = 2): String

/**
 * Host contract for launching native turn-by-turn directions
 * (Google Maps / Intent on Android, Apple Maps / Google Maps iOS URL scheme on iOS).
 */
interface NativeMapBridge {
  fun openDirections(lat: Double, lng: Double, label: String)
}

/**
 * Host contract for platform payment sheets
 * (Moyasar/Mada WebView or Checkout on Android, native PassKit Apple Pay on iOS).
 */
interface NativePaymentBridge {
  val isApplePaySupported: Boolean
  fun presentApplePaySheet(amountSar: Double, merchantId: String, onResult: (Boolean, String?) -> Unit)
}

/**
 * Host contract for push notification registration
 * (FCM on Android, APNs -> FCM token bridge on iOS).
 */
interface NativePushBridge {
  fun currentPushToken(): String?
}
