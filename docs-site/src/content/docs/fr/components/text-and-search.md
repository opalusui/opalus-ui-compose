---
title: "Aperçu : Texte et recherche"
---

<!-- generated overview by generate-api.mjs -->

Les contrôles de saisie de texte et de recherche reproduisent `TextField`, `SecureField`, `TextEditor` et `.searchable` de SwiftUI avec les champs pilotés par état de Compose 1.13 et des animations de recherche métaballe bidirectionnelles.

## Composants

Composant | SwiftUI | Description | Cas d’usage
---|---|---|---
[LiquidTextField](../liquid-text-field/) | `TextField` | Champ de texte réfractif mono-ligne ou multi-ligne (API d’état Compose 1.13). | Formulaires, e-mails et réglages
[LiquidSecureField](../liquid-secure-field/) | `SecureField` | Champ mot de passe masqué basé sur `BasicSecureTextField`. | Mots de passe et jetons d’API
[LiquidTextEditor](../liquid-text-editor/) | `TextEditor` | Éditeur de texte multi-ligne en verre avec compteur de caractères optionnel. | Notes, biographies et commentaires
[LiquidSearchBar](../liquid-search-bar/) | `.searchable` | Barre de recherche à séparation métaballe bidirectionnelle, jetons et portées. | Rechercher et filtrer des listes

---

## Configuration

Fournissez un `Backdrop` actif via `LiquidBackdropBox` afin que les capsules flottantes et les fenêtres de suggestions affichent une réfraction nette. Utilisez `LiquidTheme(renderQuality = ...)` pour basculer entre `Liquid`, `Frosted` et `Solid`.

---

## Prérequis d’utilisation

- `LiquidTextField` utilise `OutputTransformation?` (remplaçant `VisualTransformation` obsolète).
- `LiquidSecureField` repose sur `BasicSecureTextField` avec un bouton optionnel personnalisable d’affichage/masquage.
- Pour les suggestions et barres de portée de `LiquidSearchBar`, laissez un espace vertical sous la barre de recherche.
