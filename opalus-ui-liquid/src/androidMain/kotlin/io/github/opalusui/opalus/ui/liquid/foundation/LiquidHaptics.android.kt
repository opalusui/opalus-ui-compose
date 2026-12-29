package io.github.opalusui.opalus.ui.liquid.foundation

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

private class AndroidLiquidPlatformHapticsEngine(
    private val view: View
) : LiquidPlatformHapticsEngine {
    override fun prepare(effect: LiquidHapticEffect) = Unit

    override fun perform(effect: LiquidHapticEffect, toggleState: Boolean?) {
        if (effect === LiquidHapticEffect.None) return
        val constant = if (toggleState != null && Build.VERSION.SDK_INT >= 34) {
            if (toggleState) HapticFeedbackConstants.TOGGLE_ON else HapticFeedbackConstants.TOGGLE_OFF
        } else {
            resolveConstant(effect)
        }
        view.performHapticFeedback(constant)
    }

    private fun resolveConstant(effect: LiquidHapticEffect): Int = when (effect) {
        LiquidHapticEffect.None -> HapticFeedbackConstants.CLOCK_TICK
        LiquidHapticEffect.Selection,
        LiquidHapticEffect.Alignment,
        LiquidHapticEffect.LevelChange ->
            if (Build.VERSION.SDK_INT >= 34) HapticFeedbackConstants.SEGMENT_FREQUENT_TICK
            else HapticFeedbackConstants.CLOCK_TICK
        LiquidHapticEffect.Increase,
        LiquidHapticEffect.Decrease ->
            if (Build.VERSION.SDK_INT >= 34) HapticFeedbackConstants.SEGMENT_TICK
            else HapticFeedbackConstants.CLOCK_TICK
        LiquidHapticEffect.Start ->
            if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.GESTURE_START
            else HapticFeedbackConstants.CLOCK_TICK
        LiquidHapticEffect.Stop,
        LiquidHapticEffect.PathComplete ->
            if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.GESTURE_END
            else HapticFeedbackConstants.CONTEXT_CLICK
        LiquidHapticEffect.Success ->
            if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM
            else HapticFeedbackConstants.CONTEXT_CLICK
        LiquidHapticEffect.Warning,
        LiquidHapticEffect.Error ->
            if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.REJECT
            else HapticFeedbackConstants.LONG_PRESS
        is LiquidHapticEffect.ImpactWeight -> when (effect.weight) {
            LiquidImpactWeight.Light ->
                if (Build.VERSION.SDK_INT >= 34) HapticFeedbackConstants.SEGMENT_TICK
                else if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.GESTURE_START
                else HapticFeedbackConstants.CLOCK_TICK
            LiquidImpactWeight.Medium ->
                if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM
                else HapticFeedbackConstants.CONTEXT_CLICK
            LiquidImpactWeight.Heavy -> HapticFeedbackConstants.LONG_PRESS
        }
        is LiquidHapticEffect.ImpactFlexibility -> when (effect.flexibility) {
            LiquidImpactFlexibility.Soft ->
                if (Build.VERSION.SDK_INT >= 34) HapticFeedbackConstants.SEGMENT_TICK
                else if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.GESTURE_START
                else HapticFeedbackConstants.CLOCK_TICK
            LiquidImpactFlexibility.Solid ->
                if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.CONFIRM
                else HapticFeedbackConstants.CONTEXT_CLICK
            LiquidImpactFlexibility.Rigid ->
                if (Build.VERSION.SDK_INT >= 30) HapticFeedbackConstants.GESTURE_END
                else HapticFeedbackConstants.CONTEXT_CLICK
        }
    }
}

@Composable
internal actual fun rememberPlatformHapticsEngine(): LiquidPlatformHapticsEngine {
    val view = LocalView.current
    return remember(view) { AndroidLiquidPlatformHapticsEngine(view) }
}
