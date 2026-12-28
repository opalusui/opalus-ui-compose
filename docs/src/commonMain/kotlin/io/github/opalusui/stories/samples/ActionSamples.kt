package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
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
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballContainer
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballDefaults
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonBorderShape
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonRepeatBehavior
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonRole
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonSize
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidControlGroup
import io.github.opalusui.opalus.ui.liquid.controls.LiquidIconButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSlider
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.liquidMetaball
import io.github.opalusui.opalus.ui.liquid.rememberLiquidMetaballGroupState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidButtonSample(shell: SampleShell) {
    val defaultStatus = l10n(
        en = "Hover, press, hold, or pull any button",
        zh = "悬停、按下、长按或拖拽任意按钮体验流体交互",
        ja = "ボタンのホバー・押下・長押し・引っ張りを体験",
        ko = "버튼을 호버, 클릭, 길게 누르거나 드래그해 보세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var repeatTicks by remember { mutableIntStateOf(0) }
    shell(status) { env ->
        Text(
            l10n("Styles + Live RGB Tint", "6 种按钮样式 + 实时 RGB 主题色", "スタイル + リアルタイム RGB ティント", "스타일 + 실시간 RGB 틴트"),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (env.isDark) Color.White else Color(0xFF0F172A)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            LiquidButton(onClick = { status = "Glass" }, style = LiquidButtonStyle.Glass) { Text("Glass", fontWeight = FontWeight.SemiBold) }
            LiquidButton(onClick = { status = "Glass + tint" }, style = LiquidButtonStyle.Glass, tint = env.accent) { Text("Glass Tinted", fontWeight = FontWeight.SemiBold) }
            LiquidButton(onClick = { status = "GlassProminent" }, style = LiquidButtonStyle.GlassProminent, tint = env.accent) { Text("Prominent", fontWeight = FontWeight.SemiBold) }
            LiquidButton(onClick = { status = "Tinted" }, style = LiquidButtonStyle.Tinted, tint = env.accent) { Text("Tinted", fontWeight = FontWeight.SemiBold) }
            LiquidButton(onClick = { status = "Clear" }, style = LiquidButtonStyle.Clear, tint = env.accent) { Text("Clear", fontWeight = FontWeight.SemiBold) }
            LiquidButton(onClick = { status = "Secondary" }, style = LiquidButtonStyle.Secondary) { Text("Secondary", fontWeight = FontWeight.SemiBold) }
            LiquidButton(onClick = { status = "Solid (100%)" }, style = LiquidButtonStyle.Solid) { Text("Solid", fontWeight = FontWeight.SemiBold) }
            LiquidButton(onClick = { status = "Plain" }, style = LiquidButtonStyle.Plain, tint = env.accent) { Text("Plain", fontWeight = FontWeight.SemiBold) }
        }

        Text(
            l10n("SwiftUI ButtonRole, ControlSize, BorderShape & RepeatBehavior", "语义角色、尺寸档位、形状与长按连发", "ButtonRole・サイズ・枠形状・長押し連打", "ButtonRole, 크기, 테두리 모양 및 반복"),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (env.isDark) Color.White else Color(0xFF0F172A)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            LiquidButton(onClick = { status = "Role.Confirm" }, role = LiquidButtonRole.Confirm) { Text("Confirm", fontWeight = FontWeight.SemiBold) }
            LiquidButton(onClick = { status = "Role.Destructive" }, style = LiquidButtonStyle.GlassProminent, role = LiquidButtonRole.Destructive) { Text("Delete", fontWeight = FontWeight.SemiBold) }
            LiquidButton(onClick = { status = "Role.Cancel" }, role = LiquidButtonRole.Cancel) { Text("Cancel", fontWeight = FontWeight.Medium) }
            LiquidButton(onClick = { status = "Mini" }, size = LiquidButtonSize.Mini) { Text("Mini", fontSize = 11.sp) }
            LiquidButton(onClick = { status = "Small" }, size = LiquidButtonSize.Small) { Text("Small", fontSize = 12.sp) }
            LiquidButton(onClick = { status = "Large" }, size = LiquidButtonSize.Large) { Text("Large", fontWeight = FontWeight.SemiBold) }
            LiquidButton(onClick = { status = "RoundedRectangle(14.dp)" }, borderShape = LiquidButtonBorderShape.RoundedRectangle(14.dp), tint = env.accent) {
                Text("Rounded", fontWeight = FontWeight.SemiBold)
            }
            LiquidButton(
                onClick = {
                    repeatTicks++
                    status = "Hold Repeat ticks = $repeatTicks"
                },
                repeatBehavior = LiquidButtonRepeatBehavior.Enabled,
                tint = env.accent
            ) {
                Text("Hold Repeat ($repeatTicks)", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidIconButtonSample(part: StoryPart? = null, shell: SampleShell) {
    val defaultStatus = l10n(
        en = "Tap an orb or drag Fusion Gap to test Metaball merge",
        zh = "点击图标球或拖动间距滑块，测试流体融球拉丝融合",
        ja = "アイコン球をタップ、または間隔をドラッグしてメタボール融合を確認",
        ko = "아이콘 오브를 탭하거나 간격을 조절해 메타볼 융합을 테스트하세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var fusionGap by remember { mutableFloatStateOf(20f) }
    shell(status) { env ->
        if (part == null || part == StoryPart.Icons) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                LiquidIconButton(onClick = { status = "Glass Orb +" }, style = if (env.isSolid) LiquidButtonStyle.Solid else LiquidButtonStyle.Glass) { Text("+", fontSize = 22.sp) }
                LiquidIconButton(onClick = { status = "Prominent Orb" }, style = if (env.isSolid) LiquidButtonStyle.Solid else LiquidButtonStyle.GlassProminent, tint = env.accent) { Text("✦", fontSize = 20.sp) }
                LiquidIconButton(onClick = { status = "Tinted Orb" }, style = LiquidButtonStyle.Tinted, tint = env.accent) { Text("♥", fontSize = 18.sp) }
                LiquidIconButton(onClick = { status = "Destructive Orb" }, role = LiquidButtonRole.Destructive) { Text("×", fontSize = 22.sp) }
                LiquidIconButton(onClick = { status = "Clear Orb" }, style = LiquidButtonStyle.Clear, tint = env.accent) { Text("★", fontSize = 18.sp) }
            }
        }

        if (part == null || part == StoryPart.Fusion) {
            val groupState = rememberLiquidMetaballGroupState(
                spacing = 16.dp,
                physics = LiquidMetaballDefaults.physics(bridgeStrength = 0.70f),
                colors = LiquidMetaballDefaults.colors(
                    isDark = env.isDark,
                    surfaceColor = if (env.reduceTransparency) {
                        if (!env.isDark) Color(0xFFF2F2F7) else Color(0xFF2C2C2E)
                    } else {
                        if (!env.isDark) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.24f)
                    }
                )
            )
            LiquidMetaballContainer(state = groupState, backdrop = env.backdrop, modifier = Modifier.padding(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LiquidButton(
                        onClick = { status = "Metaball: Compose" },
                        modifier = Modifier.liquidMetaball(state = groupState, key = "ic_compose", unionId = "iconCluster")
                    ) { Text("Compose", fontWeight = FontWeight.SemiBold) }
                    Spacer(Modifier.width(fusionGap.dp))
                    LiquidIconButton(
                        onClick = { status = "Metaball: Orb" },
                        modifier = Modifier.liquidMetaball(state = groupState, key = "ic_orb", unionId = "iconCluster")
                    ) { Text("✦", fontSize = 20.sp) }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Gap: ${fusionGap.roundToInt()}dp (Merge ≤12 · Break >16)",
                    fontSize = 12.sp,
                    color = if (env.isDark) Color.White else Color(0xFF1F2937),
                    modifier = Modifier.width(210.dp)
                )
                LiquidSlider(value = fusionGap, onValueChange = { fusionGap = it }, valueRange = 0f..40f, modifier = Modifier.width(220.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LiquidControlGroupSample(shell: SampleShell) {
    val defaultStatus = l10n(
        en = "Press any segment inside the unified capsule",
        zh = "按下统一胶囊内的任意分段体验同心按压反馈",
        ja = "カプセル内のセグメントを押して同心ハイライトを体験",
        ko = "캡슐 내부의 각 항목을 눌러 동심원 하이라이트를 체험하세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    shell(status) { env ->
        LiquidControlGroup(
            style = env.surfaceStyle ?: LiquidGlassDefaults.regular(isDark = env.isDark, interactive = true)
        ) {
            Item(onClick = { status = "Copy" }) { Text("Copy", fontSize = 13.sp, fontWeight = FontWeight.Medium) }
            Divider()
            Item(onClick = { status = "Share" }) { Text("Share", fontSize = 13.sp, fontWeight = FontWeight.Medium) }
            Divider()
            Item(onClick = { status = "Pin" }) { Text("Pin", fontSize = 13.sp, fontWeight = FontWeight.Medium) }
        }
    }
}
