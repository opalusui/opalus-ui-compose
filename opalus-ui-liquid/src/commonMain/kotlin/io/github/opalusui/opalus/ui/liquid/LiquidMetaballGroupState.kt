package io.github.opalusui.opalus.ui.liquid

import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.yield
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.modifier.modifierLocalOf
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.shapes.Capsule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * 默认融球子组标识：同属于一个 [LiquidMetaballGroupState] 且 [unionId] 相同的组件在距离接近时会融在一起。
 */
object LiquidMetaballDefaultUnion

internal interface LiquidMetaballBindingHandoff {
    fun claimByPlatter(
        claimant: Any,
        onConfigUpdated: (LiquidMetaballTargetConfig) -> Unit
    ): LiquidMetaballTargetConfig?
    fun releasePlatterClaim(claimant: Any)
}

internal data class LiquidMetaballTargetConfig(
    val state: LiquidMetaballGroupState,
    val key: Any,
    val unionId: Any,
    val shapeOverride: Shape?,
    val tint: Color?,
    val smoothnessScale: Float,
    val zIndex: Float,
    val enabled: Boolean,
    val offsetProvider: (() -> Offset)?,
    val scaleProvider: (() -> Float)?,
    val alphaProvider: (() -> Float)?
)

internal val ModifierLocalLiquidMetaballBinding =
    modifierLocalOf<LiquidMetaballBindingHandoff?> { null }

/**
 * 单个注册进入融球组的水滴几何与光学状态记录。
 */
internal class LiquidDropletEntry(
    val key: Any
) {
    var unionId: Any = LiquidMetaballDefaultUnion
    var shape: Shape = Capsule()
    var tint: Color? = null
    var smoothnessScale: Float = 1f
    var zIndex: Float = 0f
    var enabled: Boolean = true

    var layoutCoordinates: LayoutCoordinates? = null
    var offsetProvider: (() -> Offset)? = null
    var scaleProvider: (() -> Float)? = null
    var alphaProvider: (() -> Float)? = null
    var applyProvidersToBounds: Boolean = true
    var frameSnapshotObserver: (() -> Unit)? = null

    var centerX: Float = 0f
    var centerY: Float = 0f
    var width: Float = 0f
    var height: Float = 0f
    var radiusTL: Float = 0f
    var radiusTR: Float = 0f
    var radiusBR: Float = 0f
    var radiusBL: Float = 0f
    var curvaturePx: Float = 0f
    var effectiveAlpha: Float = 1f
    var hasValidBounds: Boolean = false

    // 帧间速度追踪，用于轻微动态流体拉伸
    var prevCenterX: Float = 0f
    var prevCenterY: Float = 0f
    var lastFrameNanos: Long = 0L
    var velocityX: Float = 0f
    var velocityY: Float = 0f

    fun isActive(): Boolean =
        enabled && hasValidBounds && width > 0.5f && height > 0.5f && effectiveAlpha > 0.005f

    fun effectiveHalfWidth(physics: LiquidMetaballPhysics): Float {
        val base = width * 0.5f
        if (physics.velocityStretchFactor <= 0f) return base
        val speedNorm = (abs(velocityX) / 1600f).coerceIn(0f, 1.5f)
        val crossNorm = (abs(velocityY) / 1600f).coerceIn(0f, 1.5f)
        val stretch = ((speedNorm - crossNorm * 0.35f) * physics.velocityStretchFactor)
            .coerceIn(-physics.maxVelocityStretch * 0.5f, physics.maxVelocityStretch)
        return (base * (1f + stretch)).coerceAtLeast(1f)
    }

    fun effectiveHalfHeight(physics: LiquidMetaballPhysics): Float {
        val base = height * 0.5f
        if (physics.velocityStretchFactor <= 0f) return base
        val speedNorm = (abs(velocityY) / 1600f).coerceIn(0f, 1.5f)
        val crossNorm = (abs(velocityX) / 1600f).coerceIn(0f, 1.5f)
        val stretch = ((speedNorm - crossNorm * 0.35f) * physics.velocityStretchFactor)
            .coerceIn(-physics.maxVelocityStretch * 0.5f, physics.maxVelocityStretch)
        return (base * (1f + stretch)).coerceAtLeast(1f)
    }
}

internal class DropletCluster {
    var unionId: Any = LiquidMetaballDefaultUnion
    var maxZIndex: Float = 0f
    var left: Float = 0f
    var top: Float = 0f
    var right: Float = 0f
    var bottom: Float = 0f
    val members: MutableList<LiquidDropletEntry> = ArrayList(8)
}

/**
 * iOS 27 HIG 规范：流体融球组状态管理机 (LiquidMetaballGroupState)
 *
 * 管理挂载在同一组内的所有 [Modifier.liquidMetaball] 成员几何状态、
 * 空间簇划分、距离融合进度 [mergeProgress] 与生命周期事件。
 */
@Stable
class LiquidMetaballGroupState(
    val animationScope: CoroutineScope,
    initialSpacing: Dp = 24.dp,
    initialColors: LiquidMetaballColors = LiquidMetaballDefaults.colors(),
    initialOptics: LiquidMetaballOptics = LiquidMetaballDefaults.optics(),
    initialPhysics: LiquidMetaballPhysics = LiquidMetaballDefaults.physics(),
    initialEvents: LiquidMetaballEvents = LiquidMetaballDefaults.events()
) {
    var spacing: Dp by mutableStateOf(initialSpacing)
    var colors: LiquidMetaballColors by mutableStateOf(initialColors)
    var optics: LiquidMetaballOptics by mutableStateOf(initialOptics)
    var physics: LiquidMetaballPhysics by mutableStateOf(initialPhysics)
    var events: LiquidMetaballEvents by mutableStateOf(initialEvents)

    internal var frostedBackdrop: Backdrop? by mutableStateOf(null)
    internal var hostGlassBackdrop: Backdrop? by mutableStateOf(null)
    internal var platterConsumerCount: Int by mutableIntStateOf(0)
    internal var lastSpacingPx: Float by mutableFloatStateOf(0f)

    internal val entries = LinkedHashMap<Any, LiquidDropletEntry>()
    internal var version by mutableIntStateOf(0)
        private set

    internal var activeCountSnapshot by mutableIntStateOf(0)
        private set
    internal var clusterCountSnapshot by mutableIntStateOf(0)
        private set

    internal var prewarmTick by mutableIntStateOf(0)
        private set

    private class PairBridgeAnimState(
        var targetBridged: Boolean,
        var weight: Float,
        var startWeight: Float,
        var startNanos: Long,
        var durationNanos: Long,
        /**
         * 处于迟滞拉伸区 (connectGapPx < gap <= breakGapPx) 的起始时间戳 (ns)。
         * 模拟流体表面张力：短暂拉丝保持，但若持续停留在稳定融合阈值之外，则在约 140ms 后自然崩断还原，
         * 避免按压膨胀临时拉丝后在松手回弹时被永久锁死在融合态。
         */
        var overstretchedSinceNanos: Long = -1L
    )

    private val pairMergedStates = HashMap<Pair<Any, Any>, Boolean>()
    private val pairAnims = HashMap<Pair<Any, Any>, PairBridgeAnimState>()
    private val pendingEvents = ArrayList<() -> Unit>()
    private var eventDispatchScheduled = false

    internal var hasActiveBridgeAnimations: Boolean = false
        private set

    val activeDropletCount: Int get() = activeCountSnapshot
    val clusterCount: Int get() = clusterCountSnapshot

    private fun orderedPairKey(keyA: Any, keyB: Any): Pair<Any, Any> =
        if (keyA.hashCode() <= keyB.hashCode()) keyA to keyB else keyB to keyA

    internal fun obtainEntry(key: Any): LiquidDropletEntry {
        return entries.getOrPut(key) { LiquidDropletEntry(key) }
    }

    internal fun removeEntry(key: Any) {
        if (entries.remove(key) != null) {
            pairMergedStates.keys.removeAll { it.first == key || it.second == key }
            pairAnims.keys.removeAll { it.first == key || it.second == key }
            bumpVersion()
        }
    }

    internal fun registerPlatterConsumer() {
        platterConsumerCount += 1
        bumpVersion()
    }

    internal fun unregisterPlatterConsumer() {
        platterConsumerCount = (platterConsumerCount - 1).coerceAtLeast(0)
        bumpVersion()
    }

    internal fun bumpVersion() {
        version += 1
    }

    internal fun updateStats(active: Int, clusters: Int, spacingPx: Float) {
        lastSpacingPx = spacingPx
        if (activeCountSnapshot != active) activeCountSnapshot = active
        if (clusterCountSnapshot != clusters) clusterCountSnapshot = clusters
    }

    /**
     * 查询组内任意两个已注册组件当前的融合进度 [0f..1f]。
     * - `0f` 表示边缘间距大于等于融球触发半径 (`spacing`)，完全分离；
     * - `1f` 表示两者边缘已经接触或重叠，处于完整融合态。
     */
    fun mergeProgress(keyA: Any, keyB: Any): Float {
        // 读取 version 使其可在 Compose 中响应式观察
        @Suppress("UNUSED_VARIABLE")
        val v = version
        val a = entries[keyA] ?: return 0f
        val b = entries[keyB] ?: return 0f
        if (!a.isActive() || !b.isActive() || a.unionId != b.unionId) return 0f
        val spacingPx = lastSpacingPx
        if (spacingPx <= 0.5f) return 0f
        val gap = computeEdgeGapPx(a, b)
        return (1f - (gap / spacingPx)).coerceIn(0f, 1f)
    }

    /**
     * 判断两个组件当前是否处于液桥连通融合状态。
     */
    fun isMerged(keyA: Any, keyB: Any): Boolean =
        isPairBridged(keyA, keyB) || mergeProgress(keyA, keyB) >= physics.mergeEventThreshold

    internal fun isPairBridged(keyA: Any, keyB: Any): Boolean {
        if (keyA == keyB) return false
        return pairAnims[orderedPairKey(keyA, keyB)]?.targetBridged == true
    }

    internal fun pairBridgeWeight(keyA: Any, keyB: Any): Float {
        if (keyA == keyB) return 1f
        return pairAnims[orderedPairKey(keyA, keyB)]?.weight ?: 0f
    }

    internal fun isPairAnimActive(keyA: Any, keyB: Any): Boolean {
        if (keyA == keyB) return false
        val anim = pairAnims[orderedPairKey(keyA, keyB)] ?: return false
        return anim.targetBridged || anim.weight > 0.002f
    }

    internal fun updateBridgesAndEvents(
        activeEntries: List<LiquidDropletEntry>,
        spacingPx: Float,
        nowNanos: Long = -1L
    ) {
        val breakGapPx = spacingPx.coerceAtLeast(0f)
        val connectRatio = (0.62f + 0.20f * physics.bridgeStrength).coerceIn(0.35f, 0.85f)
        val connectGapPx = breakGapPx * connectRatio

        val ev = events
        val activeSet = HashSet<Pair<Any, Any>>(activeEntries.size * 2)
        var anyAnimating = false

        for (i in 0 until activeEntries.size) {
            val a = activeEntries[i]
            for (j in i + 1 until activeEntries.size) {
                val b = activeEntries[j]
                if (a.unionId != b.unionId) continue
                val pairKey = orderedPairKey(a.key, b.key)
                activeSet.add(pairKey)

                val gap = computeEdgeGapPx(a, b)
                val existing = pairAnims[pairKey]
                val wasBridged = existing?.targetBridged ?: false
                val overstretchHoldNanos = 140_000_000L
                val nowBridged = if (breakGapPx <= 0.5f) {
                    gap <= 0.5f
                } else if (wasBridged) {
                    val state = existing
                    if (gap > breakGapPx) {
                        state.overstretchedSinceNanos = -1L
                        false
                    } else if (gap > connectGapPx && nowNanos >= 0L) {
                        val since = state.overstretchedSinceNanos
                        if (since < 0L) {
                            state.overstretchedSinceNanos = nowNanos
                            anyAnimating = true
                            true
                        } else if (nowNanos - since >= overstretchHoldNanos) {
                            state.overstretchedSinceNanos = -1L
                            false
                        } else {
                            anyAnimating = true
                            true
                        }
                    } else {
                        state.overstretchedSinceNanos = -1L
                        true
                    }
                } else {
                    existing?.overstretchedSinceNanos = -1L
                    gap <= connectGapPx
                }

                if (existing == null) {
                    val initW = if (nowBridged) 1f else 0f
                    pairAnims[pairKey] = PairBridgeAnimState(
                        targetBridged = nowBridged,
                        weight = initW,
                        startWeight = initW,
                        startNanos = if (nowNanos >= 0L) nowNanos else 0L,
                        durationNanos = 0L
                    )
                } else if (nowNanos < 0L) {
                    existing.targetBridged = nowBridged
                    existing.weight = if (nowBridged) 1f else 0f
                    existing.startWeight = existing.weight
                    existing.durationNanos = 0L
                } else {
                    if (existing.targetBridged != nowBridged) {
                        existing.targetBridged = nowBridged
                        existing.startWeight = existing.weight
                        existing.startNanos = nowNanos
                        existing.durationNanos = if (nowBridged) {
                            220_000_000L
                        } else {
                            260_000_000L
                        }
                    }
                    if (existing.durationNanos > 0L) {
                        val elapsed = (nowNanos - existing.startNanos).coerceAtLeast(0L)
                        val rawT = (elapsed.toFloat() / existing.durationNanos.toFloat()).coerceIn(0f, 1f)
                        if (rawT >= 1f) {
                            existing.weight = if (existing.targetBridged) 1f else 0f
                            existing.durationNanos = 0L
                        } else {
                            anyAnimating = true
                            existing.weight = if (existing.targetBridged) {
                                // 柔和液桥吸合过渡：快速伸出后自然饱满合拢
                                val inv = 1f - rawT
                                val eased = 1f - inv * inv * inv
                                (existing.startWeight + (1f - existing.startWeight) * eased).coerceIn(0f, 1f)
                            } else {
                                // 水滴表面张力回弹收缩：越过断开阈值后平滑还原回原始形状
                                val inv = 1f - rawT
                                val decay = inv * inv
                                (existing.startWeight * decay).coerceIn(0f, 1f)
                            }
                        }
                    }
                }

                if (ev.onMerged != null || ev.onSeparated != null) {
                    val prevEventState = pairMergedStates[pairKey]
                    if (prevEventState == null) {
                        pairMergedStates[pairKey] = nowBridged
                    } else if (prevEventState != nowBridged) {
                        pairMergedStates[pairKey] = nowBridged
                        if (nowBridged) {
                            ev.onMerged?.let { cb -> pendingEvents.add { cb(pairKey.first, pairKey.second) } }
                        } else {
                            ev.onSeparated?.let { cb -> pendingEvents.add { cb(pairKey.first, pairKey.second) } }
                        }
                    }
                }
            }
        }

        // 清理已下线/切换 unionId 的旧连接
        pairAnims.keys.retainAll(activeSet)
        hasActiveBridgeAnimations = anyAnimating

        if (pendingEvents.isNotEmpty() && !eventDispatchScheduled) {
            eventDispatchScheduled = true
            animationScope.launch {
                if (coroutineContext[MonotonicFrameClock] != null) {
                    withFrameNanos { }
                } else {
                    yield()
                }
                eventDispatchScheduled = false
                if (pendingEvents.isNotEmpty()) {
                    val snapshot = pendingEvents.toList()
                    pendingEvents.clear()
                    snapshot.forEach { it() }
                }
            }
        }
    }

    internal fun evaluatePairwiseEvents(
        activeEntries: List<LiquidDropletEntry>,
        spacingPx: Float,
        nowNanos: Long = -1L
    ) {
        updateBridgesAndEvents(activeEntries, spacingPx, nowNanos)
    }

    /**
     * 预热着色器与渲染图层，避免首次融球触发时编译卡顿。
     */
    suspend fun prewarm() {
        withFrameNanos { }
        prewarmTick += 1
        withFrameNanos { }
    }

    internal fun syncEntryBounds(
        entry: LiquidDropletEntry,
        hostCoordinates: LayoutCoordinates,
        density: Density,
        layoutDirection: LayoutDirection,
        nowNanos: Long
    ) {
        val childCoords = entry.layoutCoordinates
        if (childCoords == null || !childCoords.isAttached || !hostCoordinates.isAttached) {
            entry.hasValidBounds = false
            return
        }

        val box: Rect = try {
            hostCoordinates.localBoundingBoxOf(childCoords, clipBounds = false)
        } catch (_: Throwable) {
            entry.hasValidBounds = false
            return
        }

        entry.frameSnapshotObserver?.invoke()
        val rawOffset = entry.offsetProvider?.invoke() ?: Offset.Zero
        val rawScale = (entry.scaleProvider?.invoke() ?: 1f).coerceAtLeast(0f)
        val extraAlpha = (entry.alphaProvider?.invoke() ?: 1f).coerceIn(0f, 1f)

        val extraOffset = if (entry.applyProvidersToBounds) rawOffset else Offset.Zero
        val extraScale = if (entry.applyProvidersToBounds) rawScale else 1f

        val baseW = box.width
        val baseH = box.height
        val scaledW = baseW * extraScale
        val scaledH = baseH * extraScale
        val cx = box.center.x + extraOffset.x
        val cy = box.center.y + extraOffset.y

        if (entry.hasValidBounds && entry.lastFrameNanos > 0L && nowNanos > entry.lastFrameNanos) {
            val dt = ((nowNanos - entry.lastFrameNanos) / 1_000_000_000.0).toFloat().coerceIn(0.004f, 0.05f)
            val instVx = (cx - entry.prevCenterX) / dt
            val instVy = (cy - entry.prevCenterY) / dt
            entry.velocityX = entry.velocityX * 0.65f + instVx * 0.35f
            entry.velocityY = entry.velocityY * 0.65f + instVy * 0.35f
        } else {
            entry.velocityX = 0f
            entry.velocityY = 0f
        }

        entry.prevCenterX = cx
        entry.prevCenterY = cy
        entry.lastFrameNanos = nowNanos

        entry.centerX = cx
        entry.centerY = cy
        entry.width = scaledW
        entry.height = scaledH
        entry.effectiveAlpha = extraAlpha
        entry.hasValidBounds = true

        if (scaledW > 0.5f && scaledH > 0.5f) {
            val size = Size(scaledW, scaledH)
            val radii = entry.shape.extractCornerRadii(size, layoutDirection, density)
            val maxR = min(scaledW, scaledH) * 0.5f
            entry.radiusTL = radii.topLeft.coerceIn(0f, maxR)
            entry.radiusTR = radii.topRight.coerceIn(0f, maxR)
            entry.radiusBR = radii.bottomRight.coerceIn(0f, maxR)
            entry.radiusBL = radii.bottomLeft.coerceIn(0f, maxR)
            entry.curvaturePx = entry.shape.extractCurvaturePx(density) * extraScale
        }
    }

    internal companion object {
        /**
         * 近似计算两个圆角矩形之间的最小边缘距离 (像素)。负数表示已经相交重叠。
         */
        fun computeEdgeGapPx(a: LiquidDropletEntry, b: LiquidDropletEntry): Float {
            val dx = abs(a.centerX - b.centerX)
            val dy = abs(a.centerY - b.centerY)
            val halfW = (a.width + b.width) * 0.5f
            val halfH = (a.height + b.height) * 0.5f

            val avgRa = (a.radiusTL + a.radiusTR + a.radiusBR + a.radiusBL) * 0.25f
            val avgRb = (b.radiusTL + b.radiusTR + b.radiusBR + b.radiusBL) * 0.25f
            val cornerComp = min(avgRa, min(a.width, a.height) * 0.5f) +
                min(avgRb, min(b.width, b.height) * 0.5f)

            val qx = max(dx - (halfW - cornerComp), 0f)
            val qy = max(dy - (halfH - cornerComp), 0f)
            return if (qx > 0f && qy > 0f) {
                hypot(qx, qy) - cornerComp
            } else {
                max(dx - halfW, dy - halfH)
            }
        }
    }
}

/**
 * 记住并创建一个流体融球组状态机 [LiquidMetaballGroupState]。
 */
@Composable
fun rememberLiquidMetaballGroupState(
    spacing: Dp = 24.dp,
    colors: LiquidMetaballColors = LiquidMetaballDefaults.colors(),
    optics: LiquidMetaballOptics = LiquidMetaballDefaults.optics(),
    physics: LiquidMetaballPhysics = LiquidMetaballDefaults.physics(),
    events: LiquidMetaballEvents = LiquidMetaballDefaults.events()
): LiquidMetaballGroupState {
    val scope = rememberCoroutineScope()
    val state = remember(scope) {
        LiquidMetaballGroupState(
            animationScope = scope,
            initialSpacing = spacing,
            initialColors = colors,
            initialOptics = optics,
            initialPhysics = physics,
            initialEvents = events
        )
    }

    SideEffect {
        if (state.spacing != spacing) {
            state.spacing = spacing
            state.bumpVersion()
        }
        if (state.colors != colors) {
            state.colors = colors
            state.bumpVersion()
        }
        if (state.optics != optics) {
            state.optics = optics
            state.bumpVersion()
        }
        if (state.physics != physics) {
            state.physics = physics
            state.bumpVersion()
        }
        state.events = events
    }

    return state
}
