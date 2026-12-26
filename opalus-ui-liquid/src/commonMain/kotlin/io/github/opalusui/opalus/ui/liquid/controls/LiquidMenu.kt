package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.github.opalusui.opalus.ui.liquid.foundation.liquidSmoothScale
import io.github.opalusui.opalus.ui.liquid.foundation.liquidSmoothstep
import io.github.opalusui.opalus.ui.liquid.foundation.rememberLiquidPopupMotion
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassOptics
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassVariant
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidSensoryFeedback
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.tanh

/**
 * Mirrors SwiftUI `.menuOrder(_:)`.
 */
enum class LiquidMenuOrder {
    /** Default platform order. */
    Automatic,

    /** Always preserve declared top-to-bottom order. */
    Fixed,

    /** Keep highest-priority items closest to the trigger edge. */
    Priority
}

/**
 * Mirrors SwiftUI `.menuActionDismissBehavior(_:)`.
 */
enum class LiquidMenuActionDismissBehavior {
    /** Dismiss the menu automatically after an action is triggered. */
    Automatic,

    /** Keep the menu open after an action is triggered (useful for multi-toggle menus). */
    Disabled
}

/**
 * Data model for an item inside [LiquidMenu], aligned with SwiftUI `Menu` actions,
 * `Section` headers, checkmarks, destructive roles, keyboard shortcuts, and nested submenus.
 */
@Immutable
data class LiquidMenuItem(
    val title: String,
    val subtitle: String? = null,
    val leadingIcon: (@Composable () -> Unit)? = null,
    val trailingLabel: String? = null,
    val selected: Boolean = false,
    val destructive: Boolean = false,
    val enabled: Boolean = true,
    val sectionHeader: String? = null,
    val subItems: List<LiquidMenuItem> = emptyList(),
    val dismissOnClick: Boolean? = null,
    val onClick: () -> Unit = {}
)

/**
 * 8-direction anchor specifying where a [LiquidMenu] originates and expands relative to its trigger.
 */
enum class LiquidMenuAnchor(
    val originX: Float,
    val originY: Float
) {
    TopStart(0.16f, 0f),
    TopCenter(0.50f, 0f),
    TopEnd(0.84f, 0f),
    CenterStart(0f, 0.50f),
    CenterEnd(1f, 0.50f),
    BottomStart(0.16f, 1f),
    BottomCenter(0.50f, 1f),
    BottomEnd(0.84f, 1f);

    internal val contentAlignment: Alignment
        get() = when (this) {
            TopStart -> Alignment.TopStart
            TopCenter -> Alignment.TopCenter
            TopEnd -> Alignment.TopEnd
            CenterStart -> Alignment.CenterStart
            CenterEnd -> Alignment.CenterEnd
            BottomStart -> Alignment.BottomStart
            BottomCenter -> Alignment.BottomCenter
            BottomEnd -> Alignment.BottomEnd
        }

    internal val horizontalFraction: Float
        get() = when (this) {
            TopStart, CenterStart, BottomStart -> 0f
            TopCenter, BottomCenter -> 0.5f
            TopEnd, CenterEnd, BottomEnd -> 1f
        }

    internal val verticalFraction: Float
        get() = when (this) {
            TopStart, TopCenter, TopEnd -> 0f
            CenterStart, CenterEnd -> 0.5f
            BottomStart, BottomCenter, BottomEnd -> 1f
        }

    internal val isBottomAnchored: Boolean
        get() = this == BottomStart || this == BottomCenter || this == BottomEnd

    internal val isCenterHorizontal: Boolean
        get() = this == CenterStart || this == CenterEnd
}

/**
 * Morphing iOS 26/27 Liquid Glass `Menu` aligned with SwiftUI `Menu("Title") { ... } primaryAction: { ... }`.
 *
 * Instead of spawning a detached popup out of thin air, the trigger pill **melts and morphs directly**
 * into the elevated Liquid Glass menu surface as one continuous glass body (interpolating exact width,
 * height, corner radius, and floating ambient drop shadow), and melts seamlessly back into the trigger
 * capsule on dismiss.
 *
 * Supports:
 * - Seamless trigger-to-menu liquid morphing with unclipped elevated drop shadow
 * - Interactive rubber-band drag deformation when expanded
 * - SwiftUI `primaryAction` (tap runs [primaryAction], long-press melts open the menu)
 * - SwiftUI `Section` headers, checkmarks, destructive role dividers, leading icons, trailing shortcut labels
 * - Inline drill-in nested submenus (`LiquidMenuItem.subItems`) with `‹ Back` navigation
 * - [LiquidMenuOrder] & [LiquidMenuActionDismissBehavior]
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LiquidMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    items: List<LiquidMenuItem>,
    modifier: Modifier = Modifier,
    header: String? = null,
    menuWidth: Dp = 240.dp,
    menuOrder: LiquidMenuOrder = LiquidMenuOrder.Automatic,
    dismissBehavior: LiquidMenuActionDismissBehavior = LiquidMenuActionDismissBehavior.Automatic,
    primaryAction: (() -> Unit)? = null,
    triggerStyle: LiquidButtonStyle = LiquidButtonStyle.Glass,
    triggerSize: LiquidButtonSize = LiquidButtonSize.Medium,
    triggerRole: LiquidButtonRole = LiquidButtonRole.Default,
    tint: Color = Color.Unspecified,
    surfaceStyle: LiquidGlassStyle? = null,
    morphFromTrigger: Boolean = true,
    anchor: LiquidMenuAnchor = LiquidMenuAnchor.TopStart,
    popupOffset: DpOffset = DpOffset.Zero,
    autoFlip: Boolean = true,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    trigger: @Composable () -> Unit
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val sensoryFeedback = LocalLiquidSensoryFeedback.current
    val resolvedTriggerSurfaceColor = when (triggerStyle) {
        LiquidButtonStyle.GlassProminent -> (
            when {
                tint != Color.Unspecified -> tint
                triggerRole == LiquidButtonRole.Destructive -> scheme.destructive
                else -> scheme.accent
            }
        ).copy(alpha = 0.98f)
        LiquidButtonStyle.Solid -> when {
            tint != Color.Unspecified -> tint.copy(alpha = 1f)
            !isDark -> Color(0xFFE5E5EA)
            else -> Color(0xFF2C2C2E)
        }
        LiquidButtonStyle.Tinted -> (if (tint != Color.Unspecified) tint else scheme.accent)
            .copy(alpha = if (!isDark) 0.15f else 0.24f)
        LiquidButtonStyle.Secondary -> if (!isDark) Color(0xFF787880).copy(alpha = 0.14f) else Color.White.copy(alpha = 0.14f)
        LiquidButtonStyle.Plain -> Color.Transparent
        LiquidButtonStyle.Glass, LiquidButtonStyle.Clear -> Color.Unspecified
    }
    val submenuStack = remember { mutableStateListOf<LiquidMenuItem>() }
    LaunchedEffect(expanded) {
        if (!expanded && submenuStack.isNotEmpty()) submenuStack.clear()
    }
    val orderedItems = remember(items, menuOrder) {
        when (menuOrder) {
            LiquidMenuOrder.Priority -> items.sortedByDescending { if (it.selected) 1 else 0 }
            LiquidMenuOrder.Fixed, LiquidMenuOrder.Automatic -> items
        }
    }
    val edge = when (anchor) {
        LiquidMenuAnchor.BottomStart, LiquidMenuAnchor.BottomCenter, LiquidMenuAnchor.BottomEnd -> LiquidPopoverEdge.Top
        LiquidMenuAnchor.CenterStart -> LiquidPopoverEdge.End
        LiquidMenuAnchor.CenterEnd -> LiquidPopoverEdge.Start
        LiquidMenuAnchor.TopStart, LiquidMenuAnchor.TopCenter, LiquidMenuAnchor.TopEnd -> LiquidPopoverEdge.Bottom
    }
    val horizontalAlignment = when (anchor) {
        LiquidMenuAnchor.TopStart, LiquidMenuAnchor.BottomStart, LiquidMenuAnchor.CenterStart -> Alignment.Start
        LiquidMenuAnchor.TopCenter, LiquidMenuAnchor.BottomCenter -> Alignment.CenterHorizontally
        LiquidMenuAnchor.TopEnd, LiquidMenuAnchor.BottomEnd, LiquidMenuAnchor.CenterEnd -> Alignment.End
    }
    val elevatedStyle = surfaceStyle ?: LiquidGlassDefaults.regular(
        isDark = isDark,
        tint = if (tint != Color.Unspecified) tint.copy(alpha = 0.04f) else Color.Unspecified,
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

    LiquidPopover(
        expanded = expanded,
        onDismissRequest = { onExpandedChange(false) },
        modifier = modifier,
        edge = edge,
        morphFromTrigger = morphFromTrigger,
        horizontalAlignment = horizontalAlignment,
        popupOffset = popupOffset,
        autoFlip = autoFlip,
        minWidth = menuWidth,
        maxWidth = menuWidth,
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(0.dp),
        backdrop = backdrop,
        surfaceStyle = elevatedStyle,
        triggerSurfaceColor = resolvedTriggerSurfaceColor,
        trigger = {
            Box(
                modifier = Modifier.then(
                    if (primaryAction != null) {
                        Modifier.combinedClickable(
                            enabled = true,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                sensoryFeedback(LiquidSensoryFeedback.Impact)
                                primaryAction()
                            },
                            onLongClick = {
                                sensoryFeedback(LiquidSensoryFeedback.Impact)
                                onExpandedChange(!expanded)
                            }
                        )
                    } else {
                        Modifier
                    }
                )
            ) {
                LiquidButton(
                    onClick = {
                        if (primaryAction != null) primaryAction() else onExpandedChange(!expanded)
                    },
                    enabled = true,
                    style = triggerStyle,
                    size = triggerSize,
                    role = triggerRole,
                    tint = tint,
                    backdrop = backdrop
                ) {
                    trigger()
                }
            }
        }
    ) {
        LiquidMenuPanelContent(
            rootHeader = header,
            rootItems = orderedItems,
            submenuStack = submenuStack,
            dismissBehavior = dismissBehavior,
            interactive = expanded,
            onDismissRequest = { onExpandedChange(false) }
        )
    }
}

/**
 * Backward-compatible standalone Liquid Glass menu popover overload.
 * Uses unclipped elevated ambient drop shadow and supports all SwiftUI [LiquidMenuItem] features.
 */
@Composable
fun LiquidMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    items: List<LiquidMenuItem>,
    modifier: Modifier = Modifier,
    header: String? = null,
    width: Dp = 240.dp,
    menuOrder: LiquidMenuOrder = LiquidMenuOrder.Automatic,
    dismissBehavior: LiquidMenuActionDismissBehavior = LiquidMenuActionDismissBehavior.Automatic,
    surfaceStyle: LiquidGlassStyle? = null,
    anchor: LiquidMenuAnchor = LiquidMenuAnchor.TopStart,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val submenuStack = remember { mutableStateListOf<LiquidMenuItem>() }
    val orderedItems = remember(items, menuOrder) {
        when (menuOrder) {
            LiquidMenuOrder.Priority -> items.sortedByDescending { if (it.selected) 1 else 0 }
            LiquidMenuOrder.Fixed, LiquidMenuOrder.Automatic -> items
        }
    }

    LaunchedEffect(expanded) {
        if (!expanded && submenuStack.isNotEmpty()) submenuStack.clear()
    }

    val elevatedStyle = surfaceStyle ?: LiquidGlassDefaults.regular(
        isDark = isDark,
        interactive = true,
        surfaceColor = if (!isDark) Color.White.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.22f),
        borderColor = if (!isDark) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.28f),
        optics = LiquidGlassOptics(
            blurRadius = 22.dp,
            refractionHeight = 24.dp,
            refractionAmount = 28.dp,
            depthEffect = true,
            chromaticAberration = true,
            adaptiveLuminance = true,
            highlightAlpha = if (!isDark) 0.56f else 0.44f,
            shadowRadius = 26.dp,
            shadowOffsetY = 10.dp,
            shadowAlpha = if (!isDark) 0.18f else 0.32f,
            innerShadowRadius = 0.dp,
            innerShadowAlpha = 0f,
            borderWidth = 0.5.dp
        )
    )

    // Multi-spring liquid capsule-to-card choreography modeled after mochi-compose & iOS 26/27
    val density = LocalDensity.current
    val densityPx = density.density
    val motion = rememberLiquidPopupMotion(expanded, morphFromTrigger = false)
    val stagePadDp = 18.dp
    val stagePadPx = with(density) { stagePadDp.roundToPx() }
    val sizeHolder = remember { IntArray(2) }

    if (expanded || motion.isMounted) {
        val menuShape = remember { RoundedRectangle(24.dp) }
        val frostProgress = liquidSmoothstep(0.06f, 0.72f, motion.settled)
        val shadowProgress = liquidSmoothstep(0.28f, 0.92f, motion.settled)
        val animatedStyle = elevatedStyle.copy(
            borderColor = elevatedStyle.borderColor.copy(alpha = elevatedStyle.borderColor.alpha * frostProgress),
            optics = elevatedStyle.optics.copy(
                blurRadius = elevatedStyle.optics.blurRadius * frostProgress,
                refractionHeight = elevatedStyle.optics.refractionHeight * frostProgress,
                refractionAmount = elevatedStyle.optics.refractionAmount * frostProgress,
                highlightAlpha = elevatedStyle.optics.highlightAlpha * frostProgress,
                shadowAlpha = elevatedStyle.optics.shadowAlpha * shadowProgress,
                shadowRadius = elevatedStyle.optics.shadowRadius * shadowProgress
            )
        )

        fun resolveStandaloneFrame(targetW: Int, targetH: Int): io.github.opalusui.opalus.ui.liquid.foundation.LiquidPopupFrame {
            val safeW = targetW.coerceAtLeast(1)
            val safeH = targetH.coerceAtLeast(1)
            val targetRect = Rect(
                stagePadPx.toFloat(),
                stagePadPx.toFloat(),
                (stagePadPx + safeW).toFloat(),
                (stagePadPx + safeH).toFloat()
            )
            val seedSize = (36f * densityPx).coerceAtMost(minOf(safeW, safeH).toFloat()).coerceAtLeast(1f)
            val half = seedSize / 2f
            val ax = lerp(targetRect.left + half, (targetRect.right - half).coerceAtLeast(targetRect.left + half), anchor.originX)
            val ay = lerp(targetRect.top + half, (targetRect.bottom - half).coerceAtLeast(targetRect.top + half), anchor.originY)
            val seedAnchor = Rect(ax - half, ay - half, ax + half, ay + half)
            return motion.computeFrame(
                anchor = seedAnchor,
                target = targetRect,
                morphFromTrigger = false,
                density = densityPx
            )
        }

        Layout(
            modifier = modifier,
            content = {
                LiquidGlassSurface(
                    modifier = Modifier.graphicsLayer {
                        clip = false
                        val frame = resolveStandaloneFrame(sizeHolder[0], sizeHolder[1])
                        alpha = frame.surfaceAlpha
                        translationX = frame.platter.left
                        translationY = frame.platter.top
                    },
                    backdrop = backdrop,
                    shape = menuShape,
                    style = animatedStyle,
                    contentColor = scheme.onGlass,
                    accessibility = accessibility,
                    contentAlignment = Alignment.TopStart,
                    isolateBackdrop = true
                ) {
                    Layout(
                        modifier = Modifier.clip(menuShape),
                        content = {
                            Box(
                                modifier = Modifier
                                    .width(width)
                                    .graphicsLayer {
                                        val frame = resolveStandaloneFrame(sizeHolder[0], sizeHolder[1])
                                        alpha = frame.reveal
                                        scaleX = frame.contentScale
                                        scaleY = frame.contentScale
                                    }
                            ) {
                                LiquidMenuPanelContent(
                                    rootHeader = header,
                                    rootItems = orderedItems,
                                    submenuStack = submenuStack,
                                    dismissBehavior = dismissBehavior,
                                    interactive = expanded,
                                    onDismissRequest = onDismissRequest
                                )
                            }
                        }
                    ) { measurables, constraints ->
                        val placeable = measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
                        val targetW = placeable.width
                        val targetH = placeable.height
                        sizeHolder[0] = targetW
                        sizeHolder[1] = targetH
                        val frame = resolveStandaloneFrame(targetW, targetH)
                        val curW = frame.platter.width.roundToInt().coerceAtLeast(1)
                        val curH = frame.platter.height.roundToInt().coerceAtLeast(1)
                        layout(curW, curH) {
                            placeable.placeRelative((curW - targetW) / 2, (curH - targetH) / 2)
                        }
                    }
                }
            }
        ) { measurables, constraints ->
            val surfacePlaceable = measurables.first().measure(constraints.copy(minWidth = 0, minHeight = 0))
            val tW = if (sizeHolder[0] > 0) sizeHolder[0] else surfacePlaceable.width
            val tH = if (sizeHolder[1] > 0) sizeHolder[1] else surfacePlaceable.height
            layout(tW + stagePadPx * 2, tH + stagePadPx * 2) {
                surfacePlaceable.placeRelative(0, 0)
            }
        }
    }
}

@Composable
private fun LiquidMenuPanelContent(
    rootHeader: String?,
    rootItems: List<LiquidMenuItem>,
    submenuStack: MutableList<LiquidMenuItem>,
    dismissBehavior: LiquidMenuActionDismissBehavior,
    interactive: Boolean,
    flowProgress: Float = 1f,
    onDismissRequest: () -> Unit
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val sensoryFeedback = LocalLiquidSensoryFeedback.current
    val dividerColor = if (!isDark) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.14f)
    val accentActionColor = if (isDark) scheme.onGlass.copy(alpha = 0.92f) else scheme.accent
    val itemShape = RoundedCornerShape(20.dp) // Concentric: 26.dp outer - 6.dp uniform padding

    val currentSubmenu = submenuStack.lastOrNull()
    val activeHeader = currentSubmenu?.title ?: rootHeader
    val activeItems = currentSubmenu?.subItems ?: rootItems

    AnimatedContent(
        targetState = currentSubmenu?.title to activeItems,
        transitionSpec = {
            fadeIn(spring(stiffness = 460f)) togetherWith fadeOut(spring(stiffness = 520f))
        },
        label = "LiquidMenuSubmenuContent"
    ) { (_, displayedItems) ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (currentSubmenu != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(itemShape)
                        .clickable(
                            enabled = interactive,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            sensoryFeedback(LiquidSensoryFeedback.Selection)
                            if (submenuStack.isNotEmpty()) submenuStack.removeAt(submenuStack.lastIndex)
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "‹",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentActionColor
                    )
                    Text(
                        text = activeHeader ?: "Back",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onGlassSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.6.dp)
                        .background(dividerColor)
                )
            } else if (activeHeader != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = activeHeader,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onGlassSecondary.copy(alpha = 0.78f)
                    )
                    Text(
                        text = "Done",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentActionColor,
                        modifier = Modifier.clickable(
                            enabled = interactive,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            sensoryFeedback(LiquidSensoryFeedback.Selection)
                            onDismissRequest()
                        }
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.6.dp)
                        .background(dividerColor)
                )
            }

            displayedItems.forEachIndexed { index, item ->
                if (item.sectionHeader != null) {
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .height(0.6.dp)
                                .background(dividerColor)
                        )
                    }
                    Text(
                        text = item.sectionHeader,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onGlassSecondary.copy(alpha = 0.72f),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                val itemColor = when {
                    !item.enabled -> scheme.onGlassSecondary.copy(alpha = 0.38f)
                    item.destructive -> scheme.destructive
                    else -> scheme.onGlass
                }
                val isSubmenu = item.subItems.isNotEmpty()
                var isHovered by remember(item.title) { mutableStateOf(false) }
                val hoverAlpha by animateFloatAsState(
                    targetValue = if (isHovered && interactive && item.enabled) 1f else 0f,
                    animationSpec = spring(stiffness = 520f),
                    label = "LiquidMenuItemHover"
                )
                val hoverFill = if (isDark) {
                    Color.White.copy(alpha = 0.14f * hoverAlpha)
                } else {
                    Color.Black.copy(alpha = 0.07f * hoverAlpha)
                }

                // Waterfall stagger so rows cascade smoothly downward behind the pouring glass meniscus
                val rowStart = (0.14f + index * 0.065f).coerceAtMost(0.55f)
                val rowFlow = ((flowProgress - rowStart) / (1f - rowStart).coerceAtLeast(0.25f)).coerceIn(0f, 1f)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = rowFlow
                            translationY = -(1f - rowFlow) * 10.dp.toPx()
                        }
                        .clip(itemShape)
                        .background(hoverFill, itemShape)
                        .pointerInput(interactive, item.enabled) {
                            awaitPointerEventScope {
                                while (true) {
                                    val ev = awaitPointerEvent(PointerEventPass.Main)
                                    when (ev.type) {
                                        PointerEventType.Enter -> isHovered = true
                                        PointerEventType.Exit -> isHovered = false
                                    }
                                }
                            }
                        }
                        .liquidInteractivePress(
                            enabled = interactive && item.enabled,
                            physics = LiquidButtonDefaults.physics(),
                            shape = itemShape
                        )
                        .clickable(
                            enabled = interactive && item.enabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            sensoryFeedback(
                                if (item.destructive) LiquidSensoryFeedback.Warning
                                else LiquidSensoryFeedback.Selection
                            )
                            if (isSubmenu) {
                                submenuStack.add(item)
                            } else {
                                item.onClick()
                                val shouldDismiss = item.dismissOnClick
                                    ?: (dismissBehavior == LiquidMenuActionDismissBehavior.Automatic)
                                if (shouldDismiss) {
                                    onDismissRequest()
                                }
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (item.leadingIcon != null) {
                        Box(contentAlignment = Alignment.Center) {
                            item.leadingIcon.invoke()
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            fontSize = 14.sp,
                            fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = itemColor
                        )
                        if (item.subtitle != null) {
                            Text(
                                text = item.subtitle,
                                fontSize = 11.sp,
                                color = scheme.onGlassSecondary.copy(alpha = 0.72f)
                            )
                        }
                    }

                    if (item.trailingLabel != null) {
                        Text(
                            text = item.trailingLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = scheme.onGlassSecondary.copy(alpha = 0.65f)
                        )
                    }

                    if (isSubmenu) {
                        Text(
                            text = "›",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onGlassSecondary.copy(alpha = 0.72f)
                        )
                    } else if (item.selected) {
                        Spacer(modifier = Modifier.width(2.dp))
                        Canvas(modifier = Modifier.size(14.dp)) {
                            val stroke = 2.dp.toPx()
                            val checkColor = if (item.destructive) scheme.destructive else accentActionColor
                            drawLine(
                                color = checkColor,
                                start = Offset(size.width * 0.14f, size.height * 0.54f),
                                end = Offset(size.width * 0.42f, size.height * 0.82f),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = checkColor,
                                start = Offset(size.width * 0.42f, size.height * 0.82f),
                                end = Offset(size.width * 0.88f, size.height * 0.20f),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                if (index < displayedItems.lastIndex &&
                    displayedItems[index + 1].destructive &&
                    !item.destructive &&
                    displayedItems[index + 1].sectionHeader == null
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .height(0.6.dp)
                            .background(dividerColor)
                    )
                }
            }
        }
    }
}
