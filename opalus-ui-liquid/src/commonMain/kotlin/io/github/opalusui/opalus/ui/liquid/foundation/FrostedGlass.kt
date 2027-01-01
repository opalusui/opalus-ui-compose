package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawModifierNode
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ColorMatrixColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.isRenderEffectSupported
import kotlin.math.ceil

// On the existing blur layer only: lift shadows and compress highlights while
// retaining a little more chroma through the neutral film. Alpha stays untouched.
private val frostColorFilter = ColorMatrixColorFilter(ColorMatrix().apply {
    setToSaturation(1.25f)
    for (channel in 0..2) {
        for (input in 0..2) this[channel, input] *= 0.86f
        this[channel, 4] = 10f
    }
})

private val frostSheen = Brush.verticalGradient(
    0f to Color.White.copy(alpha = 0.035f),
    0.48f to Color.Transparent,
    1f to Color.Black.copy(alpha = 0.012f)
)

internal fun Modifier.frostedGlass(
    backdrop: Backdrop,
    shape: Shape,
    fill: Color,
    border: Color,
    borderWidth: Dp = 0.5.dp,
    blur: Dp = 10.dp,
    shadow: Dp = 2.dp,
    shadowAlpha: Float = 0.14f,
    highContrast: Boolean = false,
    progress: (() -> Float)? = null,
    surfaceFillProvider: ((canBlur: Boolean) -> Color)? = null
): Modifier {
    val wantsBlur = blur > 0.dp
    val canBlur = wantsBlur && fill.alpha < 1f && backdrop !== emptyBackdrop() && isRenderEffectSupported()
    val film = if (!wantsBlur || canBlur) fill else fill.copy(alpha = fill.alpha.coerceAtLeast(0.78f))
    val edge = if (highContrast) border else border.copy(alpha = border.alpha.coerceAtMost(0.075f))
    // A projected elevation shadow can change abruptly under tiny spring transforms.
    // Draw a local shadow mask instead, so it scales with the glass.
    val effectiveShadowAlpha = shadowAlpha.coerceIn(0f, 0.18f)
    val shaded = if (shadow > 0.dp && effectiveShadowAlpha > 0.001f) {
        dropShadow(
            shape,
            Shadow(
                radius = shadow * 1.5f,
                offset = DpOffset(0.dp, shadow * 0.6f),
                color = Color.Black.copy(alpha = effectiveShadowAlpha)
            )
        )
    } else this
    if (progress == null && surfaceFillProvider == null) {
        return shaded
            .then(if (canBlur) FrostedSample(backdrop, shape, blur, null) else Modifier)
            .background(film, shape)
            .then(if (wantsBlur) Modifier.background(frostSheen, shape) else Modifier)
            .then(if (borderWidth > 0.dp && edge.alpha > 0f) Modifier.border(borderWidth, edge, shape) else Modifier)
    }
    val fillPath = Path()
    val borderPath = Path()
    return shaded
        .then(if (canBlur) FrostedSample(backdrop, shape, blur, progress) else Modifier)
        .drawWithCache {
            fillPath.reset()
            fillPath.addOutline(shape.createOutline(size, layoutDirection, this))
            val strokeW = borderWidth.toPx()
            val hasEdge = strokeW > 0f && edge.alpha > 0f
            val borderStroke = if (hasEdge) {
                val inset = strokeW * 0.5f
                val borderSize = androidx.compose.ui.geometry.Size(
                    width = (size.width - strokeW).coerceAtLeast(0f),
                    height = (size.height - strokeW).coerceAtLeast(0f)
                )
                borderPath.reset()
                borderPath.addOutline(shape.createOutline(borderSize, layoutDirection, this))
                borderPath.translate(Offset(inset, inset))
                Stroke(width = strokeW)
            } else null
            onDrawWithContent {
                val frost = progress?.let { liquidSmoothstep(0f, 0.65f, it()) } ?: 1f
                val activeFill = surfaceFillProvider?.invoke(canBlur) ?: film
                drawPath(fillPath, activeFill)
                if (frost > 0.001f) {
                    drawPath(fillPath, frostSheen, alpha = frost)
                }
                drawContent()
                if (borderStroke != null && frost > 0.001f) {
                    drawPath(borderPath, edge, alpha = frost, style = borderStroke)
                }
            }
        }
}

private data class FrostedSample(
    val backdrop: Backdrop,
    val shape: Shape,
    val blur: Dp,
    val progress: (() -> Float)?
) : ModifierNodeElement<FrostedSampleNode>() {
    override fun create() = FrostedSampleNode(this)
    override fun update(node: FrostedSampleNode) { node.update(this) }
}

/** Only the local background is blurred. Its source is shared; content never enters this layer. */
private class FrostedSampleNode(private var sample: FrostedSample) : DelegatingNode(), GlobalPositionAwareModifierNode {
    private var position = Offset.Unspecified
    private var visible = true
    private var blurLayer: GraphicsLayer? = null
    private var cachedBlurRadiusPx: Float = Float.NaN
    private val maskPath = Path()

    private fun obtainReusableLayer(radius: Float): GraphicsLayer {
        val layer = blurLayer ?: requireGraphicsContext().createGraphicsLayer().also { blurLayer = it }
        if (cachedBlurRadiusPx != radius) {
            cachedBlurRadiusPx = radius
            val applyBlur = radius >= 0.25f
            layer.renderEffect = if (applyBlur) BlurEffect(radius, radius, TileMode.Clamp) else null
            layer.colorFilter = if (applyBlur) frostColorFilter else null
        }
        return layer
    }

    private val cache = delegate(CacheDrawModifierNode {
        val (backdrop, shape, blur, _) = sample
        maskPath.reset()
        maskPath.addOutline(shape.createOutline(size, layoutDirection, this@CacheDrawModifierNode))
        val radius = blur.toPx() / 2f
        val applyBlur = radius >= 0.25f
        // Include a halo outside the outline so the blur can sample both sides of the edge.
        val pad = if (applyBlur) ceil(radius * 2f).toInt() else 0
        val layerSize = IntSize(ceil(size.width / 2f).toInt() + 2 * pad, ceil(size.height / 2f).toInt() + 2 * pad)
        val layer = obtainReusableLayer(radius)
        onDrawWithContent {
            val frost = sample.progress?.let { liquidSmoothstep(0f, 0.65f, it()) } ?: 1f
            if (visible && !size.isEmpty() && frost > 0.005f) {
                val coords = requireLayoutCoordinates()
                layer.alpha = frost
                layer.record(size = layerSize) {
                    translate(pad.toFloat(), pad.toFloat()) {
                        scale(0.5f, pivot = Offset.Zero) {
                            with(backdrop) { drawBackdrop(this@onDrawWithContent, coords, null) }
                        }
                    }
                }
                clipPath(maskPath) {
                    scale(2f, pivot = Offset.Zero) {
                        translate(-pad.toFloat(), -pad.toFloat()) { drawLayer(layer) }
                    }
                }
            }
            drawContent()
        }
    })

    fun update(value: FrostedSample) {
        val invalidateCache = sample.backdrop !== value.backdrop ||
            sample.shape != value.shape ||
            sample.blur != value.blur
        val invalidateDrawOnly = !invalidateCache && sample.progress !== value.progress
        sample = value
        if (invalidateCache) {
            cache.invalidateDrawCache()
        } else if (invalidateDrawOnly) {
            cache.invalidateDraw()
        }
    }

    override fun onDetach() {
        blurLayer?.let { requireGraphicsContext().releaseGraphicsLayer(it) }
        blurLayer = null
        cachedBlurRadiusPx = Float.NaN
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val next = coordinates.positionInWindow()
        val inView = !coordinates.boundsInWindow().isEmpty
        if (visible != inView || (inView && position != next)) cache.invalidateDraw()
        visible = inView
        position = next
    }
}
