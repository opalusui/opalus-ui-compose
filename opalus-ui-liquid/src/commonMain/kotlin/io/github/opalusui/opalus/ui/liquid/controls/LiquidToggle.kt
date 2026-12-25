package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Immutable
data class LiquidToggleColors(
    val checkedTrackColor: Color,
    val uncheckedTrackColor: Color,
    val trackBorderColor: Color,
    val thumbColor: Color,
    val thumbActiveTint: Color,
    val thumbBorderColor: Color
)

/**
 * Dimensions matching Apple iOS 26/27 HIG switch proportions:
 * sleek `64×28.dp` capsule track (`~2.29:1`) with elongated horizontal pill thumb `38×24.dp` (`~1.58:1`).
 */
@Immutable
data class LiquidToggleDimensions(
    val width: Dp = 64.dp,
    val height: Dp = 28.dp,
    val thumbPadding: Dp = 2.dp,
    val thumbIdleWidth: Dp = 38.dp,
    val thumbActiveWidthScale: Float = 1.18f,
    val thumbActiveHeightScale: Float = 1.38f
)

@Immutable
data class LiquidToggleOptics(
    val refractionHeightMin: Dp = 4.dp,
    val refractionHeightMax: Dp = 10.dp,
    val refractionAmount: Dp = 9.dp,
    val highlightAlpha: Float = 0.72f,
    val shadowRadius: Dp = 5.dp,
    val shadowOffsetY: Dp = 1.5.dp,
    val shadowAlpha: Float = 0.16f,
    val innerShadowRadius: Dp = 3.dp,
    val innerShadowAlpha: Float = 0.08f,
    val chromaticAberration: Boolean = false,
    val adaptiveLuminance: Boolean = true
)

@Immutable
data class LiquidTogglePhysics(
    val dragThresholdPx: Float = 6f,
    val slideDampingRatio: Float = 0.72f,
    val slideStiffness: Float = 520f,
    val growDampingRatio: Float = 0.48f,
    val growStiffness: Float = 980f,
    val shrinkDampingRatio: Float = 0.62f,
    val shrinkStiffness: Float = 360f
)

object LiquidToggleDefaults {

    @Composable
    fun colors(
        isDark: Boolean = LiquidTheme.isDark,
        checkedTrackColor: Color = LocalLiquidColorScheme.current.success,
        uncheckedTrackColor: Color = if (!isDark) Color(0xFF787880).copy(alpha = 0.16f) else Color(0xFF787880).copy(alpha = 0.36f),
        trackBorderColor: Color = if (!isDark) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.08f),
        thumbColor: Color = LocalLiquidColorScheme.current.controlThumb,
        thumbActiveTint: Color = Color.White.copy(alpha = 0.10f),
        thumbBorderColor: Color = Color.White.copy(alpha = if (!isDark) 0.82f else 0.44f)
    ): LiquidToggleColors = LiquidToggleColors(
        checkedTrackColor = checkedTrackColor,
        uncheckedTrackColor = uncheckedTrackColor,
        trackBorderColor = trackBorderColor,
        thumbColor = thumbColor,
        thumbActiveTint = thumbActiveTint,
        thumbBorderColor = thumbBorderColor
    )

    fun dimensions(
        width: Dp = 64.dp,
        height: Dp = 28.dp,
        thumbPadding: Dp = 2.dp,
        thumbIdleWidth: Dp = 38.dp,
        thumbActiveWidthScale: Float = 1.18f,
        thumbActiveHeightScale: Float = 1.38f
    ): LiquidToggleDimensions = LiquidToggleDimensions(
        width = width,
        height = height,
        thumbPadding = thumbPadding,
        thumbIdleWidth = thumbIdleWidth,
        thumbActiveWidthScale = thumbActiveWidthScale,
        thumbActiveHeightScale = thumbActiveHeightScale
    )

    fun optics(isDark: Boolean = false): LiquidToggleOptics = LiquidToggleOptics(
        shadowAlpha = if (!isDark) 0.13f else 0.28f,
        highlightAlpha = if (!isDark) 0.76f else 0.58f,
        innerShadowAlpha = if (!isDark) 0.04f else 0.08f,
        shadowRadius = 4.5.dp
    )

    fun physics(): LiquidTogglePhysics = LiquidTogglePhysics()
}

internal fun computeToggleFraction(dragX: Float, trackSpanPx: Float): Float {
    if (trackSpanPx <= 0f) return 0f
    return (dragX / trackSpanPx).coerceIn(0f, 1f)
}

/**
 * iOS 26/27 Liquid Glass switch control.
 * Resting state displays a crisp white elongated pill thumb; pressing or dragging morphs it into
 * an expanded translucent refractive Liquid Glass droplet sampling both background and track.
 */
@Composable
fun LiquidToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidToggleColors = LiquidToggleDefaults.colors(),
    dimensions: LiquidToggleDimensions = LiquidToggleDefaults.dimensions(),
    optics: LiquidToggleOptics = LiquidToggleDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidTogglePhysics = LiquidToggleDefaults.physics()
) {
    val accessibility = LocalLiquidAccessibility.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentChecked by rememberUpdatedState(checked)
    val currentOnCheckedChange by rememberUpdatedState(onCheckedChange)

    val fractionAnim = remember { Animatable(if (checked) 1f else 0f, 0.001f) }
    val pressAnim = remember { Animatable(0f, 0.001f) }

    LaunchedEffect(checked) {
        fractionAnim.animateTo(
            targetValue = if (checked) 1f else 0f,
            animationSpec = spring(
                dampingRatio = physics.slideDampingRatio,
                stiffness = physics.slideStiffness,
                visibilityThreshold = 0.001f
            )
        )
    }

    val trackBackdrop = rememberLayerBackdrop()
    val combinedBackdrop = rememberCombinedBackdrop(backdrop, trackBackdrop)
    val thumbShape = remember { Capsule() }

    val trackWidthPx = with(density) { dimensions.width.toPx() }
    val padPx = with(density) { dimensions.thumbPadding.toPx() }
    val thumbIdleHeight = (dimensions.height - dimensions.thumbPadding * 2).coerceAtLeast(12.dp)
    val thumbIdleWidthPx = with(density) { dimensions.thumbIdleWidth.toPx() }
    val travelSpanPx = (trackWidthPx - padPx * 2f - thumbIdleWidthPx).coerceAtLeast(1f)

    DisableSelection {
        Box(
            modifier = modifier
                .width(dimensions.width)
                .height(dimensions.height)
                .alpha(if (enabled) 1f else 0.45f)
                .semantics(mergeDescendants = true) {
                    role = Role.Switch
                    toggleableState = ToggleableState(checked)
                    if (enabled) {
                        onClick {
                            currentOnCheckedChange(!currentChecked)
                            true
                        }
                    }
                }
                .pointerInput(enabled, travelSpanPx, physics) {
                    if (!enabled) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()

                        val startX = down.position.x
                        val startFraction = fractionAnim.value
                        var dragged = false

                        scope.launch {
                            pressAnim.animateTo(
                                1f,
                                spring(
                                    dampingRatio = physics.growDampingRatio,
                                    stiffness = physics.growStiffness,
                                    visibilityThreshold = 0.001f
                                )
                            )
                        }

                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id }
                                if (change == null || !change.pressed) break
                                change.consume()

                                val deltaX = change.position.x - startX
                                if (abs(deltaX) >= physics.dragThresholdPx) {
                                    dragged = true
                                }
                                if (dragged) {
                                    val nextFraction = computeToggleFraction(
                                        dragX = startFraction * travelSpanPx + deltaX,
                                        trackSpanPx = travelSpanPx
                                    )
                                    scope.launch { fractionAnim.snapTo(nextFraction) }
                                }
                            }
                        } finally {
                            val nextChecked = if (dragged) {
                                fractionAnim.value >= 0.5f
                            } else {
                                !currentChecked
                            }
                            if (nextChecked != currentChecked) {
                                currentOnCheckedChange(nextChecked)
                            }
                            scope.launch {
                                fractionAnim.animateTo(
                                    targetValue = if (nextChecked) 1f else 0f,
                                    animationSpec = spring(
                                        dampingRatio = physics.slideDampingRatio,
                                        stiffness = physics.slideStiffness,
                                        visibilityThreshold = 0.001f
                                    )
                                )
                            }
                            scope.launch {
                                pressAnim.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = physics.shrinkDampingRatio,
                                        stiffness = physics.shrinkStiffness,
                                        visibilityThreshold = 0.001f
                                    )
                                )
                            }
                        }
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            // Track layer (recorded into trackBackdrop so the active glass thumb refracts it)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(trackBackdrop)
                    .drawWithContent {
                        val f = fractionAnim.value.coerceIn(0f, 1f)
                        val trackColor = lerpColor(colors.uncheckedTrackColor, colors.checkedTrackColor, f)
                        val corner = CornerRadius(size.height / 2f, size.height / 2f)
                        drawRoundRect(color = trackColor, cornerRadius = corner)
                        val effectiveTrackBorder = if (accessibility.increaseContrast) {
                            if (f >= 0.5f) Color(0xFF146C2E) else Color.Black
                        } else {
                            colors.trackBorderColor
                        }
                        val effectiveBorderW = if (accessibility.increaseContrast) 1.5.dp.toPx() else 0.5.dp.toPx()
                        drawRoundRect(
                            color = effectiveTrackBorder,
                            cornerRadius = corner,
                            style = Stroke(width = effectiveBorderW)
                        )
                    }
            )

            // Thumb layer (opaque pill when idle -> refractive Liquid Glass droplet when active)
            val thumbModifier = Modifier
                .layout { measurable, boxConstraints ->
                    val p = pressAnim.value.coerceIn(0f, 1f)
                    val idleWPx = dimensions.thumbIdleWidth.toPx()
                    val idleHPx = thumbIdleHeight.toPx()
                    val wPx = lerp(idleWPx, idleWPx * dimensions.thumbActiveWidthScale, p).roundToInt().coerceAtLeast(1)
                    val hPx = lerp(idleHPx, idleHPx * dimensions.thumbActiveHeightScale, p).roundToInt().coerceAtLeast(1)
                    val placeable = measurable.measure(Constraints.fixed(wPx, hPx))
                    val xPx = (padPx + fractionAnim.value.coerceIn(0f, 1f) * travelSpanPx - (wPx - idleWPx) / 2f).roundToInt()
                    val yPx = ((dimensions.height.toPx() - hPx) / 2f).roundToInt()
                    layout(boxConstraints.maxWidth, boxConstraints.maxHeight) {
                        placeable.place(xPx, yPx)
                    }
                }

            if (accessibility.reduceTransparency) {
                Box(
                    modifier = thumbModifier
                        .background(colors.thumbColor, thumbShape)
                        .border(
                            width = if (accessibility.increaseContrast) 1.dp else 0.5.dp,
                            color = if (accessibility.increaseContrast) Color.Black else Color.Black.copy(alpha = 0.08f),
                            shape = thumbShape
                        )
                )
            } else {
                Box(
                    modifier = thumbModifier
                        .drawBackdrop(
                            backdrop = combinedBackdrop,
                            shape = { thumbShape },
                            effects = {
                                val p = pressAnim.value.coerceIn(0f, 1f)
                                if (optics.adaptiveLuminance) vibrancy()
                                lens(
                                    refractionHeight = lerp(
                                        optics.refractionHeightMin.toPx(),
                                        optics.refractionHeightMax.toPx(),
                                        p
                                    ),
                                    refractionAmount = optics.refractionAmount.toPx() * p.coerceAtLeast(0.004f),
                                    depthEffect = true,
                                    chromaticAberration = optics.chromaticAberration
                                )
                            },
                            highlight = {
                                val p = pressAnim.value.coerceIn(0f, 1f)
                                Highlight.Default.copy(alpha = (optics.highlightAlpha * p).coerceAtLeast(0.004f))
                            },
                            shadow = {
                                val p = pressAnim.value.coerceIn(0f, 1f)
                                Shadow(
                                    radius = optics.shadowRadius,
                                    offset = DpOffset(0.dp, optics.shadowOffsetY),
                                    color = Color.Black.copy(alpha = lerp(optics.shadowAlpha, (optics.shadowAlpha + 0.06f).coerceAtMost(0.45f), p)),
                                    alpha = 1f
                                )
                            },
                            innerShadow = {
                                val p = pressAnim.value.coerceIn(0f, 1f)
                                InnerShadow(
                                    radius = optics.innerShadowRadius,
                                    offset = DpOffset.Zero,
                                    color = Color.Black.copy(alpha = (optics.innerShadowAlpha * p).coerceAtLeast(0.004f)),
                                    alpha = 1f
                                )
                            },
                            onDrawSurface = {
                                val p = pressAnim.value.coerceIn(0f, 1f)
                                drawRect(color = colors.thumbColor, alpha = (1f - p * 0.94f).coerceIn(0f, 1f))
                                drawRect(color = colors.thumbActiveTint, alpha = p)
                                if (p > 0.01f) {
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            0.0f to Color.White.copy(alpha = 0.30f * p),
                                            0.45f to Color.Transparent,
                                            startY = 0f,
                                            endY = size.height
                                        )
                                    )
                                }
                            }
                        )
                        .drawWithContent {
                            drawContent()
                            val p = pressAnim.value.coerceIn(0f, 1f)
                            val corner = CornerRadius(size.height / 2f, size.height / 2f)
                            if (p > 0.05f) {
                                drawRoundRect(
                                    brush = Brush.linearGradient(
                                        0.0f to Color.White.copy(alpha = 0.90f * p),
                                        0.4f to Color.White.copy(alpha = 0.16f * p),
                                        1.0f to Color.White.copy(alpha = 0.52f * p),
                                        start = Offset.Zero,
                                        end = Offset(size.width, size.height)
                                    ),
                                    cornerRadius = corner,
                                    style = Stroke(width = 1.1.dp.toPx())
                                )
                            } else {
                                drawRoundRect(
                                    color = Color.Black.copy(alpha = 0.04f),
                                    cornerRadius = corner,
                                    style = Stroke(width = 0.5.dp.toPx())
                                )
                            }
                        }
                )
            }
        }
    }
}
