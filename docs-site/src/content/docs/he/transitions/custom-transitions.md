---
title: "בניית מעברים מותאמים אישית (מדריך DSL)"
description: "מדריך מפתחים מלא ב-7 שלבים ליצירת מעברי עמוד ללא הרכבה מחדש עם opalusTransition {}, OpalusLayerScope, OpalusGestureSpec ו-OpalusTransitionRenderer."
---

כאשר 17 הערכות המובנות אינן מספיקות, `opalus-ui-core` מספק DSL דקלרטיבי ללא הרכבה מחדש (`opalusTransition { ... }`) המתחבר ישירות למרכיב הפיזיקה של `OpalusTransitionHost`, למנוע קטיעת המחוות ולצינור ה-GPU של `graphicsLayer`.

## הדגמה חיה: 3 מעברים מותאמים עם `opalusTransition {}`

<div class="compose-demo" style="height: 500px"><iframe src="../../../compose/index.html?id=transitionCustomDsl&amp;lang=he" title="Custom Transition DSL Playground" loading="lazy"></iframe></div>

## כיצד פועלים מעברים מותאמים מתחת למכסה המנוע

1. **אפס הרכבה מחדש בפריים**: הבלוקים `foreground {}` ו-`background {}` רצים אך ורק בתוך `Modifier.graphicsLayer {}` בשלב הציור.
2. **שימוש חוזר ב-`OpalusLayerScope`**: מופע יחיד נשמר לכל שכבה ומתאפס לערכי ברירת מחדל (`translation = 0`, `scale = 1`, `alpha = 1`, `rotation = 0`, `cornerRadius = 0.dp`, `blur = 0.dp`) לפני כל פריים.
3. **`CompositingStrategy.Offscreen` אוטומטי**: כאשר `0.001f < alpha < 0.999f` או `blur > 0.dp`, המנוע עובר אוטומטית ל-`Offscreen` וחוזר ל-`Auto` במנוחה.
4. **שמירת חריץ יציב**: `TransitionLayers` שומר על אותו `Box` כך שמיקום הגלילה ב-`LazyColumn` ומצב `remember` לעולם אינם אובדים.

## מדריך שלב-אחר-שלב (7 שלבים)

### שלב 1 · הבנת מודל ההתקדמות המנורמל

- **`progress` (`0f..1f`)**: `0f` = מחוץ למסך; `1f` = מוצג במלואו. מניע את שכבת **החזית** (`val t = 1f - progress`).
- **`coveredProgress` (`0f..1f`)**: מידת הכיסוי של עמוד **הרקע** (`0f` = גלוי, `1f` = מכוסה).
- **`gestureProgress` (`0f..1f`)**: התקדמות הסגירה האינטראקטיבית בזמן אמת.
- **`isExiting` (`Boolean`)**: `true` מרגע אישור היציאה — מאפשר כוריאוגרפיה **א-סימטרית**.

### שלב 2 · הגדרת פיזיקת תנועה (`motion` ו-`exitMotion`)

```kotlin
val myTransition = opalusTransition {
    // bounce הוא Double: 0.0 = ריסון קריטי ללא קפיצה, 0.12 = קפיציות עדינה
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    exitMotion = opalusSpring(durationMillis = 360, bounce = 0.0)
}
```

### שלב 3 · טרנספורמציית חזית ורקע (`OpalusLayerScope`)

```kotlin
val tiltReveal = opalusTransition {
    motion = opalusSpring(durationMillis = 460, bounce = 0.08)
    foreground {
        val t = 1f - progress
        translationX = width * 0.85f * t
        rotationZ = 9f * t
        scale = 1f - 0.12f * t
        cornerRadius = (28f * t).dp
    }
    background {
        scale = 1f - 0.06f * coveredProgress
        alpha = 1f - 0.22f * coveredProgress
        blur = (6f * coveredProgress).dp
    }
}
```

### שלב 4 · חיבור מחוות אינטראקטיביות (`gesture { ... }`)

```kotlin
gesture {
    direction = SwipeDirection.Down       // End, Start, Down, Up
    threshold = 0.28f                     // מאשר סגירה מעבר ל-28%
    region = BackGestureRegion.Anywhere   // Anywhere / LeadingEdge / HandleOnly
    scrollHandoff = OpalusScrollHandoff.AtRestOnly // AtRestOnly / Continuous / Disabled
    reference = GestureReference.Host     // Host או MovingLayer
    interruption = OpalusGestureInterruption(
        enteringRange = 0f..1f,
        exitingRange = 0f..0.8f,
        reboundingRange = 0f..1f,
        progressBasis = OpalusInterruptionProgressBasis.Time,
    )
    mode = OpalusGestureMode.Hybrid
}
```

### שלב 5 · ציור מתקדם עם `OpalusTransitionRenderer`

כאשר נדרשת הצללה דינמית, מסכת אור או הילה מסונכרנת ל-`state.progress`, הגדר `renderer = OpalusTransitionRenderer { state, content -> ... }`. קרא ל-`content()` **פעם אחת בלבד** וקרא את `state.progress` רק בתוך `drawWithContent` או `graphicsLayer`.

```kotlin
val scrimReveal = opalusTransition {
    motion = opalusSpring(durationMillis = 420, bounce = 0.0)
    foreground {
        translationY = height * (1f - progress)
        cornerRadius = (24f * (1f - progress)).dp
    }
    renderer = OpalusTransitionRenderer { state, content ->
        Box(
            Modifier
                .fillMaxSize()
                .drawWithContent {
                    drawContent()
                    val rimAlpha = (1f - state.progress).coerceIn(0f, 1f) * 0.25f
                    if (rimAlpha > 0.001f) {
                        drawRect(Color.White.copy(alpha = rimAlpha))
                    }
                }
        ) {
            content()
        }
    }
    gesture { direction = SwipeDirection.Down }
}
```

### שלב 6 · שכבות שקופות למחצה (`opaque = false`) ושיטות עבודה מומלצות

- **חלונות שקופים**: הגדר `opaque = false` כאשר העמוד העליון חושף את העמוד הקודם במנוחה.
- **מניעת הבהובים לבנים**: צבע רקע אטום מפורש בשורש העמוד (אלא אם `opaque = false`) ושמור את הגדרת המעבר ב-`remember` או כ-`val` קבוע.
- **לעולם אל תשמור הפניה ל-`OpalusLayerScope`**: המופע מתעדכן במקום בכל פריים.

### שלב 7 · מתכונים מוכנים לייצור

```kotlin
// מתכון 1: היפוך עמוד תלת-ממדי על ציר Y
val Flip3DTransition = opalusTransition {
    motion = tween(480, easing = OpalusMotionCurves.IosPush)
    foreground {
        rotationY = 90f * (1f - progress)
        alpha = if (progress < 0.5f) 0f else ((progress - 0.5f) * 2f)
        scale = 0.92f + 0.08f * progress
    }
    background {
        rotationY = -90f * coveredProgress
        alpha = if (coveredProgress > 0.5f) 0f else (1f - coveredProgress * 2f)
        scale = 1f - 0.08f * coveredProgress
    }
    gesture {
        direction = SwipeDirection.End
        threshold = 0.35f
    }
}

// מתכון 2: וילון טשטוש שקוף למחצה
val BlurCurtainTransition = opalusTransition {
    motion = opalusSpring(durationMillis = 440, bounce = 0.05)
    opaque = false
    foreground {
        val t = 1f - progress
        translationY = height * 0.35f * t
        scale = 0.94f + 0.06f * progress
        alpha = progress
        cornerRadius = (24f * t).dp
    }
    background {
        blur = (14f * coveredProgress).dp
        scale = 1f - 0.04f * coveredProgress
    }
    gesture {
        direction = SwipeDirection.Down
        threshold = 0.25f
    }
}
```

## סימוכין מלאים של ה-DSL המותאם

### `OpalusTransitionBuilder`

מאפיין / מתודה | טיפוס | ברירת מחדל | תיאור
---|---|---|---
`motion` | `FiniteAnimationSpec<Float>` | `spring()` | אנימציית כניסה (`0f -> 1f`, וגם יציאה אם `exitMotion` הוא `null`).
`exitMotion` | `FiniteAnimationSpec<Float>?` | `null` | אנימציית יציאה נפרדת (`1f -> 0f`).
`renderer` | `OpalusTransitionRenderer?` | `null` | עטיפת Composable מותאמת סביב `content()`.
`scaleCoveredPage` | `Boolean` | `true` | כאשר `false`, נועל את `scaleX/scaleY` של הרקע ל-`1f`.
`opaque` | `Boolean` | `true` | הגדר `false` לשכבות שקופות השומרות את העמוד הקודם גלוי.
`foreground(block)` | `OpalusLayerScope.() -> Unit` | `null` | טרנספורמציית GPU לפריים עבור השכבה העליונה.
`background(block)` | `OpalusLayerScope.() -> Unit` | `null` | טרנספורמציית GPU לפריים עבור השכבה המכוסה.
`gesture(block)` | `OpalusGestureSpec.() -> Unit` | ברירת מחדל | כיוון, סף, קצה מסך, גבולות מגע וכללי קטיעה.

### מאפייני `OpalusLayerScope`

מאפיין | טיפוס | יחידה / טווח | תיאור
---|---|---|---
`progress` / `coveredProgress` / `gestureProgress` | `Float` | `0f..1f` | ערכי התקדמות מנורמלים (קריאה בלבד).
`isExiting` | `Boolean` | `true/false` | אמת לאחר אישור יציאה.
`width` / `height` / `density` | `Float` | פיקסלים / px/dp | מידות השכבה וצפיפות המסך.
`translationX` / `Y` | `Float` | פיקסלים | הזזה אופקית ואנכית.
`scale` | `Float` | מכפיל | קנה מידה אחיד ל-`scaleX` ו-`scaleY`.
`alpha` | `Float` | `0f..1f` | שקיפות השכבה (מפעיל `Offscreen` אוטומטית).
`rotationX` / `Y` / `Z` | `Float` | מעלות | סיבוב תלת-ממדי X/Y או דו-ממדי Z.
`cornerRadius` / `blur` | `Dp` | `>= 0.dp` | רדיוס פינות דינמי וטשטוש GPU ב-`RenderEffect`.

### `OpalusGestureInterruption` והתקדמות זמן מול חזותית

כל המעברים המובנים ו-`opalusTransition` מספקים ב-`OpalusTransitionState` וב-`OpalusInterruptionContext` גם התקדמות זמן (`timeProgress`, `elapsedDurationMillis`, `totalDurationMillis`, `durationScale`) וגם התקדמות חזותית מנורמלת לשלב (`visualProgress` בטווח `0f..1f`). `OpalusGestureInterruption` תומך בטווחי התקדמות ניתנים לאיפוס לכל שלב (`enteringRange`, `exitingRange`, `reboundingRange`; ערך `null` משבית את השלב), בחירת `progressBasis` (`OpalusInterruptionProgressBasis.Time` כברירת מחדל או `Visual`), קיצור `OpalusGestureInterruption.blockMargins(...)`, ופונקציית תנאי מותאמת `shouldAllow` (`OpalusGestureInterruption.custom { ... }`). ב-Android, `OpalusNavDisplay` ו-`OpalusTransitionHostState.shouldConsumeSystemBack()` סופגים חזרה חסומה בבטחה מבלי להשבית את מאזין החזרה.
