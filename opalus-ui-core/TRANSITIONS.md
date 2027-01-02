# 自定义页面转场

`OpalusTransitionHost` 接收从根到栈顶排列的 `OpalusTransitionEntry`。宿主管理路由、出栈和页面状态保存；core 管理可见图层、动画、手势和离场清理。Nav3 使用 `OpalusNavDisplay` 对接。自定义渲染需要 Opalus 宿主，直接使用原生 `NavDisplay` 不会执行这里的绘制回调。

## 定义一次，按页面使用

```kotlin
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.dp
import io.github.opalusui.opalus.ui.animation.SwipeDirection
import io.github.opalusui.opalus.ui.navigation.*

val tilt = opalusTransition {
    motion = tween(360)
    exitMotion = tween(240)
    gesture {
        direction = SwipeDirection.End
        threshold = 0.30f
        mode = OpalusGestureMode.Hybrid
        interruption = OpalusGestureInterruption.Always
    }
    foreground {
        val remaining = 1f - progress
        translationY = height * 0.18f * remaining
        rotationZ = -6f * remaining
        scale = 1f - 0.18f * remaining
        alpha = progress
        cornerRadius = 28.dp * remaining
    }
    background {
        scale = 1f - 0.08f * coveredProgress
        alpha = 1f - 0.40f * coveredProgress
    }
}
```

在 Nav3 的 `entryProvider` 中使用 `NavEntry(route, metadata = OpalusNav3Metadata.transition(tilt)) { Detail() }`。要启用库内拖动，在宿主的 `modifier` 上加 `.opalusSwipeBack()`。如果参数来自组合状态，用 `remember` 和相应的键创建预设。回调中的宽高和位移以像素为单位，旋转以度为单位，圆角和模糊使用 Dp。前景在进度 1 时应是静止状态，背景在 0 时应恢复原状。透明浮层设置 `opaque = false`，底层就不会在动画结束时被隐藏。

## 进度与渲染器

当前页读取 `LocalOpalusTransition.current`，底层读取 `LocalOpalusAboveTransition.current`，没有覆盖页时后者为 null。`LocalOpalusNavigationState.current` 表示渲染栈，含尚未清理的退场页，不能当作业务路由栈。`progress` 在打开时从 0 到 1，返回时反向；`coveredProgress` 可独立追踪 Zoom 的底层回弹。`scaleCoveredPage = false` 关闭自动缩放但仍发布进度。`isExiting` 表示退出已提交，`isDragging` 表示手势正在驱动动画。

在 `opalusTransition` 内可指定 `renderer` 来包装前景内容。只调用一次 `content()`，将逐帧读取放在绘制层，避免让页面组合订阅每一帧。例如：

```kotlin
renderer = object : OpalusTransitionRenderer {
    @Composable
    override fun Render(state: OpalusTransitionState, content: @Composable () -> Unit) {
        Box(Modifier.fillMaxSize().graphicsLayer {
            rotationY = 65f * (1f - state.progress)
            cameraDistance = 24f * density
        }) { content() }
    }
}
```

## 手势与宿主

`Hybrid` 接受系统预测进度和库内手势；`SystemOnly` 只接受系统进度；`OpalusOnly` 仅由库内手势驱动；`Disabled` 关闭交互动画。系统返回命令由宿主负责。`gesturesEnabled = false` 额外关闭库内手势。普通侧滑的阈值按页面、`opalusSwipeBack` 显式参数、默认值依次选取。默认普通侧滑 35%，iOS Push 全屏 42%、起始边缘 53%。Zoom 和卡片形变沿用专用判定逻辑。

其他导航库可将稳定的目的地标识和内容映射成 `OpalusTransitionEntry(key, transition = tilt) { ... }`。通过 `stackSnapshot` 返回最新路由键列表，系统手势期间提供 `externalBackProgress`，结束时恢复 null。系统提交时由宿主更新条目；库内手势通过 `onBack` 请求宿主出栈。不要同时安装两个处理同一拖动的检测器。


## 转场中的输入与接管

上下页都能通过 `LocalOpalusNavigationState.current?.isInteractionBlocked == true` 判断宿主是否暂停页面交互。进入、拖动、收回、取消回弹和 Zoom 底层独立回弹期间，宿主拦住新点击和滚动，保留宿主上的 `opalusSwipeBack()`。普通 `clickable` 无需改动；转场时按下、结束后才松开也不会补触发。宿主以外的快捷键、弹窗和业务回调可自行读取这个状态。

三个阶段默认全程允许接管（`0f..1f`）。内置预设可用 `OpalusPageTransitions.HorizontalDepthPush.copy(interruption = OpalusGestureInterruption(exitingRange = null))` 单独关闭某个阶段（或用 `OpalusGestureInterruption.Never` 全部禁止），或使用 `OpalusGestureInterruption.blockMargins(enterStart = ..., exitEnd = 0.2f, basis = OpalusInterruptionProgressBasis.Visual)` 按时间进度（默认，结合 `elapsedDurationMillis`、`totalDurationMillis` 与 `durationScale`）或视觉进度（`visualProgress`，已按当前阶段归一化到 `0f..1f`）封禁头尾窗口，也可以通过 `OpalusGestureInterruption.custom { ctx -> ... }` 或 `shouldAllow` 自由比较 `timeProgress` / `visualProgress` / `elapsedDurationMillis` / `totalDurationMillis` / `durationScale`。自定义转场在 `gesture { ... }` 中设置同一配置。边缘区域、方向和手势模式仍有效。拖动超过触摸阈值后才接管，支持沿轴反向拖回；轻点不会停住动画。Android 预测性返回与系统返回键同样受该策略约束：处于拒绝窗口时宿主通过 `OpalusTransitionHostState.shouldConsumeSystemBack()` 拦截本次返回并保持 BackHandler 启用，不会误退到桌面；已接管的预测性返回拖动松手后正常提交，取消后的回弹可以再次接管。

自定义输入可从 `LocalOpalusBackGesture.current` 取得控制器。`start()` 成功后记下 `val start = gesture.progress`，每次移动调用 `gesture.progress(start + signedDistancePx / extentPx)`，其中向返回方向移动为正，距离从接管点累计。松手用 `commit()` 收回或 `cancel()` 回弹，两者的动画都可以再次接管。`progress` 是返回比例，和页面展示比例方向相反。

库内手势在收回完成后才请求 `onBack`，在这之前仍能反向拖动并取消。宿主已移除条目时，接管只调整离场画面，松手后继续收回，不重复出栈，也不把路由塞回去。Zoom 卡片落地后只剩底页复位，不能再抓取已消失的卡片。
