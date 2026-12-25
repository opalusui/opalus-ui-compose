package io.github.opalusui.opalus.ui.liquid

import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LiquidMetaballGroupStateTest {

    private fun makeEntry(
        key: Any,
        cx: Float,
        cy: Float,
        w: Float,
        h: Float,
        r: Float,
        unionId: Any = LiquidMetaballDefaultUnion
    ): LiquidDropletEntry = LiquidDropletEntry(key).apply {
        this.unionId = unionId
        this.centerX = cx
        this.centerY = cy
        this.width = w
        this.height = h
        this.radiusTL = r
        this.radiusTR = r
        this.radiusBR = r
        this.radiusBL = r
        this.effectiveAlpha = 1f
        this.hasValidBounds = true
        this.enabled = true
    }

    @Test
    fun edgeGapAndMergeProgressFollowSpacingAndUnionId() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val state = LiquidMetaballGroupState(animationScope = scope, initialSpacing = 24.dp)

        val a = makeEntry("a", cx = 100f, cy = 100f, w = 60f, h = 60f, r = 30f, unionId = "g1")
        val b = makeEntry("b", cx = 172f, cy = 100f, w = 60f, h = 60f, r = 30f, unionId = "g1")
        val c = makeEntry("c", cx = 140f, cy = 100f, w = 60f, h = 60f, r = 30f, unionId = "g2")

        state.entries["a"] = a
        state.entries["b"] = b
        state.entries["c"] = c
        state.updateStats(active = 3, clusters = 2, spacingPx = 24f)

        // a 与 b 中心距 72px，半径各 30px，边缘间距为 12px -> spacing 24px 下进度应为 0.5f
        val gapAB = LiquidMetaballGroupState.computeEdgeGapPx(a, b)
        assertEquals(12f, gapAB, absoluteTolerance = 0.01f)
        assertEquals(0.5f, state.mergeProgress("a", "b"), absoluteTolerance = 0.01f)
        assertTrue(state.isMerged("a", "b"))

        // a 与 c 即使重叠，因为 unionId 不同，融合进度必须为 0f
        assertEquals(0f, state.mergeProgress("a", "c"))
        assertFalse(state.isMerged("a", "c"))

        // 拉开 b 到 196px (边缘间距 36px > spacing 24px)
        b.centerX = 196f
        assertEquals(0f, state.mergeProgress("a", "b"))
        assertFalse(state.isMerged("a", "b"))
    }

    @Test
    fun velocityStretchExpandsAlongMotionAxisWithinBounds() {
        val physics = LiquidMetaballDefaults.physics(
            velocityStretchFactor = 0.15f,
            maxVelocityStretch = 0.20f
        )
        val entry = makeEntry("v", cx = 100f, cy = 100f, w = 80f, h = 40f, r = 20f).apply {
            velocityX = 2000f
            velocityY = 0f
        }
        val stretchedHalfW = entry.effectiveHalfWidth(physics)
        assertTrue(stretchedHalfW > 40f)
        assertTrue(stretchedHalfW <= 40f * 1.201f)
    }

    @Test
    fun pairwiseEventsFireOnMergeAndSeparationTransitions() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val log = mutableListOf<String>()
        val state = LiquidMetaballGroupState(
            animationScope = scope,
            initialSpacing = 24.dp,
            initialEvents = LiquidMetaballEvents(
                onMerged = { a, b -> log.add("merged:$a-$b") },
                onSeparated = { a, b -> log.add("separated:$a-$b") }
            )
        )

        val a = makeEntry("a", cx = 100f, cy = 100f, w = 60f, h = 60f, r = 30f)
        val b = makeEntry("b", cx = 220f, cy = 100f, w = 60f, h = 60f, r = 30f)
        val list = listOf(a, b)

        // 初始分离
        state.evaluatePairwiseEvents(list, spacingPx = 24f)
        assertTrue(log.isEmpty())

        // 拉近融合 (gap = 4px -> progress > 0.35f)
        b.centerX = 164f
        state.evaluatePairwiseEvents(list, spacingPx = 24f)
        assertEquals(listOf("merged:a-b"), log)

        // 再次拉开分离
        b.centerX = 220f
        state.evaluatePairwiseEvents(list, spacingPx = 24f)
        assertEquals(listOf("merged:a-b", "separated:a-b"), log)
    }

    @Test
    fun disconnectHysteresisBreaksAtSpacingWithoutResidue() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val state = LiquidMetaballGroupState(
            animationScope = scope,
            initialSpacing = 24.dp,
            initialPhysics = LiquidMetaballDefaults.physics(bridgeStrength = 0.85f)
        )
        val a = makeEntry("a", cx = 100f, cy = 100f, w = 60f, h = 60f, r = 30f)
        val b = makeEntry("b", cx = 183f, cy = 100f, w = 60f, h = 60f, r = 30f) // gap = 23f
        val list = listOf(a, b)

        // 从远端逼近至 gap = 23f（高于 connectGap = ~20.1f）尚未桥接
        state.evaluatePairwiseEvents(list, spacingPx = 24f)
        assertFalse(state.isPairBridged("a", "b"))

        // 深入至 gap = 18f 触发液桥连通
        b.centerX = 178f
        state.evaluatePairwiseEvents(list, spacingPx = 24f)
        assertTrue(state.isPairBridged("a", "b"))

        // 拉开至 22f 仍在迟滞区间内保持粘连，直到越过 spacing (24f) 瞬间彻底断开
        b.centerX = 182f
        state.evaluatePairwiseEvents(list, spacingPx = 24f)
        assertTrue(state.isPairBridged("a", "b"))

        b.centerX = 184.5f // gap = 24.5f > 24f
        state.evaluatePairwiseEvents(list, spacingPx = 24f)
        assertFalse(state.isPairBridged("a", "b"))

        // 断开后小幅回退到 22f 也不会重新吸附出形变，直至重新跨过 connectGap
        b.centerX = 182f
        state.evaluatePairwiseEvents(list, spacingPx = 24f)
        assertFalse(state.isPairBridged("a", "b"))
    }

    @Test
    fun timedCoalesceAndRecoilAnimationsAreSmooth() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val state = LiquidMetaballGroupState(
            animationScope = scope,
            initialSpacing = 28.dp,
            initialPhysics = LiquidMetaballDefaults.physics(bridgeStrength = 0.80f)
        )
        val a = makeEntry("a", cx = 100f, cy = 100f, w = 60f, h = 60f, r = 30f)
        val b = makeEntry("b", cx = 200f, cy = 100f, w = 60f, h = 60f, r = 30f) // gap = 40f > 28f
        val list = listOf(a, b)

        // 1. 初始远距离：weight 严格为 0，无动画激活
        state.evaluatePairwiseEvents(list, spacingPx = 28f, nowNanos = 0L)
        assertEquals(0f, state.pairBridgeWeight("a", "b"))
        assertFalse(state.isPairAnimActive("a", "b"))

        // 2. 靠近进入阈值 (gap = 12f <= ~21.8f)：不会在首帧跳满，而是经 220ms 过渡吸合
        b.centerX = 172f
        state.evaluatePairwiseEvents(list, spacingPx = 28f, nowNanos = 10_000_000L)
        assertEquals(0f, state.pairBridgeWeight("a", "b"), absoluteTolerance = 0.01f)
        assertTrue(state.hasActiveBridgeAnimations)

        state.evaluatePairwiseEvents(list, spacingPx = 28f, nowNanos = 100_000_000L)
        val midApproachW = state.pairBridgeWeight("a", "b")
        assertTrue(midApproachW in 0.2f..0.95f, "Expected smooth approach weight in (0.2..0.95), was $midApproachW")

        state.evaluatePairwiseEvents(list, spacingPx = 28f, nowNanos = 240_000_000L)
        assertEquals(1f, state.pairBridgeWeight("a", "b"), absoluteTolerance = 0.001f)
        assertFalse(state.hasActiveBridgeAnimations)

        // 3. 拉开超过 spacing (gap = 34f > 28f)：触发 ~260ms 液滴回弹动画而非瞬间消失
        b.centerX = 194f
        state.evaluatePairwiseEvents(list, spacingPx = 28f, nowNanos = 300_000_000L)
        assertFalse(state.isPairBridged("a", "b"))
        assertTrue(state.isPairAnimActive("a", "b"))
        assertEquals(1f, state.pairBridgeWeight("a", "b"), absoluteTolerance = 0.01f)

        state.evaluatePairwiseEvents(list, spacingPx = 28f, nowNanos = 420_000_000L)
        val midRecoilW = state.pairBridgeWeight("a", "b")
        assertTrue(midRecoilW in 0.1f..0.8f, "Expected smooth recoil weight in (0.1..0.8), was $midRecoilW")

        state.evaluatePairwiseEvents(list, spacingPx = 28f, nowNanos = 580_000_000L)
        assertEquals(0f, state.pairBridgeWeight("a", "b"), absoluteTolerance = 0.001f)
        assertFalse(state.isPairAnimActive("a", "b"))
        assertFalse(state.hasActiveBridgeAnimations)
    }

    @Test
    fun transientPressBridgeInHysteresisZonePinchesOffAfterRelease() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        val state = LiquidMetaballGroupState(
            animationScope = scope,
            initialSpacing = 16.dp,
            initialPhysics = LiquidMetaballDefaults.physics(bridgeStrength = 0.70f)
        )
        // spacingPx = 16f, connectGapPx = 16 * (0.62 + 0.14) = 12.16f
        val a = makeEntry("a", cx = 100f, cy = 100f, w = 60f, h = 44f, r = 22f)
        val b = makeEntry("b", cx = 174f, cy = 100f, w = 60f, h = 44f, r = 22f) // resting gap = 14f
        val list = listOf(a, b)

        // 1. 静止 14px (> 12.16px)：未融合
        state.evaluatePairwiseEvents(list, spacingPx = 16f, nowNanos = 0L)
        assertFalse(state.isPairBridged("a", "b"))

        // 2. 按下膨胀使间距缩至 11px (<= 12.16px)：触发拉丝融合
        b.centerX = 171f
        state.evaluatePairwiseEvents(list, spacingPx = 16f, nowNanos = 10_000_000L)
        assertTrue(state.isPairBridged("a", "b"))
        state.evaluatePairwiseEvents(list, spacingPx = 16f, nowNanos = 260_000_000L)
        assertEquals(1f, state.pairBridgeWeight("a", "b"), absoluteTolerance = 0.001f)

        // 3. 松手回弹回静止 14px (处于迟滞拉伸区 12.16..16px)：短暂拉丝保持，且保持帧循环驱动
        b.centerX = 174f
        state.evaluatePairwiseEvents(list, spacingPx = 16f, nowNanos = 300_000_000L)
        assertTrue(state.isPairBridged("a", "b"))
        assertTrue(state.hasActiveBridgeAnimations)

        // 4. 超过 ~140ms 表面张力保持时间后自动崩断，再经 ~260ms 平滑回弹还原
        state.evaluatePairwiseEvents(list, spacingPx = 16f, nowNanos = 450_000_000L)
        assertFalse(state.isPairBridged("a", "b"))
        assertTrue(state.hasActiveBridgeAnimations)

        state.evaluatePairwiseEvents(list, spacingPx = 16f, nowNanos = 750_000_000L)
        assertEquals(0f, state.pairBridgeWeight("a", "b"), absoluteTolerance = 0.001f)
        assertFalse(state.isPairAnimActive("a", "b"))
        assertFalse(state.hasActiveBridgeAnimations)
    }

    @Test
    fun shaderSourcesContainExpectedUniforms() {
        listOf(
            LiquidMetaballShader.BACKDROP_SHADER_STRING,
            LiquidMetaballShader.STANDALONE_SHADER_STRING
        ).forEach { src ->
            assertTrue(src.contains("uClusterOrigin"))
            assertTrue(src.contains("uRects"))
            assertTrue(src.contains("uRadii"))
            assertTrue(src.contains("uParams"))
            assertTrue(src.contains("uTints"))
            assertTrue(src.contains("uBridgeLo"))
            assertTrue(src.contains("uBridgeHi"))
            assertTrue(src.contains("uSmoothK"))
            assertTrue(src.contains("uBreakGap"))
            assertTrue(src.contains("uOverlapDamping"))
            assertTrue(src.contains("uAdaptiveLuminance"))
        }
        assertTrue(LiquidTabBarDefaults.optics().adaptiveLuminance)
        assertTrue(LiquidMetaballDefaults.optics().adaptiveLuminance)
        assertTrue(LiquidMetaballShader.BACKDROP_SHADER_STRING.contains("uniform shader content"))
        assertFalse(LiquidMetaballShader.STANDALONE_SHADER_STRING.contains("uniform shader content"))
    }
}
