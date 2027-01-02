---
title: "弹窗与面板总览"
---

<!-- generated overview by generate-api.mjs -->

弹窗与面板组件复刻 SwiftUI 的 `.alert`、`.confirmationDialog`、`.sheet`、`.popover` 与 `.inspector`，并包含 `LiquidToast` 浮动提示与 `LiquidTipView` TipKit 提示卡片扩展，同时支持声明式组件与基于协程的 `SurfaceController.showLiquid*` 命令式 API。

## 组件列表

组件 | 对应 SwiftUI | 说明 | 适用场景
---|---|---|---
[LiquidAlert](../liquid-alert/) | `.alert` | 支持声明式与协程 Surface API 的 iOS 26 流体警告弹窗。 | 二次确认与重要警告提示
[LiquidConfirmationDialog](../liquid-confirmation-dialog/) | `.confirmationDialog` | 底部操作表弹窗，带独立分离的取消胶囊。 | 危险操作确认与选项清单
[LiquidSheet](../liquid-sheet/) | `.sheet` | 支持 Compact / Medium / Large 三档高度与下拉关闭的模态面板。 | 编辑面板、筛选器与详情抽屉
[LiquidPopover](../liquid-popover/) | `.popover` | 阴影平滑渐变、无方形裁切且支持 Surface API 的液态气泡弹窗。 | 锚定工具卡片与多级菜单
[LiquidInspector](../liquid-inspector/) | `.inspector` | 面向桌面与平板的右侧属性检查器面板。 | 文档属性与参数检视面板
[LiquidToast](../liquid-toast/) | <span class="opalus-tag opalus-tag-ext">扩展</span> | 灵动岛风格悬浮胶囊提示，内置语义通知马达波形。 | 保存成功、警告与错误轻提示
[LiquidTipView](../liquid-tip-view/) | <span class="opalus-tag opalus-tag-ext">扩展</span> | 新增 `visible` 参数与 iOS TipKit 开合动画的引导提示卡片。 | 新功能引导与上下文提示

---

## 配置

在应用根部包裹 `opalus-ui-core` 提供的 `SurfaceHost`，即可使用 `useSurface().showLiquidPopover`、`showLiquidAlert`、`showLiquidSheet` 等挂起函数；完整架构详见 [异步弹窗与 SurfaceHost](../../guides/surface-dialogs/)。

---

## 使用要求

- `LiquidPopover` 与 `LiquidMenu` 采用绘制阶段 `LiquidSurfaceMorph` 与 `CompositingStrategy.ModulateAlpha`，确保触发器与卡片阴影对称渐变且无方形裁切。
- `LiquidToast` 弹出时按 `LiquidToastTone` 自动触发 `Success` / `Warning` / `Error` 通知马达波形。
- `LiquidTipView` 支持 `visible: Boolean = true` 参数，驱动 iOS TipKit 风格的渐显展开与收起动画。
