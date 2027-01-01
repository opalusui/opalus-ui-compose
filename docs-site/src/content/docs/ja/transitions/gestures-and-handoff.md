---
title: "インタラクティブジェスチャーとハンドオフ"
description: "opalusSwipeBack・excludeSwipeBack・OpalusBackGestureEvent 拒否・opalusTransitionHandoff・rememberOpalusMovableLayer の完全ガイド。"
---

## 1. 戻るジェスチャー・除外エリア・拒否 (Veto)

下のデモで 3 つの機能を体験できます：右スワイプで `OpalusBackGestureEvent` を確認、`excludeSwipeBack()` 内のスライダー操作、および `WillCommit` でのキャンセルリバウンド。

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionGestures&amp;lang=ja" title="Interactive Gestures & Veto Demo" loading="lazy"></iframe></div>

### `Modifier.opalusSwipeBack` Parameters (`opalus-ui-core` · `io.github.opalusui.opalus.ui.navigation`)

引数 | 型 | 既定値 | 説明
---|---|---|---
`enabled` | `Boolean` | `true` | スワイプ戻りの有効化。
`direction` | `SwipeDirection?` | `null` | 遷移既定の方向を上書き。
`edgeOnly` | `Boolean` | `false` | `edgeWidth` 内の端からのみ開始。
`edgeWidth` | `Dp` | `20.dp` | エッジ領域の幅。
`threshold` | `Float?` | `null` | 確定進捗の閾値。
`flingVelocity` | `Float` | `450f` | 閾値未満でも確定するフリック速度 (dp/s)。
`cancelVelocity` | `Float` | `150f` | 閾値超えでもキャンセルする逆方向速度 (dp/s)。
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | 既定の開始領域。
`acceptStart` | `(Offset, IntSize, PointerType) -> Boolean` | `{ _, _, _ -> true }` | 開始座標・サイズ・ポインタ種別でのカスタム判定。
`shouldCommit` | `((SwipeRelease) -> Boolean)?` | `null` | リリース時のカスタム確定判定。
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | ジェスチャーイベント通知。

## 2. トランジションハンドオフ (`opalusTransitionHandoff`)

ハンドオフを使うと、動画プレーヤー等の全画面ルートをドラッグして速度継承の 3 次エルミート曲線で PiP ミニプレーヤーへシームレスに引き渡せます。`rememberOpalusMovableLayer` を併用すれば動画再生状態も途切れません。

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionHandoff&amp;lang=ja" title="Transition Handoff PiP Demo" loading="lazy"></iframe></div>

### `Modifier.opalusTransitionHandoff` & `HandoffFlight` API

シンボル / 引数 | 型 | 既定値 | 説明
---|---|---|---
`claim` | `(HandoffDrag) -> Boolean` | Required | ハンドオフでドラッグを引き受けるか判定。
`drag` | `(HandoffDrag) -> HandoffPose` | `{ HandoffPose(it.displacement) }` | ドラッグ中の `HandoffPose` を計算。
`release` | `(HandoffDrag) -> HandoffTarget?` | Required | 着地先 `HandoffTarget` を返すか、`null` で元の位置へ復帰。
`handoffFrame` / `animateHandoff` | Pure / `suspend fun` | `durationMillis = 300` | 初速を保持し終速 0 で着地する 3 次エルミート曲線。
`rememberOpalusMovableLayer` | `<K : Any> (initial: K, content) -> OpalusMovableLayer<K>` | — | `movableContentOf` で全画面と PiP 間の生きたサブツリー移動を実現。
