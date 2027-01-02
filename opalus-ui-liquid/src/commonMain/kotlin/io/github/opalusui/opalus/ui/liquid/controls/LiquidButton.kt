package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.abs
import kotlin.math.tanh
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidControlSize
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassOptics
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidControlSize
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController
import io.github.opalusui.opalus.ui.liquid.foundation.liquidSmoothScale
import kotlinx.coroutines.launch

/**
 * Button visual hierarchy aligned with SwiftUI `.buttonStyle(.glass / .glassProminent)`.
 */
enum class LiquidButtonStyle {
    Glass,
    GlassProminent,
    Secondary,
    Solid,
    Clear,
    Tinted,
    Plain
}

/**
 * Semantic button role aligned with SwiftUI `ButtonRole` (including iOS 26 `.confirm`).
 */
enum class LiquidButtonRole {
    /** Standard action button using the current theme or explicit tint. */
    Default,

    /** Destructive action (delete/remove) automatically tinted with system red. */
    Destructive,

    /** Dismissal/cancel action with neutral subdued emphasis. */
    Cancel,

    /** Confirmation action (SwiftUI iOS 26 `.confirm`) with high-emphasis accent styling. */
    Confirm
}

/**
 * Preset sizing tokens for [LiquidButton] aligned with SwiftUI `.controlSize(_:)`.
 */
enum class LiquidButtonSize {
    Mini,
    Small,
    Medium,
    Large,
    ExtraLarge
}

/**
 * Container boundary shape aligned with SwiftUI `.buttonBorderShape(_:)`.
 */
@Immutable
sealed interface LiquidButtonBorderShape {
    data object Automatic : LiquidButtonBorderShape
    data object Capsule : LiquidButtonBorderShape
    data object Circle : LiquidButtonBorderShape
    data class RoundedRectangle(val cornerRadius: Dp = 14.dp) : LiquidButtonBorderShape
}

/**
 * Long-press repeat policy aligned with SwiftUI `.buttonRepeatBehavior(_:)`.
 */
enum class LiquidButtonRepeatBehavior {
    Automatic,
    Enabled,
    Disabled
}

internal fun LiquidButtonBorderShape.toComposeShape(defaultShape: Shape): Shape = when (this) {
    LiquidButtonBorderShape.Automatic -> defaultShape
    LiquidButtonBorderShape.Capsule -> Capsule()
    LiquidButtonBorderShape.Circle -> CircleShape
    is LiquidButtonBorderShape.RoundedRectangle -> RoundedCornerShape(cornerRadius)
}

internal fun LiquidControlSize.toButtonSize(): LiquidButtonSize = when (this) {
    LiquidControlSize.Mini -> LiquidButtonSize.Mini
    LiquidControlSize.Small -> LiquidButtonSize.Small
    LiquidControlSize.Regular -> LiquidButtonSize.Medium
    LiquidControlSize.Large -> LiquidButtonSize.Large
    LiquidControlSize.ExtraLarge -> LiquidButtonSize.ExtraLarge
}

@Immutable
data class LiquidButtonColors(
    val glassSurface: Color,
    val prominentSurface: Color,
    val secondarySurface: Color,
    val clearSurface: Color,
    val tintedSurface: Color,
    val borderColor: Color,
    val prominentBorderColor: Color,
    val contentColor: Color,
    val prominentContentColor: Color,
    val tintedContentColor: Color
)

@Immutable
data class LiquidButtonDimensions(
    val minHeight: Dp,
    val minWidth: Dp,
    val contentPadding: PaddingValues,
    val spacing: Dp
)

@Immutable
data class LiquidButtonPhysics(
    val pressedScale: Float = 1.032f,
    val pressDampingRatio: Float = 0.44f,
    val pressStiffness: Float = 500f,
    val highlightSheenAlpha: Float = 0.32f,
    val releaseDampingRatio: Float = 0.58f,
    val releaseStiffness: Float = 260f,
    val maxPullOffsetDp: Float = 1.8f,
    val maxStretchRatio: Float = 0.045f,
    val dragDeformationEnabled: Boolean = true,
    val deformationFactor: Float = 1f,
    val glowFactor: Float = 1f
)

object LiquidButtonDefaults {

    @Composable
    fun colors(
        isDark: Boolean = LiquidTheme.isDark,
        accentColor: Color = LocalLiquidColorScheme.current.accent,
        glassSurface: Color = LocalLiquidColorScheme.current.glassSurface,
        prominentSurface: Color = accentColor.copy(alpha = 0.98f),
        secondarySurface: Color = if (!isDark) Color(0xFF787880).copy(alpha = 0.14f) else Color(0xFF3A3A3D),
        clearSurface: Color = LocalLiquidColorScheme.current.glassClearSurface,
        tintedSurface: Color = if (!isDark) accentColor.copy(alpha = 0.15f) else accentColor.copy(alpha = 0.24f),
        borderColor: Color = LocalLiquidColorScheme.current.glassBorder,
        prominentBorderColor: Color = Color.White.copy(alpha = 0.14f),
        contentColor: Color = LocalLiquidColorScheme.current.onGlass,
        prominentContentColor: Color = if (accentColor.luminance() > 0.62f) Color.Black.copy(alpha = 0.88f) else Color.White,
        tintedContentColor: Color = if (!isDark) {
            if (accentColor.luminance() > 0.62f) lerpColor(accentColor, Color.Black, 0.36f) else accentColor
        } else {
            if (accentColor.luminance() < 0.35f) lerpColor(accentColor, Color.White, 0.38f) else lerpColor(accentColor, Color.White, 0.18f)
        }
    ): LiquidButtonColors = LiquidButtonColors(
        glassSurface = glassSurface,
        prominentSurface = prominentSurface,
        secondarySurface = secondarySurface,
        clearSurface = clearSurface,
        tintedSurface = tintedSurface,
        borderColor = borderColor,
        prominentBorderColor = prominentBorderColor,
        contentColor = contentColor,
        prominentContentColor = prominentContentColor,
        tintedContentColor = tintedContentColor
    )

    fun dimensions(size: LiquidButtonSize = LiquidButtonSize.Medium): LiquidButtonDimensions =
        when (size) {
            LiquidButtonSize.Mini -> LiquidButtonDimensions(
                minHeight = 28.dp,
                minWidth = 44.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                spacing = 4.dp
            )
            LiquidButtonSize.Small -> LiquidButtonDimensions(
                minHeight = 34.dp,
                minWidth = 56.dp,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                spacing = 6.dp
            )
            LiquidButtonSize.Medium -> LiquidButtonDimensions(
                minHeight = 44.dp,
                minWidth = 72.dp,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                spacing = 8.dp
            )
            LiquidButtonSize.Large -> LiquidButtonDimensions(
                minHeight = 50.dp,
                minWidth = 96.dp,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                spacing = 10.dp
            )
            LiquidButtonSize.ExtraLarge -> LiquidButtonDimensions(
                minHeight = 58.dp,
                minWidth = 116.dp,
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                spacing = 12.dp
            )
        }

    fun optics(isDark: Boolean = false): LiquidGlassOptics = LiquidGlassOptics(
        blurRadius = 8.dp,
        refractionHeight = 12.dp,
        refractionAmount = 10.dp,
        highlightAlpha = if (!isDark) 0.48f else 0.30f,
        shadowRadius = 9.dp,
        shadowOffsetY = 2.dp,
        shadowAlpha = if (!isDark) 0.07f else 0.20f,
        innerShadowRadius = 0.dp,
        innerShadowAlpha = 0f,
        borderWidth = 0.5.dp
    )

    fun physics(
        pressedScale: Float = 1.032f,
        pressDampingRatio: Float = 0.44f,
        pressStiffness: Float = 500f,
        highlightSheenAlpha: Float = 0.32f,
        releaseDampingRatio: Float = 0.58f,
        releaseStiffness: Float = 260f,
        maxPullOffsetDp: Float = 1.8f,
        maxStretchRatio: Float = 0.045f,
        dragDeformationEnabled: Boolean = true,
        deformationFactor: Float = 1f,
        glowFactor: Float = 1f
    ): LiquidButtonPhysics = LiquidButtonPhysics(
        pressedScale = pressedScale,
        pressDampingRatio = pressDampingRatio,
        pressStiffness = pressStiffness,
        highlightSheenAlpha = highlightSheenAlpha,
        releaseDampingRatio = releaseDampingRatio,
        releaseStiffness = releaseStiffness,
        maxPullOffsetDp = maxPullOffsetDp,
        maxStretchRatio = maxStretchRatio,
        dragDeformationEnabled = dragDeformationEnabled,
        deformationFactor = deformationFactor,
        glowFactor = glowFactor
    )
}

internal fun resolveButtonGlassStyle(
    style: LiquidButtonStyle,
    isDark: Boolean,
    colors: LiquidButtonColors,
    optics: LiquidGlassOptics,
    tint: Color = Color.Unspecified
): LiquidGlassStyle = when (style) {
    LiquidButtonStyle.Glass -> LiquidGlassDefaults.regular(
        isDark = isDark,
        tint = if (tint != Color.Unspecified) tint.copy(alpha = if (!isDark) 0.16f else 0.24f) else Color.Unspecified,
        interactive = true,
        optics = optics,
        surfaceColor = colors.glassSurface,
        borderColor = colors.borderColor,
        solidFallbackColor = if (tint != Color.Unspecified) {
            lerpColor(if (!isDark) Color(0xFFF2F2F7) else Color(0xFF2C2C2E), tint.copy(alpha = 1f), 0.22f)
        } else {
            if (!isDark) Color(0xFFF2F2F7).copy(alpha = 0.98f) else Color(0xFF2C2C2E).copy(alpha = 0.98f)
        }
    )
    LiquidButtonStyle.GlassProminent -> LiquidGlassDefaults.prominent(
        isDark = isDark,
        interactive = true,
        optics = optics,
        surfaceColor = colors.prominentSurface,
        borderColor = colors.prominentBorderColor
    )
    LiquidButtonStyle.Secondary -> LiquidGlassDefaults.regular(
        isDark = isDark,
        interactive = true,
        optics = optics.copy(
            blurRadius = 0.dp,
            refractionAmount = 0.dp,
            adaptiveLuminance = true,
            highlightAlpha = 0f,
            shadowAlpha = 0f,
            innerShadowAlpha = 0f,
            borderWidth = 0.dp
        ),
        surfaceColor = colors.secondarySurface,
        borderColor = Color.Transparent,
        solidFallbackColor = if (!isDark) Color(0xFFE5E5EA) else Color(0xFF2C2C2E)
    )
    LiquidButtonStyle.Solid -> LiquidGlassDefaults.solid(
        isDark = isDark,
        surfaceColor = when {
            tint != Color.Unspecified -> tint.copy(alpha = 1f)
            else -> if (!isDark) Color(0xFFE5E5EA) else Color(0xFF2C2C2E)
        },
        borderColor = if (tint != Color.Unspecified) Color.Transparent else if (!isDark) Color.Black.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.08f),
        optics = optics.copy(
            blurRadius = 0.dp,
            refractionAmount = 0.dp,
            adaptiveLuminance = false,
            highlightAlpha = 0f,
            shadowRadius = 4.dp,
            shadowAlpha = if (!isDark) 0.04f else 0.16f,
            innerShadowAlpha = 0f,
            borderWidth = 0.5.dp
        )
    )
    LiquidButtonStyle.Clear -> LiquidGlassDefaults.clear(
        isDark = isDark,
        tint = if (tint != Color.Unspecified) tint.copy(alpha = 0.14f) else Color.Unspecified,
        interactive = true,
        optics = optics.copy(
            blurRadius = 4.dp,
            refractionHeight = 14.dp,
            refractionAmount = 14.dp,
            adaptiveLuminance = true,
            highlightAlpha = if (!isDark) 0.44f else 0.36f,
            shadowAlpha = if (!isDark) 0.06f else 0.18f
        ),
        surfaceColor = colors.clearSurface,
        borderColor = if (!isDark) Color.White.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.14f)
    )
    LiquidButtonStyle.Tinted -> LiquidGlassDefaults.regular(
        isDark = isDark,
        tint = Color.Unspecified,
        interactive = true,
        optics = optics.copy(
            blurRadius = 0.dp,
            refractionAmount = 0.dp,
            adaptiveLuminance = true,
            highlightAlpha = 0f,
            shadowAlpha = 0f,
            innerShadowAlpha = 0f,
            borderWidth = 0.dp
        ),
        surfaceColor = colors.tintedSurface,
        borderColor = Color.Transparent,
        solidFallbackColor = lerpColor(
            if (!isDark) Color(0xFFF2F2F7) else Color(0xFF1C1C1E),
            colors.tintedSurface.copy(alpha = 1f),
            if (!isDark) 0.18f else 0.26f
        )
    )
    LiquidButtonStyle.Plain -> LiquidGlassDefaults.identity()
}

internal fun resolveButtonContentColor(
    style: LiquidButtonStyle,
    colors: LiquidButtonColors,
    role: LiquidButtonRole = LiquidButtonRole.Default,
    tint: Color = Color.Unspecified
): Color = when {
    style == LiquidButtonStyle.GlassProminent -> colors.prominentContentColor
    style == LiquidButtonStyle.Solid && tint != Color.Unspecified -> colors.prominentContentColor
    style == LiquidButtonStyle.Solid -> colors.contentColor
    style == LiquidButtonStyle.Tinted || style == LiquidButtonStyle.Plain -> colors.tintedContentColor
    role == LiquidButtonRole.Destructive -> colors.tintedContentColor
    else -> colors.contentColor
}

@Stable
internal class LiquidPressState {
    val pressAnim = Animatable(0f, 0.001f)
    val hoverAnim = Animatable(0f, 0.001f)
    val pullXAnim = Animatable(0f, 0.001f)
    val pullYAnim = Animatable(0f, 0.001f)
    val sheenXAnim = Animatable(0.5f, 0.001f)
    val sheenYAnim = Animatable(0.5f, 0.001f)
    var isMetaballManaged by mutableStateOf(false)
    val progress: Float get() = pressAnim.value
}

/**
 * Tracks pointer press & subtle finger-pull on [PointerEventPass.Initial] without consuming
 * events, producing authentic iOS 26 Liquid Glass swell-on-press, elastic pull-follow,
 * volume-preserving fluid stretch/squash, and inertia-driven flowing caustic sheen.
 */
@Composable
internal fun rememberLiquidPressState(): LiquidPressState = remember { LiquidPressState() }

internal fun Modifier.liquidPressTransform(
    pressState: LiquidPressState,
    physics: LiquidButtonPhysics,
    compositingStrategy: CompositingStrategy = CompositingStrategy.Auto
): Modifier = this.graphicsLayer {
    this.compositingStrategy = compositingStrategy
    withLiquidPressTransform(pressState, physics, density) { sx, sy, tx, ty ->
        scaleX = sx
        scaleY = sy
        translationX = tx
        translationY = ty
    }
}

// Share the exact scale and pull between glass layers and vector foregrounds.
internal inline fun withLiquidPressTransform(
    pressState: LiquidPressState,
    physics: LiquidButtonPhysics,
    density: Float,
    apply: (Float, Float, Float, Float) -> Unit
) {
    val p = pressState.pressAnim.value.coerceIn(-0.15f, 1.35f)
    val h = pressState.hoverAnim.value.coerceIn(0f, 1f)
    val effectiveDeformation = if (physics.dragDeformationEnabled) physics.deformationFactor.coerceAtLeast(0f) else 0f
    val px = if (effectiveDeformation > 0f) pressState.pullXAnim.value else 0f
    val py = if (effectiveDeformation > 0f) pressState.pullYAnim.value else 0f
    val hoverScale = 1f + 0.012f * h
    val baseScale = (1f + (physics.pressedScale - 1f) * p) * hoverScale
    val absX = abs(px)
    val absY = abs(py)
    // Volume-preserving liquid deformation along the pull axis
    val stretchAmount = physics.maxStretchRatio * effectiveDeformation
    val stretchX = (absX * stretchAmount) - (absY * stretchAmount * 0.45f)
    val stretchY = (absY * stretchAmount) - (absX * stretchAmount * 0.45f)
    val sx = (baseScale * (1f + stretchX)).coerceAtLeast(0.85f)
    val sy = (baseScale * (1f + stretchY)).coerceAtLeast(0.85f)
    val maxPullPx = physics.maxPullOffsetDp * effectiveDeformation * density * (if (pressState.isMetaballManaged) 0.85f else 1f)
    apply(sx, sy, px * maxPullPx, py * maxPullPx)
}

internal fun Modifier.liquidSmoothPressTransform(
    pressState: LiquidPressState,
    physics: LiquidButtonPhysics,
    fadeOnPress: Boolean = false
): Modifier = composed {
    val density = LocalDensity.current.density
    this.liquidSmoothScale(
        scaleX = {
            val p = pressState.pressAnim.value.coerceIn(-0.15f, 1.35f)
            val h = pressState.hoverAnim.value.coerceIn(0f, 1f)
            val effectiveDeformation = if (physics.dragDeformationEnabled) physics.deformationFactor.coerceAtLeast(0f) else 0f
            val px = if (effectiveDeformation > 0f) pressState.pullXAnim.value else 0f
            val py = if (effectiveDeformation > 0f) pressState.pullYAnim.value else 0f
            val baseScale = (1f + (physics.pressedScale - 1f) * p) * (1f + 0.012f * h)
            val stretchAmount = physics.maxStretchRatio * effectiveDeformation
            val stretchX = (abs(px) * stretchAmount) - (abs(py) * stretchAmount * 0.45f)
            (baseScale * (1f + stretchX)).coerceAtLeast(0.85f)
        },
        scaleY = {
            val p = pressState.pressAnim.value.coerceIn(-0.15f, 1.35f)
            val h = pressState.hoverAnim.value.coerceIn(0f, 1f)
            val effectiveDeformation = if (physics.dragDeformationEnabled) physics.deformationFactor.coerceAtLeast(0f) else 0f
            val px = if (effectiveDeformation > 0f) pressState.pullXAnim.value else 0f
            val py = if (effectiveDeformation > 0f) pressState.pullYAnim.value else 0f
            val baseScale = (1f + (physics.pressedScale - 1f) * p) * (1f + 0.012f * h)
            val stretchAmount = physics.maxStretchRatio * effectiveDeformation
            val stretchY = (abs(py) * stretchAmount) - (abs(px) * stretchAmount * 0.45f)
            (baseScale * (1f + stretchY)).coerceAtLeast(0.85f)
        },
        translationX = {
            val effectiveDeformation = if (physics.dragDeformationEnabled) physics.deformationFactor.coerceAtLeast(0f) else 0f
            val px = if (effectiveDeformation > 0f) pressState.pullXAnim.value else 0f
            val maxPullPx = physics.maxPullOffsetDp * effectiveDeformation * density * (if (pressState.isMetaballManaged) 0.85f else 1f)
            px * maxPullPx
        },
        translationY = {
            val effectiveDeformation = if (physics.dragDeformationEnabled) physics.deformationFactor.coerceAtLeast(0f) else 0f
            val py = if (effectiveDeformation > 0f) pressState.pullYAnim.value else 0f
            val maxPullPx = physics.maxPullOffsetDp * effectiveDeformation * density * (if (pressState.isMetaballManaged) 0.85f else 1f)
            py * maxPullPx
        },
        alpha = {
            if (fadeOnPress) {
                val p = pressState.pressAnim.value.coerceIn(0f, 1f)
                1f - 0.55f * p
            } else {
                1f
            }
        },
        alwaysRaster = true
    )
}

internal fun Modifier.liquidPressTracker(
    pressState: LiquidPressState,
    enabled: Boolean,
    physics: LiquidButtonPhysics,
    repeatBehavior: LiquidButtonRepeatBehavior = LiquidButtonRepeatBehavior.Automatic,
    applyTransform: Boolean = true,
    onRepeatTick: (() -> Unit)? = null
): Modifier = composed {
    val scope = rememberCoroutineScope()
    val currentRepeatTick by rememberUpdatedState(onRepeatTick)
    this
        .then(if (applyTransform) Modifier.liquidPressTransform(pressState, physics) else Modifier)
        .pointerInput(enabled, physics, pressState, repeatBehavior) {
            if (!enabled) {
                scope.launch {
                    pressState.pressAnim.snapTo(0f)
                    pressState.hoverAnim.snapTo(0f)
                    pressState.pullXAnim.snapTo(0f)
                    pressState.pullYAnim.snapTo(0f)
                }
                return@pointerInput
            }
            val pullScalePx = 56f * density
            awaitPointerEventScope {
                var wasPressed = false
                var downPos = Offset.Zero
                var repeatJob: Job? = null
                try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    if (event.type == PointerEventType.Enter) {
                        scope.launch {
                            pressState.hoverAnim.animateTo(1f, spring(dampingRatio = 0.82f, stiffness = 520f))
                        }
                    } else if (event.type == PointerEventType.Exit) {
                        scope.launch {
                            pressState.hoverAnim.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = 460f))
                        }
                    }
                    val active = event.changes.firstOrNull { it.pressed }
                    if (active != null) {
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val normSheenX = (active.position.x / w).coerceIn(-0.15f, 1.15f)
                        val normSheenY = (active.position.y / h).coerceIn(-0.15f, 1.15f)

                        if (!wasPressed) {
                            wasPressed = true
                            downPos = active.position
                            if (repeatBehavior == LiquidButtonRepeatBehavior.Enabled && currentRepeatTick != null) {
                                repeatJob?.cancel()
                                repeatJob = scope.launch {
                                    delay(450L)
                                    while (isActive) {
                                        currentRepeatTick?.invoke()
                                        delay(110L)
                                    }
                                }
                            }
                            scope.launch {
                                pressState.sheenXAnim.snapTo(normSheenX)
                                pressState.sheenYAnim.snapTo(normSheenY)
                            }
                            scope.launch {
                                pressState.pressAnim.animateTo(
                                    1f,
                                    spring(
                                        dampingRatio = physics.pressDampingRatio,
                                        stiffness = physics.pressStiffness,
                                        visibilityThreshold = 0.001f
                                    )
                                )
                            }
                        } else {
                            if (physics.dragDeformationEnabled && physics.deformationFactor > 0f) {
                                val dx = active.position.x - downPos.x
                                val dy = active.position.y - downPos.y
                                val normPullX = tanh((dx / pullScalePx).toDouble()).toFloat()
                                val normPullY = tanh((dy / pullScalePx).toDouble()).toFloat()
                                scope.launch {
                                    pressState.pullXAnim.animateTo(
                                        normPullX,
                                        spring(dampingRatio = 0.50f, stiffness = 230f, visibilityThreshold = 0.001f)
                                    )
                                }
                                scope.launch {
                                    pressState.pullYAnim.animateTo(
                                        normPullY,
                                        spring(dampingRatio = 0.50f, stiffness = 230f, visibilityThreshold = 0.001f)
                                    )
                                }
                            }
                            // Caustic sheen trails finger with smooth liquid inertia
                            scope.launch {
                                pressState.sheenXAnim.animateTo(
                                    normSheenX,
                                    spring(dampingRatio = 0.62f, stiffness = 240f, visibilityThreshold = 0.001f)
                                )
                            }
                            scope.launch {
                                pressState.sheenYAnim.animateTo(
                                    normSheenY,
                                    spring(dampingRatio = 0.62f, stiffness = 240f, visibilityThreshold = 0.001f)
                                )
                            }
                        }
                    } else if (wasPressed) {
                        wasPressed = false
                        repeatJob?.cancel()
                        repeatJob = null
                        scope.launch {
                            pressState.pressAnim.animateTo(
                                0f,
                                spring(
                                    dampingRatio = physics.releaseDampingRatio,
                                    stiffness = physics.releaseStiffness,
                                    visibilityThreshold = 0.001f
                                )
                            )
                        }
                        scope.launch {
                            pressState.pullXAnim.animateTo(
                                0f,
                                spring(dampingRatio = 0.34f, stiffness = 210f, visibilityThreshold = 0.001f)
                            )
                        }
                        scope.launch {
                            pressState.pullYAnim.animateTo(
                                0f,
                                spring(dampingRatio = 0.34f, stiffness = 210f, visibilityThreshold = 0.001f)
                            )
                        }
                    }
                }
                } finally {
                    repeatJob?.cancel()
                    repeatJob = null
                    if (wasPressed) {
                        wasPressed = false
                        scope.launch {
                            pressState.pressAnim.animateTo(
                                0f,
                                spring(
                                    dampingRatio = physics.releaseDampingRatio,
                                    stiffness = physics.releaseStiffness,
                                    visibilityThreshold = 0.001f
                                )
                            )
                        }
                        scope.launch {
                            pressState.pullXAnim.animateTo(
                                0f,
                                spring(dampingRatio = 0.34f, stiffness = 210f, visibilityThreshold = 0.001f)
                            )
                        }
                        scope.launch {
                            pressState.pullYAnim.animateTo(
                                0f,
                                spring(dampingRatio = 0.34f, stiffness = 210f, visibilityThreshold = 0.001f)
                            )
                        }
                    }
                }
            }
        }
}

/**
 * Draws the flowing liquid caustic glow & dynamic finger-lit specular rim clipped strictly
 * to [shape] via `clipPath`, keeping outer drop shadows 100% unclipped.
 */
internal fun Modifier.liquidPressSheenOverlay(
    pressState: LiquidPressState,
    physics: LiquidButtonPhysics,
    shape: Shape = Capsule()
): Modifier {
    val sheenPath = Path()
    return this.drawWithContent {
        drawContent()
        val p = pressState.pressAnim.value.coerceIn(0f, 1f)
        val h = pressState.hoverAnim.value.coerceIn(0f, 1f)
        val effectiveGlowFactor = physics.glowFactor.coerceAtLeast(0f)
        val effectiveSheenAlpha = physics.highlightSheenAlpha * effectiveGlowFactor
        if ((p > 0.005f || h > 0.005f) && effectiveGlowFactor > 0f && effectiveSheenAlpha > 0f && !pressState.isMetaballManaged) {
            sheenPath.reset()
            sheenPath.addOutline(shape.createOutline(size, layoutDirection, this))
            if (h > 0.005f) {
                clipPath(sheenPath) {
                    drawRect(color = Color.White.copy(alpha = 0.07f * effectiveGlowFactor * h))
                }
            }
            if (p > 0.005f) {
                val center = Offset(
                    x = pressState.sheenXAnim.value * size.width,
                    y = pressState.sheenYAnim.value * size.height
                )
                val radius = size.maxDimension.coerceAtLeast(1f) * 1.05f
                clipPath(sheenPath) {
                    // Flowing internal liquid caustic illumination using standard alpha compositing
                    // to avoid Skia/Direct3D BlendMode.Plus layer-switch flashes over drawBackdrop.
                    drawRect(
                        brush = Brush.radialGradient(
                            0.0f to Color.White.copy(alpha = effectiveSheenAlpha * p),
                            0.45f to Color.White.copy(alpha = effectiveSheenAlpha * 0.34f * p),
                            1.0f to Color.Transparent,
                            center = center,
                            radius = radius
                        )
                    )
                }
            }
        }
    }
}

internal fun DrawScope.drawLiquidPressFill(isDark: Boolean, p: Float, touchPos: Offset) {
    val baseFill = if (isDark) {
        Color.White.copy(alpha = 0.16f * p)
    } else {
        Color.Black.copy(alpha = 0.08f * p)
    }
    drawRect(color = baseFill)
    val center = if (touchPos == Offset.Unspecified) {
        Offset(size.width / 2f, size.height / 2f)
    } else {
        Offset(
            x = touchPos.x.coerceIn(0f, size.width),
            y = touchPos.y.coerceIn(0f, size.height)
        )
    }
    drawRect(
        brush = Brush.radialGradient(
            0.0f to Color.White.copy(alpha = (if (isDark) 0.16f else 0.24f) * p),
            1.0f to Color.Transparent,
            center = center,
            radius = size.maxDimension.coerceAtLeast(1f) * 0.85f
        )
    )
}

/**
 * Authentic iOS 26 inset-pill press feedback for segment items inside unified glass capsules
 * (e.g. [LiquidControlGroup] items and [LiquidStepper] halves). Draws a soft inset highlight
 * inside the parent capsule with zero double-rim overlap or child overflow.
 */
internal fun Modifier.liquidInteractivePress(
    enabled: Boolean,
    physics: LiquidButtonPhysics,
    shape: Shape = Capsule(),
    showHover: Boolean = false
): Modifier = this.then(LiquidInteractivePressElement(enabled, shape, showHover))

private data class LiquidInteractivePressElement(
    val enabled: Boolean,
    val shape: Shape,
    val showHover: Boolean
) : ModifierNodeElement<LiquidInteractivePressNode>() {
    override fun create(): LiquidInteractivePressNode =
        LiquidInteractivePressNode(enabled, shape, showHover)

    override fun update(node: LiquidInteractivePressNode) {
        node.update(enabled, shape, showHover)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "liquidInteractivePress"
        properties["enabled"] = enabled
        properties["shape"] = shape
        properties["showHover"] = showHover
    }
}

private class LiquidInteractivePressNode(
    private var enabled: Boolean,
    private var shape: Shape,
    private var showHover: Boolean
) : Modifier.Node(),
    PointerInputModifierNode,
    DrawModifierNode,
    CompositionLocalConsumerModifierNode {

    private var pressAnim: Animatable<Float, AnimationVector1D>? = null
    private var hoverAnim: Animatable<Float, AnimationVector1D>? = null
    private var pressJob: Job? = null
    private var hoverJob: Job? = null
    private var wasPressed = false
    private var isHovered = false
    private var touchPos = Offset.Unspecified
    private val clipPath = Path()

    fun update(enabled: Boolean, shape: Shape, showHover: Boolean) {
        this.shape = shape
        this.showHover = showHover
        if (this.enabled != enabled) {
            this.enabled = enabled
            if (!enabled) {
                resetInstant()
            }
        }
    }

    private fun resetInstant() {
        wasPressed = false
        isHovered = false
        pressJob?.cancel()
        hoverJob?.cancel()
        if (isAttached) {
            pressAnim?.let { anim ->
                pressJob = coroutineScope.launch { anim.snapTo(0f) }
            }
            hoverAnim?.let { anim ->
                hoverJob = coroutineScope.launch { anim.snapTo(0f) }
            }
        }
        invalidateDraw()
    }

    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize
    ) {
        if (!enabled) return
        if (pass != PointerEventPass.Main) return
        if (showHover) {
            when (pointerEvent.type) {
                PointerEventType.Enter -> if (!isHovered) {
                    isHovered = true
                    animateHover(1f)
                }
                PointerEventType.Exit -> if (isHovered) {
                    isHovered = false
                    animateHover(0f)
                }
            }
        }
        val active = pointerEvent.changes.firstOrNull { it.pressed && !it.isConsumed }
        if (active != null) {
            touchPos = active.position
            if (!wasPressed) {
                wasPressed = true
                animatePress(1f)
            } else {
                invalidateDraw()
            }
        } else if (wasPressed) {
            wasPressed = false
            animatePress(0f)
        }
    }

    override fun onCancelPointerInput() {
        if (wasPressed) {
            wasPressed = false
            animatePress(0f)
        }
        if (isHovered) {
            isHovered = false
            animateHover(0f)
        }
    }

    private fun animatePress(target: Float) {
        if (!isAttached) return
        val anim = pressAnim ?: Animatable(0f, 0.001f).also { pressAnim = it }
        invalidateDraw()
        pressJob?.cancel()
        pressJob = coroutineScope.launch {
            anim.animateTo(
                target,
                spring(
                    dampingRatio = 0.75f,
                    stiffness = if (target > 0.5f) 780f else 360f,
                    visibilityThreshold = 0.001f
                )
            )
        }
    }

    private fun animateHover(target: Float) {
        if (!isAttached) return
        val anim = hoverAnim ?: Animatable(0f, 0.001f).also { hoverAnim = it }
        invalidateDraw()
        hoverJob?.cancel()
        hoverJob = coroutineScope.launch {
            anim.animateTo(target, spring(stiffness = 520f))
        }
    }

    override fun ContentDrawScope.draw() {
        val h = if (showHover) (hoverAnim?.value ?: 0f).coerceIn(0f, 1f) else 0f
        val p = (pressAnim?.value ?: 0f).coerceIn(0f, 1f)
        if (h > 0.001f || p > 0.005f) {
            val isDark = currentValueOf(LocalLiquidColorScheme).isDark
            clipPath.reset()
            clipPath.addOutline(shape.createOutline(size, layoutDirection, this))
            if (h > 0.001f) {
                val hoverFill = if (isDark) {
                    Color.White.copy(alpha = 0.14f * h)
                } else {
                    Color.Black.copy(alpha = 0.07f * h)
                }
                drawPath(clipPath, hoverFill)
            }
            if (p > 0.005f) {
                clipPath(clipPath) { drawLiquidPressFill(isDark, p, touchPos) }
            }
        }
        drawContent()
    }
}

/**
 * iOS 26/27 Liquid Glass button aligned with SwiftUI `Button` + `.buttonStyle(.glass / .glassProminent)`.
 * Automatically participates in `Modifier.liquidMetaball(...)` fusion when wrapped inside a metaball container.
 */
@Composable
fun LiquidButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: LiquidButtonStyle = LiquidButtonStyle.Glass,
    size: LiquidButtonSize = LocalLiquidControlSize.current.toButtonSize(),
    role: LiquidButtonRole = LiquidButtonRole.Default,
    tint: Color = Color.Unspecified,
    borderShape: LiquidButtonBorderShape = LiquidButtonBorderShape.Automatic,
    repeatBehavior: LiquidButtonRepeatBehavior = LiquidButtonRepeatBehavior.Automatic,
    shape: Shape = borderShape.toComposeShape(Capsule()),
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidButtonColors = LiquidButtonDefaults.colors(
        accentColor = when {
            tint != Color.Unspecified -> tint
            role == LiquidButtonRole.Destructive -> LocalLiquidColorScheme.current.destructive
            else -> LocalLiquidColorScheme.current.accent
        }
    ),
    dimensions: LiquidButtonDimensions = LiquidButtonDefaults.dimensions(size),
    optics: LiquidGlassOptics = LiquidButtonDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidButtonPhysics = LiquidButtonDefaults.physics(),
    content: @Composable RowScope.() -> Unit
) {
    val isDark = LiquidTheme.isDark
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val effectiveStyle = when {
        role == LiquidButtonRole.Confirm && style == LiquidButtonStyle.Glass -> LiquidButtonStyle.GlassProminent
        role == LiquidButtonRole.Cancel && style == LiquidButtonStyle.GlassProminent -> LiquidButtonStyle.Glass
        else -> style
    }
    val effectiveTint = when {
        tint != Color.Unspecified -> tint
        role == LiquidButtonRole.Destructive -> LocalLiquidColorScheme.current.destructive
        else -> Color.Unspecified
    }
    val glassStyle = resolveButtonGlassStyle(effectiveStyle, isDark, colors, optics, tint = effectiveTint)
    val contentColor = resolveButtonContentColor(effectiveStyle, colors, role = role, tint = effectiveTint)
    val interactionSource = remember { MutableInteractionSource() }
    val pressState = rememberLiquidPressState()
    // When style switches between Plain (Identity) and Glass/GlassProminent, LiquidGlassSurface
    // swaps its sibling-surface branch and cancels liquidPressTracker's in-flight release coroutine.
    // Releasing press/hover/pull here prevents stuck alpha (fadeOnPress) or stuck scale.
    LaunchedEffect(effectiveStyle) {
        if (pressState.pressAnim.value != 0f || pressState.hoverAnim.value != 0f ||
            pressState.pullXAnim.value != 0f || pressState.pullYAnim.value != 0f
        ) {
            coroutineScope {
                launch {
                    pressState.pressAnim.animateTo(
                        0f,
                        spring(
                            dampingRatio = physics.releaseDampingRatio,
                            stiffness = physics.releaseStiffness,
                            visibilityThreshold = 0.001f
                        )
                    )
                }
                launch {
                    pressState.hoverAnim.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = 460f))
                }
                launch { pressState.pullXAnim.snapTo(0f) }
                launch { pressState.pullYAnim.snapTo(0f) }
            }
        }
    }
    val triggerClick = {
        haptics.perform(
            if (role == LiquidButtonRole.Destructive) LiquidHapticSource.DestructiveButton else LiquidHapticSource.Button,
            if (role == LiquidButtonRole.Destructive) LiquidSensoryFeedback.Warning
            else LiquidSensoryFeedback.Impact
        )
        onClick()
    }

    LiquidGlassSurface(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .liquidPressTracker(
                pressState = pressState,
                enabled = enabled,
                physics = physics,
                repeatBehavior = repeatBehavior,
                applyTransform = false,
                onRepeatTick = triggerClick
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = triggerClick
            )
            .defaultMinSize(minWidth = dimensions.minWidth, minHeight = dimensions.minHeight),
        backdrop = backdrop,
        shape = shape,
        style = glassStyle,
        contentColor = contentColor,
        accessibility = accessibility,
        scaleObserver = {
            pressState.progress
            pressState.hoverAnim.value
            pressState.pullXAnim.value
            pressState.pullYAnim.value
        },
        onMetaballManagedChanged = { pressState.isMetaballManaged = it },
        surfaceModifier = if (effectiveStyle == LiquidButtonStyle.Plain) {
            Modifier.liquidPressTransform(pressState, physics)
        } else {
            Modifier
                .liquidPressTransform(pressState, physics)
                .liquidPressSheenOverlay(
                    pressState = pressState,
                    physics = physics,
                    shape = shape
                )
        },
        overlayModifier = Modifier
    ) {
        Row(
            modifier = Modifier
                .liquidSmoothPressTransform(
                    pressState = pressState,
                    physics = physics,
                    fadeOnPress = effectiveStyle == LiquidButtonStyle.Plain
                )
                .padding(dimensions.contentPadding),
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacing, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}

/**
 * Circular (or custom-shaped) icon-only Liquid Glass button.
 * Ideal for floating toolbars, search orbs, and metaball fusion beside [io.github.opalusui.opalus.ui.liquid.LiquidTabBar].
 */
@Composable
fun LiquidIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: LiquidButtonStyle = LiquidButtonStyle.Glass,
    role: LiquidButtonRole = LiquidButtonRole.Default,
    tint: Color = Color.Unspecified,
    shape: Shape = CircleShape,
    size: Dp = 44.dp,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidButtonColors = LiquidButtonDefaults.colors(
        accentColor = when {
            tint != Color.Unspecified -> tint
            role == LiquidButtonRole.Destructive -> LocalLiquidColorScheme.current.destructive
            else -> LocalLiquidColorScheme.current.accent
        }
    ),
    optics: LiquidGlassOptics = LiquidButtonDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidButtonPhysics = LiquidButtonDefaults.physics(),
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LiquidTheme.isDark
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val effectiveStyle = when {
        role == LiquidButtonRole.Confirm && style == LiquidButtonStyle.Glass -> LiquidButtonStyle.GlassProminent
        role == LiquidButtonRole.Cancel && style == LiquidButtonStyle.GlassProminent -> LiquidButtonStyle.Glass
        else -> style
    }
    val effectiveTint = when {
        tint != Color.Unspecified -> tint
        role == LiquidButtonRole.Destructive -> LocalLiquidColorScheme.current.destructive
        else -> Color.Unspecified
    }
    val glassStyle = resolveButtonGlassStyle(effectiveStyle, isDark, colors, optics, tint = effectiveTint)
    val contentColor = resolveButtonContentColor(effectiveStyle, colors, role = role, tint = effectiveTint)
    val interactionSource = remember { MutableInteractionSource() }
    val pressState = rememberLiquidPressState()
    // When style switches between Plain (Identity) and Glass/GlassProminent, LiquidGlassSurface
    // swaps its sibling-surface branch and cancels liquidPressTracker's in-flight release coroutine.
    // Releasing press/hover/pull here prevents stuck alpha (fadeOnPress) or stuck scale.
    LaunchedEffect(effectiveStyle) {
        if (pressState.pressAnim.value != 0f || pressState.hoverAnim.value != 0f ||
            pressState.pullXAnim.value != 0f || pressState.pullYAnim.value != 0f
        ) {
            coroutineScope {
                launch {
                    pressState.pressAnim.animateTo(
                        0f,
                        spring(
                            dampingRatio = physics.releaseDampingRatio,
                            stiffness = physics.releaseStiffness,
                            visibilityThreshold = 0.001f
                        )
                    )
                }
                launch {
                    pressState.hoverAnim.animateTo(0f, spring(dampingRatio = 0.85f, stiffness = 460f))
                }
                launch { pressState.pullXAnim.snapTo(0f) }
                launch { pressState.pullYAnim.snapTo(0f) }
            }
        }
    }

    LiquidGlassSurface(
        modifier = modifier
            .size(size)
            .alpha(if (enabled) 1f else 0.45f)
            .liquidPressTracker(
                pressState = pressState,
                enabled = enabled,
                physics = physics,
                applyTransform = false
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptics.perform(
                        if (role == LiquidButtonRole.Destructive) LiquidHapticSource.DestructiveButton else LiquidHapticSource.IconButton,
                        if (role == LiquidButtonRole.Destructive) LiquidSensoryFeedback.Warning
                        else LiquidSensoryFeedback.Impact
                    )
                    onClick()
                }
            ),
        backdrop = backdrop,
        shape = shape,
        style = glassStyle,
        contentColor = contentColor,
        accessibility = accessibility,
        contentAlignment = Alignment.Center,
        scaleObserver = {
            pressState.progress
            pressState.hoverAnim.value
            pressState.pullXAnim.value
            pressState.pullYAnim.value
        },
        onMetaballManagedChanged = { pressState.isMetaballManaged = it },
        surfaceModifier = if (effectiveStyle == LiquidButtonStyle.Plain) {
            Modifier.liquidPressTransform(pressState, physics)
        } else {
            Modifier
                .liquidPressTransform(pressState, physics)
                .liquidPressSheenOverlay(
                    pressState = pressState,
                    physics = physics,
                    shape = shape
                )
        },
        overlayModifier = Modifier
    ) {
        Box(
            modifier = Modifier.liquidSmoothPressTransform(
                pressState = pressState,
                physics = physics,
                fadeOnPress = effectiveStyle == LiquidButtonStyle.Plain
            ),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}
