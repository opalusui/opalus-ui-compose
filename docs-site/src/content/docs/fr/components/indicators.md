---
title: "Aperçu : Indicateurs"
---

<!-- generated overview by generate-api.mjs -->

Les indicateurs de progression, jauges radiales et extensions Opalus (`LiquidBadge`, `LiquidPageControl` et `LiquidPullToRefreshIndicator`) offrent des remplissages animés par ressort, des dégradés multipoints et des plateaux Liquid Glass flottants en option.

## Composants

Composant | SwiftUI | Description | Cas d’usage
---|---|---|---
[LiquidProgressView](../liquid-progress-view/) | `ProgressView` | Indicateur linéaire et circulaire en modes déterminé et indéterminé. | Téléchargements, envois et chargements
[LiquidGauge](../liquid-gauge/) | `Gauge` | Jauge linéaire, cadran 270° et anneau 360° avec dégradés. | CPU, batterie et métriques de santé
[LiquidBadge](../liquid-badge/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Badge point, compteur numérique ou libellé court à contraste automatique. | Compteurs non lus et pastilles de statut
[LiquidPageControl](../liquid-page-control/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Indicateur de pagination en capsule avec point actif animé. | Écrans d’accueil et carrousels
[LiquidPullToRefreshIndicator](../liquid-pull-to-refresh-indicator/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Gouttelette élastique tirer-pour-actualiser avec haptique de seuil. | Actualisation de flux et de listes

---

## Configuration

Activez `inGlassPlatter = true` lorsque vous faites flotter des indicateurs au-dessus de photos ou de listes défilantes afin de préserver la lisibilité grâce à une réfraction subtile.

---

## Prérequis d’utilisation

- Passez `progress = null` à `LiquidProgressView` pour une animation indéterminée en boucle.
- `LiquidGauge` borne proprement le dépassement du ressort pour que l’affichage reste dans `0%..100%`.
- `LiquidPullToRefreshIndicator` déclenche un léger impact haptique une seule fois lorsque `pullProgress` franchit `>= 1f`.
