---
title: "Aperçu : Listes et conteneurs"
---

<!-- generated overview by generate-api.mjs -->

Les conteneurs groupés reproduisent `List`, `Table`, `DisclosureGroup`, `GroupBox`, `LabeledContent` et `ContentUnavailableView` de SwiftUI. Conformément aux directives iOS 26 HIG, les cartes de contenu utilisent par défaut des surfaces opaques `Solid` pour une lisibilité optimale.

## Composants

Composant | SwiftUI | Description | Cas d’usage
---|---|---|---
[LiquidList](../liquid-list/) | `List` | Liste groupée encastrée iOS 26 à surface `Solid` nette par défaut. | Réglages, formulaires et menus
[LiquidSwipeActionsRow](../liquid-swipe-actions-row/) | <span class="opalus-tag opalus-tag-ext">Extension</span> | Actions de ligne révélées par balayage début/fin avec haptique de seuil. | Supprimer, archiver ou épingler des lignes
[LiquidTable](../liquid-table/) | `Table` | Tableau de données multi-colonnes triable avec sélection de lignes. | Enregistrements structurés et comparaisons
[LiquidDisclosureGroup](../liquid-disclosure-group/) | `DisclosureGroup` | Conteneur accordéon dépliable avec chevron rotatif. | FAQ dépliables et options avancées
[LiquidGroupBox](../liquid-group-box/) | `GroupBox` | Carte de contenu arrondie avec en-tête de titre optionnel. | Regrouper des statistiques ou champs liés
[LiquidLabeledContent](../liquid-labeled-content/) | `LabeledContent` | Ligne clé-valeur avec libellé, sous-titre et valeur alignés. | Propriétés d’inspecteur et détails
[LiquidContentUnavailableView](../liquid-content-unavailable-view/) | `ContentUnavailableView` | Vue structurée pour états vides, erreurs ou absence de résultats. | États vides et écrans hors ligne

---

## Configuration

Passez `surfaceStyle = LiquidGlassDefaults.regular()` ou `frosted()` lorsque vous souhaitez des conteneurs en verre translucide à la place de la carte `solid()` par défaut.

---

## Prérequis d’utilisation

- Les contrôles interactifs dans `LiquidListRow` (comme `LiquidToggle`) consomment les événements tactiles avant le surlignage de la ligne.
- Les lignes destructives déclenchent `Notification(Warning)` sous `AppleNative` ; les lignes standard restent silencieuses sauf avec `Expressive`.
- Les actions par balayage sont fournies par `LiquidSwipeActionsRow` avec retour haptique automatique au seuil de 42 %.
