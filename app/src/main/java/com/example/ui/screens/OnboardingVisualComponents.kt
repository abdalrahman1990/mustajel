package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

// Dedicated dark luxury cinematic tokens for the full-bleed onboarding experience.
// These anchor high-contrast white/gold typography over full-bleed twilight photography.
internal val OnboardingObsidian = Color(0xFF06110E)
internal val OnboardingGlassBg = Color(0xFF0B211C).copy(alpha = 0.62f)
internal val OnboardingGlassStroke = Color.White.copy(alpha = 0.22f)
internal val OnboardingGold = Color(0xFFE6C267)
internal val OnboardingEmeraldGlow = Color(0xFF10B981)
internal val OnboardingSoftText = Color(0xFFD5E2DE)

@Immutable
internal data class OnboardingSlideSpec(
  @param:DrawableRes val heroImageRes: Int,
  val stepCodeAr: String,
  val stepCodeEn: String,
  val titlePrefixAr: String,
  val titlePrefixEn: String,
  val titleAccentAr: String,
  val titleAccentEn: String,
  val subtitleAr: String,
  val subtitleEn: String,
  val accentColor: Color,
  val contentDescriptionAr: String,
  val contentDescriptionEn: String,
)

internal val onboardingSlides = listOf(
  OnboardingSlideSpec(
    heroImageRes = R.drawable.img_onboarding_dispatch_1797943826179,
    stepCodeAr = "٠١  •  استجابة فورية",
    stepCodeEn = "01  •  INSTANT DISPATCH",
    titlePrefixAr = "حوّل الأعطال المفاجئة\nإلى ",
    titlePrefixEn = "Turn emergencies\ninto ",
    titleAccentAr = "حلول فورية",
    titleAccentEn = "fast solutions",
    subtitleAr = "فنيون معتمدون للسباكة والكهرباء والتكييف وسطحة السيارات يصلونك في دقائق.",
    subtitleEn = "Vetted home repair pros and 24/7 car towing dispatched to your door in three quick taps.",
    accentColor = OnboardingGold,
    contentDescriptionAr = "سيارة خدمة مستعجل أمام فيلا عصرية في الرياض عند الغسق",
    contentDescriptionEn = "Mosta'jel service van arriving at a modern Riyadh villa at dusk",
  ),
  OnboardingSlideSpec(
    heroImageRes = R.drawable.img_onboarding_live_map_1797943825472,
    stepCodeAr = "٠٢  •  رادار مباشر",
    stepCodeEn = "02  •  LIVE RADAR",
    titlePrefixAr = "شاهد أقرب الفنيين\n",
    titlePrefixEn = "See nearby pros\n",
    titleAccentAr = "على الخريطة مباشرة",
    titleAccentEn = "on a live map",
    subtitleAr = "قارن أوقات الوصول الدقيقة والتقييمات في مدينتك، وتابع تحرك الفني لحظة بلحظة.",
    subtitleEn = "Compare live arrival ETAs and verified ratings across your city, and track every route live.",
    accentColor = OnboardingEmeraldGlow,
    contentDescriptionAr = "منظر جوي ليلي لأبراج الرياض ومسارات التوزيع المباشرة",
    contentDescriptionEn = "Aerial twilight view of Riyadh skyline with illuminated dispatch corridors",
  ),
  OnboardingSlideSpec(
    heroImageRes = R.drawable.img_onboarding_escrow_trust_1797943827273,
    stepCodeAr = "٠٣  •  ضمان وأمان مالي",
    stepCodeEn = "03  •  ESCROW & TRUST",
    titlePrefixAr = "تسعيرة شفافة و\n",
    titlePrefixEn = "Clear prices &\n",
    titleAccentAr = "تتبع وموثوقية",
    titleAccentEn = "safe tracking",
    subtitleAr = "اعتمد السعر قبل البدء، ادفع عبر مدى أو Apple Pay بحماية الضمان، وقيّم تجربتك.",
    subtitleEn = "Approve exact quotes before work begins, pay safely with Mada or Apple Pay escrow, and rate every visit.",
    accentColor = OnboardingGold,
    contentDescriptionAr = "عميلة تُتم دفعة رقمية آمنة بهاتفها في منزل عصري هادئ",
    contentDescriptionEn = "Homeowner calmly completing a contactless mobile payment inside a minimalist living room",
  ),
)

@Composable
internal fun OnboardingHeroServiceDeck(isAr: Boolean) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    LiveStatusGlassPill(
      icon = Icons.Filled.Bolt,
      label = if (isAr) "١٩+ خدمة طوارئ ومنزل • ٢٤/٧" else "19+ Emergency & Home Services • 24/7",
      accentColor = OnboardingGold,
      showPulse = true,
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OnboardingMiniServiceTile(
        imageRes = R.drawable.img_towing_truck_3d_1797116461884,
        title = if (isAr) "سطحة" else "Towing",
        meta = if (isAr) "١٠ د" else "10m",
        modifier = Modifier.weight(1f),
      )
      OnboardingMiniServiceTile(
        imageRes = R.drawable.img_plumbing_3d_1797159186156,
        title = if (isAr) "سباكة" else "Plumbing",
        meta = if (isAr) "٨ د" else "8m",
        modifier = Modifier.weight(1f),
      )
      OnboardingMiniServiceTile(
        imageRes = R.drawable.img_ac_cooling_3d_1797334214789,
        title = if (isAr) "تكييف" else "AC Care",
        meta = "4.9★",
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun OnboardingMiniServiceTile(
  @DrawableRes imageRes: Int,
  title: String,
  meta: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = OnboardingGlassBg,
    border = BorderStroke(1.dp, OnboardingGlassStroke),
    modifier = modifier.height(104.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Box(
        modifier = Modifier
          .size(48.dp)
          .clip(RoundedCornerShape(12.dp))
          .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
      ) {
        Image(
          painter = painterResource(id = imageRes),
          contentDescription = title,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = meta,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
        color = OnboardingGold,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
      )
    }
  }
}

@Composable
internal fun OnboardingLiveRadarCard(isAr: Boolean) {
  val infinite = rememberInfiniteTransition(label = "onboarding_radar")
  val pulseProgress by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1900, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "onboarding_radar_pulse",
  )

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = OnboardingGlassBg,
    border = BorderStroke(1.dp, OnboardingGlassStroke),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Animated radar pulse emblem
      Box(
        modifier = Modifier.size(52.dp),
        contentAlignment = Alignment.Center,
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val radius = size.minDimension / 2f
          drawCircle(
            color = OnboardingEmeraldGlow.copy(alpha = (1f - pulseProgress) * 0.45f),
            radius = radius * (0.4f + pulseProgress * 0.6f),
          )
          drawCircle(
            color = OnboardingEmeraldGlow.copy(alpha = 0.25f),
            radius = radius * 0.72f,
            style = Stroke(width = 2f),
          )
        }
        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(
              Brush.linearGradient(listOf(Color(0xFF0A5C43), OnboardingEmeraldGlow)),
            ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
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
            text = if (isAr) "٣ فنيين قريبين منك الآن" else "3 Pros Nearby Right Now",
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Schedule,
            contentDescription = null,
            tint = OnboardingGold,
            modifier = Modifier.size(13.dp),
          )
          Text(
            text = if (isAr) "أقرب وصول: ٨ دقائق • الرياض" else "Closest ETA: 8 mins • Riyadh",
            style = MaterialTheme.typography.labelSmall,
            color = OnboardingSoftText,
            maxLines = 1,
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(50),
        color = OnboardingEmeraldGlow.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, OnboardingEmeraldGlow.copy(alpha = 0.55f)),
      ) {
        Text(
          text = if (isAr) "مباشر" else "LIVE",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.ExtraBold,
          color = Color(0xFF6EE7B7),
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
      }
    }
  }
}

@Composable
internal fun OnboardingEscrowTrustCard(isAr: Boolean) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = OnboardingGlassBg,
    border = BorderStroke(1.dp, OnboardingGold.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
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
        ) {
          Box(
            modifier = Modifier
              .size(34.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(OnboardingGold.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.Shield,
              contentDescription = null,
              tint = OnboardingGold,
              modifier = Modifier.size(19.dp),
            )
          }
          Column {
            Text(
              text = if (isAr) "محفظة الضمان بالريال" else "SAR Escrow Protection",
              style = MaterialTheme.typography.titleSmall,
              color = Color.White,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = if (isAr) "يُحفظ المبلغ حتى اعتمادك للعمل" else "Held safely until you approve",
              style = MaterialTheme.typography.labelSmall,
              color = OnboardingSoftText,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(50),
          color = OnboardingGold.copy(alpha = 0.18f),
          border = BorderStroke(1.dp, OnboardingGold.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Star,
              contentDescription = null,
              tint = OnboardingGold,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = "4.9",
              style = MaterialTheme.typography.labelSmall,
              color = OnboardingGold,
              fontWeight = FontWeight.ExtraBold,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        GlassTrustChip(
          text = if (isAr) "مدى • Apple Pay" else "Mada • Apple Pay",
          icon = Icons.Filled.CheckCircle,
          tint = Color(0xFF6EE7B7),
          modifier = Modifier.weight(1f),
        )
        GlassTrustChip(
          text = if (isAr) "تعويض ١٠٪ تأخير" else "10% Late SLA Credit",
          icon = Icons.Filled.Schedule,
          tint = OnboardingGold,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
internal fun LiveStatusGlassPill(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  accentColor: Color,
  showPulse: Boolean = false,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(50),
    color = OnboardingGlassBg,
    border = BorderStroke(1.dp, OnboardingGlassStroke),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
      if (showPulse) {
        val infinite = rememberInfiniteTransition(label = "pill_pulse")
        val alpha by infinite.animateFloat(
          initialValue = 0.45f,
          targetValue = 1f,
          animationSpec = infiniteRepeatable(
            animation = tween(950, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
          ),
          label = "pill_pulse_alpha",
        )
        Box(
          modifier = Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(OnboardingEmeraldGlow.copy(alpha = alpha)),
        )
      }
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accentColor,
        modifier = Modifier.size(14.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun GlassTrustChip(
  text: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = Color.White.copy(alpha = 0.08f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(13.dp),
      )
      Spacer(modifier = Modifier.width(5.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
internal fun OnboardingProgressRing(
  progress: Float,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val strokeWidth = 2.6.dp.toPx()
    drawArc(
      color = Color.White.copy(alpha = 0.22f),
      startAngle = -90f,
      sweepAngle = 360f,
      useCenter = false,
      style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
    )
    drawArc(
      color = OnboardingGold,
      startAngle = -90f,
      sweepAngle = 360f * progress.coerceIn(0f, 1f),
      useCenter = false,
      style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
    )
  }
}
