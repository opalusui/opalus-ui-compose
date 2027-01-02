---
title: "Transitions de profondeur, flou, carte et utilitaires"
description: "Démos Compose WebAssembly interactives et paramètres physiques complets pour HorizontalDepthPush, VerticalDepthPush, CardExpansion, BlurCrossfade, VerticalFadeThrough, Crossfade et None."
---

Au-delà des modèles propres à iOS et Material 3, `OpalusPageTransitions` propose 7 transitions expressives de profondeur, de flou optique, d'expansion de carte à ressort, de bureau et utilitaires.

## 1. `OpalusPageTransitions.HorizontalDepthPush`

- **Physique** : `Effect.DepthPush`, ressort `420ms`, `parallax = 0.12f`, `backgroundScale = 0.93f`, `cornerRadius = 26.dp`, `backgroundCornerRadius = 22.dp`, voile `18%` clair / `40%` sombre, `SwipeDirection.End`.
- **Cas d'usage** : applications éditoriales ou à cartes superposées où la page recouverte recule en douceur dans la profondeur 3D.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionHorizontalDepthPush&amp;lang=fr" title="OpalusPageTransitions.HorizontalDepthPush" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.VerticalDepthPush`

- **Physique** : `Effect.BottomPush`, ressort `420ms`, `SwipeDirection.Down`, `parallax = 0.22f`, `backgroundScale = 0.96f`, `cornerRadius = 26.dp`, `backgroundCornerRadius = 18.dp`, voile `18%` clair / `40%` sombre.
- **Cas d'usage** : feuilles modales montantes qui réduisent subtilement la carte d'application sous-jacente (esthétique de pile de feuilles iOS).

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionVerticalDepthPush&amp;lang=fr" title="OpalusPageTransitions.VerticalDepthPush" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.CardExpansion`

- **Physique** : `Effect.CardLift`, ressort rebondissant `420ms` (`bounce = 0.14f`), `backgroundScale = 0.95f`, `cornerRadius = 28.dp`, `backgroundCornerRadius = 18.dp`, voile `14%` clair / `23%` sombre, `SwipeDirection.Down`. Prend en charge `opalusMatchedTransitionSource` (repli vers une élévation de `56.dp` + échelle `0.92x`).
- **Cas d'usage** : expansion de carte rebondissante et expressive pour les fils d'actualité, lecteurs musicaux et fiches produits.

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionCardExpansion&amp;lang=fr" title="OpalusPageTransitions.CardExpansion" loading="lazy"></iframe></div>

## 4. `OpalusPageTransitions.BlurCrossfade`

- **Physique** : `Effect.SoftFocus`, ressort `420ms`, `blurRadius = 12.dp` (premier plan), `backgroundBlurRadius = 14.dp` (page recouverte), `foregroundScale = 1.025f`, `RenderEffect` GPU borné.
- **Cas d'usage** : transitions optiques à mise au point douce s'accordant naturellement avec les surfaces Liquid Glass d'Opalus.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionBlurCrossfade&amp;lang=fr" title="OpalusPageTransitions.BlurCrossfade" loading="lazy"></iframe></div>

## 5. `OpalusPageTransitions.VerticalFadeThrough`

- **Physique** : `Effect.DesktopVertical`, ressort `420ms`, fondu séquentiel accompagné d'un micro-décalage vertical discret de `24.dp`. Préserve proprement l'état de défilement de la page recouverte lors du retour.
- **Cas d'usage** : espaces de travail bureau, web et tablette où un glissement horizontal pleine largeur paraîtrait excessif.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionVerticalFadeThrough&amp;lang=fr" title="OpalusPageTransitions.VerticalFadeThrough" loading="lazy"></iframe></div>

## 6. `OpalusPageTransitions.Crossfade`

- **Physique** : `Effect.Fade`, fondu croisé linéaire de `280ms`.
- **Cas d'usage** : fondu d'opacité neutre et épuré avec une distraction spatiale minimale.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionCrossfade&amp;lang=fr" title="OpalusPageTransitions.Crossfade" loading="lazy"></iframe></div>

## 7. `OpalusPageTransitions.None`

- **Physique** : `Effect.None`, coupe instantanée `0ms` (aucun mouvement).
- **Cas d'usage** : mode d'accessibilité à mouvement réduit, tests UI automatisés ou bascules de routes instantanées.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionNone&amp;lang=fr" title="OpalusPageTransitions.None" loading="lazy"></iframe></div>
