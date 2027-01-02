---
title: פינות קונצנטריות ואפקטי קצה גלילה
description: פינות מקוננות קונצנטריות מתמטיות והתמוססות קצה גלילה DstIn התואמות ל-SwiftUI.
---

Opalus UI מספק שני כלי פריסה בסיסיים המבטיחים הרמוניה גיאומטרית מדויקת וגבולות גלילה קריאים מתחת לסרגלי ניווט צפים של Liquid Glass.

## `ConcentricRoundedShape`

`ConcentricRoundedShape` מיישר את קימור הפינות של מכלים מקוננים לפי הנוסחה הקונצנטרית המדויקת:

```text
R_inner = max(0, R_outer - inset)
```

מכיוון שהוא יורש מ-`CornerBasedShape`, עדשת השבירה של GPU SDF פועלת בצורה חלקה על כרטיסי זכוכית מקוננים ללא אי-התאמה בפינות.

פרמטר | טיפוס | ברירת מחדל | תיאור
---|---|---|---
`outerCornerRadius` | `Dp` | נדרש | רדיוס הפינה של המכל העוטף.
`inset` | `Dp` | נדרש | מרחק הריפוד האחיד המופחת מהרדיוס החיצוני.

```kotlin
Box(modifier = Modifier.padding(8.dp)) {
    LiquidGlassSurface(
        shape = ConcentricRoundedShape(outerCornerRadius = 28.dp, inset = 8.dp)
    ) {
        Text("פינה קונצנטרית 20.dp")
    }
}
```

## `Modifier.liquidScrollEdgeEffect`

תואם ל-`.scrollEdgeEffectStyle(_:for:)` של SwiftUI על ידי החלת `CompositingStrategy.Offscreen` עם מסכת שקיפות `BlendMode.DstIn` בקצה העליון ו/או התחתון של אזור גלילה. התוכן מתמוסס בעדינות מאחורי סרגלי כלים צפים ו-[LiquidTabBar](../../components/liquid-tab-bar/).

פרמטר | טיפוס | ברירת מחדל | תיאור
---|---|---|---
`style` | `LiquidScrollEdgeStyle` | `Automatic` | `Soft` (דעיכה רכה ב-4 עצירות), `Hard` (גבול חד) או `Hidden` (ללא מסכה).
`edges` | `LiquidScrollEdges` | `top = true, bottom = true` | בוחר אילו קצוות אנכיים יקבלו את מסכת הדעיכה.
`extent` | `Dp` | `48.dp` | עומק אנכי של אזור הדעיכה בקצוות הפעילים.

```kotlin
LazyColumn(
    modifier = Modifier
        .fillMaxSize()
        .liquidScrollEdgeEffect(
            style = LiquidScrollEdgeStyle.Soft,
            edges = LiquidScrollEdges(top = true, bottom = true),
            extent = 48.dp
        )
) {
    items(items) { item ->
        RowItem(item)
    }
}
```
