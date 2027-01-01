<p align="center">
  <img src="assets/compose-cube.svg" width="72" height="72" alt="Opalus UI Compose" />
</p>

<h1 align="center">Opalus UI Compose</h1>

<p align="center">
  <strong>iOS 26/27 Liquid Glass &amp; SwiftUI-Aligned UI Toolkit for Compose Multiplatform</strong>
</p>

<p align="center">
  <a href="README.md"><strong>English</strong></a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.he.md">עברית</a> ·
  <a href="README.fr.md">Français</a>
</p>

<p align="center">
  <a href="https://opalusui.github.io/opalus-ui-compose/"><img src="https://img.shields.io/badge/Docs-Official%20Site-4285F4?style=flat-square" alt="Official Documentation" /></a>
  <a href="https://central.sonatype.com/artifact/io.github.opalusui/opalus-ui-liquid"><img src="https://img.shields.io/badge/Maven%20Central-0.5.0-007ec6?style=flat-square" alt="Maven Central 0.5.0" /></a>
  <a href="https://github.com/opalusui/opalus-ui-compose/releases"><img src="https://img.shields.io/badge/Release-v0.5.0-2ea44f?style=flat-square" alt="GitHub Release" /></a>
  <img src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat-square" alt="Kotlin 2.5.0" />
  <img src="https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?style=flat-square" alt="Compose Multiplatform 1.13.0" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow?style=flat-square" alt="MIT License" /></a>
</p>

---

**Opalus UI Compose** is the Compose Multiplatform toolkit of Opalus UI, bridging Material Design 3 ergonomics with Apple Human Interface Guidelines (iOS 26/27) Liquid Glass optics. Built with pure Kotlin Multiplatform and SkSL hardware acceleration, it delivers **47+ components**, coroutine-driven async surfaces, damped spring physics, and native platform haptics across **Android, iOS, Desktop, JS, and WebAssembly (WasmJs)**.

---

## Official Documentation & Live Demos

Every component page on the official documentation site embeds a **live interactive Compose Multiplatform (WasmJs) demo** where you can switch between `Liquid`, `Frosted`, and `Solid` render tiers and test different backgrounds in real time.

- **Official Documentation**: https://opalusui.github.io/opalus-ui-compose/
- **Localized Docs**: [English](https://opalusui.github.io/opalus-ui-compose/) · [简体中文](https://opalusui.github.io/opalus-ui-compose/zh/) · [日本語](https://opalusui.github.io/opalus-ui-compose/ja/) · [한국어](https://opalusui.github.io/opalus-ui-compose/ko/)
- **Installation & Setup**: [Installation Guide](https://opalusui.github.io/opalus-ui-compose/installation/)
- **Core System Guides**:
  - [Liquid Glass System](https://opalusui.github.io/opalus-ui-compose/guides/liquid-glass/) — `LiquidTheme`, `LiquidBackdropBox`, optical pipeline, `LiquidGlassVariant`, `LiquidRenderQuality`, and `LiquidGlassPrewarm`
  - [Native Haptics System](https://opalusui.github.io/opalus-ui-compose/guides/haptics/) — `AppleNative` defaults, SwiftUI-style `Modifier.liquidSensoryFeedback`, and `ProvideLiquidHaptics`
  - [Concentric & Scroll Edge Effects](https://opalusui.github.io/opalus-ui-compose/guides/layout-effects/) — `ConcentricRoundedShape` and `Modifier.liquidScrollEdgeEffect`
  - [Async Dialogs & SurfaceHost](https://opalusui.github.io/opalus-ui-compose/guides/surface-dialogs/) — `SurfaceHost`, `useSurface()`, and coroutine-based modal presentation

---

## Highlights

- **3D Optical Liquid Glass**: Real-time SkSL refraction, meniscus magnification, 45° diagonal specular bevel, chromatic aberration dispersion, and `ClipOp.Difference` anti-ghosting cutout.
- **Fluid Metaball Fusion**: State & Modifier droplet fusion aligned with SwiftUI `GlassEffectContainer`, featuring order-independent C∞ SDF smooth-union and spatial clustering.
- **3-Tier Render Quality**: Switch seamlessly between `Liquid` (full shader optics), `Frosted` (lightweight blur), and `Solid` (zero-shader fallback), paired with once-per-process automatic shader prewarming.
- **Native Haptics Out of the Box**: Built-in iOS UIKit Taptic Engine and zero-permission Android `View.performHapticFeedback` (`AppleNative` default), with fine-grained SwiftUI-style overrides (`Weight`, `Flexibility`, `intensity`) and global policy customization.
- **Coroutine-Driven Surface System (`opalus-ui-core`)**: Present alerts, confirmation dialogs, sheets, popovers, menus, and decoupled pickers with `suspend` functions (`surface.showLiquidAlert(...)`, `surface.showLiquidDatePicker(...)`, etc.)—no boilerplate `mutableStateOf` lifting.
- **Damped Spring Physics**: Velocity tracking, squash-and-stretch morphing, interactive press highlights, and rubber-band boundary overhang.

---

## Supported Platforms

| Platform | Target | Status |
| :--- | :--- | :--- |
| **Android** | `androidTarget` (API 24+) | Supported |
| **iOS** | `iosArm64`, `iosSimulatorArm64` | Supported |
| **Desktop** | `jvm("desktop")` (Windows / macOS / Linux) | Supported |
| **Web (JS)** | `js(IR)` Browser | Supported |
| **Web (WasmJs)** | `wasmJs` Browser | Supported |

---

## Component Catalog (47 Components)

| Category | Components | Docs |
| :--- | :--- | :--- |
| **Buttons & Actions** | `LiquidButton`, `LiquidIconButton`, `LiquidEditButton`, `LiquidPasteButton`, `LiquidLink`, `LiquidShareLink`, `LiquidControlGroup`, `LiquidMenu`, `LiquidContextMenu` | [Overview](https://opalusui.github.io/opalus-ui-compose/components/buttons-and-actions/) |
| **Text & Search** | `LiquidTextField`, `LiquidSecureField`, `LiquidTextEditor`, `LiquidSearchBar` | [Overview](https://opalusui.github.io/opalus-ui-compose/components/text-and-search/) |
| **Selection & Input** | `LiquidToggle`, `LiquidSlider`, `LiquidStepper`, `LiquidPicker`, `LiquidSegmentedControl`, `LiquidChip`, `LiquidDatePicker`, `LiquidColorPicker` | [Overview](https://opalusui.github.io/opalus-ui-compose/components/selection-and-input/) |
| **Navigation & Toolbars** | `LiquidTabBar`, `LiquidTabSearchOrb`, `LiquidNavigationSplitView`, `LiquidNavigationBar`, `LiquidFloatingToolbar` | [Overview](https://opalusui.github.io/opalus-ui-compose/components/navigation-and-toolbars/) |
| **Lists & Containers** | `LiquidList`, `LiquidSwipeActionsRow`, `LiquidTable`, `LiquidDisclosureGroup`, `LiquidGroupBox`, `LiquidLabeledContent`, `LiquidContentUnavailableView` | [Overview](https://opalusui.github.io/opalus-ui-compose/components/lists-and-containers/) |
| **Indicators** | `LiquidProgressView`, `LiquidGauge`, `LiquidBadge`, `LiquidPageControl`, `LiquidPullToRefreshIndicator` | [Overview](https://opalusui.github.io/opalus-ui-compose/components/indicators/) |
| **Presentations** | `LiquidAlert`, `LiquidConfirmationDialog`, `LiquidSheet`, `LiquidPopover`, `LiquidInspector`, `LiquidToast`, `LiquidTipView` | [Overview](https://opalusui.github.io/opalus-ui-compose/components/presentations/) |
| **Glass Effects** | `LiquidGlassSurface`, `LiquidMetaballContainer` | [Overview](https://opalusui.github.io/opalus-ui-compose/components/glass-effects/) |

---

## Installation

Artifacts are published on **Maven Central** (`io.github.opalusui`). `opalus-ui-liquid` transitively exposes `opalus-ui-core`.

### Version Catalog (`gradle/libs.versions.toml`)

```toml
[versions]
opalusUi = "0.5.0"

[libraries]
opalus-ui-core = { module = "io.github.opalusui:opalus-ui-core", version.ref = "opalusUi" }
opalus-ui-liquid = { module = "io.github.opalusui:opalus-ui-liquid", version.ref = "opalusUi" }
```

### Module `build.gradle.kts`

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

Or direct dependency coordinates:

```kotlin
implementation("io.github.opalusui:opalus-ui-core:0.5.0")
implementation("io.github.opalusui:opalus-ui-liquid:0.5.0")
```

---

## Quick Start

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
                                message = "Powered by Liquid Glass & Coroutine Surfaces.",
                                actions = listOf(
                                    LiquidAlertAction("OK") {}
                                )
                            )
                        }
                    }
                ) {
                    Text("Show Liquid Alert")
                }
            }
        }
    }
}
```

---

## Project Modules

| Module | Description |
| :--- | :--- |
| `opalus-ui-core` | Coroutine-driven `SurfaceHost`, `SurfaceController`, `useSurface()`, and modal/dialog primitives. |
| `opalus-ui-liquid` | Complete iOS 26/27 Liquid Glass design system, 47+ components, SkSL optics, metaball fusion, and native haptics. |
| `playground` | Multiplatform interactive showcase app (Android, iOS, Desktop, Web). |
| `docs` | Compose WasmJs interactive component demo host & API extractor. |
| `docs-site` | Astro Starlight multi-language official documentation site. |

### Run Locally

```bash
# Run Desktop Playground
./gradlew :playground:run

# Run library unit tests
./gradlew :opalus-ui-liquid:desktopTest
```

---

## License

This project is licensed under the [MIT License](LICENSE).
