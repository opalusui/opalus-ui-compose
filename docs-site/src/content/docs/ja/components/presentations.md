---
title: "プレゼンテーション概要"
---

<!-- generated overview by generate-api.mjs -->

プレゼンテーションは SwiftUI の `.alert`・`.confirmationDialog`・`.sheet`・`.popover`・`.inspector` と、`LiquidToast`・`LiquidTipView` 拡張を備え、宣言的 API とコルーチン駆動の `SurfaceController.showLiquid*` を両立します。

## コンポーネント一覧

コンポーネント | SwiftUI | 説明 | 用途
---|---|---|---
[LiquidAlert](../liquid-alert/) | `.alert` | 宣言的・コルーチン Surface API 両対応のアラート。 | 確認・重要な警告
[LiquidConfirmationDialog](../liquid-confirmation-dialog/) | `.confirmationDialog` | 分離されたキャンセルカプセル付きアクションシート。 | 破壊的操作の確認・選択肢
[LiquidSheet](../liquid-sheet/) | `.sheet` | 3 段階デテント・スワイプ閉じ対応のモーダルシート。 | 編集シート・フィルター・詳細
[LiquidPopover](../liquid-popover/) | `.popover` | 滑らかな影遷移と Surface API を備えた流体ポップオーバー。 | アンカー付き詳細・入れ子メニュー
[LiquidInspector](../liquid-inspector/) | `.inspector` | デスクトップ・タブレット向け右側インスペクタパネル。 | プロパティ編集・設定サイドパネル
[LiquidToast](../liquid-toast/) | <span class="opalus-tag opalus-tag-ext">拡張</span> | セマンティック触覚付きのフローティングトースト。 | 保存完了・警告・エラー通知
[LiquidTipView](../liquid-tip-view/) | <span class="opalus-tag opalus-tag-ext">拡張</span> | `visible` 開閉アニメーション対応の TipKit 風ガイドカード。 | 機能紹介・操作ヒント

---

## 設定

アプリのルートを `SurfaceHost` で囲むと `useSurface().showLiquidPopover` や `showLiquidAlert` 等の suspend API を利用できます。詳細は [非同期ダイアログと SurfaceHost](../../guides/surface-dialogs/) を参照してください。

---

## 使用要件

- `LiquidPopover` と `LiquidMenu` は `LiquidSurfaceMorph` と `ModulateAlpha` により、角のある影切れなく滑らかに影が変化します。
- `LiquidToast` は表示時に `tone` に応じて `Success` / `Warning` / `Error` の通知触覚を自動発動します。
- `LiquidTipView` は `visible: Boolean = true` で iOS TipKit 風の開閉アニメーションを行います。
