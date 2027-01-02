---
title: "选择与输入总览"
---

<!-- generated overview by generate-api.mjs -->

选择与连续输入组件（含 `LiquidSegmentedControl` 滑动玻璃分段控件与 `LiquidChip` 可选筛选标签胶囊扩展）提供 4 子步弹簧水滴物理、光学折射透镜滑块，并在状态切换、刻度步进与撞边瞬间自动触发原版 `AppleNative` Taptic Engine 触感。

## 组件列表

组件 | 对应 SwiftUI | 说明 | 适用场景
---|---|---|---
[LiquidToggle](../liquid-toggle/) | `Toggle` | 带折射拖拽透镜的 iOS 26/27 宽胶囊流体开关。 | 开关类设置项
[LiquidSlider](../liquid-slider/) | `Slider` | 带离散刻度与边界硬碰撞触感的流体滑块。 | 音量、亮度与连续调节
[LiquidStepper](../liquid-stepper/) | `Stepper` | 支持循环与长按连发的流体玻璃步进器。 | 数量、人数与参数微调
[LiquidPicker](../liquid-picker/) | `Picker` | 支持菜单、分段与滚轮样式的流体选择器。 | 从列表中单选配置项
[LiquidSegmentedControl](../liquid-segmented-control/) | <span class="opalus-tag opalus-tag-ext">扩展</span> | 基于 `LiquidTabBar` 的可拖滑流体分段选择器。 | 视图切换与时间维度选择
[LiquidChip](../liquid-chip/) | <span class="opalus-tag opalus-tag-ext">扩展</span> | 带弹性按压与选中高亮的悬浮玻璃筛选标签。 | 筛选条件、标签与快捷切换
[LiquidDatePicker](../liquid-date-picker/) | `DatePicker` | 紧凑气泡、固定高度日历网格与滚轮日期时间选择器。 | 日程日期与时间选择
[LiquidColorPicker](../liquid-color-picker/) | `ColorPicker` | 内置色板、色谱与 RGB 滑块的彩虹圆环颜色选择器。 | 主题色与画笔颜色选择

---

## 配置

使用 `LiquidTheme`（默认 `hapticsPolicy = LiquidHapticsPolicy.AppleNative`）与 `LiquidBackdropBox` 包裹页面；如需按组件定制触感，可使用 `LiquidHapticsPolicy.withOverrides(...)` 或 `Modifier.liquidSensoryFeedback(...)`。

---

## 使用要求

- `LiquidToggle` 与 `LiquidSlider` 在按下瞬间自动调用 `prepare()`，消除 iOS Taptic Engine 唤醒延迟。
- `LiquidDatePicker`（`Graphical` 样式）最大宽度限制为 `340.dp` 并固定 6 周网格，切月不会出现高度突变。
- `LiquidColorPicker` 支持声明式气泡与命令式 `SurfaceController.showLiquidPopover`。
