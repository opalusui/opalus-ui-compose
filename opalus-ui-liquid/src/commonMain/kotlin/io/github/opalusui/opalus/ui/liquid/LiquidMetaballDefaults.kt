package io.github.opalusui.opalus.ui.liquid

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * iOS 27 HIG 规范：流体融球组颜色与表面材质令牌 (LiquidMetaballColors)
 */
@Immutable
data class LiquidMetaballColors(
    val surfaceColor: Color,
    val borderColor: Color,
    val highlightColor: Color,
    val shadowColor: Color,
    val innerShadowColor: Color
)

/**
 * iOS 27 HIG 规范：流体融球组光学折射与高光阴影令牌 (LiquidMetaballOptics)
 */
@Immutable
data class LiquidMetaballOptics(
    val blurRadius: Dp = 4.dp,
    val refractionHeight: Dp = 14.dp,
    val refractionAmount: Dp = 10.dp,
    val depthEffect: Float = 0.35f,
    val chromaticAberration: Boolean = false,
    val chromaticAberrationAmount: Float = 0.45f,
    val highlightAlpha: Float = 0.36f,
    val highlightAngleDegrees: Float = -55f,
    val highlightFalloff: Float = 2.6f,
    val highlightWidth: Dp = 1.6.dp,
    val borderWidth: Dp = 0.75.dp,
    val shadowRadius: Dp = 10.dp,
    val shadowOffsetY: Dp = 3.dp,
    val shadowAlpha: Float = 0.28f,
    val innerShadowRadius: Dp = 5.dp,
    val innerShadowAlpha: Float = 0.18f,
    val adaptiveLuminance: Boolean = true
)

/**
 * iOS 27 HIG 规范：流体融球组形变物理与吸合策略令牌 (LiquidMetaballPhysics)
 */
@Immutable
data class LiquidMetaballPhysics(
    /**
     * 液桥饱满度系数：相对于组 `spacing` 的平滑半径缩放倍率。
     * 值越大液桥越宽润饱满，默认 0.72f 在 `gap <= spacing` 时刚好自然吸合。
     */
    val bridgeStrength: Float = 0.72f,

    /**
     * 重叠抗膨胀阻尼 [0f..1f]：
     * 1.0f 表示通过表面法线夹角门控完全抑制重叠/嵌套时的多余鼓包，只保留凹角与液桥融合；
     * 0.0f 表示纯体积叠加融合。
     */
    val overlapDamping: Float = 1.0f,

    /**
     * 融合/分离事件触发阈值（基于归一化 `mergeProgress` 0f..1f）。
     */
    val mergeEventThreshold: Float = 0.35f,

    /**
     * 运动速度引起的液滴微拉伸系数（0f 关闭，建议 0.08f ~ 0.18f）。
     */
    val velocityStretchFactor: Float = 0.12f,

    /**
     * 速度形变最大拉伸比例上限。
     */
    val maxVelocityStretch: Float = 0.22f
)

/**
 * 流体融球组生命周期事件监听器 (LiquidMetaballEvents)
 */
@Immutable
data class LiquidMetaballEvents(
    val onMerged: ((keyA: Any, keyB: Any) -> Unit)? = null,
    val onSeparated: ((keyA: Any, keyB: Any) -> Unit)? = null
)

/**
 * iOS 27 HIG 规范：流体融球组默认设计令牌工厂 (LiquidMetaballDefaults)
 */
object LiquidMetaballDefaults {

    fun colors(
        isDark: Boolean = false,
        surfaceColor: Color = if (!isDark) Color.White.copy(alpha = 0.36f) else Color(0xFF1C1C1E).copy(alpha = 0.40f),
        borderColor: Color = if (!isDark) Color.White.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.16f),
        highlightColor: Color = Color.White,
        shadowColor: Color = Color.Black,
        innerShadowColor: Color = Color.Black
    ): LiquidMetaballColors = LiquidMetaballColors(
        surfaceColor = surfaceColor,
        borderColor = borderColor,
        highlightColor = highlightColor,
        shadowColor = shadowColor,
        innerShadowColor = innerShadowColor
    )

    fun optics(
        isDark: Boolean = false,
        blurRadius: Dp = 3.dp,
        refractionHeight: Dp = 14.dp,
        refractionAmount: Dp = 10.dp,
        depthEffect: Float = 0.35f,
        chromaticAberration: Boolean = false,
        chromaticAberrationAmount: Float = 0.45f,
        highlightAlpha: Float = if (!isDark) 0.42f else 0.34f,
        highlightAngleDegrees: Float = -55f,
        highlightFalloff: Float = 2.6f,
        highlightWidth: Dp = 1.6.dp,
        borderWidth: Dp = 0.75.dp,
        shadowRadius: Dp = 10.dp,
        shadowOffsetY: Dp = 3.dp,
        shadowAlpha: Float = if (!isDark) 0.18f else 0.42f,
        innerShadowRadius: Dp = 5.dp,
        innerShadowAlpha: Float = if (!isDark) 0.10f else 0.24f,
        adaptiveLuminance: Boolean = true
    ): LiquidMetaballOptics = LiquidMetaballOptics(
        blurRadius = blurRadius,
        refractionHeight = refractionHeight,
        refractionAmount = refractionAmount,
        depthEffect = depthEffect,
        chromaticAberration = chromaticAberration,
        chromaticAberrationAmount = chromaticAberrationAmount,
        highlightAlpha = highlightAlpha,
        highlightAngleDegrees = highlightAngleDegrees,
        highlightFalloff = highlightFalloff,
        highlightWidth = highlightWidth,
        borderWidth = borderWidth,
        shadowRadius = shadowRadius,
        shadowOffsetY = shadowOffsetY,
        shadowAlpha = shadowAlpha,
        innerShadowRadius = innerShadowRadius,
        innerShadowAlpha = innerShadowAlpha,
        adaptiveLuminance = adaptiveLuminance
    )

    fun physics(
        bridgeStrength: Float = 0.72f,
        overlapDamping: Float = 1.0f,
        mergeEventThreshold: Float = 0.35f,
        velocityStretchFactor: Float = 0.12f,
        maxVelocityStretch: Float = 0.22f
    ): LiquidMetaballPhysics = LiquidMetaballPhysics(
        bridgeStrength = bridgeStrength,
        overlapDamping = overlapDamping,
        mergeEventThreshold = mergeEventThreshold,
        velocityStretchFactor = velocityStretchFactor,
        maxVelocityStretch = maxVelocityStretch
    )

    fun events(): LiquidMetaballEvents = LiquidMetaballEvents()
}
