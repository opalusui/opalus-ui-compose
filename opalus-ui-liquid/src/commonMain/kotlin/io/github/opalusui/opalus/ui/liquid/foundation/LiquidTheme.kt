package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop

/**
 * Liquid Glass material variant aligned with Apple HIG / SwiftUI `Glass`.
 */
enum class LiquidGlassVariant {
    /** Standard adaptive translucent material for controls, bars, and overlays. */
    Regular,

    /** High-transparency variant for compact controls resting over rich media. */
    Clear,

    /** Visually transparent pass-through variant for conditional disabling. */
    Identity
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
        glassSurface: Color = Color.White.copy(alpha = 0.72f),
        glassClearSurface: Color = Color.White.copy(alpha = 0.10f),
        glassProminentSurface: Color = accent.copy(alpha = 0.96f),
        glassSolidFallback: Color = Color(0xFFF2F2F7).copy(alpha = 0.98f),
        glassBorder: Color = Color.Black.copy(alpha = 0.06f),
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
        glassSolidFallback: Color = Color(0xFF1C1C1E).copy(alpha = 0.98f),
        glassBorder: Color = Color.White.copy(alpha = 0.24f),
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

/**
 * Convenience accessors for the current [LiquidTheme] CompositionLocals.
 */
object LiquidTheme {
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

    val isDark: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalLiquidColorScheme.current.isDark
}

/**
 * Provides Liquid Glass color tokens, accessibility flags, and an optional shared [Backdrop]
 * to all descendant Opalus Liquid components.
 */
@Composable
fun LiquidTheme(
    isDark: Boolean = isSystemInDarkTheme(),
    colorScheme: LiquidColorScheme = if (isDark) LiquidColorSchemeDefaults.dark() else LiquidColorSchemeDefaults.light(),
    accessibility: LiquidAccessibility = LocalLiquidAccessibility.current,
    backdrop: Backdrop? = null,
    content: @Composable () -> Unit
) {
    val resolvedBackdrop = backdrop ?: LocalLiquidBackdrop.current
    CompositionLocalProvider(
        LocalLiquidColorScheme provides colorScheme,
        LocalLiquidAccessibility provides accessibility,
        LocalLiquidBackdrop provides resolvedBackdrop,
        content = content
    )
}
