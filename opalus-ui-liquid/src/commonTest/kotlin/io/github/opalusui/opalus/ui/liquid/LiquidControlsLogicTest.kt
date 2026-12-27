package io.github.opalusui.opalus.ui.liquid

import io.github.opalusui.opalus.ui.liquid.controls.computeSliderOverhang
import io.github.opalusui.opalus.ui.liquid.controls.computeSteppedIntValue
import io.github.opalusui.opalus.ui.liquid.controls.computeToggleFraction
import io.github.opalusui.opalus.ui.liquid.controls.formatBadgeCount
import io.github.opalusui.opalus.ui.liquid.controls.normalizeProgress
import io.github.opalusui.opalus.ui.liquid.controls.sliderFractionToValue
import io.github.opalusui.opalus.ui.liquid.controls.sliderValueToFraction
import io.github.opalusui.opalus.ui.liquid.controls.snapSliderFraction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LiquidControlsLogicTest {

    @Test
    fun toggleFractionClampsToUnitRange() {
        assertEquals(0f, computeToggleFraction(dragX = -20f, trackSpanPx = 40f), 0.001f)
        assertEquals(0.5f, computeToggleFraction(dragX = 20f, trackSpanPx = 40f), 0.001f)
        assertEquals(1f, computeToggleFraction(dragX = 80f, trackSpanPx = 40f), 0.001f)
        assertEquals(0f, computeToggleFraction(dragX = 10f, trackSpanPx = 0f), 0.001f)
    }

    @Test
    fun sliderValueAndFractionConvertAndSnapCorrectly() {
        val range = 10f..110f
        assertEquals(0.25f, sliderValueToFraction(35f, range), 0.001f)
        assertEquals(0f, sliderValueToFraction(-5f, range), 0.001f)
        assertEquals(1f, sliderValueToFraction(200f, range), 0.001f)
        assertEquals(60f, sliderFractionToValue(0.5f, range), 0.001f)

        assertEquals(0f, sliderFractionToValue(-0.01f, 0f..100f))
        assertEquals(100f, sliderFractionToValue(1.01f, 0f..100f))

        // steps = 3 means 4 intervals: 0.0, 0.25, 0.5, 0.75, 1.0
        assertEquals(0.25f, snapSliderFraction(0.31f, steps = 3), 0.001f)
        assertEquals(0.5f, snapSliderFraction(0.49f, steps = 3), 0.001f)
        assertEquals(1.0f, snapSliderFraction(0.95f, steps = 3), 0.001f)
        assertEquals(0.31f, snapSliderFraction(0.31f, steps = 0), 0.001f)
    }

    @Test
    fun sliderOverhangAppliesBoundedSmoothResistance() {
        assertEquals(0f, computeSliderOverhang(0.5f, maxOverhangRatio = 0.08f), 0.0001f)
        val negativePull = computeSliderOverhang(-0.5f, maxOverhangRatio = 0.08f)
        val positivePull = computeSliderOverhang(1.5f, maxOverhangRatio = 0.08f)
        assertTrue(negativePull < 0f && negativePull > -0.08f)
        assertTrue(positivePull > 0f && positivePull < 0.08f)
        assertEquals(-negativePull, positivePull, 0.0001f)
    }

    @Test
    fun stepperHandlesClampingWrappingAndOverflowSafety() {
        assertEquals(5, computeSteppedIntValue(current = 4, delta = 1, range = 0..5, wraps = false))
        assertEquals(5, computeSteppedIntValue(current = 5, delta = 1, range = 0..5, wraps = false))
        assertEquals(0, computeSteppedIntValue(current = 0, delta = -1, range = 0..5, wraps = false))

        assertEquals(0, computeSteppedIntValue(current = 5, delta = 1, range = 0..5, wraps = true))
        assertEquals(5, computeSteppedIntValue(current = 0, delta = -1, range = 0..5, wraps = true))
        assertEquals(2, computeSteppedIntValue(current = 4, delta = 4, range = 0..5, wraps = true))

        assertEquals(Int.MAX_VALUE, computeSteppedIntValue(current = Int.MAX_VALUE, delta = 1, range = Int.MIN_VALUE..Int.MAX_VALUE, wraps = false))
        assertEquals(Int.MIN_VALUE, computeSteppedIntValue(current = Int.MIN_VALUE, delta = -1, range = Int.MIN_VALUE..Int.MAX_VALUE, wraps = false))
    }

    @Test
    fun badgeFormattingAndProgressNormalizationWorkCorrectly() {
        assertEquals("", formatBadgeCount(0))
        assertEquals("", formatBadgeCount(-5))
        assertEquals("7", formatBadgeCount(7))
        assertEquals("99", formatBadgeCount(99))
        assertEquals("99+", formatBadgeCount(128))
        assertEquals("9+", formatBadgeCount(12, maxCount = 9))

        assertEquals(null, normalizeProgress(null))
        assertEquals(0f, normalizeProgress(-0.3f)!!, 0.0001f)
        assertEquals(0.45f, normalizeProgress(0.45f)!!, 0.0001f)
        assertEquals(1f, normalizeProgress(1.8f)!!, 0.0001f)
    }
}
