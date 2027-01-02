---
title: "Aperçu : Présentations"
---

<!-- generated overview by generate-api.mjs -->

Les superpositions de présentation reproduisent `.alert`, `.confirmationDialog`, `.sheet`, `.popover` et `.inspector` de SwiftUI — avec les extensions `LiquidToast` et `LiquidTipView` — via des API à la fois déclaratives et basées sur les coroutines `SurfaceController.showLiquid*`.

## Composants

Composant | SwiftUI | Description | Cas d’usage
---|---|---|---
[LiquidAlert](../liquid-alert/) | `.alert` | Boîte d’alerte en verre iOS 26 (API déclarative et coroutine Surface). | Confirmations et avertissements critiques
[LiquidConfirmationDialog](../liquid-confirmation-dialog/) | `.confirmationDialog` | Feuille d’actions inférieure avec capsule Annuler détachée. | Choix destructifs et feuilles d’options
[LiquidSheet](../liquid-sheet/) | `.sheet` | Feuille modale glissable avec crans Compact / Medium / Large. | Éditeurs, filtres et vues de détail
[LiquidPopover](../liquid-popover/) | `.popover` | Fenêtre contextuelle en verre à morphing, ombres symétriques et API Surface. | Outils ancrés et menus imbriqués
[LiquidInspector](../liquid-inspector/) | `.inspector` | Panneau latéral d’inspection de propriétés pour bureau et tablette. | Propriétés de document et éditeurs
[LiquidToast](../liquid-toast/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Notification toast flottante style Dynamic Island avec haptique sémantique. | Confirmations fugaces et alertes de statut
[LiquidTipView](../liquid-tip-view/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Carte de conseil style TipKit avec transitions `visible` animées. | Découverte de fonctionnalités et conseils intégrés

---

## Configuration

Enveloppez la racine de votre application avec `SurfaceHost` (de `opalus-ui-core`) pour utiliser `useSurface().showLiquidPopover`, `showLiquidAlert`, `showLiquidSheet` et `showLiquidConfirmationDialog`. Voir [Dialogues asynchrones et SurfaceHost](../../guides/surface-dialogs/) pour tous les détails.

---

## Prérequis d’utilisation

- `LiquidPopover` et `LiquidMenu` utilisent `LiquidSurfaceMorph` en phase de dessin et `CompositingStrategy.ModulateAlpha` pour des ombres fondues sans découpe carrée.
- `LiquidToast` déclenche automatiquement les retours haptiques sémantiques `Success` / `Warning` / `Error` lors de son apparition.
- `LiquidTipView` prend en charge `visible: Boolean = true` pour des transitions d’entrée/sortie animées de style iOS TipKit.
