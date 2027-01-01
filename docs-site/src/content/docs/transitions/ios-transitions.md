---
title: "iOS Transitions"
description: "Live Compose WebAssembly demos and complete parameter references for Ios.Push, Ios.PushLeadingEdge, Ios.Zoom, and Ios.FullScreenCover."
---

All four iOS presets under `OpalusPageTransitions.Ios` replicate UIKit / SwiftUI physics, scrim curves, continuous corner radii, and interactive gesture feel across Android, iOS, Desktop, and WebAssembly.

## 1. `OpalusPageTransitions.Ios.Push`

- **Physics**: `Effect.IosPush`, `400ms` exponential decay (`OpalusMotionCurves.IosPush`, `τ = 61ms`), `parallax = 0.30f`, `cornerRadius = 28.dp`, `backgroundAlpha = 0.10f`, `shadowElevation = 24.dp`, `BackGestureRegion.Anywhere`, `GestureReference.MovingLayer`.
- **Use case**: Default hierarchical drill-down navigation with full-screen right-swipe back.

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionIosPush" title="OpalusPageTransitions.Ios.Push" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.Ios.PushLeadingEdge`

- **Physics**: Identical motion to `Ios.Push`, restricted to `BackGestureRegion.LeadingEdge` (default `20.dp` edge strip).
- **Use case**: Pages containing horizontal `HorizontalPager`, carousels, or interactive maps.

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionIosPushLeadingEdge" title="OpalusPageTransitions.Ios.PushLeadingEdge" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.Ios.Zoom`

- **Physics**: `Effect.IosZoom`, `360ms` critically-damped flight spring (`k=361, ζ=1.0`), `28.dp` corner morph, `15%` dim scrim, `0.914x` covered page recession, **2D free-pan + edge swipe + two-finger pinch dismiss**, **top-of-scroll seamless handoff**, and **mid-flight re-grab**.
- **Matched Source Morph**: Attach `Modifier.opalusMatchedTransitionSource(id, cornerRadius, containerColor)` on the source card, pass `sourceId = id` on `OpalusTransitionEntry` (or `OpalusNav3Metadata.transition`), and optionally mark the hero artwork inside the detail page with `Modifier.opalusZoomAlignmentTarget()`. Update `LocalOpalusZoomDestination.current?.sourceId` on paging screens to dynamically retarget the landing card!

<div class="compose-demo" style="height: 450px"><iframe src="../../compose/index.html?id=transitionIosZoom" title="OpalusPageTransitions.Ios.Zoom" loading="lazy"></iframe></div>

```kotlin
// 1. Source card on the list/grid page
Card(
    modifier = Modifier
        .opalusMatchedTransitionSource(
            id = "album-${album.id}",
            cornerRadius = 16.dp,
            containerColor = album.accentColor,
        )
        .opalusTransitionClickable { onOpen(album) }
) { AlbumCover(album) }

// 2. Destination page with hero artwork alignment
Image(
    painter = albumPainter,
    contentDescription = null,
    modifier = Modifier
        .fillMaxWidth()
        .height(260.dp)
        .opalusZoomAlignmentTarget(),
)
```

## 4. `OpalusPageTransitions.Ios.FullScreenCover`

- **Physics**: `Effect.Slide`, `SwipeDirection.Down`, `420ms` `OpalusMotionSprings.Standard`, `backgroundAlpha = 0.18f`, `foregroundAlpha = 0f` (opaque slide-up cover without fading foreground).
- **Use case**: iOS-style full-screen modal editors, login flows, or media players.

<div class="compose-demo" style="height: 440px"><iframe src="../../compose/index.html?id=transitionIosFullScreenCover" title="OpalusPageTransitions.Ios.FullScreenCover" loading="lazy"></iframe></div>

## Complete `OpalusPageTransition` & Zoom Parameter Reference

### `OpalusPageTransition` (`opalus-ui-core` · `io.github.opalusui.opalus.ui.animation`)

Parameter | Type | Default | Description
---|---|---|---
`effect` | `OpalusPageTransition.Effect` | `Effect.Slide` | Core rendering engine mode (`Slide`, `IosPush`, `IosZoom`, `DepthPush`, `BottomPush`, `SoftFocus`, `CardLift`, `DesktopVertical`, `ContainerTransform`, `MaterialSharedAxisX/Y/Z`, `MaterialFadeThrough`, `MaterialFade`, `Fade`, `None`).
`direction` | `SwipeDirection` | `SwipeDirection.End` | Primary slide/dismiss gesture axis (`End`, `Start`, `Down`, `Up`).
`durationMillis` | `Int` | `350` | Reference duration in ms (also scaled by `OpalusTransitionHost.durationScale`).
`exitDurationMillis` | `Int?` | `null` | Optional separate exit duration (defaults to `durationMillis`).
`enterEasing` / `exitEasing` | `Easing` | `FastOutSlowInEasing` | Easing curves for non-spring tween effects.
`parallax` | `Float` | `0.28f` | Covered background displacement ratio relative to foreground travel.
`backgroundScale` | `Float` | `1f` | Target scale of the covered page at full presentation (e.g., `0.93f` for depth push).
`foregroundScale` | `Float` | `1f` | Starting scale of the incoming foreground page at `progress = 0f`.
`backgroundAlpha` / `darkBackgroundAlpha` | `Float` / `Float?` | `0.15f` / `null` | Scrim opacity over the covered page in light / dark mode.
`foregroundAlpha` | `Float` | `0f` | Initial alpha of the incoming foreground page at `progress = 0f`.
`cornerRadius` / `backgroundCornerRadius` | `Dp` | `0.dp` | Dynamic rounded corner radius for foreground / covered page during transition.
`blurRadius` / `backgroundBlurRadius` | `Dp` | `0.dp` | Peak GPU blur radius for foreground / background pages (`BlurCrossfade`).
`shadowElevation` | `Dp` | `0.dp` | Edge drop shadow depth cast by the sliding foreground layer.
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | `Anywhere` (full viewport) or `LeadingEdge` (edge strip only).
`useSpring` / `springBounce` | `Boolean` / `Float` | `false` / `0f` | Enables spring physics and overshoot bounce ratio.
`zoomOptions` | `OpalusZoomTransitionOptions` | Default | Fine-grained Zoom gesture flags (`allowDrag`, `allowBackSwipe`, `allowPinch`, `coveredPageScale`, `recedeCoveredPage`).
`zoomPhysics` | `OpalusZoomDismissPhysics` | Default | Fine-grained Zoom dismiss thresholds (`panScaleFactor`, `dismissScaleThreshold`, `pinchDismissScale`, `velocityThresholdDpPerSec`, `flingMinDistanceDp`, `springStiffness`, `springDampingRatio`).
`scaleCoveredPage` | `Boolean` | `true` | Allows/blocks covered background scaling.
