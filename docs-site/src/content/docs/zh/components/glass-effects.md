---
title: "玻璃效果总览"
---

<!-- generated overview by generate-api.mjs -->

驱动整个组件库的底层光学原语：`LiquidGlassSurface`（对应 `.glassEffect`）与 `LiquidMetaballContainer`（对应 `GlassEffectContainer`），内置 GPU SDF 融球着色器、三档渲染画质与自动预热管线。

## 组件列表

组件 | 对应 SwiftUI | 说明 | 适用场景
---|---|---|---
[LiquidGlassSurface](../liquid-glass-surface/) | `.glassEffect` | 核心 `.glassEffect` 玻璃容器，内置三档画质与自动预热。 | 自定义玻璃卡片与浮层容器
[LiquidMetaballContainer](../liquid-metaball-container/) | `GlassEffectContainer` | 对齐 `GlassEffectContainer` 的 GPU SDF 流体融球容器。 | 按钮与搜索球液态拉丝融合

---

## 配置

直接在 `LiquidTheme` 上统一配置全局光学参数、三档画质（`Liquid` / `Frosted` / `Solid`）、自动着色器预热（`prewarmShaders = true`）与原生马达策略（`hapticsPolicy = LiquidHapticsPolicy.AppleNative`）。深入说明详见 [流体玻璃系统](../../guides/liquid-glass/) 与 [同心圆角与滚动边缘效果](../../guides/layout-effects/)。

---

## 使用要求

- `LiquidRenderQuality.Liquid`（原 `Ultra`）启用完整折射、色散与 Metaball 融球融合效果。
- `LiquidTheme` 内置零占位 `LiquidGlassPrewarm`（外层 `0×0`、内层真实 `64dp × 48dp`），单进程分 3 阶段错帧预热后自动卸载。
- 不要将玻璃表面自身包含在其采样的 `layerBackdrop` 内，以免引发递归采样。
