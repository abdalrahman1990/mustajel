package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CardImageSlider
import com.example.ui.components.InteractiveMapPreview
import com.example.ui.components.SliderMediaItem
import com.example.ui.components.MostajelCard
import com.example.ui.components.OrderStatusPill
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.ProviderEscrowSettlementCard
import com.example.ui.components.ProviderRatingBreakdownCard
import com.example.ui.components.ProviderReviewDirectory
import com.example.ui.components.ProviderStatusPill
import com.example.ui.components.SecondaryOutlineButton
import com.example.ui.components.Service3DIcon
import com.example.ui.components.SoftShadowIcon
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.floatingClayShadow
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.filled.Whatshot
import com.example.domain.DemandZoneCategory
import com.example.ui.components.InteractiveProviderSearchMap
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.model.MapScopeMode
import com.example.ui.model.MostajelPhase2State
import com.example.ui.model.OrderStatus
import com.example.ui.model.ProviderStatus
import com.example.ui.model.QuoteLineItemUi
import com.example.ui.theme.LocalMostajelColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProviderRadarHomeScreen(
  state: MostajelPhase2State,
  onToggleOnline: () -> Unit,
  onSetMyEta: (Int) -> Unit,
  onTickCountdown: () -> Unit,
  onAcceptOffer: () -> Unit,
  onOpenActiveJob: () -> Unit,
  onOpenAccountsAuth: () -> Unit = {},
  onToggleHeatmap: () -> Unit = {},
  onSelectHeatmapCategory: (DemandZoneCategory) -> Unit = {},
  onSelectMapScope: (MapScopeMode) -> Unit = {},
  onSelectHeatmapHotspot: (String) -> Unit = {},
  onSelectRadiusKm: (Int) -> Unit = {},
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = state.lang == AppLang.AR

  LaunchedEffect(state.providerOnline, state.myProviderStatus, state.isProviderAuthorizedForDispatch) {
    if (state.isProviderAuthorizedForDispatch && state.providerOnline) {
      while (true) {
        delay(1000L)
        onTickCountdown()
      }
    }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 92.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        val heroShape = RoundedCornerShape(26.dp)
        val heroBrush = Brush.linearGradient(
          listOf(Color(0xFF0A1B2A), Color(0xFF0D2E42), Color(0xFF0B3F39)),
        )
        Surface(
          shape = heroShape,
          border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.32f)),
          modifier = Modifier
            .fillMaxWidth()
            .floatingClayShadow(
              shape = heroShape,
              shadowColor = Color(0xFF071A26),
              elevation = 14.dp,
              cornerRadiusDp = 26.dp,
            ),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(heroBrush)
              .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              ProviderStatusPill(state.myProviderStatus, state.lang)
              Text(
                text = strings.providerHomeTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
              )
              Text(
                text = if (isAr) {
                  "أرباح الأسبوع: ${state.providerWeeklyGrossSar} ${strings.currencySar}"
                } else {
                  "Weekly Earnings: ${state.providerWeeklyGrossSar} ${strings.currencySar}"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF7DD3FC),
              )
            }
            val providerHeroSlides = remember {
              listOf(
                SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
                SliderMediaItem(R.drawable.img_hero_dispatch_1796924656372),
                SliderMediaItem(R.drawable.img_hero_emerald_tools_1797116459769),
                SliderMediaItem(R.drawable.img_towing_truck_3d_1797116461884),
              )
            }
            CardImageSlider(
              items = providerHeroSlides,
              contentDescription = strings.providerHomeTitle,
              cornerRadius = 20.dp,
              shadowColor = Color.Black.copy(alpha = 0.45f),
              showCounterBadge = true,
              isAr = isAr,
              autoSlideMillis = 4200L,
              sliderTag = "provider_hero_image_slider",
              modifier = Modifier.size(width = 112.dp, height = 118.dp),
            )
          }
        }
      }

      item {
        MostajelCard(
          borderColor = if (state.providerOnline) ext.successGreen.copy(alpha = 0.55f) else null,
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(if (state.providerOnline) ext.successGreenSoft.copy(alpha = 0.45f) else Color.Transparent)
              .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
              Box(
                modifier = Modifier
                  .size(14.dp)
                  .clip(CircleShape)
                  .background(if (state.providerOnline) ext.successGreen else ext.mutedText),
              )
              Column {
                Text(
                  text = if (state.providerOnline) strings.onlineToggleLabel else strings.offlineToggleLabel,
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = if (isAr) "إرسال موقعك لحظياً كل ٥ ثوانٍ" else "Live GPS heartbeat every 5s",
                  style = MaterialTheme.typography.labelSmall,
                  color = ext.mutedText,
                )
              }
            }
            Switch(
              checked = state.providerOnline,
              onCheckedChange = { onToggleOnline() },
              modifier = Modifier.testTag("switch_provider_online"),
            )
          }
        }
      }

    item {
      MostajelCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.Schedule, contentDescription = null, tint = ext.actionOrange, modifier = Modifier.size(18.dp))
            Text(strings.setMyArrivalEtaTitle, style = MaterialTheme.typography.titleSmall)
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(8, 10, 15, 20, 30).forEach { mins ->
              FilterChip(
                selected = state.myProviderEtaMins == mins,
                onClick = { onSetMyEta(mins) },
                label = { Text(if (isAr) "$mins دقيقة" else "$mins min") },
                modifier = Modifier.testTag("chip_provider_eta_$mins"),
              )
            }
          }
        }
      }
    }

    if (state.isProviderAuthorizedForDispatch && state.providerOnline) {
      item {
        val secs = state.matchingSecondsRemaining.coerceIn(0, 60)
        val animatedOfferProgress by animateFloatAsState(
          targetValue = secs / 60f,
          animationSpec = tween(durationMillis = 850, easing = LinearEasing),
          label = "provider_offer_progress",
        )
        val offerColor by animateColorAsState(
          targetValue = when {
            secs <= 5 -> MaterialTheme.colorScheme.error
            secs <= 15 -> ext.warningAmber
            else -> ext.actionOrange
          },
          animationSpec = tween(durationMillis = 300),
          label = "provider_offer_color",
        )
        val offerSoftBg by animateColorAsState(
          targetValue = when {
            secs <= 5 -> ext.errorSoft
            secs <= 15 -> ext.warningAmberSoft
            else -> ext.actionOrangeSoft
          },
          animationSpec = tween(durationMillis = 300),
          label = "provider_offer_soft_bg",
        )

        MostajelCard(borderColor = offerColor) {
          Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
              Text(strings.incomingOfferTitle, style = MaterialTheme.typography.titleMedium, color = offerColor)
              Surface(
                shape = RoundedCornerShape(50),
                color = offerSoftBg,
                modifier = Modifier.testTag("provider_offer_countdown_badge"),
              ) {
                Text(
                  text = if (isAr) "${secs}ث / 60ث" else "${secs}s / 60s",
                  color = offerColor,
                  style = MaterialTheme.typography.labelMedium,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }
            LinearProgressIndicator(
              progress = { animatedOfferProgress },
              color = offerColor,
              trackColor = offerSoftBg,
              strokeCap = StrokeCap.Round,
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            )
            Text(
              text = "#${state.activeOrder.code} • ${if (isAr) state.activeOrder.serviceNameAr else state.activeOrder.serviceNameEn}",
              style = MaterialTheme.typography.titleLarge,
            )
            Text(if (isAr) state.activeOrder.addressAr else state.activeOrder.addressEn, style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
              PrimaryActionButton(
                text = strings.acceptJobBtn,
                onClick = onAcceptOffer,
                containerColor = ext.successGreen,
                modifier = Modifier
                  .weight(1f)
                  .testTag("btn_provider_accept_job"),
              )
              SecondaryOutlineButton(
                text = strings.declineJobBtn,
                onClick = onOpenActiveJob,
                modifier = Modifier
                  .weight(1f)
                  .testTag("btn_provider_skip_job"),
              )
            }
          }
        }
      }
    } else {
      item {
        MostajelCard(
          borderColor = ext.warningAmber.copy(alpha = 0.5f),
          modifier = Modifier.testTag("provider_auth_gate_card"),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(ext.warningAmberSoft.copy(alpha = 0.45f))
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = when {
                state.activeAccount == null -> if (isAr) {
                  "مطلوب تسجيل الدخول بحساب مقدم خدمة لاستقبال الطلبات."
                } else {
                  "Sign in with a Provider account to receive dispatches."
                }
                state.myProviderStatus != ProviderStatus.APPROVED -> strings.authGateProviderPending
                else -> if (isAr) {
                  "فعّل وضع (متصل) أعلاه لاستقبال الطلبات القريبة."
                } else {
                  "Switch Online above to receive nearby job offers."
                }
              },
              color = ext.actionOrange,
              style = MaterialTheme.typography.bodyMedium,
            )
            SecondaryOutlineButton(
              text = strings.accountsAuthTitle,
              onClick = onOpenAccountsAuth,
              modifier = Modifier.testTag("btn_open_provider_auth_gate"),
            )
          }
        }
      }
    }

    item {
      MostajelCard(modifier = Modifier.testTag("provider_demand_heatmap_section")) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.Whatshot,
                contentDescription = null,
                tint = Color(0xFFDC2626),
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = if (isAr) "خريطة مناطق الطلب المرتفع (المملكة)" else "Saudi High-Demand Zones Heatmap",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              )
            }
          }
          InteractiveProviderSearchMap(
            providers = state.sortedProvidersForSelectedService(),
            selectedProviderId = state.selectedProviderId,
            pickupLat = state.pickupLat,
            pickupLng = state.pickupLng,
            radiusKm = state.providerSearchRadiusKm,
            isAr = isAr,
            isDarkMode = state.darkMode,
            currencySar = strings.currencySar,
            onSelectProvider = {},
            onSelectRadiusKm = onSelectRadiusKm,
            heatmapEnabled = state.heatmapEnabled,
            heatmapCategory = state.heatmapCategory,
            mapScopeMode = state.mapScopeMode,
            selectedHotspotId = state.selectedHotspotId,
            onToggleHeatmap = onToggleHeatmap,
            onSelectHeatmapCategory = onSelectHeatmapCategory,
            onSelectMapScope = onSelectMapScope,
            onSelectHotspot = onSelectHeatmapHotspot,
          )
        }
      }
    }
    }

    // Floating Vibrant Gradient "Active Job" Pill FAB
    val fabShape = RoundedCornerShape(30.dp)
    Row(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(horizontal = 18.dp, vertical = 14.dp)
        .floatingClayShadow(
          shape = fabShape,
          shadowColor = ext.skyBlue,
          elevation = 16.dp,
          cornerRadiusDp = 30.dp,
        )
        .clip(fabShape)
        .background(
          Brush.horizontalGradient(listOf(ext.skyBlue, ext.violetAccent))
        )
        .border(1.4.dp, Color.White.copy(alpha = 0.65f), fabShape)
        .clickable(onClick = onOpenActiveJob)
        .padding(horizontal = 20.dp, vertical = 13.dp)
        .testTag("fab_provider_active_job"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Service3DIcon(slug = "bolt_logo", modifier = Modifier.size(20.dp))
      Text(
        text = strings.activeJobTitle,
        color = Color.White,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProviderActiveJobScreen(
  state: MostajelPhase2State,
  onAdvanceStatus: (OrderStatus) -> Unit,
  onAddBeforePhoto: (String?) -> Unit,
  onAddAfterPhoto: (String?) -> Unit,
  onOpenQuoteBuilder: () -> Unit,
  onOpenChat: () -> Unit,
  onDismissGateError: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val order = state.activeOrder
  val isAr = state.lang == AppLang.AR
  val isTowing = order.serviceSlug == "towing"

  val beforePicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      onAddBeforePhoto(uri.lastPathSegment ?: uri.toString())
    }
  }
  val afterPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      onAddAfterPhoto(uri.lastPathSegment ?: uri.toString())
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(strings.activeJobTitle, style = MaterialTheme.typography.headlineSmall)
        OrderStatusPill(order.status, state.lang)
      }
    }

    val gateErr = if (isAr) state.jobGateErrorAr else state.jobGateErrorEn
    if (!gateErr.isNullOrBlank()) {
      item {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = ext.errorSoft,
          onClick = onDismissGateError,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("job_gate_error_banner"),
        ) {
          Text(
            text = gateErr,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(14.dp),
          )
        }
      }
    }

    item {
      InteractiveMapPreview(
        showDropoff = isTowing,
        radiusKm = order.radiusKm,
        etaMins = order.etaMins,
        animatePulse = order.status == OrderStatus.ON_THE_WAY,
        lat = state.pickupLat,
        lng = state.pickupLng,
        slaCreditPct = state.slaLateCreditPct,
      )
    }

    item {
      MostajelCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = ext.actionOrange)
            Text(
              text = if (isTowing) strings.towingBeforePhotos else (if (isAr) "صور الفحص والتوثيق (اختياري)" else "Inspection Photos (Optional)"),
              style = MaterialTheme.typography.titleSmall,
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            SecondaryOutlineButton(
              text = "${if (isAr) "اختيار صورة" else "Photo Picker"} (${order.beforePhotosCount})",
              onClick = {
                beforePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              },
              modifier = Modifier.weight(1f).testTag("btn_add_before_photo"),
            )
            SecondaryOutlineButton(
              text = if (isAr) "+ لقطة سريعة" else "+ Quick Slot",
              onClick = { onAddBeforePhoto(null) },
              modifier = Modifier.weight(1f).testTag("btn_quick_before_photo"),
            )
          }
          if (state.beforePhotoUris.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              state.beforePhotoUris.forEach { label ->
                Surface(shape = RoundedCornerShape(8.dp), color = ext.successGreenSoft) {
                  Text("📷 $label", style = MaterialTheme.typography.labelSmall, color = ext.successGreen, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
              }
            }
          }

          HorizontalDivider()

          Text(
            text = if (isTowing) strings.towingAfterPhotos else (if (isAr) "صور بعد الإنجاز" else "Completion Photos"),
            style = MaterialTheme.typography.titleSmall,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            SecondaryOutlineButton(
              text = "${if (isAr) "اختيار صورة" else "Photo Picker"} (${order.afterPhotosCount})",
              onClick = {
                afterPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
              },
              modifier = Modifier.weight(1f).testTag("btn_add_after_photo"),
            )
            SecondaryOutlineButton(
              text = if (isAr) "+ لقطة سريعة" else "+ Quick Slot",
              onClick = { onAddAfterPhoto(null) },
              modifier = Modifier.weight(1f).testTag("btn_quick_after_photo"),
            )
          }
          if (state.afterPhotoUris.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              state.afterPhotoUris.forEach { label ->
                Surface(shape = RoundedCornerShape(8.dp), color = ext.successGreenSoft) {
                  Text("📷 $label", style = MaterialTheme.typography.labelSmall, color = ext.successGreen, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
              }
            }
          }
        }
      }
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        PrimaryActionButton(
          text = if (isAr) "في الطريق / الفحص" else "On Way / Inspect",
          onClick = { onAdvanceStatus(OrderStatus.INSPECTING) },
          modifier = Modifier
            .weight(1f)
            .testTag("btn_provider_inspect"),
        )
        SecondaryOutlineButton(
          text = strings.chatTitle,
          onClick = onOpenChat,
          modifier = Modifier
            .weight(1f)
            .testTag("btn_provider_chat"),
        )
      }
    }

    item {
      PrimaryActionButton(
        text = strings.buildQuoteBtn,
        onClick = onOpenQuoteBuilder,
        containerColor = ext.brandNavy,
        modifier = Modifier.testTag("btn_open_quote_builder"),
      )
    }

    item {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        SecondaryOutlineButton(
          text = if (isAr) "بدء التنفيذ" else "Start Work",
          onClick = { onAdvanceStatus(OrderStatus.IN_PROGRESS) },
          modifier = Modifier
            .weight(1f)
            .testTag("btn_provider_start_work"),
        )
        PrimaryActionButton(
          text = if (isAr) "إتمام الطلب" else "Complete Job",
          onClick = { onAdvanceStatus(OrderStatus.COMPLETED) },
          containerColor = ext.successGreen,
          modifier = Modifier
            .weight(1f)
            .testTag("btn_provider_complete_job"),
        )
      }
    }
  }
}

@Composable
fun ProviderQuoteBuilderScreen(
  state: MostajelPhase2State,
  onSubmitQuote: (List<QuoteLineItemUi>) -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = state.lang == AppLang.AR

  val initialNonVat = remember(state.quoteItems) {
    state.quoteItems.filterNot { it.titleEn.contains("VAT", ignoreCase = true) }
      .ifEmpty {
        listOf(
          QuoteLineItemUi("رسوم الفحص والزيارة", "Inspection & Call-out Fee", 85),
          QuoteLineItemUi("تكلفة الإصلاح والقطع", "Repair & Parts", 95),
        )
      }
  }
  val draftItems = remember { mutableStateListOf<QuoteLineItemUi>().apply { addAll(initialNonVat) } }
  var newItemTitle by remember { mutableStateOf("") }
  var newItemAmount by remember { mutableStateOf("") }

  val subtotal = draftItems.sumOf { it.amountSar }
  val vatAmount = (subtotal * state.vatPct) / 100
  val total = subtotal + vatAmount

  Column(modifier = Modifier.fillMaxSize()) {
    SubScreenHeader(
      title = strings.buildQuoteBtn,
      subtitle = "#${state.activeOrder.code}",
      onBack = onBack,
    )
    LazyColumn(
      modifier = Modifier.weight(1f),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        MostajelCard {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = if (isAr) "بنود التسعيرة التفصيلية" else "Itemized Quote Lines",
              style = MaterialTheme.typography.titleMedium,
            )
            draftItems.forEachIndexed { index, item ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = if (isAr) item.titleAr else item.titleEn,
                  style = MaterialTheme.typography.bodyMedium,
                  modifier = Modifier.weight(1f),
                )
                Text("${item.amountSar} ${strings.currencySar}", style = MaterialTheme.typography.titleSmall)
                if (draftItems.size > 1) {
                  IconButton(onClick = { draftItems.removeAt(index) }, modifier = Modifier.size(32.dp)) {
                    SoftShadowIcon(
                      imageVector = Icons.Filled.Delete,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.error,
                      size = 18.dp,
                      shadowColor = MaterialTheme.colorScheme.error.copy(alpha = 0.24f),
                    )
                  }
                }
              }
            }
            HorizontalDivider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(if (isAr) "المجموع الفرعي" else "Subtotal", style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
              Text("$subtotal ${strings.currencySar}", style = MaterialTheme.typography.titleSmall)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(if (isAr) "ضريبة القيمة المضافة (${state.vatPct}٪)" else "Saudi VAT (${state.vatPct}%)", style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
              Text("$vatAmount ${strings.currencySar}", style = MaterialTheme.typography.titleSmall)
            }
            HorizontalDivider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(if (isAr) "إجمالي الفاتورة" else "Quote Total", style = MaterialTheme.typography.titleLarge)
              Text("$total ${strings.currencySar}", style = MaterialTheme.typography.titleLarge, color = ext.actionOrange)
            }
          }
        }
      }

      item {
        MostajelCard {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(if (isAr) "إضافة بند أو قطعة غيار" else "Add Labor / Part Line Item", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedTextField(
                value = newItemTitle,
                onValueChange = { newItemTitle = it },
                label = { Text(if (isAr) "الوصف" else "Description") },
                singleLine = true,
                modifier = Modifier.weight(1.4f).testTag("input_quote_line_title"),
              )
              OutlinedTextField(
                value = newItemAmount,
                onValueChange = { newItemAmount = it.filter { ch -> ch.isDigit() } },
                label = { Text(strings.currencySar) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(0.8f).testTag("input_quote_line_amount"),
              )
            }
            SecondaryOutlineButton(
              text = if (isAr) "+ إضافة البند للفاتورة" else "+ Add Line Item",
              onClick = {
                val amt = newItemAmount.toIntOrNull() ?: 0
                if (newItemTitle.isNotBlank() && amt > 0) {
                  draftItems.add(QuoteLineItemUi(newItemTitle.trim(), newItemTitle.trim(), amt))
                  newItemTitle = ""
                  newItemAmount = ""
                }
              },
              modifier = Modifier.testTag("btn_add_quote_line"),
            )
          }
        }
      }

      item {
        PrimaryActionButton(
          text = strings.submitQuoteBtn,
          onClick = { onSubmitQuote(draftItems.toList()) },
          modifier = Modifier.testTag("btn_submit_provider_quote"),
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProviderOnboardingScreen(
  state: MostajelPhase2State,
  onChangeMyStatus: (ProviderStatus) -> Unit,
  onAddKycDoc: (String?) -> Unit,
  onSubmitApplication: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = state.lang == AppLang.AR
  val docPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      onAddKycDoc(uri.lastPathSegment ?: uri.toString())
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(strings.providerOnboardingTitle, style = MaterialTheme.typography.headlineSmall)
        ProviderStatusPill(state.myProviderStatus, state.lang)
      }
    }
    item {
      MostajelCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(if (isAr) "معاينة حالات ملف مقدم الخدمة" else "Preview Provider Account States", style = MaterialTheme.typography.titleMedium)
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ProviderStatus.entries.forEach { st ->
              FilterChip(
                selected = state.myProviderStatus == st,
                onClick = { onChangeMyStatus(st) },
                label = { Text(if (isAr) st.labelAr else st.labelEn) },
              )
            }
          }
        }
      }
    }
    item {
      MostajelCard {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.Badge, contentDescription = null, tint = ext.brandNavy)
            Text(
              text = if (isAr) "المستندات المرفقة (${state.uploadedKycDocs.size})" else "Uploaded KYC Documents (${state.uploadedKycDocs.size})",
              style = MaterialTheme.typography.titleMedium,
            )
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            state.uploadedKycDocs.forEach { doc ->
              Surface(shape = RoundedCornerShape(8.dp), color = ext.successGreenSoft) {
                Text("✓ $doc", style = MaterialTheme.typography.labelSmall, color = ext.successGreen, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
              }
            }
          }
          SecondaryOutlineButton(
            text = if (isAr) "رفع مستند إضافي (Photo Picker)" else "Attach KYC Document (Photo Picker)",
            onClick = {
              docPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.testTag("btn_upload_kyc_doc"),
          )
          PrimaryActionButton(
            text = strings.submitApplicationBtn,
            onClick = onSubmitApplication,
            modifier = Modifier.testTag("btn_submit_kyc"),
          )
        }
      }
    }
  }
}

@Composable
fun ProviderEarningsScreen(state: MostajelPhase2State) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = state.lang == AppLang.AR
  val gross = state.providerWeeklyGrossSar
  val commission = (gross * state.globalCommissionPct) / 100
  val net = gross - commission

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Text(strings.providerEarningsTitle, style = MaterialTheme.typography.headlineSmall)
    }
    item {
      val earningsShape = RoundedCornerShape(28.dp)
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .shadow(14.dp, earningsShape, ambientColor = ext.brandNavy, spotColor = ext.brandNavy)
          .clip(earningsShape)
          .background(Brush.linearGradient(listOf(ext.brandNavy, ext.brandGradientEnd)))
          .padding(22.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = ext.successGreen)
            Text(if (isAr) "صافي أرباح الأسبوع" else "Weekly Net Earnings", color = Color.White.copy(alpha = 0.8f))
          }
          Text("$net ${strings.currencySar}", color = Color.White, style = MaterialTheme.typography.displaySmall)
          Text(
            text = if (isAr) {
              "إجمالي الفواتير: $gross ر.س • عمولة المنصة (${state.globalCommissionPct}٪): $commission ر.س"
            } else {
              "Gross: $gross SAR • Platform Commission (${state.globalCommissionPct}%): $commission SAR"
            },
            color = Color.White.copy(alpha = 0.82f),
            style = MaterialTheme.typography.bodySmall,
          )
        }
      }
    }
    item {
      ProviderEscrowSettlementCard(
        pendingEscrowSar = state.escrowHeldSar,
        availablePayoutSar = state.providerAvailableSar,
        commissionPct = state.globalCommissionPct,
        escrowHolds = state.escrowHolds,
        lang = state.lang,
      )
    }
    item {
      val currentProvider = state.providerApplications.firstOrNull()
      val providerBreakdown = remember(currentProvider, state.orderRatings) {
        ProviderReviewDirectory.buildBreakdown(
          providerId = currentProvider?.id ?: "p1",
          providerNameAr = currentProvider?.nameAr ?: "أحمد العتيبي",
          providerNameEn = currentProvider?.nameEn ?: "Ahmed Al-Otaibi",
          liveRatings = state.orderRatings,
        )
      }
      ProviderRatingBreakdownCard(
        breakdown = providerBreakdown,
        lang = state.lang,
        showReviewsList = true,
        maxReviewsVisible = 5,
      )
    }
  }
}
