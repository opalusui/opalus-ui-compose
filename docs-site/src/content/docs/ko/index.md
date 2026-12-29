---
title: Opalus UI Compose
---

Opalus UI Compose는 Compose Multiplatform용 컴포넌트 라이브러리입니다.

Liquid, 반투명, Solid를 전환하고 색상 버튼으로 다섯 가지 배경을 비교하세요.

<div class="compose-demo" style="height: 260px"><iframe src="../compose/index.html?id=button&amp;lang=ko" title="LiquidButton" loading="lazy"></iframe></div>

## 사용법

```kotlin
var count by remember { mutableIntStateOf(0) }
LiquidButton(onClick = { count++ }) {
    Text("$count 회 클릭")
}
```
