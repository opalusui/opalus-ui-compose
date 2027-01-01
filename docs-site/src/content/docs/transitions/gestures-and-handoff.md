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
`edgeOnly` | `Boolean` | `false` | Requires gestures to start within `edgeWidth` of the leading edge.
`edgeWidth` | `Dp` | `20.dp` | Active edge hit strip width when `edgeOnly` or `LeadingEdge` is active.
`threshold` | `Float?` | `null` | Custom commit fraction in `0f..1f`.
`flingVelocity` | `Float` | `450f` | Velocity (dp/s) that commits dismissal even below `threshold`.
`cancelVelocity` | `Float` | `150f` | Opposite velocity (dp/s) that cancels dismissal even past `threshold`.
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | Fallback region (`Anywhere` or `LeadingEdge`).
`acceptStart` | `(Offset, IntSize, PointerType) -> Boolean` | `{ _, _, _ -> true }` | Custom start predicate receiving down position, host size, and pointer type (Touch/Mouse/Stylus).
`shouldCommit` | `((SwipeRelease) -> Boolean)?` | `null` | Custom release commit predicate receiving `SwipeRelease(fraction, velocityDpPerSecond)`.
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | Per-modifier gesture lifecycle callback (`Started`, `ThresholdReached`, `ThresholdRetreated`, `WillCommit`, `WillCancel`).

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
