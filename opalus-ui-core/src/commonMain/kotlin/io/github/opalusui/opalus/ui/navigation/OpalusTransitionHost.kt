package io.github.opalusui.opalus.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.animation.SwipeDirection
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** A stable destination identity and its host-owned content. Keep contentKey stable across updates. */
class OpalusTransitionEntry<T : Any>(
    val key: T,
    val contentKey: Any = key,
    val transition: OpalusPageTransition? = null,
    val sourceId: Any? = null,
    val fallback: VirtualZoomAnchor? = null,
    val content: @Composable () -> Unit,
)

internal val OpalusPageTransition.coveredScaleTarget: Float
    get() = if (scaleCoveredPage) zoomOptions.coveredPageScale else 1f

internal object GestureEdge {
    const val EDGE_NONE = -1
    const val EDGE_LEFT = 0
    const val EDGE_RIGHT = 1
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
 * Interactive back gesture bridge backed by [OpalusTransitionHost]'s motion compositor.
 * Call on the UI thread.
 */
interface OpalusBackGesture {
    val isActive: Boolean
    val isEnabled: Boolean
    val activeDirection: SwipeDirection
    /** Live interactive back-transition progress in `0f..1f` (`0f` when idle). */
    val progress: Float
    /** Claim the visible layer, including an interruptible animation. Read [progress] after success. */
    fun start(edge: Int = GestureEdge.EDGE_NONE): Boolean
    /** Absolute dismissal fraction. Add signed travel to the value captured on [start]. */
    fun progress(fraction: Float)
    /** Animate to dismissal; request a pop only if the entry is still on the original stack. */
    fun commit()
    /** Rebound to the page, or finish the visual exit if navigation already removed it. */
    fun cancel()
}

/**
 * External state holder for [OpalusTransitionHost] that exposes the live [navigation] stack
 * state and coordinates Android Predictive Back / system back-button interruption gating.
 */
@Stable
class OpalusTransitionHostState {
    /** Live navigation state of the attached [OpalusTransitionHost], or null before first composition. */
    var navigation by mutableStateOf<OpalusNavigationState?>(null)
        internal set

    internal var canInterruptTopProvider: () -> Boolean = { true }
    internal var isSystemDraggingTopProvider: () -> Boolean = { false }
    internal var systemBackRejected: Boolean = false

    /** Current top layer transition state, including time and visual progress telemetry. */
    val topTransition: OpalusTransitionState?
        get() = navigation?.top

    /** Whether the top layer's current transition phase & progress allow gesture or system-back takeover. */
    val canInterruptTop: Boolean
        get() = canInterruptTopProvider()

    internal fun markSystemBackRejected() {
        systemBackRejected = true
    }

    /** Clears any latched system-back rejection once the system gesture ends or cancels. */
    fun clearRejectedSystemBack() {
        systemBackRejected = false
    }

    /**
     * Evaluates whether an incoming Android system back commit (`onBackCompleted` / `BackHandler`)
     * should be consumed without popping the back stack because the active transition's
     * [OpalusGestureInterruption] policy rejected takeover.
     *
     * Keep the platform back handler enabled so Android never exits the Activity to desktop
     * during a blocked transition window; invoke this helper inside `onBackCompleted` and
     * only pop when it returns `false`.
     */
    fun shouldConsumeSystemBack(): Boolean {
        if (systemBackRejected) {
            systemBackRejected = false
            return true
        }
        // An accepted predictive-back drag that owns the top layer must always be allowed to commit.
        if (isSystemDraggingTopProvider()) return false
        return !canInterruptTop
    }
}

@Composable
fun rememberOpalusTransitionHostState(): OpalusTransitionHostState = remember { OpalusTransitionHostState() }

/** Navigation-independent compositor. Entries are ordered from root to top.
 * [externalBackProgress] is null outside a system gesture. [stackSnapshot] must
 * return the latest stack keys, including changes before the next recomposition.
 */
@Composable
fun <T : Any> OpalusTransitionHost(
    entries: List<OpalusTransitionEntry<T>>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    transition: OpalusPageTransition = OpalusPageTransitions.Ios.Push,
    transitionSpec: ((from: T?, to: T) -> OpalusPageTransition?)? = null,
    gesturesEnabled: Boolean = true,
    durationScale: Float = 1f,
    onBackProgress: ((Float) -> Unit)? = null,
    onGestureEvent: ((OpalusBackGestureEvent) -> Unit)? = null,
    externalBackProgress: Float? = null,
    gestureMode: OpalusGestureMode = OpalusGestureMode.Hybrid,
    stackSnapshot: () -> List<Any> = { entries.map { it.key } },
    hostState: OpalusTransitionHostState? = null,
) {
    val latestStack by rememberUpdatedState(stackSnapshot)
    val currentOnBack by rememberUpdatedState(onBack)
    val currentTransition by rememberUpdatedState(transition)
    val currentTransitionSpec by rememberUpdatedState(transitionSpec)
    val currentDurationScale by rememberUpdatedState(durationScale)
    val currentOnBackProgress by rememberUpdatedState(onBackProgress)
    val currentOnGestureEvent by rememberUpdatedState(onGestureEvent)
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()

    val sourceRegistry = remember { OpalusTransitionSourceRegistry() }
    val density by rememberUpdatedState(LocalDensity.current)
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
    val currentEnabled by rememberUpdatedState(gesturesEnabled)
    val currentMode by rememberUpdatedState(gestureMode)
    val targetKeys by rememberUpdatedState(incomingKeys)
    val navigation = remember(layers) { OpalusNavigationState(layers) }

    val input = remember(sourceRegistry, scope) {
        BackInput(
            currentKeys = { latestStack().toList() },
            discardLayer = { stale ->
                stale.recedeJob?.cancel()
                stale.hiddenSourceId?.let(sourceRegistry::unmarkHidden)
                stale.hiddenSourceId = null
                layers.removeAll { it === stale }
            },
            canStart = {
                val top = layers.lastOrNull()
                currentEnabled && layers.size > 1 && top != null &&
                    (top.transition.gestureMode ?: currentMode).opalus
            },
            isRemoved = { it.layerKey !in targetKeys },
            activeTransitionProvider = { layers.lastOrNull()?.transition ?: currentTransition },
            topLayerProvider = { layers.lastOrNull() },
            sourceRegistry = sourceRegistry,
            scope = scope,
            durationScaleProvider = { currentDurationScale },
            screenCorner = { with(density) { it.zoomOptions.displayCornerRadius.toPx() } },
            onBackCommit = { currentOnBack() },
            onProgressChanged = { currentOnBackProgress?.invoke(it) },
            onGestureEvent = { currentOnGestureEvent?.invoke(it) },
            activeGestureModeProvider = { layers.lastOrNull()?.transition?.gestureMode ?: currentMode },
        )
    }

    fun removeExitedLayerIfIdle(layer: LayerRecord<T>, myJob: Job? = null) {
        val isStillCurrent = myJob == null || layer.animJob == null || layer.animJob === myJob
        if (isStillCurrent &&
            layer.isExiting &&
            layer.layerKey !in targetKeys &&
            !layer.isDragging &&
            !layer.isGestureSettling &&
            !layer.systemDragging &&
            layer.handoff == null &&
            !input.isTrackingLayer(layer)
        ) {
            layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
            layer.hiddenSourceId = null
            layers.removeAll { it === layer }
        }
    }

    SideEffect {
        val latestEntries = entries
        latestEntries.forEachIndexed { idx, entry ->
            val lk = incomingKeys.getOrNull(idx) ?: return@forEachIndexed
            val existing = layers.firstOrNull { it.layerKey == lk } ?: return@forEachIndexed
            existing.entry = entry
            val prevKey = latestEntries.getOrNull(idx - 1)?.key
            val entryTrans = currentTransitionSpec?.invoke(prevKey, entry.key)
                ?: entry.transition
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
                val prevKey = latestEntries.getOrNull(idx - 1)?.key
                val entryTrans = currentTransitionSpec?.invoke(prevKey, entry.key)
                    ?: entry.transition
                    ?: currentTransition
                val srcId = entry.sourceId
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

        fun purgeLayer(layer: LayerRecord<T>) {
            layer.animJob?.cancel()
            layer.recedeJob?.cancel()
            layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
            layer.hiddenSourceId = null
            layer.isReplacedUnderlay = false
            layer.replacedBy = null
            layers.remove(layer)
        }

        val prevActiveTop = layers.lastOrNull { !it.isExiting && !it.isReplacedUnderlay }?.entry?.key
        val incomingTopKey = incomingKeys.lastOrNull()
        val incomingTopIsNew = incomingTopKey != null &&
            layers.none { it.layerKey == incomingTopKey && !it.isExiting && !it.isReplacedUnderlay }
        val newTopRoute = latestEntries.lastOrNull()?.key
        val exitingList = layers.filter {
            it.layerKey !in targetSet && !it.isExiting && !it.isReplacedUnderlay
        }
        val isStackReplace = incomingTopIsNew &&
            newTopRoute != null &&
            exitingList.isNotEmpty() &&
            prevActiveTop != null
        val replaceTransition = if (isStackReplace) {
            currentTransitionSpec?.invoke(prevActiveTop, newTopRoute)
        } else {
            null
        }
        val isForwardReplace = isStackReplace && replaceTransition == null

        if (isStackReplace) {
            // Clear any leftover exiting/underlay layers from an interrupted transition before starting the new replace.
            layers.filter {
                it.layerKey !in targetSet &&
                    (it.isExiting || it.isReplacedUnderlay) &&
                    !input.isTrackingLayer(it) &&
                    !it.systemDragging
            }.forEach { purgeLayer(it) }
        }

        val activeByKey = HashMap<LayerKey, LayerRecord<T>>(latestEntries.size)
        latestEntries.forEachIndexed { idx, entry ->
            val lk = incomingKeys[idx]
            val existing = layers.firstOrNull { it.layerKey == lk }
            val prevKey = latestEntries.getOrNull(idx - 1)?.key
                ?: if ((existing == null || existing.isReplacedUnderlay) && idx == incomingKeys.lastIndex) prevActiveTop else null
            val entryTrans = currentTransitionSpec?.invoke(prevKey, entry.key)
                ?: entry.transition
                ?: currentTransition
            val srcId = entry.sourceId
            if (existing != null) {
                existing.entry = entry
                existing.transition = entryTrans
                activeByKey[lk] = existing
                if (!input.isTrackingLayer(existing) && !existing.systemDragging) {
                    existing.isDragging = false
                    existing.isGestureSettling = false
                    existing.isZoomPushing = false
                }
                if (!existing.isDragging && !existing.systemDragging && !existing.isGestureSettling) {
                    if (existing.isExiting || existing.isReplacedUnderlay) {
                        val wasUnderlay = existing.isReplacedUnderlay
                        existing.isReplacedUnderlay = false
                        existing.replacedBy = null
                        existing.recedeJob?.cancel()
                        existing.zoomCardLanded = false
                        existing.landedFromGesture = false
                        existing.resetZoomTransient()
                        existing.isExiting = false
                        existing.isReversing = false
                        existing.isLanding = false
                        existing.animJob?.cancel()
                        val insertedUnderneath = idx < incomingKeys.lastIndex
                        val revealedByReplaceExit = !insertedUnderneath && replaceTransition != null
                        val startSettled = insertedUnderneath || revealedByReplaceExit
                        if (startSettled) {
                            existing.progress.snapTo(1f)
                            existing.zoomFlightValue = 1f
                        } else {
                            if (wasUnderlay) {
                                existing.progress.snapTo(0f)
                                existing.zoomFlightValue = 0f
                            }
                            existing.animJob = scope.launch {
                                try {
                                    runEnterAnimation(existing, sourceRegistry) { currentDurationScale }
                                } finally {
                                    layers.removeAll { it.isReplacedUnderlay && it.replacedBy === existing }
                                }
                            }
                        }
                    } else if (
                        !existing.isExiting &&
                        existing.progress.value < 0.999f &&
                        existing.animJob?.isActive != true
                    ) {
                        existing.animJob = scope.launch {
                            try {
                                runEnterAnimation(existing, sourceRegistry) { currentDurationScale }
                            } finally {
                                layers.removeAll { it.isReplacedUnderlay && it.replacedBy === existing }
                            }
                        }
                    }
                }
            } else {
                val insertedUnderneath = idx < incomingKeys.lastIndex
                val revealedByReplaceExit = !insertedUnderneath && replaceTransition != null
                val startSettled = insertedUnderneath || revealedByReplaceExit
                val anchor = if (startSettled) null else srcId?.let { sourceRegistry.resolveVisibleAnchor(it) }
                val record = LayerRecord(
                    layerKey = lk,
                    initialEntry = entry,
                    initialTransition = entryTrans,
                    sourceId = srcId,
                    initialProgress = if (startSettled) 1f else 0f,
                    initialRecede = if (startSettled) 1f else 0f,
                ).apply {
                    capturedAnchor = anchor
                }
                if (!startSettled && srcId != null && anchor != null && entryTrans.shouldHideSource) {
                    sourceRegistry.markHidden(srcId)
                    record.hiddenSourceId = srcId
                }
                layers.add(record)
                activeByKey[lk] = record
                if (!startSettled) {
                    record.animJob = scope.launch {
                        try {
                            runEnterAnimation(record, sourceRegistry) { currentDurationScale }
                        } finally {
                            layers.removeAll { it.isReplacedUnderlay && it.replacedBy === record }
                        }
                    }
                }
            }
        }

        val activeTopRecord = incomingTopKey?.let { activeByKey[it] }
        exitingList.forEach { layer ->
            if (isForwardReplace) {
                if (layer !== exitingList.last()) {
                    purgeLayer(layer)
                    return@forEach
                }
                if (activeTopRecord != null && activeTopRecord.animJob?.isActive == true) {
                    layer.animJob?.cancel()
                    layer.recedeJob?.cancel()
                    layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                    layer.hiddenSourceId = null
                    layer.isExiting = false
                    layer.isReversing = false
                    layer.systemDragging = false
                    layer.isDragging = false
                    layer.isGestureSettling = false
                    layer.isZoomPushing = false
                    layer.isLanding = false
                    layer.resetZoomTransient()
                    layer.isReplacedUnderlay = true
                    layer.replacedBy = activeTopRecord
                    if (layer.progress.value < 0.999f) {
                        layer.progress.snapTo(1f)
                    }
                    layer.zoomFlightValue = 1f
                } else {
                    purgeLayer(layer)
                }
                return@forEach
            }
            if (replaceTransition != null) {
                if (layer !== exitingList.last()) {
                    purgeLayer(layer)
                    return@forEach
                }
                layer.transition = replaceTransition
                layer.resetZoomTransient()
                if (!replaceTransition.shouldHideSource) {
                    layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                    layer.hiddenSourceId = null
                    layer.capturedAnchor = null
                }
            }
            val layerIdx = layers.indexOf(layer)
            val coveredByOpaqueAbove = replaceTransition == null && layerIdx >= 0 && ((layerIdx + 1) until layers.size).any { aboveIdx ->
                val above = layers[aboveIdx]
                val isOpaqueSettled = !above.isDragging &&
                    !above.isGestureSettling &&
                    above.progress.value >= 0.999f &&
                    above.transition.customMotion?.opaque != false &&
                    above.transition.effect != OpalusPageTransition.Effect.None
                isOpaqueSettled && (
                    (above.layerKey in targetSet && !above.isExiting && !above.isReplacedUnderlay) ||
                        (above in exitingList && layer !== exitingList.last())
                    )
            }
            if (coveredByOpaqueAbove) {
                purgeLayer(layer)
                return@forEach
            }
            layer.isExiting = true
            layer.systemDragging = false
            layer.isReversing = true
            if (!input.isTrackingLayer(layer)) {
                layer.isDragging = false
                layer.isGestureSettling = false
                layer.isZoomPushing = false
                layer.isLanding = false
            }
            layer.animJob?.cancel()
            if (layer.landedFromGesture || layer.progress.value <= 0.001f) {
                layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                layer.hiddenSourceId = null
                if (layer.recedeJob?.isActive == true) {
                    scope.launch {
                        try {
                            layer.recedeJob?.join()
                        } finally {
                            removeExitedLayerIfIdle(layer)
                        }
                    }
                } else {
                    removeExitedLayerIfIdle(layer)
                }
            } else {
                val activeSrcId = layer.activeSourceId()
                activeSrcId?.let { id ->
                    layer.capturedAnchor = sourceRegistry.resolveVisibleAnchor(id)
                }
                syncLayerHiddenSource(layer, sourceRegistry)
                // A settled page departs from the screen, just like a zero-speed gesture release.
                // Do not reset an in-flight push, an interactive frame or a missing-source fade.
                if (layer.transition.effect == OpalusPageTransition.Effect.IosZoom &&
                    layer.capturedAnchor != null && layer.zoomFlightValue == 1f &&
                    !layer.isZoomPushing && !layer.isDragging && !layer.isGestureSettling &&
                    layer.liveZoomFrame == null && layer.zoomDeparture == null && layer.zoomGrab == null
                ) {
                    val size = sourceRegistry.hostCoordinates?.takeIf { it.isAttached }?.size
                    if (size != null && size.width > 0 && size.height > 0) {
                        val screen = Rect(0f, 0f, size.width.toFloat(), size.height.toFloat())
                        val radius = with(density) { layer.transition.zoomOptions.displayCornerRadius.toPx() }
                        layer.zoomDeparture = OpalusZoomDeparture(
                            frame = OpalusZoomFrame(screen, 0f, radius, 0f),
                            progress = 1f,
                            toSource = true,
                        )
                    }
                }
                layer.animJob = scope.launch {
                    val myJob = coroutineContext[Job]
                    try {
                        runExitAnimation(layer, sourceRegistry) { currentDurationScale }
                        layer.recedeJob?.join()
                    } finally {
                        removeExitedLayerIfIdle(layer, myJob)
                    }
                }
            }
        }

        // Also clean up any landedFromGesture layers or orphaned exiting layers whose animJob stopped.
        val orphanedExiting = layers.filter {
            it.layerKey !in targetSet &&
                it.isExiting &&
                !input.isTrackingLayer(it) &&
                !it.systemDragging &&
                (it.landedFromGesture || (it.handoff == null && it.animJob?.isActive != true))
        }
        orphanedExiting.forEach { layer ->
            layer.isDragging = false
            layer.isGestureSettling = false
            layer.isZoomPushing = false
            if (layer.landedFromGesture || layer.progress.value <= 0.001f) {
                layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                layer.hiddenSourceId = null
                if (layer.recedeJob?.isActive == true) {
                    scope.launch {
                        try {
                            layer.recedeJob?.join()
                        } finally {
                            removeExitedLayerIfIdle(layer)
                        }
                    }
                } else {
                    removeExitedLayerIfIdle(layer)
                }
            } else {
                layer.animJob = scope.launch {
                    val myJob = coroutineContext[Job]
                    try {
                        runExitAnimation(layer, sourceRegistry) { currentDurationScale }
                        layer.recedeJob?.join()
                    } finally {
                        removeExitedLayerIfIdle(layer, myJob)
                    }
                }
            }
        }

        // Keep active layers in exact back-stack z-order, placing any forward-replace underlay
        // directly beneath the entering top layer and any exiting layers above active layers.
        val desiredOrder = ArrayList<LayerRecord<T>>(layers.size)
        val activeRecords = incomingKeys.mapNotNull { activeByKey[it] }
        val activeTop = activeRecords.lastOrNull()
        for (record in activeRecords) {
            if (record === activeTop) {
                for (layer in layers) {
                    if (layer.layerKey !in targetSet && layer.isReplacedUnderlay && layer.replacedBy === activeTop) {
                        desiredOrder.add(layer)
                    }
                }
            }
            desiredOrder.add(record)
        }
        for (layer in layers) {
            if (layer.layerKey !in targetSet && !layer.isReplacedUnderlay) {
                desiredOrder.add(layer)
            }
        }
        if (desiredOrder.size == layers.size &&
            desiredOrder.indices.any { layers[it] !== desiredOrder[it] }
        ) {
            layers.clear()
            layers.addAll(desiredOrder)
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

    val topEntry = entries.lastOrNull()
    val prevEntry = entries.getOrNull(entries.lastIndex - 1)
    val policy = ((topEntry?.let { transitionSpec?.invoke(prevEntry?.key, it.key) }
        ?: topEntry?.transition
        ?: transition).gestureMode ?: gestureMode)
    val systemProgress = externalBackProgress?.takeIf { policy.system && it.isFinite() && entries.size > 1 }
    DisposableEffect(input) {
        input.attach()
        onDispose { input.detach() }
    }
    SideEffect {
        hostState?.navigation = navigation
        hostState?.canInterruptTopProvider = { input.canInterruptTop }
        hostState?.isSystemDraggingTopProvider = { layers.lastOrNull()?.systemDragging == true }
        input.reconcileGesture()
        // Self-healing guard: clear stale flags on untracked idle layers and purge dead exiting zombies.
        val currentTargetSet = targetKeys.toSet()
        for (i in layers.lastIndex downTo 0) {
            val layer = layers[i]
            val untracked = !input.isTrackingLayer(layer) && !layer.systemDragging
            if (untracked && layer.animJob?.isActive != true) {
                if (layer.isDragging) layer.isDragging = false
                if (layer.isGestureSettling) layer.isGestureSettling = false
                if (layer.isZoomPushing) layer.isZoomPushing = false
                val owner = layer.replacedBy
                val deadUnderlay = layer.isReplacedUnderlay &&
                    layer.layerKey !in currentTargetSet &&
                    (owner == null ||
                        owner !in layers ||
                        (owner.animJob?.isActive != true &&
                            !input.isTrackingLayer(owner) &&
                            !owner.systemDragging))
                if (deadUnderlay || (layer.isExiting &&
                    layer.layerKey !in currentTargetSet &&
                    layer.handoff == null &&
                    layer.recedeJob?.isActive != true)
                ) {
                    layer.hiddenSourceId?.let { sourceRegistry.unmarkHidden(it) }
                    layer.hiddenSourceId = null
                    layer.isReplacedUnderlay = false
                    layer.replacedBy = null
                    layers.removeAt(i)
                }
            }
        }
    }

    ObserveSystemBack(layers, incomingKeys.lastOrNull(), systemProgress, input, sourceRegistry, currentDurationScale, currentOnBackProgress, hostState)

    val themeBg = MaterialTheme.colorScheme.background
    CompositionLocalProvider(
        LocalOpalusNavigationState provides navigation,
        LocalInput provides input,
        LocalOpalusBackGesture provides input,
        LocalOpalusSourceRegistry provides sourceRegistry,
    ) {
        BoxWithConstraints(
            modifier = modifier
                .onPreviewKeyEvent { event ->
                    navigation.isInteractionBlocked && event.key != Key.Back && event.key != Key.Escape
                }
                .pointerInput(navigation) {
                    // A normal press may have started before a programmatic transition.
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (navigation.isInteractionBlocked && !input.isActive) {
                                event.changes.forEach { if (it.previousPressed && !it.pressed) it.consume() }
                            }
                        }
                    }
                }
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
                            candidate.transition.customMotion?.opaque != false &&
                                candidate.transition.effect != OpalusPageTransition.Effect.None
                        ) {
                            opaqueTop = i
                            break
                        }
                    }
                    (opaqueTop - 1).coerceAtLeast(0)
                }
            }

            val blocked = navigation.isInteractionBlocked
            for (i in firstVisibleIndex until layers.size) {
                val layer = layers[i]
                val layerAbove = layers.getOrNull(i + 1)
                key(layer.layerKey) {
                    CompositionLocalProvider(
                        LocalOpalusTransition provides layer.state,
                        LocalOpalusAboveTransition provides layerAbove?.state,
                    ) {
                        TransitionLayers(layer, layerAbove?.state, blocked) {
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
            // Hit-test above both pages. Do not consume the down: the host's swipe/pinch
            // modifiers still need it. Compose keeps this hit path until the pointer lifts.
            if (blocked) Spacer(Modifier.matchParentSize().pointerInput(Unit) {})
        }
    }
}
