---
title: "시스템 아키텍처 및 Nav3 브리지"
description: "OpalusTransitionHost, TransitionPhase 상태 머신, 제스처 라우팅 파이프라인 및 Jetpack Navigation 3 브리지(OpalusNavDisplay) 심층 아키텍처."
---

## 1. 3계층 시스템 아키텍처

Opalus UI는 **내비게이션 소유권**(커스텀 백스택 또는 Navigation 3), **시각 레이어 합성기**(`OpalusTransitionHost`), **프레임별 GPU 물리 엔진**(`SlideTransitionEngine`, `ZoomPhysicsEngine`, `OpalusCustomMotion`)을 완전히 분리합니다.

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

### 모듈별 책임 범위

모듈 / 패키지 | 핵심 공개 타입 | 핵심 역할
---|---|---
`opalus-ui-core` · `...ui.animation` | `OpalusPageTransition`, `OpalusPageTransitions`, `OpalusMotionCurves`, `OpalusMotionSprings`, `opalusSpring`, `OpalusZoomTransitionOptions`, `OpalusZoomDismissPhysics` | 불변 전환 사양, 17종 보정 프리셋 및 스프링/곡선 물리 정의.
`opalus-ui-core` · `...ui.navigation` | `OpalusTransitionHost`, `OpalusTransitionEntry`, `opalusTransition`, `OpalusLayerScope`, `opalusSwipeBack`, `excludeSwipeBack`, `opalusMatchedTransitionSource`, `opalusTransitionHandoff`, `LocalOpalusTransition` | 라우터 독립적 레이어 합성기, 제스처/스크롤 조정기, 소스 앵커 레지스트리 및 커스텀 DSL.
`opalus-ui-adapter-nav3` · `...adapter.nav3` | `OpalusNavDisplay`, `OpalusNav3Metadata`, `OpalusNav3Transitions` | Jetpack Navigation 3(`NavEntry`) 및 예측 뒤로가기를 `OpalusTransitionHost`에 연결하는 공식 브리지.

## 2. TransitionPhase 유한 상태 머신

`OpalusTransitionHost`는 각 화면을 `LayerKey(contentKey, occurrence)` 키의 `LayerRecord`로 관리합니다. 퇴장 레이어를 마지막 프레임까지 유지하여 하단 페이지의 스크롤 상태를 보존하고 비행 중 가로채기를 가능하게 합니다.

<div class="opalus-diagram">
<svg viewBox="0 0 760 192" role="img" aria-label="TransitionPhase 유한 상태 머신" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="20" y="76" width="106" height="44" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="73" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Entering</text>

  <rect x="176" y="76" width="106" height="44" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)" stroke-width="2"/>
  <text x="229" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Entered</text>

  <rect x="336" y="24" width="110" height="44" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="391" y="51" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Dragging</text>

  <rect x="336" y="132" width="110" height="44" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="391" y="159" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Cancelling</text>

  <rect x="504" y="76" width="100" height="44" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="554" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Exiting</text>

  <rect x="642" y="76" width="98" height="44" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="691" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Settling</text>

  <line x1="126" y1="98" x2="172" y2="98" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <text x="149" y="82" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">progress -> 1</text>

  <path d="M 282 84 Q 308 46 332 46" fill="none" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <text x="292" y="42" text-anchor="middle" font-size="9.5" fill="var(--sl-color-accent-high)">스와이프 / 비행 중 재잡기</text>

  <line x1="391" y1="68" x2="391" y2="128" stroke="var(--sl-color-gray-3)" stroke-width="1.6" marker-end="url(#op-arrow-muted)"/>
  <text x="444" y="114" text-anchor="start" font-size="9" fill="var(--sl-color-gray-2)">임계값 미만 / 거부</text>

  <path d="M 336 154 Q 260 154 229 124" fill="none" stroke="var(--sl-color-gray-3)" stroke-width="1.6" marker-end="url(#op-arrow-muted)"/>

  <path d="M 446 46 Q 486 46 520 74" fill="none" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <line x1="282" y1="98" x2="500" y2="98" stroke="var(--sl-color-accent)" stroke-width="1.5" stroke-dasharray="4 3" marker-end="url(#op-arrow)"/>
  <text x="498" y="44" text-anchor="middle" font-size="9.5" fill="var(--sl-color-accent-high)">Pop / 확정</text>

  <line x1="604" y1="98" x2="638" y2="98" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <text x="621" y="85" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Zoom 카드 착지</text>

  <path d="M 73 76 Q 73 16 332 34" fill="none" stroke="var(--sl-color-accent)" stroke-width="1.2" stroke-dasharray="4 3" marker-end="url(#op-arrow)"/>
  <text x="215" y="18" text-anchor="middle" font-size="9.5" fill="var(--sl-color-gray-2)">애니메이션 도중 즉시 가로채기 지원 (OpalusGestureInterruption)</text>

  <text x="691" y="142" text-anchor="middle" font-size="9.5" fill="var(--sl-color-gray-2)">레이어 제거</text>

</svg>
</div>

단계 | 의미
---|---
`TransitionPhase.Entering` | 새로 푸시된 화면이 `0f -> 1f`로 진입 중.
`TransitionPhase.Entered` | 완전히 표시되어 정지 상태(`progress == 1f`).
`TransitionPhase.Dragging` | 터치/마우스 드래그, 중첩 스크롤 또는 OS 예측 뒤로가기로 구동 중.
`TransitionPhase.Cancelling` | 임계값 미만 또는 거부로 인해 `1f`로 복귀 탄성 이동 중.
`TransitionPhase.Exiting` | 뒤로가기 확정 또는 팝 완료; `0f`까지 퇴장 후 제거.
`TransitionPhase.Settling` | Zoom 카드 착지 후 배경 축소가 최종 안착 중.

## 3. 입력 및 제스처 라우팅 원리

<div class="opalus-diagram">
<svg viewBox="0 0 760 116" role="img" aria-label="입력 및 제스처 라우팅 파이프라인" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="12" y="24" width="136" height="68" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)"/>
  <text x="80" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">1. 포인터 / 시스템 뒤로</text>
  <text x="80" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">터치 · 마우스 · 예측 뒤로가기</text>
  <line x1="148" y1="58" x2="162" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="166" y="24" width="136" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="234" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">2. excludeSwipeBack()</text>
  <text x="234" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Initial 패스에서 제외 포인터 등록</text>
  <line x1="302" y1="58" x2="316" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="320" y="24" width="136" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="388" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">3. opalusTransitionHandoff</text>
  <text x="388" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">선택적 핸드오프 (PiP 등)</text>
  <line x1="456" y1="58" x2="470" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="474" y="24" width="136" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)"/>
  <text x="542" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">4. opalusSwipeBack + NestedScroll</text>
  <text x="542" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">스와이프 · 2D Zoom · 스크롤 연계</text>
  <line x1="610" y1="58" x2="624" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="628" y="24" width="120" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.6"/>
  <text x="688" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">5. BackGestureController</text>
  <text x="688" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">이벤트 발행 및 WillCommit 거부</text>

</svg>
</div>

`OpalusTransitionHost`에서는 `Modifier.opalusTransitionHandoff(...)`를 `Modifier.opalusSwipeBack()` **앞**에 배치하세요. 슬라이더 등 가로 드래그가 필요한 자식 요소에는 `Modifier.excludeSwipeBack()`을 적용하면 `PointerEventPass.Initial`에서 제외됩니다.

## 4. Navigation 3 브리지 및 `transitionSpec` 우선순위

`OpalusNavDisplay`는 Jetpack Navigation 3의 `backStack`, `entryProvider`, `entryDecorators`를 `OpalusTransitionHost`에 직접 연결하고, `NavigationEventHandler`를 등록해 예측 뒤로가기 진행률을 `externalBackProgress`로 전달합니다.

```text
Transition Resolution Precedence (highest -> lowest):
1. transitionSpec(from: T?, to: T)             // Route-pair dynamic override (supports replace & push)
2. OpalusNav3Metadata / entry.transition       // Per-destination metadata or entry transition
3. OpalusTransitionHost / OpalusNavDisplay     // Global fallback (default: OpalusPageTransitions.Ios.Push)
```

### 실시간 데모: 동적 라우트별 `transitionSpec`

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionDynamicSpec&amp;lang=ko" title="Dynamic transitionSpec Demo" loading="lazy"></iframe></div>

### Jetpack Navigation 3 연동 예제

```kotlin
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNav3Metadata
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.navigation.OpalusGestureMode
import io.github.opalusui.opalus.ui.navigation.opalusSwipeBack

OpalusNavDisplay(
    backStack = backStack,
    onBack = { if (backStack.size > 1) backStack.removeLast() },
    transition = OpalusPageTransitions.Ios.Push,
    transitionSpec = { from, to ->
        when {
            to is Route.Settings -> OpalusPageTransitions.Material3.SharedAxisZ
            to is Route.PlayerModal -> OpalusPageTransitions.VerticalDepthPush
            else -> null // fall back to entry metadata or default transition
        }
    },
    gesturesEnabled = true,
    gestureMode = OpalusGestureMode.Hybrid,
    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
    entryProvider = entryProvider {
        entry<Route.Home> { HomeScreen() }
        entry<Route.Detail>(
            metadata = OpalusNav3Metadata.transition(
                transition = OpalusPageTransitions.Ios.Zoom,
                sourceId = "hero-card",
            )
        ) { DetailScreen() }
    },
)
```

### 단축 오버로드: 보일러플레이트 없는 `OpalusNavDisplay`

`opalus-ui-adapter-nav3`는 반복되는 4가지 연결 코드를 하나로 통합한 공식 단축 오버로드를 제공합니다.

1. **`NavEntry` 자동 래핑**: `contentKey`, `entryMetadata` 및 후행 `content: @Composable (T) -> Unit`으로 `NavEntry`를 자동 생성합니다.
2. **`opalusSwipeBack()` 자동 부착**: `attachSwipeBack = true`(기본값)이고 Opalus 제스처가 활성화된 경우 자동으로 `.opalusSwipeBack()`을 적용합니다.
3. **통합 이탈 가드 `onDismissRequest`**: 시스템 뒤로 가기와 스와이프 커밋(`WillCommit`, 자동 `event.cancel()`)을 단일 `(top: T, proceed: () -> Unit)` 콜백으로 통합합니다.
4. **중첩 호스트 가림 자동 감지**: `disableGesturesWhenCovered = true`(기본값)일 때 `LocalOpalusAboveTransition.current == null`을 자동으로 결합해 상위 페이지에 가려진 하위 호스트의 제스처를 비활성화합니다.

```kotlin
OpalusNavDisplay(
    backStack = backStack,
    onBack = { if (backStack.size > 1) backStack.removeLast() },
    onDismissRequest = { top, proceed ->
        if (top is Route.Editor && hasUnsavedChanges) showDiscardDialog = true
        else proceed()
    },
    contentKey = { it.key },
) { route ->
    when (route) {
        Route.Home -> HomeScreen()
        is Route.Editor -> EditorScreen(route)
    }
}
```

## 5. 핵심 API 및 전체 매개변수

### `OpalusTransitionHost` (`opalus-ui-core` · `io.github.opalusui.opalus.ui.navigation`)

```kotlin
@Composable
fun <T : Any> OpalusTransitionHost(
    entries: List<OpalusTransitionEntry<T>>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    transition: OpalusPageTransition = OpalusPageTransitions.Ios.Push,
    transitionSpec: ((from: T?, to: T) -> OpalusPageTransition?)? = null,
    gesturesEnabled: Boolean = true,
    durationScale: Float = 1f,
    onBackProgress: ((Float) -> Unit)? = null,
    onGestureEvent: ((OpalusBackGestureEvent) -> Unit)? = null,
    externalBackProgress: Float? = null,
    gestureMode: OpalusGestureMode = OpalusGestureMode.Hybrid,
    stackSnapshot: () -> List<Any> = { entries.map { it.key } },
)
```

매개변수 | 타입 | 기본값 | 설명
---|---|---|---
`entries` | `List<OpalusTransitionEntry<T>>` | Required | 루트(0)부터 최상단까지 정렬된 화면 엔트리 목록.
`onBack` | `() -> Unit` | Required | 뒤로가기 제스처 확정 시 호출되는 콜백.
`modifier` | `Modifier` | `Modifier` | 호스트 Modifier. `.opalusSwipeBack()` 등을 부착합니다.
`transition` | `OpalusPageTransition` | `OpalusPageTransitions.Ios.Push` | 기본 트랜지션 프리셋.
`transitionSpec` | `((from: T?, to: T) -> OpalusPageTransition?)?` | `null` | 이전(`from`)과 대상(`to`) 라우트 키로 동적 전환을 결정하는 최우선 셀렉터.
`gesturesEnabled` | `Boolean` | `true` | 인터랙티브 뒤로가기 제스처 활성화 여부.
`durationScale` | `Float` | `1f` | 애니메이션 지속 시간 배율(예: `3f` 슬로모션).
`onBackProgress` | `((Float) -> Unit)?` | `null` | 실시간 뒤로가기 진행률(`0f..1f`) 콜백.
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | 제스처 라이프사이클 이벤트 수신. `cancel()`로 뒤로가기 거부 가능.
`externalBackProgress` | `Float?` | `null` | 시스템 예측 뒤로가기 진행률(비활성 시 `null`).
`gestureMode` | `OpalusGestureMode` | `OpalusGestureMode.Hybrid` | 제스처 모드: `Hybrid` / `SystemOnly` / `OpalusOnly` / `Disabled`.
`stackSnapshot` | `() -> List<Any>` | `{ entries.map { it.key } }` | 최신 스택 키의 동기 스냅샷으로 중복 팝을 방지합니다.

### `OpalusTransitionEntry<T : Any>`

매개변수 | 타입 | 기본값 | 설명
---|---|---|---
`key` | `T` | Required | 논리 라우트 키.
`contentKey` | `Any` | `key` | 안정적인 컴포지션 슬롯 키. 스크롤 상태 보존에 필수.
`transition` | `OpalusPageTransition?` | `null` | 화면별 전환 재정의.
`sourceId` | `Any?` | `null` | 소스 요소 모핑용 앵커 ID.
`fallback` | `VirtualZoomAnchor?` | `null` | 소스가 화면 밖일 때 사용할 가상 폴백 앵커.
`content` | `@Composable () -> Unit` | Required | 대상 화면 컴포저블.

### `OpalusNavDisplay` (`opalus-ui-adapter-nav3` · `io.github.opalusui.opalus.ui.adapter.nav3`)

매개변수 | 타입 | 기본값 | 설명
---|---|---|---
`backStack` | `List<T>` | Required | Navigation 3 백스택.
`onBack` | `() -> Unit` | `{}` | 최상단 화면을 팝하는 콜백.
`modifier` | `Modifier` | `Modifier` | 내부 `OpalusTransitionHost`에 적용되는 Modifier.
`entryDecorators` | `List<NavEntryDecorator<T>>` | `listOf(rememberSaveableStateHolderNavEntryDecorator())` | 상태를 보존하는 Nav3 데코레이터 목록.
`transition` | `OpalusPageTransition` | `OpalusPageTransitions.Ios.Push` | 기본 트랜지션.
`transitionSpec` | `((from: T?, to: T) -> OpalusPageTransition?)?` | `null` | 라우트 쌍별 동적 전환 셀렉터.
`gesturesEnabled` | `Boolean` | `true` | 제스처 활성화.
`durationScale` | `Float` | `1f` | 애니메이션 시간 배율.
`onBackProgress` | `((Float) -> Unit)?` | `null` | 뒤로가기 진행률 콜백.
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | 제스처 이벤트 콜백.
`gestureMode` | `OpalusGestureMode` | `OpalusGestureMode.Hybrid` | 시스템과 Opalus 제스처 중재 모드.
`entryProvider` | `(key: T) -> NavEntry<T>` | Required | 라우트 키를 `NavEntry`로 변환하는 프로바이더.

### `OpalusNav3Metadata` & `LocalOpalus*` CompositionLocals

- `OpalusNav3Metadata.transition(transition: OpalusPageTransition, sourceId: Any? = null, fallback: VirtualZoomAnchor? = null): Map<String, Any>` — Nav3 `NavEntry`에 전환 및 소스 메타데이터를 부착합니다.
- `LocalOpalusTransition` (`OpalusTransitionState?`) — 현재 페이지의 관찰 가능한 전환 상태(`visualProgress`, `timeProgress`, `elapsedDurationMillis`, `totalDurationMillis`, `durationScale`, `toInterruptionContext()` 포함).
- `LocalOpalusAboveTransition` (`OpalusTransitionState?`) — 현재 페이지 바로 위를 덮고 있는 페이지 상태.
- `LocalOpalusNavigationState` (`OpalusNavigationState?`) — 전체 스택 상태(`canInterruptTop` 포함).
- `OpalusTransitionHostState` / `rememberOpalusTransitionHostState()` — `navigation`, `topTransition`, `canInterruptTop`, `shouldConsumeSystemBack()`을 제공하는 선택적 호스트 상태 핸들로, Android 예측형 뒤로가기 및 시스템 뒤로가기 커밋 시 `OpalusGestureInterruption` 정책을 안전하게 적용합니다.
- `Modifier.opalusTransitionClickable(onClick: () -> Unit)` — 전환 중 중복 탭을 방지하고 데스크톱 마우스 클릭 시 불필요한 포커스 스크롤을 억제하는 클릭 모디파이어.
