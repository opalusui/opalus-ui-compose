---
title: "iOS 风格转场动画"
description: "iOS 原生级物理转场实机演示与完整参数文档：Ios.Push、Ios.PushLeadingEdge、Ios.Zoom（含源元素形变与2D手势）及 Ios.FullScreenCover。"
---

`OpalusPageTransitions.Ios` 下的 4 款 iOS 预设在 Android、iOS、桌面端与 WebAssembly 上一致还原 UIKit / SwiftUI 物理曲线、背景遮罩、连续圆角与全手势跟手体验。

## 1. `OpalusPageTransitions.Ios.Push`

- **物理参数**: `Effect.IosPush`, `400ms` exponential decay (`OpalusMotionCurves.IosPush`, `τ = 61ms`), `parallax = 0.30f`, `cornerRadius = 28.dp`, `backgroundAlpha = 0.10f`, `shadowElevation = 24.dp`, `BackGestureRegion.Anywhere`, `GestureReference.MovingLayer`.
- **适用场景**: 标准层级页面推入，支持屏幕任意位置右滑返回。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosPush&amp;lang=zh" title="OpalusPageTransitions.Ios.Push" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.Ios.PushLeadingEdge`

- **物理参数**: 与 `Ios.Push` 动效完全一致，仅将返回手势限制在屏幕起始边缘区域（`BackGestureRegion.LeadingEdge`，默认 `20.dp`）。
- **适用场景**: 包含横向 `HorizontalPager`、轮播图或地图拖拽的页面。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosPushLeadingEdge&amp;lang=zh" title="OpalusPageTransitions.Ios.PushLeadingEdge" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.Ios.Zoom`

- **物理参数**: `Effect.IosZoom`, `360ms` critically-damped flight spring (`k=361, ζ=1.0`), `28.dp` corner morph, `15%` dim scrim, `0.914x` covered page recession, **2D free-pan + edge swipe + two-finger pinch dismiss**, **top-of-scroll seamless handoff**, and **mid-flight re-grab**.
- **源元素形变与动态回落**: 在源卡片上附加 `Modifier.opalusMatchedTransitionSource(id, cornerRadius, containerColor)`，在 `OpalusTransitionEntry`（或 `OpalusNav3Metadata`）传入 `sourceId = id`，并在详情页主图上可选附加 `Modifier.opalusZoomAlignmentTarget()`。若详情页支持左右翻页，动态修改 `LocalOpalusZoomDestination.current?.sourceId` 即可让返回落点精准飞回新卡片！

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionIosZoom&amp;lang=zh" title="OpalusPageTransitions.Ios.Zoom" loading="lazy"></iframe></div>

```kotlin
// 1. Source card on the list/grid page
Card(
    modifier = Modifier
        .opalusMatchedTransitionSource(
            id = "album-${album.id}",
            cornerRadius = 16.dp,
            containerColor = album.accentColor,
        )
        .opalusTransitionClickable { onOpen(album) }
) { AlbumCover(album) }

// 2. Destination page with hero artwork alignment
Image(
    painter = albumPainter,
    contentDescription = null,
    modifier = Modifier
        .fillMaxWidth()
        .height(260.dp)
        .opalusZoomAlignmentTarget(),
)
```

## 4. `OpalusPageTransitions.Ios.FullScreenCover`

- **物理参数**: `Effect.Slide`, `SwipeDirection.Down`, `420ms` `OpalusMotionSprings.Standard`, `backgroundAlpha = 0.18f`, `foregroundAlpha = 0f` (opaque slide-up cover without fading foreground).
- **适用场景**: iOS 风格全屏模态编辑器、登录流程或沉浸式播放器。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosFullScreenCover&amp;lang=zh" title="OpalusPageTransitions.Ios.FullScreenCover" loading="lazy"></iframe></div>

## `OpalusPageTransition` 与 Zoom 物理全参数表

### `OpalusPageTransition` (`opalus-ui-core` · `io.github.opalusui.opalus.ui.animation`)

参数 | 类型 | 默认值 | 说明
---|---|---|---
`effect` | `OpalusPageTransition.Effect` | `Effect.Slide` | 底层渲染引擎效果枚举。
`direction` | `SwipeDirection` | `SwipeDirection.End` | 主位移动画与手势退场方向。
`durationMillis` | `Int` | `350` | 基准动画时长（毫秒，受 `durationScale` 缩放）。
`exitDurationMillis` | `Int?` | `null` | 可选独立退场时长。
`enterEasing` / `exitEasing` | `Easing` | `FastOutSlowInEasing` | 非弹簧补间效果的进/退场缓动曲线。
`parallax` | `Float` | `0.28f` | 底层被覆盖页相对顶层页的视差位移比例。
`backgroundScale` | `Float` | `1f` | 被覆盖页完全退居底层时的目标缩放值。
`foregroundScale` | `Float` | `1f` | 前景页入场初始缩放值。
`backgroundAlpha` / `darkBackgroundAlpha` | `Float` / `Float?` | `0.15f` / `null` | 亮色 / 暗色模式下底层压暗遮罩透明度。
`foregroundAlpha` | `Float` | `0f` | 前景页入场初始透明度。
`cornerRadius` / `backgroundCornerRadius` | `Dp` | `0.dp` | 转场期间前景页 / 底层页的动态圆角半径。
`blurRadius` / `backgroundBlurRadius` | `Dp` | `0.dp` | 前景页 / 背景页峰值 GPU 模糊半径。
`shadowElevation` | `Dp` | `0.dp` | 滑动前景页边缘投影深度。
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | 手势响应区域：`Anywhere`（全屏）或 `LeadingEdge`（仅起始边缘）。
`useSpring` / `springBounce` | `Boolean` / `Float` | `false` / `0f` | 是否启用弹簧物理与回弹比例。
`zoomOptions` | `OpalusZoomTransitionOptions` | Default | Zoom 专属交互配置（拖拽、右滑、双指捏合、背景退后缩放等）。
`zoomPhysics` | `OpalusZoomDismissPhysics` | Default | Zoom 退场物理阈值（缩放系数、提交阈值、甩动速度与弹簧刚度阻尼）。
`scaleCoveredPage` | `Boolean` | `true` | 是否允许被覆盖底层页面缩放。
