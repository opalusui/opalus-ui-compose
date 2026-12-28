package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.opalusui.opalus.ui.liquid.controls.LiquidBadge
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonRole
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonSize
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidColorPicker
import io.github.opalusui.opalus.ui.liquid.controls.LiquidContentUnavailableView
import io.github.opalusui.opalus.ui.liquid.controls.LiquidContextMenu
import io.github.opalusui.opalus.ui.liquid.controls.LiquidContextMenuAction
import io.github.opalusui.opalus.ui.liquid.controls.LiquidDatePicker
import io.github.opalusui.opalus.ui.liquid.controls.LiquidDatePickerComponents
import io.github.opalusui.opalus.ui.liquid.controls.LiquidDatePickerStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidEditButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidGroupBox
import io.github.opalusui.opalus.ui.liquid.controls.LiquidIconButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidInspector
import io.github.opalusui.opalus.ui.liquid.controls.LiquidLabeledContent
import io.github.opalusui.opalus.ui.liquid.controls.LiquidLink
import io.github.opalusui.opalus.ui.liquid.controls.LiquidLocalDate
import io.github.opalusui.opalus.ui.liquid.controls.LiquidLocalTime
import io.github.opalusui.opalus.ui.liquid.controls.LiquidMenu
import io.github.opalusui.opalus.ui.liquid.controls.LiquidMenuContent
import io.github.opalusui.opalus.ui.liquid.controls.LiquidMenuItem
import io.github.opalusui.opalus.ui.liquid.controls.LiquidNavigationSplitView
import io.github.opalusui.opalus.ui.liquid.controls.LiquidPageControl
import io.github.opalusui.opalus.ui.liquid.controls.LiquidPasteButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidPicker
import io.github.opalusui.opalus.ui.liquid.controls.LiquidPickerStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidPopover
import io.github.opalusui.opalus.ui.liquid.controls.LiquidPopoverEdge
import io.github.opalusui.opalus.ui.liquid.controls.LiquidPullToRefreshIndicator
import io.github.opalusui.opalus.ui.liquid.controls.LiquidShareLink
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSidebar
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSidebarItem
import io.github.opalusui.opalus.ui.liquid.controls.LiquidGlyphInbox
import io.github.opalusui.opalus.ui.liquid.controls.LiquidGlyphSettings
import io.github.opalusui.opalus.ui.liquid.controls.LiquidGlyphInfo
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSlider
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSwipeAction
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSwipeActionsRow
import io.github.opalusui.opalus.ui.liquid.controls.LiquidTabBarBottomAccessory
import io.github.opalusui.opalus.ui.liquid.controls.LiquidTabSearchOrb
import io.github.opalusui.opalus.ui.liquid.controls.LiquidTable
import io.github.opalusui.opalus.ui.liquid.controls.LiquidTableColumn
import io.github.opalusui.opalus.ui.liquid.controls.LiquidTextEditor
import io.github.opalusui.opalus.ui.liquid.controls.LiquidTipView
import io.github.opalusui.opalus.ui.liquid.controls.LiquidToast
import io.github.opalusui.opalus.ui.liquid.controls.LiquidToastTone
import io.github.opalusui.opalus.ui.liquid.controls.LiquidToggle
import io.github.opalusui.opalus.ui.liquid.controls.liquidPopoverAnchor
import io.github.opalusui.opalus.ui.liquid.controls.rememberLiquidPopoverAnchor
import io.github.opalusui.opalus.ui.liquid.controls.showLiquidPopover
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidColorScheme
import io.github.opalusui.opalus.ui.surface.useSurface
import kotlinx.coroutines.launch

@Composable
private fun TextPopoverMenus(env: StoryEnvironment, items: List<LiquidMenuItem>) {
    var expanded by remember { mutableStateOf(false) }
    val controller = useSurface()
    val anchor = rememberLiquidPopoverAnchor()
    val scope = rememberCoroutineScope()
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val tint = if (env.isDark) scheme.onGlass else lerp(env.accent, scheme.onGlass, 0.35f)

    LiquidMenu(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        items = items,
        triggerStyle = LiquidButtonStyle.Plain,
        tint = tint,
        surfaceStyle = env.surfaceStyle,
        backdrop = env.backdrop
    ) { Text("Text Popover ▾", fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }

    LiquidButton(
        style = LiquidButtonStyle.Plain,
        tint = tint,
        modifier = Modifier.liquidPopoverAnchor(anchor),
        backdrop = env.backdrop,
        onClick = {
            scope.launch {
                controller.showLiquidPopover<Unit>(
                    anchor = anchor,
                    triggerSurfaceColor = Color.Transparent,
                    minWidth = 240.dp,
                    maxWidth = 240.dp,
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(0.dp),
                    isDark = env.isDark,
                    colorScheme = scheme,
                    accessibility = accessibility,
                    surfaceStyle = env.surfaceStyle,
                    backdrop = env.backdrop
                ) { dismiss ->
                    LiquidMenuContent(items) { dismiss(Unit) }
                }
            }
        }
    ) { Text("Text via Surface ▾", fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun PopoverDemoPair(
    env: StoryEnvironment,
    notifyEnabled: Boolean,
    onNotifyChange: (Boolean) -> Unit,
    onStatus: (String) -> Unit
) {
    var popoverOpen by remember { mutableStateOf(false) }
    val surfaceController = useSurface()
    val surfacePopoverAnchor = rememberLiquidPopoverAnchor()
    val scope = rememberCoroutineScope()
    val currentColorScheme = LocalLiquidColorScheme.current
    val currentAccessibility = LocalLiquidAccessibility.current

    LiquidPopover(
        expanded = popoverOpen,
        onDismissRequest = { popoverOpen = false },
        morphFromTrigger = true,
        backdrop = env.backdrop,
        surfaceStyle = env.surfaceStyle,
        triggerSurfaceColor = env.accent,
        trigger = {
            LiquidButton(
                style = LiquidButtonStyle.GlassProminent,
                backdrop = env.backdrop,
                onClick = { popoverOpen = !popoverOpen }
            ) { Text("Open Popover", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
        }
    ) {
        Text("Popover Settings", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        LiquidLabeledContent(label = "Notifications", trailing = {
            LiquidToggle(checked = notifyEnabled, onCheckedChange = onNotifyChange)
        })
        var nestedPopoverOpen by remember { mutableStateOf(false) }
        LiquidPopover(
            expanded = nestedPopoverOpen,
            onDismissRequest = { nestedPopoverOpen = false },
            edge = LiquidPopoverEdge.Bottom,
            morphFromTrigger = true,
            autoFlip = false,
            popupOffset = DpOffset(18.dp, -36.dp),
            backdrop = env.backdrop,
            surfaceStyle = env.surfaceStyle,
            minWidth = 200.dp,
            maxWidth = 232.dp,
            trigger = {
                LiquidButton(
                    onClick = { nestedPopoverOpen = !nestedPopoverOpen },
                    style = LiquidButtonStyle.Glass,
                    size = LiquidButtonSize.Small,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Nested Popover ›", fontSize = 13.sp, fontWeight = FontWeight.Medium) }
            }
        ) {
            Text("Stacked Layer", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("Overlaps directly on top of the parent popover with custom popupOffset.", fontSize = 12.sp)
            LiquidButton(
                onClick = { nestedPopoverOpen = false },
                style = LiquidButtonStyle.GlassProminent,
                size = LiquidButtonSize.Small,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Close Layer", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
        }
        LiquidButton(
            onClick = { popoverOpen = false; onStatus("Popover saved") },
            style = LiquidButtonStyle.GlassProminent,
            size = LiquidButtonSize.Small,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Done", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
    }

    LiquidButton(
        style = LiquidButtonStyle.GlassProminent,
        backdrop = env.backdrop,
        modifier = Modifier.liquidPopoverAnchor(surfacePopoverAnchor),
        onClick = {
            scope.launch {
                val result = surfaceController.showLiquidPopover<String>(
                    anchor = surfacePopoverAnchor,
                    morphFromTrigger = true,
                    isDark = env.isDark,
                    colorScheme = currentColorScheme,
                    accessibility = currentAccessibility,
                    surfaceStyle = env.surfaceStyle,
                    triggerSurfaceColor = env.accent,
                    backdrop = env.backdrop
                ) { dismiss ->
                    Text("SurfaceHost Popover", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("In-window overlay with full morph & async return value.", fontSize = 12.sp)
                    val nestedSurfaceAnchor = rememberLiquidPopoverAnchor()
                    LiquidButton(
                        onClick = {
                            scope.launch {
                                val nested = surfaceController.showLiquidPopover<String>(
                                    anchor = nestedSurfaceAnchor,
                                    edge = LiquidPopoverEdge.Bottom,
                                    morphFromTrigger = true,
                                    autoFlip = false,
                                    popupOffset = DpOffset(18.dp, -36.dp),
                                    isDark = env.isDark,
                                    colorScheme = currentColorScheme,
                                    accessibility = currentAccessibility,
                                    surfaceStyle = env.surfaceStyle,
                                    backdrop = env.backdrop,
                                    minWidth = 200.dp,
                                    maxWidth = 236.dp
                                ) { dismissNested ->
                                    Text("Nested Surface Layer", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("Anchored directly on top of the parent popover.", fontSize = 12.sp)
                                    LiquidButton(
                                        onClick = { dismissNested("nested-ok") },
                                        style = LiquidButtonStyle.GlassProminent,
                                        size = LiquidButtonSize.Small,
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("Close Top", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                                }
                                if (nested != null) onStatus("Nested Surface = $nested")
                            }
                        },
                        style = LiquidButtonStyle.Glass,
                        size = LiquidButtonSize.Small,
                        modifier = Modifier.fillMaxWidth().liquidPopoverAnchor(nestedSurfaceAnchor)
                    ) { Text("Stack Another ›", fontSize = 12.sp, fontWeight = FontWeight.Medium) }
                    LiquidButton(
                        onClick = { dismiss("confirmed") },
                        style = LiquidButtonStyle.GlassProminent,
                        size = LiquidButtonSize.Small,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Confirm & Return", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                }
                onStatus("Surface Popover result = ${result ?: "dismissed"}")
            }
        }
    ) { Text("Popover via Surface", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
}

private data class SampleRelease(val name: String, val version: String, val status: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidPickersAndEditorSample(part: StoryPart? = null, shell: SampleShell) {
    var status by remember { mutableStateOf("Try Popover, ContextMenu (long-press / right-click), Pickers & Editor") }
    var notifyEnabled by remember { mutableStateOf(true) }
    val resolutions = remember { listOf("1080p", "2K", "4K", "8K") }
    var menuIdx by remember { mutableIntStateOf(2) }
    var wheelIdx by remember { mutableIntStateOf(1) }
    var editorText by remember { mutableStateOf("SwiftUI iOS 26/27 Liquid Glass multi-line TextEditor...") }
    var date by remember { mutableStateOf(LiquidLocalDate(2026, 12, 26)) }
    var time by remember { mutableStateOf(LiquidLocalTime(9, 41)) }
    var alarmTime by remember { mutableStateOf(LiquidLocalTime(7, 30)) }
    var pickedColor by remember { mutableStateOf(Color(0xFF0A84FF)) }
    shell(status) { env ->
        if (part == null || part == StoryPart.Menus) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                PopoverDemoPair(
                    env = env,
                    notifyEnabled = notifyEnabled,
                    onNotifyChange = { notifyEnabled = it },
                    onStatus = { status = it }
                )
                TextPopoverMenus(
                    env = env,
                    items = listOf(
                        LiquidMenuItem("Notifications", selected = notifyEnabled) {
                            notifyEnabled = !notifyEnabled
                            status = if (notifyEnabled) "Notifications on" else "Notifications off"
                        },
                        LiquidMenuItem(
                            "Resolution",
                            trailingLabel = resolutions[menuIdx],
                            subItems = resolutions.mapIndexed { index, resolution ->
                                LiquidMenuItem(resolution, selected = index == menuIdx) {
                                    menuIdx = index
                                    status = "Resolution: $resolution"
                                }
                            }
                        ),
                        LiquidMenuItem("Reset Settings", destructive = true) {
                            notifyEnabled = true
                            menuIdx = 2
                            status = "Notifications on · Resolution: ${resolutions[menuIdx]}"
                        }
                    )
                )

                LiquidContextMenu(
                    header = "Card Actions",
                    actions = listOf(
                        LiquidContextMenuAction("Pin Item", leadingIcon = {
                            Text("●", fontSize = 12.sp)
                        }) { status = "Context action: Pin" },
                        LiquidContextMenuAction("Info", leadingIcon = {
                            Text("i", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }) { status = "Context action: Info" },
                        LiquidContextMenuAction("Delete", role = LiquidButtonRole.Destructive, leadingIcon = {
                            Text("×", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }) { status = "Context action: Delete" }
                    ),
                    backdrop = env.backdrop,
                    surfaceStyle = env.surfaceStyle
                ) {
                    LiquidGroupBox(title = "Right-click / Long-press me", backdrop = env.backdrop, surfaceStyle = env.surfaceStyle) {
                        Text("Opens LiquidContextMenu with lift animation.", fontSize = 12.sp)
                    }
                }
            }
        }

        if (part == null || part == StoryPart.Pickers) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                LiquidPicker(
                    items = resolutions,
                    selectedIndex = menuIdx,
                    onSelectedIndexChange = { idx, v -> menuIdx = idx; status = "Menu Picker = $v" },
                    label = "Resolution",
                    style = LiquidPickerStyle.Menu,
                    backdrop = env.backdrop,
                    surfaceStyle = env.surfaceStyle
                )

                LiquidDatePicker(
                    date = date,
                    onDateChange = { date = it; status = "Date = ${it.formatShort()}" },
                    time = time,
                    onTimeChange = { time = it; status = "Time = ${it.format24h()}" },
                    label = "Schedule",
                    style = LiquidDatePickerStyle.Compact,
                    components = LiquidDatePickerComponents.DateAndTime,
                    backdrop = env.backdrop,
                    surfaceStyle = env.surfaceStyle
                )

                LiquidColorPicker(
                    selectedColor = pickedColor,
                    onColorChange = { pickedColor = it; status = "Color updated" },
                    label = "Accent",
                    backdrop = env.backdrop,
                    surfaceStyle = env.surfaceStyle
                )
            }
        }

        if (part == null || part == StoryPart.Editor || part == StoryPart.Pickers) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (part != StoryPart.Editor) {
                    LiquidPicker(
                        items = resolutions,
                        selectedIndex = wheelIdx,
                        onSelectedIndexChange = { idx, v -> wheelIdx = idx; status = "Wheel Picker = $v" },
                        style = LiquidPickerStyle.Wheel,
                        backdrop = env.backdrop,
                        surfaceStyle = env.surfaceStyle,
                        modifier = Modifier.width(156.dp)
                    )
                }
                if (part != StoryPart.Pickers) {
                    LiquidTextEditor(
                        value = editorText,
                        onValueChange = { editorText = it },
                        label = "Notes (LiquidTextEditor)",
                        placeholder = "Write something...",
                        characterLimit = 180,
                        backdrop = env.backdrop,
                        surfaceStyle = env.surfaceStyle,
                        modifier = Modifier.widthIn(min = 220.dp).weight(1f)
                    )
                }
            }
        }

        if (part == null || part == StoryPart.Date) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LiquidDatePicker(
                    date = date,
                    onDateChange = { date = it; status = "Calendar Date = ${it.formatShort()}" },
                    time = time,
                    onTimeChange = { time = it; status = "Calendar Time = ${it.format24h()}" },
                    style = LiquidDatePickerStyle.Graphical,
                    components = LiquidDatePickerComponents.DateAndTime,
                    backdrop = env.backdrop,
                    surfaceStyle = env.surfaceStyle,
                    modifier = Modifier.width(340.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Alarm (${alarmTime.format24h()})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (env.isDark) Color.White.copy(alpha = 0.85f) else Color(0xFF1F2937),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    LiquidDatePicker(
                        date = date,
                        onDateChange = { date = it },
                        time = alarmTime,
                        onTimeChange = { alarmTime = it; status = "Alarm: ${it.format24h()}" },
                        style = LiquidDatePickerStyle.Wheel,
                        components = LiquidDatePickerComponents.HourAndMinute,
                        backdrop = env.backdrop,
                        surfaceStyle = env.surfaceStyle,
                        modifier = Modifier.width(220.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidNavigationSuiteSample(part: StoryPart? = null, shell: SampleShell) {
    var status by remember { mutableStateOf("Explore floating Sidebar, TabBar accessories, GroupBox & PageControl") }
    var selectedSidebarId by remember { mutableStateOf("inbox") }
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var playing by remember { mutableStateOf(false) }
    var currentPage by remember { mutableIntStateOf(0) }

    val sidebarItems = remember {
        listOf(
            LiquidSidebarItem("inbox", "Inbox", section = "Mail", badge = "4", icon = {
                LiquidGlyphInbox()
            }),
            LiquidSidebarItem("prefs", "Preferences", section = "System", icon = {
                LiquidGlyphSettings()
            }),
            LiquidSidebarItem("about", "About", section = "System", icon = {
                LiquidGlyphInfo()
            })
        )
    }
    shell(status) { env ->
        if (part == null || part == StoryPart.Split || part == StoryPart.Sidebar || part == StoryPart.Detail) {
            val select: (LiquidSidebarItem) -> Unit = { selectedSidebarId = it.id; status = "Sidebar = ${it.title}" }
            val detail: @Composable () -> Unit = {
                LiquidGroupBox(
                    title = "Detail · ${sidebarItems.firstOrNull { it.id == selectedSidebarId }?.title}",
                    icon = { Text("◈", fontSize = 14.sp) },
                    backdrop = env.backdrop,
                    surfaceStyle = env.surfaceStyle
                ) {
                    LiquidLabeledContent(label = "Material", value = "Liquid Glass 26/27")
                    LiquidLabeledContent(label = "Status", trailing = { LiquidBadge(text = "ACTIVE", tint = env.accent) })
                }
            }
            when (part) {
                StoryPart.Sidebar -> LiquidSidebar(sidebarItems, selectedSidebarId, select,
                    backdrop = env.backdrop, surfaceStyle = env.surfaceStyle)
                StoryPart.Detail -> detail()
                else -> BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val compact = maxWidth < 460.dp
                    LiquidNavigationSplitView(
                        sidebarItems = sidebarItems,
                        selectedId = selectedSidebarId,
                        onSelect = select,
                        initialSidebarVisible = !compact,
                        backdrop = env.backdrop,
                        surfaceStyle = env.surfaceStyle
                    ) { _, visible -> if (!compact || !visible) detail() }
                }
            }
        }

        if (part == null || part == StoryPart.Accessory) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val orbExpandedWidth = ((maxWidth - 12.dp) * 0.52f).coerceIn(240.dp, 540.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidTabBarBottomAccessory(
                        title = "Midnight Waves",
                        subtitle = "Opalus Soundscapes",
                        leading = { Text("♪", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                        trailing = {
                            LiquidIconButton(
                                onClick = { playing = !playing; status = if (playing) "Playing" else "Paused" },
                                style = LiquidButtonStyle.Plain,
                                size = 34.dp
                            ) {
                                Text(
                                    if (playing) "❚❚" else "▶",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LocalLiquidColorScheme.current.onGlass
                                )
                            }
                            LiquidIconButton(
                                onClick = { status = "Next track" },
                                style = LiquidButtonStyle.Plain,
                                size = 34.dp
                            ) {
                                Text(
                                    "▶|",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LocalLiquidColorScheme.current.onGlass
                                )
                            }
                        },
                        backdrop = env.backdrop,
                        surfaceStyle = env.surfaceStyle,
                        modifier = Modifier.weight(1f)
                    )

                    LiquidTabSearchOrb(
                        expanded = searchExpanded,
                        onExpandedChange = { searchExpanded = it },
                        query = searchQuery,
                        onQueryChange = { searchQuery = it; status = "Search: $it" },
                        expandedWidth = orbExpandedWidth,
                        backdrop = env.backdrop,
                        surfaceStyle = env.surfaceStyle,
                        modifier = Modifier
                    )
                }
            }
        }

        if (part == null || part == StoryPart.Empty) {
            LiquidContentUnavailableView(
                title = "No Saved Items",
                description = "Your pinned Liquid Glass components will appear here.",
                icon = { Text("∅", fontSize = 24.sp, fontWeight = FontWeight.Medium) },
                actionTitle = "Browse Library",
                onAction = { status = "Browse Library clicked" },
                backdrop = env.backdrop,
                surfaceStyle = env.surfaceStyle
            )
        }

        if (part == null || part == StoryPart.Pages) {
            LiquidPageControl(
                pageCount = 5,
                currentPage = currentPage,
                onPageSelected = { currentPage = it; status = "Page ${it + 1} / 5" },
                backdrop = env.backdrop,
                surfaceStyle = env.surfaceStyle
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidDataAndFeedbackSuiteSample(part: StoryPart? = null, shell: SampleShell) {
    var status by remember { mutableStateOf("Try SwipeActions, Inspector, sortable Table, Tip, Toast & semantic buttons") }
    var inspectorOpen by remember { mutableStateOf(false) }
    var selectedRow by remember { mutableStateOf<Int?>(0) }
    var showTip by remember { mutableStateOf(true) }
    var showToast by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var pullProgress by remember { mutableFloatStateOf(0.65f) }
    var isRefreshing by remember { mutableStateOf(false) }

    val tableRows = remember {
        listOf(
            SampleRelease("opalus-ui-core", "0.3.9", "Stable"),
            SampleRelease("opalus-ui-liquid", "0.3.9", "Stable"),
            SampleRelease("backdrop", "2.0.1", "External")
        )
    }
    shell(status) { env ->
        if (part == null || part == StoryPart.Swipe) {
            LiquidSwipeActionsRow(
                leadingActions = listOf(
                    LiquidSwipeAction("Pin", env.accent) { status = "Swiped: Pin" }
                ),
                trailingActions = listOf(
                    LiquidSwipeAction("Delete", Color(0xFFFF453A)) { status = "Swiped: Delete" }
                )
            ) {
                LiquidGroupBox(backdrop = env.backdrop, surfaceStyle = env.surfaceStyle) {
                    Text("Swipe left or right on this row →", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        if (part == null || part == StoryPart.Table) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                LiquidTable(
                    rows = tableRows,
                    columns = listOf(
                        LiquidTableColumn("Module", weight = 1.6f, sortKey = { it.name }) {
                            Text(it.name, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        },
                        LiquidTableColumn("Version", weight = 0.8f, sortKey = { it.version }) {
                            Text(it.version, fontSize = 13.sp)
                        },
                        LiquidTableColumn("Status", weight = 0.9f, sortKey = { it.status }) {
                            LiquidBadge(text = it.status, tint = env.accent)
                        }
                    ),
                    selectedIndex = selectedRow,
                    onRowClick = { idx, item -> selectedRow = idx; status = "Row = ${item.name}" },
                    backdrop = env.backdrop,
                    surfaceStyle = env.surfaceStyle,
                    modifier = Modifier.weight(1f)
                )

                LiquidInspector(
                    visible = inspectorOpen,
                    onDismissRequest = { inspectorOpen = false },
                    title = "Properties",
                    backdrop = env.backdrop,
                    surfaceStyle = env.surfaceStyle
                ) {
                    LiquidLabeledContent(label = "Selected", value = selectedRow?.let { tableRows[it].name } ?: "None")
                    LiquidLabeledContent(label = "Theme", value = if (env.isDark) "Dark" else "Light")
                }
            }
        }

        if (part == null || part == StoryPart.Table || part == StoryPart.Toast || part == StoryPart.Links) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                if (part == null || part == StoryPart.Table) {
                    LiquidButton(
                        onClick = { inspectorOpen = !inspectorOpen },
                        style = LiquidButtonStyle.Glass,
                        size = LiquidButtonSize.Small,
                        backdrop = env.backdrop
                    ) { Text(if (inspectorOpen) "Hide Inspector" else "Show Inspector", fontSize = 13.sp) }
                }

                if (part == null || part == StoryPart.Toast) {
                    LiquidButton(
                        onClick = { showToast = true },
                        style = LiquidButtonStyle.GlassProminent,
                        size = LiquidButtonSize.Small,
                        backdrop = env.backdrop
                    ) { Text("Show Toast", fontSize = 13.sp) }
                }

                if (part == null || part == StoryPart.Links) {
                    LiquidLink("Docs", onOpen = { status = "Link clicked" }, backdrop = env.backdrop)
                    LiquidShareLink(onShare = { status = "Share clicked" }, backdrop = env.backdrop)
                    LiquidEditButton(isEditing = editing, onToggle = { editing = it; status = "Editing = $it" }, backdrop = env.backdrop)
                    LiquidPasteButton(onPaste = { status = "Paste clicked" }, backdrop = env.backdrop)
                }
            }
        }

        if (part == null || part == StoryPart.Tip) {
            if (showTip) {
                LiquidTipView(
                    title = "TipKit Guidance",
                    message = "Use LiquidPopover for custom forms and LiquidMenu for concise action lists.",
                    actionTitle = "Got it",
                    onAction = { showTip = false; status = "Tip acknowledged" },
                    onDismiss = { showTip = false },
                    backdrop = env.backdrop,
                    surfaceStyle = env.surfaceStyle
                )
            }
        }

        if (part == null || part == StoryPart.Toast) {
            LiquidToast(
                visible = showToast,
                title = "Synced to iCloud",
                subtitle = "All preferences updated",
                tone = LiquidToastTone.Success,
                onDismiss = { showToast = false },
                backdrop = env.backdrop,
                surfaceStyle = env.surfaceStyle
            )
        }

        if (part == null || part == StoryPart.Pull) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidPullToRefreshIndicator(
                    pullProgress = pullProgress,
                    isRefreshing = isRefreshing,
                    backdrop = env.backdrop
                )
                LiquidSlider(
                    value = pullProgress,
                    onValueChange = { pullProgress = it },
                    valueRange = 0f..1f,
                    backdrop = env.backdrop,
                    modifier = Modifier.weight(1f)
                )
                LiquidButton(
                    onClick = { isRefreshing = !isRefreshing },
                    style = LiquidButtonStyle.Tinted,
                    size = LiquidButtonSize.Small,
                    backdrop = env.backdrop
                ) { Text(if (isRefreshing) "Stop" else "Refresh", fontSize = 12.sp) }
            }
        }
    }
}
