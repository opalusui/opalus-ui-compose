---
title: 异步弹窗与 SurfaceHost
description: 来自 opalus-ui-core 的协程驱动模态弹窗架构，同时驱动 Material 3 对话框与 Liquid Glass 弹层。
---

`opalus-ui-core` 提供基于挂起协程的模态浮层架构，彻底消除 `showDialog = true/false` 状态提升与不必要的重组污染。你可以在任意 `suspend` 函数中直接唤起提示框、确认框、自定义强类型弹窗以及流体玻璃弹层。

<div class="compose-demo" style="height: 360px"><iframe src="../../../compose/index.html?id=SurfaceHost&amp;lang=zh" title="SurfaceHost" loading="lazy"></iframe></div>

## 核心架构：`SurfaceHost`、`useSurface()` 与 `SurfaceController`

在应用根部包裹**一次** `SurfaceHost`，随后可在任意子组件内通过 `useSurface()` 获取控制器：

API | 类型 | 说明
---|---|---
`SurfaceHost` | Composable | 根容器，提供 `LocalSurfaceHost` 并在解耦的顶层渲染活跃浮层。
`useSurface()` | Hook | 从 CompositionLocal 获取当前活跃的 `SurfaceController`。
`show(surface)` | `suspend fun <T>` | 展示 `Surface<T>` 并挂起，直至调用 `state.resolve(value)` 返回。
`getSurface(id)` | 方法 | 按 ID 查找当前活跃浮层。
`removeSurface(id)` | `suspend fun` | 安全移除指定浮层。
`clear()` | `suspend fun` | 互斥锁保护，立即清空全部已打开浮层。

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

## Material 3 挂起弹窗 API

通过 `controller.dialogs` 调用 Material 3 扩展方法：

### `controller.dialogs.alert(...)`

挂起当前协程，直到用户点击确认或关闭弹窗后继续执行：

```kotlin
scope.launch {
    controller.dialogs.alert(
        title = "同步完成",
        message = "已成功与远端同步 142 条记录。",
        okText = "知道了"
    )
    // 关闭后立即恢复执行
}
```

### `controller.dialogs.confirm(...)`

返回三态 `Boolean?`：`true`（确认）、`false`（取消）、`null`（点击外部或按返回键关闭）。设置 `ConfirmDialogType.Dangerous` 可将确认按钮高亮为危险红色：

```kotlin
scope.launch {
    val confirmed = controller.dialogs.confirm(
        title = "删除仓库",
        message = "此操作不可撤销。",
        confirmText = "永久删除",
        cancelText = "保留",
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

通用泛型基础 API，支持渲染任意 Composable 并直接返回强类型结果 `T?`：

```kotlin
enum class ExportFormat { PDF, CSV, JSON }

suspend fun pickFormat(controller: SurfaceController): ExportFormat? =
    controller.dialogs.custom<ExportFormat> { close ->
        DialogContent(
            header = { DialogHeader(title = "选择导出格式") },
            actions = listOf({
                DialogAction(onClick = { close(null) }) { Text("取消") }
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

### M3 插槽组件（`DialogContent`、`DialogHeader`、`DialogAction`）

<div class="compose-demo" style="height: 320px"><iframe src="../../../compose/index.html?id=DialogContent&amp;lang=zh" title="DialogContent" loading="lazy"></iframe></div>

组件 | 作用
---|---
`DialogContent(header, actions, shape, color, content)` | 预置 M3 `extraLarge` 圆角与 `surfaceContainerHigh` 表面层级的弹窗容器。
`DialogHeader(icon, title)` | 顶部标题插槽，支持可选图标。
`DialogAction(onClick, type, content)` | 底部操作按钮，支持 `DialogActionType.Common` 与 `DialogActionType.Dangerous`。

## 与 `opalus-ui-liquid` 联动

同一个根部 `SurfaceHost` 同时驱动命令式流体玻璃弹层：

- `controller.showLiquidAlert(...)`
- `controller.showLiquidConfirmationDialog(...)`
- `controller.showLiquidSheet(...)`
- `controller.showLiquidPopover(...)`

完整的声明式与命令式双演示请查看 [弹窗与面板总览](../components/presentations/)。
## 底部抽屉（`controller.drawers.custom`）

除 `controller.dialogs` 外，`opalus-ui-core` 还提供 `SurfaceController.drawers.custom`（`io.github.opalusui.opalus.ui.material3.drawer`），支持以挂起函数方式弹出底部抽屉并返回强类型结果 `T?`：

```kotlin
val selected = controller.drawers.custom<String>(
    options = CustomDrawerOptions(
        dismissOnClickOutside = true,
        maxHeight = 420.dp,
    )
) { close ->
    Text("请选择操作")
    Button(onClick = { close("confirmed") }) { Text("确认") }
}
```

参数（`CustomDrawerOptions`） | 类型 | 默认值 | 说明
---|---|---|---
`enterTransition` | `EnterTransition` | `slideInVertically + fadeIn` (300ms) | 抽屉入场动画。
`exitTransition` | `ExitTransition` | `slideOutVertically + fadeOut` (250ms) | 抽屉退场动画。
`scrimColor` | `Color` | `Color.Black.copy(alpha = 0.32f)` | 底层遮罩颜色。
`dismissOnClickOutside` | `Boolean` | `true` | 点击外部遮罩是否自动关闭。
`drawerHeight` | `Dp?` | `null` | 固定抽屉高度（`null` 表示自适应内容）。
`maxHeight` | `Dp?` | `null` | 最大抽屉高度（`null` 表示不限制）。
