---
title: "Aperçu : Effets de verre"
---

<!-- generated overview by generate-api.mjs -->

Primitives optiques bas niveau au cœur de toute la bibliothèque : `LiquidGlassSurface` (`.glassEffect`) et `LiquidMetaballContainer` (`GlassEffectContainer`), avec shaders GPU SDF d’union fluide, trois niveaux de qualité de rendu et préchauffage automatique intégré.

## Composants

Composant | SwiftUI | Description | Cas d’usage
---|---|---|---
[LiquidGlassSurface](../liquid-glass-surface/) | `.glassEffect` | Surface matériau `.glassEffect` à 3 niveaux de qualité et préchauffage auto. | Cartes de verre personnalisées et barres système
[LiquidMetaballContainer](../liquid-metaball-container/) | `GlassEffectContainer` | Conteneur GPU SDF d’union fluide équivalent à `GlassEffectContainer`. | Fusion fluide de boutons et d’orbes

---

## Configuration

Configurez l’optique globale, le niveau de qualité (`Liquid`, `Frosted`, `Solid`), le préchauffage des shaders (`prewarmShaders = true`) et l’haptique native (`hapticsPolicy = LiquidHapticsPolicy.AppleNative`) directement sur `LiquidTheme`. Pour approfondir, consultez [Système Liquid Glass](../../guides/liquid-glass/) et [Effets de mise en page et de défilement](../../guides/layout-effects/).

---

## Prérequis d’utilisation

- `LiquidRenderQuality.Liquid` (anciennement `Ultra`) active la réfraction complète, l’aberration chromatique et la fusion métaballe.
- `LiquidGlassPrewarm` s’exécute automatiquement dans `LiquidTheme` avec une empreinte de mise en page `0×0` et une zone de dessin interne `64dp × 48dp`, puis se démonte une fois par processus.
- N’incluez jamais une surface en verre dans sa propre capture `layerBackdrop` afin d’éviter toute boucle récursive.
