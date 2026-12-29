package io.github.opalusui.opalus.ui.liquid.foundation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed

/**
 * Physical mass of a colliding UI element, aligned with SwiftUI `SensoryFeedback.Weight`.
 */
enum class LiquidImpactWeight {
    Light,
    Medium,
    Heavy
}

/**
 * Material elasticity of interacting UI elements, aligned with SwiftUI `SensoryFeedback.Flexibility`.
 */
enum class LiquidImpactFlexibility {
    Soft,
    Solid,
    Rigid
}

/**
 * Fine-grained haptic / sensory feedback effects aligned with SwiftUI `SensoryFeedback` (iOS 17+).
 */
@Immutable
sealed interface LiquidHapticEffect {
    data object None : LiquidHapticEffect
    data object Selection : LiquidHapticEffect
    data object Success : LiquidHapticEffect
    data object Warning : LiquidHapticEffect
    data object Error : LiquidHapticEffect
    data object Increase : LiquidHapticEffect
    data object Decrease : LiquidHapticEffect
    data object Start : LiquidHapticEffect
    data object Stop : LiquidHapticEffect
    data object Alignment : LiquidHapticEffect
    data object LevelChange : LiquidHapticEffect
    data object PathComplete : LiquidHapticEffect

    data class ImpactWeight(
        val weight: LiquidImpactWeight = LiquidImpactWeight.Medium,
        val intensity: Float = 1f
    ) : LiquidHapticEffect

    data class ImpactFlexibility(
        val flexibility: LiquidImpactFlexibility = LiquidImpactFlexibility.Solid,
        val intensity: Float = 1f
    ) : LiquidHapticEffect

    companion object {
        val Impact: LiquidHapticEffect = ImpactWeight(LiquidImpactWeight.Medium, 1f)

        fun impact(
            weight: LiquidImpactWeight = LiquidImpactWeight.Medium,
            intensity: Float = 1f
        ): LiquidHapticEffect = ImpactWeight(weight, intensity.coerceIn(0f, 1f))

        fun impact(
            flexibility: LiquidImpactFlexibility,
            intensity: Float = 1f
        ): LiquidHapticEffect = ImpactFlexibility(flexibility, intensity.coerceIn(0f, 1f))

        fun fromLegacy(feedback: LiquidSensoryFeedback): LiquidHapticEffect = when (feedback) {
            LiquidSensoryFeedback.Selection -> Selection
            LiquidSensoryFeedback.Impact -> Impact
            LiquidSensoryFeedback.Increase -> Increase
            LiquidSensoryFeedback.Decrease -> Decrease
            LiquidSensoryFeedback.Success -> Success
            LiquidSensoryFeedback.Warning -> Warning
            LiquidSensoryFeedback.Error -> Error
        }
    }
}

/**
 * Semantic component interaction sources so consumers can override or disable haptics per control type.
 */
enum class LiquidHapticSource {
    Button,
    DestructiveButton,
    IconButton,
    Toggle,
    SliderStep,
    SliderBoundary,
    StepperStep,
    StepperBoundary,
    PickerWheel,
    DatePicker,
    ColorPicker,
    SegmentedControl,
    TabBarCross,
    TabBarCommit,
    MenuTrigger,
    MenuItem,
    ContextMenu,
    Popover,
    ListRow,
    DisclosureGroup,
    SwipeActionThreshold,
    SwipeActionInvoke,
    PullToRefreshThreshold,
    Toast,
    SheetDismiss,
    DialogAction,
    SearchBar,
    Chip,
    PageControl,
    Custom
}

/**
 * Describes a single component haptic event for policy resolution.
 */
@Immutable
data class LiquidHapticEvent(
    val source: LiquidHapticSource,
    val feedback: LiquidSensoryFeedback,
    val toggleState: Boolean? = null
)

/**
 * Built-in haptic policy presets.
 */
enum class LiquidHapticsPreset {
    /** Matches native iOS UIKit/SwiftUI Taptic Engine conventions. */
    AppleNative,

    /** Adds soft/selection feedback to standard buttons, list rows, popovers, and search bars. */
    Expressive,

    /** Disables all platform haptic output. */
    Disabled
}

/**
 * Declarative policy controlling how [LiquidHapticSource] interactions map to [LiquidHapticEffect].
 * Precedence: [resolver] -> [overrides] -> [preset] defaults.
 */
@Immutable
data class LiquidHapticsPolicy(
    val enabled: Boolean = true,
    val preset: LiquidHapticsPreset = LiquidHapticsPreset.AppleNative,
    val overrides: Map<LiquidHapticSource, LiquidHapticEffect> = emptyMap(),
    val resolver: ((LiquidHapticEvent) -> LiquidHapticEffect?)? = null
) {
    fun withOverrides(vararg pairs: Pair<LiquidHapticSource, LiquidHapticEffect>): LiquidHapticsPolicy =
        copy(overrides = overrides + pairs.toMap())

    fun disable(vararg sources: LiquidHapticSource): LiquidHapticsPolicy =
        copy(overrides = overrides + sources.associateWith { LiquidHapticEffect.None })

    fun resolve(event: LiquidHapticEvent): LiquidHapticEffect? {
        if (!enabled || preset == LiquidHapticsPreset.Disabled) return null
        resolver?.invoke(event)?.let { custom ->
            return if (custom === LiquidHapticEffect.None) null else custom
        }
        overrides[event.source]?.let { overridden ->
            return if (overridden === LiquidHapticEffect.None) null else overridden
        }
        return resolvePresetDefault(preset, event)
    }

    private fun resolvePresetDefault(
        preset: LiquidHapticsPreset,
        event: LiquidHapticEvent
    ): LiquidHapticEffect? {
        val appleNative: LiquidHapticEffect? = when (event.source) {
            LiquidHapticSource.Toggle -> LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Light, 0.75f)
            LiquidHapticSource.SliderStep -> LiquidHapticEffect.Selection
            LiquidHapticSource.SliderBoundary -> LiquidHapticEffect.ImpactFlexibility(LiquidImpactFlexibility.Rigid, 0.70f)
            LiquidHapticSource.StepperStep -> if (event.feedback == LiquidSensoryFeedback.Decrease) {
                LiquidHapticEffect.Decrease
            } else {
                LiquidHapticEffect.Increase
            }
            LiquidHapticSource.StepperBoundary -> LiquidHapticEffect.Warning
            LiquidHapticSource.PickerWheel,
            LiquidHapticSource.DatePicker,
            LiquidHapticSource.ColorPicker,
            LiquidHapticSource.SegmentedControl,
            LiquidHapticSource.TabBarCross,
            LiquidHapticSource.DisclosureGroup,
            LiquidHapticSource.Chip,
            LiquidHapticSource.PageControl -> LiquidHapticEffect.Selection
            LiquidHapticSource.TabBarCommit -> LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Light, 0.60f)
            LiquidHapticSource.ContextMenu -> LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Medium, 0.90f)
            LiquidHapticSource.MenuTrigger -> LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Medium, 0.80f)
            LiquidHapticSource.MenuItem -> if (event.feedback == LiquidSensoryFeedback.Warning) {
                LiquidHapticEffect.Warning
            } else {
                LiquidHapticEffect.Selection
            }
            LiquidHapticSource.PullToRefreshThreshold -> LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Light, 0.85f)
            LiquidHapticSource.SwipeActionThreshold -> LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Light, 0.75f)
            LiquidHapticSource.SwipeActionInvoke -> if (event.feedback == LiquidSensoryFeedback.Warning) {
                LiquidHapticEffect.Warning
            } else {
                LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Medium, 0.75f)
            }
            LiquidHapticSource.Toast -> when (event.feedback) {
                LiquidSensoryFeedback.Success -> LiquidHapticEffect.Success
                LiquidSensoryFeedback.Warning -> LiquidHapticEffect.Warning
                LiquidSensoryFeedback.Error -> LiquidHapticEffect.Error
                else -> null
            }
            LiquidHapticSource.SheetDismiss -> LiquidHapticEffect.ImpactWeight(LiquidImpactWeight.Light, 0.60f)
            LiquidHapticSource.DestructiveButton -> LiquidHapticEffect.Warning
            LiquidHapticSource.DialogAction -> if (event.feedback == LiquidSensoryFeedback.Warning) {
                LiquidHapticEffect.Warning
            } else {
                null
            }
            LiquidHapticSource.ListRow -> if (event.feedback == LiquidSensoryFeedback.Warning) {
                LiquidHapticEffect.Warning
            } else {
                null
            }
            LiquidHapticSource.Button,
            LiquidHapticSource.IconButton,
            LiquidHapticSource.Popover,
            LiquidHapticSource.SearchBar -> null
            LiquidHapticSource.Custom -> LiquidHapticEffect.fromLegacy(event.feedback)
        }
        if (preset == LiquidHapticsPreset.AppleNative) return appleNative
        return when (event.source) {
            LiquidHapticSource.Button,
            LiquidHapticSource.IconButton -> LiquidHapticEffect.ImpactFlexibility(LiquidImpactFlexibility.Soft, 0.55f)
            LiquidHapticSource.Popover,
            LiquidHapticSource.DialogAction -> if (event.feedback == LiquidSensoryFeedback.Warning) {
                LiquidHapticEffect.Warning
            } else {
                LiquidHapticEffect.ImpactFlexibility(LiquidImpactFlexibility.Soft, 0.55f)
            }
            LiquidHapticSource.ListRow,
            LiquidHapticSource.SearchBar -> if (event.feedback == LiquidSensoryFeedback.Warning) {
                LiquidHapticEffect.Warning
            } else {
                LiquidHapticEffect.Selection
            }
            else -> appleNative
        }
    }

    companion object {
        val AppleNative = LiquidHapticsPolicy(enabled = true, preset = LiquidHapticsPreset.AppleNative)
        val Expressive = LiquidHapticsPolicy(enabled = true, preset = LiquidHapticsPreset.Expressive)
        val Disabled = LiquidHapticsPolicy(enabled = false, preset = LiquidHapticsPreset.Disabled)
    }
}

/**
 * Low-level platform haptic engine implemented natively for iOS (UIKit Taptic Engine),
 * Android (`View.performHapticFeedback`), and no-op on Desktop/Web.
 */
interface LiquidPlatformHapticsEngine {
    fun prepare(effect: LiquidHapticEffect)
    fun perform(effect: LiquidHapticEffect, toggleState: Boolean? = null)
}

internal object NoOpLiquidPlatformHapticsEngine : LiquidPlatformHapticsEngine {
    override fun prepare(effect: LiquidHapticEffect) = Unit
    override fun perform(effect: LiquidHapticEffect, toggleState: Boolean?) = Unit
}

@Composable
internal expect fun rememberPlatformHapticsEngine(): LiquidPlatformHapticsEngine

/**
 * Coordinates policy resolution, native platform haptic execution, and legacy callback bridging.
 */
@Stable
class LiquidHapticsController(
    val policy: LiquidHapticsPolicy,
    private val engine: LiquidPlatformHapticsEngine,
    private val onLegacyFeedback: (LiquidSensoryFeedback) -> Unit = {}
) {
    fun prepare(
        source: LiquidHapticSource,
        feedback: LiquidSensoryFeedback = LiquidSensoryFeedback.Selection
    ) {
        val effect = policy.resolve(LiquidHapticEvent(source, feedback)) ?: return
        engine.prepare(effect)
    }

    fun perform(
        source: LiquidHapticSource,
        feedback: LiquidSensoryFeedback,
        toggleState: Boolean? = null
    ) {
        onLegacyFeedback(feedback)
        val effect = policy.resolve(LiquidHapticEvent(source, feedback, toggleState)) ?: return
        engine.perform(effect, toggleState)
    }

    fun performDirect(
        effect: LiquidHapticEffect,
        legacyFeedback: LiquidSensoryFeedback? = null
    ) {
        if (legacyFeedback != null) {
            onLegacyFeedback(legacyFeedback)
        }
        if (!policy.enabled || policy.preset == LiquidHapticsPreset.Disabled || effect === LiquidHapticEffect.None) {
            return
        }
        engine.perform(effect, null)
    }
}

val LocalLiquidHapticsPolicy = staticCompositionLocalOf { LiquidHapticsPolicy.AppleNative }

val LocalLiquidHapticsController = staticCompositionLocalOf {
    LiquidHapticsController(
        policy = LiquidHapticsPolicy.Disabled,
        engine = NoOpLiquidPlatformHapticsEngine
    )
}

/**
 * Overrides the [LiquidHapticsPolicy] for the enclosed subtree while reusing the platform engine
 * and preserving the legacy sensory feedback observer.
 */
@Composable
fun ProvideLiquidHaptics(
    policy: LiquidHapticsPolicy,
    content: @Composable () -> Unit
) {
    val engine = rememberPlatformHapticsEngine()
    val rawObserver = LocalRawSensoryFeedbackObserver.current
    val controller = remember(policy, engine, rawObserver) {
        LiquidHapticsController(policy, engine, rawObserver)
    }
    val bridged: (LiquidSensoryFeedback) -> Unit = remember(controller) {
        { feedback -> controller.perform(LiquidHapticSource.Custom, feedback) }
    }
    CompositionLocalProvider(
        LocalLiquidHapticsPolicy provides policy,
        LocalLiquidHapticsController provides controller,
        LocalLiquidSensoryFeedback provides bridged,
        content = content
    )
}

/**
 * Convenience helper to disable all platform haptic output inside a subtree.
 */
@Composable
fun LiquidHapticsDisabled(content: @Composable () -> Unit) {
    ProvideLiquidHaptics(LiquidHapticsPolicy.Disabled, content)
}

private class PreviousTriggerHolder<T>(var value: T)

/**
 * Triggers a fixed [effect] whenever [trigger] changes after initial composition.
 * Mirrors SwiftUI `.sensoryFeedback(_:trigger:)`.
 */
fun <T> Modifier.liquidSensoryFeedback(
    effect: LiquidHapticEffect,
    trigger: T
): Modifier = liquidSensoryFeedback(trigger = trigger) { _, _ -> effect }

/**
 * Triggers a fixed [effect] whenever [trigger] changes and [condition] returns `true`.
 * Mirrors SwiftUI `.sensoryFeedback(_:trigger:condition:)`.
 */
fun <T> Modifier.liquidSensoryFeedback(
    effect: LiquidHapticEffect,
    trigger: T,
    condition: (oldValue: T, newValue: T) -> Boolean
): Modifier = liquidSensoryFeedback(trigger = trigger) { oldValue, newValue ->
    if (condition(oldValue, newValue)) effect else null
}

/**
 * Dynamically selects a [LiquidHapticEffect] (or `null` for silence) whenever [trigger] changes.
 * Mirrors SwiftUI `.sensoryFeedback(trigger:_:)`.
 */
fun <T> Modifier.liquidSensoryFeedback(
    trigger: T,
    feedback: (oldValue: T, newValue: T) -> LiquidHapticEffect?
): Modifier = composed {
    val controller = LocalLiquidHapticsController.current
    val previousHolder = remember { PreviousTriggerHolder(trigger) }
    val currentFeedback by rememberUpdatedState(feedback)
    LaunchedEffect(trigger) {
        val oldValue = previousHolder.value
        if (oldValue != trigger) {
            previousHolder.value = trigger
            val effect = currentFeedback(oldValue, trigger)
            if (effect != null && effect !== LiquidHapticEffect.None) {
                controller.performDirect(effect)
            }
        }
    }
    this
}
