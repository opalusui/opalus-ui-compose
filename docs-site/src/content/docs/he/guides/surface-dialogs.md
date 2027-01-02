---
title: דיאלוגים אסינכרוניים ו-SurfaceHost
description: ארכיטקטורת דיאלוגים מודאליים מבוססת Coroutines מתוך opalus-ui-core עבור Material 3 ו-Liquid Glass.
---

`opalus-ui-core` מספק ארכיטקטורת שכבות מודאליות מבוססת Coroutines המבטלת ניהול דגלים בוליאניים (`showDialog = true/false`) ומונעת הרכבות מחדש מיותרות. הפעל התראות, אישורים, דיאלוגים מותאמים ותצוגות Liquid Glass ישירות מכל פונקציית `suspend`.

<div class="compose-demo" style="height: 360px"><iframe src="../../../compose/index.html?id=SurfaceHost&amp;lang=he" title="SurfaceHost" loading="lazy"></iframe></div>

## ארכיטקטורה: `SurfaceHost`, `useSurface()` ו-`SurfaceController`

עטוף את שורש האפליקציה **פעם אחת** ב-`SurfaceHost`, ולאחר מכן קבל את ה-`SurfaceController` הפעיל מכל מקום באמצעות `useSurface()`:

ממשק API | סוג | תיאור
---|---|---
`SurfaceHost` | Composable | מכל שורש המספק `LocalSurfaceHost` ומציג שכבות פעילות בשכבה עליונה מנותקת.
`useSurface()` | Hook | מחזיר את ה-`SurfaceController` הפעיל מתוך CompositionLocal.
`show(surface)` | `suspend fun <T>` | מציג `Surface<T>` ומשהה עד לפתרון באמצעות `state.resolve(value)`.
`getSurface(id)` | מתודה | מאתר שכבה פעילה לפי מזהה.
`removeSurface(id)` | `suspend fun` | סוגר שכבה מסוימת בצורה בטוחה.
`clear()` | `suspend fun` | פונקציה מוגנת Mutex הסוגרת מיידית את כל השכבות הפתוחות.

```kotlin
@Composable
fun App() {
    MaterialTheme {
        SurfaceHost {
            MainNavigation()
        }
    }
}
```

## ממשקי דיאלוגים מבוססי Coroutines ל-Material 3

גש להרחבות Material 3 באמצעות `controller.dialogs`:

### `controller.dialogs.alert(...)`

משהה עד שהמשתמש מאשר או סוגר את הדיאלוג:

```kotlin
scope.launch {
    controller.dialogs.alert(
        title = "הסנכרון הושלם",
        message = "142 פריטים סונכרנו בהצלחה לאחסון המרוחק.",
        okText = "אישור"
    )
    // ממשיך מיד לאחר הסגירה
}
```

### `controller.dialogs.confirm(...)`

מחזיר `Boolean?` תלת-מצבי: `true` (אושר), `false` (בוטל) או `null` (נסגר בלחיצה בחוץ או חזרה). הגדר `ConfirmDialogType.Dangerous` להדגשת פעולות הרסניות באדום:

```kotlin
scope.launch {
    val confirmed = controller.dialogs.confirm(
        title = "מחיקת מאגר",
        message = "לא ניתן לבטל פעולה זו.",
        confirmText = "מחק לצמיתות",
        cancelText = "שמור",
        options = ConfirmDialogOptions().apply {
            type = ConfirmDialogType.Dangerous
            properties = DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = false
            )
        }
    )
    when (confirmed) {
        true -> executeDeletion()
        false -> Unit
        null -> Unit
    }
}
```

### `controller.dialogs.custom<T> { close -> ... }`

תשתית גנרית לתוכן Composable חופשי המחזיר ערך מוקלד `T?`:

```kotlin
enum class ExportFormat { PDF, CSV, JSON }

suspend fun pickFormat(controller: SurfaceController): ExportFormat? =
    controller.dialogs.custom<ExportFormat> { close ->
        DialogContent(
            header = { DialogHeader(title = "בחר פורמט ייצוא") },
            actions = listOf({
                DialogAction(onClick = { close(null) }) { Text("ביטול") }
            })
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExportFormat.entries.forEach { format ->
                    Button(onClick = { close(format) }) { Text(format.name) }
                }
            }
        }
    }
```

### חריצי Material 3 (`DialogContent`, `DialogHeader`, `DialogAction`)

<div class="compose-demo" style="height: 320px"><iframe src="../../../compose/index.html?id=DialogContent&amp;lang=he" title="DialogContent" loading="lazy"></iframe></div>

רכיב | תפקיד
---|---
`DialogContent(header, actions, shape, color, content)` | מכל Material 3 מעוצב עם צורת `extraLarge` והגבהת `surfaceContainerHigh`.
`DialogHeader(icon, title)` | כותרת עליונה עם סמל אופציונלי.
`DialogAction(onClick, type, content)` | כפתור פעולה התומך ב-`DialogActionType.Common` (ראשי) ו-`DialogActionType.Dangerous` (אדום שגיאה).

## שילוב עם `opalus-ui-liquid`

אותו `SurfaceHost` בשורש מניע גם את התצוגות האימפרטיביות של Liquid Glass:

- `controller.showLiquidAlert(...)`
- `controller.showLiquidConfirmationDialog(...)`
- `controller.showLiquidSheet(...)`
- `controller.showLiquidPopover(...)`

ראה [סקירה כללית: חלוניות והצגות](../../components/presentations/) לדוגמאות דקלרטיביות ואימפרטיביות מלאות.

## מגירות תחתונות (`controller.drawers.custom`)

בנוסף ל-`controller.dialogs`, המודול `opalus-ui-core` מספק את `SurfaceController.drawers.custom` (`io.github.opalusui.opalus.ui.material3.drawer`) למגירות תחתונות המחזירות ערך מוקלד `T?`:

```kotlin
val selected = controller.drawers.custom<String>(
    options = CustomDrawerOptions(
        dismissOnClickOutside = true,
        maxHeight = 420.dp,
    )
) { close ->
    Text("בחר אפשרות")
    Button(onClick = { close("confirmed") }) { Text("אישור") }
}
```

פרמטר (`CustomDrawerOptions`) | טיפוס | ברירת מחדל | תיאור
---|---|---|---
`enterTransition` | `EnterTransition` | `slideInVertically + fadeIn` (300ms) | אנימציית כניסת המגירה.
`exitTransition` | `ExitTransition` | `slideOutVertically + fadeOut` (250ms) | אנימציית יציאת המגירה.
`scrimColor` | `Color` | `Color.Black.copy(alpha = 0.32f)` | צבע שכבת ההצללה מאחורי המגירה.
`dismissOnClickOutside` | `Boolean` | `true` | סוגר את המגירה בהקשה מחוץ לה.
`drawerHeight` | `Dp?` | `null` | גובה קבוע (`null` מתאים לתוכן).
`maxHeight` | `Dp?` | `null` | גובה מרבי (`null` ללא הגבלה).
