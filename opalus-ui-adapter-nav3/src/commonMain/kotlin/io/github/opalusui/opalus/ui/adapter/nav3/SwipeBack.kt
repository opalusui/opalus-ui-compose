package io.github.opalusui.opalus.ui.adapter.nav3

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEvent
import io.github.opalusui.opalus.ui.animation.BackGestureRegion
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.SwipeDirection
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max

/**
 * Excludes this composable's hit area from triggering [Modifier.opalusSwipeBack],
 * including controls that do not consume the initial down event.
 */
fun Modifier.excludeSwipeBack(): Modifier = composed {
    val input = LocalInput.current ?: return@composed this
    pointerInput(input) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            input.excludedPointers.add(down.id)
            try {
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                } while (event.changes.any { it.id == down.id && it.pressed })
            } finally {
                input.excludedPointers.remove(down.id)
            }
        }
    }
}

data class SwipeRelease(val fraction: Float, val velocityDpPerSecond: Float)

private class ZoomGestureCoordState {
    val pointers = mutableMapOf<PointerId, Offset>()
    var panPointer: PointerId? = null
    var panDown: Offset = Offset.Zero
    var lastPointer: Offset = Offset.Zero
    var lastMoveMs: Long = 0L
    val release = OpalusReleaseVelocity()
    var releasedVel: Offset = Offset.Zero

    var pinchPair: Pair<PointerId, PointerId>? = null
    var pinchDistanceAtDown: Float = 0f
    var pinchBegun: Boolean = false

    var hostSize: IntSize = IntSize.Zero
    var dragFromTop: Boolean = false
    var sawScroll: Boolean = false
    var scrollHandedOff: Boolean = false
    var scrollCrossedThreshold: Boolean = false
    var scrollCancelledByEvent: Boolean = false
    var pinchCrossedThreshold: Boolean = false
    var pinchCancelledByEvent: Boolean = false

    fun resetScroll() {
        dragFromTop = false
        sawScroll = false
        scrollHandedOff = false
        scrollCrossedThreshold = false
        scrollCancelledByEvent = false
    }
}

/**
 * Enables interactive swipe-back, Zoom pan/back-swipe/two-finger-pinch dismissal, and
 * top-of-scroll seamless handoff wired directly into [OpalusNavDisplay]'s physics compositor.
 */
fun Modifier.opalusSwipeBack(
    enabled: Boolean = true,
    direction: SwipeDirection? = null,
    edgeOnly: Boolean = false,
    edgeWidth: Dp = 20.dp,
    threshold: Float = 0.35f,
    flingVelocity: Float = 450f,
    cancelVelocity: Float = 150f,
    backGestureRegion: BackGestureRegion = BackGestureRegion.Anywhere,
    acceptStart: (Offset, IntSize, PointerType) -> Boolean = { _, _, _ -> true },
    shouldCommit: ((SwipeRelease) -> Boolean)? = null,
    onGestureEvent: ((OpalusBackGestureEvent) -> Unit)? = null,
): Modifier = composed {
    require(
        threshold in 0f..1f &&
            flingVelocity.isFinite() && flingVelocity > 0f &&
            cancelVelocity.isFinite() && cancelVelocity >= 0f &&
            edgeWidth >= 0.dp
    )
    val gesture = LocalOpalusBackGesture.current
    val input = LocalInput.current
    val density = LocalDensity.current
    val layoutDirection = rememberUpdatedState(LocalLayoutDirection.current)
    val explicitDirection = rememberUpdatedState(direction)
    val currentThreshold = rememberUpdatedState(threshold)
    val allow = rememberUpdatedState(acceptStart)
    val decide = rememberUpdatedState(shouldCommit)
    val gestureEventCb = rememberUpdatedState(onGestureEvent)
    if (!enabled) return@composed this

    fun dispatchEvent(event: OpalusBackGestureEvent) {
        gestureEventCb.value?.invoke(event)
        input?.dispatchGestureEvent(event)
    }

    val coord = remember { ZoomGestureCoordState() }
    var hostSizeState by remember { mutableStateOf(IntSize.Zero) }
    val touchSlopPx = with(density) { 18.dp.toPx() }
    val pinchDeadZonePx = touchSlopPx * 0.5f

    val nestedScrollConn = remember(input, density) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val inp = input ?: return Offset.Zero
                if (source != NestedScrollSource.UserInput || !coord.scrollHandedOff || coord.pinchBegun || coord.scrollCancelledByEvent) {
                    return Offset.Zero
                }
                val session = inp.activeZoomSessionOrNull() ?: return Offset.Zero
                if (!session.isDragged && available.y <= 0f) return Offset.Zero
                session.dragUpdate(available.y)
                val frac = (1f - session.scale).coerceIn(0f, 1f)
                val past = session.isPastDismissThreshold
                val cancelScroll = {
                    if (!coord.scrollCancelledByEvent) {
                        coord.scrollCancelledByEvent = true
                        coord.scrollHandedOff = false
                        inp.endZoomSession(velocityPx = 0f, crossVelocityPx = 0f, forceCancel = true)
                    }
                }
                if (!coord.scrollCrossedThreshold && past) {
                    coord.scrollCrossedThreshold = true
                    dispatchEvent(OpalusBackGestureEvent.ThresholdReached(frac, cancelScroll))
                } else if (coord.scrollCrossedThreshold && !past) {
                    coord.scrollCrossedThreshold = false
                    dispatchEvent(OpalusBackGestureEvent.ThresholdRetreated(frac, cancelScroll))
                }
                return Offset(0f, available.y)
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                val inp = input ?: return Offset.Zero
                if (source != NestedScrollSource.UserInput || coord.pinchBegun || coord.scrollCancelledByEvent) return Offset.Zero
                val trans = inp.activeTransition
                if (trans.effect != OpalusPageTransition.Effect.IosZoom || !trans.zoomOptions.allowPanDismiss) {
                    return Offset.Zero
                }
                if (!coord.sawScroll) {
                    coord.sawScroll = true
                    coord.dragFromTop = (consumed.y == 0f && available.y > 0f)
                }
                if (coord.dragFromTop && available.y > 0f) {
                    var session = inp.activeZoomSessionOrNull()
                    val cancelScroll = {
                        if (!coord.scrollCancelledByEvent) {
                            coord.scrollCancelledByEvent = true
                            coord.scrollHandedOff = false
                            inp.endZoomSession(velocityPx = 0f, crossVelocityPx = 0f, forceCancel = true)
                        }
                    }
                    if (session == null) {
                        val size = coord.hostSize
                        if (size.width <= 0 || size.height <= 0) return Offset.Zero
                        val hostRect = Rect(0f, 0f, size.width.toFloat(), size.height.toFloat())
                        val screenCornerPx = with(density) { trans.zoomOptions.displayCornerRadius.toPx() }
                        session = inp.startZoomSession(
                            gesture = OpalusZoomGesture.Pan,
                            grabPoint = coord.panDown,
                            swipeRegion = trans.zoomOptions.backGestureRegion,
                            hostRect = hostRect,
                            screenCornerPx = screenCornerPx,
                        ) ?: return Offset.Zero
                        val travelled = coord.lastPointer.y - coord.panDown.y
                        val catchUp = max(0f, travelled - touchSlopPx - available.y)
                        if (catchUp > 0f) session.dragUpdate(catchUp)
                        coord.scrollCrossedThreshold = false
                        dispatchEvent(OpalusBackGestureEvent.Started((1f - session.scale).coerceIn(0f, 1f), cancelScroll))
                        if (coord.scrollCancelledByEvent) return Offset.Zero
                    }
                    session.dragUpdate(available.y)
                    coord.scrollHandedOff = true
                    val frac = (1f - session.scale).coerceIn(0f, 1f)
                    val past = session.isPastDismissThreshold
                    if (!coord.scrollCrossedThreshold && past) {
                        coord.scrollCrossedThreshold = true
                        dispatchEvent(OpalusBackGestureEvent.ThresholdReached(frac, cancelScroll))
                    } else if (coord.scrollCrossedThreshold && !past) {
                        coord.scrollCrossedThreshold = false
                        dispatchEvent(OpalusBackGestureEvent.ThresholdRetreated(frac, cancelScroll))
                    }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val inp = input ?: return Velocity.Zero
                if (!coord.scrollHandedOff) return Velocity.Zero
                coord.scrollHandedOff = false
                if (coord.pinchBegun || coord.scrollCancelledByEvent) return Velocity.Zero
                val session = inp.activeZoomSessionOrNull()
                val frac = session?.let { (1f - it.scale).coerceIn(0f, 1f) } ?: 0f
                val speedDp = available.y / density.density
                val crossVel = coord.releasedVel.x
                var veto = false
                if (session != null && session.isPastDismissThreshold) {
                    val ev = OpalusBackGestureEvent.WillCommit(frac, speedDp) { veto = true }
                    dispatchEvent(ev)
                    veto = veto || ev.vetoed
                } else {
                    dispatchEvent(OpalusBackGestureEvent.WillCancel(frac, speedDp) {})
                }
                inp.endZoomSession(velocityPx = available.y, crossVelocityPx = crossVel, forceCancel = veto)
                return Velocity(0f, available.y)
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                val inp = input ?: return Velocity.Zero
                if (coord.scrollHandedOff) {
                    coord.scrollHandedOff = false
                    if (!coord.pinchBegun && !coord.scrollCancelledByEvent) {
                        val session = inp.activeZoomSessionOrNull()
                        val frac = session?.let { (1f - it.scale).coerceIn(0f, 1f) } ?: 0f
                        var veto = false
                        if (session != null && session.isPastDismissThreshold) {
                            val ev = OpalusBackGestureEvent.WillCommit(frac, 0f) { veto = true }
                            dispatchEvent(ev)
                            veto = veto || ev.vetoed
                        } else {
                            dispatchEvent(OpalusBackGestureEvent.WillCancel(frac, 0f) {})
                        }
                        inp.endZoomSession(velocityPx = 0f, crossVelocityPx = coord.releasedVel.x, forceCancel = veto)
                    }
                }
                return Velocity.Zero
            }
        }
    }

    this
        .onSizeChanged {
            coord.hostSize = it
            hostSizeState = it
        }
        .nestedScroll(nestedScrollConn)
        // Initial-pass observer: tracks raw pointers for horizontal chase & two-finger pinch
        .pointerInput(input, edgeWidth, backGestureRegion) {
            if (input == null) return@pointerInput
            val screenCornerPxFallback = with(density) { 28.dp.toPx() }
            while (true) {
                awaitPointerEventScope {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val activeTrans = input.activeTransition
                    val isZoom = activeTrans.effect == OpalusPageTransition.Effect.IosZoom
                    val zoomOpts = activeTrans.zoomOptions
                    val slop = viewConfiguration.touchSlop
                    val pinchDead = slop * 0.5f

                    for (change in event.changes) {
                        if (change.pressed && change.id !in coord.pointers) {
                            if (coord.pointers.isEmpty()) {
                                coord.panPointer = change.id
                                coord.panDown = change.position
                                coord.lastPointer = change.position
                                coord.lastMoveMs = change.uptimeMillis
                                coord.release.reset()
                                coord.releasedVel = Offset.Zero
                                coord.resetScroll()
                            }
                            coord.pointers[change.id] = change.position
                            if (isZoom && zoomOpts.allowPinchDismiss && coord.pointers.size == 2 && coord.pinchPair == null) {
                                val ids = coord.pointers.keys.toList()
                                val a = coord.pointers[ids[0]]!!
                                val b = coord.pointers[ids[1]]!!
                                coord.pinchPair = ids[0] to ids[1]
                                coord.pinchDistanceAtDown = hypot(b.x - a.x, b.y - a.y)
                            }
                        } else if (change.pressed) {
                            if (change.id == coord.panPointer) {
                                coord.lastPointer = change.position
                                coord.lastMoveMs = change.uptimeMillis
                                coord.release.add(change.uptimeMillis, change.position)
                            }
                            coord.pointers[change.id] = change.position

                            val pair = coord.pinchPair
                            if (pair != null && isZoom && zoomOpts.allowPinchDismiss) {
                                val first = coord.pointers[pair.first]
                                val second = coord.pointers[pair.second]
                                if (first != null && second != null) {
                                    val dist = hypot(second.x - first.x, second.y - first.y)
                                    if (coord.pinchBegun) {
                                        if (change.id == pair.first || change.id == pair.second) {
                                            val activeSess = input.activeZoomSessionOrNull()
                                            if (activeSess != null && !coord.pinchCancelledByEvent) {
                                                activeSess.pinchUpdate(first, second, change.uptimeMillis)
                                                val frac = (1f - activeSess.scale).coerceIn(0f, 1f)
                                                val past = activeSess.isPastDismissThreshold
                                                val cancelPinch = {
                                                    if (!coord.pinchCancelledByEvent) {
                                                        coord.pinchCancelledByEvent = true
                                                        coord.pinchPair = null
                                                        coord.pinchBegun = false
                                                        input.endZoomSession(velocityPx = 0f, crossVelocityPx = 0f, forceCancel = true)
                                                    }
                                                }
                                                if (!coord.pinchCrossedThreshold && past) {
                                                    coord.pinchCrossedThreshold = true
                                                    dispatchEvent(OpalusBackGestureEvent.ThresholdReached(frac, cancelPinch))
                                                } else if (coord.pinchCrossedThreshold && !past) {
                                                    coord.pinchCrossedThreshold = false
                                                    dispatchEvent(OpalusBackGestureEvent.ThresholdRetreated(frac, cancelPinch))
                                                }
                                            }
                                            change.consume()
                                        }
                                    } else if (abs(dist - coord.pinchDistanceAtDown) >= pinchDead) {
                                        var session = input.activeZoomSessionOrNull()
                                        val focal = Offset((first.x + second.x) * 0.5f, (first.y + second.y) * 0.5f)
                                        if (session == null) {
                                            val w = hostSizeState.width.toFloat().coerceAtLeast(1f)
                                            val h = hostSizeState.height.toFloat().coerceAtLeast(1f)
                                            val screenCornerPx = with(density) { zoomOpts.displayCornerRadius.toPx() }
                                                .takeIf { it > 0f } ?: screenCornerPxFallback
                                            session = input.startZoomSession(
                                                gesture = OpalusZoomGesture.Pinch,
                                                grabPoint = focal,
                                                swipeRegion = zoomOpts.backGestureRegion,
                                                hostRect = Rect(0f, 0f, w, h),
                                                screenCornerPx = screenCornerPx,
                                            )
                                        }
                                        if (session != null) {
                                            coord.pinchBegun = true
                                            coord.pinchCrossedThreshold = false
                                            coord.pinchCancelledByEvent = false
                                            coord.scrollHandedOff = false
                                            val safeDist = dist.coerceAtLeast(1f)
                                            val anchored = coord.pinchDistanceAtDown +
                                                if (dist < coord.pinchDistanceAtDown) -pinchDead else pinchDead
                                            val halfX = (second.x - first.x) * (anchored / safeDist * 0.5f)
                                            val halfY = (second.y - first.y) * (anchored / safeDist * 0.5f)
                                            session.beginPinch(
                                                Offset(focal.x - halfX, focal.y - halfY),
                                                Offset(focal.x + halfX, focal.y + halfY),
                                                change.uptimeMillis,
                                            )
                                            session.pinchUpdate(first, second, change.uptimeMillis)
                                            val cancelPinch = {
                                                if (!coord.pinchCancelledByEvent) {
                                                    coord.pinchCancelledByEvent = true
                                                    coord.pinchPair = null
                                                    coord.pinchBegun = false
                                                    input.endZoomSession(velocityPx = 0f, crossVelocityPx = 0f, forceCancel = true)
                                                }
                                            }
                                            dispatchEvent(OpalusBackGestureEvent.Started((1f - session.scale).coerceIn(0f, 1f), cancelPinch))
                                            event.changes.forEach { it.consume() }
                                        } else {
                                            coord.pinchPair = null
                                        }
                                    }
                                }
                            } else {
                                val session = input.activeZoomSessionOrNull()
                                if (session != null && session.gesture == OpalusZoomGesture.Pan && change.id == coord.panPointer) {
                                    session.pointerMoved(change.position)
                                }
                            }
                        } else {
                            // Pointer up / cancelled
                            if (change.id == coord.panPointer) {
                                coord.releasedVel = coord.release.at(change.uptimeMillis)
                            }
                            coord.pointers.remove(change.id)
                            if (change.id == coord.panPointer) {
                                coord.panPointer = null
                            }
                            val pair = coord.pinchPair
                            if (pair != null && (change.id == pair.first || change.id == pair.second)) {
                                if (coord.pinchBegun) {
                                    val activeSess = input.activeZoomSessionOrNull()
                                    val pinchVel = activeSess?.pinchReleaseVelocity() ?: 0f
                                    val frac = activeSess?.let { (1f - it.scale).coerceIn(0f, 1f) } ?: 0f
                                    val speedDp = pinchVel / density.density
                                    coord.pinchPair = null
                                    coord.pinchBegun = false
                                    if (!coord.pinchCancelledByEvent) {
                                        var veto = false
                                        if (activeSess != null && activeSess.isPastDismissThreshold) {
                                            val ev = OpalusBackGestureEvent.WillCommit(frac, speedDp) { veto = true }
                                            dispatchEvent(ev)
                                            veto = veto || ev.vetoed
                                        } else {
                                            dispatchEvent(OpalusBackGestureEvent.WillCancel(frac, speedDp) {})
                                        }
                                        input.endZoomSession(velocityPx = pinchVel, crossVelocityPx = 0f, forceCancel = veto)
                                    }
                                } else {
                                    coord.pinchPair = null
                                }
                            }
                        }
                    }
                    if (coord.pointers.isEmpty()) {
                        coord.pinchPair = null
                        coord.pinchBegun = false
                    }
                }
            }
        }
        // Main-pass single-finger drag recognizer
        .pointerInput(gesture, edgeOnly, edgeWidth, flingVelocity, cancelVelocity, backGestureRegion) {
            val tracker = VelocityTracker()
            val recent = OpalusReleaseVelocity()

            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                if (down.isConsumed || !gesture.isEnabled ||
                    input?.excludedPointers?.contains(down.id) == true ||
                    !allow.value(down.position, size, down.type)
                ) return@awaitEachGesture
                if (down.type == PointerType.Mouse && !currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture

                val activeTrans = input?.activeTransition
                val effect = activeTrans?.effect
                val isZoom = effect == OpalusPageTransition.Effect.IosZoom
                val isIosPush = effect == OpalusPageTransition.Effect.IosPush
                val isBottomPush = effect == OpalusPageTransition.Effect.BottomPush
                val isCardMorphBack = input != null && input.topLayerHasSourceAnchor()
                val zoomOpts = activeTrans?.zoomOptions
                val bounds = size
                val widthPx = bounds.width.toFloat().coerceAtLeast(1f)
                val heightPx = bounds.height.toFloat().coerceAtLeast(1f)
                val hostRect = Rect(0f, 0f, widthPx, heightPx)
                val edgeStripPx = edgeWidth.toPx()
                val rtl = layoutDirection.value == LayoutDirection.Rtl
                val leadingDist = if (rtl) widthPx - down.position.x else down.position.x
                val startedInEdgeStrip = leadingDist <= edgeStripPx
                val effectiveEdgeOnly = edgeOnly ||
                    backGestureRegion == BackGestureRegion.LeadingEdge ||
                    activeTrans?.backGestureRegion == BackGestureRegion.LeadingEdge ||
                    (isZoom && zoomOpts?.backGestureRegion == BackGestureRegion.LeadingEdge)
                val swipeRegion = if (startedInEdgeStrip) BackGestureRegion.LeadingEdge else BackGestureRegion.Anywhere

                val defaultAxis = (explicitDirection.value ?: gesture.activeDirection).resolve(layoutDirection.value)
                var axis = defaultAxis
                var horizontal = axis == SwipeDirection.Left || axis == SwipeDirection.Right
                var sign = if (axis == SwipeDirection.Left || axis == SwipeDirection.Up) -1f else 1f
                var zoomPanMode = false
                var cardMorphMode = false

                fun primary(x: Float, y: Float): Float = sign * if (horizontal) x else y

                val span0 = if (horizontal) widthPx else heightPx
                val startPos0 = if (horizontal) down.position.x else down.position.y
                if (span0 <= 0f || (effectiveEdgeOnly && !isZoom && (if (sign > 0f) startPos0 else span0 - startPos0) > edgeStripPx)) {
                    return@awaitEachGesture
                }

                tracker.resetTracking()
                recent.reset()
                tracker.addPosition(down.uptimeMillis, down.position)
                recent.add(down.uptimeMillis, down.position)

                var claimed = false
                var claimOrigin = down.position
                var effectiveSpan = span0
                var lastMoveTime = down.uptimeMillis
                var lastFraction = 0f
                var prevZoomDragged = 0f
                var zoomSession: OpalusZoomDismissSession? = null
                var iosPushOpenedTrailing: Boolean? = null
                var crossedThreshold = false
                var cancelledByEvent = false
                val cancelActiveGesture = { cancelledByEvent = true }

                val slop = viewConfiguration.touchSlop
                val panSlop = slop * 2f
                val pushDeadZonePx = if (startedInEdgeStrip) 12.dp.toPx() else 27.dp.toPx()
                val zoomSwipeDeadZonePx = if (startedInEdgeStrip) 12.dp.toPx() else slop
                val zoomPanDeadZonePx = slop
                val screenCornerPx = with(density) { (zoomOpts?.displayCornerRadius ?: 28.dp).toPx() }

                try {
                    while (true) {
                        val event = awaitPointerEvent(if (claimed) PointerEventPass.Initial else PointerEventPass.Main)
                        if (coord.pinchBegun) {
                            // A two-finger pinch has taken over this interaction.
                            claimed = false
                            zoomSession = null
                            break
                        }
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (change.isConsumed || bounds != size) break

                        if (change.pressed) {
                            tracker.addPosition(change.uptimeMillis, change.position)
                            recent.add(change.uptimeMillis, change.position)
                            lastMoveTime = change.uptimeMillis
                        }

                        if (!claimed) {
                            if (!change.pressed) break
                            val delta = change.position - down.position

                            if (isZoom && zoomOpts != null && input != null) {
                                val horizSign = if (rtl) -1f else 1f
                                val horizDist = horizSign * delta.x
                                val downDist = delta.y
                                val canPan = zoomOpts.allowPanDismiss
                                val canSwipe = zoomOpts.allowBackSwipeDismiss && (!effectiveEdgeOnly || startedInEdgeStrip)

                                if (canPan && downDist >= zoomPanDeadZonePx && downDist > abs(delta.x) * 1.2f) {
                                    axis = SwipeDirection.Down
                                    horizontal = false
                                    sign = 1f
                                    zoomPanMode = true
                                } else if (canSwipe && !startedInEdgeStrip && horizDist <= -slop && abs(horizDist) > abs(delta.y)) {
                                    break
                                } else if (
                                    canSwipe &&
                                    horizDist >= (if (startedInEdgeStrip) slop else panSlop) &&
                                    horizDist > abs(delta.y) * 1.25f
                                ) {
                                    axis = if (rtl) SwipeDirection.Left else SwipeDirection.Right
                                    horizontal = true
                                    sign = horizSign
                                    zoomPanMode = false
                                } else if (downDist <= -slop) {
                                    break
                                } else {
                                    continue
                                }
                                effectiveSpan = if (zoomPanMode) heightPx else widthPx
                                val session = input.startZoomSession(
                                    gesture = if (zoomPanMode) OpalusZoomGesture.Pan else OpalusZoomGesture.BackSwipe,
                                    grabPoint = down.position,
                                    swipeRegion = swipeRegion,
                                    hostRect = hostRect,
                                    screenCornerPx = screenCornerPx,
                                ) ?: break
                                zoomSession = session
                                claimed = true
                                claimOrigin = down.position
                                prevZoomDragged = 0f
                            } else if (isCardMorphBack && input != null) {
                                val horizSign = if (rtl) -1f else 1f
                                val horizDist = horizSign * delta.x
                                if ((abs(delta.y) >= slop && abs(delta.y) >= abs(horizDist)) || horizDist <= -slop) break
                                if (horizDist < slop || horizDist <= abs(delta.y) * 1.2f) continue
                                axis = if (rtl) SwipeDirection.Left else SwipeDirection.Right
                                horizontal = true
                                sign = horizSign
                                cardMorphMode = true
                                if (!gesture.start(NavigationEvent.EDGE_NONE)) break
                                claimed = true
                                claimOrigin = down.position
                                effectiveSpan = widthPx * 0.7f
                            } else if (isBottomPush) {
                                val horizSign = if (rtl) -1f else 1f
                                val horizDist = horizSign * delta.x
                                val downDist = delta.y
                                val claimH = horizDist > slop && horizDist > abs(downDist) * 1.2f
                                val claimV = downDist > slop && downDist > abs(horizDist) * 1.2f
                                if (!claimV && abs(downDist) > slop && abs(downDist) >= abs(horizDist)) break
                                if (!claimH && horizDist < -slop) break
                                if (downDist < -slop) break
                                if (!claimH && !claimV) continue
                                horizontal = claimH
                                axis = if (claimH) (if (rtl) SwipeDirection.Left else SwipeDirection.Right) else SwipeDirection.Down
                                sign = if (claimH) horizSign else 1f
                                if (!gesture.start(NavigationEvent.EDGE_NONE)) break
                                claimed = true
                                claimOrigin = down.position
                                effectiveSpan = if (claimH) widthPx else heightPx
                            } else if (isIosPush) {
                                val towardTrailing = primary(delta.x, delta.y)
                                val cross = abs(delta.y)
                                if (startedInEdgeStrip) {
                                    if ((cross >= slop && cross >= abs(towardTrailing)) || towardTrailing <= -slop) break
                                    if (towardTrailing < slop || towardTrailing <= cross * 1.25f) continue
                                } else {
                                    // Anywhere region: reject wrong direction at touchSlop, accept only past panSlop (36dp)
                                    if (iosPushOpenedTrailing == null) {
                                        if (abs(towardTrailing) <= slop && cross <= slop) continue
                                        if (cross > slop && cross >= abs(towardTrailing)) break
                                        iosPushOpenedTrailing = towardTrailing > 0f
                                        if (iosPushOpenedTrailing == false) break
                                    }
                                    if (towardTrailing <= panSlop || towardTrailing <= cross * 1.25f) continue
                                }
                                val edge = when {
                                    !startedInEdgeStrip -> NavigationEvent.EDGE_NONE
                                    sign > 0f -> NavigationEvent.EDGE_LEFT
                                    else -> NavigationEvent.EDGE_RIGHT
                                }
                                if (!gesture.start(edge)) break
                                claimed = true
                                claimOrigin = down.position
                                effectiveSpan = widthPx
                            } else {
                                val distance = primary(delta.x, delta.y)
                                val cross = abs(if (horizontal) delta.y else delta.x)
                                if ((cross >= slop && cross >= abs(distance)) || distance <= -slop) break
                                if (distance < slop || distance <= cross * 1.25f) continue

                                val edge = when {
                                    !effectiveEdgeOnly || !horizontal -> NavigationEvent.EDGE_NONE
                                    sign > 0f -> NavigationEvent.EDGE_LEFT
                                    else -> NavigationEvent.EDGE_RIGHT
                                }
                                if (!gesture.start(edge)) break
                                claimed = true
                                claimOrigin = change.position
                                effectiveSpan = ((if (horizontal) widthPx else heightPx) - distance).coerceAtLeast(1f)
                            }
                            if (claimed) {
                                dispatchEvent(OpalusBackGestureEvent.Started(0f, cancelActiveGesture))
                                if (cancelledByEvent) break
                            }
                        }

                        change.consume()

                        if (isZoom && zoomSession != null) {
                            if (zoomPanMode) {
                                val curDragged = change.position.y - down.position.y
                                if (curDragged > zoomPanDeadZonePx || prevZoomDragged > zoomPanDeadZonePx) {
                                    val deltaPast = max(curDragged, zoomPanDeadZonePx) - max(prevZoomDragged, zoomPanDeadZonePx)
                                    if (deltaPast != 0f) zoomSession.dragUpdate(deltaPast)
                                }
                                prevZoomDragged = curDragged
                                zoomSession.pointerMoved(change.position)
                                lastFraction = (1f - zoomSession.scale).coerceIn(0f, 1f)
                            } else {
                                val curDragged = primary(change.position.x - down.position.x, 0f)
                                if (curDragged > zoomSwipeDeadZonePx) {
                                    if (prevZoomDragged <= zoomSwipeDeadZonePx) {
                                        val boundary = Offset(
                                            down.position.x + sign * zoomSwipeDeadZonePx,
                                            down.position.y,
                                        )
                                        zoomSession.pointerMoved(boundary)
                                    }
                                    val deltaPast = curDragged - max(prevZoomDragged, zoomSwipeDeadZonePx)
                                    zoomSession.dragUpdate(deltaPast)
                                    zoomSession.pointerMoved(change.position)
                                } else if (prevZoomDragged > zoomSwipeDeadZonePx) {
                                    zoomSession.dragUpdate(zoomSwipeDeadZonePx - prevZoomDragged)
                                    zoomSession.pointerMoved(change.position)
                                }
                                prevZoomDragged = curDragged
                                lastFraction = (1f - zoomSession.scale).coerceIn(0f, 1f)
                            }
                        } else if (cardMorphMode && input != null) {
                            val dx = primary(change.position.x - claimOrigin.x, 0f).coerceAtLeast(0f)
                            val dy = change.position.y - claimOrigin.y
                            val frac = (dx / effectiveSpan).coerceIn(0f, 1f)
                            lastFraction = frac
                            input.updateCardMorphBack(frac, dy)
                        } else if (isIosPush) {
                            val travel = primary(change.position.x - down.position.x, 0f)
                            val effectiveTravel = (travel - pushDeadZonePx).coerceAtLeast(0f)
                            val frac = (effectiveTravel / widthPx).coerceIn(0f, 1f)
                            lastFraction = frac
                            gesture.progress(frac)
                        } else {
                            val travel = primary(change.position.x - claimOrigin.x, change.position.y - claimOrigin.y)
                            val frac = (travel / effectiveSpan).coerceIn(0f, 1f)
                            lastFraction = frac
                            gesture.progress(frac)
                        }

                        // Emit threshold-crossing / retreat events with instant cancellation hook.
                        val pastThresholdNow = when {
                            isZoom && zoomSession != null -> zoomSession.isPastDismissThreshold
                            isIosPush -> lastFraction >= (if (startedInEdgeStrip) 0.53f else 0.42f)
                            else -> lastFraction >= currentThreshold.value
                        }
                        if (!crossedThreshold && pastThresholdNow) {
                            crossedThreshold = true
                            dispatchEvent(OpalusBackGestureEvent.ThresholdReached(lastFraction, cancelActiveGesture))
                        } else if (crossedThreshold && !pastThresholdNow) {
                            crossedThreshold = false
                            dispatchEvent(OpalusBackGestureEvent.ThresholdRetreated(lastFraction, cancelActiveGesture))
                        }
                        if (cancelledByEvent) break

                        if (!change.pressed) {
                            val idleMs = (change.uptimeMillis - lastMoveTime).coerceAtLeast(0L)
                            val rawVel = if (idleMs > 40L) {
                                Offset.Zero
                            } else {
                                val tv = tracker.calculateVelocity()
                                val fb = recent.at(change.uptimeMillis)
                                Offset(recent.reported(tv.x, fb.x), recent.reported(tv.y, fb.y))
                            }
                            val primVelPx = primary(rawVel.x, rawVel.y)
                            val crossVelPx = if (horizontal) rawVel.y else rawVel.x
                            val speedDp = primVelPx / density.density
                            val speedWidths = primVelPx / effectiveSpan

                            if (isZoom && input != null) {
                                val willCommitZoom = zoomSession?.isPastDismissThreshold == true ||
                                    (zoomSession != null && speedWidths > 1.2f)
                                var veto = false
                                if (willCommitZoom) {
                                    val ev = OpalusBackGestureEvent.WillCommit(lastFraction, speedDp) { veto = true }
                                    dispatchEvent(ev)
                                    veto = veto || ev.vetoed
                                } else {
                                    dispatchEvent(OpalusBackGestureEvent.WillCancel(lastFraction, speedDp) {})
                                }
                                claimed = false
                                zoomSession = null
                                input.endZoomSession(velocityPx = primVelPx, crossVelocityPx = crossVelPx, forceCancel = veto)
                            } else if (cardMorphMode && input != null) {
                                var commit = lastFraction > 0f && speedDp > -cancelVelocity
                                if (commit) {
                                    val ev = OpalusBackGestureEvent.WillCommit(lastFraction, speedDp) { commit = false }
                                    dispatchEvent(ev)
                                    if (ev.vetoed) commit = false
                                } else {
                                    dispatchEvent(OpalusBackGestureEvent.WillCancel(lastFraction, speedDp) {})
                                }
                                claimed = false
                                input.settleCardMorphBack(commit)
                            } else if (isIosPush && input != null) {
                                val iosThresh = if (startedInEdgeStrip) 0.53f else 0.42f
                                var commit = decide.value?.invoke(SwipeRelease(lastFraction, speedDp))
                                    ?: (lastFraction > 0f && (lastFraction + speedWidths * 0.12f) >= iosThresh)
                                if (commit) {
                                    val ev = OpalusBackGestureEvent.WillCommit(lastFraction, speedDp) { commit = false }
                                    dispatchEvent(ev)
                                    if (ev.vetoed) commit = false
                                } else {
                                    dispatchEvent(OpalusBackGestureEvent.WillCancel(lastFraction, speedDp) {})
                                }
                                claimed = false
                                if (commit) {
                                    input.settleCommit(progressVelocity = speedWidths)
                                } else {
                                    input.settleCancel(progressVelocity = speedWidths)
                                }
                            } else if (input != null) {
                                val thresh = currentThreshold.value
                                var commit = decide.value?.invoke(SwipeRelease(lastFraction, speedDp))
                                    ?: (lastFraction > 0f && speedDp > -cancelVelocity && (lastFraction >= thresh || speedDp >= flingVelocity))
                                if (commit) {
                                    val ev = OpalusBackGestureEvent.WillCommit(lastFraction, speedDp) { commit = false }
                                    dispatchEvent(ev)
                                    if (ev.vetoed) commit = false
                                } else {
                                    dispatchEvent(OpalusBackGestureEvent.WillCancel(lastFraction, speedDp) {})
                                }
                                claimed = false
                                if (commit) {
                                    input.settleCommit(progressVelocity = speedWidths.coerceAtLeast(0f))
                                } else {
                                    input.settleCancel(progressVelocity = speedWidths)
                                }
                            } else {
                                claimed = false
                                gesture.cancel()
                            }
                            break
                        }
                    }
                } finally {
                    if (claimed) {
                        if (isZoom && input != null) {
                            zoomSession = null
                            input.endZoomSession(velocityPx = 0f, crossVelocityPx = 0f, forceCancel = true)
                        } else if (cardMorphMode && input != null) {
                            input.settleCardMorphBack(commit = false)
                        } else if (input != null) {
                            input.settleCancel()
                        } else {
                            gesture.cancel()
                        }
                    }
                }
            }
        }
}
