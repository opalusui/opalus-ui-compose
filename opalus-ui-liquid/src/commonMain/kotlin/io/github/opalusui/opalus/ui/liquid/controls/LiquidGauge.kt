package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Visual gauge styles aligned with SwiftUI `GaugeStyle`.
 */
enum class LiquidGaugeStyle {
    /** Horizontal capacity bar with optional min/max/current labels (`.linearCapacity`). */
    LinearCapacity,

    /** Open 270° circular dial with glowing indicator dot (`.accessoryCircular`). */
    AccessoryCircular,

    /** Closed 360° capacity ring with centered current value label (`.accessoryCircularCapacity`). */
    AccessoryCircularCapacity
}

/**
 * Value-in-range indicator aligned with SwiftUI `Gauge` on iOS 26/27.
 * Supports single RGB `tint` or multi-stop `gradientColors`, spring value animation,
 * `currentValueLabel`, `minimumValueLabel`, `maximumValueLabel`, and optional floating Liquid Glass platter.
 */
@Composable
fun LiquidGauge(
    value: Float,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    style: LiquidGaugeStyle = LiquidGaugeStyle.AccessoryCircular,
    tint: Color = Color.Unspecified,
    gradientColors: List<Color> = emptyList(),
    size: Dp = 68.dp,
    strokeWidth: Dp = 7.dp,
    inGlassPlatter: Boolean = true,
    surfaceStyle: LiquidGlassStyle? = null,
    label: (@Composable () -> Unit)? = null,
    currentValueLabel: (@Composable () -> Unit)? = null,
    minimumValueLabel: (@Composable () -> Unit)? = null,
    maximumValueLabel: (@Composable () -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    val isDark = LiquidTheme.isDark
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val span = (valueRange.endInclusive - valueRange.start).takeIf { it > 0.0001f } ?: 1f
    val normalizedTarget = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val springFractionState = animateFloatAsState(
        targetValue = normalizedTarget,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f),
        label = "LiquidGaugeValue"
    )
    // Only recompose default percentage Text when the integer percent changes; Canvas reads directly in draw phase.
    val displayPercentState = remember {
        derivedStateOf { (springFractionState.value.coerceIn(0f, 1f) * 100f).toInt() }
    }
    val activeTint = if (tint != Color.Unspecified) tint else scheme.accent
    val gaugeBrush = remember(gradientColors, activeTint, style) {
        val stops = if (gradientColors.size >= 2) gradientColors else listOf(activeTint, activeTint)
        if (style == LiquidGaugeStyle.LinearCapacity) Brush.horizontalGradient(stops) else Brush.sweepGradient(stops)
    }
    val trackColor = if (!isDark) Color.Black.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.16f)

    val content: @Composable () -> Unit = {
        when (style) {
            LiquidGaugeStyle.LinearCapacity -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (label != null || currentValueLabel != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box { label?.invoke() }
                            Box { currentValueLabel?.invoke() }
                        }
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(strokeWidth)
                    ) {
                        val r = this.size.height * 0.5f
                        drawRoundRect(
                            color = trackColor,
                            cornerRadius = CornerRadius(r, r)
                        )
                        val frac = springFractionState.value.coerceIn(0f, 1f)
                        val fillW = (this.size.width * frac)
                            .coerceAtLeast(if (frac > 0f) this.size.height else 0f)
                            .coerceAtMost(this.size.width)
                        if (fillW > 0.5f) {
                            drawRoundRect(
                                brush = gaugeBrush,
                                size = Size(fillW, this.size.height),
                                cornerRadius = CornerRadius(r, r)
                            )
                        }
                    }
                    if (minimumValueLabel != null || maximumValueLabel != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box { minimumValueLabel?.invoke() }
                            Box { maximumValueLabel?.invoke() }
                        }
                    }
                }
            }

            LiquidGaugeStyle.AccessoryCircular -> {
                Box(
                    modifier = Modifier.size(size),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(size)) {
                        val sw = strokeWidth.toPx()
                        val pad = sw * 0.6f
                        val arcSize = Size(this.size.width - pad * 2f, this.size.height - pad * 2f)
                        val topLeft = Offset(pad, pad)
                        val startAngle = 135f
                        val totalSweep = 270f

                        drawArc(
                            color = trackColor,
                            startAngle = startAngle,
                            sweepAngle = totalSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = sw, cap = StrokeCap.Round)
                        )
                        val frac = springFractionState.value.coerceIn(0f, 1f)
                        drawArc(
                            brush = gaugeBrush,
                            startAngle = startAngle,
                            sweepAngle = (totalSweep * frac).coerceAtLeast(2f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = sw, cap = StrokeCap.Round)
                        )

                        // Glowing indicator dot at current value
                        val angleRad = ((startAngle + totalSweep * frac) * PI / 180.0)
                        val radius = arcSize.width * 0.5f
                        val cx = this.size.width * 0.5f + cos(angleRad).toFloat() * radius
                        val cy = this.size.height * 0.5f + sin(angleRad).toFloat() * radius
                        drawCircle(
                            color = Color.White,
                            radius = sw * 0.56f,
                            center = Offset(cx, cy)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (currentValueLabel != null) {
                            currentValueLabel()
                        } else {
                            Text(
                                text = "${displayPercentState.value}%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onGlass
                            )
                        }
                        if (label != null) {
                            label()
                        }
                    }
                }
            }

            LiquidGaugeStyle.AccessoryCircularCapacity -> {
                Box(
                    modifier = Modifier.size(size),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(size)) {
                        val sw = strokeWidth.toPx()
                        val pad = sw * 0.6f
                        val arcSize = Size(this.size.width - pad * 2f, this.size.height - pad * 2f)
                        val topLeft = Offset(pad, pad)

                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = sw)
                        )
                        val frac = springFractionState.value.coerceIn(0f, 1f)
                        drawArc(
                            brush = gaugeBrush,
                            startAngle = -90f,
                            sweepAngle = (360f * frac).coerceAtLeast(2f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = sw, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (currentValueLabel != null) {
                            currentValueLabel()
                        } else {
                            Text(
                                text = "${displayPercentState.value}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onGlass
                            )
                        }
                        if (label != null) {
                            label()
                        }
                    }
                }
            }
        }
    }

    if (inGlassPlatter) {
        val platterShape = if (style == LiquidGaugeStyle.LinearCapacity) {
            RoundedRectangle(18.dp)
        } else {
            Capsule()
        }
        LiquidGlassSurface(
            modifier = modifier,
            backdrop = backdrop,
            shape = platterShape,
            style = surfaceStyle ?: LiquidGlassDefaults.regular(isDark = isDark, interactive = false),
            contentColor = scheme.onGlass,
            accessibility = accessibility
        ) {
            Box(
                modifier = Modifier.padding(
                    horizontal = if (style == LiquidGaugeStyle.LinearCapacity) 14.dp else 10.dp,
                    vertical = if (style == LiquidGaugeStyle.LinearCapacity) 12.dp else 10.dp
                ),
                contentAlignment = Alignment.Center
            ) {
                content()
            }
        }
    } else {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            content()
        }
    }
}
