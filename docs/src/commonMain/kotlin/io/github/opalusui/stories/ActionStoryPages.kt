package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.opalusui.M3ClassDocCard
import io.github.opalusui.M3SectionHeader
import io.github.opalusui.ParamItem
import io.github.opalusui.i18n.l10n

@Composable
fun LiquidButtonStoryPage(isDarkTheme: Boolean) {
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

        LiquidButtonSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
        }

        M3ClassDocCard(
            className = "LiquidButton",
            kind = "Composable",
            signature = "fun LiquidButton(onClick, style, size, role, tint, borderShape, repeatBehavior, colors, dimensions, optics, physics, content)",
            description = "Full-featured iOS 26 Liquid Glass button with press swell (`1.032x`), hover micro-lift, elastic finger-pull deformation, inertia caustic sheen, and automatic black/white contrast on any RGB tint.",
            parameters = listOf(
                ParamItem("style", "LiquidButtonStyle", "Glass", "Glass, GlassProminent, Secondary, Solid, Clear, Tinted, Plain."),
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
            signature = "LiquidButtonStyle { Glass, GlassProminent, Secondary, Solid, Clear, Tinted, Plain } · LiquidButtonRole { Default, Destructive, Cancel, Confirm } · LiquidButtonSize { Mini..ExtraLarge } · LiquidButtonBorderShape",
            description = "SwiftUI-aligned appearance and semantic role enums for `LiquidButton` and `LiquidIconButton`.",
            parameters = listOf(
                ParamItem("LiquidButtonStyle", "Enum", "Glass", "7 material tiers from translucent Glass and opaque Solid to GlassProminent and borderless Plain."),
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

@Composable
fun LiquidIconButtonStoryPage(isDarkTheme: Boolean) {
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

        LiquidIconButtonSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, content = content)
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

        LiquidControlGroupSample { status, content ->
            StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = status, showRgbPicker = false, content = content)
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
