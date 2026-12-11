package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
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

private data class CouponPreviewModalState(
  val title: String,
  val place: GiftCardPlace,
  val priceAmount: Int,
  val intellAmount: Int,
  val tierLabel: String,
  val couponCode: String?,
  val statusLabel: String,
)

@Composable
fun GameCollectionRewardsSection(
  progression: OperatorProgressionState,
  onClaimGiftCardReward: (rewardId: String, placeId: String, redeemSizeId: String) -> Unit,
  onLoadGiftCardStockCode: (placeId: String, redeemSizeId: String, rawCode: String) -> Unit = { _, _, _ -> },
  onClearPreviewGiftCardClaim: (rewardId: String) -> Unit = {},
  onRedeemIntellBundle: (intellCost: Long) -> Unit = {},
  onStatusMessage: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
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

  var selectedEditionFilterId by remember { mutableStateOf<String?>(null) }
  var selectedTierFilter by remember { mutableStateOf<RedeemAmountTier?>(null) }
  var selectedStatusFilter by remember { mutableStateOf(RewardStatusFilter.ALL) }
  var showCustomCodeLoader by remember { mutableStateOf(false) }
  var inspectedCoupon by remember { mutableStateOf<CouponPreviewModalState?>(null) }

  var stockEditionId by remember { mutableStateOf(GiftCardPlace.ORIGINS_HYDRA.id) }
  var stockTier by remember { mutableStateOf(RedeemAmountTier.NORMAL) }
  var stockCodeInput by remember { mutableStateOf("") }

  val chosenEditionByReward = remember { mutableStateMapOf<String, String>() }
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
  val totalClaimedIntell = remember(progression.claimedGiftCardRewards) {
    progression.claimedGiftCardRewards.values.sumOf { it.amountUsd }
  }

  val filteredRewards = remember(
    evaluatedRewards,
    selectedEditionFilterId,
    selectedStatusFilter,
  ) {
    evaluatedRewards.filter { item ->
      val matchesEdition = selectedEditionFilterId == null || item.spec.supportsPlace(selectedEditionFilterId!!)
      val matchesStatus = when (selectedStatusFilter) {
        RewardStatusFilter.ALL -> true
        RewardStatusFilter.AVAILABLE -> item.status == GiftCardAvailabilityStatus.AVAILABLE
        RewardStatusFilter.NOT_AVAILABLE ->
          item.status == GiftCardAvailabilityStatus.NOT_AVAILABLE_TASK ||
            item.status == GiftCardAvailabilityStatus.NOT_AVAILABLE_STOCK
        RewardStatusFilter.CLAIMED -> item.status == GiftCardAvailabilityStatus.CLAIMED
      }
      matchesEdition && matchesStatus
    }
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("collection_rewards_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    // Unknown Universes Intell Gift Card Coupons Header & Balance
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.dp, Color(0xFFFFD54F).copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
    ) {
      Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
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
              label = "INTELL VAULT",
              value = "$${progression.intellPoints} (${progression.intellPoints} Intell)",
              accent = Color(0xFFFFD54F),
              tag = "rewards_intell_balance",
            )
          }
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
              value = "$claimedCount ($${totalClaimedIntell} • $totalClaimedIntell Intell)",
              accent = Color(0xFF38BDF8),
              tag = "rewards_count_claimed",
            )
          }
        }

        // Spend In-Game Intell Points for TUUCash / Gold / Diamonds
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = { onRedeemIntellBundle(25L) },
            enabled = progression.intellPoints >= 25L,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("redeem_intell_25_btn"),
          ) {
            Text(
              text = "Use $25 / 25 Intell (+5k Cash)",
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          OutlinedButton(
            onClick = { onRedeemIntellBundle(100L) },
            enabled = progression.intellPoints >= 100L,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("redeem_intell_100_btn"),
          ) {
            Text(
              text = "Use $100 / 100 Intell (+20k Cash)",
              style = MaterialTheme.typography.labelSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    // Drawing Editions Filter Strip (12 Original Vault Art Drawings)
    Text(
      text = "ORIGINAL DRAWING EDITIONS (${GameCollectionRewardsCatalog.places.size})",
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
          selected = selectedEditionFilterId == null,
          onClick = { selectedEditionFilterId = null },
          label = { Text("All Drawings", style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("rewards_place_filter_all"),
        )
      }
      items(GameCollectionRewardsCatalog.places, key = { it.id }) { place ->
        FilterChip(
          selected = selectedEditionFilterId == place.id,
          onClick = {
            selectedEditionFilterId = if (selectedEditionFilterId == place.id) null else place.id
          },
          label = { Text(place.displayName, style = MaterialTheme.typography.labelSmall) },
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("rewards_place_filter_${place.id}"),
        )
      }
    }

    // Intell Coupon Size Filter (Small 25-75 / Normal 100-200 / Big 310-350) + Status Filter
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

    // Custom Unknown Universes Intell Coupon Code Manager Toggle
    OutlinedButton(
      onClick = { showCustomCodeLoader = !showCustomCodeLoader },
      shape = RoundedCornerShape(10.dp),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .testTag("toggle_gift_card_stock_loader"),
    ) {
      Text(
        text = if (showCustomCodeLoader) {
          "Hide Custom Intell Coupon Code Stock"
        } else {
          "Add Custom Unknown Universes Intell Coupon Codes (${progression.stockedGiftCardCodes.size} Stocked)"
        },
        style = MaterialTheme.typography.labelMedium,
      )
    }

    if (showCustomCodeLoader) {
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
          val activeEdition = GiftCardPlace.fromId(stockEditionId)
          Text(
            text = "CUSTOM UNKNOWN UNIVERSES INTELL COUPON CODES",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFD54F),
          )
          Text(
            text = "Optional: store your own custom Unknown Universes Intell coupon code for '${activeEdition.artworkTitle}' so claiming that edition/tier stamps your chosen code.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(GameCollectionRewardsCatalog.places, key = { "stock_${it.id}" }) { place ->
              FilterChip(
                selected = stockEditionId == place.id,
                onClick = { stockEditionId = place.id },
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
                label = { Text(tier.shortTag, style = MaterialTheme.typography.labelSmall) },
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
            label = { Text("Custom ${activeEdition.displayName} Coupon (${stockTier.shortTag})") },
            placeholder = { Text(activeEdition.codeFormatHint) },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("stock_gift_card_code_input"),
          )
          Button(
            onClick = {
              onLoadGiftCardStockCode(stockEditionId, stockTier.id, stockCodeInput)
              if (stockCodeInput.trim().length >= 4 && !stockCodeInput.trim().uppercase().startsWith("PREVIEW-")) {
                stockCodeInput = ""
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 48.dp)
              .testTag("save_stocked_gift_card_code_btn"),
          ) {
            Text("Save Custom Coupon for ${activeEdition.displayName} (${stockTier.shortTag})")
          }
        }
      }
    }

    // Unknown Universes Intell Coupon Challenge Rows
    if (filteredRewards.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = "No Intell coupons match this Drawing/Status filter. Tap 'All Drawings' or 'All' to view everything.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(14.dp),
        )
      }
    } else {
      filteredRewards.forEach { eval ->
        val spec = eval.spec
        val defaultEdition = chosenEditionByReward[spec.id]
          ?: selectedEditionFilterId?.takeIf { spec.supportsPlace(it) }
          ?: spec.defaultPlaceId
        val selectedEditionId = eval.claimedRecord?.placeId ?: defaultEdition
        val selectedTier = eval.claimedRecord?.let { RedeemAmountTier.fromId(it.redeemSizeId) }
          ?: chosenTierByReward[spec.id]
          ?: selectedTierFilter
          ?: spec.recommendedTier

        CollectionIntellCouponRow(
          evaluated = eval,
          progression = progression,
          selectedPlaceId = selectedEditionId,
          selectedTier = selectedTier,
          onSelectPlace = { placeId -> chosenEditionByReward[spec.id] = placeId },
          onSelectTier = { tier -> chosenTierByReward[spec.id] = tier },
          onClaim = {
            onClaimGiftCardReward(spec.id, selectedEditionId, selectedTier.id)
          },
          onCopyCode = { code ->
            clipboardManager.setText(AnnotatedString(code))
            onStatusMessage("Copied Unknown Universes Intell coupon code: $code")
          },
          onInspectCoupon = { place, offer, claimedCode ->
            inspectedCoupon = CouponPreviewModalState(
              title = spec.title,
              place = place,
              priceAmount = offer.priceAmount,
              intellAmount = offer.intellAmount,
              tierLabel = offer.tier.shortTag,
              couponCode = claimedCode,
              statusLabel = eval.status.badgeLabel,
            )
          },
          onResetClaim = {
            onClearPreviewGiftCardClaim(spec.id)
          },
        )
      }
    }

    // Claimed Unknown Universes Intell Coupons Ledger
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
            text = "CLAIMED UNKNOWN UNIVERSES INTELL COUPONS (${progression.claimedGiftCardRewards.size} • $${totalClaimedIntell} / $totalClaimedIntell INTELL TOTAL)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF38BDF8),
          )
          progression.claimedGiftCardRewards.values.forEach { record ->
            val place = GiftCardPlace.fromId(record.placeId)
            val tier = RedeemAmountTier.fromId(record.redeemSizeId)
            val thumbBmp = rememberAssetImageBitmap(place.artworkAssetPath, maxDim = 160)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0F172A))
                .clickable {
                  inspectedCoupon = CouponPreviewModalState(
                    title = "Unknown Universes Intell Coupon",
                    place = place,
                    priceAmount = record.priceAmount,
                    intellAmount = record.intellAmount,
                    tierLabel = tier.shortTag,
                    couponCode = record.claimCode,
                    statusLabel = "CLAIMED",
                  )
                }
                .padding(horizontal = 10.dp, vertical = 8.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              if (thumbBmp != null) {
                Image(
                  bitmap = thumbBmp,
                  contentDescription = place.artworkTitle,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(6.dp)),
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "$${record.priceAmount} • ${record.intellAmount} Intell • ${place.displayName} (${tier.shortTag})",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = place.artworkTitle,
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFF94A3B8),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Spacer(Modifier.width(4.dp))
              Text(
                text = record.claimCode,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00E676),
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

  val activeModal = inspectedCoupon
  if (activeModal != null) {
    IntellCouponArtDialog(
      modal = activeModal,
      onCopyCode = { code ->
        clipboardManager.setText(AnnotatedString(code))
        onStatusMessage("Copied Unknown Universes Intell coupon code: $code")
      },
      onDismiss = { inspectedCoupon = null },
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
private fun CollectionIntellCouponRow(
  evaluated: EvaluatedGiftCardReward,
  progression: OperatorProgressionState,
  selectedPlaceId: String,
  selectedTier: RedeemAmountTier,
  onSelectPlace: (String) -> Unit,
  onSelectTier: (RedeemAmountTier) -> Unit,
  onClaim: () -> Unit,
  onCopyCode: (String) -> Unit,
  onInspectCoupon: (GiftCardPlace, com.example.data.model.RedeemTierOffer, String?) -> Unit,
  onResetClaim: () -> Unit,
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
  val drawingBmp = rememberAssetImageBitmap(activePlace.artworkAssetPath, maxDim = 480)
  val hasCustomStockedCode = progression.stockedGiftCardCodes.containsKey(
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

      // Illustrated Unknown Universes Intell Gift Card Coupon Card (using bundled vault_art drawing)
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0A111D),
        modifier = Modifier
          .fillMaxWidth()
          .height(148.dp)
          .clip(RoundedCornerShape(12.dp))
          .border(1.2.dp, Color(activePlace.accentHex).copy(alpha = 0.7f), RoundedCornerShape(12.dp))
          .clickable {
            onInspectCoupon(activePlace, activeOffer, evaluated.claimedRecord?.claimCode)
          }
          .testTag("coupon_drawing_card_${spec.id}"),
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          if (drawingBmp != null) {
            Image(
              bitmap = drawingBmp,
              contentDescription = activePlace.artworkTitle,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    Color(0xAA040812),
                    Color(0x55040812),
                    Color(0xE6040812),
                  ),
                ),
              ),
          )
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xCC06101E),
                modifier = Modifier.border(1.dp, Color(activePlace.accentHex), RoundedCornerShape(6.dp)),
              ) {
                Text(
                  text = "UNKNOWN UNIVERSES INTELL COUPON",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color(0xFFFFD54F),
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(activePlace.accentHex),
              ) {
                Text(
                  text = "PRICE $${activeOffer.priceAmount} • ${activeOffer.intellAmount} INTELL",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.ExtraBold,
                  color = Color(0xFF041016),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = activePlace.artworkTitle,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = evaluated.claimedRecord?.claimCode?.let {
                  "Coupon Code: $it • Price: $${activeOffer.priceAmount} • Tap to inspect art"
                } ?: "${activePlace.categoryLabel} • Price: $${activeOffer.priceAmount} (${selectedTier.shortTag} / ${activeOffer.intellAmount} Intell) • Tap to view",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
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

      // Status Explanation Box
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

      // Drawing Edition Picker Row
      Text(
        text = "Choose Drawing Edition:",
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

      // Small ($25-$75) / Normal ($100-$200) / Big ($310-$350) Price & Intell Selector Row
      Text(
        text = "Coupon Price Amount & Intell Tier (Small / Normal / Big):",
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
          val cdTier = "${offer.tier.shortTag} price $${offer.priceAmount} for ${offer.intellAmount} Intell coupon"
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (selected) offerAccent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 60.dp)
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
                text = "$${offer.priceAmount}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${offer.intellAmount} Intell",
                style = MaterialTheme.typography.labelSmall,
                color = offerAccent,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }

      val claimBtnLabel = when (evaluated.status) {
        GiftCardAvailabilityStatus.AVAILABLE -> {
          val prefix = if (hasCustomStockedCode) "Claim Custom Code" else "Claim Coupon"
          "$prefix ($${activeOffer.priceAmount} • ${activeOffer.intellAmount} Intell • ${activePlace.shortTag})"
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
            Text("Copy Coupon", style = MaterialTheme.typography.labelSmall, maxLines = 1)
          }
          OutlinedButton(
            onClick = {
              onInspectCoupon(activePlace, activeOffer, evaluated.claimedRecord.claimCode)
            },
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .testTag("view_coupon_art_${spec.id}"),
          ) {
            Text("View Art Coupon", style = MaterialTheme.typography.labelSmall, maxLines = 1)
          }
          if (!evaluated.claimedRecord.isUserLoadedCode) {
            OutlinedButton(
              onClick = onResetClaim,
              modifier = Modifier
                .weight(0.85f)
                .heightIn(min = 48.dp)
                .testTag("reset_preview_claim_${spec.id}"),
            ) {
              Text("Reset", style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun IntellCouponArtDialog(
  modal: CouponPreviewModalState,
  onCopyCode: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  val fullBitmap = rememberAssetImageBitmap(modal.place.artworkAssetPath, maxDim = 1080)
  val accent = Color(modal.place.accentHex)

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = Color(0xFF0A1220),
      modifier = Modifier
        .fillMaxWidth()
        .border(1.5.dp, accent, RoundedCornerShape(18.dp))
        .testTag("intell_coupon_art_dialog"),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "UNKNOWN UNIVERSES INTELL GIFT CARD COUPON",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.ExtraBold,
          color = Color(0xFFFFD54F),
        )
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF050A14)),
        ) {
          if (fullBitmap != null) {
            Image(
              bitmap = fullBitmap,
              contentDescription = modal.place.artworkTitle,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
        Text(
          text = "PRICE $${modal.priceAmount} • ${modal.intellAmount} INTELL (${modal.tierLabel}) • ${modal.place.displayName}",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
        )
        Text(
          text = "Coupon Price Amount: $${modal.priceAmount} • Reward: +${modal.intellAmount} Intell (${modal.priceAmount * 200L} TUUCash bundle rate)",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = Color(0xFFFFD54F),
        )
        Text(
          text = "Artwork: ${modal.place.artworkTitle} (${modal.place.categoryLabel})",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFFCBD5E1),
        )
        if (modal.couponCode != null) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF0F172A),
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, Color(0xFF00E676), RoundedCornerShape(8.dp)),
          ) {
            Text(
              text = "Code: ${modal.couponCode}",
              style = MaterialTheme.typography.labelMedium,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF00E676),
              modifier = Modifier.padding(10.dp),
            )
          }
        }
        Text(
          text = "In-game Unknown Universes Intell Reward • Price amount and Intell value are redeemable inside the Unknown Universes Intell Vault only.",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF94A3B8),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (modal.couponCode != null) {
            OutlinedButton(
              onClick = { onCopyCode(modal.couponCode) },
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp),
            ) {
              Text("Copy Code")
            }
          }
          Button(
            onClick = onDismiss,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp),
          ) {
            Text("Close")
          }
        }
      }
    }
  }
}
