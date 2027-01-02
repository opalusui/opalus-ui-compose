---
title: Dialogues asynchrones et SurfaceHost
description: Architecture de dialogues modaux pilotée par coroutines de opalus-ui-core pour Material 3 et les présentations Liquid Glass.
---

`opalus-ui-core` fournit une architecture de superpositions modales pilotée par coroutines qui élimine la remontée d’état booléen (`showDialog = true/false`) et évite les recompositions inutiles. Appelez alertes, confirmations, dialogues typés et présentations Liquid Glass directement depuis n’importe quelle fonction `suspend`.

<div class="compose-demo" style="height: 360px"><iframe src="../../../compose/index.html?id=SurfaceHost&amp;lang=fr" title="SurfaceHost" loading="lazy"></iframe></div>

## Architecture : `SurfaceHost`, `useSurface()` et `SurfaceController`

Enveloppez la racine de votre application **une seule fois** avec `SurfaceHost`, puis récupérez le `SurfaceController` actif n’importe où avec `useSurface()` :

API | Type | Description
---|---|---
`SurfaceHost` | Composable | Conteneur racine qui fournit `LocalSurfaceHost` et rend les superpositions actives sur une couche supérieure dédiée.
`useSurface()` | Hook | Renvoie le `SurfaceController` actif depuis le CompositionLocal.
`show(surface)` | `suspend fun <T>` | Affiche une `Surface<T>` et suspend jusqu’à résolution via `state.resolve(value)`.
`getSurface(id)` | Méthode | Recherche une surface active par identifiant.
`removeSurface(id)` | `suspend fun` | Ferme proprement une superposition spécifique.
`clear()` | `suspend fun` | Utilitaire protégé par mutex qui ferme immédiatement toutes les surfaces ouvertes.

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

## API de dialogues suspendus Material 3

Accédez aux extensions Material 3 via `controller.dialogs` :

### `controller.dialogs.alert(...)`

Suspend jusqu’à ce que l’utilisateur valide ou ferme le dialogue :

```kotlin
scope.launch {
    controller.dialogs.alert(
        title = "Synchronisation terminée",
        message = "142 éléments synchronisés avec le stockage distant.",
        okText = "Compris"
    )
    // Reprend immédiatement après la fermeture
}
```

### `controller.dialogs.confirm(...)`

Renvoie un `Boolean?` à trois états : `true` (confirmé), `false` (annulé) ou `null` (fermé à l’extérieur ou par retour). Utilisez `ConfirmDialogType.Dangerous` pour mettre en évidence les actions destructives en rouge :

```kotlin
scope.launch {
    val confirmed = controller.dialogs.confirm(
        title = "Supprimer le dépôt",
        message = "Cette action est irréversible.",
        confirmText = "Supprimer définitivement",
        cancelText = "Conserver",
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

Base générique pour afficher tout contenu composable renvoyant un résultat typé `T?` :

```kotlin
enum class ExportFormat { PDF, CSV, JSON }

suspend fun pickFormat(controller: SurfaceController): ExportFormat? =
    controller.dialogs.custom<ExportFormat> { close ->
        DialogContent(
            header = { DialogHeader(title = "Choisir le format d’export") },
            actions = listOf({
                DialogAction(onClick = { close(null) }) { Text("Annuler") }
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

### Slots composables M3 (`DialogContent`, `DialogHeader`, `DialogAction`)

<div class="compose-demo" style="height: 320px"><iframe src="../../../compose/index.html?id=DialogContent&amp;lang=fr" title="DialogContent" loading="lazy"></iframe></div>

Composable | Rôle
---|---
`DialogContent(header, actions, shape, color, content)` | Conteneur Material 3 pré-stylisé avec forme `extraLarge` et élévation `surfaceContainerHigh`.
`DialogHeader(icon, title)` | En-tête supérieur avec icône optionnelle.
`DialogAction(onClick, type, content)` | Bouton d’action prenant en charge `DialogActionType.Common` (principal) et `DialogActionType.Dangerous` (rouge erreur).

## Intégration avec `opalus-ui-liquid`

Le même `SurfaceHost` racine pilote aussi les présentations impératives Liquid Glass :

- `controller.showLiquidAlert(...)`
- `controller.showLiquidConfirmationDialog(...)`
- `controller.showLiquidSheet(...)`
- `controller.showLiquidPopover(...)`

Voir [Aperçu : Présentations](../../components/presentations/) pour tous les exemples déclaratifs et impératifs.

## Tiroirs inférieurs (`controller.drawers.custom`)

En plus de `controller.dialogs`, `opalus-ui-core` fournit `SurfaceController.drawers.custom` (`io.github.opalusui.opalus.ui.material3.drawer`) pour les tiroirs coulissants depuis le bas renvoyant une valeur typée `T?` :

```kotlin
val selected = controller.drawers.custom<String>(
    options = CustomDrawerOptions(
        dismissOnClickOutside = true,
        maxHeight = 420.dp,
    )
) { close ->
    Text("Choisissez une option")
    Button(onClick = { close("confirmed") }) { Text("Confirmer") }
}
```

Paramètre (`CustomDrawerOptions`) | Type | Par défaut | Description
---|---|---|---
`enterTransition` | `EnterTransition` | `slideInVertically + fadeIn` (300 ms) | Animation d’entrée du tiroir.
`exitTransition` | `ExitTransition` | `slideOutVertically + fadeOut` (250 ms) | Animation de sortie du tiroir.
`scrimColor` | `Color` | `Color.Black.copy(alpha = 0.32f)` | Couleur du voile d’arrière-plan.
`dismissOnClickOutside` | `Boolean` | `true` | Ferme le tiroir lors d’un clic extérieur.
`drawerHeight` | `Dp?` | `null` | Hauteur fixe (`null` s’adapte au contenu).
`maxHeight` | `Dp?` | `null` | Hauteur maximale (`null` = sans limite).
