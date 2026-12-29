package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.runtime.Composable

@Composable
internal actual fun rememberPlatformHapticsEngine(): LiquidPlatformHapticsEngine =
    NoOpLiquidPlatformHapticsEngine
