package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Interactive, high-contrast Material 3 vertical scrollbar overlay for [LazyListState].
 * Supports both passive scroll indication and direct touch-drag / tap scrubbing on tablets and phones.
 */
@Composable
fun VerticalLazyMenuScrollbar(
  listState: LazyListState,
  modifier: Modifier = Modifier,
  thumbWidth: Dp = 6.dp,
  touchWidth: Dp = 18.dp,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  trackColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
) {
  val scope = rememberCoroutineScope()
  var isDragging by remember { mutableStateOf(false) }
  var trackHeightPx by remember { mutableFloatStateOf(0f) }

  val metrics by remember(listState) {
    derivedStateOf {
      val info = listState.layoutInfo
      val total = info.totalItemsCount
      val visible = info.visibleItemsInfo
      val scrollable = total > 0 && visible.isNotEmpty() && (listState.canScrollForward || listState.canScrollBackward)
      if (!scrollable) {
        Triple(false, 0.2f, 0f)
      } else {
        val avgSize = (visible.sumOf { it.size }.toFloat() / visible.size.coerceAtLeast(1)).coerceAtLeast(1f)
        val viewport = (info.viewportEndOffset - info.viewportStartOffset).toFloat().coerceAtLeast(1f)
        val estTotal = (total * avgSize).coerceAtLeast(viewport + 1f)
        val maxEstOffset = (estTotal - viewport).coerceAtLeast(1f)
        val currentOffset = (listState.firstVisibleItemIndex * avgSize + listState.firstVisibleItemScrollOffset)
          .coerceIn(0f, maxEstOffset)
        val thumbFrac = (viewport / estTotal).coerceIn(0.09f, 0.86f)
        val posFrac = (currentOffset / maxEstOffset).coerceIn(0f, 1f)
        Triple(true, thumbFrac, posFrac)
      }
    }
  }

  val isScrollable = metrics.first
  if (!isScrollable) return

  val thumbFrac = metrics.second
  val posFrac = metrics.third
  val activeAlpha by animateFloatAsState(
    targetValue = if (isDragging || listState.isScrollInProgress) 0.96f else 0.72f,
    animationSpec = tween(durationMillis = 140),
    label = "lazy_scrollbar_alpha",
  )

  fun jumpToY(localY: Float) {
    val total = listState.layoutInfo.totalItemsCount
    if (total <= 1 || trackHeightPx <= 1f) return
    val thumbPx = (trackHeightPx * thumbFrac).coerceIn(24f, trackHeightPx * 0.86f)
    val travel = (trackHeightPx - thumbPx).coerceAtLeast(1f)
    val targetFrac = ((localY - thumbPx * 0.5f) / travel).coerceIn(0f, 1f)
    val targetIdx = (targetFrac * (total - 1)).toInt().coerceIn(0, total - 1)
    scope.launch { listState.scrollToItem(targetIdx) }
  }

  Box(
    modifier = modifier
      .fillMaxHeight()
      .width(touchWidth)
      .padding(vertical = 4.dp)
      .onSizeChanged { trackHeightPx = it.height.toFloat() }
      .pointerInput(listState) {
        detectTapGestures { offset ->
          jumpToY(offset.y)
        }
      }
      .pointerInput(listState) {
        detectVerticalDragGestures(
          onDragStart = { offset ->
            isDragging = true
            jumpToY(offset.y)
          },
          onDragEnd = { isDragging = false },
          onDragCancel = { isDragging = false },
          onVerticalDrag = { change, _ ->
            change.consume()
            jumpToY(change.position.y)
          },
        )
      }
      .testTag("menu_vertical_scrollbar"),
    contentAlignment = Alignment.CenterEnd,
  ) {
    Canvas(modifier = Modifier.fillMaxHeight().width(thumbWidth)) {
      val h = size.height
      val w = size.width
      if (h <= 2f || w <= 1f) return@Canvas
      val radius = CornerRadius(w * 0.5f, w * 0.5f)
      drawRoundRect(
        color = trackColor,
        topLeft = Offset.Zero,
        size = Size(w, h),
        cornerRadius = radius,
      )
      val thumbH = (h * thumbFrac).coerceIn(24f, h * 0.86f)
      val travel = (h - thumbH).coerceAtLeast(0f)
      val thumbY = (travel * posFrac).coerceIn(0f, travel)
      drawRoundRect(
        color = accentColor.copy(alpha = activeAlpha),
        topLeft = Offset(0f, thumbY),
        size = Size(w, thumbH),
        cornerRadius = radius,
      )
    }
  }
}

/**
 * Interactive, high-contrast Material 3 vertical scrollbar overlay for standard [ScrollState].
 */
@Composable
fun VerticalScrollMenuScrollbar(
  scrollState: ScrollState,
  modifier: Modifier = Modifier,
  thumbWidth: Dp = 6.dp,
  touchWidth: Dp = 18.dp,
  accentColor: Color = MaterialTheme.colorScheme.primary,
  trackColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
) {
  val maxScroll = scrollState.maxValue
  if (maxScroll <= 0) return

  val scope = rememberCoroutineScope()
  var isDragging by remember { mutableStateOf(false) }
  var trackHeightPx by remember { mutableFloatStateOf(0f) }

  val activeAlpha by animateFloatAsState(
    targetValue = if (isDragging || scrollState.isScrollInProgress) 0.96f else 0.72f,
    animationSpec = tween(durationMillis = 140),
    label = "scroll_scrollbar_alpha",
  )

  fun jumpToY(localY: Float) {
    if (trackHeightPx <= 1f || scrollState.maxValue <= 0) return
    val totalH = trackHeightPx + scrollState.maxValue
    val thumbFrac = (trackHeightPx / totalH.coerceAtLeast(1f)).coerceIn(0.10f, 0.86f)
    val thumbPx = (trackHeightPx * thumbFrac).coerceIn(24f, trackHeightPx * 0.86f)
    val travel = (trackHeightPx - thumbPx).coerceAtLeast(1f)
    val targetFrac = ((localY - thumbPx * 0.5f) / travel).coerceIn(0f, 1f)
    scope.launch { scrollState.scrollTo((targetFrac * scrollState.maxValue).toInt()) }
  }

  Box(
    modifier = modifier
      .fillMaxHeight()
      .width(touchWidth)
      .padding(vertical = 4.dp)
      .onSizeChanged { trackHeightPx = it.height.toFloat() }
      .pointerInput(scrollState) {
        detectTapGestures { offset -> jumpToY(offset.y) }
      }
      .pointerInput(scrollState) {
        detectVerticalDragGestures(
          onDragStart = { offset ->
            isDragging = true
            jumpToY(offset.y)
          },
          onDragEnd = { isDragging = false },
          onDragCancel = { isDragging = false },
          onVerticalDrag = { change, _ ->
            change.consume()
            jumpToY(change.position.y)
          },
        )
      }
      .testTag("menu_vertical_scrollbar"),
    contentAlignment = Alignment.CenterEnd,
  ) {
    Canvas(modifier = Modifier.fillMaxHeight().width(thumbWidth)) {
      val h = size.height
      val w = size.width
      val maxVal = scrollState.maxValue
      if (h <= 2f || w <= 1f || maxVal <= 0) return@Canvas
      val radius = CornerRadius(w * 0.5f, w * 0.5f)
      drawRoundRect(
        color = trackColor,
        topLeft = Offset.Zero,
        size = Size(w, h),
        cornerRadius = radius,
      )
      val totalH = h + maxVal.toFloat()
      val thumbFrac = (h / totalH.coerceAtLeast(1f)).coerceIn(0.10f, 0.86f)
      val thumbH = (h * thumbFrac).coerceIn(24f, h * 0.86f)
      val travel = (h - thumbH).coerceAtLeast(0f)
      val posFrac = (scrollState.value.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
      val thumbY = (travel * posFrac).coerceIn(0f, travel)
      drawRoundRect(
        color = accentColor.copy(alpha = activeAlpha),
        topLeft = Offset(0f, thumbY),
        size = Size(w, thumbH),
        cornerRadius = radius,
      )
    }
  }
}

/**
 * Convenience container pairing a [ScrollState] column/box with an always-aligned interactive scrollbar.
 */
@Composable
fun ScrollbarColumnContainer(
  scrollState: ScrollState,
  modifier: Modifier = Modifier,
  scrollbarEndPadding: Dp = 2.dp,
  content: @Composable BoxScope.(ScrollState) -> Unit,
) {
  Box(modifier = modifier) {
    content(scrollState)
    Box(modifier = Modifier.matchParentSize()) {
      VerticalScrollMenuScrollbar(
        scrollState = scrollState,
        modifier = Modifier.align(Alignment.CenterEnd).padding(end = scrollbarEndPadding),
      )
    }
  }
}

/**
 * Drop-in [LazyColumn] with an interactive, visible Material 3 vertical scrollbar.
 */
@Composable
fun MenuLazyColumn(
  modifier: Modifier = Modifier,
  state: LazyListState = rememberLazyListState(),
  contentPadding: PaddingValues = PaddingValues(0.dp),
  reverseLayout: Boolean = false,
  verticalArrangement: Arrangement.Vertical = if (!reverseLayout) Arrangement.Top else Arrangement.Bottom,
  horizontalAlignment: Alignment.Horizontal = Alignment.Start,
  scrollbarEndPadding: Dp = 2.dp,
  content: LazyListScope.() -> Unit,
) {
  Box(modifier = modifier) {
    LazyColumn(
      modifier = Modifier.fillMaxWidth(),
      state = state,
      contentPadding = contentPadding,
      reverseLayout = reverseLayout,
      verticalArrangement = verticalArrangement,
      horizontalAlignment = horizontalAlignment,
      content = content,
    )
    Box(modifier = Modifier.matchParentSize()) {
      VerticalLazyMenuScrollbar(
        listState = state,
        modifier = Modifier.align(Alignment.CenterEnd).padding(end = scrollbarEndPadding),
      )
    }
  }
}
