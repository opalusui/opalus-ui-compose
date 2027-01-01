package io.github.opalusui.opalus.ui.material3.drawer

import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.opalusui.opalus.ui.surface.Surface

/**
 * Configuration options for a custom drawer.
 *
 * @param enterTransition The animation when the drawer appears
 * @param exitTransition The animation when the drawer disappears
 * @param scrimColor Color of the overlay behind the drawer
 * @param dismissOnClickOutside Whether clicking outside the drawer closes it
 * @param drawerHeight Height of the drawer (null means wrap content)
 * @param maxHeight Maximum height of the drawer (null means no limit)
 */
open class CustomDrawerOptions(
    var enterTransition: EnterTransition = slideInVertically(
        initialOffsetY = { it },
        animationSpec = tween(
            durationMillis = 300, easing = FastOutSlowInEasing
        )
    ) + fadeIn(
        animationSpec = tween(
            durationMillis = 300, easing = FastOutSlowInEasing
        )
    ),
    var exitTransition: ExitTransition = slideOutVertically(
        targetOffsetY = { it },
        animationSpec = tween(
            durationMillis = 250, easing = FastOutSlowInEasing
        )
    ) + fadeOut(
        animationSpec = tween(
            durationMillis = 250, easing = FastOutSlowInEasing
        )
    ),
    var scrimColor: Color = Color.Black.copy(alpha = 0.32f),
    var dismissOnClickOutside: Boolean = true,
    var drawerHeight: Dp? = null,
    var maxHeight: Dp? = null,
)

/**
 * Creates a custom drawer that slides up from the bottom of the screen.
 *
 * @param options Configuration options for the drawer
 * @param content The composable content of the drawer
 * @return The result value passed to close(), or null if dismissed
 */
suspend fun <T> Drawers.custom(
    options: CustomDrawerOptions = CustomDrawerOptions(),
    content: @Composable ColumnScope.(close: (value: T?) -> Unit) -> Unit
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

        val scrimProgress = animateFloatAsState(
            targetValue = if (visibleState.targetState) 1f else 0f,
            animationSpec = tween(durationMillis = if (visibleState.targetState) 280 else 220, easing = FastOutSlowInEasing),
            label = "CustomDrawerScrim"
        )

        Box(modifier = Modifier.fillMaxSize()) {
            // Scrim overlay (rendered first, so it's behind the drawer)
            if (visibleState.currentState || visibleState.targetState) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            val a = scrimProgress.value
                            if (a > 0.001f) {
                                drawRect(options.scrimColor.copy(alpha = options.scrimColor.alpha * a))
                            }
                        }
                        .then(
                            if (options.dismissOnClickOutside) {
                                Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { closeWithAnimation(null) }
                                )
                            } else {
                                Modifier
                            }
                        )
                )
            }

            key(state.id) {
                // Drawer (rendered last, so it's on top of scrim)
                AnimatedVisibility(
                    visibleState = visibleState,
                    enter = options.enterTransition,
                    exit = options.exitTransition,
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    // Capture options in local variables to enable smart cast
                    val drawerHeight = options.drawerHeight
                    val maxHeight = options.maxHeight

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                when {
                                    drawerHeight != null -> Modifier.height(drawerHeight)
                                    maxHeight != null -> Modifier.heightIn(max = maxHeight)
                                    else -> Modifier.wrapContentHeight()
                                }
                            )
                            .background(
                                MaterialTheme.colorScheme.surface,
                                shape = MaterialTheme.shapes.large
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {}
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        content(closeWithAnimation)
                    }
                }
            }
        }
    }

    return controller.show(surface)
}
