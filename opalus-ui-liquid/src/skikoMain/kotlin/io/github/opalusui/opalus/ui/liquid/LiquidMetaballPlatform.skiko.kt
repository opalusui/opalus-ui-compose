package io.github.opalusui.opalus.ui.liquid

import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import com.kyant.backdrop.RuntimeShader
import com.kyant.backdrop.asSkikoRuntimeShader
import org.jetbrains.skia.FilterTileMode
import org.jetbrains.skia.ImageFilter

internal actual fun createMetaballBackdropRenderEffect(
    shader: RuntimeShader,
    uniformShaderName: String,
    blurRadiusPx: Float
): RenderEffect? {
    val blurFilter = if (blurRadiusPx > 0.1f) {
        val sigma = blurRadiusPx * 0.57735f + 0.5f
        ImageFilter.makeBlur(
            sigmaX = sigma,
            sigmaY = sigma,
            mode = FilterTileMode.CLAMP
        )
    } else {
        null
    }
    val runtimeFilter = ImageFilter.makeRuntimeShader(
        runtimeShaderBuilder = shader.asSkikoRuntimeShader(),
        shaderName = uniformShaderName,
        input = blurFilter
    )
    return runtimeFilter.asComposeRenderEffect()
}
