---
title: Opalus UI Compose
description: מערכת עיצוב Material You וערכת כלי Liquid Glass בסגנון iOS 26/27 עבור Compose Multiplatform.
---

Opalus UI Compose מגשר בין הארגונומיה של Material Design 3 לבין האופטיקה הנוזלית של הנחיות העיצוב של Apple (HIG). הספרייה בנויה ב-Kotlin Multiplatform טהור עם האצת חומרה של SkSL, וכל דוגמה אינטראקטיבית כאן מריצה את רכיב ה-Compose האמיתי בתוך הדגמת WebAssembly מקומפלת מראש.

החלף בין **Liquid**, **Frosted** ו-**Solid**, ולאחר מכן בחר דוגמית רקע כדי להשוות בין המשטחים.

<div class="compose-demo" style="height: 260px"><iframe src="../compose/index.html?id=button&amp;lang=he" title="LiquidButton" loading="lazy"></iframe></div>

```kotlin
var count by remember { mutableIntStateOf(0) }
LiquidButton(onClick = { count++ }) {
    Text("נלחץ $count פעמים")
}
```

## סקירת מודולים

מודול | תגית | תיאור
---|---|---
`opalus-ui-liquid` | `iOS 27 HIG` | ערכה מלאה של פקדי Liquid Glass, סרגל לשוניות צף עם הגדלת עדשת רקע משולשת, חיתוך `ClipOp.Difference` למניעת כפילות רפאים, 3 רמות איכות עיבוד, חימום הצללות אוטומטי והפטיקה טבעית `AppleNative`.
**Liquid Metaball Group** | `iOS 27` | מערכת מיזוג טיפות נוזליות מבוססת מצב ו-Modifier התואמת ל-`GlassEffectContainer` של SwiftUI, עם איחוד חלק C∞ SDF בלתי תלוי בסדר, בקרת נורמלים למניעת ניפוח וקיבוץ מרחבי Union-Find.
`opalus-ui-core` | `Async Surface` | ארכיטקטורת דיאלוגים מודאליים מבוססת Coroutines (`SurfaceHost` / `useSurface()`). מבטלת קוד חזרות של state lifting ו-`remember { mutableStateOf }` בהתראות, אישורים וחריצים מותאמים.

## עמודי התווך הארכיטקטוניים

### 01 · אפס כפילות רפאים
עושה שימוש בחיתוך הפרש גיאומטרי הפוך (`ClipOp.Difference`) כדי למנוע חפיפת תוויות אפורות או צבעוניות כאשר טיפת הזכוכית מחליקה מעל לשוניות.

### 02 · עדשה אופטית תלת-ממדית
שבירת אור פיזיקלית בזמן אמת, הגדלת מניסקוס, הברקה אלכסונית בזווית 45° ופיזור סטייה כרומטית מעל רקעים נגללים.

### 03 · פיזיקה מרוסנת
מעקב מהירות מדויק ואנימציות קפיץ מרוסנות בצורה קריטית עם מתיחה, דחיסה וגמישות גומייה בקצוות.

### 04 · הפטיקה טבעית ו-3 רמות איכות
מנוע iOS UIKit Taptic Engine מובנה ו-`View.performHapticFeedback` ללא הרשאות באנדרואיד (ברירת מחדל `AppleNative`), לצד רמות `Liquid` / `Frosted` / `Solid` וחימום מוקדם אוטומטי פעם אחת לכל תהליך.

## ניווט מהיר

- [התקנה והגדרת Gradle](./installation/) — Kotlin `2.5.0`, Compose Multiplatform `1.13.0` ומטריצת תמיכה ב-5 פלטפורמות.
- [מערכת Liquid Glass](./guides/liquid-glass/) — `LiquidTheme`, `LiquidBackdropBox`, צינור העיבוד האופטי, `LiquidGlassVariant`, `LiquidRenderQuality` ו-`LiquidGlassPrewarm`.
- [מערכת ההפטיקה הטבעית](./guides/haptics/) — `Weight` / `Flexibility` / `intensity` של SwiftUI 17+, כל 30 המיפויים של `LiquidHapticSource` ו-`Modifier.liquidSensoryFeedback`.
- [פינות קונצנטריות ואפקטי קצה גלילה](./guides/layout-effects/) — `ConcentricRoundedShape` ו-`Modifier.liquidScrollEdgeEffect`.
- [דיאלוגים אסינכרוניים ו-SurfaceHost](./guides/surface-dialogs/) — `SurfaceHost`, `useSurface()`, `controller.dialogs` וחריצי Material 3.
- [סקירת רכיבים](./components/buttons-and-actions/) — עיין בכל 47 הרכיבים המחולקים ל-8 קטגוריות.
- **[מעברים ואנימציות](./transitions/overview/)** — 17 מעברים מובנים של iOS, Material 3, עומק, טשטוש והרחבת כרטיסים, DSL מותאם `opalusTransition {}`, מחוות אינטראקטיביות וגשר Jetpack Navigation 3 (`OpalusNavDisplay`).
