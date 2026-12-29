---
title: 同心圆角与滚动边缘效果
description: 严格数学同心嵌套圆角公式与离屏 DstIn 滚动边缘羽化溶解，对齐 SwiftUI 规范。
---

Opalus UI 提供两项基础布局原语，用于保障嵌套玻璃容器的几何一致性，以及悬浮导航栏下滚动内容的清晰溶解过渡。

## `ConcentricRoundedShape`

`ConcentricRoundedShape` 严格遵循同心圆角嵌套公式：

```text
R_inner = max(0, R_outer - inset)
```

该类继承自 `CornerBasedShape`，可直接与 Kyant SDF 折射透镜无缝配合，避免内外圆角曲率不匹配导致的视觉割裂。

参数 | 类型 | 默认值 | 说明
---|---|---|---
`outerCornerRadius` | `Dp` | 必填 | 父容器的外圆角半径。
`inset` | `Dp` | 必填 | 内外容器之间的均匀内边距距离。

```kotlin
Box(modifier = Modifier.padding(8.dp)) {
    LiquidGlassSurface(
        shape = ConcentricRoundedShape(outerCornerRadius = 28.dp, inset = 8.dp)
    ) {
        Text("自动计算为 20.dp 同心圆角")
    }
}
```

## `Modifier.liquidScrollEdgeEffect`

对齐 SwiftUI `.scrollEdgeEffectStyle(_:for:)`，使用 `CompositingStrategy.Offscreen` 与 `BlendMode.DstIn` 在滚动视口的顶部或底部施加 alpha 溶解遮罩，使列表内容在悬浮工具栏与 [LiquidTabBar](../components/liquid-tab-bar/) 下方柔和消隐。

参数 | 类型 | 默认值 | 说明
---|---|---|---
`style` | `LiquidScrollEdgeStyle` | `Automatic` | `Soft`（4 段平滑透明溶解）、`Hard`（利落边界）或 `Hidden`（关闭效果）。
`edges` | `LiquidScrollEdges` | `top = true, bottom = true` | 指定启用溶解遮罩的上下边缘。
`extent` | `Dp` | `48.dp` | 边缘羽化溶解区域的垂直深度。

```kotlin
LazyColumn(
    modifier = Modifier
        .fillMaxSize()
        .liquidScrollEdgeEffect(
            style = LiquidScrollEdgeStyle.Soft,
            edges = LiquidScrollEdges(top = true, bottom = true),
            extent = 48.dp
        )
) {
    items(items) { item ->
        RowItem(item)
    }
}
```
