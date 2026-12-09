package com.example.data.model

import androidx.compose.runtime.Immutable
import kotlin.math.abs

enum class RedeemAmountTier(
  val id: String,
  val label: String,
  val shortTag: String,
  val minAmountUsd: Int,
) {
  SMALL("small", "Small ($25–$75)", "SMALL", 25),
  NORMAL("normal", "Normal ($100–$200)", "NORMAL", 100),
  BIG("big", "Big ($310–$350)", "BIG", 310),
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
  val redeemUrl: String,
  val codePrefix: String,
  val accentHex: Long,
) {
  STEAM(
    id = "steam",
    displayName = "Steam",
    shortTag = "STEAM",
    categoryLabel = "PC & Steam Deck",
    usableOnLabel = "Steam PC Store, Steam Deck & Steam Mobile",
    redeemInstructions = "Open Steam -> Games -> Redeem a Steam Wallet Code",
    redeemUrl = "https://store.steampowered.com/account/redeemwalletcode",
    codePrefix = "STM",
    accentHex = 0xFF38BDF8L,
  ),
  PLAYSTATION(
    id = "playstation",
    displayName = "PlayStation",
    shortTag = "PLAYSTATION",
    categoryLabel = "PS5 / PS4 / PS Store",
    usableOnLabel = "PlayStation 5, PlayStation 4 & PlayStation Store",
    redeemInstructions = "Open PlayStation Store -> Profile -> Redeem Code",
    redeemUrl = "https://www.playstation.com/en-us/playstation-network/redeem-code/",
    codePrefix = "PSN",
    accentHex = 0xFF3B82F6L,
  ),
  XBOX(
    id = "xbox",
    displayName = "Xbox",
    shortTag = "XBOX",
    categoryLabel = "Xbox Series X|S / One / PC",
    usableOnLabel = "Xbox Series X|S, Xbox One, Xbox PC & Microsoft Store",
    redeemInstructions = "Open Xbox Store -> Redeem or visit redeem.microsoft.com",
    redeemUrl = "https://redeem.microsoft.com/",
    codePrefix = "XBX",
    accentHex = 0xFF22C55EL,
  ),
  AMAZON(
    id = "amazon",
    displayName = "Amazon",
    shortTag = "AMAZON",
    categoryLabel = "Online Store & Digital",
    usableOnLabel = "Amazon.com Games, Consoles, Digital Codes & Accessories",
    redeemInstructions = "Open Amazon -> Gift Cards -> Redeem a Gift Card",
    redeemUrl = "https://www.amazon.com/gc/redeem",
    codePrefix = "AMZ",
    accentHex = 0xFFFF9900L,
  ),
  NINTENDO(
    id = "nintendo",
    displayName = "Nintendo eShop",
    shortTag = "NINTENDO",
    categoryLabel = "Switch / Switch 2",
    usableOnLabel = "Nintendo Switch, Nintendo eShop & My Nintendo Store",
    redeemInstructions = "Open Nintendo eShop -> Enter Code or ec.nintendo.com/redeem",
    redeemUrl = "https://ec.nintendo.com/redeem",
    codePrefix = "NSW",
    accentHex = 0xFFEF4444L,
  ),
  GOOGLE_PLAY(
    id = "google_play",
    displayName = "Google Play",
    shortTag = "GOOGLE PLAY",
    categoryLabel = "Android & Google Store",
    usableOnLabel = "Google Play Apps, Games, Movies & In-App Store",
    redeemInstructions = "Open Play Store -> Payments & subscriptions -> Redeem code",
    redeemUrl = "https://play.google.com/redeem",
    codePrefix = "GPL",
    accentHex = 0xFF00E676L,
  ),
  APPLE(
    id = "apple",
    displayName = "Apple",
    shortTag = "APPLE",
    categoryLabel = "App Store & Apple Devices",
    usableOnLabel = "App Store, iPhone, iPad, Mac & Apple Store",
    redeemInstructions = "Open App Store -> Account -> Redeem Gift Card or Code",
    redeemUrl = "https://apps.apple.com/redeem",
    codePrefix = "APL",
    accentHex = 0xFFE2E8F0L,
  ),
  EPIC_GAMES(
    id = "epic_games",
    displayName = "Epic Games",
    shortTag = "EPIC GAMES",
    categoryLabel = "PC Digital Store",
    usableOnLabel = "Epic Games Store PC, Fortnite & Digital Library",
    redeemInstructions = "Open Epic Games Store -> Account -> Redeem Code",
    redeemUrl = "https://store.epicgames.com/redeem",
    codePrefix = "EPC",
    accentHex = 0xFFA855F7L,
  ),
  BEST_BUY(
    id = "best_buy",
    displayName = "Best Buy",
    shortTag = "BEST BUY",
    categoryLabel = "Electronics & Gaming Retail",
    usableOnLabel = "BestBuy.com & Best Buy Stores (Consoles, PC & Games)",
    redeemInstructions = "Apply Gift Card Number & PIN at BestBuy.com checkout",
    redeemUrl = "https://www.bestbuy.com/gift-card-balance",
    codePrefix = "BBY",
    accentHex = 0xFFFFD54FL,
  ),
  GAMESTOP(
    id = "gamestop",
    displayName = "GameStop",
    shortTag = "GAMESTOP",
    categoryLabel = "Gaming Retail & Digital",
    usableOnLabel = "GameStop.com & Stores (Games, Consoles & Merch)",
    redeemInstructions = "Enter Gift Card at GameStop.com Checkout or In-Store",
    redeemUrl = "https://www.gamestop.com/giftcards",
    codePrefix = "GMS",
    accentHex = 0xFFFF5252L,
  ),
  WALMART(
    id = "walmart",
    displayName = "Walmart",
    shortTag = "WALMART",
    categoryLabel = "Supercenter & Online",
    usableOnLabel = "Walmart.com & Walmart Stores (Gaming, Tech & Retail)",
    redeemInstructions = "Walmart App or Website -> Account -> Gift Cards -> Add Card",
    redeemUrl = "https://www.walmart.com/account/giftcards",
    codePrefix = "WMT",
    accentHex = 0xFF00B0FFL,
  ),
  TARGET(
    id = "target",
    displayName = "Target",
    shortTag = "TARGET",
    categoryLabel = "Retail & Gaming Store",
    usableOnLabel = "Target.com & Target Stores (Consoles, Games & Retail)",
    redeemInstructions = "Target App -> Wallet -> Save GiftCard",
    redeemUrl = "https://www.target.com/account/giftcards",
    codePrefix = "TGT",
    accentHex = 0xFFFF4081L,
  ),
  ;

  companion object {
    fun fromId(id: String?): GiftCardPlace = when (id) {
      "playstation_vault" -> PLAYSTATION
      "xbox_locker" -> XBOX
      "nintendo_eshop" -> NINTENDO
      "steam_workshop" -> STEAM
      "android_arcade" -> GOOGLE_PLAY
      "plush_merch_outlet" -> AMAZON
      "universal_multiplace" -> AMAZON
      else -> entries.firstOrNull { it.id == id } ?: STEAM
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
  init {
    require(amountUsd > 0) { "Gift card redeem amount must be positive (was $amountUsd)" }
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
)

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
      title = "Steam Gift Card",
      challengeDescription = "Complete the Steam PC Vanguard Challenge: reach 60 eliminations across Game Collections worlds.",
      collectionTag = "Steam Wallet • Can swap to Xbox / PlayStation / Amazon",
      placeIds = listOf(
        GiftCardPlace.STEAM.id,
        GiftCardPlace.AMAZON.id,
        GiftCardPlace.PLAYSTATION.id,
        GiftCardPlace.XBOX.id,
        GiftCardPlace.EPIC_GAMES.id,
      ),
      defaultPlaceId = GiftCardPlace.STEAM.id,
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
      title = "PlayStation Store Gift Card",
      challengeDescription = "Conquer 3 Sector Bosses across rebuilt PlayStation, Arkham, or inFAMOUS collection worlds.",
      collectionTag = "PS5 / PS4 Store • Multi-Platform Choice",
      placeIds = listOf(
        GiftCardPlace.PLAYSTATION.id,
        GiftCardPlace.AMAZON.id,
        GiftCardPlace.GAMESTOP.id,
        GiftCardPlace.STEAM.id,
        GiftCardPlace.XBOX.id,
      ),
      defaultPlaceId = GiftCardPlace.PLAYSTATION.id,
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
      title = "Xbox Gift Card",
      challengeDescription = "Clear 25 cumulative Collection Arena waves across Halo/CoD Zombies/Metropolis worlds.",
      collectionTag = "Xbox Series X|S / Xbox PC / Microsoft Store",
      placeIds = listOf(
        GiftCardPlace.XBOX.id,
        GiftCardPlace.AMAZON.id,
        GiftCardPlace.STEAM.id,
        GiftCardPlace.PLAYSTATION.id,
        GiftCardPlace.BEST_BUY.id,
      ),
      defaultPlaceId = GiftCardPlace.XBOX.id,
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
      title = "Amazon Gift Card",
      challengeDescription = "Train your Tom, Tom's Twin, Orange Zeena, Felix, Jeffery & Dogs to 9 combined companion levels.",
      collectionTag = "Amazon.com • Digital Codes, Consoles & Store",
      placeIds = listOf(
        GiftCardPlace.AMAZON.id,
        GiftCardPlace.WALMART.id,
        GiftCardPlace.TARGET.id,
        GiftCardPlace.BEST_BUY.id,
        GiftCardPlace.STEAM.id,
      ),
      defaultPlaceId = GiftCardPlace.AMAZON.id,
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
      title = "Nintendo eShop Gift Card",
      challengeDescription = "Reach 6 total Game Collection mastery or imported ROM/file points across Nintendo & console worlds.",
      collectionTag = "Nintendo Switch & eShop • Multi-Platform",
      placeIds = listOf(
        GiftCardPlace.NINTENDO.id,
        GiftCardPlace.AMAZON.id,
        GiftCardPlace.TARGET.id,
        GiftCardPlace.GAMESTOP.id,
        GiftCardPlace.WALMART.id,
      ),
      defaultPlaceId = GiftCardPlace.NINTENDO.id,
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
      title = "Google Play & Apple Gift Card",
      challengeDescription = "Open 12 Loot Crates or collect Wonder Weapons inside Game Collections missions.",
      collectionTag = "Mobile & App Store Choice (Google Play / Apple / Amazon)",
      placeIds = listOf(
        GiftCardPlace.GOOGLE_PLAY.id,
        GiftCardPlace.APPLE.id,
        GiftCardPlace.AMAZON.id,
        GiftCardPlace.BEST_BUY.id,
      ),
      defaultPlaceId = GiftCardPlace.GOOGLE_PLAY.id,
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
      title = "Universal Multi-Platform Choice Card (Steam / PSN / Xbox / Amazon / Retail)",
      challengeDescription = "Master 5 New Game+ completions across any rebuilt console collection.",
      collectionTag = "Usable on Any Listed Store (12 Places)",
      placeIds = GiftCardPlace.entries.map { it.id },
      defaultPlaceId = GiftCardPlace.AMAZON.id,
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
      title = "GameStop / Best Buy / Walmart Collector Card",
      challengeDescription = "Complete 3 Collection matches for the limited GameStop, Best Buy & Walmart batch.",
      collectionTag = "Retail Batch • Currently Out of Stock",
      placeIds = listOf(
        GiftCardPlace.GAMESTOP.id,
        GiftCardPlace.BEST_BUY.id,
        GiftCardPlace.WALMART.id,
        GiftCardPlace.TARGET.id,
      ),
      defaultPlaceId = GiftCardPlace.GAMESTOP.id,
      offers = listOf(
        RedeemTierOffer(RedeemAmountTier.SMALL, 50),
        RedeemTierOffer(RedeemAmountTier.NORMAL, 150),
        RedeemTierOffer(RedeemAmountTier.BIG, 325),
      ),
      recommendedTier = RedeemAmountTier.BIG,
      metric = RewardChallengeMetric.MATCHES_PLAYED,
      targetValue = 3L,
      vaultStockRemaining = 0,
      unavailableReasonOverride = "This GameStop / Best Buy / Walmart allocation is currently NOT AVAILABLE (0 stock remaining).",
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
      val placeName = GiftCardPlace.fromId(claimed.placeId).displayName
      val sizeLabel = RedeemAmountTier.fromId(claimed.redeemSizeId).shortTag
      val sourceTag = if (claimed.isUserLoadedCode) "Verified Stock Code" else "Local Reward Preview Code"
      return EvaluatedGiftCardReward(
        spec = spec,
        status = GiftCardAvailabilityStatus.CLAIMED,
        currentProgress = current,
        targetValue = spec.targetValue,
        statusHeadline = "CLAIMED • $${claimed.amountUsd} $placeName Gift Card ($sizeLabel)",
        statusDetail = "Usable on ${GiftCardPlace.fromId(claimed.placeId).usableOnLabel} • $sourceTag: ${claimed.claimCode}",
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
          ?: "This gift card batch is currently NOT AVAILABLE (0 remaining in stock).",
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
        statusDetail = "Need $remaining more ${spec.metric.unitLabel} ($current/${spec.targetValue}) to unlock this gift card.",
      )
    }

    return EvaluatedGiftCardReward(
      spec = spec,
      status = GiftCardAvailabilityStatus.AVAILABLE,
      currentProgress = current,
      targetValue = spec.targetValue,
      statusHeadline = "AVAILABLE • READY TO CLAIM (SMALL / NORMAL / BIG $300+)",
      statusDetail = "Challenge complete ($current/${spec.targetValue})! Choose your platform (Steam, PlayStation, Xbox, Amazon, etc.) and Small, Normal, or Big amount.",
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
    return "${place.codePrefix}-${tier.shortTag.take(1)}$amountUsd-$hashA-$hashB"
  }
}
