<p align="center">
  <img src="assets/compose-cube.svg" width="72" height="72" alt="Opalus UI Compose" />
</p>

<h1 align="center">Opalus UI Compose</h1>

<p align="center">
  <strong>Compose Multiplatform용 iOS 26/27 리퀴드 글래스(Liquid Glass) 및 SwiftUI 정렬 UI 툴킷</strong>
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md"><strong>한국어</strong></a> ·
  <a href="README.he.md">עברית</a> ·
  <a href="README.fr.md">Français</a>
</p>

<p align="center">
  <a href="https://opalusui.github.io/opalus-ui-compose/ko/"><img src="https://img.shields.io/badge/Docs-공식%20문서-4285F4?style=flat-square" alt="공식 문서" /></a>
  <a href="https://central.sonatype.com/artifact/io.github.opalusui/opalus-ui-liquid"><img src="https://img.shields.io/badge/Maven%20Central-0.5.0-007ec6?style=flat-square" alt="Maven Central 0.5.0" /></a>
  <a href="https://github.com/opalusui/opalus-ui-compose/releases"><img src="https://img.shields.io/badge/Release-v0.5.0-2ea44f?style=flat-square" alt="GitHub Release" /></a>
  <img src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat-square" alt="Kotlin 2.5.0" />
  <img src="https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?style=flat-square" alt="Compose Multiplatform 1.13.0" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow?style=flat-square" alt="MIT License" /></a>
</p>

---

**Opalus UI Compose**는 Material Design 3의 개발 편의성과 Apple Human Interface Guidelines(iOS 26/27)의 리퀴드 글래스 광학 표현을 결합한 Compose Multiplatform UI 툴킷입니다. 순수 Kotlin Multiplatform과 SkSL 하드웨어 가속으로 구현되어 **47개 이상의 컴포넌트**, 코루틴 기반 비동기 Surface, 감쇠 스프링 물리 애니메이션, 네이티브 플랫폼 햅틱 피드백을 **Android, iOS, Desktop, JS, WebAssembly(WasmJs)** 전반에 제공합니다.

---

## 공식 문서 및 라이브 데모

공식 문서 사이트의 모든 컴포넌트 페이지에는 **실시간 상호작용이 가능한 Compose Multiplatform(WasmJs) 데모**가 내장되어 있으며, `Liquid` · `Frosted` · `Solid` 3단계 렌더링 품질과 다양한 배경을 즉시 비교해 볼 수 있습니다.

- **공식 문서**: https://opalusui.github.io/opalus-ui-compose/ko/
- **다국어 문서**: [English](https://opalusui.github.io/opalus-ui-compose/) · [简体中文](https://opalusui.github.io/opalus-ui-compose/zh/) · [日本語](https://opalusui.github.io/opalus-ui-compose/ja/) · [한국어](https://opalusui.github.io/opalus-ui-compose/ko/)
- **설치 및 설정**: [설치 가이드](https://opalusui.github.io/opalus-ui-compose/ko/installation/)
- **핵심 시스템 가이드**:
  - [리퀴드 글래스 시스템](https://opalusui.github.io/opalus-ui-compose/ko/guides/liquid-glass/) — `LiquidTheme`, `LiquidBackdropBox`, 광학 파이프라인, `LiquidGlassVariant`, `LiquidRenderQuality`, `LiquidGlassPrewarm`
  - [네이티브 햅틱 시스템](https://opalusui.github.io/opalus-ui-compose/ko/guides/haptics/) — `AppleNative` 기본값, SwiftUI 스타일 `Modifier.liquidSensoryFeedback`, `ProvideLiquidHaptics`
  - [동심 둥근 모서리 및 스크롤 가장자리 효과](https://opalusui.github.io/opalus-ui-compose/ko/guides/layout-effects/) — `ConcentricRoundedShape` 및 `Modifier.liquidScrollEdgeEffect`
  - [비동기 대화상자 및 SurfaceHost](https://opalusui.github.io/opalus-ui-compose/ko/guides/surface-dialogs/) — `SurfaceHost`, `useSurface()`, 코루틴 기반 모달 표시

---

## 주요 특징

- **3D 광학 리퀴드 글래스**: 실시간 SkSL 굴절, 메니스커스 확대, 45° 대각선 스페큘러 베벨, 색수차 분산, `ClipOp.Difference` 기반 잔상 방지 컷아웃.
- **유체 메타볼 융합(Metaball Fusion)**: SwiftUI `GlassEffectContainer`에 대응하는 State & Modifier 물방울 융합 시스템으로, 순서 무관 C∞ SDF 스무스 유니온과 공간 클러스터링을 지원합니다.
- **3단계 렌더링 품질**: `Liquid`(전체 셰이더 광학), `Frosted`(경량 블러), `Solid`(셰이더 없는 폴백) 간 매끄러운 전환과 프로세스당 1회 자동 셰이더 사전 예열을 제공합니다.
- **기본 내장 네이티브 햅틱**: iOS UIKit Taptic Engine 및 권한이 필요 없는 Android `View.performHapticFeedback`(`AppleNative` 기본값)을 기본 제공하며, SwiftUI 스타일의 세밀한 재정의(`Weight`, `Flexibility`, `intensity`)와 전역 정책을 지원합니다.
- **코루틴 기반 Surface 시스템(`opalus-ui-core`)**: 경고창, 확인 대화상자, 시트, 팝오버, 메뉴 및 분리형 피커를 `suspend` 함수(`surface.showLiquidAlert(...)`, `surface.showLiquidDatePicker(...)` 등)로 표시하여 반복적인 `mutableStateOf` 상태 끌어올리기를 제거합니다.
- **감쇠 스프링 물리**: 속도 추적, 신축 모핑, 즉각적인 누름 하이라이트, 경계 고무줄 반동을 제공합니다.

---

## 지원 플랫폼

| 플랫폼 | Target | 상태 |
| :--- | :--- | :--- |
| **Android** | `androidTarget` (API 24+) | 지원 |
| **iOS** | `iosArm64`, `iosSimulatorArm64` | 지원 |
| **Desktop** | `jvm("desktop")` (Windows / macOS / Linux) | 지원 |
| **Web (JS)** | `js(IR)` Browser | 지원 |
| **Web (WasmJs)** | `wasmJs` Browser | 지원 |

---

## 컴포넌트 카탈로그 (47개 컴포넌트)

| 카테고리 | 컴포넌트 | 문서 |
| :--- | :--- | :--- |
| **버튼 및 동작** | `LiquidButton`, `LiquidIconButton`, `LiquidEditButton`, `LiquidPasteButton`, `LiquidLink`, `LiquidShareLink`, `LiquidControlGroup`, `LiquidMenu`, `LiquidContextMenu` | [개요](https://opalusui.github.io/opalus-ui-compose/ko/components/buttons-and-actions/) |
| **텍스트 및 검색** | `LiquidTextField`, `LiquidSecureField`, `LiquidTextEditor`, `LiquidSearchBar` | [개요](https://opalusui.github.io/opalus-ui-compose/ko/components/text-and-search/) |
| **선택 및 입력** | `LiquidToggle`, `LiquidSlider`, `LiquidStepper`, `LiquidPicker`, `LiquidSegmentedControl`, `LiquidChip`, `LiquidDatePicker`, `LiquidColorPicker` | [개요](https://opalusui.github.io/opalus-ui-compose/ko/components/selection-and-input/) |
| **탐색 및 도구 막대** | `LiquidTabBar`, `LiquidTabSearchOrb`, `LiquidNavigationSplitView`, `LiquidNavigationBar`, `LiquidFloatingToolbar` | [개요](https://opalusui.github.io/opalus-ui-compose/ko/components/navigation-and-toolbars/) |
| **목록 및 컨테이너** | `LiquidList`, `LiquidSwipeActionsRow`, `LiquidTable`, `LiquidDisclosureGroup`, `LiquidGroupBox`, `LiquidLabeledContent`, `LiquidContentUnavailableView` | [개요](https://opalusui.github.io/opalus-ui-compose/ko/components/lists-and-containers/) |
| **상태 표시** | `LiquidProgressView`, `LiquidGauge`, `LiquidBadge`, `LiquidPageControl`, `LiquidPullToRefreshIndicator` | [개요](https://opalusui.github.io/opalus-ui-compose/ko/components/indicators/) |
| **대화상자 및 패널** | `LiquidAlert`, `LiquidConfirmationDialog`, `LiquidSheet`, `LiquidPopover`, `LiquidInspector`, `LiquidToast`, `LiquidTipView` | [개요](https://opalusui.github.io/opalus-ui-compose/ko/components/presentations/) |
| **유리 효과** | `LiquidGlassSurface`, `LiquidMetaballContainer` | [개요](https://opalusui.github.io/opalus-ui-compose/ko/components/glass-effects/) |

---

## 설치

아티팩트는 **Maven Central**(`io.github.opalusui`)에 배포되어 있습니다. `opalus-ui-liquid`는 `opalus-ui-core`를 전이적으로 노출합니다.

### Version Catalog (`gradle/libs.versions.toml`)

```toml
[versions]
opalusUi = "0.5.0"

[libraries]
opalus-ui-core = { module = "io.github.opalusui:opalus-ui-core", version.ref = "opalusUi" }
opalus-ui-liquid = { module = "io.github.opalusui:opalus-ui-liquid", version.ref = "opalusUi" }
```

### 모듈 `build.gradle.kts`

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.opalus.ui.core)
            implementation(libs.opalus.ui.liquid)
        }
    }
}
```

또는 직접 의존성 좌표 사용:

```kotlin
implementation("io.github.opalusui:opalus-ui-core:0.5.0")
implementation("io.github.opalusui:opalus-ui-liquid:0.5.0")
```

---

## 빠른 시작

```kotlin
@Composable
fun App() {
    LiquidTheme {
        SurfaceHost {
            val surface = useSurface()
            val scope = rememberCoroutineScope()

            LiquidBackdropBox(modifier = Modifier.fillMaxSize()) {
                LiquidButton(
                    onClick = {
                        scope.launch {
                            surface.showLiquidAlert(
                                title = "Hello Opalus UI",
                                message = "리퀴드 글래스와 코루틴 Surface로 동작합니다.",
                                actions = listOf(
                                    LiquidAlertAction("확인") {}
                                )
                            )
                        }
                    }
                ) {
                    Text("Liquid Alert 열기")
                }
            }
        }
    }
}
```

---

## 프로젝트 모듈

| 모듈 | 설명 |
| :--- | :--- |
| `opalus-ui-core` | 코루틴 기반 `SurfaceHost`, `SurfaceController`, `useSurface()` 및 모달/대화상자 프리미티브. |
| `opalus-ui-liquid` | iOS 26/27 리퀴드 글래스 디자인 시스템, 47개 이상의 컴포넌트, SkSL 광학, 메타볼 융합 및 네이티브 햅틱. |
| `playground` | 멀티플랫폼 인터랙티브 쇼케이스 앱(Android, iOS, Desktop, Web). |
| `docs` | Compose WasmJs 인터랙티브 컴포넌트 데모 호스트 및 API 추출기. |
| `docs-site` | Astro Starlight 기반 다국어 공식 문서 사이트. |

### 로컬 실행

```bash
# Desktop Playground 실행
./gradlew :playground:run

# 라이브러리 단위 테스트 실행
./gradlew :opalus-ui-liquid:desktopTest
```

---

## 라이선스

이 프로젝트는 [MIT License](LICENSE)를 따릅니다.
