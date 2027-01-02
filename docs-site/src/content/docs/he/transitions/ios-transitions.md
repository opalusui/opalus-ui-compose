---
title: "מעברי iOS"
description: "הדגמות Compose WebAssembly חיות וסימוכין מלאים של הפרמטרים עבור Ios.Push, Ios.PushLeadingEdge, Ios.Zoom ו-Ios.FullScreenCover."
---

ארבע ערכות ה-iOS תחת `OpalusPageTransitions.Ios` משחזרות בדיוק את הפיזיקה של UIKit / SwiftUI, עקומות ההצללה, רדיוסי הפינות הרציפים ותחושת המחוות האינטראקטיביות באנדרואיד, iOS, שולחן עבודה ו-WebAssembly.

## 1. `OpalusPageTransitions.Ios.Push`

- **פיזיקה**: `Effect.IosPush`, דעיכה אקספוננציאלית של `400ms` (`OpalusMotionCurves.IosPush`, `τ = 61ms`), `parallax = 0.30f`, `cornerRadius = 28.dp`, `backgroundAlpha = 0.10f`, `shadowElevation = 24.dp`, `BackGestureRegion.Anywhere`, `GestureReference.MovingLayer`.
- **שימוש**: ניווט היררכי תקני עם החלקת חזרה מכל נקודה במסך.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosPush&amp;lang=he" title="OpalusPageTransitions.Ios.Push" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.Ios.PushLeadingEdge`

- **פיזיקה**: תנועה זהה ל-`Ios.Push`, מוגבלת ל-`BackGestureRegion.LeadingEdge` (רצועת קצה של `20.dp` כברירת מחדל).
- **שימוש**: מסכים הכוללים `HorizontalPager`, קרוסלות אופקיות או מפות אינטראקטיביות.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosPushLeadingEdge&amp;lang=he" title="OpalusPageTransitions.Ios.PushLeadingEdge" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.Ios.Zoom`

- **פיזיקה**: `Effect.IosZoom`, קפיץ טיסה מרוסן `360ms` (`k=361, ζ=1.0`), מורפינג פינות `28.dp`, הצללה `15%`, נסיגת רקע `0.914x`, **גרירה חופשית דו-ממדית + החלקת קצה + צביטה בשתי אצבעות**, **מעבר חלק מראש גלילה** ו-**תפיסה חוזרת באמצע תנועה**.
- **מורפינג ממקור תואם**: הצמד `Modifier.opalusMatchedTransitionSource(id, cornerRadius, containerColor)` לכרטיס המקור, העבר `sourceId = id` ל-`OpalusTransitionEntry` (או `OpalusNav3Metadata.transition`) וסמן את התמונה הראשית ב-`Modifier.opalusZoomAlignmentTarget()`.

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionIosZoom&amp;lang=he" title="OpalusPageTransitions.Ios.Zoom" loading="lazy"></iframe></div>

```kotlin
// 1. כרטיס מקור ברשימה או ברשת
Card(
    modifier = Modifier
        .opalusMatchedTransitionSource(
            id = "album-${album.id}",
            cornerRadius = 16.dp,
            containerColor = album.accentColor,
        )
        .opalusTransitionClickable { onOpen(album) }
) { AlbumCover(album) }

// 2. עמוד יעד עם יישור תמונת הגיבור
Image(
    painter = albumPainter,
    contentDescription = null,
    modifier = Modifier
        .fillMaxWidth()
        .height(260.dp)
        .opalusZoomAlignmentTarget(),
)
```

## 4. `OpalusPageTransitions.Ios.FullScreenCover`

- **פיזיקה**: `Effect.Slide`, `SwipeDirection.Down`, `420ms` `OpalusMotionSprings.Standard`, `backgroundAlpha = 0.18f`, `foregroundAlpha = 0f` (עלייה אטומה ללא דעיכה של החזית).
- **שימוש**: עורכים מודאליים במסך מלא, תהליכי התחברות או נגני מדיה בסגנון iOS.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionIosFullScreenCover&amp;lang=he" title="OpalusPageTransitions.Ios.FullScreenCover" loading="lazy"></iframe></div>

## סימוכין מלאים של `OpalusPageTransition` ופרמטרי Zoom

פרמטר | טיפוס | ברירת מחדל | תיאור
---|---|---|---
`effect` | `OpalusPageTransition.Effect` | `Effect.Slide` | מצב מנוע העיבוד (`Slide`, `IosPush`, `IosZoom`, `DepthPush`, `BottomPush`, `SoftFocus`, `CardLift`, `DesktopVertical`, `ContainerTransform`, `MaterialSharedAxisX/Y/Z`, `MaterialFadeThrough`, `MaterialFade`, `Fade`, `None`).
`direction` | `SwipeDirection` | `SwipeDirection.End` | ציר ההחלקה הראשי (`End`, `Start`, `Down`, `Up`).
`durationMillis` / `exitDurationMillis` | `Int` / `Int?` | `350` / `null` | משכי הייחוס במילישניות.
`enterEasing` / `exitEasing` | `Easing` | `FastOutSlowInEasing` | עקומות האצה לאפקטים שאינם קפיציים.
`parallax` | `Float` | `0.28f` | יחס תזוזת הפרלקסה של עמוד הרקע.
`backgroundScale` / `foregroundScale` | `Float` | `1f` | קנה מידה יעד לרקע והתחלתי לחזית.
`backgroundAlpha` / `darkBackgroundAlpha` | `Float` / `Float?` | `0.15f` / `null` | אטימות שכבת ההצללה במצב בהיר וכהה.
`foregroundAlpha` | `Float` | `0f` | שקיפות התחלתית של החזית ב-`progress = 0f`.
`cornerRadius` / `backgroundCornerRadius` | `Dp` | `0.dp` | רדיוס פינות דינמי בזמן המעבר.
`blurRadius` / `backgroundBlurRadius` | `Dp` | `0.dp` | שיא טשטוש GPU (`BlurCrossfade`).
`shadowElevation` | `Dp` | `0.dp` | עומק הצל בשפת השכבה הנעה.
`backGestureRegion` | `BackGestureRegion` | `Anywhere` | `Anywhere` או `LeadingEdge`.
`useSpring` / `springBounce` | `Boolean` / `Float` | `false` / `0f` | מפעיל פיזיקת קפיץ ויחס קפיציות.
`zoomOptions` | `OpalusZoomTransitionOptions` | ברירת מחדל | דגלי מחוות Zoom (`allowDrag`, `allowBackSwipe`, `allowPinch`, `coveredPageScale`, `recedeCoveredPage`).
`zoomPhysics` | `OpalusZoomDismissPhysics` | ברירת מחדל | ספי סגירת Zoom (`panScaleFactor`, `dismissScaleThreshold`, `pinchDismissScale`, `velocityThresholdDpPerSec`, `springStiffness`, `springDampingRatio`).
`scaleCoveredPage` | `Boolean` | `true` | מאפשר או חוסם שינוי גודל של עמוד הרקע.
