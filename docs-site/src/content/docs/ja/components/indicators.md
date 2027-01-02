---
title: "インジケータ概要"
---

<!-- generated overview by generate-api.mjs -->

インジケータ・ゲージと拡張コンポーネント（`LiquidBadge`・`LiquidPageControl`・`LiquidPullToRefreshIndicator`）は、滑らかなスプリング補間・マルチストップグラデーション・任意のガラス台座を備えます。

## コンポーネント一覧

コンポーネント | SwiftUI | 説明 | 用途
---|---|---|---
[LiquidProgressView](../liquid-progress-view/) | `ProgressView` | 確定・不確定モード対応のリニア・サーキュラー進捗。 | ダウンロード・読み込み表示
[LiquidGauge](../liquid-gauge/) | `Gauge` | リニア・270°・360° グラデーション対応ゲージ。 | CPU・バッテリー・指標表示
[LiquidBadge](../liquid-badge/) | <span class="opalus-tag opalus-tag-ext">拡張</span> | 明度自動適応テキストを備えたドット・数値・ラベルバッジ。 | 未読数・状態ドット
[LiquidPageControl](../liquid-page-control/) | <span class="opalus-tag opalus-tag-ext">拡張</span> | アニメーション付きドットを備えたページインジケータ。 | オンボーディング・カルーセル
[LiquidPullToRefreshIndicator](../liquid-pull-to-refresh-indicator/) | <span class="opalus-tag opalus-tag-ext">拡張</span> | 弾性変形としきい値触覚を備えたプル更新インジケータ。 | リスト更新フィードバック

---

## 設定

写真やリスト上に浮かせる場合は `inGlassPlatter = true` を有効にして視認性を確保してください。

---

## 使用要件

- `LiquidProgressView` に `progress = null` を渡すと不確定ループアニメーションになります。
- `LiquidGauge` はスプリングのオーバーシュートをクランプし `0%..100%` 内に収めます。
- `LiquidPullToRefreshIndicator` は `pullProgress >= 1f` 到達時に 1 回だけ軽い触覚を鳴らします。
