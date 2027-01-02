---
title: "סקירה כללית: אפקטי זכוכית"
---

<!-- generated overview by generate-api.mjs -->

פרימיטיבים אופטיים ברמה נמוכה המניעים את כל הספרייה: `LiquidGlassSurface` (`.glassEffect`) ו-`LiquidMetaballContainer` (`GlassEffectContainer`), עם הצללות GPU SDF לאיחוד חלק, שלוש רמות איכות עיבוד וחימום מוקדם אוטומטי מובנה.

## רכיבים

רכיב | מקביל ב-SwiftUI | תיאור | מקרה שימוש
---|---|---|---
[LiquidGlassSurface](../liquid-glass-surface/) | `.glassEffect` | משטח `.glassEffect` מרכזי עם 3 רמות איכות וחימום מוקדם אוטומטי. | כרטיסי זכוכית מותאמים וממשקי מערכת
[LiquidMetaballContainer](../liquid-metaball-container/) | `GlassEffectContainer` | מכל GPU SDF לאיחוד חלק המקביל ל-`GlassEffectContainer`. | מיזוג נוזלי של כפתורים וכדורים

---

## תצורה

הגדר אופטיקה גלובלית, רמת איכות (`Liquid`, `Frosted`, `Solid`), חימום מוקדם של הצללות (`prewarmShaders = true`) והפטיקה טבעית (`hapticsPolicy = LiquidHapticsPolicy.AppleNative`) ישירות ב-`LiquidTheme`. להעמקה ראה [מערכת Liquid Glass](../../guides/liquid-glass/) ו-[אפקטי פריסה וגלילה](../../guides/layout-effects/).

---

## דרישות שימוש

- `LiquidRenderQuality.Liquid` (ששמו הקודם היה `Ultra`) מפעיל שבירה מלאה, סטייה כרומטית ואיחוד מטאבול.
- `LiquidGlassPrewarm` פועל אוטומטית בתוך `LiquidTheme` עם טביעת פריסה `0×0` וגבולות ציור פנימיים של `64dp × 48dp`, ולאחר מכן מסיר את עצמו פעם אחת לכל תהליך.
- לעולם אל תכלול משטח זכוכית בתוך לכידת ה-`layerBackdrop` של עצמו כדי למנוע לולאות משוב רקורסיביות.
