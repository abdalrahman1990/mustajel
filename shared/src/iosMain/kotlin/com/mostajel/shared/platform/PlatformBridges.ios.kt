package com.mostajel.shared.platform

import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import kotlin.math.pow
import kotlin.math.roundToLong

actual fun platformName(): String = "iOS"

actual fun platformCurrentTimeMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()

actual fun platformFormatDecimal(value: Double, decimals: Int): String {
  val safeDecimals = decimals.coerceIn(0, 6)
  if (safeDecimals == 0) return value.roundToLong().toString()
  val factor = 10.0.pow(safeDecimals)
  val scaled = (value * factor).roundToLong()
  val absScaled = if (scaled < 0) -scaled else scaled
  val intPart = absScaled / factor.toLong()
  val fracPart = (absScaled % factor.toLong()).toString().padStart(safeDecimals, '0')
  val sign = if (scaled < 0) "-" else ""
  return "$sign$intPart.$fracPart"
}
