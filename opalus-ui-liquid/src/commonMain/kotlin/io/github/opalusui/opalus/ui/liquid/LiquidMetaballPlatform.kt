package io.github.opalusui.opalus.ui.liquid

import androidx.compose.ui.graphics.RenderEffect
import com.kyant.backdrop.RuntimeShader

/**
 * 跨平台构造将可选前置高斯模糊与融球光学 RuntimeShader 串联的 RenderEffect。
 */
internal expect fun createMetaballBackdropRenderEffect(
    shader: RuntimeShader,
    uniformShaderName: String,
    blurRadiusPx: Float
): RenderEffect?
