package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.modifier.ModifierLocalModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.LayoutAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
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
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballBindingHandoff
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballTargetConfig
import io.github.opalusui.opalus.ui.liquid.ModifierLocalLiquidMetaballBinding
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
): Modifier {
    if (isMetaballManaged || style.variant == LiquidGlassVariant.Identity) {
        return this
    }

    if (style.variant == LiquidGlassVariant.Solid || accessibility.reduceTransparency) {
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

    val lensSupported = shape.supportsLiquidLens()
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
    val isLightSurface = style.surfaceColor.luminance() > 0.55f && style.surfaceColor.alpha >= 0.20f
    val isProminentSurface = style.surfaceColor.alpha >= 0.85f &&
        (kotlin.math.abs(style.surfaceColor.red - style.surfaceColor.blue) > 0.08f ||
            kotlin.math.abs(style.surfaceColor.red - style.surfaceColor.green) > 0.08f)
    val borderPath = Path()
    val innerRimPath = Path()
    val clipSheenPath = Path()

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
                    lens(
                        refractionHeight = style.optics.refractionHeight.toPx(),
                        refractionAmount = refractPx,
                        depthEffect = style.optics.depthEffect,
                        chromaticAberration = style.optics.chromaticAberration
                    )
                }
            },
            highlight = {
                val baseHighlight = if (!style.optics.adaptiveLuminance) {
                    Highlight.Default
                } else {
                    Highlight.Ambient
                }
                baseHighlight.copy(alpha = style.optics.highlightAlpha.coerceIn(0f, 1f))
            },
            shadow = if (drawShadow && style.optics.shadowAlpha > 0.001f && style.optics.shadowRadius > 0.dp) {
                {
                    Shadow(
                        radius = style.optics.shadowRadius,
                        offset = DpOffset(0.dp, style.optics.shadowOffsetY),
                        color = Color.Black.copy(alpha = style.optics.shadowAlpha.coerceIn(0f, 1f)),
                        alpha = 1f
                    )
                }
            } else {
                null
            },
            innerShadow = if (style.optics.innerShadowAlpha > 0.001f && style.optics.innerShadowRadius > 0.dp) {
                {
                    InnerShadow(
                        radius = style.optics.innerShadowRadius,
                        offset = DpOffset.Zero,
                        color = Color.Black.copy(alpha = style.optics.innerShadowAlpha.coerceIn(0f, 1f)),
                        alpha = 1f
                    )
                }
            } else {
                null
            },
            onDrawSurface = {
                val effectiveSurfaceColor = if (!style.optics.surfaceAlpha.isNaN() && !isProminentSurface) {
                    style.surfaceColor.copy(alpha = style.optics.surfaceAlpha.coerceIn(0f, 1f))
                } else {
                    style.surfaceColor
                }
                if (shape is Capsule) {
                    val r = size.minDimension / 2f
                    if (style.dimmingScrim) {
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.35f),
                            cornerRadius = CornerRadius(r, r)
                        )
                    }
                    drawRoundRect(
                        color = effectiveSurfaceColor,
                        cornerRadius = CornerRadius(r, r)
                    )
                    if (style.tint != Color.Unspecified && style.tint.alpha > 0f) {
                        drawRoundRect(
                            color = style.tint,
                            cornerRadius = CornerRadius(r, r)
                        )
                    }
                    if (isProminentSurface) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                0.0f to Color.White.copy(alpha = 0.07f),
                                0.48f to Color.Transparent,
                                startY = 0f,
                                endY = size.height
                            ),
                            cornerRadius = CornerRadius(r, r)
                        )
                    } else if (style.variant == LiquidGlassVariant.Clear) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                0.0f to Color.White.copy(alpha = 0.16f),
                                0.28f to Color.Transparent,
                                startY = 0f,
                                endY = size.height
                            ),
                            cornerRadius = CornerRadius(r, r)
                        )
                    }
                } else {
                    val outline = shape.createOutline(size, layoutDirection, this)
                    clipSheenPath.reset()
                    clipSheenPath.addOutline(outline)
                    if (style.dimmingScrim) {
                        drawPath(path = clipSheenPath, color = Color.Black.copy(alpha = 0.35f))
                    }
                    drawPath(path = clipSheenPath, color = effectiveSurfaceColor)
                    if (style.tint != Color.Unspecified && style.tint.alpha > 0f) {
                        drawPath(path = clipSheenPath, color = style.tint)
                    }
                    if (isProminentSurface) {
                        clipPath(clipSheenPath) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    0.0f to Color.White.copy(alpha = 0.22f),
                                    0.48f to Color.Transparent,
                                    startY = 0f,
                                    endY = size.height
                                )
                            )
                        }
                    } else if (style.variant == LiquidGlassVariant.Clear) {
                        clipPath(clipSheenPath) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    0.0f to Color.White.copy(alpha = 0.16f),
                                    0.28f to Color.Transparent,
                                    startY = 0f,
                                    endY = size.height
                                )
                            )
                        }
                    }
                }
            }
        )
        .drawWithContent {
            drawContent()
            if (!hasBorder) return@drawWithContent

            // 1. Subtle directional 45° diagonal specular bevel matching Apple Liquid Glass
            val innerRimStroke = 0.55.dp.toPx()
            if (size.width > innerRimStroke * 2f && size.height > innerRimStroke * 2f) {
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
                innerRimPath.reset()
                innerRimPath.addOutline(shape.createOutline(rimSize, layoutDirection, this))
                innerRimPath.translate(Offset(rimInset, rimInset))
                drawPath(
                    path = innerRimPath,
                    brush = rimBrush,
                    style = Stroke(width = innerRimStroke)
                )
            }

            // 2. Whisper outer contact hairline ONLY on light surfaces (or High Contrast)
            val strokeW = effectiveBorderWidth.toPx()
            if ((isLightSurface || accessibility.increaseContrast) && strokeW > 0f && effectiveBorderColor.alpha > 0f) {
                val inset = strokeW * 0.5f
                val borderSize = Size(
                    width = (size.width - strokeW).coerceAtLeast(0f),
                    height = (size.height - strokeW).coerceAtLeast(0f)
                )
                borderPath.reset()
                borderPath.addOutline(shape.createOutline(borderSize, layoutDirection, this))
                borderPath.translate(Offset(inset, inset))
                drawPath(
                    path = borderPath,
                    color = effectiveBorderColor,
                    style = Stroke(width = strokeW)
                )
            }
        }
}

/**
 * Invisible `1dp` warm-up node that triggers Skia/DirectX compilation and attachment of the
 * shared Liquid Glass `vibrancy` + `blur` + `lens` RenderEffect pipelines once at screen/app
 * entry. Place inside a [LiquidBackdropBox] (or anywhere under [LiquidTheme]) to eliminate
 * first-interaction shader compilation freezes on menus, sheets, alerts, and search bars.
 */
@Composable
fun LiquidGlassPrewarm(
    modifier: Modifier = Modifier,
    backdrop: Backdrop = LocalLiquidBackdrop.current
) {
    val isDark = LiquidTheme.isDark
    val accessibility = LocalLiquidAccessibility.current
    if (accessibility.reduceTransparency) return
    Box(
        modifier = modifier
            .size(1.dp)
            .alpha(0.004f)
            .liquidGlass(
                backdrop = backdrop,
                shape = Capsule(),
                style = LiquidGlassDefaults.regular(isDark = isDark, interactive = true),
                accessibility = accessibility
            )
    )
    Box(
        modifier = modifier
            .size(1.dp)
            .alpha(0.004f)
            .liquidGlass(
                backdrop = backdrop,
                shape = RoundedRectangle(28.dp),
                style = LiquidGlassDefaults.frosted(isDark = isDark, interactive = true),
                accessibility = accessibility
            )
    )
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
    val metaballConfigState = remember { mutableStateOf<LiquidMetaballTargetConfig?>(null) }
    val isMetaballManaged = metaballConfigState.value?.enabled == true
    val opticsOverride = LocalLiquidGlassOpticsOverride.current
    val resolvedStyle = if (opticsOverride != null && style.variant != LiquidGlassVariant.Identity && style.variant != LiquidGlassVariant.Solid) {
        style.copy(optics = opticsOverride)
    } else {
        style
    }
    val effectiveStyle = if (accessibility.reduceTransparency && resolvedStyle.solidFallbackColor == Color.Unspecified) {
        resolvedStyle.copy(solidFallbackColor = LocalLiquidColorScheme.current.glassSolidFallback)
    } else {
        resolvedStyle
    }
    val isSolidSurface = effectiveStyle.variant == LiquidGlassVariant.Solid || accessibility.reduceTransparency
    val useSiblingSurface = effectiveStyle.variant != LiquidGlassVariant.Identity &&
        (isSolidSurface || isolateBackdrop || surfaceModifier !== Modifier)

    if (useSiblingSurface) {
        val shouldIsolate = !isMetaballManaged && (isSolidSurface || isolateBackdrop)
        val surfaceBackdrop = if (shouldIsolate) rememberLayerBackdrop() else null
        val outerShadowElev = if (shouldIsolate && effectiveStyle.optics.shadowAlpha > 0.001f && effectiveStyle.optics.shadowRadius > 0.dp) {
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
                            Modifier.shadow(
                                elevation = outerShadowElev,
                                shape = shape,
                                clip = false,
                                ambientColor = outerShadowTint,
                                spotColor = outerShadowTint
                            )
                        } else {
                            Modifier
                        }
                    )
                    .then(if (surfaceBackdrop != null) Modifier.layerBackdrop(surfaceBackdrop) else Modifier)
                    .liquidGlass(
                        backdrop = backdrop,
                        shape = shape,
                        style = effectiveStyle,
                        accessibility = accessibility,
                        isMetaballManaged = isMetaballManaged,
                        drawShadow = !shouldIsolate
                    )
            )
            if (surfaceBackdrop != null) {
                ProvideLiquidBackdrop(surfaceBackdrop) {
                    CompositionLocalProvider(LocalContentColor provides contentColor) {
                        content()
                    }
                }
            } else {
                CompositionLocalProvider(LocalContentColor provides contentColor) {
                    content()
                }
            }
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
                .liquidGlass(
                    backdrop = backdrop,
                    shape = shape,
                    style = effectiveStyle,
                    accessibility = accessibility,
                    isMetaballManaged = isMetaballManaged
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
    private var consumerRegistered = false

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
            if (consumerRegistered) {
                prev.state.unregisterPlatterConsumer()
                consumerRegistered = false
            }
        }
        activeConfig = newConfig
        onConfigChanged(newConfig)
        if (!consumerRegistered && newConfig.enabled) {
            newConfig.state.registerPlatterConsumer()
            consumerRegistered = true
        } else if (consumerRegistered && !newConfig.enabled) {
            newConfig.state.unregisterPlatterConsumer()
            consumerRegistered = false
        }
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
            if (consumerRegistered) {
                prev.state.unregisterPlatterConsumer()
                consumerRegistered = false
            }
        }
        boundHandoff?.releasePlatterClaim(this)
        boundHandoff = null
        activeConfig = null
        onConfigChanged(null)
    }
}
