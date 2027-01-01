---
title: Installation & Gradle Setup
description: Configure Opalus UI Compose modules in your Kotlin 2.5.0 / Compose Multiplatform 1.13.0 project.
---

Declare Opalus UI modules in your Compose Multiplatform project (**Kotlin `2.5.0` · Compose Multiplatform `1.13.0`**) to start building with Liquid Glass components, native haptics, and suspend-driven dialogs.

## Version Catalog

Add the dependencies to `gradle/libs.versions.toml`:

```toml
[versions]
opalusUi = "0.4.3"
kyant-backdrop = "2.0.1"
kyant-shapes = "1.2.1"

[libraries]
# Core Async Dialogs & Surface System
opalus-ui-core = { module = "io.github.opalusui:opalus-ui-core", version.ref = "opalusUi" }

# iOS 26/27 Liquid Glass Controls, TabBar, Metaball & Native Haptics
opalus-ui-liquid = { module = "io.github.opalusui:opalus-ui-liquid", version.ref = "opalusUi" }
```

## Module Dependencies

Import both modules in your shared `build.gradle.kts` (`opalus-ui-liquid` already exposes `opalus-ui-core`, `kyant-backdrop`, and `kyant-shapes` via `api(...)`):

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            // Core async dialog & SurfaceHost system
            implementation(libs.opalus.ui.core)

            // Liquid Glass controls, Metaball fusion & native haptics
            implementation(libs.opalus.ui.liquid)
        }
    }
}
```

## Root Wrapper Quick Start

Wrap your app root once with `LiquidTheme`, `LiquidBackdropBox`, and `SurfaceHost`:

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

## Platform Support Matrix

Platform | Requirement | Status | Notes
---|---|---|---
Android | API 24+ | Supported | Full Jetpack Compose rendering with zero-permission native `View.performHapticFeedback` (API 24–34+ automatic mapping including `TOGGLE_ON/OFF`, `SEGMENT_TICK`, `CONFIRM` / `REJECT`).
Desktop JVM | Java 21+ | Supported | Hardware-accelerated Skia rendering on macOS, Windows, and Linux.
iOS | iOS 15+ | Supported | Native Metal-backed rendering plus cached UIKit Taptic Engine generators (`UIImpactFeedbackGenerator`, `UISelectionFeedbackGenerator`, `UINotificationFeedbackGenerator`) with `intensity` and `prepare()` warm-up.
Web Wasm | WasmGC | Supported | High-performance Canvas rendering via WebAssembly and Skiko runtime.
Web JS | ES2020 | Supported | JavaScript Canvas target with compatibility fallback for legacy browsers.

## Next Steps

- Learn the rendering pipeline in [Liquid Glass System](../guides/liquid-glass/).
- Customize Taptic Engine and Android feedback in [Native Haptics System](../guides/haptics/).
- Adopt coroutine-driven dialogs in [Async Dialogs & SurfaceHost](../guides/surface-dialogs/).

```kotlin
// Optional Jetpack Navigation 3 bridge (OpalusNavDisplay + predictive back)
implementation("io.github.opalusui:opalus-ui-adapter-nav3:0.4.3")
```
