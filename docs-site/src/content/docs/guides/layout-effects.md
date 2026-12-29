---
title: Concentric & Scroll Edge Effects
description: Mathematical concentric nested corners and offscreen DstIn scroll-edge dissolution aligned with SwiftUI.
---

Opalus UI provides two foundational layout modifiers that ensure crisp geometric harmony and legible scroll boundaries under floating Liquid Glass navigation bars.

## `ConcentricRoundedShape`

`ConcentricRoundedShape` aligns nested container curvature using the exact concentric formula:

```text
R_inner = max(0, R_outer - inset)
```

Because it extends `CornerBasedShape`, Kyant's GPU SDF refraction lens works seamlessly on nested glass cards without jagged corner mismatches.

Parameter | Type | Default | Description
---|---|---|---
`outerCornerRadius` | `Dp` | Required | Corner radius of the parent container.
`inset` | `Dp` | Required | Uniform padding distance subtracted from the outer radius.

```kotlin
Box(modifier = Modifier.padding(8.dp)) {
    LiquidGlassSurface(
        shape = ConcentricRoundedShape(outerCornerRadius = 28.dp, inset = 8.dp)
    ) {
        Text("Concentric 20.dp corner")
    }
}
```

## `Modifier.liquidScrollEdgeEffect`

Matches SwiftUI `.scrollEdgeEffectStyle(_:for:)` by applying `CompositingStrategy.Offscreen` with a `BlendMode.DstIn` alpha mask along the top and/or bottom edges of a scrolling viewport. Content smoothly dissolves behind suspended toolbars and [LiquidTabBar](../components/liquid-tab-bar/).

Parameter | Type | Default | Description
---|---|---|---
`style` | `LiquidScrollEdgeStyle` | `Automatic` | `Soft` (4-stop smooth alpha dissolve), `Hard` (crisp edge boundary), or `Hidden` (no mask).
`edges` | `LiquidScrollEdges` | `top = true, bottom = true` | Selects which vertical scroll edges receive the dissolve mask.
`extent` | `Dp` | `48.dp` | Vertical depth of the fade zone at enabled edges.

```kotlin
LazyColumn(
    modifier = Modifier
        .fillMaxSize()
        .liquidScrollEdgeEffect(
            style = LiquidScrollEdgeStyle.Soft,
            edges = LiquidScrollEdges(top = true, bottom = true),
            extent = 48.dp
        )
) {
    items(items) { item ->
        RowItem(item)
    }
}
```
