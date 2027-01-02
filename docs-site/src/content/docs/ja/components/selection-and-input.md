---
title: "選択と入力概要"
---

<!-- generated overview by generate-api.mjs -->

選択・連続入力コンポーネント（`LiquidSegmentedControl`・`LiquidChip` 拡張を含む）は 4 サブステップばね慣性と光学レンズつまみを備え、状態切り替え・目盛り・端衝突で `AppleNative` の Taptic 触覚を自動発動します。

## コンポーネント一覧

コンポーネント | SwiftUI | 説明 | 用途
---|---|---|---
[LiquidToggle](../liquid-toggle/) | `Toggle` | 屈折ドラッグレンズ付き iOS 26/27 ワイドカプセルスイッチ。 | オン/オフ設定切り替え
[LiquidSlider](../liquid-slider/) | `Slider` | 目盛りと端衝突触覚を備えた流体スライダー。 | 音量・明るさ・シーク調整
[LiquidStepper](../liquid-stepper/) | `Stepper` | ループ・長押し連打対応のガラスステッパー。 | 数量・タイマー・数値調整
[LiquidPicker](../liquid-picker/) | `Picker` | メニュー・セグメント・ホイール形式のピッカー。 | リストから単一項目を選択
[LiquidSegmentedControl](../liquid-segmented-control/) | <span class="opalus-tag opalus-tag-ext">拡張</span> | `LiquidTabBar` 基盤のドラッグ対応セグメントコントロール。 | 表示切替・期間選択
[LiquidChip](../liquid-chip/) | <span class="opalus-tag opalus-tag-ext">拡張</span> | 選択強調と弾性押下を備えたガラスフィルターチップ。 | フィルター・タグ選択
[LiquidDatePicker](../liquid-date-picker/) | `DatePicker` | コンパクト・固定高さカレンダー・ホイール日付ピッカー。 | 日付と時刻の選択
[LiquidColorPicker](../liquid-color-picker/) | `ColorPicker` | グリッド・スペクトラム・スライダー対応のカラーピッカー。 | テーマ色・描画色選択

---

## 設定

`LiquidTheme`（既定 `hapticsPolicy = LiquidHapticsPolicy.AppleNative`）と `LiquidBackdropBox` で囲んでください。個別調整は `withOverrides(...)` や `Modifier.liquidSensoryFeedback(...)` で行えます。

---

## 使用要件

- `LiquidToggle` と `LiquidSlider` は押下時に `prepare()` を呼び出し、iOS Taptic 遅延を抑えます。
- `LiquidDatePicker`（`Graphical`）は最大幅 `340.dp`・固定 6 週グリッドで月切り替え時の高さ変化を防ぎます。
- `LiquidColorPicker` は宣言的ポップオーバーと `SurfaceController.showLiquidPopover` の両方に対応します。
