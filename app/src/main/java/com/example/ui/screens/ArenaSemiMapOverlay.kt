package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AppIcons
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

internal fun semiMapViewBounds(playerX: Float, playerY: Float, zoomed: Boolean): Rect {
  if (!zoomed) {
    return Rect(0f, 0f, ARENA_WORLD_SIZE, ARENA_WORLD_SIZE)
  }
  val span = 10.5f
  val half = span * 0.5f
  val left = (playerX - half).coerceIn(0f, ARENA_WORLD_SIZE - span)
  val top = (playerY - half).coerceIn(0f, ARENA_WORLD_SIZE - span)
  return Rect(left, top, left + span, top + span)
}

internal fun semiMapWorldToScreen(
  wx: Float,
  wy: Float,
  view: Rect,
  canvasW: Float,
  canvasH: Float,
): Offset {
  val nx = ((wx - view.left) / view.width.coerceAtLeast(0.01f)) * canvasW
  val ny = ((wy - view.top) / view.height.coerceAtLeast(0.01f)) * canvasH
  return Offset(nx, ny)
}

internal fun semiMapScreenToWorld(
  px: Float,
  py: Float,
  view: Rect,
  canvasW: Float,
  canvasH: Float,
): Offset {
  val wx = (view.left + (px / canvasW.coerceAtLeast(1f)) * view.width).coerceIn(0f, ARENA_WORLD_SIZE)
  val wy = (view.top + (py / canvasH.coerceAtLeast(1f)) * view.height).coerceIn(0f, ARENA_WORLD_SIZE)
  return Offset(wx, wy)
}

internal fun DrawScope.drawMiniRadarStructureBackground(
  sim: ArenaSimState,
  radarCenter: Offset,
  radarR: Float,
  radarScope: Float,
  rScale: Float,
  radarPolyPath: Path,
  semiMapWaypoint: Offset?,
  plotUnbounded: (Float, Float) -> Offset,
  plotBounded: (Float, Float) -> Offset?,
) {
  // 1. Subterranean subterranean/sky/surface differentiated grid
  val isUg = sim.isUnderground
  val isSky = sim.isOnSkyPlatform
  val surfaceAlphaScale = when {
    isUg -> 0.16f
    isSky -> 0.34f
    else -> 1.0f
  }
  if (isUg) {
    val ugBgPt = plotUnbounded(sim.playerX, sim.playerY)
    drawCircle(Color(0xFF143440).copy(alpha = 0.55f), radius = radarR, center = ugBgPt)
    val ugGridCol = Color(0xFFFFB74D).copy(alpha = 0.18f)
    var g = 2.0f
    while (g < ARENA_WORLD_SIZE) {
      if (kotlin.math.abs(g - sim.playerX) <= radarScope + 0.5f) {
        drawLine(
          ugGridCol,
          plotUnbounded(g, (sim.playerY - radarScope - 1f).coerceAtLeast(0f)),
          plotUnbounded(g, (sim.playerY + radarScope + 1f).coerceAtMost(ARENA_WORLD_SIZE)),
          strokeWidth = 0.9f * rScale,
        )
      }
      if (kotlin.math.abs(g - sim.playerY) <= radarScope + 0.5f) {
        drawLine(
          ugGridCol,
          plotUnbounded((sim.playerX - radarScope - 1f).coerceAtLeast(0f), g),
          plotUnbounded((sim.playerX + radarScope + 1f).coerceAtMost(ARENA_WORLD_SIZE), g),
          strokeWidth = 0.9f * rScale,
        )
      }
      g += 2.0f
    }
  } else {
    val gridCol = (if (isSky) Color(0xFF80D8FF) else Color(0xFF40C4FF)).copy(alpha = if (isSky) 0.16f else 0.11f)
    var g = 4.0f
    while (g < ARENA_WORLD_SIZE) {
      if (g != 8.0f && g != 16.0f) {
        if (kotlin.math.abs(g - sim.playerX) <= radarScope + 0.5f) {
          drawLine(
            gridCol,
            plotUnbounded(g, (sim.playerY - radarScope - 1f).coerceAtLeast(0f)),
            plotUnbounded(g, (sim.playerY + radarScope + 1f).coerceAtMost(ARENA_WORLD_SIZE)),
            strokeWidth = 0.8f * rScale,
          )
        }
        if (kotlin.math.abs(g - sim.playerY) <= radarScope + 0.5f) {
          drawLine(
            gridCol,
            plotUnbounded((sim.playerX - radarScope - 1f).coerceAtLeast(0f), g),
            plotUnbounded((sim.playerX + radarScope + 1f).coerceAtMost(ARENA_WORLD_SIZE), g),
            strokeWidth = 0.8f * rScale,
          )
        }
      }
      g += 4.0f
    }
  }

  // 2. Subterranean tunnel network & chambers connecting the 5 underground hatches & stairwells
  val ugDash = PathEffect.dashPathEffect(floatArrayOf(4.5f * rScale, 3.5f * rScale))
  val ugAlpha = if (isUg) 0.88f else 0.28f
  val ugCol = Color(0xFF26F7D8).copy(alpha = ugAlpha)
  drawLine(ugCol, plotUnbounded(12.0f, 2.85f), plotUnbounded(12.0f, 20.8f), strokeWidth = (if (isUg) 3.2f else 1.6f) * rScale, pathEffect = if (isUg) null else ugDash)
  drawLine(ugCol, plotUnbounded(2.85f, 12.0f), plotUnbounded(20.8f, 12.0f), strokeWidth = (if (isUg) 3.2f else 1.6f) * rScale, pathEffect = if (isUg) null else ugDash)
  if (isUg) {
    // Underground chambers + Holo-Mainframe & Geothermal Reactors on radar
    val cMin = plotUnbounded(10.5f, 10.5f)
    val cMax = plotUnbounded(13.5f, 13.5f)
    drawRect(
      Color(0xFF225468).copy(alpha = 0.45f),
      topLeft = Offset(minOf(cMin.x, cMax.x), minOf(cMin.y, cMax.y)),
      size = Size(kotlin.math.abs(cMax.x - cMin.x), kotlin.math.abs(cMax.y - cMin.y)),
    )
    plotBounded(12.0f, 12.0f)?.let { mf ->
      drawCircle(Color(0xFF00E5FF), radius = 3.2f * rScale, center = mf)
    }
    plotBounded(12.0f, 6.0f)?.let { gcN ->
      drawCircle(Color(0xFFFFAB40), radius = 2.6f * rScale, center = gcN)
    }
    plotBounded(12.0f, 18.0f)?.let { gcS ->
      drawCircle(Color(0xFFFFAB40), radius = 2.6f * rScale, center = gcS)
    }
  }

  // Central Plaza crater outline on radar
  val centerDistSq = (sim.playerX - ARENA_CENTER) * (sim.playerX - ARENA_CENTER) +
    (sim.playerY - ARENA_CENTER) * (sim.playerY - ARENA_CENTER)
  if (!isUg && centerDistSq <= (radarScope + 1.2f) * (radarScope + 1.2f)) {
    radarPolyPath.reset()
    val ringR = 0.58f
    for (i in 0 until 12) {
      val a = (i / 12f) * (2f * PI.toFloat())
      val pt = plotUnbounded(ARENA_CENTER + cos(a) * ringR, ARENA_CENTER + sin(a) * ringR)
      if (i == 0) radarPolyPath.moveTo(pt.x, pt.y) else radarPolyPath.lineTo(pt.x, pt.y)
    }
    radarPolyPath.close()
    drawPath(radarPolyPath, color = Color(0xFF0D1B2E).copy(alpha = 0.42f * surfaceAlphaScale))
    drawPath(radarPolyPath, color = Color(0xFFFFD54F).copy(alpha = 0.26f * surfaceAlphaScale), style = Stroke(width = 1.0f * rScale))
  }

  // 3. Water Zones (canals & lagoons) rendered as rotated footprints (surface layer)
  val maxZoneR = radarScope + 1.8f
  for (wi in 0 until sim.waterZones.size) {
    val wz = sim.waterZones.getOrNull(wi) ?: continue
    val dx = wz.x - sim.playerX
    val dy = wz.y - sim.playerY
    if (dx * dx + dy * dy > maxZoneR * maxZoneR) continue
    radarPolyPath.reset()
    for (k in 0 until 10) {
      val ang = (k / 10f) * (2f * PI.toFloat())
      val pt = plotUnbounded(wz.x + cos(ang) * wz.rx, wz.y + sin(ang) * wz.ry)
      if (k == 0) radarPolyPath.moveTo(pt.x, pt.y) else radarPolyPath.lineTo(pt.x, pt.y)
    }
    radarPolyPath.close()
    drawPath(radarPolyPath, color = wz.accentColor.copy(alpha = 0.24f * surfaceAlphaScale))
    drawPath(radarPolyPath, color = wz.accentColor.copy(alpha = 0.52f * surfaceAlphaScale), style = Stroke(width = 1.0f * rScale))
  }

  // 4. Elevated Zip Line cables
  for (zi in 0 until sim.zipLines.size) {
    val z = sim.zipLines.getOrNull(zi) ?: continue
    drawLine(
      color = z.accentColor.copy(alpha = 0.48f * surfaceAlphaScale),
      start = plotUnbounded(z.x1, z.y1),
      end = plotUnbounded(z.x2, z.y2),
      strokeWidth = 1.1f * rScale,
    )
  }

  // 5. Building Structure Background (actual rotated rectangular blueprints, roof ridge, doorway notch & ladder tick)
  val maxBldRange = radarScope + 1.6f
  val maxBldRangeSq = maxBldRange * maxBldRange
  for (bi in 0 until sim.buildings.size) {
    val b = sim.buildings.getOrNull(bi) ?: continue
    val cx = b.x + b.width * 0.5f
    val cy = b.y + b.height * 0.5f
    val dx = cx - sim.playerX
    val dy = cy - sim.playerY
    if (dx * dx + dy * dy > maxBldRangeSq) continue

    val p0 = plotUnbounded(b.x, b.y)
    val p1 = plotUnbounded(b.x + b.width, b.y)
    val p2 = plotUnbounded(b.x + b.width, b.y + b.height)
    val p3 = plotUnbounded(b.x, b.y + b.height)

    radarPolyPath.reset()
    radarPolyPath.moveTo(p0.x, p0.y)
    radarPolyPath.lineTo(p1.x, p1.y)
    radarPolyPath.lineTo(p2.x, p2.y)
    radarPolyPath.lineTo(p3.x, p3.y)
    radarPolyPath.close()

    val isActiveHere = !isUg && !isSky && (b.id == sim.hudInsideBuildingId || b.id == sim.rooftopBuildingId)
    val bCol = if (b.explored) Color(0xFF00E676) else b.accentColor
    drawPath(radarPolyPath, color = Color(0xFF0B1528).copy(alpha = 0.72f * surfaceAlphaScale))
    drawPath(radarPolyPath, color = bCol.copy(alpha = (if (isActiveHere) 0.52f else 0.30f) * surfaceAlphaScale))
    drawPath(
      radarPolyPath,
      color = bCol.copy(alpha = (if (isActiveHere) 0.98f else 0.85f) * surfaceAlphaScale),
      style = Stroke(width = (if (isActiveHere) 1.7f else 1.25f) * rScale),
    )

    if (surfaceAlphaScale > 0.25f) {
      // Architectural roof ridge beam & doorway opening notch on south wall
      val ridgeA = plotUnbounded(b.x + b.width * 0.16f, b.y + b.height * 0.48f)
      val ridgeB = plotUnbounded(b.x + b.width * 0.84f, b.y + b.height * 0.48f)
      drawLine(bCol.copy(alpha = 0.48f * surfaceAlphaScale), ridgeA, ridgeB, strokeWidth = 1.0f * rScale)

      val doorA = plotUnbounded(b.x + b.width * 0.38f, b.y + b.height)
      val doorB = plotUnbounded(b.x + b.width * 0.62f, b.y + b.height)
      drawLine(Color(0xFFFFD54F).copy(alpha = 0.85f * surfaceAlphaScale), doorA, doorB, strokeWidth = 1.6f * rScale)

      val ladA = plotUnbounded(b.x + b.width * 0.84f, b.y + b.height - 0.03f)
      val ladB = plotUnbounded(b.x + b.width * 0.84f, b.y + b.height + 0.07f)
      drawLine(Color(0xFFFFD54F).copy(alpha = surfaceAlphaScale), ladA, ladB, strokeWidth = 1.4f * rScale)
    }
  }

  // 6. Base Citadel Keep rotated structure footprint
  val baseHalf = 0.22f
  val bDx = sim.baseX - sim.playerX
  val bDy = sim.baseY - sim.playerY
  if (bDx * bDx + bDy * bDy <= maxBldRangeSq) {
    val c0 = plotUnbounded(sim.baseX - baseHalf, sim.baseY - baseHalf)
    val c1 = plotUnbounded(sim.baseX + baseHalf, sim.baseY - baseHalf)
    val c2 = plotUnbounded(sim.baseX + baseHalf, sim.baseY + baseHalf)
    val c3 = plotUnbounded(sim.baseX - baseHalf, sim.baseY + baseHalf)
    radarPolyPath.reset()
    radarPolyPath.moveTo(c0.x, c0.y)
    radarPolyPath.lineTo(c1.x, c1.y)
    radarPolyPath.lineTo(c2.x, c2.y)
    radarPolyPath.lineTo(c3.x, c3.y)
    radarPolyPath.close()
    drawPath(radarPolyPath, color = Color(0xFF38BDF8).copy(alpha = 0.35f * surfaceAlphaScale))
    drawPath(radarPolyPath, color = Color(0xFF38BDF8).copy(alpha = surfaceAlphaScale), style = Stroke(width = 1.5f * rScale))
  }

  // 7. Tactical Structure Prop footprints (bunkers, helipads, towers, barricades, fountains)
  val propRangeSq = (radarScope + 0.6f) * (radarScope + 0.6f)
  for (pi in 0 until sim.structureProps.size) {
    val prop = sim.structureProps.getOrNull(pi) ?: continue
    val dx = prop.x - sim.playerX
    val dy = prop.y - sim.playerY
    if (dx * dx + dy * dy > propRangeSq) continue
    val pt = plotBounded(prop.x, prop.y) ?: continue
    when (prop.kind) {
      StructurePropKind.HELIPAD, StructurePropKind.PLAZA_FOUNTAIN -> {
        drawCircle(prop.accentColor.copy(alpha = 0.45f * surfaceAlphaScale), radius = 3.2f * rScale, center = pt, style = Stroke(width = 1.1f * rScale))
      }
      StructurePropKind.BUNKER, StructurePropKind.BARRICADE, StructurePropKind.SANDBAG_BARRICADE, StructurePropKind.ROAD_GANTRY -> {
        val barA = plotUnbounded(prop.x - 0.14f, prop.y)
        val barB = plotUnbounded(prop.x + 0.14f, prop.y)
        drawLine(prop.accentColor.copy(alpha = 0.58f * surfaceAlphaScale), barA, barB, strokeWidth = 2.0f * rScale, cap = StrokeCap.Round)
      }
      else -> {
        drawRect(
          color = prop.accentColor.copy(alpha = 0.50f * surfaceAlphaScale),
          topLeft = Offset(pt.x - 1.5f * rScale, pt.y - 1.5f * rScale),
          size = Size(3.0f * rScale, 3.0f * rScale),
        )
      }
    }
  }

  // 8. Underground Entrances & Exits (Bunker Hatches & Stairwells)
  for (ui in 0 until sim.undergroundPortals.size) {
    val ug = sim.undergroundPortals.getOrNull(ui) ?: continue
    plotBounded(ug.x, ug.y)?.let { ugPt ->
      val uCol = if (isUg) Color(0xFF00E676) else ug.accentColor
      drawRect(Color(0xD0060D1A), topLeft = Offset(ugPt.x - 3.2f * rScale, ugPt.y - 3.2f * rScale), size = Size(6.4f * rScale, 6.4f * rScale))
      drawRect(uCol, topLeft = Offset(ugPt.x - 3.2f * rScale, ugPt.y - 3.2f * rScale), size = Size(6.4f * rScale, 6.4f * rScale), style = Stroke(width = 1.4f * rScale))
      drawCircle(uCol, radius = 1.2f * rScale, center = ugPt)
    }
  }

  // 8b. Elevated Sky Platforms & Aerial Sky Ladders on Radar
  val skyAlpha = when {
    isSky -> 1.0f
    isUg -> 0.12f
    else -> 0.42f
  }
  for (pi in 0 until sim.skyPlatforms.size) {
    val sp = sim.skyPlatforms.getOrNull(pi) ?: continue
    val p0 = plotUnbounded(sp.x, sp.y)
    val p1 = plotUnbounded(sp.x + sp.width, sp.y)
    val p2 = plotUnbounded(sp.x + sp.width, sp.y + sp.height)
    val p3 = plotUnbounded(sp.x, sp.y + sp.height)
    radarPolyPath.reset()
    radarPolyPath.moveTo(p0.x, p0.y)
    radarPolyPath.lineTo(p1.x, p1.y)
    radarPolyPath.lineTo(p2.x, p2.y)
    radarPolyPath.lineTo(p3.x, p3.y)
    radarPolyPath.close()
    val isCur = sp.id == sim.skyPlatformId
    drawPath(radarPolyPath, color = sp.accentColor.copy(alpha = if (isCur) 0.35f else 0.15f * skyAlpha))
    drawPath(
      radarPolyPath,
      color = sp.accentColor.copy(alpha = if (isCur) 0.95f else 0.70f * skyAlpha),
      style = Stroke(width = (if (isCur) 2.0f else 1.2f) * rScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 3f))),
    )
  }
  for (li in 0 until sim.skyLadders.size) {
    val sl = sim.skyLadders.getOrNull(li) ?: continue
    plotBounded(sl.x, sl.y)?.let { lp ->
      drawCircle(Color(0xFF0F172A), radius = 3.5f * rScale, center = lp)
      drawCircle(Color(0xFFFFD54F), radius = 2.8f * rScale, center = lp)
    }
  }

  // 9. Active Semi Map Waypoint indicator (in-scope pin or edge directional beacon)
  if (semiMapWaypoint != null) {
    val inside = plotBounded(semiMapWaypoint.x, semiMapWaypoint.y)
    if (inside != null) {
      drawCircle(Color(0xFFFFD54F).copy(alpha = 0.35f), radius = 5.2f * rScale, center = inside)
      drawCircle(Color(0xFFFFD54F), radius = 2.6f * rScale, center = inside)
    } else {
      val edgeRaw = plotUnbounded(semiMapWaypoint.x, semiMapWaypoint.y)
      val ang = atan2(edgeRaw.y - radarCenter.y, edgeRaw.x - radarCenter.x)
      val rimPt = Offset(radarCenter.x + cos(ang) * (radarR * 0.86f), radarCenter.y + sin(ang) * (radarR * 0.86f))
      drawCircle(Color(0xFFFFD54F), radius = 3.2f * rScale, center = rimPt)
    }
  }
}

@Composable
internal fun ArenaSemiMapOverlay(
  sim: ArenaSimState,
  accentColor: Color,
  hostileColor: Color,
  bossColor: Color,
  safeExfilColor: Color,
  semiMapZoomed: Boolean,
  waypoint: Offset?,
  onToggleZoom: () -> Unit,
  onSetWaypoint: (Offset?) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val mapPathScratch = remember { Path() }
  val tick = sim.renderNonce

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .padding(10.dp),
    contentAlignment = Alignment.Center,
  ) {
    val panelW = (maxWidth * 0.84f).coerceIn(220.dp, 500.dp)
    val panelH = (maxHeight * 0.86f).coerceIn(220.dp, 540.dp)
    val squareSide = minOf(panelW, panelH)

    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color(0xA8060D1C),
      border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.80f)),
      modifier = Modifier
        .width(squareSide)
        .heightIn(min = 210.dp, max = panelH)
        .testTag("arena_semi_map_panel"),
    ) {
      Column(
        modifier = Modifier.padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        // Header Controls
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "SEMI MAP • ${if (semiMapZoomed) "LOCAL 2.3x" else "ARENA 24×24"}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.ExtraBold,
              color = accentColor,
              maxLines = 1,
            )
            Text(
              text = "SEC: ${sim.hudCurrentSectionName}" + if (sim.isUnderground) " • UNDERGROUND" else "",
              style = MaterialTheme.typography.labelSmall,
              color = if (sim.isUnderground) Color(0xFF00E5FF) else Color(0xFFCBD5E1),
              maxLines = 1,
            )
          }
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedButton(
              onClick = onToggleZoom,
              shape = RoundedCornerShape(8.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
              modifier = Modifier.heightIn(min = 48.dp).testTag("arena_semi_map_zoom_btn"),
            ) {
              Text(
                text = if (semiMapZoomed) "24×24" else "ZOOM",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFD54F),
              )
            }
            if (waypoint != null) {
              OutlinedButton(
                onClick = { onSetWaypoint(null) },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("arena_semi_map_clear_pin_btn"),
              ) {
                Text(
                  text = "CLEAR",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFFAB40),
                )
              }
            }
            IconButton(
              onClick = onClose,
              modifier = Modifier.size(48.dp).testTag("arena_semi_map_close_btn"),
            ) {
              Icon(
                imageVector = AppIcons.Close,
                contentDescription = "Close Semi Map",
                tint = Color.White,
              )
            }
          }
        }

        // Translucent Interactive Tactical Map Canvas
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f, fill = false)
            .heightIn(min = 140.dp, max = (squareSide - 104.dp).coerceAtLeast(140.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0x66081122))
            .border(1.dp, accentColor.copy(alpha = 0.42f), RoundedCornerShape(10.dp)),
        ) {
          Canvas(
            modifier = Modifier
              .fillMaxSize()
              .pointerInput(sim.playerX, sim.playerY, semiMapZoomed) {
                detectTapGestures { tapOffset ->
                  val view = semiMapViewBounds(sim.playerX, sim.playerY, semiMapZoomed)
                  val tappedWorld = semiMapScreenToWorld(
                    px = tapOffset.x,
                    py = tapOffset.y,
                    view = view,
                    canvasW = size.width.toFloat(),
                    canvasH = size.height.toFloat(),
                  )
                  onSetWaypoint(tappedWorld)
                }
              }
              .testTag("arena_semi_map_canvas"),
          ) {
            @Suppress("UNUSED_VARIABLE")
            val frameBump = tick
            val cw = size.width
            val ch = size.height
            if (cw <= 2f || ch <= 2f) return@Canvas
            val view = semiMapViewBounds(sim.playerX, sim.playerY, semiMapZoomed)
            val pxPerWorld = cw / view.width.coerceAtLeast(0.1f)
            fun toScreen(wx: Float, wy: Float): Offset = semiMapWorldToScreen(wx, wy, view, cw, ch)
            fun inView(wx: Float, wy: Float, pad: Float = 0.5f): Boolean =
              wx in (view.left - pad)..(view.right + pad) && wy in (view.top - pad)..(view.bottom + pad)

            val isUgMap = sim.isUnderground
            val isSkyMap = sim.isOnSkyPlatform
            val surfaceMapAlpha = when {
              isUgMap -> 0.16f
              isSkyMap -> 0.36f
              else -> 1.0f
            }

            // 1. 9 Arena Sections (or Subterranean / Sky Backdrop)
            if (isUgMap) {
              drawRect(color = Color(0xFF132D38).copy(alpha = 0.88f), topLeft = Offset.Zero, size = Size(cw, ch))
              val ugGridPaint = Color(0xFFFFB74D).copy(alpha = 0.18f)
              var ux = 2.0f
              while (ux < ARENA_WORLD_SIZE) {
                drawLine(ugGridPaint, toScreen(ux, 0f), toScreen(ux, ARENA_WORLD_SIZE), strokeWidth = 1.0f)
                drawLine(ugGridPaint, toScreen(0f, ux), toScreen(ARENA_WORLD_SIZE, ux), strokeWidth = 1.0f)
                ux += 2.0f
              }
            } else {
              for (si in 0 until sim.mapSections.size) {
                val sec = sim.mapSections.getOrNull(si) ?: continue
                val tl = toScreen(sec.minX, sec.minY)
                val br = toScreen(sec.maxX, sec.maxY)
                drawRect(
                  color = Color(sec.groundTintHex).copy(alpha = 0.30f * surfaceMapAlpha),
                  topLeft = tl,
                  size = Size((br.x - tl.x).coerceAtLeast(0f), (br.y - tl.y).coerceAtLeast(0f)),
                )
              }
            }

            // 2. Central sunken courtyard crater + North/West perimeter trenches (Ground only)
            if (!isUgMap) {
              val nTrenchTL = toScreen(8.8f, 2.15f)
              val nTrenchBR = toScreen(15.2f, 3.55f)
              drawRect(
                color = Color(0xFF00E5FF).copy(alpha = 0.14f * surfaceMapAlpha),
                topLeft = nTrenchTL,
                size = Size(nTrenchBR.x - nTrenchTL.x, nTrenchBR.y - nTrenchTL.y),
              )
              val wTrenchTL = toScreen(2.15f, 8.8f)
              val wTrenchBR = toScreen(3.55f, 15.2f)
              drawRect(
                color = Color(0xFF00E676).copy(alpha = 0.14f * surfaceMapAlpha),
                topLeft = wTrenchTL,
                size = Size(wTrenchBR.x - wTrenchTL.x, wTrenchBR.y - wTrenchTL.y),
              )
              val hubPt = toScreen(ARENA_CENTER, ARENA_CENTER)
              drawCircle(
                color = Color(0xFFFFD54F).copy(alpha = 0.24f * surfaceMapAlpha),
                radius = (0.58f * pxPerWorld).coerceAtLeast(3f),
                center = hubPt,
                style = Stroke(width = 1.4f),
              )
            }

            // 3. Sector Divider Walls (8f, 16f) with accurate open gateways at 4f, 12f, 20f
            val gateIntervals = arrayOf(
              0f to (4.0f - ARENA_BORDER_HALF_GATE),
              (4.0f + ARENA_BORDER_HALF_GATE) to (12.0f - ARENA_BORDER_HALF_GATE),
              (12.0f + ARENA_BORDER_HALF_GATE) to (20.0f - ARENA_BORDER_HALF_GATE),
              (20.0f + ARENA_BORDER_HALF_GATE) to ARENA_WORLD_SIZE,
            )
            val wallCol = Color(0xFF38BDF8).copy(alpha = 0.65f * surfaceMapAlpha)
            for (div in floatArrayOf(8.0f, 16.0f)) {
              for ((s0, s1) in gateIntervals) {
                drawLine(wallCol, toScreen(div, s0), toScreen(div, s1), strokeWidth = 2.0f)
                drawLine(wallCol, toScreen(s0, div), toScreen(s1, div), strokeWidth = 2.0f)
              }
            }

            // 4. Underground Tunnel Network Lines & Chambers
            val ugLineDash = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))
            val ugTunnelCol = Color(0xFF26F7D8).copy(alpha = if (isUgMap) 0.92f else 0.36f)
            drawLine(ugTunnelCol, toScreen(12.0f, 2.85f), toScreen(12.0f, 20.8f), strokeWidth = if (isUgMap) 4.4f else 2.2f, pathEffect = if (isUgMap) null else ugLineDash)
            drawLine(ugTunnelCol, toScreen(2.85f, 12.0f), toScreen(20.8f, 12.0f), strokeWidth = if (isUgMap) 4.4f else 2.2f, pathEffect = if (isUgMap) null else ugLineDash)
            if (isUgMap) {
              val ugHubTL = toScreen(10.5f, 10.5f)
              val ugHubBR = toScreen(13.5f, 13.5f)
              drawRect(
                color = Color(0xFF24576B).copy(alpha = 0.62f),
                topLeft = ugHubTL,
                size = Size(ugHubBR.x - ugHubTL.x, ugHubBR.y - ugHubTL.y),
              )
              drawRect(
                color = Color(0xFF26F7D8),
                topLeft = ugHubTL,
                size = Size(ugHubBR.x - ugHubTL.x, ugHubBR.y - ugHubTL.y),
                style = Stroke(width = 2.0f),
              )
              drawCircle(Color(0xFF00E5FF), radius = 5.5f, center = toScreen(12.0f, 12.0f))
              drawCircle(Color(0xFFFFAB40), radius = 4.2f, center = toScreen(12.0f, 6.0f))
              drawCircle(Color(0xFFFFAB40), radius = 4.2f, center = toScreen(12.0f, 18.0f))
            }

            // 5. Water Zones
            for (wi in 0 until sim.waterZones.size) {
              val wz = sim.waterZones.getOrNull(wi) ?: continue
              if (!inView(wz.x, wz.y, 1.5f)) continue
              val tl = toScreen(wz.x - wz.rx, wz.y - wz.ry)
              val br = toScreen(wz.x + wz.rx, wz.y + wz.ry)
              drawOval(
                color = wz.accentColor.copy(alpha = 0.28f * surfaceMapAlpha),
                topLeft = tl,
                size = Size((br.x - tl.x).coerceAtLeast(3f), (br.y - tl.y).coerceAtLeast(3f)),
              )
              drawOval(
                color = wz.accentColor.copy(alpha = 0.65f * surfaceMapAlpha),
                topLeft = tl,
                size = Size((br.x - tl.x).coerceAtLeast(3f), (br.y - tl.y).coerceAtLeast(3f)),
                style = Stroke(width = 1.2f),
              )
            }

            // 6. All 30 Building Structure Footprints
            for (bi in 0 until sim.buildings.size) {
              val b = sim.buildings.getOrNull(bi) ?: continue
              if (!inView(b.x + b.width * 0.5f, b.y + b.height * 0.5f, 1.0f)) continue
              val tl = toScreen(b.x, b.y)
              val br = toScreen(b.x + b.width, b.y + b.height)
              val bw = (br.x - tl.x).coerceAtLeast(3.5f)
              val bh = (br.y - tl.y).coerceAtLeast(3.0f)
              val activeHere = !isUgMap && !isSkyMap && (b.id == sim.hudInsideBuildingId || b.id == sim.rooftopBuildingId)
              val bCol = if (b.explored) safeExfilColor else b.accentColor
              drawRect(color = Color(0xFF091224).copy(alpha = 0.78f * surfaceMapAlpha), topLeft = tl, size = Size(bw, bh))
              drawRect(color = bCol.copy(alpha = (if (activeHere) 0.65f else 0.34f) * surfaceMapAlpha), topLeft = tl, size = Size(bw, bh))
              drawRect(color = bCol.copy(alpha = 0.94f * surfaceMapAlpha), topLeft = tl, size = Size(bw, bh), style = Stroke(width = if (activeHere) 2.2f else 1.4f))
              if (surfaceMapAlpha > 0.25f) {
                // Doorway notch
                val dA = toScreen(b.x + b.width * 0.35f, b.y + b.height)
                val dB = toScreen(b.x + b.width * 0.65f, b.y + b.height)
                drawLine(Color(0xFFFFD54F).copy(alpha = surfaceMapAlpha), dA, dB, strokeWidth = 1.8f)
              }
            }

            // Base Citadel Keep
            if (inView(sim.baseX, sim.baseY, 1.0f)) {
              val tl = toScreen(sim.baseX - 0.24f, sim.baseY - 0.24f)
              val br = toScreen(sim.baseX + 0.24f, sim.baseY + 0.24f)
              drawRect(Color(0xFF38BDF8).copy(alpha = 0.45f * surfaceMapAlpha), topLeft = tl, size = Size((br.x - tl.x).coerceAtLeast(5f), (br.y - tl.y).coerceAtLeast(5f)))
              drawRect(Color(0xFF38BDF8).copy(alpha = surfaceMapAlpha), topLeft = tl, size = Size((br.x - tl.x).coerceAtLeast(5f), (br.y - tl.y).coerceAtLeast(5f)), style = Stroke(width = 1.8f))
            }

            // Sky Platforms Layer on interactive map
            val skyMapAlpha = when {
              isSkyMap -> 1.0f
              isUgMap -> 0.14f
              else -> 0.55f
            }
            for (pi in 0 until sim.skyPlatforms.size) {
              val sp = sim.skyPlatforms.getOrNull(pi) ?: continue
              if (!inView(sp.x + sp.width * 0.5f, sp.y + sp.height * 0.5f, 1.5f)) continue
              val tl = toScreen(sp.x, sp.y)
              val br = toScreen(sp.x + sp.width, sp.y + sp.height)
              val sw = (br.x - tl.x).coerceAtLeast(4f)
              val sh = (br.y - tl.y).coerceAtLeast(4f)
              val isCur = sp.id == sim.skyPlatformId
              drawRect(color = sp.accentColor.copy(alpha = (if (isCur) 0.42f else 0.20f) * skyMapAlpha), topLeft = tl, size = Size(sw, sh))
              drawRect(
                color = sp.accentColor.copy(alpha = (if (isCur) 0.98f else 0.78f) * skyMapAlpha),
                topLeft = tl,
                size = Size(sw, sh),
                style = Stroke(width = if (isCur || isSkyMap) 2.2f else 1.4f, pathEffect = if (isSkyMap) null else PathEffect.dashPathEffect(floatArrayOf(6f, 4f))),
              )
            }
            for (li in 0 until sim.skyLadders.size) {
              val sl = sim.skyLadders.getOrNull(li) ?: continue
              if (!inView(sl.x, sl.y, 0.5f)) continue
              val p = toScreen(sl.x, sl.y)
              drawCircle(Color(0xFF0A101C).copy(alpha = skyMapAlpha.coerceAtLeast(0.35f)), radius = 4.5f, center = p)
              drawCircle(Color(0xFFFFD54F).copy(alpha = skyMapAlpha.coerceAtLeast(0.35f)), radius = 3.5f, center = p)
              drawCircle(Color.White.copy(alpha = skyMapAlpha.coerceAtLeast(0.35f)), radius = 1.6f, center = p)
            }

            // 7. Structure Prop landmarks
            for (pi in 0 until sim.structureProps.size) {
              val prop = sim.structureProps.getOrNull(pi) ?: continue
              if (!inView(prop.x, prop.y, 0.5f)) continue
              val p = toScreen(prop.x, prop.y)
              drawCircle(prop.accentColor.copy(alpha = 0.55f * surfaceMapAlpha), radius = 2.0f, center = p)
            }

            // 8. Ziplines
            for (zi in 0 until sim.zipLines.size) {
              val z = sim.zipLines.getOrNull(zi) ?: continue
              val p1 = toScreen(z.x1, z.y1)
              val p2 = toScreen(z.x2, z.y2)
              drawLine(z.accentColor.copy(alpha = 0.68f * surfaceMapAlpha), p1, p2, strokeWidth = 1.6f)
              drawCircle(z.accentColor.copy(alpha = surfaceMapAlpha), radius = 2.6f, center = p1)
              drawCircle(z.accentColor.copy(alpha = surfaceMapAlpha), radius = 2.6f, center = p2)
            }

            // 9. Underground Entrances/Exits, Camps, Stations, Portals, Teleporters, Crates, Vehicles & Turrets
            for (ui in 0 until sim.undergroundPortals.size) {
              val ug = sim.undergroundPortals.getOrNull(ui) ?: continue
              if (!inView(ug.x, ug.y, 0.5f)) continue
              val pt = toScreen(ug.x, ug.y)
              val uCol = if (sim.isUnderground) Color(0xFF00E676) else ug.accentColor
              drawRect(Color(0xFF060D1A), topLeft = Offset(pt.x - 4.2f, pt.y - 4.2f), size = Size(8.4f, 8.4f))
              drawRect(uCol, topLeft = Offset(pt.x - 4.2f, pt.y - 4.2f), size = Size(8.4f, 8.4f), style = Stroke(width = 1.6f))
              drawCircle(uCol, radius = 1.6f, center = pt)
            }
            for (ci in 0 until sim.restCamps.size) {
              val camp = sim.restCamps.getOrNull(ci) ?: continue
              if (!inView(camp.x, camp.y, 0.5f)) continue
              drawCircle(safeExfilColor, radius = 4.2f, center = toScreen(camp.x, camp.y), style = Stroke(width = 1.6f))
            }
            for (si in 0 until sim.worldStations.size) {
              val st = sim.worldStations.getOrNull(si) ?: continue
              if (!inView(st.x, st.y, 0.5f)) continue
              val pt = toScreen(st.x, st.y)
              if (st.kind == ArenaStationKind.MYSTERY_BOX) {
                mapPathScratch.reset()
                mapPathScratch.moveTo(pt.x, pt.y - 4.5f)
                mapPathScratch.lineTo(pt.x + 4.5f, pt.y)
                mapPathScratch.lineTo(pt.x, pt.y + 4.5f)
                mapPathScratch.lineTo(pt.x - 4.5f, pt.y)
                mapPathScratch.close()
                drawPath(mapPathScratch, color = Color(0xFFFFD54F))
              } else {
                drawCircle(st.kind.color, radius = 3.0f, center = pt)
              }
            }
            for (pi in 0 until sim.portals.size) {
              val pr = sim.portals.getOrNull(pi) ?: continue
              if (!inView(pr.x, pr.y, 0.5f)) continue
              drawCircle(Color(0xFFE040FB), radius = 3.5f, center = toScreen(pr.x, pr.y), style = Stroke(width = 1.5f))
            }
            for (ti in 0 until sim.teleporters.size) {
              val tp = sim.teleporters.getOrNull(ti) ?: continue
              if (!inView(tp.x, tp.y, 0.5f)) continue
              drawCircle(tp.accentColor, radius = 2.8f, center = toScreen(tp.x, tp.y))
            }
            for (li in 0 until sim.lootCrates.size) {
              val cr = sim.lootCrates.getOrNull(li) ?: continue
              if (!cr.opened && inView(cr.x, cr.y, 0.5f)) {
                drawCircle(Color(cr.rarity.colorHex), radius = 2.4f, center = toScreen(cr.x, cr.y))
              }
            }
            for (tuIdx in 0 until sim.transitUnits.size) {
              val tu = sim.transitUnits.getOrNull(tuIdx) ?: continue
              val tx = tu.currentX()
              val ty = tu.currentY()
              if (inView(tx, ty, 0.5f)) {
                drawCircle(tu.accentColor, radius = 3.4f, center = toScreen(tx, ty))
              }
            }
            for (pvi in 0 until sim.worldParkedVehicles.size) {
              val pv = sim.worldParkedVehicles.getOrNull(pvi) ?: continue
              if (inView(pv.x, pv.y, 0.5f)) {
                val p = toScreen(pv.x, pv.y)
                drawRect(Color(pv.spec.accentHex), topLeft = Offset(p.x - 2.5f, p.y - 2.5f), size = Size(5f, 5f))
              }
            }

            // 10. Hostiles & Bosses
            for (hi in 0 until sim.hostiles.size) {
              val e = sim.hostiles.getOrNull(hi) ?: continue
              if (!inView(e.x, e.y, 0.5f)) continue
              drawCircle(
                color = if (e.isBoss) bossColor else hostileColor,
                radius = if (e.isBoss) 4.8f else 2.2f,
                center = toScreen(e.x, e.y),
              )
            }

            // 11. Active Waypoint Pin + dashed route line
            val pPt = toScreen(sim.playerX, sim.playerY)
            if (waypoint != null) {
              val wPt = toScreen(waypoint.x, waypoint.y)
              drawLine(
                color = Color(0xFFFFD54F).copy(alpha = 0.72f),
                start = pPt,
                end = wPt,
                strokeWidth = 1.8f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f)),
              )
              drawCircle(Color(0xFFFFD54F).copy(alpha = 0.30f), radius = 9f, center = wPt)
              drawCircle(Color(0xFFFFD54F), radius = 4.2f, center = wPt)
            }

            // 12. Player Position, Look Cone & Directional Chevron
            val yaw = sim.effectiveCameraYawRad()
            val coneLen = 22f
            mapPathScratch.reset()
            mapPathScratch.moveTo(pPt.x, pPt.y)
            mapPathScratch.lineTo(pPt.x + cos(yaw - 0.42f) * coneLen, pPt.y + sin(yaw - 0.42f) * coneLen)
            mapPathScratch.lineTo(pPt.x + cos(yaw + 0.42f) * coneLen, pPt.y + sin(yaw + 0.42f) * coneLen)
            mapPathScratch.close()
            drawPath(mapPathScratch, color = accentColor.copy(alpha = 0.28f))

            drawCircle(Color.Black, radius = 6.5f, center = pPt)
            drawCircle(accentColor, radius = 5.0f, center = pPt)
            val tip = Offset(pPt.x + cos(yaw) * 8.5f, pPt.y + sin(yaw) * 8.5f)
            drawLine(Color.White, pPt, tip, strokeWidth = 2.2f, cap = StrokeCap.Round)
          }
        }

        // Bottom Legend & Waypoint Distance Readout
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            SemiMapLegendChip(Color(0xFF00E676), "BLD")
            SemiMapLegendChip(Color(0xFF00E5FF), "BUNKER")
            SemiMapLegendChip(Color(0xFFFFD54F), "ZIP/BOX")
            SemiMapLegendChip(hostileColor, "FOE")
          }
          val pinText = if (waypoint != null) {
            val dist = sqrt((waypoint.x - sim.playerX) * (waypoint.x - sim.playerX) + (waypoint.y - sim.playerY) * (waypoint.y - sim.playerY))
            "PIN ${String.format(java.util.Locale.US, "%.1f", dist)}m"
          } else {
            "TAP MAP TO PIN"
          }
          Text(
            text = pinText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (waypoint != null) Color(0xFFFFD54F) else Color(0xFF94A3B8),
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun SemiMapLegendChip(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Box(
      modifier = Modifier
        .size(8.dp)
        .clip(CircleShape)
        .background(color),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = Color(0xFFE2E8F0),
      maxLines = 1,
    )
  }
}
