---
title: "交互手势与转场交接（Handoff）"
description: "交互式手势与转场交接完全指南：opalusSwipeBack、excludeSwipeBack 排除区、OpalusBackGestureEvent 返回拦截、opalusTransitionHandoff 画中画交接与 rememberOpalusMovableLayer。"
---

## 1. 交互式返回手势、排除区与提交拦截（Veto）

在下方实机体验三项核心手势能力：在页面任意位置右滑观察 `OpalusBackGestureEvent` 实时事件流；在 `Modifier.excludeSwipeBack()` 区域内自由拖动滑块而不会误触返回；开启 **在 WillCommit 中拦截返回** 开关，体验调用 `event.cancel()` 后页面的平滑弹性回弹。

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionGestures&amp;lang=zh" title="Interactive Gestures & Veto Demo" loading="lazy"></iframe></div>

### `Modifier.opalusSwipeBack` Parameters (`opalus-ui-core` · `io.github.opalusui.opalus.ui.navigation`)

参数 | 类型 | 默认值 | 说明
---|---|---|---
`enabled` | `Boolean` | `true` | 是否启用手势返回监听。
`direction` | `SwipeDirection?` | `null` | 非空时覆写当前转场默认手势方向。
`edgeOnly` | `Boolean` | `false` | 为 `true` 时强制仅从边缘 `edgeWidth` 内起手。
`edgeWidth` | `Dp` | `20.dp` | 边缘模式下的触发热区宽度。
`threshold` | `Float?` | `null` | 自定义提交阈值（`0f..1f`）。
`flingVelocity` | `Float` | `450f` | 即使未达位移阈值也会直接提交返回的轻扫速度（dp/s）。
`cancelVelocity` | `Float` | `150f` | 即使超过位移阈值也会取消返回的反向甩动速度（dp/s）。
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | 默认手势起手区域。
`acceptStart` | `(Offset, IntSize, PointerType) -> Boolean` | `{ _, _, _ -> true }` | 自定义起手判定回调，可按坐标、容器尺寸或输入设备类型过滤。
`shouldCommit` | `((SwipeRelease) -> Boolean)?` | `null` | 自定义松手判定逻辑，接收 `SwipeRelease(fraction, velocityDpPerSecond)`。
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | 手势生命周期事件回调，支持在 `WillCommit` 中调用 `cancel()` 拦截返回。

## 2. 转场交接（`opalusTransitionHandoff` 与可移动子树）

转场交接（Handoff）允许用户直接将一个全屏页面（如视频播放器、通话页）从 `OpalusTransitionHost` 中拖出，松手后通过**继承手势初速度的三次 Hermite 飞行曲线**（`handoffFrame` / `animateHandoff`）精准飞入悬浮画中画（PiP）或底部迷你条；配合 `rememberOpalusMovableLayer` 可在整个交接过程中保持视频/播放状态不重建！

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionHandoff&amp;lang=zh" title="Transition Handoff PiP Demo" loading="lazy"></iframe></div>

### `Modifier.opalusTransitionHandoff` & `HandoffFlight` API

符号 / 参数 | 类型 | 默认值 | 说明
---|---|---|---
`claim` | `(HandoffDrag) -> Boolean` | Required | 判定当前拖拽是否由 Handoff 接管（优先级高于 `opalusSwipeBack`）。
`drag` | `(HandoffDrag) -> HandoffPose` | `{ HandoffPose(it.displacement) }` | 将实时拖拽数据映射为 `HandoffPose(offset, scale, alpha)`。
`release` | `(HandoffDrag) -> HandoffTarget?` | Required | 返回 `HandoffTarget` 飞向目标停靠位；返回 `null` 则弹性复原。
`handoffFrame` / `animateHandoff` | Pure / `suspend fun` | `durationMillis = 300` | 三次 Hermite 飞行函数：保留松手初速度且落点速度平滑归零。
`rememberOpalusMovableLayer` | `<K : Any> (initial: K, content) -> OpalusMovableLayer<K>` | — | 基于 `movableContentOf` 的活体子树容器，通过 `moveTo(destination)` 在全屏页与画中画槽位间无缝迁移。
