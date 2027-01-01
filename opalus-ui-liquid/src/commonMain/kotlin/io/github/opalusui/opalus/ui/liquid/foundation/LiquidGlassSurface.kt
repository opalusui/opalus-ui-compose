package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.modifier.ModifierLocalModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import com.kyant.shapes.RoundedRectangle
import io.github.opalusui.opalus.ui.liquid.CurvedCapsule
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballBindingHandoff
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballContainer
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballDefaults
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballTargetConfig
import io.github.opalusui.opalus.ui.liquid.ModifierLocalLiquidMetaballBinding
import io.github.opalusui.opalus.ui.liquid.liquidMetaball
import io.github.opalusui.opalus.ui.liquid.rememberLiquidMetaballGroupState
import io.github.opalusui.opalus.ui.liquid.supportsLiquidLens

/**
 * Optical parameters for a [LiquidGlassStyle].
 *
 * [shadowAlpha] and [innerShadowAlpha] are passed as explicit `Color.Black.copy(alpha = ...)`
 * into Kyant's [Shadow] / [InnerShadow] so elevation stays deterministic across themes.
 */
@Immutable
data class LiquidGlassOptics(
    val blurRadius: Dp = 10.dp,
    val refractionHeight: Dp = 12.dp,
    val refractionAmount: Dp = 10.dp,
    val depthEffect: Boolean = true,
    val chromaticAberration: Boolean = false,
    val adaptiveLuminance: Boolean = true,
    val highlightAlpha: Float = 0.52f,
    val shadowRadius: Dp = 10.dp,
    val shadowOffsetY: Dp = 2.5.dp,
    val shadowAlpha: Float = 0.08f,
    val innerShadowRadius: Dp = 0.dp,
    val innerShadowAlpha: Float = 0f,
    val borderWidth: Dp = 0.5.dp,
    /** Optional glass translucency override (0f..1f); `Float.NaN` preserves the style's default alpha. */
    val surfaceAlpha: Float = Float.NaN
)

/**
 * Complete material specification equivalent to SwiftUI `Glass` + `.glassEffect(_:in:)`.
 */
@Immutable
data class LiquidGlassStyle(
    val variant: LiquidGlassVariant,
    val surfaceColor: Color,
    val tint: Color = Color.Unspecified,
    val borderColor: Color = Color.Transparent,
    val optics: LiquidGlassOptics = LiquidGlassOptics(),
    val interactive: Boolean = false,
    val dimmingScrim: Boolean = false,
    val solidFallbackColor: Color = Color.Unspecified
)

/**
 * Presets for [LiquidGlassStyle] tuned against official Apple iOS 26/27 HIG screenshots.
 */
object LiquidGlassDefaults {

    fun regular(
        isDark: Boolean = false,
        tint: Color = Color.Unspecified,
        interactive: Boolean = false,
        optics: LiquidGlassOptics = LiquidGlassOptics(
            blurRadius = 10.dp,
            refractionHeight = 12.dp,
            refractionAmount = 10.dp,
            highlightAlpha = if (!isDark) 0.52f else 0.30f,
            shadowRadius = 10.dp,
            shadowOffsetY = 2.5.dp,
            shadowAlpha = if (!isDark) 0.07f else 0.22f,
            innerShadowRadius = 0.dp,
            innerShadowAlpha = 0f,
            borderWidth = 0.5.dp
        ),
        surfaceColor: Color = if (!isDark) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.13f),
        borderColor: Color = if (!isDark) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.14f),
        solidFallbackColor: Color = if (!isDark) Color(0xFFF2F2F7).copy(alpha = 0.98f) else Color(0xFF2C2C2E).copy(alpha = 0.98f)
    ): LiquidGlassStyle = LiquidGlassStyle(
        variant = LiquidGlassVariant.Regular,
        surfaceColor = surfaceColor,
        tint = tint,
        borderColor = borderColor,
        optics = optics,
        interactive = interactive,
        dimmingScrim = false,
        solidFallbackColor = solidFallbackColor
    )

    fun clear(
        isDark: Boolean = false,
        tint: Color = Color.Unspecified,
        interactive: Boolean = false,
        dimmingScrim: Boolean = false,
        optics: LiquidGlassOptics = LiquidGlassOptics(
            blurRadius = 4.dp,
            refractionHeight = 14.dp,
            refractionAmount = 14.dp,
            highlightAlpha = if (!isDark) 0.44f else 0.36f,
            shadowRadius = 8.dp,
            shadowOffsetY = 2.dp,
            shadowAlpha = if (!isDark) 0.06f else 0.18f,
            innerShadowRadius = 0.dp,
            innerShadowAlpha = 0f,
            borderWidth = 0.5.dp
        ),
        surfaceColor: Color = if (!isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.08f),
        borderColor: Color = if (!isDark) Color.White.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.14f),
        solidFallbackColor: Color = when {
            dimmingScrim -> Color(0xFF1C1C1E).copy(alpha = 0.98f)
            !isDark -> Color(0xFFE5E5EA).copy(alpha = 0.98f)
            else -> Color(0xFF3A3A3C).copy(alpha = 0.96f)
        }
    ): LiquidGlassStyle = LiquidGlassStyle(
        variant = LiquidGlassVariant.Clear,
        surfaceColor = surfaceColor,
        tint = tint,
        borderColor = borderColor,
        optics = optics,
        interactive = interactive,
        dimmingScrim = dimmingScrim,
        solidFallbackColor = solidFallbackColor
    )

    fun prominent(
        isDark: Boolean = false,
        accentColor: Color = if (!isDark) Color(0xFF0088FF) else Color(0xFF0A84FF),
        interactive: Boolean = false,
        optics: LiquidGlassOptics = LiquidGlassOptics(
            blurRadius = 8.dp,
            refractionHeight = 10.dp,
            refractionAmount = 8.dp,
            highlightAlpha = 0.30f,
            shadowRadius = 10.dp,
            shadowOffsetY = 2.5.dp,
            shadowAlpha = if (!isDark) 0.12f else 0.24f,
            innerShadowRadius = 0.dp,
            innerShadowAlpha = 0f,
            borderWidth = 0.5.dp
        ),
        surfaceColor: Color = accentColor.copy(alpha = 0.96f),
        borderColor: Color = Color.White.copy(alpha = 0.16f),
        solidFallbackColor: Color = surfaceColor.copy(alpha = 0.98f)
    ): LiquidGlassStyle = LiquidGlassStyle(
        variant = LiquidGlassVariant.Regular,
        surfaceColor = surfaceColor,
        tint = Color.Unspecified,
        borderColor = borderColor,
        optics = optics,
        interactive = interactive,
        dimmingScrim = false,
        solidFallbackColor = solidFallbackColor
    )

    fun frosted(
        isDark: Boolean = false,
        tint: Color = Color.Unspecified,
        interactive: Boolean = false,
        optics: LiquidGlassOptics = LiquidGlassOptics(
            blurRadius = 20.dp,
            refractionHeight = 18.dp,
            refractionAmount = 20.dp,
            depthEffect = true,
            chromaticAberration = true,
            highlightAlpha = if (!isDark) 0.56f else 0.36f,
            shadowRadius = 24.dp,
            shadowOffsetY = 8.dp,
            shadowAlpha = if (!isDark) 0.14f else 0.34f,
            innerShadowRadius = 0.dp,
            innerShadowAlpha = 0f,
            borderWidth = 0.5.dp
        ),
        surfaceColor: Color = if (!isDark) Color.White.copy(alpha = 0.46f) else Color(0xFF1C1C1E).copy(alpha = 0.44f),
        borderColor: Color = if (!isDark) Color.White.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.16f),
        solidFallbackColor: Color = if (!isDark) Color.White else Color(0xFF1C1C1E)
    ): LiquidGlassStyle = LiquidGlassStyle(
        variant = LiquidGlassVariant.Regular,
        surfaceColor = surfaceColor,
        tint = tint,
        borderColor = borderColor,
        optics = optics,
        interactive = interactive,
        dimmingScrim = false,
        solidFallbackColor = solidFallbackColor
    )

    /**
     * 100% opaque solid surface aligned with Apple iOS 26 HIG content-layer surfaces
     * (`List` / `Form` / `DisclosureGroup` / `.presentationBackground(Color(.systemBackground))`).
     * Skips backdrop blur/refraction shaders completely for crisp legibility and zero GPU sampling cost.
     */
    fun solid(
        isDark: Boolean = false,
        surfaceColor: Color = if (!isDark) Color.White else Color(0xFF1C1C1E),
        borderColor: Color = if (!isDark) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.10f),
        optics: LiquidGlassOptics = LiquidGlassOptics(
            blurRadius = 0.dp,
            refractionHeight = 0.dp,
            refractionAmount = 0.dp,
            depthEffect = false,
            chromaticAberration = false,
            adaptiveLuminance = false,
            highlightAlpha = 0f,
            shadowRadius = 10.dp,
            shadowOffsetY = 2.dp,
            shadowAlpha = if (!isDark) 0.06f else 0.24f,
            innerShadowRadius = 0.dp,
            innerShadowAlpha = 0f,
            borderWidth = 0.5.dp
        )
    ): LiquidGlassStyle = LiquidGlassStyle(
        variant = LiquidGlassVariant.Solid,
        surfaceColor = surfaceColor.copy(alpha = 1f),
        tint = Color.Unspecified,
        borderColor = borderColor,
        optics = optics,
        interactive = false,
        dimmingScrim = false,
        solidFallbackColor = surfaceColor.copy(alpha = 1f)
    )

    fun identity(): LiquidGlassStyle = LiquidGlassStyle(
        variant = LiquidGlassVariant.Identity,
        surfaceColor = Color.Transparent,
        tint = Color.Unspecified,
        borderColor = Color.Transparent,
        optics = LiquidGlassOptics(
            blurRadius = 0.dp,
            refractionHeight = 0.dp,
            refractionAmount = 0.dp,
            depthEffect = false,
            chromaticAberration = false,
            adaptiveLuminance = false,
            highlightAlpha = 0f,
            shadowRadius = 0.dp,
            shadowOffsetY = 0.dp,
            shadowAlpha = 0f,
            innerShadowRadius = 0.dp,
            innerShadowAlpha = 0f,
            borderWidth = 0.dp
        ),
        interactive = false,
        dimmingScrim = false
    )
}

/**
 * Applies a Liquid Glass backdrop material, refraction lens, directional 45° specular rim,
 * subtle top inner gloss for Clear/Prominent surfaces, explicit-color soft shadows, and border.
 */
fun Modifier.liquidGlass(
    backdrop: Backdrop,
    shape: Shape = Capsule(),
    style: LiquidGlassStyle,
    accessibility: LiquidAccessibility = LiquidAccessibility(),
    isMetaballManaged: Boolean = false,
    drawShadow: Boolean = true
): Modifier = composed {
    val quality = LiquidTheme.renderQuality
    Modifier.renderLiquidGlass(backdrop, shape, style.forQuality(quality, LiquidTheme.isDark), accessibility,
        isMetaballManaged, drawShadow, quality)
}

/**
 * Draw-phase morph parameters for popovers and menus so color, frost, rim, lens, and shadow
 * ramp smoothly without triggering Composition recompositions or GPU blur/shadow pipeline rebuilds.
 */
@Stable
internal class LiquidSurfaceMorph(
    val triggerSurfaceColor: Color,
    val isDark: Boolean,
    val progress: () -> Float
) {
    val hasTriggerColor: Boolean =
        triggerSurfaceColor != Color.Unspecified && triggerSurfaceColor.alpha > 0.01f

    fun frostProgress(): Float = liquidSmoothstep(0f, 0.65f, progress())
    fun colorMorph(): Float = liquidSmoothstep(0.04f, 0.62f, progress())
    fun shadowProgress(): Float = liquidSmoothstep(0.05f, 0.85f, progress())

    fun morphedSurfaceColor(target: Color): Color =
        if (hasTriggerColor) lerpColor(triggerSurfaceColor, target, colorMorph()) else target

    fun morphedSolidColor(resolvedStyle: LiquidGlassStyle, fallbackSolid: Color): Color {
        if (!hasTriggerColor) return fallbackSolid
        val baseTargetSolid = when {
            resolvedStyle.solidFallbackColor != Color.Unspecified -> resolvedStyle.solidFallbackColor
            resolvedStyle.surfaceColor.alpha >= 0.7f -> resolvedStyle.surfaceColor.copy(alpha = 1f)
            !isDark -> Color.White
            else -> Color(0xFF1C1C1E)
        }
        return lerpColor(triggerSurfaceColor.copy(alpha = 1f), baseTargetSolid, colorMorph())
    }
}

private fun Modifier.renderLiquidGlass(
    backdrop: Backdrop,
    shape: Shape,
    style: LiquidGlassStyle,
    accessibility: LiquidAccessibility,
    isMetaballManaged: Boolean = false,
    drawShadow: Boolean = true,
    quality: LiquidRenderQuality,
    morph: LiquidSurfaceMorph? = null
): Modifier {
    if (isMetaballManaged || style.variant == LiquidGlassVariant.Identity) {
        return this
    }

    if (style.variant == LiquidGlassVariant.Solid || accessibility.reduceTransparency || quality == LiquidRenderQuality.Solid) {
        val baseSolid = when {
            style.variant == LiquidGlassVariant.Solid -> style.surfaceColor.copy(alpha = 1f)
            style.solidFallbackColor != Color.Unspecified -> style.solidFallbackColor.copy(alpha = 1f)
            style.surfaceColor.alpha >= 0.7f -> style.surfaceColor.copy(alpha = 1f)
            style.tint != Color.Unspecified && style.tint.alpha > 0f -> style.tint.copy(alpha = 1f)
            else -> style.surfaceColor.copy(alpha = 1f)
        }
        val borderStroke = if (accessibility.increaseContrast) {
            style.optics.borderWidth.coerceAtLeast(1.5.dp)
        } else {
            style.optics.borderWidth
        }
        val isDarkSolid = baseSolid.luminance() < 0.45f
        val fallbackBorder = if (accessibility.increaseContrast) {
            if (isDarkSolid) Color.White else Color.Black
        } else {
            style.borderColor
        }
        val shadowElev = if (style.optics.shadowAlpha > 0.001f && style.optics.shadowRadius > 0.dp) {
            (style.optics.shadowRadius * 0.45f).coerceAtMost(12.dp)
        } else {
            0.dp
        }
        if (morph == null) {
            return this
                .then(
                    if (drawShadow && shadowElev > 0.dp) {
                        val shadowTint = Color.Black.copy(alpha = style.optics.shadowAlpha.coerceIn(0f, 1f))
                        Modifier.shadow(
                            elevation = shadowElev,
                            shape = shape,
                            clip = false,
                            ambientColor = shadowTint,
                            spotColor = shadowTint
                        )
                    } else {
                        Modifier
                    }
                )
                .background(color = baseSolid, shape = shape)
                .then(
                    if (borderStroke > 0.dp && fallbackBorder.alpha > 0f) {
                        Modifier.border(width = borderStroke, color = fallbackBorder, shape = shape)
                    } else {
                        Modifier
                    }
                )
        }
        val fillPath = Path()
        val borderPath = Path()
        return this
            .then(
                if (drawShadow && shadowElev > 0.dp) {
                    Modifier.graphicsLayer {
                        val sp = morph.shadowProgress()
                        shadowElevation = shadowElev.toPx() * sp
                        this.shape = shape
                        clip = false
                        val tint = Color.Black.copy(alpha = (style.optics.shadowAlpha * sp).coerceIn(0f, 1f))
                        ambientShadowColor = tint
                        spotShadowColor = tint
                    }
                } else {
                    Modifier
                }
            )
            .drawWithCache {
                fillPath.reset()
                fillPath.addOutline(shape.createOutline(size, layoutDirection, this))
                val strokeW = borderStroke.toPx()
                val stroke = if (strokeW > 0f && fallbackBorder.alpha > 0f) {
                    val inset = strokeW * 0.5f
                    val borderSize = Size(
                        width = (size.width - strokeW).coerceAtLeast(0f),
                        height = (size.height - strokeW).coerceAtLeast(0f)
                    )
                    borderPath.reset()
                    borderPath.addOutline(shape.createOutline(borderSize, layoutDirection, this))
                    borderPath.translate(Offset(inset, inset))
                    Stroke(width = strokeW)
                } else null
                onDrawWithContent {
                    drawPath(fillPath, morph.morphedSolidColor(style, baseSolid))
                    drawContent()
                    if (stroke != null) {
                        val frost = morph.frostProgress()
                        if (frost > 0.001f) {
                            drawPath(borderPath, fallbackBorder, alpha = frost, style = stroke)
                        }
                    }
                }
            }
    }

    val hasBorder = style.optics.borderWidth > 0.dp
    val effectiveBorderWidth = if (accessibility.increaseContrast && hasBorder) {
        style.optics.borderWidth.coerceAtLeast(1.dp)
    } else {
        style.optics.borderWidth
    }
    val effectiveBorderColor = if (accessibility.increaseContrast && hasBorder) {
        style.borderColor.copy(alpha = (style.borderColor.alpha * 1.8f).coerceAtMost(0.85f))
    } else {
        style.borderColor
    }
    if (quality == LiquidRenderQuality.Frosted) {
        val film = style.surfaceColor
        val base = if (style.dimmingScrim) film.compositeOver(Color.Black.copy(alpha = 0.35f)) else film
        val targetFill = if (style.tint != Color.Unspecified) style.tint.compositeOver(base) else base
        return frostedGlass(
            backdrop = backdrop, shape = shape,
            fill = targetFill,
            border = effectiveBorderColor, borderWidth = effectiveBorderWidth, blur = style.optics.blurRadius,
            shadow = if (drawShadow && style.optics.shadowAlpha > 0f) style.optics.shadowRadius * 0.5f else 0.dp,
            shadowAlpha = style.optics.shadowAlpha,
            highContrast = accessibility.increaseContrast,
            progress = morph?.progress,
            surfaceFillProvider = morph?.let { m ->
                { canBlur ->
                    val raw = m.morphedSurfaceColor(style.surfaceColor)
                    val morphedBase = if (style.dimmingScrim) raw.compositeOver(Color.Black.copy(alpha = 0.35f)) else raw
                    val morphedFill = if (style.tint != Color.Unspecified) style.tint.compositeOver(morphedBase) else morphedBase
                    val wantsBlur = style.optics.blurRadius > 0.dp
                    if (!wantsBlur || canBlur) morphedFill else morphedFill.copy(alpha = morphedFill.alpha.coerceAtLeast(0.78f))
                }
            }
        )
    }
    val lensSupported = shape.supportsLiquidLens()
    val isLightSurface = style.surfaceColor.luminance() > 0.55f && style.surfaceColor.alpha >= 0.20f
    val isProminentSurface = style.surfaceColor.isProminentSurface
    val sheen = when {
        isProminentSurface -> Brush.verticalGradient(
            0f to Color.White.copy(alpha = if (shape is Capsule) 0.07f else 0.22f),
            0.48f to Color.Transparent
        )
        style.variant == LiquidGlassVariant.Clear -> Brush.verticalGradient(
            0f to Color.White.copy(alpha = 0.16f),
            0.28f to Color.Transparent
        )
        else -> null
    }
    val clipSheenPath = if (shape is Capsule) null else Path()

    val baseHighlight = if (style.optics.adaptiveLuminance) Highlight.Ambient else Highlight.Default
    val highlight = baseHighlight.copy(alpha = style.optics.highlightAlpha.coerceIn(0f, 1f))
    val optics = style.optics
    val hasShadow = drawShadow && optics.shadowAlpha > 0.001f && optics.shadowRadius > 0.dp
    val shadow = if (hasShadow) {
        Shadow(
            radius = optics.shadowRadius,
            offset = DpOffset(0.dp, optics.shadowOffsetY),
            color = Color.Black.copy(alpha = optics.shadowAlpha.coerceIn(0f, 1f)),
            alpha = 1f
        )
    } else null
    val innerShadow = if (optics.innerShadowAlpha > 0.001f && optics.innerShadowRadius > 0.dp) {
        InnerShadow(
            radius = optics.innerShadowRadius,
            offset = DpOffset.Zero,
            color = Color.Black.copy(alpha = optics.innerShadowAlpha.coerceIn(0f, 1f)),
            alpha = 1f
        )
    } else null
    val effectiveSurfaceColor = if (!optics.surfaceAlpha.isNaN() && !isProminentSurface) {
        style.surfaceColor.copy(alpha = optics.surfaceAlpha.coerceIn(0f, 1f))
    } else style.surfaceColor
    val rimPath = Path()
    val borderPath = Path()
    return this
        .drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                if (style.optics.adaptiveLuminance) {
                    vibrancy()
                }
                val blurPx = style.optics.blurRadius.toPx()
                if (blurPx > 0.1f) {
                    blur(blurPx)
                }
                val refractPx = style.optics.refractionAmount.toPx()
                if (lensSupported && refractPx > 0.1f) {
                    val amountPx = if (morph != null) {
                        (refractPx * morph.frostProgress()).coerceAtLeast(0.004f)
                    } else {
                        refractPx
                    }
                    lens(
                        refractionHeight = style.optics.refractionHeight.toPx(),
                        refractionAmount = amountPx,
                        depthEffect = style.optics.depthEffect,
                        chromaticAberration = style.optics.chromaticAberration
                    )
                }
            },
            highlight = {
                if (morph != null) {
                    baseHighlight.copy(
                        alpha = (style.optics.highlightAlpha * morph.frostProgress()).coerceIn(0f, 1f).coerceAtLeast(0.004f)
                    )
                } else {
                    highlight
                }
            },
            shadow = if (hasShadow) {
                if (morph != null) {
                    {
                        Shadow(
                            radius = optics.shadowRadius,
                            offset = DpOffset(0.dp, optics.shadowOffsetY),
                            color = Color.Black.copy(alpha = (optics.shadowAlpha * morph.shadowProgress()).coerceIn(0f, 1f)),
                            alpha = 1f
                        )
                    }
                } else {
                    shadow?.let { { it } }
                }
            } else null,
            innerShadow = innerShadow?.let { { it } },
            onDrawSurface = {
                val activeSurfaceColor = morph?.morphedSurfaceColor(effectiveSurfaceColor) ?: effectiveSurfaceColor
                if (clipSheenPath == null) {
                    val r = size.minDimension / 2f
                    if (style.dimmingScrim) {
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.35f),
                            cornerRadius = CornerRadius(r, r)
                        )
                    }
                    drawRoundRect(
                        color = activeSurfaceColor,
                        cornerRadius = CornerRadius(r, r)
                    )
                    if (style.tint != Color.Unspecified && style.tint.alpha > 0f) {
                        drawRoundRect(
                            color = style.tint,
                            cornerRadius = CornerRadius(r, r)
                        )
                    }
                    if (sheen != null) {
                        drawRoundRect(brush = sheen, cornerRadius = CornerRadius(r, r))
                    }
                } else {
                    val outline = shape.createOutline(size, layoutDirection, this)
                    clipSheenPath.reset()
                    clipSheenPath.addOutline(outline)
                    if (style.dimmingScrim) {
                        drawPath(path = clipSheenPath, color = Color.Black.copy(alpha = 0.35f))
                    }
                    drawPath(path = clipSheenPath, color = activeSurfaceColor)
                    if (style.tint != Color.Unspecified && style.tint.alpha > 0f) {
                        drawPath(path = clipSheenPath, color = style.tint)
                    }
                    if (sheen != null) {
                        clipPath(clipSheenPath) { drawRect(brush = sheen) }
                    }
                }
            }
        )
        .drawWithCache {
            if (!hasBorder) return@drawWithCache onDrawWithContent { drawContent() }

            // 1. Subtle directional 45° diagonal specular bevel matching Apple Liquid Glass
            val innerRimStroke = 0.55.dp.toPx()
            val rim = if (size.width > innerRimStroke * 2f && size.height > innerRimStroke * 2f) {
                val rimInset = innerRimStroke * 0.5f + if (isLightSurface) effectiveBorderWidth.toPx() * 0.5f else 0f
                val rimSize = Size(
                    width = (size.width - rimInset * 2f).coerceAtLeast(0f),
                    height = (size.height - rimInset * 2f).coerceAtLeast(0f)
                )
                val rimBrush = if (isLightSurface || style.variant == LiquidGlassVariant.Clear) {
                    Brush.linearGradient(
                        0.0f to Color.White.copy(alpha = 0.42f),
                        0.34f to Color.White.copy(alpha = 0.08f),
                        0.66f to Color.White.copy(alpha = 0.03f),
                        1.0f to Color.White.copy(alpha = 0.22f),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                } else {
                    Brush.linearGradient(
                        0.0f to Color.White.copy(alpha = 0.22f),
                        0.34f to Color.White.copy(alpha = 0.04f),
                        0.66f to Color.White.copy(alpha = 0.02f),
                        1.0f to Color.White.copy(alpha = 0.11f),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                }
                rimPath.reset()
                rimPath.addOutline(shape.createOutline(rimSize, layoutDirection, this@drawWithCache))
                rimPath.translate(Offset(rimInset, rimInset))
                Triple(rimPath, rimBrush, Stroke(width = innerRimStroke))
            } else null

            // 2. Whisper outer contact hairline ONLY on light surfaces (or High Contrast)
            val strokeW = effectiveBorderWidth.toPx()
            val border = if ((isLightSurface || accessibility.increaseContrast) && strokeW > 0f && effectiveBorderColor.alpha > 0f) {
                val inset = strokeW * 0.5f
                val borderSize = Size(
                    width = (size.width - strokeW).coerceAtLeast(0f),
                    height = (size.height - strokeW).coerceAtLeast(0f)
                )
                borderPath.reset()
                borderPath.addOutline(shape.createOutline(borderSize, layoutDirection, this@drawWithCache))
                borderPath.translate(Offset(inset, inset))
                borderPath to Stroke(width = strokeW)
            } else null

            onDrawWithContent {
                drawContent()
                val frost = morph?.frostProgress() ?: 1f
                if (frost > 0.001f) {
                    rim?.let { (path, brush, stroke) -> drawPath(path, brush, alpha = frost, style = stroke) }
                    border?.let { (path, stroke) -> drawPath(path, effectiveBorderColor, alpha = frost, style = stroke) }
                }
            }
        }
}

private var liquidGlassPipelinePrewarmed = false

/**
 * Warm-up node that triggers Skia/Metal/Vulkan/HWUI compilation of ALL shared Liquid Glass
 * shader pipelines once per process, staggered across a few startup frames, then automatically
 * unmounts itself for zero steady-state cost:
 * 1. `Capsule` + `blur` + `lens` (Button, TabBarPlatter, Sheet, Alert)
 * 2. `RoundedRectangle(24.dp)` + `blur(22.dp)` + chromatic `lens` + `isolateBackdrop` + `shadowElevation` + `alpha < 1f` (Popover, Menu)
 * 3. `Capsule` + `CurvedCapsule` lens-only + `InnerShadow` + Path Stencil & Cover (NavTab/TabBar indicator, Slider, Toggle)
 * 4. `LiquidMetaballContainer` 2-droplet fusion (`LiquidMetaballShader` SkSL/AGSL — SearchBar, NavTab)
 *
 * Place as a top-level overlay child inside a root `Box` (not occluded behind an opaque background,
 * so Android HWUI / iOS Metal never occlusion-cull it). At `alpha = 0.004f` (~1/255) it is
 * invisible to the eye and unmounts automatically after ~6 frames.
 */
@Composable
fun LiquidGlassPrewarm(
    modifier: Modifier = Modifier,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    alpha: Float = 0.01f
) {
    val isDark = LiquidTheme.isDark
    val accessibility = LocalLiquidAccessibility.current
    val isLiquidQuality = !accessibility.reduceTransparency && LiquidTheme.renderQuality == LiquidRenderQuality.Liquid
    if (liquidGlassPipelinePrewarmed) {
        return
    }
    var stage by remember { mutableStateOf(-1) }
    LaunchedEffect(isLiquidQuality) {
        // Wait 2 frames so the initial screen paints cleanly first, then stagger compilation
        // across frames (3 frames per stage) so every GPU command buffer actually flushes into
        // the OS Metal/Vulkan/HWUI shader disk cache before advancing.
        withFrameNanos { }
        withFrameNanos { }
        stage = 0
        repeat(3) { withFrameNanos { } }
        if (!isLiquidQuality) {
            liquidGlassPipelinePrewarmed = true
            stage = 3
            return@LaunchedEffect
        }
        stage = 1
        repeat(3) { withFrameNanos { } }
        stage = 2
        repeat(3) { withFrameNanos { } }
        liquidGlassPipelinePrewarmed = true
        stage = 3
    }
    if (stage < 0 || stage >= 3) return

    val needsSelfBackdrop = backdrop === emptyBackdrop()
    val selfBackdrop = if (needsSelfBackdrop) rememberLayerBackdrop() else null
    val activeBackdrop = selfBackdrop ?: backdrop
    val popupShape = remember { RoundedRectangle(24.dp) }
    val solidPrewarmMorph = remember(isDark) {
        LiquidSurfaceMorph(Color.Unspecified, isDark) { 0.8f }
    }
    val solidPrewarmStyle = remember(isDark) {
        LiquidGlassDefaults.solid(
            isDark = isDark,
            optics = LiquidGlassOptics(
                blurRadius = 0.dp,
                refractionHeight = 0.dp,
                refractionAmount = 0.dp,
                depthEffect = false,
                chromaticAberration = false,
                adaptiveLuminance = false,
                highlightAlpha = 0f,
                shadowRadius = 26.dp,
                shadowOffsetY = 8.dp,
                shadowAlpha = 0.18f,
                innerShadowRadius = 0.dp,
                innerShadowAlpha = 0f,
                borderWidth = 0.5.dp
            )
        )
    }

    val popupStyle = remember(isDark) {
        LiquidGlassDefaults.regular(
            isDark = isDark,
            interactive = true,
            optics = LiquidGlassOptics(
                blurRadius = 22.dp,
                refractionHeight = 6.dp,
                refractionAmount = 5.dp,
                depthEffect = true,
                chromaticAberration = true,
                adaptiveLuminance = true,
                highlightAlpha = 0.36f,
                shadowRadius = 26.dp,
                shadowOffsetY = 8.dp,
                shadowAlpha = 0.18f,
                innerShadowRadius = 0.dp,
                innerShadowAlpha = 0f,
                borderWidth = 0.5.dp
            )
        )
    }
    val indicatorNoChromaticStyle = remember(isDark) {
        LiquidGlassDefaults.regular(
            isDark = isDark,
            interactive = true,
            optics = LiquidGlassOptics(
                blurRadius = 0.dp,
                refractionHeight = 14.dp,
                refractionAmount = 14.dp,
                depthEffect = true,
                chromaticAberration = false,
                adaptiveLuminance = true,
                highlightAlpha = 0.4f,
                shadowRadius = 10.dp,
                shadowOffsetY = 2.dp,
                shadowAlpha = 0.10f,
                innerShadowRadius = 6.dp,
                innerShadowAlpha = 0.08f
            )
        )
    }
    val indicatorChromaticStyle = remember(isDark) {
        indicatorNoChromaticStyle.copy(
            optics = indicatorNoChromaticStyle.optics.copy(chromaticAberration = true)
        )
    }

    val popupNoChromaticStyle = remember(isDark) {
        popupStyle.copy(optics = popupStyle.optics.copy(chromaticAberration = false))
    }
    val frostedPrewarmStyle = remember(isDark) {
        LiquidGlassDefaults.frosted(isDark = isDark)
    }
    val animRoundedShape = remember { RoundedCornerShape(16.dp) }

    // Always render prewarm nodes at full alpha = 1f (never .alpha(0.01f), which forces an
    // Offscreen saveLayer whose PSO does not match real alpha = 1f rendering and can ghost).
    // The outer Layout places the 64×48dp surface at (-w + 1, -h + 1) so only 1×1px touches the
    // viewport corner — preventing HWUI / Metal / Skia viewport culling while remaining 100%
    // invisible to the user.
    @Suppress("UNUSED_EXPRESSION")
    alpha
    val containerModifier = modifier.size(64.dp, 48.dp)

    Layout(
        content = {
            Box(modifier = containerModifier) {
                if (selfBackdrop != null) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .layerBackdrop(selfBackdrop)
                            .background(if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7))
                    )
                }
                when (stage) {
                    0 -> {
                        // Stage 0:
                        // 1) Solid RoundedRectangle(24.dp) Path fill + Stroke + Shadow + Path Clip + Text
                        // 2) Frosted pipeline (LiquidGlassDefaults.frosted + LiquidRenderQuality.Frosted)
                        // 3) Animated RoundedCornerShape + CompositingStrategy.ModulateAlpha + Canvas gradient
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer {
                                    this.alpha = 0.95f
                                    compositingStrategy = CompositingStrategy.ModulateAlpha
                                }
                                .renderLiquidGlass(
                                    backdrop = activeBackdrop,
                                    shape = popupShape,
                                    style = solidPrewarmStyle,
                                    accessibility = accessibility,
                                    quality = LiquidRenderQuality.Solid,
                                    morph = solidPrewarmMorph
                                )
                                .clip(popupShape)
                        ) {
                            Text("A")
                        }
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .renderLiquidGlass(
                                    backdrop = activeBackdrop,
                                    shape = popupShape,
                                    style = frostedPrewarmStyle,
                                    accessibility = accessibility,
                                    quality = LiquidRenderQuality.Frosted,
                                )
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer {
                                    this.alpha = 0.92f
                                    compositingStrategy = CompositingStrategy.ModulateAlpha
                                    clip = true
                                    shape = animRoundedShape
                                }
                        ) {
                            Canvas(Modifier.matchParentSize()) {
                                drawRect(
                                    brush = Brush.linearGradient(
                                        listOf(Color(0xFF007AFF), Color(0xFF5856D6))
                                    )
                                )
                            }
                        }
                        if (isLiquidQuality) {
                            // 4) Capsule regular + Popover/Menu (blur 22dp + chromatic & non-chromatic lens)
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .liquidGlass(
                                        backdrop = activeBackdrop,
                                        shape = Capsule(),
                                        style = LiquidGlassDefaults.regular(isDark = isDark, interactive = true),
                                        accessibility = accessibility
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .liquidGlass(
                                        backdrop = activeBackdrop,
                                        shape = popupShape,
                                        style = popupNoChromaticStyle,
                                        accessibility = accessibility,
                                        drawShadow = false
                                    )
                            )
                            val popupBackdrop = rememberLayerBackdrop()
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .graphicsLayer {
                                        this.alpha = 0.95f
                                        compositingStrategy = CompositingStrategy.ModulateAlpha
                                        shadowElevation = 11.7.dp.toPx()
                                        shape = popupShape
                                        clip = false
                                        val tint = Color.Black.copy(alpha = 0.18f)
                                        ambientShadowColor = tint
                                        spotShadowColor = tint
                                    }
                                    .layerBackdrop(popupBackdrop)
                                    .liquidGlass(
                                        backdrop = activeBackdrop,
                                        shape = popupShape,
                                        style = popupStyle,
                                        accessibility = accessibility,
                                        drawShadow = false
                                    )
                            )
                        }
                    }
                    1 -> {
                        // Stage 1: NavTab/Slider/Toggle lens-only + InnerShadow (Capsule + CurvedCapsule Path Stencil & Cover)
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .liquidGlass(
                                    backdrop = activeBackdrop,
                                    shape = Capsule(),
                                    style = indicatorNoChromaticStyle,
                                    accessibility = accessibility
                                )
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .liquidGlass(
                                    backdrop = activeBackdrop,
                                    shape = CurvedCapsule(2.dp),
                                    style = indicatorChromaticStyle,
                                    accessibility = accessibility
                                )
                        )
                    }
                    2 -> {
                        // Stage 2: LiquidMetaballShader (350-line SkSL/AGSL 2-droplet SDF + refraction)
                        val metaballState = rememberLiquidMetaballGroupState(
                            spacing = 18.dp,
                            physics = LiquidMetaballDefaults.physics(bridgeStrength = 1.0f, velocityStretchFactor = 0f),
                            colors = LiquidMetaballDefaults.colors(isDark = isDark),
                            optics = LiquidMetaballDefaults.optics(isDark = isDark)
                        )
                        LiquidMetaballContainer(
                            state = metaballState,
                            backdrop = activeBackdrop,
                            modifier = Modifier.matchParentSize()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .liquidMetaball(state = metaballState, key = "prewarmA", unionId = "prewarm")
                            )
                            Box(
                                modifier = Modifier
                                    .offset(x = 30.dp)
                                    .size(28.dp)
                                    .liquidMetaball(state = metaballState, key = "prewarmB", unionId = "prewarm")
                            )
                        }
                    }
                }
            }
        }
    ) { measurables, _ ->
        val w = 64.dp.roundToPx()
        val h = 48.dp.roundToPx()
        val placeable = measurables.first().measure(Constraints.fixed(w, h))
        layout(0, 0) {
            placeable.place(-w + 1, -h + 1)
        }
    }
}

/**
 * A reusable Liquid Glass container equivalent to applying `.glassEffect(_:in:)` to a view.
 * Automatically participates in `Modifier.liquidMetaball` handoff when wrapped by one.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    backdrop: Backdrop = LocalLiquidBackdrop.current,
    shape: Shape = Capsule(),
    style: LiquidGlassStyle = LiquidGlassDefaults.regular(isDark = LiquidTheme.isDark),
    contentColor: Color = LocalLiquidColorScheme.current.onGlass,
    accessibility: LiquidAccessibility = LocalLiquidAccessibility.current,
    contentAlignment: Alignment = Alignment.Center,
    scaleObserver: (() -> Unit)? = null,
    overlayModifier: Modifier = Modifier,
    surfaceModifier: Modifier = Modifier,
    isolateBackdrop: Boolean = false,
    onMetaballManagedChanged: ((Boolean) -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    ResolvedLiquidGlassSurface(
        modifier = modifier,
        backdrop = backdrop,
        shape = shape,
        effectiveStyle = style.resolveForSurface(accessibility),
        contentColor = contentColor,
        accessibility = accessibility,
        contentAlignment = contentAlignment,
        scaleObserver = scaleObserver,
        overlayModifier = overlayModifier,
        surfaceModifier = surfaceModifier,
        isolateBackdrop = isolateBackdrop,
        onMetaballManagedChanged = onMetaballManagedChanged,
        content = content
    )
}

@Composable
internal fun LiquidGlassStyle.resolveForSurface(accessibility: LiquidAccessibility): LiquidGlassStyle {
    val quality = LiquidTheme.renderQuality
    val opticsOverride = LocalLiquidGlassOpticsOverride.current
    val resolvedStyle = if (opticsOverride != null && variant != LiquidGlassVariant.Identity && variant != LiquidGlassVariant.Solid) {
        copy(optics = opticsOverride)
    } else this
    val useFallback = accessibility.reduceTransparency || quality == LiquidRenderQuality.Solid
    val style = if (useFallback && solidFallbackColor == Color.Unspecified) {
        resolvedStyle.copy(solidFallbackColor = LocalLiquidColorScheme.current.glassSolidFallback)
    } else resolvedStyle
    return style.forQuality(quality, LiquidTheme.isDark)
}

/** Draws an already resolved material. A morph can interpolate its endpoints without reclassifying each frame. */
@Composable
internal fun ResolvedLiquidGlassSurface(
    modifier: Modifier,
    backdrop: Backdrop,
    shape: Shape,
    effectiveStyle: LiquidGlassStyle,
    contentColor: Color,
    accessibility: LiquidAccessibility,
    contentAlignment: Alignment,
    scaleObserver: (() -> Unit)? = null,
    overlayModifier: Modifier = Modifier,
    surfaceModifier: Modifier = Modifier,
    isolateBackdrop: Boolean = false,
    onMetaballManagedChanged: ((Boolean) -> Unit)? = null,
    useOuterShadow: Boolean = isolateBackdrop,
    morph: LiquidSurfaceMorph? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val metaballConfigState = remember { mutableStateOf<LiquidMetaballTargetConfig?>(null) }
    val quality = LiquidTheme.renderQuality
    val isMetaballManaged = quality == LiquidRenderQuality.Liquid && metaballConfigState.value?.enabled == true
    val isSolidSurface = effectiveStyle.variant == LiquidGlassVariant.Solid || accessibility.reduceTransparency
    val useSiblingSurface = effectiveStyle.variant != LiquidGlassVariant.Identity &&
        (isSolidSurface || isolateBackdrop || useOuterShadow || surfaceModifier !== Modifier)

    if (useSiblingSurface) {
        val shouldIsolate = quality.usesBackdrop && !isMetaballManaged && (isSolidSurface || isolateBackdrop)
        val shouldDrawOuterShadow = quality.usesBackdrop && !isMetaballManaged && (isSolidSurface || isolateBackdrop || useOuterShadow)
        val surfaceBackdrop = if (shouldIsolate) rememberLayerBackdrop() else null
        val outerShadowElev = if (shouldDrawOuterShadow && effectiveStyle.optics.shadowAlpha > 0.001f && effectiveStyle.optics.shadowRadius > 0.dp) {
            (effectiveStyle.optics.shadowRadius * 0.45f).coerceAtMost(14.dp)
        } else {
            0.dp
        }
        val outerShadowTint = Color.Black.copy(alpha = effectiveStyle.optics.shadowAlpha.coerceIn(0f, 1f))
        Box(
            modifier = modifier.then(overlayModifier),
            contentAlignment = contentAlignment
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .then(surfaceModifier)
                    .liquidGlassMetaballBridge(
                        shape = shape,
                        scaleObserver = scaleObserver,
                        onConfigChanged = { cfg ->
                            metaballConfigState.value = cfg
                            onMetaballManagedChanged?.invoke(cfg?.enabled == true)
                        }
                    )
                    .then(
                        if (!isMetaballManaged && outerShadowElev > 0.dp) {
                            if (morph != null) {
                                Modifier.graphicsLayer {
                                    val sp = morph.shadowProgress()
                                    shadowElevation = outerShadowElev.toPx() * sp
                                    this.shape = shape
                                    clip = false
                                    val tint = Color.Black.copy(alpha = (effectiveStyle.optics.shadowAlpha * sp).coerceIn(0f, 1f))
                                    ambientShadowColor = tint
                                    spotShadowColor = tint
                                }
                            } else {
                                Modifier.shadow(
                                    elevation = outerShadowElev,
                                    shape = shape,
                                    clip = false,
                                    ambientColor = outerShadowTint,
                                    spotColor = outerShadowTint
                                )
                            }
                        } else {
                            Modifier
                        }
                    )
                    .then(if (surfaceBackdrop != null) Modifier.layerBackdrop(surfaceBackdrop) else Modifier)
                    .renderLiquidGlass(
                        quality = quality,
                        backdrop = backdrop,
                        shape = shape,
                        style = effectiveStyle,
                        accessibility = accessibility,
                        isMetaballManaged = isMetaballManaged,
                        drawShadow = !shouldDrawOuterShadow,
                        morph = morph
                    )
            )
            CompositionLocalProvider(
                LocalLiquidBackdrop provides (surfaceBackdrop ?: LocalLiquidBackdrop.current),
                LocalContentColor provides contentColor
            ) { content() }
        }
    } else {
        Box(
            modifier = modifier
                .liquidGlassMetaballBridge(
                    shape = shape,
                    scaleObserver = scaleObserver,
                    onConfigChanged = { cfg ->
                        metaballConfigState.value = cfg
                        onMetaballManagedChanged?.invoke(cfg?.enabled == true)
                    }
                )
                .renderLiquidGlass(
                    quality = quality,
                    backdrop = backdrop,
                    shape = shape,
                    style = effectiveStyle,
                    accessibility = accessibility,
                    isMetaballManaged = isMetaballManaged,
                    morph = morph
                )
                .then(overlayModifier),
            contentAlignment = contentAlignment
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}

/**
 * Claims an enclosing `Modifier.liquidMetaball(...)` binding so a Liquid Glass component's
 * real inner surface bounds are registered into the metaball group without duplicate rendering.
 */
internal fun Modifier.liquidGlassMetaballBridge(
    shape: Shape,
    scaleObserver: (() -> Unit)? = null,
    onConfigChanged: (LiquidMetaballTargetConfig?) -> Unit
): Modifier = this.then(
    LiquidGlassMetaballBridgeElement(
        shape = shape,
        scaleObserver = scaleObserver,
        onConfigChanged = onConfigChanged
    )
)

private data class LiquidGlassMetaballBridgeElement(
    val shape: Shape,
    val scaleObserver: (() -> Unit)?,
    val onConfigChanged: (LiquidMetaballTargetConfig?) -> Unit
) : ModifierNodeElement<LiquidGlassMetaballBridgeNode>() {
    override fun create(): LiquidGlassMetaballBridgeNode =
        LiquidGlassMetaballBridgeNode(shape, scaleObserver, onConfigChanged)

    override fun update(node: LiquidGlassMetaballBridgeNode) {
        node.updateParams(shape, scaleObserver, onConfigChanged)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "liquidGlassMetaballBridge"
    }
}

private class LiquidGlassMetaballBridgeNode(
    private var shape: Shape,
    private var scaleObserver: (() -> Unit)?,
    private var onConfigChanged: (LiquidMetaballTargetConfig?) -> Unit
) : Modifier.Node(),
    ModifierLocalModifierNode,
    LayoutAwareModifierNode,
    GlobalPositionAwareModifierNode {

    private var boundHandoff: LiquidMetaballBindingHandoff? = null
    private var activeConfig: LiquidMetaballTargetConfig? = null
    private var latestCoordinates: LayoutCoordinates? = null

    fun updateParams(
        newShape: Shape,
        newScaleObserver: (() -> Unit)?,
        newOnConfigChanged: (LiquidMetaballTargetConfig?) -> Unit
    ) {
        val changed = shape != newShape || scaleObserver !== newScaleObserver
        shape = newShape
        scaleObserver = newScaleObserver
        onConfigChanged = newOnConfigChanged
        if (isAttached) {
            tryClaimIfNeeded()
            if (changed && activeConfig != null) {
                syncEntry()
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
            syncEntry()
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        latestCoordinates = coordinates
        if (activeConfig != null) {
            syncEntry()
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
        }
        activeConfig = newConfig
        onConfigChanged(newConfig)
        syncEntry()
    }

    private fun syncEntry() {
        val config = activeConfig ?: return
        val entry = config.state.obtainEntry(config.key)
        entry.unionId = config.unionId
        entry.shape = config.shapeOverride ?: shape
        entry.tint = config.tint
        entry.smoothnessScale = config.smoothnessScale
        entry.zIndex = config.zIndex
        entry.enabled = config.enabled
        entry.offsetProvider = config.offsetProvider
        entry.scaleProvider = config.scaleProvider
        entry.alphaProvider = config.alphaProvider
        entry.applyProvidersToBounds = false
        entry.frameSnapshotObserver = scaleObserver
        entry.layoutCoordinates = latestCoordinates
        config.state.bumpVersion()
    }

    private fun releaseClaim() {
        val prev = activeConfig
        if (prev != null) {
            prev.state.removeEntry(prev.key)
        }
        boundHandoff?.releasePlatterClaim(this)
        boundHandoff = null
        activeConfig = null
        onConfigChanged(null)
    }
}
