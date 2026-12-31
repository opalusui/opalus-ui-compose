package io.github.opalusui.playground

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.scene.ComposeScenePointer
import androidx.compose.ui.unit.Density
import androidx.navigation3.runtime.NavEntry
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.navigation.opalusSwipeBack
import org.jetbrains.skia.Bitmap
import kotlin.test.*

@OptIn(ExperimentalComposeUiApi::class, InternalComposeUiApi::class)
class TransitionSurfaceTest {
    @Test fun hostedPopover() = exercise(60, 42)
    @Test fun hostedAlert() = exercise(180, 42)
    @Test fun hostedSheet() = exercise(300, 42)
    @Test fun inlinePopover() = exercise(60, 108)
    @Test fun inlineAlert() = exercise(180, 108)
    @Test fun inlineSheet() = exercise(300, 108)

    private fun exercise(x: Int, y: Int) = java.awt.EventQueue.invokeAndWait {
        val stack = mutableStateListOf(0)
        var clicks = 0
        val scene = ImageComposeScene(360, 720, density = Density(1f)) {
            LiquidTheme(isDark = false) {
                OpalusNavDisplay(stack, { stack.removeAt(1) }, Modifier.fillMaxSize().opalusSwipeBack(),
                    transition = OpalusPageTransitions.Ios.Push) { id ->
                    NavEntry(id) {
                        if (id == 1) TransitionSurfaces(Language.EN) { panel ->
                            Column(Modifier.fillMaxSize().background(Color.White)) {
                                panel()
                                Box(Modifier.fillMaxSize().clickable { clicks++ })
                            }
                        } else Box(Modifier.fillMaxSize().background(Color.Blue))
                    }
                }
            }
        }
        var frame = 0L
        fun draw() = scene.render(frame++ * 16_000_000L)
        fun advance(n: Int) = repeat(n) { draw().close() }
        fun pixels() = draw().use { image -> Bitmap.makeFromImage(image).use { bitmap ->
            ((if (x == 60 && y == 42) 76 else 145)..705 step 5).flatMap { row -> (5..355 step 10).map { col -> bitmap.getColor(col,row) } }
        } }
        fun tap(a: Int, b: Int) {
            for (pressed in listOf(true,false)) {
                scene.sendPointerEvent(if (pressed) PointerEventType.Press else PointerEventType.Release,
                    listOf(ComposeScenePointer(PointerId(1), Offset(a.toFloat(), b.toFloat()), pressed, PointerType.Mouse)),
                    buttons = PointerButtons(isPrimaryPressed = pressed), timeMillis = frame * 16)
                advance(3)
            }
        }
        try {
            advance(5); stack.add(1); advance(45)
            val before = pixels()
            tap(x,y); advance(35)
            val opened = pixels()
            assertTrue(before.indices.count { opened[it] != before[it] } > 15, "overlay did not appear")
            tap(340, 230); Thread.sleep(420); advance(40)
            assertEquals(0, clicks, "tap escaped overlay")
            tap(340, 230)
            assertEquals(1, clicks, "page did not regain input")
            stack.removeAt(1); advance(45)
            assertEquals(Color.Blue.value, Color(pixels().first()).value)
        } finally { scene.close() }
    }
}
