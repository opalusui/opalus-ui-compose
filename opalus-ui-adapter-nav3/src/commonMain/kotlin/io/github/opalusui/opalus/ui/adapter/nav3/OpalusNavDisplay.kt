package io.github.opalusui.opalus.ui.adapter.nav3

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.unit.IntSize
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
import io.github.opalusui.opalus.ui.navigation.LocalOpalusAboveTransition
import io.github.opalusui.opalus.ui.navigation.OpalusGestureMode
import io.github.opalusui.opalus.ui.navigation.OpalusTransitionEntry
import io.github.opalusui.opalus.ui.navigation.OpalusTransitionHost
import io.github.opalusui.opalus.ui.navigation.rememberOpalusTransitionHostState
import io.github.opalusui.opalus.ui.navigation.VirtualZoomAnchor
import io.github.opalusui.opalus.ui.navigation.OpalusBackGestureEvent
import io.github.opalusui.opalus.ui.navigation.opalusSwipeBack
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import io.github.opalusui.opalus.ui.animation.BackGestureRegion
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.animation.OpalusScrollHandoff
import io.github.opalusui.opalus.ui.animation.OpalusZoomTransitionOptions
import io.github.opalusui.opalus.ui.animation.SwipeDirection

/**
 * Pure Navigation 3 transition spec builder backed by [OpalusPageTransition].
 *
 * Can be passed directly to vanilla `androidx.navigation3.ui.NavDisplay` or converted into
 * per-entry `metadata` via [metadata] / [OpalusNav3Metadata.transition].
 */
class OpalusNav3Transitions(
    val motion: OpalusPageTransition = OpalusPageTransitions.Ios.Push,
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
    transition: OpalusPageTransition = OpalusPageTransitions.Ios.Push,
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
    internal const val ZoomFallbackKey = "io.github.opalusui.opalus.ui.adapter.nav3.zoomFallback"

    /** Add to zoom metadata to shrink and fade toward a virtual point if the source disappears.
     * Coordinates are physical fractions of the host (0 = left/top, 1 = right/bottom).
     * Without this metadata Zoom uses its centered, source-free transition.
     */
    fun zoomFallback(centerX: Float, centerY: Float, scale: Float = 0.15f): Map<String, Any> =
        mapOf(ZoomFallbackKey to VirtualZoomAnchor(centerX, centerY, scale))

    internal const val SourceIdKey = "io.github.opalusui.opalus.ui.adapter.nav3.sourceId"

    private data class CacheKey(val transition: OpalusPageTransition, val layout: LayoutDirection)
    private val metadataCache = mutableMapOf<CacheKey, Map<String, Any>>()

    fun transition(
        transition: OpalusPageTransition,
        layout: LayoutDirection = LayoutDirection.Ltr,
    ): Map<String, Any> {
        // User callbacks may capture screen state. Never retain them in a process-wide cache.
        if (transition.customMotion != null) return OpalusNav3Transitions(transition, layout).metadata()
        val key = CacheKey(transition, layout)
        return metadataCache[key] ?: OpalusNav3Transitions(transition, layout).metadata().also {
            if (metadataCache.size > 64) metadataCache.clear()
            metadataCache[key] = it
        }
    }

    /** Associates a destination entry with a source card registered via [Modifier.opalusMatchedTransitionSource]. */
    fun source(sourceId: Any): Map<String, Any> = mapOf(SourceIdKey to sourceId)

}

/**
 * Navigation 3 display host powered by Opalus's multi-layer physics compositor.
 */
@Composable
fun <T : Any> OpalusNavDisplay(
    backStack: List<T>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    transition: OpalusPageTransition = OpalusPageTransitions.Ios.Push,
    transitionSpec: ((from: T?, to: T) -> OpalusPageTransition?)? = null,
    gesturesEnabled: Boolean = true,
    durationScale: Float = 1f,
    onBackProgress: ((Float) -> Unit)? = null,
    onGestureEvent: ((OpalusBackGestureEvent) -> Unit)? = null,
    entryDecorators: List<NavEntryDecorator<T>> = listOf(rememberSaveableStateHolderNavEntryDecorator()),
    sceneStrategies: List<SceneStrategy<T>> = listOf(SinglePaneSceneStrategy()),
    gestureMode: OpalusGestureMode = OpalusGestureMode.Hybrid,
    entryProvider: (T) -> NavEntry<T>,
) {
    val owner = LocalNavigationEventDispatcherOwner.current ?: rememberNavigationEventDispatcherOwner(parent = null)
    val currentEntryProvider by rememberUpdatedState(entryProvider)
    CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner) {
        val entries = rememberDecoratedNavEntries(backStack, entryDecorators) { key ->
            currentEntryProvider(key)
        }
        val hostState = rememberOpalusTransitionHostState()
        val guardedOnBack: () -> Unit = {
            if (!hostState.shouldConsumeSystemBack()) {
                onBack()
            }
        }
        val scenes = rememberSceneState(entries, sceneStrategies = sceneStrategies, onBack = guardedOnBack)
        val events = rememberNavigationEventState(scenes)
        NavigationBackHandler(scenes, events, onBackCompleted = guardedOnBack)

        val external = events.transitionState as? NavigationEventTransitionState.InProgress
        LaunchedEffect(external == null) {
            if (external == null) hostState.clearRejectedSystemBack()
        }
        OpalusTransitionHost(
            entries = remember(entries, backStack.toList()) {
                entries.mapIndexed { index, entry ->
                    OpalusTransitionEntry(
                        key = backStack[index],
                        contentKey = entry.contentKey,
                        transition = entry.metadata[OpalusNav3Metadata.PageTransitionKey] as? OpalusPageTransition,
                        sourceId = entry.metadata[OpalusNav3Metadata.SourceIdKey],
                        fallback = entry.metadata[OpalusNav3Metadata.ZoomFallbackKey] as? VirtualZoomAnchor,
                    ) { entry.Content() }
                }
            },
            modifier = modifier,
            transition = transition,
            transitionSpec = transitionSpec,
            gesturesEnabled = gesturesEnabled,
            gestureMode = gestureMode,
            durationScale = durationScale,
            onBack = onBack,
            onBackProgress = onBackProgress,
            onGestureEvent = onGestureEvent,
            externalBackProgress = external?.latestEvent?.progress,
            stackSnapshot = { backStack.toList() },
            hostState = hostState,
        )
    }
}

/**
 * Ergonomic wrapper over [OpalusNavDisplay] (aligned with SwiftUI `NavigationStack`) that eliminates repetitive Nav3 boilerplate:
 *
 * 1. Automatically wraps [content] into a [NavEntry] using [contentKey] and [entryMetadata].
 * 2. Automatically attaches [Modifier.opalusSwipeBack] when [attachSwipeBack] is true,
 *    effective gestures are enabled, and [gestureMode] allows Opalus gestures.
 * 3. Automatically disables gestures when covered by a parent transition host if
 *    [disableGesturesWhenCovered] is true (via [LocalOpalusAboveTransition]).
 * 4. Unifies system-back / programmatic [onBack] and interactive swipe-back commits
 *    ([OpalusBackGestureEvent.WillCommit]) through a single [onDismissRequest] guard.
 */
@Composable
fun <T : Any> OpalusNavStack(
    backStack: List<T>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    transition: OpalusPageTransition = OpalusPageTransitions.Ios.Push,
    transitionSpec: ((from: T?, to: T) -> OpalusPageTransition?)? = null,
    gesturesEnabled: Boolean = true,
    durationScale: Float = 1f,
    onBackProgress: ((Float) -> Unit)? = null,
    onGestureEvent: ((OpalusBackGestureEvent) -> Unit)? = null,
    entryDecorators: List<NavEntryDecorator<T>> = listOf(rememberSaveableStateHolderNavEntryDecorator()),
    sceneStrategies: List<SceneStrategy<T>> = listOf(SinglePaneSceneStrategy()),
    gestureMode: OpalusGestureMode = OpalusGestureMode.Hybrid,
    attachSwipeBack: Boolean = true,
    disableGesturesWhenCovered: Boolean = true,
    backGestureRegion: BackGestureRegion = BackGestureRegion.Anywhere,
    scrollHandoff: OpalusScrollHandoff? = null,
    canStartGesture: ((offset: Offset, size: IntSize, direction: SwipeDirection, pointerType: PointerType) -> Boolean)? = null,
    onDismissRequest: ((top: T, proceed: () -> Unit) -> Unit)? = null,
    contentKey: (T) -> Any = { it },
    entryMetadata: (T) -> Map<String, Any> = { emptyMap() },
    content: @Composable (T) -> Unit,
) {
    val isUncovered = if (disableGesturesWhenCovered) {
        LocalOpalusAboveTransition.current == null
    } else {
        true
    }
    val effectiveGesturesEnabled = gesturesEnabled && isUncovered

    val currentBackStack by rememberUpdatedState(backStack)
    val currentOnBack by rememberUpdatedState(onBack)
    val currentOnDismissRequest by rememberUpdatedState(onDismissRequest)
    val currentOnGestureEvent by rememberUpdatedState(onGestureEvent)
    val currentContentKey by rememberUpdatedState(contentKey)
    val currentEntryMetadata by rememberUpdatedState(entryMetadata)
    val currentContent by rememberUpdatedState(content)

    val guardedOnBack: () -> Unit = remember {
        {
            val guard = currentOnDismissRequest
            val top = currentBackStack.lastOrNull()
            if (guard != null && top != null) {
                guard(top) { currentOnBack() }
            } else {
                currentOnBack()
            }
        }
    }

    val guardedGestureEvent: ((OpalusBackGestureEvent) -> Unit)? =
        if (onDismissRequest == null && onGestureEvent == null) {
            null
        } else {
            remember {
                { event ->
                    currentOnGestureEvent?.invoke(event)
                    if (event is OpalusBackGestureEvent.WillCommit && !event.vetoed) {
                        val guard = currentOnDismissRequest
                        val top = currentBackStack.lastOrNull()
                        if (guard != null && top != null) {
                            event.cancel()
                            guard(top) { currentOnBack() }
                        }
                    }
                }
            }
        }

    val allowsOpalusGesture = gestureMode == OpalusGestureMode.OpalusOnly || gestureMode == OpalusGestureMode.Hybrid
    val hostModifier = if (attachSwipeBack && allowsOpalusGesture) {
        modifier.opalusSwipeBack(
            enabled = effectiveGesturesEnabled,
            backGestureRegion = backGestureRegion,
            scrollHandoff = scrollHandoff,
            canStartGesture = canStartGesture,
        )
    } else {
        modifier
    }

    OpalusNavDisplay(
        backStack = backStack,
        onBack = guardedOnBack,
        modifier = hostModifier,
        transition = transition,
        transitionSpec = transitionSpec,
        gesturesEnabled = effectiveGesturesEnabled,
        durationScale = durationScale,
        onBackProgress = onBackProgress,
        onGestureEvent = guardedGestureEvent,
        entryDecorators = entryDecorators,
        sceneStrategies = sceneStrategies,
        gestureMode = gestureMode,
        entryProvider = { route ->
            NavEntry(
                key = route,
                contentKey = currentContentKey(route),
                metadata = currentEntryMetadata(route),
            ) {
                currentContent(route)
            }
        },
    )
}
