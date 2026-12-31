package io.github.opalusui.opalus.ui.navigation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import androidx.compose.runtime.compositionLocalOf

/**
 * The immediate layer above this entry in the nearest [OpalusTransitionHost], or null
 * when uncovered. Read properties in a draw lambda for frame-by-frame effects,
 * or use derivedStateOf for an enabled threshold. This does not forward input
 * through an overlapping hit target. Navigation actions should check stack ownership.
 */
val LocalOpalusAboveTransition = compositionLocalOf<OpalusAboveTransition?> { null }

/** Read-only, observable state of the covering entry, including its exit animation. */
@Stable
class OpalusAboveTransition internal constructor(private val layer: LayerRecord<*>) {
    /** Normalized page progress: 0 at the source, 1 when fully presented. */
    val progress: Float get() = layer.progress.value.coerceIn(0f, 1f)

    /** True after dismissal is committed, never for a cancellable drag alone. */
    val isExiting: Boolean get() = layer.isExiting

    val isDragging: Boolean get() = layer.isDragging || layer.systemDragging
    val isInteractive: Boolean get() = isDragging
    val key: Any get() = layer.entry.key
    val sourceBounds get() = layer.capturedAnchor?.boundsInHost
    val velocity: Float get() = if (transition.effect == OpalusPageTransition.Effect.IosZoom)
        layer.zoomFlightVelocity else layer.progress.velocity
    val gestureProgress: Float get() = when {
        layer.morphBack.value > 0f -> layer.morphBack.value.coerceIn(0f, 1f)
        isDragging || layer.isGestureSettling || isExiting -> 1f - progress
        else -> 0f
    }
    val phase: TransitionPhase get() = when {
        layer.zoomCardLanded -> TransitionPhase.Settling
        isDragging -> TransitionPhase.Dragging
        isExiting -> TransitionPhase.Exiting
        layer.isGestureSettling -> TransitionPhase.Cancelling
        isRunning -> TransitionPhase.Entering
        else -> TransitionPhase.Entered
    }

    /** Independent background motion, including the return after the Zoom card lands. */
    val coveredProgress: Float
        get() = when {
            layer.transition.effect != OpalusPageTransition.Effect.IosZoom -> progress
            layer.coveredGestureHeld -> layer.heldCoveredRecede.coerceIn(0f, 1f)
            else -> layer.coveredRecede.value.coerceIn(0f, 1f)
        }

    val transition: OpalusPageTransition get() = layer.transition

    /** Includes gesture rebound and exit cleanup even at progress endpoints. */
    val isRunning: Boolean get() = isExiting || isDragging || layer.isGestureSettling ||
        layer.isZoomPushing || layer.progress.isRunning || progress < 1f ||
        layer.morphMove.isRunning || layer.morphClip.isRunning || layer.morphBack.isRunning
}


typealias OpalusTransitionState = OpalusAboveTransition

enum class TransitionPhase { Entering, Entered, Dragging, Cancelling, Exiting, Settling }

/** The rendered stack includes outgoing entries until their final frame. */
@Stable
class OpalusNavigationState internal constructor(private val layers: List<LayerRecord<*>>) {
    val top get() = layers.lastOrNull()?.state
    val depth get() = layers.size
    val isRunning by derivedStateOf { layers.any { it.state.isRunning } }
    /** Shared by every page, including the outgoing page. Navigation gestures remain available. */
    val isInteractionBlocked: Boolean get() = isRunning
    operator fun get(index: Int) = layers.getOrNull(index)?.state
}

val LocalOpalusTransition = compositionLocalOf<OpalusTransitionState?> { null }
val LocalOpalusNavigationState = compositionLocalOf<OpalusNavigationState?> { null }
