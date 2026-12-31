package io.github.opalusui.opalus.ui.animation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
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

    @Test
    fun iosPushExponentialCurveStartsFastAndHitsEndpoints() {
        val curve = OpalusMotionCurves.IosPush
        assertEquals(0f, curve.transform(0f), 0.0001f)
        assertEquals(1f, curve.transform(1f), 0.0001f)
        // First 16.6ms frame at 400ms duration (~4.17%) already covers ~24% of distance (no ease-in)
        assertTrue(curve.transform(1f / 24f) > 0.20f)
        assertEquals(0f, OpalusMotionCurves.IosPushReversed.transform(0f), 0.0001f)
        assertEquals(1f, OpalusMotionCurves.IosPushReversed.transform(1f), 0.0001f)
    }

    @Test
    fun rubberBandAndSmoothstepBehaveAsExpected() {
        assertEquals(0f, opalusSmoothstep(0.2f, 0.8f, 0.1f), 0.0001f)
        assertEquals(0.5f, opalusSmoothstep(0.2f, 0.8f, 0.5f), 0.0001f)
        assertEquals(1f, opalusSmoothstep(0.2f, 0.8f, 0.9f), 0.0001f)

        assertEquals(0f, opalusRubberBand(0f, 100f), 0.0001f)
        val positive = opalusRubberBand(100f, 100f, gain = 1f)
        assertEquals(50f, positive, 0.001f)
        assertEquals(-50f, opalusRubberBand(-100f, 100f, gain = 1f), 0.001f)
        assertEquals(0.25f, opalusRubberBandSlope(100f, 100f, gain = 1f), 0.001f)
    }

    @Test
    fun zoomDismissPhysicsMatchesCalibratedBounds() {
        val physics = OpalusZoomDismissPhysics.Default
        assertEquals(1f, physics.panScaleFor(0f), 0.0001f)
        val deepScale = physics.panScaleFor(10f)
        assertTrue(deepScale >= physics.minimumScale && deepScale < 0.42f, "Expected rubber-banded floor near ${physics.minimumScale}, got $deepScale")
        assertTrue(physics.panFallFor(0.5f) in 0.40f..0.46f)
        assertEquals(1f, physics.backSwipeScaleFor(0f), 0.0001f)
        assertEquals(physics.minimumScale, physics.backSwipeScaleFor(5f), 0.0001f)
        val landing = OpalusMotionSprings.zoomLandingFor(speedInWidthsPerSec = 2f)
        assertEquals(0.75f, landing.dampingRatio, 0.0001f)
        assertTrue(landing.stiffness > OpalusMotionSprings.ZoomLanding.stiffness)

        // Anchor-pivoted dismissedRect with fall lag, bottom grounding, and horizontal offset
        val rest = Rect(0f, 0f, 400f, 800f)
        val anchor = Offset(200f, 120f)
        val dragged = physics.dismissedRect(restingRect = rest, travel = 0.25f, horizontalOffset = 30f, anchor = anchor)
        assertTrue(dragged.width < rest.width && dragged.height < rest.height)
        assertTrue(dragged.bottom >= rest.bottom - 0.01f, "Card bottom edge must stay grounded at or below rest.bottom")
        assertTrue(dragged.center.x > rest.center.x, "Horizontal offset must shift card horizontally")

        // commitVelocityFor caps at maxCommitVelocity and returns 0 for non-positive rate
        assertEquals(0f, physics.commitVelocityFor(rate = -1f, remainingScale = 0.5f), 0.0001f)
        assertEquals(0f, physics.commitVelocityFor(rate = 1f, remainingScale = 0f), 0.0001f)
        assertEquals(physics.maxCommitVelocity, physics.commitVelocityFor(rate = 100f, remainingScale = 0.2f), 0.0001f)
        assertEquals(4f, physics.commitVelocityFor(rate = 2f, remainingScale = 0.5f), 0.0001f)
    }

    @Test
    fun allCuratedPresetsBuildValidContentTransforms() {
        val presets = listOf(
            OpalusPageTransitions.Push,
            OpalusPageTransitions.Zoom,
            OpalusPageTransitions.CardZoom,
            OpalusPageTransitions.Cover,
            OpalusPageTransitions.DesktopVertical,
            OpalusPageTransitions.DepthPush,
            OpalusPageTransitions.BottomPush,
            OpalusPageTransitions.SoftFocus,
            OpalusPageTransitions.CardLift,
            OpalusPageTransitions.ContainerTransform,
            OpalusPageTransitions.MaterialSharedAxisX,
            OpalusPageTransitions.MaterialSharedAxisY,
            OpalusPageTransitions.MaterialSharedAxisZ,
            OpalusPageTransitions.MaterialFadeThrough,
            OpalusPageTransitions.MaterialFade,
            OpalusPageTransitions.Fade,
            OpalusPageTransitions.None,
        )
        presets.forEach { preset ->
            assertEquals(0f, preset.forward().targetContentZIndex)
            assertEquals(-1f, preset.pop().targetContentZIndex)
        }
        assertTrue(OpalusPageTransitions.Zoom.supportsSourceMorph)
        assertTrue(OpalusPageTransitions.CardLift.supportsSourceMorph)
        assertTrue(OpalusPageTransitions.ContainerTransform.supportsSourceMorph)
    }
}
