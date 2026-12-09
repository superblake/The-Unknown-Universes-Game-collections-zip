package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import com.example.ui.theme.AppIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.DogCompanionCatalog
import com.example.data.model.DogCompanionSpec
import com.example.data.model.HealingCatCatalog
import com.example.data.model.MultiverseArsenalCatalog
import com.example.data.model.OperatorProgressionState
import com.example.data.model.StuffedAnimalCatalog
import com.example.data.model.VoiceActingCatalog
import com.example.data.model.VoiceBindingSpec
import com.example.data.model.VoiceCueSlotSpec
import com.example.data.model.VoiceTargetGroup
import com.example.ui.components.DogCompanionVectorPortrait
import com.example.ui.components.HealingCatVectorPortrait
import com.example.ui.components.StuffedAnimalVectorIcon
import com.example.util.VoiceActingAudioManager
import java.util.Locale

@Composable
fun CatsPlushiesAndVoiceDialog(
  progression: OperatorProgressionState,
  initialTabIndex: Int = 0,
  onToggleHealingCat: (String) -> Unit,
  onUpgradeHealingCat: (String, String) -> Unit,
  onToggleDogCompanion: (String) -> Unit,
  onUpgradeDogCompanion: (String, String) -> Unit,
  onUpgradeStuffedAnimal: (String, String) -> Unit,
  onSetVoiceBinding: (VoiceBindingSpec) -> Unit,
  onUpdateVoiceBinding: (String, Float, Float, Boolean) -> Unit,
  onClearVoiceBinding: (String) -> Unit,
  onStatusMessage: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var selectedTab by remember(initialTabIndex) { mutableIntStateOf(initialTabIndex.coerceIn(0, 3)) }
  var pendingUploadSlotId by remember { mutableStateOf<String?>(null) }
  var voiceFilter by remember { mutableStateOf<VoiceTargetGroup?>(null) }

  val activeOutfit = remember(progression.equippedOutfitId) {
    MultiverseArsenalCatalog.outfitById(progression.equippedOutfitId)
  }

  val audioPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri: Uri? ->
    val targetSlot = pendingUploadSlotId
    pendingUploadSlotId = null
    if (uri != null && targetSlot != null) {
      val imported = VoiceActingAudioManager.importAudioFromUri(context, uri, targetSlot)
      imported.fold(
        onSuccess = { binding ->
          onSetVoiceBinding(binding)
          VoiceActingAudioManager.playVoiceCue(
            context = context,
            bindings = mapOf(binding.slotId to binding),
            primarySlotId = binding.slotId,
            forceImmediate = true,
          )
        },
        onFailure = { err ->
          onStatusMessage("Voice upload failed: ${err.localizedMessage ?: "Unsupported audio"}")
        },
      )
    }
  }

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
        color = Color(0xFF0A1220),
        border = BorderStroke(1.5.dp, Color(0xFF00E5FF).copy(alpha = 0.55f)),
      ) {
      Column(modifier = Modifier.padding(14.dp)) {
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
            Icon(AppIcons.AutoAwesome, contentDescription = "Cats, Plushies & Voice", tint = Color(0xFF00E676))
            Column {
              Text(
                "Cats, Dogs, Plushies & Voice Studio",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFF8FAFC),
              )
              Text(
                "Healing Cats • Rocxie & Trixie Dogs • Plushie Bonuses • Custom Voice Acting",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8),
              )
            }
          }
          IconButton(
            onClick = {
              VoiceActingAudioManager.stopCurrent()
              onDismiss()
            },
            modifier = Modifier.testTag("close_cats_plushies_voice_dialog"),
          ) {
            Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
          }
        }

        Spacer(Modifier.height(8.dp))

        TabRow(
          selectedTabIndex = selectedTab,
          containerColor = Color(0xFF111C30),
          contentColor = Color(0xFF00E5FF),
          modifier = Modifier.clip(RoundedCornerShape(12.dp)),
        ) {
          Tab(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            text = { Text("Cats (${progression.activeHealingCatIds.size}/${HealingCatCatalog.cats.size})", maxLines = 1) },
            modifier = Modifier.testTag("tab_healing_cats"),
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = { Text("Dogs (${progression.activeDogCompanionIds.size}/2)", maxLines = 1) },
            modifier = Modifier.testTag("tab_guardian_dogs"),
          )
          Tab(
            selected = selectedTab == 2,
            onClick = { selectedTab = 2 },
            text = { Text("Plushies", maxLines = 1) },
            modifier = Modifier.testTag("tab_stuffed_animals"),
          )
          Tab(
            selected = selectedTab == 3,
            onClick = { selectedTab = 3 },
            text = { Text("Voice (${progression.voiceActingBindings.size})", maxLines = 1) },
            modifier = Modifier.testTag("tab_voice_studio"),
          )
        }

        Spacer(Modifier.height(10.dp))

        when (selectedTab) {
          0 -> {
            val healMult = progression.healingCompanionPowerMult()
            MenuLazyColumn(
              modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
              contentPadding = PaddingValues(bottom = 24.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              item {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = Color(0xFF0F2924),
                  border = BorderStroke(1.dp, Color(0xFF00E676).copy(alpha = 0.45f)),
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color(0xFF00E676))
                    Text(
                      "Tom, Tom's Twin Friend (identical twin), Zeena (Orange Tabby), Felix & Jeffery patrol beside you in the Arena and heal Shields, Armor Plates, Allied Bots & Citadel Base HP every few seconds (x${String.format(Locale.US, "%.2f", healMult)} with plushies). Tap any cat in-game to pet them for an instant Super Heal!",
                      style = MaterialTheme.typography.bodySmall,
                      color = Color(0xFFD1FAE5),
                    )
                  }
                }
              }

              items(HealingCatCatalog.cats, key = { it.id }) { cat ->
                val isActive = progression.activeHealingCatIds.contains(cat.id)
                val level = progression.catCompanionLevel(cat.id)
                val effectiveHeal = ((cat.baseHealPerPulse + level * 5) * healMult).toInt()
                val photoBmp = rememberAssetImageBitmap(cat.photoAssetPath, maxDim = 280)
                val upgradeCost = 220L * level
                val voiceSlot = when (cat.id) {
                  "cat_tom_tabby" -> "comp_tom"
                  "cat_tom_twin" -> "comp_tom_twin"
                  "cat_zeena_orange", "cat_zeena_tabby" -> "comp_zeena"
                  "cat_felix_tuxedo" -> "comp_felix"
                  else -> "comp_jeffery"
                }
                val accent = Color(cat.accentHex)

                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Color(0xFF10192D),
                  border = BorderStroke(1.2.dp, if (isActive) accent else Color(0xFF334155)),
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      if (photoBmp != null) {
                        Image(
                          bitmap = photoBmp,
                          contentDescription = "${cat.name} real photo",
                          contentScale = ContentScale.Crop,
                          modifier = Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0F172A)),
                        )
                      } else {
                        Box(
                          modifier = Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0F172A)),
                          contentAlignment = Alignment.Center,
                        ) {
                          HealingCatVectorPortrait(spec = cat, modifier = Modifier.size(60.dp))
                        }
                      }

                      Column(modifier = Modifier.weight(1f)) {
                        Row(
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                          HealingCatVectorPortrait(spec = cat, modifier = Modifier.size(26.dp))
                          Text(
                            "${cat.name} • Lv.$level/50",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                          )
                        }
                        Text(cat.title, style = MaterialTheme.typography.labelMedium, color = accent)
                        Text(cat.coatDescription, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
                        Text(
                          "Heals +$effectiveHeal HP/Shield every ${cat.pulseIntervalSec}s • ${cat.healingSpecialty}",
                          style = MaterialTheme.typography.labelSmall,
                          color = Color(0xFF6EE7B7),
                        )
                      }

                      Switch(
                        checked = isActive,
                        onCheckedChange = { onToggleHealingCat(cat.id) },
                        modifier = Modifier.testTag("toggle_${cat.id}"),
                      )
                    }

                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Button(
                        onClick = { onUpgradeHealingCat(cat.id, "gold") },
                        enabled = level < 50 && progression.gold >= upgradeCost,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B), contentColor = Color(0xFF0F172A)),
                        modifier = Modifier
                          .weight(1f)
                          .heightIn(min = 48.dp)
                          .testTag("upgrade_cat_gold_${cat.id}"),
                      ) {
                        Text("Upgrade ($upgradeCost Gold)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                      }
                      OutlinedButton(
                        onClick = {
                          pendingUploadSlotId = voiceSlot
                          audioPickerLauncher.launch(arrayOf("audio/*"))
                        },
                        modifier = Modifier
                          .weight(1f)
                          .heightIn(min = 48.dp)
                          .testTag("upload_cat_voice_${cat.id}"),
                      ) {
                        Icon(AppIcons.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (progression.voiceActingBindings.containsKey(voiceSlot)) "Change Voice" else "Add Voice", maxLines = 1)
                      }
                    }
                  }
                }
              }
            }
          }

          1 -> {
            MenuLazyColumn(
              modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
              contentPadding = PaddingValues(bottom = 24.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              item {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = Color(0xFF142038),
                  border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f)),
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    Icon(AppIcons.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8))
                    Text(
                      "Rocxie (White Guardian) grants Aegis Shield surges, taunts threats, and repairs armor plates. Trixie (Black Shadow Hound) sprints ahead, scavenger-vacuums ground loot, and executes shadow bites! Tap them in the arena to pet them.",
                      style = MaterialTheme.typography.bodySmall,
                      color = Color(0xFFE0F2FE),
                    )
                  }
                }
              }

              items(DogCompanionCatalog.dogs, key = { it.id }) { dog ->
                val isActive = progression.activeDogCompanionIds.contains(dog.id)
                val level = progression.dogCompanionLevel(dog.id)
                val effectiveDmg = dog.baseDamagePerAttack + level * 8
                val upgradeCost = 250L * level
                val voiceSlot = when (dog.id) {
                  "dog_rocxie" -> "comp_rocxie"
                  else -> "comp_trixie"
                }
                val accent = Color(dog.accentHex)

                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Color(0xFF10192D),
                  border = BorderStroke(1.2.dp, if (isActive) accent else Color(0xFF334155)),
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      Box(
                        modifier = Modifier
                          .size(66.dp)
                          .clip(RoundedCornerShape(12.dp))
                          .background(Color(0xFF0B1322)),
                        contentAlignment = Alignment.Center,
                      ) {
                        DogCompanionVectorPortrait(spec = dog, modifier = Modifier.size(60.dp))
                      }

                      Column(modifier = Modifier.weight(1f)) {
                        Row(
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                          DogCompanionVectorPortrait(spec = dog, modifier = Modifier.size(24.dp))
                          Text(
                            "${dog.name} • Lv.$level/50",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                          )
                        }
                        Text(dog.title, style = MaterialTheme.typography.labelMedium, color = accent)
                        Text(dog.breedDescription, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
                        Text(
                          "Deals $effectiveDmg Dmg every ${dog.barkIntervalSec}s • ${dog.combatSpecialty}",
                          style = MaterialTheme.typography.labelSmall,
                          color = Color(0xFF7DD3FC),
                        )
                      }

                      Switch(
                        checked = isActive,
                        onCheckedChange = { onToggleDogCompanion(dog.id) },
                        modifier = Modifier.testTag("toggle_${dog.id}"),
                      )
                    }

                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Button(
                        onClick = { onUpgradeDogCompanion(dog.id, "gold") },
                        enabled = level < 50 && progression.gold >= upgradeCost,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B), contentColor = Color(0xFF0F172A)),
                        modifier = Modifier
                          .weight(1f)
                          .heightIn(min = 48.dp)
                          .testTag("upgrade_dog_gold_${dog.id}"),
                      ) {
                        Text("Upgrade ($upgradeCost Gold)", maxLines = 1, overflow = TextOverflow.Ellipsis)
                      }
                      OutlinedButton(
                        onClick = {
                          pendingUploadSlotId = voiceSlot
                          audioPickerLauncher.launch(arrayOf("audio/*"))
                        },
                        modifier = Modifier
                          .weight(1f)
                          .heightIn(min = 48.dp)
                          .testTag("upload_dog_voice_${dog.id}"),
                      ) {
                        Icon(AppIcons.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (progression.voiceActingBindings.containsKey(voiceSlot)) "Change Voice" else "Add Voice", maxLines = 1)
                      }
                    }
                  }
                }
              }
            }
          }

          2 -> {
            val totals = progression.stuffedTotals()
            MenuLazyColumn(
              modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
              contentPadding = PaddingValues(bottom = 24.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              item {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = Color(0xFF1F1633),
                  border = BorderStroke(1.dp, Color(0xFFFF80AB).copy(alpha = 0.55f)),
                ) {
                  Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                      "Collectible Plushie Bonuses (${totals.collectedSpecies}/${StuffedAnimalCatalog.plushies.size} Found • Total Rank ${totals.totalPlushLevels})",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = Color(0xFFFFC1E3),
                    )
                    Text(
                      "+${totals.bonusMaxShield} Max Shield • +${totals.bonusHealPct}% Companion/Perk Healing • +${String.format(Locale.US, "%.1f", totals.bonusRegenPerSec)}/s Regen • +${(totals.bonusDamageMult * 100).toInt()}% DMG • +${(totals.bonusMoveMult * 100).toInt()}% Move • +${totals.bonusLuckPct}% Luck",
                      style = MaterialTheme.typography.bodySmall,
                      color = Color(0xFFF8FAFC),
                    )
                  }
                }
              }

              items(StuffedAnimalCatalog.plushies, key = { it.id }) { plush ->
                val rank = progression.stuffedAnimalsCollected[plush.id] ?: 0
                val upgradeCost = 180L * (rank + 1)
                val photoBmp = rememberAssetImageBitmap(plush.photoAssetPath, maxDim = 280)
                val accent = Color(plush.accentHex)
                Surface(
                  shape = RoundedCornerShape(14.dp),
                  color = Color(0xFF10192D),
                  border = BorderStroke(1.dp, if (rank > 0) accent.copy(alpha = 0.7f) else Color(0xFF334155)),
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    if (photoBmp != null) {
                      Image(
                        bitmap = photoBmp,
                        contentDescription = "${plush.name} photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                          .size(64.dp)
                          .clip(RoundedCornerShape(12.dp))
                          .background(Color(0xFF0F172A)),
                      )
                    } else {
                      Box(
                        modifier = Modifier
                          .size(64.dp)
                          .clip(RoundedCornerShape(12.dp))
                          .background(Color(0xFF0F172A)),
                        contentAlignment = Alignment.Center,
                      ) {
                        StuffedAnimalVectorIcon(spec = plush, modifier = Modifier.size(54.dp))
                      }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        "${plush.name} (Rank $rank/20)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (rank > 0) Color.White else Color(0xFF94A3B8),
                      )
                      Text(plush.subtitle, style = MaterialTheme.typography.labelSmall, color = accent)
                      Text(plush.bonusDescription, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
                    }

                    Button(
                      onClick = { onUpgradeStuffedAnimal(plush.id, "gold") },
                      enabled = rank < 20 && progression.gold >= upgradeCost,
                      colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF0B1120)),
                      modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("upgrade_plush_${plush.id}"),
                    ) {
                      Text(if (rank == 0) "Unlock\n${upgradeCost}G" else "Rank +1\n${upgradeCost}G", style = MaterialTheme.typography.labelSmall)
                    }
                  }
                }
              }
            }
          }

          else -> {
            val entitySlots = remember(activeOutfit.id) {
              listOf(
                VoiceCueSlotSpec(
                  id = VoiceActingCatalog.entityOverrideSlotId(VoiceTargetGroup.CHARACTER, activeOutfit.id),
                  title = "Character Voice: ${activeOutfit.nameWithVersion}",
                  subtitle = "Plays for your currently equipped hero (${activeOutfit.nameWithVersion}).",
                  group = VoiceTargetGroup.CHARACTER,
                  accentHex = activeOutfit.visorHex,
                ),
              )
            }
            val allSlots = remember(entitySlots, voiceFilter) {
              val combined = entitySlots + VoiceActingCatalog.cueSlots
              if (voiceFilter == null) combined else combined.filter { it.group == voiceFilter }
            }

            Column(modifier = Modifier.weight(1f)) {
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                item {
                  FilterChip(
                    selected = voiceFilter == null,
                    onClick = { voiceFilter = null },
                    label = { Text("All (${entitySlots.size + VoiceActingCatalog.cueSlots.size})") },
                  )
                }
                items(VoiceTargetGroup.entries) { group ->
                  FilterChip(
                    selected = voiceFilter == group,
                    onClick = { voiceFilter = if (voiceFilter == group) null else group },
                    label = { Text(group.label) },
                  )
                }
              }

              Spacer(Modifier.height(6.dp))

              MenuLazyColumn(
                modifier = Modifier
                  .weight(1f)
                  .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                item {
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0F2138),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f)),
                  ) {
                    Row(
                      modifier = Modifier.padding(10.dp),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Icon(AppIcons.Chat, contentDescription = null, tint = Color(0xFF38BDF8))
                      Text(
                        "Upload MP3, WAV, OGG, or M4A clips from your device! Bound clips trigger automatically in the Arena when deploying, casting abilities, fighting bosses, or petting your healing cats.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE0F2FE),
                      )
                    }
                  }
                }

                items(allSlots, key = { it.id }) { slot ->
                  val binding = progression.voiceActingBindings[slot.id]
                  val accent = Color(slot.accentHex)
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF10192D),
                    border = BorderStroke(1.dp, if (binding != null) accent.copy(alpha = 0.7f) else Color(0xFF334155)),
                  ) {
                    Column(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                      verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                      ) {
                        Column(modifier = Modifier.weight(1f)) {
                          Text(slot.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                          Text("${slot.group.label} • ${slot.subtitle}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF94A3B8))
                        }
                        Button(
                          onClick = {
                            pendingUploadSlotId = slot.id
                            audioPickerLauncher.launch(arrayOf("audio/*"))
                          },
                          colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF08101E)),
                          modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("upload_voice_${slot.id}"),
                        ) {
                          Icon(AppIcons.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                          Spacer(Modifier.width(4.dp))
                          Text(if (binding == null) "Upload" else "Replace")
                        }
                      }

                      if (binding != null) {
                        HorizontalDivider(color = Color(0xFF1E293B))
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                          Icon(AppIcons.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                          Text(
                            binding.fileName,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE2E8F0),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                          )
                          Switch(
                            checked = binding.enabled,
                            onCheckedChange = { enabled ->
                              onUpdateVoiceBinding(slot.id, binding.volume, binding.pitch, enabled)
                            },
                          )
                          IconButton(
                            onClick = {
                              val played = VoiceActingAudioManager.playVoiceCue(
                                context = context,
                                bindings = progression.voiceActingBindings,
                                primarySlotId = slot.id,
                                forceImmediate = true,
                              )
                              if (!played) onStatusMessage("Could not play '${binding.fileName}'.")
                            },
                            modifier = Modifier.testTag("play_voice_${slot.id}"),
                          ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = "Play voice preview", tint = Color(0xFF00E676))
                          }
                          IconButton(
                            onClick = { onClearVoiceBinding(slot.id) },
                            modifier = Modifier.testTag("clear_voice_${slot.id}"),
                          ) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remove voice clip", tint = Color(0xFFFF5252))
                          }
                        }

                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.spacedBy(12.dp),
                          verticalAlignment = Alignment.CenterVertically,
                        ) {
                          Column(modifier = Modifier.weight(1f)) {
                            Text("Vol ${(binding.volume * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                            Slider(
                              value = binding.volume,
                              onValueChange = { onUpdateVoiceBinding(slot.id, it, binding.pitch, binding.enabled) },
                              valueRange = 0.1f..1.0f,
                            )
                          }
                          Column(modifier = Modifier.weight(1f)) {
                            Text("Pitch ${String.format(Locale.US, "%.2fx", binding.pitch)}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
                            Slider(
                              value = binding.pitch,
                              onValueChange = { onUpdateVoiceBinding(slot.id, binding.volume, it, binding.enabled) },
                              valueRange = 0.65f..1.55f,
                            )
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
    }
  }
}
