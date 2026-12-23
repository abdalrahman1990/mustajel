package com.example.ui.screens

import android.Manifest
import android.app.NotificationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.notifications.MostajelNotificationHelper
import com.example.ui.components.Clay3DPod
import com.example.ui.components.MostajelCard
import com.example.ui.components.MostajelEmptyView
import com.example.ui.components.MostajelErrorView
import com.example.ui.components.MostajelLoadingView
import com.example.ui.components.OrderStatusPill
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.ProviderStatusPill
import com.example.ui.components.SecondaryOutlineButton
import com.example.ui.components.Service3DIcon
import com.example.ui.components.SoftShadowIcon
import com.example.ui.components.SubScreenHeader
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.model.MostajelPhase2State
import com.example.ui.model.OrderStatus
import com.example.ui.model.ProviderStatus
import com.example.ui.model.UiPreviewMode
import com.example.ui.theme.LocalMostajelColors

@Composable
fun PhoneOtpLoginScreen(
  state: MostajelPhase2State,
  onPhoneChange: (String) -> Unit,
  onSendOtp: () -> Unit,
  onOtpChange: (String) -> Unit,
  onVerifySuccess: () -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current

  Column(modifier = Modifier.fillMaxSize()) {
    SubScreenHeader(title = strings.phoneLoginTitle, onBack = onBack)
    LazyColumn(
      modifier = Modifier.weight(1f),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Surface(
        shape = RoundedCornerShape(22.dp),
        color = ext.brandNavy,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(22.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(ext.actionOrange),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Filled.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
          }
          Text(strings.phoneLoginTitle, style = MaterialTheme.typography.headlineSmall, color = Color.White)
          Text(strings.tagline, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
        }
      }
    }

    item {
      MostajelCard {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          OutlinedTextField(
            value = state.phoneInput,
            onValueChange = onPhoneChange,
            label = { Text(strings.phoneLabel) },
            leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null) },
            prefix = { Text("+966 ") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("otp_phone_input"),
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = ext.successGreen, modifier = Modifier.size(16.dp))
            Text(strings.otpRateLimitHint, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
          }

          PrimaryActionButton(
            text = strings.sendOtp,
            onClick = onSendOtp,
            modifier = Modifier.testTag("btn_send_otp"),
          )

          val otpStatusMsg = if (state.lang == AppLang.AR) state.otpStatus.messageAr else state.otpStatus.messageEn
          if (otpStatusMsg.isNotBlank()) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (state.otpStatus.isError) ext.errorSoft else ext.successGreenSoft,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("otp_status_banner"),
            ) {
              Text(
                text = otpStatusMsg,
                color = if (state.otpStatus.isError) MaterialTheme.colorScheme.error else ext.successGreen,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              )
            }
          }

          if (state.otpSent) {
            OutlinedTextField(
              value = state.otpInput,
              onValueChange = onOtpChange,
              label = { Text(strings.otpCodeLabel) },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("otp_code_input"),
            )
            PrimaryActionButton(
              text = strings.verifyOtp,
              onClick = onVerifySuccess,
              containerColor = ext.successGreen,
              modifier = Modifier.testTag("btn_verify_otp"),
            )
          }
        }
      }
    }
    }
  }
}

@Composable
fun NotificationsScreen(
  state: MostajelPhase2State,
  onRefreshPushStatus: () -> Unit = {},
  onSyncFcmToken: () -> Unit = {},
  onSimulateOrderPush: () -> Unit = {},
  onSimulateEmergencyPush: () -> Unit = {},
  onSimulateChatPush: () -> Unit = {},
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val context = LocalContext.current
  val isAr = state.lang == AppLang.AR
  val channelStatuses = remember(state.notificationChannels) {
    state.notificationChannels.ifEmpty {
      MostajelNotificationHelper.readChannelStatuses(context)
    }
  }
  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) {
    onRefreshPushStatus()
    onSyncFcmToken()
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("notifications_lazy_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Text(strings.notificationsTitle, style = MaterialTheme.typography.headlineSmall)
    }

    // FCM Push & Runtime Notification Permission Card
    item {
      MostajelCard(
        borderColor = if (state.pushPermissionGranted) ext.successGreen.copy(alpha = 0.45f) else ext.actionOrange.copy(alpha = 0.45f),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = if (state.pushPermissionGranted) Icons.Filled.CheckCircle else Icons.Filled.NotificationsActive,
                contentDescription = null,
                tint = if (state.pushPermissionGranted) ext.successGreen else ext.actionOrange,
              )
              Text(
                text = if (isAr) "إشعارات Firebase الفورية (FCM)" else "Firebase Cloud Messaging (FCM)",
                style = MaterialTheme.typography.titleMedium,
              )
            }
            Surface(
              shape = RoundedCornerShape(50),
              color = if (state.pushPermissionGranted) ext.successGreenSoft else ext.warningAmberSoft,
            ) {
              Text(
                text = if (state.pushPermissionGranted) {
                  if (isAr) "مفعّلة" else "Enabled"
                } else {
                  if (isAr) "تحتاج إذن" else "Permission Needed"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (state.pushPermissionGranted) ext.successGreen else ext.warningAmber,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          val tokenLine = when {
            state.fcmToken != null -> if (isAr) {
              "رمز الجهاز مسجّل: ${state.fcmToken.take(18)}..."
            } else {
              "Device FCM token active: ${state.fcmToken.take(18)}..."
            }
            state.firebasePushConfigured -> if (isAr) {
              "جاري مزامنة رمز الجهاز مع Firebase..."
            } else {
              "Syncing FCM registration token..."
            }
            else -> if (isAr) {
              "القنوات الفورية جاهزة محلياً. أضف google-services.json من Firebase Console لتفعيل الإرسال السحابي."
            } else {
              "Push channels ready locally. Add google-services.json from Firebase Console to enable live remote FCM delivery."
            }
          }
          Text(
            text = tokenLine,
            style = MaterialTheme.typography.bodySmall,
            color = ext.mutedText,
            modifier = Modifier.testTag("fcm_status_label"),
          )

          if (!state.pushPermissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Button(
              onClick = {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
              },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_enable_push_notifications"),
            ) {
              Text(if (isAr) "تفعيل تنبيهات الطلبات والطوارئ" else "Enable Push Notifications")
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = onSimulateOrderPush,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_test_push_order"),
            ) {
              Text(
                text = if (isAr) "تجربة إشعار طلب" else "Test Order Push",
                maxLines = 1,
              )
            }
            OutlinedButton(
              onClick = onSimulateChatPush,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("btn_test_push_chat"),
            ) {
              Text(
                text = if (isAr) "تجربة إشعار رسالة" else "Test Chat Push",
                maxLines = 1,
              )
            }
          }

          OutlinedButton(
            onClick = onSimulateEmergencyPush,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
            colors = ButtonDefaults.outlinedButtonColors(
              contentColor = MaterialTheme.colorScheme.error,
              containerColor = ext.errorSoft.copy(alpha = 0.45f),
            ),
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("btn_test_push_emergency"),
          ) {
            SoftShadowIcon(
              imageVector = Icons.Filled.Warning,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              size = 18.dp,
              shadowColor = MaterialTheme.colorScheme.error.copy(alpha = 0.26f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = if (isAr) "تجربة تنبيه طوارئ وإنقاذ (SOS)" else "Test Emergency Dispatch Alert (SOS)",
              maxLines = 1,
            )
          }
        }
      }
    }

    items(state.notifications, key = { it.id }) { notif ->
      val isEmergency = notif.isEmergency ||
        notif.channelId == MostajelNotificationHelper.CHANNEL_EMERGENCY_DISPATCH
      val isChat = notif.channelId == MostajelNotificationHelper.CHANNEL_CHAT_MESSAGES
      val iconBg = when {
        isEmergency -> ext.errorSoft
        isChat -> ext.skySoft
        notif.isHighlight -> ext.actionOrangeSoft
        else -> MaterialTheme.colorScheme.primaryContainer
      }
      val iconTint = when {
        isEmergency -> MaterialTheme.colorScheme.error
        isChat -> ext.skyBlue
        notif.isHighlight -> ext.actionOrange
        else -> MaterialTheme.colorScheme.primary
      }
      val iconVector = when {
        isEmergency -> Icons.Filled.Warning
        isChat -> Icons.AutoMirrored.Filled.Chat
        else -> Icons.Filled.NotificationsActive
      }
      val channelBadgeText = when {
        isEmergency -> if (isAr) "طوارئ إنقاذ • SOS" else "Emergency Dispatch"
        isChat -> if (isAr) "محادثة الطلب" else "Order Chat"
        else -> if (isAr) "تحديثات الطلب" else "Order Updates"
      }

      MostajelCard(
        borderColor = if (isEmergency) MaterialTheme.colorScheme.error.copy(alpha = 0.55f) else ext.cardBorder,
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(iconBg),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = iconVector,
              contentDescription = null,
              tint = iconTint,
            )
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(50),
                color = iconBg,
                modifier = Modifier.testTag("notif_channel_badge_${notif.channelId}"),
              ) {
                Text(
                  text = channelBadgeText,
                  style = MaterialTheme.typography.labelSmall,
                  color = iconTint,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
              Text(notif.time, style = MaterialTheme.typography.labelSmall, color = ext.mutedText)
            }
            Text(
              text = if (isAr) notif.titleAr else notif.titleEn,
              style = MaterialTheme.typography.titleMedium,
              color = if (isEmergency) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = if (isAr) notif.bodyAr else notif.bodyEn,
              style = MaterialTheme.typography.bodyMedium,
              color = ext.mutedText,
            )
          }
        }
      }
    }

    // Notification Channels Status & System Settings Section (Android O+)
    item(key = "fcm_channels_section") {
      MostajelCard(
        modifier = Modifier.testTag("fcm_channels_section"),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Settings,
              contentDescription = null,
              tint = ext.brandNavy,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = if (isAr) "قنوات إشعارات النظام (FCM Channels)" else "System Notification Channels",
              style = MaterialTheme.typography.titleMedium,
            )
          }
          Text(
            text = if (isAr) {
              "قنوات مخصصة بتصنيفات أولوية عالية لتحديثات الطلبات، تنبيهات الطوارئ، والمحادثات."
            } else {
              "Dedicated high-priority Android channels for live order updates, emergency SOS dispatch, and order chat."
            },
            style = MaterialTheme.typography.bodySmall,
            color = ext.mutedText,
          )

          channelStatuses.forEach { ch ->
            val accentColor = when {
              !ch.isEnabled -> ext.mutedText
              ch.isEmergency -> MaterialTheme.colorScheme.error
              ch.id == MostajelNotificationHelper.CHANNEL_CHAT_MESSAGES -> ext.skyBlue
              else -> ext.actionOrange
            }
            val softBg = when {
              !ch.isEnabled -> MaterialTheme.colorScheme.surfaceVariant
              ch.isEmergency -> ext.errorSoft
              ch.id == MostajelNotificationHelper.CHANNEL_CHAT_MESSAGES -> ext.skySoft
              else -> ext.actionOrangeSoft
            }
            val channelIcon = when {
              ch.isEmergency -> Icons.Filled.Warning
              ch.id == MostajelNotificationHelper.CHANNEL_CHAT_MESSAGES -> Icons.AutoMirrored.Filled.Chat
              else -> Icons.Filled.LocalShipping
            }
            val statusBadgeText = when {
              !ch.isEnabled -> if (isAr) "معطّلة" else "Disabled"
              ch.isEmergency -> if (isAr) "طوارئ SOS" else "Urgent SOS"
              ch.importance >= NotificationManager.IMPORTANCE_HIGH -> if (isAr) "أولوية عالية" else "High Priority"
              else -> if (isAr) "مفعّلة" else "Active"
            }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (ch.isEmergency) ext.errorSoft.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
              border = BorderStroke(
                1.dp,
                if (ch.isEmergency) MaterialTheme.colorScheme.error.copy(alpha = 0.35f) else ext.cardBorder,
              ),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("fcm_channel_row_${ch.id}"),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Box(
                    modifier = Modifier
                      .size(36.dp)
                      .clip(CircleShape)
                      .background(softBg),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = channelIcon,
                      contentDescription = null,
                      tint = accentColor,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = if (isAr) ch.nameAr else ch.nameEn,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                      text = if (isAr) ch.descriptionAr else ch.descriptionEn,
                      style = MaterialTheme.typography.bodySmall,
                      color = ext.mutedText,
                    )
                  }
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = softBg,
                  ) {
                    Text(
                      text = statusBadgeText,
                      style = MaterialTheme.typography.labelSmall,
                      color = accentColor,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                  }
                }

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  val soundLabel = if (ch.soundEnabled) {
                    if (isAr) "صوت مفعّل" else "Sound On"
                  } else {
                    if (isAr) "صامت" else "Muted"
                  }
                  val vibLabel = if (ch.vibrationEnabled) {
                    if (isAr) "اهتزاز" else "Vibrate"
                  } else {
                    if (isAr) "بدون اهتزاز" else "No Vibrate"
                  }
                  Text(
                    text = "$soundLabel • $vibLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.mutedText,
                  )
                  OutlinedButton(
                    onClick = { MostajelNotificationHelper.openChannelSettings(context, ch.id) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                      .heightIn(min = 48.dp)
                      .testTag("btn_channel_settings_${ch.id}"),
                  ) {
                    SoftShadowIcon(
                      imageVector = Icons.Filled.Settings,
                      contentDescription = if (isAr) "إعدادات القناة" else "Channel settings",
                      tint = MaterialTheme.colorScheme.primary,
                      size = 16.dp,
                      shadowColor = Color.Black.copy(alpha = 0.16f),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = if (isAr) "إعدادات القناة" else "Settings",
                      style = MaterialTheme.typography.labelMedium,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun OrderChatScreen(
  state: MostajelPhase2State,
  onSendMessage: (String, String?) -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  var draft by remember { mutableStateOf("") }
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      val name = uri.lastPathSegment ?: "site_photo.jpg"
      onSendMessage(draft, name)
      draft = ""
    }
  }

  Column(modifier = Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(strings.chatTitle, style = MaterialTheme.typography.titleLarge)
        Text("#${state.activeOrder.code} • ${state.activeOrder.providerName}", style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
      }
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        onClick = onBack,
        modifier = Modifier.testTag("btn_chat_back"),
      ) {
        Text(
          text = if (state.lang == AppLang.AR) "عودة" else "Back",
          style = MaterialTheme.typography.labelMedium,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
      }
    }

    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(state.chatMessages, key = { it.id }) { msg ->
        val alignEnd = msg.fromCustomer
        Box(
          modifier = Modifier.fillMaxWidth(),
          contentAlignment = if (alignEnd) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (alignEnd) ext.brandNavy else ext.cardSurface,
            border = if (alignEnd) null else androidx.compose.foundation.BorderStroke(1.dp, ext.cardBorder),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              if (!msg.attachmentLabel.isNullOrBlank()) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (alignEnd) Color.White.copy(alpha = 0.16f) else ext.actionOrangeSoft,
                ) {
                  Text(
                    text = "📷 ${msg.attachmentLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (alignEnd) Color.White else ext.actionOrange,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  )
                }
              }
              Text(
                text = msg.text,
                color = if (alignEnd) Color.White else MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium,
              )
              Text(
                text = "${msg.senderName} • ${msg.time}",
                color = if (alignEnd) Color.White.copy(alpha = 0.7f) else ext.mutedText,
                style = MaterialTheme.typography.labelSmall,
              )
            }
          }
        }
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      IconButton(
        onClick = {
          photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        modifier = Modifier
          .size(48.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(ext.actionOrangeSoft)
          .testTag("btn_attach_chat_photo"),
      ) {
        SoftShadowIcon(
          imageVector = Icons.Filled.AttachFile,
          contentDescription = if (state.lang == AppLang.AR) "إرفاق صورة" else "Attach Photo",
          tint = ext.actionOrange,
          size = 22.dp,
          shadowColor = ext.actionOrange.copy(alpha = 0.26f),
        )
      }
      OutlinedTextField(
        value = draft,
        onValueChange = { draft = it },
        placeholder = { Text(if (state.lang == AppLang.AR) "اكتب رسالة..." else "Type a message...") },
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        modifier = Modifier
          .weight(1f)
          .testTag("chat_input"),
      )
      IconButton(
        onClick = {
          onSendMessage(draft, null)
          draft = ""
        },
        modifier = Modifier
          .size(50.dp)
          .clip(RoundedCornerShape(14.dp))
          .background(ext.actionOrange)
          .testTag("btn_send_chat"),
      ) {
        SoftShadowIcon(
          imageVector = Icons.AutoMirrored.Filled.Send,
          contentDescription = strings.sendMessage,
          tint = Color.White,
          size = 22.dp,
          shadowColor = Color.Black.copy(alpha = 0.32f),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DesignSystemShowcaseScreen(
  state: MostajelPhase2State,
  onSetPreviewMode: (UiPreviewMode) -> Unit,
  onOpenOtpLogin: () -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current

  Column(modifier = Modifier.fillMaxSize()) {
    SubScreenHeader(title = strings.designSystemTitle, onBack = onBack)
    LazyColumn(
      modifier = Modifier.weight(1f),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Text(
          text = if (state.lang == AppLang.AR) "تصميم ثلاثي الأبعاد حيوي متعدد الألوان مع ظلال ناعمة وأزرار عائمة وخطوط Cairo + Tajawal" else "Vibrant multi-color 3D Clay UI with floating buttons, sculpted shadows, and Cairo + Tajawal fonts",
          style = MaterialTheme.typography.bodyMedium,
          color = ext.mutedText,
        )
      }

    item {
      MostajelCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Text(if (state.lang == AppLang.AR) "لوحة الألوان المتناسقة المعتمدة" else "Harmonious Cool Palette", style = MaterialTheme.typography.titleMedium)
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            PaletteSwatch("Emerald", ext.successGreen, Modifier.weight(1f))
            PaletteSwatch("Teal", ext.actionOrange, Modifier.weight(1f))
            PaletteSwatch("Sapphire", ext.skyBlue, Modifier.weight(1f))
            PaletteSwatch("Indigo", ext.violetAccent, Modifier.weight(1f))
          }
          Spacer(Modifier.height(4.dp))
          Text(if (state.lang == AppLang.AR) "أيقونات ٣D متعددة الألوان" else "Multi-Color 3D Service Icons", style = MaterialTheme.typography.titleSmall)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
              "plumbing", "electricity", "towing", "ac", "carpentry", "cleaning",
              "maintenance", "painting", "appliances", "solar_heater", "pest_control",
              "sanitization", "roadside", "car_wash", "locksmith", "cctv_smart",
              "moving", "gardening", "laundry",
            ).forEach { slug ->
              Clay3DPod(
                baseColor = ext.cardSurfaceBottom,
                highlightColor = ext.clayHighlight,
                shadowColor = ext.clayShadow,
                size = 52.dp,
                cornerRadius = 16.dp,
              ) {
                Service3DIcon(slug = slug, modifier = Modifier.size(34.dp))
              }
            }
          }
        }
      }
    }

    item {
      MostajelCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(if (state.lang == AppLang.AR) "حالات مقدم الخدمة (٦)" else "Provider States (6)", style = MaterialTheme.typography.titleMedium)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ProviderStatus.entries.forEach { ProviderStatusPill(it, state.lang) }
          }
          Spacer(Modifier.height(6.dp))
          Text(if (state.lang == AppLang.AR) "حالات الطلب (٩)" else "Order States (9)", style = MaterialTheme.typography.titleMedium)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OrderStatus.entries.forEach { OrderStatusPill(it, state.lang) }
          }
        }
      }
    }

    item {
      MostajelCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(if (state.lang == AppLang.AR) "معاينة الحالات (تحميل / فارغ / خطأ)" else "Interactive UI State Preview", style = MaterialTheme.typography.titleMedium)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            UiPreviewMode.entries.forEach { mode ->
              FilterChip(
                selected = state.previewMode == mode,
                onClick = { onSetPreviewMode(mode) },
                label = { Text(mode.name) },
              )
            }
          }
          when (state.previewMode) {
            UiPreviewMode.LOADING -> MostajelLoadingView()
            UiPreviewMode.EMPTY -> MostajelEmptyView()
            UiPreviewMode.ERROR -> MostajelErrorView(onRetry = { onSetPreviewMode(UiPreviewMode.CONTENT) })
            UiPreviewMode.CONTENT -> {
              PrimaryActionButton(
                text = strings.phoneLoginTitle,
                onClick = onOpenOtpLogin,
                modifier = Modifier.testTag("btn_preview_otp_login"),
              )
              SecondaryOutlineButton(
                text = if (state.lang == AppLang.AR) "عرض نموذج الزر الثانوي" else "Secondary Action Button",
                onClick = {},
              )
            }
          }
        }
      }
    }
    }
  }
}

@Composable
private fun PaletteSwatch(label: String, color: Color, modifier: Modifier = Modifier) {
  Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(44.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(color)
        .border(1.dp, Color.Black.copy(alpha = 0.08f), RoundedCornerShape(12.dp)),
    )
    Text(label, style = MaterialTheme.typography.labelSmall)
  }
}
