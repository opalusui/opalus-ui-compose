package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.opalusui.M3ClassDocCard
import io.github.opalusui.M3SectionHeader
import io.github.opalusui.ParamItem
import io.github.opalusui.i18n.l10n

// Leave room for the pressed platter and the droplet's overshoot during a fast drag.

@Composable
fun LiquidSearchBarStoryPage(isDarkTheme: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = "LiquidSearchBar",
            subtitle = l10n(
                en = "Full SwiftUI `.searchable` suite: programmatic `isPresented`, two-way Metaball Cancel split & merge (`End`/`Start`), inline `tokens`, `.searchScopes`, `.searchSuggestions`, and dictation mic.",
                zh = "完整对齐 SwiftUI `.searchable`：支持 `isPresented` 编程控制、左右双向融球取消拉丝分离/合并、内联 `tokens`、搜索范围栏、补全建议与语音听写按钮。",
                ja = "SwiftUI `.searchable` 完全準拠：`isPresented` 制御、左右双方向メタボール分離・融合、インライン `tokens`、検索スコープ、検索候補、音声入力に対応。",
                ko = "SwiftUI `.searchable` 완전 구현: `isPresented` 제어, 양방향 메타볼 취소 분리/융합, 인라인 `tokens`, 검색 범위, 추천 검색어 및 음성 입력 지원."
            ),
            badge = l10n("Search", "搜索", "検索", "검색")
        )

        LiquidSearchBarSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
        }

        M3ClassDocCard(
            className = "LiquidSearchBar",
            kind = "Composable",
            signature = "fun LiquidSearchBar(query, onQueryChange, placeholder, enabled, isPresented, onPresentedChange, showCancelButton, cancelText, cancelPosition, tokens, onTokenRemove, scopes, selectedScopeIndex, onScopeSelected, scopeActivation, suggestions, onSuggestionSelected, onVoiceClick, onSubmit, onFocusChanged, onCancel, height, tint, backdrop)",
            description = "Matches SwiftUI `.searchable(text:tokens:isPresented:prompt:)` + `.searchScopes` + `.searchSuggestions` + `.onSubmit(of: .search)`. Cancel pill buds off and merges back with a two-way Liquid Metaball bridge.",
            parameters = listOf(
                ParamItem("query / onQueryChange", "String / (String) -> Unit", "—", "Controlled search text (`text: Binding<String>`)."),
                ParamItem("isPresented / onPresentedChange", "Boolean? / ((Boolean) -> Unit)?", "null", "Programmatic search presentation (`isPresented: Binding<Bool>`)."),
                ParamItem("cancelPosition / cancelText", "LiquidSearchCancelPosition / String", "End / \"Cancel\"", "Two-way Metaball droplet split & merge on End (right) or Start (left)."),
                ParamItem("tokens / onTokenRemove", "List<LiquidSearchToken>", "emptyList()", "Inline removable filter chips (`.searchable(text:tokens:)`)."),
                ParamItem("scopes / scopeActivation", "List<String> / LiquidSearchScopeActivation", "emptyList() / OnSearchPresentation", "Segmented scope bar (`.searchScopes(_:activation:)`)."),
                ParamItem("suggestions / onSuggestionSelected", "List<LiquidSearchSuggestion>", "emptyList()", "Floating Liquid Glass autocomplete popover (`.searchSuggestions`)."),
                ParamItem("onVoiceClick / onSubmit", "(() -> Unit)? / ((String) -> Unit)?", "null", "Dictation mic trigger & `ImeAction.Search` submit callback.")
            ),
            codeExample = """
LiquidSearchBar(
    query = query,
    onQueryChange = { query = it },
    isPresented = isPresented,
    onPresentedChange = { isPresented = it },
    tokens = tokens,
    onTokenRemove = { tokens = tokens - it },
    scopes = listOf("All", "Controls", "Feedback"),
    selectedScopeIndex = scopeIdx,
    onScopeSelected = { scopeIdx = it },
    suggestions = suggestions,
    onSubmit = { runSearch(it) },
    tint = Color(0xFF0A84FF)
)
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidSearchToken",
            kind = "Data Class",
            signature = "data class LiquidSearchToken(val id: String, val label: String, val tint: Color = Color.Unspecified)",
            description = "Inline removable filter pill inside `LiquidSearchBar`, aligned with SwiftUI `.searchable(text:tokens:)`.",
            parameters = listOf(
                ParamItem("id", "String", "—", "Stable identifier for token list diffing and removal."),
                ParamItem("label", "String", "—", "Visible chip label rendered inside the search capsule."),
                ParamItem("tint", "Color", "Color.Unspecified", "RGB pill color (auto-selects black/white foreground text by luminance).")
            )
        )

        M3ClassDocCard(
            className = "LiquidSearchSuggestion",
            kind = "Data Class",
            signature = "data class LiquidSearchSuggestion(val title: String, val subtitle: String? = null, val completionText: String = title, val token: LiquidSearchToken? = null)",
            description = "Autocomplete row model for `LiquidSearchBar` suggestions popover, aligned with SwiftUI `.searchSuggestions` + `.searchCompletion(_:)`.",
            parameters = listOf(
                ParamItem("title / subtitle", "String / String?", "— / null", "Primary suggestion title and optional detail line."),
                ParamItem("completionText", "String", "title", "Text written to `onQueryChange` when selected (if `token == null`)."),
                ParamItem("token", "LiquidSearchToken?", "null", "When non-null, renders a `+ Token` indicator and supplies a filter token on tap.")
            )
        )

        M3ClassDocCard(
            className = "LiquidSearchCancelPosition & LiquidSearchScopeActivation",
            kind = "Enum",
            signature = "enum class LiquidSearchCancelPosition { End, Start } / enum class LiquidSearchScopeActivation { OnSearchPresentation, OnTextEntry, Always }",
            description = "Controls Cancel droplet budding side and when the `.searchScopes` segmented bar appears.",
            parameters = listOf(
                ParamItem("End / Start", "LiquidSearchCancelPosition", "End", "Trailing (right) or leading (left) two-way Metaball droplet split/merge."),
                ParamItem("OnSearchPresentation / OnTextEntry / Always", "LiquidSearchScopeActivation", "OnSearchPresentation", "Matches SwiftUI `SearchScopeActivation`.")
            )
        )
    }
}

@Composable
fun LiquidProgressViewStoryPage(isDarkTheme: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = "LiquidProgressView",
            subtitle = l10n(
                en = "SwiftUI `ProgressView` supporting Linear and Circular styles, determinate spring progress or indeterminate loop animations, full RGB `tint`, and optional floating Liquid Glass platter.",
                zh = "对齐 SwiftUI `ProgressView`：支持线性与环形样式、确定态弹簧进度与不定态循环动画、任意 RGB 主题色及悬浮玻璃底座。",
                ja = "SwiftUI `ProgressView` 準拠：リニア・サーキュラー、確定スプリング進捗・不確定ループ、RGB ティント、ガラスプラッターに対応。",
                ko = "SwiftUI `ProgressView` 기준: 선형/원형 스타일, 확정형 스프링 진행률 및 무한 루프 애니메이션, RGB 틴트, 글래스 플래터 지원."
            ),
            badge = l10n("Feedback", "反馈", "フィードバック", "피드백")
        )

        LiquidProgressViewSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
        }

        M3ClassDocCard(
            className = "LiquidProgressView",
            kind = "Composable",
            signature = "fun LiquidProgressView(progress: Float? = null, style: LiquidProgressStyle, tint: Color, colors, trackHeight, circularSize, strokeWidth, inGlassPlatter)",
            description = "Pass `progress = 0f..1f` for spring-animated determinate progress, or `null` for continuous indeterminate animation. Set `inGlassPlatter = true` to float the indicator on a Liquid Glass surface.",
            parameters = listOf(
                ParamItem("progress", "Float?", "null", "0f..1f determinate value, or null for indeterminate."),
                ParamItem("style", "LiquidProgressStyle", "Linear", "Linear horizontal capsule or Circular ring."),
                ParamItem("tint", "Color", "Color.Unspecified", "Arbitrary RGB color for the active bar/arc."),
                ParamItem("inGlassPlatter", "Boolean", "false", "Wraps indicator in a floating LiquidGlassSurface.")
            ),
            codeExample = """
LiquidProgressView(
    progress = downloadProgress,
    style = LiquidProgressStyle.Circular,
    tint = Color(0xFF30D158),
    inGlassPlatter = true
)
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidProgressStyle & LiquidProgressColors",
            kind = "Enum / Data Class",
            signature = "enum class LiquidProgressStyle { Linear, Circular } / data class LiquidProgressColors(trackColor: Color, indicatorColor: Color)",
            description = "Companion style enum and color palette for `LiquidProgressView` (`LiquidProgressDefaults.colors(...)`).",
            parameters = listOf(
                ParamItem("Linear / Circular", "LiquidProgressStyle", "Linear", "Horizontal rounded capsule track or circular progress ring."),
                ParamItem("trackColor", "Color", "Theme controlTrack", "Background rail color behind the active fill."),
                ParamItem("indicatorColor", "Color", "Theme accent", "Active progress bar/arc color (overridden by `tint`).")
            )
        )
    }
}

@Composable
fun LiquidBadgeChipStoryPage(isDarkTheme: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = l10n("LiquidBadge & LiquidChip", "LiquidBadge 徽章与 LiquidChip 标签", "LiquidBadge と LiquidChip", "LiquidBadge 및 LiquidChip"),
            subtitle = l10n(
                en = "SwiftUI `.badge(...)` notification pills/dots with auto-contrast RGB text, plus interactive floating Liquid Glass filter/tag chips.",
                zh = "对齐 SwiftUI `.badge(...)` 的通知徽章与圆点（支持 RGB 亮度自适应文字），以及可交互悬浮流体玻璃筛选标签。",
                ja = "SwiftUI `.badge(...)` 準拠の通知バッジ（RGB 明度自動テキスト適応）とインタラクティブな流体ガラスフィルターチップ。",
                ko = "SwiftUI `.badge(...)` 기반 알림 배지(RGB 밝기 자동 텍스트 대비) 및 인터랙티브 리퀴드 글래스 필터 칩."
            ),
            badge = l10n("Feedback", "反馈", "フィードバック", "피드백")
        )

        LiquidBadgeChipSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
        }

        M3ClassDocCard(
            className = "LiquidBadge & LiquidChip",
            kind = "Composable",
            signature = "fun LiquidBadge(count, text, maxCount, tint) / fun LiquidChip(selected, onClick, tint, leadingContent, trailingContent, label)",
            description = "`LiquidBadge` caps counts cleanly at `maxCount+` and chooses black/white text by RGB luminance. `LiquidChip` elevates to Prominent glass when selected and supports `Modifier.liquidMetaball`.",
            parameters = listOf(
                ParamItem("count / text / maxCount", "Int? / String? / Int", "null / null / 99", "Numeric badge, text badge, or dot when both omitted."),
                ParamItem("selected", "Boolean", "—", "Switches `LiquidChip` between Regular and Prominent tinted glass."),
                ParamItem("tint", "Color", "Color.Unspecified", "Arbitrary RGB color with automatic contrast foreground.")
            ),
            codeExample = """
LiquidChip(
    selected = isFav,
    onClick = { isFav = !isFav },
    tint = Color(0xFFFF375F),
    trailingContent = { LiquidBadge(count = 12) }
) {
    Text("Favorites")
}
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidBadge",
            kind = "Composable",
            signature = "fun LiquidBadge(modifier, count: Int? = null, text: String? = null, maxCount: Int = 99, tint: Color = Color.Unspecified)",
            description = "Standalone SwiftUI `.badge(...)` notification pill or compact dot with automatic luminance-adaptive text color.",
            parameters = listOf(
                ParamItem("count / maxCount", "Int? / Int", "null / 99", "Formats numbers `> maxCount` as `99+`; hidden if `<= 0`."),
                ParamItem("text", "String?", "null", "Custom short badge label such as `\"NEW\"` or `\"BETA\"`."),
                ParamItem("tint", "Color", "scheme.destructive", "Background badge RGB color.")
            )
        )

        M3ClassDocCard(
            className = "LiquidChip",
            kind = "Composable",
            signature = "fun LiquidChip(selected, onClick, modifier, enabled, tint, leadingContent, trailingContent, backdrop, label)",
            description = "Selectable floating Liquid Glass filter/tag pill with press swell, pull inertia, and optional Metaball fusion.",
            parameters = listOf(
                ParamItem("selected / onClick", "Boolean / () -> Unit", "—", "Active state switching between Regular and Prominent tinted glass."),
                ParamItem("leadingContent / trailingContent", "(@Composable () -> Unit)?", "null", "Optional leading icon or trailing `LiquidBadge` slot.")
            )
        )
    }
}

@Composable
fun LiquidMenuStoryPage(isDarkTheme: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = "LiquidMenu",
            subtitle = l10n(
                en = "Morphing iOS 26/27 Liquid Glass `Menu` aligned with SwiftUI `Menu`. The trigger pill melts seamlessly into the elevated menu card with unclipped floating shadow, nested submenus, sections, and shortcuts.",
                zh = "对齐 SwiftUI `Menu` 的流体形变菜单：静止态为原生 `LiquidButton`，点击后双轴流体倾泻展开为悬浮玻璃菜单，支持嵌套子菜单、分组标题与快捷键。",
                ja = "SwiftUI `Menu` 準拠のモーフィング流体ガラスメニュー。トリガーボタンから滑らかに展開し、ネストサブメニュー・セクション・ショートカットに対応。",
                ko = "SwiftUI `Menu` 기준의 모핑 리퀴드 글래스 메뉴. 트리거 버튼이 메뉴 카드로 자연스럽게 펼쳐지며 중첩 서브메뉴, 섹션, 단축키를 지원합니다."
            ),
            badge = l10n("Menus", "菜单", "メニュー", "메뉴")
        )

        LiquidMenuSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
        }

        M3ClassDocCard(
            className = "LiquidMenu",
            kind = "Composable",
            signature = "fun LiquidMenu(expanded, onExpandedChange, items, header, menuWidth, menuOrder, dismissBehavior, primaryAction, triggerStyle, triggerSize, triggerRole, tint, backdrop, trigger)",
            description = "Matches SwiftUI `Menu` on iOS 26/27. Wraps a genuine `LiquidButton` trigger at rest that melts with staggered two-axis liquid pour into the floating glass menu card.",
            parameters = listOf(
                ParamItem("expanded / onExpandedChange", "Boolean / (Boolean) -> Unit", "—", "Controls trigger-to-menu liquid morph state."),
                ParamItem("trigger", "@Composable () -> Unit", "—", "Label rendered inside the resting `LiquidButton` trigger."),
                ParamItem("triggerStyle / triggerSize / triggerRole", "LiquidButtonStyle / Size / Role", "Glass / Medium / Default", "Configures the resting `LiquidButton` appearance."),
                ParamItem("items", "List<LiquidMenuItem>", "—", "Menu entries, sections, and nested submenus."),
                ParamItem("primaryAction", "(() -> Unit)?", "null", "Tap triggers `primaryAction`; long-press melts open the menu."),
                ParamItem("dismissBehavior / menuOrder", "LiquidMenuActionDismissBehavior / LiquidMenuOrder", "Automatic", "Matches `.menuActionDismissBehavior(_:)` and `.menuOrder(_:)`.")
            ),
            codeExample = """
LiquidMenu(
    expanded = expanded,
    onExpandedChange = { expanded = it },
    header = "ACTIONS",
    items = listOf(
        LiquidMenuItem("Duplicate", trailingLabel = "⌘D", onClick = { duplicate() }),
        LiquidMenuItem("Export As", subItems = listOf(
            LiquidMenuItem("PDF", onClick = { exportPdf() }),
            LiquidMenuItem("PNG", onClick = { exportPng() })
        )),
        LiquidMenuItem("Delete", destructive = true, onClick = { delete() })
    )
) {
    Text("Actions ▾")
}
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidMenuItem",
            kind = "Data Class",
            signature = "data class LiquidMenuItem(title, subtitle = null, leadingIcon = null, trailingLabel = null, selected = false, destructive = false, enabled = true, sectionHeader = null, subItems = emptyList(), dismissOnClick = null, onClick = {})",
            description = "Companion action/section/submenu model for every row inside `LiquidMenu`.",
            parameters = listOf(
                ParamItem("title / subtitle", "String / String?", "— / null", "Primary action label and optional secondary description."),
                ParamItem("leadingIcon / trailingLabel", "(@Composable () -> Unit)? / String?", "null / null", "Optional leading icon slot and trailing shortcut badge (e.g. `\"⌘1\"`)."),
                ParamItem("selected / destructive / enabled", "Boolean", "false / false / true", "Checkmark indicator, red destructive role (auto-inserts hairline divider), and enabled flag."),
                ParamItem("sectionHeader", "String?", "null", "Starts a new SwiftUI `Section` with a divider and uppercase header above this row."),
                ParamItem("subItems", "List<LiquidMenuItem>", "emptyList()", "When non-empty, renders `›` and drills inline into the nested submenu with `‹ Back`."),
                ParamItem("dismissOnClick / onClick", "Boolean? / () -> Unit", "null / {}", "Per-item override for menu dismiss behavior and action callback.")
            )
        )

        M3ClassDocCard(
            className = "LiquidMenuOrder & LiquidMenuActionDismissBehavior",
            kind = "Enum",
            signature = "enum class LiquidMenuOrder { Automatic, Fixed, Priority } / enum class LiquidMenuActionDismissBehavior { Automatic, Disabled }",
            description = "SwiftUI `.menuOrder(_:)` and `.menuActionDismissBehavior(_:)` companion enums.",
            parameters = listOf(
                ParamItem("Automatic / Fixed / Priority", "LiquidMenuOrder", "Automatic", "Controls item ordering relative to the trigger."),
                ParamItem("Automatic / Disabled", "LiquidMenuActionDismissBehavior", "Automatic", "`Disabled` keeps the menu open after tapping toggle items.")
            )
        )
    }
}
