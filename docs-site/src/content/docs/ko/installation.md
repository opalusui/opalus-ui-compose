---
title: 설치 및 Gradle 설정
description: Kotlin 2.5.0 / Compose Multiplatform 1.13.0 프로젝트에 Opalus UI Compose 모듈을 설정하는 방법.
---

Compose Multiplatform 프로젝트(**Kotlin `2.5.0` · Compose Multiplatform `1.13.0`**)에 Opalus UI 모듈을 선언하여 리퀴드 글래스 컴포넌트, 네이티브 햅틱 및 코루틴 기반 다이얼로그를 바로 구축하세요.

## 버전 카탈로그

`gradle/libs.versions.toml`에 의존성을 추가합니다:

```toml
[versions]
opalusUi = "0.5.0"
kyant-backdrop = "2.0.1"
kyant-shapes = "1.2.1"

[libraries]
# 핵심 비동기 다이얼로그 및 SurfaceHost 시스템
opalus-ui-core = { module = "io.github.opalusui:opalus-ui-core", version.ref = "opalusUi" }

# iOS 26/27 리퀴드 글래스 컨트롤, 탭 바, 메타볼 및 네이티브 햅틱
opalus-ui-liquid = { module = "io.github.opalusui:opalus-ui-liquid", version.ref = "opalusUi" }
```

## 모듈 의존성

공유 모듈의 `build.gradle.kts`에 의존성을 추가합니다(`opalus-ui-liquid`는 `opalus-ui-core`, `kyant-backdrop`, `kyant-shapes`를 `api(...)`로 제공합니다):

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            // 비동기 다이얼로그 및 SurfaceHost 시스템
            implementation(libs.opalus.ui.core)

            // 리퀴드 글래스 컨트롤, 메타볼 및 네이티브 햅틱
            implementation(libs.opalus.ui.liquid)
        }
    }
}
```

## 루트 래퍼 빠른 시작

앱 루트를 `LiquidTheme`, `LiquidBackdropBox`, `SurfaceHost`로 한 번 감싸세요:

```kotlin
@Composable
fun App() {
    LiquidTheme(
        isDark = isSystemInDarkTheme(),
        renderQuality = LiquidRenderQuality.Liquid,
        prewarmShaders = true,
        hapticsPolicy = LiquidHapticsPolicy.AppleNative
    ) {
        LiquidBackdropBox(
            modifier = Modifier.fillMaxSize(),
            background = { AppBackground() }
        ) {
            SurfaceHost {
                MainScreen()
            }
        }
    }
}
```

## 플랫폼 지원 매트릭스

플랫폼 | 최소 요구 사항 | 상태 | 설명
---|---|---|---
Android | API 24+ | 지원됨 | `VIBRATE` 권한 없는 네이티브 `View.performHapticFeedback`(API 24–34+ 자동 매핑) 내장.
Desktop JVM | Java 21+ | 지원됨 | macOS, Windows, Linux에서 하드웨어 가속 Skia 렌더링을 제공합니다.
iOS | iOS 15+ | 지원됨 | 네이티브 Metal 렌더링 및 캐시된 UIKit Taptic Engine 제너레이터(`intensity`·`prepare()` 지원) 내장.
Web Wasm | WasmGC | 지원됨 | WebAssembly 및 Skiko 런타임 기반 고성능 Canvas 렌더링.
Web JS | ES2020 | 지원됨 | 구형 브라우저 호환 폴백을 제공하는 JavaScript Canvas 타깃.

## 다음 단계

- 광학 렌더링 파이프라인: [리퀴드 글래스 시스템](../guides/liquid-glass/).
- 햅틱 커스터마이징: [네이티브 햅틱 시스템](../guides/haptics/).
- 코루틴 기반 다이얼로그: [비동기 다이얼로그 및 SurfaceHost](../guides/surface-dialogs/).

```kotlin
// 선택: Jetpack Navigation 3 브리지 (OpalusNavDisplay + 예측 뒤로가기)
implementation("io.github.opalusui:opalus-ui-adapter-nav3:0.5.0")
```
