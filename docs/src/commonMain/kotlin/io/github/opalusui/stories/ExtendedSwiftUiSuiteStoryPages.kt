package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.opalusui.M3ClassDocCard
import io.github.opalusui.M3SectionHeader
import io.github.opalusui.ParamItem
import io.github.opalusui.i18n.l10n

@Composable
fun LiquidPickersAndEditorStoryPage(isDarkTheme: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        M3SectionHeader(
            title = l10n("Pickers, Popover & TextEditor", "选择器、气泡与多行编辑", "ピッカー・ポップオーバー・エディタ", "피커, 팝오버 & 텍스트 에디터"),
            subtitle = l10n(
                "SwiftUI P0 suite built directly on LiquidGlassSurface, LiquidMenu, LiquidList, LiquidStepper & LiquidSlider.",
                "基于已有 LiquidGlassSurface、LiquidMenu、LiquidList、LiquidStepper 和 LiquidSlider 复用的 P0 组件集。",
                "既存コンポーネントを最大限再利用した P0 スイート。",
                "기존 컴포넌트를 재사용한 P0 스위트."
            ),
            badge = "P0 · iOS 26/27"
        )

        LiquidPickersAndEditorSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
        }

        M3ClassDocCard(
            className = "LiquidPopover & SurfaceController.showLiquidPopover",
            kind = "Composable / Suspend Extension",
            signature = "fun LiquidPopover(expanded, onDismissRequest, edge, morphFromTrigger, autoFlip, horizontalAlignment, popupOffset, minWidth, maxWidth, cornerRadius, contentPadding, backdrop, surfaceStyle, triggerSurfaceColor, trigger, content) · suspend fun SurfaceController.showLiquidPopover(anchor, ...)",
            description = "Morphing Liquid Glass popover supporting both declarative usage and imperative `SurfaceHost` overlay presentation. Uses draw-phase `LiquidSurfaceMorph`, continuous `shadowElevation` ramping, and `CompositingStrategy.ModulateAlpha` so trigger and popover shadows fade symmetrically with zero rectangular clipping.",
            parameters = listOf(
                ParamItem("anchor", "LiquidPopoverAnchorState?", "null", "Created via `rememberLiquidPopoverAnchor()` and bound with `Modifier.liquidPopoverAnchor(anchor)` for imperative `showLiquidPopover` calls."),
                ParamItem("morphFromTrigger", "Boolean", "true", "Morphs directly out of the trigger bounds with synchronized fade/scale handoff."),
                ParamItem("edge / autoFlip", "LiquidPopoverEdge / Boolean", "Bottom / true", "8-direction anchoring with viewport edge flipping."),
                ParamItem("triggerSurfaceColor", "Color", "Color.Unspecified", "Starting fill color blended smoothly into the glass/solid card via `LiquidSurfaceMorph`.")
            )
        )

        M3ClassDocCard(
            className = "LiquidDatePicker",
            kind = "Composable",
            signature = "fun LiquidDatePicker(date, onDateChange, modifier, time, onTimeChange, style, components, label, backdrop, surfaceStyle)",
            description = "iOS-aligned date & time picker (`Compact`, `Graphical`, `Wheel`). `Graphical` mode now caps width at `340.dp` with a fixed 6-week row grid (42 cells, `36.dp` row height) so switching months never causes surface height jumps, and fires `AppleNative` selection haptics on day and month changes.",
            parameters = listOf(
                ParamItem("style", "LiquidDatePickerStyle", "Compact", "`Compact` (popover pill), `Graphical` (fixed-height calendar grid, max `340.dp`), or `Wheel`."),
                ParamItem("components", "LiquidDatePickerComponents", "Date", "`Date`, `HourAndMinute`, or `DateAndTime`.")
            )
        )

    }
}

@Composable
fun LiquidNavigationSuiteStoryPage(isDarkTheme: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        M3SectionHeader(
            title = l10n("Navigation & Structure Suite", "导航与结构容器套件", "ナビゲーション・構造コンテナ", "내비게이션 & 구조 컨테이너"),
            subtitle = l10n(
                "LiquidNavigationSplitView, LiquidSidebar, TabBarBottomAccessory, TabSearchOrb, ContentUnavailableView, GroupBox, LabeledContent & PageControl.",
                "LiquidNavigationSplitView 分栏视图、LiquidSidebar 侧边栏、底栏附属条、独立搜索球、空状态视图、GroupBox、LabeledContent 与分页指示器。",
                "LiquidNavigationSplitView、LiquidSidebar、タブバー拡張、空状態、GroupBox 等。",
                "LiquidNavigationSplitView, LiquidSidebar, 탭바 액세서리, 빈 상태 뷰, GroupBox 등."
            ),
            badge = "P1 · iOS 26/27"
        )

        LiquidNavigationSuiteSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
        }

    }
}

@Composable
fun LiquidDataAndFeedbackSuiteStoryPage(isDarkTheme: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        M3SectionHeader(
            title = l10n("Data, Inspector & Feedback Extras", "表格、检查器与辅助反馈", "テーブル・インスペクタ・補助UI", "테이블, 인스펙터 & 보조 피드백"),
            subtitle = l10n(
                "SwipeActions, Inspector, sortable Table, TipView, Toast, PullToRefresh & SwiftUI semantic button wrappers.",
                "滑动操作行、右侧检查器面板、可排序数据表格、TipView、Toast、下拉刷新水滴及语义快捷按钮。",
                "スワイプ操作、インスペクタ、ソート可能テーブル、Tip、Toast 等。",
                "스와이프 액션, 인스펙터, 정렬 테이블, 팁, 토스트 및 시맨틱 버튼."
            ),
            badge = "P2 · iOS 26/27"
        )

        LiquidDataAndFeedbackSuiteSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
        }

        M3ClassDocCard(
            className = "LiquidTipView",
            kind = "Composable",
            signature = "fun LiquidTipView(title, message, modifier, visible = true, icon, onDismiss, actionTitle, onAction, backdrop, surfaceStyle)",
            description = "Contextual guidance card aligned with SwiftUI TipKit `TipView`. Now supports a **`visible`** parameter driving iOS TipKit `AnimatedVisibility` (fade + top-anchored scale `0.94f` + vertical expand/shrink).",
            parameters = listOf(
                ParamItem("visible", "Boolean", "true", "**New**: Drives smooth TipKit open/close animation without abruptly popping out of layout."),
                ParamItem("title / message", "String / String", "—", "Primary tip headline and supporting body text."),
                ParamItem("onDismiss / actionTitle / onAction", "(() -> Unit)? / String? / (() -> Unit)?", "null", "Optional dismiss orb button and tinted inline action button.")
            )
        )

        M3ClassDocCard(
            className = "LiquidToast, LiquidPullToRefreshIndicator & LiquidSwipeActionsRow",
            kind = "Composables",
            signature = "LiquidToast(visible, title, subtitle, tone, ...) · LiquidPullToRefreshIndicator(pullProgress, isRefreshing, ...) · LiquidSwipeActionsRow(leadingActions, trailingActions, actionWidth, content)",
            description = "All three feedback controls now include built-in `AppleNative` haptic triggers under `LiquidTheme` (customizable via `LiquidHapticSource`).",
            parameters = listOf(
                ParamItem("LiquidToast", "Toast Notification", "Auto Haptics", "Fires `Notification(Success/Warning/Error)` when popping in with matching `LiquidToastTone` (`Neutral`/`Info` stay silent)."),
                ParamItem("LiquidPullToRefreshIndicator", "Pull-to-Refresh", "Auto Haptics", "Fires `Impact(Light, 0.85f)` once when `pullProgress` crosses `>= 1f`."),
                ParamItem("LiquidSwipeActionsRow", "Swipe Row", "Auto Haptics", "Calls `prepare()` on drag start, fires `Impact(Light, 0.75f)` when crossing the 42% reveal threshold, and `Impact(Medium)` / `Warning` on action click.")
            )
        )

        M3ClassDocCard(
            className = "LiquidEditButton",
            kind = "Composable",
            signature = "fun LiquidEditButton(isEditing: Boolean, onToggle: (Boolean) -> Unit, modifier, style, size, backdrop)",
            description = "Semantic edit-mode toggle aligned with SwiftUI `EditButton`. Uses a single `LiquidButton` capsule with `animateColorAsState(tween(220))` surface/border/content color fades and inner `AnimatedContent` icon/label crossfade to eliminate double-capsule jitter.",
            parameters = listOf(
                ParamItem("isEditing / onToggle", "Boolean / (Boolean) -> Unit", "—", "Controlled edit state switching between `Edit` and prominent `Done`."),
                ParamItem("style / size", "LiquidButtonStyle? / LiquidButtonSize", "null / Small", "Leave `style = null` to animate smoothly between Glass and GlassProminent colors.")
            )
        )

    }
}
