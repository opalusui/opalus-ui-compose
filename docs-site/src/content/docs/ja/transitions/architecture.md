---
title: "システムアーキテクチャと Nav3 ブリッジ"
description: "OpalusTransitionHost、TransitionPhase 状態機械、ジェスチャーパイプライン、Jetpack Navigation 3 ブリッジ (OpalusNavDisplay) の詳細アーキテクチャ。"
---

## 1. 3層システムアーキテクチャ

Opalus UI は **ナビゲーション所有権**（独自バックスタックや Navigation 3）、**視覚レイヤー合成**（`OpalusTransitionHost`）、**フレーム毎の GPU 物理計算**（`SlideTransitionEngine` / `ZoomPhysicsEngine` / `OpalusCustomMotion`）を明確に分離しています。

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

### モジュール別責務

モジュール / パッケージ | 主な公開型 | 責務
---|---|---
`opalus-ui-core` · `...ui.animation` | `OpalusPageTransition`, `OpalusPageTransitions`, `OpalusMotionCurves`, `OpalusMotionSprings`, `opalusSpring`, `OpalusZoomTransitionOptions`, `OpalusZoomDismissPhysics` | イミュータブルな遷移仕様、17 種のプリセット、物理スプリング定義。
`opalus-ui-core` · `...ui.navigation` | `OpalusTransitionHost`, `OpalusTransitionEntry`, `opalusTransition`, `OpalusLayerScope`, `opalusSwipeBack`, `excludeSwipeBack`, `opalusMatchedTransitionSource`, `opalusTransitionHandoff`, `LocalOpalusTransition` | ルーター非依存のレイヤー合成、ジェスチャー調停、ソース座標登録、カスタム DSL。
`opalus-ui-adapter-nav3` · `...adapter.nav3` | `OpalusNavDisplay`, `OpalusNav3Metadata`, `OpalusNav3Transitions` | Jetpack Navigation 3 (`NavEntry`) および予測型バックを `OpalusTransitionHost` へ接続する公式ブリッジ。

## 2. TransitionPhase 有限状態機械

`OpalusTransitionHost` は各画面を `LayerKey(contentKey, occurrence)` で識別される `LayerRecord` として管理します。退出中レイヤーを最終フレームまで保持することで、下層ページのスクロール位置を維持しつつ飛行中の割り込みを実現します。

<div class="opalus-diagram">
<svg viewBox="0 0 760 192" role="img" aria-label="TransitionPhase 状態遷移図" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="20" y="76" width="106" height="44" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="73" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Entering</text>

  <rect x="176" y="76" width="106" height="44" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)" stroke-width="2"/>
  <text x="229" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Entered</text>

  <rect x="336" y="24" width="110" height="44" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="391" y="51" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Dragging</text>

  <rect x="336" y="132" width="110" height="44" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="391" y="159" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Cancelling</text>

  <rect x="504" y="76" width="100" height="44" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="554" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Exiting</text>

  <rect x="642" y="76" width="98" height="44" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="691" y="103" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">Settling</text>

  <line x1="126" y1="98" x2="172" y2="98" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <text x="149" y="82" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">progress -> 1</text>

  <path d="M 282 84 Q 308 46 332 46" fill="none" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <text x="292" y="42" text-anchor="middle" font-size="9.5" fill="var(--sl-color-accent-high)">スワイプ / 飛行中再掴み</text>

  <line x1="391" y1="68" x2="391" y2="128" stroke="var(--sl-color-gray-3)" stroke-width="1.6" marker-end="url(#op-arrow-muted)"/>
  <text x="444" y="114" text-anchor="start" font-size="9" fill="var(--sl-color-gray-2)">閾値未満・拒否</text>

  <path d="M 336 154 Q 260 154 229 124" fill="none" stroke="var(--sl-color-gray-3)" stroke-width="1.6" marker-end="url(#op-arrow-muted)"/>

  <path d="M 446 46 Q 486 46 520 74" fill="none" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <line x1="282" y1="98" x2="500" y2="98" stroke="var(--sl-color-accent)" stroke-width="1.5" stroke-dasharray="4 3" marker-end="url(#op-arrow)"/>
  <text x="498" y="44" text-anchor="middle" font-size="9.5" fill="var(--sl-color-accent-high)">Pop / 確定</text>

  <line x1="604" y1="98" x2="638" y2="98" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>
  <text x="621" y="85" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Zoom カード着地</text>

  <path d="M 73 76 Q 73 16 332 34" fill="none" stroke="var(--sl-color-accent)" stroke-width="1.2" stroke-dasharray="4 3" marker-end="url(#op-arrow)"/>
  <text x="215" y="18" text-anchor="middle" font-size="9.5" fill="var(--sl-color-gray-2)">アニメーション途中の即時割り込み対応 (OpalusGestureInterruption)</text>

  <text x="691" y="142" text-anchor="middle" font-size="9.5" fill="var(--sl-color-gray-2)">レイヤー解放</text>

</svg>
</div>

フェーズ | 意味
---|---
`TransitionPhase.Entering` | 新規プッシュ画面が `0f -> 1f` へ遷移中。
`TransitionPhase.Entered` | 完全に表示され静止中 (`progress == 1f`)。
`TransitionPhase.Dragging` | タッチ・スクロール・予測型バックでリアルタイム駆動中。
`TransitionPhase.Cancelling` | 閾値未満または拒否により `1f` へリバウンド中。
`TransitionPhase.Exiting` | Pop / 確定済み。`0f` に向かって退出アニメーション中。
`TransitionPhase.Settling` | Zoom カード着地後、背景縮小の最終収束中。

## 3. 入力・ジェスチャールーティングの仕組み

<div class="opalus-diagram">
<svg viewBox="0 0 760 116" role="img" aria-label="入力・ジェスチャールーティングパイプライン" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="12" y="24" width="136" height="68" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)"/>
  <text x="80" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">1. ポインタ / システム戻る</text>
  <text x="80" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">タッチ・マウス・予測型バック</text>
  <line x1="148" y1="58" x2="162" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="166" y="24" width="136" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="234" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">2. excludeSwipeBack()</text>
  <text x="234" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">Initial パスで除外ポインタ登録</text>
  <line x1="302" y1="58" x2="316" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="320" y="24" width="136" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="388" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">3. opalusTransitionHandoff</text>
  <text x="388" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">任意ハンドオフ (PiP 等)</text>
  <line x1="456" y1="58" x2="470" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="474" y="24" width="136" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)"/>
  <text x="542" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">4. opalusSwipeBack + NestedScroll</text>
  <text x="542" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">スワイプ・2D Zoom・スクロール連携</text>
  <line x1="610" y1="58" x2="624" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="628" y="24" width="120" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.6"/>
  <text x="688" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">5. BackGestureController</text>
  <text x="688" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">イベント通知・WillCommit 拒否</text>

</svg>
</div>

`OpalusTransitionHost` では `Modifier.opalusTransitionHandoff(...)` を `Modifier.opalusSwipeBack()` の**前**に配置します。スライダー等の子要素には `Modifier.excludeSwipeBack()` を付与すると `PointerEventPass.Initial` で除外されます。

## 4. Navigation 3 ブリッジと `transitionSpec` 優先順位

`OpalusNavDisplay` は Jetpack Navigation 3 の `backStack`・`entryProvider`・`entryDecorators` を `OpalusTransitionHost` へ直接マッピングし、`NavigationEventHandler` 経由で予測型バックの進捗を `externalBackProgress` へ流します。

```text
Transition Resolution Precedence (highest -> lowest):
1. transitionSpec(from: T?, to: T)             // Route-pair dynamic override (supports replace & push)
2. OpalusNav3Metadata / entry.transition       // Per-destination metadata or entry transition
3. OpalusTransitionHost / OpalusNavDisplay     // Global fallback (default: OpalusPageTransitions.Ios.Push)
```

### 実機デモ：動的ルート別 `transitionSpec`

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionDynamicSpec&amp;lang=ja" title="Dynamic transitionSpec Demo" loading="lazy"></iframe></div>

### Jetpack Navigation 3 導入例

```kotlin
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNav3Metadata
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.navigation.OpalusGestureMode
import io.github.opalusui.opalus.ui.navigation.opalusSwipeBack

OpalusNavDisplay(
    backStack = backStack,
    onBack = { if (backStack.size > 1) backStack.removeLast() },
    transition = OpalusPageTransitions.Ios.Push,
    transitionSpec = { from, to ->
        when {
            to is Route.Settings -> OpalusPageTransitions.Material3.SharedAxisZ
            to is Route.PlayerModal -> OpalusPageTransitions.VerticalDepthPush
            else -> null // fall back to entry metadata or default transition
        }
    },
    gesturesEnabled = true,
    gestureMode = OpalusGestureMode.Hybrid,
    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
    entryProvider = entryProvider {
        entry<Route.Home> { HomeScreen() }
        entry<Route.Detail>(
            metadata = OpalusNav3Metadata.transition(
                transition = OpalusPageTransitions.Ios.Zoom,
                sourceId = "hero-card",
            )
        ) { DetailScreen() }
    },
)
```

### ショートカットオーバーロード：ボイラープレート不要の `OpalusNavDisplay`

`opalus-ui-adapter-nav3` には、アプリ側で毎回書きがちな 4 つの定型コードをまとめた公式オーバーロードが用意されています。

1. **`NavEntry` 自動ラップ**：`contentKey`・`entryMetadata`・末尾 `content: @Composable (T) -> Unit` で `NavEntry` を自動生成します。
2. **`opalusSwipeBack()` 自動付与**：`attachSwipeBack = true`（デフォルト）かつ Opalus ジェスチャー有効時に自動で `.opalusSwipeBack()` を付与します。
3. **統一離脱ガード `onDismissRequest`**：システム戻るとスワイプ確定（`WillCommit`、自動で `event.cancel()`）を 1 つの `(top: T, proceed: () -> Unit)` コールバックに統合します。
4. **ネスト時の自動遮蔽検知**：`disableGesturesWhenCovered = true`（デフォルト）で `LocalOpalusAboveTransition.current == null` を自動判定し、上位ホストに覆われている間はジェスチャーを無効化します。

```kotlin
OpalusNavDisplay(
    backStack = backStack,
    onBack = { if (backStack.size > 1) backStack.removeLast() },
    onDismissRequest = { top, proceed ->
        if (top is Route.Editor && hasUnsavedChanges) showDiscardDialog = true
        else proceed()
    },
    contentKey = { it.key },
) { route ->
    when (route) {
        Route.Home -> HomeScreen()
        is Route.Editor -> EditorScreen(route)
    }
}
```

## 5. コア API・全パラメータ一覧

### `OpalusTransitionHost` (`opalus-ui-core` · `io.github.opalusui.opalus.ui.navigation`)

```kotlin
@Composable
fun <T : Any> OpalusTransitionHost(
    entries: List<OpalusTransitionEntry<T>>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    transition: OpalusPageTransition = OpalusPageTransitions.Ios.Push,
    transitionSpec: ((from: T?, to: T) -> OpalusPageTransition?)? = null,
    gesturesEnabled: Boolean = true,
    durationScale: Float = 1f,
    onBackProgress: ((Float) -> Unit)? = null,
    onGestureEvent: ((OpalusBackGestureEvent) -> Unit)? = null,
    externalBackProgress: Float? = null,
    gestureMode: OpalusGestureMode = OpalusGestureMode.Hybrid,
    stackSnapshot: () -> List<Any> = { entries.map { it.key } },
)
```

引数 | 型 | 既定値 | 説明
---|---|---|---
`entries` | `List<OpalusTransitionEntry<T>>` | Required | ルート(0)から最前面までの画面エントリーリスト。
`onBack` | `() -> Unit` | Required | 戻るジェスチャー確定時に呼ばれるコールバック。
`modifier` | `Modifier` | `Modifier` | ホスト用 Modifier。`.opalusSwipeBack()` 等を付与します。
`transition` | `OpalusPageTransition` | `OpalusPageTransitions.Ios.Push` | 既定のトランジション。
`transitionSpec` | `((from: T?, to: T) -> OpalusPageTransition?)?` | `null` | 前画面 `from` と遷移先 `to` から動的に遷移を返す最高優先度セレクタ。
`gesturesEnabled` | `Boolean` | `true` | インタラクティブ戻るジェスチャーの有効化フラグ。
`durationScale` | `Float` | `1f` | アニメーション時間の倍率（例: `3f` でスロー再生）。
`onBackProgress` | `((Float) -> Unit)?` | `null` | 戻る進捗 `0f..1f` のリアルタイム通知。
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | ジェスチャーライフサイクルイベントを受信。`cancel()` で拒否可能。
`externalBackProgress` | `Float?` | `null` | システム予測型バック進捗（非アクティブ時は `null`）。
`gestureMode` | `OpalusGestureMode` | `OpalusGestureMode.Hybrid` | ジェスチャー制御モード：`Hybrid` / `SystemOnly` / `OpalusOnly` / `Disabled`。
`stackSnapshot` | `() -> List<Any>` | `{ entries.map { it.key } }` | 最新スタックキーの同期スナップショット。二重 Pop を防ぎます。

### `OpalusTransitionEntry<T : Any>`

引数 | 型 | 既定値 | 説明
---|---|---|---
`key` | `T` | Required | 論理ルートキー。
`contentKey` | `Any` | `key` | 安定したコンポジション識別子。スクロール状態保持に必須。
`transition` | `OpalusPageTransition?` | `null` | 画面単位の遷移上書き。
`sourceId` | `Any?` | `null` | ソース要素変形用のアンカー ID。
`fallback` | `VirtualZoomAnchor?` | `null` | ソースが画面外の際の仮想フォールバック位置。
`content` | `@Composable () -> Unit` | Required | 画面コンテンツ。

### `OpalusNavDisplay` (`opalus-ui-adapter-nav3` · `io.github.opalusui.opalus.ui.adapter.nav3`)

引数 | 型 | 既定値 | 説明
---|---|---|---
`backStack` | `List<T>` | Required | Navigation 3 バックスタック。
`onBack` | `() -> Unit` | `{}` | トップ画面をポップするコールバック。
`modifier` | `Modifier` | `Modifier` | 内部 `OpalusTransitionHost` への Modifier。
`entryDecorators` | `List<NavEntryDecorator<T>>` | `listOf(rememberSaveableStateHolderNavEntryDecorator())` | 状態保持を行う Nav3 デコレータ。
`transition` | `OpalusPageTransition` | `OpalusPageTransitions.Ios.Push` | 既定のトランジション。
`transitionSpec` | `((from: T?, to: T) -> OpalusPageTransition?)?` | `null` | ルートペア別動的遷移セレクタ。
`gesturesEnabled` | `Boolean` | `true` | ジェスチャー有効化。
`durationScale` | `Float` | `1f` | アニメーション時間倍率。
`onBackProgress` | `((Float) -> Unit)?` | `null` | 戻る進捗コールバック。
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | ジェスチャーイベントコールバック。
`gestureMode` | `OpalusGestureMode` | `OpalusGestureMode.Hybrid` | システムと Opalus ジェスチャーの調停モード。
`entryProvider` | `(key: T) -> NavEntry<T>` | Required | ルートキーから `NavEntry` を生成するプロバイダ。

### `OpalusNav3Metadata` & `LocalOpalus*` CompositionLocals

- `OpalusNav3Metadata.transition(transition: OpalusPageTransition, sourceId: Any? = null, fallback: VirtualZoomAnchor? = null): Map<String, Any>` — Nav3 `NavEntry` に遷移・ソースメタデータを付与します。
- `LocalOpalusTransition` (`OpalusTransitionState?`) — 現在ページの遷移状態（`visualProgress`、`timeProgress`、`elapsedDurationMillis`、`totalDurationMillis`、`durationScale`、`toInterruptionContext()` を含む）。
- `LocalOpalusAboveTransition` (`OpalusTransitionState?`) — 直上に重なっているページの遷移状態。
- `LocalOpalusNavigationState` (`OpalusNavigationState?`) — スタック全体の状態（`canInterruptTop` を含む）。
- `OpalusTransitionHostState` / `rememberOpalusTransitionHostState()` — `navigation`、`topTransition`、`canInterruptTop`、`shouldConsumeSystemBack()` を公開する任意のホスト状態ハンドル。Android の予測型バックおよびシステム戻る確定時に `OpalusGestureInterruption` を安全に適用できます。
- `Modifier.opalusTransitionClickable(onClick: () -> Unit)` — 遷移中・被覆中の二重タップを防ぎ、デスクトップの不要なフォーカススクロールも抑制するクリック修飾子。
