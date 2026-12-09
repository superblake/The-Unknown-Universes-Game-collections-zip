package com.example.ui.rig

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.model.WonderWeaponKind
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class EvaluatedSkeleton(
  val pelvis: Offset,
  val chest: Offset,
  val head: Offset,
  val lShoulder: Offset,
  val lElbow: Offset,
  val lHand: Offset,
  val rShoulder: Offset,
  val rElbow: Offset,
  val rHand: Offset,
  val weaponTip: Offset,
  val lHip: Offset,
  val lKnee: Offset,
  val lFoot: Offset,
  val rHip: Offset,
  val rKnee: Offset,
  val rFoot: Offset,
) {
  fun handleMap(): Map<String, Offset> = mapOf(
    "torso" to chest,
    "head" to head,
    "lUpperArm" to lElbow,
    "lForearm" to lHand,
    "rUpperArm" to rElbow,
    "rForearm" to rHand,
    "lThigh" to lKnee,
    "lShin" to lFoot,
    "rThigh" to rKnee,
    "rShin" to rFoot,
    "weaponAngle" to weaponTip,
  )
}

object RigEvaluator {

  fun evaluate(
    origin: Offset,
    scalePx: Float,
    poseAngles: Map<String, Double>,
    clip: String,
    frame: Float,
    ikEnabled: Boolean,
    animationSpeedMultiplier: Float = 1.0f,
  ): EvaluatedSkeleton {
    val safeOrigin = if (origin.x.isFinite() && origin.y.isFinite()) origin else Offset(160f, 160f)
    val safeScale = if (scalePx.isFinite() && scalePx > 10f) scalePx else 120f
    val safeFrame = if (frame.isFinite()) frame else 0f
    val safeSpeed = if (animationSpeedMultiplier.isFinite()) animationSpeedMultiplier.coerceIn(0.2f, 3.0f) else 1.0f
    val scaledCycles = (safeFrame / 60f) * safeSpeed
    val wrappedCycles = ((scaledCycles % 1f) + 1f) % 1f
    val t = wrappedCycles * (2f * PI.toFloat())

    var bobYOff = 0f
    var torsoOff = 0f
    var headOff = 0f
    var lUpperOff = 0f
    var lForeOff = 0f
    var rUpperOff = 0f
    var rForeOff = 0f
    var lThighOff = 0f
    var lShinOff = 0f
    var rThighOff = 0f
    var rShinOff = 0f
    var weaponOff = 0f

    when (clip) {
      "run" -> {
        val st = sin(t)
        val ct = cos(t)
        val st2 = sin(t * 2f)
        bobYOff = -kotlin.math.abs(st2) * 0.03f
        torsoOff = 10f + st2 * 3f
        headOff = -4f + ct * 2f
        lUpperOff = st * 32f
        lForeOff = -28f + ct * 14f
        rUpperOff = -st * 32f
        rForeOff = 28f - ct * 14f
        lThighOff = -st * 30f
        lShinOff = 20f + maxOf(0f, st) * 28f
        rThighOff = st * 30f
        rShinOff = -20f - maxOf(0f, -st) * 28f
        weaponOff = st * 12f
      }
      "climb" -> {
        val st = sin(t)
        val ct = cos(t)
        val st2 = sin(t * 2f)
        bobYOff = -kotlin.math.abs(st2) * 0.035f
        torsoOff = -4f
        headOff = -16f + ct * 4f
        lUpperOff = -85f + st * 45f
        lForeOff = -30f + ct * 22f
        rUpperOff = -85f - st * 45f
        rForeOff = -30f - ct * 22f
        lThighOff = -32f - st * 28f
        lShinOff = 48f + st * 20f
        rThighOff = -32f + st * 28f
        rShinOff = 48f - st * 20f
        weaponOff = -40f
      }
      "sprint" -> {
        val st = sin(t)
        val ct = cos(t)
        val st2 = sin(t * 2f)
        bobYOff = -kotlin.math.abs(st2) * 0.04f
        torsoOff = 14f + st2 * 4f
        lUpperOff = st * 42f
        lForeOff = -35f + ct * 18f
        rUpperOff = -st * 42f
        rForeOff = 35f - ct * 18f
        lThighOff = -st * 38f
        lShinOff = 25f + maxOf(0f, st) * 35f
        rThighOff = st * 38f
        rShinOff = -25f - maxOf(0f, -st) * 35f
      }
      "lunge" -> {
        val st = sin(t)
        val ct = cos(t)
        bobYOff = st * 0.03f
        torsoOff = 20f + st * 12f
        rUpperOff = -55f + st * 65f
        rForeOff = 20f + ct * 28f
        lUpperOff = 30f - st * 25f
        lThighOff = -26f + st * 18f
        rThighOff = 28f - st * 18f
        weaponOff = st * 32f
      }
      "slam" -> {
        val st = sin(t)
        val ct = cos(t)
        val jump = maxOf(0f, st)
        bobYOff = -jump * 0.16f
        torsoOff = -12f + ct * 24f
        rUpperOff = -110f + ct * 75f
        lUpperOff = -80f + ct * 55f
        lThighOff = -jump * 32f
        rThighOff = jump * 28f
        weaponOff = ct * 45f
      }
      "vault" -> {
        val st = sin(t)
        val jump = maxOf(0f, st)
        bobYOff = -jump * 0.18f
        torsoOff = 26f
        lUpperOff = -40f + st * 30f
        rUpperOff = 35f - st * 30f
        lThighOff = -48f * jump
        lShinOff = 55f * jump
        rThighOff = -38f * jump
      }
      "fly" -> {
        val st = sin(t)
        val ct = cos(t)
        bobYOff = -0.05f + st * 0.025f
        torsoOff = 22f + st * 4f
        headOff = -14f + ct * 3f
        lUpperOff = -128f + st * 10f
        lForeOff = -18f + ct * 8f
        rUpperOff = 38f - st * 8f
        rForeOff = 14f + ct * 6f
        lThighOff = 18f + st * 8f
        lShinOff = 26f - ct * 6f
        rThighOff = 28f - st * 8f
        rShinOff = 18f + ct * 6f
        weaponOff = -16f
      }
      "glide" -> {
        val st = sin(t)
        val ct = cos(t)
        bobYOff = -0.04f + st * 0.02f
        torsoOff = 16f
        headOff = -10f
        lUpperOff = -78f + st * 6f
        lForeOff = -22f
        rUpperOff = -78f - st * 6f
        rForeOff = 22f
        lThighOff = -18f + ct * 6f
        lShinOff = 42f
        rThighOff = 14f - ct * 6f
        rShinOff = 34f
      }
      "jump" -> {
        val st = sin(t)
        bobYOff = -0.08f + st * 0.02f
        torsoOff = 8f
        headOff = -6f
        lUpperOff = -65f
        lForeOff = -32f
        rUpperOff = 24f
        rForeOff = -18f
        lThighOff = -38f
        lShinOff = 54f
        rThighOff = 20f
        rShinOff = 26f
      }
      "inspect" -> {
        val st = sin(t)
        val ct = cos(t)
        bobYOff = st * 0.015f
        headOff = st * 14f
        rUpperOff = -18f + st * 16f
        rForeOff = -28f + ct * 15f
        weaponOff = st * 36f
      }
      else -> {
        val st = sin(t)
        bobYOff = st * 0.018f
        torsoOff = st * 3f
        lUpperOff = st * 5f
        rUpperOff = -st * 5f
        headOff = cos(t) * 4f
      }
    }

    fun baseAngle(id: String): Float {
      val v = poseAngles[id]
      return if (v != null && v.isFinite()) v.toFloat() else 0f
    }

    val pelvis = Offset(safeOrigin.x, safeOrigin.y + (if (bobYOff.isFinite()) bobYOff else 0f) * safeScale)

    val torsoDeg = baseAngle("torso") + torsoOff
    val chest = step(pelvis, -90f + torsoDeg, 0.34f * safeScale)
    val head = step(chest, -90f + torsoDeg + (baseAngle("head") + headOff) * 0.6f, 0.19f * safeScale)

    val lShoulder = Offset(chest.x - 0.14f * safeScale, chest.y + 0.03f * safeScale)
    val rShoulder = Offset(chest.x + 0.14f * safeScale, chest.y + 0.03f * safeScale)

    val lUpperDeg = 110f + torsoDeg * 0.4f + baseAngle("lUpperArm") + lUpperOff
    val lElbow = step(lShoulder, lUpperDeg, 0.22f * safeScale)
    val lForeDeg = lUpperDeg + (baseAngle("lForearm") + lForeOff) * 0.65f
    val lHand = step(lElbow, lForeDeg, 0.21f * safeScale)

    val rUpperDeg = 70f + torsoDeg * 0.4f + baseAngle("rUpperArm") + rUpperOff
    val rElbow = step(rShoulder, rUpperDeg, 0.22f * safeScale)
    val rForeDeg = rUpperDeg + (baseAngle("rForearm") + rForeOff) * 0.65f
    val rHand = step(rElbow, rForeDeg, 0.21f * safeScale)
    val weaponTip = step(rHand, rForeDeg - 25f + baseAngle("weaponAngle") + weaponOff, 0.28f * safeScale)

    val lHip = Offset(pelvis.x - 0.09f * safeScale, pelvis.y + 0.03f * safeScale)
    val rHip = Offset(pelvis.x + 0.09f * safeScale, pelvis.y + 0.03f * safeScale)

    val lThighDeg = 95f + baseAngle("lThigh") + lThighOff
    val lKnee = step(lHip, lThighDeg, 0.26f * safeScale)
    val lShinDeg = lThighDeg + (baseAngle("lShin") + lShinOff) * 0.6f
    var lFoot = step(lKnee, lShinDeg, 0.26f * safeScale)

    val rThighDeg = 85f + baseAngle("rThigh") + rThighOff
    val rKnee = step(rHip, rThighDeg, 0.26f * safeScale)
    val rShinDeg = rThighDeg + (baseAngle("rShin") + rShinOff) * 0.6f
    var rFoot = step(rKnee, rShinDeg, 0.26f * safeScale)

    if (ikEnabled) {
      val groundY = safeOrigin.y + 0.56f * safeScale
      if (groundY.isFinite()) {
        if (lFoot.y > groundY) lFoot = Offset(lFoot.x, groundY)
        if (rFoot.y > groundY) rFoot = Offset(rFoot.x, groundY)
      }
    }

    fun safePt(pt: Offset): Offset = if (pt.x.isFinite() && pt.y.isFinite()) pt else safeOrigin

    return EvaluatedSkeleton(
      pelvis = safePt(pelvis),
      chest = safePt(chest),
      head = safePt(head),
      lShoulder = safePt(lShoulder),
      lElbow = safePt(lElbow),
      lHand = safePt(lHand),
      rShoulder = safePt(rShoulder),
      rElbow = safePt(rElbow),
      rHand = safePt(rHand),
      weaponTip = safePt(weaponTip),
      lHip = safePt(lHip),
      lKnee = safePt(lKnee),
      lFoot = safePt(lFoot),
      rHip = safePt(rHip),
      rKnee = safePt(rKnee),
      rFoot = safePt(rFoot),
    )
  }

  private fun step(from: Offset, angleDeg: Float, length: Float): Offset {
    val safeDeg = if (angleDeg.isFinite()) angleDeg else 0f
    val safeLen = if (length.isFinite()) length else 0f
    val safeFromX = if (from.x.isFinite()) from.x else 0f
    val safeFromY = if (from.y.isFinite()) from.y else 0f
    val rad = safeDeg * (PI.toFloat() / 180f)
    val nx = safeFromX + cos(rad) * safeLen
    val ny = safeFromY + sin(rad) * safeLen
    return Offset(
      if (nx.isFinite()) nx else safeFromX,
      if (ny.isFinite()) ny else safeFromY,
    )
  }
}

fun DrawScope.drawRigCharacter(
  skeleton: EvaluatedSkeleton,
  archetype: String,
  primaryColor: Color,
  secondaryColor: Color,
  showBonesOverlay: Boolean,
  selectedBoneId: String? = null,
  capePathScratch: Path? = null,
  torsoPathScratch: Path? = null,
  packTier: Int = 1,
  isDashing: Boolean = false,
  dynamicGlow: Boolean = true,
  highContrast: Boolean = false,
  cloakOverride: Boolean? = null,
  visorColorOverride: Color? = null,
  auraTrailId: String = "none",
  outfitId: String = "",
  weaponId: String = "",
  wonderKind: WonderWeaponKind? = null,
  specialEditionAccent: Color? = null,
  meleeArchetypeTag: String = "",
  meleeSlashColor: Color? = null,
  meleeSwingActive: Boolean = false,
) {
  try {
    if (!skeleton.pelvis.x.isFinite() || !skeleton.pelvis.y.isFinite() ||
        !skeleton.chest.x.isFinite() || !skeleton.chest.y.isFinite() ||
        !skeleton.head.x.isFinite() || !skeleton.head.y.isFinite()) {
      return
    }
    val isBatman = outfitId.startsWith("batman") || outfitId == "nightwing_v3" || archetype == "batman"
    val isNightwing = outfitId == "nightwing_v1" || outfitId == "nightwing_v2"
    val isSpiderMan = outfitId.startsWith("spiderman") || archetype == "spiderman"
    val isIronMan = outfitId.startsWith("ironman")
    val isIronSpider = outfitId == "spiderman_v3"
    val isSuperman = outfitId.startsWith("superman") || outfitId.startsWith("krypton")
    val isFlash = outfitId.startsWith("flash")
    val isGreenLantern = outfitId.startsWith("green_lantern")
    val isAbyss = outfitId.startsWith("abyss")
    val isCodGhost = outfitId.startsWith("cod_ghost")
    val isNiko = outfitId.startsWith("niko")
    val isHeller = outfitId.startsWith("heller")
    val isDelsin = outfitId.startsWith("delsin")
    val isDeadSpaceRig = outfitId.startsWith("ds_")
    val isGammaHulk = outfitId == "marvel_hulk_v1"
    val isDoomsday = outfitId.startsWith("doomsday") || outfitId.startsWith("avengers_doomsday")
    val isSammyMusick = outfitId.startsWith("sammy")
    val isNanaRoss = outfitId.startsWith("nana")
    val isRealLifeMe = outfitId.startsWith("mrcrossover") ||
      outfitId.startsWith("origin_sentinel") ||
      outfitId.startsWith("cole") ||
      outfitId.startsWith("prototype") ||
      outfitId.startsWith("spacetime") ||
      outfitId.startsWith("crucible") ||
      outfitId.startsWith("shipheroes")
    val torsoDist = kotlin.math.hypot(
      (skeleton.chest.x - skeleton.pelvis.x).toDouble(),
      (skeleton.chest.y - skeleton.pelvis.y).toDouble(),
    ).toFloat()
    val u = (torsoDist / 34f).let { if (it.isFinite()) it.coerceIn(0.45f, 3.5f) else 1f }
    val bodyStroke = (if (highContrast) 10.5f else 8.8f) * u
    val armorColor =
      if (visorColorOverride != null || cloakOverride != null) primaryColor
      else when (archetype) {
        "biomorph" -> Color(0xFF9C27B0)
        "infernal" -> Color(0xFFFF5252)
        "chrono" -> Color(0xFFFFD54F)
        "starblade" -> Color(0xFF00E5FF)
        else -> primaryColor
      }
    val underSuit = if (highContrast) Color(0xFF050810) else Color(0xFF131B2E)

    // Ground shadow + aura ring + Character Aura Trail
    val footY = (if (skeleton.lFoot.y.isFinite() && skeleton.rFoot.y.isFinite()) maxOf(skeleton.lFoot.y, skeleton.rFoot.y) else skeleton.pelvis.y + 54f * u)
    drawOval(
      color = Color.Black.copy(alpha = 0.52f),
      topLeft = Offset(skeleton.pelvis.x - 36f * u, footY - 5.5f * u),
      size = androidx.compose.ui.geometry.Size(72f * u, 14f * u),
    )
    if (auraTrailId != "none") {
      val auraCol = when (auraTrailId) {
        "chrono_spark" -> Color(0xFF448AFF)
        "infernal_flare" -> Color(0xFFFF3D71)
        else -> secondaryColor
      }
      drawOval(
        color = auraCol.copy(alpha = 0.35f),
        topLeft = Offset(skeleton.pelvis.x - 34f * u, footY - 7f * u),
        size = androidx.compose.ui.geometry.Size(68f * u, 16f * u),
        style = Stroke(width = 3f * u),
      )
    }
    if (dynamicGlow || highContrast || isDashing) {
      drawOval(
        color = (if (highContrast) Color.White else armorColor).copy(alpha = if (highContrast) 0.85f else if (isDashing) 0.55f else 0.22f),
        topLeft = Offset(skeleton.pelvis.x - 28f * u, footY - 3.5f * u),
        size = androidx.compose.ui.geometry.Size(56f * u, 10f * u),
        style = Stroke(width = (if (isDashing || highContrast) 3f else 1.8f) * u),
      )
    }
    if (specialEditionAccent != null && !highContrast) {
      drawOval(
        color = specialEditionAccent.copy(alpha = 0.24f),
        topLeft = Offset(skeleton.pelvis.x - 42f * u, footY - 8f * u),
        size = androidx.compose.ui.geometry.Size(84f * u, 18f * u),
      )
      drawOval(
        color = specialEditionAccent.copy(alpha = 0.90f),
        topLeft = Offset(skeleton.pelvis.x - 42f * u, footY - 8f * u),
        size = androidx.compose.ui.geometry.Size(84f * u, 18f * u),
        style = Stroke(width = 2.4f * u),
      )
    }

    // Flowing trenchcoat / hero cape behind torso + Iron Spider golden waldoes
    val showCloak = cloakOverride ?: (isBatman || isSuperman || isAbyss || archetype == "chrono" || archetype == "starblade" || archetype == "biomorph")
    if (isIronSpider) {
      val waldoGold = Color(0xFFFFD54F)
      val armOffsets = listOf(
        Pair(Offset(-30f * u, -22f * u), Offset(-40f * u, 8f * u)),
        Pair(Offset(30f * u, -22f * u), Offset(40f * u, 8f * u)),
        Pair(Offset(-25f * u, -36f * u), Offset(-36f * u, -10f * u)),
        Pair(Offset(25f * u, -36f * u), Offset(36f * u, -10f * u)),
      )
      armOffsets.forEach { (elbowOff, tipOff) ->
        val elbow = Offset(skeleton.chest.x + elbowOff.x, skeleton.chest.y + elbowOff.y)
        val tip = Offset(skeleton.chest.x + tipOff.x, skeleton.chest.y + tipOff.y)
        drawLine(waldoGold, skeleton.chest, elbow, strokeWidth = 4.2f * u, cap = StrokeCap.Round)
        drawLine(Color(0xFF00E5FF), elbow, tip, strokeWidth = 3f * u, cap = StrokeCap.Round)
        drawCircle(waldoGold, radius = 3f * u, center = elbow)
      }
    }
    if (isFlash && !highContrast) {
      // Speed-force lightning trail arcs behind Flash
      val boltCol = if (outfitId == "flash_v3") Color(0xFF00E5FF) else Color(0xFFFFD54F)
      drawLine(boltCol.copy(alpha = 0.72f), skeleton.chest, Offset(skeleton.pelvis.x - 20f * u, skeleton.pelvis.y + 7f * u), strokeWidth = 2.4f * u, cap = StrokeCap.Round)
      drawLine(boltCol.copy(alpha = 0.72f), skeleton.rElbow, Offset(skeleton.lFoot.x - 22f * u, skeleton.lFoot.y - 7f * u), strokeWidth = 2.2f * u, cap = StrokeCap.Round)
    }
    if (showCloak) {
      val capeColor = when {
        isBatman -> Color(0xFF0B0E17)
        isSuperman -> Color(0xFFD50000)
        isDoomsday -> Color(0xFF0A4D2E)
        isAbyss -> Color(0xFF2B0E3B)
        archetype == "biomorph" -> Color(0xFF3A0E24)
        archetype == "chrono" -> Color(0xFF1D2C4D)
        else -> armorColor.copy(alpha = 0.28f)
      }
      val capePath = (capePathScratch ?: Path()).apply {
        reset()
        moveTo(skeleton.lShoulder.x - 4f * u, skeleton.lShoulder.y)
        lineTo(skeleton.rShoulder.x + 4f * u, skeleton.rShoulder.y)
        lineTo(skeleton.rFoot.x + (if (isBatman) 16f else 11f) * u, footY - 4f * u)
        if (isBatman) {
          lineTo(skeleton.pelvis.x + 8f * u, footY - 11f * u)
          lineTo(skeleton.pelvis.x, footY - 4f * u)
          lineTo(skeleton.pelvis.x - 8f * u, footY - 11f * u)
        }
        lineTo(skeleton.lFoot.x - (if (isBatman) 16f else 11f) * u, footY - 4f * u)
        close()
      }
      drawPath(capePath, color = capeColor.copy(alpha = if (isBatman) 0.90f else 0.78f))
      drawPath(capePath, color = armorColor.copy(alpha = 0.55f), style = Stroke(width = 1.8f * u))
    }

    // Legs + Armored Greaves/Boots
    drawLine(underSuit, skeleton.lHip, skeleton.lKnee, strokeWidth = bodyStroke + 1.6f * u, cap = StrokeCap.Round)
    drawLine(armorColor.copy(alpha = 0.85f), skeleton.lHip, skeleton.lKnee, strokeWidth = bodyStroke * 0.78f, cap = StrokeCap.Round)
    drawLine(underSuit, skeleton.lKnee, skeleton.lFoot, strokeWidth = bodyStroke, cap = StrokeCap.Round)
    drawLine(armorColor, skeleton.lKnee, skeleton.lFoot, strokeWidth = bodyStroke * 0.68f, cap = StrokeCap.Round)
    drawCircle(secondaryColor, radius = 4.2f * u, center = skeleton.lKnee)
    drawOval(
      color = underSuit,
      topLeft = Offset(skeleton.lFoot.x - 6f * u, skeleton.lFoot.y - 3f * u),
      size = androidx.compose.ui.geometry.Size(12f * u, 7f * u),
    )
    drawOval(
      color = armorColor,
      topLeft = Offset(skeleton.lFoot.x - 6f * u, skeleton.lFoot.y - 3f * u),
      size = androidx.compose.ui.geometry.Size(12f * u, 7f * u),
      style = Stroke(width = 1.6f * u),
    )

    drawLine(underSuit, skeleton.rHip, skeleton.rKnee, strokeWidth = bodyStroke + 1.6f * u, cap = StrokeCap.Round)
    drawLine(armorColor.copy(alpha = 0.85f), skeleton.rHip, skeleton.rKnee, strokeWidth = bodyStroke * 0.78f, cap = StrokeCap.Round)
    drawLine(underSuit, skeleton.rKnee, skeleton.rFoot, strokeWidth = bodyStroke, cap = StrokeCap.Round)
    drawLine(armorColor, skeleton.rKnee, skeleton.rFoot, strokeWidth = bodyStroke * 0.68f, cap = StrokeCap.Round)
    drawCircle(secondaryColor, radius = 4.2f * u, center = skeleton.rKnee)
    drawOval(
      color = underSuit,
      topLeft = Offset(skeleton.rFoot.x - 5f * u, skeleton.rFoot.y - 3f * u),
      size = androidx.compose.ui.geometry.Size(12f * u, 7f * u),
    )
    drawOval(
      color = armorColor,
      topLeft = Offset(skeleton.rFoot.x - 5f * u, skeleton.rFoot.y - 3f * u),
      size = androidx.compose.ui.geometry.Size(12f * u, 7f * u),
      style = Stroke(width = 1.6f * u),
    )

    // Torso Armor Chassis
    val torsoPath = (torsoPathScratch ?: Path()).apply {
      reset()
      moveTo(skeleton.lShoulder.x - 3.5f * u, skeleton.lShoulder.y)
      lineTo(skeleton.rShoulder.x + 3.5f * u, skeleton.rShoulder.y)
      lineTo(skeleton.rHip.x + 2f * u, skeleton.rHip.y)
      lineTo(skeleton.lHip.x - 2f * u, skeleton.lHip.y)
      close()
    }
  drawPath(torsoPath, color = underSuit)
  drawPath(torsoPath, color = armorColor.copy(alpha = 0.42f))
  drawPath(torsoPath, color = if (highContrast) Color.White else armorColor, style = Stroke(width = (if (highContrast) 3.8f else 3.0f) * u))

  // Chest Core / Bat Emblem / Spider Emblem / Iron Man Arc Reactor
  val chestMid = Offset((skeleton.chest.x + skeleton.pelvis.x) * 0.5f, (skeleton.chest.y + skeleton.pelvis.y) * 0.5f)
  if (dynamicGlow) {
    drawCircle(color = secondaryColor.copy(alpha = 0.32f), radius = 9f * u, center = chestMid)
  }
  when {
    isBatman -> {
      drawOval(color = secondaryColor, topLeft = Offset(chestMid.x - 8.5f * u, chestMid.y - 4.5f * u), size = androidx.compose.ui.geometry.Size(17f * u, 9f * u))
      drawLine(Color(0xFF0A0D14), Offset(chestMid.x - 7f * u, chestMid.y), Offset(chestMid.x + 7f * u, chestMid.y), strokeWidth = 3f * u, cap = StrokeCap.Round)
    }
    isSpiderMan -> {
      val spCol = if (outfitId == "spiderman_v2") Color.White else if (isIronSpider) Color(0xFFFFD54F) else Color(0xFF0A0D14)
      drawCircle(color = spCol, radius = 4f * u, center = chestMid)
      for (leg in -1..1 step 2) {
        drawLine(spCol, chestMid, Offset(chestMid.x + leg * 8f * u, chestMid.y - 5f * u), strokeWidth = 1.6f * u)
        drawLine(spCol, chestMid, Offset(chestMid.x + leg * 8.5f * u, chestMid.y + 4.5f * u), strokeWidth = 1.6f * u)
      }
    }
    isIronMan -> {
      drawCircle(color = Color(0xFF00E5FF), radius = 5.5f * u, center = chestMid)
      drawCircle(color = Color.White, radius = 2.8f * u, center = chestMid)
    }
    isSuperman -> {
      val shield = Path().apply {
        moveTo(chestMid.x - 7f * u, chestMid.y - 4.5f * u)
        lineTo(chestMid.x + 7f * u, chestMid.y - 4.5f * u)
        lineTo(chestMid.x + 8.5f * u, chestMid.y - 1f * u)
        lineTo(chestMid.x, chestMid.y + 7f * u)
        lineTo(chestMid.x - 8.5f * u, chestMid.y - 1f * u)
        close()
      }
      drawPath(shield, color = Color(0xFFFFD54F))
      drawPath(shield, color = Color(0xFFD50000), style = Stroke(width = 2.0f * u))
      drawLine(Color(0xFFD50000), Offset(chestMid.x - 4.5f * u, chestMid.y - 1.8f * u), Offset(chestMid.x + 4.5f * u, chestMid.y + 1.8f * u), strokeWidth = 2.2f * u, cap = StrokeCap.Round)
    }
    isFlash -> {
      val crestCol = if (outfitId == "flash_v3") Color(0xFF00E5FF) else Color(0xFFFFD54F)
      drawCircle(color = Color.White, radius = 6f * u, center = chestMid)
      drawCircle(color = crestCol, radius = 6f * u, center = chestMid, style = Stroke(width = 1.8f * u))
      drawLine(crestCol, Offset(chestMid.x + 1.8f * u, chestMid.y - 5f * u), Offset(chestMid.x - 2.6f * u, chestMid.y), strokeWidth = 2.2f * u, cap = StrokeCap.Round)
      drawLine(crestCol, Offset(chestMid.x - 2.6f * u, chestMid.y), Offset(chestMid.x + 2.6f * u, chestMid.y + 1f * u), strokeWidth = 2.2f * u, cap = StrokeCap.Round)
      drawLine(crestCol, Offset(chestMid.x + 2.6f * u, chestMid.y + 1f * u), Offset(chestMid.x - 1.8f * u, chestMid.y + 6f * u), strokeWidth = 2.2f * u, cap = StrokeCap.Round)
    }
    isGreenLantern -> {
      val lanCol = Color(0xFF00E676)
      drawCircle(color = Color.White, radius = 6f * u, center = chestMid)
      drawCircle(color = lanCol, radius = 3.6f * u, center = chestMid, style = Stroke(width = 2.2f * u))
      drawLine(lanCol, Offset(chestMid.x - 5f * u, chestMid.y - 4.5f * u), Offset(chestMid.x + 5f * u, chestMid.y - 4.5f * u), strokeWidth = 2.0f * u)
      drawLine(lanCol, Offset(chestMid.x - 5f * u, chestMid.y + 4.5f * u), Offset(chestMid.x + 5f * u, chestMid.y + 4.5f * u), strokeWidth = 2.0f * u)
      drawCircle(color = lanCol.copy(alpha = 0.5f), radius = 7.5f * u, center = skeleton.rHand)
      drawCircle(color = Color.White, radius = 3f * u, center = skeleton.rHand)
    }
    isAbyss -> {
      drawCircle(color = Color(0xFFFFAB40).copy(alpha = 0.35f), radius = 7f * u, center = chestMid)
      drawLine(secondaryColor, Offset(chestMid.x, chestMid.y - 6f * u), Offset(chestMid.x, chestMid.y + 6f * u), strokeWidth = 2.6f * u, cap = StrokeCap.Round)
      drawLine(secondaryColor, Offset(chestMid.x - 5f * u, chestMid.y), Offset(chestMid.x + 5f * u, chestMid.y), strokeWidth = 2.2f * u, cap = StrokeCap.Round)
    }
    isNightwing -> {
      drawLine(secondaryColor, Offset(chestMid.x - 8.5f * u, chestMid.y - 3.5f * u), Offset(chestMid.x, chestMid.y + 3.5f * u), strokeWidth = 2.8f * u, cap = StrokeCap.Round)
      drawLine(secondaryColor, Offset(chestMid.x + 8.5f * u, chestMid.y - 3.5f * u), Offset(chestMid.x, chestMid.y + 3.5f * u), strokeWidth = 2.8f * u, cap = StrokeCap.Round)
    }
    isCodGhost -> {
      drawCircle(color = Color.White, radius = 5.2f * u, center = chestMid)
      drawCircle(color = Color(0xFF0A0D14), radius = 1.4f * u, center = Offset(chestMid.x - 2f * u, chestMid.y - 1f * u))
      drawCircle(color = Color(0xFF0A0D14), radius = 1.4f * u, center = Offset(chestMid.x + 2f * u, chestMid.y - 1f * u))
    }
    isHeller -> {
      drawCircle(color = Color(0xFFFF3D00), radius = 5.5f * u, center = chestMid, style = Stroke(width = 2.2f * u))
      drawLine(Color(0xFFFFAB40), Offset(chestMid.x - 5f * u, chestMid.y - 4.5f * u), Offset(chestMid.x + 5f * u, chestMid.y + 4.5f * u), strokeWidth = 2.2f * u)
    }
    isDelsin -> {
      drawLine(secondaryColor, Offset(chestMid.x - 6f * u, chestMid.y - 4.5f * u), Offset(chestMid.x + 6f * u, chestMid.y - 4.5f * u), strokeWidth = 2.2f * u)
      drawLine(secondaryColor, Offset(chestMid.x - 4.5f * u, chestMid.y + 3.5f * u), Offset(chestMid.x + 4.5f * u, chestMid.y + 3.5f * u), strokeWidth = 2.2f * u)
    }
    isNiko -> {
      drawRect(color = secondaryColor, topLeft = Offset(chestMid.x - 5f * u, chestMid.y - 3.5f * u), size = androidx.compose.ui.geometry.Size(10f * u, 7f * u), style = Stroke(width = 2f * u))
    }
    isDoomsday -> {
      val crestCol = if (outfitId.contains("clock")) Color(0xFFFFD54F) else secondaryColor
      drawCircle(color = crestCol, radius = 5.8f * u, center = chestMid, style = Stroke(width = 2.4f * u))
      for (angDeg in listOf(-60f, 0f, 60f, 120f, 180f, 240f)) {
        val rad = angDeg * kotlin.math.PI.toFloat() / 180f
        drawLine(
          crestCol,
          Offset(chestMid.x + kotlin.math.cos(rad) * 3.5f * u, chestMid.y + kotlin.math.sin(rad) * 3.5f * u),
          Offset(chestMid.x + kotlin.math.cos(rad) * 9.5f * u, chestMid.y + kotlin.math.sin(rad) * 9.5f * u),
          strokeWidth = 2.4f * u,
          cap = StrokeCap.Round,
        )
      }
      drawCircle(color = visorColorOverride ?: Color(0xFFFF3D00), radius = 2.5f * u, center = chestMid)
    }
    isRealLifeMe && !highContrast -> {
      val collarMid = Offset(skeleton.chest.x, skeleton.chest.y - 1.5f * u)
      drawLine(Color(0xFFE2E8F0).copy(alpha = 0.72f), collarMid, Offset(skeleton.pelvis.x, skeleton.pelvis.y - 1.5f * u), strokeWidth = 2.1f * u, cap = StrokeCap.Round)
      drawLine(secondaryColor.copy(alpha = 0.9f), skeleton.lShoulder, collarMid, strokeWidth = 2.8f * u, cap = StrokeCap.Round)
      drawLine(secondaryColor.copy(alpha = 0.9f), skeleton.rShoulder, collarMid, strokeWidth = 2.8f * u, cap = StrokeCap.Round)
      drawCircle(color = secondaryColor, radius = 3.2f * u, center = chestMid)
    }
    else -> drawCircle(color = secondaryColor, radius = 4.4f * u, center = chestMid)
  }
  // Tactical / Utility belt
  drawLine(
    color = if (isBatman) Color(0xFFFFD54F) else if (isRealLifeMe) Color(0xFF334155) else secondaryColor.copy(alpha = 0.8f),
    start = Offset(skeleton.lHip.x - 3f * u, skeleton.pelvis.y),
    end = Offset(skeleton.rHip.x + 3f * u, skeleton.pelvis.y),
    strokeWidth = (if (isBatman) 4.2f else 3.4f) * u,
    cap = StrokeCap.Round,
  )

  // Shoulder Pauldrons & Division Orange ISAC Beacon
  drawCircle(color = armorColor, radius = (if (isRealLifeMe) 5.8f else if (isDoomsday) 8.2f else 7.0f) * u, center = skeleton.lShoulder)
  drawCircle(color = armorColor, radius = (if (isRealLifeMe) 5.8f else if (isDoomsday) 8.2f else 7.0f) * u, center = skeleton.rShoulder)
  if (isDoomsday) {
    val boneCol = secondaryColor
    drawLine(boneCol, skeleton.lShoulder, Offset(skeleton.lShoulder.x - 9f * u, skeleton.lShoulder.y - 9f * u), strokeWidth = 3.2f * u, cap = StrokeCap.Round)
    drawLine(boneCol, skeleton.lShoulder, Offset(skeleton.lShoulder.x - 11f * u, skeleton.lShoulder.y - 2f * u), strokeWidth = 2.8f * u, cap = StrokeCap.Round)
    drawLine(boneCol, skeleton.rShoulder, Offset(skeleton.rShoulder.x + 9f * u, skeleton.rShoulder.y - 9f * u), strokeWidth = 3.2f * u, cap = StrokeCap.Round)
    drawLine(boneCol, skeleton.rShoulder, Offset(skeleton.rShoulder.x + 11f * u, skeleton.rShoulder.y - 2f * u), strokeWidth = 2.8f * u, cap = StrokeCap.Round)
  }
  if (archetype == "operator") {
    drawCircle(color = Color(0xFFFF8F00), radius = 3.4f * u, center = Offset(skeleton.lShoulder.x, skeleton.lShoulder.y - 3.5f * u))
  }

  // Arms & Gauntlet Bracers
  drawLine(armorColor.copy(alpha = 0.9f), skeleton.lShoulder, skeleton.lElbow, strokeWidth = bodyStroke * 0.85f, cap = StrokeCap.Round)
  drawLine(secondaryColor, skeleton.lElbow, skeleton.lHand, strokeWidth = bodyStroke * 0.78f, cap = StrokeCap.Round)
  if (isRealLifeMe && !highContrast) {
    val watchPos = Offset((skeleton.lElbow.x + skeleton.lHand.x) * 0.52f, (skeleton.lElbow.y + skeleton.lHand.y) * 0.52f)
    drawCircle(color = Color(0xFF0F172A), radius = 4.6f * u, center = watchPos)
    drawCircle(color = Color(0xFF38BDF8), radius = 2.6f * u, center = watchPos)
  }
  drawLine(armorColor.copy(alpha = 0.9f), skeleton.rShoulder, skeleton.rElbow, strokeWidth = bodyStroke * 0.85f, cap = StrokeCap.Round)
  drawLine(secondaryColor, skeleton.rElbow, skeleton.rHand, strokeWidth = bodyStroke * 0.78f, cap = StrokeCap.Round)

  // Pack-a-Tier aura around active weapon
  if (packTier >= 2 && dynamicGlow) {
    val tierCol = if (packTier >= 3) Color(0xFFFFD54F) else Color(0xFFE040FB)
    drawLine(tierCol.copy(alpha = 0.38f), skeleton.rHand, skeleton.weaponTip, strokeWidth = 14f * u, cap = StrokeCap.Round)
  }

  // Character Hands (Skin / Glove Base + Knuckles)
  val handBaseColor = when {
    outfitId.contains("doom") || outfitId.contains("doomsday") -> Color(0xFF90A4AE)
    outfitId.contains("sammy") || isRealLifeMe -> Color(0xFFD7CCC8)
    outfitId.contains("nana") -> Color(0xFFF5EBE0)
    else -> secondaryColor
  }
  // Left Hand Grip
  drawCircle(handBaseColor, radius = 4.2f * u, center = skeleton.lHand)
  drawCircle(primaryColor, radius = 2.4f * u, center = skeleton.lHand)
  // Right Hand Grip
  drawCircle(handBaseColor, radius = 4.2f * u, center = skeleton.rHand)
  drawCircle(primaryColor, radius = 2.4f * u, center = skeleton.rHand)

  // Character Weapon Rendering (Outfits, Wonder Weapons & Custom Loadouts)
  val isDoomRig = outfitId.contains("doom") || outfitId.contains("doomsday")
  val isSammyRig = outfitId.contains("sammy") || weaponId.contains("guitar")
  val isNanaRig = outfitId.contains("nana") || weaponId.contains("palette")
  val isRayGunRig = wonderKind == WonderWeaponKind.RAY_GUN_MK1 ||
    wonderKind == WonderWeaponKind.RAY_GUN_MK2 ||
    wonderKind == WonderWeaponKind.RAY_NOVA_MK3 ||
    wonderKind == WonderWeaponKind.RAY_SPHERE_OVERDRIVE ||
    weaponId.contains("ray")
  val isThunderRig = wonderKind == WonderWeaponKind.THUNDERGUN ||
    wonderKind == WonderWeaponKind.LIBERTY_WUNDERWAFFE ||
    wonderKind == WonderWeaponKind.GATE_HORIZON_CANNON
  val isSwordRig = wonderKind == WonderWeaponKind.SWORD_CRUCIBLE_BLADE ||
    wonderKind == WonderWeaponKind.SWORD_APOTHICON ||
    wonderKind == WonderWeaponKind.SWORD_KEEPER ||
    wonderKind == WonderWeaponKind.SWORD_FULGOR_RUNIC ||
    wonderKind == WonderWeaponKind.SWORD_KYBER_DUAL ||
    archetype == "starblade" ||
    weaponId.contains("blade") ||
    weaponId.contains("sword")

  when {
    isDoomRig -> {
      // Rotating Emerald Arcane Sigil Disc at Left Hand
      drawCircle(Color(0xFF00E676).copy(alpha = 0.35f), radius = 12f * u, center = skeleton.lHand)
      drawCircle(Color(0xFF00E676), radius = 12f * u, center = skeleton.lHand, style = Stroke(width = 1.8f * u))
      drawCircle(Color.White, radius = 3.2f * u, center = skeleton.lHand)
      // Latverian Titanium Scepter from Right Hand to Weapon Tip
      drawLine(Color(0xFF263238), skeleton.rHand, skeleton.weaponTip, strokeWidth = 5.2f * u, cap = StrokeCap.Round)
      drawLine(Color(0xFFB0BEC5), skeleton.rHand, skeleton.weaponTip, strokeWidth = 3.2f * u, cap = StrokeCap.Round)
      drawLine(Color(0xFF00E676), skeleton.rHand, skeleton.weaponTip, strokeWidth = 1.6f * u, cap = StrokeCap.Round)
      // Swirling Emerald Energy Sphere & Sparks
      drawCircle(Color(0xFFFFD54F), radius = 6.5f * u, center = skeleton.weaponTip, style = Stroke(width = 1.8f * u))
      drawCircle(Color(0xFF00E676), radius = 5.5f * u, center = skeleton.weaponTip)
      drawCircle(Color(0xFFB9F6CA), radius = 2.4f * u, center = skeleton.weaponTip)
    }
    isSammyRig -> {
      // Sonic Rhythm Guitar Slung Between Hands
      val gBody = Offset((skeleton.lHand.x + skeleton.rHand.x) * 0.5f, (skeleton.lHand.y + skeleton.rHand.y) * 0.5f + 4f * u)
      drawCircle(Color(0xFF4E342E), radius = 9f * u, center = gBody)
      drawCircle(Color(0xFFFF5722), radius = 9f * u, center = gBody, style = Stroke(width = 1.8f * u))
      drawCircle(Color(0xFF212121), radius = 3.8f * u, center = gBody)
      // Neck & Fretboard to Left Hand
      drawLine(Color(0xFF5D4037), gBody, skeleton.lHand, strokeWidth = 4.2f * u, cap = StrokeCap.Round)
      // Glowing Neon Strings to Right Hand
      drawLine(Color(0xFF00E5FF), skeleton.lHand, skeleton.rHand, strokeWidth = 1.6f * u)
      drawLine(Color(0xFFFFD54F), skeleton.lHand, skeleton.weaponTip, strokeWidth = 2.2f * u)
    }
    isNanaRig -> {
      // Birch Painter's Palette in Left Hand
      val palPos = Offset(skeleton.lHand.x - 4f * u, skeleton.lHand.y + 3f * u)
      drawCircle(Color(0xFFD7CCC8), radius = 8.5f * u, center = palPos)
      drawCircle(Color(0xFF8D6E63), radius = 8.5f * u, center = palPos, style = Stroke(width = 1.4f * u))
      // Colorful Pigment Dots
      drawCircle(Color(0xFFE040FB), radius = 1.8f * u, center = Offset(palPos.x - 3f * u, palPos.y - 3f * u))
      drawCircle(Color(0xFFFFD54F), radius = 1.8f * u, center = Offset(palPos.x + 3f * u, palPos.y - 3f * u))
      drawCircle(Color(0xFF00E5FF), radius = 1.8f * u, center = Offset(palPos.x, palPos.y + 3f * u))
      // Golden Quill Brush in Right Hand extending to Weapon Tip
      drawLine(Color(0xFFFFD54F), skeleton.rHand, skeleton.weaponTip, strokeWidth = 3.4f * u, cap = StrokeCap.Round)
      drawCircle(Color.White, radius = 2.6f * u, center = skeleton.weaponTip)
    }
    isRayGunRig -> {
      // Retro Ray Gun with Dish Fins & Green Plasma Core
      drawLine(Color(0xFFC62828), skeleton.rHand, skeleton.weaponTip, strokeWidth = 5.2f * u, cap = StrokeCap.Round)
      drawCircle(Color(0xFFFFD54F), radius = 6.2f * u, center = skeleton.weaponTip, style = Stroke(width = 1.6f * u))
      drawCircle(Color(0xFF00E676), radius = 3.8f * u, center = skeleton.weaponTip)
      // Zap Prongs
      drawLine(Color(0xFFFFD54F), skeleton.weaponTip, Offset(skeleton.weaponTip.x + 4f * u, skeleton.weaponTip.y - 3f * u), strokeWidth = 1.8f * u)
      drawLine(Color(0xFFFFD54F), skeleton.weaponTip, Offset(skeleton.weaponTip.x + 4f * u, skeleton.weaponTip.y + 3f * u), strokeWidth = 1.8f * u)
    }
    isThunderRig -> {
      // Flared Horn Blast Nozzle & Dual Pressure Tubes
      drawLine(Color(0xFF37474F), skeleton.rHand, skeleton.weaponTip, strokeWidth = 6.8f * u, cap = StrokeCap.Round)
      drawLine(Color(0xFF00E5FF), skeleton.rHand, skeleton.weaponTip, strokeWidth = 2.4f * u, cap = StrokeCap.Round)
      drawCircle(Color(0xFF78909C), radius = 6.8f * u, center = skeleton.weaponTip)
      drawCircle(Color(0xFF00E5FF), radius = 3.8f * u, center = skeleton.weaponTip)
    }
    isSwordRig -> {
      val bladeCol = if (wonderKind == WonderWeaponKind.SWORD_CRUCIBLE_BLADE) Color(0xFFFF1744) else primaryColor
      if (dynamicGlow) {
        drawLine(bladeCol.copy(alpha = 0.35f), skeleton.rHand, skeleton.weaponTip, strokeWidth = 12f * u, cap = StrokeCap.Round)
      }
      drawLine(bladeCol, skeleton.rHand, skeleton.weaponTip, strokeWidth = 6.8f * u, cap = StrokeCap.Round)
      drawLine(Color.White, skeleton.rHand, skeleton.weaponTip, strokeWidth = 2.8f * u, cap = StrokeCap.Round)
      // Crossguard
      drawLine(secondaryColor, Offset(skeleton.rHand.x - 5f * u, skeleton.rHand.y + 4f * u), Offset(skeleton.rHand.x + 5f * u, skeleton.rHand.y - 4f * u), strokeWidth = 4.2f * u, cap = StrokeCap.Round)
    }
    archetype == "biomorph" -> {
      if (dynamicGlow) {
        drawLine(Color(0xFFFF1744).copy(alpha = 0.35f), skeleton.rHand, skeleton.weaponTip, strokeWidth = 13f * u, cap = StrokeCap.Round)
      }
      drawLine(Color(0xFFFF3D71), skeleton.rHand, skeleton.weaponTip, strokeWidth = 7f * u, cap = StrokeCap.Round)
      drawCircle(Color(0xFF00E5FF).copy(alpha = 0.45f), radius = 10f * u, center = skeleton.lHand, style = Stroke(width = 2.5f * u))
      drawLine(Color(0xFF00E5FF), skeleton.lHand, Offset(skeleton.lHand.x - 13f * u, skeleton.lHand.y + 11f * u), strokeWidth = 3.8f * u, cap = StrokeCap.Round)
    }
    archetype == "infernal" -> {
      for (c in -1..1) {
        val ox = c * 4.2f * u
        val oy = c * 3.0f * u
        drawLine(Color(0xFFFFAB40), Offset(skeleton.rHand.x + ox, skeleton.rHand.y + oy), Offset(skeleton.weaponTip.x + ox, skeleton.weaponTip.y + oy), strokeWidth = 2.8f * u, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFD54F), Offset(skeleton.lHand.x + ox * 0.7f, skeleton.lHand.y + oy * 0.7f), Offset(skeleton.lHand.x - 15f * u + ox, skeleton.lHand.y + 12f * u + oy), strokeWidth = 2.4f * u, cap = StrokeCap.Round)
      }
    }
    archetype == "chrono" -> {
      drawLine(Color(0xFFB0BEC5), skeleton.rHand, skeleton.weaponTip, strokeWidth = 4.2f * u, cap = StrokeCap.Round)
      if (dynamicGlow) {
        drawCircle(Color(0xFF448AFF).copy(alpha = 0.4f), radius = 9.5f * u, center = skeleton.weaponTip)
      }
      drawCircle(Color(0xFFFFD54F), radius = 5f * u, center = skeleton.weaponTip)
    }
    else -> {
      // Tactical Assault Rifle Model (Receiver, Mag, Optic, Barrel & Muzzle)
      drawLine(Color(0xFF37474F), skeleton.rElbow, skeleton.rHand, strokeWidth = 5.2f * u, cap = StrokeCap.Round)
      drawLine(Color(0xFF263238), skeleton.rHand, skeleton.weaponTip, strokeWidth = 5.2f * u, cap = StrokeCap.Round)
      drawLine(primaryColor, skeleton.rHand, skeleton.weaponTip, strokeWidth = 3.2f * u, cap = StrokeCap.Round)
      // Top Optic Holo Sight
      val midGun = Offset((skeleton.rHand.x + skeleton.weaponTip.x) * 0.5f, (skeleton.rHand.y + skeleton.weaponTip.y) * 0.5f - 2f * u)
      drawCircle(Color(0xFF00E5FF), radius = 2.4f * u, center = midGun)
      // Muzzle Brake Tip
      drawCircle(secondaryColor, radius = 3.4f * u, center = skeleton.weaponTip)
    }
  }
  if (specialEditionAccent != null && !highContrast) {
    drawLine(specialEditionAccent.copy(alpha = 0.65f), skeleton.rHand, skeleton.weaponTip, strokeWidth = 8.4f * u, cap = StrokeCap.Round)
    drawCircle(specialEditionAccent, radius = 5.5f * u, center = skeleton.weaponTip, style = Stroke(width = 1.8f * u))
    drawCircle(specialEditionAccent.copy(alpha = 0.72f), radius = 3.2f * u, center = skeleton.chest)
  }
  if (meleeSwingActive) {
    val slashCol = meleeSlashColor ?: specialEditionAccent ?: primaryColor
    val swingTip = Offset(skeleton.lHand.x + 28f * u, skeleton.lHand.y - 18f * u)
    val arcStart = Offset(skeleton.lHand.x - 16f * u, skeleton.lHand.y + 18f * u)
    val arcEnd = Offset(skeleton.rHand.x + 26f * u, skeleton.rHand.y - 24f * u)
    val cleaveArc = Path().apply {
      moveTo(arcStart.x, arcStart.y)
      quadraticTo(skeleton.chest.x + 14f * u, skeleton.chest.y - 36f * u, arcEnd.x, arcEnd.y)
    }
    drawPath(cleaveArc, color = slashCol.copy(alpha = 0.55f), style = Stroke(width = 9f * u, cap = StrokeCap.Round))
    drawPath(cleaveArc, color = Color.White.copy(alpha = 0.88f), style = Stroke(width = 3.2f * u, cap = StrokeCap.Round))
    when (meleeArchetypeTag) {
      "claws" -> {
        for (c in -1..1) {
          drawLine(slashCol, Offset(skeleton.lHand.x, skeleton.lHand.y + c * 3f * u), Offset(swingTip.x, swingTip.y + c * 4f * u), strokeWidth = 2.6f * u, cap = StrokeCap.Round)
        }
      }
      "axe" -> {
        drawLine(Color(0xFFB0BEC5), skeleton.lHand, swingTip, strokeWidth = 3.6f * u, cap = StrokeCap.Round)
        drawCircle(slashCol, radius = 6.5f * u, center = swingTip)
      }
      "chains" -> {
        drawLine(Color(0xFFFF6D00), skeleton.lHand, swingTip, strokeWidth = 3.0f * u, cap = StrokeCap.Round)
        drawLine(slashCol, swingTip, arcEnd, strokeWidth = 4.2f * u, cap = StrokeCap.Round)
      }
      "knuckles" -> {
        drawCircle(slashCol.copy(alpha = 0.65f), radius = 9.5f * u, center = skeleton.lHand)
        drawCircle(Color.White, radius = 5.5f * u, center = skeleton.lHand, style = Stroke(width = 1.8f * u))
      }
      else -> {
        drawLine(slashCol, skeleton.lHand, swingTip, strokeWidth = 5.2f * u, cap = StrokeCap.Round)
        drawLine(Color.White, skeleton.lHand, swingTip, strokeWidth = 2.0f * u, cap = StrokeCap.Round)
      }
    }
  }

  // Helmet / Head + Archetype / Batman Cowl / Spider-Man Lenses
  val headR = 13.5f * u
  val headFill = when {
    isSpiderMan && outfitId != "spiderman_v2" -> Color(0xFFB71C1C)
    isIronMan -> Color(0xFFC62828)
    isFlash -> Color(0xFFD50000)
    isSuperman -> Color(0xFF1A237E)
    isGreenLantern -> Color(0xFF0A2416)
    isAbyss -> Color(0xFF1D0C2B)
    else -> Color(0xFF0E1629)
  }
  if (isFlash) {
    val wingCol = if (outfitId == "flash_v3") Color(0xFF00E5FF) else Color(0xFFFFD54F)
    drawLine(wingCol, Offset(skeleton.head.x - 13f * u, skeleton.head.y), Offset(skeleton.head.x - 20f * u, skeleton.head.y - 10f * u), strokeWidth = 3.0f * u, cap = StrokeCap.Round)
    drawLine(wingCol, Offset(skeleton.head.x + 13f * u, skeleton.head.y), Offset(skeleton.head.x + 20f * u, skeleton.head.y - 10f * u), strokeWidth = 3.0f * u, cap = StrokeCap.Round)
  }
  if (isBatman) {
    val cowlCol = Color(0xFF0E1629)
    val rimCol = if (highContrast) Color.White else armorColor
    val lEar = Path().apply {
      moveTo(skeleton.head.x - 10.5f * u, skeleton.head.y - 6.5f * u)
      lineTo(skeleton.head.x - 8f * u, skeleton.head.y - 22f * u)
      lineTo(skeleton.head.x - 3f * u, skeleton.head.y - 11f * u)
      close()
    }
    val rEar = Path().apply {
      moveTo(skeleton.head.x + 10.5f * u, skeleton.head.y - 6.5f * u)
      lineTo(skeleton.head.x + 8f * u, skeleton.head.y - 22f * u)
      lineTo(skeleton.head.x + 3f * u, skeleton.head.y - 11f * u)
      close()
    }
    drawPath(lEar, color = cowlCol)
    drawPath(rEar, color = cowlCol)
    drawPath(lEar, color = rimCol, style = Stroke(width = 1.8f * u))
    drawPath(rEar, color = rimCol, style = Stroke(width = 1.8f * u))
  }
  drawCircle(color = headFill, radius = headR, center = skeleton.head)
  drawCircle(color = if (highContrast) Color.White else armorColor, radius = headR, center = skeleton.head, style = Stroke(width = (if (highContrast) 3.4f else 2.6f) * u))
  if (archetype == "infernal" && !isBatman && !isIronMan && !isAbyss) {
    drawLine(Color(0xFFFFAB40), Offset(skeleton.head.x - 7.5f * u, skeleton.head.y - 11f * u), Offset(skeleton.head.x + 7.5f * u, skeleton.head.y - 11f * u), strokeWidth = 3f * u, cap = StrokeCap.Round)
  }
  if (isSpiderMan) {
    val lensCol = visorColorOverride ?: Color.White
    val lEye = Path().apply {
      moveTo(skeleton.head.x - 9f * u, skeleton.head.y - 5f * u)
      lineTo(skeleton.head.x - 1.8f * u, skeleton.head.y - 1f * u)
      lineTo(skeleton.head.x - 7.5f * u, skeleton.head.y + 3.2f * u)
      close()
    }
    val rEye = Path().apply {
      moveTo(skeleton.head.x + 9.5f * u, skeleton.head.y - 5f * u)
      lineTo(skeleton.head.x + 2.5f * u, skeleton.head.y - 1f * u)
      lineTo(skeleton.head.x + 8f * u, skeleton.head.y + 3.2f * u)
      close()
    }
    drawPath(lEye, color = lensCol)
    drawPath(rEye, color = lensCol)
    drawPath(lEye, color = Color.Black, style = Stroke(width = 1.4f * u))
    drawPath(rEye, color = Color.Black, style = Stroke(width = 1.4f * u))
  } else if (isBatman) {
    val cowlEye = visorColorOverride ?: Color.White
    drawLine(cowlEye, Offset(skeleton.head.x - 7.5f * u, skeleton.head.y - 2.4f * u), Offset(skeleton.head.x - 1.8f * u, skeleton.head.y - 0.8f * u), strokeWidth = 2.8f * u, cap = StrokeCap.Round)
    drawLine(cowlEye, Offset(skeleton.head.x + 2.4f * u, skeleton.head.y - 0.8f * u), Offset(skeleton.head.x + 8.2f * u, skeleton.head.y - 2.4f * u), strokeWidth = 2.8f * u, cap = StrokeCap.Round)
  } else if (isGreenLantern) {
    val maskCol = Color(0xFF00E676)
    drawLine(maskCol, Offset(skeleton.head.x - 8.2f * u, skeleton.head.y - 1.8f * u), Offset(skeleton.head.x + 8.2f * u, skeleton.head.y - 1.8f * u), strokeWidth = 4.8f * u, cap = StrokeCap.Round)
    drawCircle(Color.White, radius = 2.0f * u, center = Offset(skeleton.head.x - 4.2f * u, skeleton.head.y - 1.8f * u))
    drawCircle(Color.White, radius = 2.0f * u, center = Offset(skeleton.head.x + 4.2f * u, skeleton.head.y - 1.8f * u))
  } else if (isRealLifeMe) {
    val frameCol = visorColorOverride ?: Color(0xFFE2E8F0)
    drawLine(Color(0xFF1E293B), Offset(skeleton.head.x - 8.2f * u, skeleton.head.y - 11f * u), Offset(skeleton.head.x + 8.2f * u, skeleton.head.y - 11f * u), strokeWidth = 3.6f * u, cap = StrokeCap.Round)
    drawRect(color = frameCol, topLeft = Offset(skeleton.head.x - 8.2f * u, skeleton.head.y - 5f * u), size = androidx.compose.ui.geometry.Size(6.6f * u, 5f * u), style = Stroke(width = 1.6f * u))
    drawRect(color = frameCol, topLeft = Offset(skeleton.head.x + 1.6f * u, skeleton.head.y - 5f * u), size = androidx.compose.ui.geometry.Size(6.6f * u, 5f * u), style = Stroke(width = 1.6f * u))
    drawLine(frameCol, Offset(skeleton.head.x - 1.6f * u, skeleton.head.y - 2.4f * u), Offset(skeleton.head.x + 1.6f * u, skeleton.head.y - 2.4f * u), strokeWidth = 1.6f * u)
  } else if (isDeadSpaceRig) {
    val barCol = visorColorOverride ?: Color(0xFF00E5FF)
    for (b in -1..1) {
      val vx = skeleton.head.x + b * 4.4f * u
      drawLine(barCol, Offset(vx, skeleton.head.y - 6.8f * u), Offset(vx, skeleton.head.y + 5.2f * u), strokeWidth = 2.6f * u, cap = StrokeCap.Round)
    }
  } else if (isGammaHulk) {
    val gCol = Color(0xFF00E676)
    drawLine(gCol, Offset(skeleton.head.x - 8f * u, skeleton.head.y - 10f * u), Offset(skeleton.head.x - 11f * u, skeleton.head.y - 19f * u), strokeWidth = 3.2f * u, cap = StrokeCap.Round)
    drawLine(gCol, Offset(skeleton.head.x, skeleton.head.y - 12f * u), Offset(skeleton.head.x, skeleton.head.y - 22f * u), strokeWidth = 3.4f * u, cap = StrokeCap.Round)
    drawLine(gCol, Offset(skeleton.head.x + 8f * u, skeleton.head.y - 10f * u), Offset(skeleton.head.x + 11f * u, skeleton.head.y - 19f * u), strokeWidth = 3.2f * u, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFFEA00), radius = 2.3f * u, center = Offset(skeleton.head.x - 4.2f * u, skeleton.head.y - 1.5f * u))
    drawCircle(Color(0xFFFFEA00), radius = 2.3f * u, center = Offset(skeleton.head.x + 4.2f * u, skeleton.head.y - 1.5f * u))
  } else if (isSammyMusick) {
    val micCol = secondaryColor
    drawCircle(color = micCol, radius = 7.5f * u, center = skeleton.head, style = Stroke(width = 2.4f * u))
    drawLine(micCol, Offset(skeleton.head.x - 7f * u, skeleton.head.y + 4f * u), Offset(skeleton.head.x - 11f * u, skeleton.head.y + 12f * u), strokeWidth = 2.4f * u, cap = StrokeCap.Round)
  } else if (isNanaRoss) {
    val artCol = secondaryColor
    drawRect(color = artCol, topLeft = Offset(skeleton.head.x - 8f * u, skeleton.head.y - 12f * u), size = androidx.compose.ui.geometry.Size(16f * u, 5f * u), style = Stroke(width = 2.4f * u))
    drawCircle(Color(0xFFFFD54F), radius = 3f * u, center = Offset(skeleton.head.x, skeleton.head.y - 2f * u))
  } else if (isDoomsday) {
    val crestBone = secondaryColor
    val eyeGlow = visorColorOverride ?: Color(0xFFFF1744)
    drawLine(crestBone, Offset(skeleton.head.x - 6f * u, skeleton.head.y - 10f * u), Offset(skeleton.head.x - 9f * u, skeleton.head.y - 19f * u), strokeWidth = 3.0f * u, cap = StrokeCap.Round)
    drawLine(crestBone, Offset(skeleton.head.x, skeleton.head.y - 11f * u), Offset(skeleton.head.x, skeleton.head.y - 21f * u), strokeWidth = 3.2f * u, cap = StrokeCap.Round)
    drawLine(crestBone, Offset(skeleton.head.x + 6f * u, skeleton.head.y - 10f * u), Offset(skeleton.head.x + 9f * u, skeleton.head.y - 19f * u), strokeWidth = 3.0f * u, cap = StrokeCap.Round)
    drawLine(eyeGlow, Offset(skeleton.head.x - 7.5f * u, skeleton.head.y - 2.4f * u), Offset(skeleton.head.x - 2f * u, skeleton.head.y - 0.6f * u), strokeWidth = 2.8f * u, cap = StrokeCap.Round)
    drawLine(eyeGlow, Offset(skeleton.head.x + 2f * u, skeleton.head.y - 0.6f * u), Offset(skeleton.head.x + 7.5f * u, skeleton.head.y - 2.4f * u), strokeWidth = 2.8f * u, cap = StrokeCap.Round)
  } else {
    drawLine(
      color = visorColorOverride ?: secondaryColor,
      start = Offset(skeleton.head.x - 5f * u, skeleton.head.y - 1.6f * u),
      end = Offset(skeleton.head.x + 9f * u, skeleton.head.y - 1.6f * u),
      strokeWidth = 4.2f * u,
      cap = StrokeCap.Round,
    )
  }

  if (showBonesOverlay) {
    val hs = u.coerceIn(0.8f, 1.8f)
    drawLine(Color.White.copy(alpha = 0.75f), skeleton.pelvis, skeleton.chest, strokeWidth = 2f * hs)
    drawLine(Color.White.copy(alpha = 0.75f), skeleton.chest, skeleton.head, strokeWidth = 2f * hs)
    drawLine(Color.White.copy(alpha = 0.75f), skeleton.lShoulder, skeleton.lElbow, strokeWidth = 2f * hs)
    drawLine(Color.White.copy(alpha = 0.75f), skeleton.lElbow, skeleton.lHand, strokeWidth = 2f * hs)
    drawLine(Color.White.copy(alpha = 0.75f), skeleton.rShoulder, skeleton.rElbow, strokeWidth = 2f * hs)
    drawLine(Color.White.copy(alpha = 0.75f), skeleton.rElbow, skeleton.rHand, strokeWidth = 2f * hs)
    drawLine(Color.White.copy(alpha = 0.75f), skeleton.rHand, skeleton.weaponTip, strokeWidth = 2f * hs)
    drawLine(Color.White.copy(alpha = 0.75f), skeleton.lHip, skeleton.lKnee, strokeWidth = 2f * hs)
    drawLine(Color.White.copy(alpha = 0.75f), skeleton.lKnee, skeleton.lFoot, strokeWidth = 2f * hs)
    drawLine(Color.White.copy(alpha = 0.75f), skeleton.rHip, skeleton.rKnee, strokeWidth = 2f * hs)
    drawLine(Color.White.copy(alpha = 0.75f), skeleton.rKnee, skeleton.rFoot, strokeWidth = 2f * hs)

    fun drawHandle(id: String, pt: Offset) {
      val isSel = id == selectedBoneId
      drawCircle(
        color = if (isSel) Color(0xFFFFAB40) else Color(0xFF00E5FF),
        radius = (if (isSel) 9.5f else 6.2f) * hs,
        center = pt,
      )
      drawCircle(
        color = Color(0xFF070A12),
        radius = (if (isSel) 3.8f else 2.4f) * hs,
        center = pt,
      )
    }
    drawHandle("torso", skeleton.chest)
    drawHandle("head", skeleton.head)
    drawHandle("lUpperArm", skeleton.lElbow)
    drawHandle("lForearm", skeleton.lHand)
    drawHandle("rUpperArm", skeleton.rElbow)
    drawHandle("rForearm", skeleton.rHand)
    drawHandle("lThigh", skeleton.lKnee)
    drawHandle("lShin", skeleton.lFoot)
    drawHandle("rThigh", skeleton.rKnee)
    drawHandle("rShin", skeleton.rFoot)
    drawHandle("weaponAngle", skeleton.weaponTip)
  }
  } catch (t: Throwable) {
    android.util.Log.e("RigRenderer", "Error drawing rig character", t)
  }
}

fun DrawScope.drawArenaHostile(
  center: Offset,
  worldId: String,
  isElite: Boolean,
  stasisActive: Boolean,
  hp: Int,
  maxHp: Int,
  animPhase: Float,
  archetype: String = "standard",
  isBoss: Boolean = false,
  reduceMotion: Boolean = false,
  highContrast: Boolean = false,
  dynamicGlow: Boolean = true,
  overrideColor: Color? = null,
  scale: Float = 1.0f,
  armor: Int = 0,
  maxArmor: Int = 0,
  immuneColors: List<Color> = emptyList(),
) {
  try {
    if (!center.x.isFinite() || !center.y.isFinite()) return
    val effScale = if (scale.isFinite()) scale.coerceIn(0.55f, 1.85f) else 1.0f
    // Character-comparable articulated size (player = 88f, bots = 68f, hostiles = 64f..88f)
    val charPx = when {
      isBoss -> 88f
      archetype in setOf("mech", "clockwork_automaton", "ultron_sentry", "blackgate_enforcer", "b2_super_droid", "super_battle_droid", "dark_trooper", "zed_fleshpound", "zed_scrake", "ds_brute", "mk_shokan", "sentinel_titan", "droideka_shield") -> 78f
      isElite -> 74f
      archetype == "rusher" || archetype == "water_hive_swarm" || archetype == "zed_cyst" || archetype == "ds_leaper" || archetype == "b1_battle_droid" -> 60f
      else -> 64f
    } * effScale
    val baseRadius = charPx * 0.44f
    val inkBlack = Color(0xFF05070C)
    val inkW = (2.8f * effScale).coerceAtLeast(1.8f)

    val primary = when {
      stasisActive -> Color(0xFFFFD54F)
      overrideColor != null -> overrideColor
      archetype == "boss_hydra" -> Color(0xFF00E5FF)
      archetype == "boss_croc" -> Color(0xFF00E676)
      archetype == "boss_venom" -> Color(0xFFE040FB)
      archetype == "boss_goblin" -> Color(0xFFFF6D00)
      archetype == "boss_bane" -> Color(0xFF00E676)
      archetype == "boss_vader" -> Color(0xFFFF1744)
      archetype == "boss_darth_maul" -> Color(0xFFFF1744)
      archetype == "boss_starkiller" -> Color(0xFF40C4FF)
      archetype == "boss_atst" -> Color(0xFFB0BEC5)
      archetype == "boss_shao_kahn" -> Color(0xFFFFD54F)
      archetype == "boss_goro" -> Color(0xFFFF6D00)
      archetype == "boss_hivemind" -> Color(0xFFFF5722)
      archetype == "boss_h1z1_jugg" -> Color(0xFF76FF03)
      archetype == "boss_ultron" -> Color(0xFFFF3D71)
      archetype == "boss_thanos" -> Color(0xFFE040FB)
      archetype == "boss_abomination" -> Color(0xFF00E676)
      archetype == "stormtrooper" -> Color(0xFFECEFF1)
      archetype == "b1_battle_droid" -> Color(0xFFD7CCC8)
      archetype == "droideka_shield" -> Color(0xFF00E5FF)
      archetype == "mk_shokan" -> Color(0xFFFFAB40)
      archetype == "mk_tarkatan" -> Color(0xFFFF3D71)
      archetype == "mk_cyber_lin_kuei" -> Color(0xFF00E5FF)
      archetype == "ds_leaper" -> Color(0xFFFFAB40)
      archetype == "ds_brute" -> Color(0xFFFF3D71)
      archetype == "h1z1_raider" -> Color(0xFF76FF03)
      archetype == "hydra_trooper" -> Color(0xFF00E676)
      archetype == "sentinel_titan" -> Color(0xFFE040FB)
      archetype == "sith_acolyte" -> Color(0xFFFF3D71)
      archetype == "b2_super_droid" || archetype == "super_battle_droid" -> Color(0xFF90A4AE)
      archetype == "dark_trooper" -> Color(0xFFFF5252)
      archetype == "mandalorian" || archetype == "beskar_mandalorian" -> Color(0xFFFFD54F)
      archetype == "mech" || archetype == "boss_mech" || archetype == "ultron_sentry" -> Color(0xFFFF8F00)
      archetype == "blackwatch" -> Color(0xFFD50000)
      archetype == "gentek_mutant" -> Color(0xFFFF1744)
      archetype == "symbiote_stalker" -> Color(0xFFE040FB)
      archetype == "oscorp_goblin_drone" -> Color(0xFF76FF03)
      archetype == "arkham_thug" || archetype == "blackgate_enforcer" -> Color(0xFF448AFF)
      archetype == "joker_wild" -> Color(0xFFAA00FF)
      archetype == "reaper_conduit" -> Color(0xFF00E5FF)
      archetype == "water_hive_swarm" -> Color(0xFF00E676)
      archetype == "dup_conduit" -> Color(0xFFFF9100)
      archetype == "necromorph" -> Color(0xFFFF6D00)
      archetype == "clockwork_automaton" -> Color(0xFFFFD54F)
      archetype == "cosmic_raider" -> Color(0xFFAA00FF)
      archetype == "rift_phantom" -> Color(0xFF00E5FF)
      archetype == "boss_patriarch" -> Color(0xFF00E676)
      archetype == "zed_fleshpound" -> Color(0xFFFF1744)
      archetype == "zed_scrake" -> Color(0xFFFFAB40)
      archetype == "zed_gorefast" -> Color(0xFFFF3D71)
      archetype == "zed_cyst" -> Color(0xFF76FF03)
      archetype == "slasher" -> Color(0xFFFF3D71)
      archetype == "trooper" -> Color(0xFF7C4DFF)
      isElite -> Color(0xFFFF1744)
      worldId == "sector_star_wars_nexus" -> Color(0xFFFFD54F)
      worldId == "mortal_kombat_onslaught" -> Color(0xFFFF3D71)
      worldId == "dead_space_ishimura" -> Color(0xFF00E5FF)
      worldId == "h1z1_outbreak" -> Color(0xFF76FF03)
      worldId == "marvel_multiverse_alliance" -> Color(0xFF00E676)
      worldId == "gotham_arkham" -> Color(0xFFFFD54F)
      worldId == "spiderverse_queens" -> Color(0xFFE53935)
      worldId == "stark_orbital" -> Color(0xFFFF3D71)
      worldId == "empire_city_infamous" -> Color(0xFF00E5FF)
      worldId == "ship_of_heroes_apotheosis" -> Color(0xFFE040FB)
      worldId == "mr_crossover_nexus" -> Color(0xFF00E676)
      worldId == "sector_zero" -> Color(0xFF00E676)
      worldId == "blacklight_conduit" -> Color(0xFFE040FB)
      worldId == "hellbreaker_citadel" -> Color(0xFFFF6D00)
      worldId == "chrono_vault" -> Color(0xFF448AFF)
      else -> Color(0xFFFF3D71)
    }

    val suitBase = when (archetype) {
      "stormtrooper" -> Color(0xFFCFD8DC)
      "b1_battle_droid" -> Color(0xFF4A3D2E)
      "droideka_shield", "mk_cyber_lin_kuei", "sentinel_titan", "boss_ultron" -> Color(0xFF1A233A)
      "boss_vader", "boss_darth_maul", "dark_trooper" -> Color(0xFF141824)
      "dup_conduit" -> Color(0xFF28221D)
      "mech", "boss_mech", "clockwork_automaton", "ultron_sentry" -> Color(0xFF1F273B)
      "symbiote_stalker", "boss_venom", "boss_thanos" -> Color(0xFF1A0F2E)
      "necromorph", "slasher", "zed_gorefast", "zed_fleshpound", "ds_leaper", "ds_brute", "boss_hivemind", "mk_tarkatan" -> Color(0xFF2B1316)
      "zed_scrake", "boss_patriarch", "hydra_trooper", "h1z1_raider", "boss_h1z1_jugg", "boss_abomination" -> Color(0xFF1B2420)
      "zed_cyst", "water_hive_swarm" -> Color(0xFF0C2A21)
      "mandalorian", "beskar_mandalorian", "mk_shokan", "boss_shao_kahn", "boss_goro" -> Color(0xFF2A221A)
      else -> Color(0xFF162038)
    }
    val secondaryTrim = when (archetype) {
      "stormtrooper" -> Color(0xFF263238)
      "boss_venom", "symbiote_stalker" -> Color(0xFFFFFFFF)
      "dup_conduit" -> Color(0xFF00E5FF)
      "boss_starkiller", "mandalorian", "beskar_mandalorian", "droideka_shield", "mk_cyber_lin_kuei" -> Color(0xFF40C4FF)
      "boss_croc", "boss_bane", "mk_shokan", "boss_shao_kahn", "boss_goro" -> Color(0xFFFFAB40)
      "zed_fleshpound", "boss_thanos" -> Color(0xFFFFD54F)
      "zed_scrake", "ds_brute", "boss_hivemind", "boss_darth_maul" -> Color(0xFFFF3D71)
      "boss_patriarch" -> Color(0xFFFF1744)
      "blackwatch" -> Color(0xFFECEFF1)
      else -> Color(0xFF00E5FF)
    }

    val stride = if (reduceMotion) 0f else sin(animPhase)
    val armSwing = if (reduceMotion) 0f else cos(animPhase) * charPx * 0.08f
    val wobble = stride * 4.5f * effScale

    val footY = center.y + charPx * 0.44f
    val hipY = center.y + charPx * 0.14f
    val shoulderY = center.y - charPx * 0.18f
    val headCenter = Offset(center.x, center.y - charPx * 0.34f)
    val torsoW = charPx * (if (isBoss) 0.46f else if (archetype in setOf("mech", "boss_mech", "blackgate_enforcer", "zed_fleshpound", "zed_scrake")) 0.44f else 0.34f)
    val torsoH = hipY - shoulderY

    // 1. 2.5D Grounded contact shadow & elite/armor ring
    drawOval(
      color = Color.Black.copy(alpha = 0.48f),
      topLeft = Offset(center.x - torsoW * 0.85f, footY - 4f * effScale),
      size = Size(torsoW * 1.7f, 11f * effScale),
    )
    if (dynamicGlow) {
      drawCircle(primary.copy(alpha = if (isBoss) 0.28f else 0.16f), radius = charPx * 0.56f, center = center)
    }
    if (isBoss || highContrast || armor > 0) {
      drawOval(
        color = (if (highContrast) Color.White else if (armor > 0 && !isBoss) Color(0xFF90CAF9) else primary)
          .copy(alpha = if (highContrast) 0.85f else 0.62f),
        topLeft = Offset(center.x - charPx * 0.46f, footY - 11f * effScale),
        size = Size(charPx * 0.92f, 20f * effScale),
        style = Stroke(width = (if (highContrast) 3f else 2.2f) * effScale),
      )
    }

    // 2. Back Cape / Jet-glider behind humanoid torso
    if (archetype in setOf("boss_vader", "sith_acolyte", "boss_starkiller", "mandalorian", "beskar_mandalorian", "oscorp_goblin_drone", "boss_goblin")) {
      val capePath = Path().apply {
        moveTo(center.x - torsoW * 0.48f, shoulderY)
        lineTo(center.x + torsoW * 0.48f, shoulderY)
        lineTo(center.x + torsoW * 0.78f + wobble * 0.4f, footY - 4f * effScale)
        lineTo(center.x - torsoW * 0.78f + wobble * 0.4f, footY - 4f * effScale)
        close()
      }
      drawPath(capePath, color = Color(0xFF0A0D18))
      drawPath(capePath, color = primary.copy(alpha = 0.8f), style = Stroke(width = 2f * effScale))
    }

    // 3. Articulated Legs + Oval Boots with comic black ink outlines
    val legStroke = charPx * 0.12f
    val lHip = Offset(center.x - torsoW * 0.28f, hipY - 2f * effScale)
    val rHip = Offset(center.x + torsoW * 0.28f, hipY - 2f * effScale)
    val lFoot = Offset(center.x - torsoW * 0.34f + stride * charPx * 0.08f, footY)
    val rFoot = Offset(center.x + torsoW * 0.34f - stride * charPx * 0.08f, footY)
    val lKnee = Offset((lHip.x + lFoot.x) * 0.5f - 2f * effScale, (lHip.y + lFoot.y) * 0.5f)
    val rKnee = Offset((rHip.x + rFoot.x) * 0.5f + 2f * effScale, (rHip.y + rFoot.y) * 0.5f)

    // Ink backing legs + colored legs
    for ((hPt, kPt, fPt) in listOf(Triple(lHip, lKnee, lFoot), Triple(rHip, rKnee, rFoot))) {
      drawLine(inkBlack, hPt, kPt, strokeWidth = legStroke + inkW * 1.4f, cap = StrokeCap.Round)
      drawLine(inkBlack, kPt, fPt, strokeWidth = legStroke + inkW * 1.4f, cap = StrokeCap.Round)
      drawLine(suitBase, hPt, kPt, strokeWidth = legStroke, cap = StrokeCap.Round)
      drawLine(primary.copy(alpha = 0.85f), kPt, fPt, strokeWidth = legStroke * 0.9f, cap = StrokeCap.Round)
      // Oval boot matching RigMathAndRenderer hero boots
      drawOval(
        color = primary,
        topLeft = Offset(fPt.x - legStroke * 0.72f, fPt.y - legStroke * 0.4f),
        size = Size(legStroke * 1.45f, legStroke * 0.85f),
      )
      drawOval(
        color = inkBlack,
        topLeft = Offset(fPt.x - legStroke * 0.72f, fPt.y - legStroke * 0.4f),
        size = Size(legStroke * 1.45f, legStroke * 0.85f),
        style = Stroke(width = inkW * 0.75f),
      )
    }

    // 4. Articulated Humanoid Torso (armored chest plate + comic ink outline + faction markings)
    val torsoTL = Offset(center.x - torsoW * 0.5f, shoulderY)
    drawRoundRect(
      color = suitBase,
      topLeft = torsoTL,
      size = Size(torsoW, torsoH),
      cornerRadius = CornerRadius(6f * effScale, 6f * effScale),
    )
    // Chest armor accent plate & waist belt
    drawRoundRect(
      color = primary.copy(alpha = 0.28f),
      topLeft = Offset(torsoTL.x + torsoW * 0.14f, torsoTL.y + torsoH * 0.12f),
      size = Size(torsoW * 0.72f, torsoH * 0.45f),
      cornerRadius = CornerRadius(4f * effScale, 4f * effScale),
    )
    drawRect(
      color = secondaryTrim,
      topLeft = Offset(torsoTL.x, torsoTL.y + torsoH * 0.78f),
      size = Size(torsoW, torsoH * 0.16f),
    )
    drawRoundRect(
      color = inkBlack,
      topLeft = torsoTL,
      size = Size(torsoW, torsoH),
      cornerRadius = CornerRadius(6f * effScale, 6f * effScale),
      style = Stroke(width = inkW),
    )
    drawRoundRect(
      color = primary,
      topLeft = torsoTL,
      size = Size(torsoW, torsoH),
      cornerRadius = CornerRadius(6f * effScale, 6f * effScale),
      style = Stroke(width = 1.6f * effScale),
    )
    // Core reactor / chest emblem
    drawCircle(primary, radius = (if (isBoss) 5.5f else 3.8f) * effScale, center = Offset(center.x, shoulderY + torsoH * 0.36f))
    drawCircle(Color.White, radius = (if (isBoss) 2.5f else 1.7f) * effScale, center = Offset(center.x, shoulderY + torsoH * 0.36f))

    // Mech shoulder pylons
    if (archetype in setOf("mech", "boss_mech", "clockwork_automaton", "b2_super_droid", "super_battle_droid", "boss_atst", "ultron_sentry")) {
      val pylonColor = if (archetype == "clockwork_automaton") Color(0xFFFFD54F) else Color(0xFFFFAB40)
      drawLine(inkBlack, Offset(torsoTL.x, shoulderY), Offset(torsoTL.x - 4f * effScale, shoulderY - 12f * effScale), strokeWidth = 7f * effScale, cap = StrokeCap.Round)
      drawLine(pylonColor, Offset(torsoTL.x, shoulderY), Offset(torsoTL.x - 4f * effScale, shoulderY - 12f * effScale), strokeWidth = 4f * effScale, cap = StrokeCap.Round)
      drawLine(inkBlack, Offset(torsoTL.x + torsoW, shoulderY), Offset(torsoTL.x + torsoW + 4f * effScale, shoulderY - 12f * effScale), strokeWidth = 7f * effScale, cap = StrokeCap.Round)
      drawLine(pylonColor, Offset(torsoTL.x + torsoW, shoulderY), Offset(torsoTL.x + torsoW + 4f * effScale, shoulderY - 12f * effScale), strokeWidth = 4f * effScale, cap = StrokeCap.Round)
    }

    // 5. Articulated Arms + Archetype Weapons
    val lSh = Offset(center.x - torsoW * 0.52f, shoulderY + 3f * effScale)
    val rSh = Offset(center.x + torsoW * 0.52f, shoulderY + 3f * effScale)
    val lHand = Offset(center.x - torsoW * 0.85f, hipY + armSwing)
    val rHand = Offset(center.x + torsoW * 0.90f, hipY - armSwing)
    val armStroke = charPx * 0.105f
    drawLine(inkBlack, lSh, lHand, strokeWidth = armStroke + inkW * 1.2f, cap = StrokeCap.Round)
    drawLine(suitBase, lSh, lHand, strokeWidth = armStroke, cap = StrokeCap.Round)
    drawCircle(primary, radius = armStroke * 0.58f, center = lHand)
    drawLine(inkBlack, rSh, rHand, strokeWidth = armStroke + inkW * 1.2f, cap = StrokeCap.Round)
    drawLine(suitBase, rSh, rHand, strokeWidth = armStroke, cap = StrokeCap.Round)
    drawCircle(primary, radius = armStroke * 0.58f, center = rHand)

    when (archetype) {
      "sith_acolyte", "boss_vader" -> {
        val saberEnd = Offset(rHand.x + charPx * 0.34f, rHand.y - charPx * 0.42f + wobble * 0.4f)
        drawLine(Color(0xFFFF1744), rHand, saberEnd, strokeWidth = 5.5f * effScale, cap = StrokeCap.Round)
        drawLine(Color.White, rHand, saberEnd, strokeWidth = 2.1f * effScale, cap = StrokeCap.Round)
      }
      "boss_starkiller" -> {
        val saberL = Offset(lHand.x - charPx * 0.32f, lHand.y - charPx * 0.38f + wobble)
        val saberR = Offset(rHand.x + charPx * 0.32f, rHand.y - charPx * 0.38f - wobble)
        drawLine(Color(0xFF00E5FF), lHand, saberL, strokeWidth = 5f * effScale, cap = StrokeCap.Round)
        drawLine(Color.White, lHand, saberL, strokeWidth = 1.9f * effScale, cap = StrokeCap.Round)
        drawLine(Color(0xFFFF1744), rHand, saberR, strokeWidth = 5f * effScale, cap = StrokeCap.Round)
        drawLine(Color.White, rHand, saberR, strokeWidth = 1.9f * effScale, cap = StrokeCap.Round)
      }
      "slasher", "necromorph", "gentek_mutant", "symbiote_stalker", "boss_venom", "zed_gorefast", "zed_cyst" -> {
        val clawCol = if (archetype == "symbiote_stalker" || archetype == "boss_venom") Color(0xFFE040FB) else primary
        drawLine(inkBlack, lHand, Offset(lHand.x - 14f * effScale, lHand.y - 16f * effScale), strokeWidth = 6f * effScale, cap = StrokeCap.Round)
        drawLine(clawCol, lHand, Offset(lHand.x - 14f * effScale, lHand.y - 16f * effScale), strokeWidth = 3.5f * effScale, cap = StrokeCap.Round)
        drawLine(inkBlack, rHand, Offset(rHand.x + 16f * effScale, rHand.y - 18f * effScale), strokeWidth = 6.5f * effScale, cap = StrokeCap.Round)
        drawLine(clawCol, rHand, Offset(rHand.x + 16f * effScale, rHand.y - 18f * effScale), strokeWidth = 3.8f * effScale, cap = StrokeCap.Round)
      }
      "zed_fleshpound", "zed_scrake" -> {
        // Dual spinning gauntlet grinders / chainsaw arm
        val spinColor = if (archetype == "zed_fleshpound") Color(0xFFFFD54F) else Color(0xFFFF3D71)
        drawCircle(inkBlack, radius = 9.5f * effScale, center = lHand)
        drawCircle(spinColor, radius = 6.8f * effScale, center = lHand)
        drawCircle(inkBlack, radius = 9.5f * effScale, center = rHand)
        drawCircle(spinColor, radius = 6.8f * effScale, center = rHand)
        drawLine(Color.White, rHand, Offset(rHand.x + 16f * effScale, rHand.y - 8f * effScale), strokeWidth = 3.5f * effScale, cap = StrokeCap.Round)
      }
      "boss_patriarch" -> {
        // Patriarch Heavy Bio-Minigun & Tentacle Claw Arm
        val barrelEnd = Offset(rHand.x + 22f * effScale, rHand.y - 6f * effScale)
        drawLine(inkBlack, rHand, barrelEnd, strokeWidth = 9f * effScale, cap = StrokeCap.Round)
        drawLine(Color(0xFF90A4AE), rHand, barrelEnd, strokeWidth = 5.5f * effScale, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFF1744), radius = 4.5f * effScale, center = barrelEnd)
        drawLine(Color(0xFF00E676), lHand, Offset(lHand.x - 16f * effScale, lHand.y - 14f * effScale), strokeWidth = 4.5f * effScale, cap = StrokeCap.Round)
      }
      "dup_conduit" -> {
        val orbitX = cos(animPhase) * baseRadius * 1.15f
        val orbitY = sin(animPhase) * baseRadius * 0.55f
        drawRect(Color(0xFFFFAB40), topLeft = Offset(center.x + orbitX - 4f * effScale, center.y + orbitY - 4f * effScale), size = Size(8f * effScale, 8f * effScale))
        drawRect(Color(0xFF90A4AE), topLeft = Offset(center.x - orbitX - 4f * effScale, center.y - orbitY - 4f * effScale), size = Size(8f * effScale, 8f * effScale))
      }
      "boss_hydra" -> {
        for (h in -1..1) {
          val hx = center.x + h * 15f * effScale
          val hy = headCenter.y - 18f * effScale + kotlin.math.abs(h) * 5f * effScale + wobble * 0.5f
          drawLine(inkBlack, headCenter, Offset(hx, hy), strokeWidth = 7f * effScale, cap = StrokeCap.Round)
          drawLine(primary, headCenter, Offset(hx, hy), strokeWidth = 4.2f * effScale, cap = StrokeCap.Round)
          drawCircle(Color.White, radius = 4.5f * effScale, center = Offset(hx, hy))
        }
      }
      "boss_darth_maul" -> {
        val saberA = Offset(rHand.x + charPx * 0.36f, rHand.y - charPx * 0.44f + wobble * 0.3f)
        val saberB = Offset(lHand.x - charPx * 0.36f, lHand.y + charPx * 0.24f - wobble * 0.3f)
        drawLine(Color(0xFFFF1744), lHand, saberB, strokeWidth = 5.6f * effScale, cap = StrokeCap.Round)
        drawLine(Color.White, lHand, saberB, strokeWidth = 2.0f * effScale, cap = StrokeCap.Round)
        drawLine(Color(0xFFFF1744), rHand, saberA, strokeWidth = 5.6f * effScale, cap = StrokeCap.Round)
        drawLine(Color.White, rHand, saberA, strokeWidth = 2.0f * effScale, cap = StrokeCap.Round)
      }
      "boss_shao_kahn" -> {
        val hammerHead = Offset(rHand.x + 18f * effScale, rHand.y - 22f * effScale)
        drawLine(inkBlack, rHand, hammerHead, strokeWidth = 6f * effScale, cap = StrokeCap.Round)
        drawLine(Color(0xFFFFD54F), rHand, hammerHead, strokeWidth = 3.5f * effScale, cap = StrokeCap.Round)
        drawRect(Color(0xFFFFAB40), topLeft = Offset(hammerHead.x - 10f * effScale, hammerHead.y - 6f * effScale), size = Size(20f * effScale, 12f * effScale))
        drawRect(inkBlack, topLeft = Offset(hammerHead.x - 10f * effScale, hammerHead.y - 6f * effScale), size = Size(20f * effScale, 12f * effScale), style = Stroke(width = 2f * effScale))
      }
      "boss_goro", "mk_shokan" -> {
        val upperL = Offset(lSh.x - 16f * effScale, lSh.y - 12f * effScale + armSwing)
        val upperR = Offset(rSh.x + 16f * effScale, rSh.y - 12f * effScale - armSwing)
        drawLine(inkBlack, lSh, upperL, strokeWidth = armStroke + 2f * effScale, cap = StrokeCap.Round)
        drawLine(primary, lSh, upperL, strokeWidth = armStroke * 0.85f, cap = StrokeCap.Round)
        drawLine(inkBlack, rSh, upperR, strokeWidth = armStroke + 2f * effScale, cap = StrokeCap.Round)
        drawLine(primary, rSh, upperR, strokeWidth = armStroke * 0.85f, cap = StrokeCap.Round)
      }
      "ds_leaper", "ds_brute", "boss_hivemind", "mk_tarkatan" -> {
        val bladeCol = if (archetype == "mk_tarkatan") Color(0xFFECEFF1) else primary
        drawLine(inkBlack, lHand, Offset(lHand.x - 17f * effScale, lHand.y - 18f * effScale), strokeWidth = 6.5f * effScale, cap = StrokeCap.Round)
        drawLine(bladeCol, lHand, Offset(lHand.x - 17f * effScale, lHand.y - 18f * effScale), strokeWidth = 3.8f * effScale, cap = StrokeCap.Round)
        drawLine(inkBlack, rHand, Offset(rHand.x + 18f * effScale, rHand.y - 20f * effScale), strokeWidth = 7f * effScale, cap = StrokeCap.Round)
        drawLine(bladeCol, rHand, Offset(rHand.x + 18f * effScale, rHand.y - 20f * effScale), strokeWidth = 4f * effScale, cap = StrokeCap.Round)
        if (archetype == "boss_hivemind") {
          drawLine(Color(0xFFFF3D71), headCenter, Offset(headCenter.x - 18f * effScale, headCenter.y - 22f * effScale), strokeWidth = 4f * effScale, cap = StrokeCap.Round)
          drawLine(Color(0xFFFF3D71), headCenter, Offset(headCenter.x + 18f * effScale, headCenter.y - 22f * effScale), strokeWidth = 4f * effScale, cap = StrokeCap.Round)
        }
      }
      "boss_thanos", "boss_ultron", "sentinel_titan" -> {
        val gauntletCol = if (archetype == "boss_thanos") Color(0xFFFFD54F) else primary
        drawCircle(inkBlack, radius = 9f * effScale, center = lHand)
        drawCircle(gauntletCol, radius = 6.4f * effScale, center = lHand)
        if (archetype == "boss_thanos") {
          drawCircle(Color(0xFFE040FB), radius = 2.6f * effScale, center = lHand)
          drawCircle(Color(0xFF00E5FF), radius = 2.2f * effScale, center = Offset(lHand.x + 3.5f * effScale, lHand.y - 2f * effScale))
        }
        drawLine(gauntletCol, rHand, Offset(rHand.x + 18f * effScale, rHand.y - 8f * effScale), strokeWidth = 4.2f * effScale, cap = StrokeCap.Round)
      }
      "oscorp_goblin_drone", "boss_goblin" -> {
        drawLine(Color(0xFF90A4AE), Offset(center.x - charPx * 0.55f, footY), Offset(center.x + charPx * 0.55f, footY), strokeWidth = 4.5f * effScale, cap = StrokeCap.Round)
        drawCircle(Color(0xFFFF6D00), radius = 5f * effScale, center = Offset(rHand.x + 4f * effScale, rHand.y - 8f * effScale))
      }
      else -> {
        // Handheld rifle / energy blaster
        val gunEnd = Offset(rHand.x + 15f * effScale, rHand.y - 3f * effScale)
        drawLine(inkBlack, rHand, gunEnd, strokeWidth = 6f * effScale, cap = StrokeCap.Round)
        drawLine(Color(0xFF90A4AE), rHand, gunEnd, strokeWidth = 3.4f * effScale, cap = StrokeCap.Round)
        drawCircle(primary, radius = 3f * effScale, center = gunEnd)
      }
    }

    // 6. Neck & Proportional Character Head / Helmet / Visor / Glowing Eyes
    val headR = charPx * 0.145f
    drawLine(inkBlack, Offset(center.x, shoulderY), Offset(center.x, headCenter.y + headR * 0.7f), strokeWidth = headR * 0.75f)
    drawCircle(color = suitBase, radius = headR, center = headCenter)
    drawCircle(color = inkBlack, radius = headR, center = headCenter, style = Stroke(width = inkW))
    drawCircle(color = primary, radius = headR, center = headCenter, style = Stroke(width = 1.6f * effScale))

    // Distinct visor / eyes
    val eyeColor = if (stasisActive) Color(0xFFFFD54F) else if (isElite || isBoss || highContrast) Color.White else primary
    drawRoundRect(
      color = Color(0xFF060911),
      topLeft = Offset(headCenter.x - headR * 0.72f, headCenter.y - headR * 0.26f),
      size = Size(headR * 1.44f, headR * 0.42f),
      cornerRadius = CornerRadius(3f * effScale, 3f * effScale),
    )
    drawCircle(eyeColor, radius = (if (isBoss) 3.0f else 2.2f) * effScale, center = Offset(headCenter.x - headR * 0.34f, headCenter.y - headR * 0.05f))
    drawCircle(eyeColor, radius = (if (isBoss) 3.0f else 2.2f) * effScale, center = Offset(headCenter.x + headR * 0.34f, headCenter.y - headR * 0.05f))

    // 7. Boss / Elite / Armored / Damaged HP & Armor pip bars
    val barW = charPx * 0.76f
    val barY = headCenter.y - headR - 9f * effScale
    if (isBoss || isElite || hp < maxHp || armor > 0) {
      val ratio = (hp.toFloat() / maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
      drawLine(Color(0xAA000000), Offset(center.x - barW * 0.5f, barY), Offset(center.x + barW * 0.5f, barY), strokeWidth = 5f * effScale, cap = StrokeCap.Round)
      drawLine(primary, Offset(center.x - barW * 0.5f, barY), Offset(center.x - barW * 0.5f + barW * ratio, barY), strokeWidth = 3.5f * effScale, cap = StrokeCap.Round)
    }
    if (maxArmor > 0 && armor > 0) {
      val armRatio = (armor.toFloat() / maxArmor.coerceAtLeast(1)).coerceIn(0f, 1f)
      val armY = barY - 5.5f * effScale
      drawLine(Color(0xBB0A192F), Offset(center.x - barW * 0.5f, armY), Offset(center.x + barW * 0.5f, armY), strokeWidth = 4.2f * effScale, cap = StrokeCap.Round)
      drawLine(Color(0xFFB0BEC5), Offset(center.x - barW * 0.5f, armY), Offset(center.x - barW * 0.5f + barW * armRatio, armY), strokeWidth = 3f * effScale, cap = StrokeCap.Round)
    }
    if (immuneColors.isNotEmpty()) {
      drawCircle(
        color = immuneColors.first().copy(alpha = 0.38f),
        radius = charPx * 0.52f,
        center = center,
        style = Stroke(width = 2.2f * effScale),
      )
      val pipY = barY - (if (maxArmor > 0 && armor > 0) 11.5f else 6.5f) * effScale
      immuneColors.take(2).forEachIndexed { idx, immCol ->
        val pipX = center.x + ((idx - (immuneColors.size.coerceAtMost(2) - 1) / 2f) * 11f * effScale)
        drawCircle(Color.Black, radius = 4.6f * effScale, center = Offset(pipX, pipY))
        drawCircle(immCol, radius = 3.2f * effScale, center = Offset(pipX, pipY))
      }
    }
  } catch (t: Throwable) {
    android.util.Log.e("ArenaHostile", "Error drawing hostile", t)
  }
}
