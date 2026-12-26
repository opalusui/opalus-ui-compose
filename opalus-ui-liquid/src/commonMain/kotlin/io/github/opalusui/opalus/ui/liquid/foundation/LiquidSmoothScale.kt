package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.ui.Modifier

/**
 * Scales and translates content smoothly without fractional-scale glyph re-hinting jitter.
 *
 * On Skiko (Desktop/iOS/Web), rasterizes content at exact 1.0x identity matrix into a reusable
 * offscreen surface and draws it back with linear filtering whenever active scaling occurs.
 * On Android, delegates directly to hardware-accelerated [androidx.compose.ui.graphics.graphicsLayer]
 * whose RenderNode already performs smooth GPU texture scaling.
 */
internal expect fun Modifier.liquidSmoothScale(
    scaleX: () -> Float,
    scaleY: () -> Float = scaleX,
    translationX: () -> Float = { 0f },
    translationY: () -> Float = { 0f },
    alpha: () -> Float = { 1f },
    isParentScaled: () -> Boolean = { false },
    alwaysRaster: Boolean = false
): Modifier
