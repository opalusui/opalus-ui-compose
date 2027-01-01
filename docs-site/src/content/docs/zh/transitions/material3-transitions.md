---
title: "Material 3 转场动画"
description: "全部 6 种 Material 3 动效规范实机演示与详解：ContainerTransform、SharedAxisX、SharedAxisY、SharedAxisZ、FadeThrough 与 Fade。"
---

`OpalusPageTransitions.Material3` 完整实现了 Material Design 3 规范定义的全部 4 大转场模式（共 6 个预设），并升级为 Opalus 临界阻尼弹簧、离屏防闪动合成与交互式手势返回。

## 1. `OpalusPageTransitions.Material3.ContainerTransform`

- **运动规格**: `Effect.ContainerTransform`, `480ms` critically-damped spring (`bounce = 0f`), `28.dp` corner morph, `13%` light / `21%` dark scrim.
- **源元素形变与兜底策略**: 当 `sourceId` 命中 `Modifier.opalusMatchedTransitionSource` 时从卡片无缝形变展开；若无锚点或源卡片已滚出视口，则自动优雅降级为 `0.86x` / `24.dp` 浮升展开。

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionM3ContainerTransform&amp;lang=zh" title="OpalusPageTransitions.Material3.ContainerTransform" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.Material3.SharedAxisX`

- **运动规格**: `Effect.MaterialSharedAxisX`, `460ms` spring, `36.dp` horizontal travel along the X axis with asymmetric smoothstep alpha crossover (outgoing fades out in the first 35%, incoming fades in over the remaining 65% with zero mid-transition white flash).
- **适用场景**: 同级水平流程，如引导步骤、表单分步与平级视图切换。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisX&amp;lang=zh" title="OpalusPageTransitions.Material3.SharedAxisX" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.Material3.SharedAxisY`

- **运动规格**: `Effect.MaterialSharedAxisY`, `460ms` spring, `36.dp` vertical travel along the Y axis with synchronized smoothstep cross-fade.
- **适用场景**: 垂直层级递进或上下结构视图切换。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisY&amp;lang=zh" title="OpalusPageTransitions.Material3.SharedAxisY" loading="lazy"></iframe></div>

## 4. `OpalusPageTransitions.Material3.SharedAxisZ`

- **运动规格**: `Effect.MaterialSharedAxisZ`, `460ms` spring; outgoing scales `1.0x -> 1.08x` while incoming scales `0.90x -> 1.0x` along the Z depth axis.
- **适用场景**: 无左右方向暗示的父子层级深入（如设置页 -> 子设置项）。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisZ&amp;lang=zh" title="OpalusPageTransitions.Material3.SharedAxisZ" loading="lazy"></iframe></div>

## 5. `OpalusPageTransitions.Material3.FadeThrough`

- **运动规格**: `Effect.MaterialFadeThrough`, `460ms` spring; outgoing gently shrinks to `0.96x` while fading out, then incoming scales from `0.92x -> 1.0x` as it fades in.
- **适用场景**: 无强关联的顶层目的地切换（如底部导航栏或侧边栏主频道）。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3FadeThrough&amp;lang=zh" title="OpalusPageTransitions.Material3.FadeThrough" loading="lazy"></iframe></div>

## 6. `OpalusPageTransitions.Material3.Fade`

- **运动规格**: `Effect.MaterialFade`, `200ms` enter / `80ms` exit; two-stage Material 3 fade where the surface opacity snaps in quickly while content scales smoothly from `0.80x -> 1.0x`.
- **适用场景**: 轻量瞬态界面、浮动检视器或快捷弹窗。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3Fade&amp;lang=zh" title="OpalusPageTransitions.Material3.Fade" loading="lazy"></iframe></div>

## 代码示例

```kotlin
OpalusTransitionHost(
    entries = entries,
    onBack = onBack,
    transition = OpalusPageTransitions.Material3.SharedAxisX,
    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
)
```
