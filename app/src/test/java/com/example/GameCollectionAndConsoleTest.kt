package com.example

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.AppSettings
import com.example.data.local.ProgressionStore
import com.example.data.model.GameCollectionConsoleCatalog
import com.example.data.model.GameCollectionFileImporter
import com.example.data.model.GameCollectionRewardsCatalog
import com.example.data.model.GameFileSource
import com.example.data.model.GiftCardAvailabilityStatus
import com.example.data.model.GiftCardPlace
import com.example.data.model.HealingCatCatalog
import com.example.data.model.OperatorProgressionState
import com.example.data.model.RedeemAmountTier
import com.example.data.model.StuffedAnimalCatalog
import com.example.data.model.UniverseCatalog
import com.example.ui.screens.ArenaLoadoutStats
import com.example.ui.screens.ArenaSimState
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GameCollectionAndConsoleTest {

  @Test
  fun allWorldsMapToCollectionProfilesAndRebuiltConsoleEnvironments() {
    assertTrue(GameCollectionConsoleCatalog.collectionConsoles.size >= 14)
    GameCollectionConsoleCatalog.collectionConsoles.forEach { console ->
      assertTrue("Console envId missing on ${console.id}", console.environment.envId.isNotBlank())
      assertTrue("Console environmentTitle missing on ${console.id}", console.environment.environmentTitle.isNotBlank())
      assertTrue("Console overlayStyleTag missing on ${console.id}", console.environment.overlayStyleTag.isNotBlank())
    }

    UniverseCatalog.worlds.forEach { world ->
      val gameProfile = GameCollectionConsoleCatalog.forWorld(world.id)
      assertEquals("World ${world.id} must resolve to dedicated CollectionGameProfile", world.id, gameProfile.gameId)
      val console = GameCollectionConsoleCatalog.consoleById(gameProfile.defaultConsoleId)
      assertEquals(gameProfile.defaultConsoleId, console.id)
      val consoles = GameCollectionConsoleCatalog.consolesForWorld(world.id)
      assertTrue("Supported consoles for ${world.id} must not be empty", consoles.isNotEmpty())
    }
  }

  @Test
  fun fileImporterDetectsGameFormatsAndAppliesManifestOverrides() {
    // 1. Auto-detect PS3 inFAMOUS .pkg
    val psnMagic = byteArrayOf(0x7F, 'P'.code.toByte(), 'K'.code.toByte(), 'G'.code.toByte(), 0x01, 0x02)
    val pkgRes = GameCollectionFileImporter.inspectAndImport(
      fileName = "inFAMOUS_2_EmpireCity.pkg",
      headerBytes = psnMagic,
      totalSizeBytes = 7_500_000_000L,
    )
    assertTrue(pkgRes.isSuccess)
    val pkg = pkgRes.getOrThrow()
    assertEquals("empire_city_infamous", pkg.gameId)
    assertEquals("ps3_cell_rsx", pkg.consoleId)
    assertEquals("PSN_PKG_CONTAINER", pkg.detectedSignature)

    // 2. Auto-detect Switch .nsp PFS0
    val nspMagic = byteArrayOf('P'.code.toByte(), 'F'.code.toByte(), 'S'.code.toByte(), '0'.code.toByte(), 0x00)
    val nspRes = GameCollectionFileImporter.inspectAndImport(
      fileName = "Lego_Brick_Verse_Collection.nsp",
      headerBytes = nspMagic,
      totalSizeBytes = 5_100_000_000L,
    ).getOrThrow()
    assertEquals("brick_verse_nexus", nspRes.gameId)
    assertEquals("switch_handheld", nspRes.consoleId)
    assertEquals("SWITCH_NSP_PFS0", nspRes.detectedSignature)

    // 3. Auto-detect Xbox 360 .xex XEX2
    val xexMagic = byteArrayOf('X'.code.toByte(), 'E'.code.toByte(), 'X'.code.toByte(), '2'.code.toByte())
    val xexRes = GameCollectionFileImporter.inspectAndImport(
      fileName = "Superman_Returns_Metropolis.xex",
      headerBytes = xexMagic,
      totalSizeBytes = 6_400_000_000L,
    ).getOrThrow()
    assertEquals("mr_crossover_nexus", xexRes.gameId)
    assertEquals("xbox_360_xenon", xexRes.consoleId)
    assertEquals("XBOX360_XEX2_DISC", xexRes.detectedSignature)

    // 4. Auto-detect BO3 .ff FastFile & .vdf Workshop
    val ffMagic = byteArrayOf('I'.code.toByte(), 'W'.code.toByte(), 'f'.code.toByte(), 'f'.code.toByte())
    val ffRes = GameCollectionFileImporter.inspectAndImport(
      fileName = "bo3_shadows_der_eisendrache.ff",
      headerBytes = ffMagic,
      totalSizeBytes = 900_000_000L,
    ).getOrThrow()
    assertEquals("sector_zero", ffRes.gameId)
    assertEquals("steam_deck", ffRes.consoleId)

    val vdfRes = GameCollectionFileImporter.inspectAndImport(
      fileName = "h1z1_kotk_workshop.vdf",
      headerBytes = "workshop_cfg".toByteArray(),
      totalSizeBytes = 2048L,
    ).getOrThrow()
    assertEquals("h1z1_outbreak", vdfRes.gameId)
    assertEquals("steam_deck", vdfRes.consoleId)

    // 5. .gcol JSON manifest override parsing
    val gcolJson = JSONObject().apply {
      put("gameId", "dead_space_ishimura")
      put("consoleId", "xbox_360_xenon")
      put("title", "Dead Space Custom Collection Disc")
      put("damageMult", 1.35)
      put("moveMult", 1.18)
      put("gravityScale", 0.85)
      put("fireRateMult", 1.25)
      put("essenceMult", 1.5)
      put("startingWave", 4)
    }.toString().toByteArray(Charsets.UTF_8)

    val gcolRes = GameCollectionFileImporter.inspectAndImport(
      fileName = "ishimura_custom.gcol",
      headerBytes = gcolJson,
      totalSizeBytes = gcolJson.size.toLong(),
    ).getOrThrow()
    assertEquals("dead_space_ishimura", gcolRes.gameId)
    assertEquals("xbox_360_xenon", gcolRes.consoleId)
    assertEquals(1.35f, gcolRes.overrideDamageMult, 0.01f)
    assertEquals(4, gcolRes.overrideStartingWave)
  }

  @Test
  fun resolveLaunchConfigSwitchesCleanlyBetweenUserFileAndBuiltInCollectionFallback() {
    val world = UniverseCatalog.worldById("empire_city_infamous")
    val emptyProgression = OperatorProgressionState()

    // Fallback path when no user file exists
    val fallbackLaunch = GameCollectionConsoleCatalog.resolveLaunchConfig(
      worldId = world.id,
      requestedConsoleId = null,
      progression = emptyProgression,
    )
    assertEquals(GameFileSource.COLLECTION_FALLBACK_FILE, fallbackLaunch.fileSource)
    assertFalse(fallbackLaunch.isUsingUserFile)
    assertEquals("COLLECTION FILE", fallbackLaunch.hudSourceTag)
    assertEquals("ps3_cell_rsx", fallbackLaunch.consoleProfile.id)
    assertEquals("ps3_xmb_wave_env", fallbackLaunch.consoleProfile.environment.envId)

    // Exported .gcol payload is valid JSON for the game & console
    val payload = GameCollectionConsoleCatalog.generateCollectionGameFilePayload(world.id, "ps3_cell_rsx")
    val parsed = JSONObject(payload)
    assertEquals(world.id, parsed.getString("gameId"))
    assertEquals("ps3_cell_rsx", parsed.getString("consoleId"))

    // Mounted User File path
    val isoBytes = ByteArray(0x8010).also { arr ->
      "CD001".toByteArray(Charsets.US_ASCII).copyInto(arr, 0x8001)
    }
    val imported = GameCollectionFileImporter.inspectAndImport(
      fileName = "inFAMOUS_Collection_PS3.iso",
      headerBytes = isoBytes,
      totalSizeBytes = 8_200_000_000L,
    ).getOrThrow()

    val withUserFile = emptyProgression.copy(
      importedGameFiles = mapOf(world.id to imported),
      collectionConsoleMap = mapOf(world.id to "ps3_cell_rsx"),
    )
    val userLaunch = GameCollectionConsoleCatalog.resolveLaunchConfig(
      worldId = world.id,
      requestedConsoleId = "ps3_cell_rsx",
      progression = withUserFile,
    )
    assertEquals(GameFileSource.USER_IMPORTED_FILE, userLaunch.fileSource)
    assertTrue(userLaunch.isUsingUserFile)
    assertEquals("USER FILE", userLaunch.hudSourceTag)
    assertEquals("ISO9660_OPTICAL_DISC", userLaunch.detectedSignature)
    assertTrue(userLaunch.effectiveDamageMult > fallbackLaunch.effectiveDamageMult)
  }

  @Test
  fun arenaSimAppliesCollectionMechanicsAndFallbackInSimulation() {
    val world = UniverseCatalog.worldById("empire_city_infamous")
    val settings = AppSettings()
    val gcolManifest = JSONObject().apply {
      put("gameId", world.id)
      put("consoleId", "ps3_cell_rsx")
      put("startingWave", 3)
      put("damageMult", 1.25)
    }.toString().toByteArray(Charsets.UTF_8)

    val imported = GameCollectionFileImporter.inspectAndImport(
      fileName = "empire_city_ps3.gcol",
      headerBytes = gcolManifest,
      totalSizeBytes = gcolManifest.size.toLong(),
    ).getOrThrow()

    val progressionWithUserFile = OperatorProgressionState(
      importedGameFiles = mapOf(world.id to imported),
      collectionConsoleMap = mapOf(world.id to "ps3_cell_rsx"),
    )
    val loadout = ArenaLoadoutStats.fromArmory(
      armory = emptyList(),
      fallbackAccent = Color(world.accentHex),
      progression = progressionWithUserFile,
      blueEssence = 1000L,
      activeModeId = world.defaultModeId,
    )
    val simUser = ArenaSimState(
      world = world,
      modeId = world.defaultModeId,
      loadout = loadout,
      hasConsumableEquipped = false,
      initialSettings = settings,
      progression = progressionWithUserFile,
      consolePresetId = "ps3_cell_rsx",
    )
    assertTrue(simUser.hudCollectionIsUserFile)
    assertEquals("PS3-CELL", simUser.hudCollectionConsoleLabel)
    assertEquals(3L, simUser.hudWave)
    // Run ~4 seconds of simulation ticks to trigger stepCollectionMechanicTick cleanly
    repeat(240) { simUser.stepFrame(1f / 60f) }
    assertFalse(simUser.hudRunEnded)

    // Now test fallback without user file
    val simFallback = ArenaSimState(
      world = world,
      modeId = world.defaultModeId,
      loadout = loadout,
      hasConsumableEquipped = false,
      initialSettings = settings,
      progression = OperatorProgressionState(),
      consolePresetId = "ps3_cell_rsx",
    )
    assertFalse(simFallback.hudCollectionIsUserFile)
    assertEquals(1L, simFallback.hudWave)
    repeat(240) { simFallback.stepFrame(1f / 60f) }
    assertFalse(simFallback.hudRunEnded)
  }

  @Test
  fun progressionStorePersistsImportedGameFilesAndConsoleMapRoundTrip() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = ProgressionStore(context, "test_collections_${System.nanoTime()}")

    val sampleFile = GameCollectionFileImporter.inspectAndImport(
      fileName = "Batman_Arkham_Origins_PS3.iso",
      headerBytes = "ARKHAM_ISO_HDR".toByteArray(),
      totalSizeBytes = 7_100_000_000L,
      targetGameId = "gotham_arkham",
      preferredConsoleId = "ps3_cell_rsx",
    ).getOrThrow()

    store.importCollectionGameFile(sampleFile)
    store.selectConsoleForGame("gotham_arkham", "ps3_cell_rsx")

    val exportedObj = store.exportJsonObject()
    val jsonStr = exportedObj.toString()
    assertTrue(jsonStr.contains("importedGameFiles"))
    assertTrue(jsonStr.contains("collectionConsoleMap"))
    assertTrue(jsonStr.contains("Batman_Arkham_Origins_PS3.iso"))

    val storeReloaded = ProgressionStore(context, "test_collections_reload_${System.nanoTime()}")
    storeReloaded.importJsonObject(JSONObject(jsonStr), mergePreferHigher = false)

    val mounted = storeReloaded.current.importedGameFile("gotham_arkham")
    assertNotNull(mounted)
    assertEquals("Batman_Arkham_Origins_PS3.iso", mounted?.fileName)
    assertEquals("ps3_cell_rsx", storeReloaded.current.collectionConsoleMap["gotham_arkham"])

    // Clearing user file cleanly restores fallback state
    storeReloaded.clearImportedCollectionGameFile("gotham_arkham")
    assertEquals(null, storeReloaded.current.importedGameFile("gotham_arkham"))
  }

  @Test
  fun tomTwinFriendAndOrangeCatZeenaAreDistinctCatsWithLegacyMigration() {
    val tom = HealingCatCatalog.byId("cat_tom_tabby")
    val twin = HealingCatCatalog.byId("cat_tom_twin")
    val zeena = HealingCatCatalog.byId("cat_zeena_orange")
    assertNotNull(tom)
    assertNotNull(twin)
    assertNotNull(zeena)

    // Twin shares Tom's coat hexes & tabby stripes as nearly identical twin friend
    assertEquals(tom!!.primaryHex, twin!!.primaryHex)
    assertEquals(tom.secondaryHex, twin.secondaryHex)
    assertTrue(twin.hasTabbyStripes)
    assertFalse(twin.id == tom.id)

    // Orange Cat Zeena is completely separate from Tom and Tom's Twin, with orange coat & no Tom photo
    assertFalse(zeena!!.id == twin.id)
    assertFalse(zeena.id == tom.id)
    assertEquals(0xFFFF8F00L, zeena.primaryHex)
    assertEquals(0xFFBF360CL, zeena.secondaryHex)
    assertEquals(null, zeena.photoAssetPath)
    assertEquals("cat_zeena_orange", HealingCatCatalog.byId("cat_zeena_tabby")?.id)

    val zeenaPlush = StuffedAnimalCatalog.byId("plush_zeena")
    val twinPlush = StuffedAnimalCatalog.byId("plush_tom_twin")
    assertNotNull(zeenaPlush)
    assertNotNull(twinPlush)
    assertEquals(0xFFFF8F00L, zeenaPlush!!.primaryHex)
    assertEquals(null, zeenaPlush.photoAssetPath)

    // Verify ProgressionStore migrates legacy cat_zeena_tabby -> cat_zeena_orange
    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = ProgressionStore(context, "test_cat_migration_${System.nanoTime()}")
    val legacyJson = JSONObject().apply {
      put("activeHealingCatIds", JSONArray(listOf("cat_tom_tabby", "cat_zeena_tabby")))
      put("catCompanionLevels", JSONObject().apply {
        put("cat_zeena_tabby", 7)
      })
    }
    store.importJsonObject(legacyJson, mergePreferHigher = false)
    assertTrue(store.current.activeHealingCatIds.contains("cat_zeena_orange"))
    assertFalse(store.current.activeHealingCatIds.contains("cat_zeena_tabby"))
    assertEquals(7, store.current.catCompanionLevel("cat_zeena_orange"))
  }

  @Test
  fun giftCardRewardsSupportMultiPlaceTiersAvailabilityAndPersistence() {
    assertTrue(GameCollectionRewardsCatalog.places.size >= 10)
    assertTrue(GameCollectionRewardsCatalog.places.containsAll(listOf(
      GiftCardPlace.STEAM,
      GiftCardPlace.PLAYSTATION,
      GiftCardPlace.XBOX,
      GiftCardPlace.AMAZON,
      GiftCardPlace.NINTENDO,
      GiftCardPlace.GOOGLE_PLAY,
    )))
    GameCollectionRewardsCatalog.rewards.forEach { reward ->
      assertTrue(reward.placeIds.size >= 4)
      val small = reward.offerForTier(RedeemAmountTier.SMALL)
      val normal = reward.offerForTier(RedeemAmountTier.NORMAL)
      val big = reward.offerForTier(RedeemAmountTier.BIG)
      assertTrue("Small ($small) must be smaller than Normal ($normal)", small.amountUsd < normal.amountUsd)
      assertTrue("Normal ($normal) must be smaller than Big ($big)", normal.amountUsd < big.amountUsd)
      assertTrue("Small (${small.amountUsd}) must be under $100", small.amountUsd in 10..99)
      assertTrue("Normal (${normal.amountUsd}) must be under $300", normal.amountUsd in 100..250)
      assertTrue("Big (${big.amountUsd}) must be a little over $300", big.amountUsd in 301..360)
    }

    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = ProgressionStore(context, "test_gift_cards_${System.nanoTime()}")

    // Initially with 0 progress, Steam task reward is NOT AVAILABLE and GameStop/Retail drop is NOT AVAILABLE (out of stock)
    val initialState = store.current
    val steamInitial = GameCollectionRewardsCatalog.evaluateReward(
      GameCollectionRewardsCatalog.byId("gc_steam")!!,
      initialState,
    )
    assertEquals(GiftCardAvailabilityStatus.NOT_AVAILABLE_TASK, steamInitial.status)

    val outOfStock = GameCollectionRewardsCatalog.evaluateReward(
      GameCollectionRewardsCatalog.byId("gc_gamestop_retail_drop")!!,
      initialState.copy(totalMatchesPlayed = 99L),
    )
    assertEquals(GiftCardAvailabilityStatus.NOT_AVAILABLE_STOCK, outOfStock.status)

    // Cannot claim incomplete or out-of-stock rewards
    assertTrue(
      store.claimCollectionGiftCardReward(
        "gc_steam",
        GiftCardPlace.STEAM.id,
        RedeemAmountTier.BIG.id,
      ).isFailure
    )
    assertTrue(
      store.claimCollectionGiftCardReward(
        "gc_gamestop_retail_drop",
        GiftCardPlace.GAMESTOP.id,
        RedeemAmountTier.SMALL.id,
      ).isFailure
    )

    // Load a stocked real code for Amazon Normal ($100) and verify claiming gc_steam swapped to Amazon dispenses it
    assertTrue(
      store.saveStockedGiftCardCode(
        placeId = GiftCardPlace.AMAZON.id,
        redeemSizeId = RedeemAmountTier.NORMAL.id,
        rawCode = "AMZN-9988-REAL-7766",
      ).isSuccess
    )

    // Complete Steam Vanguard Challenge (60 eliminations) via import state and claim Normal ($100) usable on Amazon
    store.importJsonObject(
      store.exportJsonObject().apply { put("totalElimsLifetime", 85L) },
      mergePreferHigher = false,
    )
    val steamReady = GameCollectionRewardsCatalog.evaluateReward(
      GameCollectionRewardsCatalog.byId("gc_steam")!!,
      store.current,
    )
    assertEquals(GiftCardAvailabilityStatus.AVAILABLE, steamReady.status)

    val claimRes = store.claimCollectionGiftCardReward(
      rewardId = "gc_steam",
      placeId = GiftCardPlace.AMAZON.id,
      redeemSizeId = RedeemAmountTier.NORMAL.id,
    )
    assertTrue(claimRes.isSuccess)
    val claimed = claimRes.getOrThrow()
    assertEquals(100, claimed.amountUsd)
    assertEquals(GiftCardPlace.AMAZON.id, claimed.placeId)
    assertEquals(RedeemAmountTier.NORMAL.id, claimed.redeemSizeId)
    assertEquals("AMZN-9988-REAL-7766", claimed.claimCode)
    assertTrue(claimed.isUserLoadedCode)

    // Complete PlayStation challenge (3 boss kills) and verify Small ($25) and Big ($325) amounts
    store.importJsonObject(
      store.exportJsonObject().apply { put("totalBossesLifetime", 5L) },
      mergePreferHigher = false,
    )
    val psSmall = store.claimCollectionGiftCardReward(
      rewardId = "gc_playstation",
      placeId = GiftCardPlace.PLAYSTATION.id,
      redeemSizeId = RedeemAmountTier.SMALL.id,
    ).getOrThrow()
    assertEquals(25, psSmall.amountUsd)

    // Duplicate claim fails & evaluated status becomes CLAIMED
    assertTrue(
      store.claimCollectionGiftCardReward(
        "gc_steam",
        GiftCardPlace.PLAYSTATION.id,
        RedeemAmountTier.BIG.id,
      ).isFailure
    )
    val steamClaimed = GameCollectionRewardsCatalog.evaluateReward(
      GameCollectionRewardsCatalog.byId("gc_steam")!!,
      store.current,
    )
    assertEquals(GiftCardAvailabilityStatus.CLAIMED, steamClaimed.status)

    // Export & reload JSON round-trip preserves both Normal ($100) and Small ($25) claimed gift cards accurately
    val exported = store.exportJsonObject()
    val reloaded = ProgressionStore(context, "test_gift_cards_reload_${System.nanoTime()}")
    reloaded.importJsonObject(exported, mergePreferHigher = false)
    val persistedClaim = reloaded.current.claimedGiftCardRewards["gc_steam"]
    assertNotNull(persistedClaim)
    assertEquals("AMZN-9988-REAL-7766", persistedClaim?.claimCode)
    assertTrue(persistedClaim?.isUserLoadedCode == true)
    assertEquals(100, persistedClaim?.amountUsd)

    val persistedSmallClaim = reloaded.current.claimedGiftCardRewards["gc_playstation"]
    assertNotNull(persistedSmallClaim)
    assertEquals(25, persistedSmallClaim?.amountUsd)
  }
}
