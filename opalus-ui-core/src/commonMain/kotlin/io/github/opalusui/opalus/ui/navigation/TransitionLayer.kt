package io.github.opalusui.opalus.ui.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import kotlinx.coroutines.Job

internal data class LayerKey(val contentKey: Any, val occurrence: Int)

@Stable
internal class LayerRecord<T : Any>(
    val layerKey: LayerKey,
    initialEntry: OpalusTransitionEntry<T>,
    initialTransition: OpalusPageTransition,
    val sourceId: Any?,
    initialProgress: Float,
    initialRecede: Float,
) {
    var handoff by mutableStateOf<HandoffPose?>(null)
    var entry by mutableStateOf(initialEntry)
    var transition by mutableStateOf(initialTransition)
    val state = OpalusTransitionState(this)
    var systemDragging by mutableStateOf(false)
    val progress = Animatable(initialProgress)
    val coveredRecede = Animatable(initialRecede)

    // 3-track source-card morph channels (`CardLift` / `ContainerTransform`).
    val morphMove = Animatable(initialProgress)
    val morphClip = Animatable(initialProgress)
    val morphBack = Animatable(0f)
    var morphBackDy by mutableFloatStateOf(0f)

    // Unclamped Zoom flight value (allows negative landing overshoot past the source).
    var zoomFlightValue by mutableFloatStateOf(initialProgress)
    var zoomFlightVelocity by mutableFloatStateOf(0f)
    var isZoomPushing by mutableStateOf(false)
    var fallbackAlpha by mutableFloatStateOf(1f)
    var zoomGrab by mutableStateOf<ZoomGrab?>(null)
    var zoomCardLanded by mutableStateOf(false)
    var liveZoomFrame by mutableStateOf<OpalusZoomFrame?>(null)
    var zoomDeparture by mutableStateOf<OpalusZoomDeparture?>(null)
    var zoomCarry by mutableStateOf(Offset.Zero)
    var heldCoveredRecede by mutableFloatStateOf(initialRecede)
    var coveredGestureHeld by mutableStateOf(false)

    var isExiting by mutableStateOf(false)
    var isReplacedUnderlay by mutableStateOf(false)
    var replacedBy: LayerRecord<T>? = null
    var isReversing by mutableStateOf(false)
    var isDragging by mutableStateOf(false)
    var isGestureSettling by mutableStateOf(false)
    var isLanding by mutableStateOf(false)
    var landedFromGesture by mutableStateOf(false)
    var hiddenSourceId: Any? = null
    val zoomDestination = OpalusZoomDestinationController(sourceId)

    fun fallbackRect(host: Rect): Rect =
        entry.fallback?.rect(host)
            ?: zoomFallbackRectFor(host)

    fun activeSourceId(): Any? = zoomDestination.sourceId ?: sourceId

    // Per-segment timing telemetry (drives OpalusTransitionState timeProgress & interruption windows).
    var segmentStartProgress by mutableFloatStateOf(initialProgress)
    var segmentBaseDurationMillis by mutableFloatStateOf(0f)
    var segmentLogicalElapsedMillis by mutableFloatStateOf(0f)
    var segmentDurationScale by mutableFloatStateOf(1f)

    var capturedAnchor by mutableStateOf<OpalusSourceAnchor?>(null)
    var animJob: Job? = null
    var recedeJob: Job? = null

    fun beginAnimationTiming(
        startProgress: Float,
        baseDurationMillis: Float,
        durationScale: Float,
    ) {
        segmentStartProgress = startProgress.coerceIn(0f, 1f)
        segmentBaseDurationMillis = baseDurationMillis.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 0f
        segmentLogicalElapsedMillis = 0f
        segmentDurationScale = durationScale.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 1f
    }

    fun updateAnimationTiming(
        logicalElapsedMillis: Float,
        durationScale: Float,
    ) {
        segmentLogicalElapsedMillis = logicalElapsedMillis.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 0f
        segmentDurationScale = durationScale.takeIf { it.isFinite() }?.coerceAtLeast(0f) ?: 1f
    }

    fun finishAnimationTiming() {
        segmentLogicalElapsedMillis = segmentBaseDurationMillis
    }

    fun resetAnimationTiming() {
        segmentStartProgress = progress.value.coerceIn(0f, 1f)
        segmentBaseDurationMillis = 0f
        segmentLogicalElapsedMillis = 0f
    }

    fun resetZoomTransient() {
        isDragging = false
        liveZoomFrame = null
        zoomDeparture = null
        zoomGrab = null
        zoomCarry = Offset.Zero
        coveredGestureHeld = false
    }
}

internal fun Rect.scaleAround(pivot: Offset, scale: Float): Rect = Rect(
    left = pivot.x + (left - pivot.x) * scale,
    top = pivot.y + (top - pivot.y) * scale,
    right = pivot.x + (right - pivot.x) * scale,
    bottom = pivot.y + (bottom - pivot.y) * scale,
)

internal fun syncLayerHiddenSource(
    layer: LayerRecord<*>,
    sourceRegistry: OpalusTransitionSourceRegistry,
) {
    val targetId = if (layer.transition.shouldHideSource && !layer.zoomCardLanded && layer.capturedAnchor != null) {
        layer.activeSourceId()
    } else {
        null
    }
    if (layer.hiddenSourceId != targetId) {
        layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
        if (targetId != null) {
            sourceRegistry.markHidden(targetId)
        }
        layer.hiddenSourceId = targetId
    }
}

/** Keep the picked-up frame as the common point of both paths, including momentum carry. */
internal class ZoomGrab(
    val frame: OpalusZoomFrame,
    val progress: Float,
    val covered: Float,
    val alpha: Float,
    // The aligned page and the outer card follow different paths. Keep both at pickup.
    val alignedPage: Rect? = null,
) {
    fun pageAt(p: Float, source: Rect, alignment: Rect, host: Rect): Rect {
        val start = alignedPage ?: return zoomAlignedPageRect(p, source, alignment, host.size)
        if (p == progress) return start
        return if (p < progress) zoomAlignedPageRect(p / progress, source, alignment, host.size, from = start)
        else androidx.compose.ui.geometry.lerp(start, host, (p - progress) / (1f - progress))
    }

    fun interpolate(value: Float, start: Float): Float = when {
        value == progress -> start
        value < progress -> start * (value / progress)
        else -> start + (1f - start) * ((value - progress) / (1f - progress))
    }

    fun frameAt(p: Float, source: Rect, sourceCorner: Float, host: Rect, screenCorner: Float): OpalusZoomFrame {
        if (p == progress) return frame
        val closing = p < progress
        val fraction = if (closing) (progress - p) / progress else (p - progress) / (1f - progress)
        val result = zoomDepartureFrame(fraction, frame, if (closing) source else host,
            if (closing) sourceCorner else screenCorner, closing)
        return result.copy(sourceOpacity = if (closing) {
            frame.sourceOpacity + (1f - frame.sourceOpacity) * result.sourceOpacity
        } else frame.sourceOpacity * (1f - fraction))
    }
}
