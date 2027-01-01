---
title: "景深、模糊、卡片与通用转场"
description: "7 种特色与通用转场动画实机演示与参数详解：HorizontalDepthPush、VerticalDepthPush、CardExpansion、BlurCrossfade、VerticalFadeThrough、Crossfade 与 None。"
---

除 iOS 与 Material 3 规范外，`OpalusPageTransitions` 还内置了 7 款极具表现力的景深、光学模糊、弹性卡片、桌面端与实用通用转场。

## 1. `OpalusPageTransitions.HorizontalDepthPush`

- **物理参数**: `Effect.DepthPush`, `420ms` spring, `parallax = 0.12f`, `backgroundScale = 0.93f`, `cornerRadius = 26.dp`, `backgroundCornerRadius = 22.dp`, `18%` light / `40%` dark scrim, `SwipeDirection.End`.
- **适用场景**: 杂志感或强层级应用，背景页随推入同步缩放并出现圆角景深退后。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionHorizontalDepthPush&amp;lang=zh" title="OpalusPageTransitions.HorizontalDepthPush" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.VerticalDepthPush`

- **物理参数**: `Effect.BottomPush`, `420ms` spring, `SwipeDirection.Down`, `parallax = 0.22f`, `backgroundScale = 0.96f`, `cornerRadius = 26.dp`, `backgroundCornerRadius = 18.dp`, `18%` light / `40%` dark scrim.
- **适用场景**: 底部推入模态页，同时将底层页面轻柔缩小露出圆角（经典堆叠卡片美学）。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionVerticalDepthPush&amp;lang=zh" title="OpalusPageTransitions.VerticalDepthPush" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.CardExpansion`

- **物理参数**: `Effect.CardLift`, `420ms` bouncy spring (`bounce = 0.14f`), `backgroundScale = 0.95f`, `cornerRadius = 28.dp`, `backgroundCornerRadius = 18.dp`, `14%` light / `23%` dark scrim, `SwipeDirection.Down`. Supports `opalusMatchedTransitionSource` (falls back to `56.dp` lift + `0.92x` scale).
- **适用场景**: 充满生命力的微弹卡片展开，适合信息流、音乐卡片与商品详情。

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionCardExpansion&amp;lang=zh" title="OpalusPageTransitions.CardExpansion" loading="lazy"></iframe></div>

## 4. `OpalusPageTransitions.BlurCrossfade`

- **物理参数**: `Effect.SoftFocus`, `420ms` spring, `blurRadius = 12.dp` (foreground), `backgroundBlurRadius = 14.dp` (covered page), `foregroundScale = 1.025f`, GPU clamped `RenderEffect`.
- **适用场景**: 光学柔焦高斯模糊交叉淡变，与 Opalus Liquid Glass 液态玻璃风格浑然一体。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionBlurCrossfade&amp;lang=zh" title="OpalusPageTransitions.BlurCrossfade" loading="lazy"></iframe></div>

## 5. `OpalusPageTransitions.VerticalFadeThrough`

- **物理参数**: `Effect.DesktopVertical`, `420ms` spring, sequential fade-through with subtle `24.dp` vertical micro-shift. Preserves covered page scroll state cleanly upon pop.
- **适用场景**: 桌面端、Web 与平板大屏工作区，替代大幅横向滑动的克制纵向错时切换。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionVerticalFadeThrough&amp;lang=zh" title="OpalusPageTransitions.VerticalFadeThrough" loading="lazy"></iframe></div>

## 6. `OpalusPageTransitions.Crossfade`

- **物理参数**: `Effect.Fade`, `280ms` tween crossfade.
- **适用场景**: 简洁中性的纯透明度交叉淡入淡出。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionCrossfade&amp;lang=zh" title="OpalusPageTransitions.Crossfade" loading="lazy"></iframe></div>

## 7. `OpalusPageTransitions.None`

- **物理参数**: `Effect.None`, `0ms` instant cut (zero motion).
- **适用场景**: 无障碍减弱动态效果模式、自动化测试或需要瞬切的场景。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionNone&amp;lang=zh" title="OpalusPageTransitions.None" loading="lazy"></iframe></div>
