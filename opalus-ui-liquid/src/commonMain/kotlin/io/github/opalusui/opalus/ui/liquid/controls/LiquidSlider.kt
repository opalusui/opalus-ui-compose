package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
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
import kotlin.math.roundToInt
import kotlin.math.tanh

@Immutable
data class LiquidSliderColors(
    val activeTrackColor: Color,
    val inactiveTrackColor: Color,
    val tickColor: Color,
    val thumbColor: Color,
    val thumbActiveTint: Color,
    val thumbBorderColor: Color
)

/**
 * Dimensions matching Apple iOS 26/27 HIG slider proportions:
 * slim `5.dp` capsule track, horizontal lozenge thumb `38×24.dp` (`~1.58:1`),
 * and optional tick marks positioned cleanly BELOW the track.
 */
@Immutable
data class LiquidSliderDimensions(
    val height: Dp = 40.dp,
    val trackHeight: Dp = 5.dp,
    val activeTrackScaleY: Float = 1.25f,
    val thumbIdleWidth: Dp = 38.dp,
    val thumbIdleHeight: Dp = 24.dp,
    val thumbActiveWidthScale: Float = 1.32f,
    val thumbActiveHeightScale: Float = 1.18f,
    val tickTopGap: Dp = 3.dp
)

@Immutable
data class LiquidSliderOptics(
    val refractionHeightMin: Dp = 5.dp,
    val refractionHeightMax: Dp = 11.dp,
    val refractionAmount: Dp = 9.dp,
    val highlightAlpha: Float = 0.78f,
    val shadowRadius: Dp = 6.dp,
    val shadowOffsetY: Dp = 2.dp,
    val shadowAlpha: Float = 0.13f,
    val innerShadowRadius: Dp = 2.5.dp,
    val innerShadowAlpha: Float = 0.04f,
    val chromaticAberration: Boolean = false,
    val adaptiveLuminance: Boolean = true
)

@Immutable
data class LiquidSliderPhysics(
    val maxOverhang: Dp = 10.dp,
    val growDampingRatio: Float = 0.48f,
    val growStiffness: Float = 1020f,
    val shrinkDampingRatio: Float = 0.62f,
    val shrinkStiffness: Float = 360f,
    val overhangReturnDampingRatio: Float = 0.58f,
    val overhangReturnStiffness: Float = 420f
)

object LiquidSliderDefaults {

    @Composable
    fun colors(
        isDark: Boolean = LiquidTheme.isDark,
        activeTrackColor: Color = LocalLiquidColorScheme.current.accent,
        inactiveTrackColor: Color = if (!isDark) Color(0xFF787880).copy(alpha = 0.24f) else Color.White.copy(alpha = 0.28f),
        tickColor: Color = if (!isDark) Color.Black.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.35f),
        thumbColor: Color = if (!isDark) Color.White else Color(0xFFF2F4F7),
        thumbActiveTint: Color = Color.White.copy(alpha = 0.10f),
        thumbBorderColor: Color = Color.White.copy(alpha = if (!isDark) 0.85f else 0.50f)
    ): LiquidSliderColors = LiquidSliderColors(
        activeTrackColor = activeTrackColor,
        inactiveTrackColor = inactiveTrackColor,
        tickColor = tickColor,
        thumbColor = thumbColor,
        thumbActiveTint = thumbActiveTint,
        thumbBorderColor = thumbBorderColor
    )

    fun dimensions(): LiquidSliderDimensions = LiquidSliderDimensions()

    fun optics(isDark: Boolean = false): LiquidSliderOptics = LiquidSliderOptics(
        shadowAlpha = if (!isDark) 0.13f else 0.28f,
        highlightAlpha = if (!isDark) 0.78f else 0.62f,
        innerShadowAlpha = if (!isDark) 0.04f else 0.08f
    )

    fun physics(): LiquidSliderPhysics = LiquidSliderPhysics()
}

internal fun sliderValueToFraction(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>
): Float {
    val span = valueRange.endInclusive - valueRange.start
    if (span <= 0f) return 0f
    return ((value - valueRange.start) / span).coerceIn(0f, 1f)
}

internal fun sliderFractionToValue(
    fraction: Float,
    valueRange: ClosedFloatingPointRange<Float>
): Float {
    val clamped = fraction.coerceIn(0f, 1f)
    return valueRange.start + (valueRange.endInclusive - valueRange.start) * clamped
}

internal fun snapSliderFraction(fraction: Float, steps: Int): Float {
    val clamped = fraction.coerceIn(0f, 1f)
    if (steps <= 0) return clamped
    val intervals = steps + 1
    val snappedIndex = (clamped * intervals).roundToInt().coerceIn(0, intervals)
    return snappedIndex.toFloat() / intervals.toFloat()
}

/**
 * Smooth rubber-band displacement beyond `[0f, 1f]` using `tanh` resistance.
 */
internal fun computeSliderOverhang(
    rawFraction: Float,
    maxOverhangRatio: Float = 0.08f
): Float {
    if (maxOverhangRatio <= 0f) return 0f
    return when {
        rawFraction < 0f -> -tanh(((-rawFraction) / maxOverhangRatio).toDouble()).toFloat() * maxOverhangRatio
        rawFraction > 1f -> tanh((((rawFraction - 1f)) / maxOverhangRatio).toDouble()).toFloat() * maxOverhangRatio
        else -> 0f
    }
}

/**
 * iOS 26/27 Liquid Glass slider with horizontal lozenge thumb, subtle below-track tick marks,
 * active refractive glass droplet morphing, and smooth boundary overhang resistance.
 */
@Composable
fun LiquidSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidSliderColors = LiquidSliderDefaults.colors(),
    dimensions: LiquidSliderDimensions = LiquidSliderDefaults.dimensions(),
    optics: LiquidSliderOptics = LiquidSliderDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidSliderPhysics = LiquidSliderDefaults.physics()
) {
    val accessibility = LocalLiquidAccessibility.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentValueRange by rememberUpdatedState(valueRange)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val currentSteps by rememberUpdatedState(steps)

    val pressAnim = remember { Animatable(0f, 0.001f) }
    val overhangAnim = remember { Animatable(0f, 0.001f) }
    val fraction = sliderValueToFraction(value, valueRange)

    val trackBackdrop = rememberLayerBackdrop()
    val combinedBackdrop = rememberCombinedBackdrop(backdrop, trackBackdrop)
    val thumbShape = remember { Capsule() }
    val containerHeight = if (steps > 0) (dimensions.height + 10.dp) else dimensions.height

    LaunchedEffect(enabled) {
        if (!enabled) {
            pressAnim.snapTo(0f)
            overhangAnim.snapTo(0f)
        }
    }

    DisableSelection {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .height(containerHeight)
                .alpha(if (enabled) 1f else 0.45f)
                .semantics {
                    progressBarRangeInfo = ProgressBarRangeInfo(
                        current = value.coerceIn(valueRange.start, valueRange.endInclusive),
                        range = valueRange,
                        steps = steps.coerceAtLeast(0)
                    )
                    if (enabled) {
                        setProgress { target ->
                            val f = snapSliderFraction(
                                sliderValueToFraction(target, currentValueRange),
                                currentSteps
                            )
                            currentOnValueChange(sliderFractionToValue(f, currentValueRange))
                            true
                        }
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            val totalWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val thumbIdleWidthPx = with(density) { dimensions.thumbIdleWidth.toPx() }
            val maxOverhangPx = with(density) { physics.maxOverhang.toPx() }
            val maxOverhangRatio = (maxOverhangPx / totalWidthPx).coerceIn(0f, 0.2f)
            val trackUsableSpanPx = (totalWidthPx - thumbIdleWidthPx).coerceAtLeast(1f)
            // Keep track Y center anchored to dimensions.height/2 so Continuous & Stepped sliders align identically
            val trackCenterYPx = with(density) { (dimensions.height / 2f).toPx() }

            val gestureModifier = Modifier.pointerInput(enabled, totalWidthPx, thumbIdleWidthPx, maxOverhangRatio, physics) {
                if (!enabled) return@pointerInput

                fun updateFromX(x: Float) {
                    val raw = (x - thumbIdleWidthPx / 2f) / trackUsableSpanPx
                    val snapped = snapSliderFraction(raw, currentSteps)
                    val nextVal = sliderFractionToValue(snapped, currentValueRange)
                    currentOnValueChange(nextVal)
                    val overhang = computeSliderOverhang(raw, maxOverhangRatio)
                    scope.launch { overhangAnim.snapTo(overhang) }
                }

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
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
                    updateFromX(down.position.x)

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) break
                            change.consume()
                            updateFromX(change.position.x)
                        }
                    } finally {
                        scope.launch {
                            pressAnim.animateTo(
                                0f,
                                spring(
                                    dampingRatio = physics.shrinkDampingRatio,
                                    stiffness = physics.shrinkStiffness,
                                    visibilityThreshold = 0.001f
                                )
                            )
                        }
                        scope.launch {
                            overhangAnim.animateTo(
                                0f,
                                spring(
                                    dampingRatio = physics.overhangReturnDampingRatio,
                                    stiffness = physics.overhangReturnStiffness,
                                    visibilityThreshold = 0.001f
                                )
                            )
                        }
                        currentOnFinished?.invoke()
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(gestureModifier),
                contentAlignment = Alignment.CenterStart
            ) {
                // Track layer recorded for refraction inside the active glass thumb
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(trackBackdrop)
                        .drawWithContent {
                            val p = pressAnim.value.coerceIn(0f, 1f)
                            val trackH = dimensions.trackHeight.toPx() * lerp(1f, dimensions.activeTrackScaleY, p)
                            val centerY = trackCenterYPx
                            val startX = thumbIdleWidthPx * 0.25f
                            val endX = size.width - thumbIdleWidthPx * 0.25f
                            val railW = (endX - startX).coerceAtLeast(1f)
                            val corner = CornerRadius(trackH / 2f, trackH / 2f)

                            // Inactive rail
                            drawRoundRect(
                                color = colors.inactiveTrackColor,
                                topLeft = Offset(startX, centerY - trackH / 2f),
                                size = Size(railW, trackH),
                                cornerRadius = corner
                            )

                            // Active leading fill
                            val thumbCenterX = thumbIdleWidthPx / 2f +
                                (fraction + overhangAnim.value * 0.45f).coerceIn(0f, 1f) * trackUsableSpanPx
                            val fillW = (thumbCenterX - startX).coerceIn(0f, railW)
                            if (fillW > 0.5f) {
                                drawRoundRect(
                                    color = colors.activeTrackColor,
                                    topLeft = Offset(startX, centerY - trackH / 2f),
                                    size = Size(fillW, trackH),
                                    cornerRadius = corner
                                )
                            }

                            // HIG tick marks placed cleanly BELOW the track (never crossing the fill)
                            if (steps > 0) {
                                val intervals = steps + 1
                                val tickY = centerY + dimensions.trackHeight.toPx() / 2f + dimensions.tickTopGap.toPx()
                                val tickW = 2.dp.toPx()
                                val tickH = 5.5.dp.toPx()
                                val tickCorner = CornerRadius(tickW / 2f, tickW / 2f)
                                for (i in 0..intervals) {
                                    val tf = i.toFloat() / intervals.toFloat()
                                    val tx = thumbIdleWidthPx / 2f + tf * trackUsableSpanPx
                                    drawRoundRect(
                                        color = colors.tickColor,
                                        topLeft = Offset(tx - tickW / 2f, tickY),
                                        size = Size(tickW, tickH),
                                        cornerRadius = tickCorner
                                    )
                                }
                            }
                        }
                )

                // Thumb layer (opaque lozenge when idle -> refractive Liquid Glass droplet when active)
                val thumbModifier = Modifier.layout { measurable, boxConstraints ->
                    val p = pressAnim.value.coerceIn(0f, 1f)
                    val idleW = dimensions.thumbIdleWidth.toPx()
                    val idleH = dimensions.thumbIdleHeight.toPx()
                    val wPx = lerp(idleW, idleW * dimensions.thumbActiveWidthScale, p).roundToInt().coerceAtLeast(1)
                    val hPx = lerp(idleH, idleH * dimensions.thumbActiveHeightScale, p).roundToInt().coerceAtLeast(1)
                    val placeable = measurable.measure(Constraints.fixed(wPx, hPx))

                    val centerX = idleW / 2f + fraction * trackUsableSpanPx + overhangAnim.value * totalWidthPx
                    val xPx = (centerX - wPx / 2f).roundToInt()
                    val yPx = (trackCenterYPx - hPx / 2f).roundToInt()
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
                                color = Color.Black.copy(alpha = if (accessibility.increaseContrast) 0.40f else 0.08f),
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
                                        color = Color.Black.copy(alpha = lerp(optics.shadowAlpha, (optics.shadowAlpha + 0.04f).coerceAtMost(0.32f), p)),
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
                                        color = Color.Black.copy(alpha = 0.06f),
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
}
