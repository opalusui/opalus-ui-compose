---
title: インストールと Gradle 設定
description: Kotlin 2.5.0 / Compose Multiplatform 1.13.0 プロジェクトで Opalus UI Compose を導入する手順。
---

Compose Multiplatform プロジェクト（**Kotlin `2.5.0` · Compose Multiplatform `1.13.0`**）に Opalus UI モジュールを追加して、流体ガラス UI・ネイティブ触覚・コルーチン駆動ダイアログを使い始めましょう。

## バージョンカタログ

`gradle/libs.versions.toml` に依存関係を追加します：

```toml
[versions]
opalusUi = "0.6.0"
kyant-backdrop = "2.0.1"
kyant-shapes = "1.2.1"

[libraries]
# 非同期ダイアログ & SurfaceHost コア
opalus-ui-core = { module = "io.github.opalusui:opalus-ui-core", version.ref = "opalusUi" }

# iOS 26/27 流体ガラス UI・タブバー・メタボール・ネイティブ触覚
opalus-ui-liquid = { module = "io.github.opalusui:opalus-ui-liquid", version.ref = "opalusUi" }
```

## モジュール依存関係

共有モジュールの `build.gradle.kts` に宣言します（`opalus-ui-liquid` は `opalus-ui-core`・`kyant-backdrop`・`kyant-shapes` を `api(...)` で公開しています）：

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            // 非同期ダイアログ & SurfaceHost システム
            implementation(libs.opalus.ui.core)

            // 流体ガラス UI・メタボール・ネイティブ触覚エンジン
            implementation(libs.opalus.ui.liquid)
        }
    }
}
```

## ルート構成クイックスタート

アプリのルートを `LiquidTheme`・`LiquidBackdropBox`・`SurfaceHost` で 1 度ラップします：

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

## プラットフォーム対応表

プラットフォーム | 要件 | 状態 | 備考
---|---|---|---
Android | API 24+ | 対応済み | `VIBRATE` 権限不要のネイティブ `View.performHapticFeedback`（API 24–34+ 自動マッピング）を内蔵。
Desktop JVM | Java 21+ | 対応済み | macOS・Windows・Linux でハードウェア加速 Skia 描画に対応。
iOS | iOS 15+ | 対応済み | ネイティブ Metal 描画に加え、キャッシュ済み UIKit Taptic Engine ジェネレーター（`intensity`・`prepare()` 対応）を内蔵。
Web Wasm | WasmGC | 対応済み | WebAssembly と Skiko ランタイムによる高性能 Canvas 描画。
Web JS | ES2020 | 対応済み | レガシーブラウザ向け互換フォールバック付きの JavaScript Canvas ターゲット。

## 次のステップ

- 光学パイプラインの詳細：[リキッドガラスシステム](../guides/liquid-glass/)。
- 触覚のカスタマイズ：[ネイティブ触覚システム](../guides/haptics/)。
- コルーチン駆動ダイアログ：[非同期ダイアログと SurfaceHost](../guides/surface-dialogs/)。

```kotlin
// 任意：Jetpack Navigation 3 ブリッジ（OpalusNavDisplay + 予測型バック）
implementation("io.github.opalusui:opalus-ui-adapter-nav3:0.6.0")
```
