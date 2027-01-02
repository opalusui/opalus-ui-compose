---
title: Système haptique natif
description: Moteur natif iOS UIKit Taptic Engine et haptique Android sans permission alignés sur SensoryFeedback de SwiftUI 17+.
---

Opalus UI Compose intègre un système haptique multiplateforme natif directement dans `LiquidTheme` (`hapticsPolicy = LiquidHapticsPolicy.AppleNative` par défaut). Chaque contrôle interactif `Liquid*` achemine ses événements tactiles via `LocalLiquidHapticsController` sans modifier les signatures des composants.

## Préréglages et ordre de résolution

`LiquidHapticsPolicy` propose trois préréglages intégrés :

- **`AppleNative` (par défaut)** : Fidèle aux conventions iOS UIKit / SwiftUI Taptic Engine. `Toggle`, `Slider`, `Stepper`, `Picker`, `Menu`, `ContextMenu`, `TabBar`, `Toast`, `PullToRefresh`, `SwipeActions`, `SheetDismiss` et `DestructiveButton` vibrent ; les `Button`, `IconButton`, `Popover`, `ListRow` et `SearchBar` standard restent silencieux.
- **`Expressive`** : Ajoute un retour doux/sélection aux boutons standard, boutons icône, lignes de liste, popovers, actions de dialogue et barres de recherche.
- **`Disabled`** : Coupe toute sortie haptique sur toutes les plateformes.

L’ordre de résolution est évalué strictement de haut en bas :

```text
1. enabled == false or preset == Disabled  -> null (Silencieux)
2. policy.resolver?.invoke(event)          -> effet personnalisé (None force le silence)
3. policy.overrides[event.source]          -> surcharge par source (None force le silence)
4. valeurs par défaut du préréglage (AppleNative / Expressive)
```

## Granularité `LiquidHapticEffect` (SwiftUI 17+)

`LiquidHapticEffect` reflète l’API `SensoryFeedback` de SwiftUI :

- **12 objets sémantiques** : `None`, `Selection`, `Success`, `Warning`, `Error`, `Increase`, `Decrease`, `Start`, `Stop`, `Alignment`, `LevelChange`, `PathComplete`.
- **Impact physique par poids** : `LiquidHapticEffect.impact(weight: LiquidImpactWeight, intensity: Float = 1f)` — `Light`, `Medium`, `Heavy` (`intensity` bornée entre `0f..1f`).
- **Impact physique par souplesse** : `LiquidHapticEffect.impact(flexibility: LiquidImpactFlexibility, intensity: Float = 1f)` — `Soft`, `Solid`, `Rigid` (`intensity` bornée entre `0f..1f`).

## Matrice complète `LiquidHapticSource` (30 sources)

Source | Défaut `AppleNative` | Défaut `Expressive`
---|---|---
`Toggle` | `Impact(Light, 0.75f)` | Identique
`SliderStep` | `Selection` | Identique
`SliderBoundary` | `Impact(Rigid, 0.70f)` | Identique
`StepperStep` | `Increase` / `Decrease` | Identique
`StepperBoundary` | `Warning` | Identique
`PickerWheel` | `Selection` | Identique
`DatePicker` | `Selection` | Identique
`ColorPicker` | `Selection` | Identique
`SegmentedControl` | `Selection` | Identique
`TabBarCross` | `Selection` | Identique
`TabBarCommit` | `Impact(Light, 0.60f)` | Identique
`DisclosureGroup` | `Selection` | Identique
`Chip` | `Selection` | Identique
`PageControl` | `Selection` | Identique
`ContextMenu` | `Impact(Medium, 0.90f)` | Identique
`MenuTrigger` | `Impact(Medium, 0.80f)` | Identique
`MenuItem` | `Warning` (destructif) / `Selection` | Identique
`PullToRefreshThreshold` | `Impact(Light, 0.85f)` | Identique
`SwipeActionThreshold` | `Impact(Light, 0.75f)` | Identique
`SwipeActionInvoke` | `Warning` (destructif) / `Impact(Medium, 0.75f)` | Identique
`Toast` | `Success` / `Warning` / `Error` (selon le ton) | Identique
`SheetDismiss` | `Impact(Light, 0.60f)` | Identique
`DestructiveButton` | `Warning` | Identique
`DialogAction` | `Warning` (destructif) / Silencieux | `Warning` / `Impact(Soft, 0.55f)`
`ListRow` | `Warning` (destructif) / Silencieux | `Warning` / `Selection`
`Button` | Silencieux | `Impact(Soft, 0.55f)`
`IconButton` | Silencieux | `Impact(Soft, 0.55f)`
`Popover` | Silencieux | `Impact(Soft, 0.55f)`
`SearchBar` | Silencieux | `Selection`
`Custom` | `LiquidHapticEffect.fromLegacy(feedback)` | Identique

## Trois niveaux de personnalisation

### 1. Politique globale du thème (`LiquidTheme`)

Surchargez ou désactivez certaines catégories dans toute l’application, ou branchez un `resolver` dynamique :

```kotlin
val customPolicy = LiquidHapticsPolicy.AppleNative
    .withOverrides(
        LiquidHapticSource.Button to LiquidHapticEffect.impact(LiquidImpactFlexibility.Soft, 0.55f),
        LiquidHapticSource.Popover to LiquidHapticEffect.Selection
    )
    .disable(LiquidHapticSource.Toast)
    .copy(
        resolver = { event ->
            if (event.source == LiquidHapticSource.Toggle && event.toggleState == true) {
                LiquidHapticEffect.impact(LiquidImpactWeight.Medium, 0.85f)
            } else {
                null // repli vers overrides -> valeurs par défaut
            }
        }
    )

LiquidTheme(hapticsPolicy = customPolicy) {
    AppContent()
}
```

### 2. Surcharge de sous-arbre (`ProvideLiquidHaptics` / `LiquidHapticsDisabled`)

Modifiez ou coupez l’haptique pour un écran ou une section précise sans toucher au thème global :

```kotlin
ProvideLiquidHaptics(policy = LiquidHapticsPolicy.Expressive) {
    ControlPanel()
}

LiquidHapticsDisabled {
    SilentPreview()
}
```

### 3. Modificateur par composant (`Modifier.liquidSensoryFeedback`)

Reproduit les trois surcharges de `.sensoryFeedback` de SwiftUI. Aucune ne se déclenche lors de la composition initiale :

```kotlin
// Surcharge 1 : effet fixe lors d’un changement de déclencheur
LiquidButton(onClick = { count++ }) { Text("Appuyer ($count)") }
    .liquidSensoryFeedback(
        effect = LiquidHapticEffect.impact(LiquidImpactWeight.Light, 0.7f),
        trigger = count
    )

// Surcharge 2 : effet conditionnel
LiquidToggle(checked = enabled, onCheckedChange = { enabled = it })
    .liquidSensoryFeedback(
        effect = LiquidHapticEffect.Success,
        trigger = enabled,
        condition = { _, new -> new }
    )

// Surcharge 3 : effet dynamique calculé à partir de la transition d’état
LiquidButton(onClick = { count++ }) { Text("Compteur : $count") }
    .liquidSensoryFeedback(trigger = count) { old, new ->
        when {
            new > old -> LiquidHapticEffect.impact(LiquidImpactWeight.Heavy, 0.85f)
            new < old -> LiquidHapticEffect.Decrease
            else -> null
        }
    }
```

## Pilotes natifs par plateforme (`LiquidPlatformHapticsEngine`)

Plateforme | Implémentation | Capacités clés
---|---|---
iOS (`iosMain`) | UIKit Taptic Engine | Met en cache `UISelectionFeedbackGenerator`, 5 styles `UIImpactFeedbackGenerator` (`Light` / `Medium` / `Heavy` / `Rigid` / `Soft`) et `UINotificationFeedbackGenerator` ; prend en charge `impactOccurredWithIntensity(0..1)` et le préchauffage `prepare()` au toucher.
Android (`androidMain`) | `View.performHapticFeedback` | Aucune permission `VIBRATE` requise. Correspondance API 34+ (`TOGGLE_ON/OFF`, `SEGMENT_TICK`, `SEGMENT_FREQUENT_TICK`), API 30+ (`CONFIRM`, `REJECT`, `GESTURE_START`, `GESTURE_END`), et repli API 24–29 (`CLOCK_TICK`, `CONTEXT_CLICK`, `LONG_PRESS`).
Desktop / Web (`nonMobileMain`) | Moteur neutre | Implémentation sans effet et sans surcoût sur JVM, JS et Wasm.
