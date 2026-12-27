package io.github.opalusui.opalus.ui.liquid

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidRenderQuality
import io.github.opalusui.opalus.ui.liquid.foundation.frostedGlass
import io.github.opalusui.opalus.ui.liquid.foundation.frostedFill
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.modifier.ModifierLocalModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.abs
import io.github.opalusui.opalus.ui.liquid.foundation.liquidSmoothScale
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
    dockBackdrop: LayerBackdrop?,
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
    simpleIndicator: Boolean,
    useSolid: Boolean = false,
    inactiveItem: @Composable (index: Int, item: T) -> Unit
) {
    val quality = LocalLiquidRenderQuality.current
    val fullEffects = quality == LiquidRenderQuality.Ultra
    val isMetaballManaged = fullEffects && metaballConfigState.value?.enabled == true
    val surfacePath = if (fullEffects && barShape !is Capsule) remember { Path() } else null

    Row(
        modifier = modifier
            .platterMetaballBridge(
                barShape = barShape,
                tabBarState = state,
                onConfigChanged = { metaballConfigState.value = it }
            )
            .then(if (dockBackdrop != null) Modifier.layerBackdrop(dockBackdrop) else Modifier)
            .then(
                if (useSolid && !isMetaballManaged) {
                    val color = colors.platterColor
                    val isDarkPlatter = color.luminance() < 0.45f
                    val solidBg = when {
                        quality == LiquidRenderQuality.Solid && !isDarkPlatter && color.alpha < 0.99f -> Color(0xFFEAEAF0)
                        quality == LiquidRenderQuality.Solid -> color.copy(alpha = 1f)
                        else -> color
                    }
                    Modifier.background(solidBg, barShape)
                        .then(
                            if (dimensions.borderWidth > 0.dp && colors.platterBorderColor.alpha > 0f) {
                                Modifier.border(dimensions.borderWidth, colors.platterBorderColor, barShape)
                            } else {
                                Modifier
                            }
                        )
                } else if (!fullEffects) {
                    val isDarkPlatter = colors.platterColor.luminance() < 0.45f
                    val frostedTrackColor = if (!isDarkPlatter) {
                        Color(0xFFEFEFF4).copy(alpha = 0.78f)
                    } else {
                        colors.platterColor.frostedFill(true)
                    }
                    Modifier.frostedGlass(
                        backdrop, barShape, frostedTrackColor,
                        colors.platterBorderColor, dimensions.borderWidth, optics.platterBlur.coerceIn(8.dp, 12.dp),
                        highContrast = LocalLiquidAccessibility.current.increaseContrast
                    )
                } else {
                    val highlight = remember(optics, isMetaballManaged) {
                        val base = if (optics.adaptiveLuminance) Highlight.Ambient else Highlight.Default
                        base.copy(alpha = if (isMetaballManaged) 0f else optics.platterHighlightAlpha)
                    }
                    Modifier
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
                            highlight = { highlight },
                            onDrawBackdrop = { drawBackdrop ->
                                if (!isMetaballManaged) {
                                    drawBackdrop()
                                }
                            },
                            onDrawSurface = {
                                if (!isMetaballManaged) {
                                    if (surfacePath == null) {
                                        drawRoundRect(
                                            color = colors.platterColor,
                                            cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
                                        )
                                    } else {
                                        val surfaceOutline = barShape.createOutline(size, layoutDirection, this)
                                        surfacePath.reset()
                                        surfacePath.addOutline(surfaceOutline)
                                        drawPath(
                                            path = surfacePath,
                                            color = colors.platterColor,
                                        )
                                    }
                                }
                            }
                        )
                        .drawWithCache {
                            val strokeW = dimensions.borderWidth.toPx()
                            if (isMetaballManaged || strokeW <= 0f || colors.platterBorderColor.alpha <= 0f) {
                                return@drawWithCache onDrawWithContent { drawContent() }
                            }
                            val borderSize = Size(
                                (size.width - strokeW).coerceAtLeast(0f),
                                (size.height - strokeW).coerceAtLeast(0f)
                            )
                            val border = Path().apply {
                                addOutline(barShape.createOutline(borderSize, layoutDirection, this@drawWithCache))
                                translate(Offset(strokeW / 2f, strokeW / 2f))
                            }
                            val stroke = Stroke(width = strokeW)
                            onDrawWithContent {
                                drawPath(border, colors.platterBorderColor, style = stroke)
                                drawContent()
                            }
                        }
                }
            )
            .height(dimensions.platterHeight)
            .fillMaxWidth()
            .padding(horizontal = dimensions.horizontalPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!simpleIndicator) {
            items.forEachIndexed { index, item ->
                val cutout = remember { Path() }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .drawWithContent {
                            val visualProgress = state.pressProgress.coerceIn(0f, 1f)
                            val elasticProgress = state.pressProgress.coerceIn(-0.45f, 1f)
                            val idleH = dimensions.indicatorIdleHeight.toPx()
                            val activeH = dimensions.indicatorActiveHeight.toPx()
                            val curH = lerp(idleH, activeH, elasticProgress.coerceIn(0f, 1f))
                            val curW = tabWidth * lerp(1f, dimensions.indicatorActiveWidthScale, visualProgress)
                            val centerIndex = if (isLtr) {
                                state.animatedValue
                            } else {
                                items.size - 1f - state.animatedValue
                            }
                            val dropletCenterX = (centerIndex + 0.5f) * tabWidth - (if (isLtr) index else items.lastIndex - index) * tabWidth
                            val dropletLeft = dropletCenterX - curW * 0.5f
                            val dropletRight = dropletCenterX + curW * 0.5f
                            val dropletTop = (size.height - curH) * 0.5f
                            val dropletBottom = dropletTop + curH
                            val shape = if (visualProgress > 0.005f) activeIndicatorShape else inactiveIndicatorShape
                            cutout.reset()
                            if (shape is CurvedCapsule) {
                                shape.populatePath(cutout, dropletLeft, dropletTop, dropletRight, dropletBottom, this)
                            } else {
                                cutout.addOutline(shape.createOutline(Size(curW.coerceAtLeast(1f), curH.coerceAtLeast(1f)), layoutDirection, this))
                                cutout.translate(Offset(dropletLeft, dropletTop))
                            }
                            clipPath(cutout, clipOp = ClipOp.Difference) {
                                this@drawWithContent.drawContent()
                            }
                        }
                        .liquidSmoothScale(
                            scaleX = { 1f },
                            alwaysRaster = true
                        ),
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
