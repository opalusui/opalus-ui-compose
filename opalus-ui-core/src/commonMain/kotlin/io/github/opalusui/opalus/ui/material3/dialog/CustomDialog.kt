package io.github.opalusui.opalus.ui.material3.dialog

import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.opalusui.opalus.ui.surface.Surface

open class CustomDialogOptions(
    var enterTransition: EnterTransition = fadeIn(
        animationSpec = tween(
            durationMillis = 200, easing = FastOutSlowInEasing
        )
    ) + slideInVertically(
        initialOffsetY = { it / 12 },
        animationSpec = tween(
            durationMillis = 200, easing = FastOutSlowInEasing
        )
    ),
    var exitTransition: ExitTransition = fadeOut(
        animationSpec = tween(
            durationMillis = 150, easing = FastOutSlowInEasing
        )
    ) + slideOutVertically(
        targetOffsetY = { it / 12 }, animationSpec = tween(
            durationMillis = 150, easing = FastOutSlowInEasing
        )
    ),
    var properties: DialogProperties = DialogProperties(
        dismissOnClickOutside = true,
        usePlatformDefaultWidth = true,
        dismissOnBackPress = true,
    ),
)

suspend fun <T> Dialogs.custom(
    options: CustomDialogOptions = CustomDialogOptions(), content: @Composable (close: (value: T?) -> Unit) -> Unit
): T? {
    val surface = Surface.create { state ->
        val visibleState = remember { MutableTransitionState(false) }
        var hasOpened by remember { mutableStateOf(false) }
        var result: T? by remember { mutableStateOf(null) }
        val closeWithAnimation: (value: T?) -> Unit = { value ->
            result = value
            visibleState.targetState = false
        }
        LaunchedEffect(state.visible) {
            if (state.visible) {
                hasOpened = true
                visibleState.targetState = true
            } else {
                visibleState.targetState = false
            }
        }
        LaunchedEffect(hasOpened, visibleState.currentState, visibleState.targetState) {
            if (hasOpened && !visibleState.currentState && !visibleState.targetState) {
                state.close()
                state.resolve(result)
            }
        }
        Dialog(
            onDismissRequest = {
                if (options.properties.dismissOnClickOutside || options.properties.dismissOnBackPress) {
                    closeWithAnimation(null)
                }
            }, properties = options.properties
        ) {
            key(state.id) {
                AnimatedVisibility(
                    visibleState = visibleState, enter = options.enterTransition, exit = options.exitTransition
                ) {
                    content(closeWithAnimation)
                }
            }

        }
    }
    return controller.show(surface)
}