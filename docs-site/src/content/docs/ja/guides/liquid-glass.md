---
title: リキッドガラスシステム
description: 光学パイプライン、LiquidTheme、マテリアル変種、3 段階画質、メタボール融合、自動シェーダー事前準備。
---

リキッドガラスシステムは `opalus-ui-liquid` のすべての光学サーフェス・ボタン・ナビゲーション・ポップオーバー・液滴アニメーションを支えます。ライブ背景サンプリング、GPU SDF 屈折、色収差分散、臨界減衰ばね物理、ゼロ占有の自動事前準備を統合しています。

## 光学レンダリングパイプライン

1. **ライブ背景キャプチャ（`LiquidBackdropBox` / `Modifier.layerBackdrop`）**: 背景やスクロールコンテンツを共有 `Backdrop` レイヤーに記録し、`LocalLiquidBackdrop` 経由で子孫へ暗黙的に配布します。
2. **3D 凸レンズ屈折**: `refractionHeight`・`refractionAmount`・`depthEffect` に基づく SDF レンズ屈折に、色収差分散・45° 斜めスペキュラハイライト・上部メニスカス光沢を重ねます。
3. **ゴースト防止カットアウト（`ClipOp.Difference`）**: [LiquidTabBar](../components/liquid-tab-bar/) などでは非アクティブ文字を差分クリップし、アクティブ液滴レンズでオフスクリーン層を拡大して重なりを完全に排除します。
4. **メタボール液滴融合**: [LiquidMetaballContainer](../components/liquid-metaball-container/)・`Modifier.liquidMetaballHost`・`Modifier.liquidMetaball` が順序非依存 C∞ SDF スムーズ合成、膨張防止法線ゲート、Union-Find クラスタリング（`spacing`・`unionId`）を行います。

<div class="compose-demo" style="height: 300px"><iframe src="../../../compose/index.html?id=LiquidBackdropBox&amp;lang=ja" title="LiquidBackdropBox" loading="lazy"></iframe></div>

## `LiquidTheme` ルート環境

アプリのルートで `LiquidTheme` を適用すると、カラートークン・アクセシビリティ・コントロールサイズ・フォント・画質・事前準備・ネイティブ触覚を一括配布できます。

引数 | 型 | 既定値 | 説明
---|---|---|---
`isDark` | `Boolean` | `isSystemInDarkTheme()` | ライト / ダークの iOS 26/27 光学パレットを切り替えます。
`colorScheme` | `LiquidColorScheme` | `light()` / `dark()` | `accent`・`destructive`・`success`・`glassSurface`・`glassSolidFallback` などの意味トークン。
`accessibility` | `LiquidAccessibility` | `LiquidAccessibility()` | `reduceTransparency`（不透明フォールバック）と `increaseContrast`（高コントラスト枠）を制御。
`controlSize` | `LiquidControlSize` | `Regular` | SwiftUI `.controlSize(_:)` 準拠の `Mini`〜`ExtraLarge`。
`fontFamily` | `FontFamily?` | `null` | 既定は同梱のオープンソース **Inter v4.1**（SIL OFL 1.1、`rememberLiquidAppleFontFamily()`）。
`glassOpticsOverride` | `LiquidGlassOptics?` | `null` | サブツリー全体の光学パラメータを上書きします。
`onSensoryFeedback` | `(LiquidSensoryFeedback) -> Unit` | `{}` | ネイティブ触覚エンジンと併用される従来コールバック。
`backdrop` | `Backdrop?` | `null` | 共有 `Backdrop`（通常は `LiquidBackdropBox` が自動供給）。
`renderQuality` | `LiquidRenderQuality` | 継承（`Liquid`） | `Liquid` / `Frosted` / `Solid` の画質段階を選択。
`prewarmShaders` | `Boolean` | `true` | プロセスごとに 1 回、ゼロ占有の 3 段階 `LiquidGlassPrewarm` を自動実行。
`hapticsPolicy` | `LiquidHapticsPolicy` | `AppleNative` | ネイティブ触覚ポリシー。詳細は [ネイティブ触覚システム](../haptics/)。

```kotlin
LiquidTheme(
    isDark = isSystemInDarkTheme(),
    colorScheme = LiquidColorSchemeDefaults.dark(accent = Color(0xFF0A84FF)),
    accessibility = LiquidAccessibility(reduceTransparency = false, increaseContrast = false),
    controlSize = LiquidControlSize.Regular,
    renderQuality = LiquidRenderQuality.Liquid,
    prewarmShaders = true,
    hapticsPolicy = LiquidHapticsPolicy.AppleNative
) {
    LiquidBackdropBox(
        modifier = Modifier.fillMaxSize(),
        background = { MyWallpaper() }
    ) {
        AppContent()
    }
}
```

## マテリアル変種と光学パラメータ

変種 | ファクトリプリセット | 用途
---|---|---
`Regular` | `LiquidGlassDefaults.regular()` | コントロール・フローティングバー・メニュー向けの標準半透明ガラス。
`Clear` | `LiquidGlassDefaults.clear(dimmingScrim)` | 写真・動画上の高透過ガラス。任意の `dimmingScrim` で視認性を確保。
`Solid` | `LiquidGlassDefaults.solid()` | 100% 不透明のコンテンツ層表面（iOS 26 HIG に準拠したリスト/フォーム既定）。
`Identity` | `LiquidGlassDefaults.identity()` | 条件付き無効化用の透過パススルー。

ほかにも `prominent(accentColor)` や `frosted()` を提供します。`reduceTransparency = true` 時は `solidFallbackColor`（または `colorScheme.glassSolidFallback`）へ自動切替されます。

## 3 段階画質（`LiquidRenderQuality`）

画質モードは**光学コストのみ**を調整し、ジェスチャー・ばね物理・レイアウトは全モードで共通です。

モード | `usesBackdrop` | 光学動作
---|---|---
`Liquid` *（旧 `Ultra`）* | `true` | 完全な屈折・色収差・内影・ハイライト・メタボール融合。
`Frosted` | `true` | 半解像度ブラー（`8.dp..12.dp`）。屈折・色収差・融合を無効化し柔らかなすりガラス膜を表示。
`Solid` | `false` | 100% 不透明塗り。背景サンプリングとガラス影なし。

```kotlin
ProvideLiquidRenderQuality(LiquidRenderQuality.Frosted) {
    SettingsCard()
}
```

<div class="compose-demo" style="height: 280px"><iframe src="../../../compose/index.html?id=ProvideLiquidRenderQuality&amp;lang=ja" title="ProvideLiquidRenderQuality" loading="lazy"></iframe></div>

## 自動シェーダー事前準備（`LiquidGlassPrewarm`）

`LiquidTheme(prewarmShaders = true)` はプロセスごとに 1 回 `LiquidGlassPrewarm` を自動実行します：

- **レイアウト占有ゼロ**: 外側 `0×0`・内側 `64dp × 48dp`（alpha `0.01f` / `0.95f`）で画面を乱さず GPU パイプラインを事前コンパイル。
- **3 段階スタガー実行**: （1）`Solid` パス/クリップ/影/文字、（2）`Regular` / `Popover` ブラー・色収差、（3）`CurvedCapsule` / `InnerShadow` + `LiquidMetaballShader`。
- **自動アンマウント**: 完了後に自動でツリーから外れます。

<div class="compose-demo" style="height: 280px"><iframe src="../../../compose/index.html?id=LiquidGlassPrewarm&amp;lang=ja" title="LiquidGlassPrewarm" loading="lazy"></iframe></div>

### 注意点

- **再帰サンプリング禁止**: ガラス面自身を自身の `Modifier.layerBackdrop(backdrop)` 内に含めないでください。
- **コンテンツ層には `Solid`**: スクロールリストや高密度カードは `Solid` を維持し、ナビゲーションやフローティング要素に `Regular` / `Clear` を使います。
- **影の連続補間**: `LiquidPopover` と `LiquidMenu` は `CompositingStrategy.ModulateAlpha` により角のある影切れを防ぎます。

> **最新実装ノート**: `LiquidGlassPrewarm` は `alpha = 1f` のまま `(-width + 1, -height + 1)`（1×1px 視口コーナー）に配置され、色収差・非色収差レンズ、`Frosted`、Canvas ラジアルグラデーションの 4 パイプラインを不可視状態で事前コンパイルします。
