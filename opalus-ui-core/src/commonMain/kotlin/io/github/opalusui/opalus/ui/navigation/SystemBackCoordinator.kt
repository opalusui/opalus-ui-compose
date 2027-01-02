package io.github.opalusui.opalus.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch

// Capture one owner per system gesture. A stack change must never apply the
// old gesture's progress or cancellation to the newly visible entry.
@Composable
internal fun <T : Any> ObserveSystemBack(
    layers: List<LayerRecord<T>>,
    topKey: LayerKey?,
    progress: Float?,
    input: BackInput,
    registry: OpalusTransitionSourceRegistry,
    durationScale: Float,
    onProgress: ((Float) -> Unit)?,
    hostState: OpalusTransitionHostState? = null,
) {
    val latest by rememberUpdatedState(progress)
    val scale by rememberUpdatedState(durationScale)
    val notify by rememberUpdatedState(onProgress)
    val scope = rememberCoroutineScope()
    val latestKey by rememberUpdatedState(topKey)
    LaunchedEffect(progress != null) {
        if (progress == null) {
            hostState?.clearRejectedSystemBack()
            return@LaunchedEffect
        }
        if (input.ownsGesture) return@LaunchedEffect
        // Check the visible top layer first (including an exiting top layer) against interruption rules.
        val visibleTop = layers.lastOrNull()
        if (visibleTop != null && !visibleTop.transition.interruption.allows(visibleTop.state)) {
            hostState?.markSystemBackRejected()
            return@LaunchedEffect
        }
        val layer = layers.lastOrNull { it.layerKey == topKey && !it.isExiting } ?: return@LaunchedEffect
        if (!layer.transition.interruption.allows(layer.state)) {
            hostState?.markSystemBackRejected()
            return@LaunchedEffect
        }
        hostState?.clearRejectedSystemBack()
        layer.animJob?.cancel()
        layer.isGestureSettling = false
        layer.systemDragging = true
        layer.isReversing = true
        layer.resetAnimationTiming()
        try {
            snapshotFlow { if (latestKey == topKey) latest else null }
            .takeWhile { it != null }
            .collect { value ->
                if (value != null && latestKey == topKey && !layer.isExiting) {
                    val fraction = value.coerceIn(0f, 1f)
                    val p = 1f - fraction
                    if (layer.transition.effect == OpalusPageTransition.Effect.IosZoom) {
                        layer.zoomFlightValue = p
                        layer.zoomFlightVelocity = 0f
                        layer.coveredRecede.snapTo(p)
                    } else if (layer.transition.supportsSourceMorph) {
                        layer.morphMove.snapTo(p)
                        layer.morphClip.snapTo(p)
                    }
                    layer.progress.snapTo(p)
                    notify?.invoke(fraction)
                }
            }
        } finally {
            layer.systemDragging = false
            // Only rebound if this layer is still the active top and was not popped/exiting.
            if (!layer.isExiting && latestKey == topKey && !input.isTrackingLayer(layer)) {
                layer.isGestureSettling = true
                layer.animJob = scope.launch {
                    val myJob = coroutineContext[Job]
                    try {
                        runEnterAnimation(layer, registry) { scale }
                        notify?.invoke(0f)
                    } finally {
                        if (layer.animJob === myJob || !input.isTrackingLayer(layer)) {
                            layer.isGestureSettling = false
                            if (!layer.isExiting) layer.isReversing = false
                        }
                    }
                }
            } else if (!input.isTrackingLayer(layer)) {
                layer.isGestureSettling = false
            }
        }
    }
}
