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
`edgeOnly` | `Boolean` | `false` | מחייב את המחווה להתחיל בתוך `edgeWidth` מהקצה המוביל.
`edgeWidth` | `Dp` | `20.dp` | רוחב רצועת המגע הפעילה בקצה כאשר `edgeOnly` או `LeadingEdge` פעילים.
`threshold` | `Float?` | `null` | שבר אישור מותאם אישית בטווח `0f..1f`.
`flingVelocity` | `Float` | `450f` | מהירות (dp/s) שמאשרת סגירה גם מתחת ל-`threshold`.
`cancelVelocity` | `Float` | `150f` | מהירות הפוכה (dp/s) שמבטלת סגירה גם מעבר ל-`threshold`.
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | אזור גיבוי (`Anywhere` או `LeadingEdge`).
`acceptStart` | `(Offset, IntSize, PointerType) -> Boolean` | `{ _, _, _ -> true }` | פרדיקט התחלה מותאם המקבל מיקום לחיצה, גודל המארח וסוג המצביע (Touch/Mouse/Stylus).
`shouldCommit` | `((SwipeRelease) -> Boolean)?` | `null` | פרדיקט אישור בשחרור מותאם המקבל `SwipeRelease(fraction, velocityDpPerSecond)`.
`onGestureEvent` | `((OpalusBackGestureEvent) -> Unit)?` | `null` | קריאת חזרה למחזור חיי המחווה לכל modifier (`Started`, `ThresholdReached`, `ThresholdRetreated`, `WillCommit`, `WillCancel`).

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
