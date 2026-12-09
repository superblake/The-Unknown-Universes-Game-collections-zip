package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.EvaluatedGiftCardReward
import com.example.data.model.GameCollectionRewardsCatalog
import com.example.data.model.GiftCardAvailabilityStatus
import com.example.data.model.GiftCardPlace
import com.example.data.model.OperatorProgressionState
import com.example.data.model.RedeemAmountTier
import com.example.ui.theme.AppIcons

private enum class RewardStatusFilter(val id: String, val label: String) {
  ALL("all", "All"),
  AVAILABLE("available", "Available"),
  NOT_AVAILABLE("not_available", "Not Available"),
  CLAIMED("claimed", "Claimed"),
}

@Composable
fun GameCollectionRewardsSection(
  progression: OperatorProgressionState,
  onClaimGiftCardReward: (rewardId: String, placeId: String, redeemSizeId: String) -> Unit,
  onLoadGiftCardStockCode: (placeId: String, redeemSizeId: String, rawCode: String) -> Unit = { _, _, _ -> },
  onStatusMessage: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current

  val evaluatedRewards = remember(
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
    GameCollectionRewardsCatalog.evaluateAll(progression)
  }

  var selectedPlatformFilterId by remember { mutableStateOf<String?>(null) }
  var selectedTierFilter by remember { mutableStateOf<RedeemAmountTier?>(null) }
  var selectedStatusFilter by remember { mutableStateOf(RewardStatusFilter.ALL) }
  var showStockLoader by remember { mutableStateOf(false) }

  var stockPlatformId by remember { mutableStateOf(GiftCardPlace.STEAM.id) }
  var stockTier by remember { mutableStateOf(RedeemAmountTier.NORMAL) }
  var stockCodeInput by remember { mutableStateOf("") }

  val chosenPlatformByReward = remember { mutableStateMapOf<String, String>() }
  val chosenTierByReward = remember { mutableStateMapOf<String, RedeemAmountTier>() }

  val availableCount = remember(evaluatedRewards) {
    evaluatedRewards.count { it.status == GiftCardAvailabilityStatus.AVAILABLE }
  }
  val notAvailableCount = remember(evaluatedRewards) {
    evaluatedRewards.count {
      it.status == GiftCardAvailabilityStatus.NOT_AVAILABLE_TASK ||
        it.status == GiftCardAvailabilityStatus.NOT_AVAILABLE_STOCK
    }
  }
  val claimedCount = remember(evaluatedRewards) {
    evaluatedRewards.count { it.status == GiftCardAvailabilityStatus.CLAIMED }
  }
  val totalClaimedUsd = remember(progression.claimedGiftCardRewards) {
    progression.claimedGiftCardRewards.values.sumOf { it.amountUsd }
  }

  val filteredRewards = remember(
    evaluatedRewards,
    selectedPlatformFilterId,
    selectedStatusFilter,
  ) {
    evaluatedRewards.filter { item ->
      val matchesPlace = selectedPlatformFilterId == null || item.spec.supportsPlace(selectedPlatformFilterId!!)
      val matchesStatus = when (selectedStatusFilter) {
        RewardStatusFilter.ALL -> true
        RewardStatusFilter.AVAILABLE -> item.status == GiftCardAvailabilityStatus.AVAILABLE
        RewardStatusFilter.NOT_AVAILABLE ->
          item.status == GiftCardAvailabilityStatus.NOT_AVAILABLE_TASK ||
            item.status == GiftCardAvailabilityStatus.NOT_AVAILABLE_STOCK
        RewardStatusFilter.CLAIMED -> item.status == GiftCardAvailabilityStatus.CLAIMED
      }
      matchesPlace && matchesStatus
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("collection_rewards_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Vault Header & Summary Counters
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Color(0xFFFFD54F).copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
    ) {
      Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = AppIcons.AutoAwesome,
            contentDescription = stringResource(R.string.cd_collections_rewards_vault),
            tint = Color(0xFFFFD54F),
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = stringResource(R.string.collections_rewards_title),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFFFD54F),
          )
        }
        Text(
          text = stringResource(R.string.collections_rewards_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            RewardSummaryPill(
              label = "AVAILABLE",
              value = "$availableCount",
              accent = Color(0xFF00E676),
              tag = "rewards_count_available",
            )
          }
          item {
            RewardSummaryPill(
              label = "NOT AVAILABLE",
              value = "$notAvailableCount",
              accent = Color(0xFFFF5252),
              tag = "rewards_count_not_available",
            )
          }
          item {
            RewardSummaryPill(
              label = "CLAIMED",
              value = "$claimedCount ($$totalClaimedUsd)",
              accent = Color(0xFF38BDF8),
              tag = "rewards_count_claimed",
            )
          }
          item {
            RewardSummaryPill(
              label = "LOADED CODES",
              value = "${progression.stockedGiftCardCodes.size}",
              accent = Color(0xFFFFD54F),
              tag = "rewards_count_stocked",
            )
          }
        }
      }
    }

    // Multiple Platforms & Stores Filter Strip (Steam, PlayStation, Xbox, Amazon, Nintendo, Google Play, Apple, etc.)
    Text(
      text = "SUPPORTED PLATFORMS & STORES (${GameCollectionRewardsCatalog.places.size})",
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
    )
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.testTag("rewards_place_filter_row"),
    ) {
      item {
        FilterChip(
          selected = selectedPlatformFilterId == null,
          onClick = { selectedPlatformFilterId = null },
          label = { Text("All Platforms", style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("rewards_place_filter_all"),
        )
      }
      items(GameCollectionRewardsCatalog.places, key = { it.id }) { place ->
        FilterChip(
          selected = selectedPlatformFilterId == place.id,
          onClick = {
            selectedPlatformFilterId = if (selectedPlatformFilterId == place.id) null else place.id
          },
          label = { Text(place.displayName, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("rewards_place_filter_${place.id}"),
        )
      }
    }

    // Redeem Amount Size Filter (Small $25-$75 / Normal $100-$200 / Big $310-$350) + Status Filter
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      modifier = Modifier.testTag("rewards_tier_status_filter_row"),
    ) {
      items(RedeemAmountTier.entries, key = { it.id }) { tier ->
        val selected = selectedTierFilter == tier
        FilterChip(
          selected = selected,
          onClick = {
            val next = if (selected) null else tier
            selectedTierFilter = next
            if (next != null) {
              GameCollectionRewardsCatalog.rewards.forEach { reward ->
                chosenTierByReward[reward.id] = next
              }
            }
          },
          label = { Text(tier.label, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("rewards_size_filter_${tier.id}"),
        )
      }
      items(RewardStatusFilter.entries, key = { it.id }) { statusFilter ->
        FilterChip(
          selected = selectedStatusFilter == statusFilter,
          onClick = { selectedStatusFilter = statusFilter },
          label = { Text(statusFilter.label, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("rewards_status_filter_${statusFilter.id}"),
        )
      }
    }

    // Optional Creator/Owner Stock Code Loader Toggle
    OutlinedButton(
      onClick = { showStockLoader = !showStockLoader },
      shape = RoundedCornerShape(10.dp),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .testTag("toggle_gift_card_stock_loader"),
    ) {
      Text(
        text = if (showStockLoader) {
          "Hide Platform Gift Card Code Stock Manager"
        } else {
          "Load Real Steam / PlayStation / Xbox / Amazon Codes (${progression.stockedGiftCardCodes.size} Stocked)"
        },
        style = MaterialTheme.typography.labelMedium,
      )
    }

    if (showStockLoader) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, Color(0xFFFFD54F).copy(alpha = 0.6f), RoundedCornerShape(12.dp))
          .testTag("gift_card_stock_loader_panel"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "STOCK PLATFORM GIFT CARD CODES (CREATOR / PERSONAL VAULT)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFD54F),
          )
          Text(
            text = "Enter purchased Steam Wallet, PlayStation Store, Xbox, Amazon, Nintendo eShop, or retail gift card codes so claiming a completed task dispenses that exact code.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(GameCollectionRewardsCatalog.places, key = { "stock_${it.id}" }) { place ->
              FilterChip(
                selected = stockPlatformId == place.id,
                onClick = { stockPlatformId = place.id },
                label = { Text(place.displayName, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            RedeemAmountTier.entries.forEach { tier ->
              FilterChip(
                selected = stockTier == tier,
                onClick = { stockTier = tier },
                label = { Text(tier.label, style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp),
              )
            }
          }
          OutlinedTextField(
            value = stockCodeInput,
            onValueChange = { stockCodeInput = it },
            singleLine = true,
            label = { Text("Gift Card Code (for ${GiftCardPlace.fromId(stockPlatformId).displayName} • ${stockTier.shortTag})") },
            placeholder = { Text("e.g. XXXXX-XXXXX-XXXXX") },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("stock_gift_card_code_input"),
          )
          Button(
            onClick = {
              onLoadGiftCardStockCode(stockPlatformId, stockTier.id, stockCodeInput)
              if (stockCodeInput.trim().length >= 4) {
                stockCodeInput = ""
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("save_stocked_gift_card_code_btn"),
          ) {
            Text("Save Code to ${GiftCardPlace.fromId(stockPlatformId).displayName} (${stockTier.shortTag})")
          }
        }
      }
    }

    // Platform Gift Card Task Rows
    if (filteredRewards.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "No gift cards match this Platform/Status filter. Tap 'All Platforms' or 'All' to view everything.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(14.dp),
        )
      }
    } else {
      filteredRewards.forEach { eval ->
        val spec = eval.spec
        val defaultPlace = chosenPlatformByReward[spec.id]
          ?: selectedPlatformFilterId?.takeIf { spec.supportsPlace(it) }
          ?: spec.defaultPlaceId
        val selectedPlaceId = eval.claimedRecord?.placeId ?: defaultPlace
        val selectedTier = eval.claimedRecord?.let { RedeemAmountTier.fromId(it.redeemSizeId) }
          ?: chosenTierByReward[spec.id]
          ?: selectedTierFilter
          ?: spec.recommendedTier

        CollectionGiftCardRewardRow(
          evaluated = eval,
          progression = progression,
          selectedPlaceId = selectedPlaceId,
          selectedTier = selectedTier,
          onSelectPlace = { placeId -> chosenPlatformByReward[spec.id] = placeId },
          onSelectTier = { tier -> chosenTierByReward[spec.id] = tier },
          onClaim = {
            onClaimGiftCardReward(spec.id, selectedPlaceId, selectedTier.id)
          },
          onCopyCode = { code ->
            clipboardManager.setText(AnnotatedString(code))
            onStatusMessage("Copied gift card code: $code")
          },
          onOpenRedeemUrl = { url, placeName ->
            runCatching {
              val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
              context.startActivity(intent)
            }.onFailure {
              onStatusMessage("Open $url in your browser to redeem your $placeName gift card.")
            }
          },
        )
      }
    }

    // Claimed Gift Card Ledger Summary
    if (progression.claimedGiftCardRewards.isNotEmpty()) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0B2230),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, Color(0xFF38BDF8).copy(alpha = 0.6f), RoundedCornerShape(14.dp))
          .testTag("rewards_claimed_ledger"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "CLAIMED GIFT CARDS (${progression.claimedGiftCardRewards.size} • $$totalClaimedUsd TOTAL)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF38BDF8),
          )
          progression.claimedGiftCardRewards.values.forEach { record ->
            val place = GiftCardPlace.fromId(record.placeId)
            val tier = RedeemAmountTier.fromId(record.redeemSizeId)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0F172A))
                .padding(horizontal = 10.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "$${record.amountUsd} ${place.displayName} Gift Card (${tier.shortTag})",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "Usable on: ${place.usableOnLabel}",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFF94A3B8),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Spacer(Modifier.width(8.dp))
              Text(
                text = record.claimCode,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = if (record.isUserLoadedCode) Color(0xFF00E676) else Color(0xFFFFD54F),
              )
            }
          }
        }
      }
    }

    Text(
      text = stringResource(R.string.collections_rewards_disclaimer),
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun RewardSummaryPill(
  label: String,
  value: String,
  accent: Color,
  tag: String,
) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = accent.copy(alpha = 0.14f),
    modifier = Modifier
      .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
      .testTag(tag),
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = accent,
        fontWeight = FontWeight.Bold,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun CollectionGiftCardRewardRow(
  evaluated: EvaluatedGiftCardReward,
  progression: OperatorProgressionState,
  selectedPlaceId: String,
  selectedTier: RedeemAmountTier,
  onSelectPlace: (String) -> Unit,
  onSelectTier: (RedeemAmountTier) -> Unit,
  onClaim: () -> Unit,
  onCopyCode: (String) -> Unit,
  onOpenRedeemUrl: (String, String) -> Unit,
) {
  val spec = evaluated.spec
  val statusColor = when (evaluated.status) {
    GiftCardAvailabilityStatus.AVAILABLE -> Color(0xFF00E676)
    GiftCardAvailabilityStatus.CLAIMED -> Color(0xFF38BDF8)
    GiftCardAvailabilityStatus.NOT_AVAILABLE_STOCK -> Color(0xFF94A3B8)
    GiftCardAvailabilityStatus.NOT_AVAILABLE_TASK -> Color(0xFFFF5252)
  }
  val isClaimed = evaluated.status == GiftCardAvailabilityStatus.CLAIMED
  val isAvailable = evaluated.status == GiftCardAvailabilityStatus.AVAILABLE
  val activePlace = GiftCardPlace.fromId(selectedPlaceId)
  val activeOffer = spec.offerForTier(selectedTier)
  val hasLoadedRealCode = progression.stockedGiftCardCodes.containsKey(
    GameCollectionRewardsCatalog.stockKey(activePlace.id, activeOffer.tier.id)
  ) || progression.stockedGiftCardCodes.containsKey(activePlace.id)

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.3.dp, statusColor.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
      .testTag("gift_card_reward_${spec.id}"),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Title + Status Badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = spec.collectionTag.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = Color(activePlace.accentHex),
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = spec.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Spacer(Modifier.width(8.dp))
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = statusColor.copy(alpha = 0.18f),
          modifier = Modifier
            .border(1.dp, statusColor, RoundedCornerShape(8.dp))
            .testTag("reward_status_badge_${spec.id}"),
        ) {
          Text(
            text = evaluated.status.badgeLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            color = statusColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      // Challenge description + Progress Bar
      Text(
        text = spec.challengeDescription,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        LinearProgressIndicator(
          progress = { evaluated.progressFraction },
          color = statusColor,
          trackColor = MaterialTheme.colorScheme.surface,
          modifier = Modifier
            .weight(1f)
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
        )
        Text(
          text = "${evaluated.currentProgress}/${evaluated.targetValue} ${spec.metric.unitLabel}",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = statusColor,
        )
      }

      // Where This Gift Card Can Be Used
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "Usable on: ${activePlace.usableOnLabel}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color(activePlace.accentHex),
          )
          Text(
            text = "How to redeem: ${activePlace.redeemInstructions}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Status Explanation Box (explicitly states AVAILABLE / NOT AVAILABLE / CLAIMED)
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = statusColor.copy(alpha = 0.10f),
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, statusColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
      ) {
        Column(modifier = Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = evaluated.statusHeadline,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = statusColor,
          )
          Text(
            text = evaluated.statusDetail,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      // Platform / Store Picker Row
      Text(
        text = "Choose Platform / Store:",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(spec.placeIds, key = { "${spec.id}_place_$it" }) { placeId ->
          val place = GiftCardPlace.fromId(placeId)
          val selected = placeId == selectedPlaceId
          FilterChip(
            selected = selected,
            enabled = !isClaimed,
            onClick = { onSelectPlace(placeId) },
            label = { Text(place.displayName, style = MaterialTheme.typography.labelSmall) },
            modifier = Modifier
              .heightIn(min = 48.dp)
              .testTag("reward_${spec.id}_place_${place.id}"),
          )
        }
      }

      // Small ($25-$75) / Normal ($100-$200) / Big ($310-$350) Redeeming Amounts Selector Row
      Text(
        text = "Redeeming Amount (Small / Normal / Big $300+):",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        spec.offers.forEach { offer ->
          val selected = offer.tier == selectedTier
          val offerAccent = Color(activePlace.accentHex)
          val cdTier = "${offer.tier.shortTag} redeem amount $${offer.amountUsd}"
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (selected) offerAccent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 52.dp)
              .clip(RoundedCornerShape(10.dp))
              .clickable(enabled = !isClaimed) { onSelectTier(offer.tier) }
              .border(
                width = if (selected) 1.6.dp else 1.dp,
                color = if (selected) offerAccent else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(10.dp),
              )
              .semantics { contentDescription = cdTier }
              .testTag("reward_${spec.id}_tier_${offer.tier.id}"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Text(
                text = offer.tier.shortTag,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) offerAccent else MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = "$${offer.amountUsd}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Primary Claim / Not Available / Claimed Actions
      val claimBtnLabel = when (evaluated.status) {
        GiftCardAvailabilityStatus.AVAILABLE -> {
          val tag = if (hasLoadedRealCode) "Loaded Code" else "Claim"
          "$tag $${activeOffer.amountUsd} ${activePlace.displayName} (${selectedTier.shortTag})"
        }
        GiftCardAvailabilityStatus.CLAIMED ->
          "CLAIMED • ${evaluated.claimedRecord?.claimCode ?: ""}"
        GiftCardAvailabilityStatus.NOT_AVAILABLE_STOCK ->
          "NOT AVAILABLE (OUT OF STOCK)"
        GiftCardAvailabilityStatus.NOT_AVAILABLE_TASK ->
          "NOT AVAILABLE (${evaluated.currentProgress}/${evaluated.targetValue})"
      }

      Button(
        onClick = onClaim,
        enabled = isAvailable,
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isAvailable) Color(0xFF00E676) else statusColor,
          contentColor = Color(0xFF041016),
          disabledContainerColor = statusColor.copy(alpha = 0.16f),
          disabledContentColor = statusColor,
        ),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .testTag("claim_reward_btn_${spec.id}"),
      ) {
        Text(
          text = claimBtnLabel,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.ExtraBold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (isClaimed && evaluated.claimedRecord != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { onCopyCode(evaluated.claimedRecord.claimCode) },
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("copy_reward_code_${spec.id}"),
          ) {
            Text("Copy Code", style = MaterialTheme.typography.labelSmall, maxLines = 1)
          }
          OutlinedButton(
            onClick = { onOpenRedeemUrl(activePlace.redeemUrl, activePlace.displayName) },
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("redeem_platform_link_${spec.id}"),
          ) {
            Text("Open ${activePlace.shortTag}", style = MaterialTheme.typography.labelSmall, maxLines = 1)
          }
        }
      }
    }
  }
}
