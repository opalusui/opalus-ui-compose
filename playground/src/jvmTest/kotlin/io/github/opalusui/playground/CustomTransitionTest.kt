package io.github.opalusui.playground

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.navigation3.runtime.NavEntry
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNav3Metadata
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.navigation.*
import org.jetbrains.skia.Bitmap
import kotlin.test.*

@OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
class CustomTransitionTest {
    @Test fun customMotionUpdatesPixelsWithoutRecomposingPage() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf(0)
            var pageCompositions = 0
            var rendererCompositions = 0
            var front = 0f
            var back = 0f
            var above: OpalusTransitionState? = null
            var nav: OpalusNavigationState? = null
            val effect = opalusTransition {
                scaleCoveredPage = false
                motion = tween(640, easing = LinearEasing)
                exitMotion = tween(160, easing = LinearEasing)
                foreground { front = progress; translationX = width * (1f - progress) }
                background { back = coveredProgress; scale = 1f - progress * 0.1f }
                renderer = object : OpalusTransitionRenderer {
                    @Composable override fun Render(state: OpalusTransitionState, content: @Composable () -> Unit) {
                        SideEffect { rendererCompositions++ }
                        content()
                    }
                }
            }
            val scene = ImageComposeScene(240, 320, density = Density(1f)) {
                OpalusNavDisplay(stack, { stack.removeAt(stack.lastIndex) }) { id ->
                    NavEntry(id, metadata = if (id == 1) OpalusNav3Metadata.transition(effect) else emptyMap()) {
                        if (id == 0) {
                            above = LocalOpalusAboveTransition.current
                            nav = LocalOpalusNavigationState.current
                        } else SideEffect { pageCompositions++ }
                        Box(Modifier.fillMaxSize().background(if (id == 0) Color.Red else Color.Blue))
                    }
                }
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            try {
                advance(6)
                stack.add(1)
                advance(8)
                val initial = pageCompositions to rendererCompositions
                assertTrue(initial.first > 0 && initial.second > 0)
                advance(14)
                assertEquals(initial, pageCompositions to rendererCompositions)
                assertTrue(front in 0.30f..0.60f, "progress $front")
                assertEquals(front, back, 0.03f)
                assertSame(above, nav?.top)
                assertEquals(TransitionPhase.Entering, above?.phase)
                scene.render(frame++ * 16_000_000L).use { image ->
                    Bitmap.makeFromImage(image).use { b ->
                        assertEquals(0xff0000, b.getColor(1, 150) and 0xffffff)
                        assertEquals(0x0000ff, b.getColor(210, 150) and 0xffffff)
                    }
                }
                advance(35)
                assertEquals(TransitionPhase.Entered, above?.phase)
                stack.removeAt(1)
                advance(5)
                assertEquals(TransitionPhase.Exiting, above?.phase)
                advance(15)
                assertNull(above)
                assertEquals(1, nav?.depth)
            } finally { scene.close() }
        }
    }

    @Test fun oldSystemProgressDoesNotFollowANewDestination() {
        java.awt.EventQueue.invokeAndWait {
            val external = mutableStateOf<Float?>(null)
            val pages = mutableStateListOf(OpalusTransitionEntry(0) {}, OpalusTransitionEntry(1) {})
            lateinit var next: OpalusTransitionState
            val scene = ImageComposeScene(200, 320, density = Density(1f)) {
                OpalusTransitionHost(pages.toList(), { fail("unexpected pop") }, externalBackProgress = external.value)
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            try {
                advance(6)
                external.value = 0.55f
                advance(4)
                pages.add(OpalusTransitionEntry(2) { next = checkNotNull(LocalOpalusTransition.current) })
                advance(5)
                external.value = 0.95f
                advance(50)
                assertFalse(next.isDragging)
                assertEquals(1f, next.progress)
                external.value = null
                advance(5)
                assertEquals(TransitionPhase.Entered, next.phase)
            } finally { scene.close() }
        }
    }

    @Test fun systemGestureDrivesZoomAndCancelsWithoutPopping() {
        java.awt.EventQueue.invokeAndWait {
            val external = mutableStateOf<Float?>(null)
            val mode = mutableStateOf(OpalusGestureMode.Hybrid)
            lateinit var state: OpalusTransitionState
            lateinit var gesture: OpalusBackGesture
            val entries = listOf(OpalusTransitionEntry(0) {}, OpalusTransitionEntry(1, transition = OpalusPageTransitions.Ios.Zoom) {
                state = checkNotNull(LocalOpalusTransition.current)
                gesture = LocalOpalusBackGesture.current
            })
            val scene = ImageComposeScene(240, 320, density = Density(1f)) {
                OpalusTransitionHost(entries, { fail("unexpected pop") }, gestureMode = mode.value, externalBackProgress = external.value)
            }
            var tick = 0L
            fun advance(n: Int) = repeat(n) { scene.render(tick++ * 16_000_000L).close() }
            try {
                advance(6)
                external.value = 0.65f
                advance(5)
                assertEquals(TransitionPhase.Dragging, state.phase)
                assertEquals(0.35f, state.progress, 0.001f)
                assertEquals(state.progress, state.coveredProgress)
                assertFalse(gesture.start())
                external.value = null
                advance(90)
                assertEquals(1f, state.progress)
                assertEquals(TransitionPhase.Entered, state.phase)
                mode.value = OpalusGestureMode.SystemOnly
                advance(3)
                assertFalse(gesture.isEnabled)
                mode.value = OpalusGestureMode.OpalusOnly
                external.value = 0.45f
                advance(4)
                assertTrue(gesture.isEnabled)
                assertEquals(1f, state.progress)
                mode.value = OpalusGestureMode.Disabled
                advance(3)
                assertFalse(gesture.isEnabled)
            } finally { scene.close() }
        }
    }

    @Test fun transitionSpecRoutesPairsOnPushAndReplace() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("A")
            var nav: OpalusNavigationState? = null
            val scene = ImageComposeScene(240, 320, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    transition = OpalusPageTransitions.Ios.Push,
                    transitionSpec = { from, to ->
                        when {
                            from == "A" && to == "B" -> OpalusPageTransitions.Material3.SharedAxisX
                            from == "A" && to == "C" -> OpalusPageTransitions.Material3.Fade
                            from == "B" && to == "C" -> OpalusPageTransitions.Material3.Fade
                            else -> null
                        }
                    },
                ) { key ->
                    NavEntry(key) {
                        nav = LocalOpalusNavigationState.current
                    }
                }
            }
            var tick = 0L
            fun advance(n: Int) = repeat(n) { scene.render(tick++ * 16_000_000L).close() }
            try {
                advance(6)
                // Push A -> B uses SharedAxisX from transitionSpec.
                stack.add("B")
                advance(4)
                assertEquals(OpalusPageTransitions.Material3.SharedAxisX, nav?.top?.transition)
                advance(40)
                assertEquals(TransitionPhase.Entered, nav?.top?.phase)

                // Replace [A, B] -> [C] exits B with Fade from transitionSpec("B", "C") directly over C.
                stack.clear()
                stack.add("C")
                advance(2)
                assertEquals(TransitionPhase.Exiting, nav?.top?.phase)
                assertEquals(OpalusPageTransitions.Material3.Fade, nav?.top?.transition)
                advance(30)
                assertEquals("C", nav?.top?.key)
                assertEquals(TransitionPhase.Entered, nav?.top?.phase)
            } finally { scene.close() }
        }
    }

    @Test fun stackReplaceFromDetailToPeerRootUsesSingleCleanCrossfadeWithoutPushCollision() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("CategoryA")
            var nav: OpalusNavigationState? = null
            val scene = ImageComposeScene(240, 320, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    transition = OpalusPageTransitions.Ios.Push,
                ) { key ->
                    val meta = if (key.startsWith("Category")) {
                        OpalusNav3Metadata.transition(OpalusPageTransitions.Crossfade)
                    } else {
                        emptyMap()
                    }
                    NavEntry(key, metadata = meta) {
                        nav = LocalOpalusNavigationState.current
                    }
                }
            }
            var tick = 0L
            fun advance(n: Int) = repeat(n) { scene.render(tick++ * 16_000_000L).close() }
            try {
                advance(6)
                // Push detail page (Ios.Push) onto CategoryA (Crossfade).
                stack.add("DetailX")
                advance(40)
                assertEquals("DetailX", nav?.top?.key)
                assertEquals(TransitionPhase.Entered, nav?.top?.phase)

                // Simulate sidebar click: atomically replace [CategoryA, DetailX] -> [CategoryB].
                stack.clear()
                stack.add("CategoryB")
                advance(3)
                assertEquals(2, nav?.depth, "intermediate CategoryA must be purged immediately; only DetailX underlay + CategoryB")
                assertEquals("DetailX", nav?.get(0)?.key)
                assertEquals(TransitionPhase.Entered, nav?.get(0)?.phase, "DetailX must stay stationary as underlay instead of running Ios.Push exit")
                assertEquals("CategoryB", nav?.top?.key)
                assertEquals(TransitionPhase.Entering, nav?.top?.phase)
                assertEquals(OpalusPageTransitions.Crossfade, nav?.top?.transition)

                // Settle cleanly with zero leftover underlay layers.
                advance(35)
                assertEquals(1, nav?.depth)
                assertEquals("CategoryB", nav?.top?.key)
                assertEquals(TransitionPhase.Entered, nav?.top?.phase)
                assertFalse(nav?.isInteractionBlocked ?: true)

                // Rapid back-and-forth sidebar switches mid-transition must not accumulate layers or collide.
                stack.clear()
                stack.add("CategoryC")
                advance(4)
                assertEquals(2, nav?.depth)
                assertEquals("CategoryC", nav?.top?.key)
                stack.clear()
                stack.add("CategoryB")
                advance(4)
                assertEquals(2, nav?.depth)
                assertEquals("CategoryB", nav?.top?.key)
                assertEquals(TransitionPhase.Entering, nav?.top?.phase)
                advance(35)
                assertEquals(1, nav?.depth)
                assertEquals("CategoryB", nav?.top?.key)
                assertEquals(TransitionPhase.Entered, nav?.top?.phase)
                assertFalse(nav?.isInteractionBlocked ?: true)
            } finally { scene.close() }
        }
    }

    @Test fun crossCategoryDetailReplaceAndMultiPopPurgeHiddenLayers() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("CategoryA")
            var nav: OpalusNavigationState? = null
            val scene = ImageComposeScene(240, 320, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    transition = OpalusPageTransitions.Ios.Push,
                ) { key ->
                    val meta = if (key.startsWith("Category")) {
                        OpalusNav3Metadata.transition(OpalusPageTransitions.Crossfade)
                    } else {
                        emptyMap()
                    }
                    NavEntry(key, metadata = meta) {
                        nav = LocalOpalusNavigationState.current
                    }
                }
            }
            var tick = 0L
            fun advance(n: Int) = repeat(n) { scene.render(tick++ * 16_000_000L).close() }
            try {
                advance(6)
                stack.add("DetailX")
                advance(40)

                // Cross-category jump: [CategoryA, DetailX] -> [CategoryB, DetailY].
                stack.clear()
                stack.add("CategoryB")
                stack.add("DetailY")
                advance(3)
                assertEquals(3, nav?.depth, "expected [CategoryB, DetailX underlay, DetailY entering]")
                assertEquals("CategoryB", nav?.get(0)?.key)
                assertEquals("DetailX", nav?.get(1)?.key)
                assertEquals(TransitionPhase.Entered, nav?.get(1)?.phase)
                assertEquals("DetailY", nav?.top?.key)
                assertEquals(TransitionPhase.Entering, nav?.top?.phase)
                assertEquals(OpalusPageTransitions.Ios.Push, nav?.top?.transition)

                advance(45)
                assertEquals(2, nav?.depth)
                assertEquals("DetailY", nav?.top?.key)
                assertEquals(TransitionPhase.Entered, nav?.top?.phase)

                // Multi-level pop: [CategoryB, DetailY, DetailZ] -> [CategoryB] purges hidden DetailY immediately.
                stack.add("DetailZ")
                advance(45)
                assertEquals(3, nav?.depth)
                while (stack.size > 1) stack.removeAt(stack.lastIndex)
                advance(3)
                assertEquals(2, nav?.depth, "hidden intermediate DetailY must not animate during multi-pop")
                assertEquals("CategoryB", nav?.get(0)?.key)
                assertEquals("DetailZ", nav?.top?.key)
                assertEquals(TransitionPhase.Exiting, nav?.top?.phase)
                advance(45)
                assertEquals(1, nav?.depth)
                assertEquals("CategoryB", nav?.top?.key)
                assertEquals(TransitionPhase.Entered, nav?.top?.phase)
            } finally { scene.close() }
        }
    }
}
