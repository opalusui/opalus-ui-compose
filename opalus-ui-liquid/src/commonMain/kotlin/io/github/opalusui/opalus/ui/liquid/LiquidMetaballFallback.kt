package io.github.opalusui.opalus.ui.liquid

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ColorMatrixColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.isRenderEffectSupported
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/**
 * 跨平台低版本降级绘制管线：
 * - Tier 2 (Android 12 API 31-32)：支持 RenderEffect 但不支持 RuntimeShader 时，
 *   使用 BlurEffect + Alpha 阈值 ColorMatrix 生成流体融球遮罩并配合 DstIn 裁切磨砂玻璃；
 * - Tier 3 (Android 7-11 API 24-30)：不支持 RenderEffect 时，
 *   使用纯 Canvas 2D 贝塞尔切线液桥 Path 结合 PathOperation.Union 绘制融合轮廓。
 */
internal object LiquidMetaballFallback {

    private val scratchUnionPath = Path()
    private val scratchMemberPath = Path()
    private val scratchBridgePath = Path()

    fun buildGooeyThresholdColorFilter(alphaMultiplier: Float = 22f, bias: Float = -10.5f): ColorFilter {
        val matrix = ColorMatrix(
            floatArrayOf(
                1f, 0f, 0f, 0f, 0f,
                0f, 1f, 0f, 0f, 0f,
                0f, 0f, 1f, 0f, 0f,
                0f, 0f, 0f, alphaMultiplier, bias * 255f
            )
        )
        return ColorMatrixColorFilter(matrix)
    }

    /**
     * Tier 2 / Tier 3 降级统一渲染入口。
     */
    fun DrawScope.drawFallbackCluster(
        cluster: DropletCluster,
        backdrop: Backdrop,
        hostCoordinates: LayoutCoordinates?,
        hostDensity: Density,
        hostLayoutDirection: LayoutDirection,
        spacingPx: Float,
        colors: LiquidMetaballColors,
        optics: LiquidMetaballOptics,
        physics: LiquidMetaballPhysics,
        maskLayer: GraphicsLayer?,
        glassLayer: GraphicsLayer?,
        backdropLayer: GraphicsLayer?,
        layerSize: IntSize,
        originX: Float,
        originY: Float
    ) {
        if (isRenderEffectSupported() && maskLayer != null && glassLayer != null && backdropLayer != null && backdrop !== emptyBackdrop()) {
            // Tier 2: BlurEffect 背景 + Alpha 阈值 Gooey 遮罩 DstIn 合成
            val blurK = (spacingPx * physics.bridgeStrength * 0.45f).coerceIn(4f, 40f)
            maskLayer.renderEffect = BlurEffect(blurK, blurK, TileMode.Clamp)
            maskLayer.colorFilter = buildGooeyThresholdColorFilter()
            maskLayer.blendMode = BlendMode.DstIn
            maskLayer.record(
                density = hostDensity,
                layoutDirection = hostLayoutDirection,
                size = layerSize
            ) {
                for (i in 0 until cluster.members.size) {
                    val m = cluster.members[i]
                    val hw = m.effectiveHalfWidth(physics)
                    val hh = m.effectiveHalfHeight(physics)
                    val left = m.centerX - hw - originX
                    val top = m.centerY - hh - originY
                    val r = ((m.radiusTL + m.radiusTR + m.radiusBR + m.radiusBL) * 0.25f)
                        .coerceIn(0f, min(hw, hh))
                    drawRoundRect(
                        color = Color.White.copy(alpha = m.effectiveAlpha),
                        topLeft = Offset(left, top),
                        size = Size(hw * 2f, hh * 2f),
                        cornerRadius = CornerRadius(r, r)
                    )
                }
            }

            val bgBlur = optics.blurRadius.toPx().coerceAtLeast(1f)
            backdropLayer.renderEffect = BlurEffect(bgBlur, bgBlur, TileMode.Clamp)
            backdropLayer.record(
                density = hostDensity,
                layoutDirection = hostLayoutDirection,
                size = layerSize
            ) {
                translate(-originX, -originY) {
                    with(backdrop) {
                        drawBackdrop(hostDensity, hostCoordinates, null)
                    }
                }
                drawRect(colors.surfaceColor)
            }

            glassLayer.record(
                density = hostDensity,
                layoutDirection = hostLayoutDirection,
                size = layerSize
            ) {
                drawLayer(backdropLayer)
                drawLayer(maskLayer)
            }

            buildGeometricMetaballPath(cluster, spacingPx, physics, scratchUnionPath)
            val shadowOffsetY = optics.shadowOffsetY.toPx()
            if (optics.shadowAlpha > 0.005f) {
                translate(0f, shadowOffsetY) {
                    drawPath(
                        path = scratchUnionPath,
                        color = colors.shadowColor.copy(alpha = optics.shadowAlpha * 0.45f)
                    )
                }
            }
            translate(originX, originY) {
                drawLayer(glassLayer)
            }
            drawPathStrokeOnly(scratchUnionPath, colors, optics)
            return
        }

        // Tier 3 (及无 Backdrop 的低版本): 纯 2D 贝塞尔液桥 Path 联合
        buildGeometricMetaballPath(cluster, spacingPx, physics, scratchUnionPath)
        drawPathSurfaceAndStroke(scratchUnionPath, colors, optics)
    }

    private fun DrawScope.drawPathStrokeOnly(
        path: Path,
        colors: LiquidMetaballColors,
        optics: LiquidMetaballOptics
    ) {
        val borderW = optics.borderWidth.toPx()
        if (borderW > 0.1f && colors.borderColor.alpha > 0.005f) {
            drawPath(
                path = path,
                color = colors.borderColor,
                style = Stroke(width = borderW)
            )
        }
        val hlW = optics.highlightWidth.toPx()
        if (hlW > 0.1f && optics.highlightAlpha > 0.01f) {
            drawPath(
                path = path,
                color = colors.highlightColor.copy(alpha = optics.highlightAlpha * 0.45f),
                style = Stroke(width = hlW * 0.7f)
            )
        }
    }

    private fun DrawScope.drawPathSurfaceAndStroke(
        path: Path,
        colors: LiquidMetaballColors,
        optics: LiquidMetaballOptics
    ) {
        val shadowOffsetY = optics.shadowOffsetY.toPx()
        if (optics.shadowAlpha > 0.005f) {
            translate(0f, shadowOffsetY) {
                drawPath(
                    path = path,
                    color = colors.shadowColor.copy(alpha = optics.shadowAlpha * 0.45f)
                )
            }
        }
        drawPath(
            path = path,
            color = colors.surfaceColor
        )
        drawPathStrokeOnly(path, colors, optics)
    }

    fun buildGeometricMetaballPath(
        cluster: DropletCluster,
        spacingPx: Float,
        physics: LiquidMetaballPhysics,
        outPath: Path
    ) {
        outPath.reset()
        val members = cluster.members
        if (members.isEmpty()) return

        for (i in 0 until members.size) {
            val m = members[i]
            val hw = m.effectiveHalfWidth(physics)
            val hh = m.effectiveHalfHeight(physics)
            scratchMemberPath.reset()
            scratchMemberPath.addRoundRect(
                RoundRect(
                    rect = Rect(
                        left = m.centerX - hw,
                        top = m.centerY - hh,
                        right = m.centerX + hw,
                        bottom = m.centerY + hh
                    ),
                    topLeft = CornerRadius(m.radiusTL, m.radiusTL),
                    topRight = CornerRadius(m.radiusTR, m.radiusTR),
                    bottomRight = CornerRadius(m.radiusBR, m.radiusBR),
                    bottomLeft = CornerRadius(m.radiusBL, m.radiusBL)
                )
            )
            if (i == 0) {
                outPath.addPath(scratchMemberPath)
            } else {
                outPath.op(outPath, scratchMemberPath, PathOperation.Union)
            }
        }

        if (members.size < 2 || spacingPx <= 1f) return

        for (i in 0 until members.size) {
            val a = members[i]
            for (j in i + 1 until members.size) {
                val b = members[j]
                val gap = LiquidMetaballGroupState.computeEdgeGapPx(a, b)
                if (gap <= spacingPx) {
                    val progress = (1f - (gap / spacingPx)).coerceIn(0f, 1f)
                    if (appendBridgePath(a, b, progress, physics, scratchBridgePath)) {
                        outPath.op(outPath, scratchBridgePath, PathOperation.Union)
                    }
                }
            }
        }
    }

    private fun appendBridgePath(
        a: LiquidDropletEntry,
        b: LiquidDropletEntry,
        progress: Float,
        physics: LiquidMetaballPhysics,
        bridgePath: Path
    ): Boolean {
        val dx = b.centerX - a.centerX
        val dy = b.centerY - a.centerY
        val dist = hypot(dx, dy)
        if (dist < 1f) return false

        val ra = min(a.effectiveHalfWidth(physics), a.effectiveHalfHeight(physics)) * 0.92f
        val rb = min(b.effectiveHalfWidth(physics), b.effectiveHalfHeight(physics)) * 0.92f
        if (ra < 2f || rb < 2f) return false

        val angle = atan2(dy, dx)
        val spread = ((PI / 2.2) * (0.45f + 0.55f * progress)).toFloat()

        val p1 = Offset(a.centerX + ra * cos(angle + spread), a.centerY + ra * sin(angle + spread))
        val p2 = Offset(a.centerX + ra * cos(angle - spread), a.centerY + ra * sin(angle - spread))
        val p3 = Offset(b.centerX + rb * cos(angle + PI.toFloat() + spread), b.centerY + rb * sin(angle + PI.toFloat() + spread))
        val p4 = Offset(b.centerX + rb * cos(angle + PI.toFloat() - spread), b.centerY + rb * sin(angle + PI.toFloat() - spread))

        val midX = (a.centerX + b.centerX) * 0.5f
        val midY = (a.centerY + b.centerY) * 0.5f

        bridgePath.reset()
        bridgePath.moveTo(p1.x, p1.y)
        bridgePath.quadraticTo(midX, midY, p4.x, p4.y)
        bridgePath.lineTo(p3.x, p3.y)
        bridgePath.quadraticTo(midX, midY, p2.x, p2.y)
        bridgePath.close()
        return true
    }
}
