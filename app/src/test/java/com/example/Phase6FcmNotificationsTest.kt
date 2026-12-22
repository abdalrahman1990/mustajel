package com.example

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.printToString
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MostajelDatabase
import com.example.notifications.MostajelNotificationHelper
import com.example.notifications.MostajelPushEvent
import com.example.notifications.MostajelPushEventBus
import com.example.notifications.PushPayloadParser
import com.example.ui.model.MostajelPhase2ViewModel
import com.example.ui.model.OrderStatus
import com.example.ui.navigation.MostajelRoutes
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class Phase6FcmNotificationsTest {

  private val composeRule = createAndroidComposeRule<MainActivity>()

  @get:Rule
  val ruleChain: RuleChain = RuleChain.outerRule(SkipOnboardingRule()).around(composeRule)

  @After
  fun tearDown() {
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
  fun `pushPayloadParser parses order status chat message and sanitizes routes`() {
    val orderEvent = PushPayloadParser.parse(
      mapOf(
        "type" to "order_status",
        "order_code" to "MSJ-9482",
        "status" to "AWAITING_PRICE_APPROVAL",
        "sla_credit_sar" to "-15.0",
        "target_route" to "evil_external_route",
      ),
    ) as? MostajelPushEvent.OrderStatusUpdated

    assertNotNull(orderEvent)
    assertEquals(OrderStatus.AWAITING_PRICE_APPROVAL, orderEvent!!.newStatus)
    assertEquals(0.0, orderEvent.slaCreditSar, 0.001)
    assertEquals(MostajelRoutes.CU_APPROVE_PRICE, orderEvent.targetRoute)

    val slaEvent = PushPayloadParser.parse(
      mapOf(
        "type" to "order_status",
        "order_code" to "MSJ-9482",
        "status" to "ON_THE_WAY",
        "sla_credit_sar" to "18.5",
        "target_route" to "cu_tracking",
      ),
    ) as? MostajelPushEvent.OrderStatusUpdated

    assertNotNull(slaEvent)
    assertEquals(18.5, slaEvent!!.slaCreditSar, 0.001)
    assertEquals(MostajelRoutes.CU_TRACKING, slaEvent.targetRoute)

    val chatEvent = PushPayloadParser.parse(
      mapOf(
        "type" to "chat_message",
        "order_code" to "MSJ-9482",
        "sender_name" to "Fahad Tech",
        "from_customer" to "false",
        "message" to "Arriving in 4 minutes",
        "attachment_label" to "pipe_photo.jpg",
      ),
    ) as? MostajelPushEvent.ChatMessageReceived

    assertNotNull(chatEvent)
    assertEquals("Fahad Tech", chatEvent!!.senderName)
    assertEquals("Arriving in 4 minutes", chatEvent.text)
    assertEquals("pipe_photo.jpg", chatEvent.attachmentLabel)
    assertEquals(MostajelRoutes.SH_CHAT, chatEvent.targetRoute)

    assertNull(PushPayloadParser.parse(emptyMap()))
    assertNull(PushPayloadParser.parse(mapOf("type" to "order_status", "status" to "UNKNOWN_STATUS")))
  }

  @Test
  fun `pushPayloadParser parses emergency dispatch alerts and validates severity`() {
    val emergencyEvent = PushPayloadParser.parse(
      mapOf(
        "type" to "emergency_dispatch",
        "order_code" to "MSJ-777",
        "dispatch_id" to "dsp-9",
        "severity" to "URGENT",
        "service_slug" to "towing",
        "radius_km" to "15",
        "wave_number" to "2",
        "pickup_summary_en" to "King Fahd Rd Exit 5",
        "target_route" to "pr_radar",
      ),
    ) as? MostajelPushEvent.EmergencyDispatchAlert

    assertNotNull(emergencyEvent)
    assertEquals("MSJ-777", emergencyEvent!!.orderCode)
    assertEquals("dsp-9", emergencyEvent.dispatchId)
    assertEquals("URGENT", emergencyEvent.severity)
    assertEquals(15, emergencyEvent.radiusKm)
    assertEquals(2, emergencyEvent.waveNumber)
    assertEquals(MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH, emergencyEvent.channelId)
    assertEquals(MostajelRoutes.PR_RADAR, emergencyEvent.targetRoute)

    val fallbackByChannel = PushPayloadParser.parse(
      mapOf(
        "channel_id" to MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH,
        "order_code" to "MSJ-888",
        "severity" to "UNKNOWN_LEVEL",
        "target_route" to "evil_route",
      ),
    ) as? MostajelPushEvent.EmergencyDispatchAlert

    assertNotNull(fallbackByChannel)
    assertEquals("CRITICAL", fallbackByChannel!!.severity)
    assertEquals(MostajelRoutes.PR_RADAR, fallbackByChannel.targetRoute)
  }

  @Test
  fun `ensureNotificationChannels creates high importance order emergency and chat channels with groups`() {
    val context = ApplicationProvider.getApplicationContext<Application>()
    MostajelNotificationHelper.ensureNotificationChannels(context)

    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val orderChannel = manager.getNotificationChannel(MostajelNotificationHelper.CHANNEL_ORDER_UPDATES)
    val emergencyChannel = manager.getNotificationChannel(MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH)
    val chatChannel = manager.getNotificationChannel(MostajelNotificationHelper.CHANNEL_CHAT_MESSAGES)

    assertNotNull(orderChannel)
    assertNotNull(emergencyChannel)
    assertNotNull(chatChannel)
    assertEquals(NotificationManager.IMPORTANCE_HIGH, orderChannel.importance)
    assertEquals(NotificationManager.IMPORTANCE_HIGH, emergencyChannel.importance)
    assertEquals(NotificationManager.IMPORTANCE_HIGH, chatChannel.importance)
    assertEquals(MostajelNotificationHelper.GROUP_ORDERS_DISPATCH, orderChannel.group)
    assertEquals(MostajelNotificationHelper.GROUP_ORDERS_DISPATCH, emergencyChannel.group)
    assertEquals(MostajelNotificationHelper.GROUP_COMMUNICATIONS, chatChannel.group)
    assertTrue(emergencyChannel.shouldVibrate())

    val statuses = MostajelNotificationHelper.readChannelStatuses(context)
    assertEquals(3, statuses.size)
    assertTrue(statuses.any { it.id == MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH && it.isEmergency })
  }

  @Test
  fun `viewModel applies incoming FCM order emergency dispatch and chat events in real time`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = MostajelPhase2ViewModel(app)
    val initialChatCount = vm.state.value.chatMessages.size
    val initialNotifCount = vm.state.value.notifications.size
    val activeCode = vm.state.value.activeOrder.code

    MostajelPushEventBus.emit(
      MostajelPushEvent.OrderStatusUpdated(
        orderCode = activeCode,
        newStatus = OrderStatus.INSPECTING,
        titleAr = "بدء الفحص",
        titleEn = "Inspection Started",
        bodyAr = "الفني يفحص الموقع الآن",
        bodyEn = "Technician is inspecting now",
        slaCreditSar = 12.0,
        targetRoute = MostajelRoutes.CU_TRACKING,
      ),
    )

    MostajelPushEventBus.emit(
      MostajelPushEvent.EmergencyDispatchAlert(
        alertId = "sos_test_1",
        orderCode = activeCode,
        dispatchId = "dsp_test_1",
        severity = "CRITICAL",
        serviceSlug = "towing",
        radiusKm = 18,
        waveNumber = 3,
        pickupSummaryAr = "حي العليا، الرياض",
        pickupSummaryEn = "Al Olaya, Riyadh",
        titleAr = "تنبيه طوارئ عاجل #$activeCode",
        titleEn = "Emergency Dispatch Alert #$activeCode",
        bodyAr = "موجة إسناد #3",
        bodyEn = "Urgent SOS Wave #3",
      ),
    )

    MostajelPushEventBus.emit(
      MostajelPushEvent.ChatMessageReceived(
        orderCode = activeCode,
        senderName = "Fahad",
        fromCustomer = false,
        text = "Photo uploaded for valve inspection",
        attachmentLabel = "valve.jpg",
        titleAr = "رسالة جديدة",
        titleEn = "New Chat Message",
      ),
    )

    delay(250)
    val updated = vm.state.value
    assertEquals(OrderStatus.INSPECTING, updated.activeOrder.status)
    assertEquals(18, updated.activeOrder.radiusKm)
    assertEquals(3, updated.matchingWave)
    assertTrue(updated.incomingOfferVisible)
    assertTrue(updated.activeOrder.lateSlaTriggered)
    assertEquals(12.0, updated.activeOrder.slaCreditSar, 0.01)
    assertEquals(initialChatCount + 1, updated.chatMessages.size)
    assertEquals("Photo uploaded for valve inspection", updated.chatMessages.last().text)
    assertEquals(initialNotifCount + 3, updated.notifications.size)
    assertTrue(
      updated.notifications.any {
        it.isEmergency && it.channelId == MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH
      },
    )
  }

  @Test
  fun `notificationsScreen displays FCM channels and triggers order emergency and chat push previews`() {
    composeRule.waitForIdle()
    waitForTag("btn_toggle_lang")
    composeRule.onNodeWithTag("btn_toggle_lang").performClick()
    composeRule.waitForIdle()

    waitForTag("bottom_nav_${MostajelRoutes.SH_NOTIFICATIONS}")
    composeRule.onNodeWithTag("bottom_nav_${MostajelRoutes.SH_NOTIFICATIONS}").performClick()

    waitForTag("fcm_status_label")
    composeRule.onNodeWithTag("fcm_status_label").assertIsDisplayed()

    waitForTag("btn_test_push_order")
    composeRule.onNodeWithTag("btn_test_push_order").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("Live Push: Order", substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    waitForTag("btn_test_push_chat")
    composeRule.onNodeWithTag("btn_test_push_chat").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("I am at the main gate now", substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    waitForTag("btn_test_push_emergency")
    composeRule.onNodeWithTag("btn_test_push_emergency").performClick()
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithText("Emergency Dispatch Alert", substring = true).fetchSemanticsNodes().isNotEmpty()
    }

    waitForTag("notifications_lazy_list")
    composeRule.onNodeWithTag("notifications_lazy_list")
      .performScrollToNode(hasTestTag("fcm_channels_section"))
    waitForTag("fcm_channels_section")
    waitForTag("btn_channel_settings_${MostajelNotificationHelper.CHANNEL_ORDER_UPDATES}")
    waitForTag("btn_channel_settings_${MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH}")
    waitForTag("btn_channel_settings_${MostajelNotificationHelper.CHANNEL_CHAT_MESSAGES}")
  }
}
