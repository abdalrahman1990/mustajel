package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class MostajelExtendedColors(
  val brandNavy: Color,
  val brandGradientEnd: Color,
  val actionOrange: Color,
  val actionGradientEnd: Color,
  val actionOrangeSoft: Color,
  val successGreen: Color,
  val successGreenSoft: Color,
  val warningAmber: Color,
  val warningAmberSoft: Color,
  val errorSoft: Color,
  val cardSurface: Color,
  val cardSurfaceBottom: Color,
  val cardBorder: Color,
  val clayHighlight: Color,
  val clayShadow: Color,
  val mutedText: Color,
  val limeAccent: Color,
  val limeSoft: Color,
  val skyBlue: Color,
  val skySoft: Color,
  val violetAccent: Color,
  val violetSoft: Color,
  val onboardingCream: Color,
  val onboardingPaper: Color,
  val onboardingEnvelope: Color,
  val onboardingCoral: Color,
  val onboardingInk: Color,
)

private val LightExtendedColors = MostajelExtendedColors(
  brandNavy = DeepSlateNavy,
  brandGradientEnd = EmeraldPrimary,
  actionOrange = TealAction,
  actionGradientEnd = TealActionLight,
  actionOrangeSoft = TealActionSoft,
  successGreen = EmeraldPrimary,
  successGreenSoft = EmeraldSoft,
  warningAmber = SunGold,
  warningAmberSoft = SunGoldSoft,
  errorSoft = RoseErrorSoft,
  cardSurface = ClaySurfaceLight,
  cardSurfaceBottom = ClaySurfaceBottomLight,
  cardBorder = ClayBorderLight,
  clayHighlight = ClayHighlightLight,
  clayShadow = ClayShadowLight,
  mutedText = TextSecondaryLight,
  limeAccent = LimeLeafAccent,
  limeSoft = LimeLeafSoft,
  skyBlue = SkyCyan,
  skySoft = SkyCyanSoft,
  violetAccent = RoyalViolet,
  violetSoft = RoyalVioletSoft,
  onboardingCream = OnboardingCreamLight,
  onboardingPaper = OnboardingPaperLight,
  onboardingEnvelope = OnboardingEnvelopeLight,
  onboardingCoral = OnboardingCoralLight,
  onboardingInk = OnboardingInkLight,
)

private val DarkExtendedColors = MostajelExtendedColors(
  brandNavy = Color(0xFF0E262E),
  brandGradientEnd = Color(0xFF0B5C43),
  actionOrange = Color(0xFF14B8A6),
  actionGradientEnd = Color(0xFF2DD4BF),
  actionOrangeSoft = Color(0xFF0E2D30),
  successGreen = Color(0xFF10B981),
  successGreenSoft = Color(0xFF0B2B21),
  warningAmber = Color(0xFFEAB308),
  warningAmberSoft = Color(0xFF2B250C),
  errorSoft = Color(0xFF351317),
  cardSurface = ClayCardDark,
  cardSurfaceBottom = ClayCardBottomDark,
  cardBorder = ClayBorderDark,
  clayHighlight = ClayHighlightDark,
  clayShadow = ClayShadowDark,
  mutedText = TextSecondaryDark,
  limeAccent = Color(0xFF34D399),
  limeSoft = Color(0xFF0D2D24),
  skyBlue = Color(0xFF38BDF8),
  skySoft = Color(0xFF0C2636),
  violetAccent = Color(0xFF818CF8),
  violetSoft = Color(0xFF1C2042),
  onboardingCream = OnboardingCreamDark,
  onboardingPaper = OnboardingPaperDark,
  onboardingEnvelope = OnboardingEnvelopeDark,
  onboardingCoral = OnboardingCoralDark,
  onboardingInk = OnboardingInkDark,
)

val LocalMostajelColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = Color.White,
  primaryContainer = EmeraldSoft,
  onPrimaryContainer = EmeraldPrimary,
  secondary = TealAction,
  onSecondary = Color.White,
  secondaryContainer = TealActionSoft,
  onSecondaryContainer = TealActionDark,
  tertiary = SkyCyan,
  onTertiary = Color.White,
  tertiaryContainer = SkyCyanSoft,
  onTertiaryContainer = SkyCyan,
  background = ClayBackgroundLight,
  onBackground = TextPrimaryLight,
  surface = ClaySurfaceLight,
  onSurface = TextPrimaryLight,
  surfaceVariant = ClaySurfaceBottomLight,
  onSurfaceVariant = TextSecondaryLight,
  outline = ClayBorderLight,
  error = RoseError,
  onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
  primary = Color(0xFF10B981),
  onPrimary = ClayBackgroundDark,
  primaryContainer = EmeraldContainer,
  onPrimaryContainer = TextPrimaryDark,
  secondary = Color(0xFF14B8A6),
  onSecondary = ClayBackgroundDark,
  secondaryContainer = Color(0xFF0E2D30),
  onSecondaryContainer = Color(0xFF99F6E4),
  tertiary = Color(0xFF38BDF8),
  onTertiary = ClayBackgroundDark,
  tertiaryContainer = Color(0xFF0C2636),
  onTertiaryContainer = Color(0xFFBAE6FD),
  background = ClayBackgroundDark,
  onBackground = TextPrimaryDark,
  surface = ClaySurfaceDark,
  onSurface = TextPrimaryDark,
  surfaceVariant = ClayCardDark,
  onSurfaceVariant = TextSecondaryDark,
  outline = ClayBorderDark,
  error = Color(0xFFF87171),
  onError = ClayBackgroundDark,
)

val MostajelShapes = Shapes(
  small = RoundedCornerShape(14.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun MostajelTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  isAr: Boolean = true,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors

  CompositionLocalProvider(LocalMostajelColors provides extended) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = mostajelTypography(isAr = isAr),
      shapes = MostajelShapes,
      content = content,
    )
  }
}
