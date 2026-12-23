package com.mostajel.shared.domain

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure Kotlin geographic & Saudi dispatch distance/bearing calculator shared across
 * Android and iOS (zero java.lang.Math dependencies).
 */
object SharedGeoCalculator {
  private const val EARTH_RADIUS_KM = 6371.0

  private fun degToRad(deg: Double): Double = deg * PI / 180.0

  fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val dLat = degToRad(lat2 - lat1)
    val dLng = degToRad(lng2 - lng1)
    val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
      cos(degToRad(lat1)) * cos(degToRad(lat2)) *
      sin(dLng / 2.0) * sin(dLng / 2.0)
    val c = 2.0 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
    return ((EARTH_RADIUS_KM * c) * 10.0).roundToInt() / 10.0
  }

  fun computeBearingDeg(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Float {
    val phi1 = degToRad(lat1)
    val phi2 = degToRad(lat2)
    val dLambda = degToRad(lng2 - lng1)
    val y = sin(dLambda) * cos(phi2)
    val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLambda)
    val deg = (atan2(y, x) * 180.0 / PI + 360.0) % 360.0
    return deg.toFloat()
  }

  fun calculateTowingRangeSar(baseFeeSar: Int, perKmSar: Int, distanceKm: Double): Pair<Int, Int> {
    val distFee = (distanceKm * perKmSar).roundToInt()
    val minSar = baseFeeSar + distFee
    val maxSar = minSar + 55
    return minSar to maxSar
  }

  fun estimateArrivalMinutes(distanceKm: Double, basePrepMins: Int = 5): Int {
    val travelMins = (distanceKm * 2.4).roundToInt()
    return (travelMins + basePrepMins).coerceIn(4, 55)
  }
}
