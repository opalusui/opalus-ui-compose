---
title: Async Dialogs & SurfaceHost
description: Coroutine-driven modal dialog architecture from opalus-ui-core, powering both Material 3 dialogs and Liquid Glass presentations.
---

`opalus-ui-core` provides a coroutine-driven modal overlay architecture that eliminates boolean state lifting (`showDialog = true/false`) and prevents unnecessary recomposition. Invoke alerts, confirmations, custom typed dialogs, and Liquid Glass presentations directly from any `suspend` function.

<div class="compose-demo" style="height: 360px"><iframe src="../../compose/index.html?id=SurfaceHost" title="SurfaceHost" loading="lazy"></iframe></div>

## Architecture: `SurfaceHost`, `useSurface()`, and `SurfaceController`

Wrap your application root **once** with `SurfaceHost`, then retrieve the active `SurfaceController` anywhere in the subtree with `useSurface()`:

API | Kind | Description
---|---|---
`SurfaceHost` | Composable | Root container that provides `LocalSurfaceHost` and renders active overlays on a decoupled top layer.
`useSurface()` | Hook | Returns the active `SurfaceController` from composition local.
`show(surface)` | `suspend fun <T>` | Presents a `Surface<T>` overlay and suspends until resolved via `state.resolve(value)`.
`getSurface(id)` | Method | Looks up an active surface by ID.
`removeSurface(id)` | `suspend fun` | Dismisses a specific overlay safely.
`clear()` | `suspend fun` | Mutex-locked helper that dismisses all open surfaces immediately.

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

## Material 3 Suspend Dialog APIs

Access Material 3 dialog extensions via `controller.dialogs`:

### `controller.dialogs.alert(...)`

Suspends until the user taps the acknowledgment button or dismisses the dialog:

```kotlin
scope.launch {
    controller.dialogs.alert(
        title = "Sync Complete",
        message = "Successfully synchronized 142 items with remote storage.",
        okText = "Acknowledge"
    )
    // Resumes immediately after dismissal
}
```

### `controller.dialogs.confirm(...)`

Returns a tri-state `Boolean?`: `true` (confirmed), `false` (cancelled), or `null` (dismissed outside or back press). Set `ConfirmDialogType.Dangerous` to highlight destructive actions in error red:

```kotlin
scope.launch {
    val confirmed = controller.dialogs.confirm(
        title = "Delete Repository",
        message = "This action cannot be undone.",
        confirmText = "Delete Permanently",
        cancelText = "Keep",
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

Generic foundation for arbitrary composable content returning a strongly typed value `T?`:

```kotlin
enum class ExportFormat { PDF, CSV, JSON }

suspend fun pickFormat(controller: SurfaceController): ExportFormat? =
    controller.dialogs.custom<ExportFormat> { close ->
        DialogContent(
            header = { DialogHeader(title = "Select Export Format") },
            actions = listOf({
                DialogAction(onClick = { close(null) }) { Text("Cancel") }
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

### M3 Slot Composables (`DialogContent`, `DialogHeader`, `DialogAction`)

<div class="compose-demo" style="height: 320px"><iframe src="../../compose/index.html?id=DialogContent" title="DialogContent" loading="lazy"></iframe></div>

Composable | Role
---|---
`DialogContent(header, actions, shape, color, content)` | Pre-styled Material 3 container with `extraLarge` shape and `surfaceContainerHigh` elevation.
`DialogHeader(icon, title)` | Top headline slot with optional leading/top icon.
`DialogAction(onClick, type, content)` | Action button supporting `DialogActionType.Common` (primary) and `DialogActionType.Dangerous` (error red).

## Integration with `opalus-ui-liquid`

The exact same root `SurfaceHost` also powers imperative Liquid Glass presentations:

- `controller.showLiquidAlert(...)`
- `controller.showLiquidConfirmationDialog(...)`
- `controller.showLiquidSheet(...)`
- `controller.showLiquidPopover(...)`

See [Presentations Overview](../components/presentations/) for full declarative and imperative examples.
## Bottom Drawers (`controller.drawers.custom`)

In addition to `controller.dialogs`, `opalus-ui-core` provides `SurfaceController.drawers.custom` (`io.github.opalusui.opalus.ui.material3.drawer`) for slide-up bottom drawers returning a typed result `T?`:

```kotlin
val selected = controller.drawers.custom<String>(
    options = CustomDrawerOptions(
        dismissOnClickOutside = true,
        maxHeight = 420.dp,
    )
) { close ->
    Text("Choose an option")
    Button(onClick = { close("confirmed") }) { Text("Confirm") }
}
```

Parameter (`CustomDrawerOptions`) | Type | Default | Description
---|---|---|---
`enterTransition` | `EnterTransition` | `slideInVertically + fadeIn` (300ms) | Drawer entrance animation.
`exitTransition` | `ExitTransition` | `slideOutVertically + fadeOut` (250ms) | Drawer exit animation.
`scrimColor` | `Color` | `Color.Black.copy(alpha = 0.32f)` | Backdrop scrim color behind the drawer.
`dismissOnClickOutside` | `Boolean` | `true` | Closes the drawer when tapping outside.
`drawerHeight` | `Dp?` | `null` | Fixed drawer height (`null` wraps content).
`maxHeight` | `Dp?` | `null` | Maximum drawer height (`null` = unconstrained).
