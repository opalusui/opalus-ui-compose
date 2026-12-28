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
import io.github.opalusui.M3SectionHeader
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

    }
}
