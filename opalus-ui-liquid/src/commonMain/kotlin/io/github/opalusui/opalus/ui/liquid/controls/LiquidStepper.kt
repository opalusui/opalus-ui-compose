package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassOptics
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.hypot

@Immutable
data class LiquidStepperColors(
    val surfaceColor: Color,
    val borderColor: Color,
    val contentColor: Color,
    val dividerColor: Color
)

@Immutable
data class LiquidStepperDimensions(
    val width: Dp = 94.dp,
    val height: Dp = 32.dp,
    val dividerHeight: Dp = 16.dp,
    val dividerThickness: Dp = 0.75.dp,
    val iconSize: Dp = 13.dp,
    val iconStrokeWidth: Dp = 1.9.dp
)

@Immutable
data class LiquidStepperPhysics(
    val initialRepeatDelayMs: Long = 450L,
    val repeatIntervalMs: Long = 110L,
    val fastRepeatIntervalMs: Long = 65L,
    val fastRepeatThreshold: Int = 8,
    val buttonPhysics: LiquidButtonPhysics = LiquidButtonPhysics(
        pressedScale = 1.032f,
        pressDampingRatio = 0.48f,
        pressStiffness = 620f,
        highlightSheenAlpha = 0.30f,
        maxPullOffsetDp = 1.0f,
        maxStretchRatio = 0.035f
    )
)

object LiquidStepperDefaults {

    @Composable
    fun colors(
        isDark: Boolean = LiquidTheme.isDark,
        surfaceColor: Color = LocalLiquidColorScheme.current.glassSurface,
        borderColor: Color = LocalLiquidColorScheme.current.glassBorder,
        contentColor: Color = LocalLiquidColorScheme.current.onGlass,
        dividerColor: Color = if (!isDark) Color.Black.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.18f)
    ): LiquidStepperColors = LiquidStepperColors(
        surfaceColor = surfaceColor,
        borderColor = borderColor,
        contentColor = contentColor,
        dividerColor = dividerColor
    )

    fun dimensions(): LiquidStepperDimensions = LiquidStepperDimensions()

    fun optics(isDark: Boolean = false): LiquidGlassOptics = LiquidButtonDefaults.optics(isDark = isDark)

    fun physics(): LiquidStepperPhysics = LiquidStepperPhysics()
}

/**
 * Pure helper computing the next integer value for a stepper with clamping or wrap-around.
 */
internal fun computeSteppedIntValue(
    current: Int,
    delta: Int,
    range: IntRange,
    wraps: Boolean
): Int {
    if (range.isEmpty()) return current
    val nextLong = current.toLong() + delta.toLong()
    val first = range.first.toLong()
    val last = range.last.toLong()
    return if (wraps) {
        val span = last - first + 1L
        if (span <= 0L) {
            range.first
        } else {
            val wrapped = ((nextLong - first) % span + span) % span + first
            wrapped.toInt()
        }
    } else {
        nextLong.coerceIn(first, last).toInt()
    }
}

/**
 * iOS 26/27 Liquid Glass stepper capsule with Canvas-drawn minus/plus glyphs,
 * independent touch sheen, boundary dimming, and long-press auto-repeat.
 */
@Composable
fun LiquidStepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: IntRange = Int.MIN_VALUE..Int.MAX_VALUE,
    step: Int = 1,
    wraps: Boolean = false,
    autoRepeat: Boolean = true,
    enabled: Boolean = true,
    onIncrement: (() -> Unit)? = null,
    onDecrement: (() -> Unit)? = null,
    onEditingChanged: ((Boolean) -> Unit)? = null,
    surfaceStyle: LiquidGlassStyle? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    shape: Shape = Capsule(),
    colors: LiquidStepperColors = LiquidStepperDefaults.colors(),
    dimensions: LiquidStepperDimensions = LiquidStepperDefaults.dimensions(),
    optics: LiquidGlassOptics = LiquidStepperDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidStepperPhysics = LiquidStepperDefaults.physics()
) {
    val isDark = LiquidTheme.isDark
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val scope = rememberCoroutineScope()
    val currentValue by rememberUpdatedState(value)
    val currentRange by rememberUpdatedState(valueRange)
    val currentStep by rememberUpdatedState(step)
    val currentWraps by rememberUpdatedState(wraps)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnIncrement by rememberUpdatedState(onIncrement)
    val currentOnDecrement by rememberUpdatedState(onDecrement)
    val currentOnEditingChanged by rememberUpdatedState(onEditingChanged)

    val canDecrement = enabled && (wraps || value > valueRange.first)
    val canIncrement = enabled && (wraps || value < valueRange.last)

    fun applyDelta(delta: Int) {
        val next = computeSteppedIntValue(
            current = currentValue,
            delta = delta,
            range = currentRange,
            wraps = currentWraps
        )
        if (next != currentValue) {
            haptics.perform(
                LiquidHapticSource.StepperStep,
                if (delta > 0) LiquidSensoryFeedback.Increase else LiquidSensoryFeedback.Decrease
            )
            currentOnValueChange(next)
            if (delta > 0) currentOnIncrement?.invoke() else currentOnDecrement?.invoke()
        } else {
            haptics.perform(LiquidHapticSource.StepperBoundary, LiquidSensoryFeedback.Warning)
        }
    }

    val minusPress = remember { StepperPress() }
    val plusPress = remember { StepperPress() }
    val outerPressState = rememberLiquidPressState()
    val outerPhysics = physics.buttonPhysics.copy(
        pressedScale = 1.025f,
        maxPullOffsetDp = 1.0f,
        maxStretchRatio = 0.022f
    )

    LiquidGlassSurface(
        modifier = modifier
            .width(dimensions.width)
            .height(dimensions.height)
            .alpha(if (enabled) 1f else 0.45f)
            .liquidPressTracker(pressState = outerPressState, enabled = enabled, physics = outerPhysics, applyTransform = false),
        // The glass and press fill stretch together, independently of the hit targets.
        surfaceModifier = Modifier.liquidPressTransform(outerPressState, outerPhysics).drawWithCache {
            val outline = Path().apply { addOutline(shape.createOutline(size, layoutDirection, this@drawWithCache)) }
            val left = if (layoutDirection == LayoutDirection.Ltr) minusPress else plusPress
            val right = if (left === minusPress) plusPress else minusPress
            val half = size.width / 2f
            onDrawWithContent {
                drawContent()
                val l = left.alpha.value.coerceIn(0f, 1f)
                val r = right.alpha.value.coerceIn(0f, 1f)
                if (l > 0.005f || r > 0.005f) clipPath(outline) {
                    if (l > 0.005f) inset(0f, 0f, half, 0f) { drawLiquidPressFill(isDark, l, left.touch) }
                    if (r > 0.005f) inset(half, 0f, 0f, 0f) { drawLiquidPressFill(isDark, r, right.touch) }
                }
            }
        },
        onMetaballManagedChanged = { outerPressState.isMetaballManaged = it },
        backdrop = backdrop,
        shape = shape,
        style = surfaceStyle ?: LiquidGlassDefaults.regular(
            isDark = isDark,
            interactive = true,
            optics = optics,
            surfaceColor = colors.surfaceColor,
            borderColor = colors.borderColor
        ),
        contentColor = colors.contentColor,
        accessibility = accessibility,
        scaleObserver = {
            outerPressState.progress
            outerPressState.pullXAnim.value
            outerPressState.pullYAnim.value
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .drawWithContent {
                    // Transform the vector strokes once around the capsule center, without
                    // scaling a cached bitmap or moving the gesture coordinates.
                    withLiquidPressTransform(outerPressState, outerPhysics, density) { sx, sy, tx, ty ->
                        withTransform({
                            translate(tx, ty)
                            scale(sx, sy, pivot = center)
                        }) { this@drawWithContent.drawContent() }
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            StepperHalfButton(
                press = minusPress,
                enabled = canDecrement,
                autoRepeat = autoRepeat,
                description = "Decrement",
                physics = physics,
                contentColor = colors.contentColor,
                iconSize = dimensions.iconSize,
                strokeWidth = dimensions.iconStrokeWidth,
                isPlus = false,
                onStep = { applyDelta(-currentStep) },
                onEditingChanged = { currentOnEditingChanged?.invoke(it) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                scope = scope
            )

            Box(
                modifier = Modifier
                    .width(dimensions.dividerThickness)
                    .height(dimensions.dividerHeight)
                    .background(colors.dividerColor)
            )

            StepperHalfButton(
                press = plusPress,
                enabled = canIncrement,
                autoRepeat = autoRepeat,
                description = "Increment",
                physics = physics,
                contentColor = colors.contentColor,
                iconSize = dimensions.iconSize,
                strokeWidth = dimensions.iconStrokeWidth,
                isPlus = true,
                onStep = { applyDelta(currentStep) },
                onEditingChanged = { currentOnEditingChanged?.invoke(it) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                scope = scope
            )
        }
    }
}

private class StepperPress {
    val alpha = Animatable(0f, 0.001f)
    var touch by mutableStateOf(Offset.Unspecified)
}

@Composable
private fun StepperHalfButton(
    press: StepperPress,
    enabled: Boolean,
    autoRepeat: Boolean,
    description: String,
    physics: LiquidStepperPhysics,
    contentColor: Color,
    iconSize: Dp,
    strokeWidth: Dp,
    isPlus: Boolean,
    onStep: () -> Unit,
    onEditingChanged: (Boolean) -> Unit,
    scope: kotlinx.coroutines.CoroutineScope,
    modifier: Modifier = Modifier
) {
    val currentOnStep by rememberUpdatedState(onStep)
    val currentOnEditingChanged by rememberUpdatedState(onEditingChanged)

    Box(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.32f)
            .semantics {
                role = Role.Button
                contentDescription = description
                if (enabled) {
                    onClick {
                        currentOnStep()
                        true
                    }
                }
            }
            .pointerInput(enabled, autoRepeat, physics) {
                if (!enabled) return@pointerInput
                val dragCancelThresholdPx = 12.dp.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    press.touch = down.position
                    scope.launch { press.alpha.animateTo(1f, spring(0.75f, 780f)) }
                    currentOnEditingChanged(true)
                    val downPos = down.position
                    var pointerValid = true
                    var steppedByRepeat = false
                    var releasedCleanly = false

                    val repeatJob = if (autoRepeat) {
                        scope.launch {
                            delay(physics.initialRepeatDelayMs)
                            var count = 0
                            while (isActive && pointerValid) {
                                steppedByRepeat = true
                                currentOnStep()
                                count++
                                val interval = if (count >= physics.fastRepeatThreshold) {
                                    physics.fastRepeatIntervalMs
                                } else {
                                    physics.repeatIntervalMs
                                }
                                delay(interval)
                            }
                        }
                    } else {
                        null
                    }

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null) {
                                pointerValid = false
                                break
                            }
                            press.touch = change.position
                            val movedDist = hypot(
                                (change.position.x - downPos.x).toDouble(),
                                (change.position.y - downPos.y).toDouble()
                            ).toFloat()
                            val inside = change.position.x in 0f..size.width.toFloat() &&
                                change.position.y in 0f..size.height.toFloat()
                            if (!inside || movedDist > dragCancelThresholdPx) {
                                pointerValid = false
                            }
                            if (!change.pressed) {
                                change.consume()
                                releasedCleanly = true
                                break
                            }
                            change.consume()
                        }
                    } finally {
                        repeatJob?.cancel()
                        scope.launch { press.alpha.animateTo(0f, spring(0.75f, 360f)) }
                        if (releasedCleanly && pointerValid && !steppedByRepeat) {
                            currentOnStep()
                        }
                        currentOnEditingChanged(false)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(iconSize)) {
            val strokePx = strokeWidth.toPx()
            val midY = size.height / 2f
            val midX = size.width / 2f
            drawLine(
                color = contentColor,
                start = Offset(0f, midY),
                end = Offset(size.width, midY),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
            if (isPlus) {
                drawLine(
                    color = contentColor,
                    start = Offset(midX, 0f),
                    end = Offset(midX, size.height),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
