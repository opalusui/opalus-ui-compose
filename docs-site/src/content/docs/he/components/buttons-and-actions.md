---
title: "סקירה כללית: כפתורים ופעולות"
---

<!-- generated overview by generate-api.mjs -->

רכיבי הפעולה תואמים לכפתורים, לתפריטים ולתפריטי ההקשר של SwiftUI — בנוסף להרחבת כפתור הסמל העגול `LiquidIconButton` — עם משטחי Liquid Glass של iOS 26/27, עיוות אלסטי בלחיצה וניתוב הפטי טבעי מסוג `AppleNative`.

## רכיבים

רכיב | מקביל ב-SwiftUI | תיאור | מקרה שימוש
---|---|---|---
[LiquidButton](../liquid-button/) | `Button` | כפתור Liquid Glass עם 7 סגנונות חומר ופיזיקת לחיצה קפיצית. | פעולות ראשיות ומשניות
[LiquidIconButton](../liquid-icon-button/) | <span class="opalus-tag opalus-tag-ext">הרחבה</span> | כפתור סמל עגול מזכוכית לסמלים ופעולות בסרגל כלים. | כפתורי חזרה, הוספה, סגירה ומועדפים
[LiquidEditButton](../liquid-edit-button/) | `EditButton` | כפתור החלפה עריכה / סיום עם מעבר חלק בגלולה אחת. | החלפת מצב עריכה ברשימה
[LiquidPasteButton](../liquid-paste-button/) | `PasteButton` | כפתור סמנטי להדבקה מהלוח. | הדבקה מהירה מהלוח
[LiquidLink](../liquid-link/) | `Link` | כפתור Liquid בסגנון קישור עם סמל קישור חיצוני. | פתיחת כתובות URL או תיעוד חיצוני
[LiquidShareLink](../liquid-share-link/) | `ShareLink` | כפתור שיתוף סמנטי עם סמל השיתוף של iOS. | פתיחת תפריט שיתוף או ייצוא
[LiquidControlGroup](../liquid-control-group/) | `ControlGroup` | גלולה מאוחדת לקבוצת פעולות קשורות. | קבוצות גזירה / העתקה / הדבקה
[LiquidMenu](../liquid-menu/) | `Menu` | תפריט זכוכית עם מורפינג, מקטעים, קיצורי מקשים ותתי-תפריטים. | תפריטי פעולות ומיון
[LiquidContextMenu](../liquid-context-menu/) | `.contextMenu` | תצוגה מוגבהת בלחיצה ארוכה או קליק ימני עם תפריט פעולות צף. | פעולות הקשר לכרטיסים ושורות

---

## תצורה

הוסף את `opalus-ui-liquid` ועטוף את המסך ב-`LiquidTheme` וב-`LiquidBackdropBox` כדי שהכפתורים והתפריטים ידגמו את הרקע בזמן אמת. ראה [LiquidGlassSurface](../liquid-glass-surface/) לערכות החומר (`regular`, `prominent`, `clear`, `solid`).

---

## דרישות שימוש

- ניתן למקם כפתורים וקבוצות פקדים ישירות בתוך כל `Row`, `Column` או `Box` רגיל.
- תחת `LiquidHapticsPolicy.AppleNative`, כפתורים רגילים נשארים שקטים, בעוד שתפקיד `Destructive`, הטריגר של `LiquidMenu` ולחיצה ארוכה ב-`LiquidContextMenu` מפעילים משוב Taptic טבעי.
- קריאות אימפרטיביות ל-`SurfaceController.showLiquidMenu` / `showLiquidPopover` דורשות `SurfaceHost` בשורש.
