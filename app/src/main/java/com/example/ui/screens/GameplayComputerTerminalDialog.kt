package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.ui.components.MenuLazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ArmoryItem
import com.example.data.model.DogCompanionCatalog
import com.example.data.model.EquipmentSlotType
import com.example.data.model.HealingCatCatalog
import com.example.data.model.MultiverseArsenalCatalog
import com.example.data.model.MultiverseSystemsCatalog
import com.example.data.model.OperatorProgressionState
import com.example.data.model.PerkContainerType
import com.example.data.model.ProgressionCatalog
import com.example.data.model.WonderWeaponKind
import com.example.ui.components.AbilityGlyphIcon
import com.example.ui.components.DogCompanionVectorPortrait
import com.example.ui.components.ElementalPrismGlyphIcon
import com.example.ui.components.EquipmentGlyphIcon
import com.example.ui.components.HealingCatVectorPortrait
import com.example.ui.components.PackAPunchGlyphIcon
import com.example.ui.components.PerkGlyphIcon
import com.example.ui.components.WeaponGlyphIcon
import com.example.ui.theme.AppIcons
import java.util.Locale

@Composable
fun GameplayComputerTerminalDialog(
  sim: ArenaSimState,
  progression: OperatorProgressionState,
  armory: List<ArmoryItem>,
  onToggleHealingCat: (String) -> Unit = {},
  onToggleDogCompanion: (String) -> Unit = {},
  onOpenMapSwitcher: () -> Unit = {},
  onDismiss: () -> Unit,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  val places = remember(sim) { sim.placeDestinations() }
  val activeSpell = remember(sim.hudActiveSpellId) { MultiverseSystemsCatalog.spellById(sim.hudActiveSpellId) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
  ) {
    com.example.util.SyncDialogFullscreen()
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .safeDrawingPadding()
        .imePadding()
        .padding(12.dp),
      contentAlignment = Alignment.Center,
    ) {
      val dialogMaxH = if (maxHeight.value.isFinite()) (maxHeight * 0.94f).coerceAtLeast(240.dp).coerceAtMost(700.dp) else 680.dp
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 780.dp)
          .heightIn(max = dialogMaxH),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF070F1C).copy(alpha = 0.98f),
        border = BorderStroke(1.5.dp, Color(0xFF00E5FF).copy(alpha = 0.65f)),
      ) {
      Column(modifier = Modifier.padding(14.dp)) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            Surface(
              shape = CircleShape,
              color = Color(0xFF00E5FF).copy(alpha = 0.22f),
              modifier = Modifier.size(38.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(AppIcons.DesktopWindows, contentDescription = "Terminal Computer", tint = Color(0xFF00E5FF), modifier = Modifier.size(20.dp))
              }
            }
            Column {
              Text(
                "AEGIS UPLINK COMPUTER TERMINAL",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
              )
              Text(
                "Fast-Travel With Your Stuff • Change Weapons, Magic, Vehicle & Pets",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8),
              )
            }
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_computer_terminal_dialog"),
          ) {
            Icon(Icons.Filled.Close, contentDescription = "Close Terminal", tint = Color.White)
          }
        }

        Spacer(Modifier.height(8.dp))

        // Tabs
        TabRow(
          selectedTabIndex = selectedTab,
          containerColor = Color(0xFF0F1A2E),
          contentColor = Color(0xFF00E5FF),
          modifier = Modifier.clip(RoundedCornerShape(12.dp)),
        ) {
          Tab(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            text = { Text("🚀 Travel Areas", maxLines = 1, fontWeight = FontWeight.Bold) },
            modifier = Modifier.testTag("comp_tab_travel"),
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = { Text("⚔️ Change Gear", maxLines = 1, fontWeight = FontWeight.Bold) },
            modifier = Modifier.testTag("comp_tab_gear"),
          )
          Tab(
            selected = selectedTab == 2,
            onClick = { selectedTab = 2 },
            text = { Text("🐾 Companions", maxLines = 1, fontWeight = FontWeight.Bold) },
            modifier = Modifier.testTag("comp_tab_pets"),
          )
        }

        Spacer(Modifier.height(10.dp))

        when (selectedTab) {
          // Tab 0: Fast Travel to Different Areas with your Stuff
          0 -> {
            MenuLazyColumn(
              modifier = Modifier.weight(1f).fillMaxWidth(),
              contentPadding = PaddingValues(bottom = 24.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              item {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = Color(0xFF092433),
                  border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.5f)),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(AppIcons.Speed, contentDescription = null, tint = Color(0xFF00E5FF))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        "WARP WITH ALL YOUR STUFF PRESERVED",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E5FF),
                      )
                      Text(
                        "All equipped weapons, Pack-a-Punch tiers, Score (${sim.hudScore}), Cash ($${sim.availableTuuCashInMatch()}), Diamonds (${sim.availableDiamondsInMatch()}), Cats & Dogs teleport with you instantly!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE2E8F0),
                      )
                    }
                    OutlinedButton(
                      onClick = {
                        onDismiss()
                        onOpenMapSwitcher()
                      },
                      modifier = Modifier.heightIn(min = 48.dp).testTag("comp_warp_universe_map_btn"),
                    ) {
                      Text("Other Maps", style = MaterialTheme.typography.labelSmall)
                    }
                  }
                }
              }

              items(places.distinctBy { it.id }, key = { "travel_${it.id}" }) { dest ->
                val isCurrent = sim.hudCurrentPlaceName == dest.label
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (isCurrent) dest.accent.copy(alpha = 0.22f) else Color(0xFF10192C),
                  border = BorderStroke(1.dp, if (isCurrent) dest.accent else Color(0xFF334155)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Surface(
                      shape = CircleShape,
                      color = dest.accent.copy(alpha = 0.25f),
                      modifier = Modifier.size(36.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        Text(dest.kind.take(1), fontWeight = FontWeight.ExtraBold, color = dest.accent)
                      }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        "${dest.kind}: ${dest.label}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isCurrent) dest.accent else Color.White,
                      )
                      Text(
                        "Coords: (${String.format(Locale.US, "%.1f", dest.x)}, ${String.format(Locale.US, "%.1f", dest.y)}) • Safe Transit",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8),
                      )
                    }
                    Button(
                      onClick = {
                        sim.travelToPlace(dest.id)
                        onDismiss()
                      },
                      enabled = !isCurrent,
                      colors = ButtonDefaults.buttonColors(containerColor = dest.accent, contentColor = Color.Black),
                      modifier = Modifier.heightIn(min = 48.dp).testTag("comp_travel_${dest.id}"),
                    ) {
                      Text(if (isCurrent) "Current" else "Warp Here", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                  }
                }
              }
            }
          }

          // Tab 1: Change Your Stuff (Weapons, Magic Spells, Elemental Prism, Vehicles)
          1 -> {
            MenuLazyColumn(
              modifier = Modifier.weight(1f).fillMaxWidth(),
              contentPadding = PaddingValues(bottom = 24.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              item {
                Text(
                  "SELECT ACTIVE WEAPON (SWAP IN-GAME)",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF00E5FF),
                )
              }
              item {
                LazyRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  items(ProgressionCatalog.weapons, key = { "comp_wpn_${it.id}" }) { wpn ->
                    val isEquipped = sim.loadout.weaponSpec.id == wpn.id
                    val wpnAccent = Color(wpn.defaultTracerHex)
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = if (isEquipped) wpnAccent.copy(alpha = 0.22f) else Color(0xFF10192C),
                      border = BorderStroke(1.dp, if (isEquipped) wpnAccent else Color(0xFF334155)),
                      onClick = { sim.changeLoadoutWeaponInGame(wpn.id) },
                      modifier = Modifier.width(160.dp).heightIn(min = 96.dp).testTag("comp_select_wpn_${wpn.id}"),
                    ) {
                      Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                          WeaponGlyphIcon(weaponId = wpn.id, accentColor = wpnAccent, modifier = Modifier.size(24.dp))
                          Text(wpn.universeOrigin.uppercase(), style = MaterialTheme.typography.labelSmall, color = wpnAccent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(wpn.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (isEquipped) "ACTIVE" else "TAP TO EQUIP", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (isEquipped) Color(0xFF00E676) else Color(0xFF94A3B8))
                      }
                    }
                  }
                }
              }

              item {
                Text(
                  "SELECT MAGIC SPELL",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFE040FB),
                )
              }
              item {
                LazyRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  items(MultiverseSystemsCatalog.magicSpells, key = { "comp_spell_${it.id}" }) { spell ->
                    val isCurrent = sim.hudActiveSpellId == spell.id
                    val sCol = Color(spell.colorHex)
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = if (isCurrent) sCol.copy(alpha = 0.22f) else Color(0xFF10192C),
                      border = BorderStroke(1.dp, if (isCurrent) sCol else Color(0xFF334155)),
                      onClick = { sim.changeMagicSpellInGame(spell.id) },
                      modifier = Modifier.width(150.dp).heightIn(min = 86.dp).testTag("comp_select_spell_${spell.id}"),
                    ) {
                      Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                          AbilityGlyphIcon(abilityId = spell.id, accentColor = sCol, modifier = Modifier.size(20.dp))
                          Text(spell.shortTag, style = MaterialTheme.typography.labelSmall, color = sCol)
                        }
                        Text(spell.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                        Text(if (isCurrent) "ACTIVE" else "TAP SET", style = MaterialTheme.typography.labelSmall, color = if (isCurrent) Color(0xFF00E676) else Color(0xFF94A3B8))
                      }
                    }
                  }
                }
              }

              item {
                Text(
                  "PERK CANS & BOTTLES (ACTIVATE IN-GAME)",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF00E676),
                )
              }
              item {
                LazyRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  items(MultiverseArsenalCatalog.perkDrinks, key = { "comp_perk_${it.id}" }) { perk ->
                    val isActive = sim.activeMatchPerkIds.contains(perk.id)
                    val pCol = Color(perk.colorHex)
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = if (isActive) pCol.copy(alpha = 0.24f) else Color(0xFF10192C),
                      border = BorderStroke(1.dp, if (isActive) pCol else Color(0xFF334155)),
                      onClick = { sim.drinkPerkInGame(perk.id) },
                      modifier = Modifier.width(155.dp).heightIn(min = 92.dp).testTag("comp_drink_perk_${perk.id}"),
                    ) {
                      Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                          PerkGlyphIcon(
                            perkId = perk.id,
                            isBottle = perk.container == PerkContainerType.BOTTLE,
                            accentColor = pCol,
                            modifier = Modifier.size(28.dp),
                          )
                          Text(
                            if (perk.container == PerkContainerType.BOTTLE) "BOTTLE" else "CAN",
                            style = MaterialTheme.typography.labelSmall,
                            color = pCol,
                          )
                        }
                        Text(perk.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (isActive) "ACTIVE (+BOOST)" else "TAP TO DRINK", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (isActive) Color(0xFF00E676) else Color(0xFF94A3B8))
                      }
                    }
                  }
                }
              }

              item {
                Text(
                  "WONDER WEAPONS (ACTIVATE IN-GAME)",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFF3D71),
                )
              }
              item {
                LazyRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  items(WonderWeaponKind.entries, key = { "comp_ww_${it.id}" }) { ww ->
                    val isCurrent = sim.hudActiveWonder == ww
                    val wCol = Color(ww.accentHex)
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = if (isCurrent) wCol.copy(alpha = 0.25f) else Color(0xFF10192C),
                      border = BorderStroke(1.dp, if (isCurrent) wCol else Color(0xFF334155)),
                      onClick = { sim.activateWonderInGame(ww.id) },
                      modifier = Modifier.width(160.dp).heightIn(min = 90.dp).testTag("comp_wonder_${ww.id}"),
                    ) {
                      Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                          WeaponGlyphIcon(weaponId = ww.id, accentColor = wCol, modifier = Modifier.size(24.dp), isWonder = true)
                          Text(ww.shortTag, style = MaterialTheme.typography.labelSmall, color = wCol, maxLines = 1)
                        }
                        Text(ww.displayName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (isCurrent) "ACTIVE" else "TAP DEPLOY", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (isCurrent) Color(0xFF00E676) else Color(0xFF94A3B8))
                      }
                    }
                  }
                }
              }

              item {
                Text(
                  "LETHAL & TACTICAL EQUIPMENT (SWAP IN-GAME)",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFF9100),
                )
              }
              item {
                val allEq = remember(progression.customEquipment) { ProgressionCatalog.allEquipmentItems(progression.customEquipment) }
                LazyRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  items(allEq, key = { "comp_eq_${it.id}" }) { eq ->
                    val isCurrent = sim.equippedLethalItem.id == eq.id || sim.equippedTacticalItem.id == eq.id
                    val eqCol = Color(eq.defaultColorHex)
                    Surface(
                      shape = RoundedCornerShape(12.dp),
                      color = if (isCurrent) eqCol.copy(alpha = 0.22f) else Color(0xFF10192C),
                      border = BorderStroke(1.dp, if (isCurrent) eqCol else Color(0xFF334155)),
                      onClick = {
                        if (eq.slotType == EquipmentSlotType.LETHAL) sim.changeLethalInGame(eq.id) else sim.changeTacticalInGame(eq.id)
                      },
                      modifier = Modifier.width(155.dp).heightIn(min = 90.dp).testTag("comp_eq_${eq.id}"),
                    ) {
                      Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                          EquipmentGlyphIcon(equipmentId = eq.id, slotType = eq.slotType, accentColor = eqCol, modifier = Modifier.size(24.dp))
                          Text(eq.slotType.name, style = MaterialTheme.typography.labelSmall, color = eqCol)
                        }
                        Text(eq.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (isCurrent) "ACTIVE" else "TAP TO EQUIP", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (isCurrent) Color(0xFF00E676) else Color(0xFF94A3B8))
                      }
                    }
                  }
                }
              }

              item {
                Text(
                  "ELEMENTAL PRISM / DAMAGE CONDUIT",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFFFFD54F),
                )
              }
              item {
                LazyRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  items(ArenaDamageType.entries) { element ->
                    val isCurrent = sim.hudActiveDamageType == element
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = if (isCurrent) element.color.copy(alpha = 0.25f) else Color(0xFF10192C),
                      border = BorderStroke(1.dp, if (isCurrent) element.color else Color(0xFF334155)),
                      onClick = { sim.changeDamageTypeInGame(element) },
                      modifier = Modifier.heightIn(min = 48.dp).testTag("comp_prism_${element.id}"),
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        ElementalPrismGlyphIcon(accentColor = element.color, modifier = Modifier.size(20.dp))
                        Text(element.shortTag, fontWeight = FontWeight.Bold, color = element.color)
                        Text(element.label, style = MaterialTheme.typography.labelSmall, color = Color.White)
                      }
                    }
                  }
                }
              }

              item {
                Text(
                  "DEPLOYED VEHICLE & RAPID CALL",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF38BDF8),
                )
              }
              item {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = Color(0xFF10192C),
                  border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(
                      AppIcons.VehicleFleet,
                      contentDescription = "Vehicle",
                      tint = Color(sim.activeVehicleSpec?.accentHex ?: 0xFF38BDF8),
                      modifier = Modifier.size(28.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                      val vName = sim.activeVehicleSpec?.name ?: "No Vehicle Active"
                      Text(vName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                      Text(if (sim.hudInVehicle) "Currently Driving" else "Parked at World Coordinates", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                    }
                    Button(
                      onClick = {
                        sim.toggleOrCallVehicle()
                        onDismiss()
                      },
                      modifier = Modifier.heightIn(min = 48.dp).testTag("comp_call_veh_btn"),
                    ) {
                      Text(if (sim.hudInVehicle) "Exit Vehicle" else "Call to Terminal", style = MaterialTheme.typography.labelSmall)
                    }
                  }
                }
              }
            }
          }

          // Tab 2: Companions (Cats & Dogs)
          2 -> {
            MenuLazyColumn(
              modifier = Modifier.weight(1f).fillMaxWidth(),
              contentPadding = PaddingValues(bottom = 24.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              item {
                Text(
                  "ACTIVE HEALING CATS (TOM, FELIX, JEFFERY)",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF00E676),
                )
              }
              items(HealingCatCatalog.cats, key = { "comp_cat_${it.id}" }) { cat ->
                val isActive = progression.activeHealingCatIds.contains(cat.id)
                val catLv = progression.catCompanionLevel(cat.id)
                val accent = Color(cat.accentHex)
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (isActive) accent.copy(alpha = 0.18f) else Color(0xFF10192C),
                  border = BorderStroke(1.dp, if (isActive) accent else Color(0xFF334155)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    HealingCatVectorPortrait(spec = cat, modifier = Modifier.size(46.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text("${cat.name} (Lv.$catLv)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                      Text(cat.title, style = MaterialTheme.typography.labelSmall, color = accent)
                      Text(cat.healingSpecialty, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                      onClick = { onToggleHealingCat(cat.id) },
                      colors = ButtonDefaults.outlinedButtonColors(contentColor = if (isActive) accent else Color.White),
                      modifier = Modifier.heightIn(min = 48.dp).testTag("comp_toggle_cat_${cat.id}"),
                    ) {
                      Text(if (isActive) "Active" else "Deploy")
                    }
                  }
                }
              }

              item {
                Text(
                  "ACTIVE GUARDIAN DOGS (ROCXIE & TRIXIE)",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF00E5FF),
                )
              }
              items(DogCompanionCatalog.dogs, key = { "comp_dog_${it.id}" }) { dog ->
                val isActive = progression.activeDogCompanionIds.contains(dog.id)
                val dogLv = progression.dogCompanionLevel(dog.id)
                val accent = Color(dog.accentHex)
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (isActive) accent.copy(alpha = 0.18f) else Color(0xFF10192C),
                  border = BorderStroke(1.dp, if (isActive) accent else Color(0xFF334155)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    DogCompanionVectorPortrait(spec = dog, modifier = Modifier.size(46.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text("${dog.name} (Lv.$dogLv)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                      Text(dog.title, style = MaterialTheme.typography.labelSmall, color = accent)
                      Text(dog.combatSpecialty, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                      onClick = { onToggleDogCompanion(dog.id) },
                      colors = ButtonDefaults.outlinedButtonColors(contentColor = if (isActive) accent else Color.White),
                      modifier = Modifier.heightIn(min = 48.dp).testTag("comp_toggle_dog_${dog.id}"),
                    ) {
                      Text(if (isActive) "Active" else "Deploy")
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
    }
  }
}
