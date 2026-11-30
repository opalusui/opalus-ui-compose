package io.github.opalusui.opalus.ui.liquid

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import com.kyant.backdrop.RuntimeShader
import com.kyant.backdrop.asAndroidRuntimeShader

internal actual fun createMetaballBackdropRenderEffect(
    shader: RuntimeShader,
    uniformShaderName: String,
    blurRadiusPx: Float
): RenderEffect? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
    val shaderEffect = AndroidRenderEffect.createRuntimeShaderEffect(
        shader.asAndroidRuntimeShader(),
        uniformShaderName
    )
    val composed = if (blurRadiusPx > 0.1f) {
        val blurEffect = AndroidRenderEffect.createBlurEffect(
            blurRadiusPx,
            blurRadiusPx,
            Shader.TileMode.CLAMP
        )
        AndroidRenderEffect.createChainEffect(shaderEffect, blurEffect)
    } else {
        shaderEffect
    }
    return composed.asComposeRenderEffect()
}
