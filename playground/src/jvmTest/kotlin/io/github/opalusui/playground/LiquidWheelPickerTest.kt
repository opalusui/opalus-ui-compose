package io.github.opalusui.playground

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.github.opalusui.opalus.ui.liquid.controls.LiquidDatePicker
import io.github.opalusui.opalus.ui.liquid.controls.LiquidDatePickerComponents
import io.github.opalusui.opalus.ui.liquid.controls.LiquidDatePickerStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidLocalDate
import io.github.opalusui.opalus.ui.liquid.controls.LiquidLocalTime
import io.github.opalusui.opalus.ui.liquid.controls.LiquidPicker
import io.github.opalusui.opalus.ui.liquid.controls.LiquidPickerStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import org.jetbrains.skia.Bitmap
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LiquidWheelPickerTest {
    private fun darkInkCentroidY(bitmap: Bitmap, xRange: IntRange, yRange: IntRange): Double {
        var sumY = 0.0
        var count = 0
        for (y in yRange) {
            for (x in xRange) {
                val color = bitmap.getColor(x, y)
                val r = (color shr 16) and 0xFF
                val g = (color shr 8) and 0xFF
                val b = color and 0xFF
                val luma = (r + g + b) / 3
                if (luma < 120) {
                    sumY += y
                    count++
                }
            }
        }
        assertTrue(count > 20, "Expected dark ink pixels in center band, got $count")
        return sumY / count
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun wheelPickerExternalSelectionChangeStaysCentered() {
        val items = listOf("Alpha", "Beta", "Gamma", "Delta", "Epsilon", "Zeta")
        var selectedIndex by mutableIntStateOf(0)
        val width = 260
        val height = 220

        val actualScene = ImageComposeScene(width, height, density = Density(1f)) {
            LiquidTheme(isDark = false, renderQuality = LiquidRenderQuality.Solid, prewarmShaders = false) {
                Box(Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
                    LiquidPicker(
                        items = items,
                        selectedIndex = selectedIndex,
                        onSelectedIndexChange = { idx, _ -> selectedIndex = idx },
                        style = LiquidPickerStyle.Wheel,
                        modifier = Modifier.width(200.dp)
                    )
                }
            }
        }
        val refScene = ImageComposeScene(width, height, density = Density(1f)) {
            LiquidTheme(isDark = false, renderQuality = LiquidRenderQuality.Solid, prewarmShaders = false) {
                Box(Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
                    LiquidPicker(
                        items = items,
                        selectedIndex = 5,
                        onSelectedIndexChange = { _, _ -> },
                        style = LiquidPickerStyle.Wheel,
                        modifier = Modifier.width(200.dp)
                    )
                }
            }
        }

        var frame = 0L
        fun advance(scene: ImageComposeScene, count: Int) {
            repeat(count) { scene.render(frame++ * 16_000_000L).close() }
        }

        try {
            advance(actualScene, 5)
            // External multi-step jump 0 -> 4
            selectedIndex = 4
            advance(actualScene, 60)
            assertEquals(4, selectedIndex, "External jump 0 -> 4 must not revert to an intermediate item")

            // Rapid external jumps 4 -> 1 -> 5
            selectedIndex = 1
            advance(actualScene, 3)
            selectedIndex = 5
            advance(actualScene, 80)
            assertEquals(5, selectedIndex, "Rapid external jump 4 -> 1 -> 5 must settle on 5")

            advance(refScene, 10)

            val centerX = 60..200
            val centerY = 92..128
            val actualCentroid = actualScene.render(frame++ * 16_000_000L).use { image ->
                Bitmap.makeFromImage(image).use { darkInkCentroidY(it, centerX, centerY) }
            }
            val refCentroid = refScene.render(frame++ * 16_000_000L).use { image ->
                Bitmap.makeFromImage(image).use { darkInkCentroidY(it, centerX, centerY) }
            }
            assertTrue(
                abs(actualCentroid - refCentroid) < 1.0,
                "Centered text drifted vertically: actual=$actualCentroid, ref=$refCentroid"
            )
        } finally {
            actualScene.close()
            refScene.close()
        }
    }

    @OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
    @Test
    fun wheelDatePickerExternalDateAndTimeChangeStaysCentered() {
        var date by mutableStateOf(LiquidLocalDate(2026, 1, 31))
        var time by mutableStateOf(LiquidLocalTime(9, 41))
        val width = 340
        val height = 220

        val actualDateScene = ImageComposeScene(width, height, density = Density(1f)) {
            LiquidTheme(isDark = false, renderQuality = LiquidRenderQuality.Solid, prewarmShaders = false) {
                Box(Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
                    LiquidDatePicker(
                        date = date,
                        onDateChange = { date = it },
                        style = LiquidDatePickerStyle.Wheel,
                        components = LiquidDatePickerComponents.Date,
                        modifier = Modifier.width(300.dp)
                    )
                }
            }
        }
        val refDateScene = ImageComposeScene(width, height, density = Density(1f)) {
            LiquidTheme(isDark = false, renderQuality = LiquidRenderQuality.Solid, prewarmShaders = false) {
                Box(Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
                    LiquidDatePicker(
                        date = LiquidLocalDate(2028, 2, 28),
                        onDateChange = { },
                        style = LiquidDatePickerStyle.Wheel,
                        components = LiquidDatePickerComponents.Date,
                        modifier = Modifier.width(300.dp)
                    )
                }
            }
        }
        val actualTimeScene = ImageComposeScene(width, height, density = Density(1f)) {
            LiquidTheme(isDark = false, renderQuality = LiquidRenderQuality.Solid, prewarmShaders = false) {
                Box(Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
                    LiquidDatePicker(
                        date = date,
                        onDateChange = { },
                        time = time,
                        onTimeChange = { time = it },
                        style = LiquidDatePickerStyle.Wheel,
                        components = LiquidDatePickerComponents.HourAndMinute,
                        modifier = Modifier.width(220.dp)
                    )
                }
            }
        }
        val refTimeScene = ImageComposeScene(width, height, density = Density(1f)) {
            LiquidTheme(isDark = false, renderQuality = LiquidRenderQuality.Solid, prewarmShaders = false) {
                Box(Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
                    LiquidDatePicker(
                        date = date,
                        onDateChange = { },
                        time = LiquidLocalTime(14, 56),
                        onTimeChange = { },
                        style = LiquidDatePickerStyle.Wheel,
                        components = LiquidDatePickerComponents.HourAndMinute,
                        modifier = Modifier.width(220.dp)
                    )
                }
            }
        }

        var frame = 0L
        fun advance(scene: ImageComposeScene, count: Int) {
            repeat(count) { scene.render(frame++ * 16_000_000L).close() }
        }

        try {
            advance(actualDateScene, 5)
            advance(actualTimeScene, 5)

            date = LiquidLocalDate(2028, 2, 28)
            time = LiquidLocalTime(14, 56)

            advance(actualDateScene, 90)
            advance(actualTimeScene, 90)
            advance(refDateScene, 10)
            advance(refTimeScene, 10)

            assertEquals(LiquidLocalDate(2028, 2, 28), date, "Wheel DatePicker must settle on 2028-02-28")
            assertEquals(LiquidLocalTime(14, 56), time, "Wheel TimePicker must settle on 14:56")

            val dateX = 40..300
            val timeX = 80..260
            val centerY = 92..128

            val actualDateCentroid = actualDateScene.render(frame++ * 16_000_000L).use { image ->
                Bitmap.makeFromImage(image).use { darkInkCentroidY(it, dateX, centerY) }
            }
            val refDateCentroid = refDateScene.render(frame++ * 16_000_000L).use { image ->
                Bitmap.makeFromImage(image).use { darkInkCentroidY(it, dateX, centerY) }
            }
            assertTrue(
                abs(actualDateCentroid - refDateCentroid) < 1.0,
                "Date wheel text drifted vertically: actual=$actualDateCentroid, ref=$refDateCentroid"
            )

            val actualTimeCentroid = actualTimeScene.render(frame++ * 16_000_000L).use { image ->
                Bitmap.makeFromImage(image).use { darkInkCentroidY(it, timeX, centerY) }
            }
            val refTimeCentroid = refTimeScene.render(frame++ * 16_000_000L).use { image ->
                Bitmap.makeFromImage(image).use { darkInkCentroidY(it, timeX, centerY) }
            }
            assertTrue(
                abs(actualTimeCentroid - refTimeCentroid) < 1.0,
                "Time wheel text drifted vertically: actual=$actualTimeCentroid, ref=$refTimeCentroid"
            )
        } finally {
            actualDateScene.close()
            refDateScene.close()
            actualTimeScene.close()
            refTimeScene.close()
        }
    }
}
