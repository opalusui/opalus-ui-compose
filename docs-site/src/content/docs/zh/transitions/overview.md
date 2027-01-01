---
title: "转场与动画系统概览"
description: "Opalus UI Compose 转场与动画系统全景：涵盖 17 种内置物理转场、自定义转场 DSL、交互式手势返回、源元素形变与 Navigation 3 桥接。"
---

Opalus UI Compose 在 `opalus-ui-core`（`io.github.opalusui.opalus.ui.animation` 与 `io.github.opalusui.opalus.ui.navigation`）中内置了一套与路由框架解耦的 GPU 加速页面转场引擎，并提供官方 Jetpack Navigation 3 桥接模块 `opalus-ui-adapter-nav3`。所有转场均直接运行在 Compose `graphicsLayer` 阶段，逐帧零重组，支持动画飞行中随时手势打断重抓，并完整复刻 iOS 与 Material 3 物理手感。

## 全 17 种转场动画实机对比

在下方实时切换全部 17 种内置 `OpalusPageTransitions` 预设，点击 **3×** 慢动作即可细致观察物理曲线、景深缩放与圆角形变，也可直接在画面内拖拽体验交互式返回手势。

<div class="compose-demo" style="height: 540px"><iframe src="../../../compose/index.html?id=transitionOverview&amp;lang=zh" title="All 17 Opalus Page Transitions" loading="lazy"></iframe></div>

## 系统三层架构总览

<div class="opalus-diagram">
<svg viewBox="0 0 760 404" role="img" aria-label="Opalus 转场动画系统与 Nav3 桥接架构图" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="12" y="12" width="736" height="92" rx="12" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="26" y="34" font-size="12" font-weight="700" fill="var(--sl-color-accent-high)">第 1 层 · 路由与 Nav3 桥接层（opalus-ui-adapter-nav3）</text>
  <rect x="26" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNavDisplay</text>
  <text x="138" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">映射 NavEntry 回退栈与元数据</text>

  <rect x="268" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNav3Metadata</text>
  <text x="380" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">单页 transition / sourceId 配置</text>

  <rect x="510" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">NavigationEventHandler</text>
  <text x="622" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">系统预测性返回 -> externalBackProgress</text>

  <line x1="138" y1="104" x2="138" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="104" x2="380" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="104" x2="622" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="132" width="736" height="92" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="154" font-size="12" font-weight="700" fill="var(--sl-color-white)">第 2 层 · 导航合成器核心（opalus-ui-core · navigation）</text>
  <rect x="26" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="138" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusTransitionHost</text>
  <text x="138" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">LayerRecord 栈 · transitionSpec · LocalOpalus*</text>

  <rect x="268" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">BackGestureController</text>
  <text x="380" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusSwipeBack · 嵌套滚动 · Handoff 交接</text>

  <rect x="510" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SourceRegistry</text>
  <text x="622" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">源元素锚点追踪 · Zoom 对齐目标</text>

  <line x1="138" y1="224" x2="138" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="224" x2="380" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="224" x2="622" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="252" width="736" height="140" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="274" font-size="12" font-weight="700" fill="var(--sl-color-white)">第 3 层 · 物理动画引擎与 GPU 渲染管线（opalus-ui-core · animation + navigation）</text>
  <rect x="26" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SlideTransitionEngine</text>
  <text x="138" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Push · M3 · 景深 · 模糊 · 淡变</text>

  <rect x="268" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">ZoomPhysicsEngine</text>
  <text x="380" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">2D 弹簧 · 双指捏合 · 飞行中重抓</text>

  <rect x="510" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="622" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusCustomMotion</text>
  <text x="622" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusTransition {} · OpalusLayerScope</text>

  <rect x="26" y="342" width="708" height="38" rx="8" fill="var(--sl-color-accent)" opacity="0.14" stroke="var(--sl-color-accent)"/>
  <text x="380" y="365" text-anchor="middle" font-size="11.5" font-weight="700" fill="var(--sl-color-accent-high)">TransitionRenderer · GPU graphicsLayer + Offscreen 离屏合成 + 遮罩 / 阴影 / 模糊 / 形变裁切</text>

</svg>
</div>

关于 `LayerRecord` 图层栈协调机制、`TransitionPhase` 有限状态机、手势路由优先级以及 `OpalusNavDisplay` 桥接原理，请参阅 [系统架构与 Nav3 桥接原理](../architecture/)。

## 全 17 种内置转场动画参数速查表

预设名称（`OpalusPageTransitions.*`） | `Effect` 枚举 | 运动曲线 / 弹簧物理 | 默认返回手势 | 源元素形变 | 适用场景
---|---|---|---|---|---
`Ios.Push` | `Effect.IosPush` | 400ms exp decay (`τ=61ms`), parallax `0.30f`, `28.dp` corner | `SwipeDirection.End` (`Anywhere`) | No | 标准 iOS 层级页面推入
`Ios.PushLeadingEdge` | `Effect.IosPush` | Same as `Ios.Push` | `SwipeDirection.End` (`LeadingEdge`) | No | 含横向滑动列表/轮播的页面
`Ios.Zoom` | `Effect.IosZoom` | 360ms spring (`k=361, ζ=1.0`), 2D pan + pinch + re-grab | `SwipeDirection.Down` + End + Pinch | **Yes** | iOS 18+ 卡片/相册/媒体英雄放大展开
`Ios.FullScreenCover` | `Effect.Slide` | 420ms spring (`k=522.35, ζ=1.0`), 18% scrim | `SwipeDirection.Down` | No | iOS 全屏模态覆盖页
`Material3.ContainerTransform` | `Effect.ContainerTransform` | 480ms critically-damped spring (`28.dp` corner) | `SwipeDirection.End` | **Yes** | Material 3 容器形变（卡片/FAB 展开）
`Material3.SharedAxisX` | `Effect.MaterialSharedAxisX` | 460ms spring, `36.dp` X travel, smoothstep fade | `SwipeDirection.End` | No | 水平同级步骤 / 引导流程
`Material3.SharedAxisY` | `Effect.MaterialSharedAxisY` | 460ms spring, `36.dp` Y travel, smoothstep fade | `SwipeDirection.End` | No | 垂直层级递进切换
`Material3.SharedAxisZ` | `Effect.MaterialSharedAxisZ` | 460ms spring, `1.08x` outgoing / `0.90x` incoming | `SwipeDirection.End` | No | 无方向轴的父子纵深缩放
`Material3.FadeThrough` | `Effect.MaterialFadeThrough` | 460ms spring, sequential fade + `0.92x -> 1.0x` scale | `SwipeDirection.End` | No | 无关联顶层目的地（底部栏切换）
`Material3.Fade` | `Effect.MaterialFade` | 200ms enter / 80ms exit, two-stage `0.80x -> 1.0x` | `SwipeDirection.End` | No | 轻量弹窗或浮层快速出现
`HorizontalDepthPush` | `Effect.DepthPush` | 420ms spring, `0.93x` bg scale, `0.12f` parallax | `SwipeDirection.End` | No | 带背景景深退后的横向卡片推入
`VerticalDepthPush` | `Effect.BottomPush` | 420ms spring, `0.96x` bg scale, `0.22f` parallax | `SwipeDirection.Down` | No | 带背景景深的底部推入页
`CardExpansion` | `Effect.CardLift` | 420ms bouncy spring (`bounce=0.14`), `56.dp` lift fallback | `SwipeDirection.Down` | **Yes** | 带微弹回弹的卡片上浮展开
`BlurCrossfade` | `Effect.SoftFocus` | 420ms spring, `12.dp` fg / `14.dp` bg GPU blur | `SwipeDirection.End` | No | 柔焦高斯模糊过渡（适合液态玻璃/媒体）
`VerticalFadeThrough` | `Effect.DesktopVertical` | 420ms spring, sequential fade + `24.dp` vertical shift | `SwipeDirection.End` | No | 桌面端/平板端克制纵向微位移切换
`Crossfade` | `Effect.Fade` | 280ms tween crossfade | `SwipeDirection.End` | No | 简洁纯透明度交叉淡变
`None` | `Effect.None` | 0ms instant cut | Disabled | No | 无障碍减弱动态效果或瞬切

## 专题文档导航

- **[系统架构与 Nav3 桥接原理](../architecture/)**: 完整系统架构图、状态机、手势管线、`OpalusTransitionHost`、`OpalusNavDisplay` 与 `transitionSpec` 详解。
- **[自定义转场动画完全指南（保姆级教程）](../custom-transitions/)**: 从零开始 7 步掌握 `opalusTransition {}` DSL、`OpalusLayerScope`、自定义渲染器与 4 套可直接复用的实战配方。
- **[iOS 风格转场动画](../ios-transitions/)**: `Ios.Push`, `Ios.PushLeadingEdge`, `Ios.Zoom`, `Ios.FullScreenCover`, 以及 `OpalusPageTransition` 与 Zoom 物理配置全参数表。
- **[Material 3 转场动画](../material3-transitions/)**: `ContainerTransform`, `SharedAxisX/Y/Z`, `FadeThrough`, `Fade`.
- **[景深、模糊、卡片与通用转场](../depth-and-utility-transitions/)**: `HorizontalDepthPush`, `VerticalDepthPush`, `CardExpansion`, `BlurCrossfade`, `VerticalFadeThrough`, `Crossfade`, `None`.
- **[交互手势、源元素形变与转场交接](../gestures-and-handoff/)**: `opalusSwipeBack`, `excludeSwipeBack`, `OpalusBackGestureEvent`, `opalusTransitionHandoff`, `rememberOpalusMovableLayer`.
