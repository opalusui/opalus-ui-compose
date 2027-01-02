---
title: "Transitions iOS"
description: "Démos Compose WebAssembly en direct et référence complète des paramètres pour Ios.Push, Ios.PushLeadingEdge, Ios.Zoom et Ios.FullScreenCover."
---

Les quatre préréglages iOS sous `OpalusPageTransitions.Ios` reproduisent fidèlement la physique UIKit / SwiftUI, les courbes d’assombrissement, les rayons de coins continus et le ressenti gestuel sur Android, iOS, Desktop et WebAssembly.

## 1. `OpalusPageTransitions.Ios.Push`

- **Physique** : `Effect.IosPush`, décroissance exponentielle `400ms` (`OpalusMotionCurves.IosPush`, `τ = 61ms`), `parallax = 0.30f`, `cornerRadius = 28.dp`, `backgroundAlpha = 0.10f`, `shadowElevation = 24.dp`, `BackGestureRegion.Anywhere`, `GestureReference.MovingLayer`.
- **Usage** : Navigation hiérarchique standard avec retour par balayage depuis n’importe où sur l’écran.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosPush&amp;lang=fr" title="OpalusPageTransitions.Ios.Push" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.Ios.PushLeadingEdge`

- **Physique** : Mouvement identique à `Ios.Push`, limité à `BackGestureRegion.LeadingEdge` (bande de bord de `20.dp` par défaut).
- **Usage** : Écrans contenant un `HorizontalPager`, un carrousel horizontal ou une carte interactive.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosPushLeadingEdge&amp;lang=fr" title="OpalusPageTransitions.Ios.PushLeadingEdge" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.Ios.Zoom`

- **Physique** : `Effect.IosZoom`, ressort de vol à amortissement critique `360ms` (`k=361, ζ=1.0`), morphing de coin `28.dp`, voile `15%`, recul d’arrière-plan `0.914x`, **glisser libre 2D + balayage latéral + pincement à deux doigts**, **transfert fluide en haut de liste** et **reprise en plein vol**.
- **Morphing depuis la source** : Ajoutez `Modifier.opalusMatchedTransitionSource(id, cornerRadius, containerColor)` sur la carte source, passez `sourceId = id` à `OpalusTransitionEntry` (ou `OpalusNav3Metadata.transition`) et marquez l’image héros avec `Modifier.opalusZoomAlignmentTarget()`.

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionIosZoom&amp;lang=fr" title="OpalusPageTransitions.Ios.Zoom" loading="lazy"></iframe></div>

```kotlin
// 1. Carte source dans la liste ou la grille
Card(
    modifier = Modifier
        .opalusMatchedTransitionSource(
            id = "album-${album.id}",
            cornerRadius = 16.dp,
            containerColor = album.accentColor,
        )
        .opalusTransitionClickable { onOpen(album) }
) { AlbumCover(album) }

// 2. Page de détail avec alignement du visuel héros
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

- **Physique** : `Effect.Slide`, `SwipeDirection.Down`, `420ms` `OpalusMotionSprings.Standard`, `backgroundAlpha = 0.18f`, `foregroundAlpha = 0f` (montée opaque sans fondu du premier plan).
- **Usage** : Éditeurs plein écran modaux, écrans de connexion ou lecteurs multimédias de style iOS.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosFullScreenCover&amp;lang=fr" title="OpalusPageTransitions.Ios.FullScreenCover" loading="lazy"></iframe></div>

## Référence complète des paramètres `OpalusPageTransition` et Zoom

Paramètre | Type | Par défaut | Description
---|---|---|---
`effect` | `OpalusPageTransition.Effect` | `Effect.Slide` | Mode du moteur de rendu (`Slide`, `IosPush`, `IosZoom`, `DepthPush`, `BottomPush`, `SoftFocus`, `CardLift`, `DesktopVertical`, `ContainerTransform`, `MaterialSharedAxisX/Y/Z`, `MaterialFadeThrough`, `MaterialFade`, `Fade`, `None`).
`direction` | `SwipeDirection` | `SwipeDirection.End` | Axe principal du geste (`End`, `Start`, `Down`, `Up`).
`durationMillis` / `exitDurationMillis` | `Int` / `Int?` | `350` / `null` | Durées de référence en millisecondes.
`enterEasing` / `exitEasing` | `Easing` | `FastOutSlowInEasing` | Courbes d’accélération pour les effets tween.
`parallax` | `Float` | `0.28f` | Ratio de déplacement parallaxe de la page recouverte.
`backgroundScale` / `foregroundScale` | `Float` | `1f` | Échelles cible (fond) et initiale (premier plan).
`backgroundAlpha` / `darkBackgroundAlpha` | `Float` / `Float?` | `0.15f` / `null` | Opacité du voile d’assombrissement en modes clair et sombre.
`foregroundAlpha` | `Float` | `0f` | Opacité initiale du premier plan à `progress = 0f`.
`cornerRadius` / `backgroundCornerRadius` | `Dp` | `0.dp` | Rayon d’arrondi dynamique pendant la transition.
`blurRadius` / `backgroundBlurRadius` | `Dp` | `0.dp` | Flou GPU maximal (`BlurCrossfade`).
`shadowElevation` | `Dp` | `0.dp` | Profondeur d’ombre portée sur le bord glissant.
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | `Anywhere` ou `LeadingEdge`.
`useSpring` / `springBounce` | `Boolean` / `Float` | `false` / `0f` | Active la physique à ressort et son taux de rebond.
`zoomOptions` | `OpalusZoomTransitionOptions` | Défaut | Drapeaux fins du Zoom (`allowDrag`, `allowBackSwipe`, `allowPinch`, `coveredPageScale`, `recedeCoveredPage`).
`zoomPhysics` | `OpalusZoomDismissPhysics` | Défaut | Seuils fins de fermeture Zoom (`panScaleFactor`, `dismissScaleThreshold`, `pinchDismissScale`, `velocityThresholdDpPerSec`, `springStiffness`, `springDampingRatio`).
`scaleCoveredPage` | `Boolean` | `true` | Autorise ou bloque la mise à l’échelle de l’arrière-plan.
