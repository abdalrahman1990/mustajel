package com.example

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MostajelDatabase
import com.example.data.repository.MostajelGovernanceRepository
import com.example.ui.model.MostajelPhase2ViewModel
import com.example.ui.navigation.MostajelRoutes
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class RatingBottomSheetTest {

  private val composeRule = createAndroidComposeRule<MainActivity>()

  @get:Rule
  val ruleChain: RuleChain = RuleChain.outerRule(SkipOnboardingRule()).around(composeRule)

  @After
  fun tearDown() {
    MostajelDatabase.resetForTests()
  }

  private val isLazyList = SemanticsMatcher.keyIsDefined(SemanticsActions.ScrollToIndex)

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

  private fun scrollToTagIfNeeded(tag: String) {
    if (composeRule.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isEmpty()) {
      val lazyLists = composeRule.onAllNodes(isLazyList)
      if (lazyLists.fetchSemanticsNodes().isNotEmpty()) {
        runCatching {
          lazyLists.onFirst().performScrollToNode(hasTestTag(tag))
        }
      }
    }
    waitForTag(tag)
  }

  @Test
  fun `repository persists and updates order ratings recalculates provider rating and writes audit log`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, MostajelDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = MostajelGovernanceRepository(db = db, api = null)
      repo.ensureSeeded()

      val invalid = repo.submitOrderRating(
        orderCode = "MSJ-9410",
        providerName = "شركة البرق للسطحات",
        serviceSlug = "towing",
        stars = 0,
        selectedTags = emptyList(),
        comment = "",
        customerName = "خالد العتيبي",
      )
      assertFalse(invalid.success)

      val created = repo.submitOrderRating(
        orderCode = "MSJ-9410",
        providerName = "شركة البرق للسطحات",
        serviceSlug = "towing",
        stars = 4,
        selectedTags = listOf("punctual", "fair_price"),
        comment = "Quick towing arrival and transparent billing",
        customerName = "خالد العتيبي",
      )
      assertTrue(created.success)

      val saved = db.ratingDao().findByOrderCode("MSJ-9410")
      assertNotNull(saved)
      assertEquals(4, saved?.stars)
      assertEquals("Quick towing arrival and transparent billing", saved?.comment)
      assertEquals("p9", saved?.providerId)

      val updated = repo.submitOrderRating(
        orderCode = "MSJ-9410",
        providerName = "شركة البرق للسطحات",
        serviceSlug = "towing",
        stars = 5,
        selectedTags = listOf("punctual", "polite_pro"),
        comment = "Updated: spotless towing experience",
        customerName = "خالد العتيبي",
      )
      assertTrue(updated.success)
      assertEquals(1, db.ratingDao().count())

      val ratingsMap = repo.orderRatingsFlow.first()
      assertEquals(5, ratingsMap["MSJ-9410"]?.stars)
      assertEquals("Updated: spotless towing experience", ratingsMap["MSJ-9410"]?.comment)

      val auditLogs = repo.auditLogsFlow.first()
      assertTrue(auditLogs.any { it.actionEn.contains("MSJ-9410") && it.role == "CUSTOMER" })
    } finally {
      db.close()
    }
  }

  @Test
  fun `customer opens rating bottom sheet from completed order selects stars tags comment and submits`() {
    composeRule.waitForIdle()

    // Switch to English LTR for deterministic assertions
    waitForTag("btn_toggle_lang")
    composeRule.onNodeWithTag("btn_toggle_lang").performClick()
    composeRule.waitForIdle()

    // Open Orders History where MSJ-9410 (COMPLETED) is listed
    waitForTag("bottom_nav_${MostajelRoutes.CU_ORDERS}")
    composeRule.onNodeWithTag("bottom_nav_${MostajelRoutes.CU_ORDERS}").performClick()
    scrollToTagIfNeeded("btn_rate_order_MSJ-9410")

    // Open Rating & Review Bottom Sheet
    composeRule.onNodeWithTag("btn_rate_order_MSJ-9410").performClick()
    waitForTag("rating_bottom_sheet")

    // Select 4 stars, toggle a quick feedback chip, enter a review comment, and submit
    composeRule.onNodeWithTag("rating_star_4").performClick()
    composeRule.onNodeWithTag("rating_tag_punctual").performSemanticsAction(SemanticsActions.OnClick)
    composeRule.onNodeWithTag("rating_feedback_input").performTextInput("Fast arrival and spotless towing")
    composeRule.onNodeWithTag("rating_submit_button").performSemanticsAction(SemanticsActions.OnClick)

    // Sheet closes and submitted review summary renders durably on the order card
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithTag("rating_bottom_sheet", useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
    }
    waitForTag("rating_saved_banner")
    waitForTag("order_rating_summary_MSJ-9410")
    composeRule.onAllNodes(isLazyList).onFirst()
      .performScrollToNode(hasTestTag("order_card_MSJ-9410"))
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("order_rating_summary_MSJ-9410", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText("Fast arrival and spotless towing", substring = true, useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText("4.0", substring = true, useUnmergedTree = true).assertIsDisplayed()
  }

  @Test
  fun `viewmodel submitOrderRating updates state orderRatings and clears pending review banner`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = MostajelPhase2ViewModel(app)
    shadowOf(Looper.getMainLooper()).idle()

    vm.completeCheckoutPayment()
    shadowOf(Looper.getMainLooper()).idle()

    val completed = vm.state.value.activeOrder
    assertEquals(completed.code, vm.state.value.justCompletedOrderCode)

    vm.submitOrderRating(
      order = completed,
      stars = 5,
      selectedTags = listOf("clean_work", "fast_fix"),
      comment = "Fixed the leak cleanly in 20 minutes",
    )
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      shadowOf(Looper.getMainLooper()).idle()
      vm.state.value.orderRatings[completed.code] != null &&
        vm.state.value.justCompletedOrderCode == null
    }

    val saved = vm.state.value.orderRatings[completed.code]
    assertNotNull(saved)
    assertEquals(5, saved?.stars)
    assertEquals(listOf("clean_work", "fast_fix"), saved?.tags)
    assertEquals("Fixed the leak cleanly in 20 minutes", saved?.comment)
    assertEquals(null, vm.state.value.justCompletedOrderCode)
  }
}
