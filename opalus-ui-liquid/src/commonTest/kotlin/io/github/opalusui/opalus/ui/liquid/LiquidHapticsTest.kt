package io.github.opalusui.opalus.ui.liquid

import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticEffect
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticEvent
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticSource
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticsController
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticsPolicy
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidHapticsPreset
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidImpactFlexibility
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidImpactWeight
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidPlatformHapticsEngine
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidSensoryFeedback
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

private class RecordingHapticsEngine : LiquidPlatformHapticsEngine {
    val prepared = mutableListOf<LiquidHapticEffect>()
    val performed = mutableListOf<Pair<LiquidHapticEffect, Boolean?>>()

    override fun prepare(effect: LiquidHapticEffect) {
        prepared += effect
    }

    override fun perform(effect: LiquidHapticEffect, toggleState: Boolean?) {
        performed += effect to toggleState
    }
}

class LiquidHapticsTest {

    @Test
    fun appleNativePresetMatchesIosConventions() {
        val policy = LiquidHapticsPolicy.AppleNative

        assertEquals(
            LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Light, 0.75f),
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.Toggle, LiquidSensoryFeedback.Selection, toggleState = true))
        )
        assertEquals(
            LiquidHapticEffect.Selection,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.SliderStep, LiquidSensoryFeedback.Selection))
        )
        assertEquals(
            LiquidHapticEffect.ImpactFlexibility(LiquidImpactFlexibility.Rigid, 0.70f),
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.SliderBoundary, LiquidSensoryFeedback.Impact))
        )
        assertEquals(
            LiquidHapticEffect.Increase,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.StepperStep, LiquidSensoryFeedback.Increase))
        )
        assertEquals(
            LiquidHapticEffect.Decrease,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.StepperStep, LiquidSensoryFeedback.Decrease))
        )
        assertEquals(
            LiquidHapticEffect.Warning,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.StepperBoundary, LiquidSensoryFeedback.Warning))
        )
        assertEquals(
            LiquidHapticEffect.Selection,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.PickerWheel, LiquidSensoryFeedback.Selection))
        )
        assertEquals(
            LiquidHapticEffect.Selection,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.DatePicker, LiquidSensoryFeedback.Selection))
        )
        assertEquals(
            LiquidHapticEffect.Selection,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.SegmentedControl, LiquidSensoryFeedback.Selection))
        )
        assertEquals(
            LiquidHapticEffect.Selection,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.TabBarCross, LiquidSensoryFeedback.Selection))
        )
        assertEquals(
            LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Light, 0.60f),
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.TabBarCommit, LiquidSensoryFeedback.Impact))
        )
        assertEquals(
            LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Medium, 0.90f),
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.ContextMenu, LiquidSensoryFeedback.Impact))
        )
        assertEquals(
            LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Light, 0.85f),
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.PullToRefreshThreshold, LiquidSensoryFeedback.Impact))
        )
        assertEquals(
            LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Light, 0.75f),
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.SwipeActionThreshold, LiquidSensoryFeedback.Impact))
        )
        assertEquals(
            LiquidHapticEffect.Success,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.Toast, LiquidSensoryFeedback.Success))
        )
        assertEquals(
            LiquidHapticEffect.Warning,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.Toast, LiquidSensoryFeedback.Warning))
        )
        assertEquals(
            LiquidHapticEffect.Error,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.Toast, LiquidSensoryFeedback.Error))
        )
        assertNull(policy.resolve(LiquidHapticEvent(LiquidHapticSource.Toast, LiquidSensoryFeedback.Selection)))
        assertEquals(
            LiquidHapticEffect.Warning,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.DestructiveButton, LiquidSensoryFeedback.Warning))
        )

        // Standard chrome stays silent in AppleNative
        assertNull(policy.resolve(LiquidHapticEvent(LiquidHapticSource.Button, LiquidSensoryFeedback.Impact)))
        assertNull(policy.resolve(LiquidHapticEvent(LiquidHapticSource.IconButton, LiquidSensoryFeedback.Impact)))
        assertNull(policy.resolve(LiquidHapticEvent(LiquidHapticSource.ListRow, LiquidSensoryFeedback.Selection)))
        assertNull(policy.resolve(LiquidHapticEvent(LiquidHapticSource.SearchBar, LiquidSensoryFeedback.Selection)))
        assertNull(policy.resolve(LiquidHapticEvent(LiquidHapticSource.Popover, LiquidSensoryFeedback.Impact)))
        assertNull(policy.resolve(LiquidHapticEvent(LiquidHapticSource.DialogAction, LiquidSensoryFeedback.Selection)))
        assertEquals(
            LiquidHapticEffect.Warning,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.ListRow, LiquidSensoryFeedback.Warning))
        )
        assertEquals(
            LiquidHapticEffect.Warning,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.DialogAction, LiquidSensoryFeedback.Warning))
        )
    }

    @Test
    fun expressivePresetAddsSoftFeedbackToChrome() {
        val policy = LiquidHapticsPolicy.Expressive

        assertEquals(
            LiquidHapticEffect.ImpactFlexibility(LiquidImpactFlexibility.Soft, 0.55f),
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.Button, LiquidSensoryFeedback.Impact))
        )
        assertEquals(
            LiquidHapticEffect.ImpactFlexibility(LiquidImpactFlexibility.Soft, 0.55f),
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.IconButton, LiquidSensoryFeedback.Impact))
        )
        assertEquals(
            LiquidHapticEffect.ImpactFlexibility(LiquidImpactFlexibility.Soft, 0.55f),
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.Popover, LiquidSensoryFeedback.Impact))
        )
        assertEquals(
            LiquidHapticEffect.Selection,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.ListRow, LiquidSensoryFeedback.Selection))
        )
        assertEquals(
            LiquidHapticEffect.Selection,
            policy.resolve(LiquidHapticEvent(LiquidHapticSource.SearchBar, LiquidSensoryFeedback.Selection))
        )
    }

    @Test
    fun disabledPresetSilencesAllSources() {
        val policy = LiquidHapticsPolicy.Disabled
        LiquidHapticSource.entries.forEach { source ->
            assertNull(policy.resolve(LiquidHapticEvent(source, LiquidSensoryFeedback.Impact)))
            assertNull(policy.resolve(LiquidHapticEvent(source, LiquidSensoryFeedback.Warning)))
        }
    }

    @Test
    fun overrideAndResolverPrecedenceAndIntensityClamping() {
        val customEffect = LiquidHapticEffect.impact(LiquidImpactWeight.Heavy, intensity = 1.8f)
        assertEquals(LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Heavy, 1f), customEffect)

        val clampedLow = LiquidHapticEffect.impact(LiquidImpactFlexibility.Soft, intensity = -0.5f)
        assertEquals(LiquidHapticEffect.ImpactFlexibility(LiquidImpactFlexibility.Soft, 0f), clampedLow)

        val withOverride = LiquidHapticsPolicy.AppleNative
            .withOverrides(LiquidHapticSource.Button to customEffect)
            .disable(LiquidHapticSource.Toggle)

        assertEquals(customEffect, withOverride.resolve(LiquidHapticEvent(LiquidHapticSource.Button, LiquidSensoryFeedback.Impact)))
        assertNull(withOverride.resolve(LiquidHapticEvent(LiquidHapticSource.Toggle, LiquidSensoryFeedback.Selection)))

        val resolverEffect = LiquidHapticEffect.PathComplete
        val withResolver = withOverride.copy(
            resolver = { event -> if (event.source == LiquidHapticSource.Button) resolverEffect else null }
        )
        // resolver takes precedence over overrides
        assertEquals(resolverEffect, withResolver.resolve(LiquidHapticEvent(LiquidHapticSource.Button, LiquidSensoryFeedback.Impact)))
        // falling back to overrides when resolver returns null
        assertNull(withResolver.resolve(LiquidHapticEvent(LiquidHapticSource.Toggle, LiquidSensoryFeedback.Selection)))
    }

    @Test
    fun controllerInvokesEngineAndLegacyHookWithoutDoubleFiring() {
        val engine = RecordingHapticsEngine()
        val legacyCalls = mutableListOf<LiquidSensoryFeedback>()
        val controller = LiquidHapticsController(
            policy = LiquidHapticsPolicy.AppleNative,
            engine = engine,
            onLegacyFeedback = { legacyCalls += it }
        )

        controller.prepare(LiquidHapticSource.Toggle, LiquidSensoryFeedback.Selection)
        controller.perform(LiquidHapticSource.Toggle, LiquidSensoryFeedback.Selection, toggleState = true)
        controller.perform(LiquidHapticSource.Button, LiquidSensoryFeedback.Impact)

        assertEquals<List<LiquidHapticEffect>>(
            listOf(LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Light, 0.75f)),
            engine.prepared
        )
        assertEquals<List<Pair<LiquidHapticEffect, Boolean?>>>(
            listOf(LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Light, 0.75f) to true),
            engine.performed
        )
        // Legacy callback receives both events; engine stays silent for Button under AppleNative
        assertEquals(
            listOf(LiquidSensoryFeedback.Selection, LiquidSensoryFeedback.Impact),
            legacyCalls
        )
    }

    @Test
    fun controllerDirectRespectsDisabledPolicy() {
        val engine = RecordingHapticsEngine()
        val controller = LiquidHapticsController(
            policy = LiquidHapticsPolicy(enabled = false, preset = LiquidHapticsPreset.AppleNative),
            engine = engine
        )
        controller.performDirect(LiquidHapticEffect.Success)
        assertEquals(emptyList(), engine.performed)
    }
}
