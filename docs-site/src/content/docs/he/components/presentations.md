---
title: "סקירה כללית: חלוניות והצגות"
---

<!-- generated overview by generate-api.mjs -->

שכבות ההצגה משחזרות את `.alert`, `.confirmationDialog`, `.sheet`, `.popover` ו-`.inspector` של SwiftUI — לצד ההרחבות `LiquidToast` ו-`LiquidTipView` — עם ממשקי API דקלרטיביים לצד ממשקי `SurfaceController.showLiquid*` מבוססי Coroutines.

## רכיבים

רכיב | מקביל ב-SwiftUI | תיאור | מקרה שימוש
---|---|---|---
[LiquidAlert](../liquid-alert/) | `.alert` | תיבת התראה מזכוכית בסגנון iOS 26 (דקלרטיבי ו-Surface API). | אישורים ואזהרות קריטיות
[LiquidConfirmationDialog](../liquid-confirmation-dialog/) | `.confirmationDialog` | גיליון פעולות תחתון עם גלולת ביטול מופרדת. | פעולות הרסניות וגיליונות אפשרויות
[LiquidSheet](../liquid-sheet/) | `.sheet` | גיליון מודאלי נגרר עם נקודות עצירה Compact / Medium / Large. | עורכים, מסננים ותצוגות פרטים
[LiquidPopover](../liquid-popover/) | `.popover` | חלונית קופצת מזכוכית עם מורפינג, צללים סימטריים ו-Surface API. | כלים מעוגנים ותפריטים מקוננים
[LiquidInspector](../liquid-inspector/) | `.inspector` | חלונית פרטים צדדית לשולחן עבודה וטאבלט. | מאפייני מסמך ועורכים
[LiquidToast](../liquid-toast/) | <span class="opalus-tag opalus-tag-ext">הרחבה</span> | הודעת טוסט צפה בסגנון Dynamic Island עם הפטיקה סמנטית. | אישורי שמירה והתראות מצב קצרות
[LiquidTipView](../liquid-tip-view/) | <span class="opalus-tag opalus-tag-ext">הרחבה</span> | כרטיס טיפ בסגנון TipKit עם מעברי `visible` מונפשים. | גילוי תכונות והדרכה בתוך המסך

---

## תצורה

עטוף את שורש האפליקציה ב-`SurfaceHost` (מתוך `opalus-ui-core`) כדי להשתמש ב-`useSurface().showLiquidPopover`, `showLiquidAlert`, `showLiquidSheet` ו-`showLiquidConfirmationDialog`. לפרטים מלאים ראה [דיאלוגים אסינכרוניים ו-SurfaceHost](../../guides/surface-dialogs/).

---

## דרישות שימוש

- `LiquidPopover` ו-`LiquidMenu` משתמשים ב-`LiquidSurfaceMorph` בשלב הציור וב-`CompositingStrategy.ModulateAlpha` כך שצללי הטריגר והכרטיס דוהים בצורה חלקה ללא חיתוך מרובע.
- `LiquidToast` מפעיל אוטומטית משוב הפטי סמנטי מסוג `Success` / `Warning` / `Error` בעת ההופעה.
- `LiquidTipView` תומך ב-`visible: Boolean = true` עבור מעברי כניסה ויציאה מונפשים בסגנון iOS TipKit.
