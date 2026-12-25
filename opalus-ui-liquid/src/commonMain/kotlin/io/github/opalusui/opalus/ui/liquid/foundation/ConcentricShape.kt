package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Computes the concentric inner corner radius according to Apple HIG geometry:
 * `R_inner = max(minRadius, outerRadius - inset)`.
 */
fun concentricCornerRadius(
    outerRadius: Dp,
    inset: Dp,
    minRadius: Dp = 0.dp
): Dp = (outerRadius - inset).coerceAtLeast(minRadius)

private class ConcentricCornerSize(
    private val outerCornerRadius: Dp,
    private val inset: Dp,
    private val minCornerRadius: Dp
) : CornerSize {
    override fun toPx(shapeSize: Size, density: Density): Float {
        val rawPx = with(density) {
            concentricCornerRadius(outerCornerRadius, inset, minCornerRadius).toPx()
        }
        val maxPx = (shapeSize.minDimension / 2f).coerceAtLeast(0f)
        return rawPx.coerceIn(0f, maxPx)
    }
}

/**
 * A [CornerBasedShape] whose corner radius tracks an enclosing container's corner radius
 * minus the layout [inset], ensuring nested Liquid Glass surfaces stay visually concentric.
 *
 * Extending [CornerBasedShape] keeps it hardware-accelerated with Kyant Backdrop SDF lensing.
 */
@Immutable
class ConcentricRoundedShape(
    val outerCornerRadius: Dp,
    val inset: Dp = 0.dp,
    val minCornerRadius: Dp = 4.dp
) : CornerBasedShape(
    topStart = ConcentricCornerSize(outerCornerRadius, inset, minCornerRadius),
    topEnd = ConcentricCornerSize(outerCornerRadius, inset, minCornerRadius),
    bottomEnd = ConcentricCornerSize(outerCornerRadius, inset, minCornerRadius),
    bottomStart = ConcentricCornerSize(outerCornerRadius, inset, minCornerRadius)
) {
    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize
    ): CornerBasedShape = this

    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection
    ): Outline {
        if (size.width <= 0f || size.height <= 0f) {
            return Outline.Rectangle(Rect.Zero)
        }
        val r = topStart.coerceIn(0f, size.minDimension / 2f)
        return Outline.Rounded(
            RoundRect(
                left = 0f,
                top = 0f,
                right = size.width,
                bottom = size.height,
                cornerRadius = CornerRadius(r, r)
            )
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ConcentricRoundedShape) return false
        return outerCornerRadius == other.outerCornerRadius &&
            inset == other.inset &&
            minCornerRadius == other.minCornerRadius
    }

    override fun hashCode(): Int {
        var result = outerCornerRadius.hashCode()
        result = 31 * result + inset.hashCode()
        result = 31 * result + minCornerRadius.hashCode()
        return result
    }

    override fun toString(): String =
        "ConcentricRoundedShape(outerCornerRadius=$outerCornerRadius, inset=$inset, minCornerRadius=$minCornerRadius)"
}
