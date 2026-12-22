package com.example.notifications

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MostajelFirebaseMessagingService : FirebaseMessagingService() {

  override fun onCreate() {
    super.onCreate()
    MostajelNotificationHelper.ensureNotificationChannels(applicationContext)
  }

  override fun onNewToken(token: String) {
    super.onNewToken(token)
    Log.d(TAG, "Refreshed FCM registration token")
    MostajelPushEventBus.updateFirebaseConfigured(true)
    MostajelPushEventBus.updateFcmToken(token)
    MostajelNotificationHelper.sendTokenToBackendIfConfigured(token)
  }

  override fun onMessageReceived(remoteMessage: RemoteMessage) {
    super.onMessageReceived(remoteMessage)
    MostajelNotificationHelper.ensureNotificationChannels(applicationContext)

    val mergedData = buildMap {
      putAll(remoteMessage.data)
      val notifChannel = remoteMessage.notification?.channelId
      if (!notifChannel.isNullOrBlank() && !containsKey("channel_id")) {
        put("channel_id", notifChannel)
      }
    }

    val event = PushPayloadParser.parse(
      data = mergedData,
      fallbackTitle = remoteMessage.notification?.title,
      fallbackBody = remoteMessage.notification?.body,
    ) ?: return

    // Emit into foreground event bus so active ViewModel updates order status, emergency alerts & chat live
    MostajelPushEventBus.emit(event)

    // Display system-tray alert when runtime POST_NOTIFICATIONS permission is granted
    val isArabic = remoteMessage.data["lang"]?.lowercase() != "en"
    MostajelNotificationHelper.showPushNotification(
      context = applicationContext,
      event = event,
      isArabic = isArabic,
    )
  }

  companion object {
    private const val TAG = "MostajelFCMService"
  }
}
