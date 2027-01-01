---
title: "Material 3 トランジション"
description: "Material 3 モーション全 6 種（ContainerTransform・SharedAxis X/Y/Z・FadeThrough・Fade）の実機デモと詳細仕様。"
---

`OpalusPageTransitions.Material3` は Material Design 3 の全 4 パターン（計 6 プリセット）を臨界減衰スプリングとインタラクティブ戻る対応で実装しています。

## 1. `OpalusPageTransitions.Material3.ContainerTransform`

- **モーション仕様**: `Effect.ContainerTransform`, `480ms` critically-damped spring (`bounce = 0f`), `28.dp` corner morph, `13%` light / `21%` dark scrim.
- **ソース変形＋フォールバック**: ソース要素があればシームレスに変形し、画面外の場合は `0.86x` / `24.dp` に優雅にフォールバックします。

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionM3ContainerTransform&amp;lang=ja" title="OpalusPageTransitions.Material3.ContainerTransform" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.Material3.SharedAxisX`

- **モーション仕様**: `Effect.MaterialSharedAxisX`, `460ms` spring, `36.dp` horizontal travel along the X axis with asymmetric smoothstep alpha crossover (outgoing fades out in the first 35%, incoming fades in over the remaining 65% with zero mid-transition white flash).
- **用途**: オンボーディングやステップ入力など水平方向の同階層遷移。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisX&amp;lang=ja" title="OpalusPageTransitions.Material3.SharedAxisX" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.Material3.SharedAxisY`

- **モーション仕様**: `Effect.MaterialSharedAxisY`, `460ms` spring, `36.dp` vertical travel along the Y axis with synchronized smoothstep cross-fade.
- **用途**: 垂直方向の階層移動やリストから詳細への遷移。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisY&amp;lang=ja" title="OpalusPageTransitions.Material3.SharedAxisY" loading="lazy"></iframe></div>

## 4. `OpalusPageTransitions.Material3.SharedAxisZ`

- **モーション仕様**: `Effect.MaterialSharedAxisZ`, `460ms` spring; outgoing scales `1.0x -> 1.08x` while incoming scales `0.90x -> 1.0x` along the Z depth axis.
- **用途**: 方向性を持たない親子遷移（設定画面など）。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisZ&amp;lang=ja" title="OpalusPageTransitions.Material3.SharedAxisZ" loading="lazy"></iframe></div>

## 5. `OpalusPageTransitions.Material3.FadeThrough`

- **モーション仕様**: `Effect.MaterialFadeThrough`, `460ms` spring; outgoing gently shrinks to `0.96x` while fading out, then incoming scales from `0.92x -> 1.0x` as it fades in.
- **用途**: 関連性の薄いトップレベル画面（タブ切替など）。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3FadeThrough&amp;lang=ja" title="OpalusPageTransitions.Material3.FadeThrough" loading="lazy"></iframe></div>

## 6. `OpalusPageTransitions.Material3.Fade`

- **モーション仕様**: `Effect.MaterialFade`, `200ms` enter / `80ms` exit; two-stage Material 3 fade where the surface opacity snaps in quickly while content scales smoothly from `0.80x -> 1.0x`.
- **用途**: 軽量な一時オーバーレイやダイアログ。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3Fade&amp;lang=ja" title="OpalusPageTransitions.Material3.Fade" loading="lazy"></iframe></div>

## 使用例

```kotlin
OpalusTransitionHost(
    entries = entries,
    onBack = onBack,
    transition = OpalusPageTransitions.Material3.SharedAxisX,
    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
)
```
