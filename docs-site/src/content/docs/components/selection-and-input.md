---
title: "Selection and input Overview"
---

<!-- generated overview by generate-api.mjs -->

Selection and continuous-input controls — including the `LiquidSegmentedControl` sliding glass thumb and `LiquidChip` selectable filter pill extensions — deliver 4-substep spring droplet physics, optical lens thumbs, and native `AppleNative` Taptic Engine feedback.

## Components

Component | SwiftUI | Description | Use case
---|---|---|---
[LiquidToggle](../liquid-toggle/) | `Toggle` | Wide iOS 26/27 droplet switch with refractive drag lens. | Binary on/off settings
[LiquidSlider](../liquid-slider/) | `Slider` | Slim fluid slider with discrete ticks and boundary haptics. | Volume, brightness, scrubbers
[LiquidStepper](../liquid-stepper/) | `Stepper` | Split-action integer stepper with wrap-around and auto-repeat. | Quantities, timers, counters
[LiquidPicker](../liquid-picker/) | `Picker` | Menu, segmented, or 3D wheel picker with selection ticks. | Choose one option from a list
[LiquidSegmentedControl](../liquid-segmented-control/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Draggable fluid segmented picker built on `LiquidTabBar`. | Switch views or time ranges
[LiquidChip](../liquid-chip/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Selectable floating glass filter chip with press physics. | Filters, tags, quick toggles
[LiquidDatePicker](../liquid-date-picker/) | `DatePicker` | Compact, fixed-height Graphical, and Wheel date/time picker. | Schedule dates & times
[LiquidColorPicker](../liquid-color-picker/) | `ColorPicker` | Rainbow-ring color picker with Grid, Spectrum, and RGB Sliders. | Theme accents & drawing colors

---

## Configuration

Wrap with `LiquidTheme` (default `hapticsPolicy = LiquidHapticsPolicy.AppleNative`) and `LiquidBackdropBox`. Customize per-control haptics using `LiquidHapticsPolicy.withOverrides(...)` or `Modifier.liquidSensoryFeedback(...)`.

---

## Usage requirements

- `LiquidToggle` and `LiquidSlider` call `prepare()` on pointer down for low-latency iOS Taptic response.
- `LiquidDatePicker` (`Graphical`) caps width at `340.dp` with a fixed 6-week grid to prevent height jumps across months.
- `LiquidColorPicker` popover mode supports both declarative anchoring and `SurfaceController.showLiquidPopover`.
