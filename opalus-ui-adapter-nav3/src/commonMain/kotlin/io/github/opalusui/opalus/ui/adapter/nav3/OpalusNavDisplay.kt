package io.github.opalusui.opalus.ui.adapter.nav3

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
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
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.animation.SwipeDirection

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
 * Helper for attaching per-entry Opalus transitions to Navigation 3 [NavEntry.metadata].
 *
 * Works with both [OpalusNavDisplay] (which also syncs [Modifier.opalusSwipeBack]'s default swipe
 * direction to the active entry's transition) and standard `androidx.navigation3.ui.NavDisplay`.
 *
 * Example:
 * ```kotlin
 * NavEntry(key, metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.Cover)) { ... }
 * ```
 */
object OpalusNav3Metadata {
    internal const val PageTransitionKey = "io.github.opalusui.opalus.ui.adapter.nav3.pageTransition"

    fun transition(
        transition: OpalusPageTransition,
        layout: LayoutDirection = LayoutDirection.Ltr,
    ): Map<String, Any> = OpalusNav3Transitions(transition, layout).metadata()
}

/**
 * Interactive back gesture bridge backed by Navigation 3's [NavigationEventDispatcher].
 * Call on the UI thread. Only a successful [start] may be progressed, committed, or cancelled.
 */
interface OpalusBackGesture {
    val isActive: Boolean
    val isEnabled: Boolean
    val activeDirection: SwipeDirection
    fun start(edge: Int = NavigationEvent.EDGE_NONE): Boolean
    fun progress(fraction: Float)
    fun commit()
    fun cancel()
}

internal class BackInput(
    private val dispatcher: NavigationEventDispatcher,
    private val currentKeys: () -> List<Any>,
    private val canStart: () -> Boolean,
    private val ownsEvent: () -> Boolean,
    private val activeDirectionProvider: () -> SwipeDirection,
) : OpalusBackGesture {
    private val input = DirectNavigationEventInput()
    internal val excludedPointers = mutableSetOf<PointerId>()
    private var attached by mutableStateOf(false)
    private var edge = NavigationEvent.EDGE_NONE
    private var startKeys: List<Any>? = null

    override var isActive by mutableStateOf(false)
        private set

    override val activeDirection: SwipeDirection
        get() = activeDirectionProvider()

    override val isEnabled: Boolean
        get() = attached && canStart() && !isActive &&
            dispatcher.transitionState.value is NavigationEventTransitionState.Idle

    fun attach() {
        dispatcher.addInput(input)
        attached = true
    }

    fun detach() {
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
        val snapshot = currentKeys()
        this.edge = edge
        input.backStarted(NavigationEvent(swipeEdge = edge))
        if (!ownsEvent()) {
            input.backCancelled()
            return false
        }
        startKeys = snapshot
        isActive = true
        return true
    }

    override fun progress(fraction: Float) {
        if (!isActive || !fraction.isFinite()) return
        if (!canStart() || !stackUnchanged() || !ownsEvent()) return cancel()
        input.backProgressed(NavigationEvent(swipeEdge = edge, progress = fraction.coerceIn(0f, 1f)))
    }

    override fun commit() {
        if (!isActive) return
        if (!canStart() || !stackUnchanged() || !ownsEvent()) return cancel()
        isActive = false
        startKeys = null
        input.backCompleted()
    }

    override fun cancel() {
        if (!isActive) return
        isActive = false
        startKeys = null
        input.backCancelled()
    }
}

internal val LocalInput = staticCompositionLocalOf<BackInput?> { null }
val LocalOpalusBackGesture = staticCompositionLocalOf<OpalusBackGesture> {
    error("LocalOpalusBackGesture must be used on OpalusNavDisplay(modifier = ...) or inside its content.")
}

/**
 * Thin Navigation 3 wrapper that delegates all navigation, scene resolution, state saving, and
 * predictive back handling to official `androidx.navigation3.ui.NavDisplay`, while wiring
 * [OpalusPageTransition] motion specs and [OpalusBackGesture] (for [Modifier.opalusSwipeBack]).
 */
@Composable
fun <T : Any> OpalusNavDisplay(
    backStack: List<T>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    transition: OpalusPageTransition = OpalusPageTransitions.Push,
    gesturesEnabled: Boolean = true,
    entryDecorators: List<NavEntryDecorator<T>> = listOf(rememberSaveableStateHolderNavEntryDecorator()),
    sceneStrategies: List<SceneStrategy<T>> = listOf(SinglePaneSceneStrategy()),
    entryProvider: (T) -> NavEntry<T>,
) {
    val owner = LocalNavigationEventDispatcherOwner.current ?: rememberNavigationEventDispatcherOwner(parent = null)
    CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
        val entries = rememberDecoratedNavEntries(backStack, entryDecorators, entryProvider)
        val scenes = rememberSceneState(entries, sceneStrategies = sceneStrategies, onBack = onBack)
        val events = rememberNavigationEventState(scenes)
        NavigationBackHandler(scenes, events, onBackCompleted = onBack)

        val currentBackStack by rememberUpdatedState(backStack)
        val currentEnabled by rememberUpdatedState(gesturesEnabled && scenes.currentScene.previousEntries.isNotEmpty())
        val activeEntryTransition = scenes.currentScene.metadata[OpalusNav3Metadata.PageTransitionKey] as? OpalusPageTransition
        val currentDirection by rememberUpdatedState((activeEntryTransition ?: transition).direction)

        val input = remember(owner, events) {
            BackInput(
                dispatcher = owner.navigationEventDispatcher,
                currentKeys = { currentBackStack.toList() },
                canStart = { currentEnabled },
                ownsEvent = { events.transitionState is NavigationEventTransitionState.InProgress },
                activeDirectionProvider = { currentDirection },
            )
        }
        DisposableEffect(input) {
            input.attach()
            onDispose { input.detach() }
        }
        SideEffect { if (!currentEnabled) input.cancel() }

        val specs = rememberOpalusNav3Transitions(transition)
        CompositionLocalProvider(LocalInput provides input, LocalOpalusBackGesture provides input) {
            NavDisplay(
                sceneState = scenes,
                navigationEventState = events,
                modifier = modifier,
                transitionSpec = specs.enter,
                popTransitionSpec = specs.pop,
                predictivePopTransitionSpec = specs.predictivePop,
            )
        }
    }
}
