---
title: "Glass effects Overview"
---

<!-- generated overview by generate-api.mjs -->

Low-level optical primitives powering the entire library: `LiquidGlassSurface` (`.glassEffect`) and `LiquidMetaballContainer` (`GlassEffectContainer`) with GPU SDF smooth-union shaders, three render quality tiers, and built-in automatic prewarming.

## Components

Component | SwiftUI | Description | Use case
---|---|---|---
[LiquidGlassSurface](../liquid-glass-surface/) | `.glassEffect` | Core `.glassEffect` material surface with 3 quality tiers & auto prewarm. | Custom glass cards & chrome
[LiquidMetaballContainer](../liquid-metaball-container/) | `GlassEffectContainer` | GPU SDF smooth-union container matching `GlassEffectContainer`. | Fluid button & orb merging

---

## Configuration

Configure global optics, quality tier (`Liquid`, `Frosted`, `Solid`), shader prewarming (`prewarmShaders = true`), and native haptics (`hapticsPolicy = LiquidHapticsPolicy.AppleNative`) directly on `LiquidTheme`. For deep dives, see [Liquid Glass System](../../guides/liquid-glass/) and [Layout & Scroll Effects](../../guides/layout-effects/).

---

## Usage requirements

- `LiquidRenderQuality.Liquid` (renamed from `Ultra`) enables full refraction, chromatic aberration, and Metaball fusion.
- `LiquidGlassPrewarm` runs automatically inside `LiquidTheme` with `0×0` layout footprint and `64dp × 48dp` inner draw bounds, then self-unmounts once per process.
- Never include a glass surface inside its own `layerBackdrop` capture to avoid recursive feedback loops.
