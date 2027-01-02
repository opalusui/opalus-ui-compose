package io.github.opalusui.opalus.ui.navigation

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
import io.github.opalusui.opalus.ui.animation.GestureReference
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
import io.github.opalusui.opalus.ui.animation.BackGestureRegion
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.OpalusScrollHandoff
import io.github.opalusui.opalus.ui.animation.SwipeDirection
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max

/**
 * Excludes this composable's hit area from triggering [Modifier.opalusSwipeBack],
 * including controls that do not consume the initial down event.
 *
 * @param enabled When `false`, this modifier is a no-op.
 * @param directions Optional set of swipe directions to exclude. When `null`, all directions
 * (and two-finger zoom pinch) are excluded.
 */
fun Modifier.excludeSwipeBack(
    enabled: Boolean = true,
    directions: Set<SwipeDirection>? = null,
): Modifier = composed {
    if (!enabled) return@composed this
    val input = LocalInput.current ?: return@composed this
    val currentDirs = rememberUpdatedState(directions)
    pointerInput(input) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val token = input.addExclusion(down.id, currentDirs.value)
            try {
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                } while (event.changes.any { it.id == down.id && it.pressed })
            } finally {
                input.removeExclusion(down.id, token)
            }
        }
    }
}

/**
 * Marks this composable's hit area as an explicit swipe-back handle.
 *
 * - Under [BackGestureRegion.HandleOnly], gestures may **only** begin inside an active handle.
 * - Under [BackGestureRegion.LeadingEdge], gestures may begin either in the leading edge strip
 *   or inside an active handle (for example, a top bar or sheet grabber).
 * - Nested [Modifier.excludeSwipeBack] regions still take precedence over handles.
 *
 * @param enabled When `false`, this modifier is a no-op.
 * @param directions Optional set of swipe directions allowed from this handle (`null` = all).
 */
fun Modifier.swipeBackHandle(
    enabled: Boolean = true,
    directions: Set<SwipeDirection>? = null,
): Modifier = composed {
    if (!enabled) return@composed this
    val input = LocalInput.current ?: return@composed this
    val currentDirs = rememberUpdatedState(directions)
    pointerInput(input) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val token = input.addHandle(down.id, currentDirs.value)
            try {
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                } while (event.changes.any { it.id == down.id && it.pressed })
            } finally {
                input.removeHandle(down.id, token)
            }
        }
    }
}

/**
 * Overrides the nested vertical scroll handoff policy ([OpalusScrollHandoff]) for scrollable
 * containers inside this composable's hit area. When nested, the innermost modifier wins.
 */
fun Modifier.opalusScrollHandoff(
    policy: OpalusScrollHandoff,
): Modifier = composed {
    val input = LocalInput.current ?: return@composed this
    val currentPolicy = rememberUpdatedState(policy)
    pointerInput(input) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val token = input.addScrollHandoff(down.id, currentPolicy.value)
            try {
                do {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                } while (event.changes.any { it.id == down.id && it.pressed })
            } finally {
                input.removeScrollHandoff(down.id, token)
            }
        }
    }
}

private fun resolveEffectiveRegion(
    modifierRegion: BackGestureRegion,
    transitionRegion: BackGestureRegion?,
): BackGestureRegion = when {
    modifierRegion == BackGestureRegion.HandleOnly ||
        transitionRegion == BackGestureRegion.HandleOnly -> BackGestureRegion.HandleOnly
    modifierRegion == BackGestureRegion.LeadingEdge ||
        transitionRegion == BackGestureRegion.LeadingEdge -> BackGestureRegion.LeadingEdge
    else -> BackGestureRegion.Anywhere
}

data class SwipeRelease(val fraction: Float, val velocityDpPerSecond: Float)

private class ZoomGestureCoordState {
    val pointers = mutableMapOf<PointerId, Offset>()
    var panPointer: PointerId? = null
    var panPointerType: PointerType = PointerType.Touch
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
    var lastScrollHostY: Float = Float.NaN
    var genericScrollActive: Boolean = false
    var genericScrollTravelPx: Float = 0f
    var genericScrollSign: Float = 1f
    var genericScrollSpanPx: Float = 1f
    var genericScrollCommitThreshold: Float = 0.35f
    var pinchCrossedThreshold: Boolean = false
    var pinchCancelledByEvent: Boolean = false

    fun resetScroll() {
        dragFromTop = false
        sawScroll = false
        scrollHandedOff = false
        scrollCrossedThreshold = false
        scrollCancelledByEvent = false
        lastScrollHostY = Float.NaN
        genericScrollActive = false
        genericScrollTravelPx = 0f
    }
}

private fun verticalScrollDismissSign(
    transition: OpalusPageTransition,
    resolvedAxis: SwipeDirection,
): Float? = when {
    transition.effect == OpalusPageTransition.Effect.IosZoom -> {
        if (!transition.zoomOptions.allowPanDismiss) null
        else if (transition.direction == SwipeDirection.Up) -1f else 1f
    }
    transition.effect == OpalusPageTransition.Effect.BottomPush -> 1f
    resolvedAxis == SwipeDirection.Down -> 1f
    resolvedAxis == SwipeDirection.Up -> -1f
    else -> null
}

/**
 * Enables interactive swipe-back, Zoom pan/back-swipe/two-finger-pinch dismissal, and
 * top-of-scroll seamless handoff wired directly into [OpalusTransitionHost]'s physics compositor.
 */
fun Modifier.opalusSwipeBack(
    enabled: Boolean = true,
    direction: SwipeDirection? = null,
    edgeWidth: Dp = 20.dp,
    threshold: Float? = null,
    flingVelocity: Float = 450f,
    cancelVelocity: Float = 150f,
    backGestureRegion: BackGestureRegion = BackGestureRegion.Anywhere,
    shouldCommit: ((SwipeRelease) -> Boolean)? = null,
    onGestureEvent: ((OpalusBackGestureEvent) -> Unit)? = null,
    scrollHandoff: OpalusScrollHandoff? = null,
    canStartGesture: ((offset: Offset, size: IntSize, direction: SwipeDirection, pointerType: PointerType) -> Boolean)? = null,
): Modifier = composed {
    require(
        (threshold == null || threshold in 0f..1f) &&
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
    val canStartCb = rememberUpdatedState(canStartGesture)
    val currentScrollHandoff = rememberUpdatedState(scrollHandoff)
    val decide = rememberUpdatedState(shouldCommit)
    val gestureEventCb = rememberUpdatedState(onGestureEvent)
    if (!enabled) return@composed this

    fun dispatchEvent(event: OpalusBackGestureEvent) {
        gestureEventCb.value?.invoke(event)
        input?.dispatchGestureEvent(event)
    }

    val activeTransitionForPolicy = input?.activeTransition
    val effectiveRegionNow = resolveEffectiveRegion(
        modifierRegion = backGestureRegion,
        transitionRegion = activeTransitionForPolicy?.backGestureRegion,
    )
    val isEdgeRestrictedNow = effectiveRegionNow == BackGestureRegion.LeadingEdge
    val activeGestureModeNow = input?.activeGestureMode ?: OpalusGestureMode.Hybrid
    val platformMetrics = rememberPlatformBackGestureMetrics(
        requestedEdgeWidth = edgeWidth,
        layoutDirection = layoutDirection.value,
        edgeRestricted = isEdgeRestrictedNow,
        gestureMode = activeGestureModeNow,
    )
    val currentPlatformMetrics = rememberUpdatedState(platformMetrics)

    val coord = remember { ZoomGestureCoordState() }
    var hostSizeState by remember { mutableStateOf(IntSize.Zero) }
    val touchSlopPx = with(density) { 18.dp.toPx() }
    val pinchDeadZonePx = touchSlopPx * 0.5f

    val nestedScrollConn = remember(input, gesture, density, edgeWidth, flingVelocity, cancelVelocity, backGestureRegion) {
        object : NestedScrollConnection {
            private fun cancelGenericScroll(inp: BackInput) {
                if (!coord.scrollCancelledByEvent) {
                    coord.scrollCancelledByEvent = true
                    coord.scrollHandedOff = false
                    coord.lastScrollHostY = Float.NaN
                    coord.genericScrollActive = false
                    coord.genericScrollTravelPx = 0f
                    inp.settleCancel(0f)
                }
            }

            private fun settleGenericScroll(inp: BackInput, availableVelY: Float) {
                val frac = (coord.genericScrollTravelPx / coord.genericScrollSpanPx).coerceIn(0f, 1f)
                val signedVelY = coord.genericScrollSign * availableVelY
                val speedDp = signedVelY / density.density
                val speedWidths = signedVelY / coord.genericScrollSpanPx
                val detached = inp.mustFinishExit
                var commit = detached || (decide.value?.invoke(SwipeRelease(frac, speedDp)) ?: (
                    frac > 0f && speedDp > -cancelVelocity &&
                        (frac >= coord.genericScrollCommitThreshold || speedDp >= flingVelocity)
                    ))
                var veto = false
                if (!detached) {
                    if (commit) {
                        val ev = OpalusBackGestureEvent.WillCommit(frac, speedDp) { veto = true }
                        dispatchEvent(ev)
                        if (ev.vetoed || veto) commit = false
                    } else {
                        dispatchEvent(OpalusBackGestureEvent.WillCancel(frac, speedDp) {})
                    }
                }
                coord.genericScrollActive = false
                coord.genericScrollTravelPx = 0f
                if (commit) {
                    inp.settleCommit(speedWidths.coerceAtLeast(0f))
                } else {
                    inp.settleCancel(speedWidths)
                }
            }

            // Use stationary host-space pointer deltas when an active touch pointer is tracked so
            // scaling/translating the page during dismissal (Zoom, FullScreenCover, BottomPush,
            // Slide, Custom) cannot distort child-local nestedScroll deltas.
            private fun resolveVerticalDelta(availableY: Float, panSign: Float): Float {
                if (coord.panPointer != null && !coord.lastScrollHostY.isNaN()) {
                    val hostY = coord.lastPointer.y
                    val hostDelta = panSign * (hostY - coord.lastScrollHostY)
                    coord.lastScrollHostY = hostY
                    return hostDelta
                }
                return panSign * availableY
            }

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val inp = input ?: return Offset.Zero
                if (source != NestedScrollSource.UserInput || !coord.scrollHandedOff || coord.pinchBegun || coord.scrollCancelledByEvent) {
                    return Offset.Zero
                }
                if (coord.genericScrollActive) {
                    val signedDelta = resolveVerticalDelta(available.y, coord.genericScrollSign)
                    val prevTravel = coord.genericScrollTravelPx
                    val nextTravel = prevTravel + signedDelta
                    if (nextTravel <= 0f) {
                        // Smoothly hand scroll control back to the list once reversed to 0.
                        val usedY = if (prevTravel > 0f) -coord.genericScrollSign * prevTravel else 0f
                        coord.genericScrollTravelPx = 0f
                        coord.genericScrollActive = false
                        coord.scrollHandedOff = false
                        coord.scrollCrossedThreshold = false
                        coord.lastScrollHostY = Float.NaN
                        gesture.progress(0f)
                        inp.settleCancel(0f)
                        return Offset(0f, usedY)
                    }
                    coord.genericScrollTravelPx = nextTravel
                    val frac = (coord.genericScrollTravelPx / coord.genericScrollSpanPx).coerceIn(0f, 1f)
                    gesture.progress(frac)
                    val past = frac >= coord.genericScrollCommitThreshold
                    val cancelScroll = { cancelGenericScroll(inp) }
                    if (!coord.scrollCrossedThreshold && past) {
                        coord.scrollCrossedThreshold = true
                        dispatchEvent(OpalusBackGestureEvent.ThresholdReached(frac, cancelScroll))
                    } else if (coord.scrollCrossedThreshold && !past) {
                        coord.scrollCrossedThreshold = false
                        dispatchEvent(OpalusBackGestureEvent.ThresholdRetreated(frac, cancelScroll))
                    }
                    return Offset(0f, available.y)
                }
                val session = inp.activeZoomSessionOrNull() ?: return Offset.Zero
                val panSign = if (inp.activeTransition.direction == SwipeDirection.Up) -1f else 1f
                val signedDelta = resolveVerticalDelta(available.y, panSign)
                val prevTravel = session.currentTravelPx
                if (prevTravel + signedDelta <= 0f && signedDelta <= 0f) {
                    val usedY = if (prevTravel > 0f) -panSign * prevTravel else 0f
                    coord.scrollHandedOff = false
                    coord.scrollCrossedThreshold = false
                    coord.lastScrollHostY = Float.NaN
                    inp.endZoomSession(velocityPx = 0f, crossVelocityPx = 0f, forceCancel = true)
                    return Offset(0f, usedY)
                }
                session.dragUpdate(signedDelta)
                if (coord.panPointer != null) {
                    session.pointerMoved(coord.lastPointer)
                }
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
                if (!gesture.isEnabled) return Offset.Zero
                val trans = inp.activeTransition
                val resolvedAxis = (explicitDirection.value ?: gesture.activeDirection).resolve(layoutDirection.value)
                val panSign = verticalScrollDismissSign(trans, resolvedAxis) ?: return Offset.Zero
                val verticalAxis = if (panSign > 0f) SwipeDirection.Down else SwipeDirection.Up
                val panId = coord.panPointer
                if (panId != null && inp.isPointerExcluded(panId, verticalAxis, layoutDirection.value)) {
                    return Offset.Zero
                }
                val handoffPolicy = (panId?.let { inp.scrollHandoffOverrideFor(it) })
                    ?: currentScrollHandoff.value
                    ?: trans.scrollHandoff
                if (handoffPolicy == OpalusScrollHandoff.Disabled) return Offset.Zero
                val size = coord.hostSize
                if (size.width <= 0 || size.height <= 0) return Offset.Zero
                if (canStartCb.value?.invoke(coord.panDown, size, verticalAxis, coord.panPointerType) == false) return Offset.Zero
                val bottomInsetPx = currentPlatformMetrics.value.bottomSystemGestureInsetPx
                if (panSign < 0f && bottomInsetPx > 0f && coord.panDown.y >= size.height - bottomInsetPx) {
                    return Offset.Zero
                }
                val isZoom = trans.effect == OpalusPageTransition.Effect.IosZoom
                val effectiveRegion = resolveEffectiveRegion(
                    modifierRegion = backGestureRegion,
                    transitionRegion = trans.backGestureRegion,
                )
                val inHandle = panId != null && inp.isPointerInHandle(panId, verticalAxis, layoutDirection.value)
                when (effectiveRegion) {
                    BackGestureRegion.HandleOnly -> if (!inHandle) return Offset.Zero
                    BackGestureRegion.LeadingEdge -> if (!isZoom && !inHandle) {
                        val edgePx = with(density) { edgeWidth.toPx() }
                        val dist = if (panSign > 0f) coord.panDown.y else size.height - coord.panDown.y
                        if (dist > edgePx) return Offset.Zero
                    }
                    BackGestureRegion.Anywhere -> Unit
                }
                val signedAvail = panSign * available.y
                if (!coord.sawScroll) {
                    coord.sawScroll = true
                    coord.dragFromTop = (consumed.y == 0f && signedAvail > 0f)
                }
                val canHandoff = when (handoffPolicy) {
                    OpalusScrollHandoff.AtRestOnly -> coord.dragFromTop && signedAvail > 0f
                    OpalusScrollHandoff.Continuous -> signedAvail > 0f
                    OpalusScrollHandoff.Disabled -> false
                }
                if (canHandoff) {
                    if (isZoom) {
                        var session = inp.activeZoomSessionOrNull()
                        val cancelScroll = {
                            if (!coord.scrollCancelledByEvent) {
                                coord.scrollCancelledByEvent = true
                                coord.scrollHandedOff = false
                                inp.endZoomSession(velocityPx = 0f, crossVelocityPx = 0f, forceCancel = true)
                            }
                        }
                        if (session == null) {
                            val hostRect = Rect(0f, 0f, size.width.toFloat(), size.height.toFloat())
                            val screenCornerPx = with(density) { trans.zoomOptions.displayCornerRadius.toPx() }
                            session = inp.startZoomSession(
                                gesture = OpalusZoomGesture.Pan,
                                grabPoint = if (coord.dragFromTop) coord.panDown else coord.lastPointer,
                                swipeRegion = trans.backGestureRegion,
                                hostRect = hostRect,
                                screenCornerPx = screenCornerPx,
                            ) ?: return Offset.Zero
                            if (coord.dragFromTop) {
                                val travelled = panSign * (coord.lastPointer.y - coord.panDown.y)
                                val catchUp = max(0f, travelled - touchSlopPx - signedAvail)
                                if (catchUp > 0f) session.dragUpdate(catchUp)
                            }
                            coord.scrollCrossedThreshold = false
                            dispatchEvent(OpalusBackGestureEvent.Started((1f - session.scale).coerceIn(0f, 1f), cancelScroll))
                            if (coord.scrollCancelledByEvent) return Offset.Zero
                        }
                        session.dragUpdate(signedAvail)
                        if (coord.panPointer != null) {
                            session.pointerMoved(coord.lastPointer)
                            coord.lastScrollHostY = coord.lastPointer.y
                        }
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
                    } else {
                        val cancelScroll = { cancelGenericScroll(inp) }
                        if (!coord.genericScrollActive) {
                            if (!gesture.start(GestureEdge.EDGE_NONE)) return Offset.Zero
                            coord.genericScrollActive = true
                            coord.genericScrollSign = panSign
                            coord.genericScrollSpanPx = size.height.toFloat().coerceAtLeast(1f)
                            coord.genericScrollCommitThreshold = trans.swipeThreshold ?: currentThreshold.value ?: 0.35f
                            coord.genericScrollTravelPx = 0f
                            coord.scrollCrossedThreshold = false
                            dispatchEvent(OpalusBackGestureEvent.Started(0f, cancelScroll))
                            if (coord.scrollCancelledByEvent) return Offset.Zero
                        }
                        coord.genericScrollTravelPx = (coord.genericScrollTravelPx + signedAvail).coerceAtLeast(0f)
                        if (coord.panPointer != null) {
                            coord.lastScrollHostY = coord.lastPointer.y
                        }
                        coord.scrollHandedOff = true
                        val frac = (coord.genericScrollTravelPx / coord.genericScrollSpanPx).coerceIn(0f, 1f)
                        gesture.progress(frac)
                        val past = frac >= coord.genericScrollCommitThreshold
                        if (!coord.scrollCrossedThreshold && past) {
                            coord.scrollCrossedThreshold = true
                            dispatchEvent(OpalusBackGestureEvent.ThresholdReached(frac, cancelScroll))
                        } else if (coord.scrollCrossedThreshold && !past) {
                            coord.scrollCrossedThreshold = false
                            dispatchEvent(OpalusBackGestureEvent.ThresholdRetreated(frac, cancelScroll))
                        }
                        return Offset(0f, available.y)
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val inp = input ?: return Velocity.Zero
                if (!coord.scrollHandedOff) return Velocity.Zero
                coord.scrollHandedOff = false
                coord.lastScrollHostY = Float.NaN
                if (coord.pinchBegun || coord.scrollCancelledByEvent) return Velocity.Zero
                if (coord.genericScrollActive) {
                    settleGenericScroll(inp, available.y)
                    return Velocity(0f, available.y)
                }
                val session = inp.activeZoomSessionOrNull()
                val frac = session?.let { (1f - it.scale).coerceIn(0f, 1f) } ?: 0f
                val panSign = if (inp.activeTransition.direction == SwipeDirection.Up) -1f else 1f
                val signedVelY = panSign * available.y
                val speedDp = signedVelY / density.density
                val crossVel = coord.releasedVel.x
                var veto = false
                if (session != null && session.isPastDismissThreshold) {
                    val ev = OpalusBackGestureEvent.WillCommit(frac, speedDp) { veto = true }
                    dispatchEvent(ev)
                    veto = veto || ev.vetoed
                } else {
                    dispatchEvent(OpalusBackGestureEvent.WillCancel(frac, speedDp) {})
                }
                inp.endZoomSession(velocityPx = signedVelY, crossVelocityPx = crossVel, forceCancel = veto)
                return Velocity(0f, available.y)
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                val inp = input ?: return Velocity.Zero
                if (coord.scrollHandedOff) {
                    coord.scrollHandedOff = false
                    coord.lastScrollHostY = Float.NaN
                    if (!coord.pinchBegun && !coord.scrollCancelledByEvent) {
                        if (coord.genericScrollActive) {
                            settleGenericScroll(inp, 0f)
                            return Velocity.Zero
                        }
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
        .platformLeadingEdgeGestureExclusion(
            enabled = platformMetrics.shouldExcludeLeadingEdge,
            edgeWidth = edgeWidth,
            rtl = layoutDirection.value == LayoutDirection.Rtl,
        )
        .onSizeChanged {
            coord.hostSize = it
            hostSizeState = it
        }
        .nestedScroll(nestedScrollConn)
        // Initial-pass observer: tracks raw pointers for horizontal chase & two-finger pinch
        .pointerInput(input, edgeWidth, backGestureRegion) {
            if (input == null) return@pointerInput
            val screenCornerPxFallback = with(density) { 28.dp.toPx() }
            try {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val activeTrans = input.activeTransition
                    val isZoom = activeTrans.effect == OpalusPageTransition.Effect.IosZoom
                    val zoomOpts = activeTrans.zoomOptions
                    val slop = viewConfiguration.touchSlop
                    val pinchDead = slop * 0.5f

                    // Self-heal if a prior gesture ended without delivering UP/CANCEL: when all
                    // pointers in this event were previously up, this is guaranteed to be a fresh gesture.
                    if (event.changes.any { it.pressed } && event.changes.none { it.previousPressed } &&
                        coord.pointers.isNotEmpty()
                    ) {
                        coord.pointers.clear()
                        coord.panPointer = null
                        coord.pinchPair = null
                        coord.pinchBegun = false
                    }

                    for (change in event.changes) {
                        if (change.pressed && change.id !in coord.pointers) {
                            if (coord.pointers.isEmpty() || coord.panPointer == null) {
                                coord.panPointer = change.id
                                coord.panPointerType = change.type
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
                                val pinchExcluded = input.isPointerExcludedAll(ids[0]) || input.isPointerExcludedAll(ids[1])
                                val pinchRegion = resolveEffectiveRegion(
                                    modifierRegion = backGestureRegion,
                                    transitionRegion = activeTrans.backGestureRegion,
                                )
                                val pinchBlockedByHandle = pinchRegion == BackGestureRegion.HandleOnly &&
                                    !input.isPointerInHandle(ids[0], activeTrans.direction.resolve(layoutDirection.value), layoutDirection.value) &&
                                    !input.isPointerInHandle(ids[1], activeTrans.direction.resolve(layoutDirection.value), layoutDirection.value)
                                val a = coord.pointers[ids[0]]
                                val b = coord.pointers[ids[1]]
                                if (!pinchExcluded && !pinchBlockedByHandle && a != null && b != null) {
                                    coord.pinchPair = ids[0] to ids[1]
                                    coord.pinchDistanceAtDown = hypot(b.x - a.x, b.y - a.y)
                                }
                            }
                        } else if (change.pressed) {
                            if (coord.panPointer == null) {
                                coord.panPointer = change.id
                                coord.panPointerType = change.type
                            }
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
                                                swipeRegion = activeTrans.backGestureRegion,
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
                                val nextId = coord.pointers.keys.firstOrNull()
                                coord.panPointer = nextId
                                if (nextId != null) {
                                    coord.pointers[nextId]?.let {
                                        coord.panDown = it
                                        coord.lastPointer = it
                                    }
                                }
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
            } finally {
                coord.pointers.clear()
                if (coord.pinchBegun) {
                    coord.pinchPair = null
                    coord.pinchBegun = false
                    input.endZoomSession(velocityPx = 0f, crossVelocityPx = 0f, forceCancel = true)
                }
            }
        }
        // Main-pass single-finger drag recognizer
        .pointerInput(gesture, edgeWidth, flingVelocity, cancelVelocity, backGestureRegion) {
            val tracker = VelocityTracker()
            val recent = OpalusReleaseVelocity()

            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                if (!gesture.isEnabled ||
                    input?.isPointerExcludedAll(down.id) == true
                ) return@awaitEachGesture
                if (down.type == PointerType.Mouse && !currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture

                val moving = input?.movingLayer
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
                val platform = currentPlatformMetrics.value
                val edgeStripPx = platform.effectiveLeadingEdgePx
                val rtl = layoutDirection.value == LayoutDirection.Rtl
                // Snapshot once. A finger may leave this strip while crossing slop or dragging.
                val reference = activeTrans?.gestureReference ?: GestureReference.Host
                val follow = moving != null && reference != GestureReference.Host && activeTrans != null
                var hitRect = hostRect
                val point = down.position
                var local = point
                if (follow) {
                    val progress = moving.progress.value.coerceIn(0f, 1f)
                    // The renderer resets its slide transform at .999.
                    val slideProgress = if (progress >= .999f) 1f else progress
                    val custom = activeTrans.gestureBounds
                    when {
                        custom != null -> hitRect = custom(progress, hostRect, rtl)
                        isIosPush -> local = Offset(point.x - pushOffset(widthPx, slideProgress, if (rtl) -1f else 1f), point.y)
                        isBottomPush -> local = Offset(point.x, point.y - pushOffset(heightPx, slideProgress, 1f))
                        isZoom -> hitRect = input.zoomHitBounds(moving, hostRect)
                    }
                }
                val inLayer = !follow || hitRect.contains(local)
                val useHost = reference == GestureReference.HostOrLayer
                if (!inLayer && !useHost) return@awaitEachGesture
                val leadingDist = if (rtl) hitRect.right - local.x else local.x - hitRect.left
                val startedInEdgeStrip = (inLayer && leadingDist <= edgeStripPx) ||
                    (useHost && (if (rtl) widthPx - point.x else point.x) <= edgeStripPx)
                val effectiveRegion = resolveEffectiveRegion(
                    modifierRegion = backGestureRegion,
                    transitionRegion = activeTrans?.backGestureRegion,
                )
                val effectiveEdgeOnly = effectiveRegion == BackGestureRegion.LeadingEdge
                val effectiveHandleOnly = effectiveRegion == BackGestureRegion.HandleOnly
                val swipeRegion = if (startedInEdgeStrip) BackGestureRegion.LeadingEdge else BackGestureRegion.Anywhere

                val commitThreshold = activeTrans?.swipeThreshold
                    ?: currentThreshold.value
                    ?: when {
                        !isIosPush -> 0.35f
                        startedInEdgeStrip -> 0.53f
                        else -> 0.42f
                    }
                val defaultAxis = (explicitDirection.value ?: gesture.activeDirection).resolve(layoutDirection.value)
                var axis = defaultAxis
                var horizontal = axis == SwipeDirection.Left || axis == SwipeDirection.Right
                var sign = if (axis == SwipeDirection.Left || axis == SwipeDirection.Up) -1f else 1f
                var zoomPanMode = false
                var zoomFromMoving = false
                var cardMorphMode = false

                fun primary(x: Float, y: Float): Float = sign * if (horizontal) x else y

                val span0 = if (horizontal) widthPx else heightPx
                val startPos0 = if (horizontal) down.position.x else down.position.y
                if (span0 <= 0f) return@awaitEachGesture
                if (!isZoom) {
                    if (input?.isPointerExcluded(down.id, defaultAxis, layoutDirection.value) == true) {
                        return@awaitEachGesture
                    }
                    if (canStartCb.value?.invoke(down.position, bounds, defaultAxis, down.type) == false) {
                        return@awaitEachGesture
                    }
                }
                if (!horizontal && sign < 0f && platform.bottomSystemGestureInsetPx > 0f &&
                    down.position.y >= heightPx - platform.bottomSystemGestureInsetPx
                ) {
                    return@awaitEachGesture
                }
                val startedInDefaultHandle = input?.isPointerInHandle(down.id, defaultAxis, layoutDirection.value) == true
                if (effectiveHandleOnly && !isZoom && !startedInDefaultHandle) {
                    return@awaitEachGesture
                }
                if (effectiveEdgeOnly && !isZoom && !startedInDefaultHandle) {
                    val near = if (horizontal) hitRect.left else hitRect.top
                    val far = if (horizontal) hitRect.right else hitRect.bottom
                    val axisPosition = if (horizontal) local.x else local.y
                    val layerDistance = if (sign > 0f) axisPosition - near else far - axisPosition
                    val hostDistance = if (sign > 0f) startPos0 else span0 - startPos0
                    if (!(inLayer && layerDistance <= edgeStripPx || useHost && hostDistance <= edgeStripPx)) {
                        return@awaitEachGesture
                    }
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
                var grabFraction = 0f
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

                            if (moving != null && isZoom && zoomOpts != null && !input.isLayerRemoved(moving)) {
                                // iOS 18 Zoom: catching a page mid-flight (entering, rebounding, or landing)
                                // returns directly to the 2D interactive Zoom session instead of a 1D track.
                                if (!input.isTop(moving)) break
                                val ax = abs(delta.x)
                                val ay = abs(delta.y)
                                if (max(ax, ay) < slop) continue
                                val panUp = activeTrans.direction == SwipeDirection.Up
                                val panSign = if (panUp) -1f else 1f
                                val panAxis = if (panUp) SwipeDirection.Up else SwipeDirection.Down
                                val swipeAxis = if (rtl) SwipeDirection.Left else SwipeDirection.Right
                                val panAllowed = !input.isPointerExcluded(down.id, panAxis, layoutDirection.value) &&
                                    (!effectiveHandleOnly || input.isPointerInHandle(down.id, panAxis, layoutDirection.value)) &&
                                    canStartCb.value?.invoke(down.position, bounds, panAxis, down.type) != false
                                val swipeInHandle = input.isPointerInHandle(down.id, swipeAxis, layoutDirection.value)
                                val swipeAllowed = !input.isPointerExcluded(down.id, swipeAxis, layoutDirection.value) &&
                                    (!effectiveHandleOnly || swipeInHandle) &&
                                    (!effectiveEdgeOnly || startedInEdgeStrip || swipeInHandle) &&
                                    canStartCb.value?.invoke(down.position, bounds, swipeAxis, down.type) != false
                                val canPan = zoomOpts.allowPanDismiss && panAllowed
                                val canSwipe = zoomOpts.allowBackSwipeDismiss && swipeAllowed
                                val preferHoriz = ax > ay
                                if (preferHoriz && canSwipe) {
                                    axis = if (rtl) SwipeDirection.Left else SwipeDirection.Right
                                    horizontal = true
                                    sign = if (rtl) -1f else 1f
                                    zoomPanMode = false
                                } else if (!preferHoriz && canPan) {
                                    axis = if (panUp) SwipeDirection.Up else SwipeDirection.Down
                                    horizontal = false
                                    sign = panSign
                                    zoomPanMode = true
                                } else if (canPan) {
                                    axis = if (panUp) SwipeDirection.Up else SwipeDirection.Down
                                    horizontal = false
                                    sign = panSign
                                    zoomPanMode = true
                                } else if (canSwipe) {
                                    axis = if (rtl) SwipeDirection.Left else SwipeDirection.Right
                                    horizontal = true
                                    sign = if (rtl) -1f else 1f
                                    zoomPanMode = false
                                } else {
                                    break
                                }
                                effectiveSpan = if (zoomPanMode) heightPx else widthPx
                                val session = input.startZoomSession(
                                    gesture = if (zoomPanMode) OpalusZoomGesture.Pan else OpalusZoomGesture.BackSwipe,
                                    grabPoint = change.position,
                                    swipeRegion = swipeRegion,
                                    hostRect = hostRect,
                                    screenCornerPx = screenCornerPx,
                                ) ?: break
                                zoomSession = session
                                zoomFromMoving = true
                                claimed = true
                                grabFraction = gesture.progress
                                claimOrigin = change.position
                                prevZoomDragged = 0f
                            } else if (moving != null) {
                                // A moving page can be pulled in either direction. Claim only after
                                // slop, sampling the current frame rather than the earlier down frame.
                                if (!input.isTop(moving)) break
                                val ax = abs(delta.x)
                                val ay = abs(delta.y)
                                if (max(ax, ay) < slop) continue
                                if (isBottomPush || isZoom) {
                                    horizontal = ax > ay
                                    if (isZoom && (if (horizontal) zoomOpts?.allowBackSwipeDismiss != true ||
                                            (effectiveEdgeOnly && !startedInEdgeStrip) else zoomOpts?.allowPanDismiss != true)) break
                                    sign = if (horizontal && rtl) -1f else 1f
                                } else if (if (horizontal) ay >= ax else ax >= ay) break
                                if (!gesture.start()) break
                                claimed = true
                                grabFraction = gesture.progress
                                claimOrigin = change.position
                                effectiveSpan = if (horizontal) widthPx else heightPx
                            } else if (isZoom && zoomOpts != null) {
                                val horizSign = if (rtl) -1f else 1f
                                val horizDist = horizSign * delta.x
                                val panUp = activeTrans.direction == SwipeDirection.Up
                                val panSign = if (panUp) -1f else 1f
                                val panDist = panSign * delta.y
                                val panAxis = if (panUp) SwipeDirection.Up else SwipeDirection.Down
                                val swipeAxis = if (rtl) SwipeDirection.Left else SwipeDirection.Right
                                val panAllowed = !input.isPointerExcluded(down.id, panAxis, layoutDirection.value) &&
                                    (!effectiveHandleOnly || input.isPointerInHandle(down.id, panAxis, layoutDirection.value)) &&
                                    canStartCb.value?.invoke(down.position, bounds, panAxis, down.type) != false
                                val swipeInHandle = input.isPointerInHandle(down.id, swipeAxis, layoutDirection.value)
                                val swipeAllowed = !input.isPointerExcluded(down.id, swipeAxis, layoutDirection.value) &&
                                    (!effectiveHandleOnly || swipeInHandle) &&
                                    (!effectiveEdgeOnly || startedInEdgeStrip || swipeInHandle) &&
                                    canStartCb.value?.invoke(down.position, bounds, swipeAxis, down.type) != false
                                val canPan = zoomOpts.allowPanDismiss && panAllowed
                                val canSwipe = zoomOpts.allowBackSwipeDismiss && swipeAllowed

                                if (canPan && panDist >= zoomPanDeadZonePx && panDist > abs(delta.x) * 1.2f) {
                                    axis = if (panUp) SwipeDirection.Up else SwipeDirection.Down
                                    horizontal = false
                                    sign = panSign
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
                                } else if (panDist <= -slop) {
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
                            } else if (isCardMorphBack) {
                                val horizSign = if (rtl) -1f else 1f
                                val horizDist = horizSign * delta.x
                                val allowVertical = !horizontal
                                val vertDist = if (allowVertical) sign * delta.y else 0f
                                val claimV = allowVertical && vertDist >= slop && vertDist > abs(delta.x) * 1.2f
                                val claimH = horizDist >= slop && horizDist > abs(delta.y) * 1.2f
                                if (claimV) {
                                    cardMorphMode = false
                                    if (!gesture.start(GestureEdge.EDGE_NONE)) break
                                    claimed = true
                                    claimOrigin = change.position
                                    effectiveSpan = (heightPx - vertDist).coerceAtLeast(1f)
                                } else if (claimH) {
                                    axis = if (rtl) SwipeDirection.Left else SwipeDirection.Right
                                    horizontal = true
                                    sign = horizSign
                                    cardMorphMode = true
                                    if (!gesture.start(GestureEdge.EDGE_NONE)) break
                                    claimed = true
                                    claimOrigin = down.position
                                    effectiveSpan = widthPx * 0.7f
                                } else if ((!allowVertical && abs(delta.y) >= slop && abs(delta.y) >= abs(horizDist)) ||
                                    (allowVertical && vertDist <= -slop && abs(vertDist) >= abs(horizDist)) ||
                                    horizDist <= -slop
                                ) {
                                    break
                                } else {
                                    continue
                                }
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
                                if (!gesture.start(GestureEdge.EDGE_NONE)) break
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
                                    !startedInEdgeStrip -> GestureEdge.EDGE_NONE
                                    sign > 0f -> GestureEdge.EDGE_LEFT
                                    else -> GestureEdge.EDGE_RIGHT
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
                                    !effectiveEdgeOnly || !horizontal -> GestureEdge.EDGE_NONE
                                    sign > 0f -> GestureEdge.EDGE_LEFT
                                    else -> GestureEdge.EDGE_RIGHT
                                }
                                if (!gesture.start(edge)) break
                                claimed = true
                                claimOrigin = change.position
                                effectiveSpan = ((if (horizontal) widthPx else heightPx) - distance).coerceAtLeast(1f)
                            }
                            if (claimed) {
                                dispatchEvent(OpalusBackGestureEvent.Started(grabFraction, cancelActiveGesture))
                                if (cancelledByEvent) break
                            }
                        }

                        change.consume()

                        if (moving != null && zoomSession == null) {
                            val travel = primary(change.position.x - claimOrigin.x, change.position.y - claimOrigin.y)
                            lastFraction = (grabFraction + travel / effectiveSpan).coerceIn(0f, 1f)
                            gesture.progress(lastFraction)
                        } else if (isZoom && zoomSession != null) {
                            if (zoomPanMode) {
                                val curDragged = sign * (change.position.y - claimOrigin.y)
                                val deadZone = if (zoomFromMoving) 0f else zoomPanDeadZonePx
                                if (curDragged > deadZone) {
                                    val deltaPast = curDragged - max(prevZoomDragged, deadZone)
                                    if (deltaPast != 0f) zoomSession.dragUpdate(deltaPast)
                                    prevZoomDragged = curDragged
                                } else {
                                    if (prevZoomDragged > deadZone) {
                                        zoomSession.dragUpdate(deadZone - prevZoomDragged)
                                    }
                                    // Ratchet the origin when the finger retreats past rest so
                                    // reversing responds immediately without dead-zone debt.
                                    claimOrigin = Offset(change.position.x, change.position.y - sign * deadZone)
                                    prevZoomDragged = deadZone
                                }
                                zoomSession.pointerMoved(change.position)
                                lastFraction = (1f - zoomSession.scale).coerceIn(0f, 1f)
                            } else {
                                val curDragged = primary(change.position.x - claimOrigin.x, 0f)
                                val deadZone = if (zoomFromMoving) 0f else zoomSwipeDeadZonePx
                                if (curDragged > deadZone) {
                                    if (prevZoomDragged <= deadZone) {
                                        val boundary = Offset(
                                            claimOrigin.x + sign * deadZone,
                                            claimOrigin.y,
                                        )
                                        zoomSession.pointerMoved(boundary)
                                    }
                                    val deltaPast = curDragged - max(prevZoomDragged, deadZone)
                                    zoomSession.dragUpdate(deltaPast)
                                    zoomSession.pointerMoved(change.position)
                                    prevZoomDragged = curDragged
                                } else {
                                    if (prevZoomDragged > deadZone) {
                                        zoomSession.dragUpdate(deadZone - prevZoomDragged)
                                    }
                                    // Ratchet the origin with the retreating pointer so the card returns
                                    // cleanly to full-screen rest and re-engages immediately on reversal.
                                    claimOrigin = Offset(change.position.x - sign * deadZone, change.position.y)
                                    prevZoomDragged = deadZone
                                    zoomSession.pointerMoved(change.position)
                                }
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
                            // Normalize against the same usable span as the displacement.
                            val frac = (effectiveTravel / (widthPx - pushDeadZonePx).coerceAtLeast(1f)).coerceIn(0f, 1f)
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
                            else -> lastFraction >= commitThreshold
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

                            // A detached entry can finish visually but has no navigation action to veto.
                            val detached = input?.mustFinishExit == true
                            var commit = when {
                                detached -> true
                                zoomSession != null -> zoomSession.isPastDismissThreshold || speedWidths > 1.2f
                                cardMorphMode -> lastFraction > 0f && speedDp > -cancelVelocity
                                else -> decide.value?.invoke(SwipeRelease(lastFraction, speedDp)) ?: when {
                                    isIosPush -> lastFraction > 0f && lastFraction + speedWidths * 0.12f >= commitThreshold
                                    else -> lastFraction > 0f && speedDp > -cancelVelocity &&
                                        (lastFraction >= commitThreshold || speedDp >= flingVelocity)
                                }
                            }
                            var veto = false
                            if (!detached) {
                                if (commit) {
                                    val ev = OpalusBackGestureEvent.WillCommit(lastFraction, speedDp) { veto = true }
                                    dispatchEvent(ev)
                                    if (ev.vetoed || veto) commit = false
                                } else {
                                    dispatchEvent(OpalusBackGestureEvent.WillCancel(lastFraction, speedDp) {})
                                }
                            }
                            claimed = false
                            when {
                                input == null -> gesture.cancel()
                                zoomSession != null -> input.endZoomSession(primVelPx, crossVelPx, forceCancel = veto)
                                cardMorphMode -> input.settleCardMorphBack(commit)
                                commit -> input.settleCommit(if (isIosPush) speedWidths else speedWidths.coerceAtLeast(0f))
                                else -> input.settleCancel(speedWidths)
                            }
                            break
                        }
                    }
                } finally {
                    if (claimed) {
                        if (cardMorphMode && input != null) input.settleCardMorphBack(commit = false)
                        else gesture.cancel()
                    }
                }
            }
        }
}
