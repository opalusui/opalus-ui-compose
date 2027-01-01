package io.github.opalusui.opalus.ui.animation

import io.github.opalusui.opalus.ui.navigation.OpalusCustomMotion
import io.github.opalusui.opalus.ui.navigation.OpalusGestureMode
import io.github.opalusui.opalus.ui.navigation.OpalusGestureInterruption
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.math.sqrt

enum class SwipeDirection {
    Left, Right, Up, Down, Start, End;

    fun resolve(layout: LayoutDirection): SwipeDirection = when (this) {
        Start -> if (layout == LayoutDirection.Ltr) Left else Right
        End -> if (layout == LayoutDirection.Ltr) Right else Left
        else -> this
    }
}

/** Coordinate space used for a pointer down during an interruptible transition. */
enum class GestureReference { Host, MovingLayer, HostOrLayer }

enum class PageRole { Foreground, Background }

/**
 * Region from which an interactive back-swipe gesture may start.
 */
enum class BackGestureRegion {
    /** Only starts inside the leading edge strip (20.dp / safe inset). */
    LeadingEdge,

    /** Starts anywhere across the page content while yielding to horizontal scrollables. */
    Anywhere,
}

/**
 * Hermite smoothstep interpolation returning `0f..1f` as [x] moves from [edge0] to [edge1].
 */
fun opalusSmoothstep(edge0: Float, edge1: Float, x: Float): Float {
    if (edge1 <= edge0) return if (x >= edge1) 1f else 0f
    val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

/**
 * Rubber-band damping curve for over-dragged gesture offsets.
 */
fun opalusRubberBand(offset: Float, limit: Float, gain: Float = 1f): Float {
    if (offset == 0f || limit <= 0f || gain <= 0f) return 0f
    val mag = abs(offset)
    val clamped = (1f - 1f / (mag * gain / limit + 1f)) * limit
    return sign(offset) * clamped
}

/**
 * Derivative of [opalusRubberBand] at [offset], used to project cross-axis release velocity.
 */
fun opalusRubberBandSlope(offset: Float, limit: Float, gain: Float = 1f): Float {
    if (limit <= 0f || gain <= 0f) return 0f
    val denom = abs(offset) * gain / limit + 1f
    return gain / (denom * denom)
}

/**
 * Perceptual duration + bounce spring helper so callers don't have to compute
 * raw stiffness and damping ratios manually.
 *
 * @param durationMillis perceptual response duration in milliseconds (must be > 0).
 * @param bounce 0.0 is critically damped (no overshoot); positive values add bounce;
 * negative values are overdamped.
 */
fun <T> opalusSpring(
    durationMillis: Int = 450,
    bounce: Double = 0.0,
    visibilityThreshold: T? = null,
): SpringSpec<T> {
    require(durationMillis > 0) { "durationMillis must be positive" }
    val b = bounce.coerceIn(-0.99999, 0.99)
    val d = durationMillis / 1000.0
    val stiffness = (2.0 * PI / d).let { it * it }.toFloat()
    val damping = if (b >= 0.0) (1.0 - b).toFloat() else (1.0 / (1.0 + b)).toFloat()
    return spring(dampingRatio = damping, stiffness = stiffness, visibilityThreshold = visibilityThreshold)
}

/**
 * Calibrated easing curves for Opalus page transitions.
 */
object OpalusMotionCurves {
    private const val PushDecayRate = 400.0 / 61.0
    private val PushNorm = 1.0 - exp(-PushDecayRate)

    /**
     * Normalized exponential decay curve for iOS push transitions (`400ms`, time constant `61ms`).
     * Zero ease-in: immediate visual response on the first frame.
     */
    val IosPush: Easing = Easing { t ->
        val x = t.coerceIn(0f, 1f).toDouble()
        ((1.0 - exp(-PushDecayRate * x)) / PushNorm).toFloat()
    }

    /** Flipped exponential decay curve when traversing `1f -> 0f`. */
    val IosPushReversed: Easing = Easing { t ->
        1f - IosPush.transform(1f - t.coerceIn(0f, 1f))
    }
}

/**
 * Calibrated spring specs for Opalus navigation transitions.
 */
object OpalusMotionSprings {
    /** Standard critically-damped iOS modal/dialog spring (`k=522.35, ζ=1.0`). */
    val Standard: SpringSpec<Float> = spring(dampingRatio = 1.0f, stiffness = 522.35f, visibilityThreshold = 0.002f)

    /** iOS push interactive back-swipe settle spring (`k=484, ζ=0.85`). */
    val PushRelease: SpringSpec<Float> = spring(dampingRatio = 0.85f, stiffness = 484f, visibilityThreshold = 0.002f)

    /** iOS 18+ zoom push & programmatic pop flight spring (`k=361, ζ=1.0`). */
    val ZoomFlight: SpringSpec<Float> = spring(dampingRatio = 1.0f, stiffness = 361f, visibilityThreshold = 0.002f)

    /** iOS 18+ zoom covered-page independent scale-return spring (`k=225, ζ=1.0`). */
    val ZoomCoveredReturn: SpringSpec<Float> = spring(dampingRatio = 1.0f, stiffness = 225f, visibilityThreshold = 0.002f)

    /** High-frequency critically-damped gesture tracking spring (`k=2000, ζ=0.995`). */
    val ZoomTracking: SpringSpec<Float> = spring(dampingRatio = 0.995f, stiffness = 2000f, visibilityThreshold = 0.002f)

    /** Cancelled zoom dismissal rebound spring (`k=484, ζ=0.90`). */
    val ZoomRebound: SpringSpec<Float> = spring(dampingRatio = 0.90f, stiffness = 484f, visibilityThreshold = 0.002f)

    /** Committed zoom dismissal landing & momentum carry spring (`k=225, ζ=0.75`, ~3% natural overshoot). */
    val ZoomLanding: SpringSpec<Float> = spring(dampingRatio = 0.75f, stiffness = 225f, visibilityThreshold = 0.002f)

    /** Smooth page navigation spring (`response=420ms, ζ=1.0`). */
    val Page: SpringSpec<Float> = opalusSpring(durationMillis = 420, bounce = 0.0, visibilityThreshold = 0.002f)

    /** Expressive presentation spring (`response=420ms, ζ=0.86`). */
    val Present: SpringSpec<Float> = opalusSpring(durationMillis = 420, bounce = 0.14, visibilityThreshold = 0.002f)

    /** Material 3 Shared Axis / Fade Through critically-damped spring (`460ms, ζ=1.0`). */
    val MaterialSharedAxis: SpringSpec<Float> = opalusSpring(durationMillis = 460, bounce = 0.0, visibilityThreshold = 0.002f)

    /** Material 3 Container Transform critically-damped spring (`480ms, ζ=1.0`). */
    val MaterialContainer: SpringSpec<Float> = opalusSpring(durationMillis = 480, bounce = 0.0, visibilityThreshold = 0.0015f)

    /** Quickens the zoom landing spring proportional to release fling speed (in card-widths/sec). */
    fun zoomLandingFor(speedInWidthsPerSec: Float, quickening: Float = 0.30f, maxSpeed: Float = 3.0f): SpringSpec<Float> {
        val q = 1f + quickening * speedInWidthsPerSec.coerceIn(0f, maxSpeed)
        return spring(dampingRatio = 0.75f, stiffness = 225f * q * q, visibilityThreshold = 0.002f)
    }
}

/**
 * Interactive dismissal physics parameters for iOS-style Zoom transitions.
 */
data class OpalusZoomDismissPhysics(
    val scaleGain: Float = 0.67f,
    val travelKnee: Float = 0.52f,
    val minimumScale: Float = 0.37f,
    val fallLag: Float = 0.45f,
    val crossAxisGain: Float = 0.56f,
    val crossAxisLimit: Float = 0.90f,
    val releaseProjectionSeconds: Float = 0.12f,
    val maxCommitVelocity: Float = 20f,
    val landingQuickening: Float = 0.30f,
    val maxLandingSpeed: Float = 3.0f,
    val panDismissThreshold: Float = 0.905f,
    val edgeSwipeDismissThreshold: Float = 0.70f,
    val anywhereSwipeDismissThreshold: Float = 0.79f,
    val pinchDismissThreshold: Float = 0.50f,
) {
    val maximumTravel: Float get() = (1f - minimumScale) / scaleGain

    fun dampedTravel(travel: Float): Float {
        val raw = travel.coerceIn(0f, 4f * maximumTravel)
        return if (raw <= travelKnee) raw
        else travelKnee + opalusRubberBand(raw - travelKnee, maximumTravel - travelKnee, gain = 1f)
    }

    fun panScaleFor(travel: Float): Float =
        (1f - scaleGain * dampedTravel(travel)).coerceIn(minimumScale, 1f)

    fun panFallFor(travel: Float): Float {
        val maxT = 1f / sqrt(3f * fallLag)
        val t = travel.coerceIn(0f, maxT)
        return t - fallLag * t * t * t
    }

    fun backSwipeScaleFor(travel: Float): Float =
        max(minimumScale, 1f - scaleGain * max(0f, travel))

    fun crossAxisOffsetFor(deltaPx: Float, restingWidthPx: Float): Float =
        opalusRubberBand(deltaPx, crossAxisLimit * restingWidthPx, crossAxisGain)

    fun crossAxisSlopeFor(deltaPx: Float, restingWidthPx: Float): Float =
        opalusRubberBandSlope(deltaPx, crossAxisLimit * restingWidthPx, crossAxisGain)

    fun dismissedRect(
        restingRect: Rect,
        travel: Float,
        horizontalOffset: Float = 0f,
        anchor: Offset? = null,
        panDirectionSign: Float = 1f,
    ): Rect {
        val dir = if (panDirectionSign < 0f) -1f else 1f
        val fallY = dir * panFallFor(travel) * restingRect.height
        val fallen = restingRect.translate(0f, fallY)
        val scale = panScaleFor(travel)
        val pivot = if (anchor == null) fallen.center else Offset(anchor.x, anchor.y + fallY)
        val scaled = Rect(
            left = pivot.x + (fallen.left - pivot.x) * scale,
            top = pivot.y + (fallen.top - pivot.y) * scale,
            right = pivot.x + (fallen.right - pivot.x) * scale,
            bottom = pivot.y + (fallen.bottom - pivot.y) * scale,
        )
        val grounded = if (dir >= 0f) {
            val lift = restingRect.bottom - scaled.bottom
            if (lift > 0f) scaled.translate(0f, lift) else scaled
        } else {
            val drop = restingRect.top - scaled.top
            if (drop < 0f) scaled.translate(0f, drop) else scaled
        }
        return grounded.translate(horizontalOffset, 0f)
    }

    fun commitVelocityFor(rate: Float, remainingScale: Float): Float =
        if (remainingScale <= 0f || rate <= 0f) 0f else min(maxCommitVelocity, rate / remainingScale)

    companion object {
        val Default = OpalusZoomDismissPhysics()
    }
}

/**
 * Configuration options for iOS-style Zoom navigation transitions (aligned with SwiftUI / UIKit).
 */
data class OpalusZoomTransitionOptions(
    val allowPanDismiss: Boolean = true,
    val allowBackSwipeDismiss: Boolean = true,
    val allowPinchDismiss: Boolean = true,
    val backGestureRegion: BackGestureRegion = BackGestureRegion.Anywhere,
    val dismissPhysics: OpalusZoomDismissPhysics = OpalusZoomDismissPhysics.Default,
    val dimmingColor: Color = Color(0x26000000),
    val dimmingBlurRadius: Dp = 0.dp,
    val coveredPageScale: Float = 1f,
    val displayCornerRadius: Dp = 0.dp,
    val pushSpring: SpringSpec<Float> = OpalusMotionSprings.ZoomFlight,
    val hideSource: Boolean = true,
)

/**
 * Pure transition specification for navigation transitions (standalone or paired with Navigation 3).
 *
 * [direction] describes the outgoing foreground's exit direction on return (pop).
 * For standard LTR push navigation, [SwipeDirection.End] (Right) means:
 * - Forward (push): new page enters from the right, old page shifts left with [parallax].
 * - Pop (return): current page exits to the right (matching a left-to-right swipe back).
 */
data class OpalusPageTransition(
    val direction: SwipeDirection = SwipeDirection.End,
    val parallax: Float = 0.3f,
    val durationMillis: Int = 450,
    val effect: Effect = Effect.Slide,
    val useSpring: Boolean = true,
    val bounce: Double = 0.0,
    val backgroundScale: Float = 1f,
    val backgroundAlpha: Float = 1f,
    val foregroundAlpha: Float = 1f,
    val cornerRadius: Dp = 0.dp,
    val backgroundCornerRadius: Dp = 0.dp,
    val blurRadius: Dp = 0.dp,
    val backgroundBlurRadius: Dp = 0.dp,
    val scrimAlphaLight: Float = 0f,
    val scrimAlphaDark: Float = 0f,
    val backGestureRegion: BackGestureRegion = BackGestureRegion.Anywhere,
    val zoomOptions: OpalusZoomTransitionOptions = OpalusZoomTransitionOptions(),
    val hideTransitionSource: Boolean = true,
    /** Disable automatic scaling of the page underneath this entry in OpalusTransitionHost. */
    val scaleCoveredPage: Boolean = true,
    val gestureMode: OpalusGestureMode? = null,
    val swipeThreshold: Float? = null,
    val customMotion: OpalusCustomMotion? = null,
    val interruption: OpalusGestureInterruption = OpalusGestureInterruption(),
    val gestureReference: GestureReference = GestureReference.Host,
    /** Optional visual bounds in host pixels, sampled only on pointer down. */
    val gestureBounds: ((progress: Float, host: androidx.compose.ui.geometry.Rect, rtl: Boolean) -> androidx.compose.ui.geometry.Rect)? = null,
) {
    enum class Effect {
        /** Frame-fitted iOS horizontal push (400ms exponential decay, -30% parallax, 10% dim, leading clip & shadow). */
        IosPush,

        /** iOS 18+ interactive zoom transition (source-rect flight, stationary background, 15% dim, 2D pan/swipe dismiss + overshoot). */
        IosZoom,

        /** Standard directional slide transition. */
        Slide,

        /** Deep recessed horizontal push (-12% under shift, 0.93x scale, rounded corners + scrim). */
        DepthPush,

        /** Bottom-up sheet push (-22% under shift, 0.96x scale, top rounded corners, downward dismiss). */
        BottomPush,

        /** Soft-focus Gaussian blur cross-dissolve (14dp under / 12dp over clamped blur + 1.025x scale). */
        SoftFocus,

        /** Desktop vertical shared axis (sequential fade + 24dp micro-shift). */
        DesktopVertical,

        /** Expressive card lift (source morph with Present/Page springs + 56dp lift no-source fallback). */
        CardLift,

        /** Material 3 Container Transform (480ms critically-damped source morph + 0.86x/24dp fallback). */
        ContainerTransform,

        /** Material 3 Horizontal Shared Axis (460ms smooth spring, 36dp travel, asymmetric smoothstep fade). */
        MaterialSharedAxisX,

        /** Material 3 Vertical Shared Axis (460ms smooth spring, 36dp travel, asymmetric smoothstep fade). */
        MaterialSharedAxisY,

        /** Material 3 Z-Axis Shared Axis (460ms smooth spring, 1.08x under / 0.90x over). */
        MaterialSharedAxisZ,

        /** Material 3 Fade Through (460ms smooth spring, 0.96x under / 0.92x over). */
        MaterialFadeThrough,

        /** Material 3 Fade (200ms enter / 80ms exit, two-stage background & 0.80->1.0 content scale). */
        MaterialFade,

        /** Simple cross-fade. */
        Fade,

        /** Simple scale + fade zoom. */
        Zoom,

        /** Compact shared-axis slide + fade. */
        SharedAxis,

        /** Instant transition with no animation. */
        None,
    }

    /** Whether this transition supports morphing from an `opalusMatchedTransitionSource` rect. */
    val supportsSourceMorph: Boolean
        get() = effect == Effect.IosZoom || effect == Effect.CardLift || effect == Effect.ContainerTransform

    /** Whether the matched source view should hide (preserving its layout slot) while this destination is open/animating. */
    val shouldHideSource: Boolean
        get() = supportsSourceMorph && hideTransitionSource &&
            (effect != Effect.IosZoom || zoomOptions.hideSource)

    /** Whether the underlying page recesses into a darkened canvas depth. */
    val recessesUnderlying: Boolean
        get() = effect == Effect.DepthPush || effect == Effect.BottomPush || effect == Effect.CardLift

    /** Whether the transition prefers downward swipe-to-dismiss gestures. */
    val supportsDownwardDismiss: Boolean
        get() = direction == SwipeDirection.Down || effect == Effect.BottomPush || effect == Effect.IosZoom

    init {
        require(parallax in 0f..1f) { "parallax must be in 0f..1f" }
        require(durationMillis >= 0) { "durationMillis must be >= 0" }
        require(swipeThreshold == null || swipeThreshold in 0f..1f)
        require(customMotion == null || effect == Effect.Slide)
        require(backgroundScale in 0.5f..1f) { "backgroundScale must be in 0.5f..1f" }
        require(backgroundAlpha in 0f..1f) { "backgroundAlpha must be in 0f..1f" }
        require(foregroundAlpha in 0f..1f) { "foregroundAlpha must be in 0f..1f" }
    }

    /**
     * Builds a forward (push) [ContentTransform] for standalone `AnimatedContent` or vanilla `NavDisplay`.
     */
    fun forward(
        layout: LayoutDirection = LayoutDirection.Ltr,
        zIndex: Float? = null,
    ): ContentTransform = transform(pop = false, interactive = false, layout = layout, zIndex = zIndex)

    /**
     * Builds a pop (return) [ContentTransform] for standalone `AnimatedContent` or vanilla `NavDisplay`.
     */
    fun pop(
        layout: LayoutDirection = LayoutDirection.Ltr,
        interactive: Boolean = false,
        zIndex: Float? = null,
    ): ContentTransform = transform(pop = true, interactive = interactive, layout = layout, zIndex = zIndex)

    private fun floatSpec(interactive: Boolean, pop: Boolean): FiniteAnimationSpec<Float> = when {
        durationMillis == 0 -> snap()
        interactive -> tween(durationMillis, easing = LinearEasing)
        effect == Effect.IosPush -> tween(durationMillis, easing = OpalusMotionCurves.IosPush)
        effect == Effect.MaterialFade -> tween(if (pop) 80 else 200, easing = LinearEasing)
        useSpring -> opalusSpring(durationMillis, bounce, visibilityThreshold = 0.0005f)
        else -> tween(durationMillis, easing = FastOutSlowInEasing)
    }

    private fun offsetSpec(interactive: Boolean): FiniteAnimationSpec<IntOffset> = when {
        durationMillis == 0 -> snap()
        interactive -> tween(durationMillis, easing = LinearEasing)
        effect == Effect.IosPush -> tween(durationMillis, easing = OpalusMotionCurves.IosPush)
        useSpring -> opalusSpring(durationMillis, bounce, visibilityThreshold = IntOffset.VisibilityThreshold)
        else -> tween(durationMillis, easing = FastOutSlowInEasing)
    }

    private fun transform(
        pop: Boolean,
        interactive: Boolean,
        layout: LayoutDirection,
        zIndex: Float?,
    ): ContentTransform {
        val fade = floatSpec(interactive, pop)
        val slide = offsetSpec(interactive)
        val axis = direction.resolve(layout)
        val horizontal = axis == SwipeDirection.Left || axis == SwipeDirection.Right
        val sign = if (axis == SwipeDirection.Left || axis == SwipeDirection.Up) -1 else 1

        fun offset(distance: Int, foreground: Boolean): Int =
            sign * if (foreground) distance else (-distance * parallax).roundToInt()

        val contentTransform = when (effect) {
            Effect.IosPush, Effect.Slide, Effect.BottomPush -> {
                val enter = if (horizontal) {
                    slideInHorizontally(slide) { offset(it, !pop) }
                } else {
                    slideInVertically(slide) { offset(it, !pop) }
                }
                val exit = if (horizontal) {
                    slideOutHorizontally(slide) { offset(it, pop) }
                } else {
                    slideOutVertically(slide) { offset(it, pop) }
                }
                val styledEnter = when {
                    pop && backgroundAlpha < 1f -> enter + fadeIn(fade, initialAlpha = backgroundAlpha)
                    !pop && foregroundAlpha < 1f -> enter + fadeIn(fade, initialAlpha = foregroundAlpha)
                    else -> enter
                }
                val styledExit = when {
                    !pop && backgroundAlpha < 1f -> exit + fadeOut(fade, targetAlpha = backgroundAlpha)
                    pop && foregroundAlpha < 1f -> exit + fadeOut(fade, targetAlpha = foregroundAlpha)
                    else -> exit
                }
                styledEnter togetherWith styledExit
            }

            Effect.DepthPush -> {
                val fgEnter = if (horizontal) slideInHorizontally(slide) { sign * it }
                else slideInVertically(slide) { sign * it }
                val fgExit = if (horizontal) slideOutHorizontally(slide) { sign * it }
                else slideOutVertically(slide) { sign * it }
                val bgEnter = (if (horizontal) slideInHorizontally(slide) { offset(it, false) }
                else slideInVertically(slide) { offset(it, false) }) +
                    scaleIn(fade, initialScale = backgroundScale) +
                    fadeIn(fade, initialAlpha = backgroundAlpha)
                val bgExit = (if (horizontal) slideOutHorizontally(slide) { offset(it, false) }
                else slideOutVertically(slide) { offset(it, false) }) +
                    scaleOut(fade, targetScale = backgroundScale) +
                    fadeOut(fade, targetAlpha = backgroundAlpha)
                if (pop) bgEnter togetherWith fgExit else fgEnter togetherWith bgExit
            }

            Effect.Fade, Effect.SoftFocus -> fadeIn(fade) togetherWith fadeOut(fade)

            Effect.MaterialFade -> if (pop) {
                EnterTransition.None togetherWith (scaleOut(fade, 0.80f) + fadeOut(fade))
            } else {
                (scaleIn(fade, 0.80f) + fadeIn(fade)) togetherWith ExitTransition.None
            }

            Effect.Zoom, Effect.IosZoom, Effect.CardLift, Effect.ContainerTransform -> if (pop) {
                (scaleIn(fade, backgroundScale) + fadeIn(fade, initialAlpha = backgroundAlpha)) togetherWith
                    (scaleOut(fade, 0.90f) + fadeOut(fade))
            } else {
                (scaleIn(fade, 0.90f) + fadeIn(fade)) togetherWith
                    (scaleOut(fade, backgroundScale) + fadeOut(fade, targetAlpha = backgroundAlpha))
            }

            Effect.MaterialSharedAxisZ -> if (pop) {
                (scaleIn(fade, 1.08f) + fadeIn(fade)) togetherWith (scaleOut(fade, 0.90f) + fadeOut(fade))
            } else {
                (scaleIn(fade, 0.90f) + fadeIn(fade)) togetherWith (scaleOut(fade, 1.08f) + fadeOut(fade))
            }

            Effect.MaterialFadeThrough -> if (pop) {
                (scaleIn(fade, 0.96f) + fadeIn(fade)) togetherWith (scaleOut(fade, 0.92f) + fadeOut(fade))
            } else {
                (scaleIn(fade, 0.92f) + fadeIn(fade)) togetherWith (scaleOut(fade, 0.96f) + fadeOut(fade))
            }

            Effect.SharedAxis, Effect.MaterialSharedAxisX, Effect.MaterialSharedAxisY, Effect.DesktopVertical -> {
                val isHoriz = effect == Effect.MaterialSharedAxisX || (effect == Effect.SharedAxis && horizontal)
                val travelRatio = if (effect == Effect.SharedAxis) 0.15f else 0.08f
                val enterOffset: (Int) -> Int = { dist ->
                    val d = (dist * travelRatio).roundToInt()
                    if (pop) -sign * d else sign * d
                }
                val exitOffset: (Int) -> Int = { dist ->
                    val d = (dist * travelRatio).roundToInt()
                    if (pop) sign * d else -sign * d
                }
                val enter = (if (isHoriz) slideInHorizontally(slide, enterOffset)
                else slideInVertically(slide, enterOffset)) + fadeIn(fade)
                val exit = (if (isHoriz) slideOutHorizontally(slide, exitOffset)
                else slideOutVertically(slide, exitOffset)) + fadeOut(fade)
                enter togetherWith exit
            }

            Effect.None -> EnterTransition.None togetherWith ExitTransition.None
        }

        val resolvedZ = zIndex ?: if (pop) -1f else 0f
        return contentTransform.apply { targetContentZIndex = resolvedZ }
    }
}

/**
 * Curated navigation transitions spanning iOS, Desktop, Card Expansion, and Material 3 motion systems.
 */
object OpalusPageTransitions {
    object Ios {
        /**
         * Native iOS horizontal push: `400ms` exponential decay (`τ = 61ms`), `-30%` covered-page
         * parallax, `10%` black dimming overlay, leading-edge rounded clip and soft `12dp` edge shadow.
         */
        val Push = OpalusPageTransition(
            direction = SwipeDirection.End,
            parallax = 0.30f,
            durationMillis = 400,
            effect = OpalusPageTransition.Effect.IosPush,
            gestureReference = GestureReference.MovingLayer,
            useSpring = false,
            bounce = 0.0,
            backgroundAlpha = 1f,
            cornerRadius = 28.dp,
            scrimAlphaLight = 0.10f,
            scrimAlphaDark = 0.10f,
            backGestureRegion = BackGestureRegion.Anywhere,
        )

        /**
         * Native iOS horizontal push restricted to the leading edge strip (`20dp`, `53%` commit threshold).
         */
        val PushLeadingEdge = Push.copy(
            backGestureRegion = BackGestureRegion.LeadingEdge,
        )

        /**
         * iOS 18+ interactive Zoom transition: expands from a matched source card (`k=361, ζ=1.0`)
         * with a stationary background, `15%` dim, 2D pan-down & swipe-back dismissal with
         * rubber-banding, momentum carry, and velocity-quickened spring landing.
         */
        val Zoom = OpalusPageTransition(
            direction = SwipeDirection.Down,
            parallax = 0f,
            durationMillis = 360,
            effect = OpalusPageTransition.Effect.IosZoom,
            useSpring = true,
            bounce = 0.0,
            backgroundScale = 1f,
            backgroundAlpha = 1f,
            cornerRadius = 28.dp,
            scrimAlphaLight = 0.15f,
            scrimAlphaDark = 0.15f,
        )

        /** Modal vertical cover: slides up from the bottom, dismisses downward with smooth cross-fade. */
        val FullScreenCover = OpalusPageTransition(
            direction = SwipeDirection.Down,
            parallax = 0f,
            durationMillis = 420,
            effect = OpalusPageTransition.Effect.Slide,
            useSpring = true,
            bounce = 0.0,
            backgroundAlpha = 0.18f,
            foregroundAlpha = 0f,
        )
    }

    object Material3 {
        /**
         * Material 3 Container Transform: critically-damped `480ms` source-bounds morph with smooth
         * cross-fade and subtle scrim; falls back to `0.86x` scale + `24dp` rise without a source.
         */
        val ContainerTransform = OpalusPageTransition(
            direction = SwipeDirection.Down,
            parallax = 0f,
            durationMillis = 480,
            effect = OpalusPageTransition.Effect.ContainerTransform,
            useSpring = true,
            bounce = 0.0,
            cornerRadius = 28.dp,
            scrimAlphaLight = 0.13f,
            scrimAlphaDark = 0.21f,
        )

        /** Material 3 Horizontal Shared Axis (`460ms` smooth spring, `36dp` travel, asymmetric smoothstep fade). */
        val SharedAxisX = OpalusPageTransition(
            direction = SwipeDirection.End,
            parallax = 0f,
            durationMillis = 460,
            effect = OpalusPageTransition.Effect.MaterialSharedAxisX,
            useSpring = true,
            bounce = 0.0,
        )

        /** Material 3 Vertical Shared Axis (`460ms` smooth spring, `36dp` travel, asymmetric smoothstep fade). */
        val SharedAxisY = OpalusPageTransition(
            direction = SwipeDirection.Down,
            parallax = 0f,
            durationMillis = 460,
            effect = OpalusPageTransition.Effect.MaterialSharedAxisY,
            useSpring = true,
            bounce = 0.0,
        )

        /** Material 3 Z-Axis Shared Axis (`460ms` smooth spring, `1.08x` outgoing / `0.90x` incoming). */
        val SharedAxisZ = OpalusPageTransition(
            direction = SwipeDirection.End,
            parallax = 0f,
            durationMillis = 460,
            effect = OpalusPageTransition.Effect.MaterialSharedAxisZ,
            useSpring = true,
            bounce = 0.0,
        )

        /** Material 3 Fade Through (`460ms` smooth spring, `0.96x` outgoing / `0.92x` incoming). */
        val FadeThrough = OpalusPageTransition(
            direction = SwipeDirection.End,
            parallax = 0f,
            durationMillis = 460,
            effect = OpalusPageTransition.Effect.MaterialFadeThrough,
            useSpring = true,
            bounce = 0.0,
        )

        /** Material 3 Fade (`200ms` enter / `80ms` exit, two-stage background & `0.80x -> 1.0x` content scale). */
        val Fade = OpalusPageTransition(
            direction = SwipeDirection.End,
            parallax = 0f,
            durationMillis = 200,
            effect = OpalusPageTransition.Effect.MaterialFade,
            useSpring = false,
            bounce = 0.0,
        )
    }

    /**
     * Desktop vertical shared axis (`420ms` smooth spring): sequential fade with subtle `24dp`
     * vertical micro-shift suited for wide desktop and split-view navigation.
     */
    val VerticalFadeThrough = OpalusPageTransition(
        direction = SwipeDirection.Down,
        parallax = 0f,
        durationMillis = 420,
        effect = OpalusPageTransition.Effect.DesktopVertical,
        useSpring = true,
        bounce = 0.0,
    )

    /**
     * Deep horizontal push (`420ms` smooth spring): covered page recedes to `0.93x` scale with
     * `-12%` parallax, `22dp` corners, and depth scrim while incoming page slides in with `26dp` corners.
     */
    val HorizontalDepthPush = OpalusPageTransition(
        direction = SwipeDirection.End,
        parallax = 0.12f,
        durationMillis = 420,
        effect = OpalusPageTransition.Effect.DepthPush,
        useSpring = true,
        bounce = 0.0,
        backgroundScale = 0.93f,
        backgroundAlpha = 1f,
        cornerRadius = 26.dp,
        backgroundCornerRadius = 22.dp,
        scrimAlphaLight = 0.18f,
        scrimAlphaDark = 0.40f,
    )

    /**
     * Bottom-up push (`420ms` smooth spring): slides up from the bottom with `26dp` top corners
     * while pushing the covered page upward `-22%` and scaling to `0.96x` with `18dp` corners.
     */
    val VerticalDepthPush = OpalusPageTransition(
        direction = SwipeDirection.Down,
        parallax = 0.22f,
        durationMillis = 420,
        effect = OpalusPageTransition.Effect.BottomPush,
        useSpring = true,
        bounce = 0.0,
        backgroundScale = 0.96f,
        backgroundAlpha = 1f,
        cornerRadius = 26.dp,
        backgroundCornerRadius = 18.dp,
        scrimAlphaLight = 0.18f,
        scrimAlphaDark = 0.40f,
    )

    /**
     * Soft-focus cross-dissolve (`420ms` smooth spring): covered page blurs up to `14dp` clamped
     * while incoming page settles from `1.025x` scale and `12dp` blur to sharp focus.
     */
    val BlurCrossfade = OpalusPageTransition(
        direction = SwipeDirection.End,
        parallax = 0f,
        durationMillis = 420,
        effect = OpalusPageTransition.Effect.SoftFocus,
        useSpring = true,
        bounce = 0.0,
        blurRadius = 12.dp,
        backgroundBlurRadius = 14.dp,
    )

    /**
     * Expressive card lift: morphs from a matched source card (`420ms`, `ζ=0.86` open / `ζ=1.0` close)
     * with smooth handoff cross-fade; falls back to `56dp` vertical lift from `0.92x` without a source.
     */
    val CardExpansion = OpalusPageTransition(
        direction = SwipeDirection.Down,
        parallax = 0f,
        durationMillis = 420,
        effect = OpalusPageTransition.Effect.CardLift,
        useSpring = true,
        bounce = 0.14,
        backgroundScale = 0.95f,
        cornerRadius = 28.dp,
        backgroundCornerRadius = 18.dp,
        scrimAlphaLight = 0.14f,
        scrimAlphaDark = 0.23f,
    )

    /** Cross-fade transition for peer destinations without directional hierarchy. */
    val Crossfade = OpalusPageTransition(
        durationMillis = 280,
        effect = OpalusPageTransition.Effect.Fade,
        useSpring = false,
    )

    /** Instant transition with no animation. */
    val None = OpalusPageTransition(
        durationMillis = 0,
        effect = OpalusPageTransition.Effect.None,
        useSpring = false,
    )

    @Deprecated("Use Ios.Push", ReplaceWith("OpalusPageTransitions.Ios.Push", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val Push: OpalusPageTransition get() = Ios.Push

    @Deprecated("Use Ios.PushLeadingEdge", ReplaceWith("OpalusPageTransitions.Ios.PushLeadingEdge", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val PushLeadingEdge: OpalusPageTransition get() = Ios.PushLeadingEdge

    @Deprecated("Use Ios.Zoom", ReplaceWith("OpalusPageTransitions.Ios.Zoom", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val Zoom: OpalusPageTransition get() = Ios.Zoom

    @Deprecated("Use Ios.Zoom", ReplaceWith("OpalusPageTransitions.Ios.Zoom", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val CardZoom: OpalusPageTransition get() = Ios.Zoom

    @Deprecated("Use Ios.FullScreenCover", ReplaceWith("OpalusPageTransitions.Ios.FullScreenCover", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val Cover: OpalusPageTransition get() = Ios.FullScreenCover

    @Deprecated("Use VerticalFadeThrough", ReplaceWith("OpalusPageTransitions.VerticalFadeThrough", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val DesktopVertical: OpalusPageTransition get() = VerticalFadeThrough

    @Deprecated("Use HorizontalDepthPush", ReplaceWith("OpalusPageTransitions.HorizontalDepthPush", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val DepthPush: OpalusPageTransition get() = HorizontalDepthPush

    @Deprecated("Use VerticalDepthPush", ReplaceWith("OpalusPageTransitions.VerticalDepthPush", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val BottomPush: OpalusPageTransition get() = VerticalDepthPush

    @Deprecated("Use BlurCrossfade", ReplaceWith("OpalusPageTransitions.BlurCrossfade", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val SoftFocus: OpalusPageTransition get() = BlurCrossfade

    @Deprecated("Use CardExpansion", ReplaceWith("OpalusPageTransitions.CardExpansion", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val CardLift: OpalusPageTransition get() = CardExpansion

    @Deprecated("Use Material3.ContainerTransform", ReplaceWith("OpalusPageTransitions.Material3.ContainerTransform", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val ContainerTransform: OpalusPageTransition get() = Material3.ContainerTransform

    @Deprecated("Use Material3.SharedAxisX", ReplaceWith("OpalusPageTransitions.Material3.SharedAxisX", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val MaterialSharedAxisX: OpalusPageTransition get() = Material3.SharedAxisX

    @Deprecated("Use Material3.SharedAxisY", ReplaceWith("OpalusPageTransitions.Material3.SharedAxisY", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val MaterialSharedAxisY: OpalusPageTransition get() = Material3.SharedAxisY

    @Deprecated("Use Material3.SharedAxisZ", ReplaceWith("OpalusPageTransitions.Material3.SharedAxisZ", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val MaterialSharedAxisZ: OpalusPageTransition get() = Material3.SharedAxisZ

    @Deprecated("Use Material3.FadeThrough", ReplaceWith("OpalusPageTransitions.Material3.FadeThrough", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val MaterialFadeThrough: OpalusPageTransition get() = Material3.FadeThrough

    @Deprecated("Use Material3.Fade", ReplaceWith("OpalusPageTransitions.Material3.Fade", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val MaterialFade: OpalusPageTransition get() = Material3.Fade

    @Deprecated("Use Crossfade", ReplaceWith("OpalusPageTransitions.Crossfade", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val Fade: OpalusPageTransition get() = Crossfade

    @Deprecated("Use Material3.SharedAxisX", ReplaceWith("OpalusPageTransitions.Material3.SharedAxisX", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val SharedAxisX: OpalusPageTransition get() = Material3.SharedAxisX

    @Deprecated("Use Material3.SharedAxisY", ReplaceWith("OpalusPageTransitions.Material3.SharedAxisY", "io.github.opalusui.opalus.ui.animation.OpalusPageTransitions"))
    val SharedAxisY: OpalusPageTransition get() = Material3.SharedAxisY
}

/**
 * Applies [transition] directly in a graphics layer for custom gesture/progress-driven hosts.
 * `progress() == 0f` shows the foreground at rest; `progress() == 1f` fully reveals the background.
 * Reverse the progress (`1f -> 0f`) for a forward push.
 */
fun Modifier.opalusPageTransform(
    transition: OpalusPageTransition,
    role: PageRole,
    progress: () -> Float,
): Modifier = this then OpalusPageTransformElement(transition, role, progress)

private data class OpalusPageTransformElement(
    val transition: OpalusPageTransition,
    val role: PageRole,
    val progress: () -> Float,
) : ModifierNodeElement<OpalusPageTransformNode>() {
    override fun create() = OpalusPageTransformNode(transition, role, progress)

    override fun update(node: OpalusPageTransformNode) {
        node.transition = transition
        node.role = role
        node.progress = progress
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "opalusPageTransform"
        properties["transition"] = transition
        properties["role"] = role
    }
}

private class OpalusPageTransformNode(
    var transition: OpalusPageTransition,
    var role: PageRole,
    var progress: () -> Float,
) : Modifier.Node(), LayoutModifierNode {
    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        val dir = layoutDirection
        val sharedAxisPx = 36.dp.toPx()
        val desktopShiftPx = 24.dp.toPx()
        val liftOffsetPx = 56.dp.toPx()
        val containerOffsetPx = 24.dp.toPx()
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val p = progress().let { if (it.isFinite()) it.coerceIn(0f, 1f) else 0f }
                val cover = 1f - p
                val front = role == PageRole.Foreground
                val axis = transition.direction.resolve(dir)
                val rtlSign = if (dir == LayoutDirection.Rtl) -1f else 1f
                val distance = if (front) p else (p - 1f) * transition.parallax

                fun applyAxisOffset(factor: Float) {
                    when (axis) {
                        SwipeDirection.Left -> translationX = -size.width * factor
                        SwipeDirection.Right -> translationX = size.width * factor
                        SwipeDirection.Up -> translationY = -size.height * factor
                        else -> translationY = size.height * factor
                    }
                }

                when (transition.effect) {
                    OpalusPageTransition.Effect.IosPush,
                    OpalusPageTransition.Effect.Slide -> {
                        applyAxisOffset(distance)
                        if (front && transition.foregroundAlpha < 1f) {
                            alpha = 1f - (1f - transition.foregroundAlpha) * p
                        } else if (!front && transition.backgroundAlpha < 1f) {
                            alpha = transition.backgroundAlpha + (1f - transition.backgroundAlpha) * p
                        }
                    }

                    OpalusPageTransition.Effect.DepthPush,
                    OpalusPageTransition.Effect.BottomPush -> {
                        applyAxisOffset(distance)
                        if (!front) {
                            val s = transition.backgroundScale + (1f - transition.backgroundScale) * p
                            scaleX = s
                            scaleY = s
                            if (transition.backgroundAlpha < 1f) {
                                alpha = transition.backgroundAlpha + (1f - transition.backgroundAlpha) * p
                            }
                        }
                    }

                    OpalusPageTransition.Effect.SoftFocus -> {
                        if (front) {
                            val s = 1f + 0.025f * p
                            scaleX = s
                            scaleY = s
                            alpha = opalusSmoothstep(0.06f, 0.88f, cover)
                        }
                    }

                    OpalusPageTransition.Effect.DesktopVertical -> {
                        if (front) {
                            translationY = -desktopShiftPx * (1f - opalusSmoothstep(0.35f, 1f, cover))
                            alpha = opalusSmoothstep(0.35f, 0.68f, cover)
                        } else {
                            translationY = desktopShiftPx * opalusSmoothstep(0f, 0.35f, cover)
                            alpha = 1f - opalusSmoothstep(0.04f, 0.35f, cover)
                        }
                    }

                    OpalusPageTransition.Effect.MaterialSharedAxisX -> {
                        if (front) {
                            translationX = rtlSign * sharedAxisPx * (1f - opalusSmoothstep(0.32f, 1f, cover))
                            alpha = opalusSmoothstep(0.14f, 0.76f, cover)
                        } else {
                            translationX = -rtlSign * sharedAxisPx * opalusSmoothstep(0f, 0.56f, cover)
                            alpha = 1f - opalusSmoothstep(0.20f, 0.82f, cover)
                        }
                    }

                    OpalusPageTransition.Effect.MaterialSharedAxisY -> {
                        if (front) {
                            translationY = sharedAxisPx * (1f - opalusSmoothstep(0.32f, 1f, cover))
                            alpha = opalusSmoothstep(0.14f, 0.76f, cover)
                        } else {
                            translationY = -sharedAxisPx * opalusSmoothstep(0f, 0.56f, cover)
                            alpha = 1f - opalusSmoothstep(0.20f, 0.82f, cover)
                        }
                    }

                    OpalusPageTransition.Effect.MaterialSharedAxisZ -> {
                        if (front) {
                            val s = 0.90f + 0.10f * opalusSmoothstep(0.32f, 1f, cover)
                            scaleX = s
                            scaleY = s
                            alpha = opalusSmoothstep(0.14f, 0.76f, cover)
                        } else {
                            val s = 1f + 0.08f * opalusSmoothstep(0f, 0.56f, cover)
                            scaleX = s
                            scaleY = s
                            alpha = 1f - opalusSmoothstep(0.20f, 0.82f, cover)
                        }
                    }

                    OpalusPageTransition.Effect.MaterialFadeThrough -> {
                        if (front) {
                            val s = 0.92f + 0.08f * opalusSmoothstep(0.32f, 1f, cover)
                            scaleX = s
                            scaleY = s
                            alpha = opalusSmoothstep(0.14f, 0.76f, cover)
                        } else {
                            val s = 1f - 0.04f * opalusSmoothstep(0.04f, 0.56f, cover)
                            scaleX = s
                            scaleY = s
                            alpha = 1f - opalusSmoothstep(0.20f, 0.82f, cover)
                        }
                    }

                    OpalusPageTransition.Effect.MaterialFade -> {
                        if (front) {
                            val phase = ((cover - 0.24f) / 0.76f).coerceIn(0f, 1f)
                            val eased = 1f - (1f - phase) * (1f - phase)
                            val s = 0.80f + 0.20f * eased
                            scaleX = s
                            scaleY = s
                            alpha = (cover / 0.34f).coerceIn(0f, 1f)
                        }
                    }

                    OpalusPageTransition.Effect.CardLift -> {
                        if (front) {
                            val s = 0.92f + 0.08f * cover
                            scaleX = s
                            scaleY = s
                            translationY = liftOffsetPx * p
                            alpha = opalusSmoothstep(0f, 0.12f, cover)
                        } else {
                            val s = 1f - 0.05f * cover
                            scaleX = s
                            scaleY = s
                            translationY = 8.dp.toPx() * cover
                        }
                    }

                    OpalusPageTransition.Effect.ContainerTransform -> {
                        if (front) {
                            val s = 0.86f + 0.14f * cover
                            scaleX = s
                            scaleY = s
                            translationY = containerOffsetPx * p
                            alpha = opalusSmoothstep(0f, 0.14f, cover)
                        }
                    }

                    OpalusPageTransition.Effect.IosZoom,
                    OpalusPageTransition.Effect.Zoom -> {
                        if (front) {
                            val s = 0.90f + 0.10f * cover
                            scaleX = s
                            scaleY = s
                            alpha = cover
                        } else {
                            val s = 1f - (1f - transition.backgroundScale) * cover
                            scaleX = s
                            scaleY = s
                        }
                    }

                    OpalusPageTransition.Effect.Fade -> alpha = if (front) cover else p

                    OpalusPageTransition.Effect.SharedAxis -> {
                        val travel = 0.15f
                        applyAxisOffset(if (front) p * travel else (p - 1f) * travel)
                        alpha = if (front) cover else p
                    }

                    OpalusPageTransition.Effect.None -> if (front && p == 1f) alpha = 0f
                }
            }
        }
    }
}
