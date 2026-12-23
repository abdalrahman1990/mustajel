package com.example

import com.example.data.remote.ActiveProviderTelemetryRemoteDto
import com.example.domain.LiveFleetCategory
import com.example.domain.LiveSaudiFleetEngine
import com.example.domain.LiveUnitStatus
import com.example.domain.SaudiCityHub
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveSaudiFleetEngineTest {

  @Test
  fun seedFleetCoversAllSaudiHubsAndCategories() {
    val units = LiveSaudiFleetEngine.seedSaudiFleet(activeOrderCode = "MSJ-9482")
    assertTrue(units.size >= 10)
    assertTrue(units.any { it.category == LiveFleetCategory.TOW_TRUCK })
    assertTrue(units.any { it.category == LiveFleetCategory.MAINTENANCE })

    val hubs = units.map { it.cityHub }.toSet()
    assertTrue(hubs.contains(SaudiCityHub.RIYADH))
    assertTrue(hubs.contains(SaudiCityHub.JEDDAH))
    assertTrue(hubs.contains(SaudiCityHub.EASTERN))
    assertTrue(hubs.contains(SaudiCityHub.MAKKAH))
    assertTrue(hubs.contains(SaudiCityHub.MADINAH))
    assertEquals("MSJ-9482", units.first().assignedOrderCode)
  }

  @Test
  fun filterAndEnrichFiltersByCategoryAndCityHub() {
    val units = LiveSaudiFleetEngine.seedSaudiFleet(activeOrderCode = "MSJ-9482")
    val riyadhTow = LiveSaudiFleetEngine.filterAndEnrich(
      units = units,
      category = LiveFleetCategory.TOW_TRUCK,
      cityHub = SaudiCityHub.RIYADH,
      customerLat = 24.7136,
      customerLng = 46.6753,
    )
    assertTrue(riyadhTow.isNotEmpty())
    assertTrue(riyadhTow.all { it.category == LiveFleetCategory.TOW_TRUCK && it.cityHub == SaudiCityHub.RIYADH })
    assertEquals("MSJ-9482", riyadhTow.first().assignedOrderCode)
  }

  @Test
  fun computeBearingReturnsExpectedCardinalDirections() {
    val north = LiveSaudiFleetEngine.computeBearingDeg(24.7, 46.6, 24.8, 46.6)
    val east = LiveSaudiFleetEngine.computeBearingDeg(24.7, 46.6, 24.7, 46.7)
    val south = LiveSaudiFleetEngine.computeBearingDeg(24.8, 46.6, 24.7, 46.6)
    val west = LiveSaudiFleetEngine.computeBearingDeg(24.7, 46.7, 24.7, 46.6)

    assertTrue("Expected ~0°, got $north", north < 2f || north > 358f)
    assertTrue("Expected ~90°, got $east", east in 88f..92f)
    assertTrue("Expected ~180°, got $south", south in 178f..182f)
    assertTrue("Expected ~270°, got $west", west in 268f..272f)
  }

  @Test
  fun advanceUnitTickMovesEnRouteUnitsAndCapsTrail() {
    var unit = LiveSaudiFleetEngine.seedSaudiFleet().first { it.status == LiveUnitStatus.EN_ROUTE }
    val startLat = unit.lat
    val startLng = unit.lng

    repeat(14) {
      unit = LiveSaudiFleetEngine.advanceUnitTick(unit, stepDelta = 0.08f)
    }

    assertTrue(unit.lat != startLat || unit.lng != startLng)
    assertTrue(unit.trail.size <= 10)
    assertTrue(unit.speedKmh > 0)
  }

  @Test
  fun mapRemoteTelemetryParsesRustDispatchDto() {
    val dto = ActiveProviderTelemetryRemoteDto(
      providerId = 77L,
      displayNameAr = "سطحة النخبة",
      displayNameEn = "Elite Towing KSA",
      providerType = "COMPANY",
      city = "Jeddah",
      regionHub = "JEDDAH",
      operationalStatus = "EN_ROUTE",
      lat = 21.5610,
      lng = 39.1820,
      headingDeg = 180,
      ratingAvg = 4.9,
    )
    val mapped = LiveSaudiFleetEngine.mapRemoteTelemetry(dto)
    assertEquals("live_77", mapped.id)
    assertEquals(LiveFleetCategory.TOW_TRUCK, mapped.category)
    assertEquals(SaudiCityHub.JEDDAH, mapped.cityHub)
    assertEquals(LiveUnitStatus.EN_ROUTE, mapped.status)
    assertEquals(180f, mapped.headingDeg, 0.01f)
  }
}
