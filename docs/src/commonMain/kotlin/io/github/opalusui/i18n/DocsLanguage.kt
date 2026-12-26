package io.github.opalusui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import io.github.opalusui.NavDestination
import io.github.opalusui.NavSection

/**
 * Supported display languages for the Opalus UI Docs application:
 * Chinese (Simplified), Japanese, Korean, and English.
 */
enum class DocsLanguage(
    val code: String,
    val shortLabel: String,
    val nativeName: String
) {
    ZH("zh", "中", "中文"),
    JA("ja", "日", "日本語"),
    KO("ko", "한", "한국어"),
    EN("en", "EN", "English")
}

val LocalDocsLanguage = compositionLocalOf { DocsLanguage.ZH }

fun DocsLanguage.pick(
    en: String,
    zh: String,
    ja: String,
    ko: String
): String = when (this) {
    DocsLanguage.EN -> en
    DocsLanguage.ZH -> zh
    DocsLanguage.JA -> ja
    DocsLanguage.KO -> ko
}

@Composable
fun l10n(
    en: String,
    zh: String,
    ja: String,
    ko: String
): String = LocalDocsLanguage.current.pick(en = en, zh = zh, ja = ja, ko = ko)

fun NavSection.localizedTitle(lang: DocsLanguage): String = when (this) {
    NavSection.GETTING_STARTED -> lang.pick(
        en = "GETTING STARTED",
        zh = "快速开始",
        ja = "はじめに",
        ko = "시작하기"
    )
    NavSection.FOUNDATION -> lang.pick(
        en = "FOUNDATION · PHASE 0",
        zh = "基础架构 · PHASE 0",
        ja = "基盤 · PHASE 0",
        ko = "기반 · PHASE 0"
    )
    NavSection.ACTIONS -> lang.pick(
        en = "ACTIONS & BUTTONS",
        zh = "操作与按钮",
        ja = "アクションとボタン",
        ko = "액션 및 버튼"
    )
    NavSection.INPUTS -> lang.pick(
        en = "SELECTION & INPUTS",
        zh = "选择与输入",
        ja = "選択と入力",
        ko = "선택 및 입력"
    )
    NavSection.FEEDBACK -> lang.pick(
        en = "SEARCH, FEEDBACK & MENUS",
        zh = "搜索、反馈与菜单",
        ja = "検索・フィードバック・メニュー",
        ko = "검색, 피드백 및 메뉴"
    )
    NavSection.BARS_OVERLAYS -> lang.pick(
        en = "BARS, OVERLAYS & LISTS",
        zh = "导航栏、弹窗与列表",
        ja = "バー・オーバーレイ・リスト",
        ko = "바, 오버레이 및 리스트"
    )
    NavSection.NAVIGATION_CORE -> lang.pick(
        en = "NAVIGATION & CORE",
        zh = "导航与核心系统",
        ja = "ナビゲーションとコア",
        ko = "내비게이션 및 코어"
    )
}

fun NavDestination.localizedTitle(lang: DocsLanguage): String = when (this) {
    NavDestination.OVERVIEW -> lang.pick("Overview", "概览", "概要", "개요")
    NavDestination.CONTROLS -> lang.pick("All Controls Playground", "全组件演练场", "全コントロール実験場", "전체 컨트롤 플레이그라운드")
    NavDestination.INSTALLATION -> lang.pick("Installation", "安装与配置", "インストール", "설치 및 설정")

    NavDestination.STORY_THEME -> lang.pick("LiquidTheme & Backdrop", "LiquidTheme 主题与背景", "LiquidTheme と背景", "LiquidTheme 및 배경")
    NavDestination.STORY_GLASS_SURFACE -> lang.pick("LiquidGlassSurface", "LiquidGlassSurface 玻璃表面", "LiquidGlassSurface", "LiquidGlassSurface")
    NavDestination.STORY_LAYOUT_EFFECTS -> lang.pick("Concentric & ScrollEdge", "同心圆角与滚动边缘", "同心角丸とスクロール端", "동심 모서리 및 스크롤 엣지")

    NavDestination.STORY_BUTTON -> lang.pick("LiquidButton", "LiquidButton 按钮", "LiquidButton ボタン", "LiquidButton 버튼")
    NavDestination.STORY_ICON_BUTTON -> lang.pick("LiquidIconButton", "LiquidIconButton 图标按钮", "LiquidIconButton", "LiquidIconButton")
    NavDestination.STORY_CONTROL_GROUP -> lang.pick("LiquidControlGroup", "LiquidControlGroup 控件组", "LiquidControlGroup", "LiquidControlGroup")

    NavDestination.STORY_TOGGLE -> lang.pick("LiquidToggle", "LiquidToggle 开关", "LiquidToggle トグル", "LiquidToggle 토글")
    NavDestination.STORY_SLIDER -> lang.pick("LiquidSlider", "LiquidSlider 滑块", "LiquidSlider スライダー", "LiquidSlider 슬라이더")
    NavDestination.STORY_SEGMENTED -> lang.pick("LiquidSegmentedControl", "LiquidSegmentedControl 分段器", "LiquidSegmentedControl", "LiquidSegmentedControl")
    NavDestination.STORY_STEPPER -> lang.pick("LiquidStepper", "LiquidStepper 步进器", "LiquidStepper ステッパー", "LiquidStepper 스테퍼")
    NavDestination.STORY_TEXT_FIELD -> lang.pick("LiquidTextField & Secure", "LiquidTextField 输入框", "LiquidTextField 入力欄", "LiquidTextField 입력창")

    NavDestination.STORY_SEARCH_BAR -> lang.pick("LiquidSearchBar", "LiquidSearchBar 搜索栏", "LiquidSearchBar 検索バー", "LiquidSearchBar 검색바")
    NavDestination.STORY_PROGRESS -> lang.pick("LiquidProgressView", "LiquidProgressView 进度条", "LiquidProgressView", "LiquidProgressView")
    NavDestination.STORY_GAUGE -> lang.pick("LiquidGauge", "LiquidGauge 仪表盘", "LiquidGauge ゲージ", "LiquidGauge 게이지")
    NavDestination.STORY_BADGE_CHIP -> lang.pick("LiquidBadge & Chip", "LiquidBadge 徽章与标签", "LiquidBadge とチップ", "LiquidBadge 및 칩")
    NavDestination.STORY_MENU -> lang.pick("LiquidMenu", "LiquidMenu 流体菜单", "LiquidMenu メニュー", "LiquidMenu 메뉴")

    NavDestination.STORY_BARS -> lang.pick("NavBar & Toolbar", "导航栏与悬浮工具栏", "ナビバーとツールバー", "내비게이션 바 & 툴바")
    NavDestination.STORY_OVERLAYS -> lang.pick("Sheet, Alert & Dialog", "弹窗、浮层与操作表", "シート・アラート・ダイアログ", "시트, 알림 및 다이얼로그")
    NavDestination.STORY_CONTAINERS -> lang.pick("List & Disclosure", "分组列表与折叠面板", "リストとディスクロージャー", "리스트 및 펼침 패널")
    NavDestination.STORY_PICKERS_POPOVERS -> lang.pick("Pickers, Popover & Editor", "选择器、气泡与多行编辑", "ピッカー・ポップオーバー", "피커, 팝오버 & 에디터")
    NavDestination.STORY_NAV_STRUCTURE -> lang.pick("Sidebar & Structure", "侧边栏与结构容器", "サイドバー・構造コンテナ", "사이드바 & 구조 컨테이너")
    NavDestination.STORY_DATA_EXTRAS -> lang.pick("Table, Inspector & Tips", "表格、检查器与辅助反馈", "テーブル・インスペクタ", "테이블, 인스펙터 & 팁")

    NavDestination.LIQUID -> lang.pick("Liquid Tab Bar", "LiquidTabBar 标签栏", "LiquidTabBar タブバー", "LiquidTabBar 탭 바")
    NavDestination.METABALL -> lang.pick("Liquid Metaball", "Liquid Metaball 融球", "Liquid Metaball 融合", "Liquid Metaball 메타볼")
    NavDestination.DIALOGS -> lang.pick("M3 Dialogs (SurfaceHost)", "M3 弹窗 (SurfaceHost)", "M3 ダイアログ (SurfaceHost)", "M3 다이얼로그 (SurfaceHost)")
}

fun NavDestination.localizedBadge(lang: DocsLanguage): String = when (this) {
    NavDestination.OVERVIEW -> lang.pick("Start", "入门", "開始", "시작")
    NavDestination.CONTROLS -> lang.pick("Live", "实时", "ライブ", "라이브")
    NavDestination.INSTALLATION -> "v0.3.6"
    NavDestination.STORY_THEME -> lang.pick("Theme", "主题", "テーマ", "테마")
    NavDestination.STORY_GLASS_SURFACE -> lang.pick("Material", "材质", "マテリアル", "재질")
    NavDestination.STORY_LAYOUT_EFFECTS -> lang.pick("Layout", "布局", "レイアウト", "레이아웃")
    NavDestination.STORY_BUTTON -> "SwiftUI"
    NavDestination.STORY_ICON_BUTTON -> lang.pick("Orb", "圆形", "円形", "원형")
    NavDestination.STORY_CONTROL_GROUP -> lang.pick("Cluster", "组合", "グループ", "그룹")
    NavDestination.STORY_TOGGLE -> lang.pick("Switch", "开关", "スイッチ", "스위치")
    NavDestination.STORY_SLIDER -> lang.pick("Slider", "滑块", "スライダー", "슬라이더")
    NavDestination.STORY_SEGMENTED -> lang.pick("Picker", "分段", "ピッカー", "피커")
    NavDestination.STORY_STEPPER -> lang.pick("Stepper", "步进", "ステッパー", "스테퍼")
    NavDestination.STORY_TEXT_FIELD -> lang.pick("Input", "输入", "入力", "입력")
    NavDestination.STORY_SEARCH_BAR -> lang.pick("Search", "搜索", "検索", "검색")
    NavDestination.STORY_PROGRESS -> lang.pick("Progress", "进度", "進捗", "진행률")
    NavDestination.STORY_GAUGE -> lang.pick("Gauge", "仪表", "ゲージ", "게이지")
    NavDestination.STORY_BADGE_CHIP -> lang.pick("Tags", "标签", "タグ", "태그")
    NavDestination.STORY_MENU -> lang.pick("Menu", "菜单", "メニュー", "메뉴")
    NavDestination.STORY_BARS -> lang.pick("Bars", "栏位", "バー", "바")
    NavDestination.STORY_OVERLAYS -> lang.pick("Overlays", "浮层", "オーバーレイ", "오버레이")
    NavDestination.STORY_CONTAINERS -> lang.pick("Lists", "列表", "リスト", "리스트")
    NavDestination.STORY_PICKERS_POPOVERS -> "P0"
    NavDestination.STORY_NAV_STRUCTURE -> "P1"
    NavDestination.STORY_DATA_EXTRAS -> "P2"
    NavDestination.LIQUID -> "HIG 27"
    NavDestination.METABALL -> "iOS 27"
    NavDestination.DIALOGS -> lang.pick("Core", "核心", "コア", "코어")
}
