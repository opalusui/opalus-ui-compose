---
title: "按钮与操作总览"
---

<!-- generated overview by generate-api.mjs -->

操作类组件对齐 SwiftUI 的按钮、菜单与上下文菜单规范，并包含 `LiquidIconButton` 圆形玻璃图标球扩展，提供 iOS 26/27 流体玻璃材质、弹性按压形变与原版 `AppleNative` 触觉马达分级路由。

## 组件列表

组件 | 对应 SwiftUI | 说明 | 适用场景
---|---|---|---
[LiquidButton](../liquid-button/) | `Button` | 提供 7 种材质样式与弹簧按压物理的流体玻璃按钮。 | 主要与次要操作
[LiquidIconButton](../liquid-icon-button/) | <span class="opalus-tag opalus-tag-ext">扩展</span> | 适用于工具栏与导航栏的圆形流体玻璃图标按钮。 | 返回、新增、关闭与收藏按钮
[LiquidEditButton](../liquid-edit-button/) | `EditButton` | 单胶囊色值与内容交叉渐变的 Edit / Done 切换按钮。 | 切换列表编辑状态
[LiquidPasteButton](../liquid-paste-button/) | `PasteButton` | 语义化剪贴板粘贴快捷按钮。 | 快捷粘贴操作
[LiquidLink](../liquid-link/) | `Link` | 带外链图标的流体语义链接按钮。 | 打开外部链接与文档
[LiquidShareLink](../liquid-share-link/) | `ShareLink` | 带 iOS 分享图标的语义操作按钮。 | 唤起分享面板或导出
[LiquidControlGroup](../liquid-control-group/) | `ControlGroup` | 将相关操作合并在同一玻璃胶囊内的控件组。 | 剪切 / 复制 / 粘贴操作组
[LiquidMenu](../liquid-menu/) | `Menu` | 从按钮液态展开、支持分组与子菜单的流体菜单。 | 操作菜单与排序选项
[LiquidContextMenu](../liquid-context-menu/) | `.contextMenu` | 长按/右键轻抬目标并弹出悬浮玻璃操作菜单。 | 卡片与列表项右键/长按菜单

---

## 配置

引入 `opalus-ui-liquid`，并在页面外层使用 `LiquidTheme` 与 `LiquidBackdropBox` 提供实时背景采样。材质预设（`regular`、`prominent`、`clear`、`solid`）详见 [LiquidGlassSurface](../liquid-glass-surface/)。

---

## 使用要求

- 按钮与控件组可直接置于任意 `Row`、`Column` 或 `Box` 布局中。
- 默认 `AppleNative` 马达策略下普通按钮保持静默；`Destructive` 危险按钮、`LiquidMenu` 主触发与 `LiquidContextMenu` 长按会触发原生 Taptic 震动。
- 命令式 `SurfaceController.showLiquidPopover` / 菜单弹层需要在根部包裹 `SurfaceHost`。
