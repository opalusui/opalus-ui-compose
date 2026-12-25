package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.core.Animatable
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
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassOptics
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import kotlinx.coroutines.launch

/**
 * Button visual hierarchy aligned with SwiftUI `.buttonStyle(.glass / .glassProminent)`.
 */
enum class LiquidButtonStyle {
    Glass,
    GlassProminent,
    Secondary,
    Clear,
    Tinted,
    Plain
}

/**
 * Preset sizing tokens for [LiquidButton].
 */
enum class LiquidButtonSize {
    Small,
    Medium,
    Large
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
    val pressedScale: Float = 0.96f,
    val pressDampingRatio: Float = 0.55f,
    val pressStiffness: Float = 650f,
    val highlightSheenAlpha: Float = 0.24f
)

object LiquidButtonDefaults {

    @Composable
    fun colors(
        isDark: Boolean = LiquidTheme.isDark,
        accentColor: Color = LocalLiquidColorScheme.current.accent,
        glassSurface: Color = LocalLiquidColorScheme.current.glassSurface,
        prominentSurface: Color = accentColor.copy(alpha = 0.96f),
        secondarySurface: Color = if (!isDark) Color(0xFF787880).copy(alpha = 0.14f) else Color(0xFF3A3A3D),
        clearSurface: Color = LocalLiquidColorScheme.current.glassClearSurface,
        tintedSurface: Color = if (!isDark) accentColor.copy(alpha = 0.15f) else Color(0xFF0A84FF).copy(alpha = 0.22f),
        borderColor: Color = LocalLiquidColorScheme.current.glassBorder,
        prominentBorderColor: Color = Color.White.copy(alpha = 0.28f),
        contentColor: Color = LocalLiquidColorScheme.current.onGlass,
        prominentContentColor: Color = LocalLiquidColorScheme.current.onProminent,
        tintedContentColor: Color = if (!isDark) Color(0xFF007AFF) else Color(0xFF409CFF)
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
        }

    fun optics(isDark: Boolean = false): LiquidGlassOptics = LiquidGlassOptics(
        blurRadius = 8.dp,
        refractionHeight = 12.dp,
        refractionAmount = 10.dp,
        highlightAlpha = if (!isDark) 0.72f else 0.42f,
        shadowRadius = 10.dp,
        shadowOffsetY = 2.5.dp,
        shadowAlpha = if (!isDark) 0.10f else 0.30f,
        innerShadowRadius = 3.dp,
        innerShadowAlpha = if (!isDark) 0.04f else 0.10f,
        borderWidth = 0.5.dp
    )

    fun physics(
        pressedScale: Float = 0.96f,
        pressDampingRatio: Float = 0.55f,
        pressStiffness: Float = 650f,
        highlightSheenAlpha: Float = 0.24f
    ): LiquidButtonPhysics = LiquidButtonPhysics(
        pressedScale = pressedScale,
        pressDampingRatio = pressDampingRatio,
        pressStiffness = pressStiffness,
        highlightSheenAlpha = highlightSheenAlpha
    )
}

internal fun resolveButtonGlassStyle(
    style: LiquidButtonStyle,
    isDark: Boolean,
    colors: LiquidButtonColors,
    optics: LiquidGlassOptics
): LiquidGlassStyle = when (style) {
    LiquidButtonStyle.Glass -> LiquidGlassDefaults.regular(
        isDark = isDark,
        interactive = true,
        optics = optics,
        surfaceColor = colors.glassSurface,
        borderColor = colors.borderColor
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
            adaptiveLuminance = false,
            highlightAlpha = 0f,
            shadowAlpha = 0f,
            innerShadowAlpha = 0f,
            borderWidth = 0.dp
        ),
        surfaceColor = colors.secondarySurface,
        borderColor = Color.Transparent
    )
    LiquidButtonStyle.Clear -> LiquidGlassDefaults.clear(
        isDark = isDark,
        interactive = true,
        optics = optics.copy(
            blurRadius = 4.dp,
            refractionHeight = 14.dp,
            refractionAmount = 14.dp,
            highlightAlpha = if (!isDark) 0.85f else 0.72f,
            shadowAlpha = if (!isDark) 0.10f else 0.28f
        ),
        surfaceColor = colors.clearSurface,
        borderColor = if (!isDark) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.24f)
    )
    LiquidButtonStyle.Tinted -> LiquidGlassDefaults.regular(
        isDark = isDark,
        tint = Color.Unspecified,
        interactive = true,
        optics = optics.copy(
            blurRadius = 0.dp,
            refractionAmount = 0.dp,
            adaptiveLuminance = false,
            highlightAlpha = 0f,
            shadowAlpha = 0f,
            innerShadowAlpha = 0f,
            borderWidth = 0.dp
        ),
        surfaceColor = colors.tintedSurface,
        borderColor = Color.Transparent
    )
    LiquidButtonStyle.Plain -> LiquidGlassDefaults.identity()
}

internal fun resolveButtonContentColor(
    style: LiquidButtonStyle,
    colors: LiquidButtonColors
): Color = when (style) {
    LiquidButtonStyle.GlassProminent -> colors.prominentContentColor
    LiquidButtonStyle.Tinted, LiquidButtonStyle.Plain -> colors.tintedContentColor
    else -> colors.contentColor
}

@Stable
internal class LiquidPressState {
    val pressAnim = Animatable(0f, 0.001f)
    var touchPos by mutableStateOf(Offset.Unspecified)
    val progress: Float get() = pressAnim.value
}

/**
 * Tracks pointer press on [PointerEventPass.Initial] without consuming events and applies
 * spring scale bounce WITHOUT clipping outer drop shadows.
 */
@Composable
internal fun rememberLiquidPressState(): LiquidPressState = remember { LiquidPressState() }

internal fun Modifier.liquidPressTracker(
    pressState: LiquidPressState,
    enabled: Boolean,
    physics: LiquidButtonPhysics
): Modifier = composed {
    val scope = rememberCoroutineScope()
    this
        .graphicsLayer {
            val p = pressState.pressAnim.value.coerceIn(0f, 1.25f)
            val s = 1f + (physics.pressedScale - 1f) * p
            scaleX = s
            scaleY = s
        }
        .pointerInput(enabled, physics, pressState) {
            if (!enabled) {
                scope.launch { pressState.pressAnim.snapTo(0f) }
                return@pointerInput
            }
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val active = event.changes.firstOrNull { it.pressed }
                    if (active != null) {
                        pressState.touchPos = active.position
                        if (pressState.pressAnim.targetValue < 0.99f) {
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
                        }
                    } else if (pressState.pressAnim.targetValue > 0.01f) {
                        scope.launch {
                            pressState.pressAnim.animateTo(
                                0f,
                                spring(
                                    dampingRatio = physics.pressDampingRatio,
                                    stiffness = physics.pressStiffness,
                                    visibilityThreshold = 0.001f
                                )
                            )
                        }
                    }
                }
            }
        }
}

/**
 * Draws the touch-tracking radial sheen clipped strictly to [shape] via `clipPath`,
 * so outer drop shadows on the parent `drawBackdrop` modifier remain 100% unclipped.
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
        if (p > 0.005f && physics.highlightSheenAlpha > 0f) {
            val center = if (pressState.touchPos == Offset.Unspecified) {
                Offset(size.width / 2f, size.height / 2f)
            } else {
                pressState.touchPos
            }
            val radius = size.maxDimension.coerceAtLeast(1f) * 0.95f
            sheenPath.reset()
            sheenPath.addOutline(shape.createOutline(size, layoutDirection, this))
            clipPath(sheenPath) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = physics.highlightSheenAlpha * p),
                            Color.White.copy(alpha = physics.highlightSheenAlpha * 0.28f * p),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radius
                    ),
                    blendMode = BlendMode.Plus
                )
            }
        }
    }
}

/**
 * Combined press-scale + unclipped radial sheen helper for segment items inside containers
 * (e.g. [LiquidControlGroup] items and [LiquidStepper] halves).
 */
internal fun Modifier.liquidInteractivePress(
    enabled: Boolean,
    physics: LiquidButtonPhysics,
    shape: Shape = Capsule()
): Modifier = composed {
    val pressState = rememberLiquidPressState()
    this
        .liquidPressTracker(pressState = pressState, enabled = enabled, physics = physics)
        .liquidPressSheenOverlay(pressState = pressState, physics = physics, shape = shape)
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
    size: LiquidButtonSize = LiquidButtonSize.Medium,
    shape: Shape = Capsule(),
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidButtonColors = LiquidButtonDefaults.colors(),
    dimensions: LiquidButtonDimensions = LiquidButtonDefaults.dimensions(size),
    optics: LiquidGlassOptics = LiquidButtonDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidButtonPhysics = LiquidButtonDefaults.physics(),
    content: @Composable RowScope.() -> Unit
) {
    val isDark = LiquidTheme.isDark
    val accessibility = LocalLiquidAccessibility.current
    val glassStyle = resolveButtonGlassStyle(style, isDark, colors, optics)
    val contentColor = resolveButtonContentColor(style, colors)
    val interactionSource = remember { MutableInteractionSource() }
    val pressState = rememberLiquidPressState()

    LiquidGlassSurface(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .liquidPressTracker(pressState = pressState, enabled = enabled, physics = physics)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .defaultMinSize(minWidth = dimensions.minWidth, minHeight = dimensions.minHeight),
        backdrop = backdrop,
        shape = shape,
        style = glassStyle,
        contentColor = contentColor,
        accessibility = accessibility,
        scaleObserver = { pressState.progress },
        overlayModifier = Modifier.liquidPressSheenOverlay(
            pressState = pressState,
            physics = physics,
            shape = shape
        )
    ) {
        Row(
            modifier = Modifier.padding(dimensions.contentPadding),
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
    shape: Shape = CircleShape,
    size: Dp = 44.dp,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidButtonColors = LiquidButtonDefaults.colors(),
    optics: LiquidGlassOptics = LiquidButtonDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidButtonPhysics = LiquidButtonDefaults.physics(),
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LiquidTheme.isDark
    val accessibility = LocalLiquidAccessibility.current
    val glassStyle = resolveButtonGlassStyle(style, isDark, colors, optics)
    val contentColor = resolveButtonContentColor(style, colors)
    val interactionSource = remember { MutableInteractionSource() }
    val pressState = rememberLiquidPressState()

    LiquidGlassSurface(
        modifier = modifier
            .size(size)
            .alpha(if (enabled) 1f else 0.45f)
            .liquidPressTracker(pressState = pressState, enabled = enabled, physics = physics)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        backdrop = backdrop,
        shape = shape,
        style = glassStyle,
        contentColor = contentColor,
        accessibility = accessibility,
        contentAlignment = Alignment.Center,
        scaleObserver = { pressState.progress },
        overlayModifier = Modifier.liquidPressSheenOverlay(
            pressState = pressState,
            physics = physics,
            shape = shape
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}
