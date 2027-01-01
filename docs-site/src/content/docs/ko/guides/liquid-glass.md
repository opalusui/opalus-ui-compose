---
title: 리퀴드 글래스 시스템
description: 광학 렌더링 파이프라인, LiquidTheme, 재질 변형, 3단계 화질, 메타볼 융합 및 자동 셰이더 예열.
---

리퀴드 글래스 시스템은 `opalus-ui-liquid`의 모든 광학 표면, 버튼, 탐색 모음, 팝오버 및 액적 애니메이션을 구동합니다. 실시간 백드롭 샘플링, GPU SDF 굴절, 색수차 분산, 임계 감쇠 스프링 물리 및 제로 점유 자동 셰이더 예열을 통합합니다.

## 광학 렌더링 파이프라인

1. **실시간 백드롭 캡처(`LiquidBackdropBox` / `Modifier.layerBackdrop`)**: 배경이나 스크롤 콘텐츠를 공유 `Backdrop` 레이어에 기록하고 `LocalLiquidBackdrop`을 통해 하위 트리에 암묵적으로 제공합니다.
2. **3D 볼록 렌즈 굴절**: `refractionHeight`, `refractionAmount`, `depthEffect` 기반의 SDF 렌즈 굴절에 색수차 분산, 45° 대각선 스페큘러 베벨 및 상단 메니스커스 광택을 결합합니다.
3. **잔상 방지 컷아웃(`ClipOp.Difference`)**: [LiquidTabBar](../components/liquid-tab-bar/) 등에서 비활성 라벨을 차집합 클립으로 파내고 활성 액적 렌즈로 오프스크린 레이어를 확대해 회색 잔상을 제거합니다.
4. **메타볼 액적 융합**: [LiquidMetaballContainer](../components/liquid-metaball-container/), `Modifier.liquidMetaballHost`, `Modifier.liquidMetaball`이 순서 독립적 C∞ SDF 스무스 유니온, 팽창 방지 법선 게이팅, Union-Find 공간 클러스터링(`spacing`, `unionId`)을 수행합니다.

<div class="compose-demo" style="height: 300px"><iframe src="../../../compose/index.html?id=LiquidBackdropBox&amp;lang=ko" title="LiquidBackdropBox" loading="lazy"></iframe></div>

## `LiquidTheme` 루트 환경

앱 루트에 `LiquidTheme`을 배치하여 컬러 토큰, 접근성 플래그, 컨트롤 크기, 타이포그래피, 화질, 자동 예열 및 네이티브 햅틱을 한 번에 제공합니다.

매개변수 | 타입 | 기본값 | 설명
---|---|---|---
`isDark` | `Boolean` | `isSystemInDarkTheme()` | 라이트/다크 iOS 26/27 유리 광학 팔레트를 전환합니다.
`colorScheme` | `LiquidColorScheme` | `light()` / `dark()` | `accent`, `destructive`, `success`, `glassSurface`, `glassSolidFallback` 등 시맨틱 토큰.
`accessibility` | `LiquidAccessibility` | `LiquidAccessibility()` | `reduceTransparency`(불투명 폴백) 및 `increaseContrast`(고대비 테두리) 제어.
`controlSize` | `LiquidControlSize` | `Regular` | SwiftUI `.controlSize(_:)` 대응 `Mini`~`ExtraLarge`.
`fontFamily` | `FontFamily?` | `null` | 기본값은 내장 오픈소스 **Inter v4.1**(SIL OFL 1.1, `rememberLiquidAppleFontFamily()`).
`glassOpticsOverride` | `LiquidGlassOptics?` | `null` | 하위 트리 전체의 광학 옵션을 덮어씁니다.
`onSensoryFeedback` | `(LiquidSensoryFeedback) -> Unit` | `{}` | 네이티브 햅틱 엔진과 함께 호출되는 레거시 콜백.
`backdrop` | `Backdrop?` | `null` | 공유 `Backdrop`(일반적으로 `LiquidBackdropBox`가 자동 제공).
`renderQuality` | `LiquidRenderQuality` | 상속(`Liquid`) | `Liquid` / `Frosted` / `Solid` 화질 단계 선택.
`prewarmShaders` | `Boolean` | `true` | 프로세스당 1회 제로 점유 3단계 `LiquidGlassPrewarm` 자동 실행.
`hapticsPolicy` | `LiquidHapticsPolicy` | `AppleNative` | 네이티브 햅틱 정책. 자세한 내용은 [네이티브 햅틱 시스템](../haptics/).

```kotlin
LiquidTheme(
    isDark = isSystemInDarkTheme(),
    colorScheme = LiquidColorSchemeDefaults.dark(accent = Color(0xFF0A84FF)),
    accessibility = LiquidAccessibility(reduceTransparency = false, increaseContrast = false),
    controlSize = LiquidControlSize.Regular,
    renderQuality = LiquidRenderQuality.Liquid,
    prewarmShaders = true,
    hapticsPolicy = LiquidHapticsPolicy.AppleNative
) {
    LiquidBackdropBox(
        modifier = Modifier.fillMaxSize(),
        background = { MyWallpaper() }
    ) {
        AppContent()
    }
}
```

## 재질 변형 및 광학 프리셋

변형 | 팩토리 프리셋 | 용도
---|---|---
`Regular` | `LiquidGlassDefaults.regular()` | 컨트롤, 플로팅 바, 메뉴 및 팝오버용 표준 반투명 유리.
`Clear` | `LiquidGlassDefaults.clear(dimmingScrim)` | 사진/영상 위 고투명 유리; `dimmingScrim`으로 가독성 보강.
`Solid` | `LiquidGlassDefaults.solid()` | 100% 불투명 콘텐츠 계층 표면(iOS 26 HIG 리스트/폼 기본값).
`Identity` | `LiquidGlassDefaults.identity()` | 조건부 비활성화용 투명 패스스루.

`prominent(accentColor)` 및 `frosted()` 헬퍼도 제공되며, `reduceTransparency = true`일 때 자동으로 `solidFallbackColor`(또는 `colorScheme.glassSolidFallback`)로 전환됩니다.

## 3단계 렌더링 화질(`LiquidRenderQuality`)

화질 모드는 **광학 비용만** 조절하며 제스처, 스프링 물리, 레이아웃은 모든 단계에서 동일합니다.

단계 | `usesBackdrop` | 광학 동작
---|---|---
`Liquid` *(구 `Ultra`)* | `true` | 전체 굴절, 색수차 분산, 내부 그림자, 하이라이트 베벨, 메타볼 융합.
`Frosted` | `true` | 절반 해상도 블러(`8.dp..12.dp`). 굴절·색수차·융합 없이 부드러운 반투명 막 렌더링.
`Solid` | `false` | 100% 불투명 채우기, 백드롭 샘플링 및 유리 그림자 제거.

```kotlin
ProvideLiquidRenderQuality(LiquidRenderQuality.Frosted) {
    SettingsCard()
}
```

<div class="compose-demo" style="height: 280px"><iframe src="../../../compose/index.html?id=ProvideLiquidRenderQuality&amp;lang=ko" title="ProvideLiquidRenderQuality" loading="lazy"></iframe></div>

## 자동 셰이더 예열(`LiquidGlassPrewarm`)

`LiquidTheme(prewarmShaders = true)`는 프로세스당 1회 `LiquidGlassPrewarm`을 자동 실행합니다:

- **제로 레이아웃 점유**: 외부 `0×0`, 내부 `64dp × 48dp`(alpha `0.01f` / `0.95f`)로 화면에 영향을 주지 않고 GPU 파이프라인을 실제 컴파일.
- **3단계 분할 예열**: (1) `Solid` 경로/클립/그림자/텍스트, (2) `Regular`/`Popover` 블러·색수차, (3) `CurvedCapsule`/`InnerShadow` + `LiquidMetaballShader`.
- **자동 해제**: 모든 단계 완료 후 트리에서 자동 제거됩니다.

<div class="compose-demo" style="height: 280px"><iframe src="../../../compose/index.html?id=LiquidGlassPrewarm&amp;lang=ko" title="LiquidGlassPrewarm" loading="lazy"></iframe></div>

### 모범 사례 및 주의 사항

- **재귀 샘플링 금지**: 유리 표면 자체를 샘플링 대상 `Modifier.layerBackdrop(backdrop)` 안에 포함하지 마세요.
- **콘텐츠 계층은 `Solid`**: 스크롤 목록과 카드에는 불투명 `Solid`를 사용하고 탐색/플로팅 요소에만 `Regular` / `Clear`를 적용하세요.
- **연속 그림자 전환**: `LiquidPopover`와 `LiquidMenu`는 `CompositingStrategy.ModulateAlpha`로 애니메이션 중 사각형 그림자 잘림을 방지합니다.

> **최신 구현 참고**: `LiquidGlassPrewarm`은 `alpha = 1f` 상태로 `(-width + 1, -height + 1)`(1×1px 뷰포트 모서리)에 배치되어 색수차/비색수차 렌즈, `Frosted`, Canvas 방사형 그라데이션 4개 파이프라인을 완전히 보이지 않게 사전 컴파일합니다.
