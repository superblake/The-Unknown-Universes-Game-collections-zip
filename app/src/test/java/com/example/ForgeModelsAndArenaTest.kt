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

  @Test
  fun testSmoothCollisionSeparationAndSafeRespawns() {
    val prog = OperatorProgressionState()
    val world = com.example.data.model.UniverseCatalog.worldById("mr_crossover_nexus")
    val loadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
      emptyList(),
      androidx.compose.ui.graphics.Color.Cyan,
      prog,
      10_000L,
    )
    val sim = com.example.ui.screens.ArenaSimState(
      world = world,
      modeId = "hero_patrol",
      loadout = loadout,
      hasConsumableEquipped = false,
      initialSettings = com.example.data.local.AppSettings(
        cameraPerspective = com.example.data.local.CameraPerspective.TOP_DOWN,
      ),
      progression = prog,
      initialBlueEssence = 10_000L,
    )

    // 1. Even when cornered against top-left outer wall, wave + boss spawns must NEVER clamp onto player
    sim.playerX = 0.25f
    sim.playerY = 0.25f
    sim.hostiles.clear()
    sim.spawnWave(3L)
    assertTrue("Wave 3 must spawn enemies + boss", sim.hostiles.isNotEmpty())
    val minHostileDist = sim.hostiles.minOf { h ->
      kotlin.math.hypot(h.x - sim.playerX, h.y - sim.playerY)
    }
    assertTrue("No enemy or boss should ever spawn on top of player (minDist=$minHostileDist)", minHostileDist >= 0.45f)

    // 2. Hostile standoff & pairwise separation keep characters from overlapping on one spot
    sim.playerX = 12.0f
    sim.playerY = 12.0f
    sim.hostiles.clear()
    val h1 = com.example.ui.screens.ArenaHostile(x = 12.01f, y = 12.0f, hp = 50, maxHp = 50, speed = 0.003f)
    val h2 = com.example.ui.screens.ArenaHostile(x = 12.015f, y = 12.005f, hp = 50, maxHp = 50, speed = 0.003f)
    sim.hostiles.add(h1)
    sim.hostiles.add(h2)
    repeat(8) { sim.stepFrame(0.016f) }
    val d1 = kotlin.math.hypot(h1.x - sim.playerX, h1.y - sim.playerY)
    val d2 = kotlin.math.hypot(h2.x - sim.playerX, h2.y - sim.playerY)
    val pairDist = kotlin.math.hypot(h1.x - h2.x, h1.y - h2.y)
    assertTrue("Hostiles must maintain standoff from player (d1=$d1, d2=$d2)", d1 >= 0.015f && d2 >= 0.015f)
    assertTrue("Overlapping hostiles must separate instead of stacking (pairDist=$pairDist)", pairDist > 0.01f)

    // 3. Gateway corner-bevel slide glides smoothly through doorway rather than getting snagged
    sim.hostiles.clear()
    sim.playerX = 7.90f
    sim.playerY = 4.0f + com.example.ui.screens.ARENA_BORDER_HALF_GATE + 0.04f
    sim.playerVelX = 0f
    sim.playerVelY = 0f
    sim.joyDx = 1.0f
    sim.joyDy = 0.0f
    repeat(40) { sim.stepFrame(0.016f) }
    assertTrue("Corner-bevel slide should glide cleanly past wall into gateway (playerX=${sim.playerX})", sim.playerX > 8.05f)
  }

  @Test
  fun testFullOsImageExportFreeBrowsersLegoOutfitsAndPlatforms() {
    // 1. Verify free open-source browsers and extended platform presets
    val browsers = com.example.data.model.UniverseCatalog.freeBrowsers
    assertTrue("Should include at least 8 free browsers", browsers.size >= 8)
    assertTrue(browsers.any { it.id == "firefox" })
    assertTrue(browsers.any { it.id == "chromium" })
    assertTrue(browsers.any { it.id == "brave" })
    assertTrue(browsers.any { it.id == "librewolf" })

    val platforms = com.example.data.model.UniverseCatalog.consoleTargets
    listOf("steam_deck", "linux_native", "raspberry_pi", "macos_bsd", "android_waydroid").forEach { id ->
      assertTrue("Missing platform preset $id", platforms.any { it.id == id })
    }

    // 2. Verify Lego-inspired outfits and Brick-Verse world
    assertEquals("brick_verse_nexus", com.example.data.model.UniverseCatalog.worldById("brick_verse_nexus").id)
    val editions = ProgressionCatalog.specialEditions
    listOf("lego_brick_minifig", "lego_stud_armored", "lego_master_builder").forEach { id ->
      assertTrue("Missing Lego outfit $id", editions.any { it.id == id })
    }

    // 3. Verify Full Version OS Install, ISO Manifest, and Live USB Builder
    val profile = com.example.data.model.OperatorProfile(
      userId = "u1",
      callsign = "BlakePrime",
      activeUniverseId = "brick_verse_nexus",
      activeMode = "sandbox",
      consolePreset = "linux_native",
      totalEssence = 9999L,
    )
    val rig = RigAsset(id = "r1", userId = "u1", name = "Brick Builder", archetype = "operator")
    assertEquals("Brick Builder", rig.name)
    val liveUsb = com.example.export.PortablePackageGenerator.generateLiveUsbCreatorScript(profile, "high")
    assertTrue(liveUsb.contains("FULL VERSION 4.2.0"))
    assertTrue(liveUsb.contains("UNKNOWNOS_FULL"))
    assertTrue(liveUsb.contains("${'$'}{DEVICE}1"))
  }

  @Test
  fun testDrawingAndGameWorldEnvironmentsDistinctSectionsPropsAndWater() {
    val prog = OperatorProgressionState()
    val loadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
      emptyList(),
      androidx.compose.ui.graphics.Color.Cyan,
      prog,
      5_000L,
    )

    fun simFor(worldId: String): com.example.ui.screens.ArenaSimState {
      val areaId = com.example.data.model.UniverseCatalog.primaryAreaIdForWorld(worldId)
      val worldProg = prog.copy(activeAreaId = areaId)
      return com.example.ui.screens.ArenaSimState(
        world = com.example.data.model.UniverseCatalog.worldById(worldId),
        modeId = "hero_patrol",
        loadout = loadout,
        hasConsumableEquipped = false,
        initialSettings = com.example.data.local.AppSettings(
          cameraPerspective = com.example.data.local.CameraPerspective.THIRD_PERSON,
        ),
        progression = worldProg,
        initialBlueEssence = 5_000L,
      )
    }

    // 1. Primary area mapping aligns each game/drawing universe to its distinct themed area
    assertEquals("area_mended_convergence", com.example.data.model.UniverseCatalog.primaryAreaIdForWorld("brick_verse_nexus"))
    assertEquals("area_col_custom_cod_mw_warzone", com.example.data.model.UniverseCatalog.primaryAreaIdForWorld("cod_mw"))
    assertEquals("area_gotham_blackgate", com.example.data.model.UniverseCatalog.primaryAreaIdForWorld("gotham_arkham"))
    assertEquals("area_blacklight_hive", com.example.data.model.UniverseCatalog.primaryAreaIdForWorld("blacklight_conduit"))
    assertEquals("area_destiny_tower", com.example.data.model.UniverseCatalog.primaryAreaIdForWorld("destiny_guardians"))
    assertEquals("area_just_cause_medici", com.example.data.model.UniverseCatalog.primaryAreaIdForWorld("just_cause_mobile"))

    // 2. Lego Brick-Verse Nexus includes stud lagoon, brick stacks & distinct sections
    val brickSim = simFor("brick_verse_nexus")
    assertTrue("Brick-Verse should have Brick/Stud sections", brickSim.mapSections.any { it.name.contains("Brick", ignoreCase = true) || it.name.contains("Stud", ignoreCase = true) })
    assertTrue("Brick-Verse should spawn LEGO_BRICK_STACK props", brickSim.structureProps.any { it.kind == com.example.ui.screens.StructurePropKind.LEGO_BRICK_STACK })
    assertTrue("Brick-Verse should include stud lagoon water zone", brickSim.waterZones.any { it.id == "wat_brick_stud_lagoon" })

    // 3. Gotham Arkham includes harbor bay, glide channel & Blackgate fence props
    val gothamSim = simFor("gotham_arkham")
    assertTrue("Gotham Arkham should have Blackgate/Gotham sections", gothamSim.mapSections.any { it.name.contains("Blackgate", ignoreCase = true) || it.name.contains("Gotham", ignoreCase = true) })
    assertTrue("Gotham Arkham should include Harbor Bay & Glide Channel water zones", gothamSim.waterZones.any { it.id == "wat_arkham_harbor_bay" } && gothamSim.waterZones.any { it.id == "wat_arkham_glide_channel" })
    assertTrue("Gotham Arkham should spawn BLACKGATE_FENCE & WATER_HYDRA_BASIN props", gothamSim.structureProps.any { it.kind == com.example.ui.screens.StructurePropKind.BLACKGATE_FENCE } && gothamSim.structureProps.any { it.kind == com.example.ui.screens.StructurePropKind.WATER_HYDRA_BASIN })

    // 4. Blacklight Conduit includes Gentek tendril pylons & spiked Water Hydra channel
    val blacklightSim = simFor("blacklight_conduit")
    assertTrue("Blacklight should have Gentek/Blackwatch sections", blacklightSim.mapSections.any { it.name.contains("Gentek", ignoreCase = true) || it.name.contains("Blackwatch", ignoreCase = true) })
    assertTrue("Blacklight should spawn GENTEK_TENDRIL_PYLON props", blacklightSim.structureProps.any { it.kind == com.example.ui.screens.StructurePropKind.GENTEK_TENDRIL_PYLON })
    assertTrue("Blacklight should include Water Hydra channel", blacklightSim.waterZones.any { it.id == "wat_blacklight_hydra_channel" })

    // 5. Call of Duty MW / Zombies includes Warzone/Verdansk/Kino sections & boarded zombie windows
    val codSim = simFor("cod_mw")
    assertTrue("CoD MW should have Verdansk/Nuketown/Kino sections", codSim.mapSections.any { it.name.contains("Verdansk", ignoreCase = true) || it.name.contains("Nuketown", ignoreCase = true) || it.name.contains("Kino", ignoreCase = true) })
    assertTrue("CoD MW should spawn ZOMBIE_WINDOW_BARRICADE props", codSim.structureProps.any { it.kind == com.example.ui.screens.StructurePropKind.ZOMBIE_WINDOW_BARRICADE })

    // 6. Destiny & Just Cause feature tailored worlds & cove/tower zones
    val destinySim = simFor("destiny_guardians")
    assertTrue("Destiny should have Traveler/Tower sections", destinySim.mapSections.any { it.name.contains("Traveler", ignoreCase = true) || it.name.contains("Tower", ignoreCase = true) })
    val jcSim = simFor("just_cause_mobile")
    assertTrue("Just Cause should have Medici/Sirocco sections", jcSim.mapSections.any { it.name.contains("Medici", ignoreCase = true) || it.name.contains("Sirocco", ignoreCase = true) })
    assertTrue("Just Cause should include Medici Cove water zone", jcSim.waterZones.any { it.id == "wat_medici_cove" })
  }

  @Test
  fun testCallsignNormalizationAndSanitization() {
    assertEquals(
      "Shadow Wolf",
      com.example.data.remote.FirestoreSyncCodec.normalizeCallsignInput("  Shadow\n   Wolf  "),
    )
    assertEquals(
      "X",
      com.example.data.remote.FirestoreSyncCodec.normalizeCallsignInput(" X "),
    )
    assertEquals(
      "VanguardPrime",
      com.example.data.remote.FirestoreSyncCodec.sanitizeCallsign(" X "),
    )
    assertEquals(
      "SuperBlake",
      com.example.data.remote.FirestoreSyncCodec.sanitizeCallsign("SuperBlake"),
    )
  }

  @Test
  fun testEnvironmentMovementRegistrationAcrossCamerasAndZones() {
    val prog = OperatorProgressionState(activeAreaId = "area_gotham_blackgate")
    val world = com.example.data.model.UniverseCatalog.worldById("gotham_arkham")
    val loadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
      emptyList(),
      androidx.compose.ui.graphics.Color.Cyan,
      prog,
      10_000L,
    )

    // 1. TOP_DOWN: +X / -Y joystick directly moves player East / North and updates camera origin + renderNonce
    val topSim = com.example.ui.screens.ArenaSimState(
      world = world,
      modeId = "hero_patrol",
      loadout = loadout,
      hasConsumableEquipped = false,
      initialSettings = com.example.data.local.AppSettings(
        cameraPerspective = com.example.data.local.CameraPerspective.TOP_DOWN,
      ),
      progression = prog,
      initialBlueEssence = 10_000L,
    )
    topSim.hostiles.clear()
    topSim.playerX = 12.0f
    topSim.playerY = 12.0f
    val startCamX = topSim.camX
    val nonceBefore = topSim.renderNonce
    topSim.joyDx = 1.0f
    topSim.joyDy = 0.0f
    repeat(20) { topSim.stepFrame(0.016f) }
    assertTrue("TOP_DOWN East input must advance playerX cleanly (x=${topSim.playerX})", topSim.playerX > 12.14f)
    assertTrue("TOP_DOWN camera origin must track player movement (camX=${topSim.camX}, start=$startCamX)", topSim.camX > startCamX + 0.08f)
    assertTrue("renderNonce must advance while moving", topSim.renderNonce > nonceBefore)

    // 2. THIRD_PERSON rotated East (yaw = 0 rad): pushing stick forward (joyDy = -1f) moves player +X
    val tpSim = com.example.ui.screens.ArenaSimState(
      world = world,
      modeId = "hero_patrol",
      loadout = loadout,
      hasConsumableEquipped = false,
      initialSettings = com.example.data.local.AppSettings(
        cameraPerspective = com.example.data.local.CameraPerspective.THIRD_PERSON,
      ),
      progression = prog,
      initialBlueEssence = 10_000L,
    )
    tpSim.hostiles.clear()
    tpSim.playerX = 12.0f
    tpSim.playerY = 12.0f
    tpSim.cameraYawRad = 0f // facing East (+X)
    tpSim.joyDx = 0f
    tpSim.joyDy = -1.0f // forward stick
    repeat(20) { tpSim.stepFrame(0.016f) }
    assertTrue("THIRD_PERSON forward stick facing East must move player +X (x=${tpSim.playerX})", tpSim.playerX > 12.14f)
    assertTrue("THIRD_PERSON forward stick facing East should keep minimal Y drift (y=${tpSim.playerY})", kotlin.math.abs(tpSim.playerY - 12.0f) < 0.05f)

    // 3. FIRST_PERSON facing South (+Y): strafe right (joyDx = +1f) moves player West (-X)
    tpSim.setCameraPerspective(com.example.data.local.CameraPerspective.FIRST_PERSON)
    tpSim.playerX = 12.0f
    tpSim.playerY = 12.0f
    tpSim.playerVelX = 0f
    tpSim.playerVelY = 0f
    tpSim.cameraYawRad = kotlin.math.PI.toFloat() * 0.5f // facing South (+Y)
    tpSim.joyDx = 1.0f
    tpSim.joyDy = 0f
    repeat(20) { tpSim.stepFrame(0.016f) }
    assertTrue("FIRST_PERSON right strafe facing South must move player West (-X, x=${tpSim.playerX})", tpSim.playerX < 11.88f)

    // 4. Environment zone registration: section transitions, water wading, rest camps, and outer frontier
    val waterZone = topSim.waterZones.first()
    topSim.playerX = waterZone.x
    topSim.playerY = waterZone.y
    topSim.joyDx = 0.2f
    topSim.joyDy = 0f
    topSim.stepFrame(0.016f)
    assertTrue("Entering water zone must register hudInWater", topSim.hudInWater)

    val camp = topSim.restCamps.first()
    topSim.playerX = camp.x
    topSim.playerY = camp.y
    topSim.stepFrame(0.016f)
    assertTrue("Entering rest camp must register hudInRestCamp", topSim.hudInRestCamp)

    topSim.playerX = 0.6f
    topSim.playerY = 0.6f
    topSim.stepFrame(0.016f)
    assertTrue("Entering border edge must register hudInOuterFrontier", topSim.hudInOuterFrontier)
    assertTrue("Section HUD name must match current coordinates", topSim.hudCurrentSectionName.isNotBlank())
  }

  @Test
  fun testGamepadBridgeIgnoresIdleZeroAxesAndAcceptsActiveMotion() {
    com.example.util.GamepadInputBridge.resetStateForTesting()
    try {
      assertFalse(com.example.util.GamepadInputBridge.state.value.connected)
      // Sub-deadzone / zero motion packet must not connect controller or clobber touch/keyboard
      assertFalse(com.example.util.GamepadInputBridge.applyMotionAxes(0.02f, -0.05f, deviceName = "VirtualPad"))
      assertFalse(com.example.util.GamepadInputBridge.state.value.connected)

      // Real stick deflection connects and exposes rescaled axes
      assertTrue(com.example.util.GamepadInputBridge.applyMotionAxes(0.85f, -0.50f, deviceName = "DualSense"))
      assertTrue(com.example.util.GamepadInputBridge.state.value.connected)
      assertEquals("DualSense", com.example.util.GamepadInputBridge.state.value.deviceName)
      assertTrue(com.example.util.GamepadInputBridge.state.value.leftX > 0.7f)
      assertTrue(com.example.util.GamepadInputBridge.state.value.leftY < -0.3f)

      // Releasing an already connected stick returns axes cleanly to 0f
      assertTrue(com.example.util.GamepadInputBridge.applyMotionAxes(0f, 0f, deviceName = "DualSense"))
      assertEquals(0f, com.example.util.GamepadInputBridge.state.value.leftX, 0.001f)
      assertEquals(0f, com.example.util.GamepadInputBridge.state.value.leftY, 0.001f)
    } finally {
      com.example.util.GamepadInputBridge.resetStateForTesting()
    }
  }

  @Test
  fun testRooftopsLaddersUndergroundBunkerAndTerrainIndentations() {
    val prog = OperatorProgressionState()
    val world = com.example.data.model.UniverseCatalog.worldById("sector_zero")
    val loadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
      emptyList(),
      androidx.compose.ui.graphics.Color.Cyan,
      prog,
      1000L,
    )
    val sim = com.example.ui.screens.ArenaSimState(
      world = world,
      modeId = "hero_patrol",
      loadout = loadout,
      hasConsumableEquipped = false,
      initialSettings = com.example.data.local.AppSettings(),
    )

    // 1. Terrain Indentations Verification (center spawn plaza stays flush at 0.0f)
    assertEquals(0.0f, sim.terrainElevationAt(12f, 12f), 0.01f)
    assertEquals(-0.45f, sim.terrainElevationAt(12f, 12f + 4.5f), 0.01f) // Outer sunken promenade ring
    assertEquals(-0.6f, sim.terrainElevationAt(12f, 3.0f), 0.01f) // North trench
    assertEquals(-0.5f, sim.terrainElevationAt(3.0f, 12.0f), 0.01f) // West trench
    assertEquals(0.0f, sim.terrainElevationAt(1.0f, 1.0f), 0.01f) // Regular ground surface

    // 2. Subterranean Entrances, Tunnels & Multi-Sector Exits
    assertTrue("Expected at least 5 underground entrances/exits", sim.undergroundPortals.size >= 5)
    assertTrue(
      "Place destinations should expose UNDERGROUND portals",
      sim.placeDestinations().count { it.kind == "UNDERGROUND" } >= 5,
    )

    val hubPortal = sim.undergroundPortals.first { it.id == "ug_crater_hub" }
    assertEquals(0.0f, hubPortal.surfaceZ, 0.01f)
    sim.playerX = hubPortal.x
    sim.playerY = hubPortal.y
    assertTrue("Near central plaza hatch must trigger underground bunker entry", sim.interactNearestWorldObject())
    assertTrue("Player should now be underground", sim.isUnderground)
    assertEquals(-0.65f, sim.playerZ, 0.01f)
    assertTrue("Climbing animation flag should be active during transition", sim.isClimbing)
    assertTrue("Climbing ticks should be positive", sim.climbAnimTicks > 0f)

    // Climbing back to surface
    assertTrue("Interacting underground should surface via hatch", sim.interactNearestWorldObject())
    assertFalse("Player should no longer be underground", sim.isUnderground)

    // Enter via North Trench Stairwell, move mid-tunnel (exit blocked), then exit at East Boulevard Subway Stairs
    sim.playerX = 12.0f
    sim.playerY = 2.85f
    sim.stepFrame(1f)
    assertEquals("ENTER BUNKER", sim.hudNearbyPrompt)
    assertTrue("North trench stairwell should enter underground", sim.interactNearestWorldObject())
    assertTrue("Player should be underground after North trench entry", sim.isUnderground)

    sim.playerX = 12.0f
    sim.playerY = 7.5f
    sim.stepFrame(1f)
    assertEquals("FOLLOW TUNNEL TO EXIT", sim.hudNearbyPrompt)
    assertFalse("Mid-tunnel away from an exit must not surface", sim.interactNearestWorldObject())
    assertTrue("Player must remain underground away from exits", sim.isUnderground)

    sim.playerX = 20.8f
    sim.playerY = 12.0f
    sim.stepFrame(1f)
    assertEquals("EXIT SURFACE ↑", sim.hudNearbyPrompt)
    assertTrue("East subway stairwell exit must allow surfacing", sim.interactNearestWorldObject())
    assertFalse("Player should be back on the surface", sim.isUnderground)

    // 3. Building Rooftop Ladder & Vantage Point
    val targetBld = sim.buildings.first()
    // Move to ladder side of building (away from direct doorway)
    sim.playerX = targetBld.x + targetBld.width * 0.85f
    sim.playerY = targetBld.y + targetBld.height + 0.12f
    assertTrue("Interacting near building ladder should climb to rooftop", sim.interactNearestWorldObject())
    assertTrue("Player should now be on rooftop", sim.isOnRooftop)
    assertEquals(targetBld.id, sim.rooftopBuildingId)
    assertEquals(0.38f, sim.playerZ, 0.01f)
    assertTrue("Climbing animation flag should be active during ladder ascent", sim.isClimbing)

    // Climbing down from rooftop
    assertTrue("Interacting on rooftop should descend ladder to street", sim.interactNearestWorldObject())
    assertFalse("Player should no longer be on rooftop", sim.isOnRooftop)

    // Back-side ladder also allows climbing onto rooftop from opposite side
    sim.playerX = targetBld.x + targetBld.width * 0.84f
    sim.playerY = targetBld.y - 0.06f
    sim.stepFrame(1f)
    assertEquals("CLIMB LADDER", sim.hudNearbyPrompt)
    assertTrue("Back-side building ladder should also climb to rooftop", sim.interactNearestWorldObject())
    assertTrue("Player should be on rooftop via back ladder", sim.isOnRooftop)
    assertTrue("Descend back down to street", sim.interactNearestWorldObject())
    assertFalse("Player should be back at street level", sim.isOnRooftop)

    // 4. Kinematics Skeletal Rig Evaluation for Run and Climb
    val origin = androidx.compose.ui.geometry.Offset(200f, 300f)
    val pose = com.example.data.model.UniverseCatalog.defaultPoseMap()
    val runSkel = RigEvaluator.evaluate(origin, 120f, pose, "run", frame = 10f, ikEnabled = true)
    val climbSkel = RigEvaluator.evaluate(origin, 120f, pose, "climb", frame = 15f, ikEnabled = true)
    assertTrue("Run head should be finite", runSkel.head.x.isFinite() && runSkel.head.y.isFinite())
    assertTrue("Climb head should be finite", climbSkel.head.x.isFinite() && climbSkel.head.y.isFinite())
    assertTrue("Climb hand should be finite", climbSkel.rHand.x.isFinite() && climbSkel.rHand.y.isFinite())
  }

  @Test
  fun testComprehensiveEnvironmentInteractionsAnd3DScreenTap() {
    val settings = com.example.data.local.AppSettings()
    assertEquals("interact", settings.controllerActionY)
    assertEquals("power", settings.controllerActionX)

    val prog = OperatorProgressionState()
    val world = com.example.data.model.UniverseCatalog.worldById("sector_zero")
    val loadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
      emptyList(),
      androidx.compose.ui.graphics.Color.Cyan,
      prog,
      5000L,
    )
    val sim = com.example.ui.screens.ArenaSimState(
      world = world,
      modeId = "hero_patrol",
      loadout = loadout,
      hasConsumableEquipped = false,
      initialSettings = settings,
    )

    // 1. Bidirectional Zipline (board from destination end x2, y2 and ride back toward x1, y1)
    val zip = sim.zipLines.first()
    sim.playerX = zip.x2
    sim.playerY = zip.y2
    sim.stepFrame(1f)
    assertEquals("ZIPLINE", sim.hudNearbyPrompt)
    assertTrue(sim.interactNearestWorldObject())
    assertTrue(sim.hudOnZipline)
    assertTrue(sim.activeZipReverse)
    sim.stepFrame(1f)
    sim.activeZipLine = null
    sim.activeZipReverse = false
    sim.hudOnZipline = false

    // 2. Traps & Structure Props are interactable and show prompts
    val trap = sim.traps.first { it.id == "trap_b_4" }
    sim.playerX = trap.x
    sim.playerY = trap.y
    sim.stepFrame(1f)
    assertTrue("Prompt should offer trap arming, got ${sim.hudNearbyPrompt}", sim.hudNearbyPrompt?.contains("TRAP") == true)
    assertTrue(sim.interactNearestWorldObject())
    assertTrue("Trap cooldown should engage after arming", trap.cooldownTicks > 0f)

    val prop = sim.structureProps.first { it.kind == com.example.ui.screens.StructurePropKind.WATCHTOWER }
    val scoreBeforeProp = sim.hudScore
    sim.playerX = prop.x
    sim.playerY = prop.y
    sim.stepFrame(1f)
    assertTrue("Structure prop should surface an action prompt, got ${sim.hudNearbyPrompt}", sim.hudNearbyPrompt != null)
    assertTrue(sim.interactNearestWorldObject())
    assertTrue("Structure prop interaction should grant score/cooldown", prop.interactCdTicks > 0f || sim.hudScore >= scoreBeforeProp)

    // 3. Explored Building Interior Cache + Exit Door
    val bld = sim.buildings.first()
    bld.explored = true
    sim.playerX = bld.x + bld.width * 0.5f
    sim.playerY = bld.y + bld.height * 0.78f
    sim.stepFrame(1f)
    assertEquals("INTERIOR CACHE", sim.hudNearbyPrompt)
    assertTrue(sim.interactNearestWorldObject())
    sim.stepFrame(1f)
    assertEquals("EXIT BUILDING", sim.hudNearbyPrompt)
    assertTrue(sim.interactNearestWorldObject())
    assertTrue("Player should exit south onto street", sim.playerY > bld.y + bld.height)

    // 4. Rooftop edge auto-landing when stepping off roof
    sim.playerX = bld.x + bld.width * 0.84f
    sim.playerY = bld.y + bld.height + 0.04f
    assertTrue(sim.interactNearestWorldObject())
    assertTrue(sim.isOnRooftop)
    sim.climbAnimTicks = 0f
    sim.playerX = bld.x + bld.width + 0.85f
    sim.playerY = bld.y - 1.5f
    sim.stepFrame(1f)
    assertFalse("Stepping past rooftop perimeter must drop player safely to street", sim.isOnRooftop)

    // 5. 3D Screen-Space Tap Picking in THIRD_PERSON hits elevated exterior ladder
    com.example.ui.screens.activeCameraPerspective = com.example.data.local.CameraPerspective.THIRD_PERSON
    com.example.ui.screens.activeCameraYawRad = (-kotlin.math.PI * 0.5).toFloat()
    sim.playerX = bld.x + bld.width * 0.84f
    sim.playerY = bld.y + bld.height + 0.14f
    sim.camX = sim.playerX - 0.5f
    sim.camY = sim.playerY - 0.5f
    val ladderScreen = com.example.ui.screens.world3dToScreen(
      wx = bld.x + bld.width * 0.84f,
      wy = bld.y + bld.height + 0.055f,
      wz = 0.25f,
      camX = sim.cameraOriginX(),
      camY = sim.cameraOriginY(),
      w = 1080f,
      h = 1920f,
    )
    val hit = com.example.ui.screens.findScreenTappedInteractiveTarget(
      px = ladderScreen.x,
      py = ladderScreen.y,
      sim = sim,
      camX = sim.cameraOriginX(),
      camY = sim.cameraOriginY(),
      w = 1080f,
      h = 1920f,
    )
    assertTrue("Expected 3D screen tap on ladder to hit ladder target, got ${hit?.kind}", hit?.kind == "ladder")
    assertTrue(sim.handleScreenTapObject(hit!!.kind, hit.id, hit.wx, hit.wy))
    assertTrue("Tapping ladder in 3D view must climb onto rooftop", sim.isOnRooftop)
  }

  @Test
  fun testSemiMapCoordinateMappingAndRadarBuildingStructures() {
    val fullView = com.example.ui.screens.semiMapViewBounds(12f, 12f, zoomed = false)
    assertEquals(0f, fullView.left, 0.001f)
    assertEquals(0f, fullView.top, 0.001f)
    assertEquals(com.example.ui.screens.ARENA_WORLD_SIZE, fullView.width, 0.001f)
    assertEquals(com.example.ui.screens.ARENA_WORLD_SIZE, fullView.height, 0.001f)

    // Near corner edge, zoomed view stays clamped inside [0..24]
    val edgeView = com.example.ui.screens.semiMapViewBounds(0.5f, 23.5f, zoomed = true)
    assertTrue(edgeView.left >= 0f && edgeView.top >= 0f)
    assertTrue(edgeView.right <= com.example.ui.screens.ARENA_WORLD_SIZE + 0.001f)
    assertTrue(edgeView.bottom <= com.example.ui.screens.ARENA_WORLD_SIZE + 0.001f)

    // World <-> screen round-trip stays accurate
    val pxPt = com.example.ui.screens.semiMapWorldToScreen(13.25f, 9.75f, fullView, 480f, 480f)
    val backWorld = com.example.ui.screens.semiMapScreenToWorld(pxPt.x, pxPt.y, fullView, 480f, 480f)
    assertEquals(13.25f, backWorld.x, 0.02f)
    assertEquals(9.75f, backWorld.y, 0.02f)

    // All buildings, water zones, underground portals, and ziplines have valid finite coordinates
    val prog = OperatorProgressionState()
    val world = com.example.data.model.UniverseCatalog.worldById("sector_zero")
    val loadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
      emptyList(),
      androidx.compose.ui.graphics.Color.Cyan,
      prog,
      5000L,
    )
    val sim = com.example.ui.screens.ArenaSimState(
      world = world,
      modeId = "hero_patrol",
      loadout = loadout,
      hasConsumableEquipped = false,
    )
    assertEquals(9, sim.mapSections.size)
    assertTrue("Expected buildings for radar structure footprints", sim.buildings.size >= 25)
    assertTrue(sim.buildings.all { b -> b.x.isFinite() && b.y.isFinite() && b.width > 0f && b.height > 0f })
    assertTrue(sim.undergroundPortals.size >= 5)
    assertTrue(sim.waterZones.isNotEmpty())
  }

  @Test
  fun testSkyPlatformsAndUndergroundSeparation() {
    val prog = OperatorProgressionState()
    val world = com.example.data.model.UniverseCatalog.worldById("sector_zero")
    val loadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
      emptyList(),
      androidx.compose.ui.graphics.Color.Cyan,
      prog,
      5000L,
    )
    val sim = com.example.ui.screens.ArenaSimState(
      world = world,
      modeId = "survival",
      loadout = loadout,
      hasConsumableEquipped = false,
    )

    // Verify Sky Platforms & Ladders populated
    assertTrue("Expected Sky Platforms network", sim.skyPlatforms.size >= 5)
    assertTrue("Expected High-Altitude Sky Ladders", sim.skyLadders.size >= 4)
    assertTrue("Sky ladders must reach from surface 0f to sky platforms 0.95f", sim.skyLadders.all { it.bottomZ == 0.0f && it.topZ >= 0.90f })

    // Verify Elevation separation: Ground vs Underground vs Rooftop vs Sky Platform
    sim.isUnderground = false
    sim.isOnRooftop = false
    sim.isOnSkyPlatform = false
    assertEquals(0.0f, sim.playerZ, 0.01f)

    sim.isUnderground = true
    assertEquals(-0.65f, sim.playerZ, 0.01f)

    sim.isUnderground = false
    sim.isOnRooftop = true
    assertEquals(0.38f, sim.playerZ, 0.01f)

    sim.isOnRooftop = false
    sim.isOnSkyPlatform = true
    assertEquals(0.95f, sim.playerZ, 0.01f)

    // Verify isCoordOnSkyPlatform helper identifies platforms and catwalks
    val centralPlat = sim.isCoordOnSkyPlatform(12.0f, 12.0f)
    assertTrue("Center must be on Central Sky Aerodrome", centralPlat != null && centralPlat.id == "sky_central")
    val northBridge = sim.isCoordOnSkyPlatform(12.0f, 8.5f)
    assertTrue("Must be on North Skybridge", northBridge != null && northBridge.isBridge)
  }

  @Test
  fun testEmptyMapFixProjectionBoundsAcrossAllPerspectivesAndLayers() {
    val prevPersp = com.example.ui.screens.activeCameraPerspective
    val prevYaw = com.example.ui.screens.activeCameraYawRad
    val prevBaseZ = com.example.ui.screens.activeCameraBaseZ
    val prevZoom = com.example.ui.screens.activeCameraZoomMult
    try {
      val prog = OperatorProgressionState()
      val world = com.example.data.model.UniverseCatalog.worldById("sector_zero")
      val loadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
        emptyList(),
        androidx.compose.ui.graphics.Color.Cyan,
        prog,
        5000L,
      )
      val sim = com.example.ui.screens.ArenaSimState(
        world = world,
        modeId = "hero_patrol",
        loadout = loadout,
        hasConsumableEquipped = false,
      )
      com.example.ui.screens.activeCameraZoomMult = 1.0f
      com.example.ui.screens.activeCameraYawRad = (-kotlin.math.PI * 0.5).toFloat()

      val perspectives = listOf(
        com.example.data.local.CameraPerspective.TOP_DOWN,
        com.example.data.local.CameraPerspective.THIRD_PERSON,
        com.example.data.local.CameraPerspective.FIRST_PERSON,
      )
      val baseZs = floatArrayOf(0.0f, -0.65f, 0.95f)
      for (persp in perspectives) {
        com.example.ui.screens.activeCameraPerspective = persp
        for (bz in baseZs) {
          com.example.ui.screens.activeCameraBaseZ = bz
          for (sp in sim.skyPlatforms) {
            val pt = com.example.ui.screens.world3dToScreen(
              wx = sp.x + sp.width * 0.5f,
              wy = sp.y + sp.height * 0.5f,
              wz = sp.elevationZ,
              camX = sim.cameraOriginX(),
              camY = sim.cameraOriginY(),
              w = 1080f,
              h = 1920f,
            )
            assertTrue("Expected finite screen coord for ${sp.id} in $persp", pt.x.isFinite() && pt.y.isFinite())
            assertTrue(
              "Expected bounded screen coord (no near-plane blowup) for ${sp.id} in $persp at baseZ=$bz, got $pt",
              kotlin.math.abs(pt.x) < 20000f && kotlin.math.abs(pt.y) < 20000f,
            )
          }
        }
      }

      // 3D Screen Tap Picking hits full-height Sky Ladder from widened distance
      com.example.ui.screens.activeCameraPerspective = com.example.data.local.CameraPerspective.THIRD_PERSON
      com.example.ui.screens.activeCameraBaseZ = 0f
      val sl = sim.skyLadders.first { it.id == "sl_center" }
      sim.playerX = sl.x + 0.60f
      sim.playerY = sl.y + 0.25f
      sim.camX = sim.playerX - 0.5f
      sim.camY = sim.playerY - 0.5f
      val slScr = com.example.ui.screens.world3dToScreen(
        wx = sl.x,
        wy = sl.y,
        wz = 0.72f,
        camX = sim.cameraOriginX(),
        camY = sim.cameraOriginY(),
        w = 1080f,
        h = 1920f,
      )
      val hitSky = com.example.ui.screens.findScreenTappedInteractiveTarget(
        px = slScr.x,
        py = slScr.y,
        sim = sim,
        camX = sim.cameraOriginX(),
        camY = sim.cameraOriginY(),
        w = 1080f,
        h = 1920f,
      )
      assertTrue("Expected tap along sky ladder height to pick sky_ladder, got ${hitSky?.kind}", hitSky?.kind == "sky_ladder")

      // Underground screen tap hits underground exit hatch when underground
      sim.isUnderground = true
      com.example.ui.screens.activeCameraBaseZ = -0.65f
      val ug = sim.undergroundPortals.first { it.id == "ug_crater_hub" }
      sim.playerX = ug.x + 0.20f
      sim.playerY = ug.y + 0.40f
      sim.camX = sim.playerX - 0.5f
      sim.camY = sim.playerY - 0.5f
      val ugScr = com.example.ui.screens.world3dToScreen(
        wx = ug.x,
        wy = ug.y,
        wz = -0.60f,
        camX = sim.cameraOriginX(),
        camY = sim.cameraOriginY(),
        w = 1080f,
        h = 1920f,
      )
      val hitUg = com.example.ui.screens.findScreenTappedInteractiveTarget(
        px = ugScr.x,
        py = ugScr.y,
        sim = sim,
        camX = sim.cameraOriginX(),
        camY = sim.cameraOriginY(),
        w = 1080f,
        h = 1920f,
      )
      assertTrue("Expected underground exit hatch tap hit, got ${hitUg?.kind}", hitUg?.kind == "underground")
    } finally {
      com.example.ui.screens.activeCameraPerspective = prevPersp
      com.example.ui.screens.activeCameraYawRad = prevYaw
      com.example.ui.screens.activeCameraBaseZ = prevBaseZ
      com.example.ui.screens.activeCameraZoomMult = prevZoom
    }
  }

  @Test
  fun testSkyLadderAndBuildingLadderReachRetentionAndUndergroundIsolation() {
    val prog = OperatorProgressionState()
    val world = com.example.data.model.UniverseCatalog.worldById("sector_zero")
    val loadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
      emptyList(),
      androidx.compose.ui.graphics.Color.Cyan,
      prog,
      5000L,
    )
    val sim = com.example.ui.screens.ArenaSimState(
      world = world,
      modeId = "hero_patrol",
      loadout = loadout,
      hasConsumableEquipped = false,
    )

    // 1. Sky ladder widened climb trigger reach (0.72f away) & stable platform retention
    val southLadder = sim.skyLadders.first { it.id == "sl_south" }
    sim.playerX = southLadder.x + 0.65f
    sim.playerY = southLadder.y + 0.25f
    sim.stepFrame(1f)
    assertEquals("CLIMB TO SKY PLATFORM ↑", sim.hudNearbyPrompt)
    assertTrue("Climbing sky ladder from widened reach must succeed", sim.interactNearestWorldObject())
    assertTrue("Player must be on Sky Platform", sim.isOnSkyPlatform)
    sim.climbAnimTicks = 0f
    sim.stepFrame(1f)
    assertTrue("Player must stay supported on Sky Platform deck after climb settles", sim.isOnSkyPlatform)

    // Descend back to ground
    assertTrue(sim.interactNearestWorldObject())
    assertFalse(sim.isOnSkyPlatform)

    // 2. Side Grav Pad (West Grav Lift at 4.5, 12.0) also launches onto West Sky Platform
    sim.playerX = 4.5f
    sim.playerY = 12.0f
    sim.stepFrame(1f)
    assertEquals("GRAV-LAUNCH TO SKY ↑", sim.hudNearbyPrompt)
    assertTrue("West Grav Lift must launch to Sky Platform", sim.interactNearestWorldObject())
    assertTrue("Player should land on West Sky Platform", sim.isOnSkyPlatform)
    sim.interactNearestWorldObject()
    assertFalse(sim.isOnSkyPlatform)

    // 3. Building rooftop ladder climb from widened reach (0.48f) guides player onto roof & stays supported
    val bld = sim.buildings.first()
    sim.playerX = bld.x + bld.width * 0.84f
    sim.playerY = bld.y + bld.height + 0.48f
    assertTrue("Climbing building ladder from widened distance must succeed", sim.interactNearestWorldObject())
    assertTrue("Player must be on rooftop", sim.isOnRooftop)
    sim.climbAnimTicks = 0f
    sim.stepFrame(1f)
    assertTrue("Player must remain supported on rooftop after climb finishes", sim.isOnRooftop)
    sim.interactNearestWorldObject()
    assertFalse(sim.isOnRooftop)

    // 4. Underground isolation: surface water/camps/hazards must NEVER bleed into Underground state
    sim.playerX = 12.0f
    sim.playerY = 12.0f
    sim.isUnderground = true
    sim.stepFrame(1f)
    assertFalse("Underground player must not trigger surface Rest Camp", sim.hudInRestCamp)
    assertFalse("Underground player must not trigger surface Water", sim.hudInWater)
    assertTrue("Underground player must not trigger surface hazards", sim.hudActiveHazardLabel == null)
    assertEquals("ACCESS MAINFRAME", sim.hudNearbyPrompt)

    val wz = sim.waterZones.first()
    sim.playerX = wz.x
    sim.playerY = wz.y
    sim.stepFrame(1f)
    assertFalse("Underground player above/below canal must not report hudInWater", sim.hudInWater)

    // 5. Fast travel to Sky Platform destination activates Sky Realm state
    val skyDest = sim.placeDestinations().first { it.kind == "SKY" }
    assertTrue(sim.travelToPlace(skyDest.id))
    assertTrue("Fast traveling to SKY destination must activate isOnSkyPlatform", sim.isOnSkyPlatform)
    assertFalse("Fast traveling to SKY destination must keep isUnderground false", sim.isUnderground)
  }

  @Test
  fun testFreeFlightAltitudeControlMultiSurfaceLandingsAnd3DElevation() {
    val prevPersp = com.example.ui.screens.activeCameraPerspective
    val prevYaw = com.example.ui.screens.activeCameraYawRad
    val prevBaseZ = com.example.ui.screens.activeCameraBaseZ
    val prevEyeLift = com.example.ui.screens.activeFirstPersonEyeLiftZ
    try {
      val prog = OperatorProgressionState()
      val world = com.example.data.model.UniverseCatalog.worldById("sector_zero")
      val loadout = com.example.ui.screens.ArenaLoadoutStats.fromArmory(
        emptyList(),
        androidx.compose.ui.graphics.Color.Cyan,
        prog,
        5000L,
      )
      val sim = com.example.ui.screens.ArenaSimState(
        world = world,
        modeId = "hero_patrol",
        loadout = loadout,
        hasConsumableEquipped = false,
      )

      // 1. Engage Free Flight from ground & ascend smoothly past rooftop height (0.38f) to Sky Platform height (>= 0.95f)
      sim.playerX = 12.0f
      sim.playerY = 12.0f
      assertTrue("toggleFly must engage Free Flight", sim.toggleFly())
      assertTrue(sim.isFlying)
      assertTrue(sim.hudFlying)
      assertFalse(sim.isGrounded)
      assertTrue("Takeoff altitude should be airborne (> 0.25f)", sim.playerZ > 0.25f)

      sim.setFlightVerticalAxis(1f)
      repeat(45) { sim.stepFrame(1f) }
      sim.setFlightVerticalAxis(0f)
      assertTrue("Ascending flight must reach Sky Platform altitude >= 0.95f, got ${sim.playerZ}", sim.playerZ >= 0.95f)
      assertTrue("hudPlayerAltitude must stay synced with playerZ", kotlin.math.abs(sim.hudPlayerAltitude - sim.playerZ) < 0.05f)

      // 2. Descend over Central Sky Aerodrome (12, 12) lands cleanly on Sky Platform
      sim.setFlightVerticalAxis(-1f)
      var safety = 0
      while (sim.isFlying && safety < 80) {
        sim.stepFrame(1f)
        safety++
      }
      sim.setFlightVerticalAxis(0f)
      assertFalse("Descending onto Sky Platform must auto-land cleanly", sim.isFlying)
      assertTrue("Landing near z=0.95f over sky_central must attach to Sky Platform", sim.isOnSkyPlatform)
      assertEquals(0.95f, sim.playerZ, 0.02f)

      // 3. Engaging flight from Sky Platform preserves high altitude (>= 0.95f) and does NOT drop to 0f when flying off platform edge
      assertTrue(sim.toggleFly())
      assertFalse("Flight takeoff detaches Sky Platform support cleanly", sim.isOnSkyPlatform)
      assertTrue("Takeoff from Sky Platform must remain above 0.95f", sim.playerZ >= 0.95f)
      sim.playerX = 12.0f
      sim.playerY = 0.8f // outside any sky platform or building
      sim.stepFrame(1f)
      assertTrue("Flying off sky platform edge must keep flying at altitude >= 0.90f", sim.isFlying && sim.playerZ >= 0.90f)

      // 4. Descending onto a building rooftop lands on rooftop (0.38f)
      val bld = sim.buildings.first()
      sim.playerX = bld.x + bld.width * 0.5f
      sim.playerY = bld.y + bld.height * 0.5f
      sim.flyTargetZ = 0.50f
      sim.jumpOffsetZ = 0.50f
      assertTrue(sim.descendFlight(0.20f))
      assertFalse("Descending to roof level must finish flight", sim.isFlying)
      assertTrue("Landing above building must place player on rooftop", sim.isOnRooftop)
      assertEquals(0.38f, sim.playerZ, 0.02f)

      // 5. Underground flight respects ceiling cap (< -0.05f) and keeps player underground
      sim.landFromFlight()
      sim.isUnderground = true
      sim.isOnRooftop = false
      sim.isOnSkyPlatform = false
      assertTrue(sim.toggleFly())
      sim.setFlightVerticalAxis(1f)
      repeat(50) { sim.stepFrame(1f) }
      sim.setFlightVerticalAxis(0f)
      assertTrue("Underground flight ceiling must remain below -0.05f, got ${sim.playerZ}", sim.playerZ <= -0.05f)

      // 6. 3D Visual Separation: with activeCameraBaseZ=0f, rising playerZ draws higher on screen (smaller y) than ground shadow
      sim.isUnderground = false
      com.example.ui.screens.activeCameraPerspective = com.example.data.local.CameraPerspective.THIRD_PERSON
      com.example.ui.screens.activeCameraYawRad = (-kotlin.math.PI * 0.5).toFloat()
      com.example.ui.screens.activeCameraBaseZ = 0f
      com.example.ui.screens.activeFirstPersonEyeLiftZ = 0f
      sim.playerX = 12.0f
      sim.playerY = 12.0f
      sim.camX = sim.playerX - 0.5f
      sim.camY = sim.playerY - 0.5f
      val shadowPt = com.example.ui.screens.world3dToScreen(sim.playerX, sim.playerY, 0.0f, sim.cameraOriginX(), sim.cameraOriginY(), 1080f, 1920f)
      val flyPt = com.example.ui.screens.world3dToScreen(sim.playerX, sim.playerY, 1.0f, sim.cameraOriginX(), sim.cameraOriginY(), 1080f, 1920f)
      assertTrue("Flying player screen Y (${flyPt.y}) must be visually higher (< Y) than ground shadow (${shadowPt.y})", flyPt.y < shadowPt.y - 20f)

      // 7. Aerial Rig Clips ("fly", "glide", "jump") evaluate finite skeletons
      val origin = androidx.compose.ui.geometry.Offset(400f, 500f)
      val pose = com.example.data.model.UniverseCatalog.defaultPoseMap()
      for (clip in listOf("fly", "glide", "jump")) {
        val skel = RigEvaluator.evaluate(origin, 120f, pose, clip, frame = 12f, ikEnabled = true)
        assertTrue("$clip clip head must be finite", skel.head.x.isFinite() && skel.head.y.isFinite())
      }
    } finally {
      com.example.ui.screens.activeCameraPerspective = prevPersp
      com.example.ui.screens.activeCameraYawRad = prevYaw
      com.example.ui.screens.activeCameraBaseZ = prevBaseZ
      com.example.ui.screens.activeFirstPersonEyeLiftZ = prevEyeLift
    }
  }
}


