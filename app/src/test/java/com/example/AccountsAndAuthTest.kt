package com.example

import android.content.Context
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AccountType
import com.example.data.local.MostajelDatabase
import com.example.data.repository.AdminRbacRole
import com.example.data.repository.MostajelGovernanceRepository
import com.example.data.repository.OtpRateLimiter
import com.example.ui.model.ProviderStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AccountsAndAuthTest {

  private lateinit var context: Context
  private lateinit var db: MostajelDatabase
  private lateinit var repository: MostajelGovernanceRepository

  private val composeRule = createAndroidComposeRule<MainActivity>()

  @get:Rule
  val ruleChain: RuleChain = RuleChain.outerRule(SkipOnboardingRule()).around(composeRule)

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
    MostajelDatabase.resetForTests()
  }

  private fun waitForTag(tag: String, timeoutMillis: Long = 5_000L) {
    try {
      composeRule.waitUntil(timeoutMillis = timeoutMillis) {
        composeRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
      }
    } catch (t: Throwable) {
      val tree = runCatching { composeRule.onRoot(useUnmergedTree = true).printToString() }.getOrElse { it.toString() }
      throw AssertionError("Timed out waiting for tag '$tag'. Semantics tree:\n$tree", t)
    }
  }

  private fun scrollLazyToTag(tag: String) {
    val lists = composeRule.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(SemanticsActions.ScrollToIndex))
    if (lists.fetchSemanticsNodes().isNotEmpty()) {
      runCatching { lists.onFirst().performScrollToNode(hasTestTag(tag)) }
    }
    waitForTag(tag)
  }

  @Test
  fun `v2 mysql migration script defines client_profiles auth_sessions and account_authorizations`() {
    val sql = context.assets.open("mysql/V2__mostajel_accounts_auth.sql").bufferedReader().use { it.readText() }
    assertTrue(sql.contains("CREATE TABLE IF NOT EXISTS client_profiles"))
    assertTrue(sql.contains("CREATE TABLE IF NOT EXISTS auth_sessions"))
    assertTrue(sql.contains("CREATE TABLE IF NOT EXISTS account_authorizations"))
    assertTrue(sql.contains("can_book_orders"))
    assertTrue(sql.contains("can_accept_jobs"))
  }

  @Test
  fun `register client and provider accounts enforce role authorization until admin approval`() = runTest {
    repository.ensureSeeded()
    val limiter = OtpRateLimiter()

    // 1. Register Client Account -> immediately authorized to book orders
    val clientOtp = limiter.requestOtp("0551112233") as OtpRateLimiter.SendResult.Sent
    val clientRes = repository.registerClientAccount(
      fullName = "سلمان الدوسري",
      phoneRaw = "0551112233",
      email = "salman@example.sa",
      city = "Riyadh",
      otpCode = clientOtp.devPreviewCode,
      otpRateLimiter = limiter,
    )
    assertTrue(clientRes.success)
    assertNotNull(clientRes.account)
    val createdClient = clientRes.account!!
    assertEquals(AccountType.CLIENT, createdClient.accountType)
    assertTrue(createdClient.canBookOrders)
    assertFalse(createdClient.canAcceptJobs)

    // 2. Register Provider Account -> starts UNDER_REVIEW and cannot accept jobs yet
    val provOtp = limiter.requestOtp("0504445566") as OtpRateLimiter.SendResult.Sent
    val provRes = repository.registerProviderAccount(
      fullName = "عبدالله الحربي",
      displayNameAr = "مؤسسة الأفق للصيانة",
      displayNameEn = "Al-Ofoq Maintenance Est.",
      phoneRaw = "0504445566",
      isCompany = true,
      city = "Jeddah",
      serviceSlugs = listOf("plumbing", "electricity"),
      basePriceSar = 110,
      etaMins = 12,
      commercialRegNo = "1010456789",
      kycDocRefs = listOf("cr_license.pdf", "owner_id.jpg"),
      otpCode = provOtp.devPreviewCode,
      otpRateLimiter = limiter,
    )
    assertTrue(provRes.success)
    val provAccount = provRes.account!!
    assertEquals(AccountType.PROVIDER, provAccount.accountType)
    assertEquals(ProviderStatus.UNDER_REVIEW, provAccount.providerApprovalStatus)
    assertFalse(provAccount.canAcceptJobs)
    assertNotNull(provAccount.linkedProviderId)

    // 3. Admin approves provider -> linked Provider account authorization automatically unlocks
    val approveRes = repository.decideProvider(
      providerId = provAccount.linkedProviderId!!,
      decision = ProviderStatus.APPROVED,
      note = "Verified for React Admin test",
      actorRole = AdminRbacRole.SUPER_ADMIN,
    )
    assertTrue(approveRes.success)

    val refreshedActive = repository.activeAccountFlow.first()
    assertNotNull(refreshedActive)
    assertEquals(ProviderStatus.APPROVED, refreshedActive!!.providerApprovalStatus)
    assertTrue(refreshedActive.canAcceptJobs)

    // 4. Sign out clears active session
    val signOutRes = repository.signOutSession()
    assertTrue(signOutRes.success)
    assertNull(repository.activeAccountFlow.first())
  }

  @Test
  fun `ui flow creates client account and provider account and enforces sign-out authorization gate`() {
    composeRule.waitForIdle()

    // Switch to English for readable assertions
    waitForTag("btn_toggle_lang")
    composeRule.onNodeWithTag("btn_toggle_lang").performClick()
    composeRule.waitForIdle()

    // Open Accounts & Authorization Center from top header
    waitForTag("btn_open_account_center")
    composeRule.onNodeWithTag("btn_open_account_center").performClick()
    waitForTag("card_active_account_auth")

    // Sign out first to verify authorization gate blocks unauthenticated order placement
    waitForTag("btn_sign_out")
    composeRule.onNodeWithTag("btn_sign_out").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("No Active Authorized Session", substring = true)
        .fetchSemanticsNodes().isNotEmpty()
    }

    // Create a new Client Account with OTP verification
    scrollLazyToTag("input_client_name")
    composeRule.onNodeWithTag("input_client_name").performTextInput("Tariq Al-Mansoor")
    scrollLazyToTag("otp_phone_input")
    composeRule.onNodeWithTag("otp_phone_input").performTextClearance()
    composeRule.onNodeWithTag("otp_phone_input").performTextInput("559876543")
    scrollLazyToTag("btn_send_otp")
    composeRule.onNodeWithTag("btn_send_otp").performClick()
    scrollLazyToTag("btn_register_client_submit")
    composeRule.onNodeWithTag("btn_register_client_submit").performClick()

    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("Client account (Tariq Al-Mansoor)", substring = true)
        .fetchSemanticsNodes().isNotEmpty()
    }

    // Now switch to Provider Account tab and register a new Provider Account
    scrollLazyToTag("tab_register_provider")
    composeRule.onNodeWithTag("tab_register_provider").performClick()
    scrollLazyToTag("input_provider_owner_name")
    composeRule.onNodeWithTag("input_provider_owner_name").performTextInput("Nasser Al-Zahrani")
    scrollLazyToTag("otp_phone_input")
    composeRule.onNodeWithTag("otp_phone_input").performTextClearance()
    composeRule.onNodeWithTag("otp_phone_input").performTextInput("503332211")
    scrollLazyToTag("btn_send_otp")
    composeRule.onNodeWithTag("btn_send_otp").performClick()
    scrollLazyToTag("btn_register_provider_submit")
    composeRule.onNodeWithTag("btn_register_provider_submit").performClick()

    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("Provider account", substring = true)
        .fetchSemanticsNodes().isNotEmpty()
    }
    scrollLazyToTag("card_active_account_auth")
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("Under Review", substring = true)
        .fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onAllNodesWithText("Under Review", substring = true).onFirst().assertIsDisplayed()
  }

  @Test
  fun `account driven routing shows only customer home for client and provider home for provider`() {
    composeRule.waitForIdle()

    // Logged in as Client by default -> Customer Home visible, no role switcher bar or admin
    waitForTag("fab_quick_order")
    composeRule.onNodeWithTag("fab_quick_order").assertIsDisplayed()
    assertTrue(composeRule.onAllNodesWithTag("role_tab_admin", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
    assertTrue(composeRule.onAllNodesWithTag("role_tab_provider", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())

    // Switch to Provider account -> automatically routed to Provider Home only
    waitForTag("btn_open_account_center")
    composeRule.onNodeWithTag("btn_open_account_center").performClick()
    waitForTag("tab_account_signin")
    composeRule.onNodeWithTag("tab_account_signin").performClick()
    scrollLazyToTag("btn_switch_account_acc_provider_default")
    composeRule.onNodeWithTag("btn_switch_account_acc_provider_default").performClick()

    waitForTag("switch_provider_online")
    composeRule.onNodeWithTag("switch_provider_online").assertIsDisplayed()
    waitForTag("fab_provider_active_job")
    assertTrue(composeRule.onAllNodesWithTag("fab_quick_order", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())

    // Switch back to Client account -> automatically routed to Customer Home only
    composeRule.onNodeWithTag("btn_open_account_center").performClick()
    waitForTag("tab_account_signin")
    composeRule.onNodeWithTag("tab_account_signin").performClick()
    scrollLazyToTag("btn_switch_account_acc_client_default")
    composeRule.onNodeWithTag("btn_switch_account_acc_client_default").performClick()

    waitForTag("fab_quick_order")
    composeRule.onNodeWithTag("fab_quick_order").assertIsDisplayed()
    assertTrue(composeRule.onAllNodesWithTag("switch_provider_online", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
  }
}
