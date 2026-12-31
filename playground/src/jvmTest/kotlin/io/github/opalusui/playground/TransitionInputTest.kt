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
import androidx.compose.runtime.mutableStateListOf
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
            }, Modifier.fillMaxSize().opalusSwipeBack(), transition = effect, durationScale = scale) { id ->
                NavEntry(id) {
                    nav = checkNotNull(LocalOpalusNavigationState.current)
                    val paused = nav.isInteractionBlocked
                    if (id == 1) gesture = LocalOpalusBackGesture.current
                    SideEffect { blocked[id] = paused }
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
        private fun send(type: PointerEventType, x: Int) {
            val pressed = type != PointerEventType.Release
            scene.sendPointerEvent(type,
                listOf(ComposeScenePointer(PointerId(1), Offset(x.toFloat(), 140f), pressed, PointerType.Mouse)),
                buttons = PointerButtons(isPrimaryPressed = pressed), timeMillis = frame++ * 16)
            advance(1)
        }
        fun down(x: Int) = send(PointerEventType.Press, x)
        fun move(x: Int) = send(PointerEventType.Move, x)
        fun up(x: Int) = send(PointerEventType.Release, x)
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
        gesture { interruption = OpalusGestureInterruption(false, false, false) }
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
}
