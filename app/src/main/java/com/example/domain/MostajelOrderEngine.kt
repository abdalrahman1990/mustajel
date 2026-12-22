package com.example.domain

import com.example.ui.model.OrderStatus
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class RiyadhPlace(
  val id: String,
  val labelAr: String,
  val labelEn: String,
  val addressAr: String,
  val addressEn: String,
  val lat: Double,
  val lng: Double,
)

object RiyadhPlacesCatalog {
  val savedPlaces = listOf(
    RiyadhPlace(
      id = "home_olaya",
      labelAr = "المنزل — حي العليا",
      labelEn = "Home — Al Olaya",
      addressAr = "حي العليا، طريق الملك فهد، الرياض",
      addressEn = "Al Olaya, King Fahd Rd, Riyadh",
      lat = 24.7136,
      lng = 46.6753,
    ),
    RiyadhPlace(
      id = "work_kafd",
      labelAr = "العمل — كافد",
      labelEn = "Work — KAFD",
      addressAr = "مركز الملك عبدالله المالي، العقيق، الرياض",
      addressEn = "KAFD, Al Aqiq, Riyadh",
      lat = 24.7648,
      lng = 46.6408,
    ),
    RiyadhPlace(
      id = "malqa",
      labelAr = "حي الملقا",
      labelEn = "Al Malqa",
      addressAr = "طريق أنس بن مالك، حي الملقا، الرياض",
      addressEn = "Anas Bin Malik Rd, Al Malqa, Riyadh",
      lat = 24.8021,
      lng = 46.6095,
    ),
  )

  val dropoffWorkshops = listOf(
    RiyadhPlace(
      id = "ws_north",
      labelAr = "ورشة الشمال لصيانة السيارات",
      labelEn = "North Auto Workshop",
      addressAr = "ورشة الشمال لصيانة السيارات، طريق أنس بن مالك",
      addressEn = "North Auto Workshop, Anas Bin Malik Rd",
      lat = 24.7985,
      lng = 46.6250,
    ),
    RiyadhPlace(
      id = "ws_orubah",
      labelAr = "مجمع العروبة لصيانة المركبات",
      labelEn = "Al Urubah Auto Complex",
      addressAr = "طريق العروبة، حي الورود، الرياض",
      addressEn = "Al Urubah Rd, Al Wurud, Riyadh",
      lat = 24.7254,
      lng = 46.6632,
    ),
    RiyadhPlace(
      id = "ws_qadsiyah",
      labelAr = "صناعية القادسية",
      labelEn = "Al Qadisiyah Industrial",
      addressAr = "صناعية القادسية، طريق الشيخ جابر، الرياض",
      addressEn = "Al Qadisiyah Industrial, Sheikh Jaber Rd",
      lat = 24.7810,
      lng = 46.8140,
    ),
  )
}

object GeoCalculator {
  private const val EARTH_RADIUS_KM = 6371.0

  fun haversineKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
    val dLat = Math.toRadians(lat2 - lat1)
    val dLng = Math.toRadians(lng2 - lng1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
      cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
      sin(dLng / 2) * sin(dLng / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return ((EARTH_RADIUS_KM * c) * 10.0).roundToInt() / 10.0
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

enum class DemandZoneCategory(val labelAr: String, val labelEn: String) {
  ALL("الكل", "All"),
  MAINTENANCE("صيانة المنازل", "Home Maintenance"),
  TOWING("سطحات السيارات", "Car Towing"),
}

data class DemandHotspotZone(
  val id: String,
  val cityId: String,
  val cityAr: String,
  val cityEn: String,
  val zoneAr: String,
  val zoneEn: String,
  val lat: Double,
  val lng: Double,
  val category: DemandZoneCategory,
  val intensity: Double,
  val requestsPerHour: Int,
  val radiusKm: Double = 3.2,
)

object SaudiDemandHeatmapCatalog {
  val zones: List<DemandHotspotZone> = listOf(
    // Riyadh Metro Hotspots
    DemandHotspotZone("riyadh_olaya", "riyadh", "الرياض", "Riyadh", "حي العليا وطريق الملك فهد", "Al Olaya & King Fahd Rd", 24.7136, 46.6753, DemandZoneCategory.MAINTENANCE, 0.94, 42, radiusKm = 3.4),
    DemandHotspotZone("riyadh_sulaimaniyah", "riyadh", "الرياض", "Riyadh", "حي السليمانية وطريق العروبة", "Al Sulaimaniyah & Al Urubah", 24.7070, 46.6880, DemandZoneCategory.MAINTENANCE, 0.85, 31, radiusKm = 2.8),
    DemandHotspotZone("riyadh_kafd", "riyadh", "الرياض", "Riyadh", "كافد وحي العقيق", "KAFD & Al Aqiq", 24.7648, 46.6408, DemandZoneCategory.MAINTENANCE, 0.90, 36, radiusKm = 3.2),
    DemandHotspotZone("riyadh_malqa", "riyadh", "الرياض", "Riyadh", "طريق أنس بن مالك — الملقا", "Anas Bin Malik — Al Malqa", 24.8021, 46.6095, DemandZoneCategory.TOWING, 0.87, 29, radiusKm = 3.8),
    DemandHotspotZone("riyadh_wurud", "riyadh", "الرياض", "Riyadh", "مخرج ٨ — حي الورود", "Exit 8 — Al Wurud Corridor", 24.7320, 46.6632, DemandZoneCategory.TOWING, 0.81, 24, radiusKm = 3.0),
    DemandHotspotZone("riyadh_qadisiyah", "riyadh", "الرياض", "Riyadh", "صناعية القادسية وطريق الشيخ جابر", "Al Qadisiyah & Sheikh Jaber Rd", 24.7810, 46.8140, DemandZoneCategory.TOWING, 0.96, 48, radiusKm = 4.2),
    DemandHotspotZone("riyadh_murooj", "riyadh", "الرياض", "Riyadh", "حي المروج والمرسلات", "Al Murooj & Al Mursalat", 24.7560, 46.6950, DemandZoneCategory.MAINTENANCE, 0.76, 21, radiusKm = 2.6),

    // Jeddah Hotspots
    DemandHotspotZone("jeddah_hamra", "jeddah", "جدة", "Jeddah", "حي الحمراء والكورنيش", "Al Hamra & Corniche", 21.5292, 39.1611, DemandZoneCategory.MAINTENANCE, 0.92, 38, radiusKm = 4.0),
    DemandHotspotZone("jeddah_madinah_rd", "jeddah", "جدة", "Jeddah", "طريق المدينة المنورة — سطحة", "Madinah Rd Towing Spine", 21.5610, 39.1820, DemandZoneCategory.TOWING, 0.95, 44, radiusKm = 4.4),
    DemandHotspotZone("jeddah_obhur", "jeddah", "جدة", "Jeddah", "أبحر الشمالية", "North Obhur", 21.7450, 39.1180, DemandZoneCategory.TOWING, 0.74, 19, radiusKm = 3.5),

    // Dammam & Khobar (Eastern Province)
    DemandHotspotZone("khobar_corniche", "eastern", "الخبر", "Al Khobar", "كورنيش الخبر وجسر الملك فهد", "Khobar Corniche & Causeway", 26.2886, 50.2083, DemandZoneCategory.TOWING, 0.93, 40, radiusKm = 4.2),
    DemandHotspotZone("dammam_faisaliyah", "eastern", "الدمام", "Dammam", "الفيصلية وطريق الظهران الجبيل", "Al Faisaliyah & Dhahran Hwy", 26.3927, 50.0970, DemandZoneCategory.MAINTENANCE, 0.88, 33, radiusKm = 3.8),

    // Makkah Hotspots
    DemandHotspotZone("makkah_aziziyah", "makkah", "مكة المكرمة", "Makkah", "العزيزية والدائري الثالث", "Al Aziziyah & 3rd Ring Rd", 21.4048, 39.8579, DemandZoneCategory.MAINTENANCE, 0.91, 35, radiusKm = 3.6),
    DemandHotspotZone("makkah_taif_hwy", "makkah", "مكة المكرمة", "Makkah", "الشرائع وطريق الطائف السريع", "Al Sharaia & Taif Highway", 21.4580, 39.9410, DemandZoneCategory.TOWING, 0.84, 27, radiusKm = 4.0),
  )

  fun filterZones(category: DemandZoneCategory): List<DemandHotspotZone> =
    if (category == DemandZoneCategory.ALL) zones else zones.filter { it.category == category }

  fun computeLocalHeatScore(lat: Double, lng: Double, category: DemandZoneCategory): Double {
    val active = filterZones(category)
    if (active.isEmpty()) return 0.0
    var maxWeighted = 0.0
    for (zone in active) {
      val distKm = GeoCalculator.haversineKm(lat, lng, zone.lat, zone.lng)
      val reachKm = zone.radiusKm * 3.0
      if (distKm <= reachKm) {
        val decay = 1.0 - (distKm / reachKm)
        val contribution = zone.intensity * decay
        if (contribution > maxWeighted) maxWeighted = contribution
      }
    }
    return ((maxWeighted * 100.0).roundToInt() / 100.0).coerceIn(0.0, 1.0)
  }
}

data class OrderTransitionValidation(
  val allowed: Boolean,
  val reasonAr: String = "",
  val reasonEn: String = "",
)

/**
 * Enforces Mosta'jel server-parity business rules on order transitions:
 * - Pre-work Price Approval Gate: cannot enter IN_PROGRESS unless quote is approved
 * - Towing Photo Gate: requires >=1 Before-Loading photo before IN_PROGRESS, and >=1 After-Unloading photo before COMPLETED
 * - SLA Late Arrival Credit calculation
 */
object OrderLifecycleEngine {
  fun validateTransition(
    currentStatus: OrderStatus,
    targetStatus: OrderStatus,
    serviceSlug: String,
    priceApproved: Boolean,
    beforePhotosCount: Int,
    afterPhotosCount: Int,
  ): OrderTransitionValidation {
    if (targetStatus == OrderStatus.IN_PROGRESS) {
      if (!priceApproved && currentStatus == OrderStatus.AWAITING_PRICE_APPROVAL) {
        return OrderTransitionValidation(
          allowed = false,
          reasonAr = "لا يمكن بدء العمل قبل اعتماد العميل للتسعيرة النهائية.",
          reasonEn = "Cannot start work before customer approves the final quote.",
        )
      }
      if (serviceSlug == "towing" && beforePhotosCount < 1) {
        return OrderTransitionValidation(
          allowed = false,
          reasonAr = "خدمة السطحة تتطلب إرفاق صورة واحدة على الأقل للمركبة قبل التحميل.",
          reasonEn = "Car Towing requires at least 1 Before-Loading photo before starting work.",
        )
      }
    }

    if (targetStatus == OrderStatus.COMPLETED) {
      if (!priceApproved) {
        return OrderTransitionValidation(
          allowed = false,
          reasonAr = "يرجى اعتماد التسعيرة النهائية قبل إتمام الطلب.",
          reasonEn = "Final quote must be approved before completing the order.",
        )
      }
      if (serviceSlug == "towing" && afterPhotosCount < 1) {
        return OrderTransitionValidation(
          allowed = false,
          reasonAr = "خدمة السطحة تتطلب إرفاق صورة واحدة على الأقل للمركبة بعد التنزيل قبل الإتمام.",
          reasonEn = "Car Towing requires at least 1 After-Unloading photo before completion.",
        )
      }
    }

    return OrderTransitionValidation(allowed = true)
  }

  fun computeSlaLateCreditSar(finalTotalSar: Int, slaCreditPct: Int): Double {
    val validTotal = finalTotalSar.coerceAtLeast(0)
    val validPct = slaCreditPct.coerceIn(0, 50)
    return ((validTotal * validPct) / 100.0 * 100.0).roundToInt() / 100.0
  }

  data class CheckoutBreakdown(
    val subtotalBeforeVatSar: Int,
    val vatSar: Int,
    val grossTotalSar: Int,
    val walletAppliedSar: Double,
    val remainingGatewayDueSar: Double,
  )

  fun computeCheckoutBreakdown(
    grossTotalSar: Int,
    vatPct: Int,
    walletBalanceSar: Double,
    useWallet: Boolean,
  ): CheckoutBreakdown {
    val safeTotal = grossTotalSar.coerceAtLeast(0)
    val subtotal = (safeTotal / (1.0 + (vatPct / 100.0))).roundToInt()
    val vat = (safeTotal - subtotal).coerceAtLeast(0)
    val walletApplied = if (useWallet) {
      minOf(walletBalanceSar.coerceAtLeast(0.0), safeTotal.toDouble())
    } else {
      0.0
    }
    val remaining = (safeTotal - walletApplied).coerceAtLeast(0.0)
    return CheckoutBreakdown(
      subtotalBeforeVatSar = subtotal,
      vatSar = vat,
      grossTotalSar = safeTotal,
      walletAppliedSar = (walletApplied * 100.0).roundToInt() / 100.0,
      remainingGatewayDueSar = (remaining * 100.0).roundToInt() / 100.0,
    )
  }
}
