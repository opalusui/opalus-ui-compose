package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
fun LiquidButtonStoryPage(isDarkTheme: Boolean) {
    val defaultStatus = l10n(
        en = "Hover, press, hold, or pull any button",
        zh = "悬停、按下、长按或拖拽任意按钮体验流体交互",
        ja = "ボタンのホバー・押下・長押し・引っ張りを体験",
        ko = "버튼을 호버, 클릭, 길게 누르거나 드래그해 보세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var repeatTicks by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = "LiquidButton",
            subtitle = l10n(
                en = "SwiftUI-aligned Liquid Glass button with 6 styles, ButtonRole (.confirm/.destructive/.cancel), full RGB .tint(Color) auto-contrast, 5 control sizes, border shapes, hover effect, and hold-to-repeat.",
                zh = "对齐 SwiftUI 的流体玻璃按钮：支持 6 种样式、ButtonRole（确认/危险/取消）、全色域 RGB `.tint(Color)` 自动对比度、5 档尺寸、边框形状与长按连发。",
                ja = "SwiftUI 準拠の流体ガラスボタン。6種のスタイル、ButtonRole、フル RGB 自動コントラスト、5サイズ、枠形状、長押しリピートに対応。",
                ko = "SwiftUI 기준의 리퀴드 글래스 버튼. 6가지 스타일, ButtonRole, 전체 RGB 자동 대비, 5단계 크기, 테두리 모양 및 길게 누르기 반복 지원."
            ),
            badge = l10n("Actions", "操作按钮", "アクション", "액션")
        )

        StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status) { env ->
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

        M3ClassDocCard(
            className = "LiquidButton",
            kind = "Composable",
            signature = "fun LiquidButton(onClick, style, size, role, tint, borderShape, repeatBehavior, colors, dimensions, optics, physics, content)",
            description = "Full-featured iOS 26 Liquid Glass button with press swell (`1.032x`), hover micro-lift, elastic finger-pull deformation, inertia caustic sheen, and automatic black/white contrast on any RGB tint.",
            parameters = listOf(
                ParamItem("style", "LiquidButtonStyle", "Glass", "Glass, GlassProminent, Secondary, Clear, Tinted, Plain."),
                ParamItem("role", "LiquidButtonRole", "Default", "Default, Confirm (prominent), Destructive (red), Cancel (subdued)."),
                ParamItem("tint", "Color", "Color.Unspecified", "Arbitrary RGB Color adapting wash, border, and foreground contrast."),
                ParamItem("size", "LiquidButtonSize", "LocalLiquidControlSize", "Mini, Small, Medium, Large, ExtraLarge."),
                ParamItem("borderShape", "LiquidButtonBorderShape", "Automatic", "Capsule, Circle, or RoundedRectangle(cornerRadius)."),
                ParamItem("repeatBehavior", "LiquidButtonRepeatBehavior", "Automatic", "Enabled triggers 450ms hold-to-repeat at 110ms intervals."),
                ParamItem("physics", "LiquidButtonPhysics", "LiquidButtonDefaults.physics()", "pressedScale, maxPullOffsetDp, maxStretchRatio, spring damping/stiffness.")
            ),
            codeExample = """
LiquidButton(
    onClick = { submit() },
    role = LiquidButtonRole.Confirm,
    tint = Color(0xFFBF5AF2),
    borderShape = LiquidButtonBorderShape.Capsule,
    repeatBehavior = LiquidButtonRepeatBehavior.Automatic
) {
    Text("Continue")
}
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidButtonStyle, Role, Size & BorderShape",
            kind = "Enum / Sealed Class",
            signature = "LiquidButtonStyle { Glass, GlassProminent, Secondary, Clear, Tinted, Plain } · LiquidButtonRole { Default, Destructive, Cancel, Confirm } · LiquidButtonSize { Mini..ExtraLarge } · LiquidButtonBorderShape",
            description = "SwiftUI-aligned appearance and semantic role enums for `LiquidButton` and `LiquidIconButton`.",
            parameters = listOf(
                ParamItem("LiquidButtonStyle", "Enum", "Glass", "6 material tiers from translucent Glass to solid GlassProminent and borderless Plain."),
                ParamItem("LiquidButtonRole", "Enum", "Default", "`Confirm` promotes to prominent; `Destructive` uses system red; `Cancel` subdues weight."),
                ParamItem("LiquidButtonSize", "Enum", "Medium", "5 tiers (`Mini`, `Small`, `Medium`, `Large`, `ExtraLarge`) synced with `LocalLiquidControlSize`."),
                ParamItem("LiquidButtonBorderShape", "Sealed Class", "Automatic", "`Automatic`, `Capsule`, `Circle`, or `RoundedRectangle(cornerRadius)`."),
                ParamItem("LiquidButtonRepeatBehavior", "Enum", "Automatic", "`Enabled` repeats `onClick` while held after 450ms at 110ms intervals.")
            )
        )

        M3ClassDocCard(
            className = "LiquidButtonColors, Dimensions, Optics & Physics",
            kind = "Data Classes",
            signature = "LiquidButtonDefaults.colors(...) · dimensions(...) · optics(...) · physics(...)",
            description = "Granular visual and fluid-physics configuration objects for `LiquidButton`.",
            parameters = listOf(
                ParamItem("LiquidButtonColors", "Data Class", "LiquidButtonDefaults.colors()", "Surface, content, border, prominent, secondary, clear, and tinted color tokens."),
                ParamItem("LiquidButtonDimensions", "Data Class", "LiquidButtonDefaults.dimensions()", "Minimum height (`44.dp` Medium) and horizontal/vertical content padding."),
                ParamItem("LiquidButtonOptics", "Data Class", "LiquidButtonDefaults.optics()", "Blur radius, refraction height/amount, highlight alpha, shadow, and border width."),
                ParamItem("LiquidButtonPhysics", "Data Class", "LiquidButtonDefaults.physics()", "`pressedScale` (`1.032f`), `maxPullOffsetDp` (`1.8f`), `maxStretchRatio` (`0.045f`), and spring damping/stiffness.")
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidIconButtonStoryPage(isDarkTheme: Boolean) {
    val defaultStatus = l10n(
        en = "Tap an orb or drag Fusion Gap to test Metaball merge",
        zh = "点击图标球或拖动间距滑块，测试流体融球拉丝融合",
        ja = "アイコン球をタップ、または間隔をドラッグしてメタボール融合を確認",
        ko = "아이콘 오브를 탭하거나 간격을 조절해 메타볼 융합을 테스트하세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }
    var fusionGap by remember { mutableFloatStateOf(20f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = l10n("LiquidIconButton & Metaball Fusion", "LiquidIconButton 与流体融球", "LiquidIconButton とメタボール融合", "LiquidIconButton 및 메타볼 융합"),
            subtitle = l10n(
                en = "Circular Liquid Glass icon orbs supporting styles, roles, arbitrary RGB tint, and seamless `Modifier.liquidMetaball` merging beside buttons or tab bars.",
                zh = "圆形流体玻璃图标按钮，支持全样式、语义角色、任意 RGB 主题色，并可通过 `Modifier.liquidMetaball` 与相邻按钮无缝融球。",
                ja = "円形の流体ガラスアイコンボタン。スタイル・ロール・RGB ティント対応に加え、`Modifier.liquidMetaball` で隣接ボタンとシームレスに融合。",
                ko = "원형 리퀴드 글래스 아이콘 버튼. 스타일, 역할, 임의 RGB 틴트를 지원하며 `Modifier.liquidMetaball`로 인접 버튼과 자연스럽게 융합됩니다."
            ),
            badge = l10n("Actions", "操作按钮", "アクション", "액션")
        )

        StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status) { env ->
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

        M3ClassDocCard(
            className = "LiquidIconButton",
            kind = "Composable",
            signature = "fun LiquidIconButton(onClick, style, role, tint, shape, size, backdrop, colors, optics, physics, content)",
            description = "Compact circular Liquid Glass action orb that automatically hands off its geometry to `LiquidMetaballContainer` when `Modifier.liquidMetaball(...)` is attached.",
            parameters = listOf(
                ParamItem("size", "Dp", "44.dp", "Diameter of the circular orb."),
                ParamItem("shape", "Shape", "CircleShape", "Defaults to CircleShape; supports RoundedCornerShape too."),
                ParamItem("style / role / tint", "Style / Role / Color", "Glass / Default / Unspecified", "Same SwiftUI adaptation matrix as `LiquidButton`.")
            ),
            codeExample = """
LiquidIconButton(
    onClick = { compose() },
    style = LiquidButtonStyle.GlassProminent,
    tint = Color(0xFF0A84FF),
    modifier = Modifier.liquidMetaball(state = groupState, key = "orb")
) {
    Text("✦")
}
            """.trimIndent()
        )
    }
}

@Composable
fun LiquidControlGroupStoryPage(isDarkTheme: Boolean) {
    val defaultStatus = l10n(
        en = "Press any segment inside the unified capsule",
        zh = "按下统一胶囊内的任意分段体验同心按压反馈",
        ja = "カプセル内のセグメントを押して同心ハイライトを体験",
        ko = "캡슐 내부의 각 항목을 눌러 동심원 하이라이트를 체험하세요"
    )
    var status by remember(defaultStatus) { mutableStateOf(defaultStatus) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = "LiquidControlGroup",
            subtitle = l10n(
                en = "Unified Liquid Glass action capsule aligned with SwiftUI `ControlGroup`. Features uniform concentric 3dp padding (`R_outer 22dp → R_inner 19dp`) and whole-capsule micro-swell.",
                zh = "对齐 SwiftUI `ControlGroup` 的组合玻璃胶囊，严格采用四周等距 3dp 同心内边距（`R_outer 22dp → R_inner 19dp`）与整体微胀动效。",
                ja = "SwiftUI `ControlGroup` 準拠のアクションカプセル。均一な 3dp 同心パディングとカプセル全体の微膨張モーションを搭載。",
                ko = "SwiftUI `ControlGroup`에 맞춘 통합 글래스 캡슐. 균일한 3dp 동심 패딩과 전체 캡슐 미세 팽창 모션을 제공합니다."
            ),
            badge = l10n("Actions", "操作按钮", "アクション", "액션")
        )

        StoryPlaygroundShell(isDarkTheme = isDarkTheme, showRgbPicker = false, statusText = status) { env ->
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

        M3ClassDocCard(
            className = "LiquidControlGroup",
            kind = "Composable",
            signature = "fun LiquidControlGroup(modifier, backdrop, shape, style, contentColor, dividerColor, dimensions, physics, content)",
            description = "Groups related actions into a single floating glass capsule separated by `20.dp` inset hairlines. Uniform 4-side padding keeps pressed inner pill arcs strictly concentric with the outer capsule.",
            parameters = listOf(
                ParamItem("dimensions", "LiquidControlGroupDimensions", "height=44.dp, padding=3.dp", "Controls outer height, uniform concentric inset, item padding, and divider sizing."),
                ParamItem("Item(onClick)", "LiquidControlGroupScope", "—", "Interactive segment with concentric inset pill highlight."),
                ParamItem("Divider()", "LiquidControlGroupScope", "—", "Hairline separator between adjacent items.")
            ),
            codeExample = """
LiquidControlGroup {
    Item(onClick = { copy() }) { Text("Copy") }
    Divider()
    Item(onClick = { share() }) { Text("Share") }
    Divider()
    Item(onClick = { pin() }) { Text("Pin") }
}
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidControlGroupScope & LiquidControlGroupDimensions",
            kind = "Scope / Data Class",
            signature = "interface LiquidControlGroupScope { Item(onClick, enabled, content); Divider() } / data class LiquidControlGroupDimensions(height, horizontalPadding, itemHorizontalPadding, dividerHeight, dividerThickness)",
            description = "DSL receiver scope and concentric geometry config for `LiquidControlGroup`.",
            parameters = listOf(
                ParamItem("Item(onClick, enabled, content)", "Composable DSL", "—", "Interactive segment clipped to `R_inner = R_outer - 3dp` with press highlight."),
                ParamItem("Divider()", "Composable DSL", "—", "Centered vertical hairline divider (`20.dp` tall, `0.6.dp` thick)."),
                ParamItem("LiquidControlGroupDimensions", "Data Class", "height=44.dp, padding=3.dp", "Controls outer height, uniform concentric padding, and divider sizing.")
            )
        )
    }
}
