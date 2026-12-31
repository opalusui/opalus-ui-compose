package io.github.opalusui.opalus.ui.navigation

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.util.lerp
import androidx.compose.runtime.rememberUpdatedState

/** Relative to the frozen host layer, scaled around its centre. Coordinates are host pixels. */
data class HandoffPose(val offset: Offset = Offset.Zero, val scale: Float = 1f, val alpha: Float = 1f) {
    init { require(offset.x.isFinite() && offset.y.isFinite() && scale.isFinite() && scale >= 0f && alpha in 0f..1f) }
    internal fun interpolate(to: HandoffPose, t: Float) = HandoffPose(
        androidx.compose.ui.geometry.lerp(offset, to.offset, t), lerp(scale, to.scale, t), lerp(alpha, to.alpha, t)
    )
}

data class HandoffDrag(
    val key: Any, val phaseAtClaim: TransitionPhase, val pageProgress: Float,
    val hostSize: IntSize, val position: Offset, val displacement: Offset, val velocity: Velocity,
)

/** The application owns navigation. Called once on arrival, never on cancellation. */
class HandoffTarget(
    val pose: HandoffPose,
    val durationMillis: Int = 220,
    val inheritVelocity: Boolean = true,
    val onReached: (Any) -> Unit,
) {
    init { require(durationMillis >= 0) }
}

internal fun Modifier.handoffTransform(layer: LayerRecord<*>): Modifier = graphicsLayer {
    val pose = layer.handoff
    translationX = pose?.offset?.x ?: 0f
    translationY = pose?.offset?.y ?: 0f
    scaleX = pose?.scale ?: 1f
    scaleY = scaleX
    alpha = pose?.alpha ?: 1f
}

/** Install on the host before opalusSwipeBack. Return null to restore, or finish an already removed exit. */
fun Modifier.opalusTransitionHandoff(
    enabled: Boolean = true,
    claim: (HandoffDrag) -> Boolean,
    drag: (HandoffDrag) -> HandoffPose = { HandoffPose(it.displacement) },
    release: (HandoffDrag) -> HandoffTarget?,
): Modifier = composed {
    val input = LocalInput.current ?: return@composed this
    val accept = rememberUpdatedState(claim)
    val follow = rememberUpdatedState(drag)
    val finish = rememberUpdatedState(release)
    if (!enabled) return@composed this
    pointerInput(input) {
        awaitEachGesture {
            val down = awaitFirstDown(false, PointerEventPass.Main)
            if (down.isConsumed || down.id in input.excludedPointers || !input.isEnabled ||
                down.type == PointerType.Mouse && !currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
            val tracker = VelocityTracker()
            tracker.addPosition(down.uptimeMillis, down.position)
            val bounds = size
            var owner: LayerRecord<*>? = null
            var phase = TransitionPhase.Entered
            var target: HandoffTarget? = null
            var velocity = Velocity.Zero
            try {
                while (true) {
                    val change = awaitPointerEvent(PointerEventPass.Initial).changes.singleOrNull() ?: break
                    if (change.id != down.id || change.isConsumed || size != bounds) break
                    val delta = change.position - down.position
                    tracker.addPosition(change.uptimeMillis, change.position)
                    if (owner == null) {
                        if (!change.pressed) break
                        if (delta.getDistance() < viewConfiguration.touchSlop) continue
                        val top = input.movingLayer ?: break
                        phase = top.state.phase
                        if (!accept.value(HandoffDrag(top.entry.key, phase, top.state.progress,
                                bounds, change.position, delta, tracker.calculateVelocity()))) break
                        owner = input.claimHandoff() ?: break
                    }
                    val layer = owner
                    if (!input.isActive || !input.isTrackingLayer(layer) || layer.handoff == null) break
                    change.consume()
                    val sample = HandoffDrag(layer.entry.key, phase, layer.state.progress,
                        bounds, change.position, delta, tracker.calculateVelocity())
                    layer.handoff = follow.value(sample)
                    if (!change.pressed) {
                        velocity = sample.velocity
                        target = finish.value(sample)
                        break
                    }
                }
            } finally {
                owner?.let { input.releaseHandoff(it, target, velocity) }
            }
        }
    }
}
