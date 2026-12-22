package com.example

import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.printToString
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MostajelDatabase
import com.example.data.local.OnboardingPreferences
import com.example.ui.model.MostajelPhase2ViewModel
import com.example.ui.navigation.MostajelRoutes
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class FirstInstallOnboardingTest {

  private val composeRule = createAndroidComposeRule<MainActivity>()

  @get:Rule
  val ruleChain: RuleChain = RuleChain.outerRule(ResetOnboardingRule()).around(composeRule)

  @After
  fun tearDown() {
    OnboardingPreferences.setOnboardingCompleted(
      ApplicationProvider.getApplicationContext(),
      false,
    )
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

  @Test
  fun `fresh install displays 3-page onboarding splash walkthrough and persists completion`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertFalse(OnboardingPreferences.isOnboardingCompleted(context))

    waitForTag("onboarding_splash_root")
    composeRule.onNodeWithTag("onboarding_splash_root").assertIsDisplayed()
    waitForTag("onboarding_page_0")

    // Switch Arabic -> English on onboarding screen
    composeRule.onNodeWithTag("btn_onboarding_lang").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("fast solutions", substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    // Advance Page 0 -> Page 1 (Live Map)
    composeRule.onNodeWithTag("btn_onboarding_next").performClick()
    waitForTag("onboarding_page_1")
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("on a live map", substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    // Advance Page 1 -> Page 2 (Clear Quotes & Safe Tracking)
    composeRule.onNodeWithTag("btn_onboarding_next").performClick()
    waitForTag("onboarding_page_2")
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("safe tracking", substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    // Finish onboarding -> enters Home and persists first-install flag
    composeRule.onNodeWithTag("btn_onboarding_next").performClick()
    waitForTag("bottom_nav_${MostajelRoutes.CU_HOME}")
    assertTrue(OnboardingPreferences.isOnboardingCompleted(context))
    assertTrue(
      composeRule.onAllNodesWithTag("onboarding_splash_root").fetchSemanticsNodes().isEmpty(),
    )
  }

  @Test
  fun `skip button completes onboarding immediately and skips splash on subsequent launches`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    waitForTag("onboarding_splash_root")

    composeRule.onNodeWithTag("btn_onboarding_skip").performClick()
    waitForTag("btn_toggle_lang")
    assertTrue(OnboardingPreferences.isOnboardingCompleted(app))

    // Simulate subsequent app launch: ViewModel reads persisted flag and starts with onboarding completed
    val nextLaunchVm = MostajelPhase2ViewModel(app)
    assertTrue(nextLaunchVm.state.value.hasCompletedOnboarding)
  }
}
