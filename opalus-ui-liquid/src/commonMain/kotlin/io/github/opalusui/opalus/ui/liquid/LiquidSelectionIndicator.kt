package io.github.opalusui.opalus.ui.liquid

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidRenderQuality
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ScaleFactor
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.abs
import kotlin.math.roundToInt
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule

// Layout and content clipping must agree at every frame, including fractional slot widths.
internal fun Density.indicatorSize(dimensions: LiquidTabBarDimensions, slotWidth: Float, press: Float): IntSize {
    val progress = press.coerceIn(0f, 1f)
    val width = slotWidth * lerp(1f, dimensions.indicatorActiveWidthScale, progress)
    val height = lerp(dimensions.indicatorIdleHeight.toPx(), dimensions.indicatorActiveHeight.toPx(), progress)
    return IntSize(width.roundToInt().coerceAtLeast(1), height.roundToInt().coerceAtLeast(1))
}

/**
 * iOS HIG 规范：水滴选中指示器 (LiquidSelectionIndicator)
 */
@Composable
internal fun LiquidSelectionIndicator(
    backdrop: Backdrop,
    dockBackdrop: Backdrop,
    activeButtonsBackdrop: Backdrop,
    colors: LiquidTabBarColors,
    dimensions: LiquidTabBarDimensions,
    optics: LiquidTabBarOptics,
    physics: LiquidTabBarPhysics,
    state: LiquidTabBarState,
    tabWidth: Float,
    tabsCount: Int,
    pixelSize: State<IntSize>,
    isLtr: Boolean,
    inactiveIndicatorShape: Shape,
    activeIndicatorShape: Shape,
    modifier: Modifier = Modifier,
    metaballGlassBackdrop: Backdrop? = null,
    useSolid: Boolean = false
) {
    val indicatorModifier = modifier
        .padding(horizontal = dimensions.horizontalPadding)
        .graphicsLayer {
            translationX =
                if (isLtr) state.animatedValue * tabWidth
                else tabsCount * tabWidth - (state.animatedValue + 1f) * tabWidth
        }
        .layout { measurable, constraints ->
            // Dynamically size the indicator to its true visual width & height in the layout
            // phase (no recomposition) so Capsule / CurvedCapsule end-caps stay true circular
            // semicircles (r = height / 2) and the Backdrop lens SDF is never non-uniformly
            // stretched vertically into pinched elliptical corners.
            val baseWidthPx = constraints.maxWidth.toFloat() / tabsCount
            val (currentWidthPx, currentHeightPx) = pixelSize.value
            val placeable = measurable.measure(
                Constraints.fixed(currentWidthPx, currentHeightPx)
            )
            val layoutWidth = baseWidthPx.roundToInt().coerceAtLeast(1)
            layout(layoutWidth, currentHeightPx) {
                val xOffset = ((layoutWidth - currentWidthPx) / 2f).roundToInt()
                placeable.place(xOffset, 0)
            }
        }

    if (useSolid) {
        val quality = LocalLiquidRenderQuality.current
        val solidQuality = quality == LiquidRenderQuality.Solid
        val frostedQuality = quality == LiquidRenderQuality.Frosted
        val isDarkPlatter = colors.platterColor.luminance() < 0.45f
        val pillColor = when {
            !isDarkPlatter && colors.indicatorIdleColor.alpha < 0.5f && (frostedQuality || solidQuality) ->
                if (solidQuality) Color.White else Color.White.copy(alpha = 0.94f)
            isDarkPlatter && frostedQuality && colors.indicatorIdleColor.alpha < 0.5f ->
                colors.indicatorIdleColor.copy(alpha = colors.indicatorIdleColor.alpha.coerceAtLeast(0.16f))
            else -> colors.indicatorIdleColor
        }
        val pillBorderColor = if (!isDarkPlatter && (frostedQuality || solidQuality) && colors.indicatorIdleColor.alpha < 0.5f) {
            Color.Black.copy(alpha = 0.06f)
        } else {
            colors.indicatorBorderColor
        }
        val showShadow = !solidQuality && pillColor.alpha >= 0.7f
        Box(
            modifier = indicatorModifier
                .graphicsLayer {
                    val stretch = state.simpleIndicatorScale(physics)
                    scaleX = stretch.scaleX
                    scaleY = stretch.scaleY
                }
                .then(
                    if (showShadow) {
                        Modifier.shadow(
                            elevation = 2.dp,
                            shape = inactiveIndicatorShape,
                            ambientColor = Color.Black.copy(alpha = 0.06f),
                            spotColor = Color.Black.copy(alpha = 0.14f)
                        )
                    } else {
                        Modifier
                    }
                )
                .background(pillColor, inactiveIndicatorShape)
                .then(
                    if (dimensions.indicatorBorderWidth > 0.dp && pillBorderColor.alpha > 0f) {
                        Modifier.border(dimensions.indicatorBorderWidth, pillBorderColor, inactiveIndicatorShape)
                    } else {
                        Modifier
                    }
                )
        )
        return
    }

    val combinedBackdrop = if (metaballGlassBackdrop != null) {
        rememberCombinedBackdrop(backdrop, metaballGlassBackdrop, dockBackdrop, activeButtonsBackdrop)
    } else {
        rememberCombinedBackdrop(backdrop, dockBackdrop, activeButtonsBackdrop)
    }
    val lensSupported = activeIndicatorShape.supportsLiquidLens()
    val indicatorShapeTransition = if (inactiveIndicatorShape == activeIndicatorShape) null else rememberIndicatorShapeTransition(
        inactiveShape = inactiveIndicatorShape,
        activeShape = activeIndicatorShape
    )
    val borderPath = remember { Path() }

    Box(
        modifier = indicatorModifier
            .drawBackdrop(
                backdrop = combinedBackdrop,
                shape = {
                    indicatorShapeTransition?.shape(state.shapeProgress) ?: inactiveIndicatorShape
                },
                effects = {
                    val visualProgress = state.visualPressProgress
                    if (optics.adaptiveLuminance) {
                        vibrancy()
                    }
                    // Keep a tiny non-zero refractionAmount (0.004f) when idle so
                    // Skia/DirectX compiles and attaches the lens RenderEffect
                    // once during window initialization. This prevents a ~0.5s EDT
                    // freeze when the user touches and drags for the first time.
                    if (lensSupported) {
                        lens(
                            refractionHeight = lerp(
                                optics.indicatorRefractionHeightMin.toPx(),
                                optics.indicatorRefractionHeightMax.toPx(),
                                visualProgress
                            ),
                            refractionAmount = optics.indicatorRefractionAmount.toPx() * visualProgress.coerceAtLeast(0.004f),
                            depthEffect = true,
                            chromaticAberration = optics.chromaticAberration && visualProgress > 0.02f
                        )
                    }
                },
                highlight = {
                    val visualProgress = state.visualPressProgress
                    val baseHighlight = if (optics.adaptiveLuminance) Highlight.Ambient else Highlight.Default
                    baseHighlight.copy(
                        alpha = (optics.indicatorHighlightAlpha * visualProgress).coerceAtLeast(0.004f)
                    )
                },
                shadow = {
                    val visualProgress = state.visualPressProgress
                    Shadow(
                        radius = optics.indicatorShadowRadius,
                        offset = DpOffset(0.dp, optics.indicatorShadowOffsetY * visualProgress),
                        alpha = (optics.indicatorShadowAlpha * visualProgress).coerceAtLeast(0.004f)
                    )
                },
                innerShadow = {
                    val visualProgress = state.visualPressProgress
                    // Keep constant blur radius so the blur ImageFilter is compiled
                    // and cached on the GraphicsLayer once at startup. Only modulate
                    // alpha dynamically, with a 0.004f floor to ensure Direct3D compiles
                    // the inner shadow blur effect on window load.
                    InnerShadow(
                        radius = optics.indicatorInnerShadowRadius,
                        offset = DpOffset.Zero,
                        alpha = (optics.indicatorInnerShadowAlpha * visualProgress).coerceAtLeast(0.004f)
                    )
                },
                layerBlock = {
                    val rawProgress = state.pressProgress
                    val visualProgress = rawProgress.coerceIn(0f, 1f)
                    val elasticProgress = rawProgress.coerceIn(-0.45f, 1f)
                    val scale = lerp(1f, physics.indicatorActiveScale, visualProgress)
                    var sX = scale
                    var sY = scale

                    // 触底微弹处理：轻微果冻回弹，避免过度纵向压扁水滴内折射文字
                    if (elasticProgress < 0f) {
                        val bottomBounce = elasticProgress * physics.dropletElasticity
                        sX *= (1f - bottomBounce * 0.05f)
                        sY *= (1f + bottomBounce * 0.06f).coerceAtLeast(0.92f)
                    }

                    if (visualProgress > 0.001f) {
                        val speed = (abs(state.velocity) / 6f) * visualProgress
                        val stretch = (speed * physics.velocityHorizontalFactor)
                            .coerceIn(0f, physics.maxVelocityCoerce)
                        sX *= (1f + stretch)
                        sY *= (1f - stretch * physics.velocityVerticalFactor).coerceAtLeast(0.7f)
                    }

                    scaleX = sX
                    scaleY = sY
                },
                onDrawSurface = {
                    val visualProgress = state.visualPressProgress
                    // 1. 静止态：比 bar 小且贴合圆角的柔和微暗选中槽位底色
                    drawRect(
                        color = colors.indicatorIdleColor,
                        alpha = 1f - visualProgress
                    )
                    // 2. 激活态：极轻柔的清透水润微光（纯净透亮，杜绝乳白厚重感）
                    drawRect(
                        color = colors.indicatorActiveTint,
                        alpha = visualProgress
                    )
                }
            )
            // Keep animated border alpha in the draw phase so pointer frames
            // do not recompose the indicator's backdrop pipeline.
            .drawWithContent {
                drawContent()
                val strokeWidth = dimensions.indicatorBorderWidth.toPx()
                if (strokeWidth > 0f) {
                    val inset = strokeWidth / 2f
                    val borderSize = Size(
                        width = (size.width - strokeWidth).coerceAtLeast(0f),
                        height = (size.height - strokeWidth).coerceAtLeast(0f)
                    )
                    val alpha = state.visualPressProgress
                    val currentShape = indicatorShapeTransition?.shape(state.shapeProgress) ?: inactiveIndicatorShape
                    borderPath.reset()
                    if (currentShape is InterpolatedIndicatorShape) {
                        currentShape.populatePath(
                            path = borderPath,
                            left = inset,
                            top = inset,
                            right = inset + borderSize.width,
                            bottom = inset + borderSize.height,
                            layoutDirection = layoutDirection,
                            density = this
                        )
                    } else if (currentShape is CurvedCapsule) {
                        currentShape.populatePath(
                            path = borderPath,
                            left = inset,
                            top = inset,
                            right = inset + borderSize.width,
                            bottom = inset + borderSize.height,
                            density = this
                        )
                    } else if (currentShape is Capsule) {
                        val r = minOf(borderSize.height / 2f, borderSize.width / 2f).coerceAtLeast(0f)
                        val left = inset
                        val top = inset
                        val right = inset + borderSize.width
                        val bottom = inset + borderSize.height
                        borderPath.moveTo(left + r, top)
                        if (right - r > left + r) {
                            borderPath.lineTo(right - r, top)
                        }
                        if (r > 0.001f) {
                            borderPath.arcTo(
                                rect = Rect(right - 2f * r, top, right, top + 2f * r),
                                startAngleDegrees = -90f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                        } else {
                            borderPath.lineTo(right, top)
                        }
                        val yRightBot = bottom - r
                        val yRightTop = top + r
                        if (yRightBot > yRightTop + 0.001f) {
                            borderPath.lineTo(right, yRightBot)
                        }
                        if (r > 0.001f) {
                            borderPath.arcTo(
                                rect = Rect(right - 2f * r, bottom - 2f * r, right, bottom),
                                startAngleDegrees = 0f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                        } else {
                            borderPath.lineTo(right, bottom)
                        }
                        if (right - r > left + r) {
                            borderPath.lineTo(left + r, bottom)
                        }
                        if (r > 0.001f) {
                            borderPath.arcTo(
                                rect = Rect(left, bottom - 2f * r, left + 2f * r, bottom),
                                startAngleDegrees = 90f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                        } else {
                            borderPath.lineTo(left, bottom)
                        }
                        if (yRightBot > yRightTop + 0.001f) {
                            borderPath.lineTo(left, yRightTop)
                        }
                        if (r > 0.001f) {
                            borderPath.arcTo(
                                rect = Rect(left, top, left + 2f * r, top + 2f * r),
                                startAngleDegrees = 180f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                        } else {
                            borderPath.lineTo(left, top)
                        }
                        borderPath.close()
                    } else {
                        val borderOutline = currentShape.createOutline(borderSize, layoutDirection, this)
                        borderPath.addOutline(borderOutline)
                        borderPath.translate(Offset(inset, inset))
                    }
                    val effectiveAlpha = (colors.indicatorBorderColor.alpha * alpha).coerceAtLeast(0.004f)
                    drawPath(
                        path = borderPath,
                        color = colors.indicatorBorderColor.copy(
                            alpha = effectiveAlpha
                        ),
                        style = Stroke(width = strokeWidth)
                    )
                }
            }
    )
}

// The label mask must stretch and bounce about the same center as the visible droplet.
internal fun LiquidTabBarState.simpleIndicatorScale(physics: LiquidTabBarPhysics): ScaleFactor {
    val progress = pressProgress.coerceIn(-0.45f, 1f)
    if (progress < 0f) {
        val bounce = progress * physics.dropletElasticity
        return ScaleFactor(1f - bounce * 0.22f, (1f + bounce * 0.28f).coerceAtLeast(0.65f))
    }
    val scale = lerp(1f, physics.indicatorActiveScale, progress)
    val stretch = if (progress > 0.001f) {
        (abs(velocity) / 6f * progress * physics.velocityHorizontalFactor).coerceIn(0f, physics.maxVelocityCoerce)
    } else 0f
    return ScaleFactor(scale * (1f + stretch), scale * (1f - stretch * physics.velocityVerticalFactor).coerceAtLeast(0.7f))
}
