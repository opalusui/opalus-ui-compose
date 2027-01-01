---
title: "Material 3 Transitions"
description: "Live Compose WebAssembly demos and full specifications for all 6 Material 3 motion patterns: ContainerTransform, SharedAxisX/Y/Z, FadeThrough, and Fade."
---

`OpalusPageTransitions.Material3` implements all four canonical Material Design 3 transition patterns (6 presets total), upgraded with Opalus's critically-damped springs, offscreen anti-flash compositing, and interactive swipe-back.

## 1. `OpalusPageTransitions.Material3.ContainerTransform`

- **Motion**: `Effect.ContainerTransform`, `480ms` critically-damped spring (`bounce = 0f`), `28.dp` corner morph, `13%` light / `21%` dark scrim.
- **Source Morph + Fallback**: When `sourceId` matches a `Modifier.opalusMatchedTransitionSource`, the container expands seamlessly out of the card; if no anchor is present or scrolled off-screen, it falls back cleanly to a `0.86x` / `24.dp` elevation reveal.

<div class="compose-demo" style="height: 450px"><iframe src="../../compose/index.html?id=transitionM3ContainerTransform" title="OpalusPageTransitions.Material3.ContainerTransform" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.Material3.SharedAxisX`

- **Motion**: `Effect.MaterialSharedAxisX`, `460ms` spring, `36.dp` horizontal travel along the X axis with asymmetric smoothstep alpha crossover (outgoing fades out in the first 35%, incoming fades in over the remaining 65% with zero mid-transition white flash).
- **Use case**: Horizontal peer flows such as onboarding wizards, steppers, and sibling views.

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionM3SharedAxisX" title="OpalusPageTransitions.Material3.SharedAxisX" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.Material3.SharedAxisY`

- **Motion**: `Effect.MaterialSharedAxisY`, `460ms` spring, `36.dp` vertical travel along the Y axis with synchronized smoothstep cross-fade.
- **Use case**: Vertical list-to-detail or stacked hierarchical transitions.

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionM3SharedAxisY" title="OpalusPageTransitions.Material3.SharedAxisY" loading="lazy"></iframe></div>

## 4. `OpalusPageTransitions.Material3.SharedAxisZ`

- **Motion**: `Effect.MaterialSharedAxisZ`, `460ms` spring; outgoing scales `1.0x -> 1.08x` while incoming scales `0.90x -> 1.0x` along the Z depth axis.
- **Use case**: Parent-to-child transitions without directional spatial bias (e.g., Settings -> Sub-page).

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionM3SharedAxisZ" title="OpalusPageTransitions.Material3.SharedAxisZ" loading="lazy"></iframe></div>

## 5. `OpalusPageTransitions.Material3.FadeThrough`

- **Motion**: `Effect.MaterialFadeThrough`, `460ms` spring; outgoing gently shrinks to `0.96x` while fading out, then incoming scales from `0.92x -> 1.0x` as it fades in.
- **Use case**: Switching between unrelated top-level destinations (bottom bar or rail tabs).

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionM3FadeThrough" title="OpalusPageTransitions.Material3.FadeThrough" loading="lazy"></iframe></div>

## 6. `OpalusPageTransitions.Material3.Fade`

- **Motion**: `Effect.MaterialFade`, `200ms` enter / `80ms` exit; two-stage Material 3 fade where the surface opacity snaps in quickly while content scales smoothly from `0.80x -> 1.0x`.
- **Use case**: Quick transient surfaces, floating inspectors, or lightweight dialogs.

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionM3Fade" title="OpalusPageTransitions.Material3.Fade" loading="lazy"></iframe></div>

## Usage Example

```kotlin
OpalusTransitionHost(
    entries = entries,
    onBack = onBack,
    transition = OpalusPageTransitions.Material3.SharedAxisX,
    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
)
```
