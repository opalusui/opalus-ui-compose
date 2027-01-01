---
title: "트랜지션 및 애니메이션 개요"
description: "Opalus UI Compose의 17가지 내장 페이지 전환, 커스텀 DSL, 인터랙티브 제스처, 소스 모핑 및 Navigation 3 브리지 전체 개요."
---

Opalus UI Compose는 라우터에 독립적인 GPU 가속 페이지 전환 엔진을 `opalus-ui-core`에 내장하고 공식 Jetpack Navigation 3 브리지(`opalus-ui-adapter-nav3`)를 제공합니다. 모든 전환은 프레임당 리컴포지션 없이 Compose `graphicsLayer`에서 직접 실행되며, 비행 중 제스처 가로채기와 정교한 iOS / Material 3 물리 모델을 지원합니다.

## 전체 17종 트랜지션 실시간 비교

아래 프리뷰에서 17가지 내장 `OpalusPageTransitions` 프리셋을 모두 전환해 보세요. **3×** 슬로모션으로 곡선과 모서리 변형을 확인하고, 화면 내부를 직접 드래그해 뒤로가기 제스처를 테스트할 수 있습니다.

<div class="compose-demo" style="height: 540px"><iframe src="../../../compose/index.html?id=transitionOverview&amp;lang=ko" title="All 17 Opalus Page Transitions" loading="lazy"></iframe></div>

## 시스템 3계층 아키텍처 한눈에 보기

<div class="opalus-diagram">
<svg viewBox="0 0 760 404" role="img" aria-label="Opalus 트랜지션 시스템 및 Nav3 브리지 아키텍처" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="12" y="12" width="736" height="92" rx="12" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="26" y="34" font-size="12" font-weight="700" fill="var(--sl-color-accent-high)">레이어 1 · 라우터 및 Nav3 브리지 (opalus-ui-adapter-nav3)</text>
  <rect x="26" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNavDisplay</text>
  <text x="138" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">NavEntry 백스택 · 메타데이터 매핑</text>

  <rect x="268" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNav3Metadata</text>
  <text x="380" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">화면별 transition / sourceId</text>

  <rect x="510" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">NavigationEventHandler</text>
  <text x="622" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">예측 뒤로가기 -> externalBackProgress</text>

  <line x1="138" y1="104" x2="138" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="104" x2="380" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="104" x2="622" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="132" width="736" height="92" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="154" font-size="12" font-weight="700" fill="var(--sl-color-white)">레이어 2 · 내비게이션 컴포지터 (opalus-ui-core · navigation)</text>
  <rect x="26" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="138" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusTransitionHost</text>
  <text x="138" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">LayerRecord 스택 · transitionSpec · Local*</text>

  <rect x="268" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">BackGestureController</text>
  <text x="380" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusSwipeBack · NestedScroll · Handoff</text>

  <rect x="510" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SourceRegistry</text>
  <text x="622" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">소스 요소 좌표 추적 · Zoom 정렬</text>

  <line x1="138" y1="224" x2="138" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="224" x2="380" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="224" x2="622" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="252" width="736" height="140" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="274" font-size="12" font-weight="700" fill="var(--sl-color-white)">레이어 3 · 물리 엔진 및 GPU 렌더러 (opalus-ui-core · animation + navigation)</text>
  <rect x="26" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SlideTransitionEngine</text>
  <text x="138" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Push · M3 · 깊이 · 블러 · 페이드</text>

  <rect x="268" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">ZoomPhysicsEngine</text>
  <text x="380" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">2D 스프링 · 핀치 · 비행 중 재잡기</text>

  <rect x="510" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="622" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusCustomMotion</text>
  <text x="622" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusTransition {} · OpalusLayerScope</text>

  <rect x="26" y="342" width="708" height="38" rx="8" fill="var(--sl-color-accent)" opacity="0.14" stroke="var(--sl-color-accent)"/>
  <text x="380" y="365" text-anchor="middle" font-size="11.5" font-weight="700" fill="var(--sl-color-accent-high)">TransitionRenderer · GPU graphicsLayer + Offscreen 합성 + 스크림 / 그림자 / 블러 / 모프 클립</text>

</svg>
</div>

`LayerRecord` 스택 조정, `TransitionPhase` 상태 머신, 제스처 라우팅 및 `OpalusNavDisplay` 브리지 상세 내용은 [시스템 아키텍처 및 Nav3 브리지](../architecture/)를 참고하세요.

## 전체 17종 내장 트랜지션 비교표

프리셋 (`OpalusPageTransitions.*`) | `Effect` 열거형 | 모션 곡선 / 스프링 | 기본 스와이프 | 소스 모핑 | 권장 사용처
---|---|---|---|---|---
`Ios.Push` | `Effect.IosPush` | 400ms exp decay (`τ=61ms`), parallax `0.30f`, `28.dp` corner | `SwipeDirection.End` (`Anywhere`) | No | 표준 iOS 계층 푸시 전환
`Ios.PushLeadingEdge` | `Effect.IosPush` | Same as `Ios.Push` | `SwipeDirection.End` (`LeadingEdge`) | No | 가로 스크롤/페이저가 있는 화면
`Ios.Zoom` | `Effect.IosZoom` | 360ms spring (`k=361, ζ=1.0`), 2D pan + pinch + re-grab | `SwipeDirection.Down` + End + Pinch | **Yes** | iOS 18+ 카드/사진 줌 확장
`Ios.FullScreenCover` | `Effect.Slide` | 420ms spring (`k=522.35, ζ=1.0`), 18% scrim | `SwipeDirection.Down` | No | iOS 풀스크린 모달 커버
`Material3.ContainerTransform` | `Effect.ContainerTransform` | 480ms critically-damped spring (`28.dp` corner) | `SwipeDirection.End` | **Yes** | Material 3 컨테이너 변환
`Material3.SharedAxisX` | `Effect.MaterialSharedAxisX` | 460ms spring, `36.dp` X travel, smoothstep fade | `SwipeDirection.End` | No | 수평 단계 / 온보딩
`Material3.SharedAxisY` | `Effect.MaterialSharedAxisY` | 460ms spring, `36.dp` Y travel, smoothstep fade | `SwipeDirection.End` | No | 수직 계층 드릴다운
`Material3.SharedAxisZ` | `Effect.MaterialSharedAxisZ` | 460ms spring, `1.08x` outgoing / `0.90x` incoming | `SwipeDirection.End` | No | 방향 축 없는 부모-자식 깊이 줌
`Material3.FadeThrough` | `Effect.MaterialFadeThrough` | 460ms spring, sequential fade + `0.92x -> 1.0x` scale | `SwipeDirection.End` | No | 독립적인 최상위 탭/화면 전환
`Material3.Fade` | `Effect.MaterialFade` | 200ms enter / 80ms exit, two-stage `0.80x -> 1.0x` | `SwipeDirection.End` | No | 가벼운 오버레이 및 팝업
`HorizontalDepthPush` | `Effect.DepthPush` | 420ms spring, `0.93x` bg scale, `0.12f` parallax | `SwipeDirection.End` | No | 배경 축소 포함 수평 깊이 푸시
`VerticalDepthPush` | `Effect.BottomPush` | 420ms spring, `0.96x` bg scale, `0.22f` parallax | `SwipeDirection.Down` | No | 하단에서 올라오는 깊이 시트
`CardExpansion` | `Effect.CardLift` | 420ms bouncy spring (`bounce=0.14`), `56.dp` lift fallback | `SwipeDirection.Down` | **Yes** | 탄성 바운스 카드 확장
`BlurCrossfade` | `Effect.SoftFocus` | 420ms spring, `12.dp` fg / `14.dp` bg GPU blur | `SwipeDirection.End` | No | 소프트 포커스 GPU 블러 전환
`VerticalFadeThrough` | `Effect.DesktopVertical` | 420ms spring, sequential fade + `24.dp` vertical shift | `SwipeDirection.End` | No | 데스크톱/태블릿용 절제된 수직 전환
`Crossfade` | `Effect.Fade` | 280ms tween crossfade | `SwipeDirection.End` | No | 단순 불투명도 크로스페이드
`None` | `Effect.None` | 0ms instant cut | Disabled | No | 모션 축소 / 즉시 화면 전환

## 문서 구성 안내

- **[시스템 아키텍처 및 Nav3 브리지](../architecture/)**: 아키텍처 다이어그램, 상태 머신, `OpalusTransitionHost`, `OpalusNavDisplay`, `transitionSpec` 상세.
- **[커스텀 트랜지션 제작 가이드](../custom-transitions/)**: `opalusTransition {}`, `OpalusLayerScope`, `OpalusTransitionRenderer` 7단계 완벽 튜토리얼.
- **[iOS 트랜지션](../ios-transitions/)**: `Ios.Push`, `Ios.PushLeadingEdge`, `Ios.Zoom`, `Ios.FullScreenCover`, 및 `OpalusPageTransition`·Zoom 물리 전체 매개변수 표.
- **[Material 3 트랜지션](../material3-transitions/)**: `ContainerTransform`, `SharedAxisX/Y/Z`, `FadeThrough`, `Fade`.
- **[깊이·블러·카드 및 유틸리티 트랜지션](../depth-and-utility-transitions/)**: `HorizontalDepthPush`, `VerticalDepthPush`, `CardExpansion`, `BlurCrossfade`, `VerticalFadeThrough`, `Crossfade`, `None`.
- **[인터랙티브 제스처 · 소스 모핑 · 핸드오프](../gestures-and-handoff/)**: `opalusSwipeBack`, `excludeSwipeBack`, `OpalusBackGestureEvent`, `opalusTransitionHandoff`, `rememberOpalusMovableLayer`.
