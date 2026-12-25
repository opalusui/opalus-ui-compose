package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSegmentedControl
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSlider
import io.github.opalusui.opalus.ui.liquid.controls.LiquidStepper
import io.github.opalusui.opalus.ui.liquid.controls.LiquidToggle
import kotlin.math.roundToInt

@Composable
fun LiquidToggleStoryPage(isDarkTheme: Boolean) {
    val defaultStatus = l10n(
        en = "Tap or drag the toggle to feel droplet inertia",
        zh = "轻点或左右拖动开关，感受液滴折射与弹簧惯性",
        ja = "タップまたはドラッグして液滴の屈折と慣性を体感",
        ko = "토글을 탭하거나 드래그하여 액적 굴절과 관성을 체험하세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var checkedA by remember { mutableStateOf(true) }
    var checkedB by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = "LiquidToggle",
            subtitle = l10n(
                en = "iOS 26/27 `64×28.dp` wide capsule switch with 4-substep spring droplet inertia, refractive active lens, discrete end-of-track color animation, RGB `tint`, and `onEditingChanged`.",
                zh = "iOS 26/27 `64×28.dp` 宽胶囊开关：4 子步弹簧水滴惯性、激活态外部背景折射透镜、到位渐变着色、RGB 主题色与 `onThresholdCrossed` 阈值事件。",
                ja = "iOS 26/27 `64×28.dp` ワイドカプセルスイッチ。4サブステップばね慣性、屈折レンズ、端到達カラー変化、RGB ティントに対応。",
                ko = "iOS 26/27 `64×28.dp` 와이드 캡슐 스위치. 4서브스텝 스프링 관성, 굴절 렌즈, 끝점 도달 색상 전환, RGB 틴트 및 임계값 콜백 지원."
            ),
            badge = l10n("Inputs", "选择与输入", "入力", "입력")
        )

        StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status) { env ->
            Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidToggle(
                        checked = checkedA,
                        onCheckedChange = {
                            checkedA = it
                            status = "iOS Green Toggle committed = $it"
                        },
                        onEditingChanged = { editing ->
                            if (editing) status = "Toggle dragging..."
                        },
                        onThresholdCrossed = { crossedOn ->
                            status = "Mid-drag threshold crossed (still holding) → ${if (crossedOn) "ON" else "OFF"}"
                        }
                    )
                    Text(if (checkedA) "On (System Green)" else "Off", color = if (env.isDark) Color.White else Color(0xFF111827), fontSize = 13.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidToggle(
                        checked = checkedB,
                        onCheckedChange = {
                            checkedB = it
                            status = "Tinted Toggle = $it"
                        },
                        tint = env.accent
                    )
                    Text("RGB Tint", color = if (env.isDark) Color.White else Color(0xFF111827), fontSize = 13.sp)
                }
            }
        }

        M3ClassDocCard(
            className = "LiquidToggle",
            kind = "Composable",
            signature = "fun LiquidToggle(checked, onCheckedChange, enabled, tint, onEditingChanged, colors, dimensions, optics, physics)",
            description = "Morphs from a crisp white pill into an elevated translucent refractive Liquid Glass droplet on press/drag. Release state is strictly decided by release position (`>= 0.5f`) when dragged, and track color animates discretely when reaching either end.",
            parameters = listOf(
                ParamItem("checked", "Boolean", "—", "Current on/off state."),
                ParamItem("onCheckedChange", "(Boolean) -> Unit", "—", "Triggered on tap or drag release past midpoint."),
                ParamItem("tint", "Color", "Color.Unspecified", "Optional RGB track tint overriding system green."),
                ParamItem("onEditingChanged", "((Boolean) -> Unit)?", "null", "SwiftUI editing lifecycle callback (`true` on press, `false` on release)."),
                ParamItem("onThresholdCrossed", "((Boolean) -> Unit)?", "null", "Fires mid-drag (before release) the instant the switch crosses ON/OFF threshold."),
                ParamItem("dimensions", "LiquidToggleDimensions", "64×28.dp, 1.12×1.34 active", "Track & resting/active droplet proportions."),
                ParamItem("physics", "LiquidTogglePhysics", "dragStiffness=88f", "4-substep spring drag stiffness, damping, overhang, docking inertia, and velocity stretch.")
            ),
            codeExample = """
var enabled by remember { mutableStateOf(true) }
LiquidToggle(
    checked = enabled,
    onCheckedChange = { enabled = it },
    tint = Color(0xFFBF5AF2),
    onEditingChanged = { editing -> /* track drag */ }
)
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidToggleColors, Dimensions, Optics & Physics",
            kind = "Data Classes",
            signature = "LiquidToggleDefaults.colors(...) · dimensions(...) · optics(...) · physics()",
            description = "Companion configuration models controlling track palette, droplet overhang size, outer-backdrop lens refraction, and 4-substep spring inertia.",
            parameters = listOf(
                ParamItem("LiquidToggleColors", "Data Class", "LiquidToggleDefaults.colors()", "`checkedTrackColor`, `uncheckedTrackColor`, `trackBorderColor`, `thumbColor`, `thumbActiveTint`, `thumbBorderColor`."),
                ParamItem("LiquidToggleDimensions", "Data Class", "64×28.dp, 1.16×1.46 active", "Track dimensions, thumb padding, idle width, and active droplet scale."),
                ParamItem("LiquidToggleOptics", "Data Class", "refraction 6dp / 3.2dp", "Lens height/amount (calibrated for outer-wallpaper refraction), chromatic aberration, highlight, and shadow."),
                ParamItem("LiquidTogglePhysics", "Data Class", "dragStiffness=88f, damping=0.50f", "4-substep drag spring, `overhangLimit`, `dockingInertiaFactor`, and velocity stretch caps.")
            )
        )
    }
}

@Composable
fun LiquidSliderStoryPage(isDarkTheme: Boolean) {
    val defaultStatus = l10n(
        en = "Drag continuous or stepped slider",
        zh = "拖动连续滑块或分段刻度滑块体验水滴折射",
        ja = "連続・ステップ付きスライダーをドラッグして体験",
        ko = "연속 또는 단계형 슬라이더를 드래그해 보세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var continuous by remember { mutableFloatStateOf(0.55f) }
    var stepped by remember { mutableFloatStateOf(0.5f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = "LiquidSlider",
            subtitle = l10n(
                en = "SwiftUI-aligned slider with slim `5.dp` capsule rail, below-track rounded tick marks, `minimumValueLabel`/`maximumValueLabel`, 4-substep spring droplet inertia, and `onEditingChanged`.",
                zh = "对齐 SwiftUI 的流体滑块：`5.dp` 精致胶囊轨道、轨下圆点刻度、首尾数值插槽、4 子步弹簧水滴惯性与无抖动刻度吸附。",
                ja = "SwiftUI 準拠のスライダー。`5.dp` 細身トラック、目盛り、両端ラベル、4サブステップ液滴慣性と滑らかなスナップを備えます。",
                ko = "SwiftUI 기준의 리퀴드 슬라이더. `5.dp` 슬림 트랙, 하단 눈금, 최소/최대 라벨, 4서브스텝 액적 관성 및 부드러운 스냅 지원."
            ),
            badge = l10n("Inputs", "选择与输入", "入力", "입력")
        )

        StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status) { env ->
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Continuous (${(continuous * 100).roundToInt()}%)", fontSize = 12.sp, color = if (env.isDark) Color.White else Color(0xFF1F2937), modifier = Modifier.width(126.dp))
                    LiquidSlider(
                        value = continuous,
                        onValueChange = {
                            continuous = it
                            status = "Continuous = ${(it * 100).roundToInt()}%"
                        },
                        tint = env.accent,
                        onEditingChanged = { editing ->
                            status = if (editing) "Slider editing started" else "Slider editing finished (${(continuous * 100).roundToInt()}%)"
                        },
                        onBoundaryReached = { edge ->
                            status = "Slider boundary hit (Haptic Impact): ${edge.name}"
                        },
                        minimumValueLabel = { Text("0", fontSize = 11.sp, color = if (env.isDark) Color.White.copy(alpha = 0.72f) else Color(0xFF475569)) },
                        maximumValueLabel = { Text("100", fontSize = 11.sp, color = if (env.isDark) Color.White.copy(alpha = 0.72f) else Color(0xFF475569)) },
                        modifier = Modifier.width(320.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Stepped (${(stepped * 4).roundToInt()}/4)", fontSize = 12.sp, color = if (env.isDark) Color.White else Color(0xFF1F2937), modifier = Modifier.width(126.dp))
                    LiquidSlider(
                        value = stepped,
                        onValueChange = {
                            stepped = it
                            status = "Stepped = ${(it * 4).roundToInt()}/4"
                        },
                        steps = 3,
                        tint = env.accent,
                        onStepCrossed = { stepIdx ->
                            status = "Stepped tick crossed (Haptic Selection) → $stepIdx/4"
                        },
                        modifier = Modifier.width(320.dp)
                    )
                }
            }
        }

        M3ClassDocCard(
            className = "LiquidSlider",
            kind = "Composable",
            signature = "fun LiquidSlider(value, onValueChange, valueRange, steps, tint, onEditingChanged, onValueChangeFinished, minimumValueLabel, maximumValueLabel, ...)",
            description = "Active press morphs the resting lozenge into an elevated translucent refractive glass droplet (`1.18x × 1.28x`) with damped spring momentum and smooth `tanh` boundary overhang.",
            parameters = listOf(
                ParamItem("value", "Float", "—", "Current slider value."),
                ParamItem("valueRange", "ClosedFloatingPointRange<Float>", "0f..1f", "Minimum and maximum bounds."),
                ParamItem("steps", "Int", "0", "Number of intermediate discrete snap points (0 = continuous)."),
                ParamItem("tint", "Color", "Color.Unspecified", "Active leading track color override."),
                ParamItem("onEditingChanged", "((Boolean) -> Unit)?", "null", "SwiftUI editing lifecycle callback (`true` on drag start, `false` on release)."),
                ParamItem("onStepCrossed", "((Int) -> Unit)?", "null", "Fires mid-drag the instant a stepped slider crosses a tick (dispatches `Selection` haptic)."),
                ParamItem("onBoundaryReached", "((LiquidBoundaryEdge) -> Unit)?", "null", "Fires the instant a continuous slider hits `0%` or `100%` (dispatches `Impact` haptic)."),
                ParamItem("minimumValueLabel / maximumValueLabel", "(@Composable () -> Unit)?", "null", "Optional leading and trailing SwiftUI value labels.")
            ),
            codeExample = """
LiquidSlider(
    value = brightness,
    onValueChange = { brightness = it },
    tint = Color(0xFFFF9F0A),
    onEditingChanged = { editing -> isScrubbing = editing },
    minimumValueLabel = { Text("0") },
    maximumValueLabel = { Text("100") }
)
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidSliderColors, Dimensions, Optics & Physics",
            kind = "Data Classes",
            signature = "LiquidSliderDefaults.colors(...) · dimensions() · optics(...) · physics()",
            description = "Companion configuration objects for `LiquidSlider` rail, ticks, active glass droplet optics, and damped spring momentum.",
            parameters = listOf(
                ParamItem("LiquidSliderColors", "Data Class", "LiquidSliderDefaults.colors()", "`activeTrackColor`, `inactiveTrackColor`, `tickColor`, `thumbColor`, `thumbActiveTint`, `thumbBorderColor`."),
                ParamItem("LiquidSliderDimensions", "Data Class", "trackHeight=5.dp, 1.18×1.28", "Track thickness, idle thumb size, active droplet scale, and below-track `tickTopGap`."),
                ParamItem("LiquidSliderOptics", "Data Class", "refraction 6.5dp / 3.8dp", "Outer-backdrop lens refraction, chromatic aberration, highlight, and shadow."),
                ParamItem("LiquidSliderPhysics", "Data Class", "dragStiffness=95f, overhang=14.dp", "4-substep spring drag, boundary overhang return, and velocity stretch.")
            )
        )
    }
}

@Composable
fun LiquidSegmentedControlStoryPage(isDarkTheme: Boolean) {
    val defaultStatus = l10n(
        en = "Tap or slide across segments",
        zh = "点击或在分段之间滑动，体验透明水滴透镜与零抖动文字",
        ja = "タップまたはスライドで透明レンズと滑らかな切替を体験",
        ko = "세그먼트를 탭하거나 슬라이드하여 투명 렌즈 전환을 체험하세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var periodIdx by remember { mutableIntStateOf(1) }
    var mediaIdx by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = "LiquidSegmentedControl",
            subtitle = l10n(
                en = "3-layer Liquid Glass segmented picker (`Picker(.segmented)`): elevated resting pill behind labels, transparent drag refractive lens with `ClipOp.Difference` cutout, and WCAG AAA High Contrast.",
                zh = "三层光学栈分段选择器（`Picker(.segmented)`）：静止浮起胶囊、拖动时透明折射透镜与 `ClipOp.Difference` 裁切、无字号抽搐及 WCAG AAA 高对比度。",
                ja = "3層光学スタックのセグメントピッカー（`Picker(.segmented)`）。静止ピル、ドラッグ時の屈折レンズ、WCAG AAA 高コントラスト対応。",
                ko = "3레이어 광학 스택 세그먼트 피커(`Picker(.segmented)`). 정지 필, 드래그 굴절 렌즈, ClipOp.Difference 컷아웃 및 WCAG AAA 대비 지원."
            ),
            badge = l10n("Inputs", "选择与输入", "入力", "입력")
        )

        StoryPlaygroundShell(isDarkTheme = isDarkTheme, showRgbPicker = false, statusText = status) { env ->
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                LiquidSegmentedControl(
                    items = listOf("Day", "Week", "Month", "Year"),
                    selectedIndex = periodIdx,
                    onSelectedIndexChange = {
                        periodIdx = it
                        status = "Period committed = ${listOf("Day", "Week", "Month", "Year")[it]}"
                    },
                    solidSurface = env.isSolid,
                    onSegmentCrossed = { crossed ->
                        status = "Mid-drag segment crossed (Haptic Selection) → ${listOf("Day", "Week", "Month", "Year")[crossed]}"
                    },
                    modifier = Modifier.width(340.dp)
                )
                LiquidSegmentedControl(
                    items = listOf("Photos", "Videos"),
                    selectedIndex = mediaIdx,
                    onSelectedIndexChange = {
                        mediaIdx = it
                        status = "Media = ${listOf("Photos", "Videos")[it]}"
                    },
                    solidSurface = env.isSolid,
                    modifier = Modifier.width(210.dp)
                )
            }
        }

        M3ClassDocCard(
            className = "LiquidSegmentedControl",
            kind = "Composable",
            signature = "fun <T> LiquidSegmentedControl(items: List<T>, selectedIndex: Int, onSelectedIndexChange, colors, dimensions, optics, physics, shapes, itemContent)",
            description = "Dedicated 3-layer optical stack guaranteeing crisp label legibility at rest and real lens refraction during drag, with full `Reduce Transparency` and `Increase Contrast` (WCAG AAA) support.",
            parameters = listOf(
                ParamItem("items", "List<T>", "—", "Generic list of segment items (String overload provided)."),
                ParamItem("selectedIndex", "Int", "—", "Currently selected index."),
                ParamItem("onSegmentCrossed", "((Int, T) -> Unit)?", "null", "Fires mid-drag the instant the droplet crosses into another segment (dispatches `Selection` haptic)."),
                ParamItem("dimensions", "LiquidSegmentedControlDimensions", "36.dp height, 30.dp pill", "Uniform 3.dp concentric padding (`R_outer 18dp → R_inner 15dp`)."),
                ParamItem("physics", "LiquidTabBarPhysics", "LiquidSegmentedControlDefaults.physics()", "Spring drag & docking inertia parameters.")
            ),
            codeExample = """
LiquidSegmentedControl(
    items = listOf("Day", "Week", "Month", "Year"),
    selectedIndex = selectedIndex,
    onSelectedIndexChange = { selectedIndex = it }
)
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidSegmentedControlColors, Dimensions, Optics & Shapes",
            kind = "Data Classes",
            signature = "LiquidSegmentedControlDefaults.colors(...) · dimensions(...) · optics(...) · shapes(...) · physics(...)",
            description = "Companion customization objects for the 3-layer optical segmented control.",
            parameters = listOf(
                ParamItem("LiquidSegmentedControlColors", "Data Class", "LiquidSegmentedControlDefaults.colors()", "Track surface, elevated `selectedPillColor`, active/inactive text, divider, and high-contrast borders."),
                ParamItem("LiquidSegmentedControlDimensions", "Data Class", "36.dp height, 30.dp pill", "Container height, uniform concentric 3dp inset, and divider height."),
                ParamItem("LiquidSegmentedControlOptics", "Data Class", "LiquidSegmentedControlDefaults.optics()", "Track blur, active drag lens refraction, chromatic aberration, and shadow.")
            )
        )
    }
}

@Composable
fun LiquidStepperStoryPage(isDarkTheme: Boolean) {
    val defaultStatus = l10n(
        en = "Tap, hold to auto-repeat, or drag off to cancel",
        zh = "轻点步进、长按加速连发，或拖出按钮边界安全取消",
        ja = "タップ、長押し連打、または枠外ドラッグでキャンセル可能",
        ko = "탭, 길게 눌러 자동 반복, 또는 영역 밖 드래그로 취소 가능"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var count by remember { mutableIntStateOf(3) }
    var wrapCount by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = "LiquidStepper",
            subtitle = l10n(
                en = "Unified `94×32.dp` Liquid Glass stepper capsule with concentric `3.dp` inset halves, Canvas `−`/`+`, drag-cancel safety, long-press auto-repeat, and SwiftUI `onIncrement`/`onDecrement`/`onEditingChanged`.",
                zh = "统一 `94×32.dp` 流体玻璃步进器胶囊，四周 3dp 同心内边距、Canvas 矢量 `−`/`+`、拖出安全取消、长按加速连发与 SwiftUI 步进回调。",
                ja = "`94×32.dp` の流体ガラスステッパー。3dp 同心内枠、Canvas `−`/`+`、ドラッグキャンセル、長押し自動リピート、SwiftUI コールバック対応。",
                ko = "`94×32.dp` 리퀴드 글래스 스테퍼. 3dp 동심 패딩, Canvas `−`/`+`, 드래그 취소, 길게 누르기 자동 반복 및 SwiftUI 콜백 지원."
            ),
            badge = l10n("Inputs", "选择与输入", "入力", "입력")
        )

        StoryPlaygroundShell(isDarkTheme = isDarkTheme, showRgbPicker = false, statusText = status) { env ->
            Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidStepper(
                        value = count,
                        onValueChange = { count = it },
                        valueRange = 0..10,
                        onIncrement = { status = "Incremented → $count" },
                        onDecrement = { status = "Decremented → $count" },
                        onEditingChanged = { editing -> if (editing) status = "Stepper pressed..." },
                        surfaceStyle = env.surfaceStyle
                    )
                    Text("Clamped (0..10): $count", color = if (env.isDark) Color.White else Color(0xFF111827), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LiquidStepper(
                        value = wrapCount,
                        onValueChange = {
                            wrapCount = it
                            status = "Wrapped → $it"
                        },
                        valueRange = 0..4,
                        wraps = true,
                        surfaceStyle = env.surfaceStyle
                    )
                    Text("Wraps (0..4): $wrapCount", color = if (env.isDark) Color.White else Color(0xFF111827), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        M3ClassDocCard(
            className = "LiquidStepper",
            kind = "Composable",
            signature = "fun LiquidStepper(value, onValueChange, valueRange, step, wraps, autoRepeat, onIncrement, onDecrement, onEditingChanged, ...)",
            description = "Matches SwiftUI `Stepper` semantics: fires on clean release inside bounds (dragging >12dp away cancels safely), auto-repeats smoothly on hold (`450ms` delay → `110ms` → `65ms` fast tier), and dispatches `Increase`/`Decrease` sensory feedback.",
            parameters = listOf(
                ParamItem("value / valueRange", "Int / IntRange", "Int.MIN..Int.MAX", "Current integer value and valid bounds."),
                ParamItem("step / wraps", "Int / Boolean", "1 / false", "Step delta and optional wrap-around at bounds."),
                ParamItem("autoRepeat", "Boolean", "true", "Enables accelerated hold-to-repeat."),
                ParamItem("onIncrement / onDecrement", "(() -> Unit)?", "null", "SwiftUI-style directional step callbacks."),
                ParamItem("onEditingChanged", "((Boolean) -> Unit)?", "null", "Fires `true` on press start and `false` on release/cancel.")
            ),
            codeExample = """
LiquidStepper(
    value = quantity,
    onValueChange = { quantity = it },
    valueRange = 0..10,
    onIncrement = { log("plus") },
    onDecrement = { log("minus") },
    onEditingChanged = { editing -> isEditing = editing }
)
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidStepperColors & LiquidStepperDimensions",
            kind = "Data Classes",
            signature = "LiquidStepperDefaults.colors(...) · dimensions(...)",
            description = "Companion palette and concentric geometry configuration for `LiquidStepper`.",
            parameters = listOf(
                ParamItem("LiquidStepperColors", "Data Class", "LiquidStepperDefaults.colors()", "Glass `surfaceColor`, `borderColor`, `dividerColor`, `symbolColor`, and `disabledSymbolColor`."),
                ParamItem("LiquidStepperDimensions", "Data Class", "94×32.dp", "Capsule width/height, uniform `3.dp` concentric padding (`R_outer 16dp → R_inner 13dp`), symbol size, and center divider.")
            )
        )
    }
}
