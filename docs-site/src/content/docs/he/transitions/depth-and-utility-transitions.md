---
title: "מעברי עומק, טשטוש, כרטיס ושירות"
description: "הדגמות Compose WebAssembly חיות ופרמטרים פיזיקליים מלאים עבור HorizontalDepthPush, VerticalDepthPush, CardExpansion, BlurCrossfade, VerticalFadeThrough, Crossfade ו-None."
---

מעבר לדפוסים הייעודיים של iOS ושל Material 3, `OpalusPageTransitions` מספק 7 מעברים אקספרסיביים של עומק, טשטוש אופטי, כרטיס קפיצי, שולחן עבודה ומעברי שירות.

## 1. `OpalusPageTransitions.HorizontalDepthPush`

- **פיזיקה**: `Effect.DepthPush`, קפיץ `420ms`, `parallax = 0.12f`, `backgroundScale = 0.93f`, `cornerRadius = 26.dp`, `backgroundCornerRadius = 22.dp`, שכבת החשכה `18%` בהיר / `40%` כהה, `SwipeDirection.End`.
- **מקרה שימוש**: אפליקציות עריכתיות או מרובות שכבות כרטיסים שבהן הדף המכוסה נסוג בחלקות אל עומק תלת-ממדי.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionHorizontalDepthPush&amp;lang=he" title="OpalusPageTransitions.HorizontalDepthPush" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.VerticalDepthPush`

- **פיזיקה**: `Effect.BottomPush`, קפיץ `420ms`, `SwipeDirection.Down`, `parallax = 0.22f`, `backgroundScale = 0.96f`, `cornerRadius = 26.dp`, `backgroundCornerRadius = 18.dp`, שכבת החשכה `18%` בהיר / `40%` כהה.
- **מקרה שימוש**: גיליונות מודאליים העולים מלמטה ומקטינים בעדינות את כרטיס האפליקציה שמתחת (אסתטיקת ערימת גיליונות של iOS).

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionVerticalDepthPush&amp;lang=he" title="OpalusPageTransitions.VerticalDepthPush" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.CardExpansion`

- **פיזיקה**: `Effect.CardLift`, קפיץ קופצני `420ms` (`bounce = 0.14f`), `backgroundScale = 0.95f`, `cornerRadius = 28.dp`, `backgroundCornerRadius = 18.dp`, שכבת החשכה `14%` בהיר / `23%` כהה, `SwipeDirection.Down`. תומך ב-`opalusMatchedTransitionSource` (נסוג להגבהה של `56.dp` + קנה מידה `0.92x`).
- **מקרה שימוש**: התרחבות כרטיס קופצנית ואקספרסיבית עבור פידים, נגני מוזיקה ופריטי חנות.

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionCardExpansion&amp;lang=he" title="OpalusPageTransitions.CardExpansion" loading="lazy"></iframe></div>

## 4. `OpalusPageTransitions.BlurCrossfade`

- **פיזיקה**: `Effect.SoftFocus`, קפיץ `420ms`, `blurRadius = 12.dp` (חזית), `backgroundBlurRadius = 14.dp` (דף מכוסה), `foregroundScale = 1.025f`, אפקט GPU תחום מסוג `RenderEffect`.
- **מקרה שימוש**: מעברי מיקוד רך אופטיים המשתלבים בטבעיות עם משטחי Liquid Glass של Opalus.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionBlurCrossfade&amp;lang=he" title="OpalusPageTransitions.BlurCrossfade" loading="lazy"></iframe></div>

## 5. `OpalusPageTransitions.VerticalFadeThrough`

- **פיזיקה**: `Effect.DesktopVertical`, קפיץ `420ms`, מעבר דעיכה עוקב עם תזוזה אנכית עדינה של `24.dp`. שומר בצורה נקייה על מצב הגלילה של הדף המכוסה בעת חזרה.
- **מקרה שימוש**: סביבות עבודה בשולחן עבודה, ווב וטאבלט שבהן החלקה אופקית ברוחב מלא מרגישה מוגזמת.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionVerticalFadeThrough&amp;lang=he" title="OpalusPageTransitions.VerticalFadeThrough" loading="lazy"></iframe></div>

## 6. `OpalusPageTransitions.Crossfade`

- **פיזיקה**: `Effect.Fade`, דעיכה צולבת של `280ms`.
- **מקרה שימוש**: מעבר שקיפות נקי וניטרלי עם הסחת דעת מרחבית מינימלית.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionCrossfade&amp;lang=he" title="OpalusPageTransitions.Crossfade" loading="lazy"></iframe></div>

## 7. `OpalusPageTransitions.None`

- **פיזיקה**: `Effect.None`, מעבר מיידי של `0ms` (אפס תנועה).
- **מקרה שימוש**: מצב נגישות של הפחתת תנועה, בדיקות UI אוטומטיות או החלפות נתיבים מיידיות.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionNone&amp;lang=he" title="OpalusPageTransitions.None" loading="lazy"></iframe></div>
