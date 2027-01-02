---
title: "유리 효과 개요"
---

<!-- generated overview by generate-api.mjs -->

전체 라이브러리를 구동하는 광학 프리미티브: `LiquidGlassSurface`(`.glassEffect`)와 `LiquidMetaballContainer`(`GlassEffectContainer`). GPU SDF 융합 셰이더, 3단계 화질, 자동 예열을 내장합니다.

## 컴포넌트 목록

컴포넌트 | SwiftUI | 설명 | 사용 사례
---|---|---|---
[LiquidGlassSurface](../liquid-glass-surface/) | `.glassEffect` | 3단계 화질과 자동 예열을 갖춘 `.glassEffect` 기반 표면. | 커스텀 유리 카드 및 컨테이너
[LiquidMetaballContainer](../liquid-metaball-container/) | `GlassEffectContainer` | `GlassEffectContainer`에 대응하는 GPU SDF 융합 컨테이너. | 버튼 및 오브 액체 융합

---

## 구성

`LiquidTheme`에서 화질(`Liquid` / `Frosted` / `Solid`), 셰이더 자동 예열(`prewarmShaders = true`), 네이티브 햅틱(`hapticsPolicy = LiquidHapticsPolicy.AppleNative`)을 일괄 설정할 수 있습니다. 자세한 내용은 [리퀴드 글래스 시스템](../../guides/liquid-glass/)과 [레이아웃 및 스크롤 효과](../../guides/layout-effects/)를 참고하세요.

---

## 사용 요구 사항

- `LiquidRenderQuality.Liquid`(구 `Ultra`)는 전체 굴절, 색수차, 메타볼 융합을 활성화합니다.
- `LiquidTheme`는 `0×0` 레이아웃 점유의 `LiquidGlassPrewarm`을 프로세스당 1회 자동 실행 후 해제합니다.
- 유리 표면 자체를 샘플링 대상 `layerBackdrop`에 포함하지 마세요.
