package com.example

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MostajelDatabase
import com.example.data.repository.MostajelGovernanceRepository
import com.example.domain.DemandZoneCategory
import com.example.domain.GeoCalculator
import com.example.domain.OrderLifecycleEngine
import com.example.domain.RiyadhPlacesCatalog
import com.example.domain.SaudiDemandHeatmapCatalog
import com.example.ui.model.MapScopeMode
import com.example.ui.model.MostajelPhase2ViewModel
import com.example.ui.model.OrderStatus
import com.example.ui.model.QuoteLineItemUi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase4OrderLifecycleTest {
  private lateinit var context: Context
  private lateinit var db: MostajelDatabase
  private lateinit var repository: MostajelGovernanceRepository

  @Before
  fun setup() {
    context = ApplicationProvider.getApplicationContext()
    db = Room.inMemoryDatabaseBuilder(context, MostajelDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    repository = MostajelGovernanceRepository(db = db, api = null)
  }

  @After
  fun tearDown() {
    db.close()
  }

  @Test
  fun `geo calculator computes accurate riyadh haversine distance and towing fee range`() {
    val olaya = RiyadhPlacesCatalog.savedPlaces.first { it.id == "home_olaya" }
    val qadsiyah = RiyadhPlacesCatalog.dropoffWorkshops.first { it.id == "ws_qadsiyah" }

    val km = GeoCalculator.haversineKm(olaya.lat, olaya.lng, qadsiyah.lat, qadsiyah.lng)
    // Olaya (~24.7136, 46.6753) to Al Qadisiyah (~24.7810, 46.8140) is ~15.9 km
    assertTrue("Expected ~15.9 km, got $km", km in 14.0..18.0)

    val (minSar, maxSar) = GeoCalculator.calculateTowingRangeSar(
      baseFeeSar = 140,
      perKmSar = 6,
      distanceKm = km,
    )
    assertTrue(minSar > 140)
    assertEquals(minSar + 55, maxSar)
  }

  @Test
  fun `order lifecycle engine enforces pre-work price approval and towing before after photos`() {
    // 1. Plumbing blocked from IN_PROGRESS until priceApproved == true
    val plumbingBlocked = OrderLifecycleEngine.validateTransition(
      currentStatus = OrderStatus.AWAITING_PRICE_APPROVAL,
      targetStatus = OrderStatus.IN_PROGRESS,
      serviceSlug = "plumbing",
      priceApproved = false,
      beforePhotosCount = 0,
      afterPhotosCount = 0,
    )
    assertFalse(plumbingBlocked.allowed)
    assertTrue(plumbingBlocked.reasonEn.contains("approves"))

    val plumbingAllowed = OrderLifecycleEngine.validateTransition(
      currentStatus = OrderStatus.AWAITING_PRICE_APPROVAL,
      targetStatus = OrderStatus.IN_PROGRESS,
      serviceSlug = "plumbing",
      priceApproved = true,
      beforePhotosCount = 0,
      afterPhotosCount = 0,
    )
    assertTrue(plumbingAllowed.allowed)

    // 2. Towing blocked from IN_PROGRESS when beforePhotosCount == 0 even if priceApproved == true
    val towingStartBlocked = OrderLifecycleEngine.validateTransition(
      currentStatus = OrderStatus.AWAITING_PRICE_APPROVAL,
      targetStatus = OrderStatus.IN_PROGRESS,
      serviceSlug = "towing",
      priceApproved = true,
      beforePhotosCount = 0,
      afterPhotosCount = 0,
    )
    assertFalse(towingStartBlocked.allowed)
    assertTrue(towingStartBlocked.reasonEn.contains("Before-Loading"))

    val towingStartAllowed = OrderLifecycleEngine.validateTransition(
      currentStatus = OrderStatus.AWAITING_PRICE_APPROVAL,
      targetStatus = OrderStatus.IN_PROGRESS,
      serviceSlug = "towing",
      priceApproved = true,
      beforePhotosCount = 1,
      afterPhotosCount = 0,
    )
    assertTrue(towingStartAllowed.allowed)

    // 3. Towing blocked from COMPLETED when afterPhotosCount == 0
    val towingCompleteBlocked = OrderLifecycleEngine.validateTransition(
      currentStatus = OrderStatus.IN_PROGRESS,
      targetStatus = OrderStatus.COMPLETED,
      serviceSlug = "towing",
      priceApproved = true,
      beforePhotosCount = 1,
      afterPhotosCount = 0,
    )
    assertFalse(towingCompleteBlocked.allowed)
    assertTrue(towingCompleteBlocked.reasonEn.contains("After-Unloading"))

    val towingCompleteAllowed = OrderLifecycleEngine.validateTransition(
      currentStatus = OrderStatus.IN_PROGRESS,
      targetStatus = OrderStatus.COMPLETED,
      serviceSlug = "towing",
      priceApproved = true,
      beforePhotosCount = 1,
      afterPhotosCount = 1,
    )
    assertTrue(towingCompleteAllowed.allowed)
  }

  @Test
  fun `sla late credit and checkout vat wallet split breakdown compute accurately`() {
    val credit = OrderLifecycleEngine.computeSlaLateCreditSar(finalTotalSar = 220, slaCreditPct = 10)
    assertEquals(22.0, credit, 0.01)

    // With wallet applied (wallet 65 SAR on 230 SAR total with 15% VAT -> subtotal 200, vat 30)
    val withWallet = OrderLifecycleEngine.computeCheckoutBreakdown(
      grossTotalSar = 230,
      vatPct = 15,
      walletBalanceSar = 65.0,
      useWallet = true,
    )
    assertEquals(200, withWallet.subtotalBeforeVatSar)
    assertEquals(30, withWallet.vatSar)
    assertEquals(65.0, withWallet.walletAppliedSar, 0.01)
    assertEquals(165.0, withWallet.remainingGatewayDueSar, 0.01)

    // Wallet balance exceeding total should cap wallet deduction at grossTotalSar
    val cappedWallet = OrderLifecycleEngine.computeCheckoutBreakdown(
      grossTotalSar = 115,
      vatPct = 15,
      walletBalanceSar = 500.0,
      useWallet = true,
    )
    assertEquals(115.0, cappedWallet.walletAppliedSar, 0.01)
    assertEquals(0.0, cappedWallet.remainingGatewayDueSar, 0.01)

    // Without wallet applied
    val withoutWallet = OrderLifecycleEngine.computeCheckoutBreakdown(
      grossTotalSar = 230,
      vatPct = 15,
      walletBalanceSar = 65.0,
      useWallet = false,
    )
    assertEquals(0.0, withoutWallet.walletAppliedSar, 0.01)
    assertEquals(230.0, withoutWallet.remainingGatewayDueSar, 0.01)
  }

  @Test
  fun `repository persists wallet topup split deduction and customer quote dispute`() = runTest {
    repository.ensureSeeded()
    val initialBalance = repository.walletBalanceFlow.first()
    assertEquals(65.0, initialBalance, 0.01)

    repository.recordWalletTopUp(100.0)
    assertEquals(165.0, repository.walletBalanceFlow.first(), 0.01)

    repository.recordWalletPaymentDeduction(orderCode = "MSJ-9601", usedBalanceSar = 50.0)
    assertEquals(115.0, repository.walletBalanceFlow.first(), 0.01)

    val txs = repository.walletTransactionsFlow.first()
    assertTrue(txs.any { it.amountSar == "+100" && it.isCredit })
    assertTrue(txs.any { it.amountSar == "-50" && !it.isCredit })

    repository.openCustomerDispute(
      orderCode = "MSJ-9601",
      customerName = "خالد العتيبي",
      providerName = "شركة البرق للسطحات",
      reasonAr = "السعر أعلى من النطاق المتفق عليه",
      reasonEn = "Disputed quote: Price above agreed estimate",
      amountSar = 320,
    )

    val disputes = repository.disputesFlow.first()
    assertTrue(disputes.any { it.orderCode == "MSJ-9601" && !it.isResolved && it.amountSar == 320 })

    val logs = repository.auditLogsFlow.first()
    assertTrue(logs.any { it.actionEn.contains("MSJ-9601") && it.role == "CUSTOMER" })
  }

  @Test
  fun `viewmodel end to end towing order lifecycle enforces gates and completes checkout`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = MostajelPhase2ViewModel(app)
    shadowOf(Looper.getMainLooper()).idle()

    // 1. Select Towing and KAFD -> Al Qadisiyah route
    vm.selectService("towing")
    val kafd = RiyadhPlacesCatalog.savedPlaces.first { it.id == "work_kafd" }
    val qadsiyah = RiyadhPlacesCatalog.dropoffWorkshops.first { it.id == "ws_qadsiyah" }
    vm.selectPickupPlace(kafd)
    vm.selectDropoffWorkshop(qadsiyah)

    val afterRoute = vm.state.value
    assertEquals("towing", afterRoute.selectedServiceSlug)
    assertNotNull(afterRoute.activeOrder.distanceKm)
    assertTrue((afterRoute.activeOrder.distanceKm ?: 0.0) > 10.0)

    // 2. Place order & expand dispatch wave radius
    vm.placeOrderNow()
    assertEquals(OrderStatus.NEW, vm.state.value.activeOrder.status)
    assertEquals(3, vm.state.value.activeOrder.radiusKm)
    assertEquals(1, vm.state.value.matchingWave)

    vm.widenSearchRadius()
    assertEquals(6, vm.state.value.activeOrder.radiusKm)
    assertEquals(2, vm.state.value.matchingWave)

    // 3. Dispatch & quote submission
    vm.advanceOrderStatus(OrderStatus.ON_THE_WAY)
    assertEquals(OrderStatus.ON_THE_WAY, vm.state.value.activeOrder.status)

    vm.submitItemizedQuote(
      listOf(
        QuoteLineItemUi("رسوم السحب الأساسية", "Base Towing Fee", 140),
        QuoteLineItemUi("رسوم المسافة الإضافية", "Distance Surcharge", 60),
      ),
    )
    assertEquals(OrderStatus.AWAITING_PRICE_APPROVAL, vm.state.value.activeOrder.status)
    assertEquals(230, vm.state.value.activeOrder.finalTotalSar) // 200 + 15% VAT (30)
    assertFalse(vm.state.value.priceApproved)

    // 4. Attempting IN_PROGRESS before quote approval is blocked
    vm.advanceOrderStatus(OrderStatus.IN_PROGRESS)
    assertNotNull(vm.state.value.jobGateErrorEn)
    assertEquals(OrderStatus.AWAITING_PRICE_APPROVAL, vm.state.value.activeOrder.status)

    // 5. Approve final quote -> enters IN_PROGRESS; then verify COMPLETED is blocked until After-Unloading photo
    vm.approveFinalQuote()
    assertTrue(vm.state.value.priceApproved)
    assertEquals(OrderStatus.IN_PROGRESS, vm.state.value.activeOrder.status)

    vm.advanceOrderStatus(OrderStatus.COMPLETED)
    assertNotNull(vm.state.value.jobGateErrorEn)
    assertEquals(OrderStatus.IN_PROGRESS, vm.state.value.activeOrder.status)

    // 6. Add Before & After towing photos via Photo Picker state
    vm.addTowingBeforePhoto("content://media/picker/before_01.jpg")
    vm.addTowingAfterPhoto("content://media/picker/after_01.jpg")
    assertEquals(1, vm.state.value.activeOrder.beforePhotosCount)
    assertEquals(1, vm.state.value.activeOrder.afterPhotosCount)

    vm.advanceOrderStatus(OrderStatus.COMPLETED)
    assertNull(vm.state.value.jobGateErrorEn)
    assertEquals(OrderStatus.COMPLETED, vm.state.value.activeOrder.status)

    // 7. Complete checkout payment -> updates history & provider weekly gross
    val grossBefore = vm.state.value.providerWeeklyGrossSar
    val orderCode = vm.state.value.activeOrder.code
    vm.completeCheckoutPayment()
    shadowOf(Looper.getMainLooper()).idle()

    val finalState = vm.state.value
    assertEquals(grossBefore + 230, finalState.providerWeeklyGrossSar)
    assertEquals(orderCode, finalState.orderHistory.first().code)
    assertEquals(OrderStatus.COMPLETED, finalState.orderHistory.first().status)
  }

  @Test
  fun `multi method provider search recalculates live distance eta filters by radius and keyword`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = MostajelPhase2ViewModel(app)
    shadowOf(Looper.getMainLooper()).idle()

    vm.selectService("plumbing")
    val olayaProviders = vm.state.value.sortedProvidersForSelectedService()
    assertTrue(olayaProviders.any { it.id == "p3" })
    assertTrue(olayaProviders.any { it.id == "p12" })

    // Restricting radius to 3 km excludes p12 (~5.2 km from Al Olaya)
    vm.setProviderSearchRadiusKm(3)
    val within3Km = vm.state.value.sortedProvidersForSelectedService()
    assertTrue(within3Km.any { it.id == "p3" })
    assertFalse(within3Km.any { it.id == "p12" })

    // Moving pickup pin to Al Malqa recalculates distances and ETAs dynamically
    val malqa = RiyadhPlacesCatalog.savedPlaces.first { it.id == "malqa" }
    vm.setProviderSearchRadiusKm(25)
    vm.selectPickupPlace(malqa)
    val malqaProviders = vm.state.value.sortedProvidersForSelectedService()
    val fahadFromOlaya = olayaProviders.first { it.id == "p3" }
    val fahadFromMalqa = malqaProviders.first { it.id == "p3" }
    assertTrue(fahadFromMalqa.distanceKm > fahadFromOlaya.distanceKm)
    assertTrue(fahadFromMalqa.estimatedArrivalMins > fahadFromOlaya.estimatedArrivalMins)

    // Searching by Arabic neighborhood/name filters cleanly
    vm.setProviderSearchQuery("السليمانية")
    val queryMatches = vm.state.value.sortedProvidersForSelectedService()
    assertTrue(queryMatches.isNotEmpty())
    assertTrue(queryMatches.all { it.districtAr.contains("السليمانية") || it.nameAr.contains("السليمانية") })
  }

  @Test
  fun `saudi geospatial heatmap catalog filters maintenance and towing zones and computes heat intensity`() {
    val allZones = SaudiDemandHeatmapCatalog.filterZones(DemandZoneCategory.ALL)
    val maintenanceZones = SaudiDemandHeatmapCatalog.filterZones(DemandZoneCategory.MAINTENANCE)
    val towingZones = SaudiDemandHeatmapCatalog.filterZones(DemandZoneCategory.TOWING)

    assertTrue(allZones.size >= 14)
    assertTrue(maintenanceZones.isNotEmpty())
    assertTrue(towingZones.isNotEmpty())
    assertEquals(allZones.size, maintenanceZones.size + towingZones.size)
    assertTrue(allZones.map { it.cityId }.toSet().containsAll(setOf("riyadh", "jeddah", "eastern", "makkah")))

    // Local heat score near Al Olaya Riyadh (high maintenance demand)
    val olayaMaintenanceScore = SaudiDemandHeatmapCatalog.computeLocalHeatScore(
      lat = 24.7136,
      lng = 46.6753,
      category = DemandZoneCategory.MAINTENANCE,
    )
    assertTrue("Expected high Olaya maintenance heat score, got $olayaMaintenanceScore", olayaMaintenanceScore >= 0.85)

    // ViewModel toggles and scope changes update state cleanly
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = MostajelPhase2ViewModel(app)
    shadowOf(Looper.getMainLooper()).idle()

    assertTrue(vm.state.value.heatmapEnabled)
    assertEquals(MapScopeMode.LOCAL, vm.state.value.mapScopeMode)

    vm.toggleHeatmapLayer()
    assertFalse(vm.state.value.heatmapEnabled)

    vm.setHeatmapCategory(DemandZoneCategory.TOWING)
    assertTrue(vm.state.value.heatmapEnabled)
    assertEquals(DemandZoneCategory.TOWING, vm.state.value.heatmapCategory)

    vm.setMapScopeMode(MapScopeMode.SAUDI_ARABIA)
    assertEquals(MapScopeMode.SAUDI_ARABIA, vm.state.value.mapScopeMode)

    vm.selectHeatmapHotspot("jeddah_madinah_rd")
    assertEquals("jeddah_madinah_rd", vm.state.value.selectedHotspotId)
  }

  @Test
  fun `expanded catalog exposes 18 active services each backed by multiple approved providers and clean order sync`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = MostajelPhase2ViewModel(app)
    shadowOf(Looper.getMainLooper()).idle()

    val activeServices = vm.state.value.services.filter { it.isActive }
    assertEquals(18, activeServices.size)

    // Laundry remains configurable (inactive) for admin toggle governance tests
    val laundry = vm.state.value.services.firstOrNull { it.slug == "laundry" }
    assertNotNull(laundry)
    assertFalse(laundry!!.isActive)

    // Every active service has at least 2 approved online providers within Riyadh
    vm.setProviderSearchRadiusKm(25)
    activeServices.forEach { svc ->
      vm.selectService(svc.slug)
      val pros = vm.state.value.sortedProvidersForSelectedService()
      assertTrue(
        "Expected >= 2 approved online providers for '${svc.slug}', found ${pros.size}",
        pros.size >= 2,
      )
      assertEquals(svc.slug, vm.state.value.activeOrder.serviceSlug)
      assertEquals(svc.nameEn, vm.state.value.activeOrder.serviceNameEn)
      assertEquals(pros.first().id, vm.state.value.selectedProviderId)
      assertEquals(pros.first().basePriceSar, vm.state.value.activeOrder.finalTotalSar)
    }
  }
}
