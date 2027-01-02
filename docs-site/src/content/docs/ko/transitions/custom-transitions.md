---
title: "커스텀 트랜지션 제작 가이드 (DSL)"
description: "opalusTransition {}, OpalusLayerScope, OpalusGestureSpec, OpalusTransitionRenderer로 제로 리컴포지션 커스텀 페이지 전환을 만드는 7단계 완벽 가이드."
---

내장 17종 프리셋 외에 고유한 전환 효과가 필요하다면 `opalus-ui-core`의 `opalusTransition { ... }` DSL을 사용하세요. 제로 리컴포지션 `graphicsLayer` 렌더링, 인터랙티브 제스처, 비행 중 가로채기를 모두 자동으로 지원합니다.

## 실시간 데모: `opalusTransition {}` 커스텀 전환 3종

<div class="compose-demo" style="height: 500px"><iframe src="../../../compose/index.html?id=transitionCustomDsl&amp;lang=ko" title="Custom Transition DSL Playground" loading="lazy"></iframe></div>

## 커스텀 트랜지션 내부 동작 원리

<div class="opalus-diagram">
<svg viewBox="0 0 760 116" role="img" aria-label="커스텀 트랜지션 제로 리컴포지션 GPU 파이프라인" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="14" y="24" width="136" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)"/>
  <text x="82" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">opalusTransition { }</text>
  <text x="82" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">1회 생성 / remember 캐시</text>
  <line x1="150" y1="58" x2="164" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="168" y="24" width="138" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="237" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">OpalusCustomMotion</text>
  <text x="237" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">enter / exit / front / back / renderer</text>
  <line x1="306" y1="58" x2="320" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="324" y="24" width="132" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="390" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">TransitionLayers</text>
  <text x="390" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">안정적 노드 슬롯 유지</text>
  <line x1="456" y1="58" x2="470" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="474" y="24" width="136" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.6"/>
  <text x="542" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">graphicsLayer { }</text>
  <text x="542" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">OpalusLayerScope 재사용 (리컴포지션 0)</text>
  <line x1="610" y1="58" x2="624" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="628" y="24" width="120" height="68" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-accent)"/>
  <text x="688" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">자동 Offscreen + RenderEffect</text>
  <text x="688" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">반투명 또는 blur > 0dp 시 자동 전환</text>

</svg>
</div>

`CustomTransition.kt`의 핵심 아키텍처 보장:

1. **프레임당 제로 리컴포지션**: `foreground {}`와 `background {}`는 `graphicsLayer {}` 단계에서만 실행되어 전환 중 리컴포지션이 전혀 발생하지 않습니다.
2. **리시버 재사용 (GC 부하 0)**: 레이어당 하나의 `OpalusLayerScope`가 재사용되며 매 프레임 시작 시 기본값으로 초기화됩니다.
3. **자동 Offscreen 합성 전환**: 반투명 또는 `blur > 0.dp`일 때만 자동으로 `CompositingStrategy.Offscreen`을 활성화하고 정지 시 `Auto`로 복원합니다.
4. **안정적 슬롯 유지**: 다른 페이지가 덮어도 동일한 `Box` 슬롯을 유지해 스크롤 위치와 상태가 보존됩니다.

---

## 7단계 완벽 튜토리얼: 나만의 커스텀 트랜지션 만들기

### 1단계 · 정규화 진행률(Progress) 이해

모든 커스텀 전환은 `OpalusLayerScope`가 제공하는 정규화된 부동소수점 값의 함수로 작성합니다:

- **`progress` (`0f..1f`)**: `0f` = 완전히 화면 밖, `1f` = 완전히 표시됨. 전경 페이지를 구동합니다. `val t = 1f - progress`로 두면 계산이 직관적입니다.
- **`coveredProgress` (`0f..1f`)**: 하단(배경) 페이지가 상단 페이지에 덮인 정도(`0f` = 완전 노출, `1f` = 완전 덮임). `background {}` 내부에서 사용합니다.
- **`gestureProgress` (`0f..1f`)**: 실시간 인터랙티브 닫기 진행률(정지 `0f`, 완료 `1f`).
- **`isExiting` (`Boolean`)**: 뒤로가기 확정 또는 팝 이후에만 `true`. 진입과 퇴장을 비대칭으로 설계할 수 있습니다.

### 2단계 · 물리 모션 설정 (`motion` / `exitMotion`)

비행 중 제스처 속도 계승을 위해 `tween`보다 `opalusSpring(...)` 사용을 권장합니다. 퇴장 전용 `exitMotion`을 따로 지정할 수도 있습니다:

```kotlin
val myTransition = opalusTransition {
    // Notice: bounce is a Double! 0.0 = critically damped (no overshoot), 0.12 = playful bounce
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    exitMotion = opalusSpring(durationMillis = 360, bounce = 0.0)
}
```

### 3단계 · 전경 및 배경 레이어 변환 (`OpalusLayerScope`)

`foreground {}` / `background {}`의 이동량은 **픽셀(px)** 단위이며(`width`, `height`, `density` 활용), `cornerRadius`와 `blur`는 **`Dp`**를 받습니다:

```kotlin
val tiltReveal = opalusTransition {
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    foreground {
        val t = 1f - progress
        translationX = width * 0.85f * t   // slides in from the right
        rotationZ = 9f * t                 // subtle 9-degree tilt that levels to 0°
        scale = 1f - 0.12f * t             // grows from 0.88x to 1.0x
        cornerRadius = (28f * t).dp        // rounded card corners straighten to 0.dp
    }
    background {
        scale = 1f - 0.06f * coveredProgress
        alpha = 1f - 0.22f * coveredProgress
        blur = (6f * coveredProgress).dp   // GPU clamp blur on covered page
    }
}
```

### 4단계 · 인터랙티브 제스처 설정 (`gesture { ... }`)

시각적 이동 방향과 제스처 방향을 일치시키세요. 아래에서 올라오면 `SwipeDirection.Down`, 오른쪽에서 들어오면 `SwipeDirection.End`를 지정합니다:

```kotlin
gesture {
    direction = SwipeDirection.Down       // End, Start, Down, Up
    threshold = 0.28f                     // commit when dragged past 28% (null = engine default)
    region = BackGestureRegion.Anywhere   // Anywhere, LeadingEdge, or HandleOnly
    reference = GestureReference.Host     // Host (fixed viewport) or MovingLayer (tracks layer)
    interruption = OpalusGestureInterruption(
        enteringRange = 0f..1f,           // null disables mid-push takeover
        exitingRange = 0f..0.8f,          // block takeover in final 20% of exit
        reboundingRange = 0f..1f,         // null disables cancel-rebound takeover
        progressBasis = OpalusInterruptionProgressBasis.Time,
    )
    mode = OpalusGestureMode.Hybrid       // optional per-transition override
}
```

### 5단계 · `OpalusTransitionRenderer`를 활용한 고급 커스텀 드로잉

`graphicsLayer` 변환만으로 부족한 경우(동적 스크림, 커스텀 클립 경로 등) `OpalusTransitionRenderer`를 지정할 수 있습니다.

> **`OpalusTransitionRenderer` 필수 규칙**:
> 1. `content()`는 **정확히 한 번만** 호출해야 합니다.
> 2. 제로 리컴포지션을 유지하려면 `state.progress`를 반드시 `drawWithContent` 또는 `graphicsLayer` 내부에서만 읽으세요.

```kotlin
val scrimReveal = opalusTransition {
    motion = opalusSpring(durationMillis = 420, bounce = 0.0)
    foreground {
        translationY = height * (1f - progress)
        cornerRadius = (24f * (1f - progress)).dp
    }
    renderer = OpalusTransitionRenderer { state, content ->
        Box(
            Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    // Subtle top highlight that fades out as the sheet settles
                    val rimAlpha = (1f - state.progress).coerceIn(0f, 1f) * 0.25f
                    if (rimAlpha > 0.001f) {
                        drawRect(Color.White.copy(alpha = rimAlpha))
                    }
                }
        ) {
            content()
        }
    }
    gesture { direction = SwipeDirection.Down }
}
```

### 6단계 · 반투명 오버레이(`opaque = false`) 및 실무 주의사항

- **반투명 모달은 `opaque = false`**: 기본값 `opaque = true`에서는 완전히 덮인 하단 레이어가 최적화됩니다. 정지 상태에서도 하단 페이지가 비쳐야 한다면 반드시 `opaque = false`로 설정하세요.
- **첫/마지막 프레임 흰 화면 깜빡임 방지**: `opaque = false`가 아니라면 페이지 루트에 명시적인 배경색을 칠하고, 전환 객체는 최상위 `val` 또는 `remember`로 캐시하세요.
- **`OpalusLayerScope` 참조 저장 금지**: 매 프레임 재사용되므로 콜백 외부에 참조를 보관하지 마세요.
- **`scaleCoveredPage` 동작**: `scaleCoveredPage = false`로 설정하면 `background {}`에서 `scale`을 써도 `1f`로 고정됩니다.

### 7단계 · 바로 복사해 쓰는 실전 레시피 3종

```kotlin
// Recipe 1: Diagonal Tilt-Reveal (interactive right swipe)
val TiltRevealTransition = opalusTransition {
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    exitMotion = opalusSpring(durationMillis = 380, bounce = 0.0)
    foreground {
        val t = 1f - progress
        translationX = width * 0.85f * t
        rotationZ = 9f * t
        scale = 1f - 0.12f * t
        cornerRadius = (28f * t).dp
    }
    background {
        scale = 1f - 0.06f * coveredProgress
        alpha = 1f - 0.22f * coveredProgress
        blur = (6f * coveredProgress).dp
    }
    gesture {
        direction = SwipeDirection.End
        threshold = 0.30f
    }
}

// Recipe 2: 3D Page Flip (Y-axis rotation with midpoint alpha handoff)
val Flip3DTransition = opalusTransition {
    motion = tween(480, easing = OpalusMotionCurves.IosPush)
    foreground {
        rotationY = 90f * (1f - progress)
        alpha = if (progress < 0.5f) 0f else ((progress - 0.5f) * 2f)
        scale = 0.92f + 0.08f * progress
    }
    background {
        rotationY = -90f * coveredProgress
        alpha = if (coveredProgress > 0.5f) 0f else (1f - coveredProgress * 2f)
        scale = 1f - 0.08f * coveredProgress
    }
    gesture {
        direction = SwipeDirection.End
        threshold = 0.35f
    }
}

// Recipe 3: Translucent Blur Curtain (keeps previous page visible & blurred)
val BlurCurtainTransition = opalusTransition {
    motion = opalusSpring(durationMillis = 440, bounce = 0.05)
    opaque = false
    foreground {
        val t = 1f - progress
        translationY = height * 0.35f * t
        scale = 0.94f + 0.06f * progress
        alpha = progress
        cornerRadius = (24f * t).dp
    }
    background {
        blur = (14f * coveredProgress).dp
        scale = 1f - 0.04f * coveredProgress
    }
    gesture {
        direction = SwipeDirection.Down
        threshold = 0.25f
    }
}
```

## 커스텀 DSL 전체 매개변수 레퍼런스

### `OpalusTransitionBuilder` (`opalusTransition { ... }`)

속성 / 메서드 | 타입 | 기본값 | 설명
---|---|---|---
`motion` | `FiniteAnimationSpec<Float>` | `spring()` | 진입 애니메이션 사양(`exitMotion` 미설정 시 퇴장 겸용).
`exitMotion` | `FiniteAnimationSpec<Float>?` | `null` | 퇴장 전용 선택 애니메이션 사양.
`renderer` | `OpalusTransitionRenderer?` | `null` | 커스텀 드로잉 래퍼.
`scaleCoveredPage` | `Boolean` | `true` | `false`일 때 배경 스케일을 `1f`로 고정.
`opaque` | `Boolean` | `true` | 반투명 오버레이는 `false`로 설정.
`foreground(block)` | `OpalusLayerScope.() -> Unit` | `null` | 전경 레이어 프레임별 GPU 변환.
`background(block)` | `OpalusLayerScope.() -> Unit` | `null` | 배경 레이어 프레임별 GPU 변환.
`gesture(block)` | `OpalusGestureSpec.() -> Unit` | Default | 제스처 방향, 임계값, 영역 및 가로채기 설정.

### `OpalusLayerScope` Properties

속성 | 타입 | 단위 / 범위 | 프레임 초기값 | 설명
---|---|---|---|---
`state` | `OpalusTransitionState` | Read-only | Current layer | 전체 전환 상태 객체.
`progress` | `Float` | `0f..1f` | Read-only | 전경 진행률.
`coveredProgress` | `Float` | `0f..1f` | Read-only | 배경 덮임 진행률.
`gestureProgress` | `Float` | `0f..1f` | Read-only | 실시간 제스처 닫기 비율.
`isExiting` | `Boolean` | `true/false` | Read-only | 퇴장 확정 후 `true`.
`width` / `height` | `Float` | Pixels | Layer size | 현재 레이어 픽셀 너비/높이.
`density` | `Float` | px/dp | Screen density | 화면 밀도.
`translationX` / `Y` | `Float` | Pixels | `0f` | 수평 / 수직 픽셀 이동.
`scale` | `Float` | Multiplier | `1f` | 균일 스케일 배율.
`alpha` | `Float` | `0f..1f` | `1f` | 불투명도(반투명 시 자동 Offscreen 합성).
`rotationX` / `Y` / `Z` | `Float` | Degrees | `0f` | X / Y / Z 축 회전 각도(도).
`cornerRadius` | `Dp` | `>= 0.dp` | `0.dp` | 동적 모서리 둥글기 클립 반경.
`blur` | `Dp` | `>= 0.dp` | `0.dp` | GPU 클램프 블러 반경.

### `OpalusGestureSpec` & `OpalusGestureInterruption`

속성 | 타입 | 기본값 | 설명
---|---|---|---
`direction` | `SwipeDirection` | `SwipeDirection.End` | 스와이프 방향.
`threshold` | `Float?` | `null` | 확정에 필요한 진행률 임계값.
`region` | `BackGestureRegion` | `Anywhere` | 제스처 시작 영역(`Anywhere`, `LeadingEdge`, `HandleOnly`).
`scrollHandoff` | `OpalusScrollHandoff` | `AtRestOnly` | 세로 스크롤 경계 핸드오프 정책(`AtRestOnly`, `Continuous`, `Disabled`).
`reference` | `GestureReference` | `GestureReference.Host` | `Host`는 고정 뷰포트 기준, `MovingLayer`는 이동 레이어 추적.
`bounds` | `((Float, Rect, Boolean) -> Rect)?` | `null` | 동적 히트 테스트 영역 지정.
`interruption` | `OpalusGestureInterruption` | `Always`(`0f..1f`) | 단계별 허용 구간(`enteringRange`/`exitingRange`/`reboundingRange`, `null` 시 비활성화), `progressBasis`(기본 `OpalusInterruptionProgressBasis.Time` 또는 `Visual`), `blockMargins(...)`, 사용자 정의 비교 콜백 `shouldAllow`(`OpalusGestureInterruption.custom { ... }`)로 제스처 및 Android 예측형 뒤로가기 가로채기를 제어합니다.
`mode` | `OpalusGestureMode?` | `null` | 전환별 제스처 모드 재정의.

모든 기본 프리셋과 `opalusTransition`은 `OpalusTransitionState` 및 `OpalusInterruptionContext`에서 시간 진행률(`timeProgress`, `elapsedDurationMillis`, `totalDurationMillis`, `durationScale`)과 단계 정규화된 시각 진행률(`visualProgress`, `0f..1f`)을 모두 제공합니다. `OpalusGestureInterruption.blockMargins(exitEnd = 0.2f, basis = OpalusInterruptionProgressBasis.Visual)`로 닫힘 애니메이션 마지막 20% 구간의 가로채기를 차단할 수 있으며, Android에서도 `OpalusNavDisplay` / `OpalusTransitionHostState.shouldConsumeSystemBack()`가 앱 종료 없이 차단된 뒤로가기를 안전하게 소비합니다.

### Physics Helpers: `opalusSpring`, `OpalusMotionCurves`, `OpalusMotionSprings`

- `opalusSpring(durationMillis: Int = 420, bounce: Double = 0.0, visibilityThreshold: Float = 0.002f): SpringSpec<Float>` — SwiftUI 스타일의 `(durationMillis, bounce)`를 Compose 스프링으로 변환.
- `OpalusMotionCurves.IosPush` / `IosPushReversed` — 정규화 지수 감쇠 곡선(`400ms`, `τ = 61ms`).
- `OpalusMotionSprings` — 사전 보정 스프링: `Standard`, `PushRelease`, `ZoomFlight`, `ZoomCoveredReturn`, `ZoomTracking`, `ZoomRebound`, `ZoomLanding`, `Page`.
