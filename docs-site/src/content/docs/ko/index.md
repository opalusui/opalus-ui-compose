---
title: Opalus UI Compose
description: Material You 디자인 시스템과 iOS 26/27 리퀴드 글래스를 결합한 Compose Multiplatform UI 툴킷.
---

Opalus UI Compose는 Material Design 3의 사용성과 Apple HIG의 리퀴드 글래스 광학 미학을 결합합니다. JNI 오버헤드 없는 순수 Kotlin 멀티플랫폼 컴파일과 SkSL 셰이더 하드웨어 가속을 제공하며, 모든 인터랙티브 데모는 사전 컴파일된 실제 Compose WebAssembly 컴포넌트를 실행합니다.

**리퀴드(Liquid)**, **반투명(Frosted)**, **단색(Solid)**을 전환하고 색상 버튼으로 다섯 가지 배경을 비교하세요.

<div class="compose-demo" style="height: 260px"><iframe src="../compose/index.html?id=button&amp;lang=ko" title="LiquidButton" loading="lazy"></iframe></div>

```kotlin
var count by remember { mutableIntStateOf(0) }
LiquidButton(onClick = { count++ }) {
    Text("$count 회 클릭")
}
```

## 모듈 개요

모듈 | 태그 | 설명
---|---|---
`opalus-ui-liquid` | `iOS 27 HIG` | 리퀴드 글래스 컨트롤 전체, 트리플 백드롭 렌즈 확대 탭 바, `ClipOp.Difference` 잔상 방지 컷아웃, 3단계 화질, 자동 셰이더 예열, 네이티브 `AppleNative` 햅틱 엔진.
**Liquid Metaball Group** | `iOS 27` | SwiftUI `GlassEffectContainer`에 맞춘 상태·Modifier 기반 액적 융합 시스템. 순서 독립적 C∞ SDF 스무스 유니온, 팽창 방지 법선 게이팅, Union-Find 클러스터링 지원.
`opalus-ui-core` | `Async Surface` | 코루틴 기반 모달 다이얼로그 아키텍처(`SurfaceHost` / `useSurface()`). 상태 끌어올리기와 `remember { mutableStateOf }` 보일러플레이트 없이 suspend 함수에서 직접 호출합니다.

## 핵심 아키텍처 기둥

### 01 · 제로 고스팅
역방향 기하 차집합 컷아웃(`ClipOp.Difference`)으로 투명 액적이 텍스트 위를 지날 때 생기는 잔상과 회색 테두리를 완벽히 제거합니다.

### 02 · 3D 광학 렌즈
스크롤 배경 위에서 실시간 물리 굴절, 메니스커스 확대, 45° 대각선 스페큘러 하이라이트, 색수차 분산을 렌더링합니다.

### 03 · 감쇠 물리 모션
정밀 속도 추적과 임계 감쇠 스프링 애니메이션으로 자연스러운 신축, 압축 및 경계 관성 반발을 구현합니다.

### 04 · 네이티브 햅틱 및 3단계 화질
iOS UIKit Taptic Engine 및 권한 불필요 Android `View.performHapticFeedback`(기본 `AppleNative`)과 `Liquid` / `Frosted` / `Solid` 화질 및 프로세스당 1회 자동 셰이더 예열을 지원합니다.

## 빠른 탐색

- [설치 및 Gradle 설정](./installation/) — Kotlin `2.5.0`, Compose Multiplatform `1.13.0` 및 5개 플랫폼 지원 표.
- [리퀴드 글래스 시스템](./guides/liquid-glass/) — `LiquidTheme`, `LiquidBackdropBox`, 광학 파이프라인, `LiquidGlassVariant`, `LiquidRenderQuality`, `LiquidGlassPrewarm`.
- [네이티브 햅틱 시스템](./guides/haptics/) — SwiftUI 17+ `Weight` / `Flexibility` / `intensity`, 전체 30개 `LiquidHapticSource` 매핑, `Modifier.liquidSensoryFeedback`.
- [동심 모서리 및 스크롤 엣지 효과](./guides/layout-effects/) — `ConcentricRoundedShape` 및 `Modifier.liquidScrollEdgeEffect`.
- [비동기 다이얼로그 및 SurfaceHost](./guides/surface-dialogs/) — `SurfaceHost`, `useSurface()`, `controller.dialogs`, M3 슬롯 컴포넌트.
- [컴포넌트 개요](./components/buttons-and-actions/) — 8개 분류, 총 47개 컴포넌트 둘러보기.

- **[트랜지션 및 애니메이션](transitions/overview/)**: 17가지 내장 iOS / Material 3 / 깊이 / 블러 전환, 커스텀 `opalusTransition {}` DSL, 인터랙티브 제스처·핸드오프 및 Navigation 3 브리지(`OpalusNavDisplay`).
