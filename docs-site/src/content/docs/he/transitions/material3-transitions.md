---
title: "מעברי Material 3"
description: "הדגמות Compose WebAssembly חיות ומפרטים מלאים עבור כל 6 דפוסי התנועה של Material 3: ContainerTransform, SharedAxisX/Y/Z, FadeThrough ו-Fade."
---

`OpalusPageTransitions.Material3` מממש את כל ארבעת דפוסי המעבר הקנוניים של Material Design 3 (6 קביעות מוגדרות מראש בסך הכול), משודרגים עם קפיצים בעלי שיכוך קריטי של Opalus, קומפוזיציה חוץ-מסכית למניעת הבהוב ומחוות החלקה אינטראקטיבית חזרה.

## 1. `OpalusPageTransitions.Material3.ContainerTransform`

- **תנועה**: `Effect.ContainerTransform`, קפיץ בשיכוך קריטי של `480ms` (`bounce = 0f`), שינוי רדיוס פינות `28.dp`, שכבת החשכה של `13%` במצב בהיר / `21%` במצב כהה.
- **מורפינג ממקור + נסיגה**: כאשר `sourceId` תואם ל-`Modifier.opalusMatchedTransitionSource`, המכולה מתרחבת בצורה חלקה מתוך הכרטיס; אם אין עוגן או שהוא נגלל מחוץ למסך, המעבר נסוג בצורה נקייה לחשיפה בקנה מידה `0.86x` / הגבהה `24.dp`.

<div class="compose-demo" style="height: 450px"><iframe src="../../../compose/index.html?id=transitionM3ContainerTransform&amp;lang=he" title="OpalusPageTransitions.Material3.ContainerTransform" loading="lazy"></iframe></div>

## 2. `OpalusPageTransitions.Material3.SharedAxisX`

- **תנועה**: `Effect.MaterialSharedAxisX`, קפיץ `460ms`, תנועה אופקית של `36.dp` לאורך ציר X עם מעבר שקיפות smoothstep א-סימטרי (הדף היוצא דוהה ב-35% הראשונים, והדף הנכנס מופיע ב-65% הנותרים ללא הבהוב לבן באמצע המעבר).
- **מקרה שימוש**: זרימות אופקיות בין מסכים באותה רמה כגון אשפי הצטרפות, שלבים מודרכים ותצוגות אחיות.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisX&amp;lang=he" title="OpalusPageTransitions.Material3.SharedAxisX" loading="lazy"></iframe></div>

## 3. `OpalusPageTransitions.Material3.SharedAxisY`

- **תנועה**: `Effect.MaterialSharedAxisY`, קפיץ `460ms`, תנועה אנכית של `36.dp` לאורך ציר Y עם מעבר שקיפות smoothstep מסונכרן.
- **מקרה שימוש**: מעברים אנכיים מרשימה לפרטים או ניווט היררכי מוערם.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisY&amp;lang=he" title="OpalusPageTransitions.Material3.SharedAxisY" loading="lazy"></iframe></div>

## 4. `OpalusPageTransitions.Material3.SharedAxisZ`

- **תנועה**: `Effect.MaterialSharedAxisZ`, קפיץ `460ms`; הדף היוצא גדל `1.0x -> 1.08x` בעוד הדף הנכנס גדל `0.90x -> 1.0x` לאורך ציר העומק Z.
- **מקרה שימוש**: מעברים מהורה לילד ללא הטיה כיוונית מרחבית (למשל הגדרות -> דף משנה).

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3SharedAxisZ&amp;lang=he" title="OpalusPageTransitions.Material3.SharedAxisZ" loading="lazy"></iframe></div>

## 5. `OpalusPageTransitions.Material3.FadeThrough`

- **תנועה**: `Effect.MaterialFadeThrough`, קפיץ `460ms`; הדף היוצא מתכווץ בעדינות ל-`0.96x` תוך דעיכה, ולאחר מכן הדף הנכנס גדל מ-`0.92x -> 1.0x` תוך הופעה.
- **מקרה שימוש**: מעבר בין יעדים ראשיים בלתי תלויים (סרגל תחתון או לשוניות ניווט צידי).

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3FadeThrough&amp;lang=he" title="OpalusPageTransitions.Material3.FadeThrough" loading="lazy"></iframe></div>

## 6. `OpalusPageTransitions.Material3.Fade`

- **תנועה**: `Effect.MaterialFade`, כניסה `200ms` / יציאה `80ms`; דעיכה דו-שלבית של Material 3 שבה אטימות המשטח נכנסת במהירות בעוד התוכן גדל בחלקות מ-`0.80x -> 1.0x`.
- **מקרה שימוש**: משטחים חולפים מהירים, חלוניות בדיקה צפות או דיאלוגים קלילים.

<div class="compose-demo" style="height: 440px"><iframe src="../../../compose/index.html?id=transitionM3Fade&amp;lang=he" title="OpalusPageTransitions.Material3.Fade" loading="lazy"></iframe></div>

## דוגמת שימוש

```kotlin
OpalusTransitionHost(
    entries = entries,
    onBack = onBack,
    transition = OpalusPageTransitions.Material3.SharedAxisX,
    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
)
```
