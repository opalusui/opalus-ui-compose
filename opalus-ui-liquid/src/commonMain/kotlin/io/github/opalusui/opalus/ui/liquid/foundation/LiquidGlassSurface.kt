package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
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
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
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
    val highlightAlpha: Float = 0.72f,
    val shadowRadius: Dp = 10.dp,
    val shadowOffsetY: Dp = 2.5.dp,
    val shadowAlpha: Float = 0.10f,
    val innerShadowRadius: Dp = 3.dp,
    val innerShadowAlpha: Float = 0.04f,
    val borderWidth: Dp = 0.5.dp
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
    val dimmingScrim: Boolean = false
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
            highlightAlpha = if (!isDark) 0.72f else 0.42f,
            shadowRadius = 10.dp,
            shadowOffsetY = 2.5.dp,
            shadowAlpha = if (!isDark) 0.10f else 0.30f,
            innerShadowRadius = 3.dp,
            innerShadowAlpha = if (!isDark) 0.04f else 0.10f,
            borderWidth = 0.5.dp
        ),
        surfaceColor: Color = if (!isDark) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.13f),
        borderColor: Color = if (!isDark) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.22f)
    ): LiquidGlassStyle = LiquidGlassStyle(
        variant = LiquidGlassVariant.Regular,
        surfaceColor = surfaceColor,
        tint = tint,
        borderColor = borderColor,
        optics = optics,
        interactive = interactive,
        dimmingScrim = false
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
            highlightAlpha = if (!isDark) 0.85f else 0.72f,
            shadowRadius = 8.dp,
            shadowOffsetY = 2.dp,
            shadowAlpha = if (!isDark) 0.10f else 0.28f,
            innerShadowRadius = 2.dp,
            innerShadowAlpha = 0.04f,
            borderWidth = 0.5.dp
        ),
        surfaceColor: Color = if (!isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.08f),
        borderColor: Color = if (!isDark) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.24f)
    ): LiquidGlassStyle = LiquidGlassStyle(
        variant = LiquidGlassVariant.Clear,
        surfaceColor = surfaceColor,
        tint = tint,
        borderColor = borderColor,
        optics = optics,
        interactive = interactive,
        dimmingScrim = dimmingScrim
    )

    fun prominent(
        isDark: Boolean = false,
        accentColor: Color = if (!isDark) Color(0xFF0088FF) else Color(0xFF0A84FF),
        interactive: Boolean = false,
        optics: LiquidGlassOptics = LiquidGlassOptics(
            blurRadius = 8.dp,
            refractionHeight = 10.dp,
            refractionAmount = 8.dp,
            highlightAlpha = 0.48f,
            shadowRadius = 12.dp,
            shadowOffsetY = 3.dp,
            shadowAlpha = if (!isDark) 0.18f else 0.34f,
            innerShadowRadius = 3.dp,
            innerShadowAlpha = 0.08f,
            borderWidth = 0.5.dp
        ),
        surfaceColor: Color = accentColor.copy(alpha = 0.96f),
        borderColor: Color = Color.White.copy(alpha = 0.28f)
    ): LiquidGlassStyle = LiquidGlassStyle(
        variant = LiquidGlassVariant.Regular,
        surfaceColor = surfaceColor,
        tint = Color.Unspecified,
        borderColor = borderColor,
        optics = optics,
        interactive = interactive,
        dimmingScrim = false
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
    isMetaballManaged: Boolean = false
): Modifier {
    if (isMetaballManaged || style.variant == LiquidGlassVariant.Identity) {
        return this
    }

    if (accessibility.reduceTransparency) {
        val baseSolid = when {
            style.surfaceColor.alpha >= 0.7f -> style.surfaceColor.copy(alpha = 0.98f)
            style.tint != Color.Unspecified && style.tint.alpha > 0f -> style.tint.copy(alpha = 0.94f)
            else -> style.surfaceColor.copy(alpha = 0.96f)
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
        return this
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
    val isLightSurface = style.surfaceColor.luminance() > 0.55f && style.surfaceColor.alpha >= 0.35f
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
                val baseHighlight = if (style.variant == LiquidGlassVariant.Clear || !style.optics.adaptiveLuminance) {
                    Highlight.Default
                } else {
                    Highlight.Ambient
                }
                baseHighlight.copy(alpha = style.optics.highlightAlpha.coerceIn(0f, 1f))
            },
            shadow = if (style.optics.shadowAlpha > 0.001f && style.optics.shadowRadius > 0.dp) {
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
                if (shape is Capsule) {
                    val r = size.minDimension / 2f
                    if (style.dimmingScrim) {
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.35f),
                            cornerRadius = CornerRadius(r, r)
                        )
                    }
                    drawRoundRect(
                        color = style.surfaceColor,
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
                                0.0f to Color.White.copy(alpha = 0.22f),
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
                    drawPath(path = clipSheenPath, color = style.surfaceColor)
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

            // 1. Directional 45° diagonal specular bevel matching Apple Liquid Glass
            val innerRimStroke = 0.85.dp.toPx()
            if (size.width > innerRimStroke * 2f && size.height > innerRimStroke * 2f) {
                val rimInset = innerRimStroke * 0.5f + if (isLightSurface) effectiveBorderWidth.toPx() * 0.5f else 0f
                val rimSize = Size(
                    width = (size.width - rimInset * 2f).coerceAtLeast(0f),
                    height = (size.height - rimInset * 2f).coerceAtLeast(0f)
                )
                val rimBrush = if (isLightSurface || style.variant == LiquidGlassVariant.Clear) {
                    Brush.linearGradient(
                        0.0f to Color.White.copy(alpha = 0.78f),
                        0.34f to Color.White.copy(alpha = 0.14f),
                        0.66f to Color.White.copy(alpha = 0.06f),
                        1.0f to Color.White.copy(alpha = 0.44f),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                } else {
                    Brush.linearGradient(
                        0.0f to Color.White.copy(alpha = 0.36f),
                        0.34f to Color.White.copy(alpha = 0.06f),
                        0.66f to Color.White.copy(alpha = 0.04f),
                        1.0f to Color.White.copy(alpha = 0.20f),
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
    content: @Composable BoxScope.() -> Unit
) {
    val metaballConfigState = remember { mutableStateOf<LiquidMetaballTargetConfig?>(null) }
    val isMetaballManaged = metaballConfigState.value?.enabled == true

    Box(
        modifier = modifier
            .liquidGlassMetaballBridge(
                shape = shape,
                scaleObserver = scaleObserver,
                onConfigChanged = { metaballConfigState.value = it }
            )
            .liquidGlass(
                backdrop = backdrop,
                shape = shape,
                style = style,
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
