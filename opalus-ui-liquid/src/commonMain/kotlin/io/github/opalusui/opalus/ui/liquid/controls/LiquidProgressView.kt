package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme

enum class LiquidProgressStyle {
    /** Horizontal capsule progress bar matching SwiftUI `.progressViewStyle(.linear)`. */
    Linear,

    /** Circular ring indicator matching SwiftUI `.progressViewStyle(.circular)`. */
    Circular
}

@Immutable
data class LiquidProgressColors(
    val indicatorColor: Color,
    val trackColor: Color
)

object LiquidProgressDefaults {
    @Composable
    fun colors(
        isDark: Boolean = LiquidTheme.isDark,
        tint: Color = LocalLiquidColorScheme.current.accent,
        trackColor: Color = if (!isDark) Color(0xFF787880).copy(alpha = 0.16f) else Color.White.copy(alpha = 0.18f)
    ): LiquidProgressColors = LiquidProgressColors(
        indicatorColor = tint,
        trackColor = trackColor
    )
}

internal fun normalizeProgress(progress: Float?): Float? = progress?.coerceIn(0f, 1f)

/**
 * SwiftUI-aligned `ProgressView` supporting both Linear and Circular styles,
 * determinate (`progress != null`) and indeterminate (`progress == null`) states,
 * full RGB `tint`, and an optional floating Liquid Glass platter (`inGlassPlatter`).
 */
/**
 * Determinate progress overload aligned with SwiftUI `ProgressView(value:total:)`.
 */
@Composable
fun LiquidProgressView(
    value: Float,
    total: Float,
    modifier: Modifier = Modifier,
    style: LiquidProgressStyle = LiquidProgressStyle.Linear,
    tint: Color = Color.Unspecified,
    colors: LiquidProgressColors = LiquidProgressDefaults.colors(
        tint = if (tint != Color.Unspecified) tint else LocalLiquidColorScheme.current.accent
    ),
    trackHeight: Dp = 6.dp,
    circularSize: Dp = 36.dp,
    strokeWidth: Dp = 3.5.dp,
    inGlassPlatter: Boolean = false,
    surfaceStyle: LiquidGlassStyle? = null,
    label: (@Composable () -> Unit)? = null,
    currentValueLabel: (@Composable () -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    val fraction = if (total > 0f && value.isFinite() && total.isFinite()) {
        (value / total).coerceIn(0f, 1f)
    } else {
        0f
    }
    LiquidProgressView(
        progress = fraction,
        modifier = modifier,
        style = style,
        tint = tint,
        colors = colors,
        trackHeight = trackHeight,
        circularSize = circularSize,
        strokeWidth = strokeWidth,
        inGlassPlatter = inGlassPlatter,
        surfaceStyle = surfaceStyle,
        label = label,
        currentValueLabel = currentValueLabel,
        backdrop = backdrop
    )
}

@Composable
fun LiquidProgressView(
    progress: Float? = null,
    modifier: Modifier = Modifier,
    style: LiquidProgressStyle = LiquidProgressStyle.Linear,
    tint: Color = Color.Unspecified,
    colors: LiquidProgressColors = LiquidProgressDefaults.colors(
        tint = if (tint != Color.Unspecified) tint else LocalLiquidColorScheme.current.accent
    ),
    trackHeight: Dp = 6.dp,
    circularSize: Dp = 36.dp,
    strokeWidth: Dp = 3.5.dp,
    inGlassPlatter: Boolean = false,
    surfaceStyle: LiquidGlassStyle? = null,
    label: (@Composable () -> Unit)? = null,
    currentValueLabel: (@Composable () -> Unit)? = null,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    val normalized = normalizeProgress(progress)
    val animatedProgressState = animateFloatAsState(
        targetValue = normalized ?: 0f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 320f, visibilityThreshold = 0.001f),
        label = "LiquidProgressValue"
    )
    val indeterminatePhaseState = if (normalized == null) {
        val infiniteTransition = rememberInfiniteTransition(label = "LiquidProgressIndeterminate")
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1250, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "LiquidProgressPhase"
        )
    } else {
        null
    }

    val semanticsMod = Modifier.semantics {
        progressBarRangeInfo = if (normalized != null) {
            ProgressBarRangeInfo(current = normalized, range = 0f..1f)
        } else {
            ProgressBarRangeInfo.Indeterminate
        }
    }

    val indicatorContent: @Composable () -> Unit = {
        when (style) {
            LiquidProgressStyle.Linear -> {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(trackHeight)
                ) {
                    val corner = CornerRadius(size.height / 2f, size.height / 2f)
                    drawRoundRect(
                        color = colors.trackColor,
                        cornerRadius = corner
                    )
                    if (normalized != null) {
                        val fillW = (size.width * animatedProgressState.value.coerceIn(0f, 1f))
                        if (fillW > 0.5f) {
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    0.0f to colors.indicatorColor,
                                    1.0f to colors.indicatorColor.copy(alpha = 0.88f)
                                ),
                                size = Size(fillW, size.height),
                                cornerRadius = corner
                            )
                        }
                    } else {
                        val segW = size.width * 0.34f
                        val phase = indeterminatePhaseState?.value ?: 0f
                        val startX = -segW + (size.width + segW) * phase
                        val clampedStart = startX.coerceIn(0f, size.width)
                        val clampedEnd = (startX + segW).coerceIn(0f, size.width)
                        val drawW = (clampedEnd - clampedStart).coerceAtLeast(0f)
                        if (drawW > 0.5f) {
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    0.0f to colors.indicatorColor.copy(alpha = 0.35f),
                                    0.5f to colors.indicatorColor,
                                    1.0f to colors.indicatorColor.copy(alpha = 0.35f),
                                    startX = clampedStart,
                                    endX = clampedEnd
                                ),
                                topLeft = Offset(clampedStart, 0f),
                                size = Size(drawW, size.height),
                                cornerRadius = corner
                            )
                        }
                    }
                }
            }

            LiquidProgressStyle.Circular -> {
                Canvas(modifier = Modifier.size(circularSize)) {
                    val strokePx = strokeWidth.toPx()
                    val inset = strokePx / 2f
                    val arcSize = Size(
                        (size.width - strokePx).coerceAtLeast(1f),
                        (size.height - strokePx).coerceAtLeast(1f)
                    )
                    drawArc(
                        color = colors.trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round)
                    )
                    if (normalized != null) {
                        val sweep = 360f * animatedProgressState.value.coerceIn(0f, 1f)
                        if (sweep > 0.5f) {
                            drawArc(
                                color = colors.indicatorColor,
                                startAngle = -90f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                    } else {
                        val startAngle = (indeterminatePhaseState?.value ?: 0f) * 360f - 90f
                        drawArc(
                            color = colors.indicatorColor,
                            startAngle = startAngle,
                            sweepAngle = 105f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }
    }

    val fullContent: @Composable () -> Unit = {
        if (label != null || currentValueLabel != null) {
            Column(
                horizontalAlignment = if (style == LiquidProgressStyle.Circular) Alignment.CenterHorizontally else Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (style == LiquidProgressStyle.Linear) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box { label?.invoke() }
                        Box { currentValueLabel?.invoke() }
                    }
                    indicatorContent()
                } else {
                    indicatorContent()
                    label?.invoke()
                    currentValueLabel?.invoke()
                }
            }
        } else {
            indicatorContent()
        }
    }

    if (inGlassPlatter) {
        val platterShape = if (style == LiquidProgressStyle.Circular && label == null && currentValueLabel == null) {
            CircleShape
        } else {
            com.kyant.shapes.Capsule()
        }
        LiquidGlassSurface(
            modifier = modifier.then(semanticsMod),
            backdrop = backdrop,
            shape = platterShape,
            style = surfaceStyle ?: LiquidGlassDefaults.regular(isDark = LiquidTheme.isDark)
        ) {
            Box(
                modifier = Modifier.padding(
                    horizontal = if (style == LiquidProgressStyle.Linear) 14.dp else 10.dp,
                    vertical = 10.dp
                ),
                contentAlignment = Alignment.Center
            ) {
                fullContent()
            }
        }
    } else {
        Box(
            modifier = modifier.then(semanticsMod),
            contentAlignment = Alignment.Center
        ) {
            fullContent()
        }
    }
}
