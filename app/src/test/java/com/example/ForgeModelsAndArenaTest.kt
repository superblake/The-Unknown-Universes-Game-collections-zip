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

  @Test
  fun testDynamicEventsIsolationSpeedRoundScalingAndRebuiltLocations() {
    // 1. High-rank speed perks and essence resonance must stay bounded so player speed buffs aren't excessive
    val maxedProg = OperatorProgressionState(
      activeAreaId = "area_rebuilt_empire_city",
      perkRanks = mapOf("stamin_up" to 5, "speed_cola" to 5),
      yellowEssence = 500_000L,
      redEssence = 500_000L,
      greenEssence = 500_000L,
      combinedEssence = 500_000L,
    )
    val boundedLoadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
      emptyList(),
      androidx.compose.ui.graphics.Color.Cyan,
      maxedProg,
      500_000L,
    )
    assertTrue("Player moveBoost must stay bounded <= 1.80f (was ${boundedLoadout.moveBoost})", boundedLoadout.moveBoost <= 1.80f)

    // 2. Rebuilt Empire City and Edenian Living Forest areas exist in catalog
    val areas = maxedProg.allPlayableAreas()
    val rebuiltEmpire = areas.firstOrNull { it.id == "area_rebuilt_empire_city" }
    assertTrue("area_rebuilt_empire_city must exist", rebuiltEmpire != null)
    assertEquals("empire_city_infamous", rebuiltEmpire?.linkedWorldId)
    val edenianColiseum = areas.firstOrNull { it.id == "area_mk_outworld_coliseum" }
    assertTrue(edenianColiseum?.name?.contains("Edenian Living Forest") == true)

    // 3. Rebuilt Empire City spawns drawing-faithful buildings & StructurePropKinds
    val empireWorld = com.example.data.model.UniverseCatalog.worldById("empire_city_infamous")
    val sim = com.example.ui.screens.ArenaSimState(
      world = empireWorld,
      modeId = "hero_patrol",
      loadout = boundedLoadout,
      hasConsumableEquipped = true,
      initialSettings = com.example.data.local.AppSettings(),
      progression = maxedProg,
      initialBlueEssence = 50_000L,
    )
    assertTrue(sim.buildings.any { it.name.contains("Monolith") || it.name.contains("DUP Orange Conduit") })
    val propKinds = sim.structureProps.map { it.kind }.toSet()
    assertTrue(com.example.ui.screens.StructurePropKind.HOLOGRAM_CUBE in propKinds)
    assertTrue(com.example.ui.screens.StructurePropKind.DUP_BARRIER_RAIL in propKinds)
    assertTrue(com.example.ui.screens.StructurePropKind.BLACKGATE_FENCE in propKinds)
    assertTrue(com.example.ui.screens.StructurePropKind.HIVE_SPIRE in propKinds)
    assertTrue(com.example.ui.screens.StructurePropKind.RAINBOW_BRIDGE in propKinds)

    // 4. Normal decimal formatting for round labels
    assertEquals("1", com.example.ui.screens.formatRoundRoman(1L))
    assertEquals("60", com.example.ui.screens.formatRoundRoman(60L))

    // 5. Enemy speeds are faster (>= 0.002f) and enemy HP & armor scale strongly with Rounds
    sim.hostiles.clear()
    sim.spawnWave(1L)
    val wave1AvgHp = sim.hostiles.map { it.maxHp }.average()
    val wave1MaxArmor = sim.hostiles.maxOf { it.maxArmor }
    assertTrue("Wave 1 enemy speed must be raised (>= 0.0019f)", sim.hostiles.all { it.speed >= 0.0019f })

    sim.hostiles.clear()
    sim.spawnWave(5L)
    val wave5AvgHp = sim.hostiles.map { it.maxHp }.average()
    val wave5MaxArmor = sim.hostiles.maxOf { it.maxArmor }
    assertTrue("Round 5 average HP ($wave5AvgHp) must scale strongly above Round 1 ($wave1AvgHp)", wave5AvgHp > wave1AvgHp * 2.5)
    assertTrue("Round 5 armor ($wave5MaxArmor) must scale above Round 1 ($wave1MaxArmor)", wave5MaxArmor > wave1MaxArmor)

    // 6. Isolated Dynamic Events strictly separate PLAYER_ONLY, ENEMY_ONLY, and WORLD_UTILITY scopes
    sim.triggerDynamicEvent(com.example.ui.screens.ArenaDynamicEventKind.PLAYER_OVERCHARGE)
    assertTrue(sim.playerEventDamageMult() > 1.0f)
    assertTrue(sim.playerEventFireRateMult() > 1.0f)
    assertEquals(1.0f, sim.enemyEventSpeedMult(), 0.0001f)
    assertEquals(1.0f, sim.enemyEventFireRateMult(), 0.0001f)
    assertEquals(1.0f, sim.enemyEventDamageMult(), 0.0001f)
    assertEquals(1.0f, sim.enemyEventIncomingDamageMult(), 0.0001f)

    sim.triggerDynamicEvent(com.example.ui.screens.ArenaDynamicEventKind.ENEMY_FRENZY)
    assertTrue(sim.enemyEventSpeedMult() > 1.0f)
    assertTrue(sim.enemyEventFireRateMult() > 1.0f)
    assertEquals(1.0f, sim.playerEventDamageMult(), 0.0001f)
    assertEquals(1.0f, sim.playerEventFireRateMult(), 0.0001f)
    assertEquals(1.0f, sim.playerEventSpeedMult(), 0.0001f)
    assertEquals(0.0f, sim.playerEventDamageReduction(), 0.0001f)
    assertEquals(0.0f, sim.playerEventShieldRegenPerSec(), 0.0001f)

    sim.triggerDynamicEvent(com.example.ui.screens.ArenaDynamicEventKind.ENEMY_IRONCLAD)
    assertTrue(sim.enemyEventIncomingDamageMult() < 1.0f)
    assertTrue(sim.enemyEventDamageMult() > 1.0f)
    assertEquals(1.0f, sim.playerEventDamageMult(), 0.0001f)

    sim.triggerDynamicEvent(com.example.ui.screens.ArenaDynamicEventKind.WORLD_ESSENCE_JACKPOT)
    assertEquals(2L, sim.worldEventDropScoreMult())
    assertEquals(1.0f, sim.playerEventDamageMult(), 0.0001f)
    assertEquals(1.0f, sim.enemyEventDamageMult(), 0.0001f)

    sim.clearDynamicEvent()
    assertEquals(null, sim.hudActiveEventKind)

    // 7. Camera Perspectives (1P / 3P / TOP), Multi-Camera Presets, Look Yaw & Projection Round-Trip
    sim.setCameraPerspective(com.example.data.local.CameraPerspective.FIRST_PERSON)
    assertEquals(com.example.data.local.CameraPerspective.FIRST_PERSON, sim.hudCameraPerspective)
    sim.selectMultiCameraPreset(com.example.data.local.MultiCameraPreset.OVER_SHOULDER)
    assertEquals(com.example.data.local.MultiCameraPreset.OVER_SHOULDER, sim.hudMultiCamPreset)
    sim.toggleMultiCamPip()
    assertTrue(sim.hudMultiCamPipEnabled)
    sim.adjustCameraLook(0.35f, 0.04f)
    sim.adjustCameraZoom(0.15f)
    sim.resetCameraRig()
    assertEquals(-kotlin.math.PI.toFloat() * 0.5f, sim.cameraYawRad, 0.001f)
    assertEquals(com.example.data.local.MultiCameraPreset.OVER_SHOULDER.zoomMult, sim.hudCameraZoomMult, 0.001f)
    sim.selectMultiCameraPreset(com.example.data.local.MultiCameraPreset.PRIMARY)
    assertEquals(com.example.data.local.MultiCameraPreset.PRIMARY, sim.hudMultiCamPreset)

    com.example.data.local.CameraPerspective.entries.forEach { persp ->
      com.example.ui.screens.activeCameraPerspective = persp
      com.example.ui.screens.activeCameraYawRad = -kotlin.math.PI.toFloat() * 0.5f
      com.example.ui.screens.activeCameraPitchBias = 0f
      com.example.ui.screens.activeCameraZoomMult = 1.0f
      val mapped = com.example.ui.screens.worldToPerspectiveScreen(
        sim.playerX + 0.1f,
        sim.playerY - 0.3f,
        sim.cameraOriginX(),
        sim.cameraOriginY(),
        1280f,
        800f,
      )
      assertTrue(mapped.x.isFinite() && mapped.y.isFinite())
      val inv = com.example.ui.screens.screenToWorldCoords(mapped.x, mapped.y, sim.cameraOriginX(), sim.cameraOriginY(), 1280f, 800f)
      assertTrue(inv.first.isFinite() && inv.second.isFinite())
    }

    // 8. Trains, Trams, Trolleys, Collection Omni-Rig, General Drivable & Non-Drivable Vehicles
    val catalogIds = com.example.data.model.MultiverseVehicleCatalog.vehicles.map { it.id }.toSet()
    assertTrue("vehicle_ishimura_tram" in catalogIds)
    assertTrue("vehicle_empire_subway_train" in catalogIds)
    assertTrue("vehicle_san_fran_trolley" in catalogIds)
    assertTrue("vehicle_tranzit_bus" in catalogIds)
    assertTrue("vehicle_edenian_chariot" in catalogIds)
    assertTrue("vehicle_republic_gunship" in catalogIds)
    assertTrue("vehicle_city_patrol_cruiser" in catalogIds)
    assertTrue("vehicle_frontier_pickup" in catalogIds)
    assertTrue("vehicle_collection_nexus_crawler" in catalogIds)

    val transitKinds = sim.transitUnits.map { it.kind }.toSet()
    assertTrue(com.example.ui.screens.ArenaTransitKind.EXPRESS_TRAIN in transitKinds)
    assertTrue(com.example.ui.screens.ArenaTransitKind.MINING_TRAM in transitKinds)
    assertTrue(com.example.ui.screens.ArenaTransitKind.STREET_TROLLEY in transitKinds)
    assertTrue(com.example.ui.screens.ArenaTransitKind.ARMORED_BUS in transitKinds)
    assertTrue("World parked drivable vehicles must be spawned", sim.worldParkedVehicles.size >= 8)
    assertTrue("General non-drivable scenic vehicles must be spawned", sim.ambientNonDrivableVehicles.size >= 8)

    val train0 = sim.transitUnits.first { it.kind == com.example.ui.screens.ArenaTransitKind.EXPRESS_TRAIN }
    val pBefore = train0.progress
    sim.stepFrame(1f)
    assertTrue("Transit units must move smoothly along their tracks", train0.progress != pBefore)

    // 9. Doomsday-Inspired Outfits
    val doomsdayOutfits = com.example.data.model.MultiverseArsenalCatalog.outfits.filter {
      it.characterGroup == com.example.data.model.CharacterUniverseGroup.DOOMSDAY
    }.map { it.id }.toSet()
    assertTrue("doomsday_containment_v1" in doomsdayOutfits)
    assertTrue("doomsday_apex_v2" in doomsdayOutfits)
    assertTrue("doomsday_doom_emperor_v3" in doomsdayOutfits)
    assertTrue("doomsday_clock_omega_v4" in doomsdayOutfits)

    // 10. Expanded Enterable Areas, Cutaway Interiors & Doomsday Drawing-Inspired Places
    assertTrue("At least 30 enterable buildings/areas expected, got ${sim.buildings.size}", sim.buildings.size >= 30)
    val stationBld = sim.buildings.firstOrNull { it.interiorKind == "station" }
    assertTrue("Enterable station building must exist", stationBld != null)
    val hangarBld = sim.buildings.firstOrNull { it.interiorKind == "hangar" }
    assertTrue("Enterable hangar/armory building must exist", hangarBld != null)
    val doomsdayBld = sim.buildings.firstOrNull { it.interiorKind == "doomsday" }
    assertTrue("Enterable Doomsday vault/hall building must exist", doomsdayBld != null)
    assertTrue(sim.structureProps.any { it.kind == com.example.ui.screens.StructurePropKind.DOOMSDAY_MONOLITH })
    assertTrue(sim.drawingEasterEggs.any { it.kind == com.example.ui.screens.DrawingEasterEggKind.DOOMSDAY_BONE_CREST })
    val doomsdayArea = maxedProg.allPlayableAreas().firstOrNull { it.id == "area_doomsday_citadel_vault" }
    assertTrue("area_doomsday_citadel_vault must exist in playable areas", doomsdayArea != null)

    val testBld = stationBld!!
    testBld.explored = true
    // Stand just outside its doorway, then interact to step straight inside
    sim.playerX = testBld.x + testBld.width * 0.5f
    sim.playerY = testBld.y + testBld.height + 0.08f
    sim.stepFrame(1f)
    assertTrue("Doorway prompt should offer ENTER", sim.hudNearbyPrompt?.startsWith("ENTER ") == true)
    assertTrue(sim.interactNearestWorldObject())
    assertEquals(testBld.id, sim.hudInsideBuildingId)
    sim.stepFrame(1f)
    assertTrue(sim.hudActiveBuildingName?.startsWith("INSIDE:") == true)
  }

  @Test
  fun testMeleeAbilitiesAndSpecialEditionsAffectCombatSimulation() {
    val baseProg = OperatorProgressionState()
    val baseLoadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
      emptyList(),
      androidx.compose.ui.graphics.Color.Cyan,
      baseProg,
      25_000L,
    )

    val customProg = baseProg.copy(
      meleeCustom = com.example.data.model.MeleeCustomization(
        equippedMeleeId = "melee_crucible_hellblade",
        equippedMeleeIds = listOf("melee_crucible_hellblade", "melee_katana_oni"),
        bladeEdgeId = "edge_serrated_titanium",
        hiltGripId = "hilt_overclock_servo",
        pommelCoreId = "pommel_capacitor_115",
        elementModId = "thermal",
        slashColorHex = 0xFFFF1744,
      ),
      meleeTierMap = baseProg.meleeTierMap + ("melee_crucible_hellblade" to 12),
      meleeStarMap = baseProg.meleeStarMap + ("melee_crucible_hellblade" to 8),
      abilityCustom = com.example.data.model.SpecialAbilityCustomization(
        equippedPowerId = "power_repulse",
        amplifierModId = "ability_amp_twin_pulse",
        elementInfusionId = "cryo",
        cooldownCoreId = "ability_cd_overdrive",
        auraShapeId = "aura_nova_bolts",
        abilityColorHex = 0xFF00E5FF,
      ),
      equipmentMap = baseProg.equipmentMap + mapOf(
        EquipmentSlotType.LETHAL.id to baseProg.equipmentState(EquipmentSlotType.LETHAL.id).copy(variantId = "explosive"),
        EquipmentSlotType.TACTICAL.id to baseProg.equipmentState(EquipmentSlotType.TACTICAL.id).copy(variantId = "overclocked"),
      ),
      gearCustomizations = mapOf(
        GearSlot.CHEST.id to com.example.data.model.GearSlotCustomization(
          slotId = GearSlot.CHEST.id,
          alloyId = "titanium",
          focusId = "haste",
        ),
      ),
      specialEditionMap = mapOf(
        "weapon:wpn_pulse_carbine" to "apex_omega",
        "melee:melee_crucible_hellblade" to "crucible_infernal",
        "ability:power_repulse" to "cosmic_starlight",
        "outfit:${baseProg.equippedOutfitId}" to "prime_gold",
      ),
    )

    val boostedLoadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
      emptyList(),
      androidx.compose.ui.graphics.Color.Cyan,
      customProg,
      25_000L,
    )

    assertEquals("melee_crucible_hellblade", boostedLoadout.meleeSpec.id)
    assertEquals("apex_omega", boostedLoadout.weaponSpecialEdition.id)
    assertEquals("crucible_infernal", boostedLoadout.meleeSpecialEdition.id)
    assertEquals("cosmic_starlight", boostedLoadout.abilitySpecialEdition.id)
    assertEquals("prime_gold", boostedLoadout.outfitSpecialEdition.id)
    assertTrue("Boosted loadout maxShield should exceed base", boostedLoadout.maxShield > baseLoadout.maxShield)
    assertTrue("Boosted ability power damage should exceed base", boostedLoadout.activePowerDamage > baseLoadout.activePowerDamage)

    val world = com.example.data.model.UniverseCatalog.worldById("mr_crossover_nexus")
    val sim = com.example.ui.screens.ArenaSimState(
      world = world,
      modeId = "hero_patrol",
      loadout = boostedLoadout,
      hasConsumableEquipped = true,
      initialSettings = com.example.data.local.AppSettings(),
      progression = customProg,
      initialBlueEssence = 25_000L,
    )
    sim.hostiles.clear()
    val nearbyHostile = com.example.ui.screens.ArenaHostile(
      x = sim.playerX + 0.12f,
      y = sim.playerY,
      hp = 400,
      maxHp = 400,
      speed = 0.002f,
    )
    sim.hostiles.add(nearbyHostile)
    sim.triggerMeleeStrike()
    assertTrue("Melee strike must set cooldown and deal significant damage", sim.meleeCd > 0f)
    assertTrue("Hostile HP must drop after melee cleave", nearbyHostile.hp < 400)

    sim.triggerPower()
    assertTrue("Cryo infused power should trigger stasis", sim.stasisTicks > 0f)
    assertTrue("Twin pulse + Nova bolts must spawn radial energy bolts", sim.bolts.any { !it.isEnemyShot && it.isSupercharged })

    sim.triggerLethal()
    assertTrue("Lethal equipment must enter cooldown after firing", sim.lethalCd > 0f)
    sim.triggerTactical()
    assertTrue("Tactical equipment must enter cooldown after firing", sim.tacticalCd > 0f)

    assertTrue("Melee catalog should include at least 10 weapons", ProgressionCatalog.meleeWeapons.size >= 10)
    assertTrue("Special Editions should include at least 6 variants", ProgressionCatalog.specialEditions.size >= 6)
    assertEquals("dark_aether", ProgressionCatalog.specialEditionById("dark_aether").id)
    assertEquals(12, customProg.meleeTier("melee_crucible_hellblade"))
    assertEquals(8, customProg.meleeStar("melee_crucible_hellblade"))
    assertEquals(listOf("melee_crucible_hellblade", "melee_katana_oni"), customProg.effectiveMeleeList())
  }

  @Test
  fun testCameraProjectionClippingAndLookControls() {
    val camX = 8.0f
    val camY = 12.0f
    val w = 1280f
    val h = 720f
    val yaws = listOf(
      -kotlin.math.PI.toFloat() * 0.5f, // North
      0f,                              // East
      kotlin.math.PI.toFloat() * 0.5f,  // South
      kotlin.math.PI.toFloat(),         // West
      0.75f,                            // Diagonal
    )

    try {
      // 1. Closed-form world <-> screen round-trip across perspectives, presets, zooms & yaws
      val configs = listOf(
        Triple(com.example.data.local.CameraPerspective.TOP_DOWN, com.example.data.local.MultiCameraPreset.PRIMARY, 1.0f),
        Triple(com.example.data.local.CameraPerspective.THIRD_PERSON, com.example.data.local.MultiCameraPreset.PRIMARY, 1.0f),
        Triple(com.example.data.local.CameraPerspective.THIRD_PERSON, com.example.data.local.MultiCameraPreset.OVER_SHOULDER, 1.35f),
        Triple(com.example.data.local.CameraPerspective.FIRST_PERSON, com.example.data.local.MultiCameraPreset.PRIMARY, 1.0f),
        Triple(com.example.data.local.CameraPerspective.FIRST_PERSON, com.example.data.local.MultiCameraPreset.TACTICAL_DRONE, 1.25f),
        Triple(com.example.data.local.CameraPerspective.THIRD_PERSON, com.example.data.local.MultiCameraPreset.CINEMATIC_ORBIT, 1.10f),
      )

      for ((persp, preset, zoom) in configs) {
        com.example.ui.screens.activeCameraPerspective = persp
        com.example.ui.screens.activeCameraPreset = preset
        com.example.ui.screens.activeCameraZoomMult = zoom
        com.example.ui.screens.activeCameraPitchBias = 0f

        for (yaw in yaws) {
          com.example.ui.screens.activeCameraYawRad = yaw
          val effYaw = com.example.ui.screens.effectiveCameraYawRad()
          val cosY = kotlin.math.cos(effYaw)
          val sinY = kotlin.math.sin(effYaw)
          // Sample point ahead and slightly right of camera focus (within valid near-plane depth)
          val fwd = 2.8f
          val right = 0.65f
          val wx = (camX + 0.5f) + fwd * cosY - right * sinY
          val wy = (camY + 0.5f) + fwd * sinY + right * cosY

          val screen = com.example.ui.screens.worldToPerspectiveScreen(wx, wy, camX, camY, w, h)
          val (rx, ry) = com.example.ui.screens.screenToWorldCoords(screen.x, screen.y, camX, camY, w, h)
          assertEquals("Round-trip X mismatch for $persp/$preset yaw=$yaw", wx, rx, 0.01f)
          assertEquals("Round-trip Y mismatch for $persp/$preset yaw=$yaw", wy, ry, 0.01f)

          // 2. perspectiveScaleForWorld must decrease monotonically with forward distance along any yaw
          if (persp != com.example.data.local.CameraPerspective.TOP_DOWN) {
            val nearX = (camX + 0.5f) + 1.2f * cosY
            val nearY = (camY + 0.5f) + 1.2f * sinY
            val farX = (camX + 0.5f) + 5.5f * cosY
            val farY = (camY + 0.5f) + 5.5f * sinY
            val scaleNear = com.example.ui.screens.perspectiveScaleForWorld(nearX, nearY, camX, camY)
            val scaleFar = com.example.ui.screens.perspectiveScaleForWorld(farX, farY, camX, camY)
            assertTrue("Expected scaleNear ($scaleNear) > scaleFar ($scaleFar) for $persp yaw=$yaw", scaleNear > scaleFar)
          }

          // 3. worldVecToScreenDelta maps camera forward to screen UP (0, -y) and camera right to (+x, 0)
          if (persp != com.example.data.local.CameraPerspective.TOP_DOWN) {
            val fwdScreen = com.example.ui.screens.worldVecToScreenDelta(effYaw)
            assertEquals("Forward screen delta X should be 0 for yaw=$yaw", 0f, fwdScreen.x, 0.002f)
            assertTrue("Forward screen delta Y (${fwdScreen.y}) should point UP (<0)", fwdScreen.y < -0.5f)
            val rightScreen = com.example.ui.screens.worldVecToScreenDelta(effYaw + kotlin.math.PI.toFloat() * 0.5f)
            assertTrue("Right screen delta X (${rightScreen.x}) should point RIGHT (>0.9)", rightScreen.x > 0.9f)
            assertEquals("Right screen delta Y should be 0", 0f, rightScreen.y, 0.002f)
          }
        }
      }

      // 4. Near-plane clipping for segments & quads crossing behind camera
      com.example.ui.screens.activeCameraPerspective = com.example.data.local.CameraPerspective.FIRST_PERSON
      com.example.ui.screens.activeCameraPreset = com.example.data.local.MultiCameraPreset.PRIMARY
      com.example.ui.screens.activeCameraYawRad = 0f // Looking East (+X)
      val focusX = camX + 0.5f
      val focusY = camY + 0.5f
      val nearDepth = com.example.ui.screens.nearClipFwdDepth()

      val behindSeg = com.example.ui.screens.clipSegmentToNearPlane(focusX - 3f, focusY, focusX - 1f, focusY, camX, camY)
      assertEquals("Segment completely behind camera must be culled", null, behindSeg)

      val crossingSeg = com.example.ui.screens.clipSegmentToNearPlane(focusX - 2f, focusY, focusX + 4f, focusY, camX, camY)
      assertTrue("Segment crossing near plane must clip instead of culling", crossingSeg != null)
      val clippedFwd = com.example.ui.screens.cameraRelativeCoords(crossingSeg!!.first.x, crossingSeg.first.y, camX, camY).second
      assertEquals("Clipped start must sit on nearClipFwdDepth", nearDepth, clippedFwd, 0.005f)

      val quad = listOf(
        androidx.compose.ui.geometry.Offset(focusX - 1.5f, focusY - 1f),
        androidx.compose.ui.geometry.Offset(focusX + 2.5f, focusY - 1f),
        androidx.compose.ui.geometry.Offset(focusX + 2.5f, focusY + 1f),
        androidx.compose.ui.geometry.Offset(focusX - 1.5f, focusY + 1f),
      )
      val clippedQuad = com.example.ui.screens.clipWorldQuadToNearPlane(quad, camX, camY)
      assertTrue("Clipped quad must retain 4 vertices", clippedQuad.size >= 4)
      assertTrue(
        "All clipped quad vertices must stay >= nearClipFwdDepth",
        clippedQuad.all { pt ->
          com.example.ui.screens.cameraRelativeCoords(pt.x, pt.y, camX, camY).second >= nearDepth - 0.005f
        },
      )

      // 5. Sim rightLookX/Y right-stick camera steering & camera-relative forward aim in 1P/3P
      val world = com.example.data.model.UniverseCatalog.worldById("mr_crossover_nexus")
      val prog = OperatorProgressionState()
      val loadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
        emptyList(),
        androidx.compose.ui.graphics.Color.Cyan,
        prog,
        5_000L,
      )
      val sim = com.example.ui.screens.ArenaSimState(
        world = world,
        modeId = "hero_patrol",
        loadout = loadout,
        hasConsumableEquipped = false,
        initialSettings = com.example.data.local.AppSettings(
          cameraPerspective = com.example.data.local.CameraPerspective.THIRD_PERSON,
        ),
        progression = prog,
        initialBlueEssence = 5_000L,
      )
      val yawStart = sim.cameraYawRad
      val pitchStart = sim.cameraPitchBias
      sim.rightLookX = 0.8f
      sim.rightLookY = -0.5f
      sim.touchAimActive = false
      sim.stepFrame(1.0f)
      assertTrue("Right look stick X (+0.8) must turn camera right (yaw > yawStart)", sim.cameraYawRad > yawStart)
      assertTrue("Right look stick Y (-0.5, stick up) must pitch camera UP (pitchBias > pitchStart)", sim.cameraPitchBias > pitchStart)
      val pitchAfterUp = sim.cameraPitchBias
      sim.rightLookY = 0.8f
      sim.stepFrame(1.0f)
      assertTrue("Right look stick Y (+0.8, stick down) must pitch camera DOWN (pitchBias < pitchAfterUp)", sim.cameraPitchBias < pitchAfterUp)
      val effYaw = sim.effectiveCameraYawRad()
      val dot = sim.aimX * kotlin.math.cos(effYaw) + sim.aimY * kotlin.math.sin(effYaw)
      assertTrue("Player aim vector must align with effectiveCameraYawRad in 3P (dot=$dot)", dot > 0.98f)
    } finally {
      com.example.ui.screens.activeCameraPerspective = com.example.data.local.CameraPerspective.THIRD_PERSON
      com.example.ui.screens.activeCameraPreset = com.example.data.local.MultiCameraPreset.PRIMARY
      com.example.ui.screens.activeCameraYawRad = -kotlin.math.PI.toFloat() * 0.5f
      com.example.ui.screens.activeCameraPitchBias = 0f
      com.example.ui.screens.activeCameraZoomMult = 1.0f
    }
  }
}

