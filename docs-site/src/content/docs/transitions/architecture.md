---
title: "System Architecture & Nav3 Bridge"
description: "Deep architectural guide to OpalusTransitionHost, TransitionPhase FSM, gesture routing pipeline, and the Jetpack Navigation 3 bridge (OpalusNavDisplay)."
---

## 1. Three-Layer System Architecture

Opalus UI separates **navigation ownership** (your back stack or Jetpack Navigation 3) from **visual layer compositing** (`OpalusTransitionHost`) and **per-frame GPU physics** (`SlideTransitionEngine`, `ZoomPhysicsEngine`, `OpalusCustomMotion`).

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

### Module Responsibilities

Module / Package | Key Public Types | Responsibility
---|---|---
`opalus-ui-core` · `...ui.animation` | `OpalusPageTransition`, `OpalusPageTransitions`, `OpalusMotionCurves`, `OpalusMotionSprings`, `opalusSpring`, `OpalusZoomTransitionOptions`, `OpalusZoomDismissPhysics` | Immutable transition specs, 17 calibrated presets, and spring/curve physics definitions.
`opalus-ui-core` · `...ui.navigation` | `OpalusTransitionHost`, `OpalusTransitionEntry`, `opalusTransition`, `OpalusLayerScope`, `opalusSwipeBack`, `excludeSwipeBack`, `opalusMatchedTransitionSource`, `opalusTransitionHandoff`, `LocalOpalusTransition` | Router-agnostic layer compositor, gesture & scroll handoff coordinator, matched-source anchor registry, and custom transition DSL.
`opalus-ui-adapter-nav3` · `...adapter.nav3` | `OpalusNavDisplay`, `OpalusNav3Metadata`, `OpalusNav3Transitions` | Zero-boilerplate bridge connecting Jetpack Navigation 3 (`NavEntry` / `SceneStrategy`) and `NavigationEventHandler` predictive back to `OpalusTransitionHost`.

## 2. TransitionPhase Finite State Machine

Every entry managed by `OpalusTransitionHost` lives inside a `LayerRecord` keyed by `LayerKey(contentKey, occurrence)`. Keeping outgoing layers mounted until their exit animation reaches rest guarantees zero premature disposal, preserves scroll positions on covered pages, and allows mid-flight interruption.

<div class="opalus-diagram">
<svg viewBox="0 0 760 192" role="img" aria-label="TransitionPhase Finite State Machine" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="20" y="76" width="106" height="44" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="73" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Entering</text>

  <rect x="176" y="76" width="106" height="44" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)" stroke-width="2"/>
  <text x="229" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Entered</text>

  <rect x="336" y="24" width="110" height="44" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="391" y="51" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Dragging</text>

  <rect x="336" y="132" width="110" height="44" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="391" y="159" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Cancelling</text>

  <rect x="504" y="76" width="100" height="44" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="554" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Exiting</text>

  <rect x="642" y="76" width="98" height="44" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="691" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Settling</text>

  <line x1="126" y1="98" x2="172" y2="98" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <text x="149" y="82" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">progress -> 1</text>

  <path d="M 282 84 Q 308 46 332 46" fill="none" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <text x="292" y="42" text-anchor="middle" font-size="9.5" fill="var(--sl-color-accent-high)">Swipe / Re-grab</text>

  <line x1="391" y1="68" x2="391" y2="128" stroke="var(--sl-color-gray-3)" stroke-width="1.6" marker-end="url(#op-arrow-muted)"/>
  <text x="444" y="114" text-anchor="start" font-size="9" fill="var(--sl-color-gray-2)">Below threshold / Veto</text>

  <path d="M 336 154 Q 260 154 229 124" fill="none" stroke="var(--sl-color-gray-3)" stroke-width="1.6" marker-end="url(#op-arrow-muted)"/>

  <path d="M 446 46 Q 486 46 520 74" fill="none" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <line x1="282" y1="98" x2="500" y2="98" stroke="var(--sl-color-accent)" stroke-width="1.5" stroke-dasharray="4 3" marker-end="url(#op-arrow)"/>
  <text x="498" y="44" text-anchor="middle" font-size="9.5" fill="var(--sl-color-accent-high)">Pop / Commit</text>

  <line x1="604" y1="98" x2="638" y2="98" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <text x="621" y="85" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Zoom card lands</text>

  <path d="M 73 76 Q 73 16 332 34" fill="none" stroke="var(--sl-color-accent)" stroke-width="1.2" stroke-dasharray="4 3" marker-end="url(#op-arrow)"/>
  <text x="215" y="18" text-anchor="middle" font-size="9.5" fill="var(--sl-color-gray-2)">Re-grab mid-flight (OpalusGestureInterruption)</text>

  <text x="691" y="142" text-anchor="middle" font-size="9.5" fill="var(--sl-color-gray-2)">Layer removed</text>

</svg>
</div>

Phase | Meaning
---|---
`TransitionPhase.Entering` | Newly pushed entry animating from `progress = 0f` toward `1f`.
`TransitionPhase.Entered` | Fully presented at rest (`progress == 1f`, `isRunning == false`).
`TransitionPhase.Dragging` | Actively driven by user touch/mouse drag, nested scroll handoff, or OS predictive back.
`TransitionPhase.Cancelling` | Gesture released below threshold (or vetoed via `WillCommit.cancel()`), rebounding back to `1f`.
`TransitionPhase.Exiting` | Dismissal committed or route popped; animating toward `0f` before removal.
`TransitionPhase.Settling` | Zoom card has visually landed back on its source anchor while background recession finishes settling.

## 3. Input & Gesture Routing Pipeline

<div class="opalus-diagram">
<svg viewBox="0 0 760 116" role="img" aria-label="Input & Gesture Routing Pipeline" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="12" y="24" width="136" height="68" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)"/>
  <text x="80" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">1. Pointer / System Back</text>
  <text x="80" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Touch, Mouse, Trackpad, OS Edge</text>
  <line x1="148" y1="58" x2="162" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="166" y="24" width="136" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="234" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">2. excludeSwipeBack()</text>
  <text x="234" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Initial pass pointer denylist</text>
  <line x1="302" y1="58" x2="316" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="320" y="24" width="136" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="388" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">3. opalusTransitionHandoff</text>
  <text x="388" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Optional PiP / floating claim</text>
  <line x1="456" y1="58" x2="470" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="474" y="24" width="136" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)"/>
  <text x="542" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">4. opalusSwipeBack + NestedScroll</text>
  <text x="542" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">2D Zoom / Edge / Top-of-list</text>
  <line x1="610" y1="58" x2="624" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="628" y="24" width="120" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.6"/>
  <text x="688" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">5. BackGestureController</text>
  <text x="688" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">OpalusBackGestureEvent + WillCommit veto</text>

</svg>
</div>

Install modifiers on `OpalusTransitionHost` in order: `Modifier.opalusTransitionHandoff(...)` **before** `Modifier.opalusSwipeBack()`. Inside child controls that need raw horizontal drags (sliders, color wheels, canvases), attach `Modifier.excludeSwipeBack()` so the pointer ID is added to the exclusion set during `PointerEventPass.Initial`.

## 4. Nav3 Bridge (`OpalusNavDisplay`) & `transitionSpec` Precedence

`OpalusNavDisplay` bridges Jetpack Navigation 3's `backStack` + `entryProvider` + `entryDecorators` directly to `OpalusTransitionHost`, while registering a `NavigationEventHandler` so Android predictive back gestures stream live progress into `externalBackProgress`.

```text
Transition Resolution Precedence (highest -> lowest):
1. transitionSpec(from: T?, to: T)             // Route-pair dynamic override (supports replace & push)
2. OpalusNav3Metadata / entry.transition       // Per-destination metadata or entry transition
3. OpalusTransitionHost / OpalusNavDisplay     // Global fallback (default: OpalusPageTransitions.Ios.Push)
```

### Live Demo: Dynamic Route-Pair `transitionSpec`

<div class="compose-demo" style="height: 460px"><iframe src="../../compose/index.html?id=transitionDynamicSpec" title="Dynamic transitionSpec Demo" loading="lazy"></iframe></div>

### Jetpack Navigation 3 Usage

```kotlin
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNav3Metadata
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.navigation.OpalusGestureMode
import io.github.opalusui.opalus.ui.navigation.opalusSwipeBack

OpalusNavDisplay(
    backStack = backStack,
    onBack = { if (backStack.size > 1) backStack.removeLast() },
    transition = OpalusPageTransitions.Ios.Push,
    transitionSpec = { from, to ->
        when {
            to is Route.Settings -> OpalusPageTransitions.Material3.SharedAxisZ
            to is Route.PlayerModal -> OpalusPageTransitions.VerticalDepthPush
            else -> null // fall back to entry metadata or default transition
        }
    },
    gesturesEnabled = true,
    gestureMode = OpalusGestureMode.Hybrid,
    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
    entryProvider = entryProvider {
        entry<Route.Home> { HomeScreen() }
        entry<Route.Detail>(
            metadata = OpalusNav3Metadata.transition(
                transition = OpalusPageTransitions.Ios.Zoom,
                sourceId = "hero-card",
            )
        ) { DetailScreen() }
    },
)
```

### Ergonomic Overload: Zero-Boilerplate `OpalusNavDisplay` (Recommended)

`opalus-ui-adapter-nav3` ships an ergonomic overload that consolidates 4 repetitive glue blocks into a single declaration:

1. **Auto-wrapped `NavEntry`**: Replace manual `entryProvider` wiring with `contentKey`, `entryMetadata`, and a trailing `content: @Composable (T) -> Unit`.
2. **Built-in `opalusSwipeBack()`**: Automatically attaches `.opalusSwipeBack()` whenever effective gestures are enabled and `gestureMode` allows Opalus gestures (`Hybrid` / `OpalusOnly`); set `attachSwipeBack = false` to customize modifier parameters manually.
3. **Unified dismiss guard (`onDismissRequest`)**: Routes both system back (`onBack`) and interactive swipe commits (`OpalusBackGestureEvent.WillCommit`, auto-calling `event.cancel()`) through one `(top: T, proceed: () -> Unit)` callback.
4. **Nested host occlusion awareness**: `disableGesturesWhenCovered = true` (default) automatically ANDs `gesturesEnabled` with `LocalOpalusAboveTransition.current == null`, preventing covered nested hosts from intercepting swipes.

```kotlin
OpalusNavDisplay(
    backStack = backStack,
    onBack = { if (backStack.size > 1) backStack.removeLast() },
    onDismissRequest = { top, proceed ->
        if (top is Route.Editor && hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            proceed()
        }
    },
    contentKey = { it.key },
    entryMetadata = { route ->
        if (route is Route.Detail) OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Zoom) + OpalusNav3Metadata.source(route.sourceId)
        else emptyMap()
    },
) { route ->
    when (route) {
        Route.Home -> HomeScreen()
        is Route.Detail -> DetailScreen(route)
        is Route.Editor -> EditorScreen(route)
    }
}
```

Additional shortcut parameters:

Parameter | Type | Default | Description
---|---|---|---
`attachSwipeBack` | `Boolean` | `true` | Auto-attaches `.opalusSwipeBack()` when gestures are enabled and `gestureMode` allows Opalus gestures.
`disableGesturesWhenCovered` | `Boolean` | `true` | Auto-disables gestures when `LocalOpalusAboveTransition.current != null` in nested hosts.
`onDismissRequest` | `((top: T, proceed: () -> Unit) -> Unit)?` | `null` | Unified guard for both system back and swipe-back `WillCommit`; call `proceed()` to confirm pop.
`contentKey` | `(T) -> Any` | `{ it }` | Maps each route to `NavEntry.contentKey`.
`entryMetadata` | `(T) -> Map<String, Any>` | `{ emptyMap() }` | Provides per-route `NavEntry.metadata` (e.g., `OpalusNav3Metadata.transition(...) + OpalusNav3Metadata.source(...)`).
`content` | `@Composable (T) -> Unit` | Required | Trailing screen composable automatically wrapped into `NavEntry`.

## 5. Complete API Reference

### `OpalusTransitionHost` (`opalus-ui-core` · `io.github.opalusui.opalus.ui.navigation`)

```kotlin
@Composable
fun <T : Any> OpalusTransitionHost(
    entries: List<OpalusTransitionEntry<T>>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    transition: OpalusPageTransition = OpalusPageTransitions.Ios.Push,
    transitionSpec: ((from: T?, to: T) -> OpalusPageTransition?)? = null,
    gesturesEnabled: Boolean = true,
    durationScale: Float = 1f,
    onBackProgress: ((Float) -> Unit)? = null,
    onGestureEvent: ((OpalusBackGestureEvent) -> Unit)? = null,
    externalBackProgress: Float? = null,
    gestureMode: OpalusGestureMode = OpalusGestureMode.Hybrid,
    stackSnapshot: () -> List<Any> = { entries.map { it.key } },
)
```

Parameter | Type | Default | Description
---|---|---|---
`entries` | `List<OpalusTransitionEntry<T>>` | Required | Ordered back-stack entries from root (index 0) to top (last index).
`onBack` | `() -> Unit` | Required | Invoked when an interactive back gesture commits or Escape/back is triggered.
`modifier` | `Modifier` | `Modifier` | Host modifier; attach `.opalusSwipeBack()` and optional `.opalusTransitionHandoff(...)` here.
`transition` | `OpalusPageTransition` | `OpalusPageTransitions.Ios.Push` | Default transition when neither `transitionSpec` nor `entry.transition` overrides it.
`transitionSpec` | `((from: T?, to: T) -> OpalusPageTransition?)?` | `null` | Highest-priority dynamic transition selector receiving the previous (`from`) and target (`to`) route keys. Supports both push and replace transitions.
`gesturesEnabled` | `Boolean` | `true` | Master switch enabling or disabling interactive back gestures on this host.
`durationScale` | `Float` | `1f` | Multiplier for animation durations (e.g., `3f` for slow-motion inspection; `0f` for instant).
`onBackProgress` | `((Float) -> Unit)?` | `null` | Streams live interactive back progress in `0f..1f`.
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | Receives lifecycle events (`Started`, `ThresholdReached`, `ThresholdRetreated`, `WillCommit`, `WillCancel`). Call `event.cancel()` to veto dismissal.
`externalBackProgress` | `Float?` | `null` | System predictive back progress (`0f..1f`), or `null` when no system gesture is active.
`gestureMode` | `OpalusGestureMode` | `OpalusGestureMode.Hybrid` | Controls gesture ownership: `Hybrid`, `SystemOnly`, `OpalusOnly`, or `Disabled`.
`stackSnapshot` | `() -> List<Any>` | `{ entries.map { it.key } }` | Returns the latest live stack keys synchronously, guarding against rapid double-pops before the next recomposition.

### `OpalusTransitionEntry<T : Any>`

Parameter | Type | Default | Description
---|---|---|---
`key` | `T` | Required | Logical route key passed to `transitionSpec` and exposed on `OpalusTransitionState.key`.
`contentKey` | `Any` | `key` | Stable composition slot identity. Keep stable across state updates to preserve scroll & remember state.
`transition` | `OpalusPageTransition?` | `null` | Per-entry transition override (used when `transitionSpec` returns `null`).
`sourceId` | `Any?` | `null` | Matched source anchor ID registered via `Modifier.opalusMatchedTransitionSource(id)` for `Ios.Zoom`, `ContainerTransform`, or `CardExpansion`.
`fallback` | `VirtualZoomAnchor?` | `null` | Optional virtual fallback rect `(x, y, scale)` in normalized host coordinates if `sourceId` scrolled off-screen.
`content` | `@Composable () -> Unit` | Required | Destination page composable.

### `OpalusNavDisplay` (`opalus-ui-adapter-nav3` · `io.github.opalusui.opalus.ui.adapter.nav3`)

Parameter | Type | Default | Description
---|---|---|---
`backStack` | `List<T>` | Required | Navigation 3 back stack ordered from root to top.
`onBack` | `() -> Unit` | `{}` | Callback to pop the top destination from `backStack`.
`modifier` | `Modifier` | `Modifier` | Modifier applied to the internal `OpalusTransitionHost`.
`entryDecorators` | `List<NavEntryDecorator<T>>` | `listOf(rememberSaveableStateHolderNavEntryDecorator())` | Nav3 decorators preserving `rememberSaveable` state and ViewModel scoping.
`transition` | `OpalusPageTransition` | `OpalusPageTransitions.Ios.Push` | Default transition when neither `transitionSpec` nor `OpalusNav3Metadata` specifies one.
`transitionSpec` | `((from: T?, to: T) -> OpalusPageTransition?)?` | `null` | Dynamic route-pair transition override.
`gesturesEnabled` | `Boolean` | `true` | Enables interactive back gestures.
`durationScale` | `Float` | `1f` | Global animation speed multiplier.
`onBackProgress` | `((Float) -> Unit)?` | `null` | Live back progress callback (`0f..1f`).
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | Interactive gesture lifecycle event callback.
`gestureMode` | `OpalusGestureMode` | `OpalusGestureMode.Hybrid` | Controls system predictive back vs Opalus gesture arbitration.
`entryProvider` | `(key: T) -> NavEntry<T>` | Required | Navigation 3 entry provider resolving keys into `NavEntry` instances.

### `OpalusNav3Metadata` & `LocalOpalus*` CompositionLocals

- `OpalusNav3Metadata.transition(transition: OpalusPageTransition, sourceId: Any? = null, fallback: VirtualZoomAnchor? = null): Map<String, Any>` — Attaches transition and optional source morph anchor metadata to a Nav3 `NavEntry`.
- `LocalOpalusTransition` (`OpalusTransitionState?`) — Observable state of the **current** page (`progress`, `coveredProgress`, `gestureProgress`, `visualProgress`, `timeProgress`, `elapsedDurationMillis`, `totalDurationMillis`, `durationScale`, `phase`, `isExiting`, `isDragging`, `isRunning`, `velocity`, `sourceBounds`, `toInterruptionContext()`).
- `LocalOpalusAboveTransition` (`OpalusTransitionState?`) — Observable state of the **covering** page directly above this entry, or `null` when uncovered.
- `LocalOpalusNavigationState` (`OpalusNavigationState?`) — Whole-stack state (`top`, `depth`, `isRunning`, `isInteractionBlocked`, `canInterruptTop`, `get(index)`).
- `OpalusTransitionHostState` / `rememberOpalusTransitionHostState()` — Optional host state handle exposing `navigation`, `topTransition`, `canInterruptTop`, and `shouldConsumeSystemBack()` so custom hosts (including `OpalusNavDisplay` on Android) can enforce `OpalusGestureInterruption` on system back commits without disabling their back handler.
- `Modifier.opalusTransitionClickable(onClick: () -> Unit)` — Re-entry-safe click modifier that automatically ignores taps while `isInteractionBlocked` is true or when covered by an upper layer, and suppresses unwanted desktop focus scrolling on mouse clicks.
