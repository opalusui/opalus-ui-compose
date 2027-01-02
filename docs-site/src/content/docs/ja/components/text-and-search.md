---
title: "テキストと検索概要"
---

<!-- generated overview by generate-api.mjs -->

テキスト入力・検索コンポーネントは SwiftUI の `TextField`・`SecureField`・`TextEditor`・`.searchable` に準拠し、Compose 1.13 の状態ベース入力と双方向メタボール検索アニメーションを備えます。

## コンポーネント一覧

コンポーネント | SwiftUI | 説明 | 用途
---|---|---|---
[LiquidTextField](../liquid-text-field/) | `TextField` | 屈折ガラスの単行・複数行テキスト入力欄（Compose 1.13 準拠）。 | フォーム・メール・設定入力
[LiquidSecureField](../liquid-secure-field/) | `SecureField` | `BasicSecureTextField` ベースのパスワード入力欄。 | パスワード・トークン入力
[LiquidTextEditor](../liquid-text-editor/) | `TextEditor` | 文字数カウンター付きの複数行ガラスエディタ。 | メモ・プロフィール・コメント
[LiquidSearchBar](../liquid-search-bar/) | `.searchable` | 双方向メタボール分離・トークン・スコープ対応の検索バー。 | リスト検索と絞り込み

---

## 設定

`LiquidBackdropBox` で共有背景を提供すると、フローティング入力欄や検索候補の屈折が有効になります。`LiquidTheme(renderQuality = ...)` で `Liquid` / `Frosted` / `Solid` を切り替え可能です。

---

## 使用要件

- `LiquidTextField` は非推奨の `VisualTransformation` に代わり `OutputTransformation?` を使用します。
- `LiquidSecureField` は `BasicSecureTextField` ベースで、表示/非表示の切り替えを内蔵します。
- `LiquidSearchBar` でスコープバーや候補を使う場合は下部に余白を確保してください。
