---
title: "Indicators Overview"
---

<!-- generated overview by generate-api.mjs -->

Progress indicators, radial gauges, and Opalus indicator extensions (`LiquidBadge` count/dot badges, `LiquidPageControl` interactive dots, and `LiquidPullToRefreshIndicator` refresh droplets) feature smooth spring-animated fills, multi-stop gradients, and optional floating Liquid Glass platters.

## Components

Component | SwiftUI | Description | Use case
---|---|---|---
[LiquidProgressView](../liquid-progress-view/) | `ProgressView` | Linear and Circular progress bar with determinate & spinner modes. | Downloads, uploads, loading
[LiquidGauge](../liquid-gauge/) | `Gauge` | Linear, 270° dial, and 360° ring gauge with gradients. | CPU, battery, health metrics
[LiquidBadge](../liquid-badge/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Dot, numeric, or short-label badge with auto-contrast text. | Unread counts & status dots
[LiquidPageControl](../liquid-page-control/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Pill-framed pagination indicator with animated active dot. | Onboarding & carousels
[LiquidPullToRefreshIndicator](../liquid-pull-to-refresh-indicator/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Stretchy pull-to-refresh droplet with threshold haptic. | Feed & list refresh feedback

---

## Configuration

Enable `inGlassPlatter = true` when floating indicators over photos or scrolled lists so the indicator stays legible with subtle refraction.

---

## Usage requirements

- Pass `progress = null` to `LiquidProgressView` for indeterminate spinner/bar loops.
- `LiquidGauge` clamps spring overshoot cleanly so visuals never exceed `0%..100%`.
- `LiquidPullToRefreshIndicator` fires a light impact once as `pullProgress` crosses `>= 1f`.
