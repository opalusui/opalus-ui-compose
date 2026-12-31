package io.github.opalusui.playground

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Velocity
import io.github.opalusui.opalus.ui.navigation.*
import kotlin.test.*

@OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
class TransitionFlightTest {
    @Test fun retainsBothVelocityComponentsAndStopsAtTarget() {
        val from = HandoffPose(Offset(10f, 20f))
        val to = HandoffPose(Offset(-60f, 40f), .5f)
        val velocity = Velocity(500f, -700f)
        fun sample(t: Float) = handoffFrame(from, to, velocity, 400, t)
        val start = (sample(.0001f).offset - from.offset) / .00004f
        val end = (to.offset - sample(.9999f).offset) / .00004f
        assertEquals(velocity.x, start.x, 1f)
        assertEquals(velocity.y, start.y, 1f)
        assertTrue(end.getDistance() < 1f)
        assertEquals(to, sample(1f))
        assertEquals(to, handoffFrame(from, to, velocity, 0, 0f))
    }

    @Test fun liveContentMovesWithoutDisposingOrRecreating() {
        java.awt.EventQueue.invokeAndWait {
            lateinit var layer: OpalusMovableLayer<String>
            var created = 0
            var disposed = 0
            val scene = ImageComposeScene(240, 400) {
                layer = rememberOpalusMovableLayer("page") {
                    remember { ++created }
                    DisposableEffect(Unit) { onDispose { disposed++ } }
                }
                Box { layer.Slot("page") }
                Box { layer.Slot("flight") }
                Box { layer.Slot("overview") }
            }
            var time = 0L
            fun draw() = repeat(3) { scene.render(time++ * 16_000_000L).close() }
            try {
                draw()
                for (slot in listOf("flight", "overview", "flight", "page")) {
                    layer.moveTo(slot)
                    draw()
                    assertEquals(1, created)
                    assertEquals(0, disposed)
                }
            } finally { scene.close() }
            assertEquals(1, disposed)
        }
    }
}
