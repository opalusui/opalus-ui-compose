---
title: "סקירה כללית: בחירה וקלט"
---

<!-- generated overview by generate-api.mjs -->

פקדי בחירה וקלט רציף — כולל ההרחבות `LiquidSegmentedControl` עם ידית זכוכית מחליקה ו-`LiquidChip` לשבבי סינון — מספקים פיזיקת טיפות קפיצית ב-4 תת-צעדים, ידיות עדשה אופטית ומשוב Taptic Engine טבעי מסוג `AppleNative`.

## רכיבים

רכיב | מקביל ב-SwiftUI | תיאור | מקרה שימוש
---|---|---|---
[LiquidToggle](../liquid-toggle/) | `Toggle` | מתג טיפה רחב בסגנון iOS 26/27 עם עדשה שוברת אור בגרירה. | הגדרות הפעלה/כיבוי
[LiquidSlider](../liquid-slider/) | `Slider` | מחוון דק ונוזלי עם שנתות בדידות ומשוב הפטי בקצוות. | עוצמת שמע, בהירות וציר זמן
[LiquidStepper](../liquid-stepper/) | `Stepper` | בורר צעדים למספרים שלמים עם מחזוריות וחזרה אוטומטית. | כמויות, טיימרים ומונים
[LiquidPicker](../liquid-picker/) | `Picker` | בורר בסגנון תפריט, מקטעים או גלגל תלת-ממדי עם תחושת שנתות. | בחירת אפשרות אחת מתוך רשימה
[LiquidSegmentedControl](../liquid-segmented-control/) | <span class="opalus-tag opalus-tag-ext">הרחבה</span> | בקר מקטעים נוזלי הניתן לגרירה המבוסס על `LiquidTabBar`. | החלפה בין תצוגות או טווחי זמן
[LiquidChip](../liquid-chip/) | <span class="opalus-tag opalus-tag-ext">הרחבה</span> | שבב סינון זכוכית צף הניתן לבחירה עם פיזיקת לחיצה. | מסננים, תגיות ומתגים מהירים
[LiquidDatePicker](../liquid-date-picker/) | `DatePicker` | בורר תאריך ושעה במצבים קומפקטי, גרפי בגובה קבוע וגלגל. | קביעת תאריכים ושעות
[LiquidColorPicker](../liquid-color-picker/) | `ColorPicker` | בורר צבע עם טבעת קשת, רשת דוגמיות, ספקטרום ומחווני RGB. | צבעי ערכת נושא וכלי ציור

---

## תצורה

עטוף ב-`LiquidTheme` (ברירת המחדל `hapticsPolicy = LiquidHapticsPolicy.AppleNative`) וב-`LiquidBackdropBox`. התאם משוב הפטי לכל פקד באמצעות `LiquidHapticsPolicy.withOverrides(...)` או `Modifier.liquidSensoryFeedback(...)`.

---

## דרישות שימוש

- `LiquidToggle` ו-`LiquidSlider` קוראים ל-`prepare()` ברגע הנגיעה להקטנת השהיית ה-Taptic ב-iOS.
- `LiquidDatePicker` (`Graphical`) מגביל את הרוחב ל-`340.dp` עם רשת קבועה של 6 שבועות למניעת קפיצות גובה במעבר בין חודשים.
- מצב החלונית הקופצת של `LiquidColorPicker` תומך הן בעיגון דקלרטיבי והן ב-`SurfaceController.showLiquidPopover`.
