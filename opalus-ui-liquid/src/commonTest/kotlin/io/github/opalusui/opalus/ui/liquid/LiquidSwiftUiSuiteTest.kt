package io.github.opalusui.opalus.ui.liquid

import androidx.compose.ui.graphics.Color
import io.github.opalusui.opalus.ui.liquid.controls.LiquidLocalDate
import io.github.opalusui.opalus.ui.liquid.controls.LiquidLocalTime
import io.github.opalusui.opalus.ui.liquid.controls.colorToHex
import io.github.opalusui.opalus.ui.liquid.controls.hsvToColor
import io.github.opalusui.opalus.ui.liquid.controls.rgbToHsv
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LiquidSwiftUiSuiteTest {

    @Test
    fun leapYearAndDaysInMonthMatchCalendar() {
        assertTrue(LiquidLocalDate.isLeapYear(2024))
        assertTrue(LiquidLocalDate.isLeapYear(2000))
        assertFalse(LiquidLocalDate.isLeapYear(1900))
        assertFalse(LiquidLocalDate.isLeapYear(2026))
        assertEquals(29, LiquidLocalDate.daysInMonth(2024, 2))
        assertEquals(28, LiquidLocalDate.daysInMonth(2026, 2))
        assertEquals(31, LiquidLocalDate.daysInMonth(2026, 12))
        assertEquals(30, LiquidLocalDate.daysInMonth(2026, 11))
    }

    @Test
    fun datePlusMonthsClampsEndOfMonthAndWrapsYear() {
        assertEquals(LiquidLocalDate(2026, 2, 28), LiquidLocalDate(2026, 1, 31).plusMonths(1))
        assertEquals(LiquidLocalDate(2027, 1, 26), LiquidLocalDate(2026, 12, 26).plusMonths(1))
        assertEquals(LiquidLocalDate(2025, 12, 26), LiquidLocalDate(2026, 1, 26).plusMonths(-1))
        assertEquals("2026-12-26", LiquidLocalDate(2026, 12, 26).formatShort())
    }

    @Test
    fun dayOfWeekAndTimeFormatAreAccurate() {
        // 2026-12-26 is Saturday (6)
        assertEquals(6, LiquidLocalDate.dayOfWeek(2026, 12, 26))
        // 2026-12-27 is Sunday (0)
        assertEquals(0, LiquidLocalDate.dayOfWeek(2026, 12, 27))
        assertEquals("09:05", LiquidLocalTime(9, 5).format24h())
        assertEquals("23:59", LiquidLocalTime(23, 59).format24h())
    }

    @Test
    fun colorHsvRoundTripAndHexFormattingWork() {
        val original = Color(0xFF0A84FF)
        val (h, s, v) = rgbToHsv(original)
        val restored = hsvToColor(h, s, v, alpha = 1f)
        assertTrue(abs(original.red - restored.red) < 0.01f)
        assertTrue(abs(original.green - restored.green) < 0.01f)
        assertTrue(abs(original.blue - restored.blue) < 0.01f)
        assertEquals("#0A84FF", colorToHex(original))
        assertEquals("#FF0A84FF", colorToHex(original, includeAlpha = true))
    }
}
