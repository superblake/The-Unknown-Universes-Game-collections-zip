package com.example.ui.screens

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.data.local.AppSettings
import com.example.data.local.CameraPerspective
import com.example.data.local.MultiCameraPreset
import com.example.data.local.ParticleDensity
import com.example.data.local.RamGraphicsMode
import com.example.data.model.ArmoryItem
import com.example.data.model.BattlePassVersion
import com.example.data.model.BlastCoreColor
import com.example.data.model.DogCompanionCatalog
import com.example.data.model.DogCompanionSpec
import com.example.data.model.EssenceColor
import com.example.data.model.EssenceResonanceBonuses
import com.example.data.model.GearSlot
import com.example.data.model.HealingCatCatalog
import com.example.data.model.HealingCatCompanionSpec
import com.example.data.model.MatchProgressionReport
import com.example.data.model.MultiverseArsenalCatalog
import com.example.data.model.OperatorProgressionState
import com.example.data.model.PerkContainerType
import com.example.data.model.PowerTier
import com.example.data.model.ProgressionCatalog
import com.example.data.model.StarRankMeta
import com.example.data.model.StuffedAnimalCatalog
import com.example.data.model.UniverseWorld
import com.example.data.model.WeaponSpec
import com.example.data.model.WonderWeaponKind
import com.example.data.model.MeleeCustomization
import com.example.data.model.MeleeWeaponSpec
import com.example.data.model.SpecialAbilityCustomization
import com.example.data.model.SpecialEditionSpec
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

const val ARENA_WORLD_SIZE = 24.0f
const val ARENA_SECTION_SIZE = 8.0f
const val ARENA_BORDER_HALF_GATE = 1.15f
const val ARENA_MIN_X = 0.0f
const val ARENA_MAX_X = 24.0f
const val ARENA_MIN_Y = 0.0f
const val ARENA_MAX_Y = 24.0f
const val ARENA_CENTER = 12.0f

enum class ArenaDropKind(val badge: String, val label: String, val color: Color) {
  DOUBLE_ESSENCE("2X", "DOUBLE BLUE ESSENCE (2X)", Color(0xFFFFD54F)),
  INSTA_KILL("IK", "INSTA-KILL ACTIVE!", Color(0xFFFF3D71)),
  NUKE("NK", "TACTICAL NUKE DETONATED!", Color(0xFF00E5FF)),
  MAX_ARMOR("MX", "MAX ARMOR & PLATES REFILLED!", Color(0xFF00E676)),
  AEGIS_RING("SB", "SENTINEL ORBITAL BLADES!", Color(0xFF38BDF8)),
  FATE_BLESSING("FT", "DEAD OPS FATE BLESSING!", Color(0xFFFFAB40)),
  EPOCH_SURGE("EP", "SURVIVAL EPOCH SURGE!", Color(0xFF69F0AE)),
}

enum class SurvivalEpoch(
  val tier: Int,
  val label: String,
  val shortTag: String,
  val xpBonusMult: Float,
  val defenseBonus: Float,
  val turretBonus: Int,
  val accentHex: Long,
) {
  DARK_AGE(1, "Dark Age", "AGE I", 1.0f, 0.0f, 0, 0xFF90A4AE),
  FEUDAL_AGE(2, "Feudal Age", "AGE II", 1.15f, 0.06f, 2, 0xFF00E676),
  CASTLE_AGE(3, "Castle Age", "AGE III", 1.35f, 0.12f, 5, 0xFF38BDF8),
  IMPERIAL_AGE(4, "Imperial Age", "AGE IV", 1.65f, 0.18f, 9, 0xFFFFD54F),
  MULTIVERSAL_AGE(5, "Multiversal Epoch", "EPOCH V", 2.0f, 0.25f, 14, 0xFFE040FB);

  fun next(): SurvivalEpoch? = entries.getOrNull(ordinal + 1)
}

data class InGameUpgradeSpec(
  val id: String,
  val title: String,
  val category: String,
  val summary: String,
  val accentHex: Long,
  val maxStacks: Int = 6,
)

object InGameUpgradeCatalog {
  val upgrades: List<InGameUpgradeSpec> = listOf(
    InGameUpgradeSpec("upg_orbital_blades", "Sentinel Orbital Blades", "DEFENSE", "+2 orbiting guardian blades that intercept enemy bolts & slice foes.", 0xFF38BDF8, 5),
    InGameUpgradeSpec("upg_bubble_dome", "Titan Forcefield Dome", "WARDING", "+2 Max Reactive Plates, refill Plates & -20% Forcefield cooldown.", 0xFF00E5FF, 5),
    InGameUpgradeSpec("upg_doa_firepower", "Fate of Firepower", "DEAD OPS FATE", "+1 Multi-Shot projectile & +20% combat fire rate.", 0xFFFF5722, 6),
    InGameUpgradeSpec("upg_doa_fortitude", "Fate of Fortitude", "DEAD OPS FATE", "+55 Max Shield, +25 Shield heal & +10% incoming DR.", 0xFF00E676, 6),
    InGameUpgradeSpec("upg_doa_feet", "Fate of Furious Feet", "DEAD OPS FATE", "+16% Move Speed & -20% Dash cooldown.", 0xFFFFD54F, 5),
    InGameUpgradeSpec("upg_doa_wingman", "DOA Wingman Drone", "COMPANION", "Deploys/upgrades an autonomous Wingman turret drone by your side.", 0xFFE040FB, 5),
    InGameUpgradeSpec("upg_aoe_epoch", "Advance Survival Epoch", "AGE SURVIVAL", "Advances Age/Epoch tier (+Defense, +XP Mult, +Allied Turret DMG).", 0xFF69F0AE, 4),
    InGameUpgradeSpec("upg_aoe_garrison", "Citadel Garrison Levy", "AGE SURVIVAL", "Summons an extra Allied Guardian Bot & repairs Citadel +40%.", 0xFF40C4FF, 5),
    InGameUpgradeSpec("upg_tesla_coil", "Tesla Overwatch Pylon", "DEFENSE", "Auto-zaps up to 4 nearby hostiles with chain lightning every second.", 0xFF00E5FF, 5),
    InGameUpgradeSpec("upg_vampiric_siphon", "Soul Bastion Siphon", "VAMPIRIC", "+5 Shield & +4 Mana restored on every elimination.", 0xFFFF3D71, 6),
    InGameUpgradeSpec("upg_pack_overclock", "Pack-a-Punch Overclock", "ARSENAL", "Upgrades live Pack-a-Punch tier (+2 Tiers) & +20% Score XP.", 0xFFE040FB, 6),
    InGameUpgradeSpec("upg_loot_magnet", "Multiverse Relic Magnet", "UTILITY", "+0.18 Vacuum pickup range & +25% XP/Gold/Shard harvest.", 0xFFFFAB40, 5),
    InGameUpgradeSpec("upg_diamond_alchemist", "Diamond Alchemist & Gem Siphon", "DIAMONDS & GEMS", "+150% Diamond drops, diamonds heal +25 Shield & +500 Score on pickup.", 0xFF40C4FF, 6),
    InGameUpgradeSpec("upg_diamond_resonance", "Resonance Diamond Laser Core", "DIAMOND COMBAT", "Fires an orbital piercing cyan-diamond laser cutting through foes every 1.5s.", 0xFF00E5FF, 5),
    InGameUpgradeSpec("upg_tuu_cash_syndicate", "TUUCash Syndicate Monopoly", "TUU CASH ECONOMY", "+200% TUUCash drops, grants instant +5,000 TUUCash bonus & elite bounties.", 0xFF00E676, 6),
    InGameUpgradeSpec("upg_tuu_airstrike", "TUUCash Gunship Overwatch", "TUU CASH COMBAT", "Mercenary gunship circles overhead bombarding enemies with mortar rounds every 3.5s.", 0xFFFFD54F, 5),
    InGameUpgradeSpec("upg_arcane_sorcery", "Grand Archmage & Mana Surge", "ARCANE MAGIC", "+60 Max Mana, instant full Mana refill, +45% Spell damage & +50% Mana regen.", 0xFFE040FB, 6),
    InGameUpgradeSpec("upg_celestial_cataclysm", "Celestial Astral Cataclysm", "ASTRAL MAGIC", "Swirling magical runes zap nearby foes & triggers Nova blast when shield is depleted.", 0xFFB388FF, 5),
  )

  fun byId(id: String): InGameUpgradeSpec? = upgrades.firstOrNull { it.id == id }
}

enum class ArenaTrapKind(val label: String, val color: Color) {
  ELECTRIC("ARC TRAP", Color(0xFF00E5FF)),
  FIRE("INFERNO TRAP", Color(0xFFFF5722)),
}

enum class ArenaHazardKind(val label: String, val color: Color, val summary: String) {
  ICE("CRYO ICE ZONE", Color(0xFF80D8FF), "Slows movement • Boosts Rare/Epic Crates"),
  FIRE("INFERNO ZONE", Color(0xFFFF5722), "Thermal DoT • Boosts Legendary Crates"),
  TOXIC("BIO-TOXIC MIASMA", Color(0xFF76FF03), "Corrosive DoT • Boosts Character Shards"),
  ELECTRIC("ARC STORM FIELD", Color(0xFF40C4FF), "Static shocks • Boosts Exotic Crates"),
  WINDY("GALE RIFT SQUALL", Color(0xFFB2DFDB), "Wind drift push • Boosts Mythic Crates"),
}

enum class ArenaStationKind(val label: String, val color: Color) {
  PACK_A_PUNCH("PACK-A-PUNCH", Color(0xFFE040FB)),
  PERK_MACHINE("PERK MACHINE", Color(0xFF00E676)),
  AMMO_CRATE("AMMO CRATE", Color(0xFFFFD54F)),
  MYSTERY_BOX("MYSTERY BOX", Color(0xFFFFAB40)),
  TERMINAL_COMPUTER("UPLINK COMPUTER", Color(0xFF00E5FF)),
}

enum class ArenaEventScope(val badgeLabel: String) {
  PLAYER_ONLY("PLAYER BUFF ONLY"),
  ENEMY_ONLY("ENEMY BUFF ONLY"),
  WORLD_UTILITY("WORLD EVENT"),
}

enum class ArenaDynamicEventKind(
  val scope: ArenaEventScope,
  val title: String,
  val summary: String,
  val accentHex: Long,
  val durationSec: Int,
) {
  PLAYER_OVERCHARGE(
    scope = ArenaEventScope.PLAYER_ONLY,
    title = "Player Overcharge",
    summary = "+35% Player DMG & +25% Fire Rate • Enemies Unaffected",
    accentHex = 0xFF00E5FF,
    durationSec = 22,
  ),
  PLAYER_MOMENTUM(
    scope = ArenaEventScope.PLAYER_ONLY,
    title = "Velocity Surge",
    summary = "+18% Player Speed & Faster Dash • Enemies Unaffected",
    accentHex = 0xFF00E676,
    durationSec = 20,
  ),
  PLAYER_AEGIS_REGEN(
    scope = ArenaEventScope.PLAYER_ONLY,
    title = "Aegis Ward",
    summary = "+25% Player DR & +6/s Shield Regen • Enemies Unaffected",
    accentHex = 0xFF38BDF8,
    durationSec = 22,
  ),
  ENEMY_FRENZY(
    scope = ArenaEventScope.ENEMY_ONLY,
    title = "Hostile Frenzy",
    summary = "+38% Enemy Speed & +35% Attack Rate • Player Unbuffed",
    accentHex = 0xFFFF1744,
    durationSec = 20,
  ),
  ENEMY_IRONCLAD(
    scope = ArenaEventScope.ENEMY_ONLY,
    title = "Enemy Ironclad",
    summary = "-35% DMG Taken by Enemies & +25% Enemy DMG",
    accentHex = 0xFFFF6D00,
    durationSec = 20,
  ),
  ENEMY_BLOODLUST(
    scope = ArenaEventScope.ENEMY_ONLY,
    title = "Hostile Bloodlust",
    summary = "+35% Enemy DMG & +22% Enemy Speed",
    accentHex = 0xFFE040FB,
    durationSec = 20,
  ),
  WORLD_ESSENCE_JACKPOT(
    scope = ArenaEventScope.WORLD_UTILITY,
    title = "Essence Jackpot",
    summary = "2x Score, Essence, Gold & Diamond Drops",
    accentHex = 0xFFFFD54F,
    durationSec = 25,
  ),
  WORLD_COMPANION_OVERDRIVE(
    scope = ArenaEventScope.WORLD_UTILITY,
    title = "Overdrive Network",
    summary = "Companions, Turrets & Traps 2x Action Speed",
    accentHex = 0xFF7C4DFF,
    durationSec = 22,
  ),
  WORLD_SUPPLY_RAIN(
    scope = ArenaEventScope.WORLD_UTILITY,
    title = "Supply Rain",
    summary = "Bonus Loot Crates & Drops Spawn Every 4s",
    accentHex = 0xFF26C6DA,
    durationSec = 20,
  ),
  WORLD_KINETIC_STORM(
    scope = ArenaEventScope.WORLD_UTILITY,
    title = "Kinetic Pulse Storm",
    summary = "2x Trap Recharge & Arena Shockwave Pulses",
    accentHex = 0xFFFFAB40,
    durationSec = 20,
  ),
}

enum class CompanionFurPattern {
  SOLID,
  SPOTTED,
  STRIPED,
  TUXEDO,
  CALICO,
  CYBER_RUNE,
}

enum class DrawingEasterEggKind(val displayName: String, val accentColor: Color) {
  ORIGINS_CONTINUATION_WHEEL("Origins Continuation Wheel", Color(0xFFFFD54F)),
  WATER_HYDRA_TRIDENT("Water Hydra Seal", Color(0xFF00E5FF)),
  ORIGINS_PLASMA_CANISTER("Origins Plasma Canister", Color(0xFF00E676)),
  PROTOTYPE_MUTANT_STAR("Prototype Blacklight Star", Color(0xFFFF3D71)),
  ARKHAM_VAULT_CUBE("Arkham Iso Vault Cube", Color(0xFF40C4FF)),
  TUU_DC_SHIELD_CREST("TUU Multiverse Crest", Color(0xFFFFAB40)),
  DUP_CONDUIT_SLAB("DUP Concrete Conduit Slab", Color(0xFFFF9100)),
  DEAD_SPACE_RIG_MARKER("Creator RIG 3-Bar & Marker", Color(0xFF00E5FF)),
  MARVEL_GAMMA_TITAN("Gamma Mutant Crest", Color(0xFF00E676)),
  COD_CIRCUIT_VANGUARD("Circuit Knight Wing Crest", Color(0xFFFF3D71)),
  MK_DUAL_BLADE_CREST("Crimson-Ice Ninja Blade Crest", Color(0xFFFFD54F)),
  DOOMSDAY_BONE_CREST("Doomsday Bone-Crest Monolith", Color(0xFFFF3D00)),
}

enum class StructurePropKind {
  WATCHTOWER,
  BUNKER,
  BARRICADE,
  MONUMENT,
  RADAR_DISH,
  CUBE_STACK,
  TREE_GROVE,
  PLAZA_FOUNTAIN,
  COMM_TOWER,
  FUEL_SILO,
  ROAD_GANTRY,
  WIND_TURBINE,
  SANDBAG_BARRICADE,
  HELIPAD,
  SOLAR_ARRAY,
  CARGO_CRANE,
  HOLOGRAM_CUBE,
  BLACKGATE_FENCE,
  DUP_BARRIER_RAIL,
  RAINBOW_BRIDGE,
  HIVE_SPIRE,
  DOOMSDAY_MONOLITH,
  ZOMBIE_WINDOW_BARRICADE,
  WATER_HYDRA_BASIN,
  LEGO_BRICK_STACK,
  GENTEK_TENDRIL_PYLON,
}

enum class ArenaTransitKind(val label: String) {
  EXPRESS_TRAIN("Express Train"),
  MINING_TRAM("Maglev Tram"),
  STREET_TROLLEY("Streetcar Trolley"),
  ARMORED_BUS("Transit Bus"),
}

data class ArenaTransitUnit(
  val id: String,
  val name: String,
  val kind: ArenaTransitKind,
  val worldTag: String,
  val x1: Float,
  val y1: Float,
  val x2: Float,
  val y2: Float,
  var progress: Float = 0.25f,
  var dir: Int = 1,
  val speed: Float = 0.0020f,
  val accentColor: Color,
) {
  fun currentX(): Float = x1 + (x2 - x1) * progress
  fun currentY(): Float = y1 + (y2 - y1) * progress
  fun headingAngle(): Float = atan2((y2 - y1) * dir, (x2 - x1) * dir)
}

data class ArenaWorldParkedVehicle(
  val id: String,
  val spec: com.example.data.model.VehicleCollectionSpec,
  val placeTag: String,
  var x: Float,
  var y: Float,
  var facingAngle: Float = 0f,
)

enum class ArenaAmbientVehicleKind(val label: String) {
  SEDAN("City Sedan"),
  BOX_TRUCK("Cargo Box Truck"),
  EMERGENCY_AMBULANCE("Medical Ambulance"),
  FORKLIFT_LOADER("Industrial Forklift"),
  SERVICE_VAN("Utility Van"),
}

data class ArenaAmbientWorldVehicle(
  val id: String,
  val label: String,
  val kind: ArenaAmbientVehicleKind,
  val x: Float,
  val y: Float,
  val facingAngle: Float = 0f,
  val accentColor: Color,
  val isWrecked: Boolean = false,
)

data class ArenaHazardZone(
  val id: String,
  val x: Float,
  val y: Float,
  val radius: Float,
  val kind: ArenaHazardKind,
  val windDx: Float = 0f,
  val windDy: Float = 0f,
)

data class ArenaRestCamp(
  val id: String,
  val name: String,
  val x: Float,
  val y: Float,
  val radius: Float = 0.22f,
  var cooldownTicks: Float = 0f,
)

data class ArenaWorldStation(
  val id: String,
  val x: Float,
  val y: Float,
  val kind: ArenaStationKind,
  val subLabel: String,
  var cooldownTicks: Float = 0f,
  val elevationZ: Float = 0f,
)

data class ArenaLootCrate(
  val id: String,
  val x: Float,
  val y: Float,
  val rarity: com.example.data.model.CharacterRarity,
  val fromHazard: Boolean = false,
  var opened: Boolean = false,
  val elevationZ: Float = 0f,
)

data class ArenaCatEasterEgg(
  val id: String,
  val x: Float,
  val y: Float,
  val name: String,
  val pattern: CompanionFurPattern = CompanionFurPattern.CALICO,
  val primaryHex: Long = 0xFFFFD54F,
  val secondaryHex: Long = 0xFF263238,
  val accentHex: Long = 0xFF00E5FF,
  var found: Boolean = false,
)

data class ArenaDogEasterEgg(
  val id: String,
  val x: Float,
  val y: Float,
  val name: String,
  val pattern: CompanionFurPattern = CompanionFurPattern.SPOTTED,
  val primaryHex: Long = 0xFFD7CCC8,
  val secondaryHex: Long = 0xFF5D4037,
  val accentHex: Long = 0xFFFFAB40,
  var found: Boolean = false,
)

data class ArenaDrawingEasterEgg(
  val id: String,
  val x: Float,
  val y: Float,
  val kind: DrawingEasterEggKind,
  val accentColor: Color = kind.accentColor,
  var found: Boolean = false,
  val elevationZ: Float = 0f,
)

data class ArenaWaterZone(
  val id: String,
  val x: Float,
  val y: Float,
  val rx: Float,
  val ry: Float,
  val accentColor: Color = Color(0xFF00B0FF),
  val isStream: Boolean = false,
)

data class ArenaLightNode(
  val id: String,
  val x: Float,
  val y: Float,
  val color: Color,
  val radius: Float = 0.45f,
  val isSearchlight: Boolean = false,
  val elevationZ: Float = 0f,
)

data class ArenaStructureProp(
  val id: String,
  val x: Float,
  val y: Float,
  val kind: StructurePropKind,
  val accentColor: Color,
  val label: String,
  var interactCdTicks: Float = 0f,
  val elevationZ: Float = 0f,
)

data class ArenaTeleporterPad(
  val id: String,
  val label: String,
  val x: Float,
  val y: Float,
  val destX: Float,
  val destY: Float,
  val accentColor: Color = Color(0xFF00E5FF),
  var cooldownTicks: Float = 0f,
)

data class ArenaPortalGate(
  val id: String,
  val label: String,
  val x: Float,
  val y: Float,
  val destX: Float,
  val destY: Float,
  val accentColor: Color = Color(0xFFE040FB),
  var cooldownTicks: Float = 0f,
)

data class ArenaZipLine(
  val id: String,
  val label: String,
  val x1: Float,
  val y1: Float,
  val x2: Float,
  val y2: Float,
  val accentColor: Color = Color(0xFFFFD54F),
)

data class ArenaUndergroundPortal(
  val id: String,
  val name: String,
  val x: Float,
  val y: Float,
  val surfaceZ: Float = 0.0f,
  val triggerRadius: Float = 0.42f,
  val accentColor: Color = Color(0xFF00E5FF),
)

data class ArenaSkyPlatform(
  val id: String,
  val name: String,
  val x: Float,
  val y: Float,
  val width: Float,
  val height: Float,
  val elevationZ: Float = 0.95f,
  val accentColor: Color = Color(0xFF00E5FF),
  val isBridge: Boolean = false,
)

data class ArenaSkyLadder(
  val id: String,
  val name: String,
  val x: Float,
  val y: Float,
  val bottomZ: Float = 0.0f,
  val topZ: Float = 0.95f,
  val accentColor: Color = Color(0xFFFFD54F),
)

data class ArenaControlZone(
  val id: String,
  val label: String,
  val x: Float,
  val y: Float,
  val radius: Float = 0.42f,
  var ownerTeam: Int = 0, // 0 = neutral, 1 = ally, -1 = enemy
  var captureProgress: Float = 0f,
  var isActiveHardpoint: Boolean = true,
)

enum class ArenaCollectibleKind(val label: String, val color: Color) {
  BLUE_ORB("Blue Essence", Color(0xFF00E5FF)),
  RED_ORB("Red Essence", Color(0xFFFF3D71)),
  YELLOW_ORB("Yellow Essence", Color(0xFFFFD54F)),
  GREEN_ORB("Green Essence", Color(0xFF00E676)),
  COMBINED_ORB("Combined Quad-Essence", Color(0xFFE040FB)),
  BLAST_SHARD("Blast Shard", Color(0xFF40C4FF)),
  PERK_DRINK("Perk Can/Bottle", Color(0xFFFFAB40)),
  BLAST_CORE("Blast Core", Color(0xFFE040FB)),
  CAT_EASTER_EGG("Companion Cat Easter Egg", Color(0xFFFFD54F)),
  DOG_EASTER_EGG("Companion Dog Easter Egg", Color(0xFFFFAB40)),
  DRAWING_EASTER_EGG("Sketchbook Relic Easter Egg", Color(0xFFE040FB)),
  DOG_TAG_ENEMY("Enemy Dog Tag", Color(0xFFFF5252)),
  DOG_TAG_ALLY("Ally Dog Tag", Color(0xFF40C4FF)),
  UNIVERSAL_RARITY_CACHE("Universal Everything Cache", Color(0xFFFFD54F)),
  CHARACTER_SHARD("Character Collection Shard", Color(0xFF00E5FF)),
  GOLD_COIN("Gold Coins", Color(0xFFFFD54F)),
  DIAMOND_GEM("Diamonds", Color(0xFF40C4FF)),
  TUU_CASH("TUUCash Notes", Color(0xFF00E676)),
  ENV_RESOURCE("Env Resource", Color(0xFF80CBC4)),
  SYSTEM_SHARD("System Shard", Color(0xFFE040FB)),
  CRYSTAL_NODE("Resonance Crystal", Color(0xFFFF4081)),
  XP_GEM("Survival XP Gem", Color(0xFF69F0AE)),
  STUFFED_ANIMAL("Stuffed Animal Plushie", Color(0xFFFF80AB)),
}

data class ArenaHealingCatCompanion(
  val spec: HealingCatCompanionSpec,
  var x: Float,
  var y: Float,
  var healCooldownTicks: Float,
  var pulseAnimTicks: Float = 0f,
  var totalHealed: Int = 0,
)

data class ArenaDogCompanion(
  val spec: DogCompanionSpec,
  var x: Float,
  var y: Float,
  var actionCooldownTicks: Float,
  var barkAnimTicks: Float = 0f,
  var totalDamageDealt: Long = 0L,
  var totalShieldProtected: Int = 0,
)

enum class ArenaDamageType(
  val id: String,
  val label: String,
  val shortTag: String,
  val color: Color,
) {
  KINETIC("kinetic", "Kinetic", "KIN", Color(0xFFFFD54F)),
  ENERGY("energy", "Energy", "ENG", Color(0xFF00E5FF)),
  THERMAL("thermal", "Thermal", "FIR", Color(0xFFFF5722)),
  CRYO("cryo", "Cryo", "CRY", Color(0xFF80D8FF)),
  BIO("bio", "Bio-Corrosive", "BIO", Color(0xFF76FF03)),
  SAND("sand", "Sand / Earth", "SND", Color(0xFFD7CCC8)),
  VOID("void", "Void / Cosmic", "VOD", Color(0xFFE040FB)),
}

data class ArenaHostile(
  var x: Float,
  var y: Float,
  var hp: Int,
  val maxHp: Int,
  val speed: Float,
  val isElite: Boolean = false,
  val isBoss: Boolean = false,
  val archetype: String = "standard",
  val bossName: String = "",
  var rangedCooldownTicks: Float = 65f,
  var cryoSlowTicks: Float = 0f,
  var hitStaggerTicks: Float = 0f,
  var knockVelX: Float = 0f,
  var knockVelY: Float = 0f,
  var armor: Int = 0,
  val maxArmor: Int = 0,
  var immuneTypes: Set<ArenaDamageType> = emptySet(),
  var immunityDecayTicks: Float = 240f,
  var patrolAngle: Float = 0f,
  val elevationZ: Float = 0f,
  val isLayerGarrison: Boolean = false,
)

data class ArenaBolt(
  var x: Float,
  var y: Float,
  val vx: Float,
  val vy: Float,
  var life: Float,
  val isSupercharged: Boolean = false,
  val isEnemyShot: Boolean = false,
  var pierceLeft: Int = 0,
  val damage: Int = 1,
  val color: Color = Color(0xFF00E5FF),
  val damageType: ArenaDamageType = ArenaDamageType.KINETIC,
  val isMirroredElemental: Boolean = false,
  val elevationZ: Float = 0f,
)

data class ArenaIntel(
  val x: Float,
  val y: Float,
  var collected: Boolean = false,
)

data class ArenaDrop(
  var x: Float,
  var y: Float,
  val kind: ArenaDropKind,
  var life: Float = 720f,
  val elevationZ: Float = 0f,
)

data class ArenaCollectible(
  var x: Float,
  var y: Float,
  val kind: ArenaCollectibleKind,
  val subId: String = "",
  val amount: Long = 15L,
  val color: Color = kind.color,
  var life: Float = 1020f,
  val elevationZ: Float = 0f,
)

enum class SectionFloorStyle { TECH, URBAN, CRYPT, BIO, SOLAR, VOID, FOUNDRY, CRYO, NEON }

data class ArenaMapSection(
  val id: String,
  val col: Int,
  val row: Int,
  val name: String,
  val biomeTag: String,
  val minX: Float,
  val maxX: Float,
  val minY: Float,
  val maxY: Float,
  val groundTintHex: Long,
  val accentHex: Long,
  val floorStyle: SectionFloorStyle,
  val archetypes: List<String>,
) {
  val centerX: Float get() = (minX + maxX) * 0.5f
  val centerY: Float get() = (minY + maxY) * 0.5f
}

data class ArenaPlaceDestination(
  val id: String,
  val label: String,
  val kind: String,
  val x: Float,
  val y: Float,
  val accent: Color,
)

data class ArenaBuilding(
  val id: String,
  val name: String,
  val x: Float,
  val y: Float,
  val width: Float,
  val height: Float,
  val accentColor: Color,
  var explored: Boolean = false,
  var breachProgress: Float = 0f,
  var lootCachesRemaining: Int = 2,
  var guardWaveSpawned: Boolean = false,
  var turretCooldownTicks: Float = 60f,
  val interiorKind: String = "vault",
  var interiorRestockCdTicks: Float = 0f,
)

data class ArenaTrap(
  val id: String,
  val x: Float,
  val y: Float,
  val kind: ArenaTrapKind,
  val radius: Float = 0.14f,
  var activeTicks: Float = 0f,
  var cooldownTicks: Float = 0f,
  var damageAccumTicks: Float = 0f,
  val elevationZ: Float = 0f,
)

data class ArenaDefenseTurret(
  val id: String,
  val label: String,
  val x: Float,
  val y: Float,
  val turretKind: String = "kinetic",
  val accentColor: Color = Color(0xFF00E5FF),
  val range: Float = 1.45f,
  val fireRateTicks: Float = 36f,
  var fireCdTicks: Float = 12f,
  val baseDamage: Int = 6,
  var aimAngle: Float = 0f,
  var muzzleFlashTicks: Float = 0f,
  val elevationZ: Float = 0f,
)

data class HitSpark(
  val x: Float,
  val y: Float,
  val color: Color,
  var life: Float,
  val maxLife: Float = 18f,
  val elevationZ: Float = 0f,
)

data class ArenaArcLine(
  val x1: Float,
  val y1: Float,
  val x2: Float,
  val y2: Float,
  val color: Color,
  var life: Float = 14f,
  val elevationZ: Float = 0f,
)

data class ArenaWonderPickup(
  var x: Float,
  var y: Float,
  val kind: WonderWeaponKind,
  val rarity: com.example.data.model.CharacterRarity = com.example.data.model.CharacterRarity.RARE,
  var life: Float = 960f,
  val elevationZ: Float = 0f,
)

data class ArenaWeaponPickup(
  var x: Float,
  var y: Float,
  val weaponId: String,
  val weaponName: String,
  val rarity: com.example.data.model.CharacterRarity = com.example.data.model.CharacterRarity.COMMON,
  var life: Float = 960f,
  val elevationZ: Float = 0f,
)

data class ArenaBot(
  val id: String,
  val callsign: String,
  val isAllied: Boolean,
  val archetype: String,
  val color: Color,
  var x: Float,
  var y: Float,
  var hp: Int,
  val maxHp: Int,
  var fireCdTicks: Float,
  var roamAngle: Float,
  val homeX: Float = x,
  val homeY: Float = y,
  val elevationZ: Float = 0f,
)

data class ArenaLoadoutStats(
  val maxShield: Int,
  val moveBoost: Float,
  val multiShot: Int,
  val initialPackTier: Int,
  val hasClawEdge: Boolean,
  val clawTier: Int,
  val powerCooldownTicks: Float,
  val activePowerId: String,
  val activePowerName: String,
  val activePowerColor: Color,
  val activePowerRadius: Float,
  val activePowerDamage: Int,
  val hasTendrilPower: Boolean,
  val hasRepulsePower: Boolean,
  val hasChevronPower: Boolean,
  val passiveRegenPerSec: Float,
  val consumableHeal: Int,
  val consumableCooldownTicks: Float,
  val fireCadenceTicks: Float,
  val activePerksSummary: String,
  val weaponSpec: WeaponSpec = ProgressionCatalog.weapons.first(),
  val weaponLevel: Int = 1,
  val weaponTier: Int = 1,
  val weaponTierMultiplier: Float = 1.0f,
  val weaponBonusDamage: Int = 0,
  val weaponExtraSpread: Int = 0,
  val weaponExtraPierce: Int = 0,
  val projectileSpeed: Float = 0.020f,
  val tracerColor: Color = Color(0xFF00E5FF),
  val ammoModId: String = "standard_core",
  val playerLevel: Int = 1,
  val activePassVersion: BattlePassVersion = BattlePassVersion.STANDARD_SECTOR_OPS,
  val wonderDropSkillMult: Float = 1.0f,
  val wonderDurSkillMult: Float = 1.0f,
  val critDamageGearBonus: Float = 1.0f,
  val skillDashCdMult: Float = 1.0f,
  val resonance: EssenceResonanceBonuses = EssenceResonanceBonuses.compute(0L, 0L, 0L, 0L, 0L, 0L),
  val trapDamageBonus: Int = 0,
  val vacuumRadius: Float = 0.22f,
  val powerLevel: Int = 300,
  val lightLevel: Int = 540,
  val powerLightLabel: String = "RISEN LIGHT",
  val difficultyTier: com.example.data.model.WorldDifficultyTier = com.example.data.model.WorldDifficultyTier.NORMAL,
  val characterRarity: com.example.data.model.CharacterRarity = com.example.data.model.CharacterRarity.COMMON,
  val levelMilestoneMult: Float = 1.0f,
  val playerBonusHealthScale: Float = 1.0f,
  val killSiphonBonus: Int = 0,
  val essenceBonusMult: Float = 1.0f,
  val skillDamageReductionRatio: Float = 0f,
  val canSpiritHeal: Boolean = false,
  val spiritHealAmount: Int = 60,
  val magicDamageMult: Float = 1.0f,
  val magicCooldownMult: Float = 1.0f,
  val crystalLuckPct: Int = 0,
  val meleeSpec: MeleeWeaponSpec = ProgressionCatalog.meleeWeapons.first(),
  val meleeCustom: MeleeCustomization = MeleeCustomization(),
  val meleeTier: Int = 1,
  val meleeStar: Int = 1,
  val meleeSpecialEdition: SpecialEditionSpec = ProgressionCatalog.specialEditions.first(),
  val abilityCustom: SpecialAbilityCustomization = SpecialAbilityCustomization(),
  val abilitySpecialEdition: SpecialEditionSpec = ProgressionCatalog.specialEditions.first(),
  val weaponSpecialEdition: SpecialEditionSpec = ProgressionCatalog.specialEditions.first(),
  val outfitSpecialEdition: SpecialEditionSpec = ProgressionCatalog.specialEditions.first(),
) {
  companion object {
    fun fromArmory(
      armory: List<ArmoryItem>,
      fallbackAccent: Color,
      progression: OperatorProgressionState = OperatorProgressionState(),
      blueEssence: Long? = null,
      weaponOverrideId: String? = null,
      activeModeId: String = "survival",
    ): ArenaLoadoutStats {
      val equipped = armory.filter { it.equipped }
      val perks = equipped.filter { it.category == "perk" }
      val powers = equipped.filter { it.category == "power" }
      val upgrades = equipped.filter { it.category == "upgrade" }
      val consumables = equipped.filter { it.category == "consumable" }

      val pass = progression.activePassVersion
      val targetWpnId = weaponOverrideId ?: progression.weaponCustom.equippedWeaponId
      val weapon = ProgressionCatalog.weaponById(targetWpnId, progression.customWeapons)
      val wpnLevel = progression.weaponLevel(weapon.id)
      val wpnPrestige = progression.weaponPrestige(weapon.id)
      val wpnTier = progression.weaponTier(weapon.id)
      val wpnTierMult = ProgressionCatalog.tierMultiplier(wpnTier)
      val playerLvl = progression.playerLevel
      val playerPrestige = progression.playerPrestige
      val wc = progression.weaponCustom
      val powerLight = progression.computePowerAndLightLevel(blueEssence ?: 0L)
      val levelMilestoneMult = ProgressionCatalog.levelStatMultiplier(playerLvl)
      val difficultyTier = progression.levelCustom.worldDifficultyTier

      // Multi-Color Essence & Blast Shard Dynamic Resonance
      val resonance = if (blueEssence != null) {
        progression.essenceResonance(blueEssence)
      } else {
        EssenceResonanceBonuses.compute(0L, 0L, 0L, 0L, 0L, 0L)
      }

      // Active Character Outfit + Rarity + its own Skills / Gear / Equipment + Star Level
      val outfitSpec = progression.activeOutfitSpec()
      val outfitSt = progression.outfitState(outfitSpec.id)
      val outfitRarity = progression.outfitRarity(outfitSpec.id)
      val outfitStarAbove = (outfitSt.starLevel - 1).coerceAtLeast(0)
      val originPowerMult = (if (outfitSpec.isOriginalCharacter) 1.25f else 1.0f) * outfitRarity.statMultiplier
      val originMobilityBonus = if (outfitSpec.isOriginalCharacter) 0.08f else 0f
      val outfitShieldBonus = outfitSpec.baseShieldBonus +
        ((outfitSt.tier - 1) * 12) + ((outfitSt.gearRank - 1) * 8) + (outfitStarAbove * 14)
      val outfitDmgBonus = ((outfitSpec.baseDamageBonus + (outfitSt.skillRank - 1) + (outfitSt.tier - 1) + (outfitStarAbove * 2)) * originPowerMult).roundToInt()
      val outfitMoveBonus = outfitSpec.baseMoveBonus + originMobilityBonus + ((outfitSt.equipmentRank - 1) * 0.01f) + (outfitStarAbove * 0.015f)
      val outfitRateBonus = outfitSpec.baseFireRateBonus + originMobilityBonus + ((outfitSt.skillRank - 1) * 0.015f) + (outfitStarAbove * 0.02f)

      // Operator Character Tier (1..25) & Star Level (1..10★)
      val charTierAbove = (progression.characterTier - 1).coerceAtLeast(0)
      val charStarAbove = (progression.characterStarLevel - 1).coerceAtLeast(0)
      val charStarMult = StarRankMeta.forStars(progression.characterStarLevel).multiplier
      val charTierShield = charTierAbove * 18
      val charStarShield = charStarAbove * 24
      val charTierDmg = charTierAbove * 2

      // Active Area + Temporal Aging Era + Star Level + Story Area Benefits
      val areaSpec = progression.activeAreaSpec()
      val areaSt = progression.areaState()
      val era = areaSt.currentEra
      val areaCycleMult = areaSt.cycleBonusMult
      val areaStarMult = 1f + ((areaSt.starLevel - 1).coerceAtLeast(0) * 0.10f)
      val isMendedConvergence = areaSpec.id == "area_mended_convergence"
      val isCampaignNexus = areaSpec.id == "area_campaign_nexus"
      val storyAreaShield = when {
        isMendedConvergence -> 45
        isCampaignNexus -> 25
        else -> 0
      }
      val storyAreaDmgMult = when {
        isMendedConvergence -> 1.15f
        isCampaignNexus -> 1.10f
        else -> 1.0f
      }
      val storyAreaRegen = when {
        isMendedConvergence -> 4.0f
        isCampaignNexus -> 2.0f
        else -> 0f
      }
      val storyAreaMove = when {
        isMendedConvergence -> 0.10f
        isCampaignNexus -> 0.05f
        else -> 0f
      }

      // Weapon Star Multiplier & Deployment Mode Tier (1..25) / Star (1..15★)
      val wpnStarMult = StarRankMeta.forStars(progression.weaponStar(weapon.id)).multiplier
      val modeTierAbove = (progression.modeTier(activeModeId) - 1).coerceAtLeast(0)
      val modeTierMult = ProgressionCatalog.tierMultiplier(progression.modeTier(activeModeId))
      val modeStarMult = StarRankMeta.forStars(progression.modeStar(activeModeId)).multiplier

      // Perk Cans & Bottles Ranks (14 inspired perks)
      val juggPerkRank = progression.perkRank("perk_juggernog")
      val speedColaRank = progression.perkRank("perk_speed_cola")
      val doubleTapRank = progression.perkRank("perk_double_tap")
      val quickReviveRank = progression.perkRank("perk_quick_revive")
      val staminUpRank = progression.perkRank("perk_stamin_up")
      val electricCherryRank = progression.perkRank("perk_electric_cherry")
      val phdRank = progression.perkRank("perk_phd_flopper")
      val widowsWineRank = progression.perkRank("perk_widows_wine")
      val muleKickRank = progression.perkRank("perk_mule_kick")
      val deadshotRank = progression.perkRank("perk_deadshot_daiquiri")
      val vultureAidRank = progression.perkRank("perk_vulture_aid")
      val elementalPopRank = progression.perkRank("perk_elemental_pop")
      val freeflowFocusRank = progression.perkRank("perk_freeflow_focus")
      val spartanFuryRank = progression.perkRank("perk_spartan_fury")

      // Protection Upgrades (10 inspired & spiritual wards)
      val protArmorRank = progression.protectionRank("prot_armor_weave")
      val protElemRank = progression.protectionRank("prot_elemental_ward")
      val protSiphonRank = progression.protectionRank("prot_aegis_siphon")
      val protParkourRank = progression.protectionRank("prot_cover_fortress")
      val protEmergencyRank = progression.protectionRank("prot_emergency_dome")
      val protTitanRank = progression.protectionRank("prot_titan_guard")
      val protArkhamRank = progression.protectionRank("prot_arkham_freeflow")
      val protControlRank = progression.protectionRank("prot_control_resonance")
      val protHadesRank = progression.protectionRank("prot_hades_defiance")
      val protDoomRank = progression.protectionRank("prot_doom_armor_belch")

      // Colored Blast Core Levels (Blue, Purple, Green, Yellow, Red) — Lv.1 is baseline (+0)
      val blueCoreAbove = (progression.blastCoreLevel(BlastCoreColor.BLUE) - 1).coerceAtLeast(0)
      val purpleCoreAbove = (progression.blastCoreLevel(BlastCoreColor.PURPLE) - 1).coerceAtLeast(0)
      val greenCoreAbove = (progression.blastCoreLevel(BlastCoreColor.GREEN) - 1).coerceAtLeast(0)
      val yellowCoreAbove = (progression.blastCoreLevel(BlastCoreColor.YELLOW) - 1).coerceAtLeast(0)
      val redCoreAbove = (progression.blastCoreLevel(BlastCoreColor.RED) - 1).coerceAtLeast(0)

      // Skill Tree Nodes (All 36 nodes, Tier 1..25 + Star Level 1..10★)
      fun skillPower(id: String): Int {
        val node = progression.skillNodes[id]?.takeIf { it.unlocked } ?: return 0
        return (node.tier * StarRankMeta.forStars(node.starLevel).multiplier).roundToInt().coerceAtLeast(1)
      }
      val skShield1 = skillPower("sk_shield_1")
      val skShield2 = skillPower("sk_shield_2")
      val skDmg1 = skillPower("sk_damage_1")
      val skDmg2 = skillPower("sk_damage_2")
      val skCd = skillPower("sk_cooldown_1")
      val skCd2 = skillPower("sk_cooldown_2")
      val skWonder = skillPower("sk_wonder_1")
      val skProt1 = skillPower("sk_protection_1")
      val skProt2 = skillPower("sk_protection_2")
      val skExplosive = skillPower("sk_explosive_1")
      val skPerkAmp = skillPower("sk_perk_amp_1")
      val skBuffMastery = skillPower("sk_buff_mastery_1")
      val skSandRock = skillPower("sk_sand_rock_1")
      val skSiphon1 = skillPower("sk_siphon_1")

      val skZombiesGobble = skillPower("sk_zombies_gobble")
      val skZombiesDeadbolt = skillPower("sk_zombies_deadbolt")
      val skDivisionIsac = skillPower("sk_division_isac")
      val skInfamousKarmic = skillPower("sk_infamous_karmic")
      val skPrototypeBiomass = skillPower("sk_prototype_biomass")
      val skArkhamFreeflow = skillPower("sk_arkham_freeflow")
      val skArkhamPredator = skillPower("sk_arkham_predator")
      val skGowSpartan = skillPower("sk_gow_spartan")
      val skGowValkyrie = skillPower("sk_gow_valkyrie")
      val skForceTelekinesis = skillPower("sk_force_telekinesis")
      val skSpiderAcuity = skillPower("sk_spider_acuity")
      val skGta4Grit = skillPower("sk_gta4_grit")
      val skSupermanSolar = skillPower("sk_superman_solar")
      val skAbyssDungeon = skillPower("sk_abyss_dungeon")
      val skAbyssBoon = skillPower("sk_abyss_boon")
      val skDoomGlory = skillPower("sk_doom_glory")
      val skDmcStyle = skillPower("sk_dmc_style")
      val skControlAstral = skillPower("sk_control_astral")
      val skRlSketchbook = skillPower("sk_rl_sketchbook")
      val skRlKrita = skillPower("sk_rl_krita_layers")
      val skRlGymCardio = skillPower("sk_rl_gym_cardio")
      val skRlModder = skillPower("sk_rl_modder_tinker")

      val perkAmpMult = 1f + (skPerkAmp * 0.08f) + (skBuffMastery * 0.04f)

      // Gear Bonuses (Level 1..50, Tier 1..25, Star 1..10★, Prestige 0..30)
      val helmet = progression.gearMap[GearSlot.HELMET.id]
      val chest = progression.gearMap[GearSlot.CHEST.id]
      val gloves = progression.gearMap[GearSlot.GLOVES.id]
      val boots = progression.gearMap[GearSlot.BOOTS.id]
      val backRig = progression.gearMap[GearSlot.BACK_RIG.id]

      val chestStarAbove = ((chest?.starLevel ?: 1) - 1).coerceAtLeast(0)
      val bootsStarAbove = ((boots?.starLevel ?: 1) - 1).coerceAtLeast(0)
      val glovesStarAbove = ((gloves?.starLevel ?: 1) - 1).coerceAtLeast(0)
      val helmetStarAbove = ((helmet?.starLevel ?: 1) - 1).coerceAtLeast(0)
      val backRigStarAbove = ((backRig?.starLevel ?: 1) - 1).coerceAtLeast(0)

      val customGearHelmet = progression.equippedCustomGear(GearSlot.HELMET)
      val customGearChest = progression.equippedCustomGear(GearSlot.CHEST)
      val customGearGloves = progression.equippedCustomGear(GearSlot.GLOVES)
      val customGearBoots = progression.equippedCustomGear(GearSlot.BOOTS)
      val customGearBackRig = progression.equippedCustomGear(GearSlot.BACK_RIG)

      val customGearShieldBonus = (customGearHelmet?.bonusShield ?: 0) + (customGearChest?.bonusShield ?: 0) +
        (customGearGloves?.bonusShield ?: 0) + (customGearBoots?.bonusShield ?: 0) + (customGearBackRig?.bonusShield ?: 0)
      val customGearDmgBonus = (customGearHelmet?.bonusDamagePct ?: 0) + (customGearChest?.bonusDamagePct ?: 0) +
        (customGearGloves?.bonusDamagePct ?: 0) + (customGearBoots?.bonusDamagePct ?: 0) + (customGearBackRig?.bonusDamagePct ?: 0)

      val protZombieShieldRank = progression.protectionRank("prot_zombie_aether_shield")
      val protZombieArmorRank = progression.protectionRank("prot_zombie_aether_armor")
      val zombieAetherShieldBonus = (protZombieShieldRank * 35) + (protZombieArmorRank * 45)

      val chestShield = ((chest?.level ?: 1) - 1) * 3 + (((chest?.tier ?: 1) - 1) * 18) + (chestStarAbove * 22) + progression.gearPrestige * 15 + customGearShieldBonus + zombieAetherShieldBonus
      val skillShield = (skShield1 * 25) + (skShield2 * 35) + (skProt1 * 20) +
        (skZombiesDeadbolt * 12) + (skPrototypeBiomass * 20) + (skGowSpartan * 15) +
        (skGta4Grit * 18) + (skAbyssBoon * 25) + (skRlGymCardio * 22)
      val protShield = (protArmorRank * 18) + (protSiphonRank * 25) + (protTitanRank * 40) +
        (protArkhamRank * 20) + (protControlRank * 28) + (protHadesRank * 22) + (protDoomRank * 30) +
        (protZombieShieldRank * 25) + (protZombieArmorRank * 30)

      val juggBonus = perks.sumOf { p ->
        val starExtra = (progression.armoryItemStar(p.id) - 1) * 15
        if (p.id == "perk_juggernaut" || p.name.contains("Juggernaut", ignoreCase = true) || p.name.contains("Aegis", ignoreCase = true)) {
          (p.tier * 40).toInt() + starExtra
        } else {
          (p.tier * 20).toInt() + starExtra
        }
      } + ((juggPerkRank * 45 + spartanFuryRank * 12) * perkAmpMult).roundToInt() +
        protShield + (blueCoreAbove * 15) + ((areaSt.powerGridTier - 1) * 15)

      val barrelBonusDmg = when (wc.barrelId) {
        "heavy_bore" -> 2
        "gta4_sawed_heavy", "prototype_blade_barrel", "superman_solar_bore" -> 3
        "cod_taskforce_barrel", "abyss_nether_barrel" -> 2
        else -> 0
      }
      val muzzleBonusDmg = when (wc.muzzleId) {
        "heavy_compensator", "monolithic_suppressor", "infamous_shock_choke", "prototype_tendril_muzzle" -> 1
        "cod_colossus_suppressor" -> 2
        else -> 0
      }
      val opticBonusDmg = when (wc.opticId) {
        "arkham_detective_optic" -> 2
        "cod_thermal_hybrid" -> 1
        else -> 0
      }
      val underbarrelBonusDmg = when (wc.underbarrelId) {
        "arkham_grapnel_launcher" -> 2
        "superman_krypton_grip" -> 1
        else -> 0
      }
      val laserBonusDmg = when (wc.laserId) {
        "arkham_sonar_laser", "superman_heat_beam_guide" -> 2
        else -> 0
      }
      val stockBonusDmg = if (wc.stockId == "arkham_glide_stock") 1 else 0
      val rearGripBonusDmg = if (wc.rearGripId == "superman_steel_grip") 1 else 0

      val attachmentTotalBonusDmg = barrelBonusDmg + muzzleBonusDmg + opticBonusDmg + underbarrelBonusDmg + laserBonusDmg + stockBonusDmg + rearGripBonusDmg

      val attachmentExtraSpread = (if (wc.barrelId == "spread_choke") 1 else 0) +
        (if (wc.barrelId == "gta4_sawed_heavy") 2 else 0) +
        (if (wc.underbarrelId == "cod_masterkey_shotgun") 2 else 0) +
        (if (wc.magazineId == "extended_mag_2" || wc.magazineId == "cod_60_drum") 1 else 0) +
        (if (wc.magazineId == "gta_drum_extended") 2 else 0)

      val attachmentExtraPierce = (if (wc.barrelId == "prototype_blade_barrel") 2 else 0) +
        (if (wc.barrelId == "arkham_disruptor_barrel" || wc.opticId == "dungeon_abyss_lens" || wc.underbarrelId == "prototype_whip_spool" || wc.rearGripId == "arkham_batarang_grip") 1 else 0)

      val attachmentSpeedMult = 1.0f +
        (if (wc.barrelId == "overclocked_rifling") 0.22f else 0f) +
        (if (wc.barrelId == "cod_taskforce_barrel") 0.45f else 0f) +
        (if (wc.barrelId == "superman_solar_bore") 0.30f else 0f) +
        (if (wc.opticId == "superman_telescopic") 0.40f else 0f) +
        (if (wc.laserId == "cod_tac_laser") 0.15f else 0f) +
        (if (wc.muzzleId == "cod_colossus_suppressor") 0.10f else 0f)

      val attachmentCadenceReduction = (if (wc.magazineId == "superman_crystal_cell") 1.2f else 0f) +
        (if (wc.magazineId == "cod_60_drum" || wc.stockId == "cod_no_stock") 0.6f else 0f) +
        (if (wc.magazineId == "gta_drum_extended") 0.8f else 0f) +
        (if (wc.underbarrelId == "superman_krypton_grip") 0.5f else 0f)

      val attachmentMoveBonus = (if (wc.stockId == "cod_no_stock") 0.08f else 0f) +
        (if (wc.stockId == "superman_redcape_stock") 0.06f else 0f)

      val attachmentShieldBonus = (if (wc.stockId == "prototype_armored_stock") 30 else 0) +
        (if (wc.magazineId == "prototype_biomass_sack") 20 else 0)

      val attachmentCritBonus = (if (wc.opticId == "arkham_detective_optic") 0.35f else 0f) +
        (if (wc.opticId == "cod_thermal_hybrid") 0.25f else 0f) +
        (if (wc.underbarrelId == "abyss_skull_lantern") 0.10f else 0f) +
        (if (wc.laserId == "cod_tac_laser") 0.10f else 0f)

      val wonderCustomDurBonus = if (progression.wonderCustom.amplifierId == "amp_chronos_overdrive") 0.60f else 0f

      val levelShieldBonus = ((playerLvl - 1) / 3).coerceAtMost(240) + playerPrestige * 25
      val rawShield = 100 + juggBonus + levelShieldBonus + pass.bonusShield + chestShield + skillShield +
        outfitShieldBonus + charTierShield + charStarShield + storyAreaShield + attachmentShieldBonus + (modeTierAbove * 14)
      val maxShield = (rawShield * originPowerMult * resonance.shieldMult * areaStarMult * levelMilestoneMult).roundToInt().coerceAtLeast(100)

      val speedPerkCount = perks.sumOf { p ->
        if (p.id == "perk_overdrive" || p.name.contains("Speed", ignoreCase = true) || p.name.contains("Stamina", ignoreCase = true)) {
          p.tier.toInt()
        } else 0
      }
      val matchRules = progression.effectiveMatchRules()
      val bootsMoveBonus = (((boots?.level ?: 1) - 1) * 0.0012f) + ((boots?.tier ?: 1) - 1) * 0.007f + (bootsStarAbove * 0.01f)
      val stockMoveBonus = (if (wc.stockId == "lightweight_skeleton") 0.035f else 0f) + attachmentMoveBonus * 0.45f
      val speedMutatorMult = if (matchRules.doubleSpeed) 1.22f else 1.0f
      val moveBoost = ((1f + speedPerkCount * 0.045f + (perks.size * 0.016f) + (pass.moveSpeedBonus * 0.45f) +
        (skCd * 0.012f) + (skInfamousKarmic * 0.012f) + (skArkhamFreeflow * 0.010f) + (skSpiderAcuity * 0.015f) + (skRlGymCardio * 0.015f) +
        (protParkourRank * 0.012f) + bootsMoveBonus + stockMoveBonus + (outfitMoveBonus * 0.45f) + (storyAreaMove * 0.45f) +
        ((staminUpRank * 0.035f + freeflowFocusRank * 0.015f) * perkAmpMult) + (yellowCoreAbove * 0.015f)) *
        (1f + (resonance.moveSpeedMult - 1f) * 0.42f) * (1f + (era.speedMod - 1f) * 0.55f) * speedMutatorMult)
        .coerceIn(0.85f, 1.80f)

      val magExtraSpread = if (wc.magazineId == "extended_mag_2") 1 else 0
      val multiShot = (1 + upgrades.sumOf { (it.tier / 2).toInt().coerceAtLeast(1) } +
        (weapon.baseSpreadCount - 1) + magExtraSpread + (doubleTapRank / 3) + (muleKickRank / 4)).coerceAtMost(8)

      // Armory Pack Mod Tier 1..60 directly unlocks Pack Tier 1..60!
      val packItem = upgrades.firstOrNull { it.id == "upgrade_packtier" || it.name.contains("Pack", ignoreCase = true) }
      val initialPackTier = when {
        packItem == null -> 1
        else -> packItem.tier.toInt().coerceIn(1, PowerTier.MAX_TIER)
      }

      val cm = progression.collectionCustomMode
      val customModeCdMult = cm.effectiveCooldownMultFor(progression.activeAreaId, progression.customGameMaps)
      val customModeDmgMult = cm.effectiveDamageMultFor(progression.activeAreaId, progression.customGameMaps)
      val clawItem = upgrades.firstOrNull { it.id == "upgrade_claws" || it.name.contains("Claw", ignoreCase = true) || it.name.contains("Melee", ignoreCase = true) }
      val primaryPower = powers.firstOrNull()
      val totalCdHasteLevels = skCd + skCd2 + skDivisionIsac + skForceTelekinesis + skControlAstral + skRlKrita +
        (protEmergencyRank / 2) + (protControlRank / 2) + freeflowFocusRank
      val skillCdMult = ((1f - totalCdHasteLevels * 0.035f) * (1f - resonance.cooldownReductionRatio * 0.45f)).coerceIn(0.20f, 1.0f)
      val powerCdSec = ((primaryPower?.cooldownSec?.toFloat() ?: 6f) * pass.cooldownMultiplier * skillCdMult * customModeCdMult).coerceIn(0.8f, 32f)
      val customBonusDmg = ((primaryPower?.powerValue ?: 180L) / 70L).toInt().coerceIn(2, 24)
      val powerTierBonus = ((primaryPower?.tier ?: 1L) - 1L).toInt()
      val powerStarBonus = primaryPower?.let { (progression.armoryItemStar(it.id) - 1) * 2 } ?: 0
      val powerColor = primaryPower?.accentColorHex?.let { parseHexSafe(it, fallbackAccent) } ?: fallbackAccent

      val primaryConsumable = consumables.firstOrNull()
      val consumableStarBonus = primaryConsumable?.let { (progression.armoryItemStar(it.id) - 1) * 12 } ?: 0
      val cHeal = (45 + ((primaryConsumable?.tier ?: 1L) * 18L) + ((primaryConsumable?.powerValue ?: 100L) / 15L) + consumableStarBonus).toInt().coerceAtMost(550)
      val cCdSec = ((primaryConsumable?.cooldownSec?.toFloat() ?: 12f) * pass.cooldownMultiplier * skillCdMult * customModeCdMult).coerceIn(2.0f, 35f)

      val levelDmgBonus = ((wpnLevel - 1) / 3) + (wpnPrestige * 2)
      val skillDmgBonus = (skDmg1 * 2) + (skDmg2 * 3) + (skExplosive * 2) + (skSandRock * 2) +
        (skInfamousKarmic * 2) + (skGowSpartan * 3) + (skGta4Grit * 2) + (skSupermanSolar * 2) + (skRlSketchbook * 2) +
        outfitDmgBonus + charTierDmg + customGearDmgBonus + ((doubleTapRank * 2 + muleKickRank * 2 + elementalPopRank * 2) * perkAmpMult).roundToInt() + (redCoreAbove * 2)
      val rawTotalWpnDmg = ((weapon.baseDamage - 1).coerceAtLeast(0) + attachmentTotalBonusDmg +
        levelDmgBonus + skillDmgBonus) * originPowerMult * wpnTierMult * wpnStarMult * charStarMult * modeTierMult * modeStarMult * resonance.damageMult * era.damageMod * areaCycleMult * areaStarMult * storyAreaDmgMult * levelMilestoneMult * customModeDmgMult

      val glovesRateBonus = ((gloves?.level ?: 1) - 1) * 0.04f + ((gloves?.tier ?: 1) - 1) * 0.25f + (glovesStarAbove * 0.25f)
      val levelCadenceReduction = (((wpnLevel - 1) * 0.08f) + glovesRateBonus).coerceAtMost(4.5f)
      val mutatorRateMult = (if (matchRules.doubleSpeed) 1.75f else 1.0f) * (if (matchRules.infiniteAmmo) 1.25f else 1.0f)
      val skillRateMult = (skCd2 * 0.04f) + (skZombiesDeadbolt * 0.04f) + (skDoomGlory * 0.04f) + (skDmcStyle * 0.06f) + (skRlModder * 0.05f)
      val totalRateMult = (pass.fireRateMultiplier + outfitRateBonus + skillRateMult +
        ((speedColaRank * 0.12f + muleKickRank * 0.04f) * perkAmpMult) + (yellowCoreAbove * 0.06f)) * resonance.fireRateMult * mutatorRateMult
      val rawCadence = (weapon.baseCadenceTicks - speedPerkCount * 0.9f - levelCadenceReduction - attachmentCadenceReduction) / totalRateMult.coerceAtLeast(1f)
      val fireCadence = rawCadence.coerceIn(1.8f, 15.0f)

      val wonderDropSkillMult = (1f + skWonder * 0.30f + skZombiesGobble * 0.18f + skAbyssDungeon * 0.06f +
        ((areaSt.lootRichnessTier - 1) * 0.15f) + resonance.lootLuckBonus) *
        progression.clan.wonderPerkMultiplier * (if (matchRules.wonderSpawnBoost) 2.2f else 1.0f)
      val wonderDurSkillMult = 1f + skWonder * 0.15f + skControlAstral * 0.12f +
        (((backRig?.level ?: 1) - 1) * 0.01f) + ((backRig?.tier ?: 1) - 1) * 0.08f + (backRigStarAbove * 0.10f) + (purpleCoreAbove * 0.18f) + wonderCustomDurBonus
      val critDmgGearBonus = 1f + (((helmet?.level ?: 1) - 1) * 0.02f) + ((helmet?.tier ?: 1) - 1) * 0.12f + (helmetStarAbove * 0.14f) +
        (redCoreAbove * 0.12f) + attachmentCritBonus + (deadshotRank * 0.12f * perkAmpMult) +
        (skArkhamFreeflow * 0.08f) + (skDmcStyle * 0.05f) + (skRlKrita * 0.05f)
      val vacRadius = (progression.vacuumBot.vacuumRadius + greenCoreAbove * 0.018f + skRlModder * 0.01f).coerceAtMost(0.95f)
      val trapBonus = (electricCherryRank * 3) + (phdRank * 3) + (elementalPopRank * 3) + (blueCoreAbove * 2) +
        ((areaSt.trapDensityTier - 1) * 2) + skArkhamPredator * 2 + skRlModder * 2
      val killSiphonBonus = (skSiphon1 * 2) + (skProt2) + (skPrototypeBiomass * 2) + (skDoomGlory * 2) +
        (widowsWineRank) + (spartanFuryRank * 2) + (protSiphonRank * 2) + (protDoomRank * 2)
      val essenceBonusMult = 1f + (vultureAidRank * 0.06f * perkAmpMult) + (skZombiesGobble * 0.05f) + (skRlSketchbook * 0.05f)
      val skillDamageReductionRatio = ((skProt1 * 0.03f) + (skProt2 * 0.03f) + (skGowValkyrie * 0.025f) +
        (skSpiderAcuity * 0.02f) + (skAbyssBoon * 0.025f) + (protArmorRank * 0.025f) +
        (protElemRank * 0.02f) + (protParkourRank * 0.02f) + (protTitanRank * 0.02f) + (protArkhamRank * 0.025f)).coerceIn(0f, 0.75f)

      val weaponBulletColor = if (wc.equippedWeaponId == weapon.id && wc.tracerColorHex != 0L) {
        Color(wc.tracerColorHex)
      } else {
        Color(weapon.defaultTracerHex)
      }

      val weaponBonusDmg = rawTotalWpnDmg.roundToInt().coerceAtLeast(1)
      val bonusDamageFactor = ((weaponBonusDmg - 1).coerceAtLeast(0) * 0.16f)
      val bonusPackFactor = ((initialPackTier - 1).coerceAtLeast(0) * 0.25f)
      val bonusMultiShotFactor = ((multiShot - 1).coerceAtLeast(0) * 0.16f)
      val bonusShieldFactor = (((maxShield - 100).coerceAtLeast(0)) / 90f) * 0.14f
      val bonusResonanceFactor = ((resonance.damageMult - 1f).coerceAtLeast(0f) + (resonance.shieldMult - 1f).coerceAtLeast(0f) + (resonance.fireRateMult - 1f).coerceAtLeast(0f)) * 0.40f
      val bonusPowerLightFactor = ((powerLight.powerLevel - 300).coerceAtLeast(0) / 140f) * 0.18f
      val bonusRarityMilestoneFactor = ((outfitRarity.statMultiplier - 1f).coerceAtLeast(0f) * 0.35f) + ((levelMilestoneMult - 1f).coerceAtLeast(0f) * 0.45f) + ((critDmgGearBonus - 1f).coerceAtLeast(0f) * 0.35f) + ((wonderDropSkillMult - 1f).coerceAtLeast(0f) * 0.15f)
      val computedBonusHealthScale = (1.0f + bonusDamageFactor + bonusPackFactor + bonusMultiShotFactor + bonusShieldFactor + bonusResonanceFactor + bonusPowerLightFactor + bonusRarityMilestoneFactor)
        .coerceIn(1.0f, 32.0f)

      val weaponEd = progression.specialEdition("weapon:${weapon.id}")
      val outfitEd = progression.specialEdition("outfit:${outfitSpec.id}")
      val mc = progression.meleeCustom
      val activeMeleeSpec = ProgressionCatalog.meleeById(mc.equippedMeleeId)
      val meleeTierVal = progression.meleeTier(activeMeleeSpec.id)
      val meleeStarVal = progression.meleeStar(activeMeleeSpec.id)
      val meleeEd = progression.specialEdition("melee:${activeMeleeSpec.id}")
      val ac = progression.abilityCustom
      val activePowerKeyId = primaryPower?.id ?: ac.equippedPowerId
      val abilityEd = progression.specialEdition("ability:$activePowerKeyId")

      var gearEdDmgBonus = 0f
      var gearEdShieldBonus = 0f
      var gearEdHasteBonus = 0f
      var gearCustomFlatShield = 0
      var gearCustomFlatDmg = 0
      var gearCustomHaste = 0f
      var gearCustomMove = 0f
      var gearCustomSiphon = 0
      var gearCustomDr = 0f
      GearSlot.entries.forEach { slot ->
        val slotEd = progression.specialEdition("gear:${slot.id}")
        gearEdDmgBonus += (slotEd.damageMult - 1f) * 0.25f
        gearEdShieldBonus += (slotEd.shieldMult - 1f) * 0.35f
        gearEdHasteBonus += (slotEd.speedOrHasteMult - 1f) * 0.20f
        val gc = progression.gearCustomization(slot)
        when (gc.alloyId) {
          "titanium" -> gearCustomFlatShield += 18
          "promethium" -> gearCustomFlatDmg += 2
          "blacklight" -> gearCustomSiphon += 1
          "chronosteel" -> gearCustomHaste += 0.04f
          "tectonic" -> { gearCustomFlatShield += 12; gearCustomFlatDmg += 1 }
        }
        when (gc.focusId) {
          "haste" -> gearCustomHaste += 0.05f
          "fortress" -> gearCustomDr += 0.03f
          "lethality" -> gearCustomFlatDmg += 2
          "velocity" -> gearCustomMove += 0.03f
        }
      }
      val activeVehicle = equipped.firstOrNull { it.category == "vehicle" }
      val vehicleEd = activeVehicle?.let { progression.specialEdition("vehicle:${it.id}") }
      val vacBotEd = progression.specialEdition("companion:vacuum_bot")
      val ghostEd = progression.specialEdition("companion:robot_ghost")
      val petsEd = progression.specialEdition("companion:cats_dogs")

      val totalSpecialDmgMult = weaponEd.damageMult *
        (1f + (outfitEd.damageMult - 1f) * 0.5f) *
        (1f + gearEdDmgBonus) *
        (vehicleEd?.let { 1f + (it.damageMult - 1f) * 0.4f } ?: 1f)
      val totalSpecialShieldMult = outfitEd.shieldMult *
        (1f + gearEdShieldBonus) *
        (1f + (ghostEd.shieldMult - 1f) * 0.4f + (petsEd.shieldMult - 1f) * 0.4f) *
        (vehicleEd?.let { 1f + (it.shieldMult - 1f) * 0.35f } ?: 1f)
      val totalSpecialRateMult = weaponEd.speedOrHasteMult *
        (1f + (outfitEd.speedOrHasteMult - 1f) * 0.35f) *
        (1f + gearEdHasteBonus)

      val abilityAmpDmgMult = when (ac.amplifierModId) {
        "ability_amp_supernova" -> 1.45f
        "ability_amp_twin_pulse" -> 1.25f
        "ability_amp_vampiric" -> 1.15f
        "ability_amp_cataclysm" -> 1.60f
        else -> 1.0f
      }
      val abilityAmpRadiusMult = if (ac.amplifierModId == "ability_amp_supernova") 1.35f else 1.0f
      val abilityCoreCdMult = when (ac.cooldownCoreId) {
        "ability_cd_chronos" -> 0.72f
        "ability_cd_kinetic_feed" -> 0.82f
        else -> 1.0f
      }
      val abilityCoreDmgMult = if (ac.cooldownCoreId == "ability_cd_aether_battery") 1.25f else 1.0f
      val abilityMoveBonus = if (ac.cooldownCoreId == "ability_cd_kinetic_feed") 0.10f else 0f

      val resolvedPowerColor = if (ac.abilityColorHex != 0L && ac.abilityColorHex != 0xFFB388FFL) {
        Color(ac.abilityColorHex)
      } else if (abilityEd.id != "standard") {
        Color(abilityEd.accentHex)
      } else {
        powerColor
      }

      val resolvedWeaponColor = if (weaponEd.id != "standard" && wc.tracerColorHex == weapon.defaultTracerHex) {
        Color(weaponEd.accentHex)
      } else {
        weaponBulletColor
      }

      val effectiveMaxShield = (maxShield * totalSpecialShieldMult + gearCustomFlatShield).roundToInt().coerceAtLeast(100)
      val effectiveMoveBoost = (moveBoost + gearCustomMove + abilityMoveBonus).coerceIn(0.85f, 1.95f)
      val effectiveWpnBonusDmg = ((weaponBonusDmg + gearCustomFlatDmg) * totalSpecialDmgMult).roundToInt().coerceAtLeast(1)
      val effectiveFireCadence = (fireCadence / totalSpecialRateMult.coerceAtLeast(0.75f)).coerceIn(1.5f, 15.0f)
      val effectivePowerCdSec = ((powerCdSec * abilityCoreCdMult / abilityEd.speedOrHasteMult.coerceAtLeast(0.75f)) * (1f - (gearCustomHaste + gearEdHasteBonus).coerceAtMost(0.40f))).coerceIn(0.6f, 32f)
      val effectiveVacRadius = (vacRadius * vacBotEd.speedOrHasteMult).coerceAtMost(1.25f)

      val perkRegenStarBonus = perks.sumOf { (progression.armoryItemStar(it.id) - 1) * 0.5 }.toFloat()
      val skillRegenBonus = (skShield2 * 1.0f) + (skSiphon1 * 1.2f) + (skDivisionIsac * 0.8f) + (skGowValkyrie * 1.0f) + (skAbyssDungeon * 1.5f)
      val protRegenBonus = (protSiphonRank * 0.8f) + (protEmergencyRank * 1.5f) + (protHadesRank * 1.2f)
      return ArenaLoadoutStats(
        maxShield = effectiveMaxShield,
        moveBoost = effectiveMoveBoost,
        multiShot = multiShot,
        initialPackTier = initialPackTier,
        hasClawEdge = clawItem != null || outfitSpec.id.startsWith("prototype") || activeMeleeSpec.archetypeTag == "claws",
        clawTier = (clawItem?.tier?.toInt() ?: 1) + ((gloves?.level ?: 1) / 10) + (clawItem?.let { progression.armoryItemStar(it.id) - 1 } ?: 0),
        powerCooldownTicks = effectivePowerCdSec * 60f,
        activePowerId = primaryPower?.id ?: ac.equippedPowerId,
        activePowerName = primaryPower?.name?.uppercase() ?: "MULTIVERSE SURGE",
        activePowerColor = resolvedPowerColor,
        activePowerRadius = ((0.28f + powerTierBonus * 0.03f) * abilityAmpRadiusMult).coerceAtMost(0.75f),
        activePowerDamage = ((customBonusDmg + powerTierBonus + powerStarBonus + outfitDmgBonus + charTierDmg) * charStarMult * resonance.damageMult * levelMilestoneMult * customModeDmgMult * abilityAmpDmgMult * abilityCoreDmgMult * abilityEd.damageMult).roundToInt().coerceAtLeast(2),
        hasTendrilPower = powers.any { it.id == "power_tendril" || it.name.contains("Tendril", ignoreCase = true) || it.name.contains("Bio", ignoreCase = true) } || ac.equippedPowerId == "power_tendril" || ac.auraShapeId == "aura_tendril_web",
        hasRepulsePower = powers.any { it.id == "power_repulse" || it.name.contains("Repulse", ignoreCase = true) || it.name.contains("Force", ignoreCase = true) } || ac.equippedPowerId == "power_repulse" || ac.auraShapeId == "aura_nova_bolts",
        hasChevronPower = powers.any { it.id == "power_chevron" || it.name.contains("Chevron", ignoreCase = true) || it.name.contains("Chrono", ignoreCase = true) || it.name.contains("Stasis", ignoreCase = true) } || ac.equippedPowerId == "power_chevron",
        passiveRegenPerSec = (1.5f + perks.size * 1.0f + perkRegenStarBonus + skillRegenBonus + protRegenBonus + ((chest?.tier ?: 1) - 1) * 0.4f +
          (quickReviveRank * 2.0f * perkAmpMult) + (greenCoreAbove * 1.2f) + resonance.regenBonusPerSec + storyAreaRegen) * petsEd.shieldMult,
        consumableHeal = cHeal,
        consumableCooldownTicks = cCdSec * 60f,
        fireCadenceTicks = effectiveFireCadence,
        activePerksSummary = perks.take(2).joinToString(" • ") { it.name.substringBefore(" ") }
          .ifBlank { outfitSpec.nameWithVersion },
        weaponSpec = weapon,
        weaponLevel = wpnLevel,
        weaponTier = wpnTier,
        weaponTierMultiplier = wpnTierMult,
        weaponBonusDamage = effectiveWpnBonusDmg,
        weaponExtraSpread = attachmentExtraSpread,
        weaponExtraPierce = weapon.basePierce + attachmentExtraPierce + ((wpnLevel - 1) / 6) + (skDmg2 / 2) + (skArkhamPredator / 4) + ((wpnTier - 1) / 3) + (if (matchRules.infiniteAmmo) 1 else 0),
        projectileSpeed = weapon.baseProjectileSpeed * attachmentSpeedMult * (1f + ((wpnLevel - 1) * 0.008f).coerceAtMost(0.35f) + (skSupermanSolar * 0.02f)),
        tracerColor = resolvedWeaponColor,
        ammoModId = wc.ammoModId,
        playerLevel = playerLvl,
        activePassVersion = pass,
        wonderDropSkillMult = wonderDropSkillMult,
        wonderDurSkillMult = wonderDurSkillMult,
        critDamageGearBonus = critDmgGearBonus,
        skillDashCdMult = (skillCdMult * (1f - (gearCustomHaste + gearEdHasteBonus).coerceAtMost(0.40f))).coerceIn(0.18f, 1.0f),
        resonance = resonance,
        trapDamageBonus = trapBonus,
        vacuumRadius = effectiveVacRadius,
        powerLevel = powerLight.powerLevel,
        lightLevel = powerLight.lightLevel,
        powerLightLabel = powerLight.tierLabel,
        difficultyTier = difficultyTier,
        characterRarity = outfitRarity,
        levelMilestoneMult = levelMilestoneMult,
        playerBonusHealthScale = computedBonusHealthScale,
        killSiphonBonus = killSiphonBonus + gearCustomSiphon,
        essenceBonusMult = essenceBonusMult,
        skillDamageReductionRatio = (skillDamageReductionRatio + gearCustomDr).coerceIn(0f, 0.80f),
        canSpiritHeal = progression.canHealWithThoughtAndSpirit(),
        spiritHealAmount = progression.thoughtSpiritHealAmount(powerLight.powerLevel),
        magicDamageMult = (1f + ((progression.magicState.magicTier - 1).coerceAtLeast(0) * 0.08f) +
          (if (progression.magicState.overchargeDifficultyEnabled) (progression.magicState.difficultyScalingFactor - 1f).coerceAtLeast(0f) * 0.5f else 0f)) * abilityCoreDmgMult,
        magicCooldownMult = (1f - ((progression.magicState.magicTier - 1).coerceAtLeast(0) * 0.015f)).coerceIn(0.45f, 1.0f) * abilityCoreCdMult,
        crystalLuckPct = progression.crystalTotalLuckPct(),
        meleeSpec = activeMeleeSpec,
        meleeCustom = mc,
        meleeTier = meleeTierVal,
        meleeStar = meleeStarVal,
        meleeSpecialEdition = meleeEd,
        abilityCustom = ac,
        abilitySpecialEdition = abilityEd,
        weaponSpecialEdition = weaponEd,
        outfitSpecialEdition = outfitEd,
      )
    }
  }
}

fun calculateMatchXpRequired(level: Int): Long {
  val l = level.coerceAtLeast(1).toLong()
  return 650L + ((l - 1L) * 450L) + ((l - 1L) * (l - 1L) * 125L) + ((l - 1L) * (l - 1L) * (l - 1L) * 8L)
}

data class HudPerkBadgeSpec(
  val id: String,
  val name: String,
  val shortTag: String,
  val isBottle: Boolean,
  val color: Color,
  val rank: Int,
  val summary: String,
)

@Stable
class ArenaSimState(
  val world: UniverseWorld,
  val modeId: String,
  loadout: ArenaLoadoutStats,
  val hasConsumableEquipped: Boolean = false,
  initialSettings: AppSettings = AppSettings(),
  val progression: OperatorProgressionState = OperatorProgressionState(),
  val armoryItems: List<ArmoryItem> = emptyList(),
  val initialBlueEssence: Long = 1000L,
  val consolePresetId: String = "universal_web",
) {
  var loadout: ArenaLoadoutStats = loadout
  var liveSettings: AppSettings = initialSettings
  val collectionLaunch: com.example.data.model.ResolvedGameLaunchConfig =
    com.example.data.model.GameCollectionConsoleCatalog.resolveLaunchConfig(
      worldId = world.id,
      requestedConsoleId = progression.preferredConsoleForWorld(world.id, consolePresetId),
      progression = progression,
    )
  private var collectionPassiveAccum = 0f

  // High-frequency Canvas state (read ONLY inside Canvas drawScope / simulation loop)
  var renderNonce by mutableLongStateOf(0L)
  var playerX = ARENA_CENTER
  var playerY = ARENA_CENTER
  var isUnderground by mutableStateOf(false)
  var isOnRooftop by mutableStateOf(false)
  var rooftopBuildingId by mutableStateOf<String?>(null)
  var isOnSkyPlatform by mutableStateOf(false)
  var skyPlatformId by mutableStateOf<String?>(null)
  var isClimbing by mutableStateOf(false)
  var climbAnimTicks by mutableFloatStateOf(0f)

  // Vertical mobility (Normal Jump, Free Flight, Glide) & Spiritual Form physics
  var jumpOffsetZ by mutableFloatStateOf(0f)
  var playerVelZ by mutableFloatStateOf(0f)
  var isGrounded by mutableStateOf(true)
  var isFlying by mutableStateOf(false)
  var isGliding by mutableStateOf(false)
  var flyVerticalInput by mutableFloatStateOf(0f)
  var flyTargetZ by mutableFloatStateOf(0.52f)
  var isSpiritForm by mutableStateOf(false)
  var spiritFormTicks by mutableFloatStateOf(0f)
  var spiritFormCd by mutableFloatStateOf(0f)
  var spiritPhaseTicks by mutableFloatStateOf(0f)
  var spiritStrikeCd by mutableFloatStateOf(0f)
  private var spiritManaRegenAccum = 0f
  private var ugGarrisonLastWave = 0L
  private var skyGarrisonLastWave = 0L

  val baseGroundZ: Float
    get() = when {
      isOnSkyPlatform -> 0.95f
      isOnRooftop -> 0.38f
      isUnderground -> -0.65f
      else -> terrainElevationAt(playerX, playerY)
    }

  val playerZ: Float
    get() = (baseGroundZ + jumpOffsetZ).coerceAtLeast(if (isUnderground) -0.65f else terrainElevationAt(playerX, playerY))

  fun terrainElevationAt(x: Float, y: Float): Float {
    val dx = x - 12f
    val dy = y - 12f
    val distFromCenter = sqrt(dx * dx + dy * dy)
    return when {
      distFromCenter in 3.5f..6.5f -> -0.45f // Crater / sunken plaza
      x in 9.0f..15.0f && y in 2.0f..4.0f -> -0.6f // Trench
      x in 2.0f..4.0f && y in 9.0f..15.0f -> -0.5f // Trench
      else -> 0.0f
    }
  }

  fun isCoordOnRooftop(x: Float, y: Float): ArenaBuilding? {
    return buildings.firstOrNull { b ->
      x in (b.x - 0.24f)..(b.x + b.width + 0.24f) &&
        y in (b.y - 0.24f)..(b.y + b.height + 0.24f)
    }
  }

  fun surfaceFloorBeneathPlayerZ(x: Float, y: Float, maxCeilingZ: Float = Float.MAX_VALUE): Float {
    if (isUnderground) return -0.65f
    var floorZ = terrainElevationAt(x, y)
    if (maxCeilingZ >= 0.36f && isCoordOnRooftop(x, y) != null) {
      floorZ = maxOf(floorZ, 0.38f)
    }
    if (maxCeilingZ >= 0.93f && isCoordOnSkyPlatform(x, y) != null) {
      floorZ = maxOf(floorZ, 0.95f)
    }
    return floorZ
  }
  var playerVelX = 0f
  var playerVelY = 0f
  var dashVelX = 0f
  var dashVelY = 0f
  var camX = ARENA_CENTER - 0.5f
  var camY = ARENA_CENTER - 0.5f
  var aimX = 1f
  var aimY = 0f
  var joyDx = 0f
  var joyDy = 0f
  var rightLookX = 0f
  var rightLookY = 0f
  var touchAimActive = false
  var touchAimX = ARENA_CENTER
  var touchAimY = ARENA_CENTER
  var progressionReported = false
    private set

  fun markProgressionReported(): Boolean {
    if (progressionReported) return false
    progressionReported = true
    return true
  }

  // Vacuum Bot live drone coordinates & charge
  var vacuumBotX = ARENA_CENTER + 0.055f
  var vacuumBotY = ARENA_CENTER - 0.055f
  var vacuumChargeFloat = 0f

  // Destiny Floating Robot Ghost live companion coordinates
  var robotGhostX = ARENA_CENTER - 0.055f
  var robotGhostY = ARENA_CENTER - 0.055f

  var elapsedTicks = 0L
  var simTimeTicks = 0.0
  private var elapsedTickFract = 0f
  var frameTick = 0f
  var botAnimFrame = 0f
  private var manaHudAccum = 0f
  private var orbitalBladeDamageAccum = 0f
  private var baseRaidDamageAccum = 0f
  var fireAutoTicker = 0f
  var powerCd = 0f
  var consumableCd = 0f
  var interactCd = 0f
  var lethalCd = 0f
  var tacticalCd = 0f
  var dashCd = 0f
  var meleeCd = 0f
  var dashInvulnTicks = 0f
  var overdriveTicks = 0f
  var stasisTicks = 0f
  var doubleEssenceTicks = 0f
  var instaKillTicks = 0f
  var damageFlashTicks = 0f
  var playerBurnTicks = 0f
  var playerCryoSlowTicks = 0f
  var playerStatusAccum = 0f
  var pulseRingRadius = 0f
  var brRingRadius = 4.2f
  var exfilHoldTicks = 0f
  var calloutTicks = 0f
  var regenAccum = 0f
  var brDamageAccum = 0f
  var meleeDamageAccum = 0f
  var hazardTickAccum = 0f
  var frontierSpawnAccum = 0f
  var enteredOuterFrontierOnce = false
  var lastBorderWarnTick = -600L
  var activeWonderWeapon: WonderWeaponKind? = null
  var wonderWeaponTicks = 0f
  var playerShotCounter = 0
  private var dynamicEventTicksLeft = 0f
  private var dynamicEventCooldownTicks = 180f
  private var dynamicEventAuxAccum = 0f

  fun animRad(ratePerTick: Float, offset: Float = 0f): Float {
    val tau = 2.0 * PI
    val raw = (simTimeTicks * ratePerTick.toDouble() + offset.toDouble()) % tau
    return (if (raw < 0.0) raw + tau else raw).toFloat()
  }

  fun animCycle01(ratePerTick: Float, offset: Float = 0f): Float {
    val raw = (simTimeTicks * ratePerTick.toDouble() + offset.toDouble()) % 1.0
    return (if (raw < 0.0) raw + 1.0 else raw).toFloat()
  }

  private fun isCoordInSolidWallBand(coord: Float, otherCoord: Float, bandHalf: Float = 0.12f): Boolean {
    if (isOpenGateway(otherCoord)) return false
    return kotlin.math.abs(coord - 8.0f) < bandHalf || kotlin.math.abs(coord - 16.0f) < bandHalf
  }

  fun currentLayerZ(): Float = when {
    isUnderground -> -0.65f
    isOnSkyPlatform || playerZ > 0.55f -> 0.95f
    else -> 0f
  }

  fun isOnCurrentLayer(entityZ: Float): Boolean = when {
    isUnderground -> entityZ < -0.25f
    isOnSkyPlatform || playerZ > 0.55f -> entityZ > 0.55f
    else -> entityZ > -0.25f && entityZ <= 0.55f
  }

  fun isSameCombatLayer(zA: Float, zB: Float): Boolean = kotlin.math.abs(zA - zB) < 0.45f

  fun isCoordInWaterZone(x: Float, y: Float, pad: Float = 0.08f): Boolean {
    for (i in 0 until waterZones.size) {
      val wz = waterZones.getOrNull(i) ?: continue
      val dx = (x - wz.x) / (wz.rx + pad).coerceAtLeast(0.12f)
      val dy = (y - wz.y) / (wz.ry + pad).coerceAtLeast(0.12f)
      if (dx * dx + dy * dy <= 1.0f) return true
    }
    return false
  }

  fun isCoordNearObstacleOrPortal(x: Float, y: Float, pad: Float = 0.08f): Boolean {
    if (isCoordInWaterZone(x, y, pad)) return true
    for (i in 0 until undergroundPortals.size) {
      val ug = undergroundPortals.getOrNull(i) ?: continue
      val r = ug.triggerRadius + pad
      if ((x - ug.x) * (x - ug.x) + (y - ug.y) * (y - ug.y) <= r * r) return true
    }
    for (i in 0 until skyLadders.size) {
      val sl = skyLadders.getOrNull(i) ?: continue
      if ((x - sl.x) * (x - sl.x) + (y - sl.y) * (y - sl.y) <= 0.24f * 0.24f) return true
    }
    for (i in 0 until restCamps.size) {
      val rc = restCamps.getOrNull(i) ?: continue
      val r = rc.radius + pad
      if ((x - rc.x) * (x - rc.x) + (y - rc.y) * (y - rc.y) <= r * r) return true
    }
    return false
  }

  private fun isPointInAnyBuilding(x: Float, y: Float, pad: Float = 0.06f): Boolean {
    for (i in 0 until buildings.size) {
      val b = buildings.getOrNull(i) ?: continue
      if (x in (b.x - pad)..(b.x + b.width + pad) && y in (b.y - pad)..(b.y + b.height + pad)) {
        return true
      }
    }
    return false
  }

  fun findSafeSkySpawnCoords(
    minDistFromPlayer: Float = 0.55f,
    preferredPlatformId: String? = null,
  ): Pair<Float, Float> {
    val decks = skyPlatforms.filter { !it.isBridge && (preferredPlatformId == null || it.id == preferredPlatformId) }
      .ifEmpty { skyPlatforms.filter { !it.isBridge } }
    if (decks.isEmpty()) return Pair(ARENA_CENTER, ARENA_CENTER - 0.8f)
    val minDistSq = minDistFromPlayer * minDistFromPlayer
    for (attempt in 0 until 24) {
      val sp = decks[attempt % decks.size]
      val cx = (sp.x + 0.35f + Random.nextFloat() * (sp.width - 0.70f).coerceAtLeast(0.4f))
        .coerceIn(sp.x + 0.25f, sp.x + sp.width - 0.25f)
      val cy = (sp.y + 0.35f + Random.nextFloat() * (sp.height - 0.70f).coerceAtLeast(0.4f))
        .coerceIn(sp.y + 0.25f, sp.y + sp.height - 0.25f)
      val dx = cx - playerX
      val dy = cy - playerY
      if (dx * dx + dy * dy >= minDistSq) return Pair(cx, cy)
    }
    val sp = decks.maxByOrNull {
      val mx = it.x + it.width * 0.5f
      val my = it.y + it.height * 0.5f
      (mx - playerX) * (mx - playerX) + (my - playerY) * (my - playerY)
    } ?: decks.first()
    return Pair((sp.x + sp.width * 0.5f), (sp.y + sp.height * 0.5f))
  }

  fun findSafeUndergroundSpawnCoords(minDistFromPlayer: Float = 0.60f): Pair<Float, Float> {
    val chamberBoxes = listOf(
      floatArrayOf(9.8f, 14.2f, 9.8f, 14.2f),   // Central Bank & Batcomputer Vault
      floatArrayOf(10.0f, 14.0f, 2.0f, 4.6f),   // North Blackgate Sub-Crypt
      floatArrayOf(10.0f, 14.0f, 19.4f, 22.0f), // South Doomsday Reactor Wing
      floatArrayOf(2.0f, 4.6f, 10.0f, 14.0f),   // West Empire Subway Wing
      floatArrayOf(19.4f, 22.0f, 10.0f, 14.0f), // East Gentek Water-Hive Lab
      floatArrayOf(11.1f, 12.9f, 5.0f, 9.2f),   // N corridor
      floatArrayOf(11.1f, 12.9f, 14.8f, 19.0f), // S corridor
      floatArrayOf(5.0f, 9.2f, 11.1f, 12.9f),   // W corridor
      floatArrayOf(14.8f, 19.0f, 11.1f, 12.9f), // E corridor
    )
    val minDistSq = minDistFromPlayer * minDistFromPlayer
    for (attempt in 0 until 28) {
      val box = chamberBoxes[attempt % chamberBoxes.size]
      val cx = box[0] + Random.nextFloat() * (box[1] - box[0]).coerceAtLeast(0.4f)
      val cy = box[2] + Random.nextFloat() * (box[3] - box[2]).coerceAtLeast(0.4f)
      val dx = cx - playerX
      val dy = cy - playerY
      if (dx * dx + dy * dy >= minDistSq) return Pair(cx, cy)
    }
    val fallback = chamberBoxes.maxByOrNull { box ->
      val mx = (box[0] + box[1]) * 0.5f
      val my = (box[2] + box[3]) * 0.5f
      (mx - playerX) * (mx - playerX) + (my - playerY) * (my - playerY)
    } ?: chamberBoxes.first()
    return Pair((fallback[0] + fallback[1]) * 0.5f, (fallback[2] + fallback[3]) * 0.5f)
  }

  fun findSafeSpawnCoords(
    minDistFromPlayer: Float,
    maxDistFromPlayer: Float = (minDistFromPlayer + 0.65f),
    margin: Float = 0.32f,
    preferredAngle: Float? = null,
    avoidBuildings: Boolean = true,
  ): Pair<Float, Float> {
    if (isOnSkyPlatform) {
      return findSafeSkySpawnCoords(minDistFromPlayer.coerceAtLeast(0.45f))
    }
    if (isUnderground) {
      return findSafeUndergroundSpawnCoords(minDistFromPlayer.coerceAtLeast(0.55f))
    }
    val lo = margin.coerceIn(0.24f, 2.0f)
    val hi = (ARENA_WORLD_SIZE - lo).coerceAtLeast(lo + 1.0f)
    val minDistSq = minDistFromPlayer * minDistFromPlayer
    val baseAng = preferredAngle ?: (Random.nextFloat() * 2f * PI.toFloat())
    val span = (maxDistFromPlayer - minDistFromPlayer).coerceAtLeast(0.05f)

    // Pass 1: respect minimum distance, open space outside divider walls, buildings, water zones, and portals
    for (attempt in 0 until 24) {
      val sign = if (attempt % 2 == 0) 1f else -1f
      val step = ((attempt + 1) / 2) * (PI.toFloat() / 12f)
      val ang = baseAng + sign * step
      val r = minDistFromPlayer + Random.nextFloat() * span
      val cx = (playerX + cos(ang) * r).coerceIn(lo, hi)
      val cy = (playerY + sin(ang) * r).coerceIn(lo, hi)
      val dx = cx - playerX
      val dy = cy - playerY
      if (dx * dx + dy * dy < minDistSq) continue
      if (isCoordInSolidWallBand(cx, cy, 0.14f) || isCoordInSolidWallBand(cy, cx, 0.14f)) continue
      if (avoidBuildings && isPointInAnyBuilding(cx, cy, 0.08f)) continue
      if (isCoordNearObstacleOrPortal(cx, cy, 0.06f)) continue
      return Pair(cx, cy)
    }

    // Pass 2: allow outer water fringe if boxed in, still avoiding solid wall bands & buildings when requested
    for (attempt in 0 until 18) {
      val ang = baseAng + attempt * (2f * PI.toFloat() / 18f)
      val r = minDistFromPlayer + 0.18f + (attempt % 3) * 0.22f
      val cx = (playerX + cos(ang) * r).coerceIn(lo, hi)
      val cy = (playerY + sin(ang) * r).coerceIn(lo, hi)
      val dx = cx - playerX
      val dy = cy - playerY
      if (dx * dx + dy * dy < minDistSq) continue
      if (isCoordInSolidWallBand(cx, cy, 0.14f) || isCoordInSolidWallBand(cy, cx, 0.14f)) continue
      if (avoidBuildings && isPointInAnyBuilding(cx, cy, 0.04f)) continue
      return Pair(cx, cy)
    }

    // Pass 3: sweep from vector toward arena interior while keeping clear of divider walls and player
    val toCenterAng = atan2(ARENA_CENTER - playerY, ARENA_CENTER - playerX)
    val safeR = (minDistFromPlayer + 0.22f).coerceAtLeast(0.48f)
    for (step in 0 until 8) {
      val ang = toCenterAng + step * (PI.toFloat() / 4f)
      val fx = (playerX + cos(ang) * safeR).coerceIn(lo, hi)
      val fy = (playerY + sin(ang) * safeR).coerceIn(lo, hi)
      val dSq = (fx - playerX) * (fx - playerX) + (fy - playerY) * (fy - playerY)
      if (dSq >= minDistSq && !isCoordInSolidWallBand(fx, fy, 0.12f) && !isCoordInSolidWallBand(fy, fx, 0.12f)) {
        return Pair(fx, fy)
      }
    }
    val fx = (playerX + cos(toCenterAng) * safeR).coerceIn(lo, hi)
    val fy = (playerY + sin(toCenterAng) * safeR).coerceIn(lo, hi)
    return Pair(fx, fy)
  }

  fun findSafeSpawnCoordsInSection(
    sec: ArenaMapSection,
    avoidBuildings: Boolean = true,
    minDistFromPlayer: Float = 0.72f,
  ): Pair<Float, Float> {
    val loX = (sec.minX + 0.42f).coerceIn(0.32f, ARENA_WORLD_SIZE - 0.32f)
    val hiX = (sec.maxX - 0.42f).coerceIn(loX + 0.2f, ARENA_WORLD_SIZE - 0.32f)
    val loY = (sec.minY + 0.42f).coerceIn(0.32f, ARENA_WORLD_SIZE - 0.32f)
    val hiY = (sec.maxY - 0.42f).coerceIn(loY + 0.2f, ARENA_WORLD_SIZE - 0.32f)
    val minDistSq = minDistFromPlayer * minDistFromPlayer

    for (attempt in 0 until 24) {
      val cx = loX + Random.nextFloat() * (hiX - loX)
      val cy = loY + Random.nextFloat() * (hiY - loY)
      val dx = cx - playerX
      val dy = cy - playerY
      if (dx * dx + dy * dy < minDistSq) continue
      if (isCoordInSolidWallBand(cx, cy, 0.16f) || isCoordInSolidWallBand(cy, cx, 0.16f)) continue
      if (avoidBuildings && isPointInAnyBuilding(cx, cy, 0.08f)) continue
      if (isCoordNearObstacleOrPortal(cx, cy, 0.06f)) continue
      return Pair(cx, cy)
    }

    // Fallback: spiral outward around section center away from buildings/water/player
    val centerX = sec.centerX.coerceIn(loX, hiX)
    val centerY = sec.centerY.coerceIn(loY, hiY)
    for (attempt in 0 until 16) {
      val ang = attempt * (2f * PI.toFloat() / 16f)
      val rad = 0.65f + (attempt % 3) * 0.65f
      val cx = (centerX + cos(ang) * rad).coerceIn(loX, hiX)
      val cy = (centerY + sin(ang) * rad).coerceIn(loY, hiY)
      val dx = cx - playerX
      val dy = cy - playerY
      if (dx * dx + dy * dy < minDistSq) continue
      if (isCoordInSolidWallBand(cx, cy, 0.14f) || isCoordInSolidWallBand(cy, cx, 0.14f)) continue
      if (avoidBuildings && isPointInAnyBuilding(cx, cy, 0.06f)) continue
      return Pair(cx, cy)
    }

    val safeX = if (kotlin.math.abs(centerX - playerX) < 0.8f) (loX + (hiX - loX) * 0.25f).coerceIn(loX, hiX) else centerX
    val safeY = if (kotlin.math.abs(centerY - playerY) < 0.8f) (loY + (hiY - loY) * 0.25f).coerceIn(loY, hiY) else centerY
    return Pair(safeX, safeY)
  }

  private fun nearestGatewayOffset(coord: Float): Float {
    val centers = floatArrayOf(4.0f, 12.0f, 20.0f)
    var bestDelta = 999f
    for (c in centers) {
      val d = c - coord
      if (kotlin.math.abs(d) < kotlin.math.abs(bestDelta)) bestDelta = d
    }
    return bestDelta
  }

  private fun resolveDividerAxis(
    prevCoord: Float,
    candCoord: Float,
    otherCoord: Float,
    delta: Float,
    wallHalfThick: Float,
  ): Pair<Float, Boolean> {
    if (isOnRooftop || isUnderground || isOnSkyPlatform || isFlying || playerZ >= 0.25f || spiritPhaseTicks > 0f) {
      return Pair(candCoord, false)
    }
    if (isOpenGateway(otherCoord)) return Pair(candCoord, false)
    var out = candCoord
    var hit = false
    for (wallCoord in floatArrayOf(8.0f, 16.0f)) {
      val minBand = wallCoord - wallHalfThick
      val maxBand = wallCoord + wallHalfThick
      if (prevCoord <= minBand && out > minBand) {
        out = minBand
        hit = true
      } else if (prevCoord >= maxBand && out < maxBand) {
        out = maxBand
        hit = true
      } else if (prevCoord > minBand && prevCoord < maxBand) {
        val distToMin = prevCoord - minBand
        val distToMax = maxBand - prevCoord
        val escapeSide = if (distToMin <= distToMax) minBand else maxBand
        val movingOutward = (escapeSide == minBand && delta < 0f) || (escapeSide == maxBand && delta > 0f)
        out = if (movingOutward) candCoord else escapeSide
        hit = !movingOutward
      }
    }
    return Pair(out, hit)
  }

  private fun moveNpcWithWalls(x: Float, y: Float, dx: Float, dy: Float, margin: Float = 0.20f): Pair<Float, Float> {
    val wallHalfThick = 0.08f
    val rawX = (x + dx).coerceIn(margin, ARENA_WORLD_SIZE - margin)
    val (nx, _) = resolveDividerAxis(x, rawX, y, dx, wallHalfThick)
    val rawY = (y + dy).coerceIn(margin, ARENA_WORLD_SIZE - margin)
    val (ny, _) = resolveDividerAxis(y, rawY, nx, dy, wallHalfThick)
    return Pair(nx, ny)
  }

  private fun movePlayerWithWalls(dx: Float, dy: Float): Boolean {
    val prevX = playerX
    val prevY = playerY
    val wallPad = 0.18f
    val wallHalfThick = 0.09f
    var hitBorderWall = false

    val clampedX = (prevX + dx).coerceIn(wallPad, ARENA_WORLD_SIZE - wallPad)
    if ((prevX + dx) != clampedX) {
      hitBorderWall = true
      if ((playerVelX > 0f && dx > 0f) || (playerVelX < 0f && dx < 0f)) playerVelX = 0f
      if ((dashVelX > 0f && dx > 0f) || (dashVelX < 0f && dx < 0f)) dashVelX = 0f
    }
    val canBypassWalls = ((isFlying || isGliding) && playerZ >= 0.28f) || isSpiritForm || spiritPhaseTicks > 0f
    val (resolvedX, hitDivX) = if (canBypassWalls) Pair(clampedX, false) else resolveDividerAxis(prevX, clampedX, prevY, dx, wallHalfThick)
    if (hitDivX) {
      hitBorderWall = true
      if ((playerVelX > 0f && dx > 0f) || (playerVelX < 0f && dx < 0f)) playerVelX = 0f
      if ((dashVelX > 0f && dx > 0f) || (dashVelX < 0f && dx < 0f)) dashVelX = 0f
    }
    var nextX = resolvedX
    var nudgeY = 0f
    // Corner-bevel slide assist: if clipping right beside a gateway edge, gently guide into opening
    if (hitDivX && kotlin.math.abs(dy) < kotlin.math.abs(dx) * 0.5f) {
      val gateDelta = nearestGatewayOffset(prevY)
      val edgeDist = kotlin.math.abs(gateDelta) - ARENA_BORDER_HALF_GATE
      if (edgeDist in 0f..0.14f) {
        nudgeY = (if (gateDelta >= 0f) 1f else -1f) * kotlin.math.abs(dx) * 0.65f
      }
    }

    val effectiveDy = dy + nudgeY
    val clampedY = (prevY + effectiveDy).coerceIn(wallPad, ARENA_WORLD_SIZE - wallPad)
    if ((prevY + effectiveDy) != clampedY) {
      hitBorderWall = true
      if ((playerVelY > 0f && dy > 0f) || (playerVelY < 0f && dy < 0f)) playerVelY = 0f
      if ((dashVelY > 0f && dy > 0f) || (dashVelY < 0f && dy < 0f)) dashVelY = 0f
    }
    val (resolvedY, hitDivY) = if (canBypassWalls) Pair(clampedY, false) else resolveDividerAxis(prevY, clampedY, nextX, effectiveDy, wallHalfThick)
    if (hitDivY) {
      hitBorderWall = true
      if ((playerVelY > 0f && dy > 0f) || (playerVelY < 0f && dy < 0f)) playerVelY = 0f
      if ((dashVelY > 0f && dy > 0f) || (dashVelY < 0f && dy < 0f)) dashVelY = 0f
      if (kotlin.math.abs(dx) < kotlin.math.abs(dy) * 0.5f) {
        val gateDelta = nearestGatewayOffset(nextX)
        val edgeDist = kotlin.math.abs(gateDelta) - ARENA_BORDER_HALF_GATE
        if (edgeDist in 0f..0.14f) {
          val nudgeX = (if (gateDelta >= 0f) 1f else -1f) * kotlin.math.abs(dy) * 0.65f
          nextX = (nextX + nudgeX).coerceIn(wallPad, ARENA_WORLD_SIZE - wallPad)
        }
      }
    }
    playerX = nextX
    playerY = resolvedY
    return hitBorderWall
  }

  val mapSections = ArrayList<ArenaMapSection>(9)
  val hostiles = ArrayList<ArenaHostile>(64)
  val bolts = ArrayList<ArenaBolt>(180)
  val intels = ArrayList<ArenaIntel>(4)
  val drops = ArrayList<ArenaDrop>(16)
  val collectibles = ArrayList<ArenaCollectible>(64)
  val buildings = ArrayList<ArenaBuilding>(18)
  val traps = ArrayList<ArenaTrap>(24)
  val hazards = ArrayList<ArenaHazardZone>(8)
  val restCamps = ArrayList<ArenaRestCamp>(6)
  val worldStations = ArrayList<ArenaWorldStation>(20)
  val lootCrates = ArrayList<ArenaLootCrate>(20)
  val catEasterEggs = ArrayList<ArenaCatEasterEgg>(6)
  val dogEasterEggs = ArrayList<ArenaDogEasterEgg>(6)
  val drawingEasterEggs = ArrayList<ArenaDrawingEasterEgg>(8)
  val waterZones = ArrayList<ArenaWaterZone>(8)
  val lightNodes = ArrayList<ArenaLightNode>(24)
  val structureProps = ArrayList<ArenaStructureProp>(24)
  val teleporters = ArrayList<ArenaTeleporterPad>(8)
  val portals = ArrayList<ArenaPortalGate>(8)
  val zipLines = ArrayList<ArenaZipLine>(6)
  val undergroundPortals = ArrayList<ArenaUndergroundPortal>(6)
  val skyPlatforms = ArrayList<ArenaSkyPlatform>(10)
  val skyLadders = ArrayList<ArenaSkyLadder>(6)

  fun isCoordOnSkyPlatform(x: Float, y: Float): ArenaSkyPlatform? {
    return skyPlatforms.firstOrNull { sp ->
      x in (sp.x - 0.62f)..(sp.x + sp.width + 0.62f) &&
        y in (sp.y - 0.62f)..(sp.y + sp.height + 0.62f)
    }
  }

  private fun snapOntoNearestSkyPlatform(preferredX: Float, preferredY: Float): ArenaSkyPlatform? {
    isCoordOnSkyPlatform(preferredX, preferredY)?.let { return it }
    var bestPlat: ArenaSkyPlatform? = null
    var bestDistSq = Float.MAX_VALUE
    for (pi in 0 until skyPlatforms.size) {
      val sp = skyPlatforms.getOrNull(pi) ?: continue
      val clampedX = preferredX.coerceIn(sp.x + 0.25f, sp.x + sp.width - 0.25f)
      val clampedY = preferredY.coerceIn(sp.y + 0.25f, sp.y + sp.height - 0.25f)
      val dSq = (preferredX - clampedX) * (preferredX - clampedX) + (preferredY - clampedY) * (preferredY - clampedY)
      if (dSq < bestDistSq) {
        bestDistSq = dSq
        bestPlat = sp
      }
    }
    if (bestPlat != null) {
      playerX = preferredX.coerceIn(bestPlat.x + 0.28f, bestPlat.x + bestPlat.width - 0.28f)
      playerY = preferredY.coerceIn(bestPlat.y + 0.28f, bestPlat.y + bestPlat.height - 0.28f)
      camX = playerX - 0.5f
      camY = playerY - 0.5f
    }
    return bestPlat
  }
  val transitUnits = ArrayList<ArenaTransitUnit>(8)
  val worldParkedVehicles = ArrayList<ArenaWorldParkedVehicle>(14)
  val ambientNonDrivableVehicles = ArrayList<ArenaAmbientWorldVehicle>(20)
  val controlZones = ArrayList<ArenaControlZone>(4)
  val wonderPickups = ArrayList<ArenaWonderPickup>(8)
  val weaponPickups = ArrayList<ArenaWeaponPickup>(8)
  val sparks = ArrayList<HitSpark>(48)
  val arcs = ArrayList<ArenaArcLine>(24)
  val arenaBots = ArrayList<ArenaBot>(16)
  val defenseTurrets = ArrayList<ArenaDefenseTurret>(32)
  var hudTurretCount by mutableIntStateOf(0)
  var maxPackTierReached = loadout.initialPackTier

  var activeZipLine: ArenaZipLine? = null
  var activeZipReverse: Boolean = false
  var zipProgress = 0f
  var ridingTransitUnit by mutableStateOf<ArenaTransitUnit?>(null)
  var teleportCooldownTicks = 0f
  var mpInfectTicksRemaining = 90f * 60f
  var mpHardpointRotateTicks = 0f
  var mpHardpointActiveIndex = 0
  var mpBotScoreAccum = 0f

  // Multi-Equip cycling
  val equippedWeaponIds = progression.effectiveWeaponList().toMutableList()
  var activeWeaponIndex by mutableIntStateOf(0)
  val equippedWonderIds: List<String> = progression.effectiveWonderList()
  var activeWonderSlotIndex by mutableIntStateOf(0)

  // Collectible tallies earned in this Arena session
  var redEssenceEarned by mutableLongStateOf(0L)
  var yellowEssenceEarned by mutableLongStateOf(0L)
  var greenEssenceEarned by mutableLongStateOf(0L)
  var combinedEssenceEarned by mutableLongStateOf(0L)
  var blastShardsEarned by mutableLongStateOf(0L)
  var perkDrinksCollected by mutableIntStateOf(0)
  val activeMatchPerkIds = mutableStateListOf<String>()
  val blastCoresEarned = mutableMapOf<String, Long>()
  var buildingsExploredCount by mutableIntStateOf(0)
  var trapKillsCount by mutableIntStateOf(0)
  var characterShardsCollected by mutableLongStateOf(0L)
  var catsFoundCount by mutableIntStateOf(0)
  var dogsFoundCount by mutableIntStateOf(0)
  var drawingEggsFoundCount by mutableIntStateOf(0)
  var lootCratesOpenedCount by mutableIntStateOf(0)
  val recruitedOutfitIdsList = mutableListOf<String>()
  var goldEarned by mutableLongStateOf(0L)
  var diamondsEarned by mutableLongStateOf(0L)
  var tuuCashEarned by mutableLongStateOf(0L)
  var diamondsSpentInMatch by mutableLongStateOf(0L)
  var tuuCashSpentInMatch by mutableLongStateOf(0L)
  fun availableDiamondsInMatch(): Long = (progression.diamonds + diamondsEarned - diamondsSpentInMatch).coerceAtLeast(0L)
  fun availableTuuCashInMatch(): Long = (progression.tuuCash + tuuCashEarned - tuuCashSpentInMatch).coerceAtLeast(0L)
  val envResourcesEarned = mutableMapOf<String, Long>()
  val systemShardsEarned = mutableMapOf<String, Long>()
  var crystalsFoundCount by mutableIntStateOf(0)

  // Magic, Spirit Healing & Player Base Citadel live simulation state
  var manaCurrent = progression.magicState.manaCurrent.coerceIn(0f, progression.magicState.manaMax.coerceAtLeast(100f))
  var manaMax = progression.magicState.manaMax.coerceAtLeast(100f) + ((progression.magicState.magicTier - 1).coerceAtLeast(0) * 12f)
  var magicCd = 0f
  var spiritHealCd = 0f
  var magicWaveRadius = 0f
  var magicWaveColor = Color(0xFFE040FB)
  var spiritWaveRadius = 0f
  var spiritHealsCount by mutableIntStateOf(0)
  var magicCastsCount by mutableIntStateOf(0)
  var hudJumping by mutableStateOf(false)
  var hudFlying by mutableStateOf(false)
  var hudGliding by mutableStateOf(false)
  var hudPlayerAltitude by mutableFloatStateOf(0f)
  var hudSpiritFormActive by mutableStateOf(false)
  var hudSpiritFormCdSec by mutableIntStateOf(0)
  var hudSpiritStrikeCdSec by mutableIntStateOf(0)

  val baseX = ARENA_CENTER + 0.42f
  val baseY = ARENA_CENTER - 0.36f
  var baseRaidTicksLeft = 0f
  var baseTurretCd = 0f
  var baseDefenseWon by mutableStateOf(false)

  // Protection Systems + Dead Ops Arcade / Age of Empires Survival Mode In-Game Upgrades & XP
  private val initialAegisOrbs: Int = (1 +
    (progression.protectionRank("prot_aegis_siphon") / 10) +
    (progression.protectionRank("prot_emergency_dome") / 12)).coerceIn(1, 6)
  var hudMatchLevel by mutableIntStateOf(1)
  var hudMatchXp by mutableLongStateOf(0L)
  var hudMatchXpNext by mutableLongStateOf(calculateMatchXpRequired(1))
  var autoOpenXpModalOnLevelUp by mutableStateOf(false)

  fun toggleAutoOpenXpModal() {
    autoOpenXpModalOnLevelUp = !autoOpenXpModalOnLevelUp
    postCallout("AUTO-OPEN UPGRADE MENU ON LEVEL UP: ${if (autoOpenXpModalOnLevelUp) "ON" else "OFF (USE DRAFT BAR)"}")
  }
  var hudDoaMultiplier by mutableFloatStateOf(1.0f)
  private var doaStreakTicks = 0f
  var hudEpoch by mutableStateOf(SurvivalEpoch.DARK_AGE)
  var hudOrbitalBladesCount by mutableIntStateOf(initialAegisOrbs)
  var hudMaxArmorPlates by mutableIntStateOf((3 + progression.protectionRank("prot_armor_weave") / 12).coerceIn(3, 10))
  var hudArmorPlates by mutableIntStateOf((2 + progression.protectionRank("prot_armor_weave") / 15).coerceIn(2, 10))
  private var aegisDomeTicks = 0f
  private var aegisDomeCd = 0f
  var hudAegisDomeActive by mutableStateOf(false)
  var hudAegisDomeCdSec by mutableIntStateOf(0)
  var wingmanLevel = 0
  var wingmanX = ARENA_CENTER - 0.075f
  var wingmanY = ARENA_CENTER - 0.055f
  private var wingmanFireCd = 0f
  var hudWingmanLevel by mutableIntStateOf(0)
  private var teslaLevel = 0
  private var teslaCd = 0f
  val inGameUpgradeRanks = mutableMapOf<String, Int>()
  var hudPendingDraftChoices by mutableStateOf<List<InGameUpgradeSpec>>(emptyList())
  var hudPendingDraftCount by mutableIntStateOf(0)
  var hudShowXpSelectionMenu by mutableStateOf(false)
  var inGameBonusMaxShield by mutableIntStateOf(0)
  var inGameFireRateMult = 1.0f
  var inGameExtraShots = 0
  var inGameMoveMult = 1.0f
  var inGameDmgReduction = 0.0f
  var inGameSiphonPerKill = 0
  var inGameXpMult = 1.0f
  var inGameVacuumBonus = 0.0f
  var inGameDiamondMult = 1.0f
  var inGameTuuCashMult = 1.0f
  var inGameMagicDmgMult = 1.0f
  var inGameDiamondLaserLevel = 0
  private var diamondLaserCd = 0f
  var inGameTuuAirstrikeLevel = 0
  private var tuuAirstrikeCd = 0f
  var inGameCataclysmLevel = 0
  private var cataclysmCd = 0f
  val activeVehicleItem: ArmoryItem? = armoryItems.firstOrNull { it.category == "vehicle" && it.equipped }
    ?: armoryItems.firstOrNull { it.category == "vehicle" }
  private val defaultVehicleSpec: com.example.data.model.VehicleCollectionSpec? = activeVehicleItem?.let {
    com.example.data.model.MultiverseVehicleCatalog.byId(it.id)
  } ?: com.example.data.model.MultiverseVehicleCatalog.vehicles.firstOrNull()
  var activeVehicleOverride by mutableStateOf<com.example.data.model.VehicleCollectionSpec?>(null)
  val activeVehicleSpec: com.example.data.model.VehicleCollectionSpec?
    get() = activeVehicleOverride ?: defaultVehicleSpec
  var vehicleX = ARENA_CENTER - 0.34f
  var vehicleY = ARENA_CENTER + 0.14f
  var vehicleFacingAngle = 0f
  var hudInVehicle by mutableStateOf(false)
  private var vehicleSupportCd = 0f

  fun swapIntoParkedVehicle(parked: ArenaWorldParkedVehicle): Boolean {
    if (hudRunEnded) return false
    val oldSpec = activeVehicleSpec
    if (oldSpec != null && oldSpec.id != parked.spec.id) {
      val dropX = vehicleX
      val dropY = vehicleY
      val dropAngle = vehicleFacingAngle
      parked.x = dropX
      parked.y = dropY
      parked.facingAngle = dropAngle
      val swappedOut = parked.copy(spec = oldSpec, x = dropX, y = dropY, facingAngle = dropAngle)
      worldParkedVehicles.remove(parked)
      worldParkedVehicles.add(swappedOut)
    } else {
      worldParkedVehicles.remove(parked)
    }
    ridingTransitUnit = null
    activeZipLine = null
    hudOnZipline = false
    activeVehicleOverride = parked.spec
    vehicleX = parked.x.coerceIn(0.28f, ARENA_WORLD_SIZE - 0.28f)
    vehicleY = parked.y.coerceIn(0.28f, ARENA_WORLD_SIZE - 0.28f)
    vehicleFacingAngle = parked.facingAngle
    hudInVehicle = true
    playerX = vehicleX
    playerY = vehicleY
    addSparkIfAllowed(vehicleX, vehicleY, Color(parked.spec.accentHex), 18f)
    postCallout("BOARDED ${parked.spec.name.uppercase()} (${parked.spec.vehicleType.uppercase()})!")
    return true
  }

  fun toggleOrCallVehicle(): Boolean {
    val activeTransit = ridingTransitUnit
    if (activeTransit != null) {
      ridingTransitUnit = null
      playerX = (activeTransit.currentX() + 0.20f).coerceIn(0.24f, ARENA_WORLD_SIZE - 0.24f)
      playerY = (activeTransit.currentY() + 0.18f).coerceIn(0.24f, ARENA_WORLD_SIZE - 0.24f)
      postCallout("EXITED ${activeTransit.name.uppercase()}")
      return true
    }
    val veh = activeVehicleSpec ?: return false
    if (hudRunEnded) return false
    if (hudInVehicle) {
      hudInVehicle = false
      playerX = (vehicleX + 0.24f).coerceIn(0.24f, ARENA_WORLD_SIZE - 0.24f)
      playerY = (vehicleY + 0.06f).coerceIn(0.24f, ARENA_WORLD_SIZE - 0.24f)
      playerVelX = 0f
      playerVelY = 0f
      postCallout("EXITED ${veh.name.uppercase()} • PARKED IN WORLD")
      return true
    }
    val nearTransit = transitUnits.firstOrNull { unit ->
      val tdx = unit.currentX() - playerX
      val tdy = unit.currentY() - playerY
      tdx * tdx + tdy * tdy <= 0.30f * 0.30f
    }
    if (nearTransit != null) {
      ridingTransitUnit = nearTransit
      activeZipLine = null
      hudOnZipline = false
      playerX = nearTransit.currentX()
      playerY = nearTransit.currentY()
      postCallout("RIDING ${nearTransit.name.uppercase()}! TAP VEH TO EXIT")
      return true
    }
    val nearParked = worldParkedVehicles.firstOrNull { pv ->
      val pdx = pv.x - playerX
      val pdy = pv.y - playerY
      pdx * pdx + pdy * pdy <= 0.32f * 0.32f
    }
    if (nearParked != null) {
      return swapIntoParkedVehicle(nearParked)
    }
    val dx = vehicleX - playerX
    val dy = vehicleY - playerY
    return if (dx * dx + dy * dy <= 0.32f * 0.32f) {
      hudInVehicle = true
      playerX = vehicleX
      playerY = vehicleY
      postCallout("BOARDED ${veh.name.uppercase()}! TAP VEH TO EXIT")
      true
    } else {
      vehicleX = (playerX - 0.28f).coerceIn(0.30f, ARENA_WORLD_SIZE - 0.30f)
      vehicleY = (playerY + 0.12f).coerceIn(0.30f, ARENA_WORLD_SIZE - 0.30f)
      vehicleFacingAngle = atan2(aimY, aimX)
      addSparkIfAllowed(vehicleX, vehicleY, Color(veh.accentHex), 18f)
      postCallout("${veh.name.uppercase()} DELIVERED NEARBY! WALK UP OR TAP DRIVE")
      true
    }
  }

  fun effectiveMaxShield(): Int = (loadout.maxShield + inGameBonusMaxShield).coerceAtLeast(50)

  // Low-frequency HUD Snapshot States
  var hudShield by mutableIntStateOf(loadout.maxShield)
  var hudScore by mutableLongStateOf(0L)
  var hudWave by mutableLongStateOf(1L)
  var hudElims by mutableLongStateOf(0L)
  var hudBossElims by mutableLongStateOf(0L)
  var hudWonderPickedCount by mutableIntStateOf(0)
  var hudActiveWonder by mutableStateOf<WonderWeaponKind?>(null)
  var hudWonderMapBoosted by mutableStateOf(false)
  var hudWonderSecLeft by mutableIntStateOf(0)
  var hudPackTier by mutableIntStateOf(loadout.initialPackTier)
  var hudBotCount by mutableIntStateOf(progression.lobbyConfig.activeBotCount)
  var hudIntelCollected by mutableIntStateOf(0)
  var hudChevronsLocked by mutableIntStateOf(1)
  var hudPowerCdSec by mutableIntStateOf(0)
  var hudConsumableCdSec by mutableIntStateOf(0)
  var hudInteractCdSec by mutableIntStateOf(0)
  var hudLethalCdSec by mutableIntStateOf(0)
  var hudTacticalCdSec by mutableIntStateOf(0)
  var hudVacuumChargePct by mutableIntStateOf(0)
  var hudActiveBuildingName by mutableStateOf<String?>(null)
  var hudInsideBuildingId by mutableStateOf<String?>(null)
  var hudActiveWeaponName by mutableStateOf(loadout.weaponSpec.name)
  var hudActiveWeaponRarity by mutableStateOf(com.example.data.model.CharacterRarity.COMMON)
  var hudActiveWonderRarity by mutableStateOf(com.example.data.model.CharacterRarity.RARE)
  var hudDogsFoundCount by mutableIntStateOf(0)
  var hudDrawingEggsFoundCount by mutableIntStateOf(0)
  var hudInWater by mutableStateOf(false)
  var hudOnZipline by mutableStateOf(false)
  var hudMpScoreAlly by mutableIntStateOf(0)
  var hudMpScoreEnemy by mutableIntStateOf(0)
  var hudMpTargetScore by mutableIntStateOf(30)
  var hudMpLivesLeft by mutableIntStateOf(3)
  var hudMpOitcAmmo by mutableIntStateOf(1)
  var hudMpGunGameTier by mutableIntStateOf(1)
  var hudMpInfectSecLeft by mutableIntStateOf(90)
  var hudMpZoneSummary by mutableStateOf<String?>(null)
  var hudInRestCamp by mutableStateOf(false)
  var hudActiveHazardLabel by mutableStateOf<String?>(null)
  var hudNearbyPrompt by mutableStateOf<String?>(null)
  var hudInOuterFrontier by mutableStateOf(false)
  var hudMana by mutableFloatStateOf(manaCurrent)
  var hudManaMax by mutableFloatStateOf(manaMax)
  var hudActiveSpellId by mutableStateOf(progression.magicState.activeSpellId)
  var hudMagicCdSec by mutableIntStateOf(0)
  var hudMagicOvercharge by mutableStateOf(progression.magicState.overchargeDifficultyEnabled)
  var hudSpiritHealCdSec by mutableIntStateOf(0)
  val hudCanSpiritHeal: Boolean get() = loadout.canSpiritHeal
  var hudBaseHp by mutableIntStateOf(progression.playerBaseState.maxIntegrity())
  val hudBaseMaxHp: Int = progression.playerBaseState.maxIntegrity()
  var hudBaseRaidActive by mutableStateOf(progression.playerBaseState.underAttack)
  var hudBaseRaidSecLeft by mutableIntStateOf(0)

  var inGameLethalOverrideId by mutableStateOf<String?>(null)
  var inGameTacticalOverrideId by mutableStateOf<String?>(null)

  val equippedLethalItem: com.example.data.model.EquipmentItemSpec
    get() {
      val allEq = ProgressionCatalog.allEquipmentItems(progression.customEquipment)
      return inGameLethalOverrideId?.let { ov -> allEq.firstOrNull { it.id == ov } }
        ?: allEq.firstOrNull { it.id == progression.equippedLethalIds.firstOrNull() }
        ?: allEq.firstOrNull { it.id == progression.equipmentState("lethal").equippedItemId }
        ?: allEq.firstOrNull { it.slotType == com.example.data.model.EquipmentSlotType.LETHAL }
        ?: ProgressionCatalog.equipmentItems.first()
    }
  val equippedTacticalItem: com.example.data.model.EquipmentItemSpec
    get() {
      val allEq = ProgressionCatalog.allEquipmentItems(progression.customEquipment)
      return inGameTacticalOverrideId?.let { ov -> allEq.firstOrNull { it.id == ov } }
        ?: allEq.firstOrNull { it.id == progression.equippedTacticalIds.firstOrNull() }
        ?: allEq.firstOrNull { it.id == progression.equipmentState("tactical").equippedItemId }
        ?: allEq.firstOrNull { it.slotType == com.example.data.model.EquipmentSlotType.TACTICAL }
        ?: ProgressionCatalog.equipmentItems.last()
    }
  val hudLethalName: String
    get() = if (progression.equippedLethalIds.size > 1 && inGameLethalOverrideId == null) "${equippedLethalItem.name.substringBefore(" ").uppercase()} +${progression.equippedLethalIds.size - 1}"
    else equippedLethalItem.name.substringBefore(" ").uppercase()
  val hudTacticalName: String
    get() = if (progression.equippedTacticalIds.size > 1 && inGameTacticalOverrideId == null) "${equippedTacticalItem.name.substringBefore(" ").uppercase()} +${progression.equippedTacticalIds.size - 1}"
    else equippedTacticalItem.name.substringBefore(" ").uppercase()
  var hudDashReady by mutableStateOf(true)
  var hudOverdriveActive by mutableStateOf(false)
  var hudActiveDropText by mutableStateOf<String?>(null)
  var hudActiveEventKind by mutableStateOf<ArenaDynamicEventKind?>(null)
  var hudActiveEventSecLeft by mutableIntStateOf(0)
  var hudCameraPerspective by mutableStateOf(initialSettings.cameraPerspective)
  var hudMultiCamPreset by mutableStateOf(initialSettings.multiCamPreset)
  var hudMultiCamPipEnabled by mutableStateOf(initialSettings.multiCamPipEnabled || initialSettings.multiCamPreset == MultiCameraPreset.PIP_DUAL)
  var hudCameraZoomMult by mutableFloatStateOf(initialSettings.multiCamPreset.zoomMult)
  var hudCameraLockToAim by mutableStateOf(initialSettings.cameraLockToAim)
  var cameraYawRad by mutableFloatStateOf(-PI.toFloat() * 0.5f)
  var cameraPitchBias by mutableFloatStateOf(initialSettings.multiCamPreset.pitchDelta)
  private var manualCameraHoldTicks = 0f
  var hudCallout by mutableStateOf<String?>(null)
  var hudBossName by mutableStateOf<String?>(null)
  var hudBossHpRatio by mutableFloatStateOf(0f)
  var hudExfilRatio by mutableFloatStateOf(0f)
  var hudAutoFire by mutableStateOf(initialSettings.autoFireEnabled)
  var hudRunEnded by mutableStateOf(false)
  var hudExtractedSuccess by mutableStateOf(false)
  var hudSprinting by mutableStateOf(false)
  var hudCrouching by mutableStateOf(false)
  var hudSliding by mutableStateOf(false)
  var hudSlideReady by mutableStateOf(true)
  var slideTicks = 0f
  var slideCd = 0f
  var gtaLockOnEnabled by mutableStateOf(true)
  var hudMeleeCdSec by mutableIntStateOf(0)
  var hudSlideKills by mutableLongStateOf(0L)
  var hudDamageDealt by mutableLongStateOf(0L)
  var hudHealingDone by mutableIntStateOf(0)
  var hudAssists by mutableIntStateOf(0)
  val catHealingDoneMap = mutableMapOf<String, Int>()
  val stuffedAnimalsFoundThisMatch = mutableMapOf<String, Int>()
  val activeHealingCats = ArrayList<ArenaHealingCatCompanion>(4)
  val activeDogCompanions = ArrayList<ArenaDogCompanion>(3)
  val dogDamageDoneMap = mutableMapOf<String, Long>()
  val dogShieldDoneMap = mutableMapOf<String, Int>()
  var hudOpenComputerTerminal by mutableStateOf(false)
  var lastVoiceCueTrigger by mutableStateOf<Pair<Long, String>?>(null)
  private var voiceTriggerSeq = 0L
  private var catPlateHealAccum = 0

  fun emitVoiceCue(primarySlotId: String, fallbackSlotId: String? = null) {
    voiceTriggerSeq++
    lastVoiceCueTrigger = voiceTriggerSeq to "$primarySlotId|${fallbackSlotId.orEmpty()}"
  }

  var hudCurrentSectionName by mutableStateOf("Central Sector")
  private var lastAnnouncedSectionId: String = ""

  private val areaSpec = progression.activeAreaSpec()
  private val customAreaSpec = com.example.data.model.CuratedCustomMapsCatalog.findById(progression.activeAreaId, progression.customGameMaps)
  private val customAreaCategory = customAreaSpec?.gameCategory
  private val isBo3Map = progression.activeAreaId.startsWith("area_bo3_") ||
    progression.activeAreaId == "area_zombies_der_riese" ||
    customAreaCategory == com.example.data.model.CustomMapGameCategory.BO3
  private val isKillingFloorMap = customAreaCategory == com.example.data.model.CustomMapGameCategory.KILLING_FLOOR ||
    progression.activeAreaId.contains("kf_biolab", ignoreCase = true) ||
    progression.activeAreaId.contains("killing_floor", ignoreCase = true) ||
    areaSpec.name.contains("Killing Floor", ignoreCase = true) ||
    areaSpec.name.contains("Horzine", ignoreCase = true)
  private val isMkOnslaughtMap = customAreaCategory == com.example.data.model.CustomMapGameCategory.MK_ONSLAUGHT ||
    world.id == "mortal_kombat_onslaught" ||
    progression.activeAreaId.contains("mk_onslaught", ignoreCase = true)
  private val isSwPrequelsMap = customAreaCategory == com.example.data.model.CustomMapGameCategory.STAR_WARS_PREQUELS ||
    progression.activeAreaId.contains("sw_prequels", ignoreCase = true)
  private val isDeadSpace1v2 = progression.activeAreaId == "area_col_custom_dead_space_1_v2"
  private val isDeadSpace2 = progression.activeAreaId == "area_col_custom_dead_space_2"
  private val isDeadSpace3 = progression.activeAreaId == "area_col_custom_dead_space_3"
  private val isDeadSpaceMap = customAreaCategory == com.example.data.model.CustomMapGameCategory.DEAD_SPACE ||
    world.id == "dead_space_ishimura" ||
    progression.activeAreaId.contains("dead_space", ignoreCase = true)
  private val isCodSeriesMap = customAreaCategory == com.example.data.model.CustomMapGameCategory.COD_SERIES ||
    world.id in setOf("cod_waw", "cod_bo1", "cod_bo2", "cod_mw") ||
    progression.activeAreaId.contains("cod_waw", ignoreCase = true) ||
    progression.activeAreaId.contains("cod_bo1", ignoreCase = true) ||
    progression.activeAreaId.contains("cod_bo2", ignoreCase = true) ||
    progression.activeAreaId.contains("cod_mw", ignoreCase = true)
  private val isBrickVerseMap = world.id == "brick_verse_nexus"
  private val isGothamArkhamMap = world.id == "gotham_arkham" ||
    progression.activeAreaId.contains("gotham", ignoreCase = true) ||
    progression.activeAreaId.contains("arkham", ignoreCase = true)
  private val isBlacklightMap = world.id == "blacklight_conduit" ||
    progression.activeAreaId.contains("blacklight", ignoreCase = true)
  private val isDestinyMap = world.id == "destiny_guardians" ||
    progression.activeAreaId.contains("destiny", ignoreCase = true)
  private val isJustCauseMap = world.id == "just_cause_mobile" ||
    progression.activeAreaId.contains("just_cause", ignoreCase = true)
  private val isH1z1Map = customAreaCategory == com.example.data.model.CustomMapGameCategory.H1Z1 ||
    world.id == "h1z1_outbreak" ||
    progression.activeAreaId.contains("h1z1", ignoreCase = true)
  private val isMarvelMap = customAreaCategory == com.example.data.model.CustomMapGameCategory.MARVEL ||
    world.id == "marvel_multiverse_alliance" ||
    progression.activeAreaId.contains("marvel", ignoreCase = true)
  private val isEmpireCityMap = progression.activeAreaId == "area_rebuilt_empire_city" ||
    progression.activeAreaId == "area_empire_city" ||
    world.id == "empire_city_infamous"
  private val isDoomsdayMap = progression.activeAreaId == "area_doomsday_citadel_vault" ||
    progression.equippedOutfitId.startsWith("doomsday")

  val collectionDifficulty = progression.collectionDifficulty(world.id)
  val ngPlusSpec = progression.ngPlusSpec
  val modeRewardMultiplier = 1f + ((progression.modeTier(modeId) - 1).coerceAtLeast(0) * 0.04f) + ((progression.modeStar(modeId) - 1).coerceAtLeast(0) * 0.08f)
  val gameplayRewardMultiplier = progression.combinedGameplayRewardMultiplier(world.id) * modeRewardMultiplier * loadout.essenceBonusMult * collectionLaunch.effectiveEssenceMult
  val hudCollectionConsoleLabel: String = collectionLaunch.consoleProfile.shortTag
  val hudCollectionEnvTitle: String = collectionLaunch.consoleProfile.environment.environmentTitle
  val hudCollectionFileSourceLabel: String = "${collectionLaunch.hudSourceTag}: ${collectionLaunch.activeFileName}"
  val hudCollectionMechanicTag: String = collectionLaunch.gameProfile.mechanicKind.label
  val hudCollectionIsUserFile: Boolean = collectionLaunch.isUsingUserFile
  var hudCurrentPlaceName by mutableStateOf(
    "${areaSpec.name.substringBefore(" (")} • ${areaSpec.buildingNames.firstOrNull() ?: world.mapSectors.firstOrNull() ?: "Central Sector"}"
  )
  var selectedElementOverride by mutableStateOf<ArenaDamageType?>(null)
  var hudBossArmorRatio by mutableFloatStateOf(0f)
  var hudBossImmuneSummary by mutableStateOf<String?>(null)
  var hudLastImmunityAlert by mutableStateOf<String?>(null)
  val hudActiveDamageType: ArenaDamageType
    get() = activeWeaponDamageType()

  private val accentColor = Color(areaSpec.accentHex)
  val matchRules = progression.effectiveMatchRules()

  init {
    setupWorldSections()
    setupBuildingsAndTraps()
    setupVerdanskInteractiveWorld()
    spawnLobbyBots()
    spawnAreaCollectibles()
    // Deploy Healing Cat Companions (Tom, Tom's Twin, Orange Zeena, Felix, Jeffery) around operator
    val equippedCatIds = progression.activeHealingCatIds.ifEmpty { listOf("cat_tom_tabby") }
    equippedCatIds.forEachIndexed { idx, catId ->
      val spec = HealingCatCatalog.byId(catId) ?: return@forEachIndexed
      val ang = idx * (2f * PI.toFloat() / equippedCatIds.size.coerceAtLeast(1))
      activeHealingCats.add(
        ArenaHealingCatCompanion(
          spec = spec,
          x = playerX + cos(ang) * 0.13f,
          y = playerY + sin(ang) * 0.13f,
          healCooldownTicks = 45f + idx * 32f,
        )
      )
      catHealingDoneMap[spec.id] = 0
    }
    // Deploy Guardian Dog Companions (Rocxie, Trixie) around operator
    val equippedDogIds = progression.activeDogCompanionIds.ifEmpty { listOf("dog_rocxie", "dog_trixie") }
    equippedDogIds.forEachIndexed { idx, dogId ->
      val spec = DogCompanionCatalog.byId(dogId) ?: return@forEachIndexed
      val ang = (idx * PI.toFloat()) + (PI.toFloat() * 0.5f)
      activeDogCompanions.add(
        ArenaDogCompanion(
          spec = spec,
          x = playerX + cos(ang) * 0.17f,
          y = playerY + sin(ang) * 0.17f,
          actionCooldownTicks = 45f + idx * 30f,
        )
      )
      dogDamageDoneMap[spec.id] = 0L
      dogShieldDoneMap[spec.id] = 0
    }
    // Seed active match perks from equipped Armory perks, ranked Perk Drinks & equipped Custom Perks
    armoryItems.filter { it.equipped && it.category == "perk" }.forEach { p ->
      val mappedId = when (p.id) {
        "perk_juggernaut" -> "perk_juggernog"
        "perk_overdrive" -> "perk_speed_cola"
        else -> p.id
      }
      if (!activeMatchPerkIds.contains(mappedId)) activeMatchPerkIds.add(mappedId)
    }
    MultiverseArsenalCatalog.perkDrinks.forEach { perk ->
      if (progression.perkRank(perk.id) > 0 && !activeMatchPerkIds.contains(perk.id)) {
        activeMatchPerkIds.add(perk.id)
      }
    }
    progression.equippedCustomPerkIds.forEach { customId ->
      if (!activeMatchPerkIds.contains(customId)) activeMatchPerkIds.add(customId)
    }
    emitVoiceCue("char_spawn")
    // Configure Multiplayer Mode Specific Objectives
    hudMpTargetScore = when (modeId) {
      "mp_tdm" -> 30
      "mp_kill_confirmed" -> 20
      "mp_free_for_all" -> 20
      "mp_domination" -> 100
      "mp_hardpoint" -> 100
      "mp_one_in_chamber" -> 15
      "mp_attack_undead" -> 90
      "mp_gun_game" -> 10
      else -> 25
    }
    hudMpLivesLeft = if (modeId == "mp_one_in_chamber") 3 else 0
    hudMpOitcAmmo = if (modeId == "mp_one_in_chamber") 1 else 0
    hudMpGunGameTier = 1
    if (modeId == "mp_gun_game") {
      val gunList = ProgressionCatalog.weapons
      val firstGun = gunList.firstOrNull()
      if (firstGun != null) {
        this.loadout = ArenaLoadoutStats.fromArmory(
          armory = armoryItems,
          fallbackAccent = accentColor,
          progression = progression,
          blueEssence = initialBlueEssence,
          weaponOverrideId = firstGun.id,
          activeModeId = modeId,
        )
        hudActiveWeaponName = this.loadout.weaponSpec.name
      }
    }
    val initialSection = sectionAt(playerX, playerY)
    hudCurrentSectionName = initialSection.name
    lastAnnouncedSectionId = initialSection.id
    val initialWave = maxOf(matchRules.startingWave, collectionLaunch.effectiveStartingWave).toLong().coerceAtLeast(1L)
    hudWave = initialWave
    spawnWave(initialWave)
    if (collectionLaunch.effectiveShieldMult > 1.005f) {
      inGameBonusMaxShield += (loadout.maxShield * (collectionLaunch.effectiveShieldMult - 1f)).roundToInt()
      hudShield = effectiveMaxShield()
    }
    val initVehicle = activeVehicleSpec
    if (initVehicle != null) {
      val vTier = (activeVehicleItem?.tier?.toInt() ?: 1).coerceAtLeast(1)
      val vStars = activeVehicleItem?.let { progression.armoryItemStar(it.id) } ?: 1
      val tierScale = 1f + (vTier - 1) * 0.08f + (vStars - 1) * 0.06f
      inGameBonusMaxShield += ((initVehicle.armorRating / 2).coerceAtLeast(30) * tierScale).roundToInt()
      inGameMoveMult = (inGameMoveMult * (1.0f + initVehicle.speedRating * 0.0008f + (vTier - 1) * 0.003f)).coerceAtMost(1.18f)
      when (initVehicle.id) {
        "vehicle_bank_transport" -> {
          inGameDiamondMult += 1.5f * tierScale
          inGameTuuCashMult += 1.5f * tierScale
        }
        "vehicle_rail_skimmer", "vehicle_ishimura_tram", "vehicle_edenian_chariot" -> {
          manaMax = (manaMax + 45f * tierScale).coerceAtMost(600f)
          manaCurrent = manaMax
          hudManaMax = manaMax
          hudMana = manaCurrent
        }
        "vehicle_stark_quinjet", "vehicle_republic_gunship", "vehicle_empire_subway_train" -> {
          inGameFireRateMult += 0.25f * tierScale
        }
        "vehicle_blacklight_apc", "vehicle_tranzit_bus" -> {
          inGameSiphonPerKill += (6 * tierScale).roundToInt()
        }
        "vehicle_arkham_tumbler" -> inGameBonusMaxShield += (45 * tierScale).roundToInt()
        "vehicle_san_fran_trolley" -> {
          inGameDiamondMult += 0.8f * tierScale
          inGameMoveMult = (inGameMoveMult * 1.06f).coerceAtMost(1.22f)
        }
        "vehicle_city_patrol_cruiser" -> {
          inGameBonusMaxShield += (30 * tierScale).roundToInt()
          inGameMoveMult = (inGameMoveMult * 1.05f).coerceAtMost(1.22f)
        }
        "vehicle_frontier_pickup" -> {
          inGameBonusMaxShield += (35 * tierScale).roundToInt()
          inGameTuuCashMult += 0.5f * tierScale
        }
        "vehicle_collection_nexus_crawler" -> {
          inGameBonusMaxShield += (80 * tierScale).roundToInt()
          inGameFireRateMult += 0.15f * tierScale
          inGameDiamondMult += 0.6f * tierScale
          inGameTuuCashMult += 0.6f * tierScale
        }
      }
      hudShield = effectiveMaxShield()
      postCallout("VEHICLE PARKED NEARBY: ${initVehicle.name.uppercase()} T$vTier/${vStars}★ (${initVehicle.specialAbility})!")
    } else {
      postCallout("${collectionLaunch.consoleProfile.shortTag} [${collectionLaunch.hudSourceTag}] • ${collectionLaunch.gameProfile.signatureAbilityName}")
    }
  }

  fun isWonderBoostedForCurrentMap(kind: WonderWeaponKind): Boolean {
    return kind.isBoostedForMap(
      areaId = progression.activeAreaId,
      areaName = areaSpec.name,
      worldId = world.id,
      areaWonderName = customAreaSpec?.wonderWeapon.orEmpty(),
    )
  }

  fun activeWeaponDamageType(): ArenaDamageType {
    selectedElementOverride?.let { return it }
    val wonder = activeWonderWeapon
    if (wonder != null) {
      return when (wonder) {
        WonderWeaponKind.STAFF_SAND, WonderWeaponKind.STAFF_PAST_SAND -> ArenaDamageType.SAND
        WonderWeaponKind.STAFF_CRYO, WonderWeaponKind.STAFF_PAST_ICE, WonderWeaponKind.BOW_WOLF_KINGS -> ArenaDamageType.CRYO
        WonderWeaponKind.STAFF_THERMAL, WonderWeaponKind.STAFF_PAST_FIRE, WonderWeaponKind.BOW_FIRE_RUNE, WonderWeaponKind.SWORD_CRUCIBLE_BLADE, WonderWeaponKind.KF_MICROWAVE_RAIL, WonderWeaponKind.MK_SPEAR_KRAKEN -> ArenaDamageType.THERMAL
        WonderWeaponKind.STAFF_BIO, WonderWeaponKind.H1Z1_AIRDROP_STRIKER -> ArenaDamageType.BIO
        WonderWeaponKind.STAFF_ARC, WonderWeaponKind.STAFF_PAST_LIGHTNING, WonderWeaponKind.BOW_STORM_KREEMAHM, WonderWeaponKind.SWORD_FULGOR_RUNIC, WonderWeaponKind.MARVEL_MJOLNIR_SHIELD -> ArenaDamageType.ENERGY
        WonderWeaponKind.STAFF_KINETIC, WonderWeaponKind.STAFF_PAST_WIND, WonderWeaponKind.BOW_WRATH_ANCIENTS, WonderWeaponKind.SWORD_KYBER_DUAL, WonderWeaponKind.MARVEL_ADAMANTIUM_CLAWS -> ArenaDamageType.KINETIC
        WonderWeaponKind.STAFF_VOID, WonderWeaponKind.STAFF_PAST_VOID, WonderWeaponKind.BOW_VOID_DEMON, WonderWeaponKind.SWORD_APOTHICON -> ArenaDamageType.VOID
        WonderWeaponKind.CRUCIBLE_BFG, WonderWeaponKind.SW_MAUL_DUAL_SABER -> ArenaDamageType.THERMAL
        WonderWeaponKind.CHRONO_ZAT, WonderWeaponKind.GATE_HORIZON_CANNON, WonderWeaponKind.DS_PLASMA_CUTTER -> ArenaDamageType.CRYO
        WonderWeaponKind.BLACKLIGHT_WHIP, WonderWeaponKind.MERCER_BIOCLAW_SWARM -> ArenaDamageType.BIO
        WonderWeaponKind.STARBLADE_BOOMERANG, WonderWeaponKind.SWORD_KEEPER -> ArenaDamageType.KINETIC
        else -> ArenaDamageType.ENERGY
      }
    }
    return when {
      loadout.ammoModId in setOf("cryo_stasis", "nitrogen_subzero", "staff_cryo") || loadout.ammoModId.contains("cryo") || loadout.ammoModId.contains("nitrogen") -> ArenaDamageType.CRYO
      loadout.ammoModId in setOf("arc_chain", "tesla_hv", "suckerpunch_infamous_conduit", "staff_arc") || loadout.ammoModId.contains("arc") || loadout.ammoModId.contains("tesla") || loadout.ammoModId.contains("conduit") || loadout.ammoModId.contains("insomniac") -> ArenaDamageType.ENERGY
      loadout.ammoModId in setOf("vampiric_bio", "acid_venom", "staff_bio") || loadout.ammoModId.contains("bio") || loadout.ammoModId.contains("acid") || loadout.ammoModId.contains("venom") -> ArenaDamageType.BIO
      loadout.ammoModId in setOf("incendiary_core", "plasma_scorched", "bioware_ea_mass_plasma", "staff_thermal") || loadout.ammoModId.contains("incendiary") || loadout.ammoModId.contains("plasma") || loadout.ammoModId.contains("thermal") || loadout.ammoModId.contains("bioware") -> ArenaDamageType.THERMAL
      loadout.ammoModId in setOf("sand_abrasive", "desert_glass", "staff_sand") || loadout.ammoModId.contains("sand") || loadout.ammoModId.contains("glass") -> ArenaDamageType.SAND
      loadout.ammoModId in setOf("void_singularity", "remedy_valve_abyss_sand", "staff_void") || loadout.ammoModId.contains("void") || loadout.ammoModId.contains("singularity") || loadout.ammoModId.contains("remedy") -> ArenaDamageType.VOID
      loadout.ammoModId in setOf("standard_core", "ap_sabot", "rocksteady_wb_arkham", "rock_slug", "staff_kinetic") || loadout.ammoModId.contains("kinetic") || loadout.ammoModId.contains("sabot") || loadout.ammoModId.contains("arkham") || loadout.ammoModId.contains("rock") || loadout.ammoModId.contains("rocksteady") -> ArenaDamageType.KINETIC
      loadout.ammoModId.contains("activision") || loadout.ammoModId.contains("omni") -> ArenaDamageType.entries.random()
      loadout.weaponSpec.id in setOf("wpn_crucible_cannon", "wpn_hellbreaker_cannon", "wpn_olympian_spear", "wpn_mk_kunai") -> ArenaDamageType.THERMAL
      loadout.weaponSpec.id in setOf("wpn_blacklight_carbine", "wpn_h1z1_ar15") -> ArenaDamageType.BIO
      loadout.weaponSpec.id in setOf("wpn_chrono_repeater", "wpn_ds_plasma_cutter") -> ArenaDamageType.CRYO
      loadout.weaponSpec.id in setOf("wpn_starblade_lancer", "wpn_marvel_striker") -> ArenaDamageType.KINETIC
      loadout.weaponSpec.id in setOf("wpn_pulse_carbine", "wpn_plasma_scatter", "wpn_arc_amp", "wpn_ship_phaser", "wpn_sw_dc15") -> ArenaDamageType.ENERGY
      else -> ArenaDamageType.KINETIC
    }
  }

  fun cycleElementalPrism(): ArenaDamageType {
    val cycle = listOf<ArenaDamageType?>(null) + ArenaDamageType.entries
    val curIdx = cycle.indexOf(selectedElementOverride).coerceAtLeast(0)
    selectedElementOverride = cycle[(curIdx + 1) % cycle.size]
    val active = activeWeaponDamageType()
    val label = if (selectedElementOverride == null) "AUTO (${active.label.uppercase()})" else active.label.uppercase()
    postCallout("PRISM FREQUENCY: $label")
    return active
  }

  fun damageImmunityChanceForWave(wave: Long): Float {
    val w = wave.coerceAtLeast(1L).toInt()
    val base = if (w <= 2) 0.02f else (0.05f + (w - 2) * 0.04f)
    val diffBonus = (collectionDifficulty.rank - 2).coerceAtLeast(0) * 0.03f
    val ngBonus = ngPlusSpec.tier * 0.03f
    return (base + diffBonus + ngBonus).coerceIn(0f, 0.35f)
  }

  fun rollImmunitiesForWave(wave: Long, isElite: Boolean, isBoss: Boolean, indexSeed: Int = 0): Set<ArenaDamageType> {
    if (progression.levelCustom.instagibMutator) return emptySet()
    val baseChance = damageImmunityChanceForWave(wave)
    val effectiveChance = when {
      isBoss -> (baseChance + 0.35f).coerceIn(0.35f, 0.96f)
      isElite -> (baseChance + 0.18f).coerceIn(0.18f, 0.92f)
      else -> baseChance
    }
    if (Random.nextFloat() >= effectiveChance) return emptySet()
    val allTypes = ArenaDamageType.entries
    val first = allTypes[(Random.nextInt(allTypes.size) + indexSeed) % allTypes.size]
    val dualChance = ((wave - 3L).coerceAtLeast(0L) * 0.07f + ngPlusSpec.tier * 0.08f).coerceIn(0f, 0.45f)
    return if ((isBoss || wave >= 4L) && Random.nextFloat() < dualChance) {
      val second = allTypes[(first.ordinal + 1 + Random.nextInt(allTypes.size - 1)) % allTypes.size]
      setOf(first, second)
    } else {
      setOf(first)
    }
  }

  fun sectionAt(x: Float, y: Float): ArenaMapSection {
    val col = (x / ARENA_SECTION_SIZE).toInt().coerceIn(0, 2)
    val row = (y / ARENA_SECTION_SIZE).toInt().coerceIn(0, 2)
    return mapSections.firstOrNull { it.col == col && it.row == row }
      ?: mapSections.firstOrNull()
      ?: ArenaMapSection(
        id = "sec_1_1",
        col = 1,
        row = 1,
        name = areaSpec.name.substringBefore(" ("),
        biomeTag = "CENTER",
        minX = 8f,
        maxX = 16f,
        minY = 8f,
        maxY = 16f,
        groundTintHex = 0xFF10182C,
        accentHex = areaSpec.accentHex,
        floorStyle = SectionFloorStyle.TECH,
        archetypes = listOf("trooper", "mech"),
      )
  }

  private fun isOpenGateway(coord: Float): Boolean {
    val centers = floatArrayOf(4.0f, 12.0f, 20.0f)
    for (c in centers) {
      if (kotlin.math.abs(coord - c) <= ARENA_BORDER_HALF_GATE) return true
    }
    return false
  }

  private fun setupWorldSections() {
    mapSections.clear()
    val isCrossoverWorld = world.id in setOf("mr_crossover_nexus", "campaign_origins") ||
      areaSpec.id in setOf("area_mended_convergence", "area_campaign_nexus", "area_hero_frontier")
    val isStarWarsWorld = world.id == "sector_star_wars_nexus" || areaSpec.id == "area_star_wars_nexus"
    val isBankVaultArea = areaSpec.id.contains("bank", ignoreCase = true) || areaSpec.id.contains("vault", ignoreCase = true)
    data class SectionTemplate(
      val name: String,
      val biome: String,
      val groundHex: Long,
      val accentHex: Long,
      val style: SectionFloorStyle,
      val arch: List<String>,
    )
    val templates: List<SectionTemplate> = when {
      isBrickVerseMap -> listOf(
        SectionTemplate("Brick Cryo Hoth Baseplate", "BRICK CRYO NW", 0xFF0E3C66, 0xFF40C4FF, SectionFloorStyle.CRYO, listOf("trooper", "stormtrooper")),
        SectionTemplate("Netherrealm Lego Lava Bridge", "BRICK FORGE N", 0xFF6B1E0D, 0xFFFF9100, SectionFloorStyle.FOUNDRY, listOf("mk_shokan", "mech")),
        SectionTemplate("Brick-Built Jedi Spire", "BRICK SOLAR NE", 0xFF634A0E, 0xFFFFD54F, SectionFloorStyle.SOLAR, listOf("b1_battle_droid", "sith_acolyte")),
        SectionTemplate("Arkham Stud Gargoyle Yard", "BRICK GOTHAM W", 0xFF143542, 0xFFFFD54F, SectionFloorStyle.URBAN, listOf("blackgate_enforcer", "arkham_thug")),
        SectionTemplate("Master Builder Stud Plaza", "LEGO HUB", 0xFF1B5E20, 0xFFFFD54F, SectionFloorStyle.TECH, listOf("trooper", "necromorph", "mech")),
        SectionTemplate("Infamous Plastic Conduit Grid", "BRICK SUBWAY E", 0xFF0B3D5C, 0xFF00E5FF, SectionFloorStyle.NEON, listOf("dup_conduit", "reaper_conduit")),
        SectionTemplate("Zombie Brick Graveyard", "BRICK ZOMBIE SW", 0xFF281938, 0xFF76FF03, SectionFloorStyle.BIO, listOf("necromorph", "gentek_mutant")),
        SectionTemplate("CoD Brick Bunker & Box", "BRICK COD S", 0xFF2B2418, 0xFFFFAB40, SectionFloorStyle.CRYPT, listOf("necromorph", "blackwatch")),
        SectionTemplate("Multiverse Brick Dimension Pad", "BRICK VOID SE", 0xFF2B124C, 0xFFE040FB, SectionFloorStyle.VOID, listOf("rift_phantom", "cosmic_raider")),
      )
      isGothamArkhamMap -> listOf(
        SectionTemplate("Gotham Harbor Glide Pier", "HARBOR NW", 0xFF0B3F3B, 0xFFFFD54F, SectionFloorStyle.CRYO, listOf("blackgate_enforcer", "arkham_thug")),
        SectionTemplate("Pioneers Bridge Steel Span", "BRIDGE N", 0xFF261E14, 0xFFFFAB40, SectionFloorStyle.FOUNDRY, listOf("arkham_thug", "joker_wild")),
        SectionTemplate("Wonder Tower Neon Spire", "WONDER NE", 0xFF151C36, 0xFF40C4FF, SectionFloorStyle.SOLAR, listOf("blackgate_enforcer", "mech")),
        SectionTemplate("Blackgate Chain-Link Cellblock", "BLACKGATE W", 0xFF101824, 0xFF00E5FF, SectionFloorStyle.URBAN, listOf("blackgate_enforcer", "arkham_thug")),
        SectionTemplate("Gotham Harbor & Batcave Plinth", "GOTHAM HUB", 0xFF0E443E, 0xFFFFD54F, SectionFloorStyle.TECH, listOf("arkham_thug", "joker_wild", "blackgate_enforcer")),
        SectionTemplate("Ace Chemicals Harbor Docks", "CHEMICALS E", 0xFF0F261A, 0xFF00E676, SectionFloorStyle.NEON, listOf("joker_wild", "dup_conduit")),
        SectionTemplate("Arkham Botanical Greenhouse", "ASYLUM SW", 0xFF102418, 0xFF76FF03, SectionFloorStyle.BIO, listOf("gentek_mutant", "arkham_thug")),
        SectionTemplate("Monarch Theatre Crime Alley", "ALLEY S", 0xFF1B1522, 0xFFFF3D71, SectionFloorStyle.CRYPT, listOf("joker_wild", "blackgate_enforcer")),
        SectionTemplate("Iceberg Lounge Sub-Basement", "LOUNGE SE", 0xFF0E1D33, 0xFF40C4FF, SectionFloorStyle.VOID, listOf("blackgate_enforcer", "mech")),
      )
      isBlacklightMap -> listOf(
        SectionTemplate("Water Hive Geodesic Bay", "HIVE NW", 0xFF0A2430, 0xFF00E5FF, SectionFloorStyle.CRYO, listOf("water_hive_swarm", "blackwatch")),
        SectionTemplate("Gentek Bio-Tendril Atrium", "GENTEK N", 0xFF281612, 0xFFFF6D00, SectionFloorStyle.FOUNDRY, listOf("gentek_mutant", "blackwatch")),
        SectionTemplate("Elizabeth Greene Beacon Dome", "BEACON NE", 0xFF26121A, 0xFFFF3D71, SectionFloorStyle.SOLAR, listOf("water_hive_swarm", "gentek_mutant")),
        SectionTemplate("Blackwatch Fuel Yard", "FUEL W", 0xFF181A22, 0xFFFFAB40, SectionFloorStyle.URBAN, listOf("blackwatch", "mech")),
        SectionTemplate("Red-Zone Times Square Core", "RED-ZONE HUB", 0xFF22141C, 0xFFFF3D71, SectionFloorStyle.TECH, listOf("gentek_mutant", "blackwatch", "water_hive_swarm")),
        SectionTemplate("Liberty Viaduct Metro", "LIBERTY E", 0xFF101D2A, 0xFF40C4FF, SectionFloorStyle.NEON, listOf("blackwatch", "dup_conduit")),
        SectionTemplate("Bloodtox Pumping Trench", "BLOODTOX SW", 0xFF241114, 0xFFFF5722, SectionFloorStyle.BIO, listOf("gentek_mutant", "necromorph")),
        SectionTemplate("Blacklight Quarantine Pit", "QUARANTINE S", 0xFF1D1020, 0xFFE040FB, SectionFloorStyle.CRYPT, listOf("water_hive_swarm", "blackwatch")),
        SectionTemplate("Origins Hydra Spire Channel", "HYDRA SE", 0xFF0D202B, 0xFF00E5FF, SectionFloorStyle.VOID, listOf("water_hive_swarm", "rift_phantom")),
      )
      isDestinyMap -> listOf(
        SectionTemplate("Cosmodrome Snowy Wall", "COSMODROME NW", 0xFF122334, 0xFF80D8FF, SectionFloorStyle.CRYO, listOf("trooper", "ultron_sentry")),
        SectionTemplate("Moon Hellmouth Hive Pit", "HELLMOUTH N", 0xFF241414, 0xFFFF5722, SectionFloorStyle.FOUNDRY, listOf("necromorph", "slasher")),
        SectionTemplate("Speaker's Solar Observatory", "SPEAKER NE", 0xFF241E0F, 0xFFFFD54F, SectionFloorStyle.SOLAR, listOf("cosmic_raider", "mech")),
        SectionTemplate("European Dead Zone Shard", "EDZ W", 0xFF142218, 0xFF00E676, SectionFloorStyle.URBAN, listOf("trooper", "blackwatch")),
        SectionTemplate("The Last City Tower Plaza", "TOWER HUB", 0xFF182436, 0xFFFFD54F, SectionFloorStyle.TECH, listOf("cosmic_raider", "ultron_sentry", "trooper")),
        SectionTemplate("Vault of Glass Conflux Grid", "VOG CONFLUX E", 0xFF161333, 0xFFE040FB, SectionFloorStyle.NEON, listOf("clockwork_automaton", "ultron_sentry")),
        SectionTemplate("Black Garden Overgrown Ruins", "GARDEN SW", 0xFF132418, 0xFF76FF03, SectionFloorStyle.BIO, listOf("clockwork_automaton", "gentek_mutant")),
        SectionTemplate("Gorgon Maze Oracle Crypt", "ORACLE S", 0xFF1A1228, 0xFFB388FF, SectionFloorStyle.CRYPT, listOf("rift_phantom", "clockwork_automaton")),
        SectionTemplate("Traveler Light Singularity", "LIGHT SE", 0xFF141E38, 0xFF00E5FF, SectionFloorStyle.VOID, listOf("cosmic_raider", "rift_phantom")),
      )
      isJustCauseMap -> listOf(
        SectionTemplate("Sirocco Coastal Beacon", "COAST NW", 0xFF0F2D3A, 0xFF40C4FF, SectionFloorStyle.CRYO, listOf("trooper", "blackwatch")),
        SectionTemplate("Black Hand Fuel Refinery", "REFINERY N", 0xFF29140E, 0xFFFF3D71, SectionFloorStyle.FOUNDRY, listOf("blackwatch", "mech")),
        SectionTemplate("Insula Draconis Sky-Spire", "SPIRE NE", 0xFF241B0D, 0xFFFFD54F, SectionFloorStyle.SOLAR, listOf("trooper", "mech")),
        SectionTemplate("Citate Di Ravello Marina", "MARINA W", 0xFF122C2A, 0xFF00E676, SectionFloorStyle.URBAN, listOf("blackwatch", "trooper")),
        SectionTemplate("Medici Rebel Harbor Plaza", "MEDICI HUB", 0xFF143126, 0xFFFF3D71, SectionFloorStyle.TECH, listOf("blackwatch", "trooper", "mech")),
        SectionTemplate("Bavarium Offshore Rig", "BAVARIUM E", 0xFF0F2233, 0xFF00E5FF, SectionFloorStyle.NEON, listOf("ultron_sentry", "trooper")),
        SectionTemplate("Solis Jungle Temple Strip", "JUNGLE SW", 0xFF132614, 0xFF76FF03, SectionFloorStyle.BIO, listOf("gentek_mutant", "blackwatch")),
        SectionTemplate("Cordillera Chaos Ridge", "RIDGE S", 0xFF221512, 0xFFFFAB40, SectionFloorStyle.CRYPT, listOf("blackwatch", "rusher")),
        SectionTemplate("Eden Airship Sky Fortress", "EDEN SE", 0xFF1A1630, 0xFFE040FB, SectionFloorStyle.VOID, listOf("cosmic_raider", "mech")),
      )
      isEmpireCityMap -> listOf(
        SectionTemplate("Gotham Harbor Viaduct", "VIADUCT NW", 0xFF231822, 0xFFFF6D00, SectionFloorStyle.FOUNDRY, listOf("blackgate_enforcer", "dup_conduit")),
        SectionTemplate("Gentek Bio-Tendril Lab", "GENTEK N", 0xFF1F1612, 0xFFFF6D00, SectionFloorStyle.BIO, listOf("gentek_mutant", "blackwatch")),
        SectionTemplate("Water Hive Geodesic Dome", "HIVE DOME NE", 0xFF0A202D, 0xFF00E5FF, SectionFloorStyle.NEON, listOf("water_hive_swarm", "cosmic_raider")),
        SectionTemplate("Blackgate Chain-Link Yard", "BLACKGATE W", 0xFF121824, 0xFF40C4FF, SectionFloorStyle.URBAN, listOf("blackgate_enforcer", "reaper_conduit")),
        SectionTemplate("Rebuilt Empire City Plaza", "EMPIRE HUB", 0xFF0B1F2E, 0xFF00E5FF, SectionFloorStyle.TECH, listOf("reaper_conduit", "dup_conduit", "blackwatch")),
        SectionTemplate("Electric Subway Rail District", "SUBWAY E", 0xFF0A2229, 0xFF29B6F6, SectionFloorStyle.NEON, listOf("dup_conduit", "trooper")),
        SectionTemplate("TUU CoD Stories Bunker", "BUNKER SW", 0xFF191B24, 0xFFFFD54F, SectionFloorStyle.CRYPT, listOf("necromorph", "slasher")),
        SectionTemplate("Edenian Living Forest Annex", "EDENIA S", 0xFF0F2116, 0xFF00E676, SectionFloorStyle.BIO, listOf("mk_tarkatan", "gentek_mutant")),
        SectionTemplate("Neon Hologram Cube Terminal", "HOLOGRAM SE", 0xFF15122B, 0xFFFF9100, SectionFloorStyle.VOID, listOf("rift_phantom", "dup_conduit")),
      )
      isMkOnslaughtMap -> listOf(
        SectionTemplate("Lin Kuei Cryo Sanctum", "LIN KUEI NW", 0xFF0C1E2B, 0xFF00E5FF, SectionFloorStyle.CRYO, listOf("mk_cyber_lin_kuei", "trooper")),
        SectionTemplate("Netherrealm Fire Gardens", "SHIRAI N", 0xFF28100A, 0xFFFF5722, SectionFloorStyle.FOUNDRY, listOf("mk_tarkatan", "mk_shokan")),
        SectionTemplate("Earthrealm Wu Shi Courtyard", "WU SHI NE", 0xFF231A09, 0xFFFFD54F, SectionFloorStyle.SOLAR, listOf("mk_shokan", "trooper")),
        SectionTemplate("Edenian Living Forest", "EDENIA W", 0xFF101D14, 0xFF00E676, SectionFloorStyle.BIO, listOf("mk_tarkatan", "necromorph")),
        SectionTemplate("Shao Kahn Outworld Coliseum", "COLISEUM", 0xFF220A14, 0xFFFF3D71, SectionFloorStyle.TECH, listOf("mk_tarkatan", "mk_shokan", "mk_cyber_lin_kuei")),
        SectionTemplate("Cyber Lin Kuei Assembly", "CYBER E", 0xFF0A1D26, 0xFF00E5FF, SectionFloorStyle.NEON, listOf("mk_cyber_lin_kuei", "mech")),
        SectionTemplate("Dead Pool Acid Canal", "ACID SW", 0xFF14210D, 0xFF76FF03, SectionFloorStyle.BIO, listOf("mk_tarkatan", "zed_cyst")),
        SectionTemplate("Shang Tsung Flesh Pits", "FLESH S", 0xFF1E0B1A, 0xFFE040FB, SectionFloorStyle.CRYPT, listOf("mk_shokan", "slasher")),
        SectionTemplate("Kronika Hourglass Void", "HOURGLASS SE", 0xFF161028, 0xFFFFD54F, SectionFloorStyle.VOID, listOf("mk_cyber_lin_kuei", "mk_shokan")),
      )
      isDeadSpace3 -> listOf(
        SectionTemplate("Tau Volantis Glacier Ridge", "GLACIER NW", 0xFF0E2333, 0xFF80D8FF, SectionFloorStyle.CRYO, listOf("ds_leaper", "necromorph")),
        SectionTemplate("Sovereign Colonies Reactor", "SCG N", 0xFF221410, 0xFFFF5722, SectionFloorStyle.FOUNDRY, listOf("ds_brute", "necromorph")),
        SectionTemplate("C.M.S. Roanoke Orbital Deck", "ROANOKE NE", 0xFF121C2A, 0xFF00E5FF, SectionFloorStyle.TECH, listOf("ds_leaper", "necromorph")),
        SectionTemplate("Frozen Supply Airlock", "OUTPOST W", 0xFF0E1D28, 0xFF40C4FF, SectionFloorStyle.CRYO, listOf("ds_leaper", "ds_brute")),
        SectionTemplate("Rosetta Bio-Excavation Core", "ROSETTA HUB", 0xFF0D202C, 0xFF00E5FF, SectionFloorStyle.TECH, listOf("necromorph", "ds_leaper", "ds_brute")),
        SectionTemplate("Orbital Shuttle Docking Bay", "SHUTTLE E", 0xFF0E1B26, 0xFF00E676, SectionFloorStyle.NEON, listOf("ds_leaper", "necromorph")),
        SectionTemplate("Ice Cavern Stalker Nest", "CAVERN SW", 0xFF180E18, 0xFFFF3D71, SectionFloorStyle.CRYPT, listOf("ds_leaper", "ds_brute")),
        SectionTemplate("Alien Codex Excavation", "CODEX S", 0xFF1A1026, 0xFFE040FB, SectionFloorStyle.CRYPT, listOf("ds_brute", "necromorph")),
        SectionTemplate("Brethren Moon Convergence", "BRETHREN SE", 0xFF240B14, 0xFFFF1744, SectionFloorStyle.VOID, listOf("ds_brute", "ds_leaper")),
      )
      isDeadSpace2 -> listOf(
        SectionTemplate("Zero-G Cryo Spine Corridor", "ZERO-G NW", 0xFF0D1E2E, 0xFF40C4FF, SectionFloorStyle.CRYO, listOf("ds_leaper", "necromorph")),
        SectionTemplate("Sun-Struck Solar Array", "SOLAR N", 0xFF23180A, 0xFFFFAB40, SectionFloorStyle.SOLAR, listOf("ds_brute", "necromorph")),
        SectionTemplate("Church of Unitology Nave", "CHURCH NE", 0xFF1C1024, 0xFFFFD54F, SectionFloorStyle.CRYPT, listOf("necromorph", "ds_leaper")),
        SectionTemplate("Titan Elementary Quarantine", "SCHOOL W", 0xFF151822, 0xFFFF5252, SectionFloorStyle.URBAN, listOf("ds_leaper", "necromorph")),
        SectionTemplate("Titan Station Sprawl Concourse", "SPRAWL HUB", 0xFF0A1D2B, 0xFF00E5FF, SectionFloorStyle.TECH, listOf("necromorph", "ds_leaper", "ds_brute")),
        SectionTemplate("Ishimura Refit Bio-Dock", "REFIT E", 0xFF0D201A, 0xFF00E676, SectionFloorStyle.NEON, listOf("ds_leaper", "ds_brute")),
        SectionTemplate("Transit Tram Wreckage", "TRAM SW", 0xFF1B1014, 0xFFFF6D00, SectionFloorStyle.FOUNDRY, listOf("ds_brute", "necromorph")),
        SectionTemplate("GovSector Isolation Lock", "GOVSEC S", 0xFF180C18, 0xFFFF3D71, SectionFloorStyle.CRYPT, listOf("ds_brute", "ds_leaper")),
        SectionTemplate("Convergence Marker Eye", "MARKER SE", 0xFF240B16, 0xFFFF1744, SectionFloorStyle.VOID, listOf("ds_brute", "necromorph")),
      )
      isDeadSpace1v2 -> listOf(
        SectionTemplate("Morgue Cryo Specimen Bay", "MORGUE NW", 0xFF0D1E2B, 0xFF40C4FF, SectionFloorStyle.CRYO, listOf("ds_leaper", "necromorph")),
        SectionTemplate("Mining Deck Gravity Tethers", "MINING N", 0xFF24130D, 0xFFFF6D00, SectionFloorStyle.FOUNDRY, listOf("ds_brute", "necromorph")),
        SectionTemplate("Centrifuge Zero-G Rotor", "ROTOR NE", 0xFF1F160C, 0xFFFFD54F, SectionFloorStyle.SOLAR, listOf("ds_leaper", "ds_brute")),
        SectionTemplate("Hydroponics Growth Chamber", "HYDRO W", 0xFF0D2114, 0xFF00E676, SectionFloorStyle.BIO, listOf("necromorph", "ds_leaper")),
        SectionTemplate("Medical ICU & Hunter Lab", "MEDICAL HUB", 0xFF1C0C14, 0xFFFF3D71, SectionFloorStyle.TECH, listOf("necromorph", "ds_leaper", "ds_brute")),
        SectionTemplate("Aegis VII Colony Shuttle", "COLONY E", 0xFF101B28, 0xFF00E5FF, SectionFloorStyle.NEON, listOf("ds_leaper", "necromorph")),
        SectionTemplate("Pedestal Bio-Growth Hall", "HIVE SW", 0xFF1D0D14, 0xFFFF5252, SectionFloorStyle.BIO, listOf("ds_brute", "ds_leaper")),
        SectionTemplate("Aegis VII Cracked Crust", "CRUST S", 0xFF21120E, 0xFFFFAB40, SectionFloorStyle.CRYPT, listOf("ds_brute", "necromorph")),
        SectionTemplate("Red Marker Hive Mind Pit", "HIVE CORE SE", 0xFF240914, 0xFFFF1744, SectionFloorStyle.VOID, listOf("ds_brute", "ds_leaper")),
      )
      isDeadSpaceMap -> listOf(
        SectionTemplate("Zero-G ADS Cannon Deck", "ADS CANNON NW", 0xFF0D1E2E, 0xFF00E5FF, SectionFloorStyle.CRYO, listOf("ds_leaper", "necromorph")),
        SectionTemplate("Engineering Fuel Foundry", "ENGINE N", 0xFF24130D, 0xFFFF5722, SectionFloorStyle.FOUNDRY, listOf("ds_brute", "necromorph")),
        SectionTemplate("Bridge Command Atrium", "BRIDGE NE", 0xFF101C2E, 0xFF40C4FF, SectionFloorStyle.TECH, listOf("ds_leaper", "necromorph")),
        SectionTemplate("Cargo Bay Crate Labyrinth", "CARGO W", 0xFF161924, 0xFFFFAB40, SectionFloorStyle.URBAN, listOf("ds_leaper", "ds_brute")),
        SectionTemplate("USG Ishimura Flight Lounge", "ISHIMURA HUB", 0xFF0B1E2C, 0xFF00E5FF, SectionFloorStyle.TECH, listOf("necromorph", "ds_leaper", "ds_brute")),
        SectionTemplate("Tram Repair Neon Gantry", "TRAM E", 0xFF0A1D26, 0xFF00E676, SectionFloorStyle.NEON, listOf("ds_leaper", "necromorph")),
        SectionTemplate("Creator Sketch Cube Sector", "CUBE SW", 0xFF161828, 0xFF40C4FF, SectionFloorStyle.BIO, listOf("necromorph", "ds_brute")),
        SectionTemplate("Quarantine Specimen Hold", "HOLD S", 0xFF1C0C16, 0xFFFF3D71, SectionFloorStyle.CRYPT, listOf("ds_brute", "ds_leaper")),
        SectionTemplate("Marker 3A Containment Core", "MARKER SE", 0xFF220A14, 0xFFFF1744, SectionFloorStyle.VOID, listOf("ds_brute", "necromorph")),
      )
      isCodSeriesMap -> when {
        progression.activeAreaId.contains("waw_bo1") -> listOf(
          SectionTemplate("Moon Griffin Cryo Airlock", "MOON NW", 0xFF0E1D2C, 0xFF80D8FF, SectionFloorStyle.CRYO, listOf("necromorph", "trooper")),
          SectionTemplate("Kino Alley & Fire Trap", "KINO N", 0xFF22140D, 0xFFFF6D00, SectionFloorStyle.FOUNDRY, listOf("necromorph", "slasher")),
          SectionTemplate("Ascension Lunar Lander", "ASCENSION NE", 0xFF181C2B, 0xFFFFAB40, SectionFloorStyle.SOLAR, listOf("mech", "trooper")),
          SectionTemplate("Shi No Numa Swamp Hut", "SWAMP W", 0xFF0E1E14, 0xFF00E676, SectionFloorStyle.BIO, listOf("necromorph", "zed_gorefast")),
          SectionTemplate("Kino der Toten Theater", "KINO CORE", 0xFF19130E, 0xFFFF8F00, SectionFloorStyle.TECH, listOf("necromorph", "slasher", "mech")),
          SectionTemplate("Five Pentagon Defcon", "PENTAGON E", 0xFF0C1A2A, 0xFF00E5FF, SectionFloorStyle.NEON, listOf("trooper", "mech")),
          SectionTemplate("Shangri-La Pack Temple", "SHANGRI SW", 0xFF1B150B, 0xFFFFD54F, SectionFloorStyle.CRYPT, listOf("slasher", "necromorph")),
          SectionTemplate("Call of the Dead Lighthouse", "COTD S", 0xFF0E1D28, 0xFF40C4FF, SectionFloorStyle.CRYO, listOf("necromorph", "mech")),
          SectionTemplate("Der Riese Projector Core", "PROJECTOR SE", 0xFF1E0D26, 0xFFE040FB, SectionFloorStyle.VOID, listOf("mech", "necromorph")),
        )
        progression.activeAreaId.contains("bo2_tranzit") -> listOf(
          SectionTemplate("Mob Golden Gate Dock", "ALCATRAZ NW", 0xFF0F1B29, 0xFF40C4FF, SectionFloorStyle.CRYO, listOf("blackgate_enforcer", "necromorph")),
          SectionTemplate("Green Run Lava Highway", "LAVA N", 0xFF28100A, 0xFFFF5722, SectionFloorStyle.FOUNDRY, listOf("necromorph", "slasher")),
          SectionTemplate("Nuketown Backyard Bunker", "NUKETOWN NE", 0xFF241B0D, 0xFFFFD54F, SectionFloorStyle.SOLAR, listOf("trooper", "necromorph")),
          SectionTemplate("Die Rise Elevator Shaft", "DIE RISE W", 0xFF161922, 0xFFFFAB40, SectionFloorStyle.URBAN, listOf("slasher", "mech")),
          SectionTemplate("TranZit Bus Depot & Diner", "TRANZIT HUB", 0xFF21140E, 0xFFFF5722, SectionFloorStyle.TECH, listOf("necromorph", "slasher", "mech")),
          SectionTemplate("Town Bank & Pack Vault", "TOWN E", 0xFF0C2018, 0xFF00E676, SectionFloorStyle.NEON, listOf("necromorph", "trooper")),
          SectionTemplate("Farm Cornfield Cabin", "FARM SW", 0xFF121F12, 0xFF76FF03, SectionFloorStyle.BIO, listOf("necromorph", "slasher")),
          SectionTemplate("Buried Western Saloon", "BURIED S", 0xFF1C160C, 0xFFFFD54F, SectionFloorStyle.CRYPT, listOf("clockwork_automaton", "necromorph")),
          SectionTemplate("Origins Excavation Pylon", "ORIGINS SE", 0xFF180D24, 0xFFE040FB, SectionFloorStyle.VOID, listOf("mech", "necromorph")),
        )
        else -> listOf(
          SectionTemplate("Summit & Derail Tundra", "CRYO NW", 0xFF0E1D2C, 0xFF80D8FF, SectionFloorStyle.CRYO, listOf("trooper", "blackwatch")),
          SectionTemplate("Rust Oil Tower Refinery", "RUST N", 0xFF24150E, 0xFFFFAB40, SectionFloorStyle.FOUNDRY, listOf("blackwatch", "mech")),
          SectionTemplate("Highrise Helipad Roof", "HIGHRISE NE", 0xFF141E2E, 0xFFFFD54F, SectionFloorStyle.SOLAR, listOf("trooper", "blackgate_enforcer")),
          SectionTemplate("Terminal Airport Concourse", "TERMINAL W", 0xFF151924, 0xFF40C4FF, SectionFloorStyle.URBAN, listOf("trooper", "blackwatch")),
          SectionTemplate("Verdansk Superstore & Gulag", "WARZONE HUB", 0xFF0E1928, 0xFF00E5FF, SectionFloorStyle.TECH, listOf("blackwatch", "trooper", "mech")),
          SectionTemplate("Firing Range Neon Lane", "RANGE E", 0xFF0A1D24, 0xFF00E676, SectionFloorStyle.NEON, listOf("trooper", "dup_conduit")),
          SectionTemplate("Shipment Cargo Containers", "SHIPMENT SW", 0xFF181D26, 0xFFFFAB40, SectionFloorStyle.URBAN, listOf("blackwatch", "rusher")),
          SectionTemplate("Prison Showers Gulag", "GULAG S", 0xFF1B1218, 0xFFFF3D71, SectionFloorStyle.CRYPT, listOf("blackgate_enforcer", "mech")),
          SectionTemplate("Nuketown Exfil Chopper Pad", "EXFIL SE", 0xFF161028, 0xFFE040FB, SectionFloorStyle.VOID, listOf("mech", "blackwatch")),
        )
      }
      isH1z1Map -> listOf(
        SectionTemplate("Governor's Mansion Estate", "MANSION NW", 0xFF121C26, 0xFF80D8FF, SectionFloorStyle.CRYO, listOf("h1z1_raider", "necromorph")),
        SectionTemplate("The Dam Turbine Bridge", "DAM N", 0xFF21160F, 0xFFFFAB40, SectionFloorStyle.FOUNDRY, listOf("h1z1_raider", "zed_gorefast")),
        SectionTemplate("Military Airdrop Strip", "AIRDROP NE", 0xFF1D1C0E, 0xFFFFD54F, SectionFloorStyle.SOLAR, listOf("h1z1_raider", "blackwatch")),
        SectionTemplate("Cranberry Lake Cabins", "CRANBERRY W", 0xFF101D14, 0xFF76FF03, SectionFloorStyle.BIO, listOf("necromorph", "h1z1_raider")),
        SectionTemplate("Pleasant Valley Police HQ", "PV CENTER", 0xFF111E14, 0xFF76FF03, SectionFloorStyle.URBAN, listOf("h1z1_raider", "necromorph", "zed_gorefast")),
        SectionTemplate("Ranchito Taquito Docks", "RANCHITO E", 0xFF0C1D22, 0xFF00E5FF, SectionFloorStyle.NEON, listOf("h1z1_raider", "trooper")),
        SectionTemplate("Lone Pine Gas Station", "GAS RING SW", 0xFF132210, 0xFF00E676, SectionFloorStyle.BIO, listOf("zed_cyst", "h1z1_raider")),
        SectionTemplate("Kurama Medical Warehouse", "KURAMA S", 0xFF1B1214, 0xFFFF3D71, SectionFloorStyle.CRYPT, listOf("zed_gorefast", "h1z1_raider")),
        SectionTemplate("King of the Kill Safezone", "KOTK SE", 0xFF141826, 0xFFFFAB40, SectionFloorStyle.VOID, listOf("h1z1_raider", "mech")),
      )
      isMarvelMap -> listOf(
        SectionTemplate("Alkali Lake Weapon-X Cryo", "ALKALI NW", 0xFF0E1D2E, 0xFF40C4FF, SectionFloorStyle.CRYO, listOf("sentinel_titan", "hydra_trooper")),
        SectionTemplate("Wakanda Vibranium Forge", "WAKANDA N", 0xFF221410, 0xFFFFD54F, SectionFloorStyle.FOUNDRY, listOf("ultron_sentry", "hydra_trooper")),
        SectionTemplate("Sanctum Sanctorum Attic", "SANCTUM NE", 0xFF201028, 0xFFE040FB, SectionFloorStyle.SOLAR, listOf("cosmic_raider", "hydra_trooper")),
        SectionTemplate("Harlem Gamma Destruction", "GAMMA W", 0xFF0E2414, 0xFF00E676, SectionFloorStyle.BIO, listOf("hydra_trooper", "gentek_mutant")),
        SectionTemplate("S.H.I.E.L.D. Helicarrier Bridge", "AVENGERS HUB", 0xFF101C2C, 0xFF00E5FF, SectionFloorStyle.TECH, listOf("hydra_trooper", "ultron_sentry", "sentinel_titan")),
        SectionTemplate("Xavier X-Mansion Danger Room", "X-MEN E", 0xFF0C1D28, 0xFFFFD54F, SectionFloorStyle.NEON, listOf("sentinel_titan", "mech")),
        SectionTemplate("Genosha Mutant Containment", "GENOSHA SW", 0xFF1A0F24, 0xFFFF3D71, SectionFloorStyle.BIO, listOf("sentinel_titan", "hydra_trooper")),
        SectionTemplate("Asgard Bifrost Observatory", "ASGARD S", 0xFF1B160C, 0xFFFFD54F, SectionFloorStyle.CRYPT, listOf("cosmic_raider", "ultron_sentry")),
        SectionTemplate("Thanos Sanctuary Gauntlet", "INFINITY SE", 0xFF1D0C2A, 0xFFE040FB, SectionFloorStyle.VOID, listOf("cosmic_raider", "sentinel_titan")),
      )
      isSwPrequelsMap -> listOf(
        SectionTemplate("Mygeeto & Rhen Var Cryo", "CRYSTAL NW", 0xFF0D2030, 0xFF80D8FF, SectionFloorStyle.CRYO, listOf("b1_battle_droid", "super_battle_droid")),
        SectionTemplate("Mustafar Lava Refinery (Ep III)", "MUSTAFAR N", 0xFF261008, 0xFFFF5722, SectionFloorStyle.FOUNDRY, listOf("sith_acolyte", "super_battle_droid")),
        SectionTemplate("Geonosis Petranaki Arena (Ep II)", "GEONOSIS NE", 0xFF24180B, 0xFFFFAB40, SectionFloorStyle.SOLAR, listOf("b1_battle_droid", "droideka_shield")),
        SectionTemplate("Naboo Theed Generator Hangar (Ep I)", "NABOO W", 0xFF131D28, 0xFF00E676, SectionFloorStyle.URBAN, listOf("b1_battle_droid", "sith_acolyte")),
        SectionTemplate("Coruscant Jedi Temple (Ep III)", "CORUSCANT", 0xFF101B2E, 0xFFFFD54F, SectionFloorStyle.TECH, listOf("b1_battle_droid", "droideka_shield", "sith_acolyte")),
        SectionTemplate("Kamino Tipoca Cloning Lab (Ep II)", "KAMINO E", 0xFF0A1D2B, 0xFF00E5FF, SectionFloorStyle.NEON, listOf("droideka_shield", "super_battle_droid")),
        SectionTemplate("Felucia & Kashyyyk Shore", "KASHYYYK SW", 0xFF0E1E14, 0xFF76FF03, SectionFloorStyle.BIO, listOf("b1_battle_droid", "super_battle_droid")),
        SectionTemplate("Utapau Sinkhole Droid Dock", "UTAPAU S", 0xFF1A1424, 0xFFB388FF, SectionFloorStyle.CRYPT, listOf("droideka_shield", "sith_acolyte")),
        SectionTemplate("Invisible Hand Flagship Bridge", "SEPARATIST SE", 0xFF220A14, 0xFFFF1744, SectionFloorStyle.VOID, listOf("droideka_shield", "sith_acolyte")),
      )
      isKillingFloorMap -> listOf(
        SectionTemplate("Cryo Mortuary Wing", "MORTUARY NW", 0xFF0E1D24, 0xFF40C4FF, SectionFloorStyle.CRYO, listOf("zed_cyst", "zed_scrake")),
        SectionTemplate("Blast-Door Foundry", "FOUNDRY N", 0xFF231012, 0xFFFF5722, SectionFloorStyle.FOUNDRY, listOf("zed_gorefast", "zed_fleshpound")),
        SectionTemplate("Burning Paris Courtyard", "OUTBREAK NE", 0xFF221310, 0xFFFFAB40, SectionFloorStyle.SOLAR, listOf("zed_gorefast", "zed_scrake")),
        SectionTemplate("Flooded Subway Station", "SUBWAY W", 0xFF121820, 0xFF00E676, SectionFloorStyle.URBAN, listOf("zed_cyst", "zed_gorefast")),
        SectionTemplate("Horzine Biolab Trader Hub", "TRADER CORE", 0xFF1A0E14, 0xFFFF1744, SectionFloorStyle.TECH, listOf("zed_cyst", "zed_gorefast", "zed_scrake")),
        SectionTemplate("Decontam Neon Corridor", "DECONTAM E", 0xFF0A1D1B, 0xFF00E676, SectionFloorStyle.NEON, listOf("zed_cyst", "zed_scrake")),
        SectionTemplate("Specimen Vat Containment", "BIO VATS SW", 0xFF180D14, 0xFF76FF03, SectionFloorStyle.BIO, listOf("zed_cyst", "zed_fleshpound")),
        SectionTemplate("Blood-Lit Abattoir Vault", "ABATTOIR S", 0xFF200C12, 0xFFFF3D71, SectionFloorStyle.CRYPT, listOf("zed_gorefast", "zed_scrake")),
        SectionTemplate("Patriarch Containment Core", "ZED CORE SE", 0xFF1E0B14, 0xFFFF1744, SectionFloorStyle.VOID, listOf("zed_fleshpound", "zed_scrake")),
      )
      isBankVaultArea -> listOf(
        SectionTemplate("Titanium Diamond Vault", "VAULT NW", 0xFF0E1D2D, 0xFF40C4FF, SectionFloorStyle.CRYO, listOf("ultron_sentry", "mech")),
        SectionTemplate("Gold Bullion Foundry Mint", "MINT N", 0xFF211B09, 0xFFFFD54F, SectionFloorStyle.FOUNDRY, listOf("blackgate_enforcer", "mech")),
        SectionTemplate("Laser Security Annex", "LASER NE", 0xFF1F0C18, 0xFFFF3D71, SectionFloorStyle.SOLAR, listOf("ultron_sentry", "trooper")),
        SectionTemplate("Armored Convoy Hangar", "BANK W", 0xFF151822, 0xFFFFAB40, SectionFloorStyle.URBAN, listOf("blackgate_enforcer", "trooper")),
        SectionTemplate("Federal Central Bank Hub", "BANK CORE", 0xFF161A0E, 0xFFFFD54F, SectionFloorStyle.TECH, listOf("blackgate_enforcer", "ultron_sentry", "mech")),
        SectionTemplate("Emerald Treasury Vault", "VAULT E", 0xFF0A2018, 0xFF00E676, SectionFloorStyle.NEON, listOf("dup_conduit", "trooper")),
        SectionTemplate("Obsidian Safe Deposit Wing", "SAFE SW", 0xFF161124, 0xFFB388FF, SectionFloorStyle.CRYPT, listOf("clockwork_automaton", "mech")),
        SectionTemplate("Subterranean Bullion Reserve", "VAULT S", 0xFF1C170E, 0xFFFFD54F, SectionFloorStyle.FOUNDRY, listOf("blackgate_enforcer", "cosmic_raider")),
        SectionTemplate("Diamond Depository Vault", "VAULT SE", 0xFF0E1B28, 0xFF00E5FF, SectionFloorStyle.VOID, listOf("rift_phantom", "ultron_sentry")),
      )
      isStarWarsWorld -> listOf(
        SectionTemplate("Hoth Cryo Echo Base", "HOTH", 0xFF0D2030, 0xFF80D8FF, SectionFloorStyle.CRYO, listOf("stormtrooper", "super_battle_droid")),
        SectionTemplate("Mustafar Lava Foundry", "MUSTAFAR", 0xFF241008, 0xFFFF5722, SectionFloorStyle.FOUNDRY, listOf("sith_acolyte", "super_battle_droid")),
        SectionTemplate("Tatooine Twin-Sun Dunes", "TATOOINE", 0xFF241A0B, 0xFFFFD54F, SectionFloorStyle.SOLAR, listOf("stormtrooper", "beskar_mandalorian")),
        SectionTemplate("Jakku Starship Graveyard", "JAKKU", 0xFF1A1614, 0xFFFFAB40, SectionFloorStyle.URBAN, listOf("stormtrooper", "beskar_mandalorian")),
        SectionTemplate("Coruscant Jedi Temple", "CORUSCANT", 0xFF101B2E, 0xFF40C4FF, SectionFloorStyle.TECH, listOf("sith_acolyte", "beskar_mandalorian", "stormtrooper")),
        SectionTemplate("Death Star Trench", "DEATH STAR", 0xFF0E141C, 0xFF00E5FF, SectionFloorStyle.NEON, listOf("stormtrooper", "super_battle_droid")),
        SectionTemplate("Endor Shield Bunker", "ENDOR", 0xFF0E1E12, 0xFF76FF03, SectionFloorStyle.BIO, listOf("stormtrooper", "beskar_mandalorian")),
        SectionTemplate("Kamino Cloning Spire", "KAMINO", 0xFF101928, 0xFFB388FF, SectionFloorStyle.CRYPT, listOf("super_battle_droid", "sith_acolyte")),
        SectionTemplate("Starkiller Kyber Core", "STARKILLER", 0xFF1F0C18, 0xFFFF3D71, SectionFloorStyle.VOID, listOf("sith_acolyte", "beskar_mandalorian", "super_battle_droid")),
      )
      isCrossoverWorld -> listOf(
        SectionTemplate("Arkham Blackgate Wing", "GOTHAM", 0xFF10121D, 0xFFFFD54F, SectionFloorStyle.CRYPT, listOf("blackgate_enforcer", "arkham_thug", "joker_wild")),
        SectionTemplate("Der Riese Aether Lab", "BO3 LAB", 0xFF101C16, 0xFF00E676, SectionFloorStyle.FOUNDRY, listOf("necromorph", "mech", "slasher")),
        SectionTemplate("Metropolis Solar Spire", "KRYPTON", 0xFF121C33, 0xFF2979FF, SectionFloorStyle.SOLAR, listOf("ultron_sentry", "cosmic_raider", "mech")),
        SectionTemplate("Hove Beach & Algonquin", "GTA IV", 0xFF1C1710, 0xFFFFAB40, SectionFloorStyle.URBAN, listOf("blackgate_enforcer", "trooper", "arkham_thug")),
        SectionTemplate("${areaSpec.name.substringBefore(" (").take(18)} Core", "NEXUS HUB", 0xFF11192E, areaSpec.accentHex, SectionFloorStyle.TECH, listOf("trooper", "mech", "dup_conduit")),
        SectionTemplate("Empire City Conduit Grid", "INFAMOUS", 0xFF0A1D2B, 0xFF00E5FF, SectionFloorStyle.NEON, listOf("reaper_conduit", "dup_conduit", "trooper")),
        SectionTemplate("Blacklight Red Zone", "PROTOTYPE", 0xFF1E0B14, 0xFFFF3D71, SectionFloorStyle.BIO, listOf("water_hive_swarm", "blackwatch", "gentek_mutant")),
        SectionTemplate("Abyss Torch Sanctuary", "ABYSS", 0xFF181126, 0xFFB388FF, SectionFloorStyle.CRYPT, listOf("necromorph", "slasher", "clockwork_automaton")),
        SectionTemplate("Queens Symbiote Rift", "SPIDER-VERSE", 0xFF190E29, 0xFFE040FB, SectionFloorStyle.VOID, listOf("symbiote_stalker", "oscorp_goblin_drone", "rift_phantom")),
      )
      else -> {
        val baseBuildings = areaSpec.buildingNames + world.mapSectors
        val styles = listOf(
          SectionFloorStyle.CRYO,
          SectionFloorStyle.FOUNDRY,
          SectionFloorStyle.SOLAR,
          SectionFloorStyle.URBAN,
          SectionFloorStyle.TECH,
          SectionFloorStyle.NEON,
          SectionFloorStyle.BIO,
          SectionFloorStyle.CRYPT,
          SectionFloorStyle.VOID,
        )
        val grounds = listOf(
          0xFF0C1C29, 0xFF1B1410, 0xFF151E2E,
          0xFF131622, 0xFF10182C, 0xFF0B1C24,
          0xFF180D16, 0xFF161124, 0xFF121822,
        )
        val accents = listOf(
          0xFF80D8FF, 0xFFFF7043, 0xFFFFD54F,
          areaSpec.secondaryHex, areaSpec.accentHex, 0xFF00E5FF,
          0xFF76FF03, 0xFFB388FF, 0xFFE040FB,
        )
        val sectionArchPools = listOf(
          listOf(chooseArchetype(world.id, 1L, 0), "rift_phantom"),
          listOf(chooseArchetype(world.id, 2L, 1), "mech"),
          listOf(chooseArchetype(world.id, 2L, 2), "ultron_sentry"),
          listOf(chooseArchetype(world.id, 2L, 3), "trooper"),
          listOf(chooseArchetype(world.id, 1L, 0), chooseArchetype(world.id, 1L, 1)),
          listOf("dup_conduit", chooseArchetype(world.id, 2L, 2)),
          listOf("gentek_mutant", chooseArchetype(world.id, 2L, 1)),
          listOf("necromorph", chooseArchetype(world.id, 3L, 3)),
          listOf("cosmic_raider", chooseArchetype(world.id, 3L, 4)),
        )
        (0 until 9).map { idx ->
          val rawName = when (idx) {
            4 -> "${areaSpec.name.substringBefore(" (").take(16)} Central Hub"
            else -> baseBuildings.getOrNull(idx % baseBuildings.size.coerceAtLeast(1)) ?: "Section ${idx + 1}"
          }
          val tag = when (idx) {
            0 -> "NW CRYO"; 1 -> "N FORGE"; 2 -> "NE SOLAR"
            3 -> "W TRANSIT"; 4 -> "CENTER"; 5 -> "E CONDUIT"
            6 -> "SW BIO"; 7 -> "S CRYPT"; else -> "SE RIFT"
          }
          SectionTemplate(rawName, tag, grounds[idx], accents[idx], styles[idx], sectionArchPools[idx])
        }
      }
    }
    var idx = 0
    for (row in 0..2) {
      for (col in 0..2) {
        val tpl = templates[idx++]
        mapSections.add(
          ArenaMapSection(
            id = "sec_${col}_${row}",
            col = col,
            row = row,
            name = tpl.name,
            biomeTag = tpl.biome,
            minX = col * ARENA_SECTION_SIZE,
            maxX = (col + 1) * ARENA_SECTION_SIZE,
            minY = row * ARENA_SECTION_SIZE,
            maxY = (row + 1) * ARENA_SECTION_SIZE,
            groundTintHex = tpl.groundHex,
            accentHex = tpl.accentHex,
            floorStyle = tpl.style,
            archetypes = tpl.arch,
          )
        )
      }
    }
  }

  // Isolated Dynamic Event Multipliers (strictly separated by ArenaEventScope)
  fun playerEventDamageMult(): Float =
    if (hudActiveEventKind == ArenaDynamicEventKind.PLAYER_OVERCHARGE) 1.35f else 1.0f

  fun playerEventFireRateMult(): Float =
    if (hudActiveEventKind == ArenaDynamicEventKind.PLAYER_OVERCHARGE) 1.25f else 1.0f

  fun playerEventSpeedMult(): Float =
    if (hudActiveEventKind == ArenaDynamicEventKind.PLAYER_MOMENTUM) 1.18f else 1.0f

  fun playerEventDamageReduction(): Float =
    if (hudActiveEventKind == ArenaDynamicEventKind.PLAYER_AEGIS_REGEN) 0.25f else 0.0f

  fun playerEventShieldRegenPerSec(): Float =
    if (hudActiveEventKind == ArenaDynamicEventKind.PLAYER_AEGIS_REGEN) 6.0f else 0.0f

  fun enemyEventSpeedMult(): Float = when (hudActiveEventKind) {
    ArenaDynamicEventKind.ENEMY_FRENZY -> 1.38f
    ArenaDynamicEventKind.ENEMY_BLOODLUST -> 1.22f
    else -> 1.0f
  }

  fun enemyEventFireRateMult(): Float = when (hudActiveEventKind) {
    ArenaDynamicEventKind.ENEMY_FRENZY -> 1.35f
    ArenaDynamicEventKind.ENEMY_BLOODLUST -> 1.18f
    else -> 1.0f
  }

  fun enemyEventDamageMult(): Float = when (hudActiveEventKind) {
    ArenaDynamicEventKind.ENEMY_BLOODLUST -> 1.35f
    ArenaDynamicEventKind.ENEMY_IRONCLAD -> 1.25f
    else -> 1.0f
  }

  fun enemyEventIncomingDamageMult(): Float =
    if (hudActiveEventKind == ArenaDynamicEventKind.ENEMY_IRONCLAD) 0.65f else 1.0f

  fun worldEventDropScoreMult(): Long =
    if (hudActiveEventKind == ArenaDynamicEventKind.WORLD_ESSENCE_JACKPOT) 2L else 1L

  fun worldEventSupportRateMult(): Float =
    if (hudActiveEventKind == ArenaDynamicEventKind.WORLD_COMPANION_OVERDRIVE) 2.0f else 1.0f

  fun triggerDynamicEvent(kind: ArenaDynamicEventKind? = null) {
    val chosen = kind ?: run {
      val current = hudActiveEventKind
      val candidates = ArenaDynamicEventKind.entries.filter { it != current }
      candidates[Random.nextInt(candidates.size)]
    }
    hudActiveEventKind = chosen
    dynamicEventTicksLeft = chosen.durationSec * 60f
    dynamicEventCooldownTicks = 660f
    dynamicEventAuxAccum = 0f
    hudActiveEventSecLeft = chosen.durationSec
    postCallout("${chosen.scope.badgeLabel}: ${chosen.title.uppercase()} (${chosen.summary})")
  }

  fun cycleDynamicEvent() {
    val entries = ArenaDynamicEventKind.entries
    val cur = hudActiveEventKind
    val next = if (cur == null) entries.first() else entries[(entries.indexOf(cur) + 1) % entries.size]
    triggerDynamicEvent(next)
  }

  fun clearDynamicEvent() {
    hudActiveEventKind = null
    dynamicEventTicksLeft = 0f
    hudActiveEventSecLeft = 0
    dynamicEventAuxAccum = 0f
  }

  fun applyDamageToHostile(h: ArenaHostile, rawDamage: Int, damageType: ArenaDamageType): Boolean {
    if (rawDamage <= 0) return false
    if (damageType in h.immuneTypes) {
      // Sustained elemental pressure chips down enemy immunity timer faster
      h.immunityDecayTicks = (h.immunityDecayTicks - 26f).coerceAtLeast(0f)
      addSparkIfAllowed(h.x, h.y, damageType.color, 10f)
      val msg = "IMMUNE TO ${damageType.shortTag}!"
      if (hudLastImmunityAlert != msg) {
        hudLastImmunityAlert = msg
        postCallout("${h.bossName.ifBlank { h.archetype.uppercase() }} $msg (DECAYING / SWAP!)")
      }
      return false
    }
    val effectiveDamage = (rawDamage * enemyEventIncomingDamageMult()).roundToInt().coerceAtLeast(1)
    var remaining = effectiveDamage
    if (h.armor > 0) {
      val absorbed = minOf(h.armor, remaining)
      h.armor -= absorbed
      remaining -= absorbed
      if (h.armor == 0) {
        addSparkIfAllowed(h.x, h.y, Color(0xFFB0BEC5), 18f)
      }
    }
    if (remaining > 0) {
      h.hp -= remaining
    }
    hudDamageDealt += effectiveDamage.toLong()
    return true
  }

  fun placeDestinations(): List<ArenaPlaceDestination> {
    val out = mutableListOf<ArenaPlaceDestination>()
    val sectorCoords = listOf(
      Pair(ARENA_CENTER, ARENA_CENTER),
      Pair(ARENA_CENTER, 4.0f),
      Pair(20.0f, 12.0f),
      Pair(4.0f, 20.0f),
    )
    world.mapSectors.forEachIndexed { idx, sectorName ->
      val (sx, sy) = sectorCoords[idx % sectorCoords.size]
      out.add(
        ArenaPlaceDestination(
          id = "sector_$idx",
          label = sectorName,
          kind = "SECTOR",
          x = sx,
          y = sy,
          accent = accentColor,
        )
      )
    }
    mapSections.forEach { sec ->
      out.add(
        ArenaPlaceDestination(
          id = sec.id,
          label = "${sec.biomeTag}: ${sec.name}",
          kind = "SECTION",
          x = sec.centerX,
          y = sec.centerY,
          accent = Color(sec.accentHex),
        )
      )
    }
    buildings.forEach { b ->
      out.add(
        ArenaPlaceDestination(
          id = b.id,
          label = b.name,
          kind = "LANDMARK",
          x = b.x + b.width * 0.5f,
          y = b.y + b.height * 0.5f,
          accent = b.accentColor,
        )
      )
    }
    restCamps.forEach { camp ->
      out.add(
        ArenaPlaceDestination(
          id = camp.id,
          label = camp.name,
          kind = "CAMP",
          x = camp.x,
          y = camp.y,
          accent = Color(0xFF00E676),
        )
      )
    }
    if (modeId == "dmz") {
      out.add(
        ArenaPlaceDestination(
          id = "dmz_exfil",
          label = "Exfil Helipad",
          kind = "EXFIL",
          x = ARENA_CENTER,
          y = ARENA_CENTER - 2.4f,
          accent = Color(0xFF00E676),
        )
      )
    }
    out.add(
      ArenaPlaceDestination(
        id = "player_base_citadel",
        label = progression.playerBaseState.baseName,
        kind = "CITADEL",
        x = baseX,
        y = baseY,
        accent = Color(progression.playerBaseState.primaryHex),
      )
    )
    out.add(
      ArenaPlaceDestination(
        id = "outer_frontier",
        label = "North Border Bastion",
        kind = "FRONTIER",
        x = ARENA_CENTER,
        y = 0.75f,
        accent = Color(0xFFE040FB),
      )
    )
    undergroundPortals.forEach { ug ->
      out.add(
        ArenaPlaceDestination(
          id = ug.id,
          label = ug.name,
          kind = "UNDERGROUND",
          x = ug.x,
          y = ug.y,
          accent = ug.accentColor,
        )
      )
    }
    skyPlatforms.filter { !it.isBridge }.forEach { sp ->
      out.add(
        ArenaPlaceDestination(
          id = sp.id,
          label = sp.name,
          kind = "SKY",
          x = sp.x + sp.width * 0.5f,
          y = sp.y + sp.height * 0.5f,
          accent = sp.accentColor,
        )
      )
    }
    return out
  }

  fun travelToPlace(destId: String): Boolean {
    if (hudRunEnded) return false
    val dest = placeDestinations().firstOrNull { it.id == destId } ?: return false
    val enteredBuilding = buildings.firstOrNull { it.id == dest.id }
    val spawnX = if (enteredBuilding != null) (enteredBuilding.x + enteredBuilding.width * 0.5f) else dest.x
    val spawnY = if (enteredBuilding != null) (enteredBuilding.y + enteredBuilding.height * 0.62f) else dest.y
    playerX = spawnX.coerceIn(0.25f, ARENA_WORLD_SIZE - 0.25f)
    playerY = spawnY.coerceIn(0.25f, ARENA_WORLD_SIZE - 0.25f)
    playerVelX = 0f
    playerVelY = 0f
    dashVelX = 0f
    dashVelY = 0f
    activeZipLine = null
    hudOnZipline = false
    ridingTransitUnit = null
    camX = playerX - 0.5f
    camY = playerY - 0.5f
    dashInvulnTicks = maxOf(dashInvulnTicks, 30f)
    for (bi in 0 until arenaBots.size) {
      val bot = arenaBots.getOrNull(bi) ?: continue
      if (bot.isAllied) {
        val ang = bi * 1.1f
        bot.x = (playerX + cos(ang) * 0.16f).coerceIn(0.25f, ARENA_WORLD_SIZE - 0.25f)
        bot.y = (playerY + sin(ang) * 0.16f).coerceIn(0.25f, ARENA_WORLD_SIZE - 0.25f)
      }
    }
    activeHealingCats.forEachIndexed { i, c ->
      c.x = (playerX + cos(i.toFloat()) * 0.13f).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
      c.y = (playerY + sin(i.toFloat()) * 0.13f).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
    }
    activeDogCompanions.forEachIndexed { i, d ->
      d.x = (playerX + cos(i.toFloat() + 1.5f) * 0.16f).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
      d.y = (playerY + sin(i.toFloat() + 1.5f) * 0.16f).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
    }
    if (!hudInVehicle && activeVehicleSpec != null) {
      vehicleX = (playerX + 0.22f).coerceIn(0.25f, ARENA_WORLD_SIZE - 0.25f)
      vehicleY = (playerY + 0.22f).coerceIn(0.25f, ARENA_WORLD_SIZE - 0.25f)
    }
    if (enteredBuilding != null) {
      hudInsideBuildingId = enteredBuilding.id
      hudActiveBuildingName = if (enteredBuilding.explored) enteredBuilding.name else "${enteredBuilding.name} (BREACH INSIDE)"
    } else {
      hudInsideBuildingId = null
    }
    isOnRooftop = false
    rooftopBuildingId = null
    jumpOffsetZ = 0f
    playerVelZ = 0f
    isGrounded = true
    isFlying = false
    isGliding = false
    hudJumping = false
    hudFlying = false
    hudGliding = false
    isUnderground = dest.kind == "UNDERGROUND"
    isOnSkyPlatform = dest.kind == "SKY"
    skyPlatformId = if (isOnSkyPlatform) isCoordOnSkyPlatform(playerX, playerY)?.id else null
    if (isUnderground) {
      hudInWater = false
      hudInRestCamp = false
      hudActiveHazardLabel = null
      hudCurrentSectionName = "Underground Vault"
      ensureLayerGarrisonSpawned(-0.65f)
    } else if (isOnSkyPlatform) {
      hudInWater = false
      hudInRestCamp = false
      hudActiveHazardLabel = null
      hudCurrentSectionName = "Sky Realm • ${dest.label}"
      ensureLayerGarrisonSpawned(0.95f)
    } else {
      val sec = sectionAt(playerX, playerY)
      hudCurrentSectionName = sec.name
      lastAnnouncedSectionId = sec.id
    }
    hudPlayerAltitude = playerZ
    hudCurrentPlaceName = dest.label
    pulseRingRadius = 0.05f
    postCallout(
      if (enteredBuilding != null && !enteredBuilding.explored) "ENTERED ${enteredBuilding.name.uppercase()} — HOLD TO BREACH VAULT!"
      else if (enteredBuilding != null) "ENTERED INTERIOR: ${enteredBuilding.name.uppercase()}!"
      else "ARRIVED AT ${dest.kind}: ${dest.label.uppercase()}!"
    )
    return true
  }

  fun changeLoadoutWeaponInGame(weaponId: String): Boolean {
    val spec = ProgressionCatalog.weaponById(weaponId) ?: return false
    hudActiveWeaponName = spec.name
    loadout = ArenaLoadoutStats.fromArmory(
      armory = armoryItems,
      fallbackAccent = accentColor,
      progression = progression,
      blueEssence = hudScore,
      weaponOverrideId = weaponId,
      activeModeId = modeId,
    )
    if (!equippedWeaponIds.contains(weaponId)) {
      equippedWeaponIds.add(weaponId)
    }
    activeWeaponIndex = equippedWeaponIds.indexOf(weaponId).coerceAtLeast(0)
    postCallout("COMPUTER TERMINAL: EQUIPPED ${spec.name.uppercase()}")
    return true
  }

  fun changeMagicSpellInGame(spellId: String): Boolean {
    val spec = com.example.data.model.MultiverseSystemsCatalog.spellById(spellId)
    hudActiveSpellId = spec.id
    postCallout("COMPUTER TERMINAL: ACTIVE SPELL SET TO ${spec.name.uppercase()}")
    return true
  }

  fun changeDamageTypeInGame(type: ArenaDamageType): Boolean {
    selectedElementOverride = type
    postCallout("COMPUTER TERMINAL: ELEMENTAL PRISM SET TO ${type.label.uppercase()}")
    return true
  }

  fun changeLethalInGame(itemId: String): Boolean {
    val allEq = ProgressionCatalog.allEquipmentItems(progression.customEquipment)
    val spec = allEq.firstOrNull { it.id == itemId } ?: return false
    inGameLethalOverrideId = spec.id
    lethalCd = 0f
    hudLethalCdSec = 0
    postCallout("COMPUTER TERMINAL: LETHAL SET TO ${spec.name.uppercase()}")
    return true
  }

  fun changeTacticalInGame(itemId: String): Boolean {
    val allEq = ProgressionCatalog.allEquipmentItems(progression.customEquipment)
    val spec = allEq.firstOrNull { it.id == itemId } ?: return false
    inGameTacticalOverrideId = spec.id
    tacticalCd = 0f
    hudTacticalCdSec = 0
    postCallout("COMPUTER TERMINAL: TACTICAL SET TO ${spec.name.uppercase()}")
    return true
  }

  fun activateWonderInGame(wonderId: String): Boolean {
    val kind = WonderWeaponKind.entries.firstOrNull { it.id == wonderId } ?: return false
    collectWonderPickup(kind, com.example.data.model.CharacterRarity.LEGENDARY)
    return true
  }

  fun drinkPerkInGame(perkId: String): Boolean {
    val spec = MultiverseArsenalCatalog.perkDrinks.firstOrNull { it.id == perkId } ?: return false
    if (!activeMatchPerkIds.contains(spec.id)) {
      activeMatchPerkIds.add(spec.id)
    }
    perkDrinksCollected++
    inGameBonusMaxShield += 15
    hudShield = (hudShield + 40).coerceAtMost(effectiveMaxShield())
    overdriveTicks = maxOf(overdriveTicks, 180f)
    postCallout("PERK ACTIVATED: ${spec.name.uppercase()} (+15 MAX SHIELD)")
    return true
  }

  fun activeHudPerks(): List<HudPerkBadgeSpec> {
    val result = ArrayList<HudPerkBadgeSpec>(16)
    val seen = HashSet<String>(16)
    val drinksById = MultiverseArsenalCatalog.perkDrinks.associateBy { it.id }
    val customById = progression.customPerks.associateBy { it.id }
    val armoryById = armoryItems.filter { it.category == "perk" }.associateBy { it.id }

    activeMatchPerkIds.forEach { id ->
      if (!seen.add(id)) return@forEach
      val drink = drinksById[id]
      if (drink != null) {
        val rank = progression.perkRank(drink.id).coerceAtLeast(1)
        val short = drink.name.split(" ").take(2).joinToString("") { it.take(2).uppercase() }.take(4)
        result.add(
          HudPerkBadgeSpec(
            id = drink.id,
            name = drink.name,
            shortTag = short,
            isBottle = drink.container == PerkContainerType.BOTTLE,
            color = Color(drink.colorHex),
            rank = rank,
            summary = drink.summary,
          )
        )
        return@forEach
      }
      val custom = customById[id]
      if (custom != null) {
        result.add(
          HudPerkBadgeSpec(
            id = custom.id,
            name = custom.name,
            shortTag = custom.name.take(4).uppercase(),
            isBottle = true,
            color = Color(custom.accentHex),
            rank = custom.tier,
            summary = custom.description,
          )
        )
        return@forEach
      }
      val armoryPerk = armoryById[id]
      if (armoryPerk != null) {
        val parsedColor = runCatching { Color(android.graphics.Color.parseColor(armoryPerk.accentColorHex)) }
          .getOrElse { Color(0xFF00E676) }
        result.add(
          HudPerkBadgeSpec(
            id = armoryPerk.id,
            name = armoryPerk.name,
            shortTag = armoryPerk.name.take(4).uppercase(),
            isBottle = false,
            color = parsedColor,
            rank = armoryPerk.tier.toInt(),
            summary = armoryPerk.description,
          )
        )
      }
    }
    return result
  }

  fun toggleHealingCatInGame(catId: String): Boolean {
    val existing = activeHealingCats.firstOrNull { it.spec.id == catId }
    return if (existing != null) {
      activeHealingCats.remove(existing)
      postCallout("${existing.spec.name.uppercase()} DISMISSED FROM FIELD")
      true
    } else {
      val spec = com.example.data.model.HealingCatCatalog.byId(catId) ?: return false
      activeHealingCats.add(
        ArenaHealingCatCompanion(
          spec = spec,
          x = (playerX + 0.14f).coerceIn(0.24f, ARENA_WORLD_SIZE - 0.24f),
          y = (playerY + 0.14f).coerceIn(0.24f, ARENA_WORLD_SIZE - 0.24f),
          healCooldownTicks = spec.pulseIntervalSec * 60f,
        )
      )
      postCallout("${spec.name.uppercase()} DEPLOYED TO ARENA!")
      true
    }
  }

  fun toggleDogCompanionInGame(dogId: String): Boolean {
    val existing = activeDogCompanions.firstOrNull { it.spec.id == dogId }
    return if (existing != null) {
      activeDogCompanions.remove(existing)
      postCallout("${existing.spec.name.uppercase()} DISMISSED FROM FIELD")
      true
    } else {
      val spec = com.example.data.model.DogCompanionCatalog.byId(dogId) ?: return false
      activeDogCompanions.add(
        ArenaDogCompanion(
          spec = spec,
          x = (playerX + 0.18f).coerceIn(0.24f, ARENA_WORLD_SIZE - 0.24f),
          y = (playerY + 0.18f).coerceIn(0.24f, ARENA_WORLD_SIZE - 0.24f),
          actionCooldownTicks = spec.barkIntervalSec * 60f,
        )
      )
      postCallout("${spec.name.uppercase()} DEPLOYED TO ARENA!")
      true
    }
  }

  fun cameraOriginX(): Float = camX
  fun cameraOriginY(): Float = camY

  fun setCameraPerspective(perspective: CameraPerspective) {
    hudCameraPerspective = perspective
    cameraPitchBias = when (perspective) {
      CameraPerspective.FIRST_PERSON -> 0.04f + hudMultiCamPreset.pitchDelta
      CameraPerspective.THIRD_PERSON -> hudMultiCamPreset.pitchDelta
      CameraPerspective.TOP_DOWN -> 0f
    }
    if (perspective == CameraPerspective.TOP_DOWN) {
      cameraYawRad = -PI.toFloat() * 0.5f
    } else if (touchAimActive) {
      cameraYawRad = atan2(aimY, aimX)
    }
    manualCameraHoldTicks = 0f
    postCallout("CAMERA PERSPECTIVE: ${perspective.label.uppercase()}")
  }

  fun cycleCameraPerspective() {
    val entries = CameraPerspective.entries
    val next = entries[(hudCameraPerspective.ordinal + 1) % entries.size]
    setCameraPerspective(next)
  }

  fun selectMultiCameraPreset(preset: MultiCameraPreset) {
    hudMultiCamPreset = preset
    hudCameraZoomMult = preset.zoomMult
    cameraPitchBias = preset.pitchDelta
    if (preset == MultiCameraPreset.PIP_DUAL) {
      hudMultiCamPipEnabled = true
    }
    postCallout("MULTI-CAM: ${preset.label.uppercase()} (${preset.shortTag})")
  }

  fun cycleMultiCameraPreset() {
    val entries = MultiCameraPreset.entries
    val next = entries[(hudMultiCamPreset.ordinal + 1) % entries.size]
    selectMultiCameraPreset(next)
  }

  fun toggleMultiCamPip() {
    hudMultiCamPipEnabled = !hudMultiCamPipEnabled
    postCallout(if (hudMultiCamPipEnabled) "MULTI-CAM PiP FEED: ONLINE" else "MULTI-CAM PiP FEED: HIDDEN")
  }

  fun toggleCameraLockToAim() {
    hudCameraLockToAim = !hudCameraLockToAim
    postCallout(if (hudCameraLockToAim) "CAMERA YAW LOCKED TO AIM" else "FREE CAMERA ORBIT ENABLED")
  }

  fun effectiveCameraYawRad(): Float =
    if (hudCameraPerspective == CameraPerspective.TOP_DOWN) {
      -PI.toFloat() * 0.5f
    } else {
      cameraYawRad + hudMultiCamPreset.yawDeltaDeg * (PI.toFloat() / 180f)
    }

  fun adjustCameraLook(deltaYawRad: Float, deltaPitchBias: Float = 0f) {
    if (hudCameraPerspective == CameraPerspective.TOP_DOWN && kotlin.math.abs(deltaYawRad) > 0.0001f) {
      hudCameraPerspective = CameraPerspective.THIRD_PERSON
    }
    val sens = liveSettings.cameraLookSensitivity.coerceIn(0.4f, 2.5f)
    var nextYaw = cameraYawRad + deltaYawRad * sens
    while (nextYaw > PI.toFloat()) nextYaw -= (2f * PI.toFloat())
    while (nextYaw < -PI.toFloat()) nextYaw += (2f * PI.toFloat())
    cameraYawRad = nextYaw
    cameraPitchBias = (cameraPitchBias + deltaPitchBias).coerceIn(-0.22f, 0.25f)
    manualCameraHoldTicks = 180f
    if (hudCameraPerspective != CameraPerspective.TOP_DOWN && !touchAimActive) {
      val effYaw = effectiveCameraYawRad()
      aimX = cos(effYaw)
      aimY = sin(effYaw)
    }
  }

  fun adjustCameraZoom(delta: Float) {
    hudCameraZoomMult = (hudCameraZoomMult + delta).coerceIn(0.68f, 1.75f)
  }

  fun resetCameraRig() {
    cameraYawRad = -PI.toFloat() * 0.5f
    cameraPitchBias = hudMultiCamPreset.pitchDelta
    hudCameraZoomMult = hudMultiCamPreset.zoomMult
    manualCameraHoldTicks = 0f
    postCallout("CAMERA RIG RECENTERED NORTH")
  }

  private fun setupBuildingsAndTraps() {
    buildings.clear()
    traps.clear()
    defenseTurrets.clear()
    val areaSpec = progression.activeAreaSpec()
    val areaState = progression.areaState()
    val isBankVault = areaSpec.id.contains("bank") || areaSpec.id.contains("vault")
    val bNames = areaSpec.buildingNames
    val wingSuffixes = if (isDeadSpaceMap) {
      listOf(
        "USG Ishimura Flight Lounge",
        "Medical Deck Quarantine",
        "Aegis VII Red Marker Pit",
        "Titan Sprawl Concourse",
        "Church of Unitology Spire",
        "Tau Volantis Frozen Outpost",
        "Zero-G ADS Cannon Array",
        "Hydroponics Growth Chamber",
        "Mining Deck Gravity Tethers",
        "C.M.S. Roanoke Wreckage",
        "Rosetta Bio-Excavation",
        "Engineering Tram Junction",
        "Stasis Centrifuge Core",
        "GovSector Convergence Lock",
        "211-V Plasma Armory",
        "Brethren Alien Machine",
      )
    } else if (isMkOnslaughtMap) {
      listOf(
        "Shirai Ryu Fire Gardens",
        "Lin Kuei Cryo Temple",
        "Dead Pool Acid Catwalk",
        "Shao Kahn Coliseum",
        "Shang Tsung Flesh Pits",
        "Wu Shi Academy Courtyard",
        "Edenian Living Forest",
        "Outworld Dragon Portal",
        "Kronika Hourglass Spire",
        "Cyber Lin Kuei Factory",
        "Goro's Lair Trap Dungeon",
        "Sky Temple Thunder Altar",
        "Netherrealm Bone Bridge",
        "Kombat Kastel Watchpost",
        "Shirai Ryu Kunai Vault",
        "Elder God Sanctum Deck",
      )
    } else if (isSwPrequelsMap) {
      listOf(
        "Naboo Theed Generator",
        "Geonosis Petranaki Arena",
        "Kamino Tipoca Lab",
        "Coruscant Jedi Temple",
        "Mustafar Lava Refinery",
        "Utapau Sinkhole Dock",
        "Kashyyyk Lagoon Bastion",
        "Mygeeto Crystal Bridge",
        "Invisible Hand Hangar",
        "Senate Pod Chamber",
        "Felucia Fungal Outpost",
        "Geonosis Droid Foundry",
        "Naboo Royal Palace",
        "Jedi Archive Vault",
        "Clone 501st Staging Bay",
        "Dathomir Sith Sanctum",
      )
    } else if (isCodSeriesMap) {
      listOf(
        "Kino Theater Main Stage",
        "TranZit Lava Bus Depot",
        "Rust Central Oil Tower",
        "Terminal Airport Gate",
        "Verdansk Superstore Hub",
        "Prison Showers Gulag",
        "Nuketown Bunker Yard",
        "Buried Western Saloon",
        "Ascension Lunar Lander",
        "Moon Biodome Airlock",
        "Die Rise Elevator Core",
        "Highrise Helipad Roof",
        "Shipment Cargo Yard",
        "Der Riese Projector Pad",
        "Firing Range Watchtower",
        "Exfil AC-130 Helipad",
      )
    } else if (isH1z1Map) {
      listOf(
        "Pleasant Valley Police HQ",
        "Cranberry Lake Cabins",
        "The Dam Turbine Deck",
        "Governor's Mansion",
        "Ranchito Taquito Docks",
        "Military Airdrop Strip",
        "Lone Pine Gas Station",
        "Kurama Medical Clinic",
        "Pleasant Church Steeple",
        "Radio Tower Hilltop",
        "Ruby Lake Campgrounds",
        "Zimms Hardware Supply",
        "PV Firehouse Garage",
        "Wasteland Convoy Yard",
        "Safezone Quarantine Tent",
        "KOTK Winner Helipad",
      )
    } else if (isMarvelMap) {
      listOf(
        "S.H.I.E.L.D. Helicarrier",
        "Sanctum Sanctorum",
        "X-Mansion Danger Room",
        "Alkali Lake Weapon-X",
        "Avengers Command Tower",
        "Wakanda Vibranium Vault",
        "Asgard Bifrost Bridge",
        "Baxter Cosmic Portal",
        "Harlem Gamma Crater",
        "Genosha Mutant Hold",
        "Stark Hulkbuster Bay",
        "Deadpool Taco Bunker",
        "Cerebro Psi Chamber",
        "Thanos Sanctuary Core",
        "Helicarrier Flight Deck",
        "Multiverse Fusion Hall",
      )
    } else if (isKillingFloorMap) {
      listOf(
        "Trader Pod Central Hub",
        "Specimen Vat Containment",
        "Weldable Blast Door Bay",
        "Decontam Airlock Chamber",
        "Horzine Biolab Atrium",
        "Cryo Tissue Storage",
        "Zed Foundry Furnace",
        "Quarantine Subway Gate",
        "Patriarch Command Deck",
        "Emergency Outbreak Ward",
        "Microwave Rail Armory",
        "Bio-Coolant Reservoir",
        "Scrake Slaughter Corridor",
        "Outpost Trauma Unit",
        "Fleshpound Lockdown Wing",
        "Horzine Evacuation Roof",
      )
    } else if (isBrickVerseMap) {
      listOf(
        "Brick Town Stud Exchange",
        "Lego Mystery Box Shrine",
        "Arkham Brick Gargoyle Keep",
        "Star Wars Brick Hangar",
        "Gentek Stud Bio-Dome",
        "Verdansk Brick Watchtower",
        "Infamous Primary Conduit Block",
        "Dead Space Brick Tram",
        "Edenian Brick Forest Temple",
        "Classic Red 2x4 Bastion",
        "Cobalt Stud Relay Tower",
        "Emerald Master-Builder Vault",
        "Yellow Technic Gear Factory",
        "Kino Brick Zombie Stage",
        "Outworld Brick Coliseum",
        "Multiverse Stud Convergence",
      )
    } else if (isGothamArkhamMap) {
      listOf(
        "Gotham Harbor Glide Dock",
        "Blackgate Security Archway",
        "Wonder Tower Observation",
        "Pioneers Steel Bridge",
        "Batcave Crime Lab Vault",
        "Ace Chemicals Mixing Pier",
        "Arkham Botanical Conservatory",
        "Monarch Theatre Alley",
        "Iceberg Lounge Boiler Deck",
        "Gotham Royal Hotel Lobby",
        "Panessa Film Studios Stage",
        "GCPD Clocktower Evidence",
        "Founders Island Subway Yard",
        "Bleake Island Bat-Lighthouse",
        "Miagani Wayne Manor Annex",
        "Arkham Island Morgue Wing",
      )
    } else if (isBlacklightMap) {
      listOf(
        "Gentek Bio-Tendril Atrium",
        "Water Hive Geodesic Dome",
        "Blackwatch Fuel Silo Yard",
        "Red-Zone Bloodtox Pump",
        "Times Square Quarantine Hub",
        "Penn Station Hives Spire",
        "Elizabeth Greene Mother Hive",
        "Alex Mercer Safehouse",
        "Blackwatch Armory Hangar",
        "Liberty Subway Relay Tunnel",
        "Viral Outbreak Bio-Chamber",
        "gentek Cryo Containment Lab",
        "Supreme Hunter Arena Vault",
        "Heller Tendril Ruin Spire",
        "Manhattan Dead-Drop Terminal",
        "Origins Water Hydra Pier",
      )
    } else if (isDestinyMap) {
      listOf(
        "Last City Tower Courtyard",
        "Vault of Glass Conflux",
        "Speaker's Traveler Sanctum",
        "Cosmodrome Wall Breach",
        "Cryptarch Exotic Decryption",
        "Vanguard Command Hall",
        "Gorgon Labyrinth Alcove",
        "Moon Hellmouth Gatehouse",
        "Sepiks Prime Radar Dock",
        "Atheon Timestream Throne",
        "Hangar Guardian Ship Bay",
        "EDZ Traveler Shard Shrine",
        "Black Garden Heart Altar",
        "Iron Temple Peak Keep",
        "Dreaming City Oracle Deck",
        "Tower Ramen & Bounty Counter",
      )
    } else if (isJustCauseMap) {
      listOf(
        "Medici Coastal Fortress",
        "Black Hand Fuel Refinery",
        "Rebel Grapple Stunt Tower",
        "Insula Draconis Airfield",
        "Bavarium Sea Rig Platform",
        "Citate Di Ravello Villa",
        "Solis Jungle Weather Lab",
        "Propaganda Broadcast Keep",
        "Chaos Explosive Cargo Yard",
        "Rebel Parachute Hangar",
        "Draco Volcano Fuel Silo",
        "Cordillera Mountain Bunker",
        "Eden Airship Docking Pier",
        "Medici Lighthouse Watchpost",
        "Sirocco Harbour Crane Dock",
        "Rico Extraction Helipad",
      )
    } else if (isEmpireCityMap) {
      listOf(
        "Emerald Cyan-Stripe Monolith",
        "Cobalt Conduit Tower",
        "Crimson Conduit Reactor",
        "DUP Orange Conduit Plaza",
        "Slotted Blue Subway Rail",
        "Blackgate Portal Arch",
        "Gotham Harbor Viaduct",
        "Gentek Bio-Tendril Lab",
        "TUU CoD Stories Bunker",
        "Water Hive Geodesic Dome",
        "Hologram Prism Cube Depot",
        "Toxic Green Subway Canal",
        "Edenian Living Forest Shrine",
        "Ray Sphere Overdrive Pad",
        "Zeke's Conduit Workshop",
        "Alden Stasis Spire",
      )
    } else if (isBankVault) {
      listOf(
        "Federal Teller Atrium",
        "Titanium Vault Core",
        "Diamond Depository Wing",
        "Gold Bullion Foundry",
        "Armored Convoy Hangar",
        "Reserve Security Command",
        "Mint Vault Checkpoint",
        "Emerald Treasury Annex",
        "Obsidian Safe Room",
        "Central Vault Lobby",
        "Bullion Loading Bay",
        "Treasury Radar Tower",
        "Diamond Assay Lab",
        "Security Bastion North",
        "Reserve Armory East",
        "Federal Relay Vault",
      )
    } else {
      listOf(
        "North Bastion Keep",
        "West Armory Hangar",
        "East Reactor Hall",
        "South Command Annex",
        "NW Radar Watchpost",
        "NE Orbital Relay Wing",
        "SW Munitions Depot",
        "SE Fortress Gatehouse",
        "Central Guardhouse",
        "Outer Foundry Wing",
        "Logistics Supply Hub",
        "Tactical Overlook",
        "Conduit Sub-Station",
        "Sentinel Barracks",
        "Vault Cache Annex",
        "Frontier Control Deck",
      )
    }
    // Distribute 28 multi-part enterable structures: Spawn Bank & Vault courtyard, Transit Stations, Citadel Halls & all 9 sections of the 24x24 world!
    val positions = listOf(
      Pair(ARENA_CENTER - 0.78f, ARENA_CENTER - 0.56f), // 0: Spawn NW Bank Wing (visible immediately)
      Pair(ARENA_CENTER - 0.76f, ARENA_CENTER + 0.28f), // 1: Spawn SW Vault Wing (visible immediately)
      Pair(ARENA_CENTER - 0.20f, ARENA_CENTER - 0.96f), // 2: Center North Courtyard
      Pair(ARENA_CENTER + 0.65f, ARENA_CENTER - 0.92f), // 3: Center East Courtyard
      Pair(11.65f, 3.60f),  // 4: N Section Main
      Pair(13.20f, 5.10f),  // 5: N Section Wing
      Pair(3.65f, 11.65f),  // 6: W Section Main
      Pair(5.10f, 13.10f),  // 7: W Section Wing
      Pair(19.65f, 11.65f), // 8: E Section Main
      Pair(18.10f, 10.10f), // 9: E Section Wing
      Pair(11.65f, 19.60f), // 10: S Section Main
      Pair(10.10f, 18.20f), // 11: S Section Wing
      Pair(3.65f, 3.60f),   // 12: NW Section Main
      Pair(5.30f, 4.90f),   // 13: NW Section Wing
      Pair(19.65f, 3.60f),  // 14: NE Section Main
      Pair(18.00f, 4.90f),  // 15: NE Section Wing
      Pair(3.65f, 19.60f),  // 16: SW Section Main (Outer Bank Exchange)
      Pair(19.65f, 19.60f), // 17: SE Section Main (Outer Diamond Vault)
      Pair(ARENA_CENTER + 0.76f, ARENA_CENTER + 0.42f), // 18: Central Grand Transit Express Terminal
      Pair(ARENA_CENTER - 0.08f, ARENA_CENTER + 0.88f), // 19: Metro Subway Platform Concourse
      Pair(16.65f, 12.60f), // 20: East Tram Maintenance Carhouse
      Pair(7.15f, 12.65f),  // 21: West Streetcar Trolley Barn
      Pair(ARENA_CENTER - 1.18f, ARENA_CENTER - 0.18f), // 22: Citadel War Room & Armory
      Pair(ARENA_CENTER + 0.24f, ARENA_CENTER + 0.18f), // 23: Med-Bay Quarantine & Recovery Clinic
      Pair(14.80f, 8.70f),  // 24: Conduit & Gentek Reactor Chamber
      Pair(12.40f, 16.75f), // 25: South Border Bunker & Munitions Wing
      Pair(11.15f, 7.10f),  // 26: North Frontier Watchtower Interior
      Pair(17.25f, 17.15f), // 27: Omni-Collection Convergence Hangar
      Pair(ARENA_CENTER + 0.96f, ARENA_CENTER - 0.56f), // 28: Calaton Doomsday Containment Vault
      Pair(6.90f, 6.80f),   // 29: Zero-Hour Clockwork & Doom Sovereign Hall
    )
    for (idx in positions.indices) {
      val (bx, by) = positions[idx]
      val name = when {
        idx == 28 -> if (isDoomsdayMap) "Calaton Containment Vault" else "Doomsday Fracture Vault"
        idx == 29 -> if (isDoomsdayMap) "Doom Sovereign Throne Hall" else "Zero-Hour Clockwork Doom Hall"
        isDoomsdayMap && idx == 0 -> "Bone-Crest Breaker Gorge"
        isDoomsdayMap && idx == 1 -> "Zero-Hour Clockwork Plaza"
        isDoomsdayMap && idx == 16 -> "Apex Evolution Crater"
        isDoomsdayMap && idx == 17 -> "Apocalypse Conduit Bunker"
        idx == 18 -> if (isEmpireCityMap) "Empire Central Rail Station" else "Grand Transit Express Terminal"
        idx == 19 -> if (isEmpireCityMap) "Toxic Green Subway Concourse" else "Metro Subway Platform Concourse"
        idx == 20 -> if (isDeadSpaceMap) "USG Ishimura Tram Carhouse" else "East Tram Maintenance Carhouse"
        idx == 21 -> "West Streetcar Trolley Barn"
        idx == 22 -> "Citadel War Room & Armory"
        idx == 23 -> if (isH1z1Map || isDeadSpaceMap) "Med-Bay Quarantine Clinic" else "Field Med-Bay & Bio Clinic"
        idx == 24 -> if (isEmpireCityMap) "Gentek Bio-Conduit Chamber" else "Conduit Reactor Core Hall"
        idx == 25 -> "South Border Bunker Depot"
        idx == 26 -> "North Frontier Watchtower Hall"
        idx == 27 -> "Omni-Collection Hangar Garage"
        isEmpireCityMap && idx == 0 -> "Emerald Cyan-Stripe Monolith"
        isEmpireCityMap && idx == 1 -> "DUP Orange Conduit Plaza"
        isEmpireCityMap && idx == 16 -> "Zeke's Conduit Workshop"
        isEmpireCityMap && idx == 17 -> "Alden Stasis Spire"
        isMkOnslaughtMap && idx == 0 -> "Edenian Living Forest Shrine"
        isMkOnslaughtMap && idx == 1 -> "Shao Kahn Outworld Coliseum"
        isMkOnslaughtMap && idx == 16 -> "Shirai Ryu Fire Temple"
        isMkOnslaughtMap && idx == 17 -> "Lin Kuei Ice Sanctum"
        isBankVault && idx == 0 -> "Federal Central Bank Atrium"
        isBankVault && idx == 1 -> "Titanium Diamond Vault Core"
        !isBankVault && idx == 0 -> "Federal Bank Exchange"
        !isBankVault && idx == 1 -> "Titanium Diamond Vault"
        idx in 2 until (2 + bNames.size) -> bNames[idx - 2]
        !isBankVault && idx == 16 -> "SW Reserve Bank Branch"
        !isBankVault && idx == 17 -> "SE Bullion Security Vault"
        else -> "${areaSpec.name.substringBefore(" (").take(14)}: ${wingSuffixes[idx % wingSuffixes.size]}"
      }
      val sec = sectionAt(bx, by)
      val bColor = when {
        idx == 28 || idx == 29 -> Color(0xFFFF3D00)
        isDoomsdayMap && idx in listOf(0, 1, 16, 17) -> if (idx % 2 == 0) Color(0xFF00E676) else Color(0xFFFF3D00)
        idx == 18 || idx == 19 -> Color(0xFF29B6F6)
        idx == 20 || idx == 21 -> Color(0xFFFFB300)
        idx == 22 || idx == 25 -> Color(0xFFFF5252)
        idx == 23 -> Color(0xFF00E676)
        idx == 24 || idx == 26 -> Color(0xFF00E5FF)
        idx == 27 -> Color(0xFFE040FB)
        isEmpireCityMap && idx == 0 -> Color(0xFF00C853)
        isEmpireCityMap && idx == 1 -> Color(0xFFFF9100)
        isEmpireCityMap && idx == 16 -> Color(0xFF2979FF)
        isEmpireCityMap && idx == 17 -> Color(0xFF00E5FF)
        isMkOnslaughtMap && idx == 0 -> Color(0xFF00E676)
        isMkOnslaughtMap && idx == 1 -> Color(0xFFFF3D71)
        isMkOnslaughtMap && idx == 16 -> Color(0xFFFF6D00)
        isMkOnslaughtMap && idx == 17 -> Color(0xFF40C4FF)
        isBrickVerseMap -> when (idx % 5) {
          0 -> Color(0xFFFF1744) // Classic Lego Red
          1 -> Color(0xFFFFD54F) // Classic Lego Yellow
          2 -> Color(0xFF2979FF) // Classic Lego Blue
          3 -> Color(0xFF00E676) // Classic Lego Green
          else -> Color(0xFFFF9100) // Classic Lego Orange
        }
        isGothamArkhamMap -> when (idx % 4) {
          0 -> Color(0xFF00BFA5) // Teal harbor glow
          1 -> Color(0xFFFFD54F) // Amber Bat-Signal
          2 -> Color(0xFF2979FF) // Cobalt harbor bay
          else -> Color(0xFF40C4FF)
        }
        isBlacklightMap -> if (idx % 2 == 0) Color(0xFFFF6D00) else Color(0xFFFF3D71)
        isDestinyMap -> if (idx % 2 == 0) Color(0xFFFFD54F) else Color(0xFF40C4FF)
        isJustCauseMap -> if (idx % 2 == 0) Color(0xFFFF3D71) else Color(0xFF00E5FF)
        idx == 0 || (!isBankVault && idx == 16) -> Color(0xFF00E676)
        idx == 1 || (!isBankVault && idx == 17) -> Color(0xFFFFD54F)
        idx < 4 -> Color(areaSpec.accentHex)
        else -> Color(sec.accentHex)
      }
      val iKind = when {
        idx == 28 || idx == 29 || name.contains("Doom", true) || name.contains("Calaton", true) -> "doomsday"
        idx == 18 || idx == 19 || idx == 20 || idx == 21 -> "station"
        idx == 22 || idx == 27 -> "hangar"
        idx == 23 || idx == 24 || name.contains("Lab", true) || name.contains("Clinic", true) || name.contains("Gentek", true) -> "lab"
        name.contains("Shrine", true) || name.contains("Temple", true) || name.contains("Forest", true) || name.contains("Coliseum", true) -> "shrine"
        name.contains("Bank", true) || name.contains("Vault", true) -> "vault"
        else -> "bunker"
      }
      buildings.add(
        ArenaBuilding(
          id = "bld_$idx",
          name = name,
          x = bx,
          y = by,
          width = if (idx == 18 || idx == 27 || idx % 3 == 0) 0.64f else 0.56f,
          height = if (idx == 18 || idx == 27 || idx % 2 == 0) 0.48f else 0.42f,
          accentColor = bColor,
          interiorKind = iKind,
        )
      )
      if (idx < 22) {
        traps.add(
          ArenaTrap(
            id = "trap_b_$idx",
            x = bx - 0.24f,
            y = by + 0.24f,
            kind = if (idx % 2 == 0) ArenaTrapKind.ELECTRIC else ArenaTrapKind.FIRE,
            radius = 0.17f + areaState.trapDensityTier * 0.009f,
          )
        )
      }
    }
    // Central quadrant Electric & Fire Traps surrounding spawn courtyard (ARENA_CENTER ± 0.52f)
    val ringOffsets = listOf(
      Triple(ARENA_CENTER - 0.52f, ARENA_CENTER, ArenaTrapKind.ELECTRIC),
      Triple(ARENA_CENTER + 0.52f, ARENA_CENTER, ArenaTrapKind.FIRE),
      Triple(ARENA_CENTER, ARENA_CENTER - 0.52f, ArenaTrapKind.ELECTRIC),
      Triple(ARENA_CENTER, ARENA_CENTER + 0.52f, ArenaTrapKind.FIRE),
    )
    ringOffsets.forEachIndexed { idx, (tx, ty, kind) ->
      traps.add(ArenaTrap("trap_mid_$idx", tx, ty, kind, radius = 0.17f + areaState.trapDensityTier * 0.008f))
    }

    // Automated Area Defense Turrets placed around Base Citadel, Central Hub, Gateways & All Outer Sections!
    val baseTurretTier = progression.playerBaseState.turretTier
    val turretDmg = 5 + (baseTurretTier * 2) + (areaState.trapDensityTier / 2)
    val turretRate = (38f - baseTurretTier * 1.4f).coerceAtLeast(16f)
    val turretSpecs = listOf(
      // Inner Citadel & Spawn Courtyard Defense Ring (immediately visible at spawn)
      Triple(ARENA_CENTER - 0.46f, ARENA_CENTER - 0.42f, "kinetic"),
      Triple(ARENA_CENTER + 0.58f, ARENA_CENTER - 0.20f, "laser"),
      Triple(ARENA_CENTER - 0.44f, ARENA_CENTER + 0.06f, "tesla"),
      Triple(ARENA_CENTER + 0.46f, ARENA_CENTER + 0.24f, "diamond_rail"),
      // Section Gateway Guard Turrets
      Triple(8.3f, 12.0f, "laser"),
      Triple(15.7f, 12.0f, "laser"),
      Triple(12.0f, 8.3f, "tesla"),
      Triple(12.0f, 15.7f, "kinetic"),
      // Outer 8 Sections Defense Perimeter Turrets
      Triple(4.0f, 4.0f, "tesla"),
      Triple(12.0f, 3.8f, "laser"),
      Triple(20.0f, 4.0f, "diamond_rail"),
      Triple(4.0f, 12.0f, "kinetic"),
      Triple(20.0f, 12.0f, "laser"),
      Triple(4.0f, 20.0f, "tesla"),
      Triple(12.0f, 20.0f, "kinetic"),
      Triple(20.0f, 20.0f, "diamond_rail"),
    )
    turretSpecs.forEachIndexed { idx, (tx, ty, tKind) ->
      val secCol = Color(sectionAt(tx, ty).accentHex)
      val tCol = when (tKind) {
        "diamond_rail" -> Color(0xFF40C4FF)
        "laser" -> Color(0xFFFF3D71)
        "tesla" -> Color(0xFF00E5FF)
        else -> secCol
      }
      defenseTurrets.add(
        ArenaDefenseTurret(
          id = "turret_$idx",
          label = "${tKind.replace('_', ' ').uppercase()} TURRET #${idx + 1}",
          x = tx,
          y = ty,
          turretKind = tKind,
          accentColor = tCol,
          range = 1.65f + (baseTurretTier * 0.04f),
          fireRateTicks = turretRate,
          fireCdTicks = (idx % 5) * 4f,
          baseDamage = turretDmg,
        )
      )
    }
    hudTurretCount = defenseTurrets.size
  }

  private fun setupVerdanskInteractiveWorld() {
    hazards.clear()
    restCamps.clear()
    worldStations.clear()
    lootCrates.clear()
    catEasterEggs.clear()
    dogEasterEggs.clear()
    drawingEasterEggs.clear()
    waterZones.clear()
    lightNodes.clear()
    structureProps.clear()
    teleporters.clear()
    portals.clear()
    zipLines.clear()
    undergroundPortals.clear()
    skyPlatforms.clear()
    skyLadders.clear()
    controlZones.clear()

    val areaTitle = areaSpec.name.substringBefore(" (").take(22)
    val (campCentral, campNorth, campWest) = when {
      isDeadSpaceMap ->
        Triple(if (isDeadSpace3) "Tau Volantis Heated Pod" else if (isDeadSpace2) "Sprawl Safe Kiosk" else "Ishimura Bench Save Point", "Zero-G Oxygen Safe Lock", "RIG Suit Upgrade Store")
      isMkOnslaughtMap ->
        Triple("Wu Shi Sanctuary Shrine", "Lin Kuei Hearth Gate", "Outworld Kombat Tent")
      isSwPrequelsMap ->
        Triple("Jedi Council Sanctuary", "501st Clone Command Tent", "Naboo Palace Safe Alcove")
      isCodSeriesMap ->
        Triple("BO/MW Quick-Revive Station", "Buy Station Armor Camp", "Gulag Staging Safe Room")
      isH1z1Map ->
        Triple("Pleasant Valley Safe House", "Dam Bunker Safe Zone", "Cranberry Camper Shelter")
      isMarvelMap ->
        Triple("S.H.I.E.L.D. Command Hub", "X-Mansion Med-Lab", "Sanctum Astral Refuge")
      isKillingFloorMap ->
        Triple("Horzine Trader Safe Pod", "Decontam Safe Airlock", "Outpost Welded Shelter")
      customAreaCategory == com.example.data.model.CustomMapGameCategory.GTA4 ->
        Triple("Hove Beach Safehouse", "Algonquin High-Rise Loft", "Alderney Docks Cache")
      customAreaCategory == com.example.data.model.CustomMapGameCategory.SUPERMAN ->
        Triple("Daily Planet Roof Sanctuary", "Fortress Solar Chamber", "Centennial Harbor Pad")
      customAreaCategory == com.example.data.model.CustomMapGameCategory.ABYSS_DUNGEONS ->
        Triple("Lit Torch Safe Shrine", "Runic Campfire Alcove", "Blue Stone Extraction Altar")
      isBo3Map ->
        Triple("BO3 Teleporter Staging Pad", "$areaTitle Quick-Revive Camp", "Mystery Box Courtyard")
      isBrickVerseMap ->
        Triple("Master Builder Brick Camp", "$areaTitle Stud Sanctuary", "Lego Technic Safe Pad")
      isGothamArkhamMap ->
        Triple("Batcomputer Safe Alcove", "$areaTitle Gargoyle Perch", "Oracle Overwatch Niche")
      isBlacklightMap ->
        Triple("Gentek Decontam Pod", "$areaTitle Safehouse Vault", "Liberty Tunnel Shelter")
      isDestinyMap ->
        Triple("Last City Tower Campfire", "$areaTitle Vanguard Lounge", "Cosmodrome Beacon Tent")
      isJustCauseMap ->
        Triple("Medici Rebel Safehouse", "$areaTitle Coastal Dropship", "Jungle Resistance Camp")
      world.id == "gotham_arkham" ->
        Triple("Batcomputer Safe Alcove", "$areaTitle Gargoyle Perch", "Oracle Overwatch Niche")
      world.id == "spiderverse_queens" ->
        Triple("F.E.A.S.T. Rooftop Haven", "$areaTitle Web-Anchor Loft", "Queens Subway Refuge")
      world.id == "stark_orbital" ->
        Triple("J.A.R.V.I.S. Shield Pod", "$areaTitle Maintenance Bay", "Reactor Recovery Deck")
      world.id == "empire_city_infamous" ->
        Triple("Zeke's Stash Sanctuary", "$areaTitle Substation Shelter", "Neon Rooftop Camp")
      world.id == "chrono_vault" ->
        Triple("Library Resonance Study", "$areaTitle TARDIS Alcove", "Dialer Safe Chamber")
      world.id == "aegis_starblade" ->
        Triple("Kyber Meditation Alcove", "$areaTitle Hangar Refuge", "Clone Command Pod")
      world.id == "sector_star_wars_nexus" ->
        Triple("Jedi Council Sanctuary", "Hoth Echo Command", "Mos Eisley Cantina Pad")
      world.id == "ship_of_heroes_apotheosis" ->
        Triple("Justice Medical Bay", "$areaTitle Cadet Sanctuary", "Promenade Safe Zone")
      world.id == "hellbreaker_citadel" ->
        Triple("Spartan Forge Sanctuary", "$areaTitle Hearth Refuge", "Crucible Rest Alcove")
      world.id == "blacklight_conduit" ->
        Triple("Gentek Decontam Pod", "$areaTitle Safehouse Vault", "Liberty Tunnel Shelter")
      else -> Triple("$areaTitle Forward Camp", "North Section Safe Camp", "West Section Bivouac")
    }
    val stationNames = when {
      isBrickVerseMap ->
        listOf("Stud Pack-a-Punch Forge", "Brick-Cola Perk Fountain", "Studs & Bricks Crate", "Master-Builder Upgrade Pad", "Lego Technic Ammo Box", "Stud Wunderfizz Tower")
      isDestinyMap ->
        listOf("Cryptarch Exotic Workbench", "Traveler Light Well", "Vanguard Heavy Ammo Synth", "Vault Conflux Forge", "Cosmodrome Ammo Crate", "Guardian Super Font")
      isJustCauseMap ->
        listOf("Rebel Supply Drop Forge", "Medici Med-Stim Tap", "Black Hand Munitions Crate", "Bavarium Weapon Bench", "Chaos Stunt Ammo Cache", "Rico Grappler Dispenser")
      isDeadSpaceMap ->
        listOf("RIG Upgrade Bench", "Stasis Recharge Pack", "Plasma Energy Locker", "Aegis/Sprawl Weapon Bench", "Zero-G Ammo Station", "Med-Gel Dispenser")
      isMkOnslaughtMap ->
        listOf("Outworld Kombat Forge", "Soul Elixir Shrine", "Kunai & Relic Chest", "Netherrealm Anvil", "Dragon Blood Crate", "Elder God Talisman")
      isSwPrequelsMap ->
        listOf("Ilum Kyber Workbench", "Bacta & Force Font", "Republic DC-15 Crate", "Mustafar Hilt Forge", "501st Supply Pod", "Jedi Temple Dispensary")
      isCodSeriesMap ->
        listOf("Pack-a-Punch Machine", "Juggernog & Speed Cola", "Verdansk Munitions Box", "Outer Pack-a-Punch", "Buy Station Armor Crate", "Der Wunderfizz")
      isH1z1Map ->
        listOf("Scrap Workbench Pack", "First-Aid & Biofuel Tap", "Airdrop Flare Crate", "Pleasant Valley Bench", "Military Supply Drop", "KOTK Kevlar Rack")
      isMarvelMap ->
        listOf("Stark-Wakanda Tech Bench", "Super-Soldier Serum", "Helicarrier Ammo Pod", "Danger Room Forging Pad", "S.H.I.E.L.D. Supply Drop", "Sanctum Astral Font")
      isKillingFloorMap ->
        listOf("Trader Pod Armory", "Syringe & Perk Dispenser", "Horzine Dosh Ammo Box", "Outer Trader Pod", "Emergency Ammo Crate", "Biolab Med-Station")
      customAreaCategory == com.example.data.model.CustomMapGameCategory.GTA4 ->
        listOf("Roman's Ammu-Nation Pack", "Sprunk & Burger Shot", "LCPD Evidence Stash", "Algonquin Arms Dealer", "Alderney Munitions Van", "Liberty Armor Rack")
      customAreaCategory == com.example.data.model.CustomMapGameCategory.SUPERMAN ->
        listOf("Fortress Solar Forge", "S.T.A.R. Labs Conduit", "Metropolis Defense Crate", "Warworld Gladiator Anvil", "Daily Planet Drop Box", "Kryptonian Sun Font")
      customAreaCategory == com.example.data.model.CustomMapGameCategory.ABYSS_DUNGEONS ->
        listOf("Runic Forge Anvil", "Cleric Crimson Altar", "Mimic Quiver Chest", "Abyssal Enchant Pedestal", "Goblin Supply Sack", "Soul Tonic Fountain")
      isBo3Map ->
        listOf("BO3 Pack-a-Punch Machine", "Der Wunderfizz Perks", "Max Ammo Wall Crate", "Aether Pack Station", "Mystery Box Resupply", "Juggernog & Speed Cola")
      world.id == "sector_star_wars_nexus" ->
        listOf("Lightsaber Kyber Forge", "Blue Milk Cantina Tap", "Beskar Armory Crate", "Mustafar Hilt Foundry", "Republic Munitions Pod", "Jedi Temple Dispensary")
      world.id == "gotham_arkham" ->
        listOf("Wayne Tech Workbench", "Arkham Detective Rig", "Utility Belt Resupply", "Batcave Outer Forge", "Grapnel Ammo Cache", "Batsuit Upgrade Rack")
      world.id == "spiderverse_queens" ->
        listOf("Horizon Lab Bench", "Parker Bio-Enhancer", "Web-Shooter Cartridge", "Oscorp Tier Bench", "Midtown Supply Drop", "Symbiote Stabilizer")
      world.id == "stark_orbital" ->
        listOf("Mark-X Armor Gantry", "Arc Reactor Overclock", "Munitions Pod Bay", "Outer Orbital Gantry", "Repulsor Reserve Crate", "Nano-Suit Dispensary")
      world.id == "empire_city_infamous" ->
        listOf("Conduit Amplifier", "Static Surge Dispenser", "Blast Shard Cache", "Warren Grid Booster", "Neon Conduit Crate", "Ray-Field Stabilizer")
      world.id == "chrono_vault" ->
        listOf("Chevron Upgrade Pedestal", "Chrono Elixir Fountain", "Artifact Supply Chest", "Outer Gate Amplifier", "TARDIS Supply Locker", "Sonic Resonator Stand")
      else -> listOf("Pack-a-Punch Machine", "Juggernog & Speed Cola", "Tactical Ammo Crate", "East Section Pack Station", "South Conduit Ammo", "North Perks Dispenser")
    }
    val papMain = stationNames[0]
    val perkMain = stationNames[1]
    val ammoMain = stationNames[2]
    val papOuter = stationNames[3]
    val ammoOuter = stationNames[4]
    val perkOuter = stationNames[5]

    // 1. Safe Rest Camps distributed across distinct sections
    restCamps.add(ArenaRestCamp("camp_central", campCentral, ARENA_CENTER - 0.34f, ARENA_CENTER + 0.18f, 0.24f))
    restCamps.add(ArenaRestCamp("camp_north", campNorth, 12.0f, 2.3f, 0.28f))
    restCamps.add(ArenaRestCamp("camp_west", campWest, 2.4f, 12.2f, 0.28f))

    // 2. Interactive Pack-a-Punch, Perk Machines, Ammo Crates & MYSTERY BOXES across Center & Outer Sections
    worldStations.add(ArenaWorldStation("st_pap_main", ARENA_CENTER + 0.34f, ARENA_CENTER + 0.16f, ArenaStationKind.PACK_A_PUNCH, papMain))
    worldStations.add(ArenaWorldStation("st_perk_jugg", ARENA_CENTER - 0.34f, ARENA_CENTER - 0.30f, ArenaStationKind.PERK_MACHINE, perkMain))
    worldStations.add(ArenaWorldStation("st_ammo_1", ARENA_CENTER + 0.22f, ARENA_CENTER - 0.14f, ArenaStationKind.AMMO_CRATE, ammoMain))
    worldStations.add(ArenaWorldStation("st_mystery_center", ARENA_CENTER + 0.12f, ARENA_CENTER + 0.36f, ArenaStationKind.MYSTERY_BOX, "Omniverse Mystery Box"))
    worldStations.add(ArenaWorldStation("st_pap_east", 20.1f, 12.0f, ArenaStationKind.PACK_A_PUNCH, papOuter))
    worldStations.add(ArenaWorldStation("st_mystery_north", 12.6f, 4.4f, ArenaStationKind.MYSTERY_BOX, "North Frontier Mystery Box"))
    worldStations.add(ArenaWorldStation("st_ammo_south", 12.1f, 20.4f, ArenaStationKind.AMMO_CRATE, ammoOuter))
    worldStations.add(ArenaWorldStation("st_perk_north", 12.0f, 5.2f, ArenaStationKind.PERK_MACHINE, perkOuter))
    worldStations.add(ArenaWorldStation("st_mystery_sw", 4.6f, 19.2f, ArenaStationKind.MYSTERY_BOX, "Crypt Mystery Box"))
    // In-game computer terminals for fast travel & loadout changing with your stuff
    worldStations.add(ArenaWorldStation("st_term_center", ARENA_CENTER - 0.28f, ARENA_CENTER + 0.28f, ArenaStationKind.TERMINAL_COMPUTER, "Command Deck Computer Terminal"))
    worldStations.add(ArenaWorldStation("st_term_north", 12.0f, 6.2f, ArenaStationKind.TERMINAL_COMPUTER, "North Frontier Computer"))
    worldStations.add(ArenaWorldStation("st_term_south", 12.0f, 18.2f, ArenaStationKind.TERMINAL_COMPUTER, "South Biolab Computer"))
    worldStations.add(ArenaWorldStation("st_term_west", 5.2f, 12.0f, ArenaStationKind.TERMINAL_COMPUTER, "West Citadel Computer"))
    worldStations.add(ArenaWorldStation("st_term_east", 18.8f, 12.0f, ArenaStationKind.TERMINAL_COMPUTER, "East Starport Computer"))

    // 2b. Sky Platform Stations (z = 0.95f — Stark Orbital, Wayne Batwing, CoD Stories & TUU Sky Decks)
    worldStations.add(ArenaWorldStation("sky_st_mystery_center", 12.6f, 11.4f, ArenaStationKind.MYSTERY_BOX, "Sky Aerodrome Mystery Box", elevationZ = 0.95f))
    worldStations.add(ArenaWorldStation("sky_st_term_center", 11.2f, 12.6f, ArenaStationKind.TERMINAL_COMPUTER, "Orbital Watchtower Computer", elevationZ = 0.95f))
    worldStations.add(ArenaWorldStation("sky_st_pap_north", 12.0f, 5.4f, ArenaStationKind.PACK_A_PUNCH, "Stark-Chrono Sky Forge", elevationZ = 0.95f))
    worldStations.add(ArenaWorldStation("sky_st_perk_south", 12.0f, 18.4f, ArenaStationKind.PERK_MACHINE, "Der Wunderfizz Sky Fountain", elevationZ = 0.95f))
    worldStations.add(ArenaWorldStation("sky_st_ammo_west", 5.4f, 12.0f, ArenaStationKind.AMMO_CRATE, "Wayne Batwing Armory Crate", elevationZ = 0.95f))
    worldStations.add(ArenaWorldStation("sky_st_term_east", 18.4f, 12.0f, ArenaStationKind.TERMINAL_COMPUTER, "Water Hive Aerial Observatory Terminal", elevationZ = 0.95f))

    // 2c. Underground Chamber Stations (z = -0.65f — Federal Bank Vault, Batcomputer, Empire Subway, Blackgate Crypt & Gentek Lab)
    worldStations.add(ArenaWorldStation("ug_st_term_center", 11.3f, 11.3f, ArenaStationKind.TERMINAL_COMPUTER, "Batcomputer & Federal Mainframe", elevationZ = -0.65f))
    worldStations.add(ArenaWorldStation("ug_st_pap_vault", 12.7f, 12.7f, ArenaStationKind.PACK_A_PUNCH, "Federal Bank Vault Pack-a-Punch", elevationZ = -0.65f))
    worldStations.add(ArenaWorldStation("ug_st_mystery_subway", 3.3f, 11.3f, ArenaStationKind.MYSTERY_BOX, "Empire Subway Mystery Box", elevationZ = -0.65f))
    worldStations.add(ArenaWorldStation("ug_st_ammo_blackgate", 11.4f, 3.3f, ArenaStationKind.AMMO_CRATE, "Blackgate Sub-Cellblock Munitions", elevationZ = -0.65f))
    worldStations.add(ArenaWorldStation("ug_st_perk_gentek", 20.5f, 12.7f, ArenaStationKind.PERK_MACHINE, "Gentek Bio-Vault Perk Tap", elevationZ = -0.65f))
    worldStations.add(ArenaWorldStation("ug_st_pap_doomsday", 12.5f, 20.7f, ArenaStationKind.PACK_A_PUNCH, "Doomsday Sub-Reactor Anvil", elevationZ = -0.65f))

    // 3. Segregated Elemental Hazard Zones — each in its own dedicated outer Section of the 24x24 map!
    val hazardSpecs = listOf(
      Triple(ArenaHazardZone("haz_ice", 4.1f, 4.3f, 1.05f, ArenaHazardKind.ICE), com.example.data.model.CharacterRarity.RARE, true),
      Triple(ArenaHazardZone("haz_fire", 19.9f, 4.3f, 1.05f, ArenaHazardKind.FIRE), com.example.data.model.CharacterRarity.LEGENDARY, true),
      Triple(ArenaHazardZone("haz_toxic", 4.1f, 19.8f, 1.05f, ArenaHazardKind.TOXIC), com.example.data.model.CharacterRarity.EPIC, true),
      Triple(ArenaHazardZone("haz_electric", 19.9f, 12.2f, 1.05f, ArenaHazardKind.ELECTRIC), com.example.data.model.CharacterRarity.EXOTIC, true),
      Triple(ArenaHazardZone("haz_windy", 19.9f, 19.8f, 1.10f, ArenaHazardKind.WINDY, windDx = 0.0024f, windDy = -0.0012f), com.example.data.model.CharacterRarity.MYTHIC, true),
    )
    hazardSpecs.forEachIndexed { idx, (hz, crateRarity, fromHaz) ->
      hazards.add(hz)
      lootCrates.add(ArenaLootCrate("crate_haz_$idx", hz.x + 0.14f, hz.y, crateRarity, fromHazard = fromHaz))
    }

    // Standard courtyard + border loot crates across rarities
    lootCrates.add(ArenaLootCrate("crate_courtyard", ARENA_CENTER - 0.16f, ARENA_CENTER - 0.44f, com.example.data.model.CharacterRarity.UNCOMMON, fromHazard = false))
    lootCrates.add(ArenaLootCrate("crate_courtyard_e", ARENA_CENTER + 0.56f, ARENA_CENTER + 0.12f, com.example.data.model.CharacterRarity.EPIC, fromHazard = false))
    lootCrates.add(ArenaLootCrate("crate_frontier_n", 12.0f, 0.9f, com.example.data.model.CharacterRarity.MYTHIC, fromHazard = true))
    lootCrates.add(ArenaLootCrate("crate_frontier_e", 23.1f, 12.0f, com.example.data.model.CharacterRarity.EXOTIC, fromHazard = true))

    // Sky Platform Loot Crates (z = 0.95f)
    lootCrates.add(ArenaLootCrate("sky_crate_central", 11.0f, 10.9f, com.example.data.model.CharacterRarity.MYTHIC, fromHazard = true, elevationZ = 0.95f))
    lootCrates.add(ArenaLootCrate("sky_crate_north", 11.2f, 4.9f, com.example.data.model.CharacterRarity.EXOTIC, fromHazard = false, elevationZ = 0.95f))
    lootCrates.add(ArenaLootCrate("sky_crate_south", 12.8f, 18.8f, com.example.data.model.CharacterRarity.LEGENDARY, fromHazard = false, elevationZ = 0.95f))
    lootCrates.add(ArenaLootCrate("sky_crate_west", 4.9f, 11.1f, com.example.data.model.CharacterRarity.EPIC, fromHazard = false, elevationZ = 0.95f))
    lootCrates.add(ArenaLootCrate("sky_crate_east", 19.0f, 12.9f, com.example.data.model.CharacterRarity.EXOTIC, fromHazard = true, elevationZ = 0.95f))

    // Underground Chamber Loot Crates (z = -0.65f)
    lootCrates.add(ArenaLootCrate("ug_crate_vault", 13.0f, 11.2f, com.example.data.model.CharacterRarity.MYTHIC, fromHazard = true, elevationZ = -0.65f))
    lootCrates.add(ArenaLootCrate("ug_crate_north", 12.7f, 3.2f, com.example.data.model.CharacterRarity.RARE, fromHazard = false, elevationZ = -0.65f))
    lootCrates.add(ArenaLootCrate("ug_crate_west", 3.4f, 12.8f, com.example.data.model.CharacterRarity.EPIC, fromHazard = false, elevationZ = -0.65f))
    lootCrates.add(ArenaLootCrate("ug_crate_east", 20.6f, 11.1f, com.example.data.model.CharacterRarity.EXOTIC, fromHazard = true, elevationZ = -0.65f))
    lootCrates.add(ArenaLootCrate("ug_crate_south", 11.2f, 20.6f, com.example.data.model.CharacterRarity.LEGENDARY, fromHazard = true, elevationZ = -0.65f))

    // 4. Water Zones (lagoons, canals, and streams in spawn courtyard & sections)
    waterZones.add(ArenaWaterZone("wat_courtyard_canal", ARENA_CENTER + 0.88f, ARENA_CENTER + 0.34f, 0.36f, 0.22f, Color(0xFF00B0FF), isStream = true))
    waterZones.add(ArenaWaterZone("wat_west_basin", 4.5f, 12.8f, 0.72f, 0.46f, Color(0xFF00E5FF)))
    waterZones.add(ArenaWaterZone("wat_south_lagoon", 12.6f, 19.2f, 0.80f, 0.44f, Color(0xFF2979FF)))
    waterZones.add(ArenaWaterZone("wat_nw_glacial", 4.8f, 4.9f, 0.65f, 0.40f, Color(0xFF80D8FF)))
    waterZones.add(ArenaWaterZone("wat_se_reservoir", 19.4f, 19.4f, 0.68f, 0.42f, Color(0xFF00E676)))
    if (isGothamArkhamMap) {
      waterZones.add(ArenaWaterZone("wat_arkham_harbor_bay", ARENA_CENTER + 0.68f, ARENA_CENTER - 0.68f, 0.72f, 0.44f, Color(0xFF1E88E5)))
      waterZones.add(ArenaWaterZone("wat_arkham_glide_channel", ARENA_CENTER - 0.78f, ARENA_CENTER + 0.66f, 0.52f, 0.28f, Color(0xFF00BFA5), isStream = true))
    }
    if (isBlacklightMap) {
      waterZones.add(ArenaWaterZone("wat_blacklight_hydra_channel", ARENA_CENTER + 0.64f, ARENA_CENTER - 0.66f, 0.64f, 0.36f, Color(0xFF00E5FF), isStream = true))
    }
    if (isBrickVerseMap) {
      waterZones.add(ArenaWaterZone("wat_brick_stud_lagoon", ARENA_CENTER - 0.68f, ARENA_CENTER - 0.62f, 0.56f, 0.34f, Color(0xFF00B0FF)))
    }
    if (isJustCauseMap) {
      waterZones.add(ArenaWaterZone("wat_medici_cove", ARENA_CENTER + 0.70f, ARENA_CENTER - 0.56f, 0.76f, 0.44f, Color(0xFF00ACC1)))
    }
    if (isEmpireCityMap) {
      waterZones.add(ArenaWaterZone("wat_empire_toxic_canal", ARENA_CENTER - 0.56f, ARENA_CENTER + 0.74f, 0.44f, 0.20f, Color(0xFF76FF03), isStream = true))
      waterZones.add(ArenaWaterZone("wat_empire_harbor_lagoon", 4.2f, 4.3f, 0.70f, 0.42f, Color(0xFF00B0FF)))
      waterZones.add(ArenaWaterZone("wat_empire_hive_basin", 19.6f, 4.4f, 0.66f, 0.40f, Color(0xFF00E5FF)))
    }
    if (isMkOnslaughtMap) {
      waterZones.add(ArenaWaterZone("wat_edenia_oasis", ARENA_CENTER - 0.48f, ARENA_CENTER - 0.72f, 0.46f, 0.24f, Color(0xFF00E676), isStream = true))
      waterZones.add(ArenaWaterZone("wat_mk_deadpool_acid", 4.6f, 19.6f, 0.68f, 0.42f, Color(0xFF76FF03)))
    }

    // 5. Atmospheric World Lights & Searchlight Streetlamps
    val lightCoords = listOf(
      Triple(ARENA_CENTER - 0.45f, ARENA_CENTER - 0.22f, Color(0xFFFFD54F)),
      Triple(ARENA_CENTER + 0.45f, ARENA_CENTER - 0.22f, Color(0xFF00E5FF)),
      Triple(ARENA_CENTER - 0.45f, ARENA_CENTER + 0.32f, Color(0xFF00E676)),
      Triple(ARENA_CENTER + 0.45f, ARENA_CENTER + 0.32f, Color(0xFFFFAB40)),
      Triple(8.0f, 12.0f, Color(0xFF40C4FF)),
      Triple(16.0f, 12.0f, Color(0xFF40C4FF)),
      Triple(12.0f, 8.0f, Color(0xFF40C4FF)),
      Triple(12.0f, 16.0f, Color(0xFF40C4FF)),
      Triple(4.0f, 4.0f, Color(0xFF80D8FF)),
      Triple(12.0f, 4.0f, Color(0xFFFFD54F)),
      Triple(20.0f, 4.0f, Color(0xFFFF5722)),
      Triple(4.0f, 20.0f, Color(0xFF76FF03)),
      Triple(20.0f, 20.0f, Color(0xFFE040FB)),
      Triple(10.0f, 12.0f, Color(0xFF00E5FF)),
      Triple(14.0f, 12.0f, Color(0xFF00E5FF)),
      Triple(12.0f, 10.0f, Color(0xFFFFD54F)),
      Triple(12.0f, 14.0f, Color(0xFFFFD54F)),
    )
    lightCoords.forEachIndexed { idx, (lx, ly, lCol) ->
      lightNodes.add(ArenaLightNode("light_$idx", lx, ly, lCol, radius = if (idx < 4) 0.42f else 0.56f, isSearchlight = idx >= 4))
    }
    // Bright Underground Floodlights across all 5 chambers & cross-tunnels (z = -0.65f)
    val ugLightCoords = listOf(
      Triple(12.0f, 12.0f, Color(0xFF00E5FF)),
      Triple(10.6f, 10.6f, Color(0xFFFFD54F)),
      Triple(13.4f, 13.4f, Color(0xFF00E676)),
      Triple(12.0f, 3.4f, Color(0xFF38BDF8)),
      Triple(12.0f, 7.2f, Color(0xFFFFD54F)),
      Triple(12.0f, 16.8f, Color(0xFFFFAB40)),
      Triple(12.0f, 20.6f, Color(0xFFFF5252)),
      Triple(3.4f, 12.0f, Color(0xFF00E5FF)),
      Triple(7.2f, 12.0f, Color(0xFF00E676)),
      Triple(16.8f, 12.0f, Color(0xFF40C4FF)),
      Triple(20.6f, 12.0f, Color(0xFFE040FB)),
    )
    ugLightCoords.forEachIndexed { idx, (lx, ly, lCol) ->
      lightNodes.add(ArenaLightNode("ug_light_$idx", lx, ly, lCol, radius = 1.65f, isSearchlight = true, elevationZ = -0.65f))
    }
    // Sky Aerodrome & Bridge Beacon Lights (z = 0.95f)
    val skyLightCoords = listOf(
      Triple(12.0f, 12.0f, Color(0xFFFFD54F)),
      Triple(12.0f, 5.6f, Color(0xFF38BDF8)),
      Triple(12.0f, 18.4f, Color(0xFFFFD54F)),
      Triple(5.6f, 12.0f, Color(0xFF00E676)),
      Triple(18.4f, 12.0f, Color(0xFFE040FB)),
    )
    skyLightCoords.forEachIndexed { idx, (lx, ly, lCol) ->
      lightNodes.add(ArenaLightNode("sky_light_$idx", lx, ly, lCol, radius = 1.45f, isSearchlight = true, elevationZ = 0.95f))
    }

    // 6. Tactile Environment Structures (Watchtowers, Bunkers, Barricades, Monuments, Radar Dishes, Cube Stacks, Trees, Plazas, Comm Towers, Fuel Silos, Road Gantries, Wind Turbines, Sandbags, Helipads, Solar Arrays & Cargo Cranes)
    val propSpecs = listOf(
      // Central Hub & Spawn Courtyard
      Triple(ARENA_CENTER - 0.92f, ARENA_CENTER - 0.12f, StructurePropKind.BARRICADE to "Courtyard West Barricade"),
      Triple(ARENA_CENTER + 0.92f, ARENA_CENTER - 0.12f, StructurePropKind.CUBE_STACK to "Arkham Isometric Crate Stack"),
      Triple(ARENA_CENTER - 0.18f, ARENA_CENTER + 0.62f, StructurePropKind.MONUMENT to "Continuation Emblem Monument"),
      Triple(ARENA_CENTER + 0.68f, ARENA_CENTER + 0.58f, StructurePropKind.RADAR_DISH to "Overwatch Telemetry Dish"),
      Triple(ARENA_CENTER - 0.56f, ARENA_CENTER - 0.56f, StructurePropKind.TREE_GROVE to "Sanctuary Park Grove"),
      Triple(ARENA_CENTER + 0.56f, ARENA_CENTER - 0.56f, StructurePropKind.TREE_GROVE to "Boulevard Shade Trees"),
      Triple(ARENA_CENTER - 0.64f, ARENA_CENTER + 0.64f, StructurePropKind.PLAZA_FOUNTAIN to "Central Roundabout Fountain"),
      Triple(ARENA_CENTER - 0.85f, ARENA_CENTER - 0.85f, StructurePropKind.COMM_TOWER to "Verdansk Central Relay Mast"),
      Triple(ARENA_CENTER + 0.85f, ARENA_CENTER + 0.85f, StructurePropKind.HELIPAD to "Central Extraction Helipad"),
      Triple(ARENA_CENTER + 0.82f, ARENA_CENTER - 0.72f, StructurePropKind.SANDBAG_BARRICADE to "Courtyard Sandbag Revetment"),
      Triple(12.0f, 10.6f, StructurePropKind.ROAD_GANTRY to "Central North Avenue Gantry"),
      Triple(12.0f, 13.4f, StructurePropKind.ROAD_GANTRY to "Central South Avenue Gantry"),

      // North Sector (Refinery / Highrise / Kino / Trench)
      Triple(12.4f, 4.8f, StructurePropKind.WATCHTOWER to "North Frontier Watchtower"),
      Triple(11.4f, 4.6f, StructurePropKind.TREE_GROVE to "North Park Boulevard Grove"),
      Triple(13.2f, 3.6f, StructurePropKind.FUEL_SILO to "North Refinery Fuel Silo Alpha"),
      Triple(10.8f, 3.6f, StructurePropKind.FUEL_SILO to "North Refinery Fuel Silo Beta"),
      Triple(12.0f, 2.2f, StructurePropKind.COMM_TOWER to "North Horizon Broadcast Tower"),
      Triple(13.8f, 5.2f, StructurePropKind.WIND_TURBINE to "North Ridge Wind Turbine"),
      Triple(10.2f, 5.2f, StructurePropKind.SANDBAG_BARRICADE to "North Checkpoint Sandbags"),
      Triple(12.0f, 6.0f, StructurePropKind.ROAD_GANTRY to "North Highway Overhead Gantry"),

      // South Sector (Crypt / TransZit / Commons / Swamps)
      Triple(11.4f, 19.1f, StructurePropKind.MONUMENT to "South Crypt Obelisk"),
      Triple(12.6f, 19.2f, StructurePropKind.PLAZA_FOUNTAIN to "South Commons Fountain"),
      Triple(13.4f, 20.4f, StructurePropKind.FUEL_SILO to "South Depot Fuel Reservoir"),
      Triple(10.6f, 20.4f, StructurePropKind.SOLAR_ARRAY to "South Commons Solar Array"),
      Triple(12.0f, 22.2f, StructurePropKind.COMM_TOWER to "South Border Radio Mast"),
      Triple(13.8f, 18.6f, StructurePropKind.TREE_GROVE to "South Wetlands Cypress Grove"),
      Triple(10.4f, 18.6f, StructurePropKind.SANDBAG_BARRICADE to "South Highway Sandbag Nest"),
      Triple(12.0f, 18.0f, StructurePropKind.ROAD_GANTRY to "South Expressway Gantry"),

      // West Sector (Transit / Superstore / Airport)
      Triple(4.4f, 11.4f, StructurePropKind.BUNKER to "West Transit Bunker"),
      Triple(4.8f, 12.6f, StructurePropKind.PLAZA_FOUNTAIN to "West Basin Plaza"),
      Triple(3.6f, 10.8f, StructurePropKind.CARGO_CRANE to "West Rail Cargo Gantry Crane"),
      Triple(3.6f, 13.2f, StructurePropKind.FUEL_SILO to "West Depot Fuel Tank"),
      Triple(2.2f, 12.0f, StructurePropKind.COMM_TOWER to "West Perimeter Antenna Spire"),
      Triple(5.2f, 13.6f, StructurePropKind.TREE_GROVE to "West Concourse Tree Island"),
      Triple(5.2f, 10.4f, StructurePropKind.SANDBAG_BARRICADE to "West Gate Sandbag Emplacement"),
      Triple(6.0f, 12.0f, StructurePropKind.ROAD_GANTRY to "West Boulevard Toll Gantry"),
      Triple(4.0f, 10.2f, StructurePropKind.HELIPAD to "West Concourse Evac LZ"),

      // East Sector (Conduit / Range / Radar)
      Triple(19.2f, 12.6f, StructurePropKind.RADAR_DISH to "East Conduit Radar Array"),
      Triple(19.0f, 11.4f, StructurePropKind.TREE_GROVE to "East Terrace Grove"),
      Triple(20.4f, 10.8f, StructurePropKind.SOLAR_ARRAY to "East Photovoltaic Solar Farm"),
      Triple(20.4f, 13.2f, StructurePropKind.FUEL_SILO to "East Power Plant Silo"),
      Triple(22.2f, 12.0f, StructurePropKind.COMM_TOWER to "East Border Microwave Tower"),
      Triple(18.6f, 13.6f, StructurePropKind.WIND_TURBINE to "East Plateau Wind Turbine"),
      Triple(18.6f, 10.4f, StructurePropKind.SANDBAG_BARRICADE to "East Trench Sandbag Line"),
      Triple(18.0f, 12.0f, StructurePropKind.ROAD_GANTRY to "East Connector Highway Gantry"),
      Triple(20.2f, 13.8f, StructurePropKind.HELIPAD to "East Heliport Extraction LZ"),

      // NW Sector (Cryo Glacier / Summit)
      Triple(4.3f, 4.7f, StructurePropKind.WATCHTOWER to "NW Cryo Lookout"),
      Triple(3.4f, 3.8f, StructurePropKind.WIND_TURBINE to "NW Glacier Wind Turbine Alpha"),
      Triple(4.8f, 3.4f, StructurePropKind.FUEL_SILO to "NW Cryo Tank Reservoir"),
      Triple(3.6f, 5.4f, StructurePropKind.SANDBAG_BARRICADE to "NW Mountain Fortification"),
      Triple(5.2f, 4.8f, StructurePropKind.TREE_GROVE to "NW Pine Forest Grove"),

      // NE Sector (Foundry / Rust / Nuketown)
      Triple(19.1f, 4.6f, StructurePropKind.BUNKER to "NE Foundry Bastion"),
      Triple(20.4f, 3.6f, StructurePropKind.CARGO_CRANE to "NE Foundry Heavy Crane"),
      Triple(18.6f, 3.4f, StructurePropKind.FUEL_SILO to "NE Smelter Storage Silo"),
      Triple(20.6f, 5.2f, StructurePropKind.WIND_TURBINE to "NE Plateau Turbine"),
      Triple(19.6f, 5.6f, StructurePropKind.SANDBAG_BARRICADE to "NE Outpost Sandbags"),

      // SW Sector (Bio Swamp / Flesh Pits)
      Triple(4.6f, 19.0f, StructurePropKind.CUBE_STACK to "SW Bio Vault Stack"),
      Triple(3.6f, 20.4f, StructurePropKind.FUEL_SILO to "SW Chemical Silo"),
      Triple(5.4f, 20.4f, StructurePropKind.TREE_GROVE to "SW Mangrove Grove"),
      Triple(3.4f, 18.6f, StructurePropKind.WIND_TURBINE to "SW Swamp Turbine"),
      Triple(4.8f, 18.2f, StructurePropKind.SANDBAG_BARRICADE to "SW Bayou Sandbag Nest"),

      // SE Sector (Rift / Starkiller / Void)
      Triple(19.0f, 19.0f, StructurePropKind.MONUMENT to "SE Rift Monolith"),
      Triple(20.4f, 20.2f, StructurePropKind.COMM_TOWER to "SE Kyber Core Mast"),
      Triple(18.4f, 20.4f, StructurePropKind.SOLAR_ARRAY to "SE Energy Collector Grid"),
      Triple(20.2f, 18.6f, StructurePropKind.CARGO_CRANE to "SE Gantry Crane"),
      Triple(19.4f, 18.2f, StructurePropKind.SANDBAG_BARRICADE to "SE Perimeter Defense Wall"),

      // User-Drawing Rebuilt In-Arena & Empire City Landmarks
      Triple(ARENA_CENTER + 0.36f, ARENA_CENTER - 0.68f, StructurePropKind.HOLOGRAM_CUBE to "Orange Wireframe Hologram Cube"),
      Triple(ARENA_CENTER - 0.96f, ARENA_CENTER + 0.38f, StructurePropKind.BLACKGATE_FENCE to "Blackgate Chain-Link Wing"),
      Triple(ARENA_CENTER + 0.72f, ARENA_CENTER - 0.04f, StructurePropKind.DUP_BARRIER_RAIL to "DUP Slotted Electric Subway Rail"),
      Triple(ARENA_CENTER - 0.14f, ARENA_CENTER - 0.76f, StructurePropKind.RAINBOW_BRIDGE to "TUU 5-Color Rainbow Path"),
      Triple(ARENA_CENTER + 0.42f, ARENA_CENTER + 0.72f, StructurePropKind.HIVE_SPIRE to "Water Hive Geodesic Spire"),
      Triple(4.2f, 3.8f, StructurePropKind.BLACKGATE_FENCE to "Gotham Harbor Viaduct Railing"),
      Triple(12.2f, 4.1f, StructurePropKind.HIVE_SPIRE to "Gentek Bio-Tendril Atrium"),
      Triple(19.8f, 4.2f, StructurePropKind.HOLOGRAM_CUBE to "Water Hive Neon Hologram Cube"),
      Triple(4.1f, 11.9f, StructurePropKind.BLACKGATE_FENCE to "Blackgate Security Checkpoint"),
      Triple(19.9f, 12.1f, StructurePropKind.DUP_BARRIER_RAIL to "Electric Subway Rail Overpass"),
      Triple(4.1f, 19.7f, StructurePropKind.RAINBOW_BRIDGE to "CoD Stories Rainbow Teleporter Path"),
      Triple(12.0f, 19.5f, StructurePropKind.TREE_GROVE to "Edenian Living Forest Canopy"),
      Triple(19.6f, 19.6f, StructurePropKind.HOLOGRAM_CUBE to "Neon Cube Matrix Terminal"),
      Triple(ARENA_CENTER + 0.88f, ARENA_CENTER - 0.42f, StructurePropKind.DOOMSDAY_MONOLITH to "Doomsday Bone-Crest Obelisk"),
      Triple(6.95f, 7.35f, StructurePropKind.DOOMSDAY_MONOLITH to "Zero-Hour Clockwork Doom Dial"),
      Triple(ARENA_CENTER - 0.78f, ARENA_CENTER + 0.68f, StructurePropKind.ZOMBIE_WINDOW_BARRICADE to "CoD Stories Boarded Window Barricade"),
      Triple(ARENA_CENTER + 0.64f, ARENA_CENTER - 0.68f, StructurePropKind.WATER_HYDRA_BASIN to "Origins Water Hydra Crystal Basin"),
      Triple(ARENA_CENTER - 0.34f, ARENA_CENTER + 0.84f, StructurePropKind.GENTEK_TENDRIL_PYLON to "Gentek Black-Orange Tendril Pylon"),
    ) + (if (isBrickVerseMap) listOf(
      Triple(ARENA_CENTER - 0.48f, ARENA_CENTER - 0.38f, StructurePropKind.LEGO_BRICK_STACK to "Master Builder Red/Yellow Brick Stack"),
      Triple(ARENA_CENTER + 0.52f, ARENA_CENTER + 0.44f, StructurePropKind.LEGO_BRICK_STACK to "Lego Blue/Green Stud Tower"),
      Triple(ARENA_CENTER - 0.74f, ARENA_CENTER + 0.28f, StructurePropKind.LEGO_BRICK_STACK to "Interlocking Crossover Brick Plinth"),
      Triple(ARENA_CENTER + 0.28f, ARENA_CENTER - 0.74f, StructurePropKind.RAINBOW_BRIDGE to "Lego Color-Band Rainbow Walkway"),
    ) else emptyList()) + (if (isCodSeriesMap || isBo3Map) listOf(
      Triple(ARENA_CENTER - 0.42f, ARENA_CENTER + 0.46f, StructurePropKind.ZOMBIE_WINDOW_BARRICADE to "Boarded Zombie Breach Window West"),
      Triple(ARENA_CENTER + 0.46f, ARENA_CENTER - 0.48f, StructurePropKind.ZOMBIE_WINDOW_BARRICADE to "Boarded Zombie Breach Window East"),
      Triple(ARENA_CENTER + 0.08f, ARENA_CENTER - 0.64f, StructurePropKind.RAINBOW_BRIDGE to "CoD Stories Elemental Wave Path"),
    ) else emptyList()) + (if (isGothamArkhamMap) listOf(
      Triple(ARENA_CENTER - 0.46f, ARENA_CENTER - 0.42f, StructurePropKind.BLACKGATE_FENCE to "Blackgate Courtyard Chain-Link Gate"),
      Triple(ARENA_CENTER + 0.58f, ARENA_CENTER - 0.64f, StructurePropKind.WATER_HYDRA_BASIN to "Gotham Harbor Glide Basin & Ladder"),
      Triple(ARENA_CENTER + 0.44f, ARENA_CENTER + 0.42f, StructurePropKind.HOLOGRAM_CUBE to "Wayne Detective Blue Hologram Crate"),
    ) else emptyList()) + (if (isBlacklightMap) listOf(
      Triple(ARENA_CENTER - 0.44f, ARENA_CENTER - 0.48f, StructurePropKind.GENTEK_TENDRIL_PYLON to "Gentek Bio-Tendril Pillar Alpha"),
      Triple(ARENA_CENTER + 0.56f, ARENA_CENTER + 0.48f, StructurePropKind.GENTEK_TENDRIL_PYLON to "Gentek Bio-Tendril Pillar Beta"),
      Triple(ARENA_CENTER + 0.60f, ARENA_CENTER - 0.64f, StructurePropKind.WATER_HYDRA_BASIN to "Water Hive Spiked Hydra Channel"),
    ) else emptyList()) + (if (isEmpireCityMap) listOf(
      Triple(ARENA_CENTER - 0.38f, ARENA_CENTER + 0.64f, StructurePropKind.DUP_BARRIER_RAIL to "Empire City Slotted Blue Rail"),
      Triple(ARENA_CENTER - 0.72f, ARENA_CENTER - 0.72f, StructurePropKind.HOLOGRAM_CUBE to "Rebuilt Empire Hologram Node"),
      Triple(ARENA_CENTER + 0.92f, ARENA_CENTER + 0.32f, StructurePropKind.BLACKGATE_FENCE to "Empire Security Fence Gate"),
    ) else emptyList()) + (if (isDoomsdayMap) listOf(
      Triple(ARENA_CENTER - 0.48f, ARENA_CENTER - 0.56f, StructurePropKind.DOOMSDAY_MONOLITH to "Calaton Bio-Containment Spike Pillar"),
      Triple(ARENA_CENTER + 0.48f, ARENA_CENTER + 0.52f, StructurePropKind.DOOMSDAY_MONOLITH to "Doom Sovereign Arcane Clasp Spire"),
      Triple(ARENA_CENTER - 0.64f, ARENA_CENTER + 0.62f, StructurePropKind.HOLOGRAM_CUBE to "Zero-Hour Hologram Fracture Cube"),
    ) else emptyList()) + (if (isMkOnslaughtMap) listOf(
      Triple(ARENA_CENTER - 0.34f, ARENA_CENTER - 0.62f, StructurePropKind.TREE_GROVE to "Edenian Living Forest Heart"),
      Triple(ARENA_CENTER + 0.42f, ARENA_CENTER - 0.62f, StructurePropKind.HIVE_SPIRE to "Edenian Vine Blossom Spire"),
      Triple(ARENA_CENTER - 0.68f, ARENA_CENTER + 0.56f, StructurePropKind.MONUMENT to "Outworld Coliseum Champion Obelisk"),
    ) else emptyList())
    propSpecs.forEachIndexed { idx, (px, py, kindLabel) ->
      val secCol = Color(sectionAt(px, py).accentHex)
      structureProps.add(ArenaStructureProp("prop_$idx", px, py, kindLabel.first, secCol, kindLabel.second))
    }

    // 6b. High-Altitude Sky Platform Structures (z = 0.95f — built from first areas & user drawings)
    val skyPropSpecs = listOf(
      Triple(12.9f, 12.8f, StructurePropKind.HELIPAD to "Stark-TUU Orbital Helipad"),
      Triple(10.8f, 10.6f, StructurePropKind.HOLOGRAM_CUBE to "Sky Continuation Hologram Cube"),
      Triple(10.6f, 13.0f, StructurePropKind.LEGO_BRICK_STACK to "Brick-Verse Sky Brick Watch"),
      Triple(12.0f, 8.5f, StructurePropKind.RAINBOW_BRIDGE to "TUU 5-Color Rainbow Skybridge North"),
      Triple(12.0f, 15.5f, StructurePropKind.RAINBOW_BRIDGE to "TUU 5-Color Rainbow Skybridge South"),
      Triple(8.5f, 12.0f, StructurePropKind.RAINBOW_BRIDGE to "TUU 5-Color Rainbow Skybridge West"),
      Triple(15.5f, 12.0f, StructurePropKind.RAINBOW_BRIDGE to "TUU 5-Color Rainbow Skybridge East"),
      Triple(12.8f, 4.6f, StructurePropKind.SOLAR_ARRAY to "Stark Orbital Solar Collector"),
      Triple(10.9f, 6.2f, StructurePropKind.RADAR_DISH to "Vanguard Sky Relay Dish"),
      Triple(11.1f, 19.2f, StructurePropKind.ZOMBIE_WINDOW_BARRICADE to "CoD Stories Sky Breach Window"),
      Triple(13.0f, 17.5f, StructurePropKind.SANDBAG_BARRICADE to "Aether Sky Revetment Sandbags"),
      Triple(4.8f, 12.9f, StructurePropKind.BLACKGATE_FENCE to "Gotham Harbor Sky Viaduct Fence"),
      Triple(6.2f, 10.9f, StructurePropKind.WATCHTOWER to "Arkham Overlook Sky Spire"),
      Triple(19.1f, 11.0f, StructurePropKind.HIVE_SPIRE to "Water Hive Aerial Observatory Spire"),
      Triple(17.6f, 13.0f, StructurePropKind.GENTEK_TENDRIL_PYLON to "Blacklight Airborne Tendril Pylon"),
    )
    skyPropSpecs.forEachIndexed { idx, (px, py, kindLabel) ->
      val col = when (kindLabel.first) {
        StructurePropKind.RAINBOW_BRIDGE -> Color(0xFFFFD54F)
        StructurePropKind.HOLOGRAM_CUBE -> Color(0xFF00E5FF)
        StructurePropKind.GENTEK_TENDRIL_PYLON -> Color(0xFFFF3D71)
        StructurePropKind.LEGO_BRICK_STACK -> Color(0xFFFF9100)
        else -> Color(0xFF38BDF8)
      }
      structureProps.add(ArenaStructureProp("sky_prop_$idx", px, py, kindLabel.first, col, kindLabel.second, elevationZ = 0.95f))
    }

    // 6c. Subterranean Underground Chambers Structures (z = -0.65f — Federal Bank Vault, Batcave, Empire Subway, Blackgate Crypt & Gentek Lab)
    val ugPropSpecs = listOf(
      // Central Batcomputer / Federal Bullion Sub-Vault (9.5..14.5)
      Triple(10.6f, 13.1f, StructurePropKind.HOLOGRAM_CUBE to "Batcave Holo-Tactical Cube"),
      Triple(13.2f, 10.7f, StructurePropKind.PLAZA_FOUNTAIN to "Federal Bank Bullion Vault Core"),
      Triple(10.5f, 10.5f, StructurePropKind.CUBE_STACK to "Gold Bullion & Evidence Stacks"),
      // North Blackgate Sub-Cellblock Wing (10..14, 1.8..5.0)
      Triple(10.6f, 2.6f, StructurePropKind.BLACKGATE_FENCE to "Blackgate Sub-Level Cellblock"),
      Triple(13.2f, 2.7f, StructurePropKind.BUNKER to "Arkham Detention Sub-Vault"),
      Triple(11.9f, 4.2f, StructurePropKind.ZOMBIE_WINDOW_BARRICADE to "Kino Crypt Sub-Breach Window"),
      // West Empire City Electric Subway Wing (1.8..5.0, 10..14)
      Triple(2.6f, 10.8f, StructurePropKind.DUP_BARRIER_RAIL to "Empire City Slotted Electric Subway Rail"),
      Triple(2.7f, 13.1f, StructurePropKind.DUP_BARRIER_RAIL to "DUP Conduit Track Barrier"),
      Triple(4.2f, 11.9f, StructurePropKind.CUBE_STACK to "Subway Platform Supply Crates"),
      // East Gentek / Origins Water-Hive Lab Wing (19.0..22.2, 10..14)
      Triple(20.9f, 11.9f, StructurePropKind.WATER_HYDRA_BASIN to "Origins Subterranean Hydra Basin"),
      Triple(19.6f, 13.1f, StructurePropKind.GENTEK_TENDRIL_PYLON to "Gentek Bio-Containment Pylon"),
      Triple(19.6f, 10.7f, StructurePropKind.HOLOGRAM_CUBE to "Water Hive Bio-Holocube"),
      // South Doomsday & Brick-Verse Reactor Wing (10..14, 19.0..22.2)
      Triple(10.7f, 21.1f, StructurePropKind.DOOMSDAY_MONOLITH to "Doomsday Sub-Reactor Monolith"),
      Triple(13.2f, 21.1f, StructurePropKind.LEGO_BRICK_STACK to "Brick-Verse Sub-Vault Stud Pillar"),
      Triple(12.0f, 19.6f, StructurePropKind.HIVE_SPIRE to "Vault of Glass Subterranean Conflux"),
      Triple(10.5f, 19.8f, StructurePropKind.RAINBOW_BRIDGE to "Multiverse Sub-Vault Light Bridge"),
    )
    ugPropSpecs.forEachIndexed { idx, (px, py, kindLabel) ->
      val col = when (kindLabel.first) {
        StructurePropKind.BLACKGATE_FENCE, StructurePropKind.DUP_BARRIER_RAIL -> Color(0xFF00E5FF)
        StructurePropKind.WATER_HYDRA_BASIN, StructurePropKind.HIVE_SPIRE -> Color(0xFF38BDF8)
        StructurePropKind.GENTEK_TENDRIL_PYLON, StructurePropKind.DOOMSDAY_MONOLITH -> Color(0xFFFF3D71)
        StructurePropKind.LEGO_BRICK_STACK -> Color(0xFFFFD54F)
        else -> Color(0xFFFFAB40)
      }
      structureProps.add(ArenaStructureProp("ug_prop_$idx", px, py, kindLabel.first, col, kindLabel.second, elevationZ = -0.65f))
    }

    // 7. Paired Teleporter Pads & Bifrost/Multiverse Portals
    teleporters.add(ArenaTeleporterPad("tp_center_n", "North Wing Pad", ARENA_CENTER - 0.62f, ARENA_CENTER - 0.26f, 12.0f, 4.4f, Color(0xFF00E5FF)))
    teleporters.add(ArenaTeleporterPad("tp_n_center", "Return Central Pad", 12.0f, 4.4f, ARENA_CENTER - 0.62f, ARENA_CENTER - 0.26f, Color(0xFF00E5FF)))
    teleporters.add(ArenaTeleporterPad("tp_center_e", "East Conduit Pad", ARENA_CENTER + 0.62f, ARENA_CENTER - 0.26f, 19.4f, 12.0f, Color(0xFF00E676)))
    teleporters.add(ArenaTeleporterPad("tp_e_center", "Return Central Pad", 19.4f, 12.0f, ARENA_CENTER + 0.62f, ARENA_CENTER - 0.26f, Color(0xFF00E676)))

    portals.add(ArenaPortalGate("por_center_sw", "Swamp Bio Rift", ARENA_CENTER - 0.56f, ARENA_CENTER + 0.42f, 4.5f, 19.4f, Color(0xFFE040FB)))
    portals.add(ArenaPortalGate("por_sw_se", "Diamond Rift Gate", 4.5f, 19.4f, 19.4f, 19.4f, Color(0xFFFF3D71)))
    portals.add(ArenaPortalGate("por_se_nw", "Cryo Abyss Portal", 19.4f, 19.4f, 4.5f, 4.5f, Color(0xFF40C4FF)))
    portals.add(ArenaPortalGate("por_nw_home", "Sanctum Return Portal", 4.5f, 4.5f, ARENA_CENTER - 0.56f, ARENA_CENTER + 0.42f, Color(0xFFFFD54F)))

    // 8. Elevated High-Speed Zip Lines spanning courtyards & sections
    zipLines.add(ArenaZipLine("zip_courtyard", "Central Skyline Zip Line", ARENA_CENTER - 0.90f, ARENA_CENTER + 0.75f, ARENA_CENTER + 1.75f, ARENA_CENTER + 0.15f, Color(0xFFFFD54F)))
    zipLines.add(ArenaZipLine("zip_north_run", "North Highway Zip Line", ARENA_CENTER, ARENA_CENTER - 0.85f, 12.0f, 5.2f, Color(0xFF00E5FF)))
    zipLines.add(ArenaZipLine("zip_west_run", "West Transit Zip Line", ARENA_CENTER - 0.90f, ARENA_CENTER, 5.4f, 12.0f, Color(0xFF00E676)))
    zipLines.add(ArenaZipLine("zip_south_run", "South Crypt Zip Line", ARENA_CENTER, ARENA_CENTER + 0.85f, 12.0f, 18.8f, Color(0xFFFFAB40)))

    // 8b. Multi-Sector Underground Entrances & Exits (Subterranean Vault Hatch + Trench & Boulevard Stairwells)
    undergroundPortals.add(ArenaUndergroundPortal("ug_crater_hub", "Central Plaza Bunker Hatch", 12.0f, 11.75f, surfaceZ = 0.0f, triggerRadius = 0.32f, accentColor = Color(0xFFFFD54F)))
    undergroundPortals.add(ArenaUndergroundPortal("ug_north_trench", "North Trench Stairwell", 12.0f, 2.85f, surfaceZ = -0.60f, triggerRadius = 0.45f, accentColor = Color(0xFF00E5FF)))
    undergroundPortals.add(ArenaUndergroundPortal("ug_west_trench", "West Trench Access Shaft", 2.85f, 12.0f, surfaceZ = -0.50f, triggerRadius = 0.45f, accentColor = Color(0xFF00E676)))
    undergroundPortals.add(ArenaUndergroundPortal("ug_east_subway", "East Boulevard Subway Stairs", 20.8f, 12.0f, surfaceZ = 0.0f, triggerRadius = 0.45f, accentColor = Color(0xFF40C4FF)))
    undergroundPortals.add(ArenaUndergroundPortal("ug_south_vault", "South Conduit Tunnel Entrance", 12.0f, 20.8f, surfaceZ = 0.0f, triggerRadius = 0.45f, accentColor = Color(0xFFFFAB40)))

    // 8c. High-Altitude Sky Platforms Network & Aerial Sky Ladders (Elevated at z = 0.95f)
    skyPlatforms.add(
      ArenaSkyPlatform("sky_central", "Central Sky Aerodrome", 9.8f, 9.8f, 4.4f, 4.4f, elevationZ = 0.95f, accentColor = Color(0xFF00E5FF))
    )
    skyPlatforms.add(
      ArenaSkyPlatform("sky_north", "North Bastion Platform", 10.2f, 4.0f, 3.6f, 3.2f, elevationZ = 0.95f, accentColor = Color(0xFF38BDF8))
    )
    skyPlatforms.add(
      ArenaSkyPlatform("sky_south", "South Bastion Platform", 10.2f, 16.8f, 3.6f, 3.2f, elevationZ = 0.95f, accentColor = Color(0xFFFFD54F))
    )
    skyPlatforms.add(
      ArenaSkyPlatform("sky_west", "West Terminal Platform", 4.0f, 10.2f, 3.2f, 3.6f, elevationZ = 0.95f, accentColor = Color(0xFF00E676))
    )
    skyPlatforms.add(
      ArenaSkyPlatform("sky_east", "East Observatory Platform", 16.8f, 10.2f, 3.2f, 3.6f, elevationZ = 0.95f, accentColor = Color(0xFFE040FB))
    )
    // Interconnecting Sky Catwalks / Skybridges
    skyPlatforms.add(
      ArenaSkyPlatform("bridge_n", "North Skybridge", 11.3f, 7.2f, 1.4f, 2.6f, elevationZ = 0.95f, accentColor = Color(0xFF00E5FF), isBridge = true)
    )
    skyPlatforms.add(
      ArenaSkyPlatform("bridge_s", "South Skybridge", 11.3f, 14.2f, 1.4f, 2.6f, elevationZ = 0.95f, accentColor = Color(0xFFFFD54F), isBridge = true)
    )
    skyPlatforms.add(
      ArenaSkyPlatform("bridge_w", "West Skybridge", 7.2f, 11.3f, 2.6f, 1.4f, elevationZ = 0.95f, accentColor = Color(0xFF00E676), isBridge = true)
    )
    skyPlatforms.add(
      ArenaSkyPlatform("bridge_e", "East Skybridge", 14.2f, 11.3f, 2.6f, 1.4f, elevationZ = 0.95f, accentColor = Color(0xFFE040FB), isBridge = true)
    )

    // Full-Height Sky Ladders reaching from ground (0.0f) to Sky Platforms (0.95f)
    skyLadders.add(
      ArenaSkyLadder("sl_center", "Central Sky Citadel Ladder", 12.0f, 13.9f, bottomZ = 0.0f, topZ = 0.95f, accentColor = Color(0xFFFFD54F))
    )
    skyLadders.add(
      ArenaSkyLadder("sl_north", "North Bastion Sky Ladder", 12.0f, 7.3f, bottomZ = 0.0f, topZ = 0.95f, accentColor = Color(0xFF00E5FF))
    )
    skyLadders.add(
      ArenaSkyLadder("sl_west", "West Terminal Sky Ladder", 7.3f, 12.0f, bottomZ = 0.0f, topZ = 0.95f, accentColor = Color(0xFF00E676))
    )
    skyLadders.add(
      ArenaSkyLadder("sl_east", "East Observatory Sky Ladder", 16.7f, 12.0f, bottomZ = 0.0f, topZ = 0.95f, accentColor = Color(0xFFE040FB))
    )
    skyLadders.add(
      ArenaSkyLadder("sl_south", "South Bastion Sky Ladder", 12.0f, 16.7f, bottomZ = 0.0f, topZ = 0.95f, accentColor = Color(0xFFFFD54F))
    )

    // 9. Domination (A/B/C) & Hardpoint Control Zones for Multiplayer modes
    if (modeId == "mp_domination") {
      controlZones.add(ArenaControlZone("dom_a", "FLAG A", ARENA_CENTER - 0.85f, ARENA_CENTER - 0.45f, 0.42f, ownerTeam = 1, captureProgress = 1f))
      controlZones.add(ArenaControlZone("dom_b", "FLAG B", ARENA_CENTER, ARENA_CENTER + 0.35f, 0.42f, ownerTeam = 0, captureProgress = 0f))
      controlZones.add(ArenaControlZone("dom_c", "FLAG C", ARENA_CENTER + 0.90f, ARENA_CENTER - 0.45f, 0.42f, ownerTeam = -1, captureProgress = -1f))
    } else if (modeId == "mp_hardpoint") {
      controlZones.add(ArenaControlZone("hp_1", "HARDPOINT P1", ARENA_CENTER, ARENA_CENTER + 0.25f, 0.46f, isActiveHardpoint = true))
      controlZones.add(ArenaControlZone("hp_2", "HARDPOINT P2", ARENA_CENTER - 0.95f, ARENA_CENTER - 0.40f, 0.46f, isActiveHardpoint = false))
      controlZones.add(ArenaControlZone("hp_3", "HARDPOINT P3", ARENA_CENTER + 0.95f, ARENA_CENTER - 0.40f, 0.46f, isActiveHardpoint = false))
    }

    // 10. Varied Hidden Cat Easter Eggs (diverse patterns & multi-color palettes)
    val catOffsetAngle = (world.id.hashCode() and 0x7) * 0.78f
    catEasterEggs.add(
      ArenaCatEasterEgg(
        id = "cat_${world.id}_${progression.activeAreaId}",
        x = ARENA_CENTER + cos(catOffsetAngle) * 0.56f,
        y = ARENA_CENTER + sin(catOffsetAngle) * 0.56f,
        name = "${world.title.substringBefore(" ")} Calico Cat",
        pattern = CompanionFurPattern.CALICO,
        primaryHex = 0xFFFFD54F,
        secondaryHex = 0xFFFF7043,
        accentHex = 0xFF263238,
      )
    )
    catEasterEggs.add(
      ArenaCatEasterEgg(
        id = "cat_tuxedo_${world.id}",
        x = ARENA_CENTER - 0.78f,
        y = ARENA_CENTER + 0.52f,
        name = "Tuxedo Sentinel Cat",
        pattern = CompanionFurPattern.TUXEDO,
        primaryHex = 0xFF1A2234,
        secondaryHex = 0xFFF8FAFC,
        accentHex = 0xFF00E5FF,
      )
    )
    catEasterEggs.add(
      ArenaCatEasterEgg(
        id = "cat_verdansk_outer_${world.id}",
        x = 20.1f,
        y = 5.4f,
        name = "Neon Tiger Cat",
        pattern = CompanionFurPattern.STRIPED,
        primaryHex = 0xFFFF9100,
        secondaryHex = 0xFF1A1024,
        accentHex = 0xFFE040FB,
      )
    )
    catEasterEggs.add(
      ArenaCatEasterEgg(
        id = "cat_cyber_sw_${world.id}",
        x = 4.3f,
        y = 18.6f,
        name = "Cyber-Rune Panther Cat",
        pattern = CompanionFurPattern.CYBER_RUNE,
        primaryHex = 0xFF162038,
        secondaryHex = 0xFF00E676,
        accentHex = 0xFF40C4FF,
      )
    )

    // 11. Hidden Dog Easter Eggs (varied fur patterns & multi-color character coats)
    dogEasterEggs.add(
      ArenaDogEasterEgg(
        id = "dog_courtyard_${world.id}",
        x = ARENA_CENTER - 0.50f,
        y = ARENA_CENTER - 0.62f,
        name = "Riley Spotted K9",
        pattern = CompanionFurPattern.SPOTTED,
        primaryHex = 0xFFEFEBE9,
        secondaryHex = 0xFF3E2723,
        accentHex = 0xFFFFAB40,
      )
    )
    dogEasterEggs.add(
      ArenaDogEasterEgg(
        id = "dog_east_${world.id}",
        x = ARENA_CENTER + 0.84f,
        y = ARENA_CENTER + 0.44f,
        name = "Timber Tiger Hound",
        pattern = CompanionFurPattern.STRIPED,
        primaryHex = 0xFFD84315,
        secondaryHex = 0xFF212121,
        accentHex = 0xFF00E5FF,
      )
    )
    dogEasterEggs.add(
      ArenaDogEasterEgg(
        id = "dog_north_${world.id}",
        x = 12.2f,
        y = 3.9f,
        name = "Kyber Tuxedo Wolf",
        pattern = CompanionFurPattern.TUXEDO,
        primaryHex = 0xFF263238,
        secondaryHex = 0xFFECEFF1,
        accentHex = 0xFF40C4FF,
      )
    )
    dogEasterEggs.add(
      ArenaDogEasterEgg(
        id = "dog_south_${world.id}",
        x = 12.8f,
        y = 19.6f,
        name = "Runic Cerberus Pup",
        pattern = CompanionFurPattern.CYBER_RUNE,
        primaryHex = 0xFF311B92,
        secondaryHex = 0xFFE040FB,
        accentHex = 0xFFFFD54F,
      )
    )

    // 12. Remade Easter Eggs from User Drawings (11 Sketchbook Relics distributed across courtyard & sections)
    val eggCoords = listOf(
      Pair(ARENA_CENTER + 0.52f, ARENA_CENTER - 0.46f), // ORIGINS_CONTINUATION_WHEEL
      Pair(ARENA_CENTER - 0.86f, ARENA_CENTER - 0.34f), // WATER_HYDRA_TRIDENT
      Pair(ARENA_CENTER + 0.04f, ARENA_CENTER + 0.72f), // ORIGINS_PLASMA_CANISTER
      Pair(4.4f, 12.1f),                                // PROTOTYPE_MUTANT_STAR
      Pair(19.4f, 12.4f),                               // ARKHAM_VAULT_CUBE
      Pair(12.0f, 5.8f),                                // TUU_DC_SHIELD_CREST
      Pair(12.2f, 18.6f),                               // DUP_CONDUIT_SLAB
      Pair(ARENA_CENTER + 0.74f, ARENA_CENTER + 0.46f), // DEAD_SPACE_RIG_MARKER
      Pair(4.2f, 4.9f),                                 // MARVEL_GAMMA_TITAN
      Pair(19.8f, 4.8f),                                // COD_CIRCUIT_VANGUARD
      Pair(19.8f, 19.2f),                               // MK_DUAL_BLADE_CREST
      Pair(ARENA_CENTER + 0.92f, ARENA_CENTER - 0.20f), // DOOMSDAY_BONE_CREST
    )
    DrawingEasterEggKind.entries.forEachIndexed { idx, kind ->
      val (ex, ey) = eggCoords[idx % eggCoords.size]
      drawingEasterEggs.add(
        ArenaDrawingEasterEgg(
          id = "drawing_egg_${kind.name.lowercase()}",
          x = ex,
          y = ey,
          kind = kind,
          accentColor = kind.accentColor,
        )
      )
    }
    // Sky Platform & Underground Sketchbook Relics (from user drawings)
    val subRealmEggs = listOf(
      Triple(Pair(11.0f, 12.1f), DrawingEasterEggKind.ORIGINS_CONTINUATION_WHEEL, 0.95f),
      Triple(Pair(12.9f, 5.1f), DrawingEasterEggKind.ARKHAM_VAULT_CUBE, 0.95f),
      Triple(Pair(4.9f, 12.6f), DrawingEasterEggKind.TUU_DC_SHIELD_CREST, 0.95f),
      Triple(Pair(18.7f, 11.1f), DrawingEasterEggKind.COD_CIRCUIT_VANGUARD, 0.95f),
      Triple(Pair(12.1f, 12.8f), DrawingEasterEggKind.DEAD_SPACE_RIG_MARKER, -0.65f),
      Triple(Pair(3.1f, 11.9f), DrawingEasterEggKind.DUP_CONDUIT_SLAB, -0.65f),
      Triple(Pair(20.6f, 12.1f), DrawingEasterEggKind.WATER_HYDRA_TRIDENT, -0.65f),
      Triple(Pair(11.9f, 3.1f), DrawingEasterEggKind.PROTOTYPE_MUTANT_STAR, -0.65f),
      Triple(Pair(12.1f, 20.9f), DrawingEasterEggKind.DOOMSDAY_BONE_CREST, -0.65f),
    )
    subRealmEggs.forEachIndexed { idx, (pos, kind, ez) ->
      val tag = if (ez > 0f) "sky" else "ug"
      drawingEasterEggs.add(
        ArenaDrawingEasterEgg(
          id = "${tag}_egg_${idx}_${kind.name.lowercase()}",
          x = pos.first,
          y = pos.second,
          kind = kind,
          accentColor = kind.accentColor,
          elevationZ = ez,
        )
      )
    }

    // 13. Moving World Trains, Maglev Trams, Streetcar Trolleys & Transit Buses in Their Respective Corridors
    transitUnits.clear()
    worldParkedVehicles.clear()
    transitUnits.add(
      ArenaTransitUnit(
        id = "transit_express_train_main",
        name = when {
          isEmpireCityMap -> "Empire City Electric Subway Express"
          isSwPrequelsMap || world.id == "sector_star_wars_nexus" -> "Coruscant Freight Mag-Train"
          else -> "Nexus Cross-Sector Express Train"
        },
        kind = ArenaTransitKind.EXPRESS_TRAIN,
        worldTag = "CENTRAL EAST-WEST RAIL",
        x1 = 4.0f,
        y1 = 12.16f,
        x2 = 20.0f,
        y2 = 12.16f,
        progress = 0.44f,
        dir = 1,
        speed = 0.0014f,
        accentColor = if (isEmpireCityMap) Color(0xFF00E5FF) else Color(0xFFFFD54F),
      )
    )
    transitUnits.add(
      ArenaTransitUnit(
        id = "transit_north_train",
        name = "Northern Frontier Armored Rail Express",
        kind = ArenaTransitKind.EXPRESS_TRAIN,
        worldTag = "NORTH RAIL VIADUCT",
        x1 = 4.2f,
        y1 = 4.10f,
        x2 = 19.8f,
        y2 = 4.10f,
        progress = 0.62f,
        dir = -1,
        speed = 0.0015f,
        accentColor = Color(0xFF40C4FF),
      )
    )
    transitUnits.add(
      ArenaTransitUnit(
        id = "transit_courtyard_tram",
        name = when {
          isDeadSpaceMap -> "USG Ishimura Engineering Maglev Tram"
          isEmpireCityMap -> "DUP Slotted Rail Conduit Tram"
          isMkOnslaughtMap -> "Edenian Living Forest Sky-Tram"
          else -> "Courtyard Stasis Maglev Tram"
        },
        kind = ArenaTransitKind.MINING_TRAM,
        worldTag = "TRAM JUNCTION LINE",
        x1 = ARENA_CENTER - 1.55f,
        y1 = ARENA_CENTER - 0.78f,
        x2 = ARENA_CENTER + 1.55f,
        y2 = ARENA_CENTER - 0.78f,
        progress = 0.30f,
        dir = 1,
        speed = 0.0022f,
        accentColor = when {
          isMkOnslaughtMap -> Color(0xFF00E676)
          isEmpireCityMap -> Color(0xFF29B6F6)
          else -> Color(0xFF38BDF8)
        },
      )
    )
    transitUnits.add(
      ArenaTransitUnit(
        id = "transit_nw_tram",
        name = "Industrial Deck Shuttle Tram",
        kind = ArenaTransitKind.MINING_TRAM,
        worldTag = "NW ENGINEERING DECK",
        x1 = 3.5f,
        y1 = 5.45f,
        x2 = 6.9f,
        y2 = 5.45f,
        progress = 0.50f,
        dir = 1,
        speed = 0.0024f,
        accentColor = Color(0xFFFF9100),
      )
    )
    transitUnits.add(
      ArenaTransitUnit(
        id = "transit_central_trolley",
        name = when {
          isEmpireCityMap -> "Neon District Catenary Trolley"
          isMkOnslaughtMap -> "Outworld Courtyard Heritage Trolley"
          else -> "Central Boulevard Streetcar Trolley"
        },
        kind = ArenaTransitKind.STREET_TROLLEY,
        worldTag = "BOULEVARD STREETCAR",
        x1 = 12.18f,
        y1 = 9.4f,
        x2 = 12.18f,
        y2 = 14.6f,
        progress = 0.28f,
        dir = 1,
        speed = 0.0019f,
        accentColor = Color(0xFFFFAB40),
      )
    )
    transitUnits.add(
      ArenaTransitUnit(
        id = "transit_south_trolley",
        name = "Gotham Commons Catenary Trolley",
        kind = ArenaTransitKind.STREET_TROLLEY,
        worldTag = "SOUTH HARBOR TRACK",
        x1 = 11.75f,
        y1 = 17.6f,
        x2 = 11.75f,
        y2 = 21.3f,
        progress = 0.55f,
        dir = -1,
        speed = 0.0018f,
        accentColor = Color(0xFFFF5252),
      )
    )
    transitUnits.add(
      ArenaTransitUnit(
        id = "transit_west_bus",
        name = "Green Run Armored Transit Bus",
        kind = ArenaTransitKind.ARMORED_BUS,
        worldTag = "WEST TRANSIT LOOP",
        x1 = 4.35f,
        y1 = 9.8f,
        x2 = 4.35f,
        y2 = 14.4f,
        progress = 0.38f,
        dir = 1,
        speed = 0.0017f,
        accentColor = Color(0xFFFF9100),
      )
    )

    // 14. Parked Thematic Multiverse Vehicles & Collection Omni-Rig Stationed at Respective Map Landmarks
    val equippedVehId = activeVehicleSpec?.id
    val parkedPlacements = listOf(
      Triple("vehicle_collection_nexus_crawler", "Omni-Collection Showcase Plaza", Pair(ARENA_CENTER + 0.14f, ARENA_CENTER - 0.56f)),
      Triple("vehicle_city_patrol_cruiser", "Boulevard Police Curb", Pair(ARENA_CENTER - 0.22f, ARENA_CENTER + 0.68f)),
      Triple("vehicle_frontier_pickup", "Frontier Freight Staging", Pair(6.20f, 11.45f)),
      Triple("vehicle_ishimura_tram", "Engineering Tram Yard", Pair(ARENA_CENTER - 0.68f, ARENA_CENTER - 0.84f)),
      Triple("vehicle_san_fran_trolley", "Central Trolley Turnout", Pair(ARENA_CENTER + 0.36f, ARENA_CENTER + 0.62f)),
      Triple("vehicle_empire_subway_train", "Slotted Subway Spur", Pair(ARENA_CENTER + 0.96f, ARENA_CENTER + 0.06f)),
      Triple("vehicle_tranzit_bus", "West Transit Bus Depot", Pair(5.45f, 12.25f)),
      Triple("vehicle_arkham_tumbler", "Blackgate Viaduct Ramp", Pair(ARENA_CENTER + 0.88f, ARENA_CENTER - 0.72f)),
      Triple("vehicle_stark_quinjet", "North Extraction Helipad", Pair(12.35f, 5.15f)),
      Triple("vehicle_blacklight_apc", "NW Gentek Motorpool", Pair(4.90f, 5.15f)),
      Triple("vehicle_republic_gunship", "NE Kyber Landing Pad", Pair(19.15f, 4.95f)),
      Triple("vehicle_edenian_chariot", "South Edenian Sanctuary", Pair(11.60f, 18.85f)),
      Triple("vehicle_rail_skimmer", "East Mag-Rail Siding", Pair(19.15f, 12.30f)),
    )
    parkedPlacements.forEachIndexed { pIdx, (vehId, placeTag, coord) ->
      if (vehId != equippedVehId) {
        val spec = com.example.data.model.MultiverseVehicleCatalog.byId(vehId)
        if (spec != null) {
          worldParkedVehicles.add(
            ArenaWorldParkedVehicle(
              id = "parked_${vehId}_$pIdx",
              spec = spec,
              placeTag = placeTag,
              x = coord.first.coerceIn(0.4f, ARENA_WORLD_SIZE - 0.4f),
              y = coord.second.coerceIn(0.4f, ARENA_WORLD_SIZE - 0.4f),
              facingAngle = (pIdx % 4) * (PI.toFloat() * 0.5f),
            )
          )
        }
      }
    }

    // 15. General Non-Drivable Ambient Street & Depot Vehicles (scenic traffic & heavy loaders)
    ambientNonDrivableVehicles.clear()
    val ambientSpecs = listOf(
      ArenaAmbientWorldVehicle("amb_sedan_1", "Parked City Taxi Sedan", ArenaAmbientVehicleKind.SEDAN, ARENA_CENTER - 0.42f, ARENA_CENTER + 0.28f, 0f, Color(0xFFFFD54F)),
      ArenaAmbientWorldVehicle("amb_amb_1", "Medical Evacuation Ambulance", ArenaAmbientVehicleKind.EMERGENCY_AMBULANCE, ARENA_CENTER + 0.56f, ARENA_CENTER + 0.34f, PI.toFloat(), Color(0xFFFF3D71)),
      ArenaAmbientWorldVehicle("amb_truck_1", "Bank Bullion Cargo Box Truck", ArenaAmbientVehicleKind.BOX_TRUCK, ARENA_CENTER - 0.94f, ARENA_CENTER - 0.14f, PI.toFloat() * 0.5f, Color(0xFF90CAF9)),
      ArenaAmbientWorldVehicle("amb_van_1", "Conduit Grid Service Van", ArenaAmbientVehicleKind.SERVICE_VAN, ARENA_CENTER + 0.46f, ARENA_CENTER - 0.98f, 0.25f, Color(0xFF00E5FF)),
      ArenaAmbientWorldVehicle("amb_forklift_1", "Ishimura Cargo Bay Forklift", ArenaAmbientVehicleKind.FORKLIFT_LOADER, 4.45f, 4.35f, 0.8f, Color(0xFFFFAB40)),
      ArenaAmbientWorldVehicle("amb_sedan_2", "Aborted Blackwatch Sedan", ArenaAmbientVehicleKind.SEDAN, 5.10f, 13.45f, -0.4f, Color(0xFFB0BEC5), isWrecked = true),
      ArenaAmbientWorldVehicle("amb_truck_2", "East Conduit Supply Hauler", ArenaAmbientVehicleKind.BOX_TRUCK, 19.20f, 11.20f, PI.toFloat() * 0.5f, Color(0xFF40C4FF)),
      ArenaAmbientWorldVehicle("amb_amb_2", "Blackgate Field Triage Unit", ArenaAmbientVehicleKind.EMERGENCY_AMBULANCE, 12.60f, 18.40f, 0f, Color(0xFFFF5252)),
      ArenaAmbientWorldVehicle("amb_forklift_2", "North Depot Hydraulic Loader", ArenaAmbientVehicleKind.FORKLIFT_LOADER, 11.45f, 4.55f, 2.2f, Color(0xFFFF9100)),
      ArenaAmbientWorldVehicle("amb_van_2", "Harbor Maintenance Van", ArenaAmbientVehicleKind.SERVICE_VAN, 18.85f, 19.15f, -1.2f, Color(0xFF69F0AE)),
    )
    ambientNonDrivableVehicles.addAll(ambientSpecs)
  }

  private fun spawnAreaCollectibles() {
    // Spawn initial Blast Shards, Perk Cans/Bottles, Colored Essence Orbs, and Blast Cores inside buildings
    val allOutfits = MultiverseArsenalCatalog.outfits
    val isHeroFrontier = progression.activeAreaId == "area_hero_frontier"
    buildings.forEachIndexed { idx, b ->
      val cx = b.x + b.width * 0.5f
      val cy = b.y + b.height * 0.5f
      collectibles.add(ArenaCollectible(cx - 0.05f, cy, ArenaCollectibleKind.BLAST_SHARD, amount = 4L))
      val perk = MultiverseArsenalCatalog.perkDrinks[idx % MultiverseArsenalCatalog.perkDrinks.size]
      collectibles.add(ArenaCollectible(cx + 0.05f, cy, ArenaCollectibleKind.PERK_DRINK, subId = perk.id, amount = 1L, color = Color(perk.colorHex)))
      val core = BlastCoreColor.entries[idx % BlastCoreColor.entries.size]
      collectibles.add(ArenaCollectible(cx, cy + 0.04f, ArenaCollectibleKind.BLAST_CORE, subId = core.id, amount = 1L, color = Color(core.colorHex)))
      val outfit = allOutfits[(idx * 5) % allOutfits.size]
      collectibles.add(ArenaCollectible(cx, cy - 0.05f, ArenaCollectibleKind.CHARACTER_SHARD, subId = outfit.id, amount = if (isHeroFrontier) 2L else 1L, color = Color(outfit.primaryHex)))
      val resPair = com.example.data.model.MultiverseSystemsCatalog.environmentalResourceSpecs[idx % com.example.data.model.MultiverseSystemsCatalog.environmentalResourceSpecs.size]
      collectibles.add(ArenaCollectible(cx - 0.06f, cy + 0.05f, ArenaCollectibleKind.ENV_RESOURCE, subId = resPair.first, amount = 4L))
      val shardPair = com.example.data.model.MultiverseSystemsCatalog.systemShardDomains[idx % com.example.data.model.MultiverseSystemsCatalog.systemShardDomains.size]
      collectibles.add(ArenaCollectible(cx + 0.06f, cy - 0.05f, ArenaCollectibleKind.SYSTEM_SHARD, subId = shardPair.first, amount = 3L))
    }
    // Perimeter & Base Citadel starter Gold, Diamonds, TUUCash & Crystal Nodes
    val isBankVaultArea = progression.activeAreaId.contains("bank") || progression.activeAreaId.contains("vault")
    collectibles.add(ArenaCollectible(baseX - 0.14f, baseY - 0.10f, ArenaCollectibleKind.GOLD_COIN, amount = if (isBankVaultArea) 280L else 95L))
    collectibles.add(ArenaCollectible(baseX + 0.14f, baseY - 0.10f, ArenaCollectibleKind.DIAMOND_GEM, amount = if (isBankVaultArea) 75L else 28L))
    collectibles.add(ArenaCollectible(baseX, baseY - 0.16f, ArenaCollectibleKind.TUU_CASH, amount = if (isBankVaultArea) 900L else 320L))
    collectibles.add(ArenaCollectible(baseX + 0.16f, baseY + 0.12f, ArenaCollectibleKind.CRYSTAL_NODE, subId = "kyber_cache", amount = 1L))
    // Spawn Courtyard Bank & Vault Loot Caches + Outer Bank (SW) & Vault (SE) caches
    collectibles.add(ArenaCollectible(ARENA_CENTER - 0.48f, ARENA_CENTER - 0.14f, ArenaCollectibleKind.TUU_CASH, amount = 450L))
    collectibles.add(ArenaCollectible(ARENA_CENTER - 0.42f, ARENA_CENTER - 0.10f, ArenaCollectibleKind.GOLD_COIN, amount = 180L))
    collectibles.add(ArenaCollectible(ARENA_CENTER - 0.48f, ARENA_CENTER + 0.44f, ArenaCollectibleKind.DIAMOND_GEM, amount = 45L))
    collectibles.add(ArenaCollectible(ARENA_CENTER - 0.40f, ARENA_CENTER + 0.44f, ArenaCollectibleKind.TUU_CASH, amount = 400L))
    collectibles.add(ArenaCollectible(3.9f, 19.8f, ArenaCollectibleKind.TUU_CASH, amount = 450L))
    collectibles.add(ArenaCollectible(3.8f, 19.6f, ArenaCollectibleKind.GOLD_COIN, amount = 180L))
    collectibles.add(ArenaCollectible(19.9f, 19.8f, ArenaCollectibleKind.DIAMOND_GEM, amount = 42L))
    collectibles.add(ArenaCollectible(19.7f, 19.6f, ArenaCollectibleKind.TUU_CASH, amount = 400L))
    if (isBankVaultArea) {
      val vaultSpots = listOf(
        Pair(ARENA_CENTER + 0.45f, ARENA_CENTER + 0.45f),
        Pair(ARENA_CENTER - 0.45f, ARENA_CENTER + 0.45f),
        Pair(12.0f, 4.2f),
        Pair(20.0f, 12.0f),
        Pair(4.0f, 12.0f),
        Pair(12.0f, 20.0f),
      )
      vaultSpots.forEachIndexed { vIdx, (vx, vy) ->
        collectibles.add(ArenaCollectible(vx, vy, ArenaCollectibleKind.DIAMOND_GEM, amount = 45L))
        collectibles.add(ArenaCollectible(vx + 0.06f, vy, ArenaCollectibleKind.TUU_CASH, amount = 550L))
        if (vIdx % 2 == 0) collectibles.add(ArenaCollectible(vx - 0.06f, vy, ArenaCollectibleKind.GOLD_COIN, amount = 220L))
      }
    }
    // Courtyard, Hero Patrol & Hero Frontier bonus character hunt shards
    val shardCount = when {
      modeId == "hero_patrol" -> 6
      isHeroFrontier -> 6
      else -> 2
    }
    for (s in 0 until shardCount) {
      val ang = s * (2f * PI.toFloat() / shardCount)
      val outfit = if (modeId == "hero_patrol" && s % 2 == 0) {
        allOutfits.firstOrNull { it.characterGroup == com.example.data.model.CharacterUniverseGroup.SPIDERMAN || it.characterGroup == com.example.data.model.CharacterUniverseGroup.BATMAN }
          ?: allOutfits[Random.nextInt(allOutfits.size)]
      } else {
        allOutfits[Random.nextInt(allOutfits.size)]
      }
      var sx = playerX + cos(ang) * 0.44f
      var sy = playerY + sin(ang) * 0.44f
      if (isPointInAnyBuilding(sx, sy, 0.06f) || isCoordNearObstacleOrPortal(sx, sy, 0.06f)) {
        val safe = findSafeSpawnCoords(0.36f, 0.65f, margin = 0.30f, preferredAngle = ang, avoidBuildings = true)
        sx = safe.first
        sy = safe.second
      }
      collectibles.add(
        ArenaCollectible(
          x = sx,
          y = sy,
          kind = ArenaCollectibleKind.CHARACTER_SHARD,
          subId = outfit.id,
          amount = if (isHeroFrontier || modeId == "hero_patrol") 2L else 1L,
          color = Color(outfit.secondaryHex),
          life = 1400f,
        )
      )
    }

    // Stuffed Animal Collectibles (Stuffed Animal Cat Tom & Friends across Courtyard and Outer Sectors)
    val plushSpots = listOf(
      Triple("plush_tom", ARENA_CENTER + 0.30f, ARENA_CENTER + 0.28f),
      Triple("plush_felix", ARENA_CENTER - 0.52f, ARENA_CENTER + 0.34f),
      Triple("plush_jeffery", ARENA_CENTER + 0.48f, ARENA_CENTER - 0.34f),
      Triple("plush_tom_tabby", 12.2f, 5.4f),
      Triple("plush_ghost", 4.6f, 12.4f),
      Triple("plush_bat", 19.4f, 12.2f),
    )
    plushSpots.forEach { (plushId, px, py) ->
      val pSpec = StuffedAnimalCatalog.byId(plushId)
      collectibles.add(
        ArenaCollectible(
          x = px,
          y = py,
          kind = ArenaCollectibleKind.STUFFED_ANIMAL,
          subId = plushId,
          amount = 1L,
          color = Color(pSpec?.accentHex ?: 0xFFFF80ABL),
          life = 3600f,
        )
      )
    }

    // High-Altitude Sky Platform Collectibles (z = 0.95f)
    val skyLootSpots = listOf(
      Triple(11.6f, 11.4f, ArenaCollectibleKind.DIAMOND_GEM to 40L),
      Triple(12.4f, 12.5f, ArenaCollectibleKind.TUU_CASH to 600L),
      Triple(11.8f, 5.6f, ArenaCollectibleKind.BLAST_CORE to 1L),
      Triple(12.4f, 18.2f, ArenaCollectibleKind.PERK_DRINK to 1L),
      Triple(5.6f, 12.3f, ArenaCollectibleKind.BLAST_SHARD to 8L),
      Triple(18.5f, 11.6f, ArenaCollectibleKind.CRYSTAL_NODE to 1L),
      Triple(12.0f, 8.6f, ArenaCollectibleKind.GOLD_COIN to 160L),
      Triple(12.0f, 15.4f, ArenaCollectibleKind.GOLD_COIN to 160L),
    )
    skyLootSpots.forEachIndexed { idx, (sx, sy, kindAmt) ->
      val outfit = allOutfits[(idx * 3 + 2) % allOutfits.size]
      val perk = MultiverseArsenalCatalog.perkDrinks[idx % MultiverseArsenalCatalog.perkDrinks.size]
      val core = BlastCoreColor.entries[idx % BlastCoreColor.entries.size]
      collectibles.add(
        ArenaCollectible(
          x = sx,
          y = sy,
          kind = kindAmt.first,
          subId = when (kindAmt.first) {
            ArenaCollectibleKind.PERK_DRINK -> perk.id
            ArenaCollectibleKind.BLAST_CORE -> core.id
            ArenaCollectibleKind.CRYSTAL_NODE -> "sky_kyber_node"
            else -> outfit.id
          },
          amount = kindAmt.second,
          color = if (kindAmt.first == ArenaCollectibleKind.PERK_DRINK) Color(perk.colorHex) else kindAmt.first.color,
          life = 3600f,
          elevationZ = 0.95f,
        )
      )
    }
    collectibles.add(
      ArenaCollectible(
        x = 12.9f,
        y = 11.1f,
        kind = ArenaCollectibleKind.CHARACTER_SHARD,
        subId = allOutfits.first().id,
        amount = 2L,
        color = Color(allOutfits.first().primaryHex),
        life = 3600f,
        elevationZ = 0.95f,
      )
    )

    // Subterranean Underground Chamber Collectibles (z = -0.65f)
    val ugLootSpots = listOf(
      Triple(12.4f, 11.4f, ArenaCollectibleKind.GOLD_COIN to 240L),
      Triple(11.6f, 12.5f, ArenaCollectibleKind.DIAMOND_GEM to 55L),
      Triple(12.8f, 12.1f, ArenaCollectibleKind.TUU_CASH to 750L),
      Triple(12.0f, 3.6f, ArenaCollectibleKind.PERK_DRINK to 1L),
      Triple(3.6f, 11.8f, ArenaCollectibleKind.BLAST_SHARD to 10L),
      Triple(20.3f, 11.6f, ArenaCollectibleKind.BLAST_CORE to 1L),
      Triple(11.8f, 20.3f, ArenaCollectibleKind.CRYSTAL_NODE to 1L),
      Triple(12.0f, 7.6f, ArenaCollectibleKind.XP_GEM to 40L),
      Triple(7.6f, 12.0f, ArenaCollectibleKind.ENV_RESOURCE to 6L),
      Triple(16.4f, 12.0f, ArenaCollectibleKind.SYSTEM_SHARD to 5L),
    )
    ugLootSpots.forEachIndexed { idx, (ux, uy, kindAmt) ->
      val perk = MultiverseArsenalCatalog.perkDrinks[(idx + 2) % MultiverseArsenalCatalog.perkDrinks.size]
      val core = BlastCoreColor.entries[(idx + 1) % BlastCoreColor.entries.size]
      collectibles.add(
        ArenaCollectible(
          x = ux,
          y = uy,
          kind = kindAmt.first,
          subId = when (kindAmt.first) {
            ArenaCollectibleKind.PERK_DRINK -> perk.id
            ArenaCollectibleKind.BLAST_CORE -> core.id
            ArenaCollectibleKind.CRYSTAL_NODE -> "ug_hydra_crystal"
            ArenaCollectibleKind.ENV_RESOURCE -> "vibranium_alloy"
            ArenaCollectibleKind.SYSTEM_SHARD -> "base"
            else -> ""
          },
          amount = kindAmt.second,
          color = if (kindAmt.first == ArenaCollectibleKind.PERK_DRINK) Color(perk.colorHex) else kindAmt.first.color,
          life = 3600f,
          elevationZ = -0.65f,
        )
      )
    }
  }

  fun cycleActiveWeapon() {
    if (equippedWeaponIds.size <= 1) {
      postCallout("${loadout.weaponSpec.name} (Equip up to 3 in Armory)")
      return
    }
    activeWeaponIndex = (activeWeaponIndex + 1) % equippedWeaponIds.size
    val nextId = equippedWeaponIds[activeWeaponIndex]
    loadout = ArenaLoadoutStats.fromArmory(
      armory = armoryItems,
      fallbackAccent = accentColor,
      progression = progression,
      blueEssence = initialBlueEssence,
      weaponOverrideId = nextId,
      activeModeId = modeId,
    )
    hudActiveWeaponName = loadout.weaponSpec.name
    postCallout("SWAPPED WEAPON: ${loadout.weaponSpec.name.uppercase()}")
  }

  fun activateEquippedWonderSlot() {
    if (equippedWonderIds.isEmpty()) return
    activeWonderSlotIndex = (activeWonderSlotIndex + 1) % equippedWonderIds.size
    val wId = equippedWonderIds[activeWonderSlotIndex]
    val kind = WonderWeaponKind.entries.firstOrNull { it.id == wId } ?: WonderWeaponKind.RAY_NOVA_MK3
    collectWonderPickup(kind)
  }

  private fun rollDropRarity(minRank: Int = 1, maxRank: Int = 10): com.example.data.model.CharacterRarity {
    val all = com.example.data.model.CharacterRarity.entries.sortedBy { it.rank }
    val luckBoost = (loadout.crystalLuckPct / 25f).toInt().coerceIn(0, 3)
    val roll = Random.nextFloat()
    val targetRank = when {
      roll < 0.03f -> 10
      roll < 0.08f -> 9
      roll < 0.15f -> 8
      roll < 0.24f -> 7
      roll < 0.35f -> 6
      roll < 0.48f -> 5
      roll < 0.62f -> 4
      roll < 0.76f -> 3
      roll < 0.89f -> 2
      else -> 1
    } + luckBoost
    val clampedRank = targetRank.coerceIn(minRank, maxRank)
    return all.firstOrNull { it.rank == clampedRank } ?: com.example.data.model.CharacterRarity.COMMON
  }

  fun grantUniversalEverythingReward(
    rarity: com.example.data.model.CharacterRarity,
    sourceLabel: String,
    x: Float,
    y: Float,
    elevationZ: Float = currentLayerZ(),
  ) {
    val rMult = rarity.statMultiplier
    val rRank = rarity.rank.toLong()
    val gAmt = (45L * rRank * rMult).roundToInt().toLong().coerceAtLeast(30L)
    val dAmt = (12L * rRank * rMult).roundToInt().toLong().coerceAtLeast(8L)
    val tAmt = (140L * rRank * rMult).roundToInt().toLong().coerceAtLeast(100L)
    val shardAmt = (rRank * 2L).coerceAtLeast(2L)
    val charShards = ((rRank + 1L) / 2L).coerceAtLeast(1L)

    goldEarned += gAmt
    diamondsEarned += dAmt
    tuuCashEarned += tAmt
    blastShardsEarned += shardAmt
    combinedEssenceEarned += rRank * 8L
    redEssenceEarned += rRank * 5L
    yellowEssenceEarned += rRank * 5L
    greenEssenceEarned += rRank * 5L
    characterShardsCollected += charShards
    crystalsFoundCount++
    hudScore += rRank * 450L
    grantSurvivalXp(rRank * 24L)

    val foundOutfit = MultiverseArsenalCatalog.outfits[Random.nextInt(MultiverseArsenalCatalog.outfits.size)]
    recruitedOutfitIdsList.add(foundOutfit.id)

    val perk = MultiverseArsenalCatalog.perkDrinks[Random.nextInt(MultiverseArsenalCatalog.perkDrinks.size)]
    val core = BlastCoreColor.entries[Random.nextInt(BlastCoreColor.entries.size)]
    val resPair = com.example.data.model.MultiverseSystemsCatalog.environmentalResourceSpecs[
      Random.nextInt(com.example.data.model.MultiverseSystemsCatalog.environmentalResourceSpecs.size)
    ]
    val sysPair = com.example.data.model.MultiverseSystemsCatalog.systemShardDomains[
      Random.nextInt(com.example.data.model.MultiverseSystemsCatalog.systemShardDomains.size)
    ]

    val rColor = Color(rarity.colorHex)
    collectibles.add(ArenaCollectible(x - 0.05f, y, ArenaCollectibleKind.CHARACTER_SHARD, subId = foundOutfit.id, amount = charShards, color = rColor, elevationZ = elevationZ))
    collectibles.add(ArenaCollectible(x + 0.05f, y, ArenaCollectibleKind.PERK_DRINK, subId = perk.id, amount = 1L, color = Color(perk.colorHex), elevationZ = elevationZ))
    collectibles.add(ArenaCollectible(x, y + 0.05f, ArenaCollectibleKind.BLAST_CORE, subId = core.id, amount = ((rRank + 2L) / 3L).coerceAtLeast(1L), color = Color(core.colorHex), elevationZ = elevationZ))
    collectibles.add(ArenaCollectible(x, y - 0.05f, ArenaCollectibleKind.ENV_RESOURCE, subId = resPair.first, amount = rRank + 1L, color = rColor, elevationZ = elevationZ))
    collectibles.add(ArenaCollectible(x + 0.06f, y - 0.04f, ArenaCollectibleKind.SYSTEM_SHARD, subId = sysPair.first, amount = rRank, color = rColor, elevationZ = elevationZ))

    if (rarity.rank >= 6 && hudPackTier < PowerTier.MAX_TIER) {
      hudPackTier++
      maxPackTierReached = maxOf(maxPackTierReached, hudPackTier)
    }
    hudArmorPlates = (hudArmorPlates + 1).coerceAtMost(hudMaxArmorPlates)
    hudShield = (hudShield + (18 * rarity.rank)).coerceAtMost(effectiveMaxShield())

    spawnRandomWeaponPickup(x + 0.04f, y, fixedRarity = rarity, elevationZ = elevationZ)
    if (rarity.rank >= 3 || Random.nextFloat() < 0.55f) {
      spawnRandomWonderWeapon(x - 0.04f, y, fixedRarity = rarity, elevationZ = elevationZ)
    }
    pulseRingRadius = 0.06f
    postCallout("[${rarity.label.uppercase()}] $sourceLabel: +$gAmt G • +$dAmt DIA • +$$tAmt • ${foundOutfit.nameWithVersion}!")
  }

  fun openLootCrate(crate: ArenaLootCrate) {
    if (crate.opened) return
    crate.opened = true
    lootCratesOpenedCount++
    val rolledRarity = if (Random.nextFloat() < 0.35f) rollDropRarity(minRank = crate.rarity.rank) else crate.rarity
    grantUniversalEverythingReward(rolledRarity, "CRATE", crate.x, crate.y, elevationZ = crate.elevationZ)
  }

  fun discoverCat(cat: ArenaCatEasterEgg) {
    if (cat.found) return
    cat.found = true
    catsFoundCount++
    lootCratesOpenedCount++
    val rarity = rollDropRarity(minRank = 5)
    collectibles.add(ArenaCollectible(cat.x, cat.y, ArenaCollectibleKind.CAT_EASTER_EGG, subId = cat.id, amount = 1L, color = Color(cat.accentHex), elevationZ = 0f))
    grantUniversalEverythingReward(rarity, "CAT (${cat.name})", cat.x, cat.y, elevationZ = 0f)
  }

  fun discoverDog(dog: ArenaDogEasterEgg) {
    if (dog.found) return
    dog.found = true
    dogsFoundCount++
    hudDogsFoundCount = dogsFoundCount
    catsFoundCount++
    lootCratesOpenedCount++
    val rarity = rollDropRarity(minRank = 5)
    collectibles.add(ArenaCollectible(dog.x, dog.y, ArenaCollectibleKind.DOG_EASTER_EGG, subId = dog.id, amount = 1L, color = Color(dog.accentHex), elevationZ = 0f))
    grantUniversalEverythingReward(rarity, "K9 DOG (${dog.name})", dog.x, dog.y, elevationZ = 0f)
  }

  fun discoverDrawingEasterEgg(egg: ArenaDrawingEasterEgg) {
    if (egg.found) return
    egg.found = true
    drawingEggsFoundCount++
    hudDrawingEggsFoundCount = drawingEggsFoundCount
    lootCratesOpenedCount++
    val rarity = rollDropRarity(minRank = 6)
    collectibles.add(ArenaCollectible(egg.x, egg.y, ArenaCollectibleKind.DRAWING_EASTER_EGG, subId = egg.kind.name, amount = 1L, color = egg.accentColor, elevationZ = egg.elevationZ))
    grantUniversalEverythingReward(rarity, egg.kind.displayName.uppercase(), egg.x, egg.y, elevationZ = egg.elevationZ)
  }

  private fun activateMysteryBox(st: ArenaWorldStation) {
    if (st.cooldownTicks > 0f) {
      postCallout("MYSTERY BOX RECHARGING (${(st.cooldownTicks / 60f).toInt() + 1}s)")
      return
    }
    st.cooldownTicks = 210f
    val rarity = rollDropRarity(minRank = 3)
    grantUniversalEverythingReward(rarity, "MYSTERY BOX", st.x, st.y + 0.08f, elevationZ = st.elevationZ)
  }

  private fun completeBuildingBreach(b: ArenaBuilding) {
    if (b.explored) return
    b.explored = true
    b.breachProgress = 1f
    buildingsExploredCount++
    val rarity = rollDropRarity(minRank = 4)
    grantUniversalEverythingReward(rarity, "BREACHED ${b.name.uppercase()}", b.x + b.width * 0.5f, b.y + b.height * 0.5f, elevationZ = 0f)
  }

  private fun triggerPadTransfer(x: Float, y: Float, destX: Float, destY: Float, label: String, accent: Color) {
    teleportCooldownTicks = 90f
    playerX = destX.coerceIn(0.28f, ARENA_WORLD_SIZE - 0.28f)
    playerY = destY.coerceIn(0.28f, ARENA_WORLD_SIZE - 0.28f)
    playerVelX = 0f
    playerVelY = 0f
    camX = playerX - 0.5f
    camY = playerY - 0.5f
    dashInvulnTicks = maxOf(dashInvulnTicks, 36f)
    addArcIfAllowed(x, y, playerX, playerY, accent, 24f)
    pulseRingRadius = 0.07f
    val r = rollDropRarity(minRank = 3)
    val (dropX, dropY) = findSafeSpawnCoords(0.24f, 0.36f, margin = 0.28f, avoidBuildings = false)
    spawnRandomWeaponPickup(dropX, dropY, fixedRarity = r)
    postCallout("$label! TELEPORTED TO NEW SECTOR + [${r.label.uppercase()}] CACHE")
  }

  fun interactNearestWorldObject(): Boolean {
    if (hudRunEnded) return false
    // 0. Rooftop Ladder / Underground Hatch Toggle + Sky & Underground Native Layer Objects First
    if (isOnSkyPlatform) {
      for (li in 0 until lootCrates.size) {
        val crate = lootCrates.getOrNull(li) ?: continue
        if (!crate.opened && isOnCurrentLayer(crate.elevationZ) &&
          (crate.x - playerX) * (crate.x - playerX) + (crate.y - playerY) * (crate.y - playerY) <= 0.34f * 0.34f
        ) {
          openLootCrate(crate)
          return true
        }
      }
      for (ei in 0 until drawingEasterEggs.size) {
        val egg = drawingEasterEggs.getOrNull(ei) ?: continue
        if (!egg.found && isOnCurrentLayer(egg.elevationZ) &&
          (egg.x - playerX) * (egg.x - playerX) + (egg.y - playerY) * (egg.y - playerY) <= 0.34f * 0.34f
        ) {
          discoverDrawingEasterEgg(egg)
          return true
        }
      }
      for (si in 0 until worldStations.size) {
        val st = worldStations.getOrNull(si) ?: continue
        if (isOnCurrentLayer(st.elevationZ) &&
          (st.x - playerX) * (st.x - playerX) + (st.y - playerY) * (st.y - playerY) <= 0.38f * 0.38f
        ) {
          activateWorldStation(st)
          return true
        }
      }
      for (pi in 0 until structureProps.size) {
        val prop = structureProps.getOrNull(pi) ?: continue
        if (isOnCurrentLayer(prop.elevationZ) &&
          (prop.x - playerX) * (prop.x - playerX) + (prop.y - playerY) * (prop.y - playerY) <= 0.40f * 0.40f
        ) {
          activateStructureProp(prop)
          return true
        }
      }
      val nearSl = skyLadders.firstOrNull { sl ->
        (playerX - sl.x) * (playerX - sl.x) + (playerY - sl.y) * (playerY - sl.y) <= 0.85f * 0.85f
      }
      if (nearSl != null) {
        isClimbing = true
        climbAnimTicks = 65f
        isOnSkyPlatform = false
        skyPlatformId = null
        jumpOffsetZ = 0f
        playerVelZ = 0f
        isGrounded = true
        postCallout("DESCENDED SKY LADDER TO STREET LEVEL")
        return true
      }
      // Central Sky Radar Uplink Console at (12, 12)
      if ((playerX - 12.0f) * (playerX - 12.0f) + (playerY - 12.0f) * (playerY - 12.0f) <= 0.75f * 0.75f) {
        hudScore += 250L
        pulseRingRadius = 0.05f
        lootCrates.add(ArenaLootCrate("crate_sky_${elapsedTicks}", playerX + 0.22f, playerY + 0.22f, com.example.data.model.CharacterRarity.MYTHIC, elevationZ = 0.95f))
        postCallout("SKY RADAR CONSOLE CALIBRATED: +250 SCORE & ORBITAL SUPPLY CACHE DELIVERED!")
        return true
      }
      // Glide down from edge smoothly
      isOnSkyPlatform = false
      skyPlatformId = null
      jumpOffsetZ = (0.95f - terrainElevationAt(playerX, playerY)).coerceAtLeast(0.25f)
      playerVelZ = 0f
      isGrounded = false
      isGliding = true
      hudGliding = true
      hudJumping = true
      postCallout("GLIDED DOWN FROM SKY REALM TO STREET LEVEL")
      return true
    } else if (isOnRooftop) {
      isClimbing = true
      climbAnimTicks = 45f
      isOnRooftop = false
      rooftopBuildingId = null
      jumpOffsetZ = 0f
      playerVelZ = 0f
      isGrounded = true
      postCallout("CLIMBED DOWN LADDER TO STREET LEVEL")
      return true
    } else if (isUnderground) {
      var nearestUg: ArenaUndergroundPortal? = null
      var bestUgDistSq = Float.MAX_VALUE
      for (ui in 0 until undergroundPortals.size) {
        val ug = undergroundPortals.getOrNull(ui) ?: continue
        val udx = playerX - ug.x
        val udy = playerY - ug.y
        val dSq = udx * udx + udy * udy
        val exitR = (ug.triggerRadius + 0.50f)
        if (dSq <= exitR * exitR && dSq < bestUgDistSq) {
          bestUgDistSq = dSq
          nearestUg = ug
        }
      }
      // Prioritize exit portal when right at the stairwell/hatch (matches HUD "EXIT SURFACE ↑" prompt)
      if (nearestUg != null && bestUgDistSq <= 0.25f * 0.25f) {
        isClimbing = true
        climbAnimTicks = 55f
        isUnderground = false
        isFlying = false
        isGliding = false
        flyVerticalInput = 0f
        jumpOffsetZ = 0f
        playerVelZ = 0f
        isGrounded = true
        postCallout("EXITED UNDERGROUND VIA ${nearestUg.name.uppercase()}")
        return true
      }
      for (li in 0 until lootCrates.size) {
        val crate = lootCrates.getOrNull(li) ?: continue
        if (!crate.opened && isOnCurrentLayer(crate.elevationZ) &&
          (crate.x - playerX) * (crate.x - playerX) + (crate.y - playerY) * (crate.y - playerY) <= 0.34f * 0.34f
        ) {
          openLootCrate(crate)
          return true
        }
      }
      for (ei in 0 until drawingEasterEggs.size) {
        val egg = drawingEasterEggs.getOrNull(ei) ?: continue
        if (!egg.found && isOnCurrentLayer(egg.elevationZ) &&
          (egg.x - playerX) * (egg.x - playerX) + (egg.y - playerY) * (egg.y - playerY) <= 0.34f * 0.34f
        ) {
          discoverDrawingEasterEgg(egg)
          return true
        }
      }
      for (si in 0 until worldStations.size) {
        val st = worldStations.getOrNull(si) ?: continue
        if (isOnCurrentLayer(st.elevationZ) &&
          (st.x - playerX) * (st.x - playerX) + (st.y - playerY) * (st.y - playerY) <= 0.38f * 0.38f
        ) {
          activateWorldStation(st)
          return true
        }
      }
      for (pi in 0 until structureProps.size) {
        val prop = structureProps.getOrNull(pi) ?: continue
        if (isOnCurrentLayer(prop.elevationZ) &&
          (prop.x - playerX) * (prop.x - playerX) + (prop.y - playerY) * (prop.y - playerY) <= 0.40f * 0.40f
        ) {
          activateStructureProp(prop)
          return true
        }
      }
      if (nearestUg != null) {
        isClimbing = true
        climbAnimTicks = 55f
        isUnderground = false
        isFlying = false
        isGliding = false
        flyVerticalInput = 0f
        jumpOffsetZ = 0f
        playerVelZ = 0f
        isGrounded = true
        postCallout("EXITED UNDERGROUND VIA ${nearestUg.name.uppercase()}")
        return true
      }
      // Underground Holo-Mainframe at (12, 12)
      if ((playerX - 12.0f) * (playerX - 12.0f) + (playerY - 12.0f) * (playerY - 12.0f) <= 0.80f * 0.80f) {
        hudShield = (hudShield + 30).coerceAtMost(loadout.maxShield)
        powerCd = 0f
        hudScore += 180L
        pulseRingRadius = 0.05f
        postCallout("SUBTERRANEAN MAINFRAME ACCESSED: +30 SHIELD & RADAR SCAN ACTIVE!")
        return true
      }
      // Geothermal power conduits
      if (kotlin.math.abs(playerX - 12.0f) <= 1.6f && (kotlin.math.abs(playerY - 6.0f) <= 0.9f || kotlin.math.abs(playerY - 18.0f) <= 0.9f)) {
        hudShield = (hudShield + 20).coerceAtMost(loadout.maxShield)
        hudMpOitcAmmo = maxOf(hudMpOitcAmmo, 1)
        postCallout("GEOTHERMAL POWER CONDUIT TAPPED: RESUPPLIED SHIELD & ENERGY!")
        return true
      }
      postCallout("FOLLOW TUNNEL TO A GREEN EXIT STAIRWELL OR HATCH TO SURFACE")
      return false
    } else {
      // 0a. Sky Ladders reaching high into the sky (widened trigger reach & deck snap-on)
      val nearSkyLadder = skyLadders.firstOrNull { sl ->
        (playerX - sl.x) * (playerX - sl.x) + (playerY - sl.y) * (playerY - sl.y) <= 0.85f * 0.85f
      }
      if (nearSkyLadder != null) {
        isClimbing = true
        climbAnimTicks = 70f
        isOnSkyPlatform = true
        isOnRooftop = false
        rooftopBuildingId = null
        hudInsideBuildingId = null
        jumpOffsetZ = 0f
        playerVelZ = 0f
        isGrounded = true
        isFlying = false
        isGliding = false
        val plat = snapOntoNearestSkyPlatform(nearSkyLadder.x, nearSkyLadder.y)
        skyPlatformId = plat?.id
        ensureLayerGarrisonSpawned(0.95f)
        postCallout("CLIMBED SKY LADDER TO HIGH-ALTITUDE SKY PLATFORM NETWORK!")
        return true
      }
      // 0b. All 3 Grav-launch pads (Central, West, East)
      val padCenterDistSq = (playerX - 12.0f) * (playerX - 12.0f) + (playerY - 10.1f) * (playerY - 10.1f)
      val padWestDistSq = (playerX - 4.5f) * (playerX - 4.5f) + (playerY - 12.0f) * (playerY - 12.0f)
      val padEastDistSq = (playerX - 19.5f) * (playerX - 19.5f) + (playerY - 12.0f) * (playerY - 12.0f)
      val hitPadRadiusSq = 0.65f * 0.65f
      if (padCenterDistSq <= hitPadRadiusSq || padWestDistSq <= hitPadRadiusSq || padEastDistSq <= hitPadRadiusSq) {
        isOnSkyPlatform = true
        isOnRooftop = false
        rooftopBuildingId = null
        hudInsideBuildingId = null
        jumpOffsetZ = 0f
        playerVelZ = 0f
        isGrounded = true
        isFlying = false
        isGliding = false
        when {
          padWestDistSq <= hitPadRadiusSq -> {
            playerX = 6.0f
            playerY = 12.0f
          }
          padEastDistSq <= hitPadRadiusSq -> {
            playerX = 18.0f
            playerY = 12.0f
          }
          else -> {
            playerX = 12.0f
            playerY = 11.2f
          }
        }
        camX = playerX - 0.5f
        camY = playerY - 0.5f
        skyPlatformId = snapOntoNearestSkyPlatform(playerX, playerY)?.id
        ensureLayerGarrisonSpawned(0.95f)
        pulseRingRadius = 0.08f
        postCallout("GRAV-LAUNCHED TO SKY PLATFORM NETWORK!")
        return true
      }
      // If currently standing inside an explored building interior, prioritize interior terminal / south exit before nearby exterior props
      val insideExploredFirst = buildings.firstOrNull { b ->
        b.explored && playerX in b.x..(b.x + b.width) && playerY in b.y..(b.y + b.height)
      }
      if (insideExploredFirst != null) {
        if (insideExploredFirst.interiorRestockCdTicks <= 0f) {
          insideExploredFirst.interiorRestockCdTicks = 900f
          hudShield = (hudShield + 20).coerceAtMost(loadout.maxShield)
          powerCd = 0f
          consumableCd = 0f
          lethalCd = 0f
          tacticalCd = 0f
          hudMpOitcAmmo = maxOf(hudMpOitcAmmo, 1)
          hudScore += 120L
          pulseRingRadius = 0.04f
          postCallout("${insideExploredFirst.name.uppercase()} INTERIOR TERMINAL: +20 SHIELD & ABILITIES RESUPPLIED!")
          return true
        } else if (playerY >= insideExploredFirst.y + insideExploredFirst.height * 0.65f) {
          playerY = insideExploredFirst.y + insideExploredFirst.height + 0.14f
          hudInsideBuildingId = null
          postCallout("EXITED ${insideExploredFirst.name.uppercase()} TO STREET")
          return true
        }
      }
      // 0c. Compare Exterior Rooftop Ladders, Subterranean Portals, and Ziplines by closest anchor distance
      var nearestLadderBld: ArenaBuilding? = null
      var bestLadderDistSq = Float.MAX_VALUE
      for (bi in 0 until buildings.size) {
        val b = buildings.getOrNull(bi) ?: continue
        val insideThis = playerX in b.x..(b.x + b.width) && playerY in b.y..(b.y + b.height)
        if (insideThis) continue
        val ladderWx = b.x + b.width * 0.84f
        val frontLadderWy = b.y + b.height + 0.04f
        val backLadderWy = b.y - 0.04f
        val ldx = playerX - ladderWx
        val dSq = minOf(
          ldx * ldx + (playerY - frontLadderWy) * (playerY - frontLadderWy),
          ldx * ldx + (playerY - backLadderWy) * (playerY - backLadderWy),
        )
        if (dSq <= 0.62f * 0.62f && dSq < bestLadderDistSq) {
          bestLadderDistSq = dSq
          nearestLadderBld = b
        }
      }
      var nearestUgPortal: ArenaUndergroundPortal? = null
      var bestUgDistSq = Float.MAX_VALUE
      for (ui in 0 until undergroundPortals.size) {
        val ug = undergroundPortals.getOrNull(ui) ?: continue
        val udx = playerX - ug.x
        val udy = playerY - ug.y
        val dSq = udx * udx + udy * udy
        val enterR = ug.triggerRadius + 0.25f
        if (dSq <= enterR * enterR && dSq < bestUgDistSq) {
          bestUgDistSq = dSq
          nearestUgPortal = ug
        }
      }
      var nearestZipLine: ArenaZipLine? = null
      var nearestZipReverse = false
      var bestZipDistSq = Float.MAX_VALUE
      for (zi in 0 until zipLines.size) {
        val z = zipLines.getOrNull(zi) ?: continue
        val d1 = (z.x1 - playerX) * (z.x1 - playerX) + (z.y1 - playerY) * (z.y1 - playerY)
        val d2 = (z.x2 - playerX) * (z.x2 - playerX) + (z.y2 - playerY) * (z.y2 - playerY)
        val dSq = minOf(d1, d2)
        if (dSq <= 0.28f * 0.28f && dSq < bestZipDistSq) {
          bestZipDistSq = dSq
          nearestZipLine = z
          nearestZipReverse = d2 < d1
        }
      }
      // Prioritize closer subterranean bunker or zipline over a nearby building ladder
      if (nearestUgPortal != null && (nearestLadderBld == null || bestUgDistSq <= bestLadderDistSq)) {
        val ug = nearestUgPortal
        isClimbing = true
        climbAnimTicks = 55f
        isUnderground = true
        isFlying = false
        isGliding = false
        flyVerticalInput = 0f
        jumpOffsetZ = 0f
        playerVelZ = 0f
        isGrounded = true
        hudInsideBuildingId = null
        ensureLayerGarrisonSpawned(-0.65f)
        postCallout("ENTERED UNDERGROUND VIA ${ug.name.uppercase()}")
        return true
      }
      if (nearestZipLine != null && (nearestLadderBld == null || bestZipDistSq < bestLadderDistSq)) {
        activeZipLine = nearestZipLine
        activeZipReverse = nearestZipReverse
        zipProgress = 0f
        hudOnZipline = true
        dashInvulnTicks = maxOf(dashInvulnTicks, 45f)
        postCallout("RIDING ${nearestZipLine.label.uppercase()}!")
        return true
      }
      // 0d. Check central doorway entry when NOT closer to the rooftop ladder
      for (bi in 0 until buildings.size) {
        val b = buildings.getOrNull(bi) ?: continue
        val insideNow = playerX in b.x..(b.x + b.width) && playerY in b.y..(b.y + b.height)
        val atDoorway = !insideNow &&
          playerX in (b.x - 0.12f)..(b.x + b.width * 0.66f) &&
          playerY in (b.y + b.height - 0.02f)..(b.y + b.height + 0.24f)
        if (atDoorway && (b.explored || b.breachProgress >= 1f)) {
          val doorDistSq = (playerX - (b.x + b.width * 0.5f)) * (playerX - (b.x + b.width * 0.5f)) +
            (playerY - (b.y + b.height)) * (playerY - (b.y + b.height))
          if (nearestLadderBld == null || doorDistSq <= bestLadderDistSq) {
            playerX = b.x + b.width * 0.5f
            playerY = b.y + b.height * 0.58f
            camX = playerX - 0.5f
            camY = playerY - 0.5f
            hudInsideBuildingId = b.id
            postCallout("ENTERED INTERIOR: ${b.name.uppercase()}!")
            return true
          }
        }
      }
      if (nearestLadderBld != null) {
        val b = nearestLadderBld
        isClimbing = true
        climbAnimTicks = 55f
        isOnRooftop = true
        rooftopBuildingId = b.id
        isFlying = false
        isGliding = false
        flyVerticalInput = 0f
        jumpOffsetZ = 0f
        playerVelZ = 0f
        isGrounded = true
        playerX = playerX.coerceIn(b.x + 0.16f, b.x + b.width - 0.14f)
        playerY = playerY.coerceIn(b.y + 0.14f, b.y + b.height - 0.14f)
        camX = playerX - 0.5f
        camY = playerY - 0.5f
        postCallout("CLIMBED LADDER TO ROOFTOP: ${b.name.uppercase()} (VANTAGE POINT)")
        return true
      }
    }
    if (isUnderground || isOnSkyPlatform) return false
    // 1. Enterable Building Interiors: doorway entry, active breach boost, interior terminal resupply, or exit doorway
    for (bi in 0 until buildings.size) {
      val b = buildings.getOrNull(bi) ?: continue
      val insideNow = playerX in b.x..(b.x + b.width) && playerY in b.y..(b.y + b.height)
      val atDoorway = !insideNow &&
        playerX in (b.x - 0.14f)..(b.x + b.width * 0.72f) &&
        playerY in (b.y + b.height - 0.02f)..(b.y + b.height + 0.26f)
      if (atDoorway) {
        playerX = b.x + b.width * 0.5f
        playerY = b.y + b.height * 0.58f
        camX = playerX - 0.5f
        camY = playerY - 0.5f
        hudInsideBuildingId = b.id
        postCallout("ENTERED INTERIOR: ${b.name.uppercase()}!")
        return true
      }
      if (insideNow || (playerX in (b.x - 0.14f)..(b.x + b.width + 0.14f) && playerY in (b.y - 0.14f)..(b.y + b.height + 0.14f))) {
        if (!b.explored) {
          b.breachProgress = (b.breachProgress + 0.45f).coerceAtMost(1f)
          pulseRingRadius = 0.04f
          if (b.breachProgress >= 1f) {
            completeBuildingBreach(b)
          } else {
            val pct = (b.breachProgress * 100f).toInt()
            postCallout("BREACHING ${b.name.uppercase()}: $pct% (KEEP CLEARING / TAP USE)")
          }
          return true
        } else if (insideNow && b.interiorRestockCdTicks <= 0f) {
          b.interiorRestockCdTicks = 900f // 15s cooldown per interior cache terminal
          hudShield = (hudShield + 20).coerceAtMost(loadout.maxShield)
          powerCd = 0f
          consumableCd = 0f
          lethalCd = 0f
          tacticalCd = 0f
          hudMpOitcAmmo = maxOf(hudMpOitcAmmo, 1)
          hudScore += 120L
          pulseRingRadius = 0.04f
          postCallout("${b.name.uppercase()} INTERIOR TERMINAL: +20 SHIELD & ABILITIES RESUPPLIED!")
          return true
        } else if (insideNow) {
          if (playerY >= b.y + b.height * 0.65f) {
            playerY = b.y + b.height + 0.14f
            hudInsideBuildingId = null
            postCallout("EXITED ${b.name.uppercase()} TO STREET")
          } else {
            val cdSec = (b.interiorRestockCdTicks / 60f).toInt() + 1
            postCallout("INTERIOR TERMINAL RECHARGING (${cdSec}s) • WALK SOUTH TO EXIT")
          }
          return true
        }
      }
    }
    // 2. Bidirectional Zip Lines (ride from either anchor end)
    for (zi in 0 until zipLines.size) {
      val z = zipLines.getOrNull(zi) ?: continue
      val d1 = (z.x1 - playerX) * (z.x1 - playerX) + (z.y1 - playerY) * (z.y1 - playerY)
      val d2 = (z.x2 - playerX) * (z.x2 - playerX) + (z.y2 - playerY) * (z.y2 - playerY)
      if (d1 <= 0.28f * 0.28f || d2 <= 0.28f * 0.28f) {
        activeZipLine = z
        activeZipReverse = d2 < d1
        zipProgress = 0f
        hudOnZipline = true
        dashInvulnTicks = maxOf(dashInvulnTicks, 45f)
        postCallout("RIDING ${z.label.uppercase()}!")
        return true
      }
    }
    // 3. Portals & Teleporters
    for (pi in 0 until portals.size) {
      val por = portals.getOrNull(pi) ?: continue
      if ((por.x - playerX) * (por.x - playerX) + (por.y - playerY) * (por.y - playerY) <= 0.28f * 0.28f) {
        if (teleportCooldownTicks <= 0f) {
          triggerPadTransfer(por.x, por.y, por.destX, por.destY, "RIFT PORTAL: ${por.label.uppercase()}", por.accentColor)
        } else {
          postCallout("PORTAL RECHARGING (${(teleportCooldownTicks / 60f).toInt() + 1}s)")
        }
        return true
      }
    }
    for (ti in 0 until teleporters.size) {
      val tp = teleporters.getOrNull(ti) ?: continue
      if ((tp.x - playerX) * (tp.x - playerX) + (tp.y - playerY) * (tp.y - playerY) <= 0.28f * 0.28f) {
        if (teleportCooldownTicks <= 0f) {
          triggerPadTransfer(tp.x, tp.y, tp.destX, tp.destY, "TELEPORTER: ${tp.label.uppercase()}", tp.accentColor)
        } else {
          postCallout("TELEPORTER RECHARGING (${(teleportCooldownTicks / 60f).toInt() + 1}s)")
        }
        return true
      }
    }
    // 4. Cats, Dogs, Drawing Easter Eggs (current layer)
    for (ci in 0 until catEasterEggs.size) {
      val cat = catEasterEggs.getOrNull(ci) ?: continue
      if (!cat.found && isOnCurrentLayer(0f) && (cat.x - playerX) * (cat.x - playerX) + (cat.y - playerY) * (cat.y - playerY) <= 0.26f * 0.26f) {
        discoverCat(cat)
        return true
      }
    }
    for (di in 0 until dogEasterEggs.size) {
      val dog = dogEasterEggs.getOrNull(di) ?: continue
      if (!dog.found && isOnCurrentLayer(0f) && (dog.x - playerX) * (dog.x - playerX) + (dog.y - playerY) * (dog.y - playerY) <= 0.26f * 0.26f) {
        discoverDog(dog)
        return true
      }
    }
    for (ei in 0 until drawingEasterEggs.size) {
      val egg = drawingEasterEggs.getOrNull(ei) ?: continue
      if (!egg.found && isOnCurrentLayer(egg.elevationZ) && (egg.x - playerX) * (egg.x - playerX) + (egg.y - playerY) * (egg.y - playerY) <= 0.26f * 0.26f) {
        discoverDrawingEasterEgg(egg)
        return true
      }
    }
    // 5. Crates & World Stations (current layer)
    for (li in 0 until lootCrates.size) {
      val crate = lootCrates.getOrNull(li) ?: continue
      if (!crate.opened && isOnCurrentLayer(crate.elevationZ) && (crate.x - playerX) * (crate.x - playerX) + (crate.y - playerY) * (crate.y - playerY) <= 0.26f * 0.26f) {
        openLootCrate(crate)
        return true
      }
    }
    for (si in 0 until worldStations.size) {
      val st = worldStations.getOrNull(si) ?: continue
      if (isOnCurrentLayer(st.elevationZ) && (st.x - playerX) * (st.x - playerX) + (st.y - playerY) * (st.y - playerY) <= 0.26f * 0.26f) {
        activateWorldStation(st)
        return true
      }
    }
    for (ri in 0 until restCamps.size) {
      val camp = restCamps.getOrNull(ri) ?: continue
      if ((camp.x - playerX) * (camp.x - playerX) + (camp.y - playerY) * (camp.y - playerY) <= (camp.radius + 0.08f) * (camp.radius + 0.08f)) {
        hudShield = (hudShield + 60).coerceAtMost(loadout.maxShield)
        stasisTicks = maxOf(stasisTicks, 150f)
        postCallout("RESTING AT ${camp.name.uppercase()}: +60 SHIELD & HORDE CALMED")
        return true
      }
    }
    if (ridingTransitUnit != null) {
      return toggleOrCallVehicle()
    }
    for (ti in 0 until transitUnits.size) {
      val unit = transitUnits.getOrNull(ti) ?: continue
      val tdx = unit.currentX() - playerX
      val tdy = unit.currentY() - playerY
      if (tdx * tdx + tdy * tdy <= 0.32f * 0.32f) {
        ridingTransitUnit = unit
        activeZipLine = null
        hudOnZipline = false
        hudInVehicle = false
        playerX = unit.currentX()
        playerY = unit.currentY()
        postCallout("BOARDED ${unit.name.uppercase()}!")
        return true
      }
    }
    for (pi in 0 until worldParkedVehicles.size) {
      val pv = worldParkedVehicles.getOrNull(pi) ?: continue
      val pdx = pv.x - playerX
      val pdy = pv.y - playerY
      if (pdx * pdx + pdy * pdy <= 0.32f * 0.32f) {
        return swapIntoParkedVehicle(pv)
      }
    }
    if (!hudInVehicle && activeVehicleSpec != null) {
      val vdx = vehicleX - playerX
      val vdy = vehicleY - playerY
      if (vdx * vdx + vdy * vdy <= 0.30f * 0.30f) {
        return toggleOrCallVehicle()
      }
    }
    // 6. Nearby Electric / Fire Traps
    for (ti in 0 until traps.size) {
      val trap = traps.getOrNull(ti) ?: continue
      val tdx = trap.x - playerX
      val tdy = trap.y - playerY
      if (tdx * tdx + tdy * tdy <= 0.30f * 0.30f) {
        activateSingleTrap(trap)
        return true
      }
    }
    // 7. Interactive Environment Structure Props (current layer)
    for (pi in 0 until structureProps.size) {
      val prop = structureProps.getOrNull(pi) ?: continue
      if (isOnCurrentLayer(prop.elevationZ) &&
        (prop.x - playerX) * (prop.x - playerX) + (prop.y - playerY) * (prop.y - playerY) <= 0.32f * 0.32f
      ) {
        activateStructureProp(prop)
        return true
      }
    }
    triggerWorldInteract()
    return true
  }

  private fun activateWorldStation(st: ArenaWorldStation) {
    when (st.kind) {
      ArenaStationKind.PACK_A_PUNCH -> upgradePackAPunch()
      ArenaStationKind.MYSTERY_BOX -> activateMysteryBox(st)
      ArenaStationKind.PERK_MACHINE -> {
        if (st.cooldownTicks <= 0f) {
          st.cooldownTicks = 300f
          val nextDrink = MultiverseArsenalCatalog.perkDrinks.firstOrNull { !activeMatchPerkIds.contains(it.id) }
            ?: MultiverseArsenalCatalog.perkDrinks[(perkDrinksCollected) % MultiverseArsenalCatalog.perkDrinks.size]
          if (!activeMatchPerkIds.contains(nextDrink.id)) {
            activeMatchPerkIds.add(nextDrink.id)
          }
          perkDrinksCollected++
          inGameBonusMaxShield += 15
          hudShield = (hudShield + 50).coerceAtMost(effectiveMaxShield())
          overdriveTicks = maxOf(overdriveTicks, 240f)
          postCallout("DRANK ${nextDrink.name.uppercase()}! (+15 MAX SHIELD & OVERDRIVE)")
        } else {
          postCallout("PERK MACHINE RECHARGING (${(st.cooldownTicks / 60f).toInt() + 1}s)")
        }
      }
      ArenaStationKind.AMMO_CRATE -> {
        if (st.cooldownTicks <= 0f) {
          st.cooldownTicks = 240f
          powerCd = 0f
          consumableCd = 0f
          lethalCd = 0f
          tacticalCd = 0f
          hudMpOitcAmmo = maxOf(hudMpOitcAmmo, 1)
          hudShield = (hudShield + 25).coerceAtMost(loadout.maxShield)
          postCallout("AMMO CRATE OPENED! ALL ABILITIES & AMMO RESUPPLIED!")
        } else {
          postCallout("AMMO CRATE RESTOCKING (${(st.cooldownTicks / 60f).toInt() + 1}s)")
        }
      }
      ArenaStationKind.TERMINAL_COMPUTER -> {
        hudOpenComputerTerminal = true
        postCallout("TACTICAL COMPUTER TERMINAL ACCESSED")
      }
    }
  }

  private fun activateSingleTrap(t: ArenaTrap) {
    if (t.cooldownTicks > 0f) {
      postCallout("${t.kind.label.uppercase()} TRAP RECHARGING (${(t.cooldownTicks / 60f).toInt() + 1}s)")
      return
    }
    val bonus = loadout.trapDamageBonus
    val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L
    t.activeTicks = 240f
    t.cooldownTicks = 240f
    val rSq = (t.radius * 1.8f) * (t.radius * 1.8f)
    var hits = 0
    val iter = hostiles.iterator()
    while (iter.hasNext()) {
      val h = iter.next()
      val dx = h.x - t.x
      val dy = h.y - t.y
      if (dx * dx + dy * dy <= rSq) {
        val dmgType = if (t.kind == ArenaTrapKind.ELECTRIC) ArenaDamageType.ENERGY else ArenaDamageType.THERMAL
        applyDamageToHostile(h, 8 + bonus, dmgType)
        addArcIfAllowed(t.x, t.y, h.x, h.y, t.kind.color, 20f)
        hits++
        if (h.hp <= 0) {
          iter.remove()
          trapKillsCount++
          onHostileDefeated(h, scoreMult)
        }
      }
    }
    addSparkIfAllowed(t.x, t.y, t.kind.color, 20f)
    pulseRingRadius = 0.05f
    postCallout("ARMED ${t.kind.label.uppercase()} TRAP! ($hits hits)")
  }

  private fun propPromptActionLabel(kind: StructurePropKind): String = when (kind) {
    StructurePropKind.ZOMBIE_WINDOW_BARRICADE -> "REPAIR WINDOW"
    StructurePropKind.SANDBAG_BARRICADE, StructurePropKind.BARRICADE -> "FORTIFY COVER"
    StructurePropKind.RADAR_DISH, StructurePropKind.COMM_TOWER -> "SCAN RADAR"
    StructurePropKind.HOLOGRAM_CUBE -> "SYNC HOLOGRAM"
    StructurePropKind.PLAZA_FOUNTAIN, StructurePropKind.WATER_HYDRA_BASIN -> "DRINK BASIN"
    StructurePropKind.FUEL_SILO -> "IGNITE SILO"
    StructurePropKind.WATCHTOWER -> "RECON TOWER"
    StructurePropKind.BUNKER -> "BUNKER CACHE"
    StructurePropKind.HELIPAD -> "SUPPLY FLARE"
    StructurePropKind.CUBE_STACK, StructurePropKind.LEGO_BRICK_STACK -> "SCAVENGE STACK"
    else -> "ACTIVATE PROP"
  }

  private fun activateStructureProp(prop: ArenaStructureProp) {
    if (prop.interactCdTicks > 0f) {
      postCallout("${prop.label.uppercase()} COOLDOWN (${(prop.interactCdTicks / 60f).toInt() + 1}s)")
      return
    }
    prop.interactCdTicks = 600f
    val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L
    pulseRingRadius = 0.05f
    addSparkIfAllowed(prop.x, prop.y, prop.accentColor, 18f)
    when (prop.kind) {
      StructurePropKind.ZOMBIE_WINDOW_BARRICADE,
      StructurePropKind.SANDBAG_BARRICADE,
      StructurePropKind.BARRICADE -> {
        hudShield = (hudShield + 20).coerceAtMost(effectiveMaxShield())
        hudScore += 120L * scoreMult
        blastShardsEarned += 4L
        postCallout("FORTIFIED ${prop.label.uppercase()}! +20 SHIELD & +${120L * scoreMult} ESSENCE")
      }
      StructurePropKind.RADAR_DISH,
      StructurePropKind.COMM_TOWER,
      StructurePropKind.WATCHTOWER,
      StructurePropKind.HOLOGRAM_CUBE -> {
        stasisTicks = maxOf(stasisTicks, 140f)
        overdriveTicks = maxOf(overdriveTicks, 180f)
        hudScore += 150L * scoreMult
        postCallout("${prop.label.uppercase()} SYNCED! STASIS RECON & OVERDRIVE ACTIVE")
      }
      StructurePropKind.PLAZA_FOUNTAIN,
      StructurePropKind.WATER_HYDRA_BASIN -> {
        playerBurnTicks = 0f
        hudShield = (hudShield + 35).coerceAtMost(effectiveMaxShield())
        manaCurrent = (manaCurrent + 25f).coerceAtMost(manaMax)
        hudMana = manaCurrent
        postCallout("${prop.label.uppercase()}: +35 SHIELD & +25 MP RESTORED")
      }
      StructurePropKind.FUEL_SILO -> {
        var hits = 0
        val iter = hostiles.iterator()
        while (iter.hasNext()) {
          val h = iter.next()
          val dx = h.x - prop.x
          val dy = h.y - prop.y
          if (dx * dx + dy * dy <= 0.95f * 0.95f) {
            applyDamageToHostile(h, 14 + loadout.trapDamageBonus, ArenaDamageType.THERMAL)
            addSparkIfAllowed(h.x, h.y, Color(0xFFFF6D00), 18f)
            hits++
            if (h.hp <= 0) {
              iter.remove()
              onHostileDefeated(h, scoreMult)
            }
          }
        }
        postCallout("DETONATED ${prop.label.uppercase()}! ($hits thermal hits)")
      }
      else -> {
        hudShield = (hudShield + 15).coerceAtMost(effectiveMaxShield())
        hudScore += 110L * scoreMult
        if (hudArmorPlates < hudMaxArmorPlates) hudArmorPlates++
        postCallout("${prop.label.uppercase()}: +15 SHIELD & +${110L * scoreMult} ESSENCE")
      }
    }
  }

  fun triggerAllTraps() {
    if (hudRunEnded) return
    val bonus = loadout.trapDamageBonus
    val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L
    var totalHits = 0
    for (ti in 0 until traps.size) {
      val t = traps.getOrNull(ti) ?: continue
      if (t.cooldownTicks <= 0f) {
        t.activeTicks = 240f
        t.cooldownTicks = 300f
        val rSq = (t.radius * 1.4f) * (t.radius * 1.4f)
        val iter = hostiles.iterator()
        while (iter.hasNext()) {
          val h = iter.next()
          val dx = h.x - t.x
          val dy = h.y - t.y
          if (dx * dx + dy * dy <= rSq) {
            val trapDmgType = if (t.kind == ArenaTrapKind.ELECTRIC) ArenaDamageType.ENERGY else ArenaDamageType.THERMAL
            applyDamageToHostile(h, 6 + bonus, trapDmgType)
            addArcIfAllowed(t.x, t.y, h.x, h.y, t.kind.color, 20f)
            totalHits++
            if (h.hp <= 0) {
              iter.remove()
              trapKillsCount++
              onHostileDefeated(h, scoreMult)
            }
          }
        }
      }
    }
    pulseRingRadius = 0.05f
    postCallout("ALL ELECTRIC & FIRE TRAPS ARMED! ($totalHits hits)")
  }

  private fun spawnLobbyBots() {
    arenaBots.clear()
    val roster = ProgressionCatalog.generateLobbyRoster(
      config = progression.lobbyConfig,
      playerCallsign = "Vanguard",
      playerLevel = progression.playerLevel,
      playerPrestige = progression.playerPrestige,
    )
    // Load EVERY player/bot from the lobby roster (no .take(16) truncation!)
    val bots = roster.filter { it.id != "local_player" }
    hudBotCount = bots.size
    val secCount = mapSections.size
    var rivalDistIdx = 0
    bots.forEachIndexed { idx, member ->
      val angle = idx * (2f * PI.toFloat() / bots.size.coerceAtLeast(1))
      val isAlliedHere = if (modeId == "mp_free_for_all") false else member.isAlliedSquadmate
      val (bx, by) = if (isAlliedHere || secCount == 0) {
        val dist = if (isAlliedHere) 0.30f + (idx % 3) * 0.08f else 0.72f
        findSafeSpawnCoords(
          minDistFromPlayer = dist,
          maxDistFromPlayer = dist + 0.28f,
          margin = 0.26f,
          preferredAngle = angle,
          avoidBuildings = false,
        )
      } else {
        val sec = mapSections[rivalDistIdx % secCount]
        rivalDistIdx++
        findSafeSpawnCoordsInSection(sec, avoidBuildings = true, minDistFromPlayer = 0.68f)
      }
      arenaBots.add(
        ArenaBot(
          id = member.id,
          callsign = member.callsign,
          isAllied = isAlliedHere,
          archetype = member.archetype,
          color = Color(member.accentHex),
          x = bx,
          y = by,
          hp = 120 + member.level / 2,
          maxHp = 120 + member.level / 2,
          fireCdTicks = 28f + (idx * 7f) % 24f,
          roamAngle = angle,
          homeX = bx,
          homeY = by,
        )
      )
    }
  }

  fun postCallout(text: String) {
    hudCallout = text
    calloutTicks = 120f
  }

  fun buildProgressionReport(): MatchProgressionReport = MatchProgressionReport(
    eliminations = hudElims,
    bossEliminations = hudBossElims,
    waveReached = hudWave,
    wonderPickupsCollected = hudWonderPickedCount,
    weaponIdUsed = loadout.weaponSpec.id,
    extracted = hudExtractedSuccess || modeId == "sandbox",
    highestPackTierReached = maxOf(maxPackTierReached, hudPackTier),
    lobbySizePlayed = progression.lobbyConfig.targetPlayers,
    redEssenceEarned = redEssenceEarned,
    yellowEssenceEarned = yellowEssenceEarned,
    greenEssenceEarned = greenEssenceEarned,
    combinedEssenceEarned = combinedEssenceEarned,
    blastShardsEarned = if (blastShardsEarned > 0L) {
      (blastShardsEarned * progression.collectionCustomMode.effectiveEssenceMultFor(progression.activeAreaId, progression.customGameMaps)).toLong().coerceAtLeast(1L)
    } else 0L,
    perkDrinksCollected = perkDrinksCollected,
    blastCoresEarned = blastCoresEarned.toMap(),
    buildingsExplored = buildingsExploredCount,
    trapKills = trapKillsCount,
    worldId = world.id,
    areaId = progression.activeAreaId,
    characterShardsCollected = characterShardsCollected,
    catsFound = catsFoundCount,
    lootCratesOpened = lootCratesOpenedCount,
    recruitedOutfitIds = recruitedOutfitIdsList.toList(),
    goldEarned = goldEarned,
    diamondsEarned = diamondsEarned,
    tuuCashEarned = tuuCashEarned,
    environmentalResourcesEarned = envResourcesEarned.toMap(),
    systemShardsEarned = systemShardsEarned.toMap(),
    magicCastsCount = magicCastsCount,
    baseDefenseWon = baseDefenseWon,
    diamondsSpent = diamondsSpentInMatch,
    tuuCashSpent = tuuCashSpentInMatch,
    stuffedAnimalsFound = stuffedAnimalsFoundThisMatch.toMap(),
  )

  private fun addSparkIfAllowed(x: Float, y: Float, color: Color, life: Float) {
    if (liveSettings.particleDensity == ParticleDensity.OFF) return
    if (!x.isFinite() || !y.isFinite() || !life.isFinite()) return
    val ramCap = when (liveSettings.ramGraphicsMode) {
      RamGraphicsMode.LOW_RAM_BOOST -> 12
      RamGraphicsMode.BALANCED -> 28
      RamGraphicsMode.HIGH_RAM_DETAIL -> 48
      RamGraphicsMode.MAX_RAM_ULTRA -> 72
    }
    val cap = if (liveSettings.reduceMotion || liveSettings.particleDensity == ParticleDensity.REDUCED) {
      (ramCap / 3).coerceAtLeast(6)
    } else ramCap
    if (sparks.size >= cap) return
    sparks.add(HitSpark(x, y, color, life))
  }

  private fun addArcIfAllowed(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, life: Float) {
    if (!x1.isFinite() || !y1.isFinite() || !x2.isFinite() || !y2.isFinite()) return
    val ramCap = when (liveSettings.ramGraphicsMode) {
      RamGraphicsMode.LOW_RAM_BOOST -> 10
      RamGraphicsMode.BALANCED -> 24
      RamGraphicsMode.HIGH_RAM_DETAIL -> 40
      RamGraphicsMode.MAX_RAM_ULTRA -> 64
    }
    val cap = if (liveSettings.reduceMotion) (ramCap / 2).coerceAtLeast(6) else ramCap
    if (arcs.size >= cap) return
    arcs.add(ArenaArcLine(x1, y1, x2, y2, color, life))
  }

  private fun addBoltIfAllowed(bolt: ArenaBolt) {
    if (!bolt.x.isFinite() || !bolt.y.isFinite() || !bolt.vx.isFinite() || !bolt.vy.isFinite()) return
    val normalizedBolt = if (!bolt.isEnemyShot && bolt.elevationZ == 0f && kotlin.math.abs(playerZ) > 0.01f) {
      bolt
    } else bolt
    val baseCap = when (liveSettings.ramGraphicsMode) {
      RamGraphicsMode.LOW_RAM_BOOST -> 90
      RamGraphicsMode.BALANCED -> 160
      RamGraphicsMode.HIGH_RAM_DETAIL -> 220
      RamGraphicsMode.MAX_RAM_ULTRA -> 300
    }
    val budgetBonus = ((liveSettings.ramGraphicsBudgetMb - 128) / 32).coerceIn(-16, 48)
    val maxBolts = (baseCap + budgetBonus).coerceIn(72, 340)
    if (bolts.size >= maxBolts) {
      val idxOld = bolts.indexOfFirst { it.isEnemyShot == normalizedBolt.isEnemyShot }
      if (idxOld >= 0) bolts.removeAt(idxOld) else if (bolts.isNotEmpty()) bolts.removeAt(0)
    }
    bolts.add(normalizedBolt)
  }

  private fun addPlayerBolt(bolt: ArenaBolt) {
    addBoltIfAllowed(bolt.copy(elevationZ = playerZ))
  }

  fun spawnWave(w: Long) {
    val lc = progression.levelCustom
    val diffTier = lc.worldDifficultyTier
    val rawCount = when (modeId) {
      "sandbox" -> 13
      "onslaught" -> (14 + w * 4).toInt().coerceAtMost(58)
      "hero_patrol" -> (12 + w * 3).toInt().coerceAtMost(48)
      else -> (10 + w * 3).toInt().coerceAtMost(44)
    }
    val cm = progression.collectionCustomMode
    val activeArea = progression.activeAreaId
    val customMaps = progression.customGameMaps
    val ngPlusSpawnBoost = 1f + ngPlusSpec.tier * 0.12f
    val customSpawnBoost = cm.effectiveSpawnCountMultFor(activeArea, customMaps)
    val overchargeOn = progression.magicState.unlocked && progression.magicState.overchargeDifficultyEnabled
    val magicDiffFactor = if (overchargeOn) progression.magicState.difficultyScalingFactor.coerceIn(1.0f, 3.0f) else 1.0f
    val overchargeCountBonus = if (overchargeOn) 1f + (magicDiffFactor - 1f) * 0.35f else 1.0f
    val count = (rawCount * lc.enemyDensityMultiplier.coerceIn(0.75f, 2.5f) * ngPlusSpawnBoost * customSpawnBoost * overchargeCountBonus).roundToInt().coerceIn(12, 80)
    val roundHpMult = 1.0f + (w - 1L).coerceAtLeast(0L) * 0.42f + (w * w * 0.045f)
    val roundArmorMult = 1.0f + (w - 1L).coerceAtLeast(0L) * 0.18f
    val customHpScale = cm.effectiveHostileHpMultFor(activeArea, customMaps)
    val customSpeedScale = cm.effectiveEnemySpeedMultFor(activeArea, customMaps)
    val totalHpScale = diffTier.enemyHpScale * collectionDifficulty.enemyHpScale * ngPlusSpec.enemyHpScale * customHpScale * magicDiffFactor
    val totalSpeedScale = diffTier.enemySpeedScale * collectionDifficulty.enemySpeedScale * ngPlusSpec.enemySpeedScale * customSpeedScale * (1f + (magicDiffFactor - 1f) * 0.20f)
    val playerBonusScale = loadout.playerBonusHealthScale.coerceAtLeast(1.0f)
    val armorBonusScale = 1f + (playerBonusScale - 1f) * 0.35f

    // Keep ~34% near the player's current sector for instant combat & distribute ~66% evenly across ALL 9 mapSections
    val secTotal = mapSections.size
    val localQuota = if (secTotal > 0) {
      (count * 0.34f).roundToInt().coerceIn(2, (count - secTotal).coerceAtLeast(2))
    } else count
    val playerSecId = sectionAt(playerX, playerY).id
    val playerSecIdx = mapSections.indexOfFirst { it.id == playerSecId }.coerceAtLeast(0)

    for (i in 0 until count) {
      val (sx, sy) = if (i < localQuota || secTotal == 0) {
        val prefAng = (i.toFloat() / localQuota.coerceAtLeast(1)) * 2f * PI.toFloat() + Random.nextFloat() * 0.45f
        findSafeSpawnCoords(
          minDistFromPlayer = 0.68f,
          maxDistFromPlayer = 1.85f,
          margin = 0.30f,
          preferredAngle = prefAng,
          avoidBuildings = true,
        )
      } else {
        val secIdx = (playerSecIdx + 1 + (i - localQuota)) % secTotal
        val targetSec = mapSections[secIdx]
        findSafeSpawnCoordsInSection(targetSec, avoidBuildings = true, minDistFromPlayer = 0.72f)
      }
      val sec = sectionAt(sx, sy)
      val isElite = (i == 0 && w >= 2) || (i % 7 == 0 && w >= 3) || (modeId == "onslaught" && i % 5 == 0)
      val archetype = if (sec.archetypes.isNotEmpty() && (i >= localQuota || i % 2 == 0)) {
        sec.archetypes[i % sec.archetypes.size]
      } else {
        chooseArchetype(world.id, w, i)
      }
      val archHpBonus = when (archetype) {
        "mech", "dup_conduit", "ultron_sentry", "super_battle_droid", "zed_fleshpound", "zed_scrake" -> 2
        "blackwatch", "necromorph", "symbiote_stalker", "blackgate_enforcer", "beskar_mandalorian", "sith_acolyte", "zed_gorefast" -> 1
        else -> 0
      }
      val rawHp = ((4 + w.toInt() * 2 + archHpBonus * 2 + if (isElite) 6 else 0) * roundHpMult * totalHpScale * playerBonusScale)
        .roundToInt()
        .coerceAtLeast(4)
      val baseHp = if (lc.instagibMutator) 1 else rawHp
      val hasArmorUnit = isElite ||
        archetype in setOf("mech", "dup_conduit", "ultron_sentry", "blackgate_enforcer", "super_battle_droid", "beskar_mandalorian", "zed_fleshpound", "zed_scrake") ||
        (w >= 3L && i % 4 == 0) ||
        cm.shouldReinforceArmor(activeArea, isElite = isElite, userCustomMaps = customMaps)
      val rawArmor = if (lc.instagibMutator || !hasArmorUnit) 0 else {
        val armorCustomBump = if (cm.shouldReinforceArmor(activeArea, isElite = isElite, userCustomMaps = customMaps)) 2 else 0
        (((1 + w.toInt() / 2 + if (isElite) 4 else 0) + armorCustomBump) * roundArmorMult * totalHpScale * armorBonusScale)
          .roundToInt()
          .coerceAtLeast(1)
      }
      val baseSpd = when (archetype) {
        "rusher", "water_hive_swarm", "rift_phantom", "symbiote_stalker", "oscorp_goblin_drone", "sith_acolyte", "zed_gorefast" -> (0.0028f + w * 0.00028f).coerceAtMost(0.0068f)
        "mech", "dup_conduit", "clockwork_automaton", "blackgate_enforcer", "super_battle_droid", "zed_scrake" -> (0.0018f + w * 0.00018f).coerceAtMost(0.0045f)
        "zed_fleshpound" -> (0.0024f + w * 0.00022f).coerceAtMost(0.0056f)
        else -> (0.0022f + w * 0.00022f).coerceAtMost(0.0056f)
      }
      val spd = baseSpd * totalSpeedScale
      val immunities = rollImmunitiesForWave(wave = w, isElite = isElite, isBoss = false, indexSeed = i)
      val decayTicks = if (isElite) 240f else 180f
      hostiles.add(
        ArenaHostile(
          x = sx,
          y = sy,
          hp = baseHp,
          maxHp = baseHp,
          speed = spd,
          isElite = isElite,
          archetype = archetype,
          rangedCooldownTicks = 42f + Random.nextFloat() * 52f,
          armor = rawArmor,
          maxArmor = rawArmor,
          immuneTypes = immunities,
          immunityDecayTicks = decayTicks,
          patrolAngle = (i * 0.85f) % (2f * PI.toFloat()),
        )
      )
    }

    val scheduledBoss = lc.bossRushMutator || matchRules.bossRush || modeId == "boss_rush" || w % 3L == 0L || (modeId == "br" && w == 4L)
    if (scheduledBoss) {
      spawnBossForWorld(w)
    } else if (cm.isActiveForArea(activeArea, customMaps) && cm.collectionAmbushSurge && w >= 2L && w % 2L == 0L) {
      spawnBossForWorld(w)
    }

    if (modeId == "dmz" && intels.isEmpty()) {
      intels.add(ArenaIntel(ARENA_CENTER - 0.85f, ARENA_CENTER - 0.80f))
      intels.add(ArenaIntel(19.6f, 4.6f))
      intels.add(ArenaIntel(4.6f, 19.6f))
    }
    if (modeId == "conduit_ctf") {
      traps.forEach { it.cooldownTicks = (it.cooldownTicks * 0.5f).coerceAtLeast(0f) }
    }
    if (w >= 2L) {
      triggerDynamicEvent()
    }
  }

  private fun ensureLayerGarrisonSpawned(layerZ: Float) {
    val currentWave = hudWave.coerceAtLeast(1L)
    if (layerZ < -0.25f && ugGarrisonLastWave == currentWave) return
    if (layerZ > 0.55f && skyGarrisonLastWave == currentWave) return
    if (layerZ < -0.25f) ugGarrisonLastWave = currentWave else skyGarrisonLastWave = currentWave

    val count = (8 + (currentWave * 2)).toInt().coerceAtMost(24)
    for (i in 0 until count) {
      val (sx, sy) = if (layerZ < -0.25f) findSafeUndergroundSpawnCoords(0.45f) else findSafeSkySpawnCoords(0.45f)
      val arch = chooseArchetype(world.id, currentWave, i)
      val hp = ((12 + currentWave * 3)).toInt().coerceAtLeast(10)
      hostiles.add(
        ArenaHostile(
          x = sx,
          y = sy,
          hp = hp,
          maxHp = hp,
          speed = 0.0024f,
          archetype = arch,
          elevationZ = layerZ,
          isLayerGarrison = true,
        )
      )
    }
  }

  fun spawnRandomWonderWeapon(
    x: Float = Float.NaN,
    y: Float = Float.NaN,
    fixedKind: WonderWeaponKind? = null,
    fixedRarity: com.example.data.model.CharacterRarity? = null,
    elevationZ: Float = currentLayerZ(),
  ): WonderWeaponKind {
    val (sx, sy) = if (x.isFinite() && y.isFinite()) {
      Pair(x.coerceIn(0.28f, ARENA_WORLD_SIZE - 0.28f), y.coerceIn(0.28f, ARENA_WORLD_SIZE - 0.28f))
    } else {
      findSafeSpawnCoords(0.30f, 0.55f, margin = 0.30f, avoidBuildings = false)
    }
    val chosen = fixedKind ?: pickWeightedWonderKind()
    val rarity = fixedRarity ?: rollDropRarity(minRank = 2)
    if (wonderPickups.size >= 8) {
      wonderPickups.removeAt(0)
    }
    wonderPickups.add(ArenaWonderPickup(sx, sy, chosen, rarity = rarity, elevationZ = elevationZ))
    postCallout("[${rarity.label.uppercase()}] WONDER DROP: ${chosen.displayName.uppercase()}!")
    return chosen
  }

  fun spawnRandomWeaponPickup(
    x: Float = Float.NaN,
    y: Float = Float.NaN,
    fixedWeaponId: String? = null,
    fixedRarity: com.example.data.model.CharacterRarity? = null,
    elevationZ: Float = currentLayerZ(),
  ): String {
    val (sx, sy) = if (x.isFinite() && y.isFinite()) {
      Pair(x.coerceIn(0.28f, ARENA_WORLD_SIZE - 0.28f), y.coerceIn(0.28f, ARENA_WORLD_SIZE - 0.28f))
    } else {
      findSafeSpawnCoords(0.30f, 0.55f, margin = 0.30f, avoidBuildings = false)
    }
    val allWpns = ProgressionCatalog.weapons
    val chosenWpn = fixedWeaponId?.let { id -> allWpns.firstOrNull { it.id == id } } ?: allWpns.randomOrNull() ?: allWpns.first()
    val rarity = fixedRarity ?: rollDropRarity(minRank = 1)
    if (weaponPickups.size >= 8) {
      weaponPickups.removeAt(0)
    }
    weaponPickups.add(ArenaWeaponPickup(sx, sy, chosenWpn.id, chosenWpn.name, rarity = rarity, elevationZ = elevationZ))
    postCallout("[${rarity.label.uppercase()}] WEAPON DROP: ${chosenWpn.name.uppercase()}!")
    return chosenWpn.id
  }

  fun collectWeaponPickup(
    weaponId: String,
    weaponName: String,
    rarity: com.example.data.model.CharacterRarity = com.example.data.model.CharacterRarity.COMMON,
  ) {
    loadout = ArenaLoadoutStats.fromArmory(
      armory = armoryItems,
      fallbackAccent = accentColor,
      progression = progression,
      blueEssence = initialBlueEssence,
      weaponOverrideId = weaponId,
      activeModeId = modeId,
    )
    hudActiveWeaponName = loadout.weaponSpec.name
    hudActiveWeaponRarity = rarity
    pulseRingRadius = 0.05f
    postCallout("EQUIPPED [${rarity.label.uppercase()}] ${weaponName.uppercase()} (x${String.format("%.2f", rarity.statMultiplier)} DMG)!")
  }

  private fun pickWeightedWonderKind(): WonderWeaponKind {
    val mapNative = WonderWeaponKind.entries.filter { isWonderBoostedForCurrentMap(it) }
    if (mapNative.isNotEmpty() && Random.nextFloat() < 0.62f) {
      return mapNative[Random.nextInt(mapNative.size)]
    }
    val pass = progression.activePassVersion
    if (pass == BattlePassVersion.CHRONO_MULTIVERSE && Random.nextFloat() < 0.40f) {
      return WonderWeaponKind.CHRONO_ZAT
    }
    if (pass == BattlePassVersion.HELLBREAKER_SUPREME && Random.nextFloat() < 0.40f) {
      return WonderWeaponKind.CRUCIBLE_BFG
    }
    return WonderWeaponKind.entries[Random.nextInt(WonderWeaponKind.entries.size)]
  }

  fun spawnBossForWorld(w: Long) {
    val activeId = progression.activeAreaId
    val (arch, name) = when {
      isDeadSpace3 ->
        if (w % 2L != 0L) "boss_hivemind" to "BRETHREN CONVERGENCE MOON" else "ds_brute" to "TAU VOLANTIS FROZEN NEXUS"
      isDeadSpace2 ->
        if (w % 2L != 0L) "boss_hivemind" to "SPRAWL CONVERGENCE UBERMORPH" else "ds_brute" to "UNITOLOGY TORMENTOR TITAN"
      isDeadSpace1v2 ->
        if (w % 2L != 0L) "boss_hivemind" to "AEGIS VII HIVE MIND" else "ds_brute" to "ISHIMURA REGENERATING HUNTER"
      isDeadSpaceMap ->
        if (w % 2L != 0L) "boss_hivemind" to "ISHIMURA HIVE NECROMORPH" else "ds_brute" to "ENHANCED DECK BRUTE"
      isMkOnslaughtMap ->
        if (w % 2L != 0L) "boss_shao_kahn" to "EMPEROR SHAO KAHN" else "boss_goro" to "PRINCE GORO SHOKAN"
       isSwPrequelsMap -> when ((w % 3L).toInt()) {
        1 -> "boss_darth_maul" to "DARTH MAUL (NABOO DUEL)"
        2 -> "boss_mech" to "GENERAL GRIEVOUS (UTAPAU)"
        else -> "boss_vader" to "DARTH TYRANUS & SITH KNIGHTS"
      }
      isCodSeriesMap ->
        if (w % 2L != 0L) "boss_mech" to "COD JUGGERNAUT PANZERSOLDAT" else "boss_hydra" to "AETHER VERDANSK WARDEN"
      isH1z1Map ->
        if (w % 2L != 0L) "boss_h1z1_jugg" to "PLEASANT VALLEY GAS JUGGERNAUT" else "boss_bane" to "KOTK CONVOY WARLORD"
      isMarvelMap -> when ((w % 3L).toInt()) {
        1 -> "boss_ultron" to "ULTRON PRIME ALLIANCE"
        2 -> "boss_thanos" to "THANOS INFINITY WARLORD"
        else -> "boss_abomination" to "ABOMINATION GAMMA TITAN"
      }
      isKillingFloorMap ->
        if (w % 2L != 0L) "boss_patriarch" to "PATRIARCH KEVIN CLAMELY" else "boss_patriarch" to "HANS VOLTER BIO-WARDEN"
      activeId == "area_mended_convergence" ->
        if (w % 2L == 0L) "boss_hydra" to "MENDED CONVERGENCE LOOM" else "boss_mech" to "FRACTURE REMNANT SOVEREIGN"
      activeId == "area_hero_frontier" ->
        "boss_hydra" to "HERO FRONTIER SOVEREIGN"
      customAreaCategory == com.example.data.model.CustomMapGameCategory.GTA4 ->
        if (w % 2L != 0L) "boss_mech" to "NOOSE ANNIHILATOR CHOPPER" else "boss_bane" to "DIMITRI & LCPD ENFORCER"
      customAreaCategory == com.example.data.model.CustomMapGameCategory.SUPERMAN ->
        if (w % 2L != 0L) "boss_mech" to "METALLO KRYPTONITE MECH" else "boss_bane" to "MONGUL WARWORLD WARLORD"
      customAreaCategory == com.example.data.model.CustomMapGameCategory.ABYSS_DUNGEONS ->
        if (w % 2L != 0L) "boss_hydra" to "ABYSSAL LICH KING" else "boss_croc" to "CAVE TROLL JUGGERNAUT"
      activeId == "area_col_custom_arkham_origins_bridge" ->
        if (w % 2L != 0L) "boss_bane" to "DEATHSTROKE & FIREFLY SQUAD" else "boss_croc" to "TN-1 BANE ARKHAM ORIGINS"
      activeId == "area_col_custom_arkham_blackgate" ->
        if (w % 2L != 0L) "boss_croc" to "SOLOMON GRUNDY BLACKGATE" else "boss_bane" to "BLACK MASK CELLBLOCK JUGGERNAUT"
      activeId == "area_col_custom_arkham_asylum_city" ->
        if (w % 2L != 0L) "boss_bane" to "TITAN JOKER ASYLUM PRIME" else "boss_mech" to "MR. FREEZE CRYO-SUIT"
      isBo3Map ->
        if (w % 2L != 0L) "boss_mech" to "PANZERSOLDAT MK.II" else "boss_hydra" to "MARGWA AETHER TITAN"
      else -> when (world.id) {
        "blacklight_conduit" -> if (w % 2L != 0L) "boss_hydra" to "WATER HYDRA ALPHA" else "boss_mech" to "BLACKWATCH SUPER-HUNTER"
        "hellbreaker_citadel" -> if (w % 2L == 0L) "boss_mech" to "ASSAULT MECH TITAN" else "boss_croc" to "KILLER CROC JUGGERNAUT"
        "aegis_starblade" -> "boss_croc" to "COSMIC STARBLADE DREADNOUGHT"
        "sector_star_wars_nexus" -> when ((w % 4L).toInt()) {
          1 -> "boss_vader" to "DARTH VADER SITH LORD"
          2 -> "boss_mech" to "GENERAL GRIEVOUS"
          3 -> "boss_hydra" to "EMPEROR PALPATINE"
          else -> "boss_bane" to "KYLO REN SUPREME KNIGHT"
        }
        "chrono_vault" -> "boss_hydra" to "CHRONO RIFT WARDEN"
        "gotham_arkham" -> if (w % 2L != 0L) "boss_bane" to "BANE ARKHAM TITAN" else "boss_croc" to "KILLER CROC JUGGERNAUT"
        "spiderverse_queens" -> if (w % 2L != 0L) "boss_venom" to "VENOM SYMBIOTE PRIME" else "boss_goblin" to "GREEN GOBLIN SKY-OVERLORD"
        "stark_orbital" -> "boss_mech" to "IRON MONGER APEX MECH"
        "empire_city_infamous" -> "boss_hydra" to "KESSLER RAY-SPHERE CONDUIT"
        "ship_of_heroes_apotheosis" -> "boss_mech" to "APOTHEOSIS DREADNOUGHT"
        "mr_crossover_nexus" -> if (w % 2L != 0L) "boss_venom" to "OMNIVERSE SYMBIOTE TITAN" else "boss_bane" to "CROSSOVER RIFT SOVEREIGN"
        "campaign_origins" -> if (w % 2L == 0L) "boss_mech" to "CONVERGENCE LOOM TITAN" else "boss_hydra" to "RIFT SOVEREIGN PRIME"
        else -> "boss_mech" to "GENTEK CONTAINMENT MECH"
      }
    }
    val lc = progression.levelCustom
    val cm = progression.collectionCustomMode
    val activeArea = progression.activeAreaId
    val bossOvercharge = if (progression.magicState.unlocked && progression.magicState.overchargeDifficultyEnabled) {
      progression.magicState.difficultyScalingFactor.coerceIn(1.0f, 3.0f)
    } else 1.0f
    val totalHpScale = lc.worldDifficultyTier.enemyHpScale * collectionDifficulty.enemyHpScale * ngPlusSpec.enemyHpScale * cm.effectiveHostileHpMultFor(activeArea, progression.customGameMaps) * bossOvercharge
    val totalSpeedScale = lc.worldDifficultyTier.enemySpeedScale * collectionDifficulty.enemySpeedScale * ngPlusSpec.enemySpeedScale * cm.effectiveEnemySpeedMultFor(activeArea, progression.customGameMaps) * (1f + (bossOvercharge - 1f) * 0.15f)
    val roundHpMult = 1.0f + (w - 1L).coerceAtLeast(0L) * 0.52f + (w * w * 0.055f)
    val roundArmorMult = 1.0f + (w - 1L).coerceAtLeast(0L) * 0.22f
    val playerBonusScale = loadout.playerBonusHealthScale.coerceAtLeast(1.0f)
    val armorBonusScale = 1f + (playerBonusScale - 1f) * 0.40f

    val hp = if (lc.instagibMutator) 6 else {
      ((24 + w.toInt() * 8) * roundHpMult * totalHpScale * playerBonusScale).roundToInt().coerceAtLeast(24)
    }
    val bossArmor = if (lc.instagibMutator) 0 else {
      ((12 + w.toInt() * 5) * roundArmorMult * totalHpScale * armorBonusScale).roundToInt().coerceAtLeast(10)
    }
    val immunities = rollImmunitiesForWave(wave = w, isElite = true, isBoss = true, indexSeed = w.toInt())
    val (bossX, bossY) = findSafeSpawnCoords(
      minDistFromPlayer = 0.74f,
      maxDistFromPlayer = 1.15f,
      margin = 0.42f,
      preferredAngle = -PI.toFloat() * 0.5f,
      avoidBuildings = true,
    )
    hostiles.add(
      ArenaHostile(
        x = bossX,
        y = bossY,
        hp = hp,
        maxHp = hp,
        speed = (0.0022f + w * 0.00018f).coerceAtMost(0.0052f) * totalSpeedScale,
        isElite = true,
        isBoss = true,
        archetype = arch,
        bossName = name,
        rangedCooldownTicks = 48f,
        armor = bossArmor,
        maxArmor = bossArmor,
        immuneTypes = immunities,
        immunityDecayTicks = 300f,
      )
    )
    postCallout("BOSS INBOUND: $name!")
    emitVoiceCue("enemy_boss", "enemy_spawn")
  }

  private fun chooseArchetype(worldId: String, wave: Long, index: Int): String {
    if (progression.activeAreaId == "area_hero_frontier") {
      return when (index % 7) {
        0 -> "rift_phantom"
        1 -> "blackwatch"
        2 -> "gentek_mutant"
        3 -> "cosmic_raider"
        4 -> "dup_conduit"
        5 -> "symbiote_stalker"
        else -> "blackgate_enforcer"
      }
    }
    when (customAreaCategory) {
      com.example.data.model.CustomMapGameCategory.MK_ONSLAUGHT -> return when (index % 4) {
        0 -> "mk_tarkatan"
        1 -> "mk_cyber_lin_kuei"
        2 -> if (wave >= 2) "mk_shokan" else "mk_tarkatan"
        else -> "trooper"
      }
      com.example.data.model.CustomMapGameCategory.STAR_WARS_PREQUELS -> return when (index % 4) {
        0 -> "b1_battle_droid"
        1 -> "super_battle_droid"
        2 -> if (wave >= 2) "droideka_shield" else "b1_battle_droid"
        else -> "sith_acolyte"
      }
      com.example.data.model.CustomMapGameCategory.DEAD_SPACE -> return when (index % 4) {
        0 -> "necromorph"
        1 -> "ds_leaper"
        2 -> if (wave >= 2) "ds_brute" else "necromorph"
        else -> "slasher"
      }
      com.example.data.model.CustomMapGameCategory.COD_SERIES -> return when (index % 4) {
        0 -> "necromorph"
        1 -> "blackwatch"
        2 -> if (wave >= 2) "mech" else "trooper"
        else -> "slasher"
      }
      com.example.data.model.CustomMapGameCategory.H1Z1 -> return when (index % 4) {
        0 -> "h1z1_raider"
        1 -> "necromorph"
        2 -> "zed_gorefast"
        else -> "rusher"
      }
      com.example.data.model.CustomMapGameCategory.MARVEL -> return when (index % 4) {
        0 -> "hydra_trooper"
        1 -> "ultron_sentry"
        2 -> if (wave >= 2) "sentinel_titan" else "hydra_trooper"
        else -> "cosmic_raider"
      }
      com.example.data.model.CustomMapGameCategory.KILLING_FLOOR -> return when (index % 4) {
        0 -> "zed_cyst"
        1 -> "zed_gorefast"
        2 -> if (wave >= 2) "zed_scrake" else "zed_gorefast"
        else -> if (wave >= 3 || index % 8 == 3) "zed_fleshpound" else "zed_cyst"
      }
      com.example.data.model.CustomMapGameCategory.GTA4 -> return when (index % 4) {
        0 -> "blackgate_enforcer"
        1 -> "trooper"
        2 -> "arkham_thug"
        else -> "rusher"
      }
      com.example.data.model.CustomMapGameCategory.SUPERMAN -> return when (index % 4) {
        0 -> "mech"
        1 -> "ultron_sentry"
        2 -> "cosmic_raider"
        else -> "dup_conduit"
      }
      com.example.data.model.CustomMapGameCategory.ABYSS_DUNGEONS -> return when (index % 4) {
        0 -> "necromorph"
        1 -> "slasher"
        2 -> "rift_phantom"
        else -> "clockwork_automaton"
      }
      com.example.data.model.CustomMapGameCategory.BO3 -> return when (index % 4) {
        0 -> "necromorph"
        1 -> "slasher"
        2 -> if (wave >= 2) "mech" else "gentek_mutant"
        else -> "rusher"
      }
      else -> Unit
    }
    return when (worldId) {
      "blacklight_conduit" -> when (index % 5) {
        0 -> "water_hive_swarm"
        1 -> "blackwatch"
        2 -> "gentek_mutant"
        3 -> "dup_conduit"
        else -> if (wave >= 2) "rusher" else "trooper"
      }
      "hellbreaker_citadel" -> when (index % 4) {
        0 -> "necromorph"
        1 -> "slasher"
        2 -> "mech"
        else -> "gentek_mutant"
      }
      "chrono_vault" -> when (index % 4) {
        0 -> "clockwork_automaton"
        1 -> "trooper"
        2 -> "slasher"
        else -> "rift_phantom"
      }
      "aegis_starblade" -> when (index % 4) {
        0 -> "cosmic_raider"
        1 -> "trooper"
        2 -> "mech"
        else -> "rusher"
      }
      "sector_star_wars_nexus" -> when (index % 4) {
        0 -> "stormtrooper"
        1 -> "sith_acolyte"
        2 -> "super_battle_droid"
        else -> "beskar_mandalorian"
      }
      "gotham_arkham" -> when (index % 4) {
        0 -> "blackgate_enforcer"
        1 -> "joker_wild"
        2 -> "arkham_thug"
        else -> "trooper"
      }
      "spiderverse_queens" -> when (index % 4) {
        0 -> "symbiote_stalker"
        1 -> "oscorp_goblin_drone"
        2 -> "reaper_conduit"
        else -> "rusher"
      }
      "stark_orbital" -> when (index % 4) {
        0 -> "ultron_sentry"
        1 -> "mech"
        2 -> "trooper"
        else -> "clockwork_automaton"
      }
      "empire_city_infamous" -> when (index % 4) {
        0 -> "reaper_conduit"
        1 -> "dup_conduit"
        2 -> "blackwatch"
        else -> "trooper"
      }
      "ship_of_heroes_apotheosis" -> when (index % 4) {
        0 -> "cosmic_raider"
        1 -> "rift_phantom"
        2 -> "ultron_sentry"
        else -> "trooper"
      }
      "mr_crossover_nexus", "campaign_origins" -> when (index % 7) {
        0 -> "rift_phantom"
        1 -> "symbiote_stalker"
        2 -> "blackgate_enforcer"
        3 -> "clockwork_automaton"
        4 -> "necromorph"
        5 -> "mech"
        else -> "cosmic_raider"
      }
      else -> when (index % 5) {
        0 -> "blackwatch"
        1 -> if (wave >= 2) "gentek_mutant" else "standard"
        2 -> "trooper"
        3 -> "dup_conduit"
        else -> "necromorph"
      }
    }
  }

  private fun autoAimTowardNearestIfNeeded() {
    if ((!liveSettings.autoAimEnabled && !gtaLockOnEnabled) || touchAimActive || hostiles.isEmpty()) return
    var best: ArenaHostile? = null
    var bestDistSq = Float.MAX_VALUE
    for (i in 0 until hostiles.size) {
      val h = hostiles.getOrNull(i) ?: continue
      val dx = h.x - playerX
      val dy = h.y - playerY
      val dSq = dx * dx + dy * dy
      if (dSq < bestDistSq) {
        bestDistSq = dSq
        best = h
      }
    }
    if (best != null) {
      val dx = best.x - playerX
      val dy = best.y - playerY
      val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.0001f)
      aimX = dx / d
      aimY = dy / d
    }
  }

  fun toggleStance() {
    if (hudRunEnded) return
    hudCrouching = !hudCrouching
    postCallout(if (hudCrouching) "COVER CROUCH (-35% DMG TAKEN • TIGHT SPREAD)" else "COMBAT STANDING (SPRINT ENABLED)")
  }

  fun toggleLockOn() {
    if (hudRunEnded) return
    gtaLockOnEnabled = !gtaLockOnEnabled
    postCallout(if (gtaLockOnEnabled) "GTA TARGET LOCK-ON: ENGAGED" else "FREE-AIM MODE: ENGAGED")
  }

  fun triggerMeleeStrike() {
    if (hudRunEnded || meleeCd > 0f) return
    val mSpec = loadout.meleeSpec
    val mc = loadout.meleeCustom
    val mEd = loadout.meleeSpecialEdition
    val mTierMult = ProgressionCatalog.tierMultiplier(loadout.meleeTier)
    val mStarMult = StarRankMeta.forStars(loadout.meleeStar).multiplier
    val hiltCdMult = if (mc.hiltGripId == "hilt_overclock_servo") 0.75f else 1.0f
    meleeCd = (mSpec.swingCadenceTicks * hiltCdMult / mEd.speedOrHasteMult.coerceAtLeast(0.75f)).coerceIn(10f, 52f)
    hudMeleeCdSec = (meleeCd / 60f).roundToInt().coerceAtLeast(1)
    pulseRingRadius = 0.05f
    val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L

    val edgeDmgMult = when (mc.bladeEdgeId) {
      "edge_serrated_titanium" -> 1.25f
      "edge_monomolecular" -> 1.15f
      else -> 1.0f
    }
    val meleeDmg = ((mSpec.baseDamage + loadout.clawTier * 2 + hudPackTier * 2) *
      mTierMult * mStarMult * edgeDmgMult * mEd.damageMult).roundToInt().coerceAtLeast(8)

    val resolvedElementId = if (mc.elementModId == "melee_elem_none") mSpec.elementId else mc.elementModId
    val strikeType = when (resolvedElementId) {
      "thermal" -> ArenaDamageType.THERMAL
      "cryo" -> ArenaDamageType.CRYO
      "bio" -> ArenaDamageType.BIO
      "void" -> ArenaDamageType.VOID
      "rock" -> ArenaDamageType.KINETIC
      "sand" -> ArenaDamageType.SAND
      "energy" -> ArenaDamageType.ENERGY
      else -> activeWeaponDamageType()
    }
    val slashColor = Color(mc.slashColorHex)

    val reachMult = (if (mc.bladeEdgeId == "edge_monomolecular") 1.20f else 1.0f) *
      (if (mc.hiltGripId == "hilt_spartan_chain") 1.18f else 1.0f)
    val strikeRadius = (mSpec.rangeRadius * reachMult).coerceIn(0.36f, 0.90f)
    val strikeRadiusSq = strikeRadius * strikeRadius
    val deflectMult = if (mc.bladeEdgeId == "edge_vibranium_deflector") 1.40f else 1.0f
    val deflectRadiusSq = (mSpec.cleaveDeflectRadius * deflectMult).let { it * it }
    val knockPower = if (mc.pommelCoreId == "pommel_stagger_maul") 0.036f else 0.018f
    val staggerTicks = if (mc.pommelCoreId == "pommel_stagger_maul") 48f else 26f

    bolts.removeAll { b ->
      b.isEnemyShot && ((b.x - playerX) * (b.x - playerX) + (b.y - playerY) * (b.y - playerY)) <= deflectRadiusSq
    }
    var hitCount = 0
    val iter = hostiles.iterator()
    while (iter.hasNext()) {
      val h = iter.next()
      val dx = h.x - playerX
      val dy = h.y - playerY
      val dSq = dx * dx + dy * dy
      if (dSq <= strikeRadiusSq) {
        applyDamageToHostile(h, meleeDmg, strikeType)
        val d = sqrt(dSq).coerceAtLeast(0.01f)
        h.knockVelX += (dx / d) * knockPower
        h.knockVelY += (dy / d) * knockPower
        h.hitStaggerTicks = maxOf(h.hitStaggerTicks, staggerTicks)
        addArcIfAllowed(playerX, playerY, h.x, h.y, slashColor, 20f)
        addSparkIfAllowed(h.x, h.y, slashColor, 20f)
        hitCount++
        if (h.hp <= 0) {
          iter.remove()
          onHostileDefeated(h, scoreMult)
        }
      }
    }
    if (hitCount > 0) {
      val siphonAmt = ((mSpec.siphonShield +
        (if (mc.bladeEdgeId == "edge_blacklight_tendril") 5 else 0) +
        (if (mc.hiltGripId == "hilt_arkham_counter") 3 else 0) +
        (if (mc.pommelCoreId == "pommel_vampiric_orb") 4 else 0)) * mEd.shieldMult).roundToInt()
      hudShield = (hudShield + siphonAmt).coerceAtMost(effectiveMaxShield())
      if (mc.pommelCoreId == "pommel_capacitor_115") {
        powerCd = (powerCd * 0.75f).coerceAtLeast(0f)
        manaCurrent = (manaCurrent + 10f).coerceAtMost(progression.magicState.manaMax)
      }
    }
    val edPrefix = if (mEd.id != "standard") "[${mEd.shortTag}] " else ""
    postCallout("${edPrefix}${mSpec.name.uppercase()} SLASH! ($hitCount hits • $meleeDmg DMG)")
  }

  fun setTouchAim(worldNormX: Float, worldNormY: Float, active: Boolean) {
    touchAimActive = active
    touchAimX = worldNormX
    touchAimY = worldNormY
    if (active) {
      val dx = touchAimX - playerX
      val dy = touchAimY - playerY
      val d = sqrt(dx * dx + dy * dy)
      if (d > 0.01f) {
        aimX = dx / d
        aimY = dy / d
      }
    }
  }

  private fun packDamageMultiplier(tier: Int): Int {
    val t = tier.coerceIn(1, PowerTier.MAX_TIER)
    return when (t) {
      1 -> 1
      2 -> 2
      3 -> 4
      4 -> 6
      5 -> 9
      6 -> 12
      7 -> 16
      8 -> 20
      9 -> 25
      10 -> 32
      11 -> 40
      12 -> 50
      13 -> 62
      14 -> 76
      15 -> 92
      16 -> 112
      17 -> 135
      18 -> 162
      19 -> 195
      20 -> 232
      21 -> 275
      22 -> 325
      23 -> 380
      24 -> 445
      25 -> 520
      else -> {
        val over = t - 25
        520 + (over * 90) + (over * over * 7)
      }
    }
  }

  fun fireVolley(forceManual: Boolean = false) {
    if (hudRunEnded) return
    if (modeId == "mp_one_in_chamber") {
      if (hudMpOitcAmmo <= 0) {
        if (forceManual) {
          postCallout("OUT OF AMMO! USE MELEE OR AMMO CRATE!")
        }
        return
      }
      hudMpOitcAmmo--
    }
    if (!touchAimActive) {
      autoAimTowardNearestIfNeeded()
    }
    playerShotCounter++
    val baseAngle = atan2(aimY, aimX)
    val packLevel = hudPackTier.coerceIn(1, PowerTier.MAX_TIER)
    val wonder = activeWonderWeapon
    val shotDmgType = activeWeaponDamageType()
    val critBoost = if (progression.levelCustom.critSurgeMutator && playerShotCounter % 3 == 0) 2f else 1f
    val instagibBoost = if (progression.levelCustom.instagibMutator || matchRules.headshotsOnly || modeId == "mp_one_in_chamber") 4 else 1

    if (wonder != null) {
      val wonderCol = selectedElementOverride?.color ?: Color(wonder.accentHex)
      val wonderTierMult = ProgressionCatalog.tierMultiplier(progression.wonderTier(wonder.id))
      val wonderStarMult = StarRankMeta.forStars(progression.wonderStar(wonder.id)).multiplier
      val purpleBonus = 1f + (progression.blastCoreLevel(BlastCoreColor.PURPLE) * 0.10f)
      val coreDmgMult = if (progression.wonderCustom.coreId == "core_pap_mk2") 1.50f else if (progression.wonderCustom.coreId == "core_stargate_naquadah") 1.30f else 1.0f
      val wonderRarityMult = hudActiveWonderRarity.statMultiplier
      val isMapBoosted = isWonderBoostedForCurrentMap(wonder)
      val mapAffinityDmgMult = if (isMapBoosted) 1.65f else 1.0f
      val mapExtraPierce = if (isMapBoosted) 2 else 0
      val wonderDmg = (((wonder.baseDamage + packLevel * 2) * coreDmgMult * wonderTierMult * wonderStarMult * wonderRarityMult * mapAffinityDmgMult * purpleBonus * critBoost * loadout.critDamageGearBonus * instagibBoost * playerEventDamageMult())).roundToInt().coerceAtLeast(1)

      if (progression.wonderCustom.amplifierId == "amp_superman_fortress") {
        hudShield = (hudShield + 2).coerceAtMost(loadout.maxShield)
      }
      if (progression.wonderCustom.lensId == "lens_diffraction_fan") {
        for (fanOffset in listOf(-0.25f, 0.25f)) {
          val fa = baseAngle + fanOffset
          addPlayerBolt(
            ArenaBolt(
              x = playerX,
              y = playerY,
              vx = cos(fa) * 0.026f,
              vy = sin(fa) * 0.026f,
              life = 60f,
              isSupercharged = true,
              pierceLeft = 2 + mapExtraPierce,
              damage = wonderDmg,
              color = wonderCol,
              damageType = shotDmgType,
            )
          )
        }
      }
      when (wonder) {
        WonderWeaponKind.STARBLADE_BOOMERANG, WonderWeaponKind.SWORD_KYBER_DUAL -> {
          for (i in 0 until 6) {
            val a = baseAngle + i * (2f * PI.toFloat() / 6f)
            addPlayerBolt(
              ArenaBolt(
                x = playerX,
                y = playerY,
                vx = cos(a) * 0.025f,
                vy = sin(a) * 0.025f,
                life = 56f,
                isSupercharged = true,
                pierceLeft = 3 + mapExtraPierce,
                damage = wonderDmg,
                color = wonderCol,
                damageType = shotDmgType,
              )
            )
          }
        }
        WonderWeaponKind.SWORD_APOTHICON, WonderWeaponKind.SWORD_KEEPER, WonderWeaponKind.SWORD_CRUCIBLE_BLADE, WonderWeaponKind.SWORD_FULGOR_RUNIC -> {
          for (offset in listOf(-0.34f, -0.17f, 0f, 0.17f, 0.34f)) {
            val a = baseAngle + offset
            addPlayerBolt(
              ArenaBolt(
                x = playerX,
                y = playerY,
                vx = cos(a) * 0.027f,
                vy = sin(a) * 0.027f,
                life = 38f,
                isSupercharged = true,
                pierceLeft = 6 + mapExtraPierce,
                damage = wonderDmg + 1,
                color = wonderCol,
                damageType = shotDmgType,
              )
            )
          }
        }
        WonderWeaponKind.BOW_WRATH_ANCIENTS, WonderWeaponKind.BOW_STORM_KREEMAHM, WonderWeaponKind.BOW_FIRE_RUNE, WonderWeaponKind.BOW_VOID_DEMON, WonderWeaponKind.BOW_WOLF_KINGS -> {
          val bowSpread = if (wonder == WonderWeaponKind.BOW_WRATH_ANCIENTS) listOf(0f) else listOf(-0.10f, 0f, 0.10f)
          for (offset in bowSpread) {
            val a = baseAngle + offset
            addPlayerBolt(
              ArenaBolt(
                x = playerX,
                y = playerY,
                vx = cos(a) * 0.036f,
                vy = sin(a) * 0.036f,
                life = 76f,
                isSupercharged = true,
                pierceLeft = 4 + mapExtraPierce,
                damage = wonderDmg + 1,
                color = wonderCol,
                damageType = shotDmgType,
              )
            )
          }
        }
        WonderWeaponKind.STAFF_PAST_ICE, WonderWeaponKind.STAFF_PAST_FIRE, WonderWeaponKind.STAFF_PAST_WIND, WonderWeaponKind.STAFF_PAST_LIGHTNING, WonderWeaponKind.STAFF_PAST_SAND, WonderWeaponKind.STAFF_PAST_VOID -> {
          for (offset in listOf(-0.18f, 0f, 0.18f)) {
            val a = baseAngle + offset
            addPlayerBolt(
              ArenaBolt(
                x = playerX,
                y = playerY,
                vx = cos(a) * 0.028f,
                vy = sin(a) * 0.028f,
                life = 72f,
                isSupercharged = true,
                pierceLeft = 5 + mapExtraPierce,
                damage = wonderDmg + 2,
                color = wonderCol,
                damageType = shotDmgType,
              )
            )
          }
        }
        WonderWeaponKind.RAY_NOVA_MK3 -> {
          for (offset in listOf(-0.08f, 0.08f)) {
            val a = baseAngle + offset
            addPlayerBolt(
              ArenaBolt(
                x = playerX,
                y = playerY,
                vx = cos(a) * 0.027f,
                vy = sin(a) * 0.027f,
                life = 64f,
                isSupercharged = true,
                pierceLeft = 2 + mapExtraPierce,
                damage = wonderDmg,
                color = wonderCol,
                damageType = shotDmgType,
              )
            )
          }
        }
        WonderWeaponKind.CRUCIBLE_BFG -> {
          addPlayerBolt(
            ArenaBolt(
              x = playerX,
              y = playerY,
              vx = cos(baseAngle) * 0.018f,
              vy = sin(baseAngle) * 0.018f,
              life = 72f,
              isSupercharged = true,
              pierceLeft = 5 + mapExtraPierce,
              damage = wonderDmg + 2,
              color = wonderCol,
              damageType = shotDmgType,
            )
          )
        }
        WonderWeaponKind.BLACKLIGHT_WHIP -> {
          addPlayerBolt(
            ArenaBolt(
              x = playerX,
              y = playerY,
              vx = cos(baseAngle) * 0.030f,
              vy = sin(baseAngle) * 0.030f,
              life = 48f,
              isSupercharged = true,
              pierceLeft = 99,
              damage = wonderDmg,
              color = wonderCol,
              damageType = shotDmgType,
            )
          )
        }
        WonderWeaponKind.KF_MICROWAVE_RAIL, WonderWeaponKind.DS_PLASMA_CUTTER -> {
          for (offset in listOf(-0.15f, 0f, 0.15f)) {
            val a = baseAngle + offset
            addPlayerBolt(
              ArenaBolt(
                x = playerX,
                y = playerY,
                vx = cos(a) * 0.032f,
                vy = sin(a) * 0.032f,
                life = 68f,
                isSupercharged = true,
                pierceLeft = 6 + mapExtraPierce,
                damage = wonderDmg + 2,
                color = wonderCol,
                damageType = shotDmgType,
              )
            )
          }
        }
        WonderWeaponKind.MK_SPEAR_KRAKEN, WonderWeaponKind.H1Z1_AIRDROP_STRIKER -> {
          for (offset in listOf(-0.18f, 0f, 0.18f)) {
            val a = baseAngle + offset
            addPlayerBolt(
              ArenaBolt(
                x = playerX,
                y = playerY,
                vx = cos(a) * 0.030f,
                vy = sin(a) * 0.030f,
                life = 64f,
                isSupercharged = true,
                pierceLeft = 4 + mapExtraPierce,
                damage = wonderDmg + 1,
                color = wonderCol,
                damageType = shotDmgType,
              )
            )
          }
        }
        WonderWeaponKind.SW_MAUL_DUAL_SABER, WonderWeaponKind.MARVEL_ADAMANTIUM_CLAWS -> {
          for (offset in listOf(-0.34f, -0.17f, 0f, 0.17f, 0.34f)) {
            val a = baseAngle + offset
            addPlayerBolt(
              ArenaBolt(
                x = playerX,
                y = playerY,
                vx = cos(a) * 0.029f,
                vy = sin(a) * 0.029f,
                life = 46f,
                isSupercharged = true,
                pierceLeft = 6 + mapExtraPierce,
                damage = wonderDmg + 2,
                color = wonderCol,
                damageType = shotDmgType,
              )
            )
          }
        }
        WonderWeaponKind.MARVEL_MJOLNIR_SHIELD -> {
          for (i in 0 until 4) {
            val a = baseAngle + i * (2f * PI.toFloat() / 4f)
            addPlayerBolt(
              ArenaBolt(
                x = playerX,
                y = playerY,
                vx = cos(a) * 0.027f,
                vy = sin(a) * 0.027f,
                life = 60f,
                isSupercharged = true,
                pierceLeft = 5 + mapExtraPierce,
                damage = wonderDmg + 2,
                color = wonderCol,
                damageType = shotDmgType,
              )
            )
          }
        }
        WonderWeaponKind.LIBERTY_WUNDERWAFFE, WonderWeaponKind.CHRONO_ZAT -> {
          addPlayerBolt(
            ArenaBolt(
              x = playerX,
              y = playerY,
              vx = cos(baseAngle) * 0.028f,
              vy = sin(baseAngle) * 0.028f,
              life = 58f,
              isSupercharged = true,
              pierceLeft = 1 + mapExtraPierce,
              damage = wonderDmg,
              color = wonderCol,
              damageType = shotDmgType,
            )
          )
        }
        WonderWeaponKind.RAY_SPHERE_OVERDRIVE -> {
          for (offset in listOf(-0.14f, 0f, 0.14f)) {
            val a = baseAngle + offset
            addPlayerBolt(
              ArenaBolt(
                x = playerX,
                y = playerY,
                vx = cos(a) * 0.029f,
                vy = sin(a) * 0.029f,
                life = 62f,
                isSupercharged = true,
                pierceLeft = 3 + mapExtraPierce,
                damage = wonderDmg,
                color = wonderCol,
                damageType = shotDmgType,
              )
            )
          }
        }
        WonderWeaponKind.MERCER_BIOCLAW_SWARM -> {
          for (offset in listOf(-0.22f, 0f, 0.22f)) {
            val a = baseAngle + offset
            addPlayerBolt(
              ArenaBolt(
                x = playerX,
                y = playerY,
                vx = cos(a) * 0.031f,
                vy = sin(a) * 0.031f,
                life = 52f,
                isSupercharged = true,
                pierceLeft = 4 + mapExtraPierce,
                damage = wonderDmg,
                color = wonderCol,
                damageType = shotDmgType,
              )
            )
          }
        }
        WonderWeaponKind.GATE_HORIZON_CANNON -> {
          addPlayerBolt(
            ArenaBolt(
              x = playerX,
              y = playerY,
              vx = cos(baseAngle) * 0.022f,
              vy = sin(baseAngle) * 0.022f,
              life = 74f,
              isSupercharged = true,
              pierceLeft = 6 + mapExtraPierce,
              damage = wonderDmg + 2,
              color = wonderCol,
              damageType = shotDmgType,
            )
          )
        }
        else -> {
          addPlayerBolt(
            ArenaBolt(
              x = playerX,
              y = playerY,
              vx = cos(baseAngle) * 0.026f,
              vy = sin(baseAngle) * 0.026f,
              life = 64f,
              isSupercharged = true,
              pierceLeft = 3 + mapExtraPierce,
              damage = wonderDmg,
              color = wonderCol,
              damageType = shotDmgType,
            )
          )
        }
      }
      if (forceManual) {
        fireAutoTicker = loadout.fireCadenceTicks * (if (isMapBoosted) 0.42f else 0.55f)
      }
      return
    }

    val shots = (loadout.multiShot + loadout.weaponExtraSpread + inGameExtraShots + ((packLevel - 1) / 2).coerceAtMost(4) + if (overdriveTicks > 0f) 1 else 0).coerceAtMost(10)
    val spread = (if (shots > 4) 0.12f else 0.16f) * (if (hudCrouching) 0.55f else 1.0f)
    val packDamageMult = packDamageMultiplier(packLevel) + (progression.blastCoreLevel(BlastCoreColor.RED) - 1)
    val baseDmg = ((packLevel + loadout.weaponBonusDamage) * packDamageMult + if (overdriveTicks > 0f) 2 else 0)
    val weaponRarityMult = hudActiveWeaponRarity.statMultiplier
    val slideMult = if (hudSliding) 1.45f else 1.0f
    val spartanRageMult = if (
      collectionLaunch.gameProfile.mechanicKind == com.example.data.model.CollectionMechanicKind.SPARTAN_RAGE_CRUCIBLE &&
      hudShield <= (effectiveMaxShield() * 0.5f)
    ) 1.25f else 1.0f
    val dmg = if (modeId == "mp_one_in_chamber") 9999 else (baseDmg * weaponRarityMult * critBoost * loadout.critDamageGearBonus * instagibBoost * slideMult * playerEventDamageMult() * collectionLaunch.effectiveDamageMult * spartanRageMult).roundToInt().coerceAtLeast(1)
    val pierce = (packLevel - 1 + loadout.weaponExtraPierce).coerceAtLeast(0)
    val weaponDefaultColor = when (loadout.weaponSpec.id) {
      "wpn_pulse_carbine" -> Color(0xFF00E5FF)
      "wpn_plasma_scatter" -> Color(0xFF7C4DFF)
      "wpn_starblade_lancer" -> Color(0xFFE040FB)
      "wpn_chrono_repeater" -> Color(0xFFFFD54F)
      "wpn_crucible_cannon", "wpn_hellbreaker_cannon" -> Color(0xFFFF3D71)
      "wpn_arc_amp" -> Color(0xFF00E5FF)
      "wpn_blacklight_carbine" -> Color(0xFFFF1744)
      "wpn_stargate_staff" -> Color(0xFFFFD54F)
      "wpn_olympian_spear" -> Color(0xFFFF6D00)
      "wpn_ship_phaser" -> Color(0xFFE040FB)
      "wpn_ds_plasma_cutter" -> Color(0xFF00E5FF)
      "wpn_sw_dc15" -> Color(0xFF40C4FF)
      "wpn_mk_kunai" -> Color(0xFFFFD54F)
      "wpn_h1z1_ar15" -> Color(0xFF76FF03)
      "wpn_marvel_striker" -> Color(0xFF00E676)
      else -> loadout.tracerColor
    }
    val elemOverrideColor = selectedElementOverride?.color
    val boltColor = when {
      instaKillTicks > 0f -> Color(0xFFFF1744)
      elemOverrideColor != null -> elemOverrideColor
      critBoost > 1f -> Color(0xFFFFD700)
      packLevel >= 9 -> Color(0xFFFFFFFF)
      packLevel >= 7 -> Color(0xFF00E676)
      packLevel >= 5 -> Color(0xFFFF3D71)
      packLevel >= 3 -> Color(0xFFFFAB00)
      packLevel == 2 -> Color(0xFFE040FB)
      overdriveTicks > 0f -> Color(0xFFFF6D00)
      else -> weaponDefaultColor
    }
    val speed = loadout.projectileSpeed + (packLevel * 0.0018f).coerceAtMost(0.015f)
    val isSidewaysMag = progression.weaponCustom.magazineId.startsWith("sideways_")
    val spawnX = if (isSidewaysMag) playerX - sin(baseAngle) * 0.07f else playerX
    val spawnY = if (isSidewaysMag) playerY + cos(baseAngle) * 0.07f else playerY
    for (i in 0 until shots) {
      val offset = (i - (shots - 1) / 2f) * spread
      val a = baseAngle + offset + if (isSidewaysMag) 0.05f else 0f
      addPlayerBolt(
        ArenaBolt(
          x = spawnX,
          y = spawnY,
          vx = cos(a) * speed,
          vy = sin(a) * speed,
          life = 64f,
          isSupercharged = overdriveTicks > 0f || packLevel >= 2 || critBoost > 1,
          pierceLeft = pierce,
          damage = dmg,
          color = boltColor,
          damageType = shotDmgType,
        )
      )
    }
    if (forceManual) {
      fireAutoTicker = loadout.fireCadenceTicks * 0.6f
    }
  }

  fun triggerPower() {
    if (hudRunEnded || powerCd > 0f) return
    powerCd = loadout.powerCooldownTicks
    pulseRingRadius = 0.04f

    val ac = loadout.abilityCustom
    val aEd = loadout.abilitySpecialEdition
    val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L
    val killRadiusSq = loadout.activePowerRadius * loadout.activePowerRadius
    val baseDmg = loadout.activePowerDamage

    if (ac.amplifierModId == "ability_amp_vampiric") {
      val vampHeal = (35 * aEd.shieldMult).roundToInt()
      hudShield = (hudShield + vampHeal).coerceAtMost(effectiveMaxShield())
    }

    if (loadout.hasChevronPower || world.id == "chrono_vault" || ac.elementInfusionId == "cryo") {
      stasisTicks = maxOf(stasisTicks, 210f)
    }

    if (loadout.hasRepulsePower || world.id == "aegis_starblade" || ac.auraShapeId == "aura_nova_bolts" || ac.amplifierModId == "ability_amp_twin_pulse") {
      bolts.removeAll { it.isEnemyShot }
      val boltCount = if (ac.auraShapeId == "aura_nova_bolts" || ac.amplifierModId == "ability_amp_twin_pulse") 12 else 8
      for (i in 0 until boltCount) {
        val a = i * (2f * PI.toFloat() / boltCount)
        addBoltIfAllowed(
          ArenaBolt(
            x = playerX,
            y = playerY,
            vx = cos(a) * 0.024f,
            vy = sin(a) * 0.024f,
            life = 52f,
            isSupercharged = true,
            pierceLeft = 2,
            damage = (baseDmg / 3).coerceAtLeast(3),
            color = loadout.activePowerColor,
          )
        )
      }
      for (i in 0 until hostiles.size) {
        val h = hostiles.getOrNull(i) ?: continue
        val dx = h.x - playerX
        val dy = h.y - playerY
        val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.01f)
        if (d < 0.45f) {
          val push = if (ac.elementInfusionId == "rock" || ac.amplifierModId == "ability_amp_cataclysm") 0.24f else 0.16f
          h.x += (dx / d) * push
          h.y += (dy / d) * push
        }
      }
    }

    if (loadout.hasTendrilPower || world.id == "blacklight_conduit" || ac.auraShapeId == "aura_tendril_web" || ac.auraShapeId == "aura_mandala") {
      var chained = 0
      val maxChain = if (ac.amplifierModId == "ability_amp_twin_pulse") 12 else 8
      for (i in 0 until hostiles.size) {
        if (chained >= maxChain) break
        val h = hostiles.getOrNull(i) ?: continue
        val dx = h.x - playerX
        val dy = h.y - playerY
        if (dx * dx + dy * dy <= 0.52f * 0.52f) {
          addArcIfAllowed(playerX, playerY, h.x, h.y, loadout.activePowerColor, 20f)
          chained++
        }
      }
    }

    val powerDmgType = when (ac.elementInfusionId) {
      "cryo" -> ArenaDamageType.CRYO
      "bio" -> ArenaDamageType.BIO
      "thermal" -> ArenaDamageType.THERMAL
      "void" -> ArenaDamageType.VOID
      "rock" -> ArenaDamageType.KINETIC
      "energy" -> ArenaDamageType.ENERGY
      else -> when {
        loadout.hasChevronPower || world.id == "chrono_vault" -> ArenaDamageType.CRYO
        loadout.hasTendrilPower || world.id == "blacklight_conduit" -> ArenaDamageType.BIO
        else -> ArenaDamageType.ENERGY
      }
    }
    val iter = hostiles.iterator()
    while (iter.hasNext()) {
      val h = iter.next()
      val dx = h.x - playerX
      val dy = h.y - playerY
      if (dx * dx + dy * dy <= killRadiusSq) {
        applyDamageToHostile(h, baseDmg, powerDmgType)
        addSparkIfAllowed(h.x, h.y, loadout.activePowerColor, 18f)
        if (h.hp <= 0) {
          iter.remove()
          onHostileDefeated(h, scoreMult)
        }
      }
    }
    val edPrefix = if (aEd.id != "standard") "[${aEd.shortTag}] " else ""
    postCallout("${edPrefix}${loadout.activePowerName}!")
  }

  fun triggerWorldInteract() {
    if (hudRunEnded || interactCd > 0f) return
    interactCd = 360f
    overdriveTicks = 300f
    pulseRingRadius = 0.05f
    val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L

    if (customAreaCategory == com.example.data.model.CustomMapGameCategory.GTA4) {
      hudShield = (hudShield + 45).coerceAtMost(loadout.maxShield)
      val angle = atan2(aimY, aimX)
      for (offset in listOf(-0.18f, 0f, 0.18f)) {
        val a = angle + offset
        addBoltIfAllowed(
          ArenaBolt(
            x = playerX,
            y = playerY,
            vx = cos(a) * 0.025f,
            vy = sin(a) * 0.025f,
            life = 60f,
            isSupercharged = true,
            pierceLeft = 3,
            damage = 7,
            color = Color(0xFFFFAB40),
            damageType = ArenaDamageType.THERMAL,
          )
        )
      }
      postCallout("GTA IV SAFEHOUSE RPG BARRAGE! +45 ARMOR")
      return
    }
    if (customAreaCategory == com.example.data.model.CustomMapGameCategory.SUPERMAN) {
      val iter = hostiles.iterator()
      while (iter.hasNext()) {
        val h = iter.next()
        val dx = h.x - playerX
        val dy = h.y - playerY
        if (dx * dx + dy * dy <= 0.65f * 0.65f) {
          applyDamageToHostile(h, 6, ArenaDamageType.THERMAL)
          h.cryoSlowTicks = maxOf(h.cryoSlowTicks, 150f)
          addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFFFF3D71), 20f)
          if (h.hp <= 0) {
            iter.remove()
            onHostileDefeated(h, scoreMult)
          }
        }
      }
      hudShield = (hudShield + 40).coerceAtMost(loadout.maxShield)
      postCallout("SOLAR HEAT-VISION & ARCTIC BREATH SURGE!")
      return
    }
    if (customAreaCategory == com.example.data.model.CustomMapGameCategory.ABYSS_DUNGEONS) {
      combinedEssenceEarned += 20L
      blastShardsEarned += 4L
      hudShield = (hudShield + 40).coerceAtMost(loadout.maxShield)
      stasisTicks = maxOf(stasisTicks, 140f)
      postCallout("ABYSSAL TORCH SHRINE LIT! +20 COMBINED ESSENCE & STASIS")
      return
    }
    if (isBo3Map || world.id == "sector_zero") {
      upgradePackAPunch()
      return
    }

    when (world.id) {
      "chrono_vault" -> {
        val nextChevron = (hudChevronsLocked % 7) + 1
        hudChevronsLocked = nextChevron
        stasisTicks = 150f
        if (nextChevron == 7) {
          val iter = hostiles.iterator()
          while (iter.hasNext()) {
            val h = iter.next()
            h.hp -= if (h.isBoss) 6 else 99
            addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFF00E5FF), 22f)
            if (h.hp <= 0) {
              iter.remove()
              onHostileDefeated(h, scoreMult)
            }
          }
          postCallout("CHEVRON 7 LOCKED! EVENT HORIZON OPEN")
        } else {
          postCallout("CHEVRON $nextChevron/7 LOCKED • STASIS FIELD")
        }
      }
      "blacklight_conduit" -> {
        val limit = minOf(8, hostiles.size)
        for (i in 0 until limit) {
          val h = hostiles.getOrNull(i) ?: continue
          h.hp -= 4
          h.hitStaggerTicks = 12f
          addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFFFF3D71), 20f)
          addSparkIfAllowed(h.x, h.y, Color(0xFF7C4DFF), 22f)
        }
        val iter = hostiles.iterator()
        while (iter.hasNext()) {
          val h = iter.next()
          if (h.hp <= 0) {
            iter.remove()
            onHostileDefeated(h, scoreMult)
          }
        }
        postCallout("BLACKLIGHT WATER HIVE BIO-SURGE!")
      }
      "hellbreaker_citadel" -> {
        hudShield = (hudShield + 45).coerceAtMost(loadout.maxShield)
        instaKillTicks = maxOf(instaKillTicks, 180f)
        postCallout("CRUCIBLE FURY: GLORY SIPHON!")
      }
      "gotham_arkham" -> {
        val iter = hostiles.iterator()
        while (iter.hasNext()) {
          val h = iter.next()
          val dx = h.x - playerX
          val dy = h.y - playerY
          val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.01f)
          if (d <= 0.55f) {
            h.hp -= 4
            h.hitStaggerTicks = 40f
            h.knockVelX += (dx / d) * 0.012f
            h.knockVelY += (dy / d) * 0.012f
            addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFFFFD54F), 18f)
            if (h.hp <= 0) {
              iter.remove()
              onHostileDefeated(h, scoreMult)
            }
          }
        }
        hudShield = (hudShield + 30).coerceAtMost(loadout.maxShield)
        postCallout("BAT-SIGNAL RECON PULSE: HOSTILES STAGGERED!")
      }
      "spiderverse_queens" -> {
        val limit = minOf(10, hostiles.size)
        for (i in 0 until limit) {
          val h = hostiles.getOrNull(i) ?: continue
          h.cryoSlowTicks = maxOf(h.cryoSlowTicks, 180f)
          h.hitStaggerTicks = 18f
          h.hp -= 3
          addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFFE53935), 20f)
          addSparkIfAllowed(h.x, h.y, Color(0xFF2979FF), 18f)
        }
        val iter = hostiles.iterator()
        while (iter.hasNext()) {
          val h = iter.next()
          if (h.hp <= 0) {
            iter.remove()
            onHostileDefeated(h, scoreMult)
          }
        }
        dashCd = 0f
        postCallout("WEB-ZIP SNARE SURGE! FOES WEBBED & DASH READY")
      }
      "stark_orbital" -> {
        val angle = atan2(aimY, aimX)
        for (offset in listOf(-0.07f, 0f, 0.07f)) {
          val a = angle + offset
          addBoltIfAllowed(
            ArenaBolt(
              x = playerX,
              y = playerY,
              vx = cos(a) * 0.032f,
              vy = sin(a) * 0.032f,
              life = 68f,
              isSupercharged = true,
              pierceLeft = 6,
              damage = 7,
              color = Color(0xFF00E5FF),
            )
          )
        }
        hudShield = (hudShield + 40).coerceAtMost(loadout.maxShield)
        postCallout("STARK UNIBEAM OVERDRIVE! +40 ARMOR")
      }
      "empire_city_infamous" -> {
        val iter = hostiles.iterator()
        var drained = 0
        while (iter.hasNext() && drained < 8) {
          val h = iter.next()
          val dx = h.x - playerX
          val dy = h.y - playerY
          if (dx * dx + dy * dy <= 0.58f * 0.58f) {
            h.hp -= 5
            h.hitStaggerTicks = 15f
            addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFF00E5FF), 20f)
            drained++
            if (h.hp <= 0) {
              iter.remove()
              onHostileDefeated(h, scoreMult)
            }
          }
        }
        hudShield = (hudShield + drained * 5).coerceAtMost(loadout.maxShield)
        postCallout("RAY-SPHERE ARC DRAIN! +${drained * 5} BIO-CHARGE")
      }
      "aegis_starblade" -> {
        bolts.removeAll { it.isEnemyShot }
        for (i in 0 until hostiles.size) {
          val h = hostiles.getOrNull(i) ?: continue
          val dx = h.x - playerX
          val dy = h.y - playerY
          val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.01f)
          if (d < 0.65f) {
            h.knockVelX += (dx / d) * 0.022f
            h.knockVelY += (dy / d) * 0.022f
            h.hitStaggerTicks = 25f
            h.hp -= 4
          }
        }
        val iter = hostiles.iterator()
        while (iter.hasNext()) {
          val h = iter.next()
          if (h.hp <= 0) {
            iter.remove()
            onHostileDefeated(h, scoreMult)
          }
        }
        postCallout("STARBLADE FORCE REPULSE!")
      }
      "ship_of_heroes_apotheosis" -> {
        bolts.removeAll { it.isEnemyShot }
        hudShield = (hudShield + 50).coerceAtMost(loadout.maxShield)
        for (i in 0 until hostiles.size) {
          val h = hostiles.getOrNull(i) ?: continue
          val dx = h.x - playerX
          val dy = h.y - playerY
          val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.01f)
          h.knockVelX += (dx / d) * 0.014f
          h.knockVelY += (dy / d) * 0.014f
        }
        postCallout("APOTHEOSIS NOVA STRIKE & SQUAD SHIELD!")
      }
      "mr_crossover_nexus" -> {
        redEssenceEarned += 15L
        yellowEssenceEarned += 15L
        greenEssenceEarned += 15L
        combinedEssenceEarned += 15L
        val iter = hostiles.iterator()
        while (iter.hasNext()) {
          val h = iter.next()
          val dx = h.x - playerX
          val dy = h.y - playerY
          if (dx * dx + dy * dy <= 0.50f * 0.50f) {
            h.hp -= 5
            addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFFE040FB), 18f)
            if (h.hp <= 0) {
              iter.remove()
              onHostileDefeated(h, scoreMult)
            }
          }
        }
        postCallout("QUAD-ESSENCE PRISM NOVA! +15 ALL ESSENCE")
      }
      else -> {
        hudShield = (hudShield + 40).coerceAtMost(loadout.maxShield)
        stasisTicks = maxOf(stasisTicks, 120f)
        bolts.removeAll { it.isEnemyShot }
        postCallout("REALITY ANCHOR STABILIZED! (+40 ARMOR)")
      }
    }
  }

  fun triggerConsumable() {
    if (hudRunEnded || (!hasConsumableEquipped && modeId != "sandbox") || consumableCd > 0f) return
    consumableCd = loadout.consumableCooldownTicks
    hudShield = (hudShield + loadout.consumableHeal).coerceAtMost(loadout.maxShield)
    powerCd = 0f
    overdriveTicks = maxOf(overdriveTicks, 180f)
    pulseRingRadius = 0.04f
    postCallout("OMNI-SURGE: +${loadout.consumableHeal} ARMOR & CD RESET")
  }

  fun upgradePackAPunch() {
    if (hudRunEnded) return
    if (hudPackTier < PowerTier.MAX_TIER) {
      hudPackTier++
      maxPackTierReached = maxOf(maxPackTierReached, hudPackTier)
      overdriveTicks = 240f
      pulseRingRadius = 0.05f
      postCallout("PACK-A-PUNCH TIER $hudPackTier/${PowerTier.MAX_TIER}! (x${packDamageMultiplier(hudPackTier)} DMG)")
    } else {
      hudShield = (hudShield + 100).coerceAtMost(loadout.maxShield)
      postCallout("MULTIVERSAL PACK TIER ${PowerTier.MAX_TIER} OVERDRIVE! (+100 ARMOR)")
    }
  }

  fun triggerSpiritThoughtHeal() {
    if (hudRunEnded || !loadout.canSpiritHeal || spiritHealCd > 0f) return
    val outfitSpec = progression.activeOutfitSpec()
    val cooldownSec = if (outfitSpec.id == "me_creator_prime" || outfitSpec.id == "creator_self") 5.5f else 8.5f
    spiritHealCd = cooldownSec * 60f * loadout.skillDashCdMult
    hudSpiritHealCdSec = cooldownSec.toInt().coerceAtLeast(1)
    val healAmt = loadout.spiritHealAmount
    hudShield = (hudShield + healAmt).coerceAtMost(loadout.maxShield)
    playerBurnTicks = 0f
    playerCryoSlowTicks = 0f
    spiritHealsCount++
    spiritWaveRadius = 0.04f
    pulseRingRadius = 0.05f
    val waveColor = Color(0xFF00E676)
    val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L
    val staggerRadSq = 0.42f * 0.42f
    val iter = hostiles.iterator()
    while (iter.hasNext()) {
      val h = iter.next()
      val dx = h.x - playerX
      val dy = h.y - playerY
      val dSq = dx * dx + dy * dy
      if (dSq <= staggerRadSq) {
        val d = sqrt(dSq).coerceAtLeast(0.01f)
        h.knockVelX += (dx / d) * 0.016f
        h.knockVelY += (dy / d) * 0.016f
        h.hitStaggerTicks = maxOf(h.hitStaggerTicks, 32f)
        applyDamageToHostile(h, (4 + hudPackTier / 4).coerceAtLeast(4), ArenaDamageType.VOID)
        addSparkIfAllowed(h.x, h.y, waveColor, 16f)
        if (h.hp <= 0) {
          iter.remove()
          onHostileDefeated(h, scoreMult)
        }
      }
    }
    postCallout("THOUGHT & SPIRIT HEAL +$healAmt ARMOR! (STATUS PURGED)")
  }

  fun cycleMagicSpell() {
    val unlocked = progression.magicState.unlockedSpells.toList()
      .ifEmpty { com.example.data.model.MultiverseSystemsCatalog.magicSpells.map { it.id } }
    val curIdx = unlocked.indexOf(hudActiveSpellId).coerceAtLeast(0)
    val nextId = unlocked[(curIdx + 1) % unlocked.size]
    hudActiveSpellId = nextId
    val spec = com.example.data.model.MultiverseSystemsCatalog.spellById(nextId)
    postCallout("SPELL ATTUNED: ${spec.name.uppercase()} (${spec.manaCost.toInt()} MP)")
  }

  fun triggerMagicSpell(spellOverrideId: String? = null) {
    if (hudRunEnded || !progression.magicState.unlocked) return
    if (magicCd > 0f) {
      postCallout("MAGIC RECHARGING (${hudMagicCdSec}s)")
      return
    }
    val spellId = spellOverrideId ?: hudActiveSpellId
    val spec = com.example.data.model.MultiverseSystemsCatalog.spellById(spellId)
    if (manaCurrent < spec.manaCost) {
      postCallout("LOW MANA (${manaCurrent.toInt()}/${spec.manaCost.toInt()} MP NEEDED)")
      return
    }
    manaCurrent = (manaCurrent - spec.manaCost).coerceAtLeast(0f)
    hudMana = manaCurrent
    val spellTier = progression.magicState.spellTier(spellId)
    val spellEdition = progression.specialEdition("magic:$spellId")
    magicCd = (spec.cooldownTicks * loadout.magicCooldownMult * loadout.skillDashCdMult) / spellEdition.speedOrHasteMult.coerceAtLeast(0.75f)
    hudMagicCdSec = (magicCd / 60f).toInt().coerceAtLeast(1)
    magicCastsCount++
    magicWaveRadius = 0.05f
    magicWaveColor = if (spellEdition.id != "standard") Color(spellEdition.accentHex) else Color(spec.colorHex)
    pulseRingRadius = 0.06f
    emitVoiceCue("char_ult")

    val spellPower = ((10 + spellTier * 3 + hudPackTier) * loadout.magicDamageMult * inGameMagicDmgMult * loadout.resonance.damageMult * spellEdition.damageMult).roundToInt().coerceAtLeast(8)
    val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L
    when (spec.id) {
      "spell_chrono_stasis" -> {
        stasisTicks = maxOf(stasisTicks, 200f)
        overdriveTicks = maxOf(overdriveTicks, 180f)
        for (i in 0 until hostiles.size) {
          val h = hostiles.getOrNull(i) ?: continue
          if ((h.x - playerX) * (h.x - playerX) + (h.y - playerY) * (h.y - playerY) <= 0.85f * 0.85f) {
            h.cryoSlowTicks = maxOf(h.cryoSlowTicks, 220f)
            applyDamageToHostile(h, spellPower / 2, ArenaDamageType.CRYO)
            addSparkIfAllowed(h.x, h.y, magicWaveColor, 18f)
          }
        }
        postCallout("CHRONO STASIS CAST! TIME FROZEN + OVERDRIVE")
      }
      "spell_soul_heal" -> {
        val mHeal = (65 + spellTier * 14 + loadout.spiritHealAmount / 2).coerceAtMost(loadout.maxShield)
        hudShield = (hudShield + mHeal).coerceAtMost(loadout.maxShield)
        playerBurnTicks = 0f
        playerCryoSlowTicks = 0f
        spiritWaveRadius = 0.05f
        postCallout("SOUL & SPIRIT MENDING! +$mHeal ARMOR")
      }
      "spell_arcane_barrage" -> {
        for (i in 0 until 12) {
          val ang = (i / 12f) * 2f * PI.toFloat()
          addBoltIfAllowed(
            ArenaBolt(
              x = playerX,
              y = playerY,
              vx = cos(ang) * 0.028f,
              vy = sin(ang) * 0.028f,
              life = 68f,
              isSupercharged = true,
              pierceLeft = 3,
              damage = spellPower,
              color = magicWaveColor,
              damageType = ArenaDamageType.VOID,
            )
          )
        }
        postCallout("ARCANE PRISM BARRAGE! (12 HOMING BOLTS)")
      }
      "spell_kyber_storm" -> {
        var struck = 0
        val iter = hostiles.iterator()
        while (iter.hasNext() && struck < 14) {
          val h = iter.next()
          val dx = h.x - playerX
          val dy = h.y - playerY
          if (dx * dx + dy * dy <= 0.90f * 0.90f) {
            applyDamageToHostile(h, spellPower, ArenaDamageType.ENERGY)
            addArcIfAllowed(playerX, playerY, h.x, h.y, magicWaveColor, 24f)
            struck++
            if (h.hp <= 0) {
              iter.remove()
              onHostileDefeated(h, scoreMult)
            }
          }
        }
        postCallout("KYBER FORCE TEMPEST! ($struck FOES STRUCK)")
      }
      else -> {
        val novaRadSq = 0.65f * 0.65f
        val iter = hostiles.iterator()
        var hit = 0
        while (iter.hasNext()) {
          val h = iter.next()
          val dx = h.x - playerX
          val dy = h.y - playerY
          if (dx * dx + dy * dy <= novaRadSq) {
            if (h.armor > 0) h.armor = (h.armor - 6).coerceAtLeast(0)
            applyDamageToHostile(h, spellPower, ArenaDamageType.VOID)
            addSparkIfAllowed(h.x, h.y, magicWaveColor, 20f)
            hit++
            if (h.hp <= 0) {
              iter.remove()
              onHostileDefeated(h, scoreMult)
            }
          }
        }
        postCallout("ABYSSAL NOVA CAST! ($hit FOES SHATTERED)")
      }
    }
  }

  fun triggerAegisBarrier(autoProc: Boolean = false) {
    if (hudRunEnded || aegisDomeCd > 0f) return
    val domeRank = inGameUpgradeRanks["upg_bubble_dome"] ?: 0
    val duration = 240f + domeRank * 35f
    val cooldown = (540f * (1f - domeRank * 0.12f).coerceAtLeast(0.45f)) * loadout.skillDashCdMult
    aegisDomeTicks = maxOf(aegisDomeTicks, duration)
    aegisDomeCd = cooldown
    hudAegisDomeActive = true
    hudAegisDomeCdSec = (cooldown / 60f).toInt().coerceAtLeast(1)
    hudArmorPlates = (hudArmorPlates + 1).coerceAtMost(hudMaxArmorPlates)
    pulseRingRadius = 0.06f
    val clearSq = 0.32f * 0.32f
    bolts.removeAll { b ->
      b.isEnemyShot && ((b.x - playerX) * (b.x - playerX) + (b.y - playerY) * (b.y - playerY)) <= clearSq
    }
    for (i in 0 until hostiles.size) {
      val h = hostiles.getOrNull(i) ?: continue
      val dx = h.x - playerX
      val dy = h.y - playerY
      val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.01f)
      if (d <= 0.34f) {
        h.knockVelX += (dx / d) * 0.020f
        h.knockVelY += (dy / d) * 0.020f
        h.hitStaggerTicks = maxOf(h.hitStaggerTicks, 24f)
      }
    }
    postCallout(
      if (autoProc) "EMERGENCY FORCEFIELD AUTO-DEPLOYED! (+1 PLATE)"
      else "TITAN BUBBLE FORCEFIELD ACTIVE! (-85% DMG & +1 PLATE)"
    )
  }

  fun grantSurvivalXp(baseXp: Long) {
    if (baseXp <= 0L) return
    val gained = (baseXp * inGameXpMult * hudEpoch.xpBonusMult).roundToInt().toLong().coerceAtLeast(1L)
    hudMatchXp += gained
    while (hudMatchXp >= hudMatchXpNext) {
      hudMatchXp -= hudMatchXpNext
      hudMatchLevel++
      hudMatchXpNext = calculateMatchXpRequired(hudMatchLevel)
      hudArmorPlates = (hudArmorPlates + 1).coerceAtMost(hudMaxArmorPlates)
      hudShield = (hudShield + 28).coerceAtMost(effectiveMaxShield())
      hudPendingDraftCount++
      rollInGameUpgradeDraft()
      if (autoOpenXpModalOnLevelUp) {
        hudShowXpSelectionMenu = true
      }
      postCallout("SURVIVAL LV.$hudMatchLevel! XP UPGRADE READY (${hudPendingDraftCount}) & +1 ARMOR PLATE")
    }
  }

  fun rollInGameUpgradeDraft() {
    val available = InGameUpgradeCatalog.upgrades.filter { spec ->
      val cur = inGameUpgradeRanks[spec.id] ?: 0
      if (spec.id == "upg_aoe_epoch" && hudEpoch.next() == null) false
      else cur < spec.maxStacks
    }
    val pool = available.ifEmpty { InGameUpgradeCatalog.upgrades }
    hudPendingDraftChoices = pool.shuffled().take(3)
  }

  fun openInGameXpMenu() {
    if (hudPendingDraftChoices.isEmpty()) {
      rollInGameUpgradeDraft()
    }
    hudShowXpSelectionMenu = true
  }

  fun rerollInGameUpgradeDraft(costScore: Long = 0L): Boolean {
    if (costScore > 0L) {
      if (hudScore < costScore) {
        postCallout("NEED $costScore SCORE TO REROLL UPGRADES")
        return false
      }
      hudScore -= costScore
    }
    rollInGameUpgradeDraft()
    postCallout("XP UPGRADES REROLLED!")
    return true
  }

  fun selectInGameUpgrade(upgradeId: String): Boolean {
    val spec = InGameUpgradeCatalog.byId(upgradeId) ?: return false
    val curRank = inGameUpgradeRanks[upgradeId] ?: 0
    if (curRank >= spec.maxStacks) {
      postCallout("${spec.title.uppercase()} IS ALREADY MAX RANK (${spec.maxStacks})!")
      return false
    }
    if (hudPendingDraftCount <= 0) {
      val directCost = 200L + (curRank * 50L)
      if (hudScore < directCost) {
        postCallout("NEED $directCost SCORE (OR 1 LEVEL-UP PICK) FOR ${spec.title.uppercase()}")
        return false
      }
      hudScore -= directCost
    } else {
      hudPendingDraftCount = (hudPendingDraftCount - 1).coerceAtLeast(0)
    }
    val nextRank = curRank + 1
    inGameUpgradeRanks[upgradeId] = nextRank
    when (upgradeId) {
      "upg_orbital_blades" -> {
        hudOrbitalBladesCount = (hudOrbitalBladesCount + 2).coerceAtMost(12)
      }
      "upg_bubble_dome" -> {
        hudMaxArmorPlates = (hudMaxArmorPlates + 2).coerceAtMost(14)
        hudArmorPlates = hudMaxArmorPlates
        aegisDomeCd = 0f
        triggerAegisBarrier()
      }
      "upg_doa_firepower" -> {
        inGameExtraShots = (inGameExtraShots + 1).coerceAtMost(5)
        inGameFireRateMult = (inGameFireRateMult + 0.20f).coerceAtMost(2.8f)
      }
      "upg_doa_fortitude" -> {
        inGameBonusMaxShield += 55
        inGameDmgReduction = (inGameDmgReduction + 0.08f).coerceAtMost(0.65f)
        hudShield = (hudShield + 60).coerceAtMost(effectiveMaxShield())
      }
      "upg_doa_feet" -> {
        inGameMoveMult = (inGameMoveMult + 0.06f).coerceAtMost(1.36f)
        dashCd = 0f
      }
      "upg_doa_wingman" -> {
        wingmanLevel = (wingmanLevel + 1).coerceAtMost(5)
        hudWingmanLevel = wingmanLevel
      }
      "upg_aoe_epoch" -> {
        val nxt = hudEpoch.next()
        if (nxt != null) {
          hudEpoch = nxt
          hudShield = (hudShield + 50).coerceAtMost(effectiveMaxShield())
        }
      }
      "upg_aoe_garrison" -> {
        hudBaseHp = (hudBaseHp + (hudBaseMaxHp * 0.40f).roundToInt()).coerceAtMost(hudBaseMaxHp)
        val ang = elapsedTicks * 0.2f
        val (gx, gy) = findSafeSpawnCoords(0.26f, 0.38f, margin = 0.26f, preferredAngle = ang, avoidBuildings = false)
        arenaBots.add(
          ArenaBot(
            id = "garrison_${elapsedTicks}_${arenaBots.size}",
            callsign = "Garrison Guard ${arenaBots.size + 1}",
            isAllied = true,
            archetype = "mech",
            color = Color(hudEpoch.accentHex),
            x = gx,
            y = gy,
            hp = 180,
            maxHp = 180,
            fireCdTicks = 24f,
            roamAngle = ang,
          )
        )
        hudBotCount = arenaBots.size
      }
      "upg_tesla_coil" -> {
        teslaLevel = (teslaLevel + 1).coerceAtMost(5)
      }
      "upg_vampiric_siphon" -> {
        inGameSiphonPerKill += 5
      }
      "upg_pack_overclock" -> {
        repeat(2) { if (hudPackTier < PowerTier.MAX_TIER) hudPackTier++ }
        maxPackTierReached = maxOf(maxPackTierReached, hudPackTier)
        inGameXpMult = (inGameXpMult + 0.20f).coerceAtMost(3.0f)
      }
      "upg_loot_magnet" -> {
        inGameVacuumBonus = (inGameVacuumBonus + 0.16f).coerceAtMost(0.85f)
        inGameXpMult = (inGameXpMult + 0.25f).coerceAtMost(3.0f)
      }
      "upg_diamond_alchemist" -> {
        inGameDiamondMult = (inGameDiamondMult + 1.5f).coerceAtMost(9.0f)
        diamondsEarned += 250L
        hudShield = (hudShield + 35).coerceAtMost(effectiveMaxShield())
      }
      "upg_diamond_resonance" -> {
        inGameDiamondLaserLevel = (inGameDiamondLaserLevel + 1).coerceAtMost(5)
      }
      "upg_tuu_cash_syndicate" -> {
        inGameTuuCashMult = (inGameTuuCashMult + 2.0f).coerceAtMost(10.0f)
        tuuCashEarned += 5000L
      }
      "upg_tuu_airstrike" -> {
        inGameTuuAirstrikeLevel = (inGameTuuAirstrikeLevel + 1).coerceAtMost(5)
      }
      "upg_arcane_sorcery" -> {
        manaMax = (manaMax + 60f).coerceAtMost(400f)
        manaCurrent = manaMax
        inGameMagicDmgMult = (inGameMagicDmgMult + 0.45f).coerceAtMost(4.0f)
        hudMana = manaCurrent
        hudManaMax = manaMax
      }
      "upg_celestial_cataclysm" -> {
        inGameCataclysmLevel = (inGameCataclysmLevel + 1).coerceAtMost(5)
      }
    }
    if (hudPendingDraftCount > 0) {
      rollInGameUpgradeDraft()
    } else {
      rollInGameUpgradeDraft()
      hudShowXpSelectionMenu = false
    }
    postCallout("UPGRADE EQUIPPED: ${spec.title.uppercase()} (LV.$nextRank)")
    return true
  }

  fun buyFieldUpgrade(kind: String): Boolean {
    if (hudRunEnded) return false
    when (kind) {
      "plate_refill" -> {
        if (hudScore < 150L) {
          postCallout("NEED 150 SCORE FOR ARMOR PLATE REFILL")
          return false
        }
        hudScore -= 150L
        hudArmorPlates = hudMaxArmorPlates
        hudShield = (hudShield + 40).coerceAtMost(effectiveMaxShield())
        postCallout("ARMOR PLATES REPLENISHED (${hudArmorPlates}/$hudMaxArmorPlates)!")
        return true
      }
      "advance_epoch" -> {
        val nxt = hudEpoch.next()
        if (nxt == null) {
          postCallout("ALREADY AT MULTIVERSAL EPOCH V!")
          return false
        }
        val cost = 350L + (hudEpoch.tier * 150L)
        if (hudScore < cost) {
          postCallout("NEED $cost SCORE TO ADVANCE EPOCH")
          return false
        }
        hudScore -= cost
        hudEpoch = nxt
        hudShield = (hudShield + 60).coerceAtMost(effectiveMaxShield())
        pulseRingRadius = 0.06f
        postCallout("ADVANCED TO ${nxt.label.uppercase()}! (+XP & +DEFENSE)")
        return true
      }
      "draft_roll" -> {
        val cost = 250L
        if (hudScore < cost) {
          postCallout("NEED $cost SCORE FOR FIELD UPGRADE DRAFT")
          return false
        }
        hudScore -= cost
        hudPendingDraftCount++
        rollInGameUpgradeDraft()
        postCallout("FIELD UPGRADE DRAFT READY!")
        return true
      }
      "orbital_blade" -> {
        val cost = 300L
        if (hudScore < cost) {
          postCallout("NEED $cost SCORE FOR SENTINEL ORBITAL BLADES")
          return false
        }
        hudScore -= cost
        hudOrbitalBladesCount = (hudOrbitalBladesCount + 1).coerceAtMost(12)
        postCallout("SENTINEL ORBITAL BLADE FORGED ($hudOrbitalBladesCount ACTIVE)!")
        return true
      }
      "magic_surge" -> {
        val cost = 200L
        if (hudScore < cost) {
          postCallout("NEED $cost SCORE FOR ARCANE MAGIC SURGE")
          return false
        }
        hudScore -= cost
        manaCurrent = manaMax
        hudMana = manaCurrent
        triggerAegisBarrier()
        pulseRingRadius = 0.08f
        val hIter = hostiles.iterator()
        while (hIter.hasNext()) {
          val h = hIter.next()
          val dx = h.x - playerX
          val dy = h.y - playerY
          if (dx * dx + dy * dy <= 0.35f * 0.35f) {
            applyDamageToHostile(h, (180 * inGameMagicDmgMult).roundToInt(), ArenaDamageType.VOID)
            addSparkIfAllowed(h.x, h.y, Color(0xFFE040FB), 16f)
            if (h.hp <= 0) {
              hIter.remove()
              onHostileDefeated(h, if (doubleEssenceTicks > 0f) 2L else 1L)
            }
          }
        }
        postCallout("ARCANE MAGIC SURGE! 100% MANA REFILLED & NOVA UNLEASHED!")
        return true
      }
      "diamond_harvest" -> {
        val cost = 300L
        if (hudScore < cost) {
          postCallout("NEED $cost SCORE FOR DIAMOND CLUSTER DROP")
          return false
        }
        hudScore -= cost
        hudShield = (hudShield + 50).coerceAtMost(effectiveMaxShield())
        for (i in 0 until 6) {
          val ang = (i.toFloat() / 6f) * (2f * Math.PI.toFloat())
          collectibles.add(
            ArenaCollectible(
              x = playerX + cos(ang) * 0.08f,
              y = playerY + sin(ang) * 0.08f,
              kind = ArenaCollectibleKind.DIAMOND_GEM,
              amount = (25L * inGameDiamondMult).toLong().coerceAtLeast(25L),
            )
          )
        }
        postCallout("DIAMOND HARVEST DROP DEPLOYED (+150+ DIAMONDS & +50 SHIELD)!")
        return true
      }
      "tuu_bounty" -> {
        val cost = 220L
        if (hudScore < cost) {
          postCallout("NEED $cost SCORE FOR TUUCASH BOUNTY DROP")
          return false
        }
        hudScore -= cost
        for (i in 0 until 4) {
          val ang = (i.toFloat() / 4f) * (2f * Math.PI.toFloat())
          collectibles.add(
            ArenaCollectible(
              x = playerX + cos(ang) * 0.07f,
              y = playerY + sin(ang) * 0.07f,
              kind = ArenaCollectibleKind.TUU_CASH,
              amount = (650L * inGameTuuCashMult).toLong().coerceAtLeast(650L),
            )
          )
        }
        postCallout("TUUCASH BOUNTY DROP SECURED (+2,600+ CASH)!")
        return true
      }
      "deploy_turret_cash" -> {
        val cashCost = 1200L
        if (availableTuuCashInMatch() < cashCost) {
          postCallout("NEED $cashCost TUUCASH FOR AUTO-TURRET")
          return false
        }
        tuuCashSpentInMatch += cashCost
        val kinds = listOf("kinetic", "laser", "tesla", "diamond_rail")
        val k = kinds[defenseTurrets.size % kinds.size]
        val tCol = when (k) {
          "diamond_rail" -> Color(0xFF40C4FF)
          "laser" -> Color(0xFFFF3D71)
          "tesla" -> Color(0xFF00E5FF)
          else -> Color(0xFF00E676)
        }
        defenseTurrets.add(
          ArenaDefenseTurret(
            id = "turret_field_${elapsedTicks}_${defenseTurrets.size}",
            label = "DEPLOYED ${k.uppercase()} TURRET",
            x = playerX + 0.08f,
            y = playerY + 0.06f,
            turretKind = k,
            accentColor = tCol,
            range = 1.9f,
            fireRateTicks = 18f,
            baseDamage = 10 + hudEpoch.tier * 3 + (hudPackTier / 4),
          )
        )
        hudTurretCount = defenseTurrets.size
        postCallout("TUUCASH DEPLOYED ${k.uppercase()} DEFENSE TURRET ($hudTurretCount ACTIVE)!")
        return true
      }
      "tuu_airstrike_call" -> {
        val cashCost = 1800L
        if (availableTuuCashInMatch() < cashCost) {
          postCallout("NEED $cashCost TUUCASH FOR GUNSHIP BARRAGE")
          return false
        }
        tuuCashSpentInMatch += cashCost
        pulseRingRadius = 0.12f
        val hIter = hostiles.iterator()
        while (hIter.hasNext()) {
          val h = hIter.next()
          if ((h.x - playerX) * (h.x - playerX) + (h.y - playerY) * (h.y - playerY) <= 1.6f * 1.6f) {
            applyDamageToHostile(h, (240 * inGameMagicDmgMult).roundToInt(), ArenaDamageType.THERMAL)
            addSparkIfAllowed(h.x, h.y, Color(0xFFFFAB40), 20f)
            if (h.hp <= 0) {
              hIter.remove()
              onHostileDefeated(h, if (doubleEssenceTicks > 0f) 2L else 1L)
            }
          }
        }
        postCallout("TUUCASH GUNSHIP CARPET BOMBING EXECUTED!")
        return true
      }
      "diamond_overclock" -> {
        val dCost = 40L
        if (availableDiamondsInMatch() < dCost) {
          postCallout("NEED $dCost DIAMONDS FOR CITADEL OVERCLOCK")
          return false
        }
        diamondsSpentInMatch += dCost
        repeat(2) { if (hudPackTier < PowerTier.MAX_TIER) hudPackTier++ }
        maxPackTierReached = maxOf(maxPackTierReached, hudPackTier)
        inGameBonusMaxShield += 40
        hudShield = effectiveMaxShield()
        manaCurrent = manaMax
        hudMana = manaCurrent
        triggerAegisBarrier()
        postCallout("DIAMOND OVERCLOCK! +2 PACK TIERS, FULL MANA & +40 MAX SHIELD!")
        return true
      }
      "diamond_laser_overload" -> {
        val dCost = 50L
        if (availableDiamondsInMatch() < dCost) {
          postCallout("NEED $dCost DIAMONDS FOR PRISM BEAM SWEEP")
          return false
        }
        diamondsSpentInMatch += dCost
        inGameDiamondLaserLevel = (inGameDiamondLaserLevel + 1).coerceAtMost(5)
        val hIter = hostiles.iterator()
        while (hIter.hasNext()) {
          val h = hIter.next()
          if ((h.x - playerX) * (h.x - playerX) + (h.y - playerY) * (h.y - playerY) <= 1.8f * 1.8f) {
            applyDamageToHostile(h, 320, ArenaDamageType.ENERGY)
            addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFF40C4FF), 20f)
            if (h.hp <= 0) {
              hIter.remove()
              onHostileDefeated(h, if (doubleEssenceTicks > 0f) 2L else 1L)
            }
          }
        }
        postCallout("DIAMOND PRISM BEAM OVERLOAD UNLEASHED (LV.$inGameDiamondLaserLevel)!")
        return true
      }
    }
    return false
  }

  fun damagePlayer(rawDmg: Int): Boolean {
    if (hudRunEnded || modeId == "sandbox" || dashInvulnTicks > 0f) return false
    val totalDr = (loadout.skillDamageReductionRatio + inGameDmgReduction + hudEpoch.defenseBonus + playerEventDamageReduction()).coerceIn(0f, 0.85f)
    val domeFactor = if (aegisDomeTicks > 0f) 0.15f else 1.0f
    var mitigated = (rawDmg * (1f - totalDr) * domeFactor).roundToInt().coerceAtLeast(1)
    if (hudArmorPlates > 0 && aegisDomeTicks <= 0f) {
      hudArmorPlates--
      mitigated = (mitigated * 0.25f).roundToInt().coerceAtLeast(1)
      addSparkIfAllowed(playerX, playerY, Color(0xFF38BDF8), 14f)
    }
    hudShield = (hudShield - mitigated).coerceAtLeast(0)
    damageFlashTicks = if (liveSettings.reduceFlashes) 0f else 12f
    if (hudDoaMultiplier > 1.0f) {
      hudDoaMultiplier = (hudDoaMultiplier - 0.25f).coerceAtLeast(1.0f)
    }
    if (hudShield > 0 && hudShield <= effectiveMaxShield() / 4 && aegisDomeCd <= 0f) {
      triggerAegisBarrier(autoProc = true)
      if (inGameCataclysmLevel > 0) {
        triggerMagicSpell()
      }
    }
    if (hudShield <= 0) {
      if (modeId == "mp_one_in_chamber" && hudMpLivesLeft > 1) {
        hudMpLivesLeft--
        hudShield = effectiveMaxShield()
        hudMpOitcAmmo = 1
        dashInvulnTicks = 90f
        pulseRingRadius = 0.06f
        postCallout("RESPAWNED ($hudMpLivesLeft LIVES LEFT) • +1 CHAMBER BULLET!")
      } else {
        hudRunEnded = true
      }
    }
    return true
  }

  fun triggerBaseDefenseRaid() {
    if (hudRunEnded) return
    if (hudBaseRaidActive) {
      postCallout("BASE CITADEL SIEGE ALREADY ACTIVE! (${hudBaseRaidSecLeft}s)")
      return
    }
    hudBaseRaidActive = true
    baseRaidTicksLeft = 900f
    hudBaseRaidSecLeft = 15
    hudBaseHp = hudBaseMaxHp
    playerX = (baseX - 0.14f).coerceIn(0.3f, ARENA_WORLD_SIZE - 0.3f)
    playerY = (baseY + 0.05f).coerceIn(0.3f, ARENA_WORLD_SIZE - 0.3f)
    camX = playerX - 0.5f
    camY = playerY - 0.5f
    val raiderCount = 6 + progression.playerBaseState.wallTier.coerceAtMost(8)
    for (i in 0 until raiderCount) {
      val ang = (i / raiderCount.toFloat()) * 2f * PI.toFloat()
      var rx = (baseX + cos(ang) * 0.72f).coerceIn(0.3f, ARENA_WORLD_SIZE - 0.3f)
      var ry = (baseY + sin(ang) * 0.72f).coerceIn(0.3f, ARENA_WORLD_SIZE - 0.3f)
      if ((rx - playerX) * (rx - playerX) + (ry - playerY) * (ry - playerY) < 0.50f * 0.50f) {
        val safe = findSafeSpawnCoords(0.55f, 0.90f, margin = 0.32f, preferredAngle = ang, avoidBuildings = true)
        rx = safe.first
        ry = safe.second
      }
      val raidRoundMult = 1.0f + (hudWave - 1L).coerceAtLeast(0L) * 0.40f + (hudWave * hudWave * 0.04f)
      val hp = ((18 + hudWave.toInt() * 5) * raidRoundMult).roundToInt().coerceAtLeast(18)
      val raidArmor = ((4 + hudWave.toInt() * 2) * (1.0f + (hudWave - 1L).coerceAtLeast(0L) * 0.15f)).roundToInt().coerceAtLeast(4)
      hostiles.add(
        ArenaHostile(
          x = rx,
          y = ry,
          hp = hp,
          maxHp = hp,
          speed = (0.0028f + hudWave * 0.00018f).coerceAtMost(0.0058f),
          isElite = i % 3 == 0,
          archetype = chooseArchetype(world.id, hudWave, i),
          armor = raidArmor,
          maxArmor = raidArmor,
        )
      )
    }
    postCallout("CITADEL SIEGE STARTED! DEFEND ${progression.playerBaseState.baseName.uppercase()}!")
  }

  fun triggerLethal() {
    if (hudRunEnded || lethalCd > 0f) return
    val eqState = progression.equipmentState("lethal")
    val eqEdition = progression.specialEdition("equipment:lethal")
    val eqTierMult = ProgressionCatalog.tierMultiplier(eqState.tier)
    val eqStarMult = StarRankMeta.forStars(eqState.starLevel).multiplier
    val levelBonus = eqState.level * 2
    val prestigeBonus = eqState.prestige * 5
    val variantId = eqState.variantId
    val varCdMult = if (variantId == "overclocked") 0.75f else 1.0f
    val varDmgMult = when (variantId) {
      "explosive" -> 1.35f
      "rock" -> 1.25f
      else -> 1.0f
    }
    val varRadiusMult = if (variantId == "sand") 1.30f else 1.0f
    val equippedIds = inGameLethalOverrideId?.let { listOf(it) }
      ?: progression.equippedLethalIds.ifEmpty { listOf(equippedLethalItem.id) }
    val baseCd = equippedLethalItem.cooldownSeconds * 60f * loadout.skillDashCdMult * varCdMult / eqEdition.speedOrHasteMult.coerceAtLeast(0.75f)
    lethalCd = baseCd
    pulseRingRadius = 0.05f

    val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L
    var totalDmg = 0
    val allEq = ProgressionCatalog.allEquipmentItems(progression.customEquipment)
    equippedIds.forEachIndexed { idx, itemId ->
      val spec = allEq.firstOrNull { it.id == itemId } ?: equippedLethalItem
      val spreadAngle = atan2(aimY, aimX) + (idx * 0.25f)
      val blastX = playerX + cos(spreadAngle) * 0.20f
      val blastY = playerY + sin(spreadAngle) * 0.20f
      val blastRadius = 0.22f * varRadiusMult
      val blastRadiusSq = blastRadius * blastRadius
      val lethalDmg = (((spec.baseDamageOrEffect / 30f).toInt() + levelBonus / 4 + prestigeBonus) * eqTierMult * eqStarMult * varDmgMult * eqEdition.damageMult).roundToInt().coerceAtLeast(2)
      totalDmg += lethalDmg

      val eqColor = if (eqEdition.id != "standard") Color(eqEdition.accentHex) else Color(spec.defaultColorHex)
      addArcIfAllowed(playerX, playerY, blastX, blastY, eqColor, 20f)
      for (i in 0 until 10) {
        val a = (i / 10f) * 2f * PI.toFloat()
        addSparkIfAllowed(blastX + cos(a) * 0.04f, blastY + sin(a) * 0.04f, eqColor, 25f)
      }

      val lethalDmgType = when (variantId) {
        "rock" -> ArenaDamageType.KINETIC
        "sand" -> ArenaDamageType.SAND
        "explosive" -> ArenaDamageType.THERMAL
        else -> when {
          spec.id.contains("thermite", ignoreCase = true) || spec.id.contains("frag", ignoreCase = true) || spec.id.contains("c4", ignoreCase = true) -> ArenaDamageType.THERMAL
          spec.id.contains("cryo", ignoreCase = true) -> ArenaDamageType.CRYO
          spec.id.contains("bio", ignoreCase = true) || spec.id.contains("toxic", ignoreCase = true) -> ArenaDamageType.BIO
          else -> ArenaDamageType.THERMAL
        }
      }
      val iter = hostiles.iterator()
      while (iter.hasNext()) {
        val h = iter.next()
        val dx = h.x - blastX
        val dy = h.y - blastY
        if (dx * dx + dy * dy <= blastRadiusSq) {
          applyDamageToHostile(h, lethalDmg, lethalDmgType)
          if (variantId == "rock") {
            h.hitStaggerTicks = maxOf(h.hitStaggerTicks, 45f)
          }
          addSparkIfAllowed(h.x, h.y, eqColor, 18f)
          if (h.hp <= 0) {
            iter.remove()
            onHostileDefeated(h, scoreMult)
          }
        }
      }
    }
    val edPrefix = if (eqEdition.id != "standard") "[${eqEdition.shortTag}] " else ""
    postCallout("${edPrefix}${equippedLethalItem.name.uppercase()} x${equippedIds.size} DETONATED! ($totalDmg DMG)")
  }

  fun triggerTactical() {
    if (hudRunEnded || tacticalCd > 0f) return
    val eqState = progression.equipmentState("tactical")
    val eqEdition = progression.specialEdition("equipment:tactical")
    val eqStarMult = StarRankMeta.forStars(eqState.starLevel).multiplier
    val varCdMult = if (eqState.variantId == "overclocked") 0.75f else 1.0f
    val equippedIds = inGameTacticalOverrideId?.let { listOf(it) }
      ?: progression.equippedTacticalIds.ifEmpty { listOf(equippedTacticalItem.id) }
    val baseCd = equippedTacticalItem.cooldownSeconds * 60f * loadout.skillDashCdMult * varCdMult / eqEdition.speedOrHasteMult.coerceAtLeast(0.75f)
    tacticalCd = baseCd
    var totalHeal = 0
    val allTacEq = ProgressionCatalog.allEquipmentItems(progression.customEquipment)
    equippedIds.forEach { itemId ->
      val spec = allTacEq.firstOrNull { it.id == itemId } ?: equippedTacticalItem
      totalHeal += (((spec.baseDamageOrEffect.toInt() + eqState.level * 2).coerceAtLeast(35)) * eqStarMult * eqEdition.shieldMult).roundToInt()
      if (spec.id == "tactical_emp" || spec.id == "tactical_decoy" || eqState.variantId == "sand" || eqState.variantId == "rock") {
        stasisTicks = maxOf(stasisTicks, 160f)
      }
    }
    hudShield = (hudShield + totalHeal).coerceAtMost(effectiveMaxShield())
    overdriveTicks = maxOf(overdriveTicks, 180f)
    pulseRingRadius = 0.04f
    val edPrefix = if (eqEdition.id != "standard") "[${eqEdition.shortTag}] " else ""
    postCallout("${edPrefix}${equippedTacticalItem.name.uppercase()} x${equippedIds.size}: +$totalHeal SHIELD")
  }

  fun triggerDash() {
    if (hudRunEnded || dashCd > 0f) return
    val baseDashCd = if (loadout.hasClawEdge) 40f else 50f
    val lowGrav = progression.levelCustom.lowGravityDash || matchRules.lowGravity
    val eventDashCdMult = if (hudActiveEventKind == ArenaDynamicEventKind.PLAYER_MOMENTUM) 0.65f else 1.0f
    dashCd = (if (lowGrav) baseDashCd * 0.6f else baseDashCd) * loadout.skillDashCdMult * eventDashCdMult
    dashInvulnTicks = if (lowGrav) 32f else 24f
    val dashDist = if (lowGrav) 0.22f else 0.16f
    val oldX = playerX
    val oldY = playerY
    // Crisp 45% initial evade snap (respecting outer/section border walls) + smooth decaying kinetic dash velocity
    val snapDist = dashDist * 0.45f
    movePlayerWithWalls(aimX * snapDist, aimY * snapDist)
    val impulse = dashDist * 0.135f
    dashVelX = aimX * impulse
    dashVelY = aimY * impulse
    addArcIfAllowed(oldX, oldY, playerX, playerY, accentColor, 14f)

    val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L
    val outfitId = progression.equippedOutfitId
    if (loadout.hasClawEdge) {
      val clawDmg = 2 + loadout.clawTier
      val iter = hostiles.iterator()
      while (iter.hasNext()) {
        val h = iter.next()
        val dx = h.x - playerX
        val dy = h.y - playerY
        if (dx * dx + dy * dy <= 0.17f * 0.17f) {
          applyDamageToHostile(h, clawDmg, ArenaDamageType.KINETIC)
          h.hitStaggerTicks = 10f
          addSparkIfAllowed(h.x, h.y, Color(0xFFFF5252), 18f)
          if (h.hp <= 0) {
            iter.remove()
            onHostileDefeated(h, scoreMult)
          }
        }
      }
    } else if (outfitId.startsWith("batman") || world.id == "gotham_arkham") {
      // Original Grapnel Concussion Shock
      for (i in 0 until hostiles.size) {
        val h = hostiles.getOrNull(i) ?: continue
        val dx = h.x - playerX
        val dy = h.y - playerY
        val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.01f)
        if (d <= 0.22f) {
          h.hitStaggerTicks = maxOf(h.hitStaggerTicks, 18f)
          h.knockVelX += (dx / d) * 0.008f
          h.knockVelY += (dy / d) * 0.008f
          addSparkIfAllowed(h.x, h.y, Color(0xFFFFD54F), 14f)
        }
      }
    } else if (outfitId.startsWith("spiderman") || world.id == "spiderverse_queens") {
      // Original Web-Snare Dodge
      for (i in 0 until hostiles.size) {
        val h = hostiles.getOrNull(i) ?: continue
        val dx = h.x - playerX
        val dy = h.y - playerY
        if (dx * dx + dy * dy <= 0.22f * 0.22f) {
          h.cryoSlowTicks = maxOf(h.cryoSlowTicks, 75f)
          addSparkIfAllowed(h.x, h.y, Color(0xFFE53935), 14f)
        }
      }
    } else if (outfitId.startsWith("cole") || world.id == "empire_city_infamous") {
      // Original Static Step
      var arcHits = 0
      for (i in 0 until hostiles.size) {
        if (arcHits >= 2) break
        val h = hostiles.getOrNull(i) ?: continue
        val dx = h.x - playerX
        val dy = h.y - playerY
        if (dx * dx + dy * dy <= 0.24f * 0.24f) {
          h.hp -= 1
          h.hitStaggerTicks = maxOf(h.hitStaggerTicks, 12f)
          addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFF00E5FF), 14f)
          arcHits++
        }
      }
    }
  }

  fun triggerSlide(dirX: Float? = null, dirY: Float? = null): Boolean {
    if (hudRunEnded || slideCd > 0f || hudInVehicle) return false
    val rawDx: Float
    val rawDy: Float
    if (dirX != null && dirY != null) {
      rawDx = dirX
      rawDy = dirY
    } else if ((joyDx * joyDx + joyDy * joyDy) > 0.01f) {
      if (hudCameraPerspective == CameraPerspective.TOP_DOWN) {
        rawDx = joyDx
        rawDy = joyDy
      } else {
        val effYaw = effectiveCameraYawRad()
        val fwdX = cos(effYaw)
        val fwdY = sin(effYaw)
        val rightX = -fwdY
        val rightY = fwdX
        rawDx = joyDx * rightX + (-joyDy) * fwdX
        rawDy = joyDx * rightY + (-joyDy) * fwdY
      }
    } else {
      rawDx = aimX
      rawDy = aimY
    }
    val dLen = sqrt(rawDx * rawDx + rawDy * rawDy).coerceAtLeast(0.001f)
    val nx = rawDx / dLen
    val ny = rawDy / dLen

    hudSliding = true
    hudSlideReady = false
    slideTicks = 28f
    slideCd = (46f * loadout.skillDashCdMult).coerceAtLeast(20f)
    dashInvulnTicks = maxOf(dashInvulnTicks, 18f)
    dashVelX = nx * 0.0195f
    dashVelY = ny * 0.0195f
    aimX = nx
    aimY = ny
    addSparkIfAllowed(playerX, playerY, Color(0xFF00E5FF), 14f)
    postCallout("TACTICAL SLIDE! (+45% SLIDE-SHOT DMG)")
    return true
  }

  fun triggerJump(): Boolean {
    if (hudInVehicle || hudRunEnded) return false
    if (isFlying) {
      return ascendFlight(0.16f)
    }
    val onGround = isGrounded || jumpOffsetZ <= 0.05f
    if (onGround) {
      val oldZ = playerZ
      val detachElevation = isOnRooftop || isOnSkyPlatform
      if (detachElevation) {
        isOnRooftop = false
        rooftopBuildingId = null
        isOnSkyPlatform = false
        skyPlatformId = null
      }
      isGrounded = false
      playerVelZ = if (isSpiritForm) 0.036f else 0.028f
      jumpOffsetZ = ((oldZ + 0.05f) - baseGroundZ).coerceAtLeast(0.05f)
      isGliding = false
      addSparkIfAllowed(playerX, playerY, if (isSpiritForm) Color(0xFF00E5FF) else Color(0xFFFFD54F), 12f)
      postCallout(if (isSpiritForm) "ASTRAL SPIRIT LEAP!" else "JUMP!")
      return true
    } else if (jumpOffsetZ > 0.08f) {
      if (!isGliding && playerVelZ < 0.01f) {
        isGliding = true
        playerVelZ = -0.0028f
        addSparkIfAllowed(playerX, playerY, Color(0xFF80D8FF), 10f)
        postCallout("GLIDER DEPLOYED!")
        return true
      } else if (isGliding) {
        isGliding = false
        postCallout("GLIDER STOWED")
        return true
      } else if (playerVelZ < 0f && (isSpiritForm || progression.gearMap[GearSlot.BOOTS.id] != null)) {
        playerVelZ = 0.025f
        addSparkIfAllowed(playerX, playerY, Color(0xFF00E5FF), 14f)
        postCallout("DOUBLE JUMP!")
        return true
      }
    }
    return false
  }

  fun setFlightVerticalAxis(input: Float) {
    flyVerticalInput = input.coerceIn(-1f, 1f)
  }

  fun ascendFlight(step: Float = 0.18f): Boolean {
    if (hudInVehicle || hudRunEnded) return false
    if (!isFlying) toggleFly()
    val maxFlightZ = if (isUnderground) -0.10f else 1.65f
    flyTargetZ = (flyTargetZ + step).coerceAtMost(maxFlightZ)
    jumpOffsetZ = (flyTargetZ - baseGroundZ).coerceAtLeast(0.16f)
    hudPlayerAltitude = (playerZ - (if (isUnderground) -0.65f else 0f)).coerceAtLeast(0f)
    return true
  }

  fun descendFlight(step: Float = 0.18f): Boolean {
    if (hudInVehicle || hudRunEnded || !isFlying) return false
    val currentZ = playerZ
    val floorZ = surfaceFloorBeneathPlayerZ(playerX, playerY, currentZ + 0.04f)
    val nextTarget = currentZ - step
    if (nextTarget <= floorZ + 0.04f) {
      return landFromFlight()
    }
    flyTargetZ = nextTarget
    jumpOffsetZ = (flyTargetZ - baseGroundZ).coerceAtLeast(0.02f)
    hudPlayerAltitude = (playerZ - (if (isUnderground) -0.65f else 0f)).coerceAtLeast(0f)
    return true
  }

  fun landFromFlight(): Boolean {
    val currentZ = playerZ
    isFlying = false
    isGliding = false
    flyVerticalInput = 0f
    playerVelZ = 0f
    isGrounded = true
    if (!isUnderground) {
      val sky = if (currentZ >= 0.78f) isCoordOnSkyPlatform(playerX, playerY) else null
      val roof = if (sky == null && currentZ >= 0.24f) isCoordOnRooftop(playerX, playerY) else null
      if (sky != null) {
        isOnSkyPlatform = true
        skyPlatformId = sky.id
        isOnRooftop = false
        rooftopBuildingId = null
        ensureLayerGarrisonSpawned(0.95f)
        postCallout("LANDED ON ${sky.name.uppercase()}!")
      } else if (roof != null) {
        isOnRooftop = true
        rooftopBuildingId = roof.id
        isOnSkyPlatform = false
        skyPlatformId = null
        postCallout("LANDED ON ${roof.name.uppercase()} ROOFTOP!")
      } else {
        isOnSkyPlatform = false
        skyPlatformId = null
        isOnRooftop = false
        rooftopBuildingId = null
        postCallout("LANDED SAFELY")
      }
    } else {
      postCallout("LANDED IN UNDERGROUND VAULT")
    }
    jumpOffsetZ = 0f
    flyTargetZ = playerZ
    addSparkIfAllowed(playerX, playerY, Color(0xFFB0BEC5), 10f)
    hudFlying = false
    hudGliding = false
    hudJumping = false
    hudPlayerAltitude = (playerZ - (if (isUnderground) -0.65f else 0f)).coerceAtLeast(0f)
    return true
  }

  fun toggleFly(): Boolean {
    if (hudInVehicle || hudRunEnded) return false
    if (!isFlying) {
      val oldZ = playerZ
      val minSurfaceZ = if (isUnderground) -0.65f else terrainElevationAt(playerX, playerY)
      isFlying = true
      isGliding = false
      isGrounded = false
      isOnSkyPlatform = false
      skyPlatformId = null
      isOnRooftop = false
      rooftopBuildingId = null
      hudInsideBuildingId = null
      playerVelZ = 0f
      val maxFlightZ = if (isUnderground) -0.10f else 1.65f
      val takeoffBoost = if (isUnderground) 0.24f else 0.48f
      val initialTarget = maxOf(oldZ + 0.26f, minSurfaceZ + takeoffBoost).coerceIn(minSurfaceZ + 0.16f, maxFlightZ)
      flyTargetZ = initialTarget
      flyVerticalInput = 0f
      jumpOffsetZ = (initialTarget - baseGroundZ).coerceAtLeast(0.16f)
      addSparkIfAllowed(playerX, playerY, Color(0xFFFFD54F), 16f)
      spiritWaveRadius = 0.06f
      pulseRingRadius = 0.06f
      postCallout(if (isUnderground) "SUBTERRANEAN FLIGHT ENGAGED!" else "FREE FLIGHT ENGAGED — HOLD UP/DOWN TO FLY!")
    } else {
      val currentZ = playerZ
      val floorZ = surfaceFloorBeneathPlayerZ(playerX, playerY, currentZ + 0.06f)
      if (currentZ - floorZ <= 0.10f) {
        landFromFlight()
      } else {
        isFlying = false
        flyVerticalInput = 0f
        isGliding = true
        jumpOffsetZ = (currentZ - baseGroundZ).coerceAtLeast(0.08f)
        playerVelZ = -0.0028f
        postCallout("FLIGHT DISENGAGED • GLIDING")
      }
    }
    hudFlying = isFlying
    hudGliding = isGliding
    hudJumping = !isGrounded
    hudPlayerAltitude = (playerZ - (if (isUnderground) -0.65f else 0f)).coerceAtLeast(0f)
    return isFlying
  }

  fun toggleGlide(): Boolean {
    if (hudInVehicle || hudRunEnded) return false
    if (isFlying) {
      val currentZ = playerZ
      isFlying = false
      flyVerticalInput = 0f
      isGliding = true
      jumpOffsetZ = (currentZ - baseGroundZ).coerceAtLeast(0.08f)
      playerVelZ = -0.0028f
      postCallout("GLIDER DEPLOYED FROM FLIGHT!")
      return true
    }
    val airborne = !isGrounded || jumpOffsetZ > 0.05f
    if (!airborne) {
      val oldZ = playerZ
      isOnSkyPlatform = false
      skyPlatformId = null
      isOnRooftop = false
      rooftopBuildingId = null
      isGrounded = false
      playerVelZ = 0.022f
      jumpOffsetZ = ((oldZ + 0.12f) - baseGroundZ).coerceAtLeast(0.12f)
      isGliding = true
      addSparkIfAllowed(playerX, playerY, Color(0xFF80D8FF), 12f)
      postCallout("LAUNCH GLIDE!")
      return true
    }
    isGliding = !isGliding
    if (isGliding) {
      playerVelZ = -0.0028f
      addSparkIfAllowed(playerX, playerY, Color(0xFF80D8FF), 10f)
      postCallout("GLIDER DEPLOYED!")
    } else {
      postCallout("GLIDER STOWED")
    }
    return isGliding
  }

  fun triggerSpiritForm(): Boolean {
    if (hudRunEnded) return false
    if (isSpiritForm) {
      isSpiritForm = false
      spiritFormTicks = 0f
      postCallout("SPIRIT FORM ENDED")
      return false
    }
    if (spiritFormCd > 0f) {
      postCallout("SPIRIT FORM COOLDOWN (${(spiritFormCd / 60f).toInt() + 1}s)")
      return false
    }
    isSpiritForm = true
    spiritFormTicks = 720f
    spiritPhaseTicks = 60f
    spiritFormCd = 900f
    hudShield = (hudShield + 45).coerceAtMost(effectiveMaxShield())
    manaCurrent = (manaCurrent + 35).coerceAtMost(manaMax)
    hudMana = manaCurrent
    spiritWaveRadius = 0.08f
    pulseRingRadius = 0.06f
    addSparkIfAllowed(playerX, playerY, Color(0xFFE040FB), 24f)
    postCallout("ASTRAL SPIRIT FORM AWAKENED! (+50% SPD, PHASING, DR)")
    return true
  }

  fun triggerSpiritStrike(): Boolean {
    if (hudRunEnded) return false
    if (spiritStrikeCd > 0f) {
      postCallout("SPIRIT STRIKE READYING...")
      return false
    }
    spiritStrikeCd = 40f
    val aimLen = sqrt(aimX * aimX + aimY * aimY).coerceAtLeast(0.001f)
    val dirX = aimX / aimLen
    val dirY = aimY / aimLen
    val strikeDmg = (loadout.meleeSpec.baseDamage * 3.2f * if (isSpiritForm) 1.6f else 1.0f).roundToInt().coerceAtLeast(25)

    spiritWaveRadius = 0.06f
    addSparkIfAllowed(playerX, playerY, Color(0xFFE040FB), 16f)

    var hitCount = 0
    val strikeRadiusSq = 1.35f * 1.35f
    val hostilesSnapshot = hostiles.toList()
    val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L
    for (h in hostilesSnapshot) {
      if (!isOnCurrentLayer(h.elevationZ)) continue
      val hdx = h.x - playerX
      val hdy = h.y - playerY
      val distSq = hdx * hdx + hdy * hdy
      if (distSq <= strikeRadiusSq) {
        val dot = (hdx * dirX + hdy * dirY)
        if (dot > -0.2f) {
          hitCount++
          h.hitStaggerTicks = 12f
          addSparkIfAllowed(h.x, h.y, Color(0xFF00E5FF), 14f)
          applyDamageToHostile(h, strikeDmg, ArenaDamageType.VOID)
          if (h.hp <= 0) {
            onHostileDefeated(h, scoreMult)
          }
        }
      }
    }
    if (hitCount > 0) {
      hudShield = (hudShield + hitCount * 6).coerceAtMost(effectiveMaxShield())
      hudScore += hitCount * 120L
      postCallout("SPIRIT STRIKE: $hitCount CLEAVED! (+${hitCount * 6} SHIELD)")
    } else {
      postCallout("SPIRIT STRIKE CLEAVE!")
    }
    return true
  }

  fun triggerSpiritPhaseDash(): Boolean {
    if (hudRunEnded) return false
    val aimLen = sqrt(aimX * aimX + aimY * aimY).coerceAtLeast(0.001f)
    val dirX = aimX / aimLen
    val dirY = aimY / aimLen
    val phaseDist = 1.15f
    val targetX = (playerX + dirX * phaseDist).coerceIn(ARENA_MIN_X + 0.3f, ARENA_MAX_X - 0.3f)
    val targetY = (playerY + dirY * phaseDist).coerceIn(ARENA_MIN_Y + 0.3f, ARENA_MAX_Y - 0.3f)

    addArcIfAllowed(playerX, playerY, targetX, targetY, Color(0xFF00E5FF), 22f)
    spiritWaveRadius = 0.06f

    playerX = targetX
    playerY = targetY
    spiritPhaseTicks = 45f
    dashInvulnTicks = 45f
    dashCd = 35f

    pulseRingRadius = 0.06f
    addSparkIfAllowed(targetX, targetY, Color(0xFFE040FB), 18f)

    val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L
    for (h in hostiles) {
      if (!isOnCurrentLayer(h.elevationZ)) continue
      val hdx = h.x - targetX
      val hdy = h.y - targetY
      val dSq = hdx * hdx + hdy * hdy
      if (dSq <= 0.85f * 0.85f) {
        val d = sqrt(dSq).coerceAtLeast(0.01f)
        h.x = (h.x + (hdx / d) * 0.35f).coerceIn(0.2f, ARENA_WORLD_SIZE - 0.2f)
        h.y = (h.y + (hdy / d) * 0.35f).coerceIn(0.2f, ARENA_WORLD_SIZE - 0.2f)
        applyDamageToHostile(h, 15, ArenaDamageType.VOID)
        if (h.hp <= 0) onHostileDefeated(h, scoreMult)
      }
    }
    postCallout("SPIRIT PHASE BLINK!")
    return true
  }

  fun handleScreenTapObject(kind: String, id: String, wx: Float, wy: Float): Boolean {
    if (hudRunEnded) return false
    when (kind) {
      "sky_ladder" -> {
        val sl = skyLadders.firstOrNull { it.id == id }
        if (sl != null) {
          val dx = playerX - sl.x
          val dy = playerY - sl.y
          if (dx * dx + dy * dy <= 0.95f * 0.95f) {
            isClimbing = true
            climbAnimTicks = 65f
            if (isOnSkyPlatform) {
              isOnSkyPlatform = false
              skyPlatformId = null
              postCallout("DESCENDED SKY LADDER TO STREET LEVEL")
            } else {
              isOnSkyPlatform = true
              isOnRooftop = false
              rooftopBuildingId = null
              hudInsideBuildingId = null
              val plat = snapOntoNearestSkyPlatform(sl.x, sl.y)
              skyPlatformId = plat?.id
              postCallout("CLIMBED SKY LADDER TO HIGH-ALTITUDE SKY PLATFORM NETWORK!")
            }
            return true
          }
          postCallout("MOVE CLOSER TO ${sl.name.uppercase()} TO CLIMB")
          return true
        }
      }
      "sky_radar" -> {
        if (isOnSkyPlatform) return interactNearestWorldObject()
      }
      "rooftop_down" -> {
        if (isOnRooftop) {
          isClimbing = true
          climbAnimTicks = 45f
          isOnRooftop = false
          rooftopBuildingId = null
          postCallout("CLIMBED DOWN LADDER TO STREET LEVEL")
          return true
        }
      }
      "ladder" -> {
        val b = buildings.firstOrNull { it.id == id }
        if (b != null) {
          val ladderWx = b.x + b.width * 0.84f
          val frontY = b.y + b.height + 0.04f
          val backY = b.y - 0.04f
          val dx = playerX - ladderWx
          val dSq = minOf(dx * dx + (playerY - frontY) * (playerY - frontY), dx * dx + (playerY - backY) * (playerY - backY))
          if (dSq <= 0.70f * 0.70f) {
            isClimbing = true
            climbAnimTicks = 55f
            isOnRooftop = true
            rooftopBuildingId = b.id
            playerX = playerX.coerceIn(b.x + 0.16f, b.x + b.width - 0.14f)
            playerY = playerY.coerceIn(b.y + 0.14f, b.y + b.height - 0.14f)
            camX = playerX - 0.5f
            camY = playerY - 0.5f
            postCallout("CLIMBED LADDER TO ROOFTOP: ${b.name.uppercase()} (VANTAGE POINT)")
            return true
          }
          postCallout("MOVE CLOSER TO ${b.name.uppercase()} LADDER TO CLIMB")
          return true
        }
      }
      "building" -> {
        val b = buildings.firstOrNull { it.id == id }
        if (b != null) {
          val cx = (b.x + b.width * 0.5f)
          val cy = (b.y + b.height * 0.5f)
          val inRange = playerX in (b.x - 0.45f)..(b.x + b.width + 0.45f) && playerY in (b.y - 0.45f)..(b.y + b.height + 0.45f)
          if (inRange) {
            if (!b.explored && playerY < b.y + b.height - 0.02f) {
              b.breachProgress = (b.breachProgress + 0.45f).coerceAtMost(1f)
              pulseRingRadius = 0.04f
              if (b.breachProgress >= 1f) completeBuildingBreach(b)
              else postCallout("BREACHING ${b.name.uppercase()}: ${(b.breachProgress * 100f).toInt()}%")
            } else {
              playerX = cx
              playerY = b.y + b.height * 0.58f
              camX = playerX - 0.5f
              camY = playerY - 0.5f
              hudInsideBuildingId = b.id
              postCallout("ENTERED INTERIOR: ${b.name.uppercase()}!")
            }
            return true
          }
        }
      }
      "underground" -> {
        val ug = undergroundPortals.firstOrNull { it.id == id }
        if (ug != null) {
          val reach = ug.triggerRadius + if (isUnderground) 0.65f else 0.45f
          if ((playerX - ug.x) * (playerX - ug.x) + (playerY - ug.y) * (playerY - ug.y) <= reach * reach) {
            isClimbing = true
            climbAnimTicks = 45f
            isUnderground = !isUnderground
            hudInsideBuildingId = null
            postCallout(if (isUnderground) "ENTERED UNDERGROUND VIA ${ug.name.uppercase()}" else "EXITED UNDERGROUND VIA ${ug.name.uppercase()}")
            return true
          }
        }
      }
      "ug_mainframe", "ug_conduit" -> {
        if (isUnderground) return interactNearestWorldObject()
      }
      "zipline" -> {
        val z = zipLines.firstOrNull { it.id == id }
        if (z != null) {
          val d1 = (z.x1 - playerX) * (z.x1 - playerX) + (z.y1 - playerY) * (z.y1 - playerY)
          val d2 = (z.x2 - playerX) * (z.x2 - playerX) + (z.y2 - playerY) * (z.y2 - playerY)
          if (minOf(d1, d2) <= 0.55f * 0.55f) {
            activeZipLine = z
            activeZipReverse = d2 < d1
            zipProgress = 0f
            hudOnZipline = true
            dashInvulnTicks = maxOf(dashInvulnTicks, 45f)
            postCallout("RIDING ${z.label.uppercase()}!")
            return true
          }
        }
      }
      "portal" -> {
        val por = portals.firstOrNull { it.id == id }
        if (por != null && (por.x - playerX) * (por.x - playerX) + (por.y - playerY) * (por.y - playerY) <= 0.55f * 0.55f) {
          if (teleportCooldownTicks <= 0f) {
            triggerPadTransfer(por.x, por.y, por.destX, por.destY, "RIFT PORTAL: ${por.label.uppercase()}", por.accentColor)
          } else {
            postCallout("PORTAL RECHARGING (${(teleportCooldownTicks / 60f).toInt() + 1}s)")
          }
          return true
        }
      }
      "teleporter" -> {
        val tp = teleporters.firstOrNull { it.id == id }
        if (tp != null && (tp.x - playerX) * (tp.x - playerX) + (tp.y - playerY) * (tp.y - playerY) <= 0.55f * 0.55f) {
          if (teleportCooldownTicks <= 0f) {
            triggerPadTransfer(tp.x, tp.y, tp.destX, tp.destY, "TELEPORTER: ${tp.label.uppercase()}", tp.accentColor)
          } else {
            postCallout("TELEPORTER RECHARGING (${(teleportCooldownTicks / 60f).toInt() + 1}s)")
          }
          return true
        }
      }
      "station" -> {
        val st = worldStations.firstOrNull { it.id == id }
        if (st != null && (st.x - playerX) * (st.x - playerX) + (st.y - playerY) * (st.y - playerY) <= 0.55f * 0.55f) {
          activateWorldStation(st)
          return true
        }
      }
      "crate" -> {
        val crate = lootCrates.firstOrNull { it.id == id && !it.opened }
        if (crate != null && (crate.x - playerX) * (crate.x - playerX) + (crate.y - playerY) * (crate.y - playerY) <= 0.48f * 0.48f) {
          openLootCrate(crate)
          return true
        }
      }
      "cat" -> {
        val cat = catEasterEggs.firstOrNull { it.id == id && !it.found }
        if (cat != null && (cat.x - playerX) * (cat.x - playerX) + (cat.y - playerY) * (cat.y - playerY) <= 0.46f * 0.46f) {
          discoverCat(cat)
          return true
        }
      }
      "dog" -> {
        val dog = dogEasterEggs.firstOrNull { it.id == id && !it.found }
        if (dog != null && (dog.x - playerX) * (dog.x - playerX) + (dog.y - playerY) * (dog.y - playerY) <= 0.46f * 0.46f) {
          discoverDog(dog)
          return true
        }
      }
      "egg" -> {
        val egg = drawingEasterEggs.firstOrNull { it.id == id && !it.found }
        if (egg != null && (egg.x - playerX) * (egg.x - playerX) + (egg.y - playerY) * (egg.y - playerY) <= 0.46f * 0.46f) {
          discoverDrawingEasterEgg(egg)
          return true
        }
      }
      "camp" -> {
        val camp = restCamps.firstOrNull { it.id == id }
        if (camp != null && (camp.x - playerX) * (camp.x - playerX) + (camp.y - playerY) * (camp.y - playerY) <= (camp.radius + 0.30f) * (camp.radius + 0.30f)) {
          hudShield = (hudShield + 60).coerceAtMost(loadout.maxShield)
          stasisTicks = maxOf(stasisTicks, 150f)
          postCallout("RESTING AT ${camp.name.uppercase()}: +60 SHIELD & HORDE CALMED")
          return true
        }
      }
      "transit" -> {
        val tu = transitUnits.firstOrNull { it.id == id }
        if (tu != null && (tu.currentX() - playerX) * (tu.currentX() - playerX) + (tu.currentY() - playerY) * (tu.currentY() - playerY) <= 0.55f * 0.55f) {
          ridingTransitUnit = tu
          activeZipLine = null
          hudOnZipline = false
          hudInVehicle = false
          playerX = tu.currentX()
          playerY = tu.currentY()
          postCallout("BOARDED ${tu.name.uppercase()}!")
          return true
        }
      }
      "parked_vehicle" -> {
        val pv = worldParkedVehicles.firstOrNull { it.id == id }
        if (pv != null && (pv.x - playerX) * (pv.x - playerX) + (pv.y - playerY) * (pv.y - playerY) <= 0.55f * 0.55f) {
          return swapIntoParkedVehicle(pv)
        }
      }
      "trap" -> {
        val trap = traps.firstOrNull { it.id == id }
        if (trap != null && (trap.x - playerX) * (trap.x - playerX) + (trap.y - playerY) * (trap.y - playerY) <= 0.48f * 0.48f) {
          activateSingleTrap(trap)
          return true
        }
      }
      "prop" -> {
        val prop = structureProps.firstOrNull { it.id == id }
        if (prop != null && (prop.x - playerX) * (prop.x - playerX) + (prop.y - playerY) * (prop.y - playerY) <= 0.52f * 0.52f) {
          activateStructureProp(prop)
          return true
        }
      }
    }
    return handleWorldTap(wx, wy)
  }

  fun handleWorldTap(wx: Float, wy: Float): Boolean {
    if (hudRunEnded) return false
    // 1. Pet a tapped active Healing Cat Companion for a Mega-Heal Burst!
    for (ci in 0 until activeHealingCats.size) {
      val cat = activeHealingCats.getOrNull(ci) ?: continue
      val dx = cat.x - wx
      val dy = cat.y - wy
      if (dx * dx + dy * dy <= 0.18f * 0.18f) {
        val catLv = progression.catCompanionLevel(cat.spec.id)
        val plushBonus = 1f + (progression.stuffedTotals().bonusHealPct / 100f)
        val healAmt = ((cat.spec.baseHealPerPulse * 2 + catLv * 8) * plushBonus).roundToInt().coerceAtLeast(35)
        hudShield = (hudShield + healAmt).coerceAtMost(effectiveMaxShield())
        if (hudArmorPlates < hudMaxArmorPlates) hudArmorPlates++
        playerBurnTicks = 0f
        playerCryoSlowTicks = 0f
        hudHealingDone += healAmt
        cat.totalHealed += healAmt
        catHealingDoneMap[cat.spec.id] = cat.totalHealed
        cat.pulseAnimTicks = 32f
        spiritWaveRadius = 0.06f
        addArcIfAllowed(cat.x, cat.y, playerX, playerY, Color(cat.spec.accentHex), 22f)
        val voiceSlot = when (cat.spec.id) {
          "cat_tom_tabby" -> "comp_tom"
          "cat_tom_twin" -> "comp_tom_twin"
          "cat_zeena_orange", "cat_zeena_tabby" -> "comp_zeena"
          "cat_felix_tuxedo" -> "comp_felix"
          "cat_jeffery_bobtail" -> "comp_jeffery"
          else -> "comp_ghost"
        }
        emitVoiceCue(voiceSlot)
        postCallout("PETTED ${cat.spec.name.uppercase()}! +$healAmt MEGA-HEAL + PLATE")
        return true
      }
    }

    // 1b. Pet a tapped active Guardian Dog Companion (Rocxie or Trixie)!
    for (di in 0 until activeDogCompanions.size) {
      val dog = activeDogCompanions.getOrNull(di) ?: continue
      val dx = dog.x - wx
      val dy = dog.y - wy
      if (dx * dx + dy * dy <= 0.20f * 0.20f) {
        val dogLv = progression.dogCompanionLevel(dog.spec.id)
        dog.barkAnimTicks = 32f
        if (dog.spec.id == "dog_rocxie") {
          val shieldBonus = (dog.spec.baseBarkShieldBoost * 2 + dogLv * 6).coerceAtLeast(40)
          hudShield = (hudShield + shieldBonus).coerceAtMost(effectiveMaxShield())
          if (hudArmorPlates < hudMaxArmorPlates) hudArmorPlates++
          dog.totalShieldProtected += shieldBonus
          dogShieldDoneMap[dog.spec.id] = dog.totalShieldProtected
          addSparkIfAllowed(dog.x, dog.y, Color(dog.spec.accentHex), 20f)
          emitVoiceCue("comp_rocxie")
          postCallout("PETTED ROCXIE! GUARDIAN BARK +$shieldBonus SHIELD & ARMOR PLATE!")
        } else {
          val biteDmg = (dog.spec.baseDamagePerAttack * 2L + dogLv * 12L).coerceAtLeast(65L)
          hudScore += 40L
          dog.totalDamageDealt += biteDmg
          dogDamageDoneMap[dog.spec.id] = dog.totalDamageDealt
          for (c in collectibles.toList()) {
            val cdx = c.x - playerX
            val cdy = c.y - playerY
            if (cdx * cdx + cdy * cdy <= 0.70f * 0.70f) {
              c.x = playerX + (c.x - playerX) * 0.25f
              c.y = playerY + (c.y - playerY) * 0.25f
            }
          }
          addArcIfAllowed(dog.x, dog.y, playerX, playerY, Color(dog.spec.accentHex), 22f)
          emitVoiceCue("comp_trixie")
          postCallout("PETTED TRIXIE! SHADOW SURGE + SCAVENGER VACUUM PULL!")
        }
        return true
      }
    }

    // 2. Tap near parked/driven Vehicle or Transit -> Board or Exit
    if (ridingTransitUnit != null) {
      val tu = ridingTransitUnit!!
      if ((tu.currentX() - wx) * (tu.currentX() - wx) + (tu.currentY() - wy) * (tu.currentY() - wy) <= 0.30f * 0.30f) {
        return toggleOrCallVehicle()
      }
    }
    for (ti in 0 until transitUnits.size) {
      val tu = transitUnits.getOrNull(ti) ?: continue
      if ((tu.currentX() - wx) * (tu.currentX() - wx) + (tu.currentY() - wy) * (tu.currentY() - wy) <= 0.26f * 0.26f &&
        (tu.currentX() - playerX) * (tu.currentX() - playerX) + (tu.currentY() - playerY) * (tu.currentY() - playerY) <= 0.45f * 0.45f
      ) {
        return handleScreenTapObject("transit", tu.id, wx, wy)
      }
    }
    for (pi in 0 until worldParkedVehicles.size) {
      val pv = worldParkedVehicles.getOrNull(pi) ?: continue
      if ((pv.x - wx) * (pv.x - wx) + (pv.y - wy) * (pv.y - wy) <= 0.26f * 0.26f &&
        (pv.x - playerX) * (pv.x - playerX) + (pv.y - playerY) * (pv.y - playerY) <= 0.45f * 0.45f
      ) {
        return swapIntoParkedVehicle(pv)
      }
    }
    if (activeVehicleSpec != null) {
      val tvDx = vehicleX - wx
      val tvDy = vehicleY - wy
      val pvDx = vehicleX - playerX
      val pvDy = vehicleY - playerY
      if (tvDx * tvDx + tvDy * tvDy <= 0.26f * 0.26f && pvDx * pvDx + pvDy * pvDy <= 0.45f * 0.45f) {
        return toggleOrCallVehicle()
      }
    }

    // 3. Tap directly on an interactive crate, station, easter egg, zipline, portal, building/ladder, underground portal, trap, or prop
    if (isUnderground) {
      for (ui in 0 until undergroundPortals.size) {
        val ug = undergroundPortals.getOrNull(ui) ?: continue
        val tapRad = ug.triggerRadius + 0.45f
        if ((ug.x - wx) * (ug.x - wx) + (ug.y - wy) * (ug.y - wy) <= tapRad * tapRad &&
          (ug.x - playerX) * (ug.x - playerX) + (ug.y - playerY) * (ug.y - playerY) <= (tapRad + 0.35f) * (tapRad + 0.35f)
        ) {
          return handleScreenTapObject("underground", ug.id, wx, wy)
        }
      }
      if ((wx - 12.0f) * (wx - 12.0f) + (wy - 12.0f) * (wy - 12.0f) <= 0.65f * 0.65f) {
        return handleScreenTapObject("ug_mainframe", "ug_mainframe", wx, wy)
      }
      if (kotlin.math.abs(wx - 12.0f) <= 1.5f && (kotlin.math.abs(wy - 6.0f) <= 0.8f || kotlin.math.abs(wy - 18.0f) <= 0.8f)) {
        return handleScreenTapObject("ug_conduit", "ug_conduit", wx, wy)
      }
      return false
    }
    for (li in 0 until lootCrates.size) {
      val crate = lootCrates.getOrNull(li) ?: continue
      if (!crate.opened && (crate.x - wx) * (crate.x - wx) + (crate.y - wy) * (crate.y - wy) <= 0.24f * 0.24f &&
        (crate.x - playerX) * (crate.x - playerX) + (crate.y - playerY) * (crate.y - playerY) <= 0.44f * 0.44f
      ) {
        openLootCrate(crate)
        return true
      }
    }
    for (ci in 0 until catEasterEggs.size) {
      val egg = catEasterEggs.getOrNull(ci) ?: continue
      if (!egg.found && (egg.x - wx) * (egg.x - wx) + (egg.y - wy) * (egg.y - wy) <= 0.24f * 0.24f &&
        (egg.x - playerX) * (egg.x - playerX) + (egg.y - playerY) * (egg.y - playerY) <= 0.44f * 0.44f
      ) {
        discoverCat(egg)
        return true
      }
    }
    for (di in 0 until dogEasterEggs.size) {
      val egg = dogEasterEggs.getOrNull(di) ?: continue
      if (!egg.found && (egg.x - wx) * (egg.x - wx) + (egg.y - wy) * (egg.y - wy) <= 0.24f * 0.24f &&
        (egg.x - playerX) * (egg.x - playerX) + (egg.y - playerY) * (egg.y - playerY) <= 0.44f * 0.44f
      ) {
        discoverDog(egg)
        return true
      }
    }
    for (ei in 0 until drawingEasterEggs.size) {
      val egg = drawingEasterEggs.getOrNull(ei) ?: continue
      if (!egg.found && (egg.x - wx) * (egg.x - wx) + (egg.y - wy) * (egg.y - wy) <= 0.24f * 0.24f &&
        (egg.x - playerX) * (egg.x - playerX) + (egg.y - playerY) * (egg.y - playerY) <= 0.44f * 0.44f
      ) {
        discoverDrawingEasterEgg(egg)
        return true
      }
    }
    for (si in 0 until worldStations.size) {
      val st = worldStations.getOrNull(si) ?: continue
      if ((st.x - wx) * (st.x - wx) + (st.y - wy) * (st.y - wy) <= 0.26f * 0.26f &&
        (st.x - playerX) * (st.x - playerX) + (st.y - playerY) * (st.y - playerY) <= 0.48f * 0.48f
      ) {
        activateWorldStation(st)
        return true
      }
    }
    for (zi in 0 until zipLines.size) {
      val z = zipLines.getOrNull(zi) ?: continue
      val tapStart = (z.x1 - wx) * (z.x1 - wx) + (z.y1 - wy) * (z.y1 - wy) <= 0.28f * 0.28f
      val tapEnd = (z.x2 - wx) * (z.x2 - wx) + (z.y2 - wy) * (z.y2 - wy) <= 0.28f * 0.28f
      if ((tapStart || tapEnd) &&
        minOf(
          (z.x1 - playerX) * (z.x1 - playerX) + (z.y1 - playerY) * (z.y1 - playerY),
          (z.x2 - playerX) * (z.x2 - playerX) + (z.y2 - playerY) * (z.y2 - playerY),
        ) <= 0.48f * 0.48f
      ) {
        return handleScreenTapObject("zipline", z.id, wx, wy)
      }
    }
    for (pi in 0 until portals.size) {
      val por = portals.getOrNull(pi) ?: continue
      if ((por.x - wx) * (por.x - wx) + (por.y - wy) * (por.y - wy) <= 0.26f * 0.26f &&
        (por.x - playerX) * (por.x - playerX) + (por.y - playerY) * (por.y - playerY) <= 0.48f * 0.48f
      ) {
        return handleScreenTapObject("portal", por.id, wx, wy)
      }
    }
    for (ti in 0 until teleporters.size) {
      val tp = teleporters.getOrNull(ti) ?: continue
      if ((tp.x - wx) * (tp.x - wx) + (tp.y - wy) * (tp.y - wy) <= 0.26f * 0.26f &&
        (tp.x - playerX) * (tp.x - playerX) + (tp.y - playerY) * (tp.y - playerY) <= 0.48f * 0.48f
      ) {
        return handleScreenTapObject("teleporter", tp.id, wx, wy)
      }
    }
    for (si in 0 until skyLadders.size) {
      val sl = skyLadders.getOrNull(si) ?: continue
      val tapped = (wx - sl.x) * (wx - sl.x) + (wy - sl.y) * (wy - sl.y) <= 0.55f * 0.55f
      val reachable = (playerX - sl.x) * (playerX - sl.x) + (playerY - sl.y) * (playerY - sl.y) <= 0.95f * 0.95f
      if (tapped && reachable) {
        return handleScreenTapObject("sky_ladder", sl.id, wx, wy)
      }
    }
    for (bi in 0 until buildings.size) {
      val b = buildings.getOrNull(bi) ?: continue
      val ladderWx = b.x + b.width * 0.84f
      val frontLadderWy = b.y + b.height + 0.04f
      val backLadderWy = b.y - 0.04f
      val tappedLadder = (wx - ladderWx) * (wx - ladderWx) + minOf(
        (wy - frontLadderWy) * (wy - frontLadderWy),
        (wy - backLadderWy) * (wy - backLadderWy),
      ) <= 0.34f * 0.34f
      if (tappedLadder &&
        (playerX - ladderWx) * (playerX - ladderWx) + minOf(
          (playerY - frontLadderWy) * (playerY - frontLadderWy),
          (playerY - backLadderWy) * (playerY - backLadderWy),
        ) <= 0.68f * 0.68f
      ) {
        return handleScreenTapObject("ladder", b.id, wx, wy)
      }
      if (wx in (b.x - 0.14f)..(b.x + b.width + 0.14f) && wy in (b.y - 0.14f)..(b.y + b.height + 0.24f) &&
        playerX in (b.x - 0.34f)..(b.x + b.width + 0.34f) && playerY in (b.y - 0.34f)..(b.y + b.height + 0.36f)
      ) {
        return if (isOnRooftop && rooftopBuildingId == b.id) {
          handleScreenTapObject("rooftop_down", b.id, wx, wy)
        } else {
          handleScreenTapObject("building", b.id, wx, wy)
        }
      }
    }
    for (ui in 0 until undergroundPortals.size) {
      val ug = undergroundPortals.getOrNull(ui) ?: continue
      val tapRad = ug.triggerRadius + 0.30f
      if ((ug.x - wx) * (ug.x - wx) + (ug.y - wy) * (ug.y - wy) <= tapRad * tapRad &&
        (ug.x - playerX) * (ug.x - playerX) + (ug.y - playerY) * (ug.y - playerY) <= (tapRad + 0.30f) * (tapRad + 0.30f)
      ) {
        return handleScreenTapObject("underground", ug.id, wx, wy)
      }
    }
    for (ri in 0 until restCamps.size) {
      val camp = restCamps.getOrNull(ri) ?: continue
      if ((camp.x - wx) * (camp.x - wx) + (camp.y - wy) * (camp.y - wy) <= camp.radius * camp.radius &&
        (camp.x - playerX) * (camp.x - playerX) + (camp.y - playerY) * (camp.y - playerY) <= (camp.radius + 0.25f) * (camp.radius + 0.25f)
      ) {
        return handleScreenTapObject("camp", camp.id, wx, wy)
      }
    }
    for (ti in 0 until traps.size) {
      val trap = traps.getOrNull(ti) ?: continue
      if (trap.cooldownTicks <= 0f &&
        (trap.x - wx) * (trap.x - wx) + (trap.y - wy) * (trap.y - wy) <= 0.22f * 0.22f &&
        (trap.x - playerX) * (trap.x - playerX) + (trap.y - playerY) * (trap.y - playerY) <= 0.42f * 0.42f
      ) {
        activateSingleTrap(trap)
        return true
      }
    }
    for (pi in 0 until structureProps.size) {
      val prop = structureProps.getOrNull(pi) ?: continue
      if (prop.interactCdTicks <= 0f &&
        (prop.x - wx) * (prop.x - wx) + (prop.y - wy) * (prop.y - wy) <= 0.24f * 0.24f &&
        (prop.x - playerX) * (prop.x - playerX) + (prop.y - playerY) * (prop.y - playerY) <= 0.45f * 0.45f
      ) {
        activateStructureProp(prop)
        return true
      }
    }

    // 4. Tap directly on Player -> context interact or fire
    if ((playerX - wx) * (playerX - wx) + (playerY - wy) * (playerY - wy) <= 0.16f * 0.16f && hudNearbyPrompt != null) {
      return interactNearestWorldObject()
    }

    // 5. Default World Tap -> Aim toward tap point & fire manual shot with visual ripple
    setTouchAim(wx, wy, active = true)
    fireVolley(forceManual = true)
    addSparkIfAllowed(wx, wy, loadout.tracerColor, 10f)
    return true
  }

  private fun onHostileDefeated(h: ArenaHostile, scoreMult: Long) {
    hudElims++
    if (hudSliding) hudSlideKills++
    if (h.isBoss) {
      hudBossElims++
      emitVoiceCue("enemy_defeat", "char_callout")
    } else if (hudElims % 12L == 0L) {
      emitVoiceCue("char_callout")
    }
    if (loadout.ammoModId == "vampiric_bio") {
      hudShield = (hudShield + 2).coerceAtMost(loadout.maxShield)
    }
    if (matchRules.vampiricSiphon) {
      hudShield = (hudShield + 20).coerceAtMost(loadout.maxShield)
    }
    val siphonTotal = loadout.killSiphonBonus + inGameSiphonPerKill
    if (siphonTotal > 0) {
      hudShield = (hudShield + siphonTotal).coerceAtMost(effectiveMaxShield())
    }
    if (inGameSiphonPerKill > 0) {
      manaCurrent = (manaCurrent + (inGameSiphonPerKill / 2f).coerceAtLeast(2f)).coerceAtMost(manaMax)
      hudMana = manaCurrent
    }
    if (h.isBoss || h.isElite) {
      val clanSiphon = (progression.clan.armorSiphonPerk / 4).coerceAtLeast(1)
      hudShield = (hudShield + clanSiphon).coerceAtMost(effectiveMaxShield())
    }
    // Dead Ops Arcade Combo Multiplier & Survival Mode XP
    doaStreakTicks = 240f
    hudDoaMultiplier = (hudDoaMultiplier + if (h.isBoss) 0.75f else if (h.isElite) 0.30f else 0.15f).coerceIn(1.0f, 9.0f)
    grantSurvivalXp(if (h.isBoss) 110L else if (h.isElite) 42L else 18L)

    val base = when {
      h.isBoss -> 500L
      h.isElite -> 160L
      else -> 70L
    }
    val effectiveMult = scoreMult * (if (matchRules.doubleBlueEssence) 2L else 1L) * worldEventDropScoreMult()
    val hardcoreBonus = if (matchRules.friendlyFire) base / 4L else 0L
    val doaScaledBase = ((base + hardcoreBonus) * hudDoaMultiplier).roundToInt().toLong()
    val scaledReward = ((doaScaledBase * effectiveMult) * gameplayRewardMultiplier).roundToInt().toLong().coerceAtLeast(1L)
    hudScore += scaledReward
    if (isKillingFloorMap && (h.isBoss || h.archetype == "zed_fleshpound" || h.archetype == "zed_scrake" || (hudElims % 12L == 0L))) {
      stasisTicks = maxOf(stasisTicks, 70f)
      val dosh = if (h.isBoss) 350L else 85L
      tuuCashEarned += dosh
      postCallout("ZED TIME! SLOW-MO SURGE (+${dosh} DOSH)")
    }
    when (collectionLaunch.gameProfile.mechanicKind) {
      com.example.data.model.CollectionMechanicKind.BIOMASS_CONSUME -> {
        hudShield = (hudShield + 8).coerceAtMost(effectiveMaxShield())
      }
      com.example.data.model.CollectionMechanicKind.BRICK_STUD_MASTER -> {
        hudShield = (hudShield + 5).coerceAtMost(effectiveMaxShield())
        hudScore += 35L
      }
      com.example.data.model.CollectionMechanicKind.LIBERTY_HEAT_HEIST -> {
        val cashDrop = if (h.isBoss) 180L else 28L
        tuuCashEarned += cashDrop
      }
      else -> Unit
    }

    when (modeId) {
      "multiplayer" -> {
        if (hudElims > 0L && hudElims % 7L == 0L) {
          overdriveTicks = 240f
          postCallout("STREAK OVERDRIVE ($hudElims ELIMS)!")
        }
        if (hudElims >= 25L && !hudExtractedSuccess) {
          hudExtractedSuccess = true
          hudRunEnded = true
          return
        }
      }
      "mp_tdm" -> {
        hudMpScoreAlly++
        if (hudMpScoreAlly >= hudMpTargetScore && !hudExtractedSuccess) {
          hudExtractedSuccess = true
          hudRunEnded = true
          postCallout("TEAM DEATHMATCH VICTORY! ($hudMpScoreAlly - $hudMpScoreEnemy)")
          return
        }
      }
      "mp_kill_confirmed" -> {
        collectibles.add(ArenaCollectible(h.x, h.y, ArenaCollectibleKind.DOG_TAG_ENEMY, subId = h.archetype, amount = 1L, life = 1200f))
      }
      "mp_free_for_all" -> {
        hudMpScoreAlly++
        if (hudMpScoreAlly >= hudMpTargetScore && !hudExtractedSuccess) {
          hudExtractedSuccess = true
          hudRunEnded = true
          postCallout("FREE FOR ALL CHAMPION! ($hudMpTargetScore KILLS)")
          return
        }
      }
      "mp_one_in_chamber" -> {
        hudMpOitcAmmo++
        hudMpScoreAlly++
        postCallout("CHAMBER KILL! +1 GOLDEN BULLET (AMMO: $hudMpOitcAmmo)")
        if (hudMpScoreAlly >= hudMpTargetScore && !hudExtractedSuccess) {
          hudExtractedSuccess = true
          hudRunEnded = true
          return
        }
      }
      "mp_attack_undead" -> {
        hudMpScoreAlly++
        grantSurvivalXp(25L)
      }
      "mp_gun_game" -> {
        hudMpGunGameTier++
        hudMpScoreAlly = hudMpGunGameTier - 1
        if (hudMpGunGameTier > 10 && !hudExtractedSuccess) {
          hudExtractedSuccess = true
          hudRunEnded = true
          postCallout("GUN GAME MASTER! ALL 10 TIERS CLEARED!")
          return
        }
        val gunList = ProgressionCatalog.weapons
        val nextWpn = gunList[(hudMpGunGameTier - 1) % gunList.size]
        val nextRarity = com.example.data.model.CharacterRarity.entries[(hudMpGunGameTier - 1).coerceIn(0, com.example.data.model.CharacterRarity.entries.size - 1)]
        collectWeaponPickup(nextWpn.id, nextWpn.name, nextRarity)
        postCallout("GUN GAME PROMOTED TIER $hudMpGunGameTier/10: ${nextWpn.name.uppercase()}!")
      }
    }

    // Power-up Drops
    if (h.isBoss || (h.isElite && Random.nextFloat() < 0.65f) || Random.nextFloat() < 0.18f) {
      val kind = ArenaDropKind.entries[Random.nextInt(ArenaDropKind.entries.size)]
      drops.add(ArenaDrop(h.x, h.y, kind))
    }
    // Random Weapon Pickup Drop
    if (h.isBoss || h.isElite || Random.nextFloat() < 0.14f) {
      spawnRandomWeaponPickup(h.x, h.y)
    }
    // Dead Ops / AoE Survival XP Gems
    if (h.isBoss || h.isElite || Random.nextFloat() < 0.68f) {
      collectibles.add(ArenaCollectible(h.x - 0.025f, h.y + 0.025f, ArenaCollectibleKind.XP_GEM, amount = if (h.isBoss) 65L else if (h.isElite) 28L else 12L))
    }

    // Spawn Multi-Color Essence Orbs, Gold, Diamonds, TUUCash, Env Resources & System Shards!
    fun scaledDrop(raw: Long): Long = (raw * gameplayRewardMultiplier * worldEventDropScoreMult()).roundToInt().toLong().coerceAtLeast(1L)
    val orbRoll = Random.nextFloat()
    val currencyRoll = Random.nextFloat()
    val isBankVaultArea = areaSpec.id.contains("bank") || areaSpec.id.contains("vault")
    when {
      h.isBoss -> {
        collectibles.add(ArenaCollectible(h.x, h.y, ArenaCollectibleKind.COMBINED_ORB, amount = scaledDrop(25L)))
        val core = BlastCoreColor.entries[Random.nextInt(BlastCoreColor.entries.size)]
        collectibles.add(ArenaCollectible(h.x + 0.04f, h.y, ArenaCollectibleKind.BLAST_CORE, subId = core.id, amount = 1L, color = Color(core.colorHex)))
        collectibles.add(ArenaCollectible(h.x - 0.04f, h.y, ArenaCollectibleKind.BLAST_SHARD, amount = scaledDrop(5L)))
        collectibles.add(ArenaCollectible(h.x, h.y + 0.05f, ArenaCollectibleKind.DIAMOND_GEM, amount = scaledDrop((24L * inGameDiamondMult).toLong())))
        collectibles.add(ArenaCollectible(h.x + 0.05f, h.y - 0.05f, ArenaCollectibleKind.TUU_CASH, amount = scaledDrop((450L * inGameTuuCashMult).toLong())))
        collectibles.add(ArenaCollectible(h.x, h.y - 0.05f, ArenaCollectibleKind.CRYSTAL_NODE, subId = "boss_crystal", amount = 1L))
      }
      orbRoll < 0.25f -> collectibles.add(ArenaCollectible(h.x, h.y, ArenaCollectibleKind.RED_ORB, amount = scaledDrop(18L)))
      orbRoll < 0.50f -> collectibles.add(ArenaCollectible(h.x, h.y, ArenaCollectibleKind.YELLOW_ORB, amount = scaledDrop(18L)))
      orbRoll < 0.75f -> collectibles.add(ArenaCollectible(h.x, h.y, ArenaCollectibleKind.GREEN_ORB, amount = scaledDrop(18L)))
      else -> collectibles.add(ArenaCollectible(h.x, h.y, ArenaCollectibleKind.BLAST_SHARD, amount = scaledDrop(3L)))
    }
    if (isBankVaultArea || inGameDiamondMult > 1.2f) {
      collectibles.add(ArenaCollectible(h.x - 0.03f, h.y - 0.03f, ArenaCollectibleKind.DIAMOND_GEM, amount = scaledDrop((if (isBankVaultArea) 12L else 6L * inGameDiamondMult).toLong())))
    }
    when {
      currencyRoll < 0.25f -> collectibles.add(ArenaCollectible(h.x + 0.03f, h.y + 0.02f, ArenaCollectibleKind.GOLD_COIN, amount = scaledDrop(if (isBankVaultArea) 85L else 30L)))
      currencyRoll < 0.52f -> collectibles.add(ArenaCollectible(h.x + 0.03f, h.y + 0.02f, ArenaCollectibleKind.TUU_CASH, amount = scaledDrop(((if (isBankVaultArea) 260L else 120L) * inGameTuuCashMult).toLong())))
      currencyRoll < 0.78f -> collectibles.add(ArenaCollectible(h.x + 0.03f, h.y + 0.02f, ArenaCollectibleKind.DIAMOND_GEM, amount = scaledDrop(((if (isBankVaultArea) 18L else 8L) * inGameDiamondMult).toLong())))
      currencyRoll < 0.89f -> {
        val resId = com.example.data.model.MultiverseSystemsCatalog.environmentalResourceSpecs[Random.nextInt(5)].first
        collectibles.add(ArenaCollectible(h.x + 0.03f, h.y + 0.02f, ArenaCollectibleKind.ENV_RESOURCE, subId = resId, amount = 2L))
      }
      else -> {
        val shId = com.example.data.model.MultiverseSystemsCatalog.systemShardDomains[Random.nextInt(15)].first
        collectibles.add(ArenaCollectible(h.x + 0.03f, h.y + 0.02f, ArenaCollectibleKind.SYSTEM_SHARD, subId = shId, amount = 2L))
      }
    }

    // Random Wonder Weapon Pickups
    val wonderBoost = progression.activePassVersion.wonderDropBonusMultiplier *
      (if (progression.levelCustom.wonderDropBoost) 2.2f else 1.0f) * loadout.wonderDropSkillMult
    val wonderChance = when {
      h.isBoss -> 1.0f
      h.isElite -> (0.38f * wonderBoost).coerceAtMost(0.95f)
      else -> (0.08f * wonderBoost).coerceAtMost(0.45f)
    }
    if (Random.nextFloat() < wonderChance && (!progression.collectionCustomMode.shouldSuppressCrateWonderDrops(progression.activeAreaId, progression.customGameMaps) || h.isBoss)) {
      spawnRandomWonderWeapon(h.x, h.y)
    }
  }

  private fun applyCollectible(c: ArenaCollectible) {
    when (c.kind) {
      ArenaCollectibleKind.BLUE_ORB -> {
        hudScore += c.amount * 5L
      }
      ArenaCollectibleKind.RED_ORB -> redEssenceEarned += c.amount
      ArenaCollectibleKind.YELLOW_ORB -> yellowEssenceEarned += c.amount
      ArenaCollectibleKind.GREEN_ORB -> greenEssenceEarned += c.amount
      ArenaCollectibleKind.COMBINED_ORB -> combinedEssenceEarned += c.amount
      ArenaCollectibleKind.BLAST_SHARD -> blastShardsEarned += c.amount
      ArenaCollectibleKind.PERK_DRINK -> {
        val resolvedPerk = MultiverseArsenalCatalog.perkDrinks.firstOrNull { it.id == c.subId }
          ?: MultiverseArsenalCatalog.perkDrinks[perkDrinksCollected % MultiverseArsenalCatalog.perkDrinks.size]
        if (!activeMatchPerkIds.contains(resolvedPerk.id)) {
          activeMatchPerkIds.add(resolvedPerk.id)
        }
        perkDrinksCollected++
        inGameBonusMaxShield += 10
        hudShield = (hudShield + 35).coerceAtMost(effectiveMaxShield())
        overdriveTicks = maxOf(overdriveTicks, 180f)
        postCallout("PERK DRINK SECURED: ${resolvedPerk.name.uppercase()}!")
      }
      ArenaCollectibleKind.BLAST_CORE -> {
        blastCoresEarned[c.subId] = (blastCoresEarned[c.subId] ?: 0L) + c.amount
        postCallout("BLAST CORE COLLECTED: ${c.subId.uppercase()}!")
      }
      ArenaCollectibleKind.CAT_EASTER_EGG -> {
        hudScore += 2500L
        postCallout("EASTER EGG FOUND: COMPANION CAT CACHE UNLOCKED!")
      }
      ArenaCollectibleKind.DOG_EASTER_EGG -> {
        hudScore += 2800L
        postCallout("EASTER EGG FOUND: COMPANION K9 CACHE UNLOCKED!")
      }
      ArenaCollectibleKind.DRAWING_EASTER_EGG -> {
        hudScore += 3500L
        postCallout("RELIC SKETCHBOOK EASTER EGG: ${c.subId.replace('_', ' ')}!")
      }
      ArenaCollectibleKind.DOG_TAG_ENEMY -> {
        hudMpScoreAlly++
        hudScore += 150L
        if (hudMpScoreAlly >= hudMpTargetScore && modeId == "mp_kill_confirmed" && !hudExtractedSuccess) {
          hudExtractedSuccess = true
          hudRunEnded = true
          postCallout("KILL CONFIRMED VICTORY! ($hudMpScoreAlly/$hudMpTargetScore TAGS)")
        } else {
          postCallout("KILL CONFIRMED! TAG SECURED ($hudMpScoreAlly/$hudMpTargetScore)")
        }
      }
      ArenaCollectibleKind.DOG_TAG_ALLY -> {
        hudScore += 100L
        postCallout("KILL DENIED! ALLIED TAG RECOVERED (+100)")
      }
      ArenaCollectibleKind.UNIVERSAL_RARITY_CACHE -> {
        val rarity = com.example.data.model.CharacterRarity.entries.firstOrNull { it.name == c.subId } ?: rollDropRarity(minRank = 2)
        grantUniversalEverythingReward(rarity, "UNIVERSAL CACHE", playerX, playerY)
      }
      ArenaCollectibleKind.CHARACTER_SHARD -> {
        val addShards = c.amount.coerceAtLeast(1L)
        characterShardsCollected += addShards
        blastShardsEarned += addShards * 4L
        if (c.subId.isNotBlank()) {
          recruitedOutfitIdsList.add(c.subId)
          val charName = MultiverseArsenalCatalog.outfitById(c.subId).nameWithVersion
          postCallout("CHARACTER SHARD +$addShards: ${charName.uppercase()}!")
        } else {
          postCallout("CHARACTER COLLECTION SHARD +$addShards ACQUIRED!")
        }
      }
      ArenaCollectibleKind.GOLD_COIN -> {
        val amt = (c.amount * (1f + loadout.crystalLuckPct / 100f)).roundToInt().toLong().coerceAtLeast(c.amount)
        goldEarned += amt
        hudScore += amt * 2L
      }
      ArenaCollectibleKind.DIAMOND_GEM -> {
        val amt = (c.amount * (1f + loadout.crystalLuckPct / 150f) * inGameDiamondMult).roundToInt().toLong().coerceAtLeast(c.amount)
        diamondsEarned += amt
        hudScore += amt * 10L
        if ((inGameUpgradeRanks["upg_diamond_alchemist"] ?: 0) > 0) {
          hudShield = (hudShield + 25).coerceAtMost(effectiveMaxShield())
          hudScore += 500L
        }
      }
      ArenaCollectibleKind.TUU_CASH -> {
        val amt = (c.amount * inGameTuuCashMult).roundToInt().toLong().coerceAtLeast(c.amount)
        tuuCashEarned += amt
        hudScore += amt
      }
      ArenaCollectibleKind.ENV_RESOURCE -> {
        val k = c.subId.ifBlank { "crystal_shard" }
        envResourcesEarned[k] = (envResourcesEarned[k] ?: 0L) + c.amount
        postCallout("RESOURCE +${c.amount}: ${k.replace('_', ' ').uppercase()}")
      }
      ArenaCollectibleKind.SYSTEM_SHARD -> {
        val k = c.subId.ifBlank { "weapon" }
        systemShardsEarned[k] = (systemShardsEarned[k] ?: 0L) + c.amount
      }
      ArenaCollectibleKind.CRYSTAL_NODE -> {
        crystalsFoundCount++
        diamondsEarned += 12L
        manaCurrent = (manaCurrent + 35f).coerceAtMost(manaMax)
        hudMana = manaCurrent
        postCallout("RESONANCE CRYSTAL HARVESTED! (+35 MP & +12 DIAMONDS)")
      }
      ArenaCollectibleKind.XP_GEM -> {
        grantSurvivalXp(c.amount.coerceAtLeast(10L))
        hudDoaMultiplier = (hudDoaMultiplier + 0.08f).coerceIn(1.0f, 9.0f)
        doaStreakTicks = 240f
      }
      ArenaCollectibleKind.STUFFED_ANIMAL -> {
        val plushId = c.subId.ifBlank { "plush_tom" }
        stuffedAnimalsFoundThisMatch[plushId] = (stuffedAnimalsFoundThisMatch[plushId] ?: 0) + c.amount.toInt().coerceAtLeast(1)
        val spec = StuffedAnimalCatalog.byId(plushId)
        hudShield = (hudShield + 50).coerceAtMost(effectiveMaxShield())
        hudScore += 1800L
        pulseRingRadius = 0.06f
        postCallout("PLUSHIE FOUND: ${spec?.name?.uppercase() ?: plushId.uppercase()}! (${spec?.bonusDescription ?: "Bonus Unlocked"})")
      }
    }
    // Feed Vacuum Bot auto-upgrade capacitor!
    if (progression.vacuumBot.autoCollectEnabled) {
      vacuumChargeFloat += 20f * progression.vacuumBot.upgradeChargeRate
      if (vacuumChargeFloat >= 100f) {
        vacuumChargeFloat -= 100f
        if (progression.vacuumBot.autoUpgradeEnabled) {
          if (hudPackTier < PowerTier.MAX_TIER) {
            upgradePackAPunch()
          } else {
            hudShield = (hudShield + 40).coerceAtMost(effectiveMaxShield())
            postCallout("VACUUM BOT AUTO-UPGRADED ARMOR (+40)")
          }
        }
      }
      hudVacuumChargePct = vacuumChargeFloat.roundToInt().coerceIn(0, 100)
    }
  }

  fun collectWonderPickup(
    kind: WonderWeaponKind,
    rarity: com.example.data.model.CharacterRarity = com.example.data.model.CharacterRarity.RARE,
  ) {
    val mapBoosted = isWonderBoostedForCurrentMap(kind)
    val mapDurMult = if (mapBoosted) 1.45f else 1.0f
    val durMult = (if (progression.activePassVersion == BattlePassVersion.CHRONO_MULTIVERSE) 1.30f else 1.0f) * loadout.wonderDurSkillMult * mapDurMult
    activeWonderWeapon = kind
    wonderWeaponTicks = kind.durationTicks * durMult * (1f + (rarity.rank - 1) * 0.05f)
    if (progression.wonderCustom.amplifierId == "amp_prototype_tendril_harness") {
      hudShield = effectiveMaxShield()
    }
    hudActiveWonder = kind
    hudWonderMapBoosted = mapBoosted
    hudActiveWonderRarity = rarity
    hudWonderSecLeft = (wonderWeaponTicks / 60f).roundToInt()
    hudWonderPickedCount++
    pulseRingRadius = 0.05f
    val boostNote = if (mapBoosted) " • MAP BOOST x1.65 DMG!" else ""
    postCallout("EQUIPPED [${rarity.label.uppercase()}] ${kind.displayName.uppercase()} (x${String.format("%.2f", rarity.statMultiplier)})$boostNote")
  }

  private fun applyDrop(drop: ArenaDrop) {
    when (drop.kind) {
      ArenaDropKind.DOUBLE_ESSENCE -> {
        doubleEssenceTicks = 600f
        postCallout("2X BLUE ESSENCE ACTIVE (10s)")
      }
      ArenaDropKind.INSTA_KILL -> {
        instaKillTicks = 480f
        postCallout("INSTA-KILL ACTIVE (8s)")
      }
      ArenaDropKind.MAX_ARMOR -> {
        hudShield = effectiveMaxShield()
        hudArmorPlates = hudMaxArmorPlates
        dashCd = 0f
        postCallout("MAX ARMOR & ALL PLATES RESTORED!")
      }
      ArenaDropKind.NUKE -> {
        pulseRingRadius = 0.05f
        val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L
        val iter = hostiles.iterator()
        while (iter.hasNext()) {
          val h = iter.next()
          if (h.isBoss) {
            h.hp -= 8
            addSparkIfAllowed(h.x, h.y, Color(0xFF00E5FF), 20f)
          } else {
            addSparkIfAllowed(h.x, h.y, Color(0xFF00E5FF), 20f)
            iter.remove()
            hudElims++
          }
        }
        hudScore += 400L * scoreMult
        postCallout("TACTICAL NUKE • +${400L * scoreMult}")
      }
      ArenaDropKind.AEGIS_RING -> {
        hudOrbitalBladesCount = (hudOrbitalBladesCount + 1).coerceAtMost(12)
        hudArmorPlates = (hudArmorPlates + 1).coerceAtMost(hudMaxArmorPlates)
        postCallout("SENTINEL ORBITAL BLADE GRANTED! ($hudOrbitalBladesCount ACTIVE)")
      }
      ArenaDropKind.FATE_BLESSING -> {
        hudPendingDraftCount++
        rollInGameUpgradeDraft()
        hudDoaMultiplier = (hudDoaMultiplier + 1.0f).coerceIn(1.0f, 9.0f)
        postCallout("DEAD OPS FATE BLESSING! NEW UPGRADE DRAFT + x${String.format("%.1f", hudDoaMultiplier)}")
      }
      ArenaDropKind.EPOCH_SURGE -> {
        grantSurvivalXp(85L)
        hudArmorPlates = (hudArmorPlates + 1).coerceAtMost(hudMaxArmorPlates)
        overdriveTicks = maxOf(overdriveTicks, 180f)
        postCallout("SURVIVAL EPOCH SURGE! +85 XP & OVERDRIVE")
      }
    }
  }

  fun stepFrame(dtSec: Float) {
    if (hudRunEnded) return
    val dt = (dtSec * 60f).coerceIn(0.1f, 2.5f)
    // Crisp, responsive simulation pacing based on user speed multiplier
    val pace = liveSettings.gameSpeedMultiplier.coerceIn(0.55f, 1.3f)
    val paceDt = dt * pace
    simTimeTicks += dt.toDouble()
    if (climbAnimTicks > 0f) {
      climbAnimTicks = (climbAnimTicks - dt).coerceAtLeast(0f)
      if (climbAnimTicks <= 0f) isClimbing = false
    }
    elapsedTickFract += dt
    val wholeTicks = elapsedTickFract.toLong()
    if (wholeTicks > 0L) {
      elapsedTicks += wholeTicks
      elapsedTickFract -= wholeTicks.toFloat()
    }

    val moving = (joyDx * joyDx + joyDy * joyDy) > 0.0064f
    val animSpeed = progression.characterCustom.animationSpeedMultiplier.let {
      if (it.isFinite()) it.coerceIn(0.2f, 3.0f) else 1.0f
    }
    val clipRate = when {
      meleeCd > 22f -> 1.85f
      hudSliding -> 1.55f
      moving -> 1.35f
      else -> 0.7f
    }
    frameTick = (frameTick + clipRate * dt * animSpeed) % 60f
    botAnimFrame = (botAnimFrame + 1.25f * dt * animSpeed) % 60f

    val cdRate = (if (modeId == "onslaught") dt * 1.35f else dt) * collectionLaunch.gameProfile.spiritHasteMult
    if (powerCd > 0f) powerCd = (powerCd - cdRate).coerceAtLeast(0f)
    if (consumableCd > 0f) consumableCd = (consumableCd - cdRate).coerceAtLeast(0f)
    if (interactCd > 0f) interactCd = (interactCd - cdRate).coerceAtLeast(0f)
    stepCollectionMechanicTick(dt)
    for (si in 0 until worldStations.size) {
      val st = worldStations.getOrNull(si) ?: continue
      if (st.cooldownTicks > 0f) st.cooldownTicks = (st.cooldownTicks - dt).coerceAtLeast(0f)
    }
    for (pi in 0 until structureProps.size) {
      val prop = structureProps.getOrNull(pi) ?: continue
      if (prop.interactCdTicks > 0f) prop.interactCdTicks = (prop.interactCdTicks - dt).coerceAtLeast(0f)
    }
    if (lethalCd > 0f) {
      lethalCd = (lethalCd - dt).coerceAtLeast(0f)
      val sec = (lethalCd / 60f).toInt() + 1
      if (hudLethalCdSec != (if (lethalCd <= 0f) 0 else sec)) hudLethalCdSec = if (lethalCd <= 0f) 0 else sec
    }
    if (tacticalCd > 0f) {
      tacticalCd = (tacticalCd - dt).coerceAtLeast(0f)
      val sec = (tacticalCd / 60f).toInt() + 1
      if (hudTacticalCdSec != (if (tacticalCd <= 0f) 0 else sec)) hudTacticalCdSec = if (tacticalCd <= 0f) 0 else sec
    }
    if (dashCd > 0f) dashCd = (dashCd - dt).coerceAtLeast(0f)
    if (slideCd > 0f) {
      slideCd = (slideCd - dt).coerceAtLeast(0f)
      if (slideCd <= 0f && !hudSlideReady) hudSlideReady = true
    } else if (!hudSlideReady) {
      hudSlideReady = true
    }
    if (slideTicks > 0f) {
      slideTicks = (slideTicks - dt).coerceAtLeast(0f)
      if (slideTicks <= 0f && hudSliding) hudSliding = false
    } else if (hudSliding) {
      hudSliding = false
    }
    if (meleeCd > 0f) {
      meleeCd = (meleeCd - dt).coerceAtLeast(0f)
      val mSec = if (meleeCd <= 0f) 0 else (meleeCd / 60f).toInt() + 1
      if (hudMeleeCdSec != mSec) hudMeleeCdSec = mSec
    }
    if (magicCd > 0f) {
      magicCd = (magicCd - cdRate).coerceAtLeast(0f)
      val mgSec = if (magicCd <= 0f) 0 else (magicCd / 60f).toInt() + 1
      if (hudMagicCdSec != mgSec) hudMagicCdSec = mgSec
    }
    if (spiritHealCd > 0f) {
      spiritHealCd = (spiritHealCd - cdRate).coerceAtLeast(0f)
      val spSec = if (spiritHealCd <= 0f) 0 else (spiritHealCd / 60f).toInt() + 1
      if (hudSpiritHealCdSec != spSec) hudSpiritHealCdSec = spSec
    }
    if (progression.magicState.unlocked && manaCurrent < manaMax) {
      manaCurrent = (manaCurrent + (5.5f + progression.magicState.magicTier * 0.4f) * dtSec).coerceAtMost(manaMax)
      manaHudAccum += dt
      if (manaHudAccum >= 6f) {
        manaHudAccum -= 6f
        hudMana = manaCurrent
      }
    }
    if (dashInvulnTicks > 0f) dashInvulnTicks = (dashInvulnTicks - dt).coerceAtLeast(0f)
    if (overdriveTicks > 0f) overdriveTicks = (overdriveTicks - dt).coerceAtLeast(0f)
    if (stasisTicks > 0f) stasisTicks = (stasisTicks - dt).coerceAtLeast(0f)
    if (doubleEssenceTicks > 0f) doubleEssenceTicks = (doubleEssenceTicks - dt).coerceAtLeast(0f)
    if (instaKillTicks > 0f) instaKillTicks = (instaKillTicks - dt).coerceAtLeast(0f)
    if (damageFlashTicks > 0f) damageFlashTicks = (damageFlashTicks - dt).coerceAtLeast(0f)
    if (playerCryoSlowTicks > 0f) playerCryoSlowTicks = (playerCryoSlowTicks - dt).coerceAtLeast(0f)
    if (playerBurnTicks > 0f) {
      playerBurnTicks = (playerBurnTicks - dt).coerceAtLeast(0f)
      playerStatusAccum += dt
      if (playerStatusAccum >= 32f && modeId != "sandbox" && dashInvulnTicks <= 0f) {
        playerStatusAccum = 0f
        hudShield = (hudShield - 2).coerceAtLeast(1)
      }
    } else {
      playerStatusAccum = 0f
    }
    if (wonderWeaponTicks > 0f) {
      wonderWeaponTicks = (wonderWeaponTicks - dt).coerceAtLeast(0f)
      if (wonderWeaponTicks <= 0f) {
        activeWonderWeapon = null
        hudActiveWonder = null
        hudWonderSecLeft = 0
      } else {
        val sec = (wonderWeaponTicks / 60f).toInt() + 1
        if (hudWonderSecLeft != sec) hudWonderSecLeft = sec
      }
    }

    if (calloutTicks > 0f) {
      calloutTicks = (calloutTicks - dt).coerceAtLeast(0f)
      if (calloutTicks <= 0f) hudCallout = null
    }
    if (pulseRingRadius > 0f) {
      pulseRingRadius += 0.018f * dt
      if (pulseRingRadius > 0.36f) pulseRingRadius = 0f
    }
    if (aegisDomeTicks > 0f) {
      aegisDomeTicks = (aegisDomeTicks - dt).coerceAtLeast(0f)
      hudAegisDomeActive = aegisDomeTicks > 0f
    } else if (hudAegisDomeActive) {
      hudAegisDomeActive = false
    }
    if (aegisDomeCd > 0f) {
      aegisDomeCd = (aegisDomeCd - cdRate).coerceAtLeast(0f)
      val adSec = if (aegisDomeCd <= 0f) 0 else (aegisDomeCd / 60f).toInt() + 1
      if (hudAegisDomeCdSec != adSec) hudAegisDomeCdSec = adSec
    }
    if (doaStreakTicks > 0f) {
      doaStreakTicks = (doaStreakTicks - dt).coerceAtLeast(0f)
      if (doaStreakTicks <= 0f && hudDoaMultiplier > 1.0f) {
        hudDoaMultiplier = (hudDoaMultiplier - 0.5f).coerceAtLeast(1.0f)
        doaStreakTicks = 120f
      }
    }
    if (magicWaveRadius > 0f) {
      magicWaveRadius += 0.022f * dt
      if (magicWaveRadius > 0.56f) magicWaveRadius = 0f
    }
    if (spiritWaveRadius > 0f) {
      spiritWaveRadius += 0.016f * dt
      if (spiritWaveRadius > 0.42f) spiritWaveRadius = 0f
    }

    // Isolated Dynamic Arena Events lifecycle & world utility effects
    if (hudActiveEventKind != null) {
      dynamicEventTicksLeft = (dynamicEventTicksLeft - dt).coerceAtLeast(0f)
      val evSec = (dynamicEventTicksLeft / 60f).toInt().coerceAtLeast(0)
      if (hudActiveEventSecLeft != evSec) hudActiveEventSecLeft = evSec
      when (hudActiveEventKind) {
        ArenaDynamicEventKind.WORLD_SUPPLY_RAIN -> {
          dynamicEventAuxAccum += dt
          if (dynamicEventAuxAccum >= 240f) {
            dynamicEventAuxAccum = 0f
            val (sx, sy) = findSafeSpawnCoords(0.45f, 0.72f, margin = 0.35f, avoidBuildings = false)
            if (lootCrates.count { !it.opened } < 14) {
              lootCrates.add(ArenaLootCrate("crate_ev_${elapsedTicks}", sx, sy, rarity = rollDropRarity(minRank = 3), fromHazard = false))
            } else {
              drops.add(ArenaDrop(sx, sy, ArenaDropKind.entries[Random.nextInt(ArenaDropKind.entries.size)]))
            }
            addSparkIfAllowed(sx, sy, Color(0xFF26C6DA), 16f)
          }
        }
        ArenaDynamicEventKind.WORLD_KINETIC_STORM -> {
          dynamicEventAuxAccum += dt
          if (dynamicEventAuxAccum >= 180f) {
            dynamicEventAuxAccum = 0f
            pulseRingRadius = 0.06f
            val hIterEv = hostiles.iterator()
            while (hIterEv.hasNext()) {
              val h = hIterEv.next()
              val dx = h.x - playerX
              val dy = h.y - playerY
              val dSq = dx * dx + dy * dy
              if (dSq <= 0.62f * 0.62f) {
                val d = sqrt(dSq).coerceAtLeast(0.01f)
                h.knockVelX += (dx / d) * 0.018f
                h.knockVelY += (dy / d) * 0.018f
                applyDamageToHostile(h, (6 + hudWave.toInt()).coerceAtLeast(6), ArenaDamageType.ENERGY)
                if (h.hp <= 0) {
                  hIterEv.remove()
                  onHostileDefeated(h, if (doubleEssenceTicks > 0f) 2L else 1L)
                }
              }
            }
          }
        }
        else -> Unit
      }
      if (dynamicEventTicksLeft <= 0f) {
        clearDynamicEvent()
        postCallout("ARENA EVENT ENDED • NEXT EVENT INBOUND SOON")
      }
    } else if (!hudRunEnded) {
      dynamicEventCooldownTicks -= dt
      if (dynamicEventCooldownTicks <= 0f) {
        triggerDynamicEvent()
      }
    }

    val supportRateMult = worldEventSupportRateMult()
    // Player Base Citadel Automated Turrets + AoE Survival Epoch Bonus & Active Raid Defense
    baseTurretCd -= dt * supportRateMult
    val baseTurretTier = progression.playerBaseState.turretTier
    if (baseTurretCd <= 0f && hostiles.isNotEmpty()) {
      baseTurretCd = (58f - baseTurretTier * 2f - hudEpoch.tier * 2f).coerceAtLeast(14f)
      val target = hostiles.firstOrNull { (it.x - baseX) * (it.x - baseX) + (it.y - baseY) * (it.y - baseY) <= 1.25f * 1.25f }
      if (target != null && bolts.size < 180) {
        val dx = target.x - baseX
        val dy = target.y - baseY
        val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
        addBoltIfAllowed(
          ArenaBolt(
            x = baseX,
            y = baseY,
            vx = (dx / d) * 0.028f,
            vy = (dy / d) * 0.028f,
            life = 55f,
            isSupercharged = true,
            pierceLeft = 1,
            damage = (4 + baseTurretTier * 2 + hudEpoch.turretBonus),
            color = Color(progression.playerBaseState.primaryHex),
            damageType = ArenaDamageType.ENERGY,
          )
        )
      }
    }

    // Protection Orbital Aegis Blades (intercept enemy bolts & slice nearby hostiles)
    if (hudOrbitalBladesCount > 0) {
      val orbRad = 0.145f
      val baseOrbAng = animRad(0.11f)
      val orbStep = (2f * PI.toFloat()) / hudOrbitalBladesCount.coerceAtLeast(1)
      orbitalBladeDamageAccum += dt
      val dealBladeDamageNow = orbitalBladeDamageAccum >= 10f
      if (dealBladeDamageNow) orbitalBladeDamageAccum -= 10f
      for (k in 0 until hudOrbitalBladesCount) {
        val ang = baseOrbAng + k * orbStep
        val ox = playerX + cos(ang) * orbRad
        val oy = playerY + sin(ang) * orbRad
        // Intercept incoming enemy bolts near the orbiting shield blade
        bolts.removeAll { b ->
          b.isEnemyShot && ((b.x - ox) * (b.x - ox) + (b.y - oy) * (b.y - oy)) <= 0.055f * 0.055f
        }
        if (dealBladeDamageNow) {
          val bladeDmg = (2 + (hudPackTier / 6) + hudEpoch.tier).coerceAtLeast(2)
          val hIterOrb = hostiles.iterator()
          while (hIterOrb.hasNext()) {
            val h = hIterOrb.next()
            val dx = h.x - ox
            val dy = h.y - oy
            if (dx * dx + dy * dy <= 0.068f * 0.068f) {
              applyDamageToHostile(h, bladeDmg, ArenaDamageType.ENERGY)
              addSparkIfAllowed(h.x, h.y, Color(0xFF38BDF8), 10f)
              if (h.hp <= 0) {
                hIterOrb.remove()
                onHostileDefeated(h, if (doubleEssenceTicks > 0f) 2L else 1L)
              }
            }
          }
        }
      }
    } else {
      orbitalBladeDamageAccum = 0f
    }

    // Dead Ops Arcade Wingman Companion Drone
    if (wingmanLevel > 0) {
      val wAng = -animRad(0.065f)
      wingmanX = playerX + cos(wAng) * 0.095f
      wingmanY = playerY + sin(wAng) * 0.095f
      wingmanFireCd -= dt * supportRateMult
      if (wingmanFireCd <= 0f && hostiles.isNotEmpty() && bolts.size < 180) {
        wingmanFireCd = (28f - wingmanLevel * 4f).coerceAtLeast(10f)
        val nearest = hostiles.minByOrNull { (it.x - wingmanX) * (it.x - wingmanX) + (it.y - wingmanY) * (it.y - wingmanY) }
        if (nearest != null) {
          val dx = nearest.x - wingmanX
          val dy = nearest.y - wingmanY
          val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
          addBoltIfAllowed(
            ArenaBolt(
              x = wingmanX,
              y = wingmanY,
              vx = (dx / d) * 0.029f,
              vy = (dy / d) * 0.029f,
              life = 52f,
              isSupercharged = true,
              pierceLeft = 1,
              damage = (3 + wingmanLevel * 2 + hudEpoch.tier),
              color = Color(0xFFE040FB),
              damageType = ArenaDamageType.ENERGY,
              elevationZ = playerZ,
            )
          )
        }
      }
    }

    // Tesla Overwatch Pylon
    if (teslaLevel > 0 && hostiles.isNotEmpty()) {
      teslaCd -= dt * supportRateMult
      if (teslaCd <= 0f) {
        teslaCd = (58f - teslaLevel * 6f).coerceAtLeast(22f)
        var zapped = 0
        val maxZaps = teslaLevel + 1
        val teslaDmg = 3 + teslaLevel * 2 + hudEpoch.tier
        val hIterT = hostiles.iterator()
        while (hIterT.hasNext() && zapped < maxZaps) {
          val h = hIterT.next()
          val dx = h.x - playerX
          val dy = h.y - playerY
          if (dx * dx + dy * dy <= 0.44f * 0.44f) {
            applyDamageToHostile(h, teslaDmg, ArenaDamageType.ENERGY)
            addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFF00E5FF), 14f)
            zapped++
            if (h.hp <= 0) {
              hIterT.remove()
              onHostileDefeated(h, if (doubleEssenceTicks > 0f) 2L else 1L)
            }
          }
        }
      }
    }

    // Perimeter & Section Automated Defense Turrets
    if (defenseTurrets.isNotEmpty() && hostiles.isNotEmpty()) {
      for (tIdx in 0 until defenseTurrets.size) {
        val turret = defenseTurrets.getOrNull(tIdx) ?: continue
        if (turret.muzzleFlashTicks > 0f) turret.muzzleFlashTicks = (turret.muzzleFlashTicks - dt).coerceAtLeast(0f)
        turret.fireCdTicks -= dt * supportRateMult
        if (turret.fireCdTicks <= 0f) {
          val rSq = turret.range * turret.range
          var bestH: ArenaHostile? = null
          var bestDSq = Float.MAX_VALUE
          for (hIdx in 0 until hostiles.size) {
            val h = hostiles.getOrNull(hIdx) ?: continue
            val dSq = (h.x - turret.x) * (h.x - turret.x) + (h.y - turret.y) * (h.y - turret.y)
            if (dSq <= rSq && dSq < bestDSq) {
              bestDSq = dSq
              bestH = h
            }
          }
          if (bestH != null && bolts.size < 185) {
            val dx = bestH.x - turret.x
            val dy = bestH.y - turret.y
            val dist = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
            turret.aimAngle = kotlin.math.atan2(dy, dx)
            turret.fireCdTicks = turret.fireRateTicks
            turret.muzzleFlashTicks = 8f
            val tDmg = turret.baseDamage + hudEpoch.turretBonus
            val dmgType = when (turret.turretKind) {
              "tesla" -> ArenaDamageType.ENERGY
              "diamond_rail" -> ArenaDamageType.ENERGY
              "laser" -> ArenaDamageType.THERMAL
              else -> ArenaDamageType.KINETIC
            }
            addBoltIfAllowed(
              ArenaBolt(
                x = turret.x,
                y = turret.y,
                vx = (dx / dist) * 0.034f,
                vy = (dy / dist) * 0.034f,
                life = 48f,
                isSupercharged = turret.turretKind == "diamond_rail" || turret.turretKind == "laser",
                pierceLeft = if (turret.turretKind == "diamond_rail") 2 else 0,
                damage = tDmg,
                color = turret.accentColor,
                damageType = dmgType,
              )
            )
            if (turret.turretKind == "tesla") {
              addArcIfAllowed(turret.x, turret.y, bestH.x, bestH.y, turret.accentColor, 8f)
            }
          }
        }
      }
    }

    // Resonance Diamond Laser Core
    if (inGameDiamondLaserLevel > 0 && hostiles.isNotEmpty()) {
      diamondLaserCd -= dt
      if (diamondLaserCd <= 0f) {
        diamondLaserCd = (85f - inGameDiamondLaserLevel * 10f).coerceAtLeast(30f)
        val targets = hostiles.filter { (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) <= 1.25f * 1.25f }.take(3)
        targets.forEach { h ->
          applyDamageToHostile(h, 18 + inGameDiamondLaserLevel * 12, ArenaDamageType.ENERGY)
          addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFF40C4FF), 16f)
        }
        val hIterD = hostiles.iterator()
        while (hIterD.hasNext()) {
          val h = hIterD.next()
          if (h.hp <= 0) {
            hIterD.remove()
            onHostileDefeated(h, if (doubleEssenceTicks > 0f) 2L else 1L)
            diamondsEarned += (3L * inGameDiamondMult).toLong().coerceAtLeast(3L)
          }
        }
      }
    }

    // TUUCash Gunship Overwatch Airstrike
    if (inGameTuuAirstrikeLevel > 0 && hostiles.isNotEmpty()) {
      tuuAirstrikeCd -= dt
      if (tuuAirstrikeCd <= 0f) {
        tuuAirstrikeCd = (195f - inGameTuuAirstrikeLevel * 22f).coerceAtLeast(75f)
        val target = hostiles.firstOrNull { (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) <= 1.4f * 1.4f }
        if (target != null) {
          addSparkIfAllowed(target.x, target.y, Color(0xFFFFD54F), 24f)
          val blastRadiusSq = 0.42f * 0.42f
          val blastDmg = 28 + inGameTuuAirstrikeLevel * 18
          val hIterA = hostiles.iterator()
          while (hIterA.hasNext()) {
            val h = hIterA.next()
            if ((h.x - target.x) * (h.x - target.x) + (h.y - target.y) * (h.y - target.y) <= blastRadiusSq) {
              applyDamageToHostile(h, blastDmg, ArenaDamageType.THERMAL)
              if (h.hp <= 0) {
                hIterA.remove()
                onHostileDefeated(h, if (doubleEssenceTicks > 0f) 2L else 1L)
                tuuCashEarned += (120L * inGameTuuCashMult).toLong().coerceAtLeast(120L)
              }
            }
          }
        }
      }
    }

    // Celestial Astral Cataclysm Auto-Runes
    if (inGameCataclysmLevel > 0 && hostiles.isNotEmpty()) {
      cataclysmCd -= dt
      if (cataclysmCd <= 0f) {
        cataclysmCd = (75f - inGameCataclysmLevel * 8f).coerceAtLeast(25f)
        val hIterC = hostiles.iterator()
        var strikes = 0
        while (hIterC.hasNext() && strikes < inGameCataclysmLevel + 1) {
          val h = hIterC.next()
          if ((h.x - playerX) * (h.x - playerX) + (h.y - playerY) * (h.y - playerY) <= 0.65f * 0.65f) {
            applyDamageToHostile(h, (16 + inGameCataclysmLevel * 10 * inGameMagicDmgMult).roundToInt(), ArenaDamageType.VOID)
            addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFFB388FF), 14f)
            strikes++
            if (h.hp <= 0) {
              hIterC.remove()
              onHostileDefeated(h, if (doubleEssenceTicks > 0f) 2L else 1L)
            }
          }
        }
      }
    }

    // Active Vehicle Signature Combat Support
    val activeVehNow = activeVehicleSpec
    if (activeVehNow != null && hostiles.isNotEmpty()) {
      vehicleSupportCd -= dt
      if (vehicleSupportCd <= 0f) {
        val vTier = (activeVehicleItem?.tier?.toInt() ?: 1).coerceAtLeast(1)
        val vStars = activeVehicleItem?.let { progression.armoryItemStar(it.id) } ?: 1
        vehicleSupportCd = (420f - (vTier * 4f)).coerceAtLeast(180f)
        val near = hostiles.filter { (it.x - vehicleX) * (it.x - vehicleX) + (it.y - vehicleY) * (it.y - vehicleY) <= 1.35f * 1.35f }.take(3)
        if (near.isNotEmpty()) {
          val vCol = Color(activeVehNow.accentHex)
          near.forEach { h ->
            val dmg = (activeVehNow.firepowerRating / 4) + hudEpoch.tier * 4 + vTier * 3 + vStars * 4
            applyDamageToHostile(h, dmg, ArenaDamageType.ENERGY)
            addArcIfAllowed(vehicleX, vehicleY, h.x, h.y, vCol, 15f)
          }
          val hIterV = hostiles.iterator()
          while (hIterV.hasNext()) {
            val h = hIterV.next()
            if (h.hp <= 0) {
              hIterV.remove()
              onHostileDefeated(h, if (doubleEssenceTicks > 0f) 2L else 1L)
            }
          }
        }
      }
    }
    // Advance Live Trains, Maglev Trams, Street Trolleys & Transit Buses along world lines
    for (tui in 0 until transitUnits.size) {
      val tu = transitUnits.getOrNull(tui) ?: continue
      val nextP = tu.progress + tu.dir * tu.speed * dt
      if (nextP >= 1f) {
        tu.progress = 1f
        tu.dir = -1
      } else if (nextP <= 0f) {
        tu.progress = 0f
        tu.dir = 1
      } else {
        tu.progress = nextP
      }
    }
    if (hudBaseRaidActive) {
      baseRaidTicksLeft = (baseRaidTicksLeft - dt).coerceAtLeast(0f)
      hudBaseRaidSecLeft = (baseRaidTicksLeft / 60f).toInt().coerceAtLeast(0)
      baseRaidDamageAccum += dt
      if (baseRaidDamageAccum >= 30f) {
        baseRaidDamageAccum -= 30f
        val breaching = hostiles.count { (it.x - baseX) * (it.x - baseX) + (it.y - baseY) * (it.y - baseY) <= 0.30f * 0.30f }
        if (breaching > 0) {
          hudBaseHp = (hudBaseHp - breaching * 12).coerceAtLeast(0)
          addSparkIfAllowed(baseX, baseY, Color(0xFFFF3D71), 14f)
        }
      }
      if (hudBaseHp <= 0) {
        hudBaseRaidActive = false
        hudBaseRaidSecLeft = 0
        postCallout("CITADEL SHIELD BREACHED! REBUILD & DEFEND NEXT RAID")
      } else if (baseRaidTicksLeft <= 0f) {
        hudBaseRaidActive = false
        hudBaseRaidSecLeft = 0
        baseDefenseWon = true
        goldEarned += 450L
        diamondsEarned += 45L
        tuuCashEarned += 1200L
        systemShardsEarned["base"] = (systemShardsEarned["base"] ?: 0L) + 10L
        pulseRingRadius = 0.06f
        postCallout("BASE DEFENSE VICTORY! +450 GOLD • +45 DIAMONDS • +1200 TUUCASH!")
      }
    }

    // Active Elemental Hazards (Ice, Fire, Toxic, Electric, Windy) + Safe Rest Camps (Surface level only!)
    val onGroundSurface = !isUnderground && !isOnSkyPlatform && !isOnRooftop && jumpOffsetZ <= 0.16f
    var insideCamp = false
    if (onGroundSurface && !isOnRooftop) {
      for (ri in 0 until restCamps.size) {
        val camp = restCamps.getOrNull(ri) ?: continue
        val dx = playerX - camp.x
        val dy = playerY - camp.y
        if (dx * dx + dy * dy <= camp.radius * camp.radius) {
          insideCamp = true
          break
        }
      }
    }
    if (hudInRestCamp != insideCamp) hudInRestCamp = insideCamp

    var activeHaz: ArenaHazardZone? = null
    if (onGroundSurface && !isOnRooftop) {
      for (hi in 0 until hazards.size) {
        val hz = hazards.getOrNull(hi) ?: continue
        val dx = playerX - hz.x
        val dy = playerY - hz.y
        if (dx * dx + dy * dy <= hz.radius * hz.radius) {
          activeHaz = hz
          break
        }
      }
    }
    val hazLabel = activeHaz?.kind?.label
    if (hudActiveHazardLabel != hazLabel) hudActiveHazardLabel = hazLabel

    if (activeHaz != null) {
      if (activeHaz.kind == ArenaHazardKind.WINDY && activeZipLine == null) {
        movePlayerWithWalls(activeHaz.windDx * dt, activeHaz.windDy * dt)
      }
      if (modeId != "sandbox" && dashInvulnTicks <= 0f && !insideCamp &&
        (activeHaz.kind == ArenaHazardKind.FIRE || activeHaz.kind == ArenaHazardKind.TOXIC || activeHaz.kind == ArenaHazardKind.ELECTRIC)
      ) {
        hazardTickAccum += dt
        if (hazardTickAccum >= 48f) {
          hazardTickAccum = 0f
          val rawHazDmg = if (activeHaz.kind == ArenaHazardKind.ELECTRIC) 4 else 3
          val hazDmg = (rawHazDmg * (1f - collectionLaunch.gameProfile.hazardResistance).coerceIn(0.35f, 1.0f)).roundToInt().coerceAtLeast(1)
          hudShield = (hudShield - hazDmg).coerceAtLeast(1)
          if (activeHaz.kind == ArenaHazardKind.ELECTRIC) {
            addArcIfAllowed(activeHaz.x, activeHaz.y, playerX, playerY, activeHaz.kind.color, 12f)
          }
        }
      }
    }

    // Passive perk armor regeneration (x3 accelerated while resting in a Safe Camp!)
    val maxShdNow = effectiveMaxShield()
    if (hudShield < maxShdNow && (damageFlashTicks <= 0f || insideCamp)) {
      val assistMult = (if (liveSettings.assistShieldBoost) 1.55f else 1.0f) * (if (insideCamp) 3.2f else 1.0f)
      val toxicMult = if (activeHaz?.kind == ArenaHazardKind.TOXIC) 0.45f else 1.0f
      val customRegenMult = progression.collectionCustomMode.effectiveRegenMultFor(progression.activeAreaId, progression.customGameMaps)
      regenAccum += (loadout.passiveRegenPerSec + playerEventShieldRegenPerSec() + if (insideCamp) 8f else 0f) * assistMult * toxicMult * customRegenMult * dtSec
      if (regenAccum >= 1f) {
        val add = regenAccum.toInt()
        regenAccum -= add
        hudShield = (hudShield + add).coerceAtMost(maxShdNow)
      }
    }

    if (teleportCooldownTicks > 0f) teleportCooldownTicks = (teleportCooldownTicks - dt).coerceAtLeast(0f)

    // Zip Line / Rail Transit Active Traversal
    val activeZip = activeZipLine
    val activeTransit = ridingTransitUnit
    if (activeZip != null) {
      zipProgress = (zipProgress + 0.018f * dt).coerceAtMost(1f)
      val sx = if (activeZipReverse) activeZip.x2 else activeZip.x1
      val sy = if (activeZipReverse) activeZip.y2 else activeZip.y1
      val ex = if (activeZipReverse) activeZip.x1 else activeZip.x2
      val ey = if (activeZipReverse) activeZip.y1 else activeZip.y2
      playerX = sx + (ex - sx) * zipProgress
      playerY = sy + (ey - sy) * zipProgress
      dashInvulnTicks = maxOf(dashInvulnTicks, 12f)
      camX = playerX - 0.5f
      camY = playerY - 0.5f
      if (zipProgress >= 1f) {
        activeZipLine = null
        activeZipReverse = false
        hudOnZipline = false
        postCallout("ZIPLINE LANDING! +10 TRAVERSAL XP")
        grantSurvivalXp(10L)
      }
    } else if (activeTransit != null) {
      playerX = activeTransit.currentX().coerceIn(0.24f, ARENA_WORLD_SIZE - 0.24f)
      playerY = activeTransit.currentY().coerceIn(0.24f, ARENA_WORLD_SIZE - 0.24f)
      playerVelX = 0f
      playerVelY = 0f
      dashInvulnTicks = maxOf(dashInvulnTicks, 8f)
      hudSprinting = false
    } else {
      // Water Zone wading slow/cooling check (Surface level only, not underground/sky/rooftop/flying high)
      val inWaterNow = !isUnderground && !isOnSkyPlatform && !isOnRooftop && jumpOffsetZ <= 0.14f && waterZones.any { wz ->
        val dx = (playerX - wz.x) / wz.rx.coerceAtLeast(0.1f)
        val dy = (playerY - wz.y) / wz.ry.coerceAtLeast(0.1f)
        dx * dx + dy * dy <= 1.0f
      }
      if (hudInWater != inWaterNow) hudInWater = inWaterNow
      if (inWaterNow && playerBurnTicks > 0f) {
        playerBurnTicks = 0f
      }

      // CoD Tactical Sprint / Cover Crouch + Crisp Arcade Movement
      val joyMagSq = joyDx * joyDx + joyDy * joyDy
      val sprintingNow = !hudCrouching && joyMagSq > 0.62f
      if (hudSprinting != sprintingNow) hudSprinting = sprintingNow
      val stanceSpeedFactor = when {
        hudCrouching -> 0.75f
        sprintingNow -> 1.35f
        else -> 1.0f
      }
      val waterFactor = if (inWaterNow) 0.94f else 1.0f
      val cryoMoveFactor = (if (activeHaz?.kind == ArenaHazardKind.ICE || playerCryoSlowTicks > 0f) 0.88f else 1.0f)
      val curVeh = activeVehicleSpec
      val vehicleDriveFactor = if (hudInVehicle && curVeh != null) {
        (1.15f + curVeh.speedRating * 0.0022f).coerceIn(1.15f, 1.45f)
      } else 1.0f
      manualCameraHoldTicks = (manualCameraHoldTicks - dt).coerceAtLeast(0f)
      if (hudCameraPerspective != CameraPerspective.TOP_DOWN && (rightLookX * rightLookX + rightLookY * rightLookY) > 0.02f) {
        adjustCameraLook(rightLookX * 0.055f * dt, -rightLookY * 0.022f * dt)
      }
      val mobilityBoost = when {
        isSpiritForm -> 1.50f
        isFlying -> 1.45f * collectionLaunch.gameProfile.flightBoostMult
        isGliding -> 1.40f * collectionLaunch.gameProfile.flightBoostMult
        else -> 1.0f
      }
      val maxSpd = 0.0220f * loadout.moveBoost * inGameMoveMult * collectionLaunch.effectiveMoveMult * stanceSpeedFactor * waterFactor * cryoMoveFactor * vehicleDriveFactor * playerEventSpeedMult() * mobilityBoost * liveSettings.moveSensitivity.coerceIn(0.6f, 1.6f)
      if (moving) {
        val len = sqrt(joyMagSq).coerceAtLeast(0.001f)
        val rawNx = joyDx / len
        val rawNy = joyDy / len
        val nx: Float
        val ny: Float
        if (hudCameraPerspective == CameraPerspective.TOP_DOWN) {
          nx = rawNx
          ny = rawNy
        } else {
          val effYaw = effectiveCameraYawRad()
          val fwdX = cos(effYaw)
          val fwdY = sin(effYaw)
          val rightX = -fwdY
          val rightY = fwdX
          val rotX = rawNx * rightX + (-rawNy) * fwdX
          val rotY = rawNx * rightY + (-rawNy) * fwdY
          val rotLen = sqrt(rotX * rotX + rotY * rotY).coerceAtLeast(0.001f)
          nx = rotX / rotLen
          ny = rotY / rotLen
        }
        if (!touchAimActive) {
          if (hudCameraPerspective == CameraPerspective.TOP_DOWN) {
            aimX = nx
            aimY = ny
          } else {
            val effYaw = effectiveCameraYawRad()
            aimX = cos(effYaw)
            aimY = sin(effYaw)
          }
        }
        val targetVx = nx * maxSpd * len.coerceAtMost(1f)
        val targetVy = ny * maxSpd * len.coerceAtMost(1f)
        val dirAlignment = playerVelX * targetVx + playerVelY * targetVy
        val accelRate = if (dirAlignment <= 0f) 8.0f else 6.0f
        val accelLerp = (1f - kotlin.math.exp(-accelRate * dt)).coerceIn(0.65f, 0.99f)
        playerVelX += (targetVx - playerVelX) * accelLerp
        playerVelY += (targetVy - playerVelY) * accelLerp
      } else {
        val stopDamp = kotlin.math.exp(-6.5f * dt)
        playerVelX *= stopDamp
        playerVelY *= stopDamp
        if (kotlin.math.abs(playerVelX) < 0.00005f) playerVelX = 0f
        if (kotlin.math.abs(playerVelY) < 0.00005f) playerVelY = 0f
      }

      // Integrate X then Y with Fortified Outer Borders & Internal Section Border Walls (passable via Checkpoint Gateways)
      val stepX = (playerVelX + dashVelX) * dt
      val stepY = (playerVelY + dashVelY) * dt
      val hitBorderWall = movePlayerWithWalls(stepX, stepY)
      if (hudInVehicle && activeVehicleSpec != null) {
        vehicleX = playerX
        vehicleY = playerY
        if (moving) {
          vehicleFacingAngle = atan2(playerVelY, playerVelX)
        }
      }
      if (hitBorderWall && (elapsedTicks - lastBorderWarnTick) > 220L) {
        lastBorderWarnTick = elapsedTicks
        postCallout("SECTION BORDER WALL • PASS VIA CHECKPOINT GATEWAY")
      }
      if (!isFlying && isOnRooftop && climbAnimTicks <= 0f) {
        val currentRoof = buildings.firstOrNull { b ->
          playerX in (b.x - 0.78f)..(b.x + b.width + 0.78f) && playerY in (b.y - 0.78f)..(b.y + b.height + 0.78f)
        }
        if (currentRoof != null) {
          rooftopBuildingId = currentRoof.id
        } else {
          val oldZ = playerZ
          isOnRooftop = false
          rooftopBuildingId = null
          if (!isGrounded || isGliding) {
            jumpOffsetZ = (oldZ - baseGroundZ).coerceAtLeast(0f)
          } else {
            postCallout("DROPPED DOWN FROM ROOFTOP TO STREET LEVEL")
          }
        }
      }
      if (!isFlying && isOnSkyPlatform && climbAnimTicks <= 0f) {
        val currentSky = isCoordOnSkyPlatform(playerX, playerY)
        if (currentSky != null) {
          skyPlatformId = currentSky.id
        } else {
          val oldZ = playerZ
          isOnSkyPlatform = false
          skyPlatformId = null
          if (!isGrounded || isGliding) {
            jumpOffsetZ = (oldZ - baseGroundZ).coerceAtLeast(0f)
          } else {
            postCallout("GLIDED DOWN FROM SKY PLATFORM TO STREET LEVEL")
          }
        }
      }

      val dashDamp = kotlin.math.exp(-0.274f * dt)
      dashVelX *= dashDamp
      dashVelY *= dashDamp
      if (kotlin.math.abs(dashVelX) < 0.00004f) dashVelX = 0f
      if (kotlin.math.abs(dashVelY) < 0.00004f) dashVelY = 0f
    }

    // Vertical Mobility (Normal Jump, Free Flight, Glide) & Spiritual Timers Integration
    val spiritCdMult = collectionLaunch.gameProfile.spiritHasteMult
    if (spiritFormCd > 0f) spiritFormCd = (spiritFormCd - dt * spiritCdMult).coerceAtLeast(0f)
    if (spiritStrikeCd > 0f) spiritStrikeCd = (spiritStrikeCd - dt * spiritCdMult).coerceAtLeast(0f)
    if (spiritPhaseTicks > 0f) spiritPhaseTicks = (spiritPhaseTicks - dt).coerceAtLeast(0f)
    if (isSpiritForm) {
      spiritFormTicks -= dt
      if (spiritFormTicks <= 0f) {
        isSpiritForm = false
        postCallout("ASTRAL SPIRIT FORM EXPIRED")
      } else {
        spiritManaRegenAccum += dt * spiritCdMult
        if (spiritManaRegenAccum >= 50f) {
          spiritManaRegenAccum = 0f
          hudShield = (hudShield + 2).coerceAtMost(effectiveMaxShield())
          if (manaCurrent < manaMax) {
            manaCurrent = (manaCurrent + 3).coerceAtMost(manaMax)
            hudMana = manaCurrent
          }
        }
      }
    }

    if (isFlying) {
      isGrounded = false
      val minSurfaceZ = if (isUnderground) -0.65f else terrainElevationAt(playerX, playerY)
      val maxFlightZ = if (isUnderground) -0.10f else 1.65f
      val climbRate = (if (isSpiritForm) 0.028f else 0.022f) * collectionLaunch.gameProfile.flightBoostMult
      if (kotlin.math.abs(flyVerticalInput) > 0.05f) {
        flyTargetZ = (flyTargetZ + flyVerticalInput * climbRate * dt).coerceIn(minSurfaceZ, maxFlightZ)
      } else {
        flyTargetZ = flyTargetZ.coerceIn(minSurfaceZ + 0.14f, maxFlightZ)
      }
      val floorBeneath = surfaceFloorBeneathPlayerZ(playerX, playerY, flyTargetZ + 0.05f)
      if (flyVerticalInput < -0.1f && flyTargetZ <= floorBeneath + 0.05f) {
        landFromFlight()
      } else {
        val hoverOsc = if (kotlin.math.abs(flyVerticalInput) <= 0.05f) sin(elapsedTicks * 0.08f) * 0.025f else 0f
        val desiredOffset = (flyTargetZ + hoverOsc - baseGroundZ).coerceAtLeast(0.05f)
        val zLerp = (1f - kotlin.math.exp(-0.32f * dt)).coerceIn(0.18f, 0.85f)
        jumpOffsetZ += (desiredOffset - jumpOffsetZ) * zLerp
        playerVelZ = flyVerticalInput * climbRate
        if (flyTargetZ >= 0.86f && isCoordOnSkyPlatform(playerX, playerY) != null) {
          ensureLayerGarrisonSpawned(0.95f)
        }
        if (elapsedTicks % 10L == 0L) {
          addSparkIfAllowed(playerX, playerY, if (isSpiritForm) Color(0xFF00E5FF) else Color(0xFFFFD54F), 6f)
        }
      }
    } else {
      if (jumpOffsetZ > 0.001f || playerVelZ != 0f) {
        isGrounded = false
        if (isGliding) {
          playerVelZ = -0.0024f * (1f / collectionLaunch.gameProfile.flightBoostMult.coerceAtLeast(0.8f)).coerceIn(0.60f, 1.0f)
          if (elapsedTicks % 8L == 0L) {
            addSparkIfAllowed(playerX, playerY, Color(0xFF80D8FF), 5f)
          }
        } else {
          playerVelZ -= 0.0022f * collectionLaunch.effectiveGravityScale * dt
        }
        val prevAbsZ = playerZ
        val nextAbsZ = prevAbsZ + playerVelZ * dt
        // Support landing on Sky Platforms or Rooftops when descending from above
        if (!isUnderground && playerVelZ < 0f && !isOnSkyPlatform && !isOnRooftop) {
          val skyUnder = if (prevAbsZ >= 0.90f && nextAbsZ <= 0.96f) isCoordOnSkyPlatform(playerX, playerY) else null
          val roofUnder = if (skyUnder == null && prevAbsZ >= 0.34f && nextAbsZ <= 0.40f) isCoordOnRooftop(playerX, playerY) else null
          if (skyUnder != null) {
            isOnSkyPlatform = true
            skyPlatformId = skyUnder.id
            jumpOffsetZ = 0f
            playerVelZ = 0f
            isGrounded = true
            isGliding = false
            ensureLayerGarrisonSpawned(0.95f)
            postCallout("TOUCHED DOWN ON ${skyUnder.name.uppercase()}!")
          } else if (roofUnder != null) {
            isOnRooftop = true
            rooftopBuildingId = roofUnder.id
            jumpOffsetZ = 0f
            playerVelZ = 0f
            isGrounded = true
            isGliding = false
            postCallout("TOUCHED DOWN ON ${roofUnder.name.uppercase()} ROOFTOP!")
          }
        }
        if (!isGrounded) {
          jumpOffsetZ = (jumpOffsetZ + playerVelZ * dt).coerceAtLeast(0f)
          if (jumpOffsetZ <= 0.001f) {
            jumpOffsetZ = 0f
            playerVelZ = 0f
            isGrounded = true
            isGliding = false
            addSparkIfAllowed(playerX, playerY, Color(0xFFB0BEC5), 8f)
          }
        }
      } else {
        jumpOffsetZ = 0f
        playerVelZ = 0f
        isGrounded = true
        isGliding = false
      }
    }

    // Perspective Camera Yaw Steering (Top-Down returns North-up; 1P/3P supports free camera orbit unless locked to aim)
    if (hudCameraPerspective == CameraPerspective.TOP_DOWN) {
      cameraYawRad = -PI.toFloat() * 0.5f
    } else if (hudCameraPerspective == CameraPerspective.FIRST_PERSON) {
      if (hudCameraLockToAim && manualCameraHoldTicks <= 0f && touchAimActive) {
        val targetYaw = atan2(aimY, aimX)
        var diff = targetYaw - cameraYawRad
        while (diff > PI.toFloat()) diff -= 2f * PI.toFloat()
        while (diff < -PI.toFloat()) diff += 2f * PI.toFloat()
        cameraYawRad += diff * (0.28f * dt).coerceAtMost(0.40f)
      } else {
        val effYaw = effectiveCameraYawRad()
        aimX = cos(effYaw)
        aimY = sin(effYaw)
      }
    } else if (hudCameraLockToAim && manualCameraHoldTicks <= 0f && touchAimActive) {
      val aimAng = atan2(aimY, aimX)
      var diff = aimAng - cameraYawRad
      while (diff > PI.toFloat()) diff -= 2f * PI.toFloat()
      while (diff < -PI.toFloat()) diff += 2f * PI.toFloat()
      cameraYawRad += diff * (0.05f * dt).coerceAtMost(0.25f)
    }

    // Track current map section & announce section changes
    if (isUnderground) {
      val chamber = when {
        playerX in 10.5f..13.5f && playerY in 10.5f..13.5f -> "Central Command & Holo-Mainframe"
        playerY < 8.0f -> "North Geothermal Armory"
        playerY > 16.0f -> "South Power Reactor"
        playerX < 8.0f -> "West Transit Subway"
        else -> "East Conduit Terminal"
      }
      val ugSecName = "Underground Vault • $chamber"
      if (hudCurrentSectionName != ugSecName) hudCurrentSectionName = ugSecName
      hudCurrentPlaceName = "Subterranean: $chamber"
    } else if (isOnSkyPlatform) {
      val curSky = isCoordOnSkyPlatform(playerX, playerY)
      val skyName = "Sky Realm • ${curSky?.name ?: "Aerial Catwalk"}"
      if (hudCurrentSectionName != skyName) hudCurrentSectionName = skyName
      hudCurrentPlaceName = "Sky Realm: ${curSky?.name ?: "Catwalk"}"
    } else {
      val curSection = sectionAt(playerX, playerY)
      if (hudCurrentSectionName != curSection.name) {
        hudCurrentSectionName = curSection.name
      }
      if (lastAnnouncedSectionId != curSection.id) {
        lastAnnouncedSectionId = curSection.id
        hudCurrentPlaceName = "${curSection.biomeTag}: ${curSection.name}"
        postCallout("ENTERING ${curSection.biomeTag}: ${curSection.name.uppercase()}")
      }
    }

    // Butter-smooth damped camera tracking with perspective lead/pull and zero lag
    val camLead = when (hudCameraPerspective) {
      CameraPerspective.FIRST_PERSON -> 0.07f
      CameraPerspective.THIRD_PERSON -> -0.04f
      CameraPerspective.TOP_DOWN -> 0f
    }
    val leadYaw = effectiveCameraYawRad()
    val targetCamX = playerX - 0.5f + cos(leadYaw) * camLead
    val targetCamY = playerY - 0.5f + sin(leadYaw) * camLead
    val camFollow = (1f - kotlin.math.exp(-0.65f * dt)).coerceIn(0.15f, 0.90f)
    camX += (targetCamX - camX) * camFollow
    camY += (targetCamY - camY) * camFollow

    // Outer Frontier Zone near perimeter borders -> high-tier border crates!
    val outer = playerX < 1.25f || playerX > ARENA_WORLD_SIZE - 1.25f || playerY < 1.25f || playerY > ARENA_WORLD_SIZE - 1.25f
    if (hudInOuterFrontier != outer) hudInOuterFrontier = outer
    if (outer) {
      if (!enteredOuterFrontierOnce) {
        enteredOuterFrontierOnce = true
        postCallout("PERIMETER FRONTIER REACHED! BORDER FORTIFICATIONS & HIGH-TIER LOOT")
      }
      frontierSpawnAccum += dt
      if (frontierSpawnAccum >= 300f) {
        frontierSpawnAccum = 0f
        if (lootCrates.count { !it.opened } < 12) {
          val (cx, cy) = findSafeSpawnCoords(0.50f, 0.82f, margin = 0.35f, avoidBuildings = false)
          val rarity = rollDropRarity(minRank = 5)
          lootCrates.add(
            ArenaLootCrate(
              id = "crate_dyn_${elapsedTicks}",
              x = cx,
              y = cy,
              rarity = rarity,
              fromHazard = true,
            )
          )
        }
      }
    }

    // Auto-collect closely touched Easter Eggs & Loot Crates + compute rich HUD Interact Prompt
    for (ci in 0 until catEasterEggs.size) {
      val cat = catEasterEggs.getOrNull(ci) ?: continue
      if (!cat.found && (cat.x - playerX) * (cat.x - playerX) + (cat.y - playerY) * (cat.y - playerY) <= 0.08f * 0.08f) discoverCat(cat)
    }
    for (di in 0 until dogEasterEggs.size) {
      val dog = dogEasterEggs.getOrNull(di) ?: continue
      if (!dog.found && (dog.x - playerX) * (dog.x - playerX) + (dog.y - playerY) * (dog.y - playerY) <= 0.08f * 0.08f) discoverDog(dog)
    }
    for (ei in 0 until drawingEasterEggs.size) {
      val egg = drawingEasterEggs.getOrNull(ei) ?: continue
      if (!egg.found && (egg.x - playerX) * (egg.x - playerX) + (egg.y - playerY) * (egg.y - playerY) <= 0.08f * 0.08f) discoverDrawingEasterEgg(egg)
    }
    for (li in 0 until lootCrates.size) {
      val crate = lootCrates.getOrNull(li) ?: continue
      if (!crate.opened && (crate.x - playerX) * (crate.x - playerX) + (crate.y - playerY) * (crate.y - playerY) <= 0.075f * 0.075f) openLootCrate(crate)
    }

    val onSurfaceNow = !isUnderground && !isOnSkyPlatform && !isOnRooftop
    val nearUnbreachedBld = if (onSurfaceNow) buildings.firstOrNull { b ->
      !b.explored && playerX in (b.x - 0.10f)..(b.x + b.width + 0.10f) && playerY in (b.y - 0.10f)..(b.y + b.height + 0.10f)
    } else null
    val nearDoorwayBld = if (onSurfaceNow) buildings.firstOrNull { b ->
      !(playerX in b.x..(b.x + b.width) && playerY in b.y..(b.y + b.height)) &&
        playerX in (b.x - 0.14f)..(b.x + b.width * 0.66f) &&
        playerY in (b.y + b.height - 0.02f)..(b.y + b.height + 0.26f)
    } else null
    var bestLadderPromptDistSq = Float.MAX_VALUE
    val nearLadderBld = if (onSurfaceNow) {
      var bestB: ArenaBuilding? = null
      for (bi in 0 until buildings.size) {
        val b = buildings.getOrNull(bi) ?: continue
        val insideThis = playerX in b.x..(b.x + b.width) && playerY in b.y..(b.y + b.height)
        if (insideThis) continue
        val ladderWx = b.x + b.width * 0.84f
        val frontLadderWy = b.y + b.height + 0.04f
        val backLadderWy = b.y - 0.04f
        val ldx = playerX - ladderWx
        val dSq = minOf(
          ldx * ldx + (playerY - frontLadderWy) * (playerY - frontLadderWy),
          ldx * ldx + (playerY - backLadderWy) * (playerY - backLadderWy),
        )
        if (dSq <= 0.56f * 0.56f && dSq < bestLadderPromptDistSq) {
          bestLadderPromptDistSq = dSq
          bestB = b
        }
      }
      bestB
    } else null
    var bestUgPromptDistSq = Float.MAX_VALUE
    val nearUgPortal = run {
      var bestUg: ArenaUndergroundPortal? = null
      for (ui in 0 until undergroundPortals.size) {
        val ug = undergroundPortals.getOrNull(ui) ?: continue
        val r = if (isUnderground) ug.triggerRadius + 0.50f else ug.triggerRadius + 0.25f
        val dSq = (playerX - ug.x) * (playerX - ug.x) + (playerY - ug.y) * (playerY - ug.y)
        if (dSq <= r * r && dSq < bestUgPromptDistSq) {
          bestUgPromptDistSq = dSq
          bestUg = ug
        }
      }
      bestUg
    }
    var bestZipPromptDistSq = Float.MAX_VALUE
    val nearZipLine = zipLines.firstOrNull { z ->
      val d1 = (z.x1 - playerX) * (z.x1 - playerX) + (z.y1 - playerY) * (z.y1 - playerY)
      val d2 = (z.x2 - playerX) * (z.x2 - playerX) + (z.y2 - playerY) * (z.y2 - playerY)
      val dSq = minOf(d1, d2)
      if (dSq <= 0.28f * 0.28f) {
        if (dSq < bestZipPromptDistSq) bestZipPromptDistSq = dSq
        true
      } else false
    }
    val insideExploredBld = if (onSurfaceNow) buildings.firstOrNull { b ->
      b.explored && playerX in b.x..(b.x + b.width) && playerY in b.y..(b.y + b.height)
    } else null
    val nearSkyLadder = skyLadders.firstOrNull { sl ->
      (playerX - sl.x) * (playerX - sl.x) + (playerY - sl.y) * (playerY - sl.y) <= 0.85f * 0.85f
    }
    val nearGravPad = onSurfaceNow && (
      ((playerX - 12.0f) * (playerX - 12.0f) + (playerY - 10.1f) * (playerY - 10.1f) <= 0.65f * 0.65f) ||
        ((playerX - 4.5f) * (playerX - 4.5f) + (playerY - 12.0f) * (playerY - 12.0f) <= 0.65f * 0.65f) ||
        ((playerX - 19.5f) * (playerX - 19.5f) + (playerY - 12.0f) * (playerY - 12.0f) <= 0.65f * 0.65f)
      )
    var nearPrompt: String? = null
    if (isOnSkyPlatform) {
      nearPrompt = when {
        nearSkyLadder != null -> "DESCEND SKY LADDER ↓"
        (playerX - 12.0f) * (playerX - 12.0f) + (playerY - 12.0f) * (playerY - 12.0f) <= 0.75f * 0.75f -> "CALIBRATE SKY RADAR"
        else -> "GLIDE DOWN ↓"
      }
    } else if (isOnRooftop) {
      nearPrompt = "CLIMB DOWN"
    } else if (isUnderground) {
      nearPrompt = when {
        (playerX - 12.0f) * (playerX - 12.0f) + (playerY - 12.0f) * (playerY - 12.0f) <= 0.80f * 0.80f -> "ACCESS MAINFRAME"
        nearUgPortal != null -> "EXIT SURFACE ↑"
        kotlin.math.abs(playerX - 12.0f) <= 1.6f && (kotlin.math.abs(playerY - 6.0f) <= 0.9f || kotlin.math.abs(playerY - 18.0f) <= 0.9f) -> "TAP GEOTHERMAL CORE"
        else -> "FOLLOW TUNNEL TO EXIT"
      }
    } else if (nearSkyLadder != null) {
      nearPrompt = "CLIMB TO SKY PLATFORM ↑"
    } else if (nearGravPad) {
      nearPrompt = "GRAV-LAUNCH TO SKY ↑"
    } else if (insideExploredBld != null) {
      nearPrompt = when {
        insideExploredBld.interiorRestockCdTicks <= 0f -> "INTERIOR CACHE"
        playerY >= insideExploredBld.y + insideExploredBld.height * 0.65f -> "EXIT BUILDING"
        else -> "CACHE ${(insideExploredBld.interiorRestockCdTicks / 60f).toInt() + 1}S"
      }
    } else if (nearUgPortal != null && (nearLadderBld == null || bestUgPromptDistSq <= bestLadderPromptDistSq)) {
      nearPrompt = "ENTER BUNKER"
    } else if (nearZipLine != null && (nearLadderBld == null || bestZipPromptDistSq < bestLadderPromptDistSq)) {
      nearPrompt = "ZIPLINE"
    } else if (nearDoorwayBld != null && (nearDoorwayBld.explored || nearDoorwayBld.breachProgress >= 1f)) {
      nearPrompt = "ENTER ${nearDoorwayBld.name.take(9).uppercase()}"
    } else if (nearLadderBld != null) {
      nearPrompt = "CLIMB LADDER"
    } else if (nearUgPortal != null) {
      nearPrompt = "ENTER BUNKER"
    } else if (nearDoorwayBld != null) {
      nearPrompt = "ENTER ${nearDoorwayBld.name.take(9).uppercase()}"
    } else if (nearUnbreachedBld != null) {
      nearPrompt = "BREACH ${(nearUnbreachedBld.breachProgress * 100f).toInt()}%"
    } else if (nearZipLine != null) {
      nearPrompt = "ZIPLINE"
    } else if (portals.any { (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) <= 0.28f * 0.28f }) {
      nearPrompt = if (teleportCooldownTicks <= 0f) "PORTAL" else "PORTAL CD"
    } else if (teleporters.any { (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) <= 0.28f * 0.28f }) {
      nearPrompt = if (teleportCooldownTicks <= 0f) "TELEPORT" else "TELEPORT CD"
    } else if (dogEasterEggs.any { !it.found && (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) <= 0.26f * 0.26f }) {
      nearPrompt = "PET DOG"
    } else if (drawingEasterEggs.any { !it.found && (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) <= 0.26f * 0.26f }) {
      nearPrompt = "RELIC EGG"
    } else if (catEasterEggs.any { !it.found && (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) <= 0.26f * 0.26f }) {
      nearPrompt = "PET CAT"
    } else if (lootCrates.any { !it.opened && (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) <= 0.26f * 0.26f }) {
      nearPrompt = "OPEN CRATE"
    } else {
      val st = worldStations.firstOrNull { (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) <= 0.26f * 0.26f }
      if (st != null) {
        nearPrompt = when (st.kind) {
          ArenaStationKind.PACK_A_PUNCH -> "PACK MACHINE"
          ArenaStationKind.PERK_MACHINE -> "DRINK PERK"
          ArenaStationKind.AMMO_CRATE -> "AMMO CRATE"
          ArenaStationKind.MYSTERY_BOX -> "MYSTERY BOX"
          ArenaStationKind.TERMINAL_COMPUTER -> "ACCESS COMPUTER"
        }
      } else if (ridingTransitUnit != null) {
        nearPrompt = "EXIT TRANSIT"
      } else {
        val nearTu = transitUnits.firstOrNull { (it.currentX() - playerX) * (it.currentX() - playerX) + (it.currentY() - playerY) * (it.currentY() - playerY) <= 0.32f * 0.32f }
        val nearPv = worldParkedVehicles.firstOrNull { (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) <= 0.32f * 0.32f }
        val nearAmb = ambientNonDrivableVehicles.firstOrNull { (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) <= 0.24f * 0.24f }
        val nearTrap = traps.firstOrNull { it.cooldownTicks <= 0f && (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) <= 0.30f * 0.30f }
        val nearProp = structureProps.firstOrNull { it.interactCdTicks <= 0f && (it.x - playerX) * (it.x - playerX) + (it.y - playerY) * (it.y - playerY) <= 0.32f * 0.32f }
        val curVehPrompt = activeVehicleSpec
        when {
          nearTu != null -> nearPrompt = "RIDE ${nearTu.kind.label.take(7).uppercase()}"
          nearPv != null -> nearPrompt = "BOARD ${nearPv.spec.vehicleType.take(7).uppercase()}"
          insideCamp -> nearPrompt = "REST CAMP"
          !hudInVehicle && curVehPrompt != null &&
            (vehicleX - playerX) * (vehicleX - playerX) + (vehicleY - playerY) * (vehicleY - playerY) <= 0.30f * 0.30f -> {
            nearPrompt = "DRIVE ${curVehPrompt.name.take(7).uppercase()}"
          }
          nearTrap != null -> nearPrompt = "ARM ${nearTrap.kind.label.take(5).uppercase()} TRAP"
          nearProp != null -> nearPrompt = propPromptActionLabel(nearProp.kind)
          nearAmb != null -> nearPrompt = "${nearAmb.kind.label.take(8).uppercase()} (PARKED)"
        }
      }
    }
    if (hudNearbyPrompt != nearPrompt) hudNearbyPrompt = nearPrompt

    // Vacuum Bot companion orbit + auto suction of nearby pickups/drops/orbs
    val vacAngle = animRad(0.055f)
    vacuumBotX = playerX + cos(vacAngle) * 0.068f
    vacuumBotY = playerY + sin(vacAngle) * 0.068f

    // Destiny Robot Ghost Companion hovering orbit on opposite shoulder
    val ghostAngle = animRad(0.042f, PI.toFloat())
    robotGhostX = playerX + cos(ghostAngle) * 0.062f
    robotGhostY = playerY + sin(ghostAngle) * 0.062f - 0.018f

    // Active Building Exploration, Interior Cutaway & Timed Breaching
    var insideBuilding: String? = null
    var insideId: String? = null
    val areaTurretLvl = progression.areaState().defenseTurretTier
    for (bi in 0 until buildings.size) {
      val b = buildings.getOrNull(bi) ?: continue
      if (b.interiorRestockCdTicks > 0f) {
        b.interiorRestockCdTicks = (b.interiorRestockCdTicks - dt).coerceAtLeast(0f)
      }
      val playerOnSurface = !isUnderground && !isOnSkyPlatform
      if (playerOnSurface && playerX in b.x..(b.x + b.width) && playerY in b.y..(b.y + b.height)) {
        insideId = b.id
        if (!b.explored) {
          if (!b.guardWaveSpawned && hostiles.size < 54) {
            b.guardWaveSpawned = true
            val guardRoundMult = 1.0f + (hudWave - 1L).coerceAtLeast(0L) * 0.35f + (hudWave * hudWave * 0.03f)
            repeat(2) { gi ->
              val gHp = ((8 + hudWave.toInt() * 4) * guardRoundMult).roundToInt().coerceAtLeast(8)
              val gArmor = if (gi == 0) (4 + hudWave.toInt()).coerceAtLeast(4) else 0
              val prefAng = if (gi == 0) 0.45f else (PI.toFloat() - 0.45f)
              val (gx, gy) = findSafeSpawnCoords(0.52f, 0.84f, margin = 0.30f, preferredAngle = prefAng, avoidBuildings = true)
              hostiles.add(
                ArenaHostile(
                  x = gx,
                  y = gy,
                  hp = gHp,
                  maxHp = gHp,
                  speed = (0.0026f + hudWave * 0.00018f).coerceAtMost(0.0056f),
                  isElite = gi == 0,
                  archetype = chooseArchetype(world.id, hudWave, bi + gi),
                  armor = gArmor,
                  maxArmor = gArmor,
                )
              )
            }
            postCallout("BREACHING ${b.name.uppercase()} — HOLD GROUND OR TAP USE!")
          }
          b.breachProgress = (b.breachProgress + 0.0055f * dt).coerceAtMost(1f)
          insideBuilding = "${b.name} (${(b.breachProgress * 100f).toInt()}%)"
          if (b.breachProgress >= 1f) {
            completeBuildingBreach(b)
            insideBuilding = b.name
          }
        } else {
          insideBuilding = "INSIDE: ${b.name}"
        }
      }
      // Building defense turret fires when hostiles approach
      b.turretCooldownTicks -= dt
      if (b.turretCooldownTicks <= 0f && hostiles.isNotEmpty()) {
        b.turretCooldownTicks = (90f - areaTurretLvl * 5f).coerceAtLeast(35f)
        val cx = b.x + b.width * 0.5f
        val cy = b.y + b.height * 0.5f
        val target = hostiles.firstOrNull { (it.x - cx) * (it.x - cx) + (it.y - cy) * (it.y - cy) < 0.45f * 0.45f }
        if (target != null && bolts.size < 78) {
          val dx = target.x - cx
          val dy = target.y - cy
          val d = sqrt(dx * dx + dy * dy).coerceAtLeast(0.001f)
          addBoltIfAllowed(ArenaBolt(cx, cy, (dx / d) * 0.022f, (dy / d) * 0.022f, 45f, true, false, 0, 2 + areaTurretLvl, b.accentColor))
        }
      }
    }
    if (hudActiveBuildingName != insideBuilding) hudActiveBuildingName = insideBuilding
    if (hudInsideBuildingId != insideId) hudInsideBuildingId = insideId

    // Multiplayer Mode Live Mechanics (Domination A/B/C, Hardpoint Rotation, Attack of the Undead Timer)
    if (modeId == "mp_domination" && controlZones.isNotEmpty()) {
      for (zi in 0 until controlZones.size) {
        val cz = controlZones[zi]
        val dSq = (playerX - cz.x) * (playerX - cz.x) + (playerY - cz.y) * (playerY - cz.y)
        val enemyNear = hostiles.any { (it.x - cz.x) * (it.x - cz.x) + (it.y - cz.y) * (it.y - cz.y) <= cz.radius * cz.radius }
        if (dSq <= cz.radius * cz.radius) {
          cz.captureProgress = (cz.captureProgress + 0.012f * dt).coerceIn(-1f, 1f)
          if (cz.captureProgress >= 1f && cz.ownerTeam != 1) {
            cz.ownerTeam = 1
            hudScore += 200L
            postCallout("CAPTURED ${cz.label}! (+200)")
          }
        } else if (enemyNear) {
          cz.captureProgress = (cz.captureProgress - 0.005f * dt).coerceIn(-1f, 1f)
          if (cz.captureProgress <= -1f) cz.ownerTeam = -1
        }
      }
      mpBotScoreAccum += dt
      if (mpBotScoreAccum >= 75f) {
        mpBotScoreAccum = 0f
        val allyCaps = controlZones.count { it.ownerTeam == 1 }
        val enemyCaps = controlZones.count { it.ownerTeam == -1 }
        hudMpScoreAlly += allyCaps * 2
        hudMpScoreEnemy += enemyCaps * 2
        hudMpZoneSummary = controlZones.joinToString(" ") { z ->
          val tag = if (z.ownerTeam == 1) "+" else if (z.ownerTeam == -1) "-" else "="
          "${z.label.takeLast(1)}$tag"
        }
        if (hudMpScoreAlly >= hudMpTargetScore && !hudExtractedSuccess) {
          hudExtractedSuccess = true
          hudRunEnded = true
          postCallout("DOMINATION VICTORY! $hudMpScoreAlly - $hudMpScoreEnemy")
        }
      }
    } else if (modeId == "mp_hardpoint" && controlZones.isNotEmpty()) {
      mpHardpointRotateTicks += dt
      if (mpHardpointRotateTicks >= 900f) {
        mpHardpointRotateTicks = 0f
        mpHardpointActiveIndex = (mpHardpointActiveIndex + 1) % controlZones.size
        controlZones.forEachIndexed { idx, cz -> cz.isActiveHardpoint = idx == mpHardpointActiveIndex }
        postCallout("HARDPOINT MOVED TO ${controlZones[mpHardpointActiveIndex].label}!")
      }
      val activeHp = controlZones.getOrNull(mpHardpointActiveIndex)
      if (activeHp != null) {
        val hpDx = playerX - activeHp.x
        val hpDy = playerY - activeHp.y
        val inZone = hpDx * hpDx + hpDy * hpDy <= activeHp.radius * activeHp.radius
        activeHp.ownerTeam = if (inZone) 1 else 0
        mpBotScoreAccum += dt
        if (mpBotScoreAccum >= 45f) {
          mpBotScoreAccum = 0f
          if (inZone) {
            hudMpScoreAlly += 2
            hudScore += 35L
          } else {
            hudMpScoreEnemy += 1
          }
          hudMpZoneSummary = activeHp.label
          if (hudMpScoreAlly >= hudMpTargetScore && !hudExtractedSuccess) {
            hudExtractedSuccess = true
            hudRunEnded = true
            postCallout("HARDPOINT VICTORY! $hudMpScoreAlly - $hudMpScoreEnemy")
          }
        }
      }
    } else if (modeId == "mp_attack_undead") {
      mpInfectTicksRemaining = (mpInfectTicksRemaining - dt).coerceAtLeast(0f)
      val secLeft = (mpInfectTicksRemaining / 60f).toInt()
      if (hudMpInfectSecLeft != secLeft) hudMpInfectSecLeft = secLeft
      if (mpInfectTicksRemaining <= 0f && !hudExtractedSuccess) {
        hudExtractedSuccess = true
        hudRunEnded = true
        postCallout("SURVIVED ATTACK OF THE UNDEAD! VICTORY!")
      }
    } else if (modeId == "mp_tdm" || modeId == "mp_kill_confirmed") {
      mpBotScoreAccum += dt
      if (mpBotScoreAccum >= 180f) {
        mpBotScoreAccum = 0f
        val alliedBots = arenaBots.count { it.isAllied && it.hp > 0 }
        val rivalBots = arenaBots.count { !it.isAllied && it.hp > 0 }
        if (alliedBots > 0 && Random.nextFloat() < 0.45f) hudMpScoreAlly++
        if (rivalBots > 0 && Random.nextFloat() < 0.35f) hudMpScoreEnemy++
        if (hudMpScoreAlly >= hudMpTargetScore && !hudExtractedSuccess) {
          hudExtractedSuccess = true
          hudRunEnded = true
        }
      }
    }

    // Electric & Fire Traps automatic proximity trigger & shock/burn damage
    val scoreMultForTraps = if (doubleEssenceTicks > 0f) 2L else 1L
    val trapCdRate = if (hudActiveEventKind == ArenaDynamicEventKind.WORLD_KINETIC_STORM) supportRateMult * 2.0f else supportRateMult
    for (ti in 0 until traps.size) {
      val trap = traps.getOrNull(ti) ?: continue
      if (trap.cooldownTicks > 0f) trap.cooldownTicks = (trap.cooldownTicks - dt * trapCdRate).coerceAtLeast(0f)
      if (trap.activeTicks > 0f) trap.activeTicks = (trap.activeTicks - dt).coerceAtLeast(0f)

      val rSq = trap.radius * trap.radius
      val hIterT = hostiles.iterator()
      var triggeredNow = false
      trap.damageAccumTicks += dt
      val trapStrikeNow = trap.damageAccumTicks >= 12f
      if (trapStrikeNow) trap.damageAccumTicks -= 12f
      while (hIterT.hasNext()) {
        val h = hIterT.next()
        val dx = h.x - trap.x
        val dy = h.y - trap.y
        if (dx * dx + dy * dy <= rSq && (trap.activeTicks > 0f || trap.cooldownTicks <= 0f)) {
          triggeredNow = true
          if (trapStrikeNow) {
            val tDmgType = if (trap.kind == ArenaTrapKind.ELECTRIC) ArenaDamageType.ENERGY else ArenaDamageType.THERMAL
            applyDamageToHostile(h, 2 + loadout.trapDamageBonus / 2, tDmgType)
            addArcIfAllowed(trap.x, trap.y, h.x, h.y, trap.kind.color, 12f)
            if (h.hp <= 0) {
              hIterT.remove()
              trapKillsCount++
              onHostileDefeated(h, scoreMultForTraps)
            }
          }
        }
      }
      if (triggeredNow && trap.cooldownTicks <= 0f) {
        trap.activeTicks = 150f
        trap.cooldownTicks = 240f
      }
    }

    // Auto-fire / Touch-drag fire
    if ((hudAutoFire && hostiles.isNotEmpty()) || touchAimActive) {
      fireAutoTicker -= dt * playerEventFireRateMult() * collectionLaunch.effectiveFireRateMult
      if (fireAutoTicker <= 0f) {
        fireVolley()
        val effCadence = (loadout.fireCadenceTicks / (inGameFireRateMult * collectionLaunch.effectiveFireRateMult).coerceAtLeast(0.75f)).coerceAtLeast(1.4f)
        fireAutoTicker = if (overdriveTicks > 0f) effCadence * 0.65f else effCadence
      }
    }

    // AI Squad & Lobby Bots Movement and Tactical Fire (section-aware + spatially throttled for 100-250P lobbies)
    if (arenaBots.isNotEmpty()) {
      val botDiff = progression.lobbyConfig.botDifficulty
      val hardcoreBotScale = if (matchRules.friendlyFire) 1.35f else 1.0f
      val botDmgMult = botDiff.damageScale * (1f + (progression.botDamageBoostPct + progression.clan.botDamageBoost) / 100f) * hardcoreBotScale
      val botLerp = (1f - kotlin.math.exp(-0.085f * dt)).coerceIn(0.015f, 0.72f)
      val farLerp = (1f - kotlin.math.exp(-0.085f * dt * 5f)).coerceIn(0.05f, 0.85f)
      val activeRadiusSq = 5.2f * 5.2f
      val combatRadiusSq = 3.2f * 3.2f
      val sepRangeSq = 4.2f * 4.2f
      for (bi in 0 until arenaBots.size) {
        val bot = arenaBots.getOrNull(bi) ?: continue
        if (bot.hp <= 0) continue
        val dpx = bot.x - playerX
        val dpy = bot.y - playerY
        val dPlayerSq = dpx * dpx + dpy * dpy
        val isFar = !bot.isAllied && dPlayerSq > activeRadiusSq
        if (isFar && (elapsedTicks + bi) % 5L != 0L) continue

        val stepDt = if (isFar) dt * 5f else dt
        bot.roamAngle = (bot.roamAngle + 0.018f * stepDt) % (2f * PI.toFloat())
        val anchorX = if (bot.isAllied) playerX else bot.homeX
        val anchorY = if (bot.isAllied) playerY else bot.homeY
        val orbitR = if (bot.isAllied) 0.24f + (bi % 3) * 0.06f else 0.55f + (bi % 4) * 0.14f
        val targetX = anchorX + cos(bot.roamAngle + bi * 0.9f) * orbitR
        val targetY = anchorY + sin(bot.roamAngle + bi * 0.9f) * orbitR
        val moveDx = targetX - bot.x
        val moveDy = targetY - bot.y
        val lerpFac = if (isFar) farLerp else botLerp
        var stepBx = moveDx * lerpFac
        var stepBy = moveDy * lerpFac

        // Soft separation only for bots within active arena neighborhood (eliminates 250x250 O(N^2) overhead)
        if (dPlayerSq <= sepRangeSq) {
          val minPlayerSep = 0.15f
          if (dPlayerSq < minPlayerSep * minPlayerSep && dPlayerSq > 0.00001f) {
            val pDist = sqrt(dPlayerSq)
            val push = (minPlayerSep - pDist) * 0.45f
            stepBx += (dpx / pDist) * push
            stepBy += (dpy / pDist) * push
          }
          val minBotSep = 0.11f
          val minBotSepSq = minBotSep * minBotSep
          for (bj in 0 until arenaBots.size) {
            if (bj == bi) continue
            val other = arenaBots.getOrNull(bj) ?: continue
            val odx = bot.x - other.x
            if (odx > minBotSep || odx < -minBotSep) continue
            val ody = bot.y - other.y
            if (ody > minBotSep || ody < -minBotSep) continue
            val oDistSq = odx * odx + ody * ody
            if (oDistSq < minBotSepSq) {
              if (oDistSq > 0.00001f) {
                val oDist = sqrt(oDistSq)
                val push = (minBotSep - oDist) * 0.35f
                stepBx += (odx / oDist) * push
                stepBy += (ody / oDist) * push
              } else {
                val ang = (bi * 2.094f) + bj * 0.7f
                stepBx += cos(ang) * (minBotSep * 0.25f)
                stepBy += sin(ang) * (minBotSep * 0.25f)
              }
            }
          }
        }
        val (nxB, nyB) = moveNpcWithWalls(bot.x, bot.y, stepBx, stepBy, margin = 0.20f)
        bot.x = nxB
        bot.y = nyB

        // Only run target scan & fire bolts for nearby/allied bots within visible combat range
        if (dPlayerSq <= combatRadiusSq || bot.isAllied) {
          bot.fireCdTicks -= dt * botDiff.fireRateScale
          if (bot.fireCdTicks <= 0f && bolts.size < 75 && hostiles.isNotEmpty()) {
            var nearestHostile: ArenaHostile? = null
            var bestDistSq = 2.6f * 2.6f
            for (hi in 0 until hostiles.size) {
              val h = hostiles.getOrNull(hi) ?: continue
              val dx = h.x - bot.x
              if (dx > 2.6f || dx < -2.6f) continue
              val dy = h.y - bot.y
              if (dy > 2.6f || dy < -2.6f) continue
              val dSq = dx * dx + dy * dy
              if (dSq < bestDistSq) {
                bestDistSq = dSq
                nearestHostile = h
              }
            }
            if (nearestHostile != null) {
              bot.fireCdTicks = 34f
              val aimDx = nearestHostile.x - bot.x
              val aimDy = nearestHostile.y - bot.y
              val dist = sqrt(aimDx * aimDx + aimDy * aimDy).coerceAtLeast(0.001f)
              addBoltIfAllowed(
                ArenaBolt(
                  x = bot.x,
                  y = bot.y,
                  vx = (aimDx / dist) * 0.022f,
                  vy = (aimDy / dist) * 0.022f,
                  life = 52f,
                  isSupercharged = bot.isAllied,
                  pierceLeft = 0,
                  damage = (2f * botDmgMult).roundToInt().coerceAtLeast(1),
                  color = bot.color,
                  damageType = if (bot.isAllied) ArenaDamageType.ENERGY else ArenaDamageType.KINETIC,
                )
              )
            } else {
              bot.fireCdTicks = 12f
            }
          }
        }
      }
    }

    // Active Healing Cat Companions (Tom, Felix, Jeffery) Orbiting & Multi-Target Healing Pulses
    if (activeHealingCats.isNotEmpty()) {
      val plushHealBoostMult = 1f + (progression.stuffedTotals().bonusHealPct / 100f)
      val catCount = activeHealingCats.size
      for (ci in 0 until catCount) {
        val cat = activeHealingCats.getOrNull(ci) ?: continue
        if (cat.pulseAnimTicks > 0f) cat.pulseAnimTicks = (cat.pulseAnimTicks - dt).coerceAtLeast(0f)
        val orbitAng = animRad(0.042f, ci * (2f * PI.toFloat() / catCount.coerceAtLeast(1)))
        val targetCatX = (playerX + cos(orbitAng) * 0.145f).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
        val targetCatY = (playerY + sin(orbitAng) * 0.145f).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
        val catFollow = (1f - kotlin.math.exp(-0.22f * dt)).coerceIn(0.04f, 0.80f)
        cat.x = (cat.x + (targetCatX - cat.x) * catFollow).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
        cat.y = (cat.y + (targetCatY - cat.y) * catFollow).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
        val cpdx = cat.x - playerX
        val cpdy = cat.y - playerY
        val cpdSq = cpdx * cpdx + cpdy * cpdy
        if (cpdSq < 0.11f * 0.11f && cpdSq > 0.00001f) {
          val cpd = sqrt(cpdSq)
          cat.x = (playerX + (cpdx / cpd) * 0.11f).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
          cat.y = (playerY + (cpdy / cpd) * 0.11f).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
        }

        cat.healCooldownTicks -= dt * supportRateMult
        if (cat.healCooldownTicks <= 0f) {
          val catLv = progression.catCompanionLevel(cat.spec.id)
          cat.healCooldownTicks = ((cat.spec.pulseIntervalSec * 60f) * (1f - ((catLv - 1) * 0.03f)).coerceIn(0.45f, 1.0f)).coerceAtLeast(55f)
          cat.pulseAnimTicks = 26f
          val rawHeal = ((cat.spec.baseHealPerPulse + catLv * 5) * plushHealBoostMult).roundToInt().coerceAtLeast(12)
          val maxShd = effectiveMaxShield()
          val prevShd = hudShield
          hudShield = (hudShield + rawHeal).coerceAtMost(maxShd)
          var healedTotal = (hudShield - prevShd).coerceAtLeast(rawHeal / 2)

          // Jeffery cleanses fire & frost; Tom & Tom's Twin repair Citadel Base HP; Zeena (Orange Cat) sparks Overdrive Surge; Felix boosts Mana regen
          if (cat.spec.id == "cat_jeffery_bobtail") {
            playerBurnTicks = 0f
            playerCryoSlowTicks = 0f
          }
          if ((cat.spec.id == "cat_tom_tabby" || cat.spec.id == "cat_tom_twin") && hudBaseHp < hudBaseMaxHp) {
            val baseFix = (12 + catLv * 4).coerceAtMost(hudBaseMaxHp - hudBaseHp)
            hudBaseHp += baseFix
            healedTotal += baseFix
          }
          if (cat.spec.id == "cat_zeena_orange" || cat.spec.id == "cat_zeena_tabby") {
            overdriveTicks = maxOf(overdriveTicks, (90f + catLv * 3f).coerceAtMost(210f))
          }
          if (cat.spec.id == "cat_felix_tuxedo" && manaCurrent < manaMax) {
            manaCurrent = (manaCurrent + 14f + catLv * 2f).coerceAtMost(manaMax)
            hudMana = manaCurrent
          }
          // Every 2 cat heals grants an armor plate if not full
          catPlateHealAccum++
          if (catPlateHealAccum >= 2 && hudArmorPlates < hudMaxArmorPlates) {
            catPlateHealAccum = 0
            hudArmorPlates++
          }
          // Heal all allied squad bots!
          for (bi in 0 until arenaBots.size) {
            val ally = arenaBots.getOrNull(bi) ?: continue
            if (ally.isAllied && ally.hp > 0 && ally.hp < ally.maxHp) {
              val allyHeal = (rawHeal / 2).coerceAtLeast(8)
              val prevHp = ally.hp
              ally.hp = (ally.hp + allyHeal).coerceAtMost(ally.maxHp)
              if (ally.hp > prevHp) {
                healedTotal += (ally.hp - prevHp)
                hudAssists++
                addArcIfAllowed(cat.x, cat.y, ally.x, ally.y, Color(cat.spec.accentHex), 16f)
              }
            }
          }
          cat.totalHealed += healedTotal
          catHealingDoneMap[cat.spec.id] = cat.totalHealed
          hudHealingDone += healedTotal
          addSparkIfAllowed(playerX, playerY, Color(cat.spec.accentHex), 14f)
          addArcIfAllowed(cat.x, cat.y, playerX, playerY, Color(cat.spec.accentHex), 18f)
        }
      }
    }

    // Active Guardian Dog Companions (Rocxie, Trixie) Patrol & Combat
    if (activeDogCompanions.isNotEmpty()) {
      val dogCount = activeDogCompanions.size
      for (di in 0 until dogCount) {
        val dog = activeDogCompanions.getOrNull(di) ?: continue
        if (dog.barkAnimTicks > 0f) dog.barkAnimTicks = (dog.barkAnimTicks - dt).coerceAtLeast(0f)
        val dogOrbitAng = animRad(0.052f, (di * PI.toFloat()) + (PI.toFloat() * 0.5f))
        val targetDogX = (playerX + cos(dogOrbitAng) * 0.175f).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
        val targetDogY = (playerY + sin(dogOrbitAng) * 0.175f).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
        val dogFollow = (1f - kotlin.math.exp(-0.22f * dt)).coerceIn(0.04f, 0.85f)
        dog.x = (dog.x + (targetDogX - dog.x) * dogFollow).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
        dog.y = (dog.y + (targetDogY - dog.y) * dogFollow).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
        val dpdx = dog.x - playerX
        val dpdy = dog.y - playerY
        val dpdSq = dpdx * dpdx + dpdy * dpdy
        if (dpdSq < 0.12f * 0.12f && dpdSq > 0.00001f) {
          val dpd = sqrt(dpdSq)
          dog.x = (playerX + (dpdx / dpd) * 0.12f).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
          dog.y = (playerY + (dpdy / dpd) * 0.12f).coerceIn(0.22f, ARENA_WORLD_SIZE - 0.22f)
        }

        dog.actionCooldownTicks -= dt * supportRateMult
        if (dog.actionCooldownTicks <= 0f) {
          val dogLv = progression.dogCompanionLevel(dog.spec.id)
          dog.actionCooldownTicks = ((dog.spec.barkIntervalSec * 60f) * (1f - ((dogLv - 1) * 0.025f)).coerceIn(0.48f, 1.0f)).coerceAtLeast(60f)
          dog.barkAnimTicks = 24f

          if (dog.spec.id == "dog_rocxie") {
            val boost = (dog.spec.baseBarkShieldBoost + dogLv * 4)
            hudShield = (hudShield + boost).coerceAtMost(effectiveMaxShield())
            dog.totalShieldProtected += boost
            dogShieldDoneMap[dog.spec.id] = dog.totalShieldProtected
            for (hi in 0 until hostiles.size) {
              val h = hostiles.getOrNull(hi) ?: continue
              val hdx = h.x - dog.x
              val hdy = h.y - dog.y
              if (hdx * hdx + hdy * hdy <= 0.28f * 0.28f) {
                h.hitStaggerTicks = maxOf(h.hitStaggerTicks, 35f)
                val biteDmg = (dog.spec.baseDamagePerAttack + dogLv * 4)
                h.hp -= biteDmg
                dog.totalDamageDealt += biteDmg
                dogDamageDoneMap[dog.spec.id] = dog.totalDamageDealt
                hudDamageDealt += biteDmg
                addArcIfAllowed(dog.x, dog.y, h.x, h.y, Color(dog.spec.accentHex), 14f)
              }
            }
            emitVoiceCue("comp_rocxie")
          } else {
            var closestDistSq = 0.40f * 0.40f
            var targetHostile: ArenaHostile? = null
            for (hi in 0 until hostiles.size) {
              val h = hostiles.getOrNull(hi) ?: continue
              val hdx = h.x - dog.x
              val hdy = h.y - dog.y
              val dSq = hdx * hdx + hdy * hdy
              if (dSq < closestDistSq) {
                closestDistSq = dSq
                targetHostile = h
              }
            }
            if (targetHostile != null) {
              val shadowDmg = (dog.spec.baseDamagePerAttack + dogLv * 8L).coerceAtLeast(30L)
              targetHostile.hp -= shadowDmg.toInt()
              dog.totalDamageDealt += shadowDmg
              dogDamageDoneMap[dog.spec.id] = dog.totalDamageDealt
              hudDamageDealt += shadowDmg
              addArcIfAllowed(dog.x, dog.y, targetHostile.x, targetHostile.y, Color(dog.spec.accentHex), 18f)
            }
            for (c in collectibles.toList()) {
              val cdx = c.x - playerX
              val cdy = c.y - playerY
              if (cdx * cdx + cdy * cdy <= 0.45f * 0.45f) {
                c.x += (playerX - c.x) * 0.35f
                c.y += (playerY - c.y) * 0.35f
              }
            }
            emitVoiceCue("comp_trixie")
          }
        }
      }
    }

    // Battle Royale shrinking zone
    if (modeId == "br") {
      brRingRadius = (brRingRadius - 0.00010f * paceDt).coerceAtLeast(0.24f)
      val dx = playerX - ARENA_CENTER
      val dy = playerY - ARENA_CENTER
      if (dx * dx + dy * dy > brRingRadius * brRingRadius) {
        brDamageAccum += paceDt
        if (brDamageAccum >= 22f) {
          brDamageAccum = 0f
          hudShield = (hudShield - 3).coerceAtLeast(0)
          damageFlashTicks = if (liveSettings.reduceFlashes) 0f else 10f
          if (hudShield <= 0) hudRunEnded = true
        }
      }
    }

    // Sparks & Arcs update
    val sIter = sparks.iterator()
    while (sIter.hasNext()) {
      val sp = sIter.next()
      sp.life -= dt
      if (sp.life <= 0f) sIter.remove()
    }
    val aIter = arcs.iterator()
    while (aIter.hasNext()) {
      val a = aIter.next()
      a.life -= dt
      if (a.life <= 0f) aIter.remove()
    }

    val effVacRadius = (loadout.vacuumRadius + inGameVacuumBonus).coerceAtMost(1.35f)
    val vacRadSq = effVacRadius * effVacRadius

    // Collectibles (Blast Shards, Perk Drinks, Essence Orbs, Blast Cores) + Vacuum Suction
    val cIter = collectibles.iterator()
    while (cIter.hasNext()) {
      val c = cIter.next()
      c.life -= dt
      val dx = playerX - c.x
      val dy = playerY - c.y
      val dSq = dx * dx + dy * dy
      if (dSq <= 0.055f * 0.055f) {
        cIter.remove()
        applyCollectible(c)
      } else {
        if (progression.vacuumBot.autoCollectEnabled && dSq <= vacRadSq) {
          val d = sqrt(dSq).coerceAtLeast(0.001f)
          c.x += (dx / d) * 0.012f * dt
          c.y += (dy / d) * 0.012f * dt
        }
        if (c.life <= 0f) cIter.remove()
      }
    }

    // Field Drops update & Vacuum Bot Pull + pickup check
    val dIter = drops.iterator()
    while (dIter.hasNext()) {
      val drop = dIter.next()
      drop.life -= dt
      val dx = playerX - drop.x
      val dy = playerY - drop.y
      val dSq = dx * dx + dy * dy
      if (dSq <= 0.055f * 0.055f) {
        dIter.remove()
        applyDrop(drop)
      } else {
        if (progression.vacuumBot.autoCollectEnabled && dSq <= vacRadSq) {
          val d = sqrt(dSq).coerceAtLeast(0.001f)
          drop.x += (dx / d) * 0.011f * dt
          drop.y += (dy / d) * 0.011f * dt
        }
        if (drop.life <= 0f) dIter.remove()
      }
    }

    // Wonder Weapon Pickups update & Vacuum Pull + collection
    val wIter = wonderPickups.iterator()
    while (wIter.hasNext()) {
      val wp = wIter.next()
      wp.life -= dt
      val dx = playerX - wp.x
      val dy = playerY - wp.y
      val dSq = dx * dx + dy * dy
      if (dSq <= 0.06f * 0.06f) {
        wIter.remove()
        collectWonderPickup(wp.kind, wp.rarity)
      } else {
        if (progression.vacuumBot.autoCollectEnabled && dSq <= vacRadSq) {
          val d = sqrt(dSq).coerceAtLeast(0.001f)
          wp.x += (dx / d) * 0.010f * dt
          wp.y += (dy / d) * 0.010f * dt
        }
        if (wp.life <= 0f) wIter.remove()
      }
    }

    // Weapon Pickups update & Vacuum Pull + collection
    val wpIter = weaponPickups.iterator()
    while (wpIter.hasNext()) {
      val wp = wpIter.next()
      wp.life -= dt
      val dx = playerX - wp.x
      val dy = playerY - wp.y
      val dSq = dx * dx + dy * dy
      if (dSq <= 0.06f * 0.06f) {
        wpIter.remove()
        collectWeaponPickup(wp.weaponId, wp.weaponName, wp.rarity)
      } else {
        if (progression.vacuumBot.autoCollectEnabled && dSq <= vacRadSq) {
          val d = sqrt(dSq).coerceAtLeast(0.001f)
          wp.x += (dx / d) * 0.010f * dt
          wp.y += (dy / d) * 0.010f * dt
        }
        if (wp.life <= 0f) wpIter.remove()
      }
    }

    // Bolts update + enemy shot hits player (mirrored damage types + crouch cover reduction)
    val bIter = bolts.iterator()
    while (bIter.hasNext()) {
      val b = bIter.next()
      val stepB = if (b.isEnemyShot) paceDt else dt
      b.x += b.vx * stepB
      b.y += b.vy * stepB
      b.life -= stepB
      if (b.isEnemyShot && dashInvulnTicks <= 0f && modeId != "sandbox") {
        val dx = b.x - playerX
        val dy = b.y - playerY
        if (dx * dx + dy * dy <= 0.045f * 0.045f) {
          b.life = 0f
          val rawShot = if (liveSettings.assistShieldBoost) 5 else 8
          val customIncomingMult = progression.collectionCustomMode.effectiveIncomingDamageMultFor(progression.activeAreaId, progression.customGameMaps)
          val crouchMitigation = if (hudCrouching) 0.65f else 1.0f
          val shotDmg = ((if (matchRules.friendlyFire) rawShot * 1.35f else rawShot.toFloat()) * customIncomingMult * crouchMitigation * enemyEventDamageMult()).roundToInt().coerceAtLeast(1)
          damagePlayer(shotDmg)
          if (b.isMirroredElemental) {
            when (b.damageType) {
              ArenaDamageType.CRYO -> playerCryoSlowTicks = maxOf(playerCryoSlowTicks, 75f)
              ArenaDamageType.THERMAL, ArenaDamageType.BIO -> playerBurnTicks = maxOf(playerBurnTicks, 75f)
              ArenaDamageType.SAND -> {
                playerVelX += b.vx * 0.6f
                playerVelY += b.vy * 0.6f
              }
              ArenaDamageType.VOID -> {
                playerVelX -= b.vx * 0.4f
                playerVelY -= b.vy * 0.4f
              }
              else -> addSparkIfAllowed(playerX, playerY, b.damageType.color, 12f)
            }
          } else {
            addSparkIfAllowed(playerX, playerY, Color(0xFFFF1744), 10f)
          }
        }
      }
      if (b.life <= 0f || kotlin.math.abs(b.x - playerX) > 2.8f || kotlin.math.abs(b.y - playerY) > 2.8f) {
        bIter.remove()
      }
    }

    // DMZ Intel & Active Exfil Chopper Timer
    if (modeId == "dmz") {
      for (i in 0 until intels.size) {
        val intel = intels.getOrNull(i) ?: continue
        if (!intel.collected) {
          val dx = intel.x - playerX
          val dy = intel.y - playerY
          if (dx * dx + dy * dy < 0.075f * 0.075f) {
            intel.collected = true
            hudIntelCollected++
            hudScore += 250L
            postCallout(
              if (hudIntelCollected >= 3) "ALL INTEL SECURED! REACH EXFIL HELIPAD!"
              else "INTEL SECURED ($hudIntelCollected / 3)"
            )
          }
        }
      }
      if (hudIntelCollected >= 3) {
        val dx = playerX - ARENA_CENTER
        val dy = playerY - (ARENA_CENTER - 2.4f)
        if (dx * dx + dy * dy < 0.16f * 0.16f) {
          exfilHoldTicks += dt
          hudExfilRatio = (exfilHoldTicks / 150f).coerceIn(0f, 1f)
          if (exfilHoldTicks >= 150f) {
            hudExtractedSuccess = true
            hudRunEnded = true
          }
        } else {
          exfilHoldTicks = (exfilHoldTicks - dt * 0.5f).coerceAtLeast(0f)
          hudExfilRatio = (exfilHoldTicks / 150f).coerceIn(0f, 1f)
        }
      }
    }

    // Hostiles movement, immunity decay over time, frequent mirrored attacks, and player-bolt collisions
    val scoreMult = if (doubleEssenceTicks > 0f) 2L else 1L
    var activeBoss: ArenaHostile? = null
    val activePlayerDmgType = activeWeaponDamageType()
    val hIter = hostiles.iterator()
    while (hIter.hasNext()) {
      val h = hIter.next()
      // Enemy damage-type immunities decay over time even while staggered/stasis
      if (h.immuneTypes.isNotEmpty()) {
        h.immunityDecayTicks -= dt
        if (h.immunityDecayTicks <= 0f) {
          val stripped = h.immuneTypes.first()
          h.immuneTypes = h.immuneTypes.drop(1).toSet()
          addSparkIfAllowed(h.x, h.y, stripped.color, 18f)
          if (h.immuneTypes.isNotEmpty()) {
            h.immunityDecayTicks = if (h.isBoss) 260f else 190f
          }
          if (h.isBoss || h.isElite) {
            postCallout("${h.bossName.ifBlank { h.archetype.uppercase() }} LOST ${stripped.shortTag} IMMUNITY!")
          }
        }
      }

      if (stasisTicks <= 0f) {
        if (h.cryoSlowTicks > 0f) h.cryoSlowTicks = (h.cryoSlowTicks - dt).coerceAtLeast(0f)
        if (h.hitStaggerTicks > 0f) h.hitStaggerTicks = (h.hitStaggerTicks - dt).coerceAtLeast(0f)
        val knockDamp = kotlin.math.exp(-0.328f * dt)
        val nextHx = (h.x + h.knockVelX * dt).coerceIn(0.20f, ARENA_WORLD_SIZE - 0.20f)
        val nextHy = (h.y + h.knockVelY * dt).coerceIn(0.20f, ARENA_WORLD_SIZE - 0.20f)
        h.x = nextHx
        h.y = nextHy
        h.knockVelX *= knockDamp
        h.knockVelY *= knockDamp
        if (kotlin.math.abs(h.knockVelX) < 0.00003f) h.knockVelX = 0f
        if (kotlin.math.abs(h.knockVelY) < 0.00003f) h.knockVelY = 0f
        val slowMult = (if (h.cryoSlowTicks > 0f) 0.42f else 1.0f) *
          (if (insideCamp) 0.45f else 1.0f) *
          (if (h.hitStaggerTicks > 0f) 0.25f else 1.0f)
        val dx = playerX - h.x
        val dy = playerY - h.y
        val dSq = dx * dx + dy * dy
        val d = sqrt(dSq).coerceAtLeast(0.001f)
        val enemySpdEvent = enemyEventSpeedMult()
        val standoffR = when {
          h.isBoss -> 0.120f
          h.isElite -> 0.095f
          else -> 0.082f
        }
        val sameSection = ((h.x / ARENA_SECTION_SIZE).toInt().coerceIn(0, 2) == (playerX / ARENA_SECTION_SIZE).toInt().coerceIn(0, 2)) &&
          ((h.y / ARENA_SECTION_SIZE).toInt().coerceIn(0, 2) == (playerY / ARENA_SECTION_SIZE).toInt().coerceIn(0, 2))
        val shouldEngage = h.isBoss || sameSection || d <= 4.6f || hostiles.size <= 5
        if (shouldEngage) {
          if (d > standoffR) {
            val stepH = h.speed * slowMult * enemySpdEvent * paceDt
            val (nxH, nyH) = moveNpcWithWalls(h.x, h.y, (dx / d) * stepH, (dy / d) * stepH, margin = 0.20f)
            h.x = nxH
            h.y = nyH
          } else if (d < standoffR * 0.92f) {
            val push = (standoffR - d) * 0.45f
            h.x = (h.x - (dx / d) * push).coerceIn(0.20f, ARENA_WORLD_SIZE - 0.20f)
            h.y = (h.y - (dy / d) * push).coerceIn(0.20f, ARENA_WORLD_SIZE - 0.20f)
          }
        } else {
          // Distant outer-section hostiles patrol inside their own sector until the player approaches or <= 5 remain
          h.patrolAngle = (h.patrolAngle + 0.014f * paceDt) % (2f * PI.toFloat())
          val stepH = h.speed * slowMult * 0.65f * paceDt
          val (nxH, nyH) = moveNpcWithWalls(h.x, h.y, cos(h.patrolAngle) * stepH, sin(h.patrolAngle) * stepH, margin = 0.25f)
          h.x = nxH
          h.y = nyH
        }

        // Fast bbox-culled hostile separation (skips distant pairs to avoid O(N^2) overhead)
        val minHostileSep = if (h.isBoss) 0.12f else 0.072f
        val minHostileSepSq = minHostileSep * minHostileSep
        if (d <= 6.5f || elapsedTicks % 3L == 0L) {
          for (hj in 0 until hostiles.size) {
            val other = hostiles.getOrNull(hj) ?: continue
            if (other === h) continue
            val sdx = h.x - other.x
            if (sdx > minHostileSep || sdx < -minHostileSep) continue
            val sdy = h.y - other.y
            if (sdy > minHostileSep || sdy < -minHostileSep) continue
            val sDistSq = sdx * sdx + sdy * sdy
            if (sDistSq < minHostileSepSq) {
              val push = if (sDistSq > 0.00001f) (minHostileSep - sqrt(sDistSq)) * 0.25f else minHostileSep * 0.22f
              val dirX: Float
              val dirY: Float
              if (sDistSq > 0.00001f) {
                val sDist = sqrt(sDistSq)
                dirX = sdx / sDist
                dirY = sdy / sDist
              } else {
                val ang = (hj % 7) * 0.9f
                dirX = cos(ang)
                dirY = sin(ang)
              }
              h.x = (h.x + dirX * push).coerceIn(0.20f, ARENA_WORLD_SIZE - 0.20f)
              h.y = (h.y + dirY * push).coerceIn(0.20f, ARENA_WORLD_SIZE - 0.20f)
            }
          }
        }

        // Expanded frequent hostile ranged attacks carrying the player's own active damage type!
        if (d > 0.14f && d < 1.65f && bolts.size < 160) {
          h.rangedCooldownTicks -= paceDt * enemyEventFireRateMult()
          if (h.rangedCooldownTicks <= 0f) {
            h.rangedCooldownTicks = when {
              h.isBoss -> 50f
              h.isElite -> 70f
              h.archetype in setOf("trooper", "mech", "ultron_sentry", "blackwatch", "reaper_conduit", "dup_conduit", "cosmic_raider", "oscorp_goblin_drone") -> 88f
              else -> 112f
            }
            // Enemies attack you with YOUR OWN active damage type at random times (never unrelated elemental types)
            val mirrorChance = when {
              h.isBoss -> 0.55f
              h.isElite -> 0.45f
              else -> 0.35f
            }
            val mirrorPlayerTypeNow = Random.nextFloat() < mirrorChance
            val enemyShotType = activePlayerDmgType
            val shotColor = if (mirrorPlayerTypeNow) enemyShotType.color else Color(0xFFFF1744)
            val boltSpd = if (h.isBoss) 0.0098f else 0.0086f
            if (h.isBoss) {
              val baseAng = atan2(dy, dx)
              for (angOff in listOf(-0.16f, 0f, 0.16f)) {
                val a = baseAng + angOff
                addBoltIfAllowed(
                  ArenaBolt(
                    x = h.x,
                    y = h.y,
                    vx = cos(a) * boltSpd,
                    vy = sin(a) * boltSpd,
                    life = 145f,
                    isEnemyShot = true,
                    color = shotColor,
                    damageType = enemyShotType,
                    isMirroredElemental = mirrorPlayerTypeNow,
                    elevationZ = h.elevationZ,
                  )
                )
              }
            } else {
              addBoltIfAllowed(
                ArenaBolt(
                  x = h.x,
                  y = h.y,
                  vx = (dx / d) * boltSpd,
                  vy = (dy / d) * boltSpd,
                  life = 135f,
                  isEnemyShot = true,
                  color = shotColor,
                  damageType = enemyShotType,
                  isMirroredElemental = mirrorPlayerTypeNow,
                  elevationZ = h.elevationZ,
                )
              )
            }
          }
        }

        val contactThreshold = if (liveSettings.assistShieldBoost) 30f else 18f
        if (dSq < 0.098f * 0.098f && kotlin.math.abs(playerZ - h.elevationZ) <= 0.38f && dashInvulnTicks <= 0f && modeId != "sandbox") {
          meleeDamageAccum += paceDt
          if (meleeDamageAccum >= contactThreshold) {
            meleeDamageAccum = 0f
            val baseDmg = if (h.isBoss) 14 else 9
            val customIncomingMult = progression.collectionCustomMode.effectiveIncomingDamageMultFor(progression.activeAreaId, progression.customGameMaps)
            val preGuardDmg = if (liveSettings.assistShieldBoost) (baseDmg * 2 / 3).coerceAtLeast(4) else baseDmg
            val crouchMitigation = if (hudCrouching) 0.65f else 1.0f
            val dmg = (preGuardDmg * customIncomingMult * crouchMitigation * enemyEventDamageMult()).roundToInt().coerceAtLeast(1)
            damagePlayer(dmg)
          }
        }
      }

      val hitR = when {
        h.isBoss -> 0.095f
        h.isElite || h.archetype in setOf("mech", "dup_conduit", "ultron_sentry", "blackgate_enforcer") -> 0.072f
        else -> 0.062f
      }
      val hitRSq = hitR * hitR
      var died = false
      for (i in 0 until bolts.size) {
        val b = bolts.getOrNull(i) ?: continue
        if (b.isEnemyShot || b.life <= 0f) continue
        val bdx = b.x - h.x
        val bdy = b.y - h.y
        if (bdx * bdx + bdy * bdy < hitRSq) {
          val dmg = if (instaKillTicks > 0f && !h.isBoss) 999 else b.damage
          val hitLanded = applyDamageToHostile(h, dmg, b.damageType)
          if (hitLanded) {
            val bSpd = sqrt(b.vx * b.vx + b.vy * b.vy).coerceAtLeast(0.001f)
            val push = if (h.isBoss) 0.0015f else 0.0042f
            h.knockVelX += (b.vx / bSpd) * push
            h.knockVelY += (b.vy / bSpd) * push
            h.hitStaggerTicks = maxOf(h.hitStaggerTicks, if (h.isBoss) 2f else 5f)
            addSparkIfAllowed(h.x, h.y, b.color, 14f)

            val siphon = loadout.activePassVersion.glorySiphonPerBossHit
            if (siphon > 0 && (h.isBoss || h.isElite)) {
              hudShield = (hudShield + siphon).coerceAtMost(loadout.maxShield)
            }

            // Authentic Weapon Attachments
            val wc = progression.weaponCustom
            if (wc.underbarrelId == "arkham_grapnel_launcher") {
              h.hitStaggerTicks = maxOf(h.hitStaggerTicks, 35f)
            }
            if (wc.underbarrelId == "infamous_kinetic_pulse") {
              h.knockVelX += (b.vx / bSpd) * 0.010f
              h.knockVelY += (b.vy / bSpd) * 0.010f
            }
            if (wc.underbarrelId == "prototype_whip_spool" || wc.rearGripId == "prototype_tendril_wrap" || wc.muzzleId == "prototype_tendril_muzzle" || wc.opticId == "prototype_viral_sight") {
              hudShield = (hudShield + 1).coerceAtMost(loadout.maxShield)
            }
            if (wc.barrelId == "arkham_disruptor_barrel" || wc.muzzleId == "abyss_eldritch_muzzle") {
              if (h.armor > 0) h.armor = (h.armor - 2).coerceAtLeast(0)
            }

            // Authentic Wonder Weapon Attachments
            val wonC = progression.wonderCustom
            if (wonC.coreId == "core_abyss_eldritch") {
              hudShield = (hudShield + 3).coerceAtMost(loadout.maxShield)
            }
            if (wonC.coreId == "core_arkham_freeze" || wonC.lensId == "lens_cryo_subzero") {
              h.cryoSlowTicks = 160f
            }
            if (wonC.coreId == "core_infamous_ray_core" || wonC.amplifierId == "amp_cod_wunder_grid") {
              var extraChains = 0
              for (j in 0 until hostiles.size) {
                if (extraChains >= 4) break
                val other = hostiles.getOrNull(j) ?: continue
                if (other === h || other.hp <= 0) continue
                val ox = other.x - h.x
                val oy = other.y - h.y
                if (ox * ox + oy * oy <= 0.28f * 0.28f) {
                  applyDamageToHostile(other, 3, ArenaDamageType.ENERGY)
                  addArcIfAllowed(h.x, h.y, other.x, other.y, Color(0xFF00E5FF), 14f)
                  extraChains++
                }
              }
            }

            if (loadout.ammoModId == "cryo_stasis" ||
              activeWonderWeapon in setOf(
                WonderWeaponKind.CHRONO_ZAT,
                WonderWeaponKind.GATE_HORIZON_CANNON,
                WonderWeaponKind.STAFF_CRYO,
                WonderWeaponKind.STAFF_PAST_ICE,
                WonderWeaponKind.BOW_WOLF_KINGS,
                WonderWeaponKind.DS_PLASMA_CUTTER,
              )
            ) {
              h.cryoSlowTicks = if (activeWonderWeapon == WonderWeaponKind.STAFF_PAST_ICE || activeWonderWeapon == WonderWeaponKind.DS_PLASMA_CUTTER) 180f else 135f
            }
            if (activeWonderWeapon in setOf(
                WonderWeaponKind.BLACKLIGHT_WHIP,
                WonderWeaponKind.MERCER_BIOCLAW_SWARM,
                WonderWeaponKind.SWORD_APOTHICON,
                WonderWeaponKind.SWORD_CRUCIBLE_BLADE,
                WonderWeaponKind.SWORD_FULGOR_RUNIC,
                WonderWeaponKind.BOW_VOID_DEMON,
                WonderWeaponKind.STAFF_PAST_VOID,
                WonderWeaponKind.STAFF_BIO,
                WonderWeaponKind.MARVEL_ADAMANTIUM_CLAWS,
                WonderWeaponKind.MK_SPEAR_KRAKEN,
              )
            ) {
              hudShield = (hudShield + if (hudWonderMapBoosted) 4 else 2).coerceAtMost(effectiveMaxShield())
            }
            if (activeWonderWeapon in setOf(
                WonderWeaponKind.LIBERTY_WUNDERWAFFE,
                WonderWeaponKind.RAY_SPHERE_OVERDRIVE,
                WonderWeaponKind.STAFF_ARC,
                WonderWeaponKind.STAFF_PAST_LIGHTNING,
                WonderWeaponKind.BOW_STORM_KREEMAHM,
                WonderWeaponKind.SWORD_FULGOR_RUNIC,
                WonderWeaponKind.MARVEL_MJOLNIR_SHIELD,
                WonderWeaponKind.SW_MAUL_DUAL_SABER,
              ) || (loadout.ammoModId == "arc_chain" && playerShotCounter % 3 == 0)
            ) {
              var chains = 0
              val maxChains = when (activeWonderWeapon) {
                WonderWeaponKind.STAFF_PAST_LIGHTNING, WonderWeaponKind.MARVEL_MJOLNIR_SHIELD -> 6
                WonderWeaponKind.RAY_SPHERE_OVERDRIVE, WonderWeaponKind.BOW_STORM_KREEMAHM -> 5
                WonderWeaponKind.LIBERTY_WUNDERWAFFE, WonderWeaponKind.STAFF_ARC, WonderWeaponKind.SWORD_FULGOR_RUNIC, WonderWeaponKind.SW_MAUL_DUAL_SABER -> 4
                else -> 2
              } + if (hudWonderMapBoosted) 2 else 0
              for (j in 0 until hostiles.size) {
                if (chains >= maxChains) break
                val other = hostiles.getOrNull(j) ?: continue
                if (other === h || other.hp <= 0) continue
                val ox = other.x - h.x
                val oy = other.y - h.y
                if (ox * ox + oy * oy <= 0.25f * 0.25f) {
                  applyDamageToHostile(other, if (hudWonderMapBoosted) 4 else 2, ArenaDamageType.ENERGY)
                  addArcIfAllowed(h.x, h.y, other.x, other.y, Color(activeWonderWeapon?.accentHex ?: 0xFF00E5FFL), 14f)
                  chains++
                }
              }
            }
            if (activeWonderWeapon in setOf(
                WonderWeaponKind.CRUCIBLE_BFG,
                WonderWeaponKind.RAY_NOVA_MK3,
                WonderWeaponKind.GATE_HORIZON_CANNON,
                WonderWeaponKind.STAFF_THERMAL,
                WonderWeaponKind.STAFF_PAST_FIRE,
                WonderWeaponKind.STAFF_PAST_VOID,
                WonderWeaponKind.STAFF_PAST_SAND,
                WonderWeaponKind.STAFF_VOID,
                WonderWeaponKind.BOW_FIRE_RUNE,
                WonderWeaponKind.BOW_VOID_DEMON,
                WonderWeaponKind.BOW_WRATH_ANCIENTS,
                WonderWeaponKind.SWORD_KEEPER,
                WonderWeaponKind.RAY_GUN_MK1,
                WonderWeaponKind.APOTHICON_SERVANT,
                WonderWeaponKind.SCAVENGER_BOLT,
                WonderWeaponKind.KF_MICROWAVE_RAIL,
                WonderWeaponKind.MK_SPEAR_KRAKEN,
                WonderWeaponKind.H1Z1_AIRDROP_STRIKER,
                WonderWeaponKind.MARVEL_ADAMANTIUM_CLAWS,
              )
            ) {
              val splashRadiusSq = if (activeWonderWeapon == WonderWeaponKind.RAY_NOVA_MK3) 0.14f * 0.14f else 0.23f * 0.23f
              val splashDmg = if (hudWonderMapBoosted) 5 else if (activeWonderWeapon == WonderWeaponKind.RAY_NOVA_MK3) 2 else 3
              val splashType = if (activeWonderWeapon == WonderWeaponKind.CRUCIBLE_BFG || activeWonderWeapon == WonderWeaponKind.STAFF_PAST_FIRE) ArenaDamageType.THERMAL else b.damageType
              for (j in 0 until hostiles.size) {
                val other = hostiles.getOrNull(j) ?: continue
                if (other === h || other.hp <= 0) continue
                val ox = other.x - h.x
                val oy = other.y - h.y
                if (ox * ox + oy * oy <= splashRadiusSq) {
                  applyDamageToHostile(other, splashDmg, splashType)
                  addSparkIfAllowed(other.x, other.y, Color(activeWonderWeapon?.accentHex ?: 0xFF00E5FFL), 12f)
                }
              }
            }
          }

          if (b.pierceLeft > 0) {
            b.pierceLeft--
          } else {
            b.life = 0f
          }
          if (h.hp <= 0) {
            died = true
            break
          }
        }
      }
      if (died) {
        hIter.remove()
        onHostileDefeated(h, scoreMult)
      } else if (h.isBoss) {
        activeBoss = h
      }
    }

    // Update discrete HUD state ONLY when changed
    if (activeBoss != null) {
      if (hudBossName != activeBoss.bossName) hudBossName = activeBoss.bossName
      hudBossHpRatio = (activeBoss.hp.toFloat() / activeBoss.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
      hudBossArmorRatio = if (activeBoss.maxArmor > 0) (activeBoss.armor.toFloat() / activeBoss.maxArmor).coerceIn(0f, 1f) else 0f
      hudBossImmuneSummary = if (activeBoss.immuneTypes.isEmpty()) null else activeBoss.immuneTypes.joinToString("/") { it.shortTag }
    } else if (hudBossName != null) {
      hudBossName = null
      hudBossHpRatio = 0f
      hudBossArmorRatio = 0f
      hudBossImmuneSummary = null
    }

    val pSec = if (powerCd <= 0f) 0 else (powerCd / 60f).toInt() + 1
    if (hudPowerCdSec != pSec) hudPowerCdSec = pSec
    val cSec = if (consumableCd <= 0f) 0 else (consumableCd / 60f).toInt() + 1
    if (hudConsumableCdSec != cSec) hudConsumableCdSec = cSec
    val iSec = if (interactCd <= 0f) 0 else (interactCd / 60f).toInt() + 1
    if (hudInteractCdSec != iSec) hudInteractCdSec = iSec
    val dReady = dashCd <= 0f
    if (hudDashReady != dReady) hudDashReady = dReady
    val ov = overdriveTicks > 0f
    if (hudOverdriveActive != ov) hudOverdriveActive = ov
    val jumpingNow = !isGrounded && !isFlying && !isGliding
    if (hudJumping != jumpingNow) hudJumping = jumpingNow
    if (hudFlying != isFlying) hudFlying = isFlying
    if (hudGliding != isGliding) hudGliding = isGliding
    val altNow = (playerZ - (if (isUnderground) -0.65f else 0f)).coerceAtLeast(0f)
    if (kotlin.math.abs(hudPlayerAltitude - altNow) > 0.005f) hudPlayerAltitude = altNow
    if (hudSpiritFormActive != isSpiritForm) hudSpiritFormActive = isSpiritForm
    val spFormSec = if (spiritFormCd <= 0f) 0 else (spiritFormCd / 60f).toInt() + 1
    if (hudSpiritFormCdSec != spFormSec) hudSpiritFormCdSec = spFormSec
    val spStrikeSec = if (spiritStrikeCd <= 0f) 0 else (spiritStrikeCd / 60f).toInt() + 1
    if (hudSpiritStrikeCdSec != spStrikeSec) hudSpiritStrikeCdSec = spStrikeSec

    val dropTag = when {
      instaKillTicks > 0f && doubleEssenceTicks > 0f -> "2X BLUE ESSENCE • INSTA-KILL"
      instaKillTicks > 0f -> "INSTA-KILL (${(instaKillTicks / 60f).toInt() + 1}s)"
      doubleEssenceTicks > 0f -> "2X BLUE ESSENCE (${(doubleEssenceTicks / 60f).toInt() + 1}s)"
      else -> null
    }
    if (hudActiveDropText != dropTag) hudActiveDropText = dropTag

    // Wave transition
    if (hostiles.isEmpty() && !hudRunEnded) {
      if ((modeId == "br" && hudWave >= 4L) || (matchRules.customWaveGoal > 0 && hudWave >= matchRules.customWaveGoal.toLong())) {
        hudExtractedSuccess = true
        hudRunEnded = true
        if (matchRules.customWaveGoal > 0) {
          postCallout("MATCH GOAL WAVE ${matchRules.customWaveGoal} CLEARED! VICTORY EXFIL!")
        }
      } else {
        hudWave++
        val waveEffMult = scoreMult * (if (matchRules.doubleBlueEssence) 2L else 1L)
        hudScore += hudWave * 100L * waveEffMult
        if (world.id == "chrono_vault") {
          hudChevronsLocked = ((hudWave.toInt() - 1) % 7) + 1
        }
        when (modeId) {
          "campaign" -> {
            combinedEssenceEarned += 15L
            postCallout("Campaign Anchor Secured! Round $hudWave Incoming (+15 Comb Ess)")
          }
          "conduit_ctf" -> {
            blastShardsEarned += 4L
            traps.forEach { it.cooldownTicks = 0f }
            postCallout("Conduit Relay Charged! Round $hudWave • Traps Armed (+4 Shards)")
          }
          "hero_patrol" -> {
            characterShardsCollected += 1L
            overdriveTicks = maxOf(overdriveTicks, 180f)
            postCallout("Sector Patrol Secured! +1 Hero Shard • Round $hudWave")
          }
          else -> {
            postCallout("Round $hudWave Incoming")
          }
        }
        spawnWave(hudWave)
      }
    }

    renderNonce++
  }

  private fun stepCollectionMechanicTick(dt: Float) {
    val profile = collectionLaunch.gameProfile
    collectionPassiveAccum += dt * profile.spiritHasteMult
    if (collectionPassiveAccum < profile.passiveTickIntervalTicks) return
    collectionPassiveAccum = 0f

    val accent = Color(profile.accentHex)
    when (profile.mechanicKind) {
      com.example.data.model.CollectionMechanicKind.ARC_CONDUIT_OVERLOAD -> {
        var hits = 0
        val hIter = hostiles.iterator()
        while (hIter.hasNext() && hits < 3) {
          val h = hIter.next()
          val dx = h.x - playerX
          val dy = h.y - playerY
          if (dx * dx + dy * dy <= 0.55f * 0.55f) {
            applyDamageToHostile(h, (4f * collectionLaunch.effectiveDamageMult).roundToInt().coerceAtLeast(3), ArenaDamageType.ENERGY)
            addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFF38BDF8), 16f)
            hits++
            if (h.hp <= 0) {
              hIter.remove()
              onHostileDefeated(h, if (doubleEssenceTicks > 0f) 2L else 1L)
            }
          }
        }
        hudShield = (hudShield + 3).coerceAtMost(effectiveMaxShield())
        addSparkIfAllowed(playerX, playerY, Color(0xFF38BDF8), 14f)
      }

      com.example.data.model.CollectionMechanicKind.FREEFLOW_COUNTER -> {
        var stunned = false
        for (i in 0 until hostiles.size) {
          val h = hostiles.getOrNull(i) ?: continue
          val dx = h.x - playerX
          val dy = h.y - playerY
          if (dx * dx + dy * dy <= 0.48f * 0.48f) {
            h.cryoSlowTicks = maxOf(h.cryoSlowTicks, 90f)
            addSparkIfAllowed(h.x, h.y, Color(0xFFFFD54F), 14f)
            stunned = true
          }
        }
        if (stunned) {
          addSparkIfAllowed(playerX, playerY, accent, 12f)
        }
      }

      com.example.data.model.CollectionMechanicKind.WEB_ZIP_MOMENTUM -> {
        if (!isGrounded) {
          dashInvulnTicks = maxOf(dashInvulnTicks, 18f)
          hudScore += 12L
          addSparkIfAllowed(playerX, playerY, accent, 14f)
        }
      }

      com.example.data.model.CollectionMechanicKind.KRYPTONIAN_SOLAR -> {
        hudShield = (hudShield + 4).coerceAtMost(effectiveMaxShield())
        if (progression.magicState.unlocked) {
          manaCurrent = (manaCurrent + 4f).coerceAtMost(manaMax)
          hudMana = manaCurrent
        }
        addSparkIfAllowed(playerX, playerY, Color(0xFF29B6F6), 12f)
      }

      com.example.data.model.CollectionMechanicKind.RIG_STASIS_PIERCE -> {
        var nearest: ArenaHostile? = null
        var bestDistSq = 0.52f * 0.52f
        for (i in 0 until hostiles.size) {
          val h = hostiles.getOrNull(i) ?: continue
          val dx = h.x - playerX
          val dy = h.y - playerY
          val dSq = dx * dx + dy * dy
          if (dSq <= bestDistSq) {
            bestDistSq = dSq
            nearest = h
          }
        }
        nearest?.let { h ->
          h.cryoSlowTicks = maxOf(h.cryoSlowTicks, 120f)
          addArcIfAllowed(playerX, playerY, h.x, h.y, Color(0xFF00E5FF), 16f)
        }
      }

      com.example.data.model.CollectionMechanicKind.GUARDIAN_LIGHT_WELL -> {
        hudShield = (hudShield + 5).coerceAtMost(effectiveMaxShield())
        if (progression.magicState.unlocked) {
          manaCurrent = (manaCurrent + 6f).coerceAtMost(manaMax)
          hudMana = manaCurrent
        }
        addSparkIfAllowed(playerX, playerY, Color(0xFF00E5FF), 16f)
      }

      com.example.data.model.CollectionMechanicKind.MARVEL_HERO_FUSION -> {
        var nearest: ArenaHostile? = null
        var bestDistSq = 0.70f * 0.70f
        for (i in 0 until hostiles.size) {
          val h = hostiles.getOrNull(i) ?: continue
          val dx = h.x - playerX
          val dy = h.y - playerY
          val dSq = dx * dx + dy * dy
          if (dSq <= bestDistSq) {
            bestDistSq = dSq
            nearest = h
          }
        }
        nearest?.let { target ->
          val angle = atan2(target.y - playerY, target.x - playerX)
          addPlayerBolt(
            ArenaBolt(
              x = playerX,
              y = playerY,
              vx = cos(angle) * 0.025f,
              vy = sin(angle) * 0.025f,
              life = 48f,
              isSupercharged = true,
              pierceLeft = 1,
              damage = (4f * collectionLaunch.effectiveDamageMult).roundToInt().coerceAtLeast(3),
              color = accent,
              damageType = ArenaDamageType.ENERGY,
            )
          )
        }
      }

      com.example.data.model.CollectionMechanicKind.CHRONO_CHEVRON_FLUX -> {
        stasisTicks = maxOf(stasisTicks, 32f)
        if (progression.magicState.unlocked) {
          manaCurrent = (manaCurrent + 5f).coerceAtMost(manaMax)
          hudMana = manaCurrent
        }
        addSparkIfAllowed(playerX, playerY, Color(0xFF00E676), 14f)
      }

      com.example.data.model.CollectionMechanicKind.SPARTAN_RAGE_CRUCIBLE -> {
        if (hudShield < effectiveMaxShield() * 0.65f) {
          val hIter = hostiles.iterator()
          var pulsed = false
          while (hIter.hasNext()) {
            val h = hIter.next()
            val dx = h.x - playerX
            val dy = h.y - playerY
            if (dx * dx + dy * dy <= 0.40f * 0.40f) {
              applyDamageToHostile(h, (3f * collectionLaunch.effectiveDamageMult).roundToInt().coerceAtLeast(3), ArenaDamageType.THERMAL)
              addSparkIfAllowed(h.x, h.y, Color(0xFFFF5252), 14f)
              pulsed = true
              if (h.hp <= 0) {
                hIter.remove()
                onHostileDefeated(h, if (doubleEssenceTicks > 0f) 2L else 1L)
              }
            }
          }
          if (pulsed) addSparkIfAllowed(playerX, playerY, Color(0xFFFF5252), 16f)
        }
      }

      com.example.data.model.CollectionMechanicKind.KYBER_FORCE_DEFLECT -> {
        for (i in 0 until bolts.size) {
          val b = bolts.getOrNull(i) ?: continue
          if (!b.isEnemyShot || b.life <= 0f) continue
          val dx = b.x - playerX
          val dy = b.y - playerY
          if (dx * dx + dy * dy <= 0.38f * 0.38f) {
            b.life = 0f
            addSparkIfAllowed(b.x, b.y, accent, 12f)
          }
        }
        for (i in 0 until hostiles.size) {
          val h = hostiles.getOrNull(i) ?: continue
          val dx = h.x - playerX
          val dy = h.y - playerY
          val dSq = dx * dx + dy * dy
          if (dSq in 0.0001f..(0.38f * 0.38f)) {
            val d = sqrt(dSq)
            h.knockVelX += (dx / d) * 0.012f
            h.knockVelY += (dy / d) * 0.012f
            h.hitStaggerTicks = maxOf(h.hitStaggerTicks, 18f)
          }
        }
      }

      com.example.data.model.CollectionMechanicKind.TOXIC_SURVIVAL_AIRDROP -> {
        hudShield = (hudShield + 4).coerceAtMost(effectiveMaxShield())
        playerBurnTicks = (playerBurnTicks - 40f).coerceAtLeast(0f)
        playerCryoSlowTicks = (playerCryoSlowTicks - 40f).coerceAtLeast(0f)
        addSparkIfAllowed(playerX, playerY, Color(0xFF69F0AE), 12f)
      }

      com.example.data.model.CollectionMechanicKind.ABYSS_TORCH_DELVE -> {
        hudShield = (hudShield + 3).coerceAtMost(effectiveMaxShield())
        if (progression.magicState.unlocked) {
          manaCurrent = (manaCurrent + 2f).coerceAtMost(manaMax)
          hudMana = manaCurrent
        }
        addSparkIfAllowed(playerX, playerY, Color(0xFFFF8F00), 16f)
      }

      com.example.data.model.CollectionMechanicKind.AETHER_PACK_PUNCH -> {
        hudScore += 15L
        if (progression.magicState.unlocked) {
          manaCurrent = (manaCurrent + 2f).coerceAtMost(manaMax)
          hudMana = manaCurrent
        }
        addSparkIfAllowed(playerX, playerY, Color(0xFF7C4DFF), 14f)
      }

      com.example.data.model.CollectionMechanicKind.BIOMASS_CONSUME -> {
        hudShield = (hudShield + 3).coerceAtMost(effectiveMaxShield())
        addSparkIfAllowed(playerX, playerY, Color(0xFFFF1744), 12f)
      }

      com.example.data.model.CollectionMechanicKind.BRICK_STUD_MASTER -> {
        hudScore += 15L
        addSparkIfAllowed(playerX, playerY, Color(0xFFFFD54F), 14f)
      }

      com.example.data.model.CollectionMechanicKind.LIBERTY_HEAT_HEIST -> {
        tuuCashEarned += 12L
        hudScore += 12L
        addSparkIfAllowed(playerX, playerY, Color(0xFFFFAB40), 12f)
      }
    }
  }
}
