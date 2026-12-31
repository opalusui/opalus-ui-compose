package io.github.opalusui.playground

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNav3Metadata
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.navigation.opalusMatchedTransitionSource
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import org.jetbrains.skia.Bitmap
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertEquals

@OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
class ZoomFallbackRenderTest {
    @Test fun removedSourceUsesConfiguredLanding() = checkLanding(0.9f)
    @Test fun removedSourceDefaultsToCenter() = checkLanding(null)

    @Test fun centeredFallbackFadesLinearlyWithoutShadow() = checkLanding(0.5f)

    private fun checkLanding(targetY: Float?) {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root")
            val present = mutableStateOf(true)
            val metadata = OpalusNav3Metadata.zoom("city") + if (targetY != null) {
                OpalusNav3Metadata.zoomFallback(0.5f, targetY)
            } else emptyMap()
            val scene = ImageComposeScene(240, 400, density = Density(1f)) {
                OpalusNavDisplay(
                    backStack = stack, onBack = {}, modifier = Modifier.fillMaxSize(),
                    transition = OpalusPageTransitions.Ios.Push,
                    entryProvider = { key ->
                        NavEntry(key, metadata = if (key == "root") emptyMap() else metadata) {
                            if (key == "root") {
                                Box(Modifier.fillMaxSize().background(Color.White)) {
                                    if (present.value) Box(Modifier.size(60.dp).opalusMatchedTransitionSource("city").background(Color.Red))
                                }
                            } else Box(Modifier.fillMaxSize().background(Color.Blue))
                        }
                    }
                )
            }
            var tick = 0L
            fun render() = scene.render(tick++ * 16_000_000L)
            fun advance(n: Int) = repeat(n) { render().close() }
            try {
                advance(8)
                stack.add("detail")
                advance(90)
                present.value = false
                advance(5)
                stack.removeAt(1)
                val centers = mutableListOf<Int>()
                val opacity = mutableListOf<Int>()
                repeat(70) {
                    render().use { image ->
                        Bitmap.makeFromImage(image).use { bitmap ->
                            if (targetY == 0.5f) {
                                val center = bitmap.getColor(120, 200)
                                val outside = bitmap.getColor(5, 200)
                                val bg = outside and 255
                                if (bg > 0 && (center and 255) >= bg) {
                                    opacity.add(255 - (center shr 16 and 255) * 255 / bg)
                                }
                                if (it > 26) assertEquals(outside, center, "residual shadow at frame $it")
                            }
                            val rows = (0 until 400).filter { y ->
                                val rgb = bitmap.getColor(120, y)
                                (rgb and 255) - ((rgb shr 16) and 255) > 12
                            }
                            if (rows.size in 5..370) centers.add((rows.first() + rows.last()) / 2)
                            if (it == 69) assertTrue(rows.isEmpty(), "detail still visible")
                        }
                    }
                }
                assertTrue(centers.size >= 3, "missing exit frames: $centers")
                if (targetY == 0.5f) {
                    val samples = opacity.filter { it in 5..248 }
                    assertTrue(samples.size >= 18 && samples.zipWithNext().all { (a, b) -> a-b in 9..14 }, "fade: $opacity")
                }
                if (targetY == 0.9f) assertTrue(centers.last() > 320, "expected bottom landing: $centers")
                else assertTrue(centers.all { it in 197..202 }, "expected centered fade: $centers")
            } finally { scene.close() }
        }
    }
}
