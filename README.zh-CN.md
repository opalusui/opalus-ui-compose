<p align="center">
  <img src="assets/compose-cube.svg" width="72" height="72" alt="Opalus UI Compose" />
</p>

<h1 align="center">Opalus UI Compose</h1>

<p align="center">
  <strong>面向 Compose Multiplatform 的 iOS 26/27 流体玻璃（Liquid Glass）与 SwiftUI 对齐 UI 组件库</strong>
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.zh-CN.md"><strong>简体中文</strong></a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.he.md">עברית</a> ·
  <a href="README.fr.md">Français</a>
</p>

<p align="center">
  <a href="https://opalusui.github.io/opalus-ui-compose/zh/"><img src="https://img.shields.io/badge/文档-官方网站-4285F4?style=flat-square" alt="官方文档" /></a>
  <a href="https://central.sonatype.com/artifact/io.github.opalusui/opalus-ui-liquid"><img src="https://img.shields.io/badge/Maven%20Central-0.5.0-007ec6?style=flat-square" alt="Maven Central 0.5.0" /></a>
  <a href="https://github.com/opalusui/opalus-ui-compose/releases"><img src="https://img.shields.io/badge/Release-v0.5.0-2ea44f?style=flat-square" alt="GitHub Release" /></a>
  <img src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat-square" alt="Kotlin 2.5.0" />
  <img src="https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?style=flat-square" alt="Compose Multiplatform 1.13.0" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow?style=flat-square" alt="MIT License" /></a>
</p>

---

**Opalus UI Compose** 是 Opalus UI 的 Compose Multiplatform 版本，将 Material Design 3 的工程体验与 Apple Human Interface Guidelines（iOS 26/27）流体玻璃光学表现融为一体。基于纯 Kotlin Multiplatform 与 SkSL 硬件加速构建，提供 **47+ 组件**、协程驱动的异步 Surface 系统、阻尼弹簧物理动效与原生平台触感反馈，全面支持 **Android、iOS、Desktop、JS 与 WebAssembly (WasmJs)**。

---

## 官方文档与在线交互演示

官方文档网站的每一个组件页面都内置了**实时可交互的 Compose Multiplatform (WasmJs) 演示**，支持在线切换 `Liquid`（流体）、`Frosted`（磨砂）、`Solid`（纯色）三档画质并实时对比不同背景效果。

- **官方文档站点**：https://opalusui.github.io/opalus-ui-compose/zh/
- **多语言文档**：[English](https://opalusui.github.io/opalus-ui-compose/) · [简体中文](https://opalusui.github.io/opalus-ui-compose/zh/) · [日本語](https://opalusui.github.io/opalus-ui-compose/ja/) · [한국어](https://opalusui.github.io/opalus-ui-compose/ko/)
- **安装与配置**：[安装指南](https://opalusui.github.io/opalus-ui-compose/zh/installation/)
- **核心系统指南**：
  - [流体玻璃系统](https://opalusui.github.io/opalus-ui-compose/zh/guides/liquid-glass/) — `LiquidTheme`、`LiquidBackdropBox`、光学管线、`LiquidGlassVariant`、`LiquidRenderQuality` 与 `LiquidGlassPrewarm`
  - [原生马达触感系统](https://opalusui.github.io/opalus-ui-compose/zh/guides/haptics/) — `AppleNative` 默认策略、SwiftUI 风格 `Modifier.liquidSensoryFeedback` 与 `ProvideLiquidHaptics`
  - [同心圆角与滚动边缘效果](https://opalusui.github.io/opalus-ui-compose/zh/guides/layout-effects/) — `ConcentricRoundedShape` 与 `Modifier.liquidScrollEdgeEffect`
  - [异步弹窗与 SurfaceHost](https://opalusui.github.io/opalus-ui-compose/zh/guides/surface-dialogs/) — `SurfaceHost`、`useSurface()` 与协程弹窗调用体系

---

## 核心特性

- **3D 光学流体玻璃**：实时 SkSL 折射、弯液面放大、45° 对角高光倒角、色散效果，以及基于 `ClipOp.Difference` 的零重影镂空。
- **流体融球融合（Metaball Fusion）**：对齐 SwiftUI `GlassEffectContainer` 的 State & Modifier 液滴融合体系，支持顺序无关的 C∞ SDF 平滑并集与空间聚类。
- **三档渲染画质**：支持在 `Liquid`（完整着色器光学）、`Frosted`（轻量磨砂）与 `Solid`（零着色器纯色回退）之间无缝切换，内置进程级自动着色器预热。
- **开箱即用的原生触感**：内置 iOS UIKit Taptic Engine 与零权限 Android `View.performHapticFeedback`（默认 `AppleNative`），支持 SwiftUI 风格单组件精细配置（`Weight`、`Flexibility`、`intensity`）与全局策略覆写。
- **协程驱动的异步 Surface 系统（`opalus-ui-core`）**：通过挂起函数直接弹出警告框、确认对话框、底部面板、弹出卡片、菜单及解耦选择器（如 `surface.showLiquidAlert(...)`、`surface.showLiquidDatePicker(...)`），彻底告别样板 `mutableStateOf` 状态提升。
- **阻尼弹簧物理**：精细速度追踪、拉伸挤压形变（Morph）、即时按压高亮与边缘橡皮筋回弹。

---

## 平台支持矩阵

| 平台 | Target | 状态 |
| :--- | :--- | :--- |
| **Android** | `androidTarget` (API 24+) | 已支持 |
| **iOS** | `iosArm64`、`iosSimulatorArm64` | 已支持 |
| **Desktop** | `jvm("desktop")`（Windows / macOS / Linux） | 已支持 |
| **Web (JS)** | `js(IR)` Browser | 已支持 |
| **Web (WasmJs)** | `wasmJs` Browser | 已支持 |

---

## 组件总览（47 个组件）

| 分类 | 组件列表 | 文档 |
| :--- | :--- | :--- |
| **按钮与操作** | `LiquidButton`、`LiquidIconButton`、`LiquidEditButton`、`LiquidPasteButton`、`LiquidLink`、`LiquidShareLink`、`LiquidControlGroup`、`LiquidMenu`、`LiquidContextMenu` | [分类总览](https://opalusui.github.io/opalus-ui-compose/zh/components/buttons-and-actions/) |
| **文本与搜索** | `LiquidTextField`、`LiquidSecureField`、`LiquidTextEditor`、`LiquidSearchBar` | [分类总览](https://opalusui.github.io/opalus-ui-compose/zh/components/text-and-search/) |
| **选择与输入** | `LiquidToggle`、`LiquidSlider`、`LiquidStepper`、`LiquidPicker`、`LiquidSegmentedControl`、`LiquidChip`、`LiquidDatePicker`、`LiquidColorPicker` | [分类总览](https://opalusui.github.io/opalus-ui-compose/zh/components/selection-and-input/) |
| **导航与工具栏** | `LiquidTabBar`、`LiquidTabSearchOrb`、`LiquidNavigationSplitView`、`LiquidNavigationBar`、`LiquidFloatingToolbar` | [分类总览](https://opalusui.github.io/opalus-ui-compose/zh/components/navigation-and-toolbars/) |
| **列表与容器** | `LiquidList`、`LiquidSwipeActionsRow`、`LiquidTable`、`LiquidDisclosureGroup`、`LiquidGroupBox`、`LiquidLabeledContent`、`LiquidContentUnavailableView` | [分类总览](https://opalusui.github.io/opalus-ui-compose/zh/components/lists-and-containers/) |
| **状态指示** | `LiquidProgressView`、`LiquidGauge`、`LiquidBadge`、`LiquidPageControl`、`LiquidPullToRefreshIndicator` | [分类总览](https://opalusui.github.io/opalus-ui-compose/zh/components/indicators/) |
| **弹窗与面板** | `LiquidAlert`、`LiquidConfirmationDialog`、`LiquidSheet`、`LiquidPopover`、`LiquidInspector`、`LiquidToast`、`LiquidTipView` | [分类总览](https://opalusui.github.io/opalus-ui-compose/zh/components/presentations/) |
| **玻璃效果** | `LiquidGlassSurface`、`LiquidMetaballContainer` | [分类总览](https://opalusui.github.io/opalus-ui-compose/zh/components/glass-effects/) |

---

## 安装

依赖已发布至 **Maven Central**（`io.github.opalusui`）。`opalus-ui-liquid` 已传递暴露 `opalus-ui-core`。

### Version Catalog（`gradle/libs.versions.toml`）

```toml
[versions]
opalusUi = "0.5.0"

[libraries]
opalus-ui-core = { module = "io.github.opalusui:opalus-ui-core", version.ref = "opalusUi" }
opalus-ui-liquid = { module = "io.github.opalusui:opalus-ui-liquid", version.ref = "opalusUi" }
```

### 模块 `build.gradle.kts`

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.opalus.ui.core)
            implementation(libs.opalus.ui.liquid)
        }
    }
}
```

或直接使用坐标引入：

```kotlin
implementation("io.github.opalusui:opalus-ui-core:0.5.0")
implementation("io.github.opalusui:opalus-ui-liquid:0.5.0")
```

---

## 快速开始

```kotlin
@Composable
fun App() {
    LiquidTheme {
        SurfaceHost {
            val surface = useSurface()
            val scope = rememberCoroutineScope()

            LiquidBackdropBox(modifier = Modifier.fillMaxSize()) {
                LiquidButton(
                    onClick = {
                        scope.launch {
                            surface.showLiquidAlert(
                                title = "Hello Opalus UI",
                                message = "由流体玻璃与协程 Surface 驱动。",
                                actions = listOf(
                                    LiquidAlertAction("确定") {}
                                )
                            )
                        }
                    }
                ) {
                    Text("打开流体玻璃弹窗")
                }
            }
        }
    }
}
```

---

## 项目模块说明

| 模块 | 说明 |
| :--- | :--- |
| `opalus-ui-core` | 协程驱动的 `SurfaceHost`、`SurfaceController`、`useSurface()` 及弹窗/抽屉基础能力。 |
| `opalus-ui-liquid` | 完整的 iOS 26/27 流体玻璃设计系统、47+ 组件、SkSL 光学渲染、融球融合与原生触感。 |
| `playground` | 跨平台交互式示例应用（Android、iOS、Desktop、Web）。 |
| `docs` | Compose WasmJs 在线组件演示宿主与 API 元数据提取器。 |
| `docs-site` | 基于 Astro Starlight 的多语言官方文档站点。 |

### 本地运行

```bash
# 运行桌面端 Playground
./gradlew :playground:run

# 运行组件库单元测试
./gradlew :opalus-ui-liquid:desktopTest
```

---

## 开源协议

本项目基于 [MIT License](LICENSE) 开源。
