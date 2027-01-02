package io.github.opalusui.stories

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidRenderQuality
import io.github.opalusui.opalus.ui.liquid.foundation.LocalLiquidRenderQuality
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import io.github.opalusui.i18n.DocsLanguage
import io.github.opalusui.DocsSlider
import io.github.opalusui.i18n.LocalDocsLanguage
import io.github.opalusui.i18n.l10n
import io.github.opalusui.i18n.pick
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidBackdropBox
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidColorSchemeDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassOptics
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.ProvideLiquidBackdrop
import kotlin.math.roundToInt

private enum class StoryAccentPreset(val label: String, val color: Color) {
    BLUE("Blue", Color(0xFF0A84FF)),
    PURPLE("Purple", Color(0xFFBF5AF2)),
    PINK("Pink", Color(0xFFFF375F)),
    GREEN("Green", Color(0xFF30D158)),
    ORANGE("Orange", Color(0xFFFF9F0A)),
    CYAN("Cyan", Color(0xFF32ADE6));

    fun localizedLabel(lang: DocsLanguage): String = when (this) {
        BLUE -> lang.pick("Blue", "蓝", "青", "블루")
        PURPLE -> lang.pick("Purple", "紫", "紫", "퍼플")
        PINK -> lang.pick("Pink", "粉", "ピンク", "핑크")
        GREEN -> lang.pick("Green", "绿", "緑", "그린")
        ORANGE -> lang.pick("Orange", "橙", "オレンジ", "오렌지")
        CYAN -> lang.pick("Cyan", "青", "シアン", "시안")
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoryPlaygroundShell(
    isDarkTheme: Boolean,
    statusText: String? = null,
    showRgbPicker: Boolean = true,
    content: @Composable ColumnScope.(StoryEnvironment) -> Unit
) {
    val lang = LocalDocsLanguage.current
    var bgPreset by remember(isDarkTheme) {
        mutableStateOf(if (isDarkTheme) StoryBackdropPreset.VIBRANT else StoryBackdropPreset.MESH)
    }
    var accentR by remember { mutableFloatStateOf(10f) }
    var accentG by remember { mutableFloatStateOf(132f) }
    var accentB by remember { mutableFloatStateOf(255f) }
    var reduceTransparency by remember { mutableStateOf(false) }
    var increaseContrast by remember { mutableStateOf(false) }
    val solidMode = LocalLiquidRenderQuality.current == LiquidRenderQuality.Solid
    var customOpticsEnabled by remember { mutableStateOf(false) }
    var surfaceOpacity by remember { mutableFloatStateOf(0.24f) }
    var blurDp by remember { mutableFloatStateOf(8f) }
    var refractHeightDp by remember { mutableFloatStateOf(14f) }
    var refractAmountDp by remember { mutableFloatStateOf(16f) }
    var highlightAlpha by remember { mutableFloatStateOf(0.48f) }
    var shadowAlpha by remember { mutableFloatStateOf(0.14f) }
    var chromaticAberration by remember { mutableStateOf(true) }
    var adaptiveLuminance by remember { mutableStateOf(true) }

    val glassIsDark = when (bgPreset) {
        StoryBackdropPreset.NIGHT, StoryBackdropPreset.VIBRANT -> true
        StoryBackdropPreset.MESH -> false // Mesh is a bright pastel backdrop -> auto-adapt to light glass + dark text
        StoryBackdropPreset.MINIMAL -> isDarkTheme
    }
    val activeAccent = Color(
        red = (accentR / 255f).coerceIn(0f, 1f),
        green = (accentG / 255f).coerceIn(0f, 1f),
        blue = (accentB / 255f).coerceIn(0f, 1f)
    )
    val hexAccent = buildString {
        append("#")
        listOf(accentR.roundToInt(), accentG.roundToInt(), accentB.roundToInt()).forEach { v ->
            val h = v.coerceIn(0, 255).toString(16).uppercase()
            if (h.length == 1) append('0')
            append(h)
        }
    }

    val toolbarBackdrop = if (LocalLiquidRenderQuality.current.usesBackdrop) rememberLayerBackdrop() else null

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (toolbarBackdrop != null) Modifier.layerBackdrop(toolbarBackdrop) else Modifier),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            l10n("Backdrop:", "背景:", "背景:", "배경:"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        StoryBackdropPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = preset == bgPreset,
                                onClick = { bgPreset = preset },
                                label = { Text(preset.localizedLabel(lang)) }
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            l10n("Reduce Transparency", "降低透明度", "透明度を下げる", "투명도 줄이기"),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Switch(checked = reduceTransparency, onCheckedChange = { reduceTransparency = it })
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            l10n("Increase Contrast", "增强对比度", "コントラストを上げる", "대비 증가"),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Switch(checked = increaseContrast, onCheckedChange = { increaseContrast = it })
                    }

                    FilterChip(
                        selected = customOpticsEnabled,
                        onClick = { customOpticsEnabled = !customOpticsEnabled },
                        leadingIcon = if (customOpticsEnabled) {
                            {
                                val checkColor = MaterialTheme.colorScheme.onSecondaryContainer
                                Canvas(Modifier.size(14.dp)) {
                                    val stroke = 2.dp.toPx()
                                    drawLine(checkColor, Offset(size.width * 0.14f, size.height * 0.54f), Offset(size.width * 0.42f, size.height * 0.82f), stroke, StrokeCap.Round)
                                    drawLine(checkColor, Offset(size.width * 0.42f, size.height * 0.82f), Offset(size.width * 0.88f, size.height * 0.20f), stroke, StrokeCap.Round)
                                }
                            }
                        } else null,
                        label = {
                            Text(l10n("Optics Tuner", "光学调参", "光学チューナー", "광학 튜너"))
                        }
                    )
                }

                if (customOpticsEnabled) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${l10n("Alpha", "不透明", "透過", "투명")} ${(surfaceOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(74.dp))
                            DocsSlider(value = surfaceOpacity, onValueChange = { surfaceOpacity = it }, valueRange = 0f..0.80f, modifier = Modifier.width(108.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${l10n("Blur", "磨砂", "ぼかし", "블러")} ${blurDp.roundToInt()}dp", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(74.dp))
                            DocsSlider(value = blurDp, onValueChange = { blurDp = it }, valueRange = 0f..24f, modifier = Modifier.width(108.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${l10n("RefrH", "折射高", "屈折高", "굴절높이")} ${refractHeightDp.roundToInt()}dp", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(82.dp))
                            DocsSlider(value = refractHeightDp, onValueChange = { refractHeightDp = it }, valueRange = 0f..36f, modifier = Modifier.width(108.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${l10n("RefrAmt", "折射度", "屈折量", "굴절강도")} ${refractAmountDp.roundToInt()}dp", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(84.dp))
                            DocsSlider(value = refractAmountDp, onValueChange = { refractAmountDp = it }, valueRange = 0f..44f, modifier = Modifier.width(108.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${l10n("Rim", "高光边", "縁光", "테두리광")} ${(highlightAlpha * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(78.dp))
                            DocsSlider(value = highlightAlpha, onValueChange = { highlightAlpha = it }, valueRange = 0f..1f, modifier = Modifier.width(108.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${l10n("Shadow", "阴影", "影", "그림자")} ${(shadowAlpha * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(78.dp))
                            DocsSlider(value = shadowAlpha, onValueChange = { shadowAlpha = it }, valueRange = 0f..0.60f, modifier = Modifier.width(108.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(l10n("Chromatic", "色散", "色収差", "색수차"), style = MaterialTheme.typography.labelSmall)
                            Switch(checked = chromaticAberration, onCheckedChange = { chromaticAberration = it })
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(l10n("Adaptive Lum", "明暗自适应", "明暗適応", "명암 적응"), style = MaterialTheme.typography.labelSmall)
                            Switch(checked = adaptiveLuminance, onCheckedChange = { adaptiveLuminance = it })
                        }
                    }
                }

                if (showRgbPicker) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                l10n("Tint RGB:", "主题色 RGB:", "ティント RGB:", "틴트 RGB:"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(activeAccent)
                            )
                            Text(hexAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        }
                        StoryAccentPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    accentR = preset.color.red * 255f
                                    accentG = preset.color.green * 255f
                                    accentB = preset.color.blue * 255f
                                },
                                label = { Text(preset.localizedLabel(lang)) }
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("R ${accentR.roundToInt()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(36.dp))
                            DocsSlider(value = accentR, onValueChange = { accentR = it }, valueRange = 0f..255f, modifier = Modifier.width(115.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("G ${accentG.roundToInt()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(36.dp))
                            DocsSlider(value = accentG, onValueChange = { accentG = it }, valueRange = 0f..255f, modifier = Modifier.width(115.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("B ${accentB.roundToInt()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(36.dp))
                            DocsSlider(value = accentB, onValueChange = { accentB = it }, valueRange = 0f..255f, modifier = Modifier.width(115.dp))
                        }
                    }
                }

                if (statusText != null) {
                    Text(
                        text = "${l10n("Live Event", "实时事件", "ライブイベント", "실시간 이벤트")}: $statusText",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        val resolvedOpticsOverride = if (customOpticsEnabled) {
            LiquidGlassOptics(
                blurRadius = blurDp.dp,
                refractionHeight = refractHeightDp.dp,
                refractionAmount = refractAmountDp.dp,
                depthEffect = true,
                chromaticAberration = chromaticAberration,
                adaptiveLuminance = adaptiveLuminance,
                highlightAlpha = highlightAlpha,
                shadowAlpha = shadowAlpha,
                surfaceAlpha = surfaceOpacity
            )
        } else {
            null
        }

        DisableSelection {
            LiquidTheme(
                isDark = glassIsDark,
                colorScheme = if (glassIsDark) {
                    LiquidColorSchemeDefaults.dark(accent = activeAccent)
                } else {
                    LiquidColorSchemeDefaults.light(accent = activeAccent)
                },
                accessibility = LiquidAccessibility(
                    reduceTransparency = reduceTransparency,
                    increaseContrast = increaseContrast
                ),
                glassOpticsOverride = resolvedOpticsOverride
            ) {
                LiquidBackdropBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp)),
                    background = {
                        StoryWallpaper(
                            preset = bgPreset,
                            isDarkTheme = isDarkTheme,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                ) { backdrop ->
                    val fullBackdrop = if (toolbarBackdrop != null) rememberCombinedBackdrop(toolbarBackdrop, backdrop) else backdrop
                    ProvideLiquidBackdrop(fullBackdrop) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            content(
                                StoryEnvironment(
                                    isDark = glassIsDark,
                                    accent = activeAccent,
                                    reduceTransparency = reduceTransparency,
                                    increaseContrast = increaseContrast,
                                    isSolid = solidMode,
                                    surfaceStyle = if (solidMode) LiquidGlassDefaults.solid(isDark = glassIsDark) else null,
                                    backdrop = fullBackdrop
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
