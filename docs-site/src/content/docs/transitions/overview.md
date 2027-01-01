---
title: "Transitions & Animations Overview"
description: "Complete overview of Opalus UI Compose's 17 built-in page transitions, custom DSL, interactive gestures, matched-source morphing, and Navigation 3 bridge."
---

Opalus UI Compose ships a router-agnostic, GPU-accelerated navigation transition engine inside `opalus-ui-core` (`io.github.opalusui.opalus.ui.animation` & `io.github.opalusui.opalus.ui.navigation`) paired with a first-party Jetpack Navigation 3 bridge (`opalus-ui-adapter-nav3`). Every transition runs directly on Compose `graphicsLayer` with zero per-frame recomposition, full mid-flight gesture interruption, and authentic iOS / Material 3 physics.

## Interactive 17-Preset Live Playground

Switch between all 17 built-in `OpalusPageTransitions` presets below, toggle **3×** slow motion to inspect the motion curves and corner morphing, and drag/swipe directly inside the preview to test interactive back gestures.

<div class="compose-demo" style="height: 540px"><iframe src="../../compose/index.html?id=transitionOverview" title="All 17 Opalus Page Transitions" loading="lazy"></iframe></div>

## System Architecture at a Glance

<div class="opalus-diagram">
<svg viewBox="0 0 760 404" role="img" aria-label="Opalus Transition System & Nav3 Bridge Architecture" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="12" y="12" width="736" height="92" rx="12" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="26" y="34" font-size="12" font-weight="700" fill="var(--sl-color-accent-high)">Layer 1 · Router & Nav3 Bridge (opalus-ui-adapter-nav3)</text>
  <rect x="26" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNavDisplay</text>
  <text x="138" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Maps NavEntry backStack + metadata</text>

  <rect x="268" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNav3Metadata</text>
  <text x="380" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Per-entry transition / sourceId</text>

  <rect x="510" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">NavigationEventHandler</text>
  <text x="622" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Predictive back -> externalBackProgress</text>

  <line x1="138" y1="104" x2="138" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="104" x2="380" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="104" x2="622" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="132" width="736" height="92" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="154" font-size="12" font-weight="700" fill="var(--sl-color-white)">Layer 2 · Navigation Compositor (opalus-ui-core · navigation)</text>
  <rect x="26" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="138" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusTransitionHost</text>
  <text x="138" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">LayerRecord stack · transitionSpec · LocalOpalus*</text>

  <rect x="268" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">BackGestureController</text>
  <text x="380" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusSwipeBack · NestedScroll · Handoff</text>

  <rect x="510" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SourceRegistry</text>
  <text x="622" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusMatchedTransitionSource · Alignment</text>

  <line x1="138" y1="224" x2="138" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="224" x2="380" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="224" x2="622" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="252" width="736" height="140" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="274" font-size="12" font-weight="700" fill="var(--sl-color-white)">Layer 3 · Physics Engines & GPU Renderer (opalus-ui-core · animation + navigation)</text>
  <rect x="26" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SlideTransitionEngine</text>
  <text x="138" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Push · M3 · Depth · Blur · Fade</text>

  <rect x="268" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">ZoomPhysicsEngine</text>
  <text x="380" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">2D spring · Pinch · Re-grab</text>

  <rect x="510" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="622" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusCustomMotion</text>
  <text x="622" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusTransition {} · OpalusLayerScope</text>

  <rect x="26" y="342" width="708" height="38" rx="8" fill="var(--sl-color-accent)" opacity="0.14" stroke="var(--sl-color-accent)"/>
  <text x="380" y="365" text-anchor="middle" font-size="11.5" font-weight="700" fill="var(--sl-color-accent-high)">TransitionRenderer · GPU graphicsLayer + CompositingStrategy.Offscreen + Scrim / Shadow / Blur / Morph Clip</text>

</svg>
</div>

For deep dives into `LayerRecord` reconciliation, the `TransitionPhase` state machine, gesture routing, and `OpalusNavDisplay`, see [System Architecture & Nav3 Bridge](../architecture/).

## Complete 17-Preset Reference Matrix

Preset (`OpalusPageTransitions.*`) | `Effect` Enum | Motion Curve / Spring | Default Swipe | Source Morph | Best Use Case
---|---|---|---|---|---
`Ios.Push` | `Effect.IosPush` | 400ms exp decay (`τ=61ms`), parallax `0.30f`, `28.dp` corner | `SwipeDirection.End` (`Anywhere`) | No | Standard iOS hierarchical navigation
`Ios.PushLeadingEdge` | `Effect.IosPush` | Same as `Ios.Push` | `SwipeDirection.End` (`LeadingEdge`) | No | Screens with horizontal carousels or pagers
`Ios.Zoom` | `Effect.IosZoom` | 360ms spring (`k=361, ζ=1.0`), 2D pan + pinch + re-grab | `SwipeDirection.Down` + End + Pinch | **Yes** | iOS 18+ hero card / photo / app gallery expansion
`Ios.FullScreenCover` | `Effect.Slide` | 420ms spring (`k=522.35, ζ=1.0`), 18% scrim | `SwipeDirection.Down` | No | iOS modal full-screen cover
`Material3.ContainerTransform` | `Effect.ContainerTransform` | 480ms critically-damped spring (`28.dp` corner) | `SwipeDirection.End` | **Yes** | Material 3 card/FAB to full-screen morph
`Material3.SharedAxisX` | `Effect.MaterialSharedAxisX` | 460ms spring, `36.dp` X travel, smoothstep fade | `SwipeDirection.End` | No | Horizontal peer steps / onboarding
`Material3.SharedAxisY` | `Effect.MaterialSharedAxisY` | 460ms spring, `36.dp` Y travel, smoothstep fade | `SwipeDirection.End` | No | Vertical hierarchical drill-down
`Material3.SharedAxisZ` | `Effect.MaterialSharedAxisZ` | 460ms spring, `1.08x` outgoing / `0.90x` incoming | `SwipeDirection.End` | No | Parent-child depth zoom without spatial axis
`Material3.FadeThrough` | `Effect.MaterialFadeThrough` | 460ms spring, sequential fade + `0.92x -> 1.0x` scale | `SwipeDirection.End` | No | Unrelated top-level destinations (tabs)
`Material3.Fade` | `Effect.MaterialFade` | 200ms enter / 80ms exit, two-stage `0.80x -> 1.0x` | `SwipeDirection.End` | No | Lightweight floating dialogs or overlays
`HorizontalDepthPush` | `Effect.DepthPush` | 420ms spring, `0.93x` bg scale, `0.12f` parallax | `SwipeDirection.End` | No | Depth-layered horizontal card push
`VerticalDepthPush` | `Effect.BottomPush` | 420ms spring, `0.96x` bg scale, `0.22f` parallax | `SwipeDirection.Down` | No | Bottom-up depth sheet presentation
`CardExpansion` | `Effect.CardLift` | 420ms bouncy spring (`bounce=0.14`), `56.dp` lift fallback | `SwipeDirection.Down` | **Yes** | Playful spring-bounced card expansion
`BlurCrossfade` | `Effect.SoftFocus` | 420ms spring, `12.dp` fg / `14.dp` bg GPU blur | `SwipeDirection.End` | No | Dreamy soft-focus glass / media transitions
`VerticalFadeThrough` | `Effect.DesktopVertical` | 420ms spring, sequential fade + `24.dp` vertical shift | `SwipeDirection.End` | No | Desktop / tablet subtle content swap
`Crossfade` | `Effect.Fade` | 280ms tween crossfade | `SwipeDirection.End` | No | Minimal opacity crossfade
`None` | `Effect.None` | 0ms instant cut | Disabled | No | Reduced motion / instant tab jump

## Documentation Map

- **[System Architecture & Nav3 Bridge](../architecture/)**: Architecture diagrams, state machine, `OpalusTransitionHost`, `OpalusNavDisplay`, and `transitionSpec`.
- **[Building Custom Transitions (Step-by-Step)](../custom-transitions/)**: 7-step tutorial on `opalusTransition {}`, `OpalusLayerScope`, `OpalusTransitionRenderer`, physics specs, and 4 complete recipes.
- **[iOS Transitions](../ios-transitions/)**: `Ios.Push`, `Ios.PushLeadingEdge`, `Ios.Zoom`, `Ios.FullScreenCover`, plus complete `OpalusPageTransition` & Zoom physics parameter tables.
- **[Material 3 Transitions](../material3-transitions/)**: `ContainerTransform`, `SharedAxisX/Y/Z`, `FadeThrough`, `Fade`.
- **[Depth, Blur, Card & Utility Transitions](../depth-and-utility-transitions/)**: `HorizontalDepthPush`, `VerticalDepthPush`, `CardExpansion`, `BlurCrossfade`, `VerticalFadeThrough`, `Crossfade`, `None`.
- **[Interactive Gestures, Source Morph & Handoff](../gestures-and-handoff/)**: `opalusSwipeBack`, `excludeSwipeBack`, `OpalusBackGestureEvent`, `opalusTransitionHandoff`, `rememberOpalusMovableLayer`.
