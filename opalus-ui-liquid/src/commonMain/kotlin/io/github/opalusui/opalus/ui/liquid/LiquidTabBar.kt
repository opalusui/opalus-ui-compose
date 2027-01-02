package io.github.opalusui.opalus.ui.liquid

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidRenderQuality
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.kyant.backdrop.Backdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.shapes.Capsule
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController
import io.github.opalusui.opalus.ui.liquid.foundation.liquidSmoothScale
import kotlin.math.roundToInt

internal val LocalLiquidTabBarIsSegmentedControl = androidx.compose.runtime.staticCompositionLocalOf { false }

/**
 * iOS HIG 规范：顶级流体导航栏组件 (LiquidTabBar)
 */
/**
 * Value-bound overload of [LiquidTabBar] aligned with SwiftUI `TabView(selection: Binding<T>)`.
 */
@Composable
fun <T> LiquidTabBar(
    items: List<T>,
    selectedItem: T,
    onItemSelected: (T) -> Unit,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    solidSurface: Boolean = false,
    colors: LiquidTabBarColors = LiquidTabBarDefaults.colors(
        isDark = LiquidTheme.isDark, activeItemColor = LiquidTheme.colorScheme.accent
    ),
    dimensions: LiquidTabBarDimensions = LiquidTabBarDefaults.dimensions(),
    optics: LiquidTabBarOptics = LiquidTabBarDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidTabBarPhysics = LiquidTabBarDefaults.physics(),
    events: LiquidTabBarEvents = LiquidTabBarDefaults.events(),
    shapes: LiquidTabBarShapes = LiquidTabBarDefaults.shapes(),
    inactiveItem: @Composable (item: T) -> Unit,
    activeItem: @Composable (item: T) -> Unit = inactiveItem,
    barShape: Shape = shapes.barShape,
    indicatorShape: Shape = Capsule(),
    inactiveIndicatorShape: Shape = if (barShape != shapes.barShape || indicatorShape !is Capsule) indicatorShape else shapes.inactiveIndicatorShape,
    activeIndicatorShape: Shape = if (barShape != shapes.barShape || indicatorShape !is Capsule) indicatorShape else shapes.activeIndicatorShape
) {
    if (items.isEmpty()) return
    val resolvedIndex = items.indexOf(selectedItem).coerceAtLeast(0)
    LiquidTabBar(
        items = items,
        selectedTabIndex = { resolvedIndex },
        onTabSelected = { _, item -> onItemSelected(item) },
        backdrop = backdrop,
        modifier = modifier,
        enabled = enabled,
        solidSurface = solidSurface,
        colors = colors,
        dimensions = dimensions,
        optics = optics,
        physics = physics,
        events = events,
        shapes = shapes,
        inactiveItem = { _, item -> inactiveItem(item) },
        activeItem = { _, item -> activeItem(item) },
        barShape = barShape,
        indicatorShape = indicatorShape,
        inactiveIndicatorShape = inactiveIndicatorShape,
        activeIndicatorShape = activeIndicatorShape
    )
}

@Composable
fun <T> LiquidTabBar(
    items: List<T>,
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int, item: T) -> Unit,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    solidSurface: Boolean = false,
    colors: LiquidTabBarColors = LiquidTabBarDefaults.colors(
        isDark = LiquidTheme.isDark, activeItemColor = LiquidTheme.colorScheme.accent
    ),
    dimensions: LiquidTabBarDimensions = LiquidTabBarDefaults.dimensions(),
    optics: LiquidTabBarOptics = LiquidTabBarDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidTabBarPhysics = LiquidTabBarDefaults.physics(),
    events: LiquidTabBarEvents = LiquidTabBarDefaults.events(),
    shapes: LiquidTabBarShapes = LiquidTabBarDefaults.shapes(),
    state: LiquidTabBarState = rememberLiquidTabBarState(selectedTabIndex, items.size, physics, events),
    inactiveItem: @Composable (index: Int, item: T) -> Unit,
    activeItem: @Composable (index: Int, item: T) -> Unit = inactiveItem,
    barShape: Shape = shapes.barShape,
    indicatorShape: Shape = Capsule(),
    inactiveIndicatorShape: Shape = if (barShape != shapes.barShape || indicatorShape !is Capsule) indicatorShape else shapes.inactiveIndicatorShape,
    activeIndicatorShape: Shape = if (barShape != shapes.barShape || indicatorShape !is Capsule) indicatorShape else shapes.activeIndicatorShape
) {
    if (items.isEmpty()) return

    val accessibility = LocalLiquidAccessibility.current
    val quality = LocalLiquidRenderQuality.current
    val useSolid = solidSurface || accessibility.reduceTransparency || !quality.usesBackdrop
    val simpleIndicator = useSolid || quality == LiquidRenderQuality.Frosted
    val haptics = LocalLiquidHapticsController.current
    val isSegmented = LocalLiquidTabBarIsSegmentedControl.current
    val crossSource = if (isSegmented) LiquidHapticSource.SegmentedControl else LiquidHapticSource.TabBarCross
    val commitSource = if (isSegmented) LiquidHapticSource.SegmentedControl else LiquidHapticSource.TabBarCommit
    val bridgedEvents = remember(events, haptics, crossSource, commitSource) {
        events.copy(
            onDropletActivated = { index ->
                haptics.prepare(crossSource, LiquidSensoryFeedback.Selection)
                events.onDropletActivated?.invoke(index)
            },
            onTabCrossed = { from, to ->
                haptics.perform(crossSource, LiquidSensoryFeedback.Selection)
                events.onTabCrossed?.invoke(from, to)
            },
            onBoundaryReached = { edge ->
                haptics.perform(commitSource, LiquidSensoryFeedback.Impact)
                events.onBoundaryReached?.invoke(edge)
            },
            onMaxOverhangReached = { edge ->
                haptics.perform(commitSource, LiquidSensoryFeedback.Impact)
                events.onMaxOverhangReached?.invoke(edge)
            },
            onDropletDeactivated = { finalIndex ->
                haptics.perform(commitSource, LiquidSensoryFeedback.Impact)
                events.onDropletDeactivated?.invoke(finalIndex)
            }
        )
    }

    SideEffect {
        state.updatePhysics(physics)
        state.updateEvents(bridgedEvents)
    }

    LaunchedEffect(state) {
        state.prewarm()
    }

    val dockBackdrop = if (!simpleIndicator) rememberLayerBackdrop() else null
    val activeButtonsBackdrop = if (!simpleIndicator) rememberLayerBackdrop() else null
    val metaballConfigState = remember { mutableStateOf<LiquidMetaballTargetConfig?>(null) }

    BoxWithConstraints(
        modifier = modifier
            .height(dimensions.containerHeight)
            .alpha(if (enabled) 1f else 0.45f),
        contentAlignment = Alignment.CenterStart
    ) {
        val density = LocalDensity.current
        val padHorizontalPx = with(density) { dimensions.horizontalPadding.toPx() }
        val maxOverhangPx = with(density) { physics.maxOverhang.toPx() }
        val overhangCushionPx = with(density) { physics.overhangCushion.toPx() }
        val tabWidth = with(density) {
            (constraints.maxWidth.toFloat() - padHorizontalPx * 2f) / items.size
        }

        // Padding rounds each edge to whole pixels. Keep pointer math fractional,
        // but remeasure only when the visible pixel dimensions change.
        val contentWidth = (constraints.maxWidth - 2 * padHorizontalPx.roundToInt()).coerceAtLeast(0)
        val slotWidth = contentWidth.toFloat() / items.size
        val pixelSize = remember(state, density, dimensions, slotWidth) {
            derivedStateOf { density.indicatorSize(dimensions, slotWidth, state.visualPressProgress) }
        }

        SideEffect {
            state.updateOverhangBounds(tabWidth, maxOverhangPx, overhangCushionPx)
        }

        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr

        // 统一手势处理与图层容器
        DisableSelection {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensions.containerHeight)
                    .pointerInput(enabled, tabWidth, items.size, isLtr, state, maxOverhangPx, overhangCushionPx) {
                        if (!enabled || tabWidth <= 0f) return@pointerInput
                        val totalW = constraints.maxWidth.toFloat()

                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()

                            val downX = down.position.x
                            var lastX = downX

                            // 1. 按下瞬间：水滴立即激活，水滴几何中心立刻精准对齐鼠标 X 坐标
                            state.onPointerDown(downX, totalW, tabWidth, padHorizontalPx, isLtr, maxOverhangPx, overhangCushionPx)

                            try {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (change == null || !change.pressed) {
                                        break
                                    }
                                    change.consume()
                                    val currentX = change.position.x
                                    lastX = currentX

                                    // 2. 持续追踪：水滴几何中心跟随光标，左右边缘允许带弹性限度拉出
                                    state.onPointerMove(currentX, totalW, tabWidth, padHorizontalPx, isLtr, maxOverhangPx, overhangCushionPx)
                                }
                            } finally {
                                // 3. 鼠标松开或手势中断：依据手指/鼠标光标最后停留的区域决定目标槽位并触发回调，保证吸附
                                state.onPointerUp(
                                    lastX = lastX,
                                    totalWidth = totalW,
                                    tabWidth = tabWidth,
                                    padHorizontalPx = padHorizontalPx,
                                    isLtr = isLtr,
                                    onTabSelected = { targetIndex ->
                                        onTabSelected(targetIndex, items[targetIndex])
                                    }
                                )
                            }
                        }
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                // Glass visual layer group (platter + droplet lens) scales in its own graphicsLayer
                // so the top labels/icons Row stays outside any scaled parent.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = state.scaleX
                            scaleY = state.scaleY
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                // 1. 底层：全局唯一实体底盘胶囊 (录制为 dockBackdrop) + 非激活态按钮 (反向几何遮罩剔除水滴覆盖区)
                LiquidTabBarPlatter(
                    dockBackdrop = dockBackdrop,
                    backdrop = backdrop,
                    items = items,
                    colors = colors,
                    dimensions = dimensions,
                    optics = optics,
                    physics = physics,
                    state = state,
                    tabWidth = tabWidth,
                    isLtr = isLtr,
                    barShape = barShape,
                    inactiveIndicatorShape = inactiveIndicatorShape,
                    activeIndicatorShape = activeIndicatorShape,
                    metaballConfigState = metaballConfigState,
                    simpleIndicator = simpleIndicator,
                    useSolid = useSolid,
                    inactiveItem = inactiveItem
                )

                // 2. 高亮离屏捕获层：激活态图标与文字 (仅玻璃模式下录制进 activeButtonsBackdrop 供水滴透镜折射)
                if (activeButtonsBackdrop != null) {
                    LiquidTabBarHighlightLayer(
                        activeButtonsBackdrop = activeButtonsBackdrop,
                        items = items,
                        colors = colors,
                        dimensions = dimensions,
                        physics = physics,
                        state = state,
                        activeItem = activeItem
                    )
                }

                // 3. 顶层：3D 物理流体水滴透镜 (采样背景 + 实体底盘 + activeButtonsBackdrop，实现真实文字折射与放大)
                LiquidSelectionIndicator(
                    modifier = Modifier.align(AbsoluteAlignment.CenterLeft),
                    backdrop = backdrop,
                    dockBackdrop = dockBackdrop ?: emptyBackdrop(),
                    activeButtonsBackdrop = activeButtonsBackdrop ?: emptyBackdrop(),
                    colors = colors,
                    dimensions = dimensions,
                    optics = optics,
                    physics = physics,
                    state = state,
                    tabWidth = tabWidth,
                    tabsCount = items.size,
                    pixelSize = pixelSize,
                    isLtr = isLtr,
                    inactiveIndicatorShape = inactiveIndicatorShape,
                    activeIndicatorShape = activeIndicatorShape,
                    metaballGlassBackdrop = metaballConfigState.value?.takeIf { it.enabled }?.state?.hostGlassBackdrop,
                    useSolid = simpleIndicator
                )
                }

                if (simpleIndicator) {
                    // The glass lens samples the active layer directly. Without a lens, clip
                    // the same two slots in draw space instead of waiting for pointer-up.
                    val mask = remember { Path() }
                    val transform = remember { Matrix() }
                    Box(
                        Modifier.height(dimensions.platterHeight).fillMaxWidth()
                            // The release spring crosses 1x several times. Keep the same
                            // glyph hinting on both sides of each crossing, including rest.
                            .liquidSmoothScale(
                                scaleX = { state.scaleX },
                                scaleY = { state.scaleY },
                                alwaysRaster = true
                            )
                            .padding(horizontal = dimensions.horizontalPadding)
                            .drawWithContent {
                                val slot = size.width / items.size
                                val (w, h) = pixelSize.value
                                val position = if (isLtr) state.animatedValue else items.lastIndex - state.animatedValue
                                val offset = ((slot.roundToInt() - w) / 2f).roundToInt()
                                val centerX = position * tabWidth + offset + w / 2f
                                val scale = state.simpleIndicatorScale(physics)
                                mask.reset()
                                mask.addOutline(inactiveIndicatorShape.createOutline(Size(w.toFloat(), h.toFloat()), layoutDirection, this))
                                transform.reset()
                                transform.translate(centerX - w * scale.scaleX / 2f, (size.height - h * scale.scaleY) / 2f)
                                transform.scale(scale.scaleX, scale.scaleY)
                                mask.transform(transform)
                                drawContent()
                            }
                    ) {
                        repeat(2) { layer ->
                            val active = layer == 1
                            val clip = if (active) ClipOp.Intersect else ClipOp.Difference
                            val itemContent = if (active) activeItem else inactiveItem
                            val color = if (active) colors.activeItemColor else colors.inactiveItemColor
                            Row(
                                modifier = Modifier.fillMaxSize()
                                    .then(if (active) Modifier.clearAndSetSemantics {} else Modifier)
                                    .drawWithContent { clipPath(mask, clip) { this@drawWithContent.drawContent() } },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CompositionLocalProvider(LocalContentColor provides color) {
                                    items.forEachIndexed { index, item ->
                                        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                                            itemContent(index, item)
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

/**
 * 针对预定义数据模型 `LiquidTabBarItem` 的便捷重载
 */
@Composable
fun LiquidTabBar(
    items: List<LiquidTabBarItem>,
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int) -> Unit,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    modifier: Modifier = Modifier,
    colors: LiquidTabBarColors = LiquidTabBarDefaults.colors(
        isDark = LiquidTheme.isDark, activeItemColor = LiquidTheme.colorScheme.accent
    ),
    dimensions: LiquidTabBarDimensions = LiquidTabBarDefaults.dimensions(),
    optics: LiquidTabBarOptics = LiquidTabBarDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidTabBarPhysics = LiquidTabBarDefaults.physics(),
    events: LiquidTabBarEvents = LiquidTabBarDefaults.events(),
    state: LiquidTabBarState = rememberLiquidTabBarState(selectedTabIndex, items.size, physics, events),
    barShape: Shape = Capsule(),
    indicatorShape: Shape = Capsule(),
    inactiveIndicatorShape: Shape = indicatorShape,
    activeIndicatorShape: Shape = indicatorShape
) {
    LiquidTabBar(
        items = items,
        selectedTabIndex = selectedTabIndex,
        onTabSelected = { index, _ -> onTabSelected(index) },
        backdrop = backdrop,
        modifier = modifier,
        colors = colors,
        dimensions = dimensions,
        optics = optics,
        physics = physics,
        events = events,
        state = state,
        barShape = barShape,
        indicatorShape = indicatorShape,
        inactiveIndicatorShape = inactiveIndicatorShape,
        activeIndicatorShape = activeIndicatorShape,
        inactiveItem = { _, item -> item.inactive() },
        activeItem = { _, item -> item.active() }
    )
}
