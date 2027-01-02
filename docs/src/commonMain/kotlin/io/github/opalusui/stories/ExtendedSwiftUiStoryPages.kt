package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.opalusui.M3ClassDocCard
import io.github.opalusui.M3SectionHeader
import io.github.opalusui.ParamItem
import io.github.opalusui.i18n.l10n
import io.github.opalusui.opalus.ui.surface.useSurface
import kotlinx.coroutines.launch

@Composable
fun LiquidTextFieldStoryPage(isDarkTheme: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = l10n("LiquidTextField & LiquidSecureField", "LiquidTextField 与安全密码框", "LiquidTextField と SecureField", "LiquidTextField 및 SecureField"),
            subtitle = l10n(
                en = "Floating Liquid Glass text and password inputs aligned with SwiftUI `TextField` and `SecureField`.",
                zh = "对齐 SwiftUI `TextField` 与 `SecureField` 的悬浮流体玻璃文本与密码输入框，支持胶囊/圆角边框/Clear 三种样式。",
                ja = "SwiftUI `TextField`・`SecureField` 準拠のフローティング流体ガラス入力欄。カプセル・角丸枠・Clear に対応。",
                ko = "SwiftUI `TextField` 및 `SecureField`에 맞춘 플로팅 리퀴드 글래스 텍스트/비밀번호 입력창."
            ),
            badge = l10n("Input", "输入", "入力", "입력")
        )

        LiquidTextFieldSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
        }

        M3ClassDocCard(
            className = "LiquidTextField",
            kind = "Composable",
            signature = "fun LiquidTextField(value, onValueChange, placeholder, label, errorText, style, enabled, readOnly, singleLine, maxLines, showClearButton, leadingIcon, trailingIcon, outputTransformation, keyboardOptions, onSubmit, onFocusChanged, minHeight, tint, backdrop)",
            description = "SwiftUI `TextField` rendered on a refractive Liquid Glass surface with animated focus/error border, inline clear button, and IME submit hook. Migrated to Compose 1.13 state-based `BasicTextField(state = ...)`.",
            parameters = listOf(
                ParamItem("value / onValueChange", "String / (String) -> Unit", "—", "Controlled text state."),
                ParamItem("placeholder / label / errorText", "String / String? / String?", "\"\" / null / null", "Hint, uppercase field header, and red validation message."),
                ParamItem("style", "LiquidTextFieldStyle", "Capsule", "Capsule, RoundedBorder, or Clear glass material."),
                ParamItem("showClearButton", "Boolean", "true", "Displays trailing `×` clear button when non-empty."),
                ParamItem("outputTransformation", "OutputTransformation?", "null", "Replaces deprecated `VisualTransformation` for Compose 1.13 state-based text formatting."),
                ParamItem("leadingIcon / trailingIcon", "(@Composable () -> Unit)?", "null", "Optional leading/trailing accessory slots."),
                ParamItem("onSubmit / onFocusChanged", "((String) -> Unit)? / ((Boolean) -> Unit)?", "null", "IME submit & focus transition callbacks.")
            ),
            codeExample = """
LiquidTextField(
    value = email,
    onValueChange = { email = it },
    label = "EMAIL",
    placeholder = "name@icloud.com",
    onSubmit = { submit(it) }
)
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidSecureField",
            kind = "Composable",
            signature = "fun LiquidSecureField(value, onValueChange, placeholder, label, errorText, style, enabled, allowRevealToggle, onSubmit, onFocusChanged, tint, backdrop)",
            description = "SwiftUI `SecureField` built on Compose 1.13 state-based `BasicSecureTextField` with an optional `Show / Hide` reveal toggle.",
            parameters = listOf(
                ParamItem("value / onValueChange", "String / (String) -> Unit", "—", "Controlled password string."),
                ParamItem("allowRevealToggle", "Boolean", "true", "Shows a trailing `Show / Hide` button to toggle masking."),
                ParamItem("style / tint", "LiquidTextFieldStyle / Color", "Capsule / Unspecified", "Shape style and focus RGB accent.")
            ),
            codeExample = """
LiquidSecureField(
    value = password,
    onValueChange = { password = it },
    placeholder = "Password"
)
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidTextFieldStyle",
            kind = "Enum",
            signature = "enum class LiquidTextFieldStyle { Capsule, RoundedBorder, Clear }",
            description = "Matches SwiftUI `TextFieldStyle` surface and corner presets.",
            parameters = listOf(
                ParamItem("Capsule", "Enum entry", "Default", "Floating iOS 26 pill capsule (switches to 18dp rounded rect when multi-line)."),
                ParamItem("RoundedBorder", "Enum entry", "—", "14dp rounded rectangle matching `.roundedBorder`."),
                ParamItem("Clear", "Enum entry", "—", "High-transparency Clear glass capsule over vivid media.")
            )
        )
    }
}

@Composable
fun LiquidGaugeStoryPage(isDarkTheme: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = "LiquidGauge",
            subtitle = l10n(
                en = "SwiftUI `Gauge` supporting LinearCapacity, AccessoryCircular (270° dial), and AccessoryCircularCapacity (360° ring) with multi-stop gradients and Liquid Glass platters.",
                zh = "对齐 SwiftUI `Gauge`：支持线性容量条、270° 圆形仪表盘与 360° 容量环，支持多段渐变色与悬浮流体玻璃底座。",
                ja = "SwiftUI `Gauge` 準拠：リニア容量・270° ダイヤル・360° リングに対応し、マルチストップグラデーションとガラス台座を備えます。",
                ko = "SwiftUI `Gauge` 기준: 선형 용량, 270° 다이얼, 360° 링 스타일과 다중 그라데이션, 리퀴드 글래스 플래터를 지원합니다."
            ),
            badge = l10n("Metrics", "仪表", "ゲージ", "게이지")
        )

        LiquidGaugeSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
        }

        M3ClassDocCard(
            className = "LiquidGauge",
            kind = "Composable",
            signature = "fun LiquidGauge(value, valueRange, style, tint, gradientColors, size, strokeWidth, inGlassPlatter, label, currentValueLabel, minimumValueLabel, maximumValueLabel, backdrop)",
            description = "Spring-animated value-in-range indicator matching SwiftUI `Gauge`.",
            parameters = listOf(
                ParamItem("value / valueRange", "Float / ClosedFloatingPointRange<Float>", "— / 0f..1f", "Current numeric value and bounds."),
                ParamItem("style", "LiquidGaugeStyle", "AccessoryCircular", "LinearCapacity, AccessoryCircular, or AccessoryCircularCapacity."),
                ParamItem("tint / gradientColors", "Color / List<Color>", "Unspecified / emptyList()", "Single RGB tint or multi-stop gradient (e.g. green → yellow → red)."),
                ParamItem("inGlassPlatter", "Boolean", "true", "Wraps the gauge inside a floating Liquid Glass capsule/card."),
                ParamItem("label / currentValueLabel / min / max", "(@Composable () -> Unit)?", "null", "Optional SwiftUI gauge label slots.")
            ),
            codeExample = """
LiquidGauge(
    value = 0.72f,
    style = LiquidGaugeStyle.AccessoryCircular,
    gradientColors = listOf(Color(0xFF34C759), Color(0xFFFFCC00), Color(0xFFFF3B30))
)
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidGaugeStyle",
            kind = "Enum",
            signature = "enum class LiquidGaugeStyle { LinearCapacity, AccessoryCircular, AccessoryCircularCapacity }",
            description = "Matches SwiftUI `GaugeStyle` presets.",
            parameters = listOf(
                ParamItem("LinearCapacity", "Enum entry", "—", "Horizontal capacity bar with header & min/max labels."),
                ParamItem("AccessoryCircular", "Enum entry", "Default", "Open 270° circular dial with glowing value indicator dot."),
                ParamItem("AccessoryCircularCapacity", "Enum entry", "—", "Closed 360° ring with centered numeric readout.")
            )
        )
    }
}

@Composable
fun LiquidBarsStoryPage(isDarkTheme: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = l10n("LiquidNavigationBar & LiquidFloatingToolbar", "导航栏与底部悬浮工具栏", "LiquidNavigationBar とツールバー", "LiquidNavigationBar 및 플로팅 툴바"),
            subtitle = l10n(
                en = "Floating iOS 26/27 top navigation bar (`NavigationStack`) and bottom floating toolbar pill (`.toolbar`).",
                zh = "iOS 26/27 风格顶部悬浮流体导航栏（`NavigationStack`）与底部悬浮工具栏胶囊（`.toolbar`）。",
                ja = "iOS 26/27 スタイルのフローティング上部ナビバー（`NavigationStack`）と下部フローティングツールバー（`.toolbar`）。",
                ko = "iOS 26/27 스타일의 상단 플로팅 내비게이션 바(`NavigationStack`) 및 하단 플로팅 툴바 캡슐(`.toolbar`)."
            ),
            badge = l10n("Bars", "栏位", "バー", "바")
        )

        LiquidBarsSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
        }

        M3ClassDocCard(
            className = "LiquidNavigationBar",
            kind = "Composable",
            signature = "fun LiquidNavigationBar(title, subtitle, titleDisplayMode, leading, trailing, backdrop)",
            description = "Floating Liquid Glass navigation header aligned with SwiftUI `NavigationStack` + `.navigationTitle` + `.navigationBarTitleDisplayMode`.",
            parameters = listOf(
                ParamItem("title / subtitle", "String / String?", "— / null", "Primary navigation title and optional subtitle."),
                ParamItem("titleMode", "LiquidNavigationTitleMode", "Inline", "Inline (centered inside glass bar) or Large (bold iOS header beneath)."),
                ParamItem("leading / trailing", "(@Composable () -> Unit)? / (@Composable RowScope.() -> Unit)?", "null", "Leading back/action slot and trailing toolbar buttons.")
            )
        )

        M3ClassDocCard(
            className = "LiquidNavigationTitleMode",
            kind = "Enum",
            signature = "enum class LiquidNavigationTitleMode { Inline, Large }",
            description = "Matches SwiftUI `NavigationBarItem.TitleDisplayMode`.",
            parameters = listOf(
                ParamItem("Inline", "Enum entry", "Default", "Compact centered title inside the floating 52dp glass bar."),
                ParamItem("Large", "Enum entry", "—", "28sp bold header rendered below the floating action bar.")
            )
        )

        M3ClassDocCard(
            className = "LiquidFloatingToolbar",
            kind = "Composable",
            signature = "fun LiquidFloatingToolbar(items: List<LiquidToolbarItem>, tint, backdrop)",
            description = "Bottom floating Liquid Glass action capsule aligned with SwiftUI `.toolbar { ToolbarItemGroup(placement: .bottomBar) }`.",
            parameters = listOf(
                ParamItem("items", "List<LiquidToolbarItem>", "—", "Grouped toolbar actions rendered inside a concentric capsule."),
                ParamItem("tint", "Color", "Color.Unspecified", "RGB tint applied to prominent toolbar actions.")
            )
        )

        M3ClassDocCard(
            className = "LiquidToolbarItem",
            kind = "Data Class",
            signature = "data class LiquidToolbarItem(id, label, prominent = false, destructive = false, enabled = true, badgeCount = 0, onClick)",
            description = "Companion action descriptor for `LiquidFloatingToolbar`, aligned with SwiftUI `ToolbarItem`.",
            parameters = listOf(
                ParamItem("id / label", "String / String", "—", "Unique identifier and visible action title."),
                ParamItem("prominent / destructive", "Boolean / Boolean", "false / false", "Renders as `GlassProminent` CTA or red destructive role."),
                ParamItem("badgeCount", "Int", "0", "Overlays a `LiquidBadge` count pill when `> 0`."),
                ParamItem("enabled / onClick", "Boolean / () -> Unit", "true / —", "Interactive enabled flag and click handler.")
            )
        )
    }
}

@Composable
fun LiquidOverlaysStoryPage(isDarkTheme: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = l10n("LiquidSheet, LiquidAlert & LiquidConfirmationDialog", "LiquidSheet、LiquidAlert 与操作表弹窗", "LiquidSheet・LiquidAlert・確認ダイアログ", "LiquidSheet, LiquidAlert 및 확인 다이얼로그"),
            subtitle = l10n(
                en = "Inline Liquid Glass modal overlays aligned with SwiftUI `.sheet`, `.alert`, and `.confirmationDialog` — preserving real backdrop refraction without detached windows.",
                zh = "对齐 SwiftUI `.sheet`、`.alert` 与 `.confirmationDialog` 的流体玻璃模态浮层，支持原生背景折射、拖拽阻尼关闭与 `SurfaceHost` 协程接入。",
                ja = "SwiftUI `.sheet`・`.alert`・`.confirmationDialog` 準拠の流体ガラスモーダル。リアルタイム背景屈折と `SurfaceHost` 連携に対応。",
                ko = "SwiftUI `.sheet`, `.alert`, `.confirmationDialog` 기준의 리퀴드 글래스 모달. 실시간 배경 굴절과 `SurfaceHost` 코루틴 연동을 지원합니다."
            ),
            badge = l10n("Overlays", "浮层", "オーバーレイ", "오버레이")
        )

        LiquidOverlaysSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
        }

        M3ClassDocCard(
            className = "LiquidSheet",
            kind = "Composable",
            signature = "fun LiquidSheet(isPresented, onDismissRequest, title, detent, detents, onDetentChange, showDragIndicator, backdrop, content)",
            description = "Inline Liquid Glass modal sheet aligned with SwiftUI `.sheet` + `.presentationDetents`. Supports drag-down-to-dismiss with rubber-band resistance.",
            parameters = listOf(
                ParamItem("visible / onDismissRequest", "Boolean / () -> Unit", "—", "Controls spring slide visibility and dismissal."),
                ParamItem("title", "String?", "null", "Optional header with built-in trailing `Done` LiquidButton."),
                ParamItem("detent", "LiquidSheetDetent", "Medium", "Compact (180dp), Medium (260dp), or Large (380dp)."),
                ParamItem("showDragIndicator", "Boolean", "true", "Top capsule grabber handle.")
            )
        )

        M3ClassDocCard(
            className = "LiquidSheetDetent",
            kind = "Enum",
            signature = "enum class LiquidSheetDetent(val minHeight: Dp) { Compact(180.dp), Medium(260.dp), Large(380.dp) }",
            description = "Matches SwiftUI `PresentationDetent` height tiers.",
            parameters = listOf(
                ParamItem("Compact / Medium / Large", "Enum entries", "Medium", "Minimum sheet heights for quick, half, and full modal sheets.")
            )
        )

        M3ClassDocCard(
            className = "LiquidAlert & LiquidConfirmationDialog",
            kind = "Composable",
            signature = "fun LiquidAlert(isPresented, onDismissRequest, title, message, actions, tint, backdrop) / fun LiquidConfirmationDialog(isPresented, onDismissRequest, title, actions, message, cancelTitle, backdrop)",
            description = "Inline Liquid Glass alert dialog (`.alert`) and bottom action sheet (`.confirmationDialog`) with separated Cancel capsule.",
            parameters = listOf(
                ParamItem("visible / onDismissRequest", "Boolean / () -> Unit", "—", "Controls spring scale/slide visibility."),
                ParamItem("title / message", "String / String?", "— / null", "Bold alert/sheet title and supporting description."),
                ParamItem("actions", "List<LiquidAlertAction>", "emptyList()", "Action buttons (2 actions arrange horizontally in `LiquidAlert`; 3+ stack vertically)."),
                ParamItem("cancelTitle", "String", "\"Cancel\"", "Detached bottom Cancel capsule label in `LiquidConfirmationDialog`.")
            )
        )

        M3ClassDocCard(
            className = "LiquidAlertAction",
            kind = "Data Class",
            signature = "data class LiquidAlertAction(title, role = LiquidButtonRole.Default, prominent = false, onClick)",
            description = "Companion action model shared by `LiquidAlert` and `LiquidConfirmationDialog`.",
            parameters = listOf(
                ParamItem("title", "String", "—", "Visible button label."),
                ParamItem("role", "LiquidButtonRole", "Default", "Default, Cancel, Confirm, or Destructive (renders red)."),
                ParamItem("prominent", "Boolean", "false", "Promotes the action to `LiquidButtonStyle.GlassProminent`."),
                ParamItem("onClick", "() -> Unit", "—", "Invoked before `onDismissRequest()`.")
            )
        )

        M3ClassDocCard(
            className = "SurfaceController.showLiquidAlert & showLiquidConfirmationDialog",
            kind = "Suspend Extensions",
            signature = "suspend fun SurfaceController.showLiquidAlert(title, message, actions, isDark, tint, backdrop): Int?",
            description = "Integrates `LiquidAlert` and `LiquidConfirmationDialog` directly with Opalus Core's `SurfaceHost` modal overlay controller (`useSurface()`), suspending until an action is chosen or the scrim is dismissed.",
            parameters = listOf(
                ParamItem("title / message", "String / String?", "— / null", "Modal title and description."),
                ParamItem("actions", "List<LiquidAlertAction>", "—", "Buttons rendered with Apple iOS 26 roles (`Destructive` red, `Cancel` neutral secondary, `Confirm` prominent)."),
                ParamItem("backdrop", "Backdrop?", "null", "Optional live backdrop passed into the `SurfaceHost` overlay.")
            ),
            codeExample = """
val surface = useSurface()
scope.launch {
    val result = surface.showLiquidAlert(
        title = "Delete Recording?",
        message = "This cannot be undone.",
        actions = listOf(
            LiquidAlertAction("Cancel", role = LiquidButtonRole.Cancel) {},
            LiquidAlertAction("Delete", role = LiquidButtonRole.Destructive) {}
        )
    )
}
            """.trimIndent()
        )
    }
}

@Composable
fun LiquidContainersStoryPage(isDarkTheme: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = l10n("LiquidList & LiquidDisclosureGroup", "分组列表与折叠面板", "LiquidList と DisclosureGroup", "LiquidList 및 DisclosureGroup"),
            subtitle = l10n(
                en = "Inset-grouped Liquid Glass lists (`List` / `Form`) and expandable accordions (`DisclosureGroup`) aligned with iOS 26/27.",
                zh = "对齐 iOS 26/27 的内嵌分组流体玻璃列表（`List` / `Form`）与旋转箭头折叠面板（`DisclosureGroup`）。",
                ja = "iOS 26/27 準拠のインセットグループ流体ガラスリスト（`List` / `Form`）とアコーディオン（`DisclosureGroup`）。",
                ko = "iOS 26/27 기준의 인셋 그룹 리퀴드 글래스 리스트(`List` / `Form`)와 아코디언(`DisclosureGroup`)."
            ),
            badge = l10n("Containers", "容器", "コンテナ", "컨테이너")
        )

        LiquidContainersSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
        }

        M3ClassDocCard(
            className = "LiquidList",
            kind = "Composable",
            signature = "fun LiquidList(rows: List<LiquidListRow>, header: String?, footer: String?, surfaceStyle: LiquidGlassStyle = LiquidGlassDefaults.solid(), backdrop)",
            description = "Inset-grouped list card matching SwiftUI `List { Section(header, footer) }`. Defaults to 100% opaque `LiquidGlassDefaults.solid()` per Apple iOS 26 content-layer HIG; pass `LiquidGlassDefaults.regular()` for floating glass.",
            parameters = listOf(
                ParamItem("rows", "List<LiquidListRow>", "—", "Ordered list rows separated by subtle hairline dividers."),
                ParamItem("header / footer", "String? / String?", "null", "Optional uppercase section header and caption footer."),
                ParamItem("surfaceStyle", "LiquidGlassStyle", "LiquidGlassDefaults.solid()", "100% opaque `solid()`, `regular()`, `frosted()`, or custom `LiquidGlassStyle`.")
            )
        )

        M3ClassDocCard(
            className = "LiquidListRow",
            kind = "Data Class",
            signature = "data class LiquidListRow(title, subtitle = null, valueText = null, showChevron = false, destructive = false, enabled = true, leading = null, trailing = null, selected = false, onClick = null)",
            description = "Companion row descriptor for `LiquidList`.",
            parameters = listOf(
                ParamItem("title / subtitle", "String / String?", "— / null", "Primary row title and optional secondary detail."),
                ParamItem("valueText / showChevron", "String? / Boolean", "null / false", "Trailing value text and iOS `›` navigation chevron."),
                ParamItem("leading / trailing", "(@Composable () -> Unit)?", "null", "Custom leading icon or trailing control (e.g. `LiquidToggle`)."),
                ParamItem("destructive / enabled / onClick", "Boolean / Boolean / (() -> Unit)?", "false / true / null", "Red destructive styling, enabled state, and row tap handler.")
            )
        )

        M3ClassDocCard(
            className = "LiquidDisclosureGroup",
            kind = "Composable",
            signature = "fun LiquidDisclosureGroup(title, expanded, onExpandedChange, subtitle, leading, backdrop, content)",
            description = "Expandable Liquid Glass accordion matching SwiftUI `DisclosureGroup` with rotating chevron.",
            parameters = listOf(
                ParamItem("title / subtitle", "String / String?", "— / null", "Header title and optional subtitle."),
                ParamItem("expanded / onExpandedChange", "Boolean / (Boolean) -> Unit", "—", "Controlled expansion state."),
                ParamItem("leading / content", "(@Composable () -> Unit)? / @Composable ColumnScope.() -> Unit", "null / —", "Optional header icon and expandable body.")
            )
        )
    }
}
