package io.github.opalusui

import io.github.opalusui.i18n.DocsLanguage
import io.github.opalusui.i18n.pick
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.text.font.FontFamily
import opalus_ui.docs.generated.resources.Res
import opalus_ui.docs.generated.resources.demo_cjk
import org.jetbrains.compose.resources.Font
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.opalusui.opalus.ui.liquid.controls.*
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidBackdropBox
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.ProvideLiquidBackdrop
import io.github.opalusui.opalus.ui.surface.SurfaceHost
import io.github.opalusui.opalus.ui.surface.useSurface
import kotlinx.coroutines.launch

private enum class LiveBackground(val key: String, val dark: Boolean) {
    MESH("mesh", false), DARK_GRADIENT("dark-gradient", true), DARK_SOLID("dark-solid", true),
    LIGHT_GRADIENT("light-gradient", false), LIGHT_SOLID("light-solid", false);

    fun label(lang: DocsLanguage) = when (this) {
        MESH -> lang.pick("Color", "彩色", "カラー", "컬러")
        DARK_GRADIENT -> lang.pick("Dark gradient", "暗色渐变", "暗いグラデーション", "어두운 그라데이션")
        DARK_SOLID -> lang.pick("Dark", "暗色纯色", "ダーク", "어두운 단색")
        LIGHT_GRADIENT -> lang.pick("Light gradient", "白色渐变", "明るいグラデーション", "밝은 그라데이션")
        LIGHT_SOLID -> lang.pick("White", "纯白", "ホワイト", "흰색")
    }
}

@Composable
fun LiveComposeDemo(id: String?, backgroundKey: String? = null, language: String? = null) {
    val lang = DocsLanguage.entries.find { it.code == language } ?: DocsLanguage.EN
    val family = FontFamily(Font(Res.font.demo_cjk))
    var quality by remember { mutableStateOf(LiquidRenderQuality.Liquid) }
    var selected by remember(backgroundKey) {
        mutableStateOf(LiveBackground.entries.firstOrNull { it.key == backgroundKey } ?: LiveBackground.MESH)
    }
    MaterialTheme(colorScheme = if (selected.dark) darkColorScheme() else lightColorScheme()) {
        if (id != null && id.startsWith("transition")) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                ProvideTextStyle(MaterialTheme.typography.bodyMedium.copy(fontFamily = family)) {
                    TransitionLiveDemo(
                        id = id,
                        lang = lang,
                        isDark = selected.dark,
                        onToggleDark = {
                            selected = if (selected.dark) LiveBackground.LIGHT_SOLID else LiveBackground.DARK_SOLID
                        },
                    )
                }
            }
            return@MaterialTheme
        }
        LiquidTheme(isDark = selected.dark, renderQuality = quality, fontFamily = family) {
            LiquidBackdropBox(
                modifier = Modifier.fillMaxSize(),
                background = { LiveBackgroundSurface(selected, Modifier.matchParentSize()) }
            ) { backdrop ->
                ProvideLiquidBackdrop(backdrop) {
                    SurfaceHost {
                        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                            ProvideTextStyle(MaterialTheme.typography.bodyMedium.copy(fontFamily = family)) {
                                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(Modifier.selectableGroup().padding(top = 4.dp)) {
                                        LiquidRenderQuality.entries.forEach { mode ->
                                            val active = mode == quality
                                            val label = when (mode) {
                                                LiquidRenderQuality.Liquid -> lang.pick("Liquid", "流体", "リキッド", "리퀴드")
                                                LiquidRenderQuality.Frosted -> lang.pick("Frosted", "磨砂", "すりガラス", "반투명")
                                                LiquidRenderQuality.Solid -> lang.pick("Solid", "纯色", "単色", "단색")
                                            }
                                            Text(label, modifier = Modifier.clip(CircleShape)
                                                .background(LocalContentColor.current.copy(alpha = if (active) 0.18f else 0.04f))
                                                .selectable(active, role = Role.RadioButton) { quality = mode }
                                                .padding(horizontal = 14.dp, vertical = 10.dp))
                                        }
                                    }
                                    Row(
                                        Modifier.selectableGroup(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(selected.label(lang), modifier = Modifier.weight(1f, fill = false), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                        LiveBackground.entries.forEach { option ->
                                            val active = selected == option
                                            Box(
                                                Modifier.size(40.dp).clip(CircleShape)
                                                    .selectable(active, role = Role.RadioButton) { selected = option }
                                                    .semantics { contentDescription = option.label(lang) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                val ink = MaterialTheme.colorScheme.onSurface
                                                LiveBackgroundSurface(option, Modifier.size(24.dp).clip(CircleShape)
                                                    .border(if (active) 2.dp else 1.dp, ink.copy(alpha = if (active) 1f else 0.3f), CircleShape))
                                            }
                                        }
                                    }
                                    Column(
                                        Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                        Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                                        Alignment.CenterHorizontally
                                    ) {
                                        DemoContent(id, lang)
                                    }
                                }
                            }

                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveBackgroundSurface(background: LiveBackground, modifier: Modifier) {
    val brush = when (background) {
        LiveBackground.MESH -> Brush.linearGradient(listOf(Color(0xFF67E8F9), Color(0xFFA78BFA), Color(0xFFF9A8D4), Color(0xFFFDE68A)))
        LiveBackground.DARK_GRADIENT -> Brush.linearGradient(listOf(Color(0xFF050816), Color(0xFF172554), Color(0xFF3B0764)))
        LiveBackground.DARK_SOLID -> SolidColor(Color(0xFF10131C))
        LiveBackground.LIGHT_GRADIENT -> Brush.linearGradient(listOf(Color(0xFFF8FAFC), Color(0xFFE0F2FE), Color(0xFFFCE7F3)))
        LiveBackground.LIGHT_SOLID -> SolidColor(Color(0xFFFFFFFF))
    }
    Box(modifier.background(brush))
}

@Composable
internal fun DemoContent(id: String?, lang: DocsLanguage) {
    when (id) {
        "stepper" -> {
            var value by remember { mutableIntStateOf(2) }
            LiquidStepper(value, { value = it }, valueRange = 0..10)
            Text(lang.pick("Value: $value", "数值：$value", "値：$value", "값: $value"))
        }
        "toggle" -> {
            var checked by remember { mutableStateOf(true) }
            LiquidToggle(checked, { checked = it })
            Text(if (checked) lang.pick("On", "开启", "オン", "켜짐") else lang.pick("Off", "关闭", "オフ", "꺼짐"))
        }
        "slider" -> {
            var value by remember { mutableFloatStateOf(0.5f) }
            LiquidSlider(value, { value = it }, Modifier.width(280.dp))
            Text("${(value * 100).toInt()}%")
        }
        "sheet" -> {
            val host = useSurface(); val scope = rememberCoroutineScope()
            var selection by remember { mutableStateOf(lang.pick("Open Sheet", "打开面板", "シートを開く", "시트 열기")) }
            LiquidButton(onClick = { scope.launch { host.showLiquidSheet(title = "LiquidSheet") { dismiss ->
                LiquidList((1..4).map { index -> LiquidListRow(lang.pick("Option $index", "选项 $index", "項目 $index", "항목 $index"), onClick = { selection = lang.pick("Option $index", "选项 $index", "項目 $index", "항목 $index"); dismiss() }) })
            } } }) { Text(selection) }
        }
        null, "button" -> {
            var count by remember { mutableIntStateOf(0) }
            LiquidButton(onClick = { count++ }) { Text(lang.pick("Pressed $count times", "点击了 $count 次", "$count 回押しました", "$count 회 클릭")) }
        }
        else -> ComponentDemo(id, lang)
    }
}
