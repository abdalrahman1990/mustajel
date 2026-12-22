package com.example

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import com.example.data.local.MostajelDatabase
import com.example.ui.navigation.MostajelRoutes
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class Phase5ComposeCujTest {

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
  fun `cuj1 customer 3 tap towing order radar chat and checkout flow`() {
    composeRule.waitForIdle()

    // Switch Arabic RTL -> English LTR
    waitForTag("btn_toggle_lang")
    composeRule.onNodeWithTag("btn_toggle_lang").performClick()
    composeRule.waitForIdle()

    // Select Car Towing (Step 1 -> Step 2)
    scrollToTagIfNeeded("service_card_towing")
    composeRule.onNodeWithTag("service_card_towing").performClick()
    waitForTag("provider_search_methods_card")
    scrollToTagIfNeeded("provider_filter_sort_toolbar")

    // Sort by lowest price & pick Al Qadisiyah workshop drop-off
    scrollToTagIfNeeded("sort_mode_lowest_price")
    composeRule.onNodeWithTag("sort_mode_lowest_price").performScrollTo().performClick()
    scrollToTagIfNeeded("chip_dropoff_ws_qadsiyah")
    composeRule.onNodeWithTag("chip_dropoff_ws_qadsiyah").performScrollTo().performClick()

    // Place order (Step 2 -> Step 3 Radar with 60s countdown widget)
    waitForTag("btn_order_now")
    composeRule.onNodeWithTag("btn_order_now").performClick()
    scrollToTagIfNeeded("matching_countdown_widget")
    composeRule.onNodeWithTag("matching_countdown_widget").assertIsDisplayed()

    // Widen radius and accept offer -> Live Tracking
    scrollToTagIfNeeded("btn_widen_radius")
    composeRule.onNodeWithTag("btn_widen_radius").performSemanticsAction(SemanticsActions.OnClick)
    scrollToTagIfNeeded("btn_simulate_accept")
    composeRule.onNodeWithTag("btn_simulate_accept").performSemanticsAction(SemanticsActions.OnClick)

    // Lands on Live Tracking and opens Chat
    scrollToTagIfNeeded("btn_open_chat_from_tracking")
    composeRule.onNodeWithTag("btn_open_chat_from_tracking").performClick()
    waitForTag("chat_input")
    composeRule.onNodeWithTag("chat_input").performTextInput("Near North Gate")
    composeRule.onNodeWithTag("btn_send_chat").performClick()
    composeRule.onNodeWithText("Near North Gate", substring = true).assertIsDisplayed()
    composeRule.onNodeWithTag("btn_chat_back").performClick()

    // Proceed to Checkout and confirm payment
    scrollToTagIfNeeded("btn_go_checkout")
    composeRule.onNodeWithTag("btn_go_checkout").performClick()
    scrollToTagIfNeeded("switch_use_wallet")
    scrollToTagIfNeeded("btn_confirm_payment")
    composeRule.onNodeWithTag("btn_confirm_payment").performSemanticsAction(SemanticsActions.OnClick)

    // Lands on Orders History showing completed Towing order
    composeRule.waitForIdle()
    composeRule.onAllNodesWithText("Car Towing", substring = true).onFirst().assertIsDisplayed()
  }

  @Test
  fun `cuj2 provider account routes to provider home and submits quote builder without admin ui`() {
    composeRule.waitForIdle()

    // Verify no Customer/Provider/Admin role switcher strip on the home page
    assert(composeRule.onAllNodesWithTag("role_tab_admin", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
    assert(composeRule.onAllNodesWithTag("role_tab_provider", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())
    assert(composeRule.onAllNodesWithTag("role_tab_customer", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())

    // Open Account Center -> Sign In / Switch -> Activate default Provider account
    waitForTag("btn_open_account_center")
    composeRule.onNodeWithTag("btn_open_account_center").performClick()
    waitForTag("tab_account_signin")
    composeRule.onNodeWithTag("tab_account_signin").performClick()

    scrollToTagIfNeeded("btn_switch_account_acc_provider_default")
    composeRule.onNodeWithTag("btn_switch_account_acc_provider_default").performClick()

    // Automatically routed to Provider Home -> Active Job -> Quote Builder
    waitForTag("bottom_nav_${MostajelRoutes.PR_ACTIVE_JOB}")
    composeRule.onNodeWithTag("bottom_nav_${MostajelRoutes.PR_ACTIVE_JOB}").performClick()

    scrollToTagIfNeeded("btn_open_quote_builder")
    composeRule.onNodeWithTag("btn_open_quote_builder").performClick()
    scrollToTagIfNeeded("input_quote_line_title")

    composeRule.onNodeWithTag("input_quote_line_title").performTextInput("Copper Pipe Seal")
    composeRule.onNodeWithTag("input_quote_line_amount").performTextInput("45")
    composeRule.onNodeWithTag("btn_add_quote_line").performClick()
    scrollToTagIfNeeded("btn_submit_provider_quote")
    composeRule.onNodeWithTag("btn_submit_provider_quote").performSemanticsAction(SemanticsActions.OnClick)
    composeRule.waitForIdle()
  }

  @Test
  fun `cuj3 customer wallet top up and dark mode toggle work reliably`() {
    composeRule.waitForIdle()
    waitForTag("bottom_nav_${MostajelRoutes.CU_WALLET}")
    composeRule.onNodeWithTag("btn_toggle_dark_mode").performClick()
    composeRule.onNodeWithTag("bottom_nav_${MostajelRoutes.CU_WALLET}").performClick()

    scrollToTagIfNeeded("btn_topup_50")
    composeRule.onNodeWithTag("btn_topup_50").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("+50", substring = true).fetchSemanticsNodes().isNotEmpty()
    }
  }

  @Test
  fun `cuj4 customer searches providers via interactive map pins keyword and radius`() {
    composeRule.waitForIdle()

    // Tap quick "Map Search" discovery button on Home
    waitForTag("home_quick_search_map")
    composeRule.onNodeWithTag("home_quick_search_map").performClick()

    // Interactive map container & provider pins are displayed with distance + ETA
    waitForTag("interactive_provider_map_container")
    waitForTag("map_selected_provider_card")
    waitForTag("map_provider_pin_p5")

    // Tapping a different provider pin on the map selects it and shows its name
    composeRule.onNodeWithTag("map_provider_pin_p5").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("نبع السباكة", substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    // Exercise Google Maps style floating zoom & recenter controls
    waitForTag("btn_map_zoom_in")
    waitForTag("btn_map_zoom_out")
    waitForTag("btn_map_recenter")
    composeRule.onNodeWithTag("btn_map_zoom_in").performClick()
    composeRule.onNodeWithTag("btn_map_recenter").performClick()

    // Switch to Name & Area search mode and search by neighborhood
    waitForTag("search_method_name_area")
    composeRule.onNodeWithTag("search_method_name_area").performClick()
    waitForTag("provider_search_input")
    composeRule.onNodeWithTag("provider_search_input").performTextInput("فهد")
    composeRule.waitForIdle()
    composeRule.onAllNodesWithText("فهد السبيعي", substring = true).onFirst().assertIsDisplayed()
  }

  @Test
  fun `cuj5 geospatial heatmap toggles thermal layer filters towing and opens saudi arabia overview`() {
    composeRule.waitForIdle()

    // Open Map Search from Home
    waitForTag("home_quick_search_map")
    composeRule.onNodeWithTag("home_quick_search_map").performClick()
    waitForTag("heatmap_controls_bar")
    waitForTag("heatmap_overlay_filter_chips")
    waitForTag("heatmap_legend")

    // Toggle heatmap off -> legend hides, then click Home Maintenance filter chip to re-enable overlay directly
    composeRule.onNodeWithTag("btn_toggle_heatmap").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithTag("heatmap_legend", useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
    }
    composeRule.onNodeWithTag("heatmap_cat_maintenance").performScrollTo().performClick()
    waitForTag("heatmap_legend")
    composeRule.onNodeWithTag("heatmap_cat_maintenance").assertIsSelected()
    composeRule.onNodeWithTag("heatmap_cat_towing").assertIsNotSelected()

    // Switch to Saudi Arabia scope and confirm Home Maintenance hotspot renders
    composeRule.onNodeWithTag("map_scope_saudi_arabia").performScrollTo().performClick()
    waitForTag("heatmap_zone_detail_card")
    waitForTag("ksa_hotspot_riyadh_olaya")

    // Toggle to Car Towing overlay chip and verify Towing hotspot becomes active
    composeRule.onNodeWithTag("heatmap_cat_towing").performScrollTo().performClick()
    composeRule.onNodeWithTag("heatmap_cat_towing").assertIsSelected()
    composeRule.onNodeWithTag("heatmap_cat_maintenance").assertIsNotSelected()

    waitForTag("ksa_hotspot_jeddah_madinah_rd")
    composeRule.onNodeWithTag("ksa_hotspot_jeddah_madinah_rd").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("طريق المدينة المنورة", substring = true).fetchSemanticsNodes().isNotEmpty()
    }
  }

  @Test
  fun `cuj6 customer filters new service categories and opens locksmith order with providers on map`() {
    composeRule.waitForIdle()

    // Scroll to category filter chips and select Smart & Move category
    scrollToTagIfNeeded("home_service_category_chips")
    waitForTag("home_cat_smart_moving")
    composeRule.onNodeWithTag("home_cat_smart_moving").performScrollTo().performClick()

    // Select Locksmith from filtered grid -> navigates to Order Confirm with matching providers & map
    scrollToTagIfNeeded("service_card_locksmith")
    composeRule.onNodeWithTag("service_card_locksmith").performClick()

    waitForTag("provider_search_methods_card")
    scrollToTagIfNeeded("interactive_provider_map_container")
    waitForTag("map_selected_provider_card")
  }

  @Test
  fun `cuj7 banner sliders advance slides while each service card shows one full suitable image`() {
    composeRule.waitForIdle()

    waitForTag("hero_image_slider")
    waitForTag("hero_image_slider_counter")
    composeRule.onNodeWithText("1/6", substring = true).assertIsDisplayed()

    composeRule.onNodeWithTag("hero_image_slider_counter").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("2/6", substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    scrollToTagIfNeeded("active_order_image_slider")
    waitForTag("active_order_image_slider_counter")

    scrollToTagIfNeeded("service_card_towing")
    waitForTag("service_image_towing")
    assert(composeRule.onAllNodesWithTag("service_slider_towing_counter", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())

    scrollToTagIfNeeded("service_card_painting")
    waitForTag("service_image_painting")
    assert(composeRule.onAllNodesWithTag("service_slider_painting_counter", useUnmergedTree = true).fetchSemanticsNodes().isEmpty())

    scrollToTagIfNeeded("service_card_solar_heater")
    waitForTag("service_image_solar_heater")

    val activeSlugs = com.example.ui.model.MostajelPhase2State().services.filter { it.isActive }.map { it.slug }
    val resolvedImages = activeSlugs.mapNotNull { com.example.ui.screens.serviceSingleImageFor(it) }
    assert(resolvedImages.size == activeSlugs.size) {
      "Expected every active service (${activeSlugs.size}) to have an image, got ${resolvedImages.size}"
    }
    assert(resolvedImages.distinct().size == activeSlugs.size) {
      "Expected all ${activeSlugs.size} active services to have unique images, got ${resolvedImages.distinct().size}"
    }
  }
}
