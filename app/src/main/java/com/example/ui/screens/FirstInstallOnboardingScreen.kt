package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SoftShadowIcon
import com.example.ui.i18n.AppLang
import com.example.ui.theme.PlayfairEditorialFamily
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun FirstInstallOnboardingScreen(
  lang: AppLang,
  onToggleLang: () -> Unit,
  onComplete: () -> Unit,
) {
  val isAr = lang == AppLang.AR
  val pageCount = onboardingSlides.size
  val pagerState = rememberPagerState(pageCount = { pageCount })
  val coroutineScope = rememberCoroutineScope()

  // Subtle ambient Ken Burns zoom for the active cinematic hero photo
  val ambientTransition = rememberInfiniteTransition(label = "onboarding_ken_burns")
  val kenBurnsScale by ambientTransition.animateFloat(
    initialValue = 1.03f,
    targetValue = 1.08f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 12_000, easing = EaseInOutSine),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "onboarding_ken_burns_scale",
  )

  val smoothProgress = ((pagerState.currentPage + pagerState.currentPageOffsetFraction) + 1f) / pageCount.toFloat()
  val ringProgress by animateFloatAsState(
    targetValue = smoothProgress.coerceIn(1f / pageCount, 1f),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "onboarding_ring_progress",
  )

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(OnboardingObsidian)
      .testTag("onboarding_splash_root"),
  ) {
    // 1. Full-bleed parallax hero photography layer
    Box(modifier = Modifier.fillMaxSize()) {
      onboardingSlides.forEachIndexed { index, slide ->
        val pageOffset = (pagerState.currentPage - index) + pagerState.currentPageOffsetFraction
        val absOffset = abs(pageOffset).coerceIn(0f, 1f)
        val alpha = (1f - absOffset * 1.15f).coerceIn(0f, 1f)

        if (alpha > 0.01f) {
          Image(
            painter = painterResource(id = slide.heroImageRes),
            contentDescription = if (isAr) slide.contentDescriptionAr else slide.contentDescriptionEn,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxSize()
              .graphicsLayer {
                this.alpha = alpha
                val parallax = -pageOffset * size.width * 0.14f
                translationX = parallax
                val zoom = kenBurnsScale + (absOffset * 0.04f)
                scaleX = zoom
                scaleY = zoom
              },
          )
        }
      }

      // 2. Multi-stop architectural gradient scrim for effortless text contrast
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              0.0f to OnboardingObsidian.copy(alpha = 0.68f),
              0.22f to OnboardingObsidian.copy(alpha = 0.16f),
              0.46f to OnboardingObsidian.copy(alpha = 0.24f),
              0.68f to OnboardingObsidian.copy(alpha = 0.86f),
              1.0f to OnboardingObsidian.copy(alpha = 0.98f),
            ),
          ),
      )

      // Subtle emerald glow bloom along bottom-start corner
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.radialGradient(
              colorStops = arrayOf(
                0.0f to Color(0xFF0A5C43).copy(alpha = 0.28f),
                0.65f to Color.Transparent,
              ),
              radius = 900f,
            ),
          ),
      )
    }

    // 3. Foreground edge-to-edge layout constrained cleanly on wide screens
    Box(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 560.dp)
          .padding(horizontal = 20.dp, vertical = 10.dp),
      ) {
        // Top story-style segmented progress bar
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          repeat(pageCount) { index ->
            val segFill = when {
              index < pagerState.currentPage -> 1f
              index == pagerState.currentPage -> (1f - pagerState.currentPageOffsetFraction.coerceAtLeast(0f)).coerceIn(0.15f, 1f)
              else -> 0f
            }
            Box(
              modifier = Modifier
                .weight(1f)
                .height(3.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.24f)),
            ) {
              Box(
                modifier = Modifier
                  .fillMaxHeight()
                  .fillMaxWidth(fraction = if (index <= pagerState.currentPage) segFill else 0f)
                  .clip(CircleShape)
                  .background(OnboardingGold),
              )
            }
          }
        }

        // Top Bar: Brand Seal + Language Switcher + Skip
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(11.dp),
              color = Color(0xFF091C16),
              border = BorderStroke(1.dp, OnboardingGold.copy(alpha = 0.55f)),
              shadowElevation = 4.dp,
              modifier = Modifier.size(38.dp),
            ) {
              Image(
                painter = painterResource(id = com.example.R.drawable.img_mostajel_launcher_3d_1797944062886),
                contentDescription = if (isAr) "شعار مستعجل" else "Mosta'jel logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .fillMaxSize()
                  .clip(RoundedCornerShape(10.dp)),
              )
            }
            Text(
              text = if (isAr) "مستعجل" else "Mosta'jel",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              onClick = onToggleLang,
              shape = RoundedCornerShape(50),
              color = OnboardingGlassBg,
              border = BorderStroke(1.dp, OnboardingGlassStroke),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("btn_onboarding_lang"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                SoftShadowIcon(
                  imageVector = Icons.Filled.Public,
                  contentDescription = if (isAr) "تغيير اللغة" else "Switch language",
                  tint = OnboardingGold,
                  shadowColor = Color.Black.copy(alpha = 0.34f),
                  shadowOffsetY = 1.4.dp,
                  size = 16.dp,
                )
                Text(
                  text = if (isAr) "EN" else "عربي",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                )
              }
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
                color = Color.White.copy(alpha = 0.88f),
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }

        // Interactive 3-Page Pager with floating glass cards & editorial headlines
        HorizontalPager(
          state = pagerState,
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .testTag("onboarding_pager"),
        ) { page ->
          val slide = onboardingSlides[page]
          val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction

          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(bottom = 14.dp)
              .testTag("onboarding_page_$page"),
            verticalArrangement = Arrangement.Bottom,
          ) {
            // Showcase floating glass widget per page with smooth horizontal parallax
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                  translationX = pageOffset * 48f
                  alpha = (1f - abs(pageOffset) * 1.25f).coerceIn(0f, 1f)
                }
                .padding(bottom = 20.dp),
            ) {
              when (page) {
                0 -> OnboardingHeroServiceDeck(isAr = isAr)
                1 -> OnboardingLiveRadarCard(isAr = isAr)
                else -> OnboardingEscrowTrustCard(isAr = isAr)
              }
            }

            // Editorial eyebrow + display headline + subtitle
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                  translationX = pageOffset * 26f
                  alpha = (1f - abs(pageOffset) * 1.2f).coerceIn(0f, 1f)
                },
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = if (isAr) slide.stepCodeAr else slide.stepCodeEn,
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
                color = slide.accentColor,
                fontWeight = FontWeight.Bold,
              )

              Text(
                text = buildAnnotatedString {
                  append(if (isAr) slide.titlePrefixAr else slide.titlePrefixEn)
                  withStyle(
                    SpanStyle(
                      color = slide.accentColor,
                      fontFamily = if (isAr) null else PlayfairEditorialFamily,
                      fontStyle = FontStyle.Italic,
                      fontWeight = FontWeight.ExtraBold,
                    ),
                  ) {
                    append(if (isAr) slide.titleAccentAr else slide.titleAccentEn)
                  }
                },
                style = MaterialTheme.typography.displaySmall.copy(
                  fontSize = 31.sp,
                  lineHeight = 38.sp,
                ),
                color = Color.White,
              )

              Text(
                text = if (isAr) slide.subtitleAr else slide.subtitleEn,
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                color = OnboardingSoftText,
              )
            }
          }
        }

        // Bottom Controls Bar: Expanding Capsules + Progress-Ring Next / Get Started CTA
        val isLastPage = pagerState.currentPage == pageCount - 1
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
            repeat(pageCount) { index ->
              val selected = pagerState.currentPage == index
              val dotWidth by animateDpAsState(
                targetValue = if (selected) 28.dp else 8.dp,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "onboarding_dot_width",
              )
              Box(
                modifier = Modifier
                  .height(7.dp)
                  .width(dotWidth)
                  .clip(CircleShape)
                  .background(
                    if (selected) OnboardingGold else Color.White.copy(alpha = 0.28f),
                  ),
              )
            }
          }

          Box(contentAlignment = Alignment.Center) {
            if (!isLastPage) {
              OnboardingProgressRing(
                progress = ringProgress,
                modifier = Modifier.size(66.dp),
              )
            }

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
                containerColor = if (isLastPage) OnboardingGold else Color(0xFF0A5C43),
                contentColor = if (isLastPage) OnboardingObsidian else Color.White,
              ),
              contentPadding = if (isLastPage) {
                PaddingValues(horizontal = 24.dp, vertical = 14.dp)
              } else {
                PaddingValues(0.dp)
              },
              elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
              modifier = Modifier
                .heightIn(min = 52.dp)
                .then(if (isLastPage) Modifier else Modifier.size(52.dp))
                .testTag("btn_onboarding_next"),
            ) {
              AnimatedContent(
                targetState = isLastPage,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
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
                      fontWeight = FontWeight.ExtraBold,
                    )
                    SoftShadowIcon(
                      imageVector = Icons.Filled.Check,
                      contentDescription = if (isAr) "ابدأ استخدام مستعجل" else "Get started",
                      tint = OnboardingObsidian,
                      shadowColor = Color.Black.copy(alpha = 0.24f),
                      shadowOffsetY = 1.3.dp,
                      size = 18.dp,
                    )
                  }
                } else {
                  SoftShadowIcon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = if (isAr) "التالي" else "Next page",
                    tint = Color.White,
                    shadowColor = Color.Black.copy(alpha = 0.34f),
                    shadowOffsetY = 1.6.dp,
                    size = 22.dp,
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
