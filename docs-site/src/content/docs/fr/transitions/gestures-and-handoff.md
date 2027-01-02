---
title: "Gestes interactifs et transfert de transition"
description: "Guide complet et référence API pour opalusSwipeBack, excludeSwipeBack, le veto OpalusBackGestureEvent, opalusTransitionHandoff (PiP / dock flottant) et rememberOpalusMovableLayer."
---

## 1. Gestes de retour interactifs, zones d'exclusion et veto de fermeture

Testez ces trois capacités en direct ci-dessous : glissez vers la droite n'importe où pour observer en temps réel les émissions d'`OpalusBackGestureEvent`, déplacez le curseur à l'intérieur de `Modifier.excludeSwipeBack()` sans déclencher la navigation arrière, et activez **Veto in WillCommit** pour intercepter la fermeture et faire rebondir la page en douceur.

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionGestures&amp;lang=fr" title="Démo gestes interactifs et veto" loading="lazy"></iframe></div>

### Paramètres de `Modifier.opalusSwipeBack` (`opalus-ui-core` · `io.github.opalusui.opalus.ui.navigation`)

Paramètre | Type | Défaut | Description
---|---|---|---
`enabled` | `Boolean` | `true` | Active ou désactive le suivi du geste de retour par glissement.
`direction` | `SwipeDirection?` | `null` | Remplace l'axe de glissement par défaut de la transition active lorsqu'il est non nul.
`edgeWidth` | `Dp` | `20.dp` | Largeur active de la bande de bord lorsque `BackGestureRegion.LeadingEdge` est actif.
`threshold` | `Float?` | `null` | Fraction de validation personnalisée dans `0f..1f`.
`flingVelocity` | `Float` | `450f` | Vitesse (dp/s) validant la fermeture même sous `threshold`.
`cancelVelocity` | `Float` | `150f` | Vitesse opposée (dp/s) annulant la fermeture même au-delà de `threshold`.
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | Zone de repli (`Anywhere`, `LeadingEdge` ou `HandleOnly`).
`canStartGesture` | `((Offset, IntSize, SwipeDirection, PointerType) -> Boolean)?` | `null` | Prédicat personnalisé de démarrage recevant la position d'appui, la taille de l'hôte, la direction résolue et le type de pointeur (Touch/Mouse/Stylus).
`shouldCommit` | `((SwipeRelease) -> Boolean)?` | `null` | Prédicat personnalisé de validation au relâchement recevant `SwipeRelease(fraction, velocityDpPerSecond)`.
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | Rappel de cycle de vie du geste par modificateur (`Started`, `ThresholdReached`, `ThresholdRetreated`, `WillCommit`, `WillCancel`).
`scrollHandoff` | `OpalusScrollHandoff?` | `null` | Remplace la politique de relais de défilement vertical (`AtRestOnly`, `Continuous` ou `Disabled`).
`canStartGesture` | `((Offset, IntSize, SwipeDirection) -> Boolean)?` | `null` | Prédicat de démarrage sensible à la direction, appliqué aux glissements directs et au relais de défilement.

### Contrôle de zones & relais de défilement (`excludeSwipeBack`, `swipeBackHandle`, `opalusScrollHandoff`)

Modificateur / Type | Signature / Valeurs | Description
---|---|---
`Modifier.excludeSwipeBack` | `(enabled: Boolean = true, directions: Set<SwipeDirection>? = null)` | Exclut la zone tactile du retour gestuel. `directions` permet de bloquer uniquement certains axes. Toujours prioritaire sur `swipeBackHandle`.
`Modifier.swipeBackHandle` | `(enabled: Boolean = true, directions: Set<SwipeDirection>? = null)` | Définit une poignée explicite. Requis sous `BackGestureRegion.HandleOnly` et autorisé hors bordure sous `LeadingEdge`.
`Modifier.opalusScrollHandoff` | `(policy: OpalusScrollHandoff)` | Remplace la politique de relais sur un conteneur défilant précis (le plus interne l'emporte).
`OpalusScrollHandoff` | `AtRestOnly` · `Continuous` · `Disabled` | `AtRestOnly` (par défaut) : relais uniquement si le défilement démarre au bord ; `Continuous` : relais fluide dès que le bord est atteint et retour au défilement si ramené à `0` ; `Disabled` : aucun relais depuis la liste.

> `OpalusNavStack` expose également `backGestureRegion`, `scrollHandoff` et `canStartGesture` et les transmet à `Modifier.opalusSwipeBack`.

## 2. Transfert de transition (`opalusTransitionHandoff` & `rememberOpalusMovableLayer`)

Le transfert de transition permet à l'utilisateur de faire glisser une route plein écran (comme un lecteur vidéo ou un écran d'appel) directement hors d'`OpalusTransitionHost` et de la lancer le long d'une **courbe d'Hermite cubique héritant de la vitesse** (`handoffFrame` / `animateHandoff`) vers un mini-lecteur Picture-in-Picture ou un dock flottant — sans recréer le sous-arbre Compose actif lorsqu'il est associé à `rememberOpalusMovableLayer` !

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionHandoff&amp;lang=fr" title="Démo PiP de transfert de transition" loading="lazy"></iframe></div>

### API `Modifier.opalusTransitionHandoff` et `HandoffFlight`

Symbole / Paramètre | Type | Défaut | Description
---|---|---|---
`claim` | `(HandoffDrag) -> Boolean` | Requis | Décide si ce glissement doit être revendiqué pour le transfert (s'exécute avant `opalusSwipeBack`).
`drag` | `(HandoffDrag) -> HandoffPose` | `{ HandoffPose(it.displacement) }` | Associe l'état de glissement en direct (`displacement`, `hostSize`, `velocity`) à `HandoffPose(offset, scale, alpha)`.
`release` | `(HandoffDrag) -> HandoffTarget?` | Requis | Retournez un `HandoffTarget(pose, durationMillis, inheritVelocity, onReached)` pour voler vers le dock, ou `null` pour revenir par ressort.
`handoffFrame` / `animateHandoff` | Pur / `suspend fun` | `durationMillis = 300` | Courbe de vol d'Hermite cubique conservant la vitesse initiale de relâchement (px/s) avec dérivée finale nulle.
`rememberOpalusMovableLayer` | `<K : Any> (initial: K, content) -> OpalusMovableLayer<K>` | — | Enveloppe `movableContentOf` afin qu'un même sous-arbre Compose vivant puisse se déplacer proprement entre `Slot(Route)` et `Slot(PiP)` via `moveTo(destination)`.
