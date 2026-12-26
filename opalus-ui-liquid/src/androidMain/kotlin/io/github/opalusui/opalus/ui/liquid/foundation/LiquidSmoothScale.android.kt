package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

internal actual fun Modifier.liquidSmoothScale(
    scaleX: () -> Float,
    scaleY: () -> Float,
    translationX: () -> Float,
    translationY: () -> Float,
    alpha: () -> Float,
    isParentScaled: () -> Boolean,
    alwaysRaster: Boolean
): Modifier = this.graphicsLayer {
    this.scaleX = scaleX()
    this.scaleY = scaleY()
    this.translationX = translationX()
    this.translationY = translationY()
    this.alpha = alpha()
}
