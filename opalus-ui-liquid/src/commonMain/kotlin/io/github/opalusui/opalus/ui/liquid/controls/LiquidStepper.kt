package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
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
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidSensoryFeedback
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
    val sensoryFeedback = LocalLiquidSensoryFeedback.current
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
            sensoryFeedback(if (delta > 0) LiquidSensoryFeedback.Increase else LiquidSensoryFeedback.Decrease)
            currentOnValueChange(next)
            if (delta > 0) currentOnIncrement?.invoke() else currentOnDecrement?.invoke()
        } else {
            sensoryFeedback(LiquidSensoryFeedback.Warning)
        }
    }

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
            .liquidPressTracker(pressState = outerPressState, enabled = enabled, physics = outerPhysics),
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
                .clip(shape),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StepperHalfButton(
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

@Composable
private fun StepperHalfButton(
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
            .liquidInteractivePress(enabled = enabled, physics = physics.buttonPhysics, shape = RectangleShape)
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
