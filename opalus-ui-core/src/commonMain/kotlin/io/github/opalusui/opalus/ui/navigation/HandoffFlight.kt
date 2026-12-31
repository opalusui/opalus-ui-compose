package io.github.opalusui.opalus.ui.navigation

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Velocity

/** Cubic Hermite path in host pixels. Initial derivative is velocity (px/s), final derivative is zero. */
fun handoffFrame(from: HandoffPose, to: HandoffPose, velocity: Velocity, durationMillis: Int, fraction: Float): HandoffPose {
    require(durationMillis >= 0 && fraction.isFinite())
    if (durationMillis == 0 || fraction >= 1f) return to
    if (fraction <= 0f) return from
    val t = fraction
    val base = from.interpolate(to, t * t * (3f - 2f * t))
    val carry = t * (1f - t) * (1f - t) * (durationMillis / 1000f)
    val v = Offset(velocity.x.takeIf { it.isFinite() } ?: 0f, velocity.y.takeIf { it.isFinite() } ?: 0f)
    return base.copy(offset = base.offset + v * carry)
}

/** Animate independently of a router. Cancel the caller's job to catch the layer again. */
suspend fun animateHandoff(
    from: HandoffPose, to: HandoffPose, velocity: Velocity, durationMillis: Int = 300,
    onFrame: (HandoffPose) -> Unit,
) {
    require(durationMillis >= 0)
    if (durationMillis == 0) return onFrame(to)
    animate(0f, 1f, animationSpec = tween(durationMillis, easing = LinearEasing)) { t, _ ->
        onFrame(handoffFrame(from, to, velocity, durationMillis, t))
    }
}

/** One live Compose subtree. Keep the owner above all hosts in the same composition.
 * Install exactly one Slot for each distinct host id. The selected slot must remain composed.
 */
@Stable
class OpalusMovableLayer<K : Any> internal constructor(initial: K, content: @Composable () -> Unit) {
    private val live = movableContentOf(content)
    var host by mutableStateOf(initial)
        private set

    fun moveTo(destination: K) { host = destination }

    @Composable
    fun Slot(id: K) {
        if (host == id) live()
    }
}

@Composable
fun <K : Any> rememberOpalusMovableLayer(initial: K, content: @Composable () -> Unit): OpalusMovableLayer<K> {
    val current = rememberUpdatedState(content)
    return remember { OpalusMovableLayer(initial) { current.value() } }
}
