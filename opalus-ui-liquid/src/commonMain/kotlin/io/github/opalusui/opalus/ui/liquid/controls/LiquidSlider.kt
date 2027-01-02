package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidRenderQuality
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.drawBehind
import io.github.opalusui.opalus.ui.liquid.foundation.frostedGlass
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
import io.github.opalusui.opalus.ui.liquid.LiquidBoundaryEdge
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidGlassOpticsOverride
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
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
    val activeTrackScaleY: Float = 1.20f,
    val thumbIdleWidth: Dp = 38.dp,
    val thumbIdleHeight: Dp = 24.dp,
    val thumbActiveWidthScale: Float = 1.18f,
    val thumbActiveHeightScale: Float = 1.28f,
    val tickTopGap: Dp = 3.dp
)

@Immutable
data class LiquidSliderOptics(
    val refractionHeightMin: Dp = 5.dp,
    val refractionHeightMax: Dp = 12.5.dp,
    val refractionAmount: Dp = 9.5.dp,
    val highlightAlpha: Float = 0.58f,
    val shadowRadius: Dp = 5.dp,
    val shadowOffsetY: Dp = 1.5.dp,
    val shadowAlpha: Float = 0.10f,
    val innerShadowRadius: Dp = 2.dp,
    val innerShadowAlpha: Float = 0.03f,
    val chromaticAberration: Boolean = true,
    val adaptiveLuminance: Boolean = true
)

@Immutable
data class LiquidSliderPhysics(
    val maxOverhang: Dp = 14.dp,
    val growDampingRatio: Float = 0.46f,
    val growStiffness: Float = 1280f,
    val shrinkDampingRatio: Float = 0.46f,
    val shrinkStiffness: Float = 115f,
    val overhangReturnDampingRatio: Float = 0.96f,
    val overhangReturnStiffness: Float = 320f,
    val dragStiffness: Float = 120f,
    val dragDampingRatio: Float = 1.0f,
    val velocityHorizontalFactor: Float = 0.16f,
    val velocityVerticalFactor: Float = 0.30f,
    val maxVelocityStretch: Float = 0.08f
)

object LiquidSliderDefaults {

    @Composable
    fun colors(
        isDark: Boolean = LiquidTheme.isDark,
        activeTrackColor: Color = LocalLiquidColorScheme.current.accent,
        inactiveTrackColor: Color = if (!isDark) Color(0xFF787880).copy(alpha = 0.24f) else Color.White.copy(alpha = 0.28f),
        tickColor: Color = if (!isDark) Color.Black.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.35f),
        thumbColor: Color = if (!isDark) Color.White else Color(0xFFF2F4F7),
        thumbActiveTint: Color = Color.White.copy(alpha = 0.02f),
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
        shadowAlpha = if (!isDark) 0.10f else 0.22f,
        highlightAlpha = if (!isDark) 0.58f else 0.44f,
        innerShadowAlpha = if (!isDark) 0.03f else 0.06f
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
    // Return the exact endpoints even when subtracting the range loses precision.
    if (fraction <= 0f) return valueRange.start
    if (fraction >= 1f) return valueRange.endInclusive
    return lerp(valueRange.start, valueRange.endInclusive, fraction).coerceIn(valueRange)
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
    tint: Color = Color.Unspecified,
    onEditingChanged: ((Boolean) -> Unit)? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    onStepCrossed: ((stepIndex: Int) -> Unit)? = null,
    onBoundaryReached: ((LiquidBoundaryEdge) -> Unit)? = null,
    minimumValueLabel: (@Composable () -> Unit)? = null,
    maximumValueLabel: (@Composable () -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidSliderColors = LiquidSliderDefaults.colors(
        activeTrackColor = if (tint != Color.Unspecified) tint else LocalLiquidColorScheme.current.accent
    ),
    dimensions: LiquidSliderDimensions = LiquidSliderDefaults.dimensions(),
    optics: LiquidSliderOptics = LiquidSliderDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidSliderPhysics = LiquidSliderDefaults.physics()
) {
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentValueRange by rememberUpdatedState(valueRange)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnEditingChanged by rememberUpdatedState(onEditingChanged)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val currentOnStepCrossed by rememberUpdatedState(onStepCrossed)
    val currentOnBoundaryReached by rememberUpdatedState(onBoundaryReached)
    val currentSteps by rememberUpdatedState(steps)

    val pressAnim = remember { Animatable(0f, 0.001f) }
    val overhangAnim = remember { Animatable(0f, 0.001f) }
    val velocityAnim = remember { Animatable(0f, 0.05f) }
    val fraction = sliderValueToFraction(value, valueRange)
    val visualFractionAnim = remember { Animatable(fraction, 0.0005f) }
    var simFraction by remember { mutableFloatStateOf(fraction) }
    var simVelocity by remember { mutableFloatStateOf(0f) }
    var dragTargetFraction by remember { mutableFloatStateOf(fraction) }
    var isSimulatingDrag by remember { mutableStateOf(false) }
    val dragJobHolder = remember { arrayOf<Job?>(null) }

    val quality = LocalLiquidRenderQuality.current
    val needsTrack by remember(quality, accessibility.reduceTransparency) {
        derivedStateOf {
            !accessibility.reduceTransparency && (quality == LiquidRenderQuality.Liquid ||
                (quality == LiquidRenderQuality.Frosted && pressAnim.value > 0.001f))
        }
    }
    val trackBackdrop = if (needsTrack) rememberLayerBackdrop() else null
    val thumbShape = remember { Capsule() }
    val containerHeight = if (steps > 0) (dimensions.height + 10.dp) else dimensions.height

    LaunchedEffect(fraction) {
        if (!isSimulatingDrag) {
            visualFractionAnim.animateTo(
                targetValue = fraction,
                animationSpec = spring(
                    dampingRatio = if (currentSteps > 0) 0.96f else physics.overhangReturnDampingRatio,
                    stiffness = if (currentSteps > 0) 320f else physics.overhangReturnStiffness,
                    visibilityThreshold = 0.0005f
                )
            )
        }
    }

    LaunchedEffect(enabled) {
        if (!enabled) {
            dragJobHolder[0]?.cancel()
            isSimulatingDrag = false
            pressAnim.snapTo(0f)
            overhangAnim.snapTo(0f)
            velocityAnim.snapTo(0f)
            visualFractionAnim.snapTo(fraction)
        }
    }

    DisableSelection {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            minimumValueLabel?.invoke()
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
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
            val currentThumbIdleWidthPx by rememberUpdatedState(thumbIdleWidthPx)
            val currentTrackUsableSpanPx by rememberUpdatedState(trackUsableSpanPx)
            val currentMaxOverhangRatio by rememberUpdatedState(maxOverhangRatio)
            val currentPhysics by rememberUpdatedState(physics)

            fun startDragSpringIfNeeded() {
                val existing = dragJobHolder[0]
                if (existing != null && existing.isActive) return
                dragJobHolder[0] = scope.launch {
                    var lastNanos = 0L
                    var pos = simFraction
                    var vel = simVelocity
                    while (isActive && isSimulatingDrag) {
                        val now = withFrameNanos { it }
                        if (lastNanos == 0L) {
                            lastNanos = now
                            continue
                        }
                        val dt = ((now - lastNanos) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
                        lastNanos = now

                        val subSteps = 4
                        val subDt = dt / subSteps
                        val target = dragTargetFraction
                        // Stepped sliders lock magnetically onto discrete ticks (critically damped, zero overshoot)
                        // while velocity still drives the droplet's organic shape stretch during hops.
                        val isStepped = currentSteps > 0
                        val k = if (isStepped) 240f else physics.dragStiffness
                        val damping = if (isStepped) 1.0f else physics.dragDampingRatio.coerceAtLeast(1.0f)
                        val omega = sqrt(k)
                        val c = 2f * damping * omega
                        // Slower, silky trailing lag with critically-damped zero-overshoot arrival:
                        // when the user stops dragging, the thumb glides softly into target without rebounding.
                        for (i in 0 until subSteps) {
                            val delta = target - pos
                            val a = k * delta - c * vel
                            vel += a * subDt
                            if (delta * vel > 0f) {
                                val maxApproachVel = omega * abs(delta)
                                if (abs(vel) > maxApproachVel) {
                                    vel = if (delta > 0f) maxApproachVel else -maxApproachVel
                                }
                            }
                            val nextPos = pos + vel * subDt
                            if (delta * (target - nextPos) < 0f) {
                                pos = target
                                vel = 0f
                            } else {
                                pos = nextPos
                            }
                            if (pos < 0f) {
                                pos = 0f
                                if (vel < 0f) vel = 0f
                            } else if (pos > 1f) {
                                pos = 1f
                                if (vel > 0f) vel = 0f
                            }
                        }
                        simFraction = pos
                        simVelocity = vel
                    }
                }
            }

            val gestureModifier = Modifier.pointerInput(enabled) {
                if (!enabled) return@pointerInput

                var lastStepIndex = -1
                var startBoundaryHit = false
                var endBoundaryHit = false

                fun updateFromX(x: Float, fireHaptics: Boolean) {
                    val raw = (x - currentThumbIdleWidthPx / 2f) / currentTrackUsableSpanPx
                    val snapped = snapSliderFraction(raw, currentSteps)
                    dragTargetFraction = snapped
                    val nextVal = sliderFractionToValue(snapped, currentValueRange)
                    currentOnValueChange(nextVal)

                    if (fireHaptics) {
                        if (currentSteps > 0) {
                            val stepIdx = (snapped * (currentSteps + 1)).roundToInt()
                            if (stepIdx != lastStepIndex) {
                                lastStepIndex = stepIdx
                                haptics.perform(LiquidHapticSource.SliderStep, LiquidSensoryFeedback.Selection)
                                currentOnStepCrossed?.invoke(stepIdx)
                            }
                        } else {
                            if (raw <= 0f) {
                                if (!startBoundaryHit) {
                                    startBoundaryHit = true
                                    haptics.perform(LiquidHapticSource.SliderBoundary, LiquidSensoryFeedback.Impact)
                                    currentOnBoundaryReached?.invoke(LiquidBoundaryEdge.Start)
                                }
                            } else if (raw > 0.04f) {
                                startBoundaryHit = false
                            }
                            if (raw >= 1f) {
                                if (!endBoundaryHit) {
                                    endBoundaryHit = true
                                    haptics.perform(LiquidHapticSource.SliderBoundary, LiquidSensoryFeedback.Impact)
                                    currentOnBoundaryReached?.invoke(LiquidBoundaryEdge.End)
                                }
                            } else if (raw < 0.96f) {
                                endBoundaryHit = false
                            }
                        }
                    }

                    val overhang = computeSliderOverhang(raw, currentMaxOverhangRatio)
                    scope.launch {
                        overhangAnim.animateTo(
                            overhang,
                            spring(dampingRatio = 0.62f, stiffness = 240f, visibilityThreshold = 0.001f)
                        )
                    }
                }

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    haptics.prepare(
                        if (currentSteps > 0) LiquidHapticSource.SliderStep else LiquidHapticSource.SliderBoundary,
                        LiquidSensoryFeedback.Selection
                    )
                    dragJobHolder[0]?.cancel()
                    simFraction = visualFractionAnim.value.coerceIn(0f, 1f)
                    simVelocity = 0f
                    lastStepIndex = if (currentSteps > 0) (simFraction * (currentSteps + 1)).roundToInt() else -1
                    startBoundaryHit = simFraction <= 0.001f
                    endBoundaryHit = simFraction >= 0.999f
                    isSimulatingDrag = true
                    currentOnEditingChanged?.invoke(true)
                    startDragSpringIfNeeded()

                    scope.launch {
                        pressAnim.animateTo(
                            1f,
                            spring(
                                dampingRatio = currentPhysics.growDampingRatio,
                                stiffness = currentPhysics.growStiffness,
                                visibilityThreshold = 0.001f
                            )
                        )
                    }
                    updateFromX(down.position.x, fireHaptics = true)

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || !change.pressed) break
                            change.consume()
                            updateFromX(change.position.x, fireHaptics = true)
                        }
                    } finally {
                        dragJobHolder[0]?.cancel()
                        val releasePos = simFraction
                        val releaseVel = simVelocity.coerceIn(-3.2f, 3.2f)
                        val settleTarget = dragTargetFraction
                        isSimulatingDrag = false

                        scope.launch {
                            visualFractionAnim.snapTo(releasePos)
                            velocityAnim.snapTo(releaseVel)
                            launch {
                                velocityAnim.animateTo(
                                    0f,
                                    spring(
                                        dampingRatio = 0.50f,
                                        stiffness = 180f,
                                        visibilityThreshold = 0.05f
                                    )
                                )
                            }
                            launch {
                                val settleStiffness = if (currentSteps > 0) 240f else currentPhysics.dragStiffness
                                val settleOmega = sqrt(settleStiffness)
                                val settleDelta = settleTarget - releasePos
                                val safeReleaseVel = if (settleDelta * releaseVel > 0f) {
                                    val maxVel = settleOmega * abs(settleDelta)
                                    releaseVel.coerceIn(-maxVel, maxVel)
                                } else {
                                    0f
                                }
                                visualFractionAnim.animateTo(
                                    targetValue = settleTarget,
                                    animationSpec = spring(
                                        dampingRatio = 1.0f,
                                        stiffness = settleStiffness,
                                        visibilityThreshold = 0.0005f
                                    ),
                                    initialVelocity = safeReleaseVel
                                )
                            }
                            launch {
                                pressAnim.animateTo(
                                    0f,
                                    spring(
                                        dampingRatio = currentPhysics.shrinkDampingRatio,
                                        stiffness = currentPhysics.shrinkStiffness,
                                        visibilityThreshold = 0.001f
                                    )
                                )
                            }
                            launch {
                                overhangAnim.animateTo(
                                    0f,
                                    spring(
                                        dampingRatio = currentPhysics.overhangReturnDampingRatio,
                                        stiffness = currentPhysics.overhangReturnStiffness,
                                        visibilityThreshold = 0.001f
                                    )
                                )
                            }
                        }
                        currentOnEditingChanged?.invoke(false)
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
                        .then(if (trackBackdrop != null) Modifier.layerBackdrop(trackBackdrop) else Modifier)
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

                            // Active leading fill — maps 0..1 cleanly to 0..railW so 0% is empty and 100% reaches the full right edge
                            val displayFrac = (if (isSimulatingDrag) simFraction else visualFractionAnim.value).coerceIn(0f, 1f)
                            val fillFrac = (displayFrac + overhangAnim.value * 0.45f).coerceIn(0f, 1f)
                            val fillW = (railW * fillFrac).coerceIn(0f, railW)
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

                    layout(boxConstraints.maxWidth, boxConstraints.maxHeight) {
                        val displayFrac = (if (isSimulatingDrag) simFraction else visualFractionAnim.value).coerceIn(0f, 1f)
                        val centerX = idleW / 2f + displayFrac * trackUsableSpanPx + overhangAnim.value * totalWidthPx
                        val xPx = (centerX - wPx / 2f).roundToInt()
                        val yPx = (trackCenterYPx - hPx / 2f).roundToInt()
                        placeable.place(xPx, yPx)
                    }
                }

                val thumbMotion: GraphicsLayerScope.() -> Unit = {
                    val p = pressAnim.value.coerceIn(0f, 1f)
                    val vel = if (isSimulatingDrag) simVelocity else velocityAnim.value
                    if (p > 0.001f) {
                        val speed = (abs(vel) / 2.2f) * p
                        val stretch = (speed * physics.velocityHorizontalFactor)
                            .coerceIn(0f, physics.maxVelocityStretch)
                        scaleX = 1f + stretch
                        scaleY = (1f - stretch * physics.velocityVerticalFactor).coerceAtLeast(0.76f)
                    } else {
                        scaleX = 1f
                        scaleY = 1f
                    }
                }
                if (trackBackdrop == null) {
                    Box(
                        modifier = thumbModifier
                            .then(if (accessibility.reduceTransparency) Modifier else Modifier.graphicsLayer(thumbMotion))
                            .background(colors.thumbColor, thumbShape)
                            .border(
                                width = if (accessibility.increaseContrast) 1.dp else 0.5.dp,
                                color = Color.Black.copy(alpha = if (accessibility.increaseContrast) 0.40f else 0.08f),
                                shape = thumbShape
                            )
                    )
                } else if (quality == LiquidRenderQuality.Frosted) {
                    Box(
                        thumbModifier.graphicsLayer(thumbMotion)
                            .frostedGlass(
                                rememberCombinedBackdrop(backdrop, trackBackdrop), thumbShape,
                                colors.thumbColor.copy(alpha = 0.55f), colors.thumbBorderColor, blur = 8.dp,
                                highContrast = accessibility.increaseContrast
                            )
                            .drawBehind {
                                drawRoundRect(colors.thumbColor, cornerRadius = CornerRadius(size.height / 2f),
                                    alpha = 1f - pressAnim.value.coerceIn(0f, 1f))
                            }
                    )
                } else {
                    val gloss = remember { ThumbGloss() }
                    val opticsOverride = LocalLiquidGlassOpticsOverride.current
                    val effectiveAdaptiveLuminance = opticsOverride?.adaptiveLuminance ?: optics.adaptiveLuminance
                    val effectiveChromatic = opticsOverride?.chromaticAberration ?: optics.chromaticAberration
                    Box(
                        modifier = thumbModifier
                            .drawBackdrop(
                                backdrop = rememberCombinedBackdrop(backdrop, trackBackdrop),
                                shape = { thumbShape },
                                effects = {
                                    val p = pressAnim.value.coerceIn(0f, 1f)
                                    if (effectiveAdaptiveLuminance) vibrancy()
                                    lens(
                                        refractionHeight = lerp(
                                            optics.refractionHeightMin.toPx(),
                                            (opticsOverride?.refractionHeight ?: optics.refractionHeightMax).toPx(),
                                            p
                                        ),
                                        refractionAmount = (opticsOverride?.refractionAmount ?: optics.refractionAmount).toPx() * p.coerceAtLeast(0.004f),
                                        depthEffect = true,
                                        chromaticAberration = effectiveChromatic
                                    )
                                },
                                highlight = {
                                    val p = pressAnim.value.coerceIn(0f, 1f)
                                    val baseHighlight = if (effectiveAdaptiveLuminance) Highlight.Ambient else Highlight.Default
                                    baseHighlight.copy(alpha = ((opticsOverride?.highlightAlpha ?: optics.highlightAlpha) * p).coerceAtLeast(0.004f))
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
                                layerBlock = thumbMotion,
                                onDrawSurface = {
                                    val p = pressAnim.value.coerceIn(0f, 1f)
                                    drawRect(color = colors.thumbColor, alpha = (1f - p).coerceIn(0f, 1f))
                                    drawRect(color = colors.thumbActiveTint, alpha = p)
                                    if (p > 0.01f) {
                                        drawRect(
                                            brush = gloss.sheen(p)
                                        )
                                    }
                                }
                            )
                            .drawWithContent {
                                drawContent()
                                val p = pressAnim.value.coerceIn(0f, 1f)
                                val corner = CornerRadius(size.height / 2f, size.height / 2f)
                                if (p < 0.999f) {
                                    drawRoundRect(
                                        color = Color.Black.copy(alpha = 0.06f * (1f - p)),
                                        cornerRadius = corner,
                                        style = Stroke(width = 0.5.dp.toPx())
                                    )
                                }
                                if (p > 0.001f) {
                                    drawRoundRect(
                                        brush = gloss.rim(p),
                                        cornerRadius = corner,
                                        style = Stroke(width = 0.75.dp.toPx())
                                    )
                                }
                            }
                    )
                }
            }
        }
            maximumValueLabel?.invoke()
        }
    }
}
