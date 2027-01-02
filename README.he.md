<p align="center">
  <img src="assets/compose-cube.svg" width="72" height="72" alt="Opalus UI Compose" />
</p>

<h1 align="center">Opalus UI Compose</h1>

<p align="center" dir="rtl">
  <strong>ערכת רכיבי ממשק Liquid Glass בסגנון iOS 26/27 ו-SwiftUI עבור Compose Multiplatform</strong>
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.ja.md">日本語</a> ·
  <a href="README.ko.md">한국어</a> ·
  <a href="README.he.md"><strong>עברית</strong></a> ·
  <a href="README.fr.md">Français</a>
</p>

<p align="center">
  <a href="https://opalusui.github.io/opalus-ui-compose/"><img src="https://img.shields.io/badge/Docs-Official%20Site-4285F4?style=flat-square" alt="תיעוד רשמי" /></a>
  <a href="https://central.sonatype.com/artifact/io.github.opalusui/opalus-ui-liquid"><img src="https://img.shields.io/badge/Maven%20Central-0.6.0-007ec6?style=flat-square" alt="Maven Central 0.6.0" /></a>
  <a href="https://github.com/opalusui/opalus-ui-compose/releases"><img src="https://img.shields.io/badge/Release-v0.6.0-2ea44f?style=flat-square" alt="GitHub Release" /></a>
  <img src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat-square" alt="Kotlin 2.5.0" />
  <img src="https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?style=flat-square" alt="Compose Multiplatform 1.13.0" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-yellow?style=flat-square" alt="MIT License" /></a>
</p>

---

<div dir="rtl">

**Opalus UI Compose** היא ערכת הכלים של Opalus UI עבור Compose Multiplatform, המגשרת בין חוויית הפיתוח של Material Design 3 לבין האופטיקה של Liquid Glass מתוך Apple Human Interface Guidelines (iOS 26/27). הערכה בנויה ב-Kotlin Multiplatform טהור עם האצת חומרה מבוססת SkSL, ומספקת **מעל 47 רכיבים**, משטחים אסינכרוניים מבוססי Coroutines, פיזיקת קפיצים מרוסנת ומשוב הפטי טבעי עבור **Android, iOS, Desktop, JS ו-WebAssembly (WasmJs)**.

---

## תיעוד רשמי והדגמות חיות

בכל דף רכיב באתר התיעוד הרשמי משובצת **הדגמה אינטראקטיבית חיה של Compose Multiplatform (WasmJs)**, המאפשרת להחליף בזמן אמת בין רמות הרינדור `Liquid`,‏ `Frosted` ו-`Solid` ולבחון רקעים שונים.

- **אתר התיעוד הרשמי**: https://opalusui.github.io/opalus-ui-compose/
- **תיעוד בשפות נוספות**: [English](https://opalusui.github.io/opalus-ui-compose/) · [简体中文](https://opalusui.github.io/opalus-ui-compose/zh/) · [日本語](https://opalusui.github.io/opalus-ui-compose/ja/) · [한국어](https://opalusui.github.io/opalus-ui-compose/ko/)
- **התקנה והגדרה**: [מדריך התקנה](https://opalusui.github.io/opalus-ui-compose/installation/)
- **מדריכי מערכות ליבה**:
  - [מערכת Liquid Glass](https://opalusui.github.io/opalus-ui-compose/guides/liquid-glass/) — `LiquidTheme`,‏ `LiquidBackdropBox`, צינור אופטי, `LiquidGlassVariant`,‏ `LiquidRenderQuality` ו-`LiquidGlassPrewarm`
  - [מערכת משוב הפטי טבעי](https://opalusui.github.io/opalus-ui-compose/guides/haptics/) — ברירת המחדל `AppleNative`,‏ `Modifier.liquidSensoryFeedback` בסגנון SwiftUI ו-`ProvideLiquidHaptics`
  - [פינות קונצנטריות ואפקטי קצה גלילה](https://opalusui.github.io/opalus-ui-compose/guides/layout-effects/) — `ConcentricRoundedShape` ו-`Modifier.liquidScrollEdgeEffect`
  - [דיאלוגים אסינכרוניים ו-SurfaceHost](https://opalusui.github.io/opalus-ui-compose/guides/surface-dialogs/) — `SurfaceHost`,‏ `useSurface()` והצגת חלונות מודאליים מבוססת Coroutines

---

## עיקרי התכונות

- **זכוכית נוזלית אופטית בתלת-ממד**: שבירת אור בזמן אמת ב-SkSL, הגדלת מניסקוס, הדגשה אלכסונית ב-45°, פיזור כרומטי וחיתוך `ClipOp.Difference` למניעת כפילות (Zero Ghosting).
- **מיזוג מטאבול נוזלי (Metaball Fusion)**: מיזוג טיפות מבוסס State ו-Modifier התואם ל-`GlassEffectContainer` ב-SwiftUI, עם איחוד חלק C∞ SDF בלתי תלוי בסדר ואשכול מרחבי.
- **3 רמות איכות רינדור**: מעבר חלק בין `Liquid` (אופטיקת שיידר מלאה), `Frosted` (טשטוש קל) ו-`Solid` (גיבוי ללא שיידרים), בשילוב חימום מוקדם אוטומטי של שיידרים פעם אחת לתהליך.
- **משוב הפטי טבעי מהקופסה**: מנוע Taptic Engine מובנה ב-iOS UIKit ו-`View.performHapticFeedback` ללא הרשאות ב-Android (ברירת מחדל `AppleNative`), עם התאמה עדינה בסגנון SwiftUI (`Weight`,‏ `Flexibility`,‏ `intensity`) ומדיניות גלובלית.
- **מערכת Surface מבוססת Coroutines (`opalus-ui-core`)**: הצגת התראות, דיאלוגי אישור, גיליונות תחתונים, פופאוברים, תפריטים ובוחרים מופרדים באמצעות פונקציות `suspend` (`surface.showLiquidAlert(...)`,‏ `surface.showLiquidDatePicker(...)` ועוד) — ללא צורך בניהול `mutableStateOf` חוזר ונשנה.
- **פיזיקת קפיצים מרוסנת**: מעקב מהירות, מורפינג של מתיחה וכיווץ, הדגשת לחיצה מיידית ואפקט גומייה בקצוות.

---

## פלטפורמות נתמכות

| פלטפורמה | Target | סטטוס |
| :--- | :--- | :--- |
| **Android** | `androidTarget` (API 24+) | נתמך |
| **iOS** | `iosArm64`, `iosSimulatorArm64` | נתמך |
| **Desktop** | `jvm("desktop")` (Windows / macOS / Linux) | נתמך |
| **Web (JS)** | `js(IR)` Browser | נתמך |
| **Web (WasmJs)** | `wasmJs` Browser | נתמך |

---

## קטלוג רכיבים (47 רכיבים)

| קטגוריה | רכיבים | תיעוד |
| :--- | :--- | :--- |
| **כפתורים ופעולות** | `LiquidButton`, `LiquidIconButton`, `LiquidEditButton`, `LiquidPasteButton`, `LiquidLink`, `LiquidShareLink`, `LiquidControlGroup`, `LiquidMenu`, `LiquidContextMenu` | [סקירה](https://opalusui.github.io/opalus-ui-compose/components/buttons-and-actions/) |
| **טקסט וחיפוש** | `LiquidTextField`, `LiquidSecureField`, `LiquidTextEditor`, `LiquidSearchBar` | [סקירה](https://opalusui.github.io/opalus-ui-compose/components/text-and-search/) |
| **בחירה וקלט** | `LiquidToggle`, `LiquidSlider`, `LiquidStepper`, `LiquidPicker`, `LiquidSegmentedControl`, `LiquidChip`, `LiquidDatePicker`, `LiquidColorPicker` | [סקירה](https://opalusui.github.io/opalus-ui-compose/components/selection-and-input/) |
| **ניווט וסרגלי כלים** | `LiquidTabBar`, `LiquidTabSearchOrb`, `LiquidNavigationSplitView`, `LiquidNavigationBar`, `LiquidFloatingToolbar` | [סקירה](https://opalusui.github.io/opalus-ui-compose/components/navigation-and-toolbars/) |
| **רשימות ומכלים** | `LiquidList`, `LiquidSwipeActionsRow`, `LiquidTable`, `LiquidDisclosureGroup`, `LiquidGroupBox`, `LiquidLabeledContent`, `LiquidContentUnavailableView` | [סקירה](https://opalusui.github.io/opalus-ui-compose/components/lists-and-containers/) |
| **מחוונים** | `LiquidProgressView`, `LiquidGauge`, `LiquidBadge`, `LiquidPageControl`, `LiquidPullToRefreshIndicator` | [סקירה](https://opalusui.github.io/opalus-ui-compose/components/indicators/) |
| **חלונות והצגות** | `LiquidAlert`, `LiquidConfirmationDialog`, `LiquidSheet`, `LiquidPopover`, `LiquidInspector`, `LiquidToast`, `LiquidTipView` | [סקירה](https://opalusui.github.io/opalus-ui-compose/components/presentations/) |
| **אפקטי זכוכית** | `LiquidGlassSurface`, `LiquidMetaballContainer` | [סקירה](https://opalusui.github.io/opalus-ui-compose/components/glass-effects/) |

---

## התקנה

החבילות מתפרסמות ב-**Maven Central** (`io.github.opalusui`). החבילה `opalus-ui-liquid` חושפת באופן טרנזיטיבי את `opalus-ui-core`.

### Version Catalog (`gradle/libs.versions.toml`)

</div>

```toml
[versions]
opalusUi = "0.6.0"

[libraries]
opalus-ui-core = { module = "io.github.opalusui:opalus-ui-core", version.ref = "opalusUi" }
opalus-ui-liquid = { module = "io.github.opalusui:opalus-ui-liquid", version.ref = "opalusUi" }
```

<div dir="rtl">

### קובץ מודול `build.gradle.kts`

</div>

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

<div dir="rtl">

או באמצעות קואורדינטות תלות ישירות:

</div>

```kotlin
implementation("io.github.opalusui:opalus-ui-core:0.6.0")
implementation("io.github.opalusui:opalus-ui-liquid:0.6.0")
```

<div dir="rtl">

---

## התחלה מהירה

</div>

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
                                message = "Powered by Liquid Glass & Coroutine Surfaces.",
                                actions = listOf(
                                    LiquidAlertAction("OK") {}
                                )
                            )
                        }
                    }
                ) {
                    Text("Show Liquid Alert")
                }
            }
        }
    }
}
```

<div dir="rtl">

---

## מודולי הפרויקט

| מודול | תיאור |
| :--- | :--- |
| `opalus-ui-core` | `SurfaceHost`,‏ `SurfaceController`,‏ `useSurface()` ופרימיטיבים לדיאלוגים וחלונות מבוססי Coroutines. |
| `opalus-ui-liquid` | מערכת העיצוב המלאה Liquid Glass ל-iOS 26/27, מעל 47 רכיבים, אופטיקת SkSL, מיזוג מטאבול ומשוב הפטי טבעי. |
| `playground` | אפליקציית הדגמה אינטראקטיבית מרובת-פלטפורמות (Android, iOS, Desktop, Web). |
| `docs` | מארח הדגמות רכיבים אינטראקטיביות ב-Compose WasmJs ומחלץ מטא-דאטה של API. |
| `docs-site` | אתר התיעוד הרשמי הרב-לשוני מבוסס Astro Starlight. |

### הרצה מקומית

</div>

```bash
# הרצת Desktop Playground
./gradlew :playground:run

# הרצת בדיקות יחידה לספרייה
./gradlew :opalus-ui-liquid:desktopTest
```

<div dir="rtl">

---

## רישיון

פרויקט זה מופץ תחת [רישיון MIT](LICENSE).

</div>
