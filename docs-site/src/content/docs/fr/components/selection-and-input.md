---
title: "Aperçu : Sélection et saisie"
---

<!-- generated overview by generate-api.mjs -->

Les contrôles de sélection et d’entrée continue — dont le curseur en verre coulissant `LiquidSegmentedControl` et les puces filtrables `LiquidChip` — offrent une physique de gouttelette à ressort en 4 sous-étapes, des curseurs optiques et le retour natif Taptic Engine `AppleNative`.

## Composants

Composant | SwiftUI | Description | Cas d’usage
---|---|---|---
[LiquidToggle](../liquid-toggle/) | `Toggle` | Interrupteur gouttelette large iOS 26/27 avec lentille réfractive au glisser. | Réglages binaires activé/désactivé
[LiquidSlider](../liquid-slider/) | `Slider` | Curseur fluide fin avec graduations discrètes et haptique de borne. | Volume, luminosité, barres de défilement
[LiquidStepper](../liquid-stepper/) | `Stepper` | Sélecteur pas à pas entier avec bouclage et répétition automatique. | Quantités, minuteurs et compteurs
[LiquidPicker](../liquid-picker/) | `Picker` | Sélecteur en menu, segmenté ou roue 3D avec crans haptiques. | Choisir une option dans une liste
[LiquidSegmentedControl](../liquid-segmented-control/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Sélecteur segmenté fluide et glissable basé sur `LiquidTabBar`. | Basculer entre vues ou périodes
[LiquidChip](../liquid-chip/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Puce de filtre flottante sélectionnable en verre avec physique d’appui. | Filtres, étiquettes et bascules rapides
[LiquidDatePicker](../liquid-date-picker/) | `DatePicker` | Sélecteur de date et d’heure en modes Compact, Graphique à hauteur fixe et Roue. | Planifier des dates et horaires
[LiquidColorPicker](../liquid-color-picker/) | `ColorPicker` | Sélecteur de couleur à anneau arc-en-ciel avec Grille, Spectre et Curseurs RVB. | Couleurs d’accentuation et outils de dessin

---

## Configuration

Enveloppez avec `LiquidTheme` (par défaut `hapticsPolicy = LiquidHapticsPolicy.AppleNative`) et `LiquidBackdropBox`. Personnalisez le retour haptique par contrôle avec `LiquidHapticsPolicy.withOverrides(...)` ou `Modifier.liquidSensoryFeedback(...)`.

---

## Prérequis d’utilisation

- `LiquidToggle` et `LiquidSlider` appellent `prepare()` dès le contact tactile pour minimiser la latence Taptic sur iOS.
- `LiquidDatePicker` (`Graphical`) limite la largeur à `340.dp` avec une grille fixe de 6 semaines afin d’éviter les sauts de hauteur d’un mois à l’autre.
- Le mode fenêtre contextuelle de `LiquidColorPicker` prend en charge l’ancrage déclaratif ainsi que `SurfaceController.showLiquidPopover`.
