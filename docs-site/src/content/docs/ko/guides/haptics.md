---
title: 네이티브 햅틱 시스템
description: SwiftUI 17+ SensoryFeedback에 맞춘 iOS UIKit Taptic Engine 및 권한 불필요 Android 햅틱 드라이버.
---

Opalus UI Compose는 `LiquidTheme`에 네이티브 크로스플랫폼 햅틱 시스템을 기본 내장합니다(기본값 `hapticsPolicy = LiquidHapticsPolicy.AppleNative`). 기존 컴포넌트 생성자 시그니처를 변경하지 않고 모든 `Liquid*` 컨트롤이 `LocalLiquidHapticsController`를 통해 햅틱 이벤트를 전달합니다.

## 프리셋 및 해석 우선순위

- **`AppleNative`(기본값)**: iOS UIKit / SwiftUI Taptic Engine 관례를 따릅니다. `Toggle`, `Slider`, `Stepper`, `Picker`, `Menu`, `ContextMenu`, `TabBar`, `Toast`, `PullToRefresh`, `SwipeActions`, `SheetDismiss`, `DestructiveButton`이 진동하며 일반 `Button`, `IconButton`, `Popover`, `ListRow`, `SearchBar`는 무음입니다.
- **`Expressive`**: 일반 버튼, 아이콘 버튼, 목록 행, 팝오버, 대화상자 동작 및 검색 창에도 부드러운/선택 햅틱을 추가합니다.
- **`Disabled`**: 모든 플랫폼 햅틱 출력을 비활성화합니다.

우선순위:

```text
1. enabled == false 또는 preset == Disabled  -> null(무음)
2. policy.resolver?.invoke(event)            -> 동적 커스텀 파형(None은 강제 무음)
3. policy.overrides[event.source]            -> 소스별 재정의(None은 강제 무음)
4. 프리셋 기본값(AppleNative / Expressive)
```

## SwiftUI 17+ `LiquidHapticEffect` 세밀도

- **12개 시맨틱 객체**: `None`, `Selection`, `Success`, `Warning`, `Error`, `Increase`, `Decrease`, `Start`, `Stop`, `Alignment`, `LevelChange`, `PathComplete`.
- **무게(Weight) 기반 충돌**: `LiquidHapticEffect.impact(weight: LiquidImpactWeight, intensity: Float = 1f)` — `Light`, `Medium`, `Heavy`(`0f..1f`).
- **탄성(Flexibility) 기반 충돌**: `LiquidHapticEffect.impact(flexibility: LiquidImpactFlexibility, intensity: Float = 1f)` — `Soft`, `Solid`, `Rigid`(`0f..1f`).

## 전체 30개 `LiquidHapticSource` 매트릭스

소스 | `AppleNative` 기본값 | `Expressive` 기본값
---|---|---
`Toggle` | `Impact(Light, 0.75f)` | 동일
`SliderStep` | `Selection` | 동일
`SliderBoundary` | `Impact(Rigid, 0.70f)` | 동일
`StepperStep` | `Increase` / `Decrease` | 동일
`StepperBoundary` | `Warning` | 동일
`PickerWheel` | `Selection` | 동일
`DatePicker` | `Selection` | 동일
`ColorPicker` | `Selection` | 동일
`SegmentedControl` | `Selection` | 동일
`TabBarCross` | `Selection` | 동일
`TabBarCommit` | `Impact(Light, 0.60f)` | 동일
`DisclosureGroup` | `Selection` | 동일
`Chip` | `Selection` | 동일
`PageControl` | `Selection` | 동일
`ContextMenu` | `Impact(Medium, 0.90f)` | 동일
`MenuTrigger` | `Impact(Medium, 0.80f)` | 동일
`MenuItem` | `Warning`(위험) / `Selection` | 동일
`PullToRefreshThreshold` | `Impact(Light, 0.85f)` | 동일
`SwipeActionThreshold` | `Impact(Light, 0.75f)` | 동일
`SwipeActionInvoke` | `Warning`(위험) / `Impact(Medium, 0.75f)` | 동일
`Toast` | `Success` / `Warning` / `Error` | 동일
`SheetDismiss` | `Impact(Light, 0.60f)` | 동일
`DestructiveButton` | `Warning` | 동일
`DialogAction` | `Warning`(위험) / 무음 | `Warning` / `Impact(Soft, 0.55f)`
`ListRow` | `Warning`(위험) / 무음 | `Warning` / `Selection`
`Button` | 무음 | `Impact(Soft, 0.55f)`
`IconButton` | 무음 | `Impact(Soft, 0.55f)`
`Popover` | 무음 | `Impact(Soft, 0.55f)`
`SearchBar` | 무음 | `Selection`
`Custom` | `LiquidHapticEffect.fromLegacy(feedback)` | 동일

## 3단계 커스터마이징

### 1. 전역 테마 정책(`LiquidTheme`)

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

### 2. 하위 트리 재정의

```kotlin
ProvideLiquidHaptics(policy = LiquidHapticsPolicy.Expressive) {
    ControlPanel()
}

LiquidHapticsDisabled {
    SilentPreview()
}
```

### 3. 개별 컴포넌트 Modifier(`Modifier.liquidSensoryFeedback`)

SwiftUI의 3가지 `.sensoryFeedback` 오버로드를 모두 지원하며 초기 컴포지션 시에는 실행되지 않습니다.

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

## 네이티브 플랫폼 드라이버(`LiquidPlatformHapticsEngine`)

플랫폼 | 구현 | 주요 기능
---|---|---
iOS (`iosMain`) | UIKit Taptic Engine | `UISelectionFeedbackGenerator`, 5종 `UIImpactFeedbackGenerator`, `UINotificationFeedbackGenerator` 캐시 재사용. `impactOccurredWithIntensity(0..1)` 및 누름 시 `prepare()` 지원.
Android (`androidMain`) | `View.performHapticFeedback` | `VIBRATE` 권한 불필요. API 34+(`TOGGLE_ON/OFF`, `SEGMENT_TICK`, `SEGMENT_FREQUENT_TICK`), API 30+(`CONFIRM`, `REJECT`, `GESTURE_START`/`END`), API 24–29 폴백 지원.
Desktop / Web (`nonMobileMain`) | No-op 엔진 | JVM / JS / Wasm용 오버헤드 없는 안전한 빈 구현.
