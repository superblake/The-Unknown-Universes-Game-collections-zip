package com.example.data.model

import androidx.compose.runtime.Immutable
import kotlin.math.abs

enum class RedeemAmountTier(
  val id: String,
  val label: String,
  val shortTag: String,
  val minAmountUsd: Int,
) {
  SMALL("small", "Small ($25–$75 • 25–75 Intell)", "SMALL", 25),
  NORMAL("normal", "Normal ($100–$200 • 100–200 Intell)", "NORMAL", 100),
  BIG("big", "Big ($310–$350 • 310–350 Intell)", "BIG", 310),
  ;

  companion object {
    fun fromId(id: String?): RedeemAmountTier =
      entries.firstOrNull { it.id == id } ?: NORMAL
  }
}

enum class GiftCardPlace(
  val id: String,
  val displayName: String,
  val shortTag: String,
  val categoryLabel: String,
  val usableOnLabel: String,
  val redeemInstructions: String,
  val artworkAssetPath: String,
  val artworkTitle: String,
  val codeFormatHint: String,
  val codePrefix: String,
  val accentHex: Long,
) {
  ORIGINS_HYDRA(
    id = "origins_hydra",
    displayName = "Origins Map & Hydra",
    shortTag = "ORIGINS",
    categoryLabel = "Hand-Drawn Notebook Blueprint",
    usableOnLabel = "Unknown Universes Intell Vault • Origins & Prototype Loadouts",
    redeemInstructions = "Claim coupon to add Intell directly to your Unknown Universes Intell Vault.",
    artworkAssetPath = "vault_art/20250924_211302_8827b06e.jpg",
    artworkTitle = "The Origins Map & Water Hydra",
    codeFormatHint = "UU-INT-ORG-XXXX-XXXX",
    codePrefix = "ORG",
    accentHex = 0xFF38BDF8L,
  ),
  ARKHAM_HARBOR(
    id = "arkham_harbor",
    displayName = "Arkham Harbor Edition",
    shortTag = "ARKHAM",
    categoryLabel = "PENUP Harbor Glide Art",
    usableOnLabel = "Unknown Universes Intell Vault • Gotham & Arkham Sector",
    redeemInstructions = "Claim coupon to unlock Intell rewards and Gotham Arsenal boosts.",
    artworkAssetPath = "vault_art/penup_20260306_155445_76d15631.jpg",
    artworkTitle = "Batman Arkham — Harbor Glide IV (Final)",
    codeFormatHint = "UU-INT-ARK-XXXX-XXXX",
    codePrefix = "ARK",
    accentHex = 0xFF3B82F6L,
  ),
  ZOMBIES_STORIES(
    id = "zombies_stories",
    displayName = "Call of Duty Stories",
    shortTag = "ZOMBIES",
    categoryLabel = "PENUP Zombies Cover Art",
    usableOnLabel = "Unknown Universes Intell Vault • Sector Zero & Mystery Box",
    redeemInstructions = "Claim coupon to add Intell for Call of Duty Stories & Mystery Box upgrades.",
    artworkAssetPath = "vault_art/penup_20260307_145637_811c1e56.jpg",
    artworkTitle = "TUU Call of Duty Stories — Final Zombies Cover",
    codeFormatHint = "UU-INT-ZMB-XXXX-XXXX",
    codePrefix = "ZMB",
    accentHex = 0xFF22C55EL,
  ),
  CONTINUATION_WHEEL(
    id = "continuation_wheel",
    displayName = "Master Radial Wheel",
    shortTag = "WHEEL",
    categoryLabel = "Krita Master Multiverse Cover",
    usableOnLabel = "Unknown Universes Intell Vault • All 8 Continuation Sectors",
    redeemInstructions = "Claim coupon to redeem Intell across every Unknown Universes sector.",
    artworkAssetPath = "vault_art/Screenshot_20251019_002034_a45c916b.jpg",
    artworkTitle = "The Unknown Universes — Master Radial Cover",
    codeFormatHint = "UU-INT-WHL-XXXX-XXXX",
    codePrefix = "WHL",
    accentHex = 0xFFFF9900L,
  ),
  TUU_DC_HEROES(
    id = "tuu_dc_heroes",
    displayName = "TUU DC Squad Poster",
    shortTag = "TUU DC",
    categoryLabel = "PENUP Team Cover Art",
    usableOnLabel = "Unknown Universes Intell Vault • Crossover Nexus Heroes",
    redeemInstructions = "Claim coupon to collect Intell for hero rigs and Crossover upgrades.",
    artworkAssetPath = "vault_art/penup_20260305_171343_c47477e3.jpg",
    artworkTitle = "TUU DC — Finished Team Poster",
    codeFormatHint = "UU-INT-TDC-XXXX-XXXX",
    codePrefix = "TDC",
    accentHex = 0xFFEF4444L,
  ),
  MR_CROSSOVER_BLACKGATE(
    id = "mr_crossover_blackgate",
    displayName = "Mr. Crossover 4-Panel",
    shortTag = "CROSSOVER",
    categoryLabel = "PENUP Comic Splash Page",
    usableOnLabel = "Unknown Universes Intell Vault • Blackgate, Joker & Electro",
    redeemInstructions = "Claim coupon to earn Intell inside Mr. Crossover challenges.",
    artworkAssetPath = "vault_art/penup_20260312_235229_5e03870a.jpg",
    artworkTitle = "4-Panel Crossover — Blackgate, Joker & Electro Final",
    codeFormatHint = "UU-INT-MRC-XXXX-XXXX",
    codePrefix = "MRC",
    accentHex = 0xFF00E676L,
  ),
  DUP_MECH_SPLASH(
    id = "dup_mech_splash",
    displayName = "DUP vs Prototype & Mech",
    shortTag = "DUP MECH",
    categoryLabel = "PENUP Multi-Franchise Comic",
    usableOnLabel = "Unknown Universes Intell Vault • Empire City & Conduit Mods",
    redeemInstructions = "Claim coupon to add Intell for Conduit and Mech progression.",
    artworkAssetPath = "vault_art/penup_20260316_180633_3093f214.jpg",
    artworkTitle = "DUP vs Prototype, Necromorph & Mech",
    codeFormatHint = "UU-INT-DUP-XXXX-XXXX",
    codePrefix = "DUP",
    accentHex = 0xFFA855F7L,
  ),
  GENTEK_FACILITY(
    id = "gentek_facility",
    displayName = "Gentek Red-Zone Lab",
    shortTag = "GENTEK",
    categoryLabel = "PENUP Story Frame",
    usableOnLabel = "Unknown Universes Intell Vault • Blacklight & Red-Zone",
    redeemInstructions = "Claim coupon to add Intell to your Unknown Universes balance.",
    artworkAssetPath = "vault_art/Screenshot_20260331_233454_PENUP_791c3579.jpg",
    artworkTitle = "TUU Prototype — Gentek Facility",
    codeFormatHint = "UU-INT-GEN-XXXX-XXXX",
    codePrefix = "GEN",
    accentHex = 0xFFE2E8F0L,
  ),
  SPIKED_BIOWEAPON(
    id = "spiked_bioweapon",
    displayName = "Spiked Bioweapon Sketch",
    shortTag = "BIOWEAPON",
    categoryLabel = "Hand-Drawn Paper Layout",
    usableOnLabel = "Unknown Universes Intell Vault • Spiked Vanguard Armory",
    redeemInstructions = "Claim coupon to earn Intell for weapons and melee upgrades.",
    artworkAssetPath = "vault_art/20251112_223040_07ba833b.jpg",
    artworkTitle = "Origins Spiked Bioweapon Sketch",
    codeFormatHint = "UU-INT-BIO-XXXX-XXXX",
    codePrefix = "BIO",
    accentHex = 0xFFFFD54FL,
  ),
  SHIP_OF_HEROES(
    id = "ship_of_heroes",
    displayName = "Ship of Heroes Draft",
    shortTag = "SOH AEGIS",
    categoryLabel = "Pencil Radial Draft",
    usableOnLabel = "Unknown Universes Intell Vault • Aegis Starblade Sector",
    redeemInstructions = "Claim coupon to earn Intell for Aegis Starblade & Hero rigs.",
    artworkAssetPath = "vault_art/20251102_041156_3e2581e5.jpg",
    artworkTitle = "TUU SOH — Continuation Radial Cover Draft",
    codeFormatHint = "UU-INT-SOH-XXXX-XXXX",
    codePrefix = "SOH",
    accentHex = 0xFFFF5252L,
  ),
  MULTIVERSE_COVER(
    id = "multiverse_cover",
    displayName = "Multiverse Cover Spread",
    shortTag = "MULTIVERSE",
    categoryLabel = "Krita Composition I",
    usableOnLabel = "Unknown Universes Intell Vault • Chrono & Multiverse Tiers",
    redeemInstructions = "Claim coupon to unlock Intell for NG+ and Tier boosts.",
    artworkAssetPath = "vault_art/Screenshot_20251011_204621_1fbed338.jpg",
    artworkTitle = "Multiverse Cover Composition I",
    codeFormatHint = "UU-INT-MVC-XXXX-XXXX",
    codePrefix = "MVC",
    accentHex = 0xFF00B0FFL,
  ),
  CONTINUATION_NOTES(
    id = "continuation_notes",
    displayName = "Continuation Map Notes",
    shortTag = "NOTES",
    categoryLabel = "Notebook Design Sheet",
    usableOnLabel = "Unknown Universes Intell Vault • Cat & Dog Companion Care",
    redeemInstructions = "Claim coupon to earn Intell for Tom, Tom's Twin, Zeena & Dogs.",
    artworkAssetPath = "vault_art/20260605_220627_7f0e7bb6.jpg",
    artworkTitle = "Origins Notebook — Continuation Draft IV",
    codeFormatHint = "UU-INT-CNT-XXXX-XXXX",
    codePrefix = "CNT",
    accentHex = 0xFFFF4081L,
  ),
  ;

  companion object {
    fun fromId(id: String?): GiftCardPlace = when (id) {
      "steam", "steam_workshop" -> ORIGINS_HYDRA
      "playstation", "playstation_vault" -> ARKHAM_HARBOR
      "xbox", "xbox_locker" -> ZOMBIES_STORIES
      "amazon", "plush_merch_outlet", "universal_multiplace" -> CONTINUATION_WHEEL
      "nintendo", "nintendo_eshop" -> TUU_DC_HEROES
      "google_play", "android_arcade" -> MR_CROSSOVER_BLACKGATE
      "apple" -> MULTIVERSE_COVER
      "epic_games" -> DUP_MECH_SPLASH
      "best_buy" -> GENTEK_FACILITY
      "gamestop" -> SPIKED_BIOWEAPON
      "walmart" -> SHIP_OF_HEROES
      "target" -> CONTINUATION_NOTES
      else -> entries.firstOrNull { it.id == id } ?: ORIGINS_HYDRA
    }
  }
}

enum class GiftCardAvailabilityStatus(
  val id: String,
  val badgeLabel: String,
) {
  AVAILABLE("available", "AVAILABLE"),
  NOT_AVAILABLE_TASK("not_available_task", "NOT AVAILABLE"),
  NOT_AVAILABLE_STOCK("not_available_stock", "NOT AVAILABLE (OUT OF STOCK)"),
  CLAIMED("claimed", "CLAIMED"),
}

enum class RewardChallengeMetric(
  val id: String,
  val unitLabel: String,
) {
  TOTAL_ELIMS("total_elims", "Eliminations"),
  BOSS_KILLS("boss_kills", "Boss Defeats"),
  MATCHES_PLAYED("matches_played", "Collection Matches"),
  COLLECTION_WAVES_CLEARED("collection_waves", "Waves Cleared"),
  NG_PLUS_COMPLETIONS("ng_plus_clears", "NG+ Completions"),
  CRATES_AND_WONDERS("crates_and_wonders", "Crates & Wonder Pickups"),
  COMPANION_POWER("companion_power", "Cat & Dog Companion Levels"),
  IMPORTED_OR_MASTERY("imported_or_mastery", "Collection File/Mastery Pts"),
}

@Immutable
data class RedeemTierOffer(
  val tier: RedeemAmountTier,
  val amountUsd: Int,
) {
  val intellAmount: Int get() = amountUsd
  val priceAmount: Int get() = amountUsd
  val priceTag: String get() = "$$amountUsd"
  val tuuCashValue: Long get() = amountUsd * 200L

  init {
    require(amountUsd > 0) { "Intell coupon amount must be positive (was $amountUsd)" }
  }
}

@Immutable
data class GameCollectionRewardTaskSpec(
  val id: String,
  val title: String,
  val challengeDescription: String,
  val collectionTag: String,
  val placeIds: List<String>,
  val defaultPlaceId: String,
  val offers: List<RedeemTierOffer>,
  val recommendedTier: RedeemAmountTier,
  val metric: RewardChallengeMetric,
  val targetValue: Long,
  val vaultStockRemaining: Int = 5,
  val unavailableReasonOverride: String? = null,
  val accentHex: Long = 0xFF00E5FFL,
) {
  fun offerForTier(tier: RedeemAmountTier): RedeemTierOffer =
    offers.firstOrNull { it.tier == tier } ?: offers.first()

  fun supportsPlace(placeId: String): Boolean = placeId in placeIds
}

@Immutable
data class ClaimedGiftCardRecord(
  val rewardId: String,
  val placeId: String,
  val redeemSizeId: String,
  val amountUsd: Int,
  val claimCode: String,
  val claimedAtMillis: Long,
  val isUserLoadedCode: Boolean = false,
) {
  val intellAmount: Int get() = amountUsd
  val priceAmount: Int get() = amountUsd
  val priceTag: String get() = "$$amountUsd"
}

@Immutable
data class EvaluatedGiftCardReward(
  val spec: GameCollectionRewardTaskSpec,
  val status: GiftCardAvailabilityStatus,
  val currentProgress: Long,
  val targetValue: Long,
  val statusHeadline: String,
  val statusDetail: String,
  val claimedRecord: ClaimedGiftCardRecord? = null,
) {
  val progressFraction: Float
    get() = if (targetValue <= 0L) 1f else (currentProgress.toFloat() / targetValue.toFloat()).coerceIn(0f, 1f)
}

object GameCollectionRewardsCatalog {

  val places: List<GiftCardPlace> = GiftCardPlace.entries

  fun stockKey(placeId: String, redeemSizeId: String): String = "${placeId}_${redeemSizeId}"

  val rewards: List<GameCollectionRewardTaskSpec> = listOf(
    GameCollectionRewardTaskSpec(
      id = "gc_steam",
      title = "Unknown Universes Intell Coupon: Origins & Hydra",
      challengeDescription = "Complete the Origins Vanguard Challenge: reach 60 eliminations across Game Collections worlds.",
      collectionTag = "In-Game Intell Reward • Backed by Origins Map Drawing",
      placeIds = listOf(
        GiftCardPlace.ORIGINS_HYDRA.id,
        GiftCardPlace.CONTINUATION_WHEEL.id,
        GiftCardPlace.ARKHAM_HARBOR.id,
        GiftCardPlace.ZOMBIES_STORIES.id,
        GiftCardPlace.DUP_MECH_SPLASH.id,
      ),
      defaultPlaceId = GiftCardPlace.ORIGINS_HYDRA.id,
      offers = listOf(
        RedeemTierOffer(RedeemAmountTier.SMALL, 25),
        RedeemTierOffer(RedeemAmountTier.NORMAL, 100),
        RedeemTierOffer(RedeemAmountTier.BIG, 315),
      ),
      recommendedTier = RedeemAmountTier.NORMAL,
      metric = RewardChallengeMetric.TOTAL_ELIMS,
      targetValue = 60L,
      vaultStockRemaining = 8,
      accentHex = 0xFF38BDF8L,
    ),
    GameCollectionRewardTaskSpec(
      id = "gc_playstation",
      title = "Unknown Universes Intell Coupon: Arkham Harbor",
      challengeDescription = "Conquer 3 Sector Bosses across Arkham, Empire City, or Collection worlds.",
      collectionTag = "In-Game Intell Reward • Backed by Batman Arkham Drawing",
      placeIds = listOf(
        GiftCardPlace.ARKHAM_HARBOR.id,
        GiftCardPlace.CONTINUATION_WHEEL.id,
        GiftCardPlace.SPIKED_BIOWEAPON.id,
        GiftCardPlace.ORIGINS_HYDRA.id,
        GiftCardPlace.ZOMBIES_STORIES.id,
      ),
      defaultPlaceId = GiftCardPlace.ARKHAM_HARBOR.id,
      offers = listOf(
        RedeemTierOffer(RedeemAmountTier.SMALL, 25),
        RedeemTierOffer(RedeemAmountTier.NORMAL, 100),
        RedeemTierOffer(RedeemAmountTier.BIG, 310),
      ),
      recommendedTier = RedeemAmountTier.NORMAL,
      metric = RewardChallengeMetric.BOSS_KILLS,
      targetValue = 3L,
      vaultStockRemaining = 6,
      accentHex = 0xFF3B82F6L,
    ),
    GameCollectionRewardTaskSpec(
      id = "gc_xbox",
      title = "Unknown Universes Intell Coupon: Call of Duty Stories",
      challengeDescription = "Clear 25 cumulative Collection Arena waves across Zombies & Multiverse worlds.",
      collectionTag = "In-Game Intell Reward • Backed by CoD Stories Drawing",
      placeIds = listOf(
        GiftCardPlace.ZOMBIES_STORIES.id,
        GiftCardPlace.CONTINUATION_WHEEL.id,
        GiftCardPlace.ORIGINS_HYDRA.id,
        GiftCardPlace.ARKHAM_HARBOR.id,
        GiftCardPlace.GENTEK_FACILITY.id,
      ),
      defaultPlaceId = GiftCardPlace.ZOMBIES_STORIES.id,
      offers = listOf(
        RedeemTierOffer(RedeemAmountTier.SMALL, 50),
        RedeemTierOffer(RedeemAmountTier.NORMAL, 150),
        RedeemTierOffer(RedeemAmountTier.BIG, 320),
      ),
      recommendedTier = RedeemAmountTier.NORMAL,
      metric = RewardChallengeMetric.COLLECTION_WAVES_CLEARED,
      targetValue = 25L,
      vaultStockRemaining = 6,
      accentHex = 0xFF22C55EL,
    ),
    GameCollectionRewardTaskSpec(
      id = "gc_amazon",
      title = "Unknown Universes Intell Coupon: Master Radial Wheel",
      challengeDescription = "Train your Tom, Tom's Twin, Orange Zeena, Felix, Jeffery & Dogs to 9 combined companion levels.",
      collectionTag = "In-Game Intell Reward • Backed by Master Radial Cover",
      placeIds = listOf(
        GiftCardPlace.CONTINUATION_WHEEL.id,
        GiftCardPlace.SHIP_OF_HEROES.id,
        GiftCardPlace.CONTINUATION_NOTES.id,
        GiftCardPlace.GENTEK_FACILITY.id,
        GiftCardPlace.ORIGINS_HYDRA.id,
      ),
      defaultPlaceId = GiftCardPlace.CONTINUATION_WHEEL.id,
      offers = listOf(
        RedeemTierOffer(RedeemAmountTier.SMALL, 50),
        RedeemTierOffer(RedeemAmountTier.NORMAL, 150),
        RedeemTierOffer(RedeemAmountTier.BIG, 325),
      ),
      recommendedTier = RedeemAmountTier.BIG,
      metric = RewardChallengeMetric.COMPANION_POWER,
      targetValue = 9L,
      vaultStockRemaining = 10,
      accentHex = 0xFFFF9900L,
    ),
    GameCollectionRewardTaskSpec(
      id = "gc_nintendo",
      title = "Unknown Universes Intell Coupon: TUU DC Poster",
      challengeDescription = "Reach 6 total Game Collection mastery or imported ROM/file points across console worlds.",
      collectionTag = "In-Game Intell Reward • Backed by TUU DC Poster Art",
      placeIds = listOf(
        GiftCardPlace.TUU_DC_HEROES.id,
        GiftCardPlace.CONTINUATION_WHEEL.id,
        GiftCardPlace.CONTINUATION_NOTES.id,
        GiftCardPlace.SPIKED_BIOWEAPON.id,
        GiftCardPlace.SHIP_OF_HEROES.id,
      ),
      defaultPlaceId = GiftCardPlace.TUU_DC_HEROES.id,
      offers = listOf(
        RedeemTierOffer(RedeemAmountTier.SMALL, 25),
        RedeemTierOffer(RedeemAmountTier.NORMAL, 100),
        RedeemTierOffer(RedeemAmountTier.BIG, 310),
      ),
      recommendedTier = RedeemAmountTier.SMALL,
      metric = RewardChallengeMetric.IMPORTED_OR_MASTERY,
      targetValue = 6L,
      vaultStockRemaining = 7,
      accentHex = 0xFFEF4444L,
    ),
    GameCollectionRewardTaskSpec(
      id = "gc_google_apple",
      title = "Unknown Universes Intell Coupon: Mr. Crossover Comic",
      challengeDescription = "Open 12 Loot Crates or collect Wonder Weapons inside Game Collections missions.",
      collectionTag = "In-Game Intell Reward • Backed by 4-Panel Crossover Art",
      placeIds = listOf(
        GiftCardPlace.MR_CROSSOVER_BLACKGATE.id,
        GiftCardPlace.MULTIVERSE_COVER.id,
        GiftCardPlace.CONTINUATION_WHEEL.id,
        GiftCardPlace.GENTEK_FACILITY.id,
      ),
      defaultPlaceId = GiftCardPlace.MR_CROSSOVER_BLACKGATE.id,
      offers = listOf(
        RedeemTierOffer(RedeemAmountTier.SMALL, 50),
        RedeemTierOffer(RedeemAmountTier.NORMAL, 125),
        RedeemTierOffer(RedeemAmountTier.BIG, 320),
      ),
      recommendedTier = RedeemAmountTier.NORMAL,
      metric = RewardChallengeMetric.CRATES_AND_WONDERS,
      targetValue = 12L,
      vaultStockRemaining = 5,
      accentHex = 0xFF00E676L,
    ),
    GameCollectionRewardTaskSpec(
      id = "gc_multi_mega_retail",
      title = "Unknown Universes Intell Coupon: Universal Drawing Edition",
      challengeDescription = "Master 5 New Game+ completions across any rebuilt console collection.",
      collectionTag = "In-Game Intell Reward • Choose Any of 12 Original Drawings",
      placeIds = GiftCardPlace.entries.map { it.id },
      defaultPlaceId = GiftCardPlace.CONTINUATION_WHEEL.id,
      offers = listOf(
        RedeemTierOffer(RedeemAmountTier.SMALL, 75),
        RedeemTierOffer(RedeemAmountTier.NORMAL, 200),
        RedeemTierOffer(RedeemAmountTier.BIG, 350),
      ),
      recommendedTier = RedeemAmountTier.BIG,
      metric = RewardChallengeMetric.NG_PLUS_COMPLETIONS,
      targetValue = 5L,
      vaultStockRemaining = 3,
      accentHex = 0xFFFFD54FL,
    ),
    GameCollectionRewardTaskSpec(
      id = "gc_gamestop_retail_drop",
      title = "Unknown Universes Intell Coupon: Collector Sketch Vault",
      challengeDescription = "Complete 3 Collection matches for the limited Sketch Archive Intell batch.",
      collectionTag = "Archive Sketch Batch • Currently Out of Stock",
      placeIds = listOf(
        GiftCardPlace.SPIKED_BIOWEAPON.id,
        GiftCardPlace.GENTEK_FACILITY.id,
        GiftCardPlace.SHIP_OF_HEROES.id,
        GiftCardPlace.CONTINUATION_NOTES.id,
      ),
      defaultPlaceId = GiftCardPlace.SPIKED_BIOWEAPON.id,
      offers = listOf(
        RedeemTierOffer(RedeemAmountTier.SMALL, 50),
        RedeemTierOffer(RedeemAmountTier.NORMAL, 150),
        RedeemTierOffer(RedeemAmountTier.BIG, 325),
      ),
      recommendedTier = RedeemAmountTier.BIG,
      metric = RewardChallengeMetric.MATCHES_PLAYED,
      targetValue = 3L,
      vaultStockRemaining = 0,
      unavailableReasonOverride = "This Collector Sketch Archive batch is currently NOT AVAILABLE (0 stock remaining).",
      accentHex = 0xFF94A3B8L,
    ),
  )

  fun byId(id: String): GameCollectionRewardTaskSpec? = when (id) {
    "reward_conduit_gauntlet" -> rewards.first { it.id == "gc_steam" }
    "reward_xenon_boss_slayer" -> rewards.first { it.id == "gc_playstation" }
    "reward_aether_wave_survivor" -> rewards.first { it.id == "gc_xbox" }
    "reward_companion_bond" -> rewards.first { it.id == "gc_amazon" }
    "reward_hardware_archivist" -> rewards.first { it.id == "gc_nintendo" }
    "reward_treasure_vault_raider" -> rewards.first { it.id == "gc_google_apple" }
    "reward_multiverse_apex_ngplus" -> rewards.first { it.id == "gc_multi_mega_retail" }
    "reward_seasonal_founder_drop" -> rewards.first { it.id == "gc_gamestop_retail_drop" }
    else -> rewards.firstOrNull { it.id == id }
  }

  fun progressForMetric(
    metric: RewardChallengeMetric,
    progression: OperatorProgressionState,
  ): Long = when (metric) {
    RewardChallengeMetric.TOTAL_ELIMS -> progression.totalElimsLifetime
    RewardChallengeMetric.BOSS_KILLS -> progression.totalBossesLifetime
    RewardChallengeMetric.MATCHES_PLAYED -> progression.totalMatchesPlayed
    RewardChallengeMetric.COLLECTION_WAVES_CLEARED -> progression.collectionWavesClearedTotal
    RewardChallengeMetric.NG_PLUS_COMPLETIONS -> progression.ngPlusCompletions.toLong()
    RewardChallengeMetric.CRATES_AND_WONDERS ->
      progression.lootCratesOpenedTotal + progression.wonderWeaponsPickedTotal
    RewardChallengeMetric.COMPANION_POWER ->
      progression.catCompanionLevels.values.sum().toLong() +
        progression.dogCompanionLevels.values.sum().toLong()
    RewardChallengeMetric.IMPORTED_OR_MASTERY ->
      progression.importedGameFiles.size.toLong() +
        progression.collectionMasteryLevels.values.sum().toLong()
  }.coerceAtLeast(0L)

  fun evaluateReward(
    spec: GameCollectionRewardTaskSpec,
    progression: OperatorProgressionState,
  ): EvaluatedGiftCardReward {
    val current = progressForMetric(spec.metric, progression)
    val claimed = progression.claimedGiftCardRewards[spec.id]
    if (claimed != null) {
      val place = GiftCardPlace.fromId(claimed.placeId)
      val sizeLabel = RedeemAmountTier.fromId(claimed.redeemSizeId).shortTag
      val headline = "CLAIMED • $${claimed.priceAmount} (${claimed.intellAmount} Intell) • ${place.displayName} ($sizeLabel)"
      val detail = "Unknown Universes Intell Coupon (${claimed.claimCode}) priced at $${claimed.priceAmount} credited +${claimed.intellAmount} Intell to your in-game vault using '${place.artworkTitle}'."
      return EvaluatedGiftCardReward(
        spec = spec,
        status = GiftCardAvailabilityStatus.CLAIMED,
        currentProgress = current,
        targetValue = spec.targetValue,
        statusHeadline = headline,
        statusDetail = detail,
        claimedRecord = claimed,
      )
    }

    if (spec.vaultStockRemaining <= 0) {
      return EvaluatedGiftCardReward(
        spec = spec,
        status = GiftCardAvailabilityStatus.NOT_AVAILABLE_STOCK,
        currentProgress = current,
        targetValue = spec.targetValue,
        statusHeadline = "NOT AVAILABLE • OUT OF STOCK",
        statusDetail = spec.unavailableReasonOverride
          ?: "This Unknown Universes Intell coupon batch is currently NOT AVAILABLE (0 remaining in stock).",
      )
    }

    if (current < spec.targetValue) {
      val remaining = (spec.targetValue - current).coerceAtLeast(1L)
      return EvaluatedGiftCardReward(
        spec = spec,
        status = GiftCardAvailabilityStatus.NOT_AVAILABLE_TASK,
        currentProgress = current,
        targetValue = spec.targetValue,
        statusHeadline = "NOT AVAILABLE • COMPLETE CHALLENGE FIRST",
        statusDetail = "Need $remaining more ${spec.metric.unitLabel} ($current/${spec.targetValue}) to unlock this Unknown Universes Intell Coupon.",
      )
    }

    return EvaluatedGiftCardReward(
      spec = spec,
      status = GiftCardAvailabilityStatus.AVAILABLE,
      currentProgress = current,
      targetValue = spec.targetValue,
      statusHeadline = "AVAILABLE • READY TO CLAIM ($25–$350 / SMALL–BIG INTELL)",
      statusDetail = "Challenge complete ($current/${spec.targetValue})! Choose your drawing artwork edition and coupon price amount (Small, Normal, or Big Intell).",
    )
  }

  fun evaluateAll(progression: OperatorProgressionState): List<EvaluatedGiftCardReward> =
    rewards.map { evaluateReward(it, progression) }

  fun generateVoucherCode(
    rewardId: String,
    placeId: String,
    tier: RedeemAmountTier,
    amountUsd: Int,
    timestampMillis: Long,
  ): String {
    val place = GiftCardPlace.fromId(placeId)
    val hashA = abs((rewardId.hashCode() * 31) xor placeId.hashCode())
      .toString(16)
      .uppercase()
      .padStart(4, '0')
      .take(4)
    val hashB = abs((timestampMillis.toInt()) xor (amountUsd * 97) xor tier.id.hashCode())
      .toString(16)
      .uppercase()
      .padStart(4, '0')
      .take(4)
    return "UU-INT-${place.codePrefix}-${tier.shortTag.take(1)}$amountUsd-$hashA-$hashB"
  }
}
