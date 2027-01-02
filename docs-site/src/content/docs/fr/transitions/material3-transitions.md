---
title: "Transitions Material 3"
description: "Démos Compose WebAssembly interactives et spécifications complètes des 6 modèles de mouvement Material 3 : ContainerTransform, SharedAxisX/Y/Z, FadeThrough et Fade."
---

`OpalusPageTransitions.Material3` implémente les quatre modèles de transition canoniques de Material Design 3 (6 préréglages au total), enrichis par les ressorts à amortissement critique d'Opalus, la composition hors écran anti-flash et le retour par glissement interactif.

## 1. `OpalusPageTransitions.Material3.ContainerTransform`

- **Mouvement** : `Effect.ContainerTransform`, ressort à amortissement critique de `480ms` (`bounce = 0f`), morphing d'angle `28.dp`, voile `13%` en mode clair / `21%` en mode sombre.
- **Morphing source + repli** : lorsque `sourceId` correspond à un `Modifier.opalusMatchedTransitionSource`, le conteneur se déploie directement depuis la carte ; si aucune ancre n'est présente ou qu'elle est hors écran, la transition se replie proprement vers une révélation d'élévation `0.86x` / `24.dp`.

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionM3ContainerTransform&amp;lang=fr" title="OpalusPageTransitions.Material3.ContainerTransform" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.Material3.SharedAxisX`

- **Mouvement** : `Effect.MaterialSharedAxisX`, ressort `460ms`, déplacement horizontal de `36.dp` le long de l'axe X avec fondu enchaîné asymétrique smoothstep (la page sortante disparaît dans les premiers 35 %, la page entrante apparaît sur les 65 % restants sans aucun flash blanc intermédiaire).
- **Cas d'usage** : parcours horizontaux entre vues de même niveau tels que les assistants d'accueil, les étapes guidées et les vues sœurs.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisX&amp;lang=fr" title="OpalusPageTransitions.Material3.SharedAxisX" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.Material3.SharedAxisY`

- **Mouvement** : `Effect.MaterialSharedAxisY`, ressort `460ms`, déplacement vertical de `36.dp` le long de l'axe Y avec fondu croisé smoothstep synchronisé.
- **Cas d'usage** : transitions verticales liste-vers-détail ou navigations hiérarchiques empilées.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisY&amp;lang=fr" title="OpalusPageTransitions.Material3.SharedAxisY" loading="lazy"></iframe></div>

## 4. `OpalusPageTransitions.Material3.SharedAxisZ`

- **Mouvement** : `Effect.MaterialSharedAxisZ`, ressort `460ms` ; la vue sortante passe de `1.0x -> 1.08x` tandis que la vue entrante passe de `0.90x -> 1.0x` le long de l'axe de profondeur Z.
- **Cas d'usage** : transitions parent-vers-enfant sans biais spatial directionnel (par exemple Réglages -> Sous-page).

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisZ&amp;lang=fr" title="OpalusPageTransitions.Material3.SharedAxisZ" loading="lazy"></iframe></div>

## 5. `OpalusPageTransitions.Material3.FadeThrough`

- **Mouvement** : `Effect.MaterialFadeThrough`, ressort `460ms` ; la vue sortante se réduit légèrement à `0.96x` en disparaissant, puis la vue entrante grandit de `0.92x -> 1.0x` en apparaissant.
- **Cas d'usage** : bascule entre destinations de premier niveau indépendantes (barre inférieure ou rail de navigation).

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3FadeThrough&amp;lang=fr" title="OpalusPageTransitions.Material3.FadeThrough" loading="lazy"></iframe></div>

## 6. `OpalusPageTransitions.Material3.Fade`

- **Mouvement** : `Effect.MaterialFade`, `200ms` à l'entrée / `80ms` à la sortie ; fondu Material 3 en deux temps où l'opacité de la surface apparaît rapidement tandis que le contenu grandit en douceur de `0.80x -> 1.0x`.
- **Cas d'usage** : surfaces transitoires rapides, inspecteurs flottants ou boîtes de dialogue légères.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3Fade&amp;lang=fr" title="OpalusPageTransitions.Material3.Fade" loading="lazy"></iframe></div>

## Exemple d'utilisation

```kotlin
OpalusTransitionHost(
    entries = entries,
    onBack = onBack,
    transition = OpalusPageTransitions.Material3.SharedAxisX,
    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
)
```
