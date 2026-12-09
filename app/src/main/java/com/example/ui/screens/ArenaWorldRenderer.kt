package com.example.ui.screens

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import com.example.data.local.CameraPerspective
import com.example.data.local.MultiCameraPreset
import com.example.data.local.RamGraphicsMode
import com.example.data.model.AreaAgeEra
import com.example.data.model.ConsoleEnvironmentProfile
import com.example.data.model.GameCollectionConsoleCatalog
import com.example.data.model.MeleeWeaponSpec
import com.example.data.model.StuffedAnimalCatalog
import com.example.data.model.WonderWeaponKind
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ceil
import kotlin.math.sin
import kotlin.math.sqrt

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

@Volatile
var activeCameraBaseZ: Float = 0f

@Volatile
var activeFirstPersonEyeLiftZ: Float = 0f

private const val EYE_Z_FIRST_PERSON = 0.14f

fun activeHorizonRatio(): Float {
  return when (activeCameraPerspective) {
    CameraPerspective.TOP_DOWN -> 0f
    CameraPerspective.FIRST_PERSON -> (0.42f + activeCameraPitchBias * 0.45f).coerceIn(0.22f, 0.64f)
    CameraPerspective.THIRD_PERSON -> {
      val base = activeCameraPerspective.horizonRatio * 0.65f + activeArenaRenderMode.horizonRatio * 0.35f
      (base + activeCameraPitchBias * 0.45f).coerceIn(0.10f, 0.48f)
    }
  }
}

private fun activePerspTilt(): Float = when (activeCameraPerspective) {
  CameraPerspective.TOP_DOWN -> 0f
  CameraPerspective.FIRST_PERSON -> 0.85f
  CameraPerspective.THIRD_PERSON -> (activeCameraPerspective.pitchTilt * 0.65f + activeArenaRenderMode.pitchTilt * 0.35f + activeCameraPitchBias * 0.60f).coerceIn(0.15f, 0.95f)
}

private fun activePerspYForeshorten(): Float = when (activeCameraPerspective) {
  CameraPerspective.TOP_DOWN -> 1.0f
  CameraPerspective.FIRST_PERSON -> 0.44f
  CameraPerspective.THIRD_PERSON -> activeCameraPerspective.yForeshorten * 0.65f + activeArenaRenderMode.yForeshorten * 0.35f
}

private fun activeExtrudeScale(): Float = when (activeCameraPerspective) {
  CameraPerspective.TOP_DOWN -> 0.20f
  CameraPerspective.FIRST_PERSON -> 2.20f
  CameraPerspective.THIRD_PERSON -> activeCameraPerspective.extrudeScale * 0.65f + activeArenaRenderMode.extrudeScale * 0.35f
}
private const val PERSP_Y_FORESHORTEN = 0.66f

private fun thirdPersonCamBack(zoom: Float = currentWorldViewZoom()): Float =
  (1.65f / zoom.coerceIn(0.62f, 1.85f)).coerceIn(0.85f, 2.55f)

fun nearClipFwdDepth(): Float = when (activeCameraPerspective) {
  CameraPerspective.TOP_DOWN -> -9999f
  CameraPerspective.FIRST_PERSON -> 0.06f
  CameraPerspective.THIRD_PERSON -> -(thirdPersonCamBack() - 0.14f)
}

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
    worldId == "brick_verse_nexus" -> EnvironmentPalette(
      skyZenith = Color(0xFF1565C0),
      skyHorizon = Color(0xFF64B5F6),
      skylineFill = Color(0xFF193C6E),
      groundBase = Color(0xFF1E7A34),
      groundTileAlt = Color(0xFF289643),
      roadSurface = Color(0xFF4F5D6B),
      roadCurb = Color(0xFFFFD54F),
      laneStripe = Color(0xFFFFF59D),
      wallBody = Color(0xFFD32F2F),
      wallTrim = Color(0xFFFFD54F),
      foliageBase = Color(0xFF2E7D32),
      waterPool = Color(0xFF0091EA),
      foliageHighlight = Color(0xFF76FF03),
    )
    worldId == "gotham_arkham" || areaId.contains("arkham") || areaId.contains("gotham") -> EnvironmentPalette(
      skyZenith = Color(0xFF08101E),
      skyHorizon = Color(0xFF183D47),
      skylineFill = Color(0xFF0E1B2B),
      groundBase = Color(0xFF0E4740),
      groundTileAlt = Color(0xFF145C53),
      roadSurface = Color(0xFF1E2630),
      roadCurb = Color(0xFFB88636),
      laneStripe = Color(0xFFFFD54F),
      wallBody = Color(0xFF182433),
      wallTrim = Color(0xFF00BFA5),
      foliageBase = Color(0xFF1B4D3E),
      waterPool = Color(0xFF0D47A1),
      foliageHighlight = Color(0xFF26A69A),
    )
    worldId in setOf("cod_waw", "cod_bo1", "cod_bo2", "cod_mw", "sector_zero") -> EnvironmentPalette(
      skyZenith = Color(0xFF0E1216),
      skyHorizon = Color(0xFF3A2D22),
      skylineFill = Color(0xFF1A1D21),
      groundBase = Color(0xFF212620),
      groundTileAlt = Color(0xFF2B3129),
      roadSurface = Color(0xFF292B2E),
      roadCurb = Color(0xFF7A6A53),
      laneStripe = Color(0xFFFFAB40),
      wallBody = Color(0xFF282B26),
      wallTrim = Color(0xFFFF8F00),
      foliageBase = Color(0xFF2E4A29),
      waterPool = Color(0xFF153E4D),
      foliageHighlight = Color(0xFF689F38),
    )
    worldId == "empire_city_infamous" || areaId.contains("empire_city") -> EnvironmentPalette(
      skyZenith = Color(0xFF0A1429),
      skyHorizon = Color(0xFF244970),
      skylineFill = Color(0xFF132238),
      groundBase = Color(0xFF202632),
      groundTileAlt = Color(0xFF2A3242),
      roadSurface = Color(0xFF282E3A),
      roadCurb = Color(0xFFFF6D00),
      laneStripe = Color(0xFF00E5FF),
      wallBody = Color(0xFF1B2638),
      wallTrim = Color(0xFF00E5FF),
      foliageBase = Color(0xFF1D4F40),
      waterPool = Color(0xFF0B4670),
      foliageHighlight = Color(0xFF76FF03),
    )
    worldId == "blacklight_conduit" -> EnvironmentPalette(
      skyZenith = Color(0xFF170914),
      skyHorizon = Color(0xFF4D1A26),
      skylineFill = Color(0xFF26101B),
      groundBase = Color(0xFF252834),
      groundTileAlt = Color(0xFF303444),
      roadSurface = Color(0xFF2B2830),
      roadCurb = Color(0xFFFF6D00),
      laneStripe = Color(0xFFFF3D71),
      wallBody = Color(0xFF383E4C),
      wallTrim = Color(0xFFFF6D00),
      foliageBase = Color(0xFF2C3E2A),
      waterPool = Color(0xFF0C485E),
      foliageHighlight = Color(0xFFFF7043),
    )
    worldId == "destiny_guardians" || areaId.contains("destiny") -> EnvironmentPalette(
      skyZenith = Color(0xFF0D1A33),
      skyHorizon = Color(0xFF3D5E8C),
      skylineFill = Color(0xFF162742),
      groundBase = Color(0xFF222D3D),
      groundTileAlt = Color(0xFF2C3A4E),
      roadSurface = Color(0xFF2A3444),
      roadCurb = Color(0xFFFFD54F),
      laneStripe = Color(0xFF80D8FF),
      wallBody = Color(0xFF2A374A),
      wallTrim = Color(0xFFFFD54F),
      foliageBase = Color(0xFF285943),
      waterPool = Color(0xFF124D73),
      foliageHighlight = Color(0xFF64FFDA),
    )
    worldId == "just_cause_mobile" || areaId.contains("just_cause") -> EnvironmentPalette(
      skyZenith = Color(0xFF0D3A5E),
      skyHorizon = Color(0xFF2B86B0),
      skylineFill = Color(0xFF15384B),
      groundBase = Color(0xFF1D442E),
      groundTileAlt = Color(0xFF25573B),
      roadSurface = Color(0xFF3A3D3E),
      roadCurb = Color(0xFFA89670),
      laneStripe = Color(0xFFFFD54F),
      wallBody = Color(0xFF363C40),
      wallTrim = Color(0xFFFF3D71),
      foliageBase = Color(0xFF266634),
      waterPool = Color(0xFF00ACC1),
      foliageHighlight = Color(0xFF8BC34A),
    )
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
    worldId in setOf("chrono_vault", "campaign_origins") || skyThemeId == "neon_void" -> EnvironmentPalette(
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
    else -> EnvironmentPalette( // Urban metropolis fallback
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

fun effectiveCameraYawRad(): Float =
  if (activeCameraPerspective == CameraPerspective.TOP_DOWN) {
    -PI.toFloat() * 0.5f
  } else {
    activeCameraYawRad + activeCameraPreset.yawDeltaDeg * (PI.toFloat() / 180f)
  }

fun cameraRelativeCoords(wx: Float, wy: Float, camX: Float, camY: Float): Pair<Float, Float> {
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

fun worldVecToScreenDelta(worldAngle: Float, foreshorten: Float = PERSP_Y_FORESHORTEN): Offset {
  val screenAng = if (activeCameraPerspective == CameraPerspective.TOP_DOWN) {
    worldAngle
  } else {
    worldAngle - (effectiveCameraYawRad() + PI.toFloat() * 0.5f)
  }
  return Offset(cos(screenAng), sin(screenAng) * foreshorten)
}

fun isBehindFirstPersonCamera(wx: Float, wy: Float, camX: Float, camY: Float, margin: Float = 0.08f): Boolean {
  if (activeCameraPerspective == CameraPerspective.TOP_DOWN) return false
  val (_, camFwd) = cameraRelativeCoords(wx, wy, camX, camY)
  return if (activeCameraPerspective == CameraPerspective.FIRST_PERSON) {
    camFwd < margin
  } else {
    camFwd < nearClipFwdDepth() + margin
  }
}

fun clipSegmentToNearPlane(
  x1: Float,
  y1: Float,
  x2: Float,
  y2: Float,
  camX: Float,
  camY: Float,
  nearFwd: Float = nearClipFwdDepth(),
): Pair<Offset, Offset>? {
  if (activeCameraPerspective == CameraPerspective.TOP_DOWN) {
    return Pair(Offset(x1, y1), Offset(x2, y2))
  }
  val (_, f1) = cameraRelativeCoords(x1, y1, camX, camY)
  val (_, f2) = cameraRelativeCoords(x2, y2, camX, camY)
  if (f1 < nearFwd && f2 < nearFwd) return null
  var ax = x1
  var ay = y1
  var bx = x2
  var by = y2
  if (f1 < nearFwd) {
    val t = ((nearFwd - f1) / (f2 - f1)).coerceIn(0f, 1f)
    ax = x1 + (x2 - x1) * t
    ay = y1 + (y2 - y1) * t
  } else if (f2 < nearFwd) {
    val t = ((nearFwd - f2) / (f1 - f2)).coerceIn(0f, 1f)
    bx = x2 + (x1 - x2) * t
    by = y2 + (y1 - y2) * t
  }
  return Pair(Offset(ax, ay), Offset(bx, by))
}

fun clipWorldQuadToNearPlane(
  pts: List<Offset>,
  camX: Float,
  camY: Float,
  nearFwd: Float = nearClipFwdDepth(),
): List<Offset> {
  if (activeCameraPerspective == CameraPerspective.TOP_DOWN || pts.isEmpty()) return pts
  val out = ArrayList<Offset>(pts.size + 2)
  var prev = pts.last()
  var prevF = cameraRelativeCoords(prev.x, prev.y, camX, camY).second
  for (curr in pts) {
    val currF = cameraRelativeCoords(curr.x, curr.y, camX, camY).second
    val currIn = currF >= nearFwd
    val prevIn = prevF >= nearFwd
    if (currIn != prevIn) {
      val t = ((nearFwd - prevF) / (currF - prevF)).coerceIn(0f, 1f)
      out.add(Offset(prev.x + (curr.x - prev.x) * t, prev.y + (curr.y - prev.y) * t))
    }
    if (currIn) out.add(curr)
    prev = curr
    prevF = currF
  }
  return out
}

fun perspectiveScaleForRelY(relY: Float): Float =
  if (activeCameraPerspective == CameraPerspective.TOP_DOWN) 1.0f
  else (0.80f + (relY - 0.5f) * activePerspTilt()).coerceIn(0.36f, 1.48f)

fun perspectiveScaleForRelY(relY: Float, w: Float, h: Float): Float =
  perspectiveScaleForRelY(relY) * canvasDensityScale(w, h)

fun perspectiveScaleForWorld(wx: Float, wy: Float, camX: Float, camY: Float): Float {
  if (activeCameraPerspective == CameraPerspective.TOP_DOWN) return 1.0f
  val (_, camFwd) = cameraRelativeCoords(wx, wy, camX, camY)
  if (activeCameraPerspective == CameraPerspective.FIRST_PERSON) {
    return (0.76f / camFwd.coerceAtLeast(0.18f)).coerceIn(0.16f, 3.00f)
  }
  val camBack = thirdPersonCamBack()
  val depth = (camBack + camFwd).coerceAtLeast(0.18f)
  return (camBack / depth).coerceIn(0.22f, 2.25f)
}

fun perspectiveScaleForWorld(wx: Float, wy: Float, camX: Float, camY: Float, w: Float, h: Float): Float =
  perspectiveScaleForWorld(wx, wy, camX, camY) * canvasDensityScale(w, h)

fun worldToPerspectiveScreen(
  wx: Float,
  wy: Float,
  camX: Float,
  camY: Float,
  w: Float,
  h: Float,
): Offset {
  val zoom = currentWorldViewZoom()
  val focusX = camX + 0.5f
  val focusY = camY + 0.5f

  if (activeCameraPerspective == CameraPerspective.TOP_DOWN) {
    val gridS = (minOf(w, h) / 12.0f) * zoom
    val sx = w * 0.5f + (wx - focusX) * gridS
    val sy = h * 0.5f + (wy - focusY) * gridS
    return Offset(sx, sy)
  }

  val horizonPx = h * activeHorizonRatio()
  val groundH = (h - horizonPx).coerceAtLeast(1f)
  val axis = worldAxisPx(w, h)
  val (camRight, camFwd) = cameraRelativeCoords(wx, wy, camX, camY)

  if (activeCameraPerspective == CameraPerspective.FIRST_PERSON) {
    val z = camFwd.coerceAtLeast(0.06f)
    val fX = w * 0.78f * zoom
    val fY = groundH * 1.45f * zoom
    val effEyeZ = (EYE_Z_FIRST_PERSON + activeFirstPersonEyeLiftZ).coerceAtLeast(0.04f)
    val sx = (w * 0.5f + (camRight / z) * fX).coerceIn(-12000f, w + 12000f)
    val sy = (horizonPx + (effEyeZ / z) * fY).coerceIn(-12000f, h + 12000f)
    return Offset(sx, sy)
  }

  val shoulder = activeCameraPreset.shoulderOffset
  val camBack = thirdPersonCamBack(zoom)
  val depth = (camBack + camFwd).coerceAtLeast(0.14f)
  val perspFactor = camBack / depth
  val playerOffsetY = groundH * 0.56f
  val fX = axis * 0.68f * zoom
  val sx = (w * 0.5f + (camRight - shoulder) * fX * perspFactor).coerceIn(-12000f, w + 12000f)
  val sy = (horizonPx + playerOffsetY * perspFactor).coerceIn(-12000f, h + 12000f)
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
  val relZ = wz - activeCameraBaseZ
  if (abs(relZ) < 0.0005f) return base
  val zoom = currentWorldViewZoom()
  if (activeCameraPerspective == CameraPerspective.TOP_DOWN) {
    val gridS = (minOf(w, h) / 12.0f) * zoom
    return Offset(base.x, (base.y - relZ * gridS * 0.42f).coerceIn(-14000f, h + 14000f))
  }
  val horizonPx = h * activeHorizonRatio()
  val groundH = (h - horizonPx).coerceAtLeast(1f)
  val (_, camFwd) = cameraRelativeCoords(wx, wy, camX, camY)
  if (activeCameraPerspective == CameraPerspective.FIRST_PERSON) {
    val z = camFwd.coerceAtLeast(0.18f)
    val fY = groundH * 1.45f * zoom
    val liftPx = (relZ / z) * fY
    return Offset(base.x, (base.y - liftPx).coerceIn(-14000f, h + 14000f))
  }
  val axis = worldAxisPx(w, h)
  val ext = activeExtrudeScale()
  val camBack = thirdPersonCamBack(zoom)
  val depth = (camBack + camFwd).coerceAtLeast(0.42f)
  val perspFactor = (camBack / depth).coerceAtMost(2.65f)
  val liftPx = relZ * axis * 0.36f * ext * perspFactor * zoom
  return Offset(base.x, (base.y - liftPx).coerceIn(-14000f, h + 14000f))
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
  val focusX = camX + 0.5f
  val focusY = camY + 0.5f

  if (activeCameraPerspective == CameraPerspective.TOP_DOWN) {
    val gridS = (minOf(w, h) / 12.0f) * zoom
    val wx = focusX + (px - w * 0.5f) / gridS.coerceAtLeast(1f)
    val wy = focusY + (py - h * 0.5f) / gridS.coerceAtLeast(1f)
    return Pair(wx, wy)
  }

  val horizonPx = h * activeHorizonRatio()
  val groundH = (h - horizonPx).coerceAtLeast(1f)
  val yaw = effectiveCameraYawRad()
  val cosY = cos(yaw)
  val sinY = sin(yaw)

  if (activeCameraPerspective == CameraPerspective.FIRST_PERSON) {
    val fX = w * 0.78f * zoom
    val fY = groundH * 1.45f * zoom
    val denomY = (py - horizonPx).coerceAtLeast(groundH * 0.03f)
    val effEyeZ = (EYE_Z_FIRST_PERSON + activeFirstPersonEyeLiftZ).coerceAtLeast(0.04f)
    val z = ((effEyeZ * fY) / denomY).coerceIn(0.08f, 24.0f)
    val camRight = ((px - w * 0.5f) * z) / fX.coerceAtLeast(1f)
    val wx = focusX + z * cosY - camRight * sinY
    val wy = focusY + z * sinY + camRight * cosY
    return Pair(wx, wy)
  }

  val axis = worldAxisPx(w, h)
  val shoulder = activeCameraPreset.shoulderOffset
  val camBack = thirdPersonCamBack(zoom)
  val playerOffsetY = (groundH * 0.56f).coerceAtLeast(1f)
  val denomY = (py - horizonPx).coerceAtLeast(groundH * 0.03f)
  val perspFactor = (denomY / playerOffsetY).coerceIn(0.05f, 4.0f)
  val depth = camBack / perspFactor
  val camFwd = depth - camBack
  val fX = (axis * 0.68f * zoom).coerceAtLeast(1f)
  val camRight = (px - w * 0.5f) / (fX * perspFactor) + shoulder
  val wx = focusX + camFwd * cosY - camRight * sinY
  val wy = focusY + camFwd * sinY + camRight * cosY
  return Pair(wx, wy)
}

data class ArenaScreenTapHit(
  val kind: String,
  val id: String,
  val wx: Float,
  val wy: Float,
  val distSqPx: Float,
)

fun findScreenTappedInteractiveTarget(
  px: Float,
  py: Float,
  sim: ArenaSimState,
  camX: Float,
  camY: Float,
  w: Float,
  h: Float,
): ArenaScreenTapHit? {
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return null
  val resScale = canvasDensityScale(w, h)
  val maxHitR = 50f * resScale
  val maxHitRSq = maxHitR * maxHitR
  var best: ArenaScreenTapHit? = null

  fun offer(kind: String, id: String, wx: Float, wy: Float, wz: Float, priorityBonusPx: Float = 0f, reachSqWorld: Float = 0.65f * 0.65f) {
    val pdx = wx - sim.playerX
    val pdy = wy - sim.playerY
    if (pdx * pdx + pdy * pdy > reachSqWorld) return
    if (isBehindFirstPersonCamera(wx, wy, camX, camY, margin = 0.04f)) return
    val sc = world3dToScreen(wx, wy, wz, camX, camY, w, h)
    if (!sc.x.isFinite() || !sc.y.isFinite()) return
    val dx = px - sc.x
    val dy = py - sc.y
    val rawDistSq = dx * dx + dy * dy
    if (rawDistSq > maxHitRSq) return
    val scoreSq = (rawDistSq - priorityBonusPx * priorityBonusPx).coerceAtLeast(0f)
    if (best == null || scoreSq < best!!.distSqPx) {
      best = ArenaScreenTapHit(kind, id, wx, wy, scoreSq)
    }
  }

  if (sim.isUnderground) {
    for (ui in 0 until sim.undergroundPortals.size) {
      val ug = sim.undergroundPortals.getOrNull(ui) ?: continue
      offer("underground", ug.id, ug.x, ug.y, -0.60f, priorityBonusPx = 18f, reachSqWorld = (ug.triggerRadius + 0.65f) * (ug.triggerRadius + 0.65f))
      offer("underground", ug.id, ug.x, ug.y, -0.15f, priorityBonusPx = 18f, reachSqWorld = (ug.triggerRadius + 0.65f) * (ug.triggerRadius + 0.65f))
    }
    offer("ug_mainframe", "ug_mainframe", 12.0f, 12.0f, -0.52f, priorityBonusPx = 14f, reachSqWorld = 0.85f * 0.85f)
    offer("ug_conduit", "ug_conduit_n", 12.0f, 6.0f, -0.50f, priorityBonusPx = 12f, reachSqWorld = 1.6f * 1.6f)
    offer("ug_conduit", "ug_conduit_s", 12.0f, 18.0f, -0.50f, priorityBonusPx = 12f, reachSqWorld = 1.6f * 1.6f)
    return best
  }

  // Full-Height Sky Ladders (sampled across multiple rungs 0f..0.95f) & Sky Radar
  for (sli in 0 until sim.skyLadders.size) {
    val sl = sim.skyLadders.getOrNull(sli) ?: continue
    for (frac in floatArrayOf(0.05f, 0.25f, 0.50f, 0.75f, 0.96f)) {
      val rungZ = sl.bottomZ + (sl.topZ - sl.bottomZ) * frac
      offer("sky_ladder", sl.id, sl.x, sl.y, rungZ, priorityBonusPx = 20f, reachSqWorld = 0.95f * 0.95f)
    }
  }
  if (sim.isOnSkyPlatform) {
    offer("sky_radar", "sky_central", 12.0f, 12.0f, 1.05f, priorityBonusPx = 14f, reachSqWorld = 0.75f * 0.75f)
    return best
  }

  // Rooftop ladders (both front & back, multiple heights along the rungs) & buildings
  for (bi in 0 until sim.buildings.size) {
    val b = sim.buildings.getOrNull(bi) ?: continue
    if (sim.isOnRooftop && sim.rooftopBuildingId == b.id) {
      offer("rooftop_down", b.id, b.x + b.width * 0.5f, b.y + b.height * 0.5f, 0.38f, priorityBonusPx = 14f, reachSqWorld = 1.25f)
    } else {
      val ladderWx = b.x + b.width * 0.84f
      val frontY = b.y + b.height + 0.055f
      val backY = b.y - 0.055f
      offer("ladder", b.id, ladderWx, frontY, 0.14f, priorityBonusPx = 18f, reachSqWorld = 0.70f * 0.70f)
      offer("ladder", b.id, ladderWx, frontY, 0.34f, priorityBonusPx = 18f, reachSqWorld = 0.70f * 0.70f)
      offer("ladder", b.id, ladderWx, frontY, 0.58f, priorityBonusPx = 18f, reachSqWorld = 0.70f * 0.70f)
      offer("ladder", b.id, ladderWx, backY, 0.14f, priorityBonusPx = 18f, reachSqWorld = 0.70f * 0.70f)
      offer("ladder", b.id, ladderWx, backY, 0.34f, priorityBonusPx = 18f, reachSqWorld = 0.70f * 0.70f)
      offer("ladder", b.id, ladderWx, backY, 0.58f, priorityBonusPx = 18f, reachSqWorld = 0.70f * 0.70f)
      offer("building", b.id, b.x + b.width * 0.36f, b.y + b.height, 0.14f, priorityBonusPx = 8f, reachSqWorld = 0.72f * 0.72f)
    }
  }

  for (ui in 0 until sim.undergroundPortals.size) {
    val ug = sim.undergroundPortals.getOrNull(ui) ?: continue
    offer("underground", ug.id, ug.x, ug.y, ug.surfaceZ + 0.12f, priorityBonusPx = 16f, reachSqWorld = (ug.triggerRadius + 0.45f) * (ug.triggerRadius + 0.45f))
  }

  for (zi in 0 until sim.zipLines.size) {
    val z = sim.zipLines.getOrNull(zi) ?: continue
    offer("zipline", z.id, z.x1, z.y1, 0.28f, priorityBonusPx = 12f, reachSqWorld = 0.58f * 0.58f)
    offer("zipline", z.id, z.x2, z.y2, 0.28f, priorityBonusPx = 12f, reachSqWorld = 0.58f * 0.58f)
  }

  for (pi in 0 until sim.portals.size) {
    val por = sim.portals.getOrNull(pi) ?: continue
    offer("portal", por.id, por.x, por.y, 0.24f, priorityBonusPx = 12f, reachSqWorld = 0.58f * 0.58f)
  }
  for (ti in 0 until sim.teleporters.size) {
    val tp = sim.teleporters.getOrNull(ti) ?: continue
    offer("teleporter", tp.id, tp.x, tp.y, 0.12f, priorityBonusPx = 10f, reachSqWorld = 0.58f * 0.58f)
  }

  for (si in 0 until sim.worldStations.size) {
    val st = sim.worldStations.getOrNull(si) ?: continue
    offer("station", st.id, st.x, st.y, 0.22f, priorityBonusPx = 14f, reachSqWorld = 0.58f * 0.58f)
  }

  for (li in 0 until sim.lootCrates.size) {
    val crate = sim.lootCrates.getOrNull(li) ?: continue
    if (!crate.opened) offer("crate", crate.id, crate.x, crate.y, 0.10f, priorityBonusPx = 12f, reachSqWorld = 0.50f * 0.50f)
  }
  for (ci in 0 until sim.catEasterEggs.size) {
    val cat = sim.catEasterEggs.getOrNull(ci) ?: continue
    if (!cat.found) offer("cat", cat.id, cat.x, cat.y, 0.10f, priorityBonusPx = 12f, reachSqWorld = 0.48f * 0.48f)
  }
  for (di in 0 until sim.dogEasterEggs.size) {
    val dog = sim.dogEasterEggs.getOrNull(di) ?: continue
    if (!dog.found) offer("dog", dog.id, dog.x, dog.y, 0.10f, priorityBonusPx = 12f, reachSqWorld = 0.48f * 0.48f)
  }
  for (ei in 0 until sim.drawingEasterEggs.size) {
    val egg = sim.drawingEasterEggs.getOrNull(ei) ?: continue
    if (!egg.found) offer("egg", egg.id, egg.x, egg.y, 0.14f, priorityBonusPx = 12f, reachSqWorld = 0.48f * 0.48f)
  }
  for (ri in 0 until sim.restCamps.size) {
    val camp = sim.restCamps.getOrNull(ri) ?: continue
    offer("camp", camp.id, camp.x, camp.y, 0.10f, priorityBonusPx = 6f, reachSqWorld = (camp.radius + 0.30f) * (camp.radius + 0.30f))
  }
  for (tuIdx in 0 until sim.transitUnits.size) {
    val tu = sim.transitUnits.getOrNull(tuIdx) ?: continue
    offer("transit", tu.id, tu.currentX(), tu.currentY(), 0.16f, priorityBonusPx = 10f, reachSqWorld = 0.58f * 0.58f)
  }
  for (pvIdx in 0 until sim.worldParkedVehicles.size) {
    val pv = sim.worldParkedVehicles.getOrNull(pvIdx) ?: continue
    offer("parked_vehicle", pv.id, pv.x, pv.y, 0.16f, priorityBonusPx = 10f, reachSqWorld = 0.58f * 0.58f)
  }
  for (trIdx in 0 until sim.traps.size) {
    val trap = sim.traps.getOrNull(trIdx) ?: continue
    if (trap.cooldownTicks <= 0f) offer("trap", trap.id, trap.x, trap.y, 0.08f, priorityBonusPx = 4f, reachSqWorld = 0.48f * 0.48f)
  }
  for (prIdx in 0 until sim.structureProps.size) {
    val prop = sim.structureProps.getOrNull(prIdx) ?: continue
    if (prop.interactCdTicks <= 0f) offer("prop", prop.id, prop.x, prop.y, 0.18f, priorityBonusPx = 2f, reachSqWorld = 0.52f * 0.52f)
  }

  return best
}

class ArenaBackdropCache {
  private data class CachedEntry(
    val bgBrush: Brush,
    val skyBrush: Brush,
  )

  private val lruCache = object : LinkedHashMap<String, CachedEntry>(32, 0.75f, true) {}
  private var maxCacheEntries: Int = 32

  fun configure(ramShaderCacheEnabled: Boolean, ramBudgetMb: Int) {
    val target = when {
      !ramShaderCacheEnabled -> 0
      ramBudgetMb >= 768 -> 64
      ramBudgetMb >= 512 -> 48
      ramBudgetMb >= 256 -> 32
      else -> 16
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
        "brick_verse_nexus" -> Color(0xFF2E9A4E)
        "cod_waw", "cod_bo1", "cod_bo2", "cod_mw" -> Color(0xFF7D592D)
        "sector_zero" -> Color(0xFF2D6A9E)
        "blacklight_conduit" -> Color(0xFF8C2D28)
        "hellbreaker_citadel" -> Color(0xFF8E2424)
        "chrono_vault" -> Color(0xFF2856A3)
        "gotham_arkham" -> Color(0xFF16695D)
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
        "just_cause_mobile" -> Color(0xFF207E87)
        "destiny_guardians" -> Color(0xFF3B658E)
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
  isUnderground: Boolean = false,
  consoleId: String = "universal_web",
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
  val consoleEnv = GameCollectionConsoleCatalog.consoleById(consoleId).environment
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

  if (isUnderground) {
    // Well-Lit Industrial Subterranean Bunker Environment (Slate-Teal Vault + Warm Sodium & Cyan Conduit Lighting)
    val ugBaseBg = if (highContrast) Color(0xFF0A1622) else Color(0xFF152D40)
    if (horizonY > 1f) {
      val ceilingBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF0D2030), Color(0xFF1A3A52), Color(0xFF214A66)),
        startY = 0f,
        endY = (horizonY * 1.15f).coerceAtLeast(h * 0.35f),
      )
      drawRect(brush = ceilingBrush, topLeft = Offset.Zero, size = Size(w, horizonY))
      val floorBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF1C3F59), Color(0xFF163247), Color(0xFF102536)),
        startY = horizonY,
        endY = h,
      )
      drawRect(brush = floorBrush, topLeft = Offset(0f, horizonY), size = Size(w, (h - horizonY).coerceAtLeast(1f)))

      // Overhead Vault Steel Girders & Industrial Strip Lights
      val girderCount = 7
      for (gi in 0..girderCount) {
        val gx = (gi / girderCount.toFloat()) * w
        drawLine(
          Color(0xFF264863),
          Offset(gx, 0f),
          Offset(w * 0.5f + (gx - w * 0.5f) * 1.35f, horizonY),
          strokeWidth = 7.0f,
          cap = StrokeCap.Square,
        )
        drawLine(
          Color(0xFF47789E),
          Offset(gx, 0f),
          Offset(w * 0.5f + (gx - w * 0.5f) * 1.35f, horizonY),
          strokeWidth = 2.4f,
        )
      }
      for (lt in listOf(0.22f, 0.48f, 0.76f)) {
        val ly = horizonY * lt
        drawLine(Color(0xFF284660), Offset(0f, ly), Offset(w, ly), strokeWidth = 5.0f)
        drawLine(
          Color(0xFF4DD0E1).copy(alpha = 0.72f + pulse * 0.20f),
          Offset(0f, ly),
          Offset(w, ly),
          strokeWidth = 2.6f,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(26f, 14f)),
        )
        for (li in 1..5) {
          val lx = (li / 6.0f) * w
          drawCircle(Color(0xFFFFE082).copy(alpha = 0.34f + pulse * 0.16f), radius = 24f, center = Offset(lx, ly))
          drawCircle(Color(0xFFFFD54F), radius = 6.5f, center = Offset(lx, ly))
          drawCircle(Color.White, radius = 3.2f, center = Offset(lx, ly))
        }
      }
      drawLine(Color(0xFF26C6DA).copy(alpha = 0.88f), Offset(0f, horizonY), Offset(w, horizonY), strokeWidth = 3.5f)
    } else {
      drawRect(color = ugBaseBg)
    }

    // Distinct Subterranean Steel-Plate Floor Tiles & Diamond Conduit Grid (completely different from ground!)
    val focusXUg = camX + 0.5f
    val focusYUg = camY + 0.5f
    val ugStep = if (lowGraphics || ramGraphicsMode == RamGraphicsMode.LOW_RAM_BOOST) 2 else 1
    val ugPad = if (activeCameraPerspective == CameraPerspective.TOP_DOWN) 10 else 9
    val midXUg = floor(focusXUg).toInt()
    val midYUg = floor(focusYUg).toInt()
    val minTXUg = (((midXUg - ugPad).coerceAtLeast(0)) / ugStep) * ugStep
    val maxTXUg = (midXUg + ugPad + 1).coerceAtMost(ARENA_WORLD_SIZE.toInt() - ugStep)
    val minTYUg = (((midYUg - ugPad).coerceAtLeast(0)) / ugStep) * ugStep
    val maxTYUg = (midYUg + ugPad + 1).coerceAtMost(ARENA_WORLD_SIZE.toInt() - ugStep)
    val ugTileA = Color(0xFF19364C)
    val ugTileB = Color(0xFF20425C)
    val ugCorridorTint = Color(0xFF234D6B)

    for (ty in minTYUg..maxTYUg step ugStep) {
      for (tx in minTXUg..maxTXUg step ugStep) {
        val rawQuad = listOf(
          Offset(tx.toFloat(), ty.toFloat()),
          Offset((tx + ugStep).toFloat(), ty.toFloat()),
          Offset((tx + ugStep).toFloat(), (ty + ugStep).toFloat()),
          Offset(tx.toFloat(), (ty + ugStep).toFloat()),
        )
        val clippedWorld = clipWorldQuadToNearPlane(rawQuad, camX, camY)
        if (clippedWorld.size < 3) continue
        val screenPts = clippedWorld.map { pt -> world3dToScreen(pt.x, pt.y, -0.65f, camX, camY, w, h) }
        val minSy = screenPts.minOf { it.y }
        val maxSy = screenPts.maxOf { it.y }
        val minSx = screenPts.minOf { it.x }
        val maxSx = screenPts.maxOf { it.x }
        if (activeCameraPerspective != CameraPerspective.TOP_DOWN && maxSy < horizonY - 2f) continue
        if (minSy > h + 80f || maxSx < -80f || minSx > w + 80f) continue
        val tilePath = Path().apply {
          moveTo(screenPts[0].x, screenPts[0].y)
          for (pIdx in 1 until screenPts.size) lineTo(screenPts[pIdx].x, screenPts[pIdx].y)
          close()
        }
        val inTunnelCorridor = (tx in 10..13) || (ty in 10..13)
        val checker = ((tx / ugStep) + (ty / ugStep)) % 2 == 0
        val plateCol = when {
          inTunnelCorridor && checker -> ugCorridorTint
          checker -> ugTileA
          else -> ugTileB
        }
        drawPath(tilePath, color = plateCol.copy(alpha = 0.94f))
        // Distinct Subterranean Diagonal Truss & Riveted Amber/Cyan Grid Seams
        val seamCol = if (inTunnelCorridor) Color(0xFF4DD0E1).copy(alpha = 0.42f) else Color(0xFFFFB74D).copy(alpha = 0.28f)
        drawPath(tilePath, color = seamCol, style = Stroke(width = 1.6f))
        if (!lowGraphics && screenPts.size >= 4) {
          drawLine(
            Color(0xFF80DEEA).copy(alpha = 0.20f),
            screenPts[0],
            screenPts[2],
            strokeWidth = 1.1f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
          )
        }
      }
    }

    // Perimeter Subterranean Bulkhead Walls (keeps underground visibly enclosed on all 4 map borders)
    val ugWallCol = Color(0xFF0E1D2B)
    val ugTrimCol = Color(0xFFFFB74D)
    for ((x1, y1, x2, y2) in listOf(
      listOf(0f, 0f, ARENA_WORLD_SIZE, 0f),
      listOf(0f, ARENA_WORLD_SIZE, ARENA_WORLD_SIZE, ARENA_WORLD_SIZE),
      listOf(0f, 0f, 0f, ARENA_WORLD_SIZE),
      listOf(ARENA_WORLD_SIZE, 0f, ARENA_WORLD_SIZE, ARENA_WORLD_SIZE),
    )) {
      clipSegmentToNearPlane(x1, y1, x2, y2, camX, camY)?.let { (ca, cb) ->
        val pa = world3dToScreen(ca.x, ca.y, -0.65f, camX, camY, w, h)
        val pb = world3dToScreen(cb.x, cb.y, -0.65f, camX, camY, w, h)
        drawLine(ugWallCol, pa, pb, strokeWidth = 18f, cap = StrokeCap.Square)
        drawLine(ugTrimCol.copy(alpha = 0.72f), pa, pb, strokeWidth = 3.5f, cap = StrokeCap.Square)
      }
    }
    if (consoleId != "universal_web") {
      drawConsoleEnvironmentOverlay(
        consoleEnv = consoleEnv,
        horizonY = horizonY,
        pulse = pulse,
        reduceMotion = reduceMotion,
        reduceFlashes = reduceFlashes,
        highContrast = highContrast,
        lowGraphics = lowGraphics,
        isUnderground = true,
        animTimeTicks = animTimeTicks,
      )
    }
    return
  }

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
      val yaw = effectiveCameraYawRad()
      val silColor = envPalette.skylineFill
      val sideColor = lerp(envPalette.skylineFill, Color.Black, 0.32f)
      val rimColor = lerp(envPalette.skyHorizon, if (outerFrontier) Color(0xFFE040FB) else effAccent, 0.45f).copy(alpha = 0.62f)
      val ridgeSamples = when (ramGraphicsMode) {
        RamGraphicsMode.LOW_RAM_BOOST -> 18
        RamGraphicsMode.BALANCED -> 28
        RamGraphicsMode.HIGH_RAM_DETAIL -> 36
        RamGraphicsMode.MAX_RAM_ULTRA -> 44
      }
      // Seamless 360-degree wrapped volumetric sun/moon disc & celestial vista
      val sunAzimuth = -0.65f
      var sunDelta = sunAzimuth - yaw
      while (sunDelta > PI.toFloat()) sunDelta -= (2f * PI.toFloat())
      while (sunDelta < -PI.toFloat()) sunDelta += (2f * PI.toFloat())
      val fovH = 1.65f
      val latCam = -(camX - ARENA_CENTER) * sin(yaw) + (camY - ARENA_CENTER) * cos(yaw)
      val sunX = w * 0.5f + (sunDelta / fovH) * w - (latCam * 6f)
      if (sunX in -horizonY..w + horizonY) {
        when (worldId) {
          "destiny_guardians" -> {
            // Iconic colossal floating Traveler Sphere in orbital sky
            val travR = horizonY * 0.34f
            val travY = horizonY * 0.44f
            drawCircle(Color(0xFF80D8FF).copy(alpha = 0.22f + pulse * 0.08f), radius = travR * 1.45f, center = Offset(sunX, travY))
            drawCircle(Color(0xFFE3ECF5).copy(alpha = 0.88f), radius = travR, center = Offset(sunX, travY))
            drawCircle(Color(0xFFB0C4D8), radius = travR * 0.82f, center = Offset(sunX + travR * 0.12f, travY + travR * 0.14f), style = Stroke(width = 2.2f))
            drawLine(Color(0xFF546E7A), Offset(sunX - travR * 0.65f, travY + travR * 0.22f), Offset(sunX + travR * 0.65f, travY - travR * 0.18f), strokeWidth = 2f)
          }
          "sector_star_wars_nexus", "aegis_starblade" -> {
            // Twin Tatooine Suns + distant orbital station crescent
            drawCircle(Color(0xFFFFD54F).copy(alpha = 0.42f + pulse * 0.10f), radius = horizonY * 0.24f, center = Offset(sunX, horizonY * 0.46f))
            drawCircle(Color(0xFFFF7043).copy(alpha = 0.38f + pulse * 0.08f), radius = horizonY * 0.16f, center = Offset(sunX + horizonY * 0.32f, horizonY * 0.62f))
            val dsX = sunX - horizonY * 0.48f
            val dsY = horizonY * 0.34f
            val dsR = horizonY * 0.19f
            drawCircle(Color(0xFF283A52).copy(alpha = 0.55f), radius = dsR, center = Offset(dsX, dsY))
            drawCircle(Color(0xFF90A4AE).copy(alpha = 0.35f), radius = dsR * 0.28f, center = Offset(dsX - dsR * 0.32f, dsY - dsR * 0.28f), style = Stroke(width = 1.6f))
          }
          "gotham_arkham" -> {
            // Glowing Bat-Signal Spotlight Beam projected into storm clouds
            val beamPath = Path().apply {
              moveTo(sunX - 8f, horizonY)
              lineTo(sunX - horizonY * 0.34f, horizonY * 0.26f)
              lineTo(sunX + horizonY * 0.34f, horizonY * 0.26f)
              lineTo(sunX + 8f, horizonY)
              close()
            }
            drawPath(beamPath, color = Color(0xFFFFD54F).copy(alpha = 0.12f + pulse * 0.06f))
            drawOval(Color(0xFFFFD54F).copy(alpha = 0.45f), topLeft = Offset(sunX - horizonY * 0.22f, horizonY * 0.18f), size = Size(horizonY * 0.44f, horizonY * 0.26f))
            drawOval(Color(0xFF0A101E), topLeft = Offset(sunX - horizonY * 0.12f, horizonY * 0.25f), size = Size(horizonY * 0.24f, horizonY * 0.12f))
          }
          else -> {
            if (ramGraphicsMode == RamGraphicsMode.HIGH_RAM_DETAIL || ramGraphicsMode == RamGraphicsMode.MAX_RAM_ULTRA) {
              drawCircle(envPalette.skyHorizon.copy(alpha = 0.35f + pulse * 0.08f), radius = horizonY * 0.72f, center = Offset(sunX, horizonY * 0.56f))
            }
            drawCircle(lerp(envPalette.skyHorizon, effAccent, 0.45f).copy(alpha = 0.32f + pulse * 0.10f), radius = horizonY * 0.42f, center = Offset(sunX, horizonY * 0.52f))
          }
        }
      }

      // Celestial Starfield & Auroral Cosmic Ribbon (replaces skyscraper skyline backdrop)
      val yawRadWrap = yaw + latCam * 0.08f
      val starCount = if (ramGraphicsMode == RamGraphicsMode.LOW_RAM_BOOST) 12 else 22
      for (sIdx in 0 until starCount) {
        val fracX = (((sIdx * 0.381966f - yawRadWrap / (2f * PI.toFloat())) % 1f) + 1f) % 1f
        val sx = fracX * w
        val sy = horizonY * (0.10f + ((sIdx * 53) % 52) / 100f)
        val twinkle = if (reduceMotion || reduceFlashes) 0.55f else 0.35f + 0.50f * ((sin(backdropRad(0.08f, sIdx * 0.9f)) + 1f) * 0.5f)
        drawCircle(
          color = Color.White.copy(alpha = twinkle * 0.65f),
          radius = if (sIdx % 4 == 0) 2.2f else 1.3f,
          center = Offset(sx, sy),
        )
      }
      val auroraDrift = if (reduceMotion) 0f else sin(backdropRad(0.03f)) * 0.45f
      val auroraPath = Path().apply {
        val steps = 16
        for (i in 0..steps) {
          val t = i / steps.toFloat()
          val ax = t * w
          val ay = horizonY * (0.28f + 0.10f * sin(t * 5.2f + yawRadWrap * 1.4f + auroraDrift))
          if (i == 0) moveTo(ax, ay) else lineTo(ax, ay)
        }
      }
      drawPath(auroraPath, color = effAccent.copy(alpha = 0.16f + pulse * 0.08f), style = Stroke(width = (horizonY * 0.18f).coerceAtLeast(8f), cap = StrokeCap.Round))
      drawPath(auroraPath, color = secondaryColor.copy(alpha = 0.22f), style = Stroke(width = (horizonY * 0.07f).coerceAtLeast(3f), cap = StrokeCap.Round))

      // Parallax Natural Mountain Ridges & Mesa Plateaus (far mist layer + near shadowed crest)
      val farRidge = Path().apply {
        moveTo(0f, horizonY)
        for (i in 0..ridgeSamples) {
          val t = i / ridgeSamples.toFloat()
          val px = t * w
          val phase = t * 8.4f + yawRadWrap * 1.6f
          val hNorm = 0.30f + 0.18f * sin(phase) + 0.11f * cos(phase * 2.15f + 1.1f) + 0.06f * sin(phase * 4.1f)
          val py = (horizonY - horizonY * hNorm.coerceIn(0.10f, 0.72f))
          lineTo(px, py)
        }
        lineTo(w, horizonY)
        close()
      }
      drawPath(farRidge, color = lerp(silColor, envPalette.skyHorizon, 0.34f).copy(alpha = 0.85f))

      val nearRidge = Path().apply {
        moveTo(0f, horizonY)
        for (i in 0..ridgeSamples) {
          val t = i / ridgeSamples.toFloat()
          val px = t * w
          val phase = t * 11.2f + yawRadWrap * 2.4f + 1.85f
          val hNorm = 0.20f + 0.14f * sin(phase) + 0.09f * sin(phase * 2.7f + 0.6f) + 0.05f * cos(phase * 5.3f)
          val py = (horizonY - horizonY * hNorm.coerceIn(0.06f, 0.56f))
          lineTo(px, py)
        }
        lineTo(w, horizonY)
        close()
      }
      drawPath(nearRidge, color = sideColor.copy(alpha = 0.92f))
      // Crisp illuminated mountain crest stroke (no close bottom edge)
      val crestStroke = Path().apply {
        for (i in 0..ridgeSamples) {
          val t = i / ridgeSamples.toFloat()
          val px = t * w
          val phase = t * 11.2f + yawRadWrap * 2.4f + 1.85f
          val hNorm = 0.20f + 0.14f * sin(phase) + 0.09f * sin(phase * 2.7f + 0.6f) + 0.05f * cos(phase * 5.3f)
          val py = (horizonY - horizonY * hNorm.coerceIn(0.06f, 0.56f))
          if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
      }
      drawPath(crestStroke, color = rimColor.copy(alpha = 0.52f), style = Stroke(width = 2.0f))

      // Soft drifting atmospheric cloud / mist banks along the distant valley
      val cloudCount = if (ramGraphicsMode == RamGraphicsMode.LOW_RAM_BOOST) 4 else 7
      for (cIdx in 0 until cloudCount) {
        val cFrac = (((cIdx * 0.29f - yawRadWrap * 0.28f + (if (reduceMotion) 0f else animTimeTicks.toFloat() * 0.00018f)) % 1.2f) + 1.2f) % 1.2f - 0.1f
        val cx = cFrac * w
        val cy = horizonY * (0.58f + (cIdx % 3) * 0.11f)
        val cw = w * (0.14f + (cIdx % 2) * 0.07f)
        val ch = (horizonY * 0.12f).coerceAtLeast(8f)
        drawOval(
          color = envPalette.skyHorizon.copy(alpha = 0.28f),
          topLeft = Offset(cx - cw * 0.5f, cy - ch * 0.5f),
          size = Size(cw, ch),
        )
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
    if (consoleId != "universal_web") {
      drawConsoleEnvironmentOverlay(
        consoleEnv = consoleEnv,
        horizonY = horizonY,
        pulse = pulse,
        reduceMotion = reduceMotion,
        reduceFlashes = reduceFlashes,
        highContrast = highContrast,
        lowGraphics = lowGraphics,
        isUnderground = false,
        animTimeTicks = animTimeTicks,
      )
    }
  }

  val focusX = camX + 0.5f
  val focusY = camY + 0.5f

  // Visible 2.5D / 3D Projected Ground Terrain Tiles with near-plane clipping
  if (!highContrast) {
    val tileStep = if (lowGraphics || ramGraphicsMode == RamGraphicsMode.LOW_RAM_BOOST) 2 else 1
    val pad = when (activeCameraPerspective) {
      CameraPerspective.TOP_DOWN -> 12
      CameraPerspective.FIRST_PERSON -> 10
      CameraPerspective.THIRD_PERSON -> 10
    }
    val midX = floor(focusX).toInt()
    val midY = floor(focusY).toInt()
    val minTX = (((midX - pad).coerceAtLeast(0)) / tileStep) * tileStep
    val maxTX = (midX + pad + 1).coerceAtMost(ARENA_WORLD_SIZE.toInt() - tileStep)
    val minTY = (((midY - pad).coerceAtLeast(0)) / tileStep) * tileStep
    val maxTY = (midY + pad + 1).coerceAtMost(ARENA_WORLD_SIZE.toInt() - tileStep)
    for (ty in minTY..maxTY step tileStep) {
      for (tx in minTX..maxTX step tileStep) {
        val rawQuad = listOf(
          Offset(tx.toFloat(), ty.toFloat()),
          Offset((tx + tileStep).toFloat(), ty.toFloat()),
          Offset((tx + tileStep).toFloat(), (ty + tileStep).toFloat()),
          Offset(tx.toFloat(), (ty + tileStep).toFloat()),
        )
        val clippedWorld = clipWorldQuadToNearPlane(rawQuad, camX, camY)
        if (clippedWorld.size < 3) continue
        val screenPts = clippedWorld.map { pt -> worldToPerspectiveScreen(pt.x, pt.y, camX, camY, w, h) }
        val minSy = screenPts.minOf { it.y }
        val maxSy = screenPts.maxOf { it.y }
        val minSx = screenPts.minOf { it.x }
        val maxSx = screenPts.maxOf { it.x }
        if (activeCameraPerspective != CameraPerspective.TOP_DOWN && maxSy < horizonY - 2f) continue
        if (minSy > h + 80f) continue
        if (maxSx < -80f || minSx > w + 80f) continue
        val tilePath = Path().apply {
          moveTo(screenPts[0].x, screenPts[0].y)
          for (pIdx in 1 until screenPts.size) {
            lineTo(screenPts[pIdx].x, screenPts[pIdx].y)
          }
          close()
        }
        val checker = ((tx / tileStep) + (ty / tileStep)) % 2 == 0
        val slabCol = if (checker) envPalette.groundBase else envPalette.groundTileAlt
        drawPath(tilePath, color = slabCol.copy(alpha = 0.88f))
        if (!lowGraphics) {
          drawPath(tilePath, color = envPalette.roadCurb.copy(alpha = 0.22f), style = Stroke(width = 1.2f))
          if (worldId == "brick_verse_nexus") {
            val cWorldX = tx + tileStep * 0.5f
            val cWorldY = ty + tileStep * 0.5f
            if (!isBehindFirstPersonCamera(cWorldX, cWorldY, camX, camY, margin = 0.05f)) {
              val studPos = worldToPerspectiveScreen(cWorldX, cWorldY, camX, camY, w, h)
              val studSc = perspectiveScaleForWorld(cWorldX, cWorldY, camX, camY, w, h)
              val rx = 7.5f * studSc * tileStep
              val ry = 4.8f * studSc * tileStep
              if (studPos.y >= horizonY && studPos.y <= h + 40f && rx > 2.2f) {
                drawOval(Color.Black.copy(alpha = 0.25f), Offset(studPos.x - rx, studPos.y - ry + 1.5f * studSc), Size(rx * 2f, ry * 2f))
                drawOval(lerp(slabCol, Color.White, 0.18f), Offset(studPos.x - rx, studPos.y - ry), Size(rx * 2f, ry * 2f))
                drawOval(Color.White.copy(alpha = 0.28f), Offset(studPos.x - rx, studPos.y - ry), Size(rx * 2f, ry * 2f), style = Stroke(width = 1.1f * studSc))
              }
            }
          }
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
      val rawCurb = if (vertical) {
        listOf(
          Offset(x1 - halfW - curbPad, y1),
          Offset(x1 + halfW + curbPad, y1),
          Offset(x2 + halfW + curbPad, y2),
          Offset(x2 - halfW - curbPad, y2),
        )
      } else {
        listOf(
          Offset(x1, y1 - halfW - curbPad),
          Offset(x2, y1 - halfW - curbPad),
          Offset(x2, y2 + halfW + curbPad),
          Offset(x1, y2 + halfW + curbPad),
        )
      }
      val curbClipped = clipWorldQuadToNearPlane(rawCurb, camX, camY)
      if (curbClipped.size < 3) return
      val curbPts = curbClipped.map { worldToPerspectiveScreen(it.x, it.y, camX, camY, w, h) }
      if (curbPts.maxOf { it.y } < horizonY - 12f || curbPts.minOf { it.y } > h + 60f) return
      if (curbPts.maxOf { it.x } < -80f || curbPts.minOf { it.x } > w + 80f) return
      val curbPath = Path().apply {
        moveTo(curbPts[0].x, curbPts[0].y)
        for (pIdx in 1 until curbPts.size) lineTo(curbPts[pIdx].x, curbPts[pIdx].y)
        close()
      }
      drawPath(curbPath, color = curbCol)

      val rawRoad = if (vertical) {
        listOf(
          Offset(x1 - halfW, y1),
          Offset(x1 + halfW, y1),
          Offset(x2 + halfW, y2),
          Offset(x2 - halfW, y2),
        )
      } else {
        listOf(
          Offset(x1, y1 - halfW),
          Offset(x2, y1 - halfW),
          Offset(x2, y2 + halfW),
          Offset(x1, y2 + halfW),
        )
      }
      val roadClipped = clipWorldQuadToNearPlane(rawRoad, camX, camY)
      if (roadClipped.size < 3) return
      val roadPts = roadClipped.map { worldToPerspectiveScreen(it.x, it.y, camX, camY, w, h) }
      val roadPath = Path().apply {
        moveTo(roadPts[0].x, roadPts[0].y)
        for (pIdx in 1 until roadPts.size) lineTo(roadPts[pIdx].x, roadPts[pIdx].y)
        close()
      }
      drawPath(roadPath, color = roadCol)
    }

    val visRadius = if (activeCameraPerspective == CameraPerspective.TOP_DOWN) 6.5f else 10.5f
    val yMinVis = (focusY - visRadius).coerceIn(0f, ARENA_WORLD_SIZE)
    val yMaxVis = (focusY + visRadius).coerceIn(0f, ARENA_WORLD_SIZE)
    val xMinVis = (focusX - visRadius).coerceIn(0f, ARENA_WORLD_SIZE)
    val xMaxVis = (focusX + visRadius).coerceIn(0f, ARENA_WORLD_SIZE)

    val roadLines = floatArrayOf(1.5f, 4.0f, 8.0f, ARENA_CENTER, 16.0f, 20.0f, 22.5f)
    for (rx in roadLines) {
      if (rx < xMinVis - 0.8f || rx > xMaxVis + 0.8f) continue
      val isMajor = (rx == 4.0f || rx == ARENA_CENTER || rx == 20.0f)
      val hw = if (isMajor) 0.24f else 0.14f
      val cPad = if (isMajor) 0.08f else 0.045f
      drawPerspectiveRoadStrip(rx, yMinVis, rx, yMaxVis, hw, cPad, vertical = true)
      clipSegmentToNearPlane(rx, yMinVis, rx, yMaxVis, camX, camY)?.let { (wA, wB) ->
        val topP = worldToPerspectiveScreen(wA.x, wA.y, camX, camY, w, h)
        val botP = worldToPerspectiveScreen(wB.x, wB.y, camX, camY, w, h)
        if (isUrbanRoadWorld) {
          drawLine(dashCol, topP, botP, strokeWidth = if (isMajor) 2.6f else 1.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f)))
        } else {
          drawLine(dashCol, topP, botP, strokeWidth = if (isMajor) 2.4f else 1.6f)
        }
      }
    }
    for (ry in roadLines) {
      if (ry < yMinVis - 0.8f || ry > yMaxVis + 0.8f) continue
      val isMajor = (ry == 4.0f || ry == ARENA_CENTER || ry == 20.0f)
      val hw = if (isMajor) 0.22f else 0.13f
      val cPad = if (isMajor) 0.07f else 0.04f
      drawPerspectiveRoadStrip(xMinVis, ry, xMaxVis, ry, hw, cPad, vertical = false)
      clipSegmentToNearPlane(xMinVis, ry, xMaxVis, ry, camX, camY)?.let { (wA, wB) ->
        val leftP = worldToPerspectiveScreen(wA.x, wA.y, camX, camY, w, h)
        val rightP = worldToPerspectiveScreen(wB.x, wB.y, camX, camY, w, h)
        if (leftP.y >= horizonY - 12f || rightP.y >= horizonY - 12f) {
          if (isUrbanRoadWorld) {
            drawLine(dashCol, leftP, rightP, strokeWidth = if (isMajor) 2.4f else 1.6f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f)))
          } else {
            drawLine(dashCol, leftP, rightP, strokeWidth = if (isMajor) 2.2f else 1.5f)
          }
        }
      }
    }
    // Crosswalk stripes at nearby major intersections + central plaza paving around (12, 12)
    val majorAxes = floatArrayOf(4.0f, 12.0f, 20.0f)
    for (ix in majorAxes) {
      if (kotlin.math.abs(ix - focusX) > 7.5f) continue
      for (iy in majorAxes) {
        if (kotlin.math.abs(iy - focusY) > 7.5f) continue
        if (isBehindFirstPersonCamera(ix, iy, camX, camY, margin = 0.05f)) continue
        val ip = worldToPerspectiveScreen(ix, iy, camX, camY, w, h)
        val iSc = perspectiveScaleForWorld(ix, iy, camX, camY, w, h)
        if (ip.y >= horizonY && ip.y <= h + 60f && ip.x in -100f..w + 100f) {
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

    // Drawing-inspired world floor accents: TUU 5-color boulevard stripes, DUP orange conduit fissures, Blacklight tendrils
    if (worldId in setOf("mr_crossover_nexus", "spiderverse_queens", "campaign_origins", "cod_waw", "cod_bo1", "cod_bo2", "cod_mw")) {
      val bandColors = listOf(Color(0xFF2979FF), Color(0xFF11141C), Color(0xFFFF6D00), Color(0xFFE040FB), Color(0xFFFFD54F))
      bandColors.forEachIndexed { bIdx, col ->
        val offsetX = (bIdx - 2) * 0.095f
        clipSegmentToNearPlane(ARENA_CENTER + offsetX, (focusY - 4.5f).coerceAtLeast(0f), ARENA_CENTER + offsetX, (focusY + 4.5f).coerceAtMost(ARENA_WORLD_SIZE), camX, camY)?.let { (a, b) ->
          drawLine(col.copy(alpha = 0.46f), worldToPerspectiveScreen(a.x, a.y, camX, camY, w, h), worldToPerspectiveScreen(b.x, b.y, camX, camY, w, h), strokeWidth = 3.2f)
        }
      }
    } else if (worldId == "empire_city_infamous") {
      // Glowing DUP orange magma/conduit fissures branching across concrete plaza
      val fissures = listOf(
        Pair(Offset(ARENA_CENTER - 0.9f, ARENA_CENTER - 0.3f), Offset(ARENA_CENTER + 0.8f, ARENA_CENTER + 0.4f)),
        Pair(Offset(ARENA_CENTER - 0.4f, ARENA_CENTER + 0.9f), Offset(ARENA_CENTER + 0.5f, ARENA_CENTER - 0.8f)),
      )
      fissures.forEach { (s, e) ->
        clipSegmentToNearPlane(s.x, s.y, e.x, e.y, camX, camY)?.let { (a, b) ->
          val sa = worldToPerspectiveScreen(a.x, a.y, camX, camY, w, h)
          val sb = worldToPerspectiveScreen(b.x, b.y, camX, camY, w, h)
          drawLine(Color(0xFFFF6D00).copy(alpha = 0.32f + pulse * 0.16f), sa, sb, strokeWidth = 7f, cap = StrokeCap.Round)
          drawLine(Color(0xFFFFAB40).copy(alpha = 0.85f), sa, sb, strokeWidth = 2.6f, cap = StrokeCap.Round)
        }
      }
    } else if (worldId == "blacklight_conduit") {
      // Thick black-and-orange striped Blacklight bio-tendril veins across Gentek plaza
      val tendrils = listOf(
        Pair(Offset(ARENA_CENTER - 1.1f, ARENA_CENTER - 0.6f), Offset(ARENA_CENTER + 1.0f, ARENA_CENTER + 0.7f)),
        Pair(Offset(ARENA_CENTER + 1.0f, ARENA_CENTER - 0.5f), Offset(ARENA_CENTER - 0.8f, ARENA_CENTER + 0.9f)),
      )
      tendrils.forEach { (s, e) ->
        clipSegmentToNearPlane(s.x, s.y, e.x, e.y, camX, camY)?.let { (a, b) ->
          val sa = worldToPerspectiveScreen(a.x, a.y, camX, camY, w, h)
          val sb = worldToPerspectiveScreen(b.x, b.y, camX, camY, w, h)
          drawLine(Color(0xFF14070B), sa, sb, strokeWidth = 8.5f, cap = StrokeCap.Round)
          drawLine(Color(0xFFFF6D00).copy(alpha = 0.88f), sa, sb, strokeWidth = 3.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)))
        }
      }
    }
  }

  // Foreshortened Perspective Tactical Sector Grid harmonized with ground
  if (showTacticalGrid && gridStyleId != "minimal_clean") {
    val stepWorld = when {
      lowGraphics || ramGraphicsMode == RamGraphicsMode.LOW_RAM_BOOST -> 0.50f
      activeCameraPerspective != CameraPerspective.TOP_DOWN -> 0.50f
      gridStyleId == "hex_vault" -> 0.35f
      else -> 0.25f
    }
    val gridSpan = if (activeCameraPerspective == CameraPerspective.TOP_DOWN) 2.5f else 5.5f
    val gridAlpha = if (overdriveActive && !reduceFlashes) 0.16f else 0.08f
    val gridColor = lerp(envPalette.roadCurb, if (outerFrontier) Color(0xFFE040FB) else effAccent, 0.35f).copy(alpha = gridAlpha)
    val startWX = (floor((focusX - gridSpan) / stepWorld) * stepWorld).coerceIn(0f, ARENA_WORLD_SIZE)
    val endWX = (focusX + gridSpan).coerceIn(0f, ARENA_WORLD_SIZE)
    val gY0 = (focusY - gridSpan).coerceIn(0f, ARENA_WORLD_SIZE)
    val gY1 = (focusY + gridSpan).coerceIn(0f, ARENA_WORLD_SIZE)
    val gX0 = (focusX - gridSpan).coerceIn(0f, ARENA_WORLD_SIZE)
    val gX1 = (focusX + gridSpan).coerceIn(0f, ARENA_WORLD_SIZE)
    var wx = startWX
    while (wx <= endWX) {
      clipSegmentToNearPlane(wx, gY0, wx, gY1, camX, camY)?.let { (wA, wB) ->
        val pTop = worldToPerspectiveScreen(wA.x, wA.y, camX, camY, w, h)
        val pBot = worldToPerspectiveScreen(wB.x, wB.y, camX, camY, w, h)
        drawLine(gridColor, pTop, pBot, strokeWidth = 1f)
      }
      wx += stepWorld
    }
    val startWY = (floor((focusY - gridSpan) / stepWorld) * stepWorld).coerceIn(0f, ARENA_WORLD_SIZE)
    val endWY = (focusY + gridSpan).coerceIn(0f, ARENA_WORLD_SIZE)
    var wy = startWY
    while (wy <= endWY) {
      clipSegmentToNearPlane(gX0, wy, gX1, wy, camX, camY)?.let { (wA, wB) ->
        val pLeft = worldToPerspectiveScreen(wA.x, wA.y, camX, camY, w, h)
        val pRight = worldToPerspectiveScreen(wB.x, wB.y, camX, camY, w, h)
        drawLine(gridColor, pLeft, pRight, strokeWidth = 1f)
      }
      wy += stepWorld
    }
  }

  // Fortified 24x24 Perimeter Border Wall harmonized with world architecture
  val outerWallGlow = (if (highContrast) Color.White else envPalette.wallTrim).copy(alpha = 0.28f + pulse * 0.12f)
  val outerWallCore = if (highContrast) Color(0xFFFFD54F) else envPalette.wallTrim
  fun drawPerimeterWallWithStructures(wx1: Float, wy1: Float, wx2: Float, wy2: Float, isHorizontal: Boolean) {
    val clipped = clipSegmentToNearPlane(wx1, wy1, wx2, wy2, camX, camY) ?: return
    val a = worldToPerspectiveScreen(clipped.first.x, clipped.first.y, camX, camY, w, h)
    val b = worldToPerspectiveScreen(clipped.second.x, clipped.second.y, camX, camY, w, h)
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
        if (!isBehindFirstPersonCamera(bx, by, camX, camY) &&
          kotlin.math.abs(bx - focusX) < 8.5f && kotlin.math.abs(by - focusY) < 8.5f
        ) {
          val p = worldToPerspectiveScreen(bx, by, camX, camY, w, h)
          val pScale = perspectiveScaleForWorld(bx, by, camX, camY, w, h)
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
    if (!isBehindFirstPersonCamera(cwx, cwy, camX, camY)) {
      val corner = worldToPerspectiveScreen(cwx, cwy, camX, camY, w, h)
      if (corner.x in -100f..w + 100f && corner.y in -100f..h + 100f) {
        val cScale = perspectiveScaleForWorld(cwx, cwy, camX, camY, w, h)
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
  }

  // Center World Landmark projected in 2.5D / 3D
  val cCenterVisible = !isBehindFirstPersonCamera(ARENA_CENTER, ARENA_CENTER, camX, camY, margin = -0.35f)
  val cCenter = worldToPerspectiveScreen(ARENA_CENTER, ARENA_CENTER, camX, camY, w, h)
  val cScale = perspectiveScaleForWorld(ARENA_CENTER, ARENA_CENTER, camX, camY, w, h)
  val worldAxis = worldAxisPx(w, h) * currentWorldViewZoom()
  if (cCenterVisible && cCenter.x in -240f..w + 240f && cCenter.y in -240f..h + 240f) {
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
      "brick_verse_nexus" -> {
        val r = minOf(w, h) * 0.23f * cScale
        // 4-Color Interlocking Lego Master-Builder Hub + Raised Gold Studs
        val quadCols = listOf(Color(0xFFFF1744), Color(0xFF2979FF), Color(0xFFFFD54F), Color(0xFF00E676))
        drawOval(Color(0xFFFFD54F).copy(alpha = 0.22f + pulse * 0.12f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.65f), size = Size(r * 2f, r * 1.3f))
        drawOval(Color(0xFFFFD54F), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.65f), size = Size(r * 2f, r * 1.3f), style = Stroke(width = 3.8f * cScale))
        quadCols.forEachIndexed { qIdx, qCol ->
          val sx = if (qIdx % 2 == 0) -1 else 1
          val sy = if (qIdx < 2) -1 else 1
          val studP = Offset(cCenter.x + sx * r * 0.36f, cCenter.y + sy * r * 0.22f)
          drawOval(qCol, topLeft = Offset(studP.x - 16f * cScale, studP.y - 10f * cScale), size = Size(32f * cScale, 20f * cScale))
          drawOval(Color.White.copy(alpha = 0.55f), topLeft = Offset(studP.x - 16f * cScale, studP.y - 10f * cScale), size = Size(32f * cScale, 20f * cScale), style = Stroke(width = 2f * cScale))
        }
        drawCircle(Color(0xFFFFD54F), radius = 11f * cScale, center = cCenter)
      }
      "cod_waw", "cod_bo1", "cod_bo2", "cod_mw" -> {
        val r = minOf(w, h) * 0.24f * cScale
        // CoD Stories Circular Glowing Teleporter Pad + 5-Color Elemental Wave + Pack Beacon
        drawOval(Color(0xFF00E5FF).copy(alpha = 0.22f + pulse * 0.14f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.64f), size = Size(r * 2f, r * 1.28f))
        drawOval(Color(0xFF00E5FF), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.64f), size = Size(r * 2f, r * 1.28f), style = Stroke(width = 4.2f * cScale))
        drawOval(Color(0xFFFFAB40), topLeft = Offset(cCenter.x - r * 0.62f, cCenter.y - r * 0.40f), size = Size(r * 1.24f, r * 0.80f), style = Stroke(width = 3f * cScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f * cScale, 6f * cScale))))
        val rainbow = listOf(Color(0xFFFF1744), Color(0xFFFF9100), Color(0xFFFFD54F), Color(0xFF00E676), Color(0xFF2979FF))
        rainbow.forEachIndexed { idx, col ->
          val offY = (idx - 2) * 4.5f * cScale
          drawLine(col.copy(alpha = 0.85f), Offset(cCenter.x - r * 0.85f, cCenter.y + offY), Offset(cCenter.x + r * 0.85f, cCenter.y + offY), strokeWidth = 2.6f * cScale)
        }
        drawCircle(Color.White, radius = 9f * cScale, center = cCenter)
      }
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
        val r = minOf(w, h) * 0.24f * cScale
        // Arkham Harbor Glide Curved Cobalt Bay + Golden Cliff Trim + Bat-Signal Crest
        drawOval(Color(0xFF0D47A1).copy(alpha = 0.58f), topLeft = Offset(cCenter.x - r * 0.95f, cCenter.y - r * 0.58f), size = Size(r * 1.9f, r * 1.16f))
        drawOval(Color(0xFF00BFA5).copy(alpha = 0.80f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.62f), size = Size(r * 2f, r * 1.24f), style = Stroke(width = 4.2f * cScale))
        drawOval(Color(0xFFFFD54F).copy(alpha = 0.85f), topLeft = Offset(cCenter.x - r * 0.72f, cCenter.y - r * 0.44f), size = Size(r * 1.44f, r * 0.88f), style = Stroke(width = 3.0f * cScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f * cScale, 6f * cScale))))
        drawOval(Color(0xFF080A12), topLeft = Offset(cCenter.x - r * 0.46f, cCenter.y - r * 0.22f), size = Size(r * 0.92f, r * 0.44f))
        drawOval(Color(0xFFFFD54F), topLeft = Offset(cCenter.x - r * 0.46f, cCenter.y - r * 0.22f), size = Size(r * 0.92f, r * 0.44f), style = Stroke(width = 2.2f * cScale))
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
        val r = minOf(w, h) * 0.23f * cScale
        // Gentek Bio-Hazard Core + Radiating Black & Orange Bio-Tendrils + Geodesic Water Hive Ring
        for (tendril in 0 until 6) {
          val a = tendril * (PI.toFloat() / 3f)
          val ex = cCenter.x + cos(a) * r * 1.15f
          val ey = cCenter.y + sin(a) * r * 0.72f
          drawLine(Color(0xFF14070B), cCenter, Offset(ex, ey), strokeWidth = 7f * cScale, cap = StrokeCap.Round)
          drawLine(Color(0xFFFF6D00), cCenter, Offset(ex, ey), strokeWidth = 3.0f * cScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f * cScale, 6f * cScale)))
        }
        drawOval(Color(0xFFFF3D71).copy(alpha = 0.28f + pulse * 0.14f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.62f), size = Size(r * 2f, r * 1.24f), style = Stroke(width = 4.5f * cScale))
        drawOval(Color(0xFF00E5FF).copy(alpha = 0.85f), topLeft = Offset(cCenter.x - r * 0.58f, cCenter.y - r * 0.36f), size = Size(r * 1.16f, r * 0.72f), style = Stroke(width = 3f * cScale))
      }
      "dead_space_ishimura" -> {
        val r = minOf(w, h) * 0.22f * cScale
        drawOval(Color(0xFFFF1744).copy(alpha = 0.28f + pulse * 0.16f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.64f), size = Size(r * 2f, r * 1.28f), style = Stroke(width = 4.5f * cScale))
        drawOval(Color(0xFF00E5FF).copy(alpha = 0.75f), topLeft = Offset(cCenter.x - r * 0.56f, cCenter.y - r * 0.36f), size = Size(r * 1.12f, r * 0.72f), style = Stroke(width = 2.8f * cScale))
        drawCircle(Color(0xFFFF3D71), radius = 11f * cScale, center = cCenter)
      }
      "destiny_guardians" -> {
        val r = minOf(w, h) * 0.23f * cScale
        // Vault of Glass Conflux Diamond & Traveler Light Well
        drawOval(Color(0xFFFFD54F).copy(alpha = 0.26f + pulse * 0.14f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.62f), size = Size(r * 2f, r * 1.24f), style = Stroke(width = 4f * cScale))
        drawOval(Color(0xFF80D8FF).copy(alpha = 0.82f), topLeft = Offset(cCenter.x - r * 0.60f, cCenter.y - r * 0.38f), size = Size(r * 1.20f, r * 0.76f), style = Stroke(width = 3f * cScale))
        drawCircle(Color.White.copy(alpha = 0.85f), radius = 10f * cScale, center = cCenter)
      }
      "just_cause_mobile" -> {
        val r = minOf(w, h) * 0.22f * cScale
        // Medici Rebel Compass Star & Chaos Beacon Ring
        drawOval(Color(0xFFFF3D71).copy(alpha = 0.26f + pulse * 0.14f), topLeft = Offset(cCenter.x - r, cCenter.y - r * 0.62f), size = Size(r * 2f, r * 1.24f), style = Stroke(width = 4.2f * cScale))
        drawOval(Color(0xFF00E5FF).copy(alpha = 0.75f), topLeft = Offset(cCenter.x - r * 0.54f, cCenter.y - r * 0.34f), size = Size(r * 1.08f, r * 0.68f), style = Stroke(width = 2.6f * cScale))
        drawCircle(Color(0xFFFFD54F), radius = 9f * cScale, center = cCenter)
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

private fun DrawScope.drawTerrainIndentationsAndSubterraneanFeatures(
  sim: ArenaSimState,
  camX: Float,
  camY: Float,
  w: Float,
  h: Float,
  horizonY: Float,
  envPal: EnvironmentPalette,
  resScale: Float,
  glowOn: Boolean,
  pulse: Float,
  lowGraphics: Boolean,
  highContrast: Boolean,
) {
  val craterCenterX = 12.0f
  val craterCenterY = 12.0f
  if (!sim.isUnderground) {
    // 1. Central Courtyard Sunken Perimeter Terrace Ring (center 12, 12; radius 3.5 to 6.5; elevation -0.45m; center plaza 0..3.5 stays open at z=0)
    val craterDistCam = sqrt((craterCenterX - (camX + 0.5f)) * (craterCenterX - (camX + 0.5f)) + (craterCenterY - (camY + 0.5f)) * (craterCenterY - (camY + 0.5f)))
    if (craterDistCam < 16.0f) {
      val numSteps = if (lowGraphics) 12 else 24
      val outerPts = ArrayList<Offset>(numSteps)
      val innerPts = ArrayList<Offset>(numSteps)
      for (si in 0 until numSteps) {
        val ang = (si.toFloat() / numSteps) * (2f * PI.toFloat())
        val cosA = cos(ang)
        val sinA = sin(ang)
        outerPts.add(Offset(craterCenterX + cosA * 6.5f, craterCenterY + sinA * 6.5f))
        innerPts.add(Offset(craterCenterX + cosA * 3.5f, craterCenterY + sinA * 3.5f))
      }

      // Translucent terraced promenade ring (strictly in 3.5f..6.5f, leaving central spawn plaza 0..3.5f clear!)
      val outerCol = if (highContrast) Color(0xFF0A1220).copy(alpha = 0.65f) else lerp(envPal.groundBase, envPal.roadSurface, 0.35f).copy(alpha = 0.42f)
      val slopeCol = if (highContrast) Color(0xFF101C30).copy(alpha = 0.68f) else lerp(envPal.groundTileAlt, envPal.roadSurface, 0.45f).copy(alpha = 0.54f)

      for (si in 0 until numSteps) {
        val nxt = (si + 1) % numSteps
        val quadWorld = listOf(outerPts[si], outerPts[nxt], innerPts[nxt], innerPts[si])
        val clipped = clipWorldQuadToNearPlane(quadWorld, camX, camY)
        if (clipped.size >= 3) {
          val scrPts = clipped.map { pt ->
            val rad = sqrt((pt.x - craterCenterX) * (pt.x - craterCenterX) + (pt.y - craterCenterY) * (pt.y - craterCenterY))
            val frac = ((6.5f - rad) / 3.0f).coerceIn(0f, 1f)
            world3dToScreen(pt.x, pt.y, -0.45f * frac, camX, camY, w, h)
          }
          val poly = Path().apply {
            moveTo(scrPts[0].x, scrPts[0].y)
            for (k in 1 until scrPts.size) lineTo(scrPts[k].x, scrPts[k].y)
            close()
          }
          val checker = si % 2 == 0
          drawPath(poly, color = if (checker) slopeCol else outerCol)
          if (!lowGraphics) {
            drawPath(poly, color = envPal.roadCurb.copy(alpha = 0.24f), style = Stroke(width = 1.0f * resScale))
          }
        }
        clipSegmentToNearPlane(innerPts[si].x, innerPts[si].y, innerPts[nxt].x, innerPts[nxt].y, camX, camY)?.let { (cA, cB) ->
          drawLine(
            Color(0xFFFFB300).copy(alpha = 0.48f),
            world3dToScreen(cA.x, cA.y, -0.42f, camX, camY, w, h),
            world3dToScreen(cB.x, cB.y, -0.42f, camX, camY, w, h),
            strokeWidth = 2.0f * resScale,
          )
        }
      }
    }

    // 2. North Sunken Trench (x in 9.0f..15.0f, y in 2.0f..4.0f, elevation -0.6m)
    val nTrenchDist = sqrt((12.0f - (camX + 0.5f)) * (12.0f - (camX + 0.5f)) + (3.0f - (camY + 0.5f)) * (3.0f - (camY + 0.5f)))
    if (nTrenchDist < 16.0f) {
      val trenchPts = listOf(Offset(9.0f, 2.0f), Offset(15.0f, 2.0f), Offset(15.0f, 4.0f), Offset(9.0f, 4.0f))
      val tClip = clipWorldQuadToNearPlane(trenchPts, camX, camY)
      if (tClip.size >= 3) {
        val tScr = tClip.map { world3dToScreen(it.x, it.y, -0.6f, camX, camY, w, h) }
        val tPoly = Path().apply {
          moveTo(tScr[0].x, tScr[0].y)
          for (k in 1 until tScr.size) lineTo(tScr[k].x, tScr[k].y)
          close()
        }
        val trenchFloorCol = if (highContrast) Color(0xFF03070E) else Color(0xFF111722)
        drawPath(tPoly, color = trenchFloorCol)
        drawPath(tPoly, color = Color(0xFF455A64), style = Stroke(width = 2.2f * resScale))

        clipSegmentToNearPlane(9.0f, 2.0f, 15.0f, 2.0f, camX, camY)?.let { (cA, cB) ->
          val gA = world3dToScreen(cA.x, cA.y, 0f, camX, camY, w, h)
          val gB = world3dToScreen(cB.x, cB.y, 0f, camX, camY, w, h)
          val bA = world3dToScreen(cA.x, cA.y, -0.6f, camX, camY, w, h)
          val bB = world3dToScreen(cB.x, cB.y, -0.6f, camX, camY, w, h)
          val wallPoly = Path().apply { moveTo(gA.x, gA.y); lineTo(gB.x, gB.y); lineTo(bB.x, bB.y); lineTo(bA.x, bA.y); close() }
          drawPath(wallPoly, color = Color(0xFF1E2836).copy(alpha = 0.94f))
          drawPath(wallPoly, color = Color(0xFF5D4037), style = Stroke(width = 2.0f * resScale))
        }
        clipSegmentToNearPlane(9.0f, 4.0f, 15.0f, 4.0f, camX, camY)?.let { (cA, cB) ->
          val gA = world3dToScreen(cA.x, cA.y, 0f, camX, camY, w, h)
          val gB = world3dToScreen(cB.x, cB.y, 0f, camX, camY, w, h)
          val bA = world3dToScreen(cA.x, cA.y, -0.6f, camX, camY, w, h)
          val bB = world3dToScreen(cB.x, cB.y, -0.6f, camX, camY, w, h)
          val wallPoly = Path().apply { moveTo(gA.x, gA.y); lineTo(gB.x, gB.y); lineTo(bB.x, bB.y); lineTo(bA.x, bA.y); close() }
          drawPath(wallPoly, color = Color(0xFF161E2A).copy(alpha = 0.94f))
          drawPath(wallPoly, color = Color(0xFF5D4037), style = Stroke(width = 2.0f * resScale))
        }

        for (px in 9..14) {
          val wx = px.toFloat() + 0.5f
          if (!isBehindFirstPersonCamera(wx, 3.0f, camX, camY)) {
            val pL = world3dToScreen(wx - 0.35f, 3.0f, -0.58f, camX, camY, w, h)
            val pR = world3dToScreen(wx + 0.35f, 3.0f, -0.58f, camX, camY, w, h)
            val wScale = perspectiveScaleForWorld(wx, 3.0f, camX, camY, w, h)
            drawLine(Color(0xFF8D6E63), pL, pR, strokeWidth = 4.2f * wScale, cap = StrokeCap.Square)
            drawLine(Color(0xFF5D4037), pL, pR, strokeWidth = 1.6f * wScale, cap = StrokeCap.Square)
          }
        }
      }
    }

    // 3. West Sunken Trench (x in 2.0f..4.0f, y in 9.0f..15.0f, elevation -0.5m)
    val wTrenchDist = sqrt((3.0f - (camX + 0.5f)) * (3.0f - (camX + 0.5f)) + (12.0f - (camY + 0.5f)) * (12.0f - (camY + 0.5f)))
    if (wTrenchDist < 16.0f) {
      val trenchPts = listOf(Offset(2.0f, 9.0f), Offset(4.0f, 9.0f), Offset(4.0f, 15.0f), Offset(2.0f, 15.0f))
      val tClip = clipWorldQuadToNearPlane(trenchPts, camX, camY)
      if (tClip.size >= 3) {
        val tScr = tClip.map { world3dToScreen(it.x, it.y, -0.5f, camX, camY, w, h) }
        val tPoly = Path().apply {
          moveTo(tScr[0].x, tScr[0].y)
          for (k in 1 until tScr.size) lineTo(tScr[k].x, tScr[k].y)
          close()
        }
        val trenchFloorCol = if (highContrast) Color(0xFF03070E) else Color(0xFF121824)
        drawPath(tPoly, color = trenchFloorCol)
        drawPath(tPoly, color = Color(0xFF455A64), style = Stroke(width = 2.2f * resScale))

        clipSegmentToNearPlane(2.0f, 9.0f, 2.0f, 15.0f, camX, camY)?.let { (cA, cB) ->
          val gA = world3dToScreen(cA.x, cA.y, 0f, camX, camY, w, h)
          val gB = world3dToScreen(cB.x, cB.y, 0f, camX, camY, w, h)
          val bA = world3dToScreen(cA.x, cA.y, -0.5f, camX, camY, w, h)
          val bB = world3dToScreen(cB.x, cB.y, -0.5f, camX, camY, w, h)
          val wallPoly = Path().apply { moveTo(gA.x, gA.y); lineTo(gB.x, gB.y); lineTo(bB.x, bB.y); lineTo(bA.x, bA.y); close() }
          drawPath(wallPoly, color = Color(0xFF1E2836).copy(alpha = 0.94f))
          drawPath(wallPoly, color = Color(0xFF5D4037), style = Stroke(width = 2.0f * resScale))
        }
        clipSegmentToNearPlane(4.0f, 9.0f, 4.0f, 15.0f, camX, camY)?.let { (cA, cB) ->
          val gA = world3dToScreen(cA.x, cA.y, 0f, camX, camY, w, h)
          val gB = world3dToScreen(cB.x, cB.y, 0f, camX, camY, w, h)
          val bA = world3dToScreen(cA.x, cA.y, -0.5f, camX, camY, w, h)
          val bB = world3dToScreen(cB.x, cB.y, -0.5f, camX, camY, w, h)
          val wallPoly = Path().apply { moveTo(gA.x, gA.y); lineTo(gB.x, gB.y); lineTo(bB.x, bB.y); lineTo(bA.x, bA.y); close() }
          drawPath(wallPoly, color = Color(0xFF161E2A).copy(alpha = 0.94f))
          drawPath(wallPoly, color = Color(0xFF5D4037), style = Stroke(width = 2.0f * resScale))
        }

        for (py in 9..14) {
          val wy = py.toFloat() + 0.5f
          if (!isBehindFirstPersonCamera(3.0f, wy, camX, camY)) {
            val pT = world3dToScreen(3.0f, wy - 0.35f, -0.48f, camX, camY, w, h)
            val pB = world3dToScreen(3.0f, wy + 0.35f, -0.48f, camX, camY, w, h)
            val wScale = perspectiveScaleForWorld(3.0f, wy, camX, camY, w, h)
            drawLine(Color(0xFF8D6E63), pT, pB, strokeWidth = 4.2f * wScale, cap = StrokeCap.Square)
            drawLine(Color(0xFF5D4037), pT, pB, strokeWidth = 1.6f * wScale, cap = StrokeCap.Square)
          }
        }
      }
    }

    // 4. Multi-Sector Surface Underground Entrances (Armored Bunker Hatches + Descending Concrete/Steel Stairwells)
    for (ui in 0 until sim.undergroundPortals.size) {
      val ug = sim.undergroundPortals.getOrNull(ui) ?: continue
      val camDist = sqrt((ug.x - (camX + 0.5f)) * (ug.x - (camX + 0.5f)) + (ug.y - (camY + 0.5f)) * (ug.y - (camY + 0.5f)))
      if (camDist > 15.0f) continue
      if (isBehindFirstPersonCamera(ug.x, ug.y, camX, camY, margin = 0.05f)) continue

      val sZ = ug.surfaceZ
      val uScale = perspectiveScaleForWorld(ug.x, ug.y, camX, camY, w, h)
      val sCenter = world3dToScreen(ug.x, ug.y, sZ, camX, camY, w, h)

      if (ug.id == "ug_crater_hub") {
        val hatchR = 18f * uScale
        drawOval(Color(0xFF0F172A), topLeft = Offset(sCenter.x - hatchR, sCenter.y - hatchR * PERSP_Y_FORESHORTEN), size = Size(hatchR * 2f, hatchR * 2f * PERSP_Y_FORESHORTEN))
        drawOval(ug.accentColor, topLeft = Offset(sCenter.x - hatchR, sCenter.y - hatchR * PERSP_Y_FORESHORTEN), size = Size(hatchR * 2f, hatchR * 2f * PERSP_Y_FORESHORTEN), style = Stroke(width = 3.2f * uScale))
        val shaftR = hatchR * 0.56f
        drawOval(Color.Black, topLeft = Offset(sCenter.x - shaftR, sCenter.y - shaftR * PERSP_Y_FORESHORTEN), size = Size(shaftR * 2f, shaftR * 2f * PERSP_Y_FORESHORTEN))
        for (rungIdx in -2..2) {
          val ry = sCenter.y + rungIdx * 3.0f * uScale
          drawLine(Color.White.copy(alpha = 0.90f), Offset(sCenter.x - 5f * uScale, ry), Offset(sCenter.x + 5f * uScale, ry), strokeWidth = 1.8f * uScale, cap = StrokeCap.Round)
        }
      } else {
        val halfW = 0.24f
        val halfD = 0.30f
        val pitQuad = listOf(
          Offset(ug.x - halfW, ug.y - halfD),
          Offset(ug.x + halfW, ug.y - halfD),
          Offset(ug.x + halfW, ug.y + halfD),
          Offset(ug.x - halfW, ug.y + halfD),
        )
        val pitClip = clipWorldQuadToNearPlane(pitQuad, camX, camY)
        if (pitClip.size >= 3) {
          val pitScr = pitClip.map { world3dToScreen(it.x, it.y, sZ, camX, camY, w, h) }
          val pitPoly = Path().apply {
            moveTo(pitScr[0].x, pitScr[0].y)
            for (k in 1 until pitScr.size) lineTo(pitScr[k].x, pitScr[k].y)
            close()
          }
          drawPath(pitPoly, color = Color(0xFF06090F))
          drawPath(pitPoly, color = ug.accentColor, style = Stroke(width = 2.6f * uScale))
        }
        for (stepIdx in 0..3) {
          val stepZ = sZ - (stepIdx + 1) * 0.08f
          val stepY = ug.y - halfD * 0.6f + stepIdx * (halfD * 0.42f)
          clipSegmentToNearPlane(ug.x - halfW * 0.82f, stepY, ug.x + halfW * 0.82f, stepY, camX, camY)?.let { (cA, cB) ->
            val stL = world3dToScreen(cA.x, cA.y, stepZ, camX, camY, w, h)
            val stR = world3dToScreen(cB.x, cB.y, stepZ, camX, camY, w, h)
            drawLine(Color(0xFF64748B), stL, stR, strokeWidth = 3.4f * uScale, cap = StrokeCap.Square)
            drawLine(ug.accentColor.copy(alpha = 0.72f), stL, stR, strokeWidth = 1.2f * uScale)
          }
        }
        for (side in floatArrayOf(-halfW, halfW)) {
          if (!isBehindFirstPersonCamera(ug.x + side, ug.y + halfD, camX, camY, margin = 0.02f)) {
            val pBot = world3dToScreen(ug.x + side, ug.y + halfD, sZ, camX, camY, w, h)
            val pTop = world3dToScreen(ug.x + side, ug.y + halfD, sZ + 0.14f, camX, camY, w, h)
            drawLine(Color(0xFF1E293B), pBot, pTop, strokeWidth = 4.2f * uScale)
            drawLine(ug.accentColor, pBot, pTop, strokeWidth = 2.0f * uScale)
          }
        }
        clipSegmentToNearPlane(ug.x - halfW, ug.y + halfD, ug.x + halfW, ug.y + halfD, camX, camY)?.let { (cA, cB) ->
          val archL = world3dToScreen(cA.x, cA.y, sZ + 0.14f, camX, camY, w, h)
          val archR = world3dToScreen(cB.x, cB.y, sZ + 0.14f, camX, camY, w, h)
          drawLine(ug.accentColor, archL, archR, strokeWidth = 2.6f * uScale)
        }
      }

      val distSq = (sim.playerX - ug.x) * (sim.playerX - ug.x) + (sim.playerY - ug.y) * (sim.playerY - ug.y)
      val ringR = (if (distSq <= (ug.triggerRadius + 0.6f) * (ug.triggerRadius + 0.6f)) 22f else 15f) * uScale + pulse * 3f * uScale
      drawOval(ug.accentColor.copy(alpha = if (distSq <= 1.0f) 0.28f + pulse * 0.15f else 0.12f), topLeft = Offset(sCenter.x - ringR, sCenter.y - ringR * PERSP_Y_FORESHORTEN), size = Size(ringR * 2f, ringR * 2f * PERSP_Y_FORESHORTEN))
      drawOval(ug.accentColor.copy(alpha = 0.85f), topLeft = Offset(sCenter.x - ringR, sCenter.y - ringR * PERSP_Y_FORESHORTEN), size = Size(ringR * 2f, ringR * 2f * PERSP_Y_FORESHORTEN), style = Stroke(width = 2.0f * uScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 5f))))
      val chY = sCenter.y - (16f - pulse * 3f) * uScale
      val downChv = Path().apply {
        moveTo(sCenter.x - 6f * uScale, chY - 5f * uScale)
        lineTo(sCenter.x, chY)
        lineTo(sCenter.x + 6f * uScale, chY - 5f * uScale)
      }
      drawPath(downChv, color = ug.accentColor, style = Stroke(width = 2.4f * uScale, cap = StrokeCap.Round))
    }
  }

  // 5. Subterranean Bunker, Tunnel Corridors, Industrial Worklights & Underground Exits
  if (sim.isUnderground) {
    // 5a. Well-lit Subterranean Connecting Corridors & 5 Underground Wing Chambers
    val tunnelQuads = listOf(
      listOf(Offset(10.6f, 2.0f), Offset(13.4f, 2.0f), Offset(13.4f, 22.0f), Offset(10.6f, 22.0f)),
      listOf(Offset(2.0f, 10.6f), Offset(22.0f, 10.6f), Offset(22.0f, 13.4f), Offset(2.0f, 13.4f)),
      // Central Command Chamber & North/South/West/East Subterranean Hubs
      listOf(Offset(9.4f, 9.4f), Offset(14.6f, 9.4f), Offset(14.6f, 14.6f), Offset(9.4f, 14.6f)),
    )
    for (tq in tunnelQuads) {
      val tClip = clipWorldQuadToNearPlane(tq, camX, camY)
      if (tClip.size >= 3) {
        val tScr = tClip.map { world3dToScreen(it.x, it.y, -0.65f, camX, camY, w, h) }
        val tPoly = Path().apply {
          moveTo(tScr[0].x, tScr[0].y)
          for (k in 1 until tScr.size) lineTo(tScr[k].x, tScr[k].y)
          close()
        }
        drawPath(tPoly, color = Color(0xFF1B3A52).copy(alpha = 0.96f))
        drawPath(tPoly, color = Color(0xFF4DD0E1).copy(alpha = 0.85f), style = Stroke(width = 3.0f * resScale))
      }
    }
    // Corridor Emerald & Amber Guide Rails leading directly to all 5 Underground Exits
    clipSegmentToNearPlane(12.0f, 2.2f, 12.0f, 21.8f, camX, camY)?.let { (cA, cB) ->
      drawLine(Color(0xFF00E676).copy(alpha = 0.72f), world3dToScreen(cA.x, cA.y, -0.64f, camX, camY, w, h), world3dToScreen(cB.x, cB.y, -0.64f, camX, camY, w, h), strokeWidth = 3.0f * resScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f)))
    }
    clipSegmentToNearPlane(2.2f, 12.0f, 21.8f, 12.0f, camX, camY)?.let { (cA, cB) ->
      drawLine(Color(0xFF00E676).copy(alpha = 0.72f), world3dToScreen(cA.x, cA.y, -0.64f, camX, camY, w, h), world3dToScreen(cB.x, cB.y, -0.64f, camX, camY, w, h), strokeWidth = 3.0f * resScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f)))
    }

    // 5b. Distinct Subterranean Diamond-Plate Tech Grid & Illuminated Chamber around player
    val pX = sim.playerX
    val pY = sim.playerY
    val vRadius = 8.5f
    val gxStart = floor(pX - vRadius).toInt().coerceAtLeast(1)
    val gxEnd = ceil(pX + vRadius).toInt().coerceAtMost(ARENA_WORLD_SIZE.toInt() - 1)
    val gyStart = floor(pY - vRadius).toInt().coerceAtLeast(1)
    val gyEnd = ceil(pY + vRadius).toInt().coerceAtMost(ARENA_WORLD_SIZE.toInt() - 1)
    for (gx in gxStart..gxEnd) {
      val wx = gx.toFloat()
      clipSegmentToNearPlane(wx, gyStart.toFloat(), wx, gyEnd.toFloat(), camX, camY)?.let { (cA, cB) ->
        val pA = world3dToScreen(cA.x, cA.y, -0.64f, camX, camY, w, h)
        val pB = world3dToScreen(cB.x, cB.y, -0.64f, camX, camY, w, h)
        val isMajor = (gx % 2 == 0)
        val gCol = if (isMajor) Color(0xFFFFCA28).copy(alpha = 0.70f) else Color(0xFF26C6DA).copy(alpha = 0.45f)
        drawLine(gCol, pA, pB, strokeWidth = (if (isMajor) 2.2f else 1.3f) * resScale)
      }
    }
    for (gy in gyStart..gyEnd) {
      val wy = gy.toFloat()
      clipSegmentToNearPlane(gxStart.toFloat(), wy, gxEnd.toFloat(), wy, camX, camY)?.let { (cA, cB) ->
        val pA = world3dToScreen(cA.x, cA.y, -0.64f, camX, camY, w, h)
        val pB = world3dToScreen(cB.x, cB.y, -0.64f, camX, camY, w, h)
        val isMajor = (gy % 2 == 0)
        val gCol = if (isMajor) Color(0xFFFFCA28).copy(alpha = 0.70f) else Color(0xFF26C6DA).copy(alpha = 0.45f)
        drawLine(gCol, pA, pB, strokeWidth = (if (isMajor) 2.2f else 1.3f) * resScale)
      }
    }

    // 16 Bright Industrial Flood / Cage Lights illuminating EVERY Subterranean Sector & Tunnel
    val cageLightCoords = listOf(
      Offset(10.5f, 10.5f), Offset(13.5f, 10.5f), Offset(10.5f, 13.5f), Offset(13.5f, 13.5f),
      Offset(12.0f, 8.0f), Offset(12.0f, 16.0f), Offset(8.0f, 12.0f), Offset(16.0f, 12.0f),
      Offset(12.0f, 4.5f), Offset(12.0f, 19.5f), Offset(4.5f, 12.0f), Offset(19.5f, 12.0f),
      Offset(6.0f, 6.0f), Offset(18.0f, 6.0f), Offset(6.0f, 18.0f), Offset(18.0f, 18.0f),
    )
    for (cl in cageLightCoords) {
      val clDist = sqrt((cl.x - focusXUg(camX)) * (cl.x - focusXUg(camX)) + (cl.y - focusYUg(camY)) * (cl.y - focusYUg(camY)))
      if (clDist > 12.0f) continue
      if (!isBehindFirstPersonCamera(cl.x, cl.y, camX, camY)) {
        val clScale = perspectiveScaleForWorld(cl.x, cl.y, camX, camY, w, h)
        val clFloor = world3dToScreen(cl.x, cl.y, -0.65f, camX, camY, w, h)
        val clTop = world3dToScreen(cl.x, cl.y, -0.24f, camX, camY, w, h)
        // Wide warm sodium + cyan illumination pool on floor
        val pRad = 42f * clScale
        drawOval(
          Color(0xFFFFE082).copy(alpha = 0.34f + pulse * 0.14f),
          topLeft = Offset(clFloor.x - pRad, clFloor.y - pRad * PERSP_Y_FORESHORTEN),
          size = Size(pRad * 2f, pRad * 2f * PERSP_Y_FORESHORTEN),
        )
        drawOval(
          Color(0xFF4DD0E1).copy(alpha = 0.22f + pulse * 0.10f),
          topLeft = Offset(clFloor.x - pRad * 0.62f, clFloor.y - pRad * 0.62f * PERSP_Y_FORESHORTEN),
          size = Size(pRad * 1.24f, pRad * 1.24f * PERSP_Y_FORESHORTEN),
        )
        drawLine(Color(0xFF26384B), clFloor, clTop, strokeWidth = 5.5f * clScale, cap = StrokeCap.Square)
        drawLine(Color(0xFFFFD54F), clFloor, clTop, strokeWidth = 2.4f * clScale)
        drawCircle(Color(0xFF102030), radius = 9.0f * clScale, center = clTop)
        drawCircle(Color(0xFFFFE082), radius = 7.2f * clScale, center = clTop)
        drawCircle(Color.White, radius = 3.8f * clScale, center = clTop)
        drawCircle(Color(0xFF26C6DA), radius = 9.0f * clScale, center = clTop, style = Stroke(width = 1.6f * clScale))
      }
    }

    // Overhead Structural Steel Arch Bulkheads
    for (archOffset in listOf(-4.0f, 0f, 4.0f)) {
      val archY = (pY + archOffset).coerceIn(1.5f, ARENA_WORLD_SIZE - 1.5f)
      clipSegmentToNearPlane((pX - 5.0f).coerceAtLeast(1f), archY, (pX + 5.0f).coerceAtMost(ARENA_WORLD_SIZE - 1f), archY, camX, camY)?.let { (cA, cB) ->
        val aBase = world3dToScreen(cA.x, cA.y, -0.65f, camX, camY, w, h)
        val aTop = world3dToScreen(cA.x, cA.y, -0.18f, camX, camY, w, h)
        val bBase = world3dToScreen(cB.x, cB.y, -0.65f, camX, camY, w, h)
        val bTop = world3dToScreen(cB.x, cB.y, -0.18f, camX, camY, w, h)
        drawLine(Color(0xFF25415C), aBase, aTop, strokeWidth = 6.0f * resScale, cap = StrokeCap.Square)
        drawLine(Color(0xFF25415C), bBase, bTop, strokeWidth = 6.0f * resScale, cap = StrokeCap.Square)
        drawLine(Color(0xFF3E6588), aTop, bTop, strokeWidth = 4.6f * resScale)
        drawLine(Color(0xFFFFD54F).copy(alpha = 0.85f), aTop, bTop, strokeWidth = 2.0f * resScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
      }
    }

    // Mainframe Server Banks, Holographic War Table & North/South Geothermal Reactor Cores
    for (side in listOf(-2.2f, 2.2f)) {
      val sWx = craterCenterX + side
      val sWy = craterCenterY - 2.0f
      if (!isBehindFirstPersonCamera(sWx, sWy, camX, camY)) {
        val sScale = perspectiveScaleForWorld(sWx, sWy, camX, camY, w, h)
        val sBase = world3dToScreen(sWx, sWy, -0.65f, camX, camY, w, h)
        val sTop = world3dToScreen(sWx, sWy, -0.34f, camX, camY, w, h)
        drawRect(Color(0xFF102030), topLeft = Offset(sBase.x - 15f * sScale, sTop.y), size = Size(30f * sScale, (sBase.y - sTop.y).coerceAtLeast(12f)))
        drawRect(Color(0xFF26C6DA), topLeft = Offset(sBase.x - 15f * sScale, sTop.y), size = Size(30f * sScale, (sBase.y - sTop.y).coerceAtLeast(12f)), style = Stroke(width = 2.0f * sScale))
        for (ledRow in 0..2) {
          val ledY = sTop.y + (ledRow + 1) * 5f * sScale
          drawCircle(if ((ledRow + (sim.simTimeTicks / 15.0).toInt()) % 2 == 0) Color(0xFF00E676) else Color(0xFFFF3D71), radius = 2.4f * sScale, center = Offset(sBase.x - 7f * sScale, ledY))
          drawCircle(Color(0xFF00E5FF), radius = 2.4f * sScale, center = Offset(sBase.x, ledY))
          drawCircle(Color(0xFFFFD54F), radius = 2.4f * sScale, center = Offset(sBase.x + 7f * sScale, ledY))
        }
      }
    }
    for (geoY in floatArrayOf(6.0f, 18.0f)) {
      if (!isBehindFirstPersonCamera(12.0f, geoY, camX, camY)) {
        val gScale = perspectiveScaleForWorld(12.0f, geoY, camX, camY, w, h)
        val gBase = world3dToScreen(12.0f, geoY, -0.65f, camX, camY, w, h)
        val gCore = world3dToScreen(12.0f, geoY, -0.35f, camX, camY, w, h)
        val gRad = (22f + pulse * 4f) * gScale
        drawOval(Color(0xFFFF9100).copy(alpha = 0.28f + pulse * 0.14f), topLeft = Offset(gBase.x - gRad, gBase.y - gRad * PERSP_Y_FORESHORTEN), size = Size(gRad * 2f, gRad * 2f * PERSP_Y_FORESHORTEN))
        drawOval(Color(0xFFFFAB40), topLeft = Offset(gBase.x - gRad, gBase.y - gRad * PERSP_Y_FORESHORTEN), size = Size(gRad * 2f, gRad * 2f * PERSP_Y_FORESHORTEN), style = Stroke(width = 2.6f * gScale))
        drawLine(Color(0xFFFF9100), gBase, gCore, strokeWidth = 6f * gScale, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFFD54F), radius = 8.5f * gScale, center = gCore)
        drawCircle(Color.White, radius = 4f * gScale, center = gCore)
      }
    }

    val tableWx = craterCenterX
    val tableWy = craterCenterY + 1.8f
    if (!isBehindFirstPersonCamera(tableWx, tableWy, camX, camY)) {
      val tScale = perspectiveScaleForWorld(tableWx, tableWy, camX, camY, w, h)
      val tBase = world3dToScreen(tableWx, tableWy, -0.65f, camX, camY, w, h)
      val tTop = world3dToScreen(tableWx, tableWy, -0.45f, camX, camY, w, h)
      drawCircle(Color(0xFF23405A), radius = 17f * tScale, center = tBase)
      drawCircle(Color(0xFF26C6DA).copy(alpha = 0.90f), radius = 17f * tScale, center = tTop, style = Stroke(width = 2.8f * tScale))
      drawCircle(Color(0xFF4DD0E1).copy(alpha = 0.28f + pulse * 0.16f), radius = 24f * tScale, center = tTop)
      val holoRad = (sim.simTimeTicks * 0.05).toFloat()
      drawLine(Color(0xFF80DEEA), Offset(tTop.x - cos(holoRad) * 13f * tScale, tTop.y - sin(holoRad) * 9f * tScale), Offset(tTop.x + cos(holoRad) * 13f * tScale, tTop.y + sin(holoRad) * 9f * tScale), strokeWidth = 2.2f * tScale)
    }

    // 5c. Render ALL 5 Underground Exit Stairwells & Surface Climb Shafts when underground
    for (ui in 0 until sim.undergroundPortals.size) {
      val ug = sim.undergroundPortals.getOrNull(ui) ?: continue
      val camDist = sqrt((ug.x - (camX + 0.5f)) * (ug.x - (camX + 0.5f)) + (ug.y - (camY + 0.5f)) * (ug.y - (camY + 0.5f)))
      if (camDist > 16.0f) continue
      if (isBehindFirstPersonCamera(ug.x, ug.y, camX, camY, margin = 0.05f)) continue

      val eScale = perspectiveScaleForWorld(ug.x, ug.y, camX, camY, w, h)
      val eBot = world3dToScreen(ug.x, ug.y, -0.65f, camX, camY, w, h)
      val eTop = world3dToScreen(ug.x, ug.y, ug.surfaceZ, camX, camY, w, h)

      drawLine(Color(0xFF00E676).copy(alpha = 0.28f + pulse * 0.12f), eBot, eTop, strokeWidth = 18f * eScale, cap = StrokeCap.Round)
      drawLine(Color(0xFF1E293B), eBot, eTop, strokeWidth = 8.0f * eScale)
      drawLine(Color(0xFF00E676), eBot, eTop, strokeWidth = 3.2f * eScale)
      for (rung in 1..5) {
        val rZ = -0.65f + (ug.surfaceZ + 0.65f) * (rung / 6.0f)
        val rL = world3dToScreen(ug.x - 0.08f, ug.y, rZ, camX, camY, w, h)
        val rR = world3dToScreen(ug.x + 0.08f, ug.y, rZ, camX, camY, w, h)
        drawLine(Color.White, rL, rR, strokeWidth = 2.2f * eScale, cap = StrokeCap.Round)
      }

      val ringR = (20f + pulse * 4f) * eScale
      drawOval(Color(0xFF00E676).copy(alpha = 0.36f + pulse * 0.20f), topLeft = Offset(eBot.x - ringR, eBot.y - ringR * PERSP_Y_FORESHORTEN), size = Size(ringR * 2f, ringR * 2f * PERSP_Y_FORESHORTEN))
      drawOval(Color(0xFF00E676), topLeft = Offset(eBot.x - ringR, eBot.y - ringR * PERSP_Y_FORESHORTEN), size = Size(ringR * 2f, ringR * 2f * PERSP_Y_FORESHORTEN), style = Stroke(width = 2.8f * eScale))

      val chY = eBot.y - (18f + pulse * 3f) * eScale
      val upChv = Path().apply {
        moveTo(eBot.x - 7f * eScale, chY + 6f * eScale)
        lineTo(eBot.x, chY)
        lineTo(eBot.x + 7f * eScale, chY + 6f * eScale)
      }
      drawPath(upChv, color = Color(0xFF00E676), style = Stroke(width = 2.8f * eScale, cap = StrokeCap.Round))
    }
  }
}

private fun focusXUg(camX: Float): Float = camX + 0.5f
private fun focusYUg(camY: Float): Float = camY + 0.5f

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

  // 0. Render 3D Terrain Indentations (Crater/Sunken Plaza, Trenches) & Subterranean Bunker
  drawTerrainIndentationsAndSubterraneanFeatures(
    sim = sim,
    camX = camX,
    camY = camY,
    w = w,
    h = h,
    horizonY = horizonY,
    envPal = envPal,
    resScale = canvasDensityScale(w, h),
    glowOn = glowOn,
    pulse = pulse,
    lowGraphics = lowGraphics,
    highContrast = highContrast,
  )

  // Surface Biomes, Landmark Pyramids, Trees & Border Walls (only rendered on surface!)
  if (sim.isUnderground) return

  // 1. Render distinct 8x8 Section Biomes harmonized softly into the environment ground
  val focusX = camX + 0.5f
  val focusY = camY + 0.5f
  for (i in 0 until sim.mapSections.size) {
    val sec = sim.mapSections.getOrNull(i) ?: continue
    // Skip sections completely far outside camera view
    if (kotlin.math.abs(sec.centerX - focusX) > 12.5f || kotlin.math.abs(sec.centerY - focusY) > 12.5f) continue

    val rawQuad = listOf(
      Offset(sec.minX, sec.minY),
      Offset(sec.maxX, sec.minY),
      Offset(sec.maxX, sec.maxY),
      Offset(sec.minX, sec.maxY),
    )
    val clippedWorld = clipWorldQuadToNearPlane(rawQuad, camX, camY)
    if (clippedWorld.size >= 3) {
      val sPts = clippedWorld.map { worldToPerspectiveScreen(it.x, it.y, camX, camY, w, h) }
      val quad = Path().apply {
        moveTo(sPts[0].x, sPts[0].y)
        for (pIdx in 1 until sPts.size) lineTo(sPts[pIdx].x, sPts[pIdx].y)
        close()
      }
      val harmonizedTint = lerp(envPal.groundBase, Color(sec.groundTintHex), 0.35f)
      val groundTint = if (highContrast) Color(0xFF060812) else harmonizedTint.copy(alpha = 0.24f)
      drawPath(quad, color = groundTint)
    }

    if (isBehindFirstPersonCamera(sec.centerX, sec.centerY, camX, camY, margin = 0.08f)) continue
    val pCenter = worldToPerspectiveScreen(sec.centerX, sec.centerY, camX, camY, w, h)
    val secAccent = lerp(envPal.wallTrim, Color(sec.accentHex), 0.55f)
    if (!lowGraphics && pCenter.x in -220f..w + 220f && pCenter.y in horizonY - 120f..h + 220f) {
      val sScale = perspectiveScaleForWorld(sec.centerX, sec.centerY, camX, camY, w, h)
      val r = minOf(w, h) * 0.19f * perspectiveScaleForWorld(sec.centerX, sec.centerY, camX, camY)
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
    if (isBehindFirstPersonCamera(wz.x, wz.y, camX, camY, margin = -wz.ry)) continue
    val wp = worldToPerspectiveScreen(wz.x, wz.y, camX, camY, w, h)
    val depthOnly = perspectiveScaleForWorld(wz.x, wz.y, camX, camY)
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
    if (isBehindFirstPersonCamera(ln.x, ln.y, camX, camY)) continue
    val lp = worldToPerspectiveScreen(ln.x, ln.y, camX, camY, w, h)
    val depthOnly = perspectiveScaleForWorld(ln.x, ln.y, camX, camY)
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
    val clipped = clipSegmentToNearPlane(x1, y1, x2, y2, camX, camY) ?: return
    val a = worldToPerspectiveScreen(clipped.first.x, clipped.first.y, camX, camY, w, h)
    val b = worldToPerspectiveScreen(clipped.second.x, clipped.second.y, camX, camY, w, h)
    if ((a.x < -120f && b.x < -120f) || (a.x > w + 120f && b.x > w + 120f)) return
    if ((a.y < horizonY - 60f && b.y < horizonY - 60f) || (a.y > h + 120f && b.y > h + 120f)) return
    drawLine(envPal.wallBody, a, b, strokeWidth = 18f, cap = StrokeCap.Square)
    if (glowOn) drawLine(wallCore.copy(alpha = 0.24f + pulse * 0.12f), a, b, strokeWidth = 10f, cap = StrokeCap.Square)
    drawLine(wallCore.copy(alpha = 0.85f), a, b, strokeWidth = 2.8f, cap = StrokeCap.Square)
    if (!lowGraphics) {
      val midX = (x1 + x2) * 0.5f
      val midY = (y1 + y2) * 0.5f
      if (!isBehindFirstPersonCamera(midX, midY, camX, camY) &&
        kotlin.math.abs(midX - focusX) < 7.5f && kotlin.math.abs(midY - focusY) < 7.5f
      ) {
        val mp = worldToPerspectiveScreen(midX, midY, camX, camY, w, h)
        val sc = perspectiveScaleForWorld(midX, midY, camX, camY, w, h)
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
    val vis1 = !isBehindFirstPersonCamera(gx1, gy1, camX, camY)
    val vis2 = !isBehindFirstPersonCamera(gx2, gy2, camX, camY)
    if (!vis1 && !vis2) return
    val p1 = worldToPerspectiveScreen(gx1, gy1, camX, camY, w, h)
    val p2 = worldToPerspectiveScreen(gx2, gy2, camX, camY, w, h)
    val s1 = perspectiveScaleForWorld(gx1, gy1, camX, camY, w, h)
    val s2 = perspectiveScaleForWorld(gx2, gy2, camX, camY, w, h)
    val visible1 = vis1 && p1.x in -100f..w + 100f && p1.y in horizonY - 60f..h + 100f
    val visible2 = vis2 && p2.x in -100f..w + 100f && p2.y in horizonY - 60f..h + 100f
    clipSegmentToNearPlane(gx1, gy1, gx2, gy2, camX, camY)?.let { (cA, cB) ->
      val cp1 = worldToPerspectiveScreen(cA.x, cA.y, camX, camY, w, h)
      val cp2 = worldToPerspectiveScreen(cB.x, cB.y, camX, camY, w, h)
      val top1 = world3dToScreen(cA.x, cA.y, 0.10f, camX, camY, w, h)
      val top2 = world3dToScreen(cB.x, cB.y, 0.10f, camX, camY, w, h)
      drawLine(gateCol.copy(alpha = 0.42f + pulse * 0.22f), cp1, cp2, strokeWidth = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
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
  if (sim.isUnderground) return

  val worldAxis = worldAxisPx(w, h) * currentWorldViewZoom()
  val resScale = canvasDensityScale(w, h)

  // 0a. Multiplayer Domination & Hardpoint Control Zones
  for (i in 0 until sim.controlZones.size) {
    val cz = sim.controlZones.getOrNull(i) ?: continue
    if (sim.modeId == "mp_hardpoint" && !cz.isActiveHardpoint) continue
    if (isBehindFirstPersonCamera(cz.x, cz.y, camX, camY, margin = -cz.radius)) continue
    val cp = worldToPerspectiveScreen(cz.x, cz.y, camX, camY, w, h)
    val depthOnly = perspectiveScaleForWorld(cz.x, cz.y, camX, camY)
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
    if (isBehindFirstPersonCamera(sp.x, sp.y, camX, camY, margin = -0.05f)) continue
    val p = worldToPerspectiveScreen(sp.x, sp.y, camX, camY, w, h)
    val scale = perspectiveScaleForWorld(sp.x, sp.y, camX, camY, w, h)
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
      StructurePropKind.ZOMBIE_WINDOW_BARRICADE -> {
        // CoD Zombies / CoD Stories boarded wooden barricade window set in stone frame with breach cracks
        val fw = 38f * scale
        val fh = 32f * scale
        drawRect(Color(0xFF2B2E33), Offset(p.x - fw * 0.5f, p.y - fh), Size(fw, fh))
        drawRect(Color(0xFF0B0F14), Offset(p.x - fw * 0.34f, p.y - fh * 0.85f), Size(fw * 0.68f, fh * 0.70f))
        // Glowing green/orange zombie breach glow inside the doorway
        drawCircle(Color(0xFF00E676).copy(alpha = 0.25f + pulse * 0.16f), radius = 10f * scale, center = Offset(p.x, p.y - fh * 0.5f))
        // 4 Horizontal & diagonal nailed wooden planks
        for (pl in 0..2) {
          val py = p.y - fh * (0.24f + pl * 0.25f)
          drawLine(Color(0xFF6D4C41), Offset(p.x - fw * 0.42f, py), Offset(p.x + fw * 0.42f, py + 2f * scale), strokeWidth = 4.5f * scale, cap = StrokeCap.Round)
          drawLine(Color(0xFF3E2723), Offset(p.x - fw * 0.42f, py), Offset(p.x + fw * 0.42f, py + 2f * scale), strokeWidth = 1.4f * scale)
        }
        drawLine(Color(0xFF8D6E63), Offset(p.x - fw * 0.38f, p.y - fh * 0.80f), Offset(p.x + fw * 0.38f, p.y - fh * 0.20f), strokeWidth = 4.2f * scale, cap = StrokeCap.Round)
        drawRect(Color(0xFF607D8B), Offset(p.x - fw * 0.5f, p.y - fh), Size(fw, fh), style = Stroke(width = 2f * scale))
      }
      StructurePropKind.WATER_HYDRA_BASIN -> {
        // Origins & Arkham Harbor curved cobalt-teal basin with spiked Water Hydra spire + ladder
        val brX = 28f * scale
        val brY = 16f * scale
        drawOval(Color(0xFF0D47A1).copy(alpha = 0.86f), Offset(p.x - brX, p.y - brY), Size(brX * 2f, brY * 2f))
        drawOval(Color(0xFF00E5FF), Offset(p.x - brX, p.y - brY), Size(brX * 2f, brY * 2f), style = Stroke(width = 2.6f * scale))
        val spire = Path().apply {
          moveTo(p.x - 10f * scale, p.y)
          lineTo(p.x, p.y - 42f * scale)
          lineTo(p.x + 10f * scale, p.y)
          close()
        }
        drawPath(spire, color = Color(0xFF00ACC1))
        drawPath(spire, color = Color.White.copy(alpha = 0.85f), style = Stroke(width = 1.8f * scale))
        // Pier ladder rungs along left rim
        for (rung in 0..3) {
          val ly = p.y - 6f * scale - rung * 5f * scale
          drawLine(Color(0xFFFFD54F), Offset(p.x - brX * 0.78f, ly), Offset(p.x - brX * 0.48f, ly), strokeWidth = 2f * scale)
        }
      }
      StructurePropKind.LEGO_BRICK_STACK -> {
        // Interlocking colorful plastic Lego 2x4 & 2x2 bricks with raised circular studs
        val bW = 32f * scale
        val bH = 14f * scale
        // Bottom Red Brick
        drawRect(Color(0xFFD32F2F), Offset(p.x - bW * 0.5f, p.y - bH), Size(bW, bH))
        drawRect(Color(0xFF7F0000), Offset(p.x - bW * 0.5f, p.y - bH), Size(bW, bH), style = Stroke(width = 1.6f * scale))
        // Top Yellow Brick
        drawRect(Color(0xFFFBC02D), Offset(p.x - bW * 0.35f, p.y - bH * 2f), Size(bW * 0.70f, bH))
        drawRect(Color(0xFFF57F17), Offset(p.x - bW * 0.35f, p.y - bH * 2f), Size(bW * 0.70f, bH), style = Stroke(width = 1.6f * scale))
        // 2 Raised Circular Studs on top brick
        for (st in listOf(-6f, 6f)) {
          drawOval(Color(0xFFFFEE58), Offset(p.x + st * scale - 4.5f * scale, p.y - bH * 2f - 4f * scale), Size(9f * scale, 5f * scale))
          drawOval(Color(0xFFF57F17), Offset(p.x + st * scale - 4.5f * scale, p.y - bH * 2f - 4f * scale), Size(9f * scale, 5f * scale), style = Stroke(width = 1.2f * scale))
        }
      }
      StructurePropKind.GENTEK_TENDRIL_PYLON -> {
        // Prototype white Gentek facility pillar wrapped in thick black-and-orange striped bio-tendrils
        val pw = 22f * scale
        val ph = 46f * scale
        drawRect(Color(0xFFECEFF1), Offset(p.x - pw * 0.5f, p.y - ph), Size(pw, ph))
        drawRect(Color(0xFF455A64), Offset(p.x - pw * 0.5f, p.y - ph), Size(pw, ph), style = Stroke(width = 2f * scale))
        // Winding black & orange striped bio-tendrils
        for (t in 0..2) {
          val ty = p.y - ph * (0.22f + t * 0.28f)
          drawLine(Color(0xFF1A1012), Offset(p.x - pw * 0.72f, ty + 4f * scale), Offset(p.x + pw * 0.72f, ty - 6f * scale), strokeWidth = 5f * scale, cap = StrokeCap.Round)
          drawLine(Color(0xFFFF6D00), Offset(p.x - pw * 0.72f, ty + 4f * scale), Offset(p.x + pw * 0.72f, ty - 6f * scale), strokeWidth = 2.4f * scale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f * scale, 5f * scale)))
        }
        drawCircle(Color(0xFFFF3D71), radius = 4.2f * scale, center = Offset(p.x, p.y - ph - 3f * scale))
      }
    }
  }

  // 1. Elemental Hazard Zones (Ice, Fire, Toxic, Electric, Windy)
  for (i in 0 until sim.hazards.size) {
    val hz = sim.hazards.getOrNull(i) ?: continue
    if (isBehindFirstPersonCamera(hz.x, hz.y, camX, camY, margin = -hz.radius)) continue
    val p = worldToPerspectiveScreen(hz.x, hz.y, camX, camY, w, h)
    val depthOnly = perspectiveScaleForWorld(hz.x, hz.y, camX, camY)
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
    if (isBehindFirstPersonCamera(camp.x, camp.y, camX, camY, margin = -camp.radius)) continue
    val p = worldToPerspectiveScreen(camp.x, camp.y, camX, camY, w, h)
    val depthOnly = perspectiveScaleForWorld(camp.x, camp.y, camX, camY)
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
  val camYawNow = effectiveCameraYawRad()
  val camBackNow = if (activeCameraPerspective == CameraPerspective.FIRST_PERSON) 0f else thirdPersonCamBack()
  val eyeX = (camX + 0.5f) - cos(camYawNow) * camBackNow
  val eyeY = (camY + 0.5f) - sin(camYawNow) * camBackNow
  val nearCut = nearClipFwdDepth()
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

    if (activeCameraPerspective != CameraPerspective.TOP_DOWN) {
      val fBL = cameraRelativeCoords(b.x, b.y, camX, camY).second
      val fBR = cameraRelativeCoords(bx2, b.y, camX, camY).second
      val fFR = cameraRelativeCoords(bx2, by2, camX, camY).second
      val fFL = cameraRelativeCoords(b.x, by2, camX, camY).second
      if (fBL < nearCut - 0.04f && fBR < nearCut - 0.04f && fFR < nearCut - 0.04f && fFL < nearCut - 0.04f) continue
    }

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

    val midScale = perspectiveScaleForWorld(bCenterX, bMidY, camX, camY, w, h)
    val playerInsideBld = (sim.hudInsideBuildingId == b.id) || (sim.playerX in b.x..bx2 && sim.playerY in b.y..by2)
    val roofAlphaMult = if (playerInsideBld) 0.14f else 0.96f

    // Helper floor projection for building interior room tiles, furniture & supply console
    val floorTL = worldToPerspectiveScreen(b.x, b.y, camX, camY, w, h)
    val floorBR = worldToPerspectiveScreen(bx2, by2, camX, camY, w, h)

    if (use3dArchitecture) {
      val bHeightZ = when {
        isMonolithBld -> 0.44f
        isVaultBld || isBankBld || isHiveBld -> 0.34f
        isGentekBld || isBunkerBld || isViaductBld || isEdenianBld -> 0.29f
        else -> 0.25f
      }
      val baseCorners = listOf(Offset(b.x, b.y), Offset(bx2, b.y), Offset(bx2, by2), Offset(b.x, by2))
      val shadowWorldPts = listOf(
        Offset(b.x, by2),
        Offset(b.x + 0.08f, by2 + 0.06f),
        Offset(bx2 + 0.08f, by2 + 0.06f),
        Offset(bx2 + 0.08f, b.y + 0.06f),
        Offset(bx2, b.y),
      )
      val shadowClip = clipWorldQuadToNearPlane(shadowWorldPts, camX, camY)
      if (shadowClip.size >= 3) {
        val shadowScreen = shadowClip.map { world3dToScreen(it.x, it.y, 0f, camX, camY, w, h) }
        val sMinX = shadowScreen.minOf { it.x }
        val sMaxX = shadowScreen.maxOf { it.x }
        val sMinY = shadowScreen.minOf { it.y }
        val sMaxY = shadowScreen.maxOf { it.y }
        if (sMaxX >= -180f && sMinX <= w + 180f && sMaxY >= -180f && sMinY <= h + 180f) {
          val shadowPoly = Path().apply {
            moveTo(shadowScreen[0].x, shadowScreen[0].y)
            for (k in 1 until shadowScreen.size) lineTo(shadowScreen[k].x, shadowScreen[k].y)
            close()
          }
          drawPath(shadowPoly, color = Color.Black.copy(alpha = 0.44f))
        }
      }

      val legoWallCols = listOf(Color(0xFFC62828), Color(0xFF1565C0), Color(0xFFF9A825), Color(0xFF2E7D32), Color(0xFFE65100))
      val wallBaseCol = when {
        sim.world.id == "brick_verse_nexus" -> legoWallCols[i % legoWallCols.size]
        sim.world.id == "blacklight_conduit" || isGentekBld -> Color(0xFF333A46)
        sim.world.id == "gotham_arkham" || isViaductBld -> Color(0xFF122C30)
        sim.world.id in setOf("cod_waw", "cod_bo1", "cod_bo2", "cod_mw") || isBunkerBld -> Color(0xFF252922)
        isMonolithBld && b.name.contains("Emerald", ignoreCase = true) -> Color(0xFF0A472A)
        isMonolithBld && b.name.contains("Cobalt", ignoreCase = true) -> Color(0xFF0F2C6E)
        isMonolithBld && b.name.contains("Crimson", ignoreCase = true) -> Color(0xFF5A0E1B)
        b.explored -> Color(0xFF122C34)
        else -> Color(0xFF10192D)
      }
      val wallSideCol = lerp(wallBaseCol, Color.Black, 0.36f)
      val roofCol = lerp(wallBaseCol, Color.White, 0.14f)

      // Interior Floor + Themed Furnishings when player enters this building!
      val floorClip = clipWorldQuadToNearPlane(baseCorners, camX, camY)
      if (playerInsideBld && floorClip.size >= 3) {
        val floorScreen = floorClip.map { world3dToScreen(it.x, it.y, 0f, camX, camY, w, h) }
        val intFloorPoly = Path().apply {
          moveTo(floorScreen[0].x, floorScreen[0].y)
          for (k in 1 until floorScreen.size) lineTo(floorScreen[k].x, floorScreen[k].y)
          close()
        }
        drawPath(intFloorPoly, color = Color(0xFF0B1424).copy(alpha = 0.94f))
        drawPath(intFloorPoly, color = strokeCol.copy(alpha = 0.85f), style = Stroke(width = 2.4f * midScale))
        clipSegmentToNearPlane(bCenterX, b.y, bCenterX, by2, camX, camY)?.let { (a, c) ->
          drawLine(strokeCol.copy(alpha = 0.30f), world3dToScreen(a.x, a.y, 0f, camX, camY, w, h), world3dToScreen(c.x, c.y, 0f, camX, camY, w, h), strokeWidth = 1.4f * midScale)
        }
        clipSegmentToNearPlane(b.x, bMidY, bx2, bMidY, camX, camY)?.let { (a, c) ->
          drawLine(strokeCol.copy(alpha = 0.30f), world3dToScreen(a.x, a.y, 0f, camX, camY, w, h), world3dToScreen(c.x, c.y, 0f, camX, camY, w, h), strokeWidth = 1.4f * midScale)
        }
        val termWx = bCenterX
        val termWy = b.y + b.height * 0.30f
        if (!isBehindFirstPersonCamera(termWx, termWy, camX, camY, margin = 0.02f)) {
          val termPos = world3dToScreen(termWx, termWy, 0.03f, camX, camY, w, h)
          val termScale = perspectiveScaleForWorld(termWx, termWy, camX, camY, w, h)
          val termCol = if (b.interiorRestockCdTicks <= 0f) Color(0xFF00E676) else strokeCol
          drawCircle(termCol.copy(alpha = 0.28f), radius = 13f * termScale, center = termPos)
          drawRect(termCol, topLeft = Offset(termPos.x - 8f * termScale, termPos.y - 5f * termScale), size = Size(16f * termScale, 10f * termScale))
        }
        val propCol = when (b.interiorKind) {
          "vault" -> Color(0xFFFFD54F)
          "station" -> Color(0xFF29B6F6)
          "lab" -> Color(0xFF00E5FF)
          "shrine" -> Color(0xFF00E676)
          else -> Color(0xFFFF9100)
        }
        for (pxFrac in floatArrayOf(0.22f, 0.78f)) {
          val pwx = b.x + b.width * pxFrac
          val pwy = b.y + b.height * 0.45f
          if (!isBehindFirstPersonCamera(pwx, pwy, camX, camY, margin = 0.02f)) {
            drawCircle(propCol, radius = 4.8f * perspectiveScaleForWorld(pwx, pwy, camX, camY, w, h), center = world3dToScreen(pwx, pwy, 0.02f, camX, camY, w, h))
          }
        }
      }

      // Camera-eye culled & back-to-front sorted 3D building walls with full near-plane clipping!
      data class BldWallSpec(val x1: Float, val y1: Float, val x2: Float, val y2: Float, val isPrimary: Boolean, val hasDoor: Boolean, val midFwd: Float)
      val candidateWalls = mutableListOf<BldWallSpec>()
      if (playerInsideBld || eyeY < b.y) {
        candidateWalls.add(BldWallSpec(bx2, b.y, b.x, b.y, isPrimary = true, hasDoor = false, midFwd = cameraRelativeCoords(bCenterX, b.y, camX, camY).second))
      }
      if (playerInsideBld || eyeY > by2) {
        candidateWalls.add(BldWallSpec(b.x, by2, bx2, by2, isPrimary = true, hasDoor = true, midFwd = cameraRelativeCoords(bCenterX, by2, camX, camY).second))
      }
      if (playerInsideBld || eyeX < b.x) {
        candidateWalls.add(BldWallSpec(b.x, b.y, b.x, by2, isPrimary = false, hasDoor = false, midFwd = cameraRelativeCoords(b.x, bMidY, camX, camY).second))
      }
      if (playerInsideBld || eyeX > bx2) {
        candidateWalls.add(BldWallSpec(bx2, by2, bx2, b.y, isPrimary = false, hasDoor = false, midFwd = cameraRelativeCoords(bx2, bMidY, camX, camY).second))
      }
      candidateWalls.sortByDescending { it.midFwd }

      for (wall in candidateWalls) {
        val clippedWall = clipSegmentToNearPlane(wall.x1, wall.y1, wall.x2, wall.y2, camX, camY) ?: continue
        val wa = clippedWall.first
        val wb = clippedWall.second
        val gA = world3dToScreen(wa.x, wa.y, 0f, camX, camY, w, h)
        val gB = world3dToScreen(wb.x, wb.y, 0f, camX, camY, w, h)
        val tA = world3dToScreen(wa.x, wa.y, bHeightZ, camX, camY, w, h)
        val tB = world3dToScreen(wb.x, wb.y, bHeightZ, camX, camY, w, h)
        val faceFill = (if (wall.isPrimary) wallBaseCol else wallSideCol).copy(alpha = if (playerInsideBld) 0.20f else 1f)
        val wallPoly = Path().apply {
          moveTo(gA.x, gA.y); lineTo(gB.x, gB.y); lineTo(tB.x, tB.y); lineTo(tA.x, tA.y); close()
        }
        drawPath(wallPoly, color = faceFill)
        drawPath(wallPoly, color = strokeCol.copy(alpha = if (playerInsideBld) 0.45f else 0.85f), style = Stroke(width = (if (wall.isPrimary) 2.0f else 1.6f) * midScale))

        if (!playerInsideBld) {
          val isCodBld = sim.world.id in setOf("cod_waw", "cod_bo1", "cod_bo2", "cod_mw") || isBunkerBld
          val isGentekWall = sim.world.id == "blacklight_conduit" || isGentekBld
          val isEmpireWall = sim.world.id == "empire_city_infamous" || isSubwayBld
          for (row in 1..2) {
            val winZ = bHeightZ * (row * 0.33f)
            for (colWin in 0..2) {
              val wf = 0.18f + colWin * 0.32f
              val wx1 = wall.x1 + (wall.x2 - wall.x1) * (wf - 0.06f)
              val wy1 = wall.y1 + (wall.y2 - wall.y1) * (wf - 0.06f)
              val wx2 = wall.x1 + (wall.x2 - wall.x1) * (wf + 0.06f)
              val wy2 = wall.y1 + (wall.y2 - wall.y1) * (wf + 0.06f)
              val winSeg = clipSegmentToNearPlane(wx1, wy1, wx2, wy2, camX, camY) ?: continue
              val wA = world3dToScreen(winSeg.first.x, winSeg.first.y, winZ, camX, camY, w, h)
              val wB = world3dToScreen(winSeg.second.x, winSeg.second.y, winZ, camX, camY, w, h)
              val wScale = perspectiveScaleForWorld((winSeg.first.x + winSeg.second.x) * 0.5f, (winSeg.first.y + winSeg.second.y) * 0.5f, camX, camY, w, h)
              if (isCodBld && row == 1) {
                // Boarded zombie barricade wooden planks across ground-floor windows
                drawLine(Color(0xFF00E676).copy(alpha = 0.55f), wA, wB, strokeWidth = 5.2f * wScale)
                drawLine(Color(0xFF6D4C41), wA, wB, strokeWidth = 3.2f * wScale, cap = StrokeCap.Round)
              } else {
                drawLine(strokeCol.copy(alpha = 0.62f), wA, wB, strokeWidth = 3.8f * wScale)
              }
            }
          }
          if (isGentekWall) {
            // Bold black & orange striped Gentek bio-tendril climbing the facade
            val tendrilBot = Offset((gA.x + gB.x) * 0.5f, (gA.y + gB.y) * 0.5f)
            val tendrilTop = Offset(tB.x * 0.7f + tA.x * 0.3f, tB.y * 0.7f + tA.y * 0.3f)
            drawLine(Color(0xFF14070B), tendrilBot, tendrilTop, strokeWidth = 5f * midScale, cap = StrokeCap.Round)
            drawLine(Color(0xFFFF6D00), tendrilBot, tendrilTop, strokeWidth = 2.4f * midScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f * midScale, 6f * midScale)))
          } else if (isEmpireWall) {
            // Slotted cyan/orange DUP conduit seam
            drawLine(Color(0xFFFF6D00).copy(alpha = 0.82f), gA, tB, strokeWidth = 2.2f * midScale)
          }
        }
        if (wall.hasDoor) {
          val dx1 = wall.x1 + (wall.x2 - wall.x1) * 0.39f
          val dy1 = wall.y1 + (wall.y2 - wall.y1) * 0.39f
          val dx2 = wall.x1 + (wall.x2 - wall.x1) * 0.61f
          val dy2 = wall.y1 + (wall.y2 - wall.y1) * 0.61f
          clipSegmentToNearPlane(dx1, dy1, dx2, dy2, camX, camY)?.let { doorSeg ->
            val dgA = world3dToScreen(doorSeg.first.x, doorSeg.first.y, 0f, camX, camY, w, h)
            val dgB = world3dToScreen(doorSeg.second.x, doorSeg.second.y, 0f, camX, camY, w, h)
            val dtA = world3dToScreen(doorSeg.first.x, doorSeg.first.y, bHeightZ * 0.32f, camX, camY, w, h)
            val dtB = world3dToScreen(doorSeg.second.x, doorSeg.second.y, bHeightZ * 0.32f, camX, camY, w, h)
            val doorPoly = Path().apply {
              moveTo(dgA.x, dgA.y); lineTo(dgB.x, dgB.y); lineTo(dtB.x, dtB.y); lineTo(dtA.x, dtA.y); close()
            }
            drawPath(doorPoly, color = Color(0xFF00E676).copy(alpha = 0.35f + pulse * 0.25f))
            drawPath(doorPoly, color = strokeCol.copy(alpha = 0.92f), style = Stroke(width = 1.8f * midScale))
          }
        }
      }

      // Welcome Doorway Pad in front of entrance
      if (!isBehindFirstPersonCamera(bCenterX, by2 + 0.06f, camX, camY, margin = 0.02f)) {
        val padCenter = world3dToScreen(bCenterX, by2 + 0.06f, 0f, camX, camY, w, h)
        val padScale = perspectiveScaleForWorld(bCenterX, by2 + 0.06f, camX, camY, w, h)
        drawCircle(Color(0xFF00E676).copy(alpha = 0.28f + pulse * 0.22f), radius = 8f * padScale, center = padCenter)
        drawCircle(Color(0xFF00E676), radius = 3.2f * padScale, center = padCenter)
      }

      // 3D Top Roof Polygon (near-plane clipped; cut away transparently when player is inside!)
      val roofWorldPts = listOf(Offset(b.x, b.y), Offset(bx2, b.y), Offset(bx2, by2), Offset(b.x, by2))
      val roofClip = clipWorldQuadToNearPlane(roofWorldPts, camX, camY)
      if (roofClip.size < 3) continue
      val roofScreen = roofClip.map { world3dToScreen(it.x, it.y, bHeightZ, camX, camY, w, h) }
      val roofPoly = Path().apply {
        moveTo(roofScreen[0].x, roofScreen[0].y)
        for (k in 1 until roofScreen.size) lineTo(roofScreen[k].x, roofScreen[k].y)
        close()
      }
      drawPath(roofPoly, color = roofCol.copy(alpha = roofAlphaMult))
      drawPath(roofPoly, color = strokeCol.copy(alpha = if (playerInsideBld) 0.48f else 1f), style = Stroke(width = if (b.explored) 3.0f * midScale else 2.2f * midScale))

      // 3D Rooftop Parapet Perimeter Security Railings & Corner Observation Posts
      if (!playerInsideBld) {
        val postH = 0.045f
        val railCol = strokeCol.copy(alpha = 0.75f)
        val railEdges = listOf(
          Triple(b.x, b.y, Pair(bx2, b.y)),
          Triple(bx2, b.y, Pair(bx2, by2)),
          Triple(bx2, by2, Pair(b.x, by2)),
          Triple(b.x, by2, Pair(b.x, b.y)),
        )
        for ((rx1, ry1, endPt) in railEdges) {
          clipSegmentToNearPlane(rx1, ry1, endPt.first, endPt.second, camX, camY)?.let { (cA, cB) ->
            drawLine(railCol, world3dToScreen(cA.x, cA.y, bHeightZ + postH, camX, camY, w, h), world3dToScreen(cB.x, cB.y, bHeightZ + postH, camX, camY, w, h), strokeWidth = 1.8f * midScale)
          }
        }
        for (postPt in listOf(Pair(b.x, b.y), Pair(bx2, b.y), Pair(bx2, by2), Pair(b.x, by2))) {
          if (!isBehindFirstPersonCamera(postPt.first, postPt.second, camX, camY, margin = 0.02f)) {
            val baseP = world3dToScreen(postPt.first, postPt.second, bHeightZ, camX, camY, w, h)
            val topP = world3dToScreen(postPt.first, postPt.second, bHeightZ + postH, camX, camY, w, h)
            drawLine(Color(0xFF0F172A), baseP, topP, strokeWidth = 3.6f * midScale)
            drawLine(strokeCol, baseP, topP, strokeWidth = 2.0f * midScale)
          }
        }

        // Elevated Tactical Observation Deck / Sniper Vantage Platform (near-plane clipped)
        val platHalfW = b.width * 0.22f
        val platHalfH = b.height * 0.22f
        val platZ = bHeightZ + 0.015f
        val platQuad = listOf(
          Offset(bCenterX - platHalfW, bMidY - platHalfH),
          Offset(bCenterX + platHalfW, bMidY - platHalfH),
          Offset(bCenterX + platHalfW, bMidY + platHalfH),
          Offset(bCenterX - platHalfW, bMidY + platHalfH),
        )
        val platClip = clipWorldQuadToNearPlane(platQuad, camX, camY)
        if (platClip.size >= 3) {
          val platScr = platClip.map { world3dToScreen(it.x, it.y, platZ, camX, camY, w, h) }
          val platPoly = Path().apply {
            moveTo(platScr[0].x, platScr[0].y)
            for (k in 1 until platScr.size) lineTo(platScr[k].x, platScr[k].y)
            close()
          }
          drawPath(platPoly, color = Color(0xFF0F172A).copy(alpha = 0.90f))
          drawPath(platPoly, color = Color(0xFFFFD54F).copy(alpha = 0.85f), style = Stroke(width = 2.2f * midScale))
        }

        // Active Rooftop Vantage Point HUD Indicator when player is standing on this roof!
        if (sim.isOnRooftop && sim.rooftopBuildingId == b.id) {
          val roofPlatCenter = world3dToScreen(bCenterX, bMidY, platZ, camX, camY, w, h)
          val vRingR = (22f + pulse * 4f) * midScale
          drawCircle(Color(0xFF00E676).copy(alpha = 0.20f + pulse * 0.12f), radius = vRingR, center = roofPlatCenter)
          drawCircle(Color(0xFF00E676), radius = vRingR, center = roofPlatCenter, style = Stroke(width = 2.4f * midScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))))
          drawLine(Color(0xFF00E676), Offset(roofPlatCenter.x - vRingR * 1.3f, roofPlatCenter.y), Offset(roofPlatCenter.x + vRingR * 1.3f, roofPlatCenter.y), strokeWidth = 1.5f * midScale)
          drawLine(Color(0xFF00E676), Offset(roofPlatCenter.x, roofPlatCenter.y - vRingR * 1.3f), Offset(roofPlatCenter.x, roofPlatCenter.y + vRingR * 1.3f), strokeWidth = 1.5f * midScale)
        }
      }

      // Exterior Climbable Golden Ladders (drawn OVER wall & roof lip on both South and North building sides for instant visibility)
      val ladderWx = b.x + b.width * 0.84f
      val ladderPositions = listOf(by2 + 0.055f, b.y - 0.055f)
      for (ladderWy in ladderPositions) {
        val ladDistSq = (ladderWx - (camX + 0.5f)) * (ladderWx - (camX + 0.5f)) + (ladderWy - (camY + 0.5f)) * (ladderWy - (camY + 0.5f))
        if (ladDistSq > 48f) continue
        if (isBehindFirstPersonCamera(ladderWx, ladderWy, camX, camY, margin = 0.02f)) continue

        val lScale = perspectiveScaleForWorld(ladderWx, ladderWy, camX, camY, w, h)
        val railWidth = 0.08f
        val topZ = bHeightZ + 0.35f
        val rBotL = world3dToScreen(ladderWx - railWidth, ladderWy, 0f, camX, camY, w, h)
        val rTopL = world3dToScreen(ladderWx - railWidth, ladderWy, topZ, camX, camY, w, h)
        val rBotR = world3dToScreen(ladderWx + railWidth, ladderWy, 0f, camX, camY, w, h)
        val rTopR = world3dToScreen(ladderWx + railWidth, ladderWy, topZ, camX, camY, w, h)

        // Glowing Ladder Base Access Pad + Upward Arrow visible across street
        val lBase = world3dToScreen(ladderWx, ladderWy, 0.01f, camX, camY, w, h)
        val ldx = sim.playerX - ladderWx
        val ldy = sim.playerY - ladderWy
        val isPlayerNearLadder = ldx * ldx + ldy * ldy <= 0.25f * 0.25f
        val padRadius = (if (isPlayerNearLadder) 13f else 9f) * lScale
        drawCircle(Color(0xFFFFD54F).copy(alpha = if (isPlayerNearLadder) 0.40f + pulse * 0.25f else 0.20f + pulse * 0.10f), radius = padRadius, center = lBase)
        drawCircle(Color(0xFFFFD54F).copy(alpha = 0.90f), radius = padRadius, center = lBase, style = Stroke(width = 1.8f * lScale))

        // High-contrast dark backing + bright Amber-Gold vertical ladder rails
        drawLine(Color(0xFF0A0F1A), rBotL, rTopL, strokeWidth = 5.8f * lScale, cap = StrokeCap.Round)
        drawLine(Color(0xFF0A0F1A), rBotR, rTopR, strokeWidth = 5.8f * lScale, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFD54F), rBotL, rTopL, strokeWidth = 3.4f * lScale, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFD54F), rBotR, rTopR, strokeWidth = 3.4f * lScale, cap = StrokeCap.Round)

        // Crisp white horizontal rungs leading all the way up over the roof edge
        val rungs = 7
        for (ri in 1..rungs) {
          val rFrac = ri.toFloat() / (rungs + 0.5f)
          val rZ = topZ * rFrac
          val rungL = world3dToScreen(ladderWx - railWidth, ladderWy, rZ, camX, camY, w, h)
          val rungR = world3dToScreen(ladderWx + railWidth, ladderWy, rZ, camX, camY, w, h)
          drawLine(Color.White, rungL, rungR, strokeWidth = 2.4f * lScale, cap = StrokeCap.Round)
        }

        // Pulsing "UP ↑" chevron beacon above the ladder top
        if (ladDistSq <= 24f && !sim.isOnRooftop) {
          val lTopMid = world3dToScreen(ladderWx, ladderWy, topZ + 0.04f, camX, camY, w, h)
          val chY = lTopMid.y - (6f + pulse * 4f) * lScale
          val chv = Path().apply {
            moveTo(lTopMid.x - 6f * lScale, chY + 5f * lScale)
            lineTo(lTopMid.x, chY)
            lineTo(lTopMid.x + 6f * lScale, chY + 5f * lScale)
          }
          drawPath(chv, color = Color(0xFFFFD54F), style = Stroke(width = 2.6f * lScale, cap = StrokeCap.Round))
        } else if (sim.isOnRooftop && sim.rooftopBuildingId == b.id) {
          val lTop = world3dToScreen(ladderWx, ladderWy, topZ, camX, camY, w, h)
          drawCircle(Color(0xFF00E5FF).copy(alpha = 0.42f + pulse * 0.24f), radius = 11f * lScale, center = lTop)
          drawCircle(Color(0xFF00E5FF), radius = 4.5f * lScale, center = lTop)
        }
      }

      val rBL = world3dToScreen(b.x, b.y, bHeightZ, camX, camY, w, h)
      val rBR = world3dToScreen(bx2, b.y, bHeightZ, camX, camY, w, h)
      val rFR = world3dToScreen(bx2, by2, bHeightZ, camX, camY, w, h)
      val rFL = world3dToScreen(b.x, by2, bHeightZ, camX, camY, w, h)
      val gFL = world3dToScreen(b.x, by2, 0f, camX, camY, w, h)
      val gFR = world3dToScreen(bx2, by2, 0f, camX, camY, w, h)
      val roofMinX = roofScreen.minOf { it.x }
      val roofMaxX = roofScreen.maxOf { it.x }
      val roofMinY = roofScreen.minOf { it.y }
      val roofMaxY = roofScreen.maxOf { it.y }
      val sw = (roofMaxX - roofMinX).coerceAtLeast(18f * resScale)
      val sh = (roofMaxY - roofMinY).coerceAtLeast(14f * resScale)
      val center = world3dToScreen(bCenterX, bMidY, bHeightZ, camX, camY, w, h)
      val centerVisible = !isBehindFirstPersonCamera(bCenterX, bMidY, camX, camY, margin = 0.02f) &&
        center.x in -90f..(w + 90f) && center.y in -90f..(h + 90f)
      if (!playerInsideBld && centerVisible) {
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
            if (roofMidBack.x in -w..w * 2f && roofMidFront.x in -w..w * 2f) {
              drawLine(Color(0xFF00E5FF), roofMidBack, roofMidFront, strokeWidth = 5f * midScale)
            }
            if (roofMidFront.x in -w..w * 2f && frontMidBot.x in -w..w * 2f) {
              drawLine(Color(0xFF00E5FF), roofMidFront, frontMidBot, strokeWidth = 5f * midScale)
            }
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
          sim.world.id == "brick_verse_nexus" -> {
            // 2x2 raised circular Lego plastic studs across the roof top
            for (sxOff in listOf(-9f, 9f)) {
              for (syOff in listOf(-5f, 5f)) {
                val sp = Offset(center.x + sxOff * midScale, center.y + syOff * midScale)
                drawOval(lerp(roofCol, Color.White, 0.22f), Offset(sp.x - 5.5f * midScale, sp.y - 3.4f * midScale), Size(11f * midScale, 6.8f * midScale))
                drawOval(Color.White.copy(alpha = 0.65f), Offset(sp.x - 5.5f * midScale, sp.y - 3.4f * midScale), Size(11f * midScale, 6.8f * midScale), style = Stroke(width = 1.4f * midScale))
              }
            }
          }
          else -> drawCircle(strokeCol, radius = 6f * midScale, center = center)
        }
      }
      if (!b.explored && centerVisible) {
        val barW = (sw * 0.72f).coerceIn(32f * midScale, 90f * midScale)
        val barX = center.x - barW * 0.5f
        val barY = roofMinY - 10f * midScale
        drawRoundRect(color = Color(0xFF05070C), topLeft = Offset(barX - 1f, barY - 1f), size = Size(barW + 2f, 7f * midScale), cornerRadius = CornerRadius(3f, 3f))
        drawRoundRect(color = if (b.breachProgress > 0f) Color(0xFF00E676) else Color(0xFFFFAB40).copy(alpha = 0.7f), topLeft = Offset(barX, barY), size = Size((barW * b.breachProgress.coerceIn(0.08f, 1f)), 5f * midScale), cornerRadius = CornerRadius(2f, 2f))
      }
      if (b.lootCachesRemaining > 0 && centerVisible) {
        for (cIdx in 0 until b.lootCachesRemaining) {
          drawCircle(Color(0xFFFFD54F), radius = 3f * midScale, center = Offset(center.x + (cIdx - 0.5f) * 9f * midScale, center.y + sh * 0.16f))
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
    if (isBehindFirstPersonCamera(trap.x, trap.y, camX, camY, margin = -trap.radius)) continue
    val p = worldToPerspectiveScreen(trap.x, trap.y, camX, camY, w, h)
    val depthOnly = perspectiveScaleForWorld(trap.x, trap.y, camX, camY)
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

  // 4b. Overhead Tactical Zip Lines (near-plane clipped!)
  for (i in 0 until sim.zipLines.size) {
    val z = sim.zipLines.getOrNull(i) ?: continue
    if (!isBehindFirstPersonCamera(z.x1, z.y1, camX, camY)) {
      val p1 = worldToPerspectiveScreen(z.x1, z.y1, camX, camY, w, h)
      val t1 = world3dToScreen(z.x1, z.y1, 0.26f, camX, camY, w, h)
      val s1 = perspectiveScaleForWorld(z.x1, z.y1, camX, camY, w, h)
      drawLine(Color(0xFF05070C), p1, t1, strokeWidth = 5f * s1)
      drawLine(z.accentColor, p1, t1, strokeWidth = 2.4f * s1)
    }
    if (!isBehindFirstPersonCamera(z.x2, z.y2, camX, camY)) {
      val p2 = worldToPerspectiveScreen(z.x2, z.y2, camX, camY, w, h)
      val t2 = world3dToScreen(z.x2, z.y2, 0.26f, camX, camY, w, h)
      val s2 = perspectiveScaleForWorld(z.x2, z.y2, camX, camY, w, h)
      drawLine(Color(0xFF05070C), p2, t2, strokeWidth = 5f * s2)
      drawLine(z.accentColor, p2, t2, strokeWidth = 2.4f * s2)
    }
    clipSegmentToNearPlane(z.x1, z.y1, z.x2, z.y2, camX, camY)?.let { (ca, cb) ->
      val t1 = world3dToScreen(ca.x, ca.y, 0.26f, camX, camY, w, h)
      val t2 = world3dToScreen(cb.x, cb.y, 0.26f, camX, camY, w, h)
      drawLine(Color(0xFF05070C), t1, t2, strokeWidth = 4.6f)
      drawLine(z.accentColor, t1, t2, strokeWidth = 2.2f)
    }
    val trolleyFrac = if (sim.activeZipLine?.id == z.id) sim.zipProgress else sim.animCycle01(0.015f, i * 0.3f)
    val tx = z.x1 + (z.x2 - z.x1) * trolleyFrac
    val ty = z.y1 + (z.y2 - z.y1) * trolleyFrac
    if (!isBehindFirstPersonCamera(tx, ty, camX, camY)) {
      val trolley = world3dToScreen(tx, ty, 0.26f, camX, camY, w, h)
      val ts = perspectiveScaleForWorld(tx, ty, camX, camY, w, h)
      drawCircle(Color(0xFF05070C), radius = 6f * ts, center = trolley)
      drawCircle(Color(0xFF00E5FF), radius = 4f * ts, center = trolley)
    }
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
    if (isBehindFirstPersonCamera(tp.x, tp.y, camX, camY, margin = -0.05f)) continue
    val p = worldToPerspectiveScreen(tp.x, tp.y, camX, camY, w, h)
    val scale = perspectiveScaleForWorld(tp.x, tp.y, camX, camY, w, h)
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
    if (isBehindFirstPersonCamera(pt.x, pt.y, camX, camY, margin = -0.05f)) continue
    val p = worldToPerspectiveScreen(pt.x, pt.y, camX, camY, w, h)
    val scale = perspectiveScaleForWorld(pt.x, pt.y, camX, camY, w, h)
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
    if (isBehindFirstPersonCamera(st.x, st.y, camX, camY, margin = -0.05f)) continue
    val p = world3dToScreen(st.x, st.y, st.elevationZ, camX, camY, w, h)
    val scale = perspectiveScaleForWorld(st.x, st.y, camX, camY, w, h)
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
    if (isBehindFirstPersonCamera(crate.x, crate.y, camX, camY, margin = -0.04f)) continue
    val p = world3dToScreen(crate.x, crate.y, crate.elevationZ, camX, camY, w, h)
    val scale = perspectiveScaleForWorld(crate.x, crate.y, camX, camY, w, h)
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
    if (isBehindFirstPersonCamera(cat.x, cat.y, camX, camY, margin = -0.04f)) continue
    val p = worldToPerspectiveScreen(cat.x, cat.y, camX, camY, w, h)
    val scale = perspectiveScaleForWorld(cat.x, cat.y, camX, camY, w, h)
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
    if (isBehindFirstPersonCamera(dog.x, dog.y, camX, camY, margin = -0.04f)) continue
    val p = worldToPerspectiveScreen(dog.x, dog.y, camX, camY, w, h)
    val scale = perspectiveScaleForWorld(dog.x, dog.y, camX, camY, w, h)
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
    if (isBehindFirstPersonCamera(relic.x, relic.y, camX, camY, margin = -0.04f)) continue
    val p = worldToPerspectiveScreen(relic.x, relic.y, camX, camY, w, h)
    val scale = perspectiveScaleForWorld(relic.x, relic.y, camX, camY, w, h)
    if (p.x < -60f || p.x > w + 60f || p.y < -60f || p.y > h + 60f) continue
    drawSketchbookRelic(center = p, scale = scale, kind = relic.kind, accent = relic.accentColor, pulse = pulse, glowOn = glowOn, animTimeTicks = sim.simTimeTicks)
  }

  // 8. Customizable Player Base Citadel Keep, Energy Shield Dome & Automated Turrets
  if (!isBehindFirstPersonCamera(sim.baseX, sim.baseY, camX, camY, margin = -0.35f)) {
    val basePt = worldToPerspectiveScreen(sim.baseX, sim.baseY, camX, camY, w, h)
    if (basePt.x in -180f * resScale..w + 180f * resScale && basePt.y in -180f * resScale..h + 180f * resScale) {
      val bScale = perspectiveScaleForWorld(sim.baseX, sim.baseY, camX, camY, w, h)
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
  }

  // 9. Automated Area Defense Turrets (perimeter bastions, gateways, and section sentinels)
  for (i in 0 until sim.defenseTurrets.size) {
    val turret = sim.defenseTurrets.getOrNull(i) ?: continue
    if (isBehindFirstPersonCamera(turret.x, turret.y, camX, camY, margin = -0.05f)) continue
    val p = worldToPerspectiveScreen(turret.x, turret.y, camX, camY, w, h)
    val tScale = perspectiveScaleForWorld(turret.x, turret.y, camX, camY, w, h)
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
    // Rotating Gun Barrel toward current target angle (camera-rotated!)
    val bLen = 18f * tScale
    val bDir = worldVecToScreenDelta(turret.aimAngle, PERSP_Y_FORESHORTEN)
    val tip = Offset(p.x + bDir.x * bLen, p.y + bDir.y * bLen)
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

fun DrawScope.drawSkyPlatforms(
  sim: ArenaSimState,
  camX: Float,
  camY: Float,
  glowOn: Boolean,
  pulse: Float,
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return
  if (sim.isUnderground) return

  val resScale = canvasDensityScale(w, h)
  val horizonY = h * activeHorizonRatio()
  val skyNearFwd = when {
    activeCameraPerspective == CameraPerspective.TOP_DOWN -> nearClipFwdDepth()
    sim.isOnSkyPlatform -> nearClipFwdDepth()
    activeCameraPerspective == CameraPerspective.FIRST_PERSON -> 0.28f
    else -> (-thirdPersonCamBack() * 0.40f).coerceAtLeast(-0.65f)
  }

  // 1. Full-Height High-Altitude Sky Ladders (extending from ground z=0 all the way up to sky deck z=0.95f + top arch)
  for (li in 0 until sim.skyLadders.size) {
    val sl = sim.skyLadders.getOrNull(li) ?: continue
    if (isBehindFirstPersonCamera(sl.x, sl.y, camX, camY, margin = 0.08f)) continue

    val archTopZ = sl.topZ + 0.14f
    val botScreen = world3dToScreen(sl.x, sl.y, sl.bottomZ, camX, camY, w, h)
    val topScreen = world3dToScreen(sl.x, sl.y, archTopZ, camX, camY, w, h)
    val lScale = perspectiveScaleForWorld(sl.x, sl.y, camX, camY, w, h)

    // Luminous Climb Shaft Glow Beam reaching all the way from street to sky platform
    drawLine(
      sl.accentColor.copy(alpha = 0.22f + pulse * 0.12f),
      botScreen,
      topScreen,
      strokeWidth = 22f * lScale,
      cap = StrokeCap.Round,
    )

    // Base Caution & Launch Ring at ground
    val baseR = 16f * lScale
    drawOval(Color(0xFF0A101C).copy(alpha = 0.88f), topLeft = Offset(botScreen.x - baseR, botScreen.y - baseR * PERSP_Y_FORESHORTEN), size = Size(baseR * 2f, baseR * 2f * PERSP_Y_FORESHORTEN))
    drawOval(Color(0xFFFFD54F), topLeft = Offset(botScreen.x - baseR, botScreen.y - baseR * PERSP_Y_FORESHORTEN), size = Size(baseR * 2f, baseR * 2f * PERSP_Y_FORESHORTEN), style = Stroke(width = 2.8f * lScale))

    // Twin High-Altitude Tubular Steel Climbing Rails (ground to topZ + top safety arch)
    val railHalfWorld = 0.09f
    val leftBot = world3dToScreen(sl.x - railHalfWorld, sl.y, sl.bottomZ, camX, camY, w, h)
    val leftTop = world3dToScreen(sl.x - railHalfWorld, sl.y, archTopZ, camX, camY, w, h)
    val rightBot = world3dToScreen(sl.x + railHalfWorld, sl.y, sl.bottomZ, camX, camY, w, h)
    val rightTop = world3dToScreen(sl.x + railHalfWorld, sl.y, archTopZ, camX, camY, w, h)

    drawLine(Color(0xFF0A101C), leftBot, leftTop, strokeWidth = 6.5f * lScale, cap = StrokeCap.Round)
    drawLine(Color(0xFF0A101C), rightBot, rightTop, strokeWidth = 6.5f * lScale, cap = StrokeCap.Round)
    drawLine(sl.accentColor, leftBot, leftTop, strokeWidth = 3.2f * lScale, cap = StrokeCap.Round)
    drawLine(sl.accentColor, rightBot, rightTop, strokeWidth = 3.2f * lScale, cap = StrokeCap.Round)
    drawLine(Color(0xFFFFD54F), leftTop, rightTop, strokeWidth = 3.0f * lScale, cap = StrokeCap.Round)

    // 22 Illuminated Climbing Rungs spanning 100% of ground->sky height
    val totalRungs = 22
    for (r in 1..totalRungs) {
      val frac = r / (totalRungs + 0.5f)
      val rungZ = sl.bottomZ + (archTopZ - sl.bottomZ) * frac
      val rL = world3dToScreen(sl.x - railHalfWorld, sl.y, rungZ, camX, camY, w, h)
      val rR = world3dToScreen(sl.x + railHalfWorld, sl.y, rungZ, camX, camY, w, h)
      drawLine(Color.White, rL, rR, strokeWidth = 2.3f * lScale, cap = StrokeCap.Round)

      if (r % 4 == 0) {
        val midRung = world3dToScreen(sl.x, sl.y, rungZ, camX, camY, w, h)
        val ringRad = 12f * lScale
        drawOval(
          Color(0xFF00E5FF).copy(alpha = 0.85f),
          topLeft = Offset(midRung.x - ringRad, midRung.y - ringRad * 0.45f),
          size = Size(ringRad * 2f, ringRad * 0.9f),
          style = Stroke(width = 1.6f * lScale),
        )
      }
    }

    drawCircle(Color(0xFFFFD54F), radius = 6.0f * lScale, center = topScreen)
    drawCircle(Color.White, radius = 2.8f * lScale, center = topScreen)
  }

  // 2. High-Altitude 3D Elevated Sky Platforms & Connecting Skybridges (z = 0.95f)
  // When NOT standing on a sky platform, render holographic sky-glass & structural girders so the ground map below remains 100% visible!
  val onSky = sim.isOnSkyPlatform || (sim.isFlying && sim.playerZ >= 0.80f)
  for (pi in 0 until sim.skyPlatforms.size) {
    val sp = sim.skyPlatforms.getOrNull(pi) ?: continue
    val z = sp.elevationZ
    val p0 = Offset(sp.x, sp.y)
    val p1 = Offset(sp.x + sp.width, sp.y)
    val p2 = Offset(sp.x + sp.width, sp.y + sp.height)
    val p3 = Offset(sp.x, sp.y + sp.height)

    val rawQuad = listOf(p0, p1, p2, p3)
    val clipped = clipWorldQuadToNearPlane(rawQuad, camX, camY, nearFwd = skyNearFwd)
    if (clipped.size >= 3) {
      val deckScr = clipped.map { world3dToScreen(it.x, it.y, z, camX, camY, w, h) }
      val deckPoly = Path().apply {
        moveTo(deckScr[0].x, deckScr[0].y)
        for (k in 1 until deckScr.size) lineTo(deckScr[k].x, deckScr[k].y)
        close()
      }

      if (onSky) {
        // Solid sapphire aerospace deck while walking on the sky platform
        val underScr = clipped.map { world3dToScreen(it.x, it.y, z - 0.06f, camX, camY, w, h) }
        val underPoly = Path().apply {
          moveTo(underScr[0].x, underScr[0].y)
          for (k in 1 until underScr.size) lineTo(underScr[k].x, underScr[k].y)
          close()
        }
        drawPath(underPoly, color = Color(0xFF071224).copy(alpha = 0.92f))
        val deckCol = if (sp.isBridge) Color(0xFF102845).copy(alpha = 0.92f) else Color(0xFF133052).copy(alpha = 0.95f)
        drawPath(deckPoly, color = deckCol)
        drawPath(deckPoly, color = sp.accentColor, style = Stroke(width = 3.2f * resScale))
      } else {
        // Holographic Sky-Glass Lattice Deck when below: clearly visible up in the sky WITHOUT blanking out the ground city!
        val glassAlpha = if (activeCameraPerspective == CameraPerspective.TOP_DOWN) 0.14f else 0.24f
        drawPath(deckPoly, color = sp.accentColor.copy(alpha = glassAlpha))
        drawPath(deckPoly, color = sp.accentColor.copy(alpha = 0.90f), style = Stroke(width = 2.8f * resScale))
      }

      // Structural Aerospace Cross-Girders across deck
      val stepsGrid = if (sp.isBridge) 2 else 3
      for (gi in 1 until stepsGrid) {
        val f = gi / stepsGrid.toFloat()
        val gx = sp.x + sp.width * f
        val gy = sp.y + sp.height * f
        clipSegmentToNearPlane(gx, sp.y, gx, sp.y + sp.height, camX, camY, nearFwd = skyNearFwd)?.let { (a, b) ->
          drawLine(
            sp.accentColor.copy(alpha = if (onSky) 0.36f else 0.45f),
            world3dToScreen(a.x, a.y, z, camX, camY, w, h),
            world3dToScreen(b.x, b.y, z, camX, camY, w, h),
            strokeWidth = 1.6f * resScale,
          )
        }
        clipSegmentToNearPlane(sp.x, gy, sp.x + sp.width, gy, camX, camY, nearFwd = skyNearFwd)?.let { (a, b) ->
          drawLine(
            sp.accentColor.copy(alpha = if (onSky) 0.36f else 0.45f),
            world3dToScreen(a.x, a.y, z, camX, camY, w, h),
            world3dToScreen(b.x, b.y, z, camX, camY, w, h),
            strokeWidth = 1.6f * resScale,
          )
        }
      }
    }

    // Anti-Gravity Levitation Thrusters firing beneath platform
    val cX = sp.x + sp.width * 0.5f
    val cY = sp.y + sp.height * 0.5f
    if (!isBehindFirstPersonCamera(cX, cY, camX, camY, margin = 0.08f)) {
      val tScale = perspectiveScaleForWorld(cX, cY, camX, camY, w, h)
      val tOrigin = world3dToScreen(cX, cY, z - 0.05f, camX, camY, w, h)
      val tFlame = world3dToScreen(cX, cY, z - 0.24f, camX, camY, w, h)
      if (tOrigin.y in -120f..(h + 120f)) {
        val flameWidth = (if (sp.isBridge) 8f else 18f) * tScale
        drawLine(
          Color(0xFF00E5FF).copy(alpha = 0.45f + pulse * 0.25f),
          tOrigin,
          tFlame,
          strokeWidth = flameWidth,
          cap = StrokeCap.Round,
        )
        drawLine(
          Color.White.copy(alpha = 0.85f),
          tOrigin,
          Offset(tOrigin.x, tOrigin.y + (tFlame.y - tOrigin.y) * 0.6f),
          strokeWidth = flameWidth * 0.4f,
          cap = StrokeCap.Round,
        )
      }
    }

    // Elevated Perimeter Safety Guardrails (z + 0.08f)
    val railZ = z + 0.08f
    val railSegments = listOf(Pair(p0, p1), Pair(p1, p2), Pair(p2, p3), Pair(p3, p0))
    for ((ra, rb) in railSegments) {
      clipSegmentToNearPlane(ra.x, ra.y, rb.x, rb.y, camX, camY, nearFwd = skyNearFwd)?.let { (cA, cB) ->
        val rBotA = world3dToScreen(cA.x, cA.y, z, camX, camY, w, h)
        val rTopA = world3dToScreen(cA.x, cA.y, railZ, camX, camY, w, h)
        val rBotB = world3dToScreen(cB.x, cB.y, z, camX, camY, w, h)
        val rTopB = world3dToScreen(cB.x, cB.y, railZ, camX, camY, w, h)

        drawLine(Color(0xFF1E293B), rBotA, rTopA, strokeWidth = 3.2f * resScale)
        drawLine(Color(0xFF1E293B), rBotB, rTopB, strokeWidth = 3.2f * resScale)

        val railCol = if (sp.isBridge) Color(0xFFFFD54F) else sp.accentColor
        drawLine(railCol, rTopA, rTopB, strokeWidth = 2.4f * resScale)
        drawLine(
          railCol.copy(alpha = 0.60f),
          world3dToScreen(cA.x, cA.y, z + 0.04f, camX, camY, w, h),
          world3dToScreen(cB.x, cB.y, z + 0.04f, camX, camY, w, h),
          strokeWidth = 1.2f * resScale,
        )
      }
    }

    // Platform Center Hub Features & Corner Beacons
    if (!sp.isBridge && !isBehindFirstPersonCamera(cX, cY, camX, camY, margin = 0.08f)) {
      val cScale = perspectiveScaleForWorld(cX, cY, camX, camY, w, h)
      val cScreen = world3dToScreen(cX, cY, z, camX, camY, w, h)
      if (sp.id == "sky_central" && cScreen.y > horizonY * 0.1f - 100f && cScreen.y < h + 100f) {
        val dishTop = world3dToScreen(cX, cY, z + 0.18f, camX, camY, w, h)
        drawLine(Color(0xFF1E293B), cScreen, dishTop, strokeWidth = 5.0f * cScale)
        drawCircle(Color(0xFF00E5FF), radius = 10f * cScale, center = dishTop, style = Stroke(width = 2.2f * cScale))
        drawCircle(Color(0xFF00E5FF).copy(alpha = 0.25f + pulse * 0.18f), radius = 15f * cScale, center = dishTop)
        val radarRot = (sim.simTimeTicks * 0.06).toFloat()
        drawLine(
          Color.White,
          Offset(dishTop.x - cos(radarRot) * 9f * cScale, dishTop.y - sin(radarRot) * 6f * cScale),
          Offset(dishTop.x + cos(radarRot) * 9f * cScale, dishTop.y + sin(radarRot) * 6f * cScale),
          strokeWidth = 2.4f * cScale,
        )
      }

      val corners = listOf(p0, p1, p2, p3)
      for (ci in 0 until 4) {
        val corner = corners[ci]
        if (!isBehindFirstPersonCamera(corner.x, corner.y, camX, camY, margin = 0.08f)) {
          val crTop = world3dToScreen(corner.x, corner.y, z + 0.12f, camX, camY, w, h)
          val strobeOn = ((sim.simTimeTicks / 16.0).toInt() + ci) % 2 == 0
          val sCol = if (ci % 2 == 0) Color(0xFFFF3D71) else Color(0xFF00E5FF)
          drawCircle(sCol.copy(alpha = if (strobeOn) 0.95f else 0.25f), radius = 4.2f * cScale, center = crTop)
          if (strobeOn) drawCircle(Color.White, radius = 2.1f * cScale, center = crTop)
        }
      }
    }
  }

  // 3. Ground / Sky Grav Jump Launch Pads
  val jumpPads = listOf(
    Triple(12.0f, 10.1f, "SKY JUMP PAD ↑"),
    Triple(4.5f, 12.0f, "WEST GRAV LIFT ↑"),
    Triple(19.5f, 12.0f, "EAST GRAV LIFT ↑"),
  )
  for (jp in jumpPads) {
    val (jx, jy, _) = jp
    if (!isBehindFirstPersonCamera(jx, jy, camX, camY, margin = 0.05f)) {
      val jScale = perspectiveScaleForWorld(jx, jy, camX, camY, w, h)
      val jScreen = world3dToScreen(jx, jy, 0.0f, camX, camY, w, h)
      val padR = (16f + pulse * 4f) * jScale
      drawOval(
        Color(0xFF00E5FF).copy(alpha = 0.25f + pulse * 0.15f),
        topLeft = Offset(jScreen.x - padR, jScreen.y - padR * PERSP_Y_FORESHORTEN),
        size = Size(padR * 2f, padR * 2f * PERSP_Y_FORESHORTEN),
      )
      drawOval(
        Color(0xFF00E5FF),
        topLeft = Offset(jScreen.x - padR, jScreen.y - padR * PERSP_Y_FORESHORTEN),
        size = Size(padR * 2f, padR * 2f * PERSP_Y_FORESHORTEN),
        style = Stroke(width = 2.5f * jScale),
      )
      val chY = jScreen.y - (12f + pulse * 4f) * jScale
      val upChv = Path().apply {
        moveTo(jScreen.x - 6f * jScale, chY + 5f * jScale)
        lineTo(jScreen.x, chY)
        lineTo(jScreen.x + 6f * jScale, chY + 5f * jScale)
      }
      drawPath(upChv, color = Color(0xFF00E5FF), style = Stroke(width = 2.4f * jScale, cap = StrokeCap.Round))
    }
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
  if (sim.magicWaveRadius > 0f && activeCameraPerspective != CameraPerspective.FIRST_PERSON) {
    val mp = world3dToScreen(sim.playerX, sim.playerY, sim.playerZ, camX, camY, w, h)
    val mr = sim.magicWaveRadius * minOf(w, h) * 0.95f * perspectiveScaleForWorld(sim.playerX, sim.playerY, camX, camY)
    if (mr.isFinite() && mr > 0f) {
      drawOval(
        color = sim.magicWaveColor.copy(alpha = 0.72f),
        topLeft = Offset(mp.x - mr, mp.y - mr * 0.66f),
        size = Size(mr * 2f, mr * 1.32f),
        style = Stroke(width = 6f),
      )
    }
  }
  if (sim.spiritWaveRadius > 0f && activeCameraPerspective != CameraPerspective.FIRST_PERSON) {
    val sp = world3dToScreen(sim.playerX, sim.playerY, sim.playerZ, camX, camY, w, h)
    val sr = sim.spiritWaveRadius * minOf(w, h) * 0.90f * perspectiveScaleForWorld(sim.playerX, sim.playerY, camX, camY)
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
    if (isBehindFirstPersonCamera(c.x, c.y, camX, camY)) continue
    val pos = world3dToScreen(c.x, c.y, c.elevationZ, camX, camY, w, h)
    val scale = perspectiveScaleForWorld(c.x, c.y, camX, camY, w, h)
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
  if (!isBehindFirstPersonCamera(sim.vacuumBotX, sim.vacuumBotY, camX, camY)) {
    val botPos = world3dToScreen(sim.vacuumBotX, sim.vacuumBotY, sim.playerZ + 0.08f, camX, camY, w, h)
    val botScale = perspectiveScaleForWorld(sim.vacuumBotX, sim.vacuumBotY, camX, camY, w, h)
    val vacCol = Color(0xFF00E676)
    if (glowOn) drawCircle(vacCol.copy(alpha = 0.22f + pulse * 0.14f), radius = 16f * botScale, center = botPos)
    drawCircle(Color(0xFF0C1A24), radius = 9.5f * botScale, center = botPos)
    drawCircle(vacCol, radius = 9.5f * botScale, center = botPos, style = Stroke(width = 2.5f * botScale))
    drawCircle(Color(0xFF00E5FF), radius = 3.5f * botScale, center = botPos)
  }

  // Destiny Floating Robot Ghost Companion Orbiting Player's Shoulder
  if (!isBehindFirstPersonCamera(sim.robotGhostX, sim.robotGhostY, camX, camY)) {
    val ghostPos = world3dToScreen(sim.robotGhostX, sim.robotGhostY, sim.playerZ + 0.14f, camX, camY, w, h)
    val ghostScale = perspectiveScaleForWorld(sim.robotGhostX, sim.robotGhostY, camX, camY, w, h)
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
  val isFirstPerson = activeCameraPerspective == CameraPerspective.FIRST_PERSON
  val pCenter = world3dToScreen(sim.playerX, sim.playerY, sim.playerZ, camX, camY, w, h)
  val pScale = perspectiveScaleForWorld(sim.playerX, sim.playerY, camX, camY, w, h)

  // Ground Shadow & Altitude Tether beneath airborne player (jumping, flying, gliding)
  if (!isFirstPerson && (sim.jumpOffsetZ > 0.02f || sim.isFlying)) {
    val floorUnderZ = sim.surfaceFloorBeneathPlayerZ(sim.playerX, sim.playerY, sim.playerZ + 0.02f)
    val altGap = (sim.playerZ - floorUnderZ).coerceAtLeast(0f)
    if (altGap > 0.02f) {
      val groundPt = world3dToScreen(sim.playerX, sim.playerY, floorUnderZ, camX, camY, w, h)
      val shadowScale = (1f - (altGap * 0.30f).coerceIn(0f, 0.65f))
      val sRx = 20f * pScale * shadowScale
      val sRy = 10f * pScale * shadowScale
      drawOval(
        color = Color.Black.copy(alpha = 0.42f * shadowScale),
        topLeft = Offset(groundPt.x - sRx, groundPt.y - sRy),
        size = Size(sRx * 2f, sRy * 2f),
      )
      if (altGap > 0.12f) {
        val tetherCol = if (sim.isFlying) Color(0xFFFFD54F) else Color(0xFF80D8FF)
        drawLine(
          color = tetherCol.copy(alpha = 0.35f),
          start = groundPt,
          end = pCenter,
          strokeWidth = 1.6f * pScale,
          pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
        )
      }
    }
  }

  // Free Flight Celestial Thruster Rings & Hover Aura
  if (sim.isFlying && !isFirstPerson) {
    val flyCol = if (sim.isSpiritForm) Color(0xFF00E5FF) else Color(0xFFFFD54F)
    val ringR = (22f + pulse * 5f) * pScale
    drawOval(
      color = flyCol.copy(alpha = 0.25f + pulse * 0.15f),
      topLeft = Offset(pCenter.x - ringR, pCenter.y + 12f * pScale - ringR * 0.45f),
      size = Size(ringR * 2f, ringR * 0.90f),
    )
    drawOval(
      color = flyCol,
      topLeft = Offset(pCenter.x - ringR, pCenter.y + 12f * pScale - ringR * 0.45f),
      size = Size(ringR * 2f, ringR * 0.90f),
      style = Stroke(width = 2.4f * pScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
    )
    val wingSpan = (36f + pulse * 4f) * pScale
    val wingH = 18f * pScale
    drawLine(flyCol, Offset(pCenter.x - 6f * pScale, pCenter.y - 10f * pScale), Offset(pCenter.x - wingSpan, pCenter.y - wingH), strokeWidth = 3f * pScale, cap = StrokeCap.Round)
    drawLine(flyCol, Offset(pCenter.x + 6f * pScale, pCenter.y - 10f * pScale), Offset(pCenter.x + wingSpan, pCenter.y - wingH), strokeWidth = 3f * pScale, cap = StrokeCap.Round)
  }

  // Glider Aerodynamic Swept Wings
  if (sim.isGliding && !isFirstPerson) {
    val glideCol = Color(0xFF80D8FF)
    val gSpan = 40f * pScale
    drawLine(glideCol, Offset(pCenter.x - 8f * pScale, pCenter.y - 14f * pScale), Offset(pCenter.x - gSpan, pCenter.y - 4f * pScale), strokeWidth = 3.5f * pScale, cap = StrokeCap.Round)
    drawLine(glideCol, Offset(pCenter.x + 8f * pScale, pCenter.y - 14f * pScale), Offset(pCenter.x + gSpan, pCenter.y - 4f * pScale), strokeWidth = 3.5f * pScale, cap = StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.85f), Offset(pCenter.x - gSpan * 0.65f, pCenter.y - 8f * pScale), Offset(pCenter.x + gSpan * 0.65f, pCenter.y - 8f * pScale), strokeWidth = 1.8f * pScale)
  }

  // Astral Spirit Form Translucent Resonant Aura
  if (sim.isSpiritForm && !isFirstPerson) {
    val sAuraCol = Color(0xFFE040FB)
    val sAuraCyan = Color(0xFF00E5FF)
    val aRad = (32f + pulse * 8f) * pScale
    drawOval(
      color = sAuraCol.copy(alpha = 0.22f + pulse * 0.12f),
      topLeft = Offset(pCenter.x - aRad, pCenter.y - aRad * 0.75f),
      size = Size(aRad * 2f, aRad * 1.5f),
    )
    drawOval(
      color = sAuraCyan.copy(alpha = 0.75f),
      topLeft = Offset(pCenter.x - aRad, pCenter.y - aRad * 0.75f),
      size = Size(aRad * 2f, aRad * 1.5f),
      style = Stroke(width = 2.4f * pScale, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))),
    )
  }

  // Fortress Aegis Bubble Dome
  if (sim.hudAegisDomeActive && !isFirstPerson) {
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
      if (isBehindFirstPersonCamera(ox, oy, camX, camY)) continue
      val oPt = world3dToScreen(ox, oy, sim.playerZ + 0.06f, camX, camY, w, h)
      val oScale = perspectiveScaleForWorld(ox, oy, camX, camY, w, h)
      val orbCol = if (k % 2 == 0) Color(0xFF38BDF8) else Color(0xFFFFD54F)
      if (glowOn) drawCircle(orbCol.copy(alpha = 0.28f + pulse * 0.16f), radius = 13f * oScale, center = oPt)
      drawCircle(Color(0xFF0B1626), radius = 6.5f * oScale, center = oPt)
      drawCircle(orbCol, radius = 6.5f * oScale, center = oPt, style = Stroke(width = 2.4f * oScale))
      drawCircle(Color.White, radius = 2.4f * oScale, center = oPt)
    }
  }

  // Dead Ops Arcade Wingman Companion Drone
  if (sim.wingmanLevel > 0 && !isBehindFirstPersonCamera(sim.wingmanX, sim.wingmanY, camX, camY)) {
    val wPt = world3dToScreen(sim.wingmanX, sim.wingmanY, sim.playerZ + 0.12f, camX, camY, w, h)
    val wScale = perspectiveScaleForWorld(sim.wingmanX, sim.wingmanY, camX, camY, w, h)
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
  val isFirstPerson = activeCameraPerspective == CameraPerspective.FIRST_PERSON
  val playerPt = if (isFirstPerson) Offset(w * 0.5f, h * 0.88f) else world3dToScreen(sim.playerX, sim.playerY, sim.playerZ, camX, camY, w, h)

  for (ci in 0 until sim.activeHealingCats.size) {
    val cat = sim.activeHealingCats.getOrNull(ci) ?: continue
    if (isBehindFirstPersonCamera(cat.x, cat.y, camX, camY)) continue
    val cp = world3dToScreen(cat.x, cat.y, sim.playerZ, camX, camY, w, h)
    val cScale = perspectiveScaleForWorld(cat.x, cat.y, camX, camY, w, h)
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
        end = if (isFirstPerson) playerPt else Offset(playerPt.x, playerPt.y - 24f * cScale),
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

    // Floating Healing Cross Halo above Tom, Tom's Twin, Orange Zeena, Felix & Jeffery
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
  val isFirstPerson = activeCameraPerspective == CameraPerspective.FIRST_PERSON
  val playerPt = if (isFirstPerson) Offset(w * 0.5f, h * 0.88f) else world3dToScreen(sim.playerX, sim.playerY, sim.playerZ, camX, camY, w, h)

  for (di in 0 until sim.activeDogCompanions.size) {
    val dog = sim.activeDogCompanions.getOrNull(di) ?: continue
    if (isBehindFirstPersonCamera(dog.x, dog.y, camX, camY)) continue
    val dp = world3dToScreen(dog.x, dog.y, sim.playerZ, camX, camY, w, h)
    val dScale = perspectiveScaleForWorld(dog.x, dog.y, camX, camY, w, h)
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
        end = if (isFirstPerson) playerPt else Offset(playerPt.x, playerPt.y - 22f * dScale),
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
  if (sim.isUnderground) return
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
  val vScale = perspectiveScaleForWorld(worldX, worldY, camX, camY, w, h) * 1.45f
  val vCol = Color(veh.accentHex)
  val ang = facingAngle
  val fDir = worldVecToScreenDelta(ang, PERSP_Y_FORESHORTEN)
  val sDir = worldVecToScreenDelta(ang + PI.toFloat() * 0.5f, PERSP_Y_FORESHORTEN)
  val fx = fDir.x
  val fy = fDir.y
  val sx = sDir.x
  val sy = sDir.y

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

  val aimDir = worldVecToScreenDelta(atan2(aimY, aimX), PERSP_Y_FORESHORTEN)
  val dirX = aimDir.x
  val dirY = aimDir.y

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
    val s = perspectiveScaleForWorld(av.x, av.y, camX, camY, w, h) * 1.32f
    val ang = av.facingAngle
    val fDir = worldVecToScreenDelta(ang, PERSP_Y_FORESHORTEN)
    val sDir = worldVecToScreenDelta(ang + PI.toFloat() * 0.5f, PERSP_Y_FORESHORTEN)
    val fx = fDir.x
    val fy = fDir.y
    val sx = sDir.x
    val sy = sDir.y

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
      val railSegA = clipSegmentToNearPlane(wx0 - nx * railHalf, wy0 - ny * railHalf, wx1 - nx * railHalf, wy1 - ny * railHalf, camX, camY)
      val railSegB = clipSegmentToNearPlane(wx0 + nx * railHalf, wy0 + ny * railHalf, wx1 + nx * railHalf, wy1 + ny * railHalf, camX, camY)
      if (railSegA != null) {
        val a0 = worldToPerspectiveScreen(railSegA.first.x, railSegA.first.y, camX, camY, w, h)
        val a1 = worldToPerspectiveScreen(railSegA.second.x, railSegA.second.y, camX, camY, w, h)
        if (tu.kind == ArenaTransitKind.ARMORED_BUS) {
          drawLine(tu.accentColor.copy(alpha = 0.28f), a0, a1, strokeWidth = 2f * resScale)
        } else {
          drawLine(Color(0xFF90A4AE), a0, a1, strokeWidth = 2.6f * resScale)
        }
      }
      if (railSegB != null) {
        val b0 = worldToPerspectiveScreen(railSegB.first.x, railSegB.first.y, camX, camY, w, h)
        val b1 = worldToPerspectiveScreen(railSegB.second.x, railSegB.second.y, camX, camY, w, h)
        if (tu.kind == ArenaTransitKind.ARMORED_BUS) {
          drawLine(tu.accentColor.copy(alpha = 0.28f), b0, b1, strokeWidth = 2f * resScale)
        } else {
          drawLine(Color(0xFF90A4AE), b0, b1, strokeWidth = 2.6f * resScale)
        }
      }
      if (tu.kind != ArenaTransitKind.ARMORED_BUS) {
        clipSegmentToNearPlane(wx0 - nx * railHalf, wy0 - ny * railHalf, wx0 + nx * railHalf, wy0 + ny * railHalf, camX, camY)?.let { (t0, t1) ->
          drawLine(
            Color(0xFF5D4037),
            worldToPerspectiveScreen(t0.x, t0.y, camX, camY, w, h),
            worldToPerspectiveScreen(t1.x, t1.y, camX, camY, w, h),
            strokeWidth = 3.0f * resScale,
          )
        }
      }
      if (tu.kind == ArenaTransitKind.STREET_TROLLEY) {
        clipSegmentToNearPlane(wx0, wy0, wx1, wy1, camX, camY)?.let { (wA, wB) ->
          val wire0 = world3dToScreen(wA.x, wA.y, 0.22f, camX, camY, w, h)
          val wire1 = world3dToScreen(wB.x, wB.y, 0.22f, camX, camY, w, h)
          drawLine(Color(0xFFFFD54F).copy(alpha = 0.55f), wire0, wire1, strokeWidth = 1.6f * resScale)
        }
      }
    }

    // 2. Draw moving multi-car Train / Tram / Trolley / Bus body
    val ux = tu.currentX()
    val uy = tu.currentY()
    if (isBehindFirstPersonCamera(ux, uy, camX, camY, margin = -0.2f)) continue
    val uc = worldToPerspectiveScreen(ux, uy, camX, camY, w, h)
    if (uc.x < -260f || uc.x > w + 260f || uc.y < -260f || uc.y > h + 260f) continue
    val vScale = perspectiveScaleForWorld(ux, uy, camX, camY, w, h) * 1.48f
    val ang = tu.headingAngle()
    val fDir = worldVecToScreenDelta(ang, PERSP_Y_FORESHORTEN)
    val sDir = worldVecToScreenDelta(ang + PI.toFloat() * 0.5f, PERSP_Y_FORESHORTEN)
    val fx = fDir.x
    val fy = fDir.y
    val sx = sDir.x
    val sy = sDir.y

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
  activeWeaponId: String = "",
  activeWonder: WonderWeaponKind? = null,
  outfitId: String = "",
  camoId: String = "cyber_matte",
  opticId: String = "holo_cyan",
  muzzleId: String = "standard_muzzle",
  activeMeleeSpec: MeleeWeaponSpec? = null,
  meleeSlashColor: Color = tracerColor,
  specialEditionAccent: Color? = null,
) {
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return
  val scale = canvasDensityScale(w, h)
  val horizonY = h * activeHorizonRatio()
  val swayX = sin(sim.frameTick * 0.16f) * (if (sim.hudSprinting) 11f else 3.5f) * scale
  val swayY = abs(cos(sim.frameTick * 0.16f)) * (if (sim.hudSprinting) 8f else 2.5f) * scale
  val isFiring = sim.fireAutoTicker > 0.1f
  val recoilPx = (sim.fireAutoTicker * 2.4f).coerceIn(0f, 22f) * scale

  // 0. Special Edition Perimeter Aura & Foreground Melee Swing helper
  val meleeThreshold = (activeMeleeSpec?.swingCadenceTicks ?: 28f) * 0.45f
  val isMeleeSwinging = activeMeleeSpec != null && sim.meleeCd > meleeThreshold
  val meleeSwingProgress = if (isMeleeSwinging && activeMeleeSpec != null) {
    val maxCd = activeMeleeSpec.swingCadenceTicks.coerceAtLeast(10f)
    ((maxCd - sim.meleeCd) / (maxCd - meleeThreshold).coerceAtLeast(1f)).coerceIn(0f, 1f)
  } else 0f

  fun drawSpecialEditionAndMeleeOverlay() {
    if (specialEditionAccent != null) {
      val edAlpha = 0.28f + pulse * 0.22f
      drawRoundRect(
        color = specialEditionAccent.copy(alpha = edAlpha),
        topLeft = Offset(10f * scale, 10f * scale),
        size = Size(w - 20f * scale, h - 20f * scale),
        cornerRadius = CornerRadius(14f * scale, 14f * scale),
        style = Stroke(width = 2.4f * scale),
      )
      drawCircle(
        color = specialEditionAccent.copy(alpha = 0.14f + pulse * 0.10f),
        radius = 48f * scale,
        center = Offset(w * 0.5f, h * 0.92f),
      )
    }
    if (isMeleeSwinging && activeMeleeSpec != null) {
      val sx = w * (0.20f + meleeSwingProgress * 0.60f)
      val sy = h * (0.68f - sin(meleeSwingProgress * PI.toFloat()) * 0.26f)
      val hilt = Offset(sx - 58f * scale, sy + 64f * scale)
      val tip = Offset(sx + 68f * scale, sy - 64f * scale)
      val slashArc = Path().apply {
        moveTo(w * 0.14f, h * 0.72f)
        quadraticTo(w * 0.5f, h * 0.24f, w * 0.88f, h * 0.58f)
      }
      drawPath(slashArc, color = meleeSlashColor.copy(alpha = 0.58f), style = Stroke(width = 16f * scale, cap = StrokeCap.Round))
      drawPath(slashArc, color = Color.White.copy(alpha = 0.92f), style = Stroke(width = 5f * scale, cap = StrokeCap.Round))
      when (activeMeleeSpec.archetypeTag) {
        "knuckles" -> {
          val fistCenter = Offset(sx + 16f * scale, sy - 10f * scale)
          drawCircle(Color(0xFFFFB300), radius = 26f * scale, center = fistCenter)
          drawCircle(meleeSlashColor, radius = 34f * scale, center = fistCenter, style = Stroke(width = 4.2f * scale))
          drawCircle(Color.White, radius = 12f * scale, center = fistCenter)
        }
        "claws" -> {
          for (c in -1..1) {
            val off = c * 15f * scale
            drawLine(Color(0xFF1A1A24), Offset(hilt.x + off, hilt.y + off * 0.5f), Offset(tip.x + off, tip.y + off * 0.5f), strokeWidth = 8.5f * scale, cap = StrokeCap.Round)
            drawLine(meleeSlashColor, Offset(hilt.x + off, hilt.y + off * 0.5f), Offset(tip.x + off, tip.y + off * 0.5f), strokeWidth = 3.8f * scale, cap = StrokeCap.Round)
          }
        }
        "axe" -> {
          drawLine(Color(0xFF6D4C41), hilt, tip, strokeWidth = 10f * scale, cap = StrokeCap.Round)
          val axeHead = Path().apply {
            moveTo(tip.x - 16f * scale, tip.y - 28f * scale)
            lineTo(tip.x + 26f * scale, tip.y - 6f * scale)
            lineTo(tip.x + 12f * scale, tip.y + 32f * scale)
            close()
          }
          drawPath(axeHead, color = Color(0xFF455A64))
          drawPath(axeHead, color = meleeSlashColor, style = Stroke(width = 4.5f * scale))
        }
        "chains" -> {
          drawLine(Color(0xFFCFD8DC), hilt, tip, strokeWidth = 6f * scale, cap = StrokeCap.Round)
          drawLine(meleeSlashColor, Offset(tip.x - 18f * scale, tip.y - 18f * scale), Offset(tip.x + 28f * scale, tip.y + 10f * scale), strokeWidth = 12f * scale, cap = StrokeCap.Round)
          drawLine(Color.White, tip, Offset(tip.x + 28f * scale, tip.y + 10f * scale), strokeWidth = 3.5f * scale, cap = StrokeCap.Round)
        }
        "amp" -> {
          drawLine(Color(0xFF37474F), hilt, tip, strokeWidth = 9f * scale, cap = StrokeCap.Round)
          drawLine(meleeSlashColor, tip, Offset(tip.x + 22f * scale, tip.y - 18f * scale), strokeWidth = 5.5f * scale, cap = StrokeCap.Round)
          drawLine(meleeSlashColor, tip, Offset(tip.x + 16f * scale, tip.y + 22f * scale), strokeWidth = 5.5f * scale, cap = StrokeCap.Round)
          drawCircle(Color.White, radius = 8f * scale, center = tip)
        }
        "wrench" -> {
          drawLine(Color(0xFF90A4AE), hilt, tip, strokeWidth = 11f * scale, cap = StrokeCap.Round)
          drawCircle(meleeSlashColor, radius = 16f * scale, center = tip, style = Stroke(width = 5f * scale))
          drawCircle(Color(0xFF00E676), radius = 7f * scale, center = tip)
        }
        else -> {
          drawLine(Color(0xFF263238), hilt, tip, strokeWidth = 12f * scale, cap = StrokeCap.Round)
          drawLine(meleeSlashColor, hilt, tip, strokeWidth = 7f * scale, cap = StrokeCap.Round)
          drawLine(Color.White, hilt, tip, strokeWidth = 2.6f * scale, cap = StrokeCap.Round)
        }
      }
    }
  }

  // 1. Tactical HUD Visor Perimeter Overlay
  val visorAlpha = 0.28f + pulse * 0.10f
  val cornerArm = 48f * scale
  val visorCol = visorColor.copy(alpha = visorAlpha)
  // Top-Left bracket
  drawLine(visorCol, Offset(16f * scale, 16f * scale), Offset(16f * scale + cornerArm, 16f * scale), strokeWidth = 2.6f * scale)
  drawLine(visorCol, Offset(16f * scale, 16f * scale), Offset(16f * scale, 16f * scale + cornerArm * 0.65f), strokeWidth = 2.6f * scale)
  // Top-Right bracket
  drawLine(visorCol, Offset(w - 16f * scale, 16f * scale), Offset(w - 16f * scale - cornerArm, 16f * scale), strokeWidth = 2.6f * scale)
  drawLine(visorCol, Offset(w - 16f * scale, 16f * scale), Offset(w - 16f * scale, 16f * scale + cornerArm * 0.65f), strokeWidth = 2.6f * scale)
  // Bottom-Left bracket
  drawLine(visorCol, Offset(16f * scale, h - 22f * scale), Offset(16f * scale + cornerArm * 0.75f, h - 22f * scale), strokeWidth = 2.2f * scale)
  // Bottom-Right bracket
  drawLine(visorCol, Offset(w - 16f * scale, h - 22f * scale), Offset(w - 16f * scale - cornerArm * 0.75f, h - 22f * scale), strokeWidth = 2.2f * scale)

  // 2. Tactical Horizon Crosshair
  val cx = w * 0.5f
  val cy = (horizonY + (h - horizonY) * 0.34f).coerceIn(h * 0.28f, h * 0.62f)
  val spreadGap = (9f + recoilPx * 0.55f) * scale
  val reticleArm = 11f * scale
  val reticleCol = tracerColor.copy(alpha = 0.92f)
  drawLine(reticleCol, Offset(cx - spreadGap - reticleArm, cy), Offset(cx - spreadGap, cy), strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
  drawLine(reticleCol, Offset(cx + spreadGap, cy), Offset(cx + spreadGap + reticleArm, cy), strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
  drawLine(reticleCol, Offset(cx, cy - spreadGap - reticleArm), Offset(cx, cy - spreadGap), strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
  drawLine(reticleCol, Offset(cx, cy + spreadGap), Offset(cx, cy + spreadGap + reticleArm), strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
  drawCircle(Color.White, radius = 2.2f * scale, center = Offset(cx, cy))
  if (isFiring) {
    drawCircle(tracerColor.copy(alpha = 0.35f), radius = spreadGap + reticleArm, center = Offset(cx, cy), style = Stroke(width = 1.6f * scale))
  }

  // 3. Archetype Classification
  val isDoom = outfitId.contains("doom") || outfitId.contains("doomsday")
  val isSammy = outfitId.contains("sammy") || activeWeaponId.contains("guitar")
  val isNana = outfitId.contains("nana") || activeWeaponId.contains("palette")
  val isRayGun = activeWonder == WonderWeaponKind.RAY_GUN_MK1 ||
    activeWonder == WonderWeaponKind.RAY_GUN_MK2 ||
    activeWonder == WonderWeaponKind.RAY_NOVA_MK3 ||
    activeWonder == WonderWeaponKind.RAY_SPHERE_OVERDRIVE ||
    activeWeaponId.contains("ray")
  val isThunderWonder = activeWonder == WonderWeaponKind.THUNDERGUN ||
    activeWonder == WonderWeaponKind.LIBERTY_WUNDERWAFFE ||
    activeWonder == WonderWeaponKind.GATE_HORIZON_CANNON ||
    activeWonder == WonderWeaponKind.PARALYZER_PETRIFIER ||
    activeWonder == WonderWeaponKind.APOTHICON_SERVANT
  val isMeleeBlade = activeWonder == WonderWeaponKind.SWORD_CRUCIBLE_BLADE ||
    activeWonder == WonderWeaponKind.SWORD_APOTHICON ||
    activeWonder == WonderWeaponKind.SWORD_KEEPER ||
    activeWonder == WonderWeaponKind.SWORD_FULGOR_RUNIC ||
    activeWonder == WonderWeaponKind.SWORD_KYBER_DUAL ||
    activeWonder == WonderWeaponKind.STARBLADE_BOOMERANG ||
    activeWeaponId == "wpn_starblade_lancer" ||
    activeWeaponId.contains("sword") ||
    activeWeaponId.contains("blade")
  val isShotgun = activeWeaponId == "wpn_plasma_scatter" ||
    activeWeaponId == "wpn_crucible_cannon" ||
    activeWonder == WonderWeaponKind.BLUNDERGAT ||
    activeWonder == WonderWeaponKind.CRUCIBLE_BFG

  // 4. Material Themes for Sleeves & Hands
  val sleeveBaseColor = when {
    isDoom -> Color(0xFF263238)
    isSammy -> Color(0xFF1E293B)
    isNana -> Color(0xFFECEFF1)
    else -> Color(0xFF101726)
  }
  val armorTrimColor = when {
    isDoom -> Color(0xFF00E676)
    isSammy -> Color(0xFFFF5722)
    isNana -> Color(0xFFFFD54F)
    else -> primaryColor
  }
  val gloveSkinColor = when {
    isDoom -> Color(0xFF90A4AE) // Latverian titanium plating
    isSammy -> Color(0xFFD7CCC8) // Real human skin
    isNana -> Color(0xFFF5EBE0) // Studio artist skin tone
    else -> Color(0xFF1A2332) // Tactical combat glove weave
  }
  val knuckleColor = when {
    isDoom -> Color(0xFFFFD54F) // Gold rivets on titanium
    isSammy -> Color(0xFFBCAAA4) // Knuckle joints
    isNana -> Color(0xFFFFD54F) // Golden jewelry ring accents
    else -> secondaryColor // Reinforced armored knuckle plates
  }

  // --- SPECIALIZED VIEWMODEL RENDERING ---

  if (isDoom) {
    // ==========================================
    // DOCTOR DOOM / AVENGERS DOOMSDAY GAUNTLETS & SCEPTER
    // ==========================================
    val sigilCenter = Offset(w * 0.28f + swayX * 0.8f, h * 0.65f + swayY)
    val sigilRadius = (68f + pulse * 8f) * scale

    // Left Arm & Raised Arcane Palm
    val lSleevePath = Path().apply {
      moveTo(w * 0.08f + swayX, h + 20f)
      lineTo(sigilCenter.x - 38f * scale, sigilCenter.y + 60f * scale)
      lineTo(sigilCenter.x - 12f * scale, sigilCenter.y + 68f * scale)
      lineTo(w * 0.24f + swayX, h + 20f)
      close()
    }
    drawPath(lSleevePath, color = sleeveBaseColor)
    drawPath(lSleevePath, color = armorTrimColor, style = Stroke(width = 3.2f * scale))
    // Left Titanium Hand & Articulated Fingers
    drawCircle(gloveSkinColor, radius = 18f * scale, center = Offset(sigilCenter.x - 22f * scale, sigilCenter.y + 36f * scale))
    // 5 Articulated Titanium Finger Phalanxes
    for (fIdx in 0..4) {
      val fAngle = -0.7f + fIdx * 0.35f
      val fBase = Offset(sigilCenter.x - 22f * scale + cos(fAngle) * 16f * scale, sigilCenter.y + 36f * scale + sin(fAngle) * 16f * scale)
      val fTip = Offset(sigilCenter.x - 22f * scale + cos(fAngle) * 36f * scale, sigilCenter.y + 36f * scale + sin(fAngle) * 36f * scale)
      drawLine(gloveSkinColor, fBase, fTip, strokeWidth = 5.2f * scale, cap = StrokeCap.Round)
      drawLine(armorTrimColor, fBase, fTip, strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
      drawCircle(knuckleColor, radius = 3.2f * scale, center = fTip)
    }

    // Rotating Latverian Arcane Magic Sigil Mandala
    val rot = sim.frameTick * 0.024f
    drawCircle(Color(0xFF00E676).copy(alpha = 0.22f + pulse * 0.12f), radius = sigilRadius, center = sigilCenter)
    drawCircle(Color(0xFF00E676), radius = sigilRadius, center = sigilCenter, style = Stroke(width = 2.4f * scale))
    drawCircle(Color(0xFF69F0AE), radius = sigilRadius * 0.65f, center = sigilCenter, style = Stroke(width = 1.8f * scale))
    for (ptIdx in 0..7) {
      val a1 = rot + ptIdx * (PI.toFloat() / 4f)
      val a2 = rot + (ptIdx + 3) * (PI.toFloat() / 4f)
      drawLine(
        color = Color(0xFF00E676).copy(alpha = 0.85f),
        start = Offset(sigilCenter.x + cos(a1) * sigilRadius, sigilCenter.y + sin(a1) * sigilRadius),
        end = Offset(sigilCenter.x + cos(a2) * sigilRadius, sigilCenter.y + sin(a2) * sigilRadius),
        strokeWidth = 1.8f * scale,
      )
    }
    drawCircle(Color.White, radius = 7f * scale, center = sigilCenter)

    // Right Arm & Titanium Doom Scepter
    val rWrist = Offset(w * 0.72f + swayX * 0.8f, h * 0.74f + swayY + recoilPx * 0.6f)
    val scepterOrb = Offset(w * 0.62f + swayX * 0.5f, h * 0.44f + swayY + recoilPx)
    // Right Forearm Sleeve
    val rSleeve = Path().apply {
      moveTo(rWrist.x - 24f * scale, rWrist.y + 24f * scale)
      lineTo(rWrist.x + 28f * scale, rWrist.y + 12f * scale)
      lineTo(w * 0.96f + swayX, h + 20f)
      lineTo(w * 0.68f + swayX, h + 20f)
      close()
    }
    drawPath(rSleeve, color = sleeveBaseColor)
    drawPath(rSleeve, color = armorTrimColor, style = Stroke(width = 3.2f * scale))
    // Scepter Staff Shaft
    drawLine(Color(0xFF263238), rWrist, scepterOrb, strokeWidth = 9f * scale, cap = StrokeCap.Round)
    drawLine(Color(0xFFB0BEC5), rWrist, scepterOrb, strokeWidth = 4.8f * scale, cap = StrokeCap.Round)
    drawLine(armorTrimColor, rWrist, scepterOrb, strokeWidth = 2.2f * scale, cap = StrokeCap.Round)
    // Scepter Head Filigree Claw
    drawCircle(Color(0xFFFFD54F), radius = 14f * scale, center = scepterOrb, style = Stroke(width = 3.6f * scale))
    // Swirling Emerald Dark-Matter Energy Core
    drawCircle(Color(0xFF00E676).copy(alpha = 0.35f + pulse * 0.20f), radius = 26f * scale, center = scepterOrb)
    drawCircle(Color(0xFF00C853), radius = 16f * scale, center = scepterOrb)
    drawCircle(Color(0xFFB9F6CA), radius = 7f * scale, center = scepterOrb)
    // Right Hand Clasped Around Scepter (Fingers & Knuckles)
    drawCircle(gloveSkinColor, radius = 16f * scale, center = rWrist)
    for (fIdx in 0..3) {
      val fy = rWrist.y - 12f * scale + fIdx * 8f * scale
      drawLine(gloveSkinColor, Offset(rWrist.x - 14f * scale, fy), Offset(rWrist.x + 12f * scale, fy - 3f * scale), strokeWidth = 5.2f * scale, cap = StrokeCap.Round)
      drawCircle(knuckleColor, radius = 2.8f * scale, center = Offset(rWrist.x - 10f * scale, fy))
    }
    // Firing Lightning Arcs
    if (isFiring) {
      for (arc in 0..2) {
        val midArc = Offset((scepterOrb.x + cx) * 0.5f + (arc - 1) * 22f * scale, (scepterOrb.y + cy) * 0.5f - 14f * scale)
        drawLine(Color(0xFF69F0AE), scepterOrb, midArc, strokeWidth = 3.4f * scale, cap = StrokeCap.Round)
        drawLine(Color(0xFF00E676), midArc, Offset(cx, cy), strokeWidth = 2.6f * scale, cap = StrokeCap.Round)
      }
    }
    drawSpecialEditionAndMeleeOverlay()
    return
  }

  if (isSammy) {
    // ==========================================
    // SAMMY MUSICK'S SONIC RHYTHM GUITAR & AMP BLASTER
    // ==========================================
    val guitarHead = Offset(w * 0.18f + swayX * 0.8f, h * 0.56f + swayY + recoilPx * 0.4f)
    val soundhole = Offset(w * 0.60f + swayX * 0.6f, h * 0.76f + swayY + recoilPx * 0.8f)
    val bridgePos = Offset(w * 0.74f + swayX * 0.6f, h * 0.86f + swayY + recoilPx)

    // Left Arm (Rolled Sleeve & Wristband) & Fretboard Grip
    val lSleeve = Path().apply {
      moveTo(w * 0.08f + swayX, h + 20f)
      lineTo(guitarHead.x + 22f * scale, guitarHead.y + 44f * scale)
      lineTo(guitarHead.x + 48f * scale, guitarHead.y + 54f * scale)
      lineTo(w * 0.26f + swayX, h + 20f)
      close()
    }
    drawPath(lSleeve, color = sleeveBaseColor)
    // Athletic Sweatband
    drawCircle(armorTrimColor, radius = 14f * scale, center = Offset(guitarHead.x + 35f * scale, guitarHead.y + 49f * scale))

    // Acoustic Guitar Neck & Fretboard
    drawLine(Color(0xFF3E2723), guitarHead, soundhole, strokeWidth = 18f * scale, cap = StrokeCap.Round)
    drawLine(Color(0xFF5D4037), guitarHead, soundhole, strokeWidth = 14f * scale, cap = StrokeCap.Round)
    // Nickel Silver Frets & Inlay Dots
    for (fr in 1..6) {
      val t = fr / 7.5f
      val fx = guitarHead.x + (soundhole.x - guitarHead.x) * t
      val fy = guitarHead.y + (soundhole.y - guitarHead.y) * t
      drawLine(Color(0xFFCFD8DC), Offset(fx - 6f * scale, fy - 6f * scale), Offset(fx + 6f * scale, fy + 6f * scale), strokeWidth = 2.2f * scale)
      if (fr % 2 == 1) drawCircle(Color.White, radius = 2f * scale, center = Offset(fx, fy))
    }

    // Left Hand Fingers Clamping Frets
    val lHandCenter = Offset(guitarHead.x + 40f * scale, guitarHead.y + 36f * scale)
    drawCircle(gloveSkinColor, radius = 15f * scale, center = lHandCenter)
    // 4 Articulated Fretting Fingers curled over fretboard
    for (f in 0..3) {
      val fingerX = lHandCenter.x - 8f * scale + f * 7f * scale
      val fingerY = lHandCenter.y - 10f * scale
      drawLine(gloveSkinColor, Offset(fingerX, fingerY + 12f * scale), Offset(fingerX - 2f * scale, fingerY), strokeWidth = 5f * scale, cap = StrokeCap.Round)
      drawCircle(knuckleColor, radius = 2.5f * scale, center = Offset(fingerX - 2f * scale, fingerY))
    }
    // Thumb resting behind neck
    drawLine(gloveSkinColor, lHandCenter, Offset(lHandCenter.x + 6f * scale, lHandCenter.y + 16f * scale), strokeWidth = 6f * scale, cap = StrokeCap.Round)

    // Sunburst Acoustic Guitar Body & Soundboard
    val bodyPath = Path().apply {
      moveTo(soundhole.x - 42f * scale, soundhole.y - 36f * scale)
      cubicTo(
        soundhole.x - 58f * scale, soundhole.y - 18f * scale,
        soundhole.x - 62f * scale, soundhole.y + 38f * scale,
        soundhole.x - 22f * scale, soundhole.y + 70f * scale,
      )
      lineTo(bridgePos.x + 36f * scale, bridgePos.y + 30f * scale)
      lineTo(bridgePos.x + 62f * scale, bridgePos.y - 20f * scale)
      cubicTo(
        soundhole.x + 36f * scale, soundhole.y - 48f * scale,
        soundhole.x - 12f * scale, soundhole.y - 56f * scale,
        soundhole.x - 42f * scale, soundhole.y - 36f * scale,
      )
      close()
    }
    drawPath(bodyPath, color = Color(0xFF3E2723))
    drawPath(bodyPath, color = Color(0xFFD84315).copy(alpha = 0.85f))
    drawPath(bodyPath, color = Color(0xFFFFD54F), style = Stroke(width = 2.6f * scale))

    // Glowing Soundhole & Musical Amplifier Core
    drawCircle(Color(0xFF212121), radius = 22f * scale, center = soundhole)
    drawCircle(armorTrimColor, radius = 22f * scale, center = soundhole, style = Stroke(width = 3.2f * scale))
    drawCircle(Color(0xFFFFD54F).copy(alpha = 0.45f + pulse * 0.25f), radius = 14f * scale, center = soundhole)

    // 6 Neon Acoustic Strings Spanning to Bridge
    for (str in 0..5) {
      val syOff = (str - 2.5f) * 3.4f * scale
      val strCol = if (str % 2 == 0) Color(0xFF00E5FF) else Color(0xFFFFD54F)
      drawLine(strCol, Offset(guitarHead.x, guitarHead.y + syOff * 0.6f), Offset(bridgePos.x, bridgePos.y + syOff), strokeWidth = 1.6f * scale)
    }

    // Right Picking Hand
    val rHandPos = Offset(soundhole.x + 18f * scale, soundhole.y + 8f * scale)
    val rSleevePath = Path().apply {
      moveTo(rHandPos.x + 16f * scale, rHandPos.y + 12f * scale)
      lineTo(w * 0.98f + swayX, h + 20f)
      lineTo(w * 0.72f + swayX, h + 20f)
      lineTo(rHandPos.x - 16f * scale, rHandPos.y + 24f * scale)
      close()
    }
    drawPath(rSleevePath, color = sleeveBaseColor)
    drawCircle(gloveSkinColor, radius = 17f * scale, center = rHandPos)
    // Picking fingers & thumb
    drawLine(gloveSkinColor, rHandPos, Offset(soundhole.x + 4f * scale, soundhole.y - 2f * scale), strokeWidth = 5.2f * scale, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFFD54F), radius = 4f * scale, center = Offset(soundhole.x + 4f * scale, soundhole.y - 2f * scale))

    // Firing Concentric Acoustic Rhythm Shockwave Rings
    if (isFiring) {
      for (ring in 1..3) {
        val rRadius = (ring * 24f + sim.fireAutoTicker * 18f) * scale
        drawCircle(Color(0xFFFFD54F).copy(alpha = 0.55f / ring), radius = rRadius, center = soundhole, style = Stroke(width = 3.2f * scale))
      }
    }
    drawSpecialEditionAndMeleeOverlay()
    return
  }

  if (isNana) {
    // ==========================================
    // NANA ROSS'S HEIRLOOM ARTIST PALETTE & CELESTIAL BRUSH
    // ==========================================
    val paletteCenter = Offset(w * 0.29f + swayX * 0.8f, h * 0.74f + swayY)
    val brushTip = Offset(w * 0.62f + swayX * 0.6f, h * 0.54f + swayY + recoilPx)
    val brushGrip = Offset(w * 0.74f + swayX * 0.7f, h * 0.78f + swayY + recoilPx * 0.6f)

    // Left Arm & Golden Jewelry Watch
    val lSleeve = Path().apply {
      moveTo(w * 0.08f + swayX, h + 20f)
      lineTo(paletteCenter.x - 32f * scale, paletteCenter.y + 42f * scale)
      lineTo(paletteCenter.x + 12f * scale, paletteCenter.y + 54f * scale)
      lineTo(w * 0.26f + swayX, h + 20f)
      close()
    }
    drawPath(lSleeve, color = sleeveBaseColor)
    drawCircle(Color(0xFFFFD54F), radius = 11f * scale, center = Offset(paletteCenter.x - 12f * scale, paletteCenter.y + 46f * scale))

    // Birch Artist Palette
    val palW = 86f * scale
    val palH = 58f * scale
    val palRect = Rect(paletteCenter.x - palW * 0.5f, paletteCenter.y - palH * 0.5f, paletteCenter.x + palW * 0.5f, paletteCenter.y + palH * 0.5f)
    drawRoundRect(color = Color(0xFFD7CCC8), topLeft = palRect.topLeft, size = palRect.size, cornerRadius = CornerRadius(28f * scale, 28f * scale))
    drawRoundRect(color = Color(0xFFBCAAA4), topLeft = palRect.topLeft, size = palRect.size, cornerRadius = CornerRadius(28f * scale, 28f * scale), style = Stroke(width = 2.8f * scale))
    // Palette Thumb Hole
    drawCircle(Color(0xFF8D6E63), radius = 9f * scale, center = Offset(paletteCenter.x - palW * 0.28f, paletteCenter.y + palH * 0.12f))

    // 5 Glowing Celestial Pigment Pods
    val pigments = listOf(
      Color(0xFFE040FB), // Nebula Violet
      Color(0xFFFFD54F), // Solar Gold
      Color(0xFF00E5FF), // Aurora Teal
      Color(0xFF00E676), // Verdant Emerald
      Color(0xFFFF1744), // Radiant Ruby
    )
    for (pIdx in pigments.indices) {
      val a = -1.2f + pIdx * 0.58f
      val px = paletteCenter.x + cos(a) * (palW * 0.38f)
      val py = paletteCenter.y + sin(a) * (palH * 0.38f)
      drawCircle(pigments[pIdx], radius = 7.5f * scale, center = Offset(px, py))
      drawCircle(Color.White.copy(alpha = 0.75f), radius = 2.4f * scale, center = Offset(px - 2f * scale, py - 2f * scale))
    }

    // Left Hand Cradling Palette (Fingers Curled Underneath & Thumb Resting on Edge)
    drawCircle(gloveSkinColor, radius = 15f * scale, center = Offset(paletteCenter.x - palW * 0.25f, paletteCenter.y + palH * 0.14f))
    drawLine(gloveSkinColor, Offset(paletteCenter.x - palW * 0.32f, paletteCenter.y + palH * 0.14f), Offset(paletteCenter.x - palW * 0.18f, paletteCenter.y + palH * 0.05f), strokeWidth = 6f * scale, cap = StrokeCap.Round)

    // Right Arm Holding Golden Quill Brush
    val rSleeve = Path().apply {
      moveTo(brushGrip.x - 18f * scale, brushGrip.y + 18f * scale)
      lineTo(brushGrip.x + 28f * scale, brushGrip.y + 12f * scale)
      lineTo(w * 0.98f + swayX, h + 20f)
      lineTo(w * 0.70f + swayX, h + 20f)
      close()
    }
    drawPath(rSleeve, color = sleeveBaseColor)

    // Golden Quill Brush Handle & Filigree Ferrule
    drawLine(Color(0xFF8D6E63), brushGrip, brushTip, strokeWidth = 6.5f * scale, cap = StrokeCap.Round)
    drawLine(Color(0xFFFFD54F), brushGrip, brushTip, strokeWidth = 3.6f * scale, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFFD54F), radius = 5.2f * scale, center = brushTip)
    // Celestial Stardust Bristles
    drawLine(Color.White, brushTip, Offset(brushTip.x - 6f * scale, brushTip.y - 12f * scale), strokeWidth = 4.2f * scale, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFFD54F).copy(alpha = 0.45f + pulse * 0.25f), radius = 14f * scale, center = brushTip)

    // Right Hand Fingers Pinching Golden Ferrule
    drawCircle(gloveSkinColor, radius = 16f * scale, center = brushGrip)
    for (f in 0..2) {
      val fy = brushGrip.y - 6f * scale + f * 7f * scale
      drawLine(gloveSkinColor, Offset(brushGrip.x - 10f * scale, fy), Offset(brushGrip.x + 8f * scale, fy - 3f * scale), strokeWidth = 4.8f * scale, cap = StrokeCap.Round)
    }

    // Firing Celestial Paint Rainbow Ribbon & Sparkling Motes
    if (isFiring) {
      val ribbonPath = Path().apply {
        moveTo(brushTip.x, brushTip.y)
        cubicTo((brushTip.x + cx) * 0.5f, brushTip.y - 32f * scale, cx - 18f * scale, cy + 24f * scale, cx, cy)
      }
      drawPath(ribbonPath, color = Color(0xFFFFD54F).copy(alpha = 0.85f), style = Stroke(width = 4.2f * scale, cap = StrokeCap.Round))
      for (sp in 0..4) {
        val spT = sp / 4f
        val spX = brushTip.x + (cx - brushTip.x) * spT + sin(sim.frameTick * 0.2f + sp) * 12f * scale
        val spY = brushTip.y + (cy - brushTip.y) * spT
        drawCircle(pigments[sp], radius = 4f * scale, center = Offset(spX, spY))
      }
    }
    drawSpecialEditionAndMeleeOverlay()
    return
  }

  // ==========================================
  // SHARED HAND RENDERING (FOR FIREARMS, WONDER WEAPONS & BLADES)
  // ==========================================
  val muzzle = Offset(w * 0.61f + swayX * 0.6f, h * 0.65f + swayY + recoilPx)
  val receiverMid = Offset(w * 0.66f + swayX * 0.7f, h * 0.74f + swayY + recoilPx * 0.8f)
  val receiverRear = Offset(w * 0.76f + swayX * 0.8f, h * 0.84f + swayY + recoilPx * 0.9f)

  // 1. LEFT SUPPORT ARM & HAND (GRIPPING FORE-END / BARREL SHROUD)
  val lForearmBase = Offset(w * 0.16f + swayX, h + 20f)
  val lWrist = Offset(w * 0.36f + swayX * 0.8f, h * 0.76f + swayY + recoilPx * 0.4f)
  val lHand = Offset(w * 0.44f + swayX * 0.7f, h * 0.70f + swayY + recoilPx * 0.5f)

  // Left Forearm Sleeve & Armor Plate
  val leftArmPath = Path().apply {
    moveTo(lForearmBase.x - 22f * scale, lForearmBase.y)
    lineTo(lWrist.x - 24f * scale, lWrist.y + 12f * scale)
    lineTo(lWrist.x + 18f * scale, lWrist.y - 12f * scale)
    lineTo(lForearmBase.x + 36f * scale, lForearmBase.y)
    close()
  }
  drawPath(leftArmPath, color = sleeveBaseColor)
  drawPath(leftArmPath, color = armorTrimColor, style = Stroke(width = 2.8f * scale))
  // Left Wrist Cuff Line
  drawLine(knuckleColor, Offset(lWrist.x - 20f * scale, lWrist.y + 10f * scale), Offset(lWrist.x + 16f * scale, lWrist.y - 10f * scale), strokeWidth = 4.2f * scale, cap = StrokeCap.Round)

  // Left Palm Base
  drawCircle(gloveSkinColor, radius = 17f * scale, center = lHand)
  // Left Thumb Curled Over Barrel Shroud
  val lThumbPath = Path().apply {
    moveTo(lHand.x - 10f * scale, lHand.y + 6f * scale)
    lineTo(lHand.x - 4f * scale, lHand.y - 14f * scale)
    lineTo(lHand.x + 12f * scale, lHand.y - 18f * scale)
  }
  drawPath(lThumbPath, color = gloveSkinColor, style = Stroke(width = 6.2f * scale, cap = StrokeCap.Round))
  drawCircle(knuckleColor, radius = 3f * scale, center = Offset(lHand.x - 4f * scale, lHand.y - 14f * scale))

  // 4 Articulated Left Fingers Wrapping Around Handguard
  for (f in 0..3) {
    val fx = lHand.x + (f - 1.5f) * 7.5f * scale
    val fy = lHand.y - 2f * scale + f * 4f * scale
    // Proximal joint to distal tip
    val fingerPath = Path().apply {
      moveTo(fx - 4f * scale, fy + 12f * scale)
      lineTo(fx, fy - 6f * scale)
      lineTo(fx + 6f * scale, fy - 14f * scale)
    }
    drawPath(fingerPath, color = gloveSkinColor, style = Stroke(width = 5.2f * scale, cap = StrokeCap.Round))
    drawCircle(knuckleColor, radius = 2.6f * scale, center = Offset(fx, fy - 6f * scale))
  }

  // 2. WEAPON 3D MODELS
  if (isMeleeBlade) {
    // ==========================================
    // HELLBREAKER CRUCIBLE BLADE / STARBLADE SWORD
    // ==========================================
    val bladeHilt = Offset(w * 0.58f + swayX * 0.7f, h * 0.76f + swayY + recoilPx * 0.8f)
    val bladeTip = Offset(cx + 28f * scale + swayX * 0.4f, cy - 14f * scale - recoilPx * 1.4f)
    val guardAngle = -0.65f
    val guardLen = 32f * scale

    // Two-handed Leather Wrapped Grip
    drawLine(Color(0xFF3E2723), bladeHilt, Offset(bladeHilt.x + 24f * scale, bladeHilt.y + 42f * scale), strokeWidth = 8.5f * scale, cap = StrokeCap.Round)
    drawLine(Color(0xFFFFD54F), bladeHilt, Offset(bladeHilt.x + 24f * scale, bladeHilt.y + 42f * scale), strokeWidth = 3f * scale, cap = StrokeCap.Round)

    // Demonic / Cosmic Crossguard
    val g1 = Offset(bladeHilt.x + cos(guardAngle) * guardLen, bladeHilt.y + sin(guardAngle) * guardLen)
    val g2 = Offset(bladeHilt.x - cos(guardAngle) * guardLen, bladeHilt.y - sin(guardAngle) * guardLen)
    drawLine(Color(0xFF263238), g1, g2, strokeWidth = 10f * scale, cap = StrokeCap.Round)
    drawLine(primaryColor, g1, g2, strokeWidth = 5.2f * scale, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFF1744), radius = 6f * scale, center = bladeHilt)

    // Broadsword Blade Path
    val bladePath = Path().apply {
      moveTo(g1.x + 6f * scale, g1.y)
      lineTo(bladeTip.x, bladeTip.y)
      lineTo(g2.x, g2.y - 6f * scale)
      close()
    }
    drawPath(bladePath, color = Color(0xFF101726))
    val bladeEdgeColor = if (activeWonder == WonderWeaponKind.SWORD_CRUCIBLE_BLADE) Color(0xFFFF1744) else primaryColor
    drawPath(bladePath, color = bladeEdgeColor, style = Stroke(width = 3.6f * scale))

    // Glowing Fuller Runes & Molten Flame Aura
    drawLine(Color.White, bladeHilt, bladeTip, strokeWidth = 2.4f * scale, cap = StrokeCap.Round)
    if (glowOn) {
      drawCircle(bladeEdgeColor.copy(alpha = 0.35f + pulse * 0.20f), radius = 28f * scale, center = Offset((bladeHilt.x + bladeTip.x) * 0.5f, (bladeHilt.y + bladeTip.y) * 0.5f))
    }

    // Slash Trail when attacking
    if (isFiring) {
      val slashPath = Path().apply {
        moveTo(bladeTip.x - 64f * scale, bladeTip.y + 24f * scale)
        quadraticTo(cx, cy - 42f * scale, bladeTip.x + 48f * scale, bladeTip.y - 18f * scale)
      }
      drawPath(slashPath, color = bladeEdgeColor.copy(alpha = 0.85f), style = Stroke(width = 5.6f * scale, cap = StrokeCap.Round))
    }
  } else if (isRayGun) {
    // ==========================================
    // RAY GUN MK1 / MK2 / MK3 ALIEN PISTOL
    // ==========================================
    val dishCenter = Offset(muzzle.x - 14f * scale, muzzle.y + 4f * scale)
    // Metallic Cherry Red Receiver Housing
    val rayBody = Path().apply {
      moveTo(dishCenter.x - 16f * scale, dishCenter.y - 12f * scale)
      lineTo(receiverRear.x + 14f * scale, receiverRear.y - 18f * scale)
      lineTo(receiverRear.x + 22f * scale, receiverRear.y + 22f * scale)
      lineTo(dishCenter.x - 8f * scale, dishCenter.y + 16f * scale)
      close()
    }
    drawPath(rayBody, color = Color(0xFFC62828))
    drawPath(rayBody, color = Color(0xFFFFD54F), style = Stroke(width = 2.4f * scale))

    // Bubbling Radioactive Plasma Vacuum Glass Tube
    val tubeRect = Rect(dishCenter.x + 12f * scale, dishCenter.y - 20f * scale, receiverRear.x - 16f * scale, dishCenter.y - 6f * scale)
    drawRoundRect(color = Color(0xFF00E676), topLeft = tubeRect.topLeft, size = tubeRect.size, cornerRadius = CornerRadius(6f * scale, 6f * scale))
    drawRoundRect(color = Color.White.copy(alpha = 0.85f), topLeft = tubeRect.topLeft, size = tubeRect.size, cornerRadius = CornerRadius(6f * scale, 6f * scale), style = Stroke(width = 1.6f * scale))

    // Forward Saucer Dish Fins
    drawCircle(Color(0xFFB0BEC5), radius = 18f * scale, center = dishCenter)
    drawCircle(Color(0xFFFFD54F), radius = 18f * scale, center = dishCenter, style = Stroke(width = 3.2f * scale))
    drawCircle(Color(0xFF00E676), radius = 9f * scale, center = dishCenter)

    // Dual Forward Zap Prongs
    val prong1 = Offset(muzzle.x + 16f * scale, muzzle.y - 10f * scale)
    val prong2 = Offset(muzzle.x + 16f * scale, muzzle.y + 14f * scale)
    drawLine(Color(0xFFFFD54F), dishCenter, prong1, strokeWidth = 3.6f * scale, cap = StrokeCap.Round)
    drawLine(Color(0xFFFFD54F), dishCenter, prong2, strokeWidth = 3.6f * scale, cap = StrokeCap.Round)
    // Crackling Arc Between Prongs
    drawLine(Color(0xFF69F0AE), prong1, prong2, strokeWidth = 2.4f * scale)

    // Retro Dial Pressure Gauge
    drawCircle(Color(0xFFCFD8DC), radius = 10f * scale, center = Offset(receiverRear.x - 6f * scale, receiverRear.y - 12f * scale))
    drawLine(Color.Red, Offset(receiverRear.x - 6f * scale, receiverRear.y - 12f * scale), Offset(receiverRear.x - 2f * scale, receiverRear.y - 18f * scale), strokeWidth = 2f * scale)

    if (isFiring) {
      drawCircle(Color(0xFF00E676).copy(alpha = 0.45f), radius = 24f * scale, center = muzzle)
      drawLine(Color(0xFFB9F6CA), muzzle, Offset(cx, cy), strokeWidth = 4.2f * scale, cap = StrokeCap.Round)
    }
  } else if (isThunderWonder) {
    // ==========================================
    // THUNDERGUN / WUNDERWAFFE / ZEUS CANNON
    // ==========================================
    // Massive Flared Conical Turbine Blast Horn
    val bellMuzzle = Path().apply {
      moveTo(muzzle.x - 18f * scale, muzzle.y - 28f * scale)
      lineTo(muzzle.x + 22f * scale, muzzle.y - 36f * scale)
      lineTo(muzzle.x + 22f * scale, muzzle.y + 36f * scale)
      lineTo(muzzle.x - 18f * scale, muzzle.y + 28f * scale)
      close()
    }
    drawPath(bellMuzzle, color = Color(0xFF37474F))
    drawPath(bellMuzzle, color = Color(0xFF90A4AE), style = Stroke(width = 3.6f * scale))
    drawCircle(Color(0xFF00E5FF), radius = 14f * scale, center = muzzle)

    // Main Heavy Receiver Block
    val recPath = Path().apply {
      moveTo(muzzle.x - 18f * scale, muzzle.y - 24f * scale)
      lineTo(receiverRear.x + 24f * scale, receiverRear.y - 16f * scale)
      lineTo(receiverRear.x + 24f * scale, receiverRear.y + 24f * scale)
      lineTo(muzzle.x - 18f * scale, muzzle.y + 24f * scale)
      close()
    }
    drawPath(recPath, color = Color(0xFF263238))
    drawPath(recPath, color = primaryColor, style = Stroke(width = 3f * scale))

    // Twin High-Pressure Nitrogen Gas Cylinders
    val cyl1 = Rect(receiverMid.x - 36f * scale, receiverMid.y - 34f * scale, receiverMid.x + 18f * scale, receiverMid.y - 20f * scale)
    val cyl2 = Rect(receiverMid.x - 36f * scale, receiverMid.y + 20f * scale, receiverMid.x + 18f * scale, receiverMid.y + 34f * scale)
    drawRoundRect(color = Color(0xFF78909C), topLeft = cyl1.topLeft, size = cyl1.size, cornerRadius = CornerRadius(6f * scale, 6f * scale))
    drawRoundRect(color = Color(0xFF78909C), topLeft = cyl2.topLeft, size = cyl2.size, cornerRadius = CornerRadius(6f * scale, 6f * scale))

    // Wunderwaffe Vacuum Tubes & Copper Tesla Coils
    for (tIdx in 0..2) {
      val tx = receiverMid.x - 18f * scale + tIdx * 14f * scale
      val ty = receiverMid.y - 12f * scale
      drawCircle(Color(0xFF00E5FF).copy(alpha = 0.5f + pulse * 0.25f), radius = 6.5f * scale, center = Offset(tx, ty))
      drawCircle(Color.White, radius = 2.4f * scale, center = Offset(tx, ty))
    }

    if (isFiring) {
      // Massive Kinetic Distortion Shockwave Cones
      for (wIdx in 1..3) {
        val wOff = wIdx * 28f * scale
        drawCircle(Color(0xFF00E5FF).copy(alpha = 0.45f / wIdx), radius = 26f * scale + wOff * 0.5f, center = Offset(muzzle.x + wOff, muzzle.y), style = Stroke(width = 3.6f * scale))
      }
    }
  } else if (isShotgun) {
    // ==========================================
    // HEAVY SHOTGUN / SCATTERGUN / TRENCH PUMP
    // ==========================================
    // Massive Twin Heavy Steel Barrels
    val bTop = Offset(muzzle.x, muzzle.y - 7f * scale)
    val bBot = Offset(muzzle.x, muzzle.y + 7f * scale)
    drawLine(Color(0xFF212121), receiverMid, bTop, strokeWidth = 9.5f * scale, cap = StrokeCap.Round)
    drawLine(Color(0xFF37474F), receiverMid, bTop, strokeWidth = 6.2f * scale, cap = StrokeCap.Round)
    drawLine(Color(0xFF212121), receiverMid, bBot, strokeWidth = 9.5f * scale, cap = StrokeCap.Round)
    drawLine(Color(0xFF37474F), receiverMid, bBot, strokeWidth = 6.2f * scale, cap = StrokeCap.Round)

    // Ribbed Wooden / Polymer Pump Slide (Held by Left Hand)
    val pumpRect = Rect(receiverMid.x - 34f * scale, receiverMid.y - 12f * scale, receiverMid.x - 2f * scale, receiverMid.y + 12f * scale)
    drawRoundRect(color = Color(0xFF5D4037), topLeft = pumpRect.topLeft, size = pumpRect.size, cornerRadius = CornerRadius(4f * scale, 4f * scale))
    for (r in 0..4) {
      val rx = pumpRect.left + 5f * scale + r * 6f * scale
      drawLine(Color(0xFF3E2723), Offset(rx, pumpRect.top), Offset(rx, pumpRect.bottom), strokeWidth = 1.8f * scale)
    }

    // Heavy Steel Breach
    val breachPath = Path().apply {
      moveTo(receiverMid.x - 6f * scale, receiverMid.y - 16f * scale)
      lineTo(receiverRear.x + 18f * scale, receiverRear.y - 12f * scale)
      lineTo(receiverRear.x + 18f * scale, receiverRear.y + 18f * scale)
      lineTo(receiverMid.x - 6f * scale, receiverMid.y + 18f * scale)
      close()
    }
    drawPath(breachPath, color = Color(0xFF1E293B))
    drawPath(breachPath, color = primaryColor, style = Stroke(width = 2.6f * scale))

    // Front Brass Bead Sight
    drawCircle(Color(0xFFFFD54F), radius = 3.2f * scale, center = Offset(muzzle.x + 4f * scale, muzzle.y - 12f * scale))

    if (isFiring) {
      drawCircle(Color(0xFFFF6D00).copy(alpha = 0.55f), radius = 28f * scale, center = muzzle)
      for (sp in 0..5) {
        val sa = -0.5f + sp * 0.2f
        val sx = muzzle.x + cos(sa) * 32f * scale
        val sy = muzzle.y + sin(sa) * 32f * scale
        drawLine(Color(0xFFFFD54F), muzzle, Offset(sx, sy), strokeWidth = 2.4f * scale)
      }
    }
  } else {
    // ==========================================
    // TACTICAL ASSAULT RIFLE / CARBINE (DEFAULT)
    // ==========================================
    // Receiver Body
    val recPath = Path().apply {
      moveTo(muzzle.x - 32f * scale, muzzle.y - 10f * scale)
      lineTo(receiverRear.x + 22f * scale, receiverRear.y - 12f * scale)
      lineTo(receiverRear.x + 22f * scale, receiverRear.y + 18f * scale)
      lineTo(muzzle.x - 32f * scale, muzzle.y + 14f * scale)
      close()
    }
    drawPath(recPath, color = Color(0xFF0F172A))
    drawPath(recPath, color = primaryColor, style = Stroke(width = 2.8f * scale))

    // Curved Tactical Magazine inserted into Magwell
    val magPath = Path().apply {
      moveTo(receiverMid.x - 14f * scale, receiverMid.y + 14f * scale)
      lineTo(receiverMid.x - 4f * scale, receiverMid.y + 46f * scale)
      lineTo(receiverMid.x + 12f * scale, receiverMid.y + 44f * scale)
      lineTo(receiverMid.x + 8f * scale, receiverMid.y + 14f * scale)
      close()
    }
    drawPath(magPath, color = Color(0xFF1E293B))
    drawPath(magPath, color = secondaryColor, style = Stroke(width = 2.2f * scale))
    // Ammo Count Indicator Stripe
    drawLine(tracerColor, Offset(receiverMid.x - 1f * scale, receiverMid.y + 22f * scale), Offset(receiverMid.x + 2f * scale, receiverMid.y + 38f * scale), strokeWidth = 2.4f * scale)

    // Top Picatinny Rail
    drawLine(Color(0xFF334155), Offset(muzzle.x - 28f * scale, muzzle.y - 12f * scale), Offset(receiverRear.x + 18f * scale, receiverRear.y - 14f * scale), strokeWidth = 3.6f * scale)

    // Holographic Reflex Sight with Glass Optic
    val opticCenter = Offset(receiverMid.x + 6f * scale, receiverMid.y - 24f * scale)
    val opticRect = Rect(opticCenter.x - 14f * scale, opticCenter.y - 12f * scale, opticCenter.x + 14f * scale, opticCenter.y + 12f * scale)
    drawRoundRect(color = Color(0xFF1E293B), topLeft = opticRect.topLeft, size = opticRect.size, cornerRadius = CornerRadius(4f * scale, 4f * scale))
    drawRoundRect(color = Color(0xFF00E5FF).copy(alpha = 0.45f), topLeft = opticRect.topLeft, size = opticRect.size, cornerRadius = CornerRadius(4f * scale, 4f * scale), style = Stroke(width = 2.2f * scale))
    // Projected Reticle Dot
    drawCircle(Color(0xFFFF1744), radius = 2.6f * scale, center = opticCenter)

    // Vented Barrel Heat Shroud
    drawLine(Color(0xFF1E293B), Offset(muzzle.x - 32f * scale, muzzle.y), muzzle, strokeWidth = 11f * scale, cap = StrokeCap.Round)
    for (vent in 0..2) {
      val vx = muzzle.x - 24f * scale + vent * 8f * scale
      drawLine(Color(0xFF334155), Offset(vx, muzzle.y - 3f * scale), Offset(vx, muzzle.y + 3f * scale), strokeWidth = 2.2f * scale)
    }

    // Slotted Muzzle Brake Compensator
    drawLine(Color(0xFF475569), muzzle, Offset(muzzle.x + 14f * scale, muzzle.y - 2f * scale), strokeWidth = 7.5f * scale, cap = StrokeCap.Round)

    // Firing Recoil Muzzle Flash
    if (isFiring) {
      drawCircle(tracerColor.copy(alpha = 0.50f + pulse * 0.25f), radius = 22f * scale, center = muzzle)
      drawCircle(Color.White, radius = 6.5f * scale, center = muzzle)
      // Flash Petals
      drawLine(Color.White, muzzle, Offset(muzzle.x + 28f * scale, muzzle.y - 6f * scale), strokeWidth = 3.4f * scale, cap = StrokeCap.Round)
      drawLine(Color.White, muzzle, Offset(muzzle.x + 24f * scale, muzzle.y + 10f * scale), strokeWidth = 3.4f * scale, cap = StrokeCap.Round)
    }
  }

  // 3. RIGHT MASTER ARM & HAND (GRIPPING PISTOL GRIP & TRIGGER)
  val rForearmBase = Offset(w * 0.94f + swayX * 0.8f, h + 25f)
  val rWrist = Offset(receiverRear.x + 6f * scale, receiverRear.y + 12f * scale)
  val rHand = Offset(receiverMid.x + 22f * scale, receiverMid.y + 24f * scale)

  // Right Forearm Sleeve & Armor Guard
  val rightArmPath = Path().apply {
    moveTo(rWrist.x - 18f * scale, rWrist.y + 26f * scale)
    lineTo(rWrist.x + 28f * scale, rWrist.y - 12f * scale)
    lineTo(rForearmBase.x + 24f * scale, rForearmBase.y)
    lineTo(rForearmBase.x - 36f * scale, rForearmBase.y)
    close()
  }
  drawPath(rightArmPath, color = sleeveBaseColor)
  drawPath(rightArmPath, color = armorTrimColor, style = Stroke(width = 3.2f * scale))
  // Right Wrist Band
  drawLine(knuckleColor, Offset(rWrist.x - 14f * scale, rWrist.y + 22f * scale), Offset(rWrist.x + 24f * scale, rWrist.y - 8f * scale), strokeWidth = 4.4f * scale, cap = StrokeCap.Round)

  // Right Palm Grasping Pistol Grip
  drawCircle(gloveSkinColor, radius = 18f * scale, center = rHand)
  // Index Trigger Finger Poised Inside Trigger Guard
  val triggerFingerPath = Path().apply {
    moveTo(rHand.x - 8f * scale, rHand.y - 8f * scale)
    lineTo(rHand.x - 18f * scale, rHand.y - 6f * scale)
    lineTo(rHand.x - 22f * scale, rHand.y + 4f * scale)
  }
  drawPath(triggerFingerPath, color = gloveSkinColor, style = Stroke(width = 5.2f * scale, cap = StrokeCap.Round))
  // 3 Lower Fingers Clasping Pistol Grip Front
  for (f in 0..2) {
    val fy = rHand.y + 4f * scale + f * 7.5f * scale
    val fx = rHand.x - 12f * scale - f * 2f * scale
    drawLine(gloveSkinColor, Offset(fx + 16f * scale, fy), Offset(fx - 2f * scale, fy + 2f * scale), strokeWidth = 5.4f * scale, cap = StrokeCap.Round)
    drawCircle(knuckleColor, radius = 2.8f * scale, center = Offset(fx + 2f * scale, fy))
  }
  // Right Thumb Wrapped Over Top Grip
  drawLine(gloveSkinColor, Offset(rHand.x - 4f * scale, rHand.y - 12f * scale), Offset(rHand.x - 18f * scale, rHand.y - 14f * scale), strokeWidth = 6.4f * scale, cap = StrokeCap.Round)
  drawSpecialEditionAndMeleeOverlay()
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
  val scopeWorld = 5.0f
  val focusX = sim.playerX
  val focusY = sim.playerY
  val isOverheadPip = sim.hudCameraPerspective != CameraPerspective.TOP_DOWN
  val pipYaw = effectiveCameraYawRad()
  val cosYaw = cos(pipYaw)
  val sinYaw = sin(pipYaw)

  val pipPointUnclipped: (Float, Float) -> Offset = { wx, wy ->
    val dx = (wx - focusX) / scopeWorld
    val dy = (wy - focusY) / scopeWorld
    val right = -dx * sinYaw + dy * cosYaw
    val fwd = dx * cosYaw + dy * sinYaw
    if (isOverheadPip) {
      Offset(pipCenter.x + right * (pipW * 0.48f), pipCenter.y - fwd * (pipH * 0.48f))
    } else {
      Offset(pipCenter.x + right * (pipW * 0.52f), pipCenter.y - fwd * (pipH * 0.36f) + 6f * resScale)
    }
  }

  val pipPoint: (Float, Float) -> Offset? = { wx, wy ->
    val p = pipPointUnclipped(wx, wy)
    if (p.x < pipX + 4f || p.x > pipX + pipW - 4f || p.y < pipY + 4f || p.y > pipY + pipH - 4f) null else p
  }

  clipRect(pipX + 2f, pipY + 2f, pipX + pipW - 2f, pipY + pipH - 2f) {
    // Section divider & arena boundary lines inside PiP
    for (div in floatArrayOf(0f, 8.0f, 16.0f, ARENA_WORLD_SIZE)) {
      val isOuter = div == 0f || div == ARENA_WORLD_SIZE
      val lineCol = if (isOuter) Color(0xFFE040FB).copy(alpha = 0.55f) else Color(0xFF40C4FF).copy(alpha = 0.32f)
      val lw = (if (isOuter) 1.5f else 0.9f) * resScale
      drawLine(lineCol, pipPointUnclipped(div, 0f), pipPointUnclipped(div, ARENA_WORLD_SIZE), strokeWidth = lw)
      drawLine(lineCol, pipPointUnclipped(0f, div), pipPointUnclipped(ARENA_WORLD_SIZE, div), strokeWidth = lw)
    }

    // Subtle tactical crosshairs inside PiP feed
    drawLine(accentColor.copy(alpha = 0.22f), Offset(pipCenter.x, pipY + 4f), Offset(pipCenter.x, pipY + pipH - 4f), strokeWidth = 1f)
    drawLine(accentColor.copy(alpha = 0.22f), Offset(pipX + 4f, pipCenter.y), Offset(pipX + pipW - 4f, pipCenter.y), strokeWidth = 1f)

    if (sim.isUnderground) {
      drawLine(Color(0xFF26C6DA).copy(alpha = 0.72f), pipPointUnclipped(12.0f, 2.85f), pipPointUnclipped(12.0f, 20.8f), strokeWidth = 2.2f * resScale)
      drawLine(Color(0xFF26C6DA).copy(alpha = 0.72f), pipPointUnclipped(2.85f, 12.0f), pipPointUnclipped(20.8f, 12.0f), strokeWidth = 2.2f * resScale)
      for (ui in 0 until sim.undergroundPortals.size) {
        val ug = sim.undergroundPortals.getOrNull(ui) ?: continue
        pipPoint(ug.x, ug.y)?.let { up ->
          drawCircle(Color(0xFF00E676), radius = 3.2f * resScale, center = up)
        }
      }
    } else {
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
    }

    // Hostiles in PiP
    for (i in 0 until sim.hostiles.size) {
      val e = sim.hostiles.getOrNull(i) ?: continue
      pipPoint(e.x, e.y)?.let { ep ->
        drawCircle(if (e.isBoss) Color(0xFFFFAB40) else hostileColor, radius = (if (e.isBoss) 3.8f else 2.2f) * resScale, center = ep)
      }
    }

    // Player & Forward View Cone in PiP (both modes rotate forward = UP)
    pipPoint(sim.playerX, sim.playerY)?.let { pp ->
      val coneAng = -PI.toFloat() * 0.5f
      val coneLen = 18f * resScale
      val conePath = Path().apply {
        moveTo(pp.x, pp.y)
        lineTo(pp.x + cos(coneAng - 0.36f) * coneLen, pp.y + sin(coneAng - 0.36f) * coneLen)
        lineTo(pp.x + cos(coneAng + 0.36f) * coneLen, pp.y + sin(coneAng + 0.36f) * coneLen)
        close()
      }
      drawPath(conePath, color = accentColor.copy(alpha = 0.28f))
      drawCircle(allyColor, radius = 3.2f * resScale, center = pp)
    }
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

private fun DrawScope.drawConsoleEnvironmentOverlay(
  consoleEnv: ConsoleEnvironmentProfile,
  horizonY: Float,
  pulse: Float,
  reduceMotion: Boolean,
  reduceFlashes: Boolean,
  highContrast: Boolean,
  lowGraphics: Boolean,
  isUnderground: Boolean,
  animTimeTicks: Double,
) {
  if (highContrast) return
  val w = size.width
  val h = size.height
  if (!w.isFinite() || !h.isFinite() || w <= 1f || h <= 1f) return
  val skyTint = Color(consoleEnv.skyTintHex)
  val glowCol = Color(consoleEnv.horizonGlowHex)
  val floorTint = Color(consoleEnv.floorTintHex)
  val phase = if (reduceMotion || reduceFlashes) 0f else ((animTimeTicks * 0.025) % (2.0 * PI)).toFloat()

  // Subtle ambient atmosphere tint unifying sky & floor with the rebuilt console environment
  if (!isUnderground && horizonY > 4f) {
    drawRect(
      color = skyTint.copy(alpha = 0.16f),
      topLeft = Offset.Zero,
      size = Size(w, horizonY),
    )
    drawRect(
      color = floorTint.copy(alpha = 0.12f),
      topLeft = Offset(0f, horizonY),
      size = Size(w, (h - horizonY).coerceAtLeast(1f)),
    )
  } else if (isUnderground) {
    drawRect(
      color = skyTint.copy(alpha = 0.14f),
      topLeft = Offset.Zero,
      size = Size(w, h),
    )
  }

  if (lowGraphics || reduceFlashes) return

  val ribbonAlpha = consoleEnv.ribbonWaveAlpha.coerceIn(0f, 0.35f)
  when (consoleEnv.envId) {
    "ps3_xmb_wave_env" -> {
      // PS3 Cell/RSX XMB Flowing Silk Wave Ribbons
      val waveTop = (horizonY * 0.42f).coerceAtLeast(16f)
      for (band in 0..1) {
        val wavePath = Path()
        val steps = 18
        for (i in 0..steps) {
          val t = i / steps.toFloat()
          val x = t * w
          val amp = (horizonY * 0.11f).coerceAtLeast(6f)
          val y = waveTop + band * 14f + sin(t * 4.5f + phase + band * 1.2f) * amp
          if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
        }
        drawPath(
          path = wavePath,
          color = glowCol.copy(alpha = (ribbonAlpha * (if (band == 0) 0.95f else 0.55f)).coerceIn(0.05f, 0.28f)),
          style = Stroke(width = if (band == 0) 4.0f else 2.2f, cap = StrokeCap.Round),
        )
      }
    }

    "xenon_blades_env" -> {
      // Xbox 360 Xenon NXE swept diagonal Blade curves on both flanks
      val leftBlade = Path().apply {
        moveTo(0f, horizonY * 0.15f)
        lineTo(w * 0.14f, horizonY * 0.55f)
        lineTo(0f, horizonY * 0.96f)
      }
      val rightBlade = Path().apply {
        moveTo(w, horizonY * 0.15f)
        lineTo(w * 0.86f, horizonY * 0.55f)
        lineTo(w, horizonY * 0.96f)
      }
      val bladeCol = glowCol.copy(alpha = (ribbonAlpha + pulse * 0.06f).coerceIn(0.08f, 0.30f))
      drawPath(leftBlade, color = bladeCol, style = Stroke(width = 3.2f, cap = StrokeCap.Round))
      drawPath(rightBlade, color = bladeCol, style = Stroke(width = 3.2f, cap = StrokeCap.Round))
    }

    "ps5_tempest_env" -> {
      // PS5 DualSense Tempest spatial particle motes
      val moteCount = 10
      for (i in 0 until moteCount) {
        val fracX = ((i * 0.19f + 0.08f) % 0.92f) + 0.04f
        val driftY = if (reduceMotion) 0f else sin(phase + i * 0.8f) * 8f
        val mx = fracX * w
        val my = (horizonY * (0.20f + (i % 4) * 0.17f) + driftY).coerceIn(8f, (horizonY - 6f).coerceAtLeast(12f))
        drawCircle(
          color = glowCol.copy(alpha = 0.22f + pulse * 0.10f),
          radius = if (i % 3 == 0) 3.4f else 2.1f,
          center = Offset(mx, my),
        )
      }
    }

    "switch_joy_env" -> {
      // Nintendo Switch left neon-red & right electric-cyan Joy-Dock rail accents
      val stripH = (h * 0.45f).coerceAtLeast(24f)
      drawRect(
        color = Color(0xFFEF4444).copy(alpha = 0.34f),
        topLeft = Offset(0f, (h - stripH) * 0.5f),
        size = Size(3.5f, stripH),
      )
      drawRect(
        color = Color(0xFF00E5FF).copy(alpha = 0.34f),
        topLeft = Offset(w - 3.5f, (h - stripH) * 0.5f),
        size = Size(3.5f, stripH),
      )
    }

    "steam_proton_env", "pc_dx12_env", "linux_mesa_env" -> {
      // Crisp workstation / Proton corner telemetry brackets
      val bLen = 22f
      val bCol = glowCol.copy(alpha = 0.42f)
      drawLine(bCol, Offset(8f, 8f), Offset(8f + bLen, 8f), strokeWidth = 2f)
      drawLine(bCol, Offset(8f, 8f), Offset(8f, 8f + bLen), strokeWidth = 2f)
      drawLine(bCol, Offset(w - 8f, 8f), Offset(w - 8f - bLen, 8f), strokeWidth = 2f)
      drawLine(bCol, Offset(w - 8f, 8f), Offset(w - 8f, 8f + bLen), strokeWidth = 2f)
    }

    "xsx_velocity_env" -> {
      // Xbox Velocity Quick-Resume Emerald Horizon Grid Arc
      val gridArc = Path().apply {
        moveTo(0f, horizonY)
        quadraticTo(w * 0.5f, horizonY - 45f, w, horizonY)
      }
      drawPath(gridArc, color = glowCol.copy(alpha = 0.38f + pulse * 0.12f), style = Stroke(width = 3.0f))
    }

    "android_deck_env", "waydroid_env" -> {
      // Mobile OLED Collection Deck battery-cool energy pulse rings
      val ringCenter = Offset(w * 0.5f, horizonY)
      val ringRadius = (horizonY * (0.35f + pulse * 0.08f)).coerceAtLeast(20f)
      drawCircle(glowCol.copy(alpha = 0.20f), radius = ringRadius, center = ringCenter, style = Stroke(width = 2.0f))
    }

    "ios_metal_env", "macos_metalfx_env" -> {
      // Apple WebKit / MetalFX warm gold & ultraviolet gradient aura
      val auraBrush = Brush.verticalGradient(
        colors = listOf(glowCol.copy(alpha = 0.26f + pulse * 0.10f), Color.Transparent),
        startY = 0f,
        endY = horizonY * 0.85f,
      )
      drawRect(brush = auraBrush, topLeft = Offset.Zero, Size(w, horizonY * 0.85f))
    }
  }

  // CRT / Retro horizontal phosphor scanline pass for consoles that configure scanlines
  if (consoleEnv.scanlineAlpha > 0.01f) {
    val lineCol = glowCol.copy(alpha = consoleEnv.scanlineAlpha.coerceAtMost(0.16f))
    val stepY = 10f
    var yPos = 4f
    while (yPos < h) {
      drawLine(lineCol, Offset(0f, yPos), Offset(w, yPos), strokeWidth = 1f)
      yPos += stepY
    }
  }
}


