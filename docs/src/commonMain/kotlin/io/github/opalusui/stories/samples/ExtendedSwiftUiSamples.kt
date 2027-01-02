package io.github.opalusui.stories

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.opalusui.i18n.l10n
import io.github.opalusui.opalus.ui.liquid.controls.LiquidAlert
import io.github.opalusui.opalus.ui.liquid.controls.LiquidAlertAction
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonRole
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidConfirmationDialog
import io.github.opalusui.opalus.ui.liquid.controls.LiquidDisclosureGroup
import io.github.opalusui.opalus.ui.liquid.controls.LiquidFloatingToolbar
import io.github.opalusui.opalus.ui.liquid.controls.LiquidGauge
import io.github.opalusui.opalus.ui.liquid.controls.LiquidGaugeStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidIconButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidList
import io.github.opalusui.opalus.ui.liquid.controls.LiquidListRow
import io.github.opalusui.opalus.ui.liquid.controls.LiquidNavigationBar
import io.github.opalusui.opalus.ui.liquid.controls.LiquidNavigationTitleMode
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSecureField
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSegmentedControl
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSheet
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSheetDetent
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSlider
import io.github.opalusui.opalus.ui.liquid.controls.LiquidTextField
import io.github.opalusui.opalus.ui.liquid.controls.LiquidTextFieldStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidToggle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidToolbarItem
import io.github.opalusui.opalus.ui.liquid.controls.showLiquidAlert
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.surface.useSurface
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidTextFieldSample(shell: SampleShell) {
    val defaultStatus = l10n(
        en = "Type in TextField or SecureField",
        zh = "在文本输入框或密码输入框中输入内容测试焦点与校验",
        ja = "TextField または SecureField に入力してフォーカスと検証を確認",
        ko = "TextField 또는 SecureField에 입력하여 포커스와 검증을 테스트하세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    shell(status) { env ->
        Column(
            modifier = Modifier.width(380.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LiquidTextField(
                value = username,
                onValueChange = {
                    username = it
                    status = "Username = \"$it\""
                },
                label = "APPLE ID",
                placeholder = "name@icloud.com",
                style = if (env.isSolid) LiquidTextFieldStyle.Solid else LiquidTextFieldStyle.Capsule,
                errorText = if (showError && username.isBlank()) "Email is required" else null,
                tint = env.accent,
                onSubmit = { status = "Submitted username: $it" }
            )

            LiquidSecureField(
                value = password,
                onValueChange = {
                    password = it
                    status = "Password length = ${it.length}"
                },
                label = "PASSWORD",
                placeholder = "Enter password",
                style = if (env.isSolid) LiquidTextFieldStyle.Solid else LiquidTextFieldStyle.Capsule,
                tint = env.accent,
                onSubmit = { status = "Submitted password" }
            )

            LiquidTextField(
                value = bio,
                onValueChange = { bio = it },
                label = "NOTES (ROUNDED BORDER)",
                placeholder = "Multi-line rounded border field...",
                style = if (env.isSolid) LiquidTextFieldStyle.Solid else LiquidTextFieldStyle.RoundedBorder,
                singleLine = false,
                maxLines = 3,
                tint = env.accent
            )

            LiquidButton(
                onClick = {
                    showError = true
                    status = if (username.isBlank()) "Validation failed" else "Form valid!"
                },
                style = LiquidButtonStyle.GlassProminent,
                tint = env.accent
            ) {
                Text("Validate Form", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidGaugeSample(shell: SampleShell) {
    var gaugeValue by remember { mutableFloatStateOf(0.72f) }
    shell("Value = ${(gaugeValue * 100).roundToInt()}%") { env ->
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGauge(
                value = gaugeValue,
                style = LiquidGaugeStyle.AccessoryCircular,
                gradientColors = listOf(Color(0xFF34C759), Color(0xFFFFCC00), Color(0xFFFF3B30)),
                surfaceStyle = env.surfaceStyle,
                label = { Text("CPU", fontSize = 10.sp, color = if (env.isDark) Color.White.copy(alpha = 0.72f) else Color(0xFF475569)) }
            )

            LiquidGauge(
                value = gaugeValue,
                style = LiquidGaugeStyle.AccessoryCircularCapacity,
                tint = env.accent,
                surfaceStyle = env.surfaceStyle,
                label = { Text("BAT", fontSize = 10.sp, color = if (env.isDark) Color.White.copy(alpha = 0.72f) else Color(0xFF475569)) }
            )

            LiquidGauge(
                value = gaugeValue,
                style = LiquidGaugeStyle.LinearCapacity,
                gradientColors = listOf(Color(0xFF32ADE6), env.accent, Color(0xFFAF52DE)),
                surfaceStyle = env.surfaceStyle,
                label = { Text("Storage", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (env.isDark) Color.White else Color(0xFF0F172A)) },
                currentValueLabel = { Text("${(gaugeValue * 256).roundToInt()} GB", fontSize = 12.sp, color = if (env.isDark) Color.White.copy(alpha = 0.78f) else Color(0xFF475569)) },
                minimumValueLabel = { Text("0 GB", fontSize = 10.sp, color = if (env.isDark) Color.White.copy(alpha = 0.65f) else Color(0xFF64748B)) },
                maximumValueLabel = { Text("256 GB", fontSize = 10.sp, color = if (env.isDark) Color.White.copy(alpha = 0.65f) else Color(0xFF64748B)) },
                modifier = Modifier.width(240.dp)
            )
        }

        LiquidSlider(
            value = gaugeValue,
            onValueChange = { gaugeValue = it },
            tint = env.accent,
            modifier = Modifier.width(300.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidBarsSample(part: StoryPart? = null, shell: SampleShell) {
    val defaultStatus = l10n(
        en = "Tap navigation bar or floating toolbar actions",
        zh = "点击顶部导航栏或底部悬浮工具栏中的操作按钮",
        ja = "ナビゲーションバーまたはフローティングツールバーのアクションをタップ",
        ko = "내비게이션 바 또는 플로팅 툴바의 액션을 탭해 보세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var largeMode by remember { mutableStateOf(false) }
    shell(status) { env ->
        if (part == null || part == StoryPart.Bar) {
            LiquidSegmentedControl(
                items = listOf("Inline Title", "Large Title"),
                selectedIndex = if (largeMode) 1 else 0,
                onSelectedIndexChange = { largeMode = it == 1 },
                modifier = Modifier.width(240.dp)
            )

            LiquidNavigationBar(
                title = "Liquid Gallery",
                subtitle = "iOS 26 HIG",
                titleDisplayMode = if (largeMode) LiquidNavigationTitleMode.Large else LiquidNavigationTitleMode.Inline,
                surfaceStyle = env.surfaceStyle,
                leading = {
                    LiquidIconButton(onClick = { status = "Back tapped" }, size = 38.dp) {
                        val iconColor = LocalContentColor.current
                        Canvas(modifier = Modifier.size(14.dp)) {
                            val stroke = 2.dp.toPx()
                            drawLine(iconColor, Offset(size.width * 0.65f, size.height * 0.15f), Offset(size.width * 0.28f, size.height * 0.50f), stroke, StrokeCap.Round)
                            drawLine(iconColor, Offset(size.width * 0.28f, size.height * 0.50f), Offset(size.width * 0.65f, size.height * 0.85f), stroke, StrokeCap.Round)
                        }
                    }
                },
                trailing = {
                    LiquidIconButton(onClick = { status = "Share tapped" }, size = 38.dp) {
                        val iconColor = LocalContentColor.current
                        Canvas(modifier = Modifier.size(14.dp)) {
                            val stroke = 1.9.dp.toPx()
                            val cx = size.width * 0.5f
                            drawLine(iconColor, Offset(cx, size.height * 0.85f), Offset(cx, size.height * 0.16f), stroke, StrokeCap.Round)
                            drawLine(iconColor, Offset(size.width * 0.22f, size.height * 0.44f), Offset(cx, size.height * 0.16f), stroke, StrokeCap.Round)
                            drawLine(iconColor, Offset(size.width * 0.78f, size.height * 0.44f), Offset(cx, size.height * 0.16f), stroke, StrokeCap.Round)
                        }
                    }
                    LiquidIconButton(
                        onClick = { status = "Compose tapped" },
                        style = LiquidButtonStyle.GlassProminent,
                        tint = env.accent,
                        size = 38.dp
                    ) {
                        val iconColor = LocalContentColor.current
                        Canvas(modifier = Modifier.size(14.dp)) {
                            val stroke = 2.dp.toPx()
                            drawLine(iconColor, Offset(size.width * 0.5f, size.height * 0.14f), Offset(size.width * 0.5f, size.height * 0.86f), stroke, StrokeCap.Round)
                            drawLine(iconColor, Offset(size.width * 0.14f, size.height * 0.5f), Offset(size.width * 0.86f, size.height * 0.5f), stroke, StrokeCap.Round)
                        }
                    }
                },
                modifier = Modifier.width(440.dp)
            )
        }

        if (part == null || part == StoryPart.Toolbar) {
            LiquidFloatingToolbar(
                tint = env.accent,
                surfaceStyle = env.surfaceStyle,
                items = listOf(
                    LiquidToolbarItem("filter", "Filter", onClick = { status = "Toolbar: Filter" }),
                    LiquidToolbarItem("inbox", "Inbox", badgeCount = 3, onClick = { status = "Toolbar: Inbox (3)" }),
                    LiquidToolbarItem("share", "Share", prominent = true, onClick = { status = "Toolbar: Share (Prominent)" }),
                    LiquidToolbarItem("trash", "Delete", destructive = true, onClick = { status = "Toolbar: Delete" })
                )
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidOverlaysSample(shell: SampleShell) {
    val defaultStatus = l10n(
        en = "Launch Sheet, Alert, or ConfirmationDialog inline over the backdrop",
        zh = "点击下方按钮在背景上打开 Sheet、Alert、操作表或 SurfaceHost 弹窗",
        ja = "下のボタンで Sheet・Alert・アクションシート・SurfaceHost を表示",
        ko = "아래 버튼으로 Sheet, Alert, 액션 시트 또는 SurfaceHost 팝업을 열어보세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var showSheet by remember { mutableStateOf(false) }
    var showAlert by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var detentIdx by remember { mutableStateOf(1) }
    val surfaceController = useSurface()
    val scope = rememberCoroutineScope()
    val detent = when (detentIdx) {
        0 -> LiquidSheetDetent.Compact
        2 -> LiquidSheetDetent.Large
        else -> LiquidSheetDetent.Medium
    }
    shell(status) { env ->
        val useSolidOverlay = env.isSolid
        val overlaySurfaceStyle = env.surfaceStyle
        val triggerBaseStyle = if (useSolidOverlay) LiquidButtonStyle.Solid else LiquidButtonStyle.Glass

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            LiquidButton(
                onClick = { showSheet = !showSheet; showAlert = false; showConfirm = false },
                style = if (showSheet) LiquidButtonStyle.GlassProminent else triggerBaseStyle,
                tint = if (showSheet || !useSolidOverlay) env.accent else Color.Unspecified
            ) { Text("Toggle Sheet", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }

            LiquidButton(
                onClick = { showAlert = !showAlert; showSheet = false; showConfirm = false },
                style = if (showAlert) LiquidButtonStyle.GlassProminent else triggerBaseStyle,
                tint = if (showAlert || !useSolidOverlay) env.accent else Color.Unspecified
            ) { Text("Toggle Alert", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }

            LiquidButton(
                onClick = { showConfirm = !showConfirm; showSheet = false; showAlert = false },
                style = if (showConfirm) LiquidButtonStyle.GlassProminent else triggerBaseStyle,
                tint = if (showConfirm || !useSolidOverlay) env.accent else Color.Unspecified
            ) { Text("Toggle Action Sheet", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }

            LiquidButton(
                onClick = {
                    scope.launch {
                        val idx = surfaceController.showLiquidAlert(
                            title = "Delete Recording?",
                            message = "Presented via Opalus Core SurfaceHost.",
                            isDark = env.isDark,
                            tint = env.accent,
                            surfaceStyle = overlaySurfaceStyle,
                            backdrop = env.backdrop,
                            actions = listOf(
                                LiquidAlertAction("Cancel", role = LiquidButtonRole.Cancel) {},
                                LiquidAlertAction("Delete", role = LiquidButtonRole.Destructive) {}
                            )
                        )
                        status = "SurfaceHost Alert result = ${when (idx) { 0 -> "Cancel"; 1 -> "Delete"; else -> "Dismissed" }}"
                    }
                },
                style = triggerBaseStyle,
                tint = if (!useSolidOverlay) env.accent else Color.Unspecified
            ) { Text("Show via SurfaceHost", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
        }

        Box(
            modifier = Modifier.height(40.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (showSheet) {
                LiquidSegmentedControl(
                    items = listOf("Compact", "Medium", "Large"),
                    selectedIndex = detentIdx,
                    onSelectedIndexChange = { detentIdx = it },
                    modifier = Modifier.width(260.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 380.dp)
                .padding(top = 6.dp, bottom = 16.dp),
            contentAlignment = Alignment.TopStart
        ) {
            LiquidSheet(
                isPresented = showSheet,
                onDismissRequest = {
                    showSheet = false
                    status = "Sheet dismissed (drag down or close)"
                },
                title = "Inspector Sheet",
                detent = detent,
                surfaceStyle = overlaySurfaceStyle,
                modifier = Modifier.width(420.dp)
            ) {
                Text(
                    "Drag this glass sheet downward to dismiss with rubber-band physics, or tap the close button.",
                    fontSize = 13.sp,
                    color = if (env.isDark) Color.White.copy(alpha = 0.80f) else Color(0xFF334155)
                )
                LiquidButton(
                    onClick = { status = "Sheet primary action tapped" },
                    style = LiquidButtonStyle.GlassProminent,
                    tint = env.accent
                ) { Text("Apply Changes", fontWeight = FontWeight.SemiBold) }
            }

            LiquidAlert(
                isPresented = showAlert,
                onDismissRequest = { showAlert = false },
                title = "Delete Recording?",
                message = "This item will be permanently removed from iCloud across all devices.",
                tint = env.accent,
                surfaceStyle = overlaySurfaceStyle,
                actions = listOf(
                    LiquidAlertAction("Cancel", role = LiquidButtonRole.Cancel) { status = "Alert: Cancelled" },
                    LiquidAlertAction("Delete", role = LiquidButtonRole.Destructive) { status = "Alert: Deleted" }
                )
            )

            LiquidConfirmationDialog(
                isPresented = showConfirm,
                onDismissRequest = { showConfirm = false },
                title = "Export Project",
                message = "Choose a destination format.",
                surfaceStyle = overlaySurfaceStyle,
                actions = listOf(
                    LiquidAlertAction("Export as PDF") { status = "ActionSheet: PDF" },
                    LiquidAlertAction("Duplicate Workspace") { status = "ActionSheet: Duplicated" },
                    LiquidAlertAction("Delete Draft", role = LiquidButtonRole.Destructive) { status = "ActionSheet: Deleted Draft" }
                )
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidContainersSample(part: StoryPart? = null, shell: SampleShell) {
    val defaultStatus = l10n(
        en = "Tap inset-grouped list rows or expand DisclosureGroup",
        zh = "点击分组列表行或展开/折叠 DisclosureGroup 面板",
        ja = "グループリストの行をタップ、または DisclosureGroup を開閉",
        ko = "그룹 리스트 항목을 탭하거나 DisclosureGroup을 펼쳐 보세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var disclosureExpanded by remember { mutableStateOf(true) }
    var icloudSync by remember { mutableStateOf(true) }
    shell(status) { env ->
        val containerStyle = env.surfaceStyle ?: LiquidGlassDefaults.solid(isDark = env.isDark)

        Column(
            modifier = Modifier.width(420.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (part == null || part == StoryPart.List) {
                LiquidList(
                    header = "GENERAL",
                    footer = "Defaults to 100% opaque Solid matching SwiftUI iOS 26 content-layer List; switch to Glass/Frosted via surfaceStyle.",
                    surfaceStyle = containerStyle,
                    rows = listOf(
                        LiquidListRow(
                            title = "Appearance",
                            subtitle = "Liquid Glass & wallpaper contrast",
                            valueText = if (env.isDark) "Dark" else "Light",
                            showChevron = true,
                            onClick = { status = "Tapped: Appearance" }
                        ),
                        LiquidListRow(
                            title = "iCloud Sync",
                            trailing = {
                                LiquidToggle(checked = icloudSync, onCheckedChange = { icloudSync = it; status = "iCloud Sync = $it" })
                            }
                        ),
                        LiquidListRow(
                            title = "Reset Preferences",
                            destructive = true,
                            onClick = { status = "Tapped: Reset Preferences" }
                        )
                    )
                )
            }

            if (part == null || part == StoryPart.Disclosure) {
                LiquidDisclosureGroup(
                    title = "Advanced Optics",
                    subtitle = "Tap to expand/collapse",
                    expanded = disclosureExpanded,
                    onExpandedChange = {
                        disclosureExpanded = it
                        status = "DisclosureGroup expanded = $it"
                    },
                    surfaceStyle = containerStyle
                ) {
                    Text(
                        "Chromatic aberration, convex bevel refraction, and adaptive luminance are enabled automatically.",
                        fontSize = 13.sp,
                        color = if (env.isDark) Color.White.copy(alpha = 0.80f) else Color(0xFF334155)
                    )
                }
            }

        }
    }
}
