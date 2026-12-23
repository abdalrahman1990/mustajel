package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Carpenter
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Plumbing
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.remote.PaymentGatewayMethod
import com.example.ui.components.CardImageSlider
import com.example.ui.components.Clay3DPod
import com.example.ui.components.Clay3DVectorIcon
import com.example.ui.components.EscrowHoldCard
import com.example.ui.components.EscrowProtectionBanner
import com.example.ui.components.EscrowVaultHeroCard
import com.example.ui.components.SliderMediaItem
import com.example.ui.components.InteractiveMapPreview
import com.example.ui.components.MatchingCountdownTimerWidget
import com.example.ui.components.MostajelCard
import com.example.ui.components.MostajelEmptyView
import com.example.ui.components.MostajelErrorView
import com.example.ui.components.MostajelLoadingView
import com.example.ui.components.OrderStatusPill
import com.example.ui.components.PaymentGatewayBadgeRow
import com.example.ui.components.PaymentGatewayTopUpSheet
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.ProviderReviewDirectory
import com.example.ui.components.ProviderReviewsBottomSheet
import com.example.ui.components.LiveSaudiFleetEntryCard
import com.example.ui.components.SaudiLiveGoogleMapTracker
import com.example.ui.components.SecondaryOutlineButton
import com.example.ui.components.Service3DIcon
import com.example.ui.components.SoftShadowIcon
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.ThreeTapStepStrip
import com.example.ui.components.WalletTransactionRow
import com.example.ui.components.claySurface
import com.example.ui.components.floatingClayShadow
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.LocalAppStrings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ViewAgenda
import com.example.ui.components.InteractiveProviderSearchMap
import com.example.ui.model.ProviderSearchMethod
import com.example.ui.model.MostajelPhase2State
import com.example.ui.model.OrderStatus
import com.example.ui.model.ProviderSortMode
import com.example.ui.model.ProviderStatus
import com.example.ui.model.ProviderTypeFilter
import com.example.ui.model.ServiceCategoryUi
import com.example.ui.model.UiPreviewMode
import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.defaultMinSize
import com.example.ui.components.ProviderRatingBottomSheet
import com.example.ui.components.RatingQuickTags
import com.example.ui.model.OrderSummaryUi
import androidx.core.content.ContextCompat
import com.example.domain.DemandZoneCategory
import com.example.domain.LiveFleetCategory
import com.example.domain.OrderLifecycleEngine
import com.example.domain.RiyadhPlace
import com.example.domain.RiyadhPlacesCatalog
import com.example.ui.model.MapScopeMode
import com.example.ui.theme.LocalMostajelColors
import kotlinx.coroutines.delay

import androidx.compose.material.icons.filled.CarRepair
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalCarWash
import androidx.compose.material.icons.filled.PestControl
import androidx.compose.material.icons.filled.Sanitizer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Yard

private enum class HomeServiceGroup(
  val labelAr: String,
  val labelEn: String,
) {
  ALL("الكل", "All"),
  HOME_REPAIR("صيانة المنزل", "Home Repair"),
  CLEANING_CARE("نظافة وحدائق", "Clean & Care"),
  AUTO_ROAD("السيارات والطرق", "Auto & Road"),
  SMART_MOVING("أمان ونقل", "Smart & Move"),
}

private fun serviceGroupFor(slug: String): HomeServiceGroup = when (slug) {
  "plumbing", "electricity", "ac", "carpentry", "maintenance", "painting", "appliances", "solar_heater" -> HomeServiceGroup.HOME_REPAIR
  "cleaning", "pest_control", "sanitization", "gardening", "laundry" -> HomeServiceGroup.CLEANING_CARE
  "towing", "roadside", "car_wash" -> HomeServiceGroup.AUTO_ROAD
  "locksmith", "cctv_smart", "moving" -> HomeServiceGroup.SMART_MOVING
  else -> HomeServiceGroup.HOME_REPAIR
}

@Composable
fun CustomerHomeScreen(
  state: MostajelPhase2State,
  onSelectService: (String) -> Unit,
  onQuickOpenDiscovery: (ProviderSearchMethod) -> Unit,
  onOpenActiveOrder: () -> Unit,
  onOpenOtpLogin: () -> Unit,
  onOpenLiveFleet: () -> Unit = {},
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = state.lang == AppLang.AR
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(HomeServiceGroup.ALL) }
  var upcomingServiceDialog by remember { mutableStateOf<ServiceCategoryUi?>(null) }

  val allActiveServices = state.services.filter { it.isActive }
  val activeServices = remember(allActiveServices, searchQuery, selectedCategory) {
    val q = searchQuery.trim().lowercase()
    allActiveServices.filter { svc ->
      val catMatch = selectedCategory == HomeServiceGroup.ALL || serviceGroupFor(svc.slug) == selectedCategory
      val group = serviceGroupFor(svc.slug)
      val queryMatch = q.isEmpty() ||
        svc.nameEn.lowercase().contains(q) ||
        svc.nameAr.contains(q) ||
        svc.slug.lowercase().contains(q) ||
        group.labelEn.lowercase().contains(q) ||
        group.labelAr.contains(q)
      catMatch && queryMatch
    }
  }
  val configurableServices = state.services.filter { !it.isActive }
  val recommendedPros = remember(state.providerApplications) {
    state.providerApplications
      .filter { it.status == ProviderStatus.APPROVED && it.isOnline }
      .sortedByDescending { it.rating }
      .distinctBy { it.serviceSlugs.firstOrNull() }
      .take(6)
  }

  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 92.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Elevated Porcelain Search Capsule
      item {
        val searchShape = RoundedCornerShape(50)
        Surface(
          shape = searchShape,
          color = ext.cardSurface,
          border = BorderStroke(0.9.dp, ext.cardBorder),
          modifier = Modifier
            .fillMaxWidth()
            .floatingClayShadow(
              shape = searchShape,
              shadowColor = ext.clayShadow,
              elevation = 6.dp,
              cornerRadiusDp = 28.dp,
            ),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = null,
              tint = ext.actionOrange,
              modifier = Modifier.size(20.dp),
            )
            Box(modifier = Modifier.weight(1f)) {
              if (searchQuery.isEmpty()) {
                Text(
                  text = if (isAr) "ابحث عن خدمة (سباكة، كهرباء، سطحة)..." else "Search 18+ curated services...",
                  style = MaterialTheme.typography.bodyMedium,
                  color = ext.mutedText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              BasicTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                  color = MaterialTheme.colorScheme.onSurface,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("search_services_input"),
              )
            }
            if (searchQuery.isNotEmpty()) {
              SoftShadowIcon(
                imageVector = Icons.Filled.Clear,
                contentDescription = "Clear",
                tint = ext.mutedText,
                size = 18.dp,
                shadowColor = Color.Black.copy(alpha = 0.14f),
                modifier = Modifier
                  .minimumInteractiveComponentSize()
                  .clickable { searchQuery = "" },
              )
            }
          }
        }
      }

      // Sleek Tonal Discovery Modes Strip (Map / Smart Match / Name & Area / Compare)
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("home_discovery_methods_row"),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val quickModes = listOf(
            Triple(ProviderSearchMethod.MAP, Icons.Filled.Map, if (isAr) "بحث بالخريطة" else "Map Search"),
            Triple(ProviderSearchMethod.SMART_MATCH, Icons.Filled.Bolt, if (isAr) "أسرع فني قريب" else "Fastest Match"),
            Triple(ProviderSearchMethod.NAME_AREA, Icons.Filled.Search, if (isAr) "بحث بالاسم والحي" else "By Name & Area"),
            Triple(ProviderSearchMethod.LIST, Icons.Filled.ViewAgenda, if (isAr) "مقارنة الأسعار" else "Compare List"),
          )
          quickModes.forEach { (method, icon, label) ->
            val accent = when (method) {
              ProviderSearchMethod.MAP -> ext.actionOrange
              ProviderSearchMethod.SMART_MATCH -> ext.successGreen
              ProviderSearchMethod.NAME_AREA -> ext.skyBlue
              ProviderSearchMethod.LIST -> ext.violetAccent
            }
            val soft = when (method) {
              ProviderSearchMethod.MAP -> ext.actionOrangeSoft
              ProviderSearchMethod.SMART_MATCH -> ext.successGreenSoft
              ProviderSearchMethod.NAME_AREA -> ext.skySoft
              ProviderSearchMethod.LIST -> ext.violetSoft
            }
            Surface(
              shape = RoundedCornerShape(50),
              color = ext.cardSurface,
              border = BorderStroke(0.9.dp, ext.cardBorder),
              onClick = { onQuickOpenDiscovery(method) },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("home_quick_search_${method.name.lowercase()}"),
            ) {
              Row(
                modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(soft),
                  contentAlignment = Alignment.Center,
                ) {
                  SoftShadowIcon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    size = 14.dp,
                    shadowColor = accent.copy(alpha = 0.26f),
                  )
                }
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      // Flagship Obsidian-Emerald Concierge Hero Card
      item {
        val heroShape = RoundedCornerShape(26.dp)
        val heroBrush = Brush.linearGradient(
          listOf(Color(0xFF091A22), Color(0xFF0B3228), Color(0xFF0F4A3A)),
        )
        Surface(
          shape = heroShape,
          border = BorderStroke(1.dp, Color(0xFFD4AF37).copy(alpha = 0.38f)),
          modifier = Modifier
            .fillMaxWidth()
            .floatingClayShadow(
              shape = heroShape,
              shadowColor = Color(0xFF071D17),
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
              Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFFD4AF37).copy(alpha = 0.16f),
                border = BorderStroke(0.8.dp, Color(0xFFD4AF37).copy(alpha = 0.55f)),
              ) {
                Text(
                  text = strings.threeTapBadge,
                  color = Color(0xFFF6DF95),
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              Text(
                text = if (isAr) "أنت في أيدٍ أمينة معنا" else "You are in good hands with us",
                style = MaterialTheme.typography.titleLarge.copy(
                  fontWeight = FontWeight.ExtraBold,
                  lineHeight = 26.sp,
                ),
                color = Color.White,
              )
              Text(
                text = if (isAr) "فنيون معتمدون • ضمان ١٠٪ للتأخير بالمحفظة" else "Verified concierge pros • 10% late SLA credit",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.78f),
              )
              Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.11f),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier
                  .clip(RoundedCornerShape(50))
                  .clickable(onClick = onOpenOtpLogin)
                  .minimumInteractiveComponentSize()
                  .testTag("card_saved_location"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                  SoftShadowIcon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFF5EEAD4),
                    size = 14.dp,
                    shadowColor = Color.Black.copy(alpha = 0.34f),
                  )
                  Text(
                    text = if (isAr) state.pickupAddressAr else state.pickupAddressEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }

            val heroSlides = remember {
              listOf(
                SliderMediaItem(R.drawable.img_hero_emerald_tools_1797116459769, "صيانة منزلية شاملة", "Home Repairs"),
                SliderMediaItem(R.drawable.img_towing_truck_3d_1797116461884, "سطحة ونقل فوري", "Car Towing"),
                SliderMediaItem(R.drawable.img_cleaning_ac_3d_1797116462081, "تكييف وتنظيف عميق", "AC & Cleaning"),
                SliderMediaItem(R.drawable.img_smart_home_3d_1797332623211, "أقفال وكاميرات ذكية", "Smart Security"),
                SliderMediaItem(R.drawable.img_car_care_3d_1797332624896, "غسيل وطوارئ طرق", "Car Care & Road"),
                SliderMediaItem(R.drawable.img_hero_dispatch_1796924656372, "توجيه سريع مباشر", "Instant Dispatch"),
              )
            }
            CardImageSlider(
              items = heroSlides,
              contentDescription = strings.homeHeroTitle,
              cornerRadius = 20.dp,
              shadowColor = Color.Black.copy(alpha = 0.45f),
              showCounterBadge = true,
              showCaptionBadge = true,
              isAr = isAr,
              autoSlideMillis = 4200L,
              sliderTag = "hero_image_slider",
              modifier = Modifier.size(width = 124.dp, height = 148.dp),
            )
          }
        }
      }

      // Upcoming Bookings / Active Order Card
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (isAr) "الحجوزات الحالية" else "Upcoming Bookings",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
            Text(
              text = if (isAr) "التتبع المباشر" else "Live Tracking",
              style = MaterialTheme.typography.labelMedium,
              color = ext.actionOrange,
              modifier = Modifier.clickable(onClick = onOpenActiveOrder),
            )
          }
          MostajelCard(
            borderColor = ext.actionOrange.copy(alpha = 0.25f),
            onClick = onOpenActiveOrder,
            modifier = Modifier.testTag("card_active_order_banner"),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              val bookingSlides = remember(state.activeOrder.serviceSlug) {
                serviceGallerySlidesFor(state.activeOrder.serviceSlug) ?: listOf(
                  SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
                  SliderMediaItem(R.drawable.img_hero_dispatch_1796924656372),
                  SliderMediaItem(R.drawable.img_hero_emerald_tools_1797116459769),
                )
              }
              CardImageSlider(
                items = bookingSlides,
                contentDescription = if (isAr) state.activeOrder.serviceNameAr else state.activeOrder.serviceNameEn,
                cornerRadius = 14.dp,
                shadowColor = ext.actionOrange.copy(alpha = 0.35f),
                showCounterBadge = true,
                isAr = isAr,
                sliderTag = "active_order_image_slider",
                modifier = Modifier.size(64.dp),
              )
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Text(
                  text = if (isAr) state.activeOrder.serviceNameAr else state.activeOrder.serviceNameEn,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                  text = "#${state.activeOrder.code} • ${state.activeOrder.providerName}",
                  style = MaterialTheme.typography.bodySmall,
                  color = ext.mutedText,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              OrderStatusPill(state.activeOrder.status, state.lang)
            }
          }
        }
      }

      // Real-Time Saudi Fleet Tracking Entry Card (Google Maps Live)
      item {
        LiveSaudiFleetEntryCard(
          lang = state.lang,
          onClick = onOpenLiveFleet,
        )
      }

      // Popular Services Header + Category Filter Chips + 2-Column Tile Grid
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = if (isAr) "جميع الخدمات المتاحة" else "All Services",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              )
              Surface(shape = RoundedCornerShape(50), color = ext.skySoft) {
                Text(
                  text = "${activeServices.size}",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = ext.skyBlue,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            Text(
              text = if (isAr) "حجز بـ ٣ خطوات" else "3-Tap Book",
              style = MaterialTheme.typography.labelMedium,
              color = ext.actionOrange,
            )
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .testTag("home_service_category_chips"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            HomeServiceGroup.entries.forEach { group ->
              val isGroupSelected = selectedCategory == group
              FilterChip(
                selected = isGroupSelected,
                onClick = { selectedCategory = group },
                label = { Text(if (isAr) group.labelAr else group.labelEn) },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = ext.brandNavy,
                  selectedLabelColor = Color.White,
                  containerColor = ext.cardSurface,
                  labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                border = FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = isGroupSelected,
                  borderColor = ext.cardBorder,
                  selectedBorderColor = ext.brandNavy,
                ),
                modifier = Modifier.testTag("home_cat_${group.name.lowercase()}"),
              )
            }
          }
        }
      }

      if (activeServices.isEmpty()) {
        item {
          MostajelCard {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = if (isAr) "لا توجد خدمات مطابقة للبحث الحالي" else "No matching services for this filter",
                style = MaterialTheme.typography.titleSmall,
                color = ext.mutedText,
              )
              SecondaryOutlineButton(
                text = if (isAr) "عرض جميع الخدمات" else "Show All Services",
                onClick = {
                  searchQuery = ""
                  selectedCategory = HomeServiceGroup.ALL
                },
                modifier = Modifier.testTag("btn_clear_home_service_search"),
              )
            }
          }
        }
      } else {
        val serviceRows = activeServices.chunked(2)
        items(serviceRows, key = { row -> row.joinToString("_") { it.id } }) { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            pair.forEach { svc ->
              val count = state.providerApplications.count {
                it.status == ProviderStatus.APPROVED && it.isOnline && it.serviceSlugs.contains(svc.slug)
              }
              val fastest = state.providerApplications
                .filter { it.status == ProviderStatus.APPROVED && it.isOnline && it.serviceSlugs.contains(svc.slug) }
                .minOfOrNull { it.estimatedArrivalMins } ?: svc.etaMins
              CompactServiceGridCard(
                service = svc,
                prosCount = count,
                fastestEtaMins = fastest,
                isAr = isAr,
                currency = strings.currencySar,
                onClick = { onSelectService(svc.slug) },
                modifier = Modifier.weight(1f),
              )
            }
            if (pair.size == 1) Spacer(Modifier.weight(1f))
          }
        }
      }

      // Recommended for You Horizontal Carousel
      if (recommendedPros.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = if (isAr) "مقترح لك" else "Recommended for You",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              )
              Text(
                text = if (isAr) "الأعلى تقييماً" else "Top Rated",
                style = MaterialTheme.typography.labelMedium,
                color = ext.actionOrange,
              )
            }
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(recommendedPros, key = { it.id }) { pro ->
                val primarySlug = pro.serviceSlugs.firstOrNull() ?: "plumbing"
                val svcObj = state.services.firstOrNull { it.slug == primarySlug }
                MostajelCard(
                  onClick = { onSelectService(primarySlug) },
                  modifier = Modifier.width(248.dp),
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
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Filled.Star,
                          contentDescription = null,
                          tint = ext.warningAmber,
                          modifier = Modifier.size(16.dp),
                        )
                        Text(
                          text = "${pro.rating}",
                          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        )
                      }
                      Surface(shape = RoundedCornerShape(50), color = ext.actionOrange) {
                        Text(
                          text = if (isAr) "ضمان ١٠٪" else "10% SLA",
                          color = Color.White,
                          style = MaterialTheme.typography.labelSmall,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                      }
                    }
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      val proSlides = remember(primarySlug) {
                        val base = serviceGallerySlidesFor(primarySlug).orEmpty()
                        (listOf(SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376)) + base +
                          listOf(SliderMediaItem(R.drawable.img_hero_dispatch_1796924656372)))
                          .distinctBy { it.drawableRes }
                      }
                      CardImageSlider(
                        items = proSlides,
                        contentDescription = if (isAr) pro.nameAr else pro.nameEn,
                        cornerRadius = 14.dp,
                        shadowColor = ext.clayShadow,
                        showCounterBadge = true,
                        isAr = isAr,
                        sliderTag = "pro_image_slider_${pro.id}",
                        modifier = Modifier.size(width = 76.dp, height = 66.dp),
                      )
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = if (isAr) (svcObj?.nameAr ?: primarySlug) else (svcObj?.nameEn ?: primarySlug),
                          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                          text = if (isAr) "بواسطة ${pro.nameAr}" else "by ${pro.nameEn}",
                          style = MaterialTheme.typography.bodySmall,
                          color = ext.mutedText,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Text(
                        text = "${pro.basePriceSar} ${strings.currencySar}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = ext.actionOrange,
                      )
                      Text(
                        text = if (isAr) "~${pro.estimatedArrivalMins} د" else "~${pro.estimatedArrivalMins} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedText,
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // More Services Row (Configurable from React Admin)
      if (configurableServices.isNotEmpty()) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(strings.comingSoonServicesTitle, style = MaterialTheme.typography.titleSmall, color = ext.mutedText)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              configurableServices.forEach { svc ->
                Surface(
                  shape = RoundedCornerShape(16.dp),
                  color = ext.violetSoft,
                  shadowElevation = 4.dp,
                  border = BorderStroke(1.dp, ext.violetAccent.copy(alpha = 0.28f)),
                  onClick = { upcomingServiceDialog = svc },
                  modifier = Modifier.testTag("coming_soon_chip_${svc.slug}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                  ) {
                    Service3DIcon(slug = svc.slug, modifier = Modifier.size(22.dp))
                    Text(
                      text = if (isAr) svc.nameAr else svc.nameEn,
                      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                      color = ext.violetAccent,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // Signature Obsidian-Emerald Floating Concierge Pill FAB
    val fabShape = RoundedCornerShape(50)
    Row(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(horizontal = 18.dp, vertical = 14.dp)
        .floatingClayShadow(
          shape = fabShape,
          shadowColor = ext.brandNavy,
          elevation = 14.dp,
          cornerRadiusDp = 30.dp,
        )
        .clip(fabShape)
        .background(
          Brush.horizontalGradient(listOf(ext.brandNavy, ext.actionOrange))
        )
        .border(1.dp, Color.White.copy(alpha = 0.35f), fabShape)
        .clickable { onSelectService(activeServices.firstOrNull()?.slug ?: "plumbing") }
        .padding(horizontal = 22.dp, vertical = 14.dp)
        .testTag("fab_quick_order"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      SoftShadowIcon(
        imageVector = Icons.Filled.Bolt,
        contentDescription = null,
        tint = Color(0xFFF6DF95),
        size = 18.dp,
        shadowColor = Color.Black.copy(alpha = 0.36f),
      )
      Text(
        text = if (isAr) "احجز الآن" else "Book Now",
        color = Color.White,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
      )
    }

    upcomingServiceDialog?.let { svc ->
      AlertDialog(
        onDismissRequest = { upcomingServiceDialog = null },
        title = {
          Text(if (isAr) svc.nameAr else svc.nameEn)
        },
        text = {
          Text(
            if (isAr) {
              "تبدأ هذه الخدمة من ${svc.baseFeeSar} ${strings.currencySar} بوصول متوقع خلال ${svc.etaMins} دقيقة، ويمكن تفعيلها مباشرة من لوحة الإدارة."
            } else {
              "Starting from ${svc.baseFeeSar} ${strings.currencySar} (~${svc.etaMins} min ETA). This service can be enabled from the Admin catalog."
            }
          )
        },
        confirmButton = {
          TextButton(onClick = { upcomingServiceDialog = null }) {
            Text(if (isAr) "حسناً" else "Got it")
          }
        },
      )
    }
  }
}

@Composable
private fun CompactServiceGridCard(
  service: ServiceCategoryUi,
  prosCount: Int,
  fastestEtaMins: Int,
  isAr: Boolean,
  currency: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val ext = LocalMostajelColors.current
  val tileShape = RoundedCornerShape(22.dp)
  val (accentColor, softBg) = when (service.slug) {
    "plumbing", "ac", "appliances", "car_wash" -> ext.skyBlue to ext.skySoft
    "electricity", "painting", "cctv_smart", "laundry" -> ext.violetAccent to ext.violetSoft
    "towing", "roadside", "moving", "solar_heater" -> ext.actionOrange to ext.actionOrangeSoft
    "carpentry", "pest_control", "gardening" -> ext.limeAccent to ext.limeSoft
    "cleaning", "sanitization", "maintenance", "locksmith" -> ext.successGreen to ext.successGreenSoft
    else -> ext.violetAccent to ext.violetSoft
  }

  Surface(
    shape = tileShape,
    color = ext.cardSurface,
    border = BorderStroke(0.9.dp, ext.cardBorder),
    modifier = modifier
      .floatingClayShadow(
        shape = tileShape,
        shadowColor = ext.clayShadow,
        elevation = 8.dp,
        cornerRadiusDp = 22.dp,
      )
      .clip(tileShape)
      .clickable(onClick = onClick)
      .testTag("service_card_${service.slug}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      horizontalAlignment = Alignment.Start,
      verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(50),
          color = ext.cardSurfaceBottom,
          border = BorderStroke(0.8.dp, ext.cardBorder),
        ) {
          Text(
            text = "${service.baseFeeSar} $currency",
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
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
            text = if (isAr) "~$fastestEtaMins د" else "~$fastestEtaMins m",
            color = ext.successGreen,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          )
        }
      }

      val serviceImageRes = remember(service.slug) { serviceSingleImageFor(service.slug) }
      val imageFrameShape = RoundedCornerShape(16.dp)
      val frameBg = remember(service.slug, softBg) {
        serviceImageBackdropFor(service.slug) ?: softBg.copy(alpha = 0.50f)
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(4f / 3f)
          .clip(imageFrameShape)
          .background(frameBg)
          .border(0.8.dp, ext.cardBorder.copy(alpha = 0.55f), imageFrameShape)
          .testTag("service_image_${service.slug}"),
        contentAlignment = Alignment.Center,
      ) {
        if (serviceImageRes != null) {
          Image(
            painter = painterResource(id = serviceImageRes),
            contentDescription = if (isAr) service.nameAr else service.nameEn,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
          )
        } else {
          Service3DIcon(
            slug = service.slug,
            modifier = Modifier.size(56.dp),
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = if (isAr) service.nameAr else service.nameEn,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (isAr) "$prosCount مزودين متاحين" else "$prosCount pros available",
          style = MaterialTheme.typography.labelSmall,
          color = ext.mutedText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun CustomerOrderConfirmScreen(
  state: MostajelPhase2State,
  onSelectSearchMethod: (ProviderSearchMethod) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onSelectRadiusKm: (Int) -> Unit,
  onSelectSortMode: (ProviderSortMode) -> Unit,
  onSelectTypeFilter: (ProviderTypeFilter) -> Unit,
  onToggleMinRating48: () -> Unit,
  onToggleUnder15Mins: () -> Unit,
  onResetFilters: () -> Unit,
  onSelectProvider: (String) -> Unit,
  onSelectPickupPlace: (RiyadhPlace) -> Unit,
  onUpdatePickupFromGps: (Double, Double) -> Unit,
  onSelectDropoffWorkshop: (RiyadhPlace) -> Unit,
  onUpdateLaundryDetails: (String, String, Int, String) -> Unit,
  onToggleHeatmap: () -> Unit = {},
  onSelectHeatmapCategory: (DemandZoneCategory) -> Unit = {},
  onSelectMapScope: (MapScopeMode) -> Unit = {},
  onSelectHeatmapHotspot: (String) -> Unit = {},
  onOrderNow: () -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val context = LocalContext.current
  val isAr = state.lang == AppLang.AR
  val activeSvc = state.services.firstOrNull { it.slug == state.selectedServiceSlug }
  val isTowing = activeSvc?.requiresDropoff == true || state.selectedServiceSlug == "towing"
  val isLaundry = activeSvc?.requiresLaundryBag == true || state.selectedServiceSlug == "laundry"
  val sortedProviders = state.sortedProvidersForSelectedService()
  val svcTitle = if (isAr) activeSvc?.nameAr ?: "" else activeSvc?.nameEn ?: ""
  var reviewsProviderId by remember { mutableStateOf<String?>(null) }

  val gpsPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions(),
  ) { grants ->
    val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
      grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    if (granted) {
      readLastKnownOrDefaultLocation(context) { lat, lng ->
        onUpdatePickupFromGps(lat, lng)
      }
    }
  }

  Column(modifier = Modifier.fillMaxSize()) {
    SubScreenHeader(
      title = "$svcTitle — ${strings.confirmOrderTitle}",
      subtitle = if (isAr) state.pickupAddressAr else state.pickupAddressEn,
      onBack = onBack,
    )

    ThreeTapStepStrip(
      activeStep = 2,
      steps = if (isAr) listOf("الخدمة", "المزود والموقع", "تأكيد") else listOf("Service", "Provider & Pin", "Confirm"),
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
    )

    LazyColumn(
      modifier = Modifier.weight(1f),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Search Method Switcher & Keyword / Area Search Card
      item {
        MostajelCard(modifier = Modifier.testTag("provider_search_methods_card")) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = if (isAr) "طرق البحث عن مزود الخدمة" else "Ways to Find a Provider",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              )
              Surface(shape = RoundedCornerShape(50), color = ext.skySoft) {
                Text(
                  text = if (isAr) "${sortedProviders.size} متاح" else "${sortedProviders.size} found",
                  style = MaterialTheme.typography.labelSmall,
                  color = ext.skyBlue,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }

            // 4 Discovery Methods
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("provider_search_methods_bar"),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              val methods = listOf(
                ProviderSearchMethod.MAP to Icons.Filled.Map,
                ProviderSearchMethod.LIST to Icons.Filled.ViewAgenda,
                ProviderSearchMethod.NAME_AREA to Icons.Filled.Search,
                ProviderSearchMethod.SMART_MATCH to Icons.Filled.Bolt,
              )
              methods.forEach { (method, icon) ->
                FilterChip(
                  selected = state.providerSearchMethod == method,
                  onClick = { onSelectSearchMethod(method) },
                  leadingIcon = {
                    val tint = LocalContentColor.current
                    SoftShadowIcon(
                      imageVector = icon,
                      contentDescription = null,
                      tint = tint,
                      size = 16.dp,
                      shadowColor = Color.Black.copy(alpha = if (state.providerSearchMethod == method) 0.22f else 0.14f),
                    )
                  },
                  label = { Text(if (isAr) method.labelAr else method.labelEn) },
                  modifier = Modifier.testTag("search_method_${method.name.lowercase()}"),
                )
              }
            }

            // Keyword / District Search Box
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = ext.cardSurfaceBottom,
              border = BorderStroke(1.dp, ext.cardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.Search, contentDescription = null, tint = ext.mutedText, modifier = Modifier.size(18.dp))
                Box(modifier = Modifier.weight(1f)) {
                  if (state.providerSearchQuery.isEmpty()) {
                    Text(
                      text = if (isAr) "ابحث باسم الفني، الشركة، أو الحي (العليا، الورود)..." else "Search by provider name or area (Olaya, Wurud)...",
                      style = MaterialTheme.typography.bodySmall,
                      color = ext.mutedText,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  BasicTextField(
                    value = state.providerSearchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(
                      color = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("provider_search_input"),
                  )
                }
                if (state.providerSearchQuery.isNotEmpty()) {
                  SoftShadowIcon(
                    imageVector = Icons.Filled.Clear,
                    contentDescription = "Clear search",
                    tint = ext.mutedText,
                    size = 18.dp,
                    shadowColor = Color.Black.copy(alpha = 0.14f),
                    modifier = Modifier
                      .minimumInteractiveComponentSize()
                      .clickable { onSearchQueryChange("") }
                      .testTag("btn_clear_provider_search"),
                  )
                }
              }
            }

            // Quick Neighborhood Chips when searching by Name & Area
            if (state.providerSearchMethod == ProviderSearchMethod.NAME_AREA) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                val quickAreas = if (isAr) {
                  listOf("العليا", "السليمانية", "الورود", "كافد")
                } else {
                  listOf("Al Olaya", "Al Sulaimaniyah", "Al Wurud", "KAFD")
                }
                quickAreas.forEach { area ->
                  FilterChip(
                    selected = state.providerSearchQuery.equals(area, ignoreCase = true),
                    onClick = {
                      if (state.providerSearchQuery.equals(area, ignoreCase = true)) {
                        onSearchQueryChange("")
                      } else {
                        onSearchQueryChange(area)
                      }
                    },
                    label = { Text(area) },
                    modifier = Modifier.testTag("area_chip_${area.lowercase().replace(" ", "_")}"),
                  )
                }
              }
            }
          }
        }
      }

      // Interactive Map Discovery View (Primary for MAP and SMART_MATCH modes)
      if (state.providerSearchMethod == ProviderSearchMethod.MAP) {
        item {
          InteractiveProviderSearchMap(
            providers = sortedProviders,
            selectedProviderId = state.selectedProviderId,
            pickupLat = state.pickupLat,
            pickupLng = state.pickupLng,
            radiusKm = state.providerSearchRadiusKm,
            isAr = isAr,
            isDarkMode = state.darkMode,
            currencySar = strings.currencySar,
            onSelectProvider = onSelectProvider,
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

      // Smart Auto-Match Podium (when SMART_MATCH is selected)
      if (state.providerSearchMethod == ProviderSearchMethod.SMART_MATCH && sortedProviders.isNotEmpty()) {
        item {
          val fastest = sortedProviders.minByOrNull { it.estimatedArrivalMins }
          val topRated = sortedProviders.maxByOrNull { it.rating }
          val bestPrice = sortedProviders.minByOrNull { it.basePriceSar }
          val spotlight = listOfNotNull(
            fastest?.let { Triple(if (isAr) "أسرع وصول" else "Fastest ETA", ext.successGreen, it) },
            topRated?.let { Triple(if (isAr) "الأعلى تقييماً" else "Top Rated", ext.violetAccent, it) },
            bestPrice?.let { Triple(if (isAr) "الأوفر سعراً" else "Best Value", ext.skyBlue, it) },
          ).distinctBy { it.third.id }

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = if (isAr) "أفضل المطابقات الفورية حسب موقعك" else "Top Instant Matches Near Your Pin",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              spotlight.forEach { (badge, tint, pro) ->
                val active = state.selectedProviderId == pro.id
                MostajelCard(
                  borderColor = if (active) tint else tint.copy(alpha = 0.35f),
                  onClick = { onSelectProvider(pro.id) },
                  modifier = Modifier
                    .width(205.dp)
                    .testTag("smart_match_${pro.id}"),
                ) {
                  Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Surface(shape = RoundedCornerShape(50), color = tint) {
                      Text(
                        text = badge,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                      )
                    }
                    Text(
                      text = if (isAr) pro.nameAr else pro.nameEn,
                      style = MaterialTheme.typography.titleSmall,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = if (isAr) "${pro.distanceKm} كم • ~${pro.estimatedArrivalMins} دقيقة" else "${pro.distanceKm} km • ~${pro.estimatedArrivalMins} min",
                      style = MaterialTheme.typography.labelSmall,
                      color = ext.successGreen,
                    )
                    Text(
                      text = "${pro.basePriceSar} ${strings.currencySar} • ★ ${pro.rating}",
                      style = MaterialTheme.typography.labelMedium,
                      color = ext.brandNavy,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Dedicated Filtering, Radius & Sorting Toolbar above the provider list
      item {
        MostajelCard(modifier = Modifier.testTag("provider_filter_sort_toolbar")) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Filled.SwapVert, contentDescription = null, tint = ext.actionOrange, modifier = Modifier.size(18.dp))
                Text(
                  text = if (isAr) "مزودو الخدمة (${sortedProviders.size})" else "Providers (${sortedProviders.size})",
                  style = MaterialTheme.typography.titleMedium,
                )
              }
              if (state.hasActiveProviderFilters) {
                Surface(
                  shape = RoundedCornerShape(50),
                  color = ext.actionOrangeSoft,
                  onClick = onResetFilters,
                  modifier = Modifier.testTag("btn_reset_provider_filters"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    SoftShadowIcon(
                      imageVector = Icons.Filled.Clear,
                      contentDescription = null,
                      tint = ext.actionOrange,
                      size = 14.dp,
                      shadowColor = ext.actionOrange.copy(alpha = 0.26f),
                    )
                    Text(
                      text = if (isAr) "إعادة ضبط" else "Reset",
                      style = MaterialTheme.typography.labelSmall,
                      color = ext.actionOrange,
                    )
                  }
                }
              }
            }

            // Search Radius Selector (3km, 6km, 10km, All)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Filled.Radar, contentDescription = null, tint = ext.skyBlue, modifier = Modifier.size(17.dp))
              listOf(3, 6, 10, 25).forEach { kmOption ->
                val label = when {
                  kmOption >= 25 && isAr -> "كل الرياض"
                  kmOption >= 25 -> "All Riyadh"
                  isAr -> "ضمن $kmOption كم"
                  else -> "Within $kmOption km"
                }
                FilterChip(
                  selected = state.providerSearchRadiusKm == kmOption,
                  onClick = { onSelectRadiusKm(kmOption) },
                  label = { Text(label) },
                  modifier = Modifier.testTag("radius_chip_${kmOption}"),
                )
              }
            }

            // Sort Row (Fastest Arrival, Highest Rating, Lowest Price, Nearest & Fastest)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              val sortOptions = listOf(
                Triple(ProviderSortMode.SHORTEST_ETA, Icons.Filled.Schedule, if (isAr) ProviderSortMode.SHORTEST_ETA.labelAr else ProviderSortMode.SHORTEST_ETA.labelEn),
                Triple(ProviderSortMode.HIGHEST_RATING, Icons.Filled.Star, if (isAr) ProviderSortMode.HIGHEST_RATING.labelAr else ProviderSortMode.HIGHEST_RATING.labelEn),
                Triple(ProviderSortMode.LOWEST_PRICE, Icons.Filled.AttachMoney, if (isAr) ProviderSortMode.LOWEST_PRICE.labelAr else ProviderSortMode.LOWEST_PRICE.labelEn),
                Triple(ProviderSortMode.NEAREST_AND_FASTEST, Icons.Filled.NearMe, if (isAr) ProviderSortMode.NEAREST_AND_FASTEST.labelAr else ProviderSortMode.NEAREST_AND_FASTEST.labelEn),
              )
              sortOptions.forEach { (mode, icon, label) ->
                FilterChip(
                  selected = state.providerSortMode == mode,
                  onClick = { onSelectSortMode(mode) },
                  leadingIcon = {
                    val tint = LocalContentColor.current
                    SoftShadowIcon(
                      imageVector = icon,
                      contentDescription = null,
                      tint = tint,
                      size = 16.dp,
                      shadowColor = Color.Black.copy(alpha = if (state.providerSortMode == mode) 0.22f else 0.14f),
                    )
                  },
                  label = { Text(label) },
                  modifier = Modifier.testTag("sort_mode_${mode.name.lowercase()}"),
                )
              }
            }

            HorizontalDivider(color = ext.cardBorder.copy(alpha = 0.7f))

            // Filter Row (Provider Type, 4.8+ Rating, <= 15 min Arrival)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Filled.FilterList, contentDescription = null, tint = ext.mutedText, modifier = Modifier.size(18.dp))
              ProviderTypeFilter.entries.forEach { typeFilter ->
                val icon = when (typeFilter) {
                  ProviderTypeFilter.ALL -> null
                  ProviderTypeFilter.INDIVIDUAL -> Icons.Filled.Person
                  ProviderTypeFilter.COMPANY -> Icons.Filled.Business
                }
                FilterChip(
                  selected = state.providerTypeFilter == typeFilter,
                  onClick = { onSelectTypeFilter(typeFilter) },
                  leadingIcon = icon?.let {
                    {
                      val tint = LocalContentColor.current
                      SoftShadowIcon(
                        imageVector = it,
                        contentDescription = null,
                        tint = tint,
                        size = 15.dp,
                        shadowColor = Color.Black.copy(alpha = if (state.providerTypeFilter == typeFilter) 0.22f else 0.14f),
                      )
                    }
                  },
                  label = { Text(if (isAr) typeFilter.labelAr else typeFilter.labelEn) },
                  modifier = Modifier.testTag("filter_type_${typeFilter.name.lowercase()}"),
                )
              }
              FilterChip(
                selected = state.filterMinRating48,
                onClick = onToggleMinRating48,
                leadingIcon = {
                  val tint = LocalContentColor.current
                  SoftShadowIcon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = tint,
                    size = 15.dp,
                    shadowColor = Color.Black.copy(alpha = if (state.filterMinRating48) 0.22f else 0.14f),
                  )
                },
                label = { Text("4.8+") },
                modifier = Modifier.testTag("filter_min_rating_48"),
              )
              FilterChip(
                selected = state.filterUnder15Mins,
                onClick = onToggleUnder15Mins,
                leadingIcon = {
                  val tint = LocalContentColor.current
                  SoftShadowIcon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = tint,
                    size = 15.dp,
                    shadowColor = Color.Black.copy(alpha = if (state.filterUnder15Mins) 0.22f else 0.14f),
                  )
                },
                label = { Text(if (isAr) "≤ ١٥ د" else "≤ 15 min") },
                modifier = Modifier.testTag("filter_under_15_min"),
              )
            }
          }
        }
      }

      if (sortedProviders.isEmpty()) {
        item {
          Surface(shape = RoundedCornerShape(14.dp), color = ext.warningAmberSoft, modifier = Modifier.fillMaxWidth()) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = strings.noProvidersForService,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.warningAmber,
              )
              if (state.hasActiveProviderFilters) {
                SecondaryOutlineButton(
                  text = if (isAr) "إعادة ضبط الفلاتر" else "Reset Filters",
                  onClick = onResetFilters,
                  modifier = Modifier.testTag("btn_empty_reset_filters"),
                )
              }
            }
          }
        }
      } else {
        items(sortedProviders.size, key = { idx -> sortedProviders[idx].id }) { index ->
          val provider = sortedProviders[index]
          val isSelected = state.selectedProviderId == provider.id || (state.selectedProviderId == null && index == 0)
          MostajelCard(
            borderColor = when {
              isSelected -> ext.actionOrange
              index == 0 -> ext.successGreen.copy(alpha = 0.6f)
              else -> null
            },
            onClick = { onSelectProvider(provider.id) },
            modifier = Modifier.testTag("provider_option_${provider.id}"),
          ) {
            Column(
              modifier = Modifier
                .background(if (isSelected) ext.actionOrangeSoft.copy(alpha = 0.45f) else Color.Transparent)
                .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isSelected) ext.actionOrange else ext.mutedText,
                    modifier = Modifier.size(22.dp),
                  )
                  Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(
                        text = if (isAr) provider.nameAr else provider.nameEn,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      if (index == 0) {
                        Surface(shape = RoundedCornerShape(50), color = ext.successGreen) {
                          Text(
                            text = if (isAr) "الأقرب والأسرع" else "Fastest",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                          )
                        }
                      }
                    }
                    Text(
                      text = if (isAr) "${provider.typeLabelAr} • ${provider.districtAr}" else "${provider.typeLabelEn} • ${provider.districtEn}",
                      style = MaterialTheme.typography.labelSmall,
                      color = ext.mutedText,
                    )
                  }
                }
                Text(
                  text = "${provider.basePriceSar} ${strings.currencySar}",
                  style = MaterialTheme.typography.titleMedium,
                  color = ext.brandNavy,
                )
              }

              // Metric Chips Row: Distance + Live ETA + Rating
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                MetricMiniChip(
                  icon = Icons.Filled.NearMe,
                  text = if (isAr) "${provider.distanceKm} كم" else "${provider.distanceKm} km",
                  tint = ext.brandNavy,
                  bg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                )
                MetricMiniChip(
                  icon = Icons.Filled.Schedule,
                  text = if (isAr) "وصول ~${provider.estimatedArrivalMins} د" else "ETA ~${provider.estimatedArrivalMins} min",
                  tint = ext.successGreen,
                  bg = ext.successGreenSoft,
                )
                Surface(
                  shape = RoundedCornerShape(50),
                  color = ext.actionOrangeSoft,
                  onClick = { reviewsProviderId = provider.id },
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("reviews_button_${provider.id}"),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    SoftShadowIcon(
                      imageVector = Icons.Filled.Star,
                      contentDescription = null,
                      tint = ext.warningAmber,
                      size = 14.dp,
                      shadowColor = ext.warningAmber.copy(alpha = 0.30f),
                    )
                    Text(
                      text = if (isAr) "${provider.rating} • مراجعات" else "${provider.rating} • Reviews",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = ext.actionOrange,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Tap 2: Pin Location Picker (GPS + Saved Riyadh Places)
      item {
        MostajelCard {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(strings.pickupPinLabel, style = MaterialTheme.typography.titleSmall)
              Surface(
                shape = RoundedCornerShape(50),
                color = ext.actionOrangeSoft,
                onClick = {
                  val fineOk = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                  val coarseOk = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                  if (fineOk || coarseOk) {
                    readLastKnownOrDefaultLocation(context) { lat, lng -> onUpdatePickupFromGps(lat, lng) }
                  } else {
                    gpsPermissionLauncher.launch(
                      arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                    )
                  }
                },
                modifier = Modifier.testTag("btn_detect_gps"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  SoftShadowIcon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = null,
                    tint = ext.actionOrange,
                    size = 15.dp,
                    shadowColor = ext.actionOrange.copy(alpha = 0.26f),
                  )
                  Text(if (isAr) "موقعي GPS" else "Use GPS", style = MaterialTheme.typography.labelSmall, color = ext.actionOrange)
                }
              }
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              RiyadhPlacesCatalog.savedPlaces.forEach { place ->
                val selected = state.pickupAddressEn == place.addressEn
                FilterChip(
                  selected = selected,
                  onClick = { onSelectPickupPlace(place) },
                  label = { Text(if (isAr) place.labelAr else place.labelEn) },
                  modifier = Modifier.testTag("chip_pickup_${place.id}"),
                )
              }
            }
            val gpsMsg = if (isAr) state.gpsStatusAr else state.gpsStatusEn
            if (!gpsMsg.isNullOrBlank()) {
              Text(gpsMsg, style = MaterialTheme.typography.labelSmall, color = ext.successGreen)
            }
          }
        }
      }

      if (state.providerSearchMethod != ProviderSearchMethod.MAP) {
        item {
          InteractiveProviderSearchMap(
            providers = sortedProviders,
            selectedProviderId = state.selectedProviderId,
            pickupLat = state.pickupLat,
            pickupLng = state.pickupLng,
            radiusKm = state.providerSearchRadiusKm,
            isAr = isAr,
            isDarkMode = state.darkMode,
            currencySar = strings.currencySar,
            onSelectProvider = onSelectProvider,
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
      } else if (isTowing) {
        item {
          InteractiveMapPreview(
            showDropoff = true,
            radiusKm = state.providerSearchRadiusKm.coerceAtMost(12),
            etaMins = state.activeOrder.etaMins,
            lat = state.pickupLat,
            lng = state.pickupLng,
            slaCreditPct = state.slaLateCreditPct,
          )
        }
      }

      if (isTowing) {
        item {
          MostajelCard {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(strings.dropoffPinLabel, style = MaterialTheme.typography.labelMedium, color = ext.mutedText)
              Text(if (isAr) state.dropoffAddressAr else state.dropoffAddressEn, style = MaterialTheme.typography.titleSmall)
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                RiyadhPlacesCatalog.dropoffWorkshops.forEach { ws ->
                  FilterChip(
                    selected = state.dropoffAddressEn == ws.addressEn,
                    onClick = { onSelectDropoffWorkshop(ws) },
                    label = { Text(if (isAr) ws.labelAr else ws.labelEn) },
                    modifier = Modifier.testTag("chip_dropoff_${ws.id}"),
                  )
                }
              }
              Text(
                text = if (isAr) {
                  "المسافة المحسوبة: ${state.activeOrder.distanceKm ?: 11.4} كم (تسعير حسب المسافة + صور إلزامية قبل/بعد)"
                } else {
                  "Computed distance: ${state.activeOrder.distanceKm ?: 11.4} km (distance pricing + before/after photos)"
                },
                style = MaterialTheme.typography.bodySmall,
                color = ext.actionOrange,
              )
            }
          }
        }
      }

      if (isLaundry) {
        item {
          MostajelCard {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = if (isAr) "تفاصيل الغسيل والمواعيد والكيس المختوم" else "Laundry Slots, Count & Bag Seal",
                style = MaterialTheme.typography.titleSmall,
              )
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf("16:00 - 18:00", "18:00 - 20:00", "20:00 - 22:00").forEach { slot ->
                  FilterChip(
                    selected = state.laundryPickupSlot == slot,
                    onClick = {
                      onUpdateLaundryDetails(slot, state.laundryDeliverySlot, state.laundryItemCount, state.laundryBagCode)
                    },
                    label = { Text(slot) },
                  )
                }
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                  value = state.laundryItemCount.toString(),
                  onValueChange = { txt ->
                    onUpdateLaundryDetails(
                      state.laundryPickupSlot,
                      state.laundryDeliverySlot,
                      txt.filter { ch -> ch.isDigit() }.toIntOrNull() ?: 1,
                      state.laundryBagCode,
                    )
                  },
                  label = { Text(if (isAr) "عدد القطع" else "Items") },
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                  value = state.laundryBagCode,
                  onValueChange = { code ->
                    onUpdateLaundryDetails(state.laundryPickupSlot, state.laundryDeliverySlot, state.laundryItemCount, code)
                  },
                  label = { Text(if (isAr) "رمز الكيس" else "Bag Code") },
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      item {
        Surface(shape = RoundedCornerShape(14.dp), color = ext.successGreenSoft, modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = ext.successGreen)
            Text(strings.slaPromiseBanner, style = MaterialTheme.typography.bodySmall, color = ext.successGreen)
          }
        }
      }
    }

    // Floating Detached Clay Bottom Action Dock
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp)
        .claySurface(
          shape = RoundedCornerShape(28.dp),
          elevation = 18.dp,
          cornerRadiusDp = 28.dp,
        ),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val activeProv = sortedProviders.firstOrNull { it.id == state.selectedProviderId } ?: sortedProviders.firstOrNull()
          val etaUnit = if (isAr) "دقيقة" else "min"
          val distSuffix = activeProv?.let { p ->
            if (isAr) " • ${p.distanceKm} كم" else " • ${p.distanceKm} km"
          } ?: ""
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = activeProv?.let { if (isAr) it.nameAr else it.nameEn } ?: state.activeOrder.providerName,
              style = MaterialTheme.typography.titleSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${strings.etaLabel}: ~${activeProv?.estimatedArrivalMins ?: state.activeOrder.etaMins} $etaUnit$distSuffix",
              style = MaterialTheme.typography.labelMedium,
              color = ext.successGreen,
            )
          }
          Text(
            text = "${state.activeOrder.estimatedRangeSar} ${strings.currencySar}",
            style = MaterialTheme.typography.titleMedium,
            color = ext.brandNavy,
          )
        }
        PrimaryActionButton(
          text = strings.orderNowBtn,
          onClick = onOrderNow,
          modifier = Modifier.testTag("btn_order_now"),
        )
      }
    }
  }

  val targetReviewsProvider = reviewsProviderId?.let { id ->
    state.providerApplications.firstOrNull { it.id == id }
  }
  if (targetReviewsProvider != null) {
    val breakdown = remember(targetReviewsProvider, state.orderRatings) {
      ProviderReviewDirectory.buildBreakdown(
        providerId = targetReviewsProvider.id,
        providerNameAr = targetReviewsProvider.nameAr,
        providerNameEn = targetReviewsProvider.nameEn,
        liveRatings = state.orderRatings,
      )
    }
    ProviderReviewsBottomSheet(
      providerName = if (isAr) targetReviewsProvider.nameAr else targetReviewsProvider.nameEn,
      breakdown = breakdown,
      lang = state.lang,
      onDismiss = { reviewsProviderId = null },
    )
  }
}

@Composable
private fun MetricMiniChip(
  icon: ImageVector,
  text: String,
  tint: Color,
  bg: Color,
) {
  Surface(shape = RoundedCornerShape(10.dp), color = bg) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
      Text(text = text, style = MaterialTheme.typography.labelSmall, color = tint)
    }
  }
}

@Composable
fun CustomerDispatchRadarScreen(
  state: MostajelPhase2State,
  onTickCountdown: () -> Unit,
  onWidenRadius: () -> Unit,
  onSimulateAccepted: () -> Unit,
  onCancel: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = state.lang == AppLang.AR

  LaunchedEffect(state.activeOrder.status == OrderStatus.NEW) {
    while (true) {
      delay(1000L)
      onTickCountdown()
    }
  }

  Column(modifier = Modifier.fillMaxSize()) {
    SubScreenHeader(
      title = strings.findingProviderTitle,
      subtitle = "#${state.activeOrder.code}",
      onBack = onCancel,
    )

    ThreeTapStepStrip(
      activeStep = 3,
      steps = if (isAr) listOf("الخدمة", "المزود والموقع", "جاري التوجيه") else listOf("Service", "Provider & Pin", "Dispatching"),
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
    )

    LazyColumn(
      modifier = Modifier.weight(1f),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        InteractiveMapPreview(
          showDropoff = state.selectedServiceSlug == "towing",
          radiusKm = state.activeOrder.radiusKm,
          etaMins = state.activeOrder.etaMins,
          animatePulse = true,
          lat = state.pickupLat,
          lng = state.pickupLng,
          slaCreditPct = state.slaLateCreditPct,
        )
      }
      item {
        MostajelCard {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            MatchingCountdownTimerWidget(
              secondsRemaining = state.matchingSecondsRemaining,
              wave = state.matchingWave,
              radiusKm = state.activeOrder.radiusKm,
              isAr = isAr,
            )
            if (state.activeOrder.radiusKm > 3) {
              Surface(shape = RoundedCornerShape(12.dp), color = ext.warningAmberSoft) {
                Text(
                  text = strings.radiusExpandedBanner,
                  style = MaterialTheme.typography.bodySmall,
                  color = ext.warningAmber,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }
            SecondaryOutlineButton(
              text = if (isAr) {
                "توسيع النطاق الآن (${state.activeOrder.radiusKm} كم)"
              } else {
                "Widen Search Radius Now (${state.activeOrder.radiusKm} km)"
              },
              onClick = onWidenRadius,
              modifier = Modifier.testTag("btn_widen_radius"),
            )
            PrimaryActionButton(
              text = strings.simulateAcceptBtn,
              onClick = onSimulateAccepted,
              containerColor = ext.successGreen,
              modifier = Modifier.testTag("btn_simulate_accept"),
            )
            SecondaryOutlineButton(
              text = strings.cancelOrderBtn,
              onClick = onCancel,
              modifier = Modifier.testTag("btn_cancel_radar"),
            )
          }
        }
      }
    }
  }
}

@Composable
fun CustomerLiveTrackingScreen(
  state: MostajelPhase2State,
  onOpenChat: () -> Unit,
  onOpenPriceApproval: () -> Unit,
  onSimulateLateSla: () -> Unit,
  onGoCheckout: () -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val order = state.activeOrder
  val isAr = state.lang == AppLang.AR

  Column(modifier = Modifier.fillMaxSize()) {
    SubScreenHeader(
      title = strings.liveTrackingTitle,
      subtitle = "#${order.code}",
      onBack = onBack,
      trailingContent = { OrderStatusPill(order.status, state.lang) },
    )

    LazyColumn(
      modifier = Modifier.weight(1f),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        SaudiLiveGoogleMapTracker(
          lang = state.lang,
          isDarkMode = state.darkMode,
          customerLat = state.pickupLat,
          customerLng = state.pickupLng,
          dropoffLat = if (order.serviceSlug == "towing") state.dropoffLat else null,
          dropoffLng = if (order.serviceSlug == "towing") state.dropoffLng else null,
          activeOrderCode = order.code,
          initialCategory = if (order.serviceSlug == "towing") {
            LiveFleetCategory.TOW_TRUCK
          } else {
            LiveFleetCategory.MAINTENANCE
          },
          mapHeight = 290.dp,
          showCitySelector = true,
          showCategoryFilter = true,
          showSelectedUnitCard = true,
        )
      }

      // Provider Quick Contact Card
      item {
        MostajelCard {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
              Box(
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .background(ext.brandNavy),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = order.providerName.take(2),
                  color = Color.White,
                  style = MaterialTheme.typography.titleSmall,
                )
              }
              Column {
                Text(order.providerName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                  text = if (isAr) "وصول خلال ~${order.etaMins} دقيقة • ★ 4.9" else "Arriving ~${order.etaMins} min • ★ 4.9",
                  style = MaterialTheme.typography.bodySmall,
                  color = ext.successGreen,
                )
              }
            }
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = ext.actionOrangeSoft,
              onClick = onOpenChat,
              modifier = Modifier.testTag("btn_open_chat_from_tracking"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                SoftShadowIcon(
                  imageVector = Icons.AutoMirrored.Filled.Chat,
                  contentDescription = strings.chatTitle,
                  tint = ext.actionOrange,
                  size = 18.dp,
                  shadowColor = ext.actionOrange.copy(alpha = 0.26f),
                )
                Text(if (isAr) "محادثة" else "Chat", color = ext.actionOrange, style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }

      if (order.lateSlaTriggered) {
        item {
          Surface(shape = RoundedCornerShape(14.dp), color = ext.successGreenSoft, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.successGreen)
              Text(
                text = if (isAr) "تمت إضافة تعويض التأخير ١٠٪ (+${order.slaCreditSar.toInt()} ر.س) إلى محفظتك" else "10% Late SLA Credit (+${order.slaCreditSar.toInt()} SAR) added to your wallet",
                style = MaterialTheme.typography.bodySmall,
                color = ext.successGreen,
              )
            }
          }
        }
      }

      // Connected Visual Timeline Stepper
      item {
        MostajelCard {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = if (isAr) "مراحل التنفيذ المباشرة" else "Live Execution Timeline",
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(8.dp))
            val steps = listOf(
              OrderStatus.ACCEPTED,
              OrderStatus.ON_THE_WAY,
              OrderStatus.INSPECTING,
              OrderStatus.AWAITING_PRICE_APPROVAL,
              OrderStatus.IN_PROGRESS,
              OrderStatus.COMPLETED,
            )
            steps.forEachIndexed { idx, step ->
              val isDone = step.ordinal < order.status.ordinal
              val isCurrent = step == order.status
              Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Box(
                    modifier = Modifier
                      .size(20.dp)
                      .clip(CircleShape)
                      .background(
                        when {
                          isCurrent -> ext.actionOrange
                          isDone -> ext.successGreen
                          else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                        }
                      ),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (isDone) {
                      Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                  }
                  if (idx < steps.lastIndex) {
                    Box(
                      modifier = Modifier
                        .width(2.dp)
                        .height(22.dp)
                        .background(if (isDone) ext.successGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    )
                  }
                }
                Text(
                  text = if (isAr) step.labelAr else step.labelEn,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                  color = if (isCurrent) ext.actionOrange else MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(top = 1.dp),
                )
              }
            }
          }
        }
      }

      item {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          SecondaryOutlineButton(
            text = if (isAr) "محاكاة تأخير SLA" else "Test Late SLA",
            onClick = onSimulateLateSla,
            modifier = Modifier
              .weight(1f)
              .testTag("btn_simulate_late_sla"),
          )
          PrimaryActionButton(
            text = strings.checkoutTitle,
            onClick = onGoCheckout,
            containerColor = ext.brandNavy,
            modifier = Modifier
              .weight(1f)
              .testTag("btn_go_checkout"),
          )
        }
      }

      item {
        PrimaryActionButton(
          text = strings.approvePriceTitle,
          onClick = onOpenPriceApproval,
          modifier = Modifier.testTag("btn_open_price_approval"),
        )
      }
    }
  }
}

@Composable
fun CustomerPriceApprovalScreen(
  state: MostajelPhase2State,
  onApprove: () -> Unit,
  onRejectWithReason: (String) -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = state.lang == AppLang.AR
  var showDisputeDialog by remember { mutableStateOf(false) }
  var disputeReason by remember { mutableStateOf("") }

  Column(modifier = Modifier.fillMaxSize()) {
    SubScreenHeader(
      title = strings.approvePriceTitle,
      subtitle = "#${state.activeOrder.code}",
      onBack = onBack,
    )
    LazyColumn(
      modifier = Modifier.weight(1f),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Surface(shape = RoundedCornerShape(14.dp), color = ext.actionOrangeSoft, modifier = Modifier.fillMaxWidth()) {
          Text(
            text = strings.priceGateHint,
            style = MaterialTheme.typography.bodyMedium,
            color = ext.actionOrange,
            modifier = Modifier.padding(12.dp),
          )
        }
      }
      if (state.activeOrder.serviceSlug == "towing" && state.beforePhotoUris.isNotEmpty()) {
        item {
          Surface(shape = RoundedCornerShape(14.dp), color = ext.successGreenSoft, modifier = Modifier.fillMaxWidth()) {
            Text(
              text = if (isAr) {
                "صور قبل التحميل المرفقة: ${state.beforePhotoUris.size} (${state.beforePhotoUris.joinToString(", ")})"
              } else {
                "Before-Loading photos attached: ${state.beforePhotoUris.size}"
              },
              style = MaterialTheme.typography.bodySmall,
              color = ext.successGreen,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }
      item {
        MostajelCard {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            state.quoteItems.forEach { item ->
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isAr) item.titleAr else item.titleEn, style = MaterialTheme.typography.bodyMedium)
                Text("${item.amountSar} ${strings.currencySar}", style = MaterialTheme.typography.titleSmall)
              }
            }
            HorizontalDivider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(if (isAr) "الإجمالي النهائي" else "Final Total", style = MaterialTheme.typography.titleLarge)
              Text("${state.activeOrder.finalTotalSar} ${strings.currencySar}", style = MaterialTheme.typography.titleLarge, color = ext.actionOrange)
            }
          }
        }
      }
      item {
        PrimaryActionButton(
          text = strings.approvePriceBtn,
          onClick = onApprove,
          containerColor = ext.successGreen,
          modifier = Modifier.testTag("btn_approve_quote"),
        )
      }
      item {
        SecondaryOutlineButton(
          text = strings.rejectPriceBtn,
          onClick = { showDisputeDialog = true },
          modifier = Modifier.testTag("btn_reject_quote"),
        )
      }
    }
  }

  if (showDisputeDialog) {
    AlertDialog(
      onDismissRequest = { showDisputeDialog = false },
      title = { Text(if (isAr) "سبب رفض التسعيرة وفتح النزاع" else "Reason for Rejecting Quote") },
      text = {
        OutlinedTextField(
          value = disputeReason,
          onValueChange = { disputeReason = it },
          label = { Text(if (isAr) "اشرح السبب (مثال: تكلفة مبالغ فيها)" else "Describe reason") },
          modifier = Modifier.fillMaxWidth().testTag("input_dispute_reason"),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onRejectWithReason(disputeReason)
            showDisputeDialog = false
          },
          modifier = Modifier.testTag("btn_confirm_reject_quote"),
        ) {
          Text(if (isAr) "فتح النزاع" else "Open Dispute")
        }
      },
      dismissButton = {
        TextButton(onClick = { showDisputeDialog = false }) {
          Text(if (isAr) "إلغاء" else "Cancel")
        }
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomerCheckoutScreen(
  state: MostajelPhase2State,
  onSelectPayment: (String) -> Unit,
  onToggleUseWallet: () -> Unit,
  onSetRating: (Int) -> Unit,
  onCompletePayment: () -> Unit,
  onBack: () -> Unit,
  onSubmitOrderRating: (OrderSummaryUi, Int, List<String>, String) -> Unit = { _, _, _, _ -> },
  onDismissRatingFeedback: () -> Unit = {},
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = state.lang == AppLang.AR
  val methods = listOf("MADA", "APPLE_PAY", "CARD", "CASH", "WALLET")
  val breakdown = OrderLifecycleEngine.computeCheckoutBreakdown(
    grossTotalSar = state.activeOrder.finalTotalSar,
    vatPct = state.vatPct,
    walletBalanceSar = state.walletBalanceSar,
    useWallet = state.useWalletInCheckout,
  )
  var showRatingSheet by remember { mutableStateOf(false) }
  val existingRating = state.orderRatings[state.activeOrder.code]

  Column(modifier = Modifier.fillMaxSize()) {
    SubScreenHeader(
      title = strings.checkoutTitle,
      subtitle = "#${state.activeOrder.code}",
      onBack = onBack,
    )
    LazyColumn(
      modifier = Modifier.weight(1f),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (state.ratingFeedbackAr != null && state.ratingFeedbackEn != null) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = ext.successGreenSoft,
            border = BorderStroke(1.dp, ext.successGreen.copy(alpha = 0.35f)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("checkout_rating_saved_banner"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.successGreen)
              Text(
                text = if (isAr) state.ratingFeedbackAr else state.ratingFeedbackEn,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ext.successGreen,
                modifier = Modifier.weight(1f),
              )
              IconButton(
                onClick = onDismissRatingFeedback,
                modifier = Modifier.testTag("btn_dismiss_rating_feedback"),
              ) {
                SoftShadowIcon(
                  imageVector = Icons.Filled.Close,
                  contentDescription = if (isAr) "إغلاق" else "Dismiss",
                  tint = ext.successGreen,
                  size = 24.dp,
                  shadowColor = ext.successGreen.copy(alpha = 0.24f),
                )
              }
            }
          }
        }
      }
      item {
        MostajelCard {
          Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(if (isAr) "طريقة الدفع (معاملة مشفرة عبر الضمان)" else "Payment Method (Tokenized Escrow)", style = MaterialTheme.typography.titleMedium)
            PaymentGatewayBadgeRow(
              selectedMethod = state.selectedPaymentMethod,
              onSelectMethod = onSelectPayment,
              lang = state.lang,
              includeExtendedMethods = true,
            )
            EscrowProtectionBanner(
              paymentMethod = state.selectedPaymentMethod,
              lang = state.lang,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column {
                Text(
                  text = if (isAr) "استخدام رصيد المحفظة (${state.walletBalanceSar.toInt()} ر.س)" else "Apply Wallet Balance (${state.walletBalanceSar.toInt()} SAR)",
                  style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                  text = if (isAr) "خصم تلقائي قبل الدفع" else "Split payment deduction",
                  style = MaterialTheme.typography.labelSmall,
                  color = ext.mutedText,
                )
              }
              Switch(
                checked = state.useWalletInCheckout,
                onCheckedChange = { onToggleUseWallet() },
                modifier = Modifier.testTag("switch_use_wallet"),
              )
            }
            HorizontalDivider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(if (isAr) "المبلغ قبل الضريبة" else "Subtotal", style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
              Text("${breakdown.subtotalBeforeVatSar} ${strings.currencySar}", style = MaterialTheme.typography.bodyMedium)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(if (isAr) "ضريبة القيمة المضافة (${state.vatPct}٪)" else "VAT (${state.vatPct}%)", style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
              Text("${breakdown.vatSar} ${strings.currencySar}", style = MaterialTheme.typography.bodyMedium)
            }
            if (breakdown.walletAppliedSar > 0) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (isAr) "خصم المحفظة" else "Wallet Credit Applied", style = MaterialTheme.typography.bodyMedium, color = ext.successGreen)
                Text("-${breakdown.walletAppliedSar.toInt()} ${strings.currencySar}", style = MaterialTheme.typography.titleSmall, color = ext.successGreen)
              }
            }
            HorizontalDivider()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(if (isAr) "المبلغ المتبقي للدفع" else "Net Amount Due", style = MaterialTheme.typography.titleMedium)
              Text("${breakdown.remainingGatewayDueSar.toInt()} ${strings.currencySar}", style = MaterialTheme.typography.titleLarge, color = ext.brandNavy)
            }
          }
        }
      }
      item {
        MostajelCard {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(strings.rateExperienceTitle, style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              (1..5).forEach { star ->
                IconButton(
                  onClick = { onSetRating(star) },
                  modifier = Modifier.testTag("star_rating_$star"),
                ) {
                  SoftShadowIcon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "$star",
                    tint = if (star <= state.selectedRating) ext.warningAmber else MaterialTheme.colorScheme.outline,
                    size = 34.dp,
                    shadowColor = if (star <= state.selectedRating) ext.warningAmber.copy(alpha = 0.34f) else Color.Black.copy(alpha = 0.12f),
                  )
                }
              }
            }
            if (existingRating != null) {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.warningAmberSoft,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text = if (isAr) "تم حفظ تقييمك: ${existingRating.stars}/5 نجوم" else "Saved review: ${existingRating.stars}/5 stars",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = ext.warningAmber,
                  )
                  if (existingRating.comment.isNotBlank()) {
                    Text(
                      text = existingRating.comment,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
            FilledTonalButton(
              onClick = { showRatingSheet = true },
              modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .testTag("btn_open_checkout_rating_sheet"),
            ) {
              SoftShadowIcon(
                imageVector = Icons.Filled.RateReview,
                contentDescription = null,
                tint = LocalContentColor.current,
                size = 18.dp,
                shadowColor = Color.Black.copy(alpha = 0.18f),
              )
              Spacer(Modifier.width(8.dp))
              Text(
                if (existingRating != null) {
                  if (isAr) "تعديل التقييم والملاحظات" else "Edit Rating & Feedback"
                } else {
                  if (isAr) "كتابة تقييم وملاحظات لمقدم الخدمة" else "Write Detailed Provider Review"
                },
              )
            }
          }
        }
      }
      item {
        PrimaryActionButton(
          text = strings.payNowBtn,
          onClick = onCompletePayment,
          containerColor = ext.successGreen,
          modifier = Modifier.testTag("btn_confirm_payment"),
        )
      }
    }
  }

  if (showRatingSheet) {
    ProviderRatingBottomSheet(
      order = state.activeOrder,
      lang = state.lang,
      existingRating = existingRating,
      initialStars = state.selectedRating,
      onSubmit = { stars, tags, comment ->
        onSubmitOrderRating(state.activeOrder, stars, tags, comment)
        showRatingSheet = false
      },
      onDismiss = { showRatingSheet = false },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomerOrdersScreen(
  state: MostajelPhase2State,
  onSetPreviewMode: (UiPreviewMode) -> Unit,
  onOpenActiveOrder: () -> Unit,
  onSubmitOrderRating: (OrderSummaryUi, Int, List<String>, String) -> Unit = { _, _, _, _ -> },
  onDismissRatingFeedback: () -> Unit = {},
) {
  val strings = LocalAppStrings.current
  val isAr = state.lang == AppLang.AR
  val ext = LocalMostajelColors.current
  var receiptOrder by remember { mutableStateOf<OrderSummaryUi?>(null) }
  var ratingOrder by remember { mutableStateOf<OrderSummaryUi?>(null) }
  val combinedOrders = (listOf(state.activeOrder) + state.orderHistory).distinctBy { it.code }
  val pendingReviewOrder = state.justCompletedOrderCode?.let { code ->
    combinedOrders.firstOrNull { it.code == code && it.status == OrderStatus.COMPLETED && state.orderRatings[it.code] == null }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(strings.ordersHistoryTitle, style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          UiPreviewMode.entries.forEach { mode ->
            FilterChip(
              selected = state.previewMode == mode,
              onClick = { onSetPreviewMode(mode) },
              label = { Text(mode.name.take(3)) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            )
          }
        }
      }
    }

    if (state.ratingFeedbackAr != null && state.ratingFeedbackEn != null) {
      item {
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = ext.successGreenSoft,
          border = BorderStroke(1.dp, ext.successGreen.copy(alpha = 0.35f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("rating_saved_banner"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ext.successGreen)
            Text(
              text = if (isAr) state.ratingFeedbackAr else state.ratingFeedbackEn,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = ext.successGreen,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = onDismissRatingFeedback,
              modifier = Modifier.testTag("btn_dismiss_rating_feedback"),
            ) {
              SoftShadowIcon(
                imageVector = Icons.Filled.Close,
                contentDescription = if (isAr) "إغلاق" else "Dismiss",
                tint = ext.successGreen,
                size = 24.dp,
                shadowColor = ext.successGreen.copy(alpha = 0.24f),
              )
            }
          }
        }
      }
    }

    if (pendingReviewOrder != null && state.previewMode == UiPreviewMode.CONTENT) {
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = ext.warningAmberSoft,
          border = BorderStroke(1.dp, ext.warningAmber.copy(alpha = 0.4f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("post_completion_rating_banner"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(ext.warningAmber.copy(alpha = 0.18f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Filled.Star, contentDescription = null, tint = ext.warningAmber)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = if (isAr) "اكتمل طلبك #${pendingReviewOrder.code}" else "Service Completed #${pendingReviewOrder.code}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              )
              Text(
                text = if (isAr) "شاركنا تقييمك لتجربتك مع ${pendingReviewOrder.providerName}" else "Rate & review ${pendingReviewOrder.providerName}",
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            FilledTonalButton(
              onClick = { ratingOrder = pendingReviewOrder },
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("btn_rate_completed_banner"),
            ) {
              Text(if (isAr) "قيّم الآن" else "Rate Now")
            }
          }
        }
      }
    }

    when (state.previewMode) {
      UiPreviewMode.LOADING -> item { MostajelLoadingView() }
      UiPreviewMode.EMPTY -> item { MostajelEmptyView(onAction = onOpenActiveOrder, actionLabel = strings.orderNowBtn) }
      UiPreviewMode.ERROR -> item { MostajelErrorView(onRetry = { onSetPreviewMode(UiPreviewMode.CONTENT) }) }
      UiPreviewMode.CONTENT -> {
        items(combinedOrders, key = { it.code }) { order ->
          val submittedRating = state.orderRatings[order.code]
          MostajelCard(
            modifier = Modifier.testTag("order_card_${order.code}"),
            onClick = {
              if (order.status == OrderStatus.COMPLETED) {
                receiptOrder = order
              } else {
                onOpenActiveOrder()
              }
            },
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("#${order.code} • ${if (isAr) order.serviceNameAr else order.serviceNameEn}", style = MaterialTheme.typography.titleMedium)
                OrderStatusPill(order.status, state.lang)
              }
              Text(order.providerName, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (isAr) order.addressAr else order.addressEn, style = MaterialTheme.typography.bodySmall, color = ext.mutedText, modifier = Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  if (order.status == OrderStatus.COMPLETED) {
                    Icon(Icons.Filled.Receipt, contentDescription = null, tint = ext.actionOrange, modifier = Modifier.size(16.dp))
                  }
                  Text("${order.finalTotalSar} ${strings.currencySar}", style = MaterialTheme.typography.titleSmall, color = ext.brandNavy)
                }
              }
              if (order.status == OrderStatus.COMPLETED) {
                HorizontalDivider(color = ext.cardBorder)
                if (submittedRating != null) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("order_rating_summary_${order.code}"),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically,
                    ) {
                      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { idx ->
                          Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (idx <= submittedRating.stars) ext.warningAmber else MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(16.dp),
                          )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(
                          text = "${submittedRating.stars}.0",
                          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                          color = ext.warningAmber,
                        )
                      }
                      TextButton(
                        onClick = { ratingOrder = order },
                        modifier = Modifier
                          .defaultMinSize(minHeight = 48.dp)
                          .testTag("btn_rate_order_${order.code}"),
                      ) {
                        Text(if (isAr) "تعديل التقييم" else "Edit Review")
                      }
                    }
                    if (submittedRating.tags.isNotEmpty()) {
                      FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                      ) {
                        submittedRating.tags.forEach { tagKey ->
                          Surface(
                            shape = RoundedCornerShape(50),
                            color = ext.actionOrangeSoft,
                          ) {
                            Text(
                              text = RatingQuickTags.localizeTag(tagKey, state.lang),
                              style = MaterialTheme.typography.labelSmall,
                              color = ext.actionOrange,
                              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                          }
                        }
                      }
                    }
                    if (submittedRating.comment.isNotBlank()) {
                      Text(
                        text = "\"${submittedRating.comment}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                } else {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = if (isAr) "شاركنا تقييمك لمقدم الخدمة" else "Rate your service provider",
                      style = MaterialTheme.typography.bodySmall,
                      color = ext.mutedText,
                    )
                    FilledTonalButton(
                      onClick = { ratingOrder = order },
                      modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("btn_rate_order_${order.code}"),
                    ) {
                      SoftShadowIcon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = ext.warningAmber,
                        size = 16.dp,
                        shadowColor = ext.warningAmber.copy(alpha = 0.30f),
                      )
                      Spacer(Modifier.width(6.dp))
                      Text(if (isAr) "قيّم الخدمة" else "Rate & Review")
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

  receiptOrder?.let { order ->
    val breakdown = OrderLifecycleEngine.computeCheckoutBreakdown(
      grossTotalSar = order.finalTotalSar,
      vatPct = state.vatPct,
      walletBalanceSar = 0.0,
      useWallet = false,
    )
    AlertDialog(
      onDismissRequest = { receiptOrder = null },
      icon = { Icon(Icons.Filled.Receipt, contentDescription = null, tint = ext.brandNavy) },
      title = { Text(if (isAr) "فاتورة ضريبية مبسطة #${order.code}" else "VAT Receipt #${order.code}") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(order.providerName, style = MaterialTheme.typography.titleSmall)
          Text(if (isAr) order.addressAr else order.addressEn, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
          HorizontalDivider()
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (isAr) "المبلغ قبل الضريبة" else "Subtotal")
            Text("${breakdown.subtotalBeforeVatSar} ${strings.currencySar}")
          }
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (isAr) "ضريبة القيمة المضافة (${state.vatPct}٪)" else "VAT (${state.vatPct}%)")
            Text("${breakdown.vatSar} ${strings.currencySar}")
          }
          if (order.lateSlaTriggered) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(if (isAr) "تعويض SLA" else "SLA Credit", color = ext.successGreen)
              Text("+${order.slaCreditSar.toInt()} ${strings.currencySar}", color = ext.successGreen)
            }
          }
          HorizontalDivider()
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(if (isAr) "الإجمالي المدفوع" else "Total Paid", style = MaterialTheme.typography.titleMedium)
            Text("${order.finalTotalSar} ${strings.currencySar}", style = MaterialTheme.typography.titleMedium, color = ext.actionOrange)
          }
        }
      },
      dismissButton = {
        TextButton(
          onClick = {
            receiptOrder = null
            ratingOrder = order
          },
          modifier = Modifier.testTag("btn_receipt_rate_order"),
        ) {
          Text(
            if (state.orderRatings[order.code] != null) {
              if (isAr) "تعديل التقييم" else "Edit Review"
            } else {
              if (isAr) "قيّم الخدمة" else "Rate & Review"
            },
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { receiptOrder = null }) {
          Text(if (isAr) "إغلاق" else "Close")
        }
      },
    )
  }

  ratingOrder?.let { targetOrder ->
    ProviderRatingBottomSheet(
      order = targetOrder,
      lang = state.lang,
      existingRating = state.orderRatings[targetOrder.code],
      initialStars = if (targetOrder.code == state.activeOrder.code) state.selectedRating else 5,
      onSubmit = { stars, tags, comment ->
        onSubmitOrderRating(targetOrder, stars, tags, comment)
        ratingOrder = null
      },
      onDismiss = { ratingOrder = null },
    )
  }
}

@Composable
fun CustomerWalletScreen(
  state: MostajelPhase2State,
  onTopUpWallet: (Double) -> Unit,
  onSelectSavedPlace: (RiyadhPlace) -> Unit,
  onSelectWalletGateway: (String) -> Unit = {},
  onAuthorizeGatewayTopUp: (Double, PaymentGatewayMethod, String, String) -> Unit = { _, _, _, _ -> },
  onReleaseEscrowHold: (String) -> Unit = {},
  onRefundEscrowHold: (String) -> Unit = {},
  onDismissWalletFeedback: () -> Unit = {},
) {
  val strings = LocalAppStrings.current
  val ext = LocalMostajelColors.current
  val isAr = state.lang == AppLang.AR
  var showGatewaySheet by remember { mutableStateOf(false) }
  var txFilter by remember { mutableStateOf("ALL") }

  val filteredTxs = remember(state.walletTransactions, txFilter) {
    when (txFilter) {
      "ESCROW" -> state.walletTransactions.filter {
        it.txCategory == "ESCROW_HOLD" || it.txCategory == "ESCROW_RELEASE" || it.escrowStatus != null
      }
      "TOPUP" -> state.walletTransactions.filter { it.txCategory == "TOPUP" }
      "SETTLE" -> state.walletTransactions.filter {
        it.txCategory == "REFUND" || it.txCategory == "SLA_CREDIT" || it.txCategory == "ESCROW_RELEASE"
      }
      else -> state.walletTransactions
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Text(strings.walletTitle, style = MaterialTheme.typography.headlineSmall)
    }

    item {
      EscrowVaultHeroCard(
        availableSar = state.walletBalanceSar,
        escrowHeldSar = state.escrowHeldSar,
        totalReleasedSar = state.totalEscrowReleasedSar,
        totalRefundedSar = state.totalEscrowRefundedSar,
        lang = state.lang,
      )
    }

    item {
      MostajelCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (isAr) "شحن الرصيد عبر مدى / Apple Pay" else "Top-Up via Mada / Apple Pay",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
            Surface(shape = RoundedCornerShape(50), color = ext.successGreenSoft) {
              Text(
                text = "SAR",
                color = ext.successGreen,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }
          PaymentGatewayBadgeRow(
            selectedMethod = state.walletGatewayMethod,
            onSelectMethod = onSelectWalletGateway,
            lang = state.lang,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf(50, 100, 200).forEach { amt ->
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = ext.actionOrangeSoft,
                onClick = { onTopUpWallet(amt.toDouble()) },
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .testTag("btn_topup_$amt"),
              ) {
                Row(
                  modifier = Modifier.padding(vertical = 10.dp),
                  horizontalArrangement = Arrangement.Center,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  SoftShadowIcon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = ext.actionOrange,
                    size = 16.dp,
                    shadowColor = ext.actionOrange.copy(alpha = 0.25f),
                  )
                  Text("$amt ${strings.currencySar}", color = ext.actionOrange, style = MaterialTheme.typography.labelLarge)
                }
              }
            }
          }
          SecondaryOutlineButton(
            text = if (isAr) "شحن ببطاقة مدى / جلسة Apple Pay مخصصة" else "Custom Mada Card / Apple Pay Checkout",
            onClick = { showGatewaySheet = true },
            modifier = Modifier.testTag("btn_open_gateway_sheet"),
          )
          if (state.walletFeedbackAr != null && state.walletFeedbackEn != null) {
            val bannerTint = if (state.walletFeedbackIsError) MaterialTheme.colorScheme.error else ext.successGreen
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = if (state.walletFeedbackIsError) MaterialTheme.colorScheme.errorContainer else ext.successGreenSoft,
              border = BorderStroke(1.dp, bannerTint.copy(alpha = 0.35f)),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("wallet_feedback_banner"),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = bannerTint, modifier = Modifier.size(18.dp))
                Text(
                  text = if (isAr) state.walletFeedbackAr else state.walletFeedbackEn,
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                  color = bannerTint,
                  modifier = Modifier.weight(1f),
                )
                IconButton(
                  onClick = onDismissWalletFeedback,
                  modifier = Modifier.testTag("btn_dismiss_wallet_feedback"),
                ) {
                  SoftShadowIcon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = if (isAr) "إغلاق" else "Dismiss",
                    tint = bannerTint,
                    size = 18.dp,
                    shadowColor = bannerTint.copy(alpha = 0.24f),
                  )
                }
              }
            }
          }
        }
      }
    }

    if (state.escrowHolds.isNotEmpty()) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (isAr) "حجوزات الضمان المالي (Escrow)" else "Active Escrow Holds",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          )
          Text(
            text = "${state.escrowHolds.count { it.status == com.example.ui.model.EscrowStatus.HELD }} ${if (isAr) "نشط" else "Active"}",
            style = MaterialTheme.typography.labelMedium,
            color = ext.warningAmber,
          )
        }
      }
      items(state.escrowHolds, key = { it.id }) { hold ->
        EscrowHoldCard(
          hold = hold,
          lang = state.lang,
          onRelease = onReleaseEscrowHold,
          onRefund = onRefundEscrowHold,
        )
      }
    }

    item {
      MostajelCard {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(if (isAr) "العناوين المحفوظة (الرياض)" else "Saved Riyadh Pins", style = MaterialTheme.typography.titleSmall)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            RiyadhPlacesCatalog.savedPlaces.forEach { place ->
              FilterChip(
                selected = state.pickupAddressEn == place.addressEn,
                onClick = { onSelectSavedPlace(place) },
                label = { Text(if (isAr) place.labelAr else place.labelEn) },
                modifier = Modifier.minimumInteractiveComponentSize(),
              )
            }
          }
        }
      }
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = if (isAr) "سجل العمليات والتسويات" else "Wallet & Escrow Ledger",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val filters = listOf(
            "ALL" to (if (isAr) "الكل" else "All"),
            "ESCROW" to (if (isAr) "الضمان" else "Escrow"),
            "TOPUP" to (if (isAr) "الشحن" else "Top-Ups"),
            "SETTLE" to (if (isAr) "الإفراج والاسترداد" else "Settlements"),
          )
          filters.forEach { (key, label) ->
            FilterChip(
              selected = txFilter == key,
              onClick = { txFilter = key },
              label = { Text(label) },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("wallet_tx_filter_$key"),
            )
          }
        }
      }
    }

    items(filteredTxs, key = { it.id }) { tx ->
      WalletTransactionRow(tx = tx, lang = state.lang)
    }
  }

  if (showGatewaySheet) {
    PaymentGatewayTopUpSheet(
      lang = state.lang,
      initialMethodCode = state.walletGatewayMethod,
      isBusy = state.walletGatewayBusy,
      onAuthorize = onAuthorizeGatewayTopUp,
      onDismiss = { showGatewaySheet = false },
    )
  }
}

@SuppressLint("MissingPermission")
private fun readLastKnownOrDefaultLocation(
  context: Context,
  onLocation: (Double, Double) -> Unit,
) {
  val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
  val loc = runCatching {
    lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
      ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
  }.getOrNull()
  if (loc != null) {
    onLocation(loc.latitude, loc.longitude)
  } else {
    onLocation(24.7136, 46.6753)
  }
}

private fun serviceIconFor(slug: String): ImageVector = when (slug) {
  "plumbing" -> Icons.Filled.Plumbing
  "electricity" -> Icons.Filled.ElectricBolt
  "towing" -> Icons.Filled.LocalShipping
  "ac" -> Icons.Filled.AcUnit
  "carpentry" -> Icons.Filled.Carpenter
  "cleaning" -> Icons.Filled.CleaningServices
  "painting" -> Icons.Filled.FormatPaint
  "appliances" -> Icons.Filled.Kitchen
  "solar_heater" -> Icons.Filled.WbSunny
  "pest_control" -> Icons.Filled.PestControl
  "sanitization" -> Icons.Filled.Sanitizer
  "roadside" -> Icons.Filled.CarRepair
  "car_wash" -> Icons.Filled.LocalCarWash
  "locksmith" -> Icons.Filled.Key
  "cctv_smart" -> Icons.Filled.Videocam
  "moving" -> Icons.Filled.Inventory2
  "gardening" -> Icons.Filled.Yard
  "laundry" -> Icons.Filled.LocalLaundryService
  else -> Icons.Filled.Build
}

internal fun serviceSingleImageFor(slug: String): Int? = when (slug) {
  "plumbing" -> R.drawable.img_plumbing_3d_1797159186156
  "electricity" -> R.drawable.img_electricity_3d_1797159184123
  "towing" -> R.drawable.img_towing_truck_3d_1797116461884
  "ac" -> R.drawable.img_ac_cooling_3d_1797334214789
  "carpentry" -> R.drawable.img_carpentry_3d_1797159187174
  "cleaning" -> R.drawable.img_cleaning_ac_3d_1797116462081
  "maintenance" -> R.drawable.img_hero_emerald_tools_1797116459769
  "painting" -> R.drawable.img_painting_3d_1797333821372
  "appliances" -> R.drawable.img_appliances_3d_1797333820223
  "solar_heater" -> R.drawable.img_solar_heater_3d_1797334216132
  "pest_control" -> R.drawable.img_pest_control_3d_1797334215357
  "sanitization" -> R.drawable.img_sanitization_3d_1797333822233
  "roadside" -> R.drawable.img_roadside_3d_1797334215869
  "car_wash" -> R.drawable.img_car_care_3d_1797332624896
  "locksmith" -> R.drawable.img_locksmith_3d_1797334215974
  "cctv_smart" -> R.drawable.img_smart_home_3d_1797332623211
  "moving" -> R.drawable.img_moving_3d_1797333821943
  "gardening" -> R.drawable.img_gardening_3d_1797333822687
  else -> null
}

private fun serviceImageBackdropFor(slug: String): Color? = when (slug) {
  "plumbing" -> Color(0xFFEAF8F5)
  "electricity" -> Color(0xFFF5ECE0)
  "carpentry" -> Color(0xFFF6F0E4)
  "cleaning" -> Color(0xFFEEF1F0)
  "ac" -> Color(0xFFC8E3F6)
  "towing" -> Color(0xFFF7F8F5)
  "maintenance" -> Color(0xFFE2EEE6)
  "painting" -> Color(0xFFD2F0E2)
  "appliances" -> Color(0xFFD4ECFC)
  "solar_heater" -> Color(0xFFF6EBDC)
  "pest_control" -> Color(0xFFF7D5B6)
  "sanitization" -> Color(0xFFCBEFE1)
  "roadside" -> Color(0xFFC2DEF2)
  "locksmith" -> Color(0xFFF5DEC0)
  "moving" -> Color(0xFFFAECD8)
  "gardening" -> Color(0xFFC6DFD2)
  else -> null
}

private fun serviceGallerySlidesFor(slug: String): List<SliderMediaItem>? = when (slug) {
  "plumbing" -> listOf(
    SliderMediaItem(R.drawable.img_plumbing_3d_1797159186156),
    SliderMediaItem(R.drawable.img_hero_emerald_tools_1797116459769),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
    SliderMediaItem(R.drawable.img_hero_dispatch_1796924656372),
  )
  "electricity" -> listOf(
    SliderMediaItem(R.drawable.img_electricity_3d_1797159184123),
    SliderMediaItem(R.drawable.img_smart_home_3d_1797332623211),
    SliderMediaItem(R.drawable.img_hero_emerald_tools_1797116459769),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  "carpentry" -> listOf(
    SliderMediaItem(R.drawable.img_carpentry_3d_1797159187174),
    SliderMediaItem(R.drawable.img_hero_emerald_tools_1797116459769),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
    SliderMediaItem(R.drawable.img_hero_dispatch_1796924656372),
  )
  "towing" -> listOf(
    SliderMediaItem(R.drawable.img_towing_truck_3d_1797116461884),
    SliderMediaItem(R.drawable.img_roadside_3d_1797334215869),
    SliderMediaItem(R.drawable.img_hero_dispatch_1796924656372),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  "ac" -> listOf(
    SliderMediaItem(R.drawable.img_ac_cooling_3d_1797334214789),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
    SliderMediaItem(R.drawable.img_hero_emerald_tools_1797116459769),
  )
  "cleaning" -> listOf(
    SliderMediaItem(R.drawable.img_cleaning_ac_3d_1797116462081),
    SliderMediaItem(R.drawable.img_sanitization_3d_1797333822233),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  "sanitization" -> listOf(
    SliderMediaItem(R.drawable.img_sanitization_3d_1797333822233),
    SliderMediaItem(R.drawable.img_cleaning_ac_3d_1797116462081),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  "pest_control" -> listOf(
    SliderMediaItem(R.drawable.img_pest_control_3d_1797334215357),
    SliderMediaItem(R.drawable.img_sanitization_3d_1797333822233),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  "painting" -> listOf(
    SliderMediaItem(R.drawable.img_painting_3d_1797333821372),
    SliderMediaItem(R.drawable.img_hero_emerald_tools_1797116459769),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  "appliances" -> listOf(
    SliderMediaItem(R.drawable.img_appliances_3d_1797333820223),
    SliderMediaItem(R.drawable.img_hero_emerald_tools_1797116459769),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  "solar_heater" -> listOf(
    SliderMediaItem(R.drawable.img_solar_heater_3d_1797334216132),
    SliderMediaItem(R.drawable.img_plumbing_3d_1797159186156),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  "moving" -> listOf(
    SliderMediaItem(R.drawable.img_moving_3d_1797333821943),
    SliderMediaItem(R.drawable.img_hero_dispatch_1796924656372),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  "gardening" -> listOf(
    SliderMediaItem(R.drawable.img_gardening_3d_1797333822687),
    SliderMediaItem(R.drawable.img_hero_emerald_tools_1797116459769),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  "cctv_smart" -> listOf(
    SliderMediaItem(R.drawable.img_smart_home_3d_1797332623211),
    SliderMediaItem(R.drawable.img_electricity_3d_1797159184123),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  "locksmith" -> listOf(
    SliderMediaItem(R.drawable.img_locksmith_3d_1797334215974),
    SliderMediaItem(R.drawable.img_smart_home_3d_1797332623211),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  "car_wash" -> listOf(
    SliderMediaItem(R.drawable.img_car_care_3d_1797332624896),
    SliderMediaItem(R.drawable.img_roadside_3d_1797334215869),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  "roadside" -> listOf(
    SliderMediaItem(R.drawable.img_roadside_3d_1797334215869),
    SliderMediaItem(R.drawable.img_towing_truck_3d_1797116461884),
    SliderMediaItem(R.drawable.img_pro_technician_emerald_1797116461376),
  )
  else -> null
}
