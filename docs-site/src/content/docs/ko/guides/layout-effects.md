---
title: 동심 모서리 및 스크롤 엣지 효과
description: SwiftUI에 맞춘 수학적 동심 중첩 모서리와 오프스크린 DstIn 스크롤 엣지 페이드.
---

Opalus UI는 중첩 유리 컨테이너의 기하학적 조화와 플로팅 탐색 모음 아래의 가독성을 보장하는 두 가지 레이아웃 프리미티브를 제공합니다.

## `ConcentricRoundedShape`

`ConcentricRoundedShape`는 다음 동심 공식을 사용해 내부 모서리 반경을 계산합니다:

```text
R_inner = max(0, R_outer - inset)
```

`CornerBasedShape`를 상속하므로 Kyant의 GPU SDF 굴절 렌즈와 완벽히 호환됩니다.

매개변수 | 타입 | 기본값 | 설명
---|---|---|---
`outerCornerRadius` | `Dp` | 필수 | 부모 컨테이너의 모서리 반경.
`inset` | `Dp` | 필수 | 바깥 컨테이너와 안쪽 컨테이너 사이의 균일한 여백 거리.

```kotlin
Box(modifier = Modifier.padding(8.dp)) {
    LiquidGlassSurface(
        shape = ConcentricRoundedShape(outerCornerRadius = 28.dp, inset = 8.dp)
    ) {
        Text("동심 20.dp 모서리")
    }
}
```

## `Modifier.liquidScrollEdgeEffect`

SwiftUI `.scrollEdgeEffectStyle(_:for:)`에 대응하며 `CompositingStrategy.Offscreen`과 `BlendMode.DstIn`을 사용해 스크롤 영역의 상단/하단 가장자리를 부드럽게 페이드 아웃시킵니다.

매개변수 | 타입 | 기본값 | 설명
---|---|---|---
`style` | `LiquidScrollEdgeStyle` | `Automatic` | `Soft`(4단계 부드러운 페이드), `Hard`(선명한 경계), `Hidden`(비활성).
`edges` | `LiquidScrollEdges` | `top = true, bottom = true` | 효과를 적용할 상하단 가장자리 선택.
`extent` | `Dp` | `48.dp` | 페이드 영역의 세로 깊이.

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
