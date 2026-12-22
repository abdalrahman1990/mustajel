package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.remote.ApiClientFactory
import com.example.data.remote.PushTokenRegisterDto
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object MostajelNotificationHelper {
  const val GROUP_ORDERS_DISPATCH = "mostajel_group_orders_dispatch"
  const val GROUP_COMMUNICATIONS = "mostajel_group_comms"

  const val CHANNEL_ORDER_UPDATES = "mostajel_order_updates"
  const val CHANNEL_EMERGENCY_DISPATCH = "mostajel_emergency_dispatch"
  const val CHANNEL_CHAT_MESSAGES = "mostajel_chat_messages"

  const val TOPIC_ORDER_UPDATES = "order_updates"
  const val TOPIC_EMERGENCY_DISPATCH = "emergency_dispatch"

  const val EXTRA_NAV_ROUTE = "mostajel_extra_nav_route"
  private const val TAG = "MostajelFCM"

  private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  private val ORDER_VIBRATION_PATTERN = longArrayOf(0L, 180L, 90L, 180L)
  private val EMERGENCY_VIBRATION_PATTERN = longArrayOf(0L, 350L, 130L, 350L, 130L, 450L)
  private val CHAT_VIBRATION_PATTERN = longArrayOf(0L, 120L, 80L, 120L)

  data class NotificationChannelStatus(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val importance: Int,
    val isEnabled: Boolean,
    val soundEnabled: Boolean,
    val vibrationEnabled: Boolean,
    val isEmergency: Boolean = false,
  )

  fun ensureNotificationChannels(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

    val ordersDispatchGroup = NotificationChannelGroup(
      GROUP_ORDERS_DISPATCH,
      "الطلبات والطوارئ • Orders & Emergency Dispatch",
    )
    val commsGroup = NotificationChannelGroup(
      GROUP_COMMUNICATIONS,
      "المحادثات الفورية • Order Communications",
    )
    manager.createNotificationChannelGroups(listOf(ordersDispatchGroup, commsGroup))

    val defaultNotificationSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
    val emergencyAlertSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
      ?: defaultNotificationSound

    val orderAudioAttrs = AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_NOTIFICATION)
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
      .build()

    val emergencyAudioAttrs = AudioAttributes.Builder()
      .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
      .build()

    val orderChannel = NotificationChannel(
      CHANNEL_ORDER_UPDATES,
      "تحديثات الطلبات الفورية • Real-Time Order Updates",
      NotificationManager.IMPORTANCE_HIGH,
    ).apply {
      group = GROUP_ORDERS_DISPATCH
      description = "Real-time order acceptance, en-route tracking, price quote approval, and 10% SLA alerts"
      enableLights(true)
      lightColor = 0xFF0D9488.toInt()
      enableVibration(true)
      vibrationPattern = ORDER_VIBRATION_PATTERN
      setSound(defaultNotificationSound, orderAudioAttrs)
      lockscreenVisibility = Notification.VISIBILITY_PUBLIC
      setShowBadge(true)
    }

    val emergencyChannel = NotificationChannel(
      CHANNEL_EMERGENCY_DISPATCH,
      "تنبيهات الطوارئ والإنقاذ • Emergency Dispatch Alerts",
      NotificationManager.IMPORTANCE_HIGH,
    ).apply {
      group = GROUP_ORDERS_DISPATCH
      description = "Critical SOS towing and home repair dispatch alerts, wave escalations, and urgent SLA warnings"
      enableLights(true)
      lightColor = 0xFFDC2626.toInt()
      enableVibration(true)
      vibrationPattern = EMERGENCY_VIBRATION_PATTERN
      setSound(emergencyAlertSound, emergencyAudioAttrs)
      lockscreenVisibility = Notification.VISIBILITY_PUBLIC
      setShowBadge(true)
      setBypassDnd(true)
    }

    val chatChannel = NotificationChannel(
      CHANNEL_CHAT_MESSAGES,
      "محادثات الطلبات • Order Chat",
      NotificationManager.IMPORTANCE_HIGH,
    ).apply {
      group = GROUP_COMMUNICATIONS
      description = "Real-time messages and photo attachments between customer and provider"
      enableLights(true)
      lightColor = 0xFF0284C7.toInt()
      enableVibration(true)
      vibrationPattern = CHAT_VIBRATION_PATTERN
      setSound(defaultNotificationSound, orderAudioAttrs)
      lockscreenVisibility = Notification.VISIBILITY_PRIVATE
      setShowBadge(true)
    }

    manager.createNotificationChannels(listOf(orderChannel, emergencyChannel, chatChannel))
  }

  fun readChannelStatuses(context: Context): List<NotificationChannelStatus> {
    val specs = listOf(
      ChannelSpec(
        id = CHANNEL_ORDER_UPDATES,
        nameAr = "تحديثات الطلبات الفورية",
        nameEn = "Real-Time Order Updates",
        descriptionAr = "قبول الطلب، تحرك الفني، اعتماد السعر وتعويض التأخير",
        descriptionEn = "Live acceptance, arrival, price approval & 10% SLA alerts",
        isEmergency = false,
      ),
      ChannelSpec(
        id = CHANNEL_EMERGENCY_DISPATCH,
        nameAr = "تنبيهات الطوارئ والإنقاذ",
        nameEn = "Emergency Dispatch Alerts",
        descriptionAr = "طلبات السطحة والطوارئ العاجلة وتصعيد موجات الإسناد",
        descriptionEn = "Critical SOS dispatch waves & urgent roadside alerts",
        isEmergency = true,
      ),
      ChannelSpec(
        id = CHANNEL_CHAT_MESSAGES,
        nameAr = "محادثات الطلبات",
        nameEn = "Order Chat Messages",
        descriptionAr = "الرسائل والصور المباشرة بين العميل ومقدم الخدمة",
        descriptionEn = "Direct messages and photo attachments on active orders",
        isEmergency = false,
      ),
    )

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
      return specs.map { spec ->
        NotificationChannelStatus(
          id = spec.id,
          nameAr = spec.nameAr,
          nameEn = spec.nameEn,
          descriptionAr = spec.descriptionAr,
          descriptionEn = spec.descriptionEn,
          importance = NotificationManager.IMPORTANCE_HIGH,
          isEnabled = true,
          soundEnabled = true,
          vibrationEnabled = true,
          isEmergency = spec.isEmergency,
        )
      }
    }

    ensureNotificationChannels(context)
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
    return specs.map { spec ->
      val channel = manager?.getNotificationChannel(spec.id)
      val imp = channel?.importance ?: NotificationManager.IMPORTANCE_HIGH
      NotificationChannelStatus(
        id = spec.id,
        nameAr = spec.nameAr,
        nameEn = spec.nameEn,
        descriptionAr = spec.descriptionAr,
        descriptionEn = spec.descriptionEn,
        importance = imp,
        isEnabled = imp != NotificationManager.IMPORTANCE_NONE,
        soundEnabled = channel?.sound != null,
        vibrationEnabled = channel?.shouldVibrate() ?: true,
        isEmergency = spec.isEmergency,
      )
    }
  }

  fun openChannelSettings(context: Context, channelId: String) {
    ensureNotificationChannels(context)
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
      }
    } else {
      Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra("app_package", context.packageName)
        putExtra("app_uid", context.applicationInfo.uid)
      }
    }
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching {
      context.startActivity(intent)
    }.onFailure { err ->
      Log.w(TAG, "Unable to open notification channel settings for $channelId: ${err.message}")
    }
  }

  fun hasPostNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  @SuppressLint("MissingPermission")
  fun showPushNotification(
    context: Context,
    event: MostajelPushEvent,
    isArabic: Boolean = true,
  ) {
    ensureNotificationChannels(context)
    if (!hasPostNotificationPermission(context)) return

    val spec = when (event) {
      is MostajelPushEvent.OrderStatusUpdated -> NotificationRenderSpec(
        channelId = if (event.isEmergency) CHANNEL_EMERGENCY_DISPATCH else event.channelId,
        title = if (isArabic) event.titleAr else event.titleEn,
        body = if (isArabic) event.bodyAr else event.bodyEn,
        route = event.targetRoute,
        accentColorRes = if (event.isEmergency) R.color.emergency_crimson else R.color.orange_action,
        priority = if (event.isEmergency) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_HIGH,
        category = if (event.isEmergency) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_STATUS,
        visibility = NotificationCompat.VISIBILITY_PUBLIC,
        vibration = if (event.isEmergency) EMERGENCY_VIBRATION_PATTERN else ORDER_VIBRATION_PATTERN,
        isEmergency = event.isEmergency,
      )
      is MostajelPushEvent.EmergencyDispatchAlert -> NotificationRenderSpec(
        channelId = CHANNEL_EMERGENCY_DISPATCH,
        title = if (isArabic) event.titleAr else event.titleEn,
        body = if (isArabic) event.bodyAr else event.bodyEn,
        route = event.targetRoute,
        accentColorRes = R.color.emergency_crimson,
        priority = NotificationCompat.PRIORITY_MAX,
        category = NotificationCompat.CATEGORY_ALARM,
        visibility = NotificationCompat.VISIBILITY_PUBLIC,
        vibration = EMERGENCY_VIBRATION_PATTERN,
        isEmergency = true,
      )
      is MostajelPushEvent.ChatMessageReceived -> NotificationRenderSpec(
        channelId = CHANNEL_CHAT_MESSAGES,
        title = if (isArabic) event.titleAr else event.titleEn,
        body = event.text,
        route = event.targetRoute,
        accentColorRes = R.color.orange_action,
        priority = NotificationCompat.PRIORITY_HIGH,
        category = NotificationCompat.CATEGORY_MESSAGE,
        visibility = NotificationCompat.VISIBILITY_PRIVATE,
        vibration = CHAT_VIBRATION_PATTERN,
        isEmergency = false,
      )
    }

    val tapIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra(EXTRA_NAV_ROUTE, spec.route)
    }
    val pendingIntent = PendingIntent.getActivity(
      context,
      spec.route.hashCode(),
      tapIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val builder = NotificationCompat.Builder(context, spec.channelId)
      .setSmallIcon(R.drawable.ic_stat_mostajel)
      .setColor(ContextCompat.getColor(context, spec.accentColorRes))
      .setContentTitle(spec.title)
      .setContentText(spec.body)
      .setStyle(NotificationCompat.BigTextStyle().bigText(spec.body))
      .setPriority(spec.priority)
      .setCategory(spec.category)
      .setVisibility(spec.visibility)
      .setVibrate(spec.vibration)
      .setAutoCancel(true)
      .setContentIntent(pendingIntent)

    if (spec.isEmergency) {
      val actionLabel = if (isArabic) "عرض الطلب العاجل" else "Open Dispatch"
      builder.addAction(0, actionLabel, pendingIntent)
    }

    val notification = builder.build()

    runCatching {
      NotificationManagerCompat.from(context).notify(
        (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
        notification,
      )
    }.onFailure { err ->
      Log.w(TAG, "Unable to post notification: ${err.message}")
    }
  }

  fun syncFcmTokenSafely(context: Context, preferredLang: String = "ar") {
    val configured = runCatching {
      if (FirebaseApp.getApps(context).isEmpty()) {
        FirebaseApp.initializeApp(context) != null
      } else {
        true
      }
    }.getOrDefault(false)

    MostajelPushEventBus.updateFirebaseConfigured(configured)
    if (!configured) return

    runCatching {
      val messaging = FirebaseMessaging.getInstance()
      messaging.subscribeToTopic(TOPIC_ORDER_UPDATES)
      messaging.subscribeToTopic(TOPIC_EMERGENCY_DISPATCH)
      messaging.token.addOnCompleteListener { task ->
        if (!task.isSuccessful) {
          Log.w(TAG, "Fetching FCM token failed", task.exception)
          return@addOnCompleteListener
        }
        val token = task.result
        MostajelPushEventBus.updateFcmToken(token)
        sendTokenToBackendIfConfigured(token, preferredLang)
      }
    }.onFailure { err ->
      Log.w(TAG, "FCM token retrieval unavailable: ${err.message}")
    }
  }

  fun sendTokenToBackendIfConfigured(token: String, preferredLang: String = "ar") {
    val api = ApiClientFactory.createServiceOrNull() ?: return
    ioScope.launch {
      runCatching {
        api.registerPushToken(
          PushTokenRegisterDto(
            fcmToken = token,
            platform = "android",
            preferredLang = preferredLang,
          ),
        )
      }.onFailure { err ->
        Log.w(TAG, "Backend FCM token sync skipped/failed: ${err.message}")
      }
    }
  }

  private data class ChannelSpec(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val isEmergency: Boolean,
  )

  private data class NotificationRenderSpec(
    val channelId: String,
    val title: String,
    val body: String,
    val route: String,
    val accentColorRes: Int,
    val priority: Int,
    val category: String,
    val visibility: Int,
    val vibration: LongArray,
    val isEmergency: Boolean,
  )
}
