---
title: "סקירה כללית: רשימות ומכלים"
---

<!-- generated overview by generate-api.mjs -->

מכלים מקובצים תואמים ל-`List`, `Table`, `DisclosureGroup`, `GroupBox`, `LabeledContent` ו-`ContentUnavailableView` של SwiftUI. בהתאם להנחיות iOS 26 HIG, כרטיסי שכבת התוכן משתמשים כברירת מחדל במשטחי `Solid` אטומים לקריאות חדה.

## רכיבים

רכיב | מקביל ב-SwiftUI | תיאור | מקרה שימוש
---|---|---|---
[LiquidList](../liquid-list/) | `List` | רשימה מקובצת בסגנון iOS 26 עם משטח `Solid` חד כברירת מחדל. | הגדרות, טפסים ותפריטים
[LiquidSwipeActionsRow](../liquid-swipe-actions-row/) | <span class="opalus-tag opalus-tag-ext">הרחבה</span> | שורת פעולות הנחשפות בהחלקה מהתחלה או מהסוף עם הפטיקת סף. | מחיקה, ארכיון והצמדת שורות
[LiquidTable](../liquid-table/) | `Table` | טבלת נתונים מרובת עמודות עם מיון ובחירת שורות. | רשומות מובנות והשוואות
[LiquidDisclosureGroup](../liquid-disclosure-group/) | `DisclosureGroup` | מכל אקורדיון מתקפל עם חץ מסתובב. | שאלות נפוצות ואפשרויות מתקדמות
[LiquidGroupBox](../liquid-group-box/) | `GroupBox` | כרטיס תוכן מעוגל עם כותרת אופציונלית. | קיבוץ מדדים או שדות קשורים
[LiquidLabeledContent](../liquid-labeled-content/) | `LabeledContent` | שורת מפתח-ערך עם תווית, כותרת משנה וערך מיושרים. | מאפייני פרטים והגדרות
[LiquidContentUnavailableView](../liquid-content-unavailable-view/) | `ContentUnavailableView` | תצוגת מציין מקום מובנית למצבים ריקים, שגיאות או חוסר תוצאות. | מצבים ריקים ומסכי אופליין

---

## תצורה

העבר `surfaceStyle = LiquidGlassDefaults.regular()` או `frosted()` כאשר תרצה מכלי זכוכית שקופים למחצה במקום כרטיס ה-`solid()` כברירת מחדל.

---

## דרישות שימוש

- פקדים אינטראקטיביים בתוך `LiquidListRow` (כגון `LiquidToggle`) צורכים אירועי מצביע לפני הפעלת הדגשת השורה.
- שורות הרסניות מפעילות `Notification(Warning)` תחת `AppleNative`; שורות רגילות נשארות שקטות אלא אם משתמשים ב-`Expressive`.
- פעולות החלקה מסופקות באמצעות `LiquidSwipeActionsRow` עם משוב הפטי אוטומטי בסף של 42%.
