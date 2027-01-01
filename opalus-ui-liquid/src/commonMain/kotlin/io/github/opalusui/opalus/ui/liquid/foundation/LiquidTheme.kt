package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import io.github.opalusui.opalus.ui.liquid.resources.Res
import io.github.opalusui.opalus.ui.liquid.resources.inter_bold
import io.github.opalusui.opalus.ui.liquid.resources.inter_medium
import io.github.opalusui.opalus.ui.liquid.resources.inter_regular
import io.github.opalusui.opalus.ui.liquid.resources.inter_semibold
import org.jetbrains.compose.resources.Font

/**
 * Liquid Glass material variant aligned with Apple HIG / SwiftUI `Glass`.
 */
enum class LiquidGlassVariant {
    /** Standard adaptive translucent material for controls, bars, and overlays. */
    Regular,

    /** High-transparency variant for compact controls resting over rich media. */
    Clear,

    /** 100% opaque native iOS solid surface (e.g. content-layer grouped lists, forms, or solid sheets). */
    Solid,

    /** Visually transparent pass-through variant for conditional disabling. */
    Identity
}

/**
 * Control scale tiers aligned with SwiftUI `.controlSize(_:)`.
 */
enum class LiquidControlSize {
    Mini,
    Small,
    Regular,
    Large,
    ExtraLarge
}

/**
 * Haptic / sensory feedback event types aligned with SwiftUI `.sensoryFeedback(_:trigger:)`.
 */
enum class LiquidSensoryFeedback {
    Selection,
    Impact,
    Increase,
    Decrease,
    Success,
    Warning,
    Error
}

/**
 * System accessibility overrides that affect Liquid Glass rendering.
 */
@Immutable
data class LiquidAccessibility(
    val reduceTransparency: Boolean = false,
    val increaseContrast: Boolean = false
)

/**
 * Semantic color tokens for Opalus Liquid Glass components aligned with iOS 26/27 HIG.
 */
@Immutable
data class LiquidColorScheme(
    val isDark: Boolean,
    val accent: Color,
    val destructive: Color,
    val success: Color,
    val glassSurface: Color,
    val glassClearSurface: Color,
    val glassProminentSurface: Color,
    val glassSolidFallback: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val onGlass: Color,
    val onGlassSecondary: Color,
    val onProminent: Color,
    val controlTrack: Color,
    val controlTrackBorder: Color,
    val controlThumb: Color
)

/**
 * Factory for default light and dark [LiquidColorScheme] palettes matching Apple iOS 26/27 HIG.
 */
object LiquidColorSchemeDefaults {

    fun light(
        accent: Color = Color(0xFF0088FF),
        destructive: Color = Color(0xFFFF3B30),
        success: Color = Color(0xFF34C759),
        glassSurface: Color = Color.White.copy(alpha = 0.28f),
        glassClearSurface: Color = Color.White.copy(alpha = 0.10f),
        glassProminentSurface: Color = accent.copy(alpha = 0.96f),
        glassSolidFallback: Color = Color.White,
        glassBorder: Color = Color.White.copy(alpha = 0.24f),
        glassHighlight: Color = Color.White.copy(alpha = 0.82f),
        onGlass: Color = Color.Black.copy(alpha = 0.90f),
        onGlassSecondary: Color = Color.Black.copy(alpha = 0.72f),
        onProminent: Color = Color.White,
        controlTrack: Color = Color(0xFF787880).copy(alpha = 0.16f),
        controlTrackBorder: Color = Color.Transparent,
        controlThumb: Color = Color.White
    ): LiquidColorScheme = LiquidColorScheme(
        isDark = false,
        accent = accent,
        destructive = destructive,
        success = success,
        glassSurface = glassSurface,
        glassClearSurface = glassClearSurface,
        glassProminentSurface = glassProminentSurface,
        glassSolidFallback = glassSolidFallback,
        glassBorder = glassBorder,
        glassHighlight = glassHighlight,
        onGlass = onGlass,
        onGlassSecondary = onGlassSecondary,
        onProminent = onProminent,
        controlTrack = controlTrack,
        controlTrackBorder = controlTrackBorder,
        controlThumb = controlThumb
    )

    fun dark(
        accent: Color = Color(0xFF0A84FF),
        destructive: Color = Color(0xFFFF453A),
        success: Color = Color(0xFF30D158),
        glassSurface: Color = Color.White.copy(alpha = 0.13f),
        glassClearSurface: Color = Color.White.copy(alpha = 0.08f),
        glassProminentSurface: Color = accent.copy(alpha = 0.96f),
        glassSolidFallback: Color = Color(0xFF1C1C1E),
        glassBorder: Color = Color.White.copy(alpha = 0.14f),
        glassHighlight: Color = Color.White.copy(alpha = 0.56f),
        onGlass: Color = Color.White.copy(alpha = 0.96f),
        onGlassSecondary: Color = Color(0xFFEBEBF5).copy(alpha = 0.76f),
        onProminent: Color = Color.White,
        controlTrack: Color = Color(0xFF787880).copy(alpha = 0.34f),
        controlTrackBorder: Color = Color.Transparent,
        controlThumb: Color = Color.White
    ): LiquidColorScheme = LiquidColorScheme(
        isDark = true,
        accent = accent,
        destructive = destructive,
        success = success,
        glassSurface = glassSurface,
        glassClearSurface = glassClearSurface,
        glassProminentSurface = glassProminentSurface,
        glassSolidFallback = glassSolidFallback,
        glassBorder = glassBorder,
        glassHighlight = glassHighlight,
        onGlass = onGlass,
        onGlassSecondary = onGlassSecondary,
        onProminent = onProminent,
        controlTrack = controlTrack,
        controlTrackBorder = controlTrackBorder,
        controlThumb = controlThumb
    )
}

val LocalLiquidColorScheme = staticCompositionLocalOf { LiquidColorSchemeDefaults.light() }
val LocalLiquidAccessibility = staticCompositionLocalOf { LiquidAccessibility() }
val LocalLiquidBackdrop = compositionLocalOf<Backdrop> { emptyBackdrop() }
val LocalLiquidControlSize = staticCompositionLocalOf { LiquidControlSize.Regular }
internal val LocalRawSensoryFeedbackObserver = staticCompositionLocalOf<(LiquidSensoryFeedback) -> Unit> { {} }
val LocalLiquidSensoryFeedback = staticCompositionLocalOf<(LiquidSensoryFeedback) -> Unit> { {} }
val LocalLiquidFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.SansSerif }
val LocalLiquidGlassOpticsOverride = compositionLocalOf<LiquidGlassOptics?> { null }

/**
 * Loads the bundled open-source Inter v4.1 typeface (SIL Open Font License 1.1,
 * Regular / Medium / SemiBold / Bold), visually aligned with Apple SF Pro UI proportions.
 */
@Composable
fun rememberLiquidAppleFontFamily(): FontFamily {
    val regular = Font(Res.font.inter_regular, FontWeight.Normal)
    val medium = Font(Res.font.inter_medium, FontWeight.Medium)
    val semibold = Font(Res.font.inter_semibold, FontWeight.SemiBold)
    val bold = Font(Res.font.inter_bold, FontWeight.Bold)
    return remember(regular, medium, semibold, bold) {
        FontFamily(regular, medium, semibold, bold)
    }
}

/**
 * Convenience accessors for the current [LiquidTheme] CompositionLocals.
 */
object LiquidTheme {
    val renderQuality: LiquidRenderQuality
        @Composable
        @ReadOnlyComposable
        get() = LocalLiquidRenderQuality.current

    val colorScheme: LiquidColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalLiquidColorScheme.current

    val accessibility: LiquidAccessibility
        @Composable
        @ReadOnlyComposable
        get() = LocalLiquidAccessibility.current

    val backdrop: Backdrop
        @Composable
        @ReadOnlyComposable
        get() = LocalLiquidBackdrop.current

    val controlSize: LiquidControlSize
        @Composable
        @ReadOnlyComposable
        get() = LocalLiquidControlSize.current

    val fontFamily: FontFamily
        @Composable
        @ReadOnlyComposable
        get() = LocalLiquidFontFamily.current

    val isDark: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalLiquidColorScheme.current.isDark
}

/**
 * Provides Liquid Glass color tokens, accessibility flags, control size, sensory feedback hook,
 * Apple SF-matched typography, optional global glass optics override, and a shared [Backdrop]
 * to all descendant Opalus Liquid components.
 */
@Composable
fun LiquidTheme(
    isDark: Boolean = isSystemInDarkTheme(),
    colorScheme: LiquidColorScheme = if (isDark) LiquidColorSchemeDefaults.dark() else LiquidColorSchemeDefaults.light(),
    accessibility: LiquidAccessibility = LocalLiquidAccessibility.current,
    controlSize: LiquidControlSize = LocalLiquidControlSize.current,
    fontFamily: FontFamily? = null,
    glassOpticsOverride: LiquidGlassOptics? = LocalLiquidGlassOpticsOverride.current,
    onSensoryFeedback: (LiquidSensoryFeedback) -> Unit = LocalRawSensoryFeedbackObserver.current,
    backdrop: Backdrop? = null,
    renderQuality: LiquidRenderQuality = LocalLiquidRenderQuality.current,
    prewarmShaders: Boolean = true,
    hapticsPolicy: LiquidHapticsPolicy = LocalLiquidHapticsPolicy.current,
    content: @Composable () -> Unit
) {
    val resolvedBackdrop = backdrop ?: LocalLiquidBackdrop.current
    val resolvedFont = fontFamily ?: rememberLiquidAppleFontFamily()
    val platformHapticsEngine = rememberPlatformHapticsEngine()
    val hapticsController = remember(hapticsPolicy, platformHapticsEngine, onSensoryFeedback) {
        LiquidHapticsController(hapticsPolicy, platformHapticsEngine, onSensoryFeedback)
    }
    val bridgedSensoryFeedback: (LiquidSensoryFeedback) -> Unit = remember(hapticsController) {
        { feedback -> hapticsController.perform(LiquidHapticSource.Custom, feedback) }
    }
    CompositionLocalProvider(
        LocalLiquidRenderQuality provides renderQuality,
        LocalLiquidColorScheme provides colorScheme,
        LocalLiquidAccessibility provides accessibility,
        LocalLiquidControlSize provides controlSize,
        LocalLiquidFontFamily provides resolvedFont,
        LocalLiquidGlassOpticsOverride provides glassOpticsOverride,
        LocalLiquidHapticsPolicy provides hapticsPolicy,
        LocalLiquidHapticsController provides hapticsController,
        LocalRawSensoryFeedbackObserver provides onSensoryFeedback,
        LocalLiquidSensoryFeedback provides bridgedSensoryFeedback,
        LocalLiquidBackdrop provides resolvedBackdrop
    ) {
        ProvideTextStyle(
            value = LocalTextStyle.current.copy(
                fontFamily = resolvedFont,
                letterSpacing = (-0.2).sp
            )
        ) {
            content()
            if (prewarmShaders) {
                LiquidGlassPrewarm(backdrop = resolvedBackdrop)
            }
        }
    }
}
