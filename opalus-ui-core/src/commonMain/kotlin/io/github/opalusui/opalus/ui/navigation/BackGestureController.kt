package io.github.opalusui.opalus.ui.navigation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.util.lerp
import io.github.opalusui.opalus.ui.animation.BackGestureRegion
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.OpalusScrollHandoff
import io.github.opalusui.opalus.ui.animation.SwipeDirection
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private fun zoomFrameForLayer(
    layer: LayerRecord<*>,
    t: Float,
    hostRect: Rect,
    screenCornerPx: Float,
    departure: OpalusZoomDeparture?,
    pushing: Boolean,
): OpalusZoomFrame {
    val anchor = layer.capturedAnchor
    val scale = zoomCoveredPageScale(layer.state.coveredProgress, layer.transition.coveredScaleTarget)
    val source = anchor?.boundsInHost?.scaleAround(hostRect.center, scale) ?: layer.fallbackRect(hostRect)
    val corner = anchor?.cornerRadiusPx?.times(scale) ?: screenCornerPx
    layer.zoomGrab?.let { return it.frameAt(t, source, corner, hostRect, screenCornerPx) }
    return if (departure == null) {
        zoomFlightFrame(
            t = t,
            source = source,
            screen = hostRect,
            sourceCornerPx = corner,
            screenCornerPx = screenCornerPx,
            pushing = pushing,
        )
    } else {
        zoomDepartureFrameAt(
            t = t,
            departure = departure,
            sourceRect = source,
            sourceCornerPx = corner,
            screen = hostRect,
            screenCornerPx = screenCornerPx,
        )
    }
}

internal class BackInput(
    private val currentKeys: () -> List<Any>,
    private val discardLayer: (LayerRecord<*>) -> Unit,
    private val canStart: () -> Boolean,
    private val isRemoved: (LayerRecord<*>) -> Boolean,
    private val activeTransitionProvider: () -> OpalusPageTransition,
    private val topLayerProvider: () -> LayerRecord<*>?,
    private val sourceRegistry: OpalusTransitionSourceRegistry,
    private val scope: CoroutineScope,
    private val durationScaleProvider: () -> Float,
    private val screenCorner: (OpalusPageTransition) -> Float,
    private val onBackCommit: () -> Unit,
    private val onProgressChanged: (Float) -> Unit,
    private val onGestureEvent: (OpalusBackGestureEvent) -> Unit = {},
    private val activeGestureModeProvider: () -> OpalusGestureMode = { OpalusGestureMode.Hybrid },
) : OpalusBackGesture {
    internal class PointerClaimToken<T>(val value: T)

    internal val excludedPointers = mutableMapOf<PointerId, MutableList<PointerClaimToken<Set<SwipeDirection>?>>>()
    internal val handlePointers = mutableMapOf<PointerId, MutableList<PointerClaimToken<Set<SwipeDirection>?>>>()
    internal val scrollHandoffPointers = mutableMapOf<PointerId, MutableList<PointerClaimToken<OpalusScrollHandoff>>>()

    internal fun addExclusion(id: PointerId, directions: Set<SwipeDirection>?): PointerClaimToken<Set<SwipeDirection>?> {
        val token = PointerClaimToken(directions)
        excludedPointers.getOrPut(id) { mutableListOf() }.add(token)
        return token
    }

    internal fun removeExclusion(id: PointerId, token: PointerClaimToken<Set<SwipeDirection>?>) {
        val list = excludedPointers[id] ?: return
        list.remove(token)
        if (list.isEmpty()) excludedPointers.remove(id)
    }

    internal fun addHandle(id: PointerId, directions: Set<SwipeDirection>?): PointerClaimToken<Set<SwipeDirection>?> {
        val token = PointerClaimToken(directions)
        handlePointers.getOrPut(id) { mutableListOf() }.add(token)
        return token
    }

    internal fun removeHandle(id: PointerId, token: PointerClaimToken<Set<SwipeDirection>?>) {
        val list = handlePointers[id] ?: return
        list.remove(token)
        if (list.isEmpty()) handlePointers.remove(id)
    }

    internal fun addScrollHandoff(id: PointerId, policy: OpalusScrollHandoff): PointerClaimToken<OpalusScrollHandoff> {
        val token = PointerClaimToken(policy)
        scrollHandoffPointers.getOrPut(id) { mutableListOf() }.add(token)
        return token
    }

    internal fun removeScrollHandoff(id: PointerId, token: PointerClaimToken<OpalusScrollHandoff>) {
        val list = scrollHandoffPointers[id] ?: return
        list.remove(token)
        if (list.isEmpty()) scrollHandoffPointers.remove(id)
    }

    internal fun isPointerExcludedAll(id: PointerId): Boolean =
        excludedPointers[id]?.any { it.value == null } == true

    internal fun isPointerExcluded(
        id: PointerId,
        resolvedAxis: SwipeDirection,
        layoutDirection: LayoutDirection,
    ): Boolean {
        val entries = excludedPointers[id] ?: return false
        return entries.any { token ->
            val dirs = token.value
            dirs == null || dirs.any { it.resolve(layoutDirection) == resolvedAxis }
        }
    }

    internal fun isPointerInHandle(
        id: PointerId,
        resolvedAxis: SwipeDirection,
        layoutDirection: LayoutDirection,
    ): Boolean {
        val entries = handlePointers[id] ?: return false
        return entries.any { token ->
            val dirs = token.value
            dirs == null || dirs.any { it.resolve(layoutDirection) == resolvedAxis }
        }
    }

    internal fun scrollHandoffOverrideFor(id: PointerId): OpalusScrollHandoff? =
        scrollHandoffPointers[id]?.lastOrNull()?.value
    private var attached by mutableStateOf(false)
    private var startKeys: List<Any>? = null
    private var activeLayer by mutableStateOf<LayerRecord<*>?>(null)
    private var gestureProgress by mutableFloatStateOf(0f)
    private var settleJob: Job? = null
    private var isSettling by mutableStateOf(false)
    private var removedAtStart = false
    private var activeZoomSession: OpalusZoomDismissSession? = null
    private var activeZoomHostRect: Rect = Rect.Zero

    internal val activeTransition: OpalusPageTransition
        get() = activeLayer?.transition ?: activeTransitionProvider()

    internal val activeEffect: OpalusPageTransition.Effect
        get() = activeTransition.effect

    internal val activeGestureMode: OpalusGestureMode
        get() = activeGestureModeProvider()

    override var isActive by mutableStateOf(false)
        private set

    override val activeDirection: SwipeDirection
        get() = activeTransition.direction

    override val progress: Float
        get() = if (isActive || isSettling) gestureProgress else 0f

    internal val ownsGesture: Boolean get() = isActive || isSettling

    internal fun isTop(layer: LayerRecord<*>) = topLayerProvider() === layer

    internal fun isTrackingLayer(layer: LayerRecord<*>): Boolean =
        activeLayer === layer && (isActive || isSettling)

    internal fun dispatchGestureEvent(event: OpalusBackGestureEvent) {
        onGestureEvent(event)
    }

    internal val canInterruptTop: Boolean
        get() {
            val top = topLayerProvider() ?: return true
            if (top.systemDragging || top.landedFromGesture || top.zoomCardLanded) return false
            if (isSettling && activeLayer !== top) return false
            return top.transition.interruption.allows(top.state)
        }

    override val isEnabled: Boolean
        get() {
            if (!attached || !canStart() || isActive) return false
            return canInterruptTop
        }

    internal fun zoomHitBounds(layer: LayerRecord<*>, host: Rect): Rect =
        zoomFrameForLayer(layer, layer.state.progress, host, screenCorner(layer.transition),
            layer.zoomDeparture, !layer.isExiting).rect.translate(layer.zoomCarry)

    internal val movingLayer get() = topLayerProvider()?.takeIf { it.state.isRunning }
    internal fun isLayerRemoved(layer: LayerRecord<*>): Boolean = isRemoved(layer)
    internal val mustFinishExit get() = removedAtStart && isActive

    // Revoke ownership before cancelling. The previous spring's finally block may run
    // after the next drag has already claimed exactly the same LayerRecord.
    private var handoffJob: Job? = null

    private fun takeOver(layer: LayerRecord<*>) {
        settleJob = null
        isSettling = false
        activeLayer = layer
        isActive = true
        layer.isDragging = true
        layer.isGestureSettling = false
        layer.animJob?.cancel()
        layer.animJob = null
        removedAtStart = isRemoved(layer)
        layer.isExiting = removedAtStart
        layer.isLanding = false
        layer.isZoomPushing = false
        layer.resetAnimationTiming()
        if (layer.progress.value >= 1f) layer.isReversing = true
        startKeys = currentKeys()
    }

    internal fun reconcileGesture() {
        val layer = activeLayer ?: return
        if (!isActive && !isSettling) {
            // Defensive cleanup if an activeLayer reference somehow lingered without active/settling state.
            layer.isDragging = false
            layer.isGestureSettling = false
            layer.isZoomPushing = false
            layer.isLanding = false
            activeLayer = null
            return
        }
        if (isSettling && !isActive) {
            layer.isDragging = false
            val removedNow = isRemoved(layer)
            val contradicted = (layer.isExiting && !removedNow && layer.entry.key in currentKeys()) ||
                (!layer.isExiting && removedNow)
            if (contradicted) {
                val prevSettle = settleJob
                settleJob = null
                isSettling = false
                activeLayer = null
                startKeys = null
                prevSettle?.cancel()
                activeZoomSession?.dispose()
                activeZoomSession = null
                layer.isDragging = false
                layer.isGestureSettling = false
                layer.isZoomPushing = false
                layer.isLanding = false
                layer.systemDragging = false
                layer.resetZoomTransient()
                gestureProgress = 0f
                onProgressChanged(0f)
                if (!removedNow) {
                    layer.isExiting = false
                    layer.isReversing = false
                    layer.landedFromGesture = false
                    layer.zoomCardLanded = false
                    layer.animJob?.cancel()
                    layer.animJob = scope.launch { runEnterAnimation(layer, sourceRegistry, durationScaleProvider) }
                } else {
                    launchReconciledExit(layer)
                }
            }
            return
        }
        if (!stackUnchanged() || isRemoved(layer) != removedAtStart) {
            if (layer.handoff != null) {
                handoffJob?.cancel()
                handoffJob = null
                layer.handoff = null
            }
            // A stack update owns the next animation (including a reinserted entry).
            activeZoomSession?.dispose()
            activeZoomSession = null
            layer.resetZoomTransient()
            layer.isDragging = false
            layer.isGestureSettling = false
            layer.isZoomPushing = false
            layer.isLanding = false
            layer.systemDragging = false
            isActive = false
            isSettling = false
            activeLayer = null
            startKeys = null
            gestureProgress = 0f
            onProgressChanged(0f)
            if (!isRemoved(layer) && !layer.isExiting) {
                layer.isReversing = false
                layer.animJob?.cancel()
                layer.animJob = scope.launch { runEnterAnimation(layer, sourceRegistry, durationScaleProvider) }
            } else if (isRemoved(layer)) {
                launchReconciledExit(layer)
            }
        } else if (!canStart()) cancel()
    }

    private fun launchReconciledExit(layer: LayerRecord<*>) {
        layer.isExiting = true
        layer.isReversing = true
        layer.isDragging = false
        layer.isGestureSettling = false
        layer.isZoomPushing = false
        layer.animJob?.cancel()
        layer.animJob = scope.launch {
            val myJob = coroutineContext[Job]
            try {
                runExitAnimation(layer, sourceRegistry, durationScaleProvider)
                layer.recedeJob?.join()
            } finally {
                val isStillCurrent = layer.animJob == null || layer.animJob === myJob
                if (isStillCurrent &&
                    layer.isExiting &&
                    !layer.isDragging &&
                    !layer.isGestureSettling &&
                    !layer.systemDragging &&
                    layer.handoff == null &&
                    !isTrackingLayer(layer) &&
                    (isRemoved(layer) || layer.entry.key !in currentKeys())
                ) {
                    discardLayer(layer)
                }
            }
        }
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
        if (!canStart() || !stackUnchanged()) return reconcileGesture()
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
        if (!canStart() || !stackUnchanged()) return reconcileGesture()
        val scale = durationScaleProvider().coerceAtLeast(0f)
        isActive = false
        isSettling = true
        layer.isDragging = false
        layer.isGestureSettling = true
        val expectedStack = startKeys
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
                    finishCommit(layer, expectedStack)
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
                if (!isTrackingLayer(layer)) {
                    layer.isDragging = false
                    layer.isGestureSettling = false
                }
                if (settleJob === coroutineContext[Job]) {
                    settleJob = null
                    if (activeLayer === layer) activeLayer = null
                    isSettling = false
                    gestureProgress = 0f
                    onProgressChanged(0f)
                }
                if (commit &&
                    layer.isExiting &&
                    !isTrackingLayer(layer) &&
                    (isRemoved(layer) || layer.entry.key !in currentKeys())
                ) {
                    discardLayer(layer)
                }
            }
        }
        layer.animJob = settleJob
    }

    fun attach() {
        attached = true
    }

    fun detach() {
        activeZoomSession?.dispose()
        activeZoomSession = null
        handoffJob?.cancel()
        handoffJob = null
        settleJob?.cancel()
        settleJob = null
        activeLayer?.let { layer ->
            layer.isDragging = false
            layer.isGestureSettling = false
            layer.isZoomPushing = false
            layer.isLanding = false
            layer.systemDragging = false
            layer.handoff = null
        }
        isSettling = false
        activeLayer = null
        startKeys = null
        isActive = false
        excludedPointers.clear()
        attached = false
    }

    private suspend fun finishCommit(layer: LayerRecord<*>, expected: List<Any>?) {
        val latest = currentKeys()
        if (removedAtStart && isRemoved(layer)) {
            try {
                layer.recedeJob?.join()
            } finally {
                if (layer.isExiting && isRemoved(layer) && !isTrackingLayer(layer)) {
                    discardLayer(layer)
                }
            }
            return
        }
        if (latest == expected && !removedAtStart) {
            onBackCommit()
            // An immutable entries list may not reflect the callback until recomposition.
            // A host that declines the pop must not leave a landed layer blocking input.
            val afterCommit = currentKeys()
            if (afterCommit != expected) {
                if (layer.entry.key !in afterCommit || isRemoved(layer)) {
                    try {
                        layer.recedeJob?.join()
                    } finally {
                        if (layer.isExiting && !isTrackingLayer(layer) &&
                            (isRemoved(layer) || layer.entry.key !in currentKeys())
                        ) {
                            discardLayer(layer)
                        }
                    }
                }
                return
            }
            withFrameNanos { }
            val afterFrame = currentKeys()
            if (afterFrame != expected || isRemoved(layer)) {
                if (layer.isExiting && !isTrackingLayer(layer) &&
                    (isRemoved(layer) || layer.entry.key !in afterFrame)
                ) {
                    try {
                        layer.recedeJob?.join()
                    } finally {
                        if (layer.isExiting && !isTrackingLayer(layer) &&
                            (isRemoved(layer) || layer.entry.key !in currentKeys())
                        ) {
                            discardLayer(layer)
                        }
                    }
                }
                return
            }
            if (!layer.landedFromGesture) return
            layer.recedeJob?.cancel()
            layer.landedFromGesture = false
            layer.zoomCardLanded = false
            layer.isExiting = false
            layer.isLanding = false
            layer.resetZoomTransient()
            layer.isReversing = false
            syncLayerHiddenSource(layer, sourceRegistry)
            runEnterAnimation(layer, sourceRegistry, durationScaleProvider)
            return
        }
        if (layer.entry.key !in latest) {
            discardLayer(layer)
            return
        }
        // A push interrupted the dismissal. A retained entry must be renderable
        // again when the new top is popped. Removed entries are cleaned up by the host.
        layer.isExiting = false
        layer.isLanding = false
        layer.isReversing = false
        layer.zoomCardLanded = false
        layer.landedFromGesture = false
        layer.resetZoomTransient()
        layer.recedeJob?.cancel()
        layer.zoomFlightValue = 1f
        layer.zoomFlightVelocity = 0f
        layer.progress.snapTo(1f)
        layer.coveredRecede.snapTo(1f)
        layer.morphMove.snapTo(1f)
        layer.morphClip.snapTo(1f)
        layer.morphBack.snapTo(0f)
        syncLayerHiddenSource(layer, sourceRegistry)
    }

    private fun stackUnchanged(): Boolean {
        val captured = startKeys ?: return false
        return currentKeys() == captured
    }

    internal fun claimHandoff(): LayerRecord<*>? {
        if (!isEnabled) return null
        val layer = topLayerProvider() ?: return null
        // Freeze the existing renderer, including any zoom departure and its carry.
        takeOver(layer)
        gestureProgress = 1f - layer.state.progress
        layer.handoff = HandoffPose()
        return layer
    }

    internal fun releaseHandoff(layer: LayerRecord<*>, target: HandoffTarget?, velocity: androidx.compose.ui.unit.Velocity) {
        if (!isActive || activeLayer !== layer) return
        val from = layer.handoff ?: return
        if (!stackUnchanged()) return reconcileGesture()
        val scale = durationScaleProvider().coerceAtLeast(0f)
        handoffJob = scope.launch {
            val end = target?.pose ?: HandoffPose()
            try {
                if (scale > 0f && layer.transition.durationMillis > 0) {
                    val duration = ((target?.durationMillis ?: 180) * scale).toInt()
                    val initial = if (target?.inheritVelocity == true) velocity / scale else androidx.compose.ui.unit.Velocity.Zero
                    animateHandoff(from, end, initial, duration) { layer.handoff = it }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                if (!isTrackingLayer(layer)) {
                    layer.isDragging = false
                    layer.handoff = null
                }
                throw e
            }
            if (activeLayer !== layer || !isActive) return@launch
            if (!stackUnchanged() || !canStart()) return@launch reconcileGesture()
            handoffJob = null
            layer.handoff = end
            if (target == null) {
                layer.handoff = null
                cancel()
                return@launch
            }
            val alreadyRemoved = removedAtStart
            isActive = false
            activeLayer = null
            startKeys = null
            layer.isDragging = false
            layer.isExiting = true
            layer.landedFromGesture = true
            gestureProgress = 0f
            onProgressChanged(0f)
            try {
                target.onReached(layer.entry.key)
            } finally {
                if (alreadyRemoved || isRemoved(layer) || layer.entry.key !in currentKeys()) {
                    if (!isTrackingLayer(layer)) discardLayer(layer)
                } else {
                    // Allow a declarative router to publish its new stack before restoring a retained page.
                    withFrameNanos { }
                    if (isRemoved(layer) || layer.entry.key !in currentKeys()) {
                        if (!isTrackingLayer(layer)) discardLayer(layer)
                    } else if (layer.landedFromGesture) {
                        layer.handoff = null
                        layer.landedFromGesture = false
                        layer.isExiting = false
                        layer.isReversing = false
                        layer.resetZoomTransient()
                        runEnterAnimation(layer, sourceRegistry, durationScaleProvider)
                    }
                }
            }
        }
    }

    private fun captureZoomFrame(layer: LayerRecord<*>) {
        val size = sourceRegistry.hostCoordinates?.takeIf { it.isAttached }?.size ?: return
        val host = Rect(0f, 0f, size.width.toFloat(), size.height.toFloat())
        val p = layer.state.progress
        val base = zoomFrameForLayer(layer, p, host, screenCorner(layer.transition), layer.zoomDeparture, !layer.isExiting)
        val frame = base.copy(rect = base.rect.translate(layer.zoomCarry))
        val alpha = if (layer.isExiting || layer.zoomGrab != null) layer.fallbackAlpha else p
        val departure = layer.zoomDeparture
        val alignment = layer.zoomDestination.alignmentRectInPage
        val anchor = layer.capturedAnchor
        val oldGrab = layer.zoomGrab
        val alignedPage = if (anchor != null && alignment != null && alignment.width > 1f && alignment.height > 1f) {
            val scale = zoomCoveredPageScale(layer.state.coveredProgress, layer.transition.coveredScaleTarget)
            val source = anchor.boundsInHost.scaleAround(host.center, scale)
            when {
                oldGrab?.alignedPage != null -> oldGrab.pageAt(p, source, alignment, host)
                departure?.toSource == true -> zoomAlignedPageRect(
                    if (departure.progress <= 0f) 0f else (p / departure.progress).coerceIn(0f, 1f),
                    source, alignment, host.size, from = departure.frame.rect,
                ).translate(layer.zoomCarry)
                departure != null -> frame.rect
                else -> zoomAlignedPageRect(p, source, alignment, host.size, pushing = !layer.isExiting)
            }
        } else null
        val picked = if (alignedPage != null && oldGrab == null && departure == null) {
            frame.copy(sourceOpacity = zoomAlignedPictureOpacity(p))
        } else frame
        layer.zoomGrab = ZoomGrab(picked, p, layer.state.coveredProgress, alpha, alignedPage)
        layer.fallbackAlpha = alpha
        layer.zoomDeparture = null
        layer.zoomCarry = Offset.Zero
        layer.zoomFlightVelocity = 0f
    }

    override fun start(edge: Int): Boolean {
        if (!isEnabled) return false
        val layer = topLayerProvider() ?: return false
        if (layer.transition.effect == OpalusPageTransition.Effect.IosZoom) {
            if (sourceRegistry.hostCoordinates?.isAttached != true) return false
            captureZoomFrame(layer)
        }
        takeOver(layer)
        layer.activeSourceId()?.let { id ->
            layer.capturedAnchor = sourceRegistry.resolveVisibleAnchor(id)
        }
        syncLayerHiddenSource(layer, sourceRegistry)
        gestureProgress = (1f - layer.progress.value).coerceIn(0f, 1f)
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
        val prevDeparture = layer.zoomDeparture
        val carry = layer.zoomCarry
        val wasPushing = layer.isZoomPushing
        val wasExiting = layer.isExiting
        val prevGrab = layer.zoomGrab
        val curT = layer.zoomFlightValue.coerceIn(0f, 1f)
        val curVel = layer.zoomFlightVelocity.toDouble()
        takeOver(layer)
        activeZoomHostRect = hostRect

        layer.capturedAnchor = layer.activeSourceId()?.let { sourceRegistry.resolveVisibleAnchor(it) }
        syncLayerHiddenSource(layer, sourceRegistry)

        val covScale = zoomCoveredPageScale(layer.coveredRecede.value, layer.transition.coveredScaleTarget)
        val liveAnchor = layer.capturedAnchor
        val scaledSourceRect = liveAnchor?.boundsInHost?.scaleAround(hostRect.center, covScale)
        val scaledSourceCorner = liveAnchor?.cornerRadiusPx?.times(covScale)
        val base = if (prevGrab != null && prevDeparture == null) {
            zoomDepartureFrame(
                t = curT,
                from = prevGrab.frame,
                to = hostRect,
                toCornerPx = screenCornerPx,
                toSource = false,
            )
        } else if (prevDeparture != null) {
            zoomDepartureFrameAt(
                t = curT,
                departure = prevDeparture,
                sourceRect = scaledSourceRect,
                sourceCornerPx = scaledSourceCorner,
                screen = hostRect,
                screenCornerPx = screenCornerPx,
            )
        } else {
            zoomFlightFrame(
                t = curT,
                source = scaledSourceRect ?: zoomFallbackRectFor(hostRect),
                screen = hostRect,
                sourceCornerPx = scaledSourceCorner ?: screenCornerPx,
                screenCornerPx = screenCornerPx,
                pushing = wasPushing,
            )
        }

        val restingFrame = if (carry == Offset.Zero) base else base.copy(rect = base.rect.translate(carry))
        val flight = when {
            wasPushing && !wasExiting && curT < 0.999f -> OpalusZoomFlight(
                spring = if (prevDeparture == null) OpalusSpringPresets.ZoomPush else OpalusSpringPresets.ZoomReturn,
                velocity = curVel.coerceAtLeast(0.0),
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
            // Re-grabbing a landing dismissal while still on the stack smoothly re-expands the
            // resting frame toward full screen with non-negative initial velocity (no backward twitch).
            wasExiting && !removedAtStart && curT < 0.999f -> {
                val reboundDeparture = OpalusZoomDeparture(
                    frame = restingFrame,
                    progress = curT,
                    toSource = false,
                )
                OpalusZoomFlight(
                    spring = OpalusSpringPresets.ZoomReturn,
                    velocity = curVel.coerceIn(0.0, 20.0),
                    frameAt = { p ->
                        zoomDepartureFrameAt(
                            t = p,
                            departure = reboundDeparture,
                            sourceRect = scaledSourceRect,
                            sourceCornerPx = scaledSourceCorner,
                            screen = hostRect,
                            screenCornerPx = screenCornerPx,
                        )
                    },
                )
            }
            else -> null
        }

        layer.heldCoveredRecede = layer.coveredRecede.value
        layer.coveredGestureHeld = true
        layer.zoomDeparture = null
        layer.zoomCarry = Offset.Zero
        layer.zoomGrab = null
        layer.liveZoomFrame = restingFrame
        gestureProgress = (1f - curT).coerceIn(0f, 1f)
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
            panDirectionSign = if (layer.transition.direction == SwipeDirection.Up) -1f else 1f,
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
        forceCommit: Boolean = false,
    ) {
        val session = activeZoomSession ?: return
        if (!stackUnchanged()) return reconcileGesture()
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

        val shouldCommit = removedAtStart || forceCommit || (result.commit && !forceCancel)
        val departure = result.departure.copy(toSource = shouldCommit)
        val physics = session.physics
        val hostRect = activeZoomHostRect
        val scaleProvider = durationScaleProvider

        isActive = false
        val expectedStack = startKeys
        startKeys = null
        layer.isDragging = false
        layer.liveZoomFrame = null
        layer.zoomDeparture = departure
        layer.zoomFlightValue = departure.progress
        layer.zoomCarry = Offset.Zero

        if (shouldCommit) {
            layer.capturedAnchor = layer.activeSourceId()?.let { sourceRegistry.resolveVisibleAnchor(it) }
            syncLayerHiddenSource(layer, sourceRegistry)
            layer.isExiting = true
            layer.isReversing = true
            layer.fallbackAlpha = 1f
            layer.isLanding = true
            layer.isGestureSettling = true
            layer.coveredGestureHeld = false
            isSettling = true

            val sourceRect = layer.capturedAnchor?.boundsInHost ?: layer.fallbackRect(hostRect)
            val remainingScale = (departure.frame.rect.width - sourceRect.width) / hostRect.width.coerceAtLeast(1f)
            val releaseSeed = physics.commitVelocityFor(result.rate, remainingScale)
            val landingSpring = OpalusSpringPresets.zoomLandingFor(physics, result.speed)
            val landingSim = OpalusDampedSpringSolver(
                params = landingSpring,
                start = departure.progress.toDouble(),
                target = 0.0,
                initialVelocity = (-releaseSeed * departure.progress).toDouble(),
            )
            val released = departure.velocityPx
            val carryXSim = if (released.x != 0f) {
                OpalusDampedSpringSolver(
                    params = OpalusSpringPresets.ZoomLanding,
                    start = 0.0,
                    target = 0.0,
                    initialVelocity = released.x.toDouble(),
                    distanceTolerance = 0.5,
                    velocityTolerance = 10.0,
                )
            } else null
            val carryYSim = if (released.y != 0f) {
                OpalusDampedSpringSolver(
                    params = OpalusSpringPresets.ZoomLanding,
                    start = 0.0,
                    target = 0.0,
                    initialVelocity = released.y.toDouble(),
                    distanceTolerance = 0.5,
                    velocityTolerance = 10.0,
                )
            } else null
            val coveredSim = OpalusDampedSpringSolver(
                params = OpalusSpringPresets.ZoomCoveredReturn,
                start = layer.heldCoveredRecede.toDouble(),
                target = 0.0,
                initialVelocity = 0.0,
            )

            settleJob?.cancel()
            var startNanos = -1L
            var lastElapsedSec = 0.0
            layer.recedeJob?.cancel()
            val landingBaseMs = (max(
                landingSim.estimatedSettlingSeconds(),
                if (layer.capturedAnchor == null) layer.transition.durationMillis / 1000.0 else 0.0,
            ) * 1000.0).toFloat()
            layer.beginAnimationTiming(departure.progress, landingBaseMs, scaleProvider().coerceAtLeast(0f))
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
                                layer.fallbackAlpha = fallbackFade(t, layer.transition.durationMillis)
                                layer.updateAnimationTiming((t * 1000.0).toFloat(), s.toFloat())

                                val x = landingSim.positionAt(t)
                                val dx = landingSim.velocityAt(t)
                                layer.zoomFlightValue = min(x, 1.0).toFloat()
                                layer.zoomFlightVelocity = dx.toFloat()
                                layer.zoomCarry = Offset(
                                    x = carryXSim?.positionAt(t)?.toFloat() ?: 0f,
                                    y = carryYSim?.positionAt(t)?.toFloat() ?: 0f,
                                )
                                val frac = (1f - x.toFloat().coerceIn(0f, 1f))
                                gestureProgress = frac
                                onProgressChanged(frac)

                                done = (layer.capturedAnchor != null || layer.fallbackAlpha <= 0f) &&
                                    landingSim.isSettled(t) &&
                                    (carryXSim?.isSettled(t) ?: true) &&
                                    (carryYSim?.isSettled(t) ?: true)
                            }
                            layer.progress.snapTo(layer.zoomFlightValue.coerceIn(0f, 1f))
                            layer.coveredRecede.snapTo(coveredSim.positionAt(lastElapsedSec).toFloat().coerceIn(0f, 1f))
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
                    if (scale > 0f && !coveredSim.isSettled(lastElapsedSec)) {
                        layer.recedeJob = scope.launch {
                            while (true) {
                                var covDone = false
                                var covVal = 0f
                                withFrameNanos { nanos ->
                                    val s = scaleProvider().coerceAtLeast(0.01f).toDouble()
                                    val t = (nanos - startNanos) / 1_000_000_000.0 / s
                                    covVal = coveredSim.positionAt(t).toFloat().coerceIn(0f, 1f)
                                    covDone = coveredSim.isSettled(t)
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
                    finishCommit(layer, expectedStack)
                } finally {
                    if (!isTrackingLayer(layer)) {
                        layer.isDragging = false
                        layer.isGestureSettling = false
                        layer.isLanding = false
                    }
                    if (settleJob === coroutineContext[Job]) {
                        settleJob = null
                        if (activeLayer === layer) activeLayer = null
                        isSettling = false
                        gestureProgress = 0f
                        onProgressChanged(0f)
                    }
                    if (layer.isExiting &&
                        !isTrackingLayer(layer) &&
                        (isRemoved(layer) || layer.entry.key !in currentKeys())
                    ) {
                        discardLayer(layer)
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

            val seed = physics.commitVelocityFor(result.rate, remainingScale = 1f) * result.restingProgress
            val returnSim = OpalusDampedSpringSolver(
                params = OpalusSpringPresets.ZoomReturn,
                start = departure.progress.toDouble(),
                target = 1.0,
                initialVelocity = seed.toDouble(),
            )
            val startRecede = layer.heldCoveredRecede
            val startProg = departure.progress
            val returnBaseMs = (returnSim.estimatedSettlingSeconds() * 1000.0).toFloat()
            layer.beginAnimationTiming(startProg, returnBaseMs, scaleProvider().coerceAtLeast(0f))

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
                                layer.updateAnimationTiming((t * 1000.0).toFloat(), s.toFloat())
                                val x = returnSim.positionAt(t)
                                val dx = returnSim.velocityAt(t)
                                curVal = x.toFloat().coerceIn(0f, 1f)
                                layer.zoomFlightValue = curVal
                                layer.zoomFlightVelocity = dx.toFloat()
                                val frac = (1f - curVal).coerceIn(0f, 1f)
                                gestureProgress = frac
                                onProgressChanged(frac)
                                done = returnSim.isSettled(t)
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
                } finally {
                    if (!isTrackingLayer(layer)) {
                        layer.isDragging = false
                        layer.isGestureSettling = false
                        layer.isZoomPushing = false
                        if (!layer.isExiting) {
                            layer.isReversing = false
                            layer.resetZoomTransient()
                        }
                    }
                    if (settleJob === coroutineContext[Job]) {
                        settleJob = null
                        if (activeLayer === layer) activeLayer = null
                        isSettling = false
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
        if (!canStart() || !stackUnchanged()) return reconcileGesture()
        val clamped = fraction.coerceIn(0f, 1f)
        gestureProgress = clamped
        onProgressChanged(clamped)
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (activeLayer !== layer || !isActive) return@launch
            val p = 1f - clamped
            val delta = p - layer.progress.value
            if (layer.transition.effect == OpalusPageTransition.Effect.IosZoom) {
                layer.zoomFlightValue = p
                layer.zoomFlightVelocity = 0f
                val grab = layer.zoomGrab
                layer.coveredRecede.snapTo(grab?.interpolate(p, grab.covered) ?: p)
                layer.fallbackAlpha = grab?.interpolate(p, grab.alpha) ?: p
            } else if (topLayerHasSourceAnchor()) {
                layer.morphMove.snapTo((layer.morphMove.value + delta).coerceIn(0f, 1f))
                layer.morphClip.snapTo((layer.morphClip.value + delta).coerceIn(0f, 1f))
                layer.morphBack.snapTo((layer.morphBack.value - delta).coerceIn(0f, 1f))
            }
            layer.progress.snapTo(p)
        }
    }

    internal fun settleCommit(progressVelocity: Float = 0f) {
        val layer = activeLayer
        if (!isActive || layer == null) return
        if (!stackUnchanged()) return reconcileGesture()
        val t = layer.transition
        val scale = durationScaleProvider().coerceAtLeast(0f)
        val startProgress = (1f - gestureProgress).coerceIn(0f, 1f)

        if (t.effect == OpalusPageTransition.Effect.IosZoom && layer.zoomGrab != null && layer.capturedAnchor != null) {
            // Rebase at release, even after dragging back past the original pickup progress.
            // Every subsequent frame now follows the closing half of ZoomGrab.frameAt.
            captureZoomFrame(layer)
            layer.isLanding = true
            layer.isReversing = true
        }
        isActive = false
        isSettling = true
        layer.isDragging = false
        layer.isGestureSettling = true
        layer.isExiting = true
        val expectedStack = startKeys
        startKeys = null

        settleJob?.cancel()
        settleJob = scope.launch {
            try {
                if (scale <= 0f || t.durationMillis == 0) {
                    runExitAnimation(layer, sourceRegistry, durationScaleProvider)
                    gestureProgress = 1f
                    onProgressChanged(1f)
                } else if (t.supportsSourceMorph && (layer.capturedAnchor != null || t.effect == OpalusPageTransition.Effect.IosZoom)) {
                    runExitAnimation(layer, sourceRegistry, durationScaleProvider)
                } else if (t.effect == OpalusPageTransition.Effect.IosPush) {
                    val sim = OpalusDampedSpringSolver(
                        params = OpalusSpringPresets.PushRelease,
                        start = startProgress.toDouble(),
                        target = 0.0,
                        initialVelocity = (-progressVelocity).toDouble(),
                    )
                    layer.beginAnimationTiming(startProgress, (sim.estimatedSettlingSeconds() * 1000.0).toFloat(), scale)
                    var startNanos = -1L
                    while (true) {
                        var done = false
                        var curVal = 0f
                        withFrameNanos { nanos ->
                            val s = durationScaleProvider().coerceAtLeast(0.01f).toDouble()
                            if (startNanos < 0L) startNanos = nanos
                            val elapsed = (nanos - startNanos) / 1_000_000_000.0 / s
                            layer.updateAnimationTiming((elapsed * 1000.0).toFloat(), s.toFloat())
                            val rawX = sim.positionAt(elapsed)
                            curVal = rawX.toFloat().coerceIn(0f, 1f)
                            val frac = (1f - curVal).coerceIn(0f, 1f)
                            gestureProgress = frac
                            onProgressChanged(frac)
                            // Stop immediately once the page clears the trailing edge (no dead-wait tail).
                            done = rawX <= 0.001 || sim.isSettled(elapsed)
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
                        onTimingStart = { baseMs, effScale -> layer.beginAnimationTiming(startProgress, baseMs, effScale) },
                        onTimingFrame = { logicalElapsedMs, effScale -> layer.updateAnimationTiming(logicalElapsedMs, effScale) },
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
                finishCommit(layer, expectedStack)
            } finally {
                if (!isTrackingLayer(layer)) {
                    layer.isDragging = false
                    layer.isGestureSettling = false
                    layer.isLanding = false
                }
                if (settleJob === coroutineContext[Job]) {
                    settleJob = null
                    if (activeLayer === layer) activeLayer = null
                    isSettling = false
                    gestureProgress = 0f
                    onProgressChanged(0f)
                }
                if (layer.isExiting &&
                    !isTrackingLayer(layer) &&
                    (isRemoved(layer) || layer.entry.key !in currentKeys())
                ) {
                    discardLayer(layer)
                }
            }
        }
        layer.animJob = settleJob
    }

    internal fun settleCancel(progressVelocity: Float = 0f) {
        if (activeZoomSession != null) {
            endZoomSession(velocityPx = 0f, forceCancel = true)
            return
        }
        val layer = activeLayer
        if (!isActive || layer == null) return
        if (!stackUnchanged()) return reconcileGesture()
        if (removedAtStart) return settleCommit(progressVelocity)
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
                if (t.effect == OpalusPageTransition.Effect.IosZoom || topLayerHasSourceAnchor()) {
                    runEnterAnimation(layer, sourceRegistry, durationScaleProvider)
                    layer.resetZoomTransient()
                } else if (scale <= 0f || t.durationMillis == 0) {
                    layer.progress.snapTo(1f)
                } else if (t.effect == OpalusPageTransition.Effect.IosPush) {
                    val sim = OpalusDampedSpringSolver(
                        params = OpalusSpringPresets.PushRelease,
                        start = startProgress.toDouble(),
                        target = 1.0,
                        initialVelocity = (-progressVelocity).toDouble(),
                    )
                    layer.beginAnimationTiming(startProgress, (sim.estimatedSettlingSeconds() * 1000.0).toFloat(), scale)
                    var startNanos = -1L
                    while (true) {
                        var done = false
                        var curVal = 1f
                        withFrameNanos { nanos ->
                            val s = durationScaleProvider().coerceAtLeast(0.01f).toDouble()
                            if (startNanos < 0L) startNanos = nanos
                            val elapsed = (nanos - startNanos) / 1_000_000_000.0 / s
                            layer.updateAnimationTiming((elapsed * 1000.0).toFloat(), s.toFloat())
                            val rawX = sim.positionAt(elapsed)
                            curVal = rawX.toFloat().coerceIn(0f, 1f)
                            val frac = (1f - curVal).coerceIn(0f, 1f)
                            gestureProgress = frac
                            onProgressChanged(frac)
                            done = (rawX >= 0.999 && abs(sim.velocityAt(elapsed)) < 0.08) || sim.isSettled(elapsed)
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
                        onTimingStart = { baseMs, effScale -> layer.beginAnimationTiming(startProgress, baseMs, effScale) },
                        onTimingFrame = { logicalElapsedMs, effScale -> layer.updateAnimationTiming(logicalElapsedMs, effScale) },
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
                if (!isTrackingLayer(layer)) {
                    layer.isDragging = false
                    layer.isGestureSettling = false
                    if (!layer.isExiting) layer.isReversing = false
                }
                if (settleJob === coroutineContext[Job]) {
                    settleJob = null
                    if (activeLayer === layer) activeLayer = null
                    isSettling = false
                    gestureProgress = 0f
                    onProgressChanged(0f)
                }
            }
        }
        layer.animJob = settleJob
    }

    override fun commit() {
        if (activeZoomSession != null) endZoomSession(velocityPx = 0f, forceCommit = true)
        else settleCommit()
    }

    override fun cancel() {
        activeLayer?.takeIf { it.handoff != null }?.let {
            handoffJob?.cancel()
            handoffJob = null
            it.handoff = null
        }
        settleCancel()
    }
}

internal val LocalInput = staticCompositionLocalOf<BackInput?> { null }

@Stable
internal class LayerScopedBackGesture(
    private val delegate: BackInput,
    private val layer: LayerRecord<*>,
) : OpalusBackGesture {
    override val isActive: Boolean
        get() = delegate.isActive && delegate.isTrackingLayer(layer)
    override val isEnabled: Boolean
        get() = delegate.isTop(layer) && delegate.isEnabled
    override val activeDirection: SwipeDirection
        get() = layer.transition.direction
    override val progress: Float
        get() = when {
            delegate.isTrackingLayer(layer) -> delegate.progress
            layer.isExiting -> (1f - layer.progress.value).coerceIn(0f, 1f)
            else -> 0f
        }

    override fun start(edge: Int): Boolean = isEnabled && delegate.start(edge)
    override fun progress(fraction: Float) { if (isActive) delegate.progress(fraction) }
    override fun commit() { if (isActive) delegate.commit() }
    override fun cancel() { if (isActive) delegate.cancel() }
}
val LocalOpalusBackGesture = staticCompositionLocalOf<OpalusBackGesture> {
    error("LocalOpalusBackGesture must be used on OpalusTransitionHost(modifier = ...) or inside its content.")
}
