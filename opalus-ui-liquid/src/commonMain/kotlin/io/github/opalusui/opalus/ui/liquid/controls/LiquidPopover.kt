package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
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
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidColorSchemeDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassOptics
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidSensoryFeedback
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

private class PopoverCardSizeHolder(
    var width: Int = 0,
    var height: Int = 0
)

private class PopoverAnchorHolder(
    var rect: Rect = Rect.Zero
)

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
    val childRetreat by animateFloatAsState(
        targetValue = if (myLayerNode.hasOpenChild) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 360f, visibilityThreshold = 0.001f),
        label = "LiquidPopoverChildRetreat"
    )
    val motion = rememberLiquidPopupMotion(expanded, morphFromTrigger = morphFromTrigger)
    var anchorSize by remember { mutableStateOf(IntSize.Zero) }
    val anchorHolder = remember { PopoverAnchorHolder() }
    val cardSizeHolder = remember { PopoverCardSizeHolder() }

    // Crisp frosted iOS 26/27 Liquid Glass default for high legibility over busy backgrounds
    val resolvedStyle = surfaceStyle ?: LiquidGlassDefaults.regular(
        isDark = isDark,
        interactive = true,
        surfaceColor = if (!isDark) Color.White.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.22f),
        borderColor = if (!isDark) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.28f),
        optics = LiquidGlassOptics(
            blurRadius = 22.dp,
            refractionHeight = 20.dp,
            refractionAmount = 22.dp,
            depthEffect = true,
            chromaticAberration = true,
            adaptiveLuminance = true,
            highlightAlpha = if (!isDark) 0.56f else 0.44f,
            shadowRadius = 26.dp,
            shadowOffsetY = 8.dp,
            shadowAlpha = if (!isDark) 0.18f else 0.32f,
            innerShadowRadius = 0.dp,
            innerShadowAlpha = 0f,
            borderWidth = 0.5.dp
        )
    )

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
                .onSizeChanged { anchorSize = it }
                .graphicsLayer {
                    val handoff = if (morphFromTrigger) {
                        liquidSmoothstep(0f, 0.34f, motion.settled)
                    } else {
                        0f
                    }
                    alpha = 1f - handoff
                    val s = lerp(1f, 0.88f, handoff)
                    scaleX = s
                    scaleY = s
                }
        ) {
            trigger()
        }

        if (expanded || motion.isMounted) {
            val frostProgress = liquidSmoothstep(0.06f, 0.72f, motion.settled)
            val colorMorph = liquidSmoothstep(0.06f, 0.62f, motion.settled)
            val shadowProgress = liquidSmoothstep(0.28f, 0.92f, motion.settled)
            val morphedSurfaceColor = if (morphFromTrigger && triggerSurfaceColor != Color.Unspecified) {
                lerpColor(triggerSurfaceColor, resolvedStyle.surfaceColor, colorMorph)
            } else {
                resolvedStyle.surfaceColor.copy(
                    alpha = resolvedStyle.surfaceColor.alpha * liquidSmoothstep(0f, 0.45f, motion.settled)
                )
            }
            val baseTargetSolid = when {
                resolvedStyle.solidFallbackColor != Color.Unspecified -> resolvedStyle.solidFallbackColor
                resolvedStyle.surfaceColor.alpha >= 0.7f -> resolvedStyle.surfaceColor.copy(alpha = 1f)
                !isDark -> Color.White
                else -> Color(0xFF1C1C1E)
            }
            val morphedSolidFallback = if (morphFromTrigger && triggerSurfaceColor != Color.Unspecified) {
                lerpColor(triggerSurfaceColor.copy(alpha = 1f), baseTargetSolid, colorMorph)
            } else {
                resolvedStyle.solidFallbackColor
            }
            val animatedStyle = resolvedStyle.copy(
                surfaceColor = morphedSurfaceColor,
                solidFallbackColor = morphedSolidFallback,
                borderColor = resolvedStyle.borderColor.copy(alpha = resolvedStyle.borderColor.alpha * frostProgress),
                optics = resolvedStyle.optics.copy(
                    blurRadius = resolvedStyle.optics.blurRadius * frostProgress,
                    refractionHeight = resolvedStyle.optics.refractionHeight * frostProgress,
                    refractionAmount = resolvedStyle.optics.refractionAmount * frostProgress,
                    highlightAlpha = resolvedStyle.optics.highlightAlpha * frostProgress,
                    shadowAlpha = resolvedStyle.optics.shadowAlpha * shadowProgress,
                    shadowRadius = resolvedStyle.optics.shadowRadius * shadowProgress
                )
            )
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
                        targetRect.left + anchorSize.width.coerceAtLeast(1),
                        targetRect.top + anchorSize.height.coerceAtLeast(1)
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
                            LiquidGlassSurface(
                                modifier = Modifier
                                    .graphicsLayer {
                                        clip = false
                                        val frame = resolveFrame(cardSizeHolder.width, cardSizeHolder.height)
                                        val retreatScale = 1f - 0.035f * childRetreat
                                        alpha = frame.surfaceAlpha
                                        scaleX = retreatScale
                                        scaleY = retreatScale
                                        translationX = frame.platter.left
                                        translationY = frame.platter.top
                                    }
                                    .pointerInput(Unit) {
                                        detectTapGestures { }
                                    },
                                backdrop = backdrop,
                                shape = cardShape,
                                style = animatedStyle,
                                contentColor = scheme.onGlass,
                                accessibility = accessibility,
                                contentAlignment = Alignment.TopStart,
                                isolateBackdrop = true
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
    val sensoryFeedback = LocalLiquidSensoryFeedback.current

    val liftProgress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f, visibilityThreshold = 0.001f),
        label = "LiquidContextMenuLift"
    )

    val listRows = remember(actions) {
        actions.map { action ->
            LiquidListRow(
                title = action.title,
                subtitle = action.subtitle,
                destructive = action.role == LiquidButtonRole.Destructive,
                enabled = action.enabled,
                leading = action.leadingIcon,
                trailing = action.trailingIcon,
                onClick = {
                    expanded = false
                    action.onClick()
                }
            )
        }
    }

    LiquidPopover(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        modifier = modifier,
        edge = LiquidPopoverEdge.Bottom,
        morphFromTrigger = false,
        popupOffset = popupOffset,
        minWidth = menuWidth,
        maxWidth = menuWidth + 40.dp,
        cornerRadius = 24.dp,
        backdrop = backdrop,
        surfaceStyle = surfaceStyle,
        trigger = {
            Box(
                modifier = Modifier
                    .liquidSmoothScale(
                        scaleX = { 1f + 0.035f * liftProgress },
                        scaleY = { 1f + 0.035f * liftProgress },
                        alwaysRaster = true
                    )
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = {
                                sensoryFeedback(LiquidSensoryFeedback.Impact)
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
                                    sensoryFeedback(LiquidSensoryFeedback.Impact)
                                    expanded = true
                                }
                            }
                        }
                    }
            ) {
                content()
            }
        }
    ) {
        LiquidList(
            rows = listRows,
            header = header,
            surfaceStyle = LiquidGlassDefaults.identity(),
            shape = RoundedRectangle(14.dp)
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
    .graphicsLayer {
        val h = state.handoffProgress.coerceIn(0f, 1f)
        alpha = 1f - h
        val s = lerp(1f, 0.88f, h)
        scaleX = s
        scaleY = s
    }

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
    isDark: Boolean = true,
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
        var hostOriginInRoot by remember { mutableStateOf(Offset.Zero) }
        var hostSize by remember { mutableStateOf(IntSize.Zero) }
        val cardSizeHolder = remember { PopoverCardSizeHolder() }

        val hasAnchor = anchor != null &&
            anchor.boundsInRoot.width > 0f &&
            anchor.boundsInRoot.height > 0f
        val effectiveMorph = morphFromTrigger && hasAnchor
        val motion = rememberLiquidPopupMotion(
            expanded = shown,
            animateOnEnter = true,
            morphFromTrigger = effectiveMorph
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

        LaunchedEffect(anchor, effectiveMorph) {
            if (anchor != null && effectiveMorph) {
                snapshotFlow { motion.settled }.collect { settled ->
                    anchor.handoffProgress = liquidSmoothstep(0f, 0.34f, settled)
                }
            } else if (anchor != null) {
                anchor.handoffProgress = 0f
            }
        }
        DisposableEffect(anchor, effectiveMorph) {
            if (anchor != null) {
                anchor.onAnchorDetached = { dismissWith(null) }
            }
            onDispose {
                if (anchor != null) {
                    anchor.handoffProgress = 0f
                    anchor.onAnchorDetached = null
                }
            }
        }

        LiquidTheme(
            isDark = isDark,
            colorScheme = colorScheme ?: if (isDark) LiquidColorSchemeDefaults.dark() else LiquidColorSchemeDefaults.light(),
            accessibility = accessibility,
            backdrop = backdrop
        ) {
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

            val resolvedStyle = surfaceStyle ?: LiquidGlassDefaults.regular(
                isDark = isDark,
                interactive = true,
                surfaceColor = if (!isDark) Color.White.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.22f),
                borderColor = if (!isDark) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.28f),
                optics = LiquidGlassOptics(
                    blurRadius = 22.dp,
                    refractionHeight = 20.dp,
                    refractionAmount = 22.dp,
                    depthEffect = true,
                    chromaticAberration = true,
                    adaptiveLuminance = true,
                    highlightAlpha = if (!isDark) 0.56f else 0.44f,
                    shadowRadius = 26.dp,
                    shadowOffsetY = 8.dp,
                    shadowAlpha = if (!isDark) 0.18f else 0.32f,
                    innerShadowRadius = 0.dp,
                    innerShadowAlpha = 0f,
                    borderWidth = 0.5.dp
                )
            )
            val frostProgress = liquidSmoothstep(0.06f, 0.72f, motion.settled)
            val colorMorph = liquidSmoothstep(0.06f, 0.62f, motion.settled)
            val shadowProgress = liquidSmoothstep(0.28f, 0.92f, motion.settled)
            val morphedSurfaceColor = if (effectiveMorph && triggerSurfaceColor != Color.Unspecified) {
                lerpColor(triggerSurfaceColor, resolvedStyle.surfaceColor, colorMorph)
            } else {
                resolvedStyle.surfaceColor.copy(
                    alpha = resolvedStyle.surfaceColor.alpha * liquidSmoothstep(0f, 0.45f, motion.settled)
                )
            }
            val baseTargetSolid = when {
                resolvedStyle.solidFallbackColor != Color.Unspecified -> resolvedStyle.solidFallbackColor
                resolvedStyle.surfaceColor.alpha >= 0.7f -> resolvedStyle.surfaceColor.copy(alpha = 1f)
                !isDark -> Color.White
                else -> Color(0xFF1C1C1E)
            }
            val morphedSolidFallback = if (effectiveMorph && triggerSurfaceColor != Color.Unspecified) {
                lerpColor(triggerSurfaceColor.copy(alpha = 1f), baseTargetSolid, colorMorph)
            } else {
                resolvedStyle.solidFallbackColor
            }
            val animatedStyle = resolvedStyle.copy(
                surfaceColor = morphedSurfaceColor,
                solidFallbackColor = morphedSolidFallback,
                borderColor = resolvedStyle.borderColor.copy(alpha = resolvedStyle.borderColor.alpha * frostProgress),
                optics = resolvedStyle.optics.copy(
                    blurRadius = resolvedStyle.optics.blurRadius * frostProgress,
                    refractionHeight = resolvedStyle.optics.refractionHeight * frostProgress,
                    refractionAmount = resolvedStyle.optics.refractionAmount * frostProgress,
                    highlightAlpha = resolvedStyle.optics.highlightAlpha * frostProgress,
                    shadowAlpha = resolvedStyle.optics.shadowAlpha * shadowProgress,
                    shadowRadius = resolvedStyle.optics.shadowRadius * shadowProgress
                )
            )

            fun resolveFrame(targetW: Int, targetH: Int): LiquidPopupFrame {
                val safeW = targetW.coerceAtLeast(1)
                val safeH = targetH.coerceAtLeast(1)
                val hostW = hostSize.width.coerceAtLeast(safeW)
                val hostH = hostSize.height.coerceAtLeast(safeH)
                val targetTopLeft: IntOffset
                val effectiveAnchorRect: Rect
                val activeAnchor = anchor?.takeIf { it.boundsInRoot.width > 0f && it.boundsInRoot.height > 0f }
                if (activeAnchor != null) {
                    val localAnchor = activeAnchor.boundsInRoot.translate(-hostOriginInRoot)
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
                            hostOriginInRoot = coords.positionInRoot()
                            hostSize = coords.size
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures { dismissWith(null) }
                    }
            ) {
                val ready = hostSize.width > 0 && hostSize.height > 0
                LiquidGlassSurface(
                    modifier = Modifier
                        .graphicsLayer {
                            clip = false
                            if (!ready) {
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
                    style = animatedStyle,
                    contentColor = scheme.onGlass,
                    accessibility = accessibility,
                    contentAlignment = Alignment.TopStart,
                    isolateBackdrop = true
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
