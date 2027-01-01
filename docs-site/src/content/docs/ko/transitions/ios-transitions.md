---
title: "iOS 트랜지션"
description: "Ios.Push, Ios.PushLeadingEdge, Ios.Zoom, Ios.FullScreenCover 실시간 데모 및 전체 매개변수."
---

`OpalusPageTransitions.Ios`의 4가지 프리셋은 UIKit / SwiftUI의 물리 곡선, 스크림, 모서리 반경 및 제스처 감각을 모든 플랫폼에서 동일하게 재현합니다.

## 1. `OpalusPageTransitions.Ios.Push`

- **물리 사양**: `Effect.IosPush`, `400ms` exponential decay (`OpalusMotionCurves.IosPush`, `τ = 61ms`), `parallax = 0.30f`, `cornerRadius = 28.dp`, `backgroundAlpha = 0.10f`, `shadowElevation = 24.dp`, `BackGestureRegion.Anywhere`, `GestureReference.MovingLayer`.
- **사용처**: 표준 계층 푸시 전환(화면 어디서나 오른쪽 스와이프).

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosPush&amp;lang=ko" title="OpalusPageTransitions.Ios.Push" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.Ios.PushLeadingEdge`

- **물리 사양**: `Ios.Push`와 동일한 모션이며 제스처 시작 영역을 왼쪽 가장자리(`LeadingEdge`)로 제한.
- **사용처**: 가로 페이저, 캐러셀 또는 지도가 포함된 화면.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosPushLeadingEdge&amp;lang=ko" title="OpalusPageTransitions.Ios.PushLeadingEdge" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.Ios.Zoom`

- **물리 사양**: `Effect.IosZoom`, `360ms` critically-damped flight spring (`k=361, ζ=1.0`), `28.dp` corner morph, `15%` dim scrim, `0.914x` covered page recession, **2D free-pan + edge swipe + two-finger pinch dismiss**, **top-of-scroll seamless handoff**, and **mid-flight re-grab**.
- **소스 요소 모핑**: 소스 카드에 `opalusMatchedTransitionSource`를 붙이고 `sourceId`를 전달하면 부드러운 줌 모핑이 동작합니다. `LocalOpalusZoomDestination.current?.sourceId`로 복귀 카드를 동적 변경할 수 있습니다.

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionIosZoom&amp;lang=ko" title="OpalusPageTransitions.Ios.Zoom" loading="lazy"></iframe></div>

```kotlin
// 1. Source card on the list/grid page
Card(
    modifier = Modifier
        .opalusMatchedTransitionSource(
            id = "album-${album.id}",
            cornerRadius = 16.dp,
            containerColor = album.accentColor,
        )
        .opalusTransitionClickable { onOpen(album) }
) { AlbumCover(album) }

// 2. Destination page with hero artwork alignment
Image(
    painter = albumPainter,
    contentDescription = null,
    modifier = Modifier
        .fillMaxWidth()
        .height(260.dp)
        .opalusZoomAlignmentTarget(),
)
```

## 4. `OpalusPageTransitions.Ios.FullScreenCover`

- **물리 사양**: `Effect.Slide`, `SwipeDirection.Down`, `420ms` `OpalusMotionSprings.Standard`, `backgroundAlpha = 0.18f`, `foregroundAlpha = 0f` (opaque slide-up cover without fading foreground).
- **사용처**: iOS 스타일 풀스크린 모달 에디터 또는 로그인 흐름.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosFullScreenCover&amp;lang=ko" title="OpalusPageTransitions.Ios.FullScreenCover" loading="lazy"></iframe></div>

## `OpalusPageTransition` 및 Zoom 물리 전체 매개변수

### `OpalusPageTransition` (`opalus-ui-core` · `io.github.opalusui.opalus.ui.animation`)

매개변수 | 타입 | 기본값 | 설명
---|---|---|---
`effect` | `OpalusPageTransition.Effect` | `Effect.Slide` | 렌더링 엔진 이펙트 열거형.
`direction` | `SwipeDirection` | `SwipeDirection.End` | 슬라이드 및 제스처 방향.
`durationMillis` | `Int` | `350` | 기준 애니메이션 시간(ms).
`exitDurationMillis` | `Int?` | `null` | 퇴장 전용 선택 시간.
`enterEasing` / `exitEasing` | `Easing` | `FastOutSlowInEasing` | 이징 곡선.
`parallax` | `Float` | `0.28f` | 배경 페이지 패럴랙스 이동 비율.
`backgroundScale` | `Float` | `1f` | 덮였을 때 배경 페이지 목표 스케일.
`foregroundScale` | `Float` | `1f` | 전경 페이지 시작 스케일.
`backgroundAlpha` / `darkBackgroundAlpha` | `Float` / `Float?` | `0.15f` / `null` | 라이트/다크 모드 배경 스크림 불투명도.
`foregroundAlpha` | `Float` | `0f` | 전경 페이지 시작 불투명도.
`cornerRadius` / `backgroundCornerRadius` | `Dp` | `0.dp` | 전환 중 전경/배경 동적 모서리 반경.
`blurRadius` / `backgroundBlurRadius` | `Dp` | `0.dp` | 전경/배경 최대 GPU 블러 반경.
`shadowElevation` | `Dp` | `0.dp` | 슬라이드 전경 레이어 그림자 깊이.
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | 제스처 시작 영역.
`useSpring` / `springBounce` | `Boolean` / `Float` | `false` / `0f` | 스프링 물리 및 바운스 비율.
`zoomOptions` | `OpalusZoomTransitionOptions` | Default | Zoom 전용 상호작용 옵션.
`zoomPhysics` | `OpalusZoomDismissPhysics` | Default | Zoom 닫기 물리 임계값 매개변수.
`scaleCoveredPage` | `Boolean` | `true` | 배경 페이지 축소 허용 여부.
