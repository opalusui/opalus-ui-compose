---
title: "ナビゲーションとツールバー概要"
---

<!-- generated overview by generate-api.mjs -->

ナビゲーションコンポーネント（`LiquidNavigationBar`・`LiquidTabSearchOrb` 拡張を含む）は iOS 26/27 のフローティングタブバー・分割表示・サイドバー・下部ツールバーを、三重背景レンズ拡大とゴースト防止カットアウトで再現します。

## コンポーネント一覧

コンポーネント | SwiftUI | 説明 | 用途
---|---|---|---
[LiquidTabBar](../liquid-tab-bar/) | `TabView` | 三重背景レンズ拡大を備えた流体ガラスタブバー。 | アプリ主要タブ切り替え
[LiquidTabSearchOrb](../liquid-tab-search-orb/) | <span class="opalus-tag opalus-tag-ext">拡張</span> | 円形オーブから検索バーとキャンセル球へ展開する部品。 | タブバー横の独立検索オーブ
[LiquidNavigationSplitView](../liquid-navigation-split-view/) | `NavigationSplitView` | タブレット・デスクトップ向け 2 カラム分割ビュー。 | マスター・ディテール画面
[LiquidNavigationBar](../liquid-navigation-bar/) | <span class="opalus-tag opalus-tag-ext">拡張</span> | インライン・ラージタイトル対応のフローティングナビバー。 | 画面ヘッダー・戻る操作
[LiquidFloatingToolbar](../liquid-floating-toolbar/) | `.toolbar` | バッジ・強調アクション付き下部フローティングツールバー。 | ボトム操作バー

---

## 設定

`LiquidBackdropBox` でスクロール可能な背景を渡すと、`LiquidTabBar` やツールバーが背後のコンテンツを屈折します。詳細は [リキッドガラスシステム](../../guides/liquid-glass/) と [ネイティブ触覚システム](../../guides/haptics/) を参照してください。

---

## 使用要件

- `LiquidTabBar` は液滴の拡大・オーバードラッグ用に周囲へ余白を確保します。
- タブ横断で `TabBarCross`（`Selection`）、指を離すと `TabBarCommit`（`Light`）の触覚が鳴ります。
- `LiquidNavigationSplitView` は画面幅に応じてスマホ・タブレット/デスクトップを切り替えます。
