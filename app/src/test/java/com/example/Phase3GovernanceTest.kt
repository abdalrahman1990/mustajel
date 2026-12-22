package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MostajelDatabase
import com.example.data.repository.AdminRbacRole
import com.example.data.repository.MostajelGovernanceRepository
import com.example.data.repository.OtpRateLimiter
import com.example.ui.model.MostajelPhase2State
import com.example.ui.model.ProviderStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Phase3GovernanceTest {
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
  fun `otp rate limiter enforces saudi normalization 3 per 10min window and 5-attempt lockout`() {
    var nowMillis = 1_000_000L
    val limiter = OtpRateLimiter(clockMillis = { nowMillis })

    assertEquals("+966551234567", limiter.normalizeSaudiPhone("055 123 4567"))
    assertEquals("+966551234567", limiter.normalizeSaudiPhone("551234567"))
    assertEquals(null, limiter.normalizeSaudiPhone("1234"))

    val r1 = limiter.requestOtp("055 123 4567") { "111222" }
    val r2 = limiter.requestOtp("55 123 4567") { "333444" }
    val r3 = limiter.requestOtp("+966551234567") { "555666" }
    val r4 = limiter.requestOtp("0551234567") { "777888" }

    assertTrue(r1 is OtpRateLimiter.SendResult.Sent)
    assertTrue(r2 is OtpRateLimiter.SendResult.Sent)
    assertTrue(r3 is OtpRateLimiter.SendResult.Sent)
    assertTrue(r4 is OtpRateLimiter.SendResult.RateLimited)

    // Advance past 10-minute window -> allowed again
    nowMillis += OtpRateLimiter.WINDOW_MS + 1_000L
    val r5 = limiter.requestOtp("0551234567") { "999000" }
    assertTrue(r5 is OtpRateLimiter.SendResult.Sent)

    // 5 wrong attempts triggers lockout
    repeat(4) {
      val failed = limiter.verifyOtp("0551234567", "000000")
      assertTrue(failed is OtpRateLimiter.VerifyResult.Failed)
    }
    val locked = limiter.verifyOtp("0551234567", "000000")
    assertTrue(locked is OtpRateLimiter.VerifyResult.Locked)
  }

  @Test
  fun `rbac blocks support from approvals catalog disputes and settings`() = runTest {
    repository.ensureSeeded()

    val approveDenied = repository.decideProvider("p1", ProviderStatus.APPROVED, "", AdminRbacRole.SUPPORT)
    assertFalse(approveDenied.success)

    val toggleDenied = repository.toggleService("laundry", AdminRbacRole.SUPPORT)
    assertFalse(toggleDenied.success)

    val disputeDenied = repository.resolveDispute("d1", 45, "ok", AdminRbacRole.SUPPORT)
    assertFalse(disputeDenied.success)

    val settingsDenied = repository.updatePlatformSettings(12, 15, 45, AdminRbacRole.OPS_REVIEWER)
    assertFalse(settingsDenied.success)

    val settingsAllowed = repository.updatePlatformSettings(12, 15, 45, AdminRbacRole.FINANCE)
    assertTrue(settingsAllowed.success)
    val saved = db.platformSettingsDao().getOnce()
    assertNotNull(saved)
    assertEquals(12, saved?.commissionPct)
    assertEquals(15, saved?.slaLateCreditPct)
    assertEquals(45, saved?.dispatchWaveSeconds)
  }

  @Test
  fun `provider approval lifecycle requires note on needs info and updates customer visibility`() = runTest {
    repository.ensureSeeded()

    val missingNote = repository.decideProvider("p1", ProviderStatus.NEEDS_INFO, "   ", AdminRbacRole.OPS_REVIEWER)
    assertFalse(missingNote.success)

    val needsInfoOk = repository.decideProvider("p1", ProviderStatus.NEEDS_INFO, "أرفق السجل التجاري", AdminRbacRole.OPS_REVIEWER)
    assertTrue(needsInfoOk.success)

    val beforeApprove = MostajelPhase2State(
      selectedServiceSlug = "plumbing",
      providerApplications = repository.providersFlow.first(),
    ).sortedProvidersForSelectedService()
    assertFalse(beforeApprove.any { it.id == "p1" })

    val approved = repository.decideProvider("p1", ProviderStatus.APPROVED, "", AdminRbacRole.OPS_REVIEWER)
    assertTrue(approved.success)

    val afterApprove = MostajelPhase2State(
      selectedServiceSlug = "plumbing",
      providerApplications = repository.providersFlow.first(),
    ).sortedProvidersForSelectedService()
    assertTrue(afterApprove.any { it.id == "p1" })

    val logs = repository.auditLogsFlow.first()
    assertTrue(logs.any { it.actionEn.contains("Rawaie Maintenance Est.") && it.role == "OPS_REVIEWER" })
  }

  @Test
  fun `dynamic service toggle and creation persist in room`() = runTest {
    repository.ensureSeeded()

    val laundryToggle = repository.toggleService("laundry", AdminRbacRole.SUPER_ADMIN)
    assertTrue(laundryToggle.success)

    val created = repository.createService(
      nameAr = "كاميرات مراقبة",
      nameEn = "CCTV Install",
      baseFeeSar = 160,
      perKmSar = 0,
      commissionPct = 14,
      requiresDropoff = false,
      requiresLaundryBag = false,
      actorRole = AdminRbacRole.OPS_REVIEWER,
    )
    assertTrue(created.success)

    val services = repository.servicesFlow.first()
    assertTrue(services.first { it.slug == "laundry" }.isActive)
    assertTrue(services.any { it.slug == "cctv_install" && it.isActive && it.baseFeeSar == 160 })
  }

  @Test
  fun `dispute settlement resolves dispute and credits wallet balance`() = runTest {
    repository.ensureSeeded()
    val startBalance = repository.walletBalanceFlow.first()

    val res = repository.resolveDispute("d1", 45, "تسوية فرق المسافة", AdminRbacRole.FINANCE)
    assertTrue(res.success)

    val endBalance = repository.walletBalanceFlow.first()
    assertEquals(startBalance + 45.0, endBalance, 0.01)

    val disputes = repository.disputesFlow.first()
    assertTrue(disputes.first { it.id == "d1" }.isResolved)

    val txs = repository.walletTransactionsFlow.first()
    assertTrue(txs.any { it.amountSar == "+45" && it.isCredit })
  }

  @Test
  fun `mysql schema asset is bundled with spatial srid 4326 index`() {
    val sql = MostajelGovernanceRepository.loadMysqlSchemaPreview(context)
    assertTrue(sql.contains("CREATE TABLE users"))
    assertTrue(sql.contains("SRID 4326"))
    assertTrue(sql.contains("SPATIAL INDEX"))
    assertTrue(sql.contains("provider_locations"))
  }
}
