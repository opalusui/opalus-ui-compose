---
title: "Depth, Blur, Card & Utility Transitions"
description: "Live Compose WebAssembly demos and full physics parameters for HorizontalDepthPush, VerticalDepthPush, CardExpansion, BlurCrossfade, VerticalFadeThrough, Crossfade, and None."
---

Beyond platform-specific iOS and Material 3 patterns, `OpalusPageTransitions` provides 7 expressive depth, optical blur, spring card, desktop, and utility transitions.

## 1. `OpalusPageTransitions.HorizontalDepthPush`

- **Physics**: `Effect.DepthPush`, `420ms` spring, `parallax = 0.12f`, `backgroundScale = 0.93f`, `cornerRadius = 26.dp`, `backgroundCornerRadius = 22.dp`, `18%` light / `40%` dark scrim, `SwipeDirection.End`.
- **Use case**: Editorial / card-layered apps where the covered page recedes smoothly into 3D depth.

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionHorizontalDepthPush" title="OpalusPageTransitions.HorizontalDepthPush" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.VerticalDepthPush`

- **Physics**: `Effect.BottomPush`, `420ms` spring, `SwipeDirection.Down`, `parallax = 0.22f`, `backgroundScale = 0.96f`, `cornerRadius = 26.dp`, `backgroundCornerRadius = 18.dp`, `18%` light / `40%` dark scrim.
- **Use case**: Bottom-up modal sheets that gently scale back the underlying app card (iOS Sheet-stack aesthetic).

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionVerticalDepthPush" title="OpalusPageTransitions.VerticalDepthPush" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.CardExpansion`

- **Physics**: `Effect.CardLift`, `420ms` bouncy spring (`bounce = 0.14f`), `backgroundScale = 0.95f`, `cornerRadius = 28.dp`, `backgroundCornerRadius = 18.dp`, `14%` light / `23%` dark scrim, `SwipeDirection.Down`. Supports `opalusMatchedTransitionSource` (falls back to `56.dp` lift + `0.92x` scale).
- **Use case**: Expressive spring-bounced card expansion for feeds, music players, and store items.

<div class="compose-demo" style="height: 450px"><iframe src="../../compose/index.html?id=transitionCardExpansion" title="OpalusPageTransitions.CardExpansion" loading="lazy"></iframe></div>

## 4. `OpalusPageTransitions.BlurCrossfade`

- **Physics**: `Effect.SoftFocus`, `420ms` spring, `blurRadius = 12.dp` (foreground), `backgroundBlurRadius = 14.dp` (covered page), `foregroundScale = 1.025f`, GPU clamped `RenderEffect`.
- **Use case**: Optical soft-focus transitions pairing naturally with Opalus Liquid Glass surfaces.

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionBlurCrossfade" title="OpalusPageTransitions.BlurCrossfade" loading="lazy"></iframe></div>

## 5. `OpalusPageTransitions.VerticalFadeThrough`

- **Physics**: `Effect.DesktopVertical`, `420ms` spring, sequential fade-through with subtle `24.dp` vertical micro-shift. Preserves covered page scroll state cleanly upon pop.
- **Use case**: Desktop, web, and tablet workspaces where full-width horizontal sliding feels excessive.

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionVerticalFadeThrough" title="OpalusPageTransitions.VerticalFadeThrough" loading="lazy"></iframe></div>

## 6. `OpalusPageTransitions.Crossfade`

- **Physics**: `Effect.Fade`, `280ms` tween crossfade.
- **Use case**: Clean, neutral opacity crossfade with minimal spatial distraction.

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionCrossfade" title="OpalusPageTransitions.Crossfade" loading="lazy"></iframe></div>

## 7. `OpalusPageTransitions.None`

- **Physics**: `Effect.None`, `0ms` instant cut (zero motion).
- **Use case**: Accessibility reduced-motion mode, automated UI tests, or instantaneous route swaps.

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionNone" title="OpalusPageTransitions.None" loading="lazy"></iframe></div>
