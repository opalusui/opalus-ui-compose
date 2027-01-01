---
title: "깊이·블러·카드 및 유틸리티 트랜지션"
description: "HorizontalDepthPush, VerticalDepthPush, CardExpansion, BlurCrossfade, VerticalFadeThrough, Crossfade, None 실시간 데모 및 사양."
---

iOS 및 Material 3 외에도 `OpalusPageTransitions`는 깊이감, 광학 블러, 탄성 카드, 데스크톱 및 유틸리티 전환 7종을 제공합니다.

## 1. `OpalusPageTransitions.HorizontalDepthPush`

- **물리 사양**: `Effect.DepthPush`, `420ms` spring, `parallax = 0.12f`, `backgroundScale = 0.93f`, `cornerRadius = 26.dp`, `backgroundCornerRadius = 22.dp`, `18%` light / `40%` dark scrim, `SwipeDirection.End`.
- **사용처**: 배경 페이지가 3D 깊이감으로 물러나는 수평 카드 푸시.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionHorizontalDepthPush&amp;lang=ko" title="OpalusPageTransitions.HorizontalDepthPush" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.VerticalDepthPush`

- **물리 사양**: `Effect.BottomPush`, `420ms` spring, `SwipeDirection.Down`, `parallax = 0.22f`, `backgroundScale = 0.96f`, `cornerRadius = 26.dp`, `backgroundCornerRadius = 18.dp`, `18%` light / `40%` dark scrim.
- **사용처**: 하단에서 올라오며 배경 카드를 부드럽게 축소하는 모달 시트.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionVerticalDepthPush&amp;lang=ko" title="OpalusPageTransitions.VerticalDepthPush" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.CardExpansion`

- **물리 사양**: `Effect.CardLift`, `420ms` bouncy spring (`bounce = 0.14f`), `backgroundScale = 0.95f`, `cornerRadius = 28.dp`, `backgroundCornerRadius = 18.dp`, `14%` light / `23%` dark scrim, `SwipeDirection.Down`. Supports `opalusMatchedTransitionSource` (falls back to `56.dp` lift + `0.92x` scale).
- **사용처**: 피드, 음악 플레이어, 상품 카드용 탄성 바운스 확장.

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionCardExpansion&amp;lang=ko" title="OpalusPageTransitions.CardExpansion" loading="lazy"></iframe></div>

## 4. `OpalusPageTransitions.BlurCrossfade`

- **물리 사양**: `Effect.SoftFocus`, `420ms` spring, `blurRadius = 12.dp` (foreground), `backgroundBlurRadius = 14.dp` (covered page), `foregroundScale = 1.025f`, GPU clamped `RenderEffect`.
- **사용처**: Opalus Liquid Glass와 완벽하게 어울리는 광학 소프트 포커스 전환.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionBlurCrossfade&amp;lang=ko" title="OpalusPageTransitions.BlurCrossfade" loading="lazy"></iframe></div>

## 5. `OpalusPageTransitions.VerticalFadeThrough`

- **물리 사양**: `Effect.DesktopVertical`, `420ms` spring, sequential fade-through with subtle `24.dp` vertical micro-shift. Preserves covered page scroll state cleanly upon pop.
- **사용처**: 데스크톱/웹/태블릿 워크스페이스용 절제된 수직 전환.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionVerticalFadeThrough&amp;lang=ko" title="OpalusPageTransitions.VerticalFadeThrough" loading="lazy"></iframe></div>

## 6. `OpalusPageTransitions.Crossfade`

- **물리 사양**: `Effect.Fade`, `280ms` tween crossfade.
- **사용처**: 공간 이동 없는 깔끔한 크로스페이드.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionCrossfade&amp;lang=ko" title="OpalusPageTransitions.Crossfade" loading="lazy"></iframe></div>

## 7. `OpalusPageTransitions.None`

- **물리 사양**: `Effect.None`, `0ms` instant cut (zero motion).
- **사용처**: 접근성 모션 축소 모드 또는 즉시 전환.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionNone&amp;lang=ko" title="OpalusPageTransitions.None" loading="lazy"></iframe></div>
