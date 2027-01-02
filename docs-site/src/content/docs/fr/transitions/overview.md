---
title: "Aperçu des transitions et animations"
description: "Vue d’ensemble des 17 transitions de page intégrées d’Opalus UI Compose, du DSL personnalisé, des gestes interactifs, du morphing depuis la source et du pont Navigation 3."
---

Opalus UI Compose intègre un moteur de transitions de navigation indépendant du routeur et accéléré par GPU dans `opalus-ui-core` (`io.github.opalusui.opalus.ui.animation` et `io.github.opalusui.opalus.ui.navigation`), associé au pont officiel Jetpack Navigation 3 (`opalus-ui-adapter-nav3`). Chaque transition s’exécute directement sur `graphicsLayer` avec zéro recomposition par image, interruption gestuelle en plein vol et physique fidèle à iOS / Material 3.

## Terrain d’essai interactif des 17 préréglages

Basculez entre les 17 préréglages `OpalusPageTransitions` ci-dessous, activez le ralenti **3×** pour observer les courbes et le morphing des coins, et balayez directement dans l’aperçu pour tester le retour interactif.

<div class="compose-demo" style="height: 540px"><iframe src="../../../compose/index.html?id=transitionOverview&amp;lang=fr" title="All 17 Opalus Page Transitions" loading="lazy"></iframe></div>

## Architecture système en un coup d’œil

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

Pour approfondir la réconciliation `LayerRecord`, la machine à états `TransitionPhase`, le routage des gestes et `OpalusNavDisplay`, consultez [Architecture système et pont Nav3](../architecture/).

## Matrice complète des 17 préréglages

Préréglage (`OpalusPageTransitions.*`) | Enum `Effect` | Courbe / Ressort | Balayage par défaut | Morph source | Cas d’usage idéal
---|---|---|---|---|---
`Ios.Push` | `Effect.IosPush` | Décroissance exp. 400 ms (`τ=61ms`), parallaxe `0.30f`, coin `28.dp` | `SwipeDirection.End` (`Anywhere`) | Non | Navigation hiérarchique iOS standard
`Ios.PushLeadingEdge` | `Effect.IosPush` | Identique à `Ios.Push` | `SwipeDirection.End` (`LeadingEdge`) | Non | Écrans avec carrousels horizontaux ou pagers
`Ios.Zoom` | `Effect.IosZoom` | Ressort 360 ms (`k=361, ζ=1.0`), pan 2D + pinch + reprise | `SwipeDirection.Down` + End + Pinch | **Oui** | Expansion carte héros / photo / galerie iOS 18+
`Ios.FullScreenCover` | `Effect.Slide` | Ressort 420 ms (`k=522.35, ζ=1.0`), voile 18 % | `SwipeDirection.Down` | Non | Modale plein écran iOS
`Material3.ContainerTransform` | `Effect.ContainerTransform` | Ressort critique 480 ms (coin `28.dp`) | `SwipeDirection.End` | **Oui** | Morphing carte/FAB Material 3 vers plein écran
`Material3.SharedAxisX` | `Effect.MaterialSharedAxisX` | Ressort 460 ms, décalage X `36.dp`, fondu smoothstep | `SwipeDirection.End` | Non | Étapes horizontales / accueil
`Material3.SharedAxisY` | `Effect.MaterialSharedAxisY` | Ressort 460 ms, décalage Y `36.dp`, fondu smoothstep | `SwipeDirection.End` | Non | Navigation hiérarchique verticale
`Material3.SharedAxisZ` | `Effect.MaterialSharedAxisZ` | Ressort 460 ms, `1.08x` sortant / `0.90x` entrant | `SwipeDirection.End` | Non | Zoom parent-enfant en profondeur
`Material3.FadeThrough` | `Effect.MaterialFadeThrough` | Ressort 460 ms, fondu séquentiel + échelle `0.92x -> 1.0x` | `SwipeDirection.End` | Non | Destinations indépendantes (onglets)
`Material3.Fade` | `Effect.MaterialFade` | 200 ms entrée / 80 ms sortie, `0.80x -> 1.0x` | `SwipeDirection.End` | Non | Dialogues ou superpositions légères
`HorizontalDepthPush` | `Effect.DepthPush` | Ressort 420 ms, fond `0.93x`, parallaxe `0.12f` | `SwipeDirection.End` | Non | Empilement horizontal avec profondeur
`VerticalDepthPush` | `Effect.BottomPush` | Ressort 420 ms, fond `0.96x`, parallaxe `0.22f` | `SwipeDirection.Down` | Non | Feuille verticale avec effet de profondeur
`CardExpansion` | `Effect.CardLift` | Ressort rebondissant 420 ms (`bounce=0.14`), repli `56.dp` | `SwipeDirection.Down` | **Oui** | Expansion de carte ludique à rebond
`BlurCrossfade` | `Effect.SoftFocus` | Ressort 420 ms, flou GPU `12.dp` / `14.dp` | `SwipeDirection.End` | Non | Transitions douces sur verre et médias
`VerticalFadeThrough` | `Effect.DesktopVertical` | Ressort 420 ms, fondu séquentiel + décalage `24.dp` | `SwipeDirection.End` | Non | Changement discret de contenu bureau/tablette
`Crossfade` | `Effect.Fade` | Fondu croisé 280 ms | `SwipeDirection.End` | Non | Fondu minimal d’opacité
`None` | `Effect.None` | 0 ms instantané | Désactivé | Non | Mouvement réduit / saut instantané

## Plan de la documentation

- **[Architecture système et pont Nav3](../architecture/)** : Schémas, machine à états, `OpalusTransitionHost`, `OpalusNavDisplay` et `transitionSpec`.
- **[Créer des transitions personnalisées (Guide DSL)](../custom-transitions/)** : Tutoriel en 7 étapes sur `opalusTransition {}`, `OpalusLayerScope`, `OpalusTransitionRenderer` et recettes prêtes à l’emploi.
- **[Transitions iOS](../ios-transitions/)** : `Ios.Push`, `Ios.PushLeadingEdge`, `Ios.Zoom`, `Ios.FullScreenCover` et tables complètes de paramètres.
- **[Transitions Material 3](../material3-transitions/)** : `ContainerTransform`, `SharedAxisX/Y/Z`, `FadeThrough`, `Fade`.
- **[Transitions profondeur, flou, carte et utilitaires](../depth-and-utility-transitions/)** : `HorizontalDepthPush`, `VerticalDepthPush`, `CardExpansion`, `BlurCrossfade`, `VerticalFadeThrough`, `Crossfade`, `None`.
- **[Gestes interactifs, morphing source et transfert](../gestures-and-handoff/)** : `opalusSwipeBack`, `excludeSwipeBack`, `OpalusBackGestureEvent`, `opalusTransitionHandoff`, `rememberOpalusMovableLayer`.
