---
title: Système Liquid Glass
description: Pipeline de rendu optique, LiquidTheme, variantes de matériau, niveaux de qualité, fusion métaballe et préchauffage automatique des shaders.
---

Le système Liquid Glass anime toutes les surfaces optiques, boutons, barres de navigation, fenêtres contextuelles et gouttelettes de `opalus-ui-liquid`. Il combine échantillonnage d’arrière-plan en temps réel, réfraction GPU SDF, dispersion chromatique, physique à ressort à amortissement critique et préchauffage automatique des shaders sans empreinte visible.

## Pipeline de rendu optique

1. **Capture d’arrière-plan en direct (`LiquidBackdropBox` / `Modifier.layerBackdrop`)** : Enregistre le fond d’écran ou le contenu défilant sous-jacent dans une couche `Backdrop` partagée et la diffuse implicitement via `LocalLiquidBackdrop` (ou `ProvideLiquidBackdrop`).
2. **Réfraction par lentille convexe 3D** : Échantillonne l’arrière-plan à travers une lentille SDF pilotée par `refractionHeight`, `refractionAmount` et `depthEffect`, complétée par la dispersion chromatique, un biseau spéculaire diagonal à 45° et un éclat de ménisque supérieur.
3. **Découpe zéro effet fantôme (`ClipOp.Difference`)** : Dans des composants comme [LiquidTabBar](../../components/liquid-tab-bar/), les libellés inactifs sont évidés par découpe géométrique inversée tandis que la lentille active grossit la couche active hors écran, supprimant tout dédoublement grisâtre.
4. **Fusion fluide métaballe** : [LiquidMetaballContainer](../../components/liquid-metaball-container/), `Modifier.liquidMetaballHost` et `Modifier.liquidMetaball` réalisent une union fluide C∞ SDF indépendante de l’ordre avec régulation des normales anti-gonflement et regroupement spatial Union-Find (`spacing`, `unionId`). Les lambdas `offset` / `scale` / `alpha` sans nouvelle mise en page maintiennent le glisser à 120 ips.

<div class="compose-demo" style="height: 300px"><iframe src="../../../compose/index.html?id=LiquidBackdropBox&amp;lang=fr" title="LiquidBackdropBox" loading="lazy"></iframe></div>

## Environnement racine `LiquidTheme`

Placez `LiquidTheme` à la racine de votre application pour propager les jetons de couleur, options d’accessibilité, tailles de contrôle, typographie, qualité de rendu, préchauffage automatique et haptique native à toute la hiérarchie.

Paramètre | Type | Par défaut | Description
---|---|---|---
`isDark` | `Boolean` | `isSystemInDarkTheme()` | Bascule entre les palettes optiques claire et sombre iOS 26/27.
`colorScheme` | `LiquidColorScheme` | `light()` / `dark()` | Jetons sémantiques : `accent`, `destructive`, `success`, `glassSurface`, `glassClearSurface`, `glassProminentSurface`, `glassSolidFallback`, `glassBorder`, `glassHighlight`, `onGlass`, `controlTrack`, `controlThumb`.
`accessibility` | `LiquidAccessibility` | `LiquidAccessibility()` | Active le repli opaque WCAG `reduceTransparency` et les bordures `increaseContrast`.
`controlSize` | `LiquidControlSize` | `Regular` | Échelle de sous-arbre alignée sur `.controlSize(_:)` de SwiftUI : `Mini`, `Small`, `Regular`, `Large`, `ExtraLarge`.
`fontFamily` | `FontFamily?` | `null` | Par défaut `rememberLiquidAppleFontFamily()`, embarquant **Inter v4.1** (licence SIL OFL 1.1) aux proportions proches de SF Pro.
`glassOpticsOverride` | `LiquidGlassOptics?` | `null` | Surcharge optique globale optionnelle appliquée aux surfaces du sous-arbre.
`onSensoryFeedback` | `(LiquidSensoryFeedback) -> Unit` | `{}` | Rappel historique invoqué en parallèle du moteur haptique natif.
`backdrop` | `Backdrop?` | `null` | `Backdrop` partagé optionnel, habituellement fourni par `LiquidBackdropBox`.
`renderQuality` | `LiquidRenderQuality` | Hérité (`Liquid`) | Sélectionne le niveau optique `Liquid`, `Frosted` ou `Solid`.
`prewarmShaders` | `Boolean` | `true` | Monte automatiquement `LiquidGlassPrewarm` sans empreinte visible une fois par processus.
`hapticsPolicy` | `LiquidHapticsPolicy` | `AppleNative` | Contrôle le routage haptique natif iOS Taptic Engine / Android View. Voir [Système haptique natif](../haptics/).

```kotlin
LiquidTheme(
    isDark = isSystemInDarkTheme(),
    colorScheme = LiquidColorSchemeDefaults.dark(accent = Color(0xFF0A84FF)),
    accessibility = LiquidAccessibility(reduceTransparency = false, increaseContrast = false),
    controlSize = LiquidControlSize.Regular,
    renderQuality = LiquidRenderQuality.Liquid,
    prewarmShaders = true,
    hapticsPolicy = LiquidHapticsPolicy.AppleNative
) {
    LiquidBackdropBox(
        modifier = Modifier.fillMaxSize(),
        background = { MyWallpaper() }
    ) {
        AppContent()
    }
}
```

## Variantes de matériau et optique

Chaque [LiquidGlassSurface](../../components/liquid-glass-surface/) est stylisée via `LiquidGlassStyle`, combinant `LiquidGlassVariant` et `LiquidGlassOptics` (`blurRadius`, `refractionHeight`, `refractionAmount`, `depthEffect`, `chromaticAberration`, `adaptiveLuminance`, `highlightAlpha`, `shadowRadius`, `shadowAlpha`, `innerShadowRadius`, `borderWidth`).

Variante | Préréglage | Usage
---|---|---
`Regular` | `LiquidGlassDefaults.regular()` | Matériau translucide adaptatif standard pour contrôles, barres flottantes, menus et popovers.
`Clear` | `LiquidGlassDefaults.clear(dimmingScrim)` | Verre très transparent pour contrôles compacts sur photos ou vidéos ; `dimmingScrim` améliore la lisibilité.
`Solid` | `LiquidGlassDefaults.solid()` | Surface de contenu iOS 100 % opaque — valeur par défaut pour `LiquidList`, formulaires et cartes selon les HIG iOS 26.
`Identity` | `LiquidGlassDefaults.identity()` | Variante transparente transparente au passage pour désactivation conditionnelle.

Des fabriques supplémentaires incluent `LiquidGlassDefaults.prominent(accentColor)` pour les actions principales et `LiquidGlassDefaults.frosted()` pour un flou doux. Lorsque `accessibility.reduceTransparency = true`, les surfaces basculent automatiquement sur `solidFallbackColor` (ou `colorScheme.glassSolidFallback`).

## Trois niveaux de qualité de rendu (`LiquidRenderQuality`)

`LiquidRenderQuality` n’ajuste **que le coût optique** — les gestes, la physique à ressort et la mise en page restent identiques sur les trois niveaux.

Niveau | `usesBackdrop` | Comportement optique
---|---|---
`Liquid` *(ex-`Ultra`)* | `true` | Réfraction complète de l’arrière-plan, aberration chromatique, ombre interne, biseau spéculaire et fusion métaballe.
`Frosted` | `true` | Flou demi-résolution (`8.dp..12.dp`) sans réfraction, dispersion ni fusion métaballe ; voile translucide nacré/graphite.
`Solid` | `false` | Remplissages 100 % opaques sans capture d’arrière-plan ni ombres de verre.

Surchargez la qualité pour un sous-arbre avec `ProvideLiquidRenderQuality` :

```kotlin
ProvideLiquidRenderQuality(LiquidRenderQuality.Frosted) {
    SettingsCard()
}
```

<div class="compose-demo" style="height: 280px"><iframe src="../../../compose/index.html?id=ProvideLiquidRenderQuality&amp;lang=fr" title="ProvideLiquidRenderQuality" loading="lazy"></iframe></div>

## Préchauffage automatique des shaders (`LiquidGlassPrewarm`)

Par défaut, `LiquidTheme(prewarmShaders = true)` exécute `LiquidGlassPrewarm` **une seule fois par processus** :

- **Empreinte invisible (`alpha = 1f` hors coin)** : Dessine à `alpha = 1f` en `(-width + 1, -height + 1)` afin qu’un seul pixel touche la zone visible — empêchant Skia d’écarter le rendu tout en restant totalement invisible.
- **Préchauffage échelonné en 4 pipelines** : Compile (1) le shader réfractif chromatique `Liquid`, (2) le shader lentille `Liquid` sans dispersion, (3) le pipeline flou `LiquidGlassVariant.Frosted` et (4) `Brush.radialGradient` + `Solid` / `CurvedCapsule` / `LiquidMetaballShader`.
- **Démontage automatique** : Se retire automatiquement dès la fin de toutes les étapes.

<div class="compose-demo" style="height: 280px"><iframe src="../../../compose/index.html?id=LiquidGlassPrewarm&amp;lang=fr" title="LiquidGlassPrewarm" loading="lazy"></iframe></div>

### Bonnes pratiques et pièges à éviter

- **Évitez l’échantillonnage récursif** : Ne placez jamais une surface de verre à l’intérieur de son propre sous-arbre `Modifier.layerBackdrop(backdrop)`.
- **Utilisez `Solid` pour les couches de contenu** : Conformément aux HIG iOS 26, gardez les longues listes et cartes denses opaques (`LiquidGlassDefaults.solid()`) et réservez `Regular` / `Clear` à la navigation et aux contrôles flottants.
- **Continuité d’ombre lors du morphing** : `LiquidPopover` et `LiquidMenu` utilisent `CompositingStrategy.ModulateAlpha` et une rampe continue d’élévation d’ombre pour éviter toute découpe carrée pendant l’animation.
