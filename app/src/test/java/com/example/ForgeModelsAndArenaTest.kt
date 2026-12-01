package com.example

import androidx.compose.ui.geometry.Offset
import com.example.data.model.CustomMapGameCategory
import com.example.data.model.EquipmentSlotType
import com.example.data.model.GearSlot
import com.example.data.model.OperatorProgressionState
import com.example.data.model.ProgressionCatalog
import com.example.data.model.RigAsset
import com.example.data.model.UserCustomEquipmentSpec
import com.example.data.model.UserCustomGameMapSpec
import com.example.data.model.UserCustomGearSpec
import com.example.data.model.UserCustomPerkSpec
import com.example.data.model.UserCustomWeaponSpec
import com.example.export.Bo3BoneMappingMode
import com.example.export.Bo3ExportOptions
import com.example.export.Bo3ModToolsExporter
import com.example.export.Prisma3dExportOptions
import com.example.export.Prisma3dExporter
import com.example.ui.rig.RigEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForgeModelsAndArenaTest {

  @Test
  fun testCustomEquipmentDeduplicationAndResolution() {
    val customLethal = UserCustomEquipmentSpec(
      id = "ceq_lethal_custom_1",
      slotType = EquipmentSlotType.LETHAL,
      name = "Arc Surge Charge",
      description = "High voltage charge",
      damageTypeId = "energy",
      baseDamageOrEffect = 340f,
      cooldownSeconds = 4.5f,
    )
    val duplicateCustomLethal = customLethal.copy(name = "Duplicate Overwrite")
    val customTac = UserCustomEquipmentSpec(
      id = "ceq_tactical_custom_2",
      slotType = EquipmentSlotType.TACTICAL,
      name = "ISAC Nano Drone",
      description = "Regen pulse",
      damageTypeId = "energy",
      baseDamageOrEffect = 140f,
      cooldownSeconds = 6.0f,
    )

    val all = ProgressionCatalog.allEquipmentItems(listOf(customLethal, duplicateCustomLethal, customTac))
    assertEquals(
      "Duplicate IDs must be deduplicated for Compose LazyRow keys",
      all.size,
      all.distinctBy { it.id }.size,
    )

    val resolvedLethal = ProgressionCatalog.resolveEquipmentItem("ceq_lethal_custom_1", listOf(customLethal))
    assertEquals("Arc Surge Charge", resolvedLethal.name)
    assertEquals(EquipmentSlotType.LETHAL, resolvedLethal.slotType)

    val resolvedTac = ProgressionCatalog.resolveEquipmentItem("ceq_tactical_custom_2", listOf(customTac))
    assertEquals("ISAC Nano Drone", resolvedTac.name)
    assertEquals(EquipmentSlotType.TACTICAL, resolvedTac.slotType)

    // Unknown ID safely falls back to a valid built-in item instead of throwing
    val fallback = ProgressionCatalog.resolveEquipmentItem("nonexistent_id", listOf(customLethal))
    assertTrue(fallback.id.isNotBlank())
  }

  @Test
  fun testCustomForgeModelsAndPlayableAreas() {
    val customMap = UserCustomGameMapSpec(
      id = "area_bo3_custom_test_1",
      mapCode = "zm_forged_bunker",
      title = "BO3 Forged Bunker",
      gameCategory = CustomMapGameCategory.BO3,
      description = "Forged custom map",
      buildingNames = listOf("Spawn Room", "Power Grid", "Pack-a-Punch Vault"),
      wonderWeapon = "Ray Gun Mk.III",
    )
    val customWeapon = UserCustomWeaponSpec(
      id = "wpn_bo3_forged_1",
      weaponCode = "bo3_ray_canon",
      name = "Ray Canon Mk.IV",
      gameCategory = CustomMapGameCategory.BO3,
      description = "Forged energy weapon",
      damageTypeId = "energy",
      baseDamage = 14,
      baseCadenceTicks = 6f,
      baseSpreadCount = 2,
      basePierce = 3,
    )
    val customPerk = UserCustomPerkSpec(
      id = "cperk_surge_1",
      name = "Surge Elixir",
      description = "Boosts shield and damage",
      shieldBonusPerRank = 30,
      damagePctPerRank = 8,
    )
    val customGear = UserCustomGearSpec(
      id = "cgear_chest_1",
      slot = GearSlot.CHEST,
      name = "Denim Tactical Rig",
      bonusShield = 45,
      bonusDamagePct = 10,
    )

    val progression = OperatorProgressionState(
      customGameMaps = listOf(customMap, customMap),
      customWeapons = listOf(customWeapon, customWeapon),
      customPerks = listOf(customPerk),
      customGear = listOf(customGear),
    )

    val playable = progression.allPlayableAreas()
    assertTrue(playable.any { it.id == customMap.id })
    assertEquals("Custom playable areas must deduplicate by id", playable.size, playable.distinctBy { it.id }.size)

    val weapons = ProgressionCatalog.allWeapons(progression.customWeapons)
    assertTrue(weapons.any { it.id == customWeapon.id })
    assertEquals("Custom weapons must deduplicate by id", weapons.size, weapons.distinctBy { it.id }.size)
    assertEquals("Custom perk should keep configured shield bonus", 30, customPerk.shieldBonusPerRank)
    assertEquals(GearSlot.CHEST, customGear.slot)
  }

  @Test
  fun testRigEvaluatorResilientToNaNAndInfiniteInputs() {
    val badPose = mapOf(
      "torso" to Double.NaN,
      "head" to Double.POSITIVE_INFINITY,
      "rUpperArm" to Double.NEGATIVE_INFINITY,
      "weaponAngle" to Double.NaN,
    )
    val skel = RigEvaluator.evaluate(
      origin = Offset(Float.NaN, Float.POSITIVE_INFINITY),
      scalePx = Float.NaN,
      poseAngles = badPose,
      clip = "sprint",
      frame = Float.NaN,
      ikEnabled = true,
      animationSpeedMultiplier = Float.POSITIVE_INFINITY,
    )

    val points = listOf(
      skel.pelvis, skel.chest, skel.head,
      skel.lShoulder, skel.lElbow, skel.lHand,
      skel.rShoulder, skel.rElbow, skel.rHand,
      skel.weaponTip, skel.lHip, skel.lKnee, skel.lFoot,
      skel.rHip, skel.rKnee, skel.rFoot,
    )
    points.forEach { pt ->
      assertTrue("Evaluated joint X must be finite: ${pt.x}", pt.x.isFinite())
      assertTrue("Evaluated joint Y must be finite: ${pt.y}", pt.y.isFinite())
    }
  }

  @Test
  fun testExportersResilientToBlankNamesEmptyKeyframesAndNaNValues() {
    val edgeRig = RigAsset(
      id = "rig_edge",
      userId = "u1",
      name = "   ",
      archetype = "operator",
      activeClip = "slam",
      ikEnabled = false,
      rigScale = Double.NaN,
      playbackSpeed = Double.POSITIVE_INFINITY,
      poseAngles = mapOf("torso" to Double.NaN, "rUpperArm" to Double.NEGATIVE_INFINITY),
      keyframeFrames = emptyList(),
      isCompleted = true,
    )

    val prismaJson = Prisma3dExporter.generatePrismaSceneJson(edgeRig, Prisma3dExportOptions())
    assertTrue(prismaJson.startsWith("{"))
    assertFalse("Prisma JSON must never contain literal NaN", prismaJson.contains("NaN"))
    assertFalse("Prisma JSON must never contain Infinity", prismaJson.contains("Infinity"))

    val bo3Opts = Bo3ExportOptions(boneMode = Bo3BoneMappingMode.TREYARCH_CHARACTER)
    val xmodel = Bo3ModToolsExporter.generateXModelExport(edgeRig, bo3Opts)
    val xanim = Bo3ModToolsExporter.generateXAnimExport(edgeRig, bo3Opts)
    val codPy = Bo3ModToolsExporter.generateCoDBlenderBo3Script(edgeRig, bo3Opts)

    assertTrue(xmodel.contains("VERSION 6"))
    assertFalse(xmodel.contains("NaN"))
    assertTrue(xanim.contains("VERSION 3"))
    assertFalse(xanim.contains("NaN"))
    assertTrue(codPy.contains("import bpy"))
    assertFalse(codPy.contains("NaN"))
  }

  @Test
  fun testRigEvaluatorLoopsSmoothlyAcrossFrameWrapAtArbitrarySpeeds() {
    val origin = Offset(200f, 300f)
    val pose = com.example.data.model.UniverseCatalog.defaultPoseMap()
    val clips = listOf("idle", "sprint", "lunge", "slam", "vault", "inspect")
    val speeds = listOf(0.5f, 1.0f, 1.5f, 2.3f)

    clips.forEach { clip ->
      speeds.forEach { speed ->
        val before = RigEvaluator.evaluate(origin, 120f, pose, clip, frame = 59.95f, ikEnabled = true, animationSpeedMultiplier = speed)
        val after = RigEvaluator.evaluate(origin, 120f, pose, clip, frame = 60.05f, ikEnabled = true, animationSpeedMultiplier = speed)
        val headJump = kotlin.math.hypot(after.head.x - before.head.x, after.head.y - before.head.y)
        val handJump = kotlin.math.hypot(after.rHand.x - before.rHand.x, after.rHand.y - before.rHand.y)
        assertTrue("Continuous step jump too large for $clip @ ${speed}x (head=$headJump, hand=$handJump)", headJump < 3.5f && handJump < 5.0f)
      }
    }

    listOf("idle", "sprint").forEach { clip ->
      val endLoop = RigEvaluator.evaluate(origin, 120f, pose, clip, frame = 59.95f, ikEnabled = true, animationSpeedMultiplier = 1.0f)
      val startLoop = RigEvaluator.evaluate(origin, 120f, pose, clip, frame = 0.05f, ikEnabled = true, animationSpeedMultiplier = 1.0f)
      val headGap = kotlin.math.hypot(startLoop.head.x - endLoop.head.x, startLoop.head.y - endLoop.head.y)
      val handGap = kotlin.math.hypot(startLoop.rHand.x - endLoop.rHand.x, startLoop.rHand.y - endLoop.rHand.y)
      assertTrue("60-frame wrap discontinuity for $clip (head=$headGap, hand=$handGap)", headGap < 2.0f && handGap < 4.0f)
    }
  }

  @Test
  fun testArenaSimDashWallCollisionHardpointAndFrameRatePhysics() {
    val prog = OperatorProgressionState()
    val world = com.example.data.model.UniverseCatalog.worldById("mr_crossover_nexus")
    val loadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
      emptyList(),
      androidx.compose.ui.graphics.Color.Cyan,
      prog,
      25_000L,
    )

    // 1. Dash must not tunnel through solid internal section walls
    val wallSim = com.example.ui.screens.ArenaSimState(
      world = world,
      modeId = "hero_patrol",
      loadout = loadout,
      hasConsumableEquipped = true,
      initialSettings = com.example.data.local.AppSettings(),
      progression = prog,
      initialBlueEssence = 25_000L,
    )
    wallSim.playerX = 7.90f
    wallSim.playerY = 1.50f
    wallSim.joyDx = 1.0f
    wallSim.joyDy = 0.0f
    wallSim.triggerDash()
    repeat(10) { wallSim.stepFrame(0.016f) }
    assertTrue("Dash must be blocked by solid wall at x=8.0f (was ${wallSim.playerX})", wallSim.playerX < 8.0f)

    // 2. Hardpoint capture check must use squared dy symmetrically (never capture far north)
    val hpSim = com.example.ui.screens.ArenaSimState(
      world = world,
      modeId = "mp_hardpoint",
      loadout = loadout,
      hasConsumableEquipped = true,
      initialSettings = com.example.data.local.AppSettings(),
      progression = prog,
      initialBlueEssence = 25_000L,
    )
    val activeHp = hpSim.controlZones[hpSim.mpHardpointActiveIndex]
    hpSim.playerX = activeHp.x
    hpSim.playerY = activeHp.y - activeHp.radius * 3.0f
    hpSim.stepFrame(0.016f)
    assertEquals("Far north of Hardpoint must NOT capture zone", 0, activeHp.ownerTeam)
    hpSim.playerY = activeHp.y - activeHp.radius * 0.4f
    hpSim.stepFrame(0.016f)
    assertEquals("Inside north half of Hardpoint MUST capture zone", 1, activeHp.ownerTeam)

    // 3. Frame-rate independent exponential damping: 10x16ms == 20x8ms == 0.16s
    val sim60 = com.example.ui.screens.ArenaSimState(
      world = world,
      modeId = "hero_patrol",
      loadout = loadout,
      hasConsumableEquipped = true,
      initialSettings = com.example.data.local.AppSettings(),
      progression = prog,
      initialBlueEssence = 25_000L,
    )
    sim60.joyDx = 0f
    sim60.joyDy = 0f
    sim60.playerVelX = 0.04f
    sim60.playerVelY = 0f
    repeat(10) { sim60.stepFrame(0.016f) }

    val sim120 = com.example.ui.screens.ArenaSimState(
      world = world,
      modeId = "hero_patrol",
      loadout = loadout,
      hasConsumableEquipped = true,
      initialSettings = com.example.data.local.AppSettings(),
      progression = prog,
      initialBlueEssence = 25_000L,
    )
    sim120.joyDx = 0f
    sim120.joyDy = 0f
    sim120.playerVelX = 0.04f
    sim120.playerVelY = 0f
    repeat(20) { sim120.stepFrame(0.008f) }

    assertEquals("Elapsed ticks must stay consistent across 60Hz and 120Hz", sim60.elapsedTicks, sim120.elapsedTicks)
    assertEquals("Continuous exponential damping should match across frame rates", sim60.playerVelX, sim120.playerVelX, 0.0005f)
  }
}
