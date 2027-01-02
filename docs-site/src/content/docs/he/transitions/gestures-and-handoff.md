---
title: "מחוות אינטראקטיביות והעברת מעבר"
description: "מדריך מלא ומסמך API עבור opalusSwipeBack, excludeSwipeBack, הטלת וטו ב-OpalusBackGestureEvent, opalusTransitionHandoff (PiP / עגינה צפה) ו-rememberOpalusMovableLayer."
---

## 1. מחוות חזרה אינטראקטיביות, אזורי החרגה ווטו על סגירה

נסו את שלוש היכולות בשידור חי למטה: החליקו ימינה בכל מקום כדי לצפות בפליטות `OpalusBackGestureEvent` בזמן אמת, גררו את המחוון בתוך `Modifier.excludeSwipeBack()` בלי להפעיל ניווט חזרה, והפעילו את **Veto in WillCommit** כדי ליירט את הסגירה ולהחזיר את הדף בחלקות.

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionGestures&amp;lang=he" title="הדגמת מחוות אינטראקטיביות ווטו" loading="lazy"></iframe></div>

### פרמטרים של `Modifier.opalusSwipeBack` (`opalus-ui-core` · `io.github.opalusui.opalus.ui.navigation`)

פרמטר | טיפוס | ברירת מחדל | תיאור
---|---|---|---
`enabled` | `Boolean` | `true` | מפעיל או משבית מעקב אחר מחוות החלקה חזרה.
`direction` | `SwipeDirection?` | `null` | עוקף את ציר ההחלקה של ברירת המחדל של המעבר הפעיל כאשר אינו null.
`edgeWidth` | `Dp` | `20.dp` | רוחב רצועת המגע הפעילה בקצה כאשר `BackGestureRegion.LeadingEdge` פעיל.
`threshold` | `Float?` | `null` | שבר אישור מותאם אישית בטווח `0f..1f`.
`flingVelocity` | `Float` | `450f` | מהירות (dp/s) שמאשרת סגירה גם מתחת ל-`threshold`.
`cancelVelocity` | `Float` | `150f` | מהירות הפוכה (dp/s) שמבטלת סגירה גם מעבר ל-`threshold`.
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | אזור גיבוי (`Anywhere`, `LeadingEdge` או `HandleOnly`).
`canStartGesture` | `((Offset, IntSize, SwipeDirection, PointerType) -> Boolean)?` | `null` | פרדיקט התחלה מותאם המקבל מיקום לחיצה, גודל המארח, כיוון ההחלקה וסוג המצביע (Touch/Mouse/Stylus).
`shouldCommit` | `((SwipeRelease) -> Boolean)?` | `null` | פרדיקט אישור בשחרור מותאם המקבל `SwipeRelease(fraction, velocityDpPerSecond)`.
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | קריאת חזרה למחזור חיי המחווה לכל modifier (`Started`, `ThresholdReached`, `ThresholdRetreated`, `WillCommit`, `WillCancel`).
`scrollHandoff` | `OpalusScrollHandoff?` | `null` | עוקף את מדיניות העברת הגלילה האנכית (`AtRestOnly`, `Continuous` או `Disabled`).
`canStartGesture` | `((Offset, IntSize, SwipeDirection) -> Boolean)?` | `null` | פונקציית תנאי לפי מיקום, גודל וכיוון המוחלת על גרירה ישירה ועל העברת גלילה.

### בקרת אזורים והעברת גלילה (`excludeSwipeBack`, `swipeBackHandle`, `opalusScrollHandoff`)

מודיפייר / טיפוס | חתימה / ערכים | תיאור
---|---|---
`Modifier.excludeSwipeBack` | `(enabled: Boolean = true, directions: Set<SwipeDirection>? = null)` | מחריג אזור מגע ממחוות חזרה. ניתן להעביר `directions` לחסימת כיוונים מסוימים בלבד. תמיד גובר על `swipeBackHandle`.
`Modifier.swipeBackHandle` | `(enabled: Boolean = true, directions: Set<SwipeDirection>? = null)` | מסמן ידית גרירה מפורשת. חובה במצב `BackGestureRegion.HandleOnly` ומאפשר גרירה מחוץ לקצה גם במצב `LeadingEdge`.
`Modifier.opalusScrollHandoff` | `(policy: OpalusScrollHandoff)` | עוקף את מדיניות העברת הגלילה עבור מכל גלילה ספציפי (הפנימי ביותר גובר).
`OpalusScrollHandoff` | `AtRestOnly` · `Continuous` · `Disabled` | `AtRestOnly` (ברירת מחדל): מעביר רק אם הגרירה התחילה בקצה הרשימה; `Continuous`: מעביר ברצף ברגע שהגלילה מגיעה לקצה ומחזיר לגלילה בחזרה ל-`0`; `Disabled`: חוסם כניסה לאנימציה מתוך הרשימה.

> `OpalusNavStack` חושף גם הוא את `backGestureRegion`, `scrollHandoff` ו-`canStartGesture` ומעביר אותם ל-`Modifier.opalusSwipeBack`.

## 2. העברת מעבר (`opalusTransitionHandoff` ו-`rememberOpalusMovableLayer`)

העברת מעבר מאפשרת למשתמש לגרור מסך מלא (כגון נגן וידאו או מסך שיחה) ישירות מתוך `OpalusTransitionHost` ולשגר אותו לאורך **עקומת הרמיט מעוקבת היורשת מהירות** (`handoffFrame` / `animateHandoff`) לתוך מיני-נגן Picture-in-Picture או עגינה צפה — מבלי ליצור מחדש את תת-העץ החי של Compose כאשר משלבים עם `rememberOpalusMovableLayer`!

<div class="compose-demo" style="height: 460px"><iframe src="../../../compose/index.html?id=transitionHandoff&amp;lang=he" title="הדגמת PiP להעברת מעבר" loading="lazy"></iframe></div>

### ממשק `Modifier.opalusTransitionHandoff` ו-`HandoffFlight`

סמל / פרמטר | טיפוס | ברירת מחדל | תיאור
---|---|---|---
`claim` | `(HandoffDrag) -> Boolean` | חובה | קובע אם גרירה זו תיתפס עבור העברה (רץ לפני `opalusSwipeBack`).
`drag` | `(HandoffDrag) -> HandoffPose` | `{ HandoffPose(it.displacement) }` | ממפה מצב גרירה חי (`displacement`, `hostSize`, `velocity`) אל `HandoffPose(offset, scale, alpha)`.
`release` | `(HandoffDrag) -> HandoffTarget?` | חובה | החזירו `HandoffTarget(pose, durationMillis, inheritVelocity, onReached)` כדי לעוף לעגינה, או `null` כדי לחזור בקפיץ.
`handoffFrame` / `animateHandoff` | פונקציה טהורה / `suspend fun` | `durationMillis = 300` | עקומת טיסה הרמיטית מעוקבת השומרת על מהירות השחרור ההתחלתית (px/s) עם נגזרת סופית אפס.
`rememberOpalusMovableLayer` | `<K : Any> (initial: K, content) -> OpalusMovableLayer<K>` | — | עוטף את `movableContentOf` כך שתת-עץ חי אחד של Compose יכול לעבור בצורה נקייה בין `Slot(Route)` ל-`Slot(PiP)` באמצעות `moveTo(destination)`.
