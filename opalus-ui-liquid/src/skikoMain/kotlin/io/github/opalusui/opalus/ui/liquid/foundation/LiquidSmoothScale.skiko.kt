package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asComposeCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.skiaCanvas
import org.jetbrains.skia.Color as SkiaColor
import org.jetbrains.skia.Paint
import org.jetbrains.skia.Rect
import org.jetbrains.skia.SamplingMode
import org.jetbrains.skia.Surface
import kotlin.math.abs
import kotlin.math.ceil

private class SkiaSmoothScaleSurfaceHolder {
    private var imagePaint: Paint? = null
    private var surface: Surface? = null

    fun paintFor(alpha: Float): Paint {
        val paint = imagePaint ?: Paint().also {
            it.isAntiAlias = true
            imagePaint = it
        }
        paint.alpha = (alpha * 255f).toInt()
        return paint
    }

    private var width: Int = 0
    private var height: Int = 0

    fun ensureSize(w: Int, h: Int): Surface? {
        if (w <= 0 || h <= 0) return null
        val existing = surface
        if (existing != null && width == w && height == h) {
            return existing
        }
        existing?.close()
        val created = Surface.makeRasterN32Premul(w, h)
        surface = created
        width = w
        height = h
        return created
    }

    fun close() {
        imagePaint?.close()
        imagePaint = null
        surface?.close()
        surface = null
        width = 0
        height = 0
    }
}

internal actual fun Modifier.liquidSmoothScale(
    scaleX: () -> Float,
    scaleY: () -> Float,
    translationX: () -> Float,
    translationY: () -> Float,
    alpha: () -> Float,
    isParentScaled: () -> Boolean,
    alwaysRaster: Boolean
): Modifier = composed {
    val holder = remember { SkiaSmoothScaleSurfaceHolder() }
    DisposableEffect(holder) {
        onDispose { holder.close() }
    }
    this.drawWithContent {
        val sX = scaleX()
        val sY = scaleY()
        val tX = translationX()
        val tY = translationY()
        val a = alpha().coerceIn(0f, 1f)

        if (a <= 0.001f) return@drawWithContent

        val needsRasterScale = alwaysRaster ||
            isParentScaled() ||
            abs(sX - 1f) > 0.001f ||
            abs(sY - 1f) > 0.001f

        if (!needsRasterScale) {
            if (tX != 0f || tY != 0f || a < 0.999f) {
                withTransform({
                    if (tX != 0f || tY != 0f) translate(tX, tY)
                }) {
                    if (a < 0.999f) {
                        val canvas = drawContext.canvas.skiaCanvas
                        val savePaint = Paint().apply { this.alpha = (a * 255f).toInt() }
                        canvas.saveLayer(Rect.makeWH(size.width, size.height), savePaint)
                        savePaint.close()
                        try {
                            this@drawWithContent.drawContent()
                        } finally {
                            canvas.restore()
                        }
                    } else {
                        this@drawWithContent.drawContent()
                    }
                }
            } else {
                drawContent()
            }
            return@drawWithContent
        }

        val w = ceil(size.width).toInt().coerceAtLeast(1)
        val h = ceil(size.height).toInt().coerceAtLeast(1)
        val supersample = if (w <= 1024 && h <= 1024) 2 else 1
        val pixelW = (w * supersample).coerceAtLeast(1)
        val pixelH = (h * supersample).coerceAtLeast(1)
        val surface = holder.ensureSize(pixelW, pixelH)
        if (surface == null) {
            withTransform({
                translate(tX, tY)
                scale(sX, sY, pivot = center)
            }) {
                this@drawWithContent.drawContent()
            }
            return@drawWithContent
        }

        val skiaCanvas = surface.canvas
        skiaCanvas.clear(SkiaColor.TRANSPARENT)

        val previousCanvas = drawContext.canvas
        drawContext.canvas = skiaCanvas.asComposeCanvas()
        skiaCanvas.save()
        if (supersample > 1) {
            skiaCanvas.scale(supersample.toFloat(), supersample.toFloat())
        }
        try {
            drawContent()
        } finally {
            skiaCanvas.restore()
            drawContext.canvas = previousCanvas
        }

        val snapshot = surface.makeImageSnapshot()
        try {
            val canvas = drawContext.canvas.skiaCanvas
            canvas.save()
            try {
                val cx = size.width * 0.5f
                val cy = size.height * 0.5f
                canvas.translate(cx + tX, cy + tY)
                canvas.scale(sX, sY)
                canvas.translate(-cx, -cy)
                val srcRect = Rect.makeWH(pixelW.toFloat(), pixelH.toFloat())
                val dstRect = Rect.makeWH(w.toFloat(), h.toFloat())
                canvas.drawImageRect(
                    image = snapshot,
                    src = srcRect,
                    dst = dstRect,
                    samplingMode = SamplingMode.LINEAR,
                    paint = holder.paintFor(a),
                    strict = false
                )
            } finally {
                canvas.restore()
            }
        } finally {
            snapshot.close()
        }
    }
}
