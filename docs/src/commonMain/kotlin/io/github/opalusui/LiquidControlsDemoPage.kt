package io.github.opalusui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.opalusui.i18n.l10n
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballContainer
import io.github.opalusui.opalus.ui.liquid.LiquidMetaballDefaults
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonDefaults
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonSize
import io.github.opalusui.opalus.ui.liquid.controls.LiquidButtonStyle
import io.github.opalusui.opalus.ui.liquid.controls.LiquidControlGroup
import io.github.opalusui.opalus.ui.liquid.controls.LiquidIconButton
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSegmentedControl
import io.github.opalusui.opalus.ui.liquid.controls.LiquidSlider
import io.github.opalusui.opalus.ui.liquid.controls.LiquidStepper
import io.github.opalusui.opalus.ui.liquid.controls.LiquidToggle
import io.github.opalusui.opalus.ui.liquid.foundation.ConcentricRoundedShape
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidAccessibility
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidBackdropBox
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidColorSchemeDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassDefaults
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidGlassSurface
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidScrollEdgeStyle
import io.github.opalusui.opalus.ui.liquid.foundation.LiquidTheme
import io.github.opalusui.opalus.ui.liquid.foundation.liquidScrollEdgeEffect
import io.github.opalusui.opalus.ui.liquid.liquidMetaball
import io.github.opalusui.opalus.ui.liquid.rememberLiquidMetaballGroupState
import kotlin.math.roundToInt

private enum class ControlsBgPreset(val label: String) {
    VIBRANT("Vibrant"),
    MESH("Mesh"),
    LIGHT("Minimal"),
    NIGHT("Night")
}

private enum class ControlsAccentPreset(val label: String, val lightColor: Color, val darkColor: Color) {
    BLUE("Blue", Color(0xFF0088FF), Color(0xFF0A84FF)),
    PURPLE("Purple", Color(0xFFAF52DE), Color(0xFFBF5AF2)),
    PINK("Pink", Color(0xFFFF2D55), Color(0xFFFF375F)),
    GREEN("Green", Color(0xFF34C759), Color(0xFF30D158)),
    ORANGE("Orange", Color(0xFFFF9500), Color(0xFFFF9F0A)),
    RED("Red", Color(0xFFFF3B30), Color(0xFFFF453A))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidControlsDemoPage(isDarkTheme: Boolean) {
    var bgPreset by remember(isDarkTheme) {
        mutableStateOf(if (isDarkTheme) ControlsBgPreset.VIBRANT else ControlsBgPreset.MESH)
    }
    var accentR by remember { mutableFloatStateOf(10f) }
    var accentG by remember { mutableFloatStateOf(132f) }
    var accentB by remember { mutableFloatStateOf(255f) }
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
    var reduceTransparency by remember { mutableStateOf(false) }
    var increaseContrast by remember { mutableStateOf(false) }
    var lastAction by remember { mutableStateOf("Tap any control to test") }

    var toggleA by remember { mutableStateOf(true) }
    var toggleB by remember { mutableStateOf(false) }
    var sliderContinuous by remember { mutableFloatStateOf(0.55f) }
    var sliderStepped by remember { mutableFloatStateOf(0.5f) }
    var fusionGap by remember { mutableFloatStateOf(19f) }
    var selectedSegment by remember { mutableIntStateOf(1) }
    var selectedPeriod by remember { mutableIntStateOf(0) }
    var stepperCount by remember { mutableIntStateOf(3) }
    var stepperWrap by remember { mutableIntStateOf(0) }
    var edgeStyleIndex by remember { mutableIntStateOf(0) }

    val glassIsDark = when (bgPreset) {
        ControlsBgPreset.NIGHT, ControlsBgPreset.VIBRANT -> true
        ControlsBgPreset.MESH -> false
        ControlsBgPreset.LIGHT -> isDarkTheme
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header & Settings Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = l10n(
                                en = "Liquid Glass Controls",
                                zh = "流体玻璃全组件演练场",
                                ja = "流体ガラス コントロール実験場",
                                ko = "리퀴드 글래스 전체 컨트롤 플레이그라운드"
                            ),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = l10n(
                                en = "Phase 0 Foundation Primitives & Phase 1 Interactive Controls",
                                zh = "Phase 0 光学基元与 Phase 1 交互控件综合展示",
                                ja = "Phase 0 基盤プリミティブ & Phase 1 インタラクティブコントロール",
                                ko = "Phase 0 기반 프리미티브 및 Phase 1 인터랙티브 컨트롤"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    M3Badge(text = "Phase 0–1", isPrimary = true)
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Backdrop:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        ControlsBgPreset.entries.forEach { preset ->
                            val selected = preset == bgPreset
                            androidx.compose.material3.FilterChip(
                                selected = selected,
                                onClick = { bgPreset = preset },
                                label = { Text(preset.label) }
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Accent RGB:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(activeAccent)
                        )
                        Text(hexAccent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        ControlsAccentPreset.entries.forEach { preset ->
                            val c = if (glassIsDark) preset.darkColor else preset.lightColor
                            androidx.compose.material3.FilterChip(
                                selected = false,
                                onClick = {
                                    accentR = c.red * 255f
                                    accentG = c.green * 255f
                                    accentB = c.blue * 255f
                                },
                                label = { Text(preset.label) }
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("R ${accentR.roundToInt()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(38.dp))
                            DocsSlider(value = accentR, onValueChange = { accentR = it }, valueRange = 0f..255f, modifier = Modifier.width(120.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("G ${accentG.roundToInt()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(38.dp))
                            DocsSlider(value = accentG, onValueChange = { accentG = it }, valueRange = 0f..255f, modifier = Modifier.width(120.dp))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("B ${accentB.roundToInt()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(38.dp))
                            DocsSlider(value = accentB, onValueChange = { accentB = it }, valueRange = 0f..255f, modifier = Modifier.width(120.dp))
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Reduce Transparency", style = MaterialTheme.typography.labelMedium)
                        Switch(checked = reduceTransparency, onCheckedChange = { reduceTransparency = it })
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Increase Contrast", style = MaterialTheme.typography.labelMedium)
                        Switch(checked = increaseContrast, onCheckedChange = { increaseContrast = it })
                    }
                }

                Text(
                    text = "Status: $lastAction",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Main Liquid Playground Canvas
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
            )
        ) {
            LiquidBackdropBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp)),
                background = {
                    DemoWallpaperBackground(preset = bgPreset, isDarkTheme = isDarkTheme, modifier = Modifier.matchParentSize())
                }
            ) { backdrop ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // PHASE 0: Glass Surfaces & Concentric Geometry
                    SectionHeader(
                        title = l10n(
                            en = "Phase 0 · Foundation Primitives",
                            zh = "Phase 0 · 基础光学原语",
                            ja = "Phase 0 · 基盤プリミティブ",
                            ko = "Phase 0 · 기반 프리미티브"
                        ),
                        subtitle = l10n(
                            en = "LiquidGlassSurface variants, ConcentricRoundedShape, and ScrollEdgeEffect",
                            zh = "LiquidGlassSurface 材质变体、同心圆角与滚动边缘羽化",
                            ja = "LiquidGlassSurface 変種、同心角丸、スクロール端溶解",
                            ko = "LiquidGlassSurface 변형, 동심 모서리 및 스크롤 엣지 효과"
                        ),
                        isDark = glassIsDark
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassSurface(
                            modifier = Modifier.size(width = 148.dp, height = 72.dp),
                            shape = RoundedCornerShape(24.dp),
                            style = LiquidGlassDefaults.regular(isDark = glassIsDark)
                        ) {
                            Text("Regular", fontWeight = FontWeight.SemiBold)
                        }
                        LiquidGlassSurface(
                            modifier = Modifier.size(width = 148.dp, height = 72.dp),
                            shape = RoundedCornerShape(24.dp),
                            style = LiquidGlassDefaults.clear(isDark = glassIsDark)
                        ) {
                            Text("Clear", fontWeight = FontWeight.SemiBold)
                        }
                        LiquidGlassSurface(
                            modifier = Modifier.size(width = 148.dp, height = 72.dp),
                            shape = RoundedCornerShape(24.dp),
                            style = LiquidGlassDefaults.clear(isDark = glassIsDark, dimmingScrim = true),
                            contentColor = Color.White
                        ) {
                            Text("Clear + Dim", fontWeight = FontWeight.SemiBold)
                        }
                        LiquidGlassSurface(
                            modifier = Modifier.size(width = 148.dp, height = 72.dp),
                            shape = RoundedCornerShape(24.dp),
                            style = LiquidGlassDefaults.prominent(isDark = glassIsDark, accentColor = activeAccent),
                            contentColor = Color.White
                        ) {
                            Text("Prominent", fontWeight = FontWeight.SemiBold)
                        }
                        // Concentric nested example
                        LiquidGlassSurface(
                            modifier = Modifier.size(width = 180.dp, height = 72.dp),
                            shape = ConcentricRoundedShape(outerCornerRadius = 26.dp, inset = 0.dp),
                            style = LiquidGlassDefaults.regular(isDark = glassIsDark)
                        ) {
                            Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                LiquidGlassSurface(
                                    modifier = Modifier.fillMaxSize(),
                                    shape = ConcentricRoundedShape(outerCornerRadius = 26.dp, inset = 8.dp),
                                    style = LiquidGlassDefaults.clear(isDark = glassIsDark)
                                ) {
                                    Text("Concentric (26→18)", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }

                    // Scroll Edge Effect Preview
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Scroll Edge Effect",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (glassIsDark) Color.White else Color(0xFF111827),
                                fontWeight = FontWeight.SemiBold
                            )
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
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(136.dp)
                                .clip(RoundedCornerShape(18.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .liquidScrollEdgeEffect(
                                        style = edgeStyle,
                                        extent = 48.dp,
                                        edgeColor = if (glassIsDark) Color.Black.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.35f)
                                    )
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 22.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                repeat(10) { idx ->
                                    Text(
                                        text = "Scrollable Content Row #${idx + 1} — passes beneath floating Liquid Glass edges",
                                        fontSize = 13.sp,
                                        color = if (glassIsDark) Color.White.copy(alpha = 0.90f) else Color(0xFF1F2937)
                                    )
                                }
                            }
                            LiquidGlassSurface(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 8.dp)
                                    .height(28.dp),
                                style = LiquidGlassDefaults.clear(isDark = glassIsDark, dimmingScrim = true),
                                contentColor = Color.White
                            ) {
                                Text(
                                    text = "Floating Header · ${edgeStyle.name}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                )
                            }
                        }
                    }

                    // PHASE 1: Buttons & Metaball Fusion
                    SectionHeader(
                        title = l10n(
                            en = "Phase 1 · Buttons, ControlGroup & Metaball Fusion",
                            zh = "Phase 1 · 按钮、控件组与流体融球",
                            ja = "Phase 1 · ボタン・コントロールグループ・メタボール融合",
                            ko = "Phase 1 · 버튼, 컨트롤 그룹 및 메타볼 융합"
                        ),
                        subtitle = l10n(
                            en = "SwiftUI .glass / .glassProminent styles with touch-tracking sheen",
                            zh = "SwiftUI .glass / .glassProminent 样式与指尖跟随液态高光",
                            ja = "SwiftUI .glass / .glassProminent スタイルとタッチ追従ハイライト",
                            ko = "SwiftUI .glass / .glassProminent 스타일 및 터치 추적 광택"
                        ),
                        isDark = glassIsDark
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidButton(onClick = { lastAction = "Clicked Glass" }, style = LiquidButtonStyle.Glass) {
                            Text("Glass", fontWeight = FontWeight.SemiBold)
                        }
                        LiquidButton(onClick = { lastAction = "Clicked Prominent" }, style = LiquidButtonStyle.GlassProminent) {
                            Text("Prominent", fontWeight = FontWeight.SemiBold)
                        }
                        LiquidButton(onClick = { lastAction = "Clicked Secondary" }, style = LiquidButtonStyle.Secondary) {
                            Text("Secondary", fontWeight = FontWeight.SemiBold)
                        }
                        LiquidButton(onClick = { lastAction = "Clicked Clear" }, style = LiquidButtonStyle.Clear) {
                            Text("Clear", fontWeight = FontWeight.SemiBold)
                        }
                        LiquidButton(onClick = { lastAction = "Clicked Tinted" }, style = LiquidButtonStyle.Tinted) {
                            Text("Tinted", fontWeight = FontWeight.SemiBold)
                        }
                        LiquidButton(onClick = { lastAction = "Clicked Plain" }, style = LiquidButtonStyle.Plain) {
                            Text("Plain", fontWeight = FontWeight.SemiBold)
                        }
                        LiquidButton(onClick = { lastAction = "Small" }, size = LiquidButtonSize.Small) {
                            Text("Small", fontSize = 12.sp)
                        }
                        LiquidButton(onClick = { lastAction = "Large" }, size = LiquidButtonSize.Large) {
                            Text("Large", fontWeight = FontWeight.SemiBold)
                        }
                        LiquidIconButton(onClick = { lastAction = "Clicked Icon +" }) {
                            Text("+", fontSize = 22.sp, fontWeight = FontWeight.Medium)
                        }
                        LiquidButton(
                            onClick = { lastAction = "Clicked Destructive" },
                            style = LiquidButtonStyle.GlassProminent,
                            colors = LiquidButtonDefaults.colors(accentColor = if (glassIsDark) Color(0xFFFF453A) else Color(0xFFFF3B30))
                        ) {
                            Text("Delete", fontWeight = FontWeight.SemiBold)
                        }
                        LiquidButton(
                            onClick = { lastAction = "Clicked Emerald Tinted" },
                            style = LiquidButtonStyle.Tinted,
                            colors = LiquidButtonDefaults.colors(accentColor = if (glassIsDark) Color(0xFF30D158) else Color(0xFF34C759))
                        ) {
                            Text("Save", fontWeight = FontWeight.SemiBold)
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidControlGroup {
                            Item(onClick = { lastAction = "ControlGroup: Copy" }) { Text("Copy", fontSize = 13.sp, fontWeight = FontWeight.Medium) }
                            Divider()
                            Item(onClick = { lastAction = "ControlGroup: Share" }) { Text("Share", fontSize = 13.sp, fontWeight = FontWeight.Medium) }
                            Divider()
                            Item(onClick = { lastAction = "ControlGroup: Pin" }) { Text("Pin", fontSize = 13.sp, fontWeight = FontWeight.Medium) }
                        }

                        // Live button metaball fusion
                        val buttonGroupState = rememberLiquidMetaballGroupState(
                            spacing = 18.dp,
                            physics = LiquidMetaballDefaults.physics(bridgeStrength = 1.0f),
                            colors = LiquidMetaballDefaults.colors(
                                isDark = glassIsDark,
                                surfaceColor = if (reduceTransparency) {
                                    if (!glassIsDark) Color(0xFFF2F2F7) else Color(0xFF2C2C2E)
                                } else {
                                    if (!glassIsDark) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.24f)
                                },
                                borderColor = if (increaseContrast) {
                                    if (!glassIsDark) Color.Black else Color.White
                                } else {
                                    if (!glassIsDark) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.45f)
                                }
                            ),
                            optics = LiquidMetaballDefaults.optics(
                                isDark = glassIsDark,
                                blurRadius = if (reduceTransparency) 0.dp else 4.dp,
                                highlightAlpha = if (reduceTransparency) 0f else 0.70f,
                                shadowAlpha = if (!glassIsDark) 0.14f else 0.22f,
                                innerShadowAlpha = if (reduceTransparency) 0f else 0.05f
                            )
                        )
                        LiquidMetaballContainer(
                            state = buttonGroupState,
                            backdrop = backdrop,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LiquidButton(
                                    onClick = { lastAction = "Fused Primary" },
                                    modifier = Modifier.liquidMetaball(
                                        state = buttonGroupState,
                                        key = "primaryFuse",
                                        unionId = "actionCluster"
                                    )
                                ) {
                                    Text("Compose", fontWeight = FontWeight.SemiBold)
                                }
                                Spacer(modifier = Modifier.width(fusionGap.dp))
                                LiquidIconButton(
                                    onClick = { lastAction = "Fused Orb" },
                                    modifier = Modifier.liquidMetaball(
                                        state = buttonGroupState,
                                        key = "orbFuse",
                                        unionId = "actionCluster"
                                    )
                                ) {
                                    Text("✦", fontSize = 20.sp)
                                }
                            }
                        }
                    }

                    // Metaball gap slider
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Fusion Gap: ${fusionGap.roundToInt()}dp",
                            fontSize = 12.sp,
                            color = if (glassIsDark) Color.White.copy(alpha = 0.85f) else Color(0xFF1F2937),
                            modifier = Modifier.width(110.dp)
                        )
                        LiquidSlider(
                            value = fusionGap,
                            onValueChange = { fusionGap = it },
                            valueRange = 0f..44f,
                            modifier = Modifier.width(220.dp)
                        )
                    }

                    // PHASE 1: Selection & Adjustment Controls
                    SectionHeader(
                        title = l10n(
                            en = "Phase 1 · Toggle, Slider, Segmented & Stepper",
                            zh = "Phase 1 · 开关、滑块、分段器与步进器",
                            ja = "Phase 1 · トグル・スライダー・セグメント・ステッパー",
                            ko = "Phase 1 · 토글, 슬라이더, 세그먼트 및 스테퍼"
                        ),
                        subtitle = l10n(
                            en = "Press and drag toggles, sliders, and segments to see active refractive glass droplets",
                            zh = "按下并拖动开关、滑块或分段器，感受激活态透明水滴透镜与物理惯性",
                            ja = "トグル・スライダー・セグメントを押してドラッグし、屈折液滴を体験",
                            ko = "토글, 슬라이더, 세그먼트를 눌러 드래그하며 굴절 액적을 체험하세요"
                        ),
                        isDark = glassIsDark
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LiquidToggle(
                                checked = toggleA,
                                onCheckedChange = {
                                    toggleA = it
                                    lastAction = "Toggle A = $it"
                                }
                            )
                            Text(
                                text = if (toggleA) "On" else "Off",
                                fontSize = 13.sp,
                                color = if (glassIsDark) Color.White else Color(0xFF111827)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LiquidToggle(
                                checked = toggleB,
                                onCheckedChange = {
                                    toggleB = it
                                    lastAction = "Toggle B = $it"
                                }
                            )
                            Text(
                                text = "Haptics",
                                fontSize = 13.sp,
                                color = if (glassIsDark) Color.White else Color(0xFF111827)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LiquidStepper(
                                value = stepperCount,
                                onValueChange = {
                                    stepperCount = it
                                    lastAction = "Stepper = $it"
                                },
                                valueRange = 0..10
                            )
                            Text(
                                text = "Count: $stepperCount",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (glassIsDark) Color.White else Color(0xFF111827)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LiquidStepper(
                                value = stepperWrap,
                                onValueChange = {
                                    stepperWrap = it
                                    lastAction = "Wrap Stepper = $it"
                                },
                                valueRange = 0..4,
                                wraps = true
                            )
                            Text(
                                text = "Wrap: $stepperWrap",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (glassIsDark) Color.White else Color(0xFF111827)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Continuous (${(sliderContinuous * 100).roundToInt()}%)",
                                fontSize = 12.sp,
                                color = if (glassIsDark) Color.White.copy(alpha = 0.85f) else Color(0xFF1F2937),
                                modifier = Modifier.width(120.dp)
                            )
                            LiquidSlider(
                                value = sliderContinuous,
                                onValueChange = {
                                    sliderContinuous = it
                                    lastAction = "Slider = ${(it * 100).roundToInt()}%"
                                },
                                modifier = Modifier.width(260.dp)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Stepped (${(sliderStepped * 4).roundToInt()}/4)",
                                fontSize = 12.sp,
                                color = if (glassIsDark) Color.White.copy(alpha = 0.85f) else Color(0xFF1F2937),
                                modifier = Modifier.width(120.dp)
                            )
                            LiquidSlider(
                                value = sliderStepped,
                                onValueChange = {
                                    sliderStepped = it
                                    lastAction = "Stepped = ${(it * 4).roundToInt()}/4"
                                },
                                steps = 3,
                                modifier = Modifier.width(260.dp)
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidSegmentedControl(
                            items = listOf("Day", "Week", "Month", "Year"),
                            selectedIndex = selectedSegment,
                            onSelectedIndexChange = {
                                selectedSegment = it
                                lastAction = "Segment = $it"
                            },
                            modifier = Modifier.width(300.dp)
                        )
                        LiquidSegmentedControl(
                            items = listOf("Photos", "Videos"),
                            selectedIndex = selectedPeriod,
                            onSelectedIndexChange = {
                                selectedPeriod = it
                                lastAction = "Media = $it"
                            },
                            modifier = Modifier.width(190.dp)
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    isDark: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (isDark) Color.White else Color(0xFF0F172A)
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = if (isDark) Color.White.copy(alpha = 0.72f) else Color(0xFF475569)
        )
    }
}

@Composable
private fun DemoWallpaperBackground(
    preset: ControlsBgPreset,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    when (preset) {
        ControlsBgPreset.VIBRANT -> {
            Canvas(modifier = modifier) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0F172A), Color(0xFF1D4ED8), Color(0xFF7C3AED), Color(0xFFDB2777)),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(size.width * 0.22f, size.height * 0.25f),
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width * 0.22f, size.height * 0.25f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFF472B6).copy(alpha = 0.50f), Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.72f),
                        radius = size.minDimension * 0.7f
                    ),
                    radius = size.minDimension * 0.7f,
                    center = Offset(size.width * 0.78f, size.height * 0.72f)
                )
            }
        }
        ControlsBgPreset.MESH -> {
            Canvas(modifier = modifier) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF67E8F9), Color(0xFFA78BFA), Color(0xFFF9A8D4), Color(0xFFFDE68A)),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
                drawCircle(
                    color = Color(0xFF34D399).copy(alpha = 0.38f),
                    radius = size.minDimension * 0.45f,
                    center = Offset(size.width * 0.8f, size.height * 0.2f)
                )
                drawCircle(
                    color = Color(0xFF60A5FA).copy(alpha = 0.42f),
                    radius = size.minDimension * 0.5f,
                    center = Offset(size.width * 0.15f, size.height * 0.8f)
                )
            }
        }
        ControlsBgPreset.LIGHT -> {
            Canvas(modifier = modifier) {
                if (isDarkTheme) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF111318), Color(0xFF171B24), Color(0xFF13161E))
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(size.width * 0.18f, size.height * 0.24f),
                            radius = size.minDimension * 0.55f
                        ),
                        radius = size.minDimension * 0.55f,
                        center = Offset(size.width * 0.18f, size.height * 0.24f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF818CF8).copy(alpha = 0.14f), Color.Transparent),
                            center = Offset(size.width * 0.82f, size.height * 0.62f),
                            radius = size.minDimension * 0.52f
                        ),
                        radius = size.minDimension * 0.52f,
                        center = Offset(size.width * 0.82f, size.height * 0.62f)
                    )
                    for (i in 0..10) {
                        val y = size.height * (i / 10f)
                        drawLine(
                            color = Color.White.copy(alpha = 0.06f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f
                        )
                    }
                } else {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFF1F5F9), Color(0xFFE0ECFF), Color(0xFFFCE7F3))
                        )
                    )
                    drawCircle(
                        color = Color(0xFF93C5FD).copy(alpha = 0.42f),
                        radius = size.minDimension * 0.42f,
                        center = Offset(size.width * 0.18f, size.height * 0.24f)
                    )
                    drawCircle(
                        color = Color(0xFFF9A8D4).copy(alpha = 0.36f),
                        radius = size.minDimension * 0.38f,
                        center = Offset(size.width * 0.82f, size.height * 0.56f)
                    )
                    drawCircle(
                        color = Color(0xFF6EE7B7).copy(alpha = 0.30f),
                        radius = size.minDimension * 0.32f,
                        center = Offset(size.width * 0.38f, size.height * 0.88f)
                    )
                    for (i in 0..10) {
                        val y = size.height * (i / 10f)
                        drawLine(
                            color = Color(0xFF64748B).copy(alpha = 0.16f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.5f
                        )
                    }
                }
            }
        }
        ControlsBgPreset.NIGHT -> {
            Canvas(modifier = modifier) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF1E1B4B)),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF0EA5E9).copy(alpha = 0.32f), Color.Transparent),
                        center = Offset(size.width * 0.72f, size.height * 0.3f),
                        radius = size.minDimension * 0.6f
                    ),
                    radius = size.minDimension * 0.6f,
                    center = Offset(size.width * 0.72f, size.height * 0.3f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF8B5CF6).copy(alpha = 0.32f), Color.Transparent),
                        center = Offset(size.width * 0.25f, size.height * 0.75f),
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = Offset(size.width * 0.25f, size.height * 0.75f)
                )
            }
        }
    }
}
