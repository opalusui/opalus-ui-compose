package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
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
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Pure KMP RGB -> HSV conversion returning `Triple(hue in 0..360, sat in 0..1, val in 0..1)`.
 */
internal fun rgbToHsv(color: Color): Triple<Float, Float, Float> {
    val r = color.red.coerceIn(0f, 1f)
    val g = color.green.coerceIn(0f, 1f)
    val b = color.blue.coerceIn(0f, 1f)
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    val hue = when {
        delta == 0f -> 0f
        max == r -> 60f * (((g - b) / delta) % 6f)
        max == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }.let { if (it < 0f) it + 360f else it }
    val sat = if (max == 0f) 0f else delta / max
    return Triple(hue, sat, max)
}

/**
 * Pure KMP HSV -> Compose [Color] conversion.
 */
internal fun hsvToColor(hue: Float, saturation: Float, value: Float, alpha: Float = 1f): Color {
    val h = ((hue % 360f) + 360f) % 360f
    val s = saturation.coerceIn(0f, 1f)
    val v = value.coerceIn(0f, 1f)
    val c = v * s
    val x = c * (1f - abs((h / 60f) % 2f - 1f))
    val m = v - c
    val (rp, gp, bp) = when {
        h < 60f -> Triple(c, x, 0f)
        h < 120f -> Triple(x, c, 0f)
        h < 180f -> Triple(0f, c, x)
        h < 240f -> Triple(0f, x, c)
        h < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(red = rp + m, green = gp + m, blue = bp + m, alpha = alpha.coerceIn(0f, 1f))
}

/**
 * Pure KMP hex formatter returning `#RRGGBB` (or `#AARRGGBB` when [includeAlpha] is `true`).
 */
internal fun colorToHex(color: Color, includeAlpha: Boolean = false): String {
    fun byteHex(v: Float): String = (v.coerceIn(0f, 1f) * 255f).roundToInt().toString(16).uppercase().padStart(2, '0')
    return if (includeAlpha) {
        "#${byteHex(color.alpha)}${byteHex(color.red)}${byteHex(color.green)}${byteHex(color.blue)}"
    } else {
        "#${byteHex(color.red)}${byteHex(color.green)}${byteHex(color.blue)}"
    }
}

val LiquidColorPresets: List<Color> = listOf(
    Color(0xFFFF3B30), Color(0xFFFF9500), Color(0xFFFFCC00), Color(0xFF34C759), Color(0xFF00C7BE), Color(0xFF30B0C7),
    Color(0xFF007AFF), Color(0xFF0A84FF), Color(0xFF5856D6), Color(0xFFAF52DE), Color(0xFFFF2D55), Color(0xFFA2845E),
    Color(0xFFFFFFFF), Color(0xFFD1D1D6), Color(0xFF8E8E93), Color(0xFF48484A), Color(0xFF1C1C1E), Color(0xFF000000)
)

/**
 * iOS 26/27 Liquid Glass color picker aligned with SwiftUI `ColorPicker`.
 *
 * Reuses [LiquidPopover], [LiquidSegmentedControl], [LiquidSlider], and [LiquidBadge] directly.
 */
/** Presentation style for [LiquidColorPicker]. */
enum class LiquidColorPickerStyle {
    /** Rainbow-ring swatch trigger that opens a [LiquidPopover] containing [LiquidColorPickerContent]. */
    Compact,

    /** Inline glass card displaying [LiquidColorPickerContent] directly without a trigger. */
    Inline
}

/** Tab mode inside [LiquidColorPickerContent]. */
enum class LiquidColorPickerMode {
    Grid,
    Spectrum,
    Sliders
}

/** Channel slider identifier inside [LiquidColorPickerContent]. */
enum class LiquidColorChannel {
    Brightness,
    Red,
    Green,
    Blue,
    Alpha
}

@Composable
private fun DefaultColorPickerTabLabel(mode: LiquidColorPickerMode, selected: Boolean) {
    Text(
        text = when (mode) {
            LiquidColorPickerMode.Grid -> "Grid"
            LiquidColorPickerMode.Spectrum -> "Spectrum"
            LiquidColorPickerMode.Sliders -> "Sliders"
        },
        fontSize = 13.sp,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        maxLines = 1
    )
}

@Composable
private fun DefaultColorChannelLabel(channel: LiquidColorChannel) {
    val scheme = LocalLiquidColorScheme.current
    Text(
        text = when (channel) {
            LiquidColorChannel.Brightness -> "Brightness"
            LiquidColorChannel.Red -> "R"
            LiquidColorChannel.Green -> "G"
            LiquidColorChannel.Blue -> "B"
            LiquidColorChannel.Alpha -> "A"
        },
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = scheme.onGlassSecondary,
        modifier = Modifier.padding(end = 2.dp)
    )
}

@Composable
fun LiquidColorPicker(
    selectedColor: Color,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    supportsOpacity: Boolean = true,
    presets: List<Color> = LiquidColorPresets,
    popoverEdge: LiquidPopoverEdge = LiquidPopoverEdge.Bottom,
    popoverOffset: DpOffset = DpOffset.Zero,
    autoFlip: Boolean = true,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    surfaceStyle: LiquidGlassStyle? = null,
    style: LiquidColorPickerStyle = LiquidColorPickerStyle.Compact,
    tabLabel: @Composable (mode: LiquidColorPickerMode, selected: Boolean) -> Unit = { mode, selected ->
        DefaultColorPickerTabLabel(mode, selected)
    },
    channelLabel: @Composable (channel: LiquidColorChannel) -> Unit = { channel ->
        DefaultColorChannelLabel(channel)
    }
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val haptics = LocalLiquidHapticsController.current

    if (style == LiquidColorPickerStyle.Inline) {
        val resolvedStyle = surfaceStyle ?: LiquidGlassDefaults.frosted(isDark = isDark)
        LiquidGlassSurface(
            modifier = modifier.widthIn(max = 300.dp).fillMaxWidth(),
            backdrop = backdrop,
            shape = RoundedRectangle(26.dp),
            style = resolvedStyle,
            contentColor = scheme.onGlass,
            accessibility = accessibility,
            isolateBackdrop = true
        ) {
            LiquidColorPickerContent(
                selectedColor = selectedColor,
                onColorChange = onColorChange,
                modifier = Modifier.padding(14.dp),
                supportsOpacity = supportsOpacity,
                presets = presets,
                tabLabel = tabLabel,
                channelLabel = channelLabel
            )
        }
        return
    }

    var expanded by remember { mutableStateOf(false) }

    val rainbowBrush = remember {
        Brush.sweepGradient(
            listOf(
                Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
            )
        )
    }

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
            minWidth = 264.dp,
            maxWidth = 300.dp,
            cornerRadius = 26.dp,
            backdrop = backdrop,
            surfaceStyle = surfaceStyle,
            trigger = {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .border(width = 3.dp, brush = rainbowBrush, shape = CircleShape)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(selectedColor)
                        .clickable {
                            haptics.perform(LiquidHapticSource.ColorPicker, LiquidSensoryFeedback.Selection)
                            expanded = !expanded
                        }
                )
            }
        ) {
            LiquidColorPickerContent(
                selectedColor = selectedColor,
                onColorChange = onColorChange,
                supportsOpacity = supportsOpacity,
                presets = presets,
                tabLabel = tabLabel,
                channelLabel = channelLabel
            )
        }
    }
}

/**
 * Trigger-free, container-free color picker content panel (Grid, Spectrum, Sliders, and hex preview).
 *
 * Embed directly inside [LiquidPopover], `SurfaceController.showLiquidPopover`, or sheets without
 * introducing a nested trigger or double glass container.
 */
@Composable
fun LiquidColorPickerContent(
    selectedColor: Color,
    onColorChange: (Color) -> Unit,
    modifier: Modifier = Modifier,
    supportsOpacity: Boolean = true,
    presets: List<Color> = LiquidColorPresets,
    tabLabel: @Composable (mode: LiquidColorPickerMode, selected: Boolean) -> Unit = { mode, selected ->
        DefaultColorPickerTabLabel(mode, selected)
    },
    channelLabel: @Composable (channel: LiquidColorChannel) -> Unit = { channel ->
        DefaultColorChannelLabel(channel)
    }
) {
    val scheme = LocalLiquidColorScheme.current
    val haptics = LocalLiquidHapticsController.current
    var tabIndex by remember { mutableStateOf(0) }
    val initialHsv = remember { rgbToHsv(selectedColor) }
    var localHue by remember { mutableFloatStateOf(initialHsv.first) }
    var localSat by remember { mutableFloatStateOf(initialHsv.second) }
    var localVal by remember { mutableFloatStateOf(initialHsv.third) }
    var lastEmittedColor by remember { mutableStateOf(selectedColor) }
    if (selectedColor != lastEmittedColor) {
        val (eh, es, ev) = rgbToHsv(selectedColor)
        if (ev > 0.001f && es > 0.001f) localHue = eh
        if (ev > 0.001f) localSat = es
        localVal = ev
        lastEmittedColor = selectedColor
    }
    val currentOnColorChange by rememberUpdatedState(onColorChange)
    val currentAlpha by rememberUpdatedState(selectedColor.alpha)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LiquidSegmentedControl(
            items = LiquidColorPickerMode.entries,
            selectedIndex = tabIndex,
            onSelectedIndexChange = { idx, _ -> tabIndex = idx },
            modifier = Modifier.fillMaxWidth(),
            itemContent = { _, mode, selected -> tabLabel(mode, selected) }
        )

        when (tabIndex) {
            0 -> {
                val columns = 6
                val rows = presets.chunked(columns)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowColors ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            rowColors.forEach { swatch ->
                                val isCurrent = abs(swatch.red - selectedColor.red) < 0.02f &&
                                    abs(swatch.green - selectedColor.green) < 0.02f &&
                                    abs(swatch.blue - selectedColor.blue) < 0.02f
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .then(
                                            if (isCurrent) {
                                                Modifier.border(2.5.dp, Color.White, CircleShape)
                                            } else {
                                                Modifier.border(0.5.dp, Color.Black.copy(alpha = 0.14f), CircleShape)
                                            }
                                        )
                                        .clickable {
                                            haptics.perform(LiquidHapticSource.ColorPicker, LiquidSensoryFeedback.Selection)
                                            onColorChange(swatch.copy(alpha = selectedColor.alpha))
                                        }
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(136.dp)
                            .graphicsLayer {
                                shape = RoundedRectangle(16.dp)
                                clip = true
                                compositingStrategy = CompositingStrategy.Offscreen
                            }
                            .pointerInput(Unit) {
                                fun updateSpectrum(pos: Offset) {
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val nextH = (pos.x / w).coerceIn(0f, 1f) * 360f
                                    val nextS = 1f - (pos.y / h).coerceIn(0f, 1f)
                                    localHue = nextH
                                    localSat = nextS
                                    val nextColor = hsvToColor(nextH, nextS, localVal, currentAlpha)
                                    lastEmittedColor = nextColor
                                    currentOnColorChange(nextColor)
                                }
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    down.consume()
                                    updateSpectrum(down.position)
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id }
                                        if (change == null || !change.pressed) break
                                        change.consume()
                                        updateSpectrum(change.position)
                                    }
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxWidth().height(136.dp)) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        Color.Red, Color.Yellow, Color.Green,
                                        Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                                    )
                                )
                            )
                            drawRect(
                                brush = Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.White)
                                )
                            )
                            val marker = Offset(
                                x = (localHue / 360f) * size.width,
                                y = (1f - localSat) * size.height
                            )
                            drawCircle(color = Color.White, radius = 10.dp.toPx(), center = marker)
                            drawCircle(color = selectedColor.copy(alpha = 1f), radius = 7.dp.toPx(), center = marker)
                        }
                    }

                    ColorChannelSlider(
                        label = { channelLabel(LiquidColorChannel.Brightness) },
                        value = localVal,
                        onValueChange = { nextV ->
                            localVal = nextV
                            val nextColor = hsvToColor(localHue, localSat, nextV, currentAlpha)
                            lastEmittedColor = nextColor
                            currentOnColorChange(nextColor)
                        },
                        tint = hsvToColor(localHue, localSat, localVal.coerceAtLeast(0.25f))
                    )
                }
            }

            else -> {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ColorChannelSlider(
                        label = { channelLabel(LiquidColorChannel.Red) },
                        value = selectedColor.red,
                        onValueChange = { onColorChange(selectedColor.copy(red = it)) },
                        tint = Color(0xFFFF3B30)
                    )
                    ColorChannelSlider(
                        label = { channelLabel(LiquidColorChannel.Green) },
                        value = selectedColor.green,
                        onValueChange = { onColorChange(selectedColor.copy(green = it)) },
                        tint = Color(0xFF34C759)
                    )
                    ColorChannelSlider(
                        label = { channelLabel(LiquidColorChannel.Blue) },
                        value = selectedColor.blue,
                        onValueChange = { onColorChange(selectedColor.copy(blue = it)) },
                        tint = Color(0xFF007AFF)
                    )
                    if (supportsOpacity) {
                        ColorChannelSlider(
                            label = { channelLabel(LiquidColorChannel.Alpha) },
                            value = selectedColor.alpha,
                            onValueChange = { onColorChange(selectedColor.copy(alpha = it)) },
                            tint = scheme.onGlassSecondary
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(selectedColor)
                    .border(0.5.dp, Color.Black.copy(alpha = 0.16f), CircleShape)
            )
            LiquidBadge(
                text = colorToHex(selectedColor, includeAlpha = false),
                tint = scheme.accent
            )
        }
    }
}

/**
 * Presents a standalone [LiquidColorPickerContent] popover directly through [SurfaceController],
 * suspending until confirmed or dismissed.
 */
suspend fun SurfaceController.showLiquidColorPicker(
    initialColor: Color,
    anchor: LiquidPopoverAnchorState? = null,
    edge: LiquidPopoverEdge = LiquidPopoverEdge.Bottom,
    morphFromTrigger: Boolean = false,
    autoFlip: Boolean = true,
    horizontalAlignment: Alignment.Horizontal? = null,
    alignment: Alignment = Alignment.Center,
    popupOffset: DpOffset = DpOffset.Zero,
    supportsOpacity: Boolean = true,
    presets: List<Color> = LiquidColorPresets,
    confirmTitle: String = "Done",
    confirmContent: (@Composable () -> Unit)? = null,
    tabLabel: @Composable (mode: LiquidColorPickerMode, selected: Boolean) -> Unit = { mode, selected ->
        DefaultColorPickerTabLabel(mode, selected)
    },
    channelLabel: @Composable (channel: LiquidColorChannel) -> Unit = { channel ->
        DefaultColorChannelLabel(channel)
    },
    onColorChange: ((Color) -> Unit)? = null,
    isDark: Boolean? = null,
    colorScheme: LiquidColorScheme? = null,
    accessibility: LiquidAccessibility = LiquidAccessibility(),
    surfaceStyle: LiquidGlassStyle? = null,
    backdrop: Backdrop? = null
): Color? = showLiquidPopover<Color>(
    anchor = anchor,
    edge = edge,
    morphFromTrigger = morphFromTrigger,
    autoFlip = autoFlip,
    horizontalAlignment = horizontalAlignment,
    alignment = alignment,
    popupOffset = popupOffset,
    minWidth = 264.dp,
    maxWidth = 300.dp,
    cornerRadius = 26.dp,
    contentPadding = PaddingValues(14.dp),
    isDark = isDark,
    colorScheme = colorScheme,
    accessibility = accessibility,
    surfaceStyle = surfaceStyle,
    backdrop = backdrop
) { dismiss ->
    var current by remember { mutableStateOf(initialColor) }
    LiquidColorPickerContent(
        selectedColor = current,
        onColorChange = { next ->
            current = next
            onColorChange?.invoke(next)
        },
        supportsOpacity = supportsOpacity,
        presets = presets,
        tabLabel = tabLabel,
        channelLabel = channelLabel
    )
    LiquidButton(
        onClick = { dismiss(current) },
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
private fun ColorChannelSlider(
    label: @Composable () -> Unit,
    value: Float,
    onValueChange: (Float) -> Unit,
    tint: Color
) {
    val scheme = LocalLiquidColorScheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        label()
        LiquidSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            tint = tint,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${(value * 255f).roundToInt()}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = scheme.onGlassSecondary,
            textAlign = TextAlign.End,
            modifier = Modifier.width(28.dp)
        )
    }
}
