package com.example

import android.content.pm.PackageManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MostajelDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class CopyrightAndLicenseTest {

  private val composeRule = createAndroidComposeRule<MainActivity>()

  @get:Rule
  val ruleChain: RuleChain = RuleChain.outerRule(SkipOnboardingRule()).around(composeRule)

  @After
  fun tearDown() {
    MostajelDatabase.resetForTests()
  }

  @Test
  fun `manifest metadata and string resources declare Blue Byte Company and UNLICENSED`() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val appInfo = context.packageManager.getApplicationInfo(
      context.packageName,
      PackageManager.GET_META_DATA,
    )
    val meta = appInfo.metaData
    assertEquals(
      "Blue Byte Company (شركة بلو بايت)",
      meta.getString("com.aistudio.mostajel.copyright_owner"),
    )
    assertEquals(
      "UNLICENSED — Proprietary, All Rights Reserved",
      meta.getString("com.aistudio.mostajel.license"),
    )

    assertEquals("Blue Byte Company", context.getString(R.string.copyright_owner_en))
    assertEquals("شركة بلو بايت", context.getString(R.string.copyright_owner_ar))
    assertTrue(context.getString(R.string.license_status).contains("UNLICENSED"))
  }

  @Test
  fun `bilingual app footer credit displays Blue Byte Company and opens proprietary license dialog`() {
    composeRule.waitForIdle()

    // Arabic default footer credit
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithTag("app_footer_credit", useUnmergedTree = true)
        .fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("app_footer_credit").assertIsDisplayed()
    composeRule.onAllNodesWithText("شركة بلو بايت", substring = true).onFirst().assertIsDisplayed()

    // Switch to English and verify bilingual footer credit + dialog scope
    composeRule.onNodeWithTag("btn_toggle_lang").performClick()
    composeRule.waitForIdle()

    composeRule.onAllNodesWithText("Blue Byte Company", substring = true).onFirst().assertIsDisplayed()
    composeRule.onNodeWithTag("app_footer_credit").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithTag("copyright_notice_dialog", useUnmergedTree = true)
        .fetchSemanticsNodes().isNotEmpty()
    }

    composeRule.onNodeWithTag("copyright_notice_dialog").assertIsDisplayed()
    composeRule.onAllNodesWithText("UNLICENSED", substring = true).onFirst().assertIsDisplayed()
    composeRule.onAllNodesWithText("source code", substring = true).onFirst().assertIsDisplayed()
    composeRule.onAllNodesWithText("curriculum", substring = true).onFirst().assertIsDisplayed()

    composeRule.onNodeWithTag("btn_close_copyright_dialog").performClick()
    composeRule.waitForIdle()
  }
}
