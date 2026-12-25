package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import io.github.opalusui.opalus.ui.liquid.CurvedCapsule
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarDefaults
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarEvents
import io.github.opalusui.opalus.ui.liquid.LiquidTabBarPhysics
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballTargetConfig
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidGlassOpticsOverride
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.liquidGlassMetaballBridge
import io.github.opalusui.opalus.ui.liquid.rememberLiquidTabBarState
import io.github.opalusui.opalus.ui.liquid.supportsLiquidLens
import kotlin.math.abs
import kotlin.math.roundToInt

@Immutable
data class LiquidSegmentedControlColors(
    val containerColor: Color,
    val containerBorderColor: Color,
    val selectedPillColor: Color,
    val selectedActiveTint: Color,
    val selectedBorderColor: Color,
    val selectedContentColor: Color,
    val unselectedContentColor: Color
)

@Immutable
data class LiquidSegmentedControlDimensions(
    val containerHeight: Dp = 46.dp,
    val platterHeight: Dp = 36.dp,
    val indicatorIdleHeight: Dp = 30.dp,
    val indicatorActiveHeightScale: Float = 1.44f,
    val indicatorActiveWidthScale: Float = 1.0f,
    val horizontalPadding: Dp = 3.dp,
    val borderWidth: Dp = 0.5.dp,
    val indicatorBorderWidth: Dp = 0.5.dp
)

@Immutable
data class LiquidSegmentedControlOptics(
    val platterBlur: Dp = 4.dp,
    val platterRefractionHeight: Dp = 10.dp,
    val platterRefractionAmount: Dp = 6.dp,
    val platterHighlightAlpha: Float = 0.42f,
    val indicatorRefractionHeightMin: Dp = 5.dp,
    val indicatorRefractionHeightMax: Dp = 14.dp,
    val indicatorRefractionAmount: Dp = 12.dp,
    val indicatorHighlightAlpha: Float = 0.56f,
    val indicatorShadowRadius: Dp = 8.dp,
    val indicatorShadowOffsetY: Dp = 2.dp,
    val indicatorShadowAlpha: Float = 0.16f,
    val indicatorInnerShadowRadius: Dp = 0.dp,
    val indicatorInnerShadowAlpha: Float = 0f,
    val chromaticAberration: Boolean = true,
    val adaptiveLuminance: Boolean = true
)

@Immutable
data class LiquidSegmentedControlShapes(
    val containerShape: Shape = Capsule(),
    val indicatorShape: Shape = Capsule()
)

object LiquidSegmentedControlDefaults {

    @Composable
    fun colors(
        isDark: Boolean = LiquidTheme.isDark,
        containerColor: Color = if (!isDark) Color(0xFF767680).copy(alpha = 0.12f) else Color(0xFF767680).copy(alpha = 0.24f),
        containerBorderColor: Color = Color.Transparent,
        selectedPillColor: Color = if (!isDark) Color.White.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.22f),
        selectedActiveTint: Color = Color.White.copy(alpha = 0.06f),
        selectedBorderColor: Color = if (!isDark) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.22f),
        selectedContentColor: Color = if (!isDark) Color.Black else Color.White,
        unselectedContentColor: Color = if (!isDark) Color.Black.copy(alpha = 0.72f) else Color(0xFFEBEBF5).copy(alpha = 0.76f)
    ): LiquidSegmentedControlColors = LiquidSegmentedControlColors(
        containerColor = containerColor,
        containerBorderColor = containerBorderColor,
        selectedPillColor = selectedPillColor,
        selectedActiveTint = selectedActiveTint,
        selectedBorderColor = selectedBorderColor,
        selectedContentColor = selectedContentColor,
        unselectedContentColor = unselectedContentColor
    )

    fun dimensions(): LiquidSegmentedControlDimensions = LiquidSegmentedControlDimensions()

    fun optics(isDark: Boolean = false): LiquidSegmentedControlOptics = LiquidSegmentedControlOptics(
        platterHighlightAlpha = if (!isDark) 0.42f else 0.28f,
        indicatorShadowAlpha = if (!isDark) 0.20f else 0.36f,
        indicatorHighlightAlpha = if (!isDark) 0.68f else 0.56f
    )

    fun physics(): LiquidTabBarPhysics = LiquidTabBarDefaults.physics(
        maxOverhang = 8.dp,
        platterActiveScaleX = 1.02f,
        platterActiveScaleY = 1.02f,
        activeItemScale = 1.0f,
        itemActiveScale = 1.0f
    )

    fun shapes(
        containerShape: Shape = Capsule(),
        indicatorShape: Shape = Capsule()
    ): LiquidSegmentedControlShapes = LiquidSegmentedControlShapes(
        containerShape = containerShape,
        indicatorShape = indicatorShape
    )
}

/**
 * iOS 26/27 Liquid Glass segmented control with a crisp elevated resting pill rendered BEHIND
 * segment labels and a transparent optical refraction lens droplet when dragging across segments.
 * Supports `Modifier.liquidMetaball(...)` integration and full accessibility fallbacks.
 */
@Composable
fun <T> LiquidSegmentedControl(
    items: List<T>,
    selectedIndex: Int,
    onSelectedIndexChange: (index: Int, item: T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    solidSurface: Boolean = false,
    onSegmentCrossed: ((index: Int, item: T) -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidSegmentedControlColors = LiquidSegmentedControlDefaults.colors(),
    dimensions: LiquidSegmentedControlDimensions = LiquidSegmentedControlDefaults.dimensions(),
    optics: LiquidSegmentedControlOptics = LiquidSegmentedControlDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidTabBarPhysics = LiquidSegmentedControlDefaults.physics(),
    shapes: LiquidSegmentedControlShapes = LiquidSegmentedControlDefaults.shapes(),
    itemContent: @Composable (index: Int, item: T, selected: Boolean) -> Unit
) {
    if (items.isEmpty()) return
    val accessibility = LocalLiquidAccessibility.current
    val sensoryFeedback = LocalLiquidSensoryFeedback.current
    val safeSelectedIndex = selectedIndex.coerceIn(0, items.lastIndex)
    var lastCrossedIndex = remember { safeSelectedIndex }
    val segmentEvents = remember(items, sensoryFeedback, onSegmentCrossed) {
        LiquidTabBarEvents(
            onTabCrossed = { _, toIndex ->
                lastCrossedIndex = toIndex
                sensoryFeedback(LiquidSensoryFeedback.Selection)
                items.getOrNull(toIndex)?.let { onSegmentCrossed?.invoke(toIndex, it) }
            },
            onBoundaryReached = {
                sensoryFeedback(LiquidSensoryFeedback.Impact)
            }
        )
    }
    val state = rememberLiquidTabBarState(
        selectedTabIndex = { safeSelectedIndex },
        tabsCount = items.size,
        physics = physics,
        events = segmentEvents
    )

    SideEffect {
        state.updatePhysics(physics)
        state.updateEvents(segmentEvents)
    }

    LaunchedEffect(state) {
        state.prewarm()
    }

    val dockBackdrop = rememberLayerBackdrop()
    val activeButtonsBackdrop = rememberLayerBackdrop()
    val metaballConfigState = remember { mutableStateOf<LiquidMetaballTargetConfig?>(null) }
    val isMetaballManaged = metaballConfigState.value?.enabled == true
    val metaballGlassBackdrop = metaballConfigState.value?.takeIf { it.enabled }?.state?.hostGlassBackdrop
    val combinedBackdrop = if (metaballGlassBackdrop != null) {
        rememberCombinedBackdrop(backdrop, metaballGlassBackdrop, dockBackdrop, activeButtonsBackdrop)
    } else {
        rememberCombinedBackdrop(backdrop, dockBackdrop, activeButtonsBackdrop)
    }

    val isDarkTheme = LiquidTheme.isDark
    val useSolid = solidSurface || accessibility.reduceTransparency
    val effectiveContainerColor = if (useSolid) {
        if (!isDarkTheme) Color(0xFFE5E5EA) else Color(0xFF2C2C2E)
    } else {
        colors.containerColor
    }
    val effectiveContainerBorder = if (accessibility.increaseContrast) {
        if (!isDarkTheme) Color.Black else Color.White
    } else if (solidSurface) {
        if (!isDarkTheme) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.10f)
    } else {
        colors.containerBorderColor
    }
    val effectiveSelectedPillColor = if (useSolid) {
        if (!isDarkTheme) Color.White else Color(0xFF48484A)
    } else {
        colors.selectedPillColor
    }
    val effectiveSelectedBorderColor = if (accessibility.increaseContrast) {
        if (!isDarkTheme) Color.Black else Color.White
    } else {
        colors.selectedBorderColor
    }
    val effectiveUnselectedContentColor = if (accessibility.increaseContrast) {
        if (!isDarkTheme) Color.Black else Color.White
    } else {
        colors.unselectedContentColor
    }

    val opticsOverride = LocalLiquidGlassOpticsOverride.current
    val effectiveAdaptiveLuminance = opticsOverride?.adaptiveLuminance ?: optics.adaptiveLuminance
    val effectiveChromatic = opticsOverride?.chromaticAberration ?: optics.chromaticAberration
    val lensSupported = shapes.indicatorShape.supportsLiquidLens()
    val platterBorderPath = remember { Path() }
    val dropletCutoutPath = remember { Path() }
    val activeBorderPath = remember { Path() }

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
        val tabWidth = (constraints.maxWidth.toFloat() - padHorizontalPx * 2f) / items.size
        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val activeHeight = dimensions.indicatorIdleHeight * dimensions.indicatorActiveHeightScale

        SideEffect {
            state.updateOverhangBounds(tabWidth, maxOverhangPx, overhangCushionPx)
        }

        DisableSelection {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensions.containerHeight)
                    .graphicsLayer {
                        scaleX = state.scaleX
                        scaleY = state.scaleY
                    }
                    .pointerInput(enabled, tabWidth, items.size, isLtr, state, maxOverhangPx, overhangCushionPx) {
                        if (!enabled || tabWidth <= 0f) return@pointerInput
                        val totalW = constraints.maxWidth.toFloat()

                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()

                            val downX = down.position.x
                            var lastX = downX

                            state.onPointerDown(downX, totalW, tabWidth, padHorizontalPx, isLtr, maxOverhangPx, overhangCushionPx)
                            try {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (change == null || !change.pressed) break
                                    change.consume()
                                    lastX = change.position.x
                                    state.onPointerMove(lastX, totalW, tabWidth, padHorizontalPx, isLtr, maxOverhangPx, overhangCushionPx)
                                }
                            } finally {
                                state.onPointerUp(
                                    lastX = lastX,
                                    totalWidth = totalW,
                                    tabWidth = tabWidth,
                                    padHorizontalPx = padHorizontalPx,
                                    isLtr = isLtr,
                                    onTabSelected = { targetIndex ->
                                        if (targetIndex != safeSelectedIndex && targetIndex != lastCrossedIndex) {
                                            sensoryFeedback(LiquidSensoryFeedback.Selection)
                                        }
                                        lastCrossedIndex = targetIndex
                                        onSelectedIndexChange(targetIndex, items[targetIndex])
                                    }
                                )
                            }
                        }
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                // 1. Platter layer: glass track + idle elevated selected pill BEHIND labels + labels on top
                Box(
                    modifier = Modifier
                        .liquidGlassMetaballBridge(
                            shape = shapes.containerShape,
                            scaleObserver = {
                                state.scaleX
                                state.scaleY
                            },
                            onConfigChanged = { metaballConfigState.value = it }
                        )
                        .layerBackdrop(dockBackdrop)
                        .then(
                            if (useSolid && !isMetaballManaged) {
                                Modifier
                                    .background(effectiveContainerColor, shapes.containerShape)
                                    .border(
                                        width = if (accessibility.increaseContrast) 1.5.dp else dimensions.borderWidth,
                                        color = effectiveContainerBorder,
                                        shape = shapes.containerShape
                                    )
                            } else {
                                Modifier.drawBackdrop(
                                    backdrop = backdrop,
                                    shape = { shapes.containerShape },
                                    effects = {
                                        if (!isMetaballManaged) {
                                            if (optics.adaptiveLuminance) vibrancy()
                                            val blurPx = optics.platterBlur.toPx()
                                            if (blurPx > 0.1f) blur(blurPx)
                                            if (shapes.containerShape.supportsLiquidLens()) {
                                                lens(
                                                    refractionHeight = optics.platterRefractionHeight.toPx(),
                                                    refractionAmount = optics.platterRefractionAmount.toPx(),
                                                    depthEffect = true,
                                                    chromaticAberration = optics.chromaticAberration
                                                )
                                            }
                                        }
                                    },
                                    highlight = {
                                        val baseHighlight = if (optics.adaptiveLuminance) Highlight.Ambient else Highlight.Default
                                        baseHighlight.copy(alpha = if (isMetaballManaged) 0f else optics.platterHighlightAlpha)
                                    },
                                    onDrawBackdrop = { drawBackdrop ->
                                        if (!isMetaballManaged) drawBackdrop()
                                    },
                                    onDrawSurface = {
                                        if (!isMetaballManaged) {
                                            if (shapes.containerShape is Capsule) {
                                                val r = size.minDimension / 2f
                                                drawRoundRect(color = effectiveContainerColor, cornerRadius = CornerRadius(r, r))
                                            } else {
                                                val path = Path().apply {
                                                    addOutline(shapes.containerShape.createOutline(size, layoutDirection, this@drawBackdrop))
                                                }
                                                drawPath(path = path, color = effectiveContainerColor)
                                            }
                                        }
                                    }
                                )
                            }
                        )
                        .drawWithContent {
                            if (!isMetaballManaged && !accessibility.reduceTransparency) {
                                val strokeW = if (accessibility.increaseContrast) {
                                    dimensions.borderWidth.coerceAtLeast(1.dp).toPx()
                                } else {
                                    dimensions.borderWidth.toPx()
                                }
                                if (strokeW > 0f && effectiveContainerBorder.alpha > 0f) {
                                    val inset = strokeW * 0.5f
                                    val borderSize = Size(
                                        width = (size.width - strokeW).coerceAtLeast(0f),
                                        height = (size.height - strokeW).coerceAtLeast(0f)
                                    )
                                    platterBorderPath.reset()
                                    platterBorderPath.addOutline(
                                        shapes.containerShape.createOutline(borderSize, layoutDirection, this)
                                    )
                                    platterBorderPath.translate(Offset(inset, inset))
                                    drawPath(
                                        path = platterBorderPath,
                                        color = effectiveContainerBorder,
                                        style = Stroke(width = strokeW)
                                    )
                                }
                            }
                            drawContent()
                        }
                        .height(dimensions.platterHeight)
                        .fillMaxWidth()
                        .padding(horizontal = dimensions.horizontalPadding),
                    contentAlignment = Alignment.CenterStart
                ) {
                    // 1a. Crisp elevated resting pill rendered BEHIND segment labels
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                val visualProgress = state.pressProgress.coerceIn(0f, 1f)
                                translationX = if (isLtr) {
                                    state.animatedValue * tabWidth
                                } else {
                                    items.size * tabWidth - (state.animatedValue + 1f) * tabWidth
                                }
                                alpha = (1f - visualProgress * 1.15f).coerceIn(0f, 1f)
                            }
                            .width(with(density) { tabWidth.coerceAtLeast(1f).toDp() })
                            .height(dimensions.indicatorIdleHeight)
                            .then(
                                if (!isDarkTheme || accessibility.reduceTransparency) {
                                    Modifier.shadow(
                                        elevation = 2.5.dp,
                                        shape = shapes.indicatorShape,
                                        ambientColor = Color.Black.copy(alpha = 0.06f),
                                        spotColor = Color.Black.copy(alpha = 0.12f)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .background(effectiveSelectedPillColor, shapes.indicatorShape)
                            .then(
                                if (accessibility.increaseContrast) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = effectiveSelectedBorderColor,
                                        shape = shapes.indicatorShape
                                    )
                                } else if (isDarkTheme) {
                                    Modifier.drawWithContent {
                                        drawContent()
                                        val corner = CornerRadius(size.height / 2f, size.height / 2f)
                                        drawRoundRect(
                                            brush = Brush.linearGradient(
                                                0.0f to Color.White.copy(alpha = 0.36f),
                                                0.45f to Color.White.copy(alpha = 0.06f),
                                                1.0f to Color.White.copy(alpha = 0.16f),
                                                start = Offset.Zero,
                                                end = Offset(size.width, size.height)
                                            ),
                                            cornerRadius = corner,
                                            style = Stroke(width = 0.7.dp.toPx())
                                        )
                                    }
                                } else {
                                    Modifier.border(
                                        width = dimensions.indicatorBorderWidth,
                                        color = effectiveSelectedBorderColor,
                                        shape = shapes.indicatorShape
                                    )
                                }
                            )
                    )

                    // 1b. Segment labels on TOP of the resting pill (cut out only under the active dragging lens)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithContent {
                                val visualProgress = state.pressProgress.coerceIn(0f, 1f)
                                if (visualProgress < 0.14f || accessibility.reduceTransparency) {
                                    drawContent()
                                } else {
                                    val dropletHeightPx = lerp(
                                        dimensions.indicatorIdleHeight.toPx(),
                                        activeHeight.toPx(),
                                        visualProgress
                                    )
                                    val scale = lerp(1f, physics.indicatorActiveScale, visualProgress)
                                    val widthScale = lerp(1f, dimensions.indicatorActiveWidthScale, visualProgress)
                                    var sX = scale * widthScale
                                    var sY = scale
                                    val speed = (abs(state.velocity) / 6f) * visualProgress
                                    val stretch = (speed * physics.velocityHorizontalFactor)
                                        .coerceIn(0f, physics.maxVelocityCoerce)
                                    sX *= (1f + stretch)
                                    sY *= (1f - stretch * physics.velocityVerticalFactor).coerceAtLeast(0.7f)

                                    val dropletX = if (isLtr) {
                                        state.animatedValue * tabWidth
                                    } else {
                                        size.width - (state.animatedValue + 1f) * tabWidth
                                    }
                                    val cx = dropletX + tabWidth / 2f
                                    val cy = size.height / 2f
                                    val hw = (tabWidth * sX) / 2f
                                    val hh = (dropletHeightPx * sY) / 2f
                                    dropletCutoutPath.reset()
                                    populateSegmentShapePath(
                                        path = dropletCutoutPath,
                                        shape = shapes.indicatorShape,
                                        left = cx - hw,
                                        top = cy - hh,
                                        right = cx + hw,
                                        bottom = cy + hh,
                                        layoutDirection = layoutDirection,
                                        density = this
                                    )
                                    clipPath(dropletCutoutPath, clipOp = ClipOp.Difference) {
                                        this@drawWithContent.drawContent()
                                    }
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items.forEachIndexed { index, item ->
                                val isSelected = index == safeSelectedIndex
                                val itemColor = if (isSelected) {
                                    colors.selectedContentColor
                                } else {
                                    effectiveUnselectedContentColor
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .graphicsLayer {
                                            // Counter-scale text against platter float so only the outer platter swells while font size stays rock-solid
                                            val invX = if (state.scaleX > 0.01f) 1f / state.scaleX else 1f
                                            val invY = if (state.scaleY > 0.01f) 1f / state.scaleY else 1f
                                            val scale = lerp(1f, physics.itemActiveScale, state.pressProgress.coerceIn(0f, 1f))
                                            scaleX = scale * invX
                                            scaleY = scale * invY
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    CompositionLocalProvider(LocalContentColor provides itemColor) {
                                        itemContent(index, item, isSelected)
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Offscreen high-contrast active labels layer sampled by the magnifying drag lens
                Row(
                    modifier = Modifier
                        .clearAndSetSemantics {}
                        .alpha(0f)
                        .layerBackdrop(activeButtonsBackdrop)
                        .height(dimensions.platterHeight)
                        .fillMaxWidth()
                        .padding(horizontal = dimensions.horizontalPadding),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, item ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    val scale = lerp(1f, physics.activeItemScale, state.pressProgress.coerceIn(0f, 1f))
                                    scaleX = scale
                                    scaleY = scale
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            CompositionLocalProvider(LocalContentColor provides colors.selectedContentColor) {
                                itemContent(index, item, true)
                            }
                        }
                    }
                }

                // 3. Active transparent refractive droplet lens (completely clear when idle — NEVER occludes labels)
                if (!accessibility.reduceTransparency) {
                    Box(
                        modifier = Modifier
                            .padding(horizontal = dimensions.horizontalPadding)
                            .graphicsLayer {
                                translationX = if (isLtr) {
                                    state.animatedValue * tabWidth
                                } else {
                                    items.size * tabWidth - (state.animatedValue + 1f) * tabWidth
                                }
                            }
                            .layout { measurable, constraints ->
                                val visualProgress = state.pressProgress.coerceIn(0f, 1f)
                                val currentH = lerp(
                                    dimensions.indicatorIdleHeight.toPx(),
                                    activeHeight.toPx(),
                                    visualProgress
                                ).roundToInt().coerceAtLeast(1)
                                val baseW = constraints.maxWidth.toFloat() / items.size
                                val currentW = (baseW * lerp(1f, dimensions.indicatorActiveWidthScale, visualProgress))
                                    .roundToInt()
                                    .coerceAtLeast(1)
                                val placeable = measurable.measure(Constraints.fixed(currentW, currentH))
                                val layoutW = baseW.roundToInt().coerceAtLeast(1)
                                layout(layoutW, currentH) {
                                    placeable.place(((layoutW - currentW) / 2f).roundToInt(), 0)
                                }
                            }
                            .drawBackdrop(
                                backdrop = combinedBackdrop,
                                shape = { shapes.indicatorShape },
                                effects = {
                                    val visualProgress = state.pressProgress.coerceIn(0f, 1f)
                                    if (effectiveAdaptiveLuminance) vibrancy()
                                    if (lensSupported) {
                                        lens(
                                            refractionHeight = lerp(
                                                optics.indicatorRefractionHeightMin.toPx(),
                                                (opticsOverride?.refractionHeight ?: optics.indicatorRefractionHeightMax).toPx(),
                                                visualProgress
                                            ),
                                            refractionAmount = (opticsOverride?.refractionAmount ?: optics.indicatorRefractionAmount).toPx() * visualProgress.coerceAtLeast(0.004f),
                                            depthEffect = true,
                                            chromaticAberration = effectiveChromatic
                                        )
                                    }
                                },
                                highlight = {
                                    val visualProgress = state.pressProgress.coerceIn(0f, 1f)
                                    val baseHighlight = if (effectiveAdaptiveLuminance) Highlight.Ambient else Highlight.Default
                                    baseHighlight.copy(alpha = ((opticsOverride?.highlightAlpha ?: optics.indicatorHighlightAlpha) * visualProgress).coerceAtLeast(0.004f))
                                },
                                shadow = {
                                    val visualProgress = state.pressProgress.coerceIn(0f, 1f)
                                    Shadow(
                                        radius = optics.indicatorShadowRadius,
                                        offset = DpOffset(0.dp, optics.indicatorShadowOffsetY * visualProgress),
                                        color = Color.Black.copy(alpha = (optics.indicatorShadowAlpha * visualProgress).coerceAtLeast(0.004f)),
                                        alpha = 1f
                                    )
                                },
                                innerShadow = {
                                    val visualProgress = state.pressProgress.coerceIn(0f, 1f)
                                    InnerShadow(
                                        radius = optics.indicatorInnerShadowRadius,
                                        offset = DpOffset.Zero,
                                        color = Color.Black.copy(alpha = (optics.indicatorInnerShadowAlpha * visualProgress).coerceAtLeast(0.004f)),
                                        alpha = 1f
                                    )
                                },
                                layerBlock = {
                                    val visualProgress = state.pressProgress.coerceIn(0f, 1f)
                                    val scale = lerp(1f, physics.indicatorActiveScale, visualProgress)
                                    var sX = scale
                                    var sY = scale
                                    if (visualProgress > 0.001f) {
                                        val speed = (abs(state.velocity) / 6f) * visualProgress
                                        val stretch = (speed * physics.velocityHorizontalFactor)
                                            .coerceIn(0f, physics.maxVelocityCoerce)
                                        sX *= (1f + stretch)
                                        sY *= (1f - stretch * physics.velocityVerticalFactor).coerceAtLeast(0.7f)
                                    }
                                    scaleX = sX
                                    scaleY = sY
                                    alpha = ((visualProgress - 0.01f) / 0.13f).coerceIn(0f, 1f)
                                },
                                onDrawSurface = {
                                    val visualProgress = state.pressProgress.coerceIn(0f, 1f)
                                    if (visualProgress > 0.001f) {
                                        drawRect(
                                            color = colors.selectedActiveTint,
                                            alpha = visualProgress
                                        )
                                    }
                                }
                            )
                            .drawWithContent {
                                drawContent()
                                val visualProgress = state.pressProgress.coerceIn(0f, 1f)
                                val strokeW = dimensions.indicatorBorderWidth.toPx()
                                if (visualProgress > 0.01f && strokeW > 0f) {
                                    val inset = strokeW * 0.5f
                                    activeBorderPath.reset()
                                    populateSegmentShapePath(
                                        path = activeBorderPath,
                                        shape = shapes.indicatorShape,
                                        left = inset,
                                        top = inset,
                                        right = size.width - inset,
                                        bottom = size.height - inset,
                                        layoutDirection = layoutDirection,
                                        density = this
                                    )
                                    drawPath(
                                        path = activeBorderPath,
                                        color = colors.selectedBorderColor.copy(alpha = (colors.selectedBorderColor.alpha * visualProgress).coerceAtLeast(0.004f)),
                                        style = Stroke(width = strokeW)
                                    )
                                }
                            }
                    )
                }
            }
        }
    }
}

private fun populateSegmentShapePath(
    path: Path,
    shape: Shape,
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    layoutDirection: LayoutDirection,
    density: androidx.compose.ui.unit.Density
) {
    val w = (right - left).coerceAtLeast(0f)
    val h = (bottom - top).coerceAtLeast(0f)
    if (w <= 0f || h <= 0f) return
    when (shape) {
        is CurvedCapsule -> shape.populatePath(path, left, top, right, bottom, density)
        is Capsule -> {
            val r = minOf(h / 2f, w / 2f)
            path.moveTo(left + r, top)
            path.lineTo(right - r, top)
            path.arcTo(Rect(right - 2f * r, top, right, top + 2f * r), -90f, 90f, false)
            path.lineTo(right, bottom - r)
            path.arcTo(Rect(right - 2f * r, bottom - 2f * r, right, bottom), 0f, 90f, false)
            path.lineTo(left + r, bottom)
            path.arcTo(Rect(left, bottom - 2f * r, left + 2f * r, bottom), 90f, 90f, false)
            path.lineTo(left, top + r)
            path.arcTo(Rect(left, top, left + 2f * r, top + 2f * r), 180f, 90f, false)
            path.close()
        }
        else -> {
            path.addOutline(shape.createOutline(Size(w, h), layoutDirection, density))
            path.translate(Offset(left, top))
        }
    }
}

/**
 * Convenience string-label overload for [LiquidSegmentedControl].
 */
@Composable
fun LiquidSegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    solidSurface: Boolean = false,
    onSegmentCrossed: ((index: Int) -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidSegmentedControlColors = LiquidSegmentedControlDefaults.colors(),
    dimensions: LiquidSegmentedControlDimensions = LiquidSegmentedControlDefaults.dimensions(),
    optics: LiquidSegmentedControlOptics = LiquidSegmentedControlDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidTabBarPhysics = LiquidSegmentedControlDefaults.physics(),
    shapes: LiquidSegmentedControlShapes = LiquidSegmentedControlDefaults.shapes()
) {
    LiquidSegmentedControl(
        items = items,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = { index, _ -> onSelectedIndexChange(index) },
        modifier = modifier,
        enabled = enabled,
        solidSurface = solidSurface,
        onSegmentCrossed = onSegmentCrossed?.let { cb -> { index, _ -> cb(index) } },
        backdrop = backdrop,
        colors = colors,
        dimensions = dimensions,
        optics = optics,
        physics = physics,
        shapes = shapes
    ) { _, label, _ ->
        // Keep constant FontWeight across selected/unselected states so glyph advance width
        // never shifts or triggers ellipsis jitter during state transitions (contrast is driven by color).
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 3.dp)
        )
    }
}
