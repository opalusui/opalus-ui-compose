---
title: "ガラス効果概要"
---

<!-- generated overview by generate-api.mjs -->

ライブラリ全体を支える光学プリミティブ：`LiquidGlassSurface`（`.glassEffect`）と `LiquidMetaballContainer`（`GlassEffectContainer`）。GPU SDF 融合シェーダー・3 段階画質・自動事前準備を内蔵します。

## コンポーネント一覧

コンポーネント | SwiftUI | 説明 | 用途
---|---|---|---
[LiquidGlassSurface](../liquid-glass-surface/) | `.glassEffect` | 3 段階画質・自動事前準備を備えた `.glassEffect` 基盤。 | カスタムガラスカード・UI 面
[LiquidMetaballContainer](../liquid-metaball-container/) | `GlassEffectContainer` | `GlassEffectContainer` 準拠の GPU SDF 融合コンテナ。 | ボタン・オーブの液状融合

---

## 設定

`LiquidTheme` で画質（`Liquid` / `Frosted` / `Solid`）、シェーダー自動事前準備（`prewarmShaders = true`）、ネイティブ触覚（`hapticsPolicy = LiquidHapticsPolicy.AppleNative`）を一括設定できます。詳細は [リキッドガラスシステム](../../guides/liquid-glass/) と [レイアウト・スクロール効果](../../guides/layout-effects/) を参照してください。

---

## 使用要件

- `LiquidRenderQuality.Liquid`（旧 `Ultra`）は完全な屈折・色収差・メタボール融合を有効にします。
- `LiquidTheme` は `0×0` レイアウト占用の `LiquidGlassPrewarm` を自動実行し、プロセスごとに 1 回だけ事前準備後にアンマウントします。
- ガラス面自身をサンプリング対象の `layerBackdrop` に含めないでください。
