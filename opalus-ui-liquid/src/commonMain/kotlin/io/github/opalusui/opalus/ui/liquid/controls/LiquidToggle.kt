package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.draw.drawBehind
import io.github.opalusui.opalus.ui.liquid.foundation.frostedGlass
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
    val thumbActiveHeightScale: Float = 1.62f
)

@Immutable
data class LiquidToggleOptics(
    val refractionHeightMin: Dp = 3.dp,
    val refractionHeightMax: Dp = 9.dp,
    val refractionAmount: Dp = 4.2.dp,
    val highlightAlpha: Float = 0.58f,
    val shadowRadius: Dp = 4.5.dp,
    val shadowOffsetY: Dp = 1.5.dp,
    val shadowAlpha: Float = 0.12f,
    val innerShadowRadius: Dp = 2.5.dp,
    val innerShadowAlpha: Float = 0.06f,
    val chromaticAberration: Boolean = true,
    val adaptiveLuminance: Boolean = true
)

@Immutable
data class LiquidTogglePhysics(
    val dragThresholdPx: Float = 6f,
    val slideDampingRatio: Float = 0.46f,
    val slideStiffness: Float = 200f,
    val growDampingRatio: Float = 0.46f,
    val growStiffness: Float = 1350f,
    val shrinkDampingRatio: Float = 0.46f,
    val shrinkStiffness: Float = 110f,
    val dragStiffness: Float = 88f,
    val dragDampingRatio: Float = 0.50f,
    val overhangLimit: Float = 0.16f,
    val dockingInertiaFactor: Float = 1.65f,
    val velocityHorizontalFactor: Float = 0.14f,
    val velocityVerticalFactor: Float = 0.30f,
    val maxVelocityStretch: Float = 0.06f
)

object LiquidToggleDefaults {

    @Composable
    fun colors(
        isDark: Boolean = LiquidTheme.isDark,
        checkedTrackColor: Color = LocalLiquidColorScheme.current.success,
        uncheckedTrackColor: Color = if (!isDark) Color(0xFF787880).copy(alpha = 0.16f) else Color(0xFF787880).copy(alpha = 0.36f),
        trackBorderColor: Color = if (!isDark) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.08f),
        thumbColor: Color = LocalLiquidColorScheme.current.controlThumb,
        thumbActiveTint: Color = Color.White.copy(alpha = 0.02f),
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
        thumbActiveHeightScale: Float = 1.62f
    ): LiquidToggleDimensions = LiquidToggleDimensions(
        width = width,
        height = height,
        thumbPadding = thumbPadding,
        thumbIdleWidth = thumbIdleWidth,
        thumbActiveWidthScale = thumbActiveWidthScale,
        thumbActiveHeightScale = thumbActiveHeightScale
    )

    fun optics(isDark: Boolean = false): LiquidToggleOptics = LiquidToggleOptics(
        shadowAlpha = if (!isDark) 0.10f else 0.22f,
        highlightAlpha = if (!isDark) 0.58f else 0.44f,
        innerShadowAlpha = if (!isDark) 0.03f else 0.06f,
        shadowRadius = 4.dp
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
/**
 * Labeled switch row aligned with SwiftUI `Toggle(isOn:) { Label }`.
 * Places [label] on the leading side and [LiquidToggle] on the trailing side.
 */
@Composable
fun LiquidToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = Color.Unspecified,
    onEditingChanged: ((Boolean) -> Unit)? = null,
    onThresholdCrossed: ((Boolean) -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidToggleColors = LiquidToggleDefaults.colors(
        checkedTrackColor = if (tint != Color.Unspecified) tint else LocalLiquidColorScheme.current.success
    ),
    dimensions: LiquidToggleDimensions = LiquidToggleDefaults.dimensions(),
    optics: LiquidToggleOptics = LiquidToggleDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidTogglePhysics = LiquidToggleDefaults.physics(),
    label: @Composable () -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val onGlass = LocalLiquidColorScheme.current.onGlass
        Box(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            CompositionLocalProvider(LocalContentColor provides onGlass) {
                label()
            }
        }
        LiquidToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            tint = tint,
            onEditingChanged = onEditingChanged,
            onThresholdCrossed = onThresholdCrossed,
            backdrop = backdrop,
            colors = colors,
            dimensions = dimensions,
            optics = optics,
            physics = physics
        )
    }
}

@Composable
fun LiquidToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = Color.Unspecified,
    onEditingChanged: ((Boolean) -> Unit)? = null,
    onThresholdCrossed: ((Boolean) -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    colors: LiquidToggleColors = LiquidToggleDefaults.colors(
        checkedTrackColor = if (tint != Color.Unspecified) tint else LocalLiquidColorScheme.current.success
    ),
    dimensions: LiquidToggleDimensions = LiquidToggleDefaults.dimensions(),
    optics: LiquidToggleOptics = LiquidToggleDefaults.optics(isDark = LiquidTheme.isDark),
    physics: LiquidTogglePhysics = LiquidToggleDefaults.physics()
) {
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val currentChecked by rememberUpdatedState(checked)
    val currentOnCheckedChange by rememberUpdatedState(onCheckedChange)
    val currentOnEditingChanged by rememberUpdatedState(onEditingChanged)
    val currentOnThresholdCrossed by rememberUpdatedState(onThresholdCrossed)

    val fractionAnim = remember { Animatable(if (checked) 1f else 0f, 0.001f) }
    val velocityAnim = remember { Animatable(0f, 0.05f) }
    val pressAnim = remember { Animatable(0f, 0.001f) }
    var simFraction by remember { mutableFloatStateOf(if (checked) 1f else 0f) }
    var simVelocity by remember { mutableFloatStateOf(0f) }
    var dragTargetFraction by remember { mutableFloatStateOf(if (checked) 1f else 0f) }
    var isSimulatingDrag by remember { mutableStateOf(false) }
    var isGestureActive by remember { mutableStateOf(false) }
    var trackOn by remember { mutableStateOf(checked) }
    val dragJobHolder = remember { arrayOf<Job?>(null) }
    val settleJobHolder = remember { arrayOf<Job?>(null) }

    LaunchedEffect(checked) {
        if (!isGestureActive) {
            trackOn = checked
            // Critically damped for white idle thumb tap transition (no overshoot bounce)
            fractionAnim.animateTo(
                targetValue = if (checked) 1f else 0f,
                animationSpec = spring(
                    dampingRatio = 0.96f,
                    stiffness = 380f,
                    visibilityThreshold = 0.001f
                )
            )
        }
    }

    val animatedTrackColorState = animateColorAsState(
        targetValue = if (trackOn) colors.checkedTrackColor else colors.uncheckedTrackColor,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "LiquidToggleTrackColor"
    )

    val quality = LocalLiquidRenderQuality.current
    val needsTrack by remember(quality, accessibility.reduceTransparency) {
        derivedStateOf {
            !accessibility.reduceTransparency && (quality == LiquidRenderQuality.Liquid ||
                (quality == LiquidRenderQuality.Frosted && pressAnim.value > 0.001f))
        }
    }
    val trackBackdrop = if (needsTrack) rememberLayerBackdrop() else null
    val thumbShape = remember { Capsule() }

    val trackWidthPx = with(density) { dimensions.width.toPx() }
    val padPx = with(density) { dimensions.thumbPadding.toPx() }
    val thumbIdleHeight = (dimensions.height - dimensions.thumbPadding * 2).coerceAtLeast(12.dp)
    val thumbIdleWidthPx = with(density) { dimensions.thumbIdleWidth.toPx() }
    val travelSpanPx = (trackWidthPx - padPx * 2f - thumbIdleWidthPx).coerceAtLeast(1f)

    fun startDragSpringIfNeeded() {
        val existing = dragJobHolder[0]
        if (existing != null && existing.isActive) return
        dragJobHolder[0] = scope.launch {
            var lastNanos = 0L
            var pos = simFraction
            var vel = simVelocity
            val minBound = -physics.overhangLimit
            val maxBound = 1f + physics.overhangLimit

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
                val k = physics.dragStiffness
                val c = 2f * physics.dragDampingRatio * sqrt(k)

                for (i in 0 until subSteps) {
                    val a = k * (target - pos) - c * vel
                    vel += a * subDt
                    pos += vel * subDt
                    // Smooth boundary clamp with zero artificial kick-back so holding at edges never jitters
                    if (pos < minBound) {
                        pos = minBound
                        if (vel < 0f) vel = 0f
                    } else if (pos > maxBound) {
                        pos = maxBound
                        if (vel > 0f) vel = 0f
                    }
                }
                simFraction = pos
                simVelocity = vel
            }
        }
    }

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
                        haptics.prepare(LiquidHapticSource.Toggle, LiquidSensoryFeedback.Selection)

                        settleJobHolder[0]?.cancel()
                        dragJobHolder[0]?.cancel()

                        val startX = down.position.x
                        val startFraction = (if (isSimulatingDrag) simFraction else fractionAnim.value).coerceIn(0f, 1f)
                        var latestPointerFraction = startFraction
                        var lastFeedbackOn = currentChecked
                        var dragged = false
                        var releasedCleanly = false
                        isGestureActive = true
                        currentOnEditingChanged?.invoke(true)
                        simFraction = startFraction
                        simVelocity = 0f
                        dragTargetFraction = startFraction
                        isSimulatingDrag = true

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
                                if (change == null) break
                                if (!change.pressed) {
                                    change.consume()
                                    releasedCleanly = true
                                    break
                                }
                                change.consume()

                                val deltaX = change.position.x - startX
                                if (abs(deltaX) >= physics.dragThresholdPx) {
                                    dragged = true
                                }
                                if (dragged) {
                                    val rawRatio = (startFraction * travelSpanPx + deltaX) / travelSpanPx
                                    latestPointerFraction = rawRatio.coerceIn(0f, 1f)
                                    // Smooth tanh rubber-band overhang past 0..1 (never triggers edge jitter)
                                    dragTargetFraction = when {
                                        rawRatio < 0f -> -(physics.overhangLimit * 0.92f) * tanh((-rawRatio / 0.55f).toDouble()).toFloat()
                                        rawRatio > 1f -> 1f + (physics.overhangLimit * 0.92f) * tanh(((rawRatio - 1f) / 0.55f).toDouble()).toFloat()
                                        else -> rawRatio
                                    }
                                    startDragSpringIfNeeded()
                                    // Discrete end-of-track trigger: animate track color & fire threshold event mid-drag
                                    if (!trackOn && latestPointerFraction >= 0.85f) {
                                        trackOn = true
                                        lastFeedbackOn = true
                                        haptics.perform(LiquidHapticSource.Toggle, LiquidSensoryFeedback.Selection, toggleState = true)
                                        currentOnThresholdCrossed?.invoke(true)
                                    } else if (trackOn && latestPointerFraction <= 0.15f) {
                                        trackOn = false
                                        lastFeedbackOn = false
                                        haptics.perform(LiquidHapticSource.Toggle, LiquidSensoryFeedback.Selection, toggleState = false)
                                        currentOnThresholdCrossed?.invoke(false)
                                    }
                                }
                            }
                        } finally {
                            dragJobHolder[0]?.cancel()
                            val nextChecked = when {
                                dragged -> latestPointerFraction >= 0.5f
                                releasedCleanly -> !currentChecked
                                else -> currentChecked
                            }
                            if (nextChecked != currentChecked) {
                                // Fire haptic once per state flip: skip duplicate if mid-drag already fired for this side
                                if (lastFeedbackOn != nextChecked) {
                                    haptics.perform(LiquidHapticSource.Toggle, LiquidSensoryFeedback.Selection, toggleState = nextChecked)
                                }
                                currentOnCheckedChange(nextChecked)
                            }
                            currentOnEditingChanged?.invoke(false)
                            // Animate track color cleanly to the settled state
                            trackOn = nextChecked

                            val releasePos = if (dragged) simFraction else fractionAnim.value
                            val releaseVel = if (dragged) simVelocity else 0f
                            val settleTarget = if (nextChecked) 1f else 0f
                            isSimulatingDrag = false

                            settleJobHolder[0] = scope.launch {
                                fractionAnim.snapTo(releasePos)
                                velocityAnim.snapTo(releaseVel)
                                isGestureActive = false

                                launch {
                                    velocityAnim.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(
                                            dampingRatio = 0.72f,
                                            stiffness = 420f,
                                            visibilityThreshold = 0.05f
                                        )
                                    )
                                }

                                launch {
                                    // Snap directly to the target endpoint without overshoot so the white pill
                                    // settles crisply at ON/OFF without bouncing past and creeping back.
                                    fractionAnim.animateTo(
                                        targetValue = settleTarget,
                                        animationSpec = spring(
                                            dampingRatio = 0.94f,
                                            stiffness = 380f,
                                            visibilityThreshold = 0.001f
                                        )
                                    )
                                }

                                launch {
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
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            // Track layer (recorded into trackBackdrop so the active glass thumb refracts it)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (trackBackdrop != null) Modifier.layerBackdrop(trackBackdrop) else Modifier)
                    .drawWithContent {
                        val corner = CornerRadius(size.height / 2f, size.height / 2f)
                        drawRoundRect(color = animatedTrackColorState.value, cornerRadius = corner)
                        val effectiveTrackBorder = if (accessibility.increaseContrast) {
                            if (trackOn) Color(0xFF146C2E) else Color.Black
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

            // Thumb layer (opaque pill when idle -> refractive Liquid Glass droplet with navtab-style inertia)
            val thumbModifier = Modifier
                .layout { measurable, boxConstraints ->
                    val p = pressAnim.value.coerceIn(0f, 1f)
                    val idleWPx = dimensions.thumbIdleWidth.toPx()
                    val idleHPx = thumbIdleHeight.toPx()
                    val wPx = lerp(idleWPx, idleWPx * dimensions.thumbActiveWidthScale, p).roundToInt().coerceAtLeast(1)
                    val hPx = lerp(idleHPx, idleHPx * dimensions.thumbActiveHeightScale, p).roundToInt().coerceAtLeast(1)
                    val placeable = measurable.measure(Constraints.fixed(wPx, hPx))
                    layout(boxConstraints.maxWidth, boxConstraints.maxHeight) {
                        val f = if (isSimulatingDrag) simFraction else fractionAnim.value
                        val xPx = (padPx + f * travelSpanPx - (wPx - idleWPx) / 2f).roundToInt()
                        val yPx = ((dimensions.height.toPx() - hPx) / 2f).roundToInt()
                        placeable.place(xPx, yPx)
                    }
                }

            val thumbMotion: GraphicsLayerScope.() -> Unit = {
                val p = pressAnim.value.coerceIn(0f, 1f)
                val vel = if (isSimulatingDrag) simVelocity else velocityAnim.value
                if (p > 0.001f) {
                    val speed = (abs(vel) / 3.0f) * p
                    val stretch = (speed * physics.velocityHorizontalFactor)
                        .coerceIn(0f, physics.maxVelocityStretch)
                    scaleX = 1f + stretch
                    scaleY = (1f - stretch * physics.velocityVerticalFactor).coerceAtLeast(0.74f)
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
                            color = if (accessibility.increaseContrast) Color.Black else Color.Black.copy(alpha = 0.08f),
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
                                    color = Color.Black.copy(alpha = 0.04f * (1f - p)),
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
}
