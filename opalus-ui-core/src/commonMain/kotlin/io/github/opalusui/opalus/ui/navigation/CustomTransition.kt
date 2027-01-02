package io.github.opalusui.opalus.ui.navigation

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import io.github.opalusui.opalus.ui.animation.GestureReference
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import io.github.opalusui.opalus.ui.animation.BackGestureRegion
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.OpalusScrollHandoff
import io.github.opalusui.opalus.ui.animation.SwipeDirection

/** Controls interactive input. Normal back commands still belong to the navigation library. */
enum class OpalusGestureMode(internal val system: Boolean, internal val opalus: Boolean) {
    Hybrid(true, true), SystemOnly(true, false), OpalusOnly(false, true), Disabled(false, false)
}

/**
 * Selects which normalized progress metric (`0f..1f`) is evaluated by
 * [OpalusGestureInterruption.enteringRange], [OpalusGestureInterruption.exitingRange],
 * and [OpalusGestureInterruption.reboundingRange].
 */
enum class OpalusInterruptionProgressBasis {
    /** Normalized elapsed time `elapsedDurationMillis / totalDurationMillis` (default). */
    Time,

    /** Phase-normalized visual displacement progress (`0f..1f`). */
    Visual,
}

/**
 * Snapshot passed to [OpalusGestureInterruption.shouldAllow] when a pointer, scroll handoff,
 * or system predictive-back gesture attempts to take over an in-flight transition.
 */
@Immutable
data class OpalusInterruptionContext(
    val phase: TransitionPhase,
    /** Phase-normalized elapsed time progress in `0f..1f` (respects [durationScale]). */
    val timeProgress: Float,
    /** Phase-normalized visual progress in `0f..1f` (`Entering`: `progress`, `Exiting`: `1f - progress`). */
    val visualProgress: Float,
    /** Raw page expansion progress in `0f..1f` (`0f` = closed/source, `1f` = fully presented). */
    val pageProgress: Float,
    /** Elapsed playback duration in milliseconds for the current animation segment (scaled by [durationScale]). */
    val elapsedDurationMillis: Float,
    /** Total expected duration in milliseconds for the current animation segment (scaled by [durationScale]). */
    val totalDurationMillis: Float,
    /** Effective duration multiplier (`systemMotionScale * hostDurationScale`). */
    val durationScale: Float,
) {
    /** Returns [timeProgress] or [visualProgress] according to [basis]. */
    fun progressFor(basis: OpalusInterruptionProgressBasis): Float = when (basis) {
        OpalusInterruptionProgressBasis.Time -> timeProgress
        OpalusInterruptionProgressBasis.Visual -> visualProgress
    }
}

/**
 * Controls when in-flight transitions can be taken over by touch, mouse, nested-scroll, or
 * system predictive-back gestures. Idle pages ([TransitionPhase.Entered]) always remain swipeable.
 *
 * Supports two composable layers of control:
 * 1. Per-phase allowed progress ranges ([enteringRange], [exitingRange], [reboundingRange])
 *    evaluated against [progressBasis] (defaults to [OpalusInterruptionProgressBasis.Time]).
 *    Pass `null` to disable takeover for a phase completely, or `0f..1f` to allow all of it.
 * 2. Optional custom predicate ([shouldAllow]) with full time & visual progress metrics for
 *    arbitrary comparisons.
 */
@Immutable
data class OpalusGestureInterruption(
    val enteringRange: ClosedFloatingPointRange<Float>? = 0f..1f,
    val exitingRange: ClosedFloatingPointRange<Float>? = 0f..1f,
    val reboundingRange: ClosedFloatingPointRange<Float>? = 0f..1f,
    val progressBasis: OpalusInterruptionProgressBasis = OpalusInterruptionProgressBasis.Time,
    val shouldAllow: ((OpalusInterruptionContext) -> Boolean)? = null,
) {
    /** Evaluates whether gesture or system-back takeover is permitted for [context]. */
    fun allows(context: OpalusInterruptionContext): Boolean {
        val allowedRange = when (context.phase) {
            TransitionPhase.Entered -> return true
            TransitionPhase.Dragging, TransitionPhase.Settling -> return false
            TransitionPhase.Entering -> enteringRange
            TransitionPhase.Exiting -> exitingRange
            TransitionPhase.Cancelling -> reboundingRange
        } ?: return false
        if (!inAllowedRange(context.progressFor(progressBasis), allowedRange)) return false
        return shouldAllow?.invoke(context) ?: true
    }

    /** Evaluates whether gesture or system-back takeover is permitted for the live [state]. */
    fun allows(state: OpalusTransitionState): Boolean = allows(state.toInterruptionContext())

    private fun inAllowedRange(value: Float, range: ClosedFloatingPointRange<Float>): Boolean {
        val v = value.coerceIn(0f, 1f)
        if (range.start <= 0f && range.endInclusive >= 1f) return true
        if (range.start >= range.endInclusive) return false
        if (range.start > 0f && v < range.start) return false
        if (range.endInclusive < 1f && v >= range.endInclusive) return false
        return true
    }

    companion object {
        /** Allows interrupting all in-flight phases at any progress (default). */
        val Always = OpalusGestureInterruption()

        /** Rejects interrupting any in-flight phase; idle swipes remain enabled. */
        val Never = OpalusGestureInterruption(
            enteringRange = null,
            exitingRange = null,
            reboundingRange = null,
        )

        /**
         * Builds an interruption policy that rejects takeover within the leading (`*Start`)
         * and/or trailing (`*End`) fraction (`0f..1f`) of each transition phase.
         *
         * Passing `start + end >= 1f` disables interruption for that entire phase (`null` range).
         * Example: `blockMargins(enterStart = 0.2f, exitEnd = 0.2f)` blocks the first 20%
         * of enter and the final 20% of exit.
         */
        fun blockMargins(
            enterStart: Float = 0f,
            enterEnd: Float = 0f,
            exitStart: Float = 0f,
            exitEnd: Float = 0f,
            reboundStart: Float = 0f,
            reboundEnd: Float = 0f,
            basis: OpalusInterruptionProgressBasis = OpalusInterruptionProgressBasis.Time,
        ): OpalusGestureInterruption = OpalusGestureInterruption(
            enteringRange = marginToRange(enterStart, enterEnd),
            exitingRange = marginToRange(exitStart, exitEnd),
            reboundingRange = marginToRange(reboundStart, reboundEnd),
            progressBasis = basis,
        )

        /**
         * Builds an interruption policy driven directly by a custom comparison predicate
         * receiving both time and visual progress metrics.
         */
        fun custom(
            shouldAllow: (OpalusInterruptionContext) -> Boolean,
        ): OpalusGestureInterruption = OpalusGestureInterruption(
            shouldAllow = shouldAllow,
        )

        private fun marginToRange(startMargin: Float, endMargin: Float): ClosedFloatingPointRange<Float>? {
            val s = startMargin.coerceIn(0f, 1f)
            val e = (1f - endMargin.coerceIn(0f, 1f)).coerceIn(0f, 1f)
            return if (s >= e) null else s..e
        }
    }
}

/** Wrap [content] exactly once. Read state inside graphicsLayer or drawWithContent for frame updates. */
fun interface OpalusTransitionRenderer {
    @Composable
    fun Render(state: OpalusTransitionState, content: @Composable () -> Unit)
}

class OpalusCustomMotion internal constructor(
    internal val enter: FiniteAnimationSpec<Float>,
    internal val exit: FiniteAnimationSpec<Float>,
    internal val foreground: (OpalusLayerScope.() -> Unit)?,
    internal val background: (OpalusLayerScope.() -> Unit)?,
    internal val renderer: OpalusTransitionRenderer?,
    internal val opaque: Boolean,
)

class OpalusGestureSpec internal constructor() {
    var direction = SwipeDirection.End
    var threshold: Float? = null
    var region: BackGestureRegion = BackGestureRegion.Anywhere
    var scrollHandoff: OpalusScrollHandoff = OpalusScrollHandoff.AtRestOnly
    var reference = GestureReference.Host
    var bounds: ((progress: Float, host: Rect, rtl: Boolean) -> Rect)? = null
    var interruption = OpalusGestureInterruption()
    var mode: OpalusGestureMode? = null
}

class OpalusTransitionBuilder internal constructor() {
    var motion: FiniteAnimationSpec<Float> = spring()
    var exitMotion: FiniteAnimationSpec<Float>? = null
    var renderer: OpalusTransitionRenderer? = null
    var scaleCoveredPage = true
    /** Set false for translucent sheets and other destinations that keep the previous page visible. */
    var opaque = true
    private val gesture = OpalusGestureSpec()
    private var front: (OpalusLayerScope.() -> Unit)? = null
    private var back: (OpalusLayerScope.() -> Unit)? = null
    fun foreground(block: OpalusLayerScope.() -> Unit) { front = block }
    fun background(block: OpalusLayerScope.() -> Unit) { back = block }
    fun gesture(block: OpalusGestureSpec.() -> Unit) { gesture.apply(block) }
    internal fun build() = OpalusPageTransition(
        direction = gesture.direction,
        gestureReference = gesture.reference,
        gestureBounds = gesture.bounds,
        backGestureRegion = gesture.region,
        gestureMode = gesture.mode,
        swipeThreshold = gesture.threshold,
        interruption = gesture.interruption,
        scaleCoveredPage = scaleCoveredPage,
        customMotion = OpalusCustomMotion(motion, exitMotion ?: motion, front, back, renderer, opaque),
        scrollHandoff = gesture.scrollHandoff,
    )
}

/** Build once (or remember in composition); the callbacks run on layer updates, not during composition. */
fun opalusTransition(block: OpalusTransitionBuilder.() -> Unit): OpalusPageTransition =
    OpalusTransitionBuilder().apply(block).build()

/** Reused per layer. Distances are pixels except explicit Dp properties. Never retain this receiver. */
class OpalusLayerScope internal constructor(val state: OpalusTransitionState) {
    val progress get() = state.progress
    val coveredProgress get() = state.coveredProgress
    val gestureProgress get() = state.gestureProgress
    val isExiting get() = state.isExiting
    var width = 0f; private set
    var height = 0f; private set
    var density = 1f; private set
    var translationX = 0f
    var translationY = 0f
    var scale = 1f
    var alpha = 1f
    var rotationX = 0f
    var rotationY = 0f
    var rotationZ = 0f
    var cornerRadius = 0.dp
    var blur = 0.dp

    internal fun update(layer: GraphicsLayerScope, allowScale: Boolean, block: OpalusLayerScope.() -> Unit) {
        width = layer.size.width
        height = layer.size.height
        density = layer.density
        translationX = 0f
        translationY = 0f
        scale = 1f
        alpha = 1f
        rotationX = 0f
        rotationY = 0f
        rotationZ = 0f
        cornerRadius = 0.dp
        blur = 0.dp
        block()
        layer.translationX = translationX
        layer.translationY = translationY
        layer.scaleX = if (allowScale) scale else 1f
        layer.scaleY = layer.scaleX
        val clampedAlpha = alpha.coerceIn(0f, 1f)
        layer.alpha = clampedAlpha
        layer.rotationX = rotationX
        layer.rotationY = rotationY
        layer.rotationZ = rotationZ
        val hasBlur = blur > 0.dp
        layer.compositingStrategy = if ((clampedAlpha > 0.001f && clampedAlpha < 0.999f) || hasBlur) {
            CompositingStrategy.Offscreen
        } else {
            CompositingStrategy.Auto
        }
        if (cornerRadius > 0.dp) {
            layer.clip = true
            layer.shape = RoundedCornerShape(cornerRadius)
        } else {
            layer.clip = false
            layer.shape = RectangleShape
        }
        layer.renderEffect = if (hasBlur) opalusPageClampBlur(blur.value * density) else null
    }
}

@Composable
private fun Modifier.applyMotion(state: OpalusTransitionState?, background: Boolean): Modifier {
    val transition = state?.transition ?: return this
    val motion = transition.customMotion ?: return this
    val block = (if (background) motion.background else motion.foreground) ?: return this
    val scope = remember(state) { OpalusLayerScope(state) }
    return graphicsLayer { scope.update(this, !background || transition.scaleCoveredPage, block) }
}

@Composable
internal fun TransitionLayers(
    layer: LayerRecord<*>,
    above: OpalusTransitionState?,
    blocked: Boolean,
    content: @Composable () -> Unit,
) {
    val state = layer.state
    val semantics = if (blocked) Modifier.clearAndSetSemantics {} else Modifier
    val modifier = semantics.handoffTransform(layer).applyMotion(above, true).applyMotion(state, false)
    val renderer = state.transition.customMotion?.renderer
    // Keep the same slot and layout node when another entry starts covering this one.
    Box(Modifier.fillMaxSize().then(modifier), propagateMinConstraints = true) {
        if (renderer == null) content() else renderer.Render(state, content)
    }
}
