<p align="center">
  <img src="assets/compose-cube.svg" width="72" height="72" alt="Opalus UI Compose" />
</p>

<h1 align="center">Opalus UI Compose</h1>

<p align="center">
  <strong>Compose Multiplatform 向け iOS 26/27 Liquid Glass・SwiftUI 準拠 UI ツールキット</strong>
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.ja.md"><strong>日本語</strong></a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.he.md">עברית</a> ·
  <a href="README.fr.md">Français</a>
</p>

<p align="center">
  <a href="https://opalusui.github.io/opalus-ui-compose/ja/"><img src="https://img.shields.io/badge/Docs-公式サイト-4285F4?style=flat-square" alt="公式ドキュメント" /></a>
  <a href="https://central.sonatype.com/artifact/io.github.opalusui/opalus-ui-liquid"><img src="https://img.shields.io/badge/Maven%20Central-0.4.3-007ec6?style=flat-square" alt="Maven Central 0.4.3" /></a>
  <a href="https://github.com/opalusui/opalus-ui-compose/releases"><img src="https://img.shields.io/badge/Release-v0.4.3-2ea44f?style=flat-square" alt="GitHub Release" /></a>
  <img src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat-square" alt="Kotlin 2.5.0" />
  <img src="https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?style=flat-square" alt="Compose Multiplatform 1.13.0" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow?style=flat-square" alt="MIT License" /></a>
</p>

---

**Opalus UI Compose** は、Opalus UI の Compose Multiplatform ツールキットです。Material Design 3 の開発体験と Apple Human Interface Guidelines（iOS 26/27）の Liquid Glass 光学表現を融合し、純粋な Kotlin Multiplatform と SkSL ハードウェアアクセラレーションにより、**47 以上のコンポーネント**、コルーチン駆動の非同期 Surface、減衰スプリング物理アニメーション、ネイティブハプティクスを **Android、iOS、Desktop、JS、WebAssembly (WasmJs)** へ提供します。

---

## 公式ドキュメント＆ライブデモ

公式ドキュメントの各コンポーネントページには **リアルタイムに操作できる Compose Multiplatform (WasmJs) デモ** が埋め込まれており、`Liquid`・`Frosted`・`Solid` の 3 段階の描画品質と背景をその場で比較できます。

- **公式ドキュメント**：https://opalusui.github.io/opalus-ui-compose/ja/
- **多言語ドキュメント**：[English](https://opalusui.github.io/opalus-ui-compose/) · [简体中文](https://opalusui.github.io/opalus-ui-compose/zh/) · [日本語](https://opalusui.github.io/opalus-ui-compose/ja/) · [한국어](https://opalusui.github.io/opalus-ui-compose/ko/)
- **インストールとセットアップ**：[インストールガイド](https://opalusui.github.io/opalus-ui-compose/ja/installation/)
- **コアシステムガイド**：
  - [Liquid Glass システム](https://opalusui.github.io/opalus-ui-compose/ja/guides/liquid-glass/) — `LiquidTheme`、`LiquidBackdropBox`、光学パイプライン、`LiquidGlassVariant`、`LiquidRenderQuality`、`LiquidGlassPrewarm`
  - [ネイティブハプティクスシステム](https://opalusui.github.io/opalus-ui-compose/ja/guides/haptics/) — `AppleNative` デフォルト、SwiftUI 風 `Modifier.liquidSensoryFeedback`、`ProvideLiquidHaptics`
  - [同心角丸＆スクロール端エフェクト](https://opalusui.github.io/opalus-ui-compose/ja/guides/layout-effects/) — `ConcentricRoundedShape` と `Modifier.liquidScrollEdgeEffect`
  - [非同期ダイアログ＆SurfaceHost](https://opalusui.github.io/opalus-ui-compose/ja/guides/surface-dialogs/) — `SurfaceHost`、`useSurface()`、コルーチンによるモーダル表示

---

## 主な特長

- **3D 光学 Liquid Glass**：リアルタイム SkSL 屈折、メニスカス拡大、45° 対角スペキュラベベル、色収差分散、`ClipOp.Difference` によるゴースト防止カットアウト。
- **流体メタボール融合**：SwiftUI の `GlassEffectContainer` に準拠した State & Modifier ドロップレット融合。順序非依存の C∞ SDF スムーズユニオンと空間クラスタリングを搭載。
- **3 段階の描画品質**：`Liquid`（フルシェーダー光学）、`Frosted`（軽量ブラー）、`Solid`（シェーダーなしフォールバック）をシームレスに切り替え可能。プロセスごとに 1 回実行される自動シェーダーウォームアップを内蔵。
- **標準搭載のネイティブハプティクス**：iOS UIKit Taptic Engine および権限不要の Android `View.performHapticFeedback`（デフォルト `AppleNative`）を内蔵し、SwiftUI 風の細かい上書き（`Weight`、`Flexibility`、`intensity`）とグローバルポリシーに対応。
- **コルーチン駆動の Surface システム（`opalus-ui-core`）**：アラート、確認ダイアログ、シート、ポップオーバー、メニュー、分離型ピッカーを `suspend` 関数（`surface.showLiquidAlert(...)`、`surface.showLiquidDatePicker(...)` など）で簡潔に表示でき、冗長な `mutableStateOf` 状態管理を排除します。
- **減衰スプリング物理**：速度トラッキング、伸縮モーフ、即時プレスハイライト、境界のラバーバンド挙動を備えています。

---

## 対応プラットフォーム

| プラットフォーム | Target | 状態 |
| :--- | :--- | :--- |
| **Android** | `androidTarget` (API 24+) | 対応済み |
| **iOS** | `iosArm64`, `iosSimulatorArm64` | 対応済み |
| **Desktop** | `jvm("desktop")` (Windows / macOS / Linux) | 対応済み |
| **Web (JS)** | `js(IR)` Browser | 対応済み |
| **Web (WasmJs)** | `wasmJs` Browser | 対応済み |

---

## コンポーネント一覧（47 コンポーネント）

| カテゴリ | コンポーネント | ドキュメント |
| :--- | :--- | :--- |
| **ボタンと操作** | `LiquidButton`, `LiquidIconButton`, `LiquidEditButton`, `LiquidPasteButton`, `LiquidLink`, `LiquidShareLink`, `LiquidControlGroup`, `LiquidMenu`, `LiquidContextMenu` | [概要](https://opalusui.github.io/opalus-ui-compose/ja/components/buttons-and-actions/) |
| **テキストと検索** | `LiquidTextField`, `LiquidSecureField`, `LiquidTextEditor`, `LiquidSearchBar` | [概要](https://opalusui.github.io/opalus-ui-compose/ja/components/text-and-search/) |
| **選択と入力** | `LiquidToggle`, `LiquidSlider`, `LiquidStepper`, `LiquidPicker`, `LiquidSegmentedControl`, `LiquidChip`, `LiquidDatePicker`, `LiquidColorPicker` | [概要](https://opalusui.github.io/opalus-ui-compose/ja/components/selection-and-input/) |
| **ナビゲーションとツールバー** | `LiquidTabBar`, `LiquidTabSearchOrb`, `LiquidNavigationSplitView`, `LiquidNavigationBar`, `LiquidFloatingToolbar` | [概要](https://opalusui.github.io/opalus-ui-compose/ja/components/navigation-and-toolbars/) |
| **リストとコンテナ** | `LiquidList`, `LiquidSwipeActionsRow`, `LiquidTable`, `LiquidDisclosureGroup`, `LiquidGroupBox`, `LiquidLabeledContent`, `LiquidContentUnavailableView` | [概要](https://opalusui.github.io/opalus-ui-compose/ja/components/lists-and-containers/) |
| **インジケータ** | `LiquidProgressView`, `LiquidGauge`, `LiquidBadge`, `LiquidPageControl`, `LiquidPullToRefreshIndicator` | [概要](https://opalusui.github.io/opalus-ui-compose/ja/components/indicators/) |
| **プレゼンテーション** | `LiquidAlert`, `LiquidConfirmationDialog`, `LiquidSheet`, `LiquidPopover`, `LiquidInspector`, `LiquidToast`, `LiquidTipView` | [概要](https://opalusui.github.io/opalus-ui-compose/ja/components/presentations/) |
| **ガラス効果** | `LiquidGlassSurface`, `LiquidMetaballContainer` | [概要](https://opalusui.github.io/opalus-ui-compose/ja/components/glass-effects/) |

---

## インストール

アーティファクトは **Maven Central**（`io.github.opalusui`）に公開されています。`opalus-ui-liquid` は `opalus-ui-core` を推移的に公開します。

### Version Catalog（`gradle/libs.versions.toml`）

```toml
[versions]
opalusUi = "0.4.3"

[libraries]
opalus-ui-core = { module = "io.github.opalusui:opalus-ui-core", version.ref = "opalusUi" }
opalus-ui-liquid = { module = "io.github.opalusui:opalus-ui-liquid", version.ref = "opalusUi" }
```

### モジュール `build.gradle.kts`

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

直接座標で指定する場合：

```kotlin
implementation("io.github.opalusui:opalus-ui-core:0.4.3")
implementation("io.github.opalusui:opalus-ui-liquid:0.4.3")
```

---

## クイックスタート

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
                                message = "Liquid Glass とコルーチン Surface で動作しています。",
                                actions = listOf(
                                    LiquidAlertAction("OK") {}
                                )
                            )
                        }
                    }
                ) {
                    Text("Liquid Alert を表示")
                }
            }
        }
    }
}
```

---

## プロジェクトモジュール

| モジュール | 説明 |
| :--- | :--- |
| `opalus-ui-core` | コルーチン駆動の `SurfaceHost`、`SurfaceController`、`useSurface()` およびモーダル／ダイアログ基盤。 |
| `opalus-ui-liquid` | iOS 26/27 Liquid Glass デザインシステム、47 以上のコンポーネント、SkSL 光学、メタボール融合、ネイティブハプティクス。 |
| `playground` | マルチプラットフォームのインタラクティブデモアプリ（Android、iOS、Desktop、Web）。 |
| `docs` | Compose WasmJs インタラクティブデモホストおよび API 抽出ツール。 |
| `docs-site` | Astro Starlight ベースの多言語公式ドキュメントサイト。 |

### ローカル実行

```bash
# Desktop Playground を起動
./gradlew :playground:run

# ライブラリのユニットテストを実行
./gradlew :opalus-ui-liquid:desktopTest
```

---

## ライセンス

このプロジェクトは [MIT License](LICENSE) の下で公開されています。
