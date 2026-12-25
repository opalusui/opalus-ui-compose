package io.github.opalusui.opalus.ui.liquid

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.opalusui.opalus.ui.liquid.foundation.ConcentricRoundedShape
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidColorSchemeDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassVariant
import io.github.opalusui.opalus.ui.liquid.foundation.concentricCornerRadius
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LiquidFoundationTest {

    @Test
    fun concentricCornerRadiusSubtractsInsetAndClamps() {
        assertEquals(20.dp, concentricCornerRadius(outerRadius = 28.dp, inset = 8.dp))
        assertEquals(0.dp, concentricCornerRadius(outerRadius = 10.dp, inset = 16.dp))
        assertEquals(6.dp, concentricCornerRadius(outerRadius = 10.dp, inset = 16.dp, minRadius = 6.dp))
    }

    @Test
    fun concentricRoundedShapeSupportsLensAndClampsToHalfMinDimension() {
        val shape = ConcentricRoundedShape(outerCornerRadius = 32.dp, inset = 8.dp, minCornerRadius = 4.dp)
        assertTrue(shape.supportsLiquidLens())
        assertTrue(shape.supportsRoundedInterpolation())

        val density = Density(density = 1f)
        val outline = shape.createOutline(Size(100f, 30f), LayoutDirection.Ltr, density)
        assertTrue(outline is Outline.Rounded)
        // Outer 32 - inset 8 = 24, clamped to min(100, 30) / 2 = 15
        assertEquals(15f, outline.roundRect.topLeftCornerRadius.x, absoluteTolerance = 0.01f)

        val largeOutline = shape.createOutline(Size(120f, 80f), LayoutDirection.Ltr, density)
        assertTrue(largeOutline is Outline.Rounded)
        assertEquals(24f, largeOutline.roundRect.topLeftCornerRadius.x, absoluteTolerance = 0.01f)
    }

    @Test
    fun glassDefaultsAndColorSchemesHaveExpectedVariants() {
        val regular = LiquidGlassDefaults.regular(isDark = false)
        val clear = LiquidGlassDefaults.clear(isDark = true)
        val identity = LiquidGlassDefaults.identity()
        val prominent = LiquidGlassDefaults.prominent(isDark = false)

        assertEquals(LiquidGlassVariant.Regular, regular.variant)
        assertEquals(LiquidGlassVariant.Clear, clear.variant)
        assertEquals(LiquidGlassVariant.Identity, identity.variant)
        assertTrue(prominent.surfaceColor.alpha > regular.surfaceColor.alpha)
        assertTrue(regular.surfaceColor.alpha > clear.surfaceColor.alpha)
        assertEquals(0f, identity.optics.shadowAlpha)

        val light = LiquidColorSchemeDefaults.light()
        val dark = LiquidColorSchemeDefaults.dark()
        assertFalse(light.isDark)
        assertTrue(dark.isDark)
    }
}
