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
import androidx.compose.ui.Alignment
import io.github.opalusui.opalus.ui.navigation.LocalOpalusBackGesture
import io.github.opalusui.opalus.ui.navigation.OpalusBackGesture
import io.github.opalusui.opalus.ui.navigation.LocalOpalusTransition
import io.github.opalusui.opalus.ui.navigation.OpalusTransitionState
import io.github.opalusui.opalus.ui.navigation.opalusZoomAlignmentTarget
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

    @Test fun settledAlignedPopKeepsArtworkAndDropsPageChromeEarly() = checkArtwork(false)
    @Test fun repeatedZoomPickupKeepsLandingArtworkOpaque() = checkArtwork(true)

    @Test fun unalignedZoomRegrabDoesNotExposeBackgroundThroughCard() = checkArtwork(true, false)

    @Test fun zoomDismissDoesNotRecomposePageOrFlightContentPerFrame() {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root")
            var detailRecompositions = 0
            var flightRecompositions = 0
            val metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Zoom) + OpalusNav3Metadata.source("art")
            val scene = ImageComposeScene(240, 400, density = Density(1f)) {
                OpalusNavDisplay(stack, onBack = {}, modifier = Modifier.fillMaxSize()) { key ->
                    NavEntry(key, metadata = if (key == "root") emptyMap() else metadata) {
                        if (key == "root") {
                            Box(Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
                                Box(
                                    Modifier.size(60.dp).opalusMatchedTransitionSource(
                                        id = "art",
                                        flightContent = {
                                            flightRecompositions++
                                            Box(Modifier.fillMaxSize().background(Color.Red))
                                        },
                                    ).background(Color.Red)
                                )
                            }
                        } else {
                            detailRecompositions++
                            Box(Modifier.fillMaxSize().background(Color.Blue), contentAlignment = Alignment.Center) {
                                Box(Modifier.size(180.dp).opalusZoomAlignmentTarget().background(Color.Red))
                            }
                        }
                    }
                }
            }
            var tick = 0L
            fun render() = scene.render(tick++ * 16_000_000L).close()
            try {
                repeat(8) { render() }
                stack.add("detail")
                repeat(90) { render() }
                val detailBeforeDismiss = detailRecompositions
                val flightBeforeDismiss = flightRecompositions
                stack.removeAt(1)
                repeat(60) { render() }
                val detailDelta = detailRecompositions - detailBeforeDismiss
                val flightDelta = flightRecompositions - flightBeforeDismiss
                assertTrue(detailDelta <= 2, "Detail page must not recompose per frame during zoom dismiss (got $detailDelta)")
                assertTrue(flightDelta <= 2, "flightContent must not recompose per frame during zoom dismiss (got $flightDelta)")
            } finally { scene.close() }
        }
    }

    private fun checkArtwork(regrab: Boolean, aligned: Boolean = true) {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root")
            var state: OpalusTransitionState? = null
            lateinit var gesture: OpalusBackGesture
            val metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Zoom) + OpalusNav3Metadata.source("art")
            val scene = ImageComposeScene(240, 400, density = Density(1f)) {
                OpalusNavDisplay(stack, onBack = {}, modifier = Modifier.fillMaxSize()) { key ->
                    NavEntry(key, metadata = if (key == "root") emptyMap() else metadata) {
                        val root = key == "root"
                        if (!root) { state = LocalOpalusTransition.current; gesture = LocalOpalusBackGesture.current }
                        Box(Modifier.fillMaxSize().background(if (root) Color.White else Color.Blue),
                            contentAlignment = Alignment.Center) {
                            val art = if (root) Modifier.size(60.dp).opalusMatchedTransitionSource(
                                "art", flightContent = { Box(Modifier.fillMaxSize().background(Color.Red)) }
                            ) else if (aligned) Modifier.size(180.dp).opalusZoomAlignmentTarget() else Modifier.size(180.dp)
                            Box(art.background(Color.Red))
                        }
                    }
                }
            }
            var tick = 0L
            fun render() = scene.render(tick++ * 16_000_000L)
            try {
                repeat(8) { render().close() }
                stack.add("detail")
                repeat(90) { render().close() }
                stack.removeAt(1)
                if (regrab) {
                    repeat(5) { render().close() }
                    repeat(2) {
                        assertTrue(gesture.start())
                        gesture.progress(.60f)
                        render().close()
                        gesture.commit()
                        render().close()
                    }
                }
                var sampled = false
                repeat(45) {
                    render().use { image ->
                        if ((state?.progress ?: -1f) in 0.30f..0.48f) {
                            Bitmap.makeFromImage(image).use { bitmap ->
                                assertEquals(0xffff0000.toInt(), bitmap.getColor(120, 200))
                                val margin = bitmap.getColor(120, 120)
                                if (aligned) assertTrue((margin and 255) - (margin shr 16 and 255) < 20, "page chrome still visible")
                                sampled = true
                            }
                        }
                    }
                }
                assertTrue(sampled, "expected intermediate landing frame")
            } finally { scene.close() }
        }
    }

    private fun checkLanding(targetY: Float?) {
        java.awt.EventQueue.invokeAndWait {
            val stack = mutableStateListOf("root")
            val present = mutableStateOf(true)
            val metadata = OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Zoom) + OpalusNav3Metadata.source("city") + if (targetY != null) {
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
