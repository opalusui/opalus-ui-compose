---
title: 原生触觉马达系统
description: 内置 iOS UIKit Taptic Engine 与免权限 Android 触感驱动，对齐 SwiftUI 17+ SensoryFeedback 粒度。
---

Opalus UI Compose 在 `LiquidTheme` 中内置了原生跨平台触觉马达系统（默认 `hapticsPolicy = LiquidHapticsPolicy.AppleNative`）。全部交互式 `Liquid*` 控件均通过 `LocalLiquidHapticsController` 路由触觉事件，**不改动任何现有组件构造函数签名**。

## 预设与解析优先级

`LiquidHapticsPolicy` 提供三档内置预设：

- **`AppleNative`（默认）**：对齐 iOS 原生 UIKit / SwiftUI Taptic Engine 规范。`Toggle`、`Slider`、`Stepper`、`Picker`、`Menu`、`ContextMenu`、`TabBar`、`Toast`、`PullToRefresh`、`SwipeActions`、`SheetDismiss` 与 `DestructiveButton` 会触发震动；普通 `Button`、`IconButton`、`Popover`、`ListRow`、`SearchBar` 保持静默。
- **`Expressive`**：为普通按钮、图标按钮、列表行、弹出面板、弹窗操作与搜索栏追加轻柔/选择触感。
- **`Disabled`**：关闭全部平台马达输出。

解析优先级从高到低依次为：

```text
1. enabled == false 或 preset == Disabled  -> null（静默）
2. policy.resolver?.invoke(event)          -> 自定义波形（返回 None 强制静默）
3. policy.overrides[event.source]          -> 按来源覆写（None 强制静默）
4. 预设默认表（AppleNative / Expressive）
```

## SwiftUI 17+ `LiquidHapticEffect` 精细粒度

`LiquidHapticEffect` 1:1 对齐 SwiftUI `SensoryFeedback`：

- **12 种语义波形**：`None`、`Selection`、`Success`、`Warning`、`Error`、`Increase`、`Decrease`、`Start`、`Stop`、`Alignment`、`LevelChange`、`PathComplete`。
- **按质量（Weight）碰撞**：`LiquidHapticEffect.impact(weight: LiquidImpactWeight, intensity: Float = 1f)` — `Light`、`Medium`、`Heavy`（`intensity` 自动钳制到 `0f..1f`）。
- **按弹性（Flexibility）碰撞**：`LiquidHapticEffect.impact(flexibility: LiquidImpactFlexibility, intensity: Float = 1f)` — `Soft`、`Solid`、`Rigid`（`intensity` 自动钳制到 `0f..1f`）。

## 完整 `LiquidHapticSource` 映射表（全部 30 项）

组件来源 (`LiquidHapticSource`) | `AppleNative` 默认波形 | `Expressive` 默认波形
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
`MenuItem` | `Warning`（危险项）/ `Selection` | 同左
`PullToRefreshThreshold` | `Impact(Light, 0.85f)` | 同左
`SwipeActionThreshold` | `Impact(Light, 0.75f)` | 同左
`SwipeActionInvoke` | `Warning`（危险项）/ `Impact(Medium, 0.75f)` | 同左
`Toast` | 按语义：`Success` / `Warning` / `Error` | 同左
`SheetDismiss` | `Impact(Light, 0.60f)` | 同左
`DestructiveButton` | `Warning` | 同左
`DialogAction` | `Warning`（危险项）/ 静默 | `Warning` / `Impact(Soft, 0.55f)`
`ListRow` | `Warning`（危险项）/ 静默 | `Warning` / `Selection`
`Button` | 静默 | `Impact(Soft, 0.55f)`
`IconButton` | 静默 | `Impact(Soft, 0.55f)`
`Popover` | 静默 | `Impact(Soft, 0.55f)`
`SearchBar` | 静默 | `Selection`
`Custom` | `LiquidHapticEffect.fromLegacy(feedback)` | 同左

## 三层自定义方式

### 1. 全局主题策略（`LiquidTheme`）

按组件来源批量覆写、禁用，或挂载最高优先级的动态 `resolver`：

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
                null // 回退至 overrides -> 预设默认
            }
        }
    )

LiquidTheme(hapticsPolicy = customPolicy) {
    AppContent()
}
```

### 2. 子树局部覆写（`ProvideLiquidHaptics` / `LiquidHapticsDisabled`）

只对某个页面或局部区域切换预设或静音：

```kotlin
ProvideLiquidHaptics(policy = LiquidHapticsPolicy.Expressive) {
    ControlPanel()
}

LiquidHapticsDisabled {
    SilentPreview()
}
```

### 3. 单组件修饰符（`Modifier.liquidSensoryFeedback`）

完整对齐 SwiftUI 三个 `.sensoryFeedback` 重载，且在首次组合时**不会**误触发：

```kotlin
// 重载 1：trigger 变化时触发固定波形
LiquidButton(onClick = { count++ }) { Text("Tap ($count)") }
    .liquidSensoryFeedback(
        effect = LiquidHapticEffect.impact(LiquidImpactWeight.Light, 0.7f),
        trigger = count
    )

// 重载 2：满足 condition 时才触发
LiquidToggle(checked = enabled, onCheckedChange = { enabled = it })
    .liquidSensoryFeedback(
        effect = LiquidHapticEffect.Success,
        trigger = enabled,
        condition = { _, new -> new }
    )

// 重载 3：根据新旧状态动态计算波形
LiquidButton(onClick = { count++ }) { Text("Count: $count") }
    .liquidSensoryFeedback(trigger = count) { old, new ->
        when {
            new > old -> LiquidHapticEffect.impact(LiquidImpactWeight.Heavy, 0.85f)
            new < old -> LiquidHapticEffect.Decrease
            else -> null
        }
    }
```

## 原生平台驱动（`LiquidPlatformHapticsEngine`）

平台 | 底层实现 | 关键能力
---|---|---
iOS (`iosMain`) | UIKit Taptic Engine | 缓存复用 `UISelectionFeedbackGenerator`、5 档 `UIImpactFeedbackGenerator`（`Light` / `Medium` / `Heavy` / `Rigid` / `Soft`）及 `UINotificationFeedbackGenerator`；支持 `impactOccurredWithIntensity(0..1)` 与按下瞬间 `prepare()` 预热降低延迟。
Android (`androidMain`) | `View.performHapticFeedback` | **免 `VIBRATE` 权限**。API 34+ 映射 `TOGGLE_ON/OFF`、`SEGMENT_TICK`、`SEGMENT_FREQUENT_TICK`；API 30+ 映射 `CONFIRM`、`REJECT`、`GESTURE_START`、`GESTURE_END`；API 24–29 自动回退至 `CLOCK_TICK`、`CONTEXT_CLICK`、`LONG_PRESS`。
Desktop / Web (`nonMobileMain`) | No-op 引擎 | JVM / JS / Wasm 零开销安全空实现。
