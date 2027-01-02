package io.github.opalusui.playground

import androidx.compose.foundation.interaction.MutableInteractionSource

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.opalusui.opalus.ui.liquid.*
import io.github.opalusui.opalus.ui.liquid.controls.*
import io.github.opalusui.opalus.ui.liquid.foundation.*
import io.github.opalusui.opalus.ui.material3.dialog.*
import io.github.opalusui.opalus.ui.material3.drawer.*
import io.github.opalusui.opalus.ui.surface.useSurface
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
internal fun Demo(sample: Sample, l: Language, back: () -> Unit) {
    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ComponentPreview(sample, l, back)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ComponentPreview(sample: Sample, l: Language, back: () -> Unit) {
    val title = sample.title(l)
    val done = l("完成", "Done", "完了", "완료")
    val cancel = l("取消", "Cancel", "キャンセル", "취소")
    val open = l("打开", "Open", "開く", "열기")
    val search = l("搜索", "Search", "検索", "검색")
    val labels = listOf(l("首页", "Home", "ホーム", "홈"), l("探索", "Explore", "探索", "탐색"), l("收藏", "Saved", "保存", "저장"))
    val accent = LiquidTheme.colorScheme.accent
    val backdrop = LocalLiquidBackdrop.current
    var index by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    val close = { visible = false }
    val show = { visible = true }
    val select: (Int) -> Unit = { index = it }
    val gap = Arrangement.spacedBy(12.dp)
    when (sample) {
        Sample.TabBar -> LiquidTabBar(
            items = labels, selectedTabIndex = { index }, onTabSelected = { i, _ -> index = i },
            modifier = Modifier.blockPredictiveBack(),
            inactiveItem = { _, item -> LiquidTabItem(label = { Text(item) }) }
        )
        Sample.NavigationBar -> {
            LiquidNavigationBar(title,
                modifier = Modifier.blockPredictiveBack(),
                titleDisplayMode = if (visible) LiquidNavigationTitleMode.Large else LiquidNavigationTitleMode.Inline,
                leading = { LiquidIconButton(back) { Chevron(reverse = true) } },
                trailing = {
                    LiquidButton({ visible = !visible }, style = LiquidButtonStyle.Plain, size = LiquidButtonSize.Small) {
                        Text(if (visible) l("行内", "Inline", "インライン", "인라인") else l("大标题", "Large", "大きなタイトル", "큰 제목"))
                    }
                })
        }
        Sample.FloatingToolbar -> LiquidFloatingToolbar(labels.mapIndexed { i, label ->
            LiquidToolbarItem("$i", label, prominent = index == i, badgeCount = if (i == 1) 3 else 0) { index = i }
        }, modifier = Modifier.blockPredictiveBack())
        Sample.Sidebar, Sample.NavigationSplitView -> {
            val mail = l("邮件", "Mail", "メール", "메일")
            val system = l("系统", "System", "システム", "시스템")
            val items = listOf(
                LiquidSidebarItem("inbox", l("收件箱", "Inbox", "受信", "받은 편지함"), section = mail, badge = "4", icon = { LiquidGlyphInbox() }),
                LiquidSidebarItem("prefs", l("偏好设置", "Preferences", "環境設定", "환경설정"), section = system, icon = { LiquidGlyphSettings() }),
                LiquidSidebarItem("about", l("关于", "About", "情報", "정보"), section = system, icon = { LiquidGlyphInfo() })
            )
            var selected by remember { mutableStateOf("inbox") }
            val onSelect: (LiquidSidebarItem) -> Unit = { selected = it.id }
            if (sample == Sample.Sidebar) {
                LiquidSidebar(items, selected, onSelect, modifier = Modifier.blockPredictiveBack())
            } else {
                LiquidNavigationSplitView(items, selected, onSelect, modifier = Modifier.blockPredictiveBack()) { _, _ ->
                    Text(items.first { it.id == selected }.title, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(when (selected) {
                        "inbox" -> l("4 封未读邮件", "4 unread messages", "未開封 4 件", "읽지 않은 메일 4개")
                        "prefs" -> l("外观与语言", "Appearance and Language", "外観と言語", "모양 및 언어")
                        else -> "Opalus UI"
                    }, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Sample.TabBarBottomAccessory -> LiquidTabBarBottomAccessory(
            l("午夜海浪", "Midnight Waves", "ミッドナイト・ウェーブ", "미드나잇 웨이브"),
            subtitle = l("Opalus 声景", "Opalus Soundscapes", "Opalus サウンドスケープ", "Opalus 사운드스케이프"),
            modifier = Modifier.blockPredictiveBack(),
            leading = { Text("♪", fontSize = 20.sp) },
            trailing = {
                LiquidIconButton({ visible = !visible }, style = LiquidButtonStyle.Plain, size = 34.dp) {
                    Text(if (visible) "❚❚" else "▶", color = LiquidTheme.colorScheme.onGlass)
                }
            }, onClick = { visible = !visible })
        Sample.TabSearchOrb -> LiquidTabSearchOrb(visible, { visible = it }, text, { text = it }, modifier = Modifier.blockPredictiveBack(), placeholder = search, cancelText = cancel)
        Sample.PageControl -> LiquidPageControl(5, index, select, modifier = Modifier.blockPredictiveBack())
        Sample.Button -> FlowRow(horizontalArrangement = gap, verticalArrangement = gap) {
            LiquidButtonStyle.entries.forEach { style ->
                LiquidButton({ text = style.name }, modifier = Modifier.blockPredictiveBack(), style = style) { Text(style.name) }
            }
            LiquidButton({ text = done }, modifier = Modifier.blockPredictiveBack(), role = LiquidButtonRole.Confirm) { Text(done) }
            LiquidButton({ text = cancel }, modifier = Modifier.blockPredictiveBack(), role = LiquidButtonRole.Cancel) { Text(cancel) }
        }
        Sample.IconButton -> FlowRow(horizontalArrangement = gap, verticalArrangement = gap) {
            listOf(LiquidButtonStyle.Glass, LiquidButtonStyle.GlassProminent, LiquidButtonStyle.Tinted,
                LiquidButtonStyle.Clear).forEachIndexed { i, style ->
                LiquidIconButton({ index = i }, modifier = Modifier.blockPredictiveBack(), style = style) { Text(listOf("+", "✦", "♥", "★")[i]) }
            }
        }
        Sample.ControlGroup -> LiquidControlGroup(modifier = Modifier.blockPredictiveBack()) {
            labels.forEachIndexed { i, label ->
                if (i > 0) Divider()
                Item({ index = i }) { Text(label, color = if (i == index) accent else LocalContentColor.current) }
            }
        }
        Sample.Link -> LiquidLink("Opalus", modifier = Modifier.blockPredictiveBack(), onOpen = { index++ })
        Sample.ShareLink -> LiquidShareLink(label = title, modifier = Modifier.blockPredictiveBack(), onShare = { index++ })
        Sample.EditButton -> LiquidEditButton(
            isEditing = visible,
            onToggle = { visible = it },
            modifier = Modifier.blockPredictiveBack(),
            content = { editing ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (editing) CheckIcon(LocalContentColor.current)
                    Text(
                        text = if (editing) done else l("编辑", "Edit", "編集", "편집"),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
        Sample.PasteButton -> LiquidPasteButton({ index++ }, modifier = Modifier.blockPredictiveBack(), label = title)
        Sample.Toggle -> {
            var enabled by remember { mutableStateOf(true) }
            LiquidToggle(enabled, { enabled = it }, modifier = Modifier.blockPredictiveBack())
            LiquidToggle(visible, { visible = it }, modifier = Modifier.blockPredictiveBack())
        }
        Sample.Slider -> {
            var value by remember { mutableFloatStateOf(.55f) }
            var stepped by remember { mutableFloatStateOf(.5f) }
            Text("${(value * 100).roundToInt()}%")
            LiquidSlider(value, { value = it }, modifier = Modifier.blockPredictiveBack())
            Text("${(stepped * 4).roundToInt()}/4")
            LiquidSlider(stepped, { stepped = it }, modifier = Modifier.blockPredictiveBack(), steps = 3)
        }
        Sample.Stepper -> {
            var count by remember { mutableIntStateOf(3) }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = gap) {
                LiquidStepper(count, { count = it }, modifier = Modifier.blockPredictiveBack(), valueRange = 0..10); Text("$count / 10")
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = gap) {
                LiquidStepper(index, select, modifier = Modifier.blockPredictiveBack(), valueRange = 0..4, wraps = true); Text("$index / 4")
            }
        }
        Sample.SegmentedControl -> {
            var period by remember { mutableIntStateOf(1) }
            var media by remember { mutableIntStateOf(0) }
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                LiquidSegmentedControl(
                    listOf(l("日", "Day", "日", "일"), l("周", "Week", "週", "주"), l("月", "Month", "月", "월"), l("年", "Year", "年", "년")),
                    period,
                    onSelectedIndexChange = { period = it },
                    modifier = Modifier.blockPredictiveBack()
                )
                LiquidSegmentedControl(
                    listOf(l("照片", "Photos", "写真", "사진"), l("视频", "Videos", "ビデオ", "비디오")),
                    media,
                    onSelectedIndexChange = { media = it },
                    modifier = Modifier.blockPredictiveBack()
                )
            }
        }
        Sample.TextField -> LiquidTextField(
            text,
            { text = it },
            modifier = Modifier.blockPredictiveBack(),
            placeholder = l("name@example.com", "name@icloud.com", "name@icloud.com", "name@icloud.com"),
            label = l("账号", "Account", "アカウント", "계정")
        )
        Sample.SecureField -> {
            val scheme = LocalLiquidColorScheme.current
            LiquidSecureField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.blockPredictiveBack(),
                placeholder = title,
                revealToggle = { revealed, onToggle ->
                    Text(
                        text = if (revealed) l("隐藏", "Hide", "隠す", "숨기기") else l("显示", "Show", "表示", "보기"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onGlassSecondary,
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onToggle
                        )
                    )
                }
            )
        }
        Sample.TextEditor -> LiquidTextEditor(text, { text = it }, modifier = Modifier.blockPredictiveBack(), placeholder = title, characterLimit = 180)
        Sample.SearchBar -> LiquidSearchBar(text, { text = it }, modifier = Modifier.blockPredictiveBack(), placeholder = search, cancelText = cancel)
        Sample.Picker -> {
            val options = listOf("1080p", "2K", "4K", "8K")
            LiquidPicker(options, index, { i, _ -> index = i }, modifier = Modifier.blockPredictiveBack(), label = l("分辨率", "Resolution", "解像度", "해상도"))
            LiquidPicker(options, index, { i, _ -> index = i }, modifier = Modifier.blockPredictiveBack(), style = LiquidPickerStyle.Wheel)
        }
        Sample.DatePicker -> {
            val scheme = LocalLiquidColorScheme.current
            val weekdays = listOf(
                l("日", "S", "日", "일"),
                l("一", "M", "月", "월"),
                l("二", "T", "火", "화"),
                l("三", "W", "水", "수"),
                l("四", "T", "木", "목"),
                l("五", "F", "金", "금"),
                l("六", "S", "土", "토")
            )
            LiquidDatePickerStyle.entries.forEach { style ->
                key(style) {
                    var date by remember { mutableStateOf(LiquidLocalDate(2026, 12, 26)) }
                    var time by remember { mutableStateOf(LiquidLocalTime(9, 41)) }
                    LiquidDatePicker(
                        date,
                        { date = it },
                        modifier = Modifier.blockPredictiveBack(),
                        time = time,
                        onTimeChange = { time = it },
                        style = style,
                        components = if (style == LiquidDatePickerStyle.Wheel) LiquidDatePickerComponents.HourAndMinute
                        else LiquidDatePickerComponents.DateAndTime,
                        monthYearHeader = { year, month ->
                            Text(
                                text = l(
                                    "${year}年${month}月",
                                    "${LiquidLocalDate.monthName(month)} $year",
                                    "${year}年${month}月",
                                    "${year}년 ${month}월"
                                ),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onGlass
                            )
                        },
                        weekdayHeader = { dayOfWeek ->
                            Text(
                                text = weekdays.getOrElse(dayOfWeek) { "" },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = scheme.onGlassSecondary
                            )
                        },
                        timeLabel = {
                            Text(
                                text = l("时间", "Time", "時刻", "시간"),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = scheme.onGlass
                            )
                        }
                    )
                }
            }
        }
        Sample.ColorPicker -> {
            val scheme = LocalLiquidColorScheme.current
            var color by remember(accent) { mutableStateOf(accent) }
            LiquidColorPicker(
                selectedColor = color,
                onColorChange = { color = it },
                modifier = Modifier.blockPredictiveBack(),
                label = l("主题色", "Accent", "テーマ色", "테마 색상"),
                tabLabel = { mode, selected ->
                    Text(
                        text = when (mode) {
                            LiquidColorPickerMode.Grid -> l("网格", "Grid", "グリッド", "격자")
                            LiquidColorPickerMode.Spectrum -> l("光谱", "Spectrum", "スペクトル", "스펙트럼")
                            LiquidColorPickerMode.Sliders -> l("滑块", "Sliders", "スライダ", "슬라이더")
                        },
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                },
                channelLabel = { channel ->
                    Text(
                        text = when (channel) {
                            LiquidColorChannel.Brightness -> l("亮度", "Brightness", "明度", "밝기")
                            LiquidColorChannel.Red -> l("红", "R", "赤", "R")
                            LiquidColorChannel.Green -> l("绿", "G", "緑", "G")
                            LiquidColorChannel.Blue -> l("蓝", "B", "青", "B")
                            LiquidColorChannel.Alpha -> l("透明度", "A", "不透明度", "투명도")
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onGlassSecondary,
                        modifier = Modifier.padding(end = 2.dp)
                    )
                }
            )
        }

        Sample.List -> LiquidList(rows = labels.mapIndexed { i, label ->
            LiquidListRow(label, selected = index == i, onClick = { index = i })
        }, modifier = Modifier.blockPredictiveBack())
        Sample.DisclosureGroup -> LiquidDisclosureGroup(title, visible, { visible = it }, modifier = Modifier.blockPredictiveBack()) {
            labels.forEach { Text(it) }
        }
        Sample.GroupBox -> LiquidGroupBox(title = title) { labels.forEach { Text(it) } }
        Sample.LabeledContent -> LiquidLabeledContent("Opalus", subtitle = title, value = "1.0")
        Sample.SwipeActionsRow -> LiquidSwipeActionsRow(
            modifier = Modifier.blockPredictiveBack(),
            leadingActions = listOf(LiquidSwipeAction("+1", accent) { index++ }),
            trailingActions = listOf(LiquidSwipeAction("−1", Color.Red) { index-- })
        ) { Text("$title   $index", Modifier.fillMaxWidth().padding(16.dp)) }
        Sample.Table -> LiquidTable(labels, listOf(
            LiquidTableColumn(title, sortKey = { it }) { Text(it) },
            LiquidTableColumn(l("编号", "ID", "番号", "번호")) { Text("0${labels.indexOf(it) + 1}") }
        ), modifier = Modifier.blockPredictiveBack(), selectedIndex = index, onRowClick = { i, _ -> index = i })
        Sample.ContentUnavailableView -> LiquidContentUnavailableView(
            l("没有结果", "No results", "結果なし", "결과 없음"), description = title)
        Sample.Gauge -> {
            Row(horizontalArrangement = gap) {
                LiquidGauge(.65f, gradientColors = listOf(Color(0xFF34C759), Color(0xFFFFCC00), Color(0xFFFF3B30)),
                    label = { Text("CPU", fontSize = 10.sp) })
                LiquidGauge(.65f, style = LiquidGaugeStyle.AccessoryCircularCapacity, tint = accent,
                    label = { Text(l("电量", "BAT", "電池", "배터리"), fontSize = 10.sp) })
            }
            LiquidGauge(.65f, style = LiquidGaugeStyle.LinearCapacity,
                gradientColors = listOf(Color(0xFF32ADE6), accent, Color(0xFFAF52DE)), currentValueLabel = { Text("65%") })
        }
        Sample.ProgressView -> {
            LiquidProgressView(.6f, inGlassPlatter = true)
            Row(horizontalArrangement = gap) {
                LiquidProgressView(.6f, style = LiquidProgressStyle.Circular, inGlassPlatter = true)
                LiquidProgressView(style = LiquidProgressStyle.Circular, inGlassPlatter = true)
            }
        }
        Sample.PullToRefreshIndicator -> {
            LiquidPullToRefreshIndicator(.65f, false)
            LiquidPullToRefreshIndicator(1f, true)
        }
        Sample.Badge -> Row(horizontalArrangement = gap, verticalAlignment = Alignment.CenterVertically) {
            LiquidBadge(); LiquidBadge(3); LiquidBadge(120); LiquidBadge(text = done, tint = accent)
        }
        Sample.Chip -> FlowRow(horizontalArrangement = gap, verticalArrangement = gap) {
            labels.forEachIndexed { i, label -> LiquidChip(i == index, { index = i }, modifier = Modifier.blockPredictiveBack()) { Text(label) } }
        }
        Sample.TipView -> {
            if (visible) LiquidButton(close, modifier = Modifier.blockPredictiveBack(), style = LiquidButtonStyle.Plain) { Text(open) }
            LiquidTipView(
                l("快速切换 App", "Switch Apps Quickly", "アプリを切り替える", "앱 전환하기"),
                l("沿屏幕底部边缘左右轻扫，可在打开的 App 之间切换。", "Swipe left or right along the bottom edge to switch between open apps.",
                    "画面の下端を左右にスワイプしてアプリを切り替えます。", "화면 하단 가장자리를 좌우로 쓸어넘겨 앱을 전환하세요."),
                modifier = Modifier.blockPredictiveBack(),
                visible = !visible,
                onDismiss = show
            )
        }
        Sample.Toast -> {
            LiquidButton(show, modifier = Modifier.blockPredictiveBack(), style = LiquidButtonStyle.Plain) { Text(open) }
            LiquidToast(visible, l("已添加到阅读列表", "Added to Reading List", "リーディングリストに追加しました", "읽기 목록에 추가됨"), onDismiss = close)
        }
        Sample.Menu -> LiquidMenu(visible, onExpandedChange = { visible = it },
            modifier = Modifier.blockPredictiveBack(),
            items = labels.mapIndexed { i, label -> LiquidMenuItem(label, selected = i == index) { index = i } }) { Text(labels[index]) }
        Sample.ContextMenu -> LiquidContextMenu(labels.mapIndexed { i, label -> LiquidContextMenuAction(label) { index = i } }, modifier = Modifier.blockPredictiveBack()) {
            Text(labels[index] + " · " + l("长按或右键", "Hold or right-click", "長押しまたは右クリック", "길게 누르거나 우클릭"))
        }
        Sample.Popover -> {
            val surface = useSurface()
            val scope = rememberCoroutineScope()
            val scheme = LocalLiquidColorScheme.current
            val accessibility = LocalLiquidAccessibility.current
            val glassAnchor = rememberLiquidPopoverAnchor()
            val primaryAnchor = rememberLiquidPopoverAnchor()
            val viewOptions = listOf(l("图标", "Icons", "アイコン", "아이콘"), l("列表", "List", "リスト", "목록")).mapIndexed { i, label ->
                LiquidMenuItem(label, selected = i == index,
                    sectionHeader = if (i == 0) l("显示选项", "View Options", "表示オプション", "보기 옵션") else null) { index = i }
            }
            val subMenuItems = listOf(
                LiquidMenuItem(l("复制", "Duplicate", "複製", "복제"), sectionHeader = l("二级菜单", "Submenu", "サブメニュー", "하위 메뉴")),
                LiquidMenuItem(l("导出 PDF", "Export PDF", "PDF を書き出す", "PDF 내보내기")),
                LiquidMenuItem(l("删除", "Delete", "削除", "삭제"), destructive = true)
            )
            fun openPopover(anchor: LiquidPopoverAnchorState, triggerColor: Color) {
                scope.launch {
                    surface.showLiquidPopover<Unit>(
                        anchor = anchor,
                        triggerSurfaceColor = triggerColor,
                        minWidth = 224.dp,
                        maxWidth = 224.dp,
                        cornerRadius = 24.dp,
                        contentPadding = PaddingValues(0.dp),
                        colorScheme = scheme,
                        accessibility = accessibility,
                        backdrop = backdrop
                    ) { dismiss ->
                        val subAnchor = rememberLiquidPopoverAnchor()
                        val innerScope = rememberCoroutineScope()
                        LiquidMenuContent(items = viewOptions, onDismissRequest = { dismiss(Unit) })
                        Box(Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, bottom = 10.dp)) {
                            LiquidButton(
                                onClick = {
                                    innerScope.launch {
                                        surface.showLiquidPopover<Unit>(
                                            anchor = subAnchor,
                                            triggerSurfaceColor = accent,
                                            minWidth = 212.dp,
                                            maxWidth = 212.dp,
                                            cornerRadius = 24.dp,
                                            contentPadding = PaddingValues(0.dp),
                                            colorScheme = scheme,
                                            accessibility = accessibility,
                                            backdrop = backdrop
                                        ) { dismissSub ->
                                            LiquidMenuContent(
                                                items = subMenuItems,
                                                onDismissRequest = {
                                                    dismissSub(Unit)
                                                    dismiss(Unit)
                                                }
                                            )
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().liquidPopoverAnchor(subAnchor),
                                style = LiquidButtonStyle.GlassProminent,
                                size = LiquidButtonSize.Small,
                                tint = accent
                            ) {
                                Text(l("更多操作", "More Actions", "その他の操作", "추가 작업"))
                            }
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = gap) {
                LiquidButton(
                    onClick = { openPopover(glassAnchor, Color.Unspecified) },
                    modifier = Modifier.blockPredictiveBack().liquidPopoverAnchor(glassAnchor)
                ) { Text(open) }
                LiquidButton(
                    onClick = { openPopover(primaryAnchor, accent) },
                    modifier = Modifier.blockPredictiveBack().liquidPopoverAnchor(primaryAnchor),
                    style = LiquidButtonStyle.GlassProminent,
                    tint = accent
                ) { Text(open) }
            }
        }
        Sample.Inspector -> {
            LiquidButton(show, modifier = Modifier.blockPredictiveBack(), style = LiquidButtonStyle.Plain) { Text(open) }
            LiquidInspector(visible, close, Modifier.height(216.dp), title = title) { Text("Opalus") }
        }
        Sample.Sheet -> ReminderSheet(l)
        Sample.Alert -> AlertExamples(l)
        Sample.ConfirmationDialog -> DraftConfirmation(l)
        Sample.GlassSurface -> LiquidGlassSurface(Modifier.size(180.dp, 80.dp)) { Text(title) }
        Sample.MetaballContainer -> {
            val group = rememberLiquidMetaballGroupState(spacing = 32.dp)
            val space by animateDpAsState(if (visible) 4.dp else 36.dp)
            LiquidMetaballContainer(group, backdrop, Modifier.blockPredictiveBack().fillMaxWidth().height(120.dp).clickable { visible = !visible }, Alignment.Center) {
                Row(horizontalArrangement = Arrangement.spacedBy(space)) {
                    repeat(2) { i -> LiquidGlassSurface(Modifier.size(78.dp).liquidMetaball(group, key = i)) { Text("${i + 1}") } }
                }
            }
        }
        Sample.ScrollEdgeEffect -> Column(Modifier.height(220.dp).liquidScrollEdgeEffect().verticalScroll(rememberScrollState())) {
            repeat(24) { Text("$title ${it + 1}", Modifier.padding(12.dp)) }
        }
        Sample.Dialogs, Sample.Drawers -> CoreDemo(sample, l)
    }
    if (sample == Sample.Button && text.isNotEmpty()) Text(text)
    if (sample in listOf(Sample.Link, Sample.ShareLink, Sample.PasteButton) && index > 0) Text("$title × $index")
}

@Composable
private fun CoreDemo(sample: Sample, l: Language) {
    val title = sample.title(l)
    val ok = l("完成","Done","完了","완료")
    val cancel = l("取消","Cancel","キャンセル","취소")
    val open = l("打开","Open","開く","열기")
    val note = l("这是一个交互示例。","This is an interactive example.","操作できるサンプルです。","직접 조작할 수 있는 예제입니다.")
    val host = useSurface()
    val scope = rememberCoroutineScope()
    if (sample == Sample.Dialogs) {
        LiquidButton({ scope.launch { host.dialogs.alert(l("电池电量低", "Low Battery", "バッテリー残量が少なくなっています", "배터리 부족"),
            l("还剩 20% 的电量。", "20% battery remaining.", "バッテリー残量は20%です。", "배터리가 20% 남았습니다."), ok) } }, modifier = Modifier.blockPredictiveBack()) { Text(Sample.Alert.title(l)) }
        LiquidButton({ scope.launch { host.dialogs.confirm(l("删除相簿？", "Delete Album?", "アルバムを削除しますか？", "앨범을 삭제하겠습니까?"),
            l("照片和视频仍将保留在你的图库中。", "Photos and videos will remain in your library.", "写真とビデオはライブラリに残ります。", "사진과 비디오는 보관함에 남아 있습니다."),
            confirmText = l("删除", "Delete", "削除", "삭제"), cancelText = cancel) } }, modifier = Modifier.blockPredictiveBack()) { Text(Sample.ConfirmationDialog.title(l)) }
    } else LiquidButton({ scope.launch {
        host.drawers.custom<Unit> { dismiss ->
            Text(title, Modifier.padding(18.dp)); LiquidButton({ dismiss(Unit) }) { Text(ok) }
        }
    } }, modifier = Modifier.blockPredictiveBack()) { Text(open) }
}
