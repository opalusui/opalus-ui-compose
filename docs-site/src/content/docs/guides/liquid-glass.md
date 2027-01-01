---
title: Liquid Glass System
description: Optical rendering pipeline, LiquidTheme, material variants, render quality tiers, metaball fusion, and automatic shader prewarming.
---

The Liquid Glass system powers all optical surfaces, buttons, navigation bars, popovers, and droplet animations in `opalus-ui-liquid`. It combines real-time backdrop sampling, GPU SDF refraction, chromatic dispersion, critically damped spring physics, and zero-footprint shader prewarming.

## Optical Rendering Pipeline

1. **Live Backdrop Capture (`LiquidBackdropBox` / `Modifier.layerBackdrop`)**: Records your underlying wallpaper or scrollable content into a shared `Backdrop` layer and publishes it implicitly through `LocalLiquidBackdrop` (or `ProvideLiquidBackdrop`).
2. **3D Convex Lens Refraction**: Samples the backdrop through a signed-distance-field (SDF) lens driven by `refractionHeight`, `refractionAmount`, and `depthEffect`, layered with chromatic aberration dispersion, a 45° diagonal specular bevel, and top meniscus gloss.
3. **Zero-Ghosting Cutout (`ClipOp.Difference`)**: In components such as [LiquidTabBar](../components/liquid-tab-bar/), inactive labels are carved out with reverse geometric difference clipping while the active droplet lens magnifies the offscreen active layer — eliminating overlapping gray ghost edges.
4. **Metaball Fluid Fusion**: [LiquidMetaballContainer](../components/liquid-metaball-container/), `Modifier.liquidMetaballHost`, and `Modifier.liquidMetaball` perform order-independent C∞ SDF smooth-union with anti-bloat normal gating and Union-Find spatial clustering (`spacing`, `unionId`). Zero-relayout `offset` / `scale` / `alpha` lambdas keep dragging at 120 fps.

<div class="compose-demo" style="height: 300px"><iframe src="../../compose/index.html?id=LiquidBackdropBox" title="LiquidBackdropBox" loading="lazy"></iframe></div>

## `LiquidTheme` Root Environment

Place `LiquidTheme` at the root of your application to distribute color tokens, accessibility flags, control scale, typography, render quality, automatic shader prewarming, and native haptics to all descendants.

Parameter | Type | Default | Description
---|---|---|---
`isDark` | `Boolean` | `isSystemInDarkTheme()` | Switches between light and dark iOS 26/27 glass optical palettes.
`colorScheme` | `LiquidColorScheme` | `light()` / `dark()` | Semantic tokens: `accent`, `destructive`, `success`, `glassSurface`, `glassClearSurface`, `glassProminentSurface`, `glassSolidFallback`, `glassBorder`, `glassHighlight`, `onGlass`, `controlTrack`, `controlThumb`.
`accessibility` | `LiquidAccessibility` | `LiquidAccessibility()` | Enables `reduceTransparency` opaque WCAG fallbacks and `increaseContrast` borders.
`controlSize` | `LiquidControlSize` | `Regular` | Subtree scale tier matching SwiftUI `.controlSize(_:)`: `Mini`, `Small`, `Regular`, `Large`, `ExtraLarge`.
`fontFamily` | `FontFamily?` | `null` | Defaults to `rememberLiquidAppleFontFamily()`, bundling open-source **Inter v4.1** (SIL Open Font License 1.1, Regular / Medium / SemiBold / Bold) aligned with SF Pro proportions.
`glassOpticsOverride` | `LiquidGlassOptics?` | `null` | Optional global optics override applied to surfaces in the subtree.
`onSensoryFeedback` | `(LiquidSensoryFeedback) -> Unit` | `{}` | Legacy callback hook invoked alongside the native platform haptic engine.
`backdrop` | `Backdrop?` | `null` | Optional shared `Backdrop`; usually supplied automatically by `LiquidBackdropBox`.
`renderQuality` | `LiquidRenderQuality` | Inherited (`Liquid`) | Selects `Liquid`, `Frosted`, or `Solid` optical rendering tier.
`prewarmShaders` | `Boolean` | `true` | Automatically mounts the zero-footprint 3-stage `LiquidGlassPrewarm` once per process.
`hapticsPolicy` | `LiquidHapticsPolicy` | `AppleNative` | Controls native iOS Taptic Engine / Android View haptic routing. See [Native Haptics System](../haptics/).

```kotlin
LiquidTheme(
    isDark = isSystemInDarkTheme(),
    colorScheme = LiquidColorSchemeDefaults.dark(accent = Color(0xFF0A84FF)),
    accessibility = LiquidAccessibility(reduceTransparency = false, increaseContrast = false),
    controlSize = LiquidControlSize.Regular,
    renderQuality = LiquidRenderQuality.Liquid,
    prewarmShaders = true,
    hapticsPolicy = LiquidHapticsPolicy.AppleNative
) {
    LiquidBackdropBox(
        modifier = Modifier.fillMaxSize(),
        background = { MyWallpaper() }
    ) {
        AppContent()
    }
}
```

## Material Variants & Optics

Every [LiquidGlassSurface](../components/liquid-glass-surface/) is styled via `LiquidGlassStyle`, combining a `LiquidGlassVariant` with `LiquidGlassOptics` (`blurRadius`, `refractionHeight`, `refractionAmount`, `depthEffect`, `chromaticAberration`, `adaptiveLuminance`, `highlightAlpha`, `shadowRadius`, `shadowAlpha`, `innerShadowRadius`, `borderWidth`).

Variant | Factory Preset | Purpose
---|---|---
`Regular` | `LiquidGlassDefaults.regular()` | Standard adaptive translucent material for controls, floating bars, menus, and popovers.
`Clear` | `LiquidGlassDefaults.clear(dimmingScrim)` | High-transparency glass for compact controls over rich photos or video; optional `dimmingScrim` boosts legibility.
`Solid` | `LiquidGlassDefaults.solid()` | 100% opaque native iOS content-layer surface — default for grouped `LiquidList`, forms, and solid cards per iOS 26 HIG.
`Identity` | `LiquidGlassDefaults.identity()` | Visually transparent pass-through variant for conditional disabling.

Additional helpers include `LiquidGlassDefaults.prominent(accentColor)` for primary CTAs and `LiquidGlassDefaults.frosted()` for softly blurred surfaces. When `accessibility.reduceTransparency = true`, surfaces automatically switch to `solidFallbackColor` (or `colorScheme.glassSolidFallback`).

## Three-Tier Render Quality (`LiquidRenderQuality`)

`LiquidRenderQuality` adjusts **optical cost only** — gestures, spring physics, and layout remain identical across all three tiers.

Tier | `usesBackdrop` | Optical Behavior
---|---|---
`Liquid` *(formerly `Ultra`)* | `true` | Full backdrop refraction, chromatic aberration dispersion, inner shadow, specular bevel, and Metaball smooth-union fusion.
`Frosted` | `true` | Half-resolution blur (`8.dp..12.dp`) without refraction, chromatic aberration, adaptive luminance, or Metaball fusion; softer pearl/graphite translucent film.
`Solid` | `false` | 100% opaque fills with zero backdrop capture and zero glass shadows.

Override the quality tier for any subtree using `ProvideLiquidRenderQuality`:

```kotlin
ProvideLiquidRenderQuality(LiquidRenderQuality.Frosted) {
    SettingsCard()
}
```

<div class="compose-demo" style="height: 280px"><iframe src="../../compose/index.html?id=ProvideLiquidRenderQuality" title="ProvideLiquidRenderQuality" loading="lazy"></iframe></div>

## Automatic Shader Prewarming (`LiquidGlassPrewarm`)

By default, `LiquidTheme(prewarmShaders = true)` automatically runs `LiquidGlassPrewarm` **once per process**:

- **Zero visible footprint (`alpha = 1f` off-corner)**: Renders at full `alpha = 1f` positioned at `(-width + 1, -height + 1)` so only a 1×1px corner intersects the viewport—preventing Skia from culling `alpha == 0` draw calls while remaining 100% invisible.
- **4-pipeline staggered warmup**: Warms (1) Chromatic `Liquid` refraction shader, (2) Non-chromatic `Liquid` lens shader, (3) `LiquidGlassVariant.Frosted` blur/frost pipeline, and (4) Canvas radial gradient (`Brush.radialGradient`) + `Solid` / `CurvedCapsule` / `LiquidMetaballShader`.
- **Self-unmounting**: Automatically unmounts itself once all stages complete.

<div class="compose-demo" style="height: 280px"><iframe src="../../compose/index.html?id=LiquidGlassPrewarm" title="LiquidGlassPrewarm" loading="lazy"></iframe></div>

### Best Practices & Pitfalls

- **Avoid recursive backdrop sampling**: Never place a glass surface inside its own `Modifier.layerBackdrop(backdrop)` subtree.
- **Use `Solid` for content layers**: Follow iOS 26 HIG by keeping long scrolling lists and dense cards opaque (`LiquidGlassDefaults.solid()`) and reserving `Regular` / `Clear` for navigation and floating controls.
- **Shadow continuity on morphing popovers**: `LiquidPopover` and `LiquidMenu` use `CompositingStrategy.ModulateAlpha` and continuous shadow elevation ramping so triggers and cards never clip into square shadows during animation.
