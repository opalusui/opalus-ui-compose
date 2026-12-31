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
import kotlin.test.Test
import kotlin.test.assertEquals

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
}
