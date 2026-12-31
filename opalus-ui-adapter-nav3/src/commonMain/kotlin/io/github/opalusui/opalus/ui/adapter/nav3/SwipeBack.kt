package io.github.opalusui.opalus.ui.adapter.nav3

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEvent
import io.github.opalusui.opalus.ui.animation.SwipeDirection
import kotlin.math.abs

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

/**
 * Enables interactive swipe-back gestures driven by Navigation 3's predictive back pipeline.
 *
 * Must be installed on `OpalusNavDisplay(modifier = Modifier.opalusSwipeBack())` or inside its
 * content subtree (not on an ancestor outside `OpalusNavDisplay`).
 *
 * When [direction] is `null`, the swipe direction automatically follows the active page's
 * [io.github.opalusui.opalus.ui.animation.OpalusPageTransition.direction] (for example,
 * left-to-right for `Push` and top-to-bottom for `Cover`).
 * Positive velocity follows the resolved swipe direction.
 */
fun Modifier.opalusSwipeBack(
    enabled: Boolean = true,
    direction: SwipeDirection? = null,
    edgeOnly: Boolean = false,
    edgeWidth: Dp = 24.dp,
    threshold: Float = 0.35f,
    flingVelocity: Float = 450f,
    cancelVelocity: Float = 150f,
    acceptStart: (Offset, IntSize, PointerType) -> Boolean = { _, _, _ -> true },
    shouldCommit: ((SwipeRelease) -> Boolean)? = null,
): Modifier = composed {
    require(threshold in 0f..1f && flingVelocity.isFinite() && flingVelocity > 0f && cancelVelocity.isFinite() && cancelVelocity >= 0f && edgeWidth >= 0.dp)
    val gesture = LocalOpalusBackGesture.current
    val exclusion = LocalInput.current
    val layoutDirection = rememberUpdatedState(LocalLayoutDirection.current)
    val explicitDirection = rememberUpdatedState(direction)
    val allow = rememberUpdatedState(acceptStart)
    val decide = rememberUpdatedState(shouldCommit)
    if (!enabled) return@composed this

    pointerInput(gesture, edgeOnly, edgeWidth, threshold, flingVelocity, cancelVelocity) {
        val tracker = VelocityTracker()
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            if (down.isConsumed || !gesture.isEnabled ||
                exclusion?.excludedPointers?.contains(down.id) == true ||
                !allow.value(down.position, size, down.type)
            ) return@awaitEachGesture
            if (down.type == PointerType.Mouse && !currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture

            val axis = (explicitDirection.value ?: gesture.activeDirection).resolve(layoutDirection.value)
            val horizontal = axis == SwipeDirection.Left || axis == SwipeDirection.Right
            val sign = if (axis == SwipeDirection.Left || axis == SwipeDirection.Up) -1f else 1f
            fun primary(x: Float, y: Float): Float = sign * if (horizontal) x else y

            val bounds = size
            val span = (if (horizontal) bounds.width else bounds.height).toFloat()
            val start = if (horizontal) down.position.x else down.position.y
            if (span <= 0f || (edgeOnly && (if (sign > 0f) start else span - start) > edgeWidth.toPx())) {
                return@awaitEachGesture
            }

            tracker.resetTracking()
            tracker.addPosition(down.uptimeMillis, down.position)
            var claimed = false
            var claimOrigin = down.position
            var effectiveSpan = span

            try {
                while (true) {
                    val event = awaitPointerEvent(if (claimed) PointerEventPass.Initial else PointerEventPass.Main)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (change.isConsumed || bounds != size) break

                    if (change.pressed) {
                        tracker.addPosition(change.uptimeMillis, change.position)
                    }

                    if (!claimed) {
                        if (!change.pressed) break
                        val delta = change.position - down.position
                        val distance = primary(delta.x, delta.y)
                        val cross = abs(if (horizontal) delta.y else delta.x)
                        val slop = viewConfiguration.touchSlop
                        if ((cross >= slop && cross >= abs(distance)) || distance <= -slop) break
                        if (distance < slop || distance <= cross * 1.25f) continue

                        val edge = when {
                            !edgeOnly || !horizontal -> NavigationEvent.EDGE_NONE
                            sign > 0f -> NavigationEvent.EDGE_LEFT
                            else -> NavigationEvent.EDGE_RIGHT
                        }
                        if (!gesture.start(edge)) break
                        claimed = true
                        claimOrigin = change.position
                        effectiveSpan = (span - distance).coerceAtLeast(1f)
                    }

                    change.consume()
                    val travel = primary(change.position.x - claimOrigin.x, change.position.y - claimOrigin.y)
                    val fraction = (travel / effectiveSpan).coerceIn(0f, 1f)
                    gesture.progress(fraction)

                    if (!change.pressed) {
                        val v = tracker.calculateVelocity()
                        val speed = primary(v.x, v.y) / density
                        val commit = decide.value?.invoke(SwipeRelease(fraction, speed))
                            ?: (fraction > 0f && speed > -cancelVelocity && (fraction >= threshold || speed >= flingVelocity))
                        if (commit) gesture.commit()
                        break
                    }
                }
            } finally {
                if (claimed) gesture.cancel()
            }
        }
    }
}
