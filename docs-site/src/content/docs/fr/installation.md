---
title: Installation et configuration Gradle
description: Configurer les modules Opalus UI Compose dans votre projet Kotlin 2.5.0 / Compose Multiplatform 1.13.0.
---

Déclarez les modules Opalus UI dans votre projet Compose Multiplatform (**Kotlin `2.5.0` · Compose Multiplatform `1.13.0`**) pour commencer à concevoir avec les composants Liquid Glass, l’haptique native et les dialogues pilotés par coroutines.

## Catalogue de versions

Ajoutez les dépendances dans `gradle/libs.versions.toml` :

```toml
[versions]
opalusUi = "0.6.0"
kyant-backdrop = "2.0.1"
kyant-shapes = "1.2.1"

[libraries]
# Core Async Dialogs & Surface System
opalus-ui-core = { module = "io.github.opalusui:opalus-ui-core", version.ref = "opalusUi" }

# iOS 26/27 Liquid Glass Controls, TabBar, Metaball & Native Haptics
opalus-ui-liquid = { module = "io.github.opalusui:opalus-ui-liquid", version.ref = "opalusUi" }
```

## Dépendances des modules

Importez les deux modules dans votre fichier partagé `build.gradle.kts` (`opalus-ui-liquid` expose déjà `opalus-ui-core`, `kyant-backdrop` et `kyant-shapes` via `api(...)`) :

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            // Core async dialog & SurfaceHost system
            implementation(libs.opalus.ui.core)

            // Liquid Glass controls, Metaball fusion & native haptics
            implementation(libs.opalus.ui.liquid)
        }
    }
}
```

## Démarrage rapide avec le conteneur racine

Enveloppez une seule fois la racine de votre application avec `LiquidTheme`, `LiquidBackdropBox` et `SurfaceHost` :

```kotlin
@Composable
fun App() {
    LiquidTheme(
        isDark = isSystemInDarkTheme(),
        renderQuality = LiquidRenderQuality.Liquid,
        prewarmShaders = true,
        hapticsPolicy = LiquidHapticsPolicy.AppleNative
    ) {
        LiquidBackdropBox(
            modifier = Modifier.fillMaxSize(),
            background = { AppBackground() }
        ) {
            SurfaceHost {
                MainScreen()
            }
        }
    }
}
```

## Matrice de compatibilité des plateformes

Plateforme | Prérequis | Statut | Notes
---|---|---|---
Android | API 24+ | Pris en charge | Rendu Jetpack Compose complet avec `View.performHapticFeedback` natif sans permission (correspondance automatique API 24–34+ incluant `TOGGLE_ON/OFF`, `SEGMENT_TICK`, `CONFIRM` / `REJECT`).
Desktop JVM | Java 21+ | Pris en charge | Rendu Skia accéléré matériellement sur macOS, Windows et Linux.
iOS | iOS 15+ | Pris en charge | Rendu natif Metal et générateurs UIKit Taptic Engine mis en cache (`UIImpactFeedbackGenerator`, `UISelectionFeedbackGenerator`, `UINotificationFeedbackGenerator`) avec `intensity` et préchauffage `prepare()`.
Web Wasm | WasmGC | Pris en charge | Rendu Canvas haute performance via WebAssembly et le runtime Skiko.
Web JS | ES2020 | Pris en charge | Cible Canvas JavaScript avec compatibilité pour les navigateurs plus anciens.

## Étapes suivantes

- Découvrez le pipeline de rendu dans [Système Liquid Glass](../guides/liquid-glass/).
- Personnalisez les retours Taptic Engine et Android dans [Système haptique natif](../guides/haptics/).
- Adoptez les dialogues pilotés par coroutines dans [Dialogues asynchrones et SurfaceHost](../guides/surface-dialogs/).

```kotlin
// Pont optionnel Jetpack Navigation 3 (OpalusNavDisplay + retour prédictif)
implementation("io.github.opalusui:opalus-ui-adapter-nav3:0.6.0")
```
