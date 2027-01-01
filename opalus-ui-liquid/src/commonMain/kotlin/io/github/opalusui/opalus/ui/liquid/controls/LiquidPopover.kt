package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassOptics
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassVariant
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSurfaceMorph
import io.github.opalusui.opalus.ui.liquid.foundation.ResolvedLiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.resolveForSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidPopupFrame
import io.github.opalusui.opalus.ui.liquid.foundation.liquidSmoothScale
import io.github.opalusui.opalus.ui.liquid.foundation.liquidSmoothstep
import io.github.opalusui.opalus.ui.liquid.foundation.rememberLiquidPopupMotion
import io.github.opalusui.opalus.ui.surface.Surface
import io.github.opalusui.opalus.ui.surface.SurfaceController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

private fun Modifier.popoverTriggerHandoff(progress: () -> Float) = graphicsLayer {
    // ModulateAlpha avoids allocating a trigger-bounds offscreen buffer while translucent,
    // preventing rectangular clipping of the button's outer shadow during handoff.
    compositingStrategy = CompositingStrategy.ModulateAlpha
    val handoff = progress().coerceIn(0f, 1f)
    alpha = 1f - handoff
    scaleX = lerp(1f, 0.88f, handoff)
    scaleY = scaleX
}

internal fun liquidPopupStyle(isDark: Boolean, tint: Color = Color.Unspecified): LiquidGlassStyle =
    LiquidGlassDefaults.regular(
        isDark = isDark,
        tint = tint,
        interactive = true,
        surfaceColor = if (!isDark) Color.White.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.22f),
        borderColor = if (!isDark) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.28f),
        optics = LiquidGlassOptics(
            blurRadius = 22.dp,
            refractionHeight = 6.dp,
            refractionAmount = 5.dp,
            depthEffect = true,
            chromaticAberration = true,
            adaptiveLuminance = true,
            highlightAlpha = if (!isDark) 0.36f else 0.30f,
            shadowRadius = 26.dp,
            shadowOffsetY = 8.dp,
            shadowAlpha = if (!isDark) 0.18f else 0.32f,
            innerShadowRadius = 0.dp,
            innerShadowAlpha = 0f,
            borderWidth = 0.5.dp
        )
    )

/**
 * Preferred presentation edge for [LiquidPopover], aligned with SwiftUI `Edge` / `PopoverAttachmentAnchor`
 * and 8-direction menu anchoring.
 */
enum class LiquidPopoverEdge {
    Top,
    Bottom,
    Start,
    End,
    TopStart,
    TopEnd,
    BottomStart,
    BottomEnd
}

@Stable
internal class LiquidPopoverLayerNode {
    var openChildCount by mutableIntStateOf(0)
    val hasOpenChild: Boolean get() = openChildCount > 0
}

internal val LocalLiquidPopoverLayer = staticCompositionLocalOf<LiquidPopoverLayerNode?> { null }

/**
 * Incrementing counter signal that causes any descendant [LiquidPopover] / [LiquidMenu]
 * to play its smooth close animation when the value changes (e.g. when a drawer opens
 * or navigation changes).
 */
val LocalLiquidPopoverDismissSignal = compositionLocalOf { 0 }

private class PopoverCardSizeHolder {
    var width: Int by mutableIntStateOf(0)
    var height: Int by mutableIntStateOf(0)
}

private class PopoverAnchorHolder {
    var rect: Rect by mutableStateOf(Rect.Zero)
    var size: IntSize by mutableStateOf(IntSize.Zero)
}

private class PopoverHostBoundsHolder(
    var originInRoot: Offset = Offset.Zero,
    var size: IntSize = IntSize.Zero
)

/** Menu content owns its row insets; plain popovers keep their normal content padding. */
@Composable
fun LiquidPopover(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<LiquidMenuItem>,
    modifier: Modifier = Modifier,
    trigger: @Composable () -> Unit
) {
    LiquidPopoverImpl(
        expanded = expanded, onDismissRequest = onDismissRequest, modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        minWidth = 224.dp, maxWidth = 224.dp, cornerRadius = 24.dp,
        contentPadding = PaddingValues(0.dp), isolateBackdrop = false, trigger = trigger
    ) {
        LiquidMenuContent(items = items, interactive = expanded, onDismissRequest = onDismissRequest)
    }
}

/**
 * iOS 26/27 Liquid Glass popover aligned with SwiftUI `.popover(isPresented:attachmentAnchor:arrowEdge:content:)`
 * and `feice11/mochi-compose` multi-spring liquid morph choreography.
 *
 * Keeps a constant G2 continuous [RoundedRectangle] shape on [LiquidGlassSurface] so backdrop
 * highlight rims stay perfectly aligned on every animation frame (zero double-corner artifacts),
 * and uses a fixed-size padded popup stage so shadows and liquid overshoot never clip.
 */
@Composable
fun LiquidPopover(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    edge: LiquidPopoverEdge = LiquidPopoverEdge.Bottom,
    morphFromTrigger: Boolean = true,
    autoFlip: Boolean = true,
    horizontalAlignment: Alignment.Horizontal? = null,
    popupOffset: DpOffset = DpOffset.Zero,
    minWidth: Dp = 200.dp,
    maxWidth: Dp = 320.dp,
    cornerRadius: Dp = 26.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null,
    triggerSurfaceColor: Color = Color.Unspecified,
    trigger: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    LiquidPopoverImpl(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        edge = edge,
        morphFromTrigger = morphFromTrigger,
        autoFlip = autoFlip,
        horizontalAlignment = horizontalAlignment,
        popupOffset = popupOffset,
        minWidth = minWidth,
        maxWidth = maxWidth,
        cornerRadius = cornerRadius,
        contentPadding = contentPadding,
        backdrop = backdrop,
        surfaceStyle = surfaceStyle,
        triggerSurfaceColor = triggerSurfaceColor,
        isolateBackdrop = true,
        trigger = trigger,
        content = content
    )
}

@Composable
internal fun LiquidPopoverImpl(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    edge: LiquidPopoverEdge = LiquidPopoverEdge.Bottom,
    morphFromTrigger: Boolean = true,
    autoFlip: Boolean = true,
    horizontalAlignment: Alignment.Horizontal? = null,
    popupOffset: DpOffset = DpOffset.Zero,
    minWidth: Dp = 200.dp,
    maxWidth: Dp = 320.dp,
    cornerRadius: Dp = 26.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null,
    triggerSurfaceColor: Color = Color.Unspecified,
    isolateBackdrop: Boolean = true,
    trigger: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val density = LocalDensity.current
    val parentLayer = LocalLiquidPopoverLayer.current
    val myLayerNode = remember { LiquidPopoverLayerNode() }
    val dismissSignal = LocalLiquidPopoverDismissSignal.current
    val lastDismissSignal = remember { mutableIntStateOf(dismissSignal) }
    LaunchedEffect(dismissSignal) {
        if (dismissSignal != lastDismissSignal.intValue) {
            lastDismissSignal.intValue = dismissSignal
            if (expanded) {
                onDismissRequest()
            }
        }
    }
    DisposableEffect(parentLayer, expanded) {
        if (expanded && parentLayer != null) {
            parentLayer.openChildCount += 1
            onDispose {
                parentLayer.openChildCount = (parentLayer.openChildCount - 1).coerceAtLeast(0)
            }
        } else {
            onDispose { }
        }
    }
    var hadOpenChild by remember { mutableStateOf(false) }
    var dismissGraceActive by remember { mutableStateOf(false) }
    LaunchedEffect(myLayerNode.hasOpenChild) {
        if (myLayerNode.hasOpenChild) {
            hadOpenChild = true
            dismissGraceActive = false
        } else if (hadOpenChild) {
            hadOpenChild = false
            dismissGraceActive = true
            delay(120L)
            dismissGraceActive = false
        }
    }
    val guardedDismiss: () -> Unit = {
        if (!myLayerNode.hasOpenChild && !dismissGraceActive) {
            onDismissRequest()
        }
    }
    val childRetreatState = animateFloatAsState(
        targetValue = if (myLayerNode.hasOpenChild) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 360f, visibilityThreshold = 0.001f),
        label = "LiquidPopoverChildRetreat"
    )
    val motion = rememberLiquidPopupMotion(
        expanded = expanded,
        morphFromTrigger = morphFromTrigger,
        animateCorners = false
    )
    val expandedState by rememberUpdatedState(expanded)
    val isMounted by remember(motion) {
        derivedStateOf { expandedState || motion.isMounted }
    }
    val anchorHolder = remember { PopoverAnchorHolder() }
    val cardSizeHolder = remember { PopoverCardSizeHolder() }

    val cardShape = remember(cornerRadius) { RoundedRectangle(cornerRadius) }
    val stagePadDp = 24.dp
    val stagePadPx = with(density) { stagePadDp.roundToPx() }
    val gapPx = with(density) { 8.dp.roundToPx() }
    val screenMarginPx = with(density) { 8.dp.roundToPx() }
    val customX = with(density) { popupOffset.x.roundToPx() }
    val customY = with(density) { popupOffset.y.roundToPx() }
    val resolvedHorizontalAlignment = horizontalAlignment ?: if (morphFromTrigger) {
        Alignment.Start
    } else {
        Alignment.CenterHorizontally
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Reserve exact in-flow trigger slot so surrounding layout NEVER shifts during morph
        Box(
            modifier = Modifier
                .onSizeChanged { anchorHolder.size = it }
                .popoverTriggerHandoff {
                    if (morphFromTrigger) liquidSmoothstep(0f, 0.34f, motion.settled) else 0f
                }
        ) {
            trigger()
        }

        if (isMounted) {
            val resolvedStyle = (surfaceStyle ?: liquidPopupStyle(isDark)).resolveForSurface(accessibility)
            val effectiveTriggerColor = if (morphFromTrigger) triggerSurfaceColor else Color.Unspecified
            val surfaceMorph = remember(effectiveTriggerColor, isDark, motion) {
                LiquidSurfaceMorph(effectiveTriggerColor, isDark) { motion.settled }
            }
            val positionProvider = remember(
                edge,
                resolvedHorizontalAlignment,
                morphFromTrigger,
                autoFlip,
                stagePadPx,
                gapPx,
                screenMarginPx,
                customX,
                customY
            ) {
                object : PopupPositionProvider {
                    override fun calculatePosition(
                        anchorBounds: IntRect,
                        windowSize: IntSize,
                        layoutDirection: LayoutDirection,
                        popupContentSize: IntSize
                    ): IntOffset {
                        val cardW = (popupContentSize.width - stagePadPx * 2).coerceAtLeast(1)
                        val cardH = (popupContentSize.height - stagePadPx * 2).coerceAtLeast(1)
                        val effectiveHorizontalAlignment = when (edge) {
                            LiquidPopoverEdge.TopStart, LiquidPopoverEdge.BottomStart -> Alignment.Start
                            LiquidPopoverEdge.TopEnd, LiquidPopoverEdge.BottomEnd -> Alignment.End
                            else -> resolvedHorizontalAlignment
                        }
                        val alignedX = when (effectiveHorizontalAlignment) {
                            Alignment.Start -> anchorBounds.left
                            Alignment.End -> anchorBounds.right - cardW
                            else -> anchorBounds.left + (anchorBounds.width - cardW) / 2
                        }
                        val centeredY = anchorBounds.top + (anchorBounds.height - cardH) / 2

                        var cardLeft: Int
                        var cardTop: Int
                        var clampVertically = true
                        var clampHorizontally = true
                        if (morphFromTrigger) {
                            when (edge) {
                                LiquidPopoverEdge.Bottom,
                                LiquidPopoverEdge.BottomStart,
                                LiquidPopoverEdge.BottomEnd -> {
                                    cardLeft = alignedX + customX
                                    cardTop = anchorBounds.top + customY
                                }
                                LiquidPopoverEdge.Top,
                                LiquidPopoverEdge.TopStart,
                                LiquidPopoverEdge.TopEnd -> {
                                    cardLeft = alignedX + customX
                                    cardTop = anchorBounds.bottom - cardH + customY
                                }
                                LiquidPopoverEdge.End -> {
                                    cardLeft = anchorBounds.left + customX
                                    cardTop = centeredY + customY
                                }
                                LiquidPopoverEdge.Start -> {
                                    cardLeft = anchorBounds.right - cardW + customX
                                    cardTop = centeredY + customY
                                }
                            }
                        } else {
                            when (edge) {
                                LiquidPopoverEdge.Bottom,
                                LiquidPopoverEdge.BottomStart,
                                LiquidPopoverEdge.BottomEnd -> {
                                    val belowTop = anchorBounds.bottom + gapPx + customY
                                    val aboveTop = anchorBounds.top - gapPx - cardH + customY
                                    val spaceBelow = windowSize.height - screenMarginPx - belowTop
                                    val spaceAbove = (anchorBounds.top - gapPx) - screenMarginPx
                                    cardLeft = alignedX + customX
                                    cardTop = if (!autoFlip) {
                                        belowTop
                                    } else {
                                        when {
                                            cardH <= spaceBelow -> belowTop
                                            cardH <= spaceAbove -> aboveTop
                                            spaceBelow >= spaceAbove -> belowTop
                                            else -> aboveTop.coerceAtLeast(screenMarginPx)
                                        }
                                    }
                                    clampVertically = false
                                }
                                LiquidPopoverEdge.Top,
                                LiquidPopoverEdge.TopStart,
                                LiquidPopoverEdge.TopEnd -> {
                                    val aboveTop = anchorBounds.top - gapPx - cardH + customY
                                    val belowTop = anchorBounds.bottom + gapPx + customY
                                    val spaceAbove = (anchorBounds.top - gapPx) - screenMarginPx
                                    val spaceBelow = windowSize.height - screenMarginPx - belowTop
                                    cardLeft = alignedX + customX
                                    cardTop = if (!autoFlip) {
                                        aboveTop
                                    } else {
                                        when {
                                            cardH <= spaceAbove -> aboveTop
                                            cardH <= spaceBelow -> belowTop
                                            spaceAbove >= spaceBelow -> aboveTop.coerceAtLeast(screenMarginPx)
                                            else -> belowTop
                                        }
                                    }
                                    clampVertically = false
                                }
                                LiquidPopoverEdge.End -> {
                                    val endLeft = anchorBounds.right + gapPx + customX
                                    val startLeft = anchorBounds.left - gapPx - cardW + customX
                                    val spaceEnd = windowSize.width - screenMarginPx - endLeft
                                    val spaceStart = (anchorBounds.left - gapPx) - screenMarginPx
                                    cardLeft = if (!autoFlip) {
                                        endLeft
                                    } else {
                                        when {
                                            cardW <= spaceEnd -> endLeft
                                            cardW <= spaceStart -> startLeft
                                            spaceEnd >= spaceStart -> endLeft
                                            else -> startLeft
                                        }
                                    }
                                    cardTop = centeredY + customY
                                    clampHorizontally = false
                                }
                                LiquidPopoverEdge.Start -> {
                                    val startLeft = anchorBounds.left - gapPx - cardW + customX
                                    val endLeft = anchorBounds.right + gapPx + customX
                                    val spaceStart = (anchorBounds.left - gapPx) - screenMarginPx
                                    val spaceEnd = windowSize.width - screenMarginPx - endLeft
                                    cardLeft = if (!autoFlip) {
                                        startLeft
                                    } else {
                                        when {
                                            cardW <= spaceStart -> startLeft
                                            cardW <= spaceEnd -> endLeft
                                            spaceStart >= spaceEnd -> startLeft
                                            else -> endLeft
                                        }
                                    }
                                    cardTop = centeredY + customY
                                    clampHorizontally = false
                                }
                            }
                        }

                        if (clampHorizontally) {
                            val maxLeft = (windowSize.width - screenMarginPx - cardW).coerceAtLeast(screenMarginPx)
                            cardLeft = cardLeft.coerceIn(screenMarginPx, maxLeft)
                        }
                        if (clampVertically) {
                            val maxTop = (windowSize.height - screenMarginPx - cardH).coerceAtLeast(screenMarginPx)
                            cardTop = cardTop.coerceIn(screenMarginPx, maxTop)
                        }

                        val popupX = cardLeft - stagePadPx
                        val popupY = cardTop - stagePadPx
                        val nextAnchor = Rect(
                            (anchorBounds.left - popupX).toFloat(),
                            (anchorBounds.top - popupY).toFloat(),
                            (anchorBounds.right - popupX).toFloat(),
                            (anchorBounds.bottom - popupY).toFloat()
                        )
                        anchorHolder.rect = nextAnchor
                        return IntOffset(popupX, popupY)
                    }
                }
            }

            fun resolveFrame(targetW: Int, targetH: Int): LiquidPopupFrame {
                val safeW = targetW.coerceAtLeast(1)
                val safeH = targetH.coerceAtLeast(1)
                val targetRect = Rect(
                    stagePadPx.toFloat(),
                    stagePadPx.toFloat(),
                    (stagePadPx + safeW).toFloat(),
                    (stagePadPx + safeH).toFloat()
                )
                val anchorRect = anchorHolder.rect
                val effectiveAnchor = if (anchorRect.width > 0f && anchorRect.height > 0f) {
                    anchorRect
                } else {
                    Rect(
                        targetRect.left,
                        targetRect.top,
                        targetRect.left + anchorHolder.size.width.coerceAtLeast(1),
                        targetRect.top + anchorHolder.size.height.coerceAtLeast(1)
                    )
                }
                return motion.computeFrame(
                    anchor = effectiveAnchor,
                    target = targetRect,
                    morphFromTrigger = morphFromTrigger,
                    density = density.density
                )
            }

            Popup(
                popupPositionProvider = positionProvider,
                onDismissRequest = guardedDismiss,
                properties = PopupProperties(focusable = true, clippingEnabled = false)
            ) {
                Box(
                    modifier = Modifier.pointerInput(Unit) {
                        detectTapGestures { guardedDismiss() }
                    }
                ) {
                    Layout(
                        content = {
                            ResolvedLiquidGlassSurface(
                                modifier = Modifier
                                    .graphicsLayer {
                                        clip = false
                                        compositingStrategy = CompositingStrategy.ModulateAlpha
                                        val frame = resolveFrame(cardSizeHolder.width, cardSizeHolder.height)
                                        val retreatScale = 1f - 0.035f * childRetreatState.value
                                        alpha = frame.surfaceAlpha
                                        scaleX = retreatScale
                                        scaleY = retreatScale
                                        translationX = frame.platter.left
                                        translationY = frame.platter.top
                                    }
                                    .pointerInput(Unit) {
                                        detectTapGestures { }
                                    },
                                // Inside a separate Popup window, never pass a LayerBackdrop recorded
                                // in the host window's GraphicsContext across window boundaries.
                                // Passing emptyBackdrop() with isolateBackdrop = true records a
                                // dedicated surfaceBackdrop inside this Popup window for child controls.
                                backdrop = com.kyant.backdrop.backdrops.emptyBackdrop(),
                                shape = cardShape,
                                effectiveStyle = resolvedStyle,
                                contentColor = scheme.onGlass,
                                accessibility = accessibility,
                                contentAlignment = Alignment.TopStart,
                                isolateBackdrop = true,
                                useOuterShadow = true,
                                morph = surfaceMorph
                            ) {
                                // Fixed-size natural content centered inside the morphing platter (GPU-only fade + uniform scale)
                                Layout(
                                    modifier = Modifier.clip(cardShape),
                                    content = {
                                        CompositionLocalProvider(LocalLiquidPopoverLayer provides myLayerNode) {
                                            Column(
                                                modifier = Modifier
                                                    .widthIn(min = minWidth, max = maxWidth)
                                                    .graphicsLayer {
                                                        val frame = resolveFrame(cardSizeHolder.width, cardSizeHolder.height)
                                                        alpha = frame.reveal
                                                        scaleX = frame.contentScale
                                                        scaleY = frame.contentScale
                                                    }
                                                    .padding(contentPadding),
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                                content = content
                                            )
                                        }
                                    }
                                ) { measurables, constraints ->
                                    val placeable = measurables.first().measure(
                                        constraints.copy(minWidth = 0, minHeight = 0)
                                    )
                                    val targetW = placeable.width
                                    val targetH = placeable.height
                                    cardSizeHolder.width = targetW
                                    cardSizeHolder.height = targetH
                                    val frame = resolveFrame(targetW, targetH)
                                    val curW = frame.platter.width.roundToInt().coerceAtLeast(1)
                                    val curH = frame.platter.height.roundToInt().coerceAtLeast(1)
                                    layout(curW, curH) {
                                        placeable.placeRelative((curW - targetW) / 2, (curH - targetH) / 2)
                                    }
                                }
                            }
                        }
                    ) { measurables, constraints ->
                        val surfacePlaceable = measurables.first().measure(
                            constraints.copy(minWidth = 0, minHeight = 0)
                        )
                        val tW = if (cardSizeHolder.width > 0) cardSizeHolder.width else surfacePlaceable.width
                        val tH = if (cardSizeHolder.height > 0) cardSizeHolder.height else surfacePlaceable.height
                        layout(tW + stagePadPx * 2, tH + stagePadPx * 2) {
                            surfacePlaceable.placeRelative(0, 0)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Action descriptor for [LiquidContextMenu], aligned with SwiftUI `.contextMenu { ... }`.
 */
@Immutable
data class LiquidContextMenuAction(
    val title: String,
    val subtitle: String? = null,
    val role: LiquidButtonRole = LiquidButtonRole.Default,
    val enabled: Boolean = true,
    val leadingIcon: (@Composable () -> Unit)? = null,
    val trailingIcon: (@Composable () -> Unit)? = null,
    val onClick: () -> Unit
)

/**
 * iOS 26/27 Liquid Glass context menu aligned with SwiftUI `.contextMenu(menuItems:)`.
 *
 * Triggers on **long-press** (touch/mobile) or **secondary-click / right-click** (desktop),
 * softly lifting the target [content] and presenting a floating Liquid Glass action menu.
 */
@Composable
fun LiquidContextMenu(
    actions: List<LiquidContextMenuAction>,
    modifier: Modifier = Modifier,
    header: String? = null,
    menuWidth: Dp = 224.dp,
    popupOffset: DpOffset = DpOffset.Zero,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null,
    content: @Composable () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val haptics = LocalLiquidHapticsController.current

    val liftProgressState = animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f, visibilityThreshold = 0.001f),
        label = "LiquidContextMenuLift"
    )

    val items = remember(actions, header) {
        actions.mapIndexed { index, action ->
            LiquidMenuItem(
                title = action.title,
                subtitle = action.subtitle,
                destructive = action.role == LiquidButtonRole.Destructive,
                enabled = action.enabled,
                leadingIcon = action.leadingIcon,
                sectionHeader = if (index == 0) header else null,
                onClick = action.onClick
            )
        }
    }

    LiquidPopoverImpl(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        edge = LiquidPopoverEdge.Bottom,
        morphFromTrigger = false,
        popupOffset = popupOffset,
        minWidth = menuWidth,
        maxWidth = menuWidth,
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(0.dp),
        backdrop = backdrop,
        surfaceStyle = surfaceStyle,
        isolateBackdrop = false,
        trigger = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .liquidSmoothScale(
                        scaleX = { 1f + 0.035f * liftProgressState.value },
                        scaleY = { 1f + 0.035f * liftProgressState.value },
                        alwaysRaster = true
                    )
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = {
                                haptics.perform(LiquidHapticSource.ContextMenu, LiquidSensoryFeedback.Impact)
                                expanded = true
                            }
                        )
                    }
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                    event.changes.forEach { it.consume() }
                                    haptics.perform(LiquidHapticSource.ContextMenu, LiquidSensoryFeedback.Impact)
                                    expanded = true
                                }
                            }
                        }
                    }
                    .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
            ) {
                content()
            }
        }
    ) {
        LiquidMenuRows(
            items = items,
            interactive = expanded,
            onDismissRequest = { expanded = false },
            trailingIcon = { index -> actions.getOrNull(index)?.trailingIcon?.invoke() }
        )
    }
}

/**
 * Tracks a trigger's live window coordinates and synchronized morph handoff progress for
 * imperative [SurfaceController.showLiquidPopover] calls.
 */
@Stable
class LiquidPopoverAnchorState {
    internal var boundsInRoot by mutableStateOf(Rect.Zero)
    internal var handoffProgress by mutableFloatStateOf(0f)
    internal var handoffProvider by mutableStateOf<(() -> Float)?>(null)
    internal var onAnchorDetached: (() -> Unit)? = null
}

private data class LiquidPopoverAnchorLifecycleElement(
    val state: LiquidPopoverAnchorState
) : ModifierNodeElement<LiquidPopoverAnchorLifecycleNode>() {
    override fun create(): LiquidPopoverAnchorLifecycleNode = LiquidPopoverAnchorLifecycleNode(state)

    override fun update(node: LiquidPopoverAnchorLifecycleNode) {
        node.state = state
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "liquidPopoverAnchorLifecycle"
    }
}

private class LiquidPopoverAnchorLifecycleNode(
    var state: LiquidPopoverAnchorState
) : Modifier.Node() {
    override fun onDetach() {
        state.handoffProgress = 0f
        state.handoffProvider = null
        state.onAnchorDetached?.invoke()
    }
}

/**
 * Remembers a [LiquidPopoverAnchorState] to attach via [Modifier.liquidPopoverAnchor]
 * and pass into [SurfaceController.showLiquidPopover].
 */
@Composable
fun rememberLiquidPopoverAnchor(): LiquidPopoverAnchorState = remember { LiquidPopoverAnchorState() }

/**
 * Binds a trigger composable to [state] so [SurfaceController.showLiquidPopover] anchors
 * accurately to its live bounds, performs the exact same complementary fade/scale handoff
 * when `morphFromTrigger = true`, and smoothly animates closed when the anchor is disposed.
 */
fun Modifier.liquidPopoverAnchor(state: LiquidPopoverAnchorState): Modifier = this
    .then(LiquidPopoverAnchorLifecycleElement(state))
    .onGloballyPositioned { coords ->
        if (coords.isAttached) {
            state.boundsInRoot = coords.boundsInRoot()
        }
    }
    .popoverTriggerHandoff { state.handoffProvider?.invoke() ?: state.handoffProgress }

private fun calculatePopoverCardTopLeft(
    anchorBounds: IntRect,
    windowSize: IntSize,
    cardW: Int,
    cardH: Int,
    edge: LiquidPopoverEdge,
    morphFromTrigger: Boolean,
    autoFlip: Boolean,
    resolvedHorizontalAlignment: Alignment.Horizontal,
    gapPx: Int,
    screenMarginPx: Int,
    customX: Int,
    customY: Int
): IntOffset {
    val effectiveHorizontalAlignment = when (edge) {
        LiquidPopoverEdge.TopStart, LiquidPopoverEdge.BottomStart -> Alignment.Start
        LiquidPopoverEdge.TopEnd, LiquidPopoverEdge.BottomEnd -> Alignment.End
        else -> resolvedHorizontalAlignment
    }
    val alignedX = when (effectiveHorizontalAlignment) {
        Alignment.Start -> anchorBounds.left
        Alignment.End -> anchorBounds.right - cardW
        else -> anchorBounds.left + (anchorBounds.width - cardW) / 2
    }
    val centeredY = anchorBounds.top + (anchorBounds.height - cardH) / 2

    var cardLeft: Int
    var cardTop: Int
    var clampVertically = true
    var clampHorizontally = true
    if (morphFromTrigger) {
        when (edge) {
            LiquidPopoverEdge.Bottom,
            LiquidPopoverEdge.BottomStart,
            LiquidPopoverEdge.BottomEnd -> {
                cardLeft = alignedX + customX
                cardTop = anchorBounds.top + customY
            }
            LiquidPopoverEdge.Top,
            LiquidPopoverEdge.TopStart,
            LiquidPopoverEdge.TopEnd -> {
                cardLeft = alignedX + customX
                cardTop = anchorBounds.bottom - cardH + customY
            }
            LiquidPopoverEdge.End -> {
                cardLeft = anchorBounds.left + customX
                cardTop = centeredY + customY
            }
            LiquidPopoverEdge.Start -> {
                cardLeft = anchorBounds.right - cardW + customX
                cardTop = centeredY + customY
            }
        }
    } else {
        when (edge) {
            LiquidPopoverEdge.Bottom,
            LiquidPopoverEdge.BottomStart,
            LiquidPopoverEdge.BottomEnd -> {
                val belowTop = anchorBounds.bottom + gapPx + customY
                val aboveTop = anchorBounds.top - gapPx - cardH + customY
                val spaceBelow = windowSize.height - screenMarginPx - belowTop
                val spaceAbove = (anchorBounds.top - gapPx) - screenMarginPx
                cardLeft = alignedX + customX
                cardTop = if (!autoFlip) {
                    belowTop
                } else {
                    when {
                        cardH <= spaceBelow -> belowTop
                        cardH <= spaceAbove -> aboveTop
                        spaceBelow >= spaceAbove -> belowTop
                        else -> aboveTop.coerceAtLeast(screenMarginPx)
                    }
                }
                clampVertically = false
            }
            LiquidPopoverEdge.Top,
            LiquidPopoverEdge.TopStart,
            LiquidPopoverEdge.TopEnd -> {
                val aboveTop = anchorBounds.top - gapPx - cardH + customY
                val belowTop = anchorBounds.bottom + gapPx + customY
                val spaceAbove = (anchorBounds.top - gapPx) - screenMarginPx
                val spaceBelow = windowSize.height - screenMarginPx - belowTop
                cardLeft = alignedX + customX
                cardTop = if (!autoFlip) {
                    aboveTop
                } else {
                    when {
                        cardH <= spaceAbove -> aboveTop
                        cardH <= spaceBelow -> belowTop
                        spaceAbove >= spaceBelow -> aboveTop.coerceAtLeast(screenMarginPx)
                        else -> belowTop
                    }
                }
                clampVertically = false
            }
            LiquidPopoverEdge.End -> {
                val endLeft = anchorBounds.right + gapPx + customX
                val startLeft = anchorBounds.left - gapPx - cardW + customX
                val spaceEnd = windowSize.width - screenMarginPx - endLeft
                val spaceStart = (anchorBounds.left - gapPx) - screenMarginPx
                cardLeft = if (!autoFlip) {
                    endLeft
                } else {
                    when {
                        cardW <= spaceEnd -> endLeft
                        cardW <= spaceStart -> startLeft
                        spaceEnd >= spaceStart -> endLeft
                        else -> startLeft
                    }
                }
                cardTop = centeredY + customY
                clampHorizontally = false
            }
            LiquidPopoverEdge.Start -> {
                val startLeft = anchorBounds.left - gapPx - cardW + customX
                val endLeft = anchorBounds.right + gapPx + customX
                val spaceStart = (anchorBounds.left - gapPx) - screenMarginPx
                val spaceEnd = windowSize.width - screenMarginPx - endLeft
                cardLeft = if (!autoFlip) {
                    startLeft
                } else {
                    when {
                        cardW <= spaceStart -> startLeft
                        cardW <= spaceEnd -> endLeft
                        spaceStart >= spaceEnd -> startLeft
                        else -> endLeft
                    }
                }
                cardTop = centeredY + customY
                clampHorizontally = false
            }
        }
    }

    if (clampHorizontally) {
        val maxLeft = (windowSize.width - screenMarginPx - cardW).coerceAtLeast(screenMarginPx)
        cardLeft = cardLeft.coerceIn(screenMarginPx, maxLeft)
    }
    if (clampVertically) {
        val maxTop = (windowSize.height - screenMarginPx - cardH).coerceAtLeast(screenMarginPx)
        cardTop = cardTop.coerceIn(screenMarginPx, maxTop)
    }
    return IntOffset(cardLeft, cardTop)
}

/**
 * Presents a [LiquidPopover] through Opalus Core's in-window `SurfaceHost` / [SurfaceController]
 * overlay stack, suspending until `dismiss(result)` is called or the user taps outside.
 *
 * Attach [Modifier.liquidPopoverAnchor] to the trigger to enable exact anchor positioning and
 * seamless `morphFromTrigger = true` handoff animations identical to the declarative [LiquidPopover].
 */
suspend fun <T> SurfaceController.showLiquidPopover(
    anchor: LiquidPopoverAnchorState? = null,
    edge: LiquidPopoverEdge = LiquidPopoverEdge.Bottom,
    morphFromTrigger: Boolean = true,
    autoFlip: Boolean = true,
    horizontalAlignment: Alignment.Horizontal? = null,
    alignment: Alignment = Alignment.Center,
    popupOffset: DpOffset = DpOffset.Zero,
    minWidth: Dp = 200.dp,
    maxWidth: Dp = 320.dp,
    cornerRadius: Dp = 26.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    isDark: Boolean? = null,
    colorScheme: LiquidColorScheme? = null,
    accessibility: LiquidAccessibility = LiquidAccessibility(),
    surfaceStyle: LiquidGlassStyle? = null,
    triggerSurfaceColor: Color = Color.Unspecified,
    backdrop: Backdrop? = null,
    content: @Composable ColumnScope.(dismiss: (T?) -> Unit) -> Unit
): T? = show(
    Surface.create<T> { state ->
        val scope = rememberCoroutineScope()
        val density = LocalDensity.current
        var shown by remember { mutableStateOf(false) }
        var isClosing by remember { mutableStateOf(false) }
        val hostBoundsHolder = remember { PopoverHostBoundsHolder() }
        val cardSizeHolder = remember { PopoverCardSizeHolder() }

        val hasAnchor = anchor != null &&
            anchor.boundsInRoot.width > 0f &&
            anchor.boundsInRoot.height > 0f
        val effectiveMorph = morphFromTrigger && hasAnchor
        val motion = rememberLiquidPopupMotion(
            expanded = shown,
            animateOnEnter = true,
            morphFromTrigger = effectiveMorph,
            animateCorners = false
        )

        fun dismissWith(result: T?) {
            if (isClosing) return
            isClosing = true
            shown = false
            scope.launch {
                state.hide()
                withTimeoutOrNull(360L) {
                    snapshotFlow { motion.isMounted }.first { !it }
                }
                if (anchor != null) {
                    anchor.handoffProvider = null
                    anchor.handoffProgress = 0f
                }
                state.resolve(result)
                state.close()
            }
        }

        LaunchedEffect(state.visible) {
            if (state.visible) {
                shown = true
            } else {
                dismissWith(null)
            }
        }

        DisposableEffect(anchor, effectiveMorph, motion) {
            if (anchor != null) {
                anchor.onAnchorDetached = { dismissWith(null) }
                anchor.handoffProvider = if (effectiveMorph) {
                    { liquidSmoothstep(0f, 0.34f, motion.settled) }
                } else {
                    null
                }
                if (!effectiveMorph) {
                    anchor.handoffProgress = 0f
                }
            }
            onDispose {
                if (anchor != null) {
                    anchor.handoffProvider = null
                    anchor.handoffProgress = 0f
                    anchor.onAnchorDetached = null
                }
            }
        }

        LiquidTheme(
            colorScheme = colorScheme ?: overlayColorScheme(isDark),
            fontFamily = io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidFontFamily.current,
            accessibility = accessibility,
            backdrop = backdrop,
            prewarmShaders = false
        ) {
            val themeIsDark = LiquidTheme.isDark
            val scheme = LocalLiquidColorScheme.current
            val accessibility = LocalLiquidAccessibility.current
            val resolvedBackdrop = backdrop ?: LocalLiquidBackdrop.current
            val cardShape = remember(cornerRadius) { RoundedRectangle(cornerRadius) }
            val gapPx = with(density) { 8.dp.roundToPx() }
            val screenMarginPx = with(density) { 8.dp.roundToPx() }
            val customX = with(density) { popupOffset.x.roundToPx() }
            val customY = with(density) { popupOffset.y.roundToPx() }
            val resolvedHorizontalAlignment = horizontalAlignment ?: if (effectiveMorph) {
                Alignment.Start
            } else {
                Alignment.CenterHorizontally
            }

            val resolvedStyle = (surfaceStyle ?: liquidPopupStyle(themeIsDark)).resolveForSurface(accessibility)
            val effectiveTriggerColor = if (effectiveMorph) triggerSurfaceColor else Color.Unspecified
            val surfaceMorph = remember(effectiveTriggerColor, themeIsDark, motion) {
                LiquidSurfaceMorph(effectiveTriggerColor, themeIsDark) { motion.settled }
            }

            fun resolveFrame(targetW: Int, targetH: Int): LiquidPopupFrame {
                val safeW = targetW.coerceAtLeast(1)
                val safeH = targetH.coerceAtLeast(1)
                val hostW = hostBoundsHolder.size.width.coerceAtLeast(safeW)
                val hostH = hostBoundsHolder.size.height.coerceAtLeast(safeH)
                val targetTopLeft: IntOffset
                val effectiveAnchorRect: Rect
                val activeAnchor = anchor?.takeIf { it.boundsInRoot.width > 0f && it.boundsInRoot.height > 0f }
                if (activeAnchor != null) {
                    val localAnchor = activeAnchor.boundsInRoot.translate(-hostBoundsHolder.originInRoot)
                    val anchorIntRect = IntRect(
                        left = localAnchor.left.roundToInt(),
                        top = localAnchor.top.roundToInt(),
                        right = localAnchor.right.roundToInt(),
                        bottom = localAnchor.bottom.roundToInt()
                    )
                    targetTopLeft = calculatePopoverCardTopLeft(
                        anchorBounds = anchorIntRect,
                        windowSize = IntSize(hostW, hostH),
                        cardW = safeW,
                        cardH = safeH,
                        edge = edge,
                        morphFromTrigger = effectiveMorph,
                        autoFlip = autoFlip,
                        resolvedHorizontalAlignment = resolvedHorizontalAlignment,
                        gapPx = gapPx,
                        screenMarginPx = screenMarginPx,
                        customX = customX,
                        customY = customY
                    )
                    effectiveAnchorRect = localAnchor
                } else {
                    val aligned = alignment.align(
                        size = IntSize(safeW, safeH),
                        space = IntSize(hostW, hostH),
                        layoutDirection = LayoutDirection.Ltr
                    )
                    targetTopLeft = IntOffset(aligned.x + customX, aligned.y + customY)
                    val cx = targetTopLeft.x + safeW / 2f
                    val cy = targetTopLeft.y + safeH / 2f
                    effectiveAnchorRect = Rect(cx - 24f, cy - 24f, cx + 24f, cy + 24f)
                }
                val targetRect = Rect(
                    targetTopLeft.x.toFloat(),
                    targetTopLeft.y.toFloat(),
                    (targetTopLeft.x + safeW).toFloat(),
                    (targetTopLeft.y + safeH).toFloat()
                )
                return motion.computeFrame(
                    anchor = effectiveAnchorRect,
                    target = targetRect,
                    morphFromTrigger = effectiveMorph,
                    density = density.density
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { coords ->
                        if (coords.isAttached) {
                            hostBoundsHolder.originInRoot = coords.positionInRoot()
                            hostBoundsHolder.size = coords.size
                        }
                    }
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .pointerInput(Unit) {
                            detectTapGestures { dismissWith(null) }
                        }
                )
                ResolvedLiquidGlassSurface(
                    modifier = Modifier
                        .graphicsLayer {
                            clip = false
                            compositingStrategy = CompositingStrategy.ModulateAlpha
                            if (hostBoundsHolder.size.width <= 0 || hostBoundsHolder.size.height <= 0) {
                                alpha = 0f
                            } else {
                                val frame = resolveFrame(cardSizeHolder.width, cardSizeHolder.height)
                                alpha = frame.surfaceAlpha
                                translationX = frame.platter.left
                                translationY = frame.platter.top
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { }
                        },
                    backdrop = resolvedBackdrop,
                    shape = cardShape,
                    effectiveStyle = resolvedStyle,
                    contentColor = scheme.onGlass,
                    accessibility = accessibility,
                    contentAlignment = Alignment.TopStart,
                    isolateBackdrop = true,
                    useOuterShadow = true,
                    morph = surfaceMorph
                ) {
                    Layout(
                        modifier = Modifier.clip(cardShape),
                        content = {
                            Column(
                                modifier = Modifier
                                    .widthIn(min = minWidth, max = maxWidth)
                                    .graphicsLayer {
                                        val frame = resolveFrame(cardSizeHolder.width, cardSizeHolder.height)
                                        alpha = frame.reveal
                                        scaleX = frame.contentScale
                                        scaleY = frame.contentScale
                                    }
                                    .padding(contentPadding),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                content { result -> dismissWith(result) }
                            }
                        }
                    ) { measurables, constraints ->
                        val placeable = measurables.first().measure(
                            constraints.copy(minWidth = 0, minHeight = 0)
                        )
                        val targetW = placeable.width
                        val targetH = placeable.height
                        cardSizeHolder.width = targetW
                        cardSizeHolder.height = targetH
                        val frame = resolveFrame(targetW, targetH)
                        val curW = frame.platter.width.roundToInt().coerceAtLeast(1)
                        val curH = frame.platter.height.roundToInt().coerceAtLeast(1)
                        layout(curW, curH) {
                            placeable.placeRelative((curW - targetW) / 2, (curH - targetH) / 2)
                        }
                    }
                }
            }
        }
    }
)
