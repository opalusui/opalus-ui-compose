package io.github.opalusui.playground

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavEntry
import io.github.opalusui.opalus.ui.adapter.nav3.OpalusNavDisplay
import io.github.opalusui.opalus.ui.adapter.nav3.excludeSwipeBack
import io.github.opalusui.opalus.ui.adapter.nav3.opalusSwipeBack
import io.github.opalusui.opalus.ui.animation.OpalusPageTransition
import io.github.opalusui.opalus.ui.animation.OpalusPageTransitions
import io.github.opalusui.opalus.ui.animation.SwipeDirection
import io.github.opalusui.opalus.ui.liquid.controls.LiquidIconButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidList
import io.github.opalusui.opalus.ui.liquid.controls.LiquidListRow
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSegmentedControl
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSlider
import io.github.opalusui.opalus.ui.liquid.controls.LiquidTextField

internal enum class Nav3TransitionPreset(val label: String) {
    Push("Push"),
    Depth("Depth"),
    Cover("Cover"),
    Bottom("Bottom"),
    Zoom("Zoom"),
    Fade("Fade");

    fun toTransition(): OpalusPageTransition = when (this) {
        Push -> OpalusPageTransitions.Push
        Depth -> OpalusPageTransitions.DepthPush
        Cover -> OpalusPageTransitions.Cover
        Bottom -> OpalusPageTransitions.BottomPush
        Zoom -> OpalusPageTransitions.Zoom
        Fade -> OpalusPageTransitions.Fade
    }
}

internal fun nav3TransitionForPreset(index: Int): OpalusPageTransition =
    Nav3TransitionPreset.entries[index.coerceIn(0, Nav3TransitionPreset.entries.lastIndex)].toTransition()

@Composable
internal fun Nav3Layers(stack: MutableList<Int>, l: Language, onExit: () -> Unit = {}) {
    var presetIndex by rememberSaveable { mutableIntStateOf(0) }
    val motion = remember(presetIndex) { nav3TransitionForPreset(presetIndex) }

    OpalusNavDisplay(
        backStack = stack,
        onBack = { if (stack.size > 1) stack.removeAt(stack.lastIndex) },
        modifier = Modifier.fillMaxSize().opalusSwipeBack(),
        transition = motion,
        entryProvider = { level ->
            NavEntry(level) {
                Nav3LevelScreen(
                    level = level,
                    language = l,
                    presetIndex = presetIndex,
                    onPresetIndexChange = { presetIndex = it },
                    motion = motion,
                    canSwipeBackHere = level > 1,
                    onPushNext = {
                        if (stack.lastOrNull() == level && level < 3) {
                            stack.add(level + 1)
                        }
                    },
                    onBack = {
                        if (stack.lastOrNull() == level) {
                            if (stack.size > 1) stack.removeAt(stack.lastIndex) else onExit()
                        }
                    },
                )
            }
        },
    )
}

@Composable
internal fun Nav3LevelScreen(
    level: Int,
    language: Language,
    presetIndex: Int,
    onPresetIndexChange: (Int) -> Unit,
    motion: OpalusPageTransition,
    canSwipeBackHere: Boolean,
    onPushNext: () -> Unit,
    onBack: () -> Unit,
) {
    val l = language
    var count by rememberSaveable { mutableIntStateOf(0) }
    var text by rememberSaveable { mutableStateOf("") }
    var slider by rememberSaveable { mutableFloatStateOf(.5f) }
    val colors = MaterialTheme.colorScheme
    val back = l("返回", "Back", "戻る", "뒤로")
    val listTitle = l("页面列表", "Pages", "ページ一覧", "페이지 목록")
    val detail = l("页面详情", "Page details", "ページ詳細", "페이지 상세")
    val title = when (level) {
        1 -> "Navigation 3"
        2 -> listTitle
        else -> detail
    }
    val isVertical = motion.direction == SwipeDirection.Down || motion.direction == SwipeDirection.Up

    Column(
        Modifier.fillMaxSize().background(colors.background).safeDrawingPadding().imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidIconButton(
                onBack,
                Modifier.align(Alignment.CenterStart).excludeSwipeBack()
                    .semantics { contentDescription = back }
            ) { Chevron(reverse = true) }
            Text(
                title,
                Modifier.padding(horizontal = 52.dp),
                color = colors.onSurface,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp
            )
        }
        Column(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().weight(1f)
                .verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
        ) {
            // A horizontal drag can stay within the same wide row until release.
            val dragged = remember { mutableStateOf(false) }
            LiquidList(
                modifier = Modifier.excludeSwipeBack().pointerInput(level) {
                    awaitEachGesture {
                        val down = awaitFirstDown(false, PointerEventPass.Initial)
                        dragged.value = false
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null || (change.position - down.position).getDistance() > viewConfiguration.touchSlop) {
                                dragged.value = true
                            }
                        } while (event.changes.any { it.pressed })
                    }
                },
                rows = listOf(
                    LiquidListRow(
                        title = when (level) {
                            1 -> listTitle
                            2 -> detail
                            else -> l("返回上一级", "Back to pages", "一覧に戻る", "목록으로 돌아가기")
                        },
                        leading = { SettingsIcon(if (level == 1) 3 else 0) },
                        showChevron = level < 3,
                        onClick = {
                            if (!dragged.value) {
                                if (level == 3) onBack() else onPushNext()
                            }
                        }
                    )
                )
            )
            Text(
                when {
                    !canSwipeBackHere -> l(
                        "轻点列表项，逐层打开页面。",
                        "Tap the row to explore the next page.",
                        "行をタップして次のページを開きます。",
                        "항목을 눌러 다음 페이지를 여세요."
                    )
                    isVertical -> l(
                        "在任意非按钮区域向下滑动或拖动鼠标，可跟手返回上一页。",
                        "Swipe or drag down outside buttons to return interactively.",
                        "ボタン以外の領域を下にスワイプ・ドラッグして戻ります。",
                        "버튼 외 영역을 아래로 밀거나 드래그해 돌아가세요."
                    )
                    else -> l(
                        "在任意非按钮区域向右滑动或拖动鼠标，可跟手返回上一页。",
                        "Swipe or drag right outside buttons to return interactively.",
                        "ボタン以外の領域を右にスワイプ・ドラッグして戻ります。",
                        "버튼 외 영역을 오른쪽으로 밀거나 드래그해 돌아가세요."
                    )
                },
                Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                color = colors.onSurfaceVariant,
                fontSize = 14.sp
            )
            Caption(l("转场动效", "Transition", "トランジション", "전환 효과"))
            LiquidSegmentedControl(
                items = Nav3TransitionPreset.entries.map { it.label },
                selectedIndex = presetIndex,
                onSelectedIndexChange = onPresetIndexChange,
                modifier = Modifier.fillMaxWidth().excludeSwipeBack()
            )
            Caption(l("本页状态", "Page state", "ページの状態", "페이지 상태") + " · $level / 3")
            LiquidList(
                modifier = Modifier.excludeSwipeBack(),
                rows = listOf(
                    LiquidListRow(
                        l("轻点计数", "Tap to count", "タップで加算", "눌러서 더하기"),
                        valueText = count.toString(),
                        onClick = { count++ }
                    )
                )
            )
            Spacer(Modifier.height(16.dp))
            LiquidTextField(
                text,
                { text = it },
                Modifier.fillMaxWidth().excludeSwipeBack(),
                placeholder = l("添加备注", "Add a note", "メモを追加", "메모 추가")
            )
            Spacer(Modifier.height(16.dp))
            LiquidSlider(slider, { slider = it }, modifier = Modifier.excludeSwipeBack())
            Caption(l("滚动位置", "Scroll position", "スクロール位置", "스크롤 위치"))
            LiquidList(rows = List(20) { i -> LiquidListRow(title, valueText = "${i + 1} / 20") })
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
internal fun Nav3VerticalScreen(
    language: Language,
    modeIndex: Int,
    onModeIndexChange: (Int) -> Unit,
    onOpenNested: () -> Unit,
    onBack: () -> Unit,
) {
    val l = language
    val colors = MaterialTheme.colorScheme
    val back = l("关闭", "Close", "閉じる", "닫기")
    val isBottomPush = modeIndex == 1
    var count by rememberSaveable { mutableIntStateOf(0) }

    Column(
        Modifier.fillMaxSize().background(colors.background).safeDrawingPadding().imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().height(76.dp).padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidIconButton(
                onBack,
                Modifier.align(Alignment.CenterStart).excludeSwipeBack()
                    .semantics { contentDescription = back }
            ) { Chevron(reverse = true) }
            Text(
                if (isBottomPush) "Bottom Push" else "Cover (↕)",
                Modifier.padding(horizontal = 52.dp),
                color = colors.onSurface,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp
            )
        }
        Column(
            Modifier.widthIn(max = 680.dp).fillMaxWidth().weight(1f).padding(horizontal = 16.dp)
        ) {
            Text(
                l(
                    "本页无纵向滚动拦截：在任意非按钮区域向下拖动鼠标或手指，即可 1:1 跟手关闭返回。",
                    "No scroll conflict here: drag down anywhere outside buttons to dismiss interactively.",
                    "スクロール競合なし：ボタン以外を下にドラッグして閉じられます。",
                    "스크롤 충돌 없음: 버튼 외 영역을 아래로 드래그해 닫으세요."
                ),
                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                color = colors.onSurfaceVariant,
                fontSize = 14.sp
            )
            Caption(l("垂直转场模式", "Vertical style", "垂直トランジション", "수직 전환 스타일"))
            LiquidSegmentedControl(
                items = listOf("Cover", "BottomPush"),
                selectedIndex = modeIndex,
                onSelectedIndexChange = onModeIndexChange,
                modifier = Modifier.fillMaxWidth().excludeSwipeBack()
            )
            Spacer(Modifier.height(16.dp))
            LiquidList(
                modifier = Modifier.excludeSwipeBack(),
                rows = listOf(
                    LiquidListRow(
                        title = l("继续弹出下一页", "Present next vertical page", "次のページを表示", "다음 페이지 열기"),
                        leading = { SettingsIcon(3) },
                        showChevron = true,
                        onClick = onOpenNested
                    ),
                    LiquidListRow(
                        title = l("轻点计数", "Tap to count", "タップで加算", "눌러서 더하기"),
                        valueText = count.toString(),
                        onClick = { count++ }
                    )
                )
            )
            Spacer(Modifier.weight(1f))
            Text(
                l(
                    "↓ 在下方空白区域向下拖动即可关闭",
                    "↓ Drag downward anywhere in this area to close",
                    "↓ このエリアで下にドラッグして閉じます",
                    "↓ 이 영역에서 아래로 드래그하여 닫기"
                ),
                Modifier.align(Alignment.CenterHorizontally).padding(bottom = 36.dp),
                color = colors.onSurfaceVariant,
                fontSize = 13.sp
            )
        }
    }
}
