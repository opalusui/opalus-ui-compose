package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidHapticsController
import io.github.opalusui.opalus.ui.surface.SurfaceController

/**
 * Pure Kotlin Multiplatform date model for [LiquidDatePicker] (no `java.time` dependency).
 */
@Immutable
data class LiquidLocalDate(
    val year: Int,
    val month: Int,
    val day: Int
) {
    /** Returns a copy shifted by [delta] months, clamping day to the target month's length. */
    fun plusMonths(delta: Int): LiquidLocalDate {
        val totalMonths = (year * 12 + (month - 1)) + delta
        val newYear = totalMonths.floorDiv(12)
        val newMonth = totalMonths.mod(12) + 1
        val maxDay = daysInMonth(newYear, newMonth)
        return LiquidLocalDate(newYear, newMonth, day.coerceIn(1, maxDay))
    }

    /** Formats as `YYYY-MM-DD`. */
    fun formatShort(): String = "$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"

    companion object {
        private val monthNames = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        private val sakamotoOffsets = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)

        fun monthName(month: Int): String = monthNames.getOrElse(month - 1) { month.toString() }

        fun isLeapYear(year: Int): Boolean = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 30
        }

        /** Sakamoto's algorithm: returns `0 = Sunday .. 6 = Saturday`. */
        fun dayOfWeek(year: Int, month: Int, day: Int): Int {
            val y = if (month < 3) year - 1 else year
            val m = month.coerceIn(1, 12)
            val result = (y + y / 4 - y / 100 + y / 400 + sakamotoOffsets[m - 1] + day) % 7
            return if (result < 0) result + 7 else result
        }
    }
}

/**
 * Pure Kotlin Multiplatform time-of-day model for [LiquidDatePicker].
 */
@Immutable
data class LiquidLocalTime(
    val hour: Int,
    val minute: Int
) {
    /** Formats as `HH:MM` (24-hour). */
    fun format24h(): String =
        "${hour.coerceIn(0, 23).toString().padStart(2, '0')}:${minute.coerceIn(0, 59).toString().padStart(2, '0')}"
}

/** Presentation style aligned with SwiftUI `DatePickerStyle`. */
enum class LiquidDatePickerStyle {
    Compact,
    Graphical,
    Wheel
}

/** Displayed components aligned with SwiftUI `DatePicker.Components`. */
enum class LiquidDatePickerComponents {
    Date,
    HourAndMinute,
    DateAndTime
}

/**
 * iOS 26/27 Liquid Glass date & time picker aligned with SwiftUI `DatePicker`.
 *
 * Reuses [LiquidPopover], [LiquidButton], [LiquidIconButton], and [LiquidStepper] directly.
 */
@Composable
fun LiquidDatePicker(
    date: LiquidLocalDate,
    onDateChange: (LiquidLocalDate) -> Unit,
    modifier: Modifier = Modifier,
    time: LiquidLocalTime = LiquidLocalTime(9, 41),
    onTimeChange: ((LiquidLocalTime) -> Unit)? = null,
    label: String? = null,
    style: LiquidDatePickerStyle = LiquidDatePickerStyle.Compact,
    components: LiquidDatePickerComponents = LiquidDatePickerComponents.Date,
    popoverEdge: LiquidPopoverEdge = LiquidPopoverEdge.Bottom,
    popoverOffset: DpOffset = DpOffset.Zero,
    autoFlip: Boolean = true,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null,
    monthYearHeader: (@Composable (year: Int, month: Int) -> Unit)? = null,
    weekdayHeader: (@Composable (dayOfWeek: Int) -> Unit)? = null,
    timeLabel: (@Composable () -> Unit)? = null
) {
    val scheme = LocalLiquidColorScheme.current

    if (style == LiquidDatePickerStyle.Graphical) {
        LiquidGraphicalDatePicker(
            date = date,
            onDateChange = onDateChange,
            time = time,
            onTimeChange = onTimeChange,
            components = components,
            backdrop = backdrop,
            surfaceStyle = surfaceStyle,
            monthYearHeader = monthYearHeader,
            weekdayHeader = weekdayHeader,
            timeLabel = timeLabel,
            modifier = modifier
        )
        return
    }

    if (style == LiquidDatePickerStyle.Wheel) {
        LiquidWheelDatePicker(
            date = date,
            onDateChange = onDateChange,
            time = time,
            onTimeChange = onTimeChange,
            components = components,
            backdrop = backdrop,
            surfaceStyle = surfaceStyle,
            modifier = modifier
        )
        return
    }

    var expanded by remember { mutableStateOf(false) }
    val showDate = components == LiquidDatePickerComponents.Date || components == LiquidDatePickerComponents.DateAndTime
    val showTime = components == LiquidDatePickerComponents.HourAndMinute || components == LiquidDatePickerComponents.DateAndTime

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (label != null) {
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = scheme.onGlass,
                modifier = Modifier.padding(end = 12.dp)
            )
        }

        LiquidPopover(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            edge = popoverEdge,
            popupOffset = popoverOffset,
            autoFlip = autoFlip,
            morphFromTrigger = false,
            minWidth = 288.dp,
            maxWidth = 320.dp,
            cornerRadius = 26.dp,
            backdrop = backdrop,
            surfaceStyle = surfaceStyle,
            trigger = {
                LiquidButton(
                    onClick = { expanded = !expanded },
                    style = LiquidButtonStyle.Glass,
                    size = LiquidButtonSize.Small,
                    backdrop = backdrop
                ) {
                    if (showDate) {
                        Text(
                            text = date.formatShort(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum"),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(min = 82.dp)
                        )
                    }
                    if (showDate && showTime) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(13.dp)
                                .background(scheme.onGlass.copy(alpha = 0.24f))
                        )
                    }
                    if (showTime) {
                        Text(
                            text = time.format24h(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            style = androidx.compose.ui.text.TextStyle(fontFeatureSettings = "tnum"),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(min = 42.dp)
                        )
                    }
                }
            }
        ) {
            LiquidDatePickerContent(
                date = date,
                onDateChange = onDateChange,
                time = time,
                onTimeChange = onTimeChange,
                style = LiquidDatePickerStyle.Graphical,
                components = components,
                monthYearHeader = monthYearHeader,
                weekdayHeader = weekdayHeader,
                timeLabel = timeLabel
            )
        }
    }
}

/**
 * Trigger-free, container-free date/time picker content supporting [LiquidDatePickerStyle.Graphical]
 * and [LiquidDatePickerStyle.Wheel].
 *
 * Embed directly inside [LiquidPopover], `SurfaceController.showLiquidPopover`, or sheets without
 * introducing a nested trigger or double glass container.
 */
@Composable
fun LiquidDatePickerContent(
    date: LiquidLocalDate,
    onDateChange: (LiquidLocalDate) -> Unit,
    modifier: Modifier = Modifier,
    time: LiquidLocalTime = LiquidLocalTime(9, 41),
    onTimeChange: ((LiquidLocalTime) -> Unit)? = null,
    style: LiquidDatePickerStyle = LiquidDatePickerStyle.Graphical,
    components: LiquidDatePickerComponents = LiquidDatePickerComponents.Date,
    monthYearHeader: (@Composable (year: Int, month: Int) -> Unit)? = null,
    weekdayHeader: (@Composable (dayOfWeek: Int) -> Unit)? = null,
    timeLabel: (@Composable () -> Unit)? = null
) {
    if (style == LiquidDatePickerStyle.Wheel) {
        LiquidWheelDatePickerContent(
            date = date,
            onDateChange = onDateChange,
            time = time,
            onTimeChange = onTimeChange,
            components = components,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier) {
            LiquidGraphicalDatePickerContent(
                date = date,
                onDateChange = onDateChange,
                time = time,
                onTimeChange = onTimeChange,
                components = components,
                monthYearHeader = monthYearHeader,
                weekdayHeader = weekdayHeader,
                timeLabel = timeLabel
            )
        }
    }
}

/**
 * Presents a standalone [LiquidDatePickerContent] popover directly through [SurfaceController],
 * suspending until confirmed or dismissed.
 */
suspend fun SurfaceController.showLiquidDatePicker(
    initialDate: LiquidLocalDate,
    initialTime: LiquidLocalTime = LiquidLocalTime(9, 41),
    anchor: LiquidPopoverAnchorState? = null,
    edge: LiquidPopoverEdge = LiquidPopoverEdge.Bottom,
    morphFromTrigger: Boolean = false,
    autoFlip: Boolean = true,
    horizontalAlignment: Alignment.Horizontal? = null,
    alignment: Alignment = Alignment.Center,
    popupOffset: DpOffset = DpOffset.Zero,
    style: LiquidDatePickerStyle = LiquidDatePickerStyle.Graphical,
    components: LiquidDatePickerComponents = LiquidDatePickerComponents.Date,
    confirmTitle: String = "Done",
    confirmContent: (@Composable () -> Unit)? = null,
    monthYearHeader: (@Composable (year: Int, month: Int) -> Unit)? = null,
    weekdayHeader: (@Composable (dayOfWeek: Int) -> Unit)? = null,
    timeLabel: (@Composable () -> Unit)? = null,
    onDateChange: ((LiquidLocalDate) -> Unit)? = null,
    onTimeChange: ((LiquidLocalTime) -> Unit)? = null,
    isDark: Boolean? = null,
    colorScheme: LiquidColorScheme? = null,
    accessibility: LiquidAccessibility = LiquidAccessibility(),
    surfaceStyle: LiquidGlassStyle? = null,
    backdrop: Backdrop? = null
): LiquidLocalDate? = showLiquidPopover<LiquidLocalDate>(
    anchor = anchor,
    edge = edge,
    morphFromTrigger = morphFromTrigger,
    autoFlip = autoFlip,
    horizontalAlignment = horizontalAlignment,
    alignment = alignment,
    popupOffset = popupOffset,
    minWidth = 288.dp,
    maxWidth = 328.dp,
    cornerRadius = 26.dp,
    contentPadding = PaddingValues(14.dp),
    isDark = isDark,
    colorScheme = colorScheme,
    accessibility = accessibility,
    surfaceStyle = surfaceStyle,
    backdrop = backdrop
) { dismiss ->
    var currentDate by remember { mutableStateOf(initialDate) }
    var currentTime by remember { mutableStateOf(initialTime) }
    LiquidDatePickerContent(
        date = currentDate,
        onDateChange = { next ->
            currentDate = next
            onDateChange?.invoke(next)
        },
        time = currentTime,
        onTimeChange = if (components != LiquidDatePickerComponents.Date) {
            { next ->
                currentTime = next
                onTimeChange?.invoke(next)
            }
        } else {
            null
        },
        style = if (style == LiquidDatePickerStyle.Compact) LiquidDatePickerStyle.Graphical else style,
        components = components,
        monthYearHeader = monthYearHeader,
        weekdayHeader = weekdayHeader,
        timeLabel = timeLabel
    )
    LiquidButton(
        onClick = { dismiss(currentDate) },
        style = LiquidButtonStyle.GlassProminent,
        size = LiquidButtonSize.Small,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (confirmContent != null) {
            confirmContent()
        } else {
            Text(confirmTitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun LiquidWheelDatePicker(
    date: LiquidLocalDate,
    onDateChange: (LiquidLocalDate) -> Unit,
    time: LiquidLocalTime,
    onTimeChange: ((LiquidLocalTime) -> Unit)?,
    components: LiquidDatePickerComponents,
    backdrop: Backdrop,
    surfaceStyle: LiquidGlassStyle?,
    modifier: Modifier = Modifier
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val density = LocalDensity.current
    val itemHeight = 36.dp
    val itemHeightPx = with(density) { itemHeight.roundToPx().coerceAtLeast(1) }
    val visibleCount = 5
    val totalHeight = with(density) { (itemHeightPx * visibleCount).toDp() }
    val containerStyle = surfaceStyle ?: LiquidGlassDefaults.regular(isDark = isDark)

    LiquidGlassSurface(
        modifier = modifier.height(totalHeight),
        backdrop = backdrop,
        shape = RoundedRectangle(22.dp),
        style = containerStyle,
        contentColor = scheme.onGlass,
        accessibility = accessibility,
        isolateBackdrop = true
    ) {
        LiquidWheelDatePickerContent(
            date = date,
            onDateChange = onDateChange,
            time = time,
            onTimeChange = onTimeChange,
            components = components
        )
    }
}

@Composable
private fun LiquidWheelDatePickerContent(
    date: LiquidLocalDate,
    onDateChange: (LiquidLocalDate) -> Unit,
    time: LiquidLocalTime,
    onTimeChange: ((LiquidLocalTime) -> Unit)?,
    components: LiquidDatePickerComponents,
    modifier: Modifier = Modifier
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val density = LocalDensity.current
    val itemHeight = 36.dp
    val itemHeightPx = with(density) { itemHeight.roundToPx().coerceAtLeast(1) }
    val exactItemHeight = with(density) { itemHeightPx.toDp() }
    val visibleCount = 5
    val totalHeight = with(density) { (itemHeightPx * visibleCount).toDp() }

    val bandFill = if (!isDark) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.12f)
    val bandBorder = if (accessibility.increaseContrast) {
        if (!isDark) Color.Black else Color.White
    } else {
        Color.Transparent
    }

    val yearStart = minOf(1900, date.year - 10)
    val yearEnd = maxOf(2100, date.year + 10)
    val years = remember(yearStart, yearEnd) { (yearStart..yearEnd).toList() }
    val months = remember { (1..12).toList() }
    val daysInCurrentMonth = LiquidLocalDate.daysInMonth(date.year, date.month)
    val days = remember(daysInCurrentMonth) { (1..daysInCurrentMonth).toList() }
    val hours = remember { (0..23).toList() }
    val minutes = remember { (0..59).toList() }

    Box(
        modifier = modifier.fillMaxWidth().height(totalHeight),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
                .height(exactItemHeight)
                .background(bandFill, Capsule())
                .then(
                    if (accessibility.increaseContrast) {
                        Modifier.border(width = 1.dp, color = bandBorder, shape = Capsule())
                    } else {
                        Modifier
                    }
                )
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (components) {
                LiquidDatePickerComponents.HourAndMinute -> {
                    LiquidWheelColumn(
                        items = hours,
                        selectedIndex = time.hour.coerceIn(0, 23),
                        onSelectedIndexChange = { _, h ->
                            onTimeChange?.invoke(time.copy(hour = h))
                        },
                        itemLabel = { it.toString().padStart(2, '0') },
                        visibleCount = visibleCount,
                        itemHeight = itemHeight,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = ":",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onGlass
                    )
                    LiquidWheelColumn(
                        items = minutes,
                        selectedIndex = time.minute.coerceIn(0, 59),
                        onSelectedIndexChange = { _, m ->
                            onTimeChange?.invoke(time.copy(minute = m))
                        },
                        itemLabel = { it.toString().padStart(2, '0') },
                        visibleCount = visibleCount,
                        itemHeight = itemHeight,
                        modifier = Modifier.weight(1f)
                    )
                }

                LiquidDatePickerComponents.Date -> {
                    LiquidWheelColumn(
                        items = years,
                        selectedIndex = years.indexOf(date.year).coerceAtLeast(0),
                        onSelectedIndexChange = { _, y ->
                            val maxD = LiquidLocalDate.daysInMonth(y, date.month)
                            onDateChange(date.copy(year = y, day = date.day.coerceAtMost(maxD)))
                        },
                        itemLabel = { it.toString() },
                        visibleCount = visibleCount,
                        itemHeight = itemHeight,
                        modifier = Modifier.weight(1.2f)
                    )
                    LiquidWheelColumn(
                        items = months,
                        selectedIndex = (date.month - 1).coerceIn(0, 11),
                        onSelectedIndexChange = { _, m ->
                            val maxD = LiquidLocalDate.daysInMonth(date.year, m)
                            onDateChange(date.copy(month = m, day = date.day.coerceAtMost(maxD)))
                        },
                        itemLabel = { it.toString().padStart(2, '0') },
                        visibleCount = visibleCount,
                        itemHeight = itemHeight,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidWheelColumn(
                        items = days,
                        selectedIndex = (date.day - 1).coerceIn(0, days.lastIndex),
                        onSelectedIndexChange = { _, d ->
                            onDateChange(date.copy(day = d))
                        },
                        itemLabel = { it.toString().padStart(2, '0') },
                        visibleCount = visibleCount,
                        itemHeight = itemHeight,
                        modifier = Modifier.weight(1f)
                    )
                }

                LiquidDatePickerComponents.DateAndTime -> {
                    LiquidWheelColumn(
                        items = months,
                        selectedIndex = (date.month - 1).coerceIn(0, 11),
                        onSelectedIndexChange = { _, m ->
                            val maxD = LiquidLocalDate.daysInMonth(date.year, m)
                            onDateChange(date.copy(month = m, day = date.day.coerceAtMost(maxD)))
                        },
                        itemLabel = { it.toString().padStart(2, '0') },
                        visibleCount = visibleCount,
                        itemHeight = itemHeight,
                        modifier = Modifier.weight(0.9f)
                    )
                    LiquidWheelColumn(
                        items = days,
                        selectedIndex = (date.day - 1).coerceIn(0, days.lastIndex),
                        onSelectedIndexChange = { _, d ->
                            onDateChange(date.copy(day = d))
                        },
                        itemLabel = { it.toString().padStart(2, '0') },
                        visibleCount = visibleCount,
                        itemHeight = itemHeight,
                        modifier = Modifier.weight(0.9f)
                    )
                    LiquidWheelColumn(
                        items = hours,
                        selectedIndex = time.hour.coerceIn(0, 23),
                        onSelectedIndexChange = { _, h ->
                            onTimeChange?.invoke(time.copy(hour = h))
                        },
                        itemLabel = { it.toString().padStart(2, '0') },
                        visibleCount = visibleCount,
                        itemHeight = itemHeight,
                        modifier = Modifier.weight(0.9f)
                    )
                    Text(
                        text = ":",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onGlass
                    )
                    LiquidWheelColumn(
                        items = minutes,
                        selectedIndex = time.minute.coerceIn(0, 59),
                        onSelectedIndexChange = { _, m ->
                            onTimeChange?.invoke(time.copy(minute = m))
                        },
                        itemLabel = { it.toString().padStart(2, '0') },
                        visibleCount = visibleCount,
                        itemHeight = itemHeight,
                        modifier = Modifier.weight(0.9f)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiquidGraphicalDatePicker(
    date: LiquidLocalDate,
    onDateChange: (LiquidLocalDate) -> Unit,
    time: LiquidLocalTime,
    onTimeChange: ((LiquidLocalTime) -> Unit)?,
    components: LiquidDatePickerComponents,
    backdrop: Backdrop,
    surfaceStyle: LiquidGlassStyle?,
    monthYearHeader: (@Composable (year: Int, month: Int) -> Unit)? = null,
    weekdayHeader: (@Composable (dayOfWeek: Int) -> Unit)? = null,
    timeLabel: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val resolvedStyle = surfaceStyle ?: LiquidGlassDefaults.frosted(isDark = isDark)

    LiquidGlassSurface(
        modifier = modifier.widthIn(max = 340.dp).fillMaxWidth(),
        backdrop = backdrop,
        shape = RoundedRectangle(26.dp),
        style = resolvedStyle,
        contentColor = scheme.onGlass,
        accessibility = accessibility,
        isolateBackdrop = true
    ) {
        LiquidDatePickerContent(
            date = date,
            onDateChange = onDateChange,
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            time = time,
            onTimeChange = onTimeChange,
            style = LiquidDatePickerStyle.Graphical,
            components = components,
            monthYearHeader = monthYearHeader,
            weekdayHeader = weekdayHeader,
            timeLabel = timeLabel
        )
    }
}

@Composable
private fun LiquidGraphicalDatePickerContent(
    date: LiquidLocalDate,
    onDateChange: (LiquidLocalDate) -> Unit,
    time: LiquidLocalTime,
    onTimeChange: ((LiquidLocalTime) -> Unit)?,
    components: LiquidDatePickerComponents,
    monthYearHeader: (@Composable (year: Int, month: Int) -> Unit)? = null,
    weekdayHeader: (@Composable (dayOfWeek: Int) -> Unit)? = null,
    timeLabel: (@Composable () -> Unit)? = null
) {
    val scheme = LocalLiquidColorScheme.current
    val haptics = LocalLiquidHapticsController.current
    val showDate = components == LiquidDatePickerComponents.Date || components == LiquidDatePickerComponents.DateAndTime
    val showTime = components == LiquidDatePickerComponents.HourAndMinute || components == LiquidDatePickerComponents.DateAndTime
    var displayYear by remember(date.year) { mutableStateOf(date.year) }
    var displayMonth by remember(date.month) { mutableStateOf(date.month) }

    val shiftMonth = { delta: Int ->
        haptics.perform(LiquidHapticSource.DatePicker, LiquidSensoryFeedback.Selection)
        val next = LiquidLocalDate(displayYear, displayMonth, 1).plusMonths(delta)
        displayYear = next.year
        displayMonth = next.month
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (showDate) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (monthYearHeader != null) {
                    monthYearHeader(displayYear, displayMonth)
                } else {
                    Text(
                        text = "${LiquidLocalDate.monthName(displayMonth)} $displayYear",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onGlass
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LiquidIconButton(
                        onClick = { shiftMonth(-1) },
                        style = LiquidButtonStyle.Glass,
                        size = 32.dp
                    ) {
                        LiquidGlyphChevronLeft(size = 16.dp)
                    }
                    LiquidIconButton(
                        onClick = { shiftMonth(1) },
                        style = LiquidButtonStyle.Glass,
                        size = 32.dp
                    ) {
                        LiquidGlyphChevronRight(size = 16.dp)
                    }
                }
            }

            val weekdays = listOf("S", "M", "T", "W", "T", "F", "S")
            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEachIndexed { dayIndex, dayName ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        if (weekdayHeader != null) {
                            weekdayHeader(dayIndex)
                        } else {
                            Text(
                                text = dayName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onGlassSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            val firstDow = LiquidLocalDate.dayOfWeek(displayYear, displayMonth, 1)
            val daysCount = LiquidLocalDate.daysInMonth(displayYear, displayMonth)
            // Always keep 6 week rows (42 cells) like iOS UIDatePicker/DatePicker(.graphical)
            // so switching months never causes the surface height to jump.
            val weekRows = 6
            val rowHeight = 36.dp
            val selectedSize = 34.dp
            val selectedTextColor = if (scheme.accent.luminance() > 0.62f) Color.Black.copy(alpha = 0.88f) else Color.White

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                for (rowIdx in 0 until weekRows) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (colIdx in 0 until 7) {
                            val cellIdx = rowIdx * 7 + colIdx
                            val dayNum = cellIdx - firstDow + 1
                            if (dayNum in 1..daysCount) {
                                val isSelected = date.year == displayYear && date.month == displayMonth && date.day == dayNum
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(rowHeight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(selectedSize)
                                            .clip(CircleShape)
                                            .background(if (isSelected) scheme.accent else Color.Transparent)
                                            .clickable {
                                                haptics.perform(LiquidHapticSource.DatePicker, LiquidSensoryFeedback.Selection)
                                                onDateChange(LiquidLocalDate(displayYear, displayMonth, dayNum))
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayNum.toString(),
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) selectedTextColor else scheme.onGlass
                                        )
                                    }
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f).height(rowHeight))
                            }
                        }
                    }
                }
            }
        }

        if (showTime && onTimeChange != null) {
            if (showDate) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(scheme.onGlassSecondary.copy(alpha = 0.16f))
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (timeLabel != null) {
                    timeLabel()
                } else {
                    Text(
                        text = "Time",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = scheme.onGlass
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = time.format24h(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onGlass,
                        modifier = Modifier.width(48.dp),
                        textAlign = TextAlign.Center
                    )
                    LiquidStepper(
                        value = time.hour,
                        onValueChange = { onTimeChange(time.copy(hour = it)) },
                        valueRange = 0..23,
                        wraps = true
                    )
                    LiquidStepper(
                        value = time.minute,
                        onValueChange = { onTimeChange(time.copy(minute = it)) },
                        valueRange = 0..59,
                        step = 5,
                        wraps = true
                    )
                }
            }
        }
    }
}
