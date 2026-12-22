package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.Service3DIcon
import com.example.ui.components.floatingClayShadow
import com.example.ui.i18n.AppLang
import com.example.ui.theme.LocalMostajelColors
import com.example.ui.theme.PlayfairEditorialFamily
import kotlinx.coroutines.launch

@Composable
fun FirstInstallOnboardingScreen(
  lang: AppLang,
  onToggleLang: () -> Unit,
  onComplete: () -> Unit,
) {
  val ext = LocalMostajelColors.current
  val isAr = lang == AppLang.AR
  val pagerState = rememberPagerState(pageCount = { 3 })
  val coroutineScope = rememberCoroutineScope()

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(ext.onboardingPaper, ext.onboardingCream, ext.onboardingEnvelope.copy(alpha = 0.55f)),
        ),
      )
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .testTag("onboarding_splash_root"),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 560.dp)
        .padding(horizontal = 22.dp, vertical = 12.dp),
    ) {
      // Top bar: Language toggle + Skip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = onToggleLang,
          shape = RoundedCornerShape(50),
          border = BorderStroke(1.dp, ext.cardBorder),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("btn_onboarding_lang"),
        ) {
          Icon(
            imageVector = Icons.Filled.Public,
            contentDescription = if (isAr) "تغيير اللغة" else "Switch language",
            tint = ext.onboardingInk,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (isAr) "EN" else "عربي",
            style = MaterialTheme.typography.labelMedium,
            color = ext.onboardingInk,
          )
        }

        TextButton(
          onClick = onComplete,
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("btn_onboarding_skip"),
        ) {
          Text(
            text = if (isAr) "تخطي" else "Skip",
            style = MaterialTheme.typography.titleSmall,
            color = ext.onboardingInk.copy(alpha = 0.78f),
          )
        }
      }

      // 3-Page Tactile Tutorial Pager
      HorizontalPager(
        state = pagerState,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .testTag("onboarding_pager"),
      ) { page ->
        when (page) {
          0 -> OnboardingServicesPocketPage(isAr = isAr)
          1 -> OnboardingLiveMapPage(isAr = isAr)
          else -> OnboardingQuotesTrackingPage(isAr = isAr)
        }
      }

      // Bottom Bar: Pagination Dots + Circular/Pill Next Button
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.testTag("onboarding_page_indicator"),
        ) {
          repeat(3) { index ->
            val selected = pagerState.currentPage == index
            val dotWidth by animateDpAsState(
              targetValue = if (selected) 22.dp else 8.dp,
              animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
              label = "onboarding_dot_width",
            )
            Box(
              modifier = Modifier
                .height(8.dp)
                .width(dotWidth)
                .clip(CircleShape)
                .background(
                  if (selected) ext.onboardingInk else ext.onboardingInk.copy(alpha = 0.22f),
                ),
            )
          }
        }

        val isLastPage = pagerState.currentPage == 2
        Button(
          onClick = {
            if (!isLastPage) {
              coroutineScope.launch {
                pagerState.animateScrollToPage(pagerState.currentPage + 1)
              }
            } else {
              onComplete()
            }
          },
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.buttonColors(
            containerColor = ext.onboardingInk,
            contentColor = ext.onboardingPaper,
          ),
          contentPadding = if (isLastPage) {
            PaddingValues(horizontal = 22.dp, vertical = 14.dp)
          } else {
            PaddingValues(0.dp)
          },
          modifier = Modifier
            .heightIn(min = 56.dp)
            .then(if (isLastPage) Modifier else Modifier.size(56.dp))
            .testTag("btn_onboarding_next"),
        ) {
          AnimatedContent(
            targetState = isLastPage,
            label = "onboarding_cta_content",
          ) { finalPage ->
            if (finalPage) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = if (isAr) "ابدأ الآن" else "Get Started",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = if (isAr) "ابدأ استخدام مستعجل" else "Get started",
                  modifier = Modifier.size(18.dp),
                )
              }
            } else {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = if (isAr) "التالي" else "Next page",
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OnboardingServicesPocketPage(isAr: Boolean) {
  val ext = LocalMostajelColors.current
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(vertical = 8.dp)
      .testTag("onboarding_page_0"),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Tactile Pocket + Stacked 3D Service Cards Collage
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(340.dp),
      contentAlignment = Alignment.Center,
    ) {
      PlayfulAccentRays(
        color = ext.onboardingCoral,
        modifier = Modifier
          .align(Alignment.TopStart)
          .offset(x = 18.dp, y = 18.dp)
          .size(38.dp),
      )

      // Left tilted card (Plumbing)
      ServicePhotoCard(
        rotationDeg = -10f,
        accentBg = ext.skySoft,
        title = if (isAr) "سباكة طارئة" else "Fast Plumbing",
        badge = if (isAr) "٨ د" else "8 min",
        badgeColor = ext.skyBlue,
        slug = "plumbing",
        modifier = Modifier
          .align(Alignment.CenterStart)
          .offset(x = 16.dp, y = (-38).dp),
      )

      // Right tilted card (AC & Cooling)
      ServicePhotoCard(
        rotationDeg = 10f,
        accentBg = ext.actionOrangeSoft,
        title = if (isAr) "تكييف وتبريد" else "AC & Cooling",
        badge = if (isAr) "٤.٩ ★" else "4.9 ★",
        badgeColor = ext.actionOrange,
        slug = "ac",
        modifier = Modifier
          .align(Alignment.CenterEnd)
          .offset(x = (-16).dp, y = (-26).dp),
      )

      // Center hero card (Car Towing)
      ServicePhotoCard(
        rotationDeg = 2f,
        accentBg = ext.successGreenSoft,
        title = if (isAr) "سطحة وإنقاذ" else "Car Towing",
        badge = if (isAr) "٢٤/٧" else "24/7 SOS",
        badgeColor = ext.successGreen,
        slug = "towing",
        modifier = Modifier
          .align(Alignment.Center)
          .offset(y = (-54).dp),
      )

      // Front tactile envelope pocket
      Surface(
        shape = RoundedCornerShape(28.dp),
        color = ext.onboardingEnvelope,
        border = BorderStroke(1.2.dp, ext.cardBorder.copy(alpha = 0.7f)),
        modifier = Modifier
          .fillMaxWidth()
          .height(152.dp)
          .align(Alignment.BottomCenter)
          .padding(horizontal = 6.dp)
          .offset(y = (-18).dp)
          .floatingClayShadow(
            shape = RoundedCornerShape(28.dp),
            shadowColor = ext.clayShadow.copy(alpha = 0.25f),
            elevation = 14.dp,
            cornerRadiusDp = 28.dp,
          ),
      ) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
          // Top pocket flap clasp
          Box(
            modifier = Modifier
              .align(Alignment.TopCenter)
              .size(width = 36.dp, height = 22.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(ext.onboardingCoral.copy(alpha = 0.35f)),
          )

          // Warm gold tag pill ("مستعجل • 24/7")
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = ext.warningAmberSoft,
            border = BorderStroke(1.dp, ext.warningAmber.copy(alpha = 0.45f)),
            modifier = Modifier
              .align(Alignment.TopStart)
              .offset(y = 6.dp)
              .rotate(-7f),
          ) {
            Text(
              text = if (isAr) "مستعجل ⚡" else "Mosta'jel ♡",
              style = MaterialTheme.typography.labelLarge,
              color = ext.onboardingInk,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }

          // Subtle embossed bolt badge at bottom-start
          Row(
            modifier = Modifier.align(Alignment.BottomStart),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Bolt,
              contentDescription = null,
              tint = ext.onboardingInk.copy(alpha = 0.35f),
              modifier = Modifier.size(22.dp),
            )
            Text(
              text = if (isAr) "١٩+ خدمة فورية" else "19+ On-Demand Services",
              style = MaterialTheme.typography.labelMedium,
              color = ext.mutedText,
            )
          }
        }
      }

      // Scalloped Stamp Sticker overlapping bottom-right of pocket
      PostageStampBadge(
        topText = if (isAr) "فوري" else "INSTANT",
        bottomText = if (isAr) "٣ خطوات" else "3 TAPS",
        accentColor = ext.onboardingCoral,
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .offset(x = (-10).dp, y = (-6).dp)
          .rotate(-8f),
      )
    }

    // Headline + Subtitle (Lower half)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 8.dp, bottom = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(verticalAlignment = Alignment.Top) {
        Text(
          text = buildAnnotatedString {
            append(if (isAr) "حوّل الأعطال المفاجئة\nإلى " else "Turn emergencies\ninto ")
            withStyle(
              SpanStyle(
                color = ext.onboardingCoral,
                fontFamily = if (isAr) null else PlayfairEditorialFamily,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.ExtraBold,
              ),
            ) {
              append(if (isAr) "حلول فورية" else "fast solutions")
            }
          },
          style = MaterialTheme.typography.displaySmall.copy(
            fontSize = 30.sp,
            lineHeight = 36.sp,
          ),
          color = ext.onboardingInk,
          modifier = Modifier.weight(1f),
        )
        PlayfulAccentRays(
          color = ext.warningAmber,
          modifier = Modifier
            .padding(top = 14.dp)
            .size(34.dp)
            .rotate(135f),
        )
      }

      Text(
        text = if (isAr) {
          "اطلب فني سباكة، كهرباء، تكييف أو سطحة سيارات معتمد في ٣ خطوات سريعة وبدون تعقيد."
        } else {
          "Capture your issue, pick a vetted home repair or car towing pro, and get help in 3 quick taps."
        },
        style = MaterialTheme.typography.bodyLarge,
        color = ext.mutedText,
      )
    }
  }
}

@Composable
private fun OnboardingLiveMapPage(isAr: Boolean) {
  val ext = LocalMostajelColors.current
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(vertical = 8.dp)
      .testTag("onboarding_page_1"),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Headline at TOP (mirroring center panel of reference image)
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(verticalAlignment = Alignment.Top) {
        Text(
          text = buildAnnotatedString {
            append(if (isAr) "شاهد أقرب الفنيين\n" else "See nearby pros\n")
            withStyle(
              SpanStyle(
                color = ext.successGreen,
                fontFamily = if (isAr) null else PlayfairEditorialFamily,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.ExtraBold,
              ),
            ) {
              append(if (isAr) "على الخريطة مباشرة" else "on a live map")
            }
          },
          style = MaterialTheme.typography.displaySmall.copy(
            fontSize = 30.sp,
            lineHeight = 36.sp,
          ),
          color = ext.onboardingInk,
          modifier = Modifier.weight(1f),
        )
        PlayfulAccentRays(
          color = ext.successGreen,
          modifier = Modifier
            .padding(top = 8.dp)
            .size(36.dp)
            .rotate(120f),
        )
      }

      Text(
        text = if (isAr) {
          "قارن المسافة والوصول المتوقع والأسعار والتقييمات حولك في الرياض واختر الأنسب قبل التأكيد."
        } else {
          "Pin your location, compare live arrival ETAs and ratings around you, and widen search radius anytime."
        },
        style = MaterialTheme.typography.bodyLarge,
        color = ext.mutedText,
      )
    }

    // Stylized Interactive-Look Riyadh Map + Floating 3D Sticker Pins
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = ext.onboardingPaper,
      border = BorderStroke(1.2.dp, ext.cardBorder),
      modifier = Modifier
        .fillMaxWidth()
        .height(340.dp)
        .floatingClayShadow(
          shape = RoundedCornerShape(28.dp),
          shadowColor = ext.successGreen.copy(alpha = 0.22f),
          elevation = 12.dp,
          cornerRadiusDp = 28.dp,
        ),
    ) {
      Box(modifier = Modifier.fillMaxSize()) {
        val roadPrimary = ext.warningAmberSoft
        val roadSecondary = ext.onboardingEnvelope
        val parkFill = ext.successGreenSoft
        val routeColor = ext.onboardingInk.copy(alpha = 0.45f)

        Canvas(modifier = Modifier.fillMaxSize()) {
          val w = size.width
          val h = size.height

          // Green neighborhood park blocks
          drawRoundRect(
            color = parkFill,
            topLeft = Offset(w * 0.08f, h * 0.14f),
            size = Size(w * 0.26f, h * 0.22f),
            cornerRadius = CornerRadius(24f, 24f),
          )
          drawRoundRect(
            color = parkFill,
            topLeft = Offset(w * 0.58f, h * 0.58f),
            size = Size(w * 0.28f, h * 0.24f),
            cornerRadius = CornerRadius(24f, 24f),
          )

          // Secondary street grid
          val gridOffsets = listOf(0.22f, 0.48f, 0.74f)
          gridOffsets.forEach { p ->
            drawLine(
              color = roadSecondary,
              start = Offset(0f, h * p),
              end = Offset(w, h * p),
              strokeWidth = 10f,
            )
            drawLine(
              color = roadSecondary,
              start = Offset(w * p, 0f),
              end = Offset(w * p, h),
              strokeWidth = 10f,
            )
          }

          // Diagonal golden main highway arteries
          drawLine(
            color = roadPrimary,
            start = Offset(-20f, h * 0.85f),
            end = Offset(w + 20f, h * 0.18f),
            strokeWidth = 22f,
            cap = StrokeCap.Round,
          )
          drawLine(
            color = roadPrimary,
            start = Offset(w * 0.12f, -10f),
            end = Offset(w * 0.86f, h + 10f),
            strokeWidth = 16f,
            cap = StrokeCap.Round,
          )

          // Dashed dispatch radar route
          val dashedPath = Path().apply {
            moveTo(w * 0.20f, h * 0.30f)
            quadraticTo(w * 0.48f, h * 0.12f, w * 0.50f, h * 0.48f)
            quadraticTo(w * 0.54f, h * 0.72f, w * 0.78f, h * 0.76f)
          }
          drawPath(
            path = dashedPath,
            color = routeColor,
            style = Stroke(
              width = 4.5f,
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f),
              cap = StrokeCap.Round,
            ),
          )
        }

        // Center customer location pin
        Column(
          modifier = Modifier.align(Alignment.Center),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(ext.onboardingPaper)
              .border(2.dp, ext.onboardingCoral, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.LocationOn,
              contentDescription = null,
              tint = ext.onboardingCoral,
              modifier = Modifier.size(28.dp),
            )
          }
          Surface(
            shape = RoundedCornerShape(50),
            color = ext.onboardingPaper,
            border = BorderStroke(1.dp, ext.cardBorder),
          ) {
            Text(
              text = if (isAr) "الرياض • موقعك" else "Riyadh • You",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.ExtraBold,
              color = ext.onboardingInk,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
            )
          }
        }

        // Floating sticker pins (just like landmark stickers in the mockup)
        MapStickerBadge(
          label = if (isAr) "٨ د • سباكة" else "8 min • Plumbing",
          bgColor = ext.onboardingCoral,
          slug = "plumbing",
          rotationDeg = -4f,
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(start = 14.dp, top = 18.dp),
        )

        MapStickerBadge(
          label = if (isAr) "١٠ د • سطحة" else "10 min • Towing",
          bgColor = ext.warningAmber,
          slug = "towing",
          rotationDeg = 5f,
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(end = 14.dp, top = 34.dp),
        )

        MapStickerBadge(
          label = if (isAr) "٤.٩ ★ كهرباء" else "4.9 ★ Electric",
          bgColor = ext.skyBlue,
          slug = "electricity",
          rotationDeg = -3f,
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(start = 14.dp, bottom = 22.dp),
        )

        MapStickerBadge(
          label = if (isAr) "ضمان ١٠٪ تأخير" else "10% Late SLA",
          bgColor = ext.successGreen,
          slug = "ac",
          rotationDeg = 3f,
          modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(end = 14.dp, bottom = 18.dp),
        )
      }
    }
  }
}

@Composable
private fun OnboardingQuotesTrackingPage(isAr: Boolean) {
  val ext = LocalMostajelColors.current
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(vertical = 8.dp)
      .testTag("onboarding_page_2"),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Tactile Spiral Notebook + Taped Photo + Verified Quote Card Collage
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(340.dp),
      contentAlignment = Alignment.Center,
    ) {
      // Spiral notebook page base
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = ext.onboardingPaper,
        border = BorderStroke(1.2.dp, ext.cardBorder),
        modifier = Modifier
          .fillMaxWidth()
          .height(256.dp)
          .padding(horizontal = 10.dp)
          .floatingClayShadow(
            shape = RoundedCornerShape(24.dp),
            shadowColor = ext.violetAccent.copy(alpha = 0.20f),
            elevation = 14.dp,
            cornerRadiusDp = 24.dp,
          ),
      ) {
        Row(modifier = Modifier.fillMaxSize()) {
          // Spiral binder rings strip on start edge
          Column(
            modifier = Modifier
              .width(26.dp)
              .fillMaxSize()
              .background(ext.onboardingEnvelope.copy(alpha = 0.55f))
              .padding(vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            repeat(6) {
              Box(
                modifier = Modifier
                  .size(width = 16.dp, height = 10.dp)
                  .clip(RoundedCornerShape(50))
                  .background(ext.clayShadow.copy(alpha = 0.45f)),
              )
            }
          }

          // Notebook interior: Left photo card + Right transparent quote notes
          Row(
            modifier = Modifier
              .weight(1f)
              .fillMaxSize()
              .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            // Taped polaroid-style service snapshot
            Box(
              modifier = Modifier
                .weight(0.95f)
                .padding(top = 8.dp),
              contentAlignment = Alignment.TopCenter,
            ) {
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = ext.skySoft,
                border = BorderStroke(3.dp, Color.White),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(148.dp)
                  .rotate(-5f),
              ) {
                Column(
                  modifier = Modifier.fillMaxSize().padding(10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center,
                ) {
                  Service3DIcon(slug = "electricity", modifier = Modifier.size(54.dp))
                  Spacer(modifier = Modifier.height(8.dp))
                  Surface(
                    shape = RoundedCornerShape(50),
                    color = ext.onboardingPaper,
                  ) {
                    Text(
                      text = if (isAr) "وصول خلال ٨ د" else "ETA 8 mins",
                      style = MaterialTheme.typography.labelSmall,
                      color = ext.skyBlue,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
              }

              // Checkered/violet washi tape strip at top
              Box(
                modifier = Modifier
                  .offset(y = (-8).dp)
                  .size(width = 48.dp, height = 16.dp)
                  .rotate(4f)
                  .clip(RoundedCornerShape(4.dp))
                  .background(ext.violetAccent.copy(alpha = 0.45f)),
              )
            }

            // Right quote checklist notes
            Column(
              modifier = Modifier
                .weight(1.05f)
                .padding(top = 12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.LocationOn,
                  contentDescription = null,
                  tint = ext.onboardingCoral,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = if (isAr) "فاتورة واضحة" else "Clear Quote",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = ext.onboardingInk,
                )
              }
              Text(
                text = if (isAr) {
                  "• تسعيرة مفصّلة بـ ٨٥ ر.س\n• اعتمادك قبل التنفيذ\n• خصم ١٠٪ عند التأخير\n• تقييم ومراجعة فورية ♡"
                } else {
                  "• Itemized quote: 85 SAR\n• Approve before work starts\n• 10% SLA credit if late\n• Instant review & rating ♡"
                },
                style = MaterialTheme.typography.bodySmall,
                color = ext.mutedText,
              )
              Surface(
                shape = RoundedCornerShape(50),
                color = ext.successGreenSoft,
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = ext.successGreen,
                    modifier = Modifier.size(13.dp),
                  )
                  Text(
                    text = if (isAr) "دفع مدى / محفظة" else "Mada & Wallet Safe",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.successGreen,
                  )
                }
              }
            }
          }
        }
      }

      // Floating Sun Gold Smiley Sticker at top-right of notebook
      Box(
        modifier = Modifier
          .align(Alignment.TopEnd)
          .offset(x = (-18).dp, y = 24.dp)
          .size(46.dp)
          .clip(CircleShape)
          .background(ext.warningAmberSoft)
          .border(2.dp, ext.warningAmber, CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Filled.SentimentSatisfied,
          contentDescription = null,
          tint = ext.warningAmber,
          modifier = Modifier.size(28.dp),
        )
      }

      // Bottom-left 5-star review mini-card
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = ext.onboardingPaper,
        border = BorderStroke(1.5.dp, ext.warningAmber.copy(alpha = 0.55f)),
        modifier = Modifier
          .align(Alignment.BottomStart)
          .offset(x = 18.dp, y = (-12).dp)
          .rotate(-6f),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
            text = "5.0 ★",
            style = MaterialTheme.typography.labelLarge,
            color = ext.onboardingInk,
          )
        }
      }

      // Bottom-right Verified Postage Stamp Badge
      PostageStampBadge(
        topText = if (isAr) "موثّق" else "VERIFIED",
        bottomText = "100% SLA",
        accentColor = ext.violetAccent,
        modifier = Modifier
          .align(Alignment.BottomEnd)
          .offset(x = (-12).dp, y = (-8).dp)
          .rotate(-7f),
      )
    }

    // Headline + Subtitle (Lower half)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 8.dp, bottom = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(verticalAlignment = Alignment.Top) {
        Text(
          text = buildAnnotatedString {
            append(if (isAr) "تسعيرة شفافة و\n" else "Clear prices &\n")
            withStyle(
              SpanStyle(
                color = ext.violetAccent,
                fontFamily = if (isAr) null else PlayfairEditorialFamily,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.ExtraBold,
              ),
            ) {
              append(if (isAr) "تتبع وموثوقية" else "safe tracking")
            }
          },
          style = MaterialTheme.typography.displaySmall.copy(
            fontSize = 30.sp,
            lineHeight = 36.sp,
          ),
          color = ext.onboardingInk,
          modifier = Modifier.weight(1f),
        )
        PlayfulAccentRays(
          color = ext.onboardingCoral,
          modifier = Modifier
            .padding(top = 12.dp)
            .size(34.dp)
            .rotate(135f),
        )
      }

      Text(
        text = if (isAr) {
          "اعتمد التسعيرة قبل بدء العمل، تواصل مباشرة مع الفني، ادفع بأمان وقيّم تجربتك في النهاية."
        } else {
          "Approve exact itemized quotes before work begins, chat live, pay securely, and rate your experience."
        },
        style = MaterialTheme.typography.bodyLarge,
        color = ext.mutedText,
      )
    }
  }
}

@Composable
private fun ServicePhotoCard(
  rotationDeg: Float,
  accentBg: Color,
  title: String,
  badge: String,
  badgeColor: Color,
  slug: String,
  modifier: Modifier = Modifier,
) {
  val ext = LocalMostajelColors.current
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = ext.onboardingPaper,
    border = BorderStroke(3.dp, Color.White),
    modifier = modifier
      .size(width = 114.dp, height = 142.dp)
      .rotate(rotationDeg)
      .floatingClayShadow(
        shape = RoundedCornerShape(18.dp),
        shadowColor = badgeColor.copy(alpha = 0.25f),
        elevation = 10.dp,
        cornerRadiusDp = 18.dp,
      ),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .background(accentBg.copy(alpha = 0.55f))
        .padding(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = badgeColor,
      ) {
        Text(
          text = badge,
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
      }
      Service3DIcon(slug = slug, modifier = Modifier.size(48.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = ext.onboardingInk,
        textAlign = TextAlign.Center,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun MapStickerBadge(
  label: String,
  bgColor: Color,
  slug: String,
  rotationDeg: Float,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = Color.White,
    border = BorderStroke(2.5.dp, Color.White),
    modifier = modifier
      .rotate(rotationDeg)
      .floatingClayShadow(
        shape = RoundedCornerShape(16.dp),
        shadowColor = bgColor.copy(alpha = 0.35f),
        elevation = 8.dp,
        cornerRadiusDp = 16.dp,
      ),
  ) {
    Column(
      modifier = Modifier.padding(6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Service3DIcon(slug = slug, modifier = Modifier.size(34.dp))
      Surface(
        shape = RoundedCornerShape(50),
        color = bgColor,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
    }
  }
}

@Composable
private fun PostageStampBadge(
  topText: String,
  bottomText: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  val ext = LocalMostajelColors.current
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = ext.onboardingPaper,
    border = BorderStroke(2.dp, accentColor.copy(alpha = 0.45f)),
    modifier = modifier
      .size(width = 76.dp, height = 66.dp)
      .floatingClayShadow(
        shape = RoundedCornerShape(12.dp),
        shadowColor = accentColor.copy(alpha = 0.25f),
        elevation = 8.dp,
        cornerRadiusDp = 12.dp,
      ),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(4.dp)
        .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.VerifiedUser,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = topText,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.ExtraBold,
          color = accentColor,
        )
        Text(
          text = bottomText,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
          color = ext.onboardingInk,
        )
      }
    }
  }
}

@Composable
private fun PlayfulAccentRays(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    drawLine(
      color = color,
      start = Offset(w * 0.15f, h * 0.72f),
      end = Offset(w * 0.36f, h * 0.22f),
      strokeWidth = 5f,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(w * 0.45f, h * 0.85f),
      end = Offset(w * 0.74f, h * 0.44f),
      strokeWidth = 5f,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(w * 0.56f, h * 0.96f),
      end = Offset(w * 0.92f, h * 0.78f),
      strokeWidth = 5f,
      cap = StrokeCap.Round,
    )
  }
}
