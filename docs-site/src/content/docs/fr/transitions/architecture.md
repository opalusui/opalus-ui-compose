---
title: "Architecture système et pont Nav3"
description: "Guide architectural détaillé de OpalusTransitionHost, de la machine à états TransitionPhase, du pipeline gestuel et du pont Jetpack Navigation 3 (OpalusNavDisplay)."
---

## 1. Architecture en trois couches

Opalus UI sépare la **gestion de la pile de navigation** (votre back stack ou Jetpack Navigation 3) de la **composition visuelle des couches** (`OpalusTransitionHost`) et de la **physique GPU par image** (`SlideTransitionEngine`, `ZoomPhysicsEngine`, `OpalusCustomMotion`).

<div class="opalus-diagram">
<svg viewBox="0 0 760 404" role="img" aria-label="Architecture du système de transitions Opalus et pont Nav3" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="12" y="12" width="736" height="92" rx="12" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="26" y="34" font-size="12" font-weight="700" fill="var(--sl-color-accent-high)">Couche 1 · Routeur &amp; Pont Nav3 (opalus-ui-adapter-nav3)</text>
  <rect x="26" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNavDisplay</text>
  <text x="138" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Associe backStack NavEntry + métadonnées</text>

  <rect x="268" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNav3Metadata</text>
  <text x="380" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Transition / sourceId par entrée</text>

  <rect x="510" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">NavigationEventHandler</text>
  <text x="622" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Retour prédictif -&gt; externalBackProgress</text>

  <line x1="138" y1="104" x2="138" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="104" x2="380" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="104" x2="622" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="132" width="736" height="92" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="154" font-size="12" font-weight="700" fill="var(--sl-color-white)">Couche 2 · Compositeur de navigation (opalus-ui-core · navigation)</text>
  <rect x="26" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="138" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusTransitionHost</text>
  <text x="138" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Pile LayerRecord · transitionSpec · LocalOpalus*</text>

  <rect x="268" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">BackGestureController</text>
  <text x="380" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusSwipeBack · NestedScroll · Handoff</text>

  <rect x="510" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SourceRegistry</text>
  <text x="622" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusMatchedTransitionSource · Alignment</text>

  <line x1="138" y1="224" x2="138" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="224" x2="380" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="224" x2="622" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="252" width="736" height="140" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="274" font-size="12" font-weight="700" fill="var(--sl-color-white)">Couche 3 · Moteurs physiques &amp; Rendu GPU (opalus-ui-core · animation + navigation)</text>
  <rect x="26" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SlideTransitionEngine</text>
  <text x="138" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Push · M3 · Depth · Blur · Fade</text>

  <rect x="268" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">ZoomPhysicsEngine</text>
  <text x="380" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Ressort 2D · Pinch · Reprise en vol</text>

  <rect x="510" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="622" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusCustomMotion</text>
  <text x="622" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusTransition {} · OpalusLayerScope</text>

  <rect x="26" y="342" width="708" height="38" rx="8" fill="var(--sl-color-accent)" opacity="0.14" stroke="var(--sl-color-accent)"/>
  <text x="380" y="365" text-anchor="middle" font-size="11.5" font-weight="700" fill="var(--sl-color-accent-high)">TransitionRenderer · GPU graphicsLayer + CompositingStrategy.Offscreen + Scrim / Shadow / Blur / Morph Clip</text>

</svg>
</div>

### Responsabilités des modules

Module / Package | Types publics clés | Responsabilité
---|---|---
`opalus-ui-core` · `...ui.animation` | `OpalusPageTransition`, `OpalusPageTransitions`, `OpalusMotionCurves`, `OpalusMotionSprings`, `opalusSpring`, `OpalusZoomTransitionOptions`, `OpalusZoomDismissPhysics` | Spécifications de transitions immuables, 17 préréglages calibrés et définitions physiques de ressorts et courbes.
`opalus-ui-core` · `...ui.navigation` | `OpalusTransitionHost`, `OpalusTransitionEntry`, `opalusTransition`, `OpalusLayerScope`, `opalusSwipeBack`, `excludeSwipeBack`, `opalusMatchedTransitionSource`, `opalusTransitionHandoff`, `LocalOpalusTransition` | Compositeur de couches agnostique, coordinateur de gestes et défilement, registre d’ancres sources et DSL personnalisé.
`opalus-ui-adapter-nav3` · `...adapter.nav3` | `OpalusNavDisplay`, `OpalusNav3Metadata`, `OpalusNav3Transitions` | Pont sans code répétitif reliant Jetpack Navigation 3 (`NavEntry` / `SceneStrategy`) et `NavigationEventHandler` à `OpalusTransitionHost`.

## 2. Machine à états `TransitionPhase`

Chaque entrée gérée par `OpalusTransitionHost` réside dans un `LayerRecord` identifié par `LayerKey(contentKey, occurrence)`. Conserver les couches sortantes montées jusqu’à l’arrêt complet de leur animation évite toute destruction prématurée, préserve les positions de défilement et autorise les interruptions en plein vol.

Phase | Signification
---|---
`TransitionPhase.Entering` | Nouvelle entrée animant `progress` de `0f` vers `1f`.
`TransitionPhase.Entered` | Complètement présentée au repos (`progress == 1f`, `isRunning == false`).
`TransitionPhase.Dragging` | Pilotée activement par le doigt, la souris, le défilement imbriqué ou le retour prédictif OS.
`TransitionPhase.Cancelling` | Geste relâché sous le seuil (ou annulé via `WillCommit.cancel()`), revenant vers `1f`.
`TransitionPhase.Exiting` | Fermeture validée ou route dépilée ; anime vers `0f` avant retrait.
`TransitionPhase.Settling` | La carte Zoom a rejoint son ancre source tandis que l’arrière-plan termine son retour.

## 3. Pipeline de routage des gestes

Placez les modificateurs sur `OpalusTransitionHost` dans l’ordre : `Modifier.opalusTransitionHandoff(...)` **avant** `Modifier.opalusSwipeBack()`. Sur les contrôles enfants nécessitant un glisser horizontal brut (curseurs, roues chromatiques, toiles), ajoutez `Modifier.excludeSwipeBack()` afin d’exclure l’identifiant du pointeur dès `PointerEventPass.Initial`.

## 4. Pont Nav3 (`OpalusNavDisplay`) et priorité de `transitionSpec`

`OpalusNavDisplay` relie directement `backStack`, `entryProvider` et `entryDecorators` de Jetpack Navigation 3 à `OpalusTransitionHost`, tout en enregistrant un `NavigationEventHandler` pour injecter le retour prédictif Android dans `externalBackProgress`.

```text
Priorité de résolution des transitions (de la plus haute à la plus basse) :
1. transitionSpec(from: T?, to: T)             // Surcharge dynamique par paire de routes
2. OpalusNav3Metadata / entry.transition       // Métadonnée par destination ou transition d’entrée
3. OpalusTransitionHost / OpalusNavDisplay     // Repli global (défaut : OpalusPageTransitions.Ios.Push)
```

### Démo en direct : `transitionSpec` dynamique par paire de routes

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionDynamicSpec&amp;lang=fr" title="Dynamic transitionSpec Demo" loading="lazy"></iframe></div>

### Utilisation avec Jetpack Navigation 3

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
            else -> null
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

### Surcharge ergonomique sans code répétitif (recommandée)

`opalus-ui-adapter-nav3` propose une surcharge concise réunissant 4 tâches répétitives :

1. **Enveloppement automatique en `NavEntry`** via `contentKey`, `entryMetadata` et un bloc final `content: @Composable (T) -> Unit`.
2. **`opalusSwipeBack()` intégré** automatiquement lorsque les gestes sont actifs (`attachSwipeBack = true`).
3. **Garde de fermeture unifiée (`onDismissRequest`)** regroupant le retour système et `OpalusBackGestureEvent.WillCommit`.
4. **Détection d’occlusion des hôtes imbriqués** (`disableGesturesWhenCovered = true`) via `LocalOpalusAboveTransition`.

```kotlin
OpalusNavDisplay(
    backStack = backStack,
    onBack = { if (backStack.size > 1) backStack.removeLast() },
    onDismissRequest = { top, proceed ->
        if (top is Route.Editor && hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            proceed()
        }
    },
    contentKey = { it.key },
    entryMetadata = { route ->
        if (route is Route.Detail) OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Zoom) + OpalusNav3Metadata.source(route.sourceId)
        else emptyMap()
    },
) { route ->
    when (route) {
        Route.Home -> HomeScreen()
        is Route.Detail -> DetailScreen(route)
        is Route.Editor -> EditorScreen(route)
    }
}
```

## 5. Référence complète des API

### `OpalusTransitionHost` (`opalus-ui-core` · `io.github.opalusui.opalus.ui.navigation`)

Paramètre | Type | Par défaut | Description
---|---|---|---
`entries` | `List<OpalusTransitionEntry<T>>` | Requis | Pile ordonnée de la racine (indice 0) au sommet.
`onBack` | `() -> Unit` | Requis | Appelé lors de la validation d’un retour interactif ou système.
`modifier` | `Modifier` | `Modifier` | Modificateur hôte (attachez `.opalusSwipeBack()` et `.opalusTransitionHandoff(...)` ici).
`transition` | `OpalusPageTransition` | `OpalusPageTransitions.Ios.Push` | Transition par défaut.
`transitionSpec` | `((from: T?, to: T) -> OpalusPageTransition?)?` | `null` | Sélecteur dynamique prioritaire par paire de routes.
`gesturesEnabled` | `Boolean` | `true` | Active ou désactive les gestes interactifs de retour.
`durationScale` | `Float` | `1f` | Multiplicateur global de durée (`3f` pour ralenti, `0f` instantané).
`onBackProgress` | `((Float) -> Unit)?` | `null` | Diffuse la progression du retour dans `0f..1f`.
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | Reçoit le cycle de vie (`Started`, `ThresholdReached`, `WillCommit`, `WillCancel`).
`externalBackProgress` | `Float?` | `null` | Progression du retour prédictif OS (`0f..1f`).
`gestureMode` | `OpalusGestureMode` | `OpalusGestureMode.Hybrid` | Arbitrage gestuel : `Hybrid`, `SystemOnly`, `OpalusOnly` ou `Disabled`.
`stackSnapshot` | `() -> List<Any>` | `{ entries.map { it.key } }` | Instantané synchrone protégeant contre les doubles dépilages rapides.

### `OpalusNav3Metadata` et CompositionLocals `LocalOpalus*`

- `OpalusNav3Metadata.transition(transition, sourceId = null, fallback = null)` — Attache transition et ancre source à une `NavEntry`.
- `LocalOpalusTransition` (`OpalusTransitionState?`) — État observable de la page courante (`progress`, `coveredProgress`, `gestureProgress`, `visualProgress`, `timeProgress`, `elapsedDurationMillis`, `totalDurationMillis`, `durationScale`, `phase`, `isExiting`, `isDragging`, `isRunning`, `velocity`, `sourceBounds`, `toInterruptionContext()`).
- `LocalOpalusAboveTransition` (`OpalusTransitionState?`) — État de la page recouvrant directement cette entrée, ou `null`.
- `LocalOpalusNavigationState` (`OpalusNavigationState?`) — État global de la pile (`top`, `depth`, `isRunning`, `isInteractionBlocked`, `canInterruptTop`).
- `OpalusTransitionHostState` / `rememberOpalusTransitionHostState()` — État optionnel de l’hôte exposant `navigation`, `topTransition`, `canInterruptTop` et `shouldConsumeSystemBack()` afin d’appliquer `OpalusGestureInterruption` au retour prédictif Android sans désactiver le gestionnaire système.
- `Modifier.opalusTransitionClickable(onClick)` — Modificateur de clic protégé contre les doubles activations pendant une transition.
