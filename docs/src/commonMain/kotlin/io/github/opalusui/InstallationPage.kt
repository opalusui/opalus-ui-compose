package io.github.opalusui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.opalusui.i18n.l10n

@Composable
fun InstallationPage() {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isMobile = maxWidth < 768.dp
        val pagePadding = if (isMobile) 16.dp else 32.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(pagePadding),
            verticalArrangement = Arrangement.spacedBy(if (isMobile) 20.dp else 28.dp)
        ) {
            M3SectionHeader(
                title = l10n(
                    en = "Installation & Gradle Setup",
                    zh = "安装与 Gradle 配置",
                    ja = "インストールと Gradle 設定",
                    ko = "설치 및 Gradle 설정"
                ),
                subtitle = l10n(
                    en = "Declare Opalus UI modules in your Compose Multiplatform project (Kotlin 2.5.0 · Compose Multiplatform 1.13.0) to start building with fluid glass components, native haptics, and suspend-driven dialogs.",
                    zh = "在 Compose Multiplatform 项目（Kotlin 2.5.0 · Compose Multiplatform 1.13.0）中引入 Opalus UI 模块，即可快速构建流体玻璃组件、原生触觉马达与协程驱动的异步弹窗。",
                    ja = "Compose Multiplatform プロジェクト（Kotlin 2.5.0 · Compose Multiplatform 1.13.0）に Opalus UI モジュールを追加して、流体ガラス UI・ネイティブ触覚・コルーチン駆動ダイアログを使い始めましょう。",
                    ko = "Compose Multiplatform 프로젝트(Kotlin 2.5.0 · Compose Multiplatform 1.13.0)에 Opalus UI 모듈을 선언하여 리퀴드 글래스 컴포넌트, 네이티브 햅틱 및 코루틴 기반 다이얼로그를 바로 구축하세요."
                ),
                badge = "v0.3.10"
            )

            // Version Catalog
            M3CodeBlock(
                title = "gradle/libs.versions.toml",
                code = """[versions]
opalusUi = "0.3.10"
kyant-backdrop = "2.0.1"
kyant-shapes = "1.2.1"

[libraries]
# Core Dialogs & Surface System
opalus-ui-core = { module = "io.github.opalusui:opalus-ui-core", version.ref = "opalusUi" }

# iOS 27 HIG Fluid Glass Droplet Tab Bar
opalus-ui-liquid = { module = "io.github.opalusui:opalus-ui-liquid", version.ref = "opalusUi" }"""
            )

            // build.gradle.kts
            M3CodeBlock(
                title = "build.gradle.kts (Module)",
                code = """kotlin {
    sourceSets {
        commonMain.dependencies {
            // Import core module for async dialogs
            implementation(libs.opalus.ui.core)

            // Import liquid module for fluid glass navigation
            implementation(libs.opalus.ui.liquid)
        }
    }
}"""
            )

            // Platform Matrix
            val supportedLabel = l10n("Supported", "已支持", "対応済み", "지원됨")
            M3ParameterTable(
                parameters = listOf(
                    ParamItem(
                        "Android", "API 24+", supportedLabel,
                        l10n(
                            en = "Full Jetpack Compose support with zero-permission native `View.performHapticFeedback` (API 24–34+ `TOGGLE_ON/OFF`, `SEGMENT_TICK`, `CONFIRM`/`REJECT`).",
                            zh = "完整支持 Android Jetpack Compose 渲染，内置免 `VIBRATE` 权限原生 `View.performHapticFeedback` 触感反馈（API 24–34+ 自动分级映射）。",
                            ja = "Android Jetpack Compose 完全対応。`VIBRATE` 権限不要のネイティブ `View.performHapticFeedback`（API 24–34+ 自動マッピング）を内蔵。",
                            ko = "Android Jetpack Compose 완벽 지원. `VIBRATE` 권한 없는 네이티브 `View.performHapticFeedback`(API 24–34+ 자동 매핑) 내장."
                        )
                    ),
                    ParamItem(
                        "Desktop JVM", "Java 21+", supportedLabel,
                        l10n(
                            en = "Hardware-accelerated Skia rendering on macOS, Windows, and Linux.",
                            zh = "在 macOS、Windows 与 Linux 上提供硬件加速 Skia 渲染。",
                            ja = "macOS・Windows・Linux でハードウェア加速 Skia 描画に対応。",
                            ko = "macOS, Windows, Linux에서 하드웨어 가속 Skia 렌더링을 제공합니다."
                        )
                    ),
                    ParamItem(
                        "iOS", "iOS 15+", supportedLabel,
                        l10n(
                            en = "Native Metal-backed rendering plus cached UIKit Taptic Engine generators (`UIImpactFeedbackGenerator`, `UISelectionFeedbackGenerator`, `UINotificationFeedbackGenerator`) with `prepare()` warm-up.",
                            zh = "原生 Metal 渲染并内置缓存复用 UIKit Taptic Engine 马达驱动（`UIImpact` / `UISelection` / `UINotification`），支持 `intensity` 与 `prepare()` 预热。",
                            ja = "ネイティブ Metal 描画に加え、キャッシュ済み UIKit Taptic Engine ジェネレーター（`intensity`・`prepare()` 対応）を内蔵。",
                            ko = "네이티브 Metal 렌더링 및 캐시된 UIKit Taptic Engine 제너레이터(`intensity`·`prepare()` 지원) 내장."
                        )
                    ),
                    ParamItem(
                        "Web Wasm", "WasmGC", supportedLabel,
                        l10n(
                            en = "High-performance Canvas rendering via WebAssembly and Skiko runtime.",
                            zh = "基于 WebAssembly 与 Skiko 运行时的高性能 Canvas 渲染。",
                            ja = "WebAssembly と Skiko ランタイムによる高性能 Canvas 描画。",
                            ko = "WebAssembly 및 Skiko 런타임 기반 고성능 Canvas 렌더링."
                        )
                    ),
                    ParamItem(
                        "Web JS", "ES2020", supportedLabel,
                        l10n(
                            en = "JavaScript Canvas target with compatibility fallback for legacy browsers.",
                            zh = "提供面向传统浏览器的 JavaScript Canvas 兼容回退目标。",
                            ja = "レガシーブラウザ向け互換フォールバック付きの JavaScript Canvas ターゲット。",
                            ko = "구형 브라우저 호환 폴백을 제공하는 JavaScript Canvas 타깃."
                        )
                    )
                )
            )
        }
    }
}
