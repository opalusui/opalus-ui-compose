package io.github.opalusui.opalus.ui.liquid

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.frostedFill
import io.github.opalusui.opalus.ui.liquid.foundation.frostedGlass
import androidx.compose.ui.graphics.graphicsLayer
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidRenderQuality
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.modifier.ModifierLocalMap
import androidx.compose.ui.modifier.ModifierLocalModifierNode
import androidx.compose.ui.modifier.modifierLocalMapOf
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.ObserverModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.RuntimeShader
import com.kyant.backdrop.asComposeShader
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.isRuntimeShaderSupported
import com.kyant.shapes.Capsule
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.time.TimeSource

/**
 * 在公共父容器上挂载流体融球宿主管线 [Modifier.liquidMetaballHost]。
 *
 * 所有通过 [Modifier.liquidMetaball] 挂载到同一 [state]（且拥有相同 `unionId`）的子组件，
 * 当彼此边缘距离接近或小于 `state.spacing` 时，将在此宿主层的同一光学玻璃渲染管线中
 * 自动拉出液桥并平滑融合为一体。
 */
fun Modifier.liquidMetaballHost(
    state: LiquidMetaballGroupState,
    backdrop: Backdrop = emptyBackdrop()
): Modifier = composed {
    when (LocalLiquidRenderQuality.current) {
        LiquidRenderQuality.Liquid -> Modifier.then(LiquidMetaballHostElement(state, backdrop))
        LiquidRenderQuality.Frosted -> Modifier.then(FrostedHost(state, backdrop))
        LiquidRenderQuality.Solid -> Modifier
    }
}

/**
 * 便捷融球宿主容器，等价于 `Box(modifier.liquidMetaballHost(state, backdrop), content = content)`。
 */
@Composable
fun LiquidMetaballContainer(
    state: LiquidMetaballGroupState,
    backdrop: Backdrop = emptyBackdrop(),
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    if (LocalLiquidRenderQuality.current == LiquidRenderQuality.Liquid) {
        LaunchedEffect(state) { state.prewarm() }
    }
    Box(
        modifier = modifier.liquidMetaballHost(state = state, backdrop = backdrop),
        contentAlignment = contentAlignment,
        content = content
    )
}

/**
 * 将任意 Compose 组件注册到指定的流体融球组 [state] 中。
 *
 * 同属于同一 [state] 且具有相同 [unionId] 的组件，在距离接近时会自动产生水滴融合与液桥折射效果；
 * 不同 [unionId] 的组件在同一宿主下各自独立绘制，互不粘连。
 *
 * 同样支持直接挂载在 [LiquidTabBar] 的 `modifier` 上：内部会自动将几何注册权移交给
 * [LiquidTabBarPlatter] 的真实底盘边界，并保持顶部滑块的三重光学折射。
 */
fun Modifier.liquidMetaball(
    state: LiquidMetaballGroupState,
    key: Any? = null,
    unionId: Any = LiquidMetaballDefaultUnion,
    shape: Shape = Capsule(),
    tint: Color? = null,
    smoothnessScale: Float = 1f,
    zIndex: Float = 0f,
    enabled: Boolean = true,
    offset: (() -> Offset)? = null,
    scale: (() -> Float)? = null,
    alpha: (() -> Float)? = null
): Modifier = composed {
    val quality = LocalLiquidRenderQuality.current
    if (quality != LiquidRenderQuality.Liquid) {
        // Standalone droplets still need a surface and their animated transforms. Controls
        // with their own glass claim the binding and draw their own material instead.
        val transform = if (offset != null || scale != null || alpha != null) {
            Modifier.graphicsLayer {
                offset?.invoke()?.let { translationX = it.x; translationY = it.y }
                scale?.invoke()?.coerceAtLeast(0f)?.let { scaleX = it; scaleY = it }
                alpha?.invoke()?.let { this.alpha = it.coerceIn(0f, 1f) }
            }
        } else Modifier
        if (!enabled) return@composed transform
        val color = tint ?: state.colors.surfaceColor
        val claimed = remember { mutableStateOf(false) }
        val binding = StandaloneDroplet { claimed.value = it }
        val base = transform.then(binding)
        if (claimed.value) return@composed base
        val accessibility = LocalLiquidAccessibility.current
        if (quality == LiquidRenderQuality.Solid || accessibility.reduceTransparency) {
            return@composed base.background(color.copy(alpha = 1f), shape)
                .border(0.75.dp, state.colors.borderColor, shape)
        }
        return@composed base.frostedGlass(
            state.frostedBackdrop ?: LocalLiquidBackdrop.current, shape,
            color.frostedFill(LiquidTheme.isDark), state.colors.borderColor,
            blur = state.optics.blurRadius.coerceIn(8.dp, 12.dp), highContrast = accessibility.increaseContrast
        )
    }
    Modifier.then(LiquidMetaballMemberElement(
        state = state,
        key = key,
        unionId = unionId,
        shape = shape,
        tint = tint,
        smoothnessScale = smoothnessScale,
        zIndex = zIndex,
        enabled = enabled,
        offsetProvider = offset,
        scaleProvider = scale,
        alphaProvider = alpha
    ))
}

// A modifier host can supply a backdrop even without a LiquidBackdropBox ancestor.
private data class FrostedHost(val state: LiquidMetaballGroupState, val backdrop: Backdrop) :
    ModifierNodeElement<FrostedHostNode>() {
    override fun create() = FrostedHostNode(this)
    override fun update(node: FrostedHostNode) { node.update(this) }
}

private class FrostedHostNode(private var host: FrostedHost) : Modifier.Node() {
    override fun onAttach() {
        host.state.frostedBackdrop = host.backdrop.takeUnless { it === emptyBackdrop() }
    }
    override fun onDetach() { host.state.frostedBackdrop = null }
    fun update(value: FrostedHost) {
        if (host.state !== value.state) host.state.frostedBackdrop = null
        host = value
        if (isAttached) host.state.frostedBackdrop = host.backdrop.takeUnless { it === emptyBackdrop() }
    }
}

private data class StandaloneDroplet(val setClaimed: (Boolean) -> Unit) : ModifierNodeElement<StandaloneDropletNode>() {
    override fun create() = StandaloneDropletNode(setClaimed)
    override fun update(node: StandaloneDropletNode) { node.setClaimed = setClaimed }
}

private class StandaloneDropletNode(var setClaimed: (Boolean) -> Unit) : Modifier.Node(),
    ModifierLocalModifierNode, LiquidMetaballBindingHandoff {
    private var owner: Any? = null
    override val providedValues = modifierLocalMapOf(ModifierLocalLiquidMetaballBinding to this)

    override fun claimByPlatter(
        claimant: Any,
        onConfigUpdated: (LiquidMetaballTargetConfig) -> Unit
    ): LiquidMetaballTargetConfig? {
        if (owner !== claimant) {
            owner = claimant
            setClaimed(true)
        }
        return null
    }

    override fun releasePlatterClaim(claimant: Any) {
        if (owner === claimant) {
            owner = null
            setClaimed(false)
        }
    }

    override fun onDetach() { owner = null; setClaimed(false) }
}

private data class LiquidMetaballHostElement(
    val state: LiquidMetaballGroupState,
    val backdrop: Backdrop
) : ModifierNodeElement<LiquidMetaballHostNode>() {
    override fun create(): LiquidMetaballHostNode = LiquidMetaballHostNode(state, backdrop)

    override fun update(node: LiquidMetaballHostNode) {
        node.updateParams(state, backdrop)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "liquidMetaballHost"
        properties["state"] = state
        properties["backdrop"] = backdrop
    }
}

private class MetaballGraphicsLayerScope : GraphicsLayerScope {
    override var scaleX: Float = 1f
    override var scaleY: Float = 1f
    override var alpha: Float = 1f
    override var translationX: Float = 0f
    override var translationY: Float = 0f
    override var shadowElevation: Float = 0f
    override var rotationX: Float = 0f
    override var rotationY: Float = 0f
    override var rotationZ: Float = 0f
    override var cameraDistance: Float = 8f
    override var transformOrigin: TransformOrigin = TransformOrigin.Center
    override var shape: Shape = RectangleShape
    override var clip: Boolean = false
    override var density: Float = 1f
    override var fontScale: Float = 1f
    override var size: Size = Size.Unspecified

    fun reset(drawScope: DrawScope) {
        scaleX = 1f
        scaleY = 1f
        alpha = 1f
        translationX = 0f
        translationY = 0f
        shadowElevation = 0f
        rotationX = 0f
        rotationY = 0f
        rotationZ = 0f
        cameraDistance = 8f
        transformOrigin = TransformOrigin.Center
        shape = RectangleShape
        clip = false
        density = drawScope.density
        fontScale = drawScope.fontScale
        size = drawScope.size
    }
}

private class MetaballGlassBackdrop(
    private val graphicsLayer: GraphicsLayer
) : Backdrop {
    var hostCoordinates: LayoutCoordinates? = null
    private val layerScope = MetaballGraphicsLayerScope()
    private val hostToTargetMatrix = Matrix()

    override val isCoordinatesDependent: Boolean get() = true

    override fun DrawScope.drawBackdrop(
        density: Density,
        coordinates: LayoutCoordinates?,
        layerBlock: (GraphicsLayerScope.() -> Unit)?
    ) {
        val hostCoords = hostCoordinates ?: return
        val targetCoords = coordinates ?: return
        if (!hostCoords.isAttached || !targetCoords.isAttached) return

        // Use the full host -> target transform matrix so parent scaleX/scaleY
        // (e.g. LiquidTabBar's 1.03x active press scale) is compensated with
        // sub-pixel accuracy, keeping top and bottom lens refraction 100% centered.
        hostToTargetMatrix.reset()
        val hasMatrix = try {
            targetCoords.transformFrom(hostCoords, hostToTargetMatrix)
            true
        } catch (_: Throwable) {
            false
        }
        val fallbackOffset = if (!hasMatrix) {
            targetCoords.positionInWindow() - hostCoords.positionInWindow()
        } else {
            Offset.Zero
        }

        withTransform({
            if (layerBlock != null) {
                layerScope.reset(this@drawBackdrop)
                layerScope.layerBlock()
                val pivotX = layerScope.transformOrigin.pivotFractionX * size.width
                val pivotY = layerScope.transformOrigin.pivotFractionY * size.height
                translate(-layerScope.translationX, -layerScope.translationY)
                if (layerScope.scaleX != 1f || layerScope.scaleY != 1f) {
                    val sx = if (abs(layerScope.scaleX) > 1e-4f) 1f / layerScope.scaleX else 1f
                    val sy = if (abs(layerScope.scaleY) > 1e-4f) 1f / layerScope.scaleY else 1f
                    scale(sx, sy, Offset(pivotX, pivotY))
                }
                if (layerScope.rotationZ != 0f) {
                    rotate(-layerScope.rotationZ, Offset(pivotX, pivotY))
                }
            }
            if (hasMatrix) {
                transform(hostToTargetMatrix)
            } else {
                translate(-fallbackOffset.x, -fallbackOffset.y)
            }
        }) {
            drawLayer(graphicsLayer)
        }
    }
}

private class LiquidMetaballHostNode(
    private var state: LiquidMetaballGroupState,
    private var backdrop: Backdrop
) : Modifier.Node(),
    DrawModifierNode,
    GlobalPositionAwareModifierNode,
    LayoutAwareModifierNode,
    ObserverModifierNode {

    private var hostCoordinates: LayoutCoordinates? = null
    private var hostGlassLayer: GraphicsLayer? = null
    private var hostGlassBackdrop: MetaballGlassBackdrop? = null

    private val clusterLayers = ArrayList<GraphicsLayer>()
    private val fallbackMaskLayers = ArrayList<GraphicsLayer>()
    private val fallbackGlassLayers = ArrayList<GraphicsLayer>()
    private val fallbackBackdropLayers = ArrayList<GraphicsLayer>()
    private val backdropShaders = ArrayList<RuntimeShader?>()
    private val backdropShaderFailed = ArrayList<Boolean>()
    private val standaloneShaders = ArrayList<RuntimeShader?>()
    private val standaloneShaderFailed = ArrayList<Boolean>()

    private val activeScratch = ArrayList<LiquidDropletEntry>(16)
    private val clustersScratch = ArrayList<DropletCluster>(8)
    private val clusterPool = ArrayList<DropletCluster>(8)
    private val ufParent = IntArray(64)

    private val rectsBuffer = FloatArray(LiquidMetaballShader.MAX_DROPLETS * 4)
    private val radiiBuffer = FloatArray(LiquidMetaballShader.MAX_DROPLETS * 4)
    private val paramsBuffer = FloatArray(LiquidMetaballShader.MAX_DROPLETS * 4)
    private val tintsBuffer = FloatArray(LiquidMetaballShader.MAX_DROPLETS * 4)
    private val bridgeLoBuffer = FloatArray(LiquidMetaballShader.MAX_DROPLETS * 4)
    private val bridgeHiBuffer = FloatArray(LiquidMetaballShader.MAX_DROPLETS * 4)
    private val orderedIndices = IntArray(LiquidMetaballShader.MAX_DROPLETS)
    private val visitedMask = BooleanArray(LiquidMetaballShader.MAX_DROPLETS)

    private var settleFrameScheduled = false
    private val hostStartTimeMark = TimeSource.Monotonic.markNow()

    fun updateParams(newState: LiquidMetaballGroupState, newBackdrop: Backdrop) {
        val stateChanged = state !== newState
        if (stateChanged) {
            if (state.hostGlassBackdrop === hostGlassBackdrop) {
                state.hostGlassBackdrop = null
            }
            state = newState
            if (hostGlassBackdrop != null) {
                state.hostGlassBackdrop = hostGlassBackdrop
            }
        }
        if (stateChanged || backdrop != newBackdrop) {
            backdrop = newBackdrop
            invalidateDraw()
        }
    }

    override fun onAttach() {
        if (state.platterConsumerCount > 0) ensureHostGlassBackdrop()
        observeHostState()
    }

    override fun onDetach() {
        state.updateStats(0, 0, 0f)
        val graphicsContext = requireGraphicsContext()
        clusterLayers.forEach { graphicsContext.releaseGraphicsLayer(it) }
        clusterLayers.clear()
        fallbackMaskLayers.forEach { graphicsContext.releaseGraphicsLayer(it) }
        fallbackMaskLayers.clear()
        fallbackGlassLayers.forEach { graphicsContext.releaseGraphicsLayer(it) }
        fallbackGlassLayers.clear()
        fallbackBackdropLayers.forEach { graphicsContext.releaseGraphicsLayer(it) }
        fallbackBackdropLayers.clear()

        hostGlassLayer?.let { graphicsContext.releaseGraphicsLayer(it) }
        hostGlassLayer = null
        if (state.hostGlassBackdrop === hostGlassBackdrop) {
            state.hostGlassBackdrop = null
        }
        hostGlassBackdrop = null

        backdropShaders.clear()
        backdropShaderFailed.clear()
        standaloneShaders.clear()
        standaloneShaderFailed.clear()
        hostCoordinates = null
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        hostCoordinates = coordinates
        hostGlassBackdrop?.hostCoordinates = if (coordinates.isAttached) coordinates else null
        invalidateDraw()
    }

    override fun onPlaced(coordinates: LayoutCoordinates) {
        hostCoordinates = coordinates
        hostGlassBackdrop?.hostCoordinates = if (coordinates.isAttached) coordinates else null
    }

    override fun onObservedReadsChanged() {
        invalidateDraw()
    }

    private fun observeHostState() {
        observeReads {
            state.version
            state.spacing
            state.colors
            state.optics
            state.physics
            state.platterConsumerCount
            state.prewarmTick
        }
    }

    private fun ensureHostGlassBackdrop() {
        if (hostGlassLayer == null) {
            val layer = requireGraphicsContext().createGraphicsLayer()
            hostGlassLayer = layer
            val mb = MetaballGlassBackdrop(layer)
            hostGlassBackdrop = mb
            state.hostGlassBackdrop = mb
        }
        hostCoordinates?.let { coords ->
            if (coords.isAttached) {
                hostGlassBackdrop?.hostCoordinates = coords
            }
        }
    }

    private fun obtainClusterLayer(index: Int): GraphicsLayer {
        val ctx = requireGraphicsContext()
        while (clusterLayers.size <= index) {
            clusterLayers.add(ctx.createGraphicsLayer())
        }
        return clusterLayers[index]
    }

    private fun obtainFallbackLayers(index: Int): Triple<GraphicsLayer, GraphicsLayer, GraphicsLayer> {
        val ctx = requireGraphicsContext()
        while (fallbackMaskLayers.size <= index) {
            fallbackMaskLayers.add(ctx.createGraphicsLayer())
            fallbackGlassLayers.add(ctx.createGraphicsLayer())
            fallbackBackdropLayers.add(ctx.createGraphicsLayer())
        }
        return Triple(fallbackMaskLayers[index], fallbackGlassLayers[index], fallbackBackdropLayers[index])
    }

    private fun obtainBackdropShader(index: Int): RuntimeShader? {
        while (backdropShaders.size <= index) {
            backdropShaders.add(null)
            backdropShaderFailed.add(false)
        }
        if (backdropShaderFailed[index]) return null
        val cached = backdropShaders[index]
        if (cached != null) return cached
        return try {
            RuntimeShader(LiquidMetaballShader.BACKDROP_SHADER_STRING).also {
                backdropShaders[index] = it
            }
        } catch (_: Throwable) {
            backdropShaderFailed[index] = true
            null
        }
    }

    private fun obtainStandaloneShader(index: Int): RuntimeShader? {
        while (standaloneShaders.size <= index) {
            standaloneShaders.add(null)
            standaloneShaderFailed.add(false)
        }
        if (standaloneShaderFailed[index]) return null
        val cached = standaloneShaders[index]
        if (cached != null) return cached
        return try {
            RuntimeShader(LiquidMetaballShader.STANDALONE_SHADER_STRING).also {
                standaloneShaders[index] = it
            }
        } catch (_: Throwable) {
            standaloneShaderFailed[index] = true
            null
        }
    }

    override fun ContentDrawScope.draw() {
        observeHostState()

        val coords = hostCoordinates ?: run {
            val fallbackCoords = requireLayoutCoordinates()
            hostCoordinates = fallbackCoords
            fallbackCoords
        }
        if (!coords.isAttached || size.width <= 0.5f || size.height <= 0.5f) {
            drawContent()
            return
        }

        val currentState = state
        val colors = currentState.colors
        val optics = currentState.optics
        val physics = currentState.physics
        val spacingPx = currentState.spacing.toPx().coerceAtLeast(0f)
        val contactFilletKPx = min(spacingPx * 1.40f, 40f * density) *
            physics.bridgeStrength.coerceAtLeast(0f)

        // 1. 同步所有成员位置、圆角、形变与瞬时速度
        val nowNanos = hostStartTimeMark.elapsedNow().inWholeNanoseconds.coerceAtLeast(1L)
        activeScratch.clear()
        var anyMoving = false
        for (entry in currentState.entries.values) {
            val prevX = entry.centerX
            val prevY = entry.centerY
            val hadBounds = entry.hasValidBounds
            currentState.syncEntryBounds(entry, coords, this, layoutDirection, nowNanos)
            if (entry.isActive()) {
                activeScratch.add(entry)
                if (hadBounds && (abs(entry.centerX - prevX) > 0.25f || abs(entry.centerY - prevY) > 0.25f)) {
                    anyMoving = true
                } else if (abs(entry.velocityX) > 25f || abs(entry.velocityY) > 25f) {
                    entry.velocityX *= 0.4f
                    entry.velocityY *= 0.4f
                    if (abs(entry.velocityX) <= 25f) entry.velocityX = 0f
                    if (abs(entry.velocityY) <= 25f) entry.velocityY = 0f
                    anyMoving = true
                } else {
                    entry.velocityX = 0f
                    entry.velocityY = 0f
                }
            }
        }

        if (activeScratch.isEmpty()) {
            currentState.updateStats(0, 0, spacingPx)
            drawContent()
            return
        }

        // 2. 评估融合/分离过渡动画与事件回调
        currentState.evaluatePairwiseEvents(activeScratch, spacingPx, nowNanos)

        if (((anyMoving && physics.velocityStretchFactor > 0f) || currentState.hasActiveBridgeAnimations) &&
            !settleFrameScheduled
        ) {
            settleFrameScheduled = true
            currentState.animationScope.launch {
                androidx.compose.runtime.withFrameNanos { }
                settleFrameScheduled = false
                if (isAttached) {
                    invalidateDraw()
                }
            }
        }

        // 3. 空间聚类 (Union-Find)，仅将距离可能相融的同 unionId 组件打包进同一图层
        val hasBackdrop = backdrop !== emptyBackdrop()
        val blurPx = if (hasBackdrop) optics.blurRadius.toPx().coerceAtLeast(0f) else 0f
        val refractPadPx = if (hasBackdrop) optics.refractionAmount.toPx().coerceAtLeast(0f) + 4f else 2f
        val shadowPadPx = optics.shadowRadius.toPx().coerceAtLeast(0f) + abs(optics.shadowOffsetY.toPx()) + 4f
        val padPx = max(blurPx, max(refractPadPx, shadowPadPx))

        buildClusters(currentState, activeScratch, physics)
        currentState.updateStats(activeScratch.size, clustersScratch.size, spacingPx)

        val needPlatterBackdrop = currentState.platterConsumerCount > 0
        val effectiveOptics = if (needPlatterBackdrop) {
            optics.copy(shadowAlpha = 0f)
        } else {
            optics
        }
        val targetGlassLayer = if (needPlatterBackdrop) {
            ensureHostGlassBackdrop()
            hostGlassBackdrop?.hostCoordinates = coords
            hostGlassLayer
        } else {
            null
        }

        val hostDensity = Density(this.density, this.fontScale)
        val hostLayoutDir = this.layoutDirection
        val hostWidth = size.width
        val hostHeight = size.height
        val hostIntSize = IntSize(
            width = ceil(hostWidth).toInt().coerceAtLeast(1),
            height = ceil(hostHeight).toInt().coerceAtLeast(1)
        )

        val drawClustersBlock: DrawScope.() -> Unit = {
            val useShader = isRuntimeShaderSupported()
            for (cIdx in 0 until clustersScratch.size) {
                val cluster = clustersScratch[cIdx]
                val rawLeft = floor(cluster.left - padPx)
                val rawTop = floor(cluster.top - padPx)
                val rawRight = ceil(cluster.right + padPx)
                val rawBottom = ceil(cluster.bottom + padPx)

                // Keep the optical halo and out-of-bounds shadows; skip only fully disjoint clusters.
                if (rawRight < -padPx || rawBottom < -padPx ||
                    rawLeft > hostWidth + padPx || rawTop > hostHeight + padPx) continue

                val originX = rawLeft.coerceIn(-padPx, hostWidth)
                val originY = rawTop.coerceIn(-padPx, hostHeight)
                val maxRight = rawRight.coerceIn(originX + 1f, hostWidth + padPx)
                val maxBottom = rawBottom.coerceIn(originY + 1f, hostHeight + padPx)
                val layerW = ceil(maxRight - originX).toInt().coerceAtLeast(1)
                val layerH = ceil(maxBottom - originY).toInt().coerceAtLeast(1)
                val layerIntSize = IntSize(layerW, layerH)

                if (useShader) {
                    val count = min(cluster.members.size, LiquidMetaballShader.MAX_DROPLETS)
                    val clusterSmoothKPx = if (count > 1) contactFilletKPx else 0f
                    packClusterUniforms(currentState, cluster, count, colors, physics)

                    if (hasBackdrop) {
                        val backdropShader = obtainBackdropShader(cIdx)
                        if (backdropShader != null) {
                            LiquidMetaballShader.bindUniforms(
                                shader = backdropShader,
                                clusterOriginX = originX,
                                clusterOriginY = originY,
                                rectsBuffer = rectsBuffer,
                                radiiBuffer = radiiBuffer,
                                paramsBuffer = paramsBuffer,
                                tintsBuffer = tintsBuffer,
                                bridgeLoBuffer = bridgeLoBuffer,
                                bridgeHiBuffer = bridgeHiBuffer,
                                count = count,
                                smoothKPx = clusterSmoothKPx,
                                breakGapPx = spacingPx,
                                overlapDamping = physics.overlapDamping,
                                colors = colors,
                                optics = effectiveOptics,
                                densityPx = hostDensity.density
                            )
                            val renderEffect = createMetaballBackdropRenderEffect(
                                shader = backdropShader,
                                uniformShaderName = "content",
                                blurRadiusPx = blurPx
                            )
                            if (renderEffect != null) {
                                val layer = obtainClusterLayer(cIdx)
                                layer.renderEffect = renderEffect
                                layer.record(
                                    density = hostDensity,
                                    layoutDirection = hostLayoutDir,
                                    size = layerIntSize
                                ) {
                                    translate(-originX, -originY) {
                                        with(backdrop) {
                                            drawBackdrop(
                                                density = hostDensity,
                                                coordinates = coords,
                                                layerBlock = null
                                            )
                                        }
                                    }
                                }
                                translate(originX, originY) {
                                    drawLayer(layer)
                                }
                                continue
                            }
                        }
                    }

                    val standaloneShader = obtainStandaloneShader(cIdx)
                    if (standaloneShader != null) {
                        LiquidMetaballShader.bindUniforms(
                            shader = standaloneShader,
                            clusterOriginX = originX,
                            clusterOriginY = originY,
                            rectsBuffer = rectsBuffer,
                            radiiBuffer = radiiBuffer,
                            paramsBuffer = paramsBuffer,
                            tintsBuffer = tintsBuffer,
                            bridgeLoBuffer = bridgeLoBuffer,
                            bridgeHiBuffer = bridgeHiBuffer,
                            count = count,
                            smoothKPx = clusterSmoothKPx,
                            breakGapPx = spacingPx,
                            overlapDamping = physics.overlapDamping,
                            colors = colors,
                            optics = effectiveOptics,
                            densityPx = hostDensity.density
                        )
                        translate(originX, originY) {
                            drawRect(
                                brush = ShaderBrush(standaloneShader.asComposeShader()),
                                size = Size(layerW.toFloat(), layerH.toFloat())
                            )
                        }
                        continue
                    }
                }

                // Tier 2 / Tier 3 跨平台低版本降级渲染
                val (maskL, glassL, bgL) = obtainFallbackLayers(cIdx)
                LiquidMetaballFallback.run {
                    drawFallbackCluster(
                        cluster = cluster,
                        backdrop = backdrop,
                        hostCoordinates = coords,
                        hostDensity = hostDensity,
                        hostLayoutDirection = hostLayoutDir,
                        spacingPx = spacingPx,
                        colors = colors,
                        optics = optics,
                        physics = physics,
                        maskLayer = maskL,
                        glassLayer = glassL,
                        backdropLayer = bgL,
                        layerSize = layerIntSize,
                        originX = originX,
                        originY = originY
                    )
                }
            }
        }

        if (targetGlassLayer != null) {
            targetGlassLayer.record(
                density = hostDensity,
                layoutDirection = hostLayoutDir,
                size = hostIntSize
            ) {
                drawClustersBlock()
            }
            drawLayer(targetGlassLayer)
        } else {
            drawClustersBlock()
        }

        // 4. 在所有融合玻璃层上方清晰渲染所有子组件原本内容
        drawContent()
    }

    private fun packClusterUniforms(
        state: LiquidMetaballGroupState,
        cluster: DropletCluster,
        count: Int,
        colors: LiquidMetaballColors,
        physics: LiquidMetaballPhysics
    ) {
        for (idx in 0 until count) {
            visitedMask[idx] = false
        }
        if (count > 0) {
            orderedIndices[0] = 0
            visitedMask[0] = true
            for (step in 1 until count) {
                var chosen = -1
                var bestW = -1f
                for (cand in 0 until count) {
                    if (visitedMask[cand]) continue
                    val candKey = cluster.members[cand].key
                    var maxConn = 0f
                    for (prev in 0 until step) {
                        val prevKey = cluster.members[orderedIndices[prev]].key
                        val w = state.pairBridgeWeight(candKey, prevKey)
                        if (w > maxConn) maxConn = w
                    }
                    if (maxConn >= 0.5f) {
                        chosen = cand
                        break
                    }
                    if (maxConn > bestW) {
                        bestW = maxConn
                        chosen = cand
                    }
                }
                if (chosen < 0) {
                    for (cand in 0 until count) {
                        if (!visitedMask[cand]) {
                            chosen = cand
                            break
                        }
                    }
                }
                orderedIndices[step] = chosen
                visitedMask[chosen] = true
            }
        }

        val defaultSrgb = colors.surfaceColor.convert(ColorSpaces.Srgb)
        for (i in 0 until LiquidMetaballShader.MAX_DROPLETS) {
            val base = i * 4
            if (i < count) {
                val m = cluster.members[orderedIndices[i]]
                val hw = m.effectiveHalfWidth(physics)
                val hh = m.effectiveHalfHeight(physics)
                rectsBuffer[base] = m.centerX
                rectsBuffer[base + 1] = m.centerY
                rectsBuffer[base + 2] = hw
                rectsBuffer[base + 3] = hh

                radiiBuffer[base] = m.radiusTL
                radiiBuffer[base + 1] = m.radiusTR
                radiiBuffer[base + 2] = m.radiusBR
                radiiBuffer[base + 3] = m.radiusBL

                paramsBuffer[base] = m.effectiveAlpha
                paramsBuffer[base + 1] = m.smoothnessScale.coerceAtLeast(0f)
                paramsBuffer[base + 2] = m.curvaturePx
                paramsBuffer[base + 3] = if (m.tint != null) 1f else 0f

                val c = m.tint?.convert(ColorSpaces.Srgb) ?: defaultSrgb
                tintsBuffer[base] = c.red
                tintsBuffer[base + 1] = c.green
                tintsBuffer[base + 2] = c.blue
                tintsBuffer[base + 3] = c.alpha

                for (j in 0 until LiquidMetaballShader.MAX_DROPLETS) {
                    val w = if (j < count) {
                        if (i == j) 1f else state.pairBridgeWeight(m.key, cluster.members[orderedIndices[j]].key)
                    } else {
                        0f
                    }
                    if (j < 4) {
                        bridgeLoBuffer[base + j] = w
                    } else {
                        bridgeHiBuffer[base + (j - 4)] = w
                    }
                }
            } else {
                rectsBuffer[base] = 0f
                rectsBuffer[base + 1] = 0f
                rectsBuffer[base + 2] = 0f
                rectsBuffer[base + 3] = 0f
                radiiBuffer[base] = 0f
                radiiBuffer[base + 1] = 0f
                radiiBuffer[base + 2] = 0f
                radiiBuffer[base + 3] = 0f
                paramsBuffer[base] = 0f
                paramsBuffer[base + 1] = 0f
                paramsBuffer[base + 2] = 0f
                paramsBuffer[base + 3] = 0f
                tintsBuffer[base] = 0f
                tintsBuffer[base + 1] = 0f
                tintsBuffer[base + 2] = 0f
                tintsBuffer[base + 3] = 0f
                for (j in 0 until 4) {
                    bridgeLoBuffer[base + j] = 0f
                    bridgeHiBuffer[base + j] = 0f
                }
            }
        }
    }

    private fun buildClusters(
        state: LiquidMetaballGroupState,
        entries: List<LiquidDropletEntry>,
        physics: LiquidMetaballPhysics
    ) {
        for (c in clustersScratch) {
            c.members.clear()
            clusterPool.add(c)
        }
        clustersScratch.clear()

        val n = entries.size
        if (n == 0) return

        val parent = if (n <= ufParent.size) ufParent else IntArray(n)
        for (i in 0 until n) parent[i] = i

        fun find(x: Int): Int {
            var r = x
            while (parent[r] != r) r = parent[r]
            var curr = x
            while (curr != r) {
                val next = parent[curr]
                parent[curr] = r
                curr = next
            }
            return r
        }

        fun union(a: Int, b: Int) {
            val ra = find(a)
            val rb = find(b)
            if (ra != rb) parent[rb] = ra
        }

        for (i in 0 until n) {
            val a = entries[i]
            for (j in i + 1 until n) {
                val b = entries[j]
                if (a.unionId != b.unionId) continue
                if (state.isPairAnimActive(a.key, b.key)) {
                    union(i, j)
                }
            }
        }

        val rootToCluster = HashMap<Int, DropletCluster>(n)
        for (i in 0 until n) {
            val root = find(i)
            val entry = entries[i]
            val cluster = rootToCluster.getOrPut(root) {
                val pooled = if (clusterPool.isNotEmpty()) {
                    clusterPool.removeAt(clusterPool.lastIndex)
                } else {
                    DropletCluster()
                }
                pooled.unionId = entry.unionId
                pooled.maxZIndex = entry.zIndex
                pooled.left = Float.POSITIVE_INFINITY
                pooled.top = Float.POSITIVE_INFINITY
                pooled.right = Float.NEGATIVE_INFINITY
                pooled.bottom = Float.NEGATIVE_INFINITY
                clustersScratch.add(pooled)
                pooled
            }
            cluster.members.add(entry)
            if (entry.zIndex > cluster.maxZIndex) cluster.maxZIndex = entry.zIndex
            val hw = entry.effectiveHalfWidth(physics)
            val hh = entry.effectiveHalfHeight(physics)
            cluster.left = min(cluster.left, entry.centerX - hw)
            cluster.top = min(cluster.top, entry.centerY - hh)
            cluster.right = max(cluster.right, entry.centerX + hw)
            cluster.bottom = max(cluster.bottom, entry.centerY + hh)
        }

        if (clustersScratch.size > 1) {
            clustersScratch.sortBy { it.maxZIndex }
        }
    }
}

private data class LiquidMetaballMemberElement(
    val state: LiquidMetaballGroupState,
    val key: Any?,
    val unionId: Any,
    val shape: Shape,
    val tint: Color?,
    val smoothnessScale: Float,
    val zIndex: Float,
    val enabled: Boolean,
    val offsetProvider: (() -> Offset)?,
    val scaleProvider: (() -> Float)?,
    val alphaProvider: (() -> Float)?
) : ModifierNodeElement<LiquidMetaballNode>() {
    override fun create(): LiquidMetaballNode = LiquidMetaballNode(
        state = state,
        explicitKey = key,
        unionId = unionId,
        shape = shape,
        tint = tint,
        smoothnessScale = smoothnessScale,
        zIndex = zIndex,
        enabled = enabled,
        offsetProvider = offsetProvider,
        scaleProvider = scaleProvider,
        alphaProvider = alphaProvider
    )

    override fun update(node: LiquidMetaballNode) {
        node.updateParams(
            newState = state,
            newExplicitKey = key,
            newUnionId = unionId,
            newShape = shape,
            newTint = tint,
            newSmoothnessScale = smoothnessScale,
            newZIndex = zIndex,
            newEnabled = enabled,
            newOffsetProvider = offsetProvider,
            newScaleProvider = scaleProvider,
            newAlphaProvider = alphaProvider
        )
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "liquidMetaball"
        properties["state"] = state
        properties["key"] = key
        properties["unionId"] = unionId
        properties["shape"] = shape
        properties["enabled"] = enabled
    }
}

private class LiquidMetaballNode(
    private var state: LiquidMetaballGroupState,
    private var explicitKey: Any?,
    private var unionId: Any,
    private var shape: Shape,
    private var tint: Color?,
    private var smoothnessScale: Float,
    private var zIndex: Float,
    private var enabled: Boolean,
    private var offsetProvider: (() -> Offset)?,
    private var scaleProvider: (() -> Float)?,
    private var alphaProvider: (() -> Float)?
) : Modifier.Node(),
    LayoutModifierNode,
    LayoutAwareModifierNode,
    GlobalPositionAwareModifierNode,
    ModifierLocalModifierNode,
    LiquidMetaballBindingHandoff {

    private var delegatedClaimant: Any? = null
    private var delegatedConfigListener: ((LiquidMetaballTargetConfig) -> Unit)? = null
    private var latestCoordinates: LayoutCoordinates? = null
    private var registeredKey: Any = explicitKey ?: this

    override val providedValues: ModifierLocalMap =
        modifierLocalMapOf(ModifierLocalLiquidMetaballBinding to this)

    private fun currentTargetConfig(): LiquidMetaballTargetConfig =
        LiquidMetaballTargetConfig(
            state = state,
            key = registeredKey,
            unionId = unionId,
            shapeOverride = if (shape is Capsule) null else shape,
            tint = tint,
            smoothnessScale = smoothnessScale,
            zIndex = zIndex,
            enabled = enabled,
            offsetProvider = offsetProvider,
            scaleProvider = scaleProvider,
            alphaProvider = alphaProvider
        )

    override fun claimByPlatter(
        claimant: Any,
        onConfigUpdated: (LiquidMetaballTargetConfig) -> Unit
    ): LiquidMetaballTargetConfig {
        if (delegatedClaimant !== claimant) {
            delegatedClaimant = claimant
            state.removeEntry(registeredKey)
        }
        delegatedConfigListener = onConfigUpdated
        return currentTargetConfig()
    }

    override fun releasePlatterClaim(claimant: Any) {
        if (delegatedClaimant === claimant) {
            delegatedClaimant = null
            delegatedConfigListener = null
            if (isAttached) {
                syncRegistration()
            }
        }
    }

    fun updateParams(
        newState: LiquidMetaballGroupState,
        newExplicitKey: Any?,
        newUnionId: Any,
        newShape: Shape,
        newTint: Color?,
        newSmoothnessScale: Float,
        newZIndex: Float,
        newEnabled: Boolean,
        newOffsetProvider: (() -> Offset)?,
        newScaleProvider: (() -> Float)?,
        newAlphaProvider: (() -> Float)?
    ) {
        val nextKey = newExplicitKey ?: this
        val keyOrStateChanged = state !== newState || registeredKey != nextKey
        if (keyOrStateChanged && delegatedClaimant == null) {
            state.removeEntry(registeredKey)
        }
        state = newState
        explicitKey = newExplicitKey
        registeredKey = nextKey
        unionId = newUnionId
        shape = newShape
        tint = newTint
        smoothnessScale = newSmoothnessScale
        zIndex = newZIndex
        enabled = newEnabled
        offsetProvider = newOffsetProvider
        scaleProvider = newScaleProvider
        alphaProvider = newAlphaProvider

        if (isAttached && delegatedClaimant == null) {
            syncRegistration()
        } else if (delegatedClaimant != null) {
            delegatedConfigListener?.invoke(currentTargetConfig())
            state.bumpVersion()
        }
    }

    override fun onAttach() {
        if (delegatedClaimant == null) {
            syncRegistration()
        }
    }

    override fun onDetach() {
        if (delegatedClaimant == null) {
            state.removeEntry(registeredKey)
        }
        latestCoordinates = null
    }

    override fun onPlaced(coordinates: LayoutCoordinates) {
        latestCoordinates = coordinates
        if (delegatedClaimant == null) {
            syncRegistration()
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        latestCoordinates = coordinates
        if (delegatedClaimant == null) {
            syncRegistration()
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        val hasTransform = offsetProvider != null || scaleProvider != null || alphaProvider != null
        return layout(placeable.width, placeable.height) {
            if (hasTransform) {
                placeable.placeWithLayer(0, 0) {
                    offsetProvider?.let { fn ->
                        val off = fn()
                        translationX = off.x
                        translationY = off.y
                    }
                    scaleProvider?.let { fn ->
                        val s = fn().coerceAtLeast(0f)
                        scaleX = s
                        scaleY = s
                    }
                    alphaProvider?.let { fn ->
                        alpha = fn().coerceIn(0f, 1f)
                    }
                }
            } else {
                placeable.place(0, 0)
            }
        }
    }

    private fun syncRegistration() {
        val entry = state.obtainEntry(registeredKey)
        entry.unionId = unionId
        entry.shape = shape
        entry.tint = tint
        entry.smoothnessScale = smoothnessScale
        entry.zIndex = zIndex
        entry.enabled = enabled
        entry.offsetProvider = offsetProvider
        entry.scaleProvider = scaleProvider
        entry.alphaProvider = alphaProvider
        entry.layoutCoordinates = latestCoordinates
        state.bumpVersion()
    }
}
