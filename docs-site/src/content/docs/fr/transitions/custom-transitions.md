---
title: "Créer des transitions personnalisées (Guide DSL)"
description: "Tutoriel complet en 7 étapes pour concevoir des transitions de page zéro-recomposition avec opalusTransition {}, OpalusLayerScope, OpalusGestureSpec et OpalusTransitionRenderer."
---

Lorsque les 17 préréglages intégrés ne suffisent pas, `opalus-ui-core` fournit un DSL déclaratif à zéro recomposition (`opalusTransition { ... }`) directement branché sur le compositeur physique de `OpalusTransitionHost`, l’interruption gestuelle et le pipeline GPU `graphicsLayer`.

## Démo interactive : 3 transitions créées avec `opalusTransition {}`

<div class="compose-demo" style="height: 500px"><iframe src="../../../compose/index.html?id=transitionCustomDsl&amp;lang=fr" title="Custom Transition DSL Playground" loading="lazy"></iframe></div>

## Fonctionnement interne

1. **Zéro recomposition par image** : `foreground {}` et `background {}` s’exécutent exclusivement dans `Modifier.graphicsLayer {}` durant la phase de dessin.
2. **Récepteur réutilisé (`OpalusLayerScope`)** : Une instance unique est mémorisée par couche et réinitialisée aux valeurs neutres (`translation = 0`, `scale = 1`, `alpha = 1`, `rotation = 0`, `cornerRadius = 0.dp`, `blur = 0.dp`) avant chaque image.
3. **`CompositingStrategy.Offscreen` automatique** : Dès que `0.001f < alpha < 0.999f` ou `blur > 0.dp`, Opalus bascule automatiquement en `Offscreen` pour éviter les artefacts de superposition translucide, puis revient en `Auto` au repos.
4. **Conservation stable des emplacements** : `TransitionLayers` garde exactement le même slot `Box`, préservant ainsi le défilement `LazyColumn` et l’état `remember`.

## Guide en 7 étapes

### Étape 1 · Comprendre la progression normalisée

- **`progress` (`0f..1f`)** : `0f` = hors écran ; `1f` = présenté au repos. Pilote la page **au premier plan** (`val t = 1f - progress`).
- **`coveredProgress` (`0f..1f`)** : Degré de recouvrement de la page **en arrière-plan** (`0f` = découverte, `1f` = couverte).
- **`gestureProgress` (`0f..1f`)** : Fraction de fermeture interactive en direct.
- **`isExiting` (`Boolean`)** : `true` dès validation de la fermeture, utile pour des chorégraphies **asymétriques**.

### Étape 2 · Configurer la physique (`motion` et `exitMotion`)

```kotlin
val myTransition = opalusTransition {
    // bounce est un Double : 0.0 = amortissement critique, 0.12 = léger rebond
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    exitMotion = opalusSpring(durationMillis = 360, bounce = 0.0)
}
```

### Étape 3 · Transformer premier plan et arrière-plan (`OpalusLayerScope`)

```kotlin
val tiltReveal = opalusTransition {
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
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
}
```

### Étape 4 · Brancher les gestes interactifs (`gesture { ... }`)

```kotlin
gesture {
    direction = SwipeDirection.Down       // End, Start, Down, Up
    threshold = 0.28f                     // valide au-delà de 28 %
    region = BackGestureRegion.Anywhere   // Anywhere / LeadingEdge / HandleOnly
    scrollHandoff = OpalusScrollHandoff.AtRestOnly // AtRestOnly / Continuous / Disabled
    reference = GestureReference.Host     // Host ou MovingLayer
    interruption = OpalusGestureInterruption(
        enteringRange = 0f..1f,
        exitingRange = 0f..0.8f,
        reboundingRange = 0f..1f,
        progressBasis = OpalusInterruptionProgressBasis.Time,
    )
    mode = OpalusGestureMode.Hybrid
}
```

### Étape 5 · Dessin avancé avec `OpalusTransitionRenderer`

Pour dessiner un voile dynamique, un masque radial ou une bordure lumineuse synchronisée à `state.progress`, utilisez `renderer = OpalusTransitionRenderer { state, content -> ... }`. Invoquez `content()` **une seule fois** et ne lisez `state.progress` que dans `drawWithContent` ou `graphicsLayer`.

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

### Étape 6 · Superpositions translucides (`opaque = false`) et bonnes pratiques

- **Modales translucides** : Définissez `opaque = false` lorsque votre destination laisse voir la page précédente au repos.
- **Éviter les flashs blancs** : Peignez un fond opaque explicite sur la racine de votre page (sauf si `opaque = false`) et mémorisez votre transition (`remember` ou `val` top-level).
- **Ne conservez jamais `OpalusLayerScope`** : L’instance est mutée à chaque image.

### Étape 7 · Recettes prêtes pour la production

```kotlin
// Recette 1 : Bascule 3D sur l’axe Y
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

// Recette 2 : Rideau de flou translucide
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

## Référence API du DSL personnalisé

### `OpalusTransitionBuilder`

Propriété / Méthode | Type | Par défaut | Description
---|---|---|---
`motion` | `FiniteAnimationSpec<Float>` | `spring()` | Animation d’entrée (`0f -> 1f`, et sortie si `exitMotion` vaut `null`).
`exitMotion` | `FiniteAnimationSpec<Float>?` | `null` | Animation de sortie dédiée (`1f -> 0f`).
`renderer` | `OpalusTransitionRenderer?` | `null` | Enveloppe composable personnalisée autour de `content()`.
`scaleCoveredPage` | `Boolean` | `true` | Verrouille `scaleX/scaleY` de l’arrière-plan à `1f` si `false`.
`opaque` | `Boolean` | `true` | Passez `false` pour garder la page sous-jacente visible au repos.
`foreground(block)` | `OpalusLayerScope.() -> Unit` | `null` | Transformation GPU par image de la page supérieure.
`background(block)` | `OpalusLayerScope.() -> Unit` | `null` | Transformation GPU par image de la page recouverte.
`gesture(block)` | `OpalusGestureSpec.() -> Unit` | Défaut | Direction, seuil, bord, zone tactile et règles d’interruption.

### Propriétés de `OpalusLayerScope`

Propriété | Type | Unité / Plage | Description
---|---|---|---
`progress` / `coveredProgress` / `gestureProgress` | `Float` | `0f..1f` | Progressions normalisées (lecture seule).
`isExiting` | `Boolean` | `true/false` | Vrai après validation de sortie.
`width` / `height` / `density` | `Float` | Pixels / px/dp | Dimensions actuelles de la couche et densité d’écran.
`translationX` / `Y` | `Float` | Pixels | Translation horizontale et verticale.
`scale` | `Float` | Multiplicateur | Échelle uniforme appliquée à `scaleX` et `scaleY`.
`alpha` | `Float` | `0f..1f` | Opacité de la couche (active `Offscreen` si translucide).
`rotationX` / `Y` / `Z` | `Float` | Degrés | Rotation 3D X/Y ou 2D Z.
`cornerRadius` / `blur` | `Dp` | `>= 0.dp` | Arrondi dynamique et flou GPU `RenderEffect`.

### `OpalusGestureInterruption` et progression temps / visuelle

Toutes les transitions intégrées et `opalusTransition` exposent sur `OpalusTransitionState` et `OpalusInterruptionContext` la progression temporelle (`timeProgress`, `elapsedDurationMillis`, `totalDurationMillis`, `durationScale`) et la progression visuelle normalisée par phase (`visualProgress` dans `0f..1f`). `OpalusGestureInterruption` prend en charge des plages autorisées nullables par phase (`enteringRange`, `exitingRange`, `reboundingRange` ; `null` désactive la phase), la base `progressBasis` (`OpalusInterruptionProgressBasis.Time` par défaut ou `Visual`), le raccourci `OpalusGestureInterruption.blockMargins(...)` et un prédicat personnalisé `shouldAllow` (`OpalusGestureInterruption.custom { ... }`). Sur Android, `OpalusNavDisplay` et `OpalusTransitionHostState.shouldConsumeSystemBack()` consomment en toute sécurité les retours bloqués sans quitter l’application.
