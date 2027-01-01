---
title: "iOS トランジション"
description: "Ios.Push・Ios.PushLeadingEdge・Ios.Zoom・Ios.FullScreenCover の実機デモと完全パラメータ一覧。"
---

`OpalusPageTransitions.Ios` の 4 種プリセットは UIKit / SwiftUI の物理カーブ・スクリム・角丸・ジェスチャー挙動をマルチプラットフォームで忠実に再現します。

## 1. `OpalusPageTransitions.Ios.Push`

- **物理仕様**: `Effect.IosPush`, `400ms` exponential decay (`OpalusMotionCurves.IosPush`, `τ = 61ms`), `parallax = 0.30f`, `cornerRadius = 28.dp`, `backgroundAlpha = 0.10f`, `shadowElevation = 24.dp`, `BackGestureRegion.Anywhere`, `GestureReference.MovingLayer`.
- **用途**: 標準的な階層プッシュ遷移（どこからでも右スワイプ対応）。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosPush&amp;lang=ja" title="OpalusPageTransitions.Ios.Push" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.Ios.PushLeadingEdge`

- **物理仕様**: `Ios.Push` と同一モーションで、開始領域を画面端（`LeadingEdge`）に限定。
- **用途**: 横スクロールカルーセルや地図を含む画面。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosPushLeadingEdge&amp;lang=ja" title="OpalusPageTransitions.Ios.PushLeadingEdge" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.Ios.Zoom`

- **物理仕様**: `Effect.IosZoom`, `360ms` critically-damped flight spring (`k=361, ζ=1.0`), `28.dp` corner morph, `15%` dim scrim, `0.914x` covered page recession, **2D free-pan + edge swipe + two-finger pinch dismiss**, **top-of-scroll seamless handoff**, and **mid-flight re-grab**.
- **ソース要素変形**: 元カードに `opalusMatchedTransitionSource` を付け、`sourceId` を渡すことで滑らかなズーム展開・格納を実現します。`LocalOpalusZoomDestination.current?.sourceId` で戻り先を動的に変更できます。

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionIosZoom&amp;lang=ja" title="OpalusPageTransitions.Ios.Zoom" loading="lazy"></iframe></div>

```kotlin
// 1. Source card on the list/grid page
Card(
    modifier = Modifier
        .opalusMatchedTransitionSource(
            id = "album-${album.id}",
            cornerRadius = 16.dp,
            containerColor = album.accentColor,
        )
        .opalusTransitionClickable { onOpen(album) }
) { AlbumCover(album) }

// 2. Destination page with hero artwork alignment
Image(
    painter = albumPainter,
    contentDescription = null,
    modifier = Modifier
        .fillMaxWidth()
        .height(260.dp)
        .opalusZoomAlignmentTarget(),
)
```

## 4. `OpalusPageTransitions.Ios.FullScreenCover`

- **物理仕様**: `Effect.Slide`, `SwipeDirection.Down`, `420ms` `OpalusMotionSprings.Standard`, `backgroundAlpha = 0.18f`, `foregroundAlpha = 0f` (opaque slide-up cover without fading foreground).
- **用途**: iOS 風フルスクリーンモーダルやログイン画面。

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosFullScreenCover&amp;lang=ja" title="OpalusPageTransitions.Ios.FullScreenCover" loading="lazy"></iframe></div>

## `OpalusPageTransition`・Zoom 物理パラメータ一覧

### `OpalusPageTransition` (`opalus-ui-core` · `io.github.opalusui.opalus.ui.animation`)

引数 | 型 | 既定値 | 説明
---|---|---|---
`effect` | `OpalusPageTransition.Effect` | `Effect.Slide` | レンダリングエフェクト種別。
`direction` | `SwipeDirection` | `SwipeDirection.End` | スライド・ジェスチャー方向。
`durationMillis` | `Int` | `350` | 基準アニメーション時間 (ms)。
`exitDurationMillis` | `Int?` | `null` | 退場専用の任意時間。
`enterEasing` / `exitEasing` | `Easing` | `FastOutSlowInEasing` | イージングカーブ。
`parallax` | `Float` | `0.28f` | 背面ページのパララックス移動比率。
`backgroundScale` | `Float` | `1f` | 被覆時における背面ページの縮小率。
`foregroundScale` | `Float` | `1f` | 前面ページの開始スケール。
`backgroundAlpha` / `darkBackgroundAlpha` | `Float` / `Float?` | `0.15f` / `null` | ライト・ダーク時の背面スクリム不透明度。
`foregroundAlpha` | `Float` | `0f` | 前面ページの開始不透明度。
`cornerRadius` / `backgroundCornerRadius` | `Dp` | `0.dp` | 遷移中の前面・背面角丸半径。
`blurRadius` / `backgroundBlurRadius` | `Dp` | `0.dp` | 前面・背面の最大ぼかし半径。
`shadowElevation` | `Dp` | `0.dp` | スライド前面レイヤーの影の深さ。
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | ジェスチャー開始領域。
`useSpring` / `springBounce` | `Boolean` / `Float` | `false` / `0f` | スプリング物理とバウンス設定。
`zoomOptions` | `OpalusZoomTransitionOptions` | Default | Zoom 固有オプション。
`zoomPhysics` | `OpalusZoomDismissPhysics` | Default | Zoom 閉じる物理パラメータ。
`scaleCoveredPage` | `Boolean` | `true` | 背面ページ縮小の許可フラグ。
