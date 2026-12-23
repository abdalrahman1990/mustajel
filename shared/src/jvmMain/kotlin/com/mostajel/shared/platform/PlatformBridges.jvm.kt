package com.mostajel.shared.platform

import java.util.Locale

actual fun platformName(): String = "Android/JVM"

actual fun platformCurrentTimeMillis(): Long = System.currentTimeMillis()

actual fun platformFormatDecimal(value: Double, decimals: Int): String {
  val safeDecimals = decimals.coerceIn(0, 6)
  return String.format(Locale.US, "%.${safeDecimals}f", value)
}
