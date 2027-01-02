---
title: "导航与工具栏总览"
---

<!-- generated overview by generate-api.mjs -->

导航与工具栏组件（含 `LiquidNavigationBar` 大标题/内联折叠导航栏与 `LiquidTabSearchOrb` 独立搜索球扩展）复刻 iOS 26/27 悬浮流体标签栏、分栏导航、侧边栏与底部悬浮工具栏，具备三重背景透镜放大与反向几何零重影裁切。

## 组件列表

组件 | 对应 SwiftUI | 说明 | 适用场景
---|---|---|---
[LiquidTabBar](../liquid-tab-bar/) | `TabView` | 三重背景透镜放大的悬浮流体玻璃标签栏。 | 应用一级底栏导航
[LiquidTabSearchOrb](../liquid-tab-search-orb/) | <span class="opalus-tag opalus-tag-ext">扩展</span> | 可从圆形图标球展开为搜索框并分离取消球的组件。 | iOS 26 底部悬浮独立搜索球
[LiquidNavigationSplitView](../liquid-navigation-split-view/) | `NavigationSplitView` | 面向平板与桌面的侧边栏 + 详情双栏导航容器。 | 主从双栏信息架构
[LiquidNavigationBar](../liquid-navigation-bar/) | <span class="opalus-tag opalus-tag-ext">扩展</span> | 支持行内与大标题模式的悬浮流体顶部导航栏。 | 页面顶部标题与返回栏
[LiquidFloatingToolbar](../liquid-floating-toolbar/) | `.toolbar` | 带徽章与主操作高亮的底部悬浮玻璃工具栏。 | 底部快捷操作栏

---

## 配置

使用 `LiquidBackdropBox` 包裹可滚动内容，使 `LiquidTabBar` 与 `LiquidFloatingToolbar` 实时折射底层画面；光学渲染与触觉配置详见 [流体玻璃系统](../../guides/liquid-glass/) 与 [原生触觉马达系统](../../guides/haptics/)。

---

## 使用要求

- `LiquidTabBar` 在底盘周围保留了适当空间，用于水滴膨胀与边界弹性拉出。
- 拖滑跨槽触发 `TabBarCross`（`Selection` 触感），松手落位触发 `TabBarCommit`（`Light` 轻震）。
- `LiquidNavigationSplitView` 可配合窗口宽度自适应切换手机单栏与平板/桌面分栏。
