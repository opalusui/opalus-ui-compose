package io.github.opalusui.opalus.ui.navigation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition

/**
 * The immediate layer above this entry in the nearest [OpalusTransitionHost], or null
 * when uncovered. Read properties in a draw lambda for frame-by-frame effects,
 * or use derivedStateOf for an enabled threshold. This does not forward input
 * through an overlapping hit target. Navigation actions should check stack ownership.
 */
val LocalOpalusAboveTransition = compositionLocalOf<OpalusTransitionState?> { null }

/** Read-only, observable state of a transition layer, including its exit animation and timing telemetry. */
@Stable
class OpalusTransitionState internal constructor(private val layer: LayerRecord<*>) {
    /** Normalized page progress: 0 at the source, 1 when fully presented. */
    val progress: Float get() = layer.progress.value.coerceIn(0f, 1f)

    /** True after dismissal is committed, never for a cancellable drag alone. */
    val isExiting: Boolean get() = layer.isExiting

    val isDragging: Boolean get() = layer.isDragging || layer.systemDragging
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

    /**
     * Phase-normalized visual progress in `0f..1f`:
     * - [TransitionPhase.Entering]: `0f -> 1f` (matches [progress]).
     * - [TransitionPhase.Exiting]: `0f -> 1f` (matches `1f - progress`; `0.8f..1f` is the final 20% of closing).
     * - [TransitionPhase.Cancelling]: `0f -> 1f` across the rebound from release point back to `1f`.
     * - [TransitionPhase.Dragging]: live [gestureProgress].
     * - [TransitionPhase.Entered] / [TransitionPhase.Settling]: `1f`.
     */
    val visualProgress: Float
        get() = when (phase) {
            TransitionPhase.Entering -> progress
            TransitionPhase.Exiting -> (1f - progress).coerceIn(0f, 1f)
            TransitionPhase.Cancelling -> {
                val start = layer.segmentStartProgress.coerceIn(0f, 1f)
                if (start >= 0.999f) 1f else ((progress - start) / (1f - start)).coerceIn(0f, 1f)
            }
            TransitionPhase.Dragging -> gestureProgress
            TransitionPhase.Entered, TransitionPhase.Settling -> 1f
        }

    /** Effective animation duration multiplier (`systemMotionScale * hostDurationScale`). */
    val durationScale: Float
        get() = layer.segmentDurationScale.coerceAtLeast(0f)

    /** Total expected duration in milliseconds for the active animation segment (scaled by [durationScale]). */
    val totalDurationMillis: Float
        get() = (layer.segmentBaseDurationMillis * durationScale).coerceAtLeast(0f)

    /**
     * Phase-normalized time progress in `0f..1f` for the active animation segment,
     * invariant under dynamic [durationScale] changes.
     */
    val timeProgress: Float
        get() = when (phase) {
            TransitionPhase.Entered, TransitionPhase.Settling -> 1f
            TransitionPhase.Dragging -> 0f
            TransitionPhase.Entering, TransitionPhase.Exiting, TransitionPhase.Cancelling -> {
                val base = layer.segmentBaseDurationMillis
                if (base <= 0f) 1f else (layer.segmentLogicalElapsedMillis / base).coerceIn(0f, 1f)
            }
        }

    /** Elapsed playback duration in milliseconds for the active animation segment (scaled by [durationScale]). */
    val elapsedDurationMillis: Float
        get() {
            val total = totalDurationMillis
            return (timeProgress * total).coerceIn(0f, total)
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

    /** Snapshot of the current phase, time metrics, and visual progress for interruption policies. */
    fun toInterruptionContext(): OpalusInterruptionContext = OpalusInterruptionContext(
        phase = phase,
        timeProgress = timeProgress,
        visualProgress = visualProgress,
        pageProgress = progress,
        elapsedDurationMillis = elapsedDurationMillis,
        totalDurationMillis = totalDurationMillis,
        durationScale = durationScale,
    )
}



enum class TransitionPhase { Entering, Entered, Dragging, Cancelling, Exiting, Settling }

/** The rendered stack includes outgoing entries until their final frame. */
@Stable
class OpalusNavigationState internal constructor(private val layers: List<LayerRecord<*>>) {
    val top get() = layers.lastOrNull()?.state
    val depth get() = layers.size
    val isRunning by derivedStateOf { layers.any { it.state.isRunning } }
    /** Shared by every page, including the outgoing page. Navigation gestures remain available. */
    val isInteractionBlocked: Boolean get() = isRunning
    /** Whether the top layer's current transition phase & progress allow gesture or system-back takeover. */
    val canInterruptTop: Boolean
        get() {
            val topLayer = layers.lastOrNull() ?: return true
            if (topLayer.systemDragging || topLayer.landedFromGesture || topLayer.zoomCardLanded) return false
            return topLayer.transition.interruption.allows(topLayer.state)
        }
    operator fun get(index: Int) = layers.getOrNull(index)?.state
}

val LocalOpalusTransition = compositionLocalOf<OpalusTransitionState?> { null }
val LocalOpalusNavigationState = compositionLocalOf<OpalusNavigationState?> { null }
