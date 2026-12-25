package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Scroll edge transition style aligned with SwiftUI `ScrollEdgeEffectStyle`.
 */
enum class LiquidScrollEdgeStyle {
    Automatic,
    Soft,
    Hard,
    Hidden
}

/**
 * Edges that can display a [liquidScrollEdgeEffect].
 */
enum class LiquidScrollEdge {
    Top,
    Bottom,
    Start,
    End
}

/**
 * Renders a smooth offscreen alpha fade (`Soft`/`Automatic`) or a crisp translucent boundary band
 * with hairline divider (`Hard`) along selected container [edges], matching iOS 26/27 scroll-edge
 * behavior beneath floating chrome without slicing lines of text abruptly.
 */
fun Modifier.liquidScrollEdgeEffect(
    style: LiquidScrollEdgeStyle = LiquidScrollEdgeStyle.Soft,
    edges: Set<LiquidScrollEdge> = setOf(LiquidScrollEdge.Top, LiquidScrollEdge.Bottom),
    extent: Dp = 48.dp,
    edgeColor: Color = Color.Transparent,
    dividerColor: Color = Color.Black.copy(alpha = 0.12f)
): Modifier {
    if (style == LiquidScrollEdgeStyle.Hidden || edges.isEmpty()) {
        return this
    }

    val isHard = style == LiquidScrollEdgeStyle.Hard
    if (isHard) {
        return this.drawWithContent {
            drawContent()
            val extentPx = extent.toPx().coerceAtLeast(0f)
            if (extentPx <= 0.5f) return@drawWithContent

            val effectiveColor = if (edgeColor == Color.Transparent) {
                Color.Black.copy(alpha = 0.12f)
            } else {
                edgeColor
            }
            val hairlinePx = 0.75.dp.toPx()

            if (LiquidScrollEdge.Top in edges) {
                val h = extentPx.coerceAtMost(size.height)
                drawRect(color = effectiveColor, topLeft = Offset.Zero, size = Size(size.width, h))
                drawLine(dividerColor, Offset(0f, h), Offset(size.width, h), strokeWidth = hairlinePx)
            }
            if (LiquidScrollEdge.Bottom in edges) {
                val h = extentPx.coerceAtMost(size.height)
                val topY = size.height - h
                drawRect(color = effectiveColor, topLeft = Offset(0f, topY), size = Size(size.width, h))
                drawLine(dividerColor, Offset(0f, topY), Offset(size.width, topY), strokeWidth = hairlinePx)
            }
            if (LiquidScrollEdge.Start in edges) {
                val w = extentPx.coerceAtMost(size.width)
                drawRect(color = effectiveColor, topLeft = Offset.Zero, size = Size(w, size.height))
                drawLine(dividerColor, Offset(w, 0f), Offset(w, size.height), strokeWidth = hairlinePx)
            }
            if (LiquidScrollEdge.End in edges) {
                val w = extentPx.coerceAtMost(size.width)
                val leftX = size.width - w
                drawRect(color = effectiveColor, topLeft = Offset(leftX, 0f), size = Size(w, size.height))
                drawLine(dividerColor, Offset(leftX, 0f), Offset(leftX, size.height), strokeWidth = hairlinePx)
            }
        }
    }

    // Soft / Automatic: dissolve scrolled content smoothly into whatever sits behind it via DstIn alpha mask
    return this
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            val extentPx = extent.toPx().coerceAtLeast(0f)
            if (extentPx <= 0.5f) return@drawWithContent

            if (LiquidScrollEdge.Top in edges) {
                val h = extentPx.coerceAtMost(size.height)
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.24f to Color.Transparent,
                        0.62f to Color.Black.copy(alpha = 0.50f),
                        1.0f to Color.Black,
                        startY = 0f,
                        endY = h
                    ),
                    topLeft = Offset.Zero,
                    size = Size(size.width, h),
                    blendMode = BlendMode.DstIn
                )
            }
            if (LiquidScrollEdge.Bottom in edges) {
                val h = extentPx.coerceAtMost(size.height)
                val topY = size.height - h
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color.Black,
                        0.38f to Color.Black.copy(alpha = 0.50f),
                        0.76f to Color.Transparent,
                        1.0f to Color.Transparent,
                        startY = topY,
                        endY = size.height
                    ),
                    topLeft = Offset(0f, topY),
                    size = Size(size.width, h),
                    blendMode = BlendMode.DstIn
                )
            }
            if (LiquidScrollEdge.Start in edges) {
                val w = extentPx.coerceAtMost(size.width)
                drawRect(
                    brush = Brush.horizontalGradient(
                        0.0f to Color.Transparent,
                        0.24f to Color.Transparent,
                        0.62f to Color.Black.copy(alpha = 0.50f),
                        1.0f to Color.Black,
                        startX = 0f,
                        endX = w
                    ),
                    topLeft = Offset.Zero,
                    size = Size(w, size.height),
                    blendMode = BlendMode.DstIn
                )
            }
            if (LiquidScrollEdge.End in edges) {
                val w = extentPx.coerceAtMost(size.width)
                val leftX = size.width - w
                drawRect(
                    brush = Brush.horizontalGradient(
                        0.0f to Color.Black,
                        0.38f to Color.Black.copy(alpha = 0.50f),
                        0.76f to Color.Transparent,
                        1.0f to Color.Transparent,
                        startX = leftX,
                        endX = size.width
                    ),
                    topLeft = Offset(leftX, 0f),
                    size = Size(w, size.height),
                    blendMode = BlendMode.DstIn
                )
            }
        }
}
