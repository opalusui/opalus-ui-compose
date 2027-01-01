---
title: Opalus UI Compose
description: Material You デザインシステムと iOS 26/27 流体ガラスを融合した Compose Multiplatform UI ライブラリ。
---

Opalus UI Compose は Material Design 3 の操作性と Apple HIG の流体ガラス光学美を融合します。JNI オーバーヘッドゼロ、純粋な Kotlin Multiplatform コンパイル、SkSL シェーダーによるハードウェア加速を備え、各デモでは実際の Compose コンポーネントが WebAssembly 上で動作します。

**リキッド（Liquid）**・**すりガラス（Frosted）**・**単色（Solid）** を切り替え、色見本で 5 種類の背景を比較できます。

<div class="compose-demo" style="height: 260px"><iframe src="../compose/index.html?id=button&amp;lang=ja" title="LiquidButton" loading="lazy"></iframe></div>

```kotlin
var count by remember { mutableIntStateOf(0) }
LiquidButton(onClick = { count++ }) {
    Text("$count 回押しました")
}
```

## モジュール概要

モジュール | タグ | 説明
---|---|---
`opalus-ui-liquid` | `iOS 27 HIG` | 流体ガラスコントロール一式、トリプル背景サンプリング＆ 3D 凸レンズ拡大を備えたタブバー、`ClipOp.Difference` ゴースト防止、3 段階画質、自動事前準備、`AppleNative` 触覚エンジン。
**Liquid Metaball Group** | `iOS 27` | SwiftUI `GlassEffectContainer` 準拠の液滴融合システム。順序非依存 C∞ SDF スムーズ合成、膨張防止法線ゲート、Union-Find クラスタリングに対応。
`opalus-ui-core` | `Async Surface` | コルーチン駆動のモーダルダイアログ基盤（`SurfaceHost` / `useSurface()`）。状態リフトや `remember { mutableStateOf }` をなくし、suspend 関数から直接呼び出せます。

## コアアーキテクチャの柱

### 01 · ゴーストゼロ
反転ジオメトリ差分カットアウト（`ClipOp.Difference`）により、透過液滴がラベル上を通過する際の重なりや灰縁を完全に排除します。

### 02 · 3D 光学レンズ
スクロール背景上でリアルタイムの物理屈折、メニスカス拡大、45° 斜めスペキュラハイライト、色収差分散を描画します。

### 03 · 減衰物理モーション
高精度な速度トラッキングと臨界減衰ばねにより、自然な伸縮・圧縮・境界オーバーハングの反発を表現します。

### 04 · ネイティブ触覚と 3 段階画質
iOS UIKit Taptic Engine と権限不要の Android `View.performHapticFeedback`（既定 `AppleNative`）、`Liquid` / `Frosted` / `Solid` 画質、自動シェーダー事前準備を内蔵します。

## クイックナビゲーション

- [インストールと Gradle 設定](./installation/) — Kotlin `2.5.0`・Compose Multiplatform `1.13.0`・5 プラットフォーム対応表。
- [リキッドガラスシステム](./guides/liquid-glass/) — `LiquidTheme`・`LiquidBackdropBox`・光学パイプライン・`LiquidGlassVariant`・`LiquidRenderQuality`・`LiquidGlassPrewarm`。
- [ネイティブ触覚システム](./guides/haptics/) — SwiftUI 17+ `Weight` / `Flexibility` / `intensity`、全 30 種の `LiquidHapticSource`、および `Modifier.liquidSensoryFeedback`。
- [同心角丸とスクロール端効果](./guides/layout-effects/) — `ConcentricRoundedShape` と `Modifier.liquidScrollEdgeEffect`。
- [非同期ダイアログと SurfaceHost](./guides/surface-dialogs/) — `SurfaceHost`・`useSurface()`・`controller.dialogs`・M3 スロットコンポーネント。
- [コンポーネント一覧](./components/buttons-and-actions/) — 8 カテゴリ・全 47 コンポーネントを閲覧。

- **[トランジション・アニメーション](transitions/overview/)**：17 種の iOS / Material 3 / 深度 / ぼかし遷移、カスタム `opalusTransition {}` DSL、インタラクティブジェスチャー、Navigation 3 ブリッジ（`OpalusNavDisplay`）。
