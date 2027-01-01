package io.github.opalusui.opalus.ui.navigation

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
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
import io.github.opalusui.opalus.ui.animation.SwipeDirection

/** Controls interactive input. Normal back commands still belong to the navigation library. */
enum class OpalusGestureMode(internal val system: Boolean, internal val opalus: Boolean) {
    Hybrid(true, true), SystemOnly(true, false), OpalusOnly(false, true), Disabled(false, false)
}

/** Which in-flight phases can be taken over by a library gesture. System drags retain ownership. */
data class OpalusGestureInterruption(
    val entering: Boolean = true,
    val exiting: Boolean = true,
    val rebounding: Boolean = true,
) {
    internal fun allows(phase: TransitionPhase) = when (phase) {
        TransitionPhase.Entered -> true
        TransitionPhase.Entering -> entering
        TransitionPhase.Exiting -> exiting
        TransitionPhase.Cancelling -> rebounding
        TransitionPhase.Dragging, TransitionPhase.Settling -> false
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
    var edgeOnly = false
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
        backGestureRegion = if (gesture.edgeOnly) BackGestureRegion.LeadingEdge else BackGestureRegion.Anywhere,
        gestureMode = gesture.mode,
        swipeThreshold = gesture.threshold,
        interruption = gesture.interruption,
        scaleCoveredPage = scaleCoveredPage,
        customMotion = OpalusCustomMotion(motion, exitMotion ?: motion, front, back, renderer, opaque),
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
