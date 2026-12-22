package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MostajelDatabase
import com.example.data.remote.PaymentGatewayMethod
import com.example.data.remote.PaymentGatewayValidator
import com.example.data.repository.MostajelGovernanceRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class EscrowWalletTest {
  private lateinit var db: MostajelDatabase
  private lateinit var repo: MostajelGovernanceRepository

  @Before
  fun setUp() = runTest {
    MostajelDatabase.resetForTests()
    db = MostajelDatabase.getInstance(ApplicationProvider.getApplicationContext())
    db.seedIfEmpty()
    repo = MostajelGovernanceRepository(db = db, api = null)
  }

  @After
  fun tearDown() {
    db.close()
    MostajelDatabase.resetForTests()
  }

  @Test
  fun `mada validator detects Saudi BIN passes Luhn and masks card number`() {
    // Valid Luhn 16-digit Mada BIN 440647... (check digit 5)
    val res = PaymentGatewayValidator.validateCardInput(
      cardNumber = "4406 4700 0000 0015",
      expiryMmYy = "12/29",
      cvv = "432",
      holderName = "Khaled Al-Otaibi",
    )
    assertTrue("Expected valid Mada card: ${res.errorEn}", res.isValid)
    assertTrue(res.isMadaBin)
    assertEquals("MADA", res.networkLabel)
    assertEquals("•••• •••• •••• 0015", res.maskedPan)

    val expired = PaymentGatewayValidator.validateCardInput(
      cardNumber = "4406 4700 0000 0015",
      expiryMmYy = "01/20",
      cvv = "432",
      holderName = "Khaled Al-Otaibi",
    )
    assertFalse(expired.isValid)

    val badLuhn = PaymentGatewayValidator.validateCardInput(
      cardNumber = "4406 4700 0000 0018",
      expiryMmYy = "12/29",
      cvv = "432",
      holderName = "Khaled Al-Otaibi",
    )
    assertFalse(badLuhn.isValid)
  }

  @Test
  fun `escrow hold release and refund enforce atomic balances and prevent double release`() = runTest {
    val startAcct = repo.walletAccountFlow.first()
    assertEquals(65.0, startAcct.balanceSar, 0.01)

    // Create escrow hold for 200 SAR with 15% fee (30 SAR fee, 170 SAR net) and 50 SAR wallet split
    val holdRes = repo.createOrderEscrowHold(
      orderCode = "MSJ-ESC1",
      serviceNameAr = "السباكة",
      serviceNameEn = "Plumbing",
      providerName = "Fahad Al-Subaie",
      totalSar = 200.0,
      commissionPct = 15,
      walletAppliedSar = 50.0,
      paymentMethod = "MADA",
    )
    assertTrue(holdRes.success)

    val afterHold = repo.walletAccountFlow.first()
    assertEquals(15.0, afterHold.balanceSar, 0.01)
    assertEquals(startAcct.escrowHeldSar + 200.0, afterHold.escrowHeldSar, 0.01)

    // Release escrow -> provider gets 170 SAR net
    val relRes = repo.releaseEscrowHold("MSJ-ESC1")
    assertTrue(relRes.success)
    val afterRelease = repo.walletAccountFlow.first()
    assertEquals(startAcct.escrowHeldSar, afterRelease.escrowHeldSar, 0.01)
    assertEquals(startAcct.providerAvailableSar + 170.0, afterRelease.providerAvailableSar, 0.01)

    // Second release attempt must be rejected
    val doubleRel = repo.releaseEscrowHold("MSJ-ESC1")
    assertFalse(doubleRel.success)

    // Create second hold via Apple Pay and refund it -> returns full amount to available balance
    repo.createOrderEscrowHold(
      orderCode = "MSJ-ESC2",
      serviceNameAr = "سطحة سيارات",
      serviceNameEn = "Car Towing",
      providerName = "Al-Barq Towing",
      totalSar = 150.0,
      commissionPct = 12,
      walletAppliedSar = 0.0,
      paymentMethod = "APPLE_PAY",
    )
    val refRes = repo.refundEscrowHold("MSJ-ESC2")
    assertTrue(refRes.success)
    val afterRefund = repo.walletAccountFlow.first()
    assertEquals(165.0, afterRefund.balanceSar, 0.01)
    assertEquals(startAcct.escrowHeldSar, afterRefund.escrowHeldSar, 0.01)
  }

  @Test
  fun `gateway top up records masked apple pay and mada transactions`() = runTest {
    val startBalance = repo.walletBalanceFlow.first()
    val res = repo.topUpWalletViaGateway(
      amountSar = 100.0,
      method = PaymentGatewayMethod.APPLE_PAY,
      maskedInstrument = "Apple Pay ••••",
      cardNetworkLabel = "APPLE_PAY",
    )
    assertTrue(res.success)
    assertEquals(startBalance + 100.0, repo.walletBalanceFlow.first(), 0.01)
    val txs = repo.walletTransactionsFlow.first()
    assertTrue(txs.any { it.gateway == "APPLE_PAY" && it.amountSar == "+100" })
  }
}
