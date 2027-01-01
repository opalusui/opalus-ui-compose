---
title: Opalus UI Compose
description: Material You Design System & iOS 26/27 Liquid Glass Multiplatform Toolkit for Compose Multiplatform.
---

Opalus UI Compose bridges Material Design 3 ergonomics and Apple Human Interface Guidelines fluid optics. Built with pure Kotlin Multiplatform and SkSL hardware acceleration, every interactive example below runs the real Compose component in a precompiled WebAssembly demo.

Switch between **Liquid**, **Frosted**, and **Solid**, then select a swatch to compare backgrounds.

<div class="compose-demo" style="height: 260px"><iframe src="./compose/index.html?id=button" title="LiquidButton" loading="lazy"></iframe></div>

```kotlin
var count by remember { mutableIntStateOf(0) }
LiquidButton(onClick = { count++ }) {
    Text("Pressed $count times")
}
```

## Module Overview

Module | Tag | Description
---|---|---
`opalus-ui-liquid` | `iOS 27 HIG` | Full suite of Liquid Glass controls, suspended tab bar with triple-backdrop lens magnification, `ClipOp.Difference` anti-ghosting cutout, 3-tier render quality, auto shader prewarming, and native `AppleNative` haptics.
**Liquid Metaball Group** | `iOS 27` | State & Modifier fluid droplet fusion aligned with SwiftUI `GlassEffectContainer`, featuring order-independent C∞ SDF smooth-union, anti-bloat normal gating, and Union-Find spatial clustering.
`opalus-ui-core` | `Async Surface` | Coroutine-driven modal dialog architecture (`SurfaceHost` / `useSurface()`). Eliminates state lifting and `remember { mutableStateOf }` boilerplate across alerts, confirms, and typed custom slots.

## Core Architectural Pillars

### 01 · Zero Ghosting
Employs reverse geometric difference cutout (`ClipOp.Difference`) to eliminate gray or colored label overlaps as translucent glass droplets glide over tab items.

### 02 · 3D Optical Lens
Real-time physical refraction, meniscus magnification, 45° diagonal specular bevel, and chromatic aberration dispersion over scrollable backgrounds.

### 03 · Damped Physics
Precision velocity tracking and critically damped spring animations with stretch, squash, and rubber-band boundary overhang dynamics.

### 04 · Native Haptics & 3-Tier Quality
Built-in iOS UIKit Taptic Engine and zero-permission Android `View.performHapticFeedback` (`AppleNative` default), paired with `Liquid` / `Frosted` / `Solid` render tiers and once-per-process automatic shader prewarming.

## Quick Navigation

- [Installation & Gradle Setup](./installation/) — Kotlin `2.5.0`, Compose Multiplatform `1.13.0`, and 5-platform support matrix.
- [Liquid Glass System](./guides/liquid-glass/) — `LiquidTheme`, `LiquidBackdropBox`, optical pipeline, `LiquidGlassVariant`, `LiquidRenderQuality`, and `LiquidGlassPrewarm`.
- [Native Haptics System](./guides/haptics/) — SwiftUI 17+ `Weight` / `Flexibility` / `intensity`, all 30 `LiquidHapticSource` mappings, and `Modifier.liquidSensoryFeedback`.
- [Concentric & Scroll Edge Effects](./guides/layout-effects/) — `ConcentricRoundedShape` and `Modifier.liquidScrollEdgeEffect`.
- [Async Dialogs & SurfaceHost](./guides/surface-dialogs/) — `SurfaceHost`, `useSurface()`, `controller.dialogs`, and M3 slot composables.
- [Components Overview](./components/buttons-and-actions/) — Browse all 47 components across 8 functional categories.

- **[Transitions & Animations](transitions/overview/)**: 17 built-in iOS, Material 3, depth, blur, and card-expansion transitions, custom `opalusTransition {}` DSL, interactive gestures & handoff, and the Jetpack Navigation 3 bridge (`OpalusNavDisplay`).
