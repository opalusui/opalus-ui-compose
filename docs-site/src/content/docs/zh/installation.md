---
title: 安装与 Gradle 配置
description: 在 Kotlin 2.5.0 / Compose Multiplatform 1.13.0 项目中配置 Opalus UI Compose。
---

在 Compose Multiplatform 项目（**Kotlin `2.5.0` · Compose Multiplatform `1.13.0`**）中引入 Opalus UI 模块，即可快速构建流体玻璃组件、原生触觉马达与协程驱动的异步弹窗。

## 版本目录配置

在 `gradle/libs.versions.toml` 中声明依赖：

```toml
[versions]
opalusUi = "0.4.3"
kyant-backdrop = "2.0.1"
kyant-shapes = "1.2.1"

[libraries]
# 核心异步弹窗与 SurfaceHost 系统
opalus-ui-core = { module = "io.github.opalusui:opalus-ui-core", version.ref = "opalusUi" }

# iOS 26/27 流体玻璃控件、标签栏、融球引擎与原生马达系统
opalus-ui-liquid = { module = "io.github.opalusui:opalus-ui-liquid", version.ref = "opalusUi" }
```

## 模块依赖

在共享模块的 `build.gradle.kts` 中引入依赖（`opalus-ui-liquid` 已通过 `api(...)` 传递导出 `opalus-ui-core`、`kyant-backdrop` 与 `kyant-shapes`）：

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            // 引入核心异步弹窗与 SurfaceHost 系统
            implementation(libs.opalus.ui.core)

            // 引入流体玻璃组件库、融球引擎与原生触觉马达
            implementation(libs.opalus.ui.liquid)
        }
    }
}
```

## 根部快速接入

在应用根部包裹一次 `LiquidTheme`、`LiquidBackdropBox` 与 `SurfaceHost`：

```kotlin
@Composable
fun App() {
    LiquidTheme(
        isDark = isSystemInDarkTheme(),
        renderQuality = LiquidRenderQuality.Liquid,
        prewarmShaders = true,
        hapticsPolicy = LiquidHapticsPolicy.AppleNative
    ) {
        LiquidBackdropBox(
            modifier = Modifier.fillMaxSize(),
            background = { AppBackground() }
        ) {
            SurfaceHost {
                MainScreen()
            }
        }
    }
}
```

## 平台支持矩阵

平台 | 最低要求 | 状态 | 说明
---|---|---|---
Android | API 24+ | 已支持 | 完整支持 Jetpack Compose 渲染，内置免 `VIBRATE` 权限原生 `View.performHapticFeedback` 触感反馈（API 24–34+ 自动映射 `TOGGLE_ON/OFF`、`SEGMENT_TICK`、`CONFIRM` / `REJECT`）。
Desktop JVM | Java 21+ | 已支持 | 在 macOS、Windows 与 Linux 上提供硬件加速 Skia 渲染。
iOS | iOS 15+ | 已支持 | 原生 Metal 渲染并内置缓存复用 UIKit Taptic Engine 马达驱动（`UIImpact` / `UISelection` / `UINotification`），支持 `intensity` 与 `prepare()` 预热。
Web Wasm | WasmGC | 已支持 | 基于 WebAssembly 与 Skiko 运行时的高性能 Canvas 渲染。
Web JS | ES2020 | 已支持 | 提供面向传统浏览器的 JavaScript Canvas 兼容回退目标。

## 下一步

- 了解光学渲染管线：[流体玻璃系统](../guides/liquid-glass/)。
- 定制 iOS/Android 触感映射：[原生触觉马达系统](../guides/haptics/)。
- 接入挂起函数弹窗：[异步弹窗与 SurfaceHost](../guides/surface-dialogs/)。

```kotlin
// 可选：Jetpack Navigation 3 桥接模块（OpalusNavDisplay + 系统预测性返回）
implementation("io.github.opalusui:opalus-ui-adapter-nav3:0.4.3")
```
