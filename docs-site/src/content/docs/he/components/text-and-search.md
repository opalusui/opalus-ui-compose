---
title: "סקירה כללית: טקסט וחיפוש"
---

<!-- generated overview by generate-api.mjs -->

פקדי הזנת הטקסט והחיפוש תואמים ל-`TextField`, `SecureField`, `TextEditor` ו-`.searchable` של SwiftUI, עם שדות מבוססי מצב של Compose 1.13 ואנימציות חיפוש מטאבול דו-כיווניות.

## רכיבים

רכיב | מקביל ב-SwiftUI | תיאור | מקרה שימוש
---|---|---|---
[LiquidTextField](../liquid-text-field/) | `TextField` | שדה טקסט שובר אור לשורה אחת או מרובת שורות (Compose 1.13). | טפסים, דוא״ל והגדרות
[LiquidSecureField](../liquid-secure-field/) | `SecureField` | שדה סיסמה מוסתר המבוסס על `BasicSecureTextField`. | סיסמאות ואסימוני API
[LiquidTextEditor](../liquid-text-editor/) | `TextEditor` | עורך טקסט מרובה שורות מזכוכית עם מונה תווים אופציונלי. | הערות, תיאורים ותגובות
[LiquidSearchBar](../liquid-search-bar/) | `.searchable` | שורת חיפוש עם פיצול מטאבול דו-כיווני, אסימונים וסרגל תחומים. | חיפוש וסינון רשימות

---

## תצורה

ספק `Backdrop` חי באמצעות `LiquidBackdropBox` כדי שגלולות צפות וחלוניות הצעות יציגו שבירה חדה. השתמש ב-`LiquidTheme(renderQuality = ...)` למעבר בין `Liquid`, `Frosted` ו-`Solid`.

---

## דרישות שימוש

- `LiquidTextField` משתמש ב-`OutputTransformation?` (במקום `VisualTransformation` המיושן).
- `LiquidSecureField` מבוסס על `BasicSecureTextField` וכולל מתג הצגה/הסתרה אופציונלי הניתן להתאמה אישית.
- עבור הצעות וסרגלי תחום ב-`LiquidSearchBar`, השאר מרווח אנכי מתחת לשורת החיפוש.
