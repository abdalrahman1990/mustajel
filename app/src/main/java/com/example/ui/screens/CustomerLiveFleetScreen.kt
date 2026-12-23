package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.LiveFleetCategory
import com.example.domain.LiveSaudiFleetEngine
import com.example.domain.LiveUnitStatus
import com.example.domain.SaudiCityHub
import com.example.ui.components.MostajelCard
import com.example.ui.components.PrimaryActionButton
import com.example.ui.components.SaudiLiveGoogleMapTracker
import com.example.ui.components.SoftShadowIcon
import com.example.ui.components.SubScreenHeader
import com.example.ui.i18n.AppLang
import com.example.ui.model.MostajelPhase2State
import com.example.ui.theme.LocalMostajelColors

/**
 * Full-screen customer live tracking hub showing active tow truck drivers and
 * maintenance technicians across Saudi Arabia on Google Maps.
 */
@Composable
fun CustomerLiveFleetScreen(
  state: MostajelPhase2State,
  onRequestService: (String) -> Unit,
  onBack: () -> Unit,
) {
  val isAr = state.lang == AppLang.AR
  val ext = LocalMostajelColors.current
  val directoryUnits = remember(state.pickupLat, state.pickupLng, state.activeOrder.code) {
    LiveSaudiFleetEngine.filterAndEnrich(
      units = LiveSaudiFleetEngine.seedSaudiFleet(activeOrderCode = state.activeOrder.code),
      category = LiveFleetCategory.ALL,
      cityHub = SaudiCityHub.ALL_KSA,
      customerLat = state.pickupLat,
      customerLng = state.pickupLng,
    )
  }

  Column(modifier = Modifier.fillMaxSize()) {
    SubScreenHeader(
      title = if (isAr) "التتبع المباشر في السعودية" else "Live Saudi Tracking",
      subtitle = if (isAr) "السطحات وفنيو الصيانة • بث مباشر" else "Tow trucks & maintenance techs live",
      onBack = onBack,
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
          dropoffLat = if (state.selectedServiceSlug == "towing") state.dropoffLat else null,
          dropoffLng = if (state.selectedServiceSlug == "towing") state.dropoffLng else null,
          activeOrderCode = state.activeOrder.code,
          initialCityHub = SaudiCityHub.ALL_KSA,
          initialCategory = LiveFleetCategory.ALL,
          mapHeight = 360.dp,
          showCitySelector = true,
          showCategoryFilter = true,
          showSelectedUnitCard = true,
        )
      }

      item {
        Text(
          text = if (isAr) "الوحدات المتاحة الآن في المملكة" else "Active Units Across Saudi Arabia",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          modifier = Modifier.testTag("live_fleet_directory_heading"),
        )
      }

      items(directoryUnits, key = { it.id }) { unit ->
        val isTow = unit.category == LiveFleetCategory.TOW_TRUCK
        val accent = if (isTow) ext.actionOrange else ext.successGreen
        val statusLabel = if (isAr) unit.status.labelAr else unit.status.labelEn
        val statusColor = when (unit.status) {
          LiveUnitStatus.EN_ROUTE -> ext.successGreen
          LiveUnitStatus.AVAILABLE -> ext.skyBlue
          LiveUnitStatus.ON_JOB -> ext.violetAccent
        }

        MostajelCard(
          onClick = { onRequestService(unit.serviceSlug) },
          borderColor = ext.cardBorder,
          modifier = Modifier.testTag("fleet_directory_card_${unit.id}"),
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
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accent.copy(alpha = 0.14f)),
              contentAlignment = Alignment.Center,
            ) {
              SoftShadowIcon(
                imageVector = if (isTow) Icons.Filled.LocalShipping else Icons.Filled.Build,
                contentDescription = null,
                tint = accent,
                size = 22.dp,
                shadowColor = accent.copy(alpha = 0.25f),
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
                Text(
                  text = if (isAr) unit.nameAr else unit.nameEn,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false),
                )
                Surface(
                  shape = RoundedCornerShape(50),
                  color = statusColor.copy(alpha = 0.14f),
                  border = BorderStroke(0.6.dp, statusColor.copy(alpha = 0.35f)),
                ) {
                  Text(
                    text = statusLabel,
                    color = statusColor,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                  )
                }
              }
              Text(
                text = if (isAr) {
                  "${unit.cityHub.labelAr} • ${unit.districtAr} • ~${unit.etaMins} د"
                } else {
                  "${unit.cityHub.labelEn} • ${unit.districtEn} • ~${unit.etaMins} min"
                },
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = if (isAr) unit.vehicleOrBadgeAr else unit.vehicleOrBadgeEn,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      item {
        PrimaryActionButton(
          text = if (isAr) "اطلب أقرب سطحة الآن" else "Dispatch Nearest Tow Truck",
          onClick = { onRequestService("towing") },
          containerColor = ext.actionOrange,
          modifier = Modifier.testTag("btn_live_fleet_dispatch_tow"),
        )
      }
    }
  }
}
