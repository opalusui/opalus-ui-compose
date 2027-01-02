package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassVariant
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Action pill descriptor for [LiquidSwipeActionsRow], aligned with SwiftUI `.swipeActions`.
 */
@Immutable
data class LiquidSwipeAction(
    val title: String,
    val tint: Color,
    val icon: (@Composable () -> Unit)? = null,
    val onClick: () -> Unit
)

/**
 * Horizontally swipeable row aligned with SwiftUI `.swipeActions(edge:allowsFullSwipe:content:)`.
 * Snaps smoothly with spring physics to reveal floating capsule action buttons on leading/trailing edges.
 */
@Composable
fun LiquidSwipeActionsRow(
    modifier: Modifier = Modifier,
    leadingActions: List<LiquidSwipeAction> = emptyList(),
    trailingActions: List<LiquidSwipeAction> = emptyList(),
    actionWidth: Dp = 72.dp,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val haptics = LocalLiquidHapticsController.current
    val pillWidth = (actionWidth - 4.dp).coerceAtLeast(48.dp)
    val pillGap = 6.dp
    val edgePadding = 6.dp
    val maxLeadPx = with(density) {
        if (leadingActions.isEmpty()) 0f
        else (pillWidth * leadingActions.size + pillGap * (leadingActions.size - 1) + edgePadding * 2).toPx()
    }
    val maxTrailPx = with(density) {
        if (trailingActions.isEmpty()) 0f
        else (pillWidth * trailingActions.size + pillGap * (trailingActions.size - 1) + edgePadding * 2).toPx()
    }
    val offsetX = remember { Animatable(0f) }
    var thresholdFiredSide by remember { mutableIntStateOf(0) }
    val leadProgress = if (maxLeadPx > 0f) (offsetX.value / maxLeadPx).coerceIn(0f, 1f) else 0f
    val trailProgress = if (maxTrailPx > 0f) (-offsetX.value / maxTrailPx).coerceIn(0f, 1f) else 0f

    Box(modifier = modifier.fillMaxWidth().clipToBounds()) {
        if (leadingActions.isNotEmpty() && offsetX.value > 1f) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = edgePadding),
                horizontalArrangement = Arrangement.spacedBy(pillGap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                leadingActions.forEach { action ->
                    SwipeActionPill(
                        action = action,
                        width = pillWidth,
                        revealProgress = leadProgress,
                        onInvoke = {
                            haptics.perform(LiquidHapticSource.SwipeActionInvoke, LiquidSensoryFeedback.Impact)
                            action.onClick()
                            scope.launch { offsetX.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 400f)) }
                        }
                    )
                }
            }
        }

        if (trailingActions.isNotEmpty() && offsetX.value < -1f) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = edgePadding),
                horizontalArrangement = Arrangement.spacedBy(pillGap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                trailingActions.forEach { action ->
                    SwipeActionPill(
                        action = action,
                        width = pillWidth,
                        revealProgress = trailProgress,
                        onInvoke = {
                            haptics.perform(LiquidHapticSource.SwipeActionInvoke, LiquidSensoryFeedback.Impact)
                            action.onClick()
                            scope.launch { offsetX.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 400f)) }
                        }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(maxLeadPx, maxTrailPx) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            haptics.prepare(LiquidHapticSource.SwipeActionThreshold, LiquidSensoryFeedback.Impact)
                        },
                        onDragEnd = {
                            thresholdFiredSide = 0
                            val target = when {
                                leadingActions.isNotEmpty() && offsetX.value > maxLeadPx * 0.42f -> maxLeadPx
                                trailingActions.isNotEmpty() && offsetX.value < -maxTrailPx * 0.42f -> -maxTrailPx
                                else -> 0f
                            }
                            scope.launch {
                                offsetX.animateTo(target, spring(dampingRatio = 0.78f, stiffness = 360f))
                            }
                        },
                        onDragCancel = {
                            thresholdFiredSide = 0
                            scope.launch {
                                offsetX.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 400f))
                            }
                        }
                    ) { change, dragAmount ->
                        change.consume()
                        val minX = if (trailingActions.isNotEmpty()) -maxTrailPx else 0f
                        val maxX = if (leadingActions.isNotEmpty()) maxLeadPx else 0f
                        val next = (offsetX.value + dragAmount).coerceIn(minX, maxX)
                        val leadThreshold = maxLeadPx * 0.42f
                        val trailThreshold = maxTrailPx * 0.42f
                        val activeMaxPx = if (next >= 0f) maxLeadPx else maxTrailPx
                        if (leadingActions.isNotEmpty() && next > leadThreshold && thresholdFiredSide != 1) {
                            thresholdFiredSide = 1
                            haptics.perform(LiquidHapticSource.SwipeActionThreshold, LiquidSensoryFeedback.Impact)
                        } else if (trailingActions.isNotEmpty() && next < -trailThreshold && thresholdFiredSide != -1) {
                            thresholdFiredSide = -1
                            haptics.perform(LiquidHapticSource.SwipeActionThreshold, LiquidSensoryFeedback.Impact)
                        } else if (activeMaxPx > 0f && kotlin.math.abs(next) < activeMaxPx * 0.25f) {
                            thresholdFiredSide = 0
                        }
                        scope.launch { offsetX.snapTo(next) }
                    }
                }
        ) {
            content()
        }
    }
}

@Composable
private fun SwipeActionPill(
    action: LiquidSwipeAction,
    width: Dp,
    revealProgress: Float,
    onInvoke: () -> Unit
) {
    val fg = if (action.tint.luminance() > 0.62f) Color.Black.copy(alpha = 0.88f) else Color.White
    val pillAlpha = (revealProgress * 1.4f).coerceIn(0f, 1f)
    val pillScale = 0.84f + 0.16f * revealProgress
    Box(
        modifier = Modifier
            .width(width)
            .height(42.dp)
            .graphicsLayer {
                alpha = pillAlpha
                scaleX = pillScale
                scaleY = pillScale
            }
            .clip(Capsule())
            .background(action.tint)
            .clickable(onClick = onInvoke),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                action.icon?.invoke()
                Text(
                    text = action.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = fg,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Right-side sliding property inspector panel aligned with SwiftUI `.inspector(isPresented:)`.
 * Reuses [LiquidGlassSurface] and [LiquidIconButton].
 */
@Composable
fun LiquidInspector(
    isPresented: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Inspector",
    width: Dp = 264.dp,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null,
    titleContent: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current

    AnimatedVisibility(
        visible = isPresented,
        enter = expandHorizontally(
            animationSpec = spring(dampingRatio = 0.86f, stiffness = 360f),
            expandFrom = Alignment.Start
        ) + fadeIn(spring(stiffness = 380f)),
        exit = shrinkHorizontally(
            animationSpec = spring(dampingRatio = 0.92f, stiffness = 440f),
            shrinkTowards = Alignment.Start
        ) + fadeOut(spring(stiffness = 440f)),
        modifier = modifier
    ) {
        LiquidGlassSurface(
            modifier = Modifier.width(width),
            backdrop = backdrop,
            shape = RoundedRectangle(26.dp),
            style = surfaceStyle ?: LiquidGlassDefaults.frosted(isDark = isDark),
            contentColor = scheme.onGlass,
            accessibility = accessibility,
            contentAlignment = Alignment.TopStart,
            isolateBackdrop = true
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (titleContent != null) {
                        titleContent()
                    } else {
                        Text(
                            text = title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = scheme.onGlass
                        )
                    }
                    LiquidIconButton(
                        onClick = onDismissRequest,
                        style = if (surfaceStyle?.variant == LiquidGlassVariant.Solid) {
                            LiquidButtonStyle.Solid
                        } else {
                            LiquidButtonStyle.Glass
                        },
                        size = 30.dp
                    ) {
                        LiquidGlyphClose(size = 14.dp)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(scheme.onGlassSecondary.copy(alpha = 0.16f))
                )
                content()
            }
        }
    }
}

/**
 * Column specification for [LiquidTable], aligned with SwiftUI `TableColumn`.
 */
@Immutable
data class LiquidTableColumn<T>(
    val title: String,
    val weight: Float = 1f,
    val alignment: Alignment = Alignment.CenterStart,
    val sortKey: ((T) -> Comparable<*>)? = null,
    val cell: @Composable RowScope.(T) -> Unit
)

/**
 * Sortable multi-column data table aligned with SwiftUI `Table`.
 * Uses full-bleed zero-padding row selection highlights inside a clipped rounded [LiquidGlassSurface].
 */
@Composable
fun <T> LiquidTable(
    rows: List<T>,
    columns: List<LiquidTableColumn<T>>,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    onRowClick: ((index: Int, item: T) -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null
) {
    LiquidTableImpl(
        rows = rows,
        columns = columns,
        selectedIndices = selectedIndex?.let { setOf(it) } ?: emptySet(),
        onRowClick = onRowClick,
        modifier = modifier,
        backdrop = backdrop,
        surfaceStyle = surfaceStyle
    )
}

/**
 * Multi-selection overload of [LiquidTable] aligned with SwiftUI `Table(selection: Set<ID>)`.
 * Tapping a row toggles its original index in [selectedIndices] and emits the updated set via [onSelectionChange].
 */
@Composable
fun <T> LiquidTable(
    rows: List<T>,
    columns: List<LiquidTableColumn<T>>,
    selectedIndices: Set<Int>,
    onSelectionChange: (Set<Int>) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null
) {
    LiquidTableImpl(
        rows = rows,
        columns = columns,
        selectedIndices = selectedIndices,
        onRowClick = { index, _ ->
            val next = if (index in selectedIndices) selectedIndices - index else selectedIndices + index
            onSelectionChange(next)
        },
        modifier = modifier,
        backdrop = backdrop,
        surfaceStyle = surfaceStyle
    )
}

@Composable
private fun <T> LiquidTableImpl(
    rows: List<T>,
    columns: List<LiquidTableColumn<T>>,
    selectedIndices: Set<Int>,
    onRowClick: ((index: Int, item: T) -> Unit)?,
    modifier: Modifier,
    backdrop: Backdrop,
    surfaceStyle: LiquidGlassStyle?
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val dividerColor = if (!isDark) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.12f)
    val selectedRowBg = if (!isDark) scheme.accent.copy(alpha = 0.12f) else scheme.accent.copy(alpha = 0.22f)

    var sortColIndex by remember { mutableStateOf<Int?>(null) }
    var sortAscending by remember { mutableStateOf(true) }

    val sortedEntries = remember(rows, columns, sortColIndex, sortAscending) {
        val indexed = rows.mapIndexed { idx, item -> idx to item }
        val keyFn = sortColIndex?.let { columns.getOrNull(it)?.sortKey }
        if (keyFn == null) {
            indexed
        } else {
            val sorted = indexed.sortedWith { a, b ->
                @Suppress("UNCHECKED_CAST")
                val ka = keyFn(a.second) as Comparable<Any>
                @Suppress("UNCHECKED_CAST")
                val kb = keyFn(b.second) as Comparable<Any>
                ka.compareTo(kb)
            }
            if (sortAscending) sorted else sorted.reversed()
        }
    }

    val shape = RoundedRectangle(22.dp)
    LiquidGlassSurface(
        modifier = modifier.fillMaxWidth().clip(shape),
        backdrop = backdrop,
        shape = shape,
        style = surfaceStyle ?: LiquidGlassDefaults.solid(isDark = isDark),
        contentColor = scheme.onGlass,
        accessibility = accessibility,
        contentAlignment = Alignment.TopStart,
        isolateBackdrop = true
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (!isDark) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.06f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                columns.forEachIndexed { colIdx, col ->
                    val sortable = col.sortKey != null
                    val isSorted = sortColIndex == colIdx
                    Box(
                        modifier = Modifier
                            .weight(col.weight)
                            .then(
                                if (sortable) {
                                    Modifier.clickable {
                                        haptics.perform(LiquidHapticSource.ListRow, LiquidSensoryFeedback.Selection)
                                        if (sortColIndex == colIdx) {
                                            sortAscending = !sortAscending
                                        } else {
                                            sortColIndex = colIdx
                                            sortAscending = true
                                        }
                                    }
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = col.alignment
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = col.title.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSorted) scheme.accent else scheme.onGlassSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isSorted) {
                                if (sortAscending) {
                                    LiquidGlyphArrowUp(size = 12.dp, tint = scheme.accent)
                                } else {
                                    LiquidGlyphArrowDown(size = 12.dp, tint = scheme.accent)
                                }
                            }
                        }
                    }
                }
            }

            // Data rows with 0-padding full-bleed highlights
            sortedEntries.forEachIndexed { displayIdx, (origIdx, item) ->
                if (displayIdx > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.5.dp)
                            .background(dividerColor)
                    )
                }
                val isSelected = origIdx in selectedIndices
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isSelected) selectedRowBg else Color.Transparent, RectangleShape)
                        .then(
                            if (onRowClick != null) {
                                Modifier.clickable {
                                    haptics.perform(LiquidHapticSource.ListRow, LiquidSensoryFeedback.Selection)
                                    onRowClick(origIdx, item)
                                }
                            } else {
                                Modifier
                            }
                        )
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    columns.forEach { col ->
                        Box(
                            modifier = Modifier.weight(col.weight),
                            contentAlignment = col.alignment
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                content = { col.cell(this, item) }
                            )
                        }
                    }
                }
            }
        }
    }
}
