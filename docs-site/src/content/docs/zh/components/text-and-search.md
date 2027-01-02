---
title: "文本与搜索总览"
---

<!-- generated overview by generate-api.mjs -->

文本输入与搜索组件对齐 SwiftUI 的 `TextField`、`SecureField`、`TextEditor` 与 `.searchable`，全面迁移至 Compose 1.13 状态驱动文本 API，并支持双向融球拉丝搜索动画。

## 组件列表

组件 | 对应 SwiftUI | 说明 | 适用场景
---|---|---|---
[LiquidTextField](../liquid-text-field/) | `TextField` | 折射玻璃单行/多行文本输入框（Compose 1.13 状态 API）。 | 表单、邮箱与设置输入
[LiquidSecureField](../liquid-secure-field/) | `SecureField` | 基于 `BasicSecureTextField` 的流体玻璃密码输入框。 | 密码与密钥输入
[LiquidTextEditor](../liquid-text-editor/) | `TextEditor` | 支持字数统计的多行流体玻璃文本编辑器。 | 备注、简介与评论编辑
[LiquidSearchBar](../liquid-search-bar/) | `.searchable` | 支持双向融球取消分离、Token 与范围筛选的搜索栏。 | 列表搜索与多维筛选

---

## 配置

通过 `LiquidBackdropBox` 提供共享背景，确保悬浮胶囊与搜索建议弹层具备清晰折射；可通过 `LiquidTheme(renderQuality = ...)` 在 `Liquid`、`Frosted` 与 `Solid` 间切换。

---

## 使用要求

- `LiquidTextField` 使用 `OutputTransformation?`（已替代废弃的 `VisualTransformation`）。
- `LiquidSecureField` 基于 `BasicSecureTextField` 构建，内置可选的 `Show / Hide` 密文切换。
- 启用 `LiquidSearchBar` 的搜索范围栏或补全建议时，请在搜索胶囊下方预留垂直空间。
