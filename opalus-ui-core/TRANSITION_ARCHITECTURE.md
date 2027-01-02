# Opalus 转场与路由桥接

实线代表现有调用，虚线代表可扩展接入。箭头表示数据或事件流向。

```mermaid
flowchart TB
  App[应用：页面栈、业务状态、删除策略]
  App --> N[Navigation 3]
  App -.-> R[其他 Router / 自建路由]
  N --> A[opalus-ui-adapter-nav3 · OpalusNavDisplay]
  R -.-> B[应用自写桥接 / 未来适配库]
  subgraph C[opalus-ui-core]
    E[OpalusTransitionEntry 列表 + stackSnapshot]
    H[OpalusTransitionHost]
    M[内置转场 / opalusTransition DSL]
    G[opalusTransitionHandoff]
    L[当前渲染层]
    E --> H --> L
    M --> L
    G -->|接管、拖动、落点| L
  end
  A -->|装饰后的 Entry 和 metadata| E
  A -->|系统返回进度| H
  B -.-> E
  B -.->|可选 externalBackProgress| H
  U[用户自定义动画] -->|前景、背景、Renderer| M
  U -->|claim / drag / release| G
  H -->|普通返回 onBack| App
  L -->|自定义落地 onReached| App
```

## 接入任意 Compose 路由

路由提供从栈底到栈顶排列的页面实例、稳定实例 ID 和 Compose 内容。路由自己管理生命周期与状态保存。退场期间，内容需要能继续绘制到落地。下例的 `pages`、`router` 和 `motion` 由应用提供。

```kotlin
OpalusTransitionHost(
    entries = pages.map { page ->
        OpalusTransitionEntry(key = page.id, transition = motion) { page.Content() }
    },
    stackSnapshot = { router.pages.map { it.id } },
    onBack = { router.pop() },
    modifier = Modifier.fillMaxSize().opalusSwipeBack(),
)
```

`stackSnapshot` 应实时读取同一批实例 ID。若路由能提供系统返回进度，传 `externalBackProgress`，空闲为 `null`。Nav3 应用直接使用 `OpalusNavDisplay`。仅使用官方 `NavDisplay` 的转场配置时，没有 Core 宿主的接管能力。

## 接管示例

把下面的 Modifier 传给任一上述宿主。上拖抢占动画，其他方向交回原手势。`trash` 是宿主像素坐标中的 Rect，`onDrop` 由应用实现，按实例 ID 核实操作，不能无条件弹栈。

```kotlin
Modifier.fillMaxSize().opalusTransitionHandoff(
    claim = { it.displacement.y < -kotlin.math.abs(it.displacement.x) },
    drag = { HandoffPose(offset = it.displacement, scale = 1f -
        (-it.displacement.y / it.hostSize.height.coerceAtLeast(1)).coerceIn(0f, .5f)) },
    release = { sample ->
        if (!trash.contains(sample.position)) null else {
            val center = Offset(sample.hostSize.width / 2f, sample.hostSize.height / 2f)
            HandoffTarget(HandoffPose(trash.center - center, .1f, 0f)) { key -> onDrop(key) }
        }
    },
).opalusSwipeBack()
```

`claim` 在越过滑动阈值时判断一次，仅接管允许中断的在途动画。`drag` 输出相对当前图层的偏移、等比缩放和透明度，速度单位为像素/秒。`release` 返回空值时恢复，已移出路由栈的页面则继续退出。目标抵达时调用一次 `onReached`；未移除的页面会恢复。系统手势保留优先权。

## 跨宿主迁移与二维惯性

在两个宿主共同的父组件里持有同一份内容。每个宿主使用唯一的槽位 ID，目标槽位必须在迁移时参与组合。下面的两个 Box 可以放在不同的布局位置：

```kotlin
val page = rememberOpalusMovableLayer("detail") { DetailPage() }
Box { page.Slot("detail") }
Box { page.Slot("overview") }
// 在落点回调中调用 page.moveTo("overview")，点卡片时移回 detail。
```

底层使用 `movableContentOf`，保留子树内的 `remember` 和未换键的副作用。不同宿主的约束和 CompositionLocal 可以不同，应用负责对齐坐标和尺寸。仅支持同一个 Composition 内搬移，不跨独立窗口或独立 Composition，也不会自动转移路由栈、生命周期或任意渲染器的截图。

`HandoffTarget` 默认继承松手时的 X、Y 速度，设 `inheritVelocity = false` 可关闭。`animateHandoff` 也可以由任意路由调用：传入同一坐标系中的起终姿态、像素/秒速度和毫秒时长，平移以初速度出发，抵达时停下。缩放和透明度平滑变化。慢放时按相同比例拉长时间、降低速度以保持轨迹。取消协程即可从当前帧重新拖动。

Playground → 页面切换 → 多任务与惯性：`HandoffLab.kt` 使用页面、飞行层、总览三个槽位。演示在静止时也能起拖，因此自行采样手势；路由转场中的接管使用上面的 `opalusTransitionHandoff`。任务列表与删除策略仍由应用管理。

## 手势参照系

`Ios.PushLeadingEdge` 默认使用 `GestureReference.MovingLayer`：按下时以当前页边向内 20dp 为热区，RTL 镜像。`Ios.Push` 仍允许整页起拖，运动时排除露出的上一页。`copy(gestureReference = GestureReference.Host)` 固定在宿主；`HostOrLayer` 接受两处边缘。系统返回事件不走这段指针判定。

`MovingLayer` 内置支持 IosPush、BottomPush 和 IosZoom。其他效果默认回退到宿主，可用 `gestureBounds` 返回宿主像素坐标中的矩形。自定义侧推示例：

```kotlin
gesture {
    region = BackGestureRegion.LeadingEdge
    reference = GestureReference.MovingLayer
    bounds = { progress, host, rtl ->
        host.translate((if (rtl) -1f else 1f) * host.width * (1f - progress), 0f)
    }
}
```

命中只在运动中按下时采样，越过拖动阈值后从最新进度接管，不要求指针一直停在热区内。
