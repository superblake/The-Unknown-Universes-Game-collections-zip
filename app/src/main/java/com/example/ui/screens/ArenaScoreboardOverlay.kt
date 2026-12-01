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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.example.data.model.DogCompanionCatalog
import com.example.data.model.EquipmentSlotType
import com.example.data.model.GameModeSpec
import com.example.data.model.HealingCatCatalog
import com.example.data.model.HeroOutfitSpec
import com.example.data.model.OperatorProgressionState
import com.example.data.model.PowerTier
import com.example.data.model.UniverseWorld
import com.example.ui.components.AbilityGlyphIcon
import com.example.ui.components.DogCompanionVectorPortrait
import com.example.ui.components.ElementalPrismGlyphIcon
import com.example.ui.components.EquipmentGlyphIcon
import com.example.ui.components.HealingCatVectorPortrait
import com.example.ui.components.PackAPunchGlyphIcon
import com.example.ui.components.PerkGlyphIcon
import com.example.ui.components.WeaponGlyphIcon
import com.example.ui.theme.AppIcons

@Composable
fun ArenaScoreboardDialog(
  sim: ArenaSimState,
  progression: OperatorProgressionState,
  mode: GameModeSpec,
  world: UniverseWorld,
  activeOutfit: HeroOutfitSpec,
  callsign: String,
  onDismiss: () -> Unit,
) {
  val accent = Color(world.accentHex)
  val totalSec = (sim.elapsedTicks / 60L).toInt()
  val mm = totalSec / 60
  val ss = totalSec % 60
  val timeFormatted = String.format("%02d:%02d", mm, ss)
  val alliedBots = sim.arenaBots.filter { it.isAllied }
  val enemyBots = sim.arenaBots.filter { !it.isAllied }
  val activeCats = HealingCatCatalog.cats.filter { progression.activeHealingCatIds.contains(it.id) }
  val activeDogs = DogCompanionCatalog.dogs.filter { progression.activeDogCompanionIds.contains(it.id) }
  val spellColor = Color(com.example.data.model.MultiverseSystemsCatalog.spellById(sim.hudActiveSpellId).colorHex)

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
      val dialogMaxH = if (maxHeight.value.isFinite()) (maxHeight * 0.94f).coerceAtLeast(240.dp).coerceAtMost(700.dp) else 670.dp
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 780.dp)
          .heightIn(max = dialogMaxH),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF070D1A).copy(alpha = 0.97f),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.65f)),
      ) {
      Column(modifier = Modifier.padding(14.dp)) {
        // Multi-game tactical scoreboard header (CoD / Destiny 2 / Halo / Zombies / Overwatch style)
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
            Icon(AppIcons.TrophyCup, contentDescription = "Match Scoreboard", tint = accent)
            Column {
              Text(
                "${world.title.uppercase()} • ${mode.label.uppercase()}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                "ROUND ${formatRoundRoman(sim.hudWave)} (${sim.hudWave}) • TIME $timeFormatted • ${sim.hudCurrentSectionName.uppercase()} • 18ms PING",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_arena_scoreboard"),
          ) {
            Icon(Icons.Filled.Close, contentDescription = "Close Scoreboard", tint = Color.White)
          }
        }

        Spacer(Modifier.height(8.dp))

        // Match Team Score Banner + Telemetry Row
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF0F1A30),
          border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f)),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            ScoreboardStatChip("SCORE", "${sim.hudScore}", Color(0xFFFFD54F))
            ScoreboardStatChip("ELIMS", "${sim.hudElims}", Color(0xFF00E676))
            ScoreboardStatChip("BOSSES", "${sim.hudBossElims}", Color(0xFFFF3D71))
            ScoreboardStatChip("SLIDE KILLS", "${sim.hudSlideKills}", Color(0xFF00E5FF))
            ScoreboardStatChip("HEALED", "${sim.hudHealingDone}", Color(0xFF69F0AE))
            ScoreboardStatChip("DOA x", "${String.format("%.1f", sim.hudDoaMultiplier)}x", Color(0xFFFFAB40))
          }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          contentPadding = PaddingValues(bottom = 24.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          // Table Column Headers
          item {
            Text(
              "ALLIED SQUADRON & HEALING COMPANIONS",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF38BDF8),
            )
          }

          // Primary Player Row (Destinys Light + CoD Score + Overwatch Stats + Icons)
          item {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFF10243E),
              border = BorderStroke(1.2.dp, accent),
            ) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  WeaponGlyphIcon(
                    weaponId = sim.loadout.weaponSpec.id,
                    accentColor = sim.loadout.tracerColor,
                    modifier = Modifier.size(30.dp),
                    isWonder = sim.hudActiveWonder != null,
                  )
                  AbilityGlyphIcon(
                    abilityId = sim.hudActiveSpellId,
                    accentColor = spellColor,
                    modifier = Modifier.size(26.dp),
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      "$callsign (YOU) • ${activeOutfit.nameWithVersion}",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = Color.White,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      "Lv.${progression.playerLevel} • Light ${sim.loadout.lightLevel} • ${sim.hudActiveWeaponName} • PaP T${sim.hudPackTier}",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFFCBD5E1),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Column(horizontalAlignment = Alignment.End) {
                    Text("${sim.hudScore} PTS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFFD54F))
                    Text(
                      "${sim.hudElims}K / ${sim.hudAssists}A / ${sim.hudDamageDealt} DMG",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF93C5FD),
                    )
                  }
                }
                Row(
                  modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  PackAPunchGlyphIcon(
                    accentColor = if (sim.hudPackTier >= PowerTier.MAX_TIER) Color(0xFF00E5FF) else Color(0xFFE040FB),
                    modifier = Modifier.size(20.dp),
                  )
                  ElementalPrismGlyphIcon(
                    accentColor = sim.hudActiveDamageType.color,
                    modifier = Modifier.size(20.dp),
                  )
                  val sbLethal = sim.equippedLethalItem
                  EquipmentGlyphIcon(
                    equipmentId = sbLethal.id,
                    slotType = EquipmentSlotType.LETHAL,
                    accentColor = Color(sbLethal.defaultColorHex),
                    modifier = Modifier.size(22.dp),
                  )
                  val sbTactical = sim.equippedTacticalItem
                  EquipmentGlyphIcon(
                    equipmentId = sbTactical.id,
                    slotType = EquipmentSlotType.TACTICAL,
                    accentColor = Color(sbTactical.defaultColorHex),
                    modifier = Modifier.size(22.dp),
                  )
                  sim.activeHudPerks().forEach { perk ->
                    PerkGlyphIcon(
                      perkId = perk.id,
                      isBottle = perk.isBottle,
                      accentColor = perk.color,
                      modifier = Modifier.size(22.dp),
                    )
                  }
                }
              }
            }
          }

          // Active Healing Cats Roster (Tom, Felix, Jeffery)
          items(activeCats, key = { "sb_${it.id}" }) { cat ->
            val catLv = progression.catCompanionLevel(cat.id)
            val catHealDone = sim.catHealingDoneMap[cat.id] ?: 0
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFF0D2124),
              border = BorderStroke(1.dp, Color(cat.accentHex).copy(alpha = 0.55f)),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                HealingCatVectorPortrait(spec = cat, modifier = Modifier.size(28.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    "${cat.name} (Companion Healer Lv.$catLv)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                  )
                  Text(cat.title, style = MaterialTheme.typography.labelSmall, color = Color(cat.accentHex))
                }
                Text(
                  "+$catHealDone HP Healed",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF00E676),
                )
              }
            }
          }

          // Active Guardian Dogs Roster (Rocxie & Trixie)
          items(activeDogs, key = { "sb_dog_${it.id}" }) { dog ->
            val dogLv = progression.dogCompanionLevel(dog.id)
            val dogDmgDone = sim.dogDamageDoneMap[dog.id] ?: 0
            val dogShieldDone = sim.dogShieldDoneMap[dog.id] ?: 0
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFF141A29),
              border = BorderStroke(1.dp, Color(dog.accentHex).copy(alpha = 0.55f)),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                DogCompanionVectorPortrait(spec = dog, modifier = Modifier.size(28.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    "${dog.name} (Guardian Dog Lv.$dogLv)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                  )
                  Text(dog.title, style = MaterialTheme.typography.labelSmall, color = Color(dog.accentHex))
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    "+$dogDmgDone DMG",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF80AB),
                  )
                  Text(
                    "+$dogShieldDone Shield",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF00E5FF),
                  )
                }
              }
            }
          }

          // Allied Bots
          items(alliedBots, key = { "sb_bot_${it.id}" }) { bot ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFF0E182B),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(bot.color))
                  Text("${bot.callsign} (Ally)", style = MaterialTheme.typography.labelMedium, color = Color(0xFFE2E8F0))
                }
                Text(
                  "HP ${bot.hp}/${bot.maxHp}",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFF38BDF8),
                )
              }
            }
          }

          // Hostile Threats / Rivals Section
          item {
            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = Color(0xFF1E293B))
            Spacer(Modifier.height(4.dp))
            Text(
              "HOSTILE THREATS & RIVAL BOTS (${sim.hostiles.size + enemyBots.size} ACTIVE)",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFFF5252),
            )
          }

          if (sim.hudBossName != null) {
            item {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF2B101B),
                border = BorderStroke(1.dp, Color(0xFFFF3D71)),
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    "BOSS: ${sim.hudBossName}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFF80AB),
                  )
                  Text(
                    "${(sim.hudBossHpRatio * 100).toInt()}% HP",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                  )
                }
              }
            }
          }

          items(enemyBots, key = { "sb_ebot_${it.id}" }) { ebot ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFF1E111B),
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFFF5252)))
                  Text("${ebot.callsign} (Rival)", style = MaterialTheme.typography.labelMedium, color = Color(0xFFFCA5A5))
                }
                Text("HP ${ebot.hp}/${ebot.maxHp}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFDA4AF))
              }
            }
          }

          // Detailed Progression & Loot Telemetry Grid
          item {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFF0E1729),
              border = BorderStroke(1.dp, Color(0xFF334155)),
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("MATCH ECONOMY & WORLD TELEMETRY", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F))
                Text(
                  "Gold +${sim.goldEarned} • Diamonds +${sim.diamondsEarned} • TUUCash +${sim.tuuCashEarned} • Shards +${sim.blastShardsEarned}",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFE2E8F0),
                )
                Text(
                  "Zones Breached: ${sim.buildingsExploredCount} • Crates: ${sim.lootCratesOpenedCount} • Spirit Heals: ${sim.spiritHealsCount} • Plushies Found: ${sim.stuffedAnimalsFoundThisMatch.values.sum()}",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF94A3B8),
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

@Composable
fun PostMatchScoreboardSummaryCard(
  sim: ArenaSimState,
  onOpenFullScoreboard: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = Color(0xFF0D182C),
    border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f)),
    onClick = onOpenFullScoreboard,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("post_match_scoreboard_summary"),
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(AppIcons.TrophyCup, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(16.dp))
          Text("MATCH SCOREBOARD SUMMARY (TAP TO EXPAND)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
        }
        Text("TAP", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        ScoreboardStatChip("SCORE", "${sim.hudScore}", Color(0xFFFFD54F))
        ScoreboardStatChip("KILLS", "${sim.hudElims}", Color(0xFF00E676))
        ScoreboardStatChip("SLIDE K", "${sim.hudSlideKills}", Color(0xFF00E5FF))
        ScoreboardStatChip("HEALED", "${sim.hudHealingDone}", Color(0xFF69F0AE))
        ScoreboardStatChip("DMG", "${sim.hudDamageDealt}", Color(0xFFFF80AB))
      }
    }
  }
}

@Composable
private fun ScoreboardStatChip(
  label: String,
  value: String,
  color: Color,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold, color = color)
    Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF94A3B8))
  }
}
