---
title: 非同期ダイアログと SurfaceHost
description: Material 3 ダイアログと Liquid Glass プレゼンテーションを駆動するコルーチンベース基盤。
---

`opalus-ui-core` は `showDialog = true/false` の状態リフトを不要にするコルーチン駆動のオーバーレイ基盤を提供します。任意の `suspend` 関数からアラート・確認ダイアログ・型付きカスタムダイアログ・Liquid Glass パネルを直接呼び出せます。

<div class="compose-demo" style="height: 360px"><iframe src="../../../compose/index.html?id=SurfaceHost&amp;lang=ja" title="SurfaceHost" loading="lazy"></iframe></div>

## アーキテクチャ：`SurfaceHost` / `useSurface()` / `SurfaceController`

API | 種別 | 説明
---|---|---
`SurfaceHost` | Composable | `LocalSurfaceHost` を提供し、最上位レイヤーでオーバーレイを描画するルートコンテナ。
`useSurface()` | Hook | 現在の `SurfaceController` を取得します。
`show(surface)` | `suspend fun <T>` | `Surface<T>` を表示し、`state.resolve(value)` まで一時停止します。
`getSurface(id)` | メソッド | ID で表示中のサーフェスを取得します。
`removeSurface(id)` | `suspend fun` | 指定したオーバーレイを安全に閉じます。
`clear()` | `suspend fun` | Mutex 保護付きですべてのオーバーレイを閉じます。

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

## Material 3 サスペンドダイアログ API

### `controller.dialogs.alert(...)`

```kotlin
scope.launch {
    controller.dialogs.alert(
        title = "同期完了",
        message = "142 件の項目をリモートと同期しました。",
        okText = "確認"
    )
}
```

### `controller.dialogs.confirm(...)`

3 値 `Boolean?`（`true` 確認 / `false` キャンセル / `null` 外側タップ・戻る）を返します。

```kotlin
scope.launch {
    val confirmed = controller.dialogs.confirm(
        title = "リポジトリを削除",
        message = "この操作は取り消せません。",
        confirmText = "完全に削除",
        cancelText = "保持",
        options = ConfirmDialogOptions().apply {
            type = ConfirmDialogType.Dangerous
            properties = DialogProperties(
                dismissOnClickOutside = false,
                dismissOnBackPress = false
            )
        }
    )
    if (confirmed == true) executeDeletion()
}
```

### `controller.dialogs.custom<T> { close -> ... }`

```kotlin
enum class ExportFormat { PDF, CSV, JSON }

suspend fun pickFormat(controller: SurfaceController): ExportFormat? =
    controller.dialogs.custom<ExportFormat> { close ->
        DialogContent(
            header = { DialogHeader(title = "出力形式を選択") },
            actions = listOf({
                DialogAction(onClick = { close(null) }) { Text("キャンセル") }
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

### M3 スロットコンポーネント

<div class="compose-demo" style="height: 320px"><iframe src="../../../compose/index.html?id=DialogContent&amp;lang=ja" title="DialogContent" loading="lazy"></iframe></div>

コンポーネント | 役割
---|---
`DialogContent(header, actions, shape, color, content)` | M3 `extraLarge` 角丸・`surfaceContainerHigh` のコンテナ。
`DialogHeader(icon, title)` | 任意アイコン付きのヘッダー。
`DialogAction(onClick, type, content)` | `Common` / `Dangerous` を切り替えられるボタン。

## `opalus-ui-liquid` との連携

同じルートの `SurfaceHost` で命令型 Liquid Glass API も動作します：

- `controller.showLiquidAlert(...)`
- `controller.showLiquidConfirmationDialog(...)`
- `controller.showLiquidSheet(...)`
- `controller.showLiquidPopover(...)`

詳細は [プレゼンテーション概要](../components/presentations/) を参照してください。
## ボトムドロワー (`controller.drawers.custom`)

`opalus-ui-core` は `controller.dialogs` に加え、型付き結果 `T?` を返すボトムドロワー `SurfaceController.drawers.custom` (`CustomDrawerOptions`) も提供します。

```kotlin
val selected = controller.drawers.custom<String>(
    options = CustomDrawerOptions(dismissOnClickOutside = true, maxHeight = 420.dp)
) { close ->
    Button(onClick = { close("confirmed") }) { Text("OK") }
}
```
