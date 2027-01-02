---
title: "列表与容器总览"
---

<!-- generated overview by generate-api.mjs -->

容器与列表组件对齐 SwiftUI 的 `List`、`Table`、`DisclosureGroup`、`GroupBox`、`LabeledContent` 与 `ContentUnavailableView`。遵循 iOS 26 HIG 内容层规范，默认使用高可读性的 `Solid` 表面，也可按需切换玻璃材质。

## 组件列表

组件 | 对应 SwiftUI | 说明 | 适用场景
---|---|---|---
[LiquidList](../liquid-list/) | `List` | 遵循 iOS 26 内容层规范、默认不透明 `Solid` 的分组列表。 | 设置页、表单与选项列表
[LiquidSwipeActionsRow](../liquid-swipe-actions-row/) | <span class="opalus-tag opalus-tag-ext">扩展</span> | 支持左右滑出操作胶囊与 42% 阈值触感的列表行包装器。 | 删除、归档、置顶等行手势
[LiquidTable](../liquid-table/) | `Table` | 支持列排序与行选中的多列流体数据表格。 | 结构化数据展示与对比
[LiquidDisclosureGroup](../liquid-disclosure-group/) | `DisclosureGroup` | 带旋转箭头与展开动画的可折叠容器面板。 | 折叠详情与高级设置
[LiquidGroupBox](../liquid-group-box/) | `GroupBox` | 带可选标题栏的圆角内容分组卡片。 | 组织相关字段与统计信息
[LiquidLabeledContent](../liquid-labeled-content/) | `LabeledContent` | 左右对齐的键值展示行组件。 | 检查器属性与详情元数据
[LiquidContentUnavailableView](../liquid-content-unavailable-view/) | `ContentUnavailableView` | 结构化的空状态、无搜索结果与错误占位视图。 | 空列表、无结果与离线页

---

## 配置

如需将列表或卡片改为半透明玻璃质感，显式传入 `surfaceStyle = LiquidGlassDefaults.regular()` 或 `frosted()` 即可。

---

## 使用要求

- `LiquidListRow` 内部的拖拽子控件（如 `LiquidToggle`）优先消费手势，不会误触发整行点击高亮。
- `AppleNative` 策略下危险行触发 `Notification(Warning)`，普通行保持静默（切到 `Expressive` 可开启轻触感）。
- 左右滑动操作通过 `LiquidSwipeActionsRow` 提供，内置 42% 阈值触感反馈。
