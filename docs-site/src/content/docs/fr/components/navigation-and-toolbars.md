---
title: "Aperçu : Navigation et barres d’outils"
---

<!-- generated overview by generate-api.mjs -->

Les composants de navigation — y compris les titres réduits/larges de `LiquidNavigationBar` et l’extension d’orbe de recherche détaché `LiquidTabSearchOrb` — reproduisent les barres d’onglets en verre suspendues iOS 26/27, vues scindées, barres latérales et barres d’outils flottantes avec grossissement par triple lentille et découpe géométrique anti-fantôme.

## Composants

Composant | SwiftUI | Description | Cas d’usage
---|---|---|---
[LiquidTabBar](../liquid-tab-bar/) | `TabView` | Barre d’onglets gouttelette suspendue iOS 26/27 à triple lentille. | Navigation principale d’application
[LiquidTabSearchOrb](../liquid-tab-search-orb/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Orbe de recherche circulaire autonome s’ouvrant avec annulation métaballe. | Recherche flottante de barre d’onglets iOS 26
[LiquidNavigationSplitView](../liquid-navigation-split-view/) | `NavigationSplitView` | Conteneur à deux colonnes (barre latérale + détail) pour tablette et bureau. | Interfaces maître-détail adaptatives
[LiquidNavigationBar](../liquid-navigation-bar/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Barre de navigation supérieure flottante iOS 26/27 (titre Inline et Large). | En-têtes de page et actions de retour
[LiquidFloatingToolbar](../liquid-floating-toolbar/) | `.toolbar` | Barre d’actions capsule flottante en bas avec badges et boutons mis en avant. | Barres d’actions contextuelles en bas d’écran

---

## Configuration

Fournissez un arrière-plan défilant via `LiquidBackdropBox` afin que `LiquidTabBar` et `LiquidFloatingToolbar` réfractent le contenu sous-jacent en temps réel. Consultez [Système Liquid Glass](../../guides/liquid-glass/) et [Système haptique natif](../../guides/haptics/) pour la configuration complète.

---

## Prérequis d’utilisation

- `LiquidTabBar` réserve un espace supplémentaire autour du plateau afin que la gouttelette active puisse s’étendre et dépasser en douceur.
- Le passage d’un onglet à l’autre déclenche `TabBarCross` (haptique `Selection`) ; le relâchement valide avec `TabBarCommit` (impact `Light`).
- Associez `LiquidNavigationSplitView` à une détection de largeur adaptative pour basculer entre téléphone et tablette/bureau.
