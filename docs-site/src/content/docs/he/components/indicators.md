---
title: "סקירה כללית: מחוונים"
---

<!-- generated overview by generate-api.mjs -->

מחווני התקדמות, מדי חוגה והרחבות המחוון של Opalus (`LiquidBadge`, `LiquidPageControl` ו-`LiquidPullToRefreshIndicator`) כוללים מילויים מונפשי קפיץ, מעברי צבע מרובי עצירות ומשטחי Liquid Glass צפים אופציונליים.

## רכיבים

רכיב | מקביל ב-SwiftUI | תיאור | מקרה שימוש
---|---|---|---
[LiquidProgressView](../liquid-progress-view/) | `ProgressView` | מחוון התקדמות קווי ועגול במצבים מוגדר ובלתי מוגדר. | הורדות, העלאות וטעינה
[LiquidGauge](../liquid-gauge/) | `Gauge` | מד קווי, חוגה של 270° וטבעת של 360° עם מעברי צבע. | מעבד, סוללה ומדדי בריאות
[LiquidBadge](../liquid-badge/) | <span class="opalus-tag opalus-tag-ext">הרחבה</span> | תג נקודה, מונה מספרי או תווית קצרה עם ניגודיות אוטומטית. | מוני הודעות שלא נקראו ונקודות סטטוס
[LiquidPageControl](../liquid-page-control/) | <span class="opalus-tag opalus-tag-ext">הרחבה</span> | מחוון עמודים בגלולה עם נקודה פעילה מונפשת. | מסכי היכרות וקרוסלות
[LiquidPullToRefreshIndicator](../liquid-pull-to-refresh-indicator/) | <span class="opalus-tag opalus-tag-ext">הרחבה</span> | טיפת משיכה לרענון גמישה עם משוב הפטי בסף ההפעלה. | רענון פידים ורשימות

---

## תצורה

הפעל `inGlassPlatter = true` בעת ריחוף מחוונים מעל תמונות או רשימות נגללות כדי לשמור על קריאות עם שבירה עדינה.

---

## דרישות שימוש

- העבר `progress = null` אל `LiquidProgressView` עבור אנימציית טעינה אינסופית בלתי מוגדרת.
- `LiquidGauge` תוחם את גלישת הקפיץ כך שהתצוגה לעולם אינה חורגת מ-`0%..100%`.
- `LiquidPullToRefreshIndicator` מפעיל מכה קלה פעם אחת כאשר `pullProgress` חוצה `>= 1f`.
