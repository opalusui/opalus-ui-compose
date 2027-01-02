---
title: "自定义转场动画完全指南（DSL 教程）"
description: "手把手 7 步详尽教程：使用 opalusTransition {}、OpalusLayerScope、OpalusGestureSpec 与 OpalusTransitionRenderer 打造零重组、可随时手势打断的自定义页面转场动画。"
---

当内置 17 种预设无法满足特定产品动效需求时，`opalus-ui-core` 提供了声明式、逐帧零重组的 `opalusTransition { ... }` DSL。你编写的自定义转场会自动获得 `OpalusTransitionHost` 的完整能力：**交互式手势跟随、飞行中随时打断重抓、系统预测性返回联动、以及 GPU 离屏合成与模糊加速**。

## 实机演示：3 套 `opalusTransition {}` 自定义转场

<div class="compose-demo" style="height: 500px"><iframe src="../../../compose/index.html?id=transitionCustomDsl&amp;lang=zh" title="Custom Transition DSL Playground" loading="lazy"></iframe></div>

## 自定义转场底层工作原理图

<div class="opalus-diagram">
<svg viewBox="0 0 760 116" role="img" aria-label="自定义转场零重组 GPU 渲染管线工作原理图" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="14" y="24" width="136" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)"/>
  <text x="82" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">opalusTransition { }</text>
  <text x="82" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">构建一次或 remember 缓存</text>
  <line x1="150" y1="58" x2="164" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="168" y="24" width="138" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="237" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">OpalusCustomMotion</text>
  <text x="237" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">enter / exit / front / back / renderer</text>
  <line x1="306" y1="58" x2="320" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="324" y="24" width="132" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="390" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">TransitionLayers</text>
  <text x="390" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">稳定节点槽位（不重建子树）</text>
  <line x1="456" y1="58" x2="470" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="474" y="24" width="136" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.6"/>
  <text x="542" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">graphicsLayer { }</text>
  <text x="542" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">复用 OpalusLayerScope（0 重组开销）</text>
  <line x1="610" y1="58" x2="624" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="628" y="24" width="120" height="68" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-accent)"/>
  <text x="688" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">自动 Offscreen + RenderEffect</text>
  <text x="688" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">半透明或 blur > 0dp 时自动离屏合成</text>

</svg>
</div>

来自 `CustomTransition.kt` 的核心底层保障：

1. **逐帧零重组（Zero Recomposition）**: `foreground {}` 与 `background {}` 仅在绘制阶段的 `Modifier.graphicsLayer {}` 回调中执行，整个动画过程中目标页面完全不触发重组。
2. **单实例复用（零 GC 抖动）**: 每个图层仅 `remember` 一个 `OpalusLayerScope` 实例，每帧回调前自动重置为单位默认值，避免 60/120fps 动画产生对象分配。
3. **自动切换离屏合成**: 当 `alpha` 处于 `(0.001f, 0.999f)` 或 `blur > 0.dp` 时自动启用 `CompositingStrategy.Offscreen`（彻底消除半透明子控件叠色伪影），静止后自动恢复 `Auto` 节省显存。
4. **稳定节点槽位（保留滚动进度）**: 当新页面覆盖当前页时，`TransitionLayers` 始终保持同一 `Box` 槽位不变，底层 `LazyColumn` 滚动位置与 `remember` 状态绝不丢失。

---

## 7 步保姆级教程：从零打造生产级自定义转场

### 第 1 步 · 理解归一化进度坐标系

所有自定义动画本质上都是基于 `OpalusLayerScope` 暴露的归一化浮点数的纯映射函数：

- **`progress` (`0f..1f`)**: `0f` 表示完全退场/未进入，`1f` 表示完全静止呈现。用于驱动**前景页（新进入或正在返回的页面）**。实用技巧：令 `val t = 1f - progress`，这样 `t = 1f` 表示完全偏移、`t = 0f` 表示完全归位！
- **`coveredProgress` (`0f..1f`)**: 表示**背景页（被覆盖的上一页）**被上层页面遮盖的程度（`0f` = 完全露出，`1f` = 完全被覆盖）。在 `background {}` 中使用。
- **`gestureProgress` (`0f..1f`)**: 实时交互退场进度（静止为 `0f`，完全退场为 `1f`）。
- **`isExiting` (`Boolean`)**: 仅在提交返回或出栈后为 `true`，可用于实现**进退场非对称**编排！

### 第 2 步 · 配置物理运动曲线（`motion` 与 `exitMotion`）

优先使用弹簧物理（`opalusSpring(...)` 或 `OpalusMotionSprings.*`）而非固定时长 `tween`，这样在手势中途打断或快速轻扫时能自然继承惯性速度。你还可以单独为退场指定更干脆的 `exitMotion`：

```kotlin
val myTransition = opalusTransition {
    // Notice: bounce is a Double! 0.0 = critically damped (no overshoot), 0.12 = playful bounce
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    exitMotion = opalusSpring(durationMillis = 360, bounce = 0.0)
}
```

### 第 3 步 · 编写前景与背景图层变换（`OpalusLayerScope`）

`foreground {}` 与 `background {}` 中所有位移单位均为**像素（px）**（可直接使用 `width`、`height` 或 `dp * density`），而 `cornerRadius` 与 `blur` 直接接受 **`Dp`**：

```kotlin
val tiltReveal = opalusTransition {
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    foreground {
        val t = 1f - progress
        translationX = width * 0.85f * t   // slides in from the right
        rotationZ = 9f * t                 // subtle 9-degree tilt that levels to 0°
        scale = 1f - 0.12f * t             // grows from 0.88x to 1.0x
        cornerRadius = (28f * t).dp        // rounded card corners straighten to 0.dp
    }
    background {
        scale = 1f - 0.06f * coveredProgress
        alpha = 1f - 0.22f * coveredProgress
        blur = (6f * coveredProgress).dp   // GPU clamp blur on covered page
    }
}
```

### 第 4 步 · 配置交互手势与打断规则（`gesture { ... }`）

手势方向必须与视觉位移方向一致！如果页面从底部升起（`translationY`），请设置 `direction = SwipeDirection.Down`；若从右侧推入（`translationX`），则保持 `SwipeDirection.End`：

```kotlin
gesture {
    direction = SwipeDirection.Down       // End, Start, Down, Up
    threshold = 0.28f                     // commit when dragged past 28% (null = engine default)
    region = BackGestureRegion.Anywhere   // Anywhere, LeadingEdge, or HandleOnly
    reference = GestureReference.Host     // Host (fixed viewport) or MovingLayer (tracks layer)
    interruption = OpalusGestureInterruption(
        enteringRange = 0f..1f,           // null disables mid-push takeover
        exitingRange = 0f..0.8f,          // block takeover in final 20% of exit
        reboundingRange = 0f..1f,         // null disables cancel-rebound takeover
        progressBasis = OpalusInterruptionProgressBasis.Time,
    )
    mode = OpalusGestureMode.Hybrid       // optional per-transition override
}
```

### 第 5 步 · 使用 `OpalusTransitionRenderer` 实现自定义绘制/遮罩

当 `graphicsLayer` 几何变换无法满足需求（例如绘制随 `state.progress` 同步变化的自定义压暗遮罩、聚光灯裁切或光晕边框）时，可配置 `renderer = OpalusTransitionRenderer { state, content -> ... }`。

> **`OpalusTransitionRenderer` 两条铁律**:
> 1. 必须且仅调用 `content()` **一次**，确保页面子树不被重复创建或丢失。
> 2. 仅在 `drawWithContent` 或 `graphicsLayer` Lambda 内部读取 `state.progress`，切勿在 Composable 主体直接读取，以维持零重组性能。

```kotlin
val scrimReveal = opalusTransition {
    motion = opalusSpring(durationMillis = 420, bounce = 0.0)
    foreground {
        translationY = height * (1f - progress)
        cornerRadius = (24f * (1f - progress)).dp
    }
    renderer = OpalusTransitionRenderer { state, content ->
        Box(
            Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    // Subtle top highlight that fades out as the sheet settles
                    val rimAlpha = (1f - state.progress).coerceIn(0f, 1f) * 0.25f
                    if (rimAlpha > 0.001f) {
                        drawRect(Color.White.copy(alpha = rimAlpha))
                    }
                }
        ) {
            content()
        }
    }
    gesture { direction = SwipeDirection.Down }
}
```

### 第 6 步 · 半透明浮层（`opaque = false`）与避坑清单

- **半透明页面必须设置 `opaque = false`**: 默认 `opaque = true`，宿主会对被完全遮挡的底层页面做可见性优化。如果你的页面在静止态下仍需要透过半透明/毛玻璃背景看到上一页，**必须设置 `opaque = false`**！
- **避免首尾帧白屏闪动**: 除非设置了 `opaque = false`，请确保页面根节点显式绘制背景色（如 `Modifier.background(MaterialTheme.colorScheme.surface)`），并将自定义转场声明为顶层 `val` 或用 `remember` 缓存。
- **切勿保存 `OpalusLayerScope` 引用**: 该接收者对象在每帧都会被原地复用重置，只可在回调块内同步读写，不可存储到外部变量。
- **背景缩放保护（`scaleCoveredPage`）**: 将 `scaleCoveredPage = false` 时，即使 `background {}` 写入了 `scale`，底层缩放也会被锁定为 `1f`。

### 第 7 步 · 3 套可直接复制的实战配方

```kotlin
// Recipe 1: Diagonal Tilt-Reveal (interactive right swipe)
val TiltRevealTransition = opalusTransition {
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    exitMotion = opalusSpring(durationMillis = 380, bounce = 0.0)
    foreground {
        val t = 1f - progress
        translationX = width * 0.85f * t
        rotationZ = 9f * t
        scale = 1f - 0.12f * t
        cornerRadius = (28f * t).dp
    }
    background {
        scale = 1f - 0.06f * coveredProgress
        alpha = 1f - 0.22f * coveredProgress
        blur = (6f * coveredProgress).dp
    }
    gesture {
        direction = SwipeDirection.End
        threshold = 0.30f
    }
}

// Recipe 2: 3D Page Flip (Y-axis rotation with midpoint alpha handoff)
val Flip3DTransition = opalusTransition {
    motion = tween(480, easing = OpalusMotionCurves.IosPush)
    foreground {
        rotationY = 90f * (1f - progress)
        alpha = if (progress < 0.5f) 0f else ((progress - 0.5f) * 2f)
        scale = 0.92f + 0.08f * progress
    }
    background {
        rotationY = -90f * coveredProgress
        alpha = if (coveredProgress > 0.5f) 0f else (1f - coveredProgress * 2f)
        scale = 1f - 0.08f * coveredProgress
    }
    gesture {
        direction = SwipeDirection.End
        threshold = 0.35f
    }
}

// Recipe 3: Translucent Blur Curtain (keeps previous page visible & blurred)
val BlurCurtainTransition = opalusTransition {
    motion = opalusSpring(durationMillis = 440, bounce = 0.05)
    opaque = false
    foreground {
        val t = 1f - progress
        translationY = height * 0.35f * t
        scale = 0.94f + 0.06f * progress
        alpha = progress
        cornerRadius = (24f * t).dp
    }
    background {
        blur = (14f * coveredProgress).dp
        scale = 1f - 0.04f * coveredProgress
    }
    gesture {
        direction = SwipeDirection.Down
        threshold = 0.25f
    }
}
```

## 自定义转场 DSL 全参数速查表

### `OpalusTransitionBuilder` (`opalusTransition { ... }`)

属性 / 方法 | 类型 | 默认值 | 说明
---|---|---|---
`motion` | `FiniteAnimationSpec<Float>` | `spring()` | 驱动 `progress` 从 `0f -> 1f` 的入场动画规格（未设 `exitMotion` 时同时用于退场）。
`exitMotion` | `FiniteAnimationSpec<Float>?` | `null` | 可选独立退场动画规格（`1f -> 0f`）。
`renderer` | `OpalusTransitionRenderer?` | `null` | 可选自定义绘制包装器（用于遮罩、裁切等）。
`scaleCoveredPage` | `Boolean` | `true` | 为 `false` 时强制背景页缩放为 `1f`。
`opaque` | `Boolean` | `true` | 半透明覆盖页需设为 `false` 以保持底层页面可见。
`foreground(block)` | `OpalusLayerScope.() -> Unit` | `null` | 顶层前景页逐帧 GPU 变换回调。
`background(block)` | `OpalusLayerScope.() -> Unit` | `null` | 底层被覆盖页逐帧 GPU 变换回调。
`gesture(block)` | `OpalusGestureSpec.() -> Unit` | Default | 配置手势方向、提交阈值、触发区域、命中边界与打断规则。

### `OpalusLayerScope` Properties

属性 | 类型 | 单位 / 范围 | 每帧重置值 | 说明
---|---|---|---|---
`state` | `OpalusTransitionState` | Read-only | Current layer | 完整转场状态对象。
`progress` | `Float` | `0f..1f` | Read-only | 前景进度（`0f` 离场，`1f` 呈现）。
`coveredProgress` | `Float` | `0f..1f` | Read-only | 背景被覆盖进度（`0f` 露出，`1f` 被覆盖）。
`gestureProgress` | `Float` | `0f..1f` | Read-only | 实时交互退场比例。
`isExiting` | `Boolean` | `true/false` | Read-only | 提交返回或出栈后为 `true`。
`width` / `height` | `Float` | Pixels | Layer size | 当前图层像素宽高。
`density` | `Float` | px/dp | Screen density | 屏幕密度，用于将自定义 `Dp` 转为像素。
`translationX` / `Y` | `Float` | Pixels | `0f` | 水平 / 垂直像素偏移。
`scale` | `Float` | Multiplier | `1f` | 等比缩放倍率（同时作用于 `scaleX` 与 `scaleY`）。
`alpha` | `Float` | `0f..1f` | `1f` | 图层透明度（自动限幅 `0f..1f` 并自动开启离屏合成）。
`rotationX` / `Y` / `Z` | `Float` | Degrees | `0f` | 绕 X / Y / Z 轴旋转角度（度）。
`cornerRadius` | `Dp` | `>= 0.dp` | `0.dp` | 动态圆角裁切半径（大于 `0.dp` 时自动启用裁切）。
`blur` | `Dp` | `>= 0.dp` | `0.dp` | GPU 边界钳位模糊半径（自动启用离屏合成）。

### `OpalusGestureSpec` & `OpalusGestureInterruption`

属性 | 类型 | 默认值 | 说明
---|---|---|---
`direction` | `SwipeDirection` | `SwipeDirection.End` | 手势返回方向：`End` / `Start` / `Down` / `Up`。
`threshold` | `Float?` | `null` | 松手提交返回所需的进度阈值（`0f..1f`）。
`region` | `BackGestureRegion` | `Anywhere` | 手势起手区域（`Anywhere`、`LeadingEdge` 或 `HandleOnly`）。
`scrollHandoff` | `OpalusScrollHandoff` | `AtRestOnly` | 纵向列表触顶/触底接管策略（`AtRestOnly`、`Continuous` 或 `Disabled`）。
`reference` | `GestureReference` | `GestureReference.Host` | `Host` 相对固定视口测距；`MovingLayer` 跟随移动图层测距。
`bounds` | `((Float, Rect, Boolean) -> Rect)?` | `null` | 可选动态手势命中热区回调 `(progress, hostRect, isRtl) -> Rect`。
`interruption` | `OpalusGestureInterruption` | `Always`（`0f..1f`） | 控制手势与 Android 预测性返回的中途打断策略：支持各阶段可空允许区间（`enteringRange` / `exitingRange` / `reboundingRange`，传 `null` 即禁止该阶段）、进度基准 `progressBasis`（默认 `OpalusInterruptionProgressBasis.Time`，可选 `Visual`）、快捷边界工厂 `blockMargins(...)` 以及自定义比较回调 `shouldAllow: ((OpalusInterruptionContext) -> Boolean)?`（`OpalusGestureInterruption.custom { ... }`）。
`mode` | `OpalusGestureMode?` | `null` | 可选单转场手势模式覆写。

所有内置预设与自定义 `opalusTransition` 都会在 `OpalusTransitionState` 与 `OpalusInterruptionContext` 上同时提供**时间进度遥测**（`timeProgress`、`elapsedDurationMillis`、`totalDurationMillis`、`durationScale`，并遵循系统 `MotionDurationScale`）与按当前阶段归一化到 `0f..1f` 的**视觉进度**（`visualProgress`）。例如使用 `OpalusGestureInterruption.blockMargins(exitEnd = 0.2f, basis = OpalusInterruptionProgressBasis.Visual)` 即可在关闭动画视觉进度尾部 20% 拒绝手势拉动返回，或通过 `OpalusGestureInterruption.custom { ctx -> ... }` 自由比较各维度进度。在 Android 端，被拦截的预测性返回与系统返回提交会由 `OpalusNavDisplay` / `OpalusTransitionHostState.shouldConsumeSystemBack()` 安全吞掉，不会误退到桌面。

### Physics Helpers: `opalusSpring`, `OpalusMotionCurves`, `OpalusMotionSprings`

- `opalusSpring(durationMillis: Int = 420, bounce: Double = 0.0, visibilityThreshold: Float = 0.002f): SpringSpec<Float>` — SwiftUI 风格感知弹簧工厂，将直观的 `(durationMillis, bounce)` 自动换算为 Compose 弹簧参数。
- `OpalusMotionCurves.IosPush` / `IosPushReversed` — 归一化指数衰减曲线（`400ms`，`τ = 61ms`），零缓入延迟，首帧即刻响应。
- `OpalusMotionSprings` — 内置校准弹簧预设：`Standard`、`PushRelease`、`ZoomFlight`、`ZoomCoveredReturn`、`ZoomTracking`、`ZoomRebound`、`ZoomLanding`、`Page`。
