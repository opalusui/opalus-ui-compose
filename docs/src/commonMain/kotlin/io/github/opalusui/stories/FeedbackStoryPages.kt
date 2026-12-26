package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.opalusui.M3ClassDocCard
import io.github.opalusui.M3SectionHeader
import io.github.opalusui.ParamItem
import io.github.opalusui.i18n.l10n
import io.github.opalusui.opalus.ui.liquid.controls.LiquidBadge
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidChip
import io.github.opalusui.opalus.ui.liquid.controls.LiquidMenu
import io.github.opalusui.opalus.ui.liquid.controls.LiquidMenuActionDismissBehavior
import io.github.opalusui.opalus.ui.liquid.controls.LiquidMenuItem
import io.github.opalusui.opalus.ui.liquid.controls.LiquidProgressStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidProgressView
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSearchBar
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSearchCancelPosition
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSearchScopeActivation
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSearchSuggestion
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSearchToken
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSegmentedControl
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSlider
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidSearchBarStoryPage(isDarkTheme: Boolean) {
    val defaultStatus = l10n(
        en = "Focus or toggle Presented to watch two-way droplet split & merge",
        zh = "聚焦输入框或点击按钮，观察搜索框与取消液滴的双向分离与融合",
        ja = "フォーカスまたはボタン切替で双方向メタボール分離・融合を確認",
        ko = "포커스하거나 버튼을 눌러 양방향 메타볼 분리/융합을 확인하세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var query by remember { mutableStateOf("") }
    var isPresented by remember { mutableStateOf(false) }
    var cancelSideIdx by remember { mutableStateOf(0) }
    var searchSurfaceIdx by remember { mutableStateOf(0) }
    var selectedScope by remember { mutableStateOf(0) }
    var tokens by remember { mutableStateOf<List<LiquidSearchToken>>(emptyList()) }
    val cancelPos = if (cancelSideIdx == 0) LiquidSearchCancelPosition.End else LiquidSearchCancelPosition.Start
    val scopes = listOf("All", "Controls", "Feedback", "Layout")

    val allSuggestions = remember {
        listOf(
            LiquidSearchSuggestion("LiquidButton", "Action · SwiftUI roles & RGB tint", "LiquidButton"),
            LiquidSearchSuggestion("LiquidToggle", "Input · 4-substep inertial droplet", "LiquidToggle"),
            LiquidSearchSuggestion(
                title = "Filter: iOS 26 HIG",
                subtitle = "Adds a removable search token",
                completionText = "",
                token = LiquidSearchToken("ios26", "iOS 26", Color(0xFFAF52DE))
            ),
            LiquidSearchSuggestion(
                title = "Filter: Metaball",
                subtitle = "Adds a removable search token",
                completionText = "",
                token = LiquidSearchToken("metaball", "Metaball", Color(0xFF30D158))
            )
        )
    }
    val visibleSuggestions = remember(query, tokens) {
        allSuggestions.filter { s ->
            val tokenNotAdded = s.token == null || tokens.none { it.id == s.token!!.id }
            val matchesQuery = query.isBlank() || s.title.contains(query, ignoreCase = true)
            tokenNotAdded && matchesQuery
        }
    }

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

        StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status) { env ->
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                LiquidSegmentedControl(
                    items = listOf("Cancel: End", "Cancel: Start"),
                    selectedIndex = cancelSideIdx,
                    onSelectedIndexChange = { cancelSideIdx = it },
                    modifier = Modifier.width(230.dp)
                )
                LiquidSegmentedControl(
                    items = listOf("Glass", "Solid (100%)"),
                    selectedIndex = searchSurfaceIdx,
                    onSelectedIndexChange = { searchSurfaceIdx = it },
                    modifier = Modifier.width(210.dp)
                )
                LiquidButton(
                    onClick = {
                        isPresented = !isPresented
                        status = if (isPresented) "Programmatic isPresented = true (Split)" else "Programmatic isPresented = false (Merge)"
                    },
                    style = if (isPresented) LiquidButtonStyle.GlassProminent else LiquidButtonStyle.Glass,
                    tint = env.accent
                ) {
                    Text(if (isPresented) "Dismiss Search" else "Present Search", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            LiquidSearchBar(
                query = query,
                onQueryChange = {
                    query = it
                    status = "Query = \"$it\""
                },
                placeholder = "Search Liquid Glass...",
                isPresented = isPresented,
                onPresentedChange = { presented ->
                    isPresented = presented
                },
                cancelPosition = cancelPos,
                tokens = tokens,
                onTokenRemove = { removed ->
                    tokens = tokens.filterNot { it.id == removed.id }
                    status = "Removed token: ${removed.label}"
                },
                scopes = scopes,
                selectedScopeIndex = selectedScope,
                onScopeSelected = { idx ->
                    selectedScope = idx
                    status = "Scope -> ${scopes[idx]}"
                },
                scopeActivation = LiquidSearchScopeActivation.OnSearchPresentation,
                suggestions = visibleSuggestions,
                onSuggestionSelected = { suggestion ->
                    val t = suggestion.token
                    if (t != null) {
                        tokens = tokens + t
                        status = "Added token: ${t.label}"
                    } else {
                        status = "Completed suggestion: ${suggestion.completionText}"
                    }
                },
                onVoiceClick = { status = "Voice / Dictation triggered" },
                tint = env.accent,
                surfaceStyle = if (searchSurfaceIdx == 1 || env.isSolid) LiquidGlassDefaults.solid(isDark = env.isDark) else null,
                onFocusChanged = { focused -> if (focused) status = "Focused (Cancel droplet split)" },
                onSubmit = { submitted -> status = "Submitted: \"$submitted\" [${scopes[selectedScope]}]" },
                onCancel = {
                    isPresented = false
                    tokens = emptyList()
                    status = "Cancelled (Cancel droplet merged back)"
                },
                modifier = Modifier.width(460.dp)
            )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidProgressViewStoryPage(isDarkTheme: Boolean) {
    var progress by remember { mutableFloatStateOf(0.68f) }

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

        StoryPlaygroundShell(isDarkTheme = isDarkTheme) { env ->
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.width(260.dp)) {
                    Text("Linear Determinate (${(progress * 100).roundToInt()}%)", fontSize = 12.sp, color = if (env.isDark) Color.White else Color(0xFF1F2937))
                    LiquidProgressView(progress = progress, tint = env.accent, inGlassPlatter = true, surfaceStyle = env.surfaceStyle)
                    Text("Linear Indeterminate", fontSize = 12.sp, color = if (env.isDark) Color.White else Color(0xFF1F2937))
                    LiquidProgressView(progress = null, tint = env.accent)
                }

                LiquidProgressView(progress = progress, style = LiquidProgressStyle.Circular, tint = env.accent, inGlassPlatter = true, surfaceStyle = env.surfaceStyle)
                LiquidProgressView(progress = null, style = LiquidProgressStyle.Circular, tint = env.accent, inGlassPlatter = true, surfaceStyle = env.surfaceStyle)
            }

            LiquidSlider(
                value = progress,
                onValueChange = { progress = it },
                tint = env.accent,
                minimumValueLabel = { Text("0%", fontSize = 11.sp, color = if (env.isDark) Color.White else Color(0xFF475569)) },
                maximumValueLabel = { Text("100%", fontSize = 11.sp, color = if (env.isDark) Color.White else Color(0xFF475569)) },
                modifier = Modifier.width(300.dp)
            )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidBadgeChipStoryPage(isDarkTheme: Boolean) {
    val defaultStatus = l10n(
        en = "Select filter chips or adjust RGB tint",
        zh = "点击筛选标签或调节 RGB 主题色查看自动对比度适配",
        ja = "フィルターチップの選択や RGB ティント変更で自動コントラストを確認",
        ko = "필터 칩을 선택하거나 RGB 틴트를 조절해 자동 대비를 확인하세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var selectedTag by remember { mutableStateOf("All") }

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

        StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status) { env ->
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                listOf("All", "Photos", "Videos", "Favorites").forEach { tag ->
                    LiquidChip(
                        selected = selectedTag == tag,
                        onClick = {
                            selectedTag = tag
                            status = "Chip selected: $tag"
                        },
                        tint = env.accent,
                        surfaceStyle = env.surfaceStyle,
                        trailingContent = if (tag == "Favorites") {
                            { LiquidBadge(count = 12, tint = env.accent) }
                        } else null
                    ) {
                        Text(tag, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                LiquidBadge(count = 3)
                LiquidBadge(count = 128, tint = env.accent)
                LiquidBadge(text = "NEW", tint = Color(0xFF30D158))
                LiquidBadge(text = "BETA", tint = Color(0xFFFFE600))
                LiquidBadge(tint = env.accent)
            }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidMenuStoryPage(isDarkTheme: Boolean) {
    val defaultStatus = l10n(
        en = "Tap the trigger capsule to watch it melt directly into the menu",
        zh = "点击触发按钮，观看按钮像流水一样直接融化展开为悬浮菜单",
        ja = "トリガーをタップしてボタンがメニューへ滑らかに溶け広がる動きを体験",
        ko = "트리거 버튼을 탭하여 메뉴로 유체처럼 녹아 펼쳐지는 모션을 확인하세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var expanded by remember { mutableStateOf(false) }
    var sortOption by remember { mutableStateOf("Date Modified") }
    var keepOpen by remember { mutableStateOf(false) }
    var showHidden by remember { mutableStateOf(false) }
    var menuSurfaceIdx by remember { mutableStateOf(0) }
    var useTextTrigger by remember { mutableStateOf(false) }
    var morphTrigger by remember { mutableStateOf(true) }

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

        StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status) { env ->
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                LiquidSegmentedControl(
                    items = listOf("Auto Dismiss", "Stay Open"),
                    selectedIndex = if (keepOpen) 1 else 0,
                    onSelectedIndexChange = { keepOpen = it == 1 },
                    modifier = Modifier.width(230.dp)
                )
                LiquidSegmentedControl(
                    items = listOf("Glass", "Solid (100%)"),
                    selectedIndex = menuSurfaceIdx,
                    onSelectedIndexChange = { menuSurfaceIdx = it },
                    modifier = Modifier.width(210.dp)
                )
                LiquidSegmentedControl(
                    items = listOf("Button", "Text"),
                    selectedIndex = if (useTextTrigger) 1 else 0,
                    onSelectedIndexChange = { useTextTrigger = it == 1 },
                    modifier = Modifier.width(170.dp)
                )
                LiquidSegmentedControl(
                    items = listOf("Morph", "Keep"),
                    selectedIndex = if (morphTrigger) 0 else 1,
                    onSelectedIndexChange = { morphTrigger = it == 0 },
                    modifier = Modifier.width(160.dp)
                )
            }

            // Extra breathing room around the morphing glass so the elevated floating shadow is showcased
            Box(modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)) {
                LiquidMenu(
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    header = "SORT BY",
                    morphFromTrigger = morphTrigger,
                    dismissBehavior = if (keepOpen) {
                        LiquidMenuActionDismissBehavior.Disabled
                    } else {
                        LiquidMenuActionDismissBehavior.Automatic
                    },
                    tint = env.accent,
                    triggerStyle = when {
                        useTextTrigger -> LiquidButtonStyle.Plain
                        menuSurfaceIdx == 1 || env.isSolid -> LiquidButtonStyle.Solid
                        else -> LiquidButtonStyle.Glass
                    },
                    surfaceStyle = if (menuSurfaceIdx == 1 || env.isSolid) LiquidGlassDefaults.solid(isDark = env.isDark) else null,
                    items = listOf(
                        LiquidMenuItem(
                            title = "Date Modified",
                            subtitle = "Newest items first",
                            trailingLabel = "⌘1",
                            selected = sortOption == "Date Modified",
                            onClick = {
                                sortOption = "Date Modified"
                                status = "Selected: Date Modified"
                            }
                        ),
                        LiquidMenuItem(
                            title = "Name (A–Z)",
                            trailingLabel = "⌘2",
                            selected = sortOption == "Name (A–Z)",
                            onClick = {
                                sortOption = "Name (A–Z)"
                                status = "Selected: Name (A–Z)"
                            }
                        ),
                        LiquidMenuItem(
                            title = "File Size",
                            trailingLabel = "⌘3",
                            selected = sortOption == "File Size",
                            onClick = {
                                sortOption = "File Size"
                                status = "Selected: File Size"
                            }
                        ),
                        LiquidMenuItem(
                            title = "Show Hidden Files",
                            sectionHeader = "OPTIONS",
                            selected = showHidden,
                            dismissOnClick = false,
                            onClick = {
                                showHidden = !showHidden
                                status = "Show Hidden Files = $showHidden"
                            }
                        ),
                        LiquidMenuItem(
                            title = "Export As",
                            subtitle = "Nested SwiftUI submenu",
                            subItems = listOf(
                                LiquidMenuItem("PDF Document", trailingLabel = "⇧⌘P", onClick = { status = "Exported as PDF" }),
                                LiquidMenuItem("PNG Image", trailingLabel = "⇧⌘E", onClick = { status = "Exported as PNG" }),
                                LiquidMenuItem("JSON Tokens", onClick = { status = "Exported as JSON" })
                            )
                        ),
                        LiquidMenuItem(
                            title = "Clear Filters",
                            destructive = true,
                            onClick = {
                                sortOption = "Date Modified"
                                showHidden = false
                                status = "Cleared Filters"
                            }
                        )
                    )
                ) {
                    Text("Sort: $sortOption ▾", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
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
