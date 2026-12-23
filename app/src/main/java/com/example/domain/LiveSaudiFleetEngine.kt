package com.example.domain

import com.example.data.remote.ActiveProviderTelemetryRemoteDto
import com.example.data.remote.ApiClientFactory
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class LiveFleetCategory(val labelAr: String, val labelEn: String) {
  ALL("الكل", "All"),
  TOW_TRUCK("سطحات السيارات", "Tow Trucks"),
  MAINTENANCE("فنيو الصيانة", "Maintenance"),
}

enum class LiveUnitStatus(val labelAr: String, val labelEn: String) {
  EN_ROUTE("في الطريق", "En Route"),
  AVAILABLE("متاح قريب", "Available"),
  ON_JOB("في مهمة", "On Job"),
}

enum class LiveTrackingTelemetrySource {
  LIVE_BACKEND,
  SIMULATION_MODE,
}

enum class SaudiCityHub(
  val code: String,
  val labelAr: String,
  val labelEn: String,
  val centerLat: Double,
  val centerLng: Double,
  val defaultZoom: Float,
) {
  ALL_KSA("ALL", "كل السعودية", "All KSA", 24.15, 44.85, 5.1f),
  RIYADH("RIYADH", "الرياض", "Riyadh", 24.7320, 46.6780, 11.8f),
  JEDDAH("JEDDAH", "جدة", "Jeddah", 21.5610, 39.1720, 11.6f),
  EASTERN("EASTERN", "الدمام والخبر", "Dammam & Khobar", 26.3400, 50.1450, 11.2f),
  MAKKAH("MAKKAH", "مكة المكرمة", "Makkah", 21.4180, 39.8660, 12.0f),
  MADINAH("MADINAH", "المدينة المنورة", "Madinah", 24.4780, 39.6120, 11.8f),
}

data class GeoPoint(val lat: Double, val lng: Double)

data class LiveTrackedUnit(
  val id: String,
  val nameAr: String,
  val nameEn: String,
  val category: LiveFleetCategory,
  val serviceSlug: String,
  val cityHub: SaudiCityHub,
  val districtAr: String,
  val districtEn: String,
  val rating: Double,
  val status: LiveUnitStatus,
  val vehicleOrBadgeAr: String,
  val vehicleOrBadgeEn: String,
  val lat: Double,
  val lng: Double,
  val headingDeg: Float,
  val speedKmh: Int,
  val etaMins: Int,
  val distanceKm: Double,
  val assignedOrderCode: String? = null,
  val lastPingSecondsAgo: Int = 2,
  val routeWaypoints: List<GeoPoint> = emptyList(),
  val trail: List<GeoPoint> = emptyList(),
  val routeProgress: Float = 0f,
  val routeForward: Boolean = true,
)

object LiveSaudiFleetEngine {
  /**
   * Computes forward compass bearing (0° = North, 90° = East) between two coordinates.
   */
  fun computeBearingDeg(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Float =
    com.mostajel.shared.domain.SharedGeoCalculator.computeBearingDeg(lat1, lng1, lat2, lng2)

  /**
   * Filters live units by category and Saudi city hub, then computes live Haversine
   * distance and ETA relative to the customer's anchor coordinates.
   */
  fun filterAndEnrich(
    units: List<LiveTrackedUnit>,
    category: LiveFleetCategory,
    cityHub: SaudiCityHub,
    customerLat: Double,
    customerLng: Double,
  ): List<LiveTrackedUnit> {
    return units
      .filter { unit ->
        val categoryOk = category == LiveFleetCategory.ALL || unit.category == category
        val cityOk = cityHub == SaudiCityHub.ALL_KSA || unit.cityHub == cityHub
        categoryOk && cityOk
      }
      .map { unit ->
        val dist = GeoCalculator.haversineKm(customerLat, customerLng, unit.lat, unit.lng)
        val eta = if (unit.cityHub == SaudiCityHub.RIYADH || dist < 45.0) {
          GeoCalculator.estimateArrivalMinutes(dist)
        } else {
          unit.etaMins
        }
        unit.copy(distanceKm = dist, etaMins = eta)
      }
      .sortedWith(
        compareBy<LiveTrackedUnit> { it.assignedOrderCode == null }
          .thenBy { it.status != LiveUnitStatus.EN_ROUTE }
          .thenBy { it.distanceKm },
      )
  }

  /**
   * Smoothly advances a unit one telemetry step along its assigned Saudi highway/arterial corridor.
   * Keeps the trailing breadcrumb history capped at 10 points for crisp polyline rendering.
   */
  fun advanceUnitTick(
    unit: LiveTrackedUnit,
    stepDelta: Float = 0.08f,
    customerLat: Double = 24.7136,
    customerLng: Double = 46.6753,
  ): LiveTrackedUnit {
    if (unit.routeWaypoints.size < 2 || unit.status == LiveUnitStatus.ON_JOB) {
      return unit.copy(
        lastPingSecondsAgo = 1,
        speedKmh = if (unit.status == LiveUnitStatus.ON_JOB) 0 else unit.speedKmh,
      )
    }

    var nextProgress = if (unit.routeForward) unit.routeProgress + stepDelta else unit.routeProgress - stepDelta
    var nextForward = unit.routeForward
    if (nextProgress >= 1f) {
      nextProgress = 1f
      nextForward = false
    } else if (nextProgress <= 0f) {
      nextProgress = 0f
      nextForward = true
    }

    val segments = unit.routeWaypoints.size - 1
    val scaled = (nextProgress * segments).coerceIn(0f, segments.toFloat())
    val segIdx = scaled.toInt().coerceIn(0, segments - 1)
    val localT = (scaled - segIdx).coerceIn(0f, 1f)
    val pA = unit.routeWaypoints[segIdx]
    val pB = unit.routeWaypoints[segIdx + 1]

    val newLat = pA.lat + (pB.lat - pA.lat) * localT
    val newLng = pA.lng + (pB.lng - pA.lng) * localT
    val bearing = computeBearingDeg(unit.lat, unit.lng, newLat, newLng)
    val newDist = GeoCalculator.haversineKm(customerLat, customerLng, newLat, newLng)
    val newEta = if (newDist < 45.0) GeoCalculator.estimateArrivalMinutes(newDist) else unit.etaMins
    val newSpeed = when (unit.category) {
      LiveFleetCategory.TOW_TRUCK -> if (unit.status == LiveUnitStatus.EN_ROUTE) 54 + ((nextProgress * 18).roundToInt()) else 38 + ((nextProgress * 14).roundToInt())
      LiveFleetCategory.MAINTENANCE -> if (unit.status == LiveUnitStatus.EN_ROUTE) 42 + ((nextProgress * 12).roundToInt()) else 28 + ((nextProgress * 10).roundToInt())
      LiveFleetCategory.ALL -> 40
    }
    val updatedTrail = (unit.trail + GeoPoint(newLat, newLng)).takeLast(10)

    return unit.copy(
      lat = newLat,
      lng = newLng,
      headingDeg = bearing,
      speedKmh = newSpeed,
      distanceKm = newDist,
      etaMins = newEta,
      lastPingSecondsAgo = 1,
      trail = updatedTrail,
      routeProgress = nextProgress,
      routeForward = nextForward,
    )
  }

  /**
   * Maps a live backend DTO from rust-dispatch-service into a [LiveTrackedUnit].
   */
  fun mapRemoteTelemetry(dto: ActiveProviderTelemetryRemoteDto): LiveTrackedUnit {
    val hub = SaudiCityHub.entries.firstOrNull {
      it.code.equals(dto.regionHub, ignoreCase = true) ||
        dto.city.contains(it.labelEn, ignoreCase = true) ||
        dto.city.contains(it.labelAr)
    } ?: SaudiCityHub.RIYADH
    val isTow = dto.displayNameEn.contains("tow", ignoreCase = true) ||
      dto.displayNameAr.contains("سطحة")
    val opStatus = when (dto.operationalStatus.uppercase()) {
      "EN_ROUTE", "ON_THE_WAY" -> LiveUnitStatus.EN_ROUTE
      "ON_JOB", "BUSY", "IN_PROGRESS" -> LiveUnitStatus.ON_JOB
      else -> LiveUnitStatus.AVAILABLE
    }
    return LiveTrackedUnit(
      id = "live_${dto.providerId}",
      nameAr = dto.displayNameAr,
      nameEn = dto.displayNameEn,
      category = if (isTow) LiveFleetCategory.TOW_TRUCK else LiveFleetCategory.MAINTENANCE,
      serviceSlug = if (isTow) "towing" else "maintenance",
      cityHub = hub,
      districtAr = dto.city,
      districtEn = dto.city,
      rating = dto.ratingAvg,
      status = opStatus,
      vehicleOrBadgeAr = if (isTow) "سطحة هيدروليك معتمدة" else "مركبة صيانة متنقلة",
      vehicleOrBadgeEn = if (isTow) "Verified Hydraulic Tow" else "Mobile Tech Van",
      lat = dto.lat,
      lng = dto.lng,
      headingDeg = dto.headingDeg.toFloat(),
      speedKmh = if (opStatus == LiveUnitStatus.ON_JOB) 0 else 44,
      etaMins = 12,
      distanceKm = 0.0,
      lastPingSecondsAgo = 1,
      trail = listOf(GeoPoint(dto.lat, dto.lng)),
    )
  }

  /**
   * Attempts to poll live provider telemetry from the configured backend API.
   * Returns null if remote API is unconfigured or unreachable so callers can surface
   * clear Sandbox Telemetry status without crashing.
   */
  suspend fun fetchLiveUnitsOrNull(region: SaudiCityHub = SaudiCityHub.ALL_KSA): List<LiveTrackedUnit>? {
    if (!ApiClientFactory.isRemoteApiConfigured()) return null
    val service = ApiClientFactory.createServiceOrNull() ?: return null
    return runCatching {
      val regionParam = if (region == SaudiCityHub.ALL_KSA) null else region.code
      val response = service.getActiveProvidersTelemetry(region = regionParam)
      if (!response.isSuccessful) return@runCatching null
      val list = response.body()?.providers.orEmpty()
      if (list.isEmpty()) return@runCatching null
      list.map(::mapRemoteTelemetry)
    }.getOrNull()
  }

  /**
   * Curated Saudi Arabia corridor fleet for sandbox/demo mode when no live backend
   * dispatch API is configured. Every coordinate sits on real Saudi roads.
   */
  fun seedSaudiFleet(activeOrderCode: String? = null): List<LiveTrackedUnit> = listOf(
    // Riyadh — Tow Trucks & Maintenance Techs
    LiveTrackedUnit(
      id = "p13",
      nameAr = "سطحة طريق الملك فهد",
      nameEn = "King Fahd Express Towing",
      category = LiveFleetCategory.TOW_TRUCK,
      serviceSlug = "towing",
      cityHub = SaudiCityHub.RIYADH,
      districtAr = "طريق الملك فهد، الرياض",
      districtEn = "King Fahd Rd, Riyadh",
      rating = 4.9,
      status = LiveUnitStatus.EN_ROUTE,
      vehicleOrBadgeAr = "سطحة هيدروليك • أ ب ج 4821",
      vehicleOrBadgeEn = "Flatbed Tow • ABJ 4821",
      lat = 24.7060,
      lng = 46.6790,
      headingDeg = 345f,
      speedKmh = 62,
      etaMins = 7,
      distanceKm = 1.1,
      assignedOrderCode = activeOrderCode,
      routeWaypoints = listOf(
        GeoPoint(24.6880, 46.6880),
        GeoPoint(24.7060, 46.6790),
        GeoPoint(24.7136, 46.6753),
        GeoPoint(24.7420, 46.6620),
        GeoPoint(24.7648, 46.6408),
      ),
      trail = listOf(GeoPoint(24.6960, 46.6835), GeoPoint(24.7060, 46.6790)),
      routeProgress = 0.25f,
    ),
    LiveTrackedUnit(
      id = "p9",
      nameAr = "شركة البرق للسطحات",
      nameEn = "Al-Barq Towing Fleet",
      category = LiveFleetCategory.TOW_TRUCK,
      serviceSlug = "towing",
      cityHub = SaudiCityHub.RIYADH,
      districtAr = "حي الورود — الدائري الشمالي",
      districtEn = "Al Wurud — Northern Ring",
      rating = 4.9,
      status = LiveUnitStatus.AVAILABLE,
      vehicleOrBadgeAr = "ونش سحب ثقيل • هـ و ز 7190",
      vehicleOrBadgeEn = "Heavy Tow • HWZ 7190",
      lat = 24.7320,
      lng = 46.6950,
      headingDeg = 270f,
      speedKmh = 48,
      etaMins = 10,
      distanceKm = 2.6,
      routeWaypoints = listOf(
        GeoPoint(24.7250, 46.7220),
        GeoPoint(24.7320, 46.6950),
        GeoPoint(24.7390, 46.6680),
        GeoPoint(24.7560, 46.6450),
      ),
      trail = listOf(GeoPoint(24.7285, 46.7080), GeoPoint(24.7320, 46.6950)),
      routeProgress = 0.35f,
    ),
    LiveTrackedUnit(
      id = "p3",
      nameAr = "فهد السبيعي — سباك معتمد",
      nameEn = "Fahad Al-Subaie — Plumbing",
      category = LiveFleetCategory.MAINTENANCE,
      serviceSlug = "plumbing",
      cityHub = SaudiCityHub.RIYADH,
      districtAr = "حي السليمانية، الرياض",
      districtEn = "Al Sulaimaniyah, Riyadh",
      rating = 4.9,
      status = LiveUnitStatus.EN_ROUTE,
      vehicleOrBadgeAr = "فان صيانة • ر س ط 2044",
      vehicleOrBadgeEn = "Service Van • RST 2044",
      lat = 24.7215,
      lng = 46.6835,
      headingDeg = 225f,
      speedKmh = 44,
      etaMins = 8,
      distanceKm = 1.2,
      routeWaypoints = listOf(
        GeoPoint(24.7290, 46.7010),
        GeoPoint(24.7215, 46.6835),
        GeoPoint(24.7136, 46.6753),
        GeoPoint(24.7020, 46.6610),
      ),
      trail = listOf(GeoPoint(24.7250, 46.6920), GeoPoint(24.7215, 46.6835)),
      routeProgress = 0.30f,
    ),
    LiveTrackedUnit(
      id = "p7",
      nameAr = "أحمد القحطاني — كهرباء",
      nameEn = "Ahmed Al-Qahtani — Electric",
      category = LiveFleetCategory.MAINTENANCE,
      serviceSlug = "electricity",
      cityHub = SaudiCityHub.RIYADH,
      districtAr = "حي العليا، الرياض",
      districtEn = "Al Olaya, Riyadh",
      rating = 4.9,
      status = LiveUnitStatus.AVAILABLE,
      vehicleOrBadgeAr = "فني طوارئ كهرباء • م ن ق 3318",
      vehicleOrBadgeEn = "Electrical Tech • MNQ 3318",
      lat = 24.7495,
      lng = 46.6520,
      headingDeg = 140f,
      speedKmh = 36,
      etaMins = 11,
      distanceKm = 4.6,
      routeWaypoints = listOf(
        GeoPoint(24.7700, 46.6380),
        GeoPoint(24.7495, 46.6520),
        GeoPoint(24.7280, 46.6680),
        GeoPoint(24.7050, 46.6840),
      ),
      trail = listOf(GeoPoint(24.7590, 46.6445), GeoPoint(24.7495, 46.6520)),
      routeProgress = 0.32f,
    ),
    LiveTrackedUnit(
      id = "p14",
      nameAr = "خبراء التبريد — تكييف",
      nameEn = "Riyadh Cooling Experts — AC",
      category = LiveFleetCategory.MAINTENANCE,
      serviceSlug = "ac",
      cityHub = SaudiCityHub.RIYADH,
      districtAr = "كافد وحي العقيق",
      districtEn = "KAFD & Al Aqiq",
      rating = 4.8,
      status = LiveUnitStatus.ON_JOB,
      vehicleOrBadgeAr = "طاقم تكييف • د ذ ر 9102",
      vehicleOrBadgeEn = "HVAC Crew • DZR 9102",
      lat = 24.7648,
      lng = 46.6408,
      headingDeg = 0f,
      speedKmh = 0,
      etaMins = 14,
      distanceKm = 6.6,
      routeWaypoints = listOf(GeoPoint(24.7648, 46.6408)),
      trail = listOf(GeoPoint(24.7648, 46.6408)),
    ),

    // Jeddah — Red Sea Corridor
    LiveTrackedUnit(
      id = "jed_tow_1",
      nameAr = "سطحة الكورنيش السريعة",
      nameEn = "Jeddah Corniche Tow",
      category = LiveFleetCategory.TOW_TRUCK,
      serviceSlug = "towing",
      cityHub = SaudiCityHub.JEDDAH,
      districtAr = "طريق المدينة المنورة، جدة",
      districtEn = "Madinah Rd, Jeddah",
      rating = 4.9,
      status = LiveUnitStatus.EN_ROUTE,
      vehicleOrBadgeAr = "سطحة فل داون • ج د ه 6012",
      vehicleOrBadgeEn = "Full-Down Tow • JDH 6012",
      lat = 21.5610,
      lng = 39.1820,
      headingDeg = 185f,
      speedKmh = 58,
      etaMins = 9,
      distanceKm = 2.4,
      routeWaypoints = listOf(
        GeoPoint(21.6180, 39.1700),
        GeoPoint(21.5610, 39.1820),
        GeoPoint(21.5292, 39.1611),
        GeoPoint(21.4880, 39.1880),
      ),
      trail = listOf(GeoPoint(21.5860, 39.1765), GeoPoint(21.5610, 39.1820)),
      routeProgress = 0.42f,
    ),
    LiveTrackedUnit(
      id = "jed_tech_1",
      nameAr = "فريق أبحر للصيانة والتكييف",
      nameEn = "Obhur AC & Home Care",
      category = LiveFleetCategory.MAINTENANCE,
      serviceSlug = "ac",
      cityHub = SaudiCityHub.JEDDAH,
      districtAr = "حي الحمراء، جدة",
      districtEn = "Al Hamra, Jeddah",
      rating = 4.8,
      status = LiveUnitStatus.AVAILABLE,
      vehicleOrBadgeAr = "فني تبريد وكهرباء • س ع د 5523",
      vehicleOrBadgeEn = "AC & Power Tech • SAD 5523",
      lat = 21.5292,
      lng = 39.1611,
      headingDeg = 10f,
      speedKmh = 39,
      etaMins = 11,
      distanceKm = 3.1,
      routeWaypoints = listOf(
        GeoPoint(21.5150, 39.1690),
        GeoPoint(21.5292, 39.1611),
        GeoPoint(21.5720, 39.1460),
      ),
      trail = listOf(GeoPoint(21.5210, 39.1650), GeoPoint(21.5292, 39.1611)),
      routeProgress = 0.28f,
    ),

    // Dammam & Khobar — Eastern Province
    LiveTrackedUnit(
      id = "eas_tow_1",
      nameAr = "سطحة الشرقية — الجسر",
      nameEn = "Eastern Causeway Tow",
      category = LiveFleetCategory.TOW_TRUCK,
      serviceSlug = "towing",
      cityHub = SaudiCityHub.EASTERN,
      districtAr = "كورنيش الخبر، الشرقية",
      districtEn = "Khobar Corniche, Eastern",
      rating = 4.9,
      status = LiveUnitStatus.EN_ROUTE,
      vehicleOrBadgeAr = "سطحة مزدوجة • ش ر ق 8814",
      vehicleOrBadgeEn = "Twin Flatbed • SHQ 8814",
      lat = 26.2886,
      lng = 50.2083,
      headingDeg = 315f,
      speedKmh = 66,
      etaMins = 8,
      distanceKm = 3.8,
      routeWaypoints = listOf(
        GeoPoint(26.2560, 50.2190),
        GeoPoint(26.2886, 50.2083),
        GeoPoint(26.3420, 50.1550),
        GeoPoint(26.3927, 50.0970),
      ),
      trail = listOf(GeoPoint(26.2720, 50.2130), GeoPoint(26.2886, 50.2083)),
      routeProgress = 0.26f,
    ),
    LiveTrackedUnit(
      id = "eas_tech_1",
      nameAr = "صيانة الدمام السريعة",
      nameEn = "Dammam Rapid Maintenance",
      category = LiveFleetCategory.MAINTENANCE,
      serviceSlug = "electricity",
      cityHub = SaudiCityHub.EASTERN,
      districtAr = "الفيصلية، الدمام",
      districtEn = "Al Faisaliyah, Dammam",
      rating = 4.7,
      status = LiveUnitStatus.AVAILABLE,
      vehicleOrBadgeAr = "صيانة منزلية • د م م 1420",
      vehicleOrBadgeEn = "Home Repair Van • DMM 1420",
      lat = 26.3927,
      lng = 50.0970,
      headingDeg = 120f,
      speedKmh = 35,
      etaMins = 12,
      distanceKm = 2.9,
      routeWaypoints = listOf(
        GeoPoint(26.4180, 50.0780),
        GeoPoint(26.3927, 50.0970),
        GeoPoint(26.3650, 50.1280),
      ),
      trail = listOf(GeoPoint(26.4050, 50.0880), GeoPoint(26.3927, 50.0970)),
      routeProgress = 0.45f,
    ),

    // Makkah
    LiveTrackedUnit(
      id = "mkh_tow_1",
      nameAr = "سطحة الحرم والعزيزية",
      nameEn = "Makkah Aziziyah Tow",
      category = LiveFleetCategory.TOW_TRUCK,
      serviceSlug = "towing",
      cityHub = SaudiCityHub.MAKKAH,
      districtAr = "العزيزية — الدائري الثالث",
      districtEn = "Al Aziziyah — 3rd Ring Rd",
      rating = 4.9,
      status = LiveUnitStatus.AVAILABLE,
      vehicleOrBadgeAr = "سطحة هيدروليك • م ك ه 9021",
      vehicleOrBadgeEn = "Hydraulic Tow • MKH 9021",
      lat = 21.4048,
      lng = 39.8579,
      headingDeg = 55f,
      speedKmh = 46,
      etaMins = 9,
      distanceKm = 2.1,
      routeWaypoints = listOf(
        GeoPoint(21.3890, 39.8450),
        GeoPoint(21.4048, 39.8579),
        GeoPoint(21.4410, 39.8990),
      ),
      trail = listOf(GeoPoint(21.3960, 39.8510), GeoPoint(21.4048, 39.8579)),
      routeProgress = 0.30f,
    ),

    // Madinah
    LiveTrackedUnit(
      id = "mdn_tech_1",
      nameAr = "نور طيبة للصيانة الشاملة",
      nameEn = "Madinah Rapid Tech Crew",
      category = LiveFleetCategory.MAINTENANCE,
      serviceSlug = "plumbing",
      cityHub = SaudiCityHub.MADINAH,
      districtAr = "طريق الملك عبدالله، المدينة",
      districtEn = "King Abdullah Rd, Madinah",
      rating = 4.8,
      status = LiveUnitStatus.EN_ROUTE,
      vehicleOrBadgeAr = "فني سباكة وكهرباء • م د ن 4401",
      vehicleOrBadgeEn = "Plumbing & Power • MDN 4401",
      lat = 24.4780,
      lng = 39.6120,
      headingDeg = 90f,
      speedKmh = 41,
      etaMins = 10,
      distanceKm = 1.9,
      routeWaypoints = listOf(
        GeoPoint(24.4690, 39.5890),
        GeoPoint(24.4780, 39.6120),
        GeoPoint(24.4870, 39.6440),
      ),
      trail = listOf(GeoPoint(24.4730, 39.5990), GeoPoint(24.4780, 39.6120)),
      routeProgress = 0.38f,
    ),
  )
}
