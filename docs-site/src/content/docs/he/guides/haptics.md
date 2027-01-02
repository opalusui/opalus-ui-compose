---
title: מערכת ההפטיקה הטבעית
description: מנוע iOS UIKit Taptic Engine והפטיקה ללא הרשאות באנדרואיד בהתאמה ל-SensoryFeedback של SwiftUI 17+.
---

Opalus UI Compose כולל מערכת הפטיקה חוצת-פלטפורמות מובנית ישירות ב-`LiquidTheme` (ברירת המחדל `hapticsPolicy = LiquidHapticsPolicy.AppleNative`). כל פקד אינטראקטיבי מסוג `Liquid*` מנתב אירועי מגע דרך `LocalLiquidHapticsController` בלי לשנות את חתימות הבנאים.

## ערכות מובנות וסדר עדיפויות

`LiquidHapticsPolicy` תומך בשלוש ערכות מובנות:

- **`AppleNative` (ברירת מחדל)**: תואם למוסכמות iOS UIKit / SwiftUI Taptic Engine. `Toggle`, `Slider`, `Stepper`, `Picker`, `Menu`, `ContextMenu`, `TabBar`, `Toast`, `PullToRefresh`, `SwipeActions`, `SheetDismiss` ו-`DestructiveButton` מפעילים רטט; `Button`, `IconButton`, `Popover`, `ListRow` ו-`SearchBar` רגילים נשארים שקטים.
- **`Expressive`**: מוסיף משוב רך/בחירה גם לכפתורים רגילים, כפתורי סמל, שורות רשימה, חלוניות קופצות, פעולות דיאלוג ושורות חיפוש.
- **`Disabled`**: משתיק את כל הפלט ההפטי בכל הפלטפורמות.

סדר הפענוח מתבצע מלמעלה למטה:

```text
1. enabled == false or preset == Disabled  -> null (שקט)
2. policy.resolver?.invoke(event)          -> אפקט מותאם (None משתיק)
3. policy.overrides[event.source]          -> עקיפה למקור (None משתיק)
4. ברירת מחדל של הערכה (AppleNative / Expressive)
```

## רמות פירוט של `LiquidHapticEffect` (SwiftUI 17+)

`LiquidHapticEffect` מקביל לממשק `SensoryFeedback` של SwiftUI:

- **12 אובייקטים סמנטיים**: `None`, `Selection`, `Success`, `Warning`, `Error`, `Increase`, `Decrease`, `Start`, `Stop`, `Alignment`, `LevelChange`, `PathComplete`.
- **מכה פיזית לפי משקל**: `LiquidHapticEffect.impact(weight: LiquidImpactWeight, intensity: Float = 1f)` — `Light`, `Medium`, `Heavy` (`intensity` תחום ב-`0f..1f`).
- **מכה פיזית לפי קשיחות**: `LiquidHapticEffect.impact(flexibility: LiquidImpactFlexibility, intensity: Float = 1f)` — `Soft`, `Solid`, `Rigid` (`intensity` תחום ב-`0f..1f`).

## מטריצת `LiquidHapticSource` המלאה (30 מקורות)

מקור | ברירת מחדל `AppleNative` | ברירת מחדל `Expressive`
---|---|---
`Toggle` | `Impact(Light, 0.75f)` | זהה
`SliderStep` | `Selection` | זהה
`SliderBoundary` | `Impact(Rigid, 0.70f)` | זהה
`StepperStep` | `Increase` / `Decrease` | זהה
`StepperBoundary` | `Warning` | זהה
`PickerWheel` | `Selection` | זהה
`DatePicker` | `Selection` | זהה
`ColorPicker` | `Selection` | זהה
`SegmentedControl` | `Selection` | זהה
`TabBarCross` | `Selection` | זהה
`TabBarCommit` | `Impact(Light, 0.60f)` | זהה
`DisclosureGroup` | `Selection` | זהה
`Chip` | `Selection` | זהה
`PageControl` | `Selection` | זהה
`ContextMenu` | `Impact(Medium, 0.90f)` | זהה
`MenuTrigger` | `Impact(Medium, 0.80f)` | זהה
`MenuItem` | `Warning` (הרסני) / `Selection` | זהה
`PullToRefreshThreshold` | `Impact(Light, 0.85f)` | זהה
`SwipeActionThreshold` | `Impact(Light, 0.75f)` | זהה
`SwipeActionInvoke` | `Warning` (הרסני) / `Impact(Medium, 0.75f)` | זהה
`Toast` | `Success` / `Warning` / `Error` (לפי טון) | זהה
`SheetDismiss` | `Impact(Light, 0.60f)` | זהה
`DestructiveButton` | `Warning` | זהה
`DialogAction` | `Warning` (הרסני) / שקט | `Warning` / `Impact(Soft, 0.55f)`
`ListRow` | `Warning` (הרסני) / שקט | `Warning` / `Selection`
`Button` | שקט | `Impact(Soft, 0.55f)`
`IconButton` | שקט | `Impact(Soft, 0.55f)`
`Popover` | שקט | `Impact(Soft, 0.55f)`
`SearchBar` | שקט | `Selection`
`Custom` | `LiquidHapticEffect.fromLegacy(feedback)` | זהה

## שלוש שכבות התאמה אישית

### 1. מדיניות גלובלית בערכת הנושא (`LiquidTheme`)

עקוף או השבת קטגוריות רכיבים בכל האפליקציה, או חבר `resolver` דינמי:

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
                null // מעבר לעקיפות -> ברירות מחדל
            }
        }
    )

LiquidTheme(hapticsPolicy = customPolicy) {
    AppContent()
}
```

### 2. עקיפה בתת-עץ (`ProvideLiquidHaptics` / `LiquidHapticsDisabled`)

שנה או השתק הפטיקה עבור מסך או אזור מסוים בלי לגעת בערכת הנושא הגלובלית:

```kotlin
ProvideLiquidHaptics(policy = LiquidHapticsPolicy.Expressive) {
    ControlPanel()
}

LiquidHapticsDisabled {
    SilentPreview()
}
```

### 3. Modifier לרכיב בודד (`Modifier.liquidSensoryFeedback`)

תואם לכל שלושת עומסי היתר של `.sensoryFeedback` ב-SwiftUI. אף אחד מהם אינו מופעל בהרכבה הראשונית:

```kotlin
// עומס יתר 1: אפקט קבוע בשינוי טריגר
LiquidButton(onClick = { count++ }) { Text("הקש ($count)") }
    .liquidSensoryFeedback(
        effect = LiquidHapticEffect.impact(LiquidImpactWeight.Light, 0.7f),
        trigger = count
    )

// עומס יתר 2: אפקט מותנה
LiquidToggle(checked = enabled, onCheckedChange = { enabled = it })
    .liquidSensoryFeedback(
        effect = LiquidHapticEffect.Success,
        trigger = enabled,
        condition = { _, new -> new }
    )

// עומס יתר 3: אפקט דינמי המחושב ממעבר המצב
LiquidButton(onClick = { count++ }) { Text("מונה: $count") }
    .liquidSensoryFeedback(trigger = count) { old, new ->
        when {
            new > old -> LiquidHapticEffect.impact(LiquidImpactWeight.Heavy, 0.85f)
            new < old -> LiquidHapticEffect.Decrease
            else -> null
        }
    }
```

## מנהלי התקן טבעיים (`LiquidPlatformHapticsEngine`)

פלטפורמה | מימוש | יכולות עיקריות
---|---|---
iOS (`iosMain`) | UIKit Taptic Engine | שומר במטמון את `UISelectionFeedbackGenerator`, 5 סגנונות `UIImpactFeedbackGenerator` (`Light` / `Medium` / `Heavy` / `Rigid` / `Soft`) ו-`UINotificationFeedbackGenerator`; תומך ב-`impactOccurredWithIntensity(0..1)` ובחימום `prepare()` בנגיעה.
Android (`androidMain`) | `View.performHapticFeedback` | ללא צורך בהרשאת `VIBRATE`. ממפה API 34+ (`TOGGLE_ON/OFF`, `SEGMENT_TICK`, `SEGMENT_FREQUENT_TICK`), API 30+ (`CONFIRM`, `REJECT`, `GESTURE_START`, `GESTURE_END`), עם גיבוי API 24–29 (`CLOCK_TICK`, `CONTEXT_CLICK`, `LONG_PRESS`).
Desktop / Web (`nonMobileMain`) | מנוע שקט | מימוש בטוח ללא תקורה ב-JVM, JS ו-Wasm.
