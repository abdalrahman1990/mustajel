package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.GoogleMapsConfig
import com.example.domain.GeoPoint
import com.example.domain.LiveFleetCategory
import com.example.domain.LiveSaudiFleetEngine
import com.example.domain.LiveTrackingTelemetrySource
import com.example.domain.LiveUnitStatus
import com.example.domain.SaudiCityHub
import com.example.domain.LiveTrackedUnit
import com.example.ui.i18n.AppLang
import com.example.ui.theme.LocalMostajelColors
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min

private const val DARK_MAP_STYLE_JSON = """
[
  {"elementType":"geometry","stylers":[{"color":"#1d2a34"}]},
  {"elementType":"labels.text.fill","stylers":[{"color":"#9ab1c4"}]},
  {"elementType":"labels.text.stroke","stylers":[{"color":"#18232c"}]},
  {"featureType":"road","elementType":"geometry","stylers":[{"color":"#2c3e4f"}]},
  {"featureType":"road.highway","elementType":"geometry","stylers":[{"color":"#6e5e3b"}]},
  {"featureType":"water","elementType":"geometry","stylers":[{"color":"#122130"}]},
  {"featureType":"poi.park","elementType":"geometry","stylers":[{"color":"#1b362b"}]}
]
"""

/**
 * Self-contained Real-Time Google Maps integration component that tracks tow truck
 * drivers and maintenance technicians live across Saudi Arabia.
 *
 * - When `MAPS_API_KEY` is configured via AI Studio Secrets, renders the native
 *   Google Maps Compose SDK (`GoogleMap`) with traffic layer, satellite/normal toggle,
 *   live rotated markers, breadcrumbs, and route polylines.
 * - When `MAPS_API_KEY` is not yet set, renders a high-contrast Google-styled interactive
 *   map backed by the same real-time telemetry state and clearly displays a Sandbox badge,
 *   plus direct launch to Google Maps turn-by-turn navigation.
 */
@Composable
fun SaudiLiveGoogleMapTracker(
  lang: AppLang,
  isDarkMode: Boolean,
  customerLat: Double,
  customerLng: Double,
  dropoffLat: Double? = null,
  dropoffLng: Double? = null,
  activeOrderCode: String? = null,
  initialCityHub: SaudiCityHub = SaudiCityHub.RIYADH,
  initialCategory: LiveFleetCategory = LiveFleetCategory.ALL,
  focusUnitId: String? = null,
  mapHeight: Dp = 320.dp,
  showCitySelector: Boolean = true,
  showCategoryFilter: Boolean = true,
  showSelectedUnitCard: Boolean = true,
  onSelectUnit: ((LiveTrackedUnit) -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val isAr = lang == AppLang.AR
  val ext = LocalMostajelColors.current
  val context = LocalContext.current
  val hasLiveMapsKey = remember { GoogleMapsConfig.isLiveMapsKeyConfigured() }

  var selectedCity by remember(initialCityHub) { mutableStateOf(initialCityHub) }
  var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
  var trafficEnabled by remember { mutableStateOf(true) }
  var satelliteMode by remember { mutableStateOf(false) }
  var isLiveStreaming by remember { mutableStateOf(true) }
  var telemetrySource by remember { mutableStateOf(LiveTrackingTelemetrySource.SIMULATION_MODE) }
  var sandboxZoomMultiplier by remember { mutableFloatStateOf(1.0f) }

  var fleetUnits by remember(activeOrderCode) {
    mutableStateOf(LiveSaudiFleetEngine.seedSaudiFleet(activeOrderCode = activeOrderCode))
  }

  val visibleUnits = remember(fleetUnits, selectedCategory, selectedCity, customerLat, customerLng) {
    LiveSaudiFleetEngine.filterAndEnrich(
      units = fleetUnits,
      category = selectedCategory,
      cityHub = selectedCity,
      customerLat = customerLat,
      customerLng = customerLng,
    )
  }

  var selectedUnitId by remember(focusUnitId) {
    mutableStateOf(focusUnitId ?: visibleUnits.firstOrNull()?.id)
  }

  LaunchedEffect(visibleUnits) {
    if (selectedUnitId == null || visibleUnits.none { it.id == selectedUnitId }) {
      selectedUnitId = visibleUnits.firstOrNull()?.id
    }
  }

  val selectedUnit = remember(visibleUnits, selectedUnitId) {
    visibleUnits.firstOrNull { it.id == selectedUnitId } ?: visibleUnits.firstOrNull()
  }

  // Real-time GPS telemetry loop: polls backend API if configured, else smoothly advances
  // sandbox fleet along real Saudi arterial corridors every 1.8 seconds.
  LaunchedEffect(isLiveStreaming, selectedCity, customerLat, customerLng) {
    while (isLiveStreaming) {
      val remote = LiveSaudiFleetEngine.fetchLiveUnitsOrNull(selectedCity)
      if (remote != null && remote.isNotEmpty()) {
        telemetrySource = LiveTrackingTelemetrySource.LIVE_BACKEND
        fleetUnits = remote
      } else {
        telemetrySource = LiveTrackingTelemetrySource.SIMULATION_MODE
        fleetUnits = fleetUnits.map { unit ->
          LiveSaudiFleetEngine.advanceUnitTick(
            unit = unit,
            stepDelta = 0.045f,
            customerLat = customerLat,
            customerLng = customerLng,
          )
        }
      }
      delay(if (telemetrySource == LiveTrackingTelemetrySource.LIVE_BACKEND) 4000L else 1800L)
    }
  }

  val towCount = remember(visibleUnits) { visibleUnits.count { it.category == LiveFleetCategory.TOW_TRUCK } }
  val techCount = remember(visibleUnits) { visibleUnits.count { it.category == LiveFleetCategory.MAINTENANCE } }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("saudi_live_maps_tracker"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Live Fleet Status Strip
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
        PulsingLiveDot(isActive = isLiveStreaming)
        Text(
          text = if (isAr) {
            "التتبع المباشر • ${visibleUnits.size} وحدة"
          } else {
            "Live Fleet • ${visibleUnits.size} active"
          },
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Surface(
          shape = RoundedCornerShape(50),
          color = if (telemetrySource == LiveTrackingTelemetrySource.LIVE_BACKEND) ext.successGreenSoft else ext.warningAmberSoft,
          border = BorderStroke(
            0.8.dp,
            (if (telemetrySource == LiveTrackingTelemetrySource.LIVE_BACKEND) ext.successGreen else ext.warningAmber).copy(alpha = 0.4f),
          ),
          modifier = Modifier.testTag("live_map_source_badge"),
        ) {
          Text(
            text = when {
              telemetrySource == LiveTrackingTelemetrySource.LIVE_BACKEND -> if (isAr) "بث API مباشر" else "Live API"
              hasLiveMapsKey -> if (isAr) "خرائط حية • محاكاة GPS" else "Maps Live • GPS Sim"
              else -> if (isAr) "وضع محاكاة" else "Sandbox Telemetry"
            },
            color = if (telemetrySource == LiveTrackingTelemetrySource.LIVE_BACKEND) ext.successGreen else ext.warningAmber,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Surface(
        shape = CircleShape,
        color = if (isLiveStreaming) ext.successGreenSoft else ext.cardSurfaceBottom,
        border = BorderStroke(0.8.dp, if (isLiveStreaming) ext.successGreen.copy(alpha = 0.4f) else ext.cardBorder),
        onClick = { isLiveStreaming = !isLiveStreaming },
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .size(48.dp)
          .testTag("btn_toggle_live_stream"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          SoftShadowIcon(
            imageVector = if (isLiveStreaming) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = if (isLiveStreaming) {
              if (isAr) "إيقاف التحديث المباشر مؤقتاً" else "Pause live updates"
            } else {
              if (isAr) "استئناف التحديث المباشر" else "Resume live updates"
            },
            tint = if (isLiveStreaming) ext.successGreen else ext.mutedText,
            size = 20.dp,
            shadowColor = Color.Black.copy(alpha = 0.16f),
          )
        }
      }
    }

    // Category Filters (All / Tow Trucks / Maintenance)
    if (showCategoryFilter) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        LiveFleetCategory.entries.forEach { category ->
          val count = when (category) {
            LiveFleetCategory.ALL -> visibleUnits.size
            LiveFleetCategory.TOW_TRUCK -> towCount
            LiveFleetCategory.MAINTENANCE -> techCount
          }
          val isSelected = selectedCategory == category
          val chipIcon = when (category) {
            LiveFleetCategory.ALL -> Icons.Filled.MyLocation
            LiveFleetCategory.TOW_TRUCK -> Icons.Filled.LocalShipping
            LiveFleetCategory.MAINTENANCE -> Icons.Filled.Build
          }
          FilterChip(
            selected = isSelected,
            onClick = { selectedCategory = category },
            leadingIcon = {
              val tint = LocalContentColor.current
              SoftShadowIcon(
                imageVector = chipIcon,
                contentDescription = null,
                tint = tint,
                size = 16.dp,
                shadowColor = Color.Black.copy(alpha = if (isSelected) 0.22f else 0.12f),
              )
            },
            label = {
              Text(
                text = if (category == selectedCategory) {
                  "${if (isAr) category.labelAr else category.labelEn} ($count)"
                } else {
                  if (isAr) category.labelAr else category.labelEn
                },
                maxLines = 1,
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = when (category) {
                LiveFleetCategory.TOW_TRUCK -> ext.actionOrangeSoft
                LiveFleetCategory.MAINTENANCE -> ext.successGreenSoft
                LiveFleetCategory.ALL -> ext.skySoft
              },
              selectedLabelColor = when (category) {
                LiveFleetCategory.TOW_TRUCK -> ext.actionOrange
                LiveFleetCategory.MAINTENANCE -> ext.successGreen
                LiveFleetCategory.ALL -> ext.skyBlue
              },
              selectedLeadingIconColor = when (category) {
                LiveFleetCategory.TOW_TRUCK -> ext.actionOrange
                LiveFleetCategory.MAINTENANCE -> ext.successGreen
                LiveFleetCategory.ALL -> ext.skyBlue
              },
            ),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("live_cat_${category.name.lowercase()}"),
          )
        }
      }
    }

    // Saudi City Hubs Strip
    if (showCitySelector) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        SaudiCityHub.entries.forEach { hub ->
          val isSelected = selectedCity == hub
          FilterChip(
            selected = isSelected,
            onClick = {
              selectedCity = hub
              sandboxZoomMultiplier = 1.0f
            },
            label = { Text(if (isAr) hub.labelAr else hub.labelEn, maxLines = 1) },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("live_city_${hub.code.lowercase()}"),
          )
        }
      }
    }

    // Main Map Surface
    val mapShape = RoundedCornerShape(26.dp)
    val palette = googleMapPalette(isDarkMode)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(mapHeight)
        .claySurface(
          shape = mapShape,
          topColor = palette.land,
          bottomColor = palette.land,
          elevation = 10.dp,
          cornerRadiusDp = 26.dp,
        )
        .clip(mapShape)
        .testTag("saudi_live_map_canvas"),
    ) {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        if (hasLiveMapsKey) {
          LiveNativeGoogleMapView(
            units = visibleUnits,
            selectedUnit = selectedUnit,
            selectedCity = selectedCity,
            customerLat = customerLat,
            customerLng = customerLng,
            dropoffLat = dropoffLat,
            dropoffLng = dropoffLng,
            isDarkMode = isDarkMode,
            trafficEnabled = trafficEnabled,
            satelliteMode = satelliteMode,
            isAr = isAr,
            onMarkerTap = { unit ->
              selectedUnitId = unit.id
              onSelectUnit?.invoke(unit)
            },
          )
        } else {
          InteractiveSaudiLiveFallbackMap(
            units = visibleUnits,
            selectedUnit = selectedUnit,
            selectedCity = selectedCity,
            customerLat = customerLat,
            customerLng = customerLng,
            dropoffLat = dropoffLat,
            dropoffLng = dropoffLng,
            isDarkMode = isDarkMode,
            trafficEnabled = trafficEnabled,
            satelliteMode = satelliteMode,
            zoomMultiplier = sandboxZoomMultiplier,
            isAr = isAr,
            onSelectUnit = { unit ->
              selectedUnitId = unit.id
              onSelectUnit?.invoke(unit)
            },
          )
        }
      }

      // Top-Left Live Legend Pill
      Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xFF0A1F1A).copy(alpha = 0.86f),
        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.2f)),
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(10.dp),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFF59E0B)))
            Text(
              text = if (isAr) "$towCount سطحة" else "$towCount Tow",
              color = Color.White,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
          }
          Box(Modifier.size(1.dp, 12.dp).background(Color.White.copy(alpha = 0.3f)))
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF10B981)))
            Text(
              text = if (isAr) "$techCount صيانة" else "$techCount Tech",
              color = Color.White,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
          }
        }
      }

      // Top-Right Traffic & Map Layer Controls
      Column(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
          shape = CircleShape,
          color = if (trafficEnabled) Color(0xFF1A73E8) else palette.controlBg.copy(alpha = 0.94f),
          shadowElevation = 4.dp,
          onClick = { trafficEnabled = !trafficEnabled },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .testTag("btn_live_map_traffic"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            SoftShadowIcon(
              imageVector = Icons.Filled.Traffic,
              contentDescription = if (isAr) "إظهار حركة المرور" else "Toggle traffic layer",
              tint = if (trafficEnabled) Color.White else palette.controlInk,
              size = 20.dp,
              shadowColor = Color.Black.copy(alpha = if (trafficEnabled) 0.30f else 0.14f),
            )
          }
        }

        Surface(
          shape = CircleShape,
          color = if (satelliteMode) Color(0xFF0F766E) else palette.controlBg.copy(alpha = 0.94f),
          shadowElevation = 4.dp,
          onClick = { satelliteMode = !satelliteMode },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .testTag("btn_live_map_layers"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            SoftShadowIcon(
              imageVector = Icons.Filled.Layers,
              contentDescription = if (isAr) "تغيير طبقة الخريطة" else "Switch map layer",
              tint = if (satelliteMode) Color.White else palette.controlInk,
              size = 20.dp,
              shadowColor = Color.Black.copy(alpha = if (satelliteMode) 0.30f else 0.14f),
            )
          }
        }
      }

      // Bottom-End Zoom Controls (used cleanly in sandbox mode) & Recenter
      if (!hasLiveMapsKey) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = palette.controlBg.copy(alpha = 0.95f),
          shadowElevation = 4.dp,
          border = BorderStroke(0.8.dp, palette.borderStroke.copy(alpha = 0.45f)),
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 10.dp, bottom = 36.dp),
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
              color = Color.Transparent,
              onClick = { sandboxZoomMultiplier = (sandboxZoomMultiplier + 0.25f).coerceAtMost(2.0f) },
              enabled = sandboxZoomMultiplier < 2.0f,
              modifier = Modifier
                .size(48.dp)
                .testTag("btn_live_map_zoom_in"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                SoftShadowIcon(
                  imageVector = Icons.Filled.Add,
                  contentDescription = if (isAr) "تقريب" else "Zoom in",
                  tint = palette.controlInk,
                  size = 18.dp,
                  shadowColor = Color.Black.copy(alpha = 0.14f),
                )
              }
            }
            HorizontalDivider(modifier = Modifier.width(28.dp), color = palette.borderStroke.copy(alpha = 0.4f))
            Surface(
              color = Color.Transparent,
              onClick = { sandboxZoomMultiplier = (sandboxZoomMultiplier - 0.25f).coerceAtLeast(0.75f) },
              enabled = sandboxZoomMultiplier > 0.75f,
              modifier = Modifier
                .size(48.dp)
                .testTag("btn_live_map_zoom_out"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                SoftShadowIcon(
                  imageVector = Icons.Filled.Remove,
                  contentDescription = if (isAr) "تبعيد" else "Zoom out",
                  tint = palette.controlInk,
                  size = 18.dp,
                  shadowColor = Color.Black.copy(alpha = 0.14f),
                )
              }
            }
          }
        }
      }

      // Bottom Attribution / Mode Notice
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color.Black.copy(alpha = 0.68f),
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(10.dp),
      ) {
        Text(
          text = if (hasLiveMapsKey) {
            if (isAr) "خرائط Google المباشرة • المملكة العربية السعودية" else "Google Maps Live • Saudi Arabia"
          } else {
            if (isAr) "بيانات تجريبية • أضف MAPS_API_KEY في Secrets" else "Sandbox map • Set MAPS_API_KEY in Secrets"
          },
          color = Color.White,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
      }
    }

    // Selected Live Unit Telemetry Card
    AnimatedVisibility(
      visible = showSelectedUnitCard && selectedUnit != null,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      selectedUnit?.let { unit ->
        LiveTrackedUnitTelemetryCard(
          unit = unit,
          lang = lang,
          onOpenNavigation = { openGoogleMapsNavigation(context, unit.lat, unit.lng, unit.nameEn) },
        )
      }
    }
  }
}

@Composable
private fun LiveNativeGoogleMapView(
  units: List<LiveTrackedUnit>,
  selectedUnit: LiveTrackedUnit?,
  selectedCity: SaudiCityHub,
  customerLat: Double,
  customerLng: Double,
  dropoffLat: Double?,
  dropoffLng: Double?,
  isDarkMode: Boolean,
  trafficEnabled: Boolean,
  satelliteMode: Boolean,
  isAr: Boolean,
  onMarkerTap: (LiveTrackedUnit) -> Unit,
) {
  val context = LocalContext.current
  val cameraPositionState = rememberCameraPositionState {
    position = CameraPosition.fromLatLngZoom(
      LatLng(selectedCity.centerLat, selectedCity.centerLng),
      selectedCity.defaultZoom,
    )
  }

  LaunchedEffect(selectedCity) {
    cameraPositionState.animate(
      update = CameraUpdateFactory.newLatLngZoom(
        LatLng(selectedCity.centerLat, selectedCity.centerLng),
        selectedCity.defaultZoom,
      ),
      durationMs = 650,
    )
  }

  LaunchedEffect(selectedUnit?.id) {
    if (selectedUnit != null && selectedCity != SaudiCityHub.ALL_KSA) {
      cameraPositionState.animate(
        update = CameraUpdateFactory.newLatLngZoom(
          LatLng(selectedUnit.lat, selectedUnit.lng),
          max(cameraPositionState.position.zoom, 12.2f),
        ),
        durationMs = 450,
      )
    }
  }

  val mapProperties = remember(isDarkMode, trafficEnabled, satelliteMode) {
    MapProperties(
      mapType = if (satelliteMode) MapType.HYBRID else MapType.NORMAL,
      isTrafficEnabled = trafficEnabled,
      mapStyleOptions = if (isDarkMode && !satelliteMode) {
        MapStyleOptions(DARK_MAP_STYLE_JSON)
      } else {
        null
      },
    )
  }

  val uiSettings = remember {
    MapUiSettings(
      zoomControlsEnabled = true,
      compassEnabled = true,
      myLocationButtonEnabled = false,
      mapToolbarEnabled = true,
    )
  }

  val towIcon = remember(context) { createVehicleMarkerBitmap(context, isTow = true, isSelected = false) }
  val towSelectedIcon = remember(context) { createVehicleMarkerBitmap(context, isTow = true, isSelected = true) }
  val techIcon = remember(context) { createVehicleMarkerBitmap(context, isTow = false, isSelected = false) }
  val techSelectedIcon = remember(context) { createVehicleMarkerBitmap(context, isTow = false, isSelected = true) }

  GoogleMap(
    modifier = Modifier.fillMaxSize(),
    cameraPositionState = cameraPositionState,
    properties = mapProperties,
    uiSettings = uiSettings,
  ) {
    // Customer Pickup Anchor & Soft Geofence
    val pickupPos = LatLng(customerLat, customerLng)
    Circle(
      center = pickupPos,
      radius = 2500.0,
      fillColor = Color(0xFF1A73E8).copy(alpha = 0.08f),
      strokeColor = Color(0xFF1A73E8).copy(alpha = 0.45f),
      strokeWidth = 3f,
    )
    Marker(
      state = MarkerState(position = pickupPos),
      title = if (isAr) "موقع العميل" else "Customer Pickup",
      icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE),
    )

    // Optional Towing Drop-Off Marker
    if (dropoffLat != null && dropoffLng != null) {
      val dropPos = LatLng(dropoffLat, dropoffLng)
      Marker(
        state = MarkerState(position = dropPos),
        title = if (isAr) "وجهة التنزيل" else "Drop-Off Workshop",
        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED),
      )
      Polyline(
        points = listOf(pickupPos, dropPos),
        color = Color(0xFFEA4335),
        width = 8f,
      )
    }

    // Selected Unit Route & Live Breadcrumb Trail
    selectedUnit?.let { unit ->
      if (unit.trail.size >= 2) {
        Polyline(
          points = unit.trail.map { LatLng(it.lat, it.lng) },
          color = if (unit.category == LiveFleetCategory.TOW_TRUCK) Color(0xFFF59E0B) else Color(0xFF10B981),
          width = 7f,
        )
      }
      Polyline(
        points = listOf(LatLng(unit.lat, unit.lng), pickupPos),
        color = Color(0xFF1A73E8),
        width = 9f,
      )
    }

    // Live Tracked Fleet Markers
    units.forEach { unit ->
      val isSelected = unit.id == selectedUnit?.id
      val markerState = remember(unit.id) { MarkerState(position = LatLng(unit.lat, unit.lng)) }
      LaunchedEffect(unit.lat, unit.lng) {
        markerState.position = LatLng(unit.lat, unit.lng)
      }
      val icon = when {
        unit.category == LiveFleetCategory.TOW_TRUCK && isSelected -> towSelectedIcon
        unit.category == LiveFleetCategory.TOW_TRUCK -> towIcon
        isSelected -> techSelectedIcon
        else -> techIcon
      }
      Marker(
        state = markerState,
        title = if (isAr) unit.nameAr else unit.nameEn,
        snippet = if (isAr) "${unit.etaMins} د • ${unit.speedKmh} كم/س" else "${unit.etaMins} min • ${unit.speedKmh} km/h",
        icon = icon,
        rotation = unit.headingDeg,
        anchor = Offset(0.5f, 0.5f),
        flat = true,
        onClick = {
          onMarkerTap(unit)
          false
        },
      )
    }
  }
}

@Composable
private fun InteractiveSaudiLiveFallbackMap(
  units: List<LiveTrackedUnit>,
  selectedUnit: LiveTrackedUnit?,
  selectedCity: SaudiCityHub,
  customerLat: Double,
  customerLng: Double,
  dropoffLat: Double?,
  dropoffLng: Double?,
  isDarkMode: Boolean,
  trafficEnabled: Boolean,
  satelliteMode: Boolean,
  zoomMultiplier: Float,
  isAr: Boolean,
  onSelectUnit: (LiveTrackedUnit) -> Unit,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "live_tracker_pulse")
  val pulseFactor by infiniteTransition.animateFloat(
    initialValue = 0.72f,
    targetValue = 1.24f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "pulse",
  )

  val isNationalView = selectedCity == SaudiCityHub.ALL_KSA

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val mapWidthDp = maxWidth
    val mapHeightDp = maxHeight

    fun projectPoint(lat: Double, lng: Double): Offset {
      return if (isNationalView) {
        // Geographic projection tuned for Saudi Arabia bounding box (lat 16.0..32.2, lng 34.5..55.6)
        val x = ((lng - 34.2) / (55.4 - 34.2)).toFloat()
        val y = (1.0 - (lat - 15.8) / (31.8 - 15.8)).toFloat()
        val cx = 0.5f
        val cy = 0.5f
        Offset(
          x = (cx + (x - cx) * zoomMultiplier).coerceIn(0.08f, 0.92f),
          y = (cy + (y - cy) * zoomMultiplier).coerceIn(0.10f, 0.90f),
        )
      } else {
        val latSpan = (0.14 / zoomMultiplier).coerceAtLeast(0.04)
        val lngSpan = latSpan / max(cos(Math.toRadians(selectedCity.centerLat)), 0.4)
        val x = (0.5 + ((lng - selectedCity.centerLng) / lngSpan) * 0.78).toFloat()
        val y = (0.5 - ((lat - selectedCity.centerLat) / latSpan) * 0.78).toFloat()
        Offset(
          x = x.coerceIn(0.10f, 0.90f),
          y = y.coerceIn(0.14f, 0.86f),
        )
      }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
      if (satelliteMode) {
        drawRect(
          brush = Brush.linearGradient(
            listOf(Color(0xFF1E2B24), Color(0xFF2F3E32), Color(0xFF4A4736)),
          ),
        )
      } else if (isNationalView) {
        drawGoogleSaudiMap(isDarkMode = isDarkMode)
      } else {
        val radiusHint = when {
          zoomMultiplier >= 1.5f -> 3
          zoomMultiplier >= 1.0f -> 6
          else -> 10
        }
        drawGoogleLocalCityMap(isDarkMode = isDarkMode, radiusKm = radiusHint)
      }

      // Simulated Traffic Density Overlay when toggled
      if (trafficEnabled) {
        val trafficColor = Color(0xFFEA4335).copy(alpha = 0.55f)
        val moderateColor = Color(0xFFFBBC04).copy(alpha = 0.62f)
        val smoothColor = Color(0xFF34A853).copy(alpha = 0.55f)
        if (isNationalView) {
          val riyadhPt = projectPoint(SaudiCityHub.RIYADH.centerLat, SaudiCityHub.RIYADH.centerLng)
          val jeddahPt = projectPoint(SaudiCityHub.JEDDAH.centerLat, SaudiCityHub.JEDDAH.centerLng)
          val easternPt = projectPoint(SaudiCityHub.EASTERN.centerLat, SaudiCityHub.EASTERN.centerLng)
          drawLine(
            color = smoothColor,
            start = Offset(size.width * riyadhPt.x, size.height * riyadhPt.y),
            end = Offset(size.width * easternPt.x, size.height * easternPt.y),
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round,
          )
          drawLine(
            color = moderateColor,
            start = Offset(size.width * riyadhPt.x, size.height * riyadhPt.y),
            end = Offset(size.width * jeddahPt.x, size.height * jeddahPt.y),
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round,
          )
        } else {
          drawLine(
            color = trafficColor,
            start = Offset(size.width * 0.14f, size.height * 0.92f),
            end = Offset(size.width * 0.45f, size.height * 0.52f),
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round,
          )
          drawLine(
            color = smoothColor,
            start = Offset(size.width * 0.45f, size.height * 0.52f),
            end = Offset(size.width * 0.88f, size.height * 0.08f),
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
      }

      val customerNorm = projectPoint(customerLat, customerLng)
      val customerPx = Offset(size.width * customerNorm.x, size.height * customerNorm.y)

      // Selected Unit Breadcrumb Trail + Route to Customer
      selectedUnit?.let { unit ->
        if (unit.trail.size >= 2) {
          val trailPath = Path().apply {
            unit.trail.forEachIndexed { index, pt ->
              val p = projectPoint(pt.lat, pt.lng)
              val off = Offset(size.width * p.x, size.height * p.y)
              if (index == 0) moveTo(off.x, off.y) else lineTo(off.x, off.y)
            }
          }
          drawPath(
            path = trailPath,
            color = (if (unit.category == LiveFleetCategory.TOW_TRUCK) Color(0xFFF59E0B) else Color(0xFF10B981))
              .copy(alpha = 0.82f),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
          )
        }

        val unitNorm = projectPoint(unit.lat, unit.lng)
        val unitPx = Offset(size.width * unitNorm.x, size.height * unitNorm.y)
        drawGoogleNavigationPolyline(
          start = unitPx,
          end = customerPx,
          routeColor = Color(0xFF1A73E8),
          casingColor = Color(0xFF0D47A1),
        )
      }

      // Optional Towing Drop-Off Route
      if (dropoffLat != null && dropoffLng != null && !isNationalView) {
        val dropNorm = projectPoint(dropoffLat, dropoffLng)
        val dropPx = Offset(size.width * dropNorm.x, size.height * dropNorm.y)
        drawLine(
          color = Color(0xFFEA4335),
          start = customerPx,
          end = dropPx,
          strokeWidth = 3.2.dp.toPx(),
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
        )
        drawCircle(color = Color.White, radius = 9.dp.toPx(), center = dropPx)
        drawCircle(color = Color(0xFFEA4335), radius = 6.5.dp.toPx(), center = dropPx)
      }

      // Customer Blue User Location Dot (visible when close to selected city or national view)
      drawGoogleBlueUserDot(center = customerPx, pulseFactor = pulseFactor)
    }

    // Subtle city labels in National Saudi view
    if (isNationalView) {
      val labelCities = listOf(
        SaudiCityHub.RIYADH,
        SaudiCityHub.JEDDAH,
        SaudiCityHub.EASTERN,
        SaudiCityHub.MAKKAH,
        SaudiCityHub.MADINAH,
      )
      labelCities.forEach { hub ->
        val norm = projectPoint(hub.centerLat, hub.centerLng)
        val x = (mapWidthDp * norm.x) - 34.dp
        val y = (mapHeightDp * norm.y) + 12.dp
        Text(
          text = if (isAr) hub.labelAr else hub.labelEn,
          color = if (satelliteMode || isDarkMode) Color.White.copy(alpha = 0.88f) else Color(0xFF2C3E50),
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
          modifier = Modifier.offset(x = x, y = y),
        )
      }
    }

    // Interactive Animated Vehicle / Tech Pins
    units.forEach { unit ->
      val norm = projectPoint(unit.lat, unit.lng)
      val isSelected = unit.id == selectedUnit?.id
      val pinSize = if (isSelected) 38.dp else 30.dp
      val x = (mapWidthDp * norm.x) - (pinSize / 2)
      val y = (mapHeightDp * norm.y) - (pinSize / 2)
      val pinColor = when {
        unit.category == LiveFleetCategory.TOW_TRUCK -> Color(0xFFEA580C)
        unit.status == LiveUnitStatus.ON_JOB -> Color(0xFF6366F1)
        else -> Color(0xFF059669)
      }

      Box(
        modifier = Modifier
          .offset(x = x, y = y)
          .size(48.dp)
          .clickable { onSelectUnit(unit) }
          .testTag("live_unit_pin_${unit.id}"),
        contentAlignment = Alignment.Center,
      ) {
        if (isSelected) {
          Box(
            modifier = Modifier
              .size(38.dp * pulseFactor.coerceIn(0.88f, 1.18f))
              .clip(CircleShape)
              .background(pinColor.copy(alpha = 0.28f)),
          )
        }
        Surface(
          shape = CircleShape,
          color = pinColor,
          border = BorderStroke(if (isSelected) 2.5.dp else 1.8.dp, Color.White),
          shadowElevation = if (isSelected) 8.dp else 4.dp,
          modifier = Modifier.size(pinSize),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = if (unit.category == LiveFleetCategory.TOW_TRUCK) {
                Icons.Filled.LocalShipping
              } else {
                Icons.Filled.Build
              },
              contentDescription = if (isAr) unit.nameAr else unit.nameEn,
              tint = Color.White,
              modifier = Modifier
                .size(if (isSelected) 20.dp else 15.dp)
                .rotate(if (unit.category == LiveFleetCategory.TOW_TRUCK) 0f else 0f),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LiveTrackedUnitTelemetryCard(
  unit: LiveTrackedUnit,
  lang: AppLang,
  onOpenNavigation: () -> Unit,
) {
  val isAr = lang == AppLang.AR
  val ext = LocalMostajelColors.current
  val isTow = unit.category == LiveFleetCategory.TOW_TRUCK
  val accentColor = if (isTow) ext.actionOrange else ext.successGreen
  val statusBg = when (unit.status) {
    LiveUnitStatus.EN_ROUTE -> ext.successGreenSoft
    LiveUnitStatus.AVAILABLE -> ext.skySoft
    LiveUnitStatus.ON_JOB -> ext.violetSoft
  }
  val statusFg = when (unit.status) {
    LiveUnitStatus.EN_ROUTE -> ext.successGreen
    LiveUnitStatus.AVAILABLE -> ext.skyBlue
    LiveUnitStatus.ON_JOB -> ext.violetAccent
  }
  val coordLabel = String.format(Locale.US, "%.4f°N, %.4f°E", unit.lat, unit.lng)

  MostajelCard(
    borderColor = accentColor.copy(alpha = 0.32f),
    modifier = Modifier.testTag("live_unit_telemetry_card"),
  ) {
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
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f),
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(accentColor),
            contentAlignment = Alignment.Center,
          ) {
            SoftShadowIcon(
              imageVector = if (isTow) Icons.Filled.LocalShipping else Icons.Filled.Build,
              contentDescription = null,
              tint = Color.White,
              size = 22.dp,
              shadowColor = Color.Black.copy(alpha = 0.28f),
            )
          }
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = if (isAr) unit.nameAr else unit.nameEn,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = if (isAr) "${unit.districtAr} • ${unit.vehicleOrBadgeAr}" else "${unit.districtEn} • ${unit.vehicleOrBadgeEn}",
              style = MaterialTheme.typography.labelSmall,
              color = ext.mutedText,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Surface(shape = RoundedCornerShape(50), color = statusBg) {
          Text(
            text = if (isAr) unit.status.labelAr else unit.status.labelEn,
            color = statusFg,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        TelemetryMiniChip(
          label = if (isAr) "الوصول" else "ETA",
          value = if (isAr) "${unit.etaMins} د" else "${unit.etaMins} min",
          accent = ext.successGreen,
          modifier = Modifier.weight(1f),
        )
        TelemetryMiniChip(
          label = if (isAr) "المسافة" else "Distance",
          value = "${unit.distanceKm} km",
          accent = ext.skyBlue,
          modifier = Modifier.weight(1f),
        )
        TelemetryMiniChip(
          label = if (isAr) "السرعة" else "Speed",
          value = "${unit.speedKmh} km/h",
          accent = ext.actionOrange,
          modifier = Modifier.weight(1f),
        )
        TelemetryMiniChip(
          label = if (isAr) "التقييم" else "Rating",
          value = "★ ${unit.rating}",
          accent = ext.warningAmber,
          modifier = Modifier.weight(1f),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
          Text(
            text = "$coordLabel • ${unit.headingDeg.toInt()}°",
            style = MaterialTheme.typography.labelSmall,
            color = ext.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
        }
        Spacer(Modifier.width(8.dp))
        Button(
          onClick = onOpenNavigation,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A73E8)),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("btn_live_unit_navigate"),
        ) {
          SoftShadowIcon(
            imageVector = Icons.Filled.Navigation,
            contentDescription = null,
            tint = Color.White,
            size = 16.dp,
            shadowColor = Color.Black.copy(alpha = 0.28f),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = if (isAr) "ملاحة Google" else "Directions",
            color = Color.White,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun TelemetryMiniChip(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  val ext = LocalMostajelColors.current
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = ext.cardSurfaceBottom,
    border = BorderStroke(0.7.dp, ext.cardBorder),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
        color = ext.mutedText,
        maxLines = 1,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        color = accent,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun PulsingLiveDot(isActive: Boolean) {
  val ext = LocalMostajelColors.current
  val infiniteTransition = rememberInfiniteTransition(label = "live_dot")
  val scale by infiniteTransition.animateFloat(
    initialValue = 0.85f,
    targetValue = 1.45f,
    animationSpec = infiniteRepeatable(
      animation = tween(1100, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "dot_scale",
  )
  val dotColor = if (isActive) ext.successGreen else ext.mutedText
  Box(modifier = Modifier.size(16.dp), contentAlignment = Alignment.Center) {
    if (isActive) {
      Box(
        modifier = Modifier
          .size(10.dp * scale)
          .clip(CircleShape)
          .background(dotColor.copy(alpha = (0.45f * (1.5f - scale)).coerceIn(0f, 0.45f))),
      )
    }
    Box(
      modifier = Modifier
        .size(9.dp)
        .clip(CircleShape)
        .background(dotColor),
    )
  }
}

/**
 * Compact Customer Home entry card launching the full-screen Live Saudi Fleet Google Map.
 */
@Composable
fun LiveSaudiFleetEntryCard(
  lang: AppLang,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isAr = lang == AppLang.AR
  val ext = LocalMostajelColors.current
  val cardShape = RoundedCornerShape(22.dp)
  val isKeyReady = remember { GoogleMapsConfig.isLiveMapsKeyConfigured() }

  Surface(
    shape = cardShape,
    color = Color.Transparent,
    border = BorderStroke(1.dp, Color(0xFF1A73E8).copy(alpha = 0.35f)),
    onClick = onClick,
    modifier = modifier
      .fillMaxWidth()
      .floatingClayShadow(
        shape = cardShape,
        shadowColor = Color(0xFF0A2A43),
        elevation = 8.dp,
        cornerRadiusDp = 22.dp,
      )
      .testTag("card_open_live_saudi_map"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.horizontalGradient(
            listOf(Color(0xFF0A2438), Color(0xFF0F3B52), Color(0xFF124E4B)),
          ),
        )
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(50.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(Color.White.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        SoftShadowIcon(
          imageVector = Icons.Filled.LocalShipping,
          contentDescription = null,
          tint = Color(0xFF67E8F9),
          size = 26.dp,
          shadowColor = Color.Black.copy(alpha = 0.32f),
        )
      }
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          PulsingLiveDot(isActive = true)
          Text(
            text = if (isAr) "خريطة التتبع المباشر في السعودية" else "Live Saudi Tracking Map",
            color = Color.White,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Text(
          text = if (isAr) {
            "تتبع السطحات وفنيي الصيانة لحظياً في الرياض وجدة والشرقية ومكة والمدينة"
          } else {
            "Track tow trucks & technicians live across Riyadh, Jeddah, Eastern, Makkah & Madinah"
          },
          color = Color.White.copy(alpha = 0.80f),
          style = MaterialTheme.typography.bodySmall,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (isKeyReady) {
            if (isAr) "خرائط Google Live مفعلة" else "Google Maps SDK active"
          } else {
            if (isAr) "معاينة تفاعلية فورية • اضغط للفتح" else "Interactive sandbox • Tap to track"
          },
          color = Color(0xFFFDE68A),
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        )
      }
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(Color.White.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        SoftShadowIcon(
          imageVector = Icons.Filled.OpenInFull,
          contentDescription = if (isAr) "فتح خريطة التتبع" else "Open live tracking map",
          tint = Color.White,
          size = 18.dp,
          shadowColor = Color.Black.copy(alpha = 0.28f),
        )
      }
    }
  }
}

private fun openGoogleMapsNavigation(context: Context, lat: Double, lng: Double, label: String) {
  runCatching {
    val navUri = Uri.parse("google.navigation:q=$lat,$lng")
    val navIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
      setPackage("com.google.android.apps.maps")
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (navIntent.resolveActivity(context.packageManager) != null) {
      context.startActivity(navIntent)
    } else {
      val geoUri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(label)})")
      val fallbackIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(fallbackIntent)
    }
  }
}

private fun createVehicleMarkerBitmap(
  context: Context,
  isTow: Boolean,
  isSelected: Boolean,
): BitmapDescriptor {
  val density = context.resources.displayMetrics.density
  val sizePx = ((if (isSelected) 44f else 36f) * density).toInt().coerceAtLeast(36)
  val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
  val canvas = AndroidCanvas(bitmap)
  val cx = sizePx / 2f
  val cy = sizePx / 2f
  val radius = sizePx * 0.42f

  val fillColor = if (isTow) Color(0xFFEA580C).toArgb() else Color(0xFF059669).toArgb()
  val paint = Paint(Paint.ANTI_ALIAS_FLAG)

  // Outer shadow ring
  paint.color = android.graphics.Color.argb(65, 0, 0, 0)
  canvas.drawCircle(cx, cy + 2f * density, radius + 2f * density, paint)

  // White halo
  paint.color = android.graphics.Color.WHITE
  canvas.drawCircle(cx, cy, radius + (if (isSelected) 3f else 2f) * density, paint)

  // Colored body
  paint.color = fillColor
  canvas.drawCircle(cx, cy, radius, paint)

  // Simple crisp directional vehicle glyph inside marker
  paint.color = android.graphics.Color.WHITE
  val inner = radius * 0.48f
  val rect = RectF(cx - inner * 0.9f, cy - inner * 0.65f, cx + inner * 0.9f, cy + inner * 0.65f)
  canvas.drawRoundRect(rect, 3f * density, 3f * density, paint)

  // Forward heading pointer at top edge
  val path = android.graphics.Path().apply {
    moveTo(cx, cy - radius - 3f * density)
    lineTo(cx - 5f * density, cy - radius + 4f * density)
    lineTo(cx + 5f * density, cy - radius + 4f * density)
    close()
  }
  canvas.drawPath(path, paint)

  return BitmapDescriptorFactory.fromBitmap(bitmap)
}
