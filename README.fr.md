<p align="center">
  <img src="assets/compose-cube.svg" width="72" height="72" alt="Opalus UI Compose" />
</p>

<h1 align="center">Opalus UI Compose</h1>

<p align="center">
  <strong>Boîte à outils UI Liquid Glass iOS 26/27 alignée sur SwiftUI pour Compose Multiplatform</strong>
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.he.md">עברית</a> ·
  <a href="README.fr.md"><strong>Français</strong></a>
</p>

<p align="center">
  <a href="https://opalusui.github.io/opalus-ui-compose/"><img src="https://img.shields.io/badge/Docs-Site%20Officiel-4285F4?style=flat-square" alt="Documentation officielle" /></a>
  <a href="https://central.sonatype.com/artifact/io.github.opalusui/opalus-ui-liquid"><img src="https://img.shields.io/badge/Maven%20Central-0.6.0-007ec6?style=flat-square" alt="Maven Central 0.6.0" /></a>
  <a href="https://github.com/opalusui/opalus-ui-compose/releases"><img src="https://img.shields.io/badge/Release-v0.6.0-2ea44f?style=flat-square" alt="GitHub Release" /></a>
  <img src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat-square" alt="Kotlin 2.5.0" />
  <img src="https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?style=flat-square" alt="Compose Multiplatform 1.13.0" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow?style=flat-square" alt="Licence MIT" /></a>
</p>

---

**Opalus UI Compose** est la boîte à outils Compose Multiplatform d'Opalus UI, réunissant l'ergonomie de Material Design 3 et l'optique Liquid Glass des Apple Human Interface Guidelines (iOS 26/27). Conçue en Kotlin Multiplatform pur avec accélération matérielle SkSL, elle offre **plus de 47 composants**, des surfaces asynchrones pilotées par coroutines, une physique de ressorts amortis et des retours haptiques natifs sur **Android, iOS, Desktop, JS et WebAssembly (WasmJs)**.

---

## Documentation officielle et démos interactives

Chaque page de composant du site de documentation officiel intègre une **démo interactive en direct Compose Multiplatform (WasmJs)** permettant de basculer entre les niveaux de rendu `Liquid`, `Frosted` et `Solid` et de tester différents arrière-plans en temps réel.

- **Documentation officielle** : https://opalusui.github.io/opalus-ui-compose/
- **Documentation multilingue** : [English](https://opalusui.github.io/opalus-ui-compose/) · [简体中文](https://opalusui.github.io/opalus-ui-compose/zh/) · [日本語](https://opalusui.github.io/opalus-ui-compose/ja/) · [한국어](https://opalusui.github.io/opalus-ui-compose/ko/)
- **Installation et configuration** : [Guide d'installation](https://opalusui.github.io/opalus-ui-compose/installation/)
- **Guides des systèmes principaux** :
  - [Système Liquid Glass](https://opalusui.github.io/opalus-ui-compose/guides/liquid-glass/) — `LiquidTheme`, `LiquidBackdropBox`, pipeline optique, `LiquidGlassVariant`, `LiquidRenderQuality` et `LiquidGlassPrewarm`
  - [Système haptique natif](https://opalusui.github.io/opalus-ui-compose/guides/haptics/) — comportement par défaut `AppleNative`, `Modifier.liquidSensoryFeedback` façon SwiftUI et `ProvideLiquidHaptics`
  - [Coins concentriques et effets de bord de défilement](https://opalusui.github.io/opalus-ui-compose/guides/layout-effects/) — `ConcentricRoundedShape` et `Modifier.liquidScrollEdgeEffect`
  - [Boîtes de dialogue asynchrones et SurfaceHost](https://opalusui.github.io/opalus-ui-compose/guides/surface-dialogs/) — `SurfaceHost`, `useSurface()` et présentation modale par coroutines

---

## Points forts

- **Liquid Glass optique 3D** : réfraction SkSL en temps réel, grossissement en ménisque, biseau spéculaire diagonal à 45°, dispersion chromatique et découpe `ClipOp.Difference` anti-dédoublement (Zero Ghosting).
- **Fusion fluide Metaball** : fusion de gouttelettes par State et Modifier alignée sur `GlassEffectContainer` de SwiftUI, avec union lisse C∞ SDF indépendante de l'ordre et regroupement spatial.
- **3 niveaux de qualité de rendu** : basculez sans couture entre `Liquid` (optique shader complète), `Frosted` (flou léger) et `Solid` (repli sans shader), avec préchauffage automatique des shaders une fois par processus.
- **Haptique native prête à l'emploi** : iOS UIKit Taptic Engine intégré et Android `View.performHapticFeedback` sans permission (`AppleNative` par défaut), avec personnalisation fine à la SwiftUI (`Weight`, `Flexibility`, `intensity`) et politique globale.
- **Système Surface piloté par coroutines (`opalus-ui-core`)** : affichez alertes, confirmations, feuilles, popovers, menus et sélecteurs découplés via des fonctions `suspend` (`surface.showLiquidAlert(...)`, `surface.showLiquidDatePicker(...)`, etc.) — sans code répétitif `mutableStateOf`.
- **Physique de ressorts amortis** : suivi de vélocité, morphing étirement-compression, surbrillance immédiate à la pression et effet élastique aux bords.

---

## Plateformes prises en charge

| Plateforme | Target | Statut |
| :--- | :--- | :--- |
| **Android** | `androidTarget` (API 24+) | Pris en charge |
| **iOS** | `iosArm64`, `iosSimulatorArm64` | Pris en charge |
| **Desktop** | `jvm("desktop")` (Windows / macOS / Linux) | Pris en charge |
| **Web (JS)** | `js(IR)` Browser | Pris en charge |
| **Web (WasmJs)** | `wasmJs` Browser | Pris en charge |

---

## Catalogue des composants (47 composants)

| Catégorie | Composants | Documentation |
| :--- | :--- | :--- |
| **Boutons et actions** | `LiquidButton`, `LiquidIconButton`, `LiquidEditButton`, `LiquidPasteButton`, `LiquidLink`, `LiquidShareLink`, `LiquidControlGroup`, `LiquidMenu`, `LiquidContextMenu` | [Aperçu](https://opalusui.github.io/opalus-ui-compose/components/buttons-and-actions/) |
| **Texte et recherche** | `LiquidTextField`, `LiquidSecureField`, `LiquidTextEditor`, `LiquidSearchBar` | [Aperçu](https://opalusui.github.io/opalus-ui-compose/components/text-and-search/) |
| **Sélection et saisie** | `LiquidToggle`, `LiquidSlider`, `LiquidStepper`, `LiquidPicker`, `LiquidSegmentedControl`, `LiquidChip`, `LiquidDatePicker`, `LiquidColorPicker` | [Aperçu](https://opalusui.github.io/opalus-ui-compose/components/selection-and-input/) |
| **Navigation et barres d'outils** | `LiquidTabBar`, `LiquidTabSearchOrb`, `LiquidNavigationSplitView`, `LiquidNavigationBar`, `LiquidFloatingToolbar` | [Aperçu](https://opalusui.github.io/opalus-ui-compose/components/navigation-and-toolbars/) |
| **Listes et conteneurs** | `LiquidList`, `LiquidSwipeActionsRow`, `LiquidTable`, `LiquidDisclosureGroup`, `LiquidGroupBox`, `LiquidLabeledContent`, `LiquidContentUnavailableView` | [Aperçu](https://opalusui.github.io/opalus-ui-compose/components/lists-and-containers/) |
| **Indicateurs** | `LiquidProgressView`, `LiquidGauge`, `LiquidBadge`, `LiquidPageControl`, `LiquidPullToRefreshIndicator` | [Aperçu](https://opalusui.github.io/opalus-ui-compose/components/indicators/) |
| **Présentations** | `LiquidAlert`, `LiquidConfirmationDialog`, `LiquidSheet`, `LiquidPopover`, `LiquidInspector`, `LiquidToast`, `LiquidTipView` | [Aperçu](https://opalusui.github.io/opalus-ui-compose/components/presentations/) |
| **Effets de verre** | `LiquidGlassSurface`, `LiquidMetaballContainer` | [Aperçu](https://opalusui.github.io/opalus-ui-compose/components/glass-effects/) |

---

## Installation

Les artefacts sont publiés sur **Maven Central** (`io.github.opalusui`). `opalus-ui-liquid` expose transitivement `opalus-ui-core`.

### Version Catalog (`gradle/libs.versions.toml`)

```toml
[versions]
opalusUi = "0.6.0"

[libraries]
opalus-ui-core = { module = "io.github.opalusui:opalus-ui-core", version.ref = "opalusUi" }
opalus-ui-liquid = { module = "io.github.opalusui:opalus-ui-liquid", version.ref = "opalusUi" }
```

### Module `build.gradle.kts`

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.opalus.ui.core)
            implementation(libs.opalus.ui.liquid)
        }
    }
}
```

Ou directement par coordonnées de dépendance :

```kotlin
implementation("io.github.opalusui:opalus-ui-core:0.6.0")
implementation("io.github.opalusui:opalus-ui-liquid:0.6.0")
```

---

## Démarrage rapide

```kotlin
@Composable
fun App() {
    LiquidTheme {
        SurfaceHost {
            val surface = useSurface()
            val scope = rememberCoroutineScope()

            LiquidBackdropBox(modifier = Modifier.fillMaxSize()) {
                LiquidButton(
                    onClick = {
                        scope.launch {
                            surface.showLiquidAlert(
                                title = "Hello Opalus UI",
                                message = "Propulsé par Liquid Glass et les surfaces coroutines.",
                                actions = listOf(
                                    LiquidAlertAction("OK") {}
                                )
                            )
                        }
                    }
                ) {
                    Text("Afficher Liquid Alert")
                }
            }
        }
    }
}
```

---

## Modules du projet

| Module | Description |
| :--- | :--- |
| `opalus-ui-core` | `SurfaceHost`, `SurfaceController`, `useSurface()` et primitives modales pilotées par coroutines. |
| `opalus-ui-liquid` | Système de design Liquid Glass iOS 26/27 complet, plus de 47 composants, optique SkSL, fusion metaball et haptique native. |
| `playground` | Application de démonstration interactive multiplateforme (Android, iOS, Desktop, Web). |
| `docs` | Hôte de démos interactives Compose WasmJs et extracteur d'API. |
| `docs-site` | Site de documentation officiel multilingue basé sur Astro Starlight. |

### Exécution locale

```bash
# Lancer le Playground Desktop
./gradlew :playground:run

# Exécuter les tests unitaires de la bibliothèque
./gradlew :opalus-ui-liquid:desktopTest
```

---

## Licence

Ce projet est distribué sous [licence MIT](LICENSE).
