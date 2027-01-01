---
title: Opalus UI Compose
description: Material You 设计系统与 iOS 26/27 流体玻璃跨平台 Compose 组件库。
---

Opalus UI Compose 融合了 Material Design 3 的人机交互规范与 Apple HIG 的流体玻璃光学美学。专为 Compose Multiplatform 打造，零 JNI 开销、纯 Kotlin 跨平台编译，并基于 SkSL 着色器提供硬件级光学折射与物理动效。所有演示区均运行预编译的真实 Compose WebAssembly 组件。

在演示区切换 **流体（Liquid）**、**磨砂（Frosted）** 和 **纯色（Solid）**，再点下方色块比较五种背景。

<div class="compose-demo" style="height: 260px"><iframe src="../compose/index.html?id=button&amp;lang=zh" title="LiquidButton" loading="lazy"></iframe></div>

```kotlin
var count by remember { mutableIntStateOf(0) }
LiquidButton(onClick = { count++ }) {
    Text("点击了 $count 次")
}
```

## 核心模块概览

模块 | 标签 | 说明
---|---|---
`opalus-ui-liquid` | `iOS 27 HIG` | 全套流体玻璃控件、悬浮式标签栏（三重背景物理采样、3D 凸透镜放大折射、色散光晕与 `ClipOp.Difference` 零重影裁切）、三档画质、自动预热与原生 `AppleNative` 触觉马达系统。
**Liquid Metaball Group** | `iOS 27` | 对齐 SwiftUI `GlassEffectContainer` 的状态与修饰符流体液滴融合系统，支持顺序无关 C∞ SDF 平滑并集、防膨胀法线门控与 Union-Find 空间聚类融合。
`opalus-ui-core` | `Async Surface` | 基于协程驱动的异步模态弹窗架构（`SurfaceHost` / `useSurface()`），彻底告别状态提升与 `remember { mutableStateOf }` 样板代码，直接在挂起函数中唤起提示框、确认框与自定义插槽弹窗。

## 核心架构支柱

### 01 · 零重影裁切
采用反向几何差集裁切（`ClipOp.Difference`），彻底消除透明水滴滑过标签文字时的灰边与重影。

### 02 · 3D 光学透镜
在动态滚动背景上实时进行物理折射、液面凸透镜放大、45° 斜向镜面高光与色散渲染。

### 03 · 阻尼流体物理
精准速度追踪与临界阻尼弹簧动画，呈现自然拉伸、压缩、边界橡皮筋阻力与惯性回弹。

### 04 · 原生马达与三档画质
内置 iOS UIKit Taptic Engine 与免权限 Android `View.performHapticFeedback`（默认 `AppleNative`），支持 `Liquid` / `Frosted` / `Solid` 三档画质与单进程自动着色器预热。

## 快速导航

- [安装与 Gradle 配置](./installation/) — Kotlin `2.5.0`、Compose Multiplatform `1.13.0` 与 5 大平台支持矩阵。
- [流体玻璃系统](./guides/liquid-glass/) — `LiquidTheme`、`LiquidBackdropBox`、光学管线、`LiquidGlassVariant`、`LiquidRenderQuality` 与 `LiquidGlassPrewarm`。
- [原生触觉马达系统](./guides/haptics/) — SwiftUI 17+ `Weight` / `Flexibility` / `intensity`、全部 30 项 `LiquidHapticSource` 映射与 `Modifier.liquidSensoryFeedback`。
- [同心圆角与滚动边缘效果](./guides/layout-effects/) — `ConcentricRoundedShape` 与 `Modifier.liquidScrollEdgeEffect`。
- [异步弹窗与 SurfaceHost](./guides/surface-dialogs/) — `SurfaceHost`、`useSurface()`、`controller.dialogs` 与 M3 插槽组件。
- [组件文档总览](./components/buttons-and-actions/) — 浏览按功能划分的 8 大分类、共 47 个组件。

- **[转场与动画系统](transitions/overview/)**：17 种内置 iOS / Material 3 / 景深 / 模糊 / 卡片展开物理转场、`opalusTransition {}` 自定义转场 DSL、交互式手势返回与 Handoff 交接，以及 Jetpack Navigation 3 桥接（`OpalusNavDisplay`）。
