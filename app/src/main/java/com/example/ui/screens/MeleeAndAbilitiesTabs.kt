package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ArmoryItem
import com.example.data.model.MeleeCustomization
import com.example.data.model.MeleeWeaponSpec
import com.example.data.model.MultiverseSystemsCatalog
import com.example.data.model.OperatorProgressionState
import com.example.data.model.PowerTier
import com.example.data.model.ProgressionCatalog
import com.example.data.model.SpecialAbilityCustomization
import com.example.data.model.SpecialEditionSpec
import com.example.data.model.StarRankMeta
import com.example.data.model.UpgradeCosts
import com.example.ui.components.MenuLazyColumn
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val meleeSlashSwatches: List<Pair<String, Long>> = listOf(
  "Cyan Arc" to 0xFF00E5FF,
  "Crimson" to 0xFFFF1744,
  "Hellfire" to 0xFFFF3D71,
  "Aether" to 0xFFE040FB,
  "Prime Gold" to 0xFFFFD54F,
  "Emerald 115" to 0xFF00E676,
)

private val abilityColorSwatches: List<Pair<String, Long>> = listOf(
  "Void Violet" to 0xFFB388FF,
  "Conductive Cyan" to 0xFF00E5FF,
  "Solar Ember" to 0xFFFF6D00,
  "Bio-Crimson" to 0xFFFF1744,
  "Spirit Green" to 0xFF00E676,
  "Prime Gold" to 0xFFFFD54F,
)

@Composable
fun SpecialEditionSelectorCard(
  title: String,
  itemKey: String,
  progression: OperatorProgressionState,
  onSelectEdition: (itemKey: String, editionId: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val activeEdition = progression.specialEdition(itemKey)
  val edColor = Color(activeEdition.accentHex)
  val safeTagKey = remember(itemKey) { itemKey.replace(":", "_") }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = edColor.copy(alpha = 0.08f),
    modifier = modifier
      .fillMaxWidth()
      .border(1.3.dp, edColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
      .testTag("special_edition_card_$safeTagKey"),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = edColor,
          )
          Text(
            text = "${activeEdition.name} • ${activeEdition.summary}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = edColor.copy(alpha = 0.22f),
          modifier = Modifier.border(1.dp, edColor.copy(alpha = 0.7f), RoundedCornerShape(8.dp)),
        ) {
          Text(
            text = activeEdition.shortTag,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = edColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ProgressionCatalog.specialEditions.forEach { ed: SpecialEditionSpec ->
          val selected = activeEdition.id == ed.id
          val chipAccent = Color(ed.accentHex)
          FilterChip(
            selected = selected,
            onClick = { onSelectEdition(itemKey, ed.id) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = chipAccent.copy(alpha = 0.22f),
              selectedLabelColor = chipAccent,
            ),
            label = {
              Text(
                text = ed.shortTag,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
              )
            },
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("special_edition_${safeTagKey}_${ed.id}"),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MeleeWeaponsTab(
  progression: OperatorProgressionState,
  totalBlueEssence: Long,
  onUpdateMeleeCustom: ((MeleeCustomization) -> MeleeCustomization) -> Unit,
  onToggleMultiMeleeEquip: (String) -> Unit,
  onUpgradeMeleeTier: (String) -> Unit,
  onUpgradeMeleeStar: (String) -> Unit,
  onSetSpecialEdition: (itemKey: String, editionId: String) -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  val mc = progression.meleeCustom
  val multiMelee = progression.effectiveMeleeList()
  val activeMelee = ProgressionCatalog.meleeById(mc.equippedMeleeId)
  val mTier = progression.meleeTier(activeMelee.id)
  val mStar = progression.meleeStar(activeMelee.id)
  val mTierMeta = ProgressionCatalog.tierMeta(mTier)
  val mStarMeta = ProgressionCatalog.starMeta(mStar)
  val tierCost = UpgradeCosts.meleeTier(mTier)
  val starCost = UpgradeCosts.meleeStar(mStar)
  val activeEdition = progression.specialEdition("melee:${activeMelee.id}")
  val slashColor = Color(mc.slashColorHex)
  val editionAccent = Color(activeEdition.accentHex)

  MenuLazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("melee_weapons_list"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.5.dp, slashColor.copy(alpha = 0.8f), RoundedCornerShape(16.dp)),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(width = 112.dp, height = 104.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                  Brush.radialGradient(
                    colors = listOf(editionAccent.copy(alpha = 0.24f), Color(0xFF0A101D)),
                  ),
                )
                .border(1.2.dp, editionAccent.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
            ) {
              MeleeWeaponPreviewCanvas(
                spec = activeMelee,
                slashColor = slashColor,
                editionAccent = editionAccent,
                finishId = mc.finishId,
                modifier = Modifier.fillMaxSize(),
              )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = editionAccent.copy(alpha = 0.2f),
                ) {
                  Text(
                    text = "${activeEdition.shortTag} • ${activeMelee.archetypeTag.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = editionAccent,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
                Text(
                  text = "T$mTier/${PowerTier.MAX_TIER} • ${mStar}★/${StarRankMeta.MAX_STARS}★",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(mTierMeta.colorHex),
                  modifier = Modifier.testTag("melee_tier_star_badge"),
                )
              }
              Text(
                text = activeMelee.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${activeMelee.universeOrigin} • ${activeMelee.summary}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              val estDmg = (activeMelee.baseDamage * mTierMeta.multiplier * mStarMeta.multiplier * activeEdition.damageMult).toInt()
              Text(
                text = "EST DMG $estDmg • RNG ${String.format(Locale.US, "%.2f", activeMelee.rangeRadius)}m • SIPHON +${activeMelee.siphonShield} SHD • ${mStarMeta.label}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = slashColor,
              )
            }
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = { onUpgradeMeleeTier(activeMelee.id) },
              enabled = mTier < PowerTier.MAX_TIER && totalBlueEssence >= tierCost,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("upgrade_melee_tier_btn"),
            ) {
              Text(
                text = if (mTier >= PowerTier.MAX_TIER) "MAX T${PowerTier.MAX_TIER}" else "Tier +1 ($tierCost B)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
              )
            }
            OutlinedButton(
              onClick = { onUpgradeMeleeStar(activeMelee.id) },
              enabled = mStar < StarRankMeta.MAX_STARS && totalBlueEssence >= starCost,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("upgrade_melee_star_btn"),
            ) {
              Text(
                text = if (mStar >= StarRankMeta.MAX_STARS) "${StarRankMeta.MAX_STARS}★ MAX" else "Star +1 ($starCost B)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "MELEE ARSENAL (${multiMelee.size}/2 EQUIPPED • ${ProgressionCatalog.meleeWeapons.size} MODELS)",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "Dual Loadout: ${multiMelee.joinToString(" + ") { ProgressionCatalog.meleeById(it).name }}",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF00E5FF),
          modifier = Modifier.testTag("melee_loadout_summary"),
        )
      }
      Spacer(Modifier.height(6.dp))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(ProgressionCatalog.meleeWeapons, key = { it.id }) { spec ->
          val isPrimary = spec.id == mc.equippedMeleeId
          val inDual = multiMelee.contains(spec.id)
          val itemTier = progression.meleeTier(spec.id)
          val itemStar = progression.meleeStar(spec.id)
          val itemEdition = progression.specialEdition("melee:${spec.id}")
          val cardColor = Color(spec.defaultColorHex)

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isPrimary) cardColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
            modifier = Modifier
              .width(236.dp)
              .clip(RoundedCornerShape(14.dp))
              .combinedClickable(
                onClick = {
                  onUpdateMeleeCustom {
                    it.copy(equippedMeleeId = spec.id, slashColorHex = spec.defaultColorHex)
                  }
                },
                onLongClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  onToggleMultiMeleeEquip(spec.id)
                },
              )
              .border(
                width = if (isPrimary) 2.dp else 1.dp,
                color = if (isPrimary) cardColor else if (inDual) Color(0xFF00E676) else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(14.dp),
              )
              .testTag("select_melee_${spec.id}"),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${spec.archetypeTag.uppercase()} • ${itemEdition.shortTag}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(itemEdition.accentHex),
                )
                Text(
                  text = "T$itemTier • ${itemStar}★",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = cardColor,
                )
              }
              Text(
                text = spec.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${spec.universeOrigin} • DMG ${spec.baseDamage} • ${spec.elementId.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              OutlinedButton(
                onClick = { onToggleMultiMeleeEquip(spec.id) },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("dual_equip_melee_${spec.id}"),
              ) {
                Text(
                  text = when {
                    isPrimary -> "PRIMARY ACTIVE (${multiMelee.size}/2)"
                    inDual -> "DUAL-EQUIPPED (${multiMelee.size}/2)"
                    else -> "+ Dual-Equip"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (inDual) Color(0xFF00E676) else MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }

    item {
      SpecialEditionSelectorCard(
        title = "MELEE SPECIAL EDITION (${activeMelee.name})",
        itemKey = "melee:${activeMelee.id}",
        progression = progression,
        onSelectEdition = onSetSpecialEdition,
      )
    }

    item {
      MeleeChipGroup(
        title = "BLADE EDGE & STRIKE PROFILE",
        options = ProgressionCatalog.meleeEdges,
        selectedId = mc.bladeEdgeId,
        tagPrefix = "melee_edge",
        onSelect = { id -> onUpdateMeleeCustom { it.copy(bladeEdgeId = id) } },
      )
    }

    item {
      MeleeChipGroup(
        title = "HILT GRIP & SERVO COUPLER",
        options = ProgressionCatalog.meleeHilts,
        selectedId = mc.hiltGripId,
        tagPrefix = "melee_hilt",
        onSelect = { id -> onUpdateMeleeCustom { it.copy(hiltGripId = id) } },
      )
    }

    item {
      MeleeChipGroup(
        title = "POMMEL CORE & SIPHON CAPACITOR",
        options = ProgressionCatalog.meleePommels,
        selectedId = mc.pommelCoreId,
        tagPrefix = "melee_pommel",
        onSelect = { id -> onUpdateMeleeCustom { it.copy(pommelCoreId = id) } },
      )
    }

    item {
      MeleeChipGroup(
        title = "ELEMENTAL INFUSION MOD",
        options = ProgressionCatalog.meleeElements,
        selectedId = mc.elementModId,
        tagPrefix = "melee_element",
        onSelect = { id -> onUpdateMeleeCustom { it.copy(elementModId = id) } },
      )
    }

    item {
      MeleeChipGroup(
        title = "METAL FINISH & CAMO",
        options = ProgressionCatalog.meleeFinishes,
        selectedId = mc.finishId,
        tagPrefix = "melee_finish",
        onSelect = { id -> onUpdateMeleeCustom { it.copy(finishId = id) } },
      )
    }

    item {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("SLASH ARC ENERGY COLOR", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            meleeSlashSwatches.forEach { (label, hex) ->
              val selected = mc.slashColorHex == hex
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(hex))
                    .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else MaterialTheme.colorScheme.outline, CircleShape)
                    .combinedClickable(
                      onClick = { onUpdateMeleeCustom { it.copy(slashColorHex = hex) } },
                      onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onUpdateMeleeCustom { it.copy(slashColorHex = hex) }
                      },
                    )
                    .testTag("melee_swatch_$label"),
                )
                Spacer(Modifier.height(4.dp))
                Text(label, style = MaterialTheme.typography.labelSmall)
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SpecialAbilitiesTab(
  armory: List<ArmoryItem>,
  progression: OperatorProgressionState,
  totalBlueEssence: Long,
  onToggleEquipArmoryItem: (ArmoryItem) -> Unit,
  onUpgradeArmoryItem: (ArmoryItem) -> Unit,
  onUpgradeArmoryItemStar: (String) -> Unit,
  onUpdateAbilityCustom: ((SpecialAbilityCustomization) -> SpecialAbilityCustomization) -> Unit,
  onSelectMagicSpell: (String) -> Unit,
  onUnlockOrUpgradeMagicSpell: (String, String) -> Unit,
  onSetSpecialEdition: (itemKey: String, editionId: String) -> Unit,
  onSetAllEquippedSpecialEdition: (editionId: String) -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  val ac = progression.abilityCustom
  val specialItems = remember(armory) {
    armory.filter { it.category == "power" || it.category == "consumable" }
  }
  val primaryPower = specialItems.firstOrNull { it.id == ac.equippedPowerId }
    ?: specialItems.firstOrNull { it.equipped }
    ?: specialItems.firstOrNull()
  val activeSpell = MultiverseSystemsCatalog.spellById(progression.magicState.activeSpellId)
  val activePowerKey = "ability:${primaryPower?.id ?: ac.equippedPowerId}"
  val activeEdition = progression.specialEdition(activePowerKey)
  val auraColor = Color(ac.abilityColorHex)
  val editionColor = Color(activeEdition.accentHex)

  MenuLazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("special_abilities_list"),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.5.dp, auraColor.copy(alpha = 0.8f), RoundedCornerShape(16.dp)),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0A101E))
                .border(1.2.dp, editionColor.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
            ) {
              AbilityAuraPreviewCanvas(
                auraShapeId = ac.auraShapeId,
                auraColor = auraColor,
                editionAccent = editionColor,
                modifier = Modifier.fillMaxSize(),
              )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "SPECIAL ABILITIES & MAGIC LAB",
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = auraColor,
                )
                Surface(shape = RoundedCornerShape(6.dp), color = editionColor.copy(alpha = 0.22f)) {
                  Text(
                    text = activeEdition.shortTag,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = editionColor,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
              Text(
                text = "${primaryPower?.name ?: "Signature Power"} + ${activeSpell.name}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "Aura: ${ac.auraShapeId.replace("aura_", "").uppercase()} • DMG x${String.format(Locale.US, "%.2f", activeEdition.damageMult)} • Haste x${String.format(Locale.US, "%.2f", activeEdition.speedOrHasteMult)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF00E5FF),
              )
            }
          }
        }
      }
    }

    item {
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF131A2D),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.5.dp, Color(0xFFFFD54F).copy(alpha = 0.7f), RoundedCornerShape(16.dp))
          .testTag("apply_all_special_edition_card"),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "SPECIAL EDITION STUDIO — APPLY TO EVERYTHING EQUIPPED",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFFFD54F),
          )
          Text(
            text = "Tap any Special Edition below to transform ALL currently equipped Weapons, Melee, Wonder Weapons, Gear, Equipment, Outfits, Powers, Magic & Companions at once.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            ProgressionCatalog.specialEditions.forEach { ed ->
              val edAccent = Color(ed.accentHex)
              Button(
                onClick = { onSetAllEquippedSpecialEdition(ed.id) },
                colors = ButtonDefaults.buttonColors(
                  containerColor = edAccent.copy(alpha = 0.22f),
                  contentColor = edAccent,
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .heightIn(min = 48.dp)
                  .border(1.dp, edAccent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                  .testTag("apply_all_edition_${ed.id}"),
              ) {
                Text(
                  text = "ALL → ${ed.shortTag}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.ExtraBold,
                )
              }
            }
          }
        }
      }
    }

    item {
      SpecialEditionSelectorCard(
        title = "ACTIVE POWER SPECIAL EDITION (${primaryPower?.name ?: ac.equippedPowerId})",
        itemKey = activePowerKey,
        progression = progression,
        onSelectEdition = onSetSpecialEdition,
      )
    }

    item {
      MeleeChipGroup(
        title = "ABILITY AMPLIFIER MATRIX",
        options = ProgressionCatalog.abilityAmplifiers,
        selectedId = ac.amplifierModId,
        tagPrefix = "ability_amp",
        onSelect = { id -> onUpdateAbilityCustom { it.copy(amplifierModId = id) } },
      )
    }

    item {
      MeleeChipGroup(
        title = "ELEMENTAL ABILITY INFUSION",
        options = ProgressionCatalog.abilityInfusions,
        selectedId = ac.elementInfusionId,
        tagPrefix = "ability_infusion",
        onSelect = { id -> onUpdateAbilityCustom { it.copy(elementInfusionId = id) } },
      )
    }

    item {
      MeleeChipGroup(
        title = "COOLDOWN & ENERGY CAPACITOR",
        options = ProgressionCatalog.abilityCores,
        selectedId = ac.cooldownCoreId,
        tagPrefix = "ability_core",
        onSelect = { id -> onUpdateAbilityCustom { it.copy(cooldownCoreId = id) } },
      )
    }

    item {
      MeleeChipGroup(
        title = "ABILITY AURA & PROJECTILE PATTERN",
        options = ProgressionCatalog.abilityAuraShapes,
        selectedId = ac.auraShapeId,
        tagPrefix = "ability_aura",
        onSelect = { id -> onUpdateAbilityCustom { it.copy(auraShapeId = id) } },
      )
    }

    item {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("ABILITY VORTEX COLOR", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            abilityColorSwatches.forEach { (label, hex) ->
              val selected = ac.abilityColorHex == hex
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(hex))
                    .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else MaterialTheme.colorScheme.outline, CircleShape)
                    .combinedClickable(
                      onClick = { onUpdateAbilityCustom { it.copy(abilityColorHex = hex) } },
                      onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onUpdateAbilityCustom { it.copy(abilityColorHex = hex) }
                      },
                    )
                    .testTag("ability_swatch_$label"),
                )
                Spacer(Modifier.height(4.dp))
                Text(label, style = MaterialTheme.typography.labelSmall)
              }
            }
          }
        }
      }
    }

    item {
      Text(
        text = "SPECIAL POWERS & OVERDRIVE CONSUMABLES (${specialItems.count { it.equipped }} EQUIPPED)",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
    }

    items(specialItems, key = { it.id }) { item ->
      val isPrimary = item.id == ac.equippedPowerId
      val tier = item.tier.toInt()
      val maxTier = item.maxTier.toInt().coerceAtLeast(PowerTier.MAX_TIER)
      val starLevel = progression.armoryItemStar(item.id)
      val tierCost = UpgradeCosts.armoryModTier(tier)
      val starCost = UpgradeCosts.armoryModStar(starLevel)
      val itemEdition = progression.specialEdition("ability:${item.id}")
      val accent = parseHexSafe(item.accentColorHex, Color(0xFFB388FF))

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isPrimary) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(
            width = if (isPrimary || item.equipped) 1.8.dp else 1.dp,
            color = if (isPrimary) accent else if (item.equipped) Color(0xFF00E676) else MaterialTheme.colorScheme.outline,
            shape = RoundedCornerShape(14.dp),
          )
          .testTag("ability_item_card_${item.id}"),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = "${item.category.uppercase()} • ${itemEdition.shortTag}",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(itemEdition.accentHex),
                )
                Text(
                  text = "T$tier/$maxTier • ${starLevel}★",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(ProgressionCatalog.starMeta(starLevel).colorHex),
                )
              }
              Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text(
                text = "${item.universeTag} • ${item.description}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.End) {
              Button(
                onClick = { onToggleEquipArmoryItem(item) },
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (item.equipped) Color(0xFF00E676) else accent,
                  contentColor = Color.Black,
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.heightIn(min = 48.dp).testTag("toggle_ability_equip_${item.id}"),
              ) {
                Text(if (item.equipped) "EQUIPPED" else "EQUIP", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
              }
            }
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = {
                onUpdateAbilityCustom {
                  it.copy(
                    equippedPowerId = item.id,
                    abilityColorHex = itemEdition.accentHex,
                  )
                }
              },
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("set_primary_ability_${item.id}"),
            ) {
              Text(
                text = if (isPrimary) "PRIMARY POWER ★" else "Set Primary",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (isPrimary) accent else MaterialTheme.colorScheme.primary,
              )
            }
            OutlinedButton(
              onClick = { onUpgradeArmoryItem(item) },
              enabled = tier < maxTier && totalBlueEssence >= tierCost,
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("upgrade_ability_tier_${item.id}"),
            ) {
              Text(if (tier >= maxTier) "T$maxTier MAX" else "T+1 ($tierCost B)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = { onUpgradeArmoryItemStar(item.id) },
              enabled = starLevel < StarRankMeta.MAX_STARS && totalBlueEssence >= starCost,
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .testTag("upgrade_ability_star_${item.id}"),
            ) {
              Text(if (starLevel >= StarRankMeta.MAX_STARS) "${StarRankMeta.MAX_STARS}★" else "★+1 ($starCost B)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
          }

          SpecialEditionSelectorCard(
            title = "SPECIAL EDITION (${item.name})",
            itemKey = "ability:${item.id}",
            progression = progression,
            onSelectEdition = onSetSpecialEdition,
          )
        }
      }
    }

    item {
      Text(
        text = "ARCANE MAGIC SPELLS (${progression.magicState.unlockedSpells.size}/${MultiverseSystemsCatalog.magicSpells.size} UNLOCKED • GOLD ${progression.gold})",
        style = MaterialTheme.typography.titleMedium,
        color = Color(0xFFE040FB),
      )
    }

    items(MultiverseSystemsCatalog.magicSpells, key = { it.id }) { spell ->
      val unlocked = progression.magicState.unlockedSpells.contains(spell.id)
      val isActive = progression.magicState.activeSpellId == spell.id
      val spellTier = progression.magicState.spellTier(spell.id)
      val spellColor = Color(spell.colorHex)
      val spellEdition = progression.specialEdition("magic:${spell.id}")

      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) spellColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        modifier = Modifier
          .fillMaxWidth()
          .border(
            width = if (isActive) 1.8.dp else 1.dp,
            color = if (isActive) spellColor else MaterialTheme.colorScheme.outline,
            shape = RoundedCornerShape(14.dp),
          )
          .testTag("magic_spell_card_${spell.id}"),
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${spell.shortTag} • MANA ${spell.manaCost.toInt()} • T$spellTier/${PowerTier.MAX_TIER} • ${spellEdition.shortTag}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = spellColor,
              )
              Text(spell.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text(spell.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Button(
              onClick = {
                if (unlocked) onSelectMagicSpell(spell.id)
                else onUnlockOrUpgradeMagicSpell(spell.id, "gold")
              },
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isActive) Color(0xFF00E676) else spellColor,
                contentColor = Color.Black,
              ),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("select_spell_${spell.id}"),
            ) {
              Text(
                text = when {
                  isActive -> "ACTIVE"
                  unlocked -> "EQUIP"
                  else -> "UNLOCK (${spell.unlockGold}G)"
                },
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          if (unlocked) {
            OutlinedButton(
              onClick = { onUnlockOrUpgradeMagicSpell(spell.id, "gold") },
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("upgrade_spell_${spell.id}"),
            ) {
              Text(
                text = if (spellTier >= PowerTier.MAX_TIER) "SPELL MAX T${PowerTier.MAX_TIER}" else "Upgrade Spell Tier (${spellTier * 400} Gold)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
              )
            }
            SpecialEditionSelectorCard(
              title = "SPELL SPECIAL EDITION (${spell.name})",
              itemKey = "magic:${spell.id}",
              progression = progression,
              onSelectEdition = onSetSpecialEdition,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MeleeChipGroup(
  title: String,
  options: List<Pair<String, String>>,
  selectedId: String,
  tagPrefix: String,
  onSelect: (String) -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options, key = { it.first }) { (id, label) ->
          val isSelected = selectedId == id
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(10.dp))
              .combinedClickable(
                onClick = { onSelect(id) },
                onLongClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  onSelect(id)
                },
              )
              .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(10.dp),
              )
              .testTag("${tagPrefix}_$id"),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MeleeWeaponPreviewCanvas(
  spec: MeleeWeaponSpec,
  slashColor: Color,
  editionAccent: Color,
  finishId: String,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val cx = w * 0.5f
    val cy = h * 0.5f
    val finishTint = when (finishId) {
      "finish_pack_a_punch" -> Color(0xFFFF6D00)
      "finish_dark_aether" -> Color(0xFFE040FB)
      "finish_damascus_gold" -> Color(0xFFFFD54F)
      "finish_sketchbook" -> Color(0xFFF1F5F9)
      else -> Color(0xFFCBD5E1)
    }

    // Outer special-edition aura ring
    drawCircle(
      color = editionAccent.copy(alpha = 0.28f),
      radius = minOf(w, h) * 0.38f,
      center = Offset(cx, cy),
      style = Stroke(width = 3f),
    )

    when (spec.archetypeTag) {
      "knuckles" -> {
        drawRoundRect(
          color = finishTint,
          topLeft = Offset(cx - w * 0.25f, cy - h * 0.14f),
          size = Size(w * 0.50f, h * 0.28f),
          cornerRadius = CornerRadius(14f, 14f),
          style = Stroke(width = 6f),
        )
        for (i in -1..1) {
          drawCircle(
            color = slashColor,
            radius = 6f,
            center = Offset(cx + i * w * 0.13f, cy - h * 0.18f),
          )
        }
      }
      "claws" -> {
        for (i in -1..1) {
          val offsetX = i * w * 0.10f
          val path = Path().apply {
            moveTo(cx + offsetX - w * 0.14f, cy + h * 0.25f)
            lineTo(cx + offsetX + w * 0.14f, cy - h * 0.28f)
            lineTo(cx + offsetX + w * 0.04f, cy + h * 0.25f)
            close()
          }
          drawPath(path, slashColor)
        }
      }
      "axe" -> {
        drawLine(
          color = finishTint,
          start = Offset(cx - w * 0.20f, cy + h * 0.30f),
          end = Offset(cx + w * 0.18f, cy - h * 0.26f),
          strokeWidth = 7f,
          cap = StrokeCap.Round,
        )
        val axeHead = Path().apply {
          moveTo(cx + w * 0.06f, cy - h * 0.10f)
          lineTo(cx + w * 0.28f, cy - h * 0.30f)
          lineTo(cx + w * 0.32f, cy + h * 0.06f)
          close()
        }
        drawPath(axeHead, slashColor)
      }
      "chains" -> {
        for (sign in listOf(-1f, 1f)) {
          val blade = Path().apply {
            moveTo(cx + sign * w * 0.04f, cy + h * 0.26f)
            lineTo(cx + sign * w * 0.30f, cy - h * 0.24f)
            lineTo(cx + sign * w * 0.12f, cy - h * 0.08f)
            close()
          }
          drawPath(blade, slashColor)
          drawLine(
            color = finishTint,
            start = Offset(cx, cy + h * 0.32f),
            end = Offset(cx + sign * w * 0.08f, cy + h * 0.18f),
            strokeWidth = 4f,
          )
        }
      }
      "amp" -> {
        drawLine(finishTint, Offset(cx - w * 0.18f, cy + h * 0.30f), Offset(cx + w * 0.06f, cy - h * 0.06f), strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(slashColor, Offset(cx + w * 0.06f, cy - h * 0.06f), Offset(cx + w * 0.24f, cy - h * 0.28f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(slashColor, Offset(cx + w * 0.06f, cy - h * 0.06f), Offset(cx - w * 0.02f, cy - h * 0.30f), strokeWidth = 6f, cap = StrokeCap.Round)
      }
      "wrench" -> {
        drawLine(finishTint, Offset(cx - w * 0.22f, cy + h * 0.26f), Offset(cx + w * 0.14f, cy - h * 0.16f), strokeWidth = 9f, cap = StrokeCap.Round)
        drawArc(
          color = finishTint,
          startAngle = 35f,
          sweepAngle = 290f,
          useCenter = false,
          topLeft = Offset(cx + w * 0.04f, cy - h * 0.30f),
          size = Size(w * 0.24f, w * 0.24f),
          style = Stroke(width = 7f, cap = StrokeCap.Round),
        )
        drawCircle(slashColor, radius = 7f, center = Offset(cx, cy + h * 0.04f))
      }
      else -> {
        // Sword / Katana / Knife
        drawLine(
          color = finishTint,
          start = Offset(cx - w * 0.24f, cy + h * 0.26f),
          end = Offset(cx - w * 0.10f, cy + h * 0.10f),
          strokeWidth = 8f,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = editionAccent,
          start = Offset(cx - w * 0.18f, cy + h * 0.02f),
          end = Offset(cx - w * 0.02f, cy + h * 0.18f),
          strokeWidth = 6f,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = slashColor,
          start = Offset(cx - w * 0.10f, cy + h * 0.10f),
          end = Offset(cx + w * 0.26f, cy - h * 0.28f),
          strokeWidth = 9f,
          cap = StrokeCap.Round,
        )
      }
    }
  }
}

@Composable
private fun AbilityAuraPreviewCanvas(
  auraShapeId: String,
  auraColor: Color,
  editionAccent: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val r = minOf(size.width, size.height) * 0.36f
    drawCircle(
      color = editionAccent.copy(alpha = 0.22f),
      radius = r * 1.05f,
      center = Offset(cx, cy),
    )
    when (auraShapeId) {
      "aura_mandala" -> {
        for (i in 0 until 8) {
          val a = (i * PI / 4.0).toFloat()
          drawLine(
            color = auraColor,
            start = Offset(cx + cos(a) * r * 0.3f, cy + sin(a) * r * 0.3f),
            end = Offset(cx + cos(a) * r, cy + sin(a) * r),
            strokeWidth = 3f,
            cap = StrokeCap.Round,
          )
        }
        drawCircle(editionAccent, radius = r * 0.7f, center = Offset(cx, cy), style = Stroke(width = 3f))
      }
      "aura_nova_bolts" -> {
        for (i in 0 until 6) {
          val a = (i * PI / 3.0).toFloat()
          drawCircle(
            color = auraColor,
            radius = 5f,
            center = Offset(cx + cos(a) * r * 0.85f, cy + sin(a) * r * 0.85f),
          )
        }
        drawCircle(editionAccent, radius = r * 0.42f, center = Offset(cx, cy))
      }
      "aura_tendril_web" -> {
        for (i in 0 until 6) {
          val a = (i * PI / 3.0).toFloat()
          val end = Offset(cx + cos(a) * r, cy + sin(a) * r)
          val ctrl = Offset(cx + cos(a + 0.5f) * r * 0.6f, cy + sin(a + 0.5f) * r * 0.6f)
          val p = Path().apply {
            moveTo(cx, cy)
            quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
          }
          drawPath(p, auraColor, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
        }
      }
      else -> {
        drawCircle(auraColor, radius = r * 0.9f, center = Offset(cx, cy), style = Stroke(width = 4f))
        drawCircle(editionAccent, radius = r * 0.55f, center = Offset(cx, cy), style = Stroke(width = 3f))
        drawCircle(auraColor, radius = r * 0.24f, center = Offset(cx, cy))
      }
    }
  }
}
