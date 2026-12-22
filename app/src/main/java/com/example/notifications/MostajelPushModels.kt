package com.example.notifications

import com.example.ui.model.OrderStatus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface MostajelPushEvent {
  data class OrderStatusUpdated(
    val orderCode: String,
    val newStatus: OrderStatus,
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val slaCreditSar: Double = 0.0,
    val targetRoute: String,
    val channelId: String = MostajelNotificationHelper.CHANNEL_ORDER_UPDATES,
    val isEmergency: Boolean = false,
  ) : MostajelPushEvent

  data class EmergencyDispatchAlert(
    val alertId: String,
    val orderCode: String,
    val dispatchId: String? = null,
    val severity: String = "CRITICAL",
    val serviceSlug: String = "towing",
    val radiusKm: Int = 5,
    val waveNumber: Int = 1,
    val pickupSummaryAr: String,
    val pickupSummaryEn: String,
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String,
    val channelId: String = MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH,
    val targetRoute: String = "pr_radar",
  ) : MostajelPushEvent

  data class ChatMessageReceived(
    val orderCode: String,
    val senderName: String,
    val fromCustomer: Boolean,
    val text: String,
    val attachmentLabel: String? = null,
    val titleAr: String,
    val titleEn: String,
    val targetRoute: String = "sh_chat",
    val channelId: String = MostajelNotificationHelper.CHANNEL_CHAT_MESSAGES,
  ) : MostajelPushEvent
}

object PushPayloadParser {
  private val allowedSeverity = setOf("CRITICAL", "HIGH", "URGENT")

  fun parse(
    data: Map<String, String>,
    fallbackTitle: String? = null,
    fallbackBody: String? = null,
  ): MostajelPushEvent? {
    val rawType = data["type"]?.trim()?.lowercase()
    val explicitChannel = data["channel_id"]?.trim()?.lowercase()
    val resolvedType = when {
      rawType != null -> rawType
      explicitChannel == MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH -> "emergency_dispatch"
      else -> return parseFallback(data, fallbackTitle, fallbackBody)
    }

    return when (resolvedType) {
      "order_status" -> {
        val statusRaw = data["status"]?.trim()?.uppercase()
        val status = OrderStatus.entries.firstOrNull { it.name == statusRaw } ?: return null
        val orderCode = data["order_code"]?.trim()?.takeIf { it.isNotEmpty() } ?: "MSJ-9482"
        val isEmergency = data["is_emergency"]?.equals("true", ignoreCase = true) == true ||
          explicitChannel == MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH
        val channelId = if (isEmergency) {
          MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH
        } else {
          MostajelNotificationHelper.CHANNEL_ORDER_UPDATES
        }
        val titleAr = data["title_ar"]?.trim()?.takeIf { it.isNotEmpty() }
          ?: fallbackTitle
          ?: "تحديث الطلب #$orderCode"
        val titleEn = data["title_en"]?.trim()?.takeIf { it.isNotEmpty() }
          ?: fallbackTitle
          ?: "Order #$orderCode Update"
        val bodyAr = data["body_ar"]?.trim()?.takeIf { it.isNotEmpty() }
          ?: fallbackBody
          ?: "أصبحت حالة الطلب الآن: ${status.labelAr}"
        val bodyEn = data["body_en"]?.trim()?.takeIf { it.isNotEmpty() }
          ?: fallbackBody
          ?: "Order status is now: ${status.labelEn}"
        val slaCredit = data["sla_credit_sar"]?.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        val defaultRoute = when (status) {
          OrderStatus.AWAITING_PRICE_APPROVAL -> "cu_approve_price"
          OrderStatus.COMPLETED -> "cu_checkout"
          else -> "cu_tracking"
        }
        val targetRoute = sanitizeRoute(data["target_route"], defaultRoute)
        MostajelPushEvent.OrderStatusUpdated(
          orderCode = orderCode,
          newStatus = status,
          titleAr = titleAr,
          titleEn = titleEn,
          bodyAr = bodyAr,
          bodyEn = bodyEn,
          slaCreditSar = slaCredit,
          targetRoute = targetRoute,
          channelId = channelId,
          isEmergency = isEmergency,
        )
      }
      "emergency_dispatch", "emergency_alert", "sos_dispatch" -> {
        val orderCode = data["order_code"]?.trim()?.takeIf { it.isNotEmpty() } ?: "MSJ-SOS"
        val dispatchId = data["dispatch_id"]?.trim()?.takeIf { it.isNotEmpty() }
        val alertId = data["alert_id"]?.trim()?.takeIf { it.isNotEmpty() }
          ?: dispatchId
          ?: "emg_${orderCode}"
        val severityCandidate = data["severity"]?.trim()?.uppercase()
        val severity = if (severityCandidate != null && allowedSeverity.contains(severityCandidate)) {
          severityCandidate
        } else {
          "CRITICAL"
        }
        val serviceSlug = data["service_slug"]?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: "towing"
        val radiusKm = (data["radius_km"]?.toIntOrNull() ?: 6).coerceIn(1, 50)
        val waveNumber = (data["wave_number"]?.toIntOrNull() ?: 1).coerceIn(1, 5)
        val pickupAr = data["pickup_summary_ar"]?.trim()?.takeIf { it.isNotEmpty() }
          ?: "موقع طوارئ عاجل — الرياض"
        val pickupEn = data["pickup_summary_en"]?.trim()?.takeIf { it.isNotEmpty() }
          ?: "Urgent SOS pickup — Riyadh"
        val titleAr = data["title_ar"]?.trim()?.takeIf { it.isNotEmpty() }
          ?: fallbackTitle
          ?: "تنبيه طوارئ عاجل #$orderCode"
        val titleEn = data["title_en"]?.trim()?.takeIf { it.isNotEmpty() }
          ?: fallbackTitle
          ?: "Emergency Dispatch Alert #$orderCode"
        val bodyAr = data["body_ar"]?.trim()?.takeIf { it.isNotEmpty() }
          ?: fallbackBody
          ?: "موجة إسناد #$waveNumber (${radiusKm} كم) • $pickupAr"
        val bodyEn = data["body_en"]?.trim()?.takeIf { it.isNotEmpty() }
          ?: fallbackBody
          ?: "Wave #$waveNumber (${radiusKm} km) • $pickupEn"

        MostajelPushEvent.EmergencyDispatchAlert(
          alertId = alertId,
          orderCode = orderCode,
          dispatchId = dispatchId,
          severity = severity,
          serviceSlug = serviceSlug,
          radiusKm = radiusKm,
          waveNumber = waveNumber,
          pickupSummaryAr = pickupAr,
          pickupSummaryEn = pickupEn,
          titleAr = titleAr,
          titleEn = titleEn,
          bodyAr = bodyAr,
          bodyEn = bodyEn,
          channelId = MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH,
          targetRoute = sanitizeRoute(data["target_route"], "pr_radar"),
        )
      }
      "chat_message" -> {
        val text = data["message"]?.trim()?.takeIf { it.isNotEmpty() }
          ?: fallbackBody?.trim()?.takeIf { it.isNotEmpty() }
          ?: return null
        val orderCode = data["order_code"]?.trim()?.takeIf { it.isNotEmpty() } ?: "MSJ-9482"
        val sender = data["sender_name"]?.trim()?.takeIf { it.isNotEmpty() } ?: "فهد الفني"
        val fromCustomer = data["from_customer"]?.equals("true", ignoreCase = true) == true
        val attachment = data["attachment_label"]?.trim()?.takeIf { it.isNotEmpty() }
        MostajelPushEvent.ChatMessageReceived(
          orderCode = orderCode,
          senderName = sender,
          fromCustomer = fromCustomer,
          text = text,
          attachmentLabel = attachment,
          titleAr = data["title_ar"]?.trim()?.takeIf { it.isNotEmpty() }
            ?: "رسالة جديدة من $sender (#$orderCode)",
          titleEn = data["title_en"]?.trim()?.takeIf { it.isNotEmpty() }
            ?: "New message from $sender (#$orderCode)",
          targetRoute = sanitizeRoute(data["target_route"], "sh_chat"),
          channelId = MostajelNotificationHelper.CHANNEL_CHAT_MESSAGES,
        )
      }
      else -> parseFallback(data, fallbackTitle, fallbackBody)
    }
  }

  private fun parseFallback(
    data: Map<String, String>,
    fallbackTitle: String?,
    fallbackBody: String?,
  ): MostajelPushEvent? {
    val body = fallbackBody?.trim()?.takeIf { it.isNotEmpty() }
      ?: data["body_en"]?.trim()?.takeIf { it.isNotEmpty() }
      ?: return null
    val title = fallbackTitle?.trim()?.takeIf { it.isNotEmpty() } ?: "مستعجل • Mosta'jel"
    val orderCode = data["order_code"]?.trim()?.takeIf { it.isNotEmpty() } ?: "MSJ-9482"
    return MostajelPushEvent.OrderStatusUpdated(
      orderCode = orderCode,
      newStatus = OrderStatus.ON_THE_WAY,
      titleAr = data["title_ar"]?.trim()?.takeIf { it.isNotEmpty() } ?: title,
      titleEn = data["title_en"]?.trim()?.takeIf { it.isNotEmpty() } ?: title,
      bodyAr = data["body_ar"]?.trim()?.takeIf { it.isNotEmpty() } ?: body,
      bodyEn = data["body_en"]?.trim()?.takeIf { it.isNotEmpty() } ?: body,
      targetRoute = sanitizeRoute(data["target_route"], "sh_notifications"),
    )
  }

  private fun sanitizeRoute(raw: String?, fallback: String): String {
    val allowed = setOf(
      "cu_tracking",
      "cu_radar",
      "cu_approve_price",
      "cu_checkout",
      "cu_orders",
      "sh_chat",
      "sh_notifications",
      "pr_radar",
      "pr_active_job",
    )
    val candidate = raw?.trim()?.lowercase()
    return if (candidate != null && allowed.contains(candidate)) candidate else fallback
  }
}

object MostajelPushEventBus {
  private val _events = MutableSharedFlow<MostajelPushEvent>(extraBufferCapacity = 32)
  val events: SharedFlow<MostajelPushEvent> = _events.asSharedFlow()

  private val _fcmToken = MutableStateFlow<String?>(null)
  val fcmToken: StateFlow<String?> = _fcmToken.asStateFlow()

  private val _firebaseConfigured = MutableStateFlow(false)
  val firebaseConfigured: StateFlow<Boolean> = _firebaseConfigured.asStateFlow()

  fun updateFirebaseConfigured(configured: Boolean) {
    _firebaseConfigured.value = configured
  }

  fun updateFcmToken(token: String?) {
    val clean = token?.trim()?.takeIf { it.isNotEmpty() }
    _fcmToken.value = clean
  }

  fun emit(event: MostajelPushEvent) {
    _events.tryEmit(event)
  }
}
