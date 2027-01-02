---
title: "ボタンと操作概要"
---

<!-- generated overview by generate-api.mjs -->

アクションコンポーネントは SwiftUI のボタン・メニュー・コンテキストメニューに加え、`LiquidIconButton` 拡張を備え、iOS 26/27 の流体ガラス質感・弾性変形・ネイティブ `AppleNative` 触覚ルーティングを提供します。

## コンポーネント一覧

コンポーネント | SwiftUI | 説明 | 用途
---|---|---|---
[LiquidButton](../liquid-button/) | `Button` | 7 種のマテリアルとばね押下物理を備えた流体ガラスボタン。 | 主要・補助アクション
[LiquidIconButton](../liquid-icon-button/) | <span class="opalus-tag opalus-tag-ext">拡張</span> | ツールバーやナビバー向けの円形ガラスアイコンボタン。 | 戻る・追加・閉じるボタン
[LiquidEditButton](../liquid-edit-button/) | `EditButton` | 単一カプセルで色とラベルが滑らかに遷移する編集切替ボタン。 | リスト編集モード切替
[LiquidPasteButton](../liquid-paste-button/) | `PasteButton` | セマンティックな貼り付けアクションボタン。 | クリップボード貼り付け
[LiquidLink](../liquid-link/) | `Link` | 外部リンクアイコン付きのリンクボタン。 | URL や外部ドキュメントを開く
[LiquidShareLink](../liquid-share-link/) | `ShareLink` | iOS 共有アイコン付きの共有ボタン。 | 共有シートや書き出し
[LiquidControlGroup](../liquid-control-group/) | `ControlGroup` | 関連アクションを 1 つのガラスカプセルにまとめるグループ。 | コピー・共有等のまとめ
[LiquidMenu](../liquid-menu/) | `Menu` | ボタンから液状に展開し、セクションやサブメニューに対応するメニュー。 | アクション・並び替え選択
[LiquidContextMenu](../liquid-context-menu/) | `.contextMenu` | 長押し・右クリックで対象を持ち上げメニューを表示。 | カード・行のコンテキスト操作

---

## 設定

`opalus-ui-liquid` を追加し、`LiquidTheme` と `LiquidBackdropBox` で画面をラップしてライブ背景をサンプリングします。マテリアル定義は [LiquidGlassSurface](../liquid-glass-surface/) を参照してください。

---

## 使用要件

- ボタンとコントロールグループは標準の `Row`・`Column`・`Box` に直接配置できます。
- 既定の `AppleNative` 触覚では通常ボタンは無音、`Destructive`・`LiquidMenu` トリガー・`LiquidContextMenu` 長押しでネイティブ触覚が発動します。
- 命令型 `SurfaceController.showLiquidPopover` を使う場合はルートに `SurfaceHost` が必要です。
