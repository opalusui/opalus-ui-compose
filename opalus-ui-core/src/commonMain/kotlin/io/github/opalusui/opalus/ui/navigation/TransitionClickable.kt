package io.github.opalusui.opalus.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput

// Desktop clickable requests focus before onClick, which otherwise scrolls a
// partially visible card into view. Only suppress focus during mouse dispatch.
private class TransitionPointerDispatch { var mouse = false }

@Deprecated("Input resumes when all layers settle", ReplaceWith("opalusTransitionClickable(onClick = onClick)"))
fun Modifier.opalusTransitionClickable(resumeAt: Float, onClick: () -> Unit): Modifier {
    require(resumeAt in 0f..1f)
    return opalusTransitionClickable(onClick)
}

fun Modifier.opalusTransitionClickable(onClick: () -> Unit): Modifier = composed {
    val dispatch = remember { TransitionPointerDispatch() }
    val above = LocalOpalusAboveTransition.current
    val navigation = LocalOpalusNavigationState.current
    this.pointerInput(dispatch) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                dispatch.mouse = event.changes.any { it.type == PointerType.Mouse }
                try {
                    awaitPointerEvent(PointerEventPass.Final)
                } finally {
                    dispatch.mouse = false
                }
            }
        }
    }.focusProperties { canFocus = !dispatch.mouse }.clickable(enabled = above == null) {
        if (navigation?.isInteractionBlocked != true) onClick()
    }
}
