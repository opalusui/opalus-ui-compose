---
title: "Buttons and actions Overview"
---

<!-- generated overview by generate-api.mjs -->

Action components mirror SwiftUI buttons, menus, and context menus — plus the `LiquidIconButton` circular glass orb extension — with iOS 26/27 Liquid Glass surfaces, elastic press deformation, and native `AppleNative` haptic routing.

## Components

Component | SwiftUI | Description | Use case
---|---|---|---
[LiquidButton](../liquid-button/) | `Button` | Liquid Glass button with 7 material styles and spring press physics. | Primary & secondary actions
[LiquidIconButton](../liquid-icon-button/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Circular glass orb button for icons and toolbar actions. | Back, add, close, favorite orbs
[LiquidEditButton](../liquid-edit-button/) | `EditButton` | Edit / Done toggle button with smooth single-capsule crossfade. | Toggle list editing mode
[LiquidPasteButton](../liquid-paste-button/) | `PasteButton` | Semantic clipboard paste action button. | Quick clipboard paste
[LiquidLink](../liquid-link/) | `Link` | Hyperlink-styled Liquid button with external link glyph. | Open URLs or external docs
[LiquidShareLink](../liquid-share-link/) | `ShareLink` | Semantic share button with iOS share glyph. | Trigger share sheet or export
[LiquidControlGroup](../liquid-control-group/) | `ControlGroup` | Joined capsule cluster for tightly related actions. | Cut / Copy / Paste clusters
[LiquidMenu](../liquid-menu/) | `Menu` | Morphing glass menu with sections, shortcuts, and nested submenus. | Action & sort dropdowns
[LiquidContextMenu](../liquid-context-menu/) | `.contextMenu` | Long-press / right-click lifted preview with floating glass actions. | Card & row contextual actions

---

## Configuration

Add `opalus-ui-liquid` and wrap your screen with `LiquidTheme` and `LiquidBackdropBox` so buttons and menus sample the live background. See [LiquidGlassSurface](../liquid-glass-surface/) for material presets (`regular`, `prominent`, `clear`, `solid`).

---

## Usage requirements

- Buttons and control groups can be placed directly in any standard `Row`, `Column`, or `Box`.
- Under `LiquidHapticsPolicy.AppleNative`, standard buttons stay silent while `Destructive` role, `LiquidMenu` trigger, and `LiquidContextMenu` long-press fire native Taptic feedback.
- Imperative `SurfaceController.showLiquidMenu` / `showLiquidPopover` calls require a root `SurfaceHost`.
