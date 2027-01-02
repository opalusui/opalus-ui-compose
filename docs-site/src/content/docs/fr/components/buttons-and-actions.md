---
title: "Aperçu : Boutons et actions"
---

<!-- generated overview by generate-api.mjs -->

Les composants d’action reproduisent les boutons, menus et menus contextuels de SwiftUI — ainsi que l’extension d’orbe en verre circulaire `LiquidIconButton` — avec les surfaces Liquid Glass iOS 26/27, la déformation élastique à la pression et le routage haptique natif `AppleNative`.

## Composants

Composant | SwiftUI | Description | Cas d’usage
---|---|---|---
[LiquidButton](../liquid-button/) | `Button` | Bouton Liquid Glass avec 7 styles de matériau et physique d’appui à ressort. | Actions principales et secondaires
[LiquidIconButton](../liquid-icon-button/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Bouton orbe circulaire en verre pour icônes et actions de barre d’outils. | Boutons retour, ajout, fermeture et favoris
[LiquidEditButton](../liquid-edit-button/) | `EditButton` | Bouton bascule Modifier / Terminé avec fondu fluide sur capsule unique. | Basculer le mode édition d’une liste
[LiquidPasteButton](../liquid-paste-button/) | `PasteButton` | Bouton sémantique de collage depuis le presse-papiers. | Collage rapide depuis le presse-papiers
[LiquidLink](../liquid-link/) | `Link` | Bouton Liquid stylisé en lien hypertexte avec icône de lien externe. | Ouvrir des URL ou une documentation externe
[LiquidShareLink](../liquid-share-link/) | `ShareLink` | Bouton de partage sémantique avec icône de partage iOS. | Ouvrir la feuille de partage ou exporter
[LiquidControlGroup](../liquid-control-group/) | `ControlGroup` | Capsule unifiée regroupant plusieurs actions étroitement liées. | Groupes Couper / Copier / Coller
[LiquidMenu](../liquid-menu/) | `Menu` | Menu en verre à morphing avec sections, raccourcis et sous-menus imbriqués. | Menus déroulants d’actions et de tri
[LiquidContextMenu](../liquid-context-menu/) | `.contextMenu` | Aperçu soulevé par appui long ou clic droit avec menu d’actions flottant. | Actions contextuelles sur cartes et lignes

---

## Configuration

Ajoutez `opalus-ui-liquid` et enveloppez votre écran avec `LiquidTheme` et `LiquidBackdropBox` afin que les boutons et menus échantillonnent l’arrière-plan en temps réel. Consultez [LiquidGlassSurface](../liquid-glass-surface/) pour les préréglages de matériau (`regular`, `prominent`, `clear`, `solid`).

---

## Prérequis d’utilisation

- Les boutons et groupes de contrôles peuvent être placés directement dans n’importe quel `Row`, `Column` ou `Box` standard.
- Sous `LiquidHapticsPolicy.AppleNative`, les boutons standard restent silencieux tandis que le rôle `Destructive`, le déclencheur `LiquidMenu` et l’appui long de `LiquidContextMenu` déclenchent le retour Taptic natif.
- Les appels impératifs `SurfaceController.showLiquidMenu` / `showLiquidPopover` nécessitent un `SurfaceHost` à la racine.
