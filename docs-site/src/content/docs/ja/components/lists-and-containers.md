---
title: "リストとコンテナ概要"
---

<!-- generated overview by generate-api.mjs -->

コンテナ・リストは SwiftUI の `List`・`Table`・`DisclosureGroup`・`GroupBox`・`LabeledContent`・`ContentUnavailableView` に準拠します。iOS 26 HIG に従いコンテンツ層は既定で不透明な `Solid` 面になります。

## コンポーネント一覧

コンポーネント | SwiftUI | 説明 | 用途
---|---|---|---
[LiquidList](../liquid-list/) | `List` | iOS 26 準拠のインセットグループリスト（既定 `Solid` 面）。 | 設定画面・フォーム・一覧
[LiquidSwipeActionsRow](../liquid-swipe-actions-row/) | <span class="opalus-tag opalus-tag-ext">拡張</span> | しきい値触覚付きの左右スワイプアクション行。 | 削除・アーカイブ・ピン留め
[LiquidTable](../liquid-table/) | `Table` | ソートと行選択を備えた複数列データテーブル。 | 一覧データ・比較表
[LiquidDisclosureGroup](../liquid-disclosure-group/) | `DisclosureGroup` | 回転シェブロン付きの開閉アコーディオン。 | 折りたたみ詳細・詳細設定
[LiquidGroupBox](../liquid-group-box/) | `GroupBox` | 任意タイトル付きの角丸グループカード。 | 関連項目や統計のグルーピング
[LiquidLabeledContent](../liquid-labeled-content/) | `LabeledContent` | ラベルと値を整列させるキー・バリュー行。 | インスペクタ属性・詳細情報
[LiquidContentUnavailableView](../liquid-content-unavailable-view/) | `ContentUnavailableView` | 空状態・検索結果なし・エラー表示用プレースホルダー。 | 空状態・オフライン画面

---

## 設定

半透明のガラス表現が必要な場合は `surfaceStyle = LiquidGlassDefaults.regular()` または `frosted()` を指定してください。

---

## 使用要件

- `LiquidListRow` 内のドラッグ操作（`LiquidToggle` 等）は親行のハイライトを誤発動させません。
- `AppleNative` では破壊的行が `Notification(Warning)`、通常行は無音です。
- スワイプ操作は `LiquidSwipeActionsRow` を使い、42% しきい値触覚が自動で鳴ります。
