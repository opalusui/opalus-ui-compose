package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/** Controls optical effects only. Gestures, spring physics and layout are shared by all tiers. */
enum class LiquidRenderQuality {
    /** Original glass, including refraction and metaball fusion. */
    Liquid,
    /** Half-resolution background blur with no refraction or fusion. */
    Frosted,
    /** Opaque material without glass shadows. */
    Solid;

    val usesBackdrop: Boolean get() = this != Solid
}

val LocalLiquidRenderQuality = compositionLocalOf { LiquidRenderQuality.Liquid }

@Composable
fun ProvideLiquidRenderQuality(quality: LiquidRenderQuality, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLiquidRenderQuality provides quality, content = content)
}

internal val Color.isProminentSurface: Boolean
    get() = alpha >= 0.85f && (abs(red - blue) > 0.08f || abs(red - green) > 0.08f)

internal fun LiquidGlassStyle.forQuality(quality: LiquidRenderQuality, isDark: Boolean): LiquidGlassStyle {
    if (variant == LiquidGlassVariant.Identity || quality == LiquidRenderQuality.Liquid) return this
    if (quality == LiquidRenderQuality.Solid) return copy(optics = optics.copy(shadowRadius = 0.dp, shadowAlpha = 0f))
    if (variant == LiquidGlassVariant.Solid) return this
    if (optics.blurRadius <= 0.dp) {
        return copy(
            optics = optics.copy(
                refractionAmount = 0.dp, refractionHeight = 0.dp, depthEffect = false,
                chromaticAberration = false, adaptiveLuminance = false, highlightAlpha = 0f,
                shadowRadius = optics.shadowRadius.coerceAtMost(4.dp),
                innerShadowRadius = 0.dp, innerShadowAlpha = 0f
            )
        )
    }
    val thin = variant == LiquidGlassVariant.Clear
    val thick = !thin && optics.blurRadius >= 16.dp
    val film = surfaceColor.frostedFill(isDark, thin, thick)
    return copy(
        surfaceColor = if (surfaceColor.isProminentSurface || optics.surfaceAlpha.isNaN()) film
            else film.copy(alpha = optics.surfaceAlpha.coerceIn(0f, 1f)),
        optics = optics.copy(
            blurRadius = optics.blurRadius.coerceIn(8.dp, 12.dp),
            refractionAmount = 0.dp, refractionHeight = 0.dp, depthEffect = false,
            chromaticAberration = false, adaptiveLuminance = false, highlightAlpha = 0f,
            shadowRadius = optics.shadowRadius.coerceAtMost(4.dp),
            innerShadowRadius = 0.dp, innerShadowAlpha = 0f
        )
    )
}

internal fun Color.frostedFill(isDark: Boolean, thin: Boolean = false, thick: Boolean = false): Color {
    // Keep custom hues and opaque controls. Neutral glass films use a softer graphite
    // or pearl base; elevated surfaces mask more detail than inline controls.
    if (alpha >= 0.7f || alpha == 0f || maxOf(red, green, blue) - minOf(red, green, blue) > 0.04f) return this
    val base = if (isDark) Color(0xFF343438) else Color(0xFFFAFAFE)
    val opacity = when {
        thin -> if (isDark) 0.31f else 0.36f
        thick -> if (isDark) 0.53f else 0.63f
        else -> if (isDark) 0.40f else 0.47f
    }
    return base.copy(alpha = alpha.coerceAtLeast(opacity))
}
