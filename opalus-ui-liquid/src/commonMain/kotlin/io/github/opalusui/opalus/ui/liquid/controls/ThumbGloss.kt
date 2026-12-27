package io.github.opalusui.opalus.ui.liquid.controls

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Reuse each gradient while dragging at a stable pressure. Brush resolves its own draw size. */
internal class ThumbGloss {
    private var lastSheen = Float.NaN
    private var lastRim = Float.NaN
    private lateinit var sheenBrush: Brush
    private lateinit var rimBrush: Brush

    fun sheen(press: Float): Brush {
        if (lastSheen != press) {
            lastSheen = press
            sheenBrush = Brush.verticalGradient(
                0f to Color.White.copy(alpha = 0.18f * press), 0.22f to Color.Transparent
            )
        }
        return sheenBrush
    }

    fun rim(press: Float): Brush {
        if (lastRim != press) {
            lastRim = press
            rimBrush = Brush.linearGradient(
                0f to Color.White.copy(alpha = 0.62f * press),
                0.4f to Color.White.copy(alpha = 0.10f * press),
                1f to Color.White.copy(alpha = 0.34f * press)
            )
        }
        return rimBrush
    }
}
