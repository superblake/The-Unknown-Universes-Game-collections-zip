package com.example.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class HealingCatCompanionSpec(
  val id: String,
  val name: String,
  val title: String,
  val coatDescription: String,
  val healingSpecialty: String,
  val primaryHex: Long,
  val secondaryHex: Long,
  val accentHex: Long,
  val whiteChestAndPaws: Boolean = true,
  val hasTabbyStripes: Boolean = false,
  val hasLongFluffyHair: Boolean = false,
  val hasShortTail: Boolean = false,
  val baseHealPerPulse: Int = 18,
  val pulseIntervalSec: Float = 3.5f,
  val photoAssetPath: String? = null,
)

@Immutable
data class StuffedAnimalSpec(
  val id: String,
  val name: String,
  val subtitle: String,
  val bonusDescription: String,
  val primaryHex: Long,
  val secondaryHex: Long,
  val accentHex: Long,
  val maxShieldPerLevel: Int = 0,
  val healBoostPctPerLevel: Int = 0,
  val regenPerSecPerLevel: Float = 0f,
  val moveSpeedPctPerLevel: Float = 0f,
  val damagePctPerLevel: Float = 0f,
  val luckPctPerLevel: Int = 0,
  val cooldownHastePctPerLevel: Float = 0f,
  val photoAssetPath: String? = null,
)

@Immutable
data class StuffedAnimalTotals(
  val collectedSpecies: Int = 0,
  val totalPlushLevels: Int = 0,
  val bonusMaxShield: Int = 0,
  val bonusHealPct: Int = 0,
  val bonusRegenPerSec: Float = 0f,
  val bonusMoveMult: Float = 0f,
  val bonusDamageMult: Float = 0f,
  val bonusLuckPct: Int = 0,
  val bonusHastePct: Float = 0f,
)

enum class VoiceTargetGroup(val id: String, val label: String) {
  CHARACTER("character", "Characters"),
  ENEMY("enemy", "Enemies & Bosses"),
  COMPANION("companion", "Cats & Companions"),
}

@Immutable
data class VoiceCueSlotSpec(
  val id: String,
  val title: String,
  val subtitle: String,
  val group: VoiceTargetGroup,
  val accentHex: Long,
)

@Immutable
data class VoiceBindingSpec(
  val slotId: String,
  val fileName: String,
  val localFilePath: String,
  val volume: Float = 0.90f,
  val pitch: Float = 1.0f,
  val enabled: Boolean = true,
)

object HealingCatCatalog {
  val cats: List<HealingCatCompanionSpec> = listOf(
    HealingCatCompanionSpec(
      id = "cat_tom_tabby",
      name = "Tom",
      title = "Striped Tri-Color Mender Cat",
      coatDescription = "White, black, and warm brown coat with mackerel tabby stripes and white chin & paws.",
      healingSpecialty = "Purr-Mending Wave: restores Shield, Armor Plates & Citadel Base HP every pulse.",
      primaryHex = 0xFF795548L,
      secondaryHex = 0xFF1A1B20L,
      accentHex = 0xFF00E676L,
      whiteChestAndPaws = true,
      hasTabbyStripes = true,
      hasLongFluffyHair = false,
      hasShortTail = false,
      baseHealPerPulse = 24,
      pulseIntervalSec = 3.2f,
      photoAssetPath = "companions/20260830_020718_1a31b68d.jpg",
    ),
    HealingCatCompanionSpec(
      id = "cat_tom_twin",
      name = "Tom's Twin",
      title = "Tom's Nearly Identical Twin Cat Friend",
      coatDescription = "Nearly identical twin of Tom with the same white, black, and warm brown mackerel tabby stripes and white chin & paws, wearing a sky-blue twin tag.",
      healingSpecialty = "Twin Purr-Harmonic: restores Shield, repairs Citadel Base HP, and triggers Twin Synergy Bonus alongside Tom.",
      primaryHex = 0xFF795548L,
      secondaryHex = 0xFF1A1B20L,
      accentHex = 0xFF38BDF8L,
      whiteChestAndPaws = true,
      hasTabbyStripes = true,
      hasLongFluffyHair = false,
      hasShortTail = false,
      baseHealPerPulse = 25,
      pulseIntervalSec = 3.1f,
      photoAssetPath = "companions/20260830_020718_1a31b68d.jpg",
    ),
    HealingCatCompanionSpec(
      id = "cat_zeena_orange",
      name = "Zeena",
      title = "Orange Tabby Cat (Drawing-Inspired)",
      coatDescription = "Vibrant warm orange coat with dark marmalade tabby stripes, cream-white chin & paws, bright rose-amber eyes, and a radiant star medallion — distinct from Tom & Tom's Twin.",
      healingSpecialty = "Zeena's Sunny Orange Purr-Wave: restores Shield & Armor Plates while triggering Overdrive Haste Surge every pulse.",
      primaryHex = 0xFFFF8F00L,
      secondaryHex = 0xFFBF360CL,
      accentHex = 0xFFFF4081L,
      whiteChestAndPaws = true,
      hasTabbyStripes = true,
      hasLongFluffyHair = false,
      hasShortTail = false,
      baseHealPerPulse = 26,
      pulseIntervalSec = 3.0f,
      photoAssetPath = null,
    ),
    HealingCatCompanionSpec(
      id = "cat_felix_tuxedo",
      name = "Felix",
      title = "Fluffy Tuxedo Sanctuary Cat",
      coatDescription = "Black and white tuxedo coat with lush long hair, snowy bib, and a big fluffy tail.",
      healingSpecialty = "Fluffy Sanctuary Aura: boosts continuous Shield + Mana regen & heals nearby allies.",
      primaryHex = 0xFF10131AL,
      secondaryHex = 0xFFF8FAFC,
      accentHex = 0xFF00E5FFL,
      whiteChestAndPaws = true,
      hasTabbyStripes = false,
      hasLongFluffyHair = true,
      hasShortTail = false,
      baseHealPerPulse = 20,
      pulseIntervalSec = 2.8f,
      photoAssetPath = "companions/20250303_224726_74896282.jpg",
    ),
    HealingCatCompanionSpec(
      id = "cat_jeffery_bobtail",
      name = "Jeffery",
      title = "Short-Tail Sleek Tuxedo Healer",
      coatDescription = "Black and white tuxedo look like Felix, but with sleeker shorter hair and a short bobtail.",
      healingSpecialty = "Swift Mender Pulse: fast Shield bursts, status cleanse (Fire/Cryo), and +Cooldown Haste.",
      primaryHex = 0xFF181C26L,
      secondaryHex = 0xFFFFFFFFL,
      accentHex = 0xFFFFD54FL,
      whiteChestAndPaws = true,
      hasTabbyStripes = false,
      hasLongFluffyHair = false,
      hasShortTail = true,
      baseHealPerPulse = 18,
      pulseIntervalSec = 2.4f,
      photoAssetPath = null,
    ),
  )

  fun normalizeId(id: String): String =
    if (id == "cat_zeena_tabby") "cat_zeena_orange" else id

  fun byId(id: String): HealingCatCompanionSpec? {
    val normalized = normalizeId(id)
    return cats.firstOrNull { it.id == normalized }
  }
}

@Immutable
data class DogCompanionSpec(
  val id: String,
  val name: String,
  val title: String,
  val breedDescription: String,
  val combatSpecialty: String,
  val primaryHex: Long,
  val secondaryHex: Long,
  val accentHex: Long,
  val isWhiteFur: Boolean = false,
  val isBlackFur: Boolean = false,
  val baseDamagePerAttack: Int = 34,
  val baseBarkShieldBoost: Int = 22,
  val barkIntervalSec: Float = 2.8f,
  val photoAssetPath: String? = null,
)

object DogCompanionCatalog {
  val dogs: List<DogCompanionSpec> = listOf(
    DogCompanionSpec(
      id = "dog_rocxie",
      name = "Rocxie",
      title = "Loyal White Guardian Dog",
      breedDescription = "Pure snowy-white fur, bright alert ears, friendly eyes, and a brave protective heart.",
      combatSpecialty = "Guardian Bark & Fortified Shield: emits defensive sonic barks that shield the operator, taunt & slow nearby hostiles, and bites elite enemies.",
      primaryHex = 0xFFFDFDFDL,
      secondaryHex = 0xFFE2E8F0L,
      accentHex = 0xFF00E5FFL,
      isWhiteFur = true,
      isBlackFur = false,
      baseDamagePerAttack = 36,
      baseBarkShieldBoost = 24,
      barkIntervalSec = 3.0f,
    ),
    DogCompanionSpec(
      id = "dog_trixie",
      name = "Trixie",
      title = "Midnight Shadow Hunter Dog",
      breedDescription = "Sleek obsidian-black coat, agile athletic build, glowing amber eyes, and swift silent shadow paws.",
      combatSpecialty = "Shadow Fang & Scavenger Sprint: pounces on distant hostiles with high-damage shadow bites, retrieves fallen shards & items into vacuum, and boosts speed.",
      primaryHex = 0xFF0D0F14L,
      secondaryHex = 0xFF232733L,
      accentHex = 0xFFFFD54FL,
      isWhiteFur = false,
      isBlackFur = true,
      baseDamagePerAttack = 44,
      baseBarkShieldBoost = 15,
      barkIntervalSec = 2.5f,
    ),
  )

  fun byId(id: String): DogCompanionSpec? = dogs.firstOrNull { it.id == id }
}

object StuffedAnimalCatalog {
  val plushies: List<StuffedAnimalSpec> = listOf(
    StuffedAnimalSpec(
      id = "plush_tom",
      name = "Stuffed Animal Cat Tom",
      subtitle = "Beloved Tuxedo Plush Companion Relic",
      bonusDescription = "+35 Max Shield & +14% Companion/Perk Healing per plush level",
      primaryHex = 0xFF14171FL,
      secondaryHex = 0xFFF8FAFC,
      accentHex = 0xFFFF80ABL,
      maxShieldPerLevel = 35,
      healBoostPctPerLevel = 14,
      regenPerSecPerLevel = 1.2f,
      photoAssetPath = "companions/20250305_040941_0f676c97.jpg",
    ),
    StuffedAnimalSpec(
      id = "plush_felix",
      name = "Fluffy Felix Plushie",
      subtitle = "Extra-Plush Tuxedo Scarf Relic",
      bonusDescription = "+3.5/s Shield Regen & +20 Max Shield per plush level",
      primaryHex = 0xFF0E1118L,
      secondaryHex = 0xFFFFFFFFL,
      accentHex = 0xFF00E5FFL,
      maxShieldPerLevel = 20,
      regenPerSecPerLevel = 3.5f,
      healBoostPctPerLevel = 8,
    ),
    StuffedAnimalSpec(
      id = "plush_jeffery",
      name = "Bobtail Jeffery Plushie",
      subtitle = "Lucky Short-Tail Pocket Plush",
      bonusDescription = "+5% Move/Slide Speed & +8% Cooldown Haste per plush level",
      primaryHex = 0xFF1C202CL,
      secondaryHex = 0xFFF1F5F9,
      accentHex = 0xFFFFD54FL,
      moveSpeedPctPerLevel = 0.05f,
      cooldownHastePctPerLevel = 8f,
    ),
    StuffedAnimalSpec(
      id = "plush_tom_tabby",
      name = "Striped Tabby Tom Plush",
      subtitle = "Cozy Tri-Color Mackerel Plush",
      bonusDescription = "+8% All Damage & +2.0/s Armor Regen per plush level",
      primaryHex = 0xFF795548L,
      secondaryHex = 0xFF212121L,
      accentHex = 0xFF00E676L,
      damagePctPerLevel = 0.08f,
      regenPerSecPerLevel = 2.0f,
    ),
    StuffedAnimalSpec(
      id = "plush_ghost",
      name = "Mini Traveler Ghost Plush",
      subtitle = "Soft Quilted Light Core",
      bonusDescription = "+15% Drop Luck & +15 Max Shield per plush level",
      primaryHex = 0xFF334155L,
      secondaryHex = 0xFFFFD54FL,
      accentHex = 0xFF00E5FFL,
      luckPctPerLevel = 15,
      maxShieldPerLevel = 15,
    ),
    StuffedAnimalSpec(
      id = "plush_bat",
      name = "Gotham Guardian Bear Plush",
      subtitle = "Caped Nightwatch Stitched Plush",
      bonusDescription = "+10% Weapon Damage & +6% Move Speed per plush level",
      primaryHex = 0xFF263238L,
      secondaryHex = 0xFFFFD54FL,
      accentHex = 0xFFE040FBL,
      damagePctPerLevel = 0.10f,
      moveSpeedPctPerLevel = 0.06f,
    ),
    StuffedAnimalSpec(
      id = "plush_tom_twin",
      name = "Tom's Twin Tabby Plushie",
      subtitle = "Nearly Identical Twin Tabby Relic",
      bonusDescription = "+30 Max Shield & +10% All Damage per plush level",
      primaryHex = 0xFF795548L,
      secondaryHex = 0xFF1A1B20L,
      accentHex = 0xFF38BDF8L,
      maxShieldPerLevel = 30,
      damagePctPerLevel = 0.10f,
      photoAssetPath = "companions/20250305_040941_0f676c97.jpg",
    ),
    StuffedAnimalSpec(
      id = "plush_zeena",
      name = "Zeena Orange Cat Plushie",
      subtitle = "Vibrant Orange Tabby Companion Relic",
      bonusDescription = "+40 Max Shield & +12% Cooldown Haste per plush level",
      primaryHex = 0xFFFF8F00L,
      secondaryHex = 0xFFBF360CL,
      accentHex = 0xFFFF4081L,
      maxShieldPerLevel = 40,
      cooldownHastePctPerLevel = 12f,
      photoAssetPath = null,
    ),
  )

  fun byId(id: String): StuffedAnimalSpec? = plushies.firstOrNull { it.id == id }

  fun computeTotals(collectedMap: Map<String, Int>): StuffedAnimalTotals {
    var species = 0
    var totalLevels = 0
    var maxShield = 0
    var healPct = 0
    var regen = 0f
    var move = 0f
    var dmg = 0f
    var luck = 0
    var haste = 0f
    plushies.forEach { spec ->
      val lvl = (collectedMap[spec.id] ?: 0).coerceIn(0, 20)
      if (lvl > 0) {
        species++
        totalLevels += lvl
        maxShield += spec.maxShieldPerLevel * lvl
        healPct += spec.healBoostPctPerLevel * lvl
        regen += spec.regenPerSecPerLevel * lvl
        move += spec.moveSpeedPctPerLevel * lvl
        dmg += spec.damagePctPerLevel * lvl
        luck += spec.luckPctPerLevel * lvl
        haste += spec.cooldownHastePctPerLevel * lvl
      }
    }
    return StuffedAnimalTotals(
      collectedSpecies = species,
      totalPlushLevels = totalLevels,
      bonusMaxShield = maxShield,
      bonusHealPct = healPct,
      bonusRegenPerSec = regen,
      bonusMoveMult = move,
      bonusDamageMult = dmg,
      bonusLuckPct = luck,
      bonusHastePct = haste,
    )
  }
}

object VoiceActingCatalog {
  val cueSlots: List<VoiceCueSlotSpec> = listOf(
    VoiceCueSlotSpec("char_spawn", "Player: Deploy / Intro", "Plays when deploying into an arena match.", VoiceTargetGroup.CHARACTER, 0xFF00E5FF),
    VoiceCueSlotSpec("char_callout", "Player: Kill Streak / Combat", "Plays during multi-kills & overdrive surges.", VoiceTargetGroup.CHARACTER, 0xFF00E676),
    VoiceCueSlotSpec("char_ult", "Player: Special / Ability Cast", "Plays when casting Magic, Power, or Wonder Weapon.", VoiceTargetGroup.CHARACTER, 0xFFE040FB),
    VoiceCueSlotSpec("char_hurt", "Player: Shield Hit / Warning", "Plays when taking heavy damage.", VoiceTargetGroup.CHARACTER, 0xFFFFAB40),
    VoiceCueSlotSpec("char_victory", "Player: Victory / Exfil", "Plays on exfiltration or wave milestone.", VoiceTargetGroup.CHARACTER, 0xFFFFD54F),
    VoiceCueSlotSpec("enemy_spawn", "Enemy: Wave Ambush Taunt", "Plays when a new hostile wave spawns.", VoiceTargetGroup.ENEMY, 0xFFFF3D71),
    VoiceCueSlotSpec("enemy_boss", "Boss: Arrival / Enrage", "Plays when a boss enters or enrages.", VoiceTargetGroup.ENEMY, 0xFFFF1744),
    VoiceCueSlotSpec("enemy_defeat", "Enemy: Defeated Cry", "Plays occasionally when eliminating elites/bosses.", VoiceTargetGroup.ENEMY, 0xFFFF9100),
    VoiceCueSlotSpec("comp_tom", "Tom (Tabby Cat): Purr & Heal", "Plays when Tom heals you or when tapped/petted.", VoiceTargetGroup.COMPANION, 0xFF00E676),
    VoiceCueSlotSpec("comp_tom_twin", "Tom's Twin (Identical Twin Cat): Purr & Repair", "Plays when Tom's Twin heals/repairs Citadel Base or is petted.", VoiceTargetGroup.COMPANION, 0xFF38BDF8),
    VoiceCueSlotSpec("comp_zeena", "Zeena (Orange Tabby Cat): Sunny Purr & Surge", "Plays when Zeena pulses shield + overdrive surge or is petted.", VoiceTargetGroup.COMPANION, 0xFFFF4081),
    VoiceCueSlotSpec("comp_felix", "Felix (Fluffy Tuxedo): Meow & Heal", "Plays when Felix casts Sanctuary Heal or is petted.", VoiceTargetGroup.COMPANION, 0xFF00E5FF),
    VoiceCueSlotSpec("comp_jeffery", "Jeffery (Bobtail Tuxedo): Heal Chirp", "Plays when Jeffery cleanses/heals or is petted.", VoiceTargetGroup.COMPANION, 0xFFFFD54F),
    VoiceCueSlotSpec("comp_rocxie", "Rocxie (White Dog): Bark & Guard", "Plays when Rocxie emits guardian bark, shields operator, or is petted.", VoiceTargetGroup.COMPANION, 0xFF00E5FF),
    VoiceCueSlotSpec("comp_trixie", "Trixie (Black Dog): Shadow Bite & Howl", "Plays when Trixie leaps to attack, fetches loot, or is petted.", VoiceTargetGroup.COMPANION, 0xFFFFD54F),
    VoiceCueSlotSpec("comp_ghost", "Destiny Ghost & Wingman", "Plays when Ghost scans or revives/shields you.", VoiceTargetGroup.COMPANION, 0xFFB388FF),
  )

  fun entityOverrideSlotId(group: VoiceTargetGroup, entityId: String): String =
    "entity_${group.id}_$entityId"
}
