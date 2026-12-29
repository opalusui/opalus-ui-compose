---
title: Opalus UI Compose
---

Opalus UI Compose 是一个 Compose Multiplatform 组件库。

在演示区切换 Liquid、磨砂和 Solid，再点下方色块比较五种背景。

<div class="compose-demo" style="height: 260px"><iframe src="../compose/index.html?id=button&amp;lang=zh" title="LiquidButton" loading="lazy"></iframe></div>

## 用法

```kotlin
var count by remember { mutableIntStateOf(0) }
LiquidButton(onClick = { count++ }) {
    Text("点击了 $count 次")
}
```
