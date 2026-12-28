package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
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
import io.github.opalusui.i18n.l10n
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSegmentedControl
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSlider
import io.github.opalusui.opalus.ui.liquid.controls.LiquidStepper
import io.github.opalusui.opalus.ui.liquid.controls.LiquidToggle
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidToggleSample(shell: SampleShell) {
    val defaultStatus = l10n(
        en = "Tap or drag the toggle to feel droplet inertia",
        zh = "轻点或左右拖动开关，感受液滴折射与弹簧惯性",
        ja = "タップまたはドラッグして液滴の屈折と慣性を体感",
        ko = "토글을 탭하거나 드래그하여 액적 굴절과 관성을 체험하세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var checkedA by remember { mutableStateOf(true) }
    var checkedB by remember { mutableStateOf(false) }
    shell(status) { env ->
        FlowRow(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalArrangement = Arrangement.spacedBy(16.dp), itemVerticalAlignment = Alignment.CenterVertically) {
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidSliderSample(shell: SampleShell) {
    val defaultStatus = l10n(
        en = "Drag continuous or stepped slider",
        zh = "拖动连续滑块或分段刻度滑块体验水滴折射",
        ja = "連続・ステップ付きスライダーをドラッグして体験",
        ko = "연속 또는 단계형 슬라이더를 드래그해 보세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var continuous by remember { mutableFloatStateOf(0.55f) }
    var stepped by remember { mutableFloatStateOf(0.5f) }
    shell(status) { env ->
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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

            FlowRow(itemVerticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidSegmentedControlSample(shell: SampleShell) {
    val defaultStatus = l10n(
        en = "Tap or slide across segments",
        zh = "点击或在分段之间滑动，体验透明水滴透镜与零抖动文字",
        ja = "タップまたはスライドで透明レンズと滑らかな切替を体験",
        ko = "세그먼트를 탭하거나 슬라이드하여 투명 렌즈 전환을 체험하세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var periodIdx by remember { mutableIntStateOf(1) }
    var mediaIdx by remember { mutableIntStateOf(0) }
    shell(status) { env ->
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidStepperSample(shell: SampleShell) {
    val defaultStatus = l10n(
        en = "Tap, hold to auto-repeat, or drag off to cancel",
        zh = "轻点步进、长按加速连发，或拖出按钮边界安全取消",
        ja = "タップ、長押し連打、または枠外ドラッグでキャンセル可能",
        ko = "탭, 길게 눌러 자동 반복, 또는 영역 밖 드래그로 취소 가능"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var count by remember { mutableIntStateOf(3) }
    var wrapCount by remember { mutableIntStateOf(0) }
    shell(status) { env ->
        FlowRow(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalArrangement = Arrangement.spacedBy(16.dp), itemVerticalAlignment = Alignment.CenterVertically) {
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
}
