---
title: "深度・ぼかし・カード・汎用トランジション"
description: "HorizontalDepthPush・VerticalDepthPush・CardExpansion・BlurCrossfade・VerticalFadeThrough・Crossfade・None の実機デモと仕様。"
---

iOS・Material 3 に加え、`OpalusPageTransitions` は奥行き・光学ぼかし・バウンスカード・デスクトップ向けなど 7 種の遷移を提供します。

## 1. `OpalusPageTransitions.HorizontalDepthPush`

- **物理仕様**: `Effect.DepthPush`, `420ms` spring, `parallax = 0.12f`, `backgroundScale = 0.93f`, `cornerRadius = 26.dp`, `backgroundCornerRadius = 22.dp`, `18%` light / `40%` dark scrim, `SwipeDirection.End`.
- **用途**: 背面ページが奥へ縮小退避する立体的な水平遷移。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionHorizontalDepthPush&amp;lang=ja" title="OpalusPageTransitions.HorizontalDepthPush" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.VerticalDepthPush`

- **物理仕様**: `Effect.BottomPush`, `420ms` spring, `SwipeDirection.Down`, `parallax = 0.22f`, `backgroundScale = 0.96f`, `cornerRadius = 26.dp`, `backgroundCornerRadius = 18.dp`, `18%` light / `40%` dark scrim.
- **用途**: 下から押し上げ、背面をわずかに縮小するシート遷移。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionVerticalDepthPush&amp;lang=ja" title="OpalusPageTransitions.VerticalDepthPush" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.CardExpansion`

- **物理仕様**: `Effect.CardLift`, `420ms` bouncy spring (`bounce = 0.14f`), `backgroundScale = 0.95f`, `cornerRadius = 28.dp`, `backgroundCornerRadius = 18.dp`, `14%` light / `23%` dark scrim, `SwipeDirection.Down`. Supports `opalusMatchedTransitionSource` (falls back to `56.dp` lift + `0.92x` scale).
- **用途**: 心地よいバウンスを伴うフィード・メディアカード展開。

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionCardExpansion&amp;lang=ja" title="OpalusPageTransitions.CardExpansion" loading="lazy"></iframe></div>

## 4. `OpalusPageTransitions.BlurCrossfade`

- **物理仕様**: `Effect.SoftFocus`, `420ms` spring, `blurRadius = 12.dp` (foreground), `backgroundBlurRadius = 14.dp` (covered page), `foregroundScale = 1.025f`, GPU clamped `RenderEffect`.
- **用途**: Liquid Glass と相性抜群の光学ソフトフォーカスぼかし遷移。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionBlurCrossfade&amp;lang=ja" title="OpalusPageTransitions.BlurCrossfade" loading="lazy"></iframe></div>

## 5. `OpalusPageTransitions.VerticalFadeThrough`

- **物理仕様**: `Effect.DesktopVertical`, `420ms` spring, sequential fade-through with subtle `24.dp` vertical micro-shift. Preserves covered page scroll state cleanly upon pop.
- **用途**: デスクトップ・タブレット向けの落ち着いた縦マイクロシフト遷移。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionVerticalFadeThrough&amp;lang=ja" title="OpalusPageTransitions.VerticalFadeThrough" loading="lazy"></iframe></div>

## 6. `OpalusPageTransitions.Crossfade`

- **物理仕様**: `Effect.Fade`, `280ms` tween crossfade.
- **用途**: 空間移動のないシンプルなクロスフェード。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionCrossfade&amp;lang=ja" title="OpalusPageTransitions.Crossfade" loading="lazy"></iframe></div>

## 7. `OpalusPageTransitions.None`

- **物理仕様**: `Effect.None`, `0ms` instant cut (zero motion).
- **用途**: モーション低減設定や即時切り替え用途。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionNone&amp;lang=ja" title="OpalusPageTransitions.None" loading="lazy"></iframe></div>
