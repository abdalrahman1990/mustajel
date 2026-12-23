package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.model.MapScopeMode

internal data class GoogleMapPalette(
  val land: Color,
  val surroundingLand: Color,
  val blockFill: Color,
  val blockBorder: Color,
  val parkFill: Color,
  val parkTree: Color,
  val water: Color,
  val waterCoast: Color,
  val minorRoadCasing: Color,
  val minorRoadFill: Color,
  val arterialCasing: Color,
  val arterialFill: Color,
  val highwayCasing: Color,
  val highwayFill: Color,
  val labelText: Color,
  val labelHalo: Color,
  val controlBg: Color,
  val controlInk: Color,
  val borderStroke: Color,
)

internal fun googleMapPalette(isDarkMode: Boolean): GoogleMapPalette = if (isDarkMode) {
  GoogleMapPalette(
    land = Color(0xFF212D38),
    surroundingLand = Color(0xFF1A242E),
    blockFill = Color(0xFF283746),
    blockBorder = Color(0xFF1E2934),
    parkFill = Color(0xFF1E3B2F),
    parkTree = Color(0xFF274E3E),
    water = Color(0xFF16273B),
    waterCoast = Color(0xFF233E5C),
    minorRoadCasing = Color(0xFF18222C),
    minorRoadFill = Color(0xFF334354),
    arterialCasing = Color(0xFF1B2632),
    arterialFill = Color(0xFF3E4F61),
    highwayCasing = Color(0xFF4D422E),
    highwayFill = Color(0xFF7D6B4A),
    labelText = Color(0xFFDCE4EE),
    labelHalo = Color(0xFF1A2530),
    controlBg = Color(0xFF26323E),
    controlInk = Color(0xFFE8EAED),
    borderStroke = Color(0xFF445464),
  )
} else {
  GoogleMapPalette(
    land = Color(0xFFF2EFE9),
    surroundingLand = Color(0xFFEAE7DF),
    blockFill = Color(0xFFE6E2D8),
    blockBorder = Color(0xFFDAD5C8),
    parkFill = Color(0xFFCBE8C6),
    parkTree = Color(0xFFB3DBA8),
    water = Color(0xFFAADAFF),
    waterCoast = Color(0xFF8CC5F2),
    minorRoadCasing = Color(0xFFDADCE0),
    minorRoadFill = Color(0xFFFFFFFF),
    arterialCasing = Color(0xFFE0D7C6),
    arterialFill = Color(0xFFFFF8DC),
    highwayCasing = Color(0xFFE2A829),
    highwayFill = Color(0xFFFCD96B),
    labelText = Color(0xFF3C4043),
    labelHalo = Color(0xFFFFFFFF),
    controlBg = Color(0xFFFFFFFF),
    controlInk = Color(0xFF3C4043),
    borderStroke = Color(0xFFBDC1C6),
  )
}

internal fun DrawScope.drawGoogleLocalCityMap(isDarkMode: Boolean, radiusKm: Int) {
  val p = googleMapPalette(isDarkMode)
  drawRect(color = p.land)

  // Scale street density gently with zoom level
  val zoomScale = when {
    radiusKm <= 3 -> 1.15f
    radiusKm <= 6 -> 1.0f
    radiusKm <= 10 -> 0.88f
    else -> 0.78f
  }

  // Green parks (Google Maps style rounded meadows + subtle tree foliage dots)
  drawRoundRect(
    color = p.parkFill,
    topLeft = Offset(size.width * 0.05f, size.height * 0.14f),
    size = Size(size.width * 0.20f, size.height * 0.24f),
    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
  )
  drawRoundRect(
    color = p.parkFill,
    topLeft = Offset(size.width * 0.72f, size.height * 0.62f),
    size = Size(size.width * 0.22f, size.height * 0.26f),
    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
  )
  listOf(
    Offset(size.width * 0.11f, size.height * 0.22f),
    Offset(size.width * 0.18f, size.height * 0.28f),
    Offset(size.width * 0.80f, size.height * 0.72f),
    Offset(size.width * 0.87f, size.height * 0.77f),
  ).forEach { treeCenter ->
    drawCircle(color = p.parkTree, radius = 9.dp.toPx(), center = treeCenter)
  }

  // Subtle urban water feature / wadi channel on the west edge
  val wadiPath = Path().apply {
    moveTo(0f, size.height * 0.72f)
    quadraticTo(size.width * 0.12f, size.height * 0.80f, size.width * 0.19f, size.height)
    lineTo(0f, size.height)
    close()
  }
  drawPath(path = wadiPath, color = p.water)
  drawPath(
    path = wadiPath,
    color = p.waterCoast,
    style = Stroke(width = 1.6.dp.toPx()),
  )

  // Realistic urban building footprints (blocks)
  val blocks = listOf(
    Triple(0.30f, 0.12f, Size(0.11f, 0.11f)),
    Triple(0.45f, 0.10f, Size(0.13f, 0.09f)),
    Triple(0.65f, 0.14f, Size(0.15f, 0.12f)),
    Triple(0.28f, 0.34f, Size(0.10f, 0.12f)),
    Triple(0.60f, 0.35f, Size(0.14f, 0.10f)),
    Triple(0.80f, 0.30f, Size(0.13f, 0.14f)),
    Triple(0.24f, 0.62f, Size(0.13f, 0.12f)),
    Triple(0.46f, 0.68f, Size(0.14f, 0.12f)),
    Triple(0.66f, 0.48f, Size(0.12f, 0.09f)),
    Triple(0.08f, 0.48f, Size(0.12f, 0.13f)),
  )
  blocks.forEach { (fx, fy, fsize) ->
    val tl = Offset(size.width * fx, size.height * fy)
    val sz = Size(size.width * fsize.width, size.height * fsize.height)
    drawRoundRect(
      color = p.blockFill,
      topLeft = tl,
      size = sz,
      cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
    )
    drawRoundRect(
      color = p.blockBorder,
      topLeft = tl,
      size = sz,
      cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
      style = Stroke(width = 1.dp.toPx()),
    )
  }

  // Minor local street grid (Google Maps crisp white streets with subtle gray casing)
  val minorStreets = listOf(
    Offset(0f, size.height * 0.25f) to Offset(size.width, size.height * 0.29f),
    Offset(0f, size.height * 0.78f) to Offset(size.width, size.height * 0.83f),
    Offset(size.width * 0.22f, 0f) to Offset(size.width * 0.26f, size.height),
    Offset(size.width * 0.78f, 0f) to Offset(size.width * 0.74f, size.height),
    Offset(size.width * 0.58f, 0f) to Offset(size.width * 0.62f, size.height),
  )
  val minorOuter = (6.2f * zoomScale).dp.toPx()
  val minorInner = (4.2f * zoomScale).dp.toPx()
  minorStreets.forEach { (a, b) ->
    drawLine(p.minorRoadCasing, a, b, strokeWidth = minorOuter, cap = StrokeCap.Round)
    drawLine(p.minorRoadFill, a, b, strokeWidth = minorInner, cap = StrokeCap.Round)
  }

  // Secondary arterial boulevards (Tahlia St / Olaya St)
  val arterialPaths = listOf(
    Path().apply {
      moveTo(0f, size.height * 0.56f)
      quadraticTo(size.width * 0.50f, size.height * 0.50f, size.width, size.height * 0.44f)
    },
    Path().apply {
      moveTo(size.width * 0.41f, 0f)
      quadraticTo(size.width * 0.45f, size.height * 0.52f, size.width * 0.49f, size.height)
    },
  )
  val artOuter = (9.5f * zoomScale).dp.toPx()
  val artInner = (7.2f * zoomScale).dp.toPx()
  arterialPaths.forEach { path ->
    drawPath(path, color = p.arterialCasing, style = Stroke(width = artOuter, cap = StrokeCap.Round))
    drawPath(path, color = p.arterialFill, style = Stroke(width = artInner, cap = StrokeCap.Round))
  }

  // Major Multi-lane Expressway (King Fahd Rd / Northern Ring Rd — Google Maps Amber Highway)
  val highwayPath = Path().apply {
    moveTo(size.width * 0.13f, size.height)
    cubicTo(
      size.width * 0.28f,
      size.height * 0.62f,
      size.width * 0.58f,
      size.height * 0.34f,
      size.width * 0.92f,
      0f,
    )
  }
  val hwyOuter = (12.5f * zoomScale).dp.toPx()
  val hwyInner = (9.2f * zoomScale).dp.toPx()
  drawPath(highwayPath, color = p.highwayCasing, style = Stroke(width = hwyOuter, cap = StrokeCap.Round))
  drawPath(highwayPath, color = p.highwayFill, style = Stroke(width = hwyInner, cap = StrokeCap.Round))

  // Classic Google Maps roundabout junction
  val roundaboutCenter = Offset(size.width * 0.45f, size.height * 0.51f)
  drawCircle(color = p.arterialCasing, radius = 11.dp.toPx(), center = roundaboutCenter)
  drawCircle(color = p.arterialFill, radius = 8.5.dp.toPx(), center = roundaboutCenter)
  drawCircle(color = p.parkFill, radius = 4.dp.toPx(), center = roundaboutCenter)
}

internal fun DrawScope.drawGoogleSaudiMap(isDarkMode: Boolean) {
  val p = googleMapPalette(isDarkMode)

  // Ocean backdrop (Red Sea & Arabian Gulf)
  drawRect(color = p.water)

  // Neighboring Arabian Peninsula landmass silhouette for natural coastline context
  val peninsulaBackdrop = Path().apply {
    moveTo(0f, 0f)
    lineTo(size.width * 0.95f, 0f)
    lineTo(size.width, size.height * 0.28f)
    lineTo(size.width * 0.92f, size.height * 0.44f)
    lineTo(size.width, size.height * 0.65f)
    lineTo(size.width, size.height)
    lineTo(size.width * 0.28f, size.height)
    lineTo(size.width * 0.21f, size.height * 0.68f)
    lineTo(size.width * 0.12f, size.height * 0.32f)
    lineTo(size.width * 0.06f, size.height * 0.10f)
    close()
  }
  drawPath(path = peninsulaBackdrop, color = p.surroundingLand)

  // Saudi Arabia National Boundary Polygon
  val ksaPath = Path().apply {
    moveTo(size.width * 0.13f, size.height * 0.22f) // Tabuk / Aqaba NW
    lineTo(size.width * 0.36f, size.height * 0.12f) // Northern Borders
    lineTo(size.width * 0.67f, size.height * 0.20f) // Hafr Al-Batin
    lineTo(size.width * 0.80f, size.height * 0.34f) // Jubail / Dammam Coast
    lineTo(size.width * 0.85f, size.height * 0.46f) // Al Khobar / Salwa
    lineTo(size.width * 0.90f, size.height * 0.66f) // Empty Quarter East
    lineTo(size.width * 0.66f, size.height * 0.87f) // Najran South
    lineTo(size.width * 0.35f, size.height * 0.89f) // Jazan / Asir
    lineTo(size.width * 0.23f, size.height * 0.67f) // Makkah / Jeddah Red Sea
    lineTo(size.width * 0.17f, size.height * 0.45f) // Yanbu Coast
    close()
  }
  drawPath(path = ksaPath, color = p.land)
  drawPath(
    path = ksaPath,
    color = p.waterCoast.copy(alpha = 0.7f),
    style = Stroke(width = 2.6.dp.toPx(), join = StrokeJoin.Round),
  )
  drawPath(
    path = ksaPath,
    color = p.borderStroke,
    style = Stroke(
      width = 1.4.dp.toPx(),
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
    ),
  )

  // Subtle green terrain (Asir highlands & Al-Ahsa oasis)
  drawOval(
    color = p.parkFill,
    topLeft = Offset(size.width * 0.31f, size.height * 0.72f),
    size = Size(size.width * 0.10f, size.height * 0.13f),
  )
  drawOval(
    color = p.parkFill,
    topLeft = Offset(size.width * 0.74f, size.height * 0.42f),
    size = Size(size.width * 0.08f, size.height * 0.09f),
  )

  // Major Saudi Intercity Highways (Route 40 Riyadh-Makkah-Dammam & Route 15 North-South)
  val riyadhPt = Offset(size.width * 0.60f, size.height * 0.46f)
  val jeddahPt = Offset(size.width * 0.24f, size.height * 0.64f)
  val makkahPt = Offset(size.width * 0.29f, size.height * 0.66f)
  val easternPt = Offset(size.width * 0.80f, size.height * 0.36f)
  val madinahPt = Offset(size.width * 0.26f, size.height * 0.44f)
  val qassimPt = Offset(size.width * 0.47f, size.height * 0.34f)

  val highways = listOf(
    Path().apply {
      moveTo(jeddahPt.x, jeddahPt.y)
      lineTo(makkahPt.x, makkahPt.y)
      quadraticTo(size.width * 0.45f, size.height * 0.56f, riyadhPt.x, riyadhPt.y)
      quadraticTo(size.width * 0.71f, size.height * 0.41f, easternPt.x, easternPt.y)
    },
    Path().apply {
      moveTo(riyadhPt.x, riyadhPt.y)
      lineTo(qassimPt.x, qassimPt.y)
      lineTo(madinahPt.x, madinahPt.y)
      lineTo(makkahPt.x, makkahPt.y)
    },
  )
  highways.forEach { path ->
    drawPath(path, color = p.highwayCasing, style = Stroke(width = 5.4.dp.toPx(), cap = StrokeCap.Round))
    drawPath(path, color = p.highwayFill, style = Stroke(width = 3.4.dp.toPx(), cap = StrokeCap.Round))
  }
}

internal fun DrawScope.drawGoogleBlueUserDot(center: Offset, pulseFactor: Float) {
  val googleBlue = Color(0xFF1A73E8)
  // Soft pulsing accuracy halo
  drawCircle(
    color = googleBlue.copy(alpha = (0.24f * (1.25f - pulseFactor)).coerceIn(0.05f, 0.25f)),
    radius = 22.dp.toPx() * pulseFactor,
    center = center,
  )
  drawCircle(
    color = googleBlue.copy(alpha = 0.14f),
    radius = 18.dp.toPx(),
    center = center,
  )
  // White outer halo + Google Blue dot
  drawCircle(color = Color.White, radius = 9.5.dp.toPx(), center = center)
  drawCircle(color = googleBlue, radius = 6.8.dp.toPx(), center = center)
}

internal fun DrawScope.drawGoogleNavigationPolyline(
  start: Offset,
  end: Offset,
  routeColor: Color = Color(0xFF4285F4),
  casingColor: Color = Color(0xFF185ABC),
) {
  val mid = Offset(
    x = (start.x + end.x) * 0.5f + (end.y - start.y) * 0.14f,
    y = (start.y + end.y) * 0.5f - (end.x - start.x) * 0.10f,
  )
  val routePath = Path().apply {
    moveTo(start.x, start.y)
    quadraticTo(mid.x, mid.y, end.x, end.y)
  }
  drawPath(
    path = routePath,
    color = casingColor,
    style = Stroke(width = 7.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
  )
  drawPath(
    path = routePath,
    color = routeColor,
    style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
  )
  drawPath(
    path = routePath,
    color = Color.White.copy(alpha = 0.65f),
    style = Stroke(
      width = 1.8.dp.toPx(),
      cap = StrokeCap.Round,
      pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 14f)),
    ),
  )
}

@Composable
internal fun GoogleTeardropPin(
  pinColor: Color,
  isSelected: Boolean,
  modifier: Modifier = Modifier,
) {
  val w = if (isSelected) 24.dp else 18.dp
  val h = if (isSelected) 30.dp else 23.dp
  Canvas(modifier = modifier.size(width = w, height = h)) {
    // Ground drop shadow ellipse
    drawOval(
      color = Color.Black.copy(alpha = 0.24f),
      topLeft = Offset(size.width * 0.24f, size.height * 0.86f),
      size = Size(size.width * 0.52f, size.height * 0.13f),
    )

    val cx = size.width * 0.5f
    val headCy = size.width * 0.44f
    val r = size.width * 0.42f

    val pinPath = Path().apply {
      moveTo(cx, size.height * 0.92f)
      cubicTo(
        cx - r * 0.35f,
        size.height * 0.68f,
        cx - r,
        headCy + r * 0.55f,
        cx - r,
        headCy,
      )
      cubicTo(
        cx - r,
        headCy - r * 1.15f,
        cx + r,
        headCy - r * 1.15f,
        cx + r,
        headCy,
      )
      cubicTo(
        cx + r,
        headCy + r * 0.55f,
        cx + r * 0.35f,
        size.height * 0.68f,
        cx,
        size.height * 0.92f,
      )
      close()
    }
    drawPath(path = pinPath, color = pinColor)
    drawPath(
      path = pinPath,
      color = Color.White,
      style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round),
    )
    drawCircle(
      color = Color.White,
      radius = r * 0.38f,
      center = Offset(cx, headCy),
    )
  }
}

@Composable
internal fun BoxScope.GoogleMapLabelsLayer(
  isAr: Boolean,
  isDarkMode: Boolean,
  mapScopeMode: MapScopeMode,
) {
  val p = googleMapPalette(isDarkMode)
  if (mapScopeMode == MapScopeMode.SAUDI_ARABIA) {
    // Subtle Highway 40 shield + Sea water label
    Surface(
      shape = RoundedCornerShape(4.dp),
      color = Color(0xFF0F9D58),
      border = BorderStroke(1.dp, Color.White),
      modifier = Modifier
        .align(Alignment.Center)
        .offset(x = (-18).dp, y = 16.dp),
    ) {
      Text(
        text = "40",
        color = Color.White,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
      )
    }
    Text(
      text = if (isAr) "البحر الأحمر" else "Red Sea",
      color = if (isDarkMode) Color(0xFF8AB4F8) else Color(0xFF1967D2).copy(alpha = 0.72f),
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Medium),
      modifier = Modifier
        .align(Alignment.BottomStart)
        .padding(start = 12.dp, bottom = 52.dp),
    )
    Text(
      text = if (isAr) "المدينة المنورة" else "Madinah",
      color = p.labelText.copy(alpha = 0.78f),
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
      modifier = Modifier
        .align(Alignment.CenterStart)
        .offset(x = 84.dp, y = (-12).dp),
    )
  } else {
    // Google Maps street names, park label & highway route shield
    Surface(
      shape = RoundedCornerShape(4.dp),
      color = Color(0xFF0F9D58),
      border = BorderStroke(1.dp, Color.White),
      modifier = Modifier
        .align(Alignment.TopEnd)
        .padding(top = 56.dp, end = 64.dp),
    ) {
      Text(
        text = "65",
        color = Color.White,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
      )
    }
    Text(
      text = if (isAr) "منتزه العليا" else "Olaya Park",
      color = if (isDarkMode) Color(0xFF81C995) else Color(0xFF188038),
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
      modifier = Modifier
        .align(Alignment.TopStart)
        .padding(start = 26.dp, top = 64.dp),
    )
    Surface(
      shape = RoundedCornerShape(4.dp),
      color = p.labelHalo.copy(alpha = 0.72f),
      modifier = Modifier
        .align(Alignment.CenterStart)
        .offset(x = 18.dp, y = 26.dp),
    ) {
      Text(
        text = if (isAr) "شارع التحلية" else "Tahlia St",
        color = p.labelText.copy(alpha = 0.85f),
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
      )
    }
    Surface(
      shape = RoundedCornerShape(4.dp),
      color = p.labelHalo.copy(alpha = 0.72f),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = 42.dp),
    ) {
      Text(
        text = if (isAr) "طريق الملك فهد" else "King Fahd Rd",
        color = p.labelText.copy(alpha = 0.85f),
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
      )
    }
  }
}

@Composable
internal fun BoxScope.GoogleMapFloatingControls(
  isAr: Boolean,
  isDarkMode: Boolean,
  radiusKm: Int,
  mapScopeMode: MapScopeMode,
  onRecenter: () -> Unit,
  onZoomIn: () -> Unit,
  onZoomOut: () -> Unit,
) {
  val p = googleMapPalette(isDarkMode)
  Column(
    modifier = Modifier
      .align(Alignment.CenterEnd)
      .padding(end = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Google Maps white circular My Location recenter button
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .minimumInteractiveComponentSize()
        .testTag("btn_map_recenter_wrap"),
    ) {
      Surface(
        shape = CircleShape,
        color = p.controlBg.copy(alpha = 0.96f),
        shadowElevation = 5.dp,
        border = BorderStroke(0.8.dp, p.borderStroke.copy(alpha = 0.45f)),
        onClick = onRecenter,
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .size(48.dp)
          .testTag("btn_map_recenter"),
      ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
          SoftShadowIcon(
            imageVector = Icons.Filled.MyLocation,
            contentDescription = if (isAr) "توسيط موقعي" else "Recenter map",
            tint = Color(0xFF1A73E8),
            shadowColor = Color(0xFF1A73E8).copy(alpha = 0.26f),
            shadowOffsetY = 1.4.dp,
            size = 20.dp,
          )
        }
      }
    }

    // Google Maps white rounded Zoom (+ / -) pill stack
    if (mapScopeMode == MapScopeMode.LOCAL) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = p.controlBg.copy(alpha = 0.96f),
        shadowElevation = 5.dp,
        border = BorderStroke(0.8.dp, p.borderStroke.copy(alpha = 0.45f)),
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Surface(
            color = Color.Transparent,
            onClick = onZoomIn,
            enabled = radiusKm > 3,
            modifier = Modifier
              .size(48.dp)
              .testTag("btn_map_zoom_in"),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
              SoftShadowIcon(
                imageVector = Icons.Filled.Add,
                contentDescription = if (isAr) "تقريب الخريطة" else "Zoom in",
                tint = if (radiusKm > 3) p.controlInk else p.controlInk.copy(alpha = 0.35f),
                shadowColor = Color.Black.copy(alpha = if (radiusKm > 3) 0.16f else 0.04f),
                shadowOffsetY = 1.2.dp,
                size = 20.dp,
              )
            }
          }
          HorizontalDivider(
            modifier = Modifier.width(28.dp),
            color = p.borderStroke.copy(alpha = 0.4f),
          )
          Surface(
            color = Color.Transparent,
            onClick = onZoomOut,
            enabled = radiusKm < 25,
            modifier = Modifier
              .size(48.dp)
              .testTag("btn_map_zoom_out"),
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
              SoftShadowIcon(
                imageVector = Icons.Filled.Remove,
                contentDescription = if (isAr) "تبعيد الخريطة" else "Zoom out",
                tint = if (radiusKm < 25) p.controlInk else p.controlInk.copy(alpha = 0.35f),
                shadowColor = Color.Black.copy(alpha = if (radiusKm < 25) 0.16f else 0.04f),
                shadowOffsetY = 1.2.dp,
                size = 20.dp,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun GoogleStyleMapScaleBar(
  isDarkMode: Boolean,
  label: String,
  modifier: Modifier = Modifier,
) {
  val p = googleMapPalette(isDarkMode)
  Row(
    modifier = modifier
      .background(p.controlBg.copy(alpha = 0.82f), RoundedCornerShape(6.dp))
      .padding(horizontal = 6.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Text(
      text = label,
      color = p.labelText,
      style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
    )
    Canvas(modifier = Modifier.size(width = 28.dp, height = 6.dp)) {
      val stroke = 1.5.dp.toPx()
      drawLine(p.labelText, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = stroke)
      drawLine(p.labelText, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = stroke)
      drawLine(p.labelText, Offset(size.width, 0f), Offset(size.width, size.height), strokeWidth = stroke)
    }
  }
}
