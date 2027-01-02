---
title: התקנה והגדרת Gradle
description: הגדרת מודולי Opalus UI Compose בפרויקט Kotlin 2.5.0 ו-Compose Multiplatform 1.13.0.
---

הצהר על מודולי Opalus UI בפרויקט Compose Multiplatform שלך (**Kotlin `2.5.0` · Compose Multiplatform `1.13.0`**) כדי להתחיל לבנות עם רכיבי Liquid Glass, הפטיקה טבעית ודיאלוגים מונעי Coroutines.

## קטלוג גרסאות

הוסף את התלויות לקובץ `gradle/libs.versions.toml`:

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

## תלויות מודולים

ייבא את שני המודולים בקובץ `build.gradle.kts` המשותף (`opalus-ui-liquid` כבר חושף את `opalus-ui-core`, `kyant-backdrop` ו-`kyant-shapes` באמצעות `api(...)`):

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

## התחלה מהירה עם מעטפת השורש

עטוף את שורש האפליקציה פעם אחת ב-`LiquidTheme`, `LiquidBackdropBox` ו-`SurfaceHost`:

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

## מטריצת תמיכה בפלטפורמות

פלטפורמה | דרישה | סטטוס | הערות
---|---|---|---
Android | API 24+ | נתמך | עיבוד Jetpack Compose מלא עם `View.performHapticFeedback` ללא הרשאות (מיפוי אוטומטי API 24–34+ כולל `TOGGLE_ON/OFF`, `SEGMENT_TICK`, `CONFIRM` / `REJECT`).
Desktop JVM | Java 21+ | נתמך | עיבוד Skia מואץ חומרה ב-macOS, Windows ו-Linux.
iOS | iOS 15+ | נתמך | עיבוד Metal טבעי ומחוללי UIKit Taptic Engine מוטמנים (`UIImpactFeedbackGenerator`, `UISelectionFeedbackGenerator`, `UINotificationFeedbackGenerator`) עם `intensity` וחימום `prepare()`.
Web Wasm | WasmGC | נתמך | עיבוד Canvas עתיר ביצועים דרך WebAssembly ו-Skiko.
Web JS | ES2020 | נתמך | יעד JavaScript Canvas עם תאימות לדפדפנים ותיקים יותר.

## הצעדים הבאים

- הכר את צינור העיבוד ב-[מערכת Liquid Glass](../guides/liquid-glass/).
- התאם את משוב Taptic Engine ואנדרואיד ב-[מערכת ההפטיקה הטבעית](../guides/haptics/).
- אמץ דיאלוגים מבוססי Coroutines ב-[דיאלוגים אסינכרוניים ו-SurfaceHost](../guides/surface-dialogs/).

```kotlin
// גשר אופציונלי ל-Jetpack Navigation 3 (OpalusNavDisplay + חזרה חזויה)
implementation("io.github.opalusui:opalus-ui-adapter-nav3:0.6.0")
```
