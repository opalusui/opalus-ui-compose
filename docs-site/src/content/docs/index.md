---
title: Opalus UI Compose
description: Compose Multiplatform Liquid UI components with live, interactive examples.
---

Opalus UI Compose is a Compose Multiplatform component library. The documentation is written in Markdown and every interactive example runs the real Compose component in a precompiled WebAssembly demo.

<div class="compose-demo" style="height: 260px"><iframe src="./compose/index.html?id=button" title="LiquidButton" loading="lazy"></iframe></div>

Switch between Liquid, Frosted and Solid, then select a swatch to compare backgrounds.

## What you get

- public Compose APIs with platform independent behavior;
- live examples that keep their own Compose state;
- source snippets beside the running component;
- one command to build the Wasm demos and the static Starlight site.

```kotlin
var count by remember { mutableIntStateOf(0) }
LiquidButton(onClick = { count++ }) {
    Text("Pressed $count times")
}
```
