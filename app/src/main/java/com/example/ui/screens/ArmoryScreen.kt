package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import com.example.ui.components.MenuLazyColumn
import com.example.ui.components.ScrollbarColumnContainer
import com.example.ui.theme.AppIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import java.util.Locale
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import com.example.R
import com.example.data.local.AppSettings
import com.example.data.local.GameStrings
import com.example.data.local.LocalGameStrings
import com.example.data.model.AchievementState
import com.example.data.model.ArmoryItem
import com.example.data.model.BattlePassVersion
import com.example.data.model.BlastCoreColor
import com.example.data.model.ChallengeState
import com.example.data.model.CharacterCustomization
import com.example.data.model.CollectionDifficulty
import com.example.data.model.CuratedCustomMapsCatalog
import com.example.data.model.CustomMapGameCategory
import com.example.data.model.EquipmentSlotType
import com.example.data.model.EssenceResonanceBonuses
import com.example.data.model.GearSlot
import com.example.data.model.LevelCustomization
import com.example.data.model.MissionScope
import com.example.data.model.MissionState
import com.example.data.model.MultiverseVehicleCatalog
import com.example.data.model.OperatorProgressionState
import com.example.data.model.ProgressionCatalog
import com.example.data.model.RigAsset
import com.example.data.model.StarRankMeta
import com.example.data.model.UpgradeCosts
import com.example.data.model.UserCustomEquipmentSpec
import com.example.data.model.UserCustomGameMapSpec
import com.example.data.model.UserCustomGearSpec
import com.example.data.model.UserCustomPerkSpec
import com.example.data.model.UserCustomWeaponSpec
import com.example.data.model.VehicleCollectionSpec
import com.example.data.model.WeaponCustomization
import com.example.data.model.MeleeCustomization
import com.example.data.model.SpecialAbilityCustomization
import androidx.compose.foundation.verticalScroll

enum class ArmorySection(
  val label: String,
  val tag: String,
  val icon: ImageVector,
  val accentHex: Long,
  val gameRelation: String,
) {
  MODS("Mods", "mods", AppIcons.Bolt, 0xFF00E676, "BO3 Perks & Buffs"),
  VEHICLES("Vehicles", "vehicles", AppIcons.VehicleFleet, 0xFF00E5FF, "Wayne & Stark Fleet"),
  OUTFITS("Characters", "outfits", AppIcons.Group, 0xFFE040FB, "Gotham & Spider"),
  WEAPONS("Weapons", "weapons", AppIcons.MyLocation, 0xFFFF3D71, "Halo & BO3 Arms"),
  MELEE("Melee", "melee", AppIcons.BuildForge, 0xFFFF5252, "Claws, Sabers & Axes"),
  GEAR("Gear", "gear", AppIcons.Shield, 0xFF38BDF8, "SHD Division Rig"),
  EQUIPMENT("Equipment", "equipment", AppIcons.FlashOn, 0xFFFFAB40, "Bat & Conduit"),
  ABILITIES("Abilities", "abilities", AppIcons.AutoAwesome, 0xFFB388FF, "Powers & Specials"),
  SHARDS_CORES("Companions & Shards", "shards_cores", AppIcons.DiamondShard, 0xFF40C4FF, "Destiny Ghost & Vacuum Bot"),
  AREAS("Areas & Aging", "areas", AppIcons.BankVault, 0xFFFFD54F, "Vault & Planets"),
  SKILLS("Skill Tree", "skills", AppIcons.AutoAwesome, 0xFFB388FF, "InFAMOUS Magic"),
  CHARACTER("Character", "character", AppIcons.Accessibility, 0xFF69F0AE, "Symbiote & Aura"),
  LEVELS("Levels", "levels", AppIcons.Speed, 0xFFFF9100, "NG+ & Difficulty"),
  MISSIONS("Missions", "missions", AppIcons.CompassOps, 0xFF00E676, "Stargate Trials"),
  PASS_CHALLENGES("Pass & Trials", "pass", AppIcons.BookmarkAdd, 0xFFFFD54F, "Season Bounties"),
  STORE("Store", "store", AppIcons.StorefrontBag, 0xFF00E5FF, "Essence Vault"),
  ACHIEVEMENTS("Trophies", "achievements", AppIcons.TrophyCup, 0xFFFFD54F, "Arkham Valor"),
  WORKSHOP_BO3("BO3 Workshop", "workshop_bo3", AppIcons.BuildForge, 0xFFFF5722, "Mod Tools Lab");

  fun localizedLabel(s: GameStrings): String = when (this) {
    MODS -> s.armoryMods
    VEHICLES -> "Vehicles"
    OUTFITS -> s.armoryCharacters
    WEAPONS -> s.armoryWeapons
    MELEE -> "Melee"
    GEAR -> s.armoryGear
    EQUIPMENT -> s.armoryEquipment
    ABILITIES -> "Abilities"
    SHARDS_CORES -> s.armoryShardsCores
    AREAS -> s.armoryAreas
    SKILLS -> s.armorySkills
    CHARACTER -> s.armoryCharacter
    LEVELS -> s.armoryLevels
    MISSIONS -> s.armoryMissions
    PASS_CHALLENGES -> s.armoryPass
    STORE -> s.armoryStore
    ACHIEVEMENTS -> s.armoryAchievements
    WORKSHOP_BO3 -> s.armoryWorkshop
  }
}

@Composable
fun ArmoryScreen(
  armory: List<ArmoryItem>,
  totalEssence: Long,
  onToggleEquip: (ArmoryItem) -> Unit,
  onUpgradeItem: (ArmoryItem) -> Unit,
  onCreateCustomItem: (
    name: String,
    category: String,
    universeTag: String,
    description: String,
    cooldownSec: Long,
    powerValue: Long,
    accentHex: String,
  ) -> Unit,
  onDeleteItem: (String) -> Unit,
  progression: OperatorProgressionState = OperatorProgressionState(),
  challenges: List<ChallengeState> = ProgressionCatalog.challenges.map { ChallengeState(it, 0L, false) },
  achievements: List<AchievementState> = emptyList(),
  missions: List<MissionState> = emptyList(),
  activeWorldId: String = "sector_zero",
  activeAreaId: String = "area_empire_city",
  activeRig: RigAsset? = null,
  onUpdateWeaponCustom: ((WeaponCustomization) -> WeaponCustomization) -> Unit = {},
  onUpdateWonderCustom: ((com.example.data.model.WonderWeaponCustomization) -> com.example.data.model.WonderWeaponCustomization) -> Unit = {},
  onUpdateCharacterCustom: ((CharacterCustomization) -> CharacterCustomization) -> Unit = {},
  onUpdateLevelCustom: ((LevelCustomization) -> LevelCustomization) -> Unit = {},
  onSelectOrUnlockPass: (BattlePassVersion) -> Unit = {},
  onClaimPassTier: (BattlePassVersion, Int) -> Unit = { _, _ -> },
  onClaimChallenge: (String) -> Unit = {},
  onRefreshChallenges: () -> Unit = {},
  onUpgradeEquipment: (String) -> Unit = {},
  onUpgradeEquipmentTier: (String) -> Unit = {},
  onPrestigeEquipment: (String) -> Unit = {},
  onEquipEquipment: (String, String) -> Unit = { _, _ -> },
  onUpgradeGear: (GearSlot) -> Unit = {},
  onUpgradeGearTier: (GearSlot) -> Unit = {},
  onPrestigeGear: () -> Unit = {},
  onUnlockSkill: (String) -> Unit = {},
  onUpgradeWeaponTier: (String) -> Unit = {},
  onUpgradeWonderTier: (String) -> Unit = {},
  onPrestigePlayer: () -> Unit = {},
  onPrestigeWeapon: (String) -> Unit = {},
  onPurchaseStoreItem: (String) -> Unit = {},
  onClaimAchievement: (String) -> Unit = {},
  onToggleMultiWeaponEquip: (String) -> Unit = {},
  onToggleMultiWonderEquip: (String) -> Unit = {},
  onToggleMultiEquipmentEquip: (EquipmentSlotType, String) -> Unit = { _, _ -> },
  onEquipOutfit: (String) -> Unit = {},
  onUpgradeOutfit: (String) -> Unit = {},
  onUpgradeOutfitSubSystem: (String, String) -> Unit = { _, _ -> },
  onSelectArea: (String) -> Unit = {},
  onUpgradeAreaFeature: (String, String) -> Unit = { _, _ -> },
  onAdvanceAreaAge: (String, Int) -> Unit = { _, _ -> },
  onSpendBlastShards: () -> Unit = {},
  onUpgradeVacuumBot: () -> Unit = {},
  onToggleVacuumAutoUpgrade: () -> Unit = {},
  onUpgradePerkDrink: (String) -> Unit = {},
  onUpgradeBlastCore: (BlastCoreColor) -> Unit = {},
  onExecuteTradeOffer: (String) -> Unit = {},
  onClaimMission: (String) -> Unit = {},
  onDeployMissionTarget: (MissionScope, String) -> Unit = { _, _ -> },
  onUpgradeArmoryItemStar: (String) -> Unit = {},
  onUpgradeCharacterTier: () -> Unit = {},
  onUpgradeCharacterStar: () -> Unit = {},
  onUpgradeOutfitStar: (String) -> Unit = {},
  onUpgradeWeaponStar: (String) -> Unit = {},
  onUpgradeWonderStar: (String) -> Unit = {},
  onUpgradeGearStar: (GearSlot) -> Unit = {},
  onUpgradeEquipmentStar: (String) -> Unit = {},
  onUpgradeSkillStar: (String) -> Unit = {},
  onUpgradeVacuumBotStar: () -> Unit = {},
  onUpgradeRobotGhost: () -> Unit = {},
  onUpgradeRobotGhostStar: () -> Unit = {},
  onSelectRobotGhostShell: (String) -> Unit = {},
  onUpgradeAreaStar: (String) -> Unit = {},
  onUpgradeOutfitRarity: (String) -> Unit = {},
  onRecruitCharacterShard: (String?) -> Unit = {},
  onHuntHeroFrontier: () -> Unit = {},
  onSelectNgPlusTier: (Int) -> Unit = {},
  onCompleteNgPlusRun: () -> Unit = {},
  onSelectCollectionDifficulty: (String, CollectionDifficulty) -> Unit = { _, _ -> },
  onApplyProtocolCode: (String) -> Unit = {},
  onBoostAllTiers: (Int) -> Unit = {},
  onMaxAllTiers: () -> Unit = {},
  onMaxAllStars: () -> Unit = {},
  onGrantEssenceBonus: () -> Unit = {},
  onImportBo3Preset: () -> Unit = {},
  onDeployArea: (String) -> Unit = {},
  onUpdateCollectionCustomMode: ((com.example.data.model.CollectionCustomModeConfig) -> com.example.data.model.CollectionCustomModeConfig) -> Unit = {},
  onDeployCollectionCustomMode: () -> Unit = {},
  onForgeCustomMap: (
    title: String,
    mapCode: String,
    category: CustomMapGameCategory,
    description: String,
    zones: List<String>,
    wonderWeapon: String,
    accentHex: Long,
    deployNow: Boolean,
  ) -> Unit = { _, _, _, _, _, _, _, _ -> },
  onDeleteCustomMap: (String) -> Unit = {},
  onForgeCustomWeapon: (
    name: String,
    weaponCode: String,
    category: CustomMapGameCategory,
    description: String,
    damageTypeId: String,
    baseDamage: Int,
    baseCadenceTicks: Float,
    baseSpreadCount: Int,
    basePierce: Int,
    tracerHex: Long,
    equipNow: Boolean,
  ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
  onDeleteCustomWeapon: (String) -> Unit = {},
  onUpgradeCustomPerkTier: (String) -> Unit = {},
  onUpgradeCustomPerkStar: (String) -> Unit = {},
  onUpgradeCustomGearTier: (String) -> Unit = {},
  onUpgradeCustomGearStar: (String) -> Unit = {},
  onEquipCustomGear: (GearSlot, String) -> Unit = { _, _ -> },
  onUpgradeCustomEquipmentTier: (String) -> Unit = {},
  onUpgradeCustomEquipmentStar: (String) -> Unit = {},
  onForgeCustomPerk: (UserCustomPerkSpec) -> Unit = {},
  onForgeCustomGear: (UserCustomGearSpec) -> Unit = {},
  onForgeCustomEquipment: (UserCustomEquipmentSpec) -> Unit = {},
  onUpdateMeleeCustom: ((MeleeCustomization) -> MeleeCustomization) -> Unit = {},
  onToggleMultiMeleeEquip: (String) -> Unit = {},
  onUpgradeMeleeTier: (String) -> Unit = {},
  onUpgradeMeleeStar: (String) -> Unit = {},
  onUpdateAbilityCustom: ((SpecialAbilityCustomization) -> SpecialAbilityCustomization) -> Unit = {},
  onSelectMagicSpell: (String) -> Unit = {},
  onUnlockOrUpgradeMagicSpell: (String, String) -> Unit = { _, _ -> },
  onSetSpecialEdition: (itemKey: String, editionId: String) -> Unit = { _, _ -> },
  onSetAllEquippedSpecialEdition: (editionId: String) -> Unit = {},
  onSetEquipmentVariant: (slotId: String, variantId: String) -> Unit = { _, _ -> },
  onCustomizeGearSlot: (GearSlot, com.example.data.model.GearSlotCustomization) -> Unit = { _, _ -> },
  settings: AppSettings = AppSettings(),
  persistedSectionTag: String? = null,
  onPersistSectionTag: ((String) -> Unit)? = null,
  persistedCategory: String? = null,
  onPersistCategory: ((String) -> Unit)? = null,
) {
  val gameStrings = LocalGameStrings.current
  val categories = listOf("all", "vehicle", "perk", "power", "upgrade", "consumable", "workshop_bo3")
  var localSection by remember { mutableStateOf(ArmorySection.MODS) }
  var localCategory by remember { mutableStateOf("all") }
  val selectedSection = if (onPersistSectionTag != null && persistedSectionTag != null) {
    ArmorySection.entries.firstOrNull { it.tag == persistedSectionTag } ?: ArmorySection.MODS
  } else {
    localSection
  }
  val setSelectedSection: (ArmorySection) -> Unit = { next ->
    localSection = next
    onPersistSectionTag?.invoke(next.tag)
  }
  val selectedCategory = if (onPersistCategory != null && persistedCategory != null) {
    persistedCategory.lowercase().let { if (it in categories) it else "all" }
  } else {
    localCategory
  }
  val setSelectedCategory: (String) -> Unit = { next ->
    localCategory = next
    onPersistCategory?.invoke(next)
  }
  var showCreateDialog by remember { mutableStateOf(false) }
  var showCodesDialog by remember { mutableStateOf(false) }
  var showCustomModeDialog by remember { mutableStateOf(false) }
  var showForgeCustomMapDialog by remember { mutableStateOf(false) }
  var forgeMapInitialCategory by remember { mutableStateOf(CustomMapGameCategory.BO3) }
  var showForgeCustomWeaponDialog by remember { mutableStateOf(false) }
  var forgeWeaponInitialCategory by remember { mutableStateOf(CustomMapGameCategory.BO3) }
  var showForgeCustomPerkDialog by remember { mutableStateOf(false) }
  var showForgeCustomGearDialog by remember { mutableStateOf(false) }
  var showForgeCustomEquipmentDialog by remember { mutableStateOf(false) }
  var customMapFilter by remember { mutableStateOf("all") }

  val filtered = when (selectedCategory) {
    "all" -> armory
    "workshop_bo3" -> armory.filter { it.isCustom || it.universeTag.contains("BO3", ignoreCase = true) || it.universeTag.contains("Workshop", ignoreCase = true) }
    else -> armory.filter { it.category == selectedCategory }
  }
  val sections = ArmorySection.entries
  val curIdx = sections.indexOf(selectedSection).coerceAtLeast(0)
  val resonance = remember(
    totalEssence,
    progression,
    armory,
    settings.selectedRegionId,
    settings.selectedServerId,
  ) {
    progression.comprehensiveBonuses(
      blueEssence = totalEssence,
      armoryItems = armory,
      region = settings.activeRegion,
      server = settings.activeServer,
    )
  }
  val powerLight = progression.computePowerAndLightLevel(totalEssence)
  val upgradedMaps = progression.upgradedAreaCount()

  BoxWithConstraints(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    val isCompactHeight = maxHeight < 640.dp
    val isUltraCompactHeight = maxHeight < 480.dp

  Column(modifier = Modifier.fillMaxSize()) {
    Surface(
      color = MaterialTheme.colorScheme.surface,
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 12.dp, end = 12.dp, top = if (isCompactHeight) 4.dp else 6.dp)
        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
    ) {
      Column(
        modifier = Modifier.padding(if (isCompactHeight) 8.dp else 10.dp),
        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 4.dp else 6.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = gameStrings.armoryTitle,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
            Text(
              text = "PWR ${powerLight.powerLevel} • LT ${powerLight.lightLevel} • Lv.${progression.playerLevel} • ${progression.activeOutfitSpec().nameWithVersion}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF00E5FF).copy(alpha = 0.16f),
          ) {
            Text(
              text = "$totalEssence B",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF00E5FF),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp).testTag("armory_blue_essence_badge"),
            )
          }
        }

        if (!isUltraCompactHeight) {
          Text(
            text = "R:${progression.redEssence} Y:${progression.yellowEssence} G:${progression.greenEssence} • $upgradedMaps/${EssenceResonanceBonuses.MAX_SYNERGY_MAPS} Maps • ${settings.activeRegion.shortTag}/${settings.activeServer.code} • ${resonance.summary}",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFE040FB),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedButton(
            onClick = { setSelectedSection(sections[(curIdx - 1 + sections.size) % sections.size]) },
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
            modifier = Modifier.height(48.dp).testTag("armory_prev_section_btn"),
          ) {
            Text("< Prev", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
          }
          Button(
            onClick = { showCodesDialog = true },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE), contentColor = Color.White),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
            modifier = Modifier.weight(1f).height(48.dp).testTag("tier_codes_menu_btn"),
          ) {
            Text("⚡ Codes & Boost", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
          }
          OutlinedButton(
            onClick = { setSelectedSection(sections[(curIdx + 1) % sections.size]) },
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
            modifier = Modifier.height(48.dp).testTag("armory_next_section_btn"),
          ) {
            Text("Next >", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
          }
        }

        val orderedSections = remember(sections) {
          listOf(
            ArmorySection.MODS,
            ArmorySection.VEHICLES,
            ArmorySection.OUTFITS,
            ArmorySection.WEAPONS,
            ArmorySection.MELEE,
            ArmorySection.ABILITIES,
            ArmorySection.CHARACTER,
            ArmorySection.LEVELS,
            ArmorySection.MISSIONS,
            ArmorySection.PASS_CHALLENGES,
            ArmorySection.GEAR,
            ArmorySection.EQUIPMENT,
            ArmorySection.SKILLS,
            ArmorySection.SHARDS_CORES,
            ArmorySection.AREAS,
            ArmorySection.STORE,
            ArmorySection.ACHIEVEMENTS,
            ArmorySection.WORKSHOP_BO3,
          )
        }
        @OptIn(ExperimentalFoundationApi::class)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          orderedSections.forEach { sec ->
            val isSel = selectedSection == sec
            val secAccent = Color(sec.accentHex)
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (isSel) secAccent.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
              modifier = Modifier
                .widthIn(min = 84.dp, max = 104.dp)
                .heightIn(min = if (isCompactHeight) 48.dp else 62.dp)
                .clip(RoundedCornerShape(12.dp))
                .combinedClickable(
                  onClick = { setSelectedSection(sec) },
                  onLongClick = { setSelectedSection(sec) },
                )
                .border(
                  width = if (isSel) 1.6.dp else 1.dp,
                  color = if (isSel) secAccent else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                  shape = RoundedCornerShape(12.dp),
                )
                .testTag("armory_tab_${sec.tag}"),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = if (isCompactHeight) 4.dp else 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Box(
                  modifier = Modifier
                    .size(if (isCompactHeight) 20.dp else 24.dp)
                    .clip(CircleShape)
                    .background(secAccent.copy(alpha = if (isSel) 0.28f else 0.14f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = sec.icon,
                    contentDescription = sec.localizedLabel(gameStrings),
                    tint = secAccent,
                    modifier = Modifier.size(if (isCompactHeight) 13.dp else 15.dp),
                  )
                }
                Text(
                  text = sec.localizedLabel(gameStrings),
                  style = MaterialTheme.typography.labelSmall,
                  fontSize = 10.sp,
                  fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.SemiBold,
                  color = if (isSel) secAccent else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  textAlign = TextAlign.Center,
                )
                if (!isUltraCompactHeight) {
                  Text(
                    text = sec.gameRelation,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 8.5.sp,
                    lineHeight = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
          }
        }
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      when (selectedSection) {
        ArmorySection.MODS -> {
          MenuLazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item {
              LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                  FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { setSelectedCategory(cat) },
                    label = {
                      Text(
                        text = when (cat) {
                          "all" -> "All (${armory.size})"
                          "vehicle" -> "Vehicles"
                          "perk" -> "Perks"
                          "power" -> "Powers"
                          "upgrade" -> "Upgrades"
                          "workshop_bo3" -> "BO3 / Workshop"
                          else -> "Consumables"
                        }
                      )
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("armory_filter_$cat"),
                  )
                }
              }
            }
            item {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF00E676).copy(alpha = 0.1f),
                modifier = Modifier
                  .fillMaxWidth()
                  .border(1.dp, Color(0xFF00E676).copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
              ) {
                Text(
                  text = "Mod 30-Map Synergy: $upgradedMaps/${EssenceResonanceBonuses.MAX_SYNERGY_MAPS} Maps Upgraded • ${resonance.extendedSourcesSummary.ifBlank { resonance.summary }}",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFF00E676),
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp).testTag("mods_30_map_synergy_banner"),
                )
              }
            }

            items(filtered.distinctBy { it.id }, key = { it.id }) { item ->
              ArmoryModuleCard(
                item = item,
                totalEssence = totalEssence,
                starLevel = progression.armoryItemStar(item.id),
                onToggleEquip = { onToggleEquip(item) },
                onUpgrade = { onUpgradeItem(item) },
                onUpgradeStar = { onUpgradeArmoryItemStar(item.id) },
                onDelete = if (item.isCustom) ({ onDeleteItem(item.id) }) else null,
              )
            }
          }

          FloatingActionButton(
            onClick = { showCreateDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(16.dp)
              .testTag("forge_custom_module_fab"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.forge_custom_module))
              Spacer(Modifier.width(6.dp))
              Text("Forge Module", style = MaterialTheme.typography.labelLarge)
            }
          }
        }

        ArmorySection.VEHICLES -> VehiclesCollectionTab(
          armory = armory,
          totalEssence = totalEssence,
          progression = progression,
          onToggleEquip = onToggleEquip,
          onUpgradeItem = onUpgradeItem,
          onUpgradeArmoryItemStar = onUpgradeArmoryItemStar,
          onOpenForgeVehicle = { showCreateDialog = true },
          onDeleteItem = onDeleteItem,
          onSetSpecialEdition = onSetSpecialEdition,
        )

        ArmorySection.OUTFITS -> OutfitsMenuTab(
          progression = progression,
          totalBlueEssence = totalEssence,
          onEquipOutfit = onEquipOutfit,
          onUpgradeOutfit = onUpgradeOutfit,
          onUpgradeOutfitSubSystem = onUpgradeOutfitSubSystem,
          onUpgradeOutfitStar = onUpgradeOutfitStar,
          onUpgradeOutfitRarity = onUpgradeOutfitRarity,
          onRecruitCharacterShard = onRecruitCharacterShard,
          onHuntHeroFrontier = onHuntHeroFrontier,
          onSetSpecialEdition = onSetSpecialEdition,
        )

        ArmorySection.WEAPONS -> WeaponCustomizationTab(
          progression = progression,
          onUpdateWeaponCustom = onUpdateWeaponCustom,
          onUpdateWonderCustom = onUpdateWonderCustom,
          totalBlueEssence = totalEssence,
          onUpgradeWeaponTier = onUpgradeWeaponTier,
          onUpgradeWeaponStar = onUpgradeWeaponStar,
          onUpgradeWonderTier = onUpgradeWonderTier,
          onUpgradeWonderStar = onUpgradeWonderStar,
          onPrestigeWeapon = onPrestigeWeapon,
          onToggleMultiWeaponEquip = onToggleMultiWeaponEquip,
          onToggleMultiWonderEquip = onToggleMultiWonderEquip,
          onOpenForgeWeapon = {
            forgeWeaponInitialCategory = CustomMapGameCategory.BO3
            showForgeCustomWeaponDialog = true
          },
          onDeleteCustomWeapon = onDeleteCustomWeapon,
          onSetSpecialEdition = onSetSpecialEdition,
        )

        ArmorySection.MELEE -> MeleeWeaponsTab(
          progression = progression,
          totalBlueEssence = totalEssence,
          onUpdateMeleeCustom = onUpdateMeleeCustom,
          onToggleMultiMeleeEquip = onToggleMultiMeleeEquip,
          onUpgradeMeleeTier = onUpgradeMeleeTier,
          onUpgradeMeleeStar = onUpgradeMeleeStar,
          onSetSpecialEdition = onSetSpecialEdition,
        )

        ArmorySection.ABILITIES -> SpecialAbilitiesTab(
          armory = armory,
          progression = progression,
          totalBlueEssence = totalEssence,
          onToggleEquipArmoryItem = onToggleEquip,
          onUpgradeArmoryItem = onUpgradeItem,
          onUpgradeArmoryItemStar = onUpgradeArmoryItemStar,
          onUpdateAbilityCustom = onUpdateAbilityCustom,
          onSelectMagicSpell = onSelectMagicSpell,
          onUnlockOrUpgradeMagicSpell = onUnlockOrUpgradeMagicSpell,
          onSetSpecialEdition = onSetSpecialEdition,
          onSetAllEquippedSpecialEdition = onSetAllEquippedSpecialEdition,
        )

        ArmorySection.SHARDS_CORES -> ShardsPerksAndCoresTab(
          progression = progression,
          totalBlueEssence = totalEssence,
          onSpendBlastShards = onSpendBlastShards,
          onUpgradeVacuumBot = onUpgradeVacuumBot,
          onToggleVacuumAutoUpgrade = onToggleVacuumAutoUpgrade,
          onUpgradePerkDrink = onUpgradePerkDrink,
          onUpgradeBlastCore = onUpgradeBlastCore,
          onUpgradeVacuumBotStar = onUpgradeVacuumBotStar,
          onUpgradeCustomPerkTier = onUpgradeCustomPerkTier,
          onUpgradeCustomPerkStar = onUpgradeCustomPerkStar,
          onUpgradeRobotGhost = onUpgradeRobotGhost,
          onUpgradeRobotGhostStar = onUpgradeRobotGhostStar,
          onSelectRobotGhostShell = onSelectRobotGhostShell,
          armoryItems = armory,
          region = settings.activeRegion,
          server = settings.activeServer,
          onOpenForgePerk = { showForgeCustomPerkDialog = true },
          onSetSpecialEdition = onSetSpecialEdition,
        )

        ArmorySection.AREAS -> AreasAndAgingTab(
          progression = progression,
          totalBlueEssence = totalEssence,
          onSelectArea = onSelectArea,
          onUpgradeAreaFeature = onUpgradeAreaFeature,
          onAdvanceAreaAge = onAdvanceAreaAge,
          onUpgradeAreaStar = onUpgradeAreaStar,
          onOpenForgeMap = {
            forgeMapInitialCategory = CustomMapGameCategory.ARKHAM
            showForgeCustomMapDialog = true
          },
          onOpenForgeWeapon = {
            forgeWeaponInitialCategory = CustomMapGameCategory.ARKHAM
            showForgeCustomWeaponDialog = true
          },
          onDeployArea = onDeployArea,
        )

        ArmorySection.CHARACTER -> CharacterCustomizationTab(
          progression = progression,
          activeRig = activeRig,
          onUpdateCharacterCustom = onUpdateCharacterCustom,
          onPrestigePlayer = onPrestigePlayer,
          totalBlueEssence = totalEssence,
          onUpgradeCharacterTier = onUpgradeCharacterTier,
          onUpgradeCharacterStar = onUpgradeCharacterStar,
          onEquipOutfit = onEquipOutfit,
        )

        ArmorySection.LEVELS -> LevelCustomizationTab(
          progression = progression,
          onUpdateLevelCustom = onUpdateLevelCustom,
          activeWorldId = activeWorldId,
          onSelectNgPlusTier = onSelectNgPlusTier,
          onCompleteNgPlusRun = onCompleteNgPlusRun,
          onSelectCollectionDifficulty = onSelectCollectionDifficulty,
        )

        ArmorySection.MISSIONS -> MissionsTab(
          missions = missions,
          activeWorldId = activeWorldId,
          activeAreaId = activeAreaId,
          onClaimMission = onClaimMission,
          onDeployTarget = onDeployMissionTarget,
        )

        ArmorySection.PASS_CHALLENGES -> PassAndChallengesTab(
          progression = progression,
          challenges = challenges,
          totalEssence = totalEssence,
          onSelectOrUnlockPass = onSelectOrUnlockPass,
          onClaimPassTier = onClaimPassTier,
          onClaimChallenge = onClaimChallenge,
          onRefreshChallenges = onRefreshChallenges,
        )

        ArmorySection.GEAR -> GearCustomizationTab(
          progression = progression,
          onUpgradeGear = onUpgradeGear,
          onPrestigeGear = onPrestigeGear,
          totalBlueEssence = totalEssence,
          onUpgradeGearTier = onUpgradeGearTier,
          onUpgradeGearStar = onUpgradeGearStar,
          onUpgradeCustomGearTier = onUpgradeCustomGearTier,
          onUpgradeCustomGearStar = onUpgradeCustomGearStar,
          onEquipCustomGear = onEquipCustomGear,
          onOpenForgeGear = { showForgeCustomGearDialog = true },
          onCustomizeGearSlot = onCustomizeGearSlot,
          onSetSpecialEdition = onSetSpecialEdition,
        )

        ArmorySection.EQUIPMENT -> EquipmentCustomizationTab(
          progression = progression,
          onUpgradeEquipment = onUpgradeEquipment,
          onPrestigeEquipment = onPrestigeEquipment,
          onEquipEquipment = onEquipEquipment,
          totalBlueEssence = totalEssence,
          onUpgradeEquipmentTier = onUpgradeEquipmentTier,
          onToggleMultiEquipmentEquip = onToggleMultiEquipmentEquip,
          onUpgradeEquipmentStar = onUpgradeEquipmentStar,
          onUpgradeCustomEquipmentTier = onUpgradeCustomEquipmentTier,
          onUpgradeCustomEquipmentStar = onUpgradeCustomEquipmentStar,
          onOpenForgeEquipment = { showForgeCustomEquipmentDialog = true },
          onSetEquipmentVariant = onSetEquipmentVariant,
          onSetSpecialEdition = onSetSpecialEdition,
        )

        ArmorySection.SKILLS -> SkillTreeTab(
          progression = progression,
          totalEssence = totalEssence,
          onUnlockSkill = onUnlockSkill,
          onUpgradeSkillStar = onUpgradeSkillStar,
        )

        ArmorySection.STORE -> BlueEssenceStoreTab(
          progression = progression,
          totalBlueEssence = totalEssence,
          onPurchaseItem = onPurchaseStoreItem,
          onExecuteTradeOffer = onExecuteTradeOffer,
        )

        ArmorySection.ACHIEVEMENTS -> AchievementsMenuTab(
          achievements = achievements,
          onClaimAchievement = onClaimAchievement,
        )

        ArmorySection.WORKSHOP_BO3 -> {
          val workshopItems = remember(armory) {
            armory.filter { it.isCustom || it.universeTag.contains("BO3", ignoreCase = true) || it.universeTag.contains("Workshop", ignoreCase = true) }
          }
          MenuLazyColumn(
            modifier = Modifier.fillMaxSize().testTag("workshop_bo3_section_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            item {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(
                      text = "BO3 MOD TOOLS & WORKSHOP PIPELINE",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFF00E5FF),
                    )
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF6200EE).copy(alpha = 0.25f)) {
                      Text("TIER 25 READY", style = MaterialTheme.typography.labelSmall, color = Color(0xFFBB86FC), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                  }
                  Text(
                    text = "Imports Treyarch Black Ops 3 Mod Tools assets (.gdt, .xmodel_export, .xanim_export, .gsc scripts) and Steam Workshop mods with 1:1 weapon models, audio cues, perks, and custom maps up to Tier 25.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                      onClick = onImportBo3Preset,
                      colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black),
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier.weight(1f).height(48.dp).testTag("import_bo3_curated_btn"),
                    ) {
                      Text("Import BO3 Pack", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                      onClick = { showCodesDialog = true },
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier.weight(1f).height(48.dp).testTag("bo3_section_boost_codes_btn"),
                    ) {
                      Text("⚡ Boost & Codes", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    }
                  }
                  Button(
                    onClick = { showCustomModeDialog = true },
                    colors = ButtonDefaults.buttonColors(
                      containerColor = if (progression.collectionCustomMode.enabled) Color(0xFFFF9100) else Color(0xFF6200EE),
                      contentColor = if (progression.collectionCustomMode.enabled) Color.Black else Color.White,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("bo3_open_custom_mode_btn"),
                  ) {
                    Text(
                      text = "BO3 / Steam / Collections Custom Mode • ${progression.collectionCustomMode.impactLabel}",
                      fontWeight = FontWeight.Bold,
                      style = MaterialTheme.typography.labelSmall,
                    )
                  }
                  Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    FilterChip(
                      selected = !progression.collectionCustomMode.enabled,
                      onClick = { onUpdateCollectionCustomMode { it.copy(enabled = false) } },
                      label = {
                        Text(
                          text = "Normal Mode",
                          fontWeight = FontWeight.Bold,
                          style = MaterialTheme.typography.labelSmall,
                        )
                      },
                      modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("armory_switch_normal_mode"),
                    )
                    FilterChip(
                      selected = progression.collectionCustomMode.enabled,
                      onClick = { onUpdateCollectionCustomMode { it.copy(enabled = true) } },
                      label = {
                        Text(
                          text = "Custom Mode",
                          fontWeight = FontWeight.Bold,
                          style = MaterialTheme.typography.labelSmall,
                        )
                      },
                      modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("armory_switch_custom_mode"),
                    )
                  }
                }
              }
            }

            item {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF00E676).copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
              ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(
                    text = "BO3 MOD TOOLS PLAYABLE MAPS (${com.example.export.Bo3ModToolsImporter.bo3CustomMaps.size})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00E676),
                  )
                  LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("bo3_maps_row"),
                  ) {
                    items(com.example.export.Bo3ModToolsImporter.bo3CustomMaps.distinctBy { it.areaId }, key = { it.areaId }) { mapSpec ->
                      val isSelected = activeAreaId == mapSpec.areaId
                      Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) Color(0xFF00E676).copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier
                          .width(210.dp)
                          .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) Color(0xFF00E676) else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(12.dp),
                          ),
                      ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                          Text(
                            text = "${mapSpec.title} (${mapSpec.mapCode})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                          )
                          Text(
                            text = "WW: ${mapSpec.wonderWeapon} • ${mapSpec.description}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                          )
                          Button(
                            onClick = {
                              onSelectArea(mapSpec.areaId)
                              onDeployArea(mapSpec.areaId)
                            },
                            colors = ButtonDefaults.buttonColors(
                              containerColor = Color(0xFF00E676),
                              contentColor = Color(0xFF04140A),
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bo3_deploy_map_${mapSpec.areaId}"),
                          ) {
                            Text(if (isSelected) "Play Active Map" else "Deploy BO3 Map", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                          }
                        }
                      }
                    }
                  }
                }
              }
            }

            item {
              val allCustomMaps = remember(progression.customGameMaps, customMapFilter) {
                val merged = (progression.customGameMaps + CuratedCustomMapsCatalog.allCuratedCustomMaps)
                  .distinctBy { it.id }
                when (customMapFilter) {
                  "bo3" -> merged.filter { it.gameCategory == CustomMapGameCategory.BO3 }
                  "collections" -> merged.filter { it.gameCategory != CustomMapGameCategory.BO3 }
                  else -> merged
                }
              }
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                  .fillMaxWidth()
                  .border(1.dp, Color(0xFFFFAB40).copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
              ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = "CUSTOM MAPS FORGER (BO3 & GAME COLLECTIONS)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFAB40),
                      )
                      Text(
                        text = "Play curated or user-forged custom maps scoped strictly to BO3 & your Game Collections.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Button(
                      onClick = {
                        forgeMapInitialCategory = CustomMapGameCategory.BO3
                        showForgeCustomMapDialog = true
                      },
                      colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFAB40),
                        contentColor = Color.Black,
                      ),
                      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier.heightIn(min = 48.dp).testTag("open_forge_custom_map_btn"),
                    ) {
                      Text("+ Forge Map", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                    }
                  }

                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                      selected = customMapFilter == "all",
                      onClick = { customMapFilter = "all" },
                      label = { Text("All", style = MaterialTheme.typography.labelSmall) },
                      modifier = Modifier.heightIn(min = 48.dp).testTag("custom_map_filter_all"),
                    )
                    FilterChip(
                      selected = customMapFilter == "bo3",
                      onClick = { customMapFilter = "bo3" },
                      label = { Text("BO3 Custom", style = MaterialTheme.typography.labelSmall) },
                      modifier = Modifier.heightIn(min = 48.dp).testTag("custom_map_filter_bo3"),
                    )
                    FilterChip(
                      selected = customMapFilter == "collections",
                      onClick = { customMapFilter = "collections" },
                      label = { Text("Collections", style = MaterialTheme.typography.labelSmall) },
                      modifier = Modifier.heightIn(min = 48.dp).testTag("custom_map_filter_collections"),
                    )
                  }

                  LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.testTag("custom_game_maps_row"),
                  ) {
                    items(allCustomMaps, key = { it.id }) { mapSpec: UserCustomGameMapSpec ->
                      val isActive = activeAreaId == mapSpec.id
                      val mapAccent = Color(mapSpec.accentHex)
                      Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isActive) mapAccent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                        modifier = Modifier
                          .width(236.dp)
                          .border(
                            width = if (isActive) 1.5.dp else 1.dp,
                            color = if (isActive) mapAccent else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(12.dp),
                          ),
                      ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                          Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                          ) {
                            Surface(
                              shape = RoundedCornerShape(6.dp),
                              color = mapAccent.copy(alpha = 0.2f),
                            ) {
                              Text(
                                text = mapSpec.gameCategory.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = mapAccent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                              )
                            }
                            if (mapSpec.isUserCreated) {
                              IconButton(
                                onClick = { onDeleteCustomMap(mapSpec.id) },
                                modifier = Modifier.size(48.dp).testTag("custom_map_delete_${mapSpec.id}"),
                              ) {
                                Icon(
                                  imageVector = Icons.Filled.Delete,
                                  contentDescription = "Delete custom map",
                                  tint = MaterialTheme.colorScheme.error,
                                )
                              }
                            }
                          }
                          Text(
                            text = "${mapSpec.title} (${mapSpec.mapCode})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                          )
                          Text(
                            text = "WW: ${mapSpec.wonderWeapon} • ${mapSpec.buildingNames.size} Zones",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                          )
                          Button(
                            onClick = {
                              onSelectArea(mapSpec.id)
                              onDeployArea(mapSpec.id)
                            },
                            colors = ButtonDefaults.buttonColors(
                              containerColor = mapAccent,
                              contentColor = Color.Black,
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("custom_map_deploy_${mapSpec.id}"),
                          ) {
                            Text(
                              text = if (isActive) "Active Custom Map" else "Deploy Custom Map",
                              fontWeight = FontWeight.Bold,
                              style = MaterialTheme.typography.labelSmall,
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }
            }

            item {
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                  .fillMaxWidth()
                  .border(1.dp, Color(0xFF00E5FF).copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
              ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = "CUSTOM WEAPONS FORGER (BO3 & GAME COLLECTIONS)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E5FF),
                      )
                      Text(
                        text = "${progression.customWeapons.size} custom-forged weapon(s) ready across Collections & Arena.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Button(
                      onClick = {
                        forgeWeaponInitialCategory = CustomMapGameCategory.BO3
                        showForgeCustomWeaponDialog = true
                      },
                      colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00E5FF),
                        contentColor = Color.Black,
                      ),
                      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                      shape = RoundedCornerShape(10.dp),
                      modifier = Modifier.heightIn(min = 48.dp).testTag("bo3_open_forge_weapon_btn"),
                    ) {
                      Text("+ Forge Weapon", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                    }
                  }
                  if (progression.customWeapons.isNotEmpty()) {
                    LazyRow(
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      modifier = Modifier.testTag("custom_game_weapons_row"),
                    ) {
                      items(progression.customWeapons.distinctBy { it.id }, key = { it.id }) { wpn: UserCustomWeaponSpec ->
                        val isEquippedWpn = progression.weaponCustom.equippedWeaponId == wpn.id
                        val wAccent = Color(wpn.defaultTracerHex)
                        Surface(
                          shape = RoundedCornerShape(12.dp),
                          color = if (isEquippedWpn) wAccent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                          modifier = Modifier
                            .width(232.dp)
                            .border(
                              width = if (isEquippedWpn) 1.5.dp else 1.dp,
                              color = if (isEquippedWpn) wAccent else MaterialTheme.colorScheme.outline,
                              shape = RoundedCornerShape(12.dp),
                            ),
                        ) {
                          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                              modifier = Modifier.fillMaxWidth(),
                              horizontalArrangement = Arrangement.SpaceBetween,
                              verticalAlignment = Alignment.CenterVertically,
                            ) {
                              Text(
                                text = wpn.gameCategory.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = wAccent,
                              )
                              IconButton(
                                onClick = { onDeleteCustomWeapon(wpn.id) },
                                modifier = Modifier.size(48.dp).testTag("bo3_delete_wpn_${wpn.id}"),
                              ) {
                                Icon(
                                  imageVector = Icons.Filled.Delete,
                                  contentDescription = "Delete custom weapon",
                                  tint = MaterialTheme.colorScheme.error,
                                )
                              }
                            }
                            Text(wpn.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(
                              text = "${wpn.damageTypeId.uppercase()} • DMG ${wpn.baseDamage} • Spread ${wpn.baseSpreadCount} • P${wpn.basePierce}",
                              style = MaterialTheme.typography.labelSmall,
                              color = MaterialTheme.colorScheme.onSurfaceVariant,
                              maxLines = 1,
                            )
                            Button(
                              onClick = {
                                onUpdateWeaponCustom { wc ->
                                  val nextMulti = (listOf(wpn.id) + wc.equippedWeaponIds).distinct().take(3)
                                  wc.copy(equippedWeaponId = wpn.id, equippedWeaponIds = nextMulti, tracerColorHex = wpn.defaultTracerHex)
                                }
                              },
                              colors = ButtonDefaults.buttonColors(containerColor = wAccent, contentColor = Color.Black),
                              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                              shape = RoundedCornerShape(8.dp),
                              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("bo3_equip_wpn_${wpn.id}"),
                            ) {
                              Text(if (isEquippedWpn) "Equipped Weapon" else "Equip Custom Weapon", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }
            }

            if (workshopItems.isEmpty()) {
              item {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surface,
                  modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
                ) {
                  Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Text("No BO3 Mod Tools / Workshop Items Active", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Tap 'Import BO3 Pack' above to load Treyarch Juggernog, Speed Cola, Double Tap, Widow's Wine, Thundergun, and Wunderwaffe DG-2 with full Tier 25 scaling.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
              }
            } else {
              items(workshopItems.distinctBy { it.id }, key = { it.id }) { item ->
                ArmoryModuleCard(
                  item = item,
                  totalEssence = totalEssence,
                  starLevel = progression.armoryItemStar(item.id),
                  onToggleEquip = { onToggleEquip(item) },
                  onUpgrade = { onUpgradeItem(item) },
                  onUpgradeStar = { onUpgradeArmoryItemStar(item.id) },
                  onDelete = if (item.isCustom) ({ onDeleteItem(item.id) }) else null,
                )
              }
            }
          }
        }
      }
    }
  }
  }

  if (showCreateDialog) {
    ForgeArmoryItemDialog(
      onDismiss = { showCreateDialog = false },
      onConfirm = { name, cat, tag, desc, cd, power, hex ->
        onCreateCustomItem(name, cat, tag, desc, cd, power, hex)
        showCreateDialog = false
      },
    )
  }

  if (showCodesDialog) {
    TierBoostCodesDialog(
      onDismiss = { showCodesDialog = false },
      onApplyCode = onApplyProtocolCode,
      onBoostAllTiers = onBoostAllTiers,
      onMaxAllTiers = onMaxAllTiers,
      onMaxAllStars = onMaxAllStars,
      onGrantEssence = onGrantEssenceBonus,
      onImportBo3Pack = onImportBo3Preset,
    )
  }

  if (showCustomModeDialog) {
    CollectionCustomModeDialog(
      initialConfig = progression.collectionCustomMode,
      customGameMaps = progression.customGameMaps,
      customWeapons = progression.customWeapons,
      onOpenForgeMap = { cat ->
        showCustomModeDialog = false
        forgeMapInitialCategory = cat
        showForgeCustomMapDialog = true
      },
      onOpenForgeWeapon = { cat ->
        showCustomModeDialog = false
        forgeWeaponInitialCategory = cat
        showForgeCustomWeaponDialog = true
      },
      onSave = onUpdateCollectionCustomMode,
      onDeploy = onDeployCollectionCustomMode,
      onDismiss = { showCustomModeDialog = false },
    )
  }

  if (showForgeCustomMapDialog) {
    ForgeCustomMapDialog(
      initialCategory = forgeMapInitialCategory,
      onDismiss = { showForgeCustomMapDialog = false },
      onConfirm = { title, code, category, desc, zones, ww, hex, deployNow ->
        onForgeCustomMap(title, code, category, desc, zones, ww, hex, deployNow)
        showForgeCustomMapDialog = false
      },
    )
  }

  if (showForgeCustomWeaponDialog) {
    ForgeCustomWeaponDialog(
      initialCategory = forgeWeaponInitialCategory,
      onDismiss = { showForgeCustomWeaponDialog = false },
      onConfirm = { name, code, category, desc, dmgType, dmg, cadence, spread, pierce, hex, equipNow ->
        onForgeCustomWeapon(name, code, category, desc, dmgType, dmg, cadence, spread, pierce, hex, equipNow)
        showForgeCustomWeaponDialog = false
      },
    )
  }

  if (showForgeCustomPerkDialog) {
    ForgeCustomPerkDialog(
      onDismiss = { showForgeCustomPerkDialog = false },
      onConfirm = { spec ->
        onForgeCustomPerk(spec)
        showForgeCustomPerkDialog = false
      },
    )
  }

  if (showForgeCustomGearDialog) {
    ForgeCustomGearDialog(
      onDismiss = { showForgeCustomGearDialog = false },
      onConfirm = { spec ->
        onForgeCustomGear(spec)
        showForgeCustomGearDialog = false
      },
    )
  }

  if (showForgeCustomEquipmentDialog) {
    ForgeCustomEquipmentDialog(
      onDismiss = { showForgeCustomEquipmentDialog = false },
      onConfirm = { spec ->
        onForgeCustomEquipment(spec)
        showForgeCustomEquipmentDialog = false
      },
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ArmoryModuleCard(
  item: ArmoryItem,
  totalEssence: Long,
  starLevel: Int,
  onToggleEquip: () -> Unit,
  onUpgrade: () -> Unit,
  onUpgradeStar: () -> Unit,
  onDelete: (() -> Unit)?,
) {
  val haptic = LocalHapticFeedback.current
  val accent = parseHexSafe(item.accentColorHex, MaterialTheme.colorScheme.primary)
  val effectiveMaxTier = maxOf(item.maxTier, 25L)
  val upgradeCost = UpgradeCosts.armoryModTier(item.tier.toInt())
  val starCost = UpgradeCosts.armoryModStar(starLevel)
  val canUpgrade = item.tier < effectiveMaxTier && totalEssence >= upgradeCost
  val canUpgradeStar = starLevel < StarRankMeta.MAX_STARS && totalEssence >= starCost
  val tierMeta = ProgressionCatalog.tierMeta(item.tier.toInt())
  val starMeta = ProgressionCatalog.starMeta(starLevel)

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier.fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .combinedClickable(
        onClick = onToggleEquip,
        onLongClick = {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          onToggleEquip()
        },
      )
      .border(
        width = if (item.equipped) 1.5.dp else 1.dp,
        color = if (item.equipped) accent else MaterialTheme.colorScheme.outline,
        shape = RoundedCornerShape(16.dp),
      ),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = accent.copy(alpha = 0.18f),
            ) {
              Text(
                text = item.category.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              )
            }
            Text(
              text = "${item.universeTag} • $starLevel★ (${starMeta.label})",
              style = MaterialTheme.typography.labelSmall,
              color = Color(starMeta.colorHex),
              fontWeight = FontWeight.Bold,
            )
            if (item.equipped) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFF00E676).copy(alpha = 0.22f),
              ) {
                Text(
                  text = "EQUIPPED",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color(0xFF00E676),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
          }
          Spacer(Modifier.height(2.dp))
          Text(
            text = item.name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (onDelete != null) {
            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
              Icon(Icons.Filled.Delete, contentDescription = "Delete custom module", tint = MaterialTheme.colorScheme.error)
            }
          }
          IconButton(
            onClick = onToggleEquip,
            modifier = Modifier.size(48.dp).testTag("equip_btn_${item.id}"),
          ) {
            Icon(
              imageVector = if (item.equipped) Icons.Filled.CheckCircle else AppIcons.RadioButtonUnchecked,
              contentDescription = if (item.equipped) "Equipped" else "Equip module",
              tint = if (item.equipped) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Text(
        text = item.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Tier ${item.tier}/$effectiveMaxTier (${tierMeta.label}) • Power ${item.powerValue}" +
              if (item.cooldownSec > 0) " • CD ${item.cooldownSec}s" else "",
            style = MaterialTheme.typography.labelSmall,
            color = Color(tierMeta.colorHex),
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = "${(item.tier.toFloat() / effectiveMaxTier.toFloat() * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
          )
        }
        LinearProgressIndicator(
          progress = { item.tier.toFloat() / effectiveMaxTier.toFloat().coerceAtLeast(1f) },
          color = accent,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onUpgrade()
          },
          enabled = canUpgrade,
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("upgrade_btn_${item.id}"),
        ) {
          Text(
            text = if (item.tier >= effectiveMaxTier) "TIER MAX ($effectiveMaxTier)" else "Tier ${item.tier + 1} ($upgradeCost B)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
          )
        }

        OutlinedButton(
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onUpgradeStar()
          },
          enabled = canUpgradeStar,
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("upgrade_star_btn_${item.id}"),
        ) {
          Text(
            text = if (starLevel >= StarRankMeta.MAX_STARS) "STAR MAX (10★)" else "Star ${starLevel + 1}★ ($starCost B)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
fun ForgeArmoryItemDialog(
  onDismiss: () -> Unit,
  onConfirm: (String, String, String, String, Long, Long, String) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var category by remember { mutableStateOf("power") }
  var universeTag by remember { mutableStateOf("UnknownOS Custom") }
  var description by remember { mutableStateOf("Custom forged multiverse module.") }
  var powerStr by remember { mutableStateOf("260") }
  var cooldownStr by remember { mutableStateOf("6") }

  val categoryOptions = listOf("vehicle", "perk", "power", "upgrade", "consumable")
  val quickPresets = listOf(
    Triple("Rift Nova Surge", "power", "320"),
    Triple("Real-Life Grit Core", "perk", "280"),
    Triple("BO3 Pack Circuit", "upgrade", "350"),
    Triple("Quick Shield Cell", "consumable", "240"),
  )

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Forge Custom Armory Module") },
    text = {
      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val dialogMaxH = if (maxHeight.value.isFinite()) (maxHeight * 0.90f).coerceIn(140.dp, 460.dp) else 440.dp
        val forgeScroll = rememberScrollState()
        ScrollbarColumnContainer(scrollState = forgeScroll, modifier = Modifier.fillMaxWidth().heightIn(max = dialogMaxH)) {
        Column(
          modifier = Modifier.fillMaxWidth().verticalScroll(forgeScroll),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
        Text("1-TAP MODULE PRESETS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          quickPresets.forEach { (pName, pCat, pPow) ->
            FilterChip(
              selected = name == pName,
              onClick = {
                name = pName
                category = pCat
                powerStr = pPow
                cooldownStr = if (pCat == "perk") "0" else "6"
              },
              label = { Text(pName, style = MaterialTheme.typography.labelSmall) },
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }
        OutlinedTextField(
          value = name,
          onValueChange = { name = it.take(50) },
          label = { Text("Module Name (Optional)") },
          placeholder = { Text("e.g. Rift Nova Surge") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("custom_module_name_input"),
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          categoryOptions.forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat.replaceFirstChar { it.uppercase() }) },
              modifier = Modifier.heightIn(min = 48.dp),
            )
          }
        }
        OutlinedTextField(
          value = universeTag,
          onValueChange = { universeTag = it.take(40) },
          label = { Text("Universe Tag") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = description,
          onValueChange = { description = it.take(240) },
          label = { Text("Effect Description") },
          maxLines = 2,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = powerStr,
            onValueChange = { powerStr = it.filter { c -> c.isDigit() }.take(5) },
            label = { Text("Power (1-50000)") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = cooldownStr,
            onValueChange = { cooldownStr = it.filter { c -> c.isDigit() }.take(3) },
            label = { Text("Cooldown (s)") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
      }
      }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val resolvedName = name.trim().ifBlank { "Custom ${category.replaceFirstChar { it.uppercase() }} Module" }
          val hex = when (category) {
            "perk" -> "#00E676"
            "power" -> "#7C4DFF"
            "upgrade" -> "#FFAB40"
            else -> "#00E5FF"
          }
          onConfirm(
            resolvedName,
            category,
            universeTag.trim().ifBlank { "UnknownOS Custom" },
            description.trim().ifBlank { "Custom forged multiverse module." },
            cooldownStr.toLongOrNull() ?: if (category == "perk") 0L else 6L,
            powerStr.toLongOrNull() ?: 260L,
            hex,
          )
        },
        modifier = Modifier.heightIn(min = 48.dp).testTag("confirm_forge_module_btn"),
      ) { Text("Forge") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cancel") }
    },
  )
}

@Composable
private fun VehiclesCollectionTab(
  armory: List<ArmoryItem>,
  totalEssence: Long,
  progression: OperatorProgressionState,
  onToggleEquip: (ArmoryItem) -> Unit,
  onUpgradeItem: (ArmoryItem) -> Unit,
  onUpgradeArmoryItemStar: (String) -> Unit,
  onOpenForgeVehicle: () -> Unit,
  onDeleteItem: (String) -> Unit,
  onSetSpecialEdition: (itemKey: String, editionId: String) -> Unit = { _, _ -> },
) {
  val vehicleItems = remember(armory) { armory.filter { it.category == "vehicle" } }
  val activeVehicleItem = vehicleItems.firstOrNull { it.equipped } ?: vehicleItems.firstOrNull()
  val activeSpec = activeVehicleItem?.let { MultiverseVehicleCatalog.byId(it.id) }
    ?: MultiverseVehicleCatalog.vehicles.first()
  val customVehicles = vehicleItems.filter { item -> MultiverseVehicleCatalog.byId(item.id) == null }

  MenuLazyColumn(
    modifier = Modifier.fillMaxSize().testTag("vehicles_collection_list"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      val vColor = Color(activeSpec.accentHex)
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = vColor.copy(alpha = 0.12f),
        modifier = Modifier.fillMaxWidth().border(1.5.dp, vColor, RoundedCornerShape(16.dp)),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "ACTIVE COLLECTION VEHICLE",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = vColor,
            )
            OutlinedButton(
              onClick = onOpenForgeVehicle,
              modifier = Modifier.heightIn(min = 48.dp).testTag("forge_custom_vehicle_btn"),
            ) {
              Text("+ Forge Vehicle", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
          }
          Text(
            text = "${activeSpec.name} (${activeSpec.vehicleType})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Ability: ${activeSpec.specialAbility} • Buff: ${activeSpec.passiveCombatBuff}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "SPD ${activeSpec.speedRating} • ARM ${activeSpec.armorRating} • FP ${activeSpec.firepowerRating} • Tier ${activeVehicleItem?.tier ?: 1} / ${activeVehicleItem?.let { progression.armoryItemStar(it.id) } ?: 1}★",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = vColor,
            modifier = Modifier.testTag("active_vehicle_stats_summary"),
          )
        }
      }
    }

    item {
      SpecialEditionSelectorCard(
        title = "VEHICLE SPECIAL EDITION (${activeSpec.name})",
        itemKey = "vehicle:${activeSpec.id}",
        progression = progression,
        onSelectEdition = onSetSpecialEdition,
      )
    }

    items(MultiverseVehicleCatalog.vehicles, key = { it.id }) { spec: VehicleCollectionSpec ->
      val item = vehicleItems.firstOrNull { it.id == spec.id }
      val isEquipped = item?.equipped == true
      val tier = item?.tier?.toInt() ?: 1
      val starLevel = progression.armoryItemStar(spec.id)
      val maxTier = maxOf(item?.maxTier ?: 60L, 60L).toInt()
      val upgradeCost = UpgradeCosts.armoryModTier(tier)
      val starCost = UpgradeCosts.armoryModStar(starLevel)
      val accent = Color(spec.accentHex)

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isEquipped) accent.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(if (isEquipped) 2.dp else 1.dp, if (isEquipped) accent else MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(6.dp), color = accent.copy(alpha = 0.2f)) {
                  Text(
                    text = spec.vehicleType.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
                Text(
                  text = "${spec.universeTag} • T$tier/$maxTier • $starLevel★",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(ProgressionCatalog.starMeta(starLevel).colorHex),
                )
              }
              Spacer(Modifier.height(2.dp))
              Text(spec.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Button(
              onClick = { if (item != null) onToggleEquip(item) },
              enabled = item != null,
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isEquipped) Color(0xFF00E676) else accent,
                contentColor = Color.Black,
              ),
              modifier = Modifier.heightIn(min = 48.dp).testTag("equip_vehicle_btn_${spec.id}"),
            ) {
              Text(if (isEquipped) "EQUIPPED" else "EQUIP", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
            }
          }

          Text(spec.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("SPD ${spec.speedRating}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
            Text("ARM ${spec.armorRating}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF00E676))
            Text("FP ${spec.firepowerRating}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFFF3D71))
          }
          Text(
            text = "Ability: ${spec.specialAbility} • Passive: ${spec.passiveCombatBuff}",
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.SemiBold,
          )

          if (item != null) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedButton(
                onClick = { onUpgradeItem(item) },
                enabled = tier < maxTier && totalEssence >= upgradeCost,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("upgrade_vehicle_tier_${spec.id}"),
              ) {
                Text(
                  text = if (tier >= maxTier) "TIER MAX" else "Tier ${tier + 1} ($upgradeCost B)",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                )
              }
              OutlinedButton(
                onClick = { onUpgradeArmoryItemStar(item.id) },
                enabled = starLevel < StarRankMeta.MAX_STARS && totalEssence >= starCost,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("upgrade_vehicle_star_${spec.id}"),
              ) {
                Text(
                  text = if (starLevel >= StarRankMeta.MAX_STARS) "STAR MAX" else "Star ${starLevel + 1}★ ($starCost B)",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }
        }
      }
    }

    if (customVehicles.isNotEmpty()) {
      item {
        Text("CUSTOM FORGED VEHICLES", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFF00E5FF))
      }
      items(customVehicles, key = { it.id }) { customItem ->
        ArmoryModuleCard(
          item = customItem,
          totalEssence = totalEssence,
          starLevel = progression.armoryItemStar(customItem.id),
          onToggleEquip = { onToggleEquip(customItem) },
          onUpgrade = { onUpgradeItem(customItem) },
          onUpgradeStar = { onUpgradeArmoryItemStar(customItem.id) },
          onDelete = if (customItem.isCustom) ({ onDeleteItem(customItem.id) }) else null,
        )
      }
    }
  }
}

fun parseHexSafe(hex: String, fallback: Color): Color {
  return try {
    Color(hex.toColorInt())
  } catch (_: Exception) {
    fallback
  }
}
