package io.github.opalusui.playground

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import org.jetbrains.skia.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.scene.ComposeScenePointer
import androidx.compose.ui.unit.Density
import androidx.navigation3.runtime.NavEntry
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.GestureReference
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.navigation.*
import kotlin.test.*

@OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
class TransitionInputTest {
    private val slide = opalusTransition {
        motion = tween(640, easing = LinearEasing)
        foreground { translationX = width * (1f - progress) }
    }

    private class Host(effect: OpalusPageTransition, scale: Float) {
        val stack = mutableStateListOf(0)
        val blocked = BooleanArray(2)
        val clicks = mutableListOf<Int>()
        var acceptHandoff = false
        var destination: HandoffTarget? = null
        var pops = 0
        var acceptPop = true
        lateinit var nav: OpalusNavigationState
        lateinit var gesture: OpalusBackGesture
        val top get() = checkNotNull(nav.top)
        private var frame = 0L
        val scene = ImageComposeScene(400, 300, density = Density(1f)) {
            OpalusNavDisplay(stack, {
                pops++
                if (acceptPop) stack.removeAt(stack.lastIndex)
            }, Modifier.fillMaxSize().opalusTransitionHandoff(
                claim = { acceptHandoff }, release = { destination }
            ).opalusSwipeBack(), transition = effect, durationScale = scale) { id ->
                NavEntry(id) {
                    nav = checkNotNull(LocalOpalusNavigationState.current)
                    val paused = nav.isInteractionBlocked
                    if (id == 1) gesture = LocalOpalusBackGesture.current
                    SideEffect { if (id in blocked.indices) blocked[id] = paused }
                    Box(Modifier.fillMaxSize().background(if (id == 0) Color.White else Color.Blue).clickable { clicks.add(id) })
                }
            }
        }
        fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
        fun sample() = scene.render(frame++ * 16_000_000L).use { image ->
            Bitmap.makeFromImage(image).use { pixels ->
                (0 until 400).map { pixels.getColor(it, 150) shr 16 and 255 }
            }
        }
        private fun send(type: PointerEventType, x: Int, y: Int = 140) {
            val pressed = type != PointerEventType.Release
            scene.sendPointerEvent(type,
                listOf(ComposeScenePointer(PointerId(1), Offset(x.toFloat(), y.toFloat()), pressed, PointerType.Mouse)),
                buttons = PointerButtons(isPrimaryPressed = pressed), timeMillis = frame++ * 16)
            advance(1)
        }
        fun down(x: Int, y: Int = 140) = send(PointerEventType.Press, x, y)
        fun move(x: Int, y: Int = 140) = send(PointerEventType.Move, x, y)
        fun up(x: Int, y: Int = 140) = send(PointerEventType.Release, x, y)
        fun tap(x: Int) { down(x); up(x) }
        fun grab(x: Int, direction: Int): Float {
            down(x)
            val before = top.progress
            move(x + direction * 35)
            assertEquals(TransitionPhase.Dragging, top.phase)
            assertEquals(before, top.progress, 0.09f, "jump on claim")
            return top.progress
        }
    }

    private fun checkHost(effect: OpalusPageTransition = slide, scale: Float = 1f, block: Host.() -> Unit) {
        java.awt.EventQueue.invokeAndWait {
            val host = Host(effect, scale)
            try { host.advance(6); host.block() } finally { host.scene.close() }
        }
    }

    private val edgePush = OpalusPageTransitions.Ios.PushLeadingEdge

    @Test fun edgeFollowsRenderedPageDuringEntryExitAndRebound() = checkHost(edgePush, 5f) {
        stack.add(1)
        advance(20)
        fun edge(): Int = sample().indexOfFirst { it < 10 }.also { assertTrue(it in 25..360, "edge=$it") }
        fun catchPage() {
            val x = edge() + 8
            grab(x, 1)
            move(x + 63)
            assertTrue(gesture.isActive)
            move(40); advance(10); up(40)
        }
        down(4); move(45)
        assertFalse(gesture.isActive)
        up(45)
        val outside = edge() + 40
        down(outside); move(outside + 37)
        assertFalse(gesture.isActive)
        up(outside + 37)
        catchPage()
        advance(180)
        assertEquals(TransitionPhase.Entered, top.phase)
        gesture.start(); gesture.progress(.35f); gesture.cancel(); advance(4)
        assertEquals(TransitionPhase.Cancelling, top.phase)
        catchPage()
        advance(180)
        stack.removeAt(1); advance(16)
        catchPage()
    }

    @Test fun customBoundsAreSampledOnlyOncePerDown() {
        var reads = 0
        val effect = slide.copy(
            gestureReference = GestureReference.MovingLayer,
            backGestureRegion = io.github.opalusui.opalus.ui.animation.BackGestureRegion.LeadingEdge,
            gestureBounds = { progress, host, _ ->
                reads++
                host.translate(host.width * (1f - progress), 0f)
            },
        )
        checkHost(effect, 2f) {
            stack.add(1); advance(30)
            assertEquals(0, reads)
            val x = sample().indexOfFirst { it < 10 } + 5
            grab(x, 1); move(x + 65); advance(12); up(x + 65); advance(20)
            assertEquals(1, reads)
        }
    }

    @Test fun hostAndCombinedPoliciesStillAcceptHostStrip() {
        for (ref in listOf(GestureReference.Host, GestureReference.HostOrLayer)) {
            checkHost(edgePush.copy(gestureReference = ref), 5f) {
                stack.add(1); advance(20)
                assertTrue(top.progress < .9f)
                grab(6, 1); up(41)
            }
        }
    }

    @Test fun handoffWhileOpeningCanReturnOrLandWithoutImplicitPop() = checkHost {
        acceptHandoff = true
        stack.add(1)
        advance(10)
        down(280); move(200)
        assertTrue(gesture.isActive)
        val held = top.progress
        advance(5)
        assertEquals(held, top.progress)
        up(200); advance(80)
        assertEquals(TransitionPhase.Entered, top.phase)
        assertEquals(listOf(0, 1), stack.toList())
        stack.removeAt(1); advance(8)
        var arrivals = 0
        destination = HandoffTarget(HandoffPose(Offset(10f, 20f), .4f)) { key ->
            assertEquals(1, key)
            arrivals++
        }
        down(250); move(180); up(140)
        assertEquals(0, arrivals)
        advance(55)
        assertEquals(1, arrivals)
        assertEquals(0, pops)
        assertEquals(1, nav.depth)
    }

    @Test fun replacingStackDuringFlightRevokesTheDrop() = checkHost {
        acceptHandoff = true
        var arrivals = 0
        destination = HandoffTarget(HandoffPose(scale = .3f)) { arrivals++ }
        stack.add(1); advance(10)
        down(270); move(220); up(180); advance(3)
        assertTrue(gesture.isActive)
        stack.removeAt(1); advance(90)
        assertEquals(0, arrivals)
        assertEquals(1, nav.depth)
        assertFalse(nav.isRunning)
    }

    @Test fun openingHandoffLetsRouterRemoveTheEntryOnce() = checkHost {
        acceptHandoff = true
        destination = HandoffTarget(HandoffPose(scale = .2f, alpha = 0f)) { key ->
            assertEquals(key, stack.removeAt(1))
        }
        stack.add(1); advance(12)
        down(270); move(220); up(180); advance(50)
        assertEquals(listOf(0), stack.toList())
        assertEquals(0, pops)
        assertFalse(nav.isRunning)
    }

    @Test fun bothPagesIgnoreClicksAndHeldPressUntilIdle() = checkHost {
        tap(50)
        stack.add(1)
        advance(12)
        assertTrue(blocked.all { it })
        tap(30)
        tap(370)
        down(370)
        advance(50)
        up(370)
        assertEquals(listOf(0), clicks)
        assertTrue(blocked.none { it })
        tap(370)
        stack.removeAt(1)
        advance(15)
        assertTrue(blocked.all { it })
        tap(30)
        tap(370)
        advance(11)
        assertTrue(top.progress < 0.25f)
        tap(30)
        assertEquals(listOf(0, 1), clicks)
        advance(20)
        assertFalse(blocked[0])
        tap(30)
        assertEquals(listOf(0, 1, 0), clicks)
    }

    @Test fun repeatedDragsCanReverseCommitAndCatchRebound() = checkHost {
        stack.add(1)
        advance(21)
        val first = grab(100, 1)
        move(195)
        assertEquals(first - 0.15f, top.progress, 0.01f)
        advance(5)
        up(195)
        advance(4)
        assertEquals(TransitionPhase.Exiting, top.phase)
        val closing = grab(335, -1)
        move(75)
        assertEquals((closing + 0.5625f).coerceAtMost(1f), top.progress, 0.01f)
        advance(5)
        up(75)
        advance(4)
        assertEquals(TransitionPhase.Cancelling, top.phase)
        tap(370)
        val restoring = grab(65, 1)
        move(325)
        assertTrue(top.progress < restoring - 0.5f)
        advance(5)
        up(325)
        advance(55)
        assertEquals(1, pops)
        assertEquals(listOf(0), stack.toList())
        assertFalse(nav.isInteractionBlocked)
        assertTrue(clicks.isEmpty())
    }

    @Test fun alreadyPoppedLayerCanBeScrubbedButNeverPopsRoot() = checkHost {
        stack.add(1)
        advance(55)
        stack.removeAt(1)
        advance(20)
        val closing = grab(300, -1)
        move(145)
        assertEquals(closing + 0.3f, top.progress, 0.01f)
        advance(50)
        assertEquals(1, top.key)
        up(145)
        advance(55)
        assertEquals(0, pops)
        assertEquals(0, top.key)
        assertFalse(nav.isInteractionBlocked)
    }

    @Test fun builtInsCanRegrabReleaseAndCancelWithoutLosingThePage() {
        for (effect in listOf(OpalusPageTransitions.HorizontalDepthPush, OpalusPageTransitions.Ios.Push,
            OpalusPageTransitions.Ios.Zoom)) checkHost(effect, 3f) {
            stack.add(1)
            advance(18)
            assertTrue(gesture.start(), "enter ${effect.effect}")
            gesture.progress(0.45f)
            gesture.commit()
            advance(6)
            assertTrue(gesture.start(), "exit ${effect.effect}")
            gesture.progress(0.3f)
            gesture.cancel()
            advance(5)
            assertTrue(gesture.start(), "rebound ${effect.effect}")
            gesture.progress(0.15f)
            advance(6)
            assertEquals(0.85f, top.progress, 0.001f)
            gesture.cancel()
            advance(150)
            assertEquals(1f, top.coveredProgress)
            assertEquals(0, pops)
            assertFalse(nav.isInteractionBlocked)
            tap(370)
            assertEquals(listOf(1), clicks)
        }
    }

    @Test fun zoomGrabKeepsCurrentFrameAndBlocksClicksThroughCoveredReturn() = checkHost(OpalusPageTransitions.Ios.Zoom, 2f) {
        stack.add(1)
        advance(90)
        stack.removeAt(1)
        advance(16)
        val before = sample()
        val covered = top.coveredProgress
        assertTrue(gesture.start())
        gesture.progress(gesture.progress)
        val after = sample()
        assertEquals(before, after, "grabbing without displacement must preserve opacity and position")
        assertEquals(covered, top.coveredProgress, 0.001f)
        gesture.progress(0.35f)
        advance(2)
        assertTrue(top.coveredProgress > covered)
        gesture.cancel()
        var sawTail = false
        repeat(100) {
            advance(1)
            if (!sawTail && top.phase == TransitionPhase.Settling && top.coveredProgress > 0f) {
                sawTail = true
                assertTrue(nav.isInteractionBlocked)
                tap(30)
            }
        }
        assertTrue(sawTail)
        assertTrue(clicks.isEmpty())
        assertFalse(nav.isInteractionBlocked)
        tap(30)
        assertEquals(listOf(0), clicks)
    }

    @Test fun rejectedPopReopensAndReleasesTheInputLock() = checkHost {
        stack.add(1)
        advance(55)
        acceptPop = false
        assertTrue(gesture.start())
        gesture.progress(0.55f)
        gesture.commit()
        advance(100)
        assertEquals(1, pops)
        assertEquals(TransitionPhase.Entered, top.phase)
        assertFalse(nav.isInteractionBlocked)
        tap(250)
        assertEquals(listOf(1), clicks)
    }

    @Test fun externalRemovalDuringDragDoesNotLeaveAnOwnerOrAStuckLayer() = checkHost {
        stack.add(1)
        advance(12)
        assertTrue(gesture.start())
        gesture.progress(0.55f)
        stack.removeAt(1)
        advance(55)
        assertEquals(1, nav.depth)
        assertFalse(nav.isInteractionBlocked)
        stack.add(1)
        advance(55)
        assertTrue(gesture.start())
        gesture.cancel()
        advance(55)
        assertFalse(nav.isInteractionBlocked)
        assertEquals(0, pops)
    }

    @Test fun interruptionPolicyDoesNotDisableIdleSwipes() = checkHost(opalusTransition {
        motion = tween(480)
        gesture { interruption = OpalusGestureInterruption.Never }
    }) {
        stack.add(1)
        advance(10)
        assertFalse(gesture.start())
        advance(35)
        assertTrue(gesture.start())
        gesture.progress(0.25f)
        gesture.cancel()
        advance(5)
        assertFalse(gesture.start())
        advance(40)
        stack.removeAt(1)
        advance(5)
        assertFalse(gesture.start())
        advance(35)
        assertFalse(nav.isInteractionBlocked)
    }

    @Test fun zoomExitingRegrabReturnsTo2dDragSessionAndRebounds() = checkHost(OpalusPageTransitions.Ios.Zoom, 2f) {
        stack.add(1)
        advance(60)
        // First drag past pan dismiss threshold and release -> enters Exiting (landing) phase.
        down(200, 40)
        move(200, 80)
        move(200, 240)
        advance(4)
        up(200, 240)
        advance(6)
        assertEquals(TransitionPhase.Exiting, top.phase)
        assertEquals(listOf(0, 1), stack.toList())

        // Re-grab during Exiting phase -> returns to 2D Zoom dismiss session (Dragging) and re-expands.
        down(200, 140)
        move(200, 165)
        advance(4)
        assertEquals(TransitionPhase.Dragging, top.phase)
        assertFalse(top.isExiting)
        // Holding still lets the underlying rebound flight restore progress toward full screen.
        advance(45)
        assertTrue(top.progress > 0.85f, "expected re-grabbed Zoom layer to re-expand toward full screen, got ${top.progress}")
        up(200, 165)
        advance(60)
        assertEquals(TransitionPhase.Entered, top.phase)
        assertEquals(0, pops)
        assertEquals(listOf(0, 1), stack.toList())
        assertFalse(nav.isInteractionBlocked)
    }

    @Test fun insertingEntryUnderneathPreservesTopLayerAndZOrder() = checkHost {
        stack.add(1)
        advance(55)
        assertEquals(1, top.key)
        assertEquals(TransitionPhase.Entered, top.phase)

        // Simulate wide->narrow layout switch inserting a root Settings layer at index 0.
        stack.add(0, -1)
        advance(6)
        assertEquals(1, top.key, "underneath insertion must not cover the active top page")
        assertEquals(TransitionPhase.Entered, top.phase)
        assertFalse(nav.isInteractionBlocked, "underneath insertion must not play an enter animation")
        tap(200)
        assertEquals(listOf(1), clicks, "top layer must remain clickable after underneath insertion")

        // Removing the underneath layer while covered must also clean up silently without blocking.
        stack.removeAt(0)
        advance(6)
        assertEquals(1, top.key)
        assertFalse(nav.isInteractionBlocked)
    }

    @Test fun zoomBackSwipeRetreatingLeftOfOriginReengagesImmediately() = checkHost(OpalusPageTransitions.Ios.Zoom, 1f) {
        stack.add(1)
        advance(40)
        assertEquals(TransitionPhase.Entered, top.phase)

        // Start a horizontal back-swipe at x=200 and shrink the page to the right.
        down(200, 150)
        move(250, 150)
        move(310, 110)
        assertEquals(TransitionPhase.Dragging, top.phase)
        assertTrue(top.progress < 0.90f, "expected Zoom page to shrink on right swipe, got ${top.progress}")

        // Retreat left past the original trigger x=200 to x=80 -> card returns to full-screen rest.
        move(80, 110)
        advance(12)
        assertEquals(TransitionPhase.Dragging, top.phase)
        assertEquals(1.0f, top.progress, 0.005f, "retreating past origin must return cleanly to full-screen scale")

        // Reversing right from x=80 -> x=150 (still left of original x=200) must immediately shrink again.
        move(150, 110)
        assertEquals(TransitionPhase.Dragging, top.phase)
        assertTrue(top.progress < 0.92f, "reversing right after retreating must re-engage immediately, got ${top.progress}")

        up(150, 110)
        advance(40)
        assertEquals(TransitionPhase.Entered, top.phase)
        assertFalse(nav.isInteractionBlocked)
    }

    @Test fun exitFinal20PercentVisualProgressBlocksTakeoverWhileEarlierExitAllowsIt() = checkHost(
        slide.copy(
            interruption = OpalusGestureInterruption.blockMargins(
                exitEnd = 0.2f,
                basis = OpalusInterruptionProgressBasis.Visual,
            ),
        ),
    ) {
        stack.add(1)
        advance(48)
        assertEquals(TransitionPhase.Entered, top.phase)

        // Start programmatic exit (640ms linear = 40 frames at 16ms).
        stack.removeAt(1)
        advance(16) // ~40% visual exit progress -> allowed (< 80%)
        assertEquals(TransitionPhase.Exiting, top.phase)
        assertTrue(top.visualProgress in 0.2f..0.75f, "expected mid-exit visualProgress, got ${top.visualProgress}")
        assertTrue(gesture.start(), "expected mid-exit takeover to be allowed before final 20%")
        assertEquals(TransitionPhase.Dragging, top.phase)
        // Release/cancel on removed layer commits the remaining exit.
        gesture.cancel()

        // Advance until inside the final 20% visual exit tail (visualProgress >= 0.8f).
        var reachedTail = false
        for (i in 0 until 60) {
            advance(1)
            if (top.phase == TransitionPhase.Exiting && top.visualProgress >= 0.8f) {
                reachedTail = true
                assertFalse(
                    gesture.start(),
                    "expected exit takeover to be rejected in final 20% visual tail (visualProgress=${top.visualProgress})",
                )
                assertEquals(TransitionPhase.Exiting, top.phase)
                break
            }
        }
        assertTrue(reachedTail, "expected exit animation to pass through visualProgress >= 0.8f")
        advance(25)
        assertEquals(0, top.key)
        assertFalse(nav.isInteractionBlocked)
    }

    @Test fun timeBasedInterruptionMarginsAndTelemetryRespectDurationScaleOnDefaultPresets() {
        // Test both tween-based Ios.Push and spring-based Ios.Zoom default presets with durationScale = 2f.
        val pushTransition = OpalusPageTransitions.Ios.Push.copy(
            interruption = OpalusGestureInterruption.blockMargins(
                enterStart = 0.25f,
                enterEnd = 0.25f,
                basis = OpalusInterruptionProgressBasis.Time,
            ),
        )
        checkHost(pushTransition, scale = 2f) {
            stack.add(1)
            advance(4) // ~64ms out of 800ms (8% timeProgress < 25%)
            assertEquals(TransitionPhase.Entering, top.phase)
            assertTrue(top.totalDurationMillis > 600f, "expected scaled totalDurationMillis > 600ms, got ${top.totalDurationMillis}")
            assertEquals(2f, top.durationScale, 0.01f)
            assertTrue(top.timeProgress < 0.25f, "expected timeProgress < 0.25f, got ${top.timeProgress}")
            assertFalse(gesture.start(), "expected enter takeover rejected in first 25% of time")

            advance(18) // ~352ms out of 800ms (~44% timeProgress in 25%..75%)
            assertEquals(TransitionPhase.Entering, top.phase)
            assertTrue(top.timeProgress in 0.25f..0.75f, "expected mid timeProgress, got ${top.timeProgress}")
            assertTrue(gesture.start(), "expected enter takeover allowed in middle time window")
            gesture.cancel()
            advance(60)
            assertEquals(TransitionPhase.Entered, top.phase)
        }

        val zoomTransition = OpalusPageTransitions.Ios.Zoom.copy(
            interruption = OpalusGestureInterruption.blockMargins(
                enterStart = 0.20f,
                basis = OpalusInterruptionProgressBasis.Time,
            ),
        )
        checkHost(zoomTransition, scale = 1.5f) {
            stack.add(1)
            advance(3)
            assertEquals(TransitionPhase.Entering, top.phase)
            assertTrue(top.totalDurationMillis > 200f, "expected Zoom spring settling totalDurationMillis > 200ms, got ${top.totalDurationMillis}")
            assertTrue(top.timeProgress < 0.20f, "expected Zoom early timeProgress < 0.20f, got ${top.timeProgress}")
            assertFalse(gesture.start(), "expected Zoom enter takeover rejected in first 20% of time")

            advance(15)
            assertTrue(top.timeProgress >= 0.20f || top.phase == TransitionPhase.Entered)
            assertTrue(gesture.start(), "expected Zoom takeover allowed after 20% time margin")
            gesture.cancel()
            advance(60)
            assertEquals(TransitionPhase.Entered, top.phase)
        }
    }

    @Test fun customComparisonPredicateReceivesTimeAndVisualProgress() {
        var observedContext: OpalusInterruptionContext? = null
        val customPolicy = OpalusGestureInterruption.custom { ctx ->
            observedContext = ctx
            when (ctx.phase) {
                TransitionPhase.Entering -> ctx.timeProgress > 0.30f && ctx.visualProgress < 0.90f
                TransitionPhase.Exiting -> ctx.visualProgress < 0.80f
                else -> true
            }
        }
        checkHost(slide.copy(interruption = customPolicy)) {
            stack.add(1)
            advance(5) // ~80ms / 640ms = 12.5% -> rejected by timeProgress > 0.30f
            assertFalse(gesture.start())
            val early = checkNotNull(observedContext)
            assertEquals(TransitionPhase.Entering, early.phase)
            assertTrue(early.timeProgress <= 0.30f)
            assertTrue(early.elapsedDurationMillis > 0f)
            assertTrue(early.totalDurationMillis >= 600f)

            advance(15) // ~320ms / 640ms = 50% -> allowed
            assertTrue(gesture.start())
            val mid = checkNotNull(observedContext)
            assertTrue(mid.timeProgress > 0.30f && mid.visualProgress < 0.90f)
            gesture.cancel()
            advance(50)
            assertEquals(TransitionPhase.Entered, top.phase)
        }
    }

    @Test fun androidSystemPredictiveBackRespectsInterruptionAndConsumesBlockedCommit() {
        val stack = mutableStateListOf(0)
        var externalProgress by mutableStateOf<Float?>(null)
        lateinit var hostState: OpalusTransitionHostState
        var frame = 0L
        val transition = slide.copy(
            interruption = OpalusGestureInterruption.blockMargins(
                enterStart = 0.50f,
                basis = OpalusInterruptionProgressBasis.Time,
            ),
        )
        val scene = ImageComposeScene(400, 300, density = Density(1f)) {
            hostState = rememberOpalusTransitionHostState()
            OpalusTransitionHost(
                entries = stack.map { id -> OpalusTransitionEntry(key = id) { Box(Modifier.fillMaxSize()) } },
                onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                transition = transition,
                externalBackProgress = externalProgress,
                hostState = hostState,
            )
        }
        fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
        try {
            advance(4)
            stack.add(1)
            advance(5) // ~80ms / 640ms (blocked enterStart = 0.50f)
            assertEquals(TransitionPhase.Entering, hostState.topTransition?.phase)
            assertFalse(hostState.canInterruptTop)

            // Simulate Android Predictive Back starting during blocked window.
            externalProgress = 0.25f
            advance(3)
            assertEquals(TransitionPhase.Entering, hostState.topTransition?.phase, "blocked predictive back must not interrupt Entering animation")
            assertTrue(hostState.shouldConsumeSystemBack(), "blocked predictive back commit must be consumed without popping")

            // End blocked gesture and wait until animation finishes (Entered).
            externalProgress = null
            advance(50)
            assertEquals(TransitionPhase.Entered, hostState.topTransition?.phase)
            assertTrue(hostState.canInterruptTop)

            // Now start a valid Android Predictive Back while idle -> takes over and allows commit.
            externalProgress = 0.35f
            advance(3)
            assertEquals(TransitionPhase.Dragging, hostState.topTransition?.phase)
            assertFalse(hostState.shouldConsumeSystemBack(), "accepted predictive back drag must be allowed to commit")
        } finally {
            scene.close()
        }
    }

    @Test fun playgroundTransitionsAllEnforceExitFinal20PercentVisualBlock() {
        for (item in TransitionShowcaseItem.entries) {
            assertEquals(
                PlaygroundExitTailBlockedInterruption,
                item.transition.interruption,
                "Expected ${item.name} in TransitionShowcaseItem to apply PlaygroundExitTailBlockedInterruption",
            )
        }
        for (preset in Nav3TransitionPreset.entries) {
            assertEquals(
                PlaygroundExitTailBlockedInterruption,
                preset.toTransition().interruption,
                "Expected ${preset.name} in Nav3TransitionPreset to apply PlaygroundExitTailBlockedInterruption",
            )
        }
        assertEquals(OpalusInterruptionProgressBasis.Visual, PlaygroundExitTailBlockedInterruption.progressBasis)
        assertEquals(0f..0.8f, PlaygroundExitTailBlockedInterruption.exitingRange)
        assertEquals(
            OpalusGestureInterruption.Never,
            OpalusGestureInterruption.blockMargins(enterStart = 1f, exitStart = 1f, reboundStart = 1f),
        )
        val exitDisabled = OpalusGestureInterruption(exitingRange = null)
        assertFalse(exitDisabled.allows(OpalusInterruptionContext(TransitionPhase.Exiting, 0.2f, 0.2f, 0.8f, 60f, 300f, 1f)))
        assertTrue(exitDisabled.allows(OpalusInterruptionContext(TransitionPhase.Entering, 0.2f, 0.2f, 0.2f, 60f, 300f, 1f)))
    }
}
