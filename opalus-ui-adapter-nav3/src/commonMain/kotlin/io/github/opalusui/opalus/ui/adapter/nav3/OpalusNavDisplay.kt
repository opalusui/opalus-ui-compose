package io.github.opalusui.opalus.ui.adapter.nav3

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.NavigationBackHandler
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.scene.rememberNavigationEventState
import androidx.navigation3.scene.rememberSceneState
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import io.github.opalusui.opalus.ui.animation.BackGestureRegion
import io.github.opalusui.opalus.ui.animation.OpalusMotionCurves
import io.github.opalusui.opalus.ui.animation.OpalusMotionSprings
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.animation.OpalusZoomTransitionOptions
import io.github.opalusui.opalus.ui.animation.SwipeDirection
import io.github.opalusui.opalus.ui.animation.opalusSmoothstep
import io.github.opalusui.opalus.ui.animation.opalusSpring
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Pure Navigation 3 transition spec builder backed by [OpalusPageTransition].
 *
 * Can be passed directly to vanilla `androidx.navigation3.ui.NavDisplay` or converted into
 * per-entry `metadata` via [metadata] / [OpalusNav3Metadata.transition].
 */
class OpalusNav3Transitions(
    val motion: OpalusPageTransition = OpalusPageTransitions.Push,
    val layout: LayoutDirection = LayoutDirection.Ltr,
) {
    val enter: AnimatedContentTransitionScope<*>.() -> ContentTransform = {
        motion.forward(layout)
    }
    val pop: AnimatedContentTransitionScope<*>.() -> ContentTransform = {
        motion.pop(layout)
    }
    val predictivePop: AnimatedContentTransitionScope<*>.(Int) -> ContentTransform = { swipeEdge ->
        val effectiveMotion = resolvePredictiveEdgeMotion(motion, swipeEdge)
        effectiveMotion.pop(layout, interactive = true)
    }

    fun metadata(): Map<String, Any> = metadata {
        put(NavDisplay.TransitionKey, enter)
        put(NavDisplay.PopTransitionKey, pop)
        put(NavDisplay.PredictivePopTransitionKey, predictivePop)
    } + (OpalusNav3Metadata.PageTransitionKey to motion)

    private companion object {
        fun resolvePredictiveEdgeMotion(
            base: OpalusPageTransition,
            swipeEdge: Int,
        ): OpalusPageTransition {
            val isHorizontal = base.direction == SwipeDirection.Left ||
                base.direction == SwipeDirection.Right ||
                base.direction == SwipeDirection.Start ||
                base.direction == SwipeDirection.End
            if (!isHorizontal) return base
            return when (swipeEdge) {
                NavigationEvent.EDGE_LEFT -> base.copy(direction = SwipeDirection.Right)
                NavigationEvent.EDGE_RIGHT -> base.copy(direction = SwipeDirection.Left)
                else -> base
            }
        }
    }
}

/**
 * Remembers an [OpalusNav3Transitions] instance automatically bound to [LocalLayoutDirection].
 */
@Composable
fun rememberOpalusNav3Transitions(
    transition: OpalusPageTransition = OpalusPageTransitions.Push,
): OpalusNav3Transitions {
    val layout = LocalLayoutDirection.current
    return remember(transition, layout) { OpalusNav3Transitions(transition, layout) }
}

/**
 * Helper for attaching per-entry Opalus transitions and matched transition sources to
 * Navigation 3 [NavEntry.metadata].
 *
 * Designed to mirror SwiftUI's `.navigationTransition(.zoom(sourceID:in:))` ergonomics.
 */
object OpalusNav3Metadata {
    internal const val PageTransitionKey = "io.github.opalusui.opalus.ui.adapter.nav3.pageTransition"
    internal const val SourceIdKey = "io.github.opalusui.opalus.ui.adapter.nav3.sourceId"

    private data class CacheKey(val transition: OpalusPageTransition, val layout: LayoutDirection)
    private val metadataCache = mutableMapOf<CacheKey, Map<String, Any>>()

    fun transition(
        transition: OpalusPageTransition,
        layout: LayoutDirection = LayoutDirection.Ltr,
    ): Map<String, Any> {
        val key = CacheKey(transition, layout)
        return metadataCache[key] ?: OpalusNav3Transitions(transition, layout).metadata().also {
            if (metadataCache.size > 64) metadataCache.clear()
            metadataCache[key] = it
        }
    }

    /** Associates a destination entry with a source card registered via [Modifier.opalusMatchedTransitionSource]. */
    fun source(sourceId: Any): Map<String, Any> = mapOf(SourceIdKey to sourceId)

    /** Configures an iOS 18+ interactive zoom transition linked to [sourceId]. */
    fun zoom(
        sourceId: Any,
        options: OpalusZoomTransitionOptions = OpalusZoomTransitionOptions(),
        layout: LayoutDirection = LayoutDirection.Ltr,
    ): Map<String, Any> = transition(
        OpalusPageTransitions.Zoom.copy(zoomOptions = options),
        layout,
    ) + source(sourceId)
}

/**
 * Lifecycle and threshold-crossing events emitted during an interactive back/dismiss gesture.
 *
 * Call [cancel] on any event to immediately abort the active gesture and smoothly rebound
 * the page back to rest (or veto dismissal inside [WillCommit]).
 */
sealed interface OpalusBackGestureEvent {
    /** Current interactive dismiss progress in `0f..1f`. */
    val progress: Float

    /** Immediately cancels the active gesture and smoothly rebounds the page back to rest. */
    fun cancel()

    /** Interactive back/dismiss gesture was claimed and tracking began. */
    class Started(
        override val progress: Float,
        private val cancelAction: () -> Unit,
    ) : OpalusBackGestureEvent {
        override fun cancel() = cancelAction()
    }

    /** Progress crossed from below the commit threshold to at/above it (ready to dismiss on release). */
    class ThresholdReached(
        override val progress: Float,
        private val cancelAction: () -> Unit,
    ) : OpalusBackGestureEvent {
        override fun cancel() = cancelAction()
    }

    /** Progress retreated back below the commit threshold (will rebound on release). */
    class ThresholdRetreated(
        override val progress: Float,
        private val cancelAction: () -> Unit,
    ) : OpalusBackGestureEvent {
        override fun cancel() = cancelAction()
    }

    /**
     * Emitted on release right before committing dismissal.
     * Calling [cancel] vetoes dismissal and smoothly rebounds the page instead.
     */
    class WillCommit(
        override val progress: Float,
        val velocityDpPerSecond: Float,
        private val cancelAction: () -> Unit,
    ) : OpalusBackGestureEvent {
        var vetoed: Boolean = false
            private set

        override fun cancel() {
            vetoed = true
            cancelAction()
        }
    }

    /** Emitted on release when the gesture is rebounding back (below threshold or cancelled). */
    class WillCancel(
        override val progress: Float,
        val velocityDpPerSecond: Float,
        private val cancelAction: () -> Unit,
    ) : OpalusBackGestureEvent {
        override fun cancel() = cancelAction()
    }
}

/**
 * Interactive back gesture bridge backed by [OpalusNavDisplay]'s motion compositor.
 * Call on the UI thread.
 */
interface OpalusBackGesture {
    val isActive: Boolean
    val isEnabled: Boolean
    val activeDirection: SwipeDirection
    /** Live interactive back-transition progress in `0f..1f` (`0f` when idle). */
    val progress: Float
    fun start(edge: Int = NavigationEvent.EDGE_NONE): Boolean
    fun progress(fraction: Float)
    fun commit()
    fun cancel()
}

internal data class LayerKey(val contentKey: Any, val occurrence: Int)

@Stable
internal class LayerRecord<T : Any>(
    val layerKey: LayerKey,
    initialEntry: NavEntry<T>,
    initialTransition: OpalusPageTransition,
    val sourceId: Any?,
    initialProgress: Float,
    initialRecede: Float,
) {
    var entry by mutableStateOf(initialEntry)
    var transition by mutableStateOf(initialTransition)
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
    var zoomCardLanded by mutableStateOf(false)
    var liveZoomFrame by mutableStateOf<OpalusZoomFrame?>(null)
    var zoomDeparture by mutableStateOf<OpalusZoomDeparture?>(null)
    var zoomCarry by mutableStateOf(Offset.Zero)
    var heldCoveredRecede by mutableFloatStateOf(initialRecede)
    var coveredGestureHeld by mutableStateOf(false)

    var isExiting by mutableStateOf(false)
    var isReversing by mutableStateOf(false)
    var isDragging by mutableStateOf(false)
    var isGestureSettling by mutableStateOf(false)
    var isLanding by mutableStateOf(false)
    var landedFromGesture by mutableStateOf(false)
    var hiddenSourceId: Any? = null
    val zoomDestination = OpalusZoomDestinationController(sourceId)

    fun activeSourceId(): Any? = zoomDestination.sourceId ?: sourceId

    var capturedAnchor by mutableStateOf<OpalusSourceAnchor?>(null)
    var animJob: Job? = null
    var recedeJob: Job? = null

    fun resetZoomTransient() {
        isDragging = false
        liveZoomFrame = null
        zoomDeparture = null
        zoomCarry = Offset.Zero
        coveredGestureHeld = false
    }
}

private class ScaledMotionDurationScale(
    private val multiplierProvider: () -> Float,
) : MotionDurationScale {
    override val scaleFactor: Float
        get() = multiplierProvider().coerceAtLeast(0f)
}

private fun Rect.scaleAround(pivot: Offset, scale: Float): Rect = Rect(
    left = pivot.x + (left - pivot.x) * scale,
    top = pivot.y + (top - pivot.y) * scale,
    right = pivot.x + (right - pivot.x) * scale,
    bottom = pivot.y + (bottom - pivot.y) * scale,
)

private fun syncLayerHiddenSource(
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

private fun zoomFrameForLayer(
    layer: LayerRecord<*>,
    t: Float,
    hostRect: Rect,
    screenCornerPx: Float,
    departure: OpalusZoomDeparture?,
    pushing: Boolean,
): OpalusZoomFrame {
    val anchor = layer.capturedAnchor
    return if (departure == null) {
        zoomFlightFrame(
            t = t,
            source = anchor?.boundsInHost ?: zoomFallbackRectFor(hostRect),
            screen = hostRect,
            sourceCornerPx = anchor?.cornerRadiusPx ?: screenCornerPx,
            screenCornerPx = screenCornerPx,
            pushing = pushing,
        )
    } else {
        zoomDepartureFrameAt(
            t = t,
            departure = departure,
            sourceRect = anchor?.boundsInHost,
            sourceCornerPx = anchor?.cornerRadiusPx,
            screen = hostRect,
            screenCornerPx = screenCornerPx,
        )
    }
}

internal class BackInput(
    private val dispatcher: NavigationEventDispatcher,
    private val currentKeys: () -> List<Any>,
    private val canStart: () -> Boolean,
    private val activeTransitionProvider: () -> OpalusPageTransition,
    private val topLayerProvider: () -> LayerRecord<*>?,
    private val sourceRegistry: OpalusTransitionSourceRegistry,
    private val scope: CoroutineScope,
    private val durationScaleProvider: () -> Float,
    private val onBackCommit: () -> Unit,
    private val onProgressChanged: (Float) -> Unit,
    private val onGestureEvent: (OpalusBackGestureEvent) -> Unit = {},
) : OpalusBackGesture {
    private val input = DirectNavigationEventInput()
    internal val excludedPointers = mutableSetOf<PointerId>()
    private var attached by mutableStateOf(false)
    private var startKeys: List<Any>? = null
    private var activeLayer by mutableStateOf<LayerRecord<*>?>(null)
    private var gestureProgress by mutableFloatStateOf(0f)
    private var settleJob: Job? = null
    private var isSettling by mutableStateOf(false)
    private var isZoomRebounding by mutableStateOf(false)
    private var activeZoomSession: OpalusZoomDismissSession? = null
    private var activeZoomHostRect: Rect = Rect.Zero
    private var activeZoomScreenCornerPx: Float = 0f

    internal val activeTransition: OpalusPageTransition
        get() = activeLayer?.transition ?: activeTransitionProvider()

    internal val activeEffect: OpalusPageTransition.Effect
        get() = activeTransition.effect

    override var isActive by mutableStateOf(false)
        private set

    override val activeDirection: SwipeDirection
        get() = activeTransition.direction

    override val progress: Float
        get() = if (isActive || isSettling) gestureProgress else 0f

    internal fun isTrackingLayer(layer: LayerRecord<*>): Boolean =
        activeLayer === layer && (isActive || isSettling)

    internal fun dispatchGestureEvent(event: OpalusBackGestureEvent) {
        onGestureEvent(event)
    }

    override val isEnabled: Boolean
        get() {
            if (!attached || !canStart() || isActive) return false
            if (!isSettling) return true
            val top = topLayerProvider() ?: return false
            return isZoomRebounding &&
                top.transition.effect == OpalusPageTransition.Effect.IosZoom &&
                !top.isExiting && !top.isLanding
        }

    internal fun activeZoomSessionOrNull(): OpalusZoomDismissSession? = activeZoomSession

    internal fun isZoomCardDragged(): Boolean = activeZoomSession?.isDragged == true

    internal fun topLayerHasSourceAnchor(): Boolean {
        val top = topLayerProvider() ?: return false
        return top.capturedAnchor != null &&
            (top.transition.effect == OpalusPageTransition.Effect.CardLift ||
                top.transition.effect == OpalusPageTransition.Effect.ContainerTransform)
    }

    internal fun updateCardMorphBack(fraction: Float, dyPx: Float) {
        if (!isActive || !fraction.isFinite()) return
        val layer = activeLayer ?: return cancel()
        if (!canStart() || !stackUnchanged()) return cancel()
        val clamped = fraction.coerceIn(0f, 1f)
        gestureProgress = clamped
        layer.morphBackDy = dyPx
        onProgressChanged(clamped)
        scope.launch {
            if (activeLayer === layer && isActive) {
                layer.morphBack.snapTo(clamped)
            }
        }
    }

    internal fun settleCardMorphBack(commit: Boolean) {
        val layer = activeLayer
        if (!isActive || layer == null) return
        if (!canStart() || !stackUnchanged()) {
            cancel()
            return
        }
        val scale = durationScaleProvider().coerceAtLeast(0f)
        isActive = false
        isSettling = true
        layer.isDragging = false
        layer.isGestureSettling = true
        startKeys = null

        settleJob?.cancel()
        settleJob = scope.launch {
            try {
                if (commit) {
                    layer.isExiting = true
                    layer.isReversing = true
                    if (scale <= 0f) {
                        layer.progress.snapTo(0f)
                        layer.morphMove.snapTo(0f)
                        layer.morphClip.snapTo(0f)
                        layer.morphBack.snapTo(0f)
                    } else {
                        runExitAnimation(layer, sourceRegistry) { durationScaleProvider() }
                    }
                    layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                    layer.hiddenSourceId = null
                    layer.landedFromGesture = true
                    gestureProgress = 0f
                    onProgressChanged(0f)
                    activeLayer = null
                    isSettling = false
                    layer.isGestureSettling = false
                    onBackCommit()
                } else {
                    if (scale <= 0f) {
                        layer.morphBack.snapTo(0f)
                    } else {
                        layer.morphBack.animateNavWallClock(
                            targetValue = 0f,
                            animationSpec = SourceMorphCancelSpring,
                            durationMultiplier = scale,
                        ) {
                            gestureProgress = value
                            onProgressChanged(value)
                        }
                    }
                    layer.morphBackDy = 0f
                    layer.isReversing = false
                    gestureProgress = 0f
                    onProgressChanged(0f)
                    activeLayer = null
                    isSettling = false
                    layer.isGestureSettling = false
                }
            } finally {
                layer.isGestureSettling = false
                if (activeLayer === layer) {
                    activeLayer = null
                    isSettling = false
                    gestureProgress = 0f
                    onProgressChanged(0f)
                }
            }
        }
        layer.animJob = settleJob
    }

    fun attach() {
        dispatcher.addInput(input)
        attached = true
    }

    fun detach() {
        activeZoomSession?.dispose()
        activeZoomSession = null
        settleJob?.cancel()
        settleJob = null
        isSettling = false
        isZoomRebounding = false
        cancel()
        excludedPointers.clear()
        attached = false
        dispatcher.removeInput(input)
    }

    private fun stackUnchanged(): Boolean {
        val captured = startKeys ?: return false
        return currentKeys() == captured
    }

    override fun start(edge: Int): Boolean {
        if (!isEnabled) return false
        val layer = topLayerProvider() ?: return false
        if (layer.isExiting || layer.isLanding) return false
        settleJob?.cancel()
        settleJob = null
        isSettling = false
        isZoomRebounding = false
        layer.animJob?.cancel()
        layer.isReversing = true
        layer.isDragging = true
        layer.activeSourceId()?.let { id ->
            sourceRegistry.resolveAnchor(id)?.let { layer.capturedAnchor = it }
        }
        syncLayerHiddenSource(layer, sourceRegistry)
        activeLayer = layer
        startKeys = currentKeys()
        gestureProgress = (1f - layer.progress.value).coerceIn(0f, 1f)
        isActive = true
        onProgressChanged(gestureProgress)
        return true
    }

    internal fun startZoomSession(
        gesture: OpalusZoomGesture,
        grabPoint: Offset,
        swipeRegion: BackGestureRegion,
        hostRect: Rect,
        screenCornerPx: Float,
    ): OpalusZoomDismissSession? {
        if (!isEnabled || activeZoomSession != null) return null
        val layer = topLayerProvider() ?: return null
        if (layer.transition.effect != OpalusPageTransition.Effect.IosZoom) return null
        if (layer.isExiting || layer.isLanding) return null

        settleJob?.cancel()
        settleJob = null
        layer.animJob?.cancel()

        val prevDeparture = layer.zoomDeparture
        val wasPushing = layer.isZoomPushing || isZoomRebounding
        val curT = layer.zoomFlightValue.coerceIn(0f, 1f)
        val curVel = layer.zoomFlightVelocity.toDouble()

        isSettling = false
        isZoomRebounding = false
        activeZoomHostRect = hostRect
        activeZoomScreenCornerPx = screenCornerPx

        if (curT >= 0.999f) {
            layer.activeSourceId()?.let { id ->
                sourceRegistry.resolveAnchor(id)?.let { layer.capturedAnchor = it }
            }
        }
        syncLayerHiddenSource(layer, sourceRegistry)

        val restingFrame = zoomFrameForLayer(
            layer = layer,
            t = curT,
            hostRect = hostRect,
            screenCornerPx = screenCornerPx,
            departure = prevDeparture,
            pushing = prevDeparture == null && wasPushing,
        )

        val flight = if (wasPushing && curT < 0.999f) {
            OpalusZoomFlight(
                spring = if (prevDeparture == null) OpalusSpringPresets.ZoomPush else OpalusSpringPresets.ZoomReturn,
                velocity = curVel,
                frameAt = { p ->
                    zoomFrameForLayer(
                        layer = layer,
                        t = p,
                        hostRect = hostRect,
                        screenCornerPx = screenCornerPx,
                        departure = prevDeparture,
                        pushing = prevDeparture == null,
                    )
                },
            )
        } else {
            null
        }

        layer.heldCoveredRecede = layer.coveredRecede.value
        layer.coveredGestureHeld = true
        layer.zoomDeparture = null
        layer.zoomCarry = Offset.Zero
        layer.isZoomPushing = false
        layer.isDragging = true
        layer.isReversing = true
        layer.liveZoomFrame = restingFrame

        activeLayer = layer
        startKeys = currentKeys()
        gestureProgress = (1f - curT).coerceIn(0f, 1f)
        isActive = true
        onProgressChanged(gestureProgress)

        val session = OpalusZoomDismissSession(
            physics = layer.transition.zoomOptions.dismissPhysics,
            initialGesture = gesture,
            backGestureRegion = swipeRegion,
            initialRestingFrame = restingFrame,
            initialRestingProgress = curT,
            screen = hostRect,
            sourceCornerPx = layer.capturedAnchor?.cornerRadiusPx,
            screenCornerPx = screenCornerPx,
            grabPoint = grabPoint,
            flight = flight,
            scope = scope,
            durationScaleProvider = durationScaleProvider,
            onPublish = { frame, p ->
                if (activeLayer === layer && isActive) {
                    layer.liveZoomFrame = frame
                    layer.zoomFlightValue = p
                    val frac = (1f - p).coerceIn(0f, 1f)
                    gestureProgress = frac
                    onProgressChanged(frac)
                    scope.launch {
                        if (activeLayer === layer && isActive) {
                            layer.progress.snapTo(p)
                        }
                    }
                }
            },
        )
        activeZoomSession = session
        return session
    }

    internal fun endZoomSession(
        velocityPx: Float,
        crossVelocityPx: Float = 0f,
        forceCancel: Boolean = false,
    ) {
        val session = activeZoomSession ?: return
        activeZoomSession = null
        val layer = activeLayer
        if (layer == null) {
            session.dispose()
            return
        }
        val result = session.end(
            velocityPx = velocityPx,
            crossVelocityPx = crossVelocityPx,
            isCurrent = canStart(),
            isActive = stackUnchanged(),
        )
        session.dispose()

        val departure = if (forceCancel && result.departure.toSource) {
            result.departure.copy(toSource = false)
        } else {
            result.departure
        }
        val shouldCommit = result.commit && !forceCancel
        val physics = session.physics
        val hostRect = activeZoomHostRect
        val scaleProvider = durationScaleProvider

        isActive = false
        startKeys = null
        layer.isDragging = false
        layer.liveZoomFrame = null
        layer.zoomDeparture = departure
        layer.zoomFlightValue = departure.progress
        layer.zoomCarry = Offset.Zero

        if (shouldCommit) {
            layer.isExiting = true
            layer.isReversing = true
            layer.isLanding = true
            layer.isGestureSettling = true
            layer.coveredGestureHeld = false
            isSettling = true
            isZoomRebounding = false

            val sourceRect = layer.capturedAnchor?.boundsInHost ?: zoomFallbackRectFor(hostRect)
            val remainingScale = (departure.frame.rect.width - sourceRect.width) / hostRect.width.coerceAtLeast(1f)
            val releaseSeed = physics.commitVelocityFor(result.rate, remainingScale)
            val landingSpring = OpalusSpringPresets.zoomLandingFor(physics, result.speed)
            val landingSim = OpalusSpringSimulation(
                params = landingSpring,
                start = departure.progress.toDouble(),
                end = 0.0,
                velocity = (-releaseSeed * departure.progress).toDouble(),
            )
            val released = departure.velocityPx
            val carryXSim = if (released.x != 0f) {
                OpalusSpringSimulation(
                    params = OpalusSpringPresets.ZoomLanding,
                    start = 0.0,
                    end = 0.0,
                    velocity = released.x.toDouble(),
                    distanceTolerance = 0.5,
                    velocityTolerance = 10.0,
                )
            } else null
            val carryYSim = if (released.y != 0f) {
                OpalusSpringSimulation(
                    params = OpalusSpringPresets.ZoomLanding,
                    start = 0.0,
                    end = 0.0,
                    velocity = released.y.toDouble(),
                    distanceTolerance = 0.5,
                    velocityTolerance = 10.0,
                )
            } else null
            val coveredSim = OpalusSpringSimulation(
                params = OpalusSpringPresets.ZoomCoveredReturn,
                start = layer.heldCoveredRecede.toDouble(),
                end = 0.0,
                velocity = 0.0,
            )

            settleJob?.cancel()
            var startNanos = -1L
            var lastElapsedSec = 0.0
            layer.recedeJob?.cancel()
            settleJob = scope.launch {
                try {
                    val scale = scaleProvider().coerceAtLeast(0f)
                    if (scale <= 0f) {
                        layer.zoomFlightValue = 0f
                        layer.zoomCarry = Offset.Zero
                        layer.progress.snapTo(0f)
                        layer.coveredRecede.snapTo(0f)
                        gestureProgress = 0f
                        onProgressChanged(0f)
                    } else {
                        while (true) {
                            var done = false
                            withFrameNanos { nanos ->
                                val s = scaleProvider().coerceAtLeast(0.01f).toDouble()
                                if (startNanos < 0L) startNanos = nanos
                                val t = (nanos - startNanos) / 1_000_000_000.0 / s
                                lastElapsedSec = t

                                val x = landingSim.x(t)
                                val dx = landingSim.dx(t)
                                layer.zoomFlightValue = min(x, 1.0).toFloat()
                                layer.zoomFlightVelocity = dx.toFloat()
                                layer.zoomCarry = Offset(
                                    x = carryXSim?.x(t)?.toFloat() ?: 0f,
                                    y = carryYSim?.x(t)?.toFloat() ?: 0f,
                                )
                                val frac = (1f - x.toFloat().coerceIn(0f, 1f))
                                gestureProgress = frac
                                onProgressChanged(frac)

                                done = landingSim.isDone(t) &&
                                    (carryXSim?.isDone(t) ?: true) &&
                                    (carryYSim?.isDone(t) ?: true)
                            }
                            layer.progress.snapTo(layer.zoomFlightValue.coerceIn(0f, 1f))
                            layer.coveredRecede.snapTo(coveredSim.x(lastElapsedSec).toFloat().coerceIn(0f, 1f))
                            if (done) break
                        }
                    }

                    // Card has arrived at the source: hide card & unhide source immediately.
                    layer.zoomCardLanded = true
                    layer.zoomCarry = Offset.Zero
                    layer.zoomFlightValue = 0f
                    layer.zoomFlightVelocity = 0f
                    layer.progress.snapTo(0f)
                    layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                    layer.hiddenSourceId = null
                    gestureProgress = 0f
                    onProgressChanged(0f)

                    // Continue covered page's independent critically-damped return if still running.
                    if (!coveredSim.isDone(lastElapsedSec)) {
                        layer.recedeJob = scope.launch {
                            while (true) {
                                var covDone = false
                                var covVal = 0f
                                withFrameNanos { nanos ->
                                    val s = scaleProvider().coerceAtLeast(0.01f).toDouble()
                                    val t = (nanos - startNanos) / 1_000_000_000.0 / s
                                    covVal = coveredSim.x(t).toFloat().coerceIn(0f, 1f)
                                    covDone = coveredSim.isDone(t)
                                }
                                layer.coveredRecede.snapTo(covVal)
                                if (covDone) break
                            }
                            layer.coveredRecede.snapTo(0f)
                        }
                    } else {
                        layer.coveredRecede.snapTo(0f)
                    }

                    layer.landedFromGesture = true
                    activeLayer = null
                    isSettling = false
                    layer.isGestureSettling = false
                    onBackCommit()
                } finally {
                    layer.isGestureSettling = false
                    if (activeLayer === layer) {
                        activeLayer = null
                        isSettling = false
                        gestureProgress = 0f
                        onProgressChanged(0f)
                    }
                }
            }
            layer.animJob = settleJob
        } else {
            // Cancelled dismissal: return on ZoomReturnSpring (ω=22, ζ=0.90) seeded with release rate.
            layer.isZoomPushing = true
            layer.isGestureSettling = true
            layer.coveredGestureHeld = false
            isSettling = true
            isZoomRebounding = true

            val seed = physics.commitVelocityFor(result.rate, remainingScale = 1f) * result.restingProgress
            val returnSim = OpalusSpringSimulation(
                params = OpalusSpringPresets.ZoomReturn,
                start = departure.progress.toDouble(),
                end = 1.0,
                velocity = seed.toDouble(),
            )
            val startRecede = layer.heldCoveredRecede
            val startProg = departure.progress

            settleJob?.cancel()
            var startNanos = -1L
            settleJob = scope.launch {
                try {
                    val scale = scaleProvider().coerceAtLeast(0f)
                    if (scale <= 0f) {
                        layer.zoomFlightValue = 1f
                        layer.zoomFlightVelocity = 0f
                        layer.progress.snapTo(1f)
                        layer.coveredRecede.snapTo(1f)
                    } else {
                        while (true) {
                            var done = false
                            var curVal = 1f
                            withFrameNanos { nanos ->
                                val s = scaleProvider().coerceAtLeast(0.01f).toDouble()
                                if (startNanos < 0L) startNanos = nanos
                                val t = (nanos - startNanos) / 1_000_000_000.0 / s
                                val x = returnSim.x(t)
                                val dx = returnSim.dx(t)
                                curVal = x.toFloat().coerceIn(0f, 1f)
                                layer.zoomFlightValue = curVal
                                layer.zoomFlightVelocity = dx.toFloat()
                                val frac = (1f - curVal).coerceIn(0f, 1f)
                                gestureProgress = frac
                                onProgressChanged(frac)
                                done = returnSim.isDone(t)
                            }
                            layer.progress.snapTo(curVal)
                            val u = if (startProg >= 1f) 1f else ((curVal - startProg) / (1f - startProg)).coerceIn(0f, 1f)
                            layer.coveredRecede.snapTo(lerp(startRecede, 1f, u))
                            if (done) break
                        }
                        layer.zoomFlightValue = 1f
                        layer.zoomFlightVelocity = 0f
                        layer.progress.snapTo(1f)
                        layer.coveredRecede.snapTo(1f)
                    }
                    layer.isZoomPushing = false
                    layer.isReversing = false
                    layer.isGestureSettling = false
                    layer.resetZoomTransient()
                    gestureProgress = 0f
                    onProgressChanged(0f)
                    activeLayer = null
                    isSettling = false
                    isZoomRebounding = false
                } finally {
                    layer.isGestureSettling = false
                    if (activeLayer === layer) {
                        layer.isZoomPushing = false
                        layer.isReversing = false
                        layer.resetZoomTransient()
                        activeLayer = null
                        isSettling = false
                        isZoomRebounding = false
                        gestureProgress = 0f
                        onProgressChanged(0f)
                    }
                }
            }
            layer.animJob = settleJob
        }
    }

    override fun progress(fraction: Float) {
        if (!isActive || !fraction.isFinite()) return
        val layer = activeLayer ?: return cancel()
        if (!canStart() || !stackUnchanged()) return cancel()
        val clamped = fraction.coerceIn(0f, 1f)
        gestureProgress = clamped
        onProgressChanged(clamped)
        scope.launch {
            if (activeLayer === layer && isActive) {
                layer.progress.snapTo((1f - clamped).coerceIn(0f, 1f))
            }
        }
    }

    internal fun settleCommit(progressVelocity: Float = 0f) {
        val layer = activeLayer
        if (!isActive || layer == null) return
        if (!canStart() || !stackUnchanged()) {
            cancel()
            return
        }
        val t = layer.transition
        val scale = durationScaleProvider().coerceAtLeast(0f)
        val startProgress = (1f - gestureProgress).coerceIn(0f, 1f)

        isActive = false
        isSettling = true
        layer.isDragging = false
        layer.isGestureSettling = true
        layer.isExiting = true
        layer.isReversing = true
        startKeys = null

        settleJob?.cancel()
        settleJob = scope.launch {
            try {
                if (scale <= 0f || t.durationMillis == 0) {
                    layer.progress.snapTo(0f)
                    gestureProgress = 1f
                    onProgressChanged(1f)
                } else if (t.effect == OpalusPageTransition.Effect.IosPush) {
                    val sim = OpalusSpringSimulation(
                        params = OpalusSpringPresets.PushRelease,
                        start = startProgress.toDouble(),
                        end = 0.0,
                        velocity = (-progressVelocity).toDouble(),
                    )
                    var startNanos = -1L
                    while (true) {
                        var done = false
                        var curVal = 0f
                        withFrameNanos { nanos ->
                            val s = durationScaleProvider().coerceAtLeast(0.01f).toDouble()
                            if (startNanos < 0L) startNanos = nanos
                            val elapsed = (nanos - startNanos) / 1_000_000_000.0 / s
                            val rawX = sim.x(elapsed)
                            curVal = rawX.toFloat().coerceIn(0f, 1f)
                            val frac = (1f - curVal).coerceIn(0f, 1f)
                            gestureProgress = frac
                            onProgressChanged(frac)
                            // Stop immediately once the page clears the trailing edge (no dead-wait tail).
                            done = rawX <= 0.001 || sim.isDone(elapsed)
                        }
                        layer.progress.snapTo(curVal)
                        if (done) break
                    }
                    layer.progress.snapTo(0f)
                } else {
                    val exitSpec = exitSpringFor(t)
                    val initVel = (-progressVelocity).coerceIn(-20f, 0f)
                    layer.progress.snapTo(startProgress)
                    layer.progress.animateNavWallClock(
                        targetValue = 0f,
                        animationSpec = exitSpec,
                        initialVelocity = initVel,
                        durationMultiplier = scale,
                    ) {
                        val frac = (1f - value).coerceIn(0f, 1f)
                        gestureProgress = frac
                        onProgressChanged(frac)
                    }
                    layer.progress.snapTo(0f)
                }
                layer.landedFromGesture = true
                gestureProgress = 0f
                onProgressChanged(0f)
                activeLayer = null
                isSettling = false
                layer.isGestureSettling = false
                onBackCommit()
            } finally {
                layer.isGestureSettling = false
                if (activeLayer === layer) {
                    activeLayer = null
                    isSettling = false
                    gestureProgress = 0f
                    onProgressChanged(0f)
                }
            }
        }
        layer.animJob = settleJob
    }

    internal fun settleCancel(progressVelocity: Float = 0f) {
        if (activeZoomSession != null) {
            endZoomSession(velocityPx = 0f, crossVelocityPx = 0f)
            return
        }
        val layer = activeLayer
        if (!isActive || layer == null) return
        val t = layer.transition
        val scale = durationScaleProvider().coerceAtLeast(0f)
        val startProgress = (1f - gestureProgress).coerceIn(0f, 1f)

        isActive = false
        isSettling = true
        layer.isDragging = false
        layer.isGestureSettling = true
        startKeys = null

        settleJob?.cancel()
        settleJob = scope.launch {
            try {
                if (scale <= 0f || t.durationMillis == 0) {
                    layer.progress.snapTo(1f)
                } else if (t.effect == OpalusPageTransition.Effect.IosPush) {
                    val sim = OpalusSpringSimulation(
                        params = OpalusSpringPresets.PushRelease,
                        start = startProgress.toDouble(),
                        end = 1.0,
                        velocity = (-progressVelocity).toDouble(),
                    )
                    var startNanos = -1L
                    while (true) {
                        var done = false
                        var curVal = 1f
                        withFrameNanos { nanos ->
                            val s = durationScaleProvider().coerceAtLeast(0.01f).toDouble()
                            if (startNanos < 0L) startNanos = nanos
                            val elapsed = (nanos - startNanos) / 1_000_000_000.0 / s
                            val rawX = sim.x(elapsed)
                            curVal = rawX.toFloat().coerceIn(0f, 1f)
                            val frac = (1f - curVal).coerceIn(0f, 1f)
                            gestureProgress = frac
                            onProgressChanged(frac)
                            done = (rawX >= 0.999 && abs(sim.dx(elapsed)) < 0.08) || sim.isDone(elapsed)
                        }
                        layer.progress.snapTo(curVal)
                        if (done) break
                    }
                    layer.progress.snapTo(1f)
                } else {
                    val enterSpec = enterSpringFor(t)
                    layer.progress.snapTo(startProgress)
                    layer.progress.animateNavWallClock(
                        targetValue = 1f,
                        animationSpec = enterSpec,
                        initialVelocity = (-progressVelocity).coerceIn(-20f, 20f),
                        durationMultiplier = scale,
                    ) {
                        val frac = (1f - value).coerceIn(0f, 1f)
                        gestureProgress = frac
                        onProgressChanged(frac)
                    }
                    layer.progress.snapTo(1f)
                }
                layer.isReversing = false
                layer.isGestureSettling = false
                gestureProgress = 0f
                onProgressChanged(0f)
                activeLayer = null
                isSettling = false
            } finally {
                layer.isGestureSettling = false
                if (activeLayer === layer) {
                    layer.isReversing = false
                    activeLayer = null
                    isSettling = false
                    gestureProgress = 0f
                    onProgressChanged(0f)
                }
            }
        }
        layer.animJob = settleJob
    }

    override fun commit() {
        if (!isActive) return
        val layer = activeLayer ?: return
        activeZoomSession?.dispose()
        activeZoomSession = null
        isActive = false
        startKeys = null
        gestureProgress = 0f
        onProgressChanged(0f)
        layer.landedFromGesture = true
        layer.resetZoomTransient()
        activeLayer = null
        onBackCommit()
    }

    override fun cancel() {
        activeZoomSession?.dispose()
        activeZoomSession = null
        if (!isActive) return
        val layer = activeLayer
        isActive = false
        startKeys = null
        gestureProgress = 0f
        onProgressChanged(0f)
        activeLayer = null
        if (layer != null) {
            layer.resetZoomTransient()
            layer.isReversing = false
            scope.launch { layer.progress.snapTo(1f) }
        }
    }
}

internal val LocalInput = staticCompositionLocalOf<BackInput?> { null }

@Stable
private class LayerScopedBackGesture(
    private val delegate: BackInput,
    private val layer: LayerRecord<*>,
) : OpalusBackGesture {
    override val isActive: Boolean
        get() = delegate.isActive && delegate.isTrackingLayer(layer)
    override val isEnabled: Boolean
        get() = delegate.isEnabled
    override val activeDirection: SwipeDirection
        get() = layer.transition.direction
    override val progress: Float
        get() = when {
            delegate.isTrackingLayer(layer) -> delegate.progress
            layer.isExiting -> (1f - layer.progress.value).coerceIn(0f, 1f)
            else -> 0f
        }

    override fun start(edge: Int): Boolean = delegate.start(edge)
    override fun progress(fraction: Float) = delegate.progress(fraction)
    override fun commit() = delegate.commit()
    override fun cancel() = delegate.cancel()
}
val LocalOpalusBackGesture = staticCompositionLocalOf<OpalusBackGesture> {
    error("LocalOpalusBackGesture must be used on OpalusNavDisplay(modifier = ...) or inside its content.")
}

/**
 * Navigation 3 display host powered by Opalus's multi-layer physics compositor.
 */
@Composable
fun <T : Any> OpalusNavDisplay(
    backStack: List<T>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    transition: OpalusPageTransition = OpalusPageTransitions.Push,
    gesturesEnabled: Boolean = true,
    durationScale: Float = 1f,
    onBackProgress: ((Float) -> Unit)? = null,
    onGestureEvent: ((OpalusBackGestureEvent) -> Unit)? = null,
    entryDecorators: List<NavEntryDecorator<T>> = listOf(rememberSaveableStateHolderNavEntryDecorator()),
    sceneStrategies: List<SceneStrategy<T>> = listOf(SinglePaneSceneStrategy()),
    entryProvider: (T) -> NavEntry<T>,
) {
    val owner = LocalNavigationEventDispatcherOwner.current ?: rememberNavigationEventDispatcherOwner(parent = null)
    val currentEntryProvider by rememberUpdatedState(entryProvider)
    val currentOnBack by rememberUpdatedState(onBack)
    val currentTransition by rememberUpdatedState(transition)
    val currentDurationScale by rememberUpdatedState(durationScale)
    val currentOnBackProgress by rememberUpdatedState(onBackProgress)
    val currentOnGestureEvent by rememberUpdatedState(onGestureEvent)
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()

    CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
        val entries = rememberDecoratedNavEntries(backStack, entryDecorators) { key ->
            currentEntryProvider(key)
        }
        val scenes = rememberSceneState(entries, sceneStrategies = sceneStrategies, onBack = onBack)
        val events = rememberNavigationEventState(scenes)
        NavigationBackHandler(scenes, events, onBackCompleted = onBack)

        val sourceRegistry = remember { OpalusTransitionSourceRegistry() }
        val layers = remember { mutableStateListOf<LayerRecord<T>>() }

        val incomingKeys = remember(entries.map { it.contentKey }) {
            val counts = mutableMapOf<Any, Int>()
            entries.map { entry ->
                val occ = counts[entry.contentKey] ?: 0
                counts[entry.contentKey] = occ + 1
                LayerKey(entry.contentKey, occ)
            }
        }

        val currentEntries by rememberUpdatedState(entries)

        SideEffect {
            val latestEntries = entries
            latestEntries.forEachIndexed { idx, entry ->
                val lk = incomingKeys.getOrNull(idx) ?: return@forEachIndexed
                val existing = layers.firstOrNull { it.layerKey == lk } ?: return@forEachIndexed
                existing.entry = entry
                val entryTrans = (entry.metadata[OpalusNav3Metadata.PageTransitionKey] as? OpalusPageTransition)
                    ?: currentTransition
                existing.transition = entryTrans
            }
        }

        LaunchedEffect(incomingKeys) {
            val latestEntries = currentEntries
            val targetSet = incomingKeys.toSet()

            if (layers.isEmpty() && latestEntries.isNotEmpty()) {
                latestEntries.forEachIndexed { idx, entry ->
                    val lk = incomingKeys[idx]
                    val entryTrans = (entry.metadata[OpalusNav3Metadata.PageTransitionKey] as? OpalusPageTransition)
                        ?: currentTransition
                    val srcId = entry.metadata[OpalusNav3Metadata.SourceIdKey]
                    layers.add(
                        LayerRecord(
                            layerKey = lk,
                            initialEntry = entry,
                            initialTransition = entryTrans,
                            sourceId = srcId,
                            initialProgress = 1f,
                            initialRecede = 1f,
                        )
                    )
                }
                return@LaunchedEffect
            }

            latestEntries.forEachIndexed { idx, entry ->
                val lk = incomingKeys[idx]
                val entryTrans = (entry.metadata[OpalusNav3Metadata.PageTransitionKey] as? OpalusPageTransition)
                    ?: currentTransition
                val srcId = entry.metadata[OpalusNav3Metadata.SourceIdKey]
                val existing = layers.firstOrNull { it.layerKey == lk }
                if (existing != null) {
                    existing.entry = entry
                    existing.transition = entryTrans
                    if (!existing.isDragging && !existing.isGestureSettling) {
                        if (existing.isExiting && !existing.zoomCardLanded) {
                            existing.isExiting = false
                            existing.isReversing = false
                            existing.isLanding = false
                            existing.animJob?.cancel()
                            existing.animJob = scope.launch {
                                runEnterAnimation(existing, sourceRegistry) { currentDurationScale }
                            }
                        } else if (
                            !existing.isExiting &&
                            existing.progress.value < 0.999f &&
                            existing.animJob?.isActive != true
                        ) {
                            existing.animJob = scope.launch {
                                runEnterAnimation(existing, sourceRegistry) { currentDurationScale }
                            }
                        }
                    }
                } else {
                    val anchor = srcId?.let { sourceRegistry.resolveAnchor(it) }
                    val record = LayerRecord(
                        layerKey = lk,
                        initialEntry = entry,
                        initialTransition = entryTrans,
                        sourceId = srcId,
                        initialProgress = 0f,
                        initialRecede = 0f,
                    ).apply {
                        capturedAnchor = anchor
                    }
                    if (srcId != null && anchor != null && entryTrans.shouldHideSource) {
                        sourceRegistry.markHidden(srcId)
                        record.hiddenSourceId = srcId
                    }
                    layers.add(record)
                    record.animJob = scope.launch {
                        runEnterAnimation(record, sourceRegistry) { currentDurationScale }
                    }
                }
            }

            val exitingList = layers.filter { it.layerKey !in targetSet && !it.isExiting }
            exitingList.forEach { layer ->
                layer.isExiting = true
                layer.isReversing = true
                layer.animJob?.cancel()
                if (layer.landedFromGesture || layer.progress.value <= 0.001f) {
                    layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                    layer.hiddenSourceId = null
                    scope.launch {
                        layer.recedeJob?.join()
                        layers.remove(layer)
                    }
                } else {
                    val activeSrcId = layer.activeSourceId()
                    activeSrcId?.let { id ->
                        sourceRegistry.resolveAnchor(id)?.let { layer.capturedAnchor = it }
                    }
                    syncLayerHiddenSource(layer, sourceRegistry)
                    layer.animJob = scope.launch {
                        runExitAnimation(layer, sourceRegistry) { currentDurationScale }
                        layer.recedeJob?.join()
                        layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                        layer.hiddenSourceId = null
                        if (layer.isExiting) {
                            layers.remove(layer)
                        }
                    }
                }
            }

            // Also clean up any landedFromGesture layers removed directly during interactive pop.
            val landedRemoved = layers.filter { it.layerKey !in targetSet && it.landedFromGesture && it.isExiting }
            landedRemoved.forEach { layer ->
                layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                layer.hiddenSourceId = null
                if (layer.recedeJob?.isActive == true) {
                    scope.launch {
                        layer.recedeJob?.join()
                        layers.remove(layer)
                    }
                } else {
                    layers.remove(layer)
                }
            }
        }

        DisposableEffect(sourceRegistry) {
            onDispose {
                layers.forEach { layer ->
                    layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                    layer.hiddenSourceId = null
                }
            }
        }

        val currentEnabled by rememberUpdatedState(gesturesEnabled && entries.size > 1)
        val topActiveLayerProvider: () -> LayerRecord<*>? = {
            layers.lastOrNull { !it.isExiting }
        }
        val activeEntryTransitionProvider: () -> OpalusPageTransition = {
            layers.lastOrNull { !it.isExiting }?.transition ?: currentTransition
        }

        val input = remember(owner, sourceRegistry, scope) {
            BackInput(
                dispatcher = owner.navigationEventDispatcher,
                currentKeys = { backStack.toList() },
                canStart = { currentEnabled },
                activeTransitionProvider = activeEntryTransitionProvider,
                topLayerProvider = topActiveLayerProvider,
                sourceRegistry = sourceRegistry,
                scope = scope,
                durationScaleProvider = { currentDurationScale },
                onBackCommit = { currentOnBack() },
                onProgressChanged = { currentOnBackProgress?.invoke(it) },
                onGestureEvent = { currentOnGestureEvent?.invoke(it) },
            )
        }
        DisposableEffect(input) {
            input.attach()
            onDispose { input.detach() }
        }
        SideEffect { if (!currentEnabled) input.cancel() }

        val extState = events.transitionState
        LaunchedEffect(extState) {
            if (!input.isActive) {
                val top = layers.lastOrNull { !it.isExiting } ?: return@LaunchedEffect
                when (extState) {
                    is NavigationEventTransitionState.InProgress -> {
                        val p = extState.latestEvent.progress.coerceIn(0f, 1f)
                        top.isReversing = true
                        top.progress.snapTo(1f - p)
                        currentOnBackProgress?.invoke(p)
                    }
                    is NavigationEventTransitionState.Idle -> {
                        if (top.isReversing && !top.isDragging && !top.isExiting && !top.isGestureSettling && top.progress.value < 0.999f) {
                            top.animJob?.cancel()
                            top.animJob = scope.launch {
                                val motionScale = ScaledMotionDurationScale { currentDurationScale }
                                withContext(motionScale) {
                                    top.progress.animateTo(1f, OpalusMotionSprings.PushRelease)
                                }
                                top.isReversing = false
                                currentOnBackProgress?.invoke(0f)
                            }
                        }
                    }
                }
            }
        }

        val density = LocalDensity.current
        val themeBg = MaterialTheme.colorScheme.background
        CompositionLocalProvider(
            LocalInput provides input,
            LocalOpalusBackGesture provides input,
            LocalOpalusSourceRegistry provides sourceRegistry,
        ) {
            BoxWithConstraints(
                modifier = modifier
                    .onGloballyPositioned { coords -> sourceRegistry.hostCoordinates = coords }
            ) {
                val hostWidthPx = with(density) { maxWidth.toPx().coerceAtLeast(1f) }
                val hostHeightPx = with(density) { maxHeight.toPx().coerceAtLeast(1f) }
                val hostRect = Rect(0f, 0f, hostWidthPx, hostHeightPx)
                val rtlSign = if (layoutDirection == LayoutDirection.Rtl) -1f else 1f

                // Sibling canvas backdrop so reading progress never invalidates child layers' draw cache.
                Spacer(
                    Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val top = layers.lastOrNull()
                            val anyTransitioning = layers.any {
                                it.isExiting || it.isDragging || it.progress.value < 0.999f || it.morphBack.value > 0.001f
                            }
                            if (anyTransitioning) {
                                drawRect(
                                    resolveNavCanvasColor(
                                        topTransition = top?.transition,
                                        topHasSource = top?.capturedAnchor != null,
                                        themeBackground = themeBg,
                                        isDark = isDark,
                                    )
                                )
                            }
                        }
                )

                // Keep the layer directly beneath the top opaque page warm in composition so
                // animations never incur a synchronous disposal hitch on the final frame or
                // an inflation hitch on frame 1 of swipe-back.
                val firstVisibleIndex by remember {
                    derivedStateOf {
                        var opaqueTop = 0
                        for (i in layers.lastIndex downTo 1) {
                            val candidate = layers[i]
                            if (!candidate.zoomCardLanded &&
                                candidate.progress.value >= 0.999f &&
                                !candidate.isDragging &&
                                !candidate.isExiting &&
                                !candidate.isGestureSettling &&
                                candidate.zoomDeparture == null &&
                                candidate.transition.effect != OpalusPageTransition.Effect.None
                            ) {
                                opaqueTop = i
                                break
                            }
                        }
                        (opaqueTop - 1).coerceAtLeast(0)
                    }
                }

                for (i in firstVisibleIndex until layers.size) {
                    val layer = layers[i]
                    val layerAbove = layers.getOrNull(i + 1)
                    key(layer.layerKey) {
                        OpalusRenderedLayer(
                            layer = layer,
                            layerAbove = layerAbove,
                            hostRect = hostRect,
                            isDark = isDark,
                            rtlSign = rtlSign,
                        )
                    }
                }
            }
        }
    }
}

private suspend fun <T : Any> runEnterAnimation(
    layer: LayerRecord<T>,
    sourceRegistry: OpalusTransitionSourceRegistry,
    durationScaleProvider: () -> Float,
) {
    val t = layer.transition
    val scale = durationScaleProvider().coerceAtLeast(0f)
    if (scale <= 0f || t.durationMillis == 0 || t.effect == OpalusPageTransition.Effect.None) {
        layer.zoomFlightValue = 1f
        layer.zoomFlightVelocity = 0f
        layer.progress.snapTo(1f)
        layer.morphMove.snapTo(1f)
        layer.morphClip.snapTo(1f)
        layer.morphBack.snapTo(0f)
        layer.coveredRecede.snapTo(1f)
        if (!t.shouldHideSource) {
            layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
            layer.hiddenSourceId = null
        }
        return
    }
    // Let a brand-new layer finish its initial composition & layout frame before starting the
    // animation clock so heavy first-frame composition never skips the opening 50–90% of motion.
    if (layer.progress.value <= 0.001f && layer.zoomFlightValue <= 0.001f) {
        withFrameNanos { }
    }
    if (t.effect == OpalusPageTransition.Effect.IosZoom) {
        val start = layer.zoomFlightValue.toDouble().coerceIn(0.0, 1.0)
        val sim = OpalusSpringSimulation(
            params = OpalusSpringPresets.ZoomPush,
            start = start,
            end = 1.0,
            velocity = layer.zoomFlightVelocity.toDouble(),
        )
        layer.isZoomPushing = true
        var lastNanos = -1L
        var elapsedSec = 0.0
        var frameIdx = 0
        try {
            while (true) {
                var done = false
                var curVal = 1f
                withFrameNanos { nanos ->
                    val s = durationScaleProvider().coerceAtLeast(0.01f).toDouble()
                    if (lastNanos >= 0L) {
                        val maxStep = if (frameIdx <= 2) 0.025 else 0.100
                        val dt = ((nanos - lastNanos) / 1_000_000_000.0).coerceIn(0.0, maxStep)
                        elapsedSec += dt / s
                    }
                    lastNanos = nanos
                    frameIdx++
                    val x = sim.x(elapsedSec)
                    val dx = sim.dx(elapsedSec)
                    curVal = x.toFloat().coerceIn(0f, 1f)
                    layer.zoomFlightValue = curVal
                    layer.zoomFlightVelocity = dx.toFloat()
                    done = sim.isDone(elapsedSec)
                }
                layer.progress.snapTo(curVal)
                if (!layer.coveredGestureHeld) {
                    layer.coveredRecede.snapTo(curVal)
                }
                if (done) break
            }
            layer.zoomFlightValue = 1f
            layer.zoomFlightVelocity = 0f
            layer.progress.snapTo(1f)
            if (!layer.coveredGestureHeld) {
                layer.coveredRecede.snapTo(1f)
            }
        } finally {
            layer.isZoomPushing = false
        }
        if (!layer.isExiting && !t.shouldHideSource) {
            layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
            layer.hiddenSourceId = null
        }
        return
    }

    // 3-track source-card morph open (`CardLift` / `ContainerTransform`)
    if (layer.capturedAnchor != null &&
        (t.effect == OpalusPageTransition.Effect.CardLift || t.effect == OpalusPageTransition.Effect.ContainerTransform)
    ) {
        val isMaterial = t.effect == OpalusPageTransition.Effect.ContainerTransform
        val scaleSpec = if (isMaterial) MaterialContainerMorphSpring else OpalusMotionSprings.Present
        val moveSpec = if (isMaterial) MaterialContainerMorphSpring else OpalusMotionSprings.Present
        val clipSpec = if (isMaterial) MaterialContainerMorphSpring else OpalusMotionSprings.Page
        coroutineScope {
            launch { layer.morphMove.animateNavWallClock(1f, moveSpec, durationMultiplier = scale) }
            launch { layer.morphClip.animateNavWallClock(1f, clipSpec, durationMultiplier = scale) }
            layer.progress.animateNavWallClock(1f, scaleSpec, durationMultiplier = scale)
        }
        if (!layer.isExiting && !t.shouldHideSource) {
            layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
            layer.hiddenSourceId = null
        }
        return
    }

    if (t.effect == OpalusPageTransition.Effect.IosPush) {
        layer.progress.animateNavWallClock(
            targetValue = 1f,
            animationSpec = tween(t.durationMillis, easing = OpalusMotionCurves.IosPush),
            durationMultiplier = scale,
        )
    } else {
        layer.progress.animateNavWallClock(
            targetValue = 1f,
            animationSpec = enterSpringFor(t),
            durationMultiplier = scale,
        )
    }
    if (!layer.isExiting && !t.shouldHideSource) {
        layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
        layer.hiddenSourceId = null
    }
}

private suspend fun <T : Any> runExitAnimation(
    layer: LayerRecord<T>,
    sourceRegistry: OpalusTransitionSourceRegistry,
    durationScaleProvider: () -> Float,
) {
    val t = layer.transition
    val scale = durationScaleProvider().coerceAtLeast(0f)
    if (scale <= 0f || t.durationMillis == 0 || t.effect == OpalusPageTransition.Effect.None) {
        layer.zoomFlightValue = 0f
        layer.zoomFlightVelocity = 0f
        layer.progress.snapTo(0f)
        layer.morphMove.snapTo(0f)
        layer.morphClip.snapTo(0f)
        layer.morphBack.snapTo(0f)
        layer.coveredRecede.snapTo(0f)
        return
    }
    if (t.effect == OpalusPageTransition.Effect.IosZoom) {
        val start = layer.zoomFlightValue.toDouble().coerceIn(0.0, 1.0)
        val startRecede = layer.coveredRecede.value.toDouble().coerceIn(0.0, 1.0)
        val cardSim = OpalusSpringSimulation(OpalusSpringPresets.ZoomPush, start, 0.0, 0.0)
        val covSim = OpalusSpringSimulation(OpalusSpringPresets.ZoomCoveredReturn, startRecede, 0.0, 0.0)
        var startNanos = -1L
        var cardDone = false
        while (true) {
            var covDone = false
            var curCard = 0f
            var curCov = 0f
            withFrameNanos { nanos ->
                val s = durationScaleProvider().coerceAtLeast(0.01f).toDouble()
                if (startNanos < 0L) startNanos = nanos
                val elapsed = (nanos - startNanos) / 1_000_000_000.0 / s
                if (!cardDone) {
                    curCard = cardSim.x(elapsed).toFloat().coerceIn(0f, 1f)
                    layer.zoomFlightValue = curCard
                    layer.zoomFlightVelocity = cardSim.dx(elapsed).toFloat()
                    if (cardSim.isDone(elapsed)) {
                        cardDone = true
                        layer.zoomCardLanded = true
                        layer.zoomFlightValue = 0f
                        layer.zoomFlightVelocity = 0f
                        layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                        layer.hiddenSourceId = null
                    }
                }
                curCov = covSim.x(elapsed).toFloat().coerceIn(0f, 1f)
                covDone = covSim.isDone(elapsed)
            }
            if (!cardDone) layer.progress.snapTo(curCard) else layer.progress.snapTo(0f)
            layer.coveredRecede.snapTo(curCov)
            if (cardDone && covDone) break
        }
        layer.zoomFlightValue = 0f
        layer.zoomFlightVelocity = 0f
        layer.progress.snapTo(0f)
        layer.coveredRecede.snapTo(0f)
        return
    }

    // 3-track source-card morph close (`CardLift` / `ContainerTransform`)
    if (layer.capturedAnchor != null &&
        (t.effect == OpalusPageTransition.Effect.CardLift || t.effect == OpalusPageTransition.Effect.ContainerTransform)
    ) {
        val isMaterial = t.effect == OpalusPageTransition.Effect.ContainerTransform
        val closeSpec = if (isMaterial) MaterialContainerMorphSpring else OpalusMotionSprings.Page
        coroutineScope {
            if (layer.morphBack.value != 0f) {
                launch { layer.morphBack.animateNavWallClock(0f, closeSpec, durationMultiplier = scale) }
            }
            launch { layer.morphMove.animateNavWallClock(0f, closeSpec, durationMultiplier = scale) }
            launch { layer.morphClip.animateNavWallClock(0f, closeSpec, durationMultiplier = scale) }
            layer.progress.animateNavWallClock(0f, closeSpec, durationMultiplier = scale)
        }
        return
    }

    if (t.effect == OpalusPageTransition.Effect.IosPush) {
        layer.progress.animateNavWallClock(
            targetValue = 0f,
            animationSpec = tween(t.durationMillis, easing = OpalusMotionCurves.IosPush),
            durationMultiplier = scale,
        )
    } else {
        layer.progress.animateNavWallClock(
            targetValue = 0f,
            animationSpec = exitSpringFor(t),
            durationMultiplier = scale,
        )
    }
}

@Composable
private fun OpalusZoomCardLayout(
    cardRect: Rect,
    hostSize: Size,
    rotationRad: Float,
    cornerRadiusPx: Float,
    atRest: Boolean,
    pictureRectInCard: Rect?,
    showSolidArt: Boolean,
    sourceOpacity: Float,
    pageRect: Rect?,
    pageOpacity: Float,
    flightContent: (@Composable () -> Unit)?,
    fallbackColor: Color,
    sourceSize: Size?,
    pageContent: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val hostW = hostSize.width.roundToInt().coerceAtLeast(1)
    val hostH = hostSize.height.roundToInt().coerceAtLeast(1)
    val cardW = if (atRest) hostW else cardRect.width.roundToInt().coerceAtLeast(1)
    val cardH = if (atRest) hostH else cardRect.height.roundToInt().coerceAtLeast(1)
    val cardLeft = if (atRest) 0f else cardRect.left
    val cardTop = if (atRest) 0f else cardRect.top
    val cornerDp = with(density) { cornerRadiusPx.coerceAtLeast(0f).toDp() }
    val shape = RoundedCornerShape(cornerDp)

    val pageScale = if (atRest) {
        1f
    } else if (pageRect != null && hostSize.width > 1f) {
        pageRect.width / hostSize.width
    } else {
        max(cardRect.width / hostSize.width.coerceAtLeast(1f), cardRect.height / hostSize.height.coerceAtLeast(1f))
    }
    val pageShiftX = if (atRest) {
        0f
    } else if (pageRect != null) {
        pageRect.left - cardRect.left
    } else {
        cardRect.width * 0.5f - hostSize.width * pageScale * 0.5f
    }
    val pageShiftY = if (atRest) {
        0f
    } else if (pageRect != null) {
        pageRect.top - cardRect.top
    } else {
        0f
    }

    val picRect = pictureRectInCard ?: Rect(0f, 0f, cardRect.width, cardRect.height)

    Layout(
        content = {
            // Child 0: Card container holding solidArtCopy, pageSlot, overlaySourceCopy
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        if (!atRest) {
                            translationX = cardLeft
                            translationY = cardTop
                            rotationZ = rotationRad * (180f / PI.toFloat())
                            clip = true
                            this.shape = shape
                        }
                    }
            ) {
                Layout(
                    content = {
                        // Slot 0: Solid art backing (under aligned fading page)
                        ZoomSourcePicture(
                            shown = showSolidArt,
                            opacity = 1f,
                            flightContent = flightContent,
                            fallbackColor = fallbackColor,
                            sourceSize = sourceSize,
                            targetSize = picRect.size,
                        )
                        // Slot 1: Full-size page scaled smoothly without reflow
                        Box(
                            modifier = Modifier.graphicsLayer {
                                if (!atRest) {
                                    transformOrigin = TransformOrigin(0f, 0f)
                                    scaleX = pageScale
                                    scaleY = pageScale
                                    translationX = pageShiftX
                                    translationY = pageShiftY
                                    alpha = pageOpacity
                                }
                            }
                        ) {
                            pageContent()
                        }
                        // Slot 2: Source picture overlay (cross-fades on push/pop/landing)
                        ZoomSourcePicture(
                            shown = sourceOpacity > 0.004f && !atRest,
                            opacity = sourceOpacity,
                            flightContent = flightContent,
                            fallbackColor = fallbackColor,
                            sourceSize = sourceSize,
                            targetSize = picRect.size,
                        )
                    }
                ) { measurables, _ ->
                    val picW = picRect.width.roundToInt().coerceAtLeast(1)
                    val picH = picRect.height.roundToInt().coerceAtLeast(1)
                    val solidPlaceable = measurables[0].measure(Constraints.fixed(picW, picH))
                    val pagePlaceable = measurables[1].measure(Constraints.fixed(hostW, hostH))
                    val overPlaceable = measurables[2].measure(Constraints.fixed(picW, picH))
                    layout(cardW, cardH) {
                        val px = picRect.left.roundToInt()
                        val py = picRect.top.roundToInt()
                        solidPlaceable.place(px, py)
                        pagePlaceable.place(0, 0)
                        overPlaceable.place(px, py)
                    }
                }
            }
        }
    ) { measurables, _ ->
        val cardPlaceable = measurables[0].measure(Constraints.fixed(cardW, cardH))
        layout(hostW, hostH) {
            cardPlaceable.place(0, 0)
        }
    }
}

@Composable
private fun ZoomSourcePicture(
    shown: Boolean,
    opacity: Float,
    flightContent: (@Composable () -> Unit)?,
    fallbackColor: Color,
    sourceSize: Size?,
    targetSize: Size,
) {
    if (!shown) {
        Box(Modifier)
        return
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = opacity
                clip = true
            }
    ) {
        if (flightContent != null && sourceSize != null && sourceSize.width > 1f && sourceSize.height > 1f) {
            val scale = max(targetSize.width / sourceSize.width, targetSize.height / sourceSize.height)
            val srcW = sourceSize.width.roundToInt().coerceAtLeast(1)
            val srcH = sourceSize.height.roundToInt().coerceAtLeast(1)
            val shiftX = (targetSize.width - sourceSize.width * scale) * 0.5f
            Layout(
                content = {
                    Box(
                        Modifier.graphicsLayer {
                            transformOrigin = TransformOrigin(0f, 0f)
                            scaleX = scale
                            scaleY = scale
                            translationX = shiftX
                        }
                    ) {
                        flightContent()
                    }
                }
            ) { measurables, _ ->
                val p = measurables[0].measure(Constraints.fixed(srcW, srcH))
                layout(targetSize.width.roundToInt().coerceAtLeast(1), targetSize.height.roundToInt().coerceAtLeast(1)) {
                    p.place(0, 0)
                }
            }
        } else if (fallbackColor != Color.Unspecified) {
            Box(Modifier.fillMaxSize().background(fallbackColor))
        }
    }
}

@Composable
private fun <T : Any> OpalusRenderedLayer(
    layer: LayerRecord<T>,
    layerAbove: LayerRecord<T>?,
    hostRect: Rect,
    isDark: Boolean,
    rtlSign: Float,
) {
    val density = LocalDensity.current
    val t = layer.transition
    val aboveT = layerAbove?.transition
    val widthPx = hostRect.width
    val heightPx = hostRect.height
    val isRtl = rtlSign < 0f
    val sourceAnchor = layer.capturedAnchor
    val destBg = MaterialTheme.colorScheme.background
    val sourceRegistry = LocalOpalusSourceRegistry.current
    val hostInput = LocalInput.current
    val hostBackGesture = LocalOpalusBackGesture.current
    val layerBackGesture = remember(hostInput, layer, hostBackGesture) {
        if (hostInput != null) LayerScopedBackGesture(hostInput, layer) else hostBackGesture
    }
    if (t.supportsSourceMorph && sourceRegistry != null) {
        val dynamicSrcId = layer.activeSourceId()
        val shouldHide = t.shouldHideSource && !layer.zoomCardLanded
        LaunchedEffect(dynamicSrcId, shouldHide, sourceAnchor != null) {
            syncLayerHiddenSource(layer, sourceRegistry)
        }
    }

    // ── Dedicated 1:1 iOS 18+ Zoom Transition Path ───────────────────────────
    if (t.effect == OpalusPageTransition.Effect.IosZoom) {
        if (layer.zoomCardLanded) return

        val screenCornerPx = with(density) { t.zoomOptions.displayCornerRadius.toPx() }
        val held = layer.liveZoomFrame
        val departure = layer.zoomDeparture
        val rawT = layer.zoomFlightValue
        val effectiveT = if (departure?.toSource == true) min(rawT, 1f) else rawT.coerceIn(0f, 1f)
        val atRest = held == null && !layer.isExiting && !layer.isLanding && departure == null && rawT >= 0.999f
        val carry = if (departure != null && !atRest) layer.zoomCarry else Offset.Zero

        // Re-query the live source anchor whenever the underlying container scrolls during flight
        // so the card always tracks the item's live position in its parent container.
        val liveSourceAnchor = if (!atRest && sourceRegistry != null) {
            val id = layer.activeSourceId()
            if (id != null) {
                sourceRegistry.positionVersion(id)
                sourceRegistry.resolveAnchor(id) ?: sourceAnchor
            } else sourceAnchor
        } else sourceAnchor

        // Project the resting source rect through the covered page's live scale so the landing
        // card is 100% pixel-coincident with the real source item when the source unhides.
        val selfRecede = if (layer.coveredGestureHeld) {
            layer.heldCoveredRecede.coerceIn(0f, 1f)
        } else {
            layer.coveredRecede.value.coerceIn(0f, 1f)
        }
        val covScale = zoomCoveredPageScale(selfRecede, t.zoomOptions.coveredPageScale)
        val rawSrcRect = liveSourceAnchor?.boundsInHost
        val srcRect = rawSrcRect?.scaleAround(hostRect.center, covScale)
        val srcCornerPx = liveSourceAnchor?.cornerRadiusPx?.times(covScale)
        val fallbackRect = zoomFallbackRectFor(hostRect)
        var frame = when {
            held != null -> held
            departure != null && !atRest -> {
                val onLine = zoomDepartureFrameAt(
                    t = effectiveT,
                    departure = departure,
                    sourceRect = srcRect,
                    sourceCornerPx = srcCornerPx,
                    screen = hostRect,
                    screenCornerPx = screenCornerPx,
                )
                if (carry == Offset.Zero) onLine
                else onLine.copy(rect = onLine.rect.translate(carry))
            }
            else -> zoomFlightFrame(
                t = effectiveT.coerceIn(0f, 1f),
                source = srcRect ?: fallbackRect,
                screen = hostRect,
                sourceCornerPx = srcCornerPx ?: screenCornerPx,
                screenCornerPx = screenCornerPx,
                pushing = !layer.isExiting,
            )
        }

        val alignment = if (srcRect != null) {
            layer.zoomDestination.alignmentRectInPage?.takeIf { it.width > 1f && it.height > 1f }
        } else null
        var pageRect: Rect? = null
        var pictureRectInCard: Rect? = null
        val hasSourceVisual = sourceAnchor?.flightContent != null ||
            (sourceAnchor != null && sourceAnchor.containerColor != Color.Unspecified)
        var pageOpacity = if (!atRest && hasSourceVisual) (1f - frame.sourceOpacity).coerceIn(0f, 1f) else 1f
        val landing = departure != null && departure.toSource
        val alignedActive = srcRect != null && alignment != null && held == null && !atRest && (departure == null || landing)
        if (alignedActive && srcRect != null && alignment != null) {
            val alignProgress = if (landing) {
                if (departure.progress <= 0f) 0f else min(1f, effectiveT / departure.progress)
            } else {
                effectiveT.coerceIn(0f, 1f)
            }
            val computedPage = zoomAlignedPageRect(
                t = alignProgress,
                source = srcRect,
                alignment = alignment,
                pageSize = hostRect.size,
                from = if (landing) departure.frame.rect else null,
                pushing = !layer.isExiting,
            ).translate(carry)
            pageRect = computedPage
            val shown = alignProgress.coerceIn(0f, 1f)
            pageOpacity = shown
            val picture = zoomAlignedPictureRect(
                pageRect = computedPage,
                alignment = alignment,
                pageSize = hostRect.size,
                sourceSize = srcRect.size,
            )
            val expandedRect = frame.rect.expandToInclude(picture)
            pictureRectInCard = picture.translate(-expandedRect.left, -expandedRect.top)
            frame = frame.copy(
                rect = expandedRect,
                sourceOpacity = zoomAlignedPictureOpacity(shown),
            )
        }

        // Covered dimming overlay (tracks drag 1:1)
        val dimAlpha = t.zoomOptions.dimmingColor.alpha * effectiveT.coerceIn(0f, 1f)
        if (dimAlpha > 0.001f && !atRest) {
            Box(Modifier.fillMaxSize().background(t.zoomOptions.dimmingColor.copy(alpha = dimAlpha)))
        }

        // Card shadow fading out cleanly over the last 10% of width
        val shadowFade = if (atRest) 0f else {
            if (srcRect == null || hostRect.width - srcRect.width <= 0f) {
                pageOpacity
            } else {
                ((frame.rect.width - srcRect.width) / (hostRect.width - srcRect.width) / ZOOM_SHADOW_FADE_WINDOW)
                    .coerceIn(0f, 1f) * pageOpacity
            }
        }
        if (shadowFade > 0.005f) {
            val shadowRect = frame.rect
            val shadowCorner = frame.cornerRadiusPx
            val shadowRotDeg = frame.rotationRad * (180f / PI.toFloat())
            val alpha = ZOOM_SHADOW_ALPHA * shadowFade
            Canvas(Modifier.fillMaxSize().graphicsLayer {
                if (abs(shadowRotDeg) > 0.01f) {
                    transformOrigin = TransformOrigin(
                        pivotFractionX = shadowRect.center.x / widthPx.coerceAtLeast(1f),
                        pivotFractionY = shadowRect.center.y / heightPx.coerceAtLeast(1f),
                    )
                    rotationZ = shadowRotDeg
                }
            }) {
                val offsetY = 4.dp.toPx()
                val layers = 4
                val maxPad = 24.dp.toPx()
                for (k in layers downTo 1) {
                    val frac = k / layers.toFloat()
                    val pad = maxPad * frac
                    val layerAlpha = alpha * (1f - frac * 0.65f) / layers * 1.4f
                    drawRoundRect(
                        color = Color.Black.copy(alpha = layerAlpha),
                        topLeft = Offset(shadowRect.left - pad, shadowRect.top + offsetY - pad * 0.7f),
                        size = Size(shadowRect.width + pad * 2f, shadowRect.height + pad * 1.7f),
                        cornerRadius = CornerRadius(shadowCorner + pad * 0.6f),
                    )
                }
            }
        }

        val outerAlpha = if (srcRect == null && held == null) effectiveT.coerceIn(0f, 1f) else 1f
        val zoomUnderBuf = remember { OpalusSlideTransformBuf() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (atRest && layerAbove != null && aboveT != null) {
                        val aboveCover = layerAbove.progress.value.coerceIn(0f, 1f)
                        val aboveRecede = if (aboveT.effect == OpalusPageTransition.Effect.IosZoom) {
                            if (layerAbove.coveredGestureHeld) layerAbove.heldCoveredRecede.coerceIn(0f, 1f)
                            else layerAbove.coveredRecede.value.coerceIn(0f, 1f)
                        } else aboveCover
                        val aboveOpaqueRest = !layerAbove.zoomCardLanded &&
                            aboveCover >= 0.999f &&
                            !layerAbove.isDragging &&
                            !layerAbove.isExiting &&
                            !layerAbove.isGestureSettling &&
                            layerAbove.zoomDeparture == null &&
                            aboveT.effect != OpalusPageTransition.Effect.None
                        if (aboveOpaqueRest) {
                            alpha = 0f
                            translationX = 0f
                            translationY = 0f
                            scaleX = 1f
                            scaleY = 1f
                            return@graphicsLayer
                        }
                        if (aboveT.effect == OpalusPageTransition.Effect.IosZoom) {
                            val s = zoomCoveredPageScale(aboveRecede, aboveT.zoomOptions.coveredPageScale)
                            scaleX = s
                            scaleY = s
                            translationX = 0f
                            translationY = 0f
                            alpha = 1f
                        } else if (aboveCover > 0.001f) {
                            computeUnderSlideTransform(
                                aboveTr = aboveT,
                                rawCover = aboveCover,
                                aboveReverse = layerAbove.isReversing,
                                size = hostRect.size,
                                isRtl = isRtl,
                                density = density,
                                out = zoomUnderBuf,
                            )
                            translationX = zoomUnderBuf.tx
                            translationY = zoomUnderBuf.ty
                            scaleX = zoomUnderBuf.scale
                            scaleY = zoomUnderBuf.scale
                            alpha = zoomUnderBuf.alpha
                        } else {
                            alpha = outerAlpha
                        }
                    } else {
                        alpha = outerAlpha
                    }
                }
                .onGloballyPositioned { layer.zoomDestination.pageCoordinates = it }
        ) {
            OpalusZoomCardLayout(
                cardRect = frame.rect,
                hostSize = hostRect.size,
                rotationRad = frame.rotationRad,
                cornerRadiusPx = frame.cornerRadiusPx,
                atRest = atRest,
                pictureRectInCard = pictureRectInCard,
                showSolidArt = alignedActive,
                sourceOpacity = frame.sourceOpacity,
                pageRect = pageRect,
                pageOpacity = pageOpacity,
                flightContent = sourceAnchor?.flightContent,
                fallbackColor = sourceAnchor?.containerColor ?: Color.Unspecified,
                sourceSize = rawSrcRect?.size,
                pageContent = {
                    CompositionLocalProvider(
                        LocalOpalusZoomDestination provides layer.zoomDestination,
                        LocalOpalusBackGesture provides layerBackGesture,
                    ) {
                        layer.entry.Content()
                    }
                },
            )
        }
        return
    }

    // ── 3-Track Source-Card Morph Path (`CardLift` / `ContainerTransform`) ───
    val hasCardMorphSource = (t.effect == OpalusPageTransition.Effect.CardLift ||
        t.effect == OpalusPageTransition.Effect.ContainerTransform) &&
        sourceAnchor != null
    val isCardMorphing = hasCardMorphSource &&
        (layer.progress.value.coerceIn(0f, 1f) < 0.999f ||
            layer.morphMove.value < 0.999f ||
            layer.morphClip.value < 0.999f ||
            layer.morphBack.value > 0.001f)
    if (isCardMorphing && sourceAnchor != null) {
        val liveCardAnchor = if (sourceRegistry != null) {
            val id = layer.activeSourceId()
            if (id != null) {
                sourceRegistry.positionVersion(id)
                sourceRegistry.resolveAnchor(id) ?: sourceAnchor
            } else sourceAnchor
        } else sourceAnchor
        val frame = computeCardMorphFrame(
            sourceRect = liveCardAnchor.boundsInHost,
            sourceCornerPx = liveCardAnchor.cornerRadiusPx,
            hostSize = hostRect.size,
            moveP = layer.morphMove.value,
            scaleP = layer.progress.value,
            clipP = layer.morphClip.value,
            backP = layer.morphBack.value,
            backDy = layer.morphBackDy,
            isRtl = isRtl,
        )
        val scrimScale = if (t.effect == OpalusPageTransition.Effect.ContainerTransform) 0.35f else 0.38f
        val baseScrimAlpha = if (isDark) 0.60f else 0.36f
        val scrimAlpha = baseScrimAlpha * scrimScale * frame.scrimDim
        if (scrimAlpha > 0.001f) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = scrimAlpha)))
        }
        val cornerDp = with(density) { frame.cornerRadiusPx.coerceAtLeast(0f).toDp() }
        val shape = RoundedCornerShape(cornerDp)
        val hostW = hostRect.width.roundToInt().coerceAtLeast(1)
        val hostH = hostRect.height.roundToInt().coerceAtLeast(1)
        val cardW = frame.rect.width.roundToInt().coerceAtLeast(1)
        val cardH = frame.rect.height.roundToInt().coerceAtLeast(1)
        val cardLeft = frame.rect.left.roundToInt()
        val cardTop = frame.rect.top.roundToInt()
        val pageScale = (frame.rect.width / hostRect.width.coerceAtLeast(1f)).coerceAtLeast(1e-3f)
        val srcW = sourceAnchor.boundsInHost.width.roundToInt().coerceAtLeast(1)
        val srcH = sourceAnchor.boundsInHost.height.roundToInt().coerceAtLeast(1)
        val cardScale = (frame.rect.width / sourceAnchor.boundsInHost.width.coerceAtLeast(1f)).coerceAtLeast(1e-3f)
        val srcSolid = if (sourceAnchor.containerColor != Color.Unspecified && sourceAnchor.containerColor.alpha > 0f) {
            sourceAnchor.containerColor
        } else {
            destBg
        }

        Layout(
            content = {
                Box(
                    Modifier
                        .graphicsLayer {
                            compositingStrategy = CompositingStrategy.Offscreen
                            clip = true
                            this.shape = shape
                        }
                        .background(destBg)
                ) {
                    Layout(
                        content = {
                            // Slot 0: Destination page scaled uniformly from top-left (zero reflow)
                            Box(
                                Modifier.graphicsLayer {
                                    transformOrigin = TransformOrigin(0f, 0f)
                                    scaleX = pageScale
                                    scaleY = pageScale
                                    alpha = if (frame.pageAlpha > 0.001f) 1f else 0f
                                }
                            ) {
                                CompositionLocalProvider(LocalOpalusBackGesture provides layerBackGesture) {
                                    layer.entry.Content()
                                }
                            }
                            // Slot 1: Opaque cover veil preventing double-transparency
                            val coverAlpha = (1f - frame.pageAlpha).coerceIn(0f, 1f)
                            Box(
                                Modifier.fillMaxSize().graphicsLayer {
                                    alpha = coverAlpha
                                }.background(srcSolid)
                            )
                            // Slot 2: Source card snapshot scaled uniformly from top-left
                            if (sourceAnchor.flightContent != null && frame.sourceAlpha > 0.004f) {
                                Box(
                                    Modifier.graphicsLayer {
                                        transformOrigin = TransformOrigin(0f, 0f)
                                        scaleX = cardScale
                                        scaleY = cardScale
                                        alpha = frame.sourceAlpha
                                    }
                                ) {
                                    sourceAnchor.flightContent.invoke()
                                }
                            } else {
                                Box(Modifier)
                            }
                        }
                    ) { measurables, _ ->
                        val pageP = measurables[0].measure(Constraints.fixed(hostW, hostH))
                        val veilP = measurables[1].measure(Constraints.fixed(cardW, cardH))
                        val srcP = measurables[2].measure(Constraints.fixed(srcW, srcH))
                        layout(cardW, cardH) {
                            pageP.place(0, 0)
                            veilP.place(0, 0)
                            srcP.place(0, 0)
                        }
                    }
                }
            }
        ) { measurables, _ ->
            val cardP = measurables[0].measure(Constraints.fixed(cardW, cardH))
            layout(hostW, hostH) {
                cardP.place(cardLeft, cardTop)
            }
        }
        return
    }

    // ── Standard full-screen layer rendering (zero per-frame recomposition) ──
    val underBuf = remember { OpalusSlideTransformBuf() }
    val overBuf = remember { OpalusSlideTransformBuf() }
    val isDesktopVertical = t.effect == OpalusPageTransition.Effect.DesktopVertical ||
        aboveT?.effect == OpalusPageTransition.Effect.DesktopVertical
    val desktopShiftPx = with(density) { OPALUS_DESKTOP_VERTICAL_SHIFT.toPx() }
    val pushShadowWidthPx = with(density) { 18.dp.toPx() }
    val pushShadowOffsetPx = with(density) { 6.dp.toPx() }

    val pushShadowBrushLtr = remember {
        Brush.horizontalGradient(
            0f to Color.Transparent,
            0.35f to Color.Black.copy(alpha = 0.006f),
            0.70f to Color.Black.copy(alpha = 0.017f),
            1f to Color.Black.copy(alpha = 0.030f),
        )
    }
    val pushShadowBrushRtl = remember {
        Brush.horizontalGradient(
            0f to Color.Black.copy(alpha = 0.030f),
            0.30f to Color.Black.copy(alpha = 0.017f),
            0.65f to Color.Black.copy(alpha = 0.006f),
            1f to Color.Transparent,
        )
    }

    // Sibling iOS Push leading-edge shadow (zero children -> never invalidates page draw cache).
    if (t.effect == OpalusPageTransition.Effect.IosPush) {
        Spacer(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    val curP = layer.progress.value.coerceIn(0f, 1f)
                    if (curP < 0.999f) {
                        val pushTx = rtlSign * widthPx * (1f - curP)
                        if (rtlSign > 0f) {
                            drawRect(
                                brush = pushShadowBrushLtr,
                                topLeft = Offset(pushTx - pushShadowWidthPx - pushShadowOffsetPx * 0.2f, 0f),
                                size = Size(pushShadowWidthPx + pushShadowOffsetPx * 0.2f, size.height),
                            )
                        } else {
                            val leftEdge = size.width + pushTx
                            drawRect(
                                brush = pushShadowBrushRtl,
                                topLeft = Offset(leftEdge, 0f),
                                size = Size(pushShadowWidthPx + pushShadowOffsetPx * 0.2f, size.height),
                            )
                        }
                    }
                }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val curP = layer.progress.value.coerceIn(0f, 1f)
                val cover = layerAbove?.progress?.value?.coerceIn(0f, 1f) ?: 0f
                val aboveOpaqueRest = layerAbove != null &&
                    !layerAbove.zoomCardLanded &&
                    cover >= 0.999f &&
                    !layerAbove.isDragging &&
                    !layerAbove.isExiting &&
                    !layerAbove.isGestureSettling &&
                    layerAbove.zoomDeparture == null &&
                    aboveT?.effect != OpalusPageTransition.Effect.None
                if (aboveOpaqueRest) {
                    alpha = 0f
                    translationX = 0f
                    translationY = 0f
                    scaleX = 1f
                    scaleY = 1f
                    clip = false
                    shape = RectangleShape
                    renderEffect = null
                    compositingStrategy = CompositingStrategy.Auto
                    return@graphicsLayer
                }

                val coverRecede = if (aboveT?.effect == OpalusPageTransition.Effect.IosZoom && layerAbove != null) {
                    if (layerAbove.coveredGestureHeld) layerAbove.heldCoveredRecede.coerceIn(0f, 1f)
                    else layerAbove.coveredRecede.value.coerceIn(0f, 1f)
                } else {
                    cover
                }

                if (layerAbove != null && (cover > 0.001f || coverRecede > 0.001f) && aboveT != null) {
                    if (aboveT.effect == OpalusPageTransition.Effect.IosZoom) {
                        underBuf.reset()
                        underBuf.scale = zoomCoveredPageScale(coverRecede, aboveT.zoomOptions.coveredPageScale)
                        underBuf.blurPx = if (aboveT.zoomOptions.dimmingBlurRadius > 0.dp) {
                            with(density) { (aboveT.zoomOptions.dimmingBlurRadius * coverRecede).toPx() }
                        } else 0f
                    } else {
                        computeUnderSlideTransform(
                            aboveTr = aboveT,
                            rawCover = cover,
                            aboveReverse = layerAbove.isReversing,
                            size = hostRect.size,
                            isRtl = isRtl,
                            density = density,
                            out = underBuf,
                        )
                    }
                } else {
                    underBuf.reset()
                }

                if (curP < 0.999f) {
                    computeOverSlideTransform(
                        selfTr = t,
                        rawProgress = curP,
                        selfReverse = layer.isReversing,
                        size = hostRect.size,
                        isRtl = isRtl,
                        density = density,
                        out = overBuf,
                    )
                } else {
                    overBuf.reset()
                }

                val activeBlurEffect = opalusPageClampBlur(max(underBuf.blurPx, overBuf.blurPx))
                val cornerShape = when {
                    overBuf.hasRoundedCorners -> RoundedCornerShape(
                        topStart = overBuf.tl,
                        topEnd = overBuf.tr,
                        bottomEnd = overBuf.br,
                        bottomStart = overBuf.bl,
                    )
                    underBuf.hasRoundedCorners -> RoundedCornerShape(
                        topStart = underBuf.tl,
                        topEnd = underBuf.tr,
                        bottomEnd = underBuf.br,
                        bottomStart = underBuf.bl,
                    )
                    else -> null
                }

                val finalAlpha = (underBuf.alpha * overBuf.alpha).coerceIn(0f, 1f)
                val finalOrigin = when {
                    curP < 0.999f && overBuf.origin != TransformOrigin.Center -> overBuf.origin
                    layerAbove != null && underBuf.origin != TransformOrigin.Center -> underBuf.origin
                    else -> TransformOrigin.Center
                }
                val needOffscreen = (finalAlpha > 0.001f && finalAlpha < 0.999f) || activeBlurEffect != null

                translationX = underBuf.tx + overBuf.tx
                translationY = underBuf.ty + overBuf.ty
                val s = underBuf.scale * overBuf.scale
                scaleX = s
                scaleY = s
                transformOrigin = finalOrigin
                alpha = finalAlpha
                compositingStrategy = if (needOffscreen) CompositingStrategy.Offscreen else CompositingStrategy.Auto
                if (cornerShape != null) {
                    clip = true
                    shape = cornerShape
                } else {
                    clip = false
                    shape = RectangleShape
                }
                renderEffect = activeBlurEffect
            }
            .onGloballyPositioned { layer.zoomDestination.pageCoordinates = it }
    ) {
        CompositionLocalProvider(
            LocalOpalusZoomDestination provides layer.zoomDestination,
            LocalOpalusBackGesture provides layerBackGesture,
        ) {
            if (t.effect == OpalusPageTransition.Effect.MaterialFade) {
                Box(Modifier.fillMaxSize().background(destBg)) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val curP = layer.progress.value.coerceIn(0f, 1f)
                                if (curP < 0.999f) {
                                    val cAlpha = ((curP - 0.32f) / 0.43f).coerceIn(0f, 1f)
                                    val scalePhase = ((curP - 0.24f) / 0.76f).coerceIn(0f, 1f)
                                    val easedScale = 1f - (1f - scalePhase) * (1f - scalePhase)
                                    val cScale = lerp(0.80f, 1f, easedScale)
                                    compositingStrategy = if (cAlpha in 0.001f..0.999f) CompositingStrategy.Offscreen else CompositingStrategy.Auto
                                    alpha = cAlpha
                                    scaleX = cScale
                                    scaleY = cScale
                                } else {
                                    compositingStrategy = CompositingStrategy.Auto
                                    alpha = 1f
                                    scaleX = 1f
                                    scaleY = 1f
                                }
                            }
                    ) {
                        layer.entry.Content()
                    }
                }
            } else if (isDesktopVertical) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val curP = layer.progress.value.coerceIn(0f, 1f)
                            val cover = layerAbove?.progress?.value?.coerceIn(0f, 1f) ?: 0f
                            val fgY = if (t.effect == OpalusPageTransition.Effect.DesktopVertical && curP < 0.999f) {
                                -desktopShiftPx * topSequentialShift(curP, layer.isReversing)
                            } else 0f
                            val bgY = if (aboveT?.effect == OpalusPageTransition.Effect.DesktopVertical && layerAbove != null && cover > 0.001f) {
                                desktopShiftPx * underSequentialShift(cover, layerAbove.isReversing)
                            } else 0f
                            translationY = fgY + bgY
                        }
                ) {
                    layer.entry.Content()
                }
            } else {
                layer.entry.Content()
            }
        }
        // Sibling covered-page scrim overlay (zero children -> never invalidates page content draw cache).
        if (layerAbove != null) {
            Spacer(
                Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val cover = layerAbove.progress.value.coerceIn(0f, 1f)
                        val bgScrimAlpha = when {
                            cover <= 0.001f -> 0f
                            aboveT?.effect == OpalusPageTransition.Effect.IosPush -> ZOOM_PUSH_COVERED_DIM * cover
                            aboveT?.effect == OpalusPageTransition.Effect.DepthPush ||
                            aboveT?.effect == OpalusPageTransition.Effect.BottomPush ->
                                (if (isDark) aboveT.scrimAlphaDark else aboveT.scrimAlphaLight) * cover
                            aboveT?.effect == OpalusPageTransition.Effect.CardLift && layerAbove.capturedAnchor == null ->
                                (if (isDark) 0.40f else 0.18f) * cover
                            else -> 0f
                        }
                        if (bgScrimAlpha > 0.001f) {
                            drawRect(Color.Black.copy(alpha = bgScrimAlpha))
                        }
                    }
            )
        }
    }
}
