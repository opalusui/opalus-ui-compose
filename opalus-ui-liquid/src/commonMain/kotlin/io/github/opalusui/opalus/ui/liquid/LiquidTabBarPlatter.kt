package io.github.opalusui.opalus.ui.liquid

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.modifier.ModifierLocalModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.util.lerp
import kotlin.math.abs
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.shapes.Capsule

/**
 * iOS HIG 规范：底盘实体组件 (LiquidTabBarPlatter)
 */
@Composable
internal fun <T> LiquidTabBarPlatter(
    dockBackdrop: LayerBackdrop,
    backdrop: Backdrop,
    items: List<T>,
    colors: LiquidTabBarColors,
    dimensions: LiquidTabBarDimensions,
    optics: LiquidTabBarOptics,
    physics: LiquidTabBarPhysics,
    state: LiquidTabBarState,
    tabWidth: Float,
    isLtr: Boolean,
    barShape: Shape,
    inactiveIndicatorShape: Shape,
    activeIndicatorShape: Shape,
    modifier: Modifier = Modifier,
    metaballConfigState: MutableState<LiquidMetaballTargetConfig?> = remember { mutableStateOf(null) },
    inactiveItem: @Composable (index: Int, item: T) -> Unit
) {
    val isMetaballManaged = metaballConfigState.value?.enabled == true
    val platterBorderPath = remember { Path() }

    Row(
        modifier = modifier
            .platterMetaballBridge(
                barShape = barShape,
                tabBarState = state,
                onConfigChanged = { metaballConfigState.value = it }
            )
            .layerBackdrop(dockBackdrop)
            .drawBackdrop(
                backdrop = backdrop,
                shape = { barShape },
                effects = {
                    if (!isMetaballManaged) {
                        if (optics.adaptiveLuminance) {
                            vibrancy()
                        }
                        blur(optics.platterBlur.toPx())
                        if (barShape.supportsLiquidLens()) {
                            lens(
                                refractionHeight = optics.platterRefractionHeight.toPx(),
                                refractionAmount = optics.platterRefractionAmount.toPx(),
                                depthEffect = true,
                                chromaticAberration = optics.chromaticAberration
                            )
                        }
                    }
                },
                highlight = {
                    val baseHighlight = if (optics.adaptiveLuminance) Highlight.Ambient else Highlight.Default
                    baseHighlight.copy(
                        alpha = if (isMetaballManaged) 0f else optics.platterHighlightAlpha
                    )
                },
                onDrawBackdrop = { drawBackdrop ->
                    if (!isMetaballManaged) {
                        drawBackdrop()
                    }
                },
                onDrawSurface = {
                    if (!isMetaballManaged) {
                        if (barShape is Capsule) {
                            drawRoundRect(
                                color = colors.platterColor,
                                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                            )
                        } else {
                            val surfaceOutline = barShape.createOutline(size, layoutDirection, this)
                            val surfacePath = Path().apply {
                                addOutline(surfaceOutline)
                            }
                            drawPath(
                                path = surfacePath,
                                color = colors.platterColor,
                            )
                        }
                    }
                }
            )
            .drawWithContent {
                if (!isMetaballManaged) {
                    val strokeW = dimensions.borderWidth.toPx()
                    if (strokeW > 0f && colors.platterBorderColor.alpha > 0f) {
                        val inset = strokeW * 0.5f
                        val borderSize = Size(
                            width = (size.width - strokeW).coerceAtLeast(0f),
                            height = (size.height - strokeW).coerceAtLeast(0f)
                        )
                        platterBorderPath.reset()
                        platterBorderPath.addOutline(
                            barShape.createOutline(borderSize, layoutDirection, this)
                        )
                        platterBorderPath.translate(Offset(inset, inset))
                        drawPath(
                            path = platterBorderPath,
                            color = colors.platterBorderColor,
                            style = Stroke(width = strokeW)
                        )
                    }
                }
                drawContent()
            }
            .height(dimensions.platterHeight)
            .fillMaxWidth()
            .padding(horizontal = dimensions.horizontalPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val indicatorShapeTransition = rememberIndicatorShapeTransition(
            inactiveShape = inactiveIndicatorShape,
            activeShape = activeIndicatorShape
        )
        // 反向几何遮罩：在水滴物理覆盖区域内，底层不绘制灰色按钮文字和图标，彻底杜绝重影
        val dropletPath = remember { Path() }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    val rawProgress = state.pressProgress
                    val visualProgress = rawProgress.coerceIn(0f, 1f)
                    val elasticProgress = rawProgress.coerceIn(-0.45f, 1f)
                    val currentDropletHeight = lerp(
                        dimensions.indicatorIdleHeight.toPx(),
                        dimensions.indicatorActiveHeight.toPx(),
                        elasticProgress.coerceIn(0f, 1f)
                    )
                    val scale = lerp(1f, physics.indicatorActiveScale, visualProgress)
                    val widthScale = lerp(1f, dimensions.indicatorActiveWidthScale, visualProgress)
                    var scaleX = scale * widthScale
                    var scaleY = scale

                    if (elasticProgress < 0f) {
                        val bottomBounce = elasticProgress * physics.dropletElasticity
                        scaleX *= (1f - bottomBounce * 0.22f)
                        scaleY *= (1f + bottomBounce * 0.28f).coerceAtLeast(0.65f)
                    }

                    if (visualProgress > 0.001f) {
                        val speed = (abs(state.velocity) / 6f) * visualProgress
                        val stretch = (speed * physics.velocityHorizontalFactor)
                            .coerceIn(0f, physics.maxVelocityCoerce)
                        scaleX *= (1f + stretch)
                        scaleY *= (1f - stretch * physics.velocityVerticalFactor).coerceAtLeast(0.7f)
                    }

                    val dropletX = if (isLtr) {
                        state.animatedValue * tabWidth
                    } else {
                        size.width - (state.animatedValue + 1f) * tabWidth
                    }

                    val centerX = dropletX + tabWidth / 2f
                    val halfWidth = (tabWidth * scaleX) / 2f
                    val left = centerX - halfWidth
                    val right = centerX + halfWidth

                    val centerY = size.height / 2f
                    val halfHeight = (currentDropletHeight * scaleY) / 2f
                    val top = centerY - halfHeight
                    val bottom = centerY + halfHeight

                    val currentIndicatorShape = indicatorShapeTransition.shape(state.shapeProgress)

                    dropletPath.reset()
                    if (currentIndicatorShape is InterpolatedIndicatorShape) {
                        currentIndicatorShape.populatePath(
                            path = dropletPath,
                            left = left,
                            top = top,
                            right = right,
                            bottom = bottom,
                            layoutDirection = layoutDirection,
                            density = this
                        )
                    } else if (currentIndicatorShape is CurvedCapsule) {
                        currentIndicatorShape.populatePath(
                            path = dropletPath,
                            left = left,
                            top = top,
                            right = right,
                            bottom = bottom,
                            density = this
                        )
                    } else if (currentIndicatorShape is Capsule) {
                        val r = minOf(halfHeight, (right - left) / 2f).coerceAtLeast(0f)
                        dropletPath.moveTo(left + r, top)
                        if (right - r > left + r) {
                            dropletPath.lineTo(right - r, top)
                        }
                        if (r > 0.001f) {
                            dropletPath.arcTo(
                                rect = Rect(right - 2f * r, top, right, top + 2f * r),
                                startAngleDegrees = -90f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                        } else {
                            dropletPath.lineTo(right, top)
                        }
                        val yRightBot = bottom - r
                        val yRightTop = top + r
                        if (yRightBot > yRightTop + 0.001f) {
                            dropletPath.lineTo(right, yRightBot)
                        }
                        if (r > 0.001f) {
                            dropletPath.arcTo(
                                rect = Rect(right - 2f * r, bottom - 2f * r, right, bottom),
                                startAngleDegrees = 0f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                        } else {
                            dropletPath.lineTo(right, bottom)
                        }
                        if (right - r > left + r) {
                            dropletPath.lineTo(left + r, bottom)
                        }
                        if (r > 0.001f) {
                            dropletPath.arcTo(
                                rect = Rect(left, bottom - 2f * r, left + 2f * r, bottom),
                                startAngleDegrees = 90f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                        } else {
                            dropletPath.lineTo(left, bottom)
                        }
                        if (yRightBot > yRightTop + 0.001f) {
                            dropletPath.lineTo(left, yRightTop)
                        }
                        if (r > 0.001f) {
                            dropletPath.arcTo(
                                rect = Rect(left, top, left + 2f * r, top + 2f * r),
                                startAngleDegrees = 180f,
                                sweepAngleDegrees = 90f,
                                forceMoveTo = false
                            )
                        } else {
                            dropletPath.lineTo(left, top)
                        }
                        dropletPath.close()
                    } else {
                        val dropletSize = Size(
                            width = (right - left).coerceAtLeast(0f),
                            height = (bottom - top).coerceAtLeast(0f)
                        )
                        val dropletOutline = currentIndicatorShape.createOutline(
                            size = dropletSize,
                            layoutDirection = layoutDirection,
                            density = this
                        )
                        dropletPath.addOutline(dropletOutline)
                        dropletPath.translate(Offset(left, top))
                    }

                    clipPath(dropletPath, clipOp = ClipOp.Difference) {
                        this@drawWithContent.drawContent()
                    }
                }
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                val scale = lerp(1f, physics.itemActiveScale, state.pressProgress.coerceIn(0f, 1f))
                                scaleX = scale
                                scaleY = scale
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.runtime.CompositionLocalProvider(
                            androidx.compose.material3.LocalContentColor provides colors.inactiveItemColor
                        ) {
                            inactiveItem(index, item)
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.platterMetaballBridge(
    barShape: Shape,
    tabBarState: LiquidTabBarState,
    onConfigChanged: (LiquidMetaballTargetConfig?) -> Unit
): Modifier = this.then(
    PlatterMetaballBridgeElement(
        barShape = barShape,
        tabBarState = tabBarState,
        onConfigChanged = onConfigChanged
    )
)

private data class PlatterMetaballBridgeElement(
    val barShape: Shape,
    val tabBarState: LiquidTabBarState,
    val onConfigChanged: (LiquidMetaballTargetConfig?) -> Unit
) : ModifierNodeElement<PlatterMetaballBridgeNode>() {
    override fun create(): PlatterMetaballBridgeNode =
        PlatterMetaballBridgeNode(barShape, tabBarState, onConfigChanged)

    override fun update(node: PlatterMetaballBridgeNode) {
        node.updateParams(barShape, tabBarState, onConfigChanged)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "platterMetaballBridge"
    }
}

private class PlatterMetaballBridgeNode(
    private var barShape: Shape,
    private var tabBarState: LiquidTabBarState,
    private var onConfigChanged: (LiquidMetaballTargetConfig?) -> Unit
) : Modifier.Node(),
    ModifierLocalModifierNode,
    LayoutAwareModifierNode,
    GlobalPositionAwareModifierNode {

    private var boundHandoff: LiquidMetaballBindingHandoff? = null
    private var activeConfig: LiquidMetaballTargetConfig? = null
    private var latestCoordinates: LayoutCoordinates? = null
    private var platterConsumerRegistered = false

    fun updateParams(
        newBarShape: Shape,
        newTabBarState: LiquidTabBarState,
        newOnConfigChanged: (LiquidMetaballTargetConfig?) -> Unit
    ) {
        val shapeOrStateChanged = barShape != newBarShape || tabBarState !== newTabBarState
        barShape = newBarShape
        tabBarState = newTabBarState
        onConfigChanged = newOnConfigChanged
        if (isAttached) {
            tryClaimIfNeeded()
            if (shapeOrStateChanged && activeConfig != null) {
                syncPlatterEntry()
            }
        }
    }

    override fun onAttach() {
        tryClaimIfNeeded()
    }

    override fun onDetach() {
        releaseClaim()
        latestCoordinates = null
    }

    override fun onPlaced(coordinates: LayoutCoordinates) {
        latestCoordinates = coordinates
        tryClaimIfNeeded()
        if (activeConfig != null) {
            syncPlatterEntry()
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        latestCoordinates = coordinates
        if (activeConfig != null) {
            syncPlatterEntry()
        }
    }

    private fun tryClaimIfNeeded() {
        if (!isAttached) return
        val handoff = ModifierLocalLiquidMetaballBinding.current
        if (handoff === boundHandoff && activeConfig != null) return

        if (handoff !== boundHandoff) {
            releaseClaim()
        }
        if (handoff != null) {
            boundHandoff = handoff
            val config = handoff.claimByPlatter(this) { updated ->
                applyConfigUpdate(updated)
            }
            if (config != null) {
                applyConfigUpdate(config)
            }
        }
    }

    private fun applyConfigUpdate(newConfig: LiquidMetaballTargetConfig) {
        val prev = activeConfig
        if (prev != null && (prev.state !== newConfig.state || prev.key != newConfig.key)) {
            prev.state.removeEntry(prev.key)
            if (platterConsumerRegistered) {
                prev.state.unregisterPlatterConsumer()
                platterConsumerRegistered = false
            }
        }
        activeConfig = newConfig
        onConfigChanged(newConfig)
        if (!platterConsumerRegistered && newConfig.enabled) {
            newConfig.state.registerPlatterConsumer()
            platterConsumerRegistered = true
        } else if (platterConsumerRegistered && !newConfig.enabled) {
            newConfig.state.unregisterPlatterConsumer()
            platterConsumerRegistered = false
        }
        syncPlatterEntry()
    }

    private fun syncPlatterEntry() {
        val config = activeConfig ?: return
        val entry = config.state.obtainEntry(config.key)
        entry.unionId = config.unionId
        entry.shape = config.shapeOverride ?: barShape
        entry.tint = config.tint
        entry.smoothnessScale = config.smoothnessScale
        entry.zIndex = config.zIndex
        entry.enabled = config.enabled
        entry.offsetProvider = config.offsetProvider
        entry.scaleProvider = config.scaleProvider
        entry.alphaProvider = config.alphaProvider
        // LiquidTabBarPlatter 位于外层 LiquidMetaballNode 与 scaleX/Y 图层内部，
        // localBoundingBoxOf(latestCoordinates) 已包含外层位移与缩放，避免二次叠加。
        entry.applyProvidersToBounds = false
        entry.frameSnapshotObserver = {
            tabBarState.scaleX
            tabBarState.scaleY
        }
        entry.layoutCoordinates = latestCoordinates
        config.state.bumpVersion()
    }

    private fun releaseClaim() {
        val prev = activeConfig
        if (prev != null) {
            prev.state.removeEntry(prev.key)
            if (platterConsumerRegistered) {
                prev.state.unregisterPlatterConsumer()
                platterConsumerRegistered = false
            }
        }
        boundHandoff?.releasePlatterClaim(this)
        boundHandoff = null
        activeConfig = null
        onConfigChanged(null)
    }
}
