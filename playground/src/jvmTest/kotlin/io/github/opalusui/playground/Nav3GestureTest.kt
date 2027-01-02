package io.github.opalusui.playground

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerButtons
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.scene.ComposeScenePointer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNav3Metadata
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.navigation.opalusSwipeBack
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.animation.BackGestureRegion
import io.github.opalusui.opalus.ui.animation.OpalusScrollHandoff
import io.github.opalusui.opalus.ui.animation.SwipeDirection
import io.github.opalusui.opalus.ui.navigation.excludeSwipeBack
import io.github.opalusui.opalus.ui.navigation.opalusScrollHandoff
import io.github.opalusui.opalus.ui.navigation.swipeBackHandle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavStack

class Nav3GestureTest {
    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun slowZoomDismissCannotPopANewerEntry() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf(0, 1)
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    durationScale = 4f,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
                    transition = OpalusPageTransitions.Ios.Zoom,
                    entryProvider = { layer ->
                        NavEntry(layer, metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Zoom)) {
                            Box(Modifier.fillMaxSize().background(if (layer % 2 == 0) Color.DarkGray else Color.Blue))
                        }
                    }
                )
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun pointer(type: PointerEventType, x: Float, y: Float, down: Boolean) {
                scene.sendPointerEvent(
                    type,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = down),
                    timeMillis = frame++ * 16
                )
                advance(2)
            }
            try {
                advance(10)
                pointer(PointerEventType.Press, 200f, 120f, true)
                pointer(PointerEventType.Move, 200f, 150f, true)
                pointer(PointerEventType.Move, 200f, 450f, true)
                advance(10)
                pointer(PointerEventType.Release, 200f, 450f, false)
                advance(5)
                assertEquals(listOf(0, 1), stack.toList())
                stack.add(2)
                advance(240)
                assertEquals(listOf(0, 1, 2), stack.toList(), "old dismissal popped the new page")
                stack.removeAt(2)
                advance(240)
                fun assertPage(color: Int) {
                    scene.render(frame++ * 16_000_000L).use { image ->
                        org.jetbrains.skia.Bitmap.makeFromImage(image).use { bitmap ->
                            assertEquals(color, bitmap.getColor(200, 400) and 0xffffff)
                        }
                    }
                }
                assertPage(0x0000ff)
                stack.add(2)
                advance(240)
                assertPage(0x444444)
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun rightSwipeCancelsOrPopsOneLayer() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf(1)
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                MaterialTheme {
                    io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme {
                        io.github.opalusui.opalus.ui.surface.SurfaceHost { Nav3Layers(stack, Language.EN) }
                    }
                }
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun pointer(type: PointerEventType, x: Float, y: Float, down: Boolean) {
                scene.sendPointerEvent(
                    type,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = down),
                    timeMillis = frame++ * 16
                )
                advance(3)
            }
            fun swipe(fromX: Float, toX: Float, y: Float) {
                pointer(PointerEventType.Press, fromX, y, true)
                pointer(PointerEventType.Move, (fromX + toX) / 2f, y, true)
                pointer(PointerEventType.Move, toX, y, true)
                advance(15)
                pointer(PointerEventType.Release, toX, y, false)
                advance(40)
            }
            try {
                advance(15)
                repeat(2) {
                    pointer(PointerEventType.Press, 210f, 100f, true)
                    pointer(PointerEventType.Release, 210f, 100f, false)
                    advance(40)
                    assertEquals(it + 2, stack.size, "tap opens the next list")
                }
                // Excluded button/list area must not pop on right swipe
                swipe(60f, 340f, 100f)
                assertEquals(listOf(1, 2, 3), stack.toList(), "excluded row area must not return")
                // Swiping left (opposite direction) must not pop
                swipe(320f, 60f, 650f)
                assertEquals(listOf(1, 2, 3), stack.toList(), "opposite direction swipe must not return")
                // Swiping starting on the back button (excludeSwipeBack) must not pop
                swipe(40f, 320f, 40f)
                assertEquals(listOf(1, 2, 3), stack.toList(), "excluded back button must not return")
                // Short right swipe below threshold cancels
                swipe(100f, 150f, 55f)
                assertEquals(listOf(1, 2, 3), stack.toList(), "short swipe cancels")
                // Full left-to-right swipe pops one page
                swipe(60f, 320f, 650f)
                assertEquals(listOf(1, 2), stack.toList(), "first right swipe pops one page")
                // Second left-to-right swipe on header (outside back button) pops next page
                swipe(100f, 360f, 55f)
                assertEquals(listOf(1), stack.toList(), "second right swipe pops one page")
                // Root cannot pop
                swipe(100f, 360f, 55f)
                assertEquals(listOf(1), stack.toList(), "root cannot pop")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun perEntryCoverMetadataAutoSwitchesSwipeDirectionToDown() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "cover")
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
                    transition = OpalusPageTransitions.Ios.Push,
                    entryProvider = { key ->
                        val meta = if (key == "cover") {
                            OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.FullScreenCover)
                        } else {
                            emptyMap()
                        }
                        NavEntry(key, metadata = meta) {
                            Box(Modifier.fillMaxSize().background(if (key == "cover") Color.Blue else Color.Gray))
                        }
                    }
                )
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun pointer(type: PointerEventType, x: Float, y: Float, down: Boolean) {
                scene.sendPointerEvent(
                    type,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = down),
                    timeMillis = frame++ * 16
                )
                advance(3)
            }
            fun swipe(from: Offset, to: Offset) {
                pointer(PointerEventType.Press, from.x, from.y, true)
                pointer(PointerEventType.Move, (from.x + to.x) / 2f, (from.y + to.y) / 2f, true)
                pointer(PointerEventType.Move, to.x, to.y, true)
                advance(15)
                pointer(PointerEventType.Release, to.x, to.y, false)
                advance(40)
            }
            try {
                advance(15)
                // Horizontal right swipe should NOT dismiss a Cover entry
                swipe(Offset(40f, 300f), Offset(340f, 300f))
                assertEquals(listOf("root", "cover"), stack.toList(), "Cover entry ignores horizontal swipe")
                // Vertical downward swipe SHOULD dismiss the Cover entry
                swipe(Offset(200f, 120f), Offset(200f, 560f))
                assertEquals(listOf("root"), stack.toList(), "Cover entry dismisses on downward swipe")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun playgroundHomePushesNav3AndMouseDragReturnsToHome() {
        java.awt.EventQueue.invokeAndWait {
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                Playground(initialLanguage = Language.EN)
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun capturePixel(x: Int, y: Int): Int = scene.render(frame++ * 16_000_000L).use { image ->
                org.jetbrains.skia.Bitmap.makeFromImage(image).use { it.getColor(x, y) }
            }
            fun pointer(type: PointerEventType, x: Float, y: Float, down: Boolean) {
                scene.sendPointerEvent(
                    type,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = down),
                    timeMillis = frame++ * 16
                )
                advance(3)
            }
            try {
                advance(20)
                // Tap "Navigation 3" row on Playground home -> triggers Push transition
                pointer(PointerEventType.Press, 120f, 465f, true)
                pointer(PointerEventType.Release, 120f, 465f, false)
                advance(45)
                // Mouse-drag left-to-right on a non-button area (y = 650f, the non-clickable scroll list)
                pointer(PointerEventType.Press, 50f, 650f, true)
                pointer(PointerEventType.Move, 140f, 650f, true)
                // Mid-drag interactive frame should render cleanly without throwing
                capturePixel(200, 400)
                pointer(PointerEventType.Move, 330f, 650f, true)
                advance(15)
                pointer(PointerEventType.Release, 330f, 650f, false)
                advance(50)
                // Should be back on Playground Home cleanly; tapping Navigation 3 again works without crash
                pointer(PointerEventType.Press, 120f, 465f, true)
                pointer(PointerEventType.Release, 120f, 465f, false)
                advance(45)
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun darkModeToggleUpdatesPlaygroundCatalogBackground() {
        java.awt.EventQueue.invokeAndWait {
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                Playground(initialLanguage = Language.EN, initialDark = false)
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun capturePixel(x: Int, y: Int): Int = scene.render(frame++ * 16_000_000L).use { image ->
                org.jetbrains.skia.Bitmap.makeFromImage(image).use { it.getColor(x, y) }
            }
            fun tap(x: Float, y: Float) {
                scene.sendPointerEvent(
                    PointerEventType.Press,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = true, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = true),
                    timeMillis = frame++ * 16
                )
                advance(3)
                scene.sendPointerEvent(
                    PointerEventType.Release,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = false, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = false),
                    timeMillis = frame++ * 16
                )
                advance(20)
            }
            try {
                advance(15)
                val lightBg = capturePixel(20, 20)
                // Tap Dark Mode row at top of settings list
                tap(150f, 125f)
                val darkBg = capturePixel(20, 20)
                kotlin.test.assertNotEquals(lightBg, darkBg, "Catalog background must update when dark mode toggles")
                val r = (darkBg shr 16) and 0xFF
                val g = (darkBg shr 8) and 0xFF
                val b = darkBg and 0xFF
                kotlin.test.assertTrue(r < 30 && g < 30 && b < 30, "Expected dark background, got rgb($r,$g,$b)")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun splitViewKeepsSidebarVisibleWhenPushingNav3() {
        java.awt.EventQueue.invokeAndWait {
            val scene = ImageComposeScene(1000, 800, density = Density(1f)) {
                Playground(initialLanguage = Language.EN, initialDark = false)
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun capturePixel(x: Int, y: Int): Int = scene.render(frame++ * 16_000_000L).use { image ->
                org.jetbrains.skia.Bitmap.makeFromImage(image).use { it.getColor(x, y) }
            }
            fun tap(x: Float, y: Float) {
                scene.sendPointerEvent(
                    PointerEventType.Press,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = true, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = true),
                    timeMillis = frame++ * 16
                )
                advance(3)
                scene.sendPointerEvent(
                    PointerEventType.Release,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = false, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = false),
                    timeMillis = frame++ * 16
                )
                advance(40)
            }
            try {
                advance(20)
                // Sidebar rail background in light split mode is 0xFFEEEEF3 at (40, 200)
                val sidebarBefore = capturePixel(40, 200)
                // Tap "Navigation 3" in the left sidebar
                tap(150f, 475f)
                val sidebarAfter = capturePixel(40, 200)
                assertEquals(sidebarBefore, sidebarAfter, "Left sidebar must remain pinned when opening Navigation 3 in split view")

                // Toggle Dark Mode in split view -> right detail pane background must ALSO switch to dark!
                tap(150f, 125f)
                val detailDarkBg = capturePixel(950, 20)
                val dr = (detailDarkBg shr 16) and 0xFF
                val dg = (detailDarkBg shr 8) and 0xFF
                val db = detailDarkBg and 0xFF
                kotlin.test.assertTrue(dr < 30 && dg < 30 && db < 30, "Detail pane background must turn dark in split view, got rgb($dr,$dg,$db)")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun thresholdSmoothlyReboundsBelowAndSettlesAbove() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "cover")
            val observedProgress = mutableListOf<Float>()
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(threshold = 0.50f),
                    transition = OpalusPageTransitions.Ios.Push,
                    onBackProgress = { observedProgress.add(it) },
                    entryProvider = { key ->
                        val meta = if (key == "cover") {
                            OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.FullScreenCover)
                        } else emptyMap()
                        NavEntry(key, metadata = meta) {
                            Box(Modifier.fillMaxSize().background(if (key == "cover") Color.Blue else Color.Gray))
                        }
                    }
                )
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun pointer(type: PointerEventType, x: Float, y: Float, down: Boolean) {
                scene.sendPointerEvent(
                    type,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = down),
                    timeMillis = frame++ * 16
                )
                advance(2)
            }
            try {
                advance(10)
                // 1. Drag below 50% threshold (25% of 800px = 200px), hold, and release -> must smoothly rebound and NOT pop
                pointer(PointerEventType.Press, 200f, 100f, true)
                pointer(PointerEventType.Move, 200f, 200f, true)
                pointer(PointerEventType.Move, 200f, 300f, true)
                advance(10)
                observedProgress.clear()
                pointer(PointerEventType.Release, 200f, 300f, false)
                advance(5)
                // Mid-rebound: should still be animating smoothly back toward 0f (intermediate values present)
                val reboundSamples = observedProgress.toList()
                advance(35)
                assertEquals(listOf("root", "cover"), stack.toList(), "Below-threshold drag must NOT pop")
                kotlin.test.assertTrue(
                    reboundSamples.any { it in 0.01f..0.24f },
                    "Expected smooth reverse animation samples during rebound, got $reboundSamples"
                )

                // 2. Drag above 50% threshold (claim near 130px, drag to 620px -> ~64%), hold, and release -> must smoothly settle to 1f then pop
                pointer(PointerEventType.Press, 200f, 100f, true)
                pointer(PointerEventType.Move, 200f, 130f, true)
                pointer(PointerEventType.Move, 200f, 620f, true)
                advance(10)
                observedProgress.clear()
                pointer(PointerEventType.Release, 200f, 620f, false)
                advance(4)
                // Still settling smoothly before commit
                assertEquals(listOf("root", "cover"), stack.toList(), "Should still be smoothly settling right after release")
                advance(40)
                assertEquals(listOf("root"), stack.toList(), "Above-threshold drag must pop after smooth settle")
                kotlin.test.assertTrue(
                    observedProgress.any { it in 0.70f..0.99f },
                    "Expected smooth forward settle samples before commit, got $observedProgress"
                )
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun swipeCloseVisualPositionMovesMonotonicallyWithoutBackwardHiccupNearEnd() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "cover")
            val scene = ImageComposeScene(200, 400, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(threshold = 0.35f),
                    transition = OpalusPageTransitions.Ios.Push,
                    entryProvider = { key ->
                        val meta = if (key == "cover") {
                            OpalusNav3Metadata.transition(
                                OpalusPageTransitions.Ios.FullScreenCover.copy(backgroundAlpha = 1f, foregroundAlpha = 1f)
                            )
                        } else {
                            OpalusNav3Metadata.transition(OpalusPageTransitions.Crossfade)
                        }
                        NavEntry(key, metadata = meta) {
                            Box(Modifier.fillMaxSize().background(if (key == "cover") Color.Blue else Color.White))
                        }
                    }
                )
            }
            var frame = 0L
            // Returns top Y coordinate of the Blue cover sheet (400 when completely off-screen)
            fun measureCoverTopY(): Int = scene.render(frame++ * 16_000_000L).use { image ->
                org.jetbrains.skia.Bitmap.makeFromImage(image).use { bmp ->
                    var topY = 400
                    for (y in 0 until 400) {
                        val c = bmp.getColor(100, y)
                        val b = c and 0xFF
                        val r = (c shr 16) and 0xFF
                        if (b > 200 && r < 50) {
                            topY = y
                            break
                        }
                    }
                    topY
                }
            }
            fun pointer(type: PointerEventType, x: Float, y: Float, down: Boolean) {
                scene.sendPointerEvent(
                    type,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = down),
                    timeMillis = frame * 16
                )
            }
            try {
                repeat(10) { measureCoverTopY() }
                // Drag past 35% threshold (from y=40 -> 60 -> 220 out of 400)
                pointer(PointerEventType.Press, 100f, 40f, true)
                repeat(2) { measureCoverTopY() }
                pointer(PointerEventType.Move, 100f, 60f, true)
                repeat(2) { measureCoverTopY() }
                pointer(PointerEventType.Move, 100f, 220f, true)
                repeat(4) { measureCoverTopY() }

                // Release and track EVERY SINGLE rendered frame until completely dismissed!
                pointer(PointerEventType.Release, 100f, 220f, false)
                val trajectory = List(45) { measureCoverTopY() }
                for (i in 1 until trajectory.size) {
                    kotlin.test.assertTrue(
                        trajectory[i] >= trajectory[i - 1],
                        "Cover sheet stepped backward on frame $i (${trajectory[i - 1]} -> ${trajectory[i]}): $trajectory"
                    )
                }
                assertEquals(400, trajectory.last(), "Cover sheet must finish 100% off-screen: $trajectory")
                assertEquals(listOf("root"), stack.toList())
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun zoomTransitionSupportsMultiLayerStackAndPanDismiss() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf(0, 1, 2)
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
                    transition = OpalusPageTransitions.Ios.Zoom,
                    entryProvider = { layer ->
                        NavEntry(layer, metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Zoom)) {
                            Box(Modifier.fillMaxSize().background(if (layer % 2 == 0) Color.DarkGray else Color.Blue))
                        }
                    }
                )
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun pointer(type: PointerEventType, x: Float, y: Float, down: Boolean) {
                scene.sendPointerEvent(
                    type,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = down),
                    timeMillis = frame++ * 16
                )
                advance(2)
            }
            try {
                advance(20)
                // Short downward pan below panDismissThreshold (0.905) rebounds without popping
                pointer(PointerEventType.Press, 200f, 120f, true)
                pointer(PointerEventType.Move, 200f, 150f, true)
                pointer(PointerEventType.Move, 200f, 180f, true)
                advance(10)
                pointer(PointerEventType.Release, 200f, 180f, false)
                advance(40)
                assertEquals(listOf(0, 1, 2), stack.toList(), "Small pan must rebound without dismissing Zoom layer")

                // Deep downward pan dismisses top layer only
                pointer(PointerEventType.Press, 200f, 120f, true)
                pointer(PointerEventType.Move, 200f, 150f, true)
                pointer(PointerEventType.Move, 200f, 450f, true)
                advance(10)
                pointer(PointerEventType.Release, 200f, 450f, false)
                advance(50)
                assertEquals(listOf(0, 1), stack.toList(), "Deep pan must dismiss top Zoom layer only")

                // Can stack infinite new layers on top (same or random transitions)
                stack.add(3)
                stack.add(4)
                stack.add(5)
                advance(60)
                assertEquals(listOf(0, 1, 3, 4, 5), stack.toList())
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun pushLeadingEdgeIgnoresCenterSwipeAndPopsFromEdge() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "edge")
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
                    transition = OpalusPageTransitions.Ios.PushLeadingEdge,
                    entryProvider = { key ->
                        NavEntry(key, metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.PushLeadingEdge)) {
                            Box(Modifier.fillMaxSize().background(if (key == "edge") Color.Blue else Color.Gray))
                        }
                    }
                )
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun swipe(fromX: Float, toX: Float, y: Float) {
                scene.sendPointerEvent(
                    PointerEventType.Press,
                    listOf(ComposeScenePointer(PointerId(1), Offset(fromX, y), pressed = true, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = true),
                    timeMillis = frame++ * 16
                )
                advance(2)
                scene.sendPointerEvent(
                    PointerEventType.Move,
                    listOf(ComposeScenePointer(PointerId(1), Offset((fromX + toX) / 2f, y), pressed = true, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = true),
                    timeMillis = frame++ * 16
                )
                advance(2)
                scene.sendPointerEvent(
                    PointerEventType.Move,
                    listOf(ComposeScenePointer(PointerId(1), Offset(toX, y), pressed = true, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = true),
                    timeMillis = frame++ * 16
                )
                advance(12)
                scene.sendPointerEvent(
                    PointerEventType.Release,
                    listOf(ComposeScenePointer(PointerId(1), Offset(toX, y), pressed = false, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = false),
                    timeMillis = frame++ * 16
                )
                advance(45)
            }
            try {
                advance(15)
                // Center swipe (starting at x=120 > 20dp edge strip) must NOT pop
                swipe(120f, 360f, 400f)
                assertEquals(listOf("root", "edge"), stack.toList(), "PushLeadingEdge must ignore mid-screen swipe")

                // Leading-edge swipe (starting at x=10 <= 20dp edge strip) past 53% threshold MUST pop
                swipe(10f, 340f, 400f)
                assertEquals(listOf("root"), stack.toList(), "PushLeadingEdge must pop from leading edge swipe")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun zoomScrollHandoffDismissesOnlyFromTopEdge() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "detail")
            val scrollStateRef = arrayOfNulls<androidx.compose.foundation.ScrollState>(1)
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
                    transition = OpalusPageTransitions.Ios.Zoom,
                    entryProvider = { key ->
                        NavEntry(key, metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Zoom)) {
                            if (key == "detail") {
                                val ss = rememberScrollState()
                                scrollStateRef[0] = ss
                                Column(Modifier.fillMaxSize().background(Color.White).verticalScroll(ss)) {
                                    repeat(30) {
                                        Box(Modifier.fillMaxWidth().height(80.dp))
                                    }
                                }
                            } else {
                                Box(Modifier.fillMaxSize().background(Color.Gray))
                            }
                        }
                    }
                )
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun drag(fromY: Float, toY: Float, steps: Int = 8) {
                scene.sendPointerEvent(
                    PointerEventType.Press,
                    listOf(ComposeScenePointer(PointerId(1), Offset(200f, fromY), pressed = true, type = PointerType.Touch)),
                    timeMillis = frame++ * 16,
                )
                advance(2)
                for (i in 1..steps) {
                    val y = fromY + (toY - fromY) * (i / steps.toFloat())
                    scene.sendPointerEvent(
                        PointerEventType.Move,
                        listOf(ComposeScenePointer(PointerId(1), Offset(200f, y), pressed = true, type = PointerType.Touch)),
                        timeMillis = frame++ * 16,
                    )
                    advance(2)
                }
                advance(12)
                scene.sendPointerEvent(
                    PointerEventType.Release,
                    listOf(ComposeScenePointer(PointerId(1), Offset(200f, toY), pressed = false, type = PointerType.Touch)),
                    timeMillis = frame++ * 16,
                )
                advance(55)
            }
            try {
                advance(25)
                // Scroll down first (drag upward) -> stays on detail page and increases scroll offset
                drag(fromY = 600f, toY = 200f)
                assertEquals(listOf("root", "detail"), stack.toList(), "Upward scroll must stay on detail")
                val scrolledPos = scrollStateRef[0]?.value ?: 0
                kotlin.test.assertTrue(scrolledPos > 100, "Expected list to scroll, got $scrolledPos")

                // Drag downward while scrolled -> scrolls back up instead of dismissing
                drag(fromY = 200f, toY = 450f)
                assertEquals(listOf("root", "detail"), stack.toList(), "Downward drag on scrolled list must not dismiss")

                // Scroll all the way back to top
                drag(fromY = 200f, toY = 750f)
                // Wait for settle if still on detail
                if (stack.size == 2) {
                    assertEquals(0, scrollStateRef[0]?.value ?: -1, "Expected list to be back at top")
                    // Now drag downward from top edge -> seamlessly hands off and dismisses Zoom layer!
                    drag(fromY = 120f, toY = 480f)
                }
                assertEquals(listOf("root"), stack.toList(), "Top-edge downward drag must dismiss Zoom layer")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun zoomTwoFingerPinchDismissesBelowFiftyPercentAndReboundsAbove() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "zoom")
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
                    transition = OpalusPageTransitions.Ios.Zoom,
                    entryProvider = { key ->
                        NavEntry(key, metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Zoom)) {
                            Box(Modifier.fillMaxSize().background(if (key == "zoom") Color.Blue else Color.Gray))
                        }
                    }
                )
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun sendTwo(type: PointerEventType, p1: Offset, p2: Offset, down: Boolean) {
                scene.sendPointerEvent(
                    type,
                    listOf(
                        ComposeScenePointer(PointerId(1), p1, pressed = down, type = PointerType.Touch),
                        ComposeScenePointer(PointerId(2), p2, pressed = down, type = PointerType.Touch),
                    ),
                    timeMillis = frame++ * 16,
                )
                advance(2)
            }
            fun pinch(startHalf: Float, endHalf: Float) {
                val cy = 400f
                val cx = 200f
                scene.sendPointerEvent(
                    PointerEventType.Press,
                    listOf(ComposeScenePointer(PointerId(1), Offset(cx - startHalf, cy), pressed = true, type = PointerType.Touch)),
                    timeMillis = frame++ * 16,
                )
                advance(2)
                sendTwo(PointerEventType.Press, Offset(cx - startHalf, cy), Offset(cx + startHalf, cy), true)
                for (i in 1..6) {
                    val h = startHalf + (endHalf - startHalf) * (i / 6f)
                    sendTwo(PointerEventType.Move, Offset(cx - h, cy), Offset(cx + h, cy), true)
                }
                advance(6)
                scene.sendPointerEvent(
                    PointerEventType.Release,
                    listOf(
                        ComposeScenePointer(PointerId(1), Offset(cx - endHalf, cy), pressed = false, type = PointerType.Touch),
                        ComposeScenePointer(PointerId(2), Offset(cx + endHalf, cy), pressed = true, type = PointerType.Touch),
                    ),
                    timeMillis = frame++ * 16,
                )
                advance(2)
                scene.sendPointerEvent(
                    PointerEventType.Release,
                    listOf(ComposeScenePointer(PointerId(2), Offset(cx + endHalf, cy), pressed = false, type = PointerType.Touch)),
                    timeMillis = frame++ * 16,
                )
                advance(55)
            }
            try {
                advance(25)
                // Pinch to ~75% scale -> must rebound without dismissing
                pinch(startHalf = 160f, endHalf = 120f)
                assertEquals(listOf("root", "zoom"), stack.toList(), "Pinch to ~75% must rebound")

                // Pinch below 50% scale (~35%) -> must dismiss Zoom layer
                pinch(startHalf = 160f, endHalf = 55f)
                assertEquals(listOf("root"), stack.toList(), "Pinch below 50% must dismiss Zoom layer")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun iosPushAnywhereRespectsTwentySevenDpDeadZoneAndFortyTwoPercentThreshold() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "page")
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
                    transition = OpalusPageTransitions.Ios.Push,
                    entryProvider = { key ->
                        NavEntry(key, metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Push)) {
                            Box(Modifier.fillMaxSize().background(if (key == "page") Color.Blue else Color.Gray))
                        }
                    }
                )
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun drag(fromX: Float, toX: Float) {
                scene.sendPointerEvent(
                    PointerEventType.Press,
                    listOf(ComposeScenePointer(PointerId(1), Offset(fromX, 400f), pressed = true, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = true),
                    timeMillis = frame++ * 16,
                )
                advance(2)
                for (i in 1..6) {
                    val x = fromX + (toX - fromX) * (i / 6f)
                    scene.sendPointerEvent(
                        PointerEventType.Move,
                        listOf(ComposeScenePointer(PointerId(1), Offset(x, 400f), pressed = true, type = PointerType.Mouse)),
                        buttons = PointerButtons(isPrimaryPressed = true),
                        timeMillis = frame++ * 16,
                    )
                    advance(2)
                }
                advance(12)
                scene.sendPointerEvent(
                    PointerEventType.Release,
                    listOf(ComposeScenePointer(PointerId(1), Offset(toX, 400f), pressed = false, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = false),
                    timeMillis = frame++ * 16,
                )
                advance(50)
            }
            try {
                advance(25)
                // Anywhere drag of 180px: effective = (180 - 27) / 373 ≈ 0.410 < 0.42 -> must NOT pop
                drag(fromX = 100f, toX = 280f)
                assertEquals(listOf("root", "page"), stack.toList(), "41% effective travel from anywhere must rebound")

                // Anywhere drag of 220px: effective = (220 - 27) / 373 ≈ 0.517 >= 0.42 -> MUST pop
                drag(fromX = 100f, toX = 320f)
                assertEquals(listOf("root"), stack.toList(), "52% effective travel from anywhere must pop")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun bottomPushSupportsBothDownwardAndHorizontalSwipeDismiss() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "b1", "b2")
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
                    transition = OpalusPageTransitions.VerticalDepthPush,
                    entryProvider = { key ->
                        NavEntry(key, metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.VerticalDepthPush)) {
                            Box(Modifier.fillMaxSize().background(if (key == "root") Color.Gray else Color.Blue))
                        }
                    }
                )
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun swipe(from: Offset, to: Offset) {
                scene.sendPointerEvent(
                    PointerEventType.Press,
                    listOf(ComposeScenePointer(PointerId(1), from, pressed = true, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = true),
                    timeMillis = frame++ * 16,
                )
                advance(2)
                for (i in 1..6) {
                    val p = Offset(
                        from.x + (to.x - from.x) * (i / 6f),
                        from.y + (to.y - from.y) * (i / 6f),
                    )
                    scene.sendPointerEvent(
                        PointerEventType.Move,
                        listOf(ComposeScenePointer(PointerId(1), p, pressed = true, type = PointerType.Mouse)),
                        buttons = PointerButtons(isPrimaryPressed = true),
                        timeMillis = frame++ * 16,
                    )
                    advance(2)
                }
                advance(10)
                scene.sendPointerEvent(
                    PointerEventType.Release,
                    listOf(ComposeScenePointer(PointerId(1), to, pressed = false, type = PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = false),
                    timeMillis = frame++ * 16,
                )
                advance(50)
            }
            try {
                advance(25)
                // Downward swipe dismisses b2
                swipe(Offset(200f, 100f), Offset(200f, 520f))
                assertEquals(listOf("root", "b1"), stack.toList(), "BottomPush must dismiss on downward swipe")
                // Horizontal right swipe dismisses b1
                swipe(Offset(60f, 400f), Offset(340f, 400f))
                assertEquals(listOf("root"), stack.toList(), "BottomPush must dismiss on horizontal right swipe")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun allDesktopExpressiveAndMaterialTransitionsPushAndPopCleanly() {
        java.awt.EventQueue.invokeAndWait {
            val presets = listOf(
                OpalusPageTransitions.VerticalFadeThrough,
                OpalusPageTransitions.HorizontalDepthPush,
                OpalusPageTransitions.VerticalDepthPush,
                OpalusPageTransitions.BlurCrossfade,
                OpalusPageTransitions.CardExpansion,
                OpalusPageTransitions.Material3.ContainerTransform,
                OpalusPageTransitions.Material3.SharedAxisX,
                OpalusPageTransitions.Material3.SharedAxisY,
                OpalusPageTransitions.Material3.SharedAxisZ,
                OpalusPageTransitions.Material3.FadeThrough,
                OpalusPageTransitions.Material3.Fade,
            )
            val stack = mutableStateListOf(0)
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
                    transition = OpalusPageTransitions.Ios.Push,
                    entryProvider = { idx ->
                        val t = presets[(idx - 1).coerceIn(0, presets.lastIndex)]
                        NavEntry(idx, metadata = if (idx == 0) emptyMap() else OpalusNav3Metadata.transition(t)) {
                            Box(Modifier.fillMaxSize().background(if (idx % 2 == 0) Color.DarkGray else Color.Cyan))
                        }
                    }
                )
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            try {
                advance(10)
                for (i in 1..presets.size) {
                    stack.add(i)
                    advance(35)
                }
                assertEquals(presets.size + 1, stack.size)
                while (stack.size > 1) {
                    stack.removeAt(stack.lastIndex)
                    advance(35)
                }
                assertEquals(listOf(0), stack.toList())
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun depthPushDoesNotStallWhenHostRecomposesMidFlight() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root")
            val tick = androidx.compose.runtime.mutableIntStateOf(0)
            val scene = ImageComposeScene(200, 400, density = Density(1f)) {
                val forceRecompose = tick.intValue
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
                    transition = OpalusPageTransitions.HorizontalDepthPush,
                    entryProvider = { key ->
                        NavEntry(key, metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.HorizontalDepthPush)) {
                            Box(
                                Modifier.fillMaxSize().background(
                                    if (key == "depth") Color.Blue else Color.Red
                                )
                            )
                        }
                    }
                )
                if (forceRecompose < 0) Unit
            }
            var frame = 0L
            fun captureCenter(): Int = scene.render(frame++ * 16_000_000L).use { img ->
                org.jetbrains.skia.Bitmap.makeFromImage(img).use { it.getColor(100, 200) }
            }
            try {
                repeat(10) { captureCenter() }
                // Push DepthPush layer and force multiple host recompositions mid-flight!
                stack.add("depth")
                repeat(4) { captureCenter() }
                tick.intValue++
                repeat(4) { captureCenter() }
                tick.intValue++
                repeat(40) { captureCenter() }
                // Must have fully settled to the Blue DepthPush page (not stalled halfway showing Red/dim)
                val finalColor = captureCenter()
                val b = finalColor and 0xFF
                val r = (finalColor shr 16) and 0xFF
                kotlin.test.assertTrue(b > 220 && r < 20, "DepthPush stalled mid-flight! Expected pure Blue, got rgb($r, ${(finalColor shr 8) and 0xFF}, $b)")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun gestureEventsEmitThresholdCrossingsAndSupportCancellation() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "detail")
            val events = mutableListOf<String>()
            var vetoNextCommit = true
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(
                        threshold = 0.35f,
                        onGestureEvent = { ev ->
                            when (ev) {
                                is io.github.opalusui.opalus.ui.navigation.OpalusBackGestureEvent.Started -> events.add("started")
                                is io.github.opalusui.opalus.ui.navigation.OpalusBackGestureEvent.ThresholdReached -> events.add("reached")
                                is io.github.opalusui.opalus.ui.navigation.OpalusBackGestureEvent.ThresholdRetreated -> events.add("retreated")
                                is io.github.opalusui.opalus.ui.navigation.OpalusBackGestureEvent.WillCommit -> {
                                    events.add("willCommit")
                                    if (vetoNextCommit) ev.cancel()
                                }
                                is io.github.opalusui.opalus.ui.navigation.OpalusBackGestureEvent.WillCancel -> events.add("willCancel")
                            }
                        },
                    ),
                    transition = OpalusPageTransitions.HorizontalDepthPush,
                    entryProvider = { key ->
                        NavEntry(key, metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.HorizontalDepthPush)) {
                            Box(Modifier.fillMaxSize().background(if (key == "detail") Color.Blue else Color.Red))
                        }
                    }
                )
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun pointer(type: PointerEventType, x: Float, y: Float, down: Boolean) {
                scene.sendPointerEvent(
                    eventType = type,
                    pointers = listOf(ComposeScenePointer(PointerId(1L), Offset(x, y), pressed = down, type = PointerType.Touch)),
                    buttons = PointerButtons(isPrimaryPressed = down),
                    timeMillis = frame * 16L,
                )
                advance(1)
            }
            try {
                advance(10)
                // Drag past 35% threshold -> retreat below 35% -> cross past 35% again -> release (vetoed!)
                pointer(PointerEventType.Press, 20f, 400f, true)
                pointer(PointerEventType.Move, 60f, 400f, true)
                pointer(PointerEventType.Move, 220f, 400f, true) // > 35% -> ThresholdReached
                pointer(PointerEventType.Move, 90f, 400f, true)  // < 35% -> ThresholdRetreated
                pointer(PointerEventType.Move, 240f, 400f, true) // > 35% -> ThresholdReached
                pointer(PointerEventType.Release, 240f, 400f, false) // WillCommit -> vetoed by ev.cancel()!
                advance(40)

                assertEquals(listOf("started", "reached", "retreated", "reached", "willCommit"), events)
                // Must NOT have popped because WillCommit called ev.cancel()!
                assertEquals(listOf("root", "detail"), stack.toList())
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun handleOnlyRegionAndNestedExclusionWorkCorrectly() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "detail")
            val handleOnlyTransition = OpalusPageTransitions.Ios.FullScreenCover.copy(
                backGestureRegion = BackGestureRegion.HandleOnly,
            )
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
                    transition = handleOnlyTransition,
                    entryProvider = { key ->
                        NavEntry(key, metadata = OpalusNav3Metadata.transition(handleOnlyTransition)) {
                            Column(Modifier.fillMaxSize().background(if (key == "detail") Color.Blue else Color.Gray)) {
                                // Top 120dp is a swipeBackHandle, with a 100dp excluded button on its left
                                Box(Modifier.fillMaxWidth().height(120.dp).swipeBackHandle()) {
                                    Box(Modifier.height(100.dp).fillMaxWidth(0.35f).excludeSwipeBack())
                                }
                                // Rest of screen is NOT a handle
                                Box(Modifier.fillMaxSize())
                            }
                        }
                    }
                )
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun pointer(type: PointerEventType, x: Float, y: Float, down: Boolean) {
                scene.sendPointerEvent(
                    type,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Touch)),
                    buttons = PointerButtons(isPrimaryPressed = down),
                    timeMillis = frame++ * 16
                )
                advance(3)
            }
            fun swipeDown(x: Float, startY: Float, endY: Float) {
                pointer(PointerEventType.Press, x, startY, true)
                var cur = startY
                while (cur < endY) {
                    cur = (cur + 40f).coerceAtMost(endY)
                    pointer(PointerEventType.Move, x, cur, true)
                }
                advance(8)
                pointer(PointerEventType.Release, x, endY, false)
                advance(40)
            }
            try {
                advance(15)
                // Dragging outside the handle (y=300) must NOT dismiss under HandleOnly
                swipeDown(200f, 300f, 700f)
                assertEquals(listOf("root", "detail"), stack.toList(), "HandleOnly blocks drag outside handle")

                // Dragging inside the excluded child inside the handle (x=40, y=50) must NOT dismiss
                swipeDown(40f, 50f, 550f)
                assertEquals(listOf("root", "detail"), stack.toList(), "excludeSwipeBack inside handle still wins")

                // Dragging inside the handle (x=250, y=50) MUST dismiss
                swipeDown(250f, 50f, 550f)
                assertEquals(listOf("root"), stack.toList(), "Dragging inside swipeBackHandle dismisses")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun canStartGestureCallbackGatesByCoordinateAndDirection() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "detail")
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize().opalusSwipeBack(
                        canStartGesture = { offset, size, dir, _ ->
                            dir == SwipeDirection.Down && offset.y < size.height * 0.5f
                        },
                    ),
                    transition = OpalusPageTransitions.Ios.FullScreenCover,
                    entryProvider = { key ->
                        NavEntry(key, metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.FullScreenCover)) {
                            Box(Modifier.fillMaxSize().background(if (key == "detail") Color.Blue else Color.Gray))
                        }
                    }
                )
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun pointer(type: PointerEventType, x: Float, y: Float, down: Boolean) {
                scene.sendPointerEvent(
                    type,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Touch)),
                    buttons = PointerButtons(isPrimaryPressed = down),
                    timeMillis = frame++ * 16
                )
                advance(3)
            }
            fun swipeDown(startY: Float, endY: Float) {
                pointer(PointerEventType.Press, 200f, startY, true)
                var cur = startY
                while (cur < endY) {
                    cur = (cur + 40f).coerceAtMost(endY)
                    pointer(PointerEventType.Move, 200f, cur, true)
                }
                advance(8)
                pointer(PointerEventType.Release, 200f, endY, false)
                advance(40)
            }
            try {
                advance(15)
                // Lower half (y=450) rejected by canStartGesture
                swipeDown(450f, 780f)
                assertEquals(listOf("root", "detail"), stack.toList(), "canStartGesture blocks lower half")
                // Upper half (y=120) accepted
                swipeDown(120f, 620f)
                assertEquals(listOf("root"), stack.toList(), "canStartGesture allows upper half")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun scrollHandoffModesControlScrollableListDismiss() {
        fun runScenario(policy: OpalusScrollHandoff, preScrollDown: Boolean): List<String> {
            var result: List<String> = emptyList()
            java.awt.EventQueue.invokeAndWait {
                val stack = mutableStateListOf("root", "cover")
                val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                    OpalusNavDisplay(
                        backStack = stack,
                        onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                        modifier = Modifier.fillMaxSize().opalusSwipeBack(),
                        transition = OpalusPageTransitions.Ios.FullScreenCover,
                        entryProvider = { key ->
                            NavEntry(key, metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.FullScreenCover)) {
                                val scroll = rememberScrollState()
                                Column(
                                    Modifier
                                        .fillMaxSize()
                                        .background(if (key == "cover") Color.Blue else Color.Gray)
                                        .opalusScrollHandoff(policy)
                                        .verticalScroll(scroll)
                                ) {
                                    repeat(30) {
                                        Box(Modifier.fillMaxWidth().height(80.dp))
                                    }
                                }
                            }
                        }
                    )
                }
                var frame = 0L
                fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
                fun pointer(type: PointerEventType, x: Float, y: Float, down: Boolean) {
                    scene.sendPointerEvent(
                        type,
                        listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Touch)),
                        buttons = PointerButtons(isPrimaryPressed = down),
                        timeMillis = frame++ * 16
                    )
                    advance(2)
                }
                fun dragVertical(startY: Float, endY: Float) {
                    pointer(PointerEventType.Press, 200f, startY, true)
                    val step = if (endY > startY) 30f else -30f
                    var cur = startY
                    while ((step > 0 && cur < endY) || (step < 0 && cur > endY)) {
                        cur = if (step > 0) (cur + step).coerceAtMost(endY) else (cur + step).coerceAtLeast(endY)
                        pointer(PointerEventType.Move, 200f, cur, true)
                    }
                    advance(6)
                    pointer(PointerEventType.Release, 200f, endY, false)
                    advance(40)
                }
                try {
                    advance(15)
                    if (preScrollDown) {
                        // Scroll list down by ~120px first so it is NOT at top
                        dragVertical(500f, 350f)
                        assertEquals(listOf("root", "cover"), stack.toList())
                    }
                    // Now drag down by 550px in one continuous gesture
                    dragVertical(120f, 670f)
                    result = stack.toList()
                } finally {
                    scene.close()
                }
            }
            return result
        }

        // 1. Disabled: even at top of list, dragging down must NOT dismiss
        assertEquals(listOf("root", "cover"), runScenario(OpalusScrollHandoff.Disabled, preScrollDown = false), "Disabled blocks dismiss from list")
        // 2. AtRestOnly: at top -> dismisses; pre-scrolled down -> hitting top mid-gesture does NOT dismiss
        assertEquals(listOf("root"), runScenario(OpalusScrollHandoff.AtRestOnly, preScrollDown = false), "AtRestOnly dismisses when starting at top")
        assertEquals(listOf("root", "cover"), runScenario(OpalusScrollHandoff.AtRestOnly, preScrollDown = true), "AtRestOnly does not dismiss mid-scroll")
        // 3. Continuous: pre-scrolled down -> hitting top mid-gesture seamlessly hands off and dismisses
        assertEquals(listOf("root"), runScenario(OpalusScrollHandoff.Continuous, preScrollDown = true), "Continuous seamlessly hands off past top")
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun backtestContinuousReverseHandbackAndVisualFrame() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "cover")
            var scrollStateRef: androidx.compose.foundation.ScrollState? = null
            var latestProgress = 0f
            var peakProgress = 0f

            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavStack(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize(),
                    transition = OpalusPageTransitions.Ios.FullScreenCover,
                    scrollHandoff = OpalusScrollHandoff.Continuous,
                    onBackProgress = { p ->
                        latestProgress = p
                        if (p > peakProgress) peakProgress = p
                    },
                    entryMetadata = { OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.FullScreenCover) },
                ) { key ->
                    if (key == "root") {
                        Box(Modifier.fillMaxSize().background(Color.Red))
                    } else {
                        val scroll = rememberScrollState()
                        scrollStateRef = scroll
                        Column(
                            Modifier
                                .fillMaxSize()
                                .background(Color.Blue)
                                .verticalScroll(scroll)
                        ) {
                            repeat(30) {
                                Box(Modifier.fillMaxWidth().height(80.dp))
                            }
                        }
                    }
                }
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun topPixelRgb(): Int = scene.render(frame++ * 16_000_000L).use { img ->
                org.jetbrains.skia.Bitmap.makeFromImage(img).use { it.getColor(200, 20) and 0xffffff }
            }
            fun pointer(type: PointerEventType, x: Float, y: Float, down: Boolean) {
                scene.sendPointerEvent(
                    type,
                    listOf(ComposeScenePointer(PointerId(1), Offset(x, y), pressed = down, type = PointerType.Touch)),
                    buttons = PointerButtons(isPrimaryPressed = down),
                    timeMillis = frame++ * 16
                )
                advance(2)
            }
            try {
                advance(15)
                assertEquals(0x0000ff, topPixelRgb(), "Cover should initially be Blue at top")

                // Step 1: Scroll list down by ~120px
                pointer(PointerEventType.Press, 200f, 500f, true)
                var y = 500f
                while (y > 350f) { y -= 25f; pointer(PointerEventType.Move, 200f, y, true) }
                pointer(PointerEventType.Release, 200f, y, false)
                advance(10)
                assertTrue((scrollStateRef?.value ?: 0) > 50, "List should be scrolled down: ${scrollStateRef?.value}")

                // Step 2: ONE UNBROKEN GESTURE: drag down past top -> enter transition -> reverse up -> hand back to list!
                peakProgress = 0f
                pointer(PointerEventType.Press, 200f, 150f, true)
                var cur = 150f
                while (cur < 520f) { cur += 25f; pointer(PointerEventType.Move, 200f, cur, true) }
                assertTrue(peakProgress > 0.15f, "Continuous mode should enter transition mid-scroll, peak=$peakProgress")
                assertEquals(0, scrollStateRef?.value, "List must be at top during transition")
                // Visual pixel verification: top of screen should now reveal Red (root) behind moving Blue cover!
                val midRgb = topPixelRgb()
                val r = (midRgb shr 16) and 0xff
                val b = midRgb and 0xff
                assertTrue(r > 200 && r > b + 50, "Top pixel should reveal Red root (with scrim) while cover is dragged down, got 0x${midRgb.toString(16)}")

                // Now push finger back UP without lifting!
                while (cur > 160f) { cur -= 25f; pointer(PointerEventType.Move, 200f, cur, true) }
                assertEquals(0f, latestProgress, "Reversing past 0 should reset transition progress to 0")
                assertTrue((scrollStateRef?.value ?: 0) > 40, "List should smoothly resume scrolling down on reverse! scroll=${scrollStateRef?.value}")

                pointer(PointerEventType.Release, 200f, cur, false)
                advance(20)
                assertEquals(listOf("root", "cover"), stack.toList(), "Reversed gesture must NOT pop")
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun backtestDirectionalExclusionAndHandleWithDisabledList() {
        java.awt.EventQueue.invokeAndWait {
            // Part A: Directional excludeSwipeBack on Ios.Zoom
            val zoomStack = mutableStateListOf("root", "zoom")
            var zoomPeak = 0f
            val zoomScene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavStack(
                    backStack = zoomStack,
                    onBack = { if (zoomStack.size > 1) zoomStack.removeAt(zoomStack.lastIndex) },
                    modifier = Modifier.fillMaxSize(),
                    transition = OpalusPageTransitions.Ios.Zoom,
                    onBackProgress = { if (it > zoomPeak) zoomPeak = it },
                    entryMetadata = { OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Zoom) },
                ) { key ->
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(if (key == "zoom") Color.Blue else Color.Gray)
                            .excludeSwipeBack(directions = setOf(SwipeDirection.Right))
                    )
                }
            }
            var frame = 0L
            fun advance(s: ImageComposeScene, n: Int) = repeat(n) { s.render(frame++ * 16_000_000L).close() }
            fun drag(s: ImageComposeScene, from: Offset, to: Offset) {
                fun pt(t: PointerEventType, p: Offset, d: Boolean) {
                    s.sendPointerEvent(
                        t,
                        listOf(ComposeScenePointer(PointerId(1), p, pressed = d, type = PointerType.Touch)),
                        buttons = PointerButtons(isPrimaryPressed = d),
                        timeMillis = frame++ * 16
                    )
                    advance(s, 2)
                }
                pt(PointerEventType.Press, from, true)
                for (i in 1..12) {
                    val f = i / 12f
                    pt(PointerEventType.Move, Offset(from.x + (to.x - from.x) * f, from.y + (to.y - from.y) * f), true)
                }
                advance(s, 5)
                pt(PointerEventType.Release, to, false)
                advance(s, 40)
            }
            try {
                advance(zoomScene, 15)
                // Horizontal right swipe must be blocked by directional exclusion
                drag(zoomScene, Offset(40f, 300f), Offset(340f, 300f))
                assertEquals(listOf("root", "zoom"), zoomStack.toList(), "Directional excludeSwipeBack(Right) must block horizontal swipe")
                assertEquals(0f, zoomPeak, "Horizontal swipe should not even start")

                // Vertical downward pan on the SAME composable MUST succeed
                drag(zoomScene, Offset(200f, 120f), Offset(200f, 620f))
                assertEquals(listOf("root"), zoomStack.toList(), "Vertical pan must still dismiss when only Right is excluded")
            } finally {
                zoomScene.close()
            }

            // Part B: OpalusNavStack with HandleOnly + Disabled list + nested excludeSwipeBack
            val sheetStack = mutableStateListOf("root", "sheet")
            val sheetScene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavStack(
                    backStack = sheetStack,
                    onBack = { if (sheetStack.size > 1) sheetStack.removeAt(sheetStack.lastIndex) },
                    modifier = Modifier.fillMaxSize(),
                    transition = OpalusPageTransitions.Ios.FullScreenCover,
                    backGestureRegion = BackGestureRegion.HandleOnly,
                    scrollHandoff = OpalusScrollHandoff.Disabled,
                    entryMetadata = { OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.FullScreenCover) },
                ) { key ->
                    Column(Modifier.fillMaxSize().background(if (key == "sheet") Color.Cyan else Color.Gray)) {
                        Box(Modifier.fillMaxWidth().height(100.dp).swipeBackHandle()) {
                            Box(Modifier.fillMaxWidth(0.3f).height(100.dp).excludeSwipeBack())
                        }
                        val scroll = rememberScrollState()
                        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                            repeat(20) { Box(Modifier.fillMaxWidth().height(80.dp)) }
                        }
                    }
                }
            }
            try {
                advance(sheetScene, 15)
                // Drag on list at top -> blocked
                drag(sheetScene, Offset(200f, 200f), Offset(200f, 700f))
                assertEquals(listOf("root", "sheet"), sheetStack.toList(), "List at top must not dismiss under Disabled + HandleOnly")
                // Drag on excluded button in handle -> blocked
                drag(sheetScene, Offset(40f, 50f), Offset(40f, 550f))
                assertEquals(listOf("root", "sheet"), sheetStack.toList(), "Excluded area in handle must not dismiss")
                // Drag on handle -> dismisses!
                drag(sheetScene, Offset(250f, 50f), Offset(250f, 550f))
                assertEquals(listOf("root"), sheetStack.toList(), "Handle drag must dismiss")
            } finally {
                sheetScene.close()
            }
        }
    }


    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun zoomVerticalScrollTouchTracksHorizontalFingerOffset2D() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "zoom")
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavStack(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize(),
                    transition = OpalusPageTransitions.Ios.Zoom,
                    entryMetadata = { OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Zoom) },
                ) { key ->
                    if (key == "root") {
                        Box(Modifier.fillMaxSize().background(Color.Red))
                    } else {
                        val scroll = rememberScrollState()
                        Column(Modifier.fillMaxSize().background(Color.Blue).verticalScroll(scroll)) {
                            repeat(30) { Box(Modifier.fillMaxWidth().height(80.dp)) }
                        }
                    }
                }
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun blueCenterX(): Float = scene.render(frame++ * 16_000_000L).use { img ->
                org.jetbrains.skia.Bitmap.makeFromImage(img).use { bmp ->
                    var minX = 400
                    var maxX = -1
                    for (y in 0 until 800 step 4) {
                        for (x in 0 until 400 step 4) {
                            val c = bmp.getColor(x, y) and 0xffffff
                            if ((c and 0xff) > 200 && ((c shr 16) and 0xff) < 50) {
                                if (x < minX) minX = x
                                if (x > maxX) maxX = x
                            }
                        }
                    }
                    assertTrue(maxX > minX, "Expected visible blue Zoom card")
                    (minX + maxX) / 2f
                }
            }
            fun touch(type: PointerEventType, pointers: List<ComposeScenePointer>) {
                val anyPressed = pointers.any { it.pressed }
                scene.sendPointerEvent(
                    type,
                    pointers,
                    buttons = PointerButtons(isPrimaryPressed = anyPressed),
                    timeMillis = frame++ * 16,
                )
                advance(2)
            }
            try {
                advance(15)
                // Part A: Straight down past touchSlop (verticalScroll claims drag -> nestedScrollConn),
                // then drag right and then left. The Zoom card must track 2D horizontally in both directions.
                touch(PointerEventType.Press, listOf(ComposeScenePointer(PointerId(1), Offset(200f, 150f), true, PointerType.Touch)))
                for (i in 1..4) {
                    touch(PointerEventType.Move, listOf(ComposeScenePointer(PointerId(1), Offset(200f, 150f + i * 20f), true, PointerType.Touch)))
                }
                for (i in 1..10) {
                    touch(PointerEventType.Move, listOf(ComposeScenePointer(PointerId(1), Offset(200f + i * 14f, 230f + i * 4f), true, PointerType.Touch)))
                }
                advance(8)
                val rightCenterX = blueCenterX()
                assertTrue(rightCenterX > 225f, "Expected Zoom card to track right during verticalScroll touch pan, got centerX=$rightCenterX")

                for (i in 1..14) {
                    val x = 340f - i * 20f
                    touch(PointerEventType.Move, listOf(ComposeScenePointer(PointerId(1), Offset(x, 270f), true, PointerType.Touch)))
                }
                advance(8)
                val leftCenterX = blueCenterX()
                assertTrue(leftCenterX < 175f, "Expected Zoom card to track left during verticalScroll touch pan, got centerX=$leftCenterX")

                // Release cleanly back to origin so stack stays on "zoom" for Part B
                for (i in 1..6) {
                    val y = 270f - i * 20f
                    touch(PointerEventType.Move, listOf(ComposeScenePointer(PointerId(1), Offset(200f, y), true, PointerType.Touch)))
                }
                touch(PointerEventType.Release, listOf(ComposeScenePointer(PointerId(1), Offset(200f, 150f), false, PointerType.Touch)))
                advance(30)
                assertEquals(listOf("root", "zoom"), stack.toList())

                // Part B: Upward Zoom dismissal (SwipeDirection.Up) inside a short verticalScroll
                // (already at bottom) must also track 2D horizontally via nestedScrollConn.
                val upStack = mutableStateListOf("root", "zoomUp")
                val upTr = OpalusPageTransitions.Ios.Zoom.copy(direction = SwipeDirection.Up)
                val upScene = ImageComposeScene(400, 800, density = Density(1f)) {
                    OpalusNavStack(
                        backStack = upStack,
                        onBack = { if (upStack.size > 1) upStack.removeAt(upStack.lastIndex) },
                        modifier = Modifier.fillMaxSize(),
                        transition = upTr,
                        entryMetadata = { OpalusNav3Metadata.transition(upTr) },
                    ) { key ->
                        if (key == "root") {
                            Box(Modifier.fillMaxSize().background(Color.Red))
                        } else {
                            val scroll = rememberScrollState()
                            Column(Modifier.fillMaxSize().background(Color.Blue).verticalScroll(scroll)) {
                                Box(Modifier.fillMaxWidth().height(400.dp))
                            }
                        }
                    }
                }
                var upFrame = 0L
                fun upAdvance(n: Int) = repeat(n) { upScene.render(upFrame++ * 16_000_000L).close() }
                fun upTouch(type: PointerEventType, p: Offset, down: Boolean) {
                    upScene.sendPointerEvent(
                        type,
                        listOf(ComposeScenePointer(PointerId(2), p, down, PointerType.Touch)),
                        buttons = PointerButtons(isPrimaryPressed = down),
                        timeMillis = upFrame++ * 16,
                    )
                    upAdvance(2)
                }
                try {
                    upAdvance(15)
                    upTouch(PointerEventType.Press, Offset(200f, 620f), true)
                    for (i in 1..4) upTouch(PointerEventType.Move, Offset(200f, 620f - i * 20f), true)
                    for (i in 1..10) upTouch(PointerEventType.Move, Offset(200f + i * 14f, 540f - i * 4f), true)
                    upAdvance(8)
                    val upRightCenterX = upScene.render(upFrame++ * 16_000_000L).use { img ->
                        org.jetbrains.skia.Bitmap.makeFromImage(img).use { bmp ->
                            var minX = 400
                            var maxX = -1
                            for (y in 0 until 800 step 4) {
                                for (x in 0 until 400 step 4) {
                                    val c = bmp.getColor(x, y) and 0xffffff
                                    if ((c and 0xff) > 200 && ((c shr 16) and 0xff) < 50) {
                                        if (x < minX) minX = x
                                        if (x > maxX) maxX = x
                                    }
                                }
                            }
                            (minX + maxX) / 2f
                        }
                    }
                    assertTrue(upRightCenterX > 225f, "Upward Zoom touch pan inside verticalScroll must track 2D horizontally, got centerX=$upRightCenterX")
                    upTouch(PointerEventType.Release, Offset(340f, 500f), false)
                    upAdvance(25)
                } finally {
                    upScene.close()
                }
                advance(30)
            } finally {
                scene.close()
            }
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun genericVerticalScrollHandoffTracksHostSpaceDeltaAccurately() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root", "cover")
            var peakProgress = 0f
            val scene = ImageComposeScene(400, 800, density = Density(1f)) {
                OpalusNavStack(
                    backStack = stack,
                    onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
                    modifier = Modifier.fillMaxSize(),
                    transition = OpalusPageTransitions.Ios.FullScreenCover,
                    onBackProgress = { if (it > peakProgress) peakProgress = it },
                    entryMetadata = { OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.FullScreenCover) },
                ) { key ->
                    if (key == "root") {
                        Box(Modifier.fillMaxSize().background(Color.Red))
                    } else {
                        val scroll = rememberScrollState()
                        Column(Modifier.fillMaxSize().background(Color.Green).verticalScroll(scroll)) {
                            repeat(30) { Box(Modifier.fillMaxWidth().height(80.dp)) }
                        }
                    }
                }
            }
            var frame = 0L
            fun advance(n: Int) = repeat(n) { scene.render(frame++ * 16_000_000L).close() }
            fun touch(type: PointerEventType, p: Offset, down: Boolean) {
                scene.sendPointerEvent(
                    type,
                    listOf(ComposeScenePointer(PointerId(1), p, down, PointerType.Touch)),
                    buttons = PointerButtons(isPrimaryPressed = down),
                    timeMillis = frame++ * 16,
                )
                advance(2)
            }
            try {
                advance(15)
                // Drag down 320px inside verticalScroll on FullScreenCover (host height = 800px)
                touch(PointerEventType.Press, Offset(200f, 120f), true)
                for (i in 1..16) {
                    touch(PointerEventType.Move, Offset(200f, 120f + i * 20f), true)
                }
                assertTrue(
                    peakProgress in 0.30f..0.46f,
                    "Expected 1:1 host-space progress (~0.35-0.40) for 320px drag on 800px host, got $peakProgress",
                )
                // Reverse back to 0 and release -> must cancel and keep cover page
                for (i in 1..16) {
                    touch(PointerEventType.Move, Offset(200f, 440f - i * 20f), true)
                }
                touch(PointerEventType.Release, Offset(200f, 120f), false)
                advance(30)
                assertEquals(listOf("root", "cover"), stack.toList(), "Reversed vertical handoff should cancel dismissal")
            } finally {
                scene.close()
            }
        }
    }

}
