---
title: "ארכיטקטורת מערכת וגשר Nav3"
description: "מדריך ארכיטקטוני מעמיק ל-OpalusTransitionHost, מכונת המצבים TransitionPhase, צינור ניתוב המחוות וגשר Jetpack Navigation 3 (OpalusNavDisplay)."
---

## 1. ארכיטקטורה תלת-שכבתית

Opalus UI מפריד בין **בעלות על מחסנית הניווט** (ה-back stack שלך או Jetpack Navigation 3), **הרכבת השכבות החזותיות** (`OpalusTransitionHost`) ו-**פיזיקת GPU לכל פריים** (`SlideTransitionEngine`, `ZoomPhysicsEngine`, `OpalusCustomMotion`).

<div class="opalus-diagram">
<svg viewBox="0 0 760 404" role="img" aria-label="ארכיטקטורת מערכת המעברים של Opalus וגשר Nav3" xmlns="http://www.w3.org/2000/svg">
<defs>
  <marker id="op-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-accent)"/>
  </marker>
  <marker id="op-arrow-muted" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
    <path d="M 0 1 L 10 5 L 0 9 z" fill="var(--sl-color-gray-3)"/>
  </marker>
</defs>

  <rect x="12" y="12" width="736" height="92" rx="12" fill="var(--sl-color-accent-low)" stroke="var(--sl-color-accent)" stroke-width="1.5"/>
  <text x="26" y="34" font-size="12" font-weight="700" fill="var(--sl-color-accent-high)">Layer 1 · Router &amp; Nav3 Bridge (opalus-ui-adapter-nav3)</text>
  <rect x="26" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNavDisplay</text>
  <text x="138" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Maps NavEntry backStack + metadata</text>

  <rect x="268" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusNav3Metadata</text>
  <text x="380" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Per-entry transition / sourceId</text>

  <rect x="510" y="44" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="64" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">NavigationEventHandler</text>
  <text x="622" y="81" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Predictive back -&gt; externalBackProgress</text>

  <line x1="138" y1="104" x2="138" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="104" x2="380" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="104" x2="622" y2="128" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="132" width="736" height="92" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="154" font-size="12" font-weight="700" fill="var(--sl-color-white)">Layer 2 · Navigation Compositor (opalus-ui-core · navigation)</text>
  <rect x="26" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="138" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusTransitionHost</text>
  <text x="138" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">LayerRecord stack · transitionSpec · LocalOpalus*</text>

  <rect x="268" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">BackGestureController</text>
  <text x="380" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusSwipeBack · NestedScroll · Handoff</text>

  <rect x="510" y="164" width="224" height="48" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="622" y="184" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SourceRegistry</text>
  <text x="622" y="201" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusMatchedTransitionSource · Alignment</text>

  <line x1="138" y1="224" x2="138" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="380" y1="224" x2="380" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>
  <line x1="622" y1="224" x2="622" y2="248" stroke="var(--sl-color-accent)" stroke-width="2" marker-end="url(#op-arrow)"/>

  <rect x="12" y="252" width="736" height="140" rx="12" fill="var(--sl-color-gray-7)" stroke="var(--sl-color-gray-4)" stroke-width="1.5"/>
  <text x="26" y="274" font-size="12" font-weight="700" fill="var(--sl-color-white)">Layer 3 · Physics Engines &amp; GPU Renderer (opalus-ui-core · animation + navigation)</text>
  <rect x="26" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="138" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">SlideTransitionEngine</text>
  <text x="138" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">Push · M3 · Depth · Blur · Fade</text>

  <rect x="268" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-gray-5)"/>
  <text x="380" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">ZoomPhysicsEngine</text>
  <text x="380" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">2D spring · Pinch · Re-grab</text>

  <rect x="510" y="284" width="224" height="46" rx="8" fill="var(--sl-color-black)" stroke="var(--sl-color-accent)"/>
  <text x="622" y="303" text-anchor="middle" font-size="12" font-weight="700" fill="var(--sl-color-white)">OpalusCustomMotion</text>
  <text x="622" y="319" text-anchor="middle" font-size="10" fill="var(--sl-color-gray-2)">opalusTransition {} · OpalusLayerScope</text>

  <rect x="26" y="342" width="708" height="38" rx="8" fill="var(--sl-color-accent)" opacity="0.14" stroke="var(--sl-color-accent)"/>
  <text x="380" y="365" text-anchor="middle" font-size="11.5" font-weight="700" fill="var(--sl-color-accent-high)">TransitionRenderer · GPU graphicsLayer + CompositingStrategy.Offscreen + Scrim / Shadow / Blur / Morph Clip</text>

</svg>
</div>

### תחומי אחריות של המודולים

מודול / חבילה | טיפוסים ציבוריים מרכזיים | אחריות
---|---|---
`opalus-ui-core` · `...ui.animation` | `OpalusPageTransition`, `OpalusPageTransitions`, `OpalusMotionCurves`, `OpalusMotionSprings`, `opalusSpring`, `OpalusZoomTransitionOptions`, `OpalusZoomDismissPhysics` | מפרטי מעבר בלתי משתנים, 17 ערכות מכוילות והגדרות פיזיקה של קפיצים ועקומות.
`opalus-ui-core` · `...ui.navigation` | `OpalusTransitionHost`, `OpalusTransitionEntry`, `opalusTransition`, `OpalusLayerScope`, `opalusSwipeBack`, `excludeSwipeBack`, `opalusMatchedTransitionSource`, `opalusTransitionHandoff`, `LocalOpalusTransition` | מרכיב שכבות בלתי תלוי בנתב, מתאם מחוות וגלילה, רישום עוגני מקור ו-DSL מותאם.
`opalus-ui-adapter-nav3` · `...adapter.nav3` | `OpalusNavDisplay`, `OpalusNav3Metadata`, `OpalusNav3Transitions` | גשר ללא קוד חזרות המחבר את Jetpack Navigation 3 (`NavEntry`) וחזרה חזויה ל-`OpalusTransitionHost`.

## 2. מכונת המצבים `TransitionPhase`

כל רשומה ב-`OpalusTransitionHost` מנוהלת בתוך `LayerRecord` עם מפתח `LayerKey(contentKey, occurrence)`. השארת שכבות יוצאות בעץ עד לסיום אנימציית היציאה מבטיחה שמירת מצב גלילה ומאפשרת תפיסה חוזרת באמצע תנועה.

שלב | משמעות
---|---
`TransitionPhase.Entering` | מסך חדש הנכנס מ-`progress = 0f` אל `1f`.
`TransitionPhase.Entered` | מוצג במלואו במנוחה (`progress == 1f`, `isRunning == false`).
`TransitionPhase.Dragging` | נשלט בזמן אמת על ידי גרירת מגע/עכבר, גלילה מקוננת או חזרה חזויה של מערכת ההפעלה.
`TransitionPhase.Cancelling` | מחווה ששוחררה מתחת לסף (או בוטלה דרך `WillCommit.cancel()`) וחוזרת אל `1f`.
`TransitionPhase.Exiting` | סגירה מאושרת או הסרה מהמחסנית; מתקדם אל `0f` לפני הסרה.
`TransitionPhase.Settling` | כרטיס ה-Zoom נחת על עוגן המקור בזמן שהרקע משלים את ההתייצבות.

## 3. צינור ניתוב קלט ומחוות

החל את ה-Modifiers על `OpalusTransitionHost` בסדר הנכון: `Modifier.opalusTransitionHandoff(...)` **לפני** `Modifier.opalusSwipeBack()`. בתוך פקדים פנימיים הזקוקים לגרירה אופקית ישירה (מחוונים, גלגלי צבע, קנבסים), הוסף `Modifier.excludeSwipeBack()`.

## 4. גשר Nav3 (`OpalusNavDisplay`) וסדר עדיפויות `transitionSpec`

`OpalusNavDisplay` מחבר את `backStack`, `entryProvider` ו-`entryDecorators` של Jetpack Navigation 3 ישירות ל-`OpalusTransitionHost`, ורושם `NavigationEventHandler` להזרמת חזרה חזויה באנדרואיד אל `externalBackProgress`.

```text
סדר עדיפויות לבחירת מעבר (מהגבוה לנמוך):
1. transitionSpec(from: T?, to: T)             // עקיפה דינמית לפי זוג יעדים
2. OpalusNav3Metadata / entry.transition       // מטא-דאטה של יעד או מעבר ברשומה
3. OpalusTransitionHost / OpalusNavDisplay     // ברירת מחדל גלובלית (OpalusPageTransitions.Ios.Push)
```

### הדגמה חיה: `transitionSpec` דינמי לפי זוג יעדים

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionDynamicSpec&amp;lang=he" title="Dynamic transitionSpec Demo" loading="lazy"></iframe></div>

### שימוש עם Jetpack Navigation 3

```kotlin
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNav3Metadata
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.navigation.OpalusGestureMode
import io.github.opalusui.opalus.ui.navigation.opalusSwipeBack

OpalusNavDisplay(
    backStack = backStack,
    onBack = { if (backStack.size > 1) backStack.removeLast() },
    transition = OpalusPageTransitions.Ios.Push,
    transitionSpec = { from, to ->
        when {
            to is Route.Settings -> OpalusPageTransitions.Material3.SharedAxisZ
            to is Route.PlayerModal -> OpalusPageTransitions.VerticalDepthPush
            else -> null
        }
    },
    gesturesEnabled = true,
    gestureMode = OpalusGestureMode.Hybrid,
    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
    entryProvider = entryProvider {
        entry<Route.Home> { HomeScreen() }
        entry<Route.Detail>(
            metadata = OpalusNav3Metadata.transition(
                transition = OpalusPageTransitions.Ios.Zoom,
                sourceId = "hero-card",
            )
        ) { DetailScreen() }
    },
)
```

### עומס יתר ארגונומי ללא קוד חזרות (מומלץ)

`opalus-ui-adapter-nav3` כולל עומס יתר מומלץ המאחד 4 פעולות חוזרות:

1. **עטיפת `NavEntry` אוטומטית** דרך `contentKey`, `entryMetadata` ו-`content: @Composable (T) -> Unit`.
2. **חיבור אוטומטי של `opalusSwipeBack()`** כאשר מחוות מופעלות (`attachSwipeBack = true`).
3. **שומר סגירה מאוחד (`onDismissRequest`)** המנתב גם חזרת מערכת וגם `OpalusBackGestureEvent.WillCommit`.
4. **זיהוי חפיפה במארחים מקוננים** (`disableGesturesWhenCovered = true`) דרך `LocalOpalusAboveTransition`.

```kotlin
OpalusNavDisplay(
    backStack = backStack,
    onBack = { if (backStack.size > 1) backStack.removeLast() },
    onDismissRequest = { top, proceed ->
        if (top is Route.Editor && hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            proceed()
        }
    },
    contentKey = { it.key },
    entryMetadata = { route ->
        if (route is Route.Detail) OpalusNav3Metadata.transition(OpalusPageTransitions.Ios.Zoom) + OpalusNav3Metadata.source(route.sourceId)
        else emptyMap()
    },
) { route ->
    when (route) {
        Route.Home -> HomeScreen()
        is Route.Detail -> DetailScreen(route)
        is Route.Editor -> EditorScreen(route)
    }
}
```

## 5. סימוכין מלאים של ה-API

### `OpalusTransitionHost` (`opalus-ui-core` · `io.github.opalusui.opalus.ui.navigation`)

פרמטר | טיפוס | ברירת מחדל | תיאור
---|---|---|---
`entries` | `List<OpalusTransitionEntry<T>>` | נדרש | מחסנית מסודרת מהשורש (אינדקס 0) ועד העליון.
`onBack` | `() -> Unit` | נדרש | מופעל בעת אישור מחוות חזרה או כפתור חזרה.
`modifier` | `Modifier` | `Modifier` | Modifier למארח (חבר כאן `.opalusSwipeBack()` ו-`.opalusTransitionHandoff(...)`).
`transition` | `OpalusPageTransition` | `OpalusPageTransitions.Ios.Push` | מעבר ברירת מחדל.
`transitionSpec` | `((from: T?, to: T) -> OpalusPageTransition?)?` | `null` | בוחר מעבר דינמי בעדיפות עליונה לפי זוג יעדים.
`gesturesEnabled` | `Boolean` | `true` | מפעיל או משבית מחוות חזרה אינטראקטיביות.
`durationScale` | `Float` | `1f` | מכפיל מהירות גלובלי (`3f` להילוך איטי, `0f` למיידי).
`onBackProgress` | `((Float) -> Unit)?` | `null` | מזרים התקדמות חזרה חיה בטווח `0f..1f`.
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | מקבל אירועי מחזור חיים (`Started`, `ThresholdReached`, `WillCommit`, `WillCancel`).
`externalBackProgress` | `Float?` | `null` | התקדמות חזרה חזויה ממערכת ההפעלה (`0f..1f`).
`gestureMode` | `OpalusGestureMode` | `OpalusGestureMode.Hybrid` | בעלות על מחוות: `Hybrid`, `SystemOnly`, `OpalusOnly` או `Disabled`.
`stackSnapshot` | `() -> List<Any>` | `{ entries.map { it.key } }` | תמונת מצב סינכרונית המגינה מפני הסרות כפולות מהירות.

### `OpalusNav3Metadata` ו-CompositionLocals של `LocalOpalus*`

- `OpalusNav3Metadata.transition(transition, sourceId = null, fallback = null)` — מצמיד מעבר ועוגן מקור ל-`NavEntry`.
- `LocalOpalusTransition` (`OpalusTransitionState?`) — מצב העמוד הנוכחי (`progress`, `coveredProgress`, `gestureProgress`, `visualProgress`, `timeProgress`, `elapsedDurationMillis`, `totalDurationMillis`, `durationScale`, `phase`, `isExiting`, `isDragging`, `isRunning`, `velocity`, `sourceBounds`, `toInterruptionContext()`).
- `LocalOpalusAboveTransition` (`OpalusTransitionState?`) — מצב העמוד המכסה ישירות מעל רשומה זו, או `null`.
- `LocalOpalusNavigationState` (`OpalusNavigationState?`) — מצב כלל המחסנית (`top`, `depth`, `isRunning`, `isInteractionBlocked`, `canInterruptTop`).
- `OpalusTransitionHostState` / `rememberOpalusTransitionHostState()` — מצב מארח אופציונלי החושף `navigation`, `topTransition`, `canInterruptTop` ו-`shouldConsumeSystemBack()` כדי לאכוף את `OpalusGestureInterruption` גם בחזרה החזויה של Android מבלי לצאת מהאפליקציה.
- `Modifier.opalusTransitionClickable(onClick)` — Modifier לחיצה בטוח המתעלם מהקשות כפולות בזמן מעבר פעיל.
