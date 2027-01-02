---
title: מערכת Liquid Glass
description: צינור העיבוד האופטי, LiquidTheme, גרסאות חומר, רמות איכות עיבוד, מיזוג מטאבול וחימום מוקדם אוטומטי של הצללות.
---

מערכת Liquid Glass מניעה את כל המשטחים האופטיים, הכפתורים, סרגלי הניווט, החלוניות הקופצות ואנימציות הטיפות ב-`opalus-ui-liquid`. היא משלבת דגימת רקע בזמן אמת, שבירת GPU SDF, פיזור כרומטי, פיזיקת קפיץ מרוסנת וחימום מוקדם של הצללות ללא טביעת רגל חזותית.

## צינור העיבוד האופטי

1. **לכידת רקע בזמן אמת (`LiquidBackdropBox` / `Modifier.layerBackdrop`)**: מקליט את הרקע או התוכן הנגלל לשכבת `Backdrop` משותפת ומפיץ אותה אוטומטית דרך `LocalLiquidBackdrop` (או `ProvideLiquidBackdrop`).
2. **שבירת עדשה קמורה תלת-ממדית**: דוגם את הרקע דרך עדשת SDF המונעת על ידי `refractionHeight`, `refractionAmount` ו-`depthEffect`, בשילוב פיזור כרומטי, הברקה אלכסונית בזווית 45° וברק מניסקוס עליון.
3. **חיתוך ללא רפאים (`ClipOp.Difference`)**: ברכיבים כמו [LiquidTabBar](../../components/liquid-tab-bar/), תוויות לא פעילות נחתכות בהפרש גיאומטרי הפוך בזמן שהעדשה הפעילה מגדילה את השכבה הפעילה — וכך נמנעות שוליים אפורים חופפים.
4. **מיזוג נוזלי מטאבול**: [LiquidMetaballContainer](../../components/liquid-metaball-container/), `Modifier.liquidMetaballHost` ו-`Modifier.liquidMetaball` מבצעים איחוד חלק C∞ SDF בלתי תלוי בסדר עם בקרת נורמלים וקיבוץ Union-Find (`spacing`, `unionId`). למבדות `offset` / `scale` / `alpha` ללא מדידה מחדש שומרות על גרירה בקצב 120fps.

<div class="compose-demo" style="height: 300px"><iframe src="../../../compose/index.html?id=LiquidBackdropBox&amp;lang=he" title="LiquidBackdropBox" loading="lazy"></iframe></div>

## סביבת השורש `LiquidTheme`

עטוף את שורש האפליקציה ב-`LiquidTheme` כדי להפיץ אסימוני צבע, דגלי נגישות, קנה מידה לפקדים, טיפוגרפיה, איכות עיבוד, חימום מוקדם אוטומטי והפטיקה טבעית לכל הרכיבים.

פרמטר | טיפוס | ברירת מחדל | תיאור
---|---|---|---
`isDark` | `Boolean` | `isSystemInDarkTheme()` | מעבר בין ערכות הזכוכית הבהירה והכהה של iOS 26/27.
`colorScheme` | `LiquidColorScheme` | `light()` / `dark()` | אסימונים סמנטיים: `accent`, `destructive`, `success`, `glassSurface`, `glassClearSurface`, `glassProminentSurface`, `glassSolidFallback`, `glassBorder`, `glassHighlight`, `onGlass`, `controlTrack`, `controlThumb`.
`accessibility` | `LiquidAccessibility` | `LiquidAccessibility()` | מפעיל חלופת WCAG אטומה ב-`reduceTransparency` ומסגרות מודגשות ב-`increaseContrast`.
`controlSize` | `LiquidControlSize` | `Regular` | דרגת גודל התואמת ל-`.controlSize(_:)` של SwiftUI: `Mini`, `Small`, `Regular`, `Large`, `ExtraLarge`.
`fontFamily` | `FontFamily?` | `null` | ברירת המחדל היא `rememberLiquidAppleFontFamily()` עם הגופן הפתוח **Inter v4.1** (רישיון SIL OFL 1.1) בפרופורציות SF Pro.
`glassOpticsOverride` | `LiquidGlassOptics?` | `null` | עקיפה גלובלית אופציונלית של אופטיקת הזכוכית בתת-העץ.
`onSensoryFeedback` | `(LiquidSensoryFeedback) -> Unit` | `{}` | קריאה חוזרת משלימה המופעלת לצד מנוע ההפטיקה הטבעי.
`backdrop` | `Backdrop?` | `null` | `Backdrop` משותף אופציונלי; מסופק לרוב אוטומטית על ידי `LiquidBackdropBox`.
`renderQuality` | `LiquidRenderQuality` | ירושה (`Liquid`) | בחירת רמת עיבוד אופטית: `Liquid`, `Frosted` או `Solid`.
`prewarmShaders` | `Boolean` | `true` | מפעיל אוטומטית את `LiquidGlassPrewarm` פעם אחת לתהליך ללא טביעת פריסה.
`hapticsPolicy` | `LiquidHapticsPolicy` | `AppleNative` | שולט בניתוב ההפטיקה הטבעית ב-iOS ובאנדרואיד. ראה [מערכת ההפטיקה הטבעית](../haptics/).

```kotlin
LiquidTheme(
    isDark = isSystemInDarkTheme(),
    colorScheme = LiquidColorSchemeDefaults.dark(accent = Color(0xFF0A84FF)),
    accessibility = LiquidAccessibility(reduceTransparency = false, increaseContrast = false),
    controlSize = LiquidControlSize.Regular,
    renderQuality = LiquidRenderQuality.Liquid,
    prewarmShaders = true,
    hapticsPolicy = LiquidHapticsPolicy.AppleNative
) {
    LiquidBackdropBox(
        modifier = Modifier.fillMaxSize(),
        background = { MyWallpaper() }
    ) {
        AppContent()
    }
}
```

## גרסאות חומר ואופטיקה

כל [LiquidGlassSurface](../../components/liquid-glass-surface/) מעוצב דרך `LiquidGlassStyle`, המשלב `LiquidGlassVariant` ו-`LiquidGlassOptics` (`blurRadius`, `refractionHeight`, `refractionAmount`, `depthEffect`, `chromaticAberration`, `adaptiveLuminance`, `highlightAlpha`, `shadowRadius`, `shadowAlpha`, `innerShadowRadius`, `borderWidth`).

גרסה | ערכת ברירת מחדל | ייעוד
---|---|---
`Regular` | `LiquidGlassDefaults.regular()` | חומר שקוף למחצה אדפטיבי לפקדים, סרגלים צפים, תפריטים וחלוניות קופצות.
`Clear` | `LiquidGlassDefaults.clear(dimmingScrim)` | זכוכית שקופה במיוחד לפקדים מעל תמונות או וידאו; `dimmingScrim` משפר קריאות.
`Solid` | `LiquidGlassDefaults.solid()` | משטח אטום לחלוטין בסגנון שכבת התוכן של iOS 26 HIG — ברירת מחדל עבור `LiquidList`, טפסים וכרטיסים.
`Identity` | `LiquidGlassDefaults.identity()` | שכבת מעבר שקופה לביטול מותנה של אפקט הזכוכית.

עזרים נוספים כוללים את `LiquidGlassDefaults.prominent(accentColor)` לפעולות מרכזיות ואת `LiquidGlassDefaults.frosted()` למשטחים מטושטשים בעדינות. כאשר `accessibility.reduceTransparency = true`, המשטחים עוברים אוטומטית ל-`solidFallbackColor`.

## שלוש רמות איכות עיבוד (`LiquidRenderQuality`)

`LiquidRenderQuality` משנה **רק את העלות האופטית** — המחוות, פיזיקת הקפיץ והפריסה נשארות זהות לחלוטין.

רמה | `usesBackdrop` | התנהגות אופטית
---|---|---
`Liquid` *(לשעבר `Ultra`)* | `true` | שבירת רקע מלאה, סטייה כרומטית, צל פנימי, הברקת קצה ומיזוג מטאבול.
`Frosted` | `true` | טשטוש בחצי רזולוציה (`8.dp..12.dp`) ללא שבירה, סטייה כרומטית או מיזוג מטאבול; שכבת זכוכית חלבית רכה.
`Solid` | `false` | מילוי אטום לחלוטין ללא לכידת רקע וללא צללי זכוכית.

ניתן לעקוף את איכות העיבוד עבור תת-עץ באמצעות `ProvideLiquidRenderQuality`:

```kotlin
ProvideLiquidRenderQuality(LiquidRenderQuality.Frosted) {
    SettingsCard()
}
```

<div class="compose-demo" style="height: 280px"><iframe src="../../../compose/index.html?id=ProvideLiquidRenderQuality&amp;lang=he" title="ProvideLiquidRenderQuality" loading="lazy"></iframe></div>

## חימום מוקדם אוטומטי של הצללות (`LiquidGlassPrewarm`)

כברירת מחדל, `LiquidTheme(prewarmShaders = true)` מפעיל את `LiquidGlassPrewarm` **פעם אחת לכל תהליך**:

- **אפס טביעה גלויה (`alpha = 1f` מחוץ לפינה)**: מצויר ב-`alpha = 1f` במיקום `(-width + 1, -height + 1)` כך שפיקסל אחד בלבד נוגע בחלון התצוגה — מונע מ-Skia לדלג על הציור תוך הישארות בלתי נראית לחלוטין.
- **חימום מדורג ב-4 צינורות**: מכין (1) הצללת שבירה כרומטית `Liquid`, (2) הצללת עדשת `Liquid` לא-כרומטית, (3) צינור הטשטוש `LiquidGlassVariant.Frosted` ו-(4) `Brush.radialGradient` + `Solid` / `CurvedCapsule` / `LiquidMetaballShader`.
- **הסרה עצמית**: מוסר אוטומטית מהעץ מיד עם השלמת כל השלבים.

<div class="compose-demo" style="height: 280px"><iframe src="../../../compose/index.html?id=LiquidGlassPrewarm&amp;lang=he" title="LiquidGlassPrewarm" loading="lazy"></iframe></div>

### שיטות עבודה מומלצות ודגשים

- **הימנע מדגימת רקע רקורסיבית**: לעולם אל תניח משטח זכוכית בתוך תת-העץ של ה-`Modifier.layerBackdrop(backdrop)` של עצמו.
- **השתמש ב-`Solid` לשכבות תוכן**: בהתאם ל-iOS 26 HIG, שמור רשימות ארוכות וכרטיסים צפופים אטומים (`LiquidGlassDefaults.solid()`) ושמור את `Regular` / `Clear` לניווט ופקדים צפים.
- **רציפות צללים במורפינג**: `LiquidPopover` ו-`LiquidMenu` משתמשים ב-`CompositingStrategy.ModulateAlpha` ובהדרגת גובה צל רציפה כדי למנוע חיתוך מרובע בזמן אנימציה.
