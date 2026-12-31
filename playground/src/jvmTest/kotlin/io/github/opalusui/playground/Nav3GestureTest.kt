package io.github.opalusui.playground

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.navigation3.runtime.NavEntry
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNav3Metadata
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.adapter.nav3.opalusSwipeBack
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import kotlin.test.Test
import kotlin.test.assertEquals

class Nav3GestureTest {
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
                    transition = OpalusPageTransitions.Push,
                    entryProvider = { key ->
                        val meta = if (key == "cover") {
                            OpalusNav3Metadata.transition(OpalusPageTransitions.Cover)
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
}
