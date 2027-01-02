---
title: "状态指示总览"
---

<!-- generated overview by generate-api.mjs -->

状态指示与仪表盘组件（含 `LiquidBadge` 数字/圆点徽章、`LiquidPageControl` 交互式分页圆点与 `LiquidPullToRefreshIndicator` 下拉刷新水滴扩展）提供平滑弹簧进度过渡、多段渐变色以及可选的悬浮流体玻璃底座。

## 组件列表

组件 | 对应 SwiftUI | 说明 | 适用场景
---|---|---|---
[LiquidProgressView](../liquid-progress-view/) | `ProgressView` | 支持确定态与不定态循环的线性/环形流体进度条。 | 下载进度与加载状态
[LiquidGauge](../liquid-gauge/) | `Gauge` | 支持线性、270° 仪表盘与 360° 容量环的多段渐变仪表盘。 | CPU、电量与指标监控
[LiquidBadge](../liquid-badge/) | <span class="opalus-tag opalus-tag-ext">扩展</span> | 自动适配前景色对比度的圆点/数字/短标签徽章。 | 未读数与状态角标
[LiquidPageControl](../liquid-page-control/) | <span class="opalus-tag opalus-tag-ext">扩展</span> | 带胶囊玻璃底座与动态伸长圆点的分页指示器。 | 引导页与轮播指示器
[LiquidPullToRefreshIndicator](../liquid-pull-to-refresh-indicator/) | <span class="opalus-tag opalus-tag-ext">扩展</span> | 带弹性拉伸与刷新阈值轻震的下拉刷新水滴指示器。 | 列表与信息流下拉刷新

---

## 配置

在图片或滚动列表上方悬浮展示时，设置 `inGlassPlatter = true` 可自动包裹流体玻璃底座以保障可读性。

---

## 使用要求

- 向 `LiquidProgressView` 传入 `progress = null` 即可切换为不定态循环动画。
- `LiquidGauge` 对弹簧过冲做了像素边界钳制，视觉不会越出 `0%..100%`。
- `LiquidPullToRefreshIndicator` 在 `pullProgress` 首次跨过 `1f` 时自动触发一次轻震反馈。
