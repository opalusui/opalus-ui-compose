package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle
import platform.UIKit.UINotificationFeedbackGenerator
import platform.UIKit.UINotificationFeedbackType
import platform.UIKit.UISelectionFeedbackGenerator

private class IosLiquidPlatformHapticsEngine : LiquidPlatformHapticsEngine {
    private val selection by lazy(LazyThreadSafetyMode.NONE) {
        UISelectionFeedbackGenerator()
    }
    private val notification by lazy(LazyThreadSafetyMode.NONE) {
        UINotificationFeedbackGenerator()
    }
    private val impactLight by lazy(LazyThreadSafetyMode.NONE) {
        UIImpactFeedbackGenerator(style = UIImpactFeedbackStyle.UIImpactFeedbackStyleLight)
    }
    private val impactMedium by lazy(LazyThreadSafetyMode.NONE) {
        UIImpactFeedbackGenerator(style = UIImpactFeedbackStyle.UIImpactFeedbackStyleMedium)
    }
    private val impactHeavy by lazy(LazyThreadSafetyMode.NONE) {
        UIImpactFeedbackGenerator(style = UIImpactFeedbackStyle.UIImpactFeedbackStyleHeavy)
    }
    private val impactRigid by lazy(LazyThreadSafetyMode.NONE) {
        UIImpactFeedbackGenerator(style = UIImpactFeedbackStyle.UIImpactFeedbackStyleRigid)
    }
    private val impactSoft by lazy(LazyThreadSafetyMode.NONE) {
        UIImpactFeedbackGenerator(style = UIImpactFeedbackStyle.UIImpactFeedbackStyleSoft)
    }

    override fun prepare(effect: LiquidHapticEffect) {
        when (effect) {
            LiquidHapticEffect.None -> Unit
            LiquidHapticEffect.Selection,
            LiquidHapticEffect.Alignment,
            LiquidHapticEffect.LevelChange -> selection.prepare()
            LiquidHapticEffect.Success,
            LiquidHapticEffect.Warning,
            LiquidHapticEffect.Error -> notification.prepare()
            LiquidHapticEffect.Increase,
            LiquidHapticEffect.Start -> impactLight.prepare()
            LiquidHapticEffect.Decrease -> impactSoft.prepare()
            LiquidHapticEffect.Stop -> impactRigid.prepare()
            LiquidHapticEffect.PathComplete -> impactMedium.prepare()
            is LiquidHapticEffect.ImpactWeight -> impactGenerator(effect.weight).prepare()
            is LiquidHapticEffect.ImpactFlexibility -> impactGenerator(effect.flexibility).prepare()
        }
    }

    override fun perform(effect: LiquidHapticEffect, toggleState: Boolean?) {
        when (effect) {
            LiquidHapticEffect.None -> Unit
            LiquidHapticEffect.Selection,
            LiquidHapticEffect.Alignment,
            LiquidHapticEffect.LevelChange -> selection.selectionChanged()
            LiquidHapticEffect.Success ->
                notification.notificationOccurred(UINotificationFeedbackType.UINotificationFeedbackTypeSuccess)
            LiquidHapticEffect.Warning ->
                notification.notificationOccurred(UINotificationFeedbackType.UINotificationFeedbackTypeWarning)
            LiquidHapticEffect.Error ->
                notification.notificationOccurred(UINotificationFeedbackType.UINotificationFeedbackTypeError)
            LiquidHapticEffect.Increase -> impactLight.impactOccurredWithIntensity(0.70)
            LiquidHapticEffect.Decrease -> impactSoft.impactOccurredWithIntensity(0.60)
            LiquidHapticEffect.Start -> impactLight.impactOccurredWithIntensity(0.65)
            LiquidHapticEffect.Stop -> impactRigid.impactOccurredWithIntensity(0.75)
            LiquidHapticEffect.PathComplete -> impactMedium.impactOccurredWithIntensity(0.85)
            is LiquidHapticEffect.ImpactWeight ->
                impactGenerator(effect.weight).impactOccurredWithIntensity(effect.intensity.coerceIn(0f, 1f).toDouble())
            is LiquidHapticEffect.ImpactFlexibility ->
                impactGenerator(effect.flexibility).impactOccurredWithIntensity(effect.intensity.coerceIn(0f, 1f).toDouble())
        }
    }

    private fun impactGenerator(weight: LiquidImpactWeight): UIImpactFeedbackGenerator = when (weight) {
        LiquidImpactWeight.Light -> impactLight
        LiquidImpactWeight.Medium -> impactMedium
        LiquidImpactWeight.Heavy -> impactHeavy
    }

    private fun impactGenerator(flexibility: LiquidImpactFlexibility): UIImpactFeedbackGenerator = when (flexibility) {
        LiquidImpactFlexibility.Soft -> impactSoft
        LiquidImpactFlexibility.Solid -> impactMedium
        LiquidImpactFlexibility.Rigid -> impactRigid
    }
}

@Composable
internal actual fun rememberPlatformHapticsEngine(): LiquidPlatformHapticsEngine =
    remember { IosLiquidPlatformHapticsEngine() }
