package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CollectionConsoleProfile
import com.example.data.model.CollectionGameProfile
import com.example.data.model.GameCollectionConsoleCatalog
import com.example.data.model.GameCollectionFileImporter
import com.example.data.model.GameFileSource
import com.example.data.model.ImportedCollectionGameFile
import com.example.data.model.OperatorProgressionState
import com.example.util.rememberSafeCreateDocumentLauncher
import com.example.util.rememberSafeOpenDocumentLauncher
import com.example.ui.theme.AppIcons
import java.io.ByteArrayOutputStream

private const val MAX_HEADER_READ_BYTES = 262_144

private data class SafHeaderSample(
  val fileName: String,
  val headerBytes: ByteArray,
  val totalSizeBytes: Long,
)

private fun readSafHeaderSample(
  context: Context,
  uri: Uri,
): SafHeaderSample {
  var displayName = uri.lastPathSegment?.substringAfterLast('/')?.trim().orEmpty()
  var declaredSize = -1L

  runCatching {
    context.contentResolver.query(
      uri,
      arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
      null,
      null,
      null,
    )?.use { cursor ->
      if (cursor.moveToFirst()) {
        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIdx >= 0) {
          cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
        }
        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
        if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
          declaredSize = cursor.getLong(sizeIdx)
        }
      }
    }
  }

  val out = ByteArrayOutputStream()
  val buf = ByteArray(8192)
  context.contentResolver.openInputStream(uri)?.use { input ->
    var remaining = MAX_HEADER_READ_BYTES
    while (remaining > 0) {
      val toRead = minOf(buf.size, remaining)
      val read = input.read(buf, 0, toRead)
      if (read <= 0) break
      out.write(buf, 0, read)
      remaining -= read
    }
  }
  val bytes = out.toByteArray()
  val effectiveSize = maxOf(declaredSize, bytes.size.toLong()).coerceAtLeast(1L)
  val cleanName = displayName.ifBlank { "collection_game.gcol" }
  return SafHeaderSample(
    fileName = cleanName,
    headerBytes = bytes,
    totalSizeBytes = effectiveSize,
  )
}

@Composable
fun GameCollectionConsoleCard(
  activeUniverseId: String,
  activeConsolePresetId: String,
  progression: OperatorProgressionState,
  onSelectConsolePreset: (String) -> Unit,
  onSelectConsoleForGame: (worldId: String, consoleId: String) -> Unit,
  onImportCollectionGameFile: (ImportedCollectionGameFile) -> Unit,
  onClearImportedGameFile: (worldId: String) -> Unit,
  onLaunchCollectionGame: (worldId: String, consoleId: String?) -> Unit,
  onStatusMessage: (String) -> Unit,
  onClaimGiftCardReward: (rewardId: String, placeId: String, redeemSizeId: String) -> Unit = { _, _, _ -> },
  onLoadGiftCardStockCode: (placeId: String, redeemSizeId: String, rawCode: String) -> Unit = { _, _, _ -> },
  onClearPreviewGiftCardClaim: (rewardId: String) -> Unit = {},
  onRedeemIntellBundle: (intellCost: Long) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val selectedConsole: CollectionConsoleProfile = remember(activeConsolePresetId) {
    GameCollectionConsoleCatalog.consoleById(activeConsolePresetId)
  }
  var filterLinkedOnly by remember { mutableStateOf(false) }
  var showAllGameList by remember { mutableStateOf(false) }
  var focusedGameId by remember(activeUniverseId) { mutableStateOf(GameCollectionConsoleCatalog.forWorld(activeUniverseId).gameId) }
  var pendingImportTargetGameId by remember { mutableStateOf<String?>(null) }
  var pendingGcolExportPayload by remember { mutableStateOf("") }

  val visibleGames = remember(filterLinkedOnly, selectedConsole.id) {
    val all = GameCollectionConsoleCatalog.collectionGames
    if (!filterLinkedOnly || selectedConsole.linkedCollectionWorldIds.isEmpty()) {
      all
    } else {
      all.filter { selectedConsole.supportsWorld(it.gameId) }.ifEmpty { all }
    }
  }

  val focusedGame = remember(focusedGameId, visibleGames) {
    visibleGames.firstOrNull { it.gameId == focusedGameId }
      ?: GameCollectionConsoleCatalog.forWorld(focusedGameId)
  }

  val openGameDocLauncher = rememberSafeOpenDocumentLauncher(
    onUnavailable = {
      pendingImportTargetGameId = null
      onStatusMessage("Document picker unavailable on this device.")
    },
  ) { uri ->
    val targetGameId = pendingImportTargetGameId
    pendingImportTargetGameId = null
    if (uri != null) {
      runCatching {
        val sample = readSafHeaderSample(context, uri)
        GameCollectionFileImporter.inspectAndImport(
          fileName = sample.fileName,
          headerBytes = sample.headerBytes,
          totalSizeBytes = sample.totalSizeBytes,
          targetGameId = targetGameId,
          preferredConsoleId = selectedConsole.id,
          uriString = uri.toString(),
        ).getOrThrow()
      }.onSuccess { imported ->
        focusedGameId = imported.gameId
        onImportCollectionGameFile(imported)
      }.onFailure { err ->
        onStatusMessage("Could not inspect game file: ${err.localizedMessage ?: "Read error"}")
      }
    }
  }

  val exportGcolLauncher = rememberSafeCreateDocumentLauncher(
    mimeType = "*/*",
    onUnavailable = {
      onStatusMessage("File saver unavailable on this device.")
    },
  ) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          out.write(pendingGcolExportPayload.toByteArray(Charsets.UTF_8))
        }
      }.onSuccess {
        onStatusMessage("Exported .GCOL Game Collection specification file!")
      }.onFailure { err ->
        onStatusMessage("Failed saving .GCOL file: ${err.localizedMessage ?: "Write error"}")
      }
    }
  }

  val mountedCount = progression.importedGameFiles.size
  val cardAccent = Color(selectedConsole.accentHex)

  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    modifier = modifier
      .fillMaxWidth()
      .border(1.5.dp, cardAccent.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
      .testTag("game_collections_console_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Header + File Status Counter
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = stringResource(R.string.collections_deck_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = cardAccent,
          )
          Text(
            text = stringResource(R.string.collections_deck_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(Modifier.width(8.dp))
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = cardAccent.copy(alpha = 0.16f),
          modifier = Modifier.border(1.dp, cardAccent.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
        ) {
          Text(
            text = "$mountedCount USER / ${GameCollectionConsoleCatalog.collectionGames.size} GCOL",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = cardAccent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      var showRewardsTab by remember { mutableStateOf(false) }
      val availableRewardCount = remember(
        progression.totalElimsLifetime,
        progression.totalBossesLifetime,
        progression.totalMatchesPlayed,
        progression.collectionWavesClearedTotal,
        progression.ngPlusCompletions,
        progression.lootCratesOpenedTotal,
        progression.wonderWeaponsPickedTotal,
        progression.catCompanionLevels,
        progression.dogCompanionLevels,
        progression.importedGameFiles,
        progression.collectionMasteryLevels,
        progression.claimedGiftCardRewards,
      ) {
        com.example.data.model.GameCollectionRewardsCatalog.evaluateAll(progression)
          .count { it.status == com.example.data.model.GiftCardAvailabilityStatus.AVAILABLE }
      }

      // Deck Mode Switcher: Consoles & Game Files | Gift Card Rewards ($300+)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        FilterChip(
          selected = !showRewardsTab,
          onClick = { showRewardsTab = false },
          label = { Text("Consoles & Files", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) },
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("collection_tab_consoles_files"),
        )
        FilterChip(
          selected = showRewardsTab,
          onClick = { showRewardsTab = true },
          label = {
            Text(
              text = if (availableRewardCount > 0) {
                "Intell Coupons ($availableRewardCount Ready)"
              } else {
                "Intell Coupons (${progression.intellPoints} Intell)"
              },
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          modifier = Modifier
            .weight(1f.let { 1.15f })
            .heightIn(min = 48.dp)
            .testTag("collection_tab_gift_card_rewards"),
        )
      }

      if (showRewardsTab) {
        GameCollectionRewardsSection(
          progression = progression,
          onClaimGiftCardReward = onClaimGiftCardReward,
          onLoadGiftCardStockCode = onLoadGiftCardStockCode,
          onClearPreviewGiftCardClaim = onClearPreviewGiftCardClaim,
          onRedeemIntellBundle = onRedeemIntellBundle,
          onStatusMessage = onStatusMessage,
        )
      } else {
        // 1. Rebuilt Consoles & Console Environments Strip
      Text(
        text = "REBUILT CONSOLES & CONSOLE ENVIRONMENTS (${GameCollectionConsoleCatalog.collectionConsoles.size})",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("collection_consoles_row"),
      ) {
        items(GameCollectionConsoleCatalog.collectionConsoles, key = { it.id }) { console ->
          val isSelected = console.id == selectedConsole.id
          val cAccent = Color(console.accentHex)
          val env = console.environment
          val cdText = "${stringResource(R.string.cd_collections_console_card)}: ${console.name}"
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isSelected) cAccent.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier
              .width(232.dp)
              .heightIn(min = 104.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable {
                onSelectConsolePreset(console.id)
                onSelectConsoleForGame(focusedGame.gameId, console.id)
              }
              .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) cAccent else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(14.dp),
              )
              .semantics { contentDescription = cdText }
              .testTag("collection_console_card_${console.id}"),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = console.shortTag,
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = cAccent,
                )
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = Color(env.skyTintHex),
                  modifier = Modifier.border(1.dp, cAccent.copy(alpha = 0.6f), RoundedCornerShape(6.dp)),
                ) {
                  Text(
                    text = "${env.overlayStyleTag} • ${console.frameRateTarget}FPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(env.horizonGlowHex),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  )
                }
              }
              Text(
                text = console.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = env.environmentTitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "${console.biosFirmwareId} • ${if (console.linkedCollectionWorldIds.isEmpty()) "All Collections" else "${console.linkedCollectionWorldIds.size} Linked"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // Selected Console Environment Visual Preview Strip
      val env = selectedConsole.environment
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(
            Brush.horizontalGradient(
              colors = listOf(Color(env.skyTintHex), Color(env.floorTintHex)),
            )
          )
          .border(1.dp, Color(env.horizonGlowHex).copy(alpha = 0.65f), RoundedCornerShape(12.dp))
          .padding(10.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = "ACTIVE CONSOLE ENVIRONMENT: ${env.environmentTitle} (${selectedConsole.shaderProfile})",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color(env.horizonGlowHex),
          )
          Text(
            text = env.visualThemeSummary,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFE2E8F0),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "Layout: ${selectedConsole.controllerLayout.take(4).joinToString(" • ")} | Files: ${selectedConsole.supportedExtensions.take(6).joinToString { ".${it}" }}",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF94A3B8),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // 2. Auto-Detect Any File Import + Filter Controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Button(
          onClick = {
            pendingImportTargetGameId = null
            openGameDocLauncher(arrayOf("*/*"))
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = cardAccent,
            contentColor = Color(0xFF041016),
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("collection_import_any_file_btn"),
        ) {
          Icon(
            imageVector = AppIcons.UploadFile,
            contentDescription = stringResource(R.string.collections_import_any_btn),
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = stringResource(R.string.collections_import_any_btn),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        FilterChip(
          selected = filterLinkedOnly,
          onClick = { filterLinkedOnly = !filterLinkedOnly },
          label = {
            Text(
              text = if (filterLinkedOnly) "${selectedConsole.shortTag} Linked (${visibleGames.size})" else "All ${GameCollectionConsoleCatalog.collectionGames.size} Games",
              style = MaterialTheme.typography.labelSmall,
            )
          },
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("collection_filter_toggle_chip"),
        )
      }

      // 3. Game Collections Quick Selector Strip
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.testTag("collection_games_strip"),
      ) {
        items(visibleGames, key = { it.gameId }) { game ->
          val isFocused = game.gameId == focusedGame.gameId
          val gAccent = Color(game.accentHex)
          val hasUserFile = progression.importedGameFile(game.gameId) != null
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isFocused) gAccent.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier
              .width(194.dp)
              .heightIn(min = 72.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable { focusedGameId = game.gameId }
              .border(
                width = if (isFocused) 1.8.dp else 1.dp,
                color = if (isFocused) gAccent else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(12.dp),
              )
              .testTag("collection_game_pill_${game.gameId}"),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = if (hasUserFile) "USER FILE" else "COLLECTION FILE",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (hasUserFile) Color(0xFF00E676) else gAccent,
                )
                Text(
                  text = GameCollectionConsoleCatalog.consoleById(
                    progression.collectionConsoleMap[game.gameId] ?: game.defaultConsoleId
                  ).shortTag,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = game.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = game.mechanicKind.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      // 4. Focused Collection Game Card (Coding + Console + User File or Fallback + Actions)
      CollectionGameLaunchCard(
        game = focusedGame,
        progression = progression,
        selectedConsoleId = progression.preferredConsoleForWorld(focusedGame.gameId, selectedConsole.id),
        onSelectConsoleForGame = { consoleId ->
          onSelectConsoleForGame(focusedGame.gameId, consoleId)
        },
        onImportFile = {
          pendingImportTargetGameId = focusedGame.gameId
          openGameDocLauncher(arrayOf("*/*"))
        },
        onClearFile = {
          onClearImportedGameFile(focusedGame.gameId)
        },
        onExportGcol = {
          val consoleForExport = progression.preferredConsoleForWorld(focusedGame.gameId, selectedConsole.id)
          pendingGcolExportPayload = GameCollectionConsoleCatalog.generateCollectionGameFilePayload(
            worldId = focusedGame.gameId,
            consoleId = consoleForExport,
          )
          exportGcolLauncher(focusedGame.defaultFileName)
        },
        onPlay = { consoleId ->
          onLaunchCollectionGame(focusedGame.gameId, consoleId)
        },
      )

      // Expandable full catalog view so users can browse/manage every game row directly
      OutlinedButton(
        onClick = { showAllGameList = !showAllGameList },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .testTag("collection_expand_all_games_btn"),
      ) {
        Text(
          text = if (showAllGameList) "Hide Full Collection List" else "Browse All ${visibleGames.size} Game Collection Files & Consoles",
          style = MaterialTheme.typography.labelLarge,
        )
      }

      if (showAllGameList) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          visibleGames.forEach { game ->
            if (game.gameId != focusedGame.gameId) {
              CollectionGameLaunchCard(
                game = game,
                progression = progression,
                selectedConsoleId = progression.preferredConsoleForWorld(game.gameId, selectedConsole.id),
                onSelectConsoleForGame = { cid -> onSelectConsoleForGame(game.gameId, cid) },
                onImportFile = {
                  pendingImportTargetGameId = game.gameId
                  openGameDocLauncher(arrayOf("*/*"))
                },
                onClearFile = { onClearImportedGameFile(game.gameId) },
                onExportGcol = {
                  val cid = progression.preferredConsoleForWorld(game.gameId, selectedConsole.id)
                  pendingGcolExportPayload = GameCollectionConsoleCatalog.generateCollectionGameFilePayload(game.gameId, cid)
                  exportGcolLauncher(game.defaultFileName)
                },
                onPlay = { cid -> onLaunchCollectionGame(game.gameId, cid) },
              )
            }
          }
        }
      }
      }
    }
  }
}

@Composable
private fun CollectionGameLaunchCard(
  game: CollectionGameProfile,
  progression: OperatorProgressionState,
  selectedConsoleId: String,
  onSelectConsoleForGame: (String) -> Unit,
  onImportFile: () -> Unit,
  onClearFile: () -> Unit,
  onExportGcol: () -> Unit,
  onPlay: (String) -> Unit,
) {
  val launch = remember(game.gameId, selectedConsoleId, progression.importedGameFiles[game.gameId], progression.collectionConsoleMap[game.gameId]) {
    GameCollectionConsoleCatalog.resolveLaunchConfig(
      worldId = game.gameId,
      requestedConsoleId = selectedConsoleId,
      progression = progression,
    )
  }
  val accent = Color(game.accentHex)
  val isUserFile = launch.fileSource == GameFileSource.USER_IMPORTED_FILE
  val consoleChoices = remember(game.gameId) { GameCollectionConsoleCatalog.consolesForWorld(game.gameId) }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
      .testTag("collection_launch_card_${game.gameId}"),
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
            text = game.collectionGroup.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = accent,
          )
          Text(
            text = game.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
        }
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = if (isUserFile) Color(0xFF00E676).copy(alpha = 0.18f) else accent.copy(alpha = 0.16f),
          modifier = Modifier.border(
            1.dp,
            if (isUserFile) Color(0xFF00E676) else accent,
            RoundedCornerShape(6.dp),
          ),
        ) {
          Text(
            text = launch.fileSource.badgeLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (isUserFile) Color(0xFF00E676) else accent,
            modifier = Modifier
              .padding(horizontal = 8.dp, vertical = 3.dp)
              .testTag("collection_source_badge_${game.gameId}"),
          )
        }
      }

      Text(
        text = "Mechanic (${game.signatureAbilityName}): ${game.signatureCodeSummary}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      // Mounted User File or Automatic Collection Fallback Details
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = if (isUserFile) {
              "User File: ${launch.activeFileName} (${launch.activeFileFormat} • ${launch.activeFileSizeLabel})"
            } else {
              "Collection File Fallback: ${launch.activeFileName} (${launch.activeFileSizeLabel})"
            },
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (isUserFile) Color(0xFF00E676) else MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Console: ${launch.consoleProfile.name} | Env: ${launch.consoleProfile.environment.environmentTitle} | Sig: ${launch.detectedSignature} [${launch.activeChecksumHex}]",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      // Per-Game Rebuilt Console Selector Chips
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(consoleChoices, key = { "${game.gameId}_${it.id}" }) { console ->
          val active = console.id == launch.consoleProfile.id
          FilterChip(
            selected = active,
            onClick = { onSelectConsoleForGame(console.id) },
            label = { Text(console.shortTag, style = MaterialTheme.typography.labelSmall) },
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("game_${game.gameId}_console_${console.id}"),
          )
        }
      }

      // Actions: Import File, Clear / Fallback to Collection File, Export .GCOL, Play
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          onClick = onImportFile,
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("collection_import_btn_${game.gameId}"),
        ) {
          Icon(
            imageVector = AppIcons.UploadFile,
            contentDescription = stringResource(R.string.collections_import_file_btn),
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.collections_import_file_btn),
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        if (isUserFile) {
          OutlinedButton(
            onClick = onClearFile,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("collection_fallback_btn_${game.gameId}"),
          ) {
            Text(
              text = stringResource(R.string.collections_use_builtin_btn),
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        } else {
          OutlinedButton(
            onClick = onExportGcol,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("collection_export_gcol_btn_${game.gameId}"),
          ) {
            Icon(
              imageVector = AppIcons.Download,
              contentDescription = stringResource(R.string.collections_export_gcol_btn),
              modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
              text = stringResource(R.string.collections_export_gcol_btn),
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Button(
          onClick = { onPlay(launch.consoleProfile.id) },
          colors = ButtonDefaults.buttonColors(
            containerColor = accent,
            contentColor = Color(0xFF041016),
          ),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier
            .weight(0.9f)
            .heightIn(min = 48.dp)
            .testTag("collection_play_btn_${game.gameId}"),
        ) {
          Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = stringResource(R.string.collections_play_btn),
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.collections_play_btn),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
