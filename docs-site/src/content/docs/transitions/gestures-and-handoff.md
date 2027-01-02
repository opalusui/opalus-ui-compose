---
title: "Interactive Gestures & Transition Handoff"
description: "Complete guide and API reference for opalusSwipeBack, excludeSwipeBack, OpalusBackGestureEvent vetoing, opalusTransitionHandoff (PiP / floating dock), and rememberOpalusMovableLayer."
---

## 1. Interactive Back Gestures, Exclusion Zones & Dismissal Veto

Test all three capabilities live below: swipe right anywhere to inspect real-time `OpalusBackGestureEvent` emissions, drag the slider inside `Modifier.excludeSwipeBack()` without triggering back navigation, and toggle **Veto in WillCommit** to intercept dismissal and smoothly rebound the page.

<div class="compose-demo" style="height: 460px"><iframe src="../../compose/index.html?id=transitionGestures" title="Interactive Gestures & Veto Demo" loading="lazy"></iframe></div>

### `Modifier.opalusSwipeBack` Parameters (`opalus-ui-core` · `io.github.opalusui.opalus.ui.navigation`)

Parameter | Type | Default | Description
---|---|---|---
`enabled` | `Boolean` | `true` | Enables or disables swipe-back tracking.
`direction` | `SwipeDirection?` | `null` | Overrides the active transition's default swipe axis when non-null.
`edgeWidth` | `Dp` | `20.dp` | Active edge hit strip width when `BackGestureRegion.LeadingEdge` is active.
`threshold` | `Float?` | `null` | Custom commit fraction in `0f..1f`.
`flingVelocity` | `Float` | `450f` | Velocity (dp/s) that commits dismissal even below `threshold`.
`cancelVelocity` | `Float` | `150f` | Opposite velocity (dp/s) that cancels dismissal even past `threshold`.
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | Fallback region (`Anywhere`, `LeadingEdge`, or `HandleOnly`).
`canStartGesture` | `((Offset, IntSize, SwipeDirection, PointerType) -> Boolean)?` | `null` | Custom start predicate receiving down position, host size, resolved swipe direction, and pointer type (Touch/Mouse/Stylus).
`shouldCommit` | `((SwipeRelease) -> Boolean)?` | `null` | Custom release commit predicate receiving `SwipeRelease(fraction, velocityDpPerSecond)`.
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | Per-modifier gesture lifecycle callback (`Started`, `ThresholdReached`, `ThresholdRetreated`, `WillCommit`, `WillCancel`).
`scrollHandoff` | `OpalusScrollHandoff?` | `null` | Overrides the active transition's nested vertical scroll handoff policy (`AtRestOnly`, `Continuous`, or `Disabled`).
`canStartGesture` | `((Offset, IntSize, SwipeDirection) -> Boolean)?` | `null` | Direction-aware start predicate evaluated for both direct drags and nested scroll handoffs.

### Region Control & Nested Scroll Handoff (`excludeSwipeBack`, `swipeBackHandle`, `opalusScrollHandoff`)

Modifier / Type | Signature / Values | Description
---|---|---
`Modifier.excludeSwipeBack` | `(enabled: Boolean = true, directions: Set<SwipeDirection>? = null)` | Excludes this composable's hit area from starting swipe-back. Pass `directions` to block only specific axes (e.g., horizontal carousels while keeping vertical dismiss). Always wins over `swipeBackHandle`.
`Modifier.swipeBackHandle` | `(enabled: Boolean = true, directions: Set<SwipeDirection>? = null)` | Marks a composable as an explicit swipe-back handle. Required under `BackGestureRegion.HandleOnly`, and also opens an additional drag handle outside the edge strip under `LeadingEdge`.
`Modifier.opalusScrollHandoff` | `(policy: OpalusScrollHandoff)` | Overrides vertical scroll handoff on a specific scrollable container (innermost modifier wins).
`OpalusScrollHandoff` | `AtRestOnly` · `Continuous` · `Disabled` | `AtRestOnly` (default) hands off only when the drag starts at the top/bottom boundary; `Continuous` hands off mid-scroll upon hitting the boundary and returns scroll control if reversed back to `0`; `Disabled` keeps boundary drags inside the scrollable (ideal for pull-to-refresh or handle-only sheets).

> `OpalusNavStack` also exposes `backGestureRegion`, `scrollHandoff`, and `canStartGesture` directly and forwards them to `Modifier.opalusSwipeBack`.

## 2. Transition Handoff (`opalusTransitionHandoff` & `rememberOpalusMovableLayer`)

Transition Handoff lets a user drag a full-screen route (such as a video player or call screen) directly out of `OpalusTransitionHost` and launch it along a **velocity-inheriting cubic Hermite curve** (`handoffFrame` / `animateHandoff`) into a Picture-in-Picture mini-player or floating dock—without recreating the live Compose subtree when paired with `rememberOpalusMovableLayer`!

<div class="compose-demo" style="height: 460px"><iframe src="../../compose/index.html?id=transitionHandoff" title="Transition Handoff PiP Demo" loading="lazy"></iframe></div>

### `Modifier.opalusTransitionHandoff` & `HandoffFlight` API

Symbol / Parameter | Type | Default | Description
---|---|---|---
`claim` | `(HandoffDrag) -> Boolean` | Required | Decides whether this drag should be claimed for handoff (runs before `opalusSwipeBack`).
`drag` | `(HandoffDrag) -> HandoffPose` | `{ HandoffPose(it.displacement) }` | Maps live drag state (`displacement`, `hostSize`, `velocity`) to `HandoffPose(offset, scale, alpha)`.
`release` | `(HandoffDrag) -> HandoffTarget?` | Required | Return a `HandoffTarget(pose, durationMillis, inheritVelocity, onReached)` to fly to the dock, or `null` to spring back.
`handoffFrame` / `animateHandoff` | Pure / `suspend fun` | `durationMillis = 300` | Cubic Hermite flight curve preserving initial release velocity (px/s) with zero final derivative.
`rememberOpalusMovableLayer` | `<K : Any> (initial: K, content) -> OpalusMovableLayer<K>` | — | Wraps `movableContentOf` so one live Compose subtree can move cleanly between `Slot(Route)` and `Slot(PiP)` via `moveTo(destination)`.
