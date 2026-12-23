package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

// Harmonious Analogous Cool 3D Clay Palette
private val EmeraldDeep = Color(0xFF084C37)
private val EmeraldBase = Color(0xFF0B6E4F)
private val EmeraldBright = Color(0xFF10B981)

private val CobaltDeep = Color(0xFF1E3A8A)
private val CobaltBase = Color(0xFF1D4ED8)
private val CobaltBright = Color(0xFF93C5FD)

private val TealDeep = Color(0xFF0F766E)
private val TealBase = Color(0xFF0D9488)
private val TealBright = Color(0xFF5EEAD4)

private val SkyDeep = Color(0xFF0369A1)
private val SkyBase = Color(0xFF0284C7)
private val SkyBright = Color(0xFFBAE6FD)

private val SunDeep = Color(0xFF854D0E)
private val SunBase = Color(0xFFCA8A04)
private val SunBright = Color(0xFFFEF08A)

private val VioletDeep = Color(0xFF3730A3)
private val VioletBase = Color(0xFF4F46E5)
private val VioletBright = Color(0xFFC7D2FE)

private val LimeDark = Color(0xFF047857)
private val LimeBase = Color(0xFF059669)
private val LimeGlow = Color(0xFFA7F3D0)

private val NavyDeep = Color(0xFF0F2936)
private val NeutralLight = Color(0xFFFFFFFF)
private val NeutralMid = Color(0xFFE2ECF2)
private val NeutralDark = Color(0xFF536675)

/**
 * 3D sculpted clay icon container with spherical gradient highlight,
 * inner glossy rim, and deep multi-layered shadow.
 */
@Composable
fun Clay3DPod(
  baseColor: Color,
  highlightColor: Color,
  shadowColor: Color = baseColor,
  size: Dp = 54.dp,
  cornerRadius: Dp = 18.dp,
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  val shape = RoundedCornerShape(cornerRadius)
  Box(
    modifier = modifier
      .size(size)
      .floatingClayShadow(
        shape = shape,
        shadowColor = shadowColor,
        elevation = 12.dp,
        cornerRadiusDp = cornerRadius,
      )
      .clip(shape)
      .background(
        Brush.radialGradient(
          colors = listOf(highlightColor, baseColor),
          center = Offset(24f, 20f),
          radius = 150f,
        )
      )
      .border(
        width = 1.5.dp,
        brush = Brush.linearGradient(
          listOf(Color.White.copy(alpha = 0.90f), Color.White.copy(alpha = 0.16f))
        ),
        shape = shape,
      ),
    contentAlignment = Alignment.Center,
    content = content,
  )
}

/**
 * Renders any Material ImageVector with tactile 3D extruded bevel,
 * shadow layer, and top-left specular highlight.
 */
@Composable
fun Clay3DVectorIcon(
  imageVector: ImageVector,
  contentDescription: String?,
  tint: Color,
  depthColor: Color = Color.Black.copy(alpha = 0.24f),
  size: Dp = 24.dp,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
    Icon(
      imageVector = imageVector,
      contentDescription = null,
      tint = depthColor,
      modifier = Modifier
        .size(size)
        .offset(x = 1.6.dp, y = 2.2.dp),
    )
    Icon(
      imageVector = imageVector,
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier.size(size),
    )
    Icon(
      imageVector = imageVector,
      contentDescription = null,
      tint = Color.White,
      modifier = Modifier
        .size(size)
        .offset(x = (-0.6).dp, y = (-0.6).dp)
        .alpha(0.32f),
    )
  }
}

/**
 * Renders any Material ImageVector with a genuine soft, feathered drop shadow
 * using a subtle radial ambient halo and two translucent offset silhouette layers.
 * Safe across all Android API levels and JVM/Robolectric rendering.
 */
@Composable
fun SoftShadowIcon(
  imageVector: ImageVector,
  contentDescription: String?,
  tint: Color,
  modifier: Modifier = Modifier,
  size: Dp = 24.dp,
  shadowColor: Color = Color.Black.copy(alpha = 0.20f),
  shadowOffsetX: Dp = 0.dp,
  shadowOffsetY: Dp = 1.6.dp,
  ambientHalo: Boolean = true,
) {
  val hasShadow = shadowColor.alpha > 0.005f
  Box(
    modifier = modifier
      .size(size)
      .then(
        if (hasShadow && ambientHalo) {
          Modifier.drawBehind {
            val haloAlpha = (shadowColor.alpha * 0.42f).coerceIn(0f, 0.30f)
            val center = Offset(
              x = (this.size.width * 0.5f) + shadowOffsetX.toPx() * 0.5f,
              y = (this.size.height * 0.5f) + shadowOffsetY.toPx() * 0.85f,
            )
            val radius = max(this.size.width, this.size.height) * 0.68f
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(
                  shadowColor.copy(alpha = haloAlpha),
                  shadowColor.copy(alpha = haloAlpha * 0.35f),
                  Color.Transparent,
                ),
                center = center,
                radius = radius,
              ),
              radius = radius,
              center = center,
            )
          }
        } else {
          Modifier
        },
      ),
    contentAlignment = Alignment.Center,
  ) {
    if (hasShadow) {
      // Wide feathered outer shadow silhouette
      Icon(
        imageVector = imageVector,
        contentDescription = null,
        tint = shadowColor.copy(alpha = (shadowColor.alpha * 0.34f).coerceIn(0f, 0.34f)),
        modifier = Modifier
          .size(size)
          .offset(x = shadowOffsetX * 1.15f, y = shadowOffsetY * 1.35f)
          .graphicsLayer {
            scaleX = 1.08f
            scaleY = 1.08f
          },
      )
      // Tighter near shadow silhouette
      Icon(
        imageVector = imageVector,
        contentDescription = null,
        tint = shadowColor.copy(alpha = (shadowColor.alpha * 0.58f).coerceIn(0f, 0.48f)),
        modifier = Modifier
          .size(size)
          .offset(x = shadowOffsetX * 0.65f, y = shadowOffsetY * 0.72f)
          .graphicsLayer {
            scaleX = 1.02f
            scaleY = 1.02f
          },
      )
    }
    // Crisp foreground icon (only layer carrying TalkBack semantics)
    Icon(
      imageVector = imageVector,
      contentDescription = contentDescription,
      tint = tint,
      modifier = Modifier.size(size),
    )
  }
}

@Composable
fun MostajelBrandLogo(
  monochromeWhite: Boolean = false,
  modifier: Modifier = Modifier,
) {
  if (!monochromeWhite) {
    Image(
      painter = painterResource(id = R.drawable.img_mostajel_launcher_3d_1797944062886),
      contentDescription = "Mosta'jel 3D logo",
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
    return
  }
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    // Map Ninja emblem space (bounds x: 26..85, y: 24..82) cleanly to canvas
    fun sx(x: Float): Float = ((x - 25f) / 60f) * w
    fun sy(y: Float): Float = ((y - 24f) / 58f) * h

    val hoodPath = Path().apply {
      moveTo(sx(50.5f), sy(26.0f))
      cubicTo(sx(64.8f), sy(26.0f), sx(73.2f), sy(33.4f), sx(73.2f), sy(45.5f))
      lineTo(sx(72.4f), sy(59.5f))
      cubicTo(sx(71.8f), sy(67.6f), sx(61.2f), sy(77.8f), sx(52.2f), sy(80.4f))
      cubicTo(sx(51.1f), sy(80.7f), sx(49.9f), sy(80.7f), sx(48.8f), sy(80.4f))
      cubicTo(sx(39.8f), sy(77.8f), sx(29.2f), sy(67.6f), sx(28.6f), sy(59.5f))
      lineTo(sx(27.8f), sy(45.5f))
      cubicTo(sx(27.8f), sy(33.4f), sx(36.2f), sy(26.0f), sx(50.5f), sy(26.0f))
      close()
    }

    val hoodRightFacet = Path().apply {
      moveTo(sx(50.5f), sy(26.0f))
      cubicTo(sx(64.8f), sy(26.0f), sx(73.2f), sy(33.4f), sx(73.2f), sy(45.5f))
      lineTo(sx(72.4f), sy(59.5f))
      cubicTo(sx(71.8f), sy(67.6f), sx(61.2f), sy(77.8f), sx(52.2f), sy(80.4f))
      lineTo(sx(50.5f), sy(80.6f))
      close()
    }

    val maskPath = Path().apply {
      moveTo(sx(28.5f), sy(58.0f))
      lineTo(sx(43.8f), sy(58.0f))
      lineTo(sx(50.5f), sy(54.4f))
      lineTo(sx(57.2f), sy(58.0f))
      lineTo(sx(72.5f), sy(58.0f))
      lineTo(sx(72.0f), sy(61.0f))
      cubicTo(sx(71.0f), sy(68.2f), sx(60.8f), sy(77.8f), sx(52.2f), sy(80.4f))
      cubicTo(sx(51.1f), sy(80.7f), sx(49.9f), sy(80.7f), sx(48.8f), sy(80.4f))
      cubicTo(sx(40.2f), sy(77.8f), sx(30.0f), sy(68.2f), sx(29.0f), sy(61.0f))
      close()
    }

    val maskRightFacet = Path().apply {
      moveTo(sx(50.5f), sy(54.4f))
      lineTo(sx(57.2f), sy(58.0f))
      lineTo(sx(72.5f), sy(58.0f))
      lineTo(sx(72.0f), sy(61.0f))
      cubicTo(sx(71.0f), sy(68.2f), sx(60.8f), sy(77.8f), sx(52.2f), sy(80.4f))
      lineTo(sx(50.5f), sy(80.6f))
      close()
    }

    val visorPath = Path().apply {
      moveTo(sx(31.6f), sy(46.6f))
      lineTo(sx(50.5f), sy(45.6f))
      lineTo(sx(69.4f), sy(46.6f))
      lineTo(sx(67.6f), sy(56.8f))
      lineTo(sx(56.8f), sy(56.8f))
      lineTo(sx(50.5f), sy(53.4f))
      lineTo(sx(44.2f), sy(56.8f))
      lineTo(sx(33.4f), sy(56.8f))
      close()
    }

    val bandPath = Path().apply {
      moveTo(sx(27.8f), sy(40.8f))
      cubicTo(sx(35.8f), sy(38.8f), sx(65.2f), sy(38.8f), sx(73.2f), sy(40.8f))
      lineTo(sx(73.2f), sy(46.2f))
      cubicTo(sx(65.2f), sy(44.6f), sx(35.8f), sy(44.6f), sx(27.8f), sy(46.2f))
      close()
    }

    val ribbonTop = Path().apply {
      moveTo(sx(71.5f), sy(40.8f))
      cubicTo(sx(75.8f), sy(38.4f), sx(79.8f), sy(35.6f), sx(83.2f), sy(33.2f))
      cubicTo(sx(81.4f), sy(37.8f), sx(77.8f), sy(41.6f), sx(72.4f), sy(43.8f))
      close()
    }

    val ribbonBot = Path().apply {
      moveTo(sx(72.4f), sy(43.4f))
      cubicTo(sx(76.6f), sy(43.8f), sx(80.2f), sy(44.8f), sx(83.4f), sy(46.6f))
      cubicTo(sx(79.2f), sy(47.8f), sx(75.4f), sy(47.4f), sx(72.0f), sy(45.8f))
      close()
    }

    val eyeLeft = Path().apply {
      moveTo(sx(36.2f), sy(49.0f))
      lineTo(sx(46.6f), sy(52.0f))
      lineTo(sx(44.4f), sy(54.8f))
      lineTo(sx(37.0f), sy(52.8f))
      close()
    }

    val eyeRight = Path().apply {
      moveTo(sx(64.8f), sy(49.0f))
      lineTo(sx(54.4f), sy(52.0f))
      lineTo(sx(56.6f), sy(54.8f))
      lineTo(sx(64.0f), sy(52.8f))
      close()
    }

    if (monochromeWhite) {
      drawPath(hoodPath, color = Color.White)
      drawPath(ribbonTop, color = Color.White.copy(alpha = 0.92f))
      drawPath(ribbonBot, color = Color.White.copy(alpha = 0.80f))
      drawPath(visorPath, color = Color(0xFF064E3B))
      drawPath(eyeLeft, color = Color(0xFFFDE68A))
      drawPath(eyeRight, color = Color(0xFFFDE68A))
    } else {
      drawPath(hoodPath, color = Color(0xFF072622))
      drawPath(hoodRightFacet, color = Color(0xFF0B3630))
      drawPath(maskPath, color = Color(0xFF047857))
      drawPath(maskRightFacet, color = Color(0xFF059669))
      drawPath(visorPath, color = Color(0xFF031412))
      drawPath(bandPath, color = Color(0xFF0D9488))
      drawPath(ribbonTop, color = Color(0xFF14B8A6))
      drawPath(ribbonBot, color = Color(0xFF0F766E))
      drawPath(eyeLeft, color = Color(0xFFF59E0B))
      drawPath(eyeRight, color = Color(0xFFF59E0B))
    }
  }
}

/**
 * Custom Canvas 3D volumetric clay icons with vibrant per-service colors,
 * glossy highlights, and sculpted drop shadows.
 */
@Composable
fun Service3DIcon(
  slug: String,
  modifier: Modifier = Modifier,
) {
  if (slug == "bolt_logo") {
    MostajelBrandLogo(monochromeWhite = true, modifier = modifier)
    return
  }
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    when (slug) {

      "plumbing" -> {
        drawOval(
          color = SkyDeep.copy(alpha = 0.22f),
          topLeft = Offset(w * 0.16f, h * 0.82f),
          size = Size(w * 0.68f, h * 0.12f),
        )
        drawRoundRect(
          color = EmeraldDeep,
          topLeft = Offset(w * 0.12f, h * 0.60f),
          size = Size(w * 0.76f, h * 0.19f),
          cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(EmeraldBright, EmeraldBase, EmeraldDeep)),
          topLeft = Offset(w * 0.12f, h * 0.56f),
          size = Size(w * 0.76f, h * 0.18f),
          cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
        listOf(w * 0.09f, w * 0.77f).forEach { fx ->
          drawRoundRect(
            brush = Brush.verticalGradient(listOf(NeutralLight, NeutralMid, NeutralDark)),
            topLeft = Offset(fx, h * 0.51f),
            size = Size(w * 0.14f, h * 0.28f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
          )
        }
        fun dropPath(dx: Float, dy: Float) = Path().apply {
          moveTo(cx + dx, h * 0.10f + dy)
          cubicTo(w * 0.75f + dx, h * 0.34f + dy, w * 0.70f + dx, h * 0.58f + dy, cx + dx, h * 0.58f + dy)
          cubicTo(w * 0.30f + dx, h * 0.58f + dy, w * 0.25f + dx, h * 0.34f + dy, cx + dx, h * 0.10f + dy)
          close()
        }
        drawPath(dropPath(w * 0.03f, h * 0.04f), color = SkyDeep.copy(alpha = 0.42f))
        drawPath(
          path = dropPath(0f, 0f),
          brush = Brush.radialGradient(
            colors = listOf(SkyBright, SkyBase, SkyDeep),
            center = Offset(w * 0.42f, h * 0.32f),
            radius = w * 0.34f,
          ),
        )
        drawCircle(
          color = NeutralLight.copy(alpha = 0.92f),
          radius = w * 0.055f,
          center = Offset(w * 0.42f, h * 0.37f),
        )
      }

      "electricity" -> {
        drawCircle(
          color = VioletDeep.copy(alpha = 0.24f),
          radius = w * 0.41f,
          center = Offset(cx + w * 0.03f, cy + h * 0.05f),
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(VioletBright, VioletBase, VioletDeep),
            center = Offset(w * 0.35f, h * 0.30f),
            radius = w * 0.55f,
          ),
          radius = w * 0.40f,
          center = Offset(cx, cy),
        )
        fun bolt(dx: Float, dy: Float) = Path().apply {
          moveTo(w * 0.56f + dx, h * 0.18f + dy)
          lineTo(w * 0.32f + dx, h * 0.53f + dy)
          lineTo(w * 0.50f + dx, h * 0.53f + dy)
          lineTo(w * 0.44f + dx, h * 0.82f + dy)
          lineTo(w * 0.68f + dx, h * 0.46f + dy)
          lineTo(w * 0.50f + dx, h * 0.46f + dy)
          close()
        }
        drawPath(bolt(w * 0.03f, h * 0.04f), color = SunDeep.copy(alpha = 0.55f))
        drawPath(
          path = bolt(0f, 0f),
          brush = Brush.verticalGradient(listOf(NeutralLight, SunBright, SunBase)),
        )
      }

      "towing" -> {
        drawOval(
          color = NavyDeep.copy(alpha = 0.22f),
          topLeft = Offset(w * 0.08f, h * 0.74f),
          size = Size(w * 0.84f, h * 0.16f),
        )
        drawRoundRect(
          color = CobaltDeep,
          topLeft = Offset(w * 0.10f, h * 0.53f),
          size = Size(w * 0.52f, h * 0.17f),
          cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
        )
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(CobaltBright, CobaltBase)),
          topLeft = Offset(w * 0.10f, h * 0.48f),
          size = Size(w * 0.52f, h * 0.14f),
          cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
        )
        drawLine(
          color = TealDeep,
          start = Offset(w * 0.50f, h * 0.51f),
          end = Offset(w * 0.22f, h * 0.23f),
          strokeWidth = w * 0.095f,
          cap = StrokeCap.Round,
        )
        drawLine(
          brush = Brush.linearGradient(listOf(TealBright, TealBase)),
          start = Offset(w * 0.49f, h * 0.48f),
          end = Offset(w * 0.22f, h * 0.21f),
          strokeWidth = w * 0.055f,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = NeutralDark,
          start = Offset(w * 0.22f, h * 0.22f),
          end = Offset(w * 0.22f, h * 0.40f),
          strokeWidth = w * 0.04f,
          cap = StrokeCap.Round,
        )
        drawRoundRect(
          color = NavyDeep,
          topLeft = Offset(w * 0.58f, h * 0.34f),
          size = Size(w * 0.32f, h * 0.36f),
          cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
        )
        drawRoundRect(
          brush = Brush.linearGradient(listOf(CobaltBase, CobaltDeep)),
          topLeft = Offset(w * 0.58f, h * 0.30f),
          size = Size(w * 0.30f, h * 0.34f),
          cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
        )
        drawRoundRect(
          brush = Brush.linearGradient(listOf(NeutralLight, SkyBright)),
          topLeft = Offset(w * 0.65f, h * 0.35f),
          size = Size(w * 0.20f, h * 0.14f),
          cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        )
        listOf(w * 0.26f, w * 0.74f).forEach { wx ->
          drawCircle(color = NavyDeep, radius = w * 0.11f, center = Offset(wx, h * 0.72f))
          drawCircle(
            brush = Brush.radialGradient(listOf(NeutralLight, NeutralMid)),
            radius = w * 0.05f,
            center = Offset(wx, h * 0.72f),
          )
        }
      }

      "ac" -> {
        val arms = 6
        for (i in 0 until arms) {
          val angle = (i * 60.0) * Math.PI / 180.0
          val ex = cx + (w * 0.34f * cos(angle)).toFloat()
          val ey = cy + (h * 0.34f * sin(angle)).toFloat()
          drawLine(
            color = SkyDeep.copy(alpha = 0.26f),
            start = Offset(cx + w * 0.03f, cy + h * 0.04f),
            end = Offset(ex + w * 0.03f, ey + h * 0.04f),
            strokeWidth = w * 0.10f,
            cap = StrokeCap.Round,
          )
          drawLine(
            brush = Brush.linearGradient(
              if (i % 2 == 0) listOf(SkyBright, SkyBase) else listOf(EmeraldBright, EmeraldBase)
            ),
            start = Offset(cx, cy),
            end = Offset(ex, ey),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round,
          )
        }
        drawCircle(
          brush = Brush.radialGradient(listOf(NeutralLight, SkyBright, SkyDeep)),
          radius = w * 0.16f,
          center = Offset(cx, cy),
        )
      }

      "carpentry" -> {
        drawLine(
          color = TealDeep.copy(alpha = 0.25f),
          start = Offset(w * 0.24f, h * 0.25f),
          end = Offset(w * 0.80f, h * 0.81f),
          strokeWidth = w * 0.14f,
          cap = StrokeCap.Round,
        )
        drawLine(
          brush = Brush.linearGradient(listOf(LimeGlow, LimeBase, LimeDark)),
          start = Offset(w * 0.22f, h * 0.22f),
          end = Offset(w * 0.78f, h * 0.78f),
          strokeWidth = w * 0.13f,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = EmeraldDeep.copy(alpha = 0.30f),
          start = Offset(w * 0.80f, h * 0.25f),
          end = Offset(w * 0.24f, h * 0.81f),
          strokeWidth = w * 0.12f,
          cap = StrokeCap.Round,
        )
        drawLine(
          brush = Brush.linearGradient(listOf(EmeraldBright, EmeraldBase)),
          start = Offset(w * 0.78f, h * 0.22f),
          end = Offset(w * 0.22f, h * 0.78f),
          strokeWidth = w * 0.11f,
          cap = StrokeCap.Round,
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(NeutralLight, NeutralMid, NeutralDark)),
          radius = w * 0.12f,
          center = Offset(w * 0.22f, h * 0.22f),
        )
      }

      "cleaning" -> {
        drawOval(
          color = SkyDeep.copy(alpha = 0.22f),
          topLeft = Offset(w * 0.18f, h * 0.80f),
          size = Size(w * 0.64f, h * 0.12f),
        )
        val bucket = Path().apply {
          moveTo(w * 0.20f, h * 0.38f)
          lineTo(w * 0.64f, h * 0.38f)
          lineTo(w * 0.56f, h * 0.84f)
          lineTo(w * 0.28f, h * 0.84f)
          close()
        }
        drawPath(
          path = bucket,
          brush = Brush.horizontalGradient(listOf(SkyBright, SkyBase, SkyDeep)),
        )
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(NeutralLight, SkyBright, SkyDeep)),
          topLeft = Offset(w * 0.17f, h * 0.31f),
          size = Size(w * 0.50f, h * 0.10f),
          cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
        )
        drawRoundRect(
          brush = Brush.radialGradient(
            colors = listOf(LimeGlow, LimeBase, LimeDark),
            center = Offset(w * 0.68f, h * 0.52f),
            radius = w * 0.28f,
          ),
          topLeft = Offset(w * 0.62f, h * 0.44f),
          size = Size(w * 0.22f, h * 0.38f),
          cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
        )
        drawLine(
          color = EmeraldDeep,
          start = Offset(w * 0.72f, h * 0.24f),
          end = Offset(w * 0.72f, h * 0.44f),
          strokeWidth = w * 0.07f,
          cap = StrokeCap.Round,
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(NeutralLight, TealBright)),
          radius = w * 0.10f,
          center = Offset(w * 0.44f, h * 0.24f),
        )
      }

      "laundry" -> {
        drawOval(
          color = VioletDeep.copy(alpha = 0.22f),
          topLeft = Offset(w * 0.18f, h * 0.80f),
          size = Size(w * 0.64f, h * 0.12f),
        )
        drawRoundRect(
          brush = Brush.radialGradient(
            colors = listOf(SkyBright, SkyBase, SkyDeep),
            center = Offset(w * 0.42f, h * 0.24f),
            radius = w * 0.35f,
          ),
          topLeft = Offset(w * 0.26f, h * 0.16f),
          size = Size(w * 0.48f, h * 0.26f),
          cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
        )
        val basket = Path().apply {
          moveTo(w * 0.14f, h * 0.38f)
          lineTo(w * 0.86f, h * 0.38f)
          lineTo(w * 0.76f, h * 0.84f)
          lineTo(w * 0.24f, h * 0.84f)
          close()
        }
        drawPath(
          path = basket,
          brush = Brush.verticalGradient(listOf(VioletBright, VioletBase, VioletDeep)),
        )
        listOf(w * 0.35f, w * 0.50f, w * 0.65f).forEach { dotX ->
          drawCircle(
            brush = Brush.radialGradient(listOf(NeutralLight, NeutralMid)),
            radius = w * 0.05f,
            center = Offset(dotX, h * 0.58f),
          )
        }
      }

      "maintenance" -> {
        drawOval(
          color = CobaltDeep.copy(alpha = 0.22f),
          topLeft = Offset(w * 0.16f, h * 0.80f),
          size = Size(w * 0.68f, h * 0.12f),
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(CobaltBright, CobaltBase, CobaltDeep),
            center = Offset(w * 0.38f, h * 0.36f),
            radius = w * 0.45f,
          ),
          radius = w * 0.30f,
          center = Offset(cx, cy),
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(NeutralLight, NeutralMid)),
          radius = w * 0.12f,
          center = Offset(cx, cy),
        )
        drawLine(
          color = EmeraldDeep.copy(alpha = 0.30f),
          start = Offset(w * 0.20f, h * 0.80f),
          end = Offset(w * 0.82f, h * 0.18f),
          strokeWidth = w * 0.14f,
          cap = StrokeCap.Round,
        )
        drawLine(
          brush = Brush.linearGradient(listOf(EmeraldBright, EmeraldBase)),
          start = Offset(w * 0.18f, h * 0.78f),
          end = Offset(w * 0.78f, h * 0.18f),
          strokeWidth = w * 0.11f,
          cap = StrokeCap.Round,
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(NeutralLight, TealBright)),
          radius = w * 0.08f,
          center = Offset(w * 0.78f, h * 0.18f),
        )
      }

      "painting" -> {
        drawOval(
          color = VioletDeep.copy(alpha = 0.22f),
          topLeft = Offset(w * 0.18f, h * 0.82f),
          size = Size(w * 0.64f, h * 0.11f),
        )
        drawRoundRect(
          color = VioletDeep,
          topLeft = Offset(w * 0.18f, h * 0.18f),
          size = Size(w * 0.56f, h * 0.22f),
          cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
        )
        drawRoundRect(
          brush = Brush.horizontalGradient(listOf(VioletBright, VioletBase, SkyBase)),
          topLeft = Offset(w * 0.16f, h * 0.14f),
          size = Size(w * 0.56f, h * 0.22f),
          cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
        )
        drawLine(
          color = NeutralDark,
          start = Offset(w * 0.72f, h * 0.25f),
          end = Offset(w * 0.82f, h * 0.36f),
          strokeWidth = w * 0.06f,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = NeutralDark,
          start = Offset(w * 0.82f, h * 0.36f),
          end = Offset(w * 0.48f, h * 0.54f),
          strokeWidth = w * 0.06f,
          cap = StrokeCap.Round,
        )
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(TealBright, TealBase, TealDeep)),
          topLeft = Offset(w * 0.42f, h * 0.52f),
          size = Size(w * 0.12f, h * 0.32f),
          cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        )
      }

      "appliances" -> {
        drawOval(
          color = SkyDeep.copy(alpha = 0.22f),
          topLeft = Offset(w * 0.18f, h * 0.82f),
          size = Size(w * 0.64f, h * 0.12f),
        )
        drawRoundRect(
          color = SkyDeep,
          topLeft = Offset(w * 0.20f, h * 0.14f),
          size = Size(w * 0.62f, h * 0.72f),
          cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
        )
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(NeutralLight, NeutralMid, SkyBright)),
          topLeft = Offset(w * 0.18f, h * 0.11f),
          size = Size(w * 0.60f, h * 0.70f),
          cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(SkyBright, CobaltBase, CobaltDeep)),
          radius = w * 0.18f,
          center = Offset(w * 0.48f, h * 0.54f),
        )
        drawCircle(
          color = NeutralLight.copy(alpha = 0.85f),
          radius = w * 0.06f,
          center = Offset(w * 0.43f, h * 0.49f),
        )
        listOf(w * 0.30f, w * 0.42f).forEach { dx ->
          drawCircle(color = EmeraldBase, radius = w * 0.04f, center = Offset(dx, h * 0.23f))
        }
      }

      "solar_heater" -> {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(NeutralLight, SunBright, SunBase),
            center = Offset(w * 0.32f, h * 0.28f),
            radius = w * 0.36f,
          ),
          radius = w * 0.22f,
          center = Offset(w * 0.36f, h * 0.32f),
        )
        drawRoundRect(
          color = TealDeep,
          topLeft = Offset(w * 0.24f, h * 0.48f),
          size = Size(w * 0.56f, h * 0.34f),
          cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
        )
        drawRoundRect(
          brush = Brush.linearGradient(listOf(SkyBright, TealBase, EmeraldDeep)),
          topLeft = Offset(w * 0.22f, h * 0.44f),
          size = Size(w * 0.56f, h * 0.34f),
          cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
        )
        listOf(w * 0.36f, w * 0.50f, w * 0.64f).forEach { lx ->
          drawLine(
            color = NeutralLight.copy(alpha = 0.85f),
            start = Offset(lx, h * 0.48f),
            end = Offset(lx - w * 0.04f, h * 0.74f),
            strokeWidth = w * 0.045f,
            cap = StrokeCap.Round,
          )
        }
      }

      "pest_control" -> {
        fun shieldPath(dx: Float, dy: Float) = Path().apply {
          moveTo(cx + dx, h * 0.12f + dy)
          lineTo(w * 0.82f + dx, h * 0.26f + dy)
          cubicTo(w * 0.82f + dx, h * 0.58f + dy, w * 0.64f + dx, h * 0.80f + dy, cx + dx, h * 0.88f + dy)
          cubicTo(w * 0.36f + dx, h * 0.80f + dy, w * 0.18f + dx, h * 0.58f + dy, w * 0.18f + dx, h * 0.26f + dy)
          close()
        }
        drawPath(shieldPath(w * 0.03f, h * 0.04f), color = EmeraldDeep.copy(alpha = 0.28f))
        drawPath(
          path = shieldPath(0f, 0f),
          brush = Brush.radialGradient(
            colors = listOf(LimeGlow, LimeBase, EmeraldDeep),
            center = Offset(w * 0.40f, h * 0.32f),
            radius = w * 0.58f,
          ),
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(NeutralLight, TealBright)),
          radius = w * 0.11f,
          center = Offset(cx, h * 0.48f),
        )
        listOf(Offset(w * 0.36f, h * 0.34f), Offset(w * 0.64f, h * 0.34f), Offset(cx, h * 0.68f)).forEach { pt ->
          drawCircle(color = NeutralLight.copy(alpha = 0.85f), radius = w * 0.04f, center = pt)
        }
      }

      "sanitization" -> {
        drawOval(
          color = TealDeep.copy(alpha = 0.22f),
          topLeft = Offset(w * 0.20f, h * 0.82f),
          size = Size(w * 0.60f, h * 0.11f),
        )
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(TealBright, TealBase, TealDeep)),
          topLeft = Offset(w * 0.28f, h * 0.36f),
          size = Size(w * 0.42f, h * 0.46f),
          cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
        )
        drawRoundRect(
          brush = Brush.horizontalGradient(listOf(NeutralLight, SkyBright)),
          topLeft = Offset(w * 0.36f, h * 0.16f),
          size = Size(w * 0.28f, h * 0.18f),
          cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
        )
        // White medical/clean cross
        drawRoundRect(
          color = NeutralLight,
          topLeft = Offset(w * 0.45f, h * 0.48f),
          size = Size(w * 0.08f, h * 0.24f),
          cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        )
        drawRoundRect(
          color = NeutralLight,
          topLeft = Offset(w * 0.37f, h * 0.56f),
          size = Size(w * 0.24f, h * 0.08f),
          cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        )
        listOf(Offset(w * 0.76f, h * 0.22f), Offset(w * 0.84f, h * 0.34f)).forEach { p ->
          drawCircle(color = SkyBright, radius = w * 0.045f, center = p)
        }
      }

      "roadside" -> {
        drawOval(
          color = CobaltDeep.copy(alpha = 0.22f),
          topLeft = Offset(w * 0.14f, h * 0.78f),
          size = Size(w * 0.72f, h * 0.14f),
        )
        drawRoundRect(
          color = CobaltDeep,
          topLeft = Offset(w * 0.16f, h * 0.30f),
          size = Size(w * 0.68f, h * 0.48f),
          cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
        )
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(CobaltBright, CobaltBase, CobaltDeep)),
          topLeft = Offset(w * 0.16f, h * 0.26f),
          size = Size(w * 0.68f, h * 0.46f),
          cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
        )
        listOf(w * 0.28f, w * 0.60f).forEach { tx ->
          drawRoundRect(
            brush = Brush.verticalGradient(listOf(NeutralLight, SunBright)),
            topLeft = Offset(tx, h * 0.17f),
            size = Size(w * 0.12f, h * 0.10f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
          )
        }
        val spark = Path().apply {
          moveTo(w * 0.54f, h * 0.34f)
          lineTo(w * 0.40f, h * 0.50f)
          lineTo(w * 0.50f, h * 0.50f)
          lineTo(w * 0.46f, h * 0.65f)
          lineTo(w * 0.62f, h * 0.46f)
          lineTo(w * 0.51f, h * 0.46f)
          close()
        }
        drawPath(spark, brush = Brush.verticalGradient(listOf(NeutralLight, SunBright)))
      }

      "car_wash" -> {
        drawOval(
          color = SkyDeep.copy(alpha = 0.22f),
          topLeft = Offset(w * 0.12f, h * 0.78f),
          size = Size(w * 0.76f, h * 0.14f),
        )
        drawRoundRect(
          color = SkyDeep,
          topLeft = Offset(w * 0.12f, h * 0.48f),
          size = Size(w * 0.76f, h * 0.26f),
          cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
        )
        drawRoundRect(
          brush = Brush.horizontalGradient(listOf(SkyBright, SkyBase, CobaltBase)),
          topLeft = Offset(w * 0.12f, h * 0.44f),
          size = Size(w * 0.76f, h * 0.26f),
          cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
        )
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(NeutralLight, SkyBright)),
          topLeft = Offset(w * 0.24f, h * 0.30f),
          size = Size(w * 0.48f, h * 0.20f),
          cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
        )
        listOf(w * 0.28f, w * 0.72f).forEach { wx ->
          drawCircle(color = NavyDeep, radius = w * 0.10f, center = Offset(wx, h * 0.72f))
          drawCircle(color = NeutralLight, radius = w * 0.045f, center = Offset(wx, h * 0.72f))
        }
        listOf(Offset(w * 0.20f, h * 0.20f), Offset(w * 0.46f, h * 0.14f), Offset(w * 0.76f, h * 0.22f)).forEach { bubble ->
          drawCircle(
            brush = Brush.radialGradient(listOf(NeutralLight, TealBright)),
            radius = w * 0.07f,
            center = bubble,
          )
        }
      }

      "locksmith" -> {
        drawOval(
          color = SunDeep.copy(alpha = 0.20f),
          topLeft = Offset(w * 0.20f, h * 0.82f),
          size = Size(w * 0.60f, h * 0.12f),
        )
        drawArc(
          brush = Brush.verticalGradient(listOf(NeutralLight, NeutralMid, NeutralDark)),
          startAngle = 180f,
          sweepAngle = 180f,
          useCenter = false,
          topLeft = Offset(w * 0.30f, h * 0.14f),
          size = Size(w * 0.40f, h * 0.40f),
          style = Stroke(width = w * 0.10f, cap = StrokeCap.Round),
        )
        drawRoundRect(
          color = SunDeep,
          topLeft = Offset(w * 0.20f, h * 0.42f),
          size = Size(w * 0.60f, h * 0.42f),
          cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
        )
        drawRoundRect(
          brush = Brush.radialGradient(
            colors = listOf(SunBright, SunBase, EmeraldDeep),
            center = Offset(w * 0.40f, h * 0.50f),
            radius = w * 0.44f,
          ),
          topLeft = Offset(w * 0.20f, h * 0.39f),
          size = Size(w * 0.60f, h * 0.40f),
          cornerRadius = CornerRadius(w * 0.11f, w * 0.11f),
        )
        drawCircle(color = NavyDeep, radius = w * 0.07f, center = Offset(cx, h * 0.56f))
        drawLine(
          color = NavyDeep,
          start = Offset(cx, h * 0.56f),
          end = Offset(cx, h * 0.70f),
          strokeWidth = w * 0.06f,
          cap = StrokeCap.Round,
        )
      }

      "cctv_smart" -> {
        drawOval(
          color = VioletDeep.copy(alpha = 0.22f),
          topLeft = Offset(w * 0.18f, h * 0.80f),
          size = Size(w * 0.64f, h * 0.12f),
        )
        drawCircle(
          color = VioletDeep,
          radius = w * 0.33f,
          center = Offset(cx + w * 0.02f, cy + h * 0.04f),
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(NeutralLight, NeutralMid, VioletBright),
            center = Offset(w * 0.36f, h * 0.30f),
            radius = w * 0.46f,
          ),
          radius = w * 0.32f,
          center = Offset(cx, cy),
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(SkyBright, CobaltBase, NavyDeep)),
          radius = w * 0.16f,
          center = Offset(cx, cy),
        )
        drawCircle(
          color = NeutralLight.copy(alpha = 0.90f),
          radius = w * 0.05f,
          center = Offset(w * 0.45f, h * 0.45f),
        )
        drawCircle(
          color = EmeraldBright,
          radius = w * 0.045f,
          center = Offset(w * 0.66f, h * 0.34f),
        )
      }

      "moving" -> {
        drawOval(
          color = SunDeep.copy(alpha = 0.20f),
          topLeft = Offset(w * 0.14f, h * 0.80f),
          size = Size(w * 0.72f, h * 0.12f),
        )
        drawRoundRect(
          color = SunDeep,
          topLeft = Offset(w * 0.16f, h * 0.28f),
          size = Size(w * 0.68f, h * 0.54f),
          cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
        )
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(SunBright, SunBase, Color(0xFFB45309))),
          topLeft = Offset(w * 0.16f, h * 0.24f),
          size = Size(w * 0.68f, h * 0.52f),
          cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
        )
        drawRoundRect(
          brush = Brush.verticalGradient(listOf(NeutralLight, TealBright)),
          topLeft = Offset(w * 0.43f, h * 0.24f),
          size = Size(w * 0.14f, h * 0.28f),
          cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
        )
        drawLine(
          color = EmeraldDeep,
          start = Offset(w * 0.16f, h * 0.38f),
          end = Offset(w * 0.84f, h * 0.38f),
          strokeWidth = w * 0.035f,
        )
      }

      "gardening" -> {
        drawOval(
          color = EmeraldDeep.copy(alpha = 0.22f),
          topLeft = Offset(w * 0.20f, h * 0.82f),
          size = Size(w * 0.60f, h * 0.11f),
        )
        drawRoundRect(
          color = SunDeep,
          topLeft = Offset(w * 0.44f, h * 0.54f),
          size = Size(w * 0.12f, h * 0.30f),
          cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(LimeGlow, LimeBase, EmeraldDeep)),
          radius = w * 0.24f,
          center = Offset(w * 0.38f, h * 0.44f),
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(LimeGlow, EmeraldBright, EmeraldDeep)),
          radius = w * 0.24f,
          center = Offset(w * 0.62f, h * 0.44f),
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(NeutralLight, LimeGlow, EmeraldBase)),
          radius = w * 0.24f,
          center = Offset(cx, h * 0.28f),
        )
      }

      else -> {
        val positions = listOf(
          Offset(w * 0.33f, h * 0.33f) to Pair(EmeraldBright, EmeraldDeep),
          Offset(w * 0.67f, h * 0.33f) to Pair(CobaltBright, CobaltBase),
          Offset(w * 0.33f, h * 0.67f) to Pair(SkyBright, SkyBase),
          Offset(w * 0.67f, h * 0.67f) to Pair(VioletBright, VioletBase),
        )
        positions.forEach { (center, shades) ->
          drawCircle(
            color = shades.second.copy(alpha = 0.28f),
            radius = w * 0.15f,
            center = Offset(center.x + w * 0.02f, center.y + h * 0.03f),
          )
          drawCircle(
            brush = Brush.radialGradient(
              colors = listOf(NeutralLight, shades.first, shades.second),
              center = Offset(center.x - w * 0.05f, center.y - w * 0.05f),
              radius = w * 0.20f,
            ),
            radius = w * 0.15f,
            center = center,
          )
        }
      }
    }
  }
}
