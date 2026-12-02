package com.example.ui.screens

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.example.data.local.CameraPerspective
import com.example.data.local.MultiCameraPreset
import com.example.data.local.RamGraphicsMode
import com.example.data.model.AreaAgeEra
import com.example.data.model.StuffedAnimalCatalog
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ceil
import kotlin.math.sin

@Volatile
var activeArenaRenderMode: com.example.data.local.ArenaRenderMode =
  com.example.data.local.ArenaRenderMode.PERSPECTIVE_3D

@Volatile
var activeCameraPerspective: CameraPerspective = CameraPerspective.THIRD_PERSON

@Volatile
var activeCameraPreset: MultiCameraPreset = MultiCameraPreset.PRIMARY

@Volatile
var activeCameraYawRad: Float = -PI.toFloat() * 0.5f

@Volatile
var activeCameraPitchBias: Float = 0f

@Volatile
var activeCameraZoomMult: Float = 1.0f

private fun activeHorizonRatio(): Float {
  val base = when (activeCameraPerspective) {
    CameraPerspective.FIRST_PERSON -> activeCameraPerspective.horizonRatio
    CameraPerspective.THIRD_PERSON -> activeCameraPerspective.horizonRatio * 0.65f + activeArenaRenderMode.horizonRatio * 0.35f
    CameraPerspective.TOP_DOWN -> activeCameraPerspective.horizonRatio * 0.72f + activeArenaRenderMode.horizonRatio * 0.28f
  }
  return (base + activeCameraPitchBias * 0.35f).coerceIn(0.05f, 0.45f)
}

private fun activePerspTilt(): Float {
  val base = when (activeCameraPerspective) {
    CameraPerspective.FIRST_PERSON -> activeCameraPerspective.pitchTilt
    CameraPerspective.THIRD_PERSON -> activeCameraPerspective.pitchTilt * 0.65f + activeArenaRenderMode.pitchTilt * 0.35f
    CameraPerspective.TOP_DOWN -> activeCameraPerspective.pitchTilt * 0.75f + activeArenaRenderMode.pitchTilt * 0.25f
  }
  return (base + activeCameraPitchBias * 0.60f).coerceIn(0.08f, 0.95f)
}

private fun activePerspYForeshorten(): Float = when (activeCameraPerspective) {
  CameraPerspective.FIRST_PERSON -> activeCameraPerspective.yForeshorten
  CameraPerspective.THIRD_PERSON -> activeCameraPerspective.yForeshorten * 0.65f + activeArenaRenderMode.yForeshorten * 0.35f
  CameraPerspective.TOP_DOWN -> activeCameraPerspective.yForeshorten * 0.75f + activeArenaRenderMode.yForeshorten * 0.25f
}

private fun activeExtrudeScale(): Float = when (activeCameraPerspective) {
  CameraPerspective.FIRST_PERSON -> activeCameraPerspective.extrudeScale
  CameraPerspective.THIRD_PERSON -> activeCameraPerspective.extrudeScale * 0.65f + activeArenaRenderMode.extrudeScale * 0.35f
  CameraPerspective.TOP_DOWN -> activeCameraPerspective.extrudeScale * 0.75f + activeArenaRenderMode.extrudeScale * 0.25f
}
private const val PERSP_Y_FORESHORTEN = 0.66f

private data class EnvironmentPalette(
  val skyZenith: Color,
  val skyHorizon: Color,
  val skylineFill: Color,
  val groundBase: Color,
  val groundTileAlt: Color,
  val roadSurface: Color,
  val roadCurb: Color,
  val laneStripe: Color,
  val wallBody: Color,
  val wallTrim: Color,
  val foliageBase: Color,
  val waterPool: Color,
  val foliageHighlight: Color,
)

private fun resolveEnvironmentPalette(
  worldId: String,
  areaId: String,
  skyThemeId: String,
  areaAgeEra: AreaAgeEra,
  effAccent: Color,
  hasFloorOverride: Boolean,
): EnvironmentPalette {
  val base = when {
    skyThemeId == "blood_moon" || worldId == "hellbreaker_citadel" || worldId == "mortal_kombat_onslaught" -> EnvironmentPalette(
      skyZenith = Color(0xFF1A070B),
      skyHorizon = Color(0xFF56151E),
      skylineFill = Color(0xFF280C12),
      groundBase = Color(0xFF241114),
      groundTileAlt = Color(0xFF2F171B),
      roadSurface = Color(0xFF392327),
      roadCurb = Color(0xFF5D3A3E),
      laneStripe = Color(0xFFFF8A65),
      wallBody = Color(0xFF311419),
      wallTrim = Color(0xFFFF5252),
      foliageBase = Color(0xFF4A2520),
      waterPool = Color(0xFF4B1218),
      foliageHighlight = Color(0xFFFF7043),
    )
    skyThemeId == "cryo_tundra" || areaId.contains("frozen") || areaId.contains("ice") -> EnvironmentPalette(
      skyZenith = Color(0xFF0A1D2B),
      skyHorizon = Color(0xFF1E526E),
      skylineFill = Color(0xFF113146),
      groundBase = Color(0xFF183142),
      groundTileAlt = Color(0xFF204055),
      roadSurface = Color(0xFF2B4659),
      roadCurb = Color(0xFF5985A0),
      laneStripe = Color(0xFFB3E5FC),
      wallBody = Color(0xFF1A3A4F),
      wallTrim = Color(0xFF4FC3F7),
      foliageBase = Color(0xFF1F5356),
      waterPool = Color(0xFF0E4A6D),
      foliageHighlight = Color(0xFF80DEEA),
    )
    skyThemeId == "golden_nexus" || worldId == "sector_star_wars_nexus" || areaId.contains("desert") || areaId.contains("dune") -> EnvironmentPalette(
      skyZenith = Color(0xFF1F1609),
      skyHorizon = Color(0xFF69481A),
      skylineFill = Color(0xFF382710),
      groundBase = Color(0xFF342716),
      groundTileAlt = Color(0xFF41311C),
      roadSurface = Color(0xFF4A3D2C),
      roadCurb = Color(0xFF7D6749),
      laneStripe = Color(0xFFFFD54F),
      wallBody = Color(0xFF3B2C1A),
      wallTrim = Color(0xFFFFCA28),
      foliageBase = Color(0xFF4B5E28),
      waterPool = Color(0xFF174E5A),
      foliageHighlight = Color(0xFF9CCC65),
    )
    worldId in setOf("stark_orbital", "aegis_starblade", "ship_of_heroes_apotheosis", "dead_space_ishimura") -> EnvironmentPalette(
      skyZenith = Color(0xFF091224),
      skyHorizon = Color(0xFF1C3559),
      skylineFill = Color(0xFF10223C),
      groundBase = Color(0xFF162234),
      groundTileAlt = Color(0xFF1E2D43),
      roadSurface = Color(0xFF26354C),
      roadCurb = Color(0xFF4A6282),
      laneStripe = Color(0xFF40C4FF),
      wallBody = Color(0xFF1B2B44),
      wallTrim = Color(0xFF00E5FF),
      foliageBase = Color(0xFF1B4F4A),
      waterPool = Color(0xFF0A4366),
      foliageHighlight = Color(0xFF4DD0E1),
    )
    worldId in setOf("h1z1_outbreak", "marvel_multiverse_alliance", "mr_crossover_nexus") || areaAgeEra == AreaAgeEra.ANCIENT -> EnvironmentPalette(
      skyZenith = Color(0xFF0C1E17),
      skyHorizon = Color(0xFF224F3B),
      skylineFill = Color(0xFF143125),
      groundBase = Color(0xFF1B2E22),
      groundTileAlt = Color(0xFF243B2C),
      roadSurface = Color(0xFF333936),
      roadCurb = Color(0xFF5D6A62),
      laneStripe = Color(0xFFE6EE9C),
      wallBody = Color(0xFF22372A),
      wallTrim = Color(0xFF69F0AE),
      foliageBase = Color(0xFF245930),
      waterPool = Color(0xFF0E4954),
      foliageHighlight = Color(0xFF66BB6A),
    )
    worldId in setOf("blacklight_conduit", "chrono_vault", "campaign_origins") || skyThemeId == "neon_void" -> EnvironmentPalette(
      skyZenith = Color(0xFF110C26),
      skyHorizon = Color(0xFF33215E),
      skylineFill = Color(0xFF1E143D),
      groundBase = Color(0xFF1B1933),
      groundTileAlt = Color(0xFF232142),
      roadSurface = Color(0xFF2A2B45),
      roadCurb = Color(0xFF54527A),
      laneStripe = Color(0xFFB388FF),
      wallBody = Color(0xFF252044),
      wallTrim = Color(0xFF7C4DFF),
      foliageBase = Color(0xFF224B4A),
      waterPool = Color(0xFF143E6B),
      foliageHighlight = Color(0xFF4DD0E1),
    )
    else -> EnvironmentPalette( // Urban metropolis (Sector Zero, Gotham/Arkham, Spiderverse, Empire City, GTA4)
      skyZenith = Color(0xFF0D1422),
      skyHorizon = Color(0xFF263854),
      skylineFill = Color(0xFF142033),
      groundBase = Color(0xFF1E2736),
      groundTileAlt = Color(0xFF263144),
      roadSurface = Color(0xFF2D333E),
      roadCurb = Color(0xFF566070),
      laneStripe = Color(0xFFFFD54F),
      wallBody = Color(0xFF202B3D),
      wallTrim = Color(0xFF64B5F6),
      foliageBase = Color(0xFF255034),
      waterPool = Color(0xFF0E4568),
      foliageHighlight = Color(0xFF4CAF50),
    )
  }

  val eraAdjusted = when (areaAgeEra) {
    AreaAgeEra.MATURE -> base.copy(
      skyHorizon = lerp(base.skyHorizon, Color(0xFF7C5A2C), 0.24f),
      groundBase = lerp(base.groundBase, Color(0xFF362D1F), 0.20f),
      groundTileAlt = lerp(base.groundTileAlt, Color(0xFF443928), 0.20f),
    )
    AreaAgeEra.ANCIENT -> base.copy(
      skyHorizon = lerp(base.skyHorizon, Color(0xFF1D5E48), 0.24f),
      groundBase = lerp(base.groundBase, Color(0xFF1C352B), 0.22f),
      groundTileAlt = lerp(base.groundTileAlt, Color(0xFF254437), 0.22f),
    )
    AreaAgeEra.YOUNG -> base
  }

  val accentBlendStrength = if (hasFloorOverride) 0.26f else 0.14f
  return eraAdjusted.copy(
    skyHorizon = lerp(eraAdjusted.skyHorizon, effAccent, accentBlendStrength * 1.15f),
    groundBase = lerp(eraAdjusted.groundBase, effAccent, accentBlendStrength * 0.45f),
    groundTileAlt = lerp(eraAdjusted.groundTileAlt, effAccent, accentBlendStrength * 0.65f),
    roadCurb = lerp(eraAdjusted.roadCurb, effAccent, accentBlendStrength * 0.6f),
    wallTrim = lerp(eraAdjusted.wallTrim, effAccent, 0.55f),
  )
}

@Volatile
var activeArenaZoomScale: Float = 1.0f

@Volatile
var activeArenaResolutionScale: Float = 1.0f

fun currentWorldViewZoom(): Float {
  val modeBase = activeArenaRenderMode.cameraFovZoom * 0.45f + activeCameraPerspective.cameraFovZoom * 0.55f
  val resScale = if (activeArenaZoomScale.isFinite()) activeArenaZoomScale else 1.0f
  val rigZoom = if (activeCameraZoomMult.isFinite()) activeCameraZoomMult else 1.0f
  return (modeBase * resScale * rigZoom).coerceIn(0.62f, 1.85f)
}

fun canvasDensityScale(w: Float, h: Float): Float {
  val shortSide = minOf(w, h).coerceAtLeast(1f)
  val viewportScale = (shortSide / 560f).coerceIn(0.95f, 3.40f)
  val modeScale = if (activeArenaResolutionScale.isFinite()) activeArenaResolutionScale.coerceIn(0.90f, 1.60f) else 1.0f
  return (viewportScale * modeScale).coerceIn(0.90f, 3.80f)
}

fun worldAxisPx(w: Float, h: Float): Float {
  val groundH = (h * (1f - activeHorizonRatio())).coerceAtLeast(1f)
  return minOf(w * 1.02f, groundH * 1.24f).coerceAtLeast(1f)
}

private fun effectiveCameraYawRad(): Float =
  if (activeCameraPerspective == CameraPerspective.TOP_DOWN) {
    -PI.toFloat() * 0.5f
  } else {
    activeCameraYawRad + activeCameraPreset.yawDeltaDeg * (PI.toFloat() / 180f)
  }

private fun cameraRelativeCoords(wx: Float, wy: Float, camX: Float, camY: Float): Pair<Float, Float> {
  val yaw = effectiveCameraYawRad()
  val focusX = camX + 0.5f
  val focusY = camY + 0.5f
  val dx = wx - focusX
  val dy = wy - focusY
  val cosY = cos(yaw)
  val sinY = sin(yaw)
  val camFwd = dx * cosY + dy * sinY
  val camRight = -dx * sinY + dy * cosY
  return Pair(camRight, camFwd)
}

fun isBehindFirstPersonCamera(wx: Float, wy: Float, camX: Float, camY: Float, margin: Float = -0.22f): Boolean {
  if (activeCameraPerspective != CameraPerspective.FIRST_PERSON) return false
  val (_, camFwd) = cameraRelativeCoords(wx, wy, camX, camY)
  return camFwd < margin
}

fun perspectiveScaleForRelY(relY: Float): Float =
  (0.80f + (relY - 0.5f) * activePerspTilt()).coerceIn(0.36f, 1.48f)

fun perspectiveScaleForRelY(relY: Float, w: Float, h: Float): Float =
  perspectiveScaleForRelY(relY) * canvasDensityScale(w, h)

fun worldToPerspectiveScreen(
  wx: Float,
  wy: Float,
  camX: Float,
  camY: Float,
  w: Float,
  h: Float,
): Offset {
  val zoom = currentWorldViewZoom()
  val horizonPx = h * activeHorizonRatio()
  val groundH = (h - horizonPx).coerceAtLeast(1f)
  val axis = worldAxisPx(w, h)
  if (activeCameraPerspective == CameraPerspective.FIRST_PERSON) {
    val (camRight, camFwd) = cameraRelativeCoords(wx, wy, camX, camY)
    val safeDist = (camFwd + 0.22f).coerceAtLeast(0.06f)
    val sx = w * 0.5f + (camRight / safeDist) * axis * 0.42f * zoom
    val sy = horizonPx + (groundH * 0.14f * zoom) / safeDist
    return Offset(sx, sy)
  }
  val (camRight, camFwd) = cameraRelativeCoords(wx, wy, camX, camY)
  val shoulder = if (activeCameraPerspective == CameraPerspective.THIRD_PERSON) activeCameraPreset.shoulderOffset else 0f
  val relX = 0.5f + camRight - shoulder
  val relY = 0.5f - camFwd
  val depthScale = perspectiveScaleForRelY(relY)
  val sx = w * 0.5f + (relX - 0.5f) * axis * depthScale * zoom
  val sy = horizonPx + groundH * 0.5f + (relY - 0.5f) * (axis * activePerspYForeshorten()) * depthScale * zoom
  return Offset(sx, sy)
}

fun world3dToScreen(
  wx: Float,
  wy: Float,
  wz: Float,
  camX: Float,
  camY: Float,
  w: Float,
  h: Float,
): Offset {
  val base = worldToPerspectiveScreen(wx, wy, camX, camY, w, h)
  if (wz == 0f) return base
  val axis = worldAxisPx(w, h)
  val zoom = currentWorldViewZoom()
  val ext = activeExtrudeScale()
  val (camRight, camFwd) = cameraRelativeCoords(wx, wy, camX, camY)
  val depthScale = if (activeCameraPerspective == CameraPerspective.FIRST_PERSON) {
    val safeDist = (camFwd + 0.22f).coerceAtLeast(0.08f)
    (0.55f / safeDist).coerceIn(0.24f, 2.25f)
  } else {
    val relY = 0.5f - camFwd
    perspectiveScaleForRelY(relY)
  }
  val liftPx = wz * axis * 0.34f * depthScale * zoom * ext
  val convergeX = (w * 0.5f - base.x) * (wz * 0.055f * ext).coerceIn(-0.22f, 0.22f)
  return Offset(base.x + convergeX, base.y - liftPx)
}

fun screenToWorldCoords(
  px: Float,
  py: Float,
  camX: Float,
  camY: Float,
  w: Float,
  h: Float,
): Pair<Float, Float> {
  val zoom = currentWorldViewZoom()
  val horizonPx = h * activeHorizonRatio()
  val groundH = (h - horizonPx).coerceAtLeast(1f)
  val axis = worldAxisPx(w, h)
  val yaw = effectiveCameraYawRad()
  val cosY = cos(yaw)
  val sinY = sin(yaw)
  val focusX = camX + 0.5f
  val focusY = camY + 0.5f

  if (activeCameraPerspective == CameraPerspective.FIRST_PERSON) {
    val denomY = (py - horizonPx).coerceAtLeast(groundH * 0.04f)
    val safeDist = ((groundH * 0.14f * zoom) / denomY).coerceIn(0.10f, 12.0f)
    val camFwd = safeDist - 0.22f
    val camRight = ((px - w * 0.5f) / (axis * 0.42f * zoom).coerceAtLeast(1f)) * safeDist
    val wx = focusX + camFwd * cosY - camRight * sinY
    val wy = focusY + camFwd * sinY + camRight * cosY
    return Pair(wx, wy)
  }

  val normY = (py - (horizonPx + groundH * 0.5f)) / (axis * activePerspYForeshorten()).coerceAtLeast(1f)
  var relY = 0.5f + normY / zoom
  for (it in 0..3) {
    val ds = perspectiveScaleForRelY(relY)
    relY = 0.5f + normY / (ds * zoom).coerceAtLeast(0.20f)
  }
  val ds = perspectiveScaleForRelY(relY).coerceAtLeast(0.22f)
  val relX = 0.5f + (px - w * 0.5f) / (axis * ds * zoom).coerceAtLeast(1f)
  val shoulder = if (activeCameraPerspective == CameraPerspective.THIRD_PERSON) activeCameraPreset.shoulderOffset else 0f
  val camRight = relX - 0.5f + shoulder
  val camFwd = 0.5f - relY
  val wx = focusX + camFwd * cosY - camRight * sinY
  val wy = focusY + camFwd * sinY + camRight * cosY
  return Pair(wx, wy)
}

class ArenaBackdropCache {
  private data class CachedEntry(
    val bgBrush: Brush,
    val skyBrush: Brush,
  )

  private val lruCache = object : LinkedHashMap<String, CachedEntry>(16, 0.75f, true) {}
  private var maxCacheEntries: Int = 4

  fun configure(ramShaderCacheEnabled: Boolean, ramBudgetMb: Int) {
    val target = when {
      !ramShaderCacheEnabled -> 0
      ramBudgetMb >= 768 -> 16
      ramBudgetMb >= 512 -> 8
      ramBudgetMb >= 256 -> 4
      else -> 2
    }
    maxCacheEntries = target
    while (lruCache.size > maxCacheEntries && lruCache.isNotEmpty()) {
      val firstKey = lruCache.keys.firstOrNull() ?: break
      lruCache.remove(firstKey)
    }
  }

  private fun getOrBuild(
    worldId: String,
    skyThemeId: String,
    areaAgeEra: AreaAgeEra,
    w: Float,
    h: Float,
    areaId: String,
    floorAccentHex: Long,
  ): CachedEntry {
    val safeW = if (w.isFinite()) w.coerceAtLeast(1f) else 1f
    val safeH = if (h.isFinite()) h.coerceAtLeast(1f) else 1f
    val horizonY = activeHorizonRatio()
    val key = "$worldId|$areaId|$skyThemeId|${areaAgeEra.name}|$floorAccentHex|${activeArenaRenderMode.id}|${activeCameraPerspective.id}|${activeCameraPreset.id}|${safeW.toInt()}x${safeH.toInt()}"
    if (maxCacheEntries > 0) {
      lruCache[key]?.let { return it }
    }
    val overrideColor = if (floorAccentHex != 0L) Color(floorAccentHex.toULong()) else topTintFor(worldId, skyThemeId, areaAgeEra)
    val env = resolveEnvironmentPalette(
      worldId = worldId,
      areaId = areaId,
      skyThemeId = skyThemeId,
      areaAgeEra = areaAgeEra,
      effAccent = overrideColor,
      hasFloorOverride = floorAccentHex != 0L,
    )
    val bgBrush = Brush.verticalGradient(
      colors = listOf(env.skyHorizon.copy(alpha = 0.95f), env.groundTileAlt, env.groundBase),
      startY = (safeH * horizonY).coerceAtLeast(10f),
      endY = safeH,
    )
    val skyBrush = Brush.verticalGradient(
      colors = listOf(env.skyZenith, env.skyHorizon),
      startY = 0f,
      endY = (safeH * horizonY).coerceAtLeast(10f),
    )
    val entry = CachedEntry(bgBrush, skyBrush)
    if (maxCacheEntries > 0) {
      lruCache[key] = entry
      while (lruCache.size > maxCacheEntries && lruCache.isNotEmpty()) {
        val firstKey = lruCache.keys.firstOrNull() ?: break
        lruCache.remove(firstKey)
      }
    }
    return entry
  }

  fun brushFor(
    worldId: String,
    skyThemeId: String,
    areaAgeEra: AreaAgeEra,
    w: Float,
    h: Float,
    areaId: String = "",
    floorAccentHex: Long = 0L,
  ): Brush = getOrBuild(worldId, skyThemeId, areaAgeEra, w, h, areaId, floorAccentHex).bgBrush

  fun skyBrushFor(
    worldId: String,
    skyThemeId: String,
    areaAgeEra: AreaAgeEra,
    w: Float,
    h: Float,
    areaId: String = "",
    floorAccentHex: Long = 0L,
  ): Brush = getOrBuild(worldId, skyThemeId, areaAgeEra, w, h, areaId, floorAccentHex).skyBrush

  private fun topTintFor(worldId: String, skyThemeId: String, areaAgeEra: AreaAgeEra): Color = when (skyThemeId) {
    "blood_moon" -> Color(0xFF7B242E)
    "cryo_tundra" -> Color(0xFF2980B9)
    "golden_nexus" -> Color(0xFF9E7B2F)
    "neon_void" -> Color(0xFF673AB7)
    else -> when (areaAgeEra) {
      AreaAgeEra.MATURE -> Color(0xFF8C6D32)
      AreaAgeEra.ANCIENT -> Color(0xFF257A5C)
      AreaAgeEra.YOUNG -> when (worldId) {
        "sector_zero" -> Color(0xFF2D6A9E)
        "blacklight_conduit" -> Color(0xFF5E35B1)
        "hellbreaker_citadel" -> Color(0xFF8E2424)
        "chrono_vault" -> Color(0xFF2856A3)
        "gotham_arkham" -> Color(0xFF32466B)
        "spiderverse_queens" -> Color(0xFF7A284B)
        "stark_orbital" -> Color(0xFF2874A6)
        "empire_city_infamous" -> Color(0xFF1F789E)
        "ship_of_heroes_apotheosis" -> Color(0xFF51338A)
        "mr_crossover_nexus" -> Color(0xFF237D68)
        "campaign_origins" -> Color(0xFF474285)
        "sector_star_wars_nexus" -> Color(0xFF8A672C)
        "mortal_kombat_onslaught" -> Color(0xFF872531)
        "dead_space_ishimura" -> Color(0xFF1D627E)
        "h1z1_outbreak" -> Color(0xFF3E7541)
        "marvel_multiverse_alliance" -> Color(0xFF267D56)
        else -> Color(0xFF2E5C8A)
      }
    }
  }
}

fun DrawScope.drawWorldArenaBackdrop(
  worldId: String,
  accentColor: Color,
  secondaryColor: Color,
  elapsedTicks: Long,
  chevronsLocked: Int,
  overdriveActive: Boolean,
  backdropCache: ArenaBackdropCache? = null,
  stationReady: Boolean = false,
  showTacticalGrid: Boolean = true,
  reduceMotion: Boolean = false,
  reduceFlashes: Boolean = false,
  highContrast: Boolean = false,
  lowGraphics: Boolean = false,
  skyThemeId: String = "default_sector",
  gridStyleId: String = "tactical_square",
  floorAccentOverride: Color? = null,
  camX: Float = ARENA_CENTER - 0.5f,
  camY: Float = ARENA_CENTER - 0.5f,
  areaAgeEra: AreaAgeEra = AreaAgeEra.YOUNG,
  areaId: String = "",
  ramGraphicsMode: RamGraphicsMode = RamGraphicsMode.BALANCED,
  ramGraphicsBudgetMb: Int = 256,
  ramShaderCacheEnabled: Boolean = true,
  animTimeTicks: Double = elapsedTicks.toDouble(),
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return
  backdropCache?.configure(ramShaderCacheEnabled, ramGraphicsBudgetMb)
  fun backdropRad(rate: Float, offset: Float = 0f): Float {
    val tau = 2.0 * PI
    val raw = (animTimeTicks * rate.toDouble() + offset.toDouble()) % tau
    return (if (raw < 0.0) raw + tau else raw).toFloat()
  }
  val horizonY = h * activeHorizonRatio()
  val is3dMode = activeArenaRenderMode != com.example.data.local.ArenaRenderMode.TACTICAL_2_5D
  val pulse = if (reduceMotion || reduceFlashes) 0.35f else (sin(backdropRad(0.06f)) + 1f) * 0.5f
  val effAccent = floorAccentOverride ?: accentColor
  val envPalette = resolveEnvironmentPalette(
    worldId = worldId,
    areaId = areaId,
    skyThemeId = skyThemeId,
    areaAgeEra = areaAgeEra,
    effAccent = effAccent,
    hasFloorOverride = floorAccentOverride != null,
  )
  val outerFrontier = (camX + 0.5f) < 0f || (camX + 0.5f) > ARENA_WORLD_SIZE || (camY + 0.5f) < 0f || (camY + 0.5f) > ARENA_WORLD_SIZE
  val floorHexLong = floorAccentOverride?.value?.toLong() ?: 0L

  if (highContrast) {
    drawRect(color = Color(0xFF020307))
  } else {
    val bgBrush = backdropCache?.brushFor(worldId, skyThemeId, areaAgeEra, w, h, areaId, floorHexLong)
      ?: Brush.verticalGradient(
        colors = listOf(envPalette.skyHorizon, envPalette.groundTileAlt, envPalette.groundBase),
        startY = horizonY,
        endY = h,
      )
    drawRect(brush = bgBrush)

    // 3D Atmospheric Horizon Dome & Extruded Parallax Skyline Silhouettes
    val skyBrush = backdropCache?.skyBrushFor(worldId, skyThemeId, areaAgeEra, w, h, areaId, floorHexLong)
      ?: Brush.verticalGradient(listOf(envPalette.skyZenith, envPalette.skyHorizon), startY = 0f, endY = horizonY)
    drawRect(brush = skyBrush, topLeft = Offset.Zero, size = Size(w, horizonY))

    if (!lowGraphics) {
      val yawShift = (effectiveCameraYawRad() + PI.toFloat() * 0.5f) * (w * 0.38f)
      val parallaxShift = (((camX * 28f) + yawShift) % w)
      val silColor = envPalette.skylineFill
      val sideColor = lerp(envPalette.skylineFill, Color.Black, 0.35f)
      val rimColor = lerp(envPalette.skyHorizon, if (outerFrontier) Color(0xFFE040FB) else effAccent, 0.45f).copy(alpha = 0.62f)
      val towerCount = when (ramGraphicsMode) {
        RamGraphicsMode.LOW_RAM_BOOST -> 6
        RamGraphicsMode.BALANCED -> 14
        RamGraphicsMode.HIGH_RAM_DETAIL -> 18
        RamGraphicsMode.MAX_RAM_ULTRA -> 22
      }
      // Atmospheric volumetric sun/moon disc & clouds
      val sunX = (w * 0.72f - (camX * 8f) - yawShift * 0.25f).coerceIn(w * 0.12f, w * 0.88f)
      if (ramGraphicsMode == RamGraphicsMode.HIGH_RAM_DETAIL || ramGraphicsMode == RamGraphicsMode.MAX_RAM_ULTRA) {
        drawCircle(envPalette.skyHorizon.copy(alpha = 0.35f + pulse * 0.08f), radius = horizonY * 0.72f, center = Offset(sunX, horizonY * 0.56f))
      }
      drawCircle(lerp(envPalette.skyHorizon, effAccent, 0.45f).copy(alpha = 0.32f + pulse * 0.10f), radius = horizonY * 0.42f, center = Offset(sunX, horizonY * 0.52f))
      for (tIdx in 0 until towerCount) {
        val bx = ((tIdx * (w / 10f) - parallaxShift + w * 2f) % (w * 1.4f)) - w * 0.2f
        val towerW = (w * 0.058f) + ((tIdx % 3) * w * 0.022f)
        val towerH = horizonY * (0.30f + ((tIdx * 37) % 58) / 100f)
        drawRect(silColor, topLeft = Offset(bx, horizonY - towerH), size = Size(towerW, towerH))
        if (is3dMode) {
          val sideW = (towerW * 0.34f).coerceAtLeast(5f)
          val skewY = (towerH * 0.12f).coerceAtMost(10f)
          val sidePath = Path().apply {
            moveTo(bx + towerW, horizonY - towerH)
            lineTo(bx + towerW + sideW, horizonY - towerH + skewY)
            lineTo(bx + towerW + sideW, horizonY)
            lineTo(bx + towerW, horizonY)
            close()
          }
          drawPath(sidePath, color = sideColor)
          // Lit 3D skyscraper window bands
          if (tIdx % 2 == 0) {
            drawRect(rimColor.copy(alpha = 0.28f), topLeft = Offset(bx + towerW * 0.2f, horizonY - towerH * 0.75f), size = Size(towerW * 0.6f, 2f))
            drawRect(rimColor.copy(alpha = 0.24f), topLeft = Offset(bx + towerW * 0.2f, horizonY - towerH * 0.45f), size = Size(towerW * 0.6f, 2f))
          }
        }
        drawRect(rimColor, topLeft = Offset(bx, horizonY - towerH), size = Size(towerW, 2.5f))
      }
    }
    drawLine(lerp(envPalette.skyHorizon, effAccent, 0.45f).copy(alpha = 0.80f), Offset(0f, horizonY), Offset(w, horizonY), strokeWidth = 2.8f)
    if (is3dMode) {
      drawRect(
        brush = Brush.verticalGradient(
          colors = listOf(envPalette.skyHorizon.copy(alpha = 0.32f), Color.Transparent),
          startY = horizonY,
          endY = horizonY + h * 0.14f,
        ),
        topLeft = Offset(0f, horizonY),
        size = Size(w, h * 0.14f),
      )
    }
  }

  // Visible 2.5D Projected Ground Terrain Tiles (covers visible world with tangible paved slabs & texture)
  if (!highContrast) {
    val tileStep = if (lowGraphics || ramGraphicsMode == RamGraphicsMode.LOW_RAM_BOOST) 2 else 1
    val padBack = if (activeCameraPerspective == CameraPerspective.TOP_DOWN) 1.2f else 2.2f
    val minTX = floor((camX - padBack).toDouble()).toInt().coerceAtLeast(0)
    val maxTX = ceil((camX + 1.0f + padBack).toDouble()).toInt().coerceAtMost(ARENA_WORLD_SIZE.toInt() - tileStep)
    val minTY = floor((camY - padBack).toDouble()).toInt().coerceAtLeast(0)
    val maxTY = ceil((camY + 1.0f + padBack).toDouble()).toInt().coerceAtMost(ARENA_WORLD_SIZE.toInt() - tileStep)
    for (ty in minTY..maxTY step tileStep) {
      for (tx in minTX..maxTX step tileStep) {
        if (isBehindFirstPersonCamera(tx + tileStep * 0.5f, ty + tileStep * 0.5f, camX, camY, margin = -0.8f)) continue
        val tl = worldToPerspectiveScreen(tx.toFloat(), ty.toFloat(), camX, camY, w, h)
        val tr = worldToPerspectiveScreen((tx + tileStep).toFloat(), ty.toFloat(), camX, camY, w, h)
        val br = worldToPerspectiveScreen((tx + tileStep).toFloat(), (ty + tileStep).toFloat(), camX, camY, w, h)
        val bl = worldToPerspectiveScreen(tx.toFloat(), (ty + tileStep).toFloat(), camX, camY, w, h)
        if (maxOf(tl.y, tr.y, br.y, bl.y) < horizonY) continue
        if (minOf(tl.y, tr.y, br.y, bl.y) > h + 60f) continue
        val tilePath = Path().apply {
          moveTo(tl.x, tl.y.coerceAtLeast(horizonY))
          lineTo(tr.x, tr.y.coerceAtLeast(horizonY))
          lineTo(br.x, br.y.coerceAtLeast(horizonY))
          lineTo(bl.x, bl.y.coerceAtLeast(horizonY))
          close()
        }
        val checker = ((tx / tileStep) + (ty / tileStep)) % 2 == 0
        val slabCol = if (checker) envPalette.groundBase else envPalette.groundTileAlt
        drawPath(tilePath, color = slabCol.copy(alpha = 0.88f))
        if (!lowGraphics) {
          drawPath(tilePath, color = envPalette.roadCurb.copy(alpha = 0.22f), style = Stroke(width = 1.2f))
        }
      }
    }
  }

  // Full 2.5D Perspective Road & Boulevard Network (Sidewalks, Curbs, Asphalt/Causeways, Lane Dividers, Crosswalks & Roundabout)
  if (!lowGraphics) {
    val isAbyssMap = areaId.contains("abyss")
    val isUrbanRoadWorld = !isAbyssMap && (worldId in setOf(
      "sector_zero",
      "spiderverse_queens",
      "empire_city_infamous",
      "blacklight_conduit",
      "campaign_origins",
      "mr_crossover_nexus",
      "gotham_arkham",
      "h1z1_outbreak",
      "marvel_multiverse_alliance",
    ) || areaId.contains("gta4") || areaId.contains("superman") || areaId.contains("arkham"))
    val isOrbitalDeckWorld = worldId in setOf(
      "stark_orbital",
      "aegis_starblade",
      "ship_of_heroes_apotheosis",
      "dead_space_ishimura",
    )
    val roadCol = envPalette.roadSurface.copy(alpha = 0.94f)
    val curbCol = envPalette.roadCurb.copy(alpha = 0.88f)
    val dashCol = if (outerFrontier) Color(0xFFE040FB).copy(alpha = 0.72f) else envPalette.laneStripe.copy(alpha = 0.75f)

    fun drawPerspectiveRoadStrip(x1: Float, y1: Float, x2: Float, y2: Float, halfW: Float, curbPad: Float, vertical: Boolean) {
      val c1 = if (vertical) worldToPerspectiveScreen(x1 - halfW - curbPad, y1, camX, camY, w, h) else worldToPerspectiveScreen(x1, y1 - halfW - curbPad, camX, camY, w, h)
      val c2 = if (vertical) worldToPerspectiveScreen(x1 + halfW + curbPad, y1, camX, camY, w, h) else worldToPerspectiveScreen(x2, y1 - halfW - curbPad, camX, camY, w, h)
      val c3 = if (vertical) worldToPerspectiveScreen(x2 + halfW + curbPad, y2, camX, camY, w, h) else worldToPerspectiveScreen(x2, y2 + halfW + curbPad, camX, camY, w, h)
      val c4 = if (vertical) worldToPerspectiveScreen(x2 - halfW - curbPad, y2, camX, camY, w, h) else worldToPerspectiveScreen(x1, y2 + halfW + curbPad, camX, camY, w, h)
      if (maxOf(c1.y, c2.y, c3.y, c4.y) < horizonY - 12f || minOf(c1.y, c2.y, c3.y, c4.y) > h + 40f) return
      if (maxOf(c1.x, c2.x, c3.x, c4.x) < -80f || minOf(c1.x, c2.x, c3.x, c4.x) > w + 80f) return
      val curbPath = Path().apply {
        moveTo(c1.x, c1.y.coerceAtLeast(horizonY))
        lineTo(c2.x, c2.y.coerceAtLeast(horizonY))
        lineTo(c3.x, c3.y.coerceAtLeast(horizonY))
        lineTo(c4.x, c4.y.coerceAtLeast(horizonY))
        close()
      }
      drawPath(curbPath, color = curbCol)

      val r1 = if (vertical) worldToPerspectiveScreen(x1 - halfW, y1, camX, camY, w, h) else worldToPerspectiveScreen(x1, y1 - halfW, camX, camY, w, h)
      val r2 = if (vertical) worldToPerspectiveScreen(x1 + halfW, y1, camX, camY, w, h) else worldToPerspectiveScreen(x2, y1 - halfW, camX, camY, w, h)
      val r3 = if (vertical) worldToPerspectiveScreen(x2 + halfW, y2, camX, camY, w, h) else worldToPerspectiveScreen(x2, y2 + halfW, camX, camY, w, h)
      val r4 = if (vertical) worldToPerspectiveScreen(x2 - halfW, y2, camX, camY, w, h) else worldToPerspectiveScreen(x1, y2 + halfW, camX, camY, w, h)
      val roadPath = Path().apply {
        moveTo(r1.x, r1.y.coerceAtLeast(horizonY))
        lineTo(r2.x, r2.y.coerceAtLeast(horizonY))
        lineTo(r3.x, r3.y.coerceAtLeast(horizonY))
        lineTo(r4.x, r4.y.coerceAtLeast(horizonY))
        close()
      }
      drawPath(roadPath, color = roadCol)
    }

    val yMinVis = (camY - 1.6f).coerceIn(0f, ARENA_WORLD_SIZE)
    val yMaxVis = (camY + 2.6f).coerceIn(0f, ARENA_WORLD_SIZE)
    val xMinVis = (camX - 1.8f).coerceIn(0f, ARENA_WORLD_SIZE)
    val xMaxVis = (camX + 2.8f).coerceIn(0f, ARENA_WORLD_SIZE)

    val roadLines = floatArrayOf(1.5f, 4.0f, 8.0f, ARENA_CENTER, 16.0f, 20.0f, 22.5f)
    for (rx in roadLines) {
      if (rx < xMinVis - 0.8f || rx > xMaxVis + 0.8f) continue
      val isMajor = (rx == 4.0f || rx == ARENA_CENTER || rx == 20.0f)
      val hw = if (isMajor) 0.24f else 0.14f
      val cPad = if (isMajor) 0.08f else 0.045f
      drawPerspectiveRoadStrip(rx, yMinVis, rx, yMaxVis, hw, cPad, vertical = true)
      val topP = worldToPerspectiveScreen(rx, yMinVis, camX, camY, w, h)
      val botP = worldToPerspectiveScreen(rx, yMaxVis, camX, camY, w, h)
      if (isUrbanRoadWorld) {
        drawLine(dashCol, Offset(topP.x, topP.y.coerceAtLeast(horizonY)), botP, strokeWidth = if (isMajor) 2.6f else 1.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f)))
      } else {
        drawLine(dashCol, Offset(topP.x, topP.y.coerceAtLeast(horizonY)), botP, strokeWidth = if (isMajor) 2.4f else 1.6f)
      }
    }
    for (ry in roadLines) {
      if (ry < yMinVis - 0.6f || ry > yMaxVis + 0.6f) continue
      val isMajor = (ry == 4.0f || ry == ARENA_CENTER || ry == 20.0f)
      val hw = if (isMajor) 0.22f else 0.13f
      val cPad = if (isMajor) 0.07f else 0.04f
      drawPerspectiveRoadStrip(xMinVis, ry, xMaxVis, ry, hw, cPad, vertical = false)
      val leftP = worldToPerspectiveScreen(xMinVis, ry, camX, camY, w, h)
      val rightP = worldToPerspectiveScreen(xMaxVis, ry, camX, camY, w, h)
      if (leftP.y >= horizonY - 12f || rightP.y >= horizonY - 12f) {
        if (isUrbanRoadWorld) {
          drawLine(dashCol, leftP, rightP, strokeWidth = if (isMajor) 2.4f else 1.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f)))
        } else {
          drawLine(dashCol, leftP, rightP, strokeWidth = if (isMajor) 2.2f else 1.5f)
        }
      }
    }
    // Crosswalk stripes at nearby major intersections + central plaza paving around (12, 12)
    val majorAxes = floatArrayOf(4.0f, 12.0f, 20.0f)
    for (ix in majorAxes) {
      if (kotlin.math.abs(ix - (camX + 0.5f)) > 1.8f) continue
      for (iy in majorAxes) {
        if (kotlin.math.abs(iy - (camY + 0.5f)) > 1.8f) continue
        val ip = worldToPerspectiveScreen(ix, iy, camX, camY, w, h)
        val iSc = perspectiveScaleForRelY(iy - camY, w, h)
        if (ip.y >= horizonY && ip.y <= h + 40f) {
          drawOval(
            color = roadCol,
            topLeft = Offset(ip.x - 42f * iSc, ip.y - 28f * iSc),
            size = Size(84f * iSc, 56f * iSc),
          )
          drawOval(
            color = curbCol,
            topLeft = Offset(ip.x - 42f * iSc, ip.y - 28f * iSc),
            size = Size(84f * iSc, 56f * iSc),
            style = Stroke(width = 3f * iSc),
          )
          if (isUrbanRoadWorld) {
            drawOval(
              color = Color.White.copy(alpha = 0.42f),
              topLeft = Offset(ip.x - 32f * iSc, ip.y - 21f * iSc),
              size = Size(64f * iSc, 42f * iSc),
              style = Stroke(width = 2.4f * iSc, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f * iSc, 7f * iSc))),
            )
          }
        }
      }
    }
  }

  // Foreshortened Perspective Tactical Sector Grid harmonized with ground
  if (showTacticalGrid && gridStyleId != "minimal_clean") {
    val stepWorld = when {
      lowGraphics || ramGraphicsMode == RamGraphicsMode.LOW_RAM_BOOST -> 0.50f
      gridStyleId == "hex_vault" -> 0.35f
      else -> 0.25f
    }
    val gridAlpha = if (overdriveActive && !reduceFlashes) 0.16f else 0.08f
    val gridColor = lerp(envPalette.roadCurb, if (outerFrontier) Color(0xFFE040FB) else effAccent, 0.35f).copy(alpha = gridAlpha)
    val startWX = ((camX - 0.35f) / stepWorld).toInt() * stepWorld
    val endWX = camX + 1.35f
    var wx = startWX
    while (wx <= endWX) {
      val pTop = worldToPerspectiveScreen(wx, camY - 0.10f, camX, camY, w, h)
      val pBot = worldToPerspectiveScreen(wx, camY + 1.15f, camX, camY, w, h)
      drawLine(gridColor, Offset(pTop.x, pTop.y.coerceAtLeast(horizonY)), pBot, strokeWidth = 1f)
      wx += stepWorld
    }
    val startWY = ((camY - 0.10f) / stepWorld).toInt() * stepWorld
    val endWY = camY + 1.15f
    var wy = startWY
    while (wy <= endWY) {
      val pLeft = worldToPerspectiveScreen(camX - 0.35f, wy, camX, camY, w, h)
      val pRight = worldToPerspectiveScreen(camX + 1.35f, wy, camX, camY, w, h)
      if (pLeft.y >= horizonY - 12f) {
        drawLine(gridColor, pLeft, pRight, strokeWidth = 1f)
      }
      wy += stepWorld
    }
  }

  // Fortified 24x24 Perimeter Border Wall harmonized with world architecture
  val outerWallGlow = (if (highContrast) Color.White else envPalette.wallTrim).copy(alpha = 0.28f + pulse * 0.12f)
  val outerWallCore = if (highContrast) Color(0xFFFFD54F) else envPalette.wallTrim
  fun drawPerimeterWallWithStructures(wx1: Float, wy1: Float, wx2: Float, wy2: Float, isHorizontal: Boolean) {
    val a = worldToPerspectiveScreen(wx1, wy1, camX, camY, w, h)
    val b = worldToPerspectiveScreen(wx2, wy2, camX, camY, w, h)
    if ((a.x < -140f && b.x < -140f) || (a.x > w + 140f && b.x > w + 140f)) return
    if ((a.y < -140f && b.y < -140f) || (a.y > h + 140f && b.y > h + 140f)) return
    drawLine(envPalette.wallBody, a, b, strokeWidth = 22f, cap = StrokeCap.Square)
    drawLine(outerWallGlow, a, b, strokeWidth = 12f, cap = StrokeCap.Square)
    drawLine(outerWallCore, a, b, strokeWidth = 3.5f, cap = StrokeCap.Square)
    if (!lowGraphics) {
      var step = 3.0f
      while (step < ARENA_WORLD_SIZE - 0.5f) {
        val bx = if (isHorizontal) step else wx1
        val by = if (isHorizontal) wy1 else step
        if (kotlin.math.abs(bx - (camX + 0.5f)) < 6.5f && kotlin.math.abs(by - (camY + 0.5f)) < 6.5f) {
          val p = worldToPerspectiveScreen(bx, by, camX, camY, w, h)
          val pScale = perspectiveScaleForRelY(by - camY, w, h)
          if (p.x in -60f..w + 60f && p.y in horizonY - 40f..h + 60f) {
            val bw = 20f * pScale
            val bh = 16f * pScale
            drawRoundRect(
              color = envPalette.wallBody,
              topLeft = Offset(p.x - bw * 0.5f, p.y - bh * 0.65f),
              size = Size(bw, bh),
              cornerRadius = CornerRadius(4f, 4f),
            )
            drawRoundRect(
              color = outerWallCore.copy(alpha = 0.85f),
              topLeft = Offset(p.x - bw * 0.5f, p.y - bh * 0.65f),
              size = Size(bw, bh),
              cornerRadius = CornerRadius(4f, 4f),
              style = Stroke(width = 2.2f * pScale),
            )
            drawLine(
              color = outerWallCore,
              start = Offset(p.x, p.y - bh * 0.5f),
              end = Offset(p.x, p.y - bh * 1.45f),
              strokeWidth = 3f * pScale,
            )
            drawCircle(
              color = Color(0xFFFFD54F).copy(alpha = 0.72f + pulse * 0.25f),
              radius = 3.8f * pScale,
              center = Offset(p.x, p.y - bh * 1.45f),
            )
          }
        }
        step += 3.0f
      }
    }
  }
  drawPerimeterWallWithStructures(0f, 0f, ARENA_WORLD_SIZE, 0f, isHorizontal = true)
  drawPerimeterWallWithStructures(0f, ARENA_WORLD_SIZE, ARENA_WORLD_SIZE, ARENA_WORLD_SIZE, isHorizontal = true)
  drawPerimeterWallWithStructures(0f, 0f, 0f, ARENA_WORLD_SIZE, isHorizontal = false)
  drawPerimeterWallWithStructures(ARENA_WORLD_SIZE, 0f, ARENA_WORLD_SIZE, ARENA_WORLD_SIZE, isHorizontal = false)
  val cornerWorlds = arrayOf(
    Pair(0f, 0f),
    Pair(ARENA_WORLD_SIZE, 0f),
    Pair(ARENA_WORLD_SIZE, ARENA_WORLD_SIZE),
    Pair(0f, ARENA_WORLD_SIZE),
  )
  cornerWorlds.forEachIndexed { cIdx, (cwx, cwy) ->
    val corner = worldToPerspectiveScreen(cwx, cwy, camX, camY, w, h)
    if (corner.x in -100f..w + 100f && corner.y in -100f..h + 100f) {
      val cScale = perspectiveScaleForRelY(cwy - camY, w, h)
      // Corner Citadel Watchtower + Rotating Searchlight Cone
      drawCircle(Color(0xFF101628), radius = 26f * cScale, center = corner)
      drawCircle(outerWallGlow, radius = 26f * cScale, center = corner, style = Stroke(width = 4f * cScale))
      drawCircle(outerWallCore, radius = 11f * cScale, center = corner)
      if (!lowGraphics) {
        val beamAng = backdropRad(0.025f, cIdx * 1.57f)
        val beamLen = 95f * cScale
        val beamPath = Path().apply {
          moveTo(corner.x, corner.y)
          lineTo(corner.x + cos(beamAng - 0.22f) * beamLen, corner.y + sin(beamAng - 0.22f) * beamLen * 0.72f)
          lineTo(corner.x + cos(beamAng + 0.22f) * beamLen, corner.y + sin(beamAng + 0.22f) * beamLen * 0.72f)
          close()
        }
        drawPath(beamPath, color = outerWallCore.copy(alpha = 0.14f + pulse * 0.08f))
      }
    }
  }

  // Center World Landmark projected in 2.5D
  val cCenter = worldToPerspectiveScreen(ARENA_CENTER, ARENA_CENTER, camX, camY, w, h)
  val cScale = perspectiveScaleForRelY(ARENA_CENTER - camY, w, h)
  val worldAxis = worldAxisPx(w, h) * currentWorldViewZoom()
  if (cCenter.x in -240f..w + 240f && cCenter.y in -240f..h + 240f) {
    when {
      areaId.contains("bank") || areaId.contains("vault") -> {
        val r = minOf(w, h) * 0.24f * cScale
        drawCircle(Color(0xFF0F172A), radius = r * 0.95f, center = cCenter)
        drawCircle(Color(0xFFFFD54F), radius = r * 0.95f, center = cCenter, style = Stroke(width = 6f * cScale))
        drawCircle(Color(0xFF00E5FF).copy(alpha = 0.5f + pulse * 0.3f), radius = r * 0.65f, center = cCenter, style = Stroke(width = 4f * cScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f))))
        for (sp in 0..7) {
          val ang = backdropRad(0.02f, sp * (PI.toFloat() / 4f))
          val spX = cCenter.x + cos(ang) * r * 0.8f
          val spY = cCenter.y + sin(ang) * r * 0.58f
          drawLine(Color(0xFFFFD54F), cCenter, Offset(spX, spY), strokeWidth = 3.5f * cScale)
          drawCircle(Color(0xFF00E5FF), radius = 6f * cScale, center = Offset(spX, spY))
        }
        drawCircle(Color(0xFF00E5FF).copy(alpha = 0.85f), radius = 18f * cScale, center = cCenter)
        drawCircle(Color.White, radius = 9f * cScale, center = cCenter)
        drawRect(Color(0xFFFFD54F), topLeft = Offset(cCenter.x - r * 0.7f, cCenter.y + r * 0.35f), size = Size(24f * cScale, 14f * cScale))
        drawRect(Color(0xFFFFD54F), topLeft = Offset(cCenter.x + r * 0.45f, cCenter.y + r * 0.35f), size = Size(24f * cScale, 14f * cScale))
      }
      areaId.contains("abyss") -> {
        val r = minOf(w, h) * 0.22f * cScale
        drawOval(Color(0xFFB388FF).copy(alpha = 0.24f + pulse * 0.16f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.65f), size = Size(r * 2f, r * 1.3f), style = Stroke(width = 5f * cScale))
        drawCircle(Color(0xFFFFAB40).copy(alpha = 0.72f), radius = r * 0.34f, center = cCenter, style = Stroke(width = 3f * cScale))
      }
      areaId.contains("gta4") -> {
        val r = minOf(w, h) * 0.21f * cScale
        drawOval(Color(0xFFFFAB40).copy(alpha = 0.24f + pulse * 0.14f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.62f), size = Size(r * 2f, r * 1.24f), style = Stroke(width = 4f * cScale))
        drawOval(Color(0xFF00E676).copy(alpha = 0.62f), topLeft = Offset(cCenter.x - r * 0.58f, cCenter.y - r * 0.36f), size = Size(r * 1.16f, r * 0.72f), style = Stroke(width = 3f * cScale))
      }
      areaId.contains("superman") -> {
        val r = minOf(w, h) * 0.22f * cScale
        drawOval(Color(0xFF2979FF).copy(alpha = 0.26f + pulse * 0.14f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.64f), size = Size(r * 2f, r * 1.28f), style = Stroke(width = 4.5f * cScale))
        drawOval(Color(0xFFFF3D71).copy(alpha = 0.72f), topLeft = Offset(cCenter.x - r * 0.52f, cCenter.y - r * 0.32f), size = Size(r * 1.04f, r * 0.64f), style = Stroke(width = 3.2f * cScale))
      }
      else -> when (worldId) {
      "chrono_vault" -> {
        val gateCenter = Offset(cCenter.x, cCenter.y - h * 0.12f * cScale)
        val gateRadius = minOf(w, h) * 0.16f * cScale
        val kawooshAlpha = if (chevronsLocked >= 7) 0.42f + pulse * 0.25f else 0.16f + pulse * 0.10f
        drawCircle(Color(0xFF448AFF).copy(alpha = kawooshAlpha), radius = gateRadius * 0.85f, center = gateCenter)
        drawCircle(Color(0xFF90A4AE), radius = gateRadius, center = gateCenter, style = Stroke(width = 7f * cScale))
        for (c in 0 until 7) {
          val angle = -PI.toFloat() * 0.5f + c * (2f * PI.toFloat() / 7f)
          val cp = Offset(gateCenter.x + cos(angle) * gateRadius, gateCenter.y + sin(angle) * gateRadius)
          drawCircle(
            color = if (c < chevronsLocked) Color(0xFFFFAB40) else Color(0xFF37474F),
            radius = (if (c < chevronsLocked) 7f else 4.5f) * cScale,
            center = cp,
          )
        }
      }
      "hellbreaker_citadel" -> {
        val r = minOf(w, h) * 0.22f * cScale
        drawOval(Color(0xFFFF3D00).copy(alpha = 0.20f + pulse * 0.12f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.65f), size = Size(r * 2f, r * 1.3f), style = Stroke(width = 6f * cScale))
        drawOval(Color(0xFFFFAB40).copy(alpha = 0.45f), topLeft = Offset(cCenter.x - r * 0.7f, cCenter.y - r * 0.45f), size = Size(r * 1.4f, r * 0.9f), style = Stroke(width = 2.5f))
      }
      "gotham_arkham" -> {
        val r = minOf(w, h) * 0.21f * cScale
        drawOval(Color(0xFFFFD54F).copy(alpha = 0.20f + pulse * 0.14f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.62f), size = Size(r * 2f, r * 1.24f))
        drawOval(Color(0xFFFFD54F).copy(alpha = 0.80f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.62f), size = Size(r * 2f, r * 1.24f), style = Stroke(width = 3.5f * cScale))
        drawOval(Color(0xFF080A12), topLeft = Offset(cCenter.x - r * 0.55f, cCenter.y - r * 0.24f), size = Size(r * 1.1f, r * 0.48f))
      }
      "spiderverse_queens" -> {
        val r = minOf(w, h) * 0.22f * cScale
        for (sp in 0 until 8) {
          val a = sp * (PI.toFloat() / 4f)
          drawLine(Color(0xFFE53935).copy(alpha = 0.55f), cCenter, Offset(cCenter.x + cos(a) * r, cCenter.y + sin(a) * r * 0.65f), strokeWidth = 2.4f * cScale)
        }
        drawOval(Color(0xFF2979FF).copy(alpha = 0.65f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.65f), size = Size(r * 2f, r * 1.3f), style = Stroke(width = 3f * cScale))
        drawOval(Color(0xFFE53935).copy(alpha = 0.72f), topLeft = Offset(cCenter.x - r * 0.5f, cCenter.y - r * 0.32f), size = Size(r, r * 0.64f), style = Stroke(width = 2.5f * cScale))
      }
      "stark_orbital" -> {
        val r = minOf(w, h) * 0.20f * cScale
        drawCircle(Color(0xFF00E5FF).copy(alpha = 0.24f + pulse * 0.16f), radius = r * 0.85f, center = cCenter)
        drawCircle(Color(0xFFFFD54F), radius = r, center = cCenter, style = Stroke(width = 4f * cScale))
        drawCircle(Color(0xFF00E5FF), radius = r * 0.55f, center = cCenter, style = Stroke(width = 3f * cScale))
      }
      "sector_zero" -> {
        val r = minOf(w, h) * 0.20f * cScale
        drawOval(Color(0xFFFF8F00).copy(alpha = 0.22f + pulse * 0.12f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.64f), size = Size(r * 2f, r * 1.28f), style = Stroke(width = 4f * cScale))
        drawLine(Color(0xFF00E5FF).copy(alpha = 0.65f), Offset(cCenter.x - r * 0.45f, cCenter.y - r * 0.28f), Offset(cCenter.x - r * 0.45f, cCenter.y + r * 0.28f), strokeWidth = 3f * cScale)
        drawLine(Color(0xFF00E5FF).copy(alpha = 0.65f), Offset(cCenter.x + r * 0.45f, cCenter.y - r * 0.28f), Offset(cCenter.x + r * 0.45f, cCenter.y + r * 0.28f), strokeWidth = 3f * cScale)
        drawLine(Color(0xFF00E5FF).copy(alpha = 0.65f), Offset(cCenter.x - r * 0.45f, cCenter.y), Offset(cCenter.x + r * 0.45f, cCenter.y), strokeWidth = 3f * cScale)
      }
      "blacklight_conduit" -> {
        val r = minOf(w, h) * 0.21f * cScale
        drawOval(Color(0xFFFF3D71).copy(alpha = 0.20f + pulse * 0.14f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.62f), size = Size(r * 2f, r * 1.24f), style = Stroke(width = 4f * cScale))
        drawOval(Color(0xFF7C4DFF).copy(alpha = 0.65f), topLeft = Offset(cCenter.x - r * 0.55f, cCenter.y - r * 0.35f), size = Size(r * 1.1f, r * 0.7f), style = Stroke(width = 3f * cScale))
      }
      "aegis_starblade" -> {
        val r = minOf(w, h) * 0.20f * cScale
        drawOval(Color(0xFF00E5FF).copy(alpha = 0.30f + pulse * 0.14f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.60f), size = Size(r * 2f, r * 1.20f), style = Stroke(width = 3.5f * cScale))
        drawLine(Color(0xFFE040FB).copy(alpha = 0.75f), Offset(cCenter.x - r * 0.65f, cCenter.y - r * 0.3f), Offset(cCenter.x + r * 0.65f, cCenter.y + r * 0.3f), strokeWidth = 3f * cScale)
        drawLine(Color(0xFF00E5FF).copy(alpha = 0.75f), Offset(cCenter.x + r * 0.65f, cCenter.y - r * 0.3f), Offset(cCenter.x - r * 0.65f, cCenter.y + r * 0.3f), strokeWidth = 3f * cScale)
      }
      "sector_star_wars_nexus" -> {
        val r = minOf(w, h) * 0.23f * cScale
        // Death Star Kyber Trench Ring + Twin Orbiting Suns
        drawOval(Color(0xFF40C4FF).copy(alpha = 0.28f + pulse * 0.14f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.64f), size = Size(r * 2f, r * 1.28f), style = Stroke(width = 4.5f * cScale))
        drawCircle(Color(0xFFFFD54F).copy(alpha = 0.75f), radius = 11f * cScale, center = Offset(cCenter.x - r * 0.45f, cCenter.y - r * 0.20f))
        drawCircle(Color(0xFFFF7043).copy(alpha = 0.75f), radius = 8f * cScale, center = Offset(cCenter.x + r * 0.48f, cCenter.y - r * 0.12f))
        drawCircle(Color(0xFF00E676).copy(alpha = 0.65f), radius = 14f * cScale, center = cCenter, style = Stroke(width = 3f * cScale))
      }
      "empire_city_infamous" -> {
        val r = minOf(w, h) * 0.23f * cScale
        // Rebuilt Empire City Drawing Plaza: emerald/cobalt/crimson monolith bases, orange DUP conduit puddles, teal arch & slotted blue rails
        drawOval(Color(0xFFFF6D00).copy(alpha = 0.24f + pulse * 0.14f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.62f), size = Size(r * 2f, r * 1.24f), style = Stroke(width = 4.5f * cScale))
        drawOval(Color(0xFF29B6F6).copy(alpha = 0.85f), topLeft = Offset(cCenter.x - r * 0.78f, cCenter.y - r * 0.48f), size = Size(r * 1.56f, r * 0.96f), style = Stroke(width = 3.5f * cScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f * cScale, 6f * cScale))))
        // Toxic Green Subway Canal Cross-Band
        drawLine(Color(0xFF76FF03).copy(alpha = 0.68f), Offset(cCenter.x - r * 0.88f, cCenter.y + r * 0.22f), Offset(cCenter.x + r * 0.88f, cCenter.y + r * 0.22f), strokeWidth = 5.5f * cScale, cap = StrokeCap.Round)
        // Emerald, Cobalt & Crimson monolith pillars at plaza perimeter
        val blockColors = listOf(Color(0xFF00C853), Color(0xFF2962FF), Color(0xFFD50000))
        blockColors.forEachIndexed { bIdx, bCol ->
          val ang = -PI.toFloat() * 0.75f + bIdx * 0.75f
          val px = cCenter.x + cos(ang) * r * 0.65f
          val py = cCenter.y + sin(ang) * r * 0.40f
          val bw = 16f * cScale
          val bh = 22f * cScale
          drawRect(bCol, topLeft = Offset(px - bw * 0.5f, py - bh), size = Size(bw, bh))
          drawRect(Color(0xFF00E5FF), topLeft = Offset(px - 2.5f * cScale, py - bh), size = Size(5f * cScale, bh))
          drawRect(Color(0xFF080D18), topLeft = Offset(px - bw * 0.5f, py - bh), size = Size(bw, bh), style = Stroke(width = 1.8f * cScale))
        }
        // Central glowing orange DUP conduit core + cyan ring
        drawCircle(Color(0xFFFF9100).copy(alpha = 0.35f + pulse * 0.2f), radius = 22f * cScale, center = cCenter)
        drawCircle(Color(0xFF00E5FF), radius = 13f * cScale, center = cCenter, style = Stroke(width = 2.8f * cScale))
      }
      "mortal_kombat_onslaught" -> {
        val r = minOf(w, h) * 0.23f * cScale
        // Rebuilt Indiana / Edenian Living Forest & Outworld Coliseum Ring
        drawOval(Color(0xFF00E676).copy(alpha = 0.24f + pulse * 0.14f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.62f), size = Size(r * 2f, r * 1.24f), style = Stroke(width = 4.5f * cScale))
        drawOval(Color(0xFFFF3D71).copy(alpha = 0.72f), topLeft = Offset(cCenter.x - r * 0.74f, cCenter.y - r * 0.46f), size = Size(r * 1.48f, r * 0.92f), style = Stroke(width = 3.2f * cScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f * cScale, 6f * cScale))))
        // Living Forest Rooted Trees + Glowing Sentinel Eyes
        for (treeIdx in -1..1) {
          val tx = cCenter.x + treeIdx * r * 0.58f
          val ty = cCenter.y - r * 0.14f
          drawLine(Color(0xFF4E342E), Offset(tx, ty + 6f * cScale), Offset(tx, ty - 16f * cScale), strokeWidth = 4.5f * cScale, cap = StrokeCap.Round)
          drawCircle(Color(0xFF1B5E20), radius = 11f * cScale, center = Offset(tx, ty - 20f * cScale))
          drawCircle(Color(0xFFFFD54F), radius = 1.8f * cScale, center = Offset(tx - 3f * cScale, ty - 10f * cScale))
          drawCircle(Color(0xFFFFD54F), radius = 1.8f * cScale, center = Offset(tx + 3f * cScale, ty - 10f * cScale))
        }
        drawCircle(Color(0xFF00E676).copy(alpha = 0.35f + pulse * 0.18f), radius = 19f * cScale, center = cCenter)
        drawCircle(Color(0xFFFFD54F), radius = 10f * cScale, center = cCenter, style = Stroke(width = 2.6f * cScale))
      }
      "ship_of_heroes_apotheosis" -> {
        val r = minOf(w, h) * 0.22f * cScale
        drawOval(Color(0xFFE040FB).copy(alpha = 0.22f + pulse * 0.14f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.65f), size = Size(r * 2f, r * 1.3f), style = Stroke(width = 4f * cScale))
        drawCircle(Color(0xFF00E5FF).copy(alpha = 0.55f), radius = r * 0.35f, center = cCenter, style = Stroke(width = 3f * cScale))
      }
      "campaign_origins", "mr_crossover_nexus" -> {
        val r = minOf(w, h) * 0.24f * cScale
        drawOval(Color(0xFFFFD54F).copy(alpha = 0.24f + pulse * 0.16f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.65f), size = Size(r * 2f, r * 1.3f), style = Stroke(width = 5f * cScale))
        drawOval(Color(0xFF00E5FF).copy(alpha = 0.42f), topLeft = Offset(cCenter.x - r * 0.72f, cCenter.y - r * 0.46f), size = Size(r * 1.44f, r * 0.92f), style = Stroke(width = 3f))
        drawCircle(Color(0xFF00E676).copy(alpha = if (stationReady) 0.55f else 0.28f), radius = 16f * cScale, center = cCenter)
      }
      else -> {
        val r = minOf(w, h) * 0.18f * cScale
        drawOval(effAccent.copy(alpha = 0.22f + pulse * 0.12f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.65f), size = Size(r * 2f, r * 1.3f), style = Stroke(width = 3.5f * cScale))
        drawCircle(secondaryColor.copy(alpha = if (stationReady) 0.36f else 0.2f), radius = 14f * cScale, center = cCenter)
      }
    }
    }
    if (areaId.startsWith("area_bo3_")) {
      val rBo3 = minOf(w, h) * 0.27f * cScale
      drawOval(
        color = Color(0xFF00E676).copy(alpha = 0.36f + pulse * 0.18f),
        topLeft = Offset(cCenter.x - rBo3, cCenter.y - rBo3 * 0.64f),
        size = Size(rBo3 * 2f, rBo3 * 1.28f),
        style = Stroke(width = 3f * cScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))),
      )
    } else if (areaId.startsWith("area_col_custom_")) {
      val rCol = minOf(w, h) * 0.27f * cScale
      drawOval(
        color = effAccent.copy(alpha = 0.42f + pulse * 0.18f),
        topLeft = Offset(cCenter.x - rCol, cCenter.y - rCol * 0.64f),
        size = Size(rCol * 2f, rCol * 1.28f),
        style = Stroke(width = 3f * cScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 8f))),
      )
    }
  }
}

fun DrawScope.drawSectionBiomesAndBorders(
  sim: ArenaSimState,
  camX: Float,
  camY: Float,
  highContrast: Boolean,
  lowGraphics: Boolean,
  glowOn: Boolean,
  pulse: Float,
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return
  val horizonY = h * activeHorizonRatio()

  val envPal = resolveEnvironmentPalette(
    worldId = sim.world.id,
    areaId = sim.progression.activeAreaId,
    skyThemeId = sim.progression.levelCustom.skyThemeId,
    areaAgeEra = sim.progression.areaState().currentEra,
    effAccent = Color(sim.progression.levelCustom.floorAccentHex),
    hasFloorOverride = true,
  )

  // 1. Render distinct 8x8 Section Biomes harmonized softly into the environment ground
  for (i in 0 until sim.mapSections.size) {
    val sec = sim.mapSections.getOrNull(i) ?: continue
    val pCenter = worldToPerspectiveScreen(sec.centerX, sec.centerY, camX, camY, w, h)
    // Skip sections completely far outside camera view
    if (kotlin.math.abs(sec.centerX - camX) > 10.5f || kotlin.math.abs(sec.centerY - camY) > 10.5f) continue

    val tl = worldToPerspectiveScreen(sec.minX, sec.minY, camX, camY, w, h)
    val tr = worldToPerspectiveScreen(sec.maxX, sec.minY, camX, camY, w, h)
    val br = worldToPerspectiveScreen(sec.maxX, sec.maxY, camX, camY, w, h)
    val bl = worldToPerspectiveScreen(sec.minX, sec.maxY, camX, camY, w, h)
    val quad = Path().apply {
      moveTo(tl.x, tl.y.coerceAtLeast(horizonY))
      lineTo(tr.x, tr.y.coerceAtLeast(horizonY))
      lineTo(br.x, br.y.coerceAtLeast(horizonY))
      lineTo(bl.x, bl.y.coerceAtLeast(horizonY))
      close()
    }
    val harmonizedTint = lerp(envPal.groundBase, Color(sec.groundTintHex), 0.35f)
    val groundTint = if (highContrast) Color(0xFF060812) else harmonizedTint.copy(alpha = 0.24f)
    drawPath(quad, color = groundTint)

    val secAccent = lerp(envPal.wallTrim, Color(sec.accentHex), 0.55f)
    if (!lowGraphics && pCenter.x in -220f..w + 220f && pCenter.y in horizonY - 120f..h + 220f) {
      val sScale = perspectiveScaleForRelY(sec.centerY - camY, w, h)
      val r = minOf(w, h) * 0.19f * perspectiveScaleForRelY(sec.centerY - camY)
      when (sec.floorStyle) {
        SectionFloorStyle.CRYO -> {
          val tipOffset = Offset(pCenter.x, pCenter.y - r * 1.8f)
          val baseRect = Size(r * 0.9f, r * 0.7f)
          drawRect(Color(0xFF06283D), topLeft = Offset(pCenter.x - baseRect.width * 0.5f, pCenter.y - baseRect.height * 0.5f), size = baseRect)
          val iceSpire = Path().apply {
            moveTo(pCenter.x - baseRect.width * 0.5f, pCenter.y)
            lineTo(pCenter.x + baseRect.width * 0.5f, pCenter.y)
            lineTo(tipOffset.x, tipOffset.y)
            close()
          }
          drawPath(iceSpire, color = Color(0xFF00E5FF).copy(alpha = 0.45f + pulse * 0.15f))
          drawPath(iceSpire, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 3f * sScale))
          drawCircle(Color(0xFFFFD54F).copy(alpha = 0.8f + pulse * 0.2f), radius = 5f * sScale, center = tipOffset)
        }
        SectionFloorStyle.FOUNDRY -> {
          val towerRect = Size(r * 1.1f, r * 1.4f)
          val topCenter = Offset(pCenter.x, pCenter.y - r * 1.3f)
          drawRect(Color(0xFF160A06), topLeft = Offset(pCenter.x - towerRect.width * 0.5f, pCenter.y - towerRect.height * 0.6f), size = towerRect)
          drawRect(Color(0xFFFF5722).copy(alpha = 0.85f), topLeft = Offset(pCenter.x - towerRect.width * 0.5f, pCenter.y - towerRect.height * 0.6f), size = towerRect, style = Stroke(width = 3f * sScale))
          drawOval(Color(0xFFFFAB40).copy(alpha = 0.75f + pulse * 0.25f), topLeft = Offset(pCenter.x - r * 0.5f, pCenter.y - r * 0.2f), size = Size(r, r * 0.4f))
          drawLine(Color(0xFF37474F), topCenter, Offset(topCenter.x, topCenter.y - r * 0.5f), strokeWidth = 8f * sScale)
          drawCircle(Color(0xFFFFD54F).copy(alpha = 0.9f), radius = 6f * sScale, center = Offset(topCenter.x, topCenter.y - r * 0.5f))
        }
        SectionFloorStyle.BIO -> {
          val bulbCenter = Offset(pCenter.x, pCenter.y - r * 0.8f)
          drawCircle(Color(0xFF1B2E05).copy(alpha = 0.85f), radius = r * 0.55f, center = bulbCenter)
          drawCircle(Color(0xFF76FF03).copy(alpha = 0.75f + pulse * 0.25f), radius = r * 0.55f, center = bulbCenter, style = Stroke(width = 3.5f * sScale))
          for (tendril in 0..4) {
            val ang = tendril * 1.2f
            val endPoint = Offset(pCenter.x + cos(ang) * r * 1.1f, pCenter.y + sin(ang) * r * 0.6f)
            drawLine(Color(0xFF00E676).copy(alpha = 0.8f), bulbCenter, endPoint, strokeWidth = 4f * sScale, cap = StrokeCap.Round)
            drawCircle(Color(0xFFCCFF90), radius = 4f * sScale, center = endPoint)
          }
        }
        SectionFloorStyle.SOLAR -> {
          drawCircle(Color(0xFFFF8F00).copy(alpha = 0.25f + pulse * 0.15f), radius = r * 0.9f, center = pCenter)
          drawCircle(Color(0xFFFFD54F).copy(alpha = 0.9f), radius = r * 0.85f, center = pCenter, style = Stroke(width = 4f * sScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f))))
          drawCircle(Color(0xFF00E5FF).copy(alpha = 0.85f), radius = r * 0.4f, center = pCenter, style = Stroke(width = 3f * sScale))
          drawLine(Color(0xFFFFD54F), Offset(pCenter.x, pCenter.y - r * 0.7f), Offset(pCenter.x, pCenter.y - r * 1.6f), strokeWidth = 4f * sScale)
          drawCircle(Color.White, radius = 5.5f * sScale, center = Offset(pCenter.x, pCenter.y - r * 1.6f))
        }
        SectionFloorStyle.CRYPT -> {
          val tombRect = Size(r * 1.2f, r * 0.8f)
          drawRect(Color(0xFF0A120E), topLeft = Offset(pCenter.x - tombRect.width * 0.5f, pCenter.y - tombRect.height * 0.6f), size = tombRect)
          drawRect(Color(0xFF00E676).copy(alpha = 0.8f), topLeft = Offset(pCenter.x - tombRect.width * 0.5f, pCenter.y - tombRect.height * 0.6f), size = tombRect, style = Stroke(width = 3f * sScale))
          drawLine(Color(0xFF00E676), Offset(pCenter.x, pCenter.y - r * 1.1f), Offset(pCenter.x, pCenter.y), strokeWidth = 5f * sScale)
          drawLine(Color(0xFF00E676), Offset(pCenter.x - r * 0.35f, pCenter.y - r * 0.7f), Offset(pCenter.x + r * 0.35f, pCenter.y - r * 0.7f), strokeWidth = 4f * sScale)
          drawCircle(Color(0xFFFF3D71).copy(alpha = 0.85f + pulse * 0.2f), radius = 6f * sScale, center = Offset(pCenter.x, pCenter.y - r * 1.1f))
        }
        SectionFloorStyle.VOID -> {
          val ringR = r * 0.75f
          drawCircle(Color(0xFF14082B), radius = ringR, center = pCenter)
          drawCircle(Color(0xFF9C27B0).copy(alpha = 0.85f + pulse * 0.2f), radius = ringR, center = pCenter, style = Stroke(width = 4.5f * sScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f))))
          drawCircle(Color(0xFF00E5FF).copy(alpha = 0.9f), radius = ringR * 0.45f, center = pCenter)
          for (shard in 0..3) {
            val a = sim.animRad(0.03f, shard * 1.57f)
            val sp = Offset(pCenter.x + cos(a) * ringR * 1.25f, pCenter.y + sin(a) * ringR * 0.75f)
            drawRect(Color(0xFFE040FB), topLeft = Offset(sp.x - 4f, sp.y - 4f), size = Size(8f, 8f))
          }
        }
        SectionFloorStyle.URBAN -> {
          val bldgRect = Size(r * 1.3f, r * 1.6f)
          drawRect(Color(0xFF0B1329), topLeft = Offset(pCenter.x - bldgRect.width * 0.5f, pCenter.y - bldgRect.height * 0.7f), size = bldgRect)
          drawRect(Color(0xFFFFD54F).copy(alpha = 0.85f), topLeft = Offset(pCenter.x - bldgRect.width * 0.5f, pCenter.y - bldgRect.height * 0.7f), size = bldgRect, style = Stroke(width = 3f * sScale))
          for (wx in -1..1) {
            for (wy in -2..1) {
              drawRect(
                Color(0xFFFFD54F).copy(alpha = if ((wx + wy + (sim.simTimeTicks / 30.0).toInt()) % 2 == 0) 0.85f else 0.3f),
                topLeft = Offset(pCenter.x + wx * 12f * sScale - 4f, pCenter.y + wy * 14f * sScale - 6f),
                size = Size(8f * sScale, 10f * sScale),
              )
            }
          }
        }
        SectionFloorStyle.NEON -> {
          val pyrPath = Path().apply {
            moveTo(pCenter.x, pCenter.y - r * 1.5f)
            lineTo(pCenter.x + r * 0.75f, pCenter.y)
            lineTo(pCenter.x - r * 0.75f, pCenter.y)
            close()
          }
          drawPath(pyrPath, color = Color(0xFF240A38))
          drawPath(pyrPath, color = Color(0xFFFF3D71).copy(alpha = 0.9f), style = Stroke(width = 3.5f * sScale))
          drawLine(Color(0xFFFF3D71), Offset(pCenter.x, pCenter.y - r * 1.5f), Offset(pCenter.x, pCenter.y - r * 2.5f), strokeWidth = 5f * sScale)
          drawCircle(Color.White, radius = 6f * sScale, center = Offset(pCenter.x, pCenter.y - r * 2.5f))
        }
        else -> {
          val colRect = Size(r * 0.9f, r * 1.3f)
          drawRect(Color(0xFF0A192F), topLeft = Offset(pCenter.x - colRect.width * 0.5f, pCenter.y - colRect.height * 0.6f), size = colRect)
          drawRect(Color(0xFF00E5FF).copy(alpha = 0.85f), topLeft = Offset(pCenter.x - colRect.width * 0.5f, pCenter.y - colRect.height * 0.6f), size = colRect, style = Stroke(width = 3f * sScale))
          drawCircle(Color(0xFF00E5FF).copy(alpha = 0.9f), radius = 8f * sScale, center = Offset(pCenter.x, pCenter.y - colRect.height * 0.6f))
        }
      }
    }
  }

  // 1b. Rivers, Pools & Flooded Water Zones
  val worldAxis = worldAxisPx(w, h) * currentWorldViewZoom()
  val resScale = canvasDensityScale(w, h)
  for (i in 0 until sim.waterZones.size) {
    val wz = sim.waterZones.getOrNull(i) ?: continue
    val wp = worldToPerspectiveScreen(wz.x, wz.y, camX, camY, w, h)
    val depthOnly = perspectiveScaleForRelY(wz.y - camY)
    val scale = depthOnly * resScale
    val rx = wz.rx * worldAxis * depthOnly
    val ry = wz.ry * worldAxis * depthOnly * PERSP_Y_FORESHORTEN
    if (wp.x + rx < -60f || wp.x - rx > w + 60f || wp.y + ry < -60f || wp.y - ry > h + 60f) continue
    drawOval(
      color = lerp(envPal.waterPool, wz.accentColor, 0.25f).copy(alpha = 0.78f),
      topLeft = Offset(wp.x - rx, wp.y - ry),
      size = Size(rx * 2f, ry * 2f),
    )
    drawOval(
      color = wz.accentColor.copy(alpha = 0.28f + pulse * 0.14f),
      topLeft = Offset(wp.x - rx * 0.88f, wp.y - ry * 0.86f),
      size = Size(rx * 1.76f, ry * 1.72f),
    )
    drawOval(
      color = envPal.roadCurb.copy(alpha = 0.85f),
      topLeft = Offset(wp.x - rx, wp.y - ry),
      size = Size(rx * 2f, ry * 2f),
      style = Stroke(width = 3.0f * scale),
    )
    if (!lowGraphics) {
      val waveShift = sim.animCycle01(0.05f) * 10f * scale
      for (rIdx in -1..1) {
        val wyOff = wp.y + rIdx * ry * 0.38f
        drawLine(
          color = Color(0xFFB3E5FC).copy(alpha = 0.55f),
          start = Offset(wp.x - rx * 0.45f + waveShift, wyOff),
          end = Offset(wp.x + rx * 0.35f + waveShift, wyOff),
          strokeWidth = 2.2f * scale,
          cap = StrokeCap.Round,
        )
      }
    }
  }

  // 1c. Atmospheric Lamps & Sweeping Searchlight Cones
  for (i in 0 until sim.lightNodes.size) {
    val ln = sim.lightNodes.getOrNull(i) ?: continue
    val lp = worldToPerspectiveScreen(ln.x, ln.y, camX, camY, w, h)
    val depthOnly = perspectiveScaleForRelY(ln.y - camY)
    val scale = depthOnly * resScale
    val radPx = ln.radius * worldAxis * depthOnly
    if (lp.x + radPx < -80f || lp.x - radPx > w + 80f || lp.y + radPx < -80f || lp.y - radPx > h + 80f) continue
    if (glowOn) {
      drawOval(
        color = ln.color.copy(alpha = 0.16f + pulse * 0.08f),
        topLeft = Offset(lp.x - radPx, lp.y - radPx * PERSP_Y_FORESHORTEN),
        size = Size(radPx * 2f, radPx * 2f * PERSP_Y_FORESHORTEN),
      )
    }
    if (ln.isSearchlight && !lowGraphics) {
      val sweepAng = sim.animRad(0.03f, i * 1.1f)
      val tip = Offset(lp.x + cos(sweepAng) * radPx * 1.15f, lp.y + sin(sweepAng) * radPx * 0.78f)
      val beamPath = Path().apply {
        moveTo(lp.x, lp.y - 36f * scale)
        lineTo(tip.x - 16f * scale, tip.y + 10f * scale)
        lineTo(tip.x + 16f * scale, tip.y - 10f * scale)
        close()
      }
      drawPath(beamPath, color = ln.color.copy(alpha = 0.18f + pulse * 0.08f))
    }
    drawLine(Color(0xFF05070C), Offset(lp.x, lp.y), Offset(lp.x, lp.y - 34f * scale), strokeWidth = 6.5f * scale, cap = StrokeCap.Round)
    drawLine(Color(0xFF455A64), Offset(lp.x, lp.y), Offset(lp.x, lp.y - 34f * scale), strokeWidth = 3.5f * scale, cap = StrokeCap.Round)
    drawCircle(Color(0xFF05070C), radius = 6.5f * scale, center = Offset(lp.x, lp.y - 36f * scale))
    drawCircle(ln.color, radius = 4.6f * scale, center = Offset(lp.x, lp.y - 36f * scale))
  }

  // 2. Architectural Internal Section Border Walls along x=8,16 and y=8,16 with Parapet Towers & Gateway Archways
  val wallCore = if (highContrast) Color(0xFF00F0FF) else envPal.wallTrim
  val gateCol = lerp(envPal.laneStripe, Color(0xFF00E676), 0.55f)
  val gateHalf = ARENA_BORDER_HALF_GATE
  val gateCenters = floatArrayOf(4.0f, 12.0f, 20.0f)

  fun drawWallSegmentWithStructures(x1: Float, y1: Float, x2: Float, y2: Float) {
    val a = worldToPerspectiveScreen(x1, y1, camX, camY, w, h)
    val b = worldToPerspectiveScreen(x2, y2, camX, camY, w, h)
    if ((a.x < -120f && b.x < -120f) || (a.x > w + 120f && b.x > w + 120f)) return
    if ((a.y < horizonY - 60f && b.y < horizonY - 60f) || (a.y > h + 120f && b.y > h + 120f)) return
    drawLine(envPal.wallBody, a, b, strokeWidth = 18f, cap = StrokeCap.Square)
    if (glowOn) drawLine(wallCore.copy(alpha = 0.24f + pulse * 0.12f), a, b, strokeWidth = 10f, cap = StrokeCap.Square)
    drawLine(wallCore.copy(alpha = 0.85f), a, b, strokeWidth = 2.8f, cap = StrokeCap.Square)
    if (!lowGraphics) {
      // Midpoint & quarter-span border buttress structures (biome-tinted colonnade / conduit nodes)
      val midX = (x1 + x2) * 0.5f
      val midY = (y1 + y2) * 0.5f
      if (kotlin.math.abs(midX - (camX + 0.5f)) < 6.0f && kotlin.math.abs(midY - (camY + 0.5f)) < 6.0f) {
        val mp = worldToPerspectiveScreen(midX, midY, camX, camY, w, h)
        val sc = perspectiveScaleForRelY(midY - camY, w, h)
        val secAccentCol = Color(sim.sectionAt(midX, midY).accentHex)
        val pw = 16f * sc
        val ph = 20f * sc
        drawRoundRect(
          color = Color(0xFF10192D),
          topLeft = Offset(mp.x - pw * 0.5f, mp.y - ph),
          size = Size(pw, ph),
          cornerRadius = CornerRadius(4f, 4f),
        )
        drawRoundRect(
          color = secAccentCol.copy(alpha = 0.9f),
          topLeft = Offset(mp.x - pw * 0.5f, mp.y - ph),
          size = Size(pw, ph),
          cornerRadius = CornerRadius(4f, 4f),
          style = Stroke(width = 2.2f * sc),
        )
        drawCircle(secAccentCol.copy(alpha = 0.75f + pulse * 0.2f), radius = 4f * sc, center = Offset(mp.x, mp.y - ph * 0.65f))
      }
    }
  }

  fun drawGatewayArchway(gx1: Float, gy1: Float, gx2: Float, gy2: Float) {
    val p1 = worldToPerspectiveScreen(gx1, gy1, camX, camY, w, h)
    val p2 = worldToPerspectiveScreen(gx2, gy2, camX, camY, w, h)
    val s1 = perspectiveScaleForRelY(gy1 - camY, w, h)
    val s2 = perspectiveScaleForRelY(gy2 - camY, w, h)
    val visible1 = p1.x in -100f..w + 100f && p1.y in horizonY - 60f..h + 100f
    val visible2 = p2.x in -100f..w + 100f && p2.y in horizonY - 60f..h + 100f
    if (visible1 || visible2) {
      // Overhead Checkpoint Archway span + threshold pad
      val top1 = Offset(p1.x, p1.y - 26f * s1)
      val top2 = Offset(p2.x, p2.y - 26f * s2)
      drawLine(gateCol.copy(alpha = 0.42f + pulse * 0.22f), p1, p2, strokeWidth = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
      drawLine(gateCol.copy(alpha = 0.78f), top1, top2, strokeWidth = 3.2f)
    }
    if (visible1) {
      drawRect(Color(0xFF0D1E22), topLeft = Offset(p1.x - 6f * s1, p1.y - 26f * s1), size = Size(12f * s1, 28f * s1))
      drawRect(gateCol, topLeft = Offset(p1.x - 6f * s1, p1.y - 26f * s1), size = Size(12f * s1, 28f * s1), style = Stroke(width = 2f * s1))
      drawCircle(gateCol, radius = 4.5f * s1, center = Offset(p1.x, p1.y - 28f * s1))
    }
    if (visible2) {
      drawRect(Color(0xFF0D1E22), topLeft = Offset(p2.x - 6f * s2, p2.y - 26f * s2), size = Size(12f * s2, 28f * s2))
      drawRect(gateCol, topLeft = Offset(p2.x - 6f * s2, p2.y - 26f * s2), size = Size(12f * s2, 28f * s2), style = Stroke(width = 2f * s2))
      drawCircle(gateCol, radius = 4.5f * s2, center = Offset(p2.x, p2.y - 28f * s2))
    }
  }

  for (wallX in floatArrayOf(8.0f, 16.0f)) {
    var cursor = 0.0f
    for (gc in gateCenters) {
      val gStart = (gc - gateHalf).coerceAtLeast(0f)
      val gEnd = (gc + gateHalf).coerceAtMost(ARENA_WORLD_SIZE)
      if (gStart > cursor) drawWallSegmentWithStructures(wallX, cursor, wallX, gStart)
      drawGatewayArchway(wallX, gStart, wallX, gEnd)
      cursor = gEnd
    }
    if (cursor < ARENA_WORLD_SIZE) drawWallSegmentWithStructures(wallX, cursor, wallX, ARENA_WORLD_SIZE)
  }

  for (wallY in floatArrayOf(8.0f, 16.0f)) {
    var cursor = 0.0f
    for (gc in gateCenters) {
      val gStart = (gc - gateHalf).coerceAtLeast(0f)
      val gEnd = (gc + gateHalf).coerceAtMost(ARENA_WORLD_SIZE)
      if (gStart > cursor) drawWallSegmentWithStructures(cursor, wallY, gStart, wallY)
      drawGatewayArchway(gStart, wallY, gEnd, wallY)
      cursor = gEnd
    }
    if (cursor < ARENA_WORLD_SIZE) drawWallSegmentWithStructures(cursor, wallY, ARENA_WORLD_SIZE, wallY)
  }
}

fun DrawScope.drawBuildingsAndTraps(
  sim: ArenaSimState,
  camX: Float,
  camY: Float,
  glowOn: Boolean,
  pulse: Float,
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return

  val worldAxis = worldAxisPx(w, h) * currentWorldViewZoom()
  val resScale = canvasDensityScale(w, h)

  // 0a. Multiplayer Domination & Hardpoint Control Zones
  for (i in 0 until sim.controlZones.size) {
    val cz = sim.controlZones.getOrNull(i) ?: continue
    if (sim.modeId == "mp_hardpoint" && !cz.isActiveHardpoint) continue
    val cp = worldToPerspectiveScreen(cz.x, cz.y, camX, camY, w, h)
    val depthOnly = perspectiveScaleForRelY(cz.y - camY)
    val scale = depthOnly * resScale
    val rx = cz.radius * worldAxis * depthOnly
    val ry = rx * PERSP_Y_FORESHORTEN
    if (cp.x + rx < -40f || cp.x - rx > w + 40f || cp.y + ry < -40f || cp.y - ry > h + 40f) continue
    val zCol = when {
      cz.ownerTeam > 0 -> Color(0xFF00E5FF)
      cz.ownerTeam < 0 -> Color(0xFFFF3D71)
      else -> Color(0xFFFFD54F)
    }
    drawOval(zCol.copy(alpha = 0.16f + pulse * 0.08f), topLeft = Offset(cp.x - rx, cp.y - ry), size = Size(rx * 2f, ry * 2f))
    drawOval(zCol.copy(alpha = 0.92f), topLeft = Offset(cp.x - rx, cp.y - ry), size = Size(rx * 2f, ry * 2f), style = Stroke(width = 3.2f * scale))
    if (cz.captureProgress > 0.01f) {
      drawArc(
        color = Color(0xFF00E676),
        startAngle = -90f,
        sweepAngle = cz.captureProgress.coerceIn(0f, 1f) * 360f,
        useCenter = false,
        topLeft = Offset(cp.x - rx * 0.72f, cp.y - ry * 0.72f),
        size = Size(rx * 1.44f, ry * 1.44f),
        style = Stroke(width = 3.8f * scale, cap = StrokeCap.Round),
      )
    }
    drawLine(Color(0xFF05070C), cp, Offset(cp.x, cp.y - 42f * scale), strokeWidth = 5f * scale)
    drawLine(Color.White, cp, Offset(cp.x, cp.y - 42f * scale), strokeWidth = 2.6f * scale)
    val flag = Path().apply {
      moveTo(cp.x, cp.y - 42f * scale)
      lineTo(cp.x + 18f * scale, cp.y - 35f * scale)
      lineTo(cp.x, cp.y - 28f * scale)
      close()
    }
    drawPath(flag, color = zCol)
    drawPath(flag, color = Color(0xFF05070C), style = Stroke(width = 1.6f * scale))
  }

  // 0b. World Tactical Structures, Tree Groves & Plaza Fountains harmonized with EnvironmentPalette
  val propEnv = resolveEnvironmentPalette(
    worldId = sim.world.id,
    areaId = sim.progression.activeAreaId,
    skyThemeId = sim.progression.levelCustom.skyThemeId,
    areaAgeEra = sim.progression.areaState().currentEra,
    effAccent = Color(sim.progression.levelCustom.floorAccentHex),
    hasFloorOverride = true,
  )
  val propInk = lerp(propEnv.skyZenith, Color.Black, 0.45f)
  for (i in 0 until sim.structureProps.size) {
    val sp = sim.structureProps.getOrNull(i) ?: continue
    val p = worldToPerspectiveScreen(sp.x, sp.y, camX, camY, w, h)
    val scale = perspectiveScaleForRelY(sp.y - camY, w, h)
    if (p.x < -70f || p.x > w + 70f || p.y < -70f || p.y > h + 70f) continue
    val ac = lerp(propEnv.wallTrim, sp.accentColor, 0.55f)
    drawOval(Color.Black.copy(alpha = 0.34f), topLeft = Offset(p.x - 20f * scale, p.y - 4f * scale), size = Size(40f * scale, 12f * scale))
    when (sp.kind) {
      StructurePropKind.WATCHTOWER -> {
        drawLine(propInk, Offset(p.x - 10f * scale, p.y), Offset(p.x - 6f * scale, p.y - 36f * scale), strokeWidth = 5f * scale)
        drawLine(propInk, Offset(p.x + 10f * scale, p.y), Offset(p.x + 6f * scale, p.y - 36f * scale), strokeWidth = 5f * scale)
        drawLine(propEnv.roadCurb, Offset(p.x - 10f * scale, p.y), Offset(p.x - 6f * scale, p.y - 36f * scale), strokeWidth = 2.6f * scale)
        drawLine(propEnv.roadCurb, Offset(p.x + 10f * scale, p.y), Offset(p.x + 6f * scale, p.y - 36f * scale), strokeWidth = 2.6f * scale)
        drawRoundRect(propEnv.wallBody, topLeft = Offset(p.x - 15f * scale, p.y - 50f * scale), size = Size(30f * scale, 15f * scale), cornerRadius = CornerRadius(3f, 3f))
        drawRoundRect(propInk, topLeft = Offset(p.x - 15f * scale, p.y - 50f * scale), size = Size(30f * scale, 15f * scale), cornerRadius = CornerRadius(3f, 3f), style = Stroke(width = 2.4f * scale))
        drawCircle(ac, radius = 4f * scale, center = Offset(p.x, p.y - 54f * scale))
      }
      StructurePropKind.BUNKER -> {
        val bPath = Path().apply {
          moveTo(p.x - 24f * scale, p.y + 2f * scale)
          lineTo(p.x - 17f * scale, p.y - 22f * scale)
          lineTo(p.x + 17f * scale, p.y - 22f * scale)
          lineTo(p.x + 24f * scale, p.y + 2f * scale)
          close()
        }
        drawPath(bPath, color = lerp(propEnv.wallBody, Color(0xFF455A64), 0.35f))
        drawPath(bPath, color = propInk, style = Stroke(width = 2.8f * scale))
        drawRect(ac, topLeft = Offset(p.x - 12f * scale, p.y - 13f * scale), size = Size(24f * scale, 4f * scale))
      }
      StructurePropKind.BARRICADE -> {
        for (off in listOf(-12f, 12f)) {
          val bx = p.x + off * scale
          drawRoundRect(propEnv.roadCurb, topLeft = Offset(bx - 10f * scale, p.y - 14f * scale), size = Size(20f * scale, 14f * scale), cornerRadius = CornerRadius(3f, 3f))
          drawRoundRect(propInk, topLeft = Offset(bx - 10f * scale, p.y - 14f * scale), size = Size(20f * scale, 14f * scale), cornerRadius = CornerRadius(3f, 3f), style = Stroke(width = 2.2f * scale))
          drawLine(ac, Offset(bx - 6f * scale, p.y - 7f * scale), Offset(bx + 6f * scale, p.y - 7f * scale), strokeWidth = 3f * scale)
        }
      }
      StructurePropKind.MONUMENT -> {
        drawRect(propEnv.roadCurb, topLeft = Offset(p.x - 18f * scale, p.y - 8f * scale), size = Size(36f * scale, 10f * scale))
        val obelisk = Path().apply {
          moveTo(p.x - 9f * scale, p.y - 8f * scale)
          lineTo(p.x, p.y - 52f * scale)
          lineTo(p.x + 9f * scale, p.y - 8f * scale)
          close()
        }
        drawPath(obelisk, color = propEnv.wallBody)
        drawPath(obelisk, color = propInk, style = Stroke(width = 2.6f * scale))
        drawCircle(ac.copy(alpha = 0.85f + pulse * 0.15f), radius = 5.5f * scale, center = Offset(p.x, p.y - 56f * scale))
      }
      StructurePropKind.RADAR_DISH -> {
        drawRect(propEnv.wallBody, topLeft = Offset(p.x - 8f * scale, p.y - 24f * scale), size = Size(16f * scale, 24f * scale))
        drawRect(propInk, topLeft = Offset(p.x - 8f * scale, p.y - 24f * scale), size = Size(16f * scale, 24f * scale), style = Stroke(width = 2.2f * scale))
        val dishAng = sim.animRad(0.04f, i.toFloat())
        drawArc(
          color = ac,
          startAngle = 200f + sin(dishAng) * 28f,
          sweepAngle = 140f,
          useCenter = false,
          topLeft = Offset(p.x - 16f * scale, p.y - 46f * scale),
          size = Size(32f * scale, 26f * scale),
          style = Stroke(width = 4f * scale, cap = StrokeCap.Round),
        )
        drawCircle(Color.White, radius = 3.5f * scale, center = Offset(p.x, p.y - 34f * scale))
      }
      StructurePropKind.CUBE_STACK -> {
        val cSz = 16f * scale
        drawRect(propEnv.wallBody, topLeft = Offset(p.x - cSz, p.y - cSz), size = Size(cSz, cSz))
        drawRect(propInk, topLeft = Offset(p.x - cSz, p.y - cSz), size = Size(cSz, cSz), style = Stroke(width = 2.2f * scale))
        drawRect(propEnv.groundTileAlt, topLeft = Offset(p.x, p.y - cSz), size = Size(cSz, cSz))
        drawRect(propInk, topLeft = Offset(p.x, p.y - cSz), size = Size(cSz, cSz), style = Stroke(width = 2.2f * scale))
        drawRect(propEnv.roadCurb, topLeft = Offset(p.x - cSz * 0.5f, p.y - cSz * 2f), size = Size(cSz, cSz))
        drawRect(ac, topLeft = Offset(p.x - cSz * 0.5f, p.y - cSz * 2f), size = Size(cSz, cSz), style = Stroke(width = 2.2f * scale))
      }
      StructurePropKind.TREE_GROVE -> {
        // Trunk + layered 2.5D biome-tinted foliage canopies
        drawLine(Color(0xFF4E342E), Offset(p.x, p.y), Offset(p.x, p.y - 26f * scale), strokeWidth = 6f * scale, cap = StrokeCap.Round)
        drawCircle(propEnv.foliageBase, radius = 16f * scale, center = Offset(p.x - 7f * scale, p.y - 28f * scale))
        drawCircle(propEnv.foliageBase, radius = 15f * scale, center = Offset(p.x + 8f * scale, p.y - 26f * scale))
        drawCircle(propEnv.foliageHighlight.copy(alpha = 0.85f), radius = 14f * scale, center = Offset(p.x, p.y - 36f * scale))
        drawCircle(propInk, radius = 14f * scale, center = Offset(p.x, p.y - 36f * scale), style = Stroke(width = 1.6f * scale))
      }
      StructurePropKind.PLAZA_FOUNTAIN -> {
        // Stone Plaza Fountain Basin + Shimmering Water + Spray
        drawOval(propEnv.roadCurb, topLeft = Offset(p.x - 24f * scale, p.y - 14f * scale), size = Size(48f * scale, 28f * scale))
        drawOval(propEnv.waterPool, topLeft = Offset(p.x - 18f * scale, p.y - 10f * scale), size = Size(36f * scale, 20f * scale))
        drawOval(ac.copy(alpha = 0.55f), topLeft = Offset(p.x - 18f * scale, p.y - 10f * scale), size = Size(36f * scale, 20f * scale), style = Stroke(width = 2f * scale))
        drawLine(propEnv.roadCurb, Offset(p.x, p.y - 2f * scale), Offset(p.x, p.y - 24f * scale), strokeWidth = 5f * scale, cap = StrokeCap.Round)
        val sprayR = (5f + pulse * 3f) * scale
        drawCircle(Color(0xFFB3E5FC).copy(alpha = 0.85f), radius = sprayR, center = Offset(p.x, p.y - 26f * scale))
      }
      StructurePropKind.COMM_TOWER -> {
        // Tall Communications Lattice Tower + Aviation Warning Strobe
        val topY = p.y - 70f * scale
        drawLine(propInk, Offset(p.x - 12f * scale, p.y), Offset(p.x, topY), strokeWidth = 4.2f * scale)
        drawLine(propInk, Offset(p.x + 12f * scale, p.y), Offset(p.x, topY), strokeWidth = 4.2f * scale)
        drawLine(ac, Offset(p.x - 12f * scale, p.y), Offset(p.x, topY), strokeWidth = 2.4f * scale)
        drawLine(ac, Offset(p.x + 12f * scale, p.y), Offset(p.x, topY), strokeWidth = 2.4f * scale)
        for (brace in 1..4) {
          val frac = brace / 5f
          val by = p.y - (p.y - topY) * frac
          val span = 12f * (1f - frac) * scale
          drawLine(propEnv.roadCurb, Offset(p.x - span, by), Offset(p.x + span, by), strokeWidth = 1.8f * scale)
          drawLine(ac.copy(alpha = 0.65f), Offset(p.x - span, by), Offset(p.x + span, by - 8f * scale), strokeWidth = 1.4f * scale)
        }
        drawLine(ac, Offset(p.x, topY), Offset(p.x, topY - 16f * scale), strokeWidth = 2.8f * scale)
        if (glowOn) drawCircle(Color(0xFFFF1744).copy(alpha = 0.45f + pulse * 0.45f), radius = 10f * scale, center = Offset(p.x, topY - 16f * scale))
        drawCircle(Color(0xFFFF1744), radius = 4f * scale, center = Offset(p.x, topY - 16f * scale))
      }
      StructurePropKind.FUEL_SILO -> {
        // Cylindrical Fuel/Chemical Storage Silo + Hazard Warning Striping + Safety Catwalk
        val sw = 32f * scale
        val sh = 38f * scale
        val siloTL = Offset(p.x - sw * 0.5f, p.y - sh)
        drawRoundRect(Color(0xFF263238), topLeft = siloTL, size = Size(sw, sh), cornerRadius = CornerRadius(6f * scale, 6f * scale))
        drawRoundRect(propEnv.wallBody, topLeft = siloTL, size = Size(sw, sh), cornerRadius = CornerRadius(6f * scale, 6f * scale), style = Stroke(width = 2.4f * scale))
        drawOval(Color(0xFF37474F), topLeft = Offset(siloTL.x, siloTL.y - 6f * scale), size = Size(sw, 12f * scale))
        drawOval(ac, topLeft = Offset(siloTL.x, siloTL.y - 6f * scale), size = Size(sw, 12f * scale), style = Stroke(width = 2f * scale))
        // Hazard stripe band across middle
        val bandY = p.y - sh * 0.52f
        drawRect(Color(0xFFFFD54F), Offset(siloTL.x, bandY), Size(sw, 6f * scale))
        drawRect(Color(0xFF212121), Offset(siloTL.x + 8f * scale, bandY), Size(6f * scale, 6f * scale))
        drawRect(Color(0xFF212121), Offset(siloTL.x + 20f * scale, bandY), Size(6f * scale, 6f * scale))
        // Access ladder
        for (step in 0..4) {
          val ly = p.y - 6f * scale - step * 6f * scale
          drawLine(Color.White.copy(alpha = 0.75f), Offset(siloTL.x + 4f * scale, ly), Offset(siloTL.x + 10f * scale, ly), strokeWidth = 1.6f * scale)
        }
      }
      StructurePropKind.ROAD_GANTRY -> {
        // Overhead Highway Directional Sign & Sensor Gantry
        val gw = 48f * scale
        val gh = 36f * scale
        val leftPost = Offset(p.x - gw * 0.5f, p.y)
        val rightPost = Offset(p.x + gw * 0.5f, p.y)
        drawLine(propInk, leftPost, Offset(leftPost.x, p.y - gh), strokeWidth = 5f * scale)
        drawLine(propInk, rightPost, Offset(rightPost.x, p.y - gh), strokeWidth = 5f * scale)
        drawLine(propEnv.roadCurb, leftPost, Offset(leftPost.x, p.y - gh), strokeWidth = 2.8f * scale)
        drawLine(propEnv.roadCurb, rightPost, Offset(rightPost.x, p.y - gh), strokeWidth = 2.8f * scale)
        // Overhead cross beam
        drawLine(Color(0xFF455A64), Offset(leftPost.x - 2f * scale, p.y - gh), Offset(rightPost.x + 2f * scale, p.y - gh), strokeWidth = 6f * scale)
        // Green Highway Destination Sign
        val signW = 34f * scale
        val signH = 14f * scale
        drawRoundRect(Color(0xFF1B5E20), Offset(p.x - signW * 0.5f, p.y - gh - signH * 0.5f), Size(signW, signH), CornerRadius(3f * scale, 3f * scale))
        drawRoundRect(Color.White, Offset(p.x - signW * 0.5f, p.y - gh - signH * 0.5f), Size(signW, signH), CornerRadius(3f * scale, 3f * scale), style = Stroke(width = 1.4f * scale))
        // Illuminated clearance beacon lights
        drawCircle(Color(0xFFFFD54F).copy(alpha = 0.85f + pulse * 0.15f), radius = 2.8f * scale, center = Offset(p.x - signW * 0.35f, p.y - gh + signH * 0.7f))
        drawCircle(Color(0xFFFFD54F).copy(alpha = 0.85f + pulse * 0.15f), radius = 2.8f * scale, center = Offset(p.x + signW * 0.35f, p.y - gh + signH * 0.7f))
      }
      StructurePropKind.WIND_TURBINE -> {
        // Industrial Renewable Power Wind Turbine + Spinning Rotor
        val hubY = p.y - 56f * scale
        drawLine(propInk, Offset(p.x, p.y), Offset(p.x, hubY), strokeWidth = 5f * scale, cap = StrokeCap.Round)
        drawLine(Color(0xFFECEFF1), Offset(p.x, p.y), Offset(p.x, hubY), strokeWidth = 2.8f * scale, cap = StrokeCap.Round)
        // Generator nacelle
        drawRoundRect(Color(0xFFCFD8DC), Offset(p.x - 6f * scale, hubY - 3f * scale), Size(12f * scale, 6f * scale), CornerRadius(2f * scale, 2f * scale))
        drawCircle(Color(0xFFFF1744), radius = 2.2f * scale, center = Offset(p.x - 5f * scale, hubY - 3f * scale))
        // 3 Animated Rotating Blades
        val rot = sim.animRad(0.08f, sp.x * 3f)
        for (bIdx in 0..2) {
          val bAng = rot + bIdx * 2.094f
          val tipX = p.x + cos(bAng) * 26f * scale
          val tipY = hubY + sin(bAng) * 26f * scale
          drawLine(Color.White, Offset(p.x, hubY), Offset(tipX, tipY), strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
          drawLine(Color(0xFFB0BEC5), Offset(p.x, hubY), Offset(tipX, tipY), strokeWidth = 1.2f * scale)
        }
        drawCircle(ac, radius = 3.6f * scale, center = Offset(p.x, hubY))
      }
      StructurePropKind.SANDBAG_BARRICADE -> {
        // Fortified Military Sandbag Bunker Emplacement + Ammo Stash
        for (row in 0..2) {
          val ry = p.y - row * 5f * scale
          val count = 3 - row
          val startX = p.x - (count * 10f * scale * 0.5f)
          for (c in 0 until count) {
            val sx = startX + c * 10f * scale
            drawRoundRect(Color(0xFF6D4C41), Offset(sx, ry - 4f * scale), Size(9f * scale, 4.5f * scale), CornerRadius(2f * scale, 2f * scale))
            drawRoundRect(Color(0xFFD7CCC8).copy(alpha = 0.85f), Offset(sx, ry - 4f * scale), Size(9f * scale, 4.5f * scale), CornerRadius(2f * scale, 2f * scale), style = Stroke(width = 1f * scale))
          }
        }
        // Green ammo canister box beside sandbag
        drawRect(Color(0xFF2E7D32), Offset(p.x + 14f * scale, p.y - 8f * scale), Size(8f * scale, 8f * scale))
        drawRect(Color(0xFFFFD54F), Offset(p.x + 14f * scale, p.y - 8f * scale), Size(8f * scale, 8f * scale), style = Stroke(width = 1.2f * scale))
      }
      StructurePropKind.HELIPAD -> {
        // Concrete Helipad Landing Zone + Perimeter Lights + Illuminated "H"
        val padR = 26f * scale
        drawOval(Color(0xFF1E293B), Offset(p.x - padR, p.y - padR * 0.65f), Size(padR * 2f, padR * 1.3f))
        drawOval(Color(0xFFFFD54F), Offset(p.x - padR, p.y - padR * 0.65f), Size(padR * 2f, padR * 1.3f), style = Stroke(width = 2.5f * scale))
        drawOval(Color(0xFF00E5FF).copy(alpha = 0.5f), Offset(p.x - padR * 0.75f, p.y - padR * 0.48f), Size(padR * 1.5f, padR * 0.96f), style = Stroke(width = 1.5f * scale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f * scale, 6f * scale))))
        // White "H" landing mark
        val hH = 12f * scale
        val hW = 10f * scale
        drawLine(Color.White, Offset(p.x - hW * 0.5f, p.y - hH * 0.5f), Offset(p.x - hW * 0.5f, p.y + hH * 0.5f), strokeWidth = 2.4f * scale)
        drawLine(Color.White, Offset(p.x + hW * 0.5f, p.y - hH * 0.5f), Offset(p.x + hW * 0.5f, p.y + hH * 0.5f), strokeWidth = 2.4f * scale)
        drawLine(Color.White, Offset(p.x - hW * 0.5f, p.y), Offset(p.x + hW * 0.5f, p.y), strokeWidth = 2.4f * scale)
        // 4 Corner runway beacons
        for (corner in 0..3) {
          val ang = corner * 1.57f + 0.785f
          val lx = p.x + cos(ang) * padR * 0.9f
          val ly = p.y + sin(ang) * padR * 0.58f
          drawCircle(Color(0xFF00E5FF).copy(alpha = 0.85f + pulse * 0.15f), radius = 2.4f * scale, center = Offset(lx, ly))
        }
      }
      StructurePropKind.SOLAR_ARRAY -> {
        // Dual Photovoltaic Collector Panels with Grid Wiring
        for (panel in listOf(-12f, 12f)) {
          val pxOff = p.x + panel * scale
          val panW = 18f * scale
          val panH = 14f * scale
          drawLine(propEnv.roadCurb, Offset(pxOff, p.y), Offset(pxOff, p.y - 8f * scale), strokeWidth = 3f * scale)
          drawRoundRect(Color(0xFF0D47A1), Offset(pxOff - panW * 0.5f, p.y - panH - 4f * scale), Size(panW, panH), CornerRadius(2f * scale, 2f * scale))
          drawRoundRect(Color(0xFF80D8FF), Offset(pxOff - panW * 0.5f, p.y - panH - 4f * scale), Size(panW, panH), CornerRadius(2f * scale, 2f * scale), style = Stroke(width = 1.4f * scale))
          // Grid lines
          drawLine(Color(0xFF40C4FF).copy(alpha = 0.65f), Offset(pxOff, p.y - panH - 4f * scale), Offset(pxOff, p.y - 4f * scale), strokeWidth = 1f * scale)
        }
        // Inverter box
        drawRect(Color(0xFF37474F), Offset(p.x - 3f * scale, p.y - 6f * scale), Size(6f * scale, 6f * scale))
        drawCircle(Color(0xFF00E676), radius = 1.6f * scale, center = Offset(p.x, p.y - 3f * scale))
      }
      StructurePropKind.CARGO_CRANE -> {
        // Heavy Gantry Crane + Cable Hoist + Container
        val legH = 46f * scale
        val boomW = 44f * scale
        drawLine(propInk, Offset(p.x - 14f * scale, p.y), Offset(p.x - 6f * scale, p.y - legH), strokeWidth = 5f * scale)
        drawLine(propInk, Offset(p.x + 14f * scale, p.y), Offset(p.x + 6f * scale, p.y - legH), strokeWidth = 5f * scale)
        drawLine(Color(0xFFFF9800), Offset(p.x - 14f * scale, p.y), Offset(p.x - 6f * scale, p.y - legH), strokeWidth = 2.8f * scale)
        drawLine(Color(0xFFFF9800), Offset(p.x + 14f * scale, p.y), Offset(p.x + 6f * scale, p.y - legH), strokeWidth = 2.8f * scale)
        // Horizontal Boom Arm
        val boomY = p.y - legH
        drawLine(Color(0xFFFFB300), Offset(p.x - boomW * 0.5f, boomY), Offset(p.x + boomW * 0.5f, boomY), strokeWidth = 4.2f * scale)
        // Cable hoist drop
        val cableX = p.x + 10f * scale
        drawLine(Color(0xFFB0BEC5), Offset(cableX, boomY), Offset(cableX, boomY + 18f * scale), strokeWidth = 1.6f * scale)
        // Hanging Cargo Container
        drawRoundRect(Color(0xFF1565C0), Offset(cableX - 8f * scale, boomY + 18f * scale), Size(16f * scale, 10f * scale), CornerRadius(2f * scale, 2f * scale))
        drawRoundRect(Color(0xFF90CAF9), Offset(cableX - 8f * scale, boomY + 18f * scale), Size(16f * scale, 10f * scale), CornerRadius(2f * scale, 2f * scale), style = Stroke(width = 1.2f * scale))
      }
      StructurePropKind.HOLOGRAM_CUBE -> {
        // Rotating 3D wireframe orange/cyan hologram prism cube projected in 3D space
        val holoCol = if (sp.label.contains("Water Hive", ignoreCase = true) || sp.label.contains("Matrix", ignoreCase = true)) Color(0xFF00E5FF) else Color(0xFFFF9100)
        val yaw = sim.animRad(0.032f, sp.x * 2.1f)
        val pitch = 0.42f
        val half = 0.085f
        val liftZ = 0.14f + sin(yaw * 2f) * 0.022f
        val cosY = cos(yaw)
        val sinY = sin(yaw)
        val corners = Array(8) { idx ->
          val lx = if ((idx and 1) == 0) -half else half
          val ly = if ((idx and 2) == 0) -half else half
          val lz = if ((idx and 4) == 0) -half else half
          val rx = lx * cosY - ly * sinY
          val ry = (lx * sinY + ly * cosY) * cos(pitch) - lz * sin(pitch) * 0.25f
          world3dToScreen(sp.x + rx, sp.y + ry, liftZ + lz + half, camX, camY, w, h)
        }
        val frontPoly = Path().apply {
          moveTo(corners[0].x, corners[0].y)
          lineTo(corners[1].x, corners[1].y)
          lineTo(corners[5].x, corners[5].y)
          lineTo(corners[4].x, corners[4].y)
          close()
        }
        drawPath(frontPoly, color = holoCol.copy(alpha = 0.20f + pulse * 0.14f))
        val topPoly = Path().apply {
          moveTo(corners[4].x, corners[4].y)
          lineTo(corners[5].x, corners[5].y)
          lineTo(corners[7].x, corners[7].y)
          lineTo(corners[6].x, corners[6].y)
          close()
        }
        drawPath(topPoly, color = holoCol.copy(alpha = 0.28f + pulse * 0.12f))
        val edges = arrayOf(
          0 to 1, 1 to 3, 3 to 2, 2 to 0,
          4 to 5, 5 to 7, 7 to 6, 6 to 4,
          0 to 4, 1 to 5, 2 to 6, 3 to 7,
        )
        for ((aIdx, bIdx) in edges) {
          drawLine(holoCol, corners[aIdx], corners[bIdx], strokeWidth = 2.0f * scale, cap = StrokeCap.Round)
        }
        val corePt = world3dToScreen(sp.x, sp.y, liftZ + half, camX, camY, w, h)
        drawCircle(Color.White.copy(alpha = 0.90f), radius = 3.8f * scale, center = corePt)
      }
      StructurePropKind.BLACKGATE_FENCE -> {
        // Stone Portal Arch + Diagonal Criss-Cross Chain-Link Wings & Cyan Mist
        val fw = 52f * scale
        val fh = 30f * scale
        drawRect(Color(0xFF263238), Offset(p.x - fw * 0.5f, p.y - fh), Size(fw, fh))
        drawRect(Color(0xFF00E5FF).copy(alpha = 0.22f + pulse * 0.12f), Offset(p.x - 10f * scale, p.y - fh + 4f * scale), Size(20f * scale, fh - 4f * scale))
        for (gx in -2..2) {
          val x0 = p.x + gx * 10f * scale
          drawLine(Color(0xFF90A4AE), Offset(x0, p.y - fh), Offset(x0 + 8f * scale, p.y), strokeWidth = 1.4f * scale)
          drawLine(Color(0xFF90A4AE), Offset(x0 + 8f * scale, p.y - fh), Offset(x0, p.y), strokeWidth = 1.4f * scale)
        }
        drawRect(Color(0xFF607D8B), Offset(p.x - fw * 0.5f, p.y - fh), Size(fw, fh), style = Stroke(width = 2.4f * scale))
      }
      StructurePropKind.DUP_BARRIER_RAIL -> {
        // Slotted Electric Blue DUP Conduit Subway Rail Barrier
        val rw = 44f * scale
        val rh = 16f * scale
        drawRoundRect(Color(0xFF0D253F), Offset(p.x - rw * 0.5f, p.y - rh), Size(rw, rh), CornerRadius(3f * scale, 3f * scale))
        drawRoundRect(Color(0xFF29B6F6), Offset(p.x - rw * 0.5f, p.y - rh), Size(rw, rh), CornerRadius(3f * scale, 3f * scale), style = Stroke(width = 2.2f * scale))
        for (slot in -2..2) {
          drawRect(Color(0xFF00E5FF), Offset(p.x + slot * 7.5f * scale - 2f * scale, p.y - rh + 3f * scale), Size(4f * scale, rh - 6f * scale))
        }
        drawCircle(Color(0xFFFF9100), radius = 3.2f * scale, center = Offset(p.x - rw * 0.45f, p.y - rh))
        drawCircle(Color(0xFFFF9100), radius = 3.2f * scale, center = Offset(p.x + rw * 0.45f, p.y - rh))
      }
      StructurePropKind.RAINBOW_BRIDGE -> {
        // 5-Color Rainbow Path & CoD Bunker Pad
        val bw = 42f * scale
        val bandH = 3.6f * scale
        val colors = listOf(Color(0xFFFF1744), Color(0xFFFF9100), Color(0xFFFFD54F), Color(0xFF00E676), Color(0xFF2979FF))
        colors.forEachIndexed { idx, col ->
          drawRect(col, Offset(p.x - bw * 0.5f, p.y - 20f * scale + idx * bandH), Size(bw, bandH))
        }
        drawRect(Color(0xFF101826), Offset(p.x - bw * 0.5f, p.y - 20f * scale), Size(bw, colors.size * bandH), style = Stroke(width = 2f * scale))
      }
      StructurePropKind.HIVE_SPIRE -> {
        // Crystalline Water Hive / Geodesic Dome Spire + Bio-Tendril Loops
        val sW = 24f * scale
        val sH = 44f * scale
        val spire = Path().apply {
          moveTo(p.x - sW * 0.5f, p.y)
          lineTo(p.x, p.y - sH)
          lineTo(p.x + sW * 0.5f, p.y)
          close()
        }
        drawPath(spire, color = Color(0xFF006064).copy(alpha = 0.85f))
        drawPath(spire, color = Color(0xFF00E5FF), style = Stroke(width = 2.4f * scale))
        drawLine(Color(0xFFFF6D00), Offset(p.x - sW * 0.6f, p.y), Offset(p.x - 2f * scale, p.y - sH * 0.45f), strokeWidth = 2.8f * scale, cap = StrokeCap.Round)
        drawLine(Color(0xFFFF6D00), Offset(p.x + sW * 0.6f, p.y), Offset(p.x + 2f * scale, p.y - sH * 0.45f), strokeWidth = 2.8f * scale, cap = StrokeCap.Round)
        drawCircle(Color(0xFF00E5FF).copy(alpha = 0.9f), radius = 4.5f * scale, center = Offset(p.x, p.y - sH))
      }
      StructurePropKind.DOOMSDAY_MONOLITH -> {
        // Drawing-inspired Doomsday Bone-Spiked Containment Monolith & Zero-Hour Dial Core
        val bw = 28f * scale
        val bh = 46f * scale
        drawRect(Color(0xFF13261B), Offset(p.x - bw * 0.5f, p.y - bh), Size(bw, bh))
        drawRect(Color(0xFF00E676), Offset(p.x - bw * 0.5f, p.y - bh), Size(bw, bh), style = Stroke(width = 2.2f * scale))
        for (spIdx in 0..2) {
          val sy = p.y - bh * (0.25f + spIdx * 0.28f)
          drawLine(Color(0xFFF5EFE6), Offset(p.x - bw * 0.5f, sy), Offset(p.x - bw * 0.95f, sy - 6f * scale), strokeWidth = 3.0f * scale, cap = StrokeCap.Round)
          drawLine(Color(0xFFF5EFE6), Offset(p.x + bw * 0.5f, sy), Offset(p.x + bw * 0.95f, sy - 6f * scale), strokeWidth = 3.0f * scale, cap = StrokeCap.Round)
        }
        drawCircle(Color(0xFFFF3D00), radius = (5.5f + pulse * 2f) * scale, center = Offset(p.x, p.y - bh * 0.52f))
        drawCircle(Color(0xFFFFD54F), radius = 9.5f * scale, center = Offset(p.x, p.y - bh * 0.52f), style = Stroke(width = 1.6f * scale))
      }
    }
  }

  // 1. Elemental Hazard Zones (Ice, Fire, Toxic, Electric, Windy)
  for (i in 0 until sim.hazards.size) {
    val hz = sim.hazards.getOrNull(i) ?: continue
    val p = worldToPerspectiveScreen(hz.x, hz.y, camX, camY, w, h)
    val depthOnly = perspectiveScaleForRelY(hz.y - camY)
    val scale = depthOnly * resScale
    val rx = hz.radius * worldAxis * depthOnly
    val ry = rx * PERSP_Y_FORESHORTEN
    if (p.x + rx < -40f || p.x - rx > w + 40f || p.y + ry < -40f || p.y - ry > h + 40f) continue

    val col = hz.kind.color
    drawOval(col.copy(alpha = 0.16f + pulse * 0.08f), topLeft = Offset(p.x - rx, p.y - ry), size = Size(rx * 2f, ry * 2f))
    drawOval(col.copy(alpha = 0.85f), topLeft = Offset(p.x - rx, p.y - ry), size = Size(rx * 2f, ry * 2f), style = Stroke(width = 2.6f * scale))
    when (hz.kind) {
      ArenaHazardKind.ICE -> {
        drawLine(Color.White, Offset(p.x - 14f * scale, p.y), Offset(p.x + 14f * scale, p.y), strokeWidth = 2.2f * resScale)
        drawLine(Color.White, Offset(p.x, p.y - 10f * scale), Offset(p.x, p.y + 10f * scale), strokeWidth = 2.2f * resScale)
      }
      ArenaHazardKind.WINDY -> {
        for (l in -1..1) {
          drawLine(col, Offset(p.x - rx * 0.5f, p.y + l * 10f * scale), Offset(p.x + rx * 0.5f, p.y + l * 10f * scale - 6f * scale), strokeWidth = 2.4f * resScale, cap = StrokeCap.Round)
        }
      }
      else -> {
        if (glowOn) drawCircle(col.copy(alpha = 0.25f + pulse * 0.15f), radius = 14f * scale, center = p)
      }
    }
  }

  // 2. Safe Rest Camps (Take a break + x3 Shield Regeneration)
  for (i in 0 until sim.restCamps.size) {
    val camp = sim.restCamps.getOrNull(i) ?: continue
    val p = worldToPerspectiveScreen(camp.x, camp.y, camX, camY, w, h)
    val depthOnly = perspectiveScaleForRelY(camp.y - camY)
    val scale = depthOnly * resScale
    val r = camp.radius * worldAxis * depthOnly
    if (p.x + r < -40f || p.x - r > w + 40f || p.y + r < -40f || p.y - r > h + 40f) continue
    drawOval(Color(0xFF00E676).copy(alpha = 0.14f + pulse * 0.08f), topLeft = Offset(p.x - r, p.y - r * PERSP_Y_FORESHORTEN), size = Size(r * 2f, r * 2f * PERSP_Y_FORESHORTEN))
    drawOval(Color(0xFF00E676).copy(alpha = 0.85f), topLeft = Offset(p.x - r, p.y - r * PERSP_Y_FORESHORTEN), size = Size(r * 2f, r * 2f * PERSP_Y_FORESHORTEN), style = Stroke(width = 2.4f * scale))
    // Tent triangle + Warm Campfire
    val tentPath = Path().apply {
      moveTo(p.x - 16f * scale, p.y + 4f * scale)
      lineTo(p.x, p.y - 20f * scale)
      lineTo(p.x + 16f * scale, p.y + 4f * scale)
      close()
    }
    drawPath(tentPath, color = Color(0xFF1A3A2E))
    drawPath(tentPath, color = Color(0xFF00E676), style = Stroke(width = 2.2f * scale))
    drawCircle(Color(0xFFFF9100), radius = (5.5f + pulse * 2f) * scale, center = Offset(p.x + 18f * scale, p.y + 6f * scale))
  }

  // 3. True 3D Multi-Face Extruded Buildings (painter-sorted back-to-front relative to camera forward depth)
  val use3dArchitecture = activeArenaRenderMode != com.example.data.local.ArenaRenderMode.TACTICAL_2_5D &&
    activeCameraPerspective != CameraPerspective.TOP_DOWN
  val sortedBuildings = sim.buildings.sortedByDescending { b ->
    val (_, fwd) = cameraRelativeCoords(b.x + b.width * 0.5f, b.y + b.height * 0.5f, camX, camY)
    fwd
  }
  for (i in sortedBuildings.indices) {
    val b = sortedBuildings[i]
    val bx2 = b.x + b.width
    val by2 = b.y + b.height
    val bCenterX = b.x + b.width * 0.5f
    val bMidY = b.y + b.height * 0.5f
    if (isBehindFirstPersonCamera(bCenterX, bMidY, camX, camY, margin = -0.18f)) continue

    val isVaultBld = b.name.contains("Vault", ignoreCase = true) || b.name.contains("Diamond", ignoreCase = true) || b.name.contains("Depository", ignoreCase = true)
    val isBankBld = b.name.contains("Bank", ignoreCase = true) || b.name.contains("Teller", ignoreCase = true) || b.name.contains("Bullion", ignoreCase = true) || b.name.contains("Mint", ignoreCase = true) || b.name.contains("Reserve", ignoreCase = true)
    val isMonolithBld = b.name.contains("Monolith", ignoreCase = true) || b.name.contains("Conduit", ignoreCase = true) || b.name.contains("Spire", ignoreCase = true)
    val isGentekBld = b.name.contains("Gentek", ignoreCase = true)
    val isBunkerBld = b.name.contains("Bunker", ignoreCase = true) || b.name.contains("Stories", ignoreCase = true)
    val isViaductBld = b.name.contains("Viaduct", ignoreCase = true) || b.name.contains("Blackgate", ignoreCase = true) || b.name.contains("Harbor", ignoreCase = true)
    val isSubwayBld = b.name.contains("Subway", ignoreCase = true) || b.name.contains("DUP", ignoreCase = true)
    val isHiveBld = b.name.contains("Hive", ignoreCase = true) || b.name.contains("Geodesic", ignoreCase = true)
    val isEdenianBld = b.name.contains("Edenian", ignoreCase = true) || b.name.contains("Living Forest", ignoreCase = true) || b.name.contains("Shirai", ignoreCase = true) || b.name.contains("Coliseum", ignoreCase = true)
    val isDoomsdayBld = b.interiorKind == "doomsday" || b.name.contains("Doom", ignoreCase = true) || b.name.contains("Calaton", ignoreCase = true) || b.name.contains("Bone-Crest", ignoreCase = true)
    val strokeCol = if (b.explored) Color(0xFF00E676) else b.accentColor

    val midScale = perspectiveScaleForRelY(bMidY - camY, w, h)
    val playerInsideBld = (sim.hudInsideBuildingId == b.id) || (sim.playerX in b.x..bx2 && sim.playerY in b.y..by2)
    val roofAlphaMult = if (playerInsideBld) 0.14f else 0.96f

    // Helper floor projection for building interior room tiles, furniture & supply console
    val floorTL = worldToPerspectiveScreen(b.x, b.y, camX, camY, w, h)
    val floorTR = worldToPerspectiveScreen(bx2, b.y, camX, camY, w, h)
    val floorBR = worldToPerspectiveScreen(bx2, by2, camX, camY, w, h)
    val floorBL = worldToPerspectiveScreen(b.x, by2, camX, camY, w, h)

    if (use3dArchitecture) {
      val bHeightZ = when {
        isMonolithBld -> 0.44f
        isVaultBld || isBankBld || isHiveBld -> 0.34f
        isGentekBld || isBunkerBld || isViaductBld || isEdenianBld -> 0.29f
        else -> 0.25f
      }
      val gBL = world3dToScreen(b.x, b.y, 0f, camX, camY, w, h)
      val gBR = world3dToScreen(bx2, b.y, 0f, camX, camY, w, h)
      val gFR = world3dToScreen(bx2, by2, 0f, camX, camY, w, h)
      val gFL = world3dToScreen(b.x, by2, 0f, camX, camY, w, h)

      val rBL = world3dToScreen(b.x, b.y, bHeightZ, camX, camY, w, h)
      val rBR = world3dToScreen(bx2, b.y, bHeightZ, camX, camY, w, h)
      val rFR = world3dToScreen(bx2, by2, bHeightZ, camX, camY, w, h)
      val rFL = world3dToScreen(b.x, by2, bHeightZ, camX, camY, w, h)

      val minX = minOf(gBL.x, gFL.x, rBL.x, rFL.x)
      val maxX = maxOf(gBR.x, gFR.x, rBR.x, rFR.x)
      val minY = minOf(rBL.y, rBR.y, rFL.y, rFR.y)
      val maxY = maxOf(gFL.y, gFR.y, gBL.y, gBR.y)
      if (maxX < -70f || minX > w + 70f || maxY < -70f || minY > h + 70f) continue

      // 3D Ground Contact Drop Shadow polygon
      val sFL = world3dToScreen(b.x + 0.08f, by2 + 0.06f, 0f, camX, camY, w, h)
      val sFR = world3dToScreen(bx2 + 0.08f, by2 + 0.06f, 0f, camX, camY, w, h)
      val sBR = world3dToScreen(bx2 + 0.08f, b.y + 0.06f, 0f, camX, camY, w, h)
      val shadowPoly = Path().apply {
        moveTo(gFL.x, gFL.y); lineTo(sFL.x, sFL.y); lineTo(sFR.x, sFR.y); lineTo(sBR.x, sBR.y); lineTo(gBR.x, gBR.y); close()
      }
      drawPath(shadowPoly, color = Color.Black.copy(alpha = 0.44f))

      val wallBaseCol = when {
        isMonolithBld && b.name.contains("Emerald", ignoreCase = true) -> Color(0xFF0A472A)
        isMonolithBld && b.name.contains("Cobalt", ignoreCase = true) -> Color(0xFF0F2C6E)
        isMonolithBld && b.name.contains("Crimson", ignoreCase = true) -> Color(0xFF5A0E1B)
        b.explored -> Color(0xFF122C34)
        else -> Color(0xFF10192D)
      }
      val wallSideCol = lerp(wallBaseCol, Color.Black, 0.36f)
      val roofCol = lerp(wallBaseCol, Color.White, 0.14f)

      // Interior Floor + Themed Furnishings when player enters this building!
      if (playerInsideBld) {
        val intFloorPoly = Path().apply {
          moveTo(gBL.x, gBL.y); lineTo(gBR.x, gBR.y); lineTo(gFR.x, gFR.y); lineTo(gFL.x, gFL.y); close()
        }
        drawPath(intFloorPoly, color = Color(0xFF0B1424).copy(alpha = 0.94f))
        drawPath(intFloorPoly, color = strokeCol.copy(alpha = 0.85f), style = Stroke(width = 2.4f * midScale))
        val midTop = Offset((gBL.x + gBR.x) * 0.5f, (gBL.y + gBR.y) * 0.5f)
        val midBot = Offset((gFL.x + gFR.x) * 0.5f, (gFL.y + gFR.y) * 0.5f)
        val midLeft = Offset((gBL.x + gFL.x) * 0.5f, (gBL.y + gFL.y) * 0.5f)
        val midRight = Offset((gBR.x + gFR.x) * 0.5f, (gBR.y + gFR.y) * 0.5f)
        drawLine(strokeCol.copy(alpha = 0.30f), midTop, midBot, strokeWidth = 1.4f * midScale)
        drawLine(strokeCol.copy(alpha = 0.30f), midLeft, midRight, strokeWidth = 1.4f * midScale)
        // Back wall interior console & themed centerpiece
        val termPos = world3dToScreen(bCenterX, b.y + b.height * 0.30f, 0.03f, camX, camY, w, h)
        val termCol = if (b.interiorRestockCdTicks <= 0f) Color(0xFF00E676) else strokeCol
        drawCircle(termCol.copy(alpha = 0.28f), radius = 13f * midScale, center = termPos)
        drawRect(termCol, topLeft = Offset(termPos.x - 8f * midScale, termPos.y - 5f * midScale), size = Size(16f * midScale, 10f * midScale))
        val sidePropL = world3dToScreen(b.x + b.width * 0.22f, b.y + b.height * 0.45f, 0.02f, camX, camY, w, h)
        val sidePropR = world3dToScreen(b.x + b.width * 0.78f, b.y + b.height * 0.45f, 0.02f, camX, camY, w, h)
        val propCol = when (b.interiorKind) {
          "vault" -> Color(0xFFFFD54F)
          "station" -> Color(0xFF29B6F6)
          "lab" -> Color(0xFF00E5FF)
          "shrine" -> Color(0xFF00E676)
          else -> Color(0xFFFF9100)
        }
        drawCircle(propCol, radius = 4.8f * midScale, center = sidePropL)
        drawCircle(propCol, radius = 4.8f * midScale, center = sidePropR)
      }

      // Backface-culled 3D Left or Right Sidewall relative to camera X (cut away alpha when player is inside)
      val camWorldCenterX = camX + 0.5f
      if (camWorldCenterX < bCenterX - 0.02f) {
        val leftSide = Path().apply {
          moveTo(gBL.x, gBL.y); lineTo(gFL.x, gFL.y); lineTo(rFL.x, rFL.y); lineTo(rBL.x, rBL.y); close()
        }
        drawPath(leftSide, color = wallSideCol.copy(alpha = if (playerInsideBld) 0.22f else 1f))
        drawPath(leftSide, color = strokeCol.copy(alpha = 0.65f), style = Stroke(width = 1.6f * midScale))
      } else if (camWorldCenterX > bCenterX + 0.02f) {
        val rightSide = Path().apply {
          moveTo(gFR.x, gFR.y); lineTo(gBR.x, gBR.y); lineTo(rBR.x, rBR.y); lineTo(rFR.x, rFR.y); close()
        }
        drawPath(rightSide, color = wallSideCol.copy(alpha = if (playerInsideBld) 0.22f else 1f))
        drawPath(rightSide, color = strokeCol.copy(alpha = 0.65f), style = Stroke(width = 1.6f * midScale))
      }

      // Front 3D Facade Wall + Multi-Row Windows & Illuminated Enterable Doorway
      val frontFace = Path().apply {
        moveTo(gFL.x, gFL.y); lineTo(gFR.x, gFR.y); lineTo(rFR.x, rFR.y); lineTo(rFL.x, rFL.y); close()
      }
      drawPath(frontFace, color = wallBaseCol.copy(alpha = if (playerInsideBld) 0.18f else 1f))
      drawPath(frontFace, color = strokeCol.copy(alpha = if (playerInsideBld) 0.45f else 0.85f), style = Stroke(width = 2.0f * midScale))

      if (!playerInsideBld) {
        for (row in 1..2) {
          val rowFrac = row * 0.30f
          for (colWin in 0..2) {
            val wf = 0.18f + colWin * 0.32f
            val wxA = gFL.x + (gFR.x - gFL.x) * (wf - 0.06f)
            val wxB = gFL.x + (gFR.x - gFL.x) * (wf + 0.06f)
            val wyTop = (gFL.y + (rFL.y - gFL.y) * (rowFrac + 0.12f))
            val wyBot = (gFL.y + (rFL.y - gFL.y) * rowFrac)
            drawLine(strokeCol.copy(alpha = 0.62f), Offset(wxA, (wyTop + wyBot) * 0.5f), Offset(wxB, (wyTop + wyBot) * 0.5f), strokeWidth = 4.2f * midScale)
          }
        }
      }
      val doorL = Offset(gFL.x + (gFR.x - gFL.x) * 0.39f, gFL.y)
      val doorR = Offset(gFL.x + (gFR.x - gFL.x) * 0.61f, gFL.y)
      val doorTopY = gFL.y + (rFL.y - gFL.y) * 0.30f
      val doorPoly = Path().apply {
        moveTo(doorL.x, doorL.y); lineTo(doorR.x, doorR.y); lineTo(doorR.x, doorTopY); lineTo(doorL.x, doorTopY); close()
      }
      drawPath(doorPoly, color = Color(0xFF00E676).copy(alpha = 0.35f + pulse * 0.25f))
      drawPath(doorPoly, color = strokeCol.copy(alpha = 0.92f), style = Stroke(width = 1.8f * midScale))
      // Welcome Doorway Pad in front of entrance
      val padCenter = world3dToScreen(bCenterX, by2 + 0.06f, 0f, camX, camY, w, h)
      drawCircle(Color(0xFF00E676).copy(alpha = 0.28f + pulse * 0.22f), radius = 8f * midScale, center = padCenter)
      drawCircle(Color(0xFF00E676), radius = 3.2f * midScale, center = padCenter)

      // 3D Top Roof Polygon (Cut away transparently when player is inside!)
      val roofPoly = Path().apply {
        moveTo(rBL.x, rBL.y); lineTo(rBR.x, rBR.y); lineTo(rFR.x, rFR.y); lineTo(rFL.x, rFL.y); close()
      }
      drawPath(roofPoly, color = roofCol.copy(alpha = roofAlphaMult))
      drawPath(roofPoly, color = strokeCol.copy(alpha = if (playerInsideBld) 0.48f else 1f), style = Stroke(width = if (b.explored) 3.0f * midScale else 2.2f * midScale))

      val sw = (rFR.x - rFL.x).coerceAtLeast(18f * resScale)
      val sh = (rFL.y - rBL.y).coerceAtLeast(14f * resScale)
      val center = Offset((rBL.x + rBR.x + rFR.x + rFL.x) * 0.25f, (rBL.y + rBR.y + rFR.y + rFL.y) * 0.25f)
      if (!playerInsideBld) {
        if (glowOn) drawCircle(strokeCol.copy(alpha = 0.22f + pulse * 0.14f), radius = 18f * midScale, center = center)
        when {
          isGentekBld -> {
            drawPath(roofPoly, color = Color(0xFFFF6D00), style = Stroke(width = 3.2f * midScale))
            drawLine(Color(0xFFFF6D00), Offset(center.x - 14f * midScale, center.y - 8f * midScale), Offset(center.x + 14f * midScale, center.y + 8f * midScale), strokeWidth = 2.6f * midScale)
            drawLine(Color(0xFF212121), Offset(center.x - 14f * midScale, center.y + 8f * midScale), Offset(center.x + 14f * midScale, center.y - 8f * midScale), strokeWidth = 3f * midScale)
          }
          isBunkerBld -> {
            val rB = 11f * midScale
            drawCircle(Color(0xFF0A0D14), radius = rB, center = center)
            drawCircle(Color.White, radius = rB, center = center, style = Stroke(width = 2f * midScale))
            for (ray in 0..3) {
              val a = ray * (PI.toFloat() / 4f)
              drawLine(Color.White, Offset(center.x - cos(a) * rB, center.y - sin(a) * rB), Offset(center.x + cos(a) * rB, center.y + sin(a) * rB), strokeWidth = 1.6f * midScale)
            }
          }
          isMonolithBld -> {
            val roofMidBack = Offset((rBL.x + rBR.x) * 0.5f, (rBL.y + rBR.y) * 0.5f)
            val roofMidFront = Offset((rFL.x + rFR.x) * 0.5f, (rFL.y + rFR.y) * 0.5f)
            val frontMidBot = Offset((gFL.x + gFR.x) * 0.5f, (gFL.y + gFR.y) * 0.5f)
            drawLine(Color(0xFF00E5FF), roofMidBack, roofMidFront, strokeWidth = 5f * midScale)
            drawLine(Color(0xFF00E5FF), roofMidFront, frontMidBot, strokeWidth = 5f * midScale)
            drawCircle(Color(0xFFFF9100), radius = 5.5f * midScale, center = center)
          }
          isVaultBld -> {
            val dSz = 11f * midScale
            val dPath = Path().apply {
              moveTo(center.x, center.y - dSz); lineTo(center.x + dSz * 0.8f, center.y)
              lineTo(center.x, center.y + dSz); lineTo(center.x - dSz * 0.8f, center.y); close()
            }
            drawPath(dPath, color = Color(0xFF40C4FF))
            drawPath(dPath, color = Color(0xFFFFD54F), style = Stroke(width = 2.2f * midScale))
          }
          isBankBld -> {
            for (colIdx in -1..1) {
              drawRect(color = Color(0xFFFFD54F), topLeft = Offset(center.x + colIdx * 6.5f * midScale - 2f * midScale, center.y - 7f * midScale), size = Size(4f * midScale, 14f * midScale))
            }
            drawCircle(Color(0xFF00E676), radius = 12f * midScale, center = center, style = Stroke(width = 2.2f * midScale))
          }
          isHiveBld -> {
            val domeR = 13f * midScale
            drawCircle(Color(0xFF006064).copy(alpha = 0.85f), radius = domeR, center = center)
            drawCircle(Color(0xFF00E5FF), radius = domeR, center = center, style = Stroke(width = 2.4f * midScale))
            drawLine(Color(0xFF00E5FF), Offset(center.x - domeR, center.y), Offset(center.x + domeR, center.y), strokeWidth = 1.6f * midScale)
            drawLine(Color(0xFF00E5FF), Offset(center.x, center.y - domeR), Offset(center.x, center.y + domeR), strokeWidth = 1.6f * midScale)
          }
          isViaductBld -> {
            drawLine(Color(0xFF00E5FF), Offset(center.x - 14f * midScale, center.y + 6f * midScale), Offset(center.x, center.y - 10f * midScale), strokeWidth = 3f * midScale)
            drawLine(Color(0xFF00E5FF), Offset(center.x, center.y - 10f * midScale), Offset(center.x + 14f * midScale, center.y + 6f * midScale), strokeWidth = 3f * midScale)
            drawCircle(Color(0xFF40C4FF), radius = 4f * midScale, center = center)
          }
          isSubwayBld -> {
            for (railSlot in -2..2) {
              drawRect(Color(0xFF29B6F6), topLeft = Offset(center.x + railSlot * 5f * midScale - 1.5f * midScale, center.y - 6f * midScale), size = Size(3f * midScale, 12f * midScale))
            }
            drawCircle(Color(0xFFFF9100), radius = 4.5f * midScale, center = Offset(center.x, center.y + 8f * midScale))
          }
          isEdenianBld -> {
            drawCircle(Color(0xFF1B5E20), radius = 12f * midScale, center = center)
            drawCircle(Color(0xFF00E676), radius = 12f * midScale, center = center, style = Stroke(width = 2.2f * midScale))
            drawCircle(Color(0xFFFFD54F), radius = 2.4f * midScale, center = Offset(center.x - 4f * midScale, center.y - 1f * midScale))
            drawCircle(Color(0xFFFFD54F), radius = 2.4f * midScale, center = Offset(center.x + 4f * midScale, center.y - 1f * midScale))
          }
          isDoomsdayBld -> {
            val rD = 12f * midScale
            drawCircle(Color(0xFF14261B), radius = rD, center = center)
            drawCircle(Color(0xFFF5EFE6), radius = rD, center = center, style = Stroke(width = 2.2f * midScale))
            for (angDeg in listOf(-45f, 45f, 135f, 225f)) {
              val rad = angDeg * PI.toFloat() / 180f
              drawLine(Color(0xFFF5EFE6), Offset(center.x + cos(rad) * rD * 0.7f, center.y + sin(rad) * rD * 0.7f), Offset(center.x + cos(rad) * (rD + 5f * midScale), center.y + sin(rad) * (rD + 5f * midScale)), strokeWidth = 2.6f * midScale, cap = StrokeCap.Round)
            }
            drawCircle(Color(0xFFFF3D00), radius = 4.5f * midScale, center = center)
          }
          else -> drawCircle(strokeCol, radius = 6f * midScale, center = center)
        }
      }
      if (!b.explored) {
        val barW = (sw * 0.72f).coerceAtLeast(36f * midScale)
        val barX = center.x - barW * 0.5f
        val barY = minOf(rBL.y, rBR.y) - 10f * midScale
        drawRoundRect(color = Color(0xFF05070C), topLeft = Offset(barX - 1f, barY - 1f), size = Size(barW + 2f, 7f * midScale), cornerRadius = CornerRadius(3f, 3f))
        drawRoundRect(color = if (b.breachProgress > 0f) Color(0xFF00E676) else Color(0xFFFFAB40).copy(alpha = 0.7f), topLeft = Offset(barX, barY), size = Size((barW * b.breachProgress.coerceIn(0.08f, 1f)), 5f * midScale), cornerRadius = CornerRadius(2f, 2f))
      }
      if (b.lootCachesRemaining > 0) {
        for (cIdx in 0 until b.lootCachesRemaining) {
          drawCircle(Color(0xFFFFD54F), radius = 3f * midScale, center = Offset(center.x + (cIdx - 0.5f) * 9f * midScale, center.y + sh * 0.22f))
        }
      }
    } else {
      val tl = floorTL
      val br = floorBR
      val sw = (br.x - tl.x).coerceAtLeast(18f * resScale)
      val sh = (br.y - tl.y).coerceAtLeast(14f * resScale)
      if (tl.x + sw < -60f || tl.x > w + 60f || tl.y + sh < -60f || tl.y > h + 60f) continue

      val extrudeH = (26f * midScale).coerceAtLeast(12f * resScale)
      drawRoundRect(color = Color.Black.copy(alpha = 0.45f), topLeft = Offset(tl.x + 8f, tl.y + 8f), size = Size(sw, sh), cornerRadius = CornerRadius(10f, 10f))
      drawRoundRect(
        color = if (playerInsideBld) Color(0xFF0B1528) else Color(0xFF0D1322),
        topLeft = Offset(tl.x, tl.y),
        size = Size(sw, sh),
        cornerRadius = CornerRadius(8f, 8f),
      )
      if (playerInsideBld) {
        // Cutaway illuminated interior floor grid & themed console in Top-Down / 2.5D mode
        drawLine(strokeCol.copy(alpha = 0.35f), Offset(tl.x + sw * 0.5f, tl.y), Offset(tl.x + sw * 0.5f, tl.y + sh), strokeWidth = 1.6f * midScale)
        drawLine(strokeCol.copy(alpha = 0.35f), Offset(tl.x, tl.y + sh * 0.5f), Offset(tl.x + sw, tl.y + sh * 0.5f), strokeWidth = 1.6f * midScale)
        val intConsole = Offset(tl.x + sw * 0.5f, tl.y + sh * 0.30f)
        val termCol = if (b.interiorRestockCdTicks <= 0f) Color(0xFF00E676) else strokeCol
        drawCircle(termCol.copy(alpha = 0.28f), radius = 12f * midScale, center = intConsole)
        drawRect(termCol, topLeft = Offset(intConsole.x - 7f * midScale, intConsole.y - 4f * midScale), size = Size(14f * midScale, 8f * midScale))
        drawCircle(Color(0xFFFFD54F), radius = 4f * midScale, center = Offset(tl.x + sw * 0.22f, tl.y + sh * 0.45f))
        drawCircle(Color(0xFFFFD54F), radius = 4f * midScale, center = Offset(tl.x + sw * 0.78f, tl.y + sh * 0.45f))
      }
      val winY = tl.y + sh - 10f
      for (win in 0..2) {
        drawRect(color = strokeCol.copy(alpha = if (playerInsideBld) 0.22f else 0.55f), topLeft = Offset(tl.x + sw * (0.14f + win * 0.30f), winY), size = Size(sw * 0.12f, 5f))
      }
      val roofTL = Offset(tl.x + 2f, tl.y - extrudeH)
      if (!playerInsideBld) {
        drawRoundRect(color = if (b.explored) Color(0xFF132D36).copy(alpha = 0.92f) else Color(0xFF17223B).copy(alpha = 0.92f), topLeft = roofTL, size = Size(sw - 4f, sh * 0.85f), cornerRadius = CornerRadius(10f, 10f))
      }
      drawRoundRect(
        color = strokeCol.copy(alpha = if (playerInsideBld) 0.38f else 0.88f),
        topLeft = if (playerInsideBld) Offset(tl.x, tl.y) else roofTL,
        size = if (playerInsideBld) Size(sw, sh) else Size(sw - 4f, sh * 0.85f),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = if (b.explored) 3f else 2.2f),
      )
      if (!playerInsideBld) {
        drawLine(strokeCol.copy(alpha = 0.65f), Offset(tl.x, tl.y + sh), Offset(roofTL.x, roofTL.y + sh * 0.85f), strokeWidth = 2f)
        drawLine(strokeCol.copy(alpha = 0.65f), Offset(tl.x + sw, tl.y + sh), Offset(roofTL.x + sw - 4f, roofTL.y + sh * 0.85f), strokeWidth = 2f)
      }
      // Illuminated Open Doorway Mat
      drawRect(color = Color(0xFF00E676), topLeft = Offset(tl.x + sw * 0.37f, tl.y + sh - 4f), size = Size(sw * 0.26f, 6f))
      val center = Offset(roofTL.x + (sw - 4f) * 0.5f, roofTL.y + sh * 0.42f)
      if (!playerInsideBld) {
        if (glowOn) drawCircle(strokeCol.copy(alpha = 0.22f + pulse * 0.14f), radius = 18f * midScale, center = center)
        drawCircle(strokeCol, radius = 6f * midScale, center = center)
      }
      if (!b.explored) {
        val barW = (sw * 0.72f).coerceAtLeast(36f * midScale)
        val barX = center.x - barW * 0.5f
        val barY = roofTL.y - 10f * midScale
        drawRoundRect(color = Color(0xFF05070C), topLeft = Offset(barX - 1f, barY - 1f), size = Size(barW + 2f, 7f * midScale), cornerRadius = CornerRadius(3f, 3f))
        drawRoundRect(color = if (b.breachProgress > 0f) Color(0xFF00E676) else Color(0xFFFFAB40).copy(alpha = 0.7f), topLeft = Offset(barX, barY), size = Size((barW * b.breachProgress.coerceIn(0.08f, 1f)), 5f * midScale), cornerRadius = CornerRadius(2f, 2f))
      }
      if (b.lootCachesRemaining > 0) {
        for (cIdx in 0 until b.lootCachesRemaining) {
          drawCircle(Color(0xFFFFD54F), radius = 3f * midScale, center = Offset(center.x + (cIdx - 0.5f) * 9f * midScale, roofTL.y + 8f * midScale))
        }
      }
    }
  }

  // 4. Electric & Fire Traps projected in 2.5D
  for (i in 0 until sim.traps.size) {
    val trap = sim.traps.getOrNull(i) ?: continue
    val p = worldToPerspectiveScreen(trap.x, trap.y, camX, camY, w, h)
    val depthOnly = perspectiveScaleForRelY(trap.y - camY)
    val scale = depthOnly * resScale
    val radPx = trap.radius * worldAxis * depthOnly
    if (p.x + radPx < -30f || p.x - radPx > w + 30f || p.y + radPx < -30f || p.y - radPx > h + 30f) continue

    val baseCol = trap.kind.color
    val activeAlpha = if (trap.activeTicks > 0f) 0.36f else if (trap.cooldownTicks > 0f) 0.10f else 0.22f
    drawOval(baseCol.copy(alpha = activeAlpha), topLeft = Offset(p.x - radPx, p.y - radPx * PERSP_Y_FORESHORTEN), size = Size(radPx * 2f, radPx * 2f * PERSP_Y_FORESHORTEN))
    drawOval(baseCol.copy(alpha = 0.85f), topLeft = Offset(p.x - radPx, p.y - radPx * PERSP_Y_FORESHORTEN), size = Size(radPx * 2f, radPx * 2f * PERSP_Y_FORESHORTEN), style = Stroke(width = 2.2f * scale))
    if (trap.kind == ArenaTrapKind.ELECTRIC) {
      drawLine(Color.White, Offset(p.x - 9f * scale, p.y - 7f * scale), Offset(p.x + 4f * scale, p.y), strokeWidth = 2.5f * scale)
      drawLine(baseCol, Offset(p.x + 4f * scale, p.y), Offset(p.x - 5f * scale, p.y + 9f * scale), strokeWidth = 2.5f * scale)
    } else {
      drawCircle(Color(0xFFFFD54F), radius = (6.5f + pulse * 3f) * scale, center = p)
      drawCircle(baseCol, radius = 12f * scale, center = p, style = Stroke(width = 2.2f * scale))
    }
  }

  // 4b. Overhead Tactical Zip Lines
  for (i in 0 until sim.zipLines.size) {
    val z = sim.zipLines.getOrNull(i) ?: continue
    val p1 = worldToPerspectiveScreen(z.x1, z.y1, camX, camY, w, h)
    val p2 = worldToPerspectiveScreen(z.x2, z.y2, camX, camY, w, h)
    val s1 = perspectiveScaleForRelY(z.y1 - camY, w, h)
    val s2 = perspectiveScaleForRelY(z.y2 - camY, w, h)
    val t1 = Offset(p1.x, p1.y - 36f * s1)
    val t2 = Offset(p2.x, p2.y - 36f * s2)
    drawLine(Color(0xFF05070C), p1, t1, strokeWidth = 5f * s1)
    drawLine(Color(0xFF05070C), p2, t2, strokeWidth = 5f * s2)
    drawLine(z.accentColor, p1, t1, strokeWidth = 2.4f * s1)
    drawLine(z.accentColor, p2, t2, strokeWidth = 2.4f * s2)
    drawLine(Color(0xFF05070C), t1, t2, strokeWidth = 4.6f)
    drawLine(z.accentColor, t1, t2, strokeWidth = 2.2f)
    val trolleyFrac = if (sim.activeZipLine?.id == z.id) sim.zipProgress else sim.animCycle01(0.015f, i * 0.3f)
    val trolley = Offset(t1.x + (t2.x - t1.x) * trolleyFrac, t1.y + (t2.y - t1.y) * trolleyFrac)
    drawCircle(Color(0xFF05070C), radius = 6f * ((s1 + s2) * 0.5f), center = trolley)
    drawCircle(Color(0xFF00E5FF), radius = 4f * ((s1 + s2) * 0.5f), center = trolley)
  }

  // 4b2. World Rail Tracks, Maglev Guideways, Streetcar Wires & Moving Trains/Trams/Trolleys/Buses
  drawTransitLinesAndVehicles(
    sim = sim,
    camX = camX,
    camY = camY,
    glowOn = glowOn,
    pulse = pulse,
  )

  // 4c. Teleporter Pads & Swirling Dimensional Portals
  for (i in 0 until sim.teleporters.size) {
    val tp = sim.teleporters.getOrNull(i) ?: continue
    val p = worldToPerspectiveScreen(tp.x, tp.y, camX, camY, w, h)
    val scale = perspectiveScaleForRelY(tp.y - camY, w, h)
    if (p.x < -50f || p.x > w + 50f || p.y < -50f || p.y > h + 50f) continue
    val ready = tp.cooldownTicks <= 0f
    val rx = 24f * scale
    val ry = 15f * scale
    if (glowOn && ready) drawCircle(tp.accentColor.copy(alpha = 0.25f + pulse * 0.16f), radius = 26f * scale, center = p)
    drawOval(Color(0xFF081424), topLeft = Offset(p.x - rx, p.y - ry), size = Size(rx * 2f, ry * 2f))
    drawOval(if (ready) tp.accentColor else tp.accentColor.copy(alpha = 0.35f), topLeft = Offset(p.x - rx, p.y - ry), size = Size(rx * 2f, ry * 2f), style = Stroke(width = 3f * scale))
    drawOval(Color.White.copy(alpha = 0.8f), topLeft = Offset(p.x - rx * 0.52f, p.y - ry * 0.52f), size = Size(rx * 1.04f, ry * 1.04f), style = Stroke(width = 2f * scale))
    if (ready) {
      drawLine(tp.accentColor.copy(alpha = 0.45f), Offset(p.x, p.y), Offset(p.x, p.y - 36f * scale), strokeWidth = 4f * scale)
    }
  }
  for (i in 0 until sim.portals.size) {
    val pt = sim.portals.getOrNull(i) ?: continue
    val p = worldToPerspectiveScreen(pt.x, pt.y, camX, camY, w, h)
    val scale = perspectiveScaleForRelY(pt.y - camY, w, h)
    if (p.x < -60f || p.x > w + 60f || p.y < -60f || p.y > h + 60f) continue
    val ready = pt.cooldownTicks <= 0f
    val archCenter = Offset(p.x, p.y - 22f * scale)
    val rW = 19f * scale
    val rH = 26f * scale
    if (glowOn && ready) drawCircle(pt.accentColor.copy(alpha = 0.26f + pulse * 0.2f), radius = 32f * scale, center = archCenter)
    drawOval(Color(0xFF140729), topLeft = Offset(archCenter.x - rW, archCenter.y - rH), size = Size(rW * 2f, rH * 2f))
    drawOval(pt.accentColor, topLeft = Offset(archCenter.x - rW, archCenter.y - rH), size = Size(rW * 2f, rH * 2f), style = Stroke(width = 3.5f * scale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))))
    drawCircle(Color(0xFF00E5FF).copy(alpha = 0.85f), radius = (9f + pulse * 3f) * scale, center = archCenter)
    drawCircle(Color.White, radius = 4f * scale, center = archCenter)
  }

  // 5. Interactive Pack-a-Punch, Perk Machines, Ammo Crates & Mystery Box
  for (i in 0 until sim.worldStations.size) {
    val st = sim.worldStations.getOrNull(i) ?: continue
    val p = worldToPerspectiveScreen(st.x, st.y, camX, camY, w, h)
    val scale = perspectiveScaleForRelY(st.y - camY, w, h)
    if (p.x < -50f || p.x > w + 50f || p.y < -50f || p.y > h + 50f) continue
    val stCol = st.kind.color
    val ready = st.cooldownTicks <= 0f
    if (glowOn && ready) drawCircle(stCol.copy(alpha = 0.25f + pulse * 0.18f), radius = 20f * scale, center = p)
    val boxW = if (st.kind == ArenaStationKind.MYSTERY_BOX || st.kind == ArenaStationKind.TERMINAL_COMPUTER) 34f * scale else 24f * scale
    val boxH = when (st.kind) {
      ArenaStationKind.PACK_A_PUNCH -> 30f * scale
      ArenaStationKind.PERK_MACHINE -> 32f * scale
      ArenaStationKind.AMMO_CRATE -> 16f * scale
      ArenaStationKind.MYSTERY_BOX -> 22f * scale
      ArenaStationKind.TERMINAL_COMPUTER -> 32f * scale
    }
    if (st.kind == ArenaStationKind.MYSTERY_BOX && ready) {
      drawLine(Color(0xFFFFD54F).copy(alpha = 0.35f + pulse * 0.25f), Offset(p.x, p.y - boxH), Offset(p.x, p.y - 84f * scale), strokeWidth = 8f * scale, cap = StrokeCap.Round)
    } else if (st.kind == ArenaStationKind.TERMINAL_COMPUTER && ready) {
      drawLine(Color(0xFF00E5FF).copy(alpha = 0.40f + pulse * 0.25f), Offset(p.x, p.y - boxH), Offset(p.x, p.y - 88f * scale), strokeWidth = 5f * scale, cap = StrokeCap.Round)
    }
    drawRoundRect(
      color = when (st.kind) {
        ArenaStationKind.MYSTERY_BOX -> Color(0xFF281709)
        ArenaStationKind.TERMINAL_COMPUTER -> Color(0xFF071220)
        else -> Color(0xFF101829)
      },
      topLeft = Offset(p.x - boxW * 0.5f, p.y - boxH),
      size = Size(boxW, boxH),
      cornerRadius = CornerRadius(5f, 5f),
    )
    drawRoundRect(
      color = if (ready) stCol else stCol.copy(alpha = 0.35f),
      topLeft = Offset(p.x - boxW * 0.5f, p.y - boxH),
      size = Size(boxW, boxH),
      cornerRadius = CornerRadius(5f, 5f),
      style = Stroke(width = 2.6f * scale),
    )
    if (st.kind == ArenaStationKind.MYSTERY_BOX) {
      drawLine(Color(0xFFFFD54F), Offset(p.x - boxW * 0.45f, p.y - boxH * 0.52f), Offset(p.x + boxW * 0.45f, p.y - boxH * 0.52f), strokeWidth = 2.2f * scale)
      drawCircle(Color(0xFFFFD54F), radius = 3.5f * scale, center = Offset(p.x, p.y - boxH * 0.52f))
    } else if (st.kind == ArenaStationKind.TERMINAL_COMPUTER) {
      // Dual glowing monitors + keyboard shelf
      drawRect(Color(0xFF00E5FF).copy(alpha = 0.85f), Offset(p.x - 13f * scale, p.y - boxH + 4f * scale), Size(11f * scale, 8f * scale))
      drawRect(Color(0xFF38BDF8).copy(alpha = 0.85f), Offset(p.x + 2f * scale, p.y - boxH + 4f * scale), Size(11f * scale, 8f * scale))
      drawLine(Color(0xFF00E5FF), Offset(p.x - 12f * scale, p.y - 6f * scale), Offset(p.x + 12f * scale, p.y - 6f * scale), strokeWidth = 2.2f * scale)
      drawCircle(Color(0xFF00E5FF), radius = 3.5f * scale, center = Offset(p.x, p.y - boxH - 6f * scale))
    } else {
      drawCircle(Color.White, radius = 4f * scale, center = Offset(p.x, p.y - boxH * 0.5f))
    }
  }

  // 6. Rarity-Colored 3D Loot Crates (higher rarity inside Hazards & Outer Frontier!)
  for (i in 0 until sim.lootCrates.size) {
    val crate = sim.lootCrates.getOrNull(i) ?: continue
    if (crate.opened) continue
    val p = worldToPerspectiveScreen(crate.x, crate.y, camX, camY, w, h)
    val scale = perspectiveScaleForRelY(crate.y - camY, w, h)
    if (p.x < -40f || p.x > w + 40f || p.y < -40f || p.y > h + 40f) continue
    val cCol = Color(crate.rarity.colorHex)
    if (crate.fromHazard || crate.rarity.rank >= 3) {
      drawLine(cCol.copy(alpha = 0.38f + pulse * 0.22f), Offset(p.x, p.y - 6f * scale), Offset(p.x, p.y - 54f * scale), strokeWidth = 5f * scale, cap = StrokeCap.Round)
    }
    drawRoundRect(
      color = Color(0xFF151C2C),
      topLeft = Offset(p.x - 13f * scale, p.y - 12f * scale),
      size = Size(26f * scale, 16f * scale),
      cornerRadius = CornerRadius(4f, 4f),
    )
    drawRoundRect(
      color = cCol,
      topLeft = Offset(p.x - 13f * scale, p.y - 12f * scale),
      size = Size(26f * scale, 16f * scale),
      cornerRadius = CornerRadius(4f, 4f),
      style = Stroke(width = 2.5f * scale),
    )
    drawLine(Color(0xFFFFD54F), Offset(p.x - 13f * scale, p.y - 5f * scale), Offset(p.x + 13f * scale, p.y - 5f * scale), strokeWidth = 2f * scale)
  }

  // 7. Character-Sized Patterned Cat & Dog Easter Eggs
  for (i in 0 until sim.catEasterEggs.size) {
    val cat = sim.catEasterEggs.getOrNull(i) ?: continue
    if (cat.found) continue
    val p = worldToPerspectiveScreen(cat.x, cat.y, camX, camY, w, h)
    val scale = perspectiveScaleForRelY(cat.y - camY, w, h)
    if (p.x < -80f || p.x > w + 80f || p.y < -90f || p.y > h + 80f) continue
    drawCharacterStyleCompanion(
      center = p,
      scale = scale,
      isDog = false,
      pattern = cat.pattern,
      primaryCol = Color(cat.primaryHex),
      secondaryCol = Color(cat.secondaryHex),
      accentCol = Color(cat.accentHex),
      animPhase = sim.animRad(0.10f, i.toFloat()),
      glowOn = glowOn,
      pulse = pulse,
    )
  }
  for (i in 0 until sim.dogEasterEggs.size) {
    val dog = sim.dogEasterEggs.getOrNull(i) ?: continue
    if (dog.found) continue
    val p = worldToPerspectiveScreen(dog.x, dog.y, camX, camY, w, h)
    val scale = perspectiveScaleForRelY(dog.y - camY, w, h)
    if (p.x < -80f || p.x > w + 80f || p.y < -90f || p.y > h + 80f) continue
    drawCharacterStyleCompanion(
      center = p,
      scale = scale,
      isDog = true,
      pattern = dog.pattern,
      primaryCol = Color(dog.primaryHex),
      secondaryCol = Color(dog.secondaryHex),
      accentCol = Color(dog.accentHex),
      animPhase = sim.animRad(0.11f, i + 1.5f),
      glowOn = glowOn,
      pulse = pulse,
    )
  }

  // 7b. 7 Remade Sketchbook Drawing Easter Egg Relics
  for (i in 0 until sim.drawingEasterEggs.size) {
    val relic = sim.drawingEasterEggs.getOrNull(i) ?: continue
    if (relic.found) continue
    val p = worldToPerspectiveScreen(relic.x, relic.y, camX, camY, w, h)
    val scale = perspectiveScaleForRelY(relic.y - camY, w, h)
    if (p.x < -60f || p.x > w + 60f || p.y < -60f || p.y > h + 60f) continue
    drawSketchbookRelic(center = p, scale = scale, kind = relic.kind, accent = relic.accentColor, pulse = pulse, glowOn = glowOn, animTimeTicks = sim.simTimeTicks)
  }

  // 8. Customizable Player Base Citadel Keep, Energy Shield Dome & Automated Turrets
  val basePt = worldToPerspectiveScreen(sim.baseX, sim.baseY, camX, camY, w, h)
  if (basePt.x in -180f * resScale..w + 180f * resScale && basePt.y in -180f * resScale..h + 180f * resScale) {
    val bScale = perspectiveScaleForRelY(sim.baseY - camY, w, h)
    val baseSt = sim.progression.playerBaseState
    val bCol = if (sim.hudBaseRaidActive) Color(0xFFFF3D71) else Color(baseSt.primaryHex)
    val domeR = 62f * bScale
    if (glowOn) {
      drawCircle(bCol.copy(alpha = 0.16f + pulse * 0.12f), radius = domeR, center = basePt)
    }
    drawOval(
      color = bCol.copy(alpha = 0.90f),
      topLeft = Offset(basePt.x - domeR, basePt.y - domeR * 0.65f),
      size = Size(domeR * 2f, domeR * 1.3f),
      style = Stroke(width = if (sim.hudBaseRaidActive) 3.8f * bScale else 2.8f * bScale),
    )
    // Citadel Fortress Core + Battlements
    val kw = 50f * bScale
    val kh = 38f * bScale
    drawRoundRect(
      color = Color(0xFF0D1528),
      topLeft = Offset(basePt.x - kw * 0.5f, basePt.y - kh * 0.65f),
      size = Size(kw, kh),
      cornerRadius = CornerRadius(8f, 8f),
    )
    drawRoundRect(
      color = bCol,
      topLeft = Offset(basePt.x - kw * 0.5f, basePt.y - kh * 0.65f),
      size = Size(kw, kh),
      cornerRadius = CornerRadius(8f, 8f),
      style = Stroke(width = 3f * bScale),
    )
    // Castle Crenellations along top edge + Central Fortress Core Emblem
    for (merlon in -2..2) {
      drawRect(
        color = bCol,
        topLeft = Offset(basePt.x + merlon * (kw * 0.19f) - 3.5f * bScale, basePt.y - kh * 0.78f),
        size = Size(7f * bScale, 6f * bScale),
      )
    }
    drawCircle(Color(0xFFFFD54F), radius = 6.5f * bScale, center = Offset(basePt.x, basePt.y - kh * 0.15f))
    drawCircle(bCol, radius = 10f * bScale, center = Offset(basePt.x, basePt.y - kh * 0.15f), style = Stroke(width = 2f * bScale))
    // Twin Automated Defense Turret Pylons
    for (txOff in listOf(-kw * 0.44f, kw * 0.44f)) {
      val tp = Offset(basePt.x + txOff, basePt.y - kh * 0.52f)
      drawCircle(Color(0xFF1A2540), radius = 7f * bScale, center = tp)
      drawCircle(Color(0xFFFFD54F), radius = 4f * bScale, center = tp)
    }
    // Base Integrity Bar
    val hpPct = (sim.hudBaseHp.toFloat() / sim.hudBaseMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    drawRect(Color(0xFF1B2336), topLeft = Offset(basePt.x - 26f * bScale, basePt.y - kh * 0.98f), size = Size(52f * bScale, 5f * bScale))
    drawRect(Color(0xFF00E676), topLeft = Offset(basePt.x - 26f * bScale, basePt.y - kh * 0.98f), size = Size(52f * bScale * hpPct, 5f * bScale))
  }

  // 9. Automated Area Defense Turrets (perimeter bastions, gateways, and section sentinels)
  for (i in 0 until sim.defenseTurrets.size) {
    val turret = sim.defenseTurrets.getOrNull(i) ?: continue
    val p = worldToPerspectiveScreen(turret.x, turret.y, camX, camY, w, h)
    val tScale = perspectiveScaleForRelY(turret.y - camY, w, h)
    if (p.x < -80f || p.x > w + 80f || p.y < -80f || p.y > h + 80f) continue
    val tCol = turret.accentColor
    // Subtle detection range ring
    val rngPx = 28f * tScale
    drawOval(
      color = tCol.copy(alpha = 0.22f + pulse * 0.12f),
      topLeft = Offset(p.x - rngPx, p.y - rngPx * 0.65f),
      size = Size(rngPx * 2f, rngPx * 1.3f),
      style = Stroke(width = 1.6f * tScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
    )
    // Armored Pedestal
    drawCircle(Color(0xFF0F172A), radius = 12f * tScale, center = p)
    drawCircle(tCol, radius = 12f * tScale, center = p, style = Stroke(width = 2.6f * tScale))
    // Rotating Gun Barrel toward current target angle
    val bLen = 18f * tScale
    val tip = Offset(p.x + cos(turret.aimAngle) * bLen, p.y + sin(turret.aimAngle) * bLen * 0.72f)
    drawLine(Color(0xFFCFD8DC), p, tip, strokeWidth = 4.2f * tScale, cap = StrokeCap.Round)
    drawLine(tCol, p, tip, strokeWidth = 2f * tScale, cap = StrokeCap.Round)
    drawCircle(
      color = if (turret.muzzleFlashTicks > 0f) Color.White else tCol,
      radius = (if (turret.muzzleFlashTicks > 0f) 5.5f else 3.2f) * tScale,
      center = tip,
    )
    drawCircle(Color(0xFFFFD54F), radius = 4f * tScale, center = p)
  }
}

fun DrawScope.drawVacuumAndCollectibles(
  sim: ArenaSimState,
  camX: Float,
  camY: Float,
  glowOn: Boolean,
  pulse: Float,
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return

  // Expanding Magic Spell Nova & Thought/Spirit Healing Wave
  if (sim.magicWaveRadius > 0f) {
    val mp = worldToPerspectiveScreen(sim.playerX, sim.playerY, camX, camY, w, h)
    val mr = sim.magicWaveRadius * minOf(w, h) * 0.95f
    if (mr.isFinite() && mr > 0f) {
      drawOval(
        color = sim.magicWaveColor.copy(alpha = 0.72f),
        topLeft = Offset(mp.x - mr, mp.y - mr * 0.66f),
        size = Size(mr * 2f, mr * 1.32f),
        style = Stroke(width = 6f),
      )
    }
  }
  if (sim.spiritWaveRadius > 0f) {
    val sp = worldToPerspectiveScreen(sim.playerX, sim.playerY, camX, camY, w, h)
    val sr = sim.spiritWaveRadius * minOf(w, h) * 0.90f
    if (sr.isFinite() && sr > 0f) {
      drawOval(
        color = Color(0xFF00E676).copy(alpha = 0.78f),
        topLeft = Offset(sp.x - sr, sp.y - sr * 0.66f),
        size = Size(sr * 2f, sr * 1.32f),
        style = Stroke(width = 5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f))),
      )
    }
  }

  // Collectibles (Orbs, Gold, Diamonds, TUUCash, Resources, System Shards, Crystals, Blast Shards, Perks)
  for (i in 0 until sim.collectibles.size) {
    val c = sim.collectibles.getOrNull(i) ?: continue
    val pos = worldToPerspectiveScreen(c.x, c.y, camX, camY, w, h)
    val scale = perspectiveScaleForRelY(c.y - camY, w, h)
    if (pos.x < -30f || pos.x > w + 30f || pos.y < -30f || pos.y > h + 30f) continue
    if (glowOn) drawCircle(c.color.copy(alpha = 0.25f + pulse * 0.2f), radius = 14f * scale, center = pos)
    when (c.kind) {
      ArenaCollectibleKind.BLAST_SHARD -> {
        drawRect(c.color, topLeft = Offset(pos.x - 5f * scale, pos.y - 8f * scale), size = Size(10f * scale, 16f * scale))
        drawRect(Color.White, topLeft = Offset(pos.x - 5f * scale, pos.y - 8f * scale), size = Size(10f * scale, 16f * scale), style = Stroke(width = 1.6f * scale))
      }
      ArenaCollectibleKind.CHARACTER_SHARD, ArenaCollectibleKind.DIAMOND_GEM, ArenaCollectibleKind.CRYSTAL_NODE, ArenaCollectibleKind.XP_GEM -> {
        val diamond = Path().apply {
          moveTo(pos.x, pos.y - 11f * scale)
          lineTo(pos.x + 8f * scale, pos.y)
          lineTo(pos.x, pos.y + 11f * scale)
          lineTo(pos.x - 8f * scale, pos.y)
          close()
        }
        drawPath(diamond, color = c.color)
        drawPath(diamond, color = Color.White, style = Stroke(width = 1.8f * scale))
      }
      ArenaCollectibleKind.GOLD_COIN -> {
        drawCircle(Color(0xFFFFD54F), radius = 8.5f * scale, center = pos)
        drawCircle(Color(0xFFFF8F00), radius = 5f * scale, center = pos, style = Stroke(width = 1.6f * scale))
      }
      ArenaCollectibleKind.TUU_CASH, ArenaCollectibleKind.ENV_RESOURCE -> {
        drawRoundRect(c.color, topLeft = Offset(pos.x - 8f * scale, pos.y - 5f * scale), size = Size(16f * scale, 10f * scale), cornerRadius = CornerRadius(3f, 3f))
        drawRoundRect(Color.White, topLeft = Offset(pos.x - 8f * scale, pos.y - 5f * scale), size = Size(16f * scale, 10f * scale), cornerRadius = CornerRadius(3f, 3f), style = Stroke(width = 1.4f * scale))
      }
      ArenaCollectibleKind.PERK_DRINK -> {
        drawRoundRect(c.color, topLeft = Offset(pos.x - 6f * scale, pos.y - 9f * scale), size = Size(12f * scale, 18f * scale), cornerRadius = CornerRadius(4f, 4f))
        drawCircle(Color.White, radius = 3f * scale, center = pos)
      }
      ArenaCollectibleKind.BLAST_CORE, ArenaCollectibleKind.CAT_EASTER_EGG, ArenaCollectibleKind.DOG_EASTER_EGG, ArenaCollectibleKind.DRAWING_EASTER_EGG, ArenaCollectibleKind.SYSTEM_SHARD -> {
        drawCircle(c.color, radius = 9f * scale, center = pos, style = Stroke(width = 3f * scale))
        drawCircle(Color.White, radius = 4f * scale, center = pos)
      }
      ArenaCollectibleKind.DOG_TAG_ENEMY, ArenaCollectibleKind.DOG_TAG_ALLY -> {
        drawRoundRect(c.color, topLeft = Offset(pos.x - 6f * scale, pos.y - 8f * scale), size = Size(12f * scale, 16f * scale), cornerRadius = CornerRadius(3f, 3f))
        drawRoundRect(Color.White, topLeft = Offset(pos.x - 6f * scale, pos.y - 8f * scale), size = Size(12f * scale, 16f * scale), cornerRadius = CornerRadius(3f, 3f), style = Stroke(width = 1.6f * scale))
        drawCircle(Color(0xFF05070C), radius = 2.2f * scale, center = Offset(pos.x, pos.y - 4f * scale))
      }
      ArenaCollectibleKind.UNIVERSAL_RARITY_CACHE -> {
        drawRoundRect(c.color, topLeft = Offset(pos.x - 9f * scale, pos.y - 7f * scale), size = Size(18f * scale, 14f * scale), cornerRadius = CornerRadius(4f, 4f))
        drawRoundRect(Color.White, topLeft = Offset(pos.x - 9f * scale, pos.y - 7f * scale), size = Size(18f * scale, 14f * scale), cornerRadius = CornerRadius(4f, 4f), style = Stroke(width = 2f * scale))
        drawCircle(Color(0xFF00E5FF), radius = 3.5f * scale, center = pos)
      }
      ArenaCollectibleKind.STUFFED_ANIMAL -> {
        val plush = StuffedAnimalCatalog.byId(c.subId) ?: StuffedAnimalCatalog.plushies.first()
        val pCol = Color(plush.primaryHex)
        val bCol = Color(plush.secondaryHex)
        val aCol = Color(plush.accentHex)
        // Collectible sparkle ring
        drawCircle(aCol.copy(alpha = 0.25f + pulse * 0.2f), radius = 15f * scale, center = pos, style = Stroke(width = 1.8f * scale))
        // Ears
        drawCircle(pCol, radius = 4f * scale, center = Offset(pos.x - 6f * scale, pos.y - 9f * scale))
        drawCircle(pCol, radius = 4f * scale, center = Offset(pos.x + 6f * scale, pos.y - 9f * scale))
        // Body + belly + head + button eyes
        drawCircle(pCol, radius = 8.5f * scale, center = Offset(pos.x, pos.y + 3f * scale))
        drawCircle(bCol, radius = 4.5f * scale, center = Offset(pos.x, pos.y + 3.5f * scale))
        drawCircle(pCol, radius = 7f * scale, center = Offset(pos.x, pos.y - 4.5f * scale))
        drawCircle(Color.White, radius = 1.6f * scale, center = Offset(pos.x - 2.6f * scale, pos.y - 5.2f * scale))
        drawCircle(Color.White, radius = 1.6f * scale, center = Offset(pos.x + 2.6f * scale, pos.y - 5.2f * scale))
        drawCircle(aCol, radius = 2.2f * scale, center = Offset(pos.x, pos.y + 3.5f * scale))
      }
      else -> {
        drawCircle(c.color, radius = 7f * scale, center = pos)
        drawCircle(Color.White.copy(alpha = 0.9f), radius = 2.6f * scale, center = pos)
      }
    }
  }

  // Vacuum Bot Drone Orbiting Player
  val botPos = worldToPerspectiveScreen(sim.vacuumBotX, sim.vacuumBotY, camX, camY, w, h)
  val botScale = perspectiveScaleForRelY(sim.vacuumBotY - camY, w, h)
  val vacCol = Color(0xFF00E676)
  if (glowOn) drawCircle(vacCol.copy(alpha = 0.22f + pulse * 0.14f), radius = 16f * botScale, center = botPos)
  drawCircle(Color(0xFF0C1A24), radius = 9.5f * botScale, center = botPos)
  drawCircle(vacCol, radius = 9.5f * botScale, center = botPos, style = Stroke(width = 2.5f * botScale))
  drawCircle(Color(0xFF00E5FF), radius = 3.5f * botScale, center = botPos)

  // Destiny Floating Robot Ghost Companion Orbiting Player's Shoulder
  val ghostPos = worldToPerspectiveScreen(sim.robotGhostX, sim.robotGhostY, camX, camY, w, h)
  val ghostScale = perspectiveScaleForRelY(sim.robotGhostY - camY, w, h)
  val ghostShellHex = com.example.data.model.DestinyGhostShellKind.entries
    .firstOrNull { it.id == sim.progression.robotGhost.activeShellId }?.accentHex ?: 0xFFFFD54FL
  val ghostCol = Color(ghostShellHex)
  val ghostEyeCol = Color(0xFF00E5FF)
  val gRad = 11f * ghostScale
  if (glowOn) {
    drawCircle(ghostEyeCol.copy(alpha = 0.26f + pulse * 0.18f), radius = 18f * ghostScale, center = ghostPos)
  }
  // Floating 4-prong / 8-pointed geometric Ghost Shell facets
  val shellAngleOffset = sim.animRad(0.03f)
  for (i in 0..3) {
    val a = shellAngleOffset + i * (PI.toFloat() / 2f)
    val tipX = ghostPos.x + cos(a) * (gRad * 1.35f)
    val tipY = ghostPos.y + sin(a) * (gRad * 1.35f)
    val leftA = a + 0.5f
    val rightA = a - 0.5f
    val lx = ghostPos.x + cos(leftA) * (gRad * 0.65f)
    val ly = ghostPos.y + sin(leftA) * (gRad * 0.65f)
    val rx = ghostPos.x + cos(rightA) * (gRad * 0.65f)
    val ry = ghostPos.y + sin(rightA) * (gRad * 0.65f)
    val shardPath = Path().apply {
      moveTo(tipX, tipY)
      lineTo(lx, ly)
      lineTo(ghostPos.x, ghostPos.y)
      lineTo(rx, ry)
      close()
    }
    drawPath(shardPath, color = ghostCol)
    drawPath(shardPath, color = Color(0xFF0B1422), style = Stroke(width = 1.4f * ghostScale))
  }
  // Central core sphere & glowing Traveler Light eye
  drawCircle(Color(0xFF0A101C), radius = gRad * 0.55f, center = ghostPos)
  drawCircle(ghostCol, radius = gRad * 0.55f, center = ghostPos, style = Stroke(width = 1.8f * ghostScale))
  drawCircle(ghostEyeCol, radius = gRad * 0.28f, center = ghostPos)
  drawCircle(Color.White, radius = gRad * 0.12f, center = ghostPos)
}

fun DrawScope.drawPlayerProtectionAndCompanions(
  sim: ArenaSimState,
  camX: Float,
  camY: Float,
  glowOn: Boolean,
  pulse: Float,
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return
  val pCenter = worldToPerspectiveScreen(sim.playerX, sim.playerY, camX, camY, w, h)
  val pScale = perspectiveScaleForRelY(sim.playerY - camY, w, h)

  // Fortress Aegis Bubble Dome
  if (sim.hudAegisDomeActive) {
    val domeRx = 46f * pScale
    val domeRy = 34f * pScale
    if (glowOn) {
      drawOval(
        color = Color(0xFF38BDF8).copy(alpha = 0.18f + pulse * 0.12f),
        topLeft = Offset(pCenter.x - domeRx, pCenter.y - domeRy),
        size = Size(domeRx * 2f, domeRy * 2f),
      )
    }
    drawOval(
      color = Color(0xFF00E5FF),
      topLeft = Offset(pCenter.x - domeRx, pCenter.y - domeRy),
      size = Size(domeRx * 2f, domeRy * 2f),
      style = Stroke(width = 3.2f * pScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 6f))),
    )
  }

  // Orbiting Aegis Blades / Guardian Orbs
  val bladeCount = sim.hudOrbitalBladesCount
  if (bladeCount > 0) {
    val orbRad = 0.145f
    val baseAng = sim.animRad(0.11f)
    val stepAng = (2f * PI.toFloat()) / bladeCount.coerceAtLeast(1)
    for (k in 0 until bladeCount) {
      val ang = baseAng + k * stepAng
      val ox = sim.playerX + cos(ang) * orbRad
      val oy = sim.playerY + sin(ang) * orbRad
      val oPt = worldToPerspectiveScreen(ox, oy, camX, camY, w, h)
      val oScale = perspectiveScaleForRelY(oy - camY, w, h)
      val orbCol = if (k % 2 == 0) Color(0xFF38BDF8) else Color(0xFFFFD54F)
      if (glowOn) drawCircle(orbCol.copy(alpha = 0.28f + pulse * 0.16f), radius = 13f * oScale, center = oPt)
      drawCircle(Color(0xFF0B1626), radius = 6.5f * oScale, center = oPt)
      drawCircle(orbCol, radius = 6.5f * oScale, center = oPt, style = Stroke(width = 2.4f * oScale))
      drawCircle(Color.White, radius = 2.4f * oScale, center = oPt)
    }
  }

  // Dead Ops Arcade Wingman Companion Drone
  if (sim.wingmanLevel > 0) {
    val wPt = worldToPerspectiveScreen(sim.wingmanX, sim.wingmanY, camX, camY, w, h)
    val wScale = perspectiveScaleForRelY(sim.wingmanY - camY, w, h)
    val wCol = Color(0xFFE040FB)
    if (glowOn) drawCircle(wCol.copy(alpha = 0.25f + pulse * 0.18f), radius = 15f * wScale, center = wPt)
    drawRoundRect(
      color = Color(0xFF190E2B),
      topLeft = Offset(wPt.x - 8f * wScale, wPt.y - 6f * wScale),
      size = Size(16f * wScale, 12f * wScale),
      cornerRadius = CornerRadius(4f, 4f),
    )
    drawRoundRect(
      color = wCol,
      topLeft = Offset(wPt.x - 8f * wScale, wPt.y - 6f * wScale),
      size = Size(16f * wScale, 12f * wScale),
      cornerRadius = CornerRadius(4f, 4f),
      style = Stroke(width = 2.4f * wScale),
    )
    drawCircle(Color(0xFFFFD54F), radius = 3f * wScale, center = wPt)
  }
}

fun DrawScope.drawActiveHealingCats(
  sim: ArenaSimState,
  camX: Float,
  camY: Float,
  glowOn: Boolean,
  pulse: Float,
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return
  val playerPt = worldToPerspectiveScreen(sim.playerX, sim.playerY, camX, camY, w, h)

  for (ci in 0 until sim.activeHealingCats.size) {
    val cat = sim.activeHealingCats.getOrNull(ci) ?: continue
    val cp = worldToPerspectiveScreen(cat.x, cat.y, camX, camY, w, h)
    val cScale = perspectiveScaleForRelY(cat.y - camY, w, h)
    if (cp.x < -90f || cp.x > w + 90f || cp.y < -90f || cp.y > h + 90f) continue
    val accentCol = Color(cat.spec.accentHex)
    val primaryCol = Color(cat.spec.primaryHex)
    val secondaryCol = Color(cat.spec.secondaryHex)
    val pattern = when {
      cat.spec.hasTabbyStripes -> CompanionFurPattern.STRIPED
      cat.spec.whiteChestAndPaws -> CompanionFurPattern.TUXEDO
      else -> CompanionFurPattern.SOLID
    }

    // Active healing wave + tether beam to player
    if (cat.pulseAnimTicks > 0f) {
      val progress = 1f - (cat.pulseAnimTicks / 28f).coerceIn(0f, 1f)
      drawOval(
        color = accentCol.copy(alpha = (1f - progress) * 0.72f),
        topLeft = Offset(cp.x - (22f + progress * 34f) * cScale, cp.y - (14f + progress * 22f) * cScale),
        size = Size((44f + progress * 68f) * cScale, (28f + progress * 44f) * cScale),
        style = Stroke(width = 3.2f * cScale),
      )
      drawLine(
        color = accentCol.copy(alpha = (1f - progress) * 0.75f),
        start = Offset(cp.x, cp.y - 16f * cScale),
        end = Offset(playerPt.x, playerPt.y - 24f * cScale),
        strokeWidth = 3.2f * cScale,
        cap = StrokeCap.Round,
      )
    }

    drawCharacterStyleCompanion(
      center = cp,
      scale = cScale * 0.92f,
      isDog = false,
      pattern = pattern,
      primaryCol = primaryCol,
      secondaryCol = secondaryCol,
      accentCol = accentCol,
      animPhase = sim.animRad(0.14f, ci * 1.9f),
      glowOn = glowOn,
      pulse = pulse,
      hasLongFluffyHair = cat.spec.hasLongFluffyHair,
      hasShortTail = cat.spec.hasShortTail,
      hasTabbyStripes = cat.spec.hasTabbyStripes,
      whiteChestAndPaws = cat.spec.whiteChestAndPaws,
    )

    // Floating Emerald Healing Cross Halo above Tom, Felix & Jeffery
    val crossPos = Offset(cp.x, cp.y - 54f * cScale)
    drawCircle(Color(0xFF0A1622), radius = 7.5f * cScale, center = crossPos)
    drawCircle(accentCol, radius = 7.5f * cScale, center = crossPos, style = Stroke(width = 1.6f * cScale))
    drawLine(Color.White, Offset(crossPos.x - 4f * cScale, crossPos.y), Offset(crossPos.x + 4f * cScale, crossPos.y), strokeWidth = 2.4f * cScale, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(crossPos.x, crossPos.y - 4f * cScale), Offset(crossPos.x, crossPos.y + 4f * cScale), strokeWidth = 2.4f * cScale, cap = StrokeCap.Round)
  }
}

fun DrawScope.drawActiveDogCompanions(
  sim: ArenaSimState,
  camX: Float,
  camY: Float,
  glowOn: Boolean,
  pulse: Float,
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return
  val playerPt = worldToPerspectiveScreen(sim.playerX, sim.playerY, camX, camY, w, h)

  for (di in 0 until sim.activeDogCompanions.size) {
    val dog = sim.activeDogCompanions.getOrNull(di) ?: continue
    val dp = worldToPerspectiveScreen(dog.x, dog.y, camX, camY, w, h)
    val dScale = perspectiveScaleForRelY(dog.y - camY, w, h)
    if (dp.x < -90f || dp.x > w + 90f || dp.y < -90f || dp.y > h + 90f) continue
    val accentCol = Color(dog.spec.accentHex)
    val primaryCol = Color(dog.spec.primaryHex)
    val secondaryCol = Color(dog.spec.secondaryHex)

    // Active guardian sonic bark or shadow pounce animation
    if (dog.barkAnimTicks > 0f) {
      val progress = 1f - (dog.barkAnimTicks / 26f).coerceIn(0f, 1f)
      drawOval(
        color = accentCol.copy(alpha = (1f - progress) * 0.78f),
        topLeft = Offset(dp.x - (26f + progress * 42f) * dScale, dp.y - (16f + progress * 26f) * dScale),
        size = Size((52f + progress * 84f) * dScale, (32f + progress * 52f) * dScale),
        style = Stroke(width = 3.4f * dScale),
      )
      drawLine(
        color = accentCol.copy(alpha = (1f - progress) * 0.82f),
        start = Offset(dp.x, dp.y - 18f * dScale),
        end = Offset(playerPt.x, playerPt.y - 22f * dScale),
        strokeWidth = 3.4f * dScale,
        cap = StrokeCap.Round,
      )
    }

    drawCharacterStyleCompanion(
      center = dp,
      scale = dScale * 0.98f,
      isDog = true,
      pattern = CompanionFurPattern.SOLID,
      primaryCol = primaryCol,
      secondaryCol = secondaryCol,
      accentCol = accentCol,
      animPhase = sim.animRad(0.16f, di * 2.3f),
      glowOn = glowOn,
      pulse = pulse,
      hasLongFluffyHair = false,
      hasShortTail = false,
      hasTabbyStripes = false,
      whiteChestAndPaws = false,
    )

    // Floating Canine Crest Halo above Rocxie (White Dog Shield) & Trixie (Black Dog Shadow Fang)
    val crestPos = Offset(dp.x, dp.y - 56f * dScale)
    drawCircle(Color(0xFF0A1422), radius = 8f * dScale, center = crestPos)
    drawCircle(accentCol, radius = 8f * dScale, center = crestPos, style = Stroke(width = 1.8f * dScale))
    if (dog.spec.isWhiteFur) {
      drawLine(Color.White, Offset(crestPos.x - 3.5f * dScale, crestPos.y - 3f * dScale), Offset(crestPos.x + 3.5f * dScale, crestPos.y - 3f * dScale), strokeWidth = 2.2f * dScale, cap = StrokeCap.Round)
      drawLine(Color.White, Offset(crestPos.x, crestPos.y - 3f * dScale), Offset(crestPos.x, crestPos.y + 4f * dScale), strokeWidth = 2.2f * dScale, cap = StrokeCap.Round)
    } else {
      drawCircle(Color(0xFFFFD54F), radius = 3.5f * dScale, center = crestPos)
      drawCircle(Color.White, radius = 1.6f * dScale, center = crestPos)
    }
  }
}

fun DrawScope.drawDeployedWorldVehicle(
  sim: ArenaSimState,
  camX: Float,
  camY: Float,
  glowOn: Boolean,
  pulse: Float,
) {
  // Draw general non-drivable ambient street/depot vehicles first
  drawAmbientNonDrivableVehicles(
    sim = sim,
    camX = camX,
    camY = camY,
    glowOn = glowOn,
    pulse = pulse,
  )

  // Draw parked thematic world vehicles at their landmarks next
  for (pvi in 0 until sim.worldParkedVehicles.size) {
    val pv = sim.worldParkedVehicles.getOrNull(pvi) ?: continue
    val pDistSq = (pv.x - sim.playerX) * (pv.x - sim.playerX) + (pv.y - sim.playerY) * (pv.y - sim.playerY)
    drawSingleVehicleModel3d(
      veh = pv.spec,
      worldX = pv.x,
      worldY = pv.y,
      facingAngle = pv.facingAngle,
      aimX = sim.aimX,
      aimY = sim.aimY,
      isOccupied = false,
      isNearby = pDistSq <= 0.34f * 0.34f,
      camX = camX,
      camY = camY,
      glowOn = glowOn,
      pulse = pulse,
    )
  }

  val veh = sim.activeVehicleSpec ?: return
  val distSq = (sim.vehicleX - sim.playerX) * (sim.vehicleX - sim.playerX) +
    (sim.vehicleY - sim.playerY) * (sim.vehicleY - sim.playerY)
  drawSingleVehicleModel3d(
    veh = veh,
    worldX = sim.vehicleX,
    worldY = sim.vehicleY,
    facingAngle = sim.vehicleFacingAngle,
    aimX = sim.aimX,
    aimY = sim.aimY,
    isOccupied = sim.hudInVehicle,
    isNearby = distSq <= 0.32f * 0.32f,
    camX = camX,
    camY = camY,
    glowOn = glowOn,
    pulse = pulse,
  )
}

private fun DrawScope.drawSingleVehicleModel3d(
  veh: com.example.data.model.VehicleCollectionSpec,
  worldX: Float,
  worldY: Float,
  facingAngle: Float,
  aimX: Float,
  aimY: Float,
  isOccupied: Boolean,
  isNearby: Boolean,
  camX: Float,
  camY: Float,
  glowOn: Boolean,
  pulse: Float,
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return
  if (isBehindFirstPersonCamera(worldX, worldY, camX, camY, margin = -0.15f)) return
  val vc = worldToPerspectiveScreen(worldX, worldY, camX, camY, w, h)
  if (vc.x < -220f || vc.x > w + 220f || vc.y < -220f || vc.y > h + 220f) return
  val vScale = perspectiveScaleForRelY(worldY - camY, w, h) * 1.45f
  val vCol = Color(veh.accentHex)
  val ang = facingAngle
  val fx = cos(ang)
  val fy = sin(ang) * 0.72f
  val sx = -sin(ang)
  val sy = cos(ang) * 0.72f

  fun pt(fwd: Float, side: Float, lift: Float = 0f): Offset =
    Offset(vc.x + (fwd * fx + side * sx) * vScale, vc.y + (fwd * fy + side * sy) * vScale - lift * vScale)

  fun drawPoly(points: List<Offset>, fill: Color, stroke: Color? = null, strokeW: Float = 2f) {
    if (points.size < 3) return
    val p = Path().apply {
      moveTo(points[0].x, points[0].y)
      for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
      close()
    }
    drawPath(p, color = fill)
    if (stroke != null) drawPath(p, color = stroke, style = Stroke(width = strokeW * vScale))
  }

  val aimLen = kotlin.math.hypot(aimX, aimY).coerceAtLeast(0.001f)
  val dirX = aimX / aimLen
  val dirY = aimY / aimLen

  if (isOccupied || isNearby) {
    val ringAlpha = if (isOccupied) (0.55f + pulse * 0.2f) else (0.35f + pulse * 0.25f)
    drawPoly(
      listOf(pt(36f, 0f), pt(18f, 24f), pt(-22f, 24f), pt(-36f, 0f), pt(-22f, -24f), pt(18f, -24f)),
      fill = vCol.copy(alpha = if (glowOn) 0.12f else 0.05f),
      stroke = vCol.copy(alpha = ringAlpha),
      strokeW = 2.2f,
    )
  }
  drawPoly(
    listOf(pt(32f, 0f), pt(18f, 18f), pt(-28f, 18f), pt(-32f, 0f), pt(-28f, -18f), pt(18f, -18f)),
    fill = Color.Black.copy(alpha = 0.42f),
  )

  when {
    veh.vehicleType.contains("Train", ignoreCase = true) ||
      veh.vehicleType.contains("Tram", ignoreCase = true) ||
      veh.vehicleType.contains("Trolley", ignoreCase = true) ||
      veh.vehicleType.contains("Bus", ignoreCase = true) -> {
      val isTrolley = veh.vehicleType.contains("Trolley", ignoreCase = true)
      val isTram = veh.vehicleType.contains("Tram", ignoreCase = true)
      val isTrain = veh.vehicleType.contains("Train", ignoreCase = true)
      val hullHalfLen = if (isTrain) 38f else 33f
      val bodyFill = when {
        isTrolley -> Color(0xFF4A1818)
        isTram -> Color(0xFF102032)
        else -> Color(0xFF121A2C)
      }
      // Lower chassis skirt + bogie wheels
      drawPoly(
        listOf(pt(hullHalfLen, -9f, 2f), pt(hullHalfLen, 9f, 2f), pt(hullHalfLen - 6f, 13f, 4f), pt(-hullHalfLen + 4f, 13f, 4f), pt(-hullHalfLen, 9f, 2f), pt(-hullHalfLen, -9f, 2f), pt(-hullHalfLen + 4f, -13f, 4f), pt(hullHalfLen - 6f, -13f, 4f)),
        fill = Color(0xFF0A101C),
        stroke = vCol,
        strokeW = 2.0f,
      )
      // Elevated coach shell
      drawPoly(
        listOf(pt(hullHalfLen - 2f, -10f, 13f), pt(hullHalfLen - 2f, 10f, 13f), pt(-hullHalfLen + 2f, 10f, 13f), pt(-hullHalfLen + 2f, -10f, 13f)),
        fill = bodyFill,
        stroke = vCol.copy(alpha = 0.9f),
        strokeW = 1.8f,
      )
      // Roof deck / Cupola / Pantograph
      drawPoly(
        listOf(pt(hullHalfLen - 7f, -6.5f, 18f), pt(hullHalfLen - 7f, 6.5f, 18f), pt(-hullHalfLen + 7f, 6.5f, 18f), pt(-hullHalfLen + 7f, -6.5f, 18f)),
        fill = if (isTrolley) Color(0xFF78350F) else Color(0xFF1E293B),
        stroke = if (isTrolley) Color(0xFFFFD54F) else vCol,
        strokeW = 1.4f,
      )
      // Panoramic illuminated windows along side & front windshield
      drawPoly(
        listOf(pt(hullHalfLen - 3f, -7f, 11f), pt(hullHalfLen - 3f, 7f, 11f), pt(hullHalfLen - 8f, 7.5f, 15f), pt(hullHalfLen - 8f, -7.5f, 15f)),
        fill = Color(0xFF38BDF8),
      )
      for (wxPos in floatArrayOf(-18f, -4f, 10f)) {
        drawLine(Color(0xFFFFF59D).copy(alpha = 0.85f), pt(wxPos + 4f, 10.5f, 11f), pt(wxPos - 4f, 10.5f, 11f), strokeWidth = 3.2f * vScale)
        drawLine(Color(0xFFFFF59D).copy(alpha = 0.85f), pt(wxPos + 4f, -10.5f, 11f), pt(wxPos - 4f, -10.5f, 11f), strokeWidth = 3.2f * vScale)
      }
      if (isTrolley || isTrain) {
        val pantBase = pt(-4f, 0f, 18f)
        val pantTop = pt(-8f, 0f, 26f)
        drawLine(Color(0xFFFFD54F), pantBase, pantTop, strokeWidth = 2.0f * vScale)
        drawLine(Color(0xFF00E5FF), pt(-8f, -7f, 26f), pt(-8f, 7f, 26f), strokeWidth = 2.4f * vScale)
      }
      if (isTram) {
        drawCircle(vCol, radius = 5.5f * vScale, center = pt(0f, 0f, 18.5f), style = Stroke(width = 2.0f * vScale))
      }
      // Twin Front Headlamps
      drawCircle(Color(0xFFFFF59D), radius = 2.6f * vScale, center = pt(hullHalfLen - 1f, -5.5f, 6.5f))
      drawCircle(Color(0xFFFFF59D), radius = 2.6f * vScale, center = pt(hullHalfLen - 1f, 5.5f, 6.5f))
    }

    veh.vehicleType.contains("Chariot", ignoreCase = true) ||
      veh.vehicleType.contains("Skimmer", ignoreCase = true) ||
      veh.vehicleType.contains("Bike", ignoreCase = true) -> {
      val hoverZ = 9f + pulse * 2.5f
      drawPoly(
        listOf(pt(34f, 0f, hoverZ), pt(12f, 11f, hoverZ + 2f), pt(-22f, 15f, hoverZ), pt(-26f, 0f, hoverZ + 3f), pt(-22f, -15f, hoverZ), pt(12f, -11f, hoverZ + 2f)),
        fill = Color(0xFF0F1C28),
        stroke = vCol,
        strokeW = 2.2f,
      )
      drawLine(Color(0xFFFFD54F), pt(28f, 0f, hoverZ + 3f), pt(-20f, 0f, hoverZ + 5f), strokeWidth = 3.2f * vScale, cap = StrokeCap.Round)
      drawCircle(Color(0xFF00E676), radius = (4f + pulse * 1.6f) * vScale, center = pt(-25f, -7f, hoverZ))
      drawCircle(Color(0xFF00E676), radius = (4f + pulse * 1.6f) * vScale, center = pt(-25f, 7f, hoverZ))
    }

    veh.vehicleType.contains("Tank", ignoreCase = true) ||
      veh.vehicleType.contains("Carrier", ignoreCase = true) ||
      veh.vehicleType.contains("Tumbler", ignoreCase = true) ||
      veh.vehicleType.contains("APC", ignoreCase = true) -> {
      // 4 sculpted heavy treads / armored wheels
      for (wf in floatArrayOf(15f, -15f)) {
        for (ws in floatArrayOf(-17f, 17f)) {
          drawPoly(
            listOf(
              pt(wf + 8f, ws - 4.5f, 2f),
              pt(wf + 8f, ws + 4.5f, 2f),
              pt(wf - 8f, ws + 4.5f, 2f),
              pt(wf - 8f, ws - 4.5f, 2f),
            ),
            fill = Color(0xFF1A2233),
            stroke = Color(0xFF475569),
            strokeW = 1.4f,
          )
        }
      }
      // Lower beveled armored chassis
      drawPoly(
        listOf(pt(30f, -8f, 3f), pt(30f, 8f, 3f), pt(16f, 16f, 5f), pt(-24f, 16f, 5f), pt(-28f, 10f, 3f), pt(-28f, -10f, 3f), pt(-24f, -16f, 5f), pt(16f, -16f, 5f)),
        fill = Color(0xFF0F172A),
        stroke = vCol,
        strokeW = 2.0f,
      )
      // Sloped upper carapace armor deck
      drawPoly(
        listOf(pt(24f, -6f, 10f), pt(24f, 6f, 10f), pt(10f, 12f, 12f), pt(-18f, 12f, 12f), pt(-22f, -12f, 12f), pt(10f, -12f, 12f)),
        fill = Color(0xFF1E293B),
        stroke = vCol.copy(alpha = 0.85f),
        strokeW = 1.6f,
      )
      // Sloped armored windshield slit
      drawPoly(
        listOf(pt(20f, -7f, 10.5f), pt(20f, 7f, 10.5f), pt(13f, 8f, 12.2f), pt(13f, -8f, 12.2f)),
        fill = Color(0xFF38BDF8),
      )
      // Heavy rotating turret + cannon barrel
      val turretC = pt(-2f, 0f, 14f)
      drawCircle(Color(0xFF0B1324), radius = 9.5f * vScale, center = turretC)
      drawCircle(vCol, radius = 9.5f * vScale, center = turretC, style = Stroke(width = 2.2f * vScale))
      drawLine(
        color = Color(0xFFCBD5E1),
        start = turretC,
        end = Offset(turretC.x + dirX * 26f * vScale, turretC.y + dirY * 20f * vScale),
        strokeWidth = 4.6f * vScale,
        cap = StrokeCap.Round,
      )
      drawCircle(vCol, radius = 3.2f * vScale, center = Offset(turretC.x + dirX * 26f * vScale, turretC.y + dirY * 20f * vScale))
      // Headlights
      drawCircle(Color(0xFFFFF59D), radius = 2.4f * vScale, center = pt(29f, -6f, 5f))
      drawCircle(Color(0xFFFFF59D), radius = 2.4f * vScale, center = pt(29f, 6f, 5f))
    }

    veh.vehicleType.contains("Jet", ignoreCase = true) ||
      veh.vehicleType.contains("Dropship", ignoreCase = true) ||
      veh.vehicleType.contains("Quinjet", ignoreCase = true) ||
      veh.vehicleType.contains("Gunship", ignoreCase = true) -> {
      val lift = 22f + pulse * 3f
      // Swept delta wings + side thruster pods
      drawPoly(
        listOf(pt(34f, 0f, lift), pt(8f, 8f, lift), pt(-14f, 28f, lift - 2f), pt(-24f, 24f, lift - 2f), pt(-18f, 7f, lift), pt(-22f, -7f, lift), pt(-24f, -24f, lift - 2f), pt(-14f, -28f, lift - 2f), pt(8f, -8f, lift)),
        fill = Color(0xFF101829),
        stroke = vCol,
        strokeW = 2.2f,
      )
      // Forward raised fuselage spine
      drawPoly(
        listOf(pt(32f, 0f, lift + 3f), pt(10f, 5.5f, lift + 5f), pt(-18f, 6f, lift + 4f), pt(-18f, -6f, lift + 4f), pt(10f, -5.5f, lift + 5f)),
        fill = Color(0xFF1E293B),
        stroke = vCol.copy(alpha = 0.7f),
        strokeW = 1.4f,
      )
      // Glass jet canopy
      drawPoly(
        listOf(pt(21f, 0f, lift + 5.5f), pt(10f, 4f, lift + 7f), pt(-2f, 3.5f, lift + 6.5f), pt(-2f, -3.5f, lift + 6.5f), pt(10f, -4f, lift + 7f)),
        fill = Color(0xFF00E5FF),
      )
      // Twin afterburner flames
      val flameR = (4.5f + pulse * 2.2f) * vScale
      drawCircle(Color(0xFFFF9100), radius = flameR, center = pt(-23f, -5f, lift + 1f))
      drawCircle(Color(0xFFFF9100), radius = flameR, center = pt(-23f, 5f, lift + 1f))
    }

    veh.vehicleType.contains("Collection", ignoreCase = true) -> {
      // Omni-Collection Convergence Rig: 8-wheel command crawler + Prototype/Infamous/SW/Arkham/MK core
      for (wf in floatArrayOf(22f, 8f, -8f, -22f)) {
        for (ws in floatArrayOf(-17f, 17f)) {
          drawPoly(
            listOf(pt(wf + 5f, ws - 3.5f, 2f), pt(wf + 5f, ws + 3.5f, 2f), pt(wf - 5f, ws + 3.5f, 2f), pt(wf - 5f, ws - 3.5f, 2f)),
            fill = Color(0xFF101824),
            stroke = Color(0xFFFFD54F),
            strokeW = 1.2f,
          )
        }
      }
      drawPoly(
        listOf(pt(34f, -8f, 4f), pt(34f, 8f, 4f), pt(16f, 16f, 6f), pt(-28f, 16f, 6f), pt(-32f, 9f, 4f), pt(-32f, -9f, 4f), pt(-28f, -16f, 6f), pt(16f, -16f, 6f)),
        fill = Color(0xFF140E26),
        stroke = vCol,
        strokeW = 2.4f,
      )
      // Slotted blue Conduit thruster rails + Edenian emerald trim
      drawLine(Color(0xFF00E5FF), pt(22f, -13f, 8f), pt(-22f, -13f, 8f), strokeWidth = 3.2f * vScale)
      drawLine(Color(0xFF00E676), pt(22f, 13f, 8f), pt(-22f, 13f, 8f), strokeWidth = 3.2f * vScale)
      // Prismatic Pack-a-Punch / Stasis Reactor Dome
      val coreC = pt(-2f, 0f, 15f)
      drawCircle(Color(0xFF080D1A), radius = 10f * vScale, center = coreC)
      drawCircle(Color(0xFFFFD54F), radius = 10f * vScale, center = coreC, style = Stroke(width = 2.4f * vScale))
      drawCircle(Color(0xFFE040FB), radius = (5.2f + pulse * 1.6f) * vScale, center = coreC)
      // Twin Star Wars Kyber barrels
      drawLine(Color(0xFF40C4FF), pt(4f, -4f, 15f), Offset(coreC.x + dirX * 28f * vScale, coreC.y + dirY * 22f * vScale - 2f), strokeWidth = 3.2f * vScale, cap = StrokeCap.Round)
      drawLine(Color(0xFFFF3D71), pt(4f, 4f, 15f), Offset(coreC.x + dirX * 28f * vScale, coreC.y + dirY * 22f * vScale + 2f), strokeWidth = 3.2f * vScale, cap = StrokeCap.Round)
    }

    veh.vehicleType.contains("Cruiser", ignoreCase = true) ||
      veh.vehicleType.contains("Pickup", ignoreCase = true) -> {
      val isCruiser = veh.vehicleType.contains("Cruiser", ignoreCase = true)
      for (wf in floatArrayOf(15f, -15f)) {
        for (ws in floatArrayOf(-13f, 13f)) {
          drawPoly(
            listOf(pt(wf + 5f, ws - 2.5f, 2f), pt(wf + 5f, ws + 2.5f, 2f), pt(wf - 5f, ws + 2.5f, 2f), pt(wf - 5f, ws - 2.5f, 2f)),
            fill = Color(0xFF0F172A),
            stroke = Color(0xFF94A3B8),
            strokeW = 1.2f,
          )
        }
      }
      drawPoly(
        listOf(pt(28f, -10f, 4f), pt(28f, 10f, 4f), pt(-26f, 11f, 5f), pt(-26f, -11f, 5f)),
        fill = if (isCruiser) Color(0xFF0F172A) else Color(0xFF3E2723),
        stroke = vCol,
        strokeW = 2.0f,
      )
      drawPoly(
        listOf(pt(14f, -7.5f, 9.5f), pt(14f, 7.5f, 9.5f), pt(if (isCruiser) -14f else -4f, 8f, 9.8f), pt(if (isCruiser) -14f else -4f, -8f, 9.8f)),
        fill = if (isCruiser) Color(0xFFE2E8F0) else Color(0xFF5D4037),
        stroke = Color(0xFF1E293B),
        strokeW = 1.2f,
      )
      drawPoly(
        listOf(pt(13f, -6f, 9.8f), pt(13f, 6f, 9.8f), pt(4f, 6.8f, 11.2f), pt(4f, -6.8f, 11.2f)),
        fill = Color(0xFF38BDF8),
      )
      if (isCruiser) {
        drawLine(Color(0xFFFF1744), pt(-2f, -6f, 11.5f), pt(-2f, 0f, 11.5f), strokeWidth = 3.5f * vScale)
        drawLine(Color(0xFF2979FF), pt(-2f, 0f, 11.5f), pt(-2f, 6f, 11.5f), strokeWidth = 3.5f * vScale)
      } else {
        drawPoly(
          listOf(pt(-6f, -7.5f, 7f), pt(-6f, 7.5f, 7f), pt(-24f, 7.5f, 7f), pt(-24f, -7.5f, 7f)),
          fill = Color(0xFF1F2937),
          stroke = Color(0xFFFFB74D),
          strokeW = 1.2f,
        )
      }
      drawCircle(Color(0xFFFFF59D), radius = 2.4f * vScale, center = pt(27f, -6f, 5f))
      drawCircle(Color(0xFFFFF59D), radius = 2.4f * vScale, center = pt(27f, 6f, 5f))
    }

    else -> {
      // Sculpted Supercar / Bat-Interceptor 2.5D wedge
      for (wf in floatArrayOf(16f, -15f)) {
        for (ws in floatArrayOf(-13f, 13f)) {
          drawPoly(
            listOf(
              pt(wf + 5.5f, ws - 2.5f, 2f),
              pt(wf + 5.5f, ws + 2.5f, 2f),
              pt(wf - 5.5f, ws + 2.5f, 2f),
              pt(wf - 5.5f, ws - 2.5f, 2f),
            ),
            fill = Color(0xFF0F172A),
            stroke = Color(0xFF94A3B8),
            strokeW = 1.2f,
          )
        }
      }
      // Aerodynamic wedge lower body
      drawPoly(
        listOf(pt(32f, 0f, 4f), pt(22f, 10.5f, 4.5f), pt(-24f, 12f, 5f), pt(-28f, 7f, 4f), pt(-28f, -7f, 4f), pt(-24f, -12f, 5f), pt(22f, -10.5f, 4.5f)),
        fill = Color(0xFF0B1324),
        stroke = vCol,
        strokeW = 2.2f,
      )
      // Sculpted hood & cabin canopy
      drawPoly(
        listOf(pt(15f, -6.5f, 8.5f), pt(15f, 6.5f, 8.5f), pt(-14f, 7.5f, 9f), pt(-14f, -7.5f, 9f)),
        fill = Color(0xFF1E293B),
      )
      // Wrap-around glowing windshield visor
      drawPoly(
        listOf(pt(14f, -5.5f, 8.8f), pt(14f, 5.5f, 8.8f), pt(3f, 6.5f, 10.2f), pt(3f, -6.5f, 10.2f)),
        fill = Color(0xFF00E5FF),
      )
      // Rear aerodynamic wing spoiler
      drawPoly(
        listOf(pt(-22f, -13f, 11f), pt(-22f, 13f, 11f), pt(-27f, 12f, 11.5f), pt(-27f, -12f, 11.5f)),
        fill = vCol.copy(alpha = 0.9f),
        stroke = Color.White.copy(alpha = 0.5f),
        strokeW = 1f,
      )
      // Headlights & Boost Exhausts
      drawCircle(Color(0xFFFFF59D), radius = 2.4f * vScale, center = pt(27f, -6f, 5f))
      drawCircle(Color(0xFFFFF59D), radius = 2.4f * vScale, center = pt(27f, 6f, 5f))
      if (isOccupied) {
        drawCircle(Color(0xFFFF6D00), radius = (3.4f + pulse * 1.4f) * vScale, center = pt(-29f, -4f, 5f))
        drawCircle(Color(0xFFFF6D00), radius = (3.4f + pulse * 1.4f) * vScale, center = pt(-29f, 4f, 5f))
      }
    }
  }
}

private fun DrawScope.drawAmbientNonDrivableVehicles(
  sim: ArenaSimState,
  camX: Float,
  camY: Float,
  glowOn: Boolean,
  pulse: Float,
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return
  for (i in 0 until sim.ambientNonDrivableVehicles.size) {
    val av = sim.ambientNonDrivableVehicles.getOrNull(i) ?: continue
    if (isBehindFirstPersonCamera(av.x, av.y, camX, camY, margin = -0.15f)) continue
    val vc = worldToPerspectiveScreen(av.x, av.y, camX, camY, w, h)
    if (vc.x < -180f || vc.x > w + 180f || vc.y < -180f || vc.y > h + 180f) continue
    val s = perspectiveScaleForRelY(av.y - camY, w, h) * 1.32f
    val ang = av.facingAngle
    val fx = cos(ang)
    val fy = sin(ang) * 0.72f
    val sx = -sin(ang)
    val sy = cos(ang) * 0.72f

    fun apt(fwd: Float, side: Float, lift: Float = 0f): Offset =
      Offset(vc.x + (fwd * fx + side * sx) * s, vc.y + (fwd * fy + side * sy) * s - lift * s)

    fun apoly(pts: List<Offset>, fill: Color, stroke: Color? = null, sw: Float = 1.6f) {
      val p = Path().apply {
        moveTo(pts[0].x, pts[0].y)
        for (idx in 1 until pts.size) lineTo(pts[idx].x, pts[idx].y)
        close()
      }
      drawPath(p, color = fill)
      if (stroke != null) drawPath(p, color = stroke, style = Stroke(width = sw * s))
    }

    val halfLen = when (av.kind) {
      ArenaAmbientVehicleKind.BOX_TRUCK -> 31f
      ArenaAmbientVehicleKind.EMERGENCY_AMBULANCE -> 28f
      ArenaAmbientVehicleKind.FORKLIFT_LOADER -> 18f
      else -> 24f
    }
    val halfWid = if (av.kind == ArenaAmbientVehicleKind.FORKLIFT_LOADER) 9.5f else 11.5f
    apoly(
      listOf(apt(halfLen + 2f, -halfWid), apt(halfLen + 2f, halfWid), apt(-halfLen - 2f, halfWid), apt(-halfLen - 2f, -halfWid)),
      fill = Color.Black.copy(alpha = 0.36f),
    )
    val shellFill = if (av.isWrecked) Color(0xFF263238) else Color(0xFF152033)
    apoly(
      listOf(apt(halfLen, -halfWid, 5f), apt(halfLen, halfWid, 5f), apt(-halfLen, halfWid, 5f), apt(-halfLen, -halfWid, 5f)),
      fill = shellFill,
      stroke = av.accentColor.copy(alpha = if (av.isWrecked) 0.45f else 0.85f),
      sw = 1.6f,
    )
    when (av.kind) {
      ArenaAmbientVehicleKind.EMERGENCY_AMBULANCE -> {
        apoly(
          listOf(apt(halfLen - 6f, -9f, 12f), apt(halfLen - 6f, 9f, 12f), apt(-halfLen + 2f, 9f, 12f), apt(-halfLen + 2f, -9f, 12f)),
          fill = Color(0xFFF1F5F9),
          stroke = Color(0xFFFF3D71),
          sw = 1.4f,
        )
        drawLine(Color(0xFFFF1744), apt(-4f, -4f, 12.5f), apt(-4f, 4f, 12.5f), strokeWidth = 2.6f * s)
        drawLine(Color(0xFFFF1744), apt(-8f, 0f, 12.5f), apt(0f, 0f, 12.5f), strokeWidth = 2.6f * s)
        if (glowOn) {
          drawCircle(Color(0xFFFF1744).copy(alpha = 0.45f + pulse * 0.45f), radius = 3.2f * s, center = apt(halfLen - 10f, 0f, 13f))
        }
      }
      ArenaAmbientVehicleKind.FORKLIFT_LOADER -> {
        drawLine(Color(0xFFCFD8DC), apt(halfLen, -5f, 2f), apt(halfLen + 11f, -5f, 2f), strokeWidth = 2.8f * s)
        drawLine(Color(0xFFCFD8DC), apt(halfLen, 5f, 2f), apt(halfLen + 11f, 5f, 2f), strokeWidth = 2.8f * s)
        apoly(
          listOf(apt(4f, -6f, 11f), apt(4f, 6f, 11f), apt(-12f, 6f, 11f), apt(-12f, -6f, 11f)),
          fill = Color(0xFFFF9100),
          stroke = Color(0xFF1E293B),
          sw = 1.4f,
        )
      }
      ArenaAmbientVehicleKind.BOX_TRUCK, ArenaAmbientVehicleKind.SERVICE_VAN -> {
        apoly(
          listOf(apt(halfLen - 10f, -9.5f, 12f), apt(halfLen - 10f, 9.5f, 12f), apt(-halfLen + 2f, 9.5f, 12f), apt(-halfLen + 2f, -9.5f, 12f)),
          fill = Color(0xFF1E293B),
          stroke = av.accentColor.copy(alpha = 0.75f),
          sw = 1.4f,
        )
      }
      ArenaAmbientVehicleKind.SEDAN -> {
        apoly(
          listOf(apt(8f, -7.5f, 9f), apt(8f, 7.5f, 9f), apt(-11f, 8f, 9f), apt(-11f, -8f, 9f)),
          fill = if (av.isWrecked) Color(0xFF37474F) else av.accentColor.copy(alpha = 0.85f),
          stroke = Color(0xFF0F172A),
          sw = 1.2f,
        )
        apoly(
          listOf(apt(7f, -6f, 9.5f), apt(7f, 6f, 9.5f), apt(1f, 6.5f, 10.2f), apt(1f, -6.5f, 10.2f)),
          fill = if (av.isWrecked) Color(0xFF1E293B) else Color(0xFF38BDF8),
        )
      }
    }
  }
}

private fun DrawScope.drawTransitLinesAndVehicles(
  sim: ArenaSimState,
  camX: Float,
  camY: Float,
  glowOn: Boolean,
  pulse: Float,
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return
  val resScale = canvasDensityScale(w, h)

  for (i in 0 until sim.transitUnits.size) {
    val tu = sim.transitUnits.getOrNull(i) ?: continue
    // 1. Draw full track / maglev guideway / overhead streetcar catenary wire
    val steps = 20
    val dx = (tu.x2 - tu.x1)
    val dy = (tu.y2 - tu.y1)
    val len = kotlin.math.hypot(dx, dy).coerceAtLeast(0.01f)
    val nx = -dy / len
    val ny = dx / len
    val railHalf = when (tu.kind) {
      ArenaTransitKind.EXPRESS_TRAIN -> 0.065f
      ArenaTransitKind.MINING_TRAM -> 0.052f
      ArenaTransitKind.STREET_TROLLEY -> 0.044f
      ArenaTransitKind.ARMORED_BUS -> 0.055f
    }

    for (s in 0 until steps) {
      val f0 = s / steps.toFloat()
      val f1 = (s + 1) / steps.toFloat()
      val wx0 = tu.x1 + dx * f0
      val wy0 = tu.y1 + dy * f0
      val wx1 = tu.x1 + dx * f1
      val wy1 = tu.y1 + dy * f1
      if (isBehindFirstPersonCamera((wx0 + wx1) * 0.5f, (wy0 + wy1) * 0.5f, camX, camY, margin = -0.35f)) continue
      val a0 = worldToPerspectiveScreen(wx0 - nx * railHalf, wy0 - ny * railHalf, camX, camY, w, h)
      val a1 = worldToPerspectiveScreen(wx1 - nx * railHalf, wy1 - ny * railHalf, camX, camY, w, h)
      val b0 = worldToPerspectiveScreen(wx0 + nx * railHalf, wy0 + ny * railHalf, camX, camY, w, h)
      val b1 = worldToPerspectiveScreen(wx1 + nx * railHalf, wy1 + ny * railHalf, camX, camY, w, h)
      if (tu.kind == ArenaTransitKind.ARMORED_BUS) {
        drawLine(tu.accentColor.copy(alpha = 0.28f), a0, a1, strokeWidth = 2f * resScale)
        drawLine(tu.accentColor.copy(alpha = 0.28f), b0, b1, strokeWidth = 2f * resScale)
      } else {
        drawLine(Color(0xFF90A4AE), a0, a1, strokeWidth = 2.6f * resScale)
        drawLine(Color(0xFF90A4AE), b0, b1, strokeWidth = 2.6f * resScale)
        drawLine(Color(0xFF5D4037), a0, b0, strokeWidth = 3.0f * resScale)
      }
      if (tu.kind == ArenaTransitKind.STREET_TROLLEY) {
        val wire0 = world3dToScreen(wx0, wy0, 0.22f, camX, camY, w, h)
        val wire1 = world3dToScreen(wx1, wy1, 0.22f, camX, camY, w, h)
        drawLine(Color(0xFFFFD54F).copy(alpha = 0.55f), wire0, wire1, strokeWidth = 1.6f * resScale)
      }
    }

    // 2. Draw moving multi-car Train / Tram / Trolley / Bus body
    val ux = tu.currentX()
    val uy = tu.currentY()
    if (isBehindFirstPersonCamera(ux, uy, camX, camY, margin = -0.2f)) continue
    val uc = worldToPerspectiveScreen(ux, uy, camX, camY, w, h)
    if (uc.x < -260f || uc.x > w + 260f || uc.y < -260f || uc.y > h + 260f) continue
    val vScale = perspectiveScaleForRelY(uy - camY, w, h) * 1.48f
    val ang = tu.headingAngle()
    val fx = cos(ang)
    val fy = sin(ang) * 0.72f
    val sx = -sin(ang)
    val sy = cos(ang) * 0.72f

    fun carPt(fwd: Float, side: Float, lift: Float = 0f): Offset =
      Offset(uc.x + (fwd * fx + side * sx) * vScale, uc.y + (fwd * fy + side * sy) * vScale - lift * vScale)

    fun carPoly(pts: List<Offset>, fill: Color, stroke: Color, strokeW: Float = 2f) {
      val p = Path().apply {
        moveTo(pts[0].x, pts[0].y)
        for (idx in 1 until pts.size) lineTo(pts[idx].x, pts[idx].y)
        close()
      }
      drawPath(p, color = fill)
      drawPath(p, color = stroke, style = Stroke(width = strokeW * vScale))
    }

    val carOffsets = when (tu.kind) {
      ArenaTransitKind.EXPRESS_TRAIN -> floatArrayOf(0f, -68f, -134f)
      ArenaTransitKind.MINING_TRAM -> floatArrayOf(0f, -54f)
      ArenaTransitKind.STREET_TROLLEY -> floatArrayOf(0f)
      ArenaTransitKind.ARMORED_BUS -> floatArrayOf(0f)
    }
    val carHalf = when (tu.kind) {
      ArenaTransitKind.EXPRESS_TRAIN -> 30f
      ArenaTransitKind.MINING_TRAM -> 24f
      else -> 32f
    }
    val hullFill = when (tu.kind) {
      ArenaTransitKind.STREET_TROLLEY -> Color(0xFF4E1616)
      ArenaTransitKind.MINING_TRAM -> Color(0xFF0E2334)
      ArenaTransitKind.EXPRESS_TRAIN -> Color(0xFF101B2E)
      ArenaTransitKind.ARMORED_BUS -> Color(0xFF1F2937)
    }

    carOffsets.forEachIndexed { cIdx, cShift ->
      val fFront = cShift + carHalf
      val fBack = cShift - carHalf
      // Shadow
      carPoly(
        listOf(carPt(fFront + 4f, -13f), carPt(fFront + 4f, 13f), carPt(fBack - 4f, 13f), carPt(fBack - 4f, -13f)),
        fill = Color.Black.copy(alpha = 0.42f),
        stroke = Color.Transparent,
      )
      // Car body
      carPoly(
        listOf(carPt(fFront, -10f, 12f), carPt(fFront, 10f, 12f), carPt(fBack, 10f, 12f), carPt(fBack, -10f, 12f)),
        fill = hullFill,
        stroke = tu.accentColor,
        strokeW = 2.0f,
      )
      // Roof
      carPoly(
        listOf(carPt(fFront - 5f, -7f, 17f), carPt(fFront - 5f, 7f, 17f), carPt(fBack + 5f, 7f, 17f), carPt(fBack + 5f, -7f, 17f)),
        fill = if (tu.kind == ArenaTransitKind.STREET_TROLLEY) Color(0xFF78350F) else Color(0xFF1E293B),
        stroke = tu.accentColor.copy(alpha = 0.85f),
        strokeW = 1.4f,
      )
      // Side illuminated windows
      for (winIdx in -1..1) {
        val wf = cShift + winIdx * 12f
        drawLine(Color(0xFFFFF59D), carPt(wf + 3f, 10.2f, 10f), carPt(wf - 3f, 10.2f, 10f), strokeWidth = 3.2f * vScale)
        drawLine(Color(0xFFFFF59D), carPt(wf + 3f, -10.2f, 10f), carPt(wf - 3f, -10.2f, 10f), strokeWidth = 3.2f * vScale)
      }
      if (cIdx == 0) {
        // Front Headlight Beam & Driver Windshield
        carPoly(
          listOf(carPt(fFront - 1f, -6.5f, 10f), carPt(fFront - 1f, 6.5f, 10f), carPt(fFront - 6f, 7f, 14f), carPt(fFront - 6f, -7f, 14f)),
          fill = Color(0xFF00E5FF),
          stroke = Color.Transparent,
        )
        drawCircle(Color(0xFFFFF59D), radius = (3.4f + if (glowOn) pulse * 1.4f else 0f) * vScale, center = carPt(fFront + 1f, 0f, 6f))
        if (tu.kind == ArenaTransitKind.STREET_TROLLEY || tu.kind == ArenaTransitKind.EXPRESS_TRAIN) {
          drawLine(Color(0xFFFFD54F), carPt(cShift, 0f, 17f), carPt(cShift - 4f, 0f, 25f), strokeWidth = 2f * vScale)
          drawLine(Color(0xFF00E5FF), carPt(cShift - 4f, -6f, 25f), carPt(cShift - 4f, 6f, 25f), strokeWidth = 2.2f * vScale)
        }
      }
    }
  }
}

fun formatRoundRoman(round: Long): String = round.coerceAtLeast(0L).toString()

private fun DrawScope.drawCharacterStyleCompanion(
  center: Offset,
  scale: Float,
  isDog: Boolean,
  pattern: CompanionFurPattern,
  primaryCol: Color,
  secondaryCol: Color,
  accentCol: Color,
  animPhase: Float,
  glowOn: Boolean,
  pulse: Float,
  hasLongFluffyHair: Boolean = false,
  hasShortTail: Boolean = false,
  hasTabbyStripes: Boolean = false,
  whiteChestAndPaws: Boolean = false,
) {
  val ink = Color(0xFF05070C)
  val compPx = (56f * scale).coerceAtLeast(22f)
  val stride = sin(animPhase) * compPx * 0.14f
  val bob = cos(animPhase * 2f) * compPx * 0.03f
  val hipY = center.y - compPx * 0.28f + bob
  val shoulderY = center.y - compPx * 0.62f + bob
  val headY = center.y - compPx * 0.80f + bob

  // Ground contact shadow + aura glow
  drawOval(
    color = Color.Black.copy(alpha = 0.42f),
    topLeft = Offset(center.x - compPx * 0.28f, center.y - compPx * 0.07f),
    size = Size(compPx * 0.56f, compPx * 0.16f),
  )
  if (glowOn) {
    drawCircle(accentCol.copy(alpha = 0.18f + pulse * 0.12f), radius = compPx * 0.42f, center = Offset(center.x, center.y - compPx * 0.46f))
  }

  // Animated Tail (handles Felix's big fluffy long tail, Tom's striped tail, or Jeffery's short bobtail)
  val tailWag = sin(animPhase * 1.8f) * compPx * (if (hasShortTail) 0.05f else 0.14f)
  val tailStart = Offset(center.x - compPx * 0.10f, hipY)
  val tailTip = when {
    hasShortTail -> Offset(center.x - compPx * 0.19f, hipY - compPx * 0.10f + tailWag)
    isDog -> Offset(center.x - compPx * 0.34f, hipY - compPx * 0.20f + tailWag)
    else -> Offset(center.x - compPx * 0.38f, hipY - compPx * 0.36f + tailWag)
  }
  val tailInkW = if (hasLongFluffyHair) compPx * 0.20f else compPx * 0.13f
  val tailFillW = if (hasLongFluffyHair) compPx * 0.14f else compPx * 0.08f
  drawLine(ink, tailStart, tailTip, strokeWidth = tailInkW, cap = StrokeCap.Round)
  drawLine(if (pattern == CompanionFurPattern.TUXEDO && !hasShortTail) secondaryCol else primaryCol, tailStart, tailTip, strokeWidth = tailFillW, cap = StrokeCap.Round)
  if (whiteChestAndPaws) {
    drawCircle(Color.White, radius = tailFillW * 0.48f, center = tailTip)
  }

  // Articulated Legs & Boots
  val legW = compPx * (if (hasLongFluffyHair) 0.15f else 0.12f)
  val footL = Offset(center.x - compPx * 0.11f + stride, center.y - compPx * 0.03f)
  val footR = Offset(center.x + compPx * 0.11f - stride, center.y - compPx * 0.03f)
  val hipL = Offset(center.x - compPx * 0.09f, hipY)
  val hipR = Offset(center.x + compPx * 0.09f, hipY)
  drawLine(ink, hipL, footL, strokeWidth = legW + 3f, cap = StrokeCap.Round)
  drawLine(ink, hipR, footR, strokeWidth = legW + 3f, cap = StrokeCap.Round)
  drawLine(primaryCol, hipL, footL, strokeWidth = legW, cap = StrokeCap.Round)
  drawLine(primaryCol, hipR, footR, strokeWidth = legW, cap = StrokeCap.Round)
  val pawCol = if (pattern == CompanionFurPattern.TUXEDO || whiteChestAndPaws) Color.White else secondaryCol
  drawOval(ink, topLeft = Offset(footL.x - compPx * 0.08f, footL.y - compPx * 0.04f), size = Size(compPx * 0.16f, compPx * 0.09f))
  drawOval(ink, topLeft = Offset(footR.x - compPx * 0.08f, footR.y - compPx * 0.04f), size = Size(compPx * 0.16f, compPx * 0.09f))
  drawOval(pawCol, topLeft = Offset(footL.x - compPx * 0.065f, footL.y - compPx * 0.03f), size = Size(compPx * 0.13f, compPx * 0.065f))
  drawOval(pawCol, topLeft = Offset(footR.x - compPx * 0.065f, footR.y - compPx * 0.03f), size = Size(compPx * 0.13f, compPx * 0.065f))

  // Character-Sized Mascot Torso + Fluffy Coat + Fur Pattern
  val torsoW = compPx * (if (hasLongFluffyHair) 0.44f else 0.36f)
  val torsoH = (hipY - shoulderY).coerceAtLeast(compPx * 0.25f)
  if (hasLongFluffyHair) {
    drawCircle(primaryCol, radius = torsoW * 0.56f, center = Offset(center.x, shoulderY + torsoH * 0.5f))
  }
  drawRoundRect(
    color = primaryCol,
    topLeft = Offset(center.x - torsoW * 0.5f, shoulderY),
    size = Size(torsoW, torsoH + compPx * 0.05f),
    cornerRadius = CornerRadius(compPx * 0.10f, compPx * 0.10f),
  )
  when (pattern) {
    CompanionFurPattern.SPOTTED -> {
      drawCircle(secondaryCol, radius = compPx * 0.045f, center = Offset(center.x - torsoW * 0.20f, shoulderY + torsoH * 0.32f))
      drawCircle(secondaryCol, radius = compPx * 0.052f, center = Offset(center.x + torsoW * 0.18f, shoulderY + torsoH * 0.58f))
      drawCircle(secondaryCol, radius = compPx * 0.036f, center = Offset(center.x - torsoW * 0.04f, shoulderY + torsoH * 0.78f))
    }
    CompanionFurPattern.STRIPED -> {
      for (sIdx in 0..2) {
        val sy = shoulderY + torsoH * (0.24f + sIdx * 0.26f)
        drawLine(secondaryCol, Offset(center.x - torsoW * 0.36f, sy), Offset(center.x + torsoW * 0.36f, sy - compPx * 0.02f), strokeWidth = compPx * 0.045f, cap = StrokeCap.Round)
      }
      if (whiteChestAndPaws) {
        drawCircle(Color.White, radius = torsoW * 0.24f, center = Offset(center.x, shoulderY + torsoH * 0.35f))
      }
    }
    CompanionFurPattern.TUXEDO -> {
      val bib = Path().apply {
        moveTo(center.x - torsoW * 0.28f, shoulderY + compPx * 0.02f)
        lineTo(center.x + torsoW * 0.28f, shoulderY + compPx * 0.02f)
        lineTo(center.x, shoulderY + torsoH * 0.88f)
        close()
      }
      drawPath(bib, color = Color.White)
    }
    CompanionFurPattern.CALICO -> {
      drawCircle(secondaryCol, radius = compPx * 0.09f, center = Offset(center.x - torsoW * 0.20f, shoulderY + torsoH * 0.44f))
      drawCircle(accentCol, radius = compPx * 0.08f, center = Offset(center.x + torsoW * 0.18f, shoulderY + torsoH * 0.56f))
    }
    CompanionFurPattern.CYBER_RUNE -> {
      drawLine(accentCol, Offset(center.x, shoulderY + compPx * 0.04f), Offset(center.x, shoulderY + torsoH * 0.85f), strokeWidth = 2.6f * scale)
      drawLine(accentCol, Offset(center.x - torsoW * 0.28f, shoulderY + torsoH * 0.45f), Offset(center.x + torsoW * 0.28f, shoulderY + torsoH * 0.45f), strokeWidth = 2.4f * scale)
    }
    CompanionFurPattern.SOLID -> Unit
  }
  drawRoundRect(
    color = ink,
    topLeft = Offset(center.x - torsoW * 0.5f, shoulderY),
    size = Size(torsoW, torsoH + compPx * 0.05f),
    cornerRadius = CornerRadius(compPx * 0.10f, compPx * 0.10f),
    style = Stroke(width = 2.6f * scale),
  )
  // Collar & Glowing Medallion Tag
  drawLine(accentCol, Offset(center.x - torsoW * 0.36f, shoulderY + compPx * 0.03f), Offset(center.x + torsoW * 0.36f, shoulderY + compPx * 0.03f), strokeWidth = compPx * 0.06f, cap = StrokeCap.Round)
  drawCircle(Color(0xFFFFD54F), radius = compPx * 0.045f, center = Offset(center.x, shoulderY + compPx * 0.07f))

  // Arms
  val handL = Offset(center.x - torsoW * 0.72f, shoulderY + compPx * 0.20f - stride * 0.7f)
  val handR = Offset(center.x + torsoW * 0.72f, shoulderY + compPx * 0.20f + stride * 0.7f)
  drawLine(ink, Offset(center.x - torsoW * 0.44f, shoulderY + compPx * 0.06f), handL, strokeWidth = compPx * 0.11f, cap = StrokeCap.Round)
  drawLine(ink, Offset(center.x + torsoW * 0.44f, shoulderY + compPx * 0.06f), handR, strokeWidth = compPx * 0.11f, cap = StrokeCap.Round)
  drawLine(primaryCol, Offset(center.x - torsoW * 0.44f, shoulderY + compPx * 0.06f), handL, strokeWidth = compPx * 0.07f, cap = StrokeCap.Round)
  drawLine(primaryCol, Offset(center.x + torsoW * 0.44f, shoulderY + compPx * 0.06f), handR, strokeWidth = compPx * 0.07f, cap = StrokeCap.Round)
  drawCircle(pawCol, radius = compPx * 0.048f, center = handL)
  drawCircle(pawCol, radius = compPx * 0.048f, center = handR)

  // Head + Species Ears, Fluffy Cheek Tufts, & Markings
  val headR = compPx * (if (hasLongFluffyHair) 0.21f else 0.18f)
  val hCenter = Offset(center.x, headY)
  if (isDog) {
    val earL = Path().apply {
      moveTo(hCenter.x - headR * 0.78f, hCenter.y - headR * 0.50f)
      lineTo(hCenter.x - headR * 1.38f, hCenter.y + headR * 0.55f)
      lineTo(hCenter.x - headR * 0.65f, hCenter.y + headR * 0.45f)
      close()
    }
    val earR = Path().apply {
      moveTo(hCenter.x + headR * 0.78f, hCenter.y - headR * 0.50f)
      lineTo(hCenter.x + headR * 1.38f, hCenter.y + headR * 0.55f)
      lineTo(hCenter.x + headR * 0.65f, hCenter.y + headR * 0.45f)
      close()
    }
    drawPath(earL, color = secondaryCol)
    drawPath(earR, color = secondaryCol)
    drawPath(earL, color = ink, style = Stroke(width = 2.4f * scale))
    drawPath(earR, color = ink, style = Stroke(width = 2.4f * scale))
  } else {
    val earL = Path().apply {
      moveTo(hCenter.x - headR * 0.85f, hCenter.y - headR * 0.25f)
      lineTo(hCenter.x - headR * 1.05f, hCenter.y - headR * 1.48f)
      lineTo(hCenter.x - headR * 0.18f, hCenter.y - headR * 0.78f)
      close()
    }
    val earR = Path().apply {
      moveTo(hCenter.x + headR * 0.85f, hCenter.y - headR * 0.25f)
      lineTo(hCenter.x + headR * 1.05f, hCenter.y - headR * 1.48f)
      lineTo(hCenter.x + headR * 0.18f, hCenter.y - headR * 0.78f)
      close()
    }
    drawPath(earL, color = primaryCol)
    drawPath(earR, color = if (hasTabbyStripes || hasLongFluffyHair || hasShortTail) primaryCol else secondaryCol)
    drawPath(earL, color = ink, style = Stroke(width = 2.4f * scale))
    drawPath(earR, color = ink, style = Stroke(width = 2.4f * scale))
  }
  drawCircle(primaryCol, radius = headR, center = hCenter)
  if (hasLongFluffyHair) {
    drawCircle(Color.White, radius = headR * 0.44f, center = Offset(hCenter.x - headR * 0.65f, hCenter.y + headR * 0.22f))
    drawCircle(Color.White, radius = headR * 0.44f, center = Offset(hCenter.x + headR * 0.65f, hCenter.y + headR * 0.22f))
  }
  if (pattern == CompanionFurPattern.CALICO || pattern == CompanionFurPattern.SPOTTED) {
    drawCircle(secondaryCol, radius = headR * 0.42f, center = Offset(hCenter.x + headR * 0.38f, hCenter.y - headR * 0.28f))
  }
  drawCircle(ink, radius = headR, center = hCenter, style = Stroke(width = 2.6f * scale))
  if (hasTabbyStripes) {
    drawLine(secondaryCol, Offset(hCenter.x - headR * 0.28f, hCenter.y - headR * 0.72f), Offset(hCenter.x - headR * 0.14f, hCenter.y - headR * 0.36f), strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
    drawLine(secondaryCol, Offset(hCenter.x, hCenter.y - headR * 0.82f), Offset(hCenter.x, hCenter.y - headR * 0.36f), strokeWidth = 2.6f * scale, cap = StrokeCap.Round)
    drawLine(secondaryCol, Offset(hCenter.x + headR * 0.28f, hCenter.y - headR * 0.72f), Offset(hCenter.x + headR * 0.14f, hCenter.y - headR * 0.36f), strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
    if (whiteChestAndPaws) {
      drawCircle(Color.White, radius = headR * 0.42f, center = Offset(hCenter.x, hCenter.y + headR * 0.34f))
    }
  } else if (pattern == CompanionFurPattern.TUXEDO && !isDog) {
    val tuxMask = Path().apply {
      moveTo(hCenter.x, hCenter.y - headR * 0.15f)
      lineTo(hCenter.x - headR * 0.58f, hCenter.y + headR * 0.56f)
      lineTo(hCenter.x + headR * 0.58f, hCenter.y + headR * 0.56f)
      close()
    }
    drawPath(tuxMask, color = Color.White)
  }
  if (isDog) {
    drawOval(
      color = if (pattern == CompanionFurPattern.TUXEDO) Color.White else primaryCol,
      topLeft = Offset(hCenter.x - headR * 0.45f, hCenter.y + headR * 0.04f),
      size = Size(headR * 0.90f, headR * 0.62f),
    )
    drawCircle(ink, radius = headR * 0.22f, center = Offset(hCenter.x, hCenter.y + headR * 0.22f))
  } else {
    drawCircle(Color(0xFFFF80AB), radius = headR * 0.14f, center = Offset(hCenter.x, hCenter.y + headR * 0.22f))
  }
  drawCircle(accentCol, radius = headR * 0.22f, center = Offset(hCenter.x - headR * 0.36f, hCenter.y - headR * 0.16f))
  drawCircle(accentCol, radius = headR * 0.22f, center = Offset(hCenter.x + headR * 0.36f, hCenter.y - headR * 0.16f))
}

private fun DrawScope.drawSketchbookRelic(
  center: Offset,
  scale: Float,
  kind: DrawingEasterEggKind,
  accent: Color,
  pulse: Float,
  glowOn: Boolean,
  animTimeTicks: Double,
) {
  val ink = Color(0xFF05070C)
  val s = scale.coerceAtLeast(0.45f)
  val hover = Offset(center.x, center.y - (18f + pulse * 6f) * s)
  fun relicRad(rate: Float, offset: Float = 0f): Float {
    val tau = 2.0 * PI
    val raw = (animTimeTicks * rate.toDouble() + offset.toDouble()) % tau
    return (if (raw < 0.0) raw + tau else raw).toFloat()
  }
  if (glowOn) {
    drawCircle(accent.copy(alpha = 0.22f + pulse * 0.16f), radius = 28f * s, center = hover)
  }
  when (kind) {
    DrawingEasterEggKind.ORIGINS_CONTINUATION_WHEEL -> {
      val r = 17f * s
      drawCircle(Color(0xFF1A1405), radius = r, center = hover)
      drawCircle(accent, radius = r, center = hover, style = Stroke(width = 3.2f * s, pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 5f))))
      drawCircle(Color(0xFF00E5FF), radius = 7f * s, center = hover, style = Stroke(width = 2.4f * s))
      for (k in 0..3) {
        val a = relicRad(0.03f, k * 1.57f)
        drawLine(accent, hover, Offset(hover.x + cos(a) * r * 0.9f, hover.y + sin(a) * r * 0.9f), strokeWidth = 2.4f * s)
      }
    }
    DrawingEasterEggKind.WATER_HYDRA_TRIDENT -> {
      val r = 18f * s
      drawCircle(Color(0xFF062336), radius = r * 0.72f, center = hover)
      drawLine(Color(0xFF00E5FF), Offset(hover.x, hover.y + r * 0.9f), Offset(hover.x, hover.y - r * 0.95f), strokeWidth = 3.4f * s, cap = StrokeCap.Round)
      drawLine(Color(0xFF00E5FF), Offset(hover.x - r * 0.65f, hover.y - r * 0.15f), Offset(hover.x + r * 0.65f, hover.y - r * 0.15f), strokeWidth = 3f * s)
      drawLine(Color(0xFF80D8FF), Offset(hover.x - r * 0.65f, hover.y - r * 0.15f), Offset(hover.x - r * 0.72f, hover.y - r * 0.85f), strokeWidth = 3f * s, cap = StrokeCap.Round)
      drawLine(Color(0xFF80D8FF), Offset(hover.x + r * 0.65f, hover.y - r * 0.15f), Offset(hover.x + r * 0.72f, hover.y - r * 0.85f), strokeWidth = 3f * s, cap = StrokeCap.Round)
    }
    DrawingEasterEggKind.ORIGINS_PLASMA_CANISTER -> {
      val wC = 18f * s
      val hC = 28f * s
      drawRoundRect(Color(0xFF0A2416), topLeft = Offset(hover.x - wC * 0.5f, hover.y - hC * 0.5f), size = Size(wC, hC), cornerRadius = CornerRadius(6f, 6f))
      drawCircle(Color(0xFF00E676).copy(alpha = 0.75f + pulse * 0.25f), radius = 6f * s, center = hover)
      drawRoundRect(ink, topLeft = Offset(hover.x - wC * 0.5f, hover.y - hC * 0.5f), size = Size(wC, hC), cornerRadius = CornerRadius(6f, 6f), style = Stroke(width = 2.4f * s))
      drawRect(Color(0xFFFFD54F), topLeft = Offset(hover.x - wC * 0.55f, hover.y - hC * 0.55f), size = Size(wC * 1.1f, 5f * s))
      drawRect(Color(0xFFFFD54F), topLeft = Offset(hover.x - wC * 0.55f, hover.y + hC * 0.40f), size = Size(wC * 1.1f, 5f * s))
    }
    DrawingEasterEggKind.PROTOTYPE_MUTANT_STAR -> {
      val star = Path()
      for (ptIdx in 0..9) {
        val ang = relicRad(0.02f, ptIdx * (PI.toFloat() / 5f) - PI.toFloat() * 0.5f)
        val rad = if (ptIdx % 2 == 0) 19f * s else 8f * s
        val px = hover.x + cos(ang) * rad
        val py = hover.y + sin(ang) * rad
        if (ptIdx == 0) star.moveTo(px, py) else star.lineTo(px, py)
      }
      star.close()
      drawPath(star, color = Color(0xFFFF1744))
      drawPath(star, color = ink, style = Stroke(width = 2.6f * s))
      drawCircle(Color.White, radius = 4f * s, center = hover)
    }
    DrawingEasterEggKind.ARKHAM_VAULT_CUBE -> {
      val r = 15f * s
      val cube = Path().apply {
        moveTo(hover.x, hover.y - r)
        lineTo(hover.x + r * 0.9f, hover.y - r * 0.45f)
        lineTo(hover.x + r * 0.9f, hover.y + r * 0.55f)
        lineTo(hover.x, hover.y + r)
        lineTo(hover.x - r * 0.9f, hover.y + r * 0.55f)
        lineTo(hover.x - r * 0.9f, hover.y - r * 0.45f)
        close()
      }
      drawPath(cube, color = Color(0xFF0E233A))
      drawPath(cube, color = Color(0xFF40C4FF), style = Stroke(width = 2.6f * s))
      drawLine(Color(0xFF40C4FF), hover, Offset(hover.x, hover.y + r), strokeWidth = 2f * s)
      drawLine(Color(0xFF40C4FF), hover, Offset(hover.x - r * 0.9f, hover.y - r * 0.45f), strokeWidth = 2f * s)
      drawLine(Color(0xFF40C4FF), hover, Offset(hover.x + r * 0.9f, hover.y - r * 0.45f), strokeWidth = 2f * s)
    }
    DrawingEasterEggKind.TUU_DC_SHIELD_CREST -> {
      val shield = Path().apply {
        moveTo(hover.x - 15f * s, hover.y - 12f * s)
        lineTo(hover.x + 15f * s, hover.y - 12f * s)
        lineTo(hover.x + 12f * s, hover.y + 5f * s)
        lineTo(hover.x, hover.y + 18f * s)
        lineTo(hover.x - 12f * s, hover.y + 5f * s)
        close()
      }
      drawPath(shield, color = Color(0xFF1F1607))
      drawPath(shield, color = Color(0xFFFFAB40), style = Stroke(width = 3f * s))
      drawCircle(Color(0xFFFFD54F), radius = 5.5f * s, center = hover)
    }
    DrawingEasterEggKind.DUP_CONDUIT_SLAB -> {
      val r = 16f * s
      for (shard in 0..3) {
        val a = relicRad(0.04f, shard * 1.57f)
        val sp = Offset(hover.x + cos(a) * r, hover.y + sin(a) * r * 0.72f)
        drawRect(Color(0xFF455A64), topLeft = Offset(sp.x - 5f * s, sp.y - 5f * s), size = Size(10f * s, 10f * s))
        drawRect(ink, topLeft = Offset(sp.x - 5f * s, sp.y - 5f * s), size = Size(10f * s, 10f * s), style = Stroke(width = 1.8f * s))
      }
      drawCircle(Color(0xFFFF9100), radius = 7f * s, center = hover)
      drawCircle(Color(0xFF00E5FF), radius = 3.5f * s, center = hover)
    }
    DrawingEasterEggKind.DEAD_SPACE_RIG_MARKER -> {
      val r = 17f * s
      drawRoundRect(Color(0xFF10223E), topLeft = Offset(hover.x - r * 0.72f, hover.y - r * 0.85f), size = Size(r * 1.44f, r * 1.7f), cornerRadius = CornerRadius(7f, 7f))
      drawRoundRect(Color(0xFFECEFF1), topLeft = Offset(hover.x - r * 0.72f, hover.y - r * 0.85f), size = Size(r * 1.44f, r * 1.7f), cornerRadius = CornerRadius(7f, 7f), style = Stroke(width = 2.4f * s))
      for (bar in -1..1) {
        val bx = hover.x + bar * 4.8f * s
        drawLine(Color(0xFF00E5FF), Offset(bx, hover.y - r * 0.45f), Offset(bx, hover.y + r * 0.45f), strokeWidth = 3f * s, cap = StrokeCap.Round)
      }
    }
    DrawingEasterEggKind.MARVEL_GAMMA_TITAN -> {
      val r = 18f * s
      drawCircle(Color(0xFF00C853), radius = r * 0.68f, center = hover)
      drawCircle(ink, radius = r * 0.68f, center = hover, style = Stroke(width = 2.6f * s))
      for (sp in -2..2) {
        val a = -PI.toFloat() * 0.5f + sp * 0.45f
        drawLine(Color(0xFF76FF03), Offset(hover.x + cos(a) * r * 0.5f, hover.y + sin(a) * r * 0.5f), Offset(hover.x + cos(a) * r * 1.05f, hover.y + sin(a) * r * 1.05f), strokeWidth = 3.4f * s, cap = StrokeCap.Round)
      }
      drawCircle(Color(0xFFFFEA00), radius = 3.4f * s, center = Offset(hover.x - 4f * s, hover.y - 2f * s))
      drawCircle(Color(0xFFFFEA00), radius = 3.4f * s, center = Offset(hover.x + 4f * s, hover.y - 2f * s))
    }
    DrawingEasterEggKind.COD_CIRCUIT_VANGUARD -> {
      val r = 17f * s
      drawCircle(Color(0xFF141826), radius = r * 0.78f, center = hover)
      drawLine(Color(0xFFFF3D71), Offset(hover.x - r, hover.y - 4f * s), Offset(hover.x - r * 0.4f, hover.y + 4f * s), strokeWidth = 3.5f * s, cap = StrokeCap.Round)
      drawLine(Color(0xFF00E5FF), Offset(hover.x + r, hover.y - 4f * s), Offset(hover.x + r * 0.4f, hover.y + 4f * s), strokeWidth = 3.5f * s, cap = StrokeCap.Round)
      drawCircle(Color(0xFF00E5FF), radius = 5f * s, center = hover, style = Stroke(width = 2.4f * s))
    }
    DrawingEasterEggKind.MK_DUAL_BLADE_CREST -> {
      val r = 18f * s
      drawLine(Color(0xFFFFD54F), Offset(hover.x - r * 0.8f, hover.y + r * 0.8f), Offset(hover.x + r * 0.8f, hover.y - r * 0.8f), strokeWidth = 4.2f * s, cap = StrokeCap.Round)
      drawLine(Color(0xFF00E5FF), Offset(hover.x + r * 0.8f, hover.y + r * 0.8f), Offset(hover.x - r * 0.8f, hover.y - r * 0.8f), strokeWidth = 4.2f * s, cap = StrokeCap.Round)
      drawCircle(Color(0xFFFF1744), radius = 5f * s, center = hover)
    }
    DrawingEasterEggKind.DOOMSDAY_BONE_CREST -> {
      val r = 18f * s
      drawCircle(Color(0xFF142A1B), radius = r * 0.68f, center = hover)
      drawCircle(Color(0xFF00E676), radius = r * 0.68f, center = hover, style = Stroke(width = 2.4f * s))
      for (spIdx in 0..5) {
        val a = relicRad(0.018f, spIdx * (PI.toFloat() / 3f))
        drawLine(Color(0xFFF5EFE6), Offset(hover.x + cos(a) * r * 0.52f, hover.y + sin(a) * r * 0.52f), Offset(hover.x + cos(a) * r * 1.12f, hover.y + sin(a) * r * 1.12f), strokeWidth = 3.2f * s, cap = StrokeCap.Round)
      }
      drawCircle(Color(0xFFFF3D00), radius = 5.2f * s, center = hover)
    }
  }
}

fun DrawScope.drawFirstPersonViewmodel(
  sim: ArenaSimState,
  primaryColor: Color,
  secondaryColor: Color,
  visorColor: Color,
  tracerColor: Color,
  pulse: Float,
  glowOn: Boolean,
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return
  val scale = canvasDensityScale(w, h)
  val horizonY = h * activeHorizonRatio()
  val swayX = sin(sim.frameTick * 0.18f) * (if (sim.hudSprinting) 9f else 3f) * scale
  val swayY = abs(cos(sim.frameTick * 0.18f)) * (if (sim.hudSprinting) 7f else 2f) * scale
  val recoilPx = (sim.fireAutoTicker * 1.4f).coerceIn(0f, 16f) * scale

  // Subtle helmet visor perimeter frame
  val visorAlpha = 0.24f + pulse * 0.08f
  val bracketLen = 42f * scale
  drawLine(visorColor.copy(alpha = visorAlpha), Offset(14f * scale, 14f * scale), Offset(14f * scale + bracketLen, 14f * scale), strokeWidth = 2.6f * scale)
  drawLine(visorColor.copy(alpha = visorAlpha), Offset(14f * scale, 14f * scale), Offset(14f * scale, 14f * scale + bracketLen * 0.65f), strokeWidth = 2.6f * scale)
  drawLine(visorColor.copy(alpha = visorAlpha), Offset(w - 14f * scale, 14f * scale), Offset(w - 14f * scale - bracketLen, 14f * scale), strokeWidth = 2.6f * scale)
  drawLine(visorColor.copy(alpha = visorAlpha), Offset(w - 14f * scale, 14f * scale), Offset(w - 14f * scale, 14f * scale + bracketLen * 0.65f), strokeWidth = 2.6f * scale)

  // Center Precision First-Person Crosshair on Horizon
  val cx = w * 0.5f
  val cy = (horizonY + (h - horizonY) * 0.34f).coerceIn(h * 0.28f, h * 0.62f)
  val gap = (8f + recoilPx * 0.35f) * scale
  val arm = 10f * scale
  drawLine(tracerColor.copy(alpha = 0.90f), Offset(cx - gap - arm, cy), Offset(cx - gap, cy), strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
  drawLine(tracerColor.copy(alpha = 0.90f), Offset(cx + gap, cy), Offset(cx + gap + arm, cy), strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
  drawLine(tracerColor.copy(alpha = 0.90f), Offset(cx, cy - gap - arm), Offset(cx, cy - gap), strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
  drawLine(tracerColor.copy(alpha = 0.90f), Offset(cx, cy + gap), Offset(cx, cy + gap + arm), strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
  drawCircle(Color.White, radius = 2.2f * scale, center = Offset(cx, cy))

  // Left Support Gauntlet Forearm
  val leftArmPath = Path().apply {
    moveTo(w * 0.14f + swayX, h + 10f)
    lineTo(w * 0.29f + swayX, h * 0.78f + swayY + recoilPx * 0.5f)
    lineTo(w * 0.37f + swayX, h * 0.82f + swayY + recoilPx * 0.5f)
    lineTo(w * 0.25f + swayX, h + 10f)
    close()
  }
  drawPath(leftArmPath, color = Color(0xFF101829))
  drawPath(leftArmPath, color = secondaryColor, style = Stroke(width = 2.4f * scale))

  // Right Foreground Weapon Barrel & Gauntlet
  val muzzle = Offset(w * 0.61f + swayX * 0.6f, h * 0.66f + swayY + recoilPx)
  val receiverBase = Offset(w * 0.78f + swayX, h + 12f)
  val gunPath = Path().apply {
    moveTo(muzzle.x - 12f * scale, muzzle.y)
    lineTo(muzzle.x + 14f * scale, muzzle.y - 6f * scale)
    lineTo(receiverBase.x + 26f * scale, receiverBase.y)
    lineTo(receiverBase.x - 28f * scale, receiverBase.y)
    close()
  }
  drawPath(gunPath, color = Color(0xFF0B1220))
  drawPath(gunPath, color = primaryColor, style = Stroke(width = 2.6f * scale))
  drawLine(
    color = tracerColor,
    start = Offset(muzzle.x + 2f * scale, muzzle.y + 4f * scale),
    end = Offset(receiverBase.x - 4f * scale, receiverBase.y - 12f * scale),
    strokeWidth = 3.2f * scale,
    cap = StrokeCap.Round,
  )
  if (glowOn) {
    drawCircle(tracerColor.copy(alpha = 0.25f + pulse * 0.22f), radius = 16f * scale, center = muzzle)
  }
  drawCircle(Color.White.copy(alpha = 0.85f), radius = 4f * scale, center = muzzle)
}

fun DrawScope.drawMultiCamPipViewport(
  sim: ArenaSimState,
  primaryCamX: Float,
  primaryCamY: Float,
  accentColor: Color,
  hostileColor: Color,
  allyColor: Color,
  glowOn: Boolean,
  pulse: Float,
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 120f || h <= 120f) return
  val resScale = canvasDensityScale(w, h)
  val pipW = (w * 0.23f).coerceIn(112f * resScale, 220f * resScale)
  val pipH = (pipW * 0.64f).coerceIn(72f * resScale, 148f * resScale)
  val radarOffset = 98f * resScale
  val pipX = (w - pipW - 12f * resScale).coerceAtLeast(12f)
  val pipY = (radarOffset + 14f * resScale).coerceAtMost(h - pipH - 12f)
  val tl = Offset(pipX, pipY)
  val pipSize = Size(pipW, pipH)

  // Camera Feed Background
  drawRoundRect(
    color = Color(0xDC060B17),
    topLeft = tl,
    size = pipSize,
    cornerRadius = CornerRadius(8f * resScale, 8f * resScale),
  )

  val pipCenter = Offset(pipX + pipW * 0.5f, pipY + pipH * 0.5f)
  val scopeWorld = 4.6f
  val focusX = primaryCamX + 0.5f
  val focusY = primaryCamY + 0.5f
  val isOverheadPip = sim.hudCameraPerspective != CameraPerspective.TOP_DOWN

  fun pipPoint(wx: Float, wy: Float): Offset? {
    val dx = (wx - focusX) / scopeWorld
    val dy = (wy - focusY) / scopeWorld
    val px: Float
    val py: Float
    if (isOverheadPip) {
      // Tactical Drone Overhead CAM 2 Feed
      px = pipCenter.x + dx * (pipW * 0.48f)
      py = pipCenter.y + dy * (pipH * 0.48f)
    } else {
      // Angled Chase Rear-View CAM 2 Feed when main camera is Top-Down
      val yaw = sim.cameraYawRad
      val cosY = cos(yaw)
      val sinY = sin(yaw)
      val right = -dx * sinY + dy * cosY
      val fwd = dx * cosY + dy * sinY
      px = pipCenter.x + right * (pipW * 0.52f)
      py = pipCenter.y - fwd * (pipH * 0.36f) + 6f * resScale
    }
    if (px < pipX + 4f || px > pipX + pipW - 4f || py < pipY + 4f || py > pipY + pipH - 4f) return null
    return Offset(px, py)
  }

  // Subtle tactical crosshairs inside PiP feed
  drawLine(accentColor.copy(alpha = 0.22f), Offset(pipCenter.x, pipY + 4f), Offset(pipCenter.x, pipY + pipH - 4f), strokeWidth = 1f)
  drawLine(accentColor.copy(alpha = 0.22f), Offset(pipX + 4f, pipCenter.y), Offset(pipX + pipW - 4f, pipCenter.y), strokeWidth = 1f)

  // Buildings in PiP
  for (i in 0 until sim.buildings.size) {
    val b = sim.buildings.getOrNull(i) ?: continue
    pipPoint(b.x + b.width * 0.5f, b.y + b.height * 0.5f)?.let { bp ->
      val bw = 8f * resScale
      val bh = 6f * resScale
      drawRect(b.accentColor.copy(alpha = 0.55f), topLeft = Offset(bp.x - bw * 0.5f, bp.y - bh * 0.5f), size = Size(bw, bh))
      drawRect(b.accentColor, topLeft = Offset(bp.x - bw * 0.5f, bp.y - bh * 0.5f), size = Size(bw, bh), style = Stroke(width = 1f))
    }
  }

  // Hostiles in PiP
  for (i in 0 until sim.hostiles.size) {
    val e = sim.hostiles.getOrNull(i) ?: continue
    pipPoint(e.x, e.y)?.let { ep ->
      drawCircle(if (e.isBoss) Color(0xFFFFAB40) else hostileColor, radius = (if (e.isBoss) 3.8f else 2.2f) * resScale, center = ep)
    }
  }

  // Player & View Cone in PiP
  pipPoint(sim.playerX, sim.playerY)?.let { pp ->
    val coneAng = sim.cameraYawRad
    val coneLen = 16f * resScale
    val conePath = Path().apply {
      moveTo(pp.x, pp.y)
      lineTo(pp.x + cos(coneAng - 0.36f) * coneLen, pp.y + sin(coneAng - 0.36f) * coneLen)
      lineTo(pp.x + cos(coneAng + 0.36f) * coneLen, pp.y + sin(coneAng + 0.36f) * coneLen)
      close()
    }
    drawPath(conePath, color = accentColor.copy(alpha = 0.28f))
    drawCircle(allyColor, radius = 3.2f * resScale, center = pp)
  }

  // PiP Bezel & Live CAM 2 REC indicator
  drawRoundRect(
    color = accentColor.copy(alpha = 0.85f),
    topLeft = tl,
    size = pipSize,
    cornerRadius = CornerRadius(8f * resScale, 8f * resScale),
    style = Stroke(width = 1.8f * resScale),
  )
  drawCircle(Color(0xFFFF1744).copy(alpha = if (glowOn) 0.55f + pulse * 0.45f else 0.9f), radius = 3.2f * resScale, center = Offset(pipX + 10f * resScale, pipY + 10f * resScale))
}

