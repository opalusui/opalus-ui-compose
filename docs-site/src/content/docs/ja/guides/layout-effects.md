---
title: 同心角丸とスクロール端効果
description: 数理的な同心ネスト角丸とオフスクリーン DstIn スクロール端フェード（SwiftUI 準拠）。
---

Opalus UI は、入れ子ガラスコンテナの幾何調和とフローティングバー下の視認性を保つ 2 つのレイアウトプリミティブを提供します。

## `ConcentricRoundedShape`

`ConcentricRoundedShape` は同心角丸の公式に従って内側半径を自動算出します：

```text
R_inner = max(0, R_outer - inset)
```

`CornerBasedShape` を継承しているため、Kyant の SDF 屈折レンズとシームレスに連携します。

引数 | 型 | 既定値 | 説明
---|---|---|---
`outerCornerRadius` | `Dp` | 必須 | 親コンテナの角丸半径。
`inset` | `Dp` | 必須 | 外側と内側の均一パディング距離。

```kotlin
Box(modifier = Modifier.padding(8.dp)) {
    LiquidGlassSurface(
        shape = ConcentricRoundedShape(outerCornerRadius = 28.dp, inset = 8.dp)
    ) {
        Text("同心角丸 20.dp")
    }
}
```

## `Modifier.liquidScrollEdgeEffect`

SwiftUI `.scrollEdgeEffectStyle(_:for:)` に準拠し、`CompositingStrategy.Offscreen` と `BlendMode.DstIn` でスクロール領域の上下端に滑らかな溶解マスクを適用します。

引数 | 型 | 既定値 | 説明
---|---|---|---
`style` | `LiquidScrollEdgeStyle` | `Automatic` | `Soft`（4 段階フェード）、`Hard`（シャープ境界）、`Hidden`（無効）。
`edges` | `LiquidScrollEdges` | `top = true, bottom = true` | 効果を有効にする上下エッジ。
`extent` | `Dp` | `48.dp` | フェードゾーンの縦幅。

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
