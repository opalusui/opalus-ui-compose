package io.github.opalusui.opalus.ui.animation

import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class PageTransitionTest {

    @Test
    fun swipeDirectionResolvesForLtrAndRtl() {
        assertEquals(SwipeDirection.Right, SwipeDirection.End.resolve(LayoutDirection.Ltr))
        assertEquals(SwipeDirection.Left, SwipeDirection.End.resolve(LayoutDirection.Rtl))
        assertEquals(SwipeDirection.Left, SwipeDirection.Start.resolve(LayoutDirection.Ltr))
        assertEquals(SwipeDirection.Right, SwipeDirection.Start.resolve(LayoutDirection.Rtl))
        assertEquals(SwipeDirection.Down, SwipeDirection.Down.resolve(LayoutDirection.Rtl))
    }

    @Test
    fun pushDefaultDirectionIsEnd() {
        assertEquals(SwipeDirection.End, OpalusPageTransitions.Push.direction)
        assertEquals(SwipeDirection.End, OpalusPageTransitions.DepthPush.direction)
        assertEquals(SwipeDirection.Down, OpalusPageTransitions.Cover.direction)
        assertEquals(SwipeDirection.Down, OpalusPageTransitions.BottomPush.direction)
    }

    @Test
    fun explicitZIndexOverridesDefaultForConsecutivePops() {
        val push = OpalusPageTransitions.Push
        assertEquals(0f, push.forward().targetContentZIndex)
        assertEquals(-1f, push.pop().targetContentZIndex)
        assertEquals(2f, push.pop(zIndex = 2f).targetContentZIndex)
        assertEquals(1f, push.pop(zIndex = 1f).targetContentZIndex)
        assertTrue(push.pop(zIndex = 1f).targetContentZIndex < push.pop(zIndex = 2f).targetContentZIndex)
    }

    @Test
    fun opalusSpringComputesCriticallyDampedAndBouncySpecs() {
        val smooth = opalusSpring<Float>(durationMillis = 450, bounce = 0.0)
        assertEquals(1.0f, smooth.dampingRatio, 0.001f)
        assertTrue(smooth.stiffness > 150f && smooth.stiffness < 250f)

        val bouncy = opalusSpring<Float>(durationMillis = 300, bounce = 0.2)
        assertEquals(0.8f, bouncy.dampingRatio, 0.001f)

        assertFailsWith<IllegalArgumentException> {
            opalusSpring<Float>(durationMillis = 0)
        }
    }
}
