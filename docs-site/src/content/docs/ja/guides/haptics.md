---
title: ネイティブ触覚システム
description: SwiftUI 17+ SensoryFeedback 準拠の iOS UIKit Taptic Engine & 権限不要 Android 触覚ドライバ。
---

Opalus UI Compose は `LiquidTheme` にネイティブ触覚システムを標準内蔵しています（既定 `hapticsPolicy = LiquidHapticsPolicy.AppleNative`）。既存のコンポーネントシグネチャを変更せず、すべての `Liquid*` コントロールが `LocalLiquidHapticsController` 経由で触覚を発火します。

## プリセットと解決優先順位

- **`AppleNative`（既定）**: iOS UIKit / SwiftUI Taptic Engine の慣習に準拠。`Toggle`・`Slider`・`Stepper`・`Picker`・`Menu`・`ContextMenu`・`TabBar`・`Toast`・`PullToRefresh`・`SwipeActions`・`SheetDismiss`・`DestructiveButton` が振動し、通常の `Button`・`IconButton`・`Popover`・`ListRow`・`SearchBar` は無音です。
- **`Expressive`**: 通常ボタン・アイコンボタン・リスト行・ポップオーバー・ダイアログ・検索バーにも柔らかな触覚を追加します。
- **`Disabled`**: すべての触覚出力を無効化します。

優先順位：

```text
1. enabled == false または preset == Disabled  -> null（無音）
2. policy.resolver?.invoke(event)              -> 動的カスタム波形（None で強制無音）
3. policy.overrides[event.source]              -> ソース別上書き（None で強制無音）
4. プリセット既定値（AppleNative / Expressive）
```

## SwiftUI 17+ `LiquidHapticEffect` の粒度

- **12 種のセマンティック波形**: `None`・`Selection`・`Success`・`Warning`・`Error`・`Increase`・`Decrease`・`Start`・`Stop`・`Alignment`・`LevelChange`・`PathComplete`。
- **質量（Weight）指定**: `LiquidHapticEffect.impact(weight: LiquidImpactWeight, intensity: Float = 1f)` — `Light`・`Medium`・`Heavy`（`0f..1f`）。
- **弾性（Flexibility）指定**: `LiquidHapticEffect.impact(flexibility: LiquidImpactFlexibility, intensity: Float = 1f)` — `Soft`・`Solid`・`Rigid`（`0f..1f`）。

## 全 30 種 `LiquidHapticSource` マトリクス

ソース | `AppleNative` 既定 | `Expressive` 既定
---|---|---
`Toggle` | `Impact(Light, 0.75f)` | 同左
`SliderStep` | `Selection` | 同左
`SliderBoundary` | `Impact(Rigid, 0.70f)` | 同左
`StepperStep` | `Increase` / `Decrease` | 同左
`StepperBoundary` | `Warning` | 同左
`PickerWheel` | `Selection` | 同左
`DatePicker` | `Selection` | 同左
`ColorPicker` | `Selection` | 同左
`SegmentedControl` | `Selection` | 同左
`TabBarCross` | `Selection` | 同左
`TabBarCommit` | `Impact(Light, 0.60f)` | 同左
`DisclosureGroup` | `Selection` | 同左
`Chip` | `Selection` | 同左
`PageControl` | `Selection` | 同左
`ContextMenu` | `Impact(Medium, 0.90f)` | 同左
`MenuTrigger` | `Impact(Medium, 0.80f)` | 同左
`MenuItem` | `Warning`（危険）/ `Selection` | 同左
`PullToRefreshThreshold` | `Impact(Light, 0.85f)` | 同左
`SwipeActionThreshold` | `Impact(Light, 0.75f)` | 同左
`SwipeActionInvoke` | `Warning`（危険）/ `Impact(Medium, 0.75f)` | 同左
`Toast` | `Success` / `Warning` / `Error` | 同左
`SheetDismiss` | `Impact(Light, 0.60f)` | 同左
`DestructiveButton` | `Warning` | 同左
`DialogAction` | `Warning`（危険）/ 無音 | `Warning` / `Impact(Soft, 0.55f)`
`ListRow` | `Warning`（危険）/ 無音 | `Warning` / `Selection`
`Button` | 無音 | `Impact(Soft, 0.55f)`
`IconButton` | 無音 | `Impact(Soft, 0.55f)`
`Popover` | 無音 | `Impact(Soft, 0.55f)`
`SearchBar` | 無音 | `Selection`
`Custom` | `LiquidHapticEffect.fromLegacy(feedback)` | 同左

## 3 つのカスタマイズ層

### 1. グローバルテーマ設定（`LiquidTheme`）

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
            } else null
        }
    )

LiquidTheme(hapticsPolicy = customPolicy) {
    AppContent()
}
```

### 2. サブツリー単位の上書き

```kotlin
ProvideLiquidHaptics(policy = LiquidHapticsPolicy.Expressive) {
    ControlPanel()
}

LiquidHapticsDisabled {
    SilentPreview()
}
```

### 3. コンポーネント単体 Modifier（`Modifier.liquidSensoryFeedback`）

SwiftUI の 3 つの `.sensoryFeedback` オーバーロードに対応し、初回コンポジション時には発火しません。

```kotlin
LiquidButton(onClick = { count++ }) { Text("Tap ($count)") }
    .liquidSensoryFeedback(
        effect = LiquidHapticEffect.impact(LiquidImpactWeight.Light, 0.7f),
        trigger = count
    )

LiquidToggle(checked = enabled, onCheckedChange = { enabled = it })
    .liquidSensoryFeedback(
        effect = LiquidHapticEffect.Success,
        trigger = enabled,
        condition = { _, new -> new }
    )

LiquidButton(onClick = { count++ }) { Text("Count: $count") }
    .liquidSensoryFeedback(trigger = count) { old, new ->
        when {
            new > old -> LiquidHapticEffect.impact(LiquidImpactWeight.Heavy, 0.85f)
            new < old -> LiquidHapticEffect.Decrease
            else -> null
        }
    }
```

## プラットフォームドライバ（`LiquidPlatformHapticsEngine`）

プラットフォーム | 実装 | 主な特徴
---|---|---
iOS (`iosMain`) | UIKit Taptic Engine | `UISelectionFeedbackGenerator`、5 種の `UIImpactFeedbackGenerator`、`UINotificationFeedbackGenerator` をキャッシュ再利用。`impactOccurredWithIntensity(0..1)` と押下時の `prepare()` に対応。
Android (`androidMain`) | `View.performHapticFeedback` | `VIBRATE` 権限不要。API 34+（`TOGGLE_ON/OFF`・`SEGMENT_TICK`・`SEGMENT_FREQUENT_TICK`）、API 30+（`CONFIRM`・`REJECT`・`GESTURE_START`/`END`）、API 24–29 フォールバックに対応。
Desktop / Web (`nonMobileMain`) | No-op エンジン | JVM / JS / Wasm 向けの安全な無操作実装。
