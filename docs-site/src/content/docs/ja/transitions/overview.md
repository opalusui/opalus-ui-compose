---
title: "トランジション・アニメーション概要"
description: "Opalus UI Compose の 17 種類の組み込み遷移、カスタム DSL、インタラクティブジェスチャー、ソース変形、Navigation 3 ブリッジの全体像。"
---

Opalus UI Compose は、ルーター非依存の GPU アクセラレーション画面遷移エンジンを `opalus-ui-core` に内蔵し、公式 Jetpack Navigation 3 ブリッジ（`opalus-ui-adapter-nav3`）と連携します。すべての遷移は Compose の `graphicsLayer` 上でフレーム毎の再コンポーズなしに動作し、アニメーション途中の割り込みジェスチャーと iOS / Material 3 物理モデルを忠実に再現します。

## 全 17 種トランジション実機デモ

下のプレビューで全 17 種の `OpalusPageTransitions` を切り替えられます。**3×** スローモーションで物理カーブや角丸変形を確認し、画面内をドラッグして戻るジェスチャーを体験できます。

<div class="compose-demo" style="height: 540px"><iframe src="../../../compose/index.html?id=transitionOverview&amp;lang=ja" title="All 17 Opalus Page Transitions" loading="lazy"></iframe></div>

## システム3層アーキテクチャ概要

<div class="opalus-diagram">
<svg viewBox="0 0 760 404" role="img" aria-label="Opalus トランジションシステムおよび Nav3 ブリッジ構成図" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="12" y="12" width="736" height="92" rx="12" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="26" y="34" font-size="12" font-weight="700" fill="var(--sl-color-accent-high)">レイヤー 1 · ルーター & Nav3 ブリッジ (opalus-ui-adapter-nav3)</text>
  <rect x="26" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNavDisplay</text>
  <text x="138" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">NavEntry バックスタック・メタデータ変換</text>

  <rect x="268" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNav3Metadata</text>
  <text x="380" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">画面別 transition / sourceId</text>

  <rect x="510" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">NavigationEventHandler</text>
  <text x="622" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">予測型バック -> externalBackProgress</text>

  <line x1="138" y1="104" x2="138" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="104" x2="380" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="104" x2="622" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="132" width="736" height="92" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="154" font-size="12" font-weight="700" fill="var(--sl-color-white)">レイヤー 2 · ナビゲーションコンポジター (opalus-ui-core · navigation)</text>
  <rect x="26" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="138" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusTransitionHost</text>
  <text x="138" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">LayerRecord 管理 · transitionSpec · Local*</text>

  <rect x="268" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">BackGestureController</text>
  <text x="380" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusSwipeBack · NestedScroll · Handoff</text>

  <rect x="510" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SourceRegistry</text>
  <text x="622" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">ソース要素座標・Zoom アライメント</text>

  <line x1="138" y1="224" x2="138" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="224" x2="380" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="224" x2="622" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="252" width="736" height="140" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="274" font-size="12" font-weight="700" fill="var(--sl-color-white)">レイヤー 3 · 物理エンジン & GPU レンダラー (opalus-ui-core · animation + navigation)</text>
  <rect x="26" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SlideTransitionEngine</text>
  <text x="138" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Push · M3 · 深度 · ぼかし · フェード</text>

  <rect x="268" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">ZoomPhysicsEngine</text>
  <text x="380" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">2D スプリング · ピンチ · 飛行中再掴み</text>

  <rect x="510" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="622" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusCustomMotion</text>
  <text x="622" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusTransition {} · OpalusLayerScope</text>

  <rect x="26" y="342" width="708" height="38" rx="8" fill="var(--sl-color-accent)" opacity="0.14" stroke="var(--sl-color-accent)"/>
  <text x="380" y="365" text-anchor="middle" font-size="11.5" font-weight="700" fill="var(--sl-color-accent-high)">TransitionRenderer · GPU graphicsLayer + Offscreen 合成 + スクリム / 影 / ぼかし / クリップ</text>

</svg>
</div>

`LayerRecord` の調停、`TransitionPhase` 状態機械、ジェスチャールーティング、`OpalusNavDisplay` の詳細は [システムアーキテクチャと Nav3 ブリッジ](../architecture/) を参照してください。

## 全 17 種組み込みトランジション比較表

プリセット (`OpalusPageTransitions.*`) | `Effect` 列挙 | モーション・物理モデル | 既定スワイプ | ソース変形 | 主な用途
---|---|---|---|---|---
`Ios.Push` | `Effect.IosPush` | 400ms exp decay (`τ=61ms`), parallax `0.30f`, `28.dp` corner | `SwipeDirection.End` (`Anywhere`) | No | 標準 iOS 階層プッシュ遷移
`Ios.PushLeadingEdge` | `Effect.IosPush` | Same as `Ios.Push` | `SwipeDirection.End` (`LeadingEdge`) | No | 横スクロール要素を含む画面
`Ios.Zoom` | `Effect.IosZoom` | 360ms spring (`k=361, ζ=1.0`), 2D pan + pinch + re-grab | `SwipeDirection.Down` + End + Pinch | **Yes** | iOS 18+ カード・写真ズーム展開
`Ios.FullScreenCover` | `Effect.Slide` | 420ms spring (`k=522.35, ζ=1.0`), 18% scrim | `SwipeDirection.Down` | No | iOS フルスクリーンモーダル
`Material3.ContainerTransform` | `Effect.ContainerTransform` | 480ms critically-damped spring (`28.dp` corner) | `SwipeDirection.End` | **Yes** | Material 3 コンテナ変形遷移
`Material3.SharedAxisX` | `Effect.MaterialSharedAxisX` | 460ms spring, `36.dp` X travel, smoothstep fade | `SwipeDirection.End` | No | 水平ステップ・オンボーディング
`Material3.SharedAxisY` | `Effect.MaterialSharedAxisY` | 460ms spring, `36.dp` Y travel, smoothstep fade | `SwipeDirection.End` | No | 垂直方向の階層移動
`Material3.SharedAxisZ` | `Effect.MaterialSharedAxisZ` | 460ms spring, `1.08x` outgoing / `0.90x` incoming | `SwipeDirection.End` | No | 空間軸を持たない親子ズーム
`Material3.FadeThrough` | `Effect.MaterialFadeThrough` | 460ms spring, sequential fade + `0.92x -> 1.0x` scale | `SwipeDirection.End` | No | 独立したトップレベル画面切替
`Material3.Fade` | `Effect.MaterialFade` | 200ms enter / 80ms exit, two-stage `0.80x -> 1.0x` | `SwipeDirection.End` | No | 軽量なダイアログ・オーバーレイ
`HorizontalDepthPush` | `Effect.DepthPush` | 420ms spring, `0.93x` bg scale, `0.12f` parallax | `SwipeDirection.End` | No | 背景縮小を伴う水平奥行きプッシュ
`VerticalDepthPush` | `Effect.BottomPush` | 420ms spring, `0.96x` bg scale, `0.22f` parallax | `SwipeDirection.Down` | No | 下から押し上げる奥行きシート
`CardExpansion` | `Effect.CardLift` | 420ms bouncy spring (`bounce=0.14`), `56.dp` lift fallback | `SwipeDirection.Down` | **Yes** | バウンス感のあるカード展開
`BlurCrossfade` | `Effect.SoftFocus` | 420ms spring, `12.dp` fg / `14.dp` bg GPU blur | `SwipeDirection.End` | No | ソフトフォーカスぼかしクロスフェード
`VerticalFadeThrough` | `Effect.DesktopVertical` | 420ms spring, sequential fade + `24.dp` vertical shift | `SwipeDirection.End` | No | デスクトップ向け繊細な縦フェード
`Crossfade` | `Effect.Fade` | 280ms tween crossfade | `SwipeDirection.End` | No | シンプルな不透明度クロスフェード
`None` | `Effect.None` | 0ms instant cut | Disabled | No | モーション低減・即時切替

## ドキュメント構成

- **[システムアーキテクチャと Nav3 ブリッジ](../architecture/)**: アーキテクチャ図、状態機械、`OpalusTransitionHost`、`OpalusNavDisplay`、`transitionSpec` の詳細。
- **[カスタムトランジション作成ガイド](../custom-transitions/)**: `opalusTransition {}`、`OpalusLayerScope`、`OpalusTransitionRenderer` を 7 ステップで解説。
- **[iOS トランジション](../ios-transitions/)**: `Ios.Push`, `Ios.PushLeadingEdge`, `Ios.Zoom`, `Ios.FullScreenCover`, および `OpalusPageTransition`・Zoom 物理パラメータ一覧。
- **[Material 3 トランジション](../material3-transitions/)**: `ContainerTransform`, `SharedAxisX/Y/Z`, `FadeThrough`, `Fade`.
- **[深度・ぼかし・カード・汎用トランジション](../depth-and-utility-transitions/)**: `HorizontalDepthPush`, `VerticalDepthPush`, `CardExpansion`, `BlurCrossfade`, `VerticalFadeThrough`, `Crossfade`, `None`.
- **[ジェスチャー・ソース変形・ハンドオフ](../gestures-and-handoff/)**: `opalusSwipeBack`, `excludeSwipeBack`, `OpalusBackGestureEvent`, `opalusTransitionHandoff`, `rememberOpalusMovableLayer`.
