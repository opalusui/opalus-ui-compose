---
title: 비동기 다이얼로그 및 SurfaceHost
description: Material 3 다이얼로그와 Liquid Glass 프레젠테이션을 구동하는 코루틴 기반 아키텍처.
---

`opalus-ui-core`는 `showDialog = true/false` 상태 끌어올리기를 없애는 코루틴 기반 모달 오버레이 아키텍처를 제공합니다. 임의의 `suspend` 함수에서 알림, 확인, 타입 안전 커스텀 다이얼로그 및 Liquid Glass 패널을 직접 호출하세요.

<div class="compose-demo" style="height: 360px"><iframe src="../../../compose/index.html?id=SurfaceHost&amp;lang=ko" title="SurfaceHost" loading="lazy"></iframe></div>

## 아키텍처: `SurfaceHost`, `useSurface()`, `SurfaceController`

API | 종류 | 설명
---|---|---
`SurfaceHost` | Composable | `LocalSurfaceHost`를 제공하고 분리된 최상위 레이어에서 오버레이를 렌더링하는 루트 컨테이너.
`useSurface()` | Hook | 현재 활성 `SurfaceController`를 반환합니다.
`show(surface)` | `suspend fun <T>` | `Surface<T>`를 표시하고 `state.resolve(value)`가 호출될 때까지 일시 중단합니다.
`getSurface(id)` | 메서드 | ID로 활성 서피스를 조회합니다.
`removeSurface(id)` | `suspend fun` | 특정 오버레이를 안전하게 닫습니다.
`clear()` | `suspend fun` | Mutex 보호로 열려 있는 모든 서피스를 즉시 닫습니다.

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

## Material 3 일시 중단 다이얼로그 API

### `controller.dialogs.alert(...)`

```kotlin
scope.launch {
    controller.dialogs.alert(
        title = "동기화 완료",
        message = "142개 항목을 원격 저장소와 동기화했습니다.",
        okText = "확인"
    )
}
```

### `controller.dialogs.confirm(...)`

3상태 `Boolean?`(`true` 확인 / `false` 취소 / `null` 외부 터치·뒤로 가기)를 반환합니다.

```kotlin
scope.launch {
    val confirmed = controller.dialogs.confirm(
        title = "저장소 삭제",
        message = "이 작업은 되돌릴 수 없습니다.",
        confirmText = "영구 삭제",
        cancelText = "유지",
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
            header = { DialogHeader(title = "내보내기 형식 선택") },
            actions = listOf({
                DialogAction(onClick = { close(null) }) { Text("취소") }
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

### M3 슬롯 컴포저블

<div class="compose-demo" style="height: 320px"><iframe src="../../../compose/index.html?id=DialogContent&amp;lang=ko" title="DialogContent" loading="lazy"></iframe></div>

컴포저블 | 역할
---|---
`DialogContent(header, actions, shape, color, content)` | M3 `extraLarge` 모서리와 `surfaceContainerHigh`를 갖춘 컨테이너.
`DialogHeader(icon, title)` | 선택적 아이콘을 포함한 헤더 슬롯.
`DialogAction(onClick, type, content)` | `Common` / `Dangerous` 버튼 스타일 지원.

## `opalus-ui-liquid` 연동

동일한 루트 `SurfaceHost`가 명령형 Liquid Glass API도 구동합니다:

- `controller.showLiquidAlert(...)`
- `controller.showLiquidConfirmationDialog(...)`
- `controller.showLiquidSheet(...)`
- `controller.showLiquidPopover(...)`

자세한 내용은 [대화상자 및 패널 개요](../components/presentations/)를 참고하세요.
## 바텀 드로어 (`controller.drawers.custom`)

`opalus-ui-core`는 `controller.dialogs` 외에도 타입이 지정된 결과 `T?`를 반환하는 바텀 드로어 `SurfaceController.drawers.custom` (`CustomDrawerOptions`)를 제공합니다.

```kotlin
val selected = controller.drawers.custom<String>(
    options = CustomDrawerOptions(dismissOnClickOutside = true, maxHeight = 420.dp)
) { close ->
    Button(onClick = { close("confirmed") }) { Text("확인") }
}
```
