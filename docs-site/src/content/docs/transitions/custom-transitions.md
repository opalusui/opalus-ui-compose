---
title: "Building Custom Transitions (DSL Guide)"
description: "Complete 7-step developer tutorial for building zero-recomposition custom page transitions with opalusTransition {}, OpalusLayerScope, OpalusGestureSpec, and OpalusTransitionRenderer."
---

When the 17 built-in presets are not enough, `opalus-ui-core` provides a declarative, zero-recomposition DSL (`opalusTransition { ... }`) that hooks directly into `OpalusTransitionHost`'s physics compositor, gesture interruption engine, and `graphicsLayer` render pipeline.

## Live Demo: 3 Custom Transitions Built with `opalusTransition {}`

<div class="compose-demo" style="height: 500px"><iframe src="../../compose/index.html?id=transitionCustomDsl" title="Custom Transition DSL Playground" loading="lazy"></iframe></div>

## How Custom Transitions Work Under the Hood

<div class="opalus-diagram">
<svg viewBox="0 0 760 116" role="img" aria-label="Custom Transition Zero-Recomposition Pipeline" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="14" y="24" width="136" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)"/>
  <text x="82" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">opalusTransition { }</text>
  <text x="82" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Built once / remembered</text>
  <line x1="150" y1="58" x2="164" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="168" y="24" width="138" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="237" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">OpalusCustomMotion</text>
  <text x="237" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">enter / exit / front / back / renderer</text>
  <line x1="306" y1="58" x2="320" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="324" y="24" width="132" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="390" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">TransitionLayers</text>
  <text x="390" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Stable Box slot (no remount)</text>
  <line x1="456" y1="58" x2="470" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="474" y="24" width="136" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.6"/>
  <text x="542" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">graphicsLayer { }</text>
  <text x="542" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Reuses OpalusLayerScope (0 recomposition)</text>
  <line x1="610" y1="58" x2="624" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="628" y="24" width="120" height="68" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-accent)"/>
  <text x="688" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">Auto Offscreen + RenderEffect</text>
  <text x="688" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Triggered when 0 < alpha < 1 or blur > 0dp</text>

</svg>
</div>

Key architectural guarantees verified in `CustomTransition.kt`:

1. **Zero Recomposition Per Frame**: `foreground {}` and `background {}` run exclusively inside `Modifier.graphicsLayer {}` during the draw/layer phase—your destination composable never recomposes while animating.
2. **Reused Receiver (`OpalusLayerScope`)**: One `OpalusLayerScope` instance is remembered per layer and reset to identity defaults (`translation = 0`, `scale = 1`, `alpha = 1`, `rotation = 0`, `cornerRadius = 0.dp`, `blur = 0.dp`) before every frame.
3. **Automatic `CompositingStrategy.Offscreen`**: Whenever `0.001f < alpha < 0.999f` or `blur > 0.dp`, Opalus automatically switches `layer.compositingStrategy = CompositingStrategy.Offscreen` to prevent translucent child overlap artifacts, and reverts to `Auto` at rest.
4. **Stable Slot Preservation**: `TransitionLayers` keeps the exact same `Box` slot when another page starts covering this entry, so `LazyColumn` scroll positions and `remember` state are never lost.

---

## Step-by-Step Guide: Build Your Own Transition in 7 Steps

### Step 1 · Understand the Normalized Progress Model

Every custom transition is a pure function of normalized floats exposed on `OpalusLayerScope`:

- **`progress` (`0f..1f`)**: `0f` = completely off-screen / dismissed; `1f` = fully presented at rest. Drives the **foreground** (incoming or exiting) page. Tip: define `val t = 1f - progress` so `t = 1f` means fully away and `t = 0f` means at rest!
- **`coveredProgress` (`0f..1f`)**: How much the **background** (covered) page is covered by the page above it (`0f` = completely uncovered, `1f` = completely covered). Use this inside `background {}`.
- **`gestureProgress` (`0f..1f`)**: Live interactive dismissal progress (`0f` at rest, `1f` fully dismissed).
- **`isExiting` (`Boolean`)**: `true` once dismissal is committed or route is popped—lets you design **asymmetric** enter vs exit choreography!

### Step 2 · Configure Motion Physics (`motion` & `exitMotion`)

Always prefer physics springs (`opalusSpring(...)` or `OpalusMotionSprings.*`) over rigid tweens so mid-flight gesture interruptions inherit velocity seamlessly. You can set a snappier `exitMotion` for dismissals:

```kotlin
val myTransition = opalusTransition {
    // Notice: bounce is a Double! 0.0 = critically damped (no overshoot), 0.12 = playful bounce
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    exitMotion = opalusSpring(durationMillis = 360, bounce = 0.0)
}
```

### Step 3 · Transform Foreground & Background (`OpalusLayerScope`)

Every spatial property inside `foreground {}` and `background {}` uses **pixels** (use `width`, `height`, or `dpValue * density`), except `cornerRadius` and `blur` which take **`Dp`** directly:

```kotlin
val tiltReveal = opalusTransition {
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    foreground {
        val t = 1f - progress
        translationX = width * 0.85f * t   // slides in from the right
        rotationZ = 9f * t                 // subtle 9-degree tilt that levels to 0°
        scale = 1f - 0.12f * t             // grows from 0.88x to 1.0x
        cornerRadius = (28f * t).dp        // rounded card corners straighten to 0.dp
    }
    background {
        scale = 1f - 0.06f * coveredProgress
        alpha = 1f - 0.22f * coveredProgress
        blur = (6f * coveredProgress).dp   // GPU clamp blur on covered page
    }
}
```

### Step 4 · Wire Up Interactive Gestures (`gesture { ... }`)

Match the gesture direction to your visual travel! If your page enters from the bottom (`translationY`), set `direction = SwipeDirection.Down`; if it enters from the right (`translationX`), use `SwipeDirection.End`:

```kotlin
gesture {
    direction = SwipeDirection.Down       // End, Start, Down, Up
    threshold = 0.28f                     // commit when dragged past 28% (null = engine default)
    region = BackGestureRegion.Anywhere   // Anywhere, LeadingEdge, or HandleOnly
    reference = GestureReference.Host     // Host (fixed viewport) or MovingLayer (tracks layer)
    interruption = OpalusGestureInterruption(
        enteringRange = 0f..1f,           // null disables mid-push takeover
        exitingRange = 0f..0.8f,          // block takeover in final 20% of exit
        reboundingRange = 0f..1f,         // null disables cancel-rebound takeover
        progressBasis = OpalusInterruptionProgressBasis.Time,
    )
    mode = OpalusGestureMode.Hybrid       // optional per-transition override
}
```

### Step 5 · Advanced Drawing with `OpalusTransitionRenderer`

When `graphicsLayer` transforms aren't enough (for example, drawing a dynamic dimming scrim, a radial spotlight mask, or a custom border glow synchronized to `state.progress`), assign `renderer = OpalusTransitionRenderer { state, content -> ... }`.

> **Golden Rules for `OpalusTransitionRenderer`**:
> 1. Invoke `content()` **exactly once** so the destination subtree is never duplicated or dropped.
> 2. Read `state.progress` / `state.coveredProgress` **only inside `drawWithContent` or `graphicsLayer`**, never directly in the composable body, to keep recomposition at zero.

```kotlin
val scrimReveal = opalusTransition {
    motion = opalusSpring(durationMillis = 420, bounce = 0.0)
    foreground {
        translationY = height * (1f - progress)
        cornerRadius = (24f * (1f - progress)).dp
    }
    renderer = OpalusTransitionRenderer { state, content ->
        Box(
            Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    // Subtle top highlight that fades out as the sheet settles
                    val rimAlpha = (1f - state.progress).coerceIn(0f, 1f) * 0.25f
                    if (rimAlpha > 0.001f) {
                        drawRect(Color.White.copy(alpha = rimAlpha))
                    }
                }
        ) {
            content()
        }
    }
    gesture { direction = SwipeDirection.Down }
}
```

### Step 6 · Translucent Overlays (`opaque = false`) & Production Pitfalls

- **Translucent modals / sheets**: By default `opaque = true`, allowing the host to optimize fully covered layers underneath. If your destination has a translucent or blurred backdrop revealing the previous page at rest, set `opaque = false`!
- **Preventing white flashes on first/last frames**: Ensure your page root paints an explicit opaque background (e.g., `Modifier.background(MaterialTheme.colorScheme.surface)`) unless `opaque = false`, and remember your custom transition (`val t = remember { opalusTransition { ... } }`) or declare it as a top-level `val`.
- **Never retain `OpalusLayerScope`**: The receiver is mutated in-place on every frame—only read/write its properties synchronously inside `foreground {}` / `background {}`.
- **Respecting `scaleCoveredPage`**: Setting `scaleCoveredPage = false` clamps the background layer's `scaleX/scaleY` to `1f` even if `background {}` writes `scale`—handy when toggling reduced motion.

### Step 7 · Ready-to-Use Production Recipes

```kotlin
// Recipe 1: Diagonal Tilt-Reveal (interactive right swipe)
val TiltRevealTransition = opalusTransition {
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    exitMotion = opalusSpring(durationMillis = 380, bounce = 0.0)
    foreground {
        val t = 1f - progress
        translationX = width * 0.85f * t
        rotationZ = 9f * t
        scale = 1f - 0.12f * t
        cornerRadius = (28f * t).dp
    }
    background {
        scale = 1f - 0.06f * coveredProgress
        alpha = 1f - 0.22f * coveredProgress
        blur = (6f * coveredProgress).dp
    }
    gesture {
        direction = SwipeDirection.End
        threshold = 0.30f
    }
}

// Recipe 2: 3D Page Flip (Y-axis rotation with midpoint alpha handoff)
val Flip3DTransition = opalusTransition {
    motion = tween(480, easing = OpalusMotionCurves.IosPush)
    foreground {
        rotationY = 90f * (1f - progress)
        alpha = if (progress < 0.5f) 0f else ((progress - 0.5f) * 2f)
        scale = 0.92f + 0.08f * progress
    }
    background {
        rotationY = -90f * coveredProgress
        alpha = if (coveredProgress > 0.5f) 0f else (1f - coveredProgress * 2f)
        scale = 1f - 0.08f * coveredProgress
    }
    gesture {
        direction = SwipeDirection.End
        threshold = 0.35f
    }
}

// Recipe 3: Translucent Blur Curtain (keeps previous page visible & blurred)
val BlurCurtainTransition = opalusTransition {
    motion = opalusSpring(durationMillis = 440, bounce = 0.05)
    opaque = false
    foreground {
        val t = 1f - progress
        translationY = height * 0.35f * t
        scale = 0.94f + 0.06f * progress
        alpha = progress
        cornerRadius = (24f * t).dp
    }
    background {
        blur = (14f * coveredProgress).dp
        scale = 1f - 0.04f * coveredProgress
    }
    gesture {
        direction = SwipeDirection.Down
        threshold = 0.25f
    }
}
```

## Complete Custom DSL API Reference

### `OpalusTransitionBuilder` (`opalusTransition { ... }`)

Property / Method | Type | Default | Description
---|---|---|---
`motion` | `FiniteAnimationSpec<Float>` | `spring()` | Enter animation spec driving `progress` from `0f -> 1f` (also used for exit if `exitMotion` is `null`).
`exitMotion` | `FiniteAnimationSpec<Float>?` | `null` | Optional separate exit animation spec (`1f -> 0f`).
`renderer` | `OpalusTransitionRenderer?` | `null` | Optional custom composable wrapper for scrims/clips around `content()`.
`scaleCoveredPage` | `Boolean` | `true` | When `false`, locks background `scaleX/scaleY` to `1f`.
`opaque` | `Boolean` | `true` | Set `false` for translucent overlays that keep the previous page visible at rest.
`foreground(block)` | `OpalusLayerScope.() -> Unit` | `null` | Per-frame GPU transform for the entering/exiting top layer.
`background(block)` | `OpalusLayerScope.() -> Unit` | `null` | Per-frame GPU transform for the covered underlying layer.
`gesture(block)` | `OpalusGestureSpec.() -> Unit` | Default | Configures interactive swipe direction, threshold, edge region, hit bounds, and interruption rules.

### `OpalusLayerScope` Properties

Property | Type | Unit / Range | Default (per frame) | Description
---|---|---|---|---
`state` | `OpalusTransitionState` | Read-only | Current layer | Full transition state (`phase`, `velocity`, `sourceBounds`, etc.).
`progress` | `Float` | `0f..1f` | Read-only | Foreground progress (`0f` away, `1f` presented).
`coveredProgress` | `Float` | `0f..1f` | Read-only | Background coverage progress (`0f` exposed, `1f` covered).
`gestureProgress` | `Float` | `0f..1f` | Read-only | Live interactive dismissal fraction.
`isExiting` | `Boolean` | `true/false` | Read-only | True after pop/dismissal is committed.
`width` / `height` | `Float` | Pixels | Layer size | Current layer pixel dimensions.
`density` | `Float` | px/dp | Screen density | Display density for converting custom `Dp` offsets to px.
`translationX` / `Y` | `Float` | Pixels | `0f` | Horizontal / vertical translation in pixels.
`scale` | `Float` | Multiplier | `1f` | Uniform scale applied to both `scaleX` and `scaleY`.
`alpha` | `Float` | `0f..1f` | `1f` | Layer opacity (clamped to `0f..1f`; auto-enables Offscreen when translucent).
`rotationX` / `Y` / `Z` | `Float` | Degrees | `0f` | 3D X/Y tilt or 2D Z rotation in degrees.
`cornerRadius` | `Dp` | `>= 0.dp` | `0.dp` | Dynamic rounded-rect clipping radius (`clip = true` when `> 0.dp`).
`blur` | `Dp` | `>= 0.dp` | `0.dp` | GPU clamped blur radius via `RenderEffect` (auto-enables Offscreen).

### `OpalusGestureSpec` & `OpalusGestureInterruption`

Property | Type | Default | Description
---|---|---|---
`direction` | `SwipeDirection` | `SwipeDirection.End` | Dismiss gesture axis: `End`, `Start`, `Down`, or `Up`.
`threshold` | `Float?` | `null` | Fraction (`0f..1f`) required to commit dismissal on release.
`region` | `BackGestureRegion` | `Anywhere` | Gesture start region (`Anywhere`, `LeadingEdge`, or `HandleOnly`).
`scrollHandoff` | `OpalusScrollHandoff` | `AtRestOnly` | Vertical nested-scroll handoff policy (`AtRestOnly`, `Continuous`, or `Disabled`).
`reference` | `GestureReference` | `GestureReference.Host` | `Host` measures travel against the fixed viewport; `MovingLayer` tracks the moving page.
`bounds` | `((Float, Rect, Boolean) -> Rect)?` | `null` | Optional dynamic hit-test rect `(progress, hostRect, isRtl) -> Rect`.
`interruption` | `OpalusGestureInterruption` | `Always` (`0f..1f`) | Controls mid-flight gesture and Android Predictive Back interruption via nullable per-phase allowed ranges (`enteringRange`, `exitingRange`, `reboundingRange`; `null` disables that phase), `progressBasis` (`OpalusInterruptionProgressBasis.Time` default or `Visual`), `blockMargins(...)`, or custom predicate `shouldAllow: ((OpalusInterruptionContext) -> Boolean)?` (`OpalusGestureInterruption.custom { ... }`).
`mode` | `OpalusGestureMode?` | `null` | Optional per-transition gesture mode override (`Hybrid`, `SystemOnly`, `OpalusOnly`, `Disabled`).

Every built-in preset and custom `opalusTransition` reports both **time telemetry** (`timeProgress`, `elapsedDurationMillis`, `totalDurationMillis`, `durationScale` including system `MotionDurationScale`) and phase-normalized **visual progress** (`visualProgress` in `0f..1f`) on `OpalusTransitionState` and `OpalusInterruptionContext`. Use `OpalusGestureInterruption.blockMargins(exitEnd = 0.2f, basis = OpalusInterruptionProgressBasis.Visual)` to reject handoff in the final 20% of a closing transition, or `OpalusGestureInterruption.custom { ctx -> ctx.visualProgress < 0.8f && ctx.timeProgress > 0.1f }` for custom comparisons. On Android, blocked Predictive Back gestures and back commits are consumed safely by `OpalusNavDisplay` / `OpalusTransitionHostState.shouldConsumeSystemBack()` without exiting the app.

### Physics Helpers: `opalusSpring`, `OpalusMotionCurves`, `OpalusMotionSprings`

- `opalusSpring(durationMillis: Int = 420, bounce: Double = 0.0, visibilityThreshold: Float = 0.002f): SpringSpec<Float>` — SwiftUI-style perceptual spring converter mapping `(durationMillis, bounce)` to Compose `(stiffness, dampingRatio)`.
- `OpalusMotionCurves.IosPush` / `IosPushReversed` — Normalized exponential decay (`400ms`, `τ = 61ms`) with zero ease-in for immediate first-frame response.
- `OpalusMotionSprings` — Pre-calibrated springs: `Standard` (`k=522.35, ζ=1.0`), `PushRelease` (`k=484, ζ=0.85`), `ZoomFlight` (`k=361, ζ=1.0`), `ZoomCoveredReturn` (`k=225, ζ=1.0`), `ZoomTracking` (`k=2000, ζ=0.995`), `ZoomRebound` (`k=484, ζ=0.90`), `ZoomLanding` (`k=225, ζ=0.75`), `Page` (`420ms, bounce=0.0`).
