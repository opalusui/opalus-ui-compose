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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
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
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    trigger: @Composable () -> Unit
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val sensoryFeedback = LocalLiquidSensoryFeedback.current
    val scope = rememberCoroutineScope()

    if (!morphFromTrigger) {
        val triggerContent: @Composable () -> Unit = {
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
        val menuPopoverContent: @Composable () -> Unit = {
            LiquidMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) },
                items = items,
                header = header,
                width = menuWidth,
                menuOrder = menuOrder,
                dismissBehavior = dismissBehavior,
                surfaceStyle = surfaceStyle,
                anchor = anchor,
                backdrop = backdrop
            )
        }
        val hAlign = when (anchor.horizontalFraction) {
            0.5f -> Alignment.CenterHorizontally
            1f -> Alignment.End
            else -> Alignment.Start
        }
        if (anchor.isCenterHorizontal) {
            Row(
                modifier = modifier,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (anchor == LiquidMenuAnchor.CenterEnd) {
                    menuPopoverContent()
                    triggerContent()
                } else {
                    triggerContent()
                    menuPopoverContent()
                }
            }
        } else {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = hAlign
            ) {
                if (anchor.isBottomAnchored) {
                    menuPopoverContent()
                    triggerContent()
                } else {
                    triggerContent()
                    menuPopoverContent()
                }
            }
        }
        return
    }

    // Asymmetric two-axis liquid pour:
    // - Expand: width spreads out first while height pours downward like flowing water (subtle silky settle, no clamp jump)
    // - Collapse: height draws upward first while width rounds back into the trigger capsule (critically damped, ZERO end twitch!)
    val widthProgress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = if (expanded) {
            spring(dampingRatio = 0.84f, stiffness = 270f, visibilityThreshold = 0.0005f)
        } else {
            spring(dampingRatio = 0.98f, stiffness = 195f, visibilityThreshold = 0.0005f)
        },
        label = "LiquidMenuWidthPour"
    )
    val heightProgress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = if (expanded) {
            spring(dampingRatio = 0.80f, stiffness = 165f, visibilityThreshold = 0.0005f)
        } else {
            spring(dampingRatio = 0.98f, stiffness = 265f, visibilityThreshold = 0.0005f)
        },
        label = "LiquidMenuHeightPour"
    )
    val p = heightProgress.coerceIn(0f, 1f)
    val wP = widthProgress.coerceAtLeast(0f)
    val hP = heightProgress.coerceAtLeast(0f)

    // Submenu drill-in stack (resets cleanly once collapsed)
    val submenuStack = remember { mutableStateListOf<LiquidMenuItem>() }
    LaunchedEffect(expanded) {
        if (!expanded && submenuStack.isNotEmpty()) {
            submenuStack.clear()
        }
    }

    // Rubber-band drag deformation when expanded
    val pullXAnim = remember { Animatable(0f, 0.001f) }
    val pullYAnim = remember { Animatable(0f, 0.001f) }

    val cornerRadius = lerp(22f, 26f, p).dp
    val morphShape = RoundedRectangle(cornerRadius)
    val isRestingButton = !expanded && p <= 0.01f && wP <= 0.02f

    // Resolve the exact resting button style and expanded menu style so EVERY optical & color property
    // (surfaceColor, alpha, tint, blurRadius, refraction, highlight, shadow, border, text color)
    // interpolates continuously across p in [0f, 1f] with ZERO abrupt snaps.
    val effectiveTriggerStyle = when {
        triggerRole == LiquidButtonRole.Confirm && triggerStyle == LiquidButtonStyle.Glass -> LiquidButtonStyle.GlassProminent
        triggerRole == LiquidButtonRole.Cancel && triggerStyle == LiquidButtonStyle.GlassProminent -> LiquidButtonStyle.Glass
        else -> triggerStyle
    }
    val effectiveTriggerTint = when {
        tint != Color.Unspecified -> tint
        triggerRole == LiquidButtonRole.Destructive -> scheme.destructive
        else -> Color.Unspecified
    }
    val triggerColors = LiquidButtonDefaults.colors(
        isDark = isDark,
        accentColor = if (effectiveTriggerTint != Color.Unspecified) effectiveTriggerTint else scheme.accent
    )
    val startStyle = if (effectiveTriggerStyle == LiquidButtonStyle.Plain) {
        LiquidGlassStyle(
            variant = LiquidGlassVariant.Regular,
            surfaceColor = Color.Transparent,
            tint = Color.Unspecified,
            borderColor = Color.Transparent,
            optics = LiquidGlassOptics(
                blurRadius = 0.dp,
                refractionHeight = 0.dp,
                refractionAmount = 0.dp,
                depthEffect = false,
                chromaticAberration = false,
                adaptiveLuminance = false,
                highlightAlpha = 0f,
                shadowRadius = 0.dp,
                shadowOffsetY = 0.dp,
                shadowAlpha = 0f,
                innerShadowRadius = 0.dp,
                innerShadowAlpha = 0f,
                borderWidth = 0.dp
            ),
            interactive = false,
            dimmingScrim = false,
            solidFallbackColor = Color.Transparent
        )
    } else {
        resolveButtonGlassStyle(
            style = effectiveTriggerStyle,
            isDark = isDark,
            colors = triggerColors,
            optics = LiquidButtonDefaults.optics(isDark = isDark),
            tint = effectiveTriggerTint
        )
    }
    val endStyle = surfaceStyle ?: LiquidGlassDefaults.regular(
        isDark = isDark,
        tint = if (tint != Color.Unspecified) tint.copy(alpha = 0.04f) else Color.Unspecified,
        interactive = true,
        optics = LiquidGlassOptics(
            blurRadius = 7.5.dp,
            refractionHeight = 24.dp,
            refractionAmount = 28.dp,
            depthEffect = true,
            chromaticAberration = true,
            highlightAlpha = if (!isDark) 0.62f else 0.44f,
            shadowRadius = 26.dp,
            shadowOffsetY = 10.dp,
            shadowAlpha = if (!isDark) 0.14f else 0.34f,
            innerShadowRadius = 0.dp,
            innerShadowAlpha = 0f,
            borderWidth = 0.5.dp
        ),
        surfaceColor = if (!isDark) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.11f),
        borderColor = if (!isDark) Color.White.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.16f)
    )
    val isPlainTrigger = effectiveTriggerStyle == LiquidButtonStyle.Plain
    val surfaceP = if (isPlainTrigger) ((p - 0.38f) / 0.52f).coerceIn(0f, 1f) else p
    val visualP = if (isPlainTrigger) surfaceP * surfaceP else p
    val startTint = if (startStyle.tint == Color.Unspecified) Color.Transparent else startStyle.tint
    val endTint = if (endStyle.tint == Color.Unspecified) Color.Transparent else endStyle.tint
    val morphedTint = lerpColor(startTint, endTint, visualP)
    val bothSolid = startStyle.variant == LiquidGlassVariant.Solid && endStyle.variant == LiquidGlassVariant.Solid
    val morphedVariant = when {
        bothSolid -> LiquidGlassVariant.Solid
        isPlainTrigger && surfaceP <= 0.005f -> LiquidGlassVariant.Identity
        p >= 0.99f && endStyle.variant == LiquidGlassVariant.Solid -> LiquidGlassVariant.Solid
        else -> LiquidGlassVariant.Regular
    }
    val morphedOptics = LiquidGlassOptics(
        blurRadius = lerp(startStyle.optics.blurRadius.value, endStyle.optics.blurRadius.value, visualP).dp,
        refractionHeight = lerp(startStyle.optics.refractionHeight.value, endStyle.optics.refractionHeight.value, visualP).dp,
        refractionAmount = lerp(startStyle.optics.refractionAmount.value, endStyle.optics.refractionAmount.value, visualP).dp,
        depthEffect = if (isPlainTrigger) surfaceP > 0.35f else (endStyle.optics.depthEffect || startStyle.optics.depthEffect),
        chromaticAberration = !bothSolid && (if (isPlainTrigger) surfaceP > 0.45f else (endStyle.optics.chromaticAberration || startStyle.optics.chromaticAberration)),
        adaptiveLuminance = !bothSolid && (if (isPlainTrigger) surfaceP > 0.45f else (endStyle.optics.adaptiveLuminance || startStyle.optics.adaptiveLuminance)),
        highlightAlpha = lerp(startStyle.optics.highlightAlpha, endStyle.optics.highlightAlpha, visualP),
        shadowRadius = lerp(startStyle.optics.shadowRadius.value, endStyle.optics.shadowRadius.value, visualP).dp,
        shadowOffsetY = lerp(startStyle.optics.shadowOffsetY.value, endStyle.optics.shadowOffsetY.value, visualP).dp,
        shadowAlpha = lerp(startStyle.optics.shadowAlpha, endStyle.optics.shadowAlpha, visualP),
        innerShadowRadius = 0.dp,
        innerShadowAlpha = 0f,
        borderWidth = lerp(startStyle.optics.borderWidth.value, endStyle.optics.borderWidth.value, visualP).dp
    )
    val glassStyle = if (isRestingButton) {
        // Hand off 100% cleanly to the real LiquidButton trigger at rest (zero double-glass / double-border)
        LiquidGlassDefaults.identity()
    } else {
        LiquidGlassStyle(
            variant = morphedVariant,
            surfaceColor = lerpColor(startStyle.surfaceColor, endStyle.surfaceColor, visualP),
            tint = if (morphedTint.alpha <= 0.001f) Color.Unspecified else morphedTint,
            borderColor = lerpColor(startStyle.borderColor, endStyle.borderColor, visualP),
            optics = morphedOptics,
            interactive = !isPlainTrigger || surfaceP > 0.25f,
            dimmingScrim = false,
            solidFallbackColor = lerpColor(
                if (startStyle.solidFallbackColor != Color.Unspecified) startStyle.solidFallbackColor else startStyle.surfaceColor.copy(alpha = 1f),
                if (endStyle.solidFallbackColor != Color.Unspecified) endStyle.solidFallbackColor else endStyle.surfaceColor.copy(alpha = 1f),
                visualP
            )
        )
    }

    val orderedItems = remember(items, menuOrder) {
        when (menuOrder) {
            LiquidMenuOrder.Priority -> items.sortedByDescending { if (it.selected) 1 else 0 }
            LiquidMenuOrder.Fixed, LiquidMenuOrder.Automatic -> items
        }
    }

    LiquidGlassSurface(
        modifier = modifier
            .graphicsLayer {
                val px = pullXAnim.value * p
                val py = pullYAnim.value * p
                val absX = abs(px)
                val absY = abs(py)
                transformOrigin = TransformOrigin(anchor.originX, anchor.originY)
                scaleX = (1f + absX * 0.018f - absY * 0.010f).coerceIn(0.95f, 1.04f)
                scaleY = (1f + absY * 0.022f - absX * 0.010f).coerceIn(0.95f, 1.05f)
                translationX = px * 2.2.dp.toPx()
                translationY = py * 2.8.dp.toPx()
            }
            .pointerInput(expanded) {
                if (!expanded) return@pointerInput
                val pullScalePx = 88f * density
                awaitPointerEventScope {
                    var wasPressed = false
                    var downPos = Offset.Zero
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val active = event.changes.firstOrNull { it.pressed }
                        if (active != null) {
                            if (!wasPressed) {
                                wasPressed = true
                                downPos = active.position
                            } else {
                                val dx = active.position.x - downPos.x
                                val dy = active.position.y - downPos.y
                                val normX = tanh((dx / pullScalePx).toDouble()).toFloat()
                                val normY = tanh((dy / pullScalePx).toDouble()).toFloat()
                                scope.launch {
                                    pullXAnim.animateTo(normX, spring(dampingRatio = 0.44f, stiffness = 175f))
                                }
                                scope.launch {
                                    pullYAnim.animateTo(normY, spring(dampingRatio = 0.44f, stiffness = 175f))
                                }
                            }
                        } else if (wasPressed) {
                            wasPressed = false
                            scope.launch {
                                pullXAnim.animateTo(0f, spring(dampingRatio = 0.34f, stiffness = 210f))
                            }
                            scope.launch {
                                pullYAnim.animateTo(0f, spring(dampingRatio = 0.34f, stiffness = 210f))
                            }
                        }
                    }
                }
            },
        backdrop = backdrop,
        shape = morphShape,
        style = glassStyle,
        contentColor = scheme.onGlass,
        accessibility = accessibility,
        contentAlignment = anchor.contentAlignment,
        isolateBackdrop = true
    ) {
        // Clip ONLY inner content during the morph so the outer LiquidGlassSurface drop shadow is NEVER clipped!
        Box(
            modifier = Modifier
                .then(if (isRestingButton) Modifier else Modifier.clip(morphShape))
                .drawBehind {
                    if (!isRestingButton && !bothSolid) {
                        val sheenFactor = when {
                            isPlainTrigger -> visualP
                            endStyle.variant == LiquidGlassVariant.Solid -> (1f - p)
                            else -> 1f
                        }
                        if (sheenFactor > 0.01f) {
                            // Subtle internal liquid caustic sheen along top-left glass meniscus
                            drawRect(
                                brush = Brush.linearGradient(
                                    0.0f to Color.White.copy(alpha = (if (!isDark) 0.14f else 0.08f) * sheenFactor),
                                    0.38f to Color.Transparent,
                                    1.0f to Color.White.copy(alpha = (if (!isDark) 0.05f else 0.03f) * sheenFactor),
                                    start = Offset.Zero,
                                    end = Offset(size.width, size.height)
                                )
                            )
                        }
                    }
                }
        ) {
            Layout(
                content = {
                    // Slot 0: Genuine LiquidButton at rest (p <= 0.01f); lightweight trigger label only during morph
                    // so there is NEVER a second LiquidGlassSurface drawn on top (eliminates collapse ghosting / 重影!)
                    val triggerAlpha = (1f - (p / 0.28f)).coerceIn(0f, 1f)
                    if (isRestingButton) {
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
                                            onExpandedChange(true)
                                        }
                                    )
                                } else {
                                    Modifier
                                }
                            )
                        ) {
                            LiquidButton(
                                onClick = {
                                    if (primaryAction != null) {
                                        primaryAction()
                                    } else {
                                        onExpandedChange(true)
                                    }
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
                    } else {
                        val triggerDims = LiquidButtonDefaults.dimensions(triggerSize)
                        val startTextColor = resolveButtonContentColor(
                            style = effectiveTriggerStyle,
                            colors = triggerColors,
                            role = triggerRole,
                            tint = effectiveTriggerTint
                        )
                        val triggerContentColor = lerpColor(
                            startTextColor,
                            scheme.onGlass,
                            (p / 0.35f).coerceIn(0f, 1f)
                        )
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    alpha = triggerAlpha
                                    val hopT = (p / 0.38f).coerceIn(0f, 1f)
                                    val s = lerp(1f, if (isPlainTrigger) 0.90f else 0.94f, hopT)
                                    scaleX = s
                                    scaleY = s
                                    if (isPlainTrigger) {
                                        val hopYDir = if (anchor.isBottomAnchored) -1f else if (anchor.isCenterHorizontal) 0f else 1f
                                        val hopXDir = when (anchor) {
                                            LiquidMenuAnchor.CenterStart -> 1f
                                            LiquidMenuAnchor.CenterEnd -> -1f
                                            else -> 0f
                                        }
                                        val hopDistPx = 12.dp.toPx() * hopT
                                        translationX = hopXDir * hopDistPx
                                        translationY = hopYDir * hopDistPx
                                    } else {
                                        translationY = -p * 6.dp.toPx()
                                    }
                                }
                                .padding(triggerDims.contentPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            CompositionLocalProvider(LocalContentColor provides triggerContentColor) {
                                trigger()
                            }
                        }
                    }

                    // Slot 1: Menu panel content (flows downward out of the trigger meniscus)
                    val menuAlpha = ((p - 0.14f) / 0.42f).coerceIn(0f, 1f)
                    Box(
                        modifier = Modifier
                            .width(menuWidth)
                            .graphicsLayer {
                                alpha = menuAlpha
                                transformOrigin = TransformOrigin(anchor.originX, anchor.originY)
                                val reveal = ((p - 0.10f) / 0.90f).coerceIn(0f, 1f)
                                val s = lerp(0.92f, 1f, reveal)
                                scaleX = s
                                scaleY = lerp(0.88f, 1f, reveal)
                                val yDir = if (anchor.isBottomAnchored) 1f else if (anchor.isCenterHorizontal) 0f else -1f
                                val xDir = when (anchor) {
                                    LiquidMenuAnchor.CenterStart -> -1f
                                    LiquidMenuAnchor.CenterEnd -> 1f
                                    else -> 0f
                                }
                                translationX = xDir * (1f - reveal) * 14.dp.toPx()
                                translationY = yDir * (1f - reveal) * 14.dp.toPx()
                            }
                    ) {
                        LiquidMenuPanelContent(
                            rootHeader = header,
                            rootItems = orderedItems,
                            submenuStack = submenuStack,
                            dismissBehavior = dismissBehavior,
                            interactive = expanded,
                            flowProgress = p,
                            onDismissRequest = { onExpandedChange(false) }
                        )
                    }
                }
            ) { measurables, constraints ->
                val loose = constraints.copy(minWidth = 0, minHeight = 0)
                val triggerPlaceable = measurables[0].measure(loose)
                val menuPlaceable = measurables[1].measure(
                    Constraints(
                        minWidth = 0,
                        maxWidth = constraints.maxWidth.coerceAtLeast(menuWidth.roundToPx()),
                        minHeight = 0,
                        maxHeight = constraints.maxHeight
                    )
                )

                // Do NOT hard-clamp upper bound so tiny organic settle on expand never freezes-then-twitches
                val w = (triggerPlaceable.width + (menuPlaceable.width - triggerPlaceable.width) * wP)
                    .roundToInt()
                    .coerceAtLeast(1)
                val h = (triggerPlaceable.height + (menuPlaceable.height - triggerPlaceable.height) * hP)
                    .roundToInt()
                    .coerceAtLeast(1)

                layout(w, h) {
                    if (p < 0.42f) {
                        val tx = ((w - triggerPlaceable.width) * anchor.horizontalFraction).roundToInt()
                        val ty = when (anchor.verticalFraction) {
                            1f -> (h - triggerPlaceable.height - (h - triggerPlaceable.height) * 0.5f * (1f - p)).roundToInt()
                            0.5f -> ((h - triggerPlaceable.height) * 0.5f).roundToInt()
                            else -> ((h - triggerPlaceable.height) * 0.5f * (1f - p)).roundToInt()
                        }
                        triggerPlaceable.placeRelative(tx, ty)
                    }
                    if (p > 0.10f) {
                        val mx = ((w - menuPlaceable.width) * anchor.horizontalFraction).roundToInt()
                        val my = ((h - menuPlaceable.height) * anchor.verticalFraction).roundToInt()
                        menuPlaceable.placeRelative(mx, my)
                    }
                }
            }
        }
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
        surfaceColor = if (!isDark) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.11f),
        borderColor = if (!isDark) Color.White.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.16f),
        optics = LiquidGlassOptics(
            blurRadius = 7.5.dp,
            refractionHeight = 24.dp,
            refractionAmount = 28.dp,
            depthEffect = true,
            chromaticAberration = true,
            highlightAlpha = if (!isDark) 0.62f else 0.44f,
            shadowRadius = 26.dp,
            shadowOffsetY = 10.dp,
            shadowAlpha = if (!isDark) 0.14f else 0.34f,
            innerShadowRadius = 0.dp,
            innerShadowAlpha = 0f,
            borderWidth = 0.5.dp
        )
    )

    // Use scale + fade (NO expandVertically clip!) so the elevated floating shadow is never clipped
    val menuOrigin = TransformOrigin(anchor.originX, anchor.originY)
    AnimatedVisibility(
        visible = expanded,
        enter = fadeIn(spring(stiffness = 480f)) +
            scaleIn(
                initialScale = 0.72f,
                transformOrigin = menuOrigin,
                animationSpec = spring(dampingRatio = 0.68f, stiffness = 320f)
            ),
        exit = fadeOut(spring(stiffness = 560f)) +
            scaleOut(
                targetScale = 0.76f,
                transformOrigin = menuOrigin,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 460f)
            ),
        modifier = modifier
    ) {
        LiquidGlassSurface(
            modifier = Modifier.width(width),
            backdrop = backdrop,
            shape = RoundedRectangle(24.dp),
            style = elevatedStyle,
            contentColor = scheme.onGlass,
            accessibility = accessibility,
            contentAlignment = Alignment.TopStart,
            isolateBackdrop = true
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
