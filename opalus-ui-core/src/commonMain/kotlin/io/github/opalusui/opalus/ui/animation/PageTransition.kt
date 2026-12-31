package io.github.opalusui.opalus.ui.animation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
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
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import kotlin.math.PI
import kotlin.math.roundToInt

enum class SwipeDirection {
    Left, Right, Up, Down, Start, End;

    fun resolve(layout: LayoutDirection): SwipeDirection = when (this) {
        Start -> if (layout == LayoutDirection.Ltr) Left else Right
        End -> if (layout == LayoutDirection.Ltr) Right else Left
        else -> this
    }
}

enum class PageRole { Foreground, Background }

/**
 * Apple/iOS-style duration + bounce spring helper so callers don't have to compute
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
) {
    enum class Effect { Slide, DepthPush, Fade, Zoom, SharedAxis, None }

    init {
        require(parallax in 0f..1f) { "parallax must be in 0f..1f" }
        require(durationMillis >= 0) { "durationMillis must be >= 0" }
        require(backgroundScale in 0.5f..1f) { "backgroundScale must be in 0.5f..1f" }
        require(backgroundAlpha in 0f..1f) { "backgroundAlpha must be in 0f..1f" }
    }

    /**
     * Builds a forward (push) [ContentTransform].
     * When using standalone `AnimatedContent`, pass [zIndex] (e.g., `backStack.size.toFloat()`)
     * so consecutive pushes and pops always maintain strict z-order.
     */
    fun forward(
        layout: LayoutDirection = LayoutDirection.Ltr,
        zIndex: Float? = null,
    ): ContentTransform = transform(pop = false, interactive = false, layout = layout, zIndex = zIndex)

    /**
     * Builds a pop (return) [ContentTransform].
     * When [interactive] is true (predictive back / swipe scrubbing), linear timing is used so
     * visual progress tracks the pointer 1:1.
     */
    fun pop(
        layout: LayoutDirection = LayoutDirection.Ltr,
        interactive: Boolean = false,
        zIndex: Float? = null,
    ): ContentTransform = transform(pop = true, interactive = interactive, layout = layout, zIndex = zIndex)

    private fun floatSpec(interactive: Boolean): FiniteAnimationSpec<Float> = when {
        durationMillis == 0 -> snap()
        interactive -> tween(durationMillis, easing = LinearEasing)
        useSpring -> opalusSpring(durationMillis, bounce, visibilityThreshold = 0.001f)
        else -> tween(durationMillis, easing = FastOutSlowInEasing)
    }

    private fun offsetSpec(interactive: Boolean): FiniteAnimationSpec<IntOffset> = when {
        durationMillis == 0 -> snap()
        interactive -> tween(durationMillis, easing = LinearEasing)
        useSpring -> opalusSpring(durationMillis, bounce, visibilityThreshold = IntOffset.VisibilityThreshold)
        else -> tween(durationMillis, easing = FastOutSlowInEasing)
    }

    private fun transform(
        pop: Boolean,
        interactive: Boolean,
        layout: LayoutDirection,
        zIndex: Float?,
    ): ContentTransform {
        val fade = floatSpec(interactive)
        val slide = offsetSpec(interactive)
        val axis = direction.resolve(layout)
        val horizontal = axis == SwipeDirection.Left || axis == SwipeDirection.Right
        val sign = if (axis == SwipeDirection.Left || axis == SwipeDirection.Up) -1 else 1

        fun offset(distance: Int, foreground: Boolean): Int =
            sign * if (foreground) distance else (-distance * parallax).roundToInt()

        val contentTransform = when (effect) {
            Effect.Slide -> {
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
                val styledEnter = if (pop && backgroundAlpha < 1f) enter + fadeIn(fade, initialAlpha = backgroundAlpha) else enter
                val styledExit = if (!pop && backgroundAlpha < 1f) exit + fadeOut(fade, targetAlpha = backgroundAlpha) else exit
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

            Effect.Fade -> fadeIn(fade) togetherWith fadeOut(fade)

            Effect.Zoom -> if (pop) {
                EnterTransition.None togetherWith (scaleOut(fade, 0.92f) + fadeOut(fade))
            } else {
                (scaleIn(fade, 0.92f) + fadeIn(fade)) togetherWith fadeOut(fade, targetAlpha = 1f)
            }

            Effect.SharedAxis -> {
                val travelRatio = 0.15f
                val enterOffset: (Int) -> Int = { dist ->
                    val d = (dist * travelRatio).roundToInt()
                    if (pop) -sign * d else sign * d
                }
                val exitOffset: (Int) -> Int = { dist ->
                    val d = (dist * travelRatio).roundToInt()
                    if (pop) sign * d else -sign * d
                }
                val enter = (if (horizontal) slideInHorizontally(slide, enterOffset)
                else slideInVertically(slide, enterOffset)) + fadeIn(fade)
                val exit = (if (horizontal) slideOutHorizontally(slide, exitOffset)
                else slideOutVertically(slide, exitOffset)) + fadeOut(fade)
                enter togetherWith exit
            }

            Effect.None -> EnterTransition.None togetherWith ExitTransition.None
        }

        val resolvedZ = zIndex ?: if (pop) -1f else 0f
        return contentTransform.apply { targetContentZIndex = resolvedZ }
    }
}

object OpalusPageTransitions {
    /** Standard iOS-style horizontal push: enters from End (right in LTR), pops toward End with 30% parallax. */
    val Push = OpalusPageTransition(
        direction = SwipeDirection.End,
        parallax = 0.3f,
        durationMillis = 450,
        effect = OpalusPageTransition.Effect.Slide,
        useSpring = true,
        bounce = 0.0,
        backgroundAlpha = 0.88f,
    )

    /** Deeper iOS-style push: incoming foreground slides in while background gently recedes and dims. */
    val DepthPush = OpalusPageTransition(
        direction = SwipeDirection.End,
        parallax = 0.14f,
        durationMillis = 460,
        effect = OpalusPageTransition.Effect.DepthPush,
        useSpring = true,
        bounce = 0.0,
        backgroundScale = 0.94f,
        backgroundAlpha = 0.84f,
    )

    /** Modal cover: slides up from the bottom without moving the background, dismisses downward. */
    val Cover = OpalusPageTransition(
        direction = SwipeDirection.Down,
        parallax = 0f,
        durationMillis = 450,
        effect = OpalusPageTransition.Effect.Slide,
        useSpring = true,
        bounce = 0.0,
        backgroundAlpha = 0.88f,
    )

    /** Bottom push: slides up from the bottom while pushing the background upward, dismisses downward. */
    val BottomPush = OpalusPageTransition(
        direction = SwipeDirection.Down,
        parallax = 0.25f,
        durationMillis = 450,
        effect = OpalusPageTransition.Effect.Slide,
        useSpring = true,
        bounce = 0.0,
        backgroundAlpha = 0.88f,
    )

    /** Cross-fade transition for peer destinations without directional hierarchy. */
    val Fade = OpalusPageTransition(
        durationMillis = 320,
        effect = OpalusPageTransition.Effect.Fade,
        useSpring = false,
    )

    /** Subtle scale + fade zoom transition. */
    val Zoom = OpalusPageTransition(
        durationMillis = 380,
        effect = OpalusPageTransition.Effect.Zoom,
        useSpring = true,
        bounce = 0.0,
    )

    /** Material-style horizontal shared axis (short travel + fade). */
    val SharedAxisX = OpalusPageTransition(
        direction = SwipeDirection.End,
        durationMillis = 340,
        effect = OpalusPageTransition.Effect.SharedAxis,
        useSpring = false,
    )

    /** Material-style vertical shared axis (short travel + fade). */
    val SharedAxisY = OpalusPageTransition(
        direction = SwipeDirection.Down,
        durationMillis = 340,
        effect = OpalusPageTransition.Effect.SharedAxis,
        useSpring = false,
    )

    /** Instant transition with no animation. */
    val None = OpalusPageTransition(
        durationMillis = 0,
        effect = OpalusPageTransition.Effect.None,
        useSpring = false,
    )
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
        return layout(placeable.width, placeable.height) {
            placeable.placeWithLayer(0, 0) {
                val p = progress().let { if (it.isFinite()) it.coerceIn(0f, 1f) else 0f }
                val front = role == PageRole.Foreground
                val axis = transition.direction.resolve(dir)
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
                    OpalusPageTransition.Effect.Slide -> {
                        applyAxisOffset(distance)
                        if (!front && transition.backgroundAlpha < 1f) {
                            alpha = transition.backgroundAlpha + (1f - transition.backgroundAlpha) * p
                        }
                    }

                    OpalusPageTransition.Effect.DepthPush -> {
                        applyAxisOffset(distance)
                        if (!front) {
                            val s = transition.backgroundScale + (1f - transition.backgroundScale) * p
                            scaleX = s
                            scaleY = s
                            alpha = transition.backgroundAlpha + (1f - transition.backgroundAlpha) * p
                        }
                    }

                    OpalusPageTransition.Effect.Fade -> alpha = if (front) 1f - p else p

                    OpalusPageTransition.Effect.Zoom -> if (front) {
                        scaleX = 1f - 0.08f * p
                        scaleY = scaleX
                        alpha = 1f - p
                    }

                    OpalusPageTransition.Effect.SharedAxis -> {
                        val travel = 0.15f
                        applyAxisOffset(if (front) p * travel else (p - 1f) * travel)
                        alpha = if (front) 1f - p else p
                    }

                    OpalusPageTransition.Effect.None -> if (front && p == 1f) alpha = 0f
                }
            }
        }
    }
}
