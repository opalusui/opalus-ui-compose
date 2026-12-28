package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Lightweight, zero-dependency SF-Symbols-inspired rounded vector glyphs drawn with [Canvas],
 * keeping `opalus-ui-liquid` free of heavy `material-icons-extended` dependencies.
 */
@Composable
internal fun LiquidGlyphChevronLeft(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.58f, h * 0.24f)
            lineTo(w * 0.36f, h * 0.50f)
            lineTo(w * 0.58f, h * 0.76f)
        }
        drawPath(path, tint, style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun LiquidGlyphChevronRight(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.42f, h * 0.24f)
            lineTo(w * 0.64f, h * 0.50f)
            lineTo(w * 0.42f, h * 0.76f)
        }
        drawPath(path, tint, style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun LiquidGlyphUnfoldMore(
    modifier: Modifier = Modifier,
    size: Dp = 15.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.105f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val top = Path().apply {
            moveTo(w * 0.30f, h * 0.38f)
            lineTo(w * 0.50f, h * 0.18f)
            lineTo(w * 0.70f, h * 0.38f)
        }
        val bottom = Path().apply {
            moveTo(w * 0.30f, h * 0.62f)
            lineTo(w * 0.50f, h * 0.82f)
            lineTo(w * 0.70f, h * 0.62f)
        }
        drawPath(top, tint, style = stroke)
        drawPath(bottom, tint, style = stroke)
    }
}

@Composable
internal fun LiquidGlyphClose(
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.5f
        val half = this.size.minDimension * 0.25f
        val sw = this.size.minDimension * 0.135f
        drawLine(tint, Offset(cx - half, cy - half), Offset(cx + half, cy + half), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(cx + half, cy - half), Offset(cx - half, cy + half), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
internal fun LiquidGlyphCheck(
    modifier: Modifier = Modifier,
    size: Dp = 15.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.20f, h * 0.52f)
            lineTo(w * 0.42f, h * 0.74f)
            lineTo(w * 0.82f, h * 0.28f)
        }
        drawPath(path, tint, style = Stroke(width = w * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun LiquidGlyphArrowUp(
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.12f
        drawLine(tint, Offset(w * 0.5f, h * 0.80f), Offset(w * 0.5f, h * 0.22f), strokeWidth = sw, cap = StrokeCap.Round)
        val head = Path().apply {
            moveTo(w * 0.26f, h * 0.44f)
            lineTo(w * 0.50f, h * 0.20f)
            lineTo(w * 0.74f, h * 0.44f)
        }
        drawPath(head, tint, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun LiquidGlyphArrowDown(
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.12f
        drawLine(tint, Offset(w * 0.5f, h * 0.20f), Offset(w * 0.5f, h * 0.78f), strokeWidth = sw, cap = StrokeCap.Round)
        val head = Path().apply {
            moveTo(w * 0.26f, h * 0.56f)
            lineTo(w * 0.50f, h * 0.80f)
            lineTo(w * 0.74f, h * 0.56f)
        }
        drawPath(head, tint, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun LiquidGlyphSearch(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.105f
        val r = w * 0.28f
        val cx = w * 0.44f
        val cy = h * 0.44f
        drawCircle(tint, radius = r, center = Offset(cx, cy), style = Stroke(width = sw))
        drawLine(tint, Offset(cx + r * 0.72f, cy + r * 0.72f), Offset(w * 0.84f, h * 0.84f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
internal fun LiquidGlyphSidebar(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.085f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.12f, h * 0.20f),
            size = Size(w * 0.76f, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
            style = Stroke(width = sw)
        )
        drawLine(tint, Offset(w * 0.38f, h * 0.22f), Offset(w * 0.38f, h * 0.78f), strokeWidth = sw)
        drawLine(tint, Offset(w * 0.21f, h * 0.36f), Offset(w * 0.30f, h * 0.36f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.21f, h * 0.50f), Offset(w * 0.30f, h * 0.50f), strokeWidth = sw * 0.9f, cap = StrokeCap.Round)
    }
}

@Composable
fun LiquidGlyphInbox(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 20f
        val stroke = Stroke(1.6f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(1.5f * u, 10.5f * u)
            lineTo(4.5f * u, 4 * u)
            lineTo(15.5f * u, 4 * u)
            lineTo(18.5f * u, 10.5f * u)
            lineTo(18.5f * u, 15 * u)
            quadraticTo(18.5f * u, 16.5f * u, 17 * u, 16.5f * u)
            lineTo(3 * u, 16.5f * u)
            quadraticTo(1.5f * u, 16.5f * u, 1.5f * u, 15 * u)
            close()
            moveTo(1.5f * u, 10.5f * u)
            lineTo(6.5f * u, 10.5f * u)
            cubicTo(7 * u, 14.5f * u, 13 * u, 14.5f * u, 13.5f * u, 10.5f * u)
            lineTo(18.5f * u, 10.5f * u)
        }
        drawPath(path, tint, style = stroke)
    }
}

@Composable
fun LiquidGlyphSettings(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier.size(size)) {
        val u = this.size.minDimension / 20f
        val stroke = Stroke(1.6f * u)
        drawCircle(tint, 6.6f * u, style = stroke)
        drawCircle(tint, 2.8f * u, style = stroke)
        repeat(8) { tooth ->
            rotate(tooth * 45f) {
                drawLine(tint, Offset(10 * u, 3 * u), Offset(10 * u, 1.9f * u), 2.4f * u, StrokeCap.Round)
            }
        }
    }
}

@Composable
fun LiquidGlyphInfo(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.09f
        drawCircle(tint, radius = w * 0.40f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = sw))
        drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.5f, h * 0.32f))
        drawLine(tint, Offset(w * 0.5f, h * 0.46f), Offset(w * 0.5f, h * 0.70f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
internal fun LiquidGlyphCheckCircle(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.09f
        drawCircle(tint, radius = w * 0.40f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = sw))
        val path = Path().apply {
            moveTo(w * 0.31f, h * 0.52f)
            lineTo(w * 0.44f, h * 0.65f)
            lineTo(w * 0.69f, h * 0.37f)
        }
        drawPath(path, tint, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun LiquidGlyphWarning(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.09f
        val tri = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            lineTo(w * 0.88f, h * 0.82f)
            lineTo(w * 0.12f, h * 0.82f)
            close()
        }
        drawPath(tri, tint, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(tint, Offset(w * 0.5f, h * 0.38f), Offset(w * 0.5f, h * 0.58f), strokeWidth = sw, cap = StrokeCap.Round)
        drawCircle(tint, radius = w * 0.055f, center = Offset(w * 0.5f, h * 0.70f))
    }
}

@Composable
internal fun LiquidGlyphLightbulb(
    modifier: Modifier = Modifier,
    size: Dp = 19.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.09f
        drawCircle(tint, radius = w * 0.27f, center = Offset(w * 0.5f, h * 0.40f), style = Stroke(width = sw))
        drawLine(tint, Offset(w * 0.38f, h * 0.72f), Offset(w * 0.62f, h * 0.72f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.42f, h * 0.84f), Offset(w * 0.58f, h * 0.84f), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

@Composable
internal fun LiquidGlyphOpenInNew(
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.11f
        drawLine(tint, Offset(w * 0.28f, h * 0.72f), Offset(w * 0.74f, h * 0.26f), strokeWidth = sw, cap = StrokeCap.Round)
        val corner = Path().apply {
            moveTo(w * 0.44f, h * 0.24f)
            lineTo(w * 0.76f, h * 0.24f)
            lineTo(w * 0.76f, h * 0.56f)
        }
        drawPath(corner, tint, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun LiquidGlyphShare(
    modifier: Modifier = Modifier,
    size: Dp = 15.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.10f
        drawLine(tint, Offset(w * 0.5f, h * 0.56f), Offset(w * 0.5f, h * 0.16f), strokeWidth = sw, cap = StrokeCap.Round)
        val arrow = Path().apply {
            moveTo(w * 0.32f, h * 0.34f)
            lineTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.68f, h * 0.34f)
        }
        drawPath(arrow, tint, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val tray = Path().apply {
            moveTo(w * 0.22f, h * 0.48f)
            lineTo(w * 0.22f, h * 0.80f)
            lineTo(w * 0.78f, h * 0.80f)
            lineTo(w * 0.78f, h * 0.48f)
        }
        drawPath(tray, tint, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun LiquidGlyphEdit(
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.105f
        val body = Path().apply {
            moveTo(w * 0.20f, h * 0.80f)
            lineTo(w * 0.26f, h * 0.58f)
            lineTo(w * 0.68f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.32f)
            lineTo(w * 0.42f, h * 0.74f)
            close()
        }
        drawPath(body, tint, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
internal fun LiquidGlyphPaste(
    modifier: Modifier = Modifier,
    size: Dp = 15.dp,
    tint: Color = LocalContentColor.current
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.095f
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.20f, h * 0.22f),
            size = Size(w * 0.60f, h * 0.64f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = Stroke(width = sw)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.36f, h * 0.12f),
            size = Size(w * 0.28f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(width = sw)
        )
    }
}
