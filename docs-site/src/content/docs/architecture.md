---
title: Architecture
description: How Markdown and Compose WebAssembly work together.
---

The site has two independent layers:

1. Astro Starlight renders Markdown, navigation, search, code blocks, and static pages.
2. A Compose Multiplatform WebAssembly bundle renders live examples inside an iframe.

From a component page under `components/`, embed the demo using its identifier:

```md
<div class="compose-demo" style="height: 240px">
  <iframe src="../../compose/index.html?id=button" title="LiquidButton" loading="lazy"></iframe>
</div>
```

The iframe loads `compose/index.html?id=button` under the site base. The Compose entry point reads that query parameter and selects the registered demo. Events, animations, gestures, and state are therefore handled by Compose itself.

This keeps documentation content easy to edit while keeping interactive behavior in the same Kotlin component library used by applications.
