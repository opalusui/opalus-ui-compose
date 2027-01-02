---
title: "Lists and containers Overview"
---

<!-- generated overview by generate-api.mjs -->

Inset-grouped containers mirror SwiftUI `List`, `Table`, `DisclosureGroup`, `GroupBox`, `LabeledContent`, and `ContentUnavailableView`. Per iOS 26 HIG, content-layer cards default to opaque `Solid` surfaces for crisp legibility.

## Components

Component | SwiftUI | Description | Use case
---|---|---|---
[LiquidList](../liquid-list/) | `List` | iOS 26 inset-grouped list defaulting to crisp `Solid` surfaces. | Settings, forms, and menus
[LiquidSwipeActionsRow](../liquid-swipe-actions-row/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Swipe-to-reveal leading/trailing row actions with threshold haptic. | Delete, archive, pin row gestures
[LiquidTable](../liquid-table/) | `Table` | Sortable multi-column data table with row selection. | Structured records & comparisons
[LiquidDisclosureGroup](../liquid-disclosure-group/) | `DisclosureGroup` | Expandable accordion container with rotating chevron. | Collapsible FAQ & advanced options
[LiquidGroupBox](../liquid-group-box/) | `GroupBox` | Rounded content card with optional titled header. | Group related stats or fields
[LiquidLabeledContent](../liquid-labeled-content/) | `LabeledContent` | Key-value row with aligned label, subtitle, and value. | Inspector properties & details
[LiquidContentUnavailableView](../liquid-content-unavailable-view/) | `ContentUnavailableView` | Structured empty, error, or no-results placeholder view. | Empty states & offline screens

---

## Configuration

Pass `surfaceStyle = LiquidGlassDefaults.regular()` or `frosted()` whenever you want translucent glass containers instead of the default `solid()` content-layer card.

---

## Usage requirements

- Interactive controls inside `LiquidListRow` (such as `LiquidToggle`) consume pointer events before the row highlight triggers.
- Destructive list rows fire `Notification(Warning)` under `AppleNative`; standard rows stay silent unless using `Expressive`.
- Swipe actions are provided via `LiquidSwipeActionsRow` with automatic 42% threshold haptics.
