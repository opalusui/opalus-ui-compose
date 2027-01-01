---
title: "Material 3 트랜지션"
description: "Material 3 모션 패턴 6종(ContainerTransform, SharedAxis X/Y/Z, FadeThrough, Fade) 실시간 데모 및 상세 사양."
---

`OpalusPageTransitions.Material3`는 Material Design 3의 4대 전환 패턴(총 6개 프리셋)을 임계 감쇠 스프링과 인터랙티브 뒤로가기로 구현했습니다.

## 1. `OpalusPageTransitions.Material3.ContainerTransform`

- **모션 사양**: `Effect.ContainerTransform`, `480ms` critically-damped spring (`bounce = 0f`), `28.dp` corner morph, `13%` light / `21%` dark scrim.
- **소스 모핑 및 폴백**: 소스 앵커가 있으면 카드에서 부드럽게 확장되고, 화면 밖이면 `0.86x` / `24.dp`로 자연스럽게 폴백됩니다.

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionM3ContainerTransform&amp;lang=ko" title="OpalusPageTransitions.Material3.ContainerTransform" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.Material3.SharedAxisX`

- **모션 사양**: `Effect.MaterialSharedAxisX`, `460ms` spring, `36.dp` horizontal travel along the X axis with asymmetric smoothstep alpha crossover (outgoing fades out in the first 35%, incoming fades in over the remaining 65% with zero mid-transition white flash).
- **사용처**: 온보딩 마법사, 단계별 폼 등 수평 동급 흐름.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisX&amp;lang=ko" title="OpalusPageTransitions.Material3.SharedAxisX" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.Material3.SharedAxisY`

- **모션 사양**: `Effect.MaterialSharedAxisY`, `460ms` spring, `36.dp` vertical travel along the Y axis with synchronized smoothstep cross-fade.
- **사용처**: 수직 계층 드릴다운 또는 상하 구조 전환.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisY&amp;lang=ko" title="OpalusPageTransitions.Material3.SharedAxisY" loading="lazy"></iframe></div>

## 4. `OpalusPageTransitions.Material3.SharedAxisZ`

- **모션 사양**: `Effect.MaterialSharedAxisZ`, `460ms` spring; outgoing scales `1.0x -> 1.08x` while incoming scales `0.90x -> 1.0x` along the Z depth axis.
- **사용처**: 방향성이 없는 부모-자식 계층 이동(설정 -> 하위 설정).

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisZ&amp;lang=ko" title="OpalusPageTransitions.Material3.SharedAxisZ" loading="lazy"></iframe></div>

## 5. `OpalusPageTransitions.Material3.FadeThrough`

- **모션 사양**: `Effect.MaterialFadeThrough`, `460ms` spring; outgoing gently shrinks to `0.96x` while fading out, then incoming scales from `0.92x -> 1.0x` as it fades in.
- **사용처**: 연관성이 적은 최상위 탭 또는 목적지 전환.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3FadeThrough&amp;lang=ko" title="OpalusPageTransitions.Material3.FadeThrough" loading="lazy"></iframe></div>

## 6. `OpalusPageTransitions.Material3.Fade`

- **모션 사양**: `Effect.MaterialFade`, `200ms` enter / `80ms` exit; two-stage Material 3 fade where the surface opacity snaps in quickly while content scales smoothly from `0.80x -> 1.0x`.
- **사용처**: 가벼운 임시 오버레이 또는 빠른 팝업.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3Fade&amp;lang=ko" title="OpalusPageTransitions.Material3.Fade" loading="lazy"></iframe></div>

## 사용 예제

```kotlin
OpalusTransitionHost(
    entries = entries,
    onBack = onBack,
    transition = OpalusPageTransitions.Material3.SharedAxisX,
    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
)
```
