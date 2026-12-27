package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.emptyBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

/**
 * Provides a shared [Backdrop] instance to all descendants via [LocalLiquidBackdrop].
 */
@Composable
fun ProvideLiquidBackdrop(
    backdrop: Backdrop,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLiquidBackdrop provides backdrop, content = content)
}

/**
 * Records [background] into a shared [Backdrop] layer and exposes it to [content] both as
 * a parameter and implicitly via [LocalLiquidBackdrop], removing repetitive parameter plumbing.
 */
@Composable
fun LiquidBackdropBox(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    background: @Composable BoxScope.() -> Unit,
    content: @Composable BoxScope.(backdrop: Backdrop) -> Unit
) {
    val layerBackdrop = if (LiquidTheme.renderQuality.usesBackdrop) rememberLayerBackdrop() else null
    val backdrop = layerBackdrop ?: emptyBackdrop()
    Box(
        modifier = modifier,
        contentAlignment = contentAlignment
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(if (layerBackdrop != null) Modifier.layerBackdrop(layerBackdrop) else Modifier),
            content = background
        )
        ProvideLiquidBackdrop(backdrop) {
            content(backdrop)
        }
    }
}
