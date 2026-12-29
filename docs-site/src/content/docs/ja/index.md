---
title: Opalus UI Compose
---

Opalus UI Compose は Compose Multiplatform 用のコンポーネントライブラリです。

Liquid・すりガラス・Solid を切り替え、色見本で 5 種類の背景を試せます。

<div class="compose-demo" style="height: 260px"><iframe src="../compose/index.html?id=button&amp;lang=ja" title="LiquidButton" loading="lazy"></iframe></div>

## 使い方

```kotlin
var count by remember { mutableIntStateOf(0) }
LiquidButton(onClick = { count++ }) {
    Text("$count 回押しました")
}
```
