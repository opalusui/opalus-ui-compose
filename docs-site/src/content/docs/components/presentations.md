---
title: "Presentations Overview"
---

<!-- generated overview by generate-api.mjs -->

Presentation overlays replicate SwiftUI `.alert`, `.confirmationDialog`, `.sheet`, `.popover`, and `.inspector` — alongside the `LiquidToast` floating notification and `LiquidTipView` TipKit card extensions — with dual declarative and coroutine-driven `SurfaceController.showLiquid*` APIs.

## Components

Component | SwiftUI | Description | Use case
---|---|---|---
[LiquidAlert](../liquid-alert/) | `.alert` | iOS 26 glass alert dialog (declarative & coroutine Surface API). | Confirmations & critical warnings
[LiquidConfirmationDialog](../liquid-confirmation-dialog/) | `.confirmationDialog` | Bottom action sheet with separated Cancel capsule. | Destructive choices & option sheets
[LiquidSheet](../liquid-sheet/) | `.sheet` | Draggable modal sheet with Compact / Medium / Large detents. | Compose editors, filters, details
[LiquidPopover](../liquid-popover/) | `.popover` | Morphing glass popover with symmetric shadows & Surface API. | Anchored tools & nested menus
[LiquidInspector](../liquid-inspector/) | `.inspector` | Right-side property inspector panel for desktop and tablet. | Document properties & editors
[LiquidToast](../liquid-toast/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Dynamic-Island-style floating toast with semantic haptics. | Transient saves & status alerts
[LiquidTipView](../liquid-tip-view/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | TipKit-style guidance card with animated `visible` transitions. | Feature discovery & inline hints

---

## Configuration

Wrap your app root with `SurfaceHost` (from `opalus-ui-core`) to use `useSurface().showLiquidPopover`, `showLiquidAlert`, `showLiquidSheet`, and `showLiquidConfirmationDialog`. See [Async Dialogs & SurfaceHost](../../guides/surface-dialogs/) for full details.

---

## Usage requirements

- `LiquidPopover` and `LiquidMenu` use draw-phase `LiquidSurfaceMorph` and `CompositingStrategy.ModulateAlpha` so trigger and card shadows fade smoothly without square clipping.
- `LiquidToast` fires semantic `Success` / `Warning` / `Error` notification haptics automatically when popping in.
- `LiquidTipView` supports `visible: Boolean = true` for iOS TipKit animated enter/exit transitions.
