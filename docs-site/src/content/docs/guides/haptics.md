---
title: Native Haptics System
description: Native iOS UIKit Taptic Engine & zero-permission Android haptics aligned with SwiftUI 17+ SensoryFeedback.
---

Opalus UI Compose ships a native cross-platform haptics system built directly into `LiquidTheme` (`hapticsPolicy = LiquidHapticsPolicy.AppleNative` by default). Every interactive `Liquid*` control routes tactile events through `LocalLiquidHapticsController` without breaking any existing component constructor signature.

## Presets & Resolution Precedence

`LiquidHapticsPolicy` supports three built-in presets:

- **`AppleNative` (Default)**: Matches native iOS UIKit / SwiftUI Taptic Engine conventions. `Toggle`, `Slider`, `Stepper`, `Picker`, `Menu`, `ContextMenu`, `TabBar`, `Toast`, `PullToRefresh`, `SwipeActions`, `SheetDismiss`, and `DestructiveButton` vibrate; standard `Button`, `IconButton`, `Popover`, `ListRow`, and `SearchBar` stay silent.
- **`Expressive`**: Adds soft/selection feedback to standard buttons, icon buttons, list rows, popovers, dialog actions, and search bars.
- **`Disabled`**: Silences all platform haptic output.

Resolution precedence runs strictly top-to-bottom:

```text
1. enabled == false or preset == Disabled  -> null (Silent)
2. policy.resolver?.invoke(event)          -> custom effect (None forces silence)
3. policy.overrides[event.source]          -> overridden effect (None forces silence)
4. preset defaults (AppleNative / Expressive)
```

## SwiftUI 17+ `LiquidHapticEffect` Granularity

`LiquidHapticEffect` mirrors SwiftUI's `SensoryFeedback` API:

- **12 semantic objects**: `None`, `Selection`, `Success`, `Warning`, `Error`, `Increase`, `Decrease`, `Start`, `Stop`, `Alignment`, `LevelChange`, `PathComplete`.
- **Weight-based physical impact**: `LiquidHapticEffect.impact(weight: LiquidImpactWeight, intensity: Float = 1f)` — `Light`, `Medium`, `Heavy` (`intensity` clamped to `0f..1f`).
- **Flexibility-based physical impact**: `LiquidHapticEffect.impact(flexibility: LiquidImpactFlexibility, intensity: Float = 1f)` — `Soft`, `Solid`, `Rigid` (`intensity` clamped to `0f..1f`).

## Complete `LiquidHapticSource` Matrix (30 Sources)

Source | `AppleNative` Default | `Expressive` Default
---|---|---
`Toggle` | `Impact(Light, 0.75f)` | Same
`SliderStep` | `Selection` | Same
`SliderBoundary` | `Impact(Rigid, 0.70f)` | Same
`StepperStep` | `Increase` / `Decrease` | Same
`StepperBoundary` | `Warning` | Same
`PickerWheel` | `Selection` | Same
`DatePicker` | `Selection` | Same
`ColorPicker` | `Selection` | Same
`SegmentedControl` | `Selection` | Same
`TabBarCross` | `Selection` | Same
`TabBarCommit` | `Impact(Light, 0.60f)` | Same
`DisclosureGroup` | `Selection` | Same
`Chip` | `Selection` | Same
`PageControl` | `Selection` | Same
`ContextMenu` | `Impact(Medium, 0.90f)` | Same
`MenuTrigger` | `Impact(Medium, 0.80f)` | Same
`MenuItem` | `Warning` (destructive) / `Selection` | Same
`PullToRefreshThreshold` | `Impact(Light, 0.85f)` | Same
`SwipeActionThreshold` | `Impact(Light, 0.75f)` | Same
`SwipeActionInvoke` | `Warning` (destructive) / `Impact(Medium, 0.75f)` | Same
`Toast` | `Success` / `Warning` / `Error` (by tone) | Same
`SheetDismiss` | `Impact(Light, 0.60f)` | Same
`DestructiveButton` | `Warning` | Same
`DialogAction` | `Warning` (destructive) / Silent | `Warning` / `Impact(Soft, 0.55f)`
`ListRow` | `Warning` (destructive) / Silent | `Warning` / `Selection`
`Button` | Silent | `Impact(Soft, 0.55f)`
`IconButton` | Silent | `Impact(Soft, 0.55f)`
`Popover` | Silent | `Impact(Soft, 0.55f)`
`SearchBar` | Silent | `Selection`
`Custom` | `LiquidHapticEffect.fromLegacy(feedback)` | Same

## Three Customization Layers

### 1. Global Theme Policy (`LiquidTheme`)

Override or disable specific component categories across the entire app, or attach a dynamic `resolver`:

```kotlin
val customPolicy = LiquidHapticsPolicy.AppleNative
    .withOverrides(
        LiquidHapticSource.Button to LiquidHapticEffect.impact(LiquidImpactFlexibility.Soft, 0.55f),
        LiquidHapticSource.Popover to LiquidHapticEffect.Selection
    )
    .disable(LiquidHapticSource.Toast)
    .copy(
        resolver = { event ->
            if (event.source == LiquidHapticSource.Toggle && event.toggleState == true) {
                LiquidHapticEffect.impact(LiquidImpactWeight.Medium, 0.85f)
            } else {
                null // fall back to overrides -> preset defaults
            }
        }
    )

LiquidTheme(hapticsPolicy = customPolicy) {
    AppContent()
}
```

### 2. Subtree Override (`ProvideLiquidHaptics` / `LiquidHapticsDisabled`)

Change or mute haptics for a specific screen or section without touching global theme tokens:

```kotlin
ProvideLiquidHaptics(policy = LiquidHapticsPolicy.Expressive) {
    ControlPanel()
}

LiquidHapticsDisabled {
    SilentPreview()
}
```

### 3. Per-Component Modifier (`Modifier.liquidSensoryFeedback`)

Matches all three SwiftUI `.sensoryFeedback` view modifier overloads. None of them fire on initial composition:

```kotlin
// Overload 1: fixed effect on trigger change
LiquidButton(onClick = { count++ }) { Text("Tap ($count)") }
    .liquidSensoryFeedback(
        effect = LiquidHapticEffect.impact(LiquidImpactWeight.Light, 0.7f),
        trigger = count
    )

// Overload 2: conditional effect
LiquidToggle(checked = enabled, onCheckedChange = { enabled = it })
    .liquidSensoryFeedback(
        effect = LiquidHapticEffect.Success,
        trigger = enabled,
        condition = { _, new -> new }
    )

// Overload 3: dynamic effect computed from state transition
LiquidButton(onClick = { count++ }) { Text("Count: $count") }
    .liquidSensoryFeedback(trigger = count) { old, new ->
        when {
            new > old -> LiquidHapticEffect.impact(LiquidImpactWeight.Heavy, 0.85f)
            new < old -> LiquidHapticEffect.Decrease
            else -> null
        }
    }
```

## Native Platform Drivers (`LiquidPlatformHapticsEngine`)

Platform | Implementation | Key Capabilities
---|---|---
iOS (`iosMain`) | UIKit Taptic Engine | Caches `UISelectionFeedbackGenerator`, 5 `UIImpactFeedbackGenerator` styles (`Light` / `Medium` / `Heavy` / `Rigid` / `Soft`), and `UINotificationFeedbackGenerator`; supports `impactOccurredWithIntensity(0..1)` and pointer-down `prepare()` warm-up for minimal latency.
Android (`androidMain`) | `View.performHapticFeedback` | Zero `VIBRATE` permission required. Maps API 34+ (`TOGGLE_ON/OFF`, `SEGMENT_TICK`, `SEGMENT_FREQUENT_TICK`), API 30+ (`CONFIRM`, `REJECT`, `GESTURE_START`, `GESTURE_END`), with API 24–29 fallbacks (`CLOCK_TICK`, `CONTEXT_CLICK`, `LONG_PRESS`).
Desktop / Web (`nonMobileMain`) | No-op Engine | Zero-overhead safe no-op implementation on JVM, JS, and Wasm.
