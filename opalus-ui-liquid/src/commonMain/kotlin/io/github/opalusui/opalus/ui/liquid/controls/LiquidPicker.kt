package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController
import io.github.opalusui.opalus.ui.surface.SurfaceController
import kotlinx.coroutines.flow.first
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow

/**
 * Visual presentation style for [LiquidPicker], aligned with SwiftUI `PickerStyle`.
 */
enum class LiquidPickerStyle {
    /** Compact glass pill or form row that opens a Liquid Glass dropdown menu with checkmarks. */
    Menu,

    /** Classic iOS cylindrical 3D wheel picker with a central Liquid Glass selection lens. */
    Wheel,

    /** Horizontal segmented pill bar powered directly by [LiquidSegmentedControl]. */
    Segmented
}

/**
 * iOS 26/27 Liquid Glass picker aligned with SwiftUI `Picker` + `.pickerStyle(.menu / .wheel / .segmented)`.
 */
/**
 * Value-bound overload of [LiquidPicker] aligned with SwiftUI `Picker(selection: Binding<T>)`.
 */
@Composable
fun <T> LiquidPicker(
    items: List<T>,
    selectedItem: T,
    onSelectedItemChange: (T) -> Unit,
    itemLabel: (T) -> String = { it.toString() },
    modifier: Modifier = Modifier,
    style: LiquidPickerStyle = LiquidPickerStyle.Menu,
    label: String? = null,
    enabled: Boolean = true,
    wheelVisibleCount: Int = 5,
    wheelItemHeight: Dp = 36.dp,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null
) {
    if (items.isEmpty()) return
    val resolvedIndex = items.indexOf(selectedItem).coerceAtLeast(0)
    LiquidPicker(
        items = items,
        selectedIndex = resolvedIndex,
        onSelectedIndexChange = { _, item -> onSelectedItemChange(item) },
        itemLabel = itemLabel,
        modifier = modifier,
        style = style,
        label = label,
        enabled = enabled,
        wheelVisibleCount = wheelVisibleCount,
        wheelItemHeight = wheelItemHeight,
        backdrop = backdrop,
        surfaceStyle = surfaceStyle
    )
}

@Composable
fun <T> LiquidPicker(
    items: List<T>,
    selectedIndex: Int,
    onSelectedIndexChange: (index: Int, item: T) -> Unit,
    itemLabel: (T) -> String = { it.toString() },
    modifier: Modifier = Modifier,
    style: LiquidPickerStyle = LiquidPickerStyle.Menu,
    label: String? = null,
    enabled: Boolean = true,
    wheelVisibleCount: Int = 5,
    wheelItemHeight: Dp = 36.dp,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null
) {
    if (items.isEmpty()) return
    val safeIndex = selectedIndex.coerceIn(0, items.lastIndex)

    when (style) {
        LiquidPickerStyle.Segmented -> {
            LiquidSegmentedControl(
                items = items.map(itemLabel),
                selectedIndex = safeIndex,
                onSelectedIndexChange = { idx -> onSelectedIndexChange(idx, items[idx]) },
                modifier = modifier,
                enabled = enabled,
                backdrop = backdrop
            )
        }

        LiquidPickerStyle.Menu -> {
            LiquidMenuPicker(
                items = items,
                selectedIndex = safeIndex,
                onSelectedIndexChange = onSelectedIndexChange,
                itemLabel = itemLabel,
                modifier = modifier,
                label = label,
                enabled = enabled,
                backdrop = backdrop,
                surfaceStyle = surfaceStyle
            )
        }

        LiquidPickerStyle.Wheel -> {
            LiquidWheelPicker(
                items = items,
                selectedIndex = safeIndex,
                onSelectedIndexChange = onSelectedIndexChange,
                itemLabel = itemLabel,
                modifier = modifier,
                enabled = enabled,
                visibleCount = wheelVisibleCount.coerceIn(3, 7),
                itemHeight = wheelItemHeight,
                backdrop = backdrop,
                surfaceStyle = surfaceStyle
            )
        }
    }
}

@Composable
private fun <T> LiquidMenuPicker(
    items: List<T>,
    selectedIndex: Int,
    onSelectedIndexChange: (index: Int, item: T) -> Unit,
    itemLabel: (T) -> String,
    modifier: Modifier,
    label: String?,
    enabled: Boolean,
    backdrop: Backdrop,
    surfaceStyle: LiquidGlassStyle?
) {
    var expanded by remember { mutableStateOf(false) }
    val scheme = LocalLiquidColorScheme.current
    val currentText = itemLabel(items[selectedIndex])

    val menuItems = remember(items, selectedIndex) {
        items.mapIndexed { idx, item ->
            LiquidMenuItem(
                title = itemLabel(item),
                selected = idx == selectedIndex,
                onClick = { onSelectedIndexChange(idx, item) }
            )
        }
    }

    Row(
        modifier = modifier.alpha(if (enabled) 1f else 0.45f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (label != null) {
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = scheme.onGlass,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 12.dp)
            )
        }
        LiquidMenu(
            expanded = expanded && enabled,
            onExpandedChange = { if (enabled) expanded = it },
            items = menuItems,
            backdrop = backdrop,
            surfaceStyle = surfaceStyle,
            triggerStyle = LiquidButtonStyle.Glass,
            triggerSize = LiquidButtonSize.Small,
            morphFromTrigger = false
        ) {
            Text(
                text = currentText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.width(2.dp))
            LiquidGlyphUnfoldMore(size = 15.dp)
        }
    }
}

@Composable
internal fun <T> LiquidWheelColumn(
    items: List<T>,
    selectedIndex: Int,
    onSelectedIndexChange: (index: Int, item: T) -> Unit,
    itemLabel: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    visibleCount: Int = 5,
    itemHeight: Dp = 36.dp
) {
    val scheme = LocalLiquidColorScheme.current
    val haptics = LocalLiquidHapticsController.current
    val density = LocalDensity.current
    val safeSelected = selectedIndex.coerceIn(0, items.lastIndex.coerceAtLeast(0))
    val currentSelectedIndex by rememberUpdatedState(safeSelected)
    val currentOnSelectedIndexChange by rememberUpdatedState(onSelectedIndexChange)

    val itemHeightPx = with(density) { itemHeight.roundToPx().coerceAtLeast(1) }
    val exactItemHeight = with(density) { itemHeightPx.toDp() }
    val oddVisible = if (visibleCount % 2 == 0) visibleCount + 1 else visibleCount
    val halfVisible = oddVisible / 2
    val exactPadding = with(density) { (itemHeightPx * halfVisible).toDp() }
    val totalHeight = with(density) { (itemHeightPx * oddVisible).toDp() }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeSelected)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    var isProgrammaticScroll by remember { mutableStateOf(false) }
    var isPointerDragging by remember { mutableStateOf(false) }
    var snapRequestId by remember { mutableIntStateOf(0) }
    var lastHapticIndex by remember { mutableIntStateOf(safeSelected) }

    val centeredIndex by remember(items.size) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
            layoutInfo.visibleItemsInfo
                .minByOrNull { abs((it.offset + it.size / 2f) - viewportCenter) }
                ?.index
                ?.coerceIn(0, items.lastIndex.coerceAtLeast(0))
                ?: currentSelectedIndex
        }
    }

    LaunchedEffect(listState.isScrollInProgress) {
        if (enabled && listState.isScrollInProgress && !isProgrammaticScroll) {
            haptics.prepare(LiquidHapticSource.PickerWheel, LiquidSensoryFeedback.Selection)
        }
    }

    LaunchedEffect(centeredIndex) {
        val isUserScrolling = (listState.isScrollInProgress || isPointerDragging) && !isProgrammaticScroll
        if (enabled && items.isNotEmpty() && isUserScrolling) {
            if (centeredIndex != lastHapticIndex) {
                lastHapticIndex = centeredIndex
                haptics.perform(LiquidHapticSource.PickerWheel, LiquidSensoryFeedback.Selection)
            }
            if (centeredIndex != currentSelectedIndex) {
                currentOnSelectedIndexChange(centeredIndex, items[centeredIndex])
            }
        }
    }

    LaunchedEffect(safeSelected, items.size, snapRequestId) {
        if (items.isEmpty()) return@LaunchedEffect
        if (isPointerDragging || (listState.isScrollInProgress && !isProgrammaticScroll)) {
            snapshotFlow { isPointerDragging || (listState.isScrollInProgress && !isProgrammaticScroll) }
                .first { !it }
        }
        val needsAlign = listState.firstVisibleItemIndex != safeSelected ||
            listState.firstVisibleItemScrollOffset != 0
        if (!needsAlign) {
            lastHapticIndex = safeSelected
            return@LaunchedEffect
        }
        isProgrammaticScroll = true
        try {
            val distance = abs(listState.firstVisibleItemIndex - safeSelected)
            if (distance > oddVisible * 2) {
                val jumpIndex = if (safeSelected > listState.firstVisibleItemIndex) {
                    (safeSelected - oddVisible).coerceAtLeast(0)
                } else {
                    (safeSelected + oddVisible).coerceAtMost(items.lastIndex)
                }
                listState.scrollToItem(jumpIndex, 0)
            }
            listState.animateScrollToItem(safeSelected, 0)
            if (listState.firstVisibleItemIndex != safeSelected || listState.firstVisibleItemScrollOffset != 0) {
                listState.scrollToItem(safeSelected, 0)
            }
            lastHapticIndex = safeSelected
        } finally {
            isProgrammaticScroll = false
        }
    }

    LazyColumn(
        state = listState,
        flingBehavior = flingBehavior,
        userScrollEnabled = enabled,
        contentPadding = PaddingValues(vertical = exactPadding),
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
            .pointerInput(enabled, items.size) {
                if (!enabled || items.isEmpty()) return@pointerInput
                detectVerticalDragGestures(
                    onDragStart = {
                        isPointerDragging = true
                        haptics.prepare(LiquidHapticSource.PickerWheel, LiquidSensoryFeedback.Selection)
                    },
                    onDragEnd = {
                        isPointerDragging = false
                        val target = centeredIndex.coerceIn(0, items.lastIndex)
                        if (target != currentSelectedIndex) {
                            if (target != lastHapticIndex) {
                                lastHapticIndex = target
                                haptics.perform(LiquidHapticSource.PickerWheel, LiquidSensoryFeedback.Selection)
                            }
                            currentOnSelectedIndexChange(target, items[target])
                        }
                        snapRequestId++
                    },
                    onDragCancel = {
                        isPointerDragging = false
                        snapRequestId++
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        listState.dispatchRawDelta(-dragAmount)
                    }
                )
            }
    ) {
        items(items.size) { idx ->
            val isCenter = idx == centeredIndex

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(exactItemHeight)
                    .clickable(
                        enabled = enabled,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        lastHapticIndex = idx
                        haptics.perform(LiquidHapticSource.PickerWheel, LiquidSensoryFeedback.Selection)
                        currentOnSelectedIndexChange(idx, items[idx])
                        snapRequestId++
                    }
                    .graphicsLayer {
                        val layoutInfo = listState.layoutInfo
                        val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == idx }
                        val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2f
                        val itemCenter = if (itemInfo != null) {
                            itemInfo.offset + itemInfo.size / 2f
                        } else {
                            viewportCenter + (idx - centeredIndex) * size.height
                        }
                        val itemH = (itemInfo?.size?.toFloat() ?: size.height).coerceAtLeast(1f)
                        val rawRel = ((itemCenter - viewportCenter) / itemH).coerceIn(
                            -(halfVisible + 0.5f),
                            halfVisible + 0.5f
                        )
                        val rel = if (abs(rawRel) < 0.01f) 0f else rawRel
                        val absRel = abs(rel)
                        val angleDeg = if (rel == 0f) 0f else (-rel * 22f).coerceIn(-68f, 68f)
                        val angleRad = (abs(angleDeg) * PI / 180.0).toFloat()
                        rotationX = angleDeg
                        cameraDistance = 10f * this.density
                        scaleX = (1f - absRel * 0.045f).coerceIn(0.84f, 1f)
                        scaleY = cos(angleRad).coerceIn(0.45f, 1f)
                        alpha = (1f - (absRel / (halfVisible + 0.35f)).pow(1.4f) * 0.82f).coerceIn(0.16f, 1f)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = itemLabel(items[idx]),
                    fontSize = 18.sp,
                    fontWeight = if (isCenter) FontWeight.Medium else FontWeight.Normal,
                    color = if (isCenter) scheme.onGlass else scheme.onGlassSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Trigger-free, container-free 3D wheel picker drum with a translucent capsule selection band.
 *
 * Embed directly inside [LiquidPopover], `SurfaceController.showLiquidPopover`, or sheets without
 * introducing a double glass container.
 */
@Composable
fun <T> LiquidWheelPickerContent(
    items: List<T>,
    selectedIndex: Int,
    onSelectedIndexChange: (index: Int, item: T) -> Unit,
    itemLabel: (T) -> String = { it.toString() },
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    visibleCount: Int = 5,
    itemHeight: Dp = 36.dp
) {
    val isDark = LiquidTheme.isDark
    val accessibility = LocalLiquidAccessibility.current
    val density = LocalDensity.current
    val safeVisible = visibleCount.coerceIn(3, 7)
    val itemHeightPx = with(density) { itemHeight.roundToPx().coerceAtLeast(1) }
    val exactItemHeight = with(density) { itemHeightPx.toDp() }
    val oddVisible = if (safeVisible % 2 == 0) safeVisible + 1 else safeVisible
    val totalHeight = with(density) { (itemHeightPx * oddVisible).toDp() }

    val bandFill = if (!isDark) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.12f)
    val bandBorder = if (accessibility.increaseContrast) {
        if (!isDark) Color.Black else Color.White
    } else {
        Color.Transparent
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(totalHeight)
            .alpha(if (enabled) 1f else 0.45f),
        contentAlignment = Alignment.Center
    ) {
        // Clean borderless translucent capsule selection band matching iOS cylindrical drum wheel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(exactItemHeight)
                .background(bandFill, Capsule())
                .then(
                    if (accessibility.increaseContrast) {
                        Modifier.border(width = 1.dp, color = bandBorder, shape = Capsule())
                    } else {
                        Modifier
                    }
                )
        )

        LiquidWheelColumn(
            items = items,
            selectedIndex = selectedIndex,
            onSelectedIndexChange = onSelectedIndexChange,
            itemLabel = itemLabel,
            enabled = enabled,
            visibleCount = safeVisible,
            itemHeight = itemHeight
        )
    }
}

/**
 * Presents a standalone [LiquidPicker] popover directly through [SurfaceController],
 * suspending until an item is selected/confirmed or dismissed.
 */
suspend fun <T> SurfaceController.showLiquidPicker(
    items: List<T>,
    selectedIndex: Int = 0,
    itemLabel: (T) -> String = { it.toString() },
    anchor: LiquidPopoverAnchorState? = null,
    edge: LiquidPopoverEdge = LiquidPopoverEdge.Bottom,
    morphFromTrigger: Boolean = false,
    autoFlip: Boolean = true,
    horizontalAlignment: Alignment.Horizontal? = null,
    alignment: Alignment = Alignment.Center,
    popupOffset: DpOffset = DpOffset.Zero,
    style: LiquidPickerStyle = LiquidPickerStyle.Menu,
    wheelVisibleCount: Int = 5,
    wheelItemHeight: Dp = 36.dp,
    confirmTitle: String = "Done",
    confirmContent: (@Composable () -> Unit)? = null,
    isDark: Boolean? = null,
    colorScheme: LiquidColorScheme? = null,
    accessibility: LiquidAccessibility = LiquidAccessibility(),
    surfaceStyle: LiquidGlassStyle? = null,
    backdrop: Backdrop? = null
): Int? {
    if (items.isEmpty()) return null
    val safeInitial = selectedIndex.coerceIn(0, items.lastIndex)
    return if (style == LiquidPickerStyle.Wheel) {
        showLiquidPopover<Int>(
            anchor = anchor,
            edge = edge,
            morphFromTrigger = morphFromTrigger,
            autoFlip = autoFlip,
            horizontalAlignment = horizontalAlignment,
            alignment = alignment,
            popupOffset = popupOffset,
            minWidth = 224.dp,
            maxWidth = 260.dp,
            cornerRadius = 26.dp,
            contentPadding = PaddingValues(14.dp),
            isDark = isDark,
            colorScheme = colorScheme,
            accessibility = accessibility,
            surfaceStyle = surfaceStyle,
            backdrop = backdrop
        ) { dismiss ->
            var currentIndex by remember { mutableIntStateOf(safeInitial) }
            LiquidWheelPickerContent(
                items = items,
                selectedIndex = currentIndex,
                onSelectedIndexChange = { idx, _ -> currentIndex = idx },
                itemLabel = itemLabel,
                visibleCount = wheelVisibleCount.coerceIn(3, 7),
                itemHeight = wheelItemHeight
            )
            LiquidButton(
                onClick = { dismiss(currentIndex) },
                style = LiquidButtonStyle.GlassProminent,
                size = LiquidButtonSize.Small,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (confirmContent != null) {
                    confirmContent()
                } else {
                    Text(confirmTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    } else {
        showLiquidPopover<Int>(
            anchor = anchor,
            edge = edge,
            morphFromTrigger = morphFromTrigger,
            autoFlip = autoFlip,
            horizontalAlignment = horizontalAlignment,
            alignment = alignment,
            popupOffset = popupOffset,
            minWidth = 224.dp,
            maxWidth = 260.dp,
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(0.dp),
            isDark = isDark,
            colorScheme = colorScheme,
            accessibility = accessibility,
            surfaceStyle = surfaceStyle,
            backdrop = backdrop
        ) { dismiss ->
            LiquidMenuContent(
                items = items.mapIndexed { idx, item ->
                    LiquidMenuItem(itemLabel(item), selected = idx == safeInitial) {
                        dismiss(idx)
                    }
                },
                onDismissRequest = { dismiss(null) }
            )
        }
    }
}

@Composable
private fun <T> LiquidWheelPicker(
    items: List<T>,
    selectedIndex: Int,
    onSelectedIndexChange: (index: Int, item: T) -> Unit,
    itemLabel: (T) -> String,
    modifier: Modifier,
    enabled: Boolean,
    visibleCount: Int,
    itemHeight: Dp,
    backdrop: Backdrop,
    surfaceStyle: LiquidGlassStyle?
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val density = LocalDensity.current
    val itemHeightPx = with(density) { itemHeight.roundToPx().coerceAtLeast(1) }
    val oddVisible = if (visibleCount % 2 == 0) visibleCount + 1 else visibleCount
    val totalHeight = with(density) { (itemHeightPx * oddVisible).toDp() }
    val containerStyle = surfaceStyle ?: LiquidGlassDefaults.regular(isDark = isDark)

    LiquidGlassSurface(
        modifier = modifier
            .height(totalHeight)
            .alpha(if (enabled) 1f else 0.45f),
        backdrop = backdrop,
        shape = RoundedRectangle(20.dp),
        style = containerStyle,
        contentColor = scheme.onGlass,
        accessibility = accessibility,
        isolateBackdrop = true
    ) {
        LiquidWheelPickerContent(
            items = items,
            selectedIndex = selectedIndex,
            onSelectedIndexChange = onSelectedIndexChange,
            itemLabel = itemLabel,
            enabled = true,
            visibleCount = visibleCount,
            itemHeight = itemHeight
        )
    }
}
