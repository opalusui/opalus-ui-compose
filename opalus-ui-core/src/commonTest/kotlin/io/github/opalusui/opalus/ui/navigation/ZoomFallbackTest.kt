package io.github.opalusui.opalus.ui.navigation

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ZoomFallbackTest {
    private val host = Rect(0f, 0f, 800f, 600f)

    @Test fun clippingPreservesPartialSourcesButRejectsAbsentOnes() {
        val anchor = OpalusSourceAnchor("city", Rect(-100f, 10f, 80f, 100f), 0f, Color.Black)
        anchor.visibleBoundsInHost = Rect(79f, 10f, 80f, 100f)
        assertTrue(anchor.isVisibleIn(host))
        anchor.visibleBoundsInHost = Rect.Zero
        assertFalse(anchor.isVisibleIn(host))
        anchor.visibleBoundsInHost = Rect(-100f, 10f, 0f, 100f)
        assertFalse(anchor.isVisibleIn(host))
    }

    @Test fun virtualLandingStartsAtReleaseAndEndsAtConfiguredPoint() {
        val target = VirtualZoomAnchor(0.5f, 0.9f, 0.15f).rect(host)
        val release = OpalusZoomFrame(Rect(80f, 90f, 720f, 570f), 0f, 16f, 0f)
        val departure = OpalusZoomDeparture(release, 0.6f, true)
        fun frame(t: Float) = zoomDepartureFrameAt(t, departure, target, null, host, 0f).rect
        assertEquals(release.rect, frame(0.6f))
        assertEquals(Rect(340f, 495f, 460f, 585f), frame(0f))
        assertTrue(frame(0.3f).center.y in 331f..539f)
    }
}
