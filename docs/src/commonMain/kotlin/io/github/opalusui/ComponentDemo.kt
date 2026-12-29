package io.github.opalusui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import io.github.opalusui.i18n.DocsLanguage
import io.github.opalusui.i18n.pick
import io.github.opalusui.opalus.ui.liquid.*
import io.github.opalusui.opalus.ui.liquid.controls.*
import io.github.opalusui.opalus.ui.liquid.foundation.*
import io.github.opalusui.opalus.ui.material3.dialog.*
import io.github.opalusui.opalus.ui.surface.*

@Composable
internal fun ComponentDemo(id: String?, lang: DocsLanguage) {
    if (id?.endsWith("Surface") == true) {
        SurfaceApiDemo(id.removeSuffix("Surface"), lang)
        return
    }
    var count by remember { mutableIntStateOf(0) }
    var open by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("") }
    val options = (1..3).map { lang.pick("Option $it", "选项 $it", "項目 $it", "항목 $it") }
    val selected = options[count % options.size]
    val next = { count += 1 }
    val close = { open = false }
    val choose: (Int) -> Unit = { count = it; close() }
    val action = lang.pick("Pressed $count times", "点击了 $count 次", "$count 回押しました", "$count 회 클릭")
    val button: @Composable () -> Unit = { LiquidButton(onClick = next) { Text(action) } }
    val trigger: @Composable () -> Unit = { LiquidButton(onClick = { open = true }) { Text(selected) } }
    val toggle: @Composable () -> Unit = { LiquidToggle(open, { open = it }) }
    val menus = options.mapIndexed { i, name -> LiquidMenuItem(name, onClick = { choose(i) }) }
    val actions = options.mapIndexed { i, name -> LiquidAlertAction(name, onClick = { choose(i) }) }
    val sidebar = options.map { LiquidSidebarItem(it, it) }
    var progress by remember { mutableFloatStateOf(0.45f) }
    val adjust: @Composable () -> Unit = { LiquidSlider(progress, { progress = it }, Modifier.width(240.dp)) }
    when (id) {
        "DialogAction" -> DialogAction(onClick = next) { Text(action) }
        "DialogHeader" -> Box(Modifier.clickable(onClick = next)) { DialogHeader(title = selected) }
        "DialogContent" -> DialogContent(header = { DialogHeader(title = selected) }, actions = listOf({ DialogAction(onClick = next) { Text(action) } })) { Text("Opalus UI Compose") }
        "LiquidBadge" -> { LiquidBadge(count = count + 1); button() }
        "LiquidChip" -> LiquidChip(open, { open = !open }) { Text(selected) }
        "LiquidIconButton" -> { LiquidIconButton(onClick = next) { LiquidGlyphSettings() }; Text(action) }
        "LiquidGlyphInbox" -> LiquidIconButton(onClick = next) { LiquidGlyphInbox() }
        "LiquidGlyphInfo" -> LiquidIconButton(onClick = next) { LiquidGlyphInfo() }
        "LiquidGlyphSettings" -> LiquidIconButton(onClick = next) { LiquidGlyphSettings() }
        "LiquidControlGroup" -> LiquidControlGroup {
            options.forEachIndexed { i, name -> Item(onClick = { choose(i) }) { Text(name) } }
        }
        "LiquidColorPicker" -> {
            var color by remember { mutableStateOf(Color.Blue) }
            Box(Modifier.size(32.dp).background(color))
            LiquidColorPicker(color, { color = it })
        }
        "LiquidColorPickerContent" -> {
            var color by remember { mutableStateOf(Color(0xFF0088FF)) }
            LiquidColorPickerContent(color, { color = it }, Modifier.width(268.dp))
        }
        "LiquidDatePicker" -> {
            var date by remember { mutableStateOf(LiquidLocalDate(2026, 6, 15)) }
            LiquidDatePicker(date, { date = it })
        }
        "LiquidDatePickerContent" -> {
            var date by remember { mutableStateOf(LiquidLocalDate(2026, 6, 15)) }
            LiquidDatePickerContent(date, { date = it }, Modifier.width(296.dp))
        }
        "LiquidPicker" -> LiquidPicker(options, count, { i, _ -> choose(i) })
        "LiquidWheelPickerContent" -> LiquidWheelPickerContent(
            options,
            count % options.size,
            { i, _ -> count = i },
            modifier = Modifier.width(220.dp)
        )
        "LiquidSegmentedControl" -> LiquidSegmentedControl(options, count, onSelectedIndexChange = choose)
        "LiquidPageControl" -> { Text(selected); LiquidPageControl(3, count, choose) }
        "LiquidProgressView" -> { LiquidProgressView(progress); adjust() }
        "LiquidGauge" -> { LiquidGauge(progress); adjust() }
        "LiquidPullToRefreshIndicator" -> { LiquidPullToRefreshIndicator(progress, progress >= .99f); adjust() }
        "LiquidSearchBar" -> LiquidSearchBar(text, { text = it })
        "LiquidTextField" -> LiquidTextField(text, { text = it }, placeholder = selected)
        "LiquidSecureField" -> LiquidSecureField(text, { text = it })
        "LiquidTextEditor" -> LiquidTextEditor(text, { text = it }, placeholder = selected)
        "LiquidTabSearchOrb" -> LiquidTabSearchOrb(open, { open = it }, text, { text = it })
        "LiquidTabBarBottomAccessory" -> LiquidTabBarBottomAccessory(selected, onClick = next)
        "LiquidTabBar", "LiquidTabItem" -> LiquidTabBar(
            items = options.map { name -> LiquidTabBarItem(inactive = { LiquidTabItem(icon = { LiquidGlyphInbox() }, label = { Text(name) }) }) },
            selectedTabIndex = { count }, onTabSelected = choose
        )
        "LiquidNavigationBar" -> LiquidNavigationBar(selected, trailing = { LiquidIconButton(onClick = next) { LiquidGlyphSettings() } })
        "LiquidFloatingToolbar" -> { LiquidFloatingToolbar(options.mapIndexed { i, name -> LiquidToolbarItem(name, name, onClick = { choose(i) }) }); Text(selected) }
        "LiquidSidebar" -> LiquidSidebar(sidebar, selected, { count = sidebar.indexOf(it) })
        "LiquidNavigationSplitView" -> LiquidNavigationSplitView(sidebar, selected, { count = sidebar.indexOf(it) }) { flip, _ -> LiquidButton(onClick = flip) { Text(selected) } }
        "LiquidList" -> LiquidList(options.mapIndexed { i, name -> LiquidListRow(name, selected = i == count, onClick = { choose(i) }) })
        "LiquidGroupBox" -> LiquidGroupBox(title = selected) { toggle() }
        "LiquidLabeledContent" -> LiquidLabeledContent(selected, trailing = toggle)
        "LiquidDisclosureGroup" -> LiquidDisclosureGroup(selected, open, { open = it }) { button() }
        "LiquidTable" -> LiquidTable(options, listOf(LiquidTableColumn("Opalus") { name -> Text(name) }, LiquidTableColumn("#") { name -> Text((options.indexOf(name)+1).toString()) }))
        "LiquidSwipeActionsRow" -> LiquidSwipeActionsRow(trailingActions = listOf(LiquidSwipeAction("+1", Color.Blue, onClick = next))) { Text(action, Modifier.fillMaxWidth().padding(24.dp)) }
        "LiquidLink" -> LiquidLink(action, onOpen = next)
        "LiquidEditButton" -> LiquidEditButton(open, { open = it })
        "LiquidPasteButton" -> { LiquidPasteButton(onPaste = next); Text(action) }
        "LiquidShareLink" -> { LiquidShareLink(onShare = next); Text(action) }
        "LiquidMenu" -> LiquidMenu(open, { open = it }, menus, trigger = { Text(selected) })
        "LiquidMenuContent" -> { Text(selected); LiquidMenuContent(menus, onDismissRequest = close) }
        "LiquidPopover" -> {
            LiquidPopover(
                expanded = open,
                onDismissRequest = close,
                edge = LiquidPopoverEdge.Bottom,
                morphFromTrigger = false,
                horizontalAlignment = Alignment.CenterHorizontally,
                minWidth = 224.dp,
                maxWidth = 224.dp,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(0.dp),
                trigger = trigger
            ) {
                LiquidMenuContent(items = menus, interactive = open, onDismissRequest = close)
            }
            Spacer(Modifier.height(120.dp))
        }
        "LiquidPopoverMorph" -> {
            val host = useSurface()
            val scope = rememberCoroutineScope()
            val anchor = rememberLiquidPopoverAnchor()
            val scheme = LocalLiquidColorScheme.current
            val accessibility = LocalLiquidAccessibility.current
            val backdrop = LocalLiquidBackdrop.current
            LiquidButton(
                onClick = {
                    scope.launch {
                        host.showLiquidPopover<Unit>(
                            anchor = anchor,
                            edge = LiquidPopoverEdge.Bottom,
                            morphFromTrigger = true,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            popupOffset = DpOffset(0.dp, 52.dp),
                            minWidth = 224.dp,
                            maxWidth = 224.dp,
                            cornerRadius = 24.dp,
                            contentPadding = PaddingValues(0.dp),
                            colorScheme = scheme,
                            accessibility = accessibility,
                            backdrop = backdrop,
                            triggerSurfaceColor = Color.Transparent
                        ) { dismiss ->
                            LiquidMenuContent(
                                items = options.mapIndexed { i, name ->
                                    LiquidMenuItem(name, selected = i == count % options.size) { count = i }
                                },
                                onDismissRequest = { dismiss(Unit) }
                            )
                        }
                    }
                },
                modifier = Modifier.liquidPopoverAnchor(anchor),
                style = LiquidButtonStyle.Plain,
                tint = scheme.accent
            ) {
                Text("$selected ▾", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(140.dp))
        }
        "LiquidPopoverSurfaceMorph" -> {
            val host = useSurface()
            val scope = rememberCoroutineScope()
            val glassAnchor = rememberLiquidPopoverAnchor()
            val primaryAnchor = rememberLiquidPopoverAnchor()
            val textAnchor = rememberLiquidPopoverAnchor()
            val scheme = LocalLiquidColorScheme.current
            val accessibility = LocalLiquidAccessibility.current
            val backdrop = LocalLiquidBackdrop.current
            fun launchMorph(targetAnchor: LiquidPopoverAnchorState, surfaceColor: Color) {
                scope.launch {
                    host.showLiquidPopover<Unit>(
                        anchor = targetAnchor,
                        edge = LiquidPopoverEdge.Bottom,
                        morphFromTrigger = true,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        popupOffset = DpOffset(0.dp, 52.dp),
                        minWidth = 224.dp,
                        maxWidth = 224.dp,
                        cornerRadius = 24.dp,
                        contentPadding = PaddingValues(0.dp),
                        colorScheme = scheme,
                        accessibility = accessibility,
                        backdrop = backdrop,
                        triggerSurfaceColor = surfaceColor
                    ) { dismiss ->
                        LiquidMenuContent(
                            items = options.mapIndexed { i, name ->
                                LiquidMenuItem(name, selected = i == count % options.size) { count = i }
                            },
                            onDismissRequest = { dismiss(Unit) }
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxSize().padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    LiquidButton(
                        onClick = { launchMorph(glassAnchor, Color.Unspecified) },
                        modifier = Modifier.liquidPopoverAnchor(glassAnchor)
                    ) { Text(selected) }
                    LiquidButton(
                        onClick = { launchMorph(primaryAnchor, scheme.accent) },
                        modifier = Modifier.liquidPopoverAnchor(primaryAnchor),
                        style = LiquidButtonStyle.GlassProminent,
                        tint = scheme.accent
                    ) { Text(selected) }
                }
                LiquidButton(
                    onClick = { launchMorph(textAnchor, Color.Transparent) },
                    modifier = Modifier.liquidPopoverAnchor(textAnchor),
                    style = LiquidButtonStyle.Plain,
                    tint = scheme.accent
                ) {
                    Text("$selected ▾", fontWeight = FontWeight.SemiBold)
                }
            }
        }
        "LiquidContextMenu" -> LiquidContextMenu(options.mapIndexed { i, name -> LiquidContextMenuAction(name, onClick = { choose(i) }) }) { Text(selected, Modifier.padding(28.dp)) }
        "LiquidAlert" -> { trigger(); LiquidAlert(open, close, "LiquidAlert", actions = actions.take(2)) }
        "LiquidConfirmationDialog" -> { trigger(); LiquidConfirmationDialog(open, close, "LiquidConfirmationDialog", actions) }
        "LiquidInspector" -> { trigger(); LiquidInspector(open, close) { button() } }
        "LiquidToast" -> { trigger(); LiquidToast(open, selected, onDismiss = close) }
        "LiquidTipView" -> LiquidTipView(selected, action, actionTitle = "+1", onAction = next)
        "LiquidContentUnavailableView" -> LiquidContentUnavailableView(selected, description = action, actionTitle = "+1", onAction = next)
        "LiquidGlassSurface" -> LiquidGlassSurface { Text(action, Modifier.clickable(onClick = next).padding(24.dp)) }
        "LiquidGlassPrewarm" -> { LiquidGlassPrewarm(); button() }
        "LiquidMetaballContainer" -> {
            val state = rememberLiquidMetaballGroupState()
            LiquidMetaballContainer(state, modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                for (side in listOf(-1, 1)) Box(Modifier.offset(x = (side * progress * 80).dp).size(64.dp).liquidMetaball(state, key = side))
            }
            adjust()
        }
        "SurfaceHost" -> SurfaceHost { DemoContent("sheet", lang) }
        "ProvideLiquidRenderQuality" -> ProvideLiquidRenderQuality(LiquidTheme.renderQuality) { toggle() }
        "ProvideLiquidBackdrop", "LiquidBackdropBox" -> LiquidBackdropBox(
            background = { Box(Modifier.matchParentSize().background(if (open) Color.Blue.copy(.35f) else Color.White.copy(.3f))) }
        ) { backdrop -> ProvideLiquidBackdrop(backdrop) { Box(Modifier.padding(36.dp)) { toggle() } } }
        else -> error("Unknown demo: $id")
    }
}

@Composable
private fun SurfaceApiDemo(id: String, lang: DocsLanguage) {
    val host = useSurface()
    val scope = rememberCoroutineScope()
    val anchor = rememberLiquidPopoverAnchor()
    val scheme = LocalLiquidColorScheme.current
    val accessibility = LocalLiquidAccessibility.current
    val backdrop = LocalLiquidBackdrop.current
    var status by remember { mutableStateOf(lang.pick("Open with Surface API", "使用 Surface API 打开", "Surface API で開く", "Surface API로 열기")) }
    var pickedColor by remember { mutableStateOf(Color(0xFF0088FF)) }
    var pickedDate by remember { mutableStateOf(LiquidLocalDate(2026, 6, 15)) }
    var pickedIndex by remember { mutableIntStateOf(0) }
    val doneTitle = lang.pick("Done", "完成", "完了", "완료")
    val options = (1..3).map { lang.pick("Option $it", "选项 $it", "項目 $it", "항목 $it") }
    val actions = options.map { name -> LiquidAlertAction(name, onClick = { status = name }) }
    val open: () -> Unit = {
        scope.launch {
            when (id) {
                "LiquidAlert" -> host.showLiquidAlert(
                    title = "LiquidAlert", message = status, actions = actions.take(2)
                )
                "LiquidConfirmationDialog" -> host.showLiquidConfirmationDialog(
                    title = "LiquidConfirmationDialog", message = status, actions = actions,
                    cancelTitle = lang.pick("Cancel", "取消", "キャンセル", "취소")
                )
                "LiquidSheet" -> host.showLiquidSheet(title = "LiquidSheet") { dismiss ->
                    LiquidList(options.map { name -> LiquidListRow(name, onClick = { status = name; dismiss() }) })
                }
                "LiquidPopover", "LiquidMenu" -> host.showLiquidPopover<Unit>(
                    anchor = anchor,
                    edge = LiquidPopoverEdge.Bottom,
                    morphFromTrigger = false,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    minWidth = 224.dp,
                    maxWidth = 224.dp,
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(0.dp),
                    colorScheme = scheme,
                    accessibility = accessibility,
                    backdrop = backdrop
                ) { dismiss ->
                    LiquidMenuContent(
                        items = options.map { name ->
                            LiquidMenuItem(name, selected = status == name) { status = name }
                        },
                        onDismissRequest = { dismiss(Unit) }
                    )
                }
                "LiquidColorPicker" -> {
                    host.showLiquidColorPicker(
                        initialColor = pickedColor,
                        anchor = anchor,
                        edge = LiquidPopoverEdge.Bottom,
                        morphFromTrigger = false,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        confirmTitle = doneTitle,
                        onColorChange = { pickedColor = it },
                        colorScheme = scheme,
                        accessibility = accessibility,
                        backdrop = backdrop
                    )?.let {
                        pickedColor = it
                        status = it.toHexLabel()
                    }
                }
                "LiquidDatePicker" -> {
                    host.showLiquidDatePicker(
                        initialDate = pickedDate,
                        anchor = anchor,
                        edge = LiquidPopoverEdge.Bottom,
                        morphFromTrigger = false,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        confirmTitle = doneTitle,
                        onDateChange = { pickedDate = it },
                        colorScheme = scheme,
                        accessibility = accessibility,
                        backdrop = backdrop
                    )?.let {
                        pickedDate = it
                        status = it.formatShort()
                    }
                }
                "LiquidPicker" -> {
                    host.showLiquidPicker(
                        items = options,
                        selectedIndex = pickedIndex,
                        anchor = anchor,
                        edge = LiquidPopoverEdge.Bottom,
                        morphFromTrigger = false,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        style = LiquidPickerStyle.Wheel,
                        confirmTitle = doneTitle,
                        colorScheme = scheme,
                        accessibility = accessibility,
                        backdrop = backdrop
                    )?.let {
                        pickedIndex = it
                        status = options[it]
                    }
                }
            }
        }
    }
    val anchoredBelow = id in setOf("LiquidPopover", "LiquidMenu", "LiquidPicker", "LiquidDatePicker", "LiquidColorPicker")
    val caption = lang.pick("Presented through SurfaceController", "通过 SurfaceController 呈现", "SurfaceController 経由で表示", "SurfaceController로 표시")
    if (anchoredBelow) {
        Column(
            modifier = Modifier.fillMaxSize().padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(caption)
            LiquidButton(onClick = open, modifier = Modifier.liquidPopoverAnchor(anchor)) {
                if (id == "LiquidColorPicker") {
                    Box(Modifier.size(14.dp).clip(CircleShape).background(pickedColor))
                }
                Text(status)
            }
        }
    } else {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LiquidButton(onClick = open) { Text(status) }
            Text(caption)
        }
    }
}

private fun Color.toHexLabel(): String {
    fun byteHex(v: Float) = (v.coerceIn(0f, 1f) * 255f).roundToInt().toString(16).uppercase().padStart(2, '0')
    return "#${byteHex(red)}${byteHex(green)}${byteHex(blue)}"
}
