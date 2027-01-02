---
title: Opalus UI Compose
description: Système de design Material You et boîte à outils multiplateforme Liquid Glass iOS 26/27 pour Compose Multiplatform.
---

Opalus UI Compose réunit l’ergonomie de Material Design 3 et l’optique fluide des Apple Human Interface Guidelines. Conçu en pur Kotlin Multiplatform avec accélération matérielle SkSL, chaque exemple interactif ci-dessous exécute le véritable composant Compose dans une démo WebAssembly précompilée.

Basculez entre **Liquid**, **Frosted** et **Solid**, puis sélectionnez une pastille pour comparer les arrière-plans.

<div class="compose-demo" style="height: 260px"><iframe src="../compose/index.html?id=button&amp;lang=fr" title="LiquidButton" loading="lazy"></iframe></div>

```kotlin
var count by remember { mutableIntStateOf(0) }
LiquidButton(onClick = { count++ }) {
    Text("Appuyé $count fois")
}
```

## Aperçu des modules

Module | Étiquette | Description
---|---|---
`opalus-ui-liquid` | `iOS 27 HIG` | Suite complète de contrôles Liquid Glass, barre d’onglets suspendue avec grossissement par triple lentille, découpe anti-fantôme `ClipOp.Difference`, 3 niveaux de qualité de rendu, préchauffage automatique des shaders et haptique native `AppleNative`.
**Liquid Metaball Group** | `iOS 27` | Fusion fluide de gouttelettes par état et modificateur alignée sur `GlassEffectContainer` de SwiftUI, avec union fluide C∞ SDF indépendante de l’ordre, régulation des normales anti-gonflement et regroupement spatial Union-Find.
`opalus-ui-core` | `Async Surface` | Architecture de dialogues modaux pilotée par coroutines (`SurfaceHost` / `useSurface()`). Élimine la remontée d’état et le code répétitif `remember { mutableStateOf }` pour les alertes, confirmations et slots typés.

## Piliers architecturaux

### 01 · Zéro effet fantôme
Utilise une découpe géométrique inversée (`ClipOp.Difference`) pour éliminer tout chevauchement de libellés lorsque la gouttelette de verre translucide glisse au-dessus des onglets.

### 02 · Lentille optique 3D
Réfraction physique en temps réel, grossissement de ménisque, biseau spéculaire diagonal à 45° et dispersion par aberration chromatique au-dessus des arrière-plans défilants.

### 03 · Physique amortie
Suivi précis de la vélocité et animations à ressort à amortissement critique avec étirement, compression et dépassement élastique aux bornes.

### 04 · Haptique native et 3 niveaux de qualité
Moteur iOS UIKit Taptic Engine intégré et `View.performHapticFeedback` Android sans permission (`AppleNative` par défaut), associés aux niveaux `Liquid` / `Frosted` / `Solid` et au préchauffage automatique des shaders une fois par processus.

## Navigation rapide

- [Installation et configuration Gradle](./installation/) — Kotlin `2.5.0`, Compose Multiplatform `1.13.0` et matrice de compatibilité sur 5 plateformes.
- [Système Liquid Glass](./guides/liquid-glass/) — `LiquidTheme`, `LiquidBackdropBox`, pipeline optique, `LiquidGlassVariant`, `LiquidRenderQuality` et `LiquidGlassPrewarm`.
- [Système haptique natif](./guides/haptics/) — `Weight` / `Flexibility` / `intensity` SwiftUI 17+, les 30 correspondances `LiquidHapticSource` et `Modifier.liquidSensoryFeedback`.
- [Coins concentriques et effets de bord de défilement](./guides/layout-effects/) — `ConcentricRoundedShape` et `Modifier.liquidScrollEdgeEffect`.
- [Dialogues asynchrones et SurfaceHost](./guides/surface-dialogs/) — `SurfaceHost`, `useSurface()`, `controller.dialogs` et slots Material 3.
- [Aperçu des composants](./components/buttons-and-actions/) — Parcourir les 47 composants répartis en 8 catégories fonctionnelles.
- **[Transitions et animations](./transitions/overview/)** — 17 transitions intégrées iOS, Material 3, profondeur, flou et expansion de carte, DSL personnalisé `opalusTransition {}`, gestes interactifs et pont Jetpack Navigation 3 (`OpalusNavDisplay`).
