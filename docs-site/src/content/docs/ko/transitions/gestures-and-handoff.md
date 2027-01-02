---
title: "인터랙티브 제스처 및 핸드오프"
description: "opalusSwipeBack, excludeSwipeBack, OpalusBackGestureEvent 거부, opalusTransitionHandoff 및 rememberOpalusMovableLayer 완벽 가이드."
---

## 1. 인터랙티브 뒤로가기 · 제외 영역 · 거부(Veto)

아래 데모에서 3가지 핵심 기능을 체험해 보세요: 오른쪽 스와이프로 `OpalusBackGestureEvent` 확인, `excludeSwipeBack()` 영역의 슬라이더 조작, `WillCommit` 거부 시 부드러운 리바운드.

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionGestures&amp;lang=ko" title="Interactive Gestures & Veto Demo" loading="lazy"></iframe></div>

### `Modifier.opalusSwipeBack` Parameters (`opalus-ui-core` · `io.github.opalusui.opalus.ui.navigation`)

매개변수 | 타입 | 기본값 | 설명
---|---|---|---
`enabled` | `Boolean` | `true` | 스와이프 뒤로가기 활성화.
`direction` | `SwipeDirection?` | `null` | 현재 전환의 기본 방향 재정의.
`edgeWidth` | `Dp` | `20.dp` | 가장자리 트리거 영역 너비.
`threshold` | `Float?` | `null` | 확정 진행률 임계값.
`flingVelocity` | `Float` | `450f` | 임계값 미만에서도 확정되는 플링 속도(dp/s).
`cancelVelocity` | `Float` | `150f` | 임계값을 넘겨도 취소되는 역방향 속도(dp/s).
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | 기본 제스처 시작 영역(`Anywhere`, `LeadingEdge`, `HandleOnly`).
`canStartGesture` | `((Offset, IntSize, SwipeDirection, PointerType) -> Boolean)?` | `null` | 시작 좌표, 호스트 크기, 해석된 스와이프 방향, 포인터 타입 기반 커스텀 필터.
`shouldCommit` | `((SwipeRelease) -> Boolean)?` | `null` | 릴리스 시 커스텀 확정 판정.
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | 제스처 라이프사이클 이벤트 콜백.
`scrollHandoff` | `OpalusScrollHandoff?` | `null` | 중첩 세로 스크롤의 핸드오프 정책(`AtRestOnly`, `Continuous`, `Disabled`)을 재정의합니다.
`canStartGesture` | `((Offset, IntSize, SwipeDirection) -> Boolean)?` | `null` | 좌표·크기·방향 기반 시작 허용 콜백(직접 드래그와 스크롤 핸드오프 모두에 적용).

### 영역 제어 및 스크롤 핸드오프 (`excludeSwipeBack`, `swipeBackHandle`, `opalusScrollHandoff`)

수정자 / 타입 | 시그니처 / 값 | 설명
---|---|---
`Modifier.excludeSwipeBack` | `(enabled: Boolean = true, directions: Set<SwipeDirection>? = null)` | 뒤로 스와이프 제외 영역을 지정합니다. `directions`로 특정 방향만 차단할 수 있으며, 항상 `swipeBackHandle`보다 우선합니다.
`Modifier.swipeBackHandle` | `(enabled: Boolean = true, directions: Set<SwipeDirection>? = null)` | 명시적 드래그 핸들 영역을 지정합니다. `BackGestureRegion.HandleOnly`에서는 핸들 내부만 동작하고, `LeadingEdge`에서는 가장자리 밖 핸들도 허용합니다.
`Modifier.opalusScrollHandoff` | `(policy: OpalusScrollHandoff)` | 개별 스크롤 컨테이너 단위로 세로 경계 핸드오프 정책을 재정의합니다(가장 안쪽 우선).
`OpalusScrollHandoff` | `AtRestOnly` · `Continuous` · `Disabled` | `AtRestOnly`(기본값): 드래그 시작 시 이미 경계에 있을 때만 전환 진입; `Continuous`: 스크롤 중 경계 도달 시 끊김 없이 전환 진입(0으로 되돌리면 스크롤로 반환); `Disabled`: 리스트 경계에서는 전환 애니메이션을 시작하지 않음.

> `OpalusNavStack`에서도 `backGestureRegion`, `scrollHandoff`, `canStartGesture`를 직접 전달할 수 있습니다.

## 2. 트랜지션 핸드오프 (`opalusTransitionHandoff`)

핸드오프를 사용하면 동영상 플레이어 같은 전체 화면 라우트를 드래그해 속도가 계승되는 3차 에르미트 곡선으로 PiP 미니 플레이어에 자연스럽게 넘길 수 있습니다. `rememberOpalusMovableLayer`와 함께 쓰면 재생 상태가 끊기지 않습니다.

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionHandoff&amp;lang=ko" title="Transition Handoff PiP Demo" loading="lazy"></iframe></div>

### `Modifier.opalusTransitionHandoff` & `HandoffFlight` API

심볼 / 매개변수 | 타입 | 기본값 | 설명
---|---|---|---
`claim` | `(HandoffDrag) -> Boolean` | Required | 현재 드래그를 핸드오프로 인수할지 판정.
`drag` | `(HandoffDrag) -> HandoffPose` | `{ HandoffPose(it.displacement) }` | 드래그 중 `HandoffPose(offset, scale, alpha)` 계산.
`release` | `(HandoffDrag) -> HandoffTarget?` | Required | 도착지 `HandoffTarget` 반환 또는 `null` 시 원위치 복귀.
`handoffFrame` / `animateHandoff` | Pure / `suspend fun` | `durationMillis = 300` | 초기 속도를 유지하며 종료 속도 0으로 안착하는 3차 에르미트 곡선.
`rememberOpalusMovableLayer` | `<K : Any> (initial: K, content) -> OpalusMovableLayer<K>` | — | `movableContentOf`로 전체 화면과 PiP 간 라이브 서브트리 이동 구현.
