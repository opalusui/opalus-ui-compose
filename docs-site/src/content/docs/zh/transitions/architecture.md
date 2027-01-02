---
title: "系统架构与 Nav3 桥接原理"
description: "深入解析 OpalusTransitionHost 核心架构、TransitionPhase 有限状态机、手势路由优先级管线与 Jetpack Navigation 3 桥接（OpalusNavDisplay）工作原理。"
---

## 1. 三层系统架构图

Opalus UI 将 **路由栈所有权**（你的自定义列表或 Jetpack Navigation 3）、**视觉图层合成器**（`OpalusTransitionHost`）以及 **逐帧 GPU 物理引擎**（`SlideTransitionEngine`、`ZoomPhysicsEngine`、`OpalusCustomMotion`）彻底解耦。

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

### 各模块职责边界

模块 / 包名 | 核心公开类型 | 核心职责
---|---|---
`opalus-ui-core` · `...ui.animation` | `OpalusPageTransition`, `OpalusPageTransitions`, `OpalusMotionCurves`, `OpalusMotionSprings`, `opalusSpring`, `OpalusZoomTransitionOptions`, `OpalusZoomDismissPhysics` | 不可变转场配置模型、17 种校准物理预设与弹簧/衰减曲线定义。
`opalus-ui-core` · `...ui.navigation` | `OpalusTransitionHost`, `OpalusTransitionEntry`, `opalusTransition`, `OpalusLayerScope`, `opalusSwipeBack`, `excludeSwipeBack`, `opalusMatchedTransitionSource`, `opalusTransitionHandoff`, `LocalOpalusTransition` | 路由无关图层合成器、手势与嵌套滚动协调、源元素锚点注册表与自定义转场 DSL。
`opalus-ui-adapter-nav3` · `...adapter.nav3` | `OpalusNavDisplay`, `OpalusNav3Metadata`, `OpalusNav3Transitions` | 零样板代码桥接 Jetpack Navigation 3（`NavEntry` / `SceneStrategy`）与系统预测性返回到 `OpalusTransitionHost`。

## 2. TransitionPhase 有限状态机工作原理

`OpalusTransitionHost` 为栈中每个页面维护一个以 `LayerKey(contentKey, occurrence)` 为键的 `LayerRecord`。正在退出的图层会保持挂载直到退场动画彻底结束，确保被覆盖页面完整保留滚动状态，并支持任意阶段的手势打断与重抓。

<div class="opalus-diagram">
<svg viewBox="0 0 760 192" role="img" aria-label="TransitionPhase 有限状态机工作原理图" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="20" y="76" width="106" height="44" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="73" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Entering</text>

  <rect x="176" y="76" width="106" height="44" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)" stroke-width="2"/>
  <text x="229" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Entered</text>

  <rect x="336" y="24" width="110" height="44" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="391" y="51" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Dragging</text>

  <rect x="336" y="132" width="110" height="44" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="391" y="159" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Cancelling</text>

  <rect x="504" y="76" width="100" height="44" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="554" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Exiting</text>

  <rect x="642" y="76" width="98" height="44" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="691" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Settling</text>

  <line x1="126" y1="98" x2="172" y2="98" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <text x="149" y="82" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">progress -> 1</text>

  <path d="M 282 84 Q 308 46 332 46" fill="none" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <text x="292" y="42" text-anchor="middle" font-size="9.5" fill="var(--sl-color-accent-high)">手势拖拽 / 飞行重抓</text>

  <line x1="391" y1="68" x2="391" y2="128" stroke="var(--sl-color-gray-3)" stroke-width="1.6" marker-end="url(#op-arrow-muted)"/>
  <text x="444" y="114" text-anchor="start" font-size="9" fill="var(--sl-color-gray-2)">未达阈值或被拦截</text>

  <path d="M 336 154 Q 260 154 229 124" fill="none" stroke="var(--sl-color-gray-3)" stroke-width="1.6" marker-end="url(#op-arrow-muted)"/>

  <path d="M 446 46 Q 486 46 520 74" fill="none" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <line x1="282" y1="98" x2="500" y2="98" stroke="var(--sl-color-accent)" stroke-width="1.5" stroke-dasharray="4 3" marker-end="url(#op-arrow)"/>
  <text x="498" y="44" text-anchor="middle" font-size="9.5" fill="var(--sl-color-accent-high)">提交返回 / Pop</text>

  <line x1="604" y1="98" x2="638" y2="98" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <text x="621" y="85" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Zoom 卡片落位</text>

  <path d="M 73 76 Q 73 16 332 34" fill="none" stroke="var(--sl-color-accent)" stroke-width="1.2" stroke-dasharray="4 3" marker-end="url(#op-arrow)"/>
  <text x="215" y="18" text-anchor="middle" font-size="9.5" fill="var(--sl-color-gray-2)">支持在动画中途随时打断接管（OpalusGestureInterruption）</text>

  <text x="691" y="142" text-anchor="middle" font-size="9.5" fill="var(--sl-color-gray-2)">移除图层</text>

</svg>
</div>

状态枚举 | 语义说明
---|---
`TransitionPhase.Entering` | 新推入页面正在从 `progress = 0f` 向 `1f` 推进。
`TransitionPhase.Entered` | 完全静止在顶层（`progress == 1f`，`isRunning == false`）。
`TransitionPhase.Dragging` | 正由用户拖拽、嵌套滚动交接或系统预测性返回手势实时驱动。
`TransitionPhase.Cancelling` | 手势松手未达阈值（或在 `WillCommit` 中被拦截），正在弹性回弹至 `1f`。
`TransitionPhase.Exiting` | 已提交返回或路由出栈，正在执行退场动画直至 `0f` 后移除。
`TransitionPhase.Settling` | Zoom 卡片已视觉落位回源锚点，底层背景缩放正在完成最后收尾。

## 3. 手势与输入路由工作原理

<div class="opalus-diagram">
<svg viewBox="0 0 760 116" role="img" aria-label="手势与输入路由优先级管线图" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="12" y="24" width="136" height="68" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)"/>
  <text x="80" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">1. 指针 / 系统返回输入</text>
  <text x="80" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">触摸 · 鼠标 · 系统预测返回</text>
  <line x1="148" y1="58" x2="162" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="166" y="24" width="136" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="234" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">2. excludeSwipeBack()</text>
  <text x="234" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Initial 阶段登记排除指针</text>
  <line x1="302" y1="58" x2="316" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="320" y="24" width="136" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="388" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">3. opalusTransitionHandoff</text>
  <text x="388" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">可选交接（画中画/悬浮窗）</text>
  <line x1="456" y1="58" x2="470" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="474" y="24" width="136" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)"/>
  <text x="542" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">4. opalusSwipeBack + 嵌套滚动</text>
  <text x="542" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">滑动/2D缩放/列表到顶衔接</text>
  <line x1="610" y1="58" x2="624" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="628" y="24" width="120" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.6"/>
  <text x="688" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">5. BackGestureController</text>
  <text x="688" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">派发生命周期事件与 WillCommit 拦截</text>

</svg>
</div>

在 `OpalusTransitionHost` 上挂载修饰符时，请按优先级顺序安装：`Modifier.opalusTransitionHandoff(...)` 必须位于 `Modifier.opalusSwipeBack()` **之前**。对于内部需要独占水平拖拽的子控件（如滑块、色盘、画板），附加 `Modifier.excludeSwipeBack()` 即可在 `PointerEventPass.Initial` 阶段把该指针 ID 登记为排除项。

## 4. Navigation 3 桥接（`OpalusNavDisplay`）与 `transitionSpec` 优先级

`OpalusNavDisplay` 将 Jetpack Navigation 3 的 `backStack`、`entryProvider` 和 `entryDecorators` 无缝映射为 `OpalusTransitionEntry` 列表，并自动注册 `NavigationEventHandler`，将 Android 系统预测性返回手势的实时进度注入 `externalBackProgress`。

```text
Transition Resolution Precedence (highest -> lowest):
1. transitionSpec(from: T?, to: T)             // Route-pair dynamic override (supports replace & push)
2. OpalusNav3Metadata / entry.transition       // Per-destination metadata or entry transition
3. OpalusTransitionHost / OpalusNavDisplay     // Global fallback (default: OpalusPageTransitions.Ios.Push)
```

### 实机演示：动态路由对 `transitionSpec`

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionDynamicSpec&amp;lang=zh" title="Dynamic transitionSpec Demo" loading="lazy"></iframe></div>

### Jetpack Navigation 3 完整接入示例

```kotlin
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNav3Metadata
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.navigation.OpalusGestureMode
import io.github.opalusui.opalus.ui.navigation.opalusSwipeBack

OpalusNavDisplay(
    backStack = backStack,
    onBack = { if (backStack.size > 1) backStack.removeLast() },
    transition = OpalusPageTransitions.Ios.Push,
    transitionSpec = { from, to ->
        when {
            to is Route.Settings -> OpalusPageTransitions.Material3.SharedAxisZ
            to is Route.PlayerModal -> OpalusPageTransitions.VerticalDepthPush
            else -> null // fall back to entry metadata or default transition
        }
    },
    gesturesEnabled = true,
    gestureMode = OpalusGestureMode.Hybrid,
    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
    entryProvider = entryProvider {
        entry<Route.Home> { HomeScreen() }
        entry<Route.Detail>(
            metadata = OpalusNav3Metadata.transition(
                transition = OpalusPageTransitions.Ios.Zoom,
                sourceId = "hero-card",
            )
        ) { DetailScreen() }
    },
)
```

### 快捷重载：零样板 `OpalusNavDisplay`（推荐业务首选）

`opalus-ui-adapter-nav3` 提供官方快捷重载，将业务侧反复手写的 4 块胶水代码收口进同一声明：

1. **省掉手动拼 `NavEntry`**：通过 `contentKey`、`entryMetadata` 和尾随 `content: @Composable (T) -> Unit` 自动封装 `NavEntry`。
2. **默认自带 `opalusSwipeBack()`**：只要有效手势开启且 `gestureMode` 允许 Opalus 手势（`Hybrid` / `OpalusOnly`），自动附加 `.opalusSwipeBack()`（可通过 `attachSwipeBack = false` 关闭以便自定义参数）。
3. **统一返回拦截守卫 `onDismissRequest`**：同时收口系统返回 `onBack` 与侧滑提交 `OpalusBackGestureEvent.WillCommit`（自动调用 `event.cancel()` 后交由同一回调决定是否执行 `proceed()`），无需把未保存弹窗逻辑写两遍。
4. **嵌套宿主自动感知遮挡**：`disableGesturesWhenCovered = true`（默认）自动读取 `LocalOpalusAboveTransition.current == null` 与 `gesturesEnabled` 做逻辑与，多层嵌套 `OpalusNavDisplay` 时不会出现下层误触侧滑。

```kotlin
OpalusNavDisplay(
    backStack = backStack,
    onBack = { if (backStack.size > 1) backStack.removeLast() },
    onDismissRequest = { top, proceed ->
        if (top is Route.Editor && hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            proceed()
        }
    },
    contentKey = { it.key },
    entryMetadata = { route ->
        if (route is Route.Detail) OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Zoom) + OpalusNav3Metadata.source(route.sourceId)
        else emptyMap()
    },
) { route ->
    when (route) {
        Route.Home -> HomeScreen()
        is Route.Detail -> DetailScreen(route)
        is Route.Editor -> EditorScreen(route)
    }
}
```

新增快捷参数说明：

参数 | 类型 | 默认值 | 说明
---|---|---|---
`attachSwipeBack` | `Boolean` | `true` | 当手势启用且 `gestureMode` 允许 Opalus 手势时，自动在宿主 `modifier` 上附加 `.opalusSwipeBack()`。
`disableGesturesWhenCovered` | `Boolean` | `true` | 自动读取 `LocalOpalusAboveTransition.current == null`，在嵌套宿主被上层页面覆盖时自动禁用本层手势。
`onDismissRequest` | `((top: T, proceed: () -> Unit) -> Unit)?` | `null` | 统一拦截系统返回与 `WillCommit` 侧滑提交；确认放行时调用 `proceed()`。
`contentKey` | `(T) -> Any` | `{ it }` | 映射每个路由对应的 `NavEntry.contentKey`。
`entryMetadata` | `(T) -> Map<String, Any>` | `{ emptyMap() }` | 按路由返回 `NavEntry.metadata`（如 `OpalusNav3Metadata.transition(...) + OpalusNav3Metadata.source(...)`）。
`content` | `@Composable (T) -> Unit` | 必填 | 尾随页面内容渲染 lambda，自动包裹为 `NavEntry`。

## 5. 核心 API 与完整参数表

### `OpalusTransitionHost` (`opalus-ui-core` · `io.github.opalusui.opalus.ui.navigation`)

```kotlin
@Composable
fun <T : Any> OpalusTransitionHost(
    entries: List<OpalusTransitionEntry<T>>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    transition: OpalusPageTransition = OpalusPageTransitions.Ios.Push,
    transitionSpec: ((from: T?, to: T) -> OpalusPageTransition?)? = null,
    gesturesEnabled: Boolean = true,
    durationScale: Float = 1f,
    onBackProgress: ((Float) -> Unit)? = null,
    onGestureEvent: ((OpalusBackGestureEvent) -> Unit)? = null,
    externalBackProgress: Float? = null,
    gestureMode: OpalusGestureMode = OpalusGestureMode.Hybrid,
    stackSnapshot: () -> List<Any> = { entries.map { it.key } },
)
```

参数 | 类型 | 默认值 | 说明
---|---|---|---
`entries` | `List<OpalusTransitionEntry<T>>` | Required | 从根页（索引 0）到栈顶有序排列的页面条目列表。
`onBack` | `() -> Unit` | Required | 当交互返回提交或触发返回操作时回调，应用层在此弹出栈顶。
`modifier` | `Modifier` | `Modifier` | 宿主修饰符；在此附加 `.opalusSwipeBack()` 及可选 `.opalusTransitionHandoff(...)`。
`transition` | `OpalusPageTransition` | `OpalusPageTransitions.Ios.Push` | 默认转场预设（当 `transitionSpec` 和 `entry.transition` 均未指定时生效）。
`transitionSpec` | `((from: T?, to: T) -> OpalusPageTransition?)?` | `null` | 最高优先级动态转场选择器，接收前驱路由 `from` 与目标路由 `to`，同时支持推入与同层替换。
`gesturesEnabled` | `Boolean` | `true` | 是否启用当前宿主的交互式手势返回总开关。
`durationScale` | `Float` | `1f` | 动画时长缩放倍率（如 `3f` 用于慢动作调试）。
`onBackProgress` | `((Float) -> Unit)?` | `null` | 实时回调交互返回进度（`0f..1f`）。
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | 接收完整手势生命周期事件；可在 `WillCommit` 中调用 `event.cancel()` 拦截返回。
`externalBackProgress` | `Float?` | `null` | 系统预测性返回手势进度（`0f..1f`），非系统手势期间为 `null`。
`gestureMode` | `OpalusGestureMode` | `OpalusGestureMode.Hybrid` | 控制手势归属模式：`Hybrid` / `SystemOnly` / `OpalusOnly` / `Disabled`。
`stackSnapshot` | `() -> List<Any>` | `{ entries.map { it.key } }` | 同步读取最新栈键快照，防止在下次重组前发生重复出栈。

### `OpalusTransitionEntry<T : Any>`

参数 | 类型 | 默认值 | 说明
---|---|---|---
`key` | `T` | Required | 逻辑路由键，传入 `transitionSpec` 并暴露于 `OpalusTransitionState.key`。
`contentKey` | `Any` | `key` | 稳定的组合槽位标识，保持不变可避免页面重建并保留滚动位置。
`transition` | `OpalusPageTransition?` | `null` | 单页级转场覆写（`transitionSpec` 返回 `null` 时使用）。
`sourceId` | `Any?` | `null` | 源元素锚点 ID，用于匹配 `Modifier.opalusMatchedTransitionSource(id)` 触发卡片形变。
`fallback` | `VirtualZoomAnchor?` | `null` | 当源卡片已滚出屏幕时的归一化虚拟落点 `(x, y, scale)`。
`content` | `@Composable () -> Unit` | Required | 目标页面 Composable 内容。

### `OpalusNavDisplay` (`opalus-ui-adapter-nav3` · `io.github.opalusui.opalus.ui.adapter.nav3`)

参数 | 类型 | 默认值 | 说明
---|---|---|---
`backStack` | `List<T>` | Required | Navigation 3 回退栈（从根页到栈顶）。
`onBack` | `() -> Unit` | `{}` | 弹出 `backStack` 栈顶条目的回调。
`modifier` | `Modifier` | `Modifier` | 传递给内部 `OpalusTransitionHost` 的修饰符。
`entryDecorators` | `List<NavEntryDecorator<T>>` | `listOf(rememberSaveableStateHolderNavEntryDecorator())` | Nav3 装饰器列表，默认保留 `rememberSaveable` 状态。
`transition` | `OpalusPageTransition` | `OpalusPageTransitions.Ios.Push` | 默认转场预设。
`transitionSpec` | `((from: T?, to: T) -> OpalusPageTransition?)?` | `null` | 动态路由对转场覆写回调。
`gesturesEnabled` | `Boolean` | `true` | 是否启用交互返回手势。
`durationScale` | `Float` | `1f` | 全局动画时长缩放倍率。
`onBackProgress` | `((Float) -> Unit)?` | `null` | 实时返回进度回调。
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | 交互手势生命周期事件回调。
`gestureMode` | `OpalusGestureMode` | `OpalusGestureMode.Hybrid` | 控制系统预测性返回与 Opalus 手势的协作模式。
`entryProvider` | `(key: T) -> NavEntry<T>` | Required | 将路由键解析为 `NavEntry` 的提供器。

### `OpalusNav3Metadata` & `LocalOpalus*` CompositionLocals

- `OpalusNav3Metadata.transition(transition: OpalusPageTransition, sourceId: Any? = null, fallback: VirtualZoomAnchor? = null): Map<String, Any>` — 为 Nav3 `NavEntry` 附加转场配置及可选源锚点元数据。
- `LocalOpalusTransition` (`OpalusTransitionState?`) — 当前页面的可观察转场状态（`progress`、`coveredProgress`、`gestureProgress`、`visualProgress`、`timeProgress`、`elapsedDurationMillis`、`totalDurationMillis`、`durationScale`、`phase`、`isExiting`、`isDragging`、`isRunning`、`velocity`、`sourceBounds`、`toInterruptionContext()`）。
- `LocalOpalusAboveTransition` (`OpalusTransitionState?`) — 直接覆盖在当前页面之上的上层页面状态（未被覆盖时为 `null`）。
- `LocalOpalusNavigationState` (`OpalusNavigationState?`) — 整栈状态（`top`、`depth`、`isRunning`、`isInteractionBlocked`、`canInterruptTop`、`get(index)`）。
- `OpalusTransitionHostState` / `rememberOpalusTransitionHostState()` — 可选宿主状态句柄，提供 `navigation`、`topTransition`、`canInterruptTop` 与 `shouldConsumeSystemBack()`，供 `OpalusNavDisplay` 及自定义宿主在 Android 系统返回提交时统一执行 `OpalusGestureInterruption` 拦截且不退出应用。
- `Modifier.opalusTransitionClickable(onClick: () -> Unit)` — 防重入点击修饰符：在转场进行中或页面被上层覆盖时自动屏蔽误触，同时避免桌面端鼠标点击触发意外焦点滚动。
