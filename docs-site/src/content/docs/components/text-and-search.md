---
title: "Text and search Overview"
---

<!-- generated overview by generate-api.mjs -->

Text entry and search controls mirror SwiftUI `TextField`, `SecureField`, `TextEditor`, and `.searchable` with Compose 1.13 state-based text inputs and two-way metaball search animations.

## Components

Component | SwiftUI | Description | Use case
---|---|---|---
[LiquidTextField](../liquid-text-field/) | `TextField` | Refractive single-line or multi-line text input (Compose 1.13 state API). | Forms, emails, and settings
[LiquidSecureField](../liquid-secure-field/) | `SecureField` | Masked password input built on `BasicSecureTextField`. | Passwords & API tokens
[LiquidTextEditor](../liquid-text-editor/) | `TextEditor` | Multi-line glass text editor with optional character counter. | Notes, bios, and comments
[LiquidSearchBar](../liquid-search-bar/) | `.searchable` | Search capsule with two-way metaball Cancel split, tokens, and scopes. | Search & filter lists

---

## Configuration

Provide a live `Backdrop` via `LiquidBackdropBox` so floating pills and suggestion popovers render crisp refraction. Use `LiquidTheme(renderQuality = ...)` to switch between `Liquid`, `Frosted`, and `Solid`.

---

## Usage requirements

- `LiquidTextField` uses `OutputTransformation?` (replacing deprecated `VisualTransformation`).
- `LiquidSecureField` is built on `BasicSecureTextField` with an optional `Show / Hide` reveal toggle.
- For `LiquidSearchBar` suggestions and scope bars, leave vertical space beneath the search pill.
