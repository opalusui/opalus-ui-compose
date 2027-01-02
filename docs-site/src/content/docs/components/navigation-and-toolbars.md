---
title: "Navigation and toolbars Overview"
---

<!-- generated overview by generate-api.mjs -->

Navigation components — including `LiquidNavigationBar` large/inline collapsing titles and the `LiquidTabSearchOrb` detached search orb extension — replicate iOS 26/27 suspended glass tab bars, split views, sidebars, and floating bottom toolbars with triple-backdrop lens magnification and anti-ghosting geometric cutout.

## Components

Component | SwiftUI | Description | Use case
---|---|---|---
[LiquidTabBar](../liquid-tab-bar/) | `TabView` | Suspended iOS 26/27 droplet tab bar with triple-backdrop lens. | Top-level app navigation
[LiquidTabSearchOrb](../liquid-tab-search-orb/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Standalone circular search orb that expands with metaball Cancel. | Floating iOS 26 tab-bar search
[LiquidNavigationSplitView](../liquid-navigation-split-view/) | `NavigationSplitView` | Two-column sidebar + detail container for tablet and desktop. | Master-detail app shells
[LiquidNavigationBar](../liquid-navigation-bar/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Floating iOS 26/27 top navigation bar (Inline & Large title). | Top page headers & back actions
[LiquidFloatingToolbar](../liquid-floating-toolbar/) | `.toolbar` | Bottom floating capsule action bar with badges and prominent CTAs. | Bottom contextual action bars

---

## Configuration

Supply a scrollable background via `LiquidBackdropBox` so `LiquidTabBar` and `LiquidFloatingToolbar` refract underlying content in real time. See [Liquid Glass System](../../guides/liquid-glass/) and [Native Haptics System](../../guides/haptics/) for full configuration.

---

## Usage requirements

- `LiquidTabBar` reserves extra room around the platter so the active droplet can expand and overhang smoothly.
- Crossing tab slots triggers `TabBarCross` (`Selection` haptic); releasing commits with `TabBarCommit` (`Light` impact).
- Pair `LiquidNavigationSplitView` with adaptive width checks for phone vs tablet/desktop layouts.
