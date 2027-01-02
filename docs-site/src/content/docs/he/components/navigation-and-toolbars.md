---
title: "סקירה כללית: ניווט וסרגלי כלים"
---

<!-- generated overview by generate-api.mjs -->

רכיבי הניווט — כולל כותרות גדולות/מתקפלות ב-`LiquidNavigationBar` והרחבת כדור החיפוש הנפרד `LiquidTabSearchOrb` — משחזרים סרגלי לשוניות צפים, תצוגות מפוצלות, סרגלי צד וסרגלי כלים תחתונים של iOS 26/27 עם הגדלת עדשת רקע משולשת וחיתוך גיאומטרי נגד רפאים.

## רכיבים

רכיב | מקביל ב-SwiftUI | תיאור | מקרה שימוש
---|---|---|---
[LiquidTabBar](../liquid-tab-bar/) | `TabView` | סרגל לשוניות צף עם טיפת זכוכית ועדשה משולשת בסגנון iOS 26/27. | ניווט ראשי באפליקציה
[LiquidTabSearchOrb](../liquid-tab-search-orb/) | <span class="opalus-tag opalus-tag-ext">הרחבה</span> | כדור חיפוש עגול עצמאי הנפתח עם כפתור ביטול במטאבול. | חיפוש צף לצד סרגל הלשוניות של iOS 26
[LiquidNavigationSplitView](../liquid-navigation-split-view/) | `NavigationSplitView` | מכל דו-עמודי (סרגל צד + פרטים) לטאבלט ולשולחן עבודה. | ממשקי אב-בן אדפטיביים
[LiquidNavigationBar](../liquid-navigation-bar/) | <span class="opalus-tag opalus-tag-ext">הרחבה</span> | סרגל ניווט עליון צף בסגנון iOS 26/27 (כותרת Inline ו-Large). | כותרות עמוד ופעולות חזרה
[LiquidFloatingToolbar](../liquid-floating-toolbar/) | `.toolbar` | סרגל פעולות צף תחתון בצורת גלולה עם תגים וכפתורים בולטים. | סרגלי פעולות הקשריים בתחתית המסך

---

## תצורה

ספק רקע נגלל באמצעות `LiquidBackdropBox` כדי ש-`LiquidTabBar` ו-`LiquidFloatingToolbar` ישברו את התוכן שמתחת בזמן אמת. לתצורה מלאה ראה [מערכת Liquid Glass](../../guides/liquid-glass/) ו-[מערכת ההפטיקה הטבעית](../../guides/haptics/).

---

## דרישות שימוש

- `LiquidTabBar` שומר מרווח נוסף סביב המשטח כדי שהטיפה הפעילה תוכל להתרחב ולגלוש בצורה חלקה.
- מעבר בין לשוניות מפעיל `TabBarCross` (הפטיקה `Selection`); שחרור מקבע עם `TabBarCommit` (מכה `Light`).
- שלב את `LiquidNavigationSplitView` עם בדיקות רוחב אדפטיביות לפריסות טלפון מול טאבלט ושולחן עבודה.
