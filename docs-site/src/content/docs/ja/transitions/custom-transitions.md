---
title: "カスタムトランジション作成ガイド (DSL)"
description: "opalusTransition {}・OpalusLayerScope・OpalusGestureSpec・OpalusTransitionRenderer を使った 7 ステップのカスタム画面遷移開発ガイド。"
---

組み込み 17 種以外の独自トランジションが必要な場合、`opalus-ui-core` の `opalusTransition { ... }` DSL を使用すると、再コンポーズ 0 の `graphicsLayer` 描画・ジェスチャー連動・途中割り込みをすべて自動で備えた遷移を構築できます。

## 実機デモ：`opalusTransition {}` 製カスタム遷移 3 種

<div class="compose-demo" style="height: 500px"><iframe src="../../../compose/index.html?id=transitionCustomDsl&amp;lang=ja" title="Custom Transition DSL Playground" loading="lazy"></iframe></div>

## カスタムトランジションの内部動作原理

<div class="opalus-diagram">
<svg viewBox="0 0 760 116" role="img" aria-label="カスタムトランジション ゼロ再コンポーズ GPU パイプライン" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="14" y="24" width="136" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)"/>
  <text x="82" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">opalusTransition { }</text>
  <text x="82" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">1度構築 / remember でキャッシュ</text>
  <line x1="150" y1="58" x2="164" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="168" y="24" width="138" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="237" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">OpalusCustomMotion</text>
  <text x="237" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">enter / exit / front / back / renderer</text>
  <line x1="306" y1="58" x2="320" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="324" y="24" width="132" height="68" rx="10" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="390" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">TransitionLayers</text>
  <text x="390" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">安定したノードスロット維持</text>
  <line x1="456" y1="58" x2="470" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="474" y="24" width="136" height="68" rx="10" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.6"/>
  <text x="542" y="50" text-anchor="middle" font-size="11" font-weight="700" fill="var(--sl-color-white)">graphicsLayer { }</text>
  <text x="542" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">OpalusLayerScope 再利用 (再コンポーズ 0)</text>
  <line x1="610" y1="58" x2="624" y2="58" stroke="var(--sl-color-accent)" stroke-width="1.8" marker-end="url(#op-arrow)"/>

  <rect x="628" y="24" width="120" height="68" rx="10" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-accent)"/>
  <text x="688" y="50" text-anchor="middle" font-size="10.5" font-weight="700" fill="var(--sl-color-white)">自動 Offscreen + RenderEffect</text>
  <text x="688" y="72" text-anchor="middle" font-size="9" fill="var(--sl-color-gray-2)">半透明または blur > 0dp 時に自動切替</text>

</svg>
</div>

`CustomTransition.kt` による内部保証：

1. **フレーム毎の再コンポーズ 0**: `foreground {}` と `background {}` は `graphicsLayer {}` 内でのみ実行され、遷移中の再コンポーズは発生しません。
2. **レシーバ再利用（GC 負荷 0）**: 各レイヤーに 1 つの `OpalusLayerScope` が再利用され、毎フレーム開始時に既定値へリセットされます。
3. **自動 Offscreen 合成切替**: 半透明または `blur > 0.dp` の間だけ自動で `CompositingStrategy.Offscreen` を有効化し、静止時に `Auto` へ戻します。
4. **安定したスロット維持**: 別ページが重なっても同一の `Box` スロットを維持するため、スクロール位置が失われません。

---

## 7 ステップ完全チュートリアル：独自トランジションの作り方

### ステップ 1 · 正規化プログレスの理解

すべてのカスタム遷移は `OpalusLayerScope` が提供する正規化浮動小数の関数として記述します：

- **`progress` (`0f..1f`)**: `0f` = 完全に画面外、`1f` = 完全に表示完了。前面ページを駆動します。`val t = 1f - progress` と置くと計算が直感的です。
- **`coveredProgress` (`0f..1f`)**: 下層（被覆）ページがどれだけ覆われているか（`0f` = 露出、`1f` = 完全に被覆）。`background {}` 内で使用します。
- **`gestureProgress` (`0f..1f`)**: インタラクティブ閉じる進捗（静止時 `0f`、完了時 `1f`）。
- **`isExiting` (`Boolean`)**: 戻る確定・Pop 後のみ `true`。入場と退場で異なる動きを作れます。

### ステップ 2 · 物理モーション設定 (`motion` / `exitMotion`)

途中割り込み時の速度継承のため、`tween` より `opalusSpring(...)` の利用を推奨します。退場時だけ速い `exitMotion` を指定することも可能です：

```kotlin
val myTransition = opalusTransition {
    // Notice: bounce is a Double! 0.0 = critically damped (no overshoot), 0.12 = playful bounce
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    exitMotion = opalusSpring(durationMillis = 360, bounce = 0.0)
}
```

### ステップ 3 · 前面・背面レイヤー変換 (`OpalusLayerScope`)

`foreground {}` / `background {}` の移動量は**ピクセル**（`width`・`height`・`density` を利用）、`cornerRadius` と `blur` は **`Dp`** 指定です：

```kotlin
val tiltReveal = opalusTransition {
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    foreground {
        val t = 1f - progress
        translationX = width * 0.85f * t   // slides in from the right
        rotationZ = 9f * t                 // subtle 9-degree tilt that levels to 0°
        scale = 1f - 0.12f * t             // grows from 0.88x to 1.0x
        cornerRadius = (28f * t).dp        // rounded card corners straighten to 0.dp
    }
    background {
        scale = 1f - 0.06f * coveredProgress
        alpha = 1f - 0.22f * coveredProgress
        blur = (6f * coveredProgress).dp   // GPU clamp blur on covered page
    }
}
```

### ステップ 4 · インタラクティブジェスチャー設定 (`gesture { ... }`)

視覚的な移動方向とジェスチャー方向を一致させます。下から出現するなら `SwipeDirection.Down`、右からなら `SwipeDirection.End` を指定します：

```kotlin
gesture {
    direction = SwipeDirection.Down       // End, Start, Down, Up
    threshold = 0.28f                     // commit when dragged past 28% (null = engine default)
    region = BackGestureRegion.Anywhere   // Anywhere, LeadingEdge, or HandleOnly
    reference = GestureReference.Host     // Host (fixed viewport) or MovingLayer (tracks layer)
    interruption = OpalusGestureInterruption(
        enteringRange = 0f..1f,           // null disables mid-push takeover
        exitingRange = 0f..0.8f,          // block takeover in final 20% of exit
        reboundingRange = 0f..1f,         // null disables cancel-rebound takeover
        progressBasis = OpalusInterruptionProgressBasis.Time,
    )
    mode = OpalusGestureMode.Hybrid       // optional per-transition override
}
```

### ステップ 5 · `OpalusTransitionRenderer` による高度なカスタム描画

`graphicsLayer` の幾何変換だけでは足りない場合（動的スクリムやカスタムクリップ描画など）は `OpalusTransitionRenderer` を指定します。

> **`OpalusTransitionRenderer` の重要ルール**:
> 1. `content()` は**必ず 1 回だけ**呼び出してください。
> 2. `state.progress` は必ず `drawWithContent` または `graphicsLayer` 内で読み取ってください。

```kotlin
val scrimReveal = opalusTransition {
    motion = opalusSpring(durationMillis = 420, bounce = 0.0)
    foreground {
        translationY = height * (1f - progress)
        cornerRadius = (24f * (1f - progress)).dp
    }
    renderer = OpalusTransitionRenderer { state, content ->
        Box(
            Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    // Subtle top highlight that fades out as the sheet settles
                    val rimAlpha = (1f - state.progress).coerceIn(0f, 1f) * 0.25f
                    if (rimAlpha > 0.001f) {
                        drawRect(Color.White.copy(alpha = rimAlpha))
                    }
                }
        ) {
            content()
        }
    }
    gesture { direction = SwipeDirection.Down }
}
```

### ステップ 6 · 半透明オーバーレイ (`opaque = false`) と注意点

- **半透明シートは `opaque = false`**: 既定の `opaque = true` では完全に覆われた下層が最適化されます。静止時も下層を透かす場合は `opaque = false` を設定してください。
- **初回・最終フレームの白フラッシュ防止**: `opaque = false` 以外はページルートに明示的な背景色を設定し、遷移定義はトップレベル `val` または `remember` で保持してください。
- **`OpalusLayerScope` を外部保持しない**: 毎フレーム再利用されるため、ブロック外へ参照を保存しないでください。
- **`scaleCoveredPage` の尊重**: `scaleCoveredPage = false` にすると `background {}` の `scale` 指定が無効化され `1f` 固定になります。

### ステップ 7 · そのまま使える実践レシピ 3 選

```kotlin
// Recipe 1: Diagonal Tilt-Reveal (interactive right swipe)
val TiltRevealTransition = opalusTransition {
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    exitMotion = opalusSpring(durationMillis = 380, bounce = 0.0)
    foreground {
        val t = 1f - progress
        translationX = width * 0.85f * t
        rotationZ = 9f * t
        scale = 1f - 0.12f * t
        cornerRadius = (28f * t).dp
    }
    background {
        scale = 1f - 0.06f * coveredProgress
        alpha = 1f - 0.22f * coveredProgress
        blur = (6f * coveredProgress).dp
    }
    gesture {
        direction = SwipeDirection.End
        threshold = 0.30f
    }
}

// Recipe 2: 3D Page Flip (Y-axis rotation with midpoint alpha handoff)
val Flip3DTransition = opalusTransition {
    motion = tween(480, easing = OpalusMotionCurves.IosPush)
    foreground {
        rotationY = 90f * (1f - progress)
        alpha = if (progress < 0.5f) 0f else ((progress - 0.5f) * 2f)
        scale = 0.92f + 0.08f * progress
    }
    background {
        rotationY = -90f * coveredProgress
        alpha = if (coveredProgress > 0.5f) 0f else (1f - coveredProgress * 2f)
        scale = 1f - 0.08f * coveredProgress
    }
    gesture {
        direction = SwipeDirection.End
        threshold = 0.35f
    }
}

// Recipe 3: Translucent Blur Curtain (keeps previous page visible & blurred)
val BlurCurtainTransition = opalusTransition {
    motion = opalusSpring(durationMillis = 440, bounce = 0.05)
    opaque = false
    foreground {
        val t = 1f - progress
        translationY = height * 0.35f * t
        scale = 0.94f + 0.06f * progress
        alpha = progress
        cornerRadius = (24f * t).dp
    }
    background {
        blur = (14f * coveredProgress).dp
        scale = 1f - 0.04f * coveredProgress
    }
    gesture {
        direction = SwipeDirection.Down
        threshold = 0.25f
    }
}
```

## カスタム DSL 全パラメータリファレンス

### `OpalusTransitionBuilder` (`opalusTransition { ... }`)

プロパティ / メソッド | 型 | 既定値 | 説明
---|---|---|---
`motion` | `FiniteAnimationSpec<Float>` | `spring()` | 入場アニメーション仕様（`exitMotion` 未設定時は退場兼用）。
`exitMotion` | `FiniteAnimationSpec<Float>?` | `null` | 退場専用の任意アニメーション仕様。
`renderer` | `OpalusTransitionRenderer?` | `null` | カスタム描画ラッパー。
`scaleCoveredPage` | `Boolean` | `true` | `false` の場合、背面スケールを `1f` に固定。
`opaque` | `Boolean` | `true` | 半透明オーバーレイでは `false` を指定。
`foreground(block)` | `OpalusLayerScope.() -> Unit` | `null` | 前面レイヤーのフレーム毎 GPU 変換。
`background(block)` | `OpalusLayerScope.() -> Unit` | `null` | 背面レイヤーのフレーム毎 GPU 変換。
`gesture(block)` | `OpalusGestureSpec.() -> Unit` | Default | ジェスチャー方向・閾値・領域・割り込み設定。

### `OpalusLayerScope` Properties

プロパティ | 型 | 単位 / 範囲 | 毎フレーム初期値 | 説明
---|---|---|---|---
`state` | `OpalusTransitionState` | Read-only | Current layer | 完全な遷移状態。
`progress` | `Float` | `0f..1f` | Read-only | 前面進捗。
`coveredProgress` | `Float` | `0f..1f` | Read-only | 背面被覆進捗。
`gestureProgress` | `Float` | `0f..1f` | Read-only | ジェスチャー退場進捗。
`isExiting` | `Boolean` | `true/false` | Read-only | 退出確定後 `true`。
`width` / `height` | `Float` | Pixels | Layer size | レイヤーのピクセル幅・高さ。
`density` | `Float` | px/dp | Screen density | 画面密度。
`translationX` / `Y` | `Float` | Pixels | `0f` | 水平・垂直移動量 (px)。
`scale` | `Float` | Multiplier | `1f` | 均一スケール倍率。
`alpha` | `Float` | `0f..1f` | `1f` | 不透明度（半透明時は自動で Offscreen 合成）。
`rotationX` / `Y` / `Z` | `Float` | Degrees | `0f` | X / Y / Z 軸回転角度（度）。
`cornerRadius` | `Dp` | `>= 0.dp` | `0.dp` | 動的角丸クリップ半径。
`blur` | `Dp` | `>= 0.dp` | `0.dp` | GPU クランプぼかし半径。

### `OpalusGestureSpec` & `OpalusGestureInterruption`

プロパティ | 型 | 既定値 | 説明
---|---|---|---
`direction` | `SwipeDirection` | `SwipeDirection.End` | スワイプ方向。
`threshold` | `Float?` | `null` | 確定に必要な進捗閾値。
`region` | `BackGestureRegion` | `Anywhere` | ジェスチャー開始領域（`Anywhere` / `LeadingEdge` / `HandleOnly`）。
`scrollHandoff` | `OpalusScrollHandoff` | `AtRestOnly` | 縦スクロール境界の引き継ぎポリシー（`AtRestOnly` / `Continuous` / `Disabled`）。
`reference` | `GestureReference` | `GestureReference.Host` | `Host` は固定ビューポート基準、`MovingLayer` は移動レイヤー追従。
`bounds` | `((Float, Rect, Boolean) -> Rect)?` | `null` | 動的なヒット領域指定。
`interruption` | `OpalusGestureInterruption` | `Always`（`0f..1f`） | 各段階の許可範囲（`enteringRange` / `exitingRange` / `reboundingRange`、`null` で無効化）、`progressBasis`（既定 `OpalusInterruptionProgressBasis.Time` または `Visual`）、`blockMargins(...)`、カスタム判定 `shouldAllow`（`OpalusGestureInterruption.custom { ... }`）でジェスチャーおよび Android 予測型バックの割り込みを制御します。
`mode` | `OpalusGestureMode?` | `null` | 遷移単位のジェスチャーモード上書き。

すべての組み込みプリセットおよび `opalusTransition` は、`OpalusTransitionState` と `OpalusInterruptionContext` に時間進捗（`timeProgress`、`elapsedDurationMillis`、`totalDurationMillis`、`durationScale`）と段階正規化済みの視覚進捗（`visualProgress`、`0f..1f`）の両方を公開します。`OpalusGestureInterruption.blockMargins(exitEnd = 0.2f, basis = OpalusInterruptionProgressBasis.Visual)` で終了アニメ末尾 20% の割り込みを拒否でき、Android でも `OpalusNavDisplay` / `OpalusTransitionHostState.shouldConsumeSystemBack()` によりアプリ終了を起こさず安全に消費されます。

### Physics Helpers: `opalusSpring`, `OpalusMotionCurves`, `OpalusMotionSprings`

- `opalusSpring(durationMillis: Int = 420, bounce: Double = 0.0, visibilityThreshold: Float = 0.002f): SpringSpec<Float>` — SwiftUI 風の `(durationMillis, bounce)` から Compose スプリングを生成。
- `OpalusMotionCurves.IosPush` / `IosPushReversed` — 正規化指数減衰カーブ（`400ms`, `τ = 61ms`）。
- `OpalusMotionSprings` — 事前校正済みスプリング：`Standard`, `PushRelease`, `ZoomFlight`, `ZoomCoveredReturn`, `ZoomTracking`, `ZoomRebound`, `ZoomLanding`, `Page`。
