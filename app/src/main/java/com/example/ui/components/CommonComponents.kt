package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import com.example.domain.DemandHotspotZone
import com.example.domain.DemandZoneCategory
import com.example.domain.GeoCalculator
import com.example.domain.SaudiDemandHeatmapCatalog
import com.example.ui.model.MapScopeMode
import com.example.ui.model.ProviderApplicationUi
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AccountType
import com.example.data.local.UserAccountUi
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.model.AppRole
import com.example.ui.model.OrderStatus
import com.example.ui.model.ProviderStatus
import com.example.ui.theme.LocalMostajelColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun Modifier.floatingClayShadow(
  shape: Shape,
  shadowColor: Color,
  elevation: Dp = 12.dp,
  cornerRadiusDp: Dp = 24.dp,
): Modifier = this
  .drawBehind {
    val r = cornerRadiusDp.toPx()
    val dy1 = (elevation.toPx() * 0.28f)
    val dy2 = (elevation.toPx() * 0.60f)
    drawRoundRect(
      color = shadowColor.copy(alpha = 0.06f),
      topLeft = Offset(0f, dy2),
      size = size,
      cornerRadius = CornerRadius(r, r),
    )
    drawRoundRect(
      color = shadowColor.copy(alpha = 0.10f),
      topLeft = Offset(0f, dy1),
      size = size,
      cornerRadius = CornerRadius(r, r),
    )
  }
  .shadow(
    elevation = (elevation * 0.65f),
    shape = shape,
    ambientColor = shadowColor.copy(alpha = 0.28f),
    spotColor = shadowColor.copy(alpha = 0.28f),
  )

@Composable
fun Modifier.claySurface(
  shape: Shape = RoundedCornerShape(22.dp),
  topColor: Color = LocalMostajelColors.current.cardSurface,
  bottomColor: Color = LocalMostajelColors.current.cardSurfaceBottom,
  highlightColor: Color = LocalMostajelColors.current.clayHighlight,
  shadowColor: Color = LocalMostajelColors.current.clayShadow,
  borderColor: Color? = null,
  elevation: Dp = 8.dp,
  cornerRadiusDp: Dp = 22.dp,
): Modifier {
  val resolvedBorder = borderColor ?: LocalMostajelColors.current.cardBorder
  return this
    .floatingClayShadow(
      shape = shape,
      shadowColor = shadowColor,
      elevation = elevation,
      cornerRadiusDp = cornerRadiusDp,
    )
    .clip(shape)
    .background(Brush.verticalGradient(listOf(topColor, bottomColor.copy(alpha = 0.35f))))
    .border(
      width = 0.9.dp,
      brush = Brush.verticalGradient(listOf(highlightColor.copy(alpha = 0.72f), resolvedBorder)),
      shape = shape,
    )
}

@Composable
fun MostajelTopHeader(
  currentRole: AppRole,
  lang: AppLang,
  darkMode: Boolean,
  unreadNotifications: Int = 2,
  activeAccount: UserAccountUi? = null,
  onToggleLang: () -> Unit,
  onToggleDark: () -> Unit,
  onOpenNotifications: () -> Unit,
  onOpenDesignSystem: () -> Unit,
  onOpenAccountsAuth: () -> Unit = {},
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .background(ext.cardSurface.copy(alpha = 0.96f)),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        Surface(
          shape = RoundedCornerShape(13.dp),
          color = Color(0xFF091C16),
          shadowElevation = 4.dp,
          border = BorderStroke(
            width = 1.dp,
            color = if (darkMode) ext.actionGradientEnd.copy(alpha = 0.48f) else ext.warningAmber.copy(alpha = 0.55f),
          ),
          modifier = Modifier.size(40.dp),
        ) {
          MostajelBrandLogo(
            monochromeWhite = false,
            modifier = Modifier
              .fillMaxSize()
              .clip(RoundedCornerShape(12.dp)),
          )
        }
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
          Text(
            text = strings.appName,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(
              modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(ext.successGreen),
            )
            Text(
              text = if (lang == AppLang.AR) "الرياض • مباشر" else "Riyadh • Concierge",
              style = MaterialTheme.typography.labelSmall,
              color = ext.mutedText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        val isProvider = activeAccount?.accountType == AccountType.PROVIDER
        val accPillBg = when {
          activeAccount == null -> ext.errorSoft
          isProvider -> ext.skySoft
          else -> ext.successGreenSoft
        }
        val accPillFg = when {
          activeAccount == null -> MaterialTheme.colorScheme.error
          isProvider -> ext.skyBlue
          else -> ext.successGreen
        }
        val accBadgeText = when {
          activeAccount == null -> if (lang == AppLang.AR) "دخول" else "Sign In"
          isProvider -> "${if (lang == AppLang.AR) "مزود" else "Pro"} • ${activeAccount.fullName.substringBefore(" ")}"
          else -> "${if (lang == AppLang.AR) "عميل" else "Client"} • ${activeAccount.fullName.substringBefore(" ")}"
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = accPillBg,
          border = BorderStroke(0.8.dp, accPillFg.copy(alpha = 0.25f)),
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onOpenAccountsAuth)
            .minimumInteractiveComponentSize()
            .testTag("btn_open_account_center"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            SoftShadowIcon(
              imageVector = when {
                activeAccount == null -> Icons.Filled.Lock
                isProvider -> Icons.Filled.Build
                else -> Icons.Filled.VerifiedUser
              },
              contentDescription = strings.accountsAuthTitle,
              tint = accPillFg,
              shadowColor = accPillFg.copy(alpha = 0.28f),
              shadowOffsetY = 1.2.dp,
              size = 13.dp,
            )
            Text(
              text = accBadgeText,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = accPillFg,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        IconButton(
          onClick = onOpenDesignSystem,
          modifier = Modifier.testTag("btn_open_design_system"),
        ) {
          SoftShadowIcon(
            imageVector = Icons.Filled.Palette,
            contentDescription = strings.designSystemTitle,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            shadowColor = Color.Black.copy(alpha = 0.18f),
            shadowOffsetY = 1.4.dp,
            size = 19.dp,
          )
        }
        Box {
          IconButton(
            onClick = onOpenNotifications,
            modifier = Modifier.testTag("btn_open_notifications"),
          ) {
            SoftShadowIcon(
              imageVector = Icons.Filled.Notifications,
              contentDescription = strings.notificationsTitle,
              tint = MaterialTheme.colorScheme.onSurface,
              shadowColor = Color.Black.copy(alpha = 0.18f),
              shadowOffsetY = 1.4.dp,
              size = 20.dp,
            )
          }
          if (unreadNotifications > 0) {
            Box(
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 11.dp, end = 11.dp)
                .size(7.dp)
                .clip(CircleShape)
                .background(ext.actionOrange),
            )
          }
        }
        IconButton(
          onClick = onToggleDark,
          modifier = Modifier.testTag("btn_toggle_dark_mode"),
        ) {
          SoftShadowIcon(
            imageVector = if (darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
            contentDescription = "Theme",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            shadowColor = if (darkMode) ext.warningAmber.copy(alpha = 0.30f) else Color.Black.copy(alpha = 0.18f),
            shadowOffsetY = 1.4.dp,
            size = 19.dp,
          )
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = ext.cardSurfaceBottom,
          border = BorderStroke(0.8.dp, ext.cardBorder),
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onToggleLang)
            .minimumInteractiveComponentSize()
            .testTag("btn_toggle_lang"),
        ) {
          Text(
            text = strings.langToggle,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }
    }
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(0.8.dp)
        .background(ext.cardBorder.copy(alpha = 0.75f)),
    )
  }
}

@Composable
fun SubScreenHeader(
  title: String,
  subtitle: String? = null,
  showBack: Boolean = true,
  onBack: () -> Unit,
  trailingContent: (@Composable () -> Unit)? = null,
) {
  val ext = LocalMostajelColors.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 8.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.weight(1f),
    ) {
      if (showBack) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("btn_subscreen_back"),
        ) {
          SoftShadowIcon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onBackground,
            shadowColor = Color.Black.copy(alpha = 0.16f),
            shadowOffsetY = 1.4.dp,
            size = 24.dp,
          )
        }
      } else {
        Spacer(Modifier.width(8.dp))
      }
      Column(modifier = Modifier.padding(horizontal = 4.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = ext.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
    if (trailingContent != null) {
      trailingContent()
    }
  }
}

@Composable
fun ThreeTapStepStrip(
  activeStep: Int,
  steps: List<String>,
  modifier: Modifier = Modifier,
) {
  val ext = LocalMostajelColors.current
  Row(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(50))
      .background(ext.cardSurfaceBottom)
      .border(0.8.dp, ext.cardBorder, RoundedCornerShape(50))
      .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    steps.forEachIndexed { idx, label ->
      val stepNum = idx + 1
      val isDone = stepNum < activeStep
      val isCurrent = stepNum == activeStep
      val pillBg = when {
        isCurrent -> ext.brandNavy
        isDone -> ext.successGreenSoft
        else -> Color.Transparent
      }
      val textColor = when {
        isCurrent -> Color.White
        isDone -> ext.successGreen
        else -> ext.mutedText
      }
      Surface(
        shape = RoundedCornerShape(50),
        color = pillBg,
        modifier = Modifier.weight(1f),
      ) {
        Text(
          text = if (isDone) "✓ $label" else "$stepNum. $label",
          style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = if (isCurrent || isDone) FontWeight.Bold else FontWeight.Medium,
          ),
          color = textColor,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
        )
      }
    }
  }
}

@Composable
fun PrimaryActionButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  containerColor: Color? = null,
) {
  val ext = LocalMostajelColors.current
  val baseColor = containerColor ?: ext.actionOrange
  val startColor = if (containerColor == null) ext.brandNavy else baseColor
  val endColor = if (containerColor == null) ext.actionOrange else baseColor.copy(alpha = 0.88f)
  val buttonShape = RoundedCornerShape(28.dp)
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.975f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "btn_float_scale",
  )
  val floatElevation by animateDpAsState(
    targetValue = if (!enabled) 0.dp else if (isPressed) 4.dp else 12.dp,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "btn_float_elev",
  )

  Box(
    modifier = modifier
      .padding(vertical = 3.dp)
      .fillMaxWidth()
      .height(54.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .then(
        if (enabled) {
          Modifier.floatingClayShadow(
            shape = buttonShape,
            shadowColor = baseColor,
            elevation = floatElevation,
            cornerRadiusDp = 28.dp,
          )
        } else {
          Modifier
        }
      )
      .clip(buttonShape)
      .background(
        if (enabled) {
          Brush.horizontalGradient(listOf(startColor, endColor))
        } else {
          Brush.horizontalGradient(listOf(ext.cardBorder, ext.cardBorder))
        }
      )
      .border(
        width = 0.9.dp,
        brush = Brush.verticalGradient(
          listOf(Color.White.copy(alpha = 0.35f), Color.Transparent)
        ),
        shape = buttonShape,
      )
      .clickable(
        interactionSource = interactionSource,
        indication = androidx.compose.material3.ripple(),
        enabled = enabled,
        onClick = onClick,
      )
      .minimumInteractiveComponentSize(),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      color = Color.White,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 20.dp),
    )
  }
}

@Composable
fun SecondaryOutlineButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = LocalMostajelColors.current
  val buttonShape = RoundedCornerShape(28.dp)
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.975f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "sec_btn_scale",
  )

  Box(
    modifier = modifier
      .padding(vertical = 2.dp)
      .fillMaxWidth()
      .height(50.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .clip(buttonShape)
      .background(ext.cardSurface)
      .border(1.dp, ext.cardBorder, buttonShape)
      .clickable(
        interactionSource = interactionSource,
        indication = androidx.compose.material3.ripple(),
        onClick = onClick,
      )
      .minimumInteractiveComponentSize(),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 18.dp),
    )
  }
}

@Composable
fun MostajelCard(
  modifier: Modifier = Modifier,
  borderColor: Color? = null,
  onClick: (() -> Unit)? = null,
  content: @Composable () -> Unit,
) {
  val shape = RoundedCornerShape(22.dp)
  val clayMod = modifier
    .fillMaxWidth()
    .claySurface(
      shape = shape,
      borderColor = borderColor,
      elevation = 8.dp,
      cornerRadiusDp = 22.dp,
    )
  val finalMod = if (onClick != null) clayMod.clickable(onClick = onClick) else clayMod
  Box(modifier = finalMod) {
    content()
  }
}

@Composable
fun ProviderStatusPill(status: ProviderStatus, lang: AppLang) {
  val ext = LocalMostajelColors.current
  val (bg, fg) = when (status) {
    ProviderStatus.APPROVED -> ext.successGreenSoft to ext.successGreen
    ProviderStatus.UNDER_REVIEW -> ext.skySoft to ext.skyBlue
    ProviderStatus.NEEDS_INFO -> ext.warningAmberSoft to ext.warningAmber
    ProviderStatus.DRAFT -> ext.cardSurfaceBottom to ext.mutedText
    ProviderStatus.REJECTED, ProviderStatus.SUSPENDED -> ext.errorSoft to MaterialTheme.colorScheme.error
  }
  Surface(
    shape = RoundedCornerShape(50),
    color = bg,
    shadowElevation = 4.dp,
    border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
  ) {
    Text(
      text = if (lang == AppLang.AR) status.labelAr else status.labelEn,
      color = fg,
      style = MaterialTheme.typography.labelMedium,
      modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
    )
  }
}

@Composable
fun OrderStatusPill(status: OrderStatus, lang: AppLang) {
  val ext = LocalMostajelColors.current
  val (bg, fg) = when (status) {
    OrderStatus.COMPLETED, OrderStatus.ON_THE_WAY, OrderStatus.IN_PROGRESS ->
      ext.successGreenSoft to ext.successGreen
    OrderStatus.ACCEPTED -> ext.skySoft to ext.skyBlue
    OrderStatus.NEW -> ext.violetSoft to ext.violetAccent
    OrderStatus.INSPECTING, OrderStatus.AWAITING_PRICE_APPROVAL ->
      ext.warningAmberSoft to ext.actionOrange
    OrderStatus.CANCELLED, OrderStatus.DISPUTED ->
      ext.errorSoft to MaterialTheme.colorScheme.error
  }
  Surface(
    shape = RoundedCornerShape(50),
    color = bg,
    shadowElevation = 4.dp,
    border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
  ) {
    Text(
      text = if (lang == AppLang.AR) status.labelAr else status.labelEn,
      color = fg,
      style = MaterialTheme.typography.labelMedium,
      modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
    )
  }
}

@Composable
fun InteractiveMapPreview(
  showDropoff: Boolean,
  radiusKm: Int,
  etaMins: Int,
  animatePulse: Boolean = false,
  lat: Double = 24.7136,
  lng: Double = 46.6753,
  slaCreditPct: Int = 10,
  modifier: Modifier = Modifier,
) {
  val ext = LocalMostajelColors.current
  val strings = LocalAppStrings.current
  val context = LocalContext.current
  val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
  val pulseFactor by infiniteTransition.animateFloat(
    initialValue = 0.65f,
    targetValue = 1.15f,
    animationSpec = infiniteRepeatable(
      animation = tween(1600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "pulse_scale",
  )
  val routeTravelProgress by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(3200, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "provider_travel",
  )

  val mapShape = RoundedCornerShape(26.dp)
  val coordText = String.format(Locale.US, "%.4f°N, %.4f°E", lat, lng)
  val isDark = ext.cardSurface.red < 0.3f
  val isAr = strings.currencySar == "ر.س"
  val gmPalette = googleMapPalette(isDark)

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .height(205.dp)
      .claySurface(
        shape = mapShape,
        topColor = gmPalette.land,
        bottomColor = gmPalette.land,
        elevation = 10.dp,
        cornerRadiusDp = 26.dp,
      ),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawGoogleLocalCityMap(isDarkMode = isDark, radiusKm = radiusKm)

      val center = Offset(size.width * 0.48f, size.height * 0.54f)
      val radarPx = when (radiusKm) {
        3 -> 44.dp.toPx()
        6 -> 68.dp.toPx()
        else -> 92.dp.toPx()
      }

      if (animatePulse) {
        drawCircle(
          color = Color(0xFF1A73E8).copy(alpha = 0.14f * (1.2f - pulseFactor).coerceIn(0f, 1f)),
          radius = radarPx * pulseFactor,
          center = center,
        )
      }

      drawCircle(
        color = Color(0xFF1A73E8).copy(alpha = 0.08f),
        radius = radarPx,
        center = center,
      )
      drawCircle(
        color = Color(0xFF1A73E8).copy(alpha = 0.45f),
        radius = radarPx,
        center = center,
        style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f))),
      )

      val target = if (showDropoff) Offset(size.width * 0.80f, size.height * 0.28f)
      else Offset(size.width * 0.22f, size.height * 0.30f)

      drawGoogleNavigationPolyline(
        start = target,
        end = center,
      )

      drawGoogleBlueUserDot(center = center, pulseFactor = pulseFactor)

      val movingMarker = if (animatePulse && !showDropoff) {
        Offset(
          x = target.x + (center.x - target.x) * (routeTravelProgress * 0.65f),
          y = target.y + (center.y - target.y) * (routeTravelProgress * 0.65f),
        )
      } else {
        target
      }

      // Google Red drop-off / Emerald driver pin marker
      val pinFill = if (showDropoff) Color(0xFFEA4335) else Color(0xFF0F9D58)
      drawCircle(color = Color.Black.copy(alpha = 0.18f), radius = 12.dp.toPx(), center = movingMarker + Offset(0f, 2f))
      drawCircle(color = Color.White, radius = 10.dp.toPx(), center = movingMarker)
      drawCircle(color = pinFill, radius = 8.dp.toPx(), center = movingMarker)
      drawCircle(color = Color.White, radius = 3.dp.toPx(), center = movingMarker)
    }

    GoogleMapLabelsLayer(
      isAr = isAr,
      isDarkMode = isDark,
      mapScopeMode = MapScopeMode.LOCAL,
    )

    Row(
      modifier = Modifier
        .align(Alignment.TopStart)
        .padding(10.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = ext.brandNavy,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = null,
            tint = ext.actionOrange,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "$etaMins min • $radiusKm km",
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }
      Surface(
        shape = RoundedCornerShape(50),
        color = ext.successGreen,
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.VerifiedUser,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(13.dp),
          )
          Text(
            text = "$slaCreditPct% SLA",
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
          )
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(50),
      color = ext.cardSurface.copy(alpha = 0.94f),
      onClick = {
        runCatching {
          val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(Mostajel)")
          val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
          context.startActivity(intent)
        }
      },
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(10.dp)
        .testTag("btn_open_google_maps"),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        SoftShadowIcon(
          imageVector = Icons.Filled.Map,
          contentDescription = null,
          tint = ext.brandNavy,
          shadowColor = ext.brandNavy.copy(alpha = 0.25f),
          shadowOffsetY = 1.2.dp,
          size = 14.dp,
        )
        Text(text = "Maps", style = MaterialTheme.typography.labelSmall, color = ext.brandNavy)
      }
    }

    Surface(
      shape = RoundedCornerShape(8.dp),
      color = Color.Black.copy(alpha = 0.65f),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(8.dp),
    ) {
      Text(
        text = "$coordText • ${strings.prototypeMapNotice}",
        color = Color.White,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
  }
}

@Composable
fun InteractiveProviderSearchMap(
  providers: List<ProviderApplicationUi>,
  selectedProviderId: String?,
  pickupLat: Double,
  pickupLng: Double,
  radiusKm: Int,
  isAr: Boolean,
  isDarkMode: Boolean,
  currencySar: String,
  onSelectProvider: (String) -> Unit,
  onSelectRadiusKm: (Int) -> Unit,
  heatmapEnabled: Boolean = true,
  heatmapCategory: DemandZoneCategory = DemandZoneCategory.ALL,
  mapScopeMode: MapScopeMode = MapScopeMode.LOCAL,
  selectedHotspotId: String? = "riyadh_olaya",
  onToggleHeatmap: () -> Unit = {},
  onSelectHeatmapCategory: (DemandZoneCategory) -> Unit = {},
  onSelectMapScope: (MapScopeMode) -> Unit = {},
  onSelectHotspot: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val ext = LocalMostajelColors.current
  val context = LocalContext.current
  val mapShape = RoundedCornerShape(26.dp)
  val effectiveSelected = providers.firstOrNull { it.id == selectedProviderId } ?: providers.firstOrNull()

  val infiniteTransition = rememberInfiniteTransition(label = "provider_map_pulse")
  val pulseFactor by infiniteTransition.animateFloat(
    initialValue = 0.72f,
    targetValue = 1.15f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1900, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "pulse",
  )

  val maxPlotKm = remember(providers, radiusKm) {
    val maxDist = providers.maxOfOrNull { it.distanceKm } ?: 3.5
    if (radiusKm >= 25) max(6.0, maxDist * 1.18) else max(radiusKm.toDouble() * 1.12, maxDist * 1.15)
  }

  data class PlottedPin(
    val provider: ProviderApplicationUi,
    val normX: Float,
    val normY: Float,
  )

  val plottedPins = remember(providers, pickupLat, pickupLng, maxPlotKm) {
    val cosLat = cos(Math.toRadians(pickupLat)).coerceAtLeast(0.4)
    providers.mapIndexed { idx, p ->
      val dEastKm = (p.lng - pickupLng) * 111.0 * cosLat
      val dNorthKm = (p.lat - pickupLat) * 111.0
      var nx = (0.50 + (dEastKm / maxPlotKm) * 0.36).toFloat()
      var ny = (0.52 - (dNorthKm / maxPlotKm) * 0.30).toFloat()
      val dx = nx - 0.50f
      val dy = ny - 0.52f
      if (dx * dx + dy * dy < 0.008f) {
        val angle = idx * 1.6f
        nx += kotlin.math.cos(angle.toDouble()).toFloat() * 0.11f
        ny += kotlin.math.sin(angle.toDouble()).toFloat() * 0.10f
      }
      PlottedPin(
        provider = p,
        normX = nx.coerceIn(0.14f, 0.86f),
        normY = ny.coerceIn(0.24f, 0.76f),
      )
    }
  }

  val filteredHeatZones = remember(heatmapCategory) {
    SaudiDemandHeatmapCatalog.filterZones(heatmapCategory)
  }

  data class PlottedHeatZone(
    val zone: DemandHotspotZone,
    val normX: Float,
    val normY: Float,
    val normRadius: Float,
  )

  val localHeatZones = remember(filteredHeatZones, pickupLat, pickupLng, maxPlotKm) {
    val cosLat = cos(Math.toRadians(pickupLat)).coerceAtLeast(0.4)
    filteredHeatZones.mapNotNull { zone ->
      val distKm = GeoCalculator.haversineKm(pickupLat, pickupLng, zone.lat, zone.lng)
      if (distKm > max(maxPlotKm * 1.85, 22.0)) return@mapNotNull null
      val dEastKm = (zone.lng - pickupLng) * 111.0 * cosLat
      val dNorthKm = (zone.lat - pickupLat) * 111.0
      val nx = (0.50 + (dEastKm / maxPlotKm) * 0.36).toFloat().coerceIn(0.08f, 0.92f)
      val ny = (0.52 - (dNorthKm / maxPlotKm) * 0.30).toFloat().coerceIn(0.16f, 0.84f)
      val nr = ((zone.radiusKm / maxPlotKm) * 0.44).toFloat().coerceIn(0.16f, 0.36f)
      PlottedHeatZone(zone = zone, normX = nx, normY = ny, normRadius = nr)
    }
  }

  val ksaHeatZones = remember(filteredHeatZones) {
    // Project across Saudi Arabia lat: [17.0..30.0], lng: [36.0..53.0]
    filteredHeatZones.map { zone ->
      val nx = ((zone.lng - 36.0) / 17.0).toFloat().coerceIn(0.12f, 0.88f)
      val ny = (1.0 - ((zone.lat - 17.0) / 13.0)).toFloat().coerceIn(0.18f, 0.82f)
      PlottedHeatZone(
        zone = zone,
        normX = nx,
        normY = ny,
        normRadius = (0.14f + zone.intensity.toFloat() * 0.08f),
      )
    }
  }

  // Representative non-overlapping regional pins for KSA overview
  val ksaFeaturedPins = remember(ksaHeatZones) {
    val byRegion = ksaHeatZones.groupBy { it.zone.cityId }
    byRegion.values.mapNotNull { cityList ->
      cityList.maxByOrNull { it.zone.intensity }
    }
  }

  val activeHotspot = remember(filteredHeatZones, selectedHotspotId, mapScopeMode, pickupLat, pickupLng) {
    filteredHeatZones.firstOrNull { it.id == selectedHotspotId }
      ?: if (mapScopeMode == MapScopeMode.LOCAL) {
        filteredHeatZones.minByOrNull { GeoCalculator.haversineKm(pickupLat, pickupLng, it.lat, it.lng) }
      } else {
        filteredHeatZones.maxByOrNull { it.intensity }
      }
  }

  val localHeatScore = remember(pickupLat, pickupLng, heatmapCategory) {
    SaudiDemandHeatmapCatalog.computeLocalHeatScore(pickupLat, pickupLng, heatmapCategory)
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("interactive_provider_map_container"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Geospatial Heatmap Layer & Saudi Arabia Scope Controls Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("heatmap_controls_bar"),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = if (heatmapEnabled) Color(0xFFDC2626) else ext.cardSurface,
        border = BorderStroke(
          1.dp,
          if (heatmapEnabled) Color.White.copy(alpha = 0.6f) else ext.cardBorder,
        ),
        shadowElevation = if (heatmapEnabled) 4.dp else 1.dp,
        onClick = onToggleHeatmap,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .testTag("btn_toggle_heatmap"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          SoftShadowIcon(
            imageVector = Icons.Filled.Whatshot,
            contentDescription = if (isAr) "تبديل خريطة الحرارة" else "Toggle heatmap",
            tint = if (heatmapEnabled) Color.White else ext.mutedText,
            shadowColor = if (heatmapEnabled) Color.Black.copy(alpha = 0.32f) else Color.Black.copy(alpha = 0.15f),
            shadowOffsetY = 1.2.dp,
            size = 14.dp,
          )
          Text(
            text = if (isAr) "خريطة الحرارة" else "Heatmap",
            color = if (heatmapEnabled) Color.White else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelSmall,
          )
        }
      }

      // Scope switcher: Local Area vs All Saudi Arabia
      MapScopeMode.entries.forEach { scope ->
        val active = mapScopeMode == scope
        Surface(
          shape = RoundedCornerShape(50),
          color = if (active) ext.brandNavy else ext.cardSurface,
          border = BorderStroke(1.dp, if (active) ext.skyBlue else ext.cardBorder),
          onClick = { onSelectMapScope(scope) },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("map_scope_${scope.name.lowercase()}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            SoftShadowIcon(
              imageVector = if (scope == MapScopeMode.SAUDI_ARABIA) Icons.Filled.Public else Icons.Filled.MyLocation,
              contentDescription = if (isAr) scope.labelAr else scope.labelEn,
              tint = if (active) Color.White else ext.brandNavy,
              shadowColor = if (active) Color.Black.copy(alpha = 0.30f) else ext.brandNavy.copy(alpha = 0.20f),
              shadowOffsetY = 1.1.dp,
              size = 13.dp,
            )
            Text(
              text = if (isAr) scope.labelAr else scope.labelEn,
              color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
              style = MaterialTheme.typography.labelSmall,
            )
          }
        }
      }
    }

    // Dedicated Material 3 FilterChips to toggle between Home Maintenance & Car Towing demand overlays
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("heatmap_overlay_filter_chips"),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      DemandZoneCategory.entries.forEach { cat ->
        val selected = heatmapEnabled && heatmapCategory == cat
        val catColor = when (cat) {
          DemandZoneCategory.ALL -> ext.brandNavy
          DemandZoneCategory.MAINTENANCE -> ext.successGreen
          DemandZoneCategory.TOWING -> ext.violetAccent
        }
        val catIcon = when (cat) {
          DemandZoneCategory.ALL -> Icons.Filled.Layers
          DemandZoneCategory.MAINTENANCE -> Icons.Filled.Build
          DemandZoneCategory.TOWING -> Icons.Filled.LocalShipping
        }
        val zoneCount = remember(cat) { SaudiDemandHeatmapCatalog.filterZones(cat).size }
        FilterChip(
          selected = selected,
          onClick = { onSelectHeatmapCategory(cat) },
          leadingIcon = {
            SoftShadowIcon(
              imageVector = catIcon,
              contentDescription = if (isAr) cat.labelAr else cat.labelEn,
              tint = if (selected) Color.White else catColor,
              shadowColor = if (selected) Color.Black.copy(alpha = 0.28f) else catColor.copy(alpha = 0.22f),
              shadowOffsetY = 1.2.dp,
              size = 16.dp,
            )
          },
          label = {
            Text(
              text = "${if (isAr) cat.labelAr else cat.labelEn} ($zoneCount)",
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
            )
          },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = catColor,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White,
            containerColor = ext.cardSurface,
            labelColor = MaterialTheme.colorScheme.onSurface,
            iconColor = catColor,
          ),
          border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = catColor.copy(alpha = 0.35f),
            selectedBorderColor = Color.White.copy(alpha = 0.65f),
          ),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("heatmap_cat_${cat.name.lowercase()}"),
        )
      }
    }

    val gmPalette = googleMapPalette(isDarkMode)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxWidth()
        .height(295.dp)
        .claySurface(
          shape = mapShape,
          topColor = gmPalette.land,
          bottomColor = gmPalette.land,
          elevation = 12.dp,
          cornerRadiusDp = 26.dp,
        ),
    ) {
      val boxWidth = maxWidth
      val boxHeight = maxHeight

      Canvas(modifier = Modifier.fillMaxSize()) {
        if (mapScopeMode == MapScopeMode.SAUDI_ARABIA) {
          drawGoogleSaudiMap(isDarkMode = isDarkMode)

          // Kingdom-wide Geospatial Heatmap Plumes layered naturally over Google terrain
          if (heatmapEnabled) {
            val heatBreath = 0.93f + (pulseFactor - 0.72f) * 0.25f
            ksaHeatZones.forEach { hz ->
              val centerPt = Offset(size.width * hz.normX, size.height * hz.normY)
              val plumeRadius = size.minDimension * hz.normRadius * heatBreath
              val isTowingZone = hz.zone.category == DemandZoneCategory.TOWING
              val peakAlpha = (0.34f + hz.zone.intensity.toFloat() * 0.34f).coerceIn(0.28f, 0.70f)
              val colors = if (isTowingZone) {
                listOf(
                  Color(0xFFDC2626).copy(alpha = peakAlpha),
                  Color(0xFFEC4899).copy(alpha = peakAlpha * 0.60f),
                  Color(0xFF6366F1).copy(alpha = peakAlpha * 0.22f),
                  Color.Transparent,
                )
              } else {
                listOf(
                  Color(0xFFEF4444).copy(alpha = peakAlpha),
                  Color(0xFFF59E0B).copy(alpha = peakAlpha * 0.62f),
                  Color(0xFF10B981).copy(alpha = peakAlpha * 0.24f),
                  Color.Transparent,
                )
              }
              drawCircle(
                brush = Brush.radialGradient(colors = colors, center = centerPt, radius = plumeRadius),
                radius = plumeRadius,
                center = centerPt,
              )
            }
          }
        } else {
          drawGoogleLocalCityMap(isDarkMode = isDarkMode, radiusKm = radiusKm)

          // Local Geospatial Demand Heatmap Plumes (Home Maintenance + Car Towing)
          if (heatmapEnabled) {
            val heatBreath = 0.94f + (pulseFactor - 0.72f) * 0.22f
            localHeatZones.forEach { hz ->
              val centerPt = Offset(size.width * hz.normX, size.height * hz.normY)
              val plumeRadius = (size.minDimension * hz.normRadius * heatBreath).coerceAtLeast(38.dp.toPx())
              val isTowingZone = hz.zone.category == DemandZoneCategory.TOWING
              val peakAlpha = (0.32f + hz.zone.intensity.toFloat() * 0.34f).coerceIn(0.26f, 0.68f)
              val colors = if (isTowingZone) {
                listOf(
                  Color(0xFFDC2626).copy(alpha = peakAlpha),
                  Color(0xFFEC4899).copy(alpha = peakAlpha * 0.56f),
                  Color(0xFF6366F1).copy(alpha = peakAlpha * 0.20f),
                  Color.Transparent,
                )
              } else {
                listOf(
                  Color(0xFFEF4444).copy(alpha = peakAlpha),
                  Color(0xFFF59E0B).copy(alpha = peakAlpha * 0.60f),
                  Color(0xFF10B981).copy(alpha = peakAlpha * 0.22f),
                  Color.Transparent,
                )
              }
              drawCircle(
                brush = Brush.radialGradient(colors = colors, center = centerPt, radius = plumeRadius),
                radius = plumeRadius,
                center = centerPt,
              )
            }
          }

          val center = Offset(size.width * 0.48f, size.height * 0.52f)
          val radiusPx = when {
            radiusKm <= 3 -> size.minDimension * 0.25f
            radiusKm <= 6 -> size.minDimension * 0.34f
            radiusKm <= 10 -> size.minDimension * 0.41f
            else -> size.minDimension * 0.45f
          }

          // Google Blue search radius zone
          drawCircle(
            color = Color(0xFF1A73E8).copy(alpha = 0.06f),
            radius = radiusPx,
            center = center,
          )
          drawCircle(
            color = Color(0xFF1A73E8).copy(alpha = 0.48f),
            radius = radiusPx,
            center = center,
            style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f))),
          )

          // Google Maps Navigation Route Polyline from selected provider to user pin
          val selectedPin = plottedPins.firstOrNull { it.provider.id == effectiveSelected?.id }
          if (selectedPin != null) {
            val pinOffset = Offset(size.width * selectedPin.normX, size.height * selectedPin.normY)
            drawGoogleNavigationPolyline(start = pinOffset, end = center)
          }

          // Google Blue User Location Dot
          drawGoogleBlueUserDot(center = center, pulseFactor = pulseFactor)
        }
      }

      // Authentic Street, Park, Highway Shield & Sea Labels behind pins
      GoogleMapLabelsLayer(
        isAr = isAr,
        isDarkMode = isDarkMode,
        mapScopeMode = mapScopeMode,
      )

      if (mapScopeMode == MapScopeMode.SAUDI_ARABIA) {
        // Clickable Regional Hotspot Teardrop Badges Across Saudi Arabia
        ksaFeaturedPins.forEach { hz ->
          val z = hz.zone
          val isSelectedZone = z.id == activeHotspot?.id
          val badgeColor = if (z.category == DemandZoneCategory.TOWING) Color(0xFFEA4335) else Color(0xFF0F9D58)
          val (dxOffset, dyOffset) = when (z.cityId) {
            "jeddah" -> (-58).dp to (-44).dp
            "makkah" -> 12.dp to 10.dp
            else -> (-46).dp to (-22).dp
          }
          val maxX = (boxWidth - 144.dp).coerceAtLeast(6.dp)
          val maxY = (boxHeight - 66.dp).coerceAtLeast(44.dp)
          val px = (boxWidth * hz.normX + dxOffset).coerceIn(6.dp, maxX)
          val py = (boxHeight * hz.normY + dyOffset).coerceIn(44.dp, maxY)

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .offset(x = px, y = py)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .clickable { onSelectHotspot(z.id) }
              .testTag("ksa_hotspot_${z.id}"),
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isSelectedZone) badgeColor else gmPalette.controlBg.copy(alpha = 0.96f),
              border = BorderStroke(
                width = if (isSelectedZone) 1.6.dp else 1.dp,
                color = if (isSelectedZone) Color.White else badgeColor.copy(alpha = 0.65f),
              ),
              shadowElevation = if (isSelectedZone) 8.dp else 4.dp,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.Whatshot,
                  contentDescription = if (isAr) z.cityAr else z.cityEn,
                  tint = if (isSelectedZone) Color.White else badgeColor,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = "${if (isAr) z.cityAr else z.cityEn} ${(z.intensity * 100).roundToInt()}%",
                  color = if (isSelectedZone) Color.White else gmPalette.labelText,
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                )
              }
            }
            GoogleTeardropPin(
              pinColor = badgeColor,
              isSelected = isSelectedZone,
            )
          }
        }
      } else {
        // Customer pickup label pill near Google Blue dot
        Surface(
          shape = RoundedCornerShape(50),
          color = Color(0xFF1A73E8),
          border = BorderStroke(1.2.dp, Color.White),
          shadowElevation = 4.dp,
          modifier = Modifier
            .offset(
              x = (boxWidth * 0.48f - 24.dp).coerceIn(6.dp, (boxWidth - 72.dp).coerceAtLeast(6.dp)),
              y = (boxHeight * 0.52f + 13.dp).coerceIn(36.dp, (boxHeight - 36.dp).coerceAtLeast(36.dp)),
            ),
        ) {
          Text(
            text = if (isAr) "موقعك" else "You",
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
          )
        }

        // Google Maps style Teardrop Provider Pins + Crisp White Callout Pill
        plottedPins.forEach { pin ->
          val p = pin.provider
          val isSelected = p.id == effectiveSelected?.id
          val pinColor = when {
            isSelected -> Color(0xFFEA4335) // Google Maps Selected Red Pin
            p.typeLabelEn == "Company" -> Color(0xFF1A73E8) // Google Blue
            else -> Color(0xFF0F9D58) // Google Green
          }
          val maxPinX = (boxWidth - 150.dp).coerceAtLeast(6.dp)
          val maxPinY = (boxHeight - 68.dp).coerceAtLeast(44.dp)
          val pinX = (boxWidth * pin.normX - 50.dp).coerceIn(6.dp, maxPinX)
          val pinY = (boxHeight * pin.normY - 34.dp).coerceIn(44.dp, maxPinY)

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .offset(x = pinX, y = pinY)
              .minimumInteractiveComponentSize()
              .clip(RoundedCornerShape(14.dp))
              .clickable { onSelectProvider(p.id) }
              .testTag("map_provider_pin_${p.id}"),
          ) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (isSelected) pinColor else gmPalette.controlBg.copy(alpha = 0.97f),
              border = BorderStroke(
                width = if (isSelected) 1.6.dp else 1.dp,
                color = if (isSelected) Color.White else gmPalette.borderStroke.copy(alpha = 0.55f),
              ),
              shadowElevation = if (isSelected) 8.dp else 4.dp,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = if (isSelected) Icons.Filled.CheckCircle else if (p.typeLabelEn == "Company") Icons.Filled.Business else Icons.Filled.Person,
                  contentDescription = if (isAr) p.nameAr else p.nameEn,
                  tint = if (isSelected) Color.White else pinColor,
                  modifier = Modifier.size(13.dp),
                )
                Text(
                  text = if (isAr) "${p.distanceKm}كم • ${p.estimatedArrivalMins}د" else "${p.distanceKm}km • ${p.estimatedArrivalMins}m",
                  color = if (isSelected) Color.White else gmPalette.labelText,
                  style = MaterialTheme.typography.labelSmall,
                  maxLines = 1,
                )
              }
            }
            GoogleTeardropPin(
              pinColor = pinColor,
              isSelected = isSelected,
            )
          }
        }
      }

      // Top HUD: Google Maps white floating pills (Count + Radius chips / Overview pill)
      Row(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = gmPalette.controlBg.copy(alpha = 0.95f),
          border = BorderStroke(0.8.dp, gmPalette.borderStroke.copy(alpha = 0.55f)),
          shadowElevation = 4.dp,
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = if (mapScopeMode == MapScopeMode.SAUDI_ARABIA) Icons.Filled.Whatshot else Icons.Filled.LocationOn,
              contentDescription = null,
              tint = Color(0xFFEA4335),
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = if (mapScopeMode == MapScopeMode.SAUDI_ARABIA) {
                if (isAr) "${filteredHeatZones.size} منطقة طلب" else "${filteredHeatZones.size} KSA hotspots"
              } else {
                if (isAr) "${providers.size} على الخريطة" else "${providers.size} nearby"
              },
              color = gmPalette.labelText,
              style = MaterialTheme.typography.labelSmall,
            )
          }
        }

        if (mapScopeMode == MapScopeMode.LOCAL) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            listOf(3, 6, 10, 25).forEach { kmOption ->
              val active = radiusKm == kmOption
              val label = when {
                kmOption >= 25 && isAr -> "الكل"
                kmOption >= 25 -> "All"
                isAr -> "$kmOption كم"
                else -> "${kmOption}km"
              }
              Surface(
                shape = RoundedCornerShape(50),
                color = if (active) Color(0xFF1A73E8) else gmPalette.controlBg.copy(alpha = 0.94f),
                border = BorderStroke(0.8.dp, if (active) Color.White.copy(alpha = 0.7f) else gmPalette.borderStroke.copy(alpha = 0.55f)),
                shadowElevation = if (active) 4.dp else 2.dp,
                onClick = { onSelectRadiusKm(kmOption) },
                modifier = Modifier.testTag("map_radius_${kmOption}"),
              ) {
                Text(
                  text = label,
                  color = if (active) Color.White else gmPalette.labelText,
                  style = MaterialTheme.typography.labelSmall,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
          }
        } else if (heatmapEnabled) {
          Surface(
            shape = RoundedCornerShape(50),
            color = gmPalette.controlBg.copy(alpha = 0.94f),
            border = BorderStroke(0.8.dp, gmPalette.borderStroke.copy(alpha = 0.55f)),
            shadowElevation = 3.dp,
          ) {
            Text(
              text = if (isAr) "المملكة العربية السعودية" else "Saudi Arabia Overview",
              style = MaterialTheme.typography.labelSmall,
              color = gmPalette.labelText,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }
      }

      // Floating Right-Edge Google Maps Controls (Recenter + Zoom +/-)
      GoogleMapFloatingControls(
        isAr = isAr,
        isDarkMode = isDarkMode,
        radiusKm = radiusKm,
        mapScopeMode = mapScopeMode,
        onRecenter = {
          onSelectMapScope(MapScopeMode.LOCAL)
          if (radiusKm != 6) onSelectRadiusKm(6)
        },
        onZoomIn = {
          val next = when {
            radiusKm >= 25 -> 10
            radiusKm > 6 -> 6
            else -> 3
          }
          onSelectRadiusKm(next)
        },
        onZoomOut = {
          val next = when {
            radiusKm <= 3 -> 6
            radiusKm <= 6 -> 10
            else -> 25
          }
          onSelectRadiusKm(next)
        },
      )

      // Bottom-start Thermal Heatmap Legend Pill (synced to Home Maintenance vs Car Towing overlay)
      if (heatmapEnabled) {
        val legendColors = if (heatmapCategory == DemandZoneCategory.TOWING) {
          listOf(Color(0xFF6366F1), Color(0xFFEC4899), Color(0xFFDC2626))
        } else {
          listOf(Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFFEF4444))
        }
        Surface(
          shape = RoundedCornerShape(50),
          color = gmPalette.controlBg.copy(alpha = 0.94f),
          border = BorderStroke(0.8.dp, gmPalette.borderStroke.copy(alpha = 0.55f)),
          shadowElevation = 3.dp,
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(10.dp)
            .testTag("heatmap_legend"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = if (isAr) heatmapCategory.labelAr else heatmapCategory.labelEn,
              style = MaterialTheme.typography.labelSmall,
              color = gmPalette.labelText,
            )
            Text(
              text = if (isAr) "منخفض" else "Low",
              style = MaterialTheme.typography.labelSmall,
              color = ext.mutedText,
            )
            Box(
              modifier = Modifier
                .width(34.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(legendColors)),
            )
            Text(
              text = if (isAr) "ذروة" else "Peak",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFFDC2626),
            )
          }
        }
      }

      // Bottom-end Scale Bar + Open in Google Maps pill
      Row(
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        GoogleStyleMapScaleBar(
          isDarkMode = isDarkMode,
          label = if (mapScopeMode == MapScopeMode.SAUDI_ARABIA) {
            if (isAr) "٣٠٠ كم" else "300 km"
          } else if (radiusKm <= 3) {
            if (isAr) "١ كم" else "1 km"
          } else {
            if (isAr) "٢ كم" else "2 km"
          },
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = gmPalette.controlBg.copy(alpha = 0.96f),
          border = BorderStroke(0.8.dp, gmPalette.borderStroke.copy(alpha = 0.55f)),
          shadowElevation = 4.dp,
          onClick = {
            val targetLat = if (mapScopeMode == MapScopeMode.SAUDI_ARABIA && activeHotspot != null) {
              activeHotspot.lat
            } else {
              effectiveSelected?.lat ?: pickupLat
            }
            val targetLng = if (mapScopeMode == MapScopeMode.SAUDI_ARABIA && activeHotspot != null) {
              activeHotspot.lng
            } else {
              effectiveSelected?.lng ?: pickupLng
            }
            runCatching {
              val uri = Uri.parse("geo:$targetLat,$targetLng?q=$targetLat,$targetLng(Mostajel)")
              val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
              }
              context.startActivity(intent)
            }
          },
          modifier = Modifier.testTag("btn_open_google_maps"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            SoftShadowIcon(
              imageVector = Icons.Filled.Map,
              contentDescription = null,
              tint = Color(0xFF1A73E8),
              shadowColor = Color(0xFF1A73E8).copy(alpha = 0.28f),
              shadowOffsetY = 1.2.dp,
              size = 14.dp,
            )
            Text(text = if (isAr) "خرائط قوقل" else "Google Maps", style = MaterialTheme.typography.labelSmall, color = Color(0xFF1A73E8))
          }
        }
      }
    }
    }

    // Selected Hotspot Telemetry Card (when heatmap is enabled in Saudi view, or as surge badge in Local view)
    if (heatmapEnabled && activeHotspot != null && mapScopeMode == MapScopeMode.SAUDI_ARABIA) {
      val catTint = if (activeHotspot.category == DemandZoneCategory.TOWING) ext.violetAccent else ext.successGreen
      MostajelCard(
        borderColor = Color(0xFFEF4444).copy(alpha = 0.45f),
        modifier = Modifier.testTag("heatmap_zone_detail_card"),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (isAr) "${activeHotspot.cityAr} — ${activeHotspot.zoneAr}" else "${activeHotspot.cityEn} — ${activeHotspot.zoneEn}",
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = if (isAr) "فئة الطلب الأعلى: ${activeHotspot.category.labelAr}" else "Peak Category: ${activeHotspot.category.labelEn}",
                style = MaterialTheme.typography.labelSmall,
                color = catTint,
              )
            }
            Surface(shape = RoundedCornerShape(50), color = Color(0xFFFEE2E2)) {
              Text(
                text = if (isAr) "${(activeHotspot.intensity * 100).roundToInt()}% ذروة" else "${(activeHotspot.intensity * 100).roundToInt()}% Peak",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFDC2626),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            SaudiDemandHeatmapCatalog.filterZones(heatmapCategory).take(5).forEach { z ->
              val selected = z.id == activeHotspot.id
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) ext.brandNavy else ext.skySoft,
                onClick = { onSelectHotspot(z.id) },
              ) {
                Text(
                  text = if (isAr) "${z.cityAr} (${z.requestsPerHour}/س)" else "${z.cityEn} (${z.requestsPerHour}/hr)",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (selected) Color.White else ext.skyBlue,
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                )
              }
            }
          }
        }
      }
    }

    // Selected Provider Live Telemetry Banner on Map
    if (effectiveSelected != null && mapScopeMode == MapScopeMode.LOCAL) {
      MostajelCard(
        borderColor = ext.successGreen.copy(alpha = 0.55f),
        modifier = Modifier.testTag("map_selected_provider_card"),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = if (isAr) effectiveSelected.nameAr else effectiveSelected.nameEn,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = if (isAr) {
                  "${effectiveSelected.typeLabelAr} • ${effectiveSelected.districtAr}"
                } else {
                  "${effectiveSelected.typeLabelEn} • ${effectiveSelected.districtEn}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText,
              )
            }
            Surface(shape = RoundedCornerShape(50), color = ext.successGreenSoft) {
              Text(
                text = "${effectiveSelected.basePriceSar} $currencySar",
                style = MaterialTheme.typography.titleSmall,
                color = ext.successGreen,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(shape = RoundedCornerShape(10.dp), color = ext.skySoft) {
              Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Filled.NearMe, contentDescription = null, tint = ext.skyBlue, modifier = Modifier.size(14.dp))
                Text(
                  text = if (isAr) "المسافة: ${effectiveSelected.distanceKm} كم" else "Distance: ${effectiveSelected.distanceKm} km",
                  style = MaterialTheme.typography.labelSmall,
                  color = ext.skyBlue,
                )
              }
            }
            Surface(shape = RoundedCornerShape(10.dp), color = ext.successGreenSoft) {
              Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Filled.Schedule, contentDescription = null, tint = ext.successGreen, modifier = Modifier.size(14.dp))
                Text(
                  text = if (isAr) "الوصول المتوقع: ~${effectiveSelected.estimatedArrivalMins} دقيقة" else "Expected ETA: ~${effectiveSelected.estimatedArrivalMins} min",
                  style = MaterialTheme.typography.labelSmall,
                  color = ext.successGreen,
                )
              }
            }
            if (heatmapEnabled) {
              Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFEE2E2)) {
                Row(
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(Icons.Filled.Whatshot, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(14.dp))
                  Text(
                    text = if (isAr) "كثافة المنطقة: ${(localHeatScore * 100).roundToInt()}%" else "Zone Demand: ${(localHeatScore * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFDC2626),
                  )
                }
              }
            }
            Surface(shape = RoundedCornerShape(10.dp), color = ext.actionOrangeSoft) {
              Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = ext.warningAmber, modifier = Modifier.size(14.dp))
                Text(
                  text = "${effectiveSelected.rating}",
                  style = MaterialTheme.typography.labelSmall,
                  color = ext.actionOrange,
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
fun MostajelLoadingView(modifier: Modifier = Modifier) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(32.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      CircularProgressIndicator(color = ext.actionOrange, strokeWidth = 4.dp)
      Text(
        text = strings.loadingLabel,
        style = MaterialTheme.typography.bodyMedium,
        color = ext.mutedText,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun MostajelEmptyView(
  onAction: (() -> Unit)? = null,
  actionLabel: String? = null,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  MostajelCard(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      CardImageSlider(
        items = listOf(
          SliderMediaItem(R.drawable.img_empty_orders_1796924653999),
          SliderMediaItem(R.drawable.img_hero_dispatch_1796924656372),
          SliderMediaItem(R.drawable.img_hero_emerald_tools_1797116459769),
        ),
        contentDescription = strings.emptyOrdersTitle,
        cornerRadius = 16.dp,
        shadowColor = ext.skyBlue.copy(alpha = 0.25f),
        showCounterBadge = true,
        sliderTag = "empty_orders_image_slider",
        modifier = Modifier
          .fillMaxWidth()
          .height(148.dp),
      )
      Text(
        text = strings.emptyOrdersTitle,
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
      )
      Text(
        text = strings.emptyOrdersDesc,
        style = MaterialTheme.typography.bodyMedium,
        color = ext.mutedText,
        textAlign = TextAlign.Center,
      )
      if (onAction != null && actionLabel != null) {
        PrimaryActionButton(text = actionLabel, onClick = onAction)
      }
    }
  }
}

@Composable
fun MostajelErrorView(
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  MostajelCard(modifier = modifier) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Clay3DPod(
        baseColor = ext.errorSoft,
        highlightColor = ext.clayHighlight,
        shadowColor = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
        size = 60.dp,
        cornerRadius = 30.dp,
      ) {
        Clay3DVectorIcon(
          imageVector = Icons.Filled.ErrorOutline,
          contentDescription = strings.errorTitle,
          tint = MaterialTheme.colorScheme.error,
          size = 32.dp,
        )
      }
      Text(
        text = strings.errorTitle,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Button(
        onClick = onRetry,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ext.brandNavy),
      ) {
        SoftShadowIcon(
          imageVector = Icons.Filled.Refresh,
          contentDescription = null,
          tint = Color.White,
          shadowColor = Color.Black.copy(alpha = 0.34f),
          shadowOffsetY = 1.4.dp,
          size = 18.dp,
        )
        Spacer(Modifier.width(6.dp))
        Text(strings.retryBtn)
      }
    }
  }
}

@Composable
fun MatchingCountdownTimerWidget(
  secondsRemaining: Int,
  wave: Int,
  radiusKm: Int,
  isAr: Boolean,
  totalSeconds: Int = 60,
  modifier: Modifier = Modifier,
) {
  val ext = LocalMostajelColors.current
  val clampedSeconds = secondsRemaining.coerceIn(0, totalSeconds)
  val targetProgress = clampedSeconds / totalSeconds.toFloat()

  val animatedProgress by animateFloatAsState(
    targetValue = targetProgress,
    animationSpec = tween(durationMillis = 850, easing = LinearEasing),
    label = "matching_countdown_progress",
  )

  val activeColor by animateColorAsState(
    targetValue = when {
      clampedSeconds <= 5 -> MaterialTheme.colorScheme.error
      clampedSeconds <= 15 -> ext.warningAmber
      else -> ext.actionOrange
    },
    animationSpec = tween(durationMillis = 300),
    label = "matching_countdown_color",
  )

  val activeSoftBg by animateColorAsState(
    targetValue = when {
      clampedSeconds <= 5 -> ext.errorSoft
      clampedSeconds <= 15 -> ext.warningAmberSoft
      else -> ext.actionOrangeSoft
    },
    animationSpec = tween(durationMillis = 300),
    label = "matching_countdown_soft_bg",
  )

  val pulseTransition = rememberInfiniteTransition(label = "countdown_halo")
  val haloScale by pulseTransition.animateFloat(
    initialValue = 0.92f,
    targetValue = 1.05f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1200, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "halo_scale",
  )

  val accessibilitySummary = if (isAr) {
    "نافذة مطابقة المزود: متبقي $clampedSeconds من $totalSeconds ثانية، الموجة $wave، نطاق البحث $radiusKm كم"
  } else {
    "Provider matching window: $clampedSeconds of $totalSeconds seconds remaining, wave $wave, search radius $radiusKm km"
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("matching_countdown_widget")
      .semantics(mergeDescendants = true) {
        contentDescription = accessibilitySummary
      },
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Top Wave + Radius pill
    Surface(
      shape = RoundedCornerShape(50),
      color = activeSoftBg,
      border = BorderStroke(1.dp, activeColor.copy(alpha = 0.35f)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Clay3DVectorIcon(
          imageVector = Icons.Filled.Radar,
          contentDescription = null,
          tint = activeColor,
          size = 17.dp,
        )
        Text(
          text = if (isAr) "الموجة $wave • نطاق البحث $radiusKm كم" else "Wave $wave • $radiusKm km Radius",
          style = MaterialTheme.typography.labelLarge,
          color = activeColor,
          fontWeight = FontWeight.Bold,
        )
      }
    }

    // Circular animated clay gauge
    Box(
      modifier = Modifier
        .size(174.dp)
        .claySurface(
          shape = CircleShape,
          elevation = 12.dp,
          cornerRadiusDp = 87.dp,
        ),
      contentAlignment = Alignment.Center,
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidthPx = 12.dp.toPx()
        val inset = strokeWidthPx / 2f + 10.dp.toPx()
        val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
        val topLeft = Offset(inset, inset)
        val center = Offset(size.width / 2f, size.height / 2f)

        // Pulsing ambient halo
        drawCircle(
          color = activeColor.copy(alpha = 0.08f),
          radius = (size.minDimension / 2f) * haloScale,
          center = center,
        )

        // Track ring
        drawArc(
          color = activeColor.copy(alpha = 0.16f),
          startAngle = 0f,
          sweepAngle = 360f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
        )

        // Active countdown arc
        val sweep = 360f * animatedProgress
        drawArc(
          color = activeColor,
          startAngle = -90f,
          sweepAngle = sweep,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
        )

        // Leading glowing indicator dot at the tip of the progress arc
        if (animatedProgress > 0.02f) {
          val angleRad = ((-90f + sweep) * PI / 180.0)
          val radius = arcSize.width / 2f
          val tipX = center.x + (radius * cos(angleRad)).toFloat()
          val tipY = center.y + (radius * sin(angleRad)).toFloat()
          drawCircle(
            color = Color.White,
            radius = strokeWidthPx * 0.36f,
            center = Offset(tipX, tipY),
          )
        }
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Clay3DVectorIcon(
          imageVector = Icons.Filled.Timer,
          contentDescription = null,
          tint = activeColor,
          size = 22.dp,
        )
        Text(
          text = if (isAr) "$clampedSeconds ث" else "${clampedSeconds}s",
          style = MaterialTheme.typography.headlineLarge.copy(
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold,
          ),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = if (isAr) "من $totalSeconds ثانية" else "of ${totalSeconds}s window",
          style = MaterialTheme.typography.labelSmall,
          color = ext.mutedText,
        )
      }
    }

    // Smooth horizontal linear bar + status caption
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      LinearProgressIndicator(
        progress = { animatedProgress },
        color = activeColor,
        trackColor = activeSoftBg,
        strokeCap = StrokeCap.Round,
        modifier = Modifier
          .fillMaxWidth()
          .height(8.dp)
          .clip(RoundedCornerShape(50)),
      )
      Text(
        text = when {
          clampedSeconds <= 15 && isAr -> "جاري توسيع النطاق تلقائياً عند انتهاء العداد..."
          clampedSeconds <= 15 -> "Widening search radius automatically when timer ends..."
          isAr -> "إرسال الطلب لأقرب المزودين المتصلين خلال نافذة ٦٠ ثانية"
          else -> "Dispatching to nearest online providers in 60s window"
        },
        style = MaterialTheme.typography.bodySmall,
        color = if (clampedSeconds <= 15) activeColor else ext.mutedText,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
fun MostajelCopyrightFooter(
  lang: AppLang,
  modifier: Modifier = Modifier,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  var showDialog by remember { mutableStateOf(false) }

  Surface(
    shape = RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp),
    color = ext.cardSurface.copy(alpha = 0.92f),
    border = BorderStroke(1.dp, ext.cardBorder.copy(alpha = 0.7f)),
    modifier = modifier
      .fillMaxWidth()
      .clickable { showDialog = true }
      .testTag("app_footer_credit"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.Lock,
        contentDescription = null,
        tint = ext.actionOrange,
        modifier = Modifier.size(13.dp),
      )
      Spacer(Modifier.width(6.dp))
      Text(
        text = strings.copyrightFooterText,
        style = MaterialTheme.typography.labelSmall,
        color = ext.mutedText,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }

  if (showDialog) {
    AlertDialog(
      onDismissRequest = { showDialog = false },
      title = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = strings.copyrightDialogTitle,
            style = MaterialTheme.typography.titleLarge,
          )
          Surface(
            shape = RoundedCornerShape(50),
            color = ext.actionOrangeSoft,
          ) {
            Text(
              text = strings.copyrightLicenseBadge,
              style = MaterialTheme.typography.labelSmall,
              color = ext.actionOrange,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      },
      text = {
        Column(
          modifier = Modifier
            .verticalScroll(rememberScrollState())
            .testTag("copyright_notice_dialog"),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = strings.copyrightNoticeFull,
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            text = strings.copyrightCoveredAssetsLabel,
            style = MaterialTheme.typography.labelLarge,
            color = ext.brandNavy,
          )
          Text(
            text = strings.copyrightCoveredAssetsList,
            style = MaterialTheme.typography.bodySmall,
            color = ext.mutedText,
          )
          Text(
            text = if (lang == AppLang.AR) {
              "توصية الحماية: اجعل مستودع GitHub خاصاً (Private) وراجع محامي ملكية فكرية لمتطلبات الإنفاذ."
            } else {
              "Protection Note: Keep GitHub repository visibility Private and consult an IP attorney for jurisdiction-specific enforcement."
            },
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = { showDialog = false },
          modifier = Modifier.testTag("btn_close_copyright_dialog"),
        ) {
          Text(strings.copyrightCloseBtn)
        }
      },
    )
  }
}

data class SliderMediaItem(
  val drawableRes: Int,
  val captionAr: String = "",
  val captionEn: String = "",
)

/**
 * Interactive multi-image slider for cards with swipe paging, clickable dot indicators,
 * optional auto-advance, and a compact image-count pill badge.
 */
@Composable
fun CardImageSlider(
  items: List<SliderMediaItem>,
  contentDescription: String,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 18.dp,
  shadowColor: Color = Color.Black.copy(alpha = 0.28f),
  showCounterBadge: Boolean = true,
  showCaptionBadge: Boolean = false,
  isAr: Boolean = false,
  autoSlideMillis: Long? = null,
  sliderTag: String? = null,
) {
  val safeItems = if (items.isNotEmpty()) items else listOf(SliderMediaItem(R.drawable.img_hero_emerald_tools_1797116459769))
  val pagerState = rememberPagerState(pageCount = { safeItems.size })
  val scope = rememberCoroutineScope()
  val shape = RoundedCornerShape(cornerRadius)

  if (autoSlideMillis != null && safeItems.size > 1) {
    LaunchedEffect(pagerState, safeItems.size, autoSlideMillis) {
      while (true) {
        delay(autoSlideMillis)
        if (!pagerState.isScrollInProgress) {
          val next = (pagerState.currentPage + 1) % safeItems.size
          pagerState.animateScrollToPage(next)
        }
      }
    }
  }

  Box(
    modifier = modifier
      .floatingClayShadow(
        shape = shape,
        shadowColor = shadowColor,
        elevation = 10.dp,
        cornerRadiusDp = cornerRadius,
      )
      .clip(shape)
      .border(1.3.dp, Color.White.copy(alpha = 0.85f), shape)
      .semantics(mergeDescendants = true) {}
      .let { m -> if (!sliderTag.isNullOrBlank()) m.testTag(sliderTag) else m },
  ) {
    HorizontalPager(
      state = pagerState,
      modifier = Modifier.fillMaxSize(),
    ) { page ->
      val slide = safeItems[page]
      val slideDesc = if (isAr && slide.captionAr.isNotBlank()) {
        slide.captionAr
      } else if (!isAr && slide.captionEn.isNotBlank()) {
        slide.captionEn
      } else {
        contentDescription
      }
      Image(
        painter = painterResource(id = slide.drawableRes),
        contentDescription = slideDesc,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }

    // Bottom scrim for high-contrast dots & optional caption
    Box(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(
            listOf(Color.Transparent, Color.Black.copy(alpha = 0.56f)),
          ),
        )
        .padding(horizontal = 6.dp, vertical = 5.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        if (showCaptionBadge) {
          val current = safeItems.getOrNull(pagerState.currentPage)
          val caption = if (isAr) current?.captionAr.orEmpty() else current?.captionEn.orEmpty()
          if (caption.isNotBlank()) {
            Text(
              text = caption,
              color = Color.White,
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
              ),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        if (safeItems.size > 1) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            safeItems.forEachIndexed { idx, _ ->
              val isCurrent = idx == pagerState.currentPage
              val dotWidth by animateDpAsState(
                targetValue = if (isCurrent) 14.dp else 5.dp,
                label = "slider_dot_width",
              )
              Box(
                modifier = Modifier
                  .height(5.dp)
                  .width(dotWidth)
                  .clip(CircleShape)
                  .background(
                    if (isCurrent) Color.White else Color.White.copy(alpha = 0.45f),
                  )
                  .let { dotMod ->
                    if (!sliderTag.isNullOrBlank()) {
                      dotMod.testTag("${sliderTag}_dot_$idx")
                    } else {
                      dotMod
                    }
                  },
              )
            }
          }
        }
      }
    }

    if (showCounterBadge && safeItems.size > 1) {
      Surface(
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = 0.48f),
        onClick = {
          scope.launch {
            val next = (pagerState.currentPage + 1) % safeItems.size
            pagerState.animateScrollToPage(next)
          }
        },
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(5.dp)
          .semantics {
            this.contentDescription = if (isAr) "الصورة التالية" else "Next image"
          }
          .let { badgeMod ->
            if (!sliderTag.isNullOrBlank()) badgeMod.testTag("${sliderTag}_counter") else badgeMod
          },
      ) {
        Text(
          text = "${pagerState.currentPage + 1}/${safeItems.size}",
          color = Color.White,
          style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
          ),
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
      }
    }
  }
}


