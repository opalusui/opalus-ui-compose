package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import kotlin.math.roundToInt

private val segmentedControlSpacing = Arrangement.spacedBy(32.dp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidSearchBarSample(shell: SampleShell) {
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
    shell(status) { env ->
        FlowRow(
            horizontalArrangement = segmentedControlSpacing,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            LiquidSegmentedControl(
                items = listOf("Cancel: End", "Cancel: Start"),
                selectedIndex = cancelSideIdx,
                onSelectedIndexChange = { cancelSideIdx = it },
                modifier = Modifier.width(230.dp)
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
            surfaceStyle = env.surfaceStyle,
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidProgressViewSample(shell: SampleShell) {
    var progress by remember { mutableFloatStateOf(0.68f) }
    shell(null) { env ->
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidBadgeChipSample(part: StoryPart? = null, shell: SampleShell) {
    val defaultStatus = l10n(
        en = "Select filter chips or adjust RGB tint",
        zh = "点击筛选标签或调节 RGB 主题色查看自动对比度适配",
        ja = "フィルターチップの選択や RGB ティント変更で自動コントラストを確認",
        ko = "필터 칩을 선택하거나 RGB 틴트를 조절해 자동 대비를 확인하세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var selectedTag by remember { mutableStateOf("All") }
    shell(status) { env ->
        if (part == null || part == StoryPart.Chips) {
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
        }

        if (part == null || part == StoryPart.Badges) {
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
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidMenuSample(shell: SampleShell) {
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
    var useTextTrigger by remember { mutableStateOf(false) }
    var morphTrigger by remember { mutableStateOf(true) }
    shell(status) { env ->
        FlowRow(
            horizontalArrangement = segmentedControlSpacing,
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
                    env.isSolid -> LiquidButtonStyle.Solid
                    else -> LiquidButtonStyle.Glass
                },
                surfaceStyle = env.surfaceStyle,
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
}
