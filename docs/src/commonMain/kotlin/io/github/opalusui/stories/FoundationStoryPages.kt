package io.github.opalusui.stories

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.opalusui.M3ClassDocCard
import io.github.opalusui.M3SectionHeader
import io.github.opalusui.ParamItem
import io.github.opalusui.i18n.l10n
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSegmentedControl
import io.github.opalusui.opalus.ui.liquid.foundation.ConcentricRoundedShape
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidControlSize
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidScrollEdgeStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.liquidScrollEdgeEffect

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidThemeStoryPage(isDarkTheme: Boolean) {
    var controlSizeIdx by remember { mutableIntStateOf(2) }
    val defaultFeedback = l10n(
        en = "Tap a button to observe LiquidSensoryFeedback",
        zh = "点击任意按钮以观察 LiquidSensoryFeedback 触觉回调",
        ja = "ボタンをタップして LiquidSensoryFeedback を確認",
        ko = "버튼을 탭하여 LiquidSensoryFeedback 이벤트를 확인하세요"
    )
    var lastFeedback by remember(defaultFeedback) { mutableStateOf(defaultFeedback) }
    val sizes = LiquidControlSize.entries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = l10n(
                en = "LiquidTheme & LiquidBackdropBox",
                zh = "LiquidTheme 主题与背景容器",
                ja = "LiquidTheme と LiquidBackdropBox",
                ko = "LiquidTheme 및 LiquidBackdropBox"
            ),
            subtitle = l10n(
                en = "Root environment provider for Liquid Glass color tokens, WCAG accessibility overrides, SwiftUI `.controlSize(_:)`, `.sensoryFeedback`, and shared live backdrop sampling.",
                zh = "流体玻璃根环境提供者，统一分发色彩令牌、WCAG 无障碍开关、SwiftUI `.controlSize(_:)`、`.sensoryFeedback` 触觉反馈及实时共享背景采样。",
                ja = "流体ガラスのカラー、WCAG アクセシビリティ、SwiftUI `.controlSize(_:)`、`.sensoryFeedback`、共有ライブ背景サンプリングを提供するルート環境。",
                ko = "리퀴드 글래스 컬러 토큰, WCAG 접근성, SwiftUI `.controlSize(_:)`, `.sensoryFeedback`, 실시간 공유 백드롭 샘플링을 제공하는 루트 환경."
            ),
            badge = l10n("Foundation", "基础架构", "基盤", "기반")
        )

        StoryPlaygroundShell(isDarkTheme = isDarkTheme, statusText = lastFeedback) { env ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("ControlSize:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (env.isDark) Color.White else Color(0xFF111827))
                LiquidSegmentedControl(
                    items = sizes.map { it.name },
                    selectedIndex = controlSizeIdx,
                    onSelectedIndexChange = { controlSizeIdx = it },
                    modifier = Modifier.width(380.dp)
                )
            }

            LiquidTheme(
                isDark = env.isDark,
                colorScheme = LiquidTheme.colorScheme,
                accessibility = LiquidTheme.accessibility,
                controlSize = sizes[controlSizeIdx],
                onSensoryFeedback = { fb -> lastFeedback = "SensoryFeedback.${fb.name}" },
                backdrop = env.backdrop
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidButton(onClick = {}, style = LiquidButtonStyle.Glass) { Text("Inherits ${sizes[controlSizeIdx].name}") }
                    LiquidButton(onClick = {}, style = LiquidButtonStyle.GlassProminent, tint = env.accent) { Text("Primary Action") }
                }
            }
        }

        M3ClassDocCard(
            className = "LiquidTheme",
            kind = "Composable",
            signature = "fun LiquidTheme(isDark, colorScheme, accessibility, controlSize, fontFamily, glassOpticsOverride, onSensoryFeedback, backdrop, renderQuality, content)",
            description = "Provides `LocalLiquidColorScheme`, `LocalLiquidAccessibility`, `LocalLiquidControlSize`, `LocalLiquidSensoryFeedback`, and `LocalLiquidBackdrop` to the entire subtree.",
            parameters = listOf(
                ParamItem("isDark", "Boolean", "isSystemInDarkTheme()", "Switches between light and dark iOS 26 glass optical palettes."),
                ParamItem("colorScheme", "LiquidColorScheme", "LiquidColorSchemeDefaults.light/dark()", "Accent, destructive, success, surface, border, and foreground tokens."),
                ParamItem("accessibility", "LiquidAccessibility", "LiquidAccessibility()", "Enables `reduceTransparency` opaque fallbacks and `increaseContrast` borders."),
                ParamItem("controlSize", "LiquidControlSize", "Regular", "Mini, Small, Regular, Large, or ExtraLarge subtree scale tier."),
                ParamItem("onSensoryFeedback", "(LiquidSensoryFeedback) -> Unit", "{}", "Global haptic hook triggered by controls (Selection, Impact, Increase, Decrease)."),
                ParamItem("backdrop", "Backdrop?", "null", "Optional shared Kyant Backdrop; usually provided automatically by `LiquidBackdropBox`."),
                ParamItem("renderQuality", "LiquidRenderQuality", "Inherited (Ultra)", "Ultra: refraction and fusion. Frosted: half-resolution blur without refraction or fusion, with a translucent fallback. Solid: opaque fills without background sampling. All three keep gesture animations.")
            ),
            codeExample = """
LiquidTheme(
    isDark = true,
    colorScheme = LiquidColorSchemeDefaults.dark(accent = Color(0xFFBF5AF2)),
    controlSize = LiquidControlSize.Regular,
    renderQuality = LiquidRenderQuality.Frosted,
    onSensoryFeedback = { feedback -> triggerPlatformHaptic(feedback) }
) {
    LiquidBackdropBox(background = { MyWallpaper() }) {
        // All child Liquid controls auto-sample the live backdrop
    }
}
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidColorScheme, LiquidAccessibility, LiquidControlSize & LiquidSensoryFeedback",
            kind = "Data Classes / Enums",
            signature = "LiquidColorScheme · LiquidAccessibility(reduceTransparency, increaseContrast) · LiquidControlSize { Mini..ExtraLarge } · LiquidSensoryFeedback",
            description = "Subtree CompositionLocal models provided by `LiquidTheme` and readable via `LiquidTheme.*`.",
            parameters = listOf(
                ParamItem("LiquidColorScheme", "Data Class", "light() / dark()", "Semantic tokens: `accent`, `destructive`, `success`, `glassSurface`, `glassSolidFallback`, `glassBorder`, `onGlass`, `controlTrack`."),
                ParamItem("LiquidAccessibility", "Data Class", "false / false", "`reduceTransparency` switches all glass to solid WCAG fallbacks; `increaseContrast` strengthens borders."),
                ParamItem("LiquidControlSize", "Enum", "Regular", "Mirrors SwiftUI `.controlSize(_:)` across `Mini`, `Small`, `Regular`, `Large`, `ExtraLarge`."),
                ParamItem("LiquidSensoryFeedback", "Enum", "—", "`Selection`, `Impact`, `Increase`, `Decrease`, `Success`, `Warning`, `Error`.")
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidGlassSurfaceStoryPage(isDarkTheme: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = "LiquidGlassSurface",
            subtitle = l10n(
                en = "Core Liquid Glass material container equivalent to SwiftUI `.glassEffect(_:in:)`. Supports Regular, Clear, Clear + Dimming Scrim, Prominent, and Identity variants.",
                zh = "对齐 SwiftUI `.glassEffect(_:in:)` 的核心流体玻璃容器，支持 Regular、Clear、Clear + 暗角遮罩、Prominent 与 Identity 五种材质变体。",
                ja = "SwiftUI `.glassEffect(_:in:)` 相当のコア流体ガラスコンテナ。Regular・Clear・Clear+減光・Prominent・Identity に対応。",
                ko = "SwiftUI `.glassEffect(_:in:)`에 대응하는 핵심 리퀴드 글래스 컨테이너. Regular, Clear, Clear+딤, Prominent, Identity를 지원합니다."
            ),
            badge = l10n("Foundation", "基础架构", "基盤", "기반")
        )

        StoryPlaygroundShell(isDarkTheme = isDarkTheme) { env ->
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassSurface(
                    modifier = Modifier.size(148.dp, 80.dp),
                    shape = RoundedCornerShape(24.dp),
                    style = LiquidGlassDefaults.regular(isDark = env.isDark)
                ) { Text("Regular", fontWeight = FontWeight.SemiBold) }

                LiquidGlassSurface(
                    modifier = Modifier.size(148.dp, 80.dp),
                    shape = RoundedCornerShape(24.dp),
                    style = LiquidGlassDefaults.clear(isDark = env.isDark)
                ) { Text("Clear", fontWeight = FontWeight.SemiBold) }

                LiquidGlassSurface(
                    modifier = Modifier.size(148.dp, 80.dp),
                    shape = RoundedCornerShape(24.dp),
                    style = LiquidGlassDefaults.clear(isDark = env.isDark, dimmingScrim = true),
                    contentColor = Color.White
                ) { Text("Clear + Dim", fontWeight = FontWeight.SemiBold) }

                LiquidGlassSurface(
                    modifier = Modifier.size(148.dp, 80.dp),
                    shape = RoundedCornerShape(24.dp),
                    style = LiquidGlassDefaults.prominent(isDark = env.isDark, accentColor = env.accent),
                    contentColor = Color.White
                ) { Text("Prominent", fontWeight = FontWeight.SemiBold) }

                LiquidGlassSurface(
                    modifier = Modifier.size(148.dp, 80.dp),
                    shape = RoundedCornerShape(24.dp),
                    style = LiquidGlassDefaults.frosted(isDark = env.isDark)
                ) { Text("Frosted", fontWeight = FontWeight.SemiBold) }

                LiquidGlassSurface(
                    modifier = Modifier.size(148.dp, 80.dp),
                    shape = RoundedCornerShape(24.dp),
                    style = LiquidGlassDefaults.solid(isDark = env.isDark)
                ) { Text("Solid (100%)", fontWeight = FontWeight.SemiBold) }

                LiquidGlassSurface(
                    modifier = Modifier.size(148.dp, 80.dp),
                    shape = RoundedCornerShape(24.dp),
                    style = LiquidGlassDefaults.identity()
                ) { Text("Identity", fontWeight = FontWeight.SemiBold, color = if (env.isDark) Color.White else Color.Black) }
            }
        }

        M3ClassDocCard(
            className = "LiquidGlassSurface & LiquidGlassStyle",
            kind = "Composable",
            signature = "fun LiquidGlassSurface(modifier, backdrop, shape, style, contentColor, accessibility, ...)",
            description = "Applies real-time backdrop vibrancy, blur, SDF refraction lens, 45° diagonal specular bevel, top gloss, and automatic WCAG opaque solid fallback when `reduceTransparency = true`.",
            parameters = listOf(
                ParamItem("style", "LiquidGlassStyle", "LiquidGlassDefaults.regular()", "Presets: regular(), clear(dimmingScrim), prominent(accentColor), identity()."),
                ParamItem("shape", "Shape", "Capsule()", "Supports Capsule, CircleShape, RoundedCornerShape, ConcentricRoundedShape."),
                ParamItem("contentColor", "Color", "LocalLiquidColorScheme.current.onGlass", "Provided via LocalContentColor to child composables."),
                ParamItem("solidFallbackColor", "Color", "Color.Unspecified", "Opaque surface color used automatically under Reduce Transparency.")
            ),
            codeExample = """
LiquidGlassSurface(
    modifier = Modifier.size(160.dp, 84.dp),
    shape = RoundedCornerShape(24.dp),
    style = LiquidGlassDefaults.clear(isDark = true, dimmingScrim = true),
    contentColor = Color.White
) {
    Text("Over Rich Media")
}
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidGlassStyle, LiquidGlassOptics & LiquidGlassVariant",
            kind = "Data Classes / Enum",
            signature = "LiquidGlassStyle(variant, surfaceColor, tint, borderColor, optics, interactive, dimmingScrim, solidFallbackColor) · LiquidGlassOptics · LiquidGlassVariant",
            description = "Low-level material and optical lens parameters powering every `LiquidGlassSurface` and control.",
            parameters = listOf(
                ParamItem("LiquidGlassVariant", "Enum", "Regular", "`Regular` (adaptive translucent), `Clear` (high transparency), `Solid` (100% opaque content surface), `Identity` (pass-through)."),
                ParamItem("LiquidGlassOptics", "Data Class", "blur=10.dp, refract=12/10.dp", "Controls `blurRadius`, `refractionHeight`, `refractionAmount`, `depthEffect`, `chromaticAberration`, `highlightAlpha`, `shadow*`, and `borderWidth`."),
                ParamItem("solidFallbackColor", "Color", "Unspecified", "Explicit opaque surface color rendered when `accessibility.reduceTransparency` is enabled.")
            )
        )
    }
}

@Composable
fun LiquidLayoutEffectsStoryPage(isDarkTheme: Boolean) {
    var edgeStyleIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        M3SectionHeader(
            title = l10n(
                en = "ConcentricRoundedShape & ScrollEdgeEffect",
                zh = "同心圆角与滚动边缘溶解",
                ja = "同心角丸とスクロール端エフェクト",
                ko = "동심 모서리 및 스크롤 엣지 효과"
            ),
            subtitle = l10n(
                en = "Mathematical concentric nesting (`R_inner = max(0, R_outer - inset)`) and offscreen DstIn alpha scroll-edge dissolve matching SwiftUI `.scrollEdgeEffectStyle(_:for:)`.",
                zh = "严格数学同心嵌套公式（`R_inner = max(0, R_outer - inset)`）与离屏 DstIn 滚动边缘羽化溶解，完整对齐 SwiftUI `.scrollEdgeEffectStyle(_:for:)`。",
                ja = "数理的な同心ネスト（`R_inner = max(0, R_outer - inset)`）とオフスクリーン DstIn 溶解により SwiftUI `.scrollEdgeEffectStyle(_:for:)` を再現。",
                ko = "수학적 동심 중첩(`R_inner = max(0, R_outer - inset)`)과 오프스크린 DstIn 스크롤 엣지 페이드로 SwiftUI `.scrollEdgeEffectStyle(_:for:)`를 구현."
            ),
            badge = l10n("Foundation", "基础架构", "基盤", "기반")
        )

        StoryPlaygroundShell(isDarkTheme = isDarkTheme, showRgbPicker = false) { env ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                LiquidGlassSurface(
                    modifier = Modifier.size(210.dp, 88.dp),
                    shape = ConcentricRoundedShape(outerCornerRadius = 28.dp, inset = 0.dp),
                    style = LiquidGlassDefaults.regular(isDark = env.isDark)
                ) {
                    Box(Modifier.fillMaxSize().padding(8.dp)) {
                        LiquidGlassSurface(
                            modifier = Modifier.fillMaxSize(),
                            shape = ConcentricRoundedShape(outerCornerRadius = 28.dp, inset = 8.dp),
                            style = LiquidGlassDefaults.clear(isDark = env.isDark)
                        ) {
                            Text("Outer 28dp → Inner 20dp", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Edge Style:", fontWeight = FontWeight.SemiBold, color = if (env.isDark) Color.White else Color(0xFF111827))
                LiquidSegmentedControl(
                    items = listOf("Soft", "Hard", "Hidden"),
                    selectedIndex = edgeStyleIndex,
                    onSelectedIndexChange = { edgeStyleIndex = it },
                    modifier = Modifier.width(220.dp)
                )
            }

            val edgeStyle = when (edgeStyleIndex) {
                1 -> LiquidScrollEdgeStyle.Hard
                2 -> LiquidScrollEdgeStyle.Hidden
                else -> LiquidScrollEdgeStyle.Soft
            }
            Box(modifier = Modifier.fillMaxWidth().height(136.dp).clip(RoundedCornerShape(18.dp))) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .liquidScrollEdgeEffect(style = edgeStyle, extent = 48.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(8) { i ->
                        Text(
                            "Scrollable Row #${i + 1} — descenders (g/y/p) dissolve cleanly without clipping",
                            fontSize = 13.sp,
                            color = if (env.isDark) Color.White.copy(alpha = 0.90f) else Color(0xFF1F2937)
                        )
                    }
                }
                LiquidGlassSurface(
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp).height(26.dp),
                    style = LiquidGlassDefaults.clear(isDark = env.isDark, dimmingScrim = true),
                    contentColor = Color.White
                ) {
                    Text("Floating Bar · ${edgeStyle.name}", fontSize = 11.sp, modifier = Modifier.padding(horizontal = 12.dp))
                }
            }
        }

        M3ClassDocCard(
            className = "ConcentricRoundedShape & liquidScrollEdgeEffect",
            kind = "Shape / Modifier",
            signature = "class ConcentricRoundedShape(outerCornerRadius: Dp, inset: Dp) / Modifier.liquidScrollEdgeEffect(style, edges, extent)",
            description = "`ConcentricRoundedShape` extends `CornerBasedShape` so Kyant's SDF lens works seamlessly on nested containers. `liquidScrollEdgeEffect` uses `CompositingStrategy.Offscreen` + `BlendMode.DstIn` for clean edge dissolution.",
            parameters = listOf(
                ParamItem("outerCornerRadius", "Dp", "—", "Parent container corner radius."),
                ParamItem("inset", "Dp", "—", "Uniform padding distance subtracted from outer radius."),
                ParamItem("style", "LiquidScrollEdgeStyle", "Automatic", "Soft (4-stop smooth fade), Hard (crisp divider), or Hidden."),
                ParamItem("extent", "Dp", "48.dp", "Vertical fade zone depth at enabled edges.")
            ),
            codeExample = """
Box(Modifier.padding(8.dp)) {
    LiquidGlassSurface(
        shape = ConcentricRoundedShape(outerCornerRadius = 28.dp, inset = 8.dp)
    ) { Text("Concentric") }
}
            """.trimIndent()
        )

        M3ClassDocCard(
            className = "LiquidScrollEdgeStyle & LiquidScrollEdges",
            kind = "Enum / Data Class",
            signature = "enum class LiquidScrollEdgeStyle { Automatic, Soft, Hard, Hidden } / data class LiquidScrollEdges(top = true, bottom = true)",
            description = "Companion configuration types for `Modifier.liquidScrollEdgeEffect`.",
            parameters = listOf(
                ParamItem("LiquidScrollEdgeStyle", "Enum", "Automatic", "`Soft` (4-stop smooth alpha dissolve), `Hard` (sharp edge), or `Hidden` (no fade)."),
                ParamItem("LiquidScrollEdges", "Data Class", "top=true, bottom=true", "Selects which vertical scroll edges apply the dissolve mask.")
            )
        )
    }
}
